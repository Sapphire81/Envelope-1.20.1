package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.entity.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntityTypes {
    private static final DeferredRegister<EntityType<?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Envelope.ID);

    public static final RegistryObject<EntityType<Pigeon>> PIGEON = REGISTER.register("pigeon",
          () -> EntityType.Builder.of(Pigeon::new, MobCategory.CREATURE)
                .sized(0.65F, 0.85F)
                .clientTrackingRange(8)
                .build(Envelope.resource("pigeon").toString()));

    public static final RegistryObject<EntityType<CharredPigeon>> CHARRED_PIGEON = REGISTER.register("charred_pigeon",
          () -> EntityType.Builder.of(CharredPigeon::new, MobCategory.MONSTER)
                .sized(0.65F, 0.85F)
                .clientTrackingRange(8)
                .build(Envelope.resource("charred_pigeon").toString()));

    public static final RegistryObject<EntityType<CourierBat>> COURIER_BAT = REGISTER.register("courier_bat",
          () -> EntityType.Builder.of(CourierBat::new, MobCategory.CREATURE)
                .sized(0.5F, 0.9F)

                .clientTrackingRange(8)
                .build(Envelope.resource("courier_bat").toString()));

    private ModEntityTypes() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
