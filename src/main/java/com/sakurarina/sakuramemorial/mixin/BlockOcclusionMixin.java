package com.sakurarina.sakuramemorial.mixin;

import com.sakurarina.sakuramemorial.client.render.ClientMultiblockShellRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla face-occlusion override: never cull a neighbor block's face (e.g. grass underneath
 * a multiblock base) when the adjacent position is hidden by {@link ClientMultiblockShellRegistry}.
 */
@Mixin(Block.class)
public abstract class BlockOcclusionMixin {

    @Inject(
            method = "shouldRenderFace(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;)Z",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private static void sakuramemorial$keepFaceAgainstHiddenShell(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction side,
            BlockPos neighborPos,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (ClientMultiblockShellRegistry.isHidden(neighborPos)) {
            cir.setReturnValue(true);
        }
    }
}
