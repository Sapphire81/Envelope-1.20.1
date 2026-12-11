package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModStats {
    private static final DeferredRegister<ResourceLocation> REGISTER =
            DeferredRegister.create(Registries.CUSTOM_STAT, Envelope.ID);

    public static final RegistryObject<ResourceLocation> INTERACT_WITH_MAILBOX =
          REGISTER.register("interact_with_mailbox", () -> Envelope.resource("interact_with_mailbox"));
    public static final RegistryObject<ResourceLocation> MAIL_DELIVERIES =
          REGISTER.register("mail_deliveries", () -> Envelope.resource("mail_deliveries"));
    public static final RegistryObject<ResourceLocation> SEALS_APPLIED =
          REGISTER.register("seals_applied", () -> Envelope.resource("seals_applied"));
    public static final RegistryObject<ResourceLocation> SEALS_BROKEN =
          REGISTER.register("seals_broken", () -> Envelope.resource("seals_broken"));
    public static final RegistryObject<ResourceLocation> LETTERS_FOLDED =
          REGISTER.register("letters_folded", () -> Envelope.resource("letters_folded"));
    public static final RegistryObject<ResourceLocation> PACKAGES_CREATED =
          REGISTER.register("packages_created", () -> Envelope.resource("packages_created"));
    public static final RegistryObject<ResourceLocation> PACKAGES_OPENED =
          REGISTER.register("packages_opened", () -> Envelope.resource("packages_opened"));

    private ModStats() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
