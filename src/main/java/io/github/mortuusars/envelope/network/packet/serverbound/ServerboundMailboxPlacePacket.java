package io.github.mortuusars.envelope.network.packet.serverbound;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.world.block.mailbox.MailboxBlock;
import io.github.mortuusars.envelope.world.item.MailboxBlockItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.network.NetworkEvent;

public record ServerboundMailboxPlacePacket(InteractionHand hand, String address, BlockHitResult hitResult) implements IPacket {

    public static ServerboundMailboxPlacePacket fromBuffer(FriendlyByteBuf buffer) {
        return new ServerboundMailboxPlacePacket(
                buffer.readEnum(InteractionHand.class),
                buffer.readUtf(),
                buffer.readBlockHitResult());
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeEnum(hand);
        buffer.writeUtf(address);
        buffer.writeBlockHitResult(hitResult);
        return buffer;
    }

    @Override
    public void handle(NetworkEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player == null) {
            return;
        }
        if (!player.serverLevel().hasChunkAt(hitResult.getBlockPos())
                || hitResult.getType() != HitResult.Type.BLOCK
                || !player.canReach(hitResult.getBlockPos(), 1)
                || !player.serverLevel().mayInteract(player, hitResult.getBlockPos())) {
            return;
        }

        ItemStack mailbox = player.getItemInHand(hand);

        if (mailbox.isEmpty() || !(mailbox.getItem() instanceof MailboxBlockItem)) {
            Envelope.LOGGER.error("Cannot handle {} packet: {} is not a valid mailbox item.", "mailbox_place", mailbox);
            return;
        }

        BlockPlaceContext placement = new BlockPlaceContext(player, hand, mailbox, hitResult);
        MailboxBlock.placeBlockWithAddress(player, hand, placement, address);    }
}
