package com.sakurarina.sakuramemorial.worldgen.feature;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/**
 * Generates towering, softly luminous Caterpillar Giant Mushrooms (Blue or Pink)
 * with curved stems, broad umbrella caps, and hanging spore lantern gills.
 */
public class WonderlandGiantMushroomFeature extends Feature<WonderlandGiantMushroomFeature.Config> {

    public record Config(boolean pink) implements FeatureConfiguration {
        public static final Codec<Config> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(Codec.BOOL.optionalFieldOf("pink", false).forGetter(Config::pink))
                        .apply(instance, Config::new));
    }

    public WonderlandGiantMushroomFeature(Codec<Config> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();

        BlockState below = level.getBlockState(origin.below());
        if (!below.is(ModBlocks.WONDERLAND_GRASS_BLOCK.get())
                && !below.is(ModBlocks.WONDERLAND_SOIL.get())) {
            return false;
        }
        if (!level.isEmptyBlock(origin)) {
            return false;
        }

        int height = 8 + random.nextInt(7); // 8..14 blocks tall
        int capRadius = 3 + (height >= 11 ? 1 : 0);
        int leanX = random.nextInt(3) - 1;
        int leanZ = random.nextInt(3) - 1;

        BlockState stem = ModBlocks.WONDERLAND_MUSHROOM_STEM.get().defaultBlockState();
        Block capBlock = context.config().pink()
                ? ModBlocks.WONDERLAND_PINK_MUSHROOM_BLOCK.get()
                : ModBlocks.WONDERLAND_BLUE_MUSHROOM_BLOCK.get();
        BlockState cap = capBlock.defaultBlockState();
        BlockState lantern = ModBlocks.WONDERLAND_SPORE_LANTERN.get().defaultBlockState();

        BlockPos topPos = origin;
        for (int y = 0; y < height; y++) {
            int ox = (y > height / 2) ? leanX : 0;
            int oz = (y > height / 2) ? leanZ : 0;
            BlockPos p = origin.offset(ox, y, oz);
            if (level.isEmptyBlock(p) || level.getBlockState(p).canBeReplaced()) {
                this.setBlock(level, p, stem);
                // Thick base skirt for extra fairytale silhouette
                if (y == 0 && height >= 11) {
                    for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                        BlockPos base = origin.offset(d[0], 0, d[1]);
                        if (level.isEmptyBlock(base)) {
                            this.setBlock(level, base, stem);
                        }
                    }
                }
                topPos = p;
            }
        }

        // Broad domed umbrella cap
        for (int dx = -capRadius; dx <= capRadius; dx++) {
            for (int dz = -capRadius; dz <= capRadius; dz++) {
                double dist = Math.hypot(dx, dz);
                if (dist > capRadius + 0.35) {
                    continue;
                }
                int capY;
                if (dist <= 1.2) {
                    capY = 2;
                } else if (dist <= capRadius - 0.8) {
                    capY = 1;
                } else {
                    capY = 0;
                }
                BlockPos capPos = topPos.offset(dx, capY, dz);
                if (level.isEmptyBlock(capPos) || level.getBlockState(capPos).canBeReplaced()) {
                    this.setBlock(level, capPos, cap);
                }
                // Fill thick upper shoulder for rounded bell shape
                if (capY == 2 && dist > 0.1) {
                    BlockPos mid = topPos.offset(dx, 1, dz);
                    if (level.isEmptyBlock(mid)) {
                        this.setBlock(level, mid, cap);
                    }
                }
                // Glowing spore lanterns tucked under the rim
                if (Math.abs(dist - 1.5) < 0.7 && (dx == 0 || dz == 0)) {
                    BlockPos gill = topPos.offset(dx, 0, dz);
                    if (level.isEmptyBlock(gill)) {
                        this.setBlock(level, gill, lantern);
                    }
                }
            }
        }
        return true;
    }
}
