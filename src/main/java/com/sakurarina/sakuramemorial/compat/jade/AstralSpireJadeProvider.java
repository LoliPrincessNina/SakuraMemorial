package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireEnergyCellBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireUnitBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;

import java.math.BigInteger;
import java.util.Locale;

/**
 * Jade tooltip provider for the Astral Convergence Spire Controller and ALL tower functional units
 * (Blank, Coolant, Solid/Fluid/Chemical Fuel, and 1E/2E/4E/8E AE &amp; FE Energy Cells).
 * Displays formation state, real-time generation rate (AE/t), overflow-proof {@link BigInteger}
 * AE &amp; FE total energy bars, active coolant tier, and wireless ME network status.
 */
public enum AstralSpireJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "astral_spire_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BlockEntity be = accessor.getBlockEntity();
        AstralSpireControllerBlockEntity ctrl = null;

        if (be instanceof AstralSpireControllerBlockEntity c) {
            ctrl = c;
            data.putBoolean("IsController", true);
        } else if (be instanceof AstralSpireEnergyCellBlockEntity cell) {
            ctrl = cell.getLinkedController();
            data.putBoolean("IsCell", true);
            data.putBoolean("CellIsAe", cell.getTier().isAe());
            data.putBoolean("CellIsGenesis", cell.getTier().isGenesis());
            data.putString("CellStored", cell.getStoredEnergyBig().toString());
            data.putString("CellMax", cell.getCapacityBig().toString());
        } else if (be instanceof AstralSpireUnitBlockEntity unit) {
            ctrl = unit.getLinkedController();
            if (unit.getCoolantTank() != null && !unit.getCoolantTank().isEmpty()) {
                FluidStack fs = unit.getCoolantTank().getFluid();
                data.putString("UnitFluidName", fs.getHoverName().getString());
                data.putInt("UnitFluidAmount", fs.getAmount());
            } else if (unit.getFluidFuelTank() != null && !unit.getFluidFuelTank().isEmpty()) {
                FluidStack fs = unit.getFluidFuelTank().getFluid();
                data.putString("UnitFluidName", fs.getHoverName().getString());
                data.putInt("UnitFluidAmount", fs.getAmount());
            } else if (unit.getChemicalHandler() != null
                    && !unit.getChemicalHandler().isTankEmpty(com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler.INPUT_TANK)) {
                var chem = unit.getChemicalHandler();
                Component cname = chem.getChemicalDisplayName(com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler.INPUT_TANK);
                if (cname != null) {
                    data.putString("UnitFluidName", cname.getString());
                    data.putInt("UnitFluidAmount", (int) Math.min(Integer.MAX_VALUE,
                            chem.getChemicalAmount(com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler.INPUT_TANK)));
                }
            } else if (unit.hasSolidCoolantStored()) {
                var first = unit.getFirstSolidCoolantStack();
                data.putString("UnitSolidName", first.getHoverName().getString());
                data.putInt("UnitSolidCount", unit.getTotalSolidCoolantCount());
            }
            if (unit.getCoolantByproductTank() != null && !unit.getCoolantByproductTank().isEmpty()) {
                FluidStack bp = unit.getCoolantByproductTank().getFluid();
                data.putString("UnitByproductName", bp.getHoverName().getString());
                data.putInt("UnitByproductAmount", bp.getAmount());
            } else if (unit.getChemicalHandler() != null
                    && !unit.getChemicalHandler().isTankEmpty(com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler.OUTPUT_TANK)) {
                var chem = unit.getChemicalHandler();
                Component cname = chem.getChemicalDisplayName(com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler.OUTPUT_TANK);
                if (cname != null) {
                    data.putString("UnitByproductName", cname.getString());
                    data.putInt("UnitByproductAmount", (int) Math.min(Integer.MAX_VALUE,
                            chem.getChemicalAmount(com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler.OUTPUT_TANK)));
                }
            }
        }

        if (ctrl != null) {
            data.putBoolean("HasTower", true);
            data.putBoolean("Formed", ctrl.isFormed());
            data.putBoolean("Online", ctrl.isGridOnline());
            if (ctrl.isFormed()) {
                data.putString("GenRate", ctrl.getCurrentTotalGenAePerTick().toString());
                data.putString("AeStored", ctrl.getTotalAeStored().toString());
                data.putString("AeMax", ctrl.getTotalAeCapacity().toString());
                data.putString("FeStored", ctrl.getTotalFeStored().toString());
                data.putString("FeMax", ctrl.getTotalFeCapacity().toString());
                data.putInt("CoolantRank", ctrl.getActiveCoolantTier().rank());
                data.putBoolean("GenesisCoolantOff", ctrl.isGenesisCoolantDisabled());
                data.putBoolean("AeInfinite", ctrl.isAeInfinite());
                data.putBoolean("FeInfinite", ctrl.isFeInfinite());
                data.putString("ByproductAeAccum", ctrl.getGeneratedAeByproductAccumulator().toString());
                data.putLong("ByproductAeThreshold",
                        Math.max(1_000L, com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSpireByproductAeThreshold()));
                data.putLong("ByproductVoltaicAmt",
                        com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSpireByproductVoltaicAmount());
            } else if (ctrl.getLastFailureReason() != null) {
                data.putString("FailReason", ctrl.getLastFailureReason().getString());
            }
        } else {
            data.putBoolean("HasTower", false);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("HasTower")) {
            return;
        }
        IElementHelper helper = IElementHelper.get();

        // Standalone unlinked energy cell display
        if (!data.getBoolean("HasTower")) {
            if (data.getBoolean("IsCell")) {
                boolean isAe = data.getBoolean("CellIsAe");
                String unit = isAe ? "AE" : "FE";
                if (data.getBoolean("CellIsGenesis")) {
                    tooltip.add(Component.translatable("tooltip.sakuramemorial.spire_cell.infinite", unit)
                            .withStyle(isAe ? ChatFormatting.AQUA : ChatFormatting.GOLD));
                } else {
                    BigInteger stored = AstralSpireEnergyFormat.parseSafe(data.getString("CellStored"));
                    BigInteger max = AstralSpireEnergyFormat.parseSafe(data.getString("CellMax"));
                    float ratio = (float) AstralSpireEnergyFormat.ratio(stored, max);
                    tooltip.add(helper.progress(
                            ratio,
                            Component.translatable("tooltip.sakuramemorial.spire_cell.stored",
                                    AstralSpireCellTier.formatEnergy(stored),
                                    AstralSpireCellTier.formatEnergy(max),
                                    unit,
                                    AstralSpireEnergyFormat.formatPercent(stored, max)),
                            helper.progressStyle().color(isAe ? 0xFF1F7CB8 : 0xFFC46818, isAe ? 0xFF8C46A8 : 0xFFB82828).textColor(0xFFFFFFFF),
                            BoxStyle.getNestedBox(),
                            true
                    ));
                }
            }
            if (data.contains("UnitFluidName")) {
                tooltip.add(Component.literal(data.getString("UnitFluidName") + ": "
                        + String.format(Locale.ROOT, "%,d mB", data.getInt("UnitFluidAmount")))
                        .withStyle(ChatFormatting.AQUA));
            }
            if (data.contains("UnitSolidName")) {
                tooltip.add(Component.literal(data.getString("UnitSolidName") + ": ×"
                        + String.format(Locale.ROOT, "%,d", data.getInt("UnitSolidCount")))
                        .withStyle(ChatFormatting.AQUA));
            }
            if (data.contains("UnitByproductName")) {
                tooltip.add(Component.literal("→ " + data.getString("UnitByproductName") + ": "
                        + String.format(Locale.ROOT, "%,d mB", data.getInt("UnitByproductAmount")))
                        .withStyle(ChatFormatting.GREEN));
            }
            MultiblockJadeHelper.addUnformedOnly(tooltip);
            return;
        }

        boolean formed = data.getBoolean("Formed");
        boolean online = data.getBoolean("Online");
        MultiblockJadeHelper.addFormationHeader(tooltip, formed, data.contains("FailReason") ? data.getString("FailReason") : null);

        if (!formed) {
            return;
        }

        BigInteger genRate = AstralSpireEnergyFormat.parseSafe(data.getString("GenRate"));
        tooltip.add(Component.translatable("gui.sakuramemorial.jade.gen_rate",
                AstralSpireCellTier.formatEnergy(genRate)).withStyle(ChatFormatting.LIGHT_PURPLE));

        if (data.getBoolean("GenesisCoolantOff")) {
            tooltip.add(Component.translatable("gui.sakuramemorial.spire.coolant.disabled_genesis")
                    .withStyle(ChatFormatting.YELLOW));
        } else {
            AstralSpireFuelHelper.CoolantTier coolant = AstralSpireFuelHelper.CoolantTier.fromRank(data.getInt("CoolantRank"));
            tooltip.add(Component.translatable("gui.sakuramemorial.spire.jade.coolant",
                    Component.translatable(coolant.translationKey()),
                    coolant.multiplierLabel()).withStyle(ChatFormatting.AQUA));
        }

        if (data.getBoolean("AeInfinite")) {
            tooltip.add(helper.progress(
                    1.0F,
                    Component.translatable("gui.sakuramemorial.spire.jade.ae_infinite"),
                    helper.progressStyle().color(0xFF1F7CB8, 0xFF8C46A8).textColor(0xFFFFFFFF),
                    BoxStyle.getNestedBox(),
                    true
            ));
        } else {
            BigInteger aeStored = AstralSpireEnergyFormat.parseSafe(data.getString("AeStored"));
            BigInteger aeMax = AstralSpireEnergyFormat.parseSafe(data.getString("AeMax"));
            if (aeMax.signum() > 0) {
                tooltip.add(helper.progress(
                        (float) AstralSpireEnergyFormat.ratio(aeStored, aeMax),
                        Component.translatable("gui.sakuramemorial.spire.jade.ae_total",
                                AstralSpireCellTier.formatEnergy(aeStored),
                                AstralSpireCellTier.formatEnergy(aeMax),
                                AstralSpireEnergyFormat.formatPercent(aeStored, aeMax)),
                        helper.progressStyle().color(0xFF1F7CB8, 0xFF8C46A8).textColor(0xFFFFFFFF),
                        BoxStyle.getNestedBox(),
                        true
                ));
            }
        }

        if (data.getBoolean("FeInfinite")) {
            tooltip.add(helper.progress(
                    1.0F,
                    Component.translatable("gui.sakuramemorial.spire.jade.fe_infinite"),
                    helper.progressStyle().color(0xFFC46818, 0xFFB82828).textColor(0xFFFFFFFF),
                    BoxStyle.getNestedBox(),
                    true
            ));
        } else {
            BigInteger feStored = AstralSpireEnergyFormat.parseSafe(data.getString("FeStored"));
            BigInteger feMax = AstralSpireEnergyFormat.parseSafe(data.getString("FeMax"));
            if (feMax.signum() > 0) {
                tooltip.add(helper.progress(
                        (float) AstralSpireEnergyFormat.ratio(feStored, feMax),
                        Component.translatable("gui.sakuramemorial.spire.jade.fe_total",
                                AstralSpireCellTier.formatEnergy(feStored),
                                AstralSpireCellTier.formatEnergy(feMax),
                                AstralSpireEnergyFormat.formatPercent(feStored, feMax)),
                        helper.progressStyle().color(0xFFC46818, 0xFFB82828).textColor(0xFFFFFFFF),
                        BoxStyle.getNestedBox(),
                        true
                ));
            }
        }

        if (data.contains("UnitFluidName")) {
            tooltip.add(Component.literal(data.getString("UnitFluidName") + ": "
                    + String.format(Locale.ROOT, "%,d mB", data.getInt("UnitFluidAmount")))
                    .withStyle(ChatFormatting.AQUA));
        }
        if (data.contains("UnitSolidName")) {
            tooltip.add(Component.literal(data.getString("UnitSolidName") + ": ×"
                    + String.format(Locale.ROOT, "%,d", data.getInt("UnitSolidCount")))
                    .withStyle(ChatFormatting.AQUA));
        }
        if (data.contains("UnitByproductName")) {
            tooltip.add(Component.literal("→ " + data.getString("UnitByproductName") + ": "
                    + String.format(Locale.ROOT, "%,d mB", data.getInt("UnitByproductAmount")))
                    .withStyle(ChatFormatting.GREEN));
        }

        long voltaicAmt = data.getLong("ByproductVoltaicAmt");
        if (voltaicAmt > 0L) {
            tooltip.add(Component.translatable("gui.sakuramemorial.spire.jade.byproduct",
                    AstralSpireEnergyFormat.format(AstralSpireEnergyFormat.parseSafe(data.getString("ByproductAeAccum"))),
                    AstralSpireEnergyFormat.formatLong(Math.max(1_000L, data.getLong("ByproductAeThreshold"))),
                    AstralSpireEnergyFormat.formatLong(voltaicAmt))
                    .withStyle(ChatFormatting.AQUA));
        }

        MultiblockJadeHelper.addNetworkFooter(tooltip, online);
    }
}
