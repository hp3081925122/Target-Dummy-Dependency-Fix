package org.hp.target_dummy_dependency_fix.mixin;

import net.mehvahdjukaar.dummmmmmy.client.DamageNumberParticle;
import net.minecraft.util.FastColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 修正目标模组伤害数字描边固定为纯黑导致彩色数字难以辨认的问题。
@Mixin(value = DamageNumberParticle.class, remap = false)
public abstract class TargetDummyDamageNumberParticleMixin {
    @Shadow
    @Final
    private int color;

    @Shadow
    @Final
    @Mutable
    private int darkColor;

    // 用主颜色生成较暗的描边。
    @Inject(method = "<init>", at = @At("TAIL"))
    private void targetDummy$fixDarkColor(CallbackInfo callbackInfo) {
        this.darkColor = FastColor.ARGB32.color(
                255,
                FastColor.ARGB32.red(this.color) / 4,
                FastColor.ARGB32.green(this.color) / 4,
                FastColor.ARGB32.blue(this.color) / 4
        );
    }
}
