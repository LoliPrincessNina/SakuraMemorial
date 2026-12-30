package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialInterfaceBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Omni-directional (6 identical faces) high-capacity AE2 Interface with 27 config + 27 storage slots,
 * overflow-safe long capacities, Mekanism/SakuraMemorialKey support, and priority Crafting CPU return routing.
 */
public class SakuraMemorialInterfaceBlock extends BaseEntityBlock {
    public static final BooleanProperty ONLINE = BooleanProperty.create("online");
    public static final MapCodec<SakuraMemorialInterfaceBlock> CODEC =
            simpleCodec(SakuraMemorialInterfaceBlock::new);

    public SakuraMemorialInterfaceBlock() {
        this(Properties.of()
                .strength(4.5f, 12.0f)
                .requiresCorrectToolForDrops()
                .sound(SoundType.METAL)
                .mapColor(MapColor.COLOR_PINK)
                .lightLevel(state -> state.getValue(ONLINE) ? 6 : 0));
    }

    public SakuraMemorialInterfaceBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(ONLINE, false));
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
        builder.add(ONLINE);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof Player player) {
            if (level.getBlockEntity(pos) instanceof SakuraMemorialInterfaceBlockEntity iface) {
                iface.getMainNode().setOwningPlayer(player);
            }
        }
    }

    @Override
    protected net.minecraft.world.ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hitResult
    ) {
        if (!stack.isEmpty() && stack.is(SakuraMemorialPatternProviderBlock.WRENCH_TAG) && player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                if (level.getBlockEntity(pos) instanceof SakuraMemorialInterfaceBlockEntity iface) {
                    iface.dropContents();
                }
                Block.popResource(level, pos, new ItemStack(this));
                level.removeBlock(pos, false);
            }
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SakuraMemorialInterfaceBlockEntity iface) {
            player.openMenu(iface, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof SakuraMemorialInterfaceBlockEntity iface) {
                iface.dropContents();
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SakuraMemorialInterfaceBlockEntity(ModBlockEntities.SAKURA_MEMORIAL_INTERFACE.get(), pos, state);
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
                ModBlockEntities.SAKURA_MEMORIAL_INTERFACE.get(),
                SakuraMemorialInterfaceBlockEntity::serverTick
        );
    }

    @Override
    public void appendHoverText(
            ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag
    ) {
        tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.sakura_memorial_interface")
                .withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}
