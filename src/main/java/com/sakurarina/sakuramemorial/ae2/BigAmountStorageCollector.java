package com.sakurarina.sakuramemorial.ae2;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.me.storage.CompositeStorage;
import appeng.me.storage.DelegatingMEInventory;
import appeng.me.storage.NetworkStorage;
import com.sakurarina.sakuramemorial.mixin.CompositeStorageAccessor;
import com.sakurarina.sakuramemorial.mixin.DelegatingMEInventoryAccessor;
import com.sakurarina.sakuramemorial.mixin.NetworkStorageAccessor;
import com.sakurarina.sakuramemorial.mixin.SupplierStorageAccessor;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import com.sakurarina.sakuramemorial.multiblock.IBigIntegerMEStorage;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneAggregateStorage;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Collects exact {@link BigInteger} quantities for {@link AEKey}s whose total stored amount
 * across an ME network exceeds {@link Long#MAX_VALUE}.
 * <p>
 * Designed specifically for the side-channel sync pipeline of Sakura Memorial's own terminals
 * ({@code MnemosyneLecternMenu} / {@code MnemosyneLecternScreen}):
 * <ul>
 *   <li>Zero overhead when no key in the current {@link KeyCounter} is saturated near
 *       {@link Long#MAX_VALUE}.</li>
 *   <li>Recursively unwraps {@link NetworkStorage}, {@link CompositeStorage},
 *       {@link DelegatingMEInventory}, {@code SupplierStorage}, and
 *       {@link MnemosyneAggregateStorage}.</li>
 *   <li>Reads exact {@link BigInteger} balances directly from {@link IBigIntegerMEStorage}
 *       implementations (including arbitrary-size finite values &gt;= 2^128), common third-party
 *       BigInteger cells (ExtendedAE Plus, AE2GVT/TwinStar, NeoECOAE) via cached reflection,
 *       and sums standard {@code long}-based {@link MEStorage} inventories (e.g. multiple
 *       Applied Flux FE cells) in {@link BigInteger} arithmetic.</li>
 *   <li>Never overrides {@link InfiniteSupplyHelper#INFINITE_SENTINEL} keys so infinite
 *       resource cells always render {@code ∞}.</li>
 * </ul>
 */
public final class BigAmountStorageCollector {

    /**
     * Any non-infinite key reaching at least this value in AE2's {@code long}-clamped
     * {@link KeyCounter} is treated as a candidate whose true total may exceed {@link Long#MAX_VALUE}.
     */
    private static final long CANDIDATE_THRESHOLD = Long.MAX_VALUE - 1024L;
    private static final int MAX_DEPTH = 12;

    // Cached reflection handles for optional third-party BigInteger storages
    private static final Object SENTINEL_NONE = new Object();
    private static final Map<Class<?>, Object> GET_BIG_AMOUNT_METHOD_CACHE = new ConcurrentHashMap<>();

    private static volatile boolean eaepResolved = false;
    @Nullable
    private static Class<?> eaepCellClass;
    @Nullable
    private static Method eaepGetExistingStorageMethod;
    @Nullable
    private static Field eaepBigAmountsField;
    @Nullable
    private static Field eaepLongAmountsField;

    private static volatile boolean neoEcoResolved = false;
    @Nullable
    private static Method neoEcoSourceAmountsMethod;
    @Nullable
    private static Method neoEcoExactToBigIntMethod;

    private BigAmountStorageCollector() {
    }

    /**
     * Scans {@code currentCounter} for saturated finite keys and resolves their exact
     * {@link BigInteger} totals from {@code rootStorage}.
     *
     * @return map containing ONLY keys whose exact total strictly exceeds {@link Long#MAX_VALUE}
     */
    public static Map<AEKey, BigInteger> collectOverflowingAmounts(
            @Nullable MEStorage rootStorage,
            @Nullable KeyCounter currentCounter
    ) {
        if (rootStorage == null || currentCounter == null || currentCounter.isEmpty()) {
            return Collections.emptyMap();
        }

        Set<AEKey> candidates = null;
        for (Object2LongMap.Entry<AEKey> entry : currentCounter) {
            long val = entry.getLongValue();
            if (val >= CANDIDATE_THRESHOLD && !InfiniteSupplyHelper.isInfiniteAmount(val)) {
                if (candidates == null) {
                    candidates = new HashSet<>();
                }
                candidates.add(entry.getKey());
            }
        }
        if (candidates == null || candidates.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<AEKey, BigInteger> totals = new HashMap<>(candidates.size());
        Set<MEStorage> visited = Collections.newSetFromMap(new IdentityHashMap<>());
        KeyCounter scratch = new KeyCounter();

        collectRecursive(rootStorage, candidates, totals, visited, scratch, 0);

        if (totals.isEmpty()) {
            return Collections.emptyMap();
        }

        totals.entrySet().removeIf(e -> {
            BigInteger v = e.getValue();
            return v == null || v.compareTo(GenesisTierHelper.LONG_MAX_BIG) <= 0;
        });
        return totals;
    }

    private static void collectRecursive(
            @Nullable MEStorage storage,
            Set<AEKey> candidates,
            Map<AEKey, BigInteger> totals,
            Set<MEStorage> visited,
            KeyCounter scratch,
            int depth
    ) {
        if (storage == null || depth > MAX_DEPTH || !visited.add(storage)) {
            return;
        }

        // Skip allowlisted infinite resource cells — they are handled as ∞ via INFINITE_SENTINEL.
        if (InfiniteSupplyHelper.isInfiniteStorageClass(storage)) {
            return;
        }
        if (storage instanceof SakuraInfiniteResourceStorage sakuraInf && sakuraInf.isInfiniteSupply()) {
            return;
        }

        // Unwrap SupplierStorage
        if (storage instanceof SupplierStorageAccessor sup) {
            var fn = sup.sakuramemorial$getSupplier();
            if (fn != null) {
                collectRecursive(fn.get(), candidates, totals, visited, scratch, depth + 1);
            }
            return;
        }

        // Unwrap DelegatingMEInventory (e.g. DriveWatcher, StorageBusInventory, MEStorage wrappers)
        if (storage instanceof DelegatingMEInventory) {
            MEStorage delegate = ((DelegatingMEInventoryAccessor) storage).sakuramemorial$getDelegate();
            if (delegate != null && delegate != storage) {
                collectRecursive(delegate, candidates, totals, visited, scratch, depth + 1);
                return;
            }
        }

        // Unwrap NetworkStorage into all mounted inventories
        if (storage instanceof NetworkStorage) {
            var priorityMap = ((NetworkStorageAccessor) storage).sakuramemorial$getPriorityInventory();
            if (priorityMap != null) {
                for (List<MEStorage> bucket : priorityMap.values()) {
                    for (int i = 0; i < bucket.size(); i++) {
                        collectRecursive(bucket.get(i), candidates, totals, visited, scratch, depth + 1);
                    }
                }
            }
            return;
        }

        // Unwrap CompositeStorage (per-AEKeyType child storages)
        if (storage instanceof CompositeStorage) {
            Map<?, MEStorage> children = ((CompositeStorageAccessor) storage).sakuramemorial$getStorages();
            if (children != null) {
                for (MEStorage child : children.values()) {
                    collectRecursive(child, candidates, totals, visited, scratch, depth + 1);
                }
            }
            return;
        }

        // Unwrap MnemosyneAggregateStorage into individual units so infinite units are skipped cleanly
        if (storage instanceof MnemosyneAggregateStorage agg) {
            for (var unit : agg.getStorages()) {
                collectRecursive(unit, candidates, totals, visited, scratch, depth + 1);
            }
            return;
        }

        // 1. Exact BigInteger-capable Sakura Memorial storage (MnemosyneUnitStorage, standalone unit cells, etc.)
        if (storage instanceof IBigIntegerMEStorage bigStorage) {
            for (AEKey key : candidates) {
                BigInteger amt = bigStorage.getBigAmount(key);
                if (amt != null && amt.signum() > 0) {
                    totals.merge(key, amt, BigInteger::add);
                }
            }
            return;
        }

        // 2. Third-party ExtendedAE Plus InfinityBigIntegerCellInventory
        if (tryCollectExtendedAePlus(storage, candidates, totals)) {
            return;
        }

        // 3. Third-party NeoECOAE ExactAmountSource (L9 Infinite Storage Mode, ECO BigInteger storages)
        if (tryCollectNeoEcoExactAmounts(storage, candidates, totals)) {
            return;
        }

        // 4. Third-party BigInteger storage exposing public BigInteger getAmount(AEKey) (e.g. AE2GVT BlackHoleCell)
        if (tryCollectGenericBigAmountMethod(storage, candidates, totals)) {
            return;
        }

        // 5. Fallback: standard long-based MEStorage (e.g. Applied Flux FE cells, drives, storage buses)
        scratch.clear();
        storage.getAvailableStacks(scratch);
        for (AEKey key : candidates) {
            long val = scratch.get(key);
            if (val > 0L && !InfiniteSupplyHelper.isInfiniteAmount(val)) {
                totals.merge(key, BigInteger.valueOf(val), BigInteger::add);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean tryCollectExtendedAePlus(
            MEStorage storage,
            Set<AEKey> candidates,
            Map<AEKey, BigInteger> totals
    ) {
        if (!eaepResolved) {
            eaepResolved = true;
            try {
                Class<?> cellCls = Class.forName("com.extendedae_plus.api.storage.InfinityBigIntegerCellInventory");
                Method getStorage = cellCls.getDeclaredMethod("getExistingCellStorage");
                getStorage.setAccessible(true);
                Class<?> dataCls = Class.forName("com.extendedae_plus.util.storage.InfinityDataStorage");
                Field bigField = dataCls.getField("bigAmounts");
                Field longField = dataCls.getField("longAmounts");
                eaepCellClass = cellCls;
                eaepGetExistingStorageMethod = getStorage;
                eaepBigAmountsField = bigField;
                eaepLongAmountsField = longField;
            } catch (Throwable ignored) {
                eaepCellClass = null;
            }
        }
        if (eaepCellClass == null || !eaepCellClass.isInstance(storage)) {
            return false;
        }
        try {
            Object data = eaepGetExistingStorageMethod.invoke(storage);
            if (data == null) {
                return true;
            }
            Map<AEKey, BigInteger> bigMap = (Map<AEKey, BigInteger>) eaepBigAmountsField.get(data);
            Object2LongMap<AEKey> longMap = (Object2LongMap<AEKey>) eaepLongAmountsField.get(data);
            for (AEKey key : candidates) {
                BigInteger big = bigMap != null ? bigMap.get(key) : null;
                if (big != null && big.signum() > 0) {
                    totals.merge(key, big, BigInteger::add);
                } else if (longMap != null) {
                    long lv = longMap.getLong(key);
                    if (lv > 0L) {
                        totals.merge(key, BigInteger.valueOf(lv), BigInteger::add);
                    }
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean tryCollectNeoEcoExactAmounts(
            MEStorage storage,
            Set<AEKey> candidates,
            Map<AEKey, BigInteger> totals
    ) {
        if (!neoEcoResolved) {
            neoEcoResolved = true;
            try {
                Class<?> collectorCls = Class.forName(
                        "cn.dancingsnow.neoecoae.grid.crafting.display.terminal.ExactAmountCollector");
                Method srcMethod = collectorCls.getDeclaredMethod("sourceAmounts", MEStorage.class);
                srcMethod.setAccessible(true);
                Class<?> exactCls = Class.forName("com.y271727uy.computatio.api.amount.ExactAmount");
                Method toBig = null;
                for (String name : new String[]{"toBigInteger", "asBigInteger", "bigInteger", "value"}) {
                    try {
                        Method m = exactCls.getMethod(name);
                        if (m.getReturnType() == BigInteger.class) {
                            toBig = m;
                            break;
                        }
                    } catch (NoSuchMethodException ignored) {
                    }
                }
                if (toBig != null) {
                    neoEcoSourceAmountsMethod = srcMethod;
                    neoEcoExactToBigIntMethod = toBig;
                }
            } catch (Throwable ignored) {
                neoEcoSourceAmountsMethod = null;
            }
        }
        if (neoEcoSourceAmountsMethod == null || neoEcoExactToBigIntMethod == null) {
            return false;
        }
        try {
            Object res = neoEcoSourceAmountsMethod.invoke(null, storage);
            if (!(res instanceof Map<?, ?> map) || map.isEmpty()) {
                return false;
            }
            for (AEKey key : candidates) {
                Object exact = map.get(key);
                if (exact != null) {
                    Object bi = neoEcoExactToBigIntMethod.invoke(exact);
                    if (bi instanceof BigInteger big && big.signum() > 0) {
                        totals.merge(key, big, BigInteger::add);
                    }
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean tryCollectGenericBigAmountMethod(
            MEStorage storage,
            Set<AEKey> candidates,
            Map<AEKey, BigInteger> totals
    ) {
        Class<?> cls = storage.getClass();
        Object cached = GET_BIG_AMOUNT_METHOD_CACHE.computeIfAbsent(cls, c -> {
            for (String name : new String[]{"getBigAmount", "getAmount", "getExactAmount"}) {
                try {
                    Method m = c.getMethod(name, AEKey.class);
                    if (m.getReturnType() == BigInteger.class) {
                        return m;
                    }
                } catch (NoSuchMethodException ignored) {
                }
            }
            return SENTINEL_NONE;
        });
        if (!(cached instanceof Method method)) {
            return false;
        }
        try {
            for (AEKey key : candidates) {
                Object res = method.invoke(storage, key);
                if (res instanceof BigInteger big && big.signum() > 0) {
                    totals.merge(key, big, BigInteger::add);
                }
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }
}
