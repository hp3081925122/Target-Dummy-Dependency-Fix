package org.hp.target_dummy_dependency_fix.compat.platform;

import org.hp.target_dummy_dependency_fix.compat.CompatEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;

public final class PlatHelper {
    private PlatHelper() {
    }

    public static Side getPhysicalSide() {
        return FMLEnvironment.getDist() == Dist.CLIENT ? Side.CLIENT : Side.SERVER;
    }

    public static void addCommonSetup(Runnable runnable) {
        CompatEventBus.get().addListener((FMLCommonSetupEvent event) -> runnable.run());
    }

    public static Platform getPlatform() {
        return Platform.NEOFORGE;
    }

    public static boolean isDev() {
        return !FMLEnvironment.isProduction();
    }

    public static boolean isModLoaded(String modId) {
        return ModList.get().isLoaded(modId);
    }

    public enum Side {
        CLIENT,
        SERVER;

        public boolean isClient() {
            return this == CLIENT;
        }
    }

    public enum Platform {
        FORGE,
        NEOFORGE;

        public boolean isForge() {
            return this == FORGE || this == NEOFORGE;
        }
    }
}
