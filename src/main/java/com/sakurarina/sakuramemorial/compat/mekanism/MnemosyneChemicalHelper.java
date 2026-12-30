package com.sakurarina.sakuramemorial.compat.mekanism;

import appeng.api.stacks.AEKey;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * Zero-dependency helper for classifying Mekanism / Applied Mekanistics chemical {@link AEKey}s
 * and gating chemical storage unit registration behind both {@code mekanism} and {@code appmek}.
 */
public final class MnemosyneChemicalHelper {

    public static final String MEKANISM_MOD_ID = "mekanism";
    public static final String APPMEK_MOD_ID = "appmek";

    private MnemosyneChemicalHelper() {
    }

    public static boolean isChemicalStorageAvailable() {
        ModList list = ModList.get();
        return list.isLoaded(MEKANISM_MOD_ID) && list.isLoaded(APPMEK_MOD_ID);
    }

    /**
     * Detects chemical AEKeys without loading any Mekanism or Applied Mekanistics classes.
     */
    public static boolean isChemicalKey(@Nullable AEKey key) {
        if (key == null || key.getType() == null || key.getType().getId() == null) {
            return false;
        }
        String ns = key.getType().getId().getNamespace().toLowerCase(Locale.ROOT);
        String path = key.getType().getId().getPath().toLowerCase(Locale.ROOT);
        return APPMEK_MOD_ID.equals(ns)
                || MEKANISM_MOD_ID.equals(ns)
                || path.contains("chemical")
                || path.equals("gas")
                || path.equals("infuse_type")
                || path.equals("pigment")
                || path.equals("slurry");
    }
}
