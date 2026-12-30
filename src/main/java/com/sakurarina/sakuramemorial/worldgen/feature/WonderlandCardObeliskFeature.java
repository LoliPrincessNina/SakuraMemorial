package com.sakurarina.sakuramemorial.worldgen.feature;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Generates sculptural Looking-Glass Crystal spires &amp; Royal Card-Suit Obelisks
 * across the Chessboard Fields biome.
 */
public class WonderlandCardObeliskFeature extends Feature<NoneFeatureConfiguration> {

    public WonderlandCardObeliskFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        if (!WonderlandFeatureSafety.isClearOfStructures(level, origin, 2, 10)) {
            return false;
        }
        BlockState below = level.getBlockState(origin.below());
        if (!below.is(ModBlocks.IVORY_CHESS_TILE.get())
                && !below.is(ModBlocks.ONYX_CHESS_TILE.get())) {
            return false;
        }
        if (!level.isEmptyBlock(origin)) {
            return false;
        }

        boolean ivoryTheme = random.nextBoolean();
        BlockState pillar = (ivoryTheme ? ModBlocks.IVORY_CHESS_PILLAR : ModBlocks.ONYX_CHESS_PILLAR)
                .get().defaultBlockState();
        Block suitBlock = switch (random.nextInt(4)) {
            case 0 -> ModBlocks.CARD_SUIT_HEART_BLOCK.get();
            case 1 -> ModBlocks.CARD_SUIT_SPADE_BLOCK.get();
            case 2 -> ModBlocks.CARD_SUIT_DIAMOND_BLOCK.get();
            default -> ModBlocks.CARD_SUIT_CLUB_BLOCK.get();
        };

        int height = 4 + random.nextInt(4); // 4..7 blocks tall
        this.setBlock(level, origin, suitBlock.defaultBlockState());
        for (int y = 1; y <= height; y++) {
            BlockPos p = origin.above(y);
            if (!level.isEmptyBlock(p)) {
                break;
            }
            if (y == height) {
                this.setBlock(level, p, ModBlocks.HEART_PALACE_LAMP.get().defaultBlockState());
            } else if (y == height - 1) {
                this.setBlock(level, p, ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get().defaultBlockState());
            } else {
                this.setBlock(level, p, pillar);
            }
        }
        return true;
    }
}
