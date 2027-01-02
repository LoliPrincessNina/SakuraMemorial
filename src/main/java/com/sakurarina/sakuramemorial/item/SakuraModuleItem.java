package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.client.ClientModuleNameResolver;
import com.sakurarina.sakuramemorial.client.ClientScreenOpener;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.List;

/**
 * Unified item class for the dual-module architecture:
 * - {@code sakuramemorial:blank} ({@code filled = false}): blank module
 * - {@code sakuramemorial:filled} ({@code filled = true}): configured module carrying {@code recipe_group}
 */
public class SakuraModuleItem extends Item {

    private final boolean filled;

    public SakuraModuleItem(boolean filled, Properties properties) {
        super(properties);
        this.filled = filled;
    }

    public boolean isFilledModule() {
        return filled;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown() && player.isCreative()) {
            if (level.isClientSide) {
                ResourceLocation currentGroup = filled ? stack.get(ModDataComponents.RECIPE_GROUP.get()) : null;
                ClientScreenOpener.openModuleConfigScreen(hand, currentGroup);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    public Component getName(ItemStack stack) {
        if (!filled) {
            return SakuraNameStyle.BLANK_MODULE.apply(super.getName(stack));
        }
        ResourceLocation group = stack.get(ModDataComponents.RECIPE_GROUP.get());
        if (group == null) {
            return SakuraNameStyle.FILLED_MODULE.apply(Component.translatable(
                    "item.sakuramemorial.filled.format",
                    Component.translatable("item.sakuramemorial.filled.unset")
            ));
        }
        Component groupName;
        if (FMLEnvironment.dist == Dist.CLIENT) {
            groupName = ClientModuleNameResolver.resolveGroupDisplayName(group);
        } else {
            groupName = Component.translatable(ModuleRecipeGroups.getOverrideTranslationKey(group));
        }
        return SakuraNameStyle.FILLED_MODULE.apply(Component.translatable("item.sakuramemorial.filled.format", groupName));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (!filled) {
            if (FMLEnvironment.dist == Dist.CLIENT && ClientModuleNameResolver.isLocalPlayerCreative()) {
                tooltip.add(Component.translatable("tooltip.sakuramemorial.module.creative_edit_hint")
                        .withStyle(ChatFormatting.GRAY));
            }
            return;
        }
        ResourceLocation group = stack.get(ModDataComponents.RECIPE_GROUP.get());
        if (group == null) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.filled.unset_hint")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        Component modName = FMLEnvironment.dist == Dist.CLIENT
                ? ClientModuleNameResolver.resolveModDisplayName(group.getNamespace())
                : Component.literal(group.getNamespace());
        tooltip.add(Component.translatable("tooltip.sakuramemorial.module.source_mod", modName)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.sakuramemorial.module.recipe_group", group.toString())
                .withStyle(ChatFormatting.GREEN));
    }
}
