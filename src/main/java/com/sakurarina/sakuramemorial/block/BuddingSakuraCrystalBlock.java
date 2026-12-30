package com.sakurarina.sakuramemorial.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Budding Sakura Crystal block mirroring AE2's Budding Certus Quartz mechanics:
 * - On random tick (20% chance), grows or advances a Sakura Crystal Bud/Cluster on a random adjacent face.
 * - Non-flawless variants have a 1/12 chance per growth to decay to the next lower tier (down to Sakura Crystal Block).
 * - Flawless Budding Sakura Crystal never decays.
 */
public class BuddingSakuraCrystalBlock extends AmethystBlock {

    private static final Direction[] DIRECTIONS = Direction.values();

    private final boolean flawless;
    @Nullable
    private final Supplier<? extends Block> degradeTarget;

    public BuddingSakuraCrystalBlock(
            Properties properties,
            boolean flawless,
            @Nullable Supplier<? extends Block> degradeTarget
    ) {
        super(properties);
        this.flawless = flawless;
        this.degradeTarget = degradeTarget;
    }

    public boolean isFlawless() {
        return flawless;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int growthChance = Math.max(1, com.sakurarina.sakuramemorial.config.SakuraServerConfig.getBuddingGrowthChance());
        if (random.nextInt(growthChance) != 0) {
            return;
        }

        Direction dir = DIRECTIONS[random.nextInt(DIRECTIONS.length)];
        BlockPos targetPos = pos.relative(dir);
        BlockState targetState = level.getBlockState(targetPos);

        Block nextBlock = null;
        if (canClusterGrowAtState(targetState)) {
            nextBlock = ModBlocks.SMALL_SAKURA_CRYSTAL_BUD.get();
        } else if (targetState.is(ModBlocks.SMALL_SAKURA_CRYSTAL_BUD.get())
                && targetState.getValue(AmethystClusterBlock.FACING) == dir) {
            nextBlock = ModBlocks.MEDIUM_SAKURA_CRYSTAL_BUD.get();
        } else if (targetState.is(ModBlocks.MEDIUM_SAKURA_CRYSTAL_BUD.get())
                && targetState.getValue(AmethystClusterBlock.FACING) == dir) {
            nextBlock = ModBlocks.LARGE_SAKURA_CRYSTAL_BUD.get();
        } else if (targetState.is(ModBlocks.LARGE_SAKURA_CRYSTAL_BUD.get())
                && targetState.getValue(AmethystClusterBlock.FACING) == dir) {
            nextBlock = ModBlocks.SAKURA_CRYSTAL_CLUSTER.get();
        }

        if (nextBlock != null) {
            BlockState newState = nextBlock.defaultBlockState()
                    .setValue(AmethystClusterBlock.FACING, dir)
                    .setValue(AmethystClusterBlock.WATERLOGGED, targetState.getFluidState().getType() == Fluids.WATER);
            level.setBlockAndUpdate(targetPos, newState);

            int decayChance = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getBuddingDecayChance();
            if (!flawless && degradeTarget != null && decayChance > 0 && random.nextInt(decayChance) == 0) {
                level.setBlockAndUpdate(pos, degradeTarget.get().defaultBlockState());
            }
        }
    }

    public static boolean canClusterGrowAtState(BlockState state) {
        return state.isAir() || (state.is(Blocks.WATER) && state.getFluidState().getAmount() == 8);
    }
}
