package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier;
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
import snownee.jade.api.ui.IElementHelper;

import java.math.BigInteger;
import java.util.Locale;

/**
 * Jade tooltip provider for the Permafrost Pantheon Controller and ALL Permafrost Pantheon units.
 */
public enum PermafrostPantheonJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "permafrost_pantheon_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BlockEntity be = accessor.getBlockEntity();
        PermafrostPantheonControllerBlockEntity ctrl = null;

        if (be instanceof PermafrostPantheonControllerBlockEntity c) {
            ctrl = c;
            data.putBoolean("IsController", true);
        } else if (be instanceof PermafrostPantheonUnitBlockEntity unit) {
            ctrl = unit.getLinkedController();
            if (unit.getFluidTank() != null && !unit.getFluidTank().isEmpty()) {
                FluidStack fs = unit.getFluidTank().getFluid();
                data.putString("UnitFluidName", fs.getHoverName().getString());
                data.putInt("UnitFluidAmount", fs.getAmount());
            }
            if (unit.getSlotCapacity() > 0) {
                data.putInt("SelfUsed", unit.getOccupiedSlotCount());
                data.putInt("SelfCap", unit.getSlotCapacity());
            }
        }

        if (ctrl != null) {
            data.putBoolean("HasPantheon", true);
            data.putBoolean("Formed", ctrl.isFormed());
            data.putBoolean("Online", ctrl.isGridOnline());
            if (ctrl.isFormed()) {
                data.putInt("SpeedRank", ctrl.getSpeedTier().rank());
                data.putInt("ParallelRank", ctrl.getParallelTier().rank());
                data.putInt("ThreadRank", ctrl.getThreadTier().rank());
                data.putBoolean("FullFathomless", ctrl.meetsRequirement(
                        com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.FATHOMLESS_STRICT,
                        PermafrostPantheonTier.FATHOMLESS));
                data.putBoolean("FullGenesis", ctrl.meetsRequirement(
                        com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT,
                        PermafrostPantheonTier.GENESIS));
                data.putInt("ActiveThreads", ctrl.getActiveThreadCount());
                data.putString("MaxThreadsStr", PermafrostPantheonTier.formatThreads(ctrl.getEffectiveMaxThreads()));
                data.putInt("PatternUnits", ctrl.getPatternUnitCount());
                data.putInt("PatternUsed", ctrl.getOccupiedPatternCount());
                data.putInt("PatternCap", ctrl.getTotalPatternCapacity());
                data.putInt("ModuleUnits", ctrl.getModuleUnitCount());
                data.putInt("ModuleUsed", ctrl.getOccupiedModuleCount());
                data.putInt("ModuleCap", ctrl.getTotalModuleCapacity());
                data.putInt("CatalystUnits", ctrl.getCatalystUnitCount());
                data.putInt("CatalystUsed", ctrl.getOccupiedCatalystCount());
                data.putInt("CatalystCap", ctrl.getTotalCatalystCapacity());
                data.putString("NetEnergyStored", ctrl.getNetworkEnergyStored().toString());
                data.putString("NetEnergyMax", ctrl.getNetworkEnergyMax().toString());
                data.putString("MinReservedAe", ctrl.getMinReservedAeEnergy().toString());
                data.putString("ByproductCraftAccum", ctrl.getCompletedCraftByproductAccumulator().toString());
                data.putInt("ByproductCraftInterval",
                        Math.max(1, com.sakurarina.sakuramemorial.config.SakuraServerConfig.getPantheonByproductCraftInterval()));
                data.putLong("ByproductDevotionAmt",
                        com.sakurarina.sakuramemorial.config.SakuraServerConfig.getPantheonByproductDevotionAmount());
                data.putBoolean("HasMultUnit", ctrl.hasEffectiveMultiplicationUnit());
                data.putBoolean("HasMatrixUnit", ctrl.hasEffectiveLightningMatrixUnit());
            } else if (ctrl.getLastFailureReason() != null) {
                data.putString("FailReason", ctrl.getLastFailureReason().getString());
            }
        } else {
            data.putBoolean("HasPantheon", false);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("HasPantheon")) {
            return;
        }
        IElementHelper helper = IElementHelper.get();

        if (!data.getBoolean("HasPantheon")) {
            if (data.contains("UnitFluidName")) {
                tooltip.add(Component.literal(data.getString("UnitFluidName") + ": "
                        + String.format(Locale.ROOT, "%,d mB", data.getInt("UnitFluidAmount")))
                        .withStyle(ChatFormatting.AQUA));
            }
            if (data.contains("SelfUsed")) {
                tooltip.add(Component.translatable("gui.sakuramemorial.multiblock.jade.this_unit",
                        data.getInt("SelfUsed"),
                        data.getInt("SelfCap"))
                        .withStyle(ChatFormatting.YELLOW));
            }
            MultiblockJadeHelper.addUnformedOnly(tooltip);
            return;
        }

        boolean formed = data.getBoolean("Formed");
        boolean online = data.getBoolean("Online");
        MultiblockJadeHelper.addFormationHeader(tooltip, formed, data.contains("FailReason") ? data.getString("FailReason") : null);

        if (!formed) {
            if (data.contains("SelfUsed")) {
                tooltip.add(Component.translatable("gui.sakuramemorial.multiblock.jade.this_unit",
                        data.getInt("SelfUsed"),
                        data.getInt("SelfCap"))
                        .withStyle(ChatFormatting.YELLOW));
            }
            return;
        }

        PermafrostPantheonTier spd = PermafrostPantheonTier.byRank(data.getInt("SpeedRank"));
        PermafrostPantheonTier par = PermafrostPantheonTier.byRank(data.getInt("ParallelRank"));
        PermafrostPantheonTier thr = PermafrostPantheonTier.byRank(data.getInt("ThreadRank"));
        tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.stat.speed",
                Component.translatable(spd.translationKey()), spd.formatSpeedDisplay()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.stat.parallel",
                Component.translatable(par.translationKey()), par.formatParallelDisplay()).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.stat.thread",
                Component.translatable(thr.translationKey()),
                data.getInt("ActiveThreads") + "/" + data.getString("MaxThreadsStr")).withStyle(ChatFormatting.AQUA));

        int overallRank = Math.min(spd.rank(), Math.min(par.rank(), thr.rank()));
        PermafrostPantheonTier overallTier = PermafrostPantheonTier.byRank(overallRank);
        boolean fullGenesis = data.getBoolean("FullGenesis");
        boolean fullFathomless = data.getBoolean("FullFathomless");
        if (fullGenesis) {
            tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jade.tier_full_genesis",
                    Component.translatable(overallTier.translationKey())).withStyle(ChatFormatting.GOLD));
        } else if (fullFathomless) {
            tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jade.tier_full_fathomless",
                    Component.translatable(overallTier.translationKey())).withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jade.tier_overall",
                    Component.translatable(overallTier.translationKey())).withStyle(ChatFormatting.YELLOW));
        }

        tooltip.add(Component.translatable("gui.sakuramemorial.multiblock.jade.pattern_units",
                data.getInt("PatternUnits"),
                data.getInt("PatternUsed"),
                data.getInt("PatternCap"))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jade.module_units",
                data.getInt("ModuleUnits"),
                data.getInt("ModuleUsed"),
                data.getInt("ModuleCap"))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jade.catalyst_units",
                data.getInt("CatalystUnits"),
                data.getInt("CatalystUsed"),
                data.getInt("CatalystCap"))
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        if (data.contains("SelfUsed")) {
            tooltip.add(Component.translatable("gui.sakuramemorial.multiblock.jade.this_unit",
                    data.getInt("SelfUsed"),
                    data.getInt("SelfCap"))
                    .withStyle(ChatFormatting.YELLOW));
        }

        if (data.getBoolean("HasMatrixUnit") || data.getBoolean("HasMultUnit")) {
            if (data.getBoolean("HasMatrixUnit")) {
                tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jade.addon_matrix")
                        .withStyle(ChatFormatting.AQUA));
            }
            if (data.getBoolean("HasMultUnit")) {
                tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jade.addon_mult")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }

        BigInteger stored = AstralSpireEnergyFormat.parseSafe(data.getString("NetEnergyStored"));
        BigInteger max = AstralSpireEnergyFormat.parseSafe(data.getString("NetEnergyMax"));
        BigInteger reserved = AstralSpireEnergyFormat.parseSafe(data.getString("MinReservedAe"));
        MultiblockJadeHelper.addNetworkEnergyBar(tooltip, helper, stored, max, reserved);

        if (data.contains("UnitFluidName")) {
            tooltip.add(Component.literal(data.getString("UnitFluidName") + ": "
                    + String.format(Locale.ROOT, "%,d mB", data.getInt("UnitFluidAmount")))
                    .withStyle(ChatFormatting.AQUA));
        }

        long devotionAmt = data.getLong("ByproductDevotionAmt");
        if (devotionAmt > 0L) {
            tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jade.byproduct",
                    AstralSpireEnergyFormat.format(AstralSpireEnergyFormat.parseSafe(data.getString("ByproductCraftAccum"))),
                    Math.max(1, data.getInt("ByproductCraftInterval")),
                    AstralSpireEnergyFormat.formatLong(devotionAmt))
                    .withStyle(ChatFormatting.GOLD));
        }

        MultiblockJadeHelper.addNetworkFooter(tooltip, online);
    }
}
