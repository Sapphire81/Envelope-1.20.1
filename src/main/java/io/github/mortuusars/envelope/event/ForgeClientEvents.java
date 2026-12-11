package io.github.mortuusars.envelope.event;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.init.ModBlocks;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.world.item.SealedItem;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = Envelope.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public class ForgeClientEvents {
    @SuppressWarnings({"deprecation", "removal"})
    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // TODO: next layer
            // EnvelopeClient.init();
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.LETTER.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.TATTERED_LETTER.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SERVICE_LETTER.get(), RenderType.cutout());
        });
    }

    // TODO: next layer
    // public static void registerMenuScreens() {
    //     event.register(ModMenuTypes.MAILBOX.get(), MailboxScreen::new);
    //     event.register(ModMenuTypes.PACKING.get(), PackingScreen::new);
    //     event.register(ModMenuTypes.PACKAGE.get(), PackageScreen::new);
    //     event.register(ModMenuTypes.PAYBACK_PACKING.get(), PaybackPackingScreen::new);
    //     event.register(ModMenuTypes.PAYBACK_PACKAGE.get(), PaybackPackageScreen::new);
    //     event.register(ModMenuTypes.PAYBACK_TAG.get(), PaybackTagScreen::new);
    // }

    // TODO: next layer
    // public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
    //     event.registerEntityRenderer(ModEntityTypes.PIGEON.get(), PigeonRenderer::new);
    //     event.registerEntityRenderer(ModEntityTypes.CHARRED_PIGEON.get(), CharredPigeonRenderer::new);
    //     event.registerEntityRenderer(ModEntityTypes.COURIER_BAT.get(), CourierBatRenderer::new);
    // }

    // TODO: next layer
    // public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
    //     event.registerLayerDefinition(PigeonRenderer.MODEL_LAYER, PigeonModel::createLayerDefinition);
    //     event.registerLayerDefinition(PigeonBackpackLayer.MODEL_LAYER, PigeonModel::createLayerDefinition);
    //     event.registerLayerDefinition(PigeonHatLayer.MODEL_LAYER, PigeonModel::createLayerDefinition);
    //     event.registerLayerDefinition(CharredPigeonRenderer.MODEL_LAYER, CharredPigeonModel::createLayerDefinition);
    //     event.registerLayerDefinition(CharredPigeonBackpackLayer.MODEL_LAYER, CharredPigeonModel::createLayerDefinition);
    //     event.registerLayerDefinition(BatBackpackLayer.MODEL_LAYER, BatBackpackModel::createLayerDefinition);
    // }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(SealedItem.Client::getSealOverlayColor, ModItems.SEALED_LETTER.get());
        event.register(SealedItem.Client::getSealOverlayColor, ModItems.SEALED_TATTERED_LETTER.get());
        event.register(SealedItem.Client::getSealOverlayColor, ModItems.SEALED_SERVICE_LETTER.get());
        event.register(SealedItem.Client::getSealOverlayColor, ModItems.SEALED_PACKAGE.get());
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(SealedItem.Client::getSealOverlayColor, ModBlocks.SEALED_PACKAGE.get());
    }
}
