package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Non-energy functional wall unit types for the Astral Convergence Spire.
 * {@link #DOWNLOAD} is ordered strictly before {@link #UPLOAD}.
 */
public enum AstralSpireUnitKind {
    BLANK("astral_convergence_spire_blank_unit", SakuraNameStyle.ASTRAL_SPIRE_CASING, false),
    COOLANT("astral_convergence_spire_coolant_unit", SakuraNameStyle.STELLAR_PERMAFROST, false),
    SOLID_FUEL("astral_convergence_spire_solid_fuel_unit", SakuraNameStyle.ASTRAL_SPIRE_UNIT, false),
    FLUID_FUEL("astral_convergence_spire_fluid_fuel_unit", SakuraNameStyle.ASTRAL_SPIRE_UNIT, false),
    CHEMICAL_FUEL("astral_convergence_spire_chemical_fuel_unit", SakuraNameStyle.ASTRAL_SPIRE_UNIT, true),
    DOWNLOAD("astral_convergence_spire_download_unit", SakuraNameStyle.ASTRAL_SPIRE_UNIT, false),
    UPLOAD("astral_convergence_spire_upload_unit", SakuraNameStyle.ASTRAL_SPIRE_UNIT, false),
    LINK("astral_convergence_spire_link_unit", SakuraNameStyle.ASTRAL_SPIRE_UNIT, false),
    ANCHOR("astral_convergence_spire_anchor_unit", SakuraNameStyle.ASTRAL_SPIRE_UNIT, false);

    private final String id;
    private final SakuraNameStyle nameStyle;
    private final boolean requiresMekanism;
    @Nullable
    private Supplier<? extends Block> blockSupplier;

    AstralSpireUnitKind(String id, SakuraNameStyle nameStyle, boolean requiresMekanism) {
        this.id = id;
        this.nameStyle = nameStyle;
        this.requiresMekanism = requiresMekanism;
    }

    public String getId() {
        return id;
    }

    public SakuraNameStyle getNameStyle() {
        return nameStyle;
    }

    public boolean requiresMekanism() {
        return requiresMekanism;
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
