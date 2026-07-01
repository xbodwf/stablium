package com.stablium.collision;

import com.stablium.Stablium;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.ArrayList;
import java.util.List;

public final class CollisionCache {
    private static final int CELL_SIZE = 16;
    private static final Long2ObjectOpenHashMap<List<Entity>> grid = new Long2ObjectOpenHashMap<>();
    private static final List<Entity> allEntities = new ArrayList<>();

    private CollisionCache() {}

    public static void init(IEventBus bus) {
        bus.addListener(CollisionCache::onEntityJoin);
        bus.addListener(CollisionCache::onEntityLeave);
    }

    private static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!Stablium.CONFIG.enableCollisionCache.get()) return;
        if (event.getLevel().isClientSide) return;

        Entity entity = event.getEntity();
        synchronized (allEntities) {
            allEntities.add(entity);
        }
        addToGrid(entity);
    }

    private static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (!Stablium.CONFIG.enableCollisionCache.get()) return;
        if (event.getLevel().isClientSide) return;

        Entity entity = event.getEntity();
        synchronized (allEntities) {
            allEntities.remove(entity);
        }
    }

    public static List<Entity> getNearby(Entity entity) {
        if (!Stablium.CONFIG.enableCollisionCache.get()) return List.of();
        if (grid.isEmpty()) return List.of();

        AABB box = entity.getBoundingBox();
        if (box == null) return List.of();

        int minCellX = floorDiv(box.minX, CELL_SIZE);
        int maxCellX = floorDiv(box.maxX, CELL_SIZE);
        int minCellZ = floorDiv(box.minZ, CELL_SIZE);
        int maxCellZ = floorDiv(box.maxZ, CELL_SIZE);

        List<Entity> result = new ArrayList<>();
        for (int cx = minCellX; cx <= maxCellX; cx++) {
            for (int cz = minCellZ; cz <= maxCellZ; cz++) {
                long key = cellKey(cx, cz);
                List<Entity> cell = grid.get(key);
                if (cell != null) {
                    result.addAll(cell);
                }
            }
        }
        return result;
    }

    private static void addToGrid(Entity entity) {
        if (!entity.isAlive()) return;
        AABB box = entity.getBoundingBox();
        if (box == null) return;

        int minCellX = floorDiv(box.minX, CELL_SIZE);
        int maxCellX = floorDiv(box.maxX, CELL_SIZE);
        int minCellZ = floorDiv(box.minZ, CELL_SIZE);
        int maxCellZ = floorDiv(box.maxZ, CELL_SIZE);

        for (int cx = minCellX; cx <= maxCellX; cx++) {
            for (int cz = minCellZ; cz <= maxCellZ; cz++) {
                long key = cellKey(cx, cz);
                List<Entity> cell = grid.computeIfAbsent(key, k -> new ArrayList<>());
                cell.add(entity);
            }
        }
    }

    private static long cellKey(int cx, int cz) {
        return ((long) cx << 32) | (cz & 0xFFFFFFFFL);
    }

    private static int floorDiv(double value, int divisor) {
        return (int) Math.floor(value / divisor);
    }
}
