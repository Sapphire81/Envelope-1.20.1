package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Set;
import java.util.stream.Collectors;

public final class ModPoiTypes {
    private static final DeferredRegister<PoiType> REGISTER =
            DeferredRegister.create(ForgeRegistries.POI_TYPES, Envelope.ID);

    public static final RegistryObject<PoiType> PIGEONHOLE = REGISTER.register("pigeonhole", () -> new PoiType(
            ModBlocks.PIGEONHOLES.values().stream()
                    .flatMap(block -> block.get().getStateDefinition().getPossibleStates().stream())
                    .collect(Collectors.toUnmodifiableSet()),
            0, 1));

    public static final RegistryObject<PoiType> MAILBOX = REGISTER.register("mailbox", () -> new PoiType(
            Set.copyOf(ModBlocks.MAILBOX.get().getStateDefinition().getPossibleStates()),
            0, 1));

    private ModPoiTypes() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
