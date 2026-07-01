package com.stablium.block;

import com.stablium.Stablium;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class FluidTicker {
    private static final int MAX_FLOW_PER_TICK = 200;
    private static int tickCounter = 0;

    private FluidTicker() {}

    public static void init(IEventBus bus) {
        bus.addListener(FluidTicker::onLevelTickPre);
    }

    private static void onLevelTickPre(LevelTickEvent.Pre event) {
        if (!Stablium.CONFIG.enableFluidTicker.get()) return;
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        int interval = Stablium.CONFIG.fluidTickInterval.get();
        tickCounter++;
        if (tickCounter % Math.max(interval, 1) != 0) return;

        int processed = 0;
        int maxY = level.dimensionType().minY() + level.dimensionType().height() - 20;
        int minY = level.dimensionType().minY() + 3;

        for (int i = 0; i < MAX_FLOW_PER_TICK && processed < MAX_FLOW_PER_TICK; i++) {
            int x = level.random.nextInt(30000) - 15000;
            int z = level.random.nextInt(30000) - 15000;
            int y = minY + level.random.nextInt(maxY - minY);

            BlockPos pos = new BlockPos(x, y, z);
            if (!level.isLoaded(pos)) continue;

            BlockState state = level.getBlockState(pos);
            if (state.isAir()) continue;

            FluidState fluidState = state.getFluidState();
            if (fluidState.isEmpty() || !fluidState.isSource()) continue;

            state.randomTick(level, pos, level.random);
            processed++;
        }
    }
}
