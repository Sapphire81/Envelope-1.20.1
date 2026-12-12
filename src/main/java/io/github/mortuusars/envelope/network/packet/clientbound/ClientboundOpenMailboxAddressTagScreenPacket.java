package io.github.mortuusars.envelope.network.packet.clientbound;

import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.network.handler.ClientboundPacketsHandler;
import io.github.mortuusars.envelope.world.mail.address.AllAddresses;
import io.github.mortuusars.envelope.world.mail.address.type.BlockAddress;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record ClientboundOpenMailboxAddressTagScreenPacket(InteractionHand hand,
                                                           AllAddresses knownAddresses,
                                                           BlockPos pos,
                                                           BlockAddress currentAddress) implements IPacket {

    public static ClientboundOpenMailboxAddressTagScreenPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ClientboundOpenMailboxAddressTagScreenPacket(
                buffer.readEnum(InteractionHand.class),
                buffer.readWithCodec(NbtOps.INSTANCE, AllAddresses.CODEC),
                buffer.readBlockPos(),
                buffer.readWithCodec(NbtOps.INSTANCE, BlockAddress.CODEC.codec()));
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeEnum(hand);
        buffer.writeWithCodec(NbtOps.INSTANCE, AllAddresses.CODEC, knownAddresses);
        buffer.writeBlockPos(pos);
        buffer.writeWithCodec(NbtOps.INSTANCE, BlockAddress.CODEC.codec(), currentAddress);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientboundPacketsHandler.handle(this));
    }
}
