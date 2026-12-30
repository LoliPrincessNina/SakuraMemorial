package com.sakurarina.sakuramemorial.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Commemorative glowing crown trophy dropped upon legitimately defeating the Queen of Hearts.
 */
public class QueenTrophyBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<QueenTrophyBlock> CODEC = simpleCodec(QueenTrophyBlock::new);

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(3, 0, 3, 13, 2, 13),
            Block.box(4, 2, 4, 12, 5, 12),
            Block.box(5, 5, 5, 11, 9, 11)
    );

    public QueenTrophyBlock() {
        this(BlockBehaviour.Properties.of()
                .mapColor(MapColor.GOLD)
                .strength(2.5F, 12.0F)
                .sound(SoundType.METAL)
                .lightLevel(s -> 12)
                .noOcclusion());
    }

    public QueenTrophyBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        playCrownChime(level, pos);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(
            net.minecraft.world.item.ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hitResult
    ) {
        if (stack.getItem() instanceof net.minecraft.world.item.BlockItem) {
            return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        playCrownChime(level, pos);
        return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void playCrownChime(Level level, BlockPos pos) {
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            sl.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.0F, 1.2F);
            sl.playSound(null, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1.2F, 1.35F);
            sl.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0F, 1.1F);
            sl.sendParticles(ParticleTypes.HEART,
                    pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 4, 0.25, 0.2, 0.25, 0.02);
            sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                    pos.getX() + 0.5, pos.getY() + 0.85, pos.getZ() + 0.5, 8, 0.3, 0.2, 0.3, 0.03);
        }
    }
}
