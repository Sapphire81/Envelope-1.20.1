package io.github.mortuusars.envelope.network.packet.clientbound;

import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.network.handler.ClientboundPacketsHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Updates the client when mail is removed from the storage by hopper or something.
 */
public record ClientboundMailboxMenuMailRemovedPacket(int slot) implements IPacket {

    public static ClientboundMailboxMenuMailRemovedPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ClientboundMailboxMenuMailRemovedPacket(buffer.readVarInt());
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeVarInt(slot);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientboundPacketsHandler.handle(this));
    }
}
