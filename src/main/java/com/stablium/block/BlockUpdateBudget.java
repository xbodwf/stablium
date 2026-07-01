package com.stablium.block;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class BlockUpdateBudget {
    private static int totalUpdates = 0;
    private static int peakUpdates = 0;
    private static boolean warnedThisTick = false;

    private BlockUpdateBudget() {}

    public static void init(IEventBus bus) {
        bus.addListener(BlockUpdateBudget::onServerTickPre);
    }

    public static void recordUpdate() {
        if (!Stablium.CONFIG.enableBlockTickBalancer.get()) return;
        totalUpdates++;
    }

    private static void onServerTickPre(ServerTickEvent.Pre event) {
        if (!Stablium.CONFIG.enableBlockTickBalancer.get()) return;

        int limit = Stablium.CONFIG.blockTickMaxPerChunk.get() * 4;

        if (totalUpdates > limit && !warnedThisTick) {
            warnedThisTick = true;
            StabliumConstants.LOGGER.warn(
                "BlockUpdateBudget: {} updates last tick (limit {}). Redstone/contraptions may cause lag.",
                totalUpdates, limit
            );
        }

        if (totalUpdates > peakUpdates) {
            peakUpdates = totalUpdates;
        }

        totalUpdates = 0;
        warnedThisTick = false;
    }
}
