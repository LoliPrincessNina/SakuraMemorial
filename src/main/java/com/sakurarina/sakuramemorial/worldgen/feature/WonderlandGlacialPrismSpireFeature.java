package com.sakurarina.sakuramemorial.worldgen.feature;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Generates a natural Glacial Prism Spire emerging from a watertight sunken
 * {@code glacial_aether} frost basin inside Alice in Wonderland.
 */
public class WonderlandGlacialPrismSpireFeature extends Feature<NoneFeatureConfiguration> {

    public WonderlandGlacialPrismSpireFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        if (!WonderlandFeatureSafety.canPlaceNaturalFeature(level, origin, 3, 8)) {
            return false;
        }

        BlockState prism = ModBlocks.GLACIAL_PRISM_BLOCK.get().defaultBlockState();
        BlockState chiseled = ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK.get().defaultBlockState();
        BlockState pillar = ModBlocks.GLACIAL_PRISM_PILLAR.get().defaultBlockState();
        BlockState litLamp = ModBlocks.GLACIAL_PRISM_LAMP.get().defaultBlockState()
                .setValue(RedstoneLampBlock.LIT, true);
        BlockState aether = ModFluids.GLACIAL_AETHER.block().get().defaultBlockState();

        // Sunken watertight frost basin (fluid strictly enclosed on bottom & all 4 sides)
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 <= 6) {
                    this.setBlock(level, origin.offset(dx, -2, dz), chiseled);
                }
                if (d2 >= 1 && d2 <= 2) {
                    this.setBlock(level, origin.offset(dx, -1, dz), aether);
                } else if (d2 <= 8) {
                    this.setBlock(level, origin.offset(dx, -1, dz), ((dx + dz) & 1) == 0 ? prism : chiseled);
                }
            }
        }

        // Central tall Glacial Prism spire
        int height = 5 + random.nextInt(3);
        this.setBlock(level, origin.offset(0, -1, 0), chiseled);
        for (int y = 0; y <= height; y++) {
            this.setBlock(level, origin.offset(0, y, 0), (y == 0 || y == height) ? prism : pillar);
        }
        this.setBlock(level, origin.offset(0, height + 1, 0), litLamp);

        // Two smaller asymmetric frost prism shards anchored on the solid outer rim
        int[][] shards = random.nextBoolean()
                ? new int[][]{{-2, 0}, {2, -1}}
                : new int[][]{{0, -2}, {-1, 2}};
        for (int[] s : shards) {
            int sh = 2 + random.nextInt(2);
            for (int y = 0; y < sh; y++) {
                this.setBlock(level, origin.offset(s[0], y, s[1]), y == sh - 1 ? prism : pillar);
            }
        }
        return true;
    }
}
