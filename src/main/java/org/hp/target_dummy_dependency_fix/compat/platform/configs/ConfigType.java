package org.hp.target_dummy_dependency_fix.compat.platform.configs;

public enum ConfigType {
    COMMON,
    CLIENT;

    public net.neoforged.fml.config.ModConfig.Type toForgeType() {
        return this == CLIENT
                ? net.neoforged.fml.config.ModConfig.Type.CLIENT
                : net.neoforged.fml.config.ModConfig.Type.COMMON;
    }
}
