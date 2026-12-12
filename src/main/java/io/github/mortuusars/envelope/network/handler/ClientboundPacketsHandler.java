package io.github.mortuusars.envelope.network.handler;

import io.github.mortuusars.envelope.client.gui.screen.*;
import io.github.mortuusars.envelope.init.ModSoundEvents;
import io.github.mortuusars.envelope.network.packet.clientbound.*;
import io.github.mortuusars.envelope.world.inventory.MailboxMenu;
import io.github.mortuusars.envelope.world.item.AddressTagItem;
import io.github.mortuusars.envelope.world.item.LetterAndQuillItem;
import io.github.mortuusars.envelope.world.item.LetterItem;
import io.github.mortuusars.envelope.world.item.MailboxBlockItem;
import io.github.mortuusars.envelope.world.level.saveddata.SealLocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

public class ClientboundPacketsHandler {
    public static void handle(ClientboundOpenLetterEditScreenPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack itemInHand = player.getItemInHand(packet.hand());
        if (itemInHand.getItem() instanceof LetterAndQuillItem) {
            Minecraft.getInstance().setScreen(new LetterEditScreen(itemInHand, packet.hand()));
        }
    }

    public static void handle(ClientboundOpenLetterViewScreenPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        ItemStack itemInHand = player.getItemInHand(packet.hand());
        if (itemInHand.getItem() instanceof LetterItem) {
            Minecraft.getInstance().setScreen(new LetterViewScreen(itemInHand, packet.hand()));
        }
    }

    public static void handle(ClientboundOpenLetterBlockViewScreenPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Minecraft.getInstance().setScreen(new LetterBlockViewScreen(packet.letter(), packet.pos()));
    }

    public static void handle(ClientboundOpenAddressTagScreenPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (player.getItemInHand(packet.hand()).getItem() instanceof AddressTagItem) {
            AddressTagScreen screen = new AddressTagScreen(packet.hand(), packet.knownAddresses(),
                  Component.translatable("gui.envelope.address_tag.title"));
            Minecraft.getInstance().setScreen(screen);
        }
    }

    public static void handle(ClientboundOpenMailboxPlacingScreenPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (player.getItemInHand(packet.hand()).getItem() instanceof MailboxBlockItem) {
            MailboxPlacingScreen screen = new MailboxPlacingScreen(packet.hand(), packet.knownAddresses(),
                  packet.hitResult(), Component.translatable("gui.envelope.mailbox_choose_address.title"));
            Minecraft.getInstance().setScreen(screen);
        }
    }

    public static void handle(ClientboundOpenMailboxAddressTagScreenPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (player.getItemInHand(packet.hand()).getItem() instanceof AddressTagItem) {
            MailboxChangeAddressScreen screen = new MailboxChangeAddressScreen(packet.hand(),
                  packet.knownAddresses(), packet.pos(), packet.currentAddress(),
                  Component.translatable("gui.envelope.mailbox_change_address.title"));
            Minecraft.getInstance().setScreen(screen);
        }
    }
    public static void handle(ClientboundMailboxHasNewMailPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.containerMenu instanceof MailboxMenu menu) {
            menu.setHasNewMail(true);
            player.level().playLocalSound(player.getX(), player.getY(), player.getZ(),
                    ModSoundEvents.MAILBOX_UI_MAIL_RECEIVE.get(), SoundSource.BLOCKS, 0.75f, 1f, false);
        }
    }

    public static void handle(ClientboundMailboxMenuSetMailPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.containerMenu instanceof MailboxMenu menu) {
            menu.setMail(packet.mail());
        }
    }

    public static void handle(ClientboundMailboxMenuMailRemovedPacket packet) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && player.containerMenu instanceof MailboxMenu menu) {
            menu.onMailRemoved(packet.slot());
        }
    }

    public static void handle(ClientboundSyncDeathLockDataPacket packet) {
        var level = Minecraft.getInstance().level;
        if (level != null) {
            SealLocks.setClientData(level, packet.locks());
        }
    }
}
