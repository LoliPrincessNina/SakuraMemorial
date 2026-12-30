package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Master controller block for the endgame <b>Somnium Planisphere</b> (織夢星盤) dynamic-splitting Crafting CPU multiblock.
 * <ul>
 *   <li>Occupies exactly 1 AE2 channel via the concealed horizontal 3×3 Quantum Ring behind it.</li>
 *   <li>Exposes a single primary AE2 Crafting CPU that dynamically splits sub-CPUs per crafting order.</li>
 *   <li>Pure AE power driven (100 AE/t idle, 6,400 × active sub-CPUs AE/t running, no coolant).</li>
 * </ul>
 */
public class SomniumPlanisphereControllerBlock extends BaseEntityBlock {

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public static final BooleanProperty ONLINE = BooleanProperty.create("online");

    public static final MapCodec<SomniumPlanisphereControllerBlock> CODEC =
            simpleCodec(SomniumPlanisphereControllerBlock::new);

    public SomniumPlanisphereControllerBlock() {
        this(BlockBehaviour.Properties.of()
                .strength(24.0F, 1800.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.NETHERITE_BLOCK)
                .mapColor(MapColor.COLOR_PINK)
                .lightLevel(state -> state.getValue(ONLINE) ? 15 : (state.getValue(FORMED) ? 9 : 0)));
    }

    public SomniumPlanisphereControllerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(FORMED, false)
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
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.somnium_planisphere_core.role")
                .withStyle(ChatFormatting.GRAY));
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
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SomniumPlanisphereControllerBlockEntity ctrl) {
            if (placer instanceof Player player) {
                ctrl.getMainNode().setOwningPlayer(player);
            }
            if (stack.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
                ctrl.setCustomName(stack.getHoverName());
            }
            ctrl.requestValidation();
        }
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SomniumPlanisphereControllerBlockEntity ctrl) {
            ctrl.revalidateImmediately();
            player.openMenu(ctrl, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide
                && level.getBlockEntity(pos) instanceof SomniumPlanisphereControllerBlockEntity ctrl) {
            ctrl.onControllerBroken();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SomniumPlanisphereControllerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type
    ) {
        if (level.isClientSide) {
            return createTickerHelper(type, ModBlockEntities.SOMNIUM_PLANISPHERE_CONTROLLER.get(),
                    (lvl, pos, st, be) -> be.clientTick());
        }
        return createTickerHelper(type, ModBlockEntities.SOMNIUM_PLANISPHERE_CONTROLLER.get(),
                (lvl, pos, st, be) -> be.serverTick());
    }
}
