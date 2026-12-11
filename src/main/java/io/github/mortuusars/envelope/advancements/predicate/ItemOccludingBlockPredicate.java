package io.github.mortuusars.envelope.advancements.predicate;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

public final class ItemOccludingBlockPredicate implements Predicate<ItemStack> {
    public static final ItemOccludingBlockPredicate INSTANCE = new ItemOccludingBlockPredicate();

    private ItemOccludingBlockPredicate() {
    }

    @Override
    public boolean test(ItemStack stack) {
        return stack.getItem() instanceof BlockItem item && item.getBlock().defaultBlockState().canOcclude();
    }
}
