package com.stablium;

import com.stablium.async.AsyncProcessor;
import com.stablium.block.BlockTickBalancer;
import com.stablium.collision.CollisionCache;
import com.stablium.config.StabliumConfig;
import com.stablium.block.BlockUpdateBudget;
import com.stablium.block.FluidTicker;
import com.stablium.entity.EntityPrioritizer;
import com.stablium.entity.EntityTrackingOptimizer;
import com.stablium.entity.StuckEntityDetector;
import com.stablium.memory.MemoryOptimizer;
import com.stablium.mob.DynamicMobCap;
import com.stablium.network.ChunkSendOptimizer;
import com.stablium.tick.TickBudget;
import com.stablium.tick.TickScheduler;
import com.stablium.world.ChunkLoadOptimizer;
import com.stablium.world.ChunkUnloadOptimizer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

@Mod(StabliumConstants.MODID)
public class Stablium {
    public static StabliumConfig CONFIG;

    public Stablium(net.neoforged.fml.ModContainer container) {
        CONFIG = new StabliumConfig();
        container.registerConfig(ModConfig.Type.SERVER, CONFIG.spec);

        if (!FMLEnvironment.dist.isDedicatedServer()) {
            StabliumConstants.LOGGER.info("Stablium is a server-side mod. Some features are server-only.");
        }

        var bus = NeoForge.EVENT_BUS;

        TickBudget.init(bus);
        TickScheduler.init(bus);
        // EntityPrioritizer now handled via EntityTickListSortMixin
        StuckEntityDetector.init(bus);
        DynamicMobCap.init(bus);
        BlockTickBalancer.init(bus);
        ChunkLoadOptimizer.init(bus);
        CollisionCache.init(bus);
        MemoryOptimizer.init(bus);
        AsyncProcessor.init(bus);
        ChunkSendOptimizer.init(bus);
        EntityTrackingOptimizer.init(bus);
        ChunkUnloadOptimizer.init(bus);
        // ItemMerger.init(bus); // removed - no longer needed
        FluidTicker.init(bus);
        BlockUpdateBudget.init(bus);

        StabliumConstants.LOGGER.info("Stablium initialized");
    }
}
