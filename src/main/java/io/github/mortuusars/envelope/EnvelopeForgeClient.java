package io.github.mortuusars.envelope;

import io.github.mortuusars.envelope.client.gui.GuiSprites;
import io.github.mortuusars.envelope.client.gui.screen.*;
import io.github.mortuusars.envelope.client.gui.tooltip.*;
import io.github.mortuusars.envelope.client.model.BatBackpackModel;
import io.github.mortuusars.envelope.client.model.CharredPigeonModel;
import io.github.mortuusars.envelope.client.model.CourierBatModel;
import io.github.mortuusars.envelope.client.model.PigeonModel;
import io.github.mortuusars.envelope.client.renderer.entity.*;
import io.github.mortuusars.envelope.client.renderer.entity.layer.*;
import io.github.mortuusars.envelope.init.ModBlocks;
import io.github.mortuusars.envelope.init.ModEntityTypes;
import io.github.mortuusars.envelope.init.ModItems;
import io.github.mortuusars.envelope.init.ModMenuTypes;
import io.github.mortuusars.envelope.world.inventory.tooltip.SealDieTooltip;
import io.github.mortuusars.envelope.world.item.SealedItem;
import io.github.mortuusars.envelope.world.item.component.PackageContents;
import io.github.mortuusars.envelope.world.item.component.PaybackRequest;
import io.github.mortuusars.envelope.world.item.component.seal.Seal;
import io.github.mortuusars.envelope.world.item.tooltip.MailAddressTagTooltip;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@EventBusSubscriber(modid = Envelope.ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class EnvelopeForgeClient {
    @SuppressWarnings({"deprecation", "removal"})
    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ModList.get().getModContainerById(Envelope.ID).orElseThrow().registerExtensionPoint(
                    ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> new EnvelopeConfigScreen(parent)));
            EnvelopeClient.init();
            MenuScreens.register(ModMenuTypes.MAILBOX.get(), MailboxScreen::new);
            MenuScreens.register(ModMenuTypes.PACKING.get(), PackingScreen::new);
            MenuScreens.register(ModMenuTypes.PACKAGE.get(), PackageScreen::new);
            MenuScreens.register(ModMenuTypes.PAYBACK_PACKING.get(), PaybackPackingScreen::new);
            MenuScreens.register(ModMenuTypes.PAYBACK_PACKAGE.get(), PaybackPackageScreen::new);
            MenuScreens.register(ModMenuTypes.PAYBACK_TAG.get(), PaybackTagScreen::new);
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.LETTER.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.TATTERED_LETTER.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.SERVICE_LETTER.get(), RenderType.cutout());
        });
    }

    @SubscribeEvent
    public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.PIGEON.get(), PigeonRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.CHARRED_PIGEON.get(), CharredPigeonRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.COURIER_BAT.get(), CourierBatRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(PigeonRenderer.MODEL_LAYER, PigeonModel::createLayerDefinition);
        event.registerLayerDefinition(PigeonBackpackLayer.MODEL_LAYER, PigeonModel::createLayerDefinition);
        event.registerLayerDefinition(PigeonHatLayer.MODEL_LAYER, PigeonModel::createLayerDefinition);
        event.registerLayerDefinition(CharredPigeonRenderer.MODEL_LAYER, CharredPigeonModel::createLayerDefinition);
        event.registerLayerDefinition(CharredPigeonBackpackLayer.MODEL_LAYER, CharredPigeonModel::createLayerDefinition);
        event.registerLayerDefinition(CourierBatRenderer.MODEL_LAYER, CourierBatModel::createLayerDefinition);
        event.registerLayerDefinition(BatBackpackLayer.MODEL_LAYER, BatBackpackModel::createLayerDefinition);
    }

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
    @SubscribeEvent
    public static void registerTooltipFactories(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(MailAddressTagTooltip.class, tooltip -> new MailAddressTagTooltipComponent(tooltip.address()));
        event.register(PackageContents.class, PackageTooltipComponent::new);
        event.register(PaybackRequest.class, PaybackRequestTooltipComponent::new);
        event.register(Seal.class, SealTooltipComponent::new);
        event.register(SealDieTooltip.class, tooltip -> new SealDieTooltipComponent(tooltip.die()));
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        GuiSprites.register(event);
    }
}
