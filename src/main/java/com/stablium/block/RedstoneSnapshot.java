package com.stablium.block;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class RedstoneSnapshot {
    private static final Long2IntOpenHashMap powerCache = new Long2IntOpenHashMap();

    private RedstoneSnapshot() {}

    public static int getLastPower(BlockPos pos) {
        long key = pos.asLong();
        return powerCache.containsKey(key) ? powerCache.get(key) : -1;
    }

    public static void setLastPower(BlockPos pos, int power) {
        long key = pos.asLong();
        if (power <= 0) {
            powerCache.remove(key);
        } else {
            powerCache.put(key, power);
        }
    }

    public static int computePower(Level level, BlockPos pos, BlockState state) {
        if (!state.is(Blocks.REDSTONE_WIRE)) return 0;

        int power = 0;
        for (var dir : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = pos.relative(dir);
            BlockState neighborState = level.getBlockState(neighbor);
            if (neighborState.is(Blocks.REDSTONE_WIRE)) {
                power = Math.max(power, neighborState.getValue(
                    net.minecraft.world.level.block.RedStoneWireBlock.POWER
                ) - 1);
            } else if (neighborState.is(Blocks.REDSTONE_BLOCK)) {
                power = 15;
            } else if (neighborState.is(Blocks.LEVER) || neighborState.is(Blocks.STONE_BUTTON)) {
                power = Math.max(power, 15);
            }
        }
        return power;
    }

    public static void clear() {
        powerCache.clear();
    }

    public static int size() {
        return powerCache.size();
    }
}
