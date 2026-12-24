package org.hp.target_dummy_dependency_fix.mixin;

import net.neoforged.fml.loading.FMLLoader;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class TargetDummyMixinPlugin implements IMixinConfigPlugin {
    private static final String MOONLIGHT_API_PREFIX = String.join("/", "net", "mehvahdjukaar", "moonlight", "api") + "/";
    private static final String COMPAT_PREFIX = "org/hp/target_dummy_dependency_fix/compat/";

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        // 最终列表包含由其他模组嵌入的前置，存在真实 Moonlight 时沿用原实现。
        var mods = FMLLoader.getCurrent().getLoadingModList();
        return mods.getModFileById("dummmmmmy") != null && mods.getModFileById("moonlight") == null;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return Collections.emptyList();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        if (!targetClassName.startsWith("net.mehvahdjukaar.dummmmmmy.")) {
            return;
        }

        ClassNode mappedClass = new ClassNode();
        targetClass.accept(new ClassRemapper(mappedClass, new Remapper() {
            @Override
            public String map(String internalName) {
                // 26.1.2 将 Moonlight 的 HolderReference 改名为 HolderRef，复用现有兼容实现。
                if ((MOONLIGHT_API_PREFIX + "misc/HolderRef").equals(internalName)) {
                    return COMPAT_PREFIX + "misc/HolderReference";
                }
                if (internalName.startsWith(MOONLIGHT_API_PREFIX)) {
                    return COMPAT_PREFIX + internalName.substring(MOONLIGHT_API_PREFIX.length());
                }
                return internalName;
            }
        }));
        copyClassNode(targetClass, mappedClass);
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    private static void copyClassNode(ClassNode target, ClassNode source) {
        target.version = source.version;
        target.access = source.access;
        target.name = source.name;
        target.signature = source.signature;
        target.superName = source.superName;
        target.interfaces = source.interfaces;
        target.sourceFile = source.sourceFile;
        target.sourceDebug = source.sourceDebug;
        target.module = source.module;
        target.outerClass = source.outerClass;
        target.outerMethod = source.outerMethod;
        target.outerMethodDesc = source.outerMethodDesc;
        target.visibleAnnotations = source.visibleAnnotations;
        target.invisibleAnnotations = source.invisibleAnnotations;
        target.visibleTypeAnnotations = source.visibleTypeAnnotations;
        target.invisibleTypeAnnotations = source.invisibleTypeAnnotations;
        target.attrs = source.attrs;
        target.innerClasses = source.innerClasses;
        target.nestHostClass = source.nestHostClass;
        target.nestMembers = source.nestMembers;
        target.permittedSubclasses = source.permittedSubclasses;
        target.recordComponents = source.recordComponents;
        target.fields = source.fields;
        target.methods = source.methods;
    }
}
