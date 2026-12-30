package com.sakurarina.sakuramemorial.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SpreadingSnowyDirtBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LightEngine;

/**
 * Lush emerald-mint grass block native to Alice in Wonderland; spreads onto {@link ModBlocks#WONDERLAND_SOIL}.
 */
public class WonderlandGrassBlock extends SpreadingSnowyDirtBlock {

    public WonderlandGrassBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends SpreadingSnowyDirtBlock> codec() {
        return simpleCodec(WonderlandGrassBlock::new);
    }

    private static boolean canBeGrass(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        if (aboveState.is(Blocks.SNOW) && aboveState.getValue(SnowLayerBlock.LAYERS) == 1) {
            return true;
        }
        if (aboveState.getFluidState().getAmount() == 8) {
            return false;
        }
        int lightBlock = LightEngine.getLightBlockInto(
                level, state, pos, aboveState, above, Direction.UP, aboveState.getLightBlock(level, above));
        return lightBlock < level.getMaxLightLevel();
    }

    private static boolean canPropagate(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos above = pos.above();
        return canBeGrass(state, level, pos) && !level.getFluidState(above).is(FluidTags.WATER);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!canBeGrass(state, level, pos)) {
            if (!level.isAreaLoaded(pos, 1)) {
                return;
            }
            level.setBlockAndUpdate(pos, ModBlocks.WONDERLAND_SOIL.get().defaultBlockState());
        } else {
            if (!level.isAreaLoaded(pos, 3)) {
                return;
            }
            if (level.getMaxLocalRawBrightness(pos.above()) >= 9) {
                BlockState spread = this.defaultBlockState();
                for (int i = 0; i < 4; i++) {
                    BlockPos target = pos.offset(
                            random.nextInt(3) - 1,
                            random.nextInt(5) - 3,
                            random.nextInt(3) - 1);
                    if (level.getBlockState(target).is(ModBlocks.WONDERLAND_SOIL.get())
                            && canPropagate(spread, level, target)) {
                        level.setBlockAndUpdate(target, spread.setValue(SNOWY,
                                level.getBlockState(target.above()).is(Blocks.SNOW)));
                    }
                }
            }
        }
    }
}
