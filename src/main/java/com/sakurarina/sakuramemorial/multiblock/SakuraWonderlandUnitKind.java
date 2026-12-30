package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * All functional units of the <b>Sakura Wonderland</b> multiblock (excluding Border Block, Border Barrier, and Core).
 * Ordered strictly for registration, Creative Mode Tab, JEI, and GuideME ordering.
 */
public enum SakuraWonderlandUnitKind {
    BLANK("sakura_wonderland_blank_unit", Category.BLANK, SakuraWonderlandTier.NONE, SakuraNameStyle.WONDERLAND_UNIT),
    PATTERN("sakura_wonderland_pattern_unit", Category.PATTERN, SakuraWonderlandTier.NONE, SakuraNameStyle.WONDERLAND_UNIT),
    UPLOAD("sakura_wonderland_upload_unit", Category.UPLOAD, SakuraWonderlandTier.NONE, SakuraNameStyle.WONDERLAND_UNIT),
    LINK("sakura_wonderland_link_unit", Category.LINK, SakuraWonderlandTier.NONE, SakuraNameStyle.WONDERLAND_UNIT),
    ANCHOR("sakura_wonderland_anchor_unit", Category.ANCHOR, SakuraWonderlandTier.NONE, SakuraNameStyle.WONDERLAND_UNIT),

    // Speed Units (T1 Sakura ~ T7 Genesis)
    SPEED_SAKURA("sakura_wonderland_speed_unit_sakura", Category.SPEED, SakuraWonderlandTier.SAKURA, SakuraWonderlandTier.SAKURA.nameStyle()),
    SPEED_GLACIAL("sakura_wonderland_speed_unit_glacial", Category.SPEED, SakuraWonderlandTier.GLACIAL, SakuraWonderlandTier.GLACIAL.nameStyle()),
    SPEED_ASTRAL("sakura_wonderland_speed_unit_astral", Category.SPEED, SakuraWonderlandTier.ASTRAL, SakuraWonderlandTier.ASTRAL.nameStyle()),
    SPEED_MEMORIAL("sakura_wonderland_speed_unit_memorial", Category.SPEED, SakuraWonderlandTier.MEMORIAL, SakuraWonderlandTier.MEMORIAL.nameStyle()),
    SPEED_MIRACLE("sakura_wonderland_speed_unit_miracle", Category.SPEED, SakuraWonderlandTier.MIRACLE, SakuraWonderlandTier.MIRACLE.nameStyle()),
    SPEED_FATHOMLESS("sakura_wonderland_speed_unit_fathomless", Category.SPEED, SakuraWonderlandTier.FATHOMLESS, SakuraWonderlandTier.FATHOMLESS.nameStyle()),
    SPEED_GENESIS("sakura_wonderland_speed_unit_genesis", Category.SPEED, SakuraWonderlandTier.GENESIS, SakuraWonderlandTier.GENESIS.nameStyle()),

    // Parallel Units (T1 Sakura ~ T7 Genesis)
    PARALLEL_SAKURA("sakura_wonderland_parallel_unit_sakura", Category.PARALLEL, SakuraWonderlandTier.SAKURA, SakuraWonderlandTier.SAKURA.nameStyle()),
    PARALLEL_GLACIAL("sakura_wonderland_parallel_unit_glacial", Category.PARALLEL, SakuraWonderlandTier.GLACIAL, SakuraWonderlandTier.GLACIAL.nameStyle()),
    PARALLEL_ASTRAL("sakura_wonderland_parallel_unit_astral", Category.PARALLEL, SakuraWonderlandTier.ASTRAL, SakuraWonderlandTier.ASTRAL.nameStyle()),
    PARALLEL_MEMORIAL("sakura_wonderland_parallel_unit_memorial", Category.PARALLEL, SakuraWonderlandTier.MEMORIAL, SakuraWonderlandTier.MEMORIAL.nameStyle()),
    PARALLEL_MIRACLE("sakura_wonderland_parallel_unit_miracle", Category.PARALLEL, SakuraWonderlandTier.MIRACLE, SakuraWonderlandTier.MIRACLE.nameStyle()),
    PARALLEL_FATHOMLESS("sakura_wonderland_parallel_unit_fathomless", Category.PARALLEL, SakuraWonderlandTier.FATHOMLESS, SakuraWonderlandTier.FATHOMLESS.nameStyle()),
    PARALLEL_GENESIS("sakura_wonderland_parallel_unit_genesis", Category.PARALLEL, SakuraWonderlandTier.GENESIS, SakuraWonderlandTier.GENESIS.nameStyle()),

    // Thread Units (T1 Sakura ~ T7 Genesis)
    THREAD_SAKURA("sakura_wonderland_thread_unit_sakura", Category.THREAD, SakuraWonderlandTier.SAKURA, SakuraWonderlandTier.SAKURA.nameStyle()),
    THREAD_GLACIAL("sakura_wonderland_thread_unit_glacial", Category.THREAD, SakuraWonderlandTier.GLACIAL, SakuraWonderlandTier.GLACIAL.nameStyle()),
    THREAD_ASTRAL("sakura_wonderland_thread_unit_astral", Category.THREAD, SakuraWonderlandTier.ASTRAL, SakuraWonderlandTier.ASTRAL.nameStyle()),
    THREAD_MEMORIAL("sakura_wonderland_thread_unit_memorial", Category.THREAD, SakuraWonderlandTier.MEMORIAL, SakuraWonderlandTier.MEMORIAL.nameStyle()),
    THREAD_MIRACLE("sakura_wonderland_thread_unit_miracle", Category.THREAD, SakuraWonderlandTier.MIRACLE, SakuraWonderlandTier.MIRACLE.nameStyle()),
    THREAD_FATHOMLESS("sakura_wonderland_thread_unit_fathomless", Category.THREAD, SakuraWonderlandTier.FATHOMLESS, SakuraWonderlandTier.FATHOMLESS.nameStyle()),
    THREAD_GENESIS("sakura_wonderland_thread_unit_genesis", Category.THREAD, SakuraWonderlandTier.GENESIS, SakuraWonderlandTier.GENESIS.nameStyle());

    public enum Category {
        BLANK,
        PATTERN,
        UPLOAD,
        LINK,
        ANCHOR,
        SPEED,
        PARALLEL,
        THREAD
    }

    private final String id;
    private final Category category;
    private final SakuraWonderlandTier tier;
    private final SakuraNameStyle nameStyle;
    @Nullable
    private Supplier<? extends Block> blockSupplier;

    SakuraWonderlandUnitKind(
            String id,
            Category category,
            SakuraWonderlandTier tier,
            SakuraNameStyle nameStyle
    ) {
        this.id = id;
        this.category = category;
        this.tier = tier;
        this.nameStyle = nameStyle;
    }

    public String getId() {
        return id;
    }

    public Category getCategory() {
        return category;
    }

    public SakuraWonderlandTier getTier() {
        return tier;
    }

    public SakuraNameStyle getNameStyle() {
        return nameStyle;
    }

    public boolean hasOwnInventoryGui() {
        return category == Category.PATTERN;
    }

    public void bindBlock(@Nullable DeferredBlock<? extends Block> block) {
        this.blockSupplier = block;
    }

    public Block getBlock() {
        Block block = getBlockOrNull();
        if (block == null) {
            throw new IllegalStateException("SakuraWonderlandUnitKind " + name() + " has not been bound to a block");
        }
        return block;
    }

    @Nullable
    public Block getBlockOrNull() {
        return blockSupplier != null ? blockSupplier.get() : null;
    }

    public boolean isRegistered() {
        return blockSupplier != null;
    }
}
