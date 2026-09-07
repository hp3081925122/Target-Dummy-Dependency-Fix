package org.hp.target_dummy_dependency_fix.compat;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

public final class CompatEventBus {
    private static IEventBus eventBus;

    private CompatEventBus() {
    }

    public static synchronized IEventBus get() {
        if (eventBus == null) {
            eventBus = FMLJavaModLoadingContext.get().getModEventBus();
        }
        return eventBus;
    }
}
