package com.sakurarina.sakuramemorial.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Miniature gilded Wonderland Keyhole Door protecting secret 0.5x-only treasure vaults.
 * Players (or living entities) shrunk via "Drink Me" (scale &lt;= 0.65) walk right through.
 * Right-clicking the rear side safely lets any player exit back outside so nobody gets stuck.
 */
public class WonderlandKeyholeDoorBlock extends HorizontalDirectionalBlock {

    public static final MapCodec<WonderlandKeyholeDoorBlock> CODEC = simpleCodec(WonderlandKeyholeDoorBlock::new);

    public WonderlandKeyholeDoorBlock() {
        this(BlockBehaviour.Properties.of()
                .mapColor(MapColor.GOLD)
                .strength(8.0F, 3600000.0F)
                .sound(SoundType.METAL)
                .lightLevel(s -> 9)
                .noOcclusion()
                .requiresCorrectToolForDrops());
    }

    public WonderlandKeyholeDoorBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(StructureProtectedBlock.FROM_STRUCTURE, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, StructureProtectedBlock.FROM_STRUCTURE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(StructureProtectedBlock.FROM_STRUCTURE, false);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (state.getValue(StructureProtectedBlock.FROM_STRUCTURE)) {
            return 0.0F;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (context instanceof EntityCollisionContext ecc
                && ecc.getEntity() instanceof LivingEntity living
                && living.getScale() <= 0.65F) {
            return Shapes.empty();
        }
        return Shapes.block();
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (level.isClientSide || !(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }
        Direction front = state.getValue(FACING);
        // Anti-softlock emergency exit from the inside face
        if (hitResult.getDirection() == front.getOpposite()) {
            BlockPos out = pos.relative(front);
            sp.teleportTo(sl, out.getX() + 0.5D, out.getY(), out.getZ() + 0.5D, sp.getYRot(), sp.getXRot());
            sl.playSound(null, out,
                    com.sakurarina.sakuramemorial.sound.ModSounds.KEYHOLE_UNLOCK.get(), SoundSource.BLOCKS, 0.9F, 1.05F);
            return InteractionResult.SUCCESS;
        }
        if (sp.getScale() <= 0.65F) {
            sp.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.keyhole_fit")
                            .withStyle(ChatFormatting.AQUA),
                    true);
            sl.playSound(null, pos,
                    com.sakurarina.sakuramemorial.sound.ModSounds.KEYHOLE_UNLOCK.get(), SoundSource.BLOCKS, 0.9F, 1.0F);
        } else {
            sp.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.keyhole_too_big")
                            .withStyle(ChatFormatting.GOLD),
                    true);
            sl.playSound(null, pos, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 0.7F, 1.5F);
        }
        return InteractionResult.SUCCESS;
    }
}
