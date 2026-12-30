package com.sakurarina.sakuramemorial.compat.kubejs;

import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec;
import net.minecraft.resources.ResourceLocation;

/**
 * Convenience script binding exposed as {@code SakuraKey} in KubeJS 7.2 scripts
 * for constructing AE2 {@link GenericStack} and Mekanism-safe {@link ChemicalStackSpec} values.
 */
public final class SakuraKeyBinding {

    public static final SakuraKeyBinding INSTANCE = new SakuraKeyBinding();

    private SakuraKeyBinding() {
    }

    /** Creates a {@link GenericStack} for one of Sakura Memorial's 9 conceptual aspects. */
    public GenericStack aspect(String aspectName, long amount) {
        return GenericKeyComponent.createAspectStack(aspectName, amount);
    }

    /** Alias for {@link #aspect(String, long)}. */
    public GenericStack memorial(String aspectName, long amount) {
        return GenericKeyComponent.createAspectStack(aspectName, amount);
    }

    /** Creates an AE2 item {@link GenericStack}. */
    public GenericStack item(String itemId, long amount) {
        return GenericKeyComponent.createItemStack(itemId, amount);
    }

    /** Creates an AE2 fluid {@link GenericStack}. */
    public GenericStack fluid(String fluidId, long amount) {
        return GenericKeyComponent.createFluidStack(fluidId, amount);
    }

    /**
     * Creates a Mekanism-free {@link ChemicalStackSpec} for {@code .chemicalInput()} /
     * {@code .chemicalInputs()} / {@code .chemicalOutput()} / {@code .chemicalOutputs()}.
     */
    public ChemicalStackSpec chemical(String chemicalId, long amount) {
        ResourceLocation id = ResourceLocation.tryParse(chemicalId.trim());
        if (id == null) {
            throw new IllegalArgumentException("Invalid chemical ID: " + chemicalId);
        }
        if (amount <= 0L) {
            throw new IllegalArgumentException("Chemical amount must be > 0");
        }
        return new ChemicalStackSpec(id, amount);
    }

    /**
     * Creates an AE2 {@link GenericStack} wrapping a Mekanism chemical ({@code MekanismKey}).
     * Requires both Mekanism and Applied Mekanistics ({@code appmek}) to be loaded at runtime.
     */
    public GenericStack chemicalKey(String chemicalId, long amount) {
        ResourceLocation id = ResourceLocation.tryParse(chemicalId.trim());
        if (id == null) {
            throw new IllegalArgumentException("Invalid chemical ID: " + chemicalId);
        }
        return GenericKeyComponent.createChemicalGenericStack(id, amount);
    }

    /** Parses any shorthand string (e.g. {@code '1000x sakuramemorial:sakura_memorial'}) into a {@link GenericStack}. */
    public GenericStack of(String spec) {
        return GenericKeyComponent.parseString(spec);
    }

    /** Returns {@code true} when Mekanism is installed. */
    public boolean isMekanismLoaded() {
        return PhasorChemicalBridge.isMekanismLoaded();
    }

    /** Returns {@code true} when both Mekanism and Applied Mekanistics ({@code appmek}) are installed. */
    public boolean isAppMekLoaded() {
        return PhasorChemicalBridge.isMekanismLoaded() && PhasorChemicalBridge.isAppMekLoaded();
    }
}
