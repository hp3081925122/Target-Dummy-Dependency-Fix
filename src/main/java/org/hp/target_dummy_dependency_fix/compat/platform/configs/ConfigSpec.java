package org.hp.target_dummy_dependency_fix.compat.platform.configs;

public final class ConfigSpec {
    private final net.minecraftforge.common.ForgeConfigSpec delegate;

    ConfigSpec(net.minecraftforge.common.ForgeConfigSpec delegate) {
        this.delegate = delegate;
    }

    public void loadFromFile() {
    }
}
