package io.github.mortuusars.envelope.init;

import com.mojang.serialization.Codec;
import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.level.AddSpawnCosts;
import net.minecraftforge.common.world.BiomeModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBiomeModifiers {
    private static final DeferredRegister<Codec<? extends BiomeModifier>> REGISTER =
            DeferredRegister.create(ForgeRegistries.Keys.BIOME_MODIFIER_SERIALIZERS, Envelope.ID);

    public static final RegistryObject<Codec<AddSpawnCosts>> ADD_SPAWN_COSTS =
            REGISTER.register("add_spawn_costs", () -> AddSpawnCosts.CODEC);

    private ModBiomeModifiers() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
