package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.world.block.*;
import io.github.mortuusars.envelope.world.block.mailbox.MailboxBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.Map;

public final class ModBlocks {
    private static final DeferredRegister<Block> REGISTER =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Envelope.ID);

    public static final Map<ResourceLocation, RegistryObject<PigeonholeBlock>> PIGEONHOLES = new LinkedHashMap<>();

    public static final RegistryObject<PigeonholeBlock> OAK_PIGEONHOLE = pigeonhole("oak", net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultMapColor());
    public static final RegistryObject<PigeonholeBlock> SPRUCE_PIGEONHOLE = pigeonhole("spruce", net.minecraft.world.level.block.Blocks.SPRUCE_PLANKS.defaultMapColor());
    public static final RegistryObject<PigeonholeBlock> BIRCH_PIGEONHOLE = pigeonhole("birch", net.minecraft.world.level.block.Blocks.BIRCH_PLANKS.defaultMapColor());
    public static final RegistryObject<PigeonholeBlock> JUNGLE_PIGEONHOLE = pigeonhole("jungle", net.minecraft.world.level.block.Blocks.JUNGLE_PLANKS.defaultMapColor());
    public static final RegistryObject<PigeonholeBlock> ACACIA_PIGEONHOLE = pigeonhole("acacia", net.minecraft.world.level.block.Blocks.ACACIA_PLANKS.defaultMapColor());
    public static final RegistryObject<PigeonholeBlock> DARK_OAK_PIGEONHOLE = pigeonhole("dark_oak", net.minecraft.world.level.block.Blocks.DARK_OAK_PLANKS.defaultMapColor());
    public static final RegistryObject<PigeonholeBlock> MANGROVE_PIGEONHOLE = pigeonhole("mangrove", net.minecraft.world.level.block.Blocks.MANGROVE_PLANKS.defaultMapColor());
    public static final RegistryObject<PigeonholeBlock> CHERRY_PIGEONHOLE = pigeonhole("cherry", net.minecraft.world.level.block.Blocks.CHERRY_PLANKS.defaultMapColor());
    public static final RegistryObject<PigeonholeBlock> BAMBOO_PIGEONHOLE = pigeonhole("bamboo", net.minecraft.world.level.block.Blocks.BAMBOO_PLANKS.defaultMapColor());
    public static final RegistryObject<PigeonholeBlock> CRIMSON_PIGEONHOLE = pigeonhole("crimson", net.minecraft.world.level.block.Blocks.CRIMSON_PLANKS.defaultMapColor());
    public static final RegistryObject<PigeonholeBlock> WARPED_PIGEONHOLE = pigeonhole("warped", net.minecraft.world.level.block.Blocks.WARPED_PLANKS.defaultMapColor());

    public static final RegistryObject<MailboxBlock> MAILBOX = REGISTER.register("mailbox",
          () -> new MailboxBlock(BlockBehaviour.Properties.of()
                .strength(4f)
                .sound(SoundType.WOOD)
                .mapColor(MapColor.WOOD)));

    public static final RegistryObject<PaperBoxBlock> PAPER_BOX = REGISTER.register("paper_box",
          () -> new PaperBoxBlock(BlockBehaviour.Properties.of()
                .pushReaction(PushReaction.DESTROY)
                .ignitedByLava()
                .strength(0.3f)
                .sound(ModSoundEvents.PAPER)
                .mapColor(MapColor.SAND)
          ));

    public static final RegistryObject<PackageBlock> PACKAGE = REGISTER.register("package",
          () -> new PackageBlock(BlockBehaviour.Properties.of()
                .pushReaction(PushReaction.DESTROY)
                .ignitedByLava()
                .strength(0.4f)
                .sound(ModSoundEvents.PAPER)
                .mapColor(MapColor.SAND)
                .noOcclusion()));

    public static final RegistryObject<PackageBlock> SEALED_PACKAGE = REGISTER.register("sealed_package",
          () -> new PackageBlock(BlockBehaviour.Properties.of()
                .pushReaction(PushReaction.DESTROY)
                .ignitedByLava()
                .strength(0.4f)
                .sound(ModSoundEvents.PAPER)
                .mapColor(MapColor.SAND)
                .noOcclusion()));

    public static final RegistryObject<LetterBlock> LETTER = REGISTER.register("letter",
          () -> new LetterBlock(BlockBehaviour.Properties.of()
                .pushReaction(PushReaction.DESTROY)
                .sound(ModSoundEvents.PAPER)
                .ignitedByLava()
                .instabreak()
                .noCollission()
                .noOcclusion()));
    public static final RegistryObject<LetterBlock> TATTERED_LETTER = REGISTER.register("tattered_letter",
          () -> new LetterBlock(BlockBehaviour.Properties.of()
                .pushReaction(PushReaction.DESTROY)
                .sound(ModSoundEvents.PAPER)
                .ignitedByLava()
                .instabreak()
                .noCollission()
                .noOcclusion()));
    public static final RegistryObject<LetterBlock> SERVICE_LETTER = REGISTER.register("service_letter",
          () -> new LetterBlock(BlockBehaviour.Properties.of()
                .pushReaction(PushReaction.DESTROY)
                .sound(ModSoundEvents.PAPER)
                .ignitedByLava()
                .instabreak()
                .noCollission()
                .noOcclusion()));

    private static RegistryObject<PigeonholeBlock> pigeonhole(String type, MapColor color) {
        String id = type + "_pigeonhole";
        RegistryObject<PigeonholeBlock> block = REGISTER.register(id,
              () -> new PigeonholeBlock(BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.BEEHIVE)
                    .strength(2f)
                    .mapColor(color)));
        PIGEONHOLES.put(Envelope.resource(id), block);
        return block;
    }

    private ModBlocks() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
