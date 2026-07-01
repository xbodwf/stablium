package com.stablium.entity;

import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class EntityTickTracker {
    private static final Map<Entity, Integer> skipUntil = new ConcurrentHashMap<>();
    private static int tick = 0;
    private static int skippedCount = 0;

    public static void addSkipped(Entity entity, int interval) {
        skipUntil.put(entity, tick + interval);
        skippedCount++;
    }

    public static int getSkipUntil(Entity entity) {
        return skipUntil.getOrDefault(entity, 0);
    }

    public static void advanceTick() {
        tick++;
    }

    public static int getTick() {
        return tick;
    }

    public static int getAndResetSkippedCount() {
        int c = skippedCount;
        skippedCount = 0;
        return c;
    }

    public static void remove(Entity entity) {
        skipUntil.remove(entity);
    }
}
