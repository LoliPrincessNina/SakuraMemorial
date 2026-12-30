package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.math.BigInteger;
import java.util.function.Supplier;

/**
 * 14 energy storage cell block tiers for the Astral Convergence Spire, aligned with the unified
 * 7-tier multiblock progression ({@code Sakura → Glacial → Astral → Memorial → Miracle → Fathomless → Genesis}):
 * <ul>
 *   <li>T1 Sakura:     16 P (16 × 10^15)</li>
 *   <li>T2 Glacial:    64 P (64 × 10^15)</li>
 *   <li>T3 Astral:    256 P (256 × 10^15)</li>
 *   <li>T4 Memorial:    1 E (1 × 10^18)</li>
 *   <li>T5 Miracle:     4 E (4 × 10^18)</li>
 *   <li>T6 Fathomless: {@link Long#MAX_VALUE} (stackable; multiple cells allowed)</li>
 *   <li>T7 Genesis:    Nominal {@code BIG_INT} ({@link GenesisTierHelper#GENESIS_BIG_INT_UNBOUNDED});
 *                      provides infinite AE/FE and disables coolant mechanics (max 1 per energy type, mutually exclusive)</li>
 * </ul>
 */
public enum AstralSpireCellTier {
    AE_SAKURA("astral_convergence_spire_ae_cell_sakura", "sakura", true, BigInteger.valueOf(16_000_000_000_000_000L), "16P", 1, SakuraNameStyle.PERMAFROST_TIER_SAKURA, 0xFFFF96C8),
    AE_GLACIAL("astral_convergence_spire_ae_cell_glacial", "glacial", true, BigInteger.valueOf(64_000_000_000_000_000L), "64P", 2, SakuraNameStyle.PERMAFROST_TIER_GLACIAL, 0xFF7CEBFF),
    AE_ASTRAL("astral_convergence_spire_ae_cell_astral", "astral", true, BigInteger.valueOf(256_000_000_000_000_000L), "256P", 3, SakuraNameStyle.PERMAFROST_TIER_ASTRAL, 0xFFFFE055),
    AE_MEMORIAL("astral_convergence_spire_ae_cell_memorial", "memorial", true, BigInteger.valueOf(1_000_000_000_000_000_000L), "1E", 4, SakuraNameStyle.PERMAFROST_TIER_MEMORIAL, 0xFFD87DFF),
    AE_MIRACLE("astral_convergence_spire_ae_cell_miracle", "miracle", true, BigInteger.valueOf(4_000_000_000_000_000_000L), "4E", 5, SakuraNameStyle.PERMAFROST_TIER_MIRACLE, 0xFF88F4FF),
    AE_FATHOMLESS("astral_convergence_spire_ae_cell_fathomless", "fathomless", true, BigInteger.valueOf(Long.MAX_VALUE), "LONG", 6, SakuraNameStyle.FATHOMLESS, 0xFF9E88FF),
    AE_GENESIS("astral_convergence_spire_ae_cell_genesis", "genesis", true, GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED, "BIG_INT", 7, SakuraNameStyle.PERMAFROST_TIER_GENESIS, 0xFFFFF2A6),

    FE_SAKURA("astral_convergence_spire_fe_cell_sakura", "sakura", false, BigInteger.valueOf(16_000_000_000_000_000L), "16P", 1, SakuraNameStyle.PERMAFROST_TIER_SAKURA, 0xFFFF96C8),
    FE_GLACIAL("astral_convergence_spire_fe_cell_glacial", "glacial", false, BigInteger.valueOf(64_000_000_000_000_000L), "64P", 2, SakuraNameStyle.PERMAFROST_TIER_GLACIAL, 0xFF7CEBFF),
    FE_ASTRAL("astral_convergence_spire_fe_cell_astral", "astral", false, BigInteger.valueOf(256_000_000_000_000_000L), "256P", 3, SakuraNameStyle.PERMAFROST_TIER_ASTRAL, 0xFFFFE055),
    FE_MEMORIAL("astral_convergence_spire_fe_cell_memorial", "memorial", false, BigInteger.valueOf(1_000_000_000_000_000_000L), "1E", 4, SakuraNameStyle.PERMAFROST_TIER_MEMORIAL, 0xFFD87DFF),
    FE_MIRACLE("astral_convergence_spire_fe_cell_miracle", "miracle", false, BigInteger.valueOf(4_000_000_000_000_000_000L), "4E", 5, SakuraNameStyle.PERMAFROST_TIER_MIRACLE, 0xFF88F4FF),
    FE_FATHOMLESS("astral_convergence_spire_fe_cell_fathomless", "fathomless", false, BigInteger.valueOf(Long.MAX_VALUE), "LONG", 6, SakuraNameStyle.FATHOMLESS, 0xFF9E88FF),
    FE_GENESIS("astral_convergence_spire_fe_cell_genesis", "genesis", false, GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED, "BIG_INT", 7, SakuraNameStyle.PERMAFROST_TIER_GENESIS, 0xFFFFF2A6);

    private final String id;
    private final String tierSuffix;
    private final boolean ae;
    private final BigInteger capacityBig;
    private final long capacityLong;
    private final String tierLabel;
    private final int tierRank;
    private final SakuraNameStyle nameStyle;
    private final int barColor;
    private Supplier<? extends Block> blockSupplier;

    AstralSpireCellTier(
            String id,
            String tierSuffix,
            boolean ae,
            BigInteger capacityBig,
            String tierLabel,
            int tierRank,
            SakuraNameStyle nameStyle,
            int barColor
    ) {
        this.id = id;
        this.tierSuffix = tierSuffix;
        this.ae = ae;
        this.capacityBig = capacityBig;
        this.capacityLong = GenesisTierHelper.clampToPositiveLong(capacityBig);
        this.tierLabel = tierLabel;
        this.tierRank = tierRank;
        this.nameStyle = nameStyle;
        this.barColor = barColor;
    }

    public String getId() {
        return id;
    }

    public String getTierSuffix() {
        return tierSuffix;
    }

    public boolean isAe() {
        return ae;
    }

    public boolean isFe() {
        return !ae;
    }

    public BigInteger getCapacityBig() {
        return capacityBig;
    }

    /**
     * 64-bit {@code long} capacity for T1–T6 (clamped to {@link Long#MAX_VALUE} for T7 Genesis).
     */
    public long getCapacity() {
        return capacityLong;
    }

    public String getTierLabel() {
        return tierLabel;
    }

    public int getTierRank() {
        return tierRank;
    }

    public boolean isFathomless() {
        return tierRank == 6;
    }

    public boolean isGenesis() {
        return tierRank == 7;
    }

    public SakuraNameStyle getNameStyle() {
        return nameStyle;
    }

    public int getBarColor() {
        return barColor;
    }

    public String getUnitSuffix() {
        return ae ? "AE" : "FE";
    }

    public void bindBlock(DeferredBlock<? extends Block> block) {
        this.blockSupplier = block;
    }

    public Block getBlock() {
        return blockSupplier.get();
    }

    public static String formatEnergy(BigInteger value) {
        if (value == null || value.signum() <= 0) {
            return "0";
        }
        if (value.compareTo(GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED) >= 0) {
            return "∞+";
        }
        return AstralSpireEnergyFormat.format(value);
    }
}
