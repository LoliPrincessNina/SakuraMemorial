package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import net.minecraft.network.chat.Component;

import java.math.BigInteger;
import java.util.Comparator;
import java.util.List;

/**
 * Priority-sorted aggregate {@link IBigIntegerMEStorage} across all storage units installed
 * inside a formed <b>Mnemosyne Athenaeum</b>.
 */
public final class MnemosyneAggregateStorage implements IBigIntegerMEStorage {

    private List<MnemosyneUnitStorage> storages = List.of();

    public void updateStorages(List<MnemosyneUnitStorage> list) {
        this.storages = list.stream()
                .sorted(Comparator.comparingInt(MnemosyneUnitStorage::getPriority).reversed())
                .toList();
    }

    public List<MnemosyneUnitStorage> getStorages() {
        return storages;
    }

    @Override
    public BigInteger insertBig(AEKey what, BigInteger amount, Actionable mode, IActionSource source) {
        if (what == null || amount == null || amount.signum() <= 0) {
            return BigInteger.ZERO;
        }
        BigInteger remaining = amount;
        BigInteger totalAccepted = BigInteger.ZERO;
        // Pass 1: BigInteger-capable units first when inserting > Long.MAX_VALUE
        boolean preferBig = amount.compareTo(GenesisTierHelper.LONG_MAX_BIG) > 0;
        if (preferBig) {
            for (MnemosyneUnitStorage s : storages) {
                if (remaining.signum() <= 0) break;
                if (!s.getKind().supportsBigInteger()) continue;
                BigInteger acc = s.insertBig(what, remaining, mode, source);
                if (acc.signum() > 0) {
                    totalAccepted = totalAccepted.add(acc);
                    remaining = remaining.subtract(acc);
                }
            }
        }
        // Pass 2: Standard priority order
        for (MnemosyneUnitStorage s : storages) {
            if (remaining.signum() <= 0) break;
            if (preferBig && s.getKind().supportsBigInteger()) continue;
            BigInteger acc = s.insertBig(what, remaining, mode, source);
            if (acc.signum() > 0) {
                totalAccepted = totalAccepted.add(acc);
                remaining = remaining.subtract(acc);
            }
        }
        return totalAccepted;
    }

    @Override
    public BigInteger extractBig(AEKey what, BigInteger amount, Actionable mode, IActionSource source) {
        if (what == null || amount == null || amount.signum() <= 0) {
            return BigInteger.ZERO;
        }
        BigInteger remaining = amount;
        BigInteger totalTaken = BigInteger.ZERO;
        for (MnemosyneUnitStorage s : storages) {
            if (remaining.signum() <= 0) break;
            BigInteger taken = s.extractBig(what, remaining, mode, source);
            if (taken.signum() > 0) {
                totalTaken = totalTaken.add(taken);
                remaining = remaining.subtract(taken);
            }
        }
        return totalTaken;
    }

    @Override
    public BigInteger getBigAmount(AEKey what) {
        if (what == null) {
            return BigInteger.ZERO;
        }
        BigInteger sum = BigInteger.ZERO;
        for (MnemosyneUnitStorage s : storages) {
            if (s.getKind() == MnemosyneUnitKind.STORAGE_EVERYTHING
                    || (s.getKind().isInfiniteUnit() && s.acceptsKey(what))) {
                return GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED;
            }
            sum = sum.add(s.getBigAmount(what));
        }
        return sum;
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount <= 0L) return 0L;
        return GenesisTierHelper.clampToPositiveLong(insertBig(what, BigInteger.valueOf(amount), mode, source));
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount <= 0L) return 0L;
        return GenesisTierHelper.clampToPositiveLong(extractBig(what, BigInteger.valueOf(amount), mode, source));
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        boolean emittedEverything = false;
        for (MnemosyneUnitStorage s : storages) {
            if (s.getKind() == MnemosyneUnitKind.STORAGE_EVERYTHING) {
                if (emittedEverything) {
                    continue;
                }
                emittedEverything = true;
            }
            s.getAvailableStacks(out);
        }
    }

    @Override
    public Component getDescription() {
        return Component.translatable("block.sakuramemorial.mnemosyne_athenaeum_core");
    }
}
