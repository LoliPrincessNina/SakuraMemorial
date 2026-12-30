package com.sakurarina.sakuramemorial.worldgen.feature;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Generates manicured Queen's Rose Garden hedge parterres filled with white,
 * half-painted, and red heart roses with ivory chess border accents.
 */
public class WonderlandRoseParterreFeature extends Feature<NoneFeatureConfiguration> {

    public WonderlandRoseParterreFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        int half = 2 + random.nextInt(2); // 5×5 or 7×7 manicured parterre
        if (!WonderlandFeatureSafety.canPlaceNaturalFeature(level, origin, half, 4)) {
            return false;
        }
        BlockState hedge = ModBlocks.ROYAL_HEDGE.get().defaultBlockState();
        BlockState ivory = ModBlocks.IVORY_CHESS_TILE.get().defaultBlockState();
        BlockState whiteRose = ModBlocks.WONDERLAND_WHITE_ROSE.get().defaultBlockState();
        BlockState paintedRose = ModBlocks.WONDERLAND_PAINTED_ROSE.get().defaultBlockState();
        BlockState redRose = ModBlocks.WONDERLAND_RED_ROSE.get().defaultBlockState();

        for (int dx = -half; dx <= half; dx++) {
            for (int dz = -half; dz <= half; dz++) {
                boolean borderX = Math.abs(dx) == half;
                boolean borderZ = Math.abs(dz) == half;
                boolean corner = borderX && borderZ;
                boolean gate = (dx == 0 && borderZ) || (dz == 0 && borderX);
                BlockPos p = origin.offset(dx, 0, dz);

                if (corner) {
                    this.setBlock(level, p, ivory);
                    this.setBlock(level, p.above(), hedge);
                    if (half >= 3) {
                        this.setBlock(level, p.above(2), ModBlocks.HEART_PALACE_LAMP.get().defaultBlockState());
                    }
                } else if (borderX || borderZ) {
                    if (gate) {
                        this.setBlock(level, p.below(), ivory);
                    } else {
                        this.setBlock(level, p, hedge);
                    }
                } else if (dx == 0 && dz == 0) {
                    this.setBlock(level, p, ivory);
                    this.setBlock(level, p.above(), ModBlocks.WONDERLAND_RED_ROSE.get().defaultBlockState());
                } else {
                    float roll = random.nextFloat();
                    BlockState rose = roll < 0.34F ? whiteRose : (roll < 0.68F ? paintedRose : redRose);
                    if (level.isEmptyBlock(p)) {
                        this.setBlock(level, p, rose);
                    }
                }
            }
        }
        return true;
    }
}
