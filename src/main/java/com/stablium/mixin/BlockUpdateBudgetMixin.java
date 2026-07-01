package com.stablium.mixin;

import com.stablium.block.BlockUpdateBudget;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Level.class)
public class BlockUpdateBudgetMixin {

    @Inject(
        method = "updateNeighborsAt",
        at = @At("HEAD")
    )
    private void stablium$trackNeighborUpdate(BlockPos pos, Block block, CallbackInfo ci) {
        BlockUpdateBudget.recordUpdate();
    }

    @Inject(
        method = "updateNeighborsAtExceptFromFacing",
        at = @At("HEAD")
    )
    private void stablium$trackNeighborUpdateExcept(BlockPos pos, Block block, net.minecraft.core.Direction direction, CallbackInfo ci) {
        BlockUpdateBudget.recordUpdate();
    }
}
