package io.github.mortuusars.envelope.world.level;

import io.github.mortuusars.envelope.Envelope;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.common.world.ForgeChunkManager;

import java.util.Set;
import java.util.UUID;

public final class CourierChunkTickets {
    private CourierChunkTickets() {
    }

    public static void register() {
        ForgeChunkManager.setForcedChunkLoadingCallback(Envelope.ID, (level, tickets) -> {
            Set.copyOf(tickets.getBlockTickets().keySet()).forEach(tickets::removeAllTickets);
            Set.copyOf(tickets.getEntityTickets().keySet()).forEach(tickets::removeAllTickets);
        });
    }

    public static boolean spawn(ServerLevel level, Entity entity) {
        ChunkPos chunk = entity.chunkPosition();
        if (!level.hasChunk(chunk.x, chunk.z)) {
            return false;
        }

        UUID owner = entity.getUUID();
        boolean held = ForgeChunkManager.forceChunk(level, Envelope.ID, owner, chunk.x, chunk.z, true, false);
        try {
            return level.tryAddFreshEntityWithPassengers(entity);
        } finally {
            if (held) {
                ForgeChunkManager.forceChunk(level, Envelope.ID, owner, chunk.x, chunk.z, false, false);
            }
        }
    }
}
