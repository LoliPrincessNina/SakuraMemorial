package com.loliprincessnina.sakuramemorial.recipe;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Recipe matcher for Sakura Dreamweaver.
 * Supports:
 * 1. Built-in default recipes (Blank Module):
 *    - Sakura Ingot + 1,000 Sakura Memorial -> Sakura Memorial Alloy
 *    - Sakura Block + 8,000 Sakura Memorial -> Sakura Memorial Block
 * 2. AE2 Lightning Tech (ae2lt): Lightning Assembly, Lightning Simulation, Overload Processing
 * 3. Data Energistics (data_energistics): Data Reassembler, Data Charge Press, Data Charger
 * 4. AE2 GVT (ae2_gvt): Gravity Processing Factory only
 */
public final class DreamweaverRecipeMatcher {

    public interface DreamweaverSink {
        boolean canFit(List<ItemStack> items, List<FluidStack> fluids, List<GenericStack> genericKeys);
        void deliver(List<ItemStack> items, List<FluidStack> fluids, List<GenericStack> genericKeys);
    }

    private DreamweaverRecipeMatcher() {
    }

    public static Optional<MachineDynamicMatch> match(
            Level level,
            ItemStack fnStack,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            boolean hasMultiplicationCard,
            boolean hasLightningMatrix,
            DreamweaverSink sink
    ) {
        if (fnStack.isEmpty()) {
            return Optional.empty();
        }
        Item fn = fnStack.getItem();

        if (fn == ModItems.BLANK_MODULE.get()) {
            return matchDefaultRecipes(inputItems, keyIn, maxParallel, sink);
        }
        if (ModList.get().isLoaded("create")) {
            if (fn == ModItems.CREATE_COMPACTING_MODULE.get()) {
                return com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:compacting", "NONE", true, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
            }
            if (fn == ModItems.CREATE_COMPACTING_HEATED_MODULE.get()) {
                return com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:compacting", "HEATED", true, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
            }
            if (fn == ModItems.CREATE_COMPACTING_SUPERHEATED_MODULE.get()) {
                return com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:compacting", "SUPERHEATED", true, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
            }
            if (fn == ModItems.CREATE_MIXING_MODULE.get()) {
                return com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:mixing", "NONE", false, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
            }
            if (fn == ModItems.CREATE_MIXING_HEATED_MODULE.get()) {
                return com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:mixing", "HEATED", false, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
            }
            if (fn == ModItems.CREATE_MIXING_SUPERHEATED_MODULE.get()) {
                return com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:mixing", "SUPERHEATED", false, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
            }
            if (fn == ModItems.CREATE_SEQUENCED_ASSEMBLY_MODULE.get()) {
                return com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchSequencedAssembly(
                        level, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
            }
        }
        if (ModList.get().isLoaded("mekanism") && ModList.get().isLoaded("appmek")) {
            if (fn == ModItems.CHEMICAL_INFUSER_MODULE.get()) {
                return matchMekChemChemToChem(level, "mekanism:chemical_infusing", keyIn, maxParallel, 1000.0, 40, sink);
            }
            if (fn == ModItems.PIGMENT_MIXER_MODULE.get()) {
                return matchMekChemChemToChem(level, "mekanism:pigment_mixing", keyIn, maxParallel, 800.0, 40, sink);
            }
            if (fn == ModItems.ELECTROLYTIC_SEPARATOR_MODULE.get()) {
                return matchMekSeparating(level, fluidIn1, fluidIn2, maxParallel, sink);
            }
        }
        if (ModList.get().isLoaded("ae2lt")) {
            if (fn == ModItems.LIGHTNING_ASSEMBLY_MODULE.get()) {
                return matchAe2Lt(level, "ae2lt:lightning_assembly", inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, hasLightningMatrix, sink);
            }
            if (fn == ModItems.LIGHTNING_SIMULATION_MODULE.get()) {
                return matchAe2Lt(level, "ae2lt:lightning_simulation", inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, hasLightningMatrix, sink);
            }
            if (fn == ModItems.OVERLOAD_PROCESSING_MODULE.get()) {
                return matchAe2Lt(level, "ae2lt:overload_processing", inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, hasLightningMatrix, sink);
            }
        }
        if (ModList.get().isLoaded("data_energistics")) {
            if (fn == ModItems.DATA_REASSEMBLER_MODULE.get()) {
                return matchDataReassembler(level, inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, hasMultiplicationCard, sink);
            }
            if (fn == ModItems.DATA_INTEGRATED_CHARGER_MODULE.get()) {
                Optional<MachineDynamicMatch> press = matchDataChargePress(level, inputItems, fluidIn1, fluidIn2, maxParallel, hasMultiplicationCard, sink);
                if (press.isPresent()) {
                    return press;
                }
                return matchDataCharger(level, inputItems, maxParallel, hasMultiplicationCard, sink);
            }
        }
        if (ModList.get().isLoaded("ae2_gvt") && fn == ModItems.GRAVITY_FACTORY_MODULE.get()) {
            return matchGravityFactory(level, inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, sink);
        }
        return Optional.empty();
    }

    // ==================== 1. Built-in Default Recipes (Blank Module) ====================

    private static Optional<MachineDynamicMatch> matchDefaultRecipes(
            ItemStackHandler inputItems,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverSink sink
    ) {
        // Recipe A: 1x Sakura Block + 8,000 Sakura Memorial -> 1x Sakura Memorial Block
        Optional<MachineDynamicMatch> blockMatch = matchSingleKeyRecipe(
                inputItems, keyIn,
                Ingredient.of(ModBlocks.SAKURA_BLOCK.get()), 1,
                SakuraMemorialKey.SAKURA_MEMORIAL, 8000L,
                new ItemStack(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 1),
                16000.0, 80, maxParallel, sink
        );
        if (blockMatch.isPresent()) {
            return blockMatch;
        }
        // Recipe B: 1x Sakura Ingot + 1,000 Sakura Memorial -> 1x Sakura Memorial Alloy
        return matchSingleKeyRecipe(
                inputItems, keyIn,
                Ingredient.of(ModItems.SAKURA_INGOT.get()), 1,
                SakuraMemorialKey.SAKURA_MEMORIAL, 1000L,
                new ItemStack(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1),
                4000.0, 40, maxParallel, sink
        );
    }

    private static Optional<MachineDynamicMatch> matchSingleKeyRecipe(
            ItemStackHandler inputItems,
            DistinctGenericKeyInv keyIn,
            Ingredient itemIng, int itemCount,
            AEKey requiredKey, long keyAmount,
            ItemStack outputItem,
            double energy, int duration,
            int maxParallel,
            DreamweaverSink sink
    ) {
        long availKey = keyIn.getAmountOf(requiredKey);
        if (availKey < keyAmount) {
            return Optional.empty();
        }
        int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(itemIng), List.of(itemCount));
        if (consumed == null) {
            return Optional.empty();
        }
        int itemBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
        int keyBatch = (int) Math.min(maxParallel, availKey / keyAmount);
        int maxBatch = Math.min(itemBatch, keyBatch);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(outputItem), b);
            if (sink.canFit(scaled, List.of(), List.of())) {
                final int finalBatch = b;
                final ItemStack outCopy = outputItem.copy();
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        duration,
                        finalBatch,
                        () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            int slot = keyIn.findSlot(requiredKey);
                            if (slot >= 0) {
                                keyIn.extract(slot, requiredKey, keyAmount * finalBatch, Actionable.MODULATE);
                            }
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), List.of(), List.of());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    // ==================== 1b. Mekanism Dual-Chemical Modules (via Applied Mekanistics MekanismKey) ====================

    private static Optional<MachineDynamicMatch> matchMekChemChemToChem(
            Level level,
            String recipeTypeId,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            double energy,
            int duration,
            DreamweaverSink sink
    ) {
        if (keyIn == null) {
            return Optional.empty();
        }
        try {
            Class<?> mekKeyClass = Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey");
            Class<?> chemStackClass = Class.forName("mekanism.api.chemical.ChemicalStack");
            Method mekKeyOf = mekKeyClass.getMethod("of", chemStackClass);
            Method mekKeyGetStack = mekKeyClass.getMethod("getStack");
            Method chemGetAmount = chemStackClass.getMethod("getAmount");
            Method chemCopyWithAmount = chemStackClass.getMethod("copyWithAmount", long.class);
            Method chemIsEmpty = chemStackClass.getMethod("isEmpty");

            // Collect all MekanismKey stacks currently in keyIn
            List<AEKey> availKeys = new ArrayList<>();
            List<Object> availChemStacks = new ArrayList<>();
            List<Long> availAmounts = new ArrayList<>();
            for (int i = 0; i < keyIn.size(); i++) {
                AEKey k = keyIn.getKey(i);
                long amt = keyIn.getAmount(i);
                if (k != null && amt > 0L && mekKeyClass.isInstance(k)) {
                    availKeys.add(k);
                    availAmounts.add(amt);
                    Object base = mekKeyGetStack.invoke(k);
                    availChemStacks.add(chemCopyWithAmount.invoke(base, amt));
                }
            }
            if (availKeys.size() < 2) {
                return Optional.empty();
            }

            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, recipeTypeId);
            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                Object leftIng = invokeNoArg(recipe, "getLeftInput");
                Object rightIng = invokeNoArg(recipe, "getRightInput");
                if (leftIng == null || rightIng == null) {
                    continue;
                }
                Method testMethod = leftIng.getClass().getMethod("test", chemStackClass);
                Method getNeededMethod = leftIng.getClass().getMethod("getNeededAmount", chemStackClass);
                Method getOutputMethod = recipe.getClass().getMethod("getOutput", chemStackClass, chemStackClass);

                for (int a = 0; a < availKeys.size(); a++) {
                    for (int b = 0; b < availKeys.size(); b++) {
                        if (a == b) {
                            continue;
                        }
                        Object stackA = availChemStacks.get(a);
                        Object stackB = availChemStacks.get(b);
                        if (!((boolean) testMethod.invoke(leftIng, stackA))
                                || !((boolean) testMethod.invoke(rightIng, stackB))) {
                            continue;
                        }
                        long needA = (long) getNeededMethod.invoke(leftIng, stackA);
                        long needB = (long) getNeededMethod.invoke(rightIng, stackB);
                        if (needA <= 0L || needB <= 0L || availAmounts.get(a) < needA || availAmounts.get(b) < needB) {
                            continue;
                        }
                        Object outChem = getOutputMethod.invoke(recipe, stackA, stackB);
                        if (outChem == null || (boolean) chemIsEmpty.invoke(outChem)) {
                            continue;
                        }
                        long outAmt = (long) chemGetAmount.invoke(outChem);
                        Object outKeyObj = mekKeyOf.invoke(null, outChem);
                        if (!(outKeyObj instanceof AEKey outKey) || outAmt <= 0L) {
                            continue;
                        }
                        int maxBatch = (int) Math.min(maxParallel, Math.min(availAmounts.get(a) / needA, availAmounts.get(b) / needB));
                        for (int batch = maxBatch; batch >= 1; batch--) {
                            GenericStack scaledOut = new GenericStack(outKey, outAmt * batch);
                            if (sink.canFit(List.of(), List.of(), List.of(scaledOut))) {
                                final int finalBatch = batch;
                                final AEKey kA = availKeys.get(a);
                                final AEKey kB = availKeys.get(b);
                                return Optional.of(new MachineDynamicMatch(
                                        energy,
                                        duration,
                                        finalBatch,
                                        () -> {
                                            int sA = keyIn.findSlot(kA);
                                            if (sA >= 0) {
                                                keyIn.extract(sA, kA, needA * finalBatch, Actionable.MODULATE);
                                            }
                                            int sB = keyIn.findSlot(kB);
                                            if (sB >= 0) {
                                                keyIn.extract(sB, kB, needB * finalBatch, Actionable.MODULATE);
                                            }
                                            sink.deliver(List.of(), List.of(), List.of(new GenericStack(outKey, outAmt * finalBatch)));
                                        }
                                ));
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchMekSeparating(
            Level level,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            int maxParallel,
            DreamweaverSink sink
    ) {
        try {
            Class<?> mekKeyClass = Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey");
            Class<?> chemStackClass = Class.forName("mekanism.api.chemical.ChemicalStack");
            Method mekKeyOf = mekKeyClass.getMethod("of", chemStackClass);
            Method chemGetAmount = chemStackClass.getMethod("getAmount");
            Method chemIsEmpty = chemStackClass.getMethod("isEmpty");

            FluidTank[] tanks = {fluidIn1, fluidIn2};
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "mekanism:separating");
            for (FluidTank ft : tanks) {
                if (ft == null || ft.isEmpty()) {
                    continue;
                }
                FluidStack inFluid = ft.getFluid();
                for (RecipeHolder<?> holder : holders) {
                    Recipe<?> recipe = holder.value();
                    Object fluidIng = invokeNoArg(recipe, "getInput");
                    if (fluidIng == null) {
                        continue;
                    }
                    Method testFluid = fluidIng.getClass().getMethod("test", FluidStack.class);
                    if (!((boolean) testFluid.invoke(fluidIng, inFluid))) {
                        continue;
                    }
                    Method getNeeded = fluidIng.getClass().getMethod("getNeededAmount", FluidStack.class);
                    int needFluid = ((Number) getNeeded.invoke(fluidIng, inFluid)).intValue();
                    if (needFluid <= 0 || inFluid.getAmount() < needFluid) {
                        continue;
                    }
                    Method getOutput = recipe.getClass().getMethod("getOutput", FluidStack.class);
                    Object pair = getOutput.invoke(recipe, inFluid);
                    if (pair == null) {
                        continue;
                    }
                    Object leftOut = invokeNoArg(pair, "getLeft");
                    Object rightOut = invokeNoArg(pair, "getRight");
                    List<GenericStack> keyOuts = new ArrayList<>();
                    if (leftOut != null && !((boolean) chemIsEmpty.invoke(leftOut))) {
                        Object lk = mekKeyOf.invoke(null, leftOut);
                        long la = (long) chemGetAmount.invoke(leftOut);
                        if (lk instanceof AEKey k && la > 0L) {
                            keyOuts.add(new GenericStack(k, la));
                        }
                    }
                    if (rightOut != null && !((boolean) chemIsEmpty.invoke(rightOut))) {
                        Object rk = mekKeyOf.invoke(null, rightOut);
                        long ra = (long) chemGetAmount.invoke(rightOut);
                        if (rk instanceof AEKey k && ra > 0L) {
                            keyOuts.add(new GenericStack(k, ra));
                        }
                    }
                    if (keyOuts.isEmpty()) {
                        continue;
                    }
                    int maxBatch = Math.min(maxParallel, inFluid.getAmount() / needFluid);
                    for (int batch = maxBatch; batch >= 1; batch--) {
                        List<GenericStack> scaled = scaleKeys(keyOuts, batch);
                        if (sink.canFit(List.of(), List.of(), scaled)) {
                            final int finalBatch = batch;
                            final FluidTank chosenTank = ft;
                            return Optional.of(new MachineDynamicMatch(
                                    1000.0,
                                    20,
                                    finalBatch,
                                    () -> {
                                        chosenTank.drain(needFluid * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                                        sink.deliver(List.of(), List.of(), scaleKeys(keyOuts, finalBatch));
                                    }
                            ));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== 2. AE2 Lightning Tech (ae2lt) ====================

    private static Optional<MachineDynamicMatch> matchAe2Lt(
            Level level,
            String recipeTypeId,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            boolean hasLightningMatrix,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, recipeTypeId);
            if (holders.isEmpty()) {
                return Optional.empty();
            }
            Class<?> lightningKeyClass = Class.forName("com.moakiee.ae2lt.me.key.LightningKey");
            AEKey hvKey = (AEKey) lightningKeyClass.getField("HIGH_VOLTAGE").get(null);
            AEKey ehvKey = (AEKey) lightningKeyClass.getField("EXTREME_HIGH_VOLTAGE").get(null);
            Method keyOfTier = null;
            for (Method m : lightningKeyClass.getMethods()) {
                if (m.getName().equals("of") && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].getName().endsWith("LightningKey$Tier")) {
                    keyOfTier = m;
                    break;
                }
            }

            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                List<GenericStack> keyInputs = new ArrayList<>();
                List<ItemStack> itemOutputs = new ArrayList<>();
                List<FluidStack> fluidOutputs = new ArrayList<>();
                List<GenericStack> keyOutputs = new ArrayList<>();

                // Extract inputs
                Object inputsObj = invokeNoArg(recipe, "inputs");
                if (inputsObj instanceof List<?> list) {
                    for (Object elem : list) {
                        Ingredient ing = extractIngredient(elem);
                        int count = extractCount(elem);
                        if (ing != null && !ing.isEmpty() && count > 0) {
                            itemIngs.add(ing);
                            itemCounts.add(count);
                        }
                    }
                }

                // Extract lightning key requirement if present
                Object costObj = invokeNoArg(recipe, "lightningCost");
                Object tierObj = invokeNoArg(recipe, "lightningTier");
                boolean needsEhv = false;
                long ehvCost = 0L;
                if (costObj instanceof Number num && num.longValue() > 0 && tierObj != null && keyOfTier != null) {
                    Object lk = keyOfTier.invoke(null, tierObj);
                    if (lk instanceof AEKey aeKey) {
                        keyInputs.add(new GenericStack(aeKey, num.longValue()));
                        if (aeKey.equals(ehvKey)) {
                            needsEhv = true;
                            ehvCost = num.longValue();
                        }
                    }
                }

                // Extract output(s)
                Object resObj = invokeNoArg(recipe, "getResultStack");
                if (resObj == null) {
                    resObj = invokeNoArg(recipe, "result");
                }
                if (resObj instanceof ItemStack stack && !stack.isEmpty()) {
                    itemOutputs.add(stack.copy());
                } else {
                    Object resultsList = invokeNoArg(recipe, "results");
                    if (resultsList instanceof List<?> list) {
                        for (Object o : list) {
                            if (o instanceof ItemStack s && !s.isEmpty()) {
                                itemOutputs.add(s.copy());
                            } else if (o instanceof FluidStack f && !f.isEmpty()) {
                                fluidOutputs.add(f.copy());
                            } else if (o instanceof GenericStack gs) {
                                distributeGenericOutput(gs, itemOutputs, fluidOutputs, keyOutputs);
                            }
                        }
                    }
                }

                if (itemIngs.isEmpty() && keyInputs.isEmpty()) {
                    continue;
                }
                if (itemOutputs.isEmpty() && fluidOutputs.isEmpty() && keyOutputs.isEmpty()) {
                    continue;
                }

                double energy = 4000.0;
                Object energyObj = invokeNoArg(recipe, "totalEnergy");
                if (energyObj instanceof Number n && n.doubleValue() > 0) {
                    energy = n.doubleValue();
                }

                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, fluidIn1, fluidIn2, keyIn,
                        itemIngs, itemCounts, List.of(),
                        List.of(), keyInputs,
                        itemOutputs, fluidOutputs, keyOutputs,
                        energy, 60, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
                // Task 2: Lightning Collapse Matrix allows substituting 8x HV for EHV!
                if (hasLightningMatrix && needsEhv && ehvCost > 0L && hvKey != null) {
                    List<GenericStack> substituted = List.of(new GenericStack(hvKey, ehvCost * 8L));
                    Optional<MachineDynamicMatch> subMatch = tryMatchUnified(
                            inputItems, fluidIn1, fluidIn2, keyIn,
                            itemIngs, itemCounts, List.of(),
                            List.of(), substituted,
                            itemOutputs, fluidOutputs, keyOutputs,
                            energy, 60, maxParallel, sink
                    );
                    if (subMatch.isPresent()) {
                        return subMatch;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== 3. Data Energistics (data_energistics) ====================

    private static Optional<MachineDynamicMatch> matchDataReassembler(
            Level level,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            boolean hasMultiplicationCard,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "data_energistics:data_reassembler");
            int outMult = hasMultiplicationCard ? 2 : 1;
            double energyMult = hasMultiplicationCard ? 1.5 : 1.0;
            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                List<FluidStack> fluidInputs = new ArrayList<>();
                List<GenericStack> keyInputs = new ArrayList<>();
                List<ItemStack> itemOutputs = new ArrayList<>();
                List<FluidStack> fluidOutputs = new ArrayList<>();
                List<GenericStack> keyOutputs = new ArrayList<>();

                Object itemInObj = invokeNoArg(recipe, "getItemInputs");
                if (itemInObj instanceof List<?> list) {
                    for (Object elem : list) {
                        Ingredient ing = extractIngredient(elem);
                        int count = extractCount(elem);
                        if (ing != null && !ing.isEmpty() && count > 0) {
                            itemIngs.add(ing);
                            itemCounts.add(count);
                        }
                    }
                }

                Object fluidInObj = invokeNoArg(recipe, "getFluidInputs");
                if (fluidInObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && gs.what() instanceof AEFluidKey fk && gs.amount() > 0) {
                            fluidInputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                        }
                    }
                }

                Object keyInObj = invokeNoArg(recipe, "getKeyInput");
                if (keyInObj instanceof GenericStack gs && DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what()) && gs.amount() > 0) {
                    keyInputs.add(gs);
                }

                Object itemOutObj = invokeNoArg(recipe, "getItemOutputs");
                if (itemOutObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof ItemStack s && !s.isEmpty()) {
                            itemOutputs.add(s.copyWithCount(s.getCount() * outMult));
                        }
                    }
                }

                Object fluidOutObj = invokeNoArg(recipe, "getFluidOutputs");
                if (fluidOutObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && gs.what() instanceof AEFluidKey fk && gs.amount() > 0) {
                            fluidOutputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount() * outMult)));
                        }
                    }
                }

                Object keyOutObj = invokeNoArg(recipe, "getKeyOutput");
                if (keyOutObj instanceof GenericStack gs && DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what()) && gs.amount() > 0) {
                    keyOutputs.add(new GenericStack(gs.what(), gs.amount() * outMult));
                }

                int duration = 60;
                Object ticksObj = invokeNoArg(recipe, "getProcessTicks");
                if (ticksObj instanceof Number n && n.intValue() > 0) {
                    duration = n.intValue();
                }

                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, fluidIn1, fluidIn2, keyIn,
                        itemIngs, itemCounts, List.of(),
                        fluidInputs, keyInputs,
                        itemOutputs, fluidOutputs, keyOutputs,
                        4000.0 * energyMult, duration, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchDataChargePress(
            Level level,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            int maxParallel,
            boolean hasMultiplicationCard,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "data_energistics:data_charge_press");
            int outMult = hasMultiplicationCard ? 2 : 1;
            double energyMult = hasMultiplicationCard ? 1.5 : 1.0;
            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                List<FluidStack> fluidInputs = new ArrayList<>();

                Object inputsObj = invokeNoArg(recipe, "inputs");
                if (inputsObj instanceof List<?> list) {
                    for (Object elem : list) {
                        Ingredient ing = extractIngredient(elem);
                        int count = extractCount(elem);
                        if (ing != null && !ing.isEmpty() && count > 0) {
                            itemIngs.add(ing);
                            itemCounts.add(count);
                        }
                    }
                }

                Object fluidInObj = invokeNoArg(recipe, "getFluidInput");
                if (fluidInObj instanceof GenericStack gs && gs.what() instanceof AEFluidKey fk && gs.amount() > 0) {
                    fluidInputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                }

                Object resObj = invokeNoArg(recipe, "result");
                if (!(resObj instanceof ItemStack out) || out.isEmpty()) {
                    continue;
                }

                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, fluidIn1, fluidIn2, null,
                        itemIngs, itemCounts, List.of(),
                        fluidInputs, List.of(),
                        List.of(out.copyWithCount(out.getCount() * outMult)), List.of(), List.of(),
                        4000.0 * energyMult, 40, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchDataCharger(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            boolean hasMultiplicationCard,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "data_energistics:data_charger");
            int outMult = hasMultiplicationCard ? 2 : 1;
            double energyMult = hasMultiplicationCard ? 1.5 : 1.0;
            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                if (ings.isEmpty()) {
                    continue;
                }
                ItemStack out = recipe.getResultItem(level.registryAccess());
                if (out.isEmpty()) {
                    continue;
                }
                List<Integer> counts = new ArrayList<>();
                for (int i = 0; i < ings.size(); i++) {
                    counts.add(1);
                }
                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, null, null, null,
                        ings, counts, List.of(),
                        List.of(), List.of(),
                        List.of(out.copyWithCount(out.getCount() * outMult)), List.of(), List.of(),
                        2000.0 * energyMult, 20, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== 4. AE2 GVT Gravity Processing Factory ONLY ====================

    private static Optional<MachineDynamicMatch> matchGravityFactory(
            Level level,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "ae2_gvt:gravity_processing");
            if (holders.isEmpty()) {
                return Optional.empty();
            }
            Class<?> gravitonKeyClass = Class.forName("com.lumina.ae2_gvt.graviton.GravitonKey");
            AEKey gravitonKey = (AEKey) gravitonKeyClass.getField("GRAVITON").get(null);
            AEKey antiGravitonKey = (AEKey) gravitonKeyClass.getField("ANTIGRAVITON").get(null);

            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                List<Ingredient> catalysts = new ArrayList<>();
                List<FluidStack> fluidInputs = new ArrayList<>();
                List<GenericStack> keyInputs = new ArrayList<>();
                List<ItemStack> itemOutputs = new ArrayList<>();
                List<FluidStack> fluidOutputs = new ArrayList<>();
                List<GenericStack> keyOutputs = new ArrayList<>();

                Object ingsObj = invokeNoArg(recipe, "ingredients");
                if (ingsObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof SizedIngredient si && !si.ingredient().isEmpty() && si.count() > 0) {
                            itemIngs.add(si.ingredient());
                            itemCounts.add(si.count());
                        }
                    }
                }

                Object catObj = invokeNoArg(recipe, "catalysts");
                if (catObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof Ingredient ing && !ing.isEmpty()) {
                            catalysts.add(ing);
                        }
                    }
                }

                Object fluidInObj = invokeNoArg(recipe, "fluidIngredients");
                if (fluidInObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof SizedFluidIngredient sfi && sfi.amount() > 0) {
                            FluidStack[] matching = sfi.getFluids();
                            if (matching.length > 0 && !matching[0].isEmpty()) {
                                fluidInputs.add(matching[0].copyWithAmount(sfi.amount()));
                            }
                        }
                    }
                }

                Object gravObj = invokeNoArg(recipe, "gravitons");
                if (gravObj instanceof Number n && n.longValue() > 0) {
                    keyInputs.add(new GenericStack(gravitonKey, n.longValue()));
                }
                Object antiGravObj = invokeNoArg(recipe, "antigravitons");
                if (antiGravObj instanceof Number n && n.longValue() > 0) {
                    keyInputs.add(new GenericStack(antiGravitonKey, n.longValue()));
                }

                Object netCostsObj = invokeNoArg(recipe, "networkCosts");
                if (netCostsObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && gs.amount() > 0) {
                            if (gs.what() instanceof AEFluidKey fk) {
                                fluidInputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                            } else if (DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what())) {
                                keyInputs.add(gs);
                            }
                        }
                    }
                }

                Object resObj = invokeNoArg(recipe, "results");
                if (resObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof ItemStack s && !s.isEmpty()) {
                            itemOutputs.add(s.copy());
                        }
                    }
                }
                Object fluidResObj = invokeNoArg(recipe, "fluidResults");
                if (fluidResObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof FluidStack f && !f.isEmpty()) {
                            fluidOutputs.add(f.copy());
                        }
                    }
                }
                Object outputsObj = invokeNoArg(recipe, "outputs");
                if (outputsObj instanceof List<?> list && itemOutputs.isEmpty() && fluidOutputs.isEmpty()) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs) {
                            distributeGenericOutput(gs, itemOutputs, fluidOutputs, keyOutputs);
                        }
                    }
                } else if (outputsObj instanceof List<?> list) {
                    // Only collect non-item/non-fluid outputs from outputs() so we don't duplicate results/fluidResults
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what()) && gs.amount() > 0) {
                            keyOutputs.add(gs);
                        }
                    }
                }

                int duration = 60;
                Object timeObj = invokeNoArg(recipe, "time");
                if (timeObj instanceof Number n && n.intValue() > 0) {
                    duration = n.intValue();
                }
                double energy = 4000.0;
                Object energyObj = invokeNoArg(recipe, "energy");
                if (energyObj instanceof Number n && n.doubleValue() > 0) {
                    energy = n.doubleValue();
                }

                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, fluidIn1, fluidIn2, keyIn,
                        itemIngs, itemCounts, catalysts,
                        fluidInputs, keyInputs,
                        itemOutputs, fluidOutputs, keyOutputs,
                        energy, duration, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== Unified Multi-Resource Matcher ====================

    private static Optional<MachineDynamicMatch> tryMatchUnified(
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            List<Ingredient> itemIngs,
            List<Integer> itemCounts,
            List<Ingredient> unconsumedCatalysts,
            List<FluidStack> fluidInputs,
            List<GenericStack> keyInputs,
            List<ItemStack> itemOutputs,
            List<FluidStack> fluidOutputs,
            List<GenericStack> keyOutputs,
            double energy,
            int duration,
            int maxParallel,
            DreamweaverSink sink
    ) {
        // 1. Check item inputs
        int[] consumedItems = itemIngs.isEmpty()
                ? new int[inputItems.getSlots()]
                : MachineDynamicMatch.matchIngredients(inputItems, itemIngs, itemCounts);
        if (consumedItems == null) {
            return Optional.empty();
        }

        // 2. Check fluid inputs against dual tanks
        int[] fluidTankAssignments = new int[fluidInputs.size()];
        int maxFluidBatch = maxParallel;
        for (int i = 0; i < fluidInputs.size(); i++) {
            FluidStack req = fluidInputs.get(i);
            if (fluidIn1 != null && !fluidIn1.isEmpty()
                    && FluidStack.isSameFluidSameComponents(fluidIn1.getFluid(), req)
                    && fluidIn1.getFluidAmount() >= req.getAmount()) {
                fluidTankAssignments[i] = 1;
                maxFluidBatch = Math.min(maxFluidBatch, fluidIn1.getFluidAmount() / req.getAmount());
            } else if (fluidIn2 != null && !fluidIn2.isEmpty()
                    && FluidStack.isSameFluidSameComponents(fluidIn2.getFluid(), req)
                    && fluidIn2.getFluidAmount() >= req.getAmount()) {
                fluidTankAssignments[i] = 2;
                maxFluidBatch = Math.min(maxFluidBatch, fluidIn2.getFluidAmount() / req.getAmount());
            } else {
                return Optional.empty();
            }
        }

        // 3. Check generic AEKey inputs (merge duplicate keys)
        Map<AEKey, Long> mergedKeys = new LinkedHashMap<>();
        for (GenericStack gs : keyInputs) {
            if (gs != null && gs.amount() > 0L) {
                mergedKeys.merge(gs.what(), gs.amount(), Long::sum);
            }
        }
        int maxKeyBatch = maxParallel;
        for (Map.Entry<AEKey, Long> e : mergedKeys.entrySet()) {
            if (keyIn == null) {
                return Optional.empty();
            }
            long avail = keyIn.getAmountOf(e.getKey());
            if (avail < e.getValue()) {
                return Optional.empty();
            }
            maxKeyBatch = (int) Math.min(maxKeyBatch, avail / e.getValue());
        }

        int maxItemBatch = itemIngs.isEmpty()
                ? maxParallel
                : MachineDynamicMatch.computeMaxBatch(inputItems, consumedItems, maxParallel);
        int maxBatch = Math.min(maxItemBatch, Math.min(maxFluidBatch, maxKeyBatch));

        // 4. Verify unconsumed catalysts remain present in inputItems
        if (!unconsumedCatalysts.isEmpty()) {
            while (maxBatch > 0 && !hasCatalysts(inputItems, consumedItems, maxBatch, unconsumedCatalysts)) {
                maxBatch--;
            }
        }

        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaledItems = MachineDynamicMatch.scaleOutputs(itemOutputs, b);
            List<FluidStack> scaledFluids = scaleFluids(fluidOutputs, b);
            List<GenericStack> scaledKeys = scaleKeys(keyOutputs, b);
            if (sink.canFit(scaledItems, scaledFluids, scaledKeys)) {
                final int finalBatch = b;
                final List<FluidStack> flInCopy = fluidInputs.stream().map(FluidStack::copy).toList();
                final List<ItemStack> itOutCopy = itemOutputs.stream().map(ItemStack::copy).toList();
                final List<FluidStack> flOutCopy = fluidOutputs.stream().map(FluidStack::copy).toList();
                final List<GenericStack> keyOutCopy = List.copyOf(keyOutputs);
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        duration,
                        finalBatch,
                        () -> {
                            if (!itemIngs.isEmpty()) {
                                MachineDynamicMatch.extractAll(inputItems, consumedItems, finalBatch);
                            }
                            for (int i = 0; i < flInCopy.size(); i++) {
                                int amt = flInCopy.get(i).getAmount() * finalBatch;
                                if (fluidTankAssignments[i] == 1 && fluidIn1 != null) {
                                    fluidIn1.drain(amt, IFluidHandler.FluidAction.EXECUTE);
                                } else if (fluidTankAssignments[i] == 2 && fluidIn2 != null) {
                                    fluidIn2.drain(amt, IFluidHandler.FluidAction.EXECUTE);
                                }
                            }
                            if (keyIn != null) {
                                for (Map.Entry<AEKey, Long> e : mergedKeys.entrySet()) {
                                    int slot = keyIn.findSlot(e.getKey());
                                    if (slot >= 0) {
                                        keyIn.extract(slot, e.getKey(), e.getValue() * finalBatch, Actionable.MODULATE);
                                    }
                                }
                            }
                            sink.deliver(
                                    MachineDynamicMatch.scaleOutputs(itOutCopy, finalBatch),
                                    scaleFluids(flOutCopy, finalBatch),
                                    scaleKeys(keyOutCopy, finalBatch)
                            );
                        }
                ));
            }
        }
        return Optional.empty();
    }

    private static boolean hasCatalysts(
            ItemStackHandler inputItems,
            int[] consumed,
            int batch,
            List<Ingredient> catalysts
    ) {
        int slots = inputItems.getSlots();
        int[] rem = new int[slots];
        for (int i = 0; i < slots; i++) {
            rem[i] = Math.max(0, inputItems.getStackInSlot(i).getCount() - consumed[i] * batch);
        }
        for (Ingredient cat : catalysts) {
            boolean found = false;
            for (int i = 0; i < slots; i++) {
                if (rem[i] > 0 && cat.test(inputItems.getStackInSlot(i))) {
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

    private static List<FluidStack> scaleFluids(List<FluidStack> list, int batch) {
        if (list.isEmpty()) {
            return List.of();
        }
        List<FluidStack> res = new ArrayList<>(list.size());
        for (FluidStack f : list) {
            res.add(f.copyWithAmount(f.getAmount() * batch));
        }
        return res;
    }

    private static List<GenericStack> scaleKeys(List<GenericStack> list, int batch) {
        if (list.isEmpty()) {
            return List.of();
        }
        List<GenericStack> res = new ArrayList<>(list.size());
        for (GenericStack gs : list) {
            res.add(new GenericStack(gs.what(), gs.amount() * batch));
        }
        return res;
    }

    private static void distributeGenericOutput(
            GenericStack gs,
            List<ItemStack> itemOutputs,
            List<FluidStack> fluidOutputs,
            List<GenericStack> keyOutputs
    ) {
        if (gs == null || gs.amount() <= 0L) {
            return;
        }
        if (gs.what() instanceof AEItemKey ik) {
            itemOutputs.add(ik.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
        } else if (gs.what() instanceof AEFluidKey fk) {
            fluidOutputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
        } else if (DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what())) {
            keyOutputs.add(gs);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Collection<? extends RecipeHolder<?>> getRecipesByType(Level level, String typeId) {
        RecipeType<?> type = BuiltInRegistries.RECIPE_TYPE.get(ResourceLocation.parse(typeId));
        if (type == null) {
            return List.of();
        }
        return level.getRecipeManager().getAllRecipesFor((RecipeType) type);
    }

    private static Object invokeNoArg(Object target, String methodName) {
        try {
            Method m = target.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Ingredient extractIngredient(Object elem) {
        if (elem instanceof Ingredient ing) {
            return ing;
        }
        if (elem instanceof SizedIngredient si) {
            return si.ingredient();
        }
        Object o = invokeNoArg(elem, "ingredient");
        if (o == null) {
            o = invokeNoArg(elem, "getIngredient");
        }
        return o instanceof Ingredient ing ? ing : null;
    }

    private static int extractCount(Object elem) {
        if (elem instanceof SizedIngredient si) {
            return si.count();
        }
        Object o = invokeNoArg(elem, "count");
        if (o == null) {
            o = invokeNoArg(elem, "getCount");
        }
        if (o == null) {
            o = invokeNoArg(elem, "amount");
        }
        return o instanceof Number n ? n.intValue() : 1;
    }
}
