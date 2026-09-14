package org.hp.target_dummy_dependency_fix.compat.platform.configs;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLPaths;

public final class ConfigSpec {
    private final ForgeConfigSpec delegate;
    private final ModConfig.Type type;

    ConfigSpec(ForgeConfigSpec delegate, ModConfig.Type type) {
        this.delegate = delegate;
        this.type = type;
    }

    public void loadFromFile() {
        // Forge 默认在模组初始化后加载配置，而目标模组会在实体属性注册前读取配置。
        if (!delegate.isLoaded()) {
            ConfigTracker.INSTANCE.loadConfigs(type, FMLPaths.CONFIGDIR.get());
        }
    }
}
