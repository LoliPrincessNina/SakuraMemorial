package com.sakurarina.sakuramemorial.util;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData;
import com.sakurarina.sakuramemorial.worlddata.WonderlandKeyholeVaultSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Shared block-protection policy for {@code CosmiliteOmniTool}, {@code MemorialStaff},
 * and {@code Dreamwand}.
 * <p>
 * <b>Important</b>: {@code sakuramemorial:sakura_wonderland_border_barrier} is a player-crafted
 * multiblock component whose SOLE mining tool is {@code CosmiliteOmniTool}, so
 * {@link #isUnbreakableForOmniTool} MUST return {@code false} for it!
 */
public final class UnbreakableBlockHelper {

    private UnbreakableBlockHelper() {
    }

    public static boolean isTrulyUnbreakableVanilla(BlockState state) {
        return state.is(Blocks.BEDROCK)
                || state.is(Blocks.BARRIER)
                || state.is(Blocks.COMMAND_BLOCK)
                || state.is(Blocks.CHAIN_COMMAND_BLOCK)
                || state.is(Blocks.REPEATING_COMMAND_BLOCK)
                || state.is(Blocks.END_PORTAL)
                || state.is(Blocks.END_PORTAL_FRAME)
                || state.is(Blocks.END_GATEWAY)
                || state.is(Blocks.NETHER_PORTAL)
                || state.is(Blocks.STRUCTURE_BLOCK)
                || state.is(Blocks.JIGSAW)
                || state.is(Blocks.LIGHT);
    }

    public static boolean isAlwaysUnbreakableModBlock(BlockState state) {
        return state.is(ModBlocks.QUEEN_TRIAL_ALTAR.get())
                || state.is(ModBlocks.CHESS_PROMOTION_PEDESTAL.get());
    }

    public static boolean isInProtectedRegion(Level level, BlockPos pos) {
        if (level instanceof ServerLevel sl) {
            if (WonderlandCastleSavedData.isInActiveProhibitionCastle(sl, pos)) {
                return true;
            }
            if (WonderlandKeyholeVaultSavedData.isInLockedVault(sl, pos)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether {@code CosmiliteOmniTool} is strictly forbidden from breaking the block at {@code pos}.
     * Always returns {@code false} for {@code sakura_wonderland_border_barrier} (which requires the Omni-Tool).
     */
    public static boolean isUnbreakableForOmniTool(Level level, BlockPos pos, BlockState state) {
        if (state.is(ModBlocks.SAKURA_WONDERLAND_BORDER_BARRIER.get())) {
            return false;
        }
        if (isTrulyUnbreakableVanilla(state) || isAlwaysUnbreakableModBlock(state)) {
            return true;
        }
        if ((state.is(ModBlocks.LOOKING_GLASS_ANCHOR.get()) || state.is(ModBlocks.WONDERLAND_KEYHOLE_DOOR.get()))
                && StructureProtectedBlock.isFromStructure(state)) {
            return true;
        }
        return isInProtectedRegion(level, pos);
    }

    /**
     * Checks whether {@code MemorialStaff} / {@code Dreamwand} are strictly forbidden from harvesting or overwriting
     * the block at {@code pos}. Includes {@code sakura_wonderland_border_barrier}.
     */
    public static boolean isProtectedFromStaffAndWand(Level level, BlockPos pos, BlockState state) {
        if (state.is(ModBlocks.SAKURA_WONDERLAND_BORDER_BARRIER.get())) {
            return true;
        }
        if (isAlwaysUnbreakableModBlock(state) || StructureProtectedBlock.isFromStructure(state)) {
            return true;
        }
        return isInProtectedRegion(level, pos);
    }
}
