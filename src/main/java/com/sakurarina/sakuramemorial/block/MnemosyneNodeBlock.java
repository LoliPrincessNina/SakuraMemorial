package com.sakurarina.sakuramemorial.block;

import appeng.api.features.IGridLinkableHandler;
import appeng.api.ids.AEComponents;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneNodeBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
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

/**
 * Standalone wireless channel node for the <b>Mnemosyne Athenaeum</b>.
 * <ul>
 *   <li>Defaults to channel frequency {@code 0} when placed.</li>
 *   <li>Preserves frequency ID &amp; custom name NBT when broken/harvested.</li>
 *   <li>Exposes the full shared frequency pool ({@code channelUnits × 32}) through a single unified node (no per-face 32/192 cap).</li>
 * </ul>
 */
public class MnemosyneNodeBlock extends Block implements EntityBlock {

    public static final IGridLinkableHandler LINKABLE_HANDLER = new IGridLinkableHandler() {
        @Override
        public boolean canLink(ItemStack stack) {
            return !stack.isEmpty() && stack.is(ModBlocks.MNEMOSYNE_NODE.asItem());
        }

        @Override
        public void link(ItemStack itemStack, GlobalPos pos) {
            itemStack.set(AEComponents.WIRELESS_LINK_TARGET, pos);
        }

        @Override
        public void unlink(ItemStack itemStack) {
            itemStack.remove(AEComponents.WIRELESS_LINK_TARGET);
        }
    };

    public MnemosyneNodeBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(4.0F, 120.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.AMETHYST)
                .lightLevel(state -> 12)
                .mapColor(MapColor.COLOR_LIGHT_BLUE));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MnemosyneNodeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type
    ) {
        if (level.isClientSide || type != ModBlockEntities.MNEMOSYNE_NODE.get()) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof MnemosyneNodeBlockEntity node) {
                node.serverTick();
            }
        };
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit
    ) {
        if (!level.isClientSide && player instanceof ServerPlayer sp
                && level.getBlockEntity(pos) instanceof MnemosyneNodeBlockEntity node) {
            sp.openMenu(node, buf -> buf.writeBlockPos(pos));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MnemosyneNodeBlockEntity node) {
            GlobalPos linkedWireless = stack.get(AEComponents.WIRELESS_LINK_TARGET);
            if (linkedWireless != null) {
                node.setLinkedWirelessPos(linkedWireless);
            }
            CustomData data = stack.get(DataComponents.CUSTOM_DATA);
            if (data != null) {
                CompoundTag tag = data.copyTag();
                if (tag.contains("FrequencyId")) {
                    node.setFrequencyId(tag.getInt("FrequencyId"));
                }
                if (tag.contains("CustomLabel")) {
                    node.setCustomLabel(tag.getString("CustomLabel"));
                }
            }
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !player.isCreative()
                && level.getBlockEntity(pos) instanceof MnemosyneNodeBlockEntity node) {
            ItemStack drop = new ItemStack(this);
            if (node.getLinkedWirelessPos() != null) {
                drop.set(AEComponents.WIRELESS_LINK_TARGET, node.getLinkedWirelessPos());
            }
            CompoundTag tag = new CompoundTag();
            tag.putInt("FrequencyId", node.getFrequencyId());
            if (!node.getCustomLabel().isEmpty()) {
                tag.putString("CustomLabel", node.getCustomLabel());
            }
            drop.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            ItemEntity entity = new ItemEntity(level,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
            entity.setDefaultPickUpDelay();
            level.addFreshEntity(entity);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MnemosyneNodeBlockEntity node) {
            node.onDestroyed();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, ctx, lines, flag);
        GlobalPos linked = stack.get(AEComponents.WIRELESS_LINK_TARGET);
        if (linked != null) {
            BlockPos lp = linked.pos();
            lines.add(Component.translatable("tooltip.sakuramemorial.mnemosyne_node.wireless_linked",
                    lp.getX(), lp.getY(), lp.getZ(), linked.dimension().location().toString())
                    .withStyle(ChatFormatting.GREEN));
        } else {
            lines.add(Component.translatable("tooltip.sakuramemorial.mnemosyne_node.wireless_unlinked")
                    .withStyle(ChatFormatting.RED));
        }
        int freq = 0;
        String label = "";
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            CompoundTag tag = data.copyTag();
            freq = tag.getInt("FrequencyId");
            label = tag.getString("CustomLabel");
        }
        lines.add(Component.translatable("tooltip.sakuramemorial.mnemosyne_node.freq", freq));
        if (!label.isEmpty()) {
            lines.add(Component.translatable("tooltip.sakuramemorial.mnemosyne_node.label", label));
        }
    }
}
