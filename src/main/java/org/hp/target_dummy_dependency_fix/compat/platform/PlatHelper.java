package org.hp.target_dummy_dependency_fix.compat.platform;

import org.hp.target_dummy_dependency_fix.compat.CompatEventBus;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;

public final class PlatHelper {
    private PlatHelper() {
    }

    public static Side getPhysicalSide() {
        return FMLEnvironment.dist == Dist.CLIENT ? Side.CLIENT : Side.SERVER;
    }

    public static void addCommonSetup(Runnable runnable) {
        CompatEventBus.get().addListener((FMLCommonSetupEvent event) -> runnable.run());
    }

    public static Platform getPlatform() {
        return Platform.FORGE;
    }

    public static boolean isDev() {
        return false;
    }

    public enum Side {
        CLIENT,
        SERVER;

        public boolean isClient() {
            return this == CLIENT;
        }
    }

    public enum Platform {
        FORGE;

        public boolean isForge() {
            return true;
        }
    }
}
