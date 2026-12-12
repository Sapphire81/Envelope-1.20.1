package io.github.mortuusars.envelope.network.packet.clientbound;

import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.network.handler.ClientboundPacketsHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;

public record ClientboundMailboxMenuSetMailPacket(List<ItemStack> mail) implements IPacket {

    public static ClientboundMailboxMenuSetMailPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ClientboundMailboxMenuSetMailPacket(buffer.readList(FriendlyByteBuf::readItem));
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeCollection(mail, FriendlyByteBuf::writeItem);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientboundPacketsHandler.handle(this));
    }
}
