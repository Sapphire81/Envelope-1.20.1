package io.github.mortuusars.envelope.network.packet.serverbound;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.world.inventory.PackingMenu;
import io.github.mortuusars.envelope.world.mail.address.Address;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.Optional;

public record ServerboundPackingMenuPresetAddressPacket(Optional<Address> address) implements IPacket {

    public static ServerboundPackingMenuPresetAddressPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ServerboundPackingMenuPresetAddressPacket(buffer.readOptional(buf -> buf.readWithCodec(NbtOps.INSTANCE, Address.CODEC)));
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeOptional(address, (buf, value) -> buf.writeWithCodec(NbtOps.INSTANCE, Address.CODEC, value));
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        if (!(player.containerMenu instanceof PackingMenu packingMenu) || !packingMenu.stillValid(player)) {
            Envelope.LOGGER.error("Cannot handle {} packet: player {} does not have PackingMenu open.",
                  "ServerboundPackingMenuPresetAddressPacket", player.getScoreboardName());
            return;
        }

        packingMenu.presetAddress(address.orElse(null));
    }
}
