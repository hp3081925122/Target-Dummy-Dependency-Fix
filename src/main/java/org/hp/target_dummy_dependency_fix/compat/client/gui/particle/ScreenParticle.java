package org.hp.target_dummy_dependency_fix.compat.client.gui.particle;

// 提供目标模组展示组件使用的链式屏幕粒子接口。
public final class ScreenParticle {
    private ScreenParticle() {
    }

    // 创建一个方形粒子实例，实际粒子渲染由可选的 Moonlight 界面负责。
    public static ScreenParticle square(float x, float y) {
        return new ScreenParticle();
    }

    // 以下方法保留目标模组的链式调用签名。
    public ScreenParticle velocity(float x, float y) {
        return this;
    }

    public ScreenParticle gravity(float value) {
        return this;
    }

    public ScreenParticle drag(float value) {
        return this;
    }

    public ScreenParticle size(float width, float height) {
        return this;
    }

    public ScreenParticle rotation(float value) {
        return this;
    }

    public ScreenParticle spin(float value) {
        return this;
    }

    public ScreenParticle tint(int color) {
        return this;
    }

    public ScreenParticle lifetime(float ticks) {
        return this;
    }
}
