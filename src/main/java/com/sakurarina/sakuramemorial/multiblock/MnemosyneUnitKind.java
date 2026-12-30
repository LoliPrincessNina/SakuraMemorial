package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.compat.advancedae.AdvancedAeBridge;
import com.sakurarina.sakuramemorial.compat.apothic.ApothicEnchantingBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.MnemosyneChemicalHelper;
import com.sakurarina.sakuramemorial.compat.merequester.MeRequesterBridge;
import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Every functional unit block of the <b>Mnemosyne Athenaeum</b> (幻憶秘閣).
 * <p>
 * Conditional soft-dependency blocks:
 * <ul>
 *   <li>{@link #APOTHIC_ENCHANTING} — registered only when {@code apothic_enchanting} is loaded.</li>
 *   <li>{@code STORAGE_CHEMICAL_*} — registered only when both {@code mekanism} and {@code appmek} are loaded.</li>
 * </ul>
 */
public enum MnemosyneUnitKind {
    // Default placeholder & 1F fixed hall units
    BLANK("mnemosyne_athenaeum_blank_unit", Category.BLANK, null, null, 0.0, SakuraNameStyle.MNEMOSYNE_UNIT),
    LECTERN("mnemosyne_athenaeum_lectern", Category.LECTERN, null, null, 0.0, SakuraNameStyle.MNEMOSYNE_CORE),
    WIRELESS("mnemosyne_athenaeum_wireless_unit", Category.WIRELESS, null, null, 512.0, SakuraNameStyle.MNEMOSYNE_UNIT),
    IO_PORT("mnemosyne_athenaeum_io_port", Category.IO_PORT, null, null, 0.0, SakuraNameStyle.MNEMOSYNE_UNIT),
    ANCHOR("mnemosyne_athenaeum_anchor_unit", Category.ANCHOR, null, null, 0.0, SakuraNameStyle.MNEMOSYNE_UNIT),
    APOTHIC_ENCHANTING("mnemosyne_athenaeum_apothic_unit", Category.APOTHIC, null, null, 0.0, SakuraNameStyle.MNEMOSYNE_SPECIAL),

    // Multi-slot functional units
    CHANNEL("mnemosyne_athenaeum_channel_unit", Category.CHANNEL, null, null, 64.0, SakuraNameStyle.MNEMOSYNE_NODE),
    CABIN("mnemosyne_athenaeum_cabin_unit", Category.CABIN, null, null, 0.0, SakuraNameStyle.MNEMOSYNE_UNIT),
    REQUEST("mnemosyne_athenaeum_request_unit", Category.REQUEST, null, null, 512.0, SakuraNameStyle.MNEMOSYNE_UNIT),
    QUANTUM_CRAFTER("mnemosyne_athenaeum_quantum_crafter_unit", Category.QUANTUM_CRAFTER, null, null, 512.0, SakuraNameStyle.MNEMOSYNE_UNIT),

    // Tiered storage: Item (T1-T7)
    STORAGE_ITEM_SAKURA("mnemosyne_athenaeum_storage_item_sakura", Category.STORAGE_TIERED, MnemosyneStorageMedia.ITEM, MnemosyneStorageTier.SAKURA, 128.0, MnemosyneStorageTier.SAKURA.getNameStyle()),
    STORAGE_ITEM_GLACIAL("mnemosyne_athenaeum_storage_item_glacial", Category.STORAGE_TIERED, MnemosyneStorageMedia.ITEM, MnemosyneStorageTier.GLACIAL, 512.0, MnemosyneStorageTier.GLACIAL.getNameStyle()),
    STORAGE_ITEM_ASTRAL("mnemosyne_athenaeum_storage_item_astral", Category.STORAGE_TIERED, MnemosyneStorageMedia.ITEM, MnemosyneStorageTier.ASTRAL, 2_048.0, MnemosyneStorageTier.ASTRAL.getNameStyle()),
    STORAGE_ITEM_MEMORIAL("mnemosyne_athenaeum_storage_item_memorial", Category.STORAGE_TIERED, MnemosyneStorageMedia.ITEM, MnemosyneStorageTier.MEMORIAL, 8_192.0, MnemosyneStorageTier.MEMORIAL.getNameStyle()),
    STORAGE_ITEM_MIRACLE("mnemosyne_athenaeum_storage_item_miracle", Category.STORAGE_TIERED, MnemosyneStorageMedia.ITEM, MnemosyneStorageTier.MIRACLE, 32_768.0, MnemosyneStorageTier.MIRACLE.getNameStyle()),
    STORAGE_ITEM_FATHOMLESS("mnemosyne_athenaeum_storage_item_fathomless", Category.STORAGE_TIERED, MnemosyneStorageMedia.ITEM, MnemosyneStorageTier.FATHOMLESS, 131_072.0, MnemosyneStorageTier.FATHOMLESS.getNameStyle()),
    STORAGE_ITEM_GENESIS("mnemosyne_athenaeum_storage_item_genesis", Category.STORAGE_TIERED, MnemosyneStorageMedia.ITEM, MnemosyneStorageTier.GENESIS, 0.0, MnemosyneStorageTier.GENESIS.getNameStyle()),

    // Tiered storage: Fluid (T1-T7)
    STORAGE_FLUID_SAKURA("mnemosyne_athenaeum_storage_fluid_sakura", Category.STORAGE_TIERED, MnemosyneStorageMedia.FLUID, MnemosyneStorageTier.SAKURA, 128.0, MnemosyneStorageTier.SAKURA.getNameStyle()),
    STORAGE_FLUID_GLACIAL("mnemosyne_athenaeum_storage_fluid_glacial", Category.STORAGE_TIERED, MnemosyneStorageMedia.FLUID, MnemosyneStorageTier.GLACIAL, 512.0, MnemosyneStorageTier.GLACIAL.getNameStyle()),
    STORAGE_FLUID_ASTRAL("mnemosyne_athenaeum_storage_fluid_astral", Category.STORAGE_TIERED, MnemosyneStorageMedia.FLUID, MnemosyneStorageTier.ASTRAL, 2_048.0, MnemosyneStorageTier.ASTRAL.getNameStyle()),
    STORAGE_FLUID_MEMORIAL("mnemosyne_athenaeum_storage_fluid_memorial", Category.STORAGE_TIERED, MnemosyneStorageMedia.FLUID, MnemosyneStorageTier.MEMORIAL, 8_192.0, MnemosyneStorageTier.MEMORIAL.getNameStyle()),
    STORAGE_FLUID_MIRACLE("mnemosyne_athenaeum_storage_fluid_miracle", Category.STORAGE_TIERED, MnemosyneStorageMedia.FLUID, MnemosyneStorageTier.MIRACLE, 32_768.0, MnemosyneStorageTier.MIRACLE.getNameStyle()),
    STORAGE_FLUID_FATHOMLESS("mnemosyne_athenaeum_storage_fluid_fathomless", Category.STORAGE_TIERED, MnemosyneStorageMedia.FLUID, MnemosyneStorageTier.FATHOMLESS, 131_072.0, MnemosyneStorageTier.FATHOMLESS.getNameStyle()),
    STORAGE_FLUID_GENESIS("mnemosyne_athenaeum_storage_fluid_genesis", Category.STORAGE_TIERED, MnemosyneStorageMedia.FLUID, MnemosyneStorageTier.GENESIS, 0.0, MnemosyneStorageTier.GENESIS.getNameStyle()),

    // Tiered storage: Chemical (T1-T7, requires mekanism + appmek)
    STORAGE_CHEMICAL_SAKURA("mnemosyne_athenaeum_storage_chemical_sakura", Category.STORAGE_TIERED, MnemosyneStorageMedia.CHEMICAL, MnemosyneStorageTier.SAKURA, 128.0, MnemosyneStorageTier.SAKURA.getNameStyle()),
    STORAGE_CHEMICAL_GLACIAL("mnemosyne_athenaeum_storage_chemical_glacial", Category.STORAGE_TIERED, MnemosyneStorageMedia.CHEMICAL, MnemosyneStorageTier.GLACIAL, 512.0, MnemosyneStorageTier.GLACIAL.getNameStyle()),
    STORAGE_CHEMICAL_ASTRAL("mnemosyne_athenaeum_storage_chemical_astral", Category.STORAGE_TIERED, MnemosyneStorageMedia.CHEMICAL, MnemosyneStorageTier.ASTRAL, 2_048.0, MnemosyneStorageTier.ASTRAL.getNameStyle()),
    STORAGE_CHEMICAL_MEMORIAL("mnemosyne_athenaeum_storage_chemical_memorial", Category.STORAGE_TIERED, MnemosyneStorageMedia.CHEMICAL, MnemosyneStorageTier.MEMORIAL, 8_192.0, MnemosyneStorageTier.MEMORIAL.getNameStyle()),
    STORAGE_CHEMICAL_MIRACLE("mnemosyne_athenaeum_storage_chemical_miracle", Category.STORAGE_TIERED, MnemosyneStorageMedia.CHEMICAL, MnemosyneStorageTier.MIRACLE, 32_768.0, MnemosyneStorageTier.MIRACLE.getNameStyle()),
    STORAGE_CHEMICAL_FATHOMLESS("mnemosyne_athenaeum_storage_chemical_fathomless", Category.STORAGE_TIERED, MnemosyneStorageMedia.CHEMICAL, MnemosyneStorageTier.FATHOMLESS, 131_072.0, MnemosyneStorageTier.FATHOMLESS.getNameStyle()),
    STORAGE_CHEMICAL_GENESIS("mnemosyne_athenaeum_storage_chemical_genesis", Category.STORAGE_TIERED, MnemosyneStorageMedia.CHEMICAL, MnemosyneStorageTier.GENESIS, 0.0, MnemosyneStorageTier.GENESIS.getNameStyle()),

    // Tiered storage: Special catch-all (T1-T7)
    STORAGE_SPECIAL_SAKURA("mnemosyne_athenaeum_storage_special_sakura", Category.STORAGE_TIERED, MnemosyneStorageMedia.SPECIAL, MnemosyneStorageTier.SAKURA, 128.0, MnemosyneStorageTier.SAKURA.getNameStyle()),
    STORAGE_SPECIAL_GLACIAL("mnemosyne_athenaeum_storage_special_glacial", Category.STORAGE_TIERED, MnemosyneStorageMedia.SPECIAL, MnemosyneStorageTier.GLACIAL, 512.0, MnemosyneStorageTier.GLACIAL.getNameStyle()),
    STORAGE_SPECIAL_ASTRAL("mnemosyne_athenaeum_storage_special_astral", Category.STORAGE_TIERED, MnemosyneStorageMedia.SPECIAL, MnemosyneStorageTier.ASTRAL, 2_048.0, MnemosyneStorageTier.ASTRAL.getNameStyle()),
    STORAGE_SPECIAL_MEMORIAL("mnemosyne_athenaeum_storage_special_memorial", Category.STORAGE_TIERED, MnemosyneStorageMedia.SPECIAL, MnemosyneStorageTier.MEMORIAL, 8_192.0, MnemosyneStorageTier.MEMORIAL.getNameStyle()),
    STORAGE_SPECIAL_MIRACLE("mnemosyne_athenaeum_storage_special_miracle", Category.STORAGE_TIERED, MnemosyneStorageMedia.SPECIAL, MnemosyneStorageTier.MIRACLE, 32_768.0, MnemosyneStorageTier.MIRACLE.getNameStyle()),
    STORAGE_SPECIAL_FATHOMLESS("mnemosyne_athenaeum_storage_special_fathomless", Category.STORAGE_TIERED, MnemosyneStorageMedia.SPECIAL, MnemosyneStorageTier.FATHOMLESS, 131_072.0, MnemosyneStorageTier.FATHOMLESS.getNameStyle()),
    STORAGE_SPECIAL_GENESIS("mnemosyne_athenaeum_storage_special_genesis", Category.STORAGE_TIERED, MnemosyneStorageMedia.SPECIAL, MnemosyneStorageTier.GENESIS, 0.0, MnemosyneStorageTier.GENESIS.getNameStyle()),

    // Single-tier special storage units
    STORAGE_UNSTACKABLE("mnemosyne_athenaeum_storage_unstackable", Category.STORAGE_UNSTACKABLE, null, null, 2_048.0, SakuraNameStyle.MNEMOSYNE_SPECIAL),
    STORAGE_BULK("mnemosyne_athenaeum_storage_bulk", Category.STORAGE_BULK, null, null, 1_024.0, SakuraNameStyle.MNEMOSYNE_SPECIAL),
    STORAGE_OVERFLOW("mnemosyne_athenaeum_storage_overflow", Category.STORAGE_OVERFLOW, null, null, 1_024.0, SakuraNameStyle.MNEMOSYNE_SPECIAL),
    STORAGE_OMNIVERSE("mnemosyne_athenaeum_storage_omniverse", Category.STORAGE_OMNIVERSE, null, MnemosyneStorageTier.GENESIS, 0.0, SakuraNameStyle.GENESIS),

    // Themed Infinite Resource Storage Units (9 built-in themes + 1 KubeJS custom unit; installed in 128 Storage Wall slots)
    INFINITE_FLUIDS("mnemosyne_athenaeum_infinite_fluids", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.STORAGE_16K, SakuraInfiniteCellType.ThemeGroup.FLUIDS),
    INFINITE_TERRAIN("mnemosyne_athenaeum_infinite_terrain", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.STORAGE_4K, SakuraInfiniteCellType.ThemeGroup.TERRAIN),
    INFINITE_STONE("mnemosyne_athenaeum_infinite_stone", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.STORAGE_64K, SakuraInfiniteCellType.ThemeGroup.STONE),
    INFINITE_FROST("mnemosyne_athenaeum_infinite_frost", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.GLACIAL, SakuraInfiniteCellType.ThemeGroup.FROST),
    INFINITE_DYE("mnemosyne_athenaeum_infinite_dye", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.SAKURA, SakuraInfiniteCellType.ThemeGroup.DYE),
    INFINITE_SAKURA("mnemosyne_athenaeum_infinite_sakura", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.SAKURA, SakuraInfiniteCellType.ThemeGroup.SAKURA),
    INFINITE_AE2("mnemosyne_athenaeum_infinite_ae2", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.STORAGE_1M, SakuraInfiniteCellType.ThemeGroup.AE2),
    INFINITE_MONUMENT("mnemosyne_athenaeum_infinite_monument", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.FATHOMLESS, SakuraInfiniteCellType.ThemeGroup.MONUMENT),
    INFINITE_ESSENCE("mnemosyne_athenaeum_infinite_essence", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.ASTRAL, SakuraInfiniteCellType.ThemeGroup.ESSENCE),
    INFINITE_CHEMICALS("mnemosyne_athenaeum_infinite_chemicals", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.STORAGE_1M, SakuraInfiniteCellType.ThemeGroup.CHEMICALS),
    INFINITE_CUSTOM("mnemosyne_athenaeum_infinite_custom", Category.STORAGE_INFINITE, null, null, 0.0, SakuraNameStyle.MNEMOSYNE_SPECIAL, SakuraInfiniteCellType.ThemeGroup.CUSTOM),

    STORAGE_EVERYTHING("mnemosyne_athenaeum_storage_everything", Category.STORAGE_EVERYTHING, null, null, 0.0, SakuraNameStyle.MNEMOSYNE_CREATIVE);

    public enum Category {
        BLANK,
        LECTERN,
        WIRELESS,
        IO_PORT,
        ANCHOR,
        APOTHIC,
        CHANNEL,
        CABIN,
        REQUEST,
        QUANTUM_CRAFTER,
        STORAGE_TIERED,
        STORAGE_UNSTACKABLE,
        STORAGE_BULK,
        STORAGE_OVERFLOW,
        STORAGE_OMNIVERSE,
        STORAGE_INFINITE,
        STORAGE_EVERYTHING
    }

    private final String id;
    private final Category category;
    @Nullable
    private final MnemosyneStorageMedia media;
    @Nullable
    private final MnemosyneStorageTier tier;
    private final double idlePowerAePerTick;
    private final SakuraNameStyle nameStyle;
    @Nullable
    private final SakuraInfiniteCellType.ThemeGroup infiniteThemeGroup;
    @Nullable
    private Supplier<? extends Block> blockSupplier;

    MnemosyneUnitKind(
            String id,
            Category category,
            @Nullable MnemosyneStorageMedia media,
            @Nullable MnemosyneStorageTier tier,
            double idlePowerAePerTick,
            SakuraNameStyle nameStyle
    ) {
        this(id, category, media, tier, idlePowerAePerTick, nameStyle, null);
    }

    MnemosyneUnitKind(
            String id,
            Category category,
            @Nullable MnemosyneStorageMedia media,
            @Nullable MnemosyneStorageTier tier,
            double idlePowerAePerTick,
            SakuraNameStyle nameStyle,
            @Nullable SakuraInfiniteCellType.ThemeGroup infiniteThemeGroup
    ) {
        this.id = id;
        this.category = category;
        this.media = media;
        this.tier = tier;
        this.idlePowerAePerTick = idlePowerAePerTick;
        this.nameStyle = nameStyle;
        this.infiniteThemeGroup = infiniteThemeGroup;
    }

    public String getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    @Nullable
    public MnemosyneStorageMedia getMedia() {
        return media;
    }

    @Nullable
    public MnemosyneStorageTier getTier() {
        return tier;
    }

    public double getIdlePowerAePerTick() {
        return idlePowerAePerTick;
    }

    public SakuraNameStyle getNameStyle() {
        return nameStyle;
    }

    public boolean requiresApothic() {
        return this == APOTHIC_ENCHANTING;
    }

    public boolean requiresChemicalMods() {
        return this == INFINITE_CHEMICALS || (media != null && media.requiresChemicalMods());
    }

    public boolean requiresMeRequester() {
        return this == REQUEST;
    }

    public boolean requiresAdvancedAe() {
        return this == QUANTUM_CRAFTER;
    }

    @Nullable
    public SakuraInfiniteCellType.ThemeGroup getInfiniteThemeGroup() {
        return infiniteThemeGroup;
    }

    public boolean isInfiniteUnit() {
        return category == Category.STORAGE_INFINITE;
    }

    public boolean isAvailable() {
        if (requiresApothic()) {
            return ApothicEnchantingBridge.isLoaded();
        }
        if (requiresChemicalMods()) {
            return MnemosyneChemicalHelper.isChemicalStorageAvailable();
        }
        if (requiresMeRequester()) {
            return MeRequesterBridge.isLoaded();
        }
        if (requiresAdvancedAe()) {
            return AdvancedAeBridge.isLoaded();
        }
        return true;
    }

    public boolean isStorageUnit() {
        return switch (category) {
            case STORAGE_TIERED, STORAGE_UNSTACKABLE, STORAGE_BULK,
                    STORAGE_OVERFLOW, STORAGE_OMNIVERSE, STORAGE_INFINITE, STORAGE_EVERYTHING -> true;
            default -> false;
        };
    }

    public boolean supportsBigInteger() {
        return this == STORAGE_OMNIVERSE
                || this == STORAGE_EVERYTHING
                || category == Category.STORAGE_INFINITE
                || (category == Category.STORAGE_TIERED && tier == MnemosyneStorageTier.GENESIS);
    }

    public boolean hasOwnGui() {
        return isStorageUnit()
                || this == CHANNEL
                || this == CABIN
                || this == REQUEST
                || this == QUANTUM_CRAFTER
                || this == IO_PORT
                || this == LECTERN
                || this == WIRELESS;
    }

    public void bindBlock(@Nullable DeferredBlock<? extends Block> block) {
        this.blockSupplier = block;
    }

    public boolean isRegistered() {
        return blockSupplier != null;
    }

    @Nullable
    public Block getBlockOrNull() {
        return blockSupplier != null ? blockSupplier.get() : null;
    }

    public Block getBlock() {
        if (blockSupplier == null) {
            throw new IllegalStateException("MnemosyneUnitKind not registered: " + id);
        }
        return blockSupplier.get();
    }

    @Nullable
    public static MnemosyneUnitKind getTiered(MnemosyneStorageMedia media, MnemosyneStorageTier tier) {
        for (MnemosyneUnitKind kind : values()) {
            if (kind.category == Category.STORAGE_TIERED && kind.media == media && kind.tier == tier) {
                return kind;
            }
        }
        return null;
    }
}
