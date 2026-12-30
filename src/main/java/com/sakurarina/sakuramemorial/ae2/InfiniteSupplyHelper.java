package com.sakurarina.sakuramemorial.ae2;

import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.me.storage.CompositeStorage;
import appeng.me.storage.DelegatingMEInventory;
import com.sakurarina.sakuramemorial.config.SakuraServerConfig;
import com.sakurarina.sakuramemorial.mixin.CompositeStorageAccessor;
import com.sakurarina.sakuramemorial.mixin.DelegatingMEInventoryAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Unified infinite-supply detection and arithmetic helper for true Creative &amp; Infinity AE2
 * resource cells using a strict package/class allowlist (zero heuristic discrepancy probing so
 * finite BigInt / high-capacity / bulk / singularity / devouring cells are NEVER misclassified as {@code ∞}).
 * <ul>
 *   <li>AE2 Vanilla Creative Cells ({@code appeng.me.cells.CreativeCellInventory})</li>
 *   <li>Sakura Memorial Creative / Infinite Resource Cells</li>
 *   <li>Cell4 ({@code com.cell4.common.storage.AbstractInfinityStorage} subclasses)</li>
 *   <li>ME Infinity Cell ({@code net.yxiao233.meinfinitycell.common.inventory.InfinityCellInventory} / {@code InfinitiesCellInventory}, incl. KubeJS cells)</li>
 *   <li>ExtendedAE ({@code com.glodblock.github.extendedae.common.inventory.InfinityCellInventory}, incl. KubeJS cells)</li>
 *   <li>NeoECOPrototype ({@code CustomInfiniteCellHandler}, {@code AllItemsCreativeCellHandler}, {@code InfiniteConcreteCellHandler}, incl. KubeJS cells)</li>
 *   <li>NeoECOAE ({@code ECOInfiniteResourceCellItem} inner inventory only — excludes L9 Infinite Storage Mode)</li>
 *   <li>AE2LT ({@code FixedInfiniteCellInventory} — excludes finite Bulk / Infinite Storage cells)</li>
 *   <li>AE2GVT ({@code InfiniteGravitonCell} — excludes Black Hole cells)</li>
 *   <li>AE2TS ({@code SpacetimeCellInventory}, {@code TimeStorageCellInventory} with {@code creative() == true})</li>
 *   <li>Omnisequence Transfinite ({@code CreativeStarSignalDiskInventory})</li>
 *   <li>Data Energistics ({@code UnlimitedExtractableStorage} marker interface / {@code InfiniteDataCell})</li>
 *   <li>Server config overrides ({@code world_and_ae2.infinite_cells})</li>
 * </ul>
 */
public final class InfiniteSupplyHelper {

    /**
     * Exact sentinel representing an unbounded infinite stock ({@code 2^60 = 1,152,921,504,606,846,976}).
     * Chosen far above realistic finite cell storage yet strictly below {@link Long#MAX_VALUE}.
     */
    public static final long INFINITE_SENTINEL = 1L << 60;

    private InfiniteSupplyHelper() {
    }

    /**
     * Exact sentinel check. Because {@code VariantCounterMixin} keeps {@link #INFINITE_SENTINEL}
     * drift-free across all {@code KeyCounter} arithmetic, strict equality guarantees zero false
     * positives even for huge finite/BigInt storages (e.g. 1E–10E FE, items, or fluids).
     */
    public static boolean isInfiniteAmount(long amount) {
        return amount == INFINITE_SENTINEL;
    }

    /**
     * Overflow-safe addition for finite crafting demand totals that NEVER overflows {@code long}
     * and NEVER collides with {@link #INFINITE_SENTINEL}.
     */
    public static long satAddFinite(long a, long b) {
        if (a <= 0L) {
            return b == INFINITE_SENTINEL ? b + 1L : Math.max(0L, b);
        }
        if (b <= 0L) {
            return a == INFINITE_SENTINEL ? a + 1L : a;
        }
        long sum = a + b;
        if (sum < 0L) {
            return Long.MAX_VALUE;
        }
        return sum == INFINITE_SENTINEL ? sum + 1L : sum;
    }

    private static boolean matchesAnyPrefix(String lowerClassName, List<String> prefixes) {
        for (int i = 0; i < prefixes.size(); i++) {
            String p = prefixes.get(i);
            if (lowerClassName.equals(p) || lowerClassName.startsWith(p)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether a single unwrapped {@link MEStorage} belongs to a strictly allowlisted
     * Creative or Infinite Resource cell implementation.
     * <p>
     * Never matches finite high-capacity/BigInt/Bulk/Singularity/Devouring/BlackHole/ECO-L9 storages.
     */
    private static boolean isDirectInfiniteStorageClass(MEStorage storage) {
        Class<?> clazz = storage.getClass();
        String name = clazz.getName().toLowerCase(Locale.ROOT);

        // 1. User-configured explicit denylist always wins
        if (matchesAnyPrefix(name, SakuraServerConfig.getExcludeInfiniteResourceStorageClasses())) {
            return false;
        }

        // 2. User-configured explicit allowlist
        if (matchesAnyPrefix(name, SakuraServerConfig.getExtraInfiniteResourceStorageClasses())) {
            return true;
        }

        // 2.5. Sakura Memorial dynamic infinite resource storages (e.g. Astral Spire Genesis FE, Mnemosyne Infinite/Everything)
        if (storage instanceof SakuraInfiniteResourceStorage sakuraInf) {
            return sakuraInf.isInfiniteSupply();
        }

        // 3. AE2 vanilla Creative Cell
        if (name.equals("appeng.me.cells.creativecellinventory")
                || name.startsWith("appeng.me.cells.creativecellinventory$")) {
            return true;
        }

        // 4. Sakura Memorial Creative / Infinite Resource Cells (excluding finite MnemosyneUnitStorage)
        if (name.startsWith("com.sakurarina.sakuramemorial.")
                && !name.contains("mnemosyneunitstorage")
                && (name.contains("creativesakura") || name.contains("sakurainfinitecell"))) {
            return true;
        }

        // 5. Cell4 (AbstractInfinityStorage and its subclasses: InfinityItemStorage, InfinityModIdStorage, InfinityTagStorage)
        if (name.startsWith("com.cell4.common.storage.")) {
            for (Class<?> c = clazz; c != null && c != Object.class; c = c.getSuperclass()) {
                if (c.getName().equals("com.cell4.common.storage.AbstractInfinityStorage")) {
                    return true;
                }
            }
        }

        // 6. ME Infinity Cell (built-in & KubeJS custom infinite cells)
        if (name.startsWith("net.yxiao233.meinfinitycell.common.inventory.infinitycellinventory")
                || name.startsWith("net.yxiao233.meinfinitycell.common.inventory.infinitiescellinventory")) {
            return true;
        }

        // 7. ExtendedAE (built-in & KubeJS custom infinite cells — strictly excludes EAEP InfinityBigIntegerCellInventory)
        if (name.startsWith("com.glodblock.github.extendedae.common.inventory.infinitycellinventory")) {
            return true;
        }

        // 8. NeoECOPrototype (CustomInfiniteCellHandler for KubeJS, AllItemsCreativeCellHandler, InfiniteConcreteCellHandler)
        if (name.startsWith("cn.dancingsnow.neoecoprototype.items.custominfinitecellhandler")
                || name.startsWith("cn.dancingsnow.neoecoprototype.items.allitemscreativecellhandler")
                || name.startsWith("cn.dancingsnow.neoecoprototype.items.infiniteconcretecellhandler")) {
            return true;
        }

        // 9. NeoECOAE (ECOInfiniteResourceCellItem only — strictly excludes L9 Infinite Storage Mode & ECO storage drives)
        if (name.startsWith("cn.dancingsnow.neoecoae.") && name.contains("ecoinfiniteresourcecell")) {
            return true;
        }

        // 10. AE2LT (FixedInfiniteCellInventory only — excludes BulkLightningCellInventory & InfiniteStorageCellItem)
        if (name.startsWith("com.moakiee.ae2lt.me.cell.fixedinfinitecellinventory")) {
            return true;
        }

        // 11. AE2GVT (InfiniteGravitonCell only — strictly excludes BlackHoleCellInventory)
        if (name.startsWith("com.lumina.ae2_gvt.graviton.infinitegravitoncell")) {
            return true;
        }

        // 12. Omnisequence Transfinite (CreativeStarSignalDiskInventory)
        if (name.startsWith("com.atir.molecularmanipulator.ae2.creativestarsignaldiskinventory")) {
            return true;
        }

        // 13. AE2TS (SpacetimeCellInventory, and TimeStorageCellInventory strictly when creative() == true)
        if (name.startsWith("org.ae2ts.ae2ts.storage.spacetimecellinventory")) {
            return true;
        }
        if (name.equals("org.ae2ts.ae2ts.storage.timestoragecellinventory")) {
            try {
                Object res = clazz.getMethod("creative").invoke(storage);
                if (Boolean.TRUE.equals(res)) {
                    return true;
                }
            } catch (Throwable ignored) {
            }
        }

        // 14. Data Energistics (UnlimitedExtractableStorage marker interface / InfiniteDataCell)
        if (name.contains("infinitedatacell")) {
            return true;
        }
        for (Class<?> c = clazz; c != null && c != Object.class; c = c.getSuperclass()) {
            for (Class<?> iface : c.getInterfaces()) {
                if (iface.getName().toLowerCase(Locale.ROOT).contains("unlimitedextractablestorage")) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Checks whether a mounted {@link MEStorage} (unwrapping {@link DelegatingMEInventory} wrappers
     * such as {@code DriveWatcher}) belongs to an allowlisted Creative or Infinity resource cell.
     */
    public static boolean isInfiniteStorageClass(@Nullable MEStorage storage) {
        MEStorage cur = storage;
        int guard = 0;
        while (cur != null && guard++ < 8) {
            if (isDirectInfiniteStorageClass(cur)) {
                return true;
            }
            if (cur instanceof DelegatingMEInventory) {
                MEStorage next = ((DelegatingMEInventoryAccessor) cur).sakuramemorial$getDelegate();
                if (next == cur) break;
                cur = next;
            } else {
                break;
            }
        }
        return false;
    }

    /**
     * Recursively unwraps {@link DelegatingMEInventory} and {@link CompositeStorage} wrappers to
     * collect available stacks from any nested allowlisted Creative / Infinity resource cell.
     *
     * @return {@code true} if at least one allowlisted infinite resource cell was encountered
     */
    public static boolean collectInfiniteClassKeys(@Nullable MEStorage storage, KeyCounter out) {
        return collectInfiniteClassKeys(storage, out, 0);
    }

    private static boolean collectInfiniteClassKeys(@Nullable MEStorage storage, KeyCounter out, int depth) {
        if (storage == null || depth > 8) {
            return false;
        }
        if (isDirectInfiniteStorageClass(storage)) {
            storage.getAvailableStacks(out);
            return true;
        }
        if (storage instanceof DelegatingMEInventory) {
            MEStorage next = ((DelegatingMEInventoryAccessor) storage).sakuramemorial$getDelegate();
            if (next != null && next != storage) {
                return collectInfiniteClassKeys(next, out, depth + 1);
            }
            return false;
        }
        if (storage instanceof com.sakurarina.sakuramemorial.multiblock.MnemosyneAggregateStorage agg) {
            boolean found = false;
            for (var child : agg.getStorages()) {
                if (child != null && collectInfiniteClassKeys(child, out, depth + 1)) {
                    found = true;
                }
            }
            return found;
        }
        if (storage instanceof CompositeStorage) {
            Map<?, MEStorage> children = ((CompositeStorageAccessor) storage).sakuramemorial$getStorages();
            if (children == null || children.isEmpty()) {
                return false;
            }
            boolean found = false;
            for (MEStorage child : children.values()) {
                if (child != null && child != storage && collectInfiniteClassKeys(child, out, depth + 1)) {
                    found = true;
                }
            }
            return found;
        }
        return false;
    }
}
