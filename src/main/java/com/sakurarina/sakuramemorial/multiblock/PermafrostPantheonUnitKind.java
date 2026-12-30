package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * All functional units of the Permafrost Pantheon multiblock (excluding the Controller itself).
 * Ordered strictly for registration, Creative Mode Tab, JEI, and GuideME ordering.
 * Chemical units and Energy Buffer unit have been removed.
 */
public enum PermafrostPantheonUnitKind {
    // Core functional units
    BLANK("permafrost_pantheon_blank_unit", Category.BLANK, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_CASING),
    ITEM_INPUT("permafrost_pantheon_item_input_unit", Category.ITEM_INPUT, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_UNIT),
    ITEM_OUTPUT("permafrost_pantheon_item_output_unit", Category.ITEM_OUTPUT, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_UNIT),
    FLUID_INPUT("permafrost_pantheon_fluid_input_unit", Category.FLUID_INPUT, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_UNIT),
    FLUID_OUTPUT("permafrost_pantheon_fluid_output_unit", Category.FLUID_OUTPUT, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_UNIT),
    PATTERN("permafrost_pantheon_pattern_unit", Category.PATTERN, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_CONTROLLER),
    MODULE("permafrost_pantheon_module_unit", Category.MODULE, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_CONTROLLER),
    CATALYST("permafrost_pantheon_catalyst_unit", Category.CATALYST, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_CONTROLLER),
    UPLOAD("permafrost_pantheon_upload_unit", Category.UPLOAD, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_CONTROLLER),
    LINK("permafrost_pantheon_link_unit", Category.LINK, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_UNIT),
    ANCHOR("permafrost_pantheon_anchor_unit", Category.ANCHOR, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_UNIT),
    LIGHTNING_COLLAPSE_MATRIX("permafrost_pantheon_lightning_collapse_matrix_unit", Category.LIGHTNING_COLLAPSE_MATRIX, PermafrostPantheonTier.NONE, SakuraNameStyle.PERMAFROST_CONTROLLER),
    MULTIPLICATION("permafrost_pantheon_multiplication_unit", Category.MULTIPLICATION, PermafrostPantheonTier.NONE, SakuraNameStyle.FATHOMLESS),

    // Speed units (7 tiers: Sakura ~ Genesis)
    SPEED_SAKURA("permafrost_pantheon_speed_unit_sakura", Category.SPEED, PermafrostPantheonTier.SAKURA, PermafrostPantheonTier.SAKURA.nameStyle()),
    SPEED_GLACIAL("permafrost_pantheon_speed_unit_glacial", Category.SPEED, PermafrostPantheonTier.GLACIAL, PermafrostPantheonTier.GLACIAL.nameStyle()),
    SPEED_ASTRAL("permafrost_pantheon_speed_unit_astral", Category.SPEED, PermafrostPantheonTier.ASTRAL, PermafrostPantheonTier.ASTRAL.nameStyle()),
    SPEED_MEMORIAL("permafrost_pantheon_speed_unit_memorial", Category.SPEED, PermafrostPantheonTier.MEMORIAL, PermafrostPantheonTier.MEMORIAL.nameStyle()),
    SPEED_MIRACLE("permafrost_pantheon_speed_unit_miracle", Category.SPEED, PermafrostPantheonTier.MIRACLE, PermafrostPantheonTier.MIRACLE.nameStyle()),
    SPEED_FATHOMLESS("permafrost_pantheon_speed_unit_fathomless", Category.SPEED, PermafrostPantheonTier.FATHOMLESS, PermafrostPantheonTier.FATHOMLESS.nameStyle()),
    SPEED_GENESIS("permafrost_pantheon_speed_unit_genesis", Category.SPEED, PermafrostPantheonTier.GENESIS, PermafrostPantheonTier.GENESIS.nameStyle()),

    // Parallel units (7 tiers: Sakura ~ Genesis)
    PARALLEL_SAKURA("permafrost_pantheon_parallel_unit_sakura", Category.PARALLEL, PermafrostPantheonTier.SAKURA, PermafrostPantheonTier.SAKURA.nameStyle()),
    PARALLEL_GLACIAL("permafrost_pantheon_parallel_unit_glacial", Category.PARALLEL, PermafrostPantheonTier.GLACIAL, PermafrostPantheonTier.GLACIAL.nameStyle()),
    PARALLEL_ASTRAL("permafrost_pantheon_parallel_unit_astral", Category.PARALLEL, PermafrostPantheonTier.ASTRAL, PermafrostPantheonTier.ASTRAL.nameStyle()),
    PARALLEL_MEMORIAL("permafrost_pantheon_parallel_unit_memorial", Category.PARALLEL, PermafrostPantheonTier.MEMORIAL, PermafrostPantheonTier.MEMORIAL.nameStyle()),
    PARALLEL_MIRACLE("permafrost_pantheon_parallel_unit_miracle", Category.PARALLEL, PermafrostPantheonTier.MIRACLE, PermafrostPantheonTier.MIRACLE.nameStyle()),
    PARALLEL_FATHOMLESS("permafrost_pantheon_parallel_unit_fathomless", Category.PARALLEL, PermafrostPantheonTier.FATHOMLESS, PermafrostPantheonTier.FATHOMLESS.nameStyle()),
    PARALLEL_GENESIS("permafrost_pantheon_parallel_unit_genesis", Category.PARALLEL, PermafrostPantheonTier.GENESIS, PermafrostPantheonTier.GENESIS.nameStyle()),

    // Thread units (7 tiers: Sakura ~ Genesis)
    THREAD_SAKURA("permafrost_pantheon_thread_unit_sakura", Category.THREAD, PermafrostPantheonTier.SAKURA, PermafrostPantheonTier.SAKURA.nameStyle()),
    THREAD_GLACIAL("permafrost_pantheon_thread_unit_glacial", Category.THREAD, PermafrostPantheonTier.GLACIAL, PermafrostPantheonTier.GLACIAL.nameStyle()),
    THREAD_ASTRAL("permafrost_pantheon_thread_unit_astral", Category.THREAD, PermafrostPantheonTier.ASTRAL, PermafrostPantheonTier.ASTRAL.nameStyle()),
    THREAD_MEMORIAL("permafrost_pantheon_thread_unit_memorial", Category.THREAD, PermafrostPantheonTier.MEMORIAL, PermafrostPantheonTier.MEMORIAL.nameStyle()),
    THREAD_MIRACLE("permafrost_pantheon_thread_unit_miracle", Category.THREAD, PermafrostPantheonTier.MIRACLE, PermafrostPantheonTier.MIRACLE.nameStyle()),
    THREAD_FATHOMLESS("permafrost_pantheon_thread_unit_fathomless", Category.THREAD, PermafrostPantheonTier.FATHOMLESS, PermafrostPantheonTier.FATHOMLESS.nameStyle()),
    THREAD_GENESIS("permafrost_pantheon_thread_unit_genesis", Category.THREAD, PermafrostPantheonTier.GENESIS, PermafrostPantheonTier.GENESIS.nameStyle());

    public enum Category {
        BLANK,
        ITEM_INPUT,
        ITEM_OUTPUT,
        FLUID_INPUT,
        FLUID_OUTPUT,
        PATTERN,
        MODULE,
        CATALYST,
        UPLOAD,
        LINK,
        ANCHOR,
        LIGHTNING_COLLAPSE_MATRIX,
        MULTIPLICATION,
        SPEED,
        PARALLEL,
        THREAD
    }

    private final String id;
    private final Category category;
    private final PermafrostPantheonTier tier;
    private final SakuraNameStyle nameStyle;
    @Nullable
    private Supplier<? extends Block> blockSupplier;

    PermafrostPantheonUnitKind(
            String id,
            Category category,
            PermafrostPantheonTier tier,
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

    public PermafrostPantheonTier getTier() {
        return tier;
    }

    public SakuraNameStyle getNameStyle() {
        return nameStyle;
    }

    public boolean isPerformanceUnit() {
        return category == Category.SPEED || category == Category.PARALLEL || category == Category.THREAD;
    }

    public boolean isCoreFunctionalUnit() {
        return isPerformanceUnit() || category == Category.UPLOAD;
    }

    public boolean isAddonFunctionalUnit() {
        return category == Category.LIGHTNING_COLLAPSE_MATRIX || category == Category.MULTIPLICATION;
    }

    public boolean isIoUnit() {
        return category == Category.ITEM_INPUT
                || category == Category.ITEM_OUTPUT
                || category == Category.FLUID_INPUT
                || category == Category.FLUID_OUTPUT;
    }

    public boolean isOwnInventoryGui() {
        return category == Category.PATTERN
                || category == Category.MODULE
                || category == Category.CATALYST
                || category == Category.ITEM_INPUT
                || category == Category.ITEM_OUTPUT;
    }

    public void bindBlock(@Nullable DeferredBlock<? extends Block> block) {
        this.blockSupplier = block;
    }

    @Nullable
    public Block getBlockOrNull() {
        return blockSupplier != null ? blockSupplier.get() : null;
    }

    public boolean isRegistered() {
        return blockSupplier != null;
    }
}
