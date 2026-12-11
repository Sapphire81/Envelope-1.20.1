package io.github.mortuusars.envelope.world.item.crafting;

import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.init.ModRecipeSerializers;
import io.github.mortuusars.envelope.world.item.LetterAndQuillItem;
import io.github.mortuusars.envelope.world.item.LetterItem;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.mail.Mail;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LetterCloningRecipe extends CustomRecipe {
	public LetterCloningRecipe(ResourceLocation id, CraftingBookCategory category) {
		super(id, category);
	}

	public boolean matches(CraftingContainer input, Level level) {
		int copies = 0;
		ItemStack sourceStack = ItemStack.EMPTY;

		for (ItemStack stack : input.getItems()) {
            if (stack.isEmpty()) {
				continue;
            }

            if (stack.getItem() instanceof LetterItem) {
                if (!sourceStack.isEmpty()) {
                    return false;
                }
                sourceStack = stack;
            } else {
                if (!(stack.getItem() instanceof LetterAndQuillItem)) {
                    return false;
                }

                copies++;
            }
        }

		return !sourceStack.isEmpty() && copies > 0;
	}

	public @NotNull ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
		int copies = 0;
		ItemStack sourceStack = ItemStack.EMPTY;

		for (ItemStack stack : input.getItems()) {
            if (stack.isEmpty()) {
				continue;
            }

			if (stack.getItem() instanceof LetterItem) {
                if (!sourceStack.isEmpty()) {
                    return ItemStack.EMPTY;
                }

                sourceStack = stack;
            } else {
				if (!(stack.getItem() instanceof LetterAndQuillItem)) {
                    return ItemStack.EMPTY;
                }

                copies++;
            }
        }

		if (!sourceStack.isEmpty() && copies > 0) {
			return Mail.of(ModItems.LETTER)
				.name((sourceStack.hasCustomHoverName() ? sourceStack.getHoverName() : null))
				.letterContent(ItemData.LETTER_CONTENT.get(sourceStack))
				.itemStack();
		}

        return ItemStack.EMPTY;
    }

	public @NotNull NonNullList<ItemStack> getRemainingItems(CraftingContainer input) {
		NonNullList<ItemStack> items = NonNullList.withSize(input.getContainerSize(), ItemStack.EMPTY);

		for (int i = 0; i < items.size(); i++) {
			ItemStack stack = input.getItem(i);
			@Nullable Item remainingItem = stack.getItem().getCraftingRemainingItem();
			if (remainingItem != null) {
				items.set(i, new ItemStack(remainingItem));
			} else if (stack.getItem() instanceof LetterItem) {
				items.set(i, stack.copyWithCount(1));
				break;
			}
		}

		return items;
	}

	@Override
	public @NotNull RecipeSerializer<?> getSerializer() {
		return ModRecipeSerializers.LETTER_CLONING.get();
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width >= 3 && height >= 3;
	}
}
