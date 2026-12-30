package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Master controller block of the <b>Mnemosyne Athenaeum</b> (幻憶秘閣).
 * Bright ivory/sakura-white aesthetic; supports 4-way horizontal facing.
 */
public class MnemosyneAthenaeumCoreBlock extends BaseEntityBlock {

    public static final MapCodec<MnemosyneAthenaeumCoreBlock> CODEC =
            simpleCodec(MnemosyneAthenaeumCoreBlock::new);
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public static final BooleanProperty ONLINE = BooleanProperty.create("online");

    public MnemosyneAthenaeumCoreBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(FORMED, false)
                .setValue(ONLINE, false));
    }

    public static BlockBehaviour.Properties defaultProperties() {
        return BlockBehaviour.Properties.of()
                .strength(12.0F, 1200.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.AMETHYST)
                .lightLevel(state -> state.getValue(ONLINE) ? 15 : (state.getValue(FORMED) ? 12 : 8))
                .mapColor(MapColor.SNOW)
                .pushReaction(PushReaction.BLOCK);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FORMED, ONLINE);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MnemosyneAthenaeumCoreBlockEntity be) {
            be.markStructureDirty();
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MnemosyneAthenaeumCoreBlockEntity be) {
            be.onDestroyed();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit
    ) {
        // Direct right-click with Wireless Mnemosyne Terminal (when ae2wtlib installed) binds cross-dimension infinite access
        if (ModItems.WIRELESS_MNEMOSYNE_TERMINAL != null && stack.is(ModItems.WIRELESS_MNEMOSYNE_TERMINAL.get())) {
            if (!level.isClientSide) {
                com.sakurarina.sakuramemorial.compat.ae2wtlib.Ae2WtLibBridge.bindToCore(stack, level, pos);
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.mnemosyne_terminal.bound_core",
                                pos.getX(), pos.getY(), pos.getZ()),
                        true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit
    ) {
        if (!level.isClientSide && player instanceof ServerPlayer sp
                && level.getBlockEntity(pos) instanceof MnemosyneAthenaeumCoreBlockEntity be) {
            be.forceValidateNow();
            sp.openMenu(be, buf -> buf.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MnemosyneAthenaeumCoreBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type
    ) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.MNEMOSYNE_ATHENAEUM_CORE.get(),
                (lvl, p, st, be) -> be.serverTick());
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(ONLINE) && random.nextInt(4) == 0) {
            int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig.scaleParticleCount(1, random);
            for (int i = 0; i < count; i++) {
                double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
                double y = pos.getY() + 1.0 + random.nextDouble() * 0.4;
                double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
                level.addParticle(net.minecraft.core.particles.ParticleTypes.CHERRY_LEAVES, x, y, z, 0, 0.01, 0);
            }
        }
    }
}
