package com.sakurarina.sakuramemorial.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Independent Curios accessory active across all dimensions:
 * Life Ring, Water-Repelling Pearl, and Thermal Tracker.
 */
public class FloriaCurioItem extends Item {

    private final String curioKey;

    public FloriaCurioItem(String curioKey) {
        super(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE));
        this.curioKey = curioKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.floria_curio." + this.curioKey)
                .withStyle(ChatFormatting.AQUA));
        super.appendHoverText(stack, ctx, tooltip, flag);
    }
}
