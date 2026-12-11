package io.github.mortuusars.envelope.world.item.crafting;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.function.BiFunction;

public class CodecRecipeSerializer<T extends Recipe<?>> implements RecipeSerializer<T> {
    public static final Codec<Ingredient> INGREDIENT = Codec.PASSTHROUGH.comapFlatMap(encoded -> {
        try {
            return DataResult.success(Ingredient.fromJson(encoded.convert(JsonOps.INSTANCE).getValue(), false));
        } catch (RuntimeException error) {
            return DataResult.error(error::getMessage);
        }
    }, ingredient -> new Dynamic<>(JsonOps.INSTANCE, ingredient.toJson()));

    public static final Codec<ItemStack> RESULT = Codec.PASSTHROUGH.comapFlatMap(encoded -> {
        try {
            JsonObject json = encoded.convert(JsonOps.INSTANCE).getValue().getAsJsonObject();
            if (json.has("item")) {
                return DataResult.success(ShapedRecipe.itemStackFromJson(json));
            }
            if (json.has("count") && !json.has("Count")) {
                json = json.deepCopy();
                json.add("Count", json.get("count"));
            }
            return ItemStack.CODEC.parse(JsonOps.INSTANCE, json);
        } catch (RuntimeException error) {
            return DataResult.error(error::getMessage);
        }
    }, stack -> new Dynamic<>(JsonOps.INSTANCE, ItemStack.CODEC.encodeStart(JsonOps.INSTANCE, stack)
            .getOrThrow(false, error -> { throw new JsonSyntaxException(error); })));

    private final Codec<T> codec;
    private final BiFunction<T, ResourceLocation, T> withId;

    public CodecRecipeSerializer(Codec<T> codec, BiFunction<T, ResourceLocation, T> withId) {
        this.codec = codec;
        this.withId = withId;
    }

    public static Codec<NonNullList<Ingredient>> ingredients(int maximum) {
        return INGREDIENT.listOf().comapFlatMap(values -> {
            if (values.isEmpty() || values.size() > maximum) {
                return DataResult.error(() -> "Expected 1 to " + maximum + " ingredients");
            }
            return DataResult.success(NonNullList.of(Ingredient.EMPTY, values.toArray(Ingredient[]::new)));
        }, values -> values);
    }

    public JsonObject encode(T recipe) {
        return codec.encodeStart(JsonOps.INSTANCE, recipe).getOrThrow(false, error -> {
            throw new JsonSyntaxException(error);
        }).getAsJsonObject();
    }

    @Override
    public T fromJson(ResourceLocation id, JsonObject json) {
        return withId.apply(codec.parse(JsonOps.INSTANCE, json).getOrThrow(false, error -> {
            throw new JsonSyntaxException(id + ": " + error);
        }), id);
    }

    @Override
    public T fromNetwork(ResourceLocation id, FriendlyByteBuf buffer) {
        return withId.apply(buffer.readWithCodec(NbtOps.INSTANCE, codec), id);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, T recipe) {
        buffer.writeWithCodec(NbtOps.INSTANCE, codec, recipe);
    }
}
