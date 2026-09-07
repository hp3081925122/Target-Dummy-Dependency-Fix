package org.hp.target_dummy_dependency_fix.compat.misc;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

// 兼容目标模组对动态注册表条目的引用。
public final class HolderReference<T> {
    private final ResourceLocation id;
    private final ResourceKey<? extends Registry<T>> registryKey;

    private HolderReference(ResourceLocation id, ResourceKey<? extends Registry<T>> registryKey) {
        this.id = id;
        this.registryKey = registryKey;
    }

    public static <T> HolderReference<T> of(ResourceLocation id, ResourceKey<? extends Registry<T>> registryKey) {
        return new HolderReference<>(id, registryKey);
    }

    public ResourceLocation getID() {
        return id;
    }

    public Holder<T> getHolder(Level level) {
        return getHolder(level.registryAccess());
    }

    public Holder<T> getHolder(Entity entity) {
        return getHolder(entity.level().registryAccess());
    }

    private Holder<T> getHolder(net.minecraft.core.RegistryAccess registryAccess) {
        return registryAccess.registryOrThrow(registryKey)
                .getHolder(ResourceKey.create(registryKey, id))
                .orElseThrow(() -> new IllegalStateException("Missing registry entry: " + id));
    }
}
