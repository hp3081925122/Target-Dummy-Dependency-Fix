package org.hp.target_dummy_dependency_fix.compat;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModLoadingContext;

public final class CompatEventBus {
    private static IEventBus eventBus;

    private CompatEventBus() {
    }

    public static synchronized IEventBus get() {
        if (eventBus == null) {
            eventBus = ModLoadingContext.get().getActiveContainer().getEventBus();
        }
        if (eventBus == null) {
            throw new IllegalStateException("Active mod does not expose an event bus");
        }
        return eventBus;
    }
}
