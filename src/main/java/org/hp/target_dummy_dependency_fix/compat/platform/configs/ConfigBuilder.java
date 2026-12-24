package org.hp.target_dummy_dependency_fix.compat.platform.configs;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.config.ConfigTracker;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ConfigBuilder {
    private final ResourceLocation id;
    private final ConfigType type;
    private final ModConfigSpec.Builder builder;

    private ConfigBuilder(ResourceLocation id, ConfigType type) {
        this.id = id;
        this.type = type;
        this.builder = new ModConfigSpec.Builder();
    }

    public static ConfigBuilder create(ResourceLocation id, ConfigType type) {
        return new ConfigBuilder(id, type);
    }

    public ConfigBuilder comment(String comment) {
        builder.comment(comment);
        return this;
    }

    // 目标模组的图标只用于配置界面展示，NeoForge 配置规范不需要保存该元数据。
    public ConfigBuilder icon(String itemId) {
        return this;
    }

    // 目标模组用这些标记控制配置界面提示，配置值本身仍由 NeoForge 负责管理。
    public ConfigBuilder worldReload() {
        return this;
    }

    public ConfigBuilder gameRestart() {
        return this;
    }

    public ConfigBuilder push(String name) {
        builder.push(name);
        return this;
    }

    public ConfigBuilder pop() {
        builder.pop();
        return this;
    }

    @SuppressWarnings("unchecked")
    public <T> Supplier<List<T>> define(String name, List<T> defaultValue) {
        ModConfigSpec.ConfigValue<List<? extends T>> value = builder.defineListAllowEmpty(name, defaultValue, ignored -> true);
        return () -> new ArrayList<>((List<T>) value.get());
    }

    public Supplier<Integer> define(String name, int defaultValue, int min, int max) {
        return builder.defineInRange(name, defaultValue, min, max);
    }

    public <T extends Enum<T>> Supplier<T> define(String name, T defaultValue) {
        return builder.defineEnum(name, defaultValue);
    }

    public Supplier<Boolean> define(String name, boolean defaultValue) {
        return builder.define(name, defaultValue);
    }

    public Supplier<Double> define(String name, double defaultValue, double min, double max) {
        return builder.defineInRange(name, defaultValue, min, max);
    }

    // 1.21-2.1.0 将滑块配置改名为 defineSlider，底层仍使用 NeoForge 范围校验。
    public Supplier<Integer> defineSlider(String name, int defaultValue, int min, int max) {
        return define(name, defaultValue, min, max);
    }

    public Supplier<Double> defineSlider(String name, double defaultValue, double min, double max) {
        return define(name, defaultValue, min, max);
    }

    // Moonlight 的 feature 默认开启，保留配置键以兼容现有配置文件。
    public Supplier<Boolean> feature(String name) {
        return define(name, true);
    }

    public Supplier<Boolean> feature(String name, boolean defaultValue) {
        return define(name, defaultValue);
    }

    // mainFeature 使用当前分组的 enabled 键表示总开关。
    public Supplier<Boolean> mainFeature() {
        return define("enabled", true);
    }

    public <T> Supplier<T> defineObject(String name, com.google.common.base.Supplier<T> defaultValue, Codec<T> codec) {
        // 新配置直接采用 Moonlight 的有序颜色表，继续读取旧版列表。
        var table = TomlFormat.instance().createConfig(LinkedHashMap::new);
        var encoded = codec.encodeStart(JsonOps.INSTANCE, defaultValue.get()).getOrThrow();
        encoded.getAsJsonObject().entrySet().forEach(entry ->
                table.set(List.of(entry.getKey()), entry.getValue().getAsString()));
        var value = builder.define(name, (Object) table, candidate ->
                candidate instanceof UnmodifiableConfig || candidate instanceof List<?> list
                        && list.stream().allMatch(item -> item instanceof String text && text.contains("=")));
        return () -> {
            var current = value.get();
            if (current instanceof UnmodifiableConfig colors) {
                var object = new JsonObject();
                colors.entrySet().forEach(entry -> {
                    Object color = entry.getValue();
                    if (color instanceof Number number) object.addProperty(entry.getKey(), number);
                    else if (color instanceof String text) object.addProperty(entry.getKey(), text);
                });
                return codec.parse(JsonOps.INSTANCE, object).result().orElseGet(defaultValue);
            }
            return decodeObject(((List<?>) current).stream().map(String.class::cast).toList(), defaultValue, codec);
        };
    }

    public ModConfigHolder build() {
        ModConfigSpec spec = builder.build();
        ModConfig.Type forgeType = type.toForgeType();
        ModConfig config = ConfigTracker.INSTANCE.registerConfig(
                forgeType,
                spec,
                ModLoadingContext.get().getActiveContainer(),
                id.getNamespace() + "-" + id.getPath() + ".toml");
        return new ModConfigHolder(spec, config);
    }

    private static <T> T decodeObject(List<? extends String> values, com.google.common.base.Supplier<T> defaultValue, Codec<T> codec) {
        JsonObject object = new JsonObject();
        for (String entry : values) {
            int separator = entry.lastIndexOf('=');
            if (separator <= 0) {
                continue;
            }
            String key = entry.substring(0, separator).trim();
            String rawValue = entry.substring(separator + 1).trim();
            try {
                object.add(key, JsonParser.parseString(rawValue));
            } catch (RuntimeException ignored) {
                object.add(key, new JsonPrimitive(rawValue));
            }
        }
        var decoded = codec.parse(JsonOps.INSTANCE, object).result();
        return decoded.isPresent() ? decoded.get() : defaultValue.get();
    }
}
