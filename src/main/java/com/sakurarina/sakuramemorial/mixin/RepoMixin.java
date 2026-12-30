package com.sakurarina.sakuramemorial.mixin;

import appeng.api.config.SortDir;
import appeng.api.config.SortOrder;
import appeng.api.stacks.AEKey;
import appeng.client.gui.me.common.Repo;
import appeng.menu.me.common.GridInventoryEntry;
import com.sakurarina.sakuramemorial.ae2.BigAmountRepoBridge;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.function.Function;

/**
 * Enables exact {@link BigInteger}-aware {@link SortOrder#AMOUNT} sorting ONLY on {@link Repo}
 * instances explicitly bound by Sakura Memorial's own terminal screens via {@link BigAmountRepoBridge}.
 * Vanilla AE2 and third-party terminal {@code Repo} instances keep a {@code null} lookup and are
 * completely untouched.
 */
@Mixin(value = Repo.class, remap = false)
public abstract class RepoMixin implements BigAmountRepoBridge {

    @Unique
    @Nullable
    private Function<AEKey, BigInteger> sakuramemorial$bigAmountLookup;

    @Override
    public void sakuramemorial$setBigAmountLookup(@Nullable Function<AEKey, BigInteger> lookup) {
        this.sakuramemorial$bigAmountLookup = lookup;
    }

    @Inject(method = "getComparator", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$useBigAmountComparator(
            SortOrder sortBy,
            SortDir sortDir,
            CallbackInfoReturnable<Comparator<? super GridInventoryEntry>> cir
    ) {
        if (sortBy != SortOrder.AMOUNT || this.sakuramemorial$bigAmountLookup == null) {
            return;
        }
        Function<AEKey, BigInteger> lookup = this.sakuramemorial$bigAmountLookup;
        Comparator<GridInventoryEntry> asc = (a, b) -> sakuramemorial$compareNormalizedAmount(a, b, lookup);
        cir.setReturnValue(sortDir == SortDir.ASCENDING ? asc : asc.reversed());
    }

    @Unique
    private static int sakuramemorial$compareNormalizedAmount(
            GridInventoryEntry a,
            GridInventoryEntry b,
            Function<AEKey, BigInteger> lookup
    ) {
        boolean aInf = InfiniteSupplyHelper.isInfiniteAmount(a.getStoredAmount());
        boolean bInf = InfiniteSupplyHelper.isInfiniteAmount(b.getStoredAmount());
        if (aInf != bInf) {
            return aInf ? 1 : -1;
        }
        if (aInf) {
            return 0;
        }

        AEKey keyA = a.getWhat();
        AEKey keyB = b.getWhat();
        BigInteger bigA = keyA != null ? lookup.apply(keyA) : null;
        BigInteger bigB = keyB != null ? lookup.apply(keyB) : null;

        boolean hasBigA = bigA != null && bigA.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0;
        boolean hasBigB = bigB != null && bigB.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0;

        if (!hasBigA && !hasBigB) {
            double normA = (double) a.getStoredAmount() / (keyA != null ? Math.max(1, keyA.getAmountPerUnit()) : 1);
            double normB = (double) b.getStoredAmount() / (keyB != null ? Math.max(1, keyB.getAmountPerUnit()) : 1);
            return Double.compare(normA, normB);
        }

        BigDecimal valA = sakuramemorial$normalizedDecimal(
                hasBigA ? bigA : BigInteger.valueOf(a.getStoredAmount()),
                keyA != null ? Math.max(1, keyA.getAmountPerUnit()) : 1
        );
        BigDecimal valB = sakuramemorial$normalizedDecimal(
                hasBigB ? bigB : BigInteger.valueOf(b.getStoredAmount()),
                keyB != null ? Math.max(1, keyB.getAmountPerUnit()) : 1
        );
        return valA.compareTo(valB);
    }

    @Unique
    private static BigDecimal sakuramemorial$normalizedDecimal(BigInteger raw, int amountPerUnit) {
        BigDecimal dec = new BigDecimal(raw);
        if (amountPerUnit <= 1) {
            return dec;
        }
        return dec.divide(BigDecimal.valueOf(amountPerUnit), 6, RoundingMode.DOWN);
    }
}
