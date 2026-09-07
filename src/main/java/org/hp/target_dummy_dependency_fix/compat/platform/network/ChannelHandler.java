package org.hp.target_dummy_dependency_fix.compat.platform.network;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public abstract class ChannelHandler {
    protected final String name;

    protected ChannelHandler(String modId) {
        this.name = modId;
    }

    public static ChannelHandler createChannel(ResourceLocation id) {
        return new ForgeChannelHandler(id.getNamespace(), () -> 1);
    }

    public abstract <T extends Message> void register(NetworkDir direction, Class<T> messageType, Function<FriendlyByteBuf, T> decoder);

    public interface Context {
        NetworkDir getDirection();

        Player getSender();

        void disconnect(Component reason);
    }

    public abstract void sendToClientPlayer(ServerPlayer player, Message message);

    public abstract void sentToAllClientPlayersTrackingEntity(Entity entity, Message message);

    private static final class ForgeChannelHandler extends ChannelHandler {
        private final SimpleChannel channel;
        private final IntSupplier version;
        private int nextMessageId;

        private ForgeChannelHandler(String modId, IntSupplier version) {
            super(modId);
            this.version = version;
            Supplier<String> protocolVersion = () -> String.valueOf(this.version.getAsInt());
            this.channel = NetworkRegistry.newSimpleChannel(
                    new ResourceLocation(modId, "channel"),
                    protocolVersion,
                    protocolVersion.get()::equals,
                    protocolVersion.get()::equals
            );
        }

        @Override
        public <T extends Message> void register(NetworkDir direction, Class<T> messageType, Function<FriendlyByteBuf, T> decoder) {
            NetworkDirection forgeDirection = direction == NetworkDir.PLAY_TO_CLIENT
                    ? NetworkDirection.PLAY_TO_CLIENT
                    : NetworkDirection.PLAY_TO_SERVER;
            channel.registerMessage(
                    nextMessageId++,
                    messageType,
                    Message::writeToBuffer,
                    decoder,
                    this::consume,
                    Optional.of(forgeDirection)
            );
        }

        // 在游戏线程处理目标模组的网络消息。
        private <T extends Message> void consume(T message, Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> message.handle(new ContextWrapper(context)));
            context.setPacketHandled(true);
        }

        @Override
        public void sendToClientPlayer(ServerPlayer player, Message message) {
            channel.send(PacketDistributor.PLAYER.with(() -> player), message);
        }

        @Override
        public void sentToAllClientPlayersTrackingEntity(Entity entity, Message message) {
            if (!entity.level().isClientSide) {
                channel.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), message);
            }
        }
    }

    private static final class ContextWrapper implements Context {
        private final NetworkEvent.Context delegate;

        private ContextWrapper(NetworkEvent.Context delegate) {
            this.delegate = delegate;
        }

        @Override
        public NetworkDir getDirection() {
            return delegate.getDirection() == NetworkDirection.PLAY_TO_CLIENT
                    ? NetworkDir.PLAY_TO_CLIENT
                    : NetworkDir.PLAY_TO_SERVER;
        }

        @Override
        public Player getSender() {
            return delegate.getSender();
        }

        @Override
        public void disconnect(Component reason) {
            delegate.getNetworkManager().disconnect(reason);
        }
    }
}
