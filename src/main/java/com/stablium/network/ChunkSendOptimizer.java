package com.stablium.network;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import com.stablium.mob.DynamicMobCap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;

public final class ChunkSendOptimizer {
    private static final AtomicInteger chunksSentThisTick = new AtomicInteger(0);
    private static final Queue<Runnable> pendingSends = new ConcurrentLinkedQueue<>();
    private static int tickCounter = 0;

    private ChunkSendOptimizer() {}

    public static void init(IEventBus bus) {
        bus.addListener(ChunkSendOptimizer::onServerTickPre);
        bus.addListener(ChunkSendOptimizer::onServerTickPost);
    }

    private static void onServerTickPre(ServerTickEvent.Pre event) {
        chunksSentThisTick.set(0);

        int maxPerTick = getMaxChunksPerTick();
        int processed = 0;
        while (processed < maxPerTick) {
            Runnable task = pendingSends.poll();
            if (task == null) break;
            try {
                task.run();
                processed++;
            } catch (Exception e) {
                StabliumConstants.LOGGER.error("ChunkSendOptimizer: send failed", e);
            }
        }
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {
        tickCounter++;
        int sent = chunksSentThisTick.get();
        int maxPerTick = getMaxChunksPerTick();
        if (sent > maxPerTick) {
            StabliumConstants.LOGGER.warn(
                "ChunkSendOptimizer: {} chunks sent this tick (limit: {})",
                sent, maxPerTick
            );
        }
    }

    public static boolean allowChunkSend() {
        int maxPerTick = getMaxChunksPerTick();
        return chunksSentThisTick.incrementAndGet() <= maxPerTick;
    }

    public static void enqueuePendingSend(Runnable task) {
        pendingSends.offer(task);
    }

    private static int getMaxChunksPerTick() {
        double tps = DynamicMobCap.getCurrentTps();
        int base = 8;
        if (tps < 10) return base / 2;
        if (tps < 15) return base;
        return base * 2;
    }

    public static int getPendingCount() {
        return pendingSends.size();
    }

    public static int getChunksSentThisTick() {
        return chunksSentThisTick.get();
    }
}
