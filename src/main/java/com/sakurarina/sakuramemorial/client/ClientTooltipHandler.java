package com.sakurarina.sakuramemorial.client;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.sakurarina.sakuramemorial.item.CryoSaberItem;
import com.sakurarina.sakuramemorial.item.IDynamicNameItem;
import com.sakurarina.sakuramemorial.machine.MachineUpgradeStats;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Dynamically appends compatible-machine tooltips to all Sakura Memorial Upgrade Cards
 * and Function Slot Modules / Molds / Presses without hardcoding lists, and wraps overly
 * wide Sakura Memorial tooltip lines cleanly so they never overflow off-screen.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class ClientTooltipHandler {

    private static final String ORIGINAL_MOD_NAME = "AE2: Sakura Memorial";
    private static final int MAX_TOOLTIP_WIDTH_PX = 260;

    private ClientTooltipHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onItemTooltipDynamicName(ItemTooltipEvent event) {
        if (!com.sakurarina.sakuramemorial.config.SakuraClientConfig.isEnableDynamicGradientNames()) {
            return;
        }
        List<Component> tooltip = event.getToolTip();
        if (tooltip.isEmpty()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !(stack.getItem() instanceof IDynamicNameItem dynamicItem) || !dynamicItem.hasDynamicName(stack)) {
            return;
        }
        boolean hasCustomName = stack.has(DataComponents.CUSTOM_NAME);
        Component base = hasCustomName ? stack.get(DataComponents.CUSTOM_NAME) : stack.getItem().getName(stack);
        if (base != null) {
            Component dynamicTitle = dynamicItem.getDynamicTooltipName(stack, base, hasCustomName);
            if (dynamicTitle != null) {
                tooltip.set(0, dynamicTitle);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onItemTooltipWrapLongLines(ItemTooltipEvent event) {
        List<Component> tooltip = event.getToolTip();
        if (tooltip.size() <= 1) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!SakuraMemorial.MOD_ID.equals(id.getNamespace())) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.font == null) {
            return;
        }
        Font font = mc.font;
        String localizedModName = Component.translatable("sakuramemorial.mod_name").getString();
        boolean anyWrapped = false;
        List<Component> wrapped = new ArrayList<>(tooltip.size() + 4);
        for (int i = 0; i < tooltip.size(); i++) {
            Component line = tooltip.get(i);
            if (i == 0 || font.width(line) <= MAX_TOOLTIP_WIDTH_PX) {
                wrapped.add(line);
                continue;
            }
            String plain = ChatFormatting.stripFormatting(line.getString());
            if (plain == null || plain.isBlank()
                    || ORIGINAL_MOD_NAME.equals(plain)
                    || localizedModName.equals(plain)) {
                wrapped.add(line);
                continue;
            }
            boolean hasLeadingIndent = plain.startsWith("  ");
            int wrapWidth = hasLeadingIndent ? MAX_TOOLTIP_WIDTH_PX - 8 : MAX_TOOLTIP_WIDTH_PX;
            List<FormattedText> parts = font.getSplitter().splitLines(line, wrapWidth, Style.EMPTY);
            if (parts.size() <= 1) {
                wrapped.add(line);
                continue;
            }
            anyWrapped = true;
            for (int p = 0; p < parts.size(); p++) {
                MutableComponent segment = Component.empty();
                if (p > 0 && hasLeadingIndent) {
                    segment.append(Component.literal("  "));
                }
                parts.get(p).visit((style, text) -> {
                    segment.append(Component.literal(text).withStyle(style));
                    return Optional.empty();
                }, Style.EMPTY);
                wrapped.add(segment);
            }
        }
        if (anyWrapped) {
            tooltip.clear();
            tooltip.addAll(wrapped);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onItemTooltipModName(ItemTooltipEvent event) {
        List<Component> tooltip = event.getToolTip();
        if (tooltip.isEmpty()) {
            return;
        }
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!SakuraMemorial.MOD_ID.equals(id.getNamespace())) {
            return;
        }
        for (int i = tooltip.size() - 1; i >= Math.max(0, tooltip.size() - 3); i--) {
            Component line = tooltip.get(i);
            String plain = ChatFormatting.stripFormatting(line.getString());
            if (ORIGINAL_MOD_NAME.equals(plain)) {
                MutableComponent localized = Component.translatable("sakuramemorial.mod_name");
                if (!line.getStyle().isEmpty()) {
                    localized.withStyle(line.getStyle());
                } else {
                    localized.withStyle(ChatFormatting.BLUE, ChatFormatting.ITALIC);
                }
                tooltip.set(i, localized);
                break;
            }
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty()) {
            return;
        }
        if (SakuraMachineType.isAe2LtOverloadTnt(stack.getItem())) {
            event.getToolTip().add(Component.translatable(
                    "tooltip.sakuramemorial.module.compatible_machines",
                    SakuraMachineType.SAKURA_REFLUENTOR.getDisplayName().copy().withStyle(ChatFormatting.AQUA)
            ).withStyle(ChatFormatting.GOLD));
            return;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!SakuraMemorial.MOD_ID.equals(id.getNamespace())) {
            return;
        }

        if (stack.is(com.sakurarina.sakuramemorial.item.ModItems.SAKURA_PEARL.get())) {
            event.getToolTip().add(Component.translatable("tooltip.sakuramemorial.sakura_pearl")
                    .withStyle(ChatFormatting.GRAY));
        }

        // 1. Upgrade Cards: dynamically list every machine where isUpgradeAllowed(stack) is true
        if (MachineUpgradeStats.isAeOutputCard(stack) || MachineUpgradeStats.isGeneralUpgradeCard(stack)) {
            List<SakuraMachineType> supported = new ArrayList<>();
            for (SakuraMachineType type : SakuraMachineType.values()) {
                if (type.isUpgradeAllowed(stack)
                        && com.sakurarina.sakuramemorial.item.ModItems.isCompatModuleAvailable(type.getBlock().asItem())) {
                    supported.add(type);
                }
            }
            if (!supported.isEmpty()) {
                if (supported.size() > 6 && !net.minecraft.client.gui.screens.Screen.hasShiftDown()) {
                    event.getToolTip().add(Component.translatable(
                            "tooltip.sakuramemorial.upgrade.supported_machines_collapsed",
                            supported.size()
                    ).withStyle(ChatFormatting.GOLD));
                } else {
                    event.getToolTip().add(Component.translatable("tooltip.sakuramemorial.upgrade.supported_machines")
                            .withStyle(ChatFormatting.GOLD));
                    for (SakuraMachineType type : supported) {
                        event.getToolTip().add(Component.literal("  • ")
                                .append(type.getDisplayName())
                                .withStyle(ChatFormatting.AQUA));
                    }
                }
            }
            return;
        }

        // Skip compatible-machine tooltip for Cryo-Saber, Aurora Bow, Cosmilite Omni-Tool, and Memorial Riuri Armor
        if (stack.getItem() instanceof CryoSaberItem
                || stack.getItem() instanceof com.sakurarina.sakuramemorial.item.AuroraBowItem
                || stack.getItem() instanceof CosmiliteOmniToolItem
                || stack.getItem() instanceof com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem) {
            return;
        }

        // 2. Modules / Molds / Presses: dynamically list every machine where isFunctionItemForDisplay(stack) is true
        List<SakuraMachineType> targetMachines = new ArrayList<>();
        for (SakuraMachineType type : SakuraMachineType.values()) {
            if (type.isFunctionItemForDisplay(stack)) {
                targetMachines.add(type);
            }
        }
        if (!targetMachines.isEmpty()) {
            MutableComponent joined = Component.empty();
            for (int i = 0; i < targetMachines.size(); i++) {
                if (i > 0) {
                    joined.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
                }
                joined.append(targetMachines.get(i).getDisplayName().copy().withStyle(ChatFormatting.AQUA));
            }
            event.getToolTip().add(Component.translatable("tooltip.sakuramemorial.module.compatible_machines", joined)
                    .withStyle(ChatFormatting.GOLD));
        }
    }
}
