package com.stablium.world;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashSet;
import java.util.Set;

public final class ChunkUnloadOptimizer {
    private static int tickCounter = 0;

    private ChunkUnloadOptimizer() {}

    public static void init(IEventBus bus) {
        bus.addListener(ChunkUnloadOptimizer::onServerTickPost);
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {
        if (!Stablium.CONFIG.enableChunkUnloadOptimizer.get()) return;

        tickCounter++;
        if (tickCounter % 100 != 0) return;

        int unloadDistance = Stablium.CONFIG.chunkUnloadDistance.get();

        for (ServerLevel level : event.getServer().getAllLevels()) {
            int totalChunks = level.getChunkSource().getLoadedChunksCount();
            Set<Long> playerChunks = new HashSet<>();
            for (var player : level.players()) {
                int px = player.chunkPosition().x;
                int pz = player.chunkPosition().z;
                for (int dx = -unloadDistance; dx <= unloadDistance; dx++) {
                    for (int dz = -unloadDistance; dz <= unloadDistance; dz++) {
                        playerChunks.add(net.minecraft.world.level.ChunkPos.asLong(px + dx, pz + dz));
                    }
                }
            }

            int expectedChunks = playerChunks.size();
            if (totalChunks > expectedChunks * 2 && totalChunks > 100) {
                StabliumConstants.LOGGER.info(
                    "ChunkUnload: {} loaded chunks, ~{} player-close expected (dist {}). System will unload naturally.",
                    totalChunks, expectedChunks, unloadDistance
                );
            }
        }
    }
}
