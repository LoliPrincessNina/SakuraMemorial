package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import com.sakurarina.sakuramemorial.compat.mekanism.MnemosyneChemicalHelper;

/**
 * The 4 independent storage media supported by the <b>Mnemosyne Athenaeum</b>.
 */
public enum MnemosyneStorageMedia {
    ITEM("item"),
    FLUID("fluid"),
    CHEMICAL("chemical"),
    SPECIAL("special");

    private final String id;

    MnemosyneStorageMedia(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public boolean requiresChemicalMods() {
        return this == CHEMICAL;
    }

    public boolean isAvailable() {
        return !requiresChemicalMods() || MnemosyneChemicalHelper.isChemicalStorageAvailable();
    }

    /**
     * Classifies an {@link AEKey} into its exact storage medium.
     * {@link #SPECIAL} is the catch-all for every key that is not item, fluid, or chemical.
     */
    public static MnemosyneStorageMedia classify(AEKey key) {
        if (key instanceof AEItemKey) {
            return ITEM;
        }
        if (key instanceof AEFluidKey) {
            return FLUID;
        }
        if (MnemosyneChemicalHelper.isChemicalKey(key)) {
            return CHEMICAL;
        }
        return SPECIAL;
    }

    public boolean accepts(AEKey key) {
        return key != null && classify(key) == this;
    }
}
