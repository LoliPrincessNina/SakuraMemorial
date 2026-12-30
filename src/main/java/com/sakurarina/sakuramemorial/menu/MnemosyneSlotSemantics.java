package com.sakurarina.sakuramemorial.menu;

import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;

/**
 * Custom AE2 {@link SlotSemantic} registrations for the wide <b>Mnemosyne Omniterminal</b>.
 */
public final class MnemosyneSlotSemantics {

    public static final SlotSemantic ARMOR_HELMET = SlotSemantics.register("SAKURA_MNEMOSYNE_HELMET", true, 500);
    public static final SlotSemantic ARMOR_CHEST = SlotSemantics.register("SAKURA_MNEMOSYNE_CHEST", true, 500);
    public static final SlotSemantic ARMOR_LEGS = SlotSemantics.register("SAKURA_MNEMOSYNE_LEGS", true, 500);
    public static final SlotSemantic ARMOR_BOOTS = SlotSemantics.register("SAKURA_MNEMOSYNE_BOOTS", true, 500);
    public static final SlotSemantic OFFHAND = SlotSemantics.register("SAKURA_MNEMOSYNE_OFFHAND", true, 400);
    public static final SlotSemantic SINGULARITY = SlotSemantics.register("SAKURA_MNEMOSYNE_SINGULARITY", false, 300);
    public static final SlotSemantic TRASH = SlotSemantics.register("SAKURA_MNEMOSYNE_TRASH", false, -100);

    public static final SlotSemantic CRAFT_GRID = SlotSemantics.register("SAKURA_MNEMOSYNE_CRAFT_GRID", false, 100);
    public static final SlotSemantic CRAFT_RESULT = SlotSemantics.register("SAKURA_MNEMOSYNE_CRAFT_RESULT", false, 0);

    public static final SlotSemantic PATTERN_BLANK = SlotSemantics.register("SAKURA_MNEMOSYNE_PATTERN_BLANK", false, 200);
    public static final SlotSemantic PATTERN_ENCODED = SlotSemantics.register("SAKURA_MNEMOSYNE_PATTERN_ENCODED", false, 150);

    public static final SlotSemantic CELL_WORKBENCH = SlotSemantics.register("SAKURA_MNEMOSYNE_CELL_WB", false, 200);
    public static final SlotSemantic CELL_UPGRADE = SlotSemantics.register("SAKURA_MNEMOSYNE_CELL_UPG", false, 150);

    public static final SlotSemantic UTIL_IN = SlotSemantics.register("SAKURA_MNEMOSYNE_UTIL_IN", false, 200);
    public static final SlotSemantic UTIL_OUT = SlotSemantics.register("SAKURA_MNEMOSYNE_UTIL_OUT", false, 0);

    private MnemosyneSlotSemantics() {
    }

    public static void init() {
        // Trigger static field initialization cleanly before screens/menus load
    }
}
