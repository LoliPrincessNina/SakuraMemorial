package com.sakurarina.sakuramemorial.mixin;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.helpers.InventoryAction;
import appeng.menu.me.common.MEStorageMenu;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.sakurarina.sakuramemorial.ae2.SakuraInfinitePromotable;
import com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ensures third-party infinite cells (ExtendedAE, AE2LT, Data Energistics, AE2GVT, AE2TS,
 * Omnisequence, NeoECOAE, NeoECOPrototype) are promoted to {@code INFINITE_SENTINEL} in the
 * {@link KeyCounter} returned to {@link MEStorageMenu#broadcastChanges()}, even when NeoECOAE's
 * {@code MEStorageMenuExactAmountMixin} wraps {@code MEStorage#getAvailableStacks()} and serves
 * a {@code TerminalInventorySnapshot} bypassing {@code NetworkStorage#getAvailableStacks}.
 */
@Mixin(value = MEStorageMenu.class, priority = 500, remap = false)
public abstract class MEStorageMenuMixin {

    @Shadow
    private MEStorage storage;

    @Inject(method = "handleNetworkInteraction", at = @At("HEAD"), cancellable = true, require = 0)
    private void sakuramemorial$blockCastleMeExtraction(
            ServerPlayer player, @Nullable AEKey clickedKey, InventoryAction action, CallbackInfo ci
    ) {
        if (player == null || player.isCreative() || player.isSpectator() || clickedKey == null) {
            return;
        }
        // Only allow depositing from empty-slot serial (-1, clickedKey == null); block ALL withdrawals inside active Castle
        if (WonderlandCastleSavedData.isInActiveProhibitionCastle(player.serverLevel(), player.blockPosition())) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.castle_no_me_extract")
                            .withStyle(ChatFormatting.RED),
                    true);
            ci.cancel();
        }
    }

    @ModifyExpressionValue(
            method = "broadcastChanges",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/api/storage/MEStorage;getAvailableStacks()Lappeng/api/stacks/KeyCounter;"
            ),
            require = 0
    )
    private KeyCounter sakuramemorial$promoteTerminalInfiniteStacks(KeyCounter original) {
        if (original != null) {
            MEStorage cur = this.storage;
            for (int depth = 0; depth < 8 && cur != null; depth++) {
                if (cur instanceof SakuraInfinitePromotable promotable) {
                    promotable.sakuramemorial$promoteInfiniteStacks(original);
                    break;
                }
                if (cur instanceof SupplierStorageAccessor sup) {
                    var fn = sup.sakuramemorial$getSupplier();
                    cur = fn != null ? fn.get() : null;
                } else if (cur instanceof DelegatingMEInventoryAccessor del) {
                    cur = del.sakuramemorial$getDelegate();
                } else {
                    break;
                }
            }
        }
        return original;
    }
}
