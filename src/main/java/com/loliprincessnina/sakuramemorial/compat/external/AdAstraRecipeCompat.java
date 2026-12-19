package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Pure-reflection Ad Astra ({@code ad_astra}) recipe adapter (zero compile-time dependency).
 * Adapts all 6 Ad Astra processing machine recipe types:
 * - Polymerizer: ad_astra:alloying (Alloy Foundry / Alloying)
 * - Synthesizer: ad_astra:compressing (Compressor)
 * - Phasor: ad_astra:cryo_freezing (Cryo Freezer), ad_astra:refining (Fuel Refinery),
 *           ad_astra:oxygen_loading (Oxygen Loader)
 * - Fabricator: ad_astra:nasa_workbench (NASA Workbench)
 */
public final class AdAstraRecipeCompat {

    public static final String MOD_ID = "ad_astra";
    private static final double DEFAULT_ENERGY = 16_000.0;
    private static final int DEFAULT_DURATION = 200;

    private AdAstraRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Polymerizer: Alloying (multi-item -> item) ====================

    public static Optional<MachineDynamicMatch> matchAlloying(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ad_astra:alloying")) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> rawIngs = extractIngredientList(invokeNoArg(recipe, "ingredients"));
                ItemStack out = extractItemStack(invokeNoArg(recipe, "result"));
                if (rawIngs.isEmpty() || out.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> collapsed = collapseIngredients(rawIngs);
                List<Ingredient> reqs = new ArrayList<>(collapsed.size());
                List<Integer> counts = new ArrayList<>(collapsed.size());
                for (SizedIngredient si : collapsed) {
                    reqs.add(si.ingredient());
                    counts.add(si.count());
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, reqs, counts);
                if (consumed == null) {
                    continue;
                }
                int duration = readCookingTime(recipe);
                double energy = readTotalEnergy(recipe, duration);
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(outs, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(energy, duration, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Synthesizer: Compressing (1 item -> 1 item) ====================

    public static Optional<MachineDynamicMatch> matchCompressing(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ad_astra:compressing")) {
            Recipe<?> recipe = holder.value();
            try {
                Object ingObj = invokeNoArg(recipe, "ingredient");
                ItemStack out = extractItemStack(invokeNoArg(recipe, "result"));
                if (!(ingObj instanceof Ingredient ing) || ing.isEmpty() || out.isEmpty()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(ing), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int duration = readCookingTime(recipe);
                double energy = readTotalEnergy(recipe, duration);
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(outs, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(energy, duration, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Phasor: Cryo Freezing (1 item -> 1 fluid) ====================

    public static Optional<MachineDynamicMatch> matchCryoFreezing(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ad_astra:cryo_freezing")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = invokeNoArg(recipe, "input");
                FluidStack outFluid = extractCommonStorageFluidStack(invokeNoArg(recipe, "result"));
                if (!(inObj instanceof Ingredient ing) || ing.isEmpty() || outFluid.isEmpty()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(ing), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int duration = readCookingTime(recipe);
                double energy = readTotalEnergy(recipe, duration);
                int maxBatch = Math.min(
                        MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel),
                        Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                for (int b = maxBatch; b >= 1; b--) {
                    Optional<FluidStack> scaled = Optional.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(List.of(), scaled)) {
                        final int finalBatch = b;
                        final FluidStack flCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(energy, duration, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(List.of(), Optional.of(flCopy.copyWithAmount(flCopy.getAmount() * finalBatch)));
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Phasor: Fuel Refining & Oxygen Loading (1 fluid -> 1 fluid) ====================

    public static Optional<MachineDynamicMatch> matchFluidToFluid(
            Level level, String recipeTypeId, @Nullable FluidTank fluidIn1, @Nullable FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                SizedFluidIngredient reqFluid = extractCommonStorageFluidIngredient(invokeNoArg(recipe, "input"));
                FluidStack outFluid = extractCommonStorageFluidStack(invokeNoArg(recipe, "result"));
                if (reqFluid == null || outFluid.isEmpty()) {
                    continue;
                }
                FluidTank matchedTank = null;
                for (FluidTank ft : tanks) {
                    if (ft != null && !ft.isEmpty() && reqFluid.test(ft.getFluid())) {
                        // Avoid infinite identity loop (e.g. ad_astra:oxygen -> ad_astra:oxygen in Oxygen Loader)
                        if (ft.getFluid().getFluid().isSame(outFluid.getFluid())
                                && reqFluid.amount() == outFluid.getAmount()) {
                            continue;
                        }
                        matchedTank = ft;
                        break;
                    }
                }
                if (matchedTank == null) {
                    continue;
                }
                int reqAmt = Math.max(1, reqFluid.amount());
                int duration = readCookingTime(recipe);
                double energy = readTotalEnergy(recipe, duration);
                int maxBatch = Math.min(
                        Math.min(maxParallel, matchedTank.getFluidAmount() / reqAmt),
                        Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                for (int b = maxBatch; b >= 1; b--) {
                    Optional<FluidStack> scaled = Optional.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(List.of(), scaled)) {
                        final int finalBatch = b;
                        final FluidTank ft = matchedTank;
                        final FluidStack flCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(energy, duration, finalBatch, () -> {
                            ft.drain(reqAmt * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            sink.deliver(List.of(), Optional.of(flCopy.copyWithAmount(flCopy.getAmount() * finalBatch)));
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Fabricator: NASA Workbench (multi-item -> rocket/vehicle) ====================

    public static Optional<MachineDynamicMatch> matchNasaWorkbench(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ad_astra:nasa_workbench")) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> rawIngs = extractIngredientList(invokeNoArg(recipe, "ingredients"));
                ItemStack out = extractItemStack(invokeNoArg(recipe, "result"));
                if (rawIngs.isEmpty() || out.isEmpty()) {
                    continue;
                }
                List<SizedIngredient> collapsed = collapseIngredients(rawIngs);
                List<Ingredient> reqs = new ArrayList<>(collapsed.size());
                List<Integer> counts = new ArrayList<>(collapsed.size());
                for (SizedIngredient si : collapsed) {
                    reqs.add(si.ingredient());
                    counts.add(si.count());
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, reqs, counts);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(outs, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(DEFAULT_ENERGY, DEFAULT_DURATION, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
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
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> out = new ArrayList<>();

        // 1. Alloying (Polymerizer)
        Ingredient alloyFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.AD_ASTRA_ALLOYING);
        int idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ad_astra:alloying")) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> rawIngs = extractIngredientList(invokeNoArg(recipe, "ingredients"));
                ItemStack result = extractItemStack(invokeNoArg(recipe, "result"));
                if (rawIngs.isEmpty() || result.isEmpty()) {
                    continue;
                }
                int duration = readCookingTime(recipe);
                double energy = readTotalEnergy(recipe, duration);
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE,
                        alloyFn, Optional.empty(),
                        collapseIngredients(rawIngs), Optional.empty(),
                        List.of(result.copy()), Optional.empty(),
                        energy, duration, null, null, null, null, null,
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "ad_astra/alloying_" + idx++)
                ));
            } catch (Throwable ignored) {
            }
        }

        // 2. Compressing (Synthesizer)
        Ingredient compFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.AD_ASTRA_COMPRESSING);
        idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ad_astra:compressing")) {
            Recipe<?> recipe = holder.value();
            try {
                Object ingObj = invokeNoArg(recipe, "ingredient");
                ItemStack result = extractItemStack(invokeNoArg(recipe, "result"));
                if (!(ingObj instanceof Ingredient ing) || ing.isEmpty() || result.isEmpty()) {
                    continue;
                }
                int duration = readCookingTime(recipe);
                double energy = readTotalEnergy(recipe, duration);
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE,
                        compFn, Optional.empty(),
                        List.of(new SizedIngredient(ing, 1)), Optional.empty(),
                        List.of(result.copy()), Optional.empty(),
                        energy, duration, null, null, null, null, null,
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "ad_astra/compressing_" + idx++)
                ));
            } catch (Throwable ignored) {
            }
        }

        // 3. Cryo Freezing (Phasor)
        Ingredient cryoFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.AD_ASTRA_CRYO_FREEZING);
        idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ad_astra:cryo_freezing")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = invokeNoArg(recipe, "input");
                FluidStack outFluid = extractCommonStorageFluidStack(invokeNoArg(recipe, "result"));
                if (!(inObj instanceof Ingredient ing) || ing.isEmpty() || outFluid.isEmpty()) {
                    continue;
                }
                int duration = readCookingTime(recipe);
                double energy = readTotalEnergy(recipe, duration);
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID,
                        cryoFn, Optional.empty(),
                        List.of(new SizedIngredient(ing, 1)), Optional.empty(),
                        List.of(), Optional.of(outFluid.copy()),
                        energy, duration, null, null, null, null, null,
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "ad_astra/cryo_freezing_" + idx++)
                ));
            } catch (Throwable ignored) {
            }
        }

        // 4. Fuel Refining (Phasor)
        collectFluidToFluidJei(level, "ad_astra:refining", ModuleRecipeGroups.AD_ASTRA_REFINING, "refining", out);

        // 5. Oxygen Loading (Phasor)
        collectFluidToFluidJei(level, "ad_astra:oxygen_loading", ModuleRecipeGroups.AD_ASTRA_OXYGEN_LOADING, "oxygen_loading", out);

        // 6. NASA Workbench (Fabricator)
        Ingredient nasaFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.AD_ASTRA_NASA_WORKBENCH);
        idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "ad_astra:nasa_workbench")) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> rawIngs = extractIngredientList(invokeNoArg(recipe, "ingredients"));
                ItemStack result = extractItemStack(invokeNoArg(recipe, "result"));
                if (rawIngs.isEmpty() || result.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING,
                        nasaFn, Optional.empty(),
                        collapseIngredients(rawIngs), Optional.empty(),
                        List.of(result.copy()), Optional.empty(),
                        DEFAULT_ENERGY, DEFAULT_DURATION, null, null, null, null, null,
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "ad_astra/nasa_workbench_" + idx++)
                ));
            } catch (Throwable ignored) {
            }
        }

        return out;
    }

    private static void collectFluidToFluidJei(
            Level level, String recipeTypeId, ResourceLocation group, String slug, List<SakuraJeiRecipe> out
    ) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(group);
        int idx = 0;
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, recipeTypeId)) {
            Recipe<?> recipe = holder.value();
            try {
                SizedFluidIngredient reqFluid = extractCommonStorageFluidIngredient(invokeNoArg(recipe, "input"));
                FluidStack outFluid = extractCommonStorageFluidStack(invokeNoArg(recipe, "result"));
                if (reqFluid == null || outFluid.isEmpty()) {
                    continue;
                }
                int duration = readCookingTime(recipe);
                double energy = readTotalEnergy(recipe, duration);
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                        fn, Optional.empty(),
                        List.of(), Optional.of(reqFluid),
                        List.of(), Optional.of(outFluid.copy()),
                        energy, duration, null, null, null, null, null,
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "ad_astra/" + slug + "_" + idx++)
                ));
            } catch (Throwable ignored) {
            }
        }
    }

    // ==================== Reflection & common_storage_lib Helpers ====================

    private static int readCookingTime(Recipe<?> recipe) {
        Object v = invokeNoArg(recipe, "cookingTime");
        if (v instanceof Number n && n.intValue() > 0) {
            return n.intValue();
        }
        return DEFAULT_DURATION;
    }

    private static double readTotalEnergy(Recipe<?> recipe, int duration) {
        Object v = invokeNoArg(recipe, "energy");
        if (v instanceof Number n && n.doubleValue() > 0) {
            return Math.max(1.0, n.doubleValue() * Math.max(1, duration));
        }
        return DEFAULT_ENERGY;
    }

    private static List<Ingredient> extractIngredientList(@Nullable Object obj) {
        if (!(obj instanceof List<?> list) || list.isEmpty()) {
            return List.of();
        }
        List<Ingredient> out = new ArrayList<>(list.size());
        for (Object e : list) {
            if (e instanceof Ingredient ing && !ing.isEmpty()) {
                out.add(ing);
            }
        }
        return out;
    }

    private static List<SizedIngredient> collapseIngredients(List<Ingredient> raw) {
        Map<String, Ingredient> byKey = new LinkedHashMap<>();
        Map<String, Integer> countByKey = new LinkedHashMap<>();
        for (Ingredient ing : raw) {
            if (ing == null || ing.isEmpty()) {
                continue;
            }
            String key = ingredientKey(ing);
            byKey.putIfAbsent(key, ing);
            countByKey.merge(key, 1, Integer::sum);
        }
        List<SizedIngredient> result = new ArrayList<>(byKey.size());
        for (Map.Entry<String, Ingredient> entry : byKey.entrySet()) {
            result.add(new SizedIngredient(entry.getValue(), countByKey.get(entry.getKey())));
        }
        return result;
    }

    private static String ingredientKey(Ingredient ing) {
        ItemStack[] items = ing.getItems();
        if (items.length == 0) {
            return ing.toString();
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(items.length, 6); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(items[i].getItem()));
            if (!items[i].isComponentsPatchEmpty()) {
                sb.append(items[i].getComponentsPatch());
            }
        }
        sb.append('#').append(items.length);
        return sb.toString();
    }

    private static ItemStack extractItemStack(@Nullable Object obj) {
        return obj instanceof ItemStack st ? st : ItemStack.EMPTY;
    }

    /**
     * Converts {@code earth.terrarium.common_storage_lib.resources.ResourceStack<FluidResource>}
     * to a NeoForge {@link FluidStack}.
     */
    private static FluidStack extractCommonStorageFluidStack(@Nullable Object resourceStackObj) {
        if (resourceStackObj == null) {
            return FluidStack.EMPTY;
        }
        if (resourceStackObj instanceof FluidStack fs) {
            return fs;
        }
        try {
            Object amtObj = invokeNoArg(resourceStackObj, "amount");
            long amount = amtObj instanceof Number n ? n.longValue() : 0L;
            Object resObj = invokeNoArg(resourceStackObj, "resource");
            if (resObj == null || amount <= 0L) {
                return FluidStack.EMPTY;
            }
            Object fluidObj = invokeNoArg(resObj, "getType");
            if (fluidObj instanceof Fluid fluid && fluid != Fluids.EMPTY) {
                return new FluidStack(fluid, (int) Math.min(Integer.MAX_VALUE, amount));
            }
        } catch (Throwable ignored) {
        }
        return FluidStack.EMPTY;
    }

    /**
     * Converts {@code earth.terrarium.common_storage_lib.resources.fluid.ingredient.SizedFluidIngredient}
     * to a NeoForge {@link SizedFluidIngredient}.
     */
    @Nullable
    private static SizedFluidIngredient extractCommonStorageFluidIngredient(@Nullable Object cslSizedIng) {
        if (cslSizedIng == null) {
            return null;
        }
        if (cslSizedIng instanceof SizedFluidIngredient sfi) {
            return sfi;
        }
        try {
            Object amtObj = invokeNoArg(cslSizedIng, "getAmount");
            if (amtObj == null) {
                amtObj = invokeNoArg(cslSizedIng, "amount");
            }
            int amount = amtObj instanceof Number n ? Math.max(1, n.intValue()) : 1;
            Object fluidsObj = invokeNoArg(cslSizedIng, "getFluids");
            if (fluidsObj instanceof List<?> list && !list.isEmpty()) {
                List<Fluid> fluids = new ArrayList<>(list.size());
                for (Object elem : list) {
                    FluidStack fs = extractCommonStorageFluidStack(elem);
                    if (!fs.isEmpty() && !fluids.contains(fs.getFluid())) {
                        fluids.add(fs.getFluid());
                    }
                }
                if (!fluids.isEmpty()) {
                    FluidIngredient fi = FluidIngredient.of(fluids.toArray(new Fluid[0]));
                    return new SizedFluidIngredient(fi, amount);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    @Nullable
    private static Object invokeNoArg(@Nullable Object target, String methodName) {
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod(methodName);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
