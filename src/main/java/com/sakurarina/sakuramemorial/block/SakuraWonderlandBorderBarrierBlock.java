package com.sakurarina.sakuramemorial.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/**
 * Completely invisible outer protective boundary barrier of <b>Sakura Wonderland</b>
 * ({@code sakura_wonderland_border_barrier}).
 * <ul>
 *   <li>Renders completely invisible like vanilla Barrier ({@link RenderShape#INVISIBLE}).</li>
 *   <li>Strictly breakable ONLY by a powered Cosmilite Omni-Tool or Creative Mode; immune to explosions &amp; Withers.</li>
 *   <li>When holding the Cosmilite Omni-Tool or Border Barrier, client renders pink-white translucent outline particles
 *       at each barrier block position (see {@code SakuraWonderlandBarrierRenderer}).</li>
 * </ul>
 */
public class SakuraWonderlandBorderBarrierBlock extends SakuraWonderlandBorderBlock {

    public SakuraWonderlandBorderBarrierBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(-1.0F, 3_600_000.0F)
                .noOcclusion()
                .sound(SoundType.GLASS)
                .mapColor(MapColor.NONE)
                .pushReaction(PushReaction.BLOCK)
                .isValidSpawn((state, getter, pos, type) -> false)
                .isRedstoneConductor((state, getter, pos) -> false)
                .isSuffocating((state, getter, pos) -> false)
                .isViewBlocking((state, getter, pos) -> false));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }
}
