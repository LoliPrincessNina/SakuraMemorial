package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

/**
 * Small luminous Wonderland mushroom plant block supporting bone meal growth into giant
 * blue/pink Caterpillar mushrooms and Chrono Watch acceleration.
 */
public class WonderlandMushroomPlantBlock extends BushBlock implements BonemealableBlock {

    public static final MapCodec<WonderlandMushroomPlantBlock> CODEC =
            simpleCodec(WonderlandMushroomPlantBlock::new);

    public WonderlandMushroomPlantBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.isSolidRender(level, pos);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return random.nextFloat() < 0.4F;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        ResourceKey<ConfiguredFeature<?, ?>> key = state.is(ModBlocks.WONDERLAND_PINK_MUSHROOM.get())
                ? ModWorldgen.WONDERLAND_PINK_GIANT_MUSHROOM
                : ModWorldgen.WONDERLAND_BLUE_GIANT_MUSHROOM;
        var holderOpt = level.registryAccess()
                .registryOrThrow(Registries.CONFIGURED_FEATURE)
                .getHolder(key);
        if (holderOpt.isEmpty()) {
            return;
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 4);
        if (!holderOpt.get().value().place(level, level.getChunkSource().getGenerator(), random, pos)) {
            level.setBlock(pos, state, 3);
        }
    }
}
