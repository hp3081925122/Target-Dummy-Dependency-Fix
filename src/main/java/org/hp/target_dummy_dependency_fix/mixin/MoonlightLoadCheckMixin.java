package org.hp.target_dummy_dependency_fix.mixin;

import net.minecraftforge.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 隐藏本工程提供的 Moonlight 兼容桩，避免其他模组误触发可选兼容代码。
 */
@Mixin(value = ModList.class, remap = false)
public abstract class MoonlightLoadCheckMixin {
    private static final String MOONLIGHT_MOD_ID = "moonlight";

    /**
     * 让依赖检测到 Moonlight 不存在，同时保留其他模组 ID 的真实检测结果。
     *
     * @param modId 正在检测的模组 ID
     * @param callback 返回值回调
     */
    @Inject(method = "isLoaded", at = @At("HEAD"), cancellable = true, remap = false)
    private void hideMoonlightCompatibilityStub(String modId, CallbackInfoReturnable<Boolean> callback) {
        // 只隐藏兼容桩对应的 Moonlight ID，不影响其他模组检测。
        if (MOONLIGHT_MOD_ID.equals(modId)) {
            callback.setReturnValue(false);
        }
    }
}
