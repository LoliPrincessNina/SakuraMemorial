package com.sakurarina.sakuramemorial.mixin;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.config.SakuraCommonConfig;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Optional Explorer's Compass compatibility mixin: lets the compass locate Sakura Memorial
 * structures even when the world's vanilla {@code generate_features} option is disabled,
 * and stops searches immediately when all targeted mod structures are disabled in
 * {@link SakuraCommonConfig}.
 */
@Pseudo
@Mixin(targets = "com.chaosthedude.explorerscompass.worker.StructureSearchWorker", remap = false)
public abstract class ExplorersCompassWorkerMixin {

    @Shadow(remap = false)
    protected ServerLevel level;

    @Shadow(remap = false)
    protected List<Structure> structureSet;

    @Shadow(remap = false)
    protected boolean finished;

    @Shadow(remap = false)
    protected abstract void fail();

    @Inject(method = "start()V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void sakuramemorial$applyCommonConfigToCompassSearch(CallbackInfo ci) {
        if (this.level == null || this.structureSet == null || this.structureSet.isEmpty()) {
            return;
        }
        Registry<Structure> registry = this.level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        boolean anySakura = false;
        boolean allSakura = true;
        boolean anyAllowedSakura = false;
        for (Structure structure : this.structureSet) {
            ResourceLocation id = registry.getKey(structure);
            if (id != null && SakuraMemorial.MOD_ID.equals(id.getNamespace())) {
                anySakura = true;
                if (SakuraCommonConfig.isStructureAllowed(id)) {
                    anyAllowedSakura = true;
                }
            } else {
                allSakura = false;
            }
        }
        if (anyAllowedSakura && !"ConcentricRingsSearchWorker".equals(this.getClass().getSimpleName())) {
            this.finished = false;
        } else if (anySakura && allSakura && !anyAllowedSakura) {
            this.finished = true;
            this.fail();
            ci.cancel();
        }
    }
}
