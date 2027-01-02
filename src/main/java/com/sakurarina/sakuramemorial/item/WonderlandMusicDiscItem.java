package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.sound.ModSounds;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/**
 * Playable Wonderland Music Disc — "Golden Six-O'Clock Waltz".
 */
public class WonderlandMusicDiscItem extends Item {

    public WonderlandMusicDiscItem() {
        super(new Properties()
                .stacksTo(1)
                .fireResistant()
                .rarity(Rarity.RARE)
                .jukeboxPlayable(ModSounds.GOLDEN_SIX_OCLOCK_WALTZ_KEY));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.WONDERLAND_BARRIER.apply(super.getName(stack));
    }
}
