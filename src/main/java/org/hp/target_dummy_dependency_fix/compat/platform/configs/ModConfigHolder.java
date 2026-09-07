package org.hp.target_dummy_dependency_fix.compat.platform.configs;

import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.function.Function;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.config.ConfigTracker;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.fml.util.ObfuscationReflectionHelper;

// 保存目标模组配置并支持注册表事件前的同步加载。
public final class ModConfigHolder {
    private static final Method LOAD_CONFIG = ObfuscationReflectionHelper.findMethod(
            ConfigTracker.class, "loadConfig", ModConfig.class, Path.class, Function.class);

    private final ModConfigSpec spec;
    private final ModConfig config;

    ModConfigHolder(ModConfigSpec spec, ModConfig config) {
        this.spec = spec;
        this.config = config;
    }

    public void forceLoad() {
        // 目标模组会在注册表事件前读取配置，NeoForge 默认在注册表完成后才加载配置。
        if (!spec.isLoaded()) {
            try {
                LOAD_CONFIG.invoke(
                        ConfigTracker.INSTANCE,
                        config,
                        FMLPaths.CONFIGDIR.get().resolve(config.getFileName()),
                        (Function<ModConfig, ModConfigEvent>) ModConfigEvent.Loading::new);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Failed to load target dummy config", exception);
            }
        }
    }
}
