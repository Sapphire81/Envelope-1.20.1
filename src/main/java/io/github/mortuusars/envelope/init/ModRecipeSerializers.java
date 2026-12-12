package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.item.crafting.*;
import io.github.mortuusars.envelope.world.item.crafting.mail.*;
import io.github.mortuusars.envelope.world.item.crafting.mail.serializer.MailRecipeSerializer;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipeSerializers {
    private static final DeferredRegister<RecipeSerializer<?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, Envelope.ID);

    public static final RegistryObject<RecipeSerializer<LetterCloningRecipe>> LETTER_CLONING = REGISTER.register(
          "crafting_special_letter_cloning", () -> new SimpleCraftingRecipeSerializer<>(LetterCloningRecipe::new));
    public static final RegistryObject<RecipeSerializer<AddressTagApplicationRecipe>> ADDRESS_TAG_APPLICATION = REGISTER.register(
          "crafting_special_address_tag_application", () -> new SimpleCraftingRecipeSerializer<>(AddressTagApplicationRecipe::new));
    public static final RegistryObject<RecipeSerializer<PaybackTagApplicationRecipe>> PAYBACK_TAG_APPLICATION = REGISTER.register(
          "crafting_special_payback_tag_application", () -> new SimpleCraftingRecipeSerializer<>(PaybackTagApplicationRecipe::new));
    public static final RegistryObject<RecipeSerializer<SealStampDyeingRecipe>> SEAL_STAMP_DYEING = REGISTER.register(
          "crafting_special_seal_stamp_dyeing", () -> new CodecRecipeSerializer<>(SealStampDyeingRecipe.CODEC, SealStampDyeingRecipe::withId));

    public static final RegistryObject<RecipeSerializer<ComponentTransferringRecipe>> COMPONENT_TRANSFERRING = REGISTER.register(
                "component_transferring", () -> new ComponentTransferringRecipeSerializer<>(ComponentTransferringRecipe::new));

    public static final RegistryObject<MailRecipeSerializer<MailCraftingRecipe>> MAIL_CRAFTING = REGISTER.register(
          "mail_crafting", () -> new MailRecipeSerializer<>(MailCraftingRecipe::new));
    public static final RegistryObject<RecipeSerializer<MailLetterBroadcastingRecipe>> MAIL_LETTER_BROADCASTING = REGISTER.register(
          "mail_letter_broadcasting", MailLetterBroadcastingRecipe.Serializer::new);
    public static final RegistryObject<RecipeSerializer<MailPaybackRequestCancelingRecipe>> MAIL_PAYBACK_REQUEST_CANCELING = REGISTER.register(
          "mail_payback_request_canceling", MailPaybackRequestCancelingRecipe.Serializer::new);

    private ModRecipeSerializers() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
