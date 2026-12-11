package io.github.mortuusars.envelope;

import com.mojang.logging.LogUtils;
import io.github.mortuusars.envelope.init.ModArgumentTypes;
import io.github.mortuusars.envelope.init.ModBlockEntityTypes;
import io.github.mortuusars.envelope.init.ModBlocks;
import io.github.mortuusars.envelope.init.ModCreativeModeTabs;
import io.github.mortuusars.envelope.init.ModEntityDataSerializers;
import io.github.mortuusars.envelope.init.ModEntityTypes;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.init.ModLootModifiers;
import io.github.mortuusars.envelope.init.ModMenuTypes;
import io.github.mortuusars.envelope.init.ModPoiTypes;
import io.github.mortuusars.envelope.init.ModRecipeSerializers;
import io.github.mortuusars.envelope.init.ModRecipeTypes;
import io.github.mortuusars.envelope.init.ModSoundEvents;
import io.github.mortuusars.envelope.init.ModStats;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraftforge.eventbus.api.IEventBus;
import org.slf4j.Logger;

public final class Envelope {
    public static final String ID = "envelope";
    public static final Logger LOGGER = LogUtils.getLogger();

    private Envelope() {
    }

    public static void init(IEventBus eventBus) {
        ModBlocks.register(eventBus);
        ModBlockEntityTypes.register(eventBus);
        ModPoiTypes.register(eventBus);
        ModEntityTypes.register(eventBus);
        ModEntityDataSerializers.register(eventBus);
        ModItems.register(eventBus);
        ModCreativeModeTabs.register(eventBus);
        ModMenuTypes.register(eventBus);
        ModRecipeTypes.register(eventBus);
        ModRecipeSerializers.register(eventBus);
        ModSoundEvents.register(eventBus);
        ModStats.register(eventBus);
        ModArgumentTypes.register(eventBus);
        ModLootModifiers.register(eventBus);

        // TODO: uncomment after copying
        // ServiceDropOffHandlerRegistry.register(ServiceAddress.CLOUD_DEPOSITORY, CloudDepository::handleDropOff);
        // if (Mods.EVERY_COMPAT.isLoaded()) {
        //     EveryCompatIntegration.init();
        // }
        // Bugger.addTests(EnvelopeBuggerTests::create);
    }

    @SuppressWarnings("removal")
    public static ResourceLocation resource(String path) {
        return new ResourceLocation(ID, path);
    }

    public static class LootTables {
        public static final ResourceLocation PIGEONHOLE_WASTE =
              resource("gameplay/pigeonhole_waste");
        public static final ResourceLocation CHARRED_PIGEON_MAIL =
              resource("gameplay/charred_pigeon_mail");

        public static final ResourceLocation LOST_MAIL =
              resource("packages/lost_mail");
        public static final ResourceLocation LOST_MAIL_JUNK =
              resource("packages/lost_mail/junk");
        public static final ResourceLocation LOST_MAIL_PLANTS =
              resource("packages/lost_mail/plants");
        public static final ResourceLocation LOST_MAIL_BLOCKS =
              resource("packages/lost_mail/blocks");
        public static final ResourceLocation LOST_MAIL_METALS =
              resource("packages/lost_mail/metals");
        public static final ResourceLocation LOST_MAIL_TOOLS =
              resource("packages/lost_mail/tools");
        public static final ResourceLocation LOST_MAIL_WEAPONS =
              resource("packages/lost_mail/weapons");
        public static final ResourceLocation LOST_MAIL_VALUABLES =
              resource("packages/lost_mail/valuables");

        public static final ResourceLocation NETHER_LOST_MAIL =
              resource("packages/nether_lost_mail");

        public static final ResourceLocation COLLAPSED_MAIL_HUB_STORAGE =
              resource("chests/collapsed_mail_hub/storage");
        public static final ResourceLocation COLLAPSED_MAIL_HUB_STORAGE_MAIL =
              resource("chests/collapsed_mail_hub/storage_mail");
        public static final ResourceLocation COLLAPSED_MAIL_HUB_STORAGE_MATERIALS =
              resource("chests/collapsed_mail_hub/storage_materials");
        public static final ResourceLocation COLLAPSED_MAIL_HUB_STORAGE_STAMPS =
              resource("chests/collapsed_mail_hub/storage_stamps");
        public static final ResourceLocation COLLAPSED_MAIL_HUB_MANUFACTORY =
              resource("chests/collapsed_mail_hub/manufactory");
        public static final ResourceLocation COLLAPSED_MAIL_HUB_DISPATCHERY =
              resource("chests/collapsed_mail_hub/dispatchery");
        public static final ResourceLocation COLLAPSED_MAIL_HUB_CONSTRUCTION =
              resource("chests/collapsed_mail_hub/construction");
        public static final ResourceLocation COLLAPSED_MAIL_HUB_DOCK_NOTE =
              resource("letters/collapsed_mail_hub/dock_note");

        public static final ResourceLocation ABANDONED_MINESHAFT_INJECT =
              resource("chests/abandoned_mineshaft_inject");
        public static final ResourceLocation PILLAGER_OUTPOST_INJECT =
              resource("chests/pillager_outpost_inject");
        public static final ResourceLocation RUINED_PORTAL_INJECT =
              resource("chests/ruined_portal_inject");
    }

    public static class Tags {
        public static class Blocks {
            public static final TagKey<Block> PIGEONS_SPAWNABLE_ON =
                  TagKey.create(net.minecraft.core.registries.Registries.BLOCK, resource("pigeons_spawnable_on"));
            public static final TagKey<Block> PIGEONS_PERCHABLE_ON =
                  TagKey.create(net.minecraft.core.registries.Registries.BLOCK, resource("pigeons_perchable_on"));
            public static final TagKey<Block> PIGEONHOLES =
                  TagKey.create(net.minecraft.core.registries.Registries.BLOCK, resource("pigeonholes"));
            public static final TagKey<Block> PIGEONHOLES_THAT_BURN =
                  TagKey.create(net.minecraft.core.registries.Registries.BLOCK, resource("pigeonholes_that_burn"));
            public static final TagKey<Block> BURNING =
                  TagKey.create(net.minecraft.core.registries.Registries.BLOCK, resource("burning"));
            public static final TagKey<Block> DOVECOTE_PLAINS_REPLACEABLE =
                  TagKey.create(net.minecraft.core.registries.Registries.BLOCK, resource("dovecote_plains_replaceable"));
            public static final TagKey<Block> DOVECOTE_SAVANNA_REPLACEABLE =
                  TagKey.create(net.minecraft.core.registries.Registries.BLOCK, resource("dovecote_savanna_replaceable"));
            public static final TagKey<Block> DOVECOTE_TAIGA_REPLACEABLE =
                  TagKey.create(net.minecraft.core.registries.Registries.BLOCK, resource("dovecote_taiga_replaceable"));
        }

        public static class Items {
            public static final TagKey<Item> PIGEON_FOOD =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("pigeon_food"));
            public static final TagKey<Item> BAT_FOOD =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("bat_food"));
            public static final TagKey<Item> COURIER_FOOD =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("courier_food"));

            public static final TagKey<Item> VILLAGER_FEEDING_PIGEON_FOOD_COMMON =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("villager_feeding_pigeon_food_common"));
            public static final TagKey<Item> VILLAGER_FEEDING_PIGEON_FOOD_UNCOMMON =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("villager_feeding_pigeon_food_uncommon"));
            public static final TagKey<Item> VILLAGER_FEEDING_PIGEON_FOOD_RARE =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("villager_feeding_pigeon_food_rare"));

            public static final TagKey<Item> PIGEONHOLES =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("pigeonholes"));
            public static final TagKey<Item> WASTE_SCOOPABLE =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("waste_scoopable"));

            public static final TagKey<Item> LETTERS =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("letters"));
            public static final TagKey<Item> PACKAGES =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("packages"));
            public static final TagKey<Item> SEAL_STAMPS =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("seal_stamps"));
            public static final TagKey<Item> REGULAR_SEAL_STAMPS =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("regular_seal_stamps"));
            public static final TagKey<Item> MAILABLE =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("mailable"));
            public static final TagKey<Item> CANNOT_BE_PACKAGED =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("cannot_be_packaged"));
            public static final TagKey<Item> CANNOT_BE_USED_AS_PAYBACK =
                  TagKey.create(net.minecraft.core.registries.Registries.ITEM, resource("cannot_be_used_as_payback"));
        }

        public static class EntityTypes {
            public static final TagKey<EntityType<?>> PIGEONHOLE_INHABITORS =
                  TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, resource("pigeonhole_inhabitors"));
            public static final TagKey<EntityType<?>> SPAWNS_ARCHIMEDES =
                  TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, resource("spawns_archimedes"));
        }

        public static class DamageTypes {
            public static final TagKey<DamageType> BYPASSES_COURIER_DELIVERY_EVASION =
                  TagKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, resource("bypasses_courier_delivery_evasion"));
            public static final TagKey<DamageType> SPAWNS_ARCHIMEDES =
                  TagKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, resource("spawns_archimedes"));
        }

        public static class Biomes {
            public static final TagKey<Biome> ALLOWS_PIGEON_SPAWNS =
                  TagKey.create(net.minecraft.core.registries.Registries.BIOME, resource("allows_pigeon_spawns"));
            public static final TagKey<Biome> ALLOWS_CHARRED_PIGEON_SPAWNS =
                  TagKey.create(net.minecraft.core.registries.Registries.BIOME, resource("allows_charred_pigeon_spawns"));

            public static final TagKey<Biome> SPAWNS_PASSENGER_PIGEONS =
                  TagKey.create(net.minecraft.core.registries.Registries.BIOME, resource("spawns_passenger_pigeons"));
        }

        public static class Structures {
            public static final TagKey<Structure> DOVECOTE =
                  TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE, resource("dovecote"));
            public static final TagKey<Structure> PIGEONS_SPAWN_IN =
                  TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE, resource("pigeons_spawn_in"));
            public static final TagKey<Structure> ON_COLLAPSED_MAIL_HUB_EXPLORER_MAPS =
                  TagKey.create(net.minecraft.core.registries.Registries.STRUCTURE, resource("on_collapsed_mail_hub_explorer_maps"));
        }

        // TODO: uncomment after copying
        // public static class SealImpressions {
        //     public static final TagKey<SealSymbol> SPECIAL =
        //           TagKey.create(Registries.SEAL_SYMBOL, resource("special"));
        //     public static final TagKey<SealSymbol> TOOLS =
        //           TagKey.create(Registries.SEAL_SYMBOL, resource("tools"));
        // }

        // public static class ServiceAddresses {
        //     public static final TagKey<ServiceAddressDefinition> HIDDEN =
        //           TagKey.create(Registries.SERVICE_ADDRESS_DEFINITION, resource("hidden"));
        // }
    }

    // TODO: uncomment after copying
    // public static class DataComponents {
    //     public static final DataComponentType<Address> ADDRESS_TAG_ADDRESS = REGISTRAR.dataComponentType("address_tag_address",
    //           b -> b.persistent(Address.CODEC).networkSynchronized(Address.STREAM_CODEC));


    //     public static final DataComponentType<Address> MAIL_ADDRESS_TAG = REGISTRAR.dataComponentType("mail_address_tag",
    //           b -> b.persistent(Address.CODEC).networkSynchronized(Address.STREAM_CODEC));

    //     public static final DataComponentType<PaybackRequest> MAIL_PAYBACK_TAG = REGISTRAR.dataComponentType("mail_payback_tag",
    //           b -> b.persistent(PaybackRequest.CODEC).networkSynchronized(PaybackRequest.STREAM_CODEC).cacheEncoding());

    //     public static final DataComponentType<DeliveryInfo> MAIL_DELIVERY_INFO = REGISTRAR.dataComponentType("mail_delivery_info",
    //           b -> b.persistent(DeliveryInfo.CODEC).networkSynchronized(DeliveryInfo.STREAM_CODEC));


    //     public static final DataComponentType<LetterAndQuillContent> LETTER_AND_QUILL_CONTENT =
    //           REGISTRAR.dataComponentType("letter_and_quill_content",
    //                 b -> b.persistent(LetterAndQuillContent.CODEC).networkSynchronized(LetterAndQuillContent.STREAM_CODEC));
    //     public static final DataComponentType<LetterContent> LETTER_CONTENT =
    //           REGISTRAR.dataComponentType("letter_content",
    //                 b -> b.persistent(LetterContent.CODEC).networkSynchronized(LetterContent.STREAM_CODEC).cacheEncoding());
    //     public static final DataComponentType<ServiceLetterMeaning> SERVICE_LETTER_MEANING =
    //           REGISTRAR.dataComponentType("service_letter_meaning",
    //                 b -> b.persistent(ServiceLetterMeaning.CODEC).networkSynchronized(ServiceLetterMeaning.STREAM_CODEC));


    //     public static final DataComponentType<PackageContents> PACKAGE_CONTENTS = REGISTRAR.dataComponentType("package_contents",
    //           b -> b.persistent(PackageContents.CODEC).networkSynchronized(PackageContents.STREAM_CODEC));
    //     public static final DataComponentType<Integer> PACKAGE_EXPERIENCE = REGISTRAR.dataComponentType("package_experience",
    //           b -> b.persistent(ExtraCodecs.NON_NEGATIVE_INT).networkSynchronized(ByteBufCodecs.INT));


    //     public static final DataComponentType<Seal> SEAL = REGISTRAR.dataComponentType("seal",
    //           b -> b.persistent(Seal.CODEC).networkSynchronized(Seal.STREAM_CODEC).cacheEncoding());
    //     public static final DataComponentType<EitherHolder<SealMaterial>> SEAL_STAMP_MATERIAL = REGISTRAR.dataComponentType("seal_stamp_material",
    //           b -> b.persistent(EitherHolder.codec(Registries.SEAL_MATERIAL, SealMaterial.CODEC)).networkSynchronized(EitherHolder.streamCodec(Registries.SEAL_MATERIAL, SealMaterial.STREAM_CODEC)));
    //     public static final DataComponentType<EitherHolder<SealSymbol>> SEAL_STAMP_DIE = REGISTRAR.dataComponentType("seal_stamp_die",
    //           b -> b.persistent(EitherHolder.codec(Registries.SEAL_SYMBOL, SealSymbol.CODEC)).networkSynchronized(EitherHolder.streamCodec(Registries.SEAL_SYMBOL, SealSymbol.STREAM_CODEC)));


    //     public static final DataComponentType<PaybackRequest> PAYBACK_TAG_CONTENTS = REGISTRAR.dataComponentType("payback_tag_contents",
    //           b -> b.persistent(PaybackRequest.CODEC).networkSynchronized(PaybackRequest.STREAM_CODEC).cacheEncoding());
    //     public static final DataComponentType<PaybackSubject> PAYBACK_SUBJECT = REGISTRAR.dataComponentType("payback_subject",
    //           b -> b.persistent(PaybackSubject.CODEC).networkSynchronized(PaybackSubject.STREAM_CODEC).cacheEncoding());


    //     public static final DataComponentType<Unit> OPEN = REGISTRAR.dataComponentType("open",
    //           b -> b.networkSynchronized(StreamCodec.unit(Unit.INSTANCE)));
    //     public static final DataComponentType<List<Occupant>> PIGEONS = REGISTRAR.dataComponentType("pigeons",
    //           b -> b.persistent(Occupant.LIST_CODEC).networkSynchronized(Occupant.STREAM_CODEC.apply(ByteBufCodecs.list())).cacheEncoding());
    // }

    // TODO: uncomment after copying
    // public static class CriteriaTriggers {
    //     public static Supplier<MailDeliveredTrigger> MAIL_DELIVERED = REGISTRAR.criterionTrigger("mail_delivered", MailDeliveredTrigger::new);
    //     public static Supplier<BreakPaperBoxWhenFallingTrigger> BREAK_PAPER_BOX_WHEN_FALLING_TRIGGER = REGISTRAR.criterionTrigger("break_paper_box_when_falling", BreakPaperBoxWhenFallingTrigger::new);
    //     public static Supplier<PlayerTrigger> DELIVER_WITH_PIGEON_AND_BAT = REGISTRAR.criterionTrigger("deliver_with_pigeon_and_bat", PlayerTrigger::new);
    //     public static Supplier<PlayerTrigger> SMOKE_PIGEONHOLE = REGISTRAR.criterionTrigger("smoke_pigeonhole", PlayerTrigger::new);
    //     public static Supplier<PlayerTrigger> SCOOP_DIAMOND = REGISTRAR.criterionTrigger("scoop_diamond", PlayerTrigger::new);
    //     public static Supplier<PlayerTrigger> SPAWN_ARCHIMEDES = REGISTRAR.criterionTrigger("spawn_archimedes", PlayerTrigger::new);
    // }

    // TODO: uncomment after copying
    // public static class ItemSubPredicates {
    //     public static Supplier<ItemSubPredicate.Type<ItemPackagePredicate>> PACKAGE_CONTENTS = REGISTRAR.itemSubPredicate("package_contents",
    //           () -> new ItemSubPredicate.Type<>(ItemPackagePredicate.CODEC));
    //     public static Supplier<ItemSubPredicate.Type<ItemOccludingBlockPredicate>> OCCLUDING_BLOCK = REGISTRAR.itemSubPredicate("occluding_block",
    //           () -> new ItemSubPredicate.Type<>(ItemOccludingBlockPredicate.CODEC));
    // }

    // TODO: uncomment after copying
    // public static class Registries {
    //     public static final ResourceKey<Registry<PigeonVariant>> PIGEON_VARIANT =
    //           ResourceKey.createRegistryKey(resource("pigeon_variant"));

    //     public static final ResourceKey<Registry<ServiceAddressDefinition>> SERVICE_ADDRESS_DEFINITION =
    //           ResourceKey.createRegistryKey(resource("service_address"));

    //     public static final ResourceKey<Registry<SealMaterial>> SEAL_MATERIAL =
    //           ResourceKey.createRegistryKey(resource("seal_material"));
    //     public static final ResourceKey<Registry<SealSymbol>> SEAL_SYMBOL =
    //           ResourceKey.createRegistryKey(resource("seal_symbol"));
    // }

    // TODO: uncomment after copying
    // public static class BuggerData {
    //     public static final MailServiceBuggerData MAIL_SERVICE = new MailServiceBuggerData();

    //     public static final EntityData<PigeonholeHandler> PIGEON_PIGEONHOLE_HANDLER =
    //           new EntityData<>(resource("pigeon_pigeonhole_handler"), PigeonholeHandler.CODEC)
    //                 .handle(((entity, handler) -> {
    //                     if (entity instanceof Pigeon pigeon) {
    //                         pigeon.setPigeonholeHandler(handler);
    //                     }
    //                 }));

    //     public static final EntityData<MailboxHandler> COURIER_MAILBOX_HANDLER =
    //           new EntityData<>(resource("courier_mailbox_handler"), MailboxHandler.CODEC)
    //                 .handle(((entity, handler) -> {
    //                     if (entity instanceof PhysicalCourier courier) {
    //                         courier.setMailboxHandler(handler);
    //                     }
    //                 }));

    //     public static final OptionalEntityData<Delivery> COURIER_DELIVERY =
    //           new OptionalEntityData<>(resource("courier_delivery"), Delivery.CODEC)
    //                 .handle((entity, delivery) -> {
    //                     if (entity instanceof PhysicalCourier courier) {
    //                         courier.setDelivery(delivery.orElse(null));
    //                     }
    //                 });
    // }
}
