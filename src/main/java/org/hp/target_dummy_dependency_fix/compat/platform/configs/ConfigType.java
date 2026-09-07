package org.hp.target_dummy_dependency_fix.compat.platform.configs;

public enum ConfigType {
    COMMON,
    CLIENT;

    public net.minecraftforge.fml.config.ModConfig.Type toForgeType() {
        return this == CLIENT
                ? net.minecraftforge.fml.config.ModConfig.Type.CLIENT
                : net.minecraftforge.fml.config.ModConfig.Type.COMMON;
    }
}
