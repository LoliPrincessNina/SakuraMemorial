package com.sakurarina.sakuramemorial.block.entity;

import com.sakurarina.sakuramemorial.block.SakuraMonolithBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/**
 * Lightweight client-ticked BlockEntity attached strictly to the {@code UPPER} segment of a
 * {@link SakuraMonolithBlock}. Has zero server-side tick overhead while reliably emitting rich
 * ambient particles across an 8-, 16-, or 32-block radius whenever powered at its base.
 */
public class SakuraMonolithBlockEntity extends BlockEntity {

    private static final DustParticleOptions SAKURA_GLOW_DUST =
            new DustParticleOptions(new Vector3f(1.0F, 0.62F, 0.84F), 0.9F);
    private static final DustParticleOptions FROST_ICE_DUST =
            new DustParticleOptions(new Vector3f(0.68F, 0.94F, 1.0F), 0.95F);
    private static final DustParticleOptions STARDUST_GOLD =
            new DustParticleOptions(new Vector3f(1.0F, 0.86F, 0.38F), 0.85F);
    private static final DustParticleOptions STARDUST_CYAN =
            new DustParticleOptions(new Vector3f(0.48F, 0.82F, 1.0F), 0.85F);

    public SakuraMonolithBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.SAKURA_MONOLITH.get(), pos, blockState);
    }

    public static void clientTick(Level level, BlockPos upperPos, BlockState state, SakuraMonolithBlockEntity be) {
        if (!(state.getBlock() instanceof SakuraMonolithBlock monolithBlock)) {
            return;
        }
        if (!state.getValue(SakuraMonolithBlock.POWERED)) {
            return;
        }

        RandomSource rand = level.random;
        int radius = SakuraMonolithBlock.radiusFromStage(state.getValue(SakuraMonolithBlock.RADIUS_STAGE));
        SakuraMonolithBlock.MonolithType type = monolithBlock.getMonolithType();

        // Scale ambient particle density gently with area radius (8 -> 3/t, 16 -> 7/t, 32 -> 16/t)
        int baseCount = switch (radius) {
            case 16 -> 7;
            case 32 -> 16;
            default -> 3;
        };
        if (com.sakurarina.sakuramemorial.config.SakuraClientConfig.getParticleDensityMultiplier() <= 0.0) {
            return;
        }
        int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig.scaleParticleCount(baseCount, rand);

        double cx = upperPos.getX() + 0.5;
        double cy = upperPos.getY() + 0.8;
        double cz = upperPos.getZ() + 0.5;
        double verticalSpan = Math.min(20.0, 5.0 + radius * 0.45);

        // 1. Apex core aura particle
        if (rand.nextInt(3) == 0
                && com.sakurarina.sakuramemorial.config.SakuraClientConfig.scaleParticleCount(1, rand) > 0) {
            double ax = cx + (rand.nextDouble() - 0.5) * 0.75;
            double ay = cy + (rand.nextDouble() - 0.3) * 0.65;
            double az = cz + (rand.nextDouble() - 0.5) * 0.75;
            switch (type) {
                case SAKURA -> level.addParticle(SAKURA_GLOW_DUST, ax, ay, az, 0.0, 0.02, 0.0);
                case FROST -> level.addParticle(ParticleTypes.SNOWFLAKE, ax, ay, az,
                        (rand.nextDouble() - 0.5) * 0.02, -0.02, (rand.nextDouble() - 0.5) * 0.02);
                case STARDUST -> level.addParticle(ParticleTypes.END_ROD, ax, ay, az,
                        (rand.nextDouble() - 0.5) * 0.015, 0.02, (rand.nextDouble() - 0.5) * 0.015);
            }
        }

        // 2. Wide-area atmospheric particles within circular radius
        for (int i = 0; i < count; i++) {
            double angle = rand.nextDouble() * (Math.PI * 2.0);
            double dist = Math.sqrt(rand.nextDouble()) * radius;
            double px = cx + Math.cos(angle) * dist;
            double pz = cz + Math.sin(angle) * dist;

            switch (type) {
                case SAKURA -> {
                    double py = (upperPos.getY() - 1.5) + rand.nextDouble() * verticalSpan;
                    level.addParticle(ParticleTypes.CHERRY_LEAVES, px, py, pz, 0.0, 0.0, 0.0);
                }
                case FROST -> {
                    double py = (upperPos.getY() - 1.0) + rand.nextDouble() * verticalSpan;
                    if (rand.nextInt(4) == 0) {
                        level.addParticle(FROST_ICE_DUST, px, py, pz, 0.0, -0.03, 0.0);
                    } else {
                        level.addParticle(
                                ParticleTypes.SNOWFLAKE,
                                px, py, pz,
                                (rand.nextDouble() - 0.5) * 0.025,
                                -0.035 - rand.nextDouble() * 0.02,
                                (rand.nextDouble() - 0.5) * 0.025
                        );
                    }
                }
                case STARDUST -> {
                    double py = (upperPos.getY() - 2.0) + rand.nextDouble() * verticalSpan;
                    int roll = rand.nextInt(5);
                    if (roll < 2) {
                        level.addParticle(
                                ParticleTypes.END_ROD,
                                px, py, pz,
                                (rand.nextDouble() - 0.5) * 0.02,
                                0.01 + rand.nextDouble() * 0.025,
                                (rand.nextDouble() - 0.5) * 0.02
                        );
                    } else if (roll < 4) {
                        level.addParticle(STARDUST_GOLD, px, py, pz, 0.0, 0.015, 0.0);
                    } else {
                        level.addParticle(STARDUST_CYAN, px, py, pz, 0.0, 0.015, 0.0);
                    }
                }
            }
        }
    }
}
