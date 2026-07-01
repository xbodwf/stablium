package com.stablium.tick;

import com.stablium.Stablium;

public enum TickPhase {
    ENTITIES,
    BLOCK_TICK,
    SPAWNING,
    CHUNK_LOAD;

    public int getBudgetMs() {
        return switch (this) {
            case ENTITIES -> Stablium.CONFIG.tickBudgetEntityMs.get();
            case BLOCK_TICK -> Stablium.CONFIG.tickBudgetBlockTickMs.get();
            case SPAWNING -> Stablium.CONFIG.tickBudgetSpawningMs.get();
            case CHUNK_LOAD -> Stablium.CONFIG.tickBudgetChunkLoadMs.get();
        };
    }
}
