package com.sakurarina.sakuramemorial.mixin;

import appeng.api.stacks.AEKey;
import appeng.crafting.inv.ChildCraftingSimulationState;
import appeng.crafting.inv.ICraftingInventory;
import com.sakurarina.sakuramemorial.ae2.IInfiniteSimulationState;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Propagates infinite-source markers cleanly into nested {@link ChildCraftingSimulationState}
 * branches during AE2 multi-branch crafting tree evaluation.
 */
@Mixin(value = ChildCraftingSimulationState.class, remap = false)
public abstract class ChildCraftingSimulationStateMixin {

    @Shadow
    @Final
    private ICraftingInventory parent;

    @Inject(method = "simulateExtractParent", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$propagateInfiniteFromParent(
            AEKey what, long amount, CallbackInfoReturnable<Long> cir
    ) {
        if (this.parent instanceof IInfiniteSimulationState parentInf && parentInf.sakuramemorial$isKeyInfinite(what)) {
            cir.setReturnValue(amount == Long.MAX_VALUE ? InfiniteSupplyHelper.INFINITE_SENTINEL : amount);
        }
    }
}
