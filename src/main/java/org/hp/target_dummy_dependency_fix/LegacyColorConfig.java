package org.hp.target_dummy_dependency_fix;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import com.electronwill.nightconfig.toml.TomlParser;
import com.electronwill.nightconfig.toml.TomlWriter;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;

final class LegacyColorConfig {
    private static final String KEY = "damage_numbers.damage_type_colors";

    private LegacyColorConfig() {
    }

    // 只在补装真实前置后转换旧补丁的列表，保留匹配优先级与自定义颜色。
    static void migrate(Path file) {
        if (!Files.isRegularFile(file) || Files.isSymbolicLink(file)) return;
        try {
            String source = Files.readString(file);
            var config = new TomlParser().parse(source);
            if (!(config.get(KEY) instanceof List<?> entries)) return;
            var colors = TomlFormat.instance().createConfig(LinkedHashMap::new);
            for (var entry : entries) {
                if (!(entry instanceof String text) || text.indexOf('=') <= 0) return;
                int split = text.indexOf('=');
                String key = text.substring(0, split).trim();
                var value = JsonParser.parseString(text.substring(split + 1).trim());
                if (key.isEmpty() || !value.isJsonPrimitive()) return;
                String hex = value.getAsString();
                if (value.getAsJsonPrimitive().isNumber()) {
                    hex = String.format("#%08X", value.getAsInt());
                }
                if (!hex.matches("#[0-9a-fA-F]{6}([0-9a-fA-F]{2})?")) return;
                if (hex.length() == 9 && hex.startsWith("#00")) hex = "#" + hex.substring(3);
                if (!colors.add(List.of(key), hex)) return;
            }

            config.set(KEY, colors);
            String replacement = new TomlWriter().writeToString(config);
            if (!(new TomlParser().parse(replacement).get(KEY) instanceof UnmodifiableConfig check)
                    || !check.valueMap().equals(colors.valueMap())) {
                throw new IOException("Converted colors failed validation");
            }
            // 已有备份不覆盖，写入完成后再原子替换。
            Path backup = file.resolveSibling(file.getFileName() + ".targetdummy.bak");
            if (!Files.exists(backup)) Files.copy(file, backup);
            Path pending = Files.createTempFile(file.getParent(), "targetdummy-", ".tmp");
            try {
                Files.writeString(pending, replacement);
                Files.move(pending, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(pending);
            }
            LogUtils.getLogger().info("Target Dummy Fix: migrated {} damage colors to the Moonlight table", entries.size());
        } catch (IOException | RuntimeException failure) {
            LogUtils.getLogger().warn("Target Dummy Fix: could not migrate legacy damage colors in {}", file, failure);
        }
    }
}
