package com.stablium.world;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.concurrent.atomic.AtomicInteger;

public final class ChunkLoadOptimizer {
    private static final AtomicInteger chunksLoadedThisTick = new AtomicInteger(0);
    private static final AtomicInteger chunksLoadedLastSecond = new AtomicInteger(0);
    private static int tickCounter = 0;

    private ChunkLoadOptimizer() {}

    public static void init(IEventBus bus) {
        bus.addListener(ChunkLoadOptimizer::onServerTickPre);
        bus.addListener(ChunkLoadOptimizer::onChunkLoad);
        bus.addListener(ChunkLoadOptimizer::onLevelTickPost);
    }

    private static void onServerTickPre(ServerTickEvent.Pre event) {
        if (!Stablium.CONFIG.enableChunkLoadOptimizer.get()) return;
        int previous = chunksLoadedThisTick.getAndSet(0);
        tickCounter++;
        if (tickCounter % 20 == 0) {
            chunksLoadedLastSecond.set(previous);
        }
    }

    private static void onLevelTickPost(LevelTickEvent.Post event) {
        if (!Stablium.CONFIG.enableChunkLoadOptimizer.get()) return;
        int loaded = chunksLoadedThisTick.get();
        int maxPerTick = Stablium.CONFIG.chunkLoadMaxPerTick.get();
        if (loaded > maxPerTick) {
            StabliumConstants.LOGGER.warn(
                "ChunkLoadOptimizer: {} chunks loaded this tick (limit: {})",
                loaded, maxPerTick
            );
        }
    }

    private static void onChunkLoad(ChunkEvent.Load event) {
        if (!Stablium.CONFIG.enableChunkLoadOptimizer.get()) return;
        chunksLoadedThisTick.incrementAndGet();
    }

    public static boolean allowChunkLoad() {
        if (!Stablium.CONFIG.enableChunkLoadOptimizer.get()) return true;
        int maxPerTick = Stablium.CONFIG.chunkLoadMaxPerTick.get();
        return chunksLoadedThisTick.get() < maxPerTick;
    }

    public static int getChunksLoadedThisTick() {
        return chunksLoadedThisTick.get();
    }

    public static int getChunksLoadedLastSecond() {
        return chunksLoadedLastSecond.get();
    }
}
