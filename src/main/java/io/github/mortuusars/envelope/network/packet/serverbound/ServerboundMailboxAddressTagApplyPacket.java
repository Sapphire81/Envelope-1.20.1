package io.github.mortuusars.envelope.network.packet.serverbound;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.world.block.mailbox.MailboxBlock;
import io.github.mortuusars.envelope.world.item.AddressTagItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.network.NetworkEvent;

public record ServerboundMailboxAddressTagApplyPacket(InteractionHand hand, String addressId, BlockPos pos) implements IPacket {

    public static ServerboundMailboxAddressTagApplyPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ServerboundMailboxAddressTagApplyPacket(
                buffer.readEnum(InteractionHand.class),
                buffer.readUtf(),
                buffer.readBlockPos());
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeEnum(hand);
        buffer.writeUtf(addressId);
        buffer.writeBlockPos(pos);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        if (!player.serverLevel().hasChunkAt(pos) || !player.canReach(pos, 1)
                || !player.serverLevel().mayInteract(player, pos)) {
            return;
        }

        ItemStack tag = player.getItemInHand(hand);

        if (!(tag.getItem() instanceof AddressTagItem)) {
            Envelope.LOGGER.error("Cannot handle {} packet: item in hand is not an AddressTagItem, but {}.", "mailbox_address_tag_apply", tag);
            return;
        }

        BlockState state = player.level().getBlockState(pos);
        if (!(state.getBlock() instanceof MailboxBlock block)) {
            Envelope.LOGGER.error("Cannot handle {} packet: block at pos [{}] is not a MailboxBlock", "mailbox_address_tag_apply", pos);
            return;
        }

        block.changeAddress(player, pos, hand, addressId);    }
}
