package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModRecipeTypes {
    private static final DeferredRegister<RecipeType<?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.RECIPE_TYPES, Envelope.ID);

    // TODO: uncomment after copying
    // public static final RegistryObject<RecipeType<MailRecipe>> MAILING = REGISTER.register("mailing",
    //       () -> new RecipeType<>() {
    //           @Override
    //           public String toString() {
    //               return Envelope.resource("mailing").toString();
    //           }
    //       });

    private ModRecipeTypes() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
