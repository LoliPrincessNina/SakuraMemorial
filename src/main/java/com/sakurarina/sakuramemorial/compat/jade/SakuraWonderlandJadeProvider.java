package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandUnitBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandTier;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade tooltip provider for <b>Sakura Wonderland Core</b> and all Wonderland functional units.
 */
public enum SakuraWonderlandJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sakura_wonderland_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BlockEntity be = accessor.getBlockEntity();
        SakuraWonderlandCoreBlockEntity core = null;
        if (be instanceof SakuraWonderlandCoreBlockEntity c) {
            core = c;
        } else if (be instanceof SakuraWonderlandUnitBlockEntity unit) {
            core = unit.getLinkedCore();
            if (unit.getUnitKind() == SakuraWonderlandUnitKind.PATTERN) {
                data.putInt("SelfUsed", unit.getOccupiedPatternCount());
                data.putInt("SelfCap", SakuraWonderlandUnitBlockEntity.PATTERN_SLOTS);
            }
        }

        if (core != null) {
            data.putBoolean("HasWonderland", true);
            data.putBoolean("Formed", core.isFormed());
            data.putBoolean("Online", core.isGridOnline());
            if (core.isFormed()) {
                data.putInt("SpeedRank", core.getSpeedTier().rank());
                data.putInt("ParallelRank", core.getParallelTier().rank());
                data.putInt("ThreadRank", core.getThreadTier().rank());
                data.putBoolean("HasUpload", core.hasUploadUnit());
                data.putBoolean("CatEnabled", core.isCatalysisEnabled());
                data.putBoolean("CatActive", core.isCatalysisCurrentlyActive());
                data.putBoolean("CatDisabled",
                        com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandCatalysisRimeCost() <= 0L);
                data.putInt("PatternUnits", core.getPatternUnitCount());
                data.putInt("StoredPatterns", core.getTotalStoredPatternCount());
                data.putInt("ValidPatterns", core.getValidPatternCount());
                data.putInt("PatternCap", core.getTotalPatternCapacity());
                data.putInt("IllegalPatterns", core.getIllegalPatternCount());
                data.putInt("ActiveThreads", core.getActiveThreadCount());
                data.putInt("ByproductAcc", core.getCompletedCraftAccumulator());
                data.putInt("ByproductCraftInterval",
                        Math.max(1, com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandByproductCraftInterval()));
                data.putLong("ByproductSakuraAmt",
                        com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWonderlandByproductSakuraAmount());
                data.putBoolean("TransferActive", core.isTransferInProgress());
                if (core.isTransferInProgress()) {
                    data.putInt("TransferDone", core.getTransferDoneCount());
                    data.putInt("TransferTotal", core.getTransferTotalCount());
                }
                data.putString("NetEnergyStored", core.getNetworkEnergyStored().toString());
                data.putString("NetEnergyMax", core.getNetworkEnergyMax().toString());
                data.putString("MinReserveAe", core.getMinReservedAeEnergy().toString());
            } else if (core.getLastFailureReason() != null) {
                data.putString("FailReason", core.getLastFailureReason().getString());
            }
        } else {
            data.putBoolean("HasWonderland", false);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("HasWonderland")) {
            return;
        }
        if (!data.getBoolean("HasWonderland")) {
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

        boolean catEnabled = data.getBoolean("CatEnabled");
        boolean catActive = data.getBoolean("CatActive");
        SakuraWonderlandTier spd = SakuraWonderlandTier.byRank(data.getInt("SpeedRank"));
        SakuraWonderlandTier par = SakuraWonderlandTier.byRank(data.getInt("ParallelRank"));
        SakuraWonderlandTier thr = SakuraWonderlandTier.byRank(data.getInt("ThreadRank"));

        SakuraWonderlandTier effSpd = catActive ? spd.catalyzed() : spd;
        SakuraWonderlandTier effPar = catActive ? par.catalyzed() : par;
        SakuraWonderlandTier effThr = catActive ? thr.catalyzed() : thr;
        ChatFormatting tierColor = catActive ? ChatFormatting.AQUA : ChatFormatting.GREEN;

        tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.stat.speed",
                Component.translatable(effSpd.translationKey()), effSpd.formatSpeedDisplay()).withStyle(tierColor));
        tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.stat.parallel",
                Component.translatable(effPar.translationKey()), effPar.formatParallelDisplay()).withStyle(tierColor));
        tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.stat.thread",
                Component.translatable(effThr.translationKey()),
                data.getInt("ActiveThreads") + "/" + effThr.formatThreadsDisplay()).withStyle(tierColor));

        if (data.getBoolean("CatDisabled")) {
            tooltip.add(Component.translatable("gui.sakuramemorial.wonderland.catalysis.disabled")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else if (!catEnabled) {
            tooltip.add(Component.translatable("gui.sakuramemorial.wonderland.catalysis.off")
                    .withStyle(ChatFormatting.GRAY));
        } else if (catActive) {
            tooltip.add(Component.translatable("gui.sakuramemorial.wonderland.catalysis.on")
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("gui.sakuramemorial.wonderland.catalysis.on")
                    .withStyle(ChatFormatting.YELLOW));
        }

        tooltip.add(Component.translatable("gui.sakuramemorial.multiblock.jade.pattern_units",
                data.getInt("PatternUnits"),
                data.getInt("StoredPatterns"),
                data.getInt("PatternCap")
        ).withStyle(ChatFormatting.LIGHT_PURPLE));

        if (data.getBoolean("TransferActive")) {
            int done = data.getInt("TransferDone");
            int total = Math.max(1, data.getInt("TransferTotal"));
            String pct = String.format(java.util.Locale.ROOT, "%.2f", Math.min(100.0, done * 100.0 / total));
            tooltip.add(Component.translatable("gui.sakuramemorial.wonderland.transfer.progress",
                    done, total, pct).withStyle(ChatFormatting.AQUA));
        }

        if (data.contains("SelfUsed")) {
            tooltip.add(Component.translatable("gui.sakuramemorial.multiblock.jade.this_unit",
                    data.getInt("SelfUsed"),
                    data.getInt("SelfCap"))
                    .withStyle(ChatFormatting.YELLOW));
        }

        int illegal = data.getInt("IllegalPatterns");
        if (illegal > 0) {
            tooltip.add(Component.translatable("gui.sakuramemorial.wonderland.jade.illegal", illegal)
                    .withStyle(ChatFormatting.RED));
        }

        if (data.contains("NetEnergyStored")) {
            java.math.BigInteger stored = AstralSpireEnergyFormat.parseSafe(data.getString("NetEnergyStored"));
            java.math.BigInteger max = AstralSpireEnergyFormat.parseSafe(data.getString("NetEnergyMax"));
            java.math.BigInteger reserve = AstralSpireEnergyFormat.parseSafe(data.getString("MinReserveAe"));
            MultiblockJadeHelper.addNetworkEnergyBar(
                    tooltip, snownee.jade.api.ui.IElementHelper.get(), stored, max, reserve);
        }

        long sakuraAmt = data.getLong("ByproductSakuraAmt");
        if (sakuraAmt > 0L) {
            tooltip.add(Component.translatable("gui.sakuramemorial.wonderland.jade.byproduct",
                    data.getInt("ByproductAcc"),
                    Math.max(1, data.getInt("ByproductCraftInterval")),
                    AstralSpireEnergyFormat.formatLong(sakuraAmt)
            ).withStyle(ChatFormatting.GOLD));
        }

        MultiblockJadeHelper.addNetworkFooter(tooltip, online);
    }
}
