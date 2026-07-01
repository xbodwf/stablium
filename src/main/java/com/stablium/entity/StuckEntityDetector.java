package com.stablium.entity;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class StuckEntityDetector {
    private static final Object2IntOpenHashMap<Entity> fallingBlockTickCounts = new Object2IntOpenHashMap<>();
    private static final Object2IntOpenHashMap<Entity> entityLongTickCounts = new Object2IntOpenHashMap<>();

    private StuckEntityDetector() {}

    public static void init(IEventBus bus) {
        bus.addListener(StuckEntityDetector::onLevelTickPost);
    }

    private static void onLevelTickPost(LevelTickEvent.Post event) {
        if (!Stablium.CONFIG.enableStuckEntityDetector.get()) return;
        var level = event.getLevel();
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) return;

        long nanoStart = System.nanoTime();
        int removedFallingBlocks = 0;
        int flaggedEntities = 0;

        var entities = serverLevel.getEntities().getAll();
        int maxFallingTicks = Stablium.CONFIG.fallingBlockMaxTicks.get();
        int warnMs = Stablium.CONFIG.entityTickWarnMs.get();

        for (Entity entity : entities) {
            if (entity instanceof FallingBlockEntity fbe) {
                int ticks = fallingBlockTickCounts.getOrDefault(fbe, 0) + 1;
                if (ticks > maxFallingTicks) {
                    BlockPos pos = fbe.blockPosition();
                    StabliumConstants.LOGGER.info(
                        "Removing stuck FallingBlockEntity at {} ({} ticks)",
                        pos, ticks
                    );
                    fbe.discard();
                    fallingBlockTickCounts.removeInt(fbe);
                    removedFallingBlocks++;
                } else {
                    fallingBlockTickCounts.put(fbe, ticks);
                }
            }
        }

        long elapsed = System.nanoTime() - nanoStart;
        if (elapsed > 1_000_000) {
            int totalCount = 0;
            for (Entity e : entities) { totalCount++; }
            StabliumConstants.LOGGER.warn(
                "StuckEntityDetector took {}ms for {} entities",
                String.format("%.1f", elapsed / 1_000_000.0), totalCount
            );
        }
    }

    public static void onEntityRemoved(Entity entity) {
        fallingBlockTickCounts.removeInt(entity);
        entityLongTickCounts.removeInt(entity);
    }
}
