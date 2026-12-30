package com.sakurarina.sakuramemorial.item.cell;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.cells.CellState;
import appeng.api.storage.cells.ICellHandler;
import appeng.api.storage.cells.ISaveProvider;
import appeng.api.storage.cells.StorageCell;
import appeng.core.AEConfig;
import appeng.core.localization.GuiText;
import appeng.core.localization.Tooltips;
import appeng.items.storage.StorageCellTooltipComponent;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.item.IDynamicNameItem;
import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Creative-only Sakura Memorial Storage Cell.
 * Dynamically provides infinite quantities of all AEKeys belonging to Sakura Memorial
 * (automatically including any AEKeys added in future updates) and voids inserted mod AEKeys.
 */
public class CreativeSakuraMemorialCellItem extends Item implements IDynamicNameItem {

    public static final ICellHandler CELL_HANDLER = new ICellHandler() {
        @Override
        public boolean isCell(ItemStack is) {
            return !is.isEmpty() && is.getItem() instanceof CreativeSakuraMemorialCellItem;
        }

        @Override
        public @Nullable StorageCell getCellInventory(ItemStack is, @Nullable ISaveProvider host) {
            return isCell(is) ? new CreativeSakuraCellInventory(is) : null;
        }
    };

    private static final int CREATIVE_LED_COLOR = 0xFF77C8;

    public CreativeSakuraMemorialCellItem(Properties properties) {
        super(com.sakurarina.sakuramemorial.item.SakuraNameStyle.STORAGE_CREATIVE.applyTo(properties.stacksTo(1)));
    }

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return SakuraNameStyle.STORAGE_CREATIVE.apply(super.getName(stack));
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return SakuraNameStyle.STORAGE_CREATIVE.applyDynamic(base, italic);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    public static int getColor(ItemStack stack, int tintIndex) {
        return tintIndex == 1 ? CREATIVE_LED_COLOR : 0xFFFFFF;
    }

    public static List<AEKey> collectAllModKeys() {
        return List.copyOf(SakuraMemorialKey.all());
    }

    public static boolean isModKey(@Nullable AEKey key) {
        return key != null && SakuraMemorial.MOD_ID.equals(key.getType().getId().getNamespace());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag advancedTooltips) {
        super.appendHoverText(stack, context, lines, advancedTooltips);
        lines.add(Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".creative_cell.desc")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        lines.add(Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".creative_cell.dynamic")
                .withStyle(ChatFormatting.GRAY));
        List<AEKey> keys = collectAllModKeys();
        if (!keys.isEmpty()) {
            if (Screen.hasShiftDown()) {
                for (AEKey key : keys) {
                    lines.add(Tooltips.of(key.getDisplayName()));
                }
            } else {
                lines.add(Tooltips.of(GuiText.PressShiftForFullList));
            }
        }
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        List<AEKey> keys = collectAllModKeys();
        boolean hasMoreContent = false;
        List<GenericStack> content;
        if (AEConfig.instance().isTooltipShowCellContent()) {
            content = new ArrayList<>(keys.size());
            int maxShown = AEConfig.instance().getTooltipMaxCellContentShown();
            for (AEKey key : keys) {
                content.add(new GenericStack(key, 1));
            }
            if (content.size() > maxShown) {
                hasMoreContent = true;
                content.subList(maxShown, content.size()).clear();
            }
        } else {
            content = Collections.emptyList();
        }
        return Optional.of(new StorageCellTooltipComponent(List.of(), content, hasMoreContent, false));
    }

    private static final class CreativeSakuraCellInventory implements StorageCell {

        private final ItemStack stack;

        private CreativeSakuraCellInventory(ItemStack stack) {
            this.stack = stack;
        }

        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            return isModKey(what) ? amount : 0;
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            return isModKey(what) ? amount : 0;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            for (AEKey key : collectAllModKeys()) {
                out.add(key, InfiniteSupplyHelper.INFINITE_SENTINEL);
            }
        }

        @Override
        public boolean isPreferredStorageFor(AEKey what, IActionSource source) {
            return isModKey(what);
        }

        @Override
        public CellState getStatus() {
            return CellState.TYPES_FULL;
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
            // Creative cell does not persist contents.
        }
    }
}
