package org.hp.target_dummy_dependency_fix.mixin;

import net.mehvahdjukaar.dummmmmmy.Dummmmmmy;
import net.mehvahdjukaar.dummmmmmy.common.ModEvents;
import net.mehvahdjukaar.dummmmmmy.common.DummyMobType;
import net.mehvahdjukaar.dummmmmmy.common.TargetDummyEntity;
import net.mehvahdjukaar.dummmmmmy.configs.ClientConfigs;
import net.mehvahdjukaar.dummmmmmy.configs.CommonConfigs;
import net.mehvahdjukaar.dummmmmmy.network.ClientBoundDamageNumberMessage;
import net.mehvahdjukaar.dummmmmmy.network.ClientBoundUpdateAnimationMessage;
import net.mehvahdjukaar.dummmmmmy.platform.DummmmmmyForge;
import net.mehvahdjukaar.dummmmmmy.network.ModMessages;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = {
        Dummmmmmy.class,
        CommonConfigs.class,
        ClientConfigs.class,
        ModEvents.class,
        DummyMobType.class,
        TargetDummyEntity.class,
        ModMessages.class,
        ClientBoundDamageNumberMessage.class,
        ClientBoundUpdateAnimationMessage.class,
        DummmmmmyForge.class
}, remap = false)
public abstract class TargetDummyCommonMixin {
}
