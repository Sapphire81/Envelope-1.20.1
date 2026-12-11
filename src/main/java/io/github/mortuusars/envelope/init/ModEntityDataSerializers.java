package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModEntityDataSerializers {
    private static final DeferredRegister<EntityDataSerializer<?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, Envelope.ID);

    // TODO: uncomment after copying
    // public static final RegistryObject<EntityDataSerializer<Holder<PigeonVariant>>> PIGEON_VARIANT =
    //         REGISTER.register("pigeon_variant", () -> PigeonVariant.SERIALIZER);

    private ModEntityDataSerializers() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
