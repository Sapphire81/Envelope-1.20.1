package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeModeTabs {
    private static final DeferredRegister<CreativeModeTab> REGISTER =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Envelope.ID);

    public static final RegistryObject<CreativeModeTab> ENVELOPE = REGISTER.register("envelope", () ->
          CreativeModeTab.builder()
                .title(Component.translatable("item_group.envelope.envelope"))
                .icon(() -> new ItemStack(ModItems.LETTER.get()))
                .displayItems((params, output) -> {
                    ModItems.PIGEONHOLES.forEach(item -> output.accept(item.get()));
                    output.accept(ModItems.MAILBOX.get());
                    output.accept(ModItems.ADDRESS_TAG.get());
                    output.accept(ModItems.PAYBACK_TAG.get());

                    output.accept(ModItems.LETTER_AND_QUILL.get());
                    output.accept(ModItems.LETTER.get());
                    output.accept(ModItems.SEALED_LETTER.get());
                    output.accept(ModItems.TATTERED_LETTER.get());
                    output.accept(ModItems.SEALED_TATTERED_LETTER.get());
                    output.accept(ModItems.SERVICE_LETTER.get());
                    output.accept(ModItems.SEALED_SERVICE_LETTER.get());

                    output.accept(ModItems.PAPER_BOX.get());
                    output.accept(ModItems.PACKAGE.get());
                    output.accept(ModItems.SEALED_PACKAGE.get());

                    output.accept(ModItems.SEAL_STAMP.get());
                    ModItems.DYED_SEAL_STAMPS.values().forEach(stamp -> output.accept(stamp.get()));
                    output.accept(ModItems.SOULBOUND_SEAL_STAMP.get());

                    output.accept(ModItems.PIGEON_SPAWN_EGG.get());
                    output.accept(ModItems.CHARRED_PIGEON_SPAWN_EGG.get());
                })
                .build());

    private ModCreativeModeTabs() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
