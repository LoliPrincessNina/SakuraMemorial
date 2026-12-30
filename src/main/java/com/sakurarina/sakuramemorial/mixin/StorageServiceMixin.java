package com.sakurarina.sakuramemorial.mixin;

import appeng.api.stacks.KeyCounter;
import appeng.me.service.StorageService;
import appeng.me.storage.NetworkStorage;
import com.sakurarina.sakuramemorial.ae2.SakuraInfinitePromotable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ensures {@link SakuraInfinitePromotable#sakuramemorial$promoteInfiniteStacks(KeyCounter)} runs
 * immediately after {@code StorageService#updateCachedStacks()} completes — even when third-party
 * performance caches (such as NeoECOAE's {@code NetworkInventoryCache}) cancel
 * {@code updateCachedStacks()} and populate {@code cachedAvailableStacks} without calling
 * {@code NetworkStorage#getAvailableStacks(KeyCounter)}.
 */
@Mixin(value = StorageService.class, priority = 2000, remap = false)
public abstract class StorageServiceMixin {

    @Shadow
    @Final
    private NetworkStorage storage;

    @Shadow
    @Final
    private KeyCounter cachedAvailableStacks;

    @Inject(
            method = "getCachedInventory",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/me/service/StorageService;updateCachedStacks()V",
                    shift = At.Shift.AFTER
            ),
            require = 0
    )
    private void sakuramemorial$promoteAfterCachedInventoryRefresh(CallbackInfoReturnable<KeyCounter> cir) {
        if (this.storage instanceof SakuraInfinitePromotable promotable) {
            promotable.sakuramemorial$promoteInfiniteStacks(this.cachedAvailableStacks);
        }
    }

    @Inject(
            method = "onServerEndTick",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/me/service/StorageService;updateCachedStacks()V",
                    shift = At.Shift.AFTER
            ),
            require = 0
    )
    private void sakuramemorial$promoteAfterEndTickRefresh(CallbackInfo ci) {
        if (this.storage instanceof SakuraInfinitePromotable promotable) {
            promotable.sakuramemorial$promoteInfiniteStacks(this.cachedAvailableStacks);
        }
    }
}
