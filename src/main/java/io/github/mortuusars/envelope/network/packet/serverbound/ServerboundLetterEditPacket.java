package io.github.mortuusars.envelope.network.packet.serverbound;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.init.ModSoundEvents;
import io.github.mortuusars.envelope.init.ModStats;
import io.github.mortuusars.envelope.network.IPacket;
import io.github.mortuusars.envelope.world.item.LetterAndQuillItem;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.LetterAndQuillContent;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

public record ServerboundLetterEditPacket(int slot, String text, boolean fold) implements IPacket {

    public static ServerboundLetterEditPacket fromBuffer(FriendlyByteBuf buffer) {
        return new ServerboundLetterEditPacket(
                buffer.readVarInt(),
                buffer.readUtf(LetterAndQuillContent.MAX_LENGTH),
                buffer.readBoolean());
    }

    @Override
    public FriendlyByteBuf toBuffer(FriendlyByteBuf buffer) {
        buffer.writeVarInt(slot);
        buffer.writeUtf(text, LetterAndQuillContent.MAX_LENGTH);
        buffer.writeBoolean(fold);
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
                    "ServerboundLetterEditPacket", slot);
            return;
        }

        ItemStack letterAndQuill = player.getInventory().getItem(slot);
        if (!(letterAndQuill.getItem() instanceof LetterAndQuillItem)) {
            Envelope.LOGGER.error("Cannot handle {} packet: item in slot {} is not a LetterAndQuillItem.", "letter_edit", slot);
            return;
        }

        LetterAndQuillContent content = new LetterAndQuillContent(text);

        if (fold) {
            ItemStack letter = new ItemStack(ModItems.LETTER.get());
            if (!content.isEmpty()) {
                ItemData.LETTER_CONTENT.set(letter, content.toWritten());
            }

            player.level().playSound(null, player, ModSoundEvents.PAPER_CRACKLE.get(), SoundSource.PLAYERS, 1, 1);
            player.getInventory().setItem(slot, letter);
            player.awardStat(ModStats.LETTERS_FOLDED.get());
        } else {
            if (!content.isEmpty()) {
                ItemData.LETTER_AND_QUILL_CONTENT.set(letterAndQuill, content);
            } else {
                ItemData.LETTER_AND_QUILL_CONTENT.remove(letterAndQuill);
            }
        }
    }
}
