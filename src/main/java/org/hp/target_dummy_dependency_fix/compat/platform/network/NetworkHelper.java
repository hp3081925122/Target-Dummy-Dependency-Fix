package org.hp.target_dummy_dependency_fix.compat.platform.network;

import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.hp.target_dummy_dependency_fix.compat.CompatEventBus;

// 适配目标模组的 NeoForge 自定义载荷注册与发送。
public final class NetworkHelper {
    private NetworkHelper() {
    }

    public static void addNetworkRegistration(Consumer<RegisterMessagesEvent> listener, int protocolVersion) {
        CompatEventBus.get().addListener((RegisterPayloadHandlersEvent event) -> {
            PayloadRegistrar registrar = event.registrar(String.valueOf(protocolVersion));
            listener.accept(new RegisterMessagesEventImpl(registrar));
        });
    }

    public static void sendToClientPlayer(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToAllClientPlayersTrackingEntity(Entity entity, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayersTrackingEntity(entity, payload);
    }

    public interface RegisterMessagesEvent {
        void registerClientBound(CustomPacketPayload.TypeAndCodec<RegistryFriendlyByteBuf, ?> payload);

        void registerServerBound(CustomPacketPayload.TypeAndCodec<RegistryFriendlyByteBuf, ?> payload);
    }

    private static final class RegisterMessagesEventImpl implements RegisterMessagesEvent {
        private final PayloadRegistrar registrar;

        private RegisterMessagesEventImpl(PayloadRegistrar registrar) {
            this.registrar = registrar;
        }

        @Override
        @SuppressWarnings({"rawtypes", "unchecked"})
        public void registerClientBound(CustomPacketPayload.TypeAndCodec<RegistryFriendlyByteBuf, ?> payload) {
            CustomPacketPayload.TypeAndCodec<RegistryFriendlyByteBuf, Message> typed =
                    (CustomPacketPayload.TypeAndCodec) payload;
            registrar.playToClient(typed.type(), typed.codec(), (message, context) ->
                    message.handle(new MessageContext(context)));
        }

        @Override
        @SuppressWarnings({"rawtypes", "unchecked"})
        public void registerServerBound(CustomPacketPayload.TypeAndCodec<RegistryFriendlyByteBuf, ?> payload) {
            CustomPacketPayload.TypeAndCodec<RegistryFriendlyByteBuf, Message> typed =
                    (CustomPacketPayload.TypeAndCodec) payload;
            registrar.playToServer(typed.type(), typed.codec(), (message, context) ->
                    message.handle(new MessageContext(context)));
        }
    }

    private static final class MessageContext implements Message.Context {
        private final net.neoforged.neoforge.network.handling.IPayloadContext delegate;

        private MessageContext(net.neoforged.neoforge.network.handling.IPayloadContext delegate) {
            this.delegate = delegate;
        }

        @Override
        public NetworkDir getDirection() {
            return delegate.flow().isClientbound() ? NetworkDir.PLAY_TO_CLIENT : NetworkDir.PLAY_TO_SERVER;
        }

        @Override
        public net.minecraft.world.entity.player.Player getSender() {
            return delegate.player();
        }

        @Override
        public void disconnect(net.minecraft.network.chat.Component reason) {
            delegate.disconnect(reason);
        }
    }
}
