package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Isolated soft-dependency adapter for Actually Additions recipes:
 * - actuallyadditions:laser (Sakura Refluentor + Atomic Reconstructor Module)
 * - actuallyadditions:empowering (Sakura Refluentor + Empowerer Module)
 */
public final class ActuallyAdditionsRecipeCompat {

    private static final ResourceLocation LASER_TYPE_ID = ResourceLocation.parse("actuallyadditions:laser");
    private static final ResourceLocation EMPOWER_TYPE_ID = ResourceLocation.parse("actuallyadditions:empower");
    private static final ResourceLocation EMPOWERING_TYPE_ID = ResourceLocation.parse("actuallyadditions:empowering");
    private static final ResourceLocation CRUSHING_TYPE_ID = ResourceLocation.parse("actuallyadditions:crushing");

    private ActuallyAdditionsRecipeCompat() {
    }

    public static Optional<MachineDynamicMatch> matchLaser(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (Recipe<?> recipe : getRecipesOfType(level, LASER_TYPE_ID)) {
            try {
                Ingredient input = invokeMethod(recipe, "getInput", Ingredient.class);
                if (input == null || input.isEmpty()) {
                    var ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        input = ings.getFirst();
                    }
                }
                ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
                if (input == null || input.isEmpty() || result.isEmpty()) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(input), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(result), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = result.copy();
                        double energy = extractEnergy(recipe, 1000.0);
                        return Optional.of(new MachineDynamicMatch(
                                energy,
                                40,
                                finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                                }
                        ));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchEmpowerer(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (RecipeHolder<?> holder : getEmpowererRecipeHolders(level)) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> ingredients = extractEmpowererIngredients(recipe);
                ItemStack result = extractEmpowererResult(recipe, level);
                if (ingredients.isEmpty() || result.isEmpty()) {
                    continue;
                }
                List<Integer> counts = new ArrayList<>(ingredients.size());
                for (int i = 0; i < ingredients.size(); i++) {
                    counts.add(1);
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ingredients, counts);
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(result), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = result.copy();
                        double energy = extractEnergy(recipe, 5000.0);
                        int time = extractTime(recipe, 50);
                        return Optional.of(new MachineDynamicMatch(
                                energy,
                                time,
                                finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                                }
                        ));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    /**
     * Extracts merged input ingredients (base + all modifiers) from an {@code actuallyadditions:empowering} recipe.
     * Supports Actually Additions 1.21.1's {@code base} + {@code modifiers} structure as well as
     * legacy {@code getStandOne..Four} / {@code getModifier1..4} accessors and direct field fallback.
     */
    private static List<Ingredient> extractEmpowererIngredients(Recipe<?> recipe) {
        List<Ingredient> result = new ArrayList<>();

        // 1. Base ingredient
        Ingredient base = null;
        for (String method : List.of("getBase", "base", "getInput", "getBaseInput")) {
            Ingredient candidate = invokeMethod(recipe, method, Ingredient.class);
            if (candidate != null && !candidate.isEmpty()) {
                base = candidate;
                break;
            }
        }
        if (base == null) {
            for (String field : List.of("base", "input")) {
                Ingredient candidate = readField(recipe, field, Ingredient.class);
                if (candidate != null && !candidate.isEmpty()) {
                    base = candidate;
                    break;
                }
            }
        }
        if (base != null && !base.isEmpty()) {
            result.add(base);
        }

        // 2. Modifiers list / array / individual getters
        List<Ingredient> mods = new ArrayList<>();
        for (String method : List.of("getModifiers", "modifiers", "getStandInputs", "getStands")) {
            Object raw = invokeRaw(recipe, method);
            collectIngredientsFromObject(raw, mods);
            if (!mods.isEmpty()) {
                break;
            }
        }
        if (mods.isEmpty()) {
            for (String method : List.of("getStandOne", "getStandTwo", "getStandThree", "getStandFour")) {
                Ingredient mod = invokeMethod(recipe, method, Ingredient.class);
                if (mod != null && !mod.isEmpty()) {
                    mods.add(mod);
                }
            }
        }
        if (mods.isEmpty()) {
            for (String method : List.of("getModifier1", "getModifier2", "getModifier3", "getModifier4")) {
                Ingredient mod = invokeMethod(recipe, method, Ingredient.class);
                if (mod != null && !mod.isEmpty()) {
                    mods.add(mod);
                }
            }
        }
        if (mods.isEmpty()) {
            Object rawField = readFieldRaw(recipe, "modifiers");
            collectIngredientsFromObject(rawField, mods);
        }
        result.addAll(mods);

        // 3. Fallback to vanilla Recipe#getIngredients() if base/modifiers could not be fully resolved
        if (result.isEmpty() || (mods.isEmpty() && recipe.getIngredients().size() > result.size())) {
            List<Ingredient> fallback = new ArrayList<>();
            for (Ingredient ing : recipe.getIngredients()) {
                if (ing != null && !ing.isEmpty()) {
                    fallback.add(ing);
                }
            }
            if (fallback.size() > result.size()) {
                return fallback;
            }
        }
        return result;
    }

    private static void collectIngredientsFromObject(Object raw, List<Ingredient> target) {
        if (raw instanceof Collection<?> col) {
            for (Object elem : col) {
                if (elem instanceof Ingredient ing && !ing.isEmpty()) {
                    target.add(ing);
                }
            }
        } else if (raw instanceof Ingredient[] arr) {
            for (Ingredient ing : arr) {
                if (ing != null && !ing.isEmpty()) {
                    target.add(ing);
                }
            }
        }
    }

    private static ItemStack extractEmpowererResult(Recipe<?> recipe, Level level) {
        for (String method : List.of("getOutput", "getResult", "result")) {
            ItemStack st = invokeMethod(recipe, method, ItemStack.class);
            if (st != null && !st.isEmpty()) {
                return st.copy();
            }
        }
        ItemStack res = recipe.getResultItem(level.registryAccess());
        if (res != null && !res.isEmpty()) {
            return res.copy();
        }
        for (String field : List.of("output", "result")) {
            ItemStack st = readField(recipe, field, ItemStack.class);
            if (st != null && !st.isEmpty()) {
                return st.copy();
            }
        }
        return ItemStack.EMPTY;
    }

    private static final ResourceLocation PRESSING_TYPE_ID = ResourceLocation.parse("actuallyadditions:pressing");
    private static final ResourceLocation FERMENTING_TYPE_ID = ResourceLocation.parse("actuallyadditions:fermenting");

    /**
     * Actually Additions Canola Press (actuallyadditions:pressing): Item -> Fluid for Sakura Phasor.
     */
    public static Optional<MachineDynamicMatch> matchPressing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (Recipe<?> recipe : getRecipesOfType(level, PRESSING_TYPE_ID)) {
            try {
                Ingredient input = invokeMethod(recipe, "getInput", Ingredient.class);
                if (input == null || input.isEmpty()) {
                    input = invokeMethod(recipe, "getIngredient", Ingredient.class);
                }
                if (input == null || input.isEmpty()) {
                    input = readField(recipe, "input", Ingredient.class);
                }
                if (input == null || input.isEmpty()) {
                    input = readField(recipe, "ingredient", Ingredient.class);
                }
                if (input == null || input.isEmpty()) {
                    var ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        input = ings.getFirst();
                    }
                }
                if (input == null || input.isEmpty()) {
                    continue;
                }

                FluidStack outFluid = extractFluidFieldOrMethod(recipe,
                        List.of("getOutput", "getFluid", "output", "fluid"),
                        List.of("output", "fluid", "result"));
                if (outFluid.isEmpty()) {
                    continue;
                }

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(input), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    FluidStack scaled = outFluid.copyWithAmount(outFluid.getAmount() * b);
                    if (sink.canFit(List.of(), Optional.of(scaled))) {
                        final int finalBatch = b;
                        final FluidStack outCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(800.0, 40, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(List.of(), Optional.of(outCopy.copyWithAmount(outCopy.getAmount() * finalBatch)));
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    /**
     * Actually Additions Fermenting Barrel (actuallyadditions:fermenting): Fluid -> Fluid for Sakura Phasor.
     */
    public static Optional<MachineDynamicMatch> matchFermenting(
            Level level,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (FluidTank ft : tanks) {
            FluidStack tankFluid = ft.getFluid();
            if (tankFluid.isEmpty()) {
                continue;
            }
            for (Recipe<?> recipe : getRecipesOfType(level, FERMENTING_TYPE_ID)) {
                try {
                    FluidStack reqFluid = extractFluidFieldOrMethod(recipe,
                            List.of("getInput", "input", "getInputFluid"),
                            List.of("input", "inputFluid", "ingredient"));
                    FluidStack outFluid = extractFluidFieldOrMethod(recipe,
                            List.of("getOutput", "output", "getOutputFluid", "result"),
                            List.of("output", "outputFluid", "result"));
                    if (reqFluid.isEmpty() || outFluid.isEmpty()) {
                        continue;
                    }
                    if (!FluidStack.isSameFluidSameComponents(tankFluid, reqFluid)
                            || tankFluid.getAmount() < reqFluid.getAmount()) {
                        continue;
                    }
                    int reqAmt = Math.max(1, reqFluid.getAmount());
                    int unitScale = Math.max(1, 1000 / reqAmt);
                    int maxOps = Math.min(maxParallel * unitScale, tankFluid.getAmount() / reqAmt);
                    int fitOps = maxOps;
                    while (fitOps > 0) {
                        FluidStack scaledOut = outFluid.copyWithAmount(outFluid.getAmount() * fitOps);
                        if (sink.canFit(List.of(), Optional.of(scaledOut))) {
                            final int fOps = fitOps;
                            final int drainAmt = reqAmt * fOps;
                            final FluidStack outCopy = outFluid.copy();
                            int logicalBatch = Math.max(1, (int) Math.ceil(fOps / (double) unitScale));
                            return Optional.of(new MachineDynamicMatch(800.0, 60, logicalBatch, () -> {
                                ft.drain(drainAmt, IFluidHandler.FluidAction.EXECUTE);
                                sink.deliver(List.of(), Optional.of(outCopy.copyWithAmount(outCopy.getAmount() * fOps)));
                            }));
                        }
                        fitOps = fitOps > 100 ? fitOps / 2 : fitOps - 1;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return Optional.empty();
    }

    private static FluidStack extractFluidFieldOrMethod(Recipe<?> recipe, List<String> methods, List<String> fields) {
        for (String m : methods) {
            FluidStack fs = invokeMethod(recipe, m, FluidStack.class);
            if (fs != null && !fs.isEmpty()) {
                return fs.copy();
            }
        }
        for (String f : fields) {
            FluidStack fs = readField(recipe, f, FluidStack.class);
            if (fs != null && !fs.isEmpty()) {
                return fs.copy();
            }
        }
        return FluidStack.EMPTY;
    }

    /**
     * Actually Additions Crusher (actuallyadditions:crushing): handles primary output and
     * chance-based secondary byproduct output for Sakura Disintegrator.
     */
    public static Optional<MachineDynamicMatch> matchCrusher(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (Recipe<?> recipe : getRecipesOfType(level, CRUSHING_TYPE_ID)) {
            try {
                Ingredient input = invokeMethod(recipe, "getInput", Ingredient.class);
                if (input == null || input.isEmpty()) {
                    var ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        input = ings.getFirst();
                    }
                }
                if (input == null || input.isEmpty()) {
                    continue;
                }
                ItemStack primary = extractPrimaryCrusherOutput(recipe, level);
                if (primary.isEmpty()) {
                    continue;
                }
                ItemStack secondary = extractSecondaryCrusherOutput(recipe);
                float secondaryChance = extractSecondaryCrusherChance(recipe);

                List<ItemStack> maxPossible = new ArrayList<>();
                maxPossible.add(primary.copy());
                if (!secondary.isEmpty() && secondaryChance > 0.0F) {
                    maxPossible.add(secondary.copy());
                }

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(input), List.of(1));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaledMax = MachineDynamicMatch.scaleOutputs(maxPossible, b);
                    if (sink.canFit(scaledMax, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack primCopy = primary.copy();
                        final ItemStack secCopy = secondary.copy();
                        final float secChance = secondaryChance;
                        return Optional.of(new MachineDynamicMatch(
                                1200.0,
                                60,
                                finalBatch,
                                () -> {
                                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                    List<ItemStack> delivered = new ArrayList<>();
                                    delivered.add(primCopy.copyWithCount(primCopy.getCount() * finalBatch));
                                    if (!secCopy.isEmpty() && secChance > 0.0F) {
                                        int secCount = 0;
                                        if (secChance >= 0.999F) {
                                            secCount = secCopy.getCount() * finalBatch;
                                        } else {
                                            for (int i = 0; i < finalBatch; i++) {
                                                if (level.random.nextFloat() < secChance) {
                                                    secCount += secCopy.getCount();
                                                }
                                            }
                                        }
                                        if (secCount > 0) {
                                            delivered.add(secCopy.copyWithCount(secCount));
                                        }
                                    }
                                    sink.deliver(delivered, Optional.empty());
                                }
                        ));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    private static ItemStack extractPrimaryCrusherOutput(Recipe<?> recipe, Level level) {
        for (String name : List.of("getOutputOne", "outputOne", "getPrimaryOutput")) {
            Object raw = invokeRaw(recipe, name);
            if (raw instanceof ItemStack st && !st.isEmpty()) {
                return st.copy();
            }
        }
        return recipe.getResultItem(level.registryAccess()).copy();
    }

    private static ItemStack extractSecondaryCrusherOutput(Recipe<?> recipe) {
        for (String name : List.of("getOutputTwo", "outputTwo", "getSecondaryOutput")) {
            Object raw = invokeRaw(recipe, name);
            if (raw instanceof ItemStack st && !st.isEmpty()) {
                return st.copy();
            }
        }
        return ItemStack.EMPTY;
    }

    private static float extractSecondaryCrusherChance(Recipe<?> recipe) {
        for (String name : List.of("getSecondChance", "secondChance", "getSecondaryChance")) {
            Object raw = invokeRaw(recipe, name);
            if (raw instanceof Number n) {
                float v = n.floatValue();
                // Some versions store 0..100 integer percentages, others 0..1 floats
                return v > 1.0F ? Math.min(1.0F, v / 100.0F) : Math.max(0.0F, v);
            }
        }
        return 1.0F;
    }

    private static double extractEnergy(Recipe<?> recipe, double fallback) {
        for (String name : List.of("getEnergy", "energy", "getEnergyPerStand")) {
            Object v = invokeRaw(recipe, name);
            if (v instanceof Number n && n.doubleValue() > 0) {
                double val = name.equals("getEnergyPerStand") ? n.doubleValue() * 4.0 : n.doubleValue();
                return Math.max(500.0, val);
            }
        }
        for (String field : List.of("energy", "energyPerStand")) {
            Object v = readFieldRaw(recipe, field);
            if (v instanceof Number n && n.doubleValue() > 0) {
                double val = field.equals("energyPerStand") ? n.doubleValue() * 4.0 : n.doubleValue();
                return Math.max(500.0, val);
            }
        }
        return fallback;
    }

    private static int extractTime(Recipe<?> recipe, int fallback) {
        for (String name : List.of("getTime", "time")) {
            Object v = invokeRaw(recipe, name);
            if (v instanceof Number n && n.intValue() > 0) {
                return n.intValue();
            }
        }
        Object v = readFieldRaw(recipe, "time");
        if (v instanceof Number n && n.intValue() > 0) {
            return n.intValue();
        }
        return fallback;
    }

    private static <T> T readField(Object target, String name, Class<T> type) {
        Object res = readFieldRaw(target, name);
        return type.isInstance(res) ? type.cast(res) : null;
    }

    private static Object readFieldRaw(Object target, String name) {
        if (target == null) {
            return null;
        }
        Class<?> cls = target.getClass();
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

    private static <T> T invokeMethod(Object target, String name, Class<T> type) {
        Object res = invokeRaw(target, name);
        return type.isInstance(res) ? type.cast(res) : null;
    }

    private static Object invokeRaw(Object target, String name) {
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static List<RecipeHolder<?>> getEmpowererRecipeHolders(Level level) {
        List<RecipeHolder<?>> out = new ArrayList<>();
        java.util.Set<ResourceLocation> seen = new java.util.HashSet<>();
        for (ResourceLocation typeId : List.of(EMPOWER_TYPE_ID, EMPOWERING_TYPE_ID)) {
            for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId.toString())) {
                if (seen.add(holder.id())) {
                    out.add(holder);
                }
            }
        }
        return out;
    }

    private static List<Recipe<?>> getRecipesOfType(Level level, ResourceLocation typeId) {
        List<RecipeHolder<?>> holders = com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId.toString());
        List<Recipe<?>> result = new ArrayList<>(holders.size());
        for (RecipeHolder<?> holder : holders) {
            result.add(holder.value());
        }
        return result;
    }

    public static List<SakuraJeiRecipe> collectJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient laserMod = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.AA_LASER);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, LASER_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient input = invokeMethod(recipe, "getInput", Ingredient.class);
                if (input == null || input.isEmpty()) {
                    var ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        input = ings.getFirst();
                    }
                }
                ItemStack out = recipe.getResultItem(level.registryAccess()).copy();
                if (input == null || input.isEmpty() || out.isEmpty()) {
                    continue;
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_REFLUENTOR,
                        SakuraMachineMode.ATOMIC_RECONSTRUCTOR,
                        laserMod,
                        Optional.empty(),
                        List.of(new SizedIngredient(input, 1)),
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        extractEnergy(recipe, 1000.0),
                        40,
                        null,
                        null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        Ingredient empMod = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.AA_EMPOWERER);
        for (RecipeHolder<?> holder : getEmpowererRecipeHolders(level)) {
            Recipe<?> recipe = holder.value();
            try {
                List<Ingredient> rawInputs = extractEmpowererIngredients(recipe);
                List<SizedIngredient> inputs = new ArrayList<>(rawInputs.size());
                for (Ingredient ing : rawInputs) {
                    inputs.add(new SizedIngredient(ing, 1));
                }
                ItemStack out = extractEmpowererResult(recipe, level);
                if (inputs.isEmpty() || out.isEmpty()) {
                    continue;
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_REFLUENTOR,
                        SakuraMachineMode.EMPOWERER,
                        empMod,
                        Optional.empty(),
                        inputs,
                        Optional.empty(),
                        List.of(out),
                        Optional.empty(),
                        extractEnergy(recipe, 5000.0),
                        extractTime(recipe, 50),
                        null,
                        null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        // Crusher (with secondary byproduct chance -> Sakura Disintegrator)
        Ingredient crusherMod = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.AA_CRUSHING);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, CRUSHING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient input = invokeMethod(recipe, "getInput", Ingredient.class);
                if (input == null || input.isEmpty()) {
                    var ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        input = ings.getFirst();
                    }
                }
                ItemStack primary = extractPrimaryCrusherOutput(recipe, level);
                ItemStack secondary = extractSecondaryCrusherOutput(recipe);
                float secondaryChance = extractSecondaryCrusherChance(recipe);
                if (input == null || input.isEmpty() || primary.isEmpty()) {
                    continue;
                }
                List<ItemStack> outs = new ArrayList<>();
                List<Float> chances = new ArrayList<>();
                outs.add(primary);
                chances.add(1.0F);
                if (!secondary.isEmpty() && secondaryChance > 0.0F) {
                    outs.add(secondary);
                    chances.add(secondaryChance);
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DISINTEGRATOR,
                        SakuraMachineMode.CRUSHING,
                        crusherMod,
                        Optional.empty(),
                        List.of(new SizedIngredient(input, 1)),
                        Optional.empty(),
                        outs,
                        Optional.empty(),
                        extractEnergy(recipe, 1200.0),
                        40,
                        null,
                        null
                ).withOutputChances(chances).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        // Canola Press (Item -> Fluid, Sakura Phasor)
        Ingredient pressMod = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.AA_CANOLA_PRESS);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, PRESSING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient input = invokeMethod(recipe, "getInput", Ingredient.class);
                if (input == null || input.isEmpty()) {
                    var ings = recipe.getIngredients();
                    if (!ings.isEmpty()) {
                        input = ings.getFirst();
                    }
                }
                FluidStack outFluid = extractFluidFieldOrMethod(recipe,
                        List.of("getOutput", "getFluid", "output", "fluid"),
                        List.of("output", "fluid", "result"));
                if (input == null || input.isEmpty() || outFluid.isEmpty()) {
                    continue;
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR,
                        SakuraMachineMode.SOLID_TO_FLUID,
                        pressMod,
                        Optional.empty(),
                        List.of(new SizedIngredient(input, 1)),
                        Optional.empty(),
                        List.of(),
                        Optional.of(outFluid),
                        extractEnergy(recipe, 1000.0),
                        40,
                        null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        // Fermenting Barrel (Fluid -> Fluid, Sakura Phasor)
        Ingredient fermMod = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.AA_FERMENTING);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, FERMENTING_TYPE_ID.toString())) {
            Recipe<?> recipe = holder.value();
            try {
                FluidStack inFluid = extractFluidFieldOrMethod(recipe,
                        List.of("getInput", "input", "getInputFluid"),
                        List.of("input", "inputFluid", "ingredient"));
                FluidStack outFluid = extractFluidFieldOrMethod(recipe,
                        List.of("getOutput", "output", "getOutputFluid", "result"),
                        List.of("output", "outputFluid", "result"));
                if (inFluid.isEmpty() || outFluid.isEmpty()) {
                    continue;
                }
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR,
                        SakuraMachineMode.FLUID_TO_SOLID,
                        fermMod,
                        Optional.empty(),
                        List.of(),
                        Optional.of(net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient.of(inFluid.getFluid(), inFluid.getAmount())),
                        List.of(),
                        Optional.of(outFluid),
                        extractEnergy(recipe, 1000.0),
                        extractTime(recipe, 40),
                        null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }
}
