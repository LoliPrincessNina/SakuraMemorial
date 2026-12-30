package com.sakurarina.sakuramemorial.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * Liquid block for Glacial Aether ({@code sakuramemorial:glacial_aether}).
 * Any entity standing inside continuously accumulates Powder Snow freeze ticks,
 * receiving the vanilla freezing overlay, frost slowness, and freeze damage.
 */
public class GlacialAetherLiquidBlock extends LiquidBlock {

    public GlacialAetherLiquidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);

        // Triggers vanilla Powder Snow freeze accumulation, HUD frost overlay, and periodic freeze damage
        entity.setIsInPowderSnow(true);

        if (level.isClientSide) {
            RandomSource random = level.getRandom();
            boolean moved = entity.xOld != entity.getX() || entity.zOld != entity.getZ();
            if (moved && random.nextBoolean()) {
                int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig.scaleParticleCount(1, random);
                for (int i = 0; i < count; i++) {
                    level.addParticle(
                            ParticleTypes.SNOWFLAKE,
                            entity.getX(),
                            pos.getY() + 1.0,
                            entity.getZ(),
                            Mth.randomBetween(random, -1.0F, 1.0F) * 0.083333336F,
                            0.05F,
                            Mth.randomBetween(random, -1.0F, 1.0F) * 0.083333336F
                    );
                }
            }
        } else if (entity.isOnFire()) {
            entity.clearFire();
        }
    }
}
