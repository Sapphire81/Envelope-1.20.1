package io.github.mortuusars.envelope.world.item.crafting;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.Envelope;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;

public class ComponentTransferringRecipeSerializer<T extends ComponentTransferringRecipe> extends CodecRecipeSerializer<T> {
    public ComponentTransferringRecipeSerializer(String recipeName, String sourceName, RecipeConstructor<T> constructor) {
        super(RecordCodecBuilder.create(instance -> instance.group(
                CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC).forGetter(ComponentTransferringRecipe::category),
                INGREDIENT.fieldOf(sourceName).forGetter(ComponentTransferringRecipe::getSourceIngredient),
                ingredients(9).fieldOf("ingredients").forGetter(ComponentTransferringRecipe::getIngredients),
                RESULT.fieldOf("result").forGetter(ComponentTransferringRecipe::getResult)
        ).apply(instance, (category, source, ingredients, result) ->
                constructor.create(Envelope.resource(recipeName), category, source, ingredients, result))),
                (recipe, id) -> constructor.create(id, recipe.category(), recipe.getSourceIngredient(), recipe.getIngredients(), recipe.getResult()));
    }

    public ComponentTransferringRecipeSerializer(String sourceName, RecipeConstructor<T> constructor) {
        this("component_transferring", sourceName, constructor);
    }

    public ComponentTransferringRecipeSerializer(RecipeConstructor<T> constructor) {
        this("source", constructor);
    }

    @FunctionalInterface
    public interface RecipeConstructor<T extends ComponentTransferringRecipe> {
        T create(ResourceLocation id, CraftingBookCategory category, Ingredient source, NonNullList<Ingredient> ingredients, ItemStack result);
    }
}
