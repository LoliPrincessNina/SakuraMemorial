package com.sakurarina.sakuramemorial.mixin;

import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AmountFormat;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Formats {@link InfiniteSupplyHelper#INFINITE_SENTINEL} as {@code "∞"} across every AE2 terminal,
 * hover tooltip, crafting confirm screen, and addon UI calling {@code AEKey#formatAmount}.
 */
@Mixin(value = AEKeyType.class, remap = false)
public abstract class AEKeyTypeMixin {

    @Inject(method = "formatAmount", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$formatInfinite(long amount, AmountFormat format, CallbackInfoReturnable<String> cir) {
        if (InfiniteSupplyHelper.isInfiniteAmount(amount)) {
            cir.setReturnValue("∞");
        }
    }
}
