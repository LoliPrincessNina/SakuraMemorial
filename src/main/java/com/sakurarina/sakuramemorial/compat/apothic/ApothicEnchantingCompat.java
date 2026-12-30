package com.sakurarina.sakuramemorial.compat.apothic;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Zero-hard-dependency reflective integration with Apothic Enchanting 1.21.1 ({@code apothic_enchanting}).
 * Compiles cleanly even in CI environments without the Apothic jar present, and uses the exact
 * {@code ApothEnchantmentHelper} &amp; {@code EnchantmentTableStats} API at runtime when installed.
 */
final class ApothicEnchantingCompat {

    private static volatile boolean initAttempted = false;
    private static volatile Constructor<?> statsCtor;
    private static volatile Method getCostMethod;
    private static volatile Method selectEnchantMethod;

    private ApothicEnchantingCompat() {
    }

    private static void ensureInit() {
        if (initAttempted) {
            return;
        }
        synchronized (ApothicEnchantingCompat.class) {
            if (initAttempted) {
                return;
            }
            initAttempted = true;
            try {
                Class<?> statsCls = Class.forName("dev.shadowsoffire.apothic_enchanting.table.EnchantmentTableStats");
                Class<?> helperCls = Class.forName("dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentHelper");
                statsCtor = statsCls.getConstructor(
                        float.class, float.class, float.class, int.class, Set.class, boolean.class, boolean.class
                );
                getCostMethod = helperCls.getMethod(
                        "getEnchantmentCost", RandomSource.class, int.class, float.class, ItemStack.class
                );
                selectEnchantMethod = helperCls.getMethod(
                        "selectEnchantment", RandomSource.class, ItemStack.class, int.class, statsCls, HolderLookup.RegistryLookup.class
                );
            } catch (Throwable t) {
                SakuraMemorial.LOGGER.warn("[Mnemosyne] Failed to bind Apothic Enchanting API via reflection: {}", t.toString());
            }
        }
    }

    static int computeSlotCost(RandomSource random, int slotIndex, float eterna, ItemStack stack) {
        ensureInit();
        if (getCostMethod != null) {
            try {
                return (int) getCostMethod.invoke(null, random, slotIndex, eterna, stack);
            } catch (Throwable ignored) {
            }
        }
        return Math.max(1, Math.round((slotIndex + 1) * Math.max(1f, eterna * 0.6f)));
    }

    @SuppressWarnings("unchecked")
    static List<EnchantmentInstance> selectEnchantments(
            RandomSource random,
            ItemStack stack,
            int baseCost,
            ApothicEnchantingBridge.ApothicParams params,
            HolderLookup.RegistryLookup<Enchantment> enchLookup
    ) {
        ensureInit();
        if (statsCtor == null || selectEnchantMethod == null) {
            return List.of();
        }
        try {
            Set<Holder<Enchantment>> blacklist = new HashSet<>();
            if (!params.allowCurses()) {
                enchLookup.listElements().forEach(ref -> {
                    if (ref.is(EnchantmentTags.CURSE)) {
                        blacklist.add(ref);
                    }
                });
            }
            boolean stable = params.rectification() >= 99.9f;
            float effectiveQuanta = stable
                    ? params.quanta()
                    : params.quanta() * Mth.clamp(1.0f - params.rectification() / 200.0f, 0.5f, 1.0f);

            Object stats = statsCtor.newInstance(
                    params.eterna(), effectiveQuanta, params.arcana(), params.clues(),
                    blacklist, params.allowTreasure(), stable
            );
            Object res = selectEnchantMethod.invoke(null, random, stack, baseCost, stats, enchLookup);
            if (res instanceof List<?> list) {
                return (List<EnchantmentInstance>) list;
            }
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.warn("[Mnemosyne] Apothic selectEnchantment call failed: {}", t.toString());
        }
        return List.of();
    }
}
