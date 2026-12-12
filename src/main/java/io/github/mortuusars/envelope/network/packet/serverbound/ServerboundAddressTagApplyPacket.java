package io.github.mortuusars.envelope.network.packet.serverbound;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.world.item.AddressTagItem;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.mail.address.Address;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.Optional;

public record ServerboundAddressTagApplyPacket(int slot, Optional<Address> address) implements IPacket {

    public static ServerboundAddressTagApplyPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ServerboundAddressTagApplyPacket(buffer.readVarInt(), buffer.readOptional(buf -> buf.readWithCodec(NbtOps.INSTANCE, Address.CODEC)));
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeVarInt(slot);
        buffer.writeOptional(address, (buf, value) -> buf.writeWithCodec(NbtOps.INSTANCE, Address.CODEC, value));
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        if (slot != player.getInventory().selected && slot != Inventory.SLOT_OFFHAND) {
            Envelope.LOGGER.error("Cannot handle {} packet: slot {} is not held by the player.",
                    "ServerboundAddressTagApplyPacket", slot);
            return;
        }

        ItemStack tag = player.getInventory().getItem(slot);

        if (tag.getItem() instanceof AddressTagItem) {
            address.ifPresentOrElse(
                    value -> ItemData.ADDRESS_TAG_ADDRESS.set(tag, value),
                    () -> ItemData.ADDRESS_TAG_ADDRESS.remove(tag));
        }
    }
}
