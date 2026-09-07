package org.hp.target_dummy_dependency_fix.mixin;

import net.mehvahdjukaar.dummmmmmy.DummmmmmyClient;
import net.mehvahdjukaar.dummmmmmy.client.TargetDummyRenderer;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = {
        DummmmmmyClient.class,
        TargetDummyRenderer.class
}, remap = false)
public abstract class TargetDummyClientMixin {
}
