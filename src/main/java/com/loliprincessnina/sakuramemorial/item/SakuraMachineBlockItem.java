package com.loliprincessnina.sakuramemorial.item;

import com.loliprincessnina.sakuramemorial.block.SakuraMachineBlock;
import com.loliprincessnina.sakuramemorial.machine.MachineUpgradeStats;
import com.loliprincessnina.sakuramemorial.machine.RedstoneControlMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.machine.SideIoMode;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.fluids.FluidStack;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Custom BlockItem for all Sakura Memorial machines.
 * Preserves full machine NBT via {@link DataComponents#BLOCK_ENTITY_DATA} and displays
 * a compact summary by default with full internal contents & settings on Shift.
 */
public class SakuraMachineBlockItem extends BlockItem {

    private static final int MAX_ITEM_LINES = 8;
    private static final String[] ITEM_HANDLER_KEYS = {
            "FunctionSlot",
            "DreamweaverSpecialSlots",
            "BatterySlot",
            "UpgradeItems",
            "InputItems",
            "CatalystItems",
            "OutputItems"
    };
    private static final String[] FLUID_TANK_KEYS = {
            "InputFluid",
            "InputFluid2",
            "OutputFluid",
            "OutputFluid2"
    };

    private final SakuraMachineType machineType;

    public SakuraMachineBlockItem(SakuraMachineBlock block, Properties properties) {
        super(block, properties);
        this.machineType = block.getMachineType();
    }

    public SakuraMachineType getMachineType() {
        return machineType;
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.forMachine(machineType).apply(super.getName(stack));
    }

    public static boolean hasSavedMachineData(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof SakuraMachineBlockItem)) {
            return false;
        }
        CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data != null && !data.isEmpty();
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return hasSavedMachineData(stack) ? 1 : super.getMaxStackSize(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.sakuramemorial." + machineType.getId())
                .withStyle(ChatFormatting.GRAY));
        CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null || data.isEmpty()) {
            return;
        }
        CompoundTag tag = data.copyTag();

        // 1. Default compact view: Energy (if > 0), Saved Config badge, Whitelist count (if non-empty)
        long storedEnergy = Math.max(0L, tag.getLong("StoredEnergy"));
        long maxEnergy = Math.max(MachineUpgradeStats.BASE_ENERGY_CAPACITY, tag.getLong("MaxEnergy"));
        if (storedEnergy > 0L) {
            tooltip.add(Component.translatable(
                    "gui.sakuramemorial.energy",
                    MachineUpgradeStats.formatCompactNumber(storedEnergy),
                    MachineUpgradeStats.formatCompactNumber(maxEnergy)
            ).withStyle(ChatFormatting.AQUA));
        }

        tooltip.add(Component.translatable("tooltip.sakuramemorial.machine.saved_config")
                .withStyle(ChatFormatting.LIGHT_PURPLE));

        int whitelistCount = countWhitelistEntries(tag);
        if (whitelistCount > 0) {
            tooltip.add(Component.translatable(
                    "tooltip.sakuramemorial.machine.whitelist_count",
                    whitelistCount,
                    16
            ).withStyle(ChatFormatting.GOLD));
        }

        if (!flag.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.machine.hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY));
            return;
        }

        // 2. Shift expanded details: Redstone mode, Auto-Balance, IO summary, internal items & fluids
        RedstoneControlMode redstoneMode = RedstoneControlMode.byId(tag.getInt("RedstoneMode"));
        tooltip.add(Component.translatable(
                "gui.sakuramemorial.redstone.title",
                redstoneMode.getDisplayName()
        ).withStyle(ChatFormatting.GRAY));

        if (machineType.supportsAutoBalance()) {
            boolean autoBalance = tag.getBoolean("AutoBalance");
            tooltip.add(Component.translatable(
                    autoBalance ? "gui.sakuramemorial.auto_balance.on" : "gui.sakuramemorial.auto_balance.off"
            ).withStyle(autoBalance ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        }

        boolean autoInput = tag.getBoolean("AutoInput");
        boolean autoOutput = tag.getBoolean("AutoOutput");
        int configuredSides = countConfiguredSides(tag);
        if (autoInput || autoOutput || configuredSides > 0) {
            tooltip.add(Component.translatable(
                    "tooltip.sakuramemorial.machine.io_summary",
                    configuredSides,
                    Component.translatable(autoInput
                            ? "tooltip.sakuramemorial.common.on"
                            : "tooltip.sakuramemorial.common.off"),
                    Component.translatable(autoOutput
                            ? "tooltip.sakuramemorial.common.on"
                            : "tooltip.sakuramemorial.common.off")
            ).withStyle(ChatFormatting.GRAY));
        }

        HolderLookup.Provider registries = context.registries();
        if (registries == null) {
            return;
        }

        NumberFormat intFmt = NumberFormat.getIntegerInstance(Locale.ROOT);

        // Internal items (includes Sakura Placeholder, modules, upgrades, battery, inputs, catalysts, outputs)
        List<ItemEntry> items = collectStoredItems(tag, registries);
        if (!items.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.machine.stored_items")
                    .withStyle(ChatFormatting.YELLOW));
            int shown = Math.min(items.size(), MAX_ITEM_LINES);
            for (int i = 0; i < shown; i++) {
                ItemEntry entry = items.get(i);
                tooltip.add(Component.literal("  • ")
                        .append(entry.name())
                        .append(Component.literal(" ×" + intFmt.format(entry.count())).withStyle(ChatFormatting.WHITE))
                        .withStyle(ChatFormatting.GRAY));
            }
            if (items.size() > shown) {
                tooltip.add(Component.translatable(
                        "tooltip.sakuramemorial.machine.more_entries",
                        items.size() - shown
                ).withStyle(ChatFormatting.DARK_GRAY));
            }
        }

        // Internal fluids
        List<FluidStack> fluids = collectStoredFluids(tag, registries);
        if (!fluids.isEmpty()) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.machine.stored_fluids")
                    .withStyle(ChatFormatting.AQUA));
            for (FluidStack fluid : fluids) {
                tooltip.add(Component.literal("  • ")
                        .append(fluid.getHoverName())
                        .append(Component.literal(": " + intFmt.format(fluid.getAmount()) + " mB")
                                .withStyle(ChatFormatting.WHITE))
                        .withStyle(ChatFormatting.GRAY));
            }
        }
    }

    private record ItemEntry(Component name, long count) {
    }

    private static int countWhitelistEntries(CompoundTag tag) {
        if (!tag.contains("WhitelistItems", Tag.TAG_COMPOUND)) {
            return 0;
        }
        ListTag list = tag.getCompound("WhitelistItems").getList("Items", Tag.TAG_COMPOUND);
        return list.size();
    }

    private static int countConfiguredSides(CompoundTag tag) {
        if (!tag.contains("SideIo", Tag.TAG_BYTE_ARRAY)) {
            return 0;
        }
        byte[] bytes = tag.getByteArray("SideIo");
        int count = 0;
        for (byte b : bytes) {
            if (SideIoMode.byId(b) != SideIoMode.NONE) {
                count++;
            }
        }
        return count;
    }

    private static List<ItemEntry> collectStoredItems(CompoundTag tag, HolderLookup.Provider registries) {
        Map<String, ItemEntry> merged = new LinkedHashMap<>();
        for (String key : ITEM_HANDLER_KEYS) {
            if (!tag.contains(key, Tag.TAG_COMPOUND)) {
                continue;
            }
            ListTag list = tag.getCompound(key).getList("Items", Tag.TAG_COMPOUND);
            for (int i = 0; i < list.size(); i++) {
                CompoundTag itemTag = list.getCompound(i);
                ItemStack parsed;
                int count;
                if (itemTag.contains("Item", Tag.TAG_COMPOUND)) {
                    parsed = ItemStack.parse(registries, itemTag.getCompound("Item")).orElse(ItemStack.EMPTY);
                    count = itemTag.getInt("RealCount");
                    if (count <= 0) {
                        count = parsed.getCount();
                    }
                } else {
                    parsed = ItemStack.parse(registries, itemTag).orElse(ItemStack.EMPTY);
                    count = parsed.getCount();
                }
                if (!parsed.isEmpty() && count > 0) {
                    Component hover = parsed.getHoverName();
                    String mergeKey = hover.getString();
                    ItemEntry existing = merged.get(mergeKey);
                    if (existing != null) {
                        merged.put(mergeKey, new ItemEntry(existing.name(), existing.count() + count));
                    } else {
                        merged.put(mergeKey, new ItemEntry(hover, count));
                    }
                }
            }
        }
        return new ArrayList<>(merged.values());
    }

    private static List<FluidStack> collectStoredFluids(CompoundTag tag, HolderLookup.Provider registries) {
        List<FluidStack> fluids = new ArrayList<>();
        for (String key : FLUID_TANK_KEYS) {
            if (!tag.contains(key, Tag.TAG_COMPOUND)) {
                continue;
            }
            CompoundTag tankTag = tag.getCompound(key);
            if (!tankTag.contains("Fluid", Tag.TAG_COMPOUND)) {
                continue;
            }
            FluidStack fluid = FluidStack.parseOptional(registries, tankTag.getCompound("Fluid"));
            if (!fluid.isEmpty()) {
                fluids.add(fluid);
            }
        }
        return fluids;
    }
}
