package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.item.SakuraNameStyle;

import java.math.BigInteger;

/**
 * 7-tier storage unit progression for the <b>Mnemosyne Athenaeum</b>.
 * <p>
 * Note: AE2 bytes-per-type tax is disabled; every new type costs 0 extra bytes.
 */
public enum MnemosyneStorageTier {
    SAKURA("sakura", 1, 1L << 30, 512, 128.0, SakuraNameStyle.PERMAFROST_TIER_SAKURA),
    GLACIAL("glacial", 2, 64L << 30, 2_048, 512.0, SakuraNameStyle.PERMAFROST_TIER_GLACIAL),
    ASTRAL("astral", 3, 4L << 40, 8_192, 2_048.0, SakuraNameStyle.PERMAFROST_TIER_ASTRAL),
    MEMORIAL("memorial", 4, 256L << 40, 32_768, 8_192.0, SakuraNameStyle.PERMAFROST_TIER_MEMORIAL),
    MIRACLE("miracle", 5, 16L << 50, Integer.MAX_VALUE, 32_768.0, SakuraNameStyle.PERMAFROST_TIER_MIRACLE),
    FATHOMLESS("fathomless", 6, Long.MAX_VALUE, Integer.MAX_VALUE, 131_072.0, SakuraNameStyle.FATHOMLESS),
    GENESIS("genesis", 7, Long.MAX_VALUE, Integer.MAX_VALUE, 0.0, SakuraNameStyle.GENESIS);

    private final String id;
    private final int rank;
    private final long byteCapacity;
    private final BigInteger byteCapacityBig;
    private final int maxTypes;
    private final double idlePowerAePerTick;
    private final SakuraNameStyle nameStyle;

    MnemosyneStorageTier(
            String id,
            int rank,
            long byteCapacity,
            int maxTypes,
            double idlePowerAePerTick,
            SakuraNameStyle nameStyle
    ) {
        this.id = id;
        this.rank = rank;
        this.byteCapacity = byteCapacity;
        this.byteCapacityBig = this.rank == 7
                ? GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED
                : BigInteger.valueOf(byteCapacity);
        this.maxTypes = maxTypes;
        this.idlePowerAePerTick = idlePowerAePerTick;
        this.nameStyle = nameStyle;
    }

    public String getId() {
        return id;
    }

    public int getRank() {
        return rank;
    }

    public long getByteCapacity() {
        return byteCapacity;
    }

    public BigInteger getByteCapacityBig() {
        return byteCapacityBig;
    }

    public int getMaxTypes() {
        return maxTypes;
    }

    public boolean isUnlimitedTypes() {
        return maxTypes == Integer.MAX_VALUE;
    }

    public boolean isBigIntegerInfinite() {
        return this == GENESIS;
    }

    public double getIdlePowerAePerTick() {
        return idlePowerAePerTick;
    }

    public SakuraNameStyle getNameStyle() {
        return nameStyle;
    }
}
