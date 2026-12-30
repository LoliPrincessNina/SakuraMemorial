package com.sakurarina.sakuramemorial.mixin;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.crafting.inv.NetworkCraftingSimulationState;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ensures AE2's {@link NetworkCraftingSimulationState} propagates
 * {@link InfiniteSupplyHelper#INFINITE_SENTINEL} into {@code CraftingSimulationState} for any
 * key supplied by a Creative or Infinity storage cell.
 */
@Mixin(value = NetworkCraftingSimulationState.class, remap = false)
public abstract class NetworkCraftingSimulationStateMixin {

    @Shadow
    @Final
    private KeyCounter list;

    @Inject(method = "simulateExtractParent", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$infiniteParentSupply(AEKey what, long amount, CallbackInfoReturnable<Long> cir) {
        if (InfiniteSupplyHelper.isInfiniteAmount(this.list.get(what))) {
            // When cacheFuzzy probes with Long.MAX_VALUE, return INFINITE_SENTINEL so CraftingSimulationState
            // recognizes this key as an unbounded infinite supply; otherwise return full requested amount!
            cir.setReturnValue(amount == Long.MAX_VALUE ? InfiniteSupplyHelper.INFINITE_SENTINEL : amount);
        }
    }
}
