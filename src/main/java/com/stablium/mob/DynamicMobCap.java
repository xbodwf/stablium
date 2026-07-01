package com.stablium.mob;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import com.stablium.async.AsyncProcessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class DynamicMobCap {
    private static double currentTps = 20.0;
    private static double mobCapMultiplier = 1.0;
    private static final long[] tickDurations = new long[100];
    private static int tickIndex = 0;
    private static long lastTickTime = 0;
    private static int tickCounter = 0;
    private static CompletableFuture<List<Entity>> pendingEntitySnapshot;

    private DynamicMobCap() {}

    public static void init(IEventBus bus) {
        bus.addListener(DynamicMobCap::onServerTickPre);
        bus.addListener(DynamicMobCap::onServerTickPost);
    }

    private static void onServerTickPre(ServerTickEvent.Pre event) {
        if (!Stablium.CONFIG.enableDynamicMobCap.get()) return;
        long now = System.nanoTime();
        if (lastTickTime != 0) {
            long duration = now - lastTickTime;
            tickDurations[tickIndex % tickDurations.length] = duration;
            tickIndex++;
        }
        lastTickTime = now;

        long total = 0;
        int count = Math.min(tickIndex, tickDurations.length);
        if (count > 0) {
            for (int i = 0; i < count; i++) {
                total += tickDurations[i];
            }
            double avgNs = (double) total / count;
            currentTps = Math.min(20.0, 1_000_000_000.0 / Math.max(avgNs, 1_000_000.0));
        }

        if (currentTps < Stablium.CONFIG.dynamicMobCapTpsThresholdLow.get()) {
            mobCapMultiplier = Stablium.CONFIG.dynamicMobCapLowFactor.get();
        } else if (currentTps < Stablium.CONFIG.dynamicMobCapTpsThresholdHigh.get()) {
            mobCapMultiplier = Stablium.CONFIG.dynamicMobCapHighFactor.get();
        } else {
            mobCapMultiplier = 1.0;
        }
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {
        if (!Stablium.CONFIG.enableDynamicMobCap.get()) return;
        tickCounter++;

        if (mobCapMultiplier < 1.0 && tickCounter % 40 == 0) {
            for (var level : event.getServer().getAllLevels()) {
                if (!(level instanceof ServerLevel serverLevel)) continue;
                cullExcessMobs(serverLevel);
            }
        }

        if (tickCounter % 100 == 0 && mobCapMultiplier < 1.0) {
            StabliumConstants.LOGGER.info(
                "DynamicMobCap: TPS={}, multiplier={}, tick={}",
                String.format("%.1f", currentTps), String.format("%.2f", mobCapMultiplier), tickCounter
            );
        }
    }

    private static void cullExcessMobs(ServerLevel level) {
        List<Entity> allEntities = new ArrayList<>();
        level.getEntities().getAll().forEach(allEntities::add);
        if (allEntities.isEmpty()) return;

        var future = AsyncProcessor.submit(() -> {
            int hostiles = 0;
            int passives = 0;
            for (Entity entity : allEntities) {
                if (!entity.isAlive()) continue;
                if (entity instanceof Enemy) hostiles++;
                else if (entity instanceof Mob) passives++;
            }
            return new int[]{hostiles, passives};
        });

        try {
            int[] counts = future.get();
            int hostiles = counts[0];
            int passives = counts[1];

            int targetHostiles = (int) (hostiles * mobCapMultiplier);
            int targetPassives = (int) (passives * mobCapMultiplier);

            int culled = 0;

            if (hostiles > targetHostiles) {
                int toRemove = hostiles - targetHostiles;
                for (Entity entity : allEntities) {
                    if (toRemove <= 0) break;
                    if (!entity.isAlive() || !(entity instanceof Enemy)) continue;
                    if (entity instanceof Mob mob && mob.isPersistenceRequired()) continue;
                    entity.discard();
                    toRemove--;
                    culled++;
                }
            }

            if (passives > targetPassives) {
                int toRemove = passives - targetPassives;
                for (Entity entity : allEntities) {
                    if (toRemove <= 0) break;
                    if (!entity.isAlive() || !(entity instanceof Mob mob)) continue;
                    if (entity instanceof Enemy) continue;
                    if (mob.isPersistenceRequired()) continue;
                    entity.discard();
                    toRemove--;
                    culled++;
                }
            }

            if (culled > 0) {
                StabliumConstants.LOGGER.info(
                    "DynamicMobCap: Culled {} mobs in {} (hostile:{}, passive:{})",
                    culled, level.dimension().location(), hostiles, passives
                );
            }
        } catch (Exception e) {
            StabliumConstants.LOGGER.error("DynamicMobCap async count failed", e);
        }
    }

    public static double getEffectiveMultiplier() {
        return mobCapMultiplier;
    }

    public static double getCurrentTps() {
        return currentTps;
    }
}
