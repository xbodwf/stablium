package com.stablium.block;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public final class BlockTickBalancer {
    private static final AtomicInteger skippedBlocksTotal = new AtomicInteger(0);
    private static final AtomicLong totalBlockTickTime = new AtomicLong(0);
    private static int currentChunkPending = 0;

    private BlockTickBalancer() {}

    public static void init(IEventBus bus) {
        bus.addListener(BlockTickBalancer::onLevelTickPre);
        bus.addListener(BlockTickBalancer::onLevelTickPost);
    }

    private static void onLevelTickPre(LevelTickEvent.Pre event) {
        if (!Stablium.CONFIG.enableBlockTickBalancer.get()) return;
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        totalBlockTickTime.set(System.nanoTime());
    }

    private static void onLevelTickPost(LevelTickEvent.Post event) {
        if (!Stablium.CONFIG.enableBlockTickBalancer.get()) return;
        if (!(event.getLevel() instanceof ServerLevel serverLevel)) return;
        long elapsed = System.nanoTime() - totalBlockTickTime.get();
        double elapsedMs = elapsed / 1_000_000.0;
        if (elapsedMs > 15) {
            StabliumConstants.LOGGER.warn(
                "BlockTickBalancer: Level tick block processing took {}ms",
                String.format("%.1f", elapsedMs)
            );
        }
    }

    public static void setCurrentChunkPending(int pending) {
        currentChunkPending = pending;
    }

    public static int getCurrentChunkPending() {
        return currentChunkPending;
    }

    public static boolean shouldProcessBlockTick(LevelChunk chunk, int pendingCount) {
        if (!Stablium.CONFIG.enableBlockTickBalancer.get()) return true;
        int maxPerChunk = Stablium.CONFIG.blockTickMaxPerChunk.get();
        if (pendingCount > maxPerChunk) {
            skippedBlocksTotal.addAndGet(pendingCount - maxPerChunk);
            return false;
        }
        return true;
    }

    public static void incrementSkippedBlocks(int count) {
        skippedBlocksTotal.addAndGet(count);
    }

    public static int getSkippedBlocksTotal() {
        return skippedBlocksTotal.get();
    }
}
