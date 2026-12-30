package com.sakurarina.sakuramemorial.mixin;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.config.SakuraCommonConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

/**
 * Ensures Superflat presets with explicit {@code structure_overrides} still include
 * Sakura Memorial structure sets when allowed by {@link SakuraCommonConfig}.
 * Biome filtering inside {@link ChunkGeneratorStructureState#createForFlat} still applies,
 * so unmatched flat biomes (such as Classic Flat plains) remain clear.
 */
@Mixin(FlatLevelSource.class)
public abstract class FlatLevelSourceMixin {

    @Shadow
    @Final
    private FlatLevelGeneratorSettings settings;

    @Inject(method = "createState", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$includeModStructuresInSuperflat(
            HolderLookup<StructureSet> structureSetLookup,
            RandomState randomState,
            long seed,
            CallbackInfoReturnable<ChunkGeneratorStructureState> cir
    ) {
        if (this.settings.structureOverrides().isPresent()
                && SakuraCommonConfig.isModStructuresEnabled()
                && SakuraCommonConfig.isAllowModStructuresInSuperflat()) {
            Stream<Holder<StructureSet>> modSets = structureSetLookup.listElements()
                    .filter(ref -> SakuraMemorial.MOD_ID.equals(ref.key().location().getNamespace()))
                    .map(ref -> (Holder<StructureSet>) ref);
            Stream<Holder<StructureSet>> combined = Stream.concat(
                    this.settings.structureOverrides().get().stream(),
                    modSets
            ).distinct();
            cir.setReturnValue(ChunkGeneratorStructureState.createForFlat(
                    randomState,
                    seed,
                    ((ChunkGenerator) (Object) this).getBiomeSource(),
                    combined
            ));
        }
    }
}
