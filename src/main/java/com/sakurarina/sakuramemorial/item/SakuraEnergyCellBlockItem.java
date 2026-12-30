package com.sakurarina.sakuramemorial.item;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.implementations.items.IAEItemPowerStorage;
import com.sakurarina.sakuramemorial.block.SakuraEnergyCellBlock;
import com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import java.util.List;

/**
 * BlockItem for 4-tier Sakura Memorial Energy Cells.
 * Implements {@link IAEItemPowerStorage} so Omni Galvanizer and AE2 Charger can charge them directly.
 */
public class SakuraEnergyCellBlockItem extends BlockItem implements IAEItemPowerStorage, IDynamicNameItem {

    private static final String TAG_STORED_AE = "SakuraCellEnergy";
    private final SakuraEnergyCellTier tier;

    public SakuraEnergyCellBlockItem(SakuraEnergyCellBlock block, Properties properties) {
        super(block, properties);
        this.tier = block.getTier();
    }

    @Override
    public boolean hasDynamicName(ItemStack stack) {
        return SakuraNameStyle.forEnergyCell(tier).isRainbow();
    }

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return SakuraNameStyle.forEnergyCell(tier).apply(super.getName(stack));
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return SakuraNameStyle.forEnergyCell(tier).applyDynamic(base, italic);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    public static long getStoredEnergyLong(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return 0L;
        }
        var tag = data.copyTag();
        if (tag.contains(TAG_STORED_AE, net.minecraft.nbt.Tag.TAG_LONG)) {
            return Math.max(0L, tag.getLong(TAG_STORED_AE));
        }
        return Math.max(0L, Math.round(tag.getDouble(TAG_STORED_AE)));
    }

    public static double getStoredEnergy(ItemStack stack) {
        return (double) getStoredEnergyLong(stack);
    }

    public static void setStoredEnergyLong(ItemStack stack, long energy, long maxEnergy) {
        long clamped = Math.max(0L, Math.min(maxEnergy, energy));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (clamped <= 0L) {
                tag.remove(TAG_STORED_AE);
            } else {
                tag.putLong(TAG_STORED_AE, clamped);
            }
        });
    }

    public static void setStoredEnergy(ItemStack stack, double energy, double maxEnergy) {
        setStoredEnergyLong(stack, Math.round(energy), Math.round(maxEnergy));
    }

    // ==================== IAEItemPowerStorage ====================

    @Override
    public double injectAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0.0) {
            return 0.0;
        }
        long current = getStoredEnergyLong(stack);
        long max = tier.getMaxPowerLong();
        long space = Math.max(0L, max - current);
        long req = amount >= (double) Long.MAX_VALUE ? Long.MAX_VALUE : Math.round(amount);
        long accepted = Math.min(req, space);
        if (mode == Actionable.MODULATE && accepted > 0L) {
            setStoredEnergyLong(stack, current + accepted, max);
        }
        return Math.max(0.0, amount - accepted);
    }

    @Override
    public double extractAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0.0) {
            return 0.0;
        }
        long current = getStoredEnergyLong(stack);
        long req = amount >= (double) Long.MAX_VALUE ? Long.MAX_VALUE : Math.round(amount);
        long extracted = Math.min(req, current);
        if (mode == Actionable.MODULATE && extracted > 0L) {
            setStoredEnergyLong(stack, current - extracted, tier.getMaxPowerLong());
        }
        return (double) extracted;
    }

    @Override
    public double getAEMaxPower(ItemStack stack) {
        return tier.getMaxPower();
    }

    @Override
    public double getAECurrentPower(ItemStack stack) {
        return (double) getStoredEnergyLong(stack);
    }

    @Override
    public AccessRestriction getPowerFlow(ItemStack stack) {
        return AccessRestriction.READ_WRITE;
    }

    @Override
    public double getChargeRate(ItemStack stack) {
        return Math.max(10_000.0, tier.getMaxPower() / 200.0);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getStoredEnergyLong(stack) > 0L;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        double ratio = (double) getStoredEnergyLong(stack) / Math.max(1.0, tier.getMaxPower());
        return Math.round((float) Mth.clamp(ratio, 0.0, 1.0) * 13.0F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF7EB6;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        long stored = getStoredEnergyLong(stack);
        long max = tier.getMaxPowerLong();
        double pct = max > 0L ? ((double) stored / (double) max) * 100.0 : 0.0;
        tooltipComponents.add(Component.translatable(
                "gui.sakuramemorial.energy_cell.stored",
                SakuraEnergyCellTier.formatEnergyLong(stored),
                SakuraEnergyCellTier.formatEnergyLong(max),
                String.format(java.util.Locale.ROOT, "%.1f%%", pct)
        ).withStyle(ChatFormatting.AQUA));
    }
}
