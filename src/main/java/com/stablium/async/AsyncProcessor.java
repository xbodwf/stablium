package com.stablium.async;

import com.stablium.Stablium;
import com.stablium.StabliumConstants;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Supplier;

public final class AsyncProcessor {
    private static final int CORES = Math.max(1, Runtime.getRuntime().availableProcessors() - 1);
    private static ForkJoinPool pool;
    private static final List<CompletableFuture<?>> pendingFutures = new ArrayList<>();
    private static int submittedCount = 0;
    private static int completedCount = 0;

    private AsyncProcessor() {}

    public static void init(IEventBus bus) {
        pool = new ForkJoinPool(
            Math.min(CORES, 4),
            ForkJoinPool.defaultForkJoinWorkerThreadFactory,
            null, false
        );

        bus.addListener(AsyncProcessor::onServerTickPre);
        bus.addListener(AsyncProcessor::onServerTickPost);

        StabliumConstants.LOGGER.info(
            "AsyncProcessor: {} worker threads available", pool.getParallelism()
        );
    }

    private static void onServerTickPre(ServerTickEvent.Pre event) {
        if (!Stablium.CONFIG.enableAsyncProcessor.get()) return;
        drainCompleted();
    }

    private static void onServerTickPost(ServerTickEvent.Post event) {
        if (!Stablium.CONFIG.enableAsyncProcessor.get()) return;
        if (pendingFutures.size() > 100) {
            drainCompleted();
        }
    }

    private static void drainCompleted() {
        List<CompletableFuture<?>> stillPending = new ArrayList<>();
        for (var future : pendingFutures) {
            if (future.isDone()) {
                completedCount++;
                try {
                    future.get();
                } catch (Exception e) {
                    StabliumConstants.LOGGER.error("Async task failed", e);
                }
            } else {
                stillPending.add(future);
            }
        }
        pendingFutures.clear();
        pendingFutures.addAll(stillPending);
    }

    public static <T> CompletableFuture<T> submit(Supplier<T> task) {
        if (!Stablium.CONFIG.enableAsyncProcessor.get()) {
            return CompletableFuture.completedFuture(task.get());
        }
        submittedCount++;
        CompletableFuture<T> future = CompletableFuture.supplyAsync(task, pool);
        synchronized (pendingFutures) {
            pendingFutures.add(future);
        }
        return future;
    }

    public static CompletableFuture<Void> submitRunnable(Runnable task) {
        if (!Stablium.CONFIG.enableAsyncProcessor.get()) {
            task.run();
            return CompletableFuture.completedFuture(null);
        }
        submittedCount++;
        CompletableFuture<Void> future = CompletableFuture.runAsync(task, pool);
        synchronized (pendingFutures) {
            pendingFutures.add(future);
        }
        return future;
    }

    public static void shutdown() {
        if (pool != null && !pool.isShutdown()) {
            pool.shutdown();
            try {
                pool.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public static int getPendingCount() {
        synchronized (pendingFutures) {
            return (int) pendingFutures.stream().filter(f -> !f.isDone()).count();
        }
    }

    public static int getSubmittedCount() { return submittedCount; }
    public static int getCompletedCount() { return completedCount; }
}
