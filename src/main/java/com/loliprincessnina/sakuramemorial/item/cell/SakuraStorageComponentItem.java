package com.loliprincessnina.sakuramemorial.item.cell;

import appeng.api.implementations.items.IStorageComponent;
import com.loliprincessnina.sakuramemorial.item.SakuraNameStyle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Sakura Memorial Storage Component (1k ~ 256M).
 */
public class SakuraStorageComponentItem extends Item implements IStorageComponent {

    private final SakuraStorageTier tier;

    public SakuraStorageComponentItem(SakuraStorageTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public SakuraStorageTier getTier() {
        return tier;
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.forStorageTier(tier).apply(super.getName(stack));
    }

    @Override
    public int getBytes(ItemStack is) {
        return tier.bytes();
    }

    @Override
    public boolean isStorageComponent(ItemStack is) {
        return true;
    }
}
