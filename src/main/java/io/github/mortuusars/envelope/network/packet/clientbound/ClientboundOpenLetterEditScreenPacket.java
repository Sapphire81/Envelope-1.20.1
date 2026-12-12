package io.github.mortuusars.envelope.network.packet.clientbound;

import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.network.handler.ClientboundPacketsHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record ClientboundOpenLetterEditScreenPacket(InteractionHand hand) implements IPacket {

    public static ClientboundOpenLetterEditScreenPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ClientboundOpenLetterEditScreenPacket(buffer.readEnum(InteractionHand.class));
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeEnum(hand);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientboundPacketsHandler.handle(this));
    }
}
