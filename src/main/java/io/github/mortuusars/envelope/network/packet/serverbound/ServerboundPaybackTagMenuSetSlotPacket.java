package io.github.mortuusars.envelope.network.packet.serverbound;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.world.inventory.PaybackTagMenu;
import io.github.mortuusars.envelope.world.inventory.slot.GhostSlot;
import io.github.mortuusars.envelope.world.item.component.PaybackRequest;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public record ServerboundPaybackTagMenuSetSlotPacket(int slotIndex, ItemStack item) implements IPacket {

    public static ServerboundPaybackTagMenuSetSlotPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ServerboundPaybackTagMenuSetSlotPacket(buffer.readVarInt(), buffer.readItem());
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeVarInt(slotIndex);
        buffer.writeItem(item);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        if (!(player.containerMenu instanceof PaybackTagMenu menu) || !menu.stillValid(player)) {
            Envelope.LOGGER.error("Cannot handle {} packet from {}: Player does not have PaybackTagMenu open.",
                  "ServerboundPaybackTagMenuSetSlotPacket", player.getScoreboardName());
            return;
        }

        if (slotIndex < 0 || slotIndex >= PaybackRequest.SLOTS) {
            Envelope.LOGGER.error("Cannot handle {} packet from {}: slot {} is not held by the player.",
                    "ServerboundPaybackTagMenuSetSlotPacket", player.getScoreboardName(), slotIndex, PaybackRequest.SLOTS);
            return;
        }

        if (menu.getSlot(slotIndex) instanceof GhostSlot slot && (item.isEmpty() || slot.canContain(item))) {
            slot.setByPlayer(item.isEmpty() ? ItemStack.EMPTY : item.copyWithCount(Math.min(item.getCount(), item.getMaxStackSize())));
        }
    }
}
