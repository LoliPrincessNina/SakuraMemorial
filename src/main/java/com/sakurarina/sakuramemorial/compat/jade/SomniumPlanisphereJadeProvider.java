package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereUnitBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereTier;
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

import java.util.Locale;

/**
 * Jade tooltip provider for the <b>Somnium Planisphere Controller</b> and all functional ring units.
 */
public enum SomniumPlanisphereJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "somnium_planisphere_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BlockEntity be = accessor.getBlockEntity();
        SomniumPlanisphereControllerBlockEntity ctrl = null;
        if (be instanceof SomniumPlanisphereControllerBlockEntity c) {
            ctrl = c;
        } else if (be instanceof SomniumPlanisphereUnitBlockEntity unit) {
            ctrl = unit.getLinkedController();
        }

        if (ctrl != null) {
            data.putBoolean("HasPlanisphere", true);
            data.putBoolean("Formed", ctrl.isFormed());
            data.putBoolean("Online", ctrl.isGridOnline());
            if (ctrl.isFormed()) {
                data.putString("AvailBytesBig", ctrl.getAvailableStorageBytesBig().toString());
                data.putString("TotalBytesBig", ctrl.getTotalStorageBytesBig().toString());
                data.putBoolean("Infinite", ctrl.isInfiniteStorage());
                data.putBoolean("Genesis", ctrl.isGenesisStorage());
                data.putInt("ParallelRank", ctrl.getParallelTier().rank());
                data.putBoolean("UnlimitedThreads", ctrl.hasUnlimitedThreads());
                data.putInt("ActiveSubs", ctrl.getActiveSubCpuCount());
                data.putDouble("PowerAe", ctrl.getCurrentPowerUsage());
                data.putString("ByproductDispatchAccum", ctrl.getDispatchedBatchAccumulator().toString());
                data.putInt("ByproductDispatchInterval",
                        Math.max(1, com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSomniumByproductDispatchInterval()));
                data.putLong("ByproductCosmicAmt",
                        com.sakurarina.sakuramemorial.config.SakuraServerConfig.getSomniumByproductCosmicAmount());
                var grid = ctrl.getMainNode().getGrid();
                if (grid != null) {
                    data.putString("NetEnergyStored",
                            com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.getNetworkAeEnergyStored(grid).toString());
                    data.putString("NetEnergyMax",
                            com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.getNetworkAeEnergyMax(grid).toString());
                }
            } else if (ctrl.getLastFailureReason() != null) {
                data.putString("FailReason", ctrl.getLastFailureReason().getString());
            }
        } else {
            data.putBoolean("HasPlanisphere", false);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("HasPlanisphere")) {
            return;
        }
        if (!data.getBoolean("HasPlanisphere")) {
            MultiblockJadeHelper.addUnformedOnly(tooltip);
            return;
        }

        boolean formed = data.getBoolean("Formed");
        boolean online = data.getBoolean("Online");
        MultiblockJadeHelper.addFormationHeader(tooltip, formed, data.contains("FailReason") ? data.getString("FailReason") : null);

        if (!formed) {
            return;
        }

        boolean infinite = data.getBoolean("Infinite");
        boolean genesis = data.getBoolean("Genesis");
        String storageStr = genesis
                ? "∞+"
                : (infinite
                ? "∞"
                : (SomniumPlanisphereTier.formatBytes(com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.parseSafe(data.getString("AvailBytesBig")))
                + " / " + SomniumPlanisphereTier.formatBytes(com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.parseSafe(data.getString("TotalBytesBig")))));
        SomniumPlanisphereTier par = SomniumPlanisphereTier.byRank(data.getInt("ParallelRank"));
        String thrMax = data.getBoolean("UnlimitedThreads")
                ? "∞"
                : String.valueOf(SomniumPlanisphereControllerBlockEntity.BASE_MAX_THREADS);

        tooltip.add(Component.translatable("gui.sakuramemorial.planisphere.jade.pool", storageStr)
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.stat.parallel",
                Component.translatable(par.translationKey()),
                SomniumPlanisphereTier.formatParallel(par.parallelCountBig()))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("gui.sakuramemorial.planisphere.jade.threads",
                data.getInt("ActiveSubs") + "/" + thrMax)
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("gui.sakuramemorial.planisphere.stat.power",
                String.format(Locale.ROOT, "%,d", Math.round(data.getDouble("PowerAe"))))
                .withStyle(ChatFormatting.GOLD));

        if (data.contains("NetEnergyStored")) {
            var stored = com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.parseSafe(data.getString("NetEnergyStored"));
            var max = com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.parseSafe(data.getString("NetEnergyMax"));
            MultiblockJadeHelper.addNetworkEnergyBar(
                    tooltip, snownee.jade.api.ui.IElementHelper.get(), stored, max, null);
        }

        long cosmicAmt = data.getLong("ByproductCosmicAmt");
        if (cosmicAmt > 0L) {
            tooltip.add(Component.translatable("gui.sakuramemorial.planisphere.jade.byproduct",
                    com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.format(
                            com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.parseSafe(data.getString("ByproductDispatchAccum"))),
                    Math.max(1, data.getInt("ByproductDispatchInterval")),
                    com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat.formatLong(cosmicAmt))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        MultiblockJadeHelper.addNetworkFooter(tooltip, online);
    }
}
