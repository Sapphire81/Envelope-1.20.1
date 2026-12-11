package io.github.mortuusars.envelope.world.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public interface ApplicatorItem {
    boolean canBeAppliedTo(Player player, AbstractContainerMenu menu, Slot slot, ItemStack carried);
}
