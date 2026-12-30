package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.event.AliceWonderlandDreamEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Ornate gilded mirror block generated at the Alice in Wonderland arrival point;
 * right-clicking it returns the player smoothly back to their saved real-world bed location.
 * World-generated arrival mirrors have {@code from_structure = true} and are unbreakable.
 */
public class LookingGlassAnchorBlock extends Block {

    public LookingGlassAnchorBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(StructureProtectedBlock.FROM_STRUCTURE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(StructureProtectedBlock.FROM_STRUCTURE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(StructureProtectedBlock.FROM_STRUCTURE, false);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (state.getValue(StructureProtectedBlock.FROM_STRUCTURE)) {
            return 0.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (AliceWonderlandDreamEvents.returnFromWonderland(serverPlayer)) {
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
