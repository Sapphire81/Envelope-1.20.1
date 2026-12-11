package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.entity.PigeonVariant;
import io.github.mortuusars.envelope.world.item.component.ItemData;
import net.minecraft.core.Holder;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntityDataSerializers {
    private static final DeferredRegister<EntityDataSerializer<?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, Envelope.ID);

    public static final RegistryObject<EntityDataSerializer<Holder<PigeonVariant>>> PIGEON_VARIANT =
            REGISTER.register("pigeon_variant", () -> EntityDataSerializer.simple(
                    (buffer, variant) -> buffer.writeResourceLocation(variant.unwrapKey().orElse(PigeonVariant.DEFAULT).location()),
                    buffer -> {
                        var registries = ItemData.registryAccess();
                        var key = ResourceKey.create(Envelope.Registries.PIGEON_VARIANT, buffer.readResourceLocation());
                        return PigeonVariant.withFallback(registries, PigeonVariant.get(registries, key).map(holder -> holder));
                    }));

    private ModEntityDataSerializers() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
