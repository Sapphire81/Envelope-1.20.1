package io.github.mortuusars.envelope.event;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;

public class ServerEvents {
    public static void playerCopy(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
        if (!alive && !oldPlayer.level().getGameRules().getBoolean(GameRules.RULE_KEEPINVENTORY)) {
            transferKeptItems(oldPlayer, newPlayer);
        }
    }

    private static void transferKeptItems(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
        for (int i = 0; i < oldPlayer.getInventory().getContainerSize(); i++) {
            ItemStack item = oldPlayer.getInventory().getItem(i);

            if (item.isEmpty()) {
                continue;
            }

            CompoundTag tag = item.getTag();
            if (tag != null && tag.contains("envelope_keep_in_inventory_on_transfer")) {
                ItemStack kept = item.copy();
                kept.getOrCreateTag().remove("envelope_keep_in_inventory_on_transfer");
                if (kept.getTag().isEmpty()) kept.setTag(null);
                newPlayer.getInventory().setItem(i, kept);
            }
        }
    }
}
