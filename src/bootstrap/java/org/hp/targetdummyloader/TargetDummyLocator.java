package org.hp.targetdummyloader;

import com.mojang.logging.LogUtils;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.IModInfo.DependencyType;
import net.neoforged.neoforgespi.locating.IDependencyLocator;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;
import java.util.List;

public final class TargetDummyLocator implements IDependencyLocator {
    private static final String DUMMY = "dummmmmmy";
    private static final String LIBRARY = "moonlight";
    private static final String ENTRY = "net/mehvahdjukaar/dummmmmmy/Dummmmmmy.class";

    @Override
    public void scanMods(List<IModFile> candidates, IDiscoveryPipeline pipeline) {
        IModFile target = null;
        for (var file : candidates) {
            if (file.getModFileInfo() == null) continue;
            for (var mod : file.getModInfos()) {
                if (LIBRARY.equals(mod.getModId())) {
                    LogUtils.getLogger().info("Target Dummy Fix: Moonlight detected, keeping the original dependency and API");
                    return;
                }
                if (DUMMY.equals(mod.getModId()) && file.getContents().containsFile(ENTRY)) {
                    target = file;
                }
            }
        }
        if (target == null) return;
        // 此版加载器复用首次解析的依赖对象，游戏层由内置嵌套包定位器发现。
        target.getModInfos().forEach(TargetDummyLocator::adjustDependency);
    }

    private static void adjustDependency(IModInfo mod) {
        if (!DUMMY.equals(mod.getModId())) return;
        for (var dependency : mod.getDependencies()) {
            if (!LIBRARY.equals(dependency.getModId()) || dependency.getType() != DependencyType.REQUIRED) continue;
            try {
                // 保留版本范围、加载顺序和适用端，仅放宽这一条依赖。
                var type = dependency.getClass().getDeclaredField("type");
                if (!type.trySetAccessible()) throw new IllegalAccessException("Cannot access dependency type");
                type.set(dependency, DependencyType.OPTIONAL);
                if (dependency.getType() != DependencyType.OPTIONAL) throw new IllegalStateException("Dependency is still required");
                LogUtils.getLogger().info("Target Dummy Fix: dummmmmmy -> moonlight is now optional");
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Target Dummy Fix: cannot update the Moonlight dependency", failure);
            }
        }
    }
}
