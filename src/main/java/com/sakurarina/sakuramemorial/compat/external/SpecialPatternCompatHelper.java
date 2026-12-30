package com.sakurarina.sakuramemorial.compat.external;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.crafting.pattern.AEProcessingPattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Soft-dependency helper for inspecting AE2 addon special processing patterns:
 * <ul>
 *   <li>AE2LT Overload Pattern ({@code ae2lt:overload_pattern}) — per-slot {@code MatchMode.ID_ONLY} (ignore NBT/components).</li>
 *   <li>Useless Mod Omniversal Pattern ({@code useless_mod:omniversal_pattern}) — 1B (1000 mB) LCM scaling on pure fluid/chemical recipes.</li>
 *   <li>AdvancedAE {@code AdvProcessingPattern} & AE2CS {@code ResonatingPatternDetails} — accepted as standard processing patterns.</li>
 * </ul>
 * Uses cached reflection so zero compile-time or runtime hard dependency is required.
 */
public final class SpecialPatternCompatHelper {

    public static final long BUCKET_MB = 1000L;

    private static final ResourceLocation OMNIVERSAL_PATTERN_ID =
            ResourceLocation.fromNamespaceAndPath("useless_mod", "omniversal_pattern");
    private static final ResourceLocation OVERLOAD_PATTERN_ID =
            ResourceLocation.fromNamespaceAndPath("ae2lt", "overload_pattern");

    private static final String AE2LT_OVERLOAD_MARKER_CLASS =
            "com.moakiee.ae2lt.overload.runtime.pattern.OverloadedProviderOnlyPatternDetails";
    private static final String AE2LT_OVERLOAD_DETAILS_CLASS =
            "com.moakiee.ae2lt.overload.runtime.pattern.OverloadPatternDetails";
    private static final String AE2LT_MATCH_MODE_CLASS =
            "com.moakiee.ae2lt.overload.runtime.model.MatchMode";
    private static final String USELESS_OMNIVERSAL_DETAILS_CLASS =
            "com.sorrowmist.useless.content.machines.advanced_alloy_furnace.ae.OmniversalPatternDetails";

    private static volatile boolean ae2ltReflectionInit = false;
    @Nullable
    private static Class<?> ae2ltMarkerClass;
    @Nullable
    private static Method ae2ltViewMethod;
    @Nullable
    private static Method ae2ltInputModeMethod;
    @Nullable
    private static Method ae2ltOutputModeMethod;
    @Nullable
    private static Method ae2ltInputsListMethod;
    @Nullable
    private static Method ae2ltOutputsListMethod;
    @Nullable
    private static Method ae2ltIgnoresComponentsMethod;

    private static volatile boolean uselessReflectionInit = false;
    @Nullable
    private static Class<?> uselessOmniversalClass;

    private SpecialPatternCompatHelper() {
    }

    public record OverloadNbtInfo(
            boolean isOverloadPattern,
            Set<Item> ignoreNbtInputItems,
            Set<Item> ignoreNbtOutputItems,
            Set<AEKey> ignoreNbtOutputKeys
    ) {
        public static final OverloadNbtInfo NONE =
                new OverloadNbtInfo(false, Set.of(), Set.of(), Set.of());

        public boolean hasIgnoreNbtInputs() {
            return !ignoreNbtInputItems.isEmpty();
        }

        public boolean hasIgnoreNbtOutputs() {
            return !ignoreNbtOutputItems.isEmpty() || !ignoreNbtOutputKeys.isEmpty();
        }

        public boolean isIgnoreNbtInputItem(Item item) {
            return ignoreNbtInputItems.contains(item);
        }

        public boolean isIgnoreNbtOutputItem(Item item) {
            return ignoreNbtOutputItems.contains(item);
        }

        public boolean isIgnoreNbtOutputKey(@Nullable AEKey key) {
            if (key == null) {
                return false;
            }
            if (ignoreNbtOutputKeys.contains(key)) {
                return true;
            }
            return key instanceof AEItemKey itemKey && ignoreNbtOutputItems.contains(itemKey.getItem());
        }
    }

    /**
     * Returns whether the decoded pattern should be accepted as a processing pattern by Permafrost Pantheon.
     * Treats AE2 addon special processing patterns (AdvancedAE, AE2CS, AE2LT Overload, Useless Mod Omniversal)
     * as normal processing patterns.
     */
    public static boolean isAcceptedSpecialProcessingPattern(@Nullable IPatternDetails details) {
        if (details == null || details.getOutputs().isEmpty()) {
            return false;
        }
        if (details instanceof AEProcessingPattern || details.supportsPushInputsToExternalInventory()) {
            return true;
        }
        if (isOmniversalPattern(details) || isOverloadPattern(details)) {
            return true;
        }
        String className = details.getClass().getName();
        return className.contains("AdvProcessingPattern")
                || className.contains("ResonatingPatternDetails")
                || className.contains("OverloadPatternDetails")
                || className.contains("OmniversalPatternDetails");
    }

    public static boolean isOverloadPattern(@Nullable IPatternDetails details) {
        if (details == null) {
            return false;
        }
        initAe2ltReflection();
        if (ae2ltMarkerClass != null && ae2ltMarkerClass.isInstance(details)) {
            return true;
        }
        AEItemKey def = details.getDefinition();
        return def != null && OVERLOAD_PATTERN_ID.equals(BuiltInRegistries.ITEM.getKey(def.getItem()));
    }

    public static boolean isOmniversalPattern(@Nullable IPatternDetails details) {
        if (details == null) {
            return false;
        }
        initUselessReflection();
        if (uselessOmniversalClass != null && uselessOmniversalClass.isInstance(details)) {
            return true;
        }
        AEItemKey def = details.getDefinition();
        return def != null && OMNIVERSAL_PATTERN_ID.equals(BuiltInRegistries.ITEM.getKey(def.getItem()));
    }

    /**
     * Inspects an AE2LT Overload Pattern to extract which input and output slots are configured
     * to ignore NBT/components ({@code MatchMode.ID_ONLY}).
     */
    public static OverloadNbtInfo inspectOverloadPattern(@Nullable IPatternDetails details) {
        if (details == null) {
            return OverloadNbtInfo.NONE;
        }
        initAe2ltReflection();
        if (ae2ltMarkerClass == null || !ae2ltMarkerClass.isInstance(details)
                || ae2ltViewMethod == null || ae2ltIgnoresComponentsMethod == null) {
            return OverloadNbtInfo.NONE;
        }
        try {
            Object view = ae2ltViewMethod.invoke(details);
            if (view == null) {
                return OverloadNbtInfo.NONE;
            }
            Set<Item> ignoreInItems = new HashSet<>();
            Set<Item> ignoreOutItems = new HashSet<>();
            Set<AEKey> ignoreOutKeys = new HashSet<>();

            IPatternDetails.IInput[] inputs = details.getInputs();
            if (ae2ltInputModeMethod != null && inputs != null) {
                for (int i = 0; i < inputs.length; i++) {
                    Object mode = ae2ltInputModeMethod.invoke(view, i);
                    if (mode != null && Boolean.TRUE.equals(ae2ltIgnoresComponentsMethod.invoke(mode))) {
                        GenericStack[] possible = inputs[i].getPossibleInputs();
                        if (possible != null) {
                            for (GenericStack gs : possible) {
                                if (gs != null && gs.what() instanceof AEItemKey itemKey) {
                                    ignoreInItems.add(itemKey.getItem());
                                }
                            }
                        }
                    }
                }
            }

            // Also inspect InputSlot list directly in case slot indexing differs
            if (ae2ltInputsListMethod != null) {
                Object rawSlots = ae2ltInputsListMethod.invoke(view);
                if (rawSlots instanceof List<?> slotList) {
                    for (Object slot : slotList) {
                        if (slot == null) continue;
                        Method modeM = slot.getClass().getMethod("matchMode");
                        Object mode = modeM.invoke(slot);
                        if (mode != null && Boolean.TRUE.equals(ae2ltIgnoresComponentsMethod.invoke(mode))) {
                            Method tmplM = slot.getClass().getMethod("template");
                            Object tmpl = tmplM.invoke(slot);
                            if (tmpl instanceof ItemStack stack && !stack.isEmpty()) {
                                ignoreInItems.add(stack.getItem());
                            }
                        }
                    }
                }
            }

            List<GenericStack> outputs = details.getOutputs();
            if (ae2ltOutputModeMethod != null && outputs != null) {
                for (int i = 0; i < outputs.size(); i++) {
                    Object mode = ae2ltOutputModeMethod.invoke(view, i);
                    if (mode != null && Boolean.TRUE.equals(ae2ltIgnoresComponentsMethod.invoke(mode))) {
                        GenericStack out = outputs.get(i);
                        if (out != null && out.what() != null) {
                            ignoreOutKeys.add(out.what());
                            if (out.what() instanceof AEItemKey itemKey) {
                                ignoreOutItems.add(itemKey.getItem());
                            }
                        }
                    }
                }
            }

            // Also inspect OutputSlot list directly in case slot indexing differs
            if (ae2ltOutputsListMethod != null) {
                Object rawSlots = ae2ltOutputsListMethod.invoke(view);
                if (rawSlots instanceof List<?> slotList) {
                    for (Object slot : slotList) {
                        if (slot == null) continue;
                        Method modeM = slot.getClass().getMethod("matchMode");
                        Object mode = modeM.invoke(slot);
                        if (mode != null && Boolean.TRUE.equals(ae2ltIgnoresComponentsMethod.invoke(mode))) {
                            Method tmplM = slot.getClass().getMethod("template");
                            Object tmpl = tmplM.invoke(slot);
                            if (tmpl instanceof ItemStack stack && !stack.isEmpty()) {
                                ignoreOutItems.add(stack.getItem());
                                AEItemKey key = AEItemKey.of(stack);
                                if (key != null) {
                                    ignoreOutKeys.add(key);
                                }
                            }
                        }
                    }
                }
            }

            return new OverloadNbtInfo(
                    true,
                    Collections.unmodifiableSet(ignoreInItems),
                    Collections.unmodifiableSet(ignoreOutItems),
                    Collections.unmodifiableSet(ignoreOutKeys)
            );
        } catch (Throwable ignored) {
            return OverloadNbtInfo.NONE;
        }
    }

    /**
     * Checks whether a pattern's merged inputs and outputs consist exclusively of non-item AEKeys
     * (fluids, chemicals, etc.) and every amount is a positive multiple of 1000 mB (1B).
     */
    public static boolean isPureNonItem1000MbPattern(List<GenericStack> inputs, List<GenericStack> outputs) {
        if (inputs == null || inputs.isEmpty() || outputs == null || outputs.isEmpty()) {
            return false;
        }
        for (GenericStack gs : inputs) {
            if (gs == null || gs.what() == null || gs.what() instanceof AEItemKey
                    || gs.amount() <= 0L || (gs.amount() % BUCKET_MB) != 0L) {
                return false;
            }
        }
        for (GenericStack gs : outputs) {
            if (gs == null || gs.what() == null || gs.what() instanceof AEItemKey
                    || gs.amount() <= 0L || (gs.amount() % BUCKET_MB) != 0L) {
                return false;
            }
        }
        return true;
    }

    /**
     * Computes the minimal positive integer scale {@code S} such that for every unit amount {@code a},
     * {@code a * S} is divisible by {@code 1000} (1B):
     * {@code S = lcm_i(1000 / gcd(a_i, 1000))}.
     * Guaranteed to divide 1000 and lie in {@code [1, 1000]}.
     */
    public static long computeFluidBucketLcmScale(Collection<Long> unitAmounts) {
        long scale = 1L;
        for (Long raw : unitAmounts) {
            if (raw == null || raw <= 0L) {
                continue;
            }
            long need = BUCKET_MB / gcd(raw, BUCKET_MB);
            scale = lcm(scale, need);
        }
        return Math.max(1L, Math.min(BUCKET_MB, scale));
    }

    /**
     * Validates that a dynamic-matcher batch count on a pure fluid/chemical Omniversal Pattern
     * equals either 1 (original 1:1) or the exact 1B (1000 mB) LCM scale of the underlying unit recipe.
     */
    public static boolean isValidOmniversalFluidLcmBatch(
            List<GenericStack> patternInputs,
            List<GenericStack> actualOutputs,
            int batch
    ) {
        if (batch <= 0) {
            return false;
        }
        if (batch == 1) {
            return true;
        }
        if ((BUCKET_MB % batch) != 0L) {
            return false;
        }
        List<Long> unitAmounts = new ArrayList<>(patternInputs.size() + actualOutputs.size());
        for (GenericStack gs : patternInputs) {
            if (gs == null || gs.what() == null || gs.what() instanceof AEItemKey || gs.amount() <= 0L) {
                return false;
            }
            if ((gs.amount() % batch) != 0L) {
                return false;
            }
            unitAmounts.add(gs.amount() / batch);
        }
        for (GenericStack gs : actualOutputs) {
            if (gs == null || gs.what() == null || gs.what() instanceof AEItemKey || gs.amount() <= 0L) {
                return false;
            }
            if ((gs.amount() % batch) != 0L) {
                return false;
            }
            unitAmounts.add(gs.amount() / batch);
        }
        return computeFluidBucketLcmScale(unitAmounts) == batch;
    }

    private static long gcd(long a, long b) {
        long x = Math.abs(a);
        long y = Math.abs(b);
        while (y != 0L) {
            long t = x % y;
            x = y;
            y = t;
        }
        return x == 0L ? 1L : x;
    }

    private static long lcm(long a, long b) {
        if (a <= 0L || b <= 0L) {
            return 1L;
        }
        return (a / gcd(a, b)) * b;
    }

    private static void initAe2ltReflection() {
        if (ae2ltReflectionInit) {
            return;
        }
        ae2ltReflectionInit = true;
        try {
            ae2ltMarkerClass = Class.forName(AE2LT_OVERLOAD_MARKER_CLASS);
            Class<?> detailsClass = Class.forName(AE2LT_OVERLOAD_DETAILS_CLASS);
            Class<?> matchModeClass = Class.forName(AE2LT_MATCH_MODE_CLASS);
            ae2ltViewMethod = ae2ltMarkerClass.getMethod("overloadPatternDetailsView");
            ae2ltInputModeMethod = detailsClass.getMethod("inputMode", int.class);
            ae2ltOutputModeMethod = detailsClass.getMethod("outputMode", int.class);
            ae2ltInputsListMethod = detailsClass.getMethod("inputs");
            ae2ltOutputsListMethod = detailsClass.getMethod("outputs");
            ae2ltIgnoresComponentsMethod = matchModeClass.getMethod("ignoresComponents");
        } catch (Throwable ignored) {
            ae2ltMarkerClass = null;
        }
    }

    private static void initUselessReflection() {
        if (uselessReflectionInit) {
            return;
        }
        uselessReflectionInit = true;
        try {
            uselessOmniversalClass = Class.forName(USELESS_OMNIVERSAL_DETAILS_CLASS);
        } catch (Throwable ignored) {
            uselessOmniversalClass = null;
        }
    }
}
