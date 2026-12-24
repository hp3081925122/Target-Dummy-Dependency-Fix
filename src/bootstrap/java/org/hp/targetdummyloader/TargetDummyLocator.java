package org.hp.targetdummyloader;

import com.mojang.logging.LogUtils;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.language.IModInfo.DependencyType;
import net.neoforged.neoforgespi.locating.IDependencyLocator;
import net.neoforged.neoforgespi.locating.IDiscoveryPipeline;
import net.neoforged.neoforgespi.locating.IModFile;
import java.util.List;
import net.neoforged.fml.loading.moddiscovery.ModFile;
import net.neoforged.neoforgespi.locating.IncompatibleFileReporting;
import net.neoforged.neoforgespi.locating.ModFileDiscoveryAttributes;
import net.neoforged.neoforgespi.locating.ModFileInfoParser;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public final class TargetDummyLocator implements IDependencyLocator {
    private static final String DUMMY = "dummmmmmy";
    private static final String LIBRARY = "moonlight";
    private static final String ENTRY = "net/mehvahdjukaar/dummmmmmy/Dummmmmmy.class";

    @Override
    public void scanMods(List<IModFile> candidates, IDiscoveryPipeline pipeline) {
        loadGameModule(pipeline);
        IModFile target = null;
        for (var file : candidates) {
            if (file.getModFileInfo() == null) continue;
            for (var mod : file.getModInfos()) {
                if (LIBRARY.equals(mod.getModId())) {
                    LogUtils.getLogger().info("Target Dummy Fix: Moonlight detected, keeping the original dependency and API");
                    return;
                }
                if (DUMMY.equals(mod.getModId()) && Files.isRegularFile(file.findResource(ENTRY))) {
                    target = file;
                }
            }
        }
        if (target == null) return;
        // 校验时会重新解析清单。只包装目标文件的解析器，保留原解析结果的其他字段。
        try {
            var parser = ModFile.class.getDeclaredField("parser");
            if (!parser.trySetAccessible()) throw new IllegalAccessException("Cannot access NeoForge mod file parser");
            var original = (ModFileInfoParser) parser.get(target);
            ModFileInfoParser scoped = file -> {
                var info = original.build(file);
                info.getMods().forEach(TargetDummyLocator::adjustDependency);
                return info;
            };
            parser.set(target, scoped);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Target Dummy Fix: could not install scoped parser", failure);
        }
    }

    private static void loadGameModule(IDiscoveryPipeline pipeline) {
        var url = TargetDummyLocator.class.getResource("/META-INF/jarjar/target-dummy-game.jar");
        if (url == null) return;
        try {
            var file = Path.of(url.toURI());
            var id = new URI("jij:" + file.toAbsolutePath().toUri().getRawSchemeSpecificPart()).normalize();
            var root = FileSystems.newFileSystem(id, Map.of("packagePath", file)).getPath("/");
            pipeline.addPath(root, ModFileDiscoveryAttributes.DEFAULT, IncompatibleFileReporting.ERROR)
                    .orElseThrow(() -> new IOException("Missing Target Dummy game module"));
        } catch (IOException | URISyntaxException failure) {
            throw new IllegalStateException("Target Dummy Fix: could not load game module", failure);
        }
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
