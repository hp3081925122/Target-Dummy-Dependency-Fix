package org.hp.target_dummy_dependency_fix.compat.util;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.hp.target_dummy_dependency_fix.compat.platform.ClientHelper;

public final class Utils {
    private Utils() {
    }

    public static Identifier getID(EntityType<?> entityType) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
    }

    // 按当前逻辑侧读取世界注册表，伤害类型等动态注册表不在静态根注册表中。
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <T> Registry<T> hackyGetRegistry(ResourceKey<? extends Registry<T>> key) {
        var server = ServerLifecycleHooks.getCurrentServer();
        // 单人游戏的服务端线程必须使用服务端注册表，不能借用客户端世界。
        if (server != null && server.isSameThread()) {
            return (Registry<T>) server.registryAccess().lookupOrThrow((ResourceKey) key);
        }
        // 客户端从当前世界获取服务器同步的动态注册表和标签，不缓存跨存档数据。
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            return (Registry<T>) ClientHelper.getRegistryAccess().lookupOrThrow((ResourceKey) key);
        }
        // 独立服务端只读取服务端数据，避免加载任何客户端实现。
        if (server != null) {
            return (Registry<T>) server.registryAccess().lookupOrThrow((ResourceKey) key);
        }
        throw new IllegalStateException("Cannot resolve registry without an active world: " + key.identifier());
    }
}
