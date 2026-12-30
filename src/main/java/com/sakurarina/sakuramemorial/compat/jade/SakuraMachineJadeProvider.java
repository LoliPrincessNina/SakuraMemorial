package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.sakurarina.sakuramemorial.machine.MachineUpgradeStats;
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
import snownee.jade.api.ui.IElementHelper;

import java.util.Locale;

/**
 * Jade tooltip provider for all Sakura Memorial machines.
 * Displays:
 * - Installed Function Slot module / mold / press name
 * - Current processing recipe target icon & name
 * - Remaining processing time ("Xt (Y.Ys)") or highlighted 1t overclock text ("⚡ 超頻 · 1t")
 * - Active whitelist summary ("X/16") when whitelist is non-empty
 * - AE2 ME Network online/offline status
 *
 * Energy is displayed natively by Jade's built-in FE energy bar provider via {@code IEnergyStorage}.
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
            if (be.getMachineType().hasFunctionSlot()) {
                data.putBoolean("HasFunctionSlot", true);
                ItemStack fn = be.getFunctionItem();
                if (!fn.isEmpty()) {
                    data.putString("FunctionItemKey", fn.getItem().getDescriptionId());
                }
            }
            data.putInt("Progress", be.getProgress());
            data.putInt("MaxProgress", be.getMaxProgress());
            data.putBoolean("IsWorking", be.isWorking());
            data.putBoolean("ForceOneTick", be.isForceOneTick());
            int whitelistCount = be.getWhitelistActiveCount();
            if (whitelistCount > 0) {
                data.putInt("WhitelistCount", whitelistCount);
                data.putBoolean("WhitelistMatchComponents", be.isWhitelistMatchComponents());
            }
            ItemStack targetItem = be.getActiveTargetItem();
            if (!targetItem.isEmpty()) {
                data.put("TargetItem", targetItem.saveOptional(accessor.getLevel().registryAccess()));
            } else if (!be.getActiveTargetName().isEmpty()) {
                data.putString("TargetName", be.getActiveTargetName());
            }
            data.putBoolean("GridOnline", be.isGridPowered());
            if (be.getMachineType() == com.sakurarina.sakuramemorial.machine.SakuraMachineType.SAKURA_STARBREAKER) {
                String sbStatus = be.getStarbreakerStatusKey();
                if (!sbStatus.isEmpty()) {
                    data.putString("StarbreakerStatusKey", sbStatus);
                }
            }
            if (be.getMachineType() == com.sakurarina.sakuramemorial.machine.SakuraMachineType.SAKURA_GENERATOR) {
                data.putBoolean("IsGenerator", true);
                data.putLong("GenAePerTick", be.getGeneratorAePerTick());
                data.putInt("GenParallel", be.getGeneratorActiveParallel());
                data.putInt("GenBurnTicks", be.getGeneratorRemainingBurnTicks());
                var fl = be.getInputFluidTank().getFluid();
                if (!fl.isEmpty()) {
                    data.putString("GenFluidName", fl.getHoverName().getString());
                    data.putInt("GenFluidAmount", fl.getAmount());
                }
                var cool = be.getInputFluidTank2().getFluid();
                int coolantMultTenths = be.getGeneratorCoolantMultiplierTenths();
                if (!cool.isEmpty() && coolantMultTenths <= 10) {
                    coolantMultTenths = (int) Math.round(
                            com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.getCoolantMultiplier(cool) * 10.0);
                }
                if (coolantMultTenths > 10 || !cool.isEmpty()) {
                    data.putInt("GenCoolantMultTenths", Math.max(10, coolantMultTenths));
                }
            }
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("GridOnline")) {
            return;
        }
        if (data.contains("StarbreakerStatusKey")) {
            tooltip.add(Component.translatable(data.getString("StarbreakerStatusKey"))
                    .withStyle(ChatFormatting.RED));
        }

        if (data.getBoolean("IsGenerator")) {
            long aePerTick = data.getLong("GenAePerTick");
            int parallel = data.getInt("GenParallel");
            int burnTicks = data.getInt("GenBurnTicks");
            tooltip.add(Component.translatable("gui.sakuramemorial.jade.gen_rate",
                    MachineUpgradeStats.formatCompactNumber(aePerTick)).withStyle(ChatFormatting.LIGHT_PURPLE));
            if (data.contains("GenCoolantMultTenths")) {
                int multTenths = data.getInt("GenCoolantMultTenths");
                String multStr = multTenths % 10 == 0
                        ? Integer.toString(multTenths / 10)
                        : String.format(Locale.ROOT, "%.1f", multTenths / 10.0);
                tooltip.add(Component.translatable("gui.sakuramemorial.jade.gen_coolant", multStr)
                        .withStyle(ChatFormatting.AQUA));
            }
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
            boolean online = data.getBoolean("GridOnline");
            tooltip.add(Component.translatable(online
                    ? "gui.sakuramemorial.grid_online"
                    : "gui.sakuramemorial.grid_offline")
                    .withStyle(online ? ChatFormatting.GREEN : ChatFormatting.RED));
            return;
        }

        // 1. Installed Function Module / Mold
        if (data.getBoolean("HasFunctionSlot")) {
            Component moduleText = data.contains("FunctionItemKey")
                    ? Component.translatable(data.getString("FunctionItemKey")).withStyle(ChatFormatting.LIGHT_PURPLE)
                    : Component.translatable("gui.sakuramemorial.jade.none").withStyle(ChatFormatting.GRAY);
            tooltip.add(Component.translatable("gui.sakuramemorial.jade.module", moduleText));
        }

        // 2. Active Recipe Target & Remaining Time (no progress bar)
        int progress = data.getInt("Progress");
        int maxProgress = data.getInt("MaxProgress");
        boolean working = data.getBoolean("IsWorking") || maxProgress > 0;
        boolean forceOneTick = data.getBoolean("ForceOneTick");
        if (working) {
            if (data.contains("TargetItem")) {
                ItemStack target = ItemStack.parseOptional(accessor.getLevel().registryAccess(), data.getCompound("TargetItem"));
                if (!target.isEmpty()) {
                    IElementHelper helper = IElementHelper.get();
                    tooltip.add(Component.translatable("gui.sakuramemorial.jade.recipe_label").withStyle(ChatFormatting.GRAY));
                    tooltip.append(helper.smallItem(target));
                    tooltip.append(target.getHoverName().copy().withStyle(ChatFormatting.WHITE));
                }
            } else if (data.contains("TargetName")) {
                tooltip.add(Component.translatable("gui.sakuramemorial.jade.recipe_text",
                        Component.literal(data.getString("TargetName")).withStyle(ChatFormatting.WHITE))
                        .withStyle(ChatFormatting.GRAY));
            }

            if (forceOneTick) {
                tooltip.add(Component.translatable("gui.sakuramemorial.jade.overclock_1t")
                        .withStyle(ChatFormatting.GOLD));
            } else if (maxProgress > 0) {
                int remaining = Math.max(1, maxProgress - progress);
                String formattedTime = String.format(Locale.ROOT, "%dt (%.1fs)", remaining, remaining / 20.0);
                tooltip.add(Component.translatable("gui.sakuramemorial.jade.remaining_time", formattedTime)
                        .withStyle(ChatFormatting.YELLOW));
            }
        }

        // 3. Active Whitelist Status (only when non-empty)
        int whitelistCount = data.getInt("WhitelistCount");
        if (whitelistCount > 0) {
            boolean matchComponents = !data.contains("WhitelistMatchComponents")
                    || data.getBoolean("WhitelistMatchComponents");
            Component modeTag = Component.translatable(matchComponents
                    ? "gui.sakuramemorial.jade.whitelist_match_components"
                    : "gui.sakuramemorial.jade.whitelist_ignore_components")
                    .withStyle(matchComponents ? ChatFormatting.AQUA : ChatFormatting.YELLOW);
            tooltip.add(Component.translatable(
                    "gui.sakuramemorial.jade.whitelist",
                    whitelistCount,
                    SakuraMachineBlockEntity.WHITELIST_SLOTS
            ).withStyle(ChatFormatting.GREEN).append(" ").append(modeTag));
        }

        // 4. AE2 Network Status
        boolean online = data.getBoolean("GridOnline");
        tooltip.add(Component.translatable(online
                ? "gui.sakuramemorial.grid_online"
                : "gui.sakuramemorial.grid_offline")
                .withStyle(online ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
