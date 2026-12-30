package com.sakurarina.sakuramemorial.mixin;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Set;

/**
 * Reports AE2's Creative Item/Fluid Cells using {@link InfiniteSupplyHelper#INFINITE_SENTINEL}
 * so terminals display {@code ∞} and crafting calculators treat their contents as truly infinite.
 */
@Mixin(targets = "appeng.me.cells.CreativeCellInventory", remap = false)
public abstract class CreativeCellInventoryMixin {

    @Shadow
    @Final
    private Set<AEKey> configured;

    @Inject(method = "getAvailableStacks", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$reportInfiniteStacks(KeyCounter out, CallbackInfo ci) {
        for (AEKey key : this.configured) {
            out.add(key, InfiniteSupplyHelper.INFINITE_SENTINEL);
        }
        ci.cancel();
    }
}
