package com.loliprincessnina.sakuramemorial.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * Liquid block for molten / magma fluids ({@code magma}, {@code molten_sakura},
 * {@code molten_astral}, {@code molten_sakura_memorial}).
 * <p>
 * Applies vanilla lava fire and damage exclusively to non-fire-immune {@link LivingEntity}s,
 * leaving {@code ItemEntity} drops, XP orbs, and other non-living entities unharmed.
 */
public class MoltenLiquidBlock extends LiquidBlock {

    public MoltenLiquidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (entity instanceof LivingEntity && !entity.fireImmune()) {
            entity.lavaHurt();
        }
    }
}
