package com.loliprincessnina.sakuramemorial.compat.jade;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.loliprincessnina.sakuramemorial.machine.MachineUpgradeStats;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;

/**
 * Jade tooltip provider for all 8 non-drive Sakura Memorial machines.
 * Displays:
 * - Installed Function Slot module / mold / press name
 * - Processing progress bar (%)
 * - Energy stored / capacity (compact K/M/G AE format)
 * - AE2 ME Network online/offline status
 */
public enum SakuraMachineJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "machine_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof SakuraMachineBlockEntity be) {
            ItemStack fn = be.getFunctionItem();
            if (!fn.isEmpty()) {
                data.putString("FunctionItemKey", fn.getItem().getDescriptionId());
            }
            data.putInt("Progress", be.getProgress());
            data.putInt("MaxProgress", be.getMaxProgress());
            data.putLong("StoredEnergy", be.getStoredEnergy());
            data.putLong("MaxEnergy", be.getMaxEnergy());
            data.putBoolean("GridOnline", be.isGridPowered());
            String activeCat = be.getActiveRecipeCategoryKey();
            if (!activeCat.isEmpty()) {
                data.putString("ActiveCategoryKey", activeCat);
            }
            if (be.getMachineType() == com.loliprincessnina.sakuramemorial.machine.SakuraMachineType.SAKURA_GENERATOR) {
                data.putBoolean("IsGenerator", true);
                data.putLong("GenAePerTick", be.getGeneratorAePerTick());
                data.putInt("GenParallel", be.getGeneratorActiveParallel());
                data.putInt("GenBurnTicks", be.getGeneratorRemainingBurnTicks());
                var fl = be.getInputFluidTank().getFluid();
                if (!fl.isEmpty()) {
                    data.putString("GenFluidName", fl.getHoverName().getString());
                    data.putInt("GenFluidAmount", fl.getAmount());
                }
            }
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("MaxEnergy")) {
            return;
        }

        if (data.getBoolean("IsGenerator")) {
            long aePerTick = data.getLong("GenAePerTick");
            int parallel = data.getInt("GenParallel");
            int burnTicks = data.getInt("GenBurnTicks");
            tooltip.add(Component.translatable("gui.sakuramemorial.jade.gen_rate",
                    MachineUpgradeStats.formatCompactNumber(aePerTick)).withStyle(ChatFormatting.LIGHT_PURPLE));
            if (parallel > 0) {
                tooltip.add(Component.translatable("gui.sakuramemorial.jade.gen_parallel", parallel)
                        .withStyle(ChatFormatting.GOLD));
                tooltip.add(Component.translatable("gui.sakuramemorial.jade.gen_burn", burnTicks)
                        .withStyle(ChatFormatting.YELLOW));
            }
            if (data.contains("GenFluidName")) {
                tooltip.add(Component.translatable("gui.sakuramemorial.jade.gen_fluid",
                        data.getString("GenFluidName"),
                        MachineUpgradeStats.formatCompactNumber(data.getInt("GenFluidAmount"))).withStyle(ChatFormatting.AQUA));
            }
            long stored = data.getLong("StoredEnergy");
            long max = Math.max(1L, data.getLong("MaxEnergy"));
            tooltip.add(Component.translatable(
                    "gui.sakuramemorial.energy",
                    MachineUpgradeStats.formatCompactNumber(stored),
                    MachineUpgradeStats.formatCompactNumber(max)
            ).withStyle(ChatFormatting.AQUA));
            return;
        }

        // 1. Installed Function Module / Mold
        Component moduleText = data.contains("FunctionItemKey")
                ? Component.translatable(data.getString("FunctionItemKey")).withStyle(ChatFormatting.LIGHT_PURPLE)
                : Component.translatable("gui.sakuramemorial.jade.none").withStyle(ChatFormatting.GRAY);
        tooltip.add(Component.translatable("gui.sakuramemorial.jade.module", moduleText));

        // 1b. Active Recipe Category (or Idle when not processing)
        if (data.contains("ActiveCategoryKey")) {
            Component catName = Component.translatable(data.getString("ActiveCategoryKey")).withStyle(ChatFormatting.GOLD);
            tooltip.add(Component.translatable("gui.sakuramemorial.jade.active_recipe", catName));
        } else {
            tooltip.add(Component.translatable("gui.sakuramemorial.jade.idle").withStyle(ChatFormatting.GRAY));
        }

        // 2. Progress Bar (%)
        int progress = data.getInt("Progress");
        int maxProgress = data.getInt("MaxProgress");
        if (maxProgress > 0) {
            float ratio = Math.max(0.0F, Math.min(1.0F, progress / (float) maxProgress));
            int pct = Math.round(ratio * 100.0F);
            IElementHelper helper = IElementHelper.get();
            tooltip.add(helper.progress(
                    ratio,
                    Component.translatable("gui.sakuramemorial.jade.progress", pct + "%"),
                    helper.progressStyle().color(0xFFFF7EB6, 0xFF7B5CD6),
                    BoxStyle.getNestedBox(),
                    true
            ));
        }

        // 3. Energy Stored / Capacity
        long stored = data.getLong("StoredEnergy");
        long max = Math.max(1L, data.getLong("MaxEnergy"));
        tooltip.add(Component.translatable(
                "gui.sakuramemorial.energy",
                MachineUpgradeStats.formatCompactNumber(stored),
                MachineUpgradeStats.formatCompactNumber(max)
        ).withStyle(ChatFormatting.AQUA));

        // 4. AE2 Network Status
        boolean online = data.getBoolean("GridOnline");
        tooltip.add(Component.translatable(online
                ? "gui.sakuramemorial.grid_online"
                : "gui.sakuramemorial.grid_offline")
                .withStyle(online ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
