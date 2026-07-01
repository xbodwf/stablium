package com.stablium.mixin;

import com.stablium.Stablium;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelChunk.class)
public class RandomTickLevelingMixin {

    @Inject(
        method = "tick",
        at = @At("HEAD"),
        cancellable = true
    )
    private void stablium$skipFarRandomTicks(ServerLevel level, RandomSource random, CallbackInfo ci) {
        if (!Stablium.CONFIG.enableBlockTickBalancer.get()) return;

        LevelChunk chunk = (LevelChunk)(Object)this;
        int chunkX = chunk.getPos().x;
        int chunkZ = chunk.getPos().z;

        int minDist = Integer.MAX_VALUE;
        for (var player : level.players()) {
            int dx = Math.abs(player.chunkPosition().x - chunkX);
            int dz = Math.abs(player.chunkPosition().z - chunkZ);
            int dist = Math.max(dx, dz);
            if (dist < minDist) minDist = dist;
            if (dist <= 2) return;
        }

        if (minDist > 4 && random.nextInt(3) != 0) {
            ci.cancel();
        }
    }
}
