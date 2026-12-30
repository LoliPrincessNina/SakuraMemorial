package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * All functional ring units of the <b>Somnium Planisphere</b> multiblock (excluding Casing and Controller).
 * Ordered strictly for registration, Creative Mode Tab, JEI, and GuideME ordering.
 */
public enum SomniumPlanisphereUnitKind {
    BLANK("somnium_planisphere_blank_unit", Category.BLANK, SomniumPlanisphereTier.NONE, SakuraNameStyle.SOMNIUM_CASING),

    // Storage Units (7 tiers: Sakura ~ Genesis)
    STORAGE_SAKURA("somnium_planisphere_storage_unit_sakura", Category.STORAGE, SomniumPlanisphereTier.SAKURA, SomniumPlanisphereTier.SAKURA.nameStyle()),
    STORAGE_GLACIAL("somnium_planisphere_storage_unit_glacial", Category.STORAGE, SomniumPlanisphereTier.GLACIAL, SomniumPlanisphereTier.GLACIAL.nameStyle()),
    STORAGE_ASTRAL("somnium_planisphere_storage_unit_astral", Category.STORAGE, SomniumPlanisphereTier.ASTRAL, SomniumPlanisphereTier.ASTRAL.nameStyle()),
    STORAGE_MEMORIAL("somnium_planisphere_storage_unit_memorial", Category.STORAGE, SomniumPlanisphereTier.MEMORIAL, SomniumPlanisphereTier.MEMORIAL.nameStyle()),
    STORAGE_MIRACLE("somnium_planisphere_storage_unit_miracle", Category.STORAGE, SomniumPlanisphereTier.MIRACLE, SomniumPlanisphereTier.MIRACLE.nameStyle()),
    STORAGE_FATHOMLESS("somnium_planisphere_storage_unit_fathomless", Category.STORAGE, SomniumPlanisphereTier.FATHOMLESS, SomniumPlanisphereTier.FATHOMLESS.nameStyle()),
    STORAGE_GENESIS("somnium_planisphere_storage_unit_genesis", Category.STORAGE, SomniumPlanisphereTier.GENESIS, SomniumPlanisphereTier.GENESIS.nameStyle()),

    // Parallel Units (7 tiers: Sakura ~ Genesis)
    PARALLEL_SAKURA("somnium_planisphere_parallel_unit_sakura", Category.PARALLEL, SomniumPlanisphereTier.SAKURA, SomniumPlanisphereTier.SAKURA.nameStyle()),
    PARALLEL_GLACIAL("somnium_planisphere_parallel_unit_glacial", Category.PARALLEL, SomniumPlanisphereTier.GLACIAL, SomniumPlanisphereTier.GLACIAL.nameStyle()),
    PARALLEL_ASTRAL("somnium_planisphere_parallel_unit_astral", Category.PARALLEL, SomniumPlanisphereTier.ASTRAL, SomniumPlanisphereTier.ASTRAL.nameStyle()),
    PARALLEL_MEMORIAL("somnium_planisphere_parallel_unit_memorial", Category.PARALLEL, SomniumPlanisphereTier.MEMORIAL, SomniumPlanisphereTier.MEMORIAL.nameStyle()),
    PARALLEL_MIRACLE("somnium_planisphere_parallel_unit_miracle", Category.PARALLEL, SomniumPlanisphereTier.MIRACLE, SomniumPlanisphereTier.MIRACLE.nameStyle()),
    PARALLEL_FATHOMLESS("somnium_planisphere_parallel_unit_fathomless", Category.PARALLEL, SomniumPlanisphereTier.FATHOMLESS, SomniumPlanisphereTier.FATHOMLESS.nameStyle()),
    PARALLEL_GENESIS("somnium_planisphere_parallel_unit_genesis", Category.PARALLEL, SomniumPlanisphereTier.GENESIS, SomniumPlanisphereTier.GENESIS.nameStyle()),

    // Thread Unit (single tier: unlocks unlimited concurrent crafting jobs)
    THREAD("somnium_planisphere_thread_unit", Category.THREAD, SomniumPlanisphereTier.FATHOMLESS, SakuraNameStyle.SOMNIUM_THREAD_UNIT),
    LINK("somnium_planisphere_link_unit", Category.LINK, SomniumPlanisphereTier.NONE, SakuraNameStyle.SOMNIUM_UNIT),
    ANCHOR("somnium_planisphere_anchor_unit", Category.ANCHOR, SomniumPlanisphereTier.NONE, SakuraNameStyle.SOMNIUM_UNIT),
    IGNORE_COMPONENT("somnium_planisphere_ignore_component_unit", Category.IGNORE_COMPONENT, SomniumPlanisphereTier.NONE, SakuraNameStyle.SOMNIUM_UNIT);

    public enum Category {
        BLANK,
        STORAGE,
        PARALLEL,
        THREAD,
        LINK,
        ANCHOR,
        IGNORE_COMPONENT
    }

    private final String id;
    private final Category category;
    private final SomniumPlanisphereTier tier;
    private final SakuraNameStyle nameStyle;
    @Nullable
    private Supplier<? extends Block> blockSupplier;

    SomniumPlanisphereUnitKind(
            String id,
            Category category,
            SomniumPlanisphereTier tier,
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

    public SomniumPlanisphereTier getTier() {
        return tier;
    }

    public SakuraNameStyle getNameStyle() {
        return nameStyle;
    }

    public void bindBlock(@Nullable DeferredBlock<? extends Block> block) {
        this.blockSupplier = block;
    }

    public Block getBlock() {
        Block block = getBlockOrNull();
        if (block == null) {
            throw new IllegalStateException("SomniumPlanisphereUnitKind " + name() + " has not been bound to a block");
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
