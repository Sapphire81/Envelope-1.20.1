package io.github.mortuusars.envelope.world.item.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.init.ModRecipeSerializers;
import io.github.mortuusars.envelope.integration.DyeDepot;
import io.github.mortuusars.envelope.util.RegistryValues;
import io.github.mortuusars.envelope.world.item.SealStampItem;
import io.github.mortuusars.envelope.world.item.component.EitherHolder;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import io.github.mortuusars.envelope.world.item.component.seal.SealMaterial;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class SealStampDyeingRecipe extends CustomRecipe {
    private static final ResourceLocation DEFAULT_ID = Envelope.resource("seal_stamp_dyeing");
    public static final Codec<SealStampDyeingRecipe> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            StringRepresentable.fromEnum(CraftingBookCategory::values).optionalFieldOf("category", CraftingBookCategory.MISC)
                    .forGetter(SealStampDyeingRecipe::category),
            Codec.STRING.optionalFieldOf("dye").forGetter(recipe -> recipe.dye)
    ).apply(instance, (category, dye) -> new SealStampDyeingRecipe(DEFAULT_ID, category, dye)));

    private final Optional<String> dye;

    public SealStampDyeingRecipe(ResourceLocation id, CraftingBookCategory category, Optional<String> dye) {
        super(id, category);
        this.dye = dye;
    }

    public SealStampDyeingRecipe withId(ResourceLocation id) {
        return new SealStampDyeingRecipe(id, category(), dye);
    }

    @Override
    public boolean matches(CraftingContainer input, Level level) {
        return findIngredients(input) != null;
    }

    @Override
    public @NotNull ItemStack assemble(CraftingContainer input, RegistryAccess registries) {
        Ingredients ingredients = findIngredients(input);
        if (ingredients == null) {
            return ItemStack.EMPTY;
        }

        DyeColor color = ingredients.color();
        return RegistryValues.get(SealMaterial.fromDyeColor(color), registries)
                .map(material -> {
                    ItemStack result = ItemData.copyAs(ingredients.stamp(), ModItems.DYED_SEAL_STAMPS.get(color).get());
                    ItemData.SEAL_STAMP_MATERIAL.set(result, new EitherHolder<>(material));
                    return result;
                })
                .orElse(ItemStack.EMPTY);
    }

    private @Nullable Ingredients findIngredients(CraftingContainer input) {
        ItemStack stamp = ItemStack.EMPTY;
        DyeColor color = null;

        for (int slot = 0; slot < input.getContainerSize(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }

            if (stamp.isEmpty() && stack.getItem() instanceof SealStampItem) {
                stamp = stack;
            } else if (color == null && stack.getItem() instanceof DyeItem dyeItem) {
                color = dyeItem.getDyeColor();
            } else {
                return null;
            }
        }

        if (color == null || !ModItems.DYED_SEAL_STAMPS.containsKey(color)
                || !(stamp.getItem() instanceof SealStampItem sealStamp) || !sealStamp.canDyeWith(stamp, color)) {
            return null;
        }

        boolean matches = dye.isPresent() ? dye.get().equals(color.getSerializedName()) : !DyeDepot.isDyeDepotColor(color);
        return matches ? new Ingredients(stamp, color) : null;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public @NotNull RecipeSerializer<?> getSerializer() {
        return ModRecipeSerializers.SEAL_STAMP_DYEING.get();
    }

    private record Ingredients(ItemStack stamp, DyeColor color) {
    }
}
