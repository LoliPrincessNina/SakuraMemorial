package com.sakurarina.sakuramemorial.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Wearable (Head slot) 3D block item for the Author Fumo plushie.
 */
public class AuthorFumoBlockItem extends SakuraNameStyle.StyledBlockItem implements Equipable {

    public AuthorFumoBlockItem(Block block, Properties properties) {
        super(block, properties, SakuraNameStyle.WONDERLAND_CORE);
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        return EquipmentSlot.HEAD;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.author_fumo").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, ctx, tooltip, flag);
    }
}
