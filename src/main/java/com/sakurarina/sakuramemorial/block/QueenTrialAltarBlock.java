package com.sakurarina.sakuramemorial.block;

import com.mojang.serialization.MapCodec;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Unbreakable royal trial altar inside the Queen of Hearts' Castle.
 * Right-click twice within 10 seconds with a {@code Queen of Hearts Summon Seal}
 * to repair the Castle structure (preserving already-looted empty chests) and summon the Queen.
 */
public class QueenTrialAltarBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<QueenTrialAltarBlock> CODEC = simpleCodec(p -> new QueenTrialAltarBlock());

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1, 0, 1, 15, 4, 15),
            Block.box(3, 4, 3, 13, 12, 13),
            Block.box(1, 12, 1, 15, 16, 15)
    );

    public QueenTrialAltarBlock() {
        super(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK)
                .lightLevel(s -> 13)
                .noOcclusion());
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.SOUTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult
    ) {
        if (!stack.is(ModItems.QUEEN_SUMMON_SEAL.get())) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }
        if (level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            WonderlandCastleSavedData.handleAltarInteraction(sl, sp, pos, stack);
        }
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (!level.isClientSide && player instanceof ServerPlayer sp) {
            sp.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.altar_need_seal")
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
