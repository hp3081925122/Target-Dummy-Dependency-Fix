package org.hp.target_dummy_dependency_fix.compat.client.gui.particle;

import net.minecraft.client.gui.GuiGraphicsExtractor;

// 提供目标模组展示组件使用的最小屏幕粒子引擎。
public final class ScreenParticleEngine {
    public ScreenParticleEngine() {
    }

    // 兼容层不接管配置界面的粒子渲染。
    public void renderAndTick(GuiGraphicsExtractor graphics) {
    }

    // 返回传入实例以保持目标模组的链式粒子创建流程。
    public ScreenParticle add(ScreenParticle particle) {
        return particle;
    }
}
