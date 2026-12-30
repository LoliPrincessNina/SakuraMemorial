package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneWirelessAccessUnitBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.ModBlockEntities;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.item.cell.CustomInfiniteSpec;
import com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import com.sakurarina.sakuramemorial.worlddata.MnemosyneStorageSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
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
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.List;
import java.util.UUID;

/**
 * Functional unit block for the <b>Mnemosyne Athenaeum</b>.
 * <ul>
 *   <li>Dispatches Wireless Access Unit to {@link MnemosyneWirelessAccessUnitBlockEntity} (native AE2 WAP GUI).</li>
 *   <li>Losslessly preserves {@link ModDataComponents#MNEMOSYNE_STORAGE_ID} + summary across breaking and
 *       re-placing storage units so stored inventories in {@link MnemosyneStorageSavedData} are never orphaned.</li>
 * </ul>
 */
public class MnemosyneAthenaeumUnitBlock extends Block implements EntityBlock {

    private final MnemosyneUnitKind kind;

    public MnemosyneAthenaeumUnitBlock(MnemosyneUnitKind kind) {
        super(propertiesFor(kind));
        this.kind = kind;
    }

    private static BlockBehaviour.Properties propertiesFor(MnemosyneUnitKind kind) {
        int light = switch (kind.getCategory()) {
            case LECTERN, WIRELESS, CABIN, STORAGE_OMNIVERSE, STORAGE_INFINITE, STORAGE_EVERYTHING -> 12;
            case APOTHIC, ANCHOR, CHANNEL, IO_PORT, REQUEST, QUANTUM_CRAFTER -> 10;
            default -> 6;
        };
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                .strength(6.0F, 600.0F)
                .requiresCorrectToolForDrops()
                .sound(SoundType.AMETHYST)
                .lightLevel(state -> light)
                .mapColor(MapColor.SNOW)
                .pushReaction(PushReaction.BLOCK);
        if (kind == MnemosyneUnitKind.LECTERN) {
            props = props.noOcclusion();
        }
        return props;
    }

    public MnemosyneUnitKind getKind() {
        return kind;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        if (kind == MnemosyneUnitKind.WIRELESS) {
            return new MnemosyneWirelessAccessUnitBlockEntity(pos, state);
        }
        return new MnemosyneAthenaeumUnitBlockEntity(ModBlockEntities.getMnemosyneUnitType(kind), pos, state, kind);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type
    ) {
        if (level.isClientSide || kind == MnemosyneUnitKind.WIRELESS || kind == MnemosyneUnitKind.BLANK
                || kind == MnemosyneUnitKind.ANCHOR) {
            return null;
        }
        return (lvl, p, st, be) -> {
            if (be instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
                unit.serverTick();
            }
        };
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
            if (kind == MnemosyneUnitKind.INFINITE_CUSTOM) {
                CustomInfiniteSpec spec = stack.get(ModDataComponents.CUSTOM_INFINITE_SPEC.get());
                if (spec != null && !spec.isEmpty()) {
                    unit.setCustomInfiniteSpec(spec);
                }
            } else if (kind.isStorageUnit() && !kind.isInfiniteUnit() && kind != MnemosyneUnitKind.STORAGE_EVERYTHING) {
                UUID savedId = stack.get(ModDataComponents.MNEMOSYNE_STORAGE_ID.get());
                if (savedId != null) {
                    unit.setStorageId(savedId);
                }
            }
        }
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        BlockEntity be = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (kind == MnemosyneUnitKind.INFINITE_CUSTOM && be instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
            CustomInfiniteSpec spec = unit.getCustomInfiniteSpec();
            if (!spec.isEmpty()) {
                for (ItemStack drop : drops) {
                    if (drop.is(this.asItem())) {
                        drop.set(ModDataComponents.CUSTOM_INFINITE_SPEC.get(), spec);
                    }
                }
            }
        } else if (kind.isStorageUnit() && !kind.isInfiniteUnit() && kind != MnemosyneUnitKind.STORAGE_EVERYTHING) {
            if (be instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
                UUID id = unit.getStorageIdOrNull();
                MnemosyneStorageSavedData.UnitRecord rec = id != null ? unit.getStorageRecord() : null;
                boolean hasData = rec != null && (!rec.stacks.isEmpty() || !rec.filters.isEmpty()
                        || rec.bulkLockedKey != null || rec.priority != 0);
                if (id != null && hasData) {
                    int types = rec.stacks.size();
                    String total = rec.cachedTotalBytes.toString();
                    for (ItemStack drop : drops) {
                        if (drop.is(this.asItem())) {
                            drop.set(ModDataComponents.MNEMOSYNE_STORAGE_ID.get(), id);
                            drop.set(ModDataComponents.MNEMOSYNE_STORAGE_SUMMARY.get(),
                                    new ModDataComponents.MnemosyneStorageSummary(types, total));
                        }
                    }
                }
            }
        }
        return drops;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, ctx, lines, flag);
        if (kind.isInfiniteUnit()) {
            List<appeng.api.stacks.AEKey> keys;
            if (kind == MnemosyneUnitKind.INFINITE_CUSTOM) {
                CustomInfiniteSpec spec = stack.get(ModDataComponents.CUSTOM_INFINITE_SPEC.get());
                keys = spec != null ? spec.resolveKeys() : List.of();
                if (keys.isEmpty()) {
                    lines.add(Component.translatable("tooltip.sakuramemorial.mnemosyne.infinite_custom_empty")
                            .withStyle(ChatFormatting.GRAY));
                    lines.add(Component.translatable("tooltip.sakuramemorial.infinite_cell.custom_kjs_hint")
                            .withStyle(ChatFormatting.DARK_AQUA));
                    return;
                }
            } else {
                keys = SakuraInfiniteCellType.resolveGroupKeys(kind.getInfiniteThemeGroup());
            }
            lines.add(Component.translatable("tooltip.sakuramemorial.mnemosyne.infinite_unit_desc", keys.size())
                    .withStyle(ChatFormatting.AQUA));
            boolean shift = net.neoforged.fml.loading.FMLEnvironment.dist == net.neoforged.api.distmarker.Dist.CLIENT
                    && net.minecraft.client.gui.screens.Screen.hasShiftDown();
            int show = shift ? Math.min(keys.size(), 64) : Math.min(keys.size(), 5);
            for (int i = 0; i < show; i++) {
                lines.add(Component.literal("  ∞ ").withStyle(ChatFormatting.LIGHT_PURPLE)
                        .append(keys.get(i).getDisplayName().copy().withStyle(ChatFormatting.WHITE)));
            }
            if (keys.size() > show) {
                lines.add(Component.translatable("tooltip.sakuramemorial.mnemosyne.infinite_more", keys.size() - show)
                        .withStyle(ChatFormatting.GRAY));
            }
            return;
        }
        ModDataComponents.MnemosyneStorageSummary summary = stack.get(ModDataComponents.MNEMOSYNE_STORAGE_SUMMARY.get());
        if (summary != null) {
            BigInteger total = AstralSpireEnergyFormat.parseSafe(summary.totalAmount());
            lines.add(Component.translatable("tooltip.sakuramemorial.mnemosyne.storage_saved",
                    summary.types(), AstralSpireEnergyFormat.format(total))
                    .withStyle(ChatFormatting.AQUA));
        }
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit
    ) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof MnemosyneWirelessAccessUnitBlockEntity wap) {
            appeng.menu.MenuOpener.open(
                    appeng.menu.implementations.WirelessAccessPointMenu.TYPE,
                    player,
                    appeng.menu.locator.MenuLocators.forBlockEntity(wap)
            );
            return InteractionResult.CONSUME;
        }
        if (be instanceof MnemosyneAthenaeumUnitBlockEntity unit && player instanceof ServerPlayer sp) {
            if (unit.handlePlayerInteract(sp)) {
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
                unit.onDestroyed();
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
