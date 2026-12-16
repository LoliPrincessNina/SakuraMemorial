package com.loliprincessnina.sakuramemorial.item.cell;

import appeng.items.storage.StorageTier;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

/**
 * Storage tiers (1k through 256M) for Sakura Memorial Storage Components, Storage Cells, and Portable Cells.
 */
public enum SakuraStorageTier {
    TIER_1K("1k", "1K", 1, 0.5, false, 0xFFD9E7),
    TIER_4K("4k", "4K", 4, 1.0, false, 0xFFD9E7),
    TIER_16K("16k", "16K", 16, 1.5, false, 0xFFD9E7),
    TIER_64K("64k", "64K", 64, 2.0, false, 0xFFD9E7),
    TIER_256K("256k", "256K", 256, 2.5, false, 0xFFD9E7),
    TIER_1M("1m", "1M", 1024, 3.0, true, 0xE882AE),
    TIER_4M("4m", "4M", 4096, 3.5, true, 0xE882AE),
    TIER_16M("16m", "16M", 16384, 4.0, true, 0xE882AE),
    TIER_64M("64m", "64M", 65536, 4.5, true, 0xE882AE),
    TIER_256M("256m", "256M", 262144, 5.0, true, 0xE882AE);

    public static final int TOTAL_TYPES = 63;

    private final String suffix;
    private final String displaySuffix;
    private final int kilobytes;
    private final double idleDrain;
    private final boolean mega;
    private final int defaultColor;

    SakuraStorageTier(String suffix, String displaySuffix, int kilobytes, double idleDrain, boolean mega, int defaultColor) {
        this.suffix = suffix;
        this.displaySuffix = displaySuffix;
        this.kilobytes = kilobytes;
        this.idleDrain = idleDrain;
        this.mega = mega;
        this.defaultColor = defaultColor;
    }

    public String suffix() {
        return suffix;
    }

    public String displaySuffix() {
        return displaySuffix;
    }

    public int kilobytes() {
        return kilobytes;
    }

    public int bytes() {
        return kilobytes * 1024;
    }

    public int bytesPerType() {
        return Math.max(1, kilobytes * 8);
    }

    public double idleDrain() {
        return idleDrain;
    }

    public boolean isMega() {
        return mega;
    }

    public int defaultColor() {
        return defaultColor;
    }

    public SakuraStorageTier previous() {
        int idx = ordinal() - 1;
        return idx >= 0 ? values()[idx] : null;
    }

    public StorageTier toAe2StorageTier(Supplier<Item> componentSupplier) {
        return new StorageTier(ordinal() + 1, suffix, bytes(), idleDrain, componentSupplier);
    }
}
