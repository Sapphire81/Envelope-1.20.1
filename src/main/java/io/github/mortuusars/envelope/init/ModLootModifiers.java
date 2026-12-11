package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModLootModifiers {
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> REGISTER =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Envelope.ID);

    // TODO: uncomment after copying
    // public static final RegistryObject<Codec<ConfigurableAddTableLootModifier>> ADD_TABLE =
    //         REGISTER.register("add_table", () -> ConfigurableAddTableLootModifier.CODEC);

    private ModLootModifiers() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
