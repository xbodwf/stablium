package com.stablium.memory;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryNotificationInfo;
import java.util.concurrent.atomic.AtomicLong;

public final class MemoryOptimizer {
    private static final AtomicLong heapUsedAtLastCheck = new AtomicLong(0);
    private static final AtomicLong heapMax = new AtomicLong(0);
    private static int memTickCounter = 0;
    private static boolean gcRequested = false;

    private MemoryOptimizer() {}

    public static void init(IEventBus bus) {
        bus.addListener(MemoryOptimizer::onServerTickPost);

        MemoryMXBean memBean = ManagementFactory.getMemoryMXBean();
        heapMax.set(Runtime.getRuntime().maxMemory());

        StabliumConstants.LOGGER.info(
            "MemoryOptimizer: maxHeap={}MB, initial used={}MB",
            heapMax.get() / 1024 / 1024,
            memBean.getHeapMemoryUsage().getUsed() / 1024 / 1024
        );
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {
        if (!Stablium.CONFIG.enableMemoryOptimizer.get()) return;
        memTickCounter++;

        if (memTickCounter % 200 == 0) {
            checkMemory();
        }
    }

    private static void checkMemory() {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        long max = runtime.maxMemory();
        double ratio = (double) used / max;

        if (ratio > 0.85) {
            StabliumConstants.LOGGER.warn(
                "MemoryOptimizer: heap at {}% ({}MB/{}MB), requesting GC",
                String.format("%.0f", ratio * 100),
                used / 1024 / 1024, max / 1024 / 1024
            );
            System.gc();
        }
    }

    public static long getHeapUsed() {
        return Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
    }

    public static long getHeapMax() {
        return Runtime.getRuntime().maxMemory();
    }

    public static double getHeapUsageRatio() {
        long max = Runtime.getRuntime().maxMemory();
        if (max == 0) return 0;
        return (double) (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / max;
    }
}
