package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.AstralPedestalBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Astral Pedestal (星空展示台):
 * <ul>
 *   <li>Single-block non-full display pedestal with starry base & translucent Memorial Riuri tray.</li>
 *   <li>Right-click with item: inserts 1 item when empty.</li>
 *   <li>Empty-hand right-click: retrieves the stored item.</li>
 *   <li>Sneak + Empty-hand right-click: toggles rotation on/off.</li>
 *   <li>Redstone comparator: outputs 15 when holding an item, 0 when empty.</li>
 * </ul>
 */
public class AstralPedestalBlock extends Block implements EntityBlock {

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
            Block.box(4.0, 3.0, 4.0, 12.0, 4.0, 12.0),
            Block.box(5.0, 4.0, 5.0, 11.0, 10.0, 11.0),
            Block.box(3.0, 10.0, 3.0, 13.0, 12.0, 13.0),
            Block.box(2.0, 12.0, 2.0, 14.0, 14.25, 14.0)
    );

    public AstralPedestalBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (!(level.getBlockEntity(pos) instanceof AstralPedestalBlockEntity be)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (player.isShiftKeyDown()) {
            if (stack.isEmpty() && hand == InteractionHand.MAIN_HAND) {
                toggleRotationWithFeedback(level, pos, player, be);
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!stack.isEmpty()) {
            if (be.isEmpty()) {
                if (!level.isClientSide) {
                    be.setDisplayedItem(stack.copyWithCount(1));
                    stack.consume(1, player);
                    level.playSound(null, pos, SoundEvents.END_PORTAL_FRAME_FILL, SoundSource.BLOCKS, 0.7F, 1.25F);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            return ItemInteractionResult.CONSUME;
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (!(level.getBlockEntity(pos) instanceof AstralPedestalBlockEntity be)) {
            return InteractionResult.PASS;
        }

        if (player.isShiftKeyDown()) {
            toggleRotationWithFeedback(level, pos, player, be);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!be.isEmpty()) {
            if (!level.isClientSide) {
                ItemStack removed = be.removeDisplayedItem();
                if (player.getMainHandItem().isEmpty()) {
                    player.setItemInHand(InteractionHand.MAIN_HAND, removed);
                } else if (!player.getInventory().add(removed)) {
                    player.drop(removed, false);
                }
                level.playSound(null, pos, SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5F, 1.1F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    public static void toggleRotationWithFeedback(Level level, BlockPos pos, Player player, AstralPedestalBlockEntity be) {
        if (!level.isClientSide) {
            boolean nowRotating = be.toggleRotating();
            player.displayClientMessage(
                    Component.translatable(nowRotating
                                    ? "message.sakuramemorial.astral_pedestal.rotation_on"
                                    : "message.sakuramemorial.astral_pedestal.rotation_off")
                            .withStyle(nowRotating ? ChatFormatting.AQUA : ChatFormatting.YELLOW),
                    true
            );
            level.playSound(null, pos,
                    com.sakurarina.sakuramemorial.sound.ModSounds.MACHINE_INTERACT.get(), SoundSource.BLOCKS, 0.85F, nowRotating ? 1.08F : 0.92F);
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof AstralPedestalBlockEntity be && !be.isEmpty()) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), be.getDisplayedItem().copy());
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof AstralPedestalBlockEntity be) {
            return be.isEmpty() ? 0 : 15;
        }
        return 0;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AstralPedestalBlockEntity(pos, state);
    }
}
