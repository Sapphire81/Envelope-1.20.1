package io.github.mortuusars.envelope.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

public interface IPacket {
    default FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        return buffer;
    }

    void handle(NetworkEvent.Context context);
}
