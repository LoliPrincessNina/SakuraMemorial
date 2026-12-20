package com.loliprincessnina.sakuramemorial.compat.external;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Reflection-isolated generic adapter for the 7 AE2 addon mods:
 * - extendedae: circuit_cutter, crystal_assembler
 * - extendedae_plus: circuit_cutter_plus / super_circuit_cutter, crystal_assembler_plus / super_crystal_assembler
 * - advanced_ae: reaction
 * - neoecoae: integrated_working_station, large_integrated_working_station (pure recipes without neoforge:mod_loaded)
 * - neoecoprototype: processor_assembler, dissociation
 * - ae2cs: circuit_etcher, crystal_aggregator, crystal_infuser, crystal_pulverizer,
 *          entropy_variation_reaction_chamber, pulse_centrifuge
 * - appgen: synthesizing (Genesis Synthesizer)
 */
public final class Ae2AddonsRecipeCompat {

    private static final Map<RecipeManager, Map<ResourceLocation, Boolean>> MOD_LOADED_CONDITION_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    private Ae2AddonsRecipeCompat() {
    }

    public static Optional<MachineDynamicMatch> matchGenericAddonRecipe(
            Level level,
            List<String> candidateRecipeTypeIds,
            ItemStackHandler inputItems,
            @Nullable FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        return matchGenericAddonRecipe(level, candidateRecipeTypeIds, inputItems, inputFluidTank, maxParallel, sink, holder -> true);
    }

    /**
     * Checks whether a {@code neoecoae:large_integrated_working_station} recipe should be adapted
     * by the ECO Large Working Station Module:
     * - Pure recipes (no {@code neoforge:mod_loaded} condition)
     * - All Large Working Station upgrade cards ({@code neoecoae:integrated_working_station_module_*})
     * - Large Working Station Smart Cooling Controller ({@code neoecoae:large_integrated_working_station_smart_cooling_module})
     */
    private static boolean isAllowedEcoLargeWorkingStationRecipe(Level level, RecipeHolder<?> holder) {
        if (!hasModLoadedCondition(level, holder.id())) {
            return true;
        }
        ResourceLocation id = holder.id();
        if ("neoecoae".equals(id.getNamespace())) {
            String path = id.getPath();
            if (path.contains("integrated_working_station_module_")
                    || path.contains("smart_cooling_module")
                    || path.contains("workstation_card")) {
                return true;
            }
        }
        try {
            Recipe<?> recipe = unwrapRecipe(holder.value());
            for (ItemStack out : extractItemOutputs(recipe, level)) {
                if (out.isEmpty()) {
                    continue;
                }
                ResourceLocation outId = BuiltInRegistries.ITEM.getKey(out.getItem());
                if ("neoecoae".equals(outId.getNamespace())
                        && (outId.getPath().startsWith("integrated_working_station_module_")
                        || "large_integrated_working_station_smart_cooling_module".equals(outId.getPath()))) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Matches ECO Large Integrated Working Station recipes, including pure recipes,
     * all Large Working Station upgrade cards, and the Smart Cooling Controller.
     */
    public static Optional<MachineDynamicMatch> matchEcoLargeWorkingStation(
            Level level,
            ItemStackHandler inputItems,
            @Nullable FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        return matchGenericAddonRecipe(
                level,
                List.of("neoecoae:large_integrated_working_station"),
                inputItems,
                inputFluidTank,
                maxParallel,
                sink,
                holder -> isAllowedEcoLargeWorkingStationRecipe(level, holder)
        );
    }

    /**
     * Collects JEI display entries for Sakura Phasor showing pure ECO Large Integrated Working Station
     * recipes, all Large Working Station upgrade cards, and the Smart Cooling Controller.
     */
    public static List<SakuraJeiRecipe> collectEcoLargeWorkingStationJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        List<RecipeHolder<?>> holders = getRecipeHoldersOfType(
                level, ResourceLocation.parse("neoecoae:large_integrated_working_station"));
        int maxInputs = SakuraMachineType.SAKURA_DREAMWEAVER.getItemInputCount();
        Ingredient moduleFn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ECO_LARGE_WORKING_STATION);

        for (RecipeHolder<?> holder : holders) {
            try {
                if (!isAllowedEcoLargeWorkingStationRecipe(level, holder)) {
                    continue;
                }
                Recipe<?> recipe = unwrapRecipe(holder.value());

                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                extractItemInputs(recipe, itemIngs, itemCounts);
                if (itemIngs.size() > maxInputs) {
                    continue;
                }

                Optional<FluidReq> fluidReq = extractFluidInput(recipe);
                List<ItemStack> itemOutputs = extractItemOutputs(recipe, level);
                Optional<FluidStack> fluidOutput = extractFluidOutput(recipe);

                if (itemIngs.isEmpty() && fluidReq.isEmpty()) {
                    continue;
                }
                if (itemOutputs.isEmpty() && fluidOutput.isEmpty()) {
                    continue;
                }

                List<SizedIngredient> sizedInputs = new ArrayList<>(itemIngs.size());
                for (int i = 0; i < itemIngs.size(); i++) {
                    sizedInputs.add(new SizedIngredient(itemIngs.get(i), Math.max(1, itemCounts.get(i))));
                }

                Optional<SizedFluidIngredient> jeiFluidIn = fluidReq.flatMap(FluidReq::toSizedFluidIngredient);
                double energy = extractEnergy(recipe, 16_000.0);
                int time = extractTime(recipe, 200);

                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        null,
                        moduleFn,
                        Optional.empty(),
                        sizedInputs,
                        jeiFluidIn,
                        itemOutputs,
                        fluidOutput,
                        energy,
                        time,
                        null,
                        null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    /**
     * Generic JEI collector for any external AE2-addon recipe type, mapping it directly into
     * the target Sakura Memorial machine category with the required module in the Function Slot.
     */
    public static List<SakuraJeiRecipe> collectGenericAddonJeiRecipes(
            Level level,
            List<String> recipeTypeIds,
            SakuraMachineType machine,
            ResourceLocation moduleGroup
    ) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient moduleFn = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(moduleGroup);
        int maxInputs = Math.max(1, machine.getItemInputCount());
        java.util.Set<ResourceLocation> seenIds = new java.util.HashSet<>();
        for (String typeId : recipeTypeIds) {
            for (RecipeHolder<?> holder : getRecipeHoldersOfType(level, ResourceLocation.parse(typeId))) {
                if (!seenIds.add(holder.id())) {
                    continue;
                }
                try {
                    Recipe<?> recipe = unwrapRecipe(holder.value());
                    List<Ingredient> itemIngs = new ArrayList<>();
                    List<Integer> itemCounts = new ArrayList<>();
                    extractItemInputs(recipe, itemIngs, itemCounts);
                    if (itemIngs.size() > maxInputs) {
                        continue;
                    }
                    List<FluidReq> fluidReqs = extractAllFluidInputs(recipe);
                    List<appeng.api.stacks.GenericStack> genericKeyInputs = extractAllGenericKeyInputs(recipe);
                    List<ItemStack> itemOutputs = extractItemOutputs(recipe, level);
                    List<FluidStack> fluidOutputs = extractAllFluidOutputs(recipe);
                    List<appeng.api.stacks.GenericStack> genericKeyOutputs = extractAllGenericKeyOutputs(recipe);
                    if (itemIngs.isEmpty() && fluidReqs.isEmpty() && genericKeyInputs.isEmpty()) {
                        continue;
                    }
                    if (itemOutputs.isEmpty() && fluidOutputs.isEmpty() && genericKeyOutputs.isEmpty()) {
                        continue;
                    }
                    List<SizedIngredient> sizedInputs = new ArrayList<>(itemIngs.size());
                    for (int i = 0; i < itemIngs.size(); i++) {
                        sizedInputs.add(new SizedIngredient(itemIngs.get(i), Math.max(1, itemCounts.get(i))));
                    }
                    Optional<SizedFluidIngredient> jeiFluidIn = fluidReqs.isEmpty()
                            ? Optional.empty()
                            : fluidReqs.get(0).toSizedFluidIngredient();
                    appeng.api.stacks.GenericStack primaryKeyIn = genericKeyInputs.isEmpty() ? null : genericKeyInputs.get(0);
                    List<appeng.api.stacks.GenericStack> extraKeyIns = new ArrayList<>();
                    for (int i = 1; i < genericKeyInputs.size(); i++) {
                        extraKeyIns.add(genericKeyInputs.get(i));
                    }
                    if (machine.hasGenericKeySlots()) {
                        for (int i = 1; i < fluidReqs.size(); i++) {
                            Optional<SizedFluidIngredient> extraSfi = fluidReqs.get(i).toSizedFluidIngredient();
                            if (extraSfi.isPresent()) {
                                FluidStack[] fluids = extraSfi.get().getFluids();
                                if (fluids.length > 0 && !fluids[0].isEmpty()) {
                                    extraKeyIns.add(new appeng.api.stacks.GenericStack(
                                            appeng.api.stacks.AEFluidKey.of(fluids[0]),
                                            Math.max(1L, fluids[0].getAmount())));
                                }
                            }
                        }
                    }
                    Optional<FluidStack> jeiFluidOut = fluidOutputs.isEmpty()
                            ? Optional.empty()
                            : Optional.of(fluidOutputs.get(0));
                    List<appeng.api.stacks.GenericStack> allKeyOuts = new ArrayList<>(genericKeyOutputs);
                    if (machine.hasGenericKeySlots()) {
                        for (int i = 1; i < fluidOutputs.size(); i++) {
                            FluidStack extraOut = fluidOutputs.get(i);
                            if (extraOut != null && !extraOut.isEmpty()) {
                                allKeyOuts.add(new appeng.api.stacks.GenericStack(
                                        appeng.api.stacks.AEFluidKey.of(extraOut),
                                        Math.max(1L, extraOut.getAmount())));
                            }
                        }
                    }
                    double fallbackEnergy = "ae2lt:firmament_conversion".equals(typeId) ? 6_000.0 : 16_000.0;
                    int fallbackTime = "ae2lt:firmament_conversion".equals(typeId) ? 80 : 200;
                    results.add(new SakuraJeiRecipe(
                            machine,
                            null,
                            moduleFn,
                            Optional.empty(),
                            sizedInputs,
                            jeiFluidIn,
                            itemOutputs,
                            jeiFluidOut,
                            extractEnergy(recipe, fallbackEnergy),
                            extractTime(recipe, fallbackTime),
                            null,
                            null,
                            null,
                            primaryKeyIn,
                            List.of(),
                            holder.id(),
                            null,
                            null,
                            extraKeyIns,
                            allKeyOuts
                    ));
                } catch (Throwable ignored) {
                }
            }
        }
        return results;
    }

    public static Optional<MachineDynamicMatch> matchGenericAddonRecipe(
            Level level,
            List<String> candidateRecipeTypeIds,
            ItemStackHandler inputItems,
            @Nullable FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink,
            Predicate<RecipeHolder<?>> holderFilter
    ) {
        List<RecipeHolder<?>> holders = new ArrayList<>();
        for (String idStr : candidateRecipeTypeIds) {
            holders.addAll(getRecipeHoldersOfType(level, ResourceLocation.parse(idStr)));
        }

        for (RecipeHolder<?> holder : holders) {
            try {
                if (!holderFilter.test(holder)) {
                    continue;
                }
                Recipe<?> recipe = unwrapRecipe(holder.value());
                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                extractItemInputs(recipe, itemIngs, itemCounts);

                Optional<FluidReq> fluidReq = extractFluidInput(recipe);
                List<ItemStack> itemOutputs = extractItemOutputs(recipe, level);
                Optional<FluidStack> fluidOutput = extractFluidOutput(recipe);

                if (itemIngs.isEmpty() && fluidReq.isEmpty()) {
                    continue;
                }
                if (itemOutputs.isEmpty() && fluidOutput.isEmpty()) {
                    continue;
                }

                // Check fluid input availability
                int maxBatchByFluid = maxParallel;
                if (fluidReq.isPresent()) {
                    if (inputFluidTank == null || inputFluidTank.isEmpty()) {
                        continue;
                    }
                    FluidStack avail = inputFluidTank.getFluid();
                    if (!fluidReq.get().matches(avail)) {
                        continue;
                    }
                    maxBatchByFluid = Math.min(maxBatchByFluid, avail.getAmount() / Math.max(1, fluidReq.get().amount()));
                    if (maxBatchByFluid <= 0) {
                        continue;
                    }
                }

                // Check item inputs
                int[] consumed = null;
                int maxBatch = maxBatchByFluid;
                if (!itemIngs.isEmpty()) {
                    consumed = MachineDynamicMatch.matchIngredients(inputItems, itemIngs, itemCounts);
                    if (consumed == null) {
                        continue;
                    }
                    maxBatch = Math.min(maxBatch, MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel));
                }

                for (int b = maxBatch; b >= 1; b--) {
                    final int finalBatch = b;
                    List<ItemStack> scaledItems = MachineDynamicMatch.scaleOutputs(itemOutputs, finalBatch);
                    Optional<FluidStack> scaledFluid = fluidOutput.map(f -> f.copyWithAmount(f.getAmount() * finalBatch));
                    if (sink.canFit(scaledItems, scaledFluid)) {
                        final int[] finalConsumed = consumed;
                        final int drainMb = fluidReq.map(r -> r.amount() * finalBatch).orElse(0);
                        double energy = extractEnergy(recipe, 16_000.0);
                        int time = extractTime(recipe, 200);
                        return Optional.of(new MachineDynamicMatch(
                                energy,
                                time,
                                finalBatch,
                                () -> {
                                    if (finalConsumed != null) {
                                        MachineDynamicMatch.extractAll(inputItems, finalConsumed, finalBatch);
                                    }
                                    if (drainMb > 0 && inputFluidTank != null) {
                                        inputFluidTank.drain(drainMb, IFluidHandler.FluidAction.EXECUTE);
                                    }
                                    sink.deliver(
                                            MachineDynamicMatch.scaleOutputs(itemOutputs, finalBatch),
                                            fluidOutput.map(f -> f.copyWithAmount(f.getAmount() * finalBatch))
                                    );
                                }
                        ));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Input Extraction ====================

    private static void extractItemInputs(Recipe<?> recipe, List<Ingredient> ings, List<Integer> counts) {
        // 0. AE2 EntropyRecipe (used by ae2cs Entropy Variation Reaction Chamber)
        if (recipe instanceof appeng.recipes.entropy.EntropyRecipe entropy) {
            entropy.getInput().block().ifPresent(bi -> {
                net.minecraft.world.item.Item item = bi.block().asItem();
                if (item != net.minecraft.world.item.Items.AIR) {
                    ings.add(Ingredient.of(item));
                    counts.add(1);
                }
            });
            return;
        }

        // 1. Multi-input list getters & fields (e.g. OverloadProcessingRecipe#itemInputs, LightningAssemblyRecipe#inputs)
        for (String method : List.of(
                "getInputs", "getItemInputs", "getInputItems", "itemInputs",
                "inputs", "inputItems", "getSizedIngredients", "sizedIngredients", "ingredients")) {
            Object raw = invokeRaw(recipe, method);
            if (collectItemEntries(raw, ings, counts)) {
                return;
            }
        }
        for (String field : List.of("itemInputs", "inputs", "inputItems", "sizedIngredients", "ingredients")) {
            Object raw = readFieldRaw(recipe, field);
            if (collectItemEntries(raw, ings, counts)) {
                return;
            }
        }

        // 2. AE2CS 3-slot inputA / inputB / inputC
        boolean foundABC = false;
        for (String method : List.of("inputA", "getInputA", "inputB", "getInputB", "inputC", "getInputC")) {
            Object raw = invokeRaw(recipe, method);
            if (addSingleItemEntry(raw, ings, counts)) {
                foundABC = true;
            }
        }
        if (foundABC) {
            return;
        }

        // 3. Single input getter
        for (String method : List.of("getInput", "input", "getIngredient", "ingredient")) {
            Object raw = invokeRaw(recipe, method);
            if (addSingleItemEntry(raw, ings, counts)) {
                return;
            }
        }

        // 4. Fallback to vanilla Recipe#getIngredients()
        for (Ingredient ing : recipe.getIngredients()) {
            if (ing != null && !ing.isEmpty()) {
                ings.add(ing);
                counts.add(1);
            }
        }
    }

    private static boolean collectItemEntries(Object raw, List<Ingredient> ings, List<Integer> counts) {
        if (!(raw instanceof Collection<?> col) || col.isEmpty()) {
            return false;
        }
        int before = ings.size();
        for (Object elem : col) {
            addSingleItemEntry(elem, ings, counts);
        }
        return ings.size() > before;
    }

    private static boolean addSingleItemEntry(Object elem, List<Ingredient> ings, List<Integer> counts) {
        if (elem == null) {
            return false;
        }
        if (elem instanceof Optional<?> opt) {
            return opt.isPresent() && addSingleItemEntry(opt.get(), ings, counts);
        }
        if (elem instanceof SizedIngredient si) {
            if (!si.ingredient().isEmpty() && si.count() > 0) {
                ings.add(si.ingredient());
                counts.add(si.count());
                return true;
            }
            return false;
        }
        if (elem instanceof Ingredient ing) {
            if (!ing.isEmpty()) {
                ings.add(ing);
                counts.add(1);
                return true;
            }
            return false;
        }
        if (elem instanceof ItemStack st) {
            if (!st.isEmpty()) {
                ings.add(Ingredient.of(st.getItem()));
                counts.add(st.getCount());
                return true;
            }
            return false;
        }
        if (elem instanceof appeng.api.stacks.GenericStack gs) {
            if (gs.amount() > 0L && gs.what() instanceof appeng.api.stacks.AEItemKey ik) {
                ings.add(Ingredient.of(ik.toStack(1)));
                counts.add((int) Math.min(Integer.MAX_VALUE, gs.amount()));
                return true;
            }
            return false;
        }
        // Glodium / AE2AddonLib IngredientStack$Item or custom wrapper (getIngredient() + getAmount()/count())
        Object isEmpty = invokeRaw(elem, "isEmpty");
        if (isEmpty instanceof Boolean b && b) {
            return false;
        }
        Object amtObj = invokeRaw(elem, "getAmount");
        if (amtObj == null) amtObj = invokeRaw(elem, "amount");
        if (amtObj == null) amtObj = invokeRaw(elem, "getCount");
        if (amtObj == null) amtObj = invokeRaw(elem, "count");
        if (amtObj == null) amtObj = readFieldRaw(elem, "amount");
        if (amtObj == null) amtObj = readFieldRaw(elem, "count");

        Object innerIng = invokeRaw(elem, "getIngredient");
        if (innerIng == null) innerIng = invokeRaw(elem, "ingredient");
        if (innerIng == null) innerIng = readFieldRaw(elem, "ingredient");
        if (innerIng instanceof Ingredient ing && !ing.isEmpty()) {
            int amt = (amtObj instanceof Number n && n.intValue() > 0) ? n.intValue() : 1;
            ings.add(ing);
            counts.add(amt);
            return true;
        }

        Object innerStack = invokeRaw(elem, "getStack");
        if (innerStack == null) innerStack = invokeRaw(elem, "stack");
        if (innerStack == null) innerStack = invokeRaw(elem, "item");
        if (innerStack == null) innerStack = readFieldRaw(elem, "stack");
        if (innerStack == null) innerStack = readFieldRaw(elem, "item");
        if (innerStack instanceof ItemStack st && !st.isEmpty()) {
            int amt = (amtObj instanceof Number n && n.intValue() > 0) ? n.intValue() : Math.max(1, st.getCount());
            ings.add(Ingredient.of(st.copyWithCount(1)));
            counts.add(amt);
            return true;
        }
        return false;
    }

    // ==================== Fluid Input Extraction ====================

    private record FluidReq(int amount, @Nullable SizedFluidIngredient sized, @Nullable FluidStack exactFluid, @Nullable Object glodiumFluidStack) {
        boolean matches(FluidStack stack) {
            if (stack.isEmpty() || stack.getAmount() < amount) {
                return false;
            }
            if (sized != null) {
                return sized.test(stack);
            }
            if (exactFluid != null) {
                return stack.getFluid() == exactFluid.getFluid();
            }
            if (glodiumFluidStack != null) {
                Object ing = invokeRaw(glodiumFluidStack, "getIngredient");
                if (ing == null) ing = invokeRaw(glodiumFluidStack, "ingredient");
                if (ing == null) ing = readFieldRaw(glodiumFluidStack, "ingredient");
                if (ing instanceof net.neoforged.neoforge.fluids.crafting.FluidIngredient fi) {
                    return fi.test(stack);
                }
                if (ing instanceof SizedFluidIngredient sfi) {
                    return sfi.ingredient().test(stack);
                }
                if (ing instanceof FluidStack fs) {
                    return !fs.isEmpty() && stack.getFluid() == fs.getFluid();
                }
                if (ing instanceof Fluid fl) {
                    return stack.getFluid() == fl;
                }
                Object ok = invokeWithArg(glodiumFluidStack, "checkType", stack);
                if (ok instanceof Boolean b) {
                    return b;
                }
                if (ing != null) {
                    Object test = invokeWithArg(ing, "test", stack);
                    if (test instanceof Boolean b) {
                        return b;
                    }
                }
            }
            return false;
        }

        Optional<SizedFluidIngredient> toSizedFluidIngredient() {
            if (sized != null) {
                return Optional.of(sized);
            }
            if (exactFluid != null && !exactFluid.isEmpty()) {
                return Optional.of(SizedFluidIngredient.of(exactFluid.getFluid(), Math.max(1, amount)));
            }
            if (glodiumFluidStack != null && amount > 0) {
                Object ing = invokeRaw(glodiumFluidStack, "getIngredient");
                if (ing == null) ing = invokeRaw(glodiumFluidStack, "ingredient");
                if (ing == null) ing = readFieldRaw(glodiumFluidStack, "ingredient");
                if (ing instanceof net.neoforged.neoforge.fluids.crafting.FluidIngredient fi && !fi.isEmpty()) {
                    return Optional.of(new SizedFluidIngredient(fi, Math.max(1, amount)));
                }
                if (ing instanceof SizedFluidIngredient sfi && !sfi.ingredient().isEmpty()) {
                    return Optional.of(new SizedFluidIngredient(sfi.ingredient(), Math.max(1, amount)));
                }
                if (ing instanceof FluidStack fs && !fs.isEmpty()) {
                    return Optional.of(SizedFluidIngredient.of(fs.getFluid(), Math.max(1, amount)));
                }
                if (ing instanceof Fluid fl && fl != net.minecraft.world.level.material.Fluids.EMPTY) {
                    return Optional.of(SizedFluidIngredient.of(fl, Math.max(1, amount)));
                }
                Object stackObj = invokeRaw(glodiumFluidStack, "getStack");
                if (stackObj instanceof FluidStack fs && !fs.isEmpty()) {
                    return Optional.of(SizedFluidIngredient.of(fs.getFluid(), Math.max(1, amount)));
                }
            }
            return Optional.empty();
        }
    }

    private static Optional<FluidReq> extractFluidInput(Recipe<?> recipe) {
        List<FluidReq> all = extractAllFluidInputs(recipe);
        return all.isEmpty() ? Optional.empty() : Optional.of(all.get(0));
    }

    private static List<FluidReq> extractAllFluidInputs(Recipe<?> recipe) {
        List<FluidReq> result = new ArrayList<>();
        if (recipe instanceof appeng.recipes.entropy.EntropyRecipe entropy) {
            var optFluid = entropy.getInput().fluid();
            if (optFluid.isPresent()) {
                Fluid fl = optFluid.get().fluid();
                if (fl != net.minecraft.world.level.material.Fluids.EMPTY) {
                    result.add(new FluidReq(1000, null, new FluidStack(fl, 1000), null));
                }
            }
            return result;
        }
        for (String method : List.of(
                "getFluid", "getFluidInput", "getInputFluid", "fluidInput", "inputFluid", "fluid",
                "coolant", "fluidIngredients", "getFluidInputs", "fluidInputs")) {
            Object raw = invokeRaw(recipe, method);
            if (raw instanceof Collection<?> col) {
                for (Object elem : col) {
                    parseFluidReq(elem).ifPresent(result::add);
                }
                if (!result.isEmpty()) {
                    return result;
                }
                continue;
            }
            Optional<FluidReq> parsed = parseFluidReq(raw);
            if (parsed.isPresent()) {
                result.add(parsed.get());
                return result;
            }
        }
        Object fieldRaw = readFieldRaw(recipe, "fluid");
        if (fieldRaw != null) {
            parseFluidReq(fieldRaw).ifPresent(result::add);
        }
        if (result.isEmpty()) {
            Object borrowedFluid = readFieldRaw(recipe, "borrowedFluidInput");
            if (borrowedFluid != null) {
                parseFluidReq(borrowedFluid).ifPresent(result::add);
            }
        }
        if (result.isEmpty()) {
            Object alts = invokeRaw(recipe, "fluidInputAlternatives");
            if (alts instanceof Collection<?> col) {
                for (Object elem : col) {
                    if (elem instanceof FluidStack fs && !fs.isEmpty()) {
                        parseFluidReq(fs).ifPresent(result::add);
                        break;
                    }
                }
            }
        }
        return result;
    }

    private static Optional<FluidReq> parseFluidReq(Object raw) {
        if (raw == null) {
            return Optional.empty();
        }
        if (raw instanceof Optional<?> opt) {
            return opt.isPresent() ? parseFluidReq(opt.get()) : Optional.empty();
        }
        if (raw instanceof SizedFluidIngredient sfi) {
            return (!sfi.ingredient().isEmpty() && sfi.amount() > 0)
                    ? Optional.of(new FluidReq(sfi.amount(), sfi, null, null))
                    : Optional.empty();
        }
        if (raw instanceof FluidStack fs) {
            return !fs.isEmpty() ? Optional.of(new FluidReq(fs.getAmount(), null, fs, null)) : Optional.empty();
        }
        if (raw instanceof appeng.api.stacks.GenericStack gs) {
            if (gs.amount() > 0L && gs.what() instanceof appeng.api.stacks.AEFluidKey fk) {
                int amt = (int) Math.min(Integer.MAX_VALUE, gs.amount());
                return Optional.of(new FluidReq(amt, null, fk.toStack(amt), null));
            }
            return Optional.empty();
        }
        // Glodium / AE2AddonLib IngredientStack$Fluid
        Object isEmpty = invokeRaw(raw, "isEmpty");
        if (isEmpty instanceof Boolean b && b) {
            return Optional.empty();
        }
        Object amtObj = invokeRaw(raw, "getAmount");
        if (amtObj == null) amtObj = invokeRaw(raw, "amount");
        if (amtObj == null) amtObj = readFieldRaw(raw, "amount");
        if (amtObj instanceof Number n && n.intValue() > 0) {
            return Optional.of(new FluidReq(n.intValue(), null, null, raw));
        }
        return Optional.empty();
    }

    // ==================== Output Extraction ====================

    private static List<ItemStack> extractItemOutputs(Recipe<?> recipe, Level level) {
        List<ItemStack> out = new ArrayList<>();

        // 0. AE2 EntropyRecipe (ae2cs Entropy Variation Reaction Chamber)
        if (recipe instanceof appeng.recipes.entropy.EntropyRecipe entropy) {
            entropy.getOutput().block().ifPresent(bo -> {
                net.minecraft.world.item.Item item = bo.block().asItem();
                if (item != net.minecraft.world.item.Items.AIR) {
                    out.add(new ItemStack(item, 1));
                }
            });
            for (ItemStack drop : entropy.getDrops()) {
                if (drop != null && !drop.isEmpty()) {
                    out.add(drop.copy());
                }
            }
            return out;
        }

        // 0b. NeoECOPrototype DissociationRecipe (weighted product map)
        Object weightsObj = invokeRaw(recipe, "weights");
        if (weightsObj instanceof Map<?, ?> weights && !weights.isEmpty()) {
            int draws = invokeRaw(recipe, "draws") instanceof Number n ? Math.max(1, n.intValue()) : 1;
            int perHit = invokeRaw(recipe, "perHit") instanceof Number n ? Math.max(1, n.intValue()) : 1;
            for (Map.Entry<?, ?> entry : weights.entrySet()) {
                if (entry.getKey() instanceof net.minecraft.world.item.Item item
                        && item != net.minecraft.world.item.Items.AIR
                        && entry.getValue() instanceof Number w
                        && w.doubleValue() > 0.0) {
                    int count = Math.max(1, (int) Math.round(w.doubleValue() * draws * perHit));
                    out.add(new ItemStack(item, count));
                }
            }
            if (!out.isEmpty()) {
                return out;
            }
        }

        // Multi-output list (e.g. CrystalInfuserRecipe#results, OverloadProcessingRecipe#itemResults, FirmamentConversionRecipe#getResultStacks)
        for (String method : List.of("results", "getResults", "itemResults", "getItemResults", "getResultStacks", "getItemOutputs", "getOutputs", "products", "getProducts")) {
            Object raw = invokeRaw(recipe, method);
            if (collectOutputStackList(raw, out)) {
                return out;
            }
        }
        for (String field : List.of("itemResults", "results", "outputs", "products")) {
            Object raw = readFieldRaw(recipe, field);
            if (collectOutputStackList(raw, out)) {
                return out;
            }
        }

        // Single ItemStack or GenericStack (AEItemKey) getters (e.g. AdvancedAE ReactionChamberRecipe)
        for (String method : List.of("getResultStack", "getResultItem", "getOutput", "getResult", "getItemOutput", "result", "itemOutput", "output")) {
            Object raw = invokeRaw(recipe, method);
            if (raw instanceof ItemStack st && !st.isEmpty()) {
                out.add(st.copy());
                return out;
            }
            if (raw instanceof appeng.api.stacks.GenericStack gs
                    && gs.amount() > 0L
                    && gs.what() instanceof appeng.api.stacks.AEItemKey ik) {
                out.add(ik.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                return out;
            }
        }

        // Direct ItemStack / GenericStack field fallback (e.g. LightningTransformRecipe#result, ReactionChamberRecipe#output)
        for (String field : List.of("result", "output", "itemOutput")) {
            Object fieldVal = readFieldRaw(recipe, field);
            if (fieldVal instanceof ItemStack st && !st.isEmpty()) {
                out.add(st.copy());
                return out;
            }
            if (fieldVal instanceof appeng.api.stacks.GenericStack gs
                    && gs.amount() > 0L
                    && gs.what() instanceof appeng.api.stacks.AEItemKey ik) {
                out.add(ik.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                return out;
            }
        }

        ItemStack vanillaRes = recipe.getResultItem(level.registryAccess());
        if (vanillaRes != null && !vanillaRes.isEmpty()) {
            out.add(vanillaRes.copy());
        }
        return out;
    }

    private static boolean collectOutputStackList(Object raw, List<ItemStack> out) {
        if (!(raw instanceof Collection<?> col) || col.isEmpty()) {
            return false;
        }
        int before = out.size();
        for (Object elem : col) {
            if (elem instanceof ItemStack st && !st.isEmpty()) {
                out.add(st.copy());
            } else if (elem instanceof appeng.api.stacks.GenericStack gs
                    && gs.amount() > 0L
                    && gs.what() instanceof appeng.api.stacks.AEItemKey ik) {
                out.add(ik.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
            } else if (elem != null) {
                Object stObj = invokeRaw(elem, "getStack");
                if (stObj == null) stObj = invokeRaw(elem, "stack");
                if (stObj == null) stObj = invokeRaw(elem, "item");
                if (stObj == null) stObj = readFieldRaw(elem, "stack");
                if (stObj == null) stObj = readFieldRaw(elem, "item");
                if (stObj instanceof ItemStack st && !st.isEmpty()) {
                    out.add(st.copy());
                }
            }
        }
        return out.size() > before;
    }

    private static Optional<FluidStack> extractFluidOutput(Recipe<?> recipe) {
        List<FluidStack> all = extractAllFluidOutputs(recipe);
        return all.isEmpty() ? Optional.empty() : Optional.of(all.get(0));
    }

    private static List<FluidStack> extractAllFluidOutputs(Recipe<?> recipe) {
        List<FluidStack> result = new ArrayList<>();
        if (recipe instanceof appeng.recipes.entropy.EntropyRecipe entropy) {
            var optFluid = entropy.getOutput().fluid();
            if (optFluid.isPresent()) {
                Fluid fl = optFluid.get().fluid();
                if (fl != net.minecraft.world.level.material.Fluids.EMPTY) {
                    result.add(new FluidStack(fl, 1000));
                }
            }
            return result;
        }
        for (String method : List.of(
                "getResultFluid", "getFluidResult", "fluidResult", "getFluidOutput", "fluidOutput",
                "solution", "fluidResults", "getFluidResults", "getFluidOutputs",
                "getResult", "getOutput", "output")) {
            Object raw = invokeRaw(recipe, method);
            if (raw instanceof Collection<?> col) {
                for (Object elem : col) {
                    if (elem instanceof FluidStack fs && !fs.isEmpty()) {
                        result.add(fs.copy());
                    } else if (elem instanceof appeng.api.stacks.GenericStack gs
                            && gs.amount() > 0L
                            && gs.what() instanceof appeng.api.stacks.AEFluidKey fk) {
                        result.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                    }
                }
                if (!result.isEmpty()) {
                    return result;
                }
                continue;
            }
            if (raw instanceof FluidStack fs && !fs.isEmpty()) {
                result.add(fs.copy());
                return result;
            }
            if (raw instanceof Optional<?> opt && opt.isPresent() && opt.get() instanceof FluidStack fs && !fs.isEmpty()) {
                result.add(fs.copy());
                return result;
            }
            if (raw instanceof appeng.api.stacks.GenericStack gs
                    && gs.amount() > 0L
                    && gs.what() instanceof appeng.api.stacks.AEFluidKey fk) {
                result.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                return result;
            }
        }
        // Check GenericStack output field (AdvancedAE / AppGen)
        Object gs = readFieldRaw(recipe, "output");
        if (gs instanceof appeng.api.stacks.GenericStack gStack
                && gStack.amount() > 0L
                && gStack.what() instanceof appeng.api.stacks.AEFluidKey fk) {
            result.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gStack.amount())));
        }
        return result;
    }

    private static List<appeng.api.stacks.GenericStack> extractAllGenericKeyInputs(Recipe<?> recipe) {
        List<appeng.api.stacks.GenericStack> result = new ArrayList<>();
        try {
            // 1. AE2LT: lightningCost + lightningTier (HV / EHV)
            Object costObj = invokeRaw(recipe, "lightningCost");
            if (costObj == null) costObj = invokeRaw(recipe, "getLightningCost");
            if (costObj == null) costObj = readFieldRaw(recipe, "lightningCost");
            Object tierObj = invokeRaw(recipe, "lightningTier");
            if (tierObj == null) tierObj = invokeRaw(recipe, "getLightningTier");
            if (tierObj == null) tierObj = readFieldRaw(recipe, "lightningTier");
            if (costObj instanceof Number num && num.longValue() > 0L && tierObj != null) {
                Class<?> lightningKeyClass = Class.forName("com.moakiee.ae2lt.me.key.LightningKey");
                for (Method m : lightningKeyClass.getMethods()) {
                    if (m.getName().equals("of") && m.getParameterCount() == 1
                            && m.getParameterTypes()[0].getName().endsWith("LightningKey$Tier")) {
                        Object lk = m.invoke(null, tierObj);
                        if (lk instanceof appeng.api.stacks.AEKey aeKey) {
                            result.add(new appeng.api.stacks.GenericStack(aeKey, num.longValue()));
                            break;
                        }
                    }
                }
            }

            // 2. Data Energistics / generic: getKeyInput / keyInput / getKeyInputs / keyInputs
            for (String name : List.of("getKeyInput", "keyInput", "getResourceInput", "resourceInput")) {
                Object obj = invokeRaw(recipe, name);
                if (obj instanceof appeng.api.stacks.GenericStack gs && gs.amount() > 0L
                        && com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what())) {
                    result.add(gs);
                    break;
                }
            }
            for (String name : List.of("getKeyInputs", "keyInputs", "getResourceInputs", "resourceInputs", "networkCosts", "getNetworkCosts")) {
                Object obj = invokeRaw(recipe, name);
                if (obj instanceof Collection<?> list) {
                    boolean added = false;
                    for (Object elem : list) {
                        if (elem instanceof appeng.api.stacks.GenericStack gs && gs.amount() > 0L
                                && com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what())) {
                            result.add(gs);
                            added = true;
                        }
                    }
                    if (added) {
                        break;
                    }
                }
            }

            // 2b. Data Energistics DataChargerRecipe#getDataFlow() -> DataFlowKey.INSTANCE
            Object dataFlowObj = invokeRaw(recipe, "getDataFlow");
            if (dataFlowObj instanceof Number df && df.longValue() > 0L) {
                Class<?> dfClass = Class.forName("com.fish_dan_.data_energistics.integration.ae.ae2.key.DataFlowKey");
                appeng.api.stacks.AEKey dfKey = (appeng.api.stacks.AEKey) dfClass.getField("INSTANCE").get(null);
                if (dfKey != null) {
                    result.add(new appeng.api.stacks.GenericStack(dfKey, df.longValue()));
                }
            }

            // 3. AE2GVT: gravitons / antigravitons
            Object gravObj = invokeRaw(recipe, "gravitons");
            if (gravObj == null) gravObj = invokeRaw(recipe, "getGravitons");
            if (gravObj instanceof Number n && n.longValue() > 0L) {
                Class<?> gClass = Class.forName("com.lumina.ae2_gvt.graviton.GravitonKey");
                appeng.api.stacks.AEKey gk = (appeng.api.stacks.AEKey) gClass.getField("GRAVITON").get(null);
                if (gk != null) {
                    result.add(new appeng.api.stacks.GenericStack(gk, n.longValue()));
                }
            }
            Object antiObj = invokeRaw(recipe, "antigravitons");
            if (antiObj == null) antiObj = invokeRaw(recipe, "getAntigravitons");
            if (antiObj == null) antiObj = invokeRaw(recipe, "antiGravitons");
            if (antiObj instanceof Number n && n.longValue() > 0L) {
                Class<?> gClass = Class.forName("com.lumina.ae2_gvt.graviton.GravitonKey");
                appeng.api.stacks.AEKey agk = (appeng.api.stacks.AEKey) gClass.getField("ANTIGRAVITON").get(null);
                if (agk != null) {
                    result.add(new appeng.api.stacks.GenericStack(agk, n.longValue()));
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    private static List<appeng.api.stacks.GenericStack> extractAllGenericKeyOutputs(Recipe<?> recipe) {
        List<appeng.api.stacks.GenericStack> result = new ArrayList<>();
        try {
            for (String name : List.of("getKeyOutput", "keyOutput", "getResourceOutput", "resourceOutput")) {
                Object obj = invokeRaw(recipe, name);
                if (obj instanceof appeng.api.stacks.GenericStack gs && gs.amount() > 0L
                        && com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what())) {
                    result.add(gs);
                    break;
                }
            }
            for (String name : List.of("getKeyOutputs", "keyOutputs", "getResourceOutputs", "resourceOutputs")) {
                Object obj = invokeRaw(recipe, name);
                if (obj instanceof Collection<?> list) {
                    boolean added = false;
                    for (Object elem : list) {
                        if (elem instanceof appeng.api.stacks.GenericStack gs && gs.amount() > 0L
                                && com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what())) {
                            result.add(gs);
                            added = true;
                        }
                    }
                    if (added) {
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return result;
    }

    // ==================== Energy, Time & Reflection Helpers ====================

    private static double extractEnergy(Recipe<?> recipe, double fallback) {
        for (String m : List.of("getEnergy", "energy", "totalEnergy", "getTotalEnergy", "energyCost", "getEnergyCost", "powerPerRun", "getPower", "power")) {
            Object v = invokeRaw(recipe, m);
            if (v instanceof Number n && n.doubleValue() > 0) {
                return Math.max(400.0, n.doubleValue());
            }
        }
        return fallback;
    }

    private static int extractTime(Recipe<?> recipe, int fallback) {
        for (String m : List.of("getTime", "time", "getProcessTicks", "processTicks", "ticksPerRun", "processTime", "getProcessTime", "ticks", "getTicks", "processingTicks", "getDuration")) {
            Object v = invokeRaw(recipe, m);
            if (v instanceof Number n && n.intValue() > 0) {
                return n.intValue();
            }
        }
        return fallback;
    }

    private static Recipe<?> unwrapRecipe(Recipe<?> recipe) {
        // LargeIntegratedWorkingStationRecipe wraps its inner IntegratedWorkingStationRecipe in display()
        Object display = invokeRaw(recipe, "display");
        if (display instanceof Recipe<?> inner) {
            return inner;
        }
        return recipe;
    }

    private static boolean hasModLoadedCondition(Level level, ResourceLocation recipeId) {
        Map<ResourceLocation, Boolean> perManagerCache = MOD_LOADED_CONDITION_CACHE.computeIfAbsent(
                level.getRecipeManager(),
                ignored -> new ConcurrentHashMap<>()
        );
        return perManagerCache.computeIfAbsent(recipeId, id -> inspectRecipeJsonForModLoaded(level, id));
    }

    private static boolean inspectRecipeJsonForModLoaded(Level level, ResourceLocation recipeId) {
        ResourceManager resourceManager = null;
        if (level instanceof ServerLevel serverLevel) {
            resourceManager = serverLevel.getServer().getResourceManager();
        } else {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                resourceManager = server.getResourceManager();
            }
        }

        if (resourceManager != null) {
            ResourceLocation jsonLoc = ResourceLocation.fromNamespaceAndPath(
                    recipeId.getNamespace(),
                    "recipe/" + recipeId.getPath() + ".json"
            );
            Optional<Resource> resOpt = resourceManager.getResource(jsonLoc);
            if (resOpt.isPresent()) {
                try (Reader reader = resOpt.get().openAsReader()) {
                    return parseModLoadedCondition(reader);
                } catch (Throwable ignored) {
                    return false;
                }
            }
        }

        // Client fallback for dedicated servers where server ResourceManager is unavailable:
        // inspect the mod's bundled recipe JSON from the classpath.
        String classpathPath = "data/" + recipeId.getNamespace() + "/recipe/" + recipeId.getPath() + ".json";
        try (InputStream is = Ae2AddonsRecipeCompat.class.getClassLoader().getResourceAsStream(classpathPath)) {
            if (is == null) {
                return false;
            }
            try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                return parseModLoadedCondition(reader);
            }
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean parseModLoadedCondition(Reader reader) {
        JsonElement parsed = JsonParser.parseReader(reader);
        if (!parsed.isJsonObject()) {
            return false;
        }
        JsonElement conditions = parsed.getAsJsonObject().get("neoforge:conditions");
        return containsModLoadedCondition(conditions);
    }

    private static boolean containsModLoadedCondition(@Nullable JsonElement element) {
        if (element == null || element.isJsonNull()) {
            return false;
        }
        if (element.isJsonArray()) {
            JsonArray arr = element.getAsJsonArray();
            for (JsonElement child : arr) {
                if (containsModLoadedCondition(child)) {
                    return true;
                }
            }
            return false;
        }
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            JsonElement typeEl = obj.get("type");
            if (typeEl != null && typeEl.isJsonPrimitive()
                    && "neoforge:mod_loaded".equals(typeEl.getAsString())) {
                return true;
            }
            if (obj.has("values") && containsModLoadedCondition(obj.get("values"))) {
                return true;
            }
            if (obj.has("value") && containsModLoadedCondition(obj.get("value"))) {
                return true;
            }
        }
        return false;
    }

    private static Object invokeRaw(Object target, String name) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(name);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object invokeWithArg(Object target, String name, Object arg) {
        if (target == null || arg == null) return null;
        for (Method m : target.getClass().getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 1
                    && m.getParameterTypes()[0].isInstance(arg)) {
                try {
                    return m.invoke(target, arg);
                } catch (Throwable ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private static Object readFieldRaw(Object target, String name) {
        if (target == null) return null;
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

    private static List<RecipeHolder<?>> getRecipeHoldersOfType(Level level, ResourceLocation typeId) {
        String idStr = typeId.toString();
        // ExtendedAE Plus: Super Circuit Cutter & Super Crystal Assembler dynamically convert ExtendedAE recipes
        if ("extendedae_plus:super_circuit_cutter".equals(idStr)
                || "extendedae_plus:circuit_cutter_plus".equals(idStr)) {
            List<RecipeHolder<?>> dynamic = invokeStaticHolderList(
                    "com.extendedae_plus.recipe.SuperCircuitCutterRecipeManager", "getAllRecipes", Level.class, level);
            if (!dynamic.isEmpty()) {
                return dynamic;
            }
        }
        if ("extendedae_plus:super_crystal_assembler".equals(idStr)
                || "extendedae_plus:crystal_assembler_plus".equals(idStr)) {
            List<RecipeHolder<?>> dynamic = invokeStaticHolderList(
                    "com.extendedae_plus.recipe.SuperCrystalAssemblerRecipeManager", "getAllRecipes", Level.class, level);
            if (!dynamic.isEmpty()) {
                return dynamic;
            }
        }
        List<RecipeHolder<?>> base = com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache.getSortedExternalRecipes(level, idStr);
        // NeoECOPrototype Processor Assembler (L1–EC9): combine explicit JSON recipes + dynamically derived recipes
        if ("neoecoprototype:processor_assembler".equals(idStr)) {
            List<RecipeHolder<?>> derived = invokeStaticHolderList(
                    "cn.dancingsnow.neoecoprototype.recipe.ProcessorAssemblerRecipes",
                    "derivedHolders",
                    RecipeManager.class,
                    level.getRecipeManager());
            if (!derived.isEmpty()) {
                List<RecipeHolder<?>> merged = new ArrayList<>(base.size() + derived.size());
                java.util.Set<ResourceLocation> seen = new java.util.HashSet<>();
                for (RecipeHolder<?> h : base) {
                    if (seen.add(h.id())) {
                        merged.add(h);
                    }
                }
                for (RecipeHolder<?> h : derived) {
                    if (seen.add(h.id())) {
                        merged.add(h);
                    }
                }
                return merged;
            }
        }
        return base;
    }

    private static List<RecipeHolder<?>> invokeStaticHolderList(String className, String methodName, Class<?> paramType, Object arg) {
        try {
            Class<?> cls = Class.forName(className);
            Method m = cls.getMethod(methodName, paramType);
            Object res = m.invoke(null, arg);
            if (res instanceof List<?> list) {
                List<RecipeHolder<?>> out = new ArrayList<>(list.size());
                for (Object elem : list) {
                    if (elem instanceof RecipeHolder<?> h) {
                        out.add(h);
                    }
                }
                return out;
            }
        } catch (Throwable ignored) {
        }
        return List.of();
    }
}
