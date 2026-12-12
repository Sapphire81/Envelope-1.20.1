package io.github.mortuusars.envelope.network.packet.serverbound;

import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.network.NetworkEvent;

public record ServerboundItemClosedPacket(int slot) implements IPacket {

    public static ServerboundItemClosedPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ServerboundItemClosedPacket(buffer.readVarInt());
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeVarInt(slot);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        if (slot != player.getInventory().selected && slot != Inventory.SLOT_OFFHAND) {
            return;
        }
        if (ItemData.OPEN.has(player.getInventory().getItem(slot))) {
            ItemData.OPEN.remove(player.getInventory().getItem(slot));
            player.resetAttackStrengthTicker();
        }
    }
}
