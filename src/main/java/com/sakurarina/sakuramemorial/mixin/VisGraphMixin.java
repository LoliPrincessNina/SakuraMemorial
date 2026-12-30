package com.sakurarina.sakuramemorial.mixin;

import com.sakurarina.sakuramemorial.client.render.ClientMultiblockShellRegistry;
import net.minecraft.client.renderer.chunk.VisGraph;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents hidden multiblock shell blocks from being marked opaque in {@link VisGraph}
 * (used by both Vanilla and Sodium chunk meshing), preventing entire adjacent terrain
 * chunk sections beneath or behind a custom 3D multiblock exterior from being culled to void.
 */
@Mixin(VisGraph.class)
public abstract class VisGraphMixin {

    @Inject(method = "setOpaque(Lnet/minecraft/core/BlockPos;)V", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$skipHiddenMultiblockOpaque(BlockPos pos, CallbackInfo ci) {
        if (ClientMultiblockShellRegistry.isHidden(pos)) {
            ci.cancel();
        }
    }
}
