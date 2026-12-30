package com.sakurarina.sakuramemorial.compat.mysticalagriculture;

import com.blakebr0.mysticalagriculture.api.IMysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.MysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.api.crop.CropTextures;
import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import com.blakebr0.mysticalagriculture.api.crop.CropType;
import com.blakebr0.mysticalagriculture.api.lib.LazyIngredient;
import com.blakebr0.mysticalagriculture.api.lib.PluginConfig;
import com.blakebr0.mysticalagriculture.api.registry.ICropRegistry;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.resources.ResourceLocation;

/**
 * Soft-dependency Mystical Agriculture plugin registering T0~T2, T3 (Astral Ingot only),
 * and T4 (Sakura Memorial Alloy) resource crops. Only loaded by Mystical Agriculture when installed.
 */
@MysticalAgriculturePlugin
public final class SakuraMysticalAgriculturePlugin implements IMysticalAgriculturePlugin {

    @Override
    public void configure(PluginConfig config) {
        config.setModId(SakuraMemorial.MOD_ID);
    }

    @Override
    public void onRegisterCrops(ICropRegistry registry) {
        // T0~T1
        register(registry, "sakura_dye", CropTier.TWO, CropTextures.DUST_CROP_TEXTURES, 0xFFB7D5, "sakuramemorial:sakura_dye");
        register(registry, "sakura_crystal", CropTier.THREE, CropTextures.GEM_CROP_TEXTURES, 0xFF8EC4, "sakuramemorial:sakura_crystal");
        register(registry, "sakura_pearl", CropTier.THREE, CropTextures.GEM_CROP_TEXTURES, 0xFFD6E8, "sakuramemorial:sakura_pearl");
        register(registry, "sakura_ingot", CropTier.THREE, CropTextures.INGOT_CROP_TEXTURES, 0xFF6FA8, "sakuramemorial:sakura_ingot");
        // T2
        register(registry, "glacial_prism", CropTier.FOUR, CropTextures.GEM_CROP_TEXTURES, 0x7CE3FF, "sakuramemorial:glacial_prism");
        register(registry, "stardust_shard", CropTier.FOUR, CropTextures.GEM_CROP_TEXTURES, 0xB98EFF, "sakuramemorial:stardust_shard");
        // T3 (Astral Ingot only; Enlightened Astral Ingot stays exclusive to Enlightenment transformation)
        register(registry, "astral_ingot", CropTier.FIVE, CropTextures.INGOT_CROP_TEXTURES, 0x6B7BFF, "sakuramemorial:astral_ingot");
        // T4
        register(registry, "sakura_memorial_alloy", CropTier.FIVE, CropTextures.INGOT_CROP_TEXTURES, 0xFF9ED2, "sakuramemorial:sakura_memorial_alloy");
    }

    private static void register(
            ICropRegistry registry,
            String name,
            CropTier tier,
            CropTextures textures,
            int color,
            String itemId
    ) {
        registry.register(new Crop(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, name),
                tier,
                CropType.RESOURCE,
                textures,
                color,
                LazyIngredient.item(itemId)
        ));
    }
}
