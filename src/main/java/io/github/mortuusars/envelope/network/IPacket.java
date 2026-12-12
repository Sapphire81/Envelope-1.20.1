package io.github.mortuusars.envelope.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public interface IPacket {
    default FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        return buffer;
    }

    default void sendToServer() {
        Packets.sendToServer(this);
    }

    default void sendToClient(ServerPlayer player) {
        Packets.sendToClient(this, player);
    }

    default void sendToAllClients() {
        Packets.sendToAllClients(this);
    }

    void handle(NetworkEvent.Context context);
}
