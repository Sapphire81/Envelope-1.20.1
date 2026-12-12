package io.github.mortuusars.envelope.init;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.integration.DyeDepot;
import io.github.mortuusars.envelope.world.block.PigeonholeBlock;
import io.github.mortuusars.envelope.world.item.*;
import io.github.mortuusars.envelope.world.item.component.seal.SealMaterial;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.*;
import java.util.Objects;

public final class ModItems {
    private static final DeferredRegister<Item> REGISTER =
            DeferredRegister.create(ForgeRegistries.ITEMS, Envelope.ID);

    public static final List<RegistryObject<BlockItem>> PIGEONHOLES = new ArrayList<>();
    public static final RegistryObject<BlockItem> OAK_PIGEONHOLE = pigeonhole("oak", ModBlocks.OAK_PIGEONHOLE);
    public static final RegistryObject<BlockItem> SPRUCE_PIGEONHOLE = pigeonhole("spruce", ModBlocks.SPRUCE_PIGEONHOLE);
    public static final RegistryObject<BlockItem> BIRCH_PIGEONHOLE = pigeonhole("birch", ModBlocks.BIRCH_PIGEONHOLE);
    public static final RegistryObject<BlockItem> JUNGLE_PIGEONHOLE = pigeonhole("jungle", ModBlocks.JUNGLE_PIGEONHOLE);
    public static final RegistryObject<BlockItem> ACACIA_PIGEONHOLE = pigeonhole("acacia", ModBlocks.ACACIA_PIGEONHOLE);
    public static final RegistryObject<BlockItem> DARK_OAK_PIGEONHOLE = pigeonhole("dark_oak", ModBlocks.DARK_OAK_PIGEONHOLE);
    public static final RegistryObject<BlockItem> MANGROVE_PIGEONHOLE = pigeonhole("mangrove", ModBlocks.MANGROVE_PIGEONHOLE);
    public static final RegistryObject<BlockItem> CHERRY_PIGEONHOLE = pigeonhole("cherry", ModBlocks.CHERRY_PIGEONHOLE);
    public static final RegistryObject<BlockItem> BAMBOO_PIGEONHOLE = pigeonhole("bamboo", ModBlocks.BAMBOO_PIGEONHOLE);
    public static final RegistryObject<BlockItem> CRIMSON_PIGEONHOLE = pigeonhole("crimson", ModBlocks.CRIMSON_PIGEONHOLE);
    public static final RegistryObject<BlockItem> WARPED_PIGEONHOLE = pigeonhole("warped", ModBlocks.WARPED_PIGEONHOLE);

    private static RegistryObject<BlockItem> pigeonhole(String type, RegistryObject<PigeonholeBlock> block) {
        RegistryObject<BlockItem> item = REGISTER.register(type + "_pigeonhole", () -> new BlockItem(block.get(), new Item.Properties()));
        PIGEONHOLES.add(item);
        return item;
    }

    public static final RegistryObject<MailboxBlockItem> MAILBOX = REGISTER.register("mailbox",
          () -> new MailboxBlockItem(ModBlocks.MAILBOX.get(), new Item.Properties()));

    public static final RegistryObject<LetterAndQuillItem> LETTER_AND_QUILL = REGISTER.register("letter_and_quill",
          () -> new LetterAndQuillItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<LetterItem> LETTER = REGISTER.register("letter",
          () -> new LetterItem(ModBlocks.LETTER.get(), new Item.Properties()));
    public static final RegistryObject<LetterItem> TATTERED_LETTER = REGISTER.register("tattered_letter",
          () -> new TatteredLetterItem(ModBlocks.TATTERED_LETTER.get(), new Item.Properties()));
    public static final RegistryObject<ServiceLetterItem> SERVICE_LETTER = REGISTER.register("service_letter",
          () -> new ServiceLetterItem(ModBlocks.SERVICE_LETTER.get(), new Item.Properties()));

    public static final RegistryObject<SealedLetterItem> SEALED_LETTER = REGISTER.register("sealed_letter",
          () -> new SealedLetterItem(LETTER, new Item.Properties()));
    public static final RegistryObject<SealedLetterItem> SEALED_TATTERED_LETTER = REGISTER.register("sealed_tattered_letter",
          () -> new SealedLetterItem(TATTERED_LETTER, new Item.Properties()));
    public static final RegistryObject<SealedServiceLetterItem> SEALED_SERVICE_LETTER = REGISTER.register("sealed_service_letter",
          () -> new SealedServiceLetterItem(SERVICE_LETTER, new Item.Properties()));

    public static final RegistryObject<PaperBoxItem> PAPER_BOX = REGISTER.register("paper_box",
          () -> new PaperBoxItem(ModBlocks.PAPER_BOX.get(), new Item.Properties().stacksTo(16)));
    public static final RegistryObject<PackageItem> PACKAGE = REGISTER.register("package",
          () -> new PackageItem(ModBlocks.PACKAGE.get(), new Item.Properties().stacksTo(1)));
    public static final RegistryObject<SealedPackageItem> SEALED_PACKAGE = REGISTER.register("sealed_package",
          () -> new SealedPackageItem(ModBlocks.SEALED_PACKAGE.get(), new Item.Properties().stacksTo(1)));

    public static final RegistryObject<PaybackTagItem> PAYBACK_TAG = REGISTER.register("payback_tag",
          () -> new PaybackTagItem(new Item.Properties()));
    public static final RegistryObject<PaybackBoxItem> PAYBACK_BOX = REGISTER.register("payback_box",
          () -> new PaybackBoxItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<PaybackPackageItem> PAYBACK_PACKAGE = REGISTER.register("payback_package",
          () -> new PaybackPackageItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<AddressTagItem> ADDRESS_TAG = REGISTER.register("address_tag",
          () -> new AddressTagItem(new Item.Properties()));

    public static final Map<DyeColor, RegistryObject<SealStampItem>> DYED_SEAL_STAMPS = new LinkedHashMap<>();
    public static final RegistryObject<SealStampItem> SEAL_STAMP = REGISTER.register("seal_stamp",
          () -> new SealStampItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<SealStampItem> WHITE_SEAL_STAMP = dyedStamp(DyeColor.WHITE);
    public static final RegistryObject<SealStampItem> LIGHT_GRAY_SEAL_STAMP = dyedStamp(DyeColor.LIGHT_GRAY);
    public static final RegistryObject<SealStampItem> GRAY_SEAL_STAMP = dyedStamp(DyeColor.GRAY);
    public static final RegistryObject<SealStampItem> BLACK_SEAL_STAMP = dyedStamp(DyeColor.BLACK);
    public static final RegistryObject<SealStampItem> BROWN_SEAL_STAMP = dyedStamp(DyeColor.BROWN);
    public static final RegistryObject<SealStampItem> RED_SEAL_STAMP = dyedStamp(DyeColor.RED);
    public static final RegistryObject<SealStampItem> ORANGE_SEAL_STAMP = dyedStamp(DyeColor.ORANGE);
    public static final RegistryObject<SealStampItem> YELLOW_SEAL_STAMP = dyedStamp(DyeColor.YELLOW);
    public static final RegistryObject<SealStampItem> LIME_SEAL_STAMP = dyedStamp(DyeColor.LIME);
    public static final RegistryObject<SealStampItem> GREEN_SEAL_STAMP = dyedStamp(DyeColor.GREEN);
    public static final RegistryObject<SealStampItem> CYAN_SEAL_STAMP = dyedStamp(DyeColor.CYAN);
    public static final RegistryObject<SealStampItem> LIGHT_BLUE_SEAL_STAMP = dyedStamp(DyeColor.LIGHT_BLUE);
    public static final RegistryObject<SealStampItem> BLUE_SEAL_STAMP = dyedStamp(DyeColor.BLUE);
    public static final RegistryObject<SealStampItem> PURPLE_SEAL_STAMP = dyedStamp(DyeColor.PURPLE);
    public static final RegistryObject<SealStampItem> MAGENTA_SEAL_STAMP = dyedStamp(DyeColor.MAGENTA);
    public static final RegistryObject<SealStampItem> PINK_SEAL_STAMP = dyedStamp(DyeColor.PINK);
    public static final RegistryObject<SoulboundSealStampItem> SOULBOUND_SEAL_STAMP = REGISTER.register("soulbound_seal_stamp",
          () -> new SoulboundSealStampItem(new Item.Properties().durability(8)));

    static {
        if (ModList.get().isLoaded(DyeDepot.ID)) {
            for (DyeColor color : DyeColor.values()) {
                if (DyeDepot.isDyeDepotColor(color)) {
                    SealMaterial.registerDyeDepotColor(color);
                    dyedStamp(color);
                }
            }
        }
    }

    private static RegistryObject<SealStampItem> dyedStamp(DyeColor color) {
        ResourceKey<SealMaterial> materialKey = SealMaterial.fromDyeColor(color);
        Objects.requireNonNull(materialKey,
              "Dye color '" + color + "' doesn't have a corresponding material, or it wasn't added to SealMaterial#WAX_COLORS map.");

        RegistryObject<SealStampItem> item = REGISTER.register(color.getSerializedName() + "_seal_stamp",
              () -> new SealStampItem(new Item.Properties().stacksTo(1), materialKey));
        DYED_SEAL_STAMPS.put(color, item);
        return item;
    }

    public static final RegistryObject<ForgeSpawnEggItem> PIGEON_SPAWN_EGG = REGISTER.register("pigeon_spawn_egg",
          () -> new ForgeSpawnEggItem(ModEntityTypes.PIGEON, 0x676781, 0xB8B8CB, new Item.Properties()));
    public static final RegistryObject<ForgeSpawnEggItem> CHARRED_PIGEON_SPAWN_EGG = REGISTER.register("charred_pigeon_spawn_egg",
          () -> new ForgeSpawnEggItem(ModEntityTypes.CHARRED_PIGEON, 0x2B2223, 0xE85F00, new Item.Properties()));

    private ModItems() {
    }

    public static void register(IEventBus eventBus) {
        REGISTER.register(eventBus);
    }
}
