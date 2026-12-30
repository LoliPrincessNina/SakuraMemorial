package com.sakurarina.sakuramemorial.mixin;

import com.sakurarina.sakuramemorial.client.render.ClientMultiblockShellRegistry;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Optional Sodium 0.6/0.8 compatibility mixin: hides constituent block geometry during
 * Sodium chunk meshing when a multiblock renders its custom 3D procedural exterior.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public abstract class SodiumBlockRendererMixin {

    @Inject(
            method = "renderModel(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;)V",
            at = @At("HEAD"),
            cancellable = true,
            require = 0
    )
    private void sakuramemorial$hideFormedMultiblockShellSodium(
            BakedModel model,
            BlockState state,
            BlockPos pos,
            BlockPos origin,
            CallbackInfo ci
    ) {
        if (ClientMultiblockShellRegistry.isHidden(pos)) {
            ci.cancel();
        }
    }
}
