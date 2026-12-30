package com.sakurarina.sakuramemorial.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.config.SakuraCommonConfig;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Decouples Sakura Memorial structure generation and block placement from the world's vanilla
 * {@code generate_features} toggle so mod structures follow {@link SakuraCommonConfig} instead,
 * while vanilla and other-mod structures keep obeying {@code generate_features}.
 */
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {

    @Inject(method = "tryGenerateStructure", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$gateStructureByCommonConfig(
            StructureSet.StructureSelectionEntry structureSelectionEntry,
            StructureManager structureManager,
            RegistryAccess registryAccess,
            RandomState random,
            StructureTemplateManager structureTemplateManager,
            long seed,
            ChunkAccess chunk,
            ChunkPos chunkPos,
            SectionPos sectionPos,
            CallbackInfoReturnable<Boolean> cir
    ) {
        ResourceLocation structureId = structureSelectionEntry.structure()
                .unwrapKey()
                .map(ResourceKey::location)
                .orElse(null);
        if (structureId != null && SakuraMemorial.MOD_ID.equals(structureId.getNamespace())) {
            if (!SakuraCommonConfig.isStructureAllowed(structureId)) {
                cir.setReturnValue(false);
            }
        } else if (!structureManager.shouldGenerateStructures()) {
            cir.setReturnValue(false);
        }
    }

    @ModifyExpressionValue(
            method = "applyBiomeDecoration",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/StructureManager;shouldGenerateStructures()Z"
            )
    )
    private boolean sakuramemorial$allowModStructurePlacement(boolean vanillaShouldGenerate) {
        return vanillaShouldGenerate || SakuraCommonConfig.isModStructuresEnabled();
    }
}
