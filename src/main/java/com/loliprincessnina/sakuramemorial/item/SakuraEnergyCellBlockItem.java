package com.loliprincessnina.sakuramemorial.item;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.implementations.items.IAEItemPowerStorage;
import com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellBlock;
import com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier;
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

    public static double getStoredEnergy(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return 0.0;
        }
        return Math.max(0.0, data.copyTag().getDouble(TAG_STORED_AE));
    }

    public static void setStoredEnergy(ItemStack stack, double energy, double maxEnergy) {
        double clamped = Math.max(0.0, Math.min(maxEnergy, energy));
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
            if (clamped <= 0.0) {
                tag.remove(TAG_STORED_AE);
            } else {
                tag.putDouble(TAG_STORED_AE, clamped);
            }
        });
    }

    // ==================== IAEItemPowerStorage ====================

    @Override
    public double injectAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0.0) {
            return 0.0;
        }
        double current = getStoredEnergy(stack);
        double max = tier.getMaxPower();
        double space = Math.max(0.0, max - current);
        double accepted = Math.min(amount, space);
        if (mode == Actionable.MODULATE && accepted > 0.0) {
            setStoredEnergy(stack, current + accepted, max);
        }
        return amount - accepted;
    }

    @Override
    public double extractAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0.0) {
            return 0.0;
        }
        double current = getStoredEnergy(stack);
        double extracted = Math.min(amount, current);
        if (mode == Actionable.MODULATE && extracted > 0.0) {
            setStoredEnergy(stack, current - extracted, tier.getMaxPower());
        }
        return extracted;
    }

    @Override
    public double getAEMaxPower(ItemStack stack) {
        return tier.getMaxPower();
    }

    @Override
    public double getAECurrentPower(ItemStack stack) {
        return getStoredEnergy(stack);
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
        return getStoredEnergy(stack) > 0.0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        double ratio = getStoredEnergy(stack) / Math.max(1.0, tier.getMaxPower());
        return Math.round((float) Mth.clamp(ratio, 0.0, 1.0) * 13.0F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF7EB6;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        double stored = getStoredEnergy(stack);
        double max = tier.getMaxPower();
        double pct = max > 0.0 ? (stored / max) * 100.0 : 0.0;
        tooltipComponents.add(Component.translatable(
                "gui.sakuramemorial.energy_cell.stored",
                SakuraEnergyCellTier.formatEnergyDouble(stored),
                SakuraEnergyCellTier.formatEnergyDouble(max),
                String.format(java.util.Locale.ROOT, "%.1f%%", pct)
        ).withStyle(ChatFormatting.AQUA));
    }
}
