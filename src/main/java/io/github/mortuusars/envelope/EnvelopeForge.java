package io.github.mortuusars.envelope;

import io.github.mortuusars.envelope.event.ForgeEvents;
import io.github.mortuusars.envelope.network.Packets;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod("envelope")
public final class EnvelopeForge {
    public EnvelopeForge() {
        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();
        Envelope.init(eventBus);

        ModLoadingContext context = ModLoadingContext.get();
        context.registerConfig(ModConfig.Type.SERVER, Config.Server.SPEC);
        context.registerConfig(ModConfig.Type.COMMON, Config.Common.SPEC);
        context.registerConfig(ModConfig.Type.CLIENT, Config.Client.SPEC);

        ForgeEvents.register(eventBus);
        Packets.init();
    }
}
