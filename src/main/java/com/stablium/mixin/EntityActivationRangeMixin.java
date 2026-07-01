package com.stablium.mixin;

import com.stablium.Stablium;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mob.class)
public class EntityActivationRangeMixin {
    @Inject(method = "serverAiStep", at = @At("HEAD"), cancellable = true)
    private void stablium$skipAiIfFar(CallbackInfo ci) {
        if (!Stablium.CONFIG.enableEntityActivationRange.get()) return;

        Mob mob = (Mob)(Object)this;
        if (mob.level().isClientSide) return;

        int range = Stablium.CONFIG.activationRangeBlocks.get();
        int inactiveInterval = Stablium.CONFIG.inactiveEntityTickInterval.get();

        Player nearest = mob.level().getNearestPlayer(mob, range * 2);
        if (nearest == null) {
            ci.cancel();
            return;
        }

        double distSq = mob.distanceToSqr(nearest);
        long gameTime = mob.level().getGameTime();

        if (distSq > range * range) {
            ci.cancel();
            return;
        }

        if (distSq > (range / 2) * (range / 2) && gameTime % inactiveInterval != 0) {
            ci.cancel();
        }
    }
}
