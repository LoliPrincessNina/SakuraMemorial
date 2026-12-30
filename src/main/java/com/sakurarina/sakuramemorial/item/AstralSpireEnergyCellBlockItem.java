package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.block.AstralSpireEnergyCellBlock;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.math.BigInteger;
import java.util.List;

/**
 * BlockItem for the 14 Astral Convergence Spire energy cell tiers (Sakura ~ Genesis AE &amp; FE).
 * Preserves exact 64-bit {@code long} stored energy via {@link ModDataComponents#SPIRE_STORED_ENERGY} for T1–T6;
 * T7 Genesis has nominal {@code BIG_INT} capacity and supplies infinite AE/FE.
 */
public class AstralSpireEnergyCellBlockItem extends BlockItem implements IDynamicNameItem {

    private final AstralSpireCellTier tier;

    public AstralSpireEnergyCellBlockItem(AstralSpireEnergyCellBlock block, Properties properties) {
        super(block, properties);
        this.tier = block.getTier();
    }

    public AstralSpireCellTier getTier() {
        return tier;
    }

    public static long getStoredEnergy(ItemStack stack, AstralSpireCellTier tier) {
        Long val = stack.get(ModDataComponents.SPIRE_STORED_ENERGY.get());
        if (val == null || val <= 0L) {
            return 0L;
        }
        return Math.min(tier.getCapacity(), val);
    }

    public static void setStoredEnergy(ItemStack stack, long energy, AstralSpireCellTier tier) {
        long clamped = Math.max(0L, Math.min(tier.getCapacity(), energy));
        if (clamped <= 0L) {
            stack.remove(ModDataComponents.SPIRE_STORED_ENERGY.get());
        } else {
            stack.set(ModDataComponents.SPIRE_STORED_ENERGY.get(), clamped);
        }
    }

    @Override
    public boolean hasDynamicName(ItemStack stack) {
        return tier.getNameStyle().isRainbow();
    }

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return tier.getNameStyle().apply(super.getName(stack));
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return tier.getNameStyle().applyDynamic(base, italic);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !tier.isGenesis() && getStoredEnergy(stack, tier) > 0L;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        long stored = getStoredEnergy(stack, tier);
        double ratio = (double) stored / (double) Math.max(1L, tier.getCapacity());
        return Math.round((float) Mth.clamp(ratio, 0.0, 1.0) * 13.0F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return tier.getBarColor() & 0x00FFFFFF;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
        if (tier.isGenesis()) {
            tooltipComponents.add(Component.translatable(
                    "tooltip.sakuramemorial.spire_cell.infinite",
                    tier.getUnitSuffix()
            ).withStyle(tier.isAe() ? ChatFormatting.AQUA : ChatFormatting.GOLD));
            tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.spire_cell.genesis_note")
                    .withStyle(ChatFormatting.YELLOW));
        } else {
            long stored = getStoredEnergy(stack, tier);
            BigInteger storedBig = BigInteger.valueOf(stored);
            BigInteger maxBig = tier.getCapacityBig();
            tooltipComponents.add(Component.translatable(
                    "tooltip.sakuramemorial.spire_cell.stored",
                    AstralSpireEnergyFormat.format(storedBig),
                    AstralSpireEnergyFormat.format(maxBig),
                    tier.getUnitSuffix(),
                    AstralSpireEnergyFormat.formatPercent(storedBig, maxBig)
            ).withStyle(tier.isAe() ? ChatFormatting.AQUA : ChatFormatting.GOLD));
            if (tier.isFathomless()) {
                tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.spire_cell.long_exact",
                        String.format(java.util.Locale.ROOT, "%,d", Long.MAX_VALUE),
                        tier.getUnitSuffix())
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
        if (tier.isGenesis()) {
            tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.spire_cell.exclusive_hint",
                    tier.getUnitSuffix())
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
