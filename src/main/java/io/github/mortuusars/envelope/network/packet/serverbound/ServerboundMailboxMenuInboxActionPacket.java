package io.github.mortuusars.envelope.network.packet.serverbound;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.world.inventory.MailboxMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

public record ServerboundMailboxMenuInboxActionPacket(int index, MailboxMenu.MailAction action) implements IPacket {

    public static ServerboundMailboxMenuInboxActionPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ServerboundMailboxMenuInboxActionPacket(buffer.readVarInt(), buffer.readEnum(MailboxMenu.MailAction.class));
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeVarInt(index);
        buffer.writeEnum(action);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        if (!(player.containerMenu instanceof MailboxMenu menu) || !menu.stillValid(player)) {
            Envelope.LOGGER.error("Cannot handle '{}' packet: Player '{}' does not have MailboxMenu open.", "mailbox_menu_inbox_action", player);
            return;
        }

        menu.doMailAction(player, index, action);
    }
}
