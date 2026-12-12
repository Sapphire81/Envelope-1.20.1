package io.github.mortuusars.envelope.mixin.shears_clearing;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.item.ApplicatorItem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShearsItem;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ShearsItem.class)
public class ShearsItemMixin implements ApplicatorItem {
    @Override
    public boolean canBeAppliedTo(Player player, AbstractContainerMenu menu, Slot slot, ItemStack carried) {
        return slot.getItem().is(Envelope.Tags.Items.MAILABLE);
    }
}
