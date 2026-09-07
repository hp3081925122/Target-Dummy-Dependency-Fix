package org.hp.target_dummy_dependency_fix.compat.platform;

import java.util.function.Consumer;
import java.util.function.Supplier;
import org.hp.target_dummy_dependency_fix.compat.CompatEventBus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;

public final class ClientHelper {
    private ClientHelper() {
    }

    // 将客户端世界访问隔离在客户端辅助类中，公共兼容层不直接引用客户端类型。
    public static RegistryAccess getRegistryAccess() {
        var level = Minecraft.getInstance().level;
        // 世界尚未同步或已经退出时明确报错，避免返回空注册表掩盖调用时序问题。
        if (level == null) {
            throw new IllegalStateException("Cannot resolve client registries without an active world");
        }
        return level.registryAccess();
    }

    public static void addModelLayerRegistration(Consumer<ModelLayerEvent> listener) {
        CompatEventBus.get().addListener((EntityRenderersEvent.RegisterLayerDefinitions event) ->
                listener.accept(event::registerLayerDefinition));
    }

    public static void addEntityRenderersRegistration(Consumer<EntityRendererEvent> listener) {
        CompatEventBus.get().addListener((EntityRenderersEvent.RegisterRenderers event) ->
                listener.accept(event::registerEntityRenderer));
    }

    public static void addParticleRegistration(Consumer<ParticleEvent> listener) {
        CompatEventBus.get().addListener((RegisterParticleProvidersEvent event) ->
                listener.accept((type, factory) -> registerParticle(event, type, factory)));
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void registerParticle(RegisterParticleProvidersEvent event, ParticleType<?> type, ParticleFactory factory) {
        event.registerSpriteSet((ParticleType) type, sprites -> (ParticleProvider) factory.create(sprites));
    }

    public interface ModelLayerEvent {
        void register(ModelLayerLocation location, Supplier<LayerDefinition> definition);
    }

    public interface EntityRendererEvent {
        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> renderer);
    }

    public interface ParticleEvent {
        void register(ParticleType<?> type, ParticleFactory factory);
    }

    public interface ParticleFactory {
        ParticleProvider<?> create(SpriteSet sprites);
    }
}
