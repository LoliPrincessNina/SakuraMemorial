package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneNodeBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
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
 * Jade tooltip provider for the <b>Mnemosyne Athenaeum</b> Core, Units, and Mnemosyne Nodes.
 */
public enum MnemosyneJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BlockEntity be = accessor.getBlockEntity();
        if (be instanceof MnemosyneNodeBlockEntity node) {
            data.putBoolean("IsNode", true);
            data.putInt("FreqId", node.getFrequencyId());
            data.putBoolean("HasLink", node.hasLinkedWirelessPos());
            data.putBoolean("Online", node.isOnlineToCore());
            data.putInt("LocalUsed", node.getLocalUsedChannels());
            data.putInt("PoolCap", node.getClientPoolCap());
            data.putInt("PoolUsed", node.getClientPoolUsed());
            if (!node.getClientFreqName().isEmpty()) {
                data.putString("FreqName", node.getClientFreqName());
            }
            return;
        }
        MnemosyneAthenaeumCoreBlockEntity core = null;
        if (be instanceof MnemosyneAthenaeumCoreBlockEntity c) {
            core = c;
        } else if (be instanceof MnemosyneAthenaeumUnitBlockEntity unit) {
            core = unit.getOwnerCore();
            data.putString("UnitKind", unit.getKind().getId());
            if (unit.getKind() == com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.CHANNEL) {
                data.putInt("FreqId", unit.getChannelFreqId());
            } else if (unit.getKind() == com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.CABIN) {
                data.putString("CabinStatus", unit.getQuantumLink().getStatus().name());
            }
        }
        if (core != null) {
            data.putBoolean("HasCore", true);
            data.putBoolean("Formed", core.isFormed());
            data.putBoolean("Online", core.isGridOnline());
            if (core.isFormed()) {
                data.putBoolean("HasAnchor", core.hasAnchorUnit());
                data.putInt("ChanCap", core.getTotalChannelCapacity());
                data.putDouble("PowerAe", core.getTotalPowerUsageAePerTick());
                data.putString("ReserveAe", core.getMinReservedAeEnergy().toString());
                var grid = core.getMainNode().getGrid();
                if (grid != null) {
                    data.putString("NetEnergyStored",
                            com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.getNetworkAeEnergyStored(grid).toString());
                    data.putString("NetEnergyMax",
                            com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.getNetworkAeEnergyMax(grid).toString());
                }
            } else if (core.getLastFailureReason() != null) {
                data.putString("FailReason", core.getLastFailureReason().getString());
            }
        } else {
            data.putBoolean("HasCore", false);
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (data.getBoolean("IsNode")) {
            if (!data.getBoolean("HasLink")) {
                tooltip.add(Component.translatable("tooltip.sakuramemorial.mnemosyne_node.wireless_unlinked")
                        .withStyle(ChatFormatting.RED));
            }
            tooltip.add(Component.translatable("tooltip.sakuramemorial.mnemosyne_node.freq", data.getInt("FreqId"))
                    .withStyle(ChatFormatting.AQUA));
            if (data.contains("FreqName")) {
                tooltip.add(Component.literal(data.getString("FreqName")).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            tooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.node_pool",
                    data.getInt("PoolUsed"), data.getInt("PoolCap"), data.getInt("LocalUsed"))
                    .withStyle(data.getBoolean("Online") ? ChatFormatting.GREEN : ChatFormatting.RED));
            return;
        }
        if (!data.contains("HasCore")) {
            return;
        }
        if (!data.getBoolean("HasCore")) {
            if (data.contains("FreqId")) {
                tooltip.add(Component.translatable("tooltip.sakuramemorial.mnemosyne_node.freq", data.getInt("FreqId"))
                        .withStyle(ChatFormatting.AQUA));
            }
            if (data.contains("CabinStatus")) {
                tooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.cabin_status", data.getString("CabinStatus"))
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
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

        tooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.jade.channels",
                String.format(java.util.Locale.ROOT, "%,d", data.getInt("ChanCap")))
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("gui.sakuramemorial.planisphere.stat.power",
                String.format(java.util.Locale.ROOT, "%,d", Math.round(data.getDouble("PowerAe"))))
                .withStyle(ChatFormatting.GOLD));
        boolean anchored = data.getBoolean("HasAnchor");
        tooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.anchor_state",
                anchored ? "ON" : "OFF")
                .withStyle(anchored ? ChatFormatting.AQUA : ChatFormatting.DARK_GRAY));

        if (data.contains("NetEnergyStored")) {
            var stored = AstralSpireEnergyFormat.parseSafe(data.getString("NetEnergyStored"));
            var max = AstralSpireEnergyFormat.parseSafe(data.getString("NetEnergyMax"));
            var reserve = AstralSpireEnergyFormat.parseSafe(data.getString("ReserveAe"));
            MultiblockJadeHelper.addNetworkEnergyBar(
                    tooltip, snownee.jade.api.ui.IElementHelper.get(), stored, max, reserve);
        }

        if (data.contains("FreqId")) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.mnemosyne_node.freq", data.getInt("FreqId"))
                    .withStyle(ChatFormatting.AQUA));
        }
        if (data.contains("CabinStatus")) {
            tooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.cabin_status", data.getString("CabinStatus"))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        MultiblockJadeHelper.addNetworkFooter(tooltip, online);
    }
}
