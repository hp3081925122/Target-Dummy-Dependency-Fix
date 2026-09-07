package net.mehvahdjukaar.moonlight.api.platform.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.StreamDecoder;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

// 仅用于在 Mixin 改写目标类前提供必要的接口符号。
public interface Message extends CustomPacketPayload {
    void write(RegistryFriendlyByteBuf buffer);

    void handle(Context context);

    static <T extends Message> CustomPacketPayload.TypeAndCodec<RegistryFriendlyByteBuf, T> makeType(
            ResourceLocation id, StreamDecoder<RegistryFriendlyByteBuf, T> decoder) {
        CustomPacketPayload.Type<T> type = new CustomPacketPayload.Type<>(id);
        StreamCodec<RegistryFriendlyByteBuf, T> codec = StreamCodec.of((buffer, message) -> message.write(buffer), decoder);
        return new CustomPacketPayload.TypeAndCodec<>(type, codec);
    }

    interface Context {
        NetworkDir getDirection();

        Player getSender();

        void disconnect(Component reason);
    }
}
