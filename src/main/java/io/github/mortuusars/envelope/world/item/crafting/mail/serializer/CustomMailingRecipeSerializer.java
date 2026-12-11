package io.github.mortuusars.envelope.world.item.crafting.mail.serializer;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.mortuusars.envelope.world.item.crafting.CodecRecipeSerializer;
import io.github.mortuusars.envelope.world.item.crafting.mail.CustomMailRecipe;
import io.github.mortuusars.envelope.world.item.crafting.mail.MailRecipe;
import io.github.mortuusars.envelope.world.mail.address.type.ServiceAddress;

public class CustomMailingRecipeSerializer<T extends CustomMailRecipe> extends CodecRecipeSerializer<T> {
    public CustomMailingRecipeSerializer(Constructor<T> constructor) {
        super(RecordCodecBuilder.create(instance -> instance.group(
                ServiceAddress.DEFINITION_CODEC.fieldOf("address").forGetter(CustomMailRecipe::getAddress)
        ).apply(instance, constructor::create)), MailRecipe::withId);
    }

    @FunctionalInterface
    public interface Constructor<T extends CustomMailRecipe> {
        T create(ServiceAddress address);
    }
}
