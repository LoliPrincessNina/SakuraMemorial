package com.loliprincessnina.sakuramemorial.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Contract for items with gradient/rainbow display names:
 * <ul>
 *   <li>{@link #getStaticGradientName(ItemStack)} returns a time-independent static gradient
 *       used by {@code Item#getName(ItemStack)} so vanilla's hotbar {@code toolHighlightTimer}
 *       fades out normally instead of resetting every tick.</li>
 *   <li>{@link #getDynamicTooltipName(ItemStack, Component, boolean)} returns the time-animated
 *       flowing name injected into line 0 of client tooltips via {@code ItemTooltipEvent}.</li>
 * </ul>
 */
public interface IDynamicNameItem {

    default boolean hasDynamicName(ItemStack stack) {
        return true;
    }

    Component getStaticGradientName(ItemStack stack);

    Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic);
}
