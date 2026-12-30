package com.sakurarina.sakuramemorial.block;

import appeng.util.InteractionUtil;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialPatternProviderBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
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

import java.util.List;

/**
 * Full-block Pattern Provider with 54 pattern slots, atomic multi-key push pre-checks,
 * blocking/lock modes, and native support for Sakura Memorial machines and custom AEKeys.
 * <p>
 * Placed omni-directionally ({@link PushDir#NONE}) like AE2's Pattern Provider.
 * Right-click with a wrench to set/toggle directional push face; sneak-right-click to dismantle.
 */
public class SakuraMemorialPatternProviderBlock extends BaseEntityBlock {

    public enum PushDir implements StringRepresentable {
        NONE("none", null),
        DOWN("down", Direction.DOWN),
        UP("up", Direction.UP),
        NORTH("north", Direction.NORTH),
        SOUTH("south", Direction.SOUTH),
        WEST("west", Direction.WEST),
        EAST("east", Direction.EAST);

        private final String name;
        @Nullable
        private final Direction direction;

        PushDir(String name, @Nullable Direction direction) {
            this.name = name;
            this.direction = direction;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        @Nullable
        public Direction toDirection() {
            return direction;
        }

        public static PushDir fromDirection(@Nullable Direction dir) {
            if (dir == null) return NONE;
            return switch (dir) {
                case DOWN -> DOWN;
                case UP -> UP;
                case NORTH -> NORTH;
                case SOUTH -> SOUTH;
                case WEST -> WEST;
                case EAST -> EAST;
            };
        }

        public PushDir rotate(Rotation rotation) {
            return direction == null ? NONE : fromDirection(rotation.rotate(direction));
        }

        public PushDir mirror(Mirror mirror) {
            return direction == null ? NONE : fromDirection(mirror.mirror(direction));
        }
    }

    public static final EnumProperty<PushDir> PUSH_DIRECTION = EnumProperty.create("push_direction", PushDir.class);
    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final TagKey<Item> WRENCH_TAG = ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", "tools/wrench"));
    public static final MapCodec<SakuraMemorialPatternProviderBlock> CODEC =
            simpleCodec(SakuraMemorialPatternProviderBlock::new);

    public SakuraMemorialPatternProviderBlock() {
        this(Properties.of()
                .strength(4.5f, 12.0f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .mapColor(MapColor.COLOR_PINK)
                .lightLevel(state -> state.getValue(ONLINE) ? 6 : 0));
    }

    public SakuraMemorialPatternProviderBlock(Properties properties) {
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
            if (level.getBlockEntity(pos) instanceof SakuraMemorialPatternProviderBlockEntity provider) {
                provider.getMainNode().setOwningPlayer(player);
            }
        }
    }

    public static boolean isWrench(ItemStack stack) {
        if (stack.isEmpty()) return false;
        return stack.is(WRENCH_TAG) || InteractionUtil.isInAlternateUseMode(null);
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult
    ) {
        if (!stack.isEmpty() && stack.is(WRENCH_TAG)) {
            if (player.isShiftKeyDown()) {
                if (!level.isClientSide) {
                    if (level.getBlockEntity(pos) instanceof SakuraMemorialPatternProviderBlockEntity provider) {
                        provider.dropContents();
                    }
                    Block.popResource(level, pos, new ItemStack(this));
                    level.removeBlock(pos, false);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide) {
                PushDir current = state.getValue(PUSH_DIRECTION);
                Direction clickedDir = hitResult.getDirection();
                PushDir clicked = PushDir.fromDirection(clickedDir);
                PushDir opposite = PushDir.fromDirection(clickedDir.getOpposite());
                // 3-step cycle when clicking the same face: dir -> dir.getOpposite() -> NONE
                PushDir next;
                if (current == clicked) {
                    next = opposite;
                } else if (current == opposite) {
                    next = PushDir.NONE;
                } else {
                    next = clicked;
                }
                level.setBlock(pos, state.setValue(PUSH_DIRECTION, next), 3);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SakuraMemorialPatternProviderBlockEntity provider) {
            player.openMenu(provider, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston
    ) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SakuraMemorialPatternProviderBlockEntity provider) {
            provider.onNeighborChanged();
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof SakuraMemorialPatternProviderBlockEntity provider) {
                provider.dropContents();
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SakuraMemorialPatternProviderBlockEntity(ModBlockEntities.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(), pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> blockEntityType
    ) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(
                blockEntityType,
                ModBlockEntities.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(),
                SakuraMemorialPatternProviderBlockEntity::serverTick
        );
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag
    ) {
        tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.sakura_memorial_pattern_provider")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
