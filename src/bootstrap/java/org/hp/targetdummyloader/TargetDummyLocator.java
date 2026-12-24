package org.hp.targetdummyloader;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.loading.moddiscovery.AbstractJarFileDependencyLocator;
import net.minecraftforge.fml.loading.moddiscovery.ModFile;
import net.minecraftforge.forgespi.language.IModFileInfo;
import net.minecraftforge.forgespi.locating.IModFile;
import net.minecraftforge.forgespi.locating.ModFileFactory.ModFileInfoParser;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public final class TargetDummyLocator extends AbstractJarFileDependencyLocator {
    private static final String DUMMY = "dummmmmmy";
    private static final String LIBRARY = "moonlight";
    private static final String GAME = "/META-INF/targetdummy/game.jar";

    @Override
    public String name() {
        return "Target Dummy dependency locator";
    }

    @Override
    public void initArguments(Map<String, ?> arguments) {
    }

    @Override
    public List<IModFile> scanMods(Iterable<IModFile> candidates) {
        ModFile target = null;
        boolean libraryPresent = false;
        for (var candidate : candidates) {
            if (candidate.getModFileInfo() == null) continue;
            for (var info : candidate.getModInfos()) {
                if (LIBRARY.equals(info.getModId())) libraryPresent = true;
                if (DUMMY.equals(info.getModId()) && candidate instanceof ModFile file
                        && Files.isRegularFile(file.findResource("net/mehvahdjukaar/dummmmmmy/Dummmmmmy.class"))
                        && info.getDependencies().stream().anyMatch(d -> LIBRARY.equals(d.getModId()) && d.isMandatory())) {
                    target = file;
                }
            }
        }
        if (target == null) {
            LogUtils.getLogger().info("Target Dummy Fix: no matching mandatory dependency, leaving discovery unchanged");
            return List.of();
        }
        try {
            var game = createMod(openGameModule());
            if (game.ex() != null) throw game.ex();
            if (game.file() == null) throw new IOException("Missing Target Dummy game module");
            if (libraryPresent) {
                LogUtils.getLogger().info("Target Dummy Fix: Moonlight detected, keeping the original dependency and API");
                return List.of(game.file());
            }
            // Forge 47 在校验阶段会重新解析清单，只包装已确认的假人文件，保留原有解析器。
            var parser = ModFile.class.getDeclaredField("parser");
            if (!parser.trySetAccessible()) throw new IllegalAccessException("Cannot access Forge mod file parser");
            var original = (ModFileInfoParser) parser.get(target);
            ModFileInfoParser scoped = file -> optionalMoonlight(original.build(file));
            parser.set(target, scoped);
            LogUtils.getLogger().info("Target Dummy Fix: installed scoped dependency parser for {}", target.getFileName());
            return List.of(game.file());
        } catch (ReflectiveOperationException | IOException | URISyntaxException failure) {
            throw new IllegalStateException("Target Dummy Fix: could not prepare Forge dependency discovery", failure);
        }
    }

    private static IModFileInfo optionalMoonlight(IModFileInfo parsed) {
        for (var mod : parsed.getMods()) {
            if (!DUMMY.equals(mod.getModId())) continue;
            for (var dependency : mod.getDependencies()) {
                if (!LIBRARY.equals(dependency.getModId()) || !dependency.isMandatory()) continue;
                try {
                    // 保留版本约束、加载顺序和适用端，避免影响稍后才发现的嵌套依赖。
                    var mandatory = dependency.getClass().getDeclaredField("mandatory");
                    if (!mandatory.trySetAccessible()) throw new IllegalAccessException("Cannot access mandatory flag");
                    mandatory.setBoolean(dependency, false);
                    if (dependency.isMandatory()) throw new IllegalStateException("Dependency is still mandatory");
                    LogUtils.getLogger().info("Target Dummy Fix: dummmmmmy -> moonlight is now optional");
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Target Dummy Fix: cannot update the Moonlight dependency", failure);
                }
            }
        }
        return parsed;
    }

    private static Path openGameModule() throws IOException, URISyntaxException {
        var resource = TargetDummyLocator.class.getResource(GAME);
        if (resource == null) throw new IOException("Missing " + GAME);
        var file = Path.of(resource.toURI());
        var id = new URI("jij:" + file.toAbsolutePath().toUri().getRawSchemeSpecificPart()).normalize();
        return FileSystems.newFileSystem(id, Map.of("packagePath", file)).getPath("/");
    }
}
