package io.github.mortuusars.envelope.event;

import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import io.github.mortuusars.envelope.command.EnvelopeCommand;
import io.github.mortuusars.envelope.init.ModCriteriaTriggers;
import io.github.mortuusars.envelope.init.ModEntityTypes;
import io.github.mortuusars.envelope.world.VillagerPigeonFeeding;
import io.github.mortuusars.envelope.world.entity.CharredPigeon;
import io.github.mortuusars.envelope.world.entity.CourierBat;
import io.github.mortuusars.envelope.world.entity.Pigeon;
import io.github.mortuusars.envelope.world.entity.spawner.BackgroundCourierSpawner;
import io.github.mortuusars.envelope.world.entity.spawner.DroppedMailSpawner;
import io.github.mortuusars.envelope.world.entity.spawner.FinishedBackgroundCourierSpawner;
import io.github.mortuusars.envelope.world.entity.spawner.PigeonInStructureSpawner;
import io.github.mortuusars.envelope.world.entity.spawner.Spawner;
import io.github.mortuusars.envelope.world.level.CourierChunkTickets;
import io.github.mortuusars.envelope.world.mail.MailService;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

import java.util.List;

public final class ForgeEvents {
    private static final List<Spawner> SPAWNERS = List.of(new BackgroundCourierSpawner(),
            new FinishedBackgroundCourierSpawner(), new DroppedMailSpawner());
    private static final java.util.Map<ServerLevel, PigeonInStructureSpawner> STRUCTURE_SPAWNERS = new java.util.WeakHashMap<>();

    private ForgeEvents() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(ForgeEvents::setup);
        modBus.addListener(ForgeEvents::attributes);
        modBus.addListener(ForgeEvents::spawnPlacements);

        IEventBus gameBus = MinecraftForge.EVENT_BUS;
        gameBus.addListener(ForgeEvents::registerCommands);
        gameBus.addListener(ForgeEvents::serverTick);
        gameBus.addListener(ForgeEvents::levelTick);
        gameBus.addListener(ForgeEvents::villagerTick);
        gameBus.addListener(ForgeEvents::villagerInteraction);
        gameBus.addListener(ForgeEvents::livingDeath);
        gameBus.addListener(ForgeEvents::livingConversion);
        gameBus.addListener(ForgeEvents::copyPlayer);
        gameBus.addListener(ForgeEvents::appendItemTooltip);
    }

    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            CourierChunkTickets.register();
            ModCriteriaTriggers.register();
            CommonEvents.commonSetup();
        });
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ModEntityTypes.PIGEON.get(), Pigeon.createAttributes().build());
        event.put(ModEntityTypes.CHARRED_PIGEON.get(), CharredPigeon.createAttributes().build());
        event.put(ModEntityTypes.COURIER_BAT.get(), CourierBat.createAttributes().build());
    }

    private static void spawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ModEntityTypes.PIGEON.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING,
                Pigeon::checkSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ModEntityTypes.CHARRED_PIGEON.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING,
                CharredPigeon::checkSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private static void registerCommands(RegisterCommandsEvent event) {
        EnvelopeCommand.register(event.getDispatcher(), event.getBuildContext());
    }

    private static void serverTick(TickEvent.ServerTickEvent event) {
        ServerLevel overworld = event.getServer().overworld();
        if (event.phase == TickEvent.Phase.END && overworld != null) {
            MailService.of(overworld).tick();
        }
    }

    private static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level) {
            SPAWNERS.forEach(spawner -> spawner.tick(level));
            if (level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) {
                STRUCTURE_SPAWNERS.computeIfAbsent(level, ignored -> new PigeonInStructureSpawner())
                        .tick(level, level.getServer().isSpawningMonsters(), level.getServer().isSpawningAnimals());
            }
        }
    }

    private static void villagerTick(LivingEvent.LivingTickEvent event) {
        if (event.getEntity() instanceof Villager villager && villager.level() instanceof ServerLevel) {
            VillagerPigeonFeeding.tick(villager);
        }
    }

    private static void villagerInteraction(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof Villager villager && event.getLevel() instanceof ServerLevel) {
            VillagerPigeonFeeding.tick(villager);
        }
    }

    private static void livingDeath(LivingDeathEvent event) {
        if (event.getEntity().level() instanceof ServerLevel) {
            CommonEvents.livingDeath(event.getEntity(), event.getSource());
        }
    }

    private static void livingConversion(LivingConversionEvent.Post event) {
        if (event.getOutcome() instanceof ZombieVillager villager && villager.level() instanceof ServerLevel level) {
            Pigeon.trySpawnGhost(level, villager);
        }
    }

    private static void copyPlayer(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer oldPlayer && event.getEntity() instanceof ServerPlayer player) {
            ServerEvents.playerCopy(oldPlayer, player, !event.isWasDeath());
        }
    }

    private static void appendItemTooltip(ItemTooltipEvent event) {
        var player = event.getEntity();
        CommonEvents.appendTooltipLines(event.getItemStack(), player == null ? null : player.level(),
                player, event.getFlags(), event.getToolTip()::add);
    }
}
