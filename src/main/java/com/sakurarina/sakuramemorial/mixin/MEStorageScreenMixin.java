package com.sakurarina.sakuramemorial.mixin;

import appeng.api.stacks.AmountFormat;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.core.localization.ButtonToolTips;
import appeng.core.localization.Tooltips;
import appeng.menu.me.common.GridInventoryEntry;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.sakurarina.sakuramemorial.ae2.BigAmountFormat;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.client.screen.MnemosyneLecternScreen;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.math.BigInteger;

/**
 * Exclusively for Sakura Memorial's own terminal screens ({@link MnemosyneLecternScreen} and
 * subclasses such as {@code MnemosyneWutLecternScreen}):
 * <ul>
 *   <li>Renders {@code ∞} in both slot labels and hover tooltips for infinite storage entries
 *       (including fluids such as Water/Lava in Creative ME Cells).</li>
 *   <li>Renders exact side-channel {@link BigInteger} amounts exceeding {@link Long#MAX_VALUE}
 *       ({@code > 9.22E}) in both slot labels and tooltips.</li>
 * </ul>
 * Vanilla AE2 and third-party terminal screens are left completely untouched.
 */
@Mixin(value = MEStorageScreen.class, priority = 500, remap = false)
public abstract class MEStorageScreenMixin {

    @ModifyExpressionValue(
            method = "renderSlot",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/api/stacks/AEKey;formatAmount(JLappeng/api/stacks/AmountFormat;)Ljava/lang/String;"
            ),
            require = 0
    )
    private String sakuramemorial$enforceInfiniteOrBigSlotLabel(
            String original,
            @Local GridInventoryEntry entry,
            @Local AmountFormat format
    ) {
        if (entry == null || !((Object) this instanceof MnemosyneLecternScreen lectern)) {
            return original;
        }
        if (InfiniteSupplyHelper.isInfiniteAmount(entry.getStoredAmount())) {
            return "∞";
        }
        if (entry.getWhat() != null) {
            BigInteger big = lectern.getMenu().getClientBigAmount(entry.getWhat());
            if (big != null && big.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0) {
                return BigAmountFormat.formatSlot(entry.getWhat(), big, format);
            }
        }
        return original;
    }

    @ModifyExpressionValue(
            method = "renderGridInventoryEntryTooltip",
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/core/localization/Tooltips;getAmountTooltip(Lappeng/core/localization/ButtonToolTips;Lappeng/api/stacks/AEKey;J)Lnet/minecraft/network/chat/Component;"
            ),
            require = 0
    )
    private Component sakuramemorial$enforceInfiniteOrBigTooltip(
            Component original,
            @Local(argsOnly = true) GridInventoryEntry entry
    ) {
        if (entry == null || !((Object) this instanceof MnemosyneLecternScreen lectern)) {
            return original;
        }
        if (InfiniteSupplyHelper.isInfiniteAmount(entry.getStoredAmount())) {
            return ButtonToolTips.StoredAmount.text("∞").withStyle(Tooltips.MUTED_COLOR);
        }
        if (entry.getWhat() != null) {
            BigInteger big = lectern.getMenu().getClientBigAmount(entry.getWhat());
            if (big != null && big.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0) {
                return ButtonToolTips.StoredAmount.text(BigAmountFormat.formatFull(entry.getWhat(), big))
                        .withStyle(Tooltips.MUTED_COLOR);
            }
        }
        return original;
    }
}
