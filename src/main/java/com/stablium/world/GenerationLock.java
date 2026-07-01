package com.stablium.world;

import com.stablium.Stablium;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class GenerationLock {
    private static final LongOpenHashSet generatingChunks = new LongOpenHashSet();
    private static final ConcurrentHashMap<ChunkPos, Long> generationRequests = new ConcurrentHashMap<>();
    private static final int LOCK_RADIUS = 3;

    private GenerationLock() {}

    public static boolean tryAcquire(ChunkPos pos) {
        if (!Stablium.CONFIG.enableChunkLoadOptimizer.get()) return true;

        int minX = pos.x - LOCK_RADIUS;
        int maxX = pos.x + LOCK_RADIUS;
        int minZ = pos.z - LOCK_RADIUS;
        int maxZ = pos.z + LOCK_RADIUS;

        synchronized (generatingChunks) {
            for (int dx = minX; dx <= maxX; dx++) {
                for (int dz = minZ; dz <= maxZ; dz++) {
                    if (generatingChunks.contains(ChunkPos.asLong(dx, dz))) {
                        return false;
                    }
                }
            }
            generatingChunks.add(pos.toLong());
            return true;
        }
    }

    public static void release(ChunkPos pos) {
        synchronized (generatingChunks) {
            generatingChunks.remove(pos.toLong());
        }
    }

    public static boolean isGeneratingNearby(ChunkPos pos, int radius) {
        int minX = pos.x - radius;
        int maxX = pos.x + radius;
        int minZ = pos.z - radius;
        int maxZ = pos.z + radius;

        synchronized (generatingChunks) {
            for (int dx = minX; dx <= maxX; dx++) {
                for (int dz = minZ; dz <= maxZ; dz++) {
                    if (generatingChunks.contains(ChunkPos.asLong(dx, dz))) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
