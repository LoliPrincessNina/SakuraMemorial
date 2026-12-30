package com.sakurarina.sakuramemorial.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Radiant crystal chandelier suspended beneath the center of the <b>Mnemosyne Athenaeum</b> dome.
 */
public class MnemosyneChandelierBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

    public MnemosyneChandelierBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(2.0F, 60.0F)
                .noOcclusion()
                .sound(SoundType.AMETHYST)
                .lightLevel(state -> 15)
                .mapColor(MapColor.SNOW)
                .hasPostProcess((s, g, p) -> true)
                .emissiveRendering((s, g, p) -> true));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
