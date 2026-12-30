package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.MEStorage;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * Shared constants, {@link BigInteger} overflow-proof utilities, and exemption rules
 * for the endgame <b>Genesis (創世級)</b> tier across Permafrost Pantheon,
 * Sakura Wonderland, and Somnium Planisphere.
 */
public final class GenesisTierHelper {

    /** Concrete {@link BigInteger} ceiling well above {@link Long#MAX_VALUE} (2^128) for Genesis-tier parallel/storage. */
    public static final BigInteger GENESIS_BIG_INT_UNBOUNDED = BigInteger.ONE.shiftLeft(128);
    public static final BigInteger LONG_MAX_BIG = BigInteger.valueOf(Long.MAX_VALUE);
    public static final BigInteger INT_MAX_BIG = BigInteger.valueOf(Integer.MAX_VALUE);
    public static final int GENESIS_SPEED_MULTIPLIER = 4;

    public static final ResourceLocation GENESIS_CODEX_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "genesis_codex");
    public static final ResourceLocation CREATIVE_CELL_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "creative_sakura_memorial_cell");
    public static final Set<ResourceLocation> GENESIS_ITEM_IDS = Set.of(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "energy_cell_genesis"),
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "genesis_acceleration_card"),
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "genesis_parallel_card"),
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "genesis_energy_card"),
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "genesis_capacity_card")
    );

    private static volatile Set<ResourceLocation> cachedGenesisUnitIds;

    private GenesisTierHelper() {
    }

    /**
     * Collects the registry IDs of every Genesis-tier multiblock unit across all 3 multiblocks.
     */
    public static Set<ResourceLocation> getGenesisUnitIds() {
        Set<ResourceLocation> ids = cachedGenesisUnitIds;
        if (ids == null) {
            Set<ResourceLocation> built = new HashSet<>();
            for (AstralSpireCellTier tier : AstralSpireCellTier.values()) {
                if (tier.isGenesis()) {
                    built.add(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, tier.getId()));
                }
            }
            for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
                if (kind.getTier() == PermafrostPantheonTier.GENESIS) {
                    built.add(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, kind.getId()));
                }
            }
            for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
                if (kind.getTier() == SomniumPlanisphereTier.GENESIS) {
                    built.add(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, kind.getId()));
                }
            }
            for (SakuraWonderlandUnitKind kind : SakuraWonderlandUnitKind.values()) {
                if (kind.getTier() == SakuraWonderlandTier.GENESIS) {
                    built.add(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, kind.getId()));
                }
            }
            for (MnemosyneUnitKind kind : MnemosyneUnitKind.values()) {
                if (kind.getTier() == MnemosyneStorageTier.GENESIS) {
                    built.add(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, kind.getId()));
                }
            }
            ids = Set.copyOf(built);
            cachedGenesisUnitIds = ids;
        }
        return ids;
    }

    /**
     * Checks whether an output registry ID is strictly exempt from the Genesis Speed Unit ×4 multiplier:
     * <ol>
     *   <li>{@code sakuramemorial:genesis_codex}</li>
     *   <li>Any Genesis-tier unit block/item</li>
     *   <li>{@code sakuramemorial:creative_sakura_memorial_cell}</li>
     *   <li>Any registry ID whose {@code namespace} OR {@code path} (case-insensitive) contains {@code "creative"}</li>
     * </ol>
     */
    public static boolean isExemptFromGenesisMultiplier(@Nullable ResourceLocation id) {
        if (id == null) {
            return false;
        }
        if (GENESIS_CODEX_ID.equals(id) || CREATIVE_CELL_ID.equals(id) || GENESIS_ITEM_IDS.contains(id)) {
            return true;
        }
        if (getGenesisUnitIds().contains(id)) {
            return true;
        }
        String ns = id.getNamespace().toLowerCase(Locale.ROOT);
        String path = id.getPath().toLowerCase(Locale.ROOT);
        return ns.contains("creative") || path.contains("creative");
    }

    public static boolean isExemptFromGenesisMultiplier(@Nullable Item item) {
        if (item == null) {
            return false;
        }
        return isExemptFromGenesisMultiplier(BuiltInRegistries.ITEM.getKey(item));
    }

    public static boolean isExemptFromGenesisMultiplier(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return isExemptFromGenesisMultiplier(stack.getItem());
    }

    public static boolean isExemptFromGenesisMultiplier(@Nullable AEKey key) {
        if (key == null) {
            return false;
        }
        return isExemptFromGenesisMultiplier(key.getId());
    }

    /**
     * Computes the final output quantity for a Genesis Speed Unit craft:
     * normal outputs get {@code ×4}; exempt outputs stay strictly at {@code ×1}.
     */
    public static BigInteger applyGenesisSpeedMultiplier(@Nullable AEKey key, BigInteger baseAmount) {
        if (baseAmount == null || baseAmount.signum() <= 0) {
            return BigInteger.ZERO;
        }
        int mult = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getGenesisOutputMultiplier();
        if (mult <= 1 || isExemptFromGenesisMultiplier(key)) {
            return baseAmount;
        }
        return baseAmount.multiply(BigInteger.valueOf(mult));
    }

    public static BigInteger applyGenesisSpeedMultiplier(@Nullable AEKey key, long baseAmount) {
        if (baseAmount <= 0L) {
            return BigInteger.ZERO;
        }
        return applyGenesisSpeedMultiplier(key, BigInteger.valueOf(baseAmount));
    }

    public static long clampToPositiveLong(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return 0L;
        }
        if (value.compareTo(LONG_MAX_BIG) >= 0) {
            return Long.MAX_VALUE;
        }
        return value.longValue();
    }

    public static int clampToPositiveInt(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return 0;
        }
        if (value.compareTo(INT_MAX_BIG) >= 0) {
            return Integer.MAX_VALUE;
        }
        return value.intValue();
    }

    /**
     * Safely inserts an arbitrarily large {@link BigInteger} quantity into AE2's {@code long}-based {@link MEStorage},
     * batching into chunks of at most {@link Long#MAX_VALUE} to prevent overflow crashes.
     *
     * @return the remaining amount that could not be inserted (zero when completely delivered)
     */
    public static BigInteger insertBigIntBatched(
            MEStorage storage,
            AEKey what,
            BigInteger amount,
            Actionable mode,
            IActionSource source
    ) {
        if (amount == null || amount.signum() <= 0 || what == null) {
            return BigInteger.ZERO;
        }
        if (storage instanceof IBigIntegerMEStorage bigStorage) {
            BigInteger accepted = bigStorage.insertBig(what, amount, mode, source);
            return amount.subtract(accepted).max(BigInteger.ZERO);
        }
        BigInteger remaining = amount;
        while (remaining.signum() > 0) {
            long chunk = clampToPositiveLong(remaining);
            if (chunk <= 0L) {
                break;
            }
            long inserted = storage.insert(what, chunk, mode, source);
            if (inserted <= 0L) {
                break;
            }
            remaining = remaining.subtract(BigInteger.valueOf(inserted));
            if (mode == Actionable.SIMULATE) {
                // Single simulate probe avoids infinite loop when storage accepts partially
                if (inserted < chunk) {
                    break;
                }
                if (remaining.signum() > 0) {
                    // Storage simulation cannot model cumulative uncommitted inserts across batches; stop conservatively
                    break;
                }
            } else if (inserted < chunk) {
                break;
            }
        }
        return remaining.max(BigInteger.ZERO);
    }

    public static BigInteger insertBigIntToGrid(
            @Nullable appeng.api.networking.IGrid grid,
            MEStorage fallbackStorage,
            AEKey what,
            BigInteger amount,
            Actionable mode,
            IActionSource source
    ) {
        if (amount == null || amount.signum() <= 0 || what == null) {
            return BigInteger.ZERO;
        }
        BigInteger remaining = amount;
        if (grid != null) {
            for (var core : grid.getMachines(
                    com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity.class)) {
                if (remaining.signum() <= 0) {
                    break;
                }
                if (core != null && core.isFormed() && core.isGridOnline()) {
                    BigInteger accepted = core.getBigIntegerStorage().insertBig(what, remaining, mode, source);
                    if (accepted.signum() > 0) {
                        remaining = remaining.subtract(accepted).max(BigInteger.ZERO);
                    }
                }
            }
            // Direct BigInteger FE insertion into Astral Convergence Spire FE cells when Applied Flux is loaded
            if (remaining.signum() > 0 && com.sakurarina.sakuramemorial.compat.appflux.AppFluxBridge.isLoaded()) {
                AEKey feKey = com.sakurarina.sakuramemorial.compat.appflux.AppFluxBridge.getFeFluxKey();
                if (feKey != null && feKey.equals(what)) {
                    for (var spire : grid.getMachines(
                            com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity.class)) {
                        if (remaining.signum() <= 0) break;
                        if (spire != null && spire.isFormed() && spire.isGridOnline()) {
                            BigInteger accepted = spire.insertFeIntoTowerBig(remaining, mode == Actionable.SIMULATE);
                            if (accepted.signum() > 0) {
                                remaining = remaining.subtract(accepted).max(BigInteger.ZERO);
                            }
                        }
                    }
                }
            }
            if (remaining.signum() <= 0) {
                return BigInteger.ZERO;
            }
        }
        return insertBigIntBatched(fallbackStorage, what, remaining, mode, source);
    }

    /**
     * Safely extracts an arbitrarily large {@link BigInteger} quantity from AE2's {@code long}-based {@link MEStorage},
     * batching in chunks of at most {@link Long#MAX_VALUE}.
     *
     * @return the total amount actually extracted
     */
    public static BigInteger extractBigIntBatched(
            MEStorage storage,
            AEKey what,
            BigInteger amount,
            Actionable mode,
            IActionSource source
    ) {
        if (amount == null || amount.signum() <= 0 || what == null) {
            return BigInteger.ZERO;
        }
        if (storage instanceof IBigIntegerMEStorage bigStorage) {
            return bigStorage.extractBig(what, amount, mode, source);
        }
        BigInteger remaining = amount;
        BigInteger totalExtracted = BigInteger.ZERO;
        while (remaining.signum() > 0) {
            long chunk = clampToPositiveLong(remaining);
            if (chunk <= 0L) {
                break;
            }
            long taken = storage.extract(what, chunk, mode, source);
            if (taken <= 0L) {
                break;
            }
            totalExtracted = totalExtracted.add(BigInteger.valueOf(taken));
            remaining = remaining.subtract(BigInteger.valueOf(taken));
            if (mode == Actionable.SIMULATE || taken < chunk) {
                break;
            }
        }
        return totalExtracted;
    }

    public static String formatParallelDisplay(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return "0";
        }
        if (value.compareTo(GENESIS_BIG_INT_UNBOUNDED) >= 0) {
            return "∞+";
        }
        if (value.equals(LONG_MAX_BIG)) {
            return "∞";
        }
        return AstralSpireEnergyFormat.format(value);
    }

    private static final String[] FINITE_SI_SUFFIXES = {"", "K", "M", "G", "T", "P", "E", "Z", "Y", "R", "Q"};

    public static String formatExactOrCompact(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return "0";
        }
        if (value.compareTo(BigInteger.valueOf(100_000L)) < 0) {
            return String.format(Locale.ROOT, "%,d", value);
        }
        String digits = value.toString();
        int len = digits.length();
        int group = (len - 1) / 3;
        if (group < FINITE_SI_SUFFIXES.length) {
            int intDigits = len - group * 3;
            String intPart = digits.substring(0, intDigits);
            int fracEnd = Math.min(len, intDigits + 2);
            String fracPart = digits.substring(intDigits, fracEnd);
            while (fracPart.endsWith("0")) {
                fracPart = fracPart.substring(0, fracPart.length() - 1);
            }
            return fracPart.isEmpty()
                    ? intPart + FINITE_SI_SUFFIXES[group]
                    : intPart + "." + fracPart + FINITE_SI_SUFFIXES[group];
        }
        // Arbitrary finite magnitude >= 10^33: compact scientific notation (never mislabelled as ∞)
        String frac = digits.substring(1, Math.min(len, 3));
        return digits.charAt(0) + "." + frac + "e" + (len - 1);
    }

    public static String formatExact(BigInteger value) {
        if (value == null) {
            return "0";
        }
        return String.format(Locale.ROOT, "%,d", value);
    }

    public static BigInteger maxBig(BigInteger a, BigInteger b) {
        if (a == null) return b == null ? BigInteger.ZERO : b;
        if (b == null) return a;
        return a.compareTo(b) >= 0 ? a : b;
    }

    public static boolean isFathomlessOrAbove(PermafrostPantheonTier tier) {
        return tier.rank() >= PermafrostPantheonTier.FATHOMLESS.rank();
    }

    public static boolean isGenesis(PermafrostPantheonTier tier) {
        return tier == PermafrostPantheonTier.GENESIS;
    }

    /**
     * Returns {@code true} if the given AE2 grid has an inexhaustible AE energy source
     * (AE2 vanilla Creative Energy Cell or a formed Astral Convergence Spire with a Genesis AE Energy Cell).
     */
    public static boolean hasInfiniteAePower(@Nullable appeng.api.networking.IGrid grid) {
        if (grid == null) {
            return false;
        }
        if (!grid.getMachines(appeng.blockentity.networking.CreativeEnergyCellBlockEntity.class).isEmpty()) {
            return true;
        }
        for (var spire : grid.getMachines(
                com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity.class)) {
            if (spire != null && spire.isFormed() && spire.isAeInfinite()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Overflow-proof {@link BigInteger} total AE energy stored on {@code grid}.
     * Returns {@link #GENESIS_BIG_INT_UNBOUNDED} (formatted as {@code ∞}) whenever an infinite
     * AE battery is present, and sums Astral Spire AE cells in exact {@link BigInteger} so multi-Fathomless
     * or Genesis networks never truncate to {@code Long.MAX_VALUE} ({@code 9.2E}).
     */
    public static BigInteger getNetworkAeEnergyStored(@Nullable appeng.api.networking.IGrid grid) {
        if (grid == null) {
            return BigInteger.ZERO;
        }
        if (hasInfiniteAePower(grid)) {
            return GENESIS_BIG_INT_UNBOUNDED;
        }
        BigInteger spireExact = BigInteger.ZERO;
        double spireDouble = 0.0;
        for (var spire : grid.getMachines(
                com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity.class)) {
            if (spire != null && spire.isFormed()) {
                BigInteger s = spire.getTotalAeStored();
                spireExact = spireExact.add(s);
                spireDouble += s.doubleValue();
            }
        }
        double gridStored = grid.getEnergyService().getStoredPower();
        BigInteger otherStored = BigInteger.ZERO;
        if (Double.isFinite(gridStored) && gridStored > 0.0) {
            double nonSpire = Math.max(0.0, gridStored - spireDouble);
            if (nonSpire > 0.0) {
                otherStored = java.math.BigDecimal.valueOf(nonSpire).toBigInteger();
            }
        }
        return spireExact.add(otherStored);
    }

    /**
     * Overflow-proof {@link BigInteger} maximum AE energy capacity on {@code grid}.
     */
    public static BigInteger getNetworkAeEnergyMax(@Nullable appeng.api.networking.IGrid grid) {
        if (grid == null) {
            return BigInteger.ZERO;
        }
        if (hasInfiniteAePower(grid)) {
            return GENESIS_BIG_INT_UNBOUNDED;
        }
        BigInteger spireExact = BigInteger.ZERO;
        double spireDouble = 0.0;
        for (var spire : grid.getMachines(
                com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity.class)) {
            if (spire != null && spire.isFormed()) {
                BigInteger cap = spire.getTotalAeCapacity();
                spireExact = spireExact.add(cap);
                spireDouble += cap.doubleValue();
            }
        }
        double gridMax = grid.getEnergyService().getMaxStoredPower();
        BigInteger otherMax = BigInteger.ZERO;
        if (Double.isFinite(gridMax) && gridMax > 0.0) {
            double nonSpire = Math.max(0.0, gridMax - spireDouble);
            if (nonSpire > 0.0) {
                otherMax = java.math.BigDecimal.valueOf(nonSpire).toBigInteger();
            }
        }
        return spireExact.add(otherMax);
    }

    /**
     * Representation of a pending crafting output supporting quantities above {@link Long#MAX_VALUE}.
     */
    public record BigGenericStack(AEKey what, BigInteger amount) {
        public static BigGenericStack of(GenericStack gs) {
            return new BigGenericStack(gs.what(), BigInteger.valueOf(Math.max(0L, gs.amount())));
        }
    }
}
