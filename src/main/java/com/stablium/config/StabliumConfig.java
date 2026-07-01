package com.stablium.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class StabliumConfig {
    public final ModConfigSpec spec;

    // TickBudget
    public final ModConfigSpec.IntValue tickBudgetEntityMs;
    public final ModConfigSpec.IntValue tickBudgetBlockTickMs;
    public final ModConfigSpec.IntValue tickBudgetSpawningMs;
    public final ModConfigSpec.IntValue tickBudgetChunkLoadMs;
    public final ModConfigSpec.IntValue tickBudgetTotalSafeMs;

    // EntityPrioritizer
    public final ModConfigSpec.BooleanValue enableEntityPrioritizer;

    // StuckEntityDetector
    public final ModConfigSpec.BooleanValue enableStuckEntityDetector;
    public final ModConfigSpec.IntValue fallingBlockMaxTicks;
    public final ModConfigSpec.IntValue entityTickWarnMs;

    // DynamicMobCap
    public final ModConfigSpec.BooleanValue enableDynamicMobCap;
    public final ModConfigSpec.DoubleValue dynamicMobCapTpsThresholdHigh;
    public final ModConfigSpec.DoubleValue dynamicMobCapTpsThresholdLow;
    public final ModConfigSpec.DoubleValue dynamicMobCapHighFactor;
    public final ModConfigSpec.DoubleValue dynamicMobCapLowFactor;

    // BlockTickBalancer
    public final ModConfigSpec.BooleanValue enableBlockTickBalancer;
    public final ModConfigSpec.IntValue blockTickMaxPerChunk;

    // ChunkLoadOptimizer
    public final ModConfigSpec.BooleanValue enableChunkLoadOptimizer;
    public final ModConfigSpec.IntValue chunkLoadMaxPerTick;

    // CollisionCache
    public final ModConfigSpec.BooleanValue enableCollisionCache;

    // HopperBalancer
    public final ModConfigSpec.BooleanValue enableHopperBalancer;
    public final ModConfigSpec.IntValue hopperBaseInterval;
    public final ModConfigSpec.DoubleValue hopperTpsThreshold;
    public final ModConfigSpec.DoubleValue hopperSlowFactor;

    // MemoryOptimizer
    public final ModConfigSpec.BooleanValue enableMemoryOptimizer;

    // AsyncProcessor
    public final ModConfigSpec.BooleanValue enableAsyncProcessor;
    public final ModConfigSpec.IntValue asyncMaxWorkerThreads;

    // EntityActivationRange
    public final ModConfigSpec.BooleanValue enableEntityActivationRange;
    public final ModConfigSpec.IntValue activationRangeBlocks;
    public final ModConfigSpec.IntValue inactiveEntityTickInterval;

    // ChunkUnloadOptimizer
    public final ModConfigSpec.BooleanValue enableChunkUnloadOptimizer;
    public final ModConfigSpec.IntValue chunkUnloadDistance;

    // ItemMerger
    public final ModConfigSpec.BooleanValue enableItemMerger;
    public final ModConfigSpec.IntValue itemMergeRadius;
    public final ModConfigSpec.IntValue itemMergeMaxStack;
    public final ModConfigSpec.BooleanValue enableXpMerge;
    public final ModConfigSpec.IntValue itemMergeScanInterval;

    // FluidTicker
    public final ModConfigSpec.BooleanValue enableFluidTicker;
    public final ModConfigSpec.IntValue fluidTickInterval;

    public StabliumConfig() {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("TickBudget - Core safety valve that limits tick phase durations")
            .push("tickBudget");
        tickBudgetEntityMs = builder
            .comment("Max ms allowed for entity ticking per tick")
            .defineInRange("tickBudgetEntityMs", 25, 5, 100);
        tickBudgetBlockTickMs = builder
            .comment("Max ms allowed for block ticking per tick")
            .defineInRange("tickBudgetBlockTickMs", 20, 5, 100);
        tickBudgetSpawningMs = builder
            .comment("Max ms allowed for mob spawning per tick")
            .defineInRange("tickBudgetSpawningMs", 5, 1, 50);
        tickBudgetChunkLoadMs = builder
            .comment("Max ms allowed for chunk loading per tick")
            .defineInRange("tickBudgetChunkLoadMs", 10, 1, 50);
        tickBudgetTotalSafeMs = builder
            .comment("Total safe limit per tick before skipping")
            .defineInRange("tickBudgetTotalSafeMs", 40, 10, 100);
        builder.pop();

        builder.comment("EntityPrioritizer - Reorders entity iteration priority")
            .push("entityPrioritizer");
        enableEntityPrioritizer = builder
            .comment("Enable entity prioritization (Player > Hostile > Passive > Item > XP > Other)")
            .define("enableEntityPrioritizer", true);
        builder.pop();

        builder.comment("StuckEntityDetector - Detects and removes stuck entities")
            .push("stuckEntityDetector");
        enableStuckEntityDetector = builder
            .comment("Enable stuck entity detection")
            .define("enableStuckEntityDetector", true);
        fallingBlockMaxTicks = builder
            .comment("Max ticks a FallingBlockEntity can exist before removal")
            .defineInRange("fallingBlockMaxTicks", 600, 100, 12000);
        entityTickWarnMs = builder
            .comment("Entity tick duration (ms) threshold to flag as stuck")
            .defineInRange("entityTickWarnMs", 10, 5, 50);
        builder.pop();

        builder.comment("DynamicMobCap - Adjusts mob caps based on TPS")
            .push("dynamicMobCap");
        enableDynamicMobCap = builder
            .comment("Enable dynamic mob cap adjustment")
            .define("enableDynamicMobCap", true);
        dynamicMobCapTpsThresholdHigh = builder
            .comment("TPS below which high reduction factor is applied")
            .defineInRange("dynamicMobCapTpsThresholdHigh", 15.0, 5.0, 20.0);
        dynamicMobCapTpsThresholdLow = builder
            .comment("TPS below which low reduction factor is applied")
            .defineInRange("dynamicMobCapTpsThresholdLow", 10.0, 5.0, 20.0);
        dynamicMobCapHighFactor = builder
            .comment("Mob cap multiplier when TPS < high threshold")
            .defineInRange("dynamicMobCapHighFactor", 0.5, 0.1, 1.0);
        dynamicMobCapLowFactor = builder
            .comment("Mob cap multiplier when TPS < low threshold")
            .defineInRange("dynamicMobCapLowFactor", 0.25, 0.05, 1.0);
        builder.pop();

        builder.comment("BlockTickBalancer - Limits block ticks per chunk per tick")
            .push("blockTickBalancer");
        enableBlockTickBalancer = builder
            .comment("Enable block tick balancing")
            .define("enableBlockTickBalancer", true);
        blockTickMaxPerChunk = builder
            .comment("Max block ticks processed per chunk per tick")
            .defineInRange("blockTickMaxPerChunk", 200, 50, 1000);
        builder.pop();

        builder.comment("ChunkLoadOptimizer - Limits chunk loads per tick")
            .push("chunkLoadOptimizer");
        enableChunkLoadOptimizer = builder
            .comment("Enable chunk load rate limiting")
            .define("enableChunkLoadOptimizer", true);
        chunkLoadMaxPerTick = builder
            .comment("Max chunks to load per tick")
            .defineInRange("chunkLoadMaxPerTick", 5, 1, 50);
        builder.pop();

        builder.comment("CollisionCache - AABB spatial bucketing cache for entity collision")
            .push("collisionCache");
        enableCollisionCache = builder
            .comment("Enable collision caching")
            .define("enableCollisionCache", true);
        builder.pop();

        builder.comment("HopperBalancer - Dynamic hopper processing interval adjustment")
            .push("hopperBalancer");
        enableHopperBalancer = builder
            .comment("Enable hopper rate limiting")
            .define("enableHopperBalancer", true);
        hopperBaseInterval = builder
            .comment("Base hopper cooldown in ticks")
            .defineInRange("hopperBaseInterval", 8, 1, 80);
        hopperTpsThreshold = builder
            .comment("TPS threshold to slow down hoppers")
            .defineInRange("hopperTpsThreshold", 15.0, 5.0, 20.0);
        hopperSlowFactor = builder
            .comment("Hopper interval multiplier when TPS < threshold")
            .defineInRange("hopperSlowFactor", 2.0, 1.0, 10.0);
        builder.pop();

        builder.comment("MemoryOptimizer - JVM GC tuning, heap monitoring, cache eviction")
            .push("memoryOptimizer");
        enableMemoryOptimizer = builder
            .comment("Enable memory optimization (heap monitoring, proactive GC)")
            .define("enableMemoryOptimizer", true);
        builder.pop();

        builder.comment("AsyncProcessor - Multi-core offloading for non-critical scan tasks")
            .push("asyncProcessor");
        enableAsyncProcessor = builder
            .comment("Enable async background processing for entity scanning")
            .define("enableAsyncProcessor", true);
        asyncMaxWorkerThreads = builder
            .comment("Max background worker threads (0 = auto = cores-1)")
            .defineInRange("asyncMaxWorkerThreads", 0, 0, 8);
        builder.pop();

        builder.comment("EntityActivationRange - Disable AI for distant entities to save CPU")
            .push("entityActivationRange");
        enableEntityActivationRange = builder
            .comment("Enable entity activation range limiting")
            .define("enableEntityActivationRange", true);
        activationRangeBlocks = builder
            .comment("Max distance in blocks for full entity AI ticking")
            .defineInRange("activationRangeBlocks", 32, 8, 128);
        inactiveEntityTickInterval = builder
            .comment("How many ticks between minimal ticks for inactive entities")
            .defineInRange("inactiveEntityTickInterval", 20, 5, 200);
        builder.pop();

        builder.comment("ChunkUnloadOptimizer - Force aggressive chunk unloading")
            .push("chunkUnloadOptimizer");
        enableChunkUnloadOptimizer = builder
            .comment("Enable aggressive chunk unloading")
            .define("enableChunkUnloadOptimizer", true);
        chunkUnloadDistance = builder
            .comment("Desired chunk unload distance (lower = more aggressive)")
            .defineInRange("chunkUnloadDistance", 6, 2, 15);
        builder.pop();

        builder.comment("ItemMerger - Auto-merge nearby item entities and XP orbs")
            .push("itemMerger");
        enableItemMerger = builder
            .comment("Enable item entity merging")
            .define("enableItemMerger", true);
        itemMergeRadius = builder
            .comment("Merge radius in blocks")
            .defineInRange("itemMergeRadius", 2, 1, 8);
        itemMergeMaxStack = builder
            .comment("Max stack size after merge (higher = fewer entities)")
            .defineInRange("itemMergeMaxStack", 1024, 16, 4096);
        enableXpMerge = builder
            .comment("Enable XP orb merging")
            .define("enableXpMerge", true);
        itemMergeScanInterval = builder
            .comment("Ticks between full-chunk merge scans (40 = ~2s)")
            .defineInRange("itemMergeScanInterval", 40, 10, 200);
        builder.pop();

        builder.comment("FluidTicker - Reduce fluid ticking frequency for performance")
            .push("fluidTicker");
        enableFluidTicker = builder
            .comment("Enable fluid tick throttling")
            .define("enableFluidTicker", true);
        fluidTickInterval = builder
            .comment("Tick fluid every N ticks instead of every tick (1 = vanilla)")
            .defineInRange("fluidTickInterval", 3, 1, 20);
        builder.pop();

        spec = builder.build();
    }
}
