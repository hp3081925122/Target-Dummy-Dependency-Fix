package org.hp.target_dummy_dependency_fix.compat.platform.network;

import net.minecraft.network.FriendlyByteBuf;

public interface Message {
    void writeToBuffer(FriendlyByteBuf buffer);

    void handle(ChannelHandler.Context context);
}
