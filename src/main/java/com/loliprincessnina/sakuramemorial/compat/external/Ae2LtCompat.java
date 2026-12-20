package com.loliprincessnina.sakuramemorial.compat.external;

import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Isolated soft-dependency adapter for AE2 Lightning Tech (ae2lt).
 * MUST ONLY be invoked via {@link SoftModRecipeBridge} when ModList.get().isLoaded("ae2lt").
 *
 * Supports the following 3 recipe types in Sakura Refluentor:
 * 1. ae2lt:lightning_strike
 *    - Inputs = sum of center_input (1x, consumed) + all requirements blocks (respecting consume=true/false)
 *    - Output = 1x center_output
 *    - Module = requires_natural_lightning ? Natural Lightning Module : Lightning Module
 * 2. ae2lt:lightning_transform
 *    - Inputs = CountedIngredient list (exact counts)
 *    - Output = result ItemStack
 *    - Module = requires_natural_lightning ? Natural Lightning Module : Lightning Module
 * 3. ae2lt:firmament_conversion
 *    - Inputs = FirmamentConversionIngredient list (exact counts)
 *    - Outputs = getResultStacks()
 *    - Module = Firmament Conversion Module
 */
public final class Ae2LtCompat {

    private static final ResourceLocation TYPE_LIGHTNING_STRIKE = ResourceLocation.parse("ae2lt:lightning_strike");
    private static final ResourceLocation TYPE_LIGHTNING_TRANSFORM = ResourceLocation.parse("ae2lt:lightning_transform");
    private static final ResourceLocation TYPE_FIRMAMENT_CONVERSION = ResourceLocation.parse("ae2lt:firmament_conversion");
    private static final ResourceLocation ITEM_OVERLOAD_TNT = ResourceLocation.parse("ae2lt:overload_tnt");
    private static final ResourceLocation ITEM_COLLAPSE_MATRIX = ResourceLocation.parse("ae2lt:lightning_collapse_matrix");
    private static final ResourceLocation ITEM_RESEARCH_NOTE_PIGMEE = ResourceLocation.parse("pigmeecraft:research_note");
    private static final ResourceLocation ITEM_RESEARCH_NOTE_LEGACY = ResourceLocation.parse("ae2lt:research_note");
    private static final int OVERLOAD_MATRIX_COUNT = 1000;

    private Ae2LtCompat() {
    }

    private enum TriggerKind {
        NORMAL_LIGHTNING,   // lightning_module (requires_natural_lightning == false / absent)
        NATURAL_LIGHTNING,  // natural_lightning_module (requires_natural_lightning == true)
        FIRMAMENT_CORE,     // firmament_conversion_module
        OVERLOAD_TNT        // ae2lt:overload_tnt (requires ae2lt >= 2.1.5 && pigmeecraft)
    }

    public static Optional<MachineDynamicMatch> matchLightning(
            Level level,
            ItemStack functionStack,
            @Nullable IGrid grid,
            IActionSource actionSource,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (functionStack.isEmpty()) {
            return Optional.empty();
        }
        ResourceLocation fnGroup = ModuleRecipeGroups.getRecipeGroup(functionStack);
        Item fn = functionStack.getItem();

        TriggerKind triggerKind;
        if (ModuleRecipeGroups.AE2LT_FIRMAMENT_CONVERSION.equals(fnGroup)) {
            triggerKind = TriggerKind.FIRMAMENT_CORE;
        } else if (ModuleRecipeGroups.AE2LT_NATURAL_LIGHTNING.equals(fnGroup)) {
            triggerKind = TriggerKind.NATURAL_LIGHTNING;
        } else if (ModuleRecipeGroups.AE2LT_LIGHTNING.equals(fnGroup)) {
            triggerKind = TriggerKind.NORMAL_LIGHTNING;
        } else if (SakuraMachineType.isAe2LtOverloadTnt(fn)) {
            triggerKind = TriggerKind.OVERLOAD_TNT;
        } else {
            return Optional.empty();
        }

        for (LightningRecipeEntry entry : collectAllowedRecipes(level)) {
            if (entry.triggerKind() != triggerKind) {
                continue;
            }
            // Match consumed inputs (these are extracted per batch)
            int[] consumedSlots = MachineDynamicMatch.matchIngredients(
                    inputItems, entry.consumedIngredients(), entry.consumedCounts()
            );
            if (consumedSlots == null) {
                continue;
            }
            // Verify non-consumed requirement blocks (consume=false) are present in remaining items
            if (!entry.nonConsumedIngredients().isEmpty()
                    && !hasNonConsumedRequirements(inputItems, consumedSlots, entry.nonConsumedIngredients(), entry.nonConsumedCounts())) {
                continue;
            }

            int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumedSlots, maxParallel);
            // Ensure after consuming maxBatch, non-consumed requirements still remain present
            if (!entry.nonConsumedIngredients().isEmpty()) {
                while (maxBatch > 0 && !hasNonConsumedRequirementsWithBatch(
                        inputItems, consumedSlots, maxBatch, entry.nonConsumedIngredients(), entry.nonConsumedCounts())) {
                    maxBatch--;
                }
            }

            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(entry.outputs(), b);
                if (sink.canFit(scaled, Optional.empty())) {
                    final int finalBatch = b;
                    final List<ItemStack> outsCopy = entry.outputs().stream().map(ItemStack::copy).toList();
                    double energy = switch (triggerKind) {
                        case NORMAL_LIGHTNING -> 4000.0;
                        case NATURAL_LIGHTNING -> 8000.0;
                        case FIRMAMENT_CORE -> 6000.0;
                        case OVERLOAD_TNT -> 16000.0;
                    };
                    return Optional.of(new MachineDynamicMatch(
                            energy,
                            entry.duration(),
                            finalBatch,
                            () -> {
                                MachineDynamicMatch.extractAll(inputItems, consumedSlots, finalBatch);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(outsCopy, finalBatch), Optional.empty());
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    private static boolean hasNonConsumedRequirements(
            ItemStackHandler inputItems,
            int[] consumedSlots,
            List<Ingredient> reqIngs,
            List<Integer> reqCounts
    ) {
        return hasNonConsumedRequirementsWithBatch(inputItems, consumedSlots, 1, reqIngs, reqCounts);
    }

    private static boolean hasNonConsumedRequirementsWithBatch(
            ItemStackHandler inputItems,
            int[] consumedSlots,
            int batch,
            List<Ingredient> reqIngs,
            List<Integer> reqCounts
    ) {
        int slots = inputItems.getSlots();
        int[] available = new int[slots];
        for (int i = 0; i < slots; i++) {
            int rem = inputItems.getStackInSlot(i).getCount() - consumedSlots[i] * batch;
            available[i] = Math.max(0, rem);
        }
        for (int r = 0; r < reqIngs.size(); r++) {
            Ingredient ing = reqIngs.get(r);
            int needed = reqCounts.get(r);
            for (int i = 0; i < slots && needed > 0; i++) {
                if (available[i] > 0 && ing.test(inputItems.getStackInSlot(i))) {
                    int take = Math.min(needed, available[i]);
                    available[i] -= take;
                    needed -= take;
                }
            }
            if (needed > 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * Collects lightning_strike & lightning_transform recipes for Sakura Refluentor's own JEI category.
     */
    public static List<SakuraJeiRecipe> collectJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();

        List<LightningRecipeEntry> strikeAndTransform = new ArrayList<>();
        collectForType(level, TYPE_LIGHTNING_STRIKE, false, true, strikeAndTransform);
        collectForType(level, TYPE_LIGHTNING_TRANSFORM, false, false, strikeAndTransform);
        collectOverloadTntRecipe(strikeAndTransform);

        Item overloadTntItem = BuiltInRegistries.ITEM.get(ITEM_OVERLOAD_TNT);
        for (LightningRecipeEntry entry : strikeAndTransform) {
            Ingredient trigger = switch (entry.triggerKind()) {
                case NORMAL_LIGHTNING -> ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.AE2LT_LIGHTNING);
                case NATURAL_LIGHTNING -> ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.AE2LT_NATURAL_LIGHTNING);
                case FIRMAMENT_CORE -> Ingredient.EMPTY;
                case OVERLOAD_TNT -> overloadTntItem != Items.AIR ? Ingredient.of(overloadTntItem) : Ingredient.EMPTY;
            };
            if (trigger.isEmpty()) {
                continue;
            }
            List<SizedIngredient> inputs = new ArrayList<>();
            java.util.Set<Integer> unconsumedIndices = new java.util.HashSet<>();
            for (int i = 0; i < entry.consumedIngredients().size(); i++) {
                inputs.add(new SizedIngredient(entry.consumedIngredients().get(i), Math.max(1, entry.consumedCounts().get(i))));
            }
            for (int i = 0; i < entry.nonConsumedIngredients().size(); i++) {
                unconsumedIndices.add(inputs.size());
                inputs.add(new SizedIngredient(entry.nonConsumedIngredients().get(i), Math.max(1, entry.nonConsumedCounts().get(i))));
            }
            double energy = switch (entry.triggerKind()) {
                case NATURAL_LIGHTNING -> 8000.0;
                case OVERLOAD_TNT -> 16000.0;
                default -> 4000.0;
            };
            List<ItemStack> outs = entry.outputs().stream().map(ItemStack::copy).toList();
            SakuraJeiRecipe jeiRecipe = new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_REFLUENTOR,
                    SakuraMachineMode.LIGHTNING_TRANSFORM,
                    trigger,
                    Optional.empty(),
                    inputs,
                    Optional.empty(),
                    outs,
                    Optional.empty(),
                    energy,
                    entry.duration(),
                    null,
                    null
            );
            if (!unconsumedIndices.isEmpty()) {
                jeiRecipe = jeiRecipe.withUnconsumedInputs(unconsumedIndices);
            }
            results.add(jeiRecipe);
        }
        return results;
    }

    private record LightningRecipeEntry(
            TriggerKind triggerKind,
            List<Ingredient> consumedIngredients,
            List<Integer> consumedCounts,
            List<Ingredient> nonConsumedIngredients,
            List<Integer> nonConsumedCounts,
            List<ItemStack> outputs,
            int duration
    ) {
    }

    private static List<LightningRecipeEntry> collectAllowedRecipes(Level level) {
        List<LightningRecipeEntry> entries = new ArrayList<>();
        collectForType(level, TYPE_LIGHTNING_STRIKE, false, true, entries);
        collectForType(level, TYPE_LIGHTNING_TRANSFORM, false, false, entries);
        collectForType(level, TYPE_FIRMAMENT_CONVERSION, true, false, entries);
        collectOverloadTntRecipe(entries);
        return entries;
    }

    /**
     * Adds the Overload TNT processing recipe in Sakura Refluentor:
     * - ae2lt >= 2.1.5 + pigmeecraft: 1,000x ae2lt:lightning_collapse_matrix -> 1x pigmeecraft:research_note
     * - legacy ae2lt < 2.1.5:         1,000x ae2lt:lightning_collapse_matrix -> 1x ae2lt:research_note
     */
    private static void collectOverloadTntRecipe(List<LightningRecipeEntry> outList) {
        if (!SakuraMachineType.isAe2LtOverloadTntIntegrationActive()) {
            return;
        }
        Item overloadTnt = BuiltInRegistries.ITEM.get(ITEM_OVERLOAD_TNT);
        Item collapseMatrix = BuiltInRegistries.ITEM.get(ITEM_COLLAPSE_MATRIX);
        Item researchNote = resolveResearchNoteItem();
        if (overloadTnt == Items.AIR || collapseMatrix == Items.AIR || researchNote == Items.AIR) {
            return;
        }
        outList.add(new LightningRecipeEntry(
                TriggerKind.OVERLOAD_TNT,
                List.of(Ingredient.of(collapseMatrix)),
                List.of(OVERLOAD_MATRIX_COUNT),
                List.of(),
                List.of(),
                List.of(new ItemStack(researchNote, 1)),
                100
        ));
    }

    private static Item resolveResearchNoteItem() {
        if (SakuraMachineType.isAe2LtAtLeast215()) {
            Item pigmee = BuiltInRegistries.ITEM.get(ITEM_RESEARCH_NOTE_PIGMEE);
            if (pigmee != Items.AIR) {
                return pigmee;
            }
            return BuiltInRegistries.ITEM.get(ITEM_RESEARCH_NOTE_LEGACY);
        }
        Item legacy = BuiltInRegistries.ITEM.get(ITEM_RESEARCH_NOTE_LEGACY);
        if (legacy != Items.AIR) {
            return legacy;
        }
        return BuiltInRegistries.ITEM.get(ITEM_RESEARCH_NOTE_PIGMEE);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void collectForType(
            Level level,
            ResourceLocation typeId,
            boolean isFirmament,
            boolean isStrike,
            List<LightningRecipeEntry> outList
    ) {
        RecipeType rawType = BuiltInRegistries.RECIPE_TYPE.get(typeId);
        if (rawType == null) {
            return;
        }
        List<RecipeHolder<?>> holders = level.getRecipeManager().getAllRecipesFor(rawType);
        for (RecipeHolder<?> holder : holders) {
            Recipe<?> recipe = holder.value();
            if (isStrike) {
                LightningRecipeEntry strikeEntry = parseLightningStrikeRecipe(recipe);
                if (strikeEntry != null) {
                    outList.add(strikeEntry);
                }
                continue;
            }
            List<ItemStack> outputs = extractOutputs(recipe, level);
            if (outputs.isEmpty()) {
                continue;
            }
            List<Ingredient> ings = new ArrayList<>();
            List<Integer> counts = new ArrayList<>();
            extractInputsWithCounts(recipe, ings, counts);
            if (ings.isEmpty()) {
                continue;
            }
            TriggerKind kind = isFirmament
                    ? TriggerKind.FIRMAMENT_CORE
                    : (detectNaturalLightning(recipe) ? TriggerKind.NATURAL_LIGHTNING : TriggerKind.NORMAL_LIGHTNING);
            int duration = 80;
            if (isFirmament) {
                Object pt = invokeOrReadField(recipe, "processTime");
                if (pt instanceof Number n && n.intValue() > 0) {
                    duration = n.intValue();
                }
            }
            outList.add(new LightningRecipeEntry(kind, ings, counts, List.of(), List.of(), outputs, duration));
        }
    }

    /**
     * Parses ae2lt:lightning_strike (LightningStrikeRecipe):
     * - centerInput() + sum of requirements() blocks (separated by consume=true vs consume=false)
     * - centerOutput() as 1x output
     * - requiresNaturalLightning() -> NATURAL_LIGHTNING_MODULE vs LIGHTNING_MODULE
     */
    @Nullable
    private static LightningRecipeEntry parseLightningStrikeRecipe(Recipe<?> recipe) {
        Object centerInObj = invokeOrReadField(recipe, "centerInput");
        Object centerOutObj = invokeOrReadField(recipe, "centerOutput");
        if (!(centerInObj instanceof Block centerInBlock) || !(centerOutObj instanceof Block centerOutBlock)) {
            return null;
        }
        Item centerInItem = centerInBlock.asItem();
        Item centerOutItem = centerOutBlock.asItem();
        if (centerInItem == Items.AIR || centerOutItem == Items.AIR) {
            return null;
        }

        Map<Item, Integer> consumedMap = new LinkedHashMap<>();
        Map<Item, Integer> nonConsumedMap = new LinkedHashMap<>();
        consumedMap.merge(centerInItem, 1, Integer::sum);

        Object reqsObj = invokeOrReadField(recipe, "requirements");
        if (reqsObj instanceof Collection<?> reqs) {
            for (Object req : reqs) {
                Object blkObj = invokeOrReadField(req, "block");
                if (!(blkObj instanceof Block reqBlock)) {
                    continue;
                }
                Item reqItem = reqBlock.asItem();
                if (reqItem == Items.AIR) {
                    continue;
                }
                Object consumeObj = invokeOrReadField(req, "consume");
                boolean consume = !(consumeObj instanceof Boolean b) || b;
                if (consume) {
                    consumedMap.merge(reqItem, 1, Integer::sum);
                } else {
                    nonConsumedMap.merge(reqItem, 1, Integer::sum);
                }
            }
        }

        List<Ingredient> consumedIngs = new ArrayList<>();
        List<Integer> consumedCounts = new ArrayList<>();
        for (Map.Entry<Item, Integer> e : consumedMap.entrySet()) {
            consumedIngs.add(Ingredient.of(e.getKey()));
            consumedCounts.add(e.getValue());
        }

        List<Ingredient> nonConsumedIngs = new ArrayList<>();
        List<Integer> nonConsumedCounts = new ArrayList<>();
        for (Map.Entry<Item, Integer> e : nonConsumedMap.entrySet()) {
            nonConsumedIngs.add(Ingredient.of(e.getKey()));
            nonConsumedCounts.add(e.getValue());
        }

        TriggerKind kind = detectNaturalLightning(recipe)
                ? TriggerKind.NATURAL_LIGHTNING
                : TriggerKind.NORMAL_LIGHTNING;
        return new LightningRecipeEntry(
                kind,
                consumedIngs,
                consumedCounts,
                nonConsumedIngs,
                nonConsumedCounts,
                List.of(new ItemStack(centerOutItem, 1)),
                80
        );
    }

    private static void extractInputsWithCounts(Recipe<?> recipe, List<Ingredient> ings, List<Integer> counts) {
        for (String name : List.of(
                "inputs", "getInputs", "itemInputs", "getItemInputs",
                "getSizedIngredients", "sizedIngredients",
                "getInputItems", "inputItems", "getCatalysts", "getInput", "input", "ingredient", "getIngredient")) {
            Object raw = invokeOrReadField(recipe, name);
            if (raw != null && parseInputObject(raw, ings, counts)) {
                if (!ings.isEmpty()) {
                    return;
                }
            }
        }
        for (Ingredient ing : recipe.getIngredients()) {
            if (ing != null && !ing.isEmpty()) {
                ings.add(ing);
                counts.add(1);
            }
        }
    }

    private static boolean parseInputObject(Object raw, List<Ingredient> ings, List<Integer> counts) {
        if (raw instanceof SizedIngredient sized) {
            if (!sized.ingredient().isEmpty() && sized.count() > 0) {
                ings.add(sized.ingredient());
                counts.add(sized.count());
                return true;
            }
            return false;
        }
        if (raw instanceof ItemStack stack) {
            if (!stack.isEmpty() && stack.getCount() > 0) {
                ings.add(Ingredient.of(stack.copyWithCount(1)));
                counts.add(stack.getCount());
                return true;
            }
            return false;
        }
        if (raw instanceof Ingredient ing) {
            if (!ing.isEmpty()) {
                ings.add(ing);
                counts.add(1);
                return true;
            }
            return false;
        }
        if (raw instanceof Collection<?> coll) {
            boolean any = false;
            for (Object elem : coll) {
                if (parseInputObject(elem, ings, counts)) {
                    any = true;
                }
            }
            return any;
        }
        Object innerIng = invokeOrReadField(raw, "ingredient");
        if (innerIng == null) innerIng = invokeOrReadField(raw, "getIngredient");
        if (innerIng == null) innerIng = invokeOrReadField(raw, "item");
        if (innerIng == null) innerIng = invokeOrReadField(raw, "stack");
        if (innerIng == null) innerIng = invokeOrReadField(raw, "getStack");

        Object innerCount = invokeOrReadField(raw, "count");
        if (innerCount == null) innerCount = invokeOrReadField(raw, "getCount");
        if (innerCount == null) innerCount = invokeOrReadField(raw, "amount");
        if (innerCount == null) innerCount = invokeOrReadField(raw, "getAmount");

        int c = innerCount instanceof Number n ? Math.max(1, n.intValue()) : 1;
        if (innerIng instanceof Ingredient ing && !ing.isEmpty()) {
            ings.add(ing);
            counts.add(c);
            return true;
        }
        if (innerIng instanceof ItemStack st && !st.isEmpty()) {
            int finalCount = innerCount instanceof Number ? c : Math.max(1, st.getCount());
            ings.add(Ingredient.of(st.copyWithCount(1)));
            counts.add(finalCount);
            return true;
        }
        return false;
    }

    private static List<ItemStack> extractOutputs(Recipe<?> recipe, Level level) {
        List<ItemStack> list = new ArrayList<>();
        // 1. Check multi-output accessors first so recipes with both getResultStacks() and getResultStack() retain all outputs
        for (String name : List.of("getResultStacks", "itemResults", "getItemResults", "getItemOutputs", "getOutputs", "outputs", "getResults", "results")) {
            Object raw = invokeOrReadField(recipe, name);
            if (raw instanceof Collection<?> coll) {
                for (Object elem : coll) {
                    if (elem instanceof ItemStack st && !st.isEmpty()) {
                        list.add(st.copy());
                    } else {
                        Object sub = invokeOrReadField(elem, "stack");
                        if (sub == null) sub = invokeOrReadField(elem, "output");
                        if (sub == null) sub = invokeOrReadField(elem, "result");
                        if (sub == null) sub = invokeOrReadField(elem, "getStack");
                        if (sub instanceof ItemStack st && !st.isEmpty()) {
                            list.add(st.copy());
                        }
                    }
                }
                if (!list.isEmpty()) {
                    return list;
                }
            }
        }
        // 2. Single-output accessors
        for (String name : List.of("getResultStack", "getOutput", "output", "getResult", "result")) {
            Object raw = invokeOrReadField(recipe, name);
            if (raw instanceof ItemStack st && !st.isEmpty()) {
                list.add(st.copy());
                return list;
            }
        }
        ItemStack fallback = recipe.getResultItem(level.registryAccess()).copy();
        if (!fallback.isEmpty()) {
            list.add(fallback);
        }
        return list;
    }

    /**
     * Strictly checks {@code requires_natural_lightning} (and its Java method/field equivalents):
     * returns true ONLY when explicitly true; otherwise false (defaults to normal Lightning Module).
     */
    private static boolean detectNaturalLightning(Recipe<?> recipe) {
        for (String name : List.of(
                "requiresNaturalLightning",
                "requires_natural_lightning",
                "isRequiresNaturalLightning",
                "getRequiresNaturalLightning",
                "requireNaturalLightning",
                "isNaturalLightningRequired")) {
            Object res = invokeOrReadField(recipe, name);
            if (res instanceof Boolean b) {
                return b;
            }
        }
        return false;
    }

    @Nullable
    private static Object invokeOrReadField(Object target, String name) {
        if (target == null) {
            return null;
        }
        Class<?> cls = target.getClass();
        try {
            Method m = cls.getMethod(name);
            return m.invoke(target);
        } catch (Throwable ignored) {
        }
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }
}
