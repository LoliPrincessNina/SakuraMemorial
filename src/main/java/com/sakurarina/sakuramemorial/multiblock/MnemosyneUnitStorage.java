package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.item.cell.CustomInfiniteSpec;
import com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType;
import com.sakurarina.sakuramemorial.worlddata.MnemosyneStorageSavedData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Storage logic facade backed by {@link MnemosyneStorageSavedData} for every individual
 * <b>Mnemosyne Athenaeum</b> storage unit:
 * <ul>
 *   <li>4×7 Tiered units (zero bytes-per-type tax; T7 Genesis uses exact {@link BigInteger})</li>
 *   <li>Unstackable unit ({@code maxStackSize == 1}, max 65,536 items)</li>
 *   <li>Bulk unit (dormant until 1 key locked; {@code Long.MAX_VALUE} capacity; real reversible
 *       nugget↔ingot↔block compression view when {@code bulkCompressedView} is enabled)</li>
 *   <li>Overflow unit (54 filter slots, per-slot stock threshold, voids excess &amp; emits N:1
 *       converted output with re-entrancy guard)</li>
 *   <li>Omniverse unit (all media, T7 {@link BigInteger} unlimited)</li>
 *   <li>Everything unit (Creative-only: infinite supply of all registered keys including
 *       Items, Fluids, SakuraMemorial, Mekanism Chemicals &amp; AppliedFlux FE + infinite void sink)</li>
 * </ul>
 */
public final class MnemosyneUnitStorage
        implements IBigIntegerMEStorage, com.sakurarina.sakuramemorial.ae2.SakuraInfiniteResourceStorage {

    @Override
    public boolean isInfiniteSupply() {
        return kind == MnemosyneUnitKind.STORAGE_EVERYTHING || kind.isInfiniteUnit();
    }

    public static final long UNSTACKABLE_MAX_COUNT = 65_536L;
    public static final int OVERFLOW_FILTER_SLOTS = 54;

    private static final ThreadLocal<Boolean> EMITTING_OVERFLOW = ThreadLocal.withInitial(() -> Boolean.FALSE);
    private static volatile List<AEKey> cachedEverythingKeys;

    private final MnemosyneUnitKind kind;
    private final MnemosyneStorageSavedData savedData;
    private final MnemosyneStorageSavedData.UnitRecord record;
    @Nullable
    private final Level level;
    @Nullable
    private final OverflowOutputSink overflowSink;
    private final Runnable onChange;
    private final List<AEKey> infiniteKeys;
    private final Set<AEKey> infiniteKeySet;

    @FunctionalInterface
    public interface OverflowOutputSink {
        void emit(AEKey output, long amount, Actionable mode, IActionSource source);
    }

    public MnemosyneUnitStorage(
            MnemosyneUnitKind kind,
            UUID unitId,
            MnemosyneStorageSavedData savedData,
            @Nullable OverflowOutputSink overflowSink,
            Runnable onChange
    ) {
        this(kind, unitId, savedData, null, overflowSink, onChange, null);
    }

    public MnemosyneUnitStorage(
            MnemosyneUnitKind kind,
            UUID unitId,
            MnemosyneStorageSavedData savedData,
            @Nullable Level level,
            @Nullable OverflowOutputSink overflowSink,
            Runnable onChange
    ) {
        this(kind, unitId, savedData, level, overflowSink, onChange, null);
    }

    public MnemosyneUnitStorage(
            MnemosyneUnitKind kind,
            UUID unitId,
            MnemosyneStorageSavedData savedData,
            @Nullable Level level,
            @Nullable OverflowOutputSink overflowSink,
            Runnable onChange,
            @Nullable CustomInfiniteSpec customInfiniteSpec
    ) {
        this.kind = kind;
        this.savedData = savedData;
        this.record = savedData.getOrCreate(unitId);
        this.level = level;
        this.overflowSink = overflowSink;
        this.onChange = onChange;
        if (kind.isInfiniteUnit()) {
            List<AEKey> resolved = (kind == MnemosyneUnitKind.INFINITE_CUSTOM)
                    ? (customInfiniteSpec != null ? customInfiniteSpec.resolveKeys() : List.of())
                    : SakuraInfiniteCellType.resolveGroupKeys(kind.getInfiniteThemeGroup());
            this.infiniteKeys = resolved;
            this.infiniteKeySet = resolved.isEmpty() ? Collections.emptySet() : new LinkedHashSet<>(resolved);
        } else {
            this.infiniteKeys = List.of();
            this.infiniteKeySet = Collections.emptySet();
        }
    }

    public MnemosyneUnitKind getKind() {
        return kind;
    }

    public MnemosyneStorageSavedData.UnitRecord getRecord() {
        return record;
    }

    public int getPriority() {
        return record.priority;
    }

    @Nullable
    private BulkCompressionChain resolveBulkChain() {
        if (kind != MnemosyneUnitKind.STORAGE_BULK || !record.bulkCompressedView) {
            return null;
        }
        if (!(record.bulkLockedKey instanceof AEItemKey ik)) {
            return null;
        }
        BulkCompressionChain chain = BulkCompressionChain.resolve(level, ik);
        return chain.isMultiTier() ? chain : null;
    }

    /**
     * Computes the total base-unit count stored in a Bulk unit across all tiers of a compression chain
     * (normalized to the smallest variant in {@code chain} where factor = 1).
     */
    private BigInteger getBulkTotalBaseUnits(BulkCompressionChain chain) {
        BigInteger total = BigInteger.ZERO;
        for (BulkCompressionChain.Variant v : chain.getVariants()) {
            BigInteger stored = record.stacks.get(v.key());
            if (stored != null && stored.signum() > 0) {
                total = total.add(stored.multiply(v.factor()));
            }
        }
        return total;
    }

    /**
     * Writes the exact normalized base-unit count back into {@code record.stacks} under the smallest
     * variant of the chain so all tiers stay 100% consistent without rounding loss.
     */
    private void setBulkTotalBaseUnits(BulkCompressionChain chain, BigInteger newBaseTotal) {
        for (BulkCompressionChain.Variant v : chain.getVariants()) {
            record.stacks.remove(v.key());
        }
        if (newBaseTotal.signum() > 0) {
            AEItemKey smallest = chain.getVariants().getFirst().key();
            record.stacks.put(smallest, newBaseTotal);
        }
        record.recomputeTotalBytes();
    }

    public boolean acceptsKey(AEKey what) {
        if (what == null) {
            return false;
        }
        return switch (kind.getCategory()) {
            case STORAGE_EVERYTHING, STORAGE_OMNIVERSE -> true;
            case STORAGE_INFINITE -> infiniteKeySet.contains(what);
            case STORAGE_TIERED -> kind.getMedia() != null
                    && kind.getMedia().accepts(what)
                    && record.matchesFilter(what);
            case STORAGE_UNSTACKABLE -> (what instanceof AEItemKey ik)
                    && ik.getItem().getDefaultMaxStackSize() == 1
                    && record.matchesFilter(what);
            case STORAGE_BULK -> {
                if (record.bulkLockedKey == null) {
                    yield false;
                }
                if (record.bulkLockedKey.equals(what)) {
                    yield true;
                }
                BulkCompressionChain chain = resolveBulkChain();
                yield chain != null && chain.contains(what);
            }
            case STORAGE_OVERFLOW -> record.filters.contains(what);
            default -> false;
        };
    }

    @Override
    public BigInteger insertBig(AEKey what, BigInteger amount, Actionable mode, IActionSource source) {
        if (what == null || amount == null || amount.signum() <= 0 || !acceptsKey(what)) {
            return BigInteger.ZERO;
        }

        // Creative Everything & Themed Infinite units: infinite void sink for their supported keys
        if (kind == MnemosyneUnitKind.STORAGE_EVERYTHING || kind.isInfiniteUnit()) {
            return amount;
        }

        // Overflow unit: store up to per-item threshold, void + convert anything above (recursion guarded)
        if (kind == MnemosyneUnitKind.STORAGE_OVERFLOW) {
            if (Boolean.TRUE.equals(EMITTING_OVERFLOW.get())) {
                return BigInteger.ZERO;
            }
            long threshold = Math.max(0L, record.overflowThresholds.getOrDefault(what, 0L));
            BigInteger current = record.stacks.getOrDefault(what, BigInteger.ZERO);
            BigInteger room = BigInteger.valueOf(threshold).subtract(current).max(BigInteger.ZERO);
            BigInteger toStore = amount.min(room);
            BigInteger excess = amount.subtract(toStore);

            if (mode == Actionable.MODULATE) {
                if (toStore.signum() > 0) {
                    record.stacks.put(what, current.add(toStore));
                    record.cachedTotalBytes = record.cachedTotalBytes.add(toStore);
                }
                if (excess.signum() > 0 && record.overflowConvertOutput != null && overflowSink != null
                        && !record.overflowConvertOutput.equals(what)) {
                    long ratio = Math.max(1L, record.overflowConvertRatio);
                    BigInteger bufTotal = BigInteger.valueOf(record.overflowBuffer).add(excess);
                    BigInteger[] divRem = bufTotal.divideAndRemainder(BigInteger.valueOf(ratio));
                    long produced = GenesisTierHelper.clampToPositiveLong(divRem[0]);
                    record.overflowBuffer = divRem[1].longValue();
                    if (produced > 0L) {
                        EMITTING_OVERFLOW.set(Boolean.TRUE);
                        try {
                            overflowSink.emit(record.overflowConvertOutput, produced, Actionable.MODULATE, source);
                        } finally {
                            EMITTING_OVERFLOW.set(Boolean.FALSE);
                        }
                    }
                }
                savedData.markDirty();
                onChange.run();
            }
            return amount;
        }

        // Check max types for tiered storage (ZERO bytes-per-type tax!)
        if (kind.getCategory() == MnemosyneUnitKind.Category.STORAGE_TIERED) {
            MnemosyneStorageTier tier = kind.getTier();
            if (tier == null) {
                return BigInteger.ZERO;
            }
            boolean alreadyStored = record.stacks.containsKey(what);
            if (!alreadyStored && !tier.isUnlimitedTypes() && record.stacks.size() >= tier.getMaxTypes()) {
                return BigInteger.ZERO;
            }
            BigInteger accepted;
            if (tier.isBigIntegerInfinite()) {
                accepted = amount;
            } else {
                BigInteger remaining = tier.getByteCapacityBig().subtract(record.cachedTotalBytes).max(BigInteger.ZERO);
                accepted = amount.min(remaining);
            }
            if (accepted.signum() > 0 && mode == Actionable.MODULATE) {
                record.stacks.merge(what, accepted, BigInteger::add);
                record.cachedTotalBytes = record.cachedTotalBytes.add(accepted);
                savedData.markDirty();
                onChange.run();
            }
            return accepted;
        }

        // Omniverse: T7 BigInteger infinite, all media
        if (kind == MnemosyneUnitKind.STORAGE_OMNIVERSE) {
            if (mode == Actionable.MODULATE) {
                record.stacks.merge(what, amount, BigInteger::add);
                record.cachedTotalBytes = record.cachedTotalBytes.add(amount);
                savedData.markDirty();
                onChange.run();
            }
            return amount;
        }

        // Unstackable: max 65,536 total items
        if (kind == MnemosyneUnitKind.STORAGE_UNSTACKABLE) {
            BigInteger remaining = BigInteger.valueOf(UNSTACKABLE_MAX_COUNT)
                    .subtract(record.cachedTotalBytes).max(BigInteger.ZERO);
            BigInteger accepted = amount.min(remaining);
            if (accepted.signum() > 0 && mode == Actionable.MODULATE) {
                record.stacks.merge(what, accepted, BigInteger::add);
                record.cachedTotalBytes = record.cachedTotalBytes.add(accepted);
                savedData.markDirty();
                onChange.run();
            }
            return accepted;
        }

        // Bulk: locked 1 key (or reversible compression chain when bulkCompressedView is enabled)
        if (kind == MnemosyneUnitKind.STORAGE_BULK) {
            BulkCompressionChain chain = resolveBulkChain();
            if (chain != null) {
                BigInteger factor = chain.getFactor(what);
                if (factor == null || factor.signum() <= 0) {
                    return BigInteger.ZERO;
                }
                BigInteger totalBase = getBulkTotalBaseUnits(chain);
                // Cap in base units scaled by highest tier factor so Long.MAX_VALUE of locked item fits
                BigInteger maxBase = GenesisTierHelper.LONG_MAX_BIG.multiply(chain.getBaseUnitFactor(record.bulkLockedKey));
                BigInteger roomBase = maxBase.subtract(totalBase).max(BigInteger.ZERO);
                BigInteger maxItems = roomBase.divide(factor);
                BigInteger accepted = amount.min(maxItems);
                if (accepted.signum() > 0 && mode == Actionable.MODULATE) {
                    setBulkTotalBaseUnits(chain, totalBase.add(accepted.multiply(factor)));
                    savedData.markDirty();
                    onChange.run();
                }
                return accepted;
            }
            BigInteger current = record.stacks.getOrDefault(what, BigInteger.ZERO);
            BigInteger remaining = GenesisTierHelper.LONG_MAX_BIG.subtract(current).max(BigInteger.ZERO);
            BigInteger accepted = amount.min(remaining);
            if (accepted.signum() > 0 && mode == Actionable.MODULATE) {
                record.stacks.put(what, current.add(accepted));
                record.cachedTotalBytes = record.cachedTotalBytes.add(accepted);
                savedData.markDirty();
                onChange.run();
            }
            return accepted;
        }

        return BigInteger.ZERO;
    }

    @Override
    public BigInteger extractBig(AEKey what, BigInteger amount, Actionable mode, IActionSource source) {
        if (what == null || amount == null || amount.signum() <= 0) {
            return BigInteger.ZERO;
        }
        if (kind == MnemosyneUnitKind.STORAGE_EVERYTHING) {
            return amount;
        }
        if (kind.isInfiniteUnit()) {
            return infiniteKeySet.contains(what) ? amount : BigInteger.ZERO;
        }
        if (kind == MnemosyneUnitKind.STORAGE_BULK) {
            BulkCompressionChain chain = resolveBulkChain();
            if (chain != null && chain.contains(what)) {
                BigInteger factor = chain.getFactor(what);
                if (factor == null || factor.signum() <= 0) {
                    return BigInteger.ZERO;
                }
                BigInteger totalBase = getBulkTotalBaseUnits(chain);
                BigInteger available = totalBase.divide(factor);
                BigInteger taken = amount.min(available);
                if (taken.signum() > 0 && mode == Actionable.MODULATE) {
                    setBulkTotalBaseUnits(chain, totalBase.subtract(taken.multiply(factor)).max(BigInteger.ZERO));
                    savedData.markDirty();
                    onChange.run();
                }
                return taken;
            }
        }
        BigInteger existing = record.stacks.get(what);
        if (existing == null || existing.signum() <= 0) {
            return BigInteger.ZERO;
        }
        BigInteger taken = amount.min(existing);
        if (taken.signum() > 0 && mode == Actionable.MODULATE) {
            BigInteger left = existing.subtract(taken);
            if (left.signum() <= 0) {
                record.stacks.remove(what);
            } else {
                record.stacks.put(what, left);
            }
            record.cachedTotalBytes = record.cachedTotalBytes.subtract(taken).max(BigInteger.ZERO);
            savedData.markDirty();
            onChange.run();
        }
        return taken;
    }

    @Override
    public BigInteger getBigAmount(AEKey what) {
        if (what == null) {
            return BigInteger.ZERO;
        }
        if (kind == MnemosyneUnitKind.STORAGE_EVERYTHING) {
            return GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED;
        }
        if (kind.isInfiniteUnit()) {
            return infiniteKeySet.contains(what) ? GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED : BigInteger.ZERO;
        }
        if (kind == MnemosyneUnitKind.STORAGE_BULK) {
            BulkCompressionChain chain = resolveBulkChain();
            if (chain != null && chain.contains(what)) {
                BigInteger factor = chain.getFactor(what);
                if (factor != null && factor.signum() > 0) {
                    return getBulkTotalBaseUnits(chain).divide(factor);
                }
            }
        }
        return record.stacks.getOrDefault(what, BigInteger.ZERO);
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount <= 0L) {
            return 0L;
        }
        return GenesisTierHelper.clampToPositiveLong(
                insertBig(what, BigInteger.valueOf(amount), mode, source)
        );
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount <= 0L) {
            return 0L;
        }
        return GenesisTierHelper.clampToPositiveLong(
                extractBig(what, BigInteger.valueOf(amount), mode, source)
        );
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        if (kind == MnemosyneUnitKind.STORAGE_EVERYTHING) {
            for (AEKey key : getOrBuildEverythingKeys()) {
                out.add(key, InfiniteSupplyHelper.INFINITE_SENTINEL);
            }
            return;
        }
        if (kind.isInfiniteUnit()) {
            for (AEKey key : infiniteKeys) {
                out.add(key, InfiniteSupplyHelper.INFINITE_SENTINEL);
            }
            return;
        }
        if (kind == MnemosyneUnitKind.STORAGE_BULK) {
            BulkCompressionChain chain = resolveBulkChain();
            if (chain != null) {
                BigInteger totalBase = getBulkTotalBaseUnits(chain);
                if (totalBase.signum() > 0) {
                    for (BulkCompressionChain.Variant v : chain.getVariants()) {
                        BigInteger avail = totalBase.divide(v.factor());
                        if (avail.signum() > 0) {
                            out.add(v.key(), GenesisTierHelper.clampToPositiveLong(avail));
                        }
                    }
                }
                return;
            }
        }
        for (Map.Entry<AEKey, BigInteger> e : record.stacks.entrySet()) {
            BigInteger val = e.getValue();
            if (val != null && val.signum() > 0) {
                out.add(e.getKey(), GenesisTierHelper.clampToPositiveLong(val));
            }
        }
    }

    @Override
    public Component getDescription() {
        return Component.translatable("block.sakuramemorial." + kind.getId());
    }

    public static List<AEKey> getOrBuildEverythingKeys() {
        List<AEKey> cached = cachedEverythingKeys;
        if (cached != null) {
            return cached;
        }
        cachedEverythingKeys = MnemosyneKeyHelper.collectAllEverythingKeys();
        return cachedEverythingKeys;
    }

    public static void invalidateEverythingCache() {
        cachedEverythingKeys = null;
    }
}
