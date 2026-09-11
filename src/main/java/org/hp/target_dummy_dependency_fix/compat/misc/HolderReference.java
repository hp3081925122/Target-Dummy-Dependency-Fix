package org.hp.target_dummy_dependency_fix.compat.misc;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

// 兼容目标模组对动态注册表条目的引用。
public final class HolderReference<T> {
    private final Identifier id;
    private final ResourceKey<? extends Registry<T>> registryKey;

    private HolderReference(Identifier id, ResourceKey<? extends Registry<T>> registryKey) {
        this.id = id;
        this.registryKey = registryKey;
    }

    public static <T> HolderReference<T> of(Identifier id, ResourceKey<? extends Registry<T>> registryKey) {
        return new HolderReference<>(id, registryKey);
    }

    public Identifier getID() {
        return id;
    }

    public Holder<T> getHolder(Level level) {
        return getHolder(level.registryAccess());
    }

    public Holder<T> getHolder(Entity entity) {
        return getHolder(entity.level().registryAccess());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private Holder<T> getHolder(net.minecraft.core.RegistryAccess registryAccess) {
        // 26.1.2 将动态注册表读取方法改名为 lookupOrThrow，这里保留目标模组需要的泛型结果。
        Registry<T> registry = (Registry<T>) registryAccess.lookupOrThrow((ResourceKey) registryKey);
        return registry
                .get(id)
                .orElseThrow(() -> new IllegalStateException("Missing registry entry: " + id));
    }
}
