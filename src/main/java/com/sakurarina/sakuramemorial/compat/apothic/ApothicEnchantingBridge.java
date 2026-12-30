package com.sakurarina.sakuramemorial.compat.apothic;

import net.minecraft.core.HolderLookup;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.neoforged.fml.ModList;

import java.util.List;

/**
 * Class-loading-safe bridge for optional {@code apothic_enchanting} integration.
 */
public final class ApothicEnchantingBridge {

    public static final String MOD_ID = "apothic_enchanting";

    private ApothicEnchantingBridge() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public record ApothicParams(
            float eterna,
            float quanta,
            float arcana,
            float rectification,
            int clues,
            boolean allowTreasure,
            boolean allowCurses
    ) {
        public static final ApothicParams DEFAULT_MAX = new ApothicParams(100f, 100f, 100f, 100f, 10, true, false);
        public static final ApothicParams VANILLA_30 = new ApothicParams(15f, 15f, 0f, 0f, 1, false, false);

        public ApothicParams clamped() {
            return new ApothicParams(
                    Math.max(0f, Math.min(100f, eterna)),
                    Math.max(0f, Math.min(100f, quanta)),
                    Math.max(0f, Math.min(100f, arcana)),
                    Math.max(0f, Math.min(100f, rectification)),
                    Math.max(0, Math.min(10, clues)),
                    allowTreasure,
                    allowCurses
            );
        }
    }

    public static List<EnchantmentInstance> selectEnchantments(
            RandomSource random,
            ItemStack stack,
            int baseCost,
            ApothicParams params,
            HolderLookup.RegistryLookup<Enchantment> enchLookup
    ) {
        if (!isLoaded()) {
            return List.of();
        }
        return ApothicEnchantingCompat.selectEnchantments(random, stack, baseCost, params.clamped(), enchLookup);
    }

    public static int computeSlotCost(RandomSource random, int slotIndex, float eterna, ItemStack stack) {
        if (!isLoaded()) {
            return Math.max(1, (slotIndex + 1) * 10);
        }
        return ApothicEnchantingCompat.computeSlotCost(random, slotIndex, eterna, stack);
    }
}
