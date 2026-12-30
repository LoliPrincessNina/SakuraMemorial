package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.block.entity.SakuraMonolithBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 3-block-tall decorative ambient particle Monolith ({@code LOWER / MIDDLE / UPPER}).
 * <ul>
 *   <li>Requires 2 replaceable blocks above when placed; breaking any segment drops the single monolith item.</li>
 *   <li>Purely decorative (no AE/FE cost). Default OFF; emits particles ONLY when receiving a redstone signal
 *       at its {@link MonolithPart#LOWER} base block.</li>
 *   <li>Right-clicking cycles particle spread radius ({@code 8 -> 16 -> 32}) with an Action Bar notification.</li>
 * </ul>
 */
public class SakuraMonolithBlock extends Block implements EntityBlock {

    public enum MonolithType {
        SAKURA,
        FROST,
        STARDUST
    }

    public enum MonolithPart implements StringRepresentable {
        LOWER("lower"),
        MIDDLE("middle"),
        UPPER("upper");

        private final String name;

        MonolithPart(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    public static final EnumProperty<MonolithPart> PART = EnumProperty.create("part", MonolithPart.class);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    /** 0 = 8 blocks, 1 = 16 blocks, 2 = 32 blocks. */
    public static final IntegerProperty RADIUS_STAGE = IntegerProperty.create("radius_stage", 0, 2);

    private static final VoxelShape LOWER_SHAPE = Shapes.or(
            Block.box(2.0, 0.0, 2.0, 14.0, 3.0, 14.0),
            Block.box(3.0, 3.0, 3.0, 13.0, 5.0, 13.0),
            Block.box(4.0, 5.0, 4.0, 12.0, 16.0, 12.0)
    );
    private static final VoxelShape MIDDLE_SHAPE = Shapes.or(
            Block.box(4.0, 0.0, 4.0, 12.0, 16.0, 12.0),
            Block.box(3.0, 6.0, 3.0, 13.0, 10.0, 13.0)
    );
    private static final VoxelShape UPPER_SHAPE = Shapes.or(
            Block.box(4.0, 0.0, 4.0, 12.0, 7.0, 12.0),
            Block.box(3.0, 7.0, 3.0, 13.0, 10.0, 13.0),
            Block.box(5.0, 10.0, 5.0, 11.0, 15.0, 11.0)
    );

    private final MonolithType monolithType;

    public SakuraMonolithBlock(MonolithType monolithType, Properties properties) {
        super(properties);
        this.monolithType = monolithType;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(PART, MonolithPart.LOWER)
                .setValue(POWERED, false)
                .setValue(RADIUS_STAGE, 0));
    }

    public MonolithType getMonolithType() {
        return monolithType;
    }

    public static int radiusFromStage(int stage) {
        return switch (stage) {
            case 1 -> 16;
            case 2 -> 32;
            default -> 8;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PART, POWERED, RADIUS_STAGE);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(PART)) {
            case LOWER -> LOWER_SHAPE;
            case MIDDLE -> MIDDLE_SHAPE;
            case UPPER -> UPPER_SHAPE;
        };
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() > level.getMaxBuildHeight() - 3) {
            return null;
        }
        if (!level.getBlockState(pos.above()).canBeReplaced(context)
                || !level.getBlockState(pos.above(2)).canBeReplaced(context)) {
            return null;
        }
        // Strictly check redstone signal ONLY at the lowest block (pos), including a redstone block buried under its floor
        boolean powered = hasMonolithRedstoneSignal(level, pos);
        return this.defaultBlockState()
                .setValue(PART, MonolithPart.LOWER)
                .setValue(POWERED, powered)
                .setValue(RADIUS_STAGE, 0);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        boolean powered = state.getValue(POWERED);
        int stage = state.getValue(RADIUS_STAGE);
        level.setBlock(pos.above(), state.setValue(PART, MonolithPart.MIDDLE)
                .setValue(POWERED, powered).setValue(RADIUS_STAGE, stage), Block.UPDATE_ALL);
        level.setBlock(pos.above(2), state.setValue(PART, MonolithPart.UPPER)
                .setValue(POWERED, powered).setValue(RADIUS_STAGE, stage), Block.UPDATE_ALL);
    }

    @Override
    public boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
        return state.getValue(PART) == MonolithPart.LOWER;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (level.isClientSide) {
            return;
        }
        // Only the bottom segment (LOWER) accepts redstone signals
        if (state.getValue(PART) == MonolithPart.LOWER) {
            boolean hasSignal = hasMonolithRedstoneSignal(level, pos);
            if (hasSignal != state.getValue(POWERED)) {
                syncColumnProperties(level, pos, hasSignal, state.getValue(RADIUS_STAGE));
            }
        }
    }

    private static boolean hasMonolithRedstoneSignal(Level level, BlockPos pos) {
        if (level.hasNeighborSignal(pos)) {
            return true;
        }
        BlockPos floorPos = pos.below();
        return level.getBlockState(floorPos).isRedstoneConductor(level, floorPos)
                && level.getBlockState(floorPos.below()).is(Blocks.REDSTONE_BLOCK);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        int nextStage = (state.getValue(RADIUS_STAGE) + 1) % 3;
        if (!level.isClientSide) {
            BlockPos basePos = getBasePos(pos, state.getValue(PART));
            BlockState baseState = level.getBlockState(basePos);
            boolean powered = baseState.is(this) ? baseState.getValue(POWERED) : state.getValue(POWERED);
            syncColumnProperties(level, basePos, powered, nextStage);

            int newRadius = radiusFromStage(nextStage);
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.monolith.radius", newRadius)
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true
            );
            level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.85F, 0.9F + nextStage * 0.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void syncColumnProperties(Level level, BlockPos basePos, boolean powered, int radiusStage) {
        for (int dy = 0; dy <= 2; dy++) {
            BlockPos targetPos = basePos.above(dy);
            BlockState targetState = level.getBlockState(targetPos);
            if (targetState.is(this)) {
                BlockState updated = targetState
                        .setValue(POWERED, powered)
                        .setValue(RADIUS_STAGE, radiusStage);
                if (updated != targetState) {
                    level.setBlock(targetPos, updated, Block.UPDATE_ALL);
                }
            }
        }
    }

    private static BlockPos getBasePos(BlockPos pos, MonolithPart part) {
        return switch (part) {
            case LOWER -> pos;
            case MIDDLE -> pos.below();
            case UPPER -> pos.below(2);
        };
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide) {
            MonolithPart part = state.getValue(PART);
            BlockPos basePos = getBasePos(pos, part);
            if (player.isCreative()) {
                clearOtherSegments(level, basePos, pos);
            } else if (part != MonolithPart.LOWER) {
                BlockState baseState = level.getBlockState(basePos);
                if (baseState.is(this) && baseState.getValue(PART) == MonolithPart.LOWER) {
                    Block.dropResources(baseState, level, basePos, level.getBlockEntity(basePos), player, player.getMainHandItem());
                }
                clearOtherSegments(level, basePos, pos);
            } else {
                clearOtherSegments(level, basePos, pos);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    private void clearOtherSegments(Level level, BlockPos basePos, BlockPos brokenPos) {
        for (int dy = 0; dy <= 2; dy++) {
            BlockPos segPos = basePos.above(dy);
            if (!segPos.equals(brokenPos) && level.getBlockState(segPos).is(this)) {
                level.setBlock(segPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (level.isClientSide || state.is(newState.getBlock())) {
            return;
        }
        // Fallback cleanup if destroyed by non-player causes (e.g., explosions, machines, /setblock)
        MonolithPart part = state.getValue(PART);
        BlockPos basePos = getBasePos(pos, part);
        if (part != MonolithPart.LOWER) {
            BlockState baseState = level.getBlockState(basePos);
            if (baseState.is(this) && baseState.getValue(PART) == MonolithPart.LOWER) {
                level.destroyBlock(basePos, true);
            }
        }
        clearOtherSegments(level, basePos, pos);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == MonolithPart.UPPER
                ? new SakuraMonolithBlockEntity(pos, state)
                : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (!level.isClientSide || state.getValue(PART) != MonolithPart.UPPER) {
            return null;
        }
        return blockEntityType == ModBlockEntities.SAKURA_MONOLITH.get()
                ? (lvl, p, st, be) -> SakuraMonolithBlockEntity.clientTick(lvl, p, st, (SakuraMonolithBlockEntity) be)
                : null;
    }
}
