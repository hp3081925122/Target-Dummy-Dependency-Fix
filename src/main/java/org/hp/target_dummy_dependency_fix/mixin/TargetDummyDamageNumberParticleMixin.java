package org.hp.target_dummy_dependency_fix.mixin;

import net.mehvahdjukaar.dummmmmmy.client.DamageNumberParticle;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 修正目标模组 26.1.2 粒子颜色缺少不透明 Alpha 导致颜色不可见的问题。
@Mixin(value = DamageNumberParticle.class, remap = false)
public abstract class TargetDummyDamageNumberParticleMixin {
    @Shadow
    @Final
    @Mutable
    private int color;

    // 将目标模组使用的 RGB 颜色补成不透明 ARGB。
    @Inject(method = "<init>", at = @At("TAIL"))
    private void targetDummy$fixColorAlpha(CallbackInfo callbackInfo) {
        if ((this.color & 0xFF000000) == 0) {
            this.color |= 0xFF000000;
        }
    }
}
