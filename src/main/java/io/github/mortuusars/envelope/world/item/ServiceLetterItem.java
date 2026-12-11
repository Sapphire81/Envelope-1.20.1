package io.github.mortuusars.envelope.world.item;

import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.ServiceLetterMeaning;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

public class ServiceLetterItem extends LetterItem {
    public ServiceLetterItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public @NotNull Component getName(ItemStack stack) {
        ServiceLetterMeaning meaning = ItemData.SERVICE_LETTER_MEANING.get(stack);
        if (meaning != null) {
            return meaning.translate();
        }
        return super.getName(stack);
    }

    public ItemLike getSealedItem() {
        return ModItems.SEALED_SERVICE_LETTER.get();
    }
}
