package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.block.AuthorFumoBlock;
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

    private Component resolveRawName() {
        if (this.getBlock() instanceof AuthorFumoBlock fumo && fumo.getFixedSkinTexture() != null) {
            return fumo.getName();
        }
        return AuthorFumoBlock.resolveRawFumoName();
    }

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return SakuraNameStyle.WONDERLAND_CORE.apply(resolveRawName());
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return SakuraNameStyle.WONDERLAND_CORE.applyDynamic(resolveRawName(), italic);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.author_fumo").withStyle(ChatFormatting.LIGHT_PURPLE));
        super.appendHoverText(stack, ctx, tooltip, flag);
    }
}
