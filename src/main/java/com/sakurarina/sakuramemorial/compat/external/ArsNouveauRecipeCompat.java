package com.sakurarina.sakuramemorial.compat.external;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.recipe.DreamweaverRecipeMatcher;
import com.sakurarina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection Ars Nouveau ({@code ars_nouveau}) and Ars Energistique ({@code arseng})
 * compat adapter (zero compile-time dependency).
 * <p>
 * Strict conversion standard:
 * <ul>
 *     <li>1 Ars Nouveau Source = 1 {@code sakura_memorial:genesis_quintessence}</li>
 *     <li>When {@code arseng} is installed: 1 {@code SourceKey} = 1 {@code genesis_quintessence}
 *         via Sakura Dreamweaver (Blank Module).</li>
 * </ul>
 */
public final class ArsNouveauRecipeCompat {

    public static final String MOD_ID = "ars_nouveau";
    public static final String ARSENG_MOD_ID = "arseng";
    public static final long SOURCE_RATIO = 1L;

    private static volatile boolean arsEngKeyLookedUp = false;
    @Nullable
    private static volatile AEKey cachedArsEngSourceKey = null;

    private ArsNouveauRecipeCompat() {
    }

    public static boolean isArsNouveauLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static boolean isArsEngLoaded() {
        return ModList.get().isLoaded(ARSENG_MOD_ID);
    }

    @Nullable
    public static AEKey getArsEngSourceKey() {
        if (!isArsEngLoaded()) {
            return null;
        }
        if (!arsEngKeyLookedUp) {
            synchronized (ArsNouveauRecipeCompat.class) {
                if (!arsEngKeyLookedUp) {
                    try {
                        Class<?> sourceKeyClass = Class.forName("gripe._90.arseng.me.key.SourceKey");
                        Field keyField = sourceKeyClass.getField("KEY");
                        Object val = keyField.get(null);
                        if (val instanceof AEKey aeKey) {
                            cachedArsEngSourceKey = aeKey;
                        }
                    } catch (Throwable t) {
                        SakuraMemorial.LOGGER.debug("Failed to resolve Ars Energistique SourceKey.KEY: {}", t.toString());
                    } finally {
                        arsEngKeyLookedUp = true;
                    }
                }
            }
        }
        return cachedArsEngSourceKey;
    }

    // ==================== Ars Energistique SourceKey -> genesis_quintessence (1:1) ====================

    public static Optional<MachineDynamicMatch> matchArsEngSourceConversion(
            @Nullable DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (keyIn == null || !isArsEngLoaded()) {
            return Optional.empty();
        }
        AEKey sourceKey = getArsEngSourceKey();
        if (sourceKey == null) {
            return Optional.empty();
        }
        long avail = keyIn.getAmountOf(sourceKey);
        if (avail <= 0L) {
            return Optional.empty();
        }
        long maxConvert = Math.min(avail, 1000L * Math.max(1, maxParallel));
        long targetConvert = maxConvert;
        if (!sink.canFit(List.of(), List.of(), List.of(new GenericStack(SakuraMemorialKey.GENESIS_QUINTESSENCE, targetConvert * SOURCE_RATIO)))) {
            // Binary-shrink to fit remaining output slot capacity if nearly full
            long lo = 1L;
            long hi = targetConvert;
            long best = 0L;
            while (lo <= hi) {
                long mid = lo + (hi - lo) / 2L;
                if (sink.canFit(List.of(), List.of(), List.of(new GenericStack(SakuraMemorialKey.GENESIS_QUINTESSENCE, mid * SOURCE_RATIO)))) {
                    best = mid;
                    lo = mid + 1L;
                } else {
                    hi = mid - 1L;
                }
            }
            if (best <= 0L) {
                return Optional.empty();
            }
            targetConvert = best;
        }
        final long finalConvert = targetConvert;
        final AEKey finalSourceKey = sourceKey;
        int batchMetric = (int) Math.max(1L, Math.min(Integer.MAX_VALUE, finalConvert));
        return Optional.of(new MachineDynamicMatch(
                200.0,
                10,
                batchMetric,
                () -> {
                    int slot = keyIn.findSlot(finalSourceKey);
                    if (slot >= 0) {
                        long extracted = keyIn.extract(slot, finalSourceKey, finalConvert, Actionable.MODULATE);
                        if (extracted > 0L) {
                            sink.deliver(List.of(), List.of(),
                                    List.of(new GenericStack(SakuraMemorialKey.GENESIS_QUINTESSENCE, extracted * SOURCE_RATIO)));
                        }
                    }
                }
        ));
    }

    public static List<SakuraJeiRecipe> collectArsEngSourceConversionJeiRecipes() {
        if (!isArsEngLoaded()) {
            return List.of();
        }
        AEKey sourceKey = getArsEngSourceKey();
        if (sourceKey == null) {
            return List.of();
        }
        return List.of(new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_DREAMWEAVER,
                SakuraMachineMode.DREAMWEAVING,
                Ingredient.of(ModItems.BLANK_MODULE.get()),
                Optional.empty(),
                List.of(),
                Optional.empty(),
                List.of(),
                Optional.empty(),
                200.0,
                10,
                null,
                null,
                null,
                new GenericStack(sourceKey, 1L)
        ).withGenericKeyOutputs(List.of(new GenericStack(SakuraMemorialKey.GENESIS_QUINTESSENCE, SOURCE_RATIO)))
                .withRecipeId(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "dreamweaver_arseng/source_to_genesis_quintessence")));
    }

    // ==================== Ars Nouveau Imbuement Chamber ====================

    public static Optional<MachineDynamicMatch> matchImbuement(
            Level level,
            ItemStackHandler inputItems,
            @Nullable DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (!isArsNouveauLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ars_nouveau:imbuement")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient mainIng = extractIngredient(readMember(recipe, "input", "getInput"));
                if (mainIng == null || mainIng.isEmpty()) {
                    continue;
                }
                ItemStack out = extractOutputStack(level, recipe, "output", "getOutput", "result");
                if (out.isEmpty() || !matchesWhitelist(out)) {
                    continue;
                }
                int sourceCost = Math.max(0, extractInt(readMember(recipe, "source", "getSourceCost", "sourceCost"), 0));
                long requiredKeyAmt = sourceCost * SOURCE_RATIO;
                int keyBatch = maxParallel;
                if (requiredKeyAmt > 0L) {
                    if (keyIn == null) {
                        continue;
                    }
                    long avail = keyIn.getAmountOf(SakuraMemorialKey.GENESIS_QUINTESSENCE);
                    if (avail < requiredKeyAmt) {
                        continue;
                    }
                    keyBatch = (int) Math.min(maxParallel, avail / requiredKeyAmt);
                }

                List<Ingredient> pedestalIngs = collectPedestalIngredients(readMember(recipe, "pedestalItems", "getPedestalItems"));

                // Imbuement Chamber only consumes the center input; pedestal items are unconsumed catalysts
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(mainIng), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = Math.min(MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel), keyBatch);
                for (int b = maxBatch; b >= 1; b--) {
                    if (!pedestalIngs.isEmpty() && !hasNonConsumedPedestalItems(inputItems, consumed, b, pedestalIngs)) {
                        continue;
                    }
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, List.of(), List.of())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(1200.0, 40, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            if (requiredKeyAmt > 0L && keyIn != null) {
                                int slot = keyIn.findSlot(SakuraMemorialKey.GENESIS_QUINTESSENCE);
                                if (slot >= 0) {
                                    keyIn.extract(slot, SakuraMemorialKey.GENESIS_QUINTESSENCE, requiredKeyAmt * finalBatch, Actionable.MODULATE);
                                }
                            }
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), List.of(), List.of());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Ars Nouveau Enchanting Apparatus ====================

    public static Optional<MachineDynamicMatch> matchEnchantingApparatus(
            Level level,
            ItemStackHandler inputItems,
            @Nullable DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (!isArsNouveauLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ars_nouveau:enchanting_apparatus")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient reagent = extractIngredient(readMember(recipe, "reagent", "getReagent"));
                if (reagent == null || reagent.isEmpty()) {
                    continue;
                }
                ItemStack out = extractOutputStack(level, recipe, "result", "output", "getOutput");
                if (out.isEmpty() || !matchesWhitelist(out)) {
                    continue;
                }
                int sourceCost = Math.max(0, extractInt(readMember(recipe, "sourceCost", "getSourceCost", "source"), 0));
                long requiredKeyAmt = sourceCost * SOURCE_RATIO;
                int keyBatch = maxParallel;
                if (requiredKeyAmt > 0L) {
                    if (keyIn == null) {
                        continue;
                    }
                    long avail = keyIn.getAmountOf(SakuraMemorialKey.GENESIS_QUINTESSENCE);
                    if (avail < requiredKeyAmt) {
                        continue;
                    }
                    keyBatch = (int) Math.min(maxParallel, avail / requiredKeyAmt);
                }

                List<Ingredient> allIngs = new ArrayList<>();
                List<Integer> counts = new ArrayList<>();
                allIngs.add(reagent);
                counts.add(1);
                addPedestalIngredients(readMember(recipe, "pedestalItems", "getPedestalItems"), allIngs, counts);

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, allIngs, counts);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = Math.min(MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel), keyBatch);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, List.of(), List.of())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(2000.0, 60, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            if (requiredKeyAmt > 0L && keyIn != null) {
                                int slot = keyIn.findSlot(SakuraMemorialKey.GENESIS_QUINTESSENCE);
                                if (slot >= 0) {
                                    keyIn.extract(slot, SakuraMemorialKey.GENESIS_QUINTESSENCE, requiredKeyAmt * finalBatch, Actionable.MODULATE);
                                }
                            }
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), List.of(), List.of());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== JEI Collection ====================

    public static List<SakuraJeiRecipe> collectAllJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        if (isArsNouveauLoaded()) {
            collectImbuementJeiRecipes(level, results);
            collectEnchantingApparatusJeiRecipes(level, results);
        }
        if (isArsEngLoaded()) {
            results.addAll(collectArsEngSourceConversionJeiRecipes());
        }
        return results;
    }

    private static void collectImbuementJeiRecipes(Level level, List<SakuraJeiRecipe> results) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.ARS_IMBUEMENT);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ars_nouveau:imbuement")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient mainIng = extractIngredient(readMember(recipe, "input", "getInput"));
                if (mainIng == null || mainIng.isEmpty()) continue;
                ItemStack out = extractOutputStack(level, recipe, "output", "getOutput", "result");
                if (out.isEmpty()) continue;

                List<SizedIngredient> inputs = new ArrayList<>();
                inputs.add(new SizedIngredient(mainIng, 1));
                java.util.Set<Integer> unconsumedIndices = new java.util.HashSet<>();
                for (Ingredient pedIng : collectPedestalIngredients(readMember(recipe, "pedestalItems", "getPedestalItems"))) {
                    unconsumedIndices.add(inputs.size());
                    inputs.add(new SizedIngredient(pedIng, 1));
                }

                int sourceCost = Math.max(0, extractInt(readMember(recipe, "source", "getSourceCost", "sourceCost"), 0));
                GenericStack keyIn = sourceCost > 0
                        ? new GenericStack(SakuraMemorialKey.GENESIS_QUINTESSENCE, sourceCost * SOURCE_RATIO)
                        : null;
                SakuraJeiRecipe jeiRecipe = new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        fn,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        1200.0,
                        40,
                        null,
                        null,
                        null,
                        keyIn
                ).withRecipeId(holder.id());
                if (!unconsumedIndices.isEmpty()) {
                    jeiRecipe = jeiRecipe.withUnconsumedInputs(unconsumedIndices);
                }
                results.add(jeiRecipe);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void collectEnchantingApparatusJeiRecipes(Level level, List<SakuraJeiRecipe> results) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.ARS_ENCHANTING_APPARATUS);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ars_nouveau:enchanting_apparatus")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient reagent = extractIngredient(readMember(recipe, "reagent", "getReagent"));
                if (reagent == null || reagent.isEmpty()) continue;
                ItemStack out = extractOutputStack(level, recipe, "result", "output", "getOutput");
                if (out.isEmpty()) continue;

                List<SizedIngredient> inputs = new ArrayList<>();
                inputs.add(new SizedIngredient(reagent, 1));
                addPedestalSizedIngredients(readMember(recipe, "pedestalItems", "getPedestalItems"), inputs);

                int sourceCost = Math.max(0, extractInt(readMember(recipe, "sourceCost", "getSourceCost", "source"), 0));
                GenericStack keyIn = sourceCost > 0
                        ? new GenericStack(SakuraMemorialKey.GENESIS_QUINTESSENCE, sourceCost * SOURCE_RATIO)
                        : null;
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        fn,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        2000.0,
                        60,
                        null,
                        null,
                        null,
                        keyIn
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
    }

    // ==================== Reflection Helpers ====================

    private static List<Ingredient> collectPedestalIngredients(@Nullable Object pedestalObj) {
        List<Ingredient> result = new ArrayList<>();
        if (!(pedestalObj instanceof List<?> list)) {
            return result;
        }
        for (Object elem : list) {
            Ingredient ing = extractIngredient(elem);
            if (ing != null && !ing.isEmpty()) {
                result.add(ing);
            }
        }
        return result;
    }

    private static boolean hasNonConsumedPedestalItems(
            ItemStackHandler inputItems,
            int[] consumedSlots,
            int batch,
            List<Ingredient> pedestalIngs
    ) {
        int slots = inputItems.getSlots();
        int[] available = new int[slots];
        for (int i = 0; i < slots; i++) {
            int rem = inputItems.getStackInSlot(i).getCount() - consumedSlots[i] * batch;
            available[i] = Math.max(0, rem);
        }
        for (Ingredient ing : pedestalIngs) {
            boolean found = false;
            for (int i = 0; i < slots; i++) {
                if (available[i] > 0 && ing.test(inputItems.getStackInSlot(i))) {
                    available[i] -= 1;
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    private static void addPedestalIngredients(@Nullable Object pedestalObj, List<Ingredient> ings, List<Integer> counts) {
        if (!(pedestalObj instanceof List<?> list)) {
            return;
        }
        for (Object elem : list) {
            Ingredient ing = extractIngredient(elem);
            if (ing != null && !ing.isEmpty()) {
                ings.add(ing);
                counts.add(1);
            }
        }
    }

    private static void addPedestalSizedIngredients(@Nullable Object pedestalObj, List<SizedIngredient> inputs) {
        if (!(pedestalObj instanceof List<?> list)) {
            return;
        }
        for (Object elem : list) {
            Ingredient ing = extractIngredient(elem);
            if (ing != null && !ing.isEmpty()) {
                inputs.add(new SizedIngredient(ing, 1));
            }
        }
    }

    private static ItemStack extractOutputStack(Level level, Recipe<?> recipe, String... memberNames) {
        Object val = readMember(recipe, memberNames);
        if (val instanceof ItemStack stack && !stack.isEmpty()) {
            return stack.copy();
        }
        try {
            ItemStack res = recipe.getResultItem(level.registryAccess());
            if (res != null && !res.isEmpty()) {
                return res.copy();
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    @Nullable
    private static Ingredient extractIngredient(@Nullable Object o) {
        if (o instanceof Ingredient ing) {
            return ing;
        }
        if (o instanceof SizedIngredient si) {
            return si.ingredient();
        }
        if (o instanceof Optional<?> opt && opt.isPresent()) {
            return extractIngredient(opt.get());
        }
        return null;
    }

    private static int extractInt(@Nullable Object o, int fallback) {
        return o instanceof Number n ? n.intValue() : fallback;
    }

    private static boolean matchesWhitelist(ItemStack out) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        return target == null || target.isEmpty() || GlobalRecipeSortCache.matchesWhitelistTarget(out, target);
    }

    @Nullable
    private static Object readMember(@Nullable Object target, String... names) {
        if (target == null) {
            return null;
        }
        Class<?> cls = target.getClass();
        for (String name : names) {
            try {
                Method m = cls.getMethod(name);
                m.setAccessible(true);
                Object res = m.invoke(target);
                if (res != null) {
                    return res;
                }
            } catch (Throwable ignored) {
            }
            try {
                Field f = cls.getField(name);
                f.setAccessible(true);
                Object res = f.get(target);
                if (res != null) {
                    return res;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
