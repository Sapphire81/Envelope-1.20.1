package io.github.mortuusars.envelope.world.item.crafting.mail.serializer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.world.item.component.PackageContents;
import io.github.mortuusars.envelope.world.item.crafting.CodecRecipeSerializer;
import io.github.mortuusars.envelope.world.item.crafting.mail.MailCraftingRecipe;
import io.github.mortuusars.envelope.world.item.crafting.mail.MailRecipe;
import io.github.mortuusars.envelope.world.mail.address.type.ServiceAddress;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class MailRecipeSerializer<T extends MailCraftingRecipe> extends CodecRecipeSerializer<T> {
    public MailRecipeSerializer(Constructor<T> constructor) {
        super(RecordCodecBuilder.create(instance -> instance.group(
                ServiceAddress.DEFINITION_CODEC.fieldOf("address").forGetter(MailCraftingRecipe::getAddress),
                ingredients(PackageContents.SLOTS).fieldOf("ingredients").forGetter(MailCraftingRecipe::getIngredients),
                RESULT.fieldOf("result").forGetter(MailCraftingRecipe::getResult),
                Codec.FLOAT.optionalFieldOf("experience", 0.0f).forGetter(MailCraftingRecipe::getExperience)
        ).apply(instance, constructor::create)), MailRecipe::withId);
    }

    @FunctionalInterface
    public interface Constructor<T extends MailCraftingRecipe> {
        T create(ServiceAddress address, NonNullList<Ingredient> ingredients, ItemStack result, float experience);
    }
}
