package com.sakurarina.sakuramemorial.worldgen.feature;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Generates a natural Dreamwell Spring filled with {@code liquid_memory}, framed by watertight
 * Sakura Pearl masonry, corner lamps, and a central Looking-Glass crystal fountain.
 */
public class WonderlandLiquidMemorySpringFeature extends Feature<NoneFeatureConfiguration> {

    public WonderlandLiquidMemorySpringFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();

        if (!WonderlandFeatureSafety.canPlaceNaturalFeature(level, origin, 3, 4)) {
            return false;
        }

        BlockState pearl = ModBlocks.SAKURA_PEARL_BLOCK.get().defaultBlockState();
        BlockState chiseled = ModBlocks.CHISELED_SAKURA_PEARL_BLOCK.get().defaultBlockState();
        BlockState tiles = ModBlocks.SAKURA_PEARL_TILES.get().defaultBlockState();
        BlockState pillar = ModBlocks.SAKURA_PEARL_PILLAR.get().defaultBlockState();
        BlockState slabBot = ModBlocks.SAKURA_PEARL_SLAB.get().defaultBlockState()
                .setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState lgCrystal = ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get().defaultBlockState();
        BlockState lamp = ModBlocks.HEART_PALACE_LAMP.get().defaultBlockState();
        BlockState clusterUp = ModBlocks.SAKURA_CRYSTAL_CLUSTER.get().defaultBlockState()
                .setValue(AmethystClusterBlock.FACING, Direction.UP);
        BlockState liquidMemory = ModFluids.LIQUID_MEMORY.block().get().defaultBlockState();

        // Sunken watertight Dreamwell basin
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 <= 8) {
                    this.setBlock(level, origin.offset(dx, -2, dz), d2 <= 2 ? lgCrystal : tiles);
                }
                if (d2 >= 1 && d2 <= 2) {
                    this.setBlock(level, origin.offset(dx, -1, dz), liquidMemory);
                } else if (d2 <= 8) {
                    this.setBlock(level, origin.offset(dx, -1, dz), ((dx + dz) & 1) == 0 ? pearl : chiseled);
                }
            }
        }

        // Low outer rim slabs & 4 corner lamp posts
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                if (ax == 2 && az == 2) {
                    this.setBlock(level, origin.offset(dx, 0, dz), pillar);
                    this.setBlock(level, origin.offset(dx, 1, dz), pillar);
                    this.setBlock(level, origin.offset(dx, 2, dz), lamp);
                } else if ((ax == 2 && az <= 1) || (az == 2 && ax <= 1)) {
                    this.setBlock(level, origin.offset(dx, 0, dz), slabBot);
                }
            }
        }

        // Central glowing crystal fountain spire
        this.setBlock(level, origin.offset(0, -1, 0), lgCrystal);
        this.setBlock(level, origin.offset(0, 0, 0), lgCrystal);
        this.setBlock(level, origin.offset(0, 1, 0), lgCrystal);
        this.setBlock(level, origin.offset(0, 2, 0), clusterUp);
        return true;
    }
}
