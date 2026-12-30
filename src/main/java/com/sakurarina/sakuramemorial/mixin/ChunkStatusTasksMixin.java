package com.sakurarina.sakuramemorial.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sakurarina.sakuramemorial.config.SakuraCommonConfig;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Allows Sakura Memorial structures to execute the {@code STRUCTURE_STARTS} phase even when
 * the world's vanilla {@code generate_features} option is disabled. Non-mod structures are
 * filtered out in {@link ChunkGeneratorMixin}.
 */
@Mixin(ChunkStatusTasks.class)
public abstract class ChunkStatusTasksMixin {

    @ModifyExpressionValue(
            method = "generateStructureStarts",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/WorldOptions;generateStructures()Z"
            )
    )
    private static boolean sakuramemorial$allowModStructureStarts(boolean vanillaGenerateStructures) {
        return vanillaGenerateStructures || SakuraCommonConfig.isModStructuresEnabled();
    }
}
