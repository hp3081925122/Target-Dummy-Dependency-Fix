package org.hp.target_dummy_dependency_fix.compat.client.gui;

import net.minecraft.client.gui.components.AbstractWidget;

// 提供目标模组注册配置展示组件所需的最小客户端接口。
public final class ConfigScreenExtensions {
    private ConfigScreenExtensions() {
    }

    // 配置界面由整合包自行提供，兼容层只需接受目标模组的展示回调。
    public static void registerShowcase(String modId, Showcase showcase) {
    }

    // 描述配置界面中展示组件的创建方式。
    @FunctionalInterface
    public interface Showcase {
        AbstractWidget create(String modId, int x, int y, int width, int height);
    }
}
