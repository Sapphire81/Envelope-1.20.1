package io.github.mortuusars.envelope.world.item.crafting.mail;

import io.github.mortuusars.envelope.init.ModRecipeSerializers;
import io.github.mortuusars.envelope.world.mail.address.type.ServiceAddress;
import net.minecraft.core.NonNullList;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import java.util.function.Consumer;

public class MailCraftingRecipeBuilder extends MailRecipeBuilder {
    private final NonNullList<Ingredient> ingredients = NonNullList.create();
    private ItemStack result = ItemStack.EMPTY;
    private float experience;

    public MailCraftingRecipeBuilder(ServiceAddress address) {
        super(address);
    }

    @Override
    public ItemStack getResult() {
        return result;
    }

    public MailCraftingRecipeBuilder forResult(ItemStack result) {
        this.result = result;
        return this;
    }

    public MailCraftingRecipeBuilder forResult(ItemLike item, int count) {
        this.result = new ItemStack(item, count);
        return this;
    }

    public MailCraftingRecipeBuilder forResult(ItemLike item) {
        this.result = new ItemStack(item, 1);
        return this;
    }

    public MailCraftingRecipeBuilder requires(Ingredient ingredient) {
        ingredients.add(ingredient);
        return this;
    }

    public MailCraftingRecipeBuilder requires(Ingredient ingredient, int quantity) {
        for (int i = 0; i < quantity; i++) {
            ingredients.add(ingredient);
        }
        return this;
    }

    public MailCraftingRecipeBuilder experience(float experience) {
        this.experience = experience;
        return this;
    }

    public void save(Consumer<FinishedRecipe> output, ResourceLocation id) {
        MailCraftingRecipe recipe = new MailCraftingRecipe(getAddress(), ingredients, result, experience);
        recipe.setId(id);
        output.accept(new FinishedRecipe() {
            @Override
            public void serializeRecipeData(com.google.gson.JsonObject json) {
                ModRecipeSerializers.MAIL_CRAFTING.get().encode(recipe).entrySet()
                        .forEach(entry -> json.add(entry.getKey(), entry.getValue()));
            }

            @Override
            public ResourceLocation getId() {
                return id;
            }

            @Override
            public net.minecraft.world.item.crafting.RecipeSerializer<?> getType() {
                return recipe.getSerializer();
            }

            @Override
            public com.google.gson.JsonObject serializeAdvancement() {
                return null;
            }

            @Override
            public ResourceLocation getAdvancementId() {
                return null;
            }
        });
    }
}
