package io.github.mortuusars.envelope.world.item.crafting;

import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.init.ModRecipeSerializers;
import io.github.mortuusars.envelope.util.RegistryValues;
import io.github.mortuusars.envelope.world.item.SealStampItem;
import io.github.mortuusars.envelope.world.item.component.EitherHolder;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.seal.SealMaterial;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class SealStampDyeingRecipe extends CustomRecipe {
    public SealStampDyeingRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    public boolean matches(CraftingContainer input, Level level) {
        @Nullable SealStampItem stamp = null;
        ItemStack stampStack = ItemStack.EMPTY;
        @Nullable DyeItem dye = null;

        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.getItem() instanceof SealStampItem sealStampItem) {
                if (stamp != null) {
                    return false;
                }

                stamp = sealStampItem;
                stampStack = stack;
            } else if (stack.getItem() instanceof DyeItem dyeItem) {
                if (dye != null || !SealMaterial.WAX_COLORS.containsKey(dyeItem.getDyeColor())) {
                    return false;
                }

                dye = dyeItem;
            }
        }

        return stamp != null && dye != null
              && stamp.canDyeWith(stampStack, dye.getDyeColor());
    }

    public @NotNull ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        @Nullable SealStampItem stamp = null;
        ItemStack stampStack = ItemStack.EMPTY;
        @Nullable DyeItem dye = null;

        for (int i = 0; i < input.getContainerSize(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.getItem() instanceof SealStampItem sealStampItem) {
                if (stamp != null) {
                    return ItemStack.EMPTY;
                }

                stamp = sealStampItem;
                stampStack = stack;
            } else if (stack.getItem() instanceof DyeItem dyeItem) {
                if (dye != null || !SealMaterial.WAX_COLORS.containsKey(dyeItem.getDyeColor())) {
                    return ItemStack.EMPTY;
                }

                dye = dyeItem;
            }
        }

        if (stamp == null || dye == null || !stamp.canDyeWith(stampStack, dye.getDyeColor())) {
            return ItemStack.EMPTY;
        }

        ItemStack finalStampStack = stampStack;
        @Nullable DyeItem finalDye = dye;

        @Nullable ResourceKey<SealMaterial> dyedMaterialKey = SealMaterial.fromDyeColor(dye.getDyeColor());
        if (dyedMaterialKey == null) {
            return ItemStack.EMPTY;
        }

        return RegistryValues.get(dyedMaterialKey, registries)
              .map(material -> {
                  @Nullable Supplier<SealStampItem> dyedStamp = ModItems.DYED_SEAL_STAMPS.get(finalDye.getDyeColor());
                  if (dyedStamp == null) {
                      return ItemStack.EMPTY;
                  }
                  ItemStack result = ItemData.copyAs(finalStampStack, dyedStamp.get());
                  ItemData.SEAL_STAMP_MATERIAL.set(result, new EitherHolder<>(material));
                  return result;
              })
              .orElse(ItemStack.EMPTY);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.SEAL_STAMP_DYEING.get();
    }
}
