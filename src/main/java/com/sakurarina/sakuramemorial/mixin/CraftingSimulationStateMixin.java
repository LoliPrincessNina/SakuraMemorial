package com.sakurarina.sakuramemorial.mixin;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.crafting.inv.CraftingSimulationState;
import com.sakurarina.sakuramemorial.ae2.IInfiniteSimulationState;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Treats keys backed by Creative or Infinity storage cells as truly inexhaustible inside AE2's
 * {@link CraftingSimulationState}:
 * <ul>
 *   <li>Extracting any amount (even {@link Long#MAX_VALUE} or repeated multi-step extractions)
 *       always succeeds without depleting {@code modifiableCache}.</li>
 *   <li>Merging sub-simulation diffs via {@link #applyDiff} safely accumulates {@code requiredExtract}
 *       without overflow or spurious extraction failures.</li>
 * </ul>
 */
@Mixin(value = CraftingSimulationState.class, remap = false)
public abstract class CraftingSimulationStateMixin implements IInfiniteSimulationState {

    @Shadow
    @Final
    private KeyCounter unmodifiedCache;

    @Shadow
    @Final
    private KeyCounter modifiableCache;

    @Shadow
    @Final
    private KeyCounter requiredExtract;

    @Shadow
    private void cacheFuzzy(AEKey what) {
    }

    @Override
    @Unique
    public boolean sakuramemorial$isKeyInfinite(AEKey what) {
        this.cacheFuzzy(what);
        return InfiniteSupplyHelper.isInfiniteAmount(this.unmodifiedCache.get(what));
    }

    @Override
    @Unique
    public void sakuramemorial$mergeInfiniteExtract(AEKey what, long amount) {
        this.cacheFuzzy(what);
        long merged = InfiniteSupplyHelper.satAddFinite(this.requiredExtract.get(what), amount);
        this.requiredExtract.set(what, merged);
    }

    @Inject(method = "extract", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$extractFromInfinite(
            AEKey what, long amount, Actionable mode, CallbackInfoReturnable<Long> cir
    ) {
        this.cacheFuzzy(what);
        if (InfiniteSupplyHelper.isInfiniteAmount(this.unmodifiedCache.get(what))) {
            if (mode == Actionable.MODULATE && amount > 0L) {
                long prev = this.requiredExtract.get(what);
                this.requiredExtract.set(what, InfiniteSupplyHelper.satAddFinite(prev, amount));
            }
            cir.setReturnValue(amount);
        }
    }

    @Inject(method = "applyDiff", at = @At("HEAD"))
    private void sakuramemorial$mergeInfiniteDiff(CraftingSimulationState parent, CallbackInfo ci) {
        if (parent instanceof IInfiniteSimulationState parentInf) {
            for (Object2LongMap.Entry<AEKey> entry : this.requiredExtract) {
                AEKey key = entry.getKey();
                if (InfiniteSupplyHelper.isInfiniteAmount(this.unmodifiedCache.get(key))) {
                    parentInf.sakuramemorial$mergeInfiniteExtract(key, entry.getLongValue());
                }
            }
        }
    }
}
