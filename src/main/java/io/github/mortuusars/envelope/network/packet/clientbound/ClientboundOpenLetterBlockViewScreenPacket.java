package io.github.mortuusars.envelope.network.packet.clientbound;

import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.network.handler.ClientboundPacketsHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public record ClientboundOpenLetterBlockViewScreenPacket(ItemStack letter, BlockPos pos) implements IPacket {

    public static ClientboundOpenLetterBlockViewScreenPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ClientboundOpenLetterBlockViewScreenPacket(buffer.readItem(), buffer.readBlockPos());
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeItem(letter);
        buffer.writeBlockPos(pos);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientboundPacketsHandler.handle(this));
    }
}
