package io.github.mortuusars.envelope.network.packet.clientbound;

import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.network.handler.ClientboundPacketsHandler;
import io.github.mortuusars.envelope.world.mail.address.AllAddresses;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record ClientboundOpenMailboxPlacingScreenPacket(InteractionHand hand,
                                                        BlockHitResult hitResult,
                                                        AllAddresses knownAddresses) implements IPacket {

    public static ClientboundOpenMailboxPlacingScreenPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ClientboundOpenMailboxPlacingScreenPacket(
                buffer.readEnum(InteractionHand.class),
                buffer.readBlockHitResult(),
                buffer.readWithCodec(NbtOps.INSTANCE, AllAddresses.CODEC));
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeEnum(hand);
        buffer.writeBlockHitResult(hitResult);
        buffer.writeWithCodec(NbtOps.INSTANCE, AllAddresses.CODEC, knownAddresses);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientboundPacketsHandler.handle(this));
    }
}
