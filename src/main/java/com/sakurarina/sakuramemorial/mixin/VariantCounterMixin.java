package com.sakurarina.sakuramemorial.mixin;

import appeng.api.stacks.AEKey;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps {@link InfiniteSupplyHelper#INFINITE_SENTINEL} overflow-proof and drift-proof inside
 * AE2's {@code VariantCounter} (backing {@code KeyCounter}):
 * <ul>
 *   <li>{@code INFINITE + finite = INFINITE} and {@code INFINITE + INFINITE = INFINITE}</li>
 *   <li>{@code INFINITE - finite = INFINITE}</li>
 *   <li>{@code INFINITE - INFINITE = 0} (preserves clean delta removal when an infinite cell is unmounted)</li>
 * </ul>
 */
@Mixin(targets = "appeng.api.stacks.VariantCounter", remap = false)
public abstract class VariantCounterMixin {

    @Shadow
    public abstract long get(AEKey key);

    @Shadow
    public abstract void set(AEKey key, long amount);

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$preserveInfiniteSentinel(AEKey key, long amount, CallbackInfo ci) {
        long cur = this.get(key);
        boolean curInf = InfiniteSupplyHelper.isInfiniteAmount(cur);
        boolean amtInf = InfiniteSupplyHelper.isInfiniteAmount(amount);

        if (amtInf) {
            this.set(key, InfiniteSupplyHelper.INFINITE_SENTINEL);
            ci.cancel();
            return;
        }
        if (curInf) {
            if (amount == -InfiniteSupplyHelper.INFINITE_SENTINEL) {
                this.set(key, 0L);
            }
            // Otherwise: infinite +/- finite stays INFINITE_SENTINEL!
            ci.cancel();
            return;
        }
        // Prevent finite positive overflow from wrapping negative or colliding with INFINITE_SENTINEL
        if (cur > 0L && amount > 0L) {
            long sum = cur + amount;
            if (sum < 0L) {
                this.set(key, Long.MAX_VALUE);
                ci.cancel();
            } else if (sum == InfiniteSupplyHelper.INFINITE_SENTINEL) {
                this.set(key, sum + 1L);
                ci.cancel();
            }
        }
    }
}
