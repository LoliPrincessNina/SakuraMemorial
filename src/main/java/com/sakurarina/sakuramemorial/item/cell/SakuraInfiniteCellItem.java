package com.sakurarina.sakuramemorial.item.cell;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import appeng.core.localization.GuiText;
import appeng.core.localization.Tooltips;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.item.IDynamicNameItem;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.item.tooltip.InfiniteResourceTooltipComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Infinite Storage Cell providing unlimited AE2 storage supply
 * ({@link InfiniteSupplyHelper#INFINITE_SENTINEL})
 * and void-sink insertion for a specific built-in resource (or multi-entry
 * KubeJS {@link CustomInfiniteSpec}).
 * <p>
 * Shares a single 32×32 chassis base texture and a tinted LED/window overlay
 * ({@code tintIndex == 1})
 * colored per resource (or per KubeJS custom RGB color).
 */
public class SakuraInfiniteCellItem extends Item implements IDynamicNameItem {

    public static final ICellHandler CELL_HANDLER = new ICellHandler() {
        @Override
        public boolean isCell(ItemStack is) {
            return !is.isEmpty() && is.getItem() instanceof SakuraInfiniteCellItem;
        }

        @Override
        public @Nullable StorageCell getCellInventory(ItemStack is, @Nullable ISaveProvider host) {
            if (!isCell(is)) {
                return null;
            }
            SakuraInfiniteCellItem item = (SakuraInfiniteCellItem) is.getItem();
            return new InfiniteCellInventory(is, item.resolveKeys(is));
        }
    };

    private final SakuraInfiniteCellType cellType;

    public SakuraInfiniteCellItem(SakuraInfiniteCellType cellType, Properties properties) {
        super(cellType.getNameStyle().applyTo(properties.stacksTo(1)));
        this.cellType = cellType;
    }

    public SakuraInfiniteCellType getCellType() {
        return cellType;
    }

    public List<AEKey> resolveKeys(ItemStack stack) {
        if (cellType == SakuraInfiniteCellType.CUSTOM) {
            CustomInfiniteSpec spec = stack.get(ModDataComponents.CUSTOM_INFINITE_SPEC.get());
            return spec != null ? spec.resolveKeys() : List.of();
        }
        return cellType.resolveKeys();
    }

    public static int getColor(ItemStack stack, int tintIndex) {
        if (tintIndex != 1 || !(stack.getItem() instanceof SakuraInfiniteCellItem item)) {
            return 0xFFFFFF;
        }
        if (item.cellType == SakuraInfiniteCellType.CUSTOM) {
            CustomInfiniteSpec spec = stack.get(ModDataComponents.CUSTOM_INFINITE_SPEC.get());
            return spec != null ? spec.effectiveLedColor() : CustomInfiniteSpec.DEFAULT_LED_COLOR;
        }
        return item.cellType.getLedColor();
    }

    @Override
    public boolean hasDynamicName(ItemStack stack) {
        return cellType.getNameStyle().isRainbow();
    }

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return cellType.getNameStyle().apply(getRawBaseName(stack));
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return cellType.getNameStyle().applyDynamic(base, italic);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    private Component getRawBaseName(ItemStack stack) {
        if (cellType == SakuraInfiniteCellType.CUSTOM) {
            CustomInfiniteSpec spec = stack.get(ModDataComponents.CUSTOM_INFINITE_SPEC.get());
            if (spec != null && !spec.customTitle().isEmpty()) {
                return Component.literal(spec.customTitle());
            }
        }
        return super.getName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        List<AEKey> keys = resolveKeys(stack);
        if (cellType == SakuraInfiniteCellType.CUSTOM && keys.isEmpty()) {
            lines.add(Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".infinite_cell.custom_empty")
                    .withStyle(ChatFormatting.GRAY));
            lines.add(Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".infinite_cell.custom_kjs_hint")
                    .withStyle(ChatFormatting.DARK_AQUA));
            return;
        }
        lines.add(Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".infinite_cell.desc")
                .withStyle(ChatFormatting.AQUA));
        if (keys.size() == 1) {
            lines.add(Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".infinite_cell.provides_single",
                    keys.getFirst().getDisplayName()).withStyle(ChatFormatting.LIGHT_PURPLE));
        } else if (!keys.isEmpty()) {
            lines.add(Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".infinite_cell.provides_multi",
                    keys.size()).withStyle(ChatFormatting.LIGHT_PURPLE));
            if (Screen.hasShiftDown()) {
                int cap = Math.min(keys.size(), 64);
                for (int i = 0; i < cap; i++) {
                    lines.add(Component.literal("  • ").withStyle(ChatFormatting.DARK_GRAY)
                            .append(keys.get(i).getDisplayName().copy().withStyle(ChatFormatting.WHITE)));
                }
                if (keys.size() > cap) {
                    lines.add(Component.literal("  ... (+" + (keys.size() - cap) + ")")
                            .withStyle(ChatFormatting.GRAY));
                }
            } else {
                lines.add(Tooltips.of(GuiText.PressShiftForFullList));
            }
        }
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return InfiniteResourceTooltipComponent.create(resolveKeys(stack));
    }

    private static final class InfiniteCellInventory implements StorageCell {

        private final ItemStack stack;
        private final List<AEKey> keys;
        private final Set<AEKey> keySet;

        private InfiniteCellInventory(ItemStack stack, List<AEKey> keys) {
            this.stack = stack;
            this.keys = keys;
            this.keySet = keys.isEmpty() ? Collections.emptySet() : new LinkedHashSet<>(keys);
        }

        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            return (what != null && amount > 0L && keySet.contains(what)) ? amount : 0L;
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            return (what != null && amount > 0L && keySet.contains(what)) ? amount : 0L;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            for (AEKey key : keys) {
                out.add(key, InfiniteSupplyHelper.INFINITE_SENTINEL);
            }
        }

        @Override
        public boolean isPreferredStorageFor(AEKey what, IActionSource source) {
            return what != null && keySet.contains(what);
        }

        @Override
        public CellState getStatus() {
            return keys.isEmpty() ? CellState.EMPTY : CellState.TYPES_FULL;
        }

        @Override
        public double getIdleDrain() {
            return 0.0;
        }

        @Override
        public boolean canFitInsideCell() {
            return false;
        }

        @Override
        public Component getDescription() {
            return stack.getHoverName();
        }

        @Override
        public void persist() {
            // Infinite cells do not mutate persisted inventory counts.
        }
    }
}
