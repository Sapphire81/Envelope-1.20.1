package io.github.mortuusars.envelope.network.packet.clientbound;

import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.network.handler.ClientboundPacketsHandler;
import io.github.mortuusars.envelope.world.item.component.SealLock;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;

public record ClientboundSyncDeathLockDataPacket(List<SealLock> locks) implements IPacket {

    public static ClientboundSyncDeathLockDataPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ClientboundSyncDeathLockDataPacket(buffer.readList(buf -> SealLock.parse(buf.readUtf()).getOrThrow(false, error -> {})));
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeCollection(locks, (buf, lock) -> buf.writeUtf(lock.toString()));
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientboundPacketsHandler.handle(this));
    }
}
