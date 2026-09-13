package org.hp.target_dummy_dependency_fix.stub;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.IModInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

// 注册兼容用的 Moonlight 模组 ID，以满足 Target Dummy 的强制依赖。
@Mod("moonlight")
public final class MoonlightStub {
    private static final String MOD_ID = "moonlight";
    private static final Logger LOGGER = LogManager.getLogger("Target Dummy Dependency Fix");

    // 在伪模组实例构造时隐藏运行时索引，但保留加载阶段用于满足硬依赖的元数据。
    public MoonlightStub() {
        try {
            ModList modList = ModList.get();

            // 替换运行时模组容器列表，避免后续模组遍历到伪 Moonlight。
            Field modsField = ModList.class.getDeclaredField("mods");
            modsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<ModContainer> loadedMods = (List<ModContainer>) modsField.get(modList);
            List<ModContainer> filteredMods = new ArrayList<>();
            for (ModContainer mod : loadedMods) {
                if (!MOD_ID.equals(mod.getModId())) {
                    filteredMods.add(mod);
                }
            }
            modsField.set(modList, filteredMods);

            // 同步有序容器列表，避免按加载顺序遍历时再次出现伪 Moonlight。
            Field sortedContainersField = ModList.class.getDeclaredField("sortedContainers");
            sortedContainersField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<ModContainer> sortedContainers = (List<ModContainer>) sortedContainersField.get(modList);
            List<ModContainer> filteredSortedContainers = new ArrayList<>();
            for (ModContainer mod : sortedContainers) {
                if (!MOD_ID.equals(mod.getModId())) {
                    filteredSortedContainers.add(mod);
                }
            }
            sortedContainersField.set(modList, filteredSortedContainers);

            // 重建运行时 ID 索引，让 isLoaded 和容器查询都看不到伪 Moonlight。
            Field indexedModsField = ModList.class.getDeclaredField("indexedMods");
            indexedModsField.setAccessible(true);
            Map<String, ModContainer> filteredIndexedMods = new HashMap<>();
            for (ModContainer mod : filteredMods) {
                filteredIndexedMods.put(mod.getModId(), mod);
            }
            indexedModsField.set(modList, filteredIndexedMods);

            // 从文件 ID 索引中移除伪 Moonlight，避免通过文件查询重新发现它。
            Field fileByIdField = ModList.class.getDeclaredField("fileById");
            fileByIdField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Object> fileById = (Map<String, Object>) fileByIdField.get(modList);
            Map<String, Object> filteredFileById = new HashMap<>(fileById);
            filteredFileById.remove(MOD_ID);
            fileByIdField.set(modList, filteredFileById);

            // 清理公开模组信息列表，同时保留同一文件中的其他真实模组信息。
            Field sortedListField = ModList.class.getDeclaredField("sortedList");
            sortedListField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<IModInfo> sortedList = (List<IModInfo>) sortedListField.get(modList);
            List<IModInfo> filteredSortedList = new ArrayList<>();
            for (IModInfo modInfo : sortedList) {
                if (!MOD_ID.equals(modInfo.getModId())) {
                    filteredSortedList.add(modInfo);
                }
            }
            sortedListField.set(modList, filteredSortedList);

            // 清理只包含伪 Moonlight 的文件信息，避免影响同文件中的真实模组。
            Field modFilesField = ModList.class.getDeclaredField("modFiles");
            modFilesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<IModFileInfo> modFiles = (List<IModFileInfo>) modFilesField.get(modList);
            List<IModFileInfo> filteredModFiles = new ArrayList<>();
            for (IModFileInfo fileInfo : modFiles) {
                if (!fileInfo.getMods().stream()
                        .allMatch(modInfo -> MOD_ID.equals(modInfo.getModId()))) {
                    filteredModFiles.add(fileInfo);
                }
            }
            modFilesField.set(modList, filteredModFiles);

            LOGGER.info("Hidden Moonlight compatibility stub from NeoForge runtime mod indexes");
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LOGGER.error("Failed to hide Moonlight compatibility stub from NeoForge runtime mod indexes", exception);
        }
    }
}
