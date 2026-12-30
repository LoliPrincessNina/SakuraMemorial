package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.SakuraMemorialPatternProviderBlock.PushDir;
import com.sakurarina.sakuramemorial.block.entity.LookingGlassPatternProviderBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Looking-Glass Pattern Provider — mirrors all patterns from any linked Pattern Provider
 * on the same ME network (loaded chunk) without requiring a second set of physical patterns.
 */
public class LookingGlassPatternProviderBlock extends BaseEntityBlock {

    public static final EnumProperty<PushDir> PUSH_DIRECTION = SakuraMemorialPatternProviderBlock.PUSH_DIRECTION;
    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final MapCodec<LookingGlassPatternProviderBlock> CODEC =
            simpleCodec(LookingGlassPatternProviderBlock::new);

    public LookingGlassPatternProviderBlock() {
        this(Properties.of()
                .strength(4.5f, 12.0f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .mapColor(MapColor.COLOR_LIGHT_BLUE)
                .lightLevel(state -> state.getValue(ONLINE) ? 8 : 0));
    }

    public LookingGlassPatternProviderBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any()
                .setValue(PUSH_DIRECTION, PushDir.NONE)
                .setValue(ONLINE, false));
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
        builder.add(PUSH_DIRECTION, ONLINE);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(PUSH_DIRECTION, state.getValue(PUSH_DIRECTION).rotate(rotation));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(PUSH_DIRECTION, state.getValue(PUSH_DIRECTION).mirror(mirror));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player) {
            if (level.getBlockEntity(pos) instanceof LookingGlassPatternProviderBlockEntity be) {
                be.getMainNode().setOwningPlayer(player);
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult
    ) {
        if (!stack.isEmpty() && stack.is(SakuraMemorialPatternProviderBlock.WRENCH_TAG)) {
            if (!level.isClientSide) {
                if (player.isShiftKeyDown()) {
                    BlockEntity be = level.getBlockEntity(pos);
                    if (be instanceof LookingGlassPatternProviderBlockEntity mirror) {
                        mirror.dropContents();
                    }
                    Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(this));
                    level.removeBlock(pos, false);
                } else {
                    Direction face = hitResult.getDirection();
                    PushDir cur = state.getValue(PUSH_DIRECTION);
                    PushDir next = (cur.toDirection() == face) ? PushDir.NONE : PushDir.fromDirection(face);
                    level.setBlock(pos, state.setValue(PUSH_DIRECTION, next), 3);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (!level.isClientSide && player instanceof ServerPlayer sp
                && level.getBlockEntity(pos) instanceof LookingGlassPatternProviderBlockEntity be) {
            sp.openMenu(be, buf -> buf.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof LookingGlassPatternProviderBlockEntity be) {
                be.dropContents();
            }
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LookingGlassPatternProviderBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type
    ) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.LOOKING_GLASS_PATTERN_PROVIDER.get(),
                LookingGlassPatternProviderBlockEntity::serverTick);
    }
}
