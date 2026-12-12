package io.github.mortuusars.envelope.network.packet.clientbound;

import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.network.handler.ClientboundPacketsHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public class ClientboundMailboxHasNewMailPacket implements IPacket {
    public static final ClientboundMailboxHasNewMailPacket INSTANCE = new ClientboundMailboxHasNewMailPacket();
    private ClientboundMailboxHasNewMailPacket() {
    }

    public static ClientboundMailboxHasNewMailPacket fromBuffer(FriendlyByteBuf buffer) {
        return INSTANCE;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientboundPacketsHandler.handle(this));
    }
}

