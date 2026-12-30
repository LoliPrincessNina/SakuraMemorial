package com.sakurarina.sakuramemorial.mixin;

import com.sakurarina.sakuramemorial.client.render.ClientMultiblockShellRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Optional Sodium 0.6/0.8 face-occlusion override: prevents Sodium from culling terrain/neighbor
 * block faces adjacent to hidden multiblock shell positions, eliminating X-ray void gaps.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockOcclusionCache", remap = false)
public abstract class SodiumBlockOcclusionCacheMixin {

    @Inject(
            method = "shouldDrawSide(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private void sakuramemorial$keepSideAgainstHiddenShellSodium(
            BlockState selfState,
            BlockGetter view,
            BlockPos pos,
            Direction facing,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (ClientMultiblockShellRegistry.isHidden(
                pos.getX() + facing.getStepX(),
                pos.getY() + facing.getStepY(),
                pos.getZ() + facing.getStepZ())) {
            cir.setReturnValue(true);
        }
    }
}
