package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.block.entity.TwinStarQuantumBridgeBlockEntity;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * <b>Twin-Star Quantum Bridge (雙星之虹量子橋)</b> — AE2 cross-dimension bridge.
 * <ul>
 *   <li>Always crafted and used in linked pairs sharing a {@code PairId}.</li>
 *   <li><b>Only connects when the two halves are placed in DIFFERENT dimensions</b>.</li>
 * </ul>
 */
public class TwinStarQuantumBridgeBlock extends Block implements EntityBlock {

    public static final String NBT_PAIR_ID = "PairId";

    public TwinStarQuantumBridgeBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(4.5F, 120.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.AMETHYST)
                .lightLevel(state -> 14)
                .mapColor(MapColor.COLOR_MAGENTA));
    }

    public static ItemStack createPairedStack(String pairId, int count) {
        ItemStack stack = new ItemStack(ModBlocks.TWIN_STAR_QUANTUM_BRIDGE.get(), count);
        CompoundTag tag = new CompoundTag();
        tag.putString(NBT_PAIR_ID, pairId);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static String newPairId() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TwinStarQuantumBridgeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != ModBlockEntities.TWIN_STAR_QUANTUM_BRIDGE.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof TwinStarQuantumBridgeBlockEntity bridge) {
                bridge.serverTick();
            }
        };
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TwinStarQuantumBridgeBlockEntity bridge) {
            CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
            if (cd != null && cd.copyTag().contains(NBT_PAIR_ID)) {
                bridge.setPairId(cd.copyTag().getString(NBT_PAIR_ID));
            } else {
                bridge.setPairId(newPairId());
            }
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        boolean wrenchActive = !stack.isEmpty() && stack.is(SakuraMemorialPatternProviderBlock.WRENCH_TAG)
                && (!(stack.getItem() instanceof CosmiliteOmniToolItem) || CosmiliteOmniToolItem.getData(stack).wrench());
        if (wrenchActive && player.isShiftKeyDown()) {
            if (!level.isClientSide && level.getBlockEntity(pos) instanceof TwinStarQuantumBridgeBlockEntity bridge) {
                ItemStack drop = createPairedStack(bridge.getPairId(), 1);
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
                level.removeBlock(pos, false);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer sp
                && level.getBlockEntity(pos) instanceof TwinStarQuantumBridgeBlockEntity bridge) {
            sp.displayClientMessage(bridge.getStatusComponent(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !player.isCreative()
                && player.hasCorrectToolForDrops(state, level, pos)
                && level.getBlockEntity(pos) instanceof TwinStarQuantumBridgeBlockEntity bridge) {
            ItemStack drop = createPairedStack(bridge.getPairId(), 1);
            level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop));
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.twin_star_quantum_bridge.1")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.sakuramemorial.twin_star_quantum_bridge.2")
                .withStyle(ChatFormatting.AQUA));
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        if (cd != null && cd.copyTag().contains(NBT_PAIR_ID)) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.twin_star_quantum_bridge.pair",
                    cd.copyTag().getString(NBT_PAIR_ID)).withStyle(ChatFormatting.GOLD));
        }
    }
}
