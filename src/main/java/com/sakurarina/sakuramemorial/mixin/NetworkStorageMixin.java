package com.sakurarina.sakuramemorial.mixin;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.me.storage.NetworkStorage;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.ae2.SakuraInfinitePromotable;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;

/**
 * Automatically detects third-party Infinity/Creative storage cells (e.g. ExtendedAE, AE2LT,
 * Data Energistics, AE2GVT, AE2TS, Omnisequence, NeoECOAE, NeoECOPrototype) mounted into AE2's
 * {@link NetworkStorage} and promotes their stock to {@link InfiniteSupplyHelper#INFINITE_SENTINEL}
 * so terminals display {@code ∞} and crafting calculations treat them as unbounded sources.
 */
@Mixin(value = NetworkStorage.class, remap = false)
public abstract class NetworkStorageMixin implements MEStorage, SakuraInfinitePromotable {

    @Shadow
    @Final
    private NavigableMap<Integer, List<MEStorage>> priorityInventory;

    @Shadow
    private boolean mountsInUse;

    @Unique
    private boolean sakuramemorial$probingInfinite = false;

    @Inject(method = "getAvailableStacks", at = @At("RETURN"))
    private void sakuramemorial$promoteThirdPartyInfiniteCells(KeyCounter out, CallbackInfo ci) {
        sakuramemorial$promoteInfiniteStacks(out);
    }

    @Override
    public void sakuramemorial$promoteInfiniteStacks(KeyCounter out) {
        if (out == null || this.mountsInUse || this.sakuramemorial$probingInfinite) {
            return;
        }
        List<AEKey> candidates = null;
        for (Object2LongMap.Entry<AEKey> entry : out) {
            long val = entry.getLongValue();
            if (val >= Integer.MAX_VALUE && !InfiniteSupplyHelper.isInfiniteAmount(val)) {
                if (candidates == null) {
                    candidates = new ArrayList<>();
                }
                candidates.add(entry.getKey());
            }
        }
        if (candidates == null) {
            return;
        }

        this.sakuramemorial$probingInfinite = true;
        try {
            // Check mounted infinite-class storages first (recursively unwrapping DriveWatcher / CompositeStorage)
            KeyCounter infiniteClassKeys = new KeyCounter();
            boolean hasInfiniteClassMount = false;
            for (List<MEStorage> bucket : this.priorityInventory.values()) {
                for (MEStorage inv : bucket) {
                    if (InfiniteSupplyHelper.collectInfiniteClassKeys(inv, infiniteClassKeys)) {
                        hasInfiniteClassMount = true;
                    }
                }
            }

            if (!hasInfiniteClassMount) {
                return;
            }

            for (AEKey key : candidates) {
                // Strictly promote ONLY keys supplied by an allowlisted Creative / Infinity resource cell
                // reporting >= Integer.MAX_VALUE (excludes finite 1-use cells such as AE2LT's finiteOuter
                // FixedInfiniteCellInventory, and NEVER heuristically probes finite BigInt/Bulk cells).
                if (infiniteClassKeys.get(key) >= Integer.MAX_VALUE) {
                    out.set(key, InfiniteSupplyHelper.INFINITE_SENTINEL);
                }
            }
        } finally {
            this.sakuramemorial$probingInfinite = false;
        }
    }
}
