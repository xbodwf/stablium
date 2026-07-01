package com.stablium.block;

import com.stablium.Stablium;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

public final class HopperBalancer {
    private HopperBalancer() {}

    public static boolean shouldSkipPush(HopperBlockEntity hopper) {
        if (!Stablium.CONFIG.enableHopperBalancer.get()) return false;

        Level level = hopper.getLevel();
        if (level == null) return false;

        BlockPos pos = hopper.getBlockPos();
        boolean hasItems = hasItemsInHopper(hopper);
        boolean hasAboveContainer = hasContainerAbove(level, pos);

        if (!hasItems && !hasAboveContainer) {
            return level.getGameTime() % 25 != 0;
        }

        return false;
    }

    private static boolean hasItemsInHopper(HopperBlockEntity hopper) {
        for (int i = 0; i < hopper.getContainerSize(); i++) {
            if (!hopper.getItem(i).isEmpty()) return true;
        }
        return false;
    }

    private static boolean hasContainerAbove(Level level, BlockPos pos) {
        BlockPos above = pos.above();
        return level.getBlockEntity(above) instanceof Container;
    }
}
