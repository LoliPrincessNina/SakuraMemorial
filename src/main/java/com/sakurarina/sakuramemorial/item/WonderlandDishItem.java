package com.sakurarina.sakuramemorial.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Styled Alice in Wonderland meat and culinary dish item. All buffs are attached directly
 * via {@link FoodProperties.Builder#effect} so AppleSkin and tooltips inspect them natively.
 */
public class WonderlandDishItem extends Item {

    private final SakuraNameStyle style;
    @Nullable
    private final String tooltipKey;

    public WonderlandDishItem(SakuraNameStyle style, int stackSize, boolean fireResistant,
                              FoodProperties food, @Nullable String tooltipKey) {
        super(buildProps(style, stackSize, fireResistant, food));
        this.style = style;
        this.tooltipKey = tooltipKey;
    }

    private static Properties buildProps(SakuraNameStyle style, int stackSize, boolean fireResistant,
                                         FoodProperties food) {
        Properties props = new Properties().stacksTo(stackSize).food(food);
        if (fireResistant) {
            props = props.fireResistant();
        }
        return style.applyTo(props);
    }

    @Override
    public Component getName(ItemStack stack) {
        return this.style.apply(super.getName(stack));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (this.tooltipKey != null) {
            tooltip.add(Component.translatable(this.tooltipKey).withStyle(ChatFormatting.GRAY));
        }
    }
}
