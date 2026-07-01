package com.stablium.tick;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayDeque;
import java.util.Queue;

public final class TickBudget {
    private static long tickStartNanos = 0;
    private static long phaseStartNanos = 0;
    private static long totalMsThisTick = 0;
    private static int tickCount = 0;
    private static final Queue<Runnable> pendingQueue = new ArrayDeque<>();
    private static boolean budgetExceeded = false;
    private static final double NANOS_TO_MS = 1_000_000.0;

    private TickBudget() {}

    public static void init(IEventBus bus) {
        bus.addListener(TickBudget::onServerTickPre);
        bus.addListener(TickBudget::onServerTickPost);
        bus.addListener(TickBudget::onLevelTickPre);
    }

    private static void onServerTickPre(ServerTickEvent.Pre event) {
        tickStartNanos = System.nanoTime();
        totalMsThisTick = 0;
        budgetExceeded = false;

        int pendingCount = pendingQueue.size();
        if (pendingCount > 0) {
            int toProcess = Math.min(pendingCount, 20);
            for (int i = 0; i < toProcess; i++) {
                Runnable task = pendingQueue.poll();
                if (task != null) {
                    try {
                        task.run();
                    } catch (Exception e) {
                        StabliumConstants.LOGGER.error("Error processing pending task", e);
                    }
                }
            }
        }
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {
        long elapsed = System.nanoTime() - tickStartNanos;
        double elapsedMs = elapsed / NANOS_TO_MS;
        tickCount++;

        if (elapsedMs > Stablium.CONFIG.tickBudgetTotalSafeMs.get()) {
            StabliumConstants.LOGGER.warn(
                "Server tick {} took {}ms (limit: {}ms)",
                tickCount, String.format("%.1f", elapsedMs), Stablium.CONFIG.tickBudgetTotalSafeMs.get()
            );
        }
    }

    private static void onLevelTickPre(LevelTickEvent.Pre event) {
        if (budgetExceeded) return;
        var level = event.getLevel();
        if (!(level instanceof net.minecraft.server.level.ServerLevel)) return;
        phaseStartNanos = System.nanoTime();
    }

    public static void startPhase(TickPhase phase) {
        phaseStartNanos = System.nanoTime();
    }

    public static boolean endPhase(TickPhase phase) {
        long elapsed = System.nanoTime() - phaseStartNanos;
        double elapsedMs = elapsed / NANOS_TO_MS;
        totalMsThisTick += elapsedMs;

        int budgetMs = phase.getBudgetMs();
        if (elapsedMs > budgetMs) {
            StabliumConstants.LOGGER.warn(
                "TickBudget: {} took {}ms (budget: {}ms)",
                phase.name(), String.format("%.1f", elapsedMs), budgetMs
            );
            if (totalMsThisTick > Stablium.CONFIG.tickBudgetTotalSafeMs.get()) {
                budgetExceeded = true;
                return true;
            }
        }
        return false;
    }

    public static boolean isBudgetExceeded() {
        return budgetExceeded;
    }

    public static void enqueuePending(Runnable task) {
        pendingQueue.offer(task);
    }

    public static int getPendingCount() {
        return pendingQueue.size();
    }

    public static double getCurrentTickMs() {
        return totalMsThisTick;
    }

    public static int getTickCount() {
        return tickCount;
    }
}
