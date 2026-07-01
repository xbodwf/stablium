package com.stablium.mixin;

import com.stablium.block.HopperBalancer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HopperBlockEntity.class)
public class HopperIdleMixin {

    @Inject(
        method = "pushItemsTick",
        at = @At("HEAD"),
        cancellable = true
    )
    private static void stablium$skipIdleHopper(Level level, BlockPos pos, BlockState state, HopperBlockEntity hopper, CallbackInfo ci) {
        if (HopperBalancer.shouldSkipPush(hopper)) {
            ci.cancel();
        }
    }
}
