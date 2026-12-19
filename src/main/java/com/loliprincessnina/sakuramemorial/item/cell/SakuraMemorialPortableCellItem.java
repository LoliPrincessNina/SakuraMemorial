package com.loliprincessnina.sakuramemorial.item.cell;

import appeng.items.tools.powered.PortableCellItem;
import appeng.menu.me.common.MEStorageMenu;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKeyType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.function.Supplier;

/**
 * Portable ME Storage Cell (1k ~ 256M) that exclusively whitelists all
 * {@link SakuraMemorialKeyType} AE keys (including any added in future updates).
 */
public class SakuraMemorialPortableCellItem extends PortableCellItem {

    private final SakuraStorageTier sakuraTier;

    public SakuraMemorialPortableCellItem(
            SakuraStorageTier tier,
            Supplier<Item> componentSupplier,
            Properties properties
    ) {
        super(
                SakuraMemorialKeyType.INSTANCE,
                SakuraStorageTier.TOTAL_TYPES,
                MEStorageMenu.PORTABLE_ITEM_CELL_TYPE,
                tier.toAe2StorageTier(componentSupplier),
                properties.stacksTo(1),
                tier.defaultColor()
        );
        this.sakuraTier = tier;
    }

    public SakuraStorageTier getSakuraTier() {
        return sakuraTier;
    }

    @Override
    public Component getName(ItemStack stack) {
        return com.loliprincessnina.sakuramemorial.item.SakuraNameStyle.forStorageTier(sakuraTier).apply(super.getName(stack));
    }

    @Override
    public ResourceLocation getRecipeId() {
        return ResourceLocation.fromNamespaceAndPath(
                SakuraMemorial.MOD_ID,
                "portable_sakura_memorial_cell_" + sakuraTier.suffix()
        );
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag advancedTooltips) {
        super.appendHoverText(stack, context, lines, advancedTooltips);
        lines.add(Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".storage_cell.whitelist")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
