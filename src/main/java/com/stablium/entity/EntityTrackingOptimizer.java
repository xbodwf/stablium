package com.stablium.entity;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import com.stablium.mob.DynamicMobCap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class EntityTrackingOptimizer {
    private static final Map<UUID, Integer> entitySkipTicks = new ConcurrentHashMap<>();
    private static final AtomicInteger skippedUpdates = new AtomicInteger(0);
    private static int tickCounter = 0;

    private EntityTrackingOptimizer() {}

    public static void init(IEventBus bus) {
        bus.addListener(EntityTrackingOptimizer::onServerTickPost);
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {
        if (!Stablium.CONFIG.enableEntityPrioritizer.get()) return;
        tickCounter++;

        if (tickCounter % 100 == 0) {
            int skipped = skippedUpdates.getAndSet(0);
            if (skipped > 0) {
                StabliumConstants.LOGGER.info(
                    "EntityTrackingOptimizer: skipped {} distant entity updates",
                    skipped
                );
            }
        }
    }

    public static boolean shouldSkipTracking(Entity entity, ServerPlayer player) {
        if (!Stablium.CONFIG.enableEntityPrioritizer.get()) return false;
        if (entity == null || player == null) return false;

        double distance = entity.distanceTo(player);
        double tps = DynamicMobCap.getCurrentTps();

        int skipInterval = getSkipInterval(distance, tps);
        if (skipInterval <= 0) return false;

        UUID id = entity.getUUID();
        int tick = entitySkipTicks.getOrDefault(id, 0) + 1;
        entitySkipTicks.put(id, tick);

        if (tick % (skipInterval + 1) != 0) {
            skippedUpdates.incrementAndGet();
            return true;
        }
        return false;
    }

    private static int getSkipInterval(double distance, double tps) {
        if (tps > 18) return 0;
        if (distance < 16) return 0;
        if (distance < 32) return tps < 15 ? 1 : 0;
        if (distance < 64) return tps < 18 ? 2 : 1;
        return tps < 18 ? 4 : 2;
    }

    public static void onEntityRemoved(Entity entity) {
        entitySkipTicks.remove(entity.getUUID());
    }
}
