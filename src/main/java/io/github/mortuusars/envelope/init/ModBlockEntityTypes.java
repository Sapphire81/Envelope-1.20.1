package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.block.*;
import io.github.mortuusars.envelope.world.block.mailbox.MailboxBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlockEntityTypes {
    private static final DeferredRegister<BlockEntityType<?>> REGISTER =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Envelope.ID);

    public static final RegistryObject<BlockEntityType<MailboxBlockEntity>> MAILBOX =
          REGISTER.register("mailbox", () -> BlockEntityType.Builder.of(
                MailboxBlockEntity::new, ModBlocks.MAILBOX.get()).build(null));

    public static final RegistryObject<BlockEntityType<PigeonholeBlockEntity>> PIGEONHOLE =
          REGISTER.register("pigeonhole", () -> BlockEntityType.Builder.of(
                PigeonholeBlockEntity::new, getPigeonholeBlocks()).build(null));

    public static final RegistryObject<BlockEntityType<PackageBlockEntity>> PACKAGE =
          REGISTER.register("package", () -> BlockEntityType.Builder.of(
                PackageBlockEntity::new, ModBlocks.PACKAGE.get(), ModBlocks.SEALED_PACKAGE.get()).build(null));

    public static final RegistryObject<BlockEntityType<LetterBlockEntity>> LETTER =
          REGISTER.register("letter", () -> BlockEntityType.Builder.of(
                LetterBlockEntity::new, ModBlocks.LETTER.get(), ModBlocks.TATTERED_LETTER.get(), ModBlocks.SERVICE_LETTER.get()).build(null));

    private static PigeonholeBlock[] getPigeonholeBlocks() {
        return ModBlocks.PIGEONHOLES.values().stream().map(RegistryObject::get).toArray(PigeonholeBlock[]::new);
    }

    private ModBlockEntityTypes() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
