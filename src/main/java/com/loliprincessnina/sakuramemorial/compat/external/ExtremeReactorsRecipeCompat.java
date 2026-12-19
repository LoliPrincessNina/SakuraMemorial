package com.loliprincessnina.sakuramemorial.compat.external;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEKey;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.DreamweaverRecipeMatcher;
import com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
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
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection Extreme Reactors (bigreactors) recipe adapter (zero compile-time dependency).
 * Adapts all 4 Extreme Reactors machine recipe types:
 * - Phasor: bigreactors:fluidizersolid, bigreactors:fluidizersolidmixing, bigreactors:reprocessor
 * - Dreamweaver (multi-fluid inputs): bigreactors:fluidizerfluidmixing
 */
public final class ExtremeReactorsRecipeCompat {

    public static final String MOD_ID = "bigreactors";

    private ExtremeReactorsRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    private static List<RecipeHolder<?>> collectFluidizerHolders(Level level, String expectedTypeName, String legacyTypeId) {
        List<RecipeHolder<?>> result = new ArrayList<>();
        // Extreme Reactors 2 (1.21.1) registers all 3 fluidizer recipe variants under RecipeType "bigreactors:fluidizer"
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "bigreactors:fluidizer")) {
            Recipe<?> recipe = holder.value();
            if (matchesFluidizerVariant(recipe, expectedTypeName)) {
                result.add(holder);
            }
        }
        if (result.isEmpty()) {
            result.addAll(GlobalRecipeSortCache.getSortedExternalRecipes(level, legacyTypeId));
        }
        return result;
    }

    private static boolean matchesFluidizerVariant(Recipe<?> recipe, String expectedTypeName) {
        Object typeObj = invokeNoArg(recipe, "getRecipeType");
        if (typeObj != null) {
            if (expectedTypeName.equalsIgnoreCase(typeObj.toString())) {
                return true;
            }
            if (typeObj instanceof Enum<?> en && expectedTypeName.equalsIgnoreCase(en.name())) {
                return true;
            }
        }
        String simpleName = recipe.getClass().getSimpleName();
        return switch (expectedTypeName) {
            case "Solid" -> simpleName.contains("SolidRecipe") && !simpleName.contains("Mixing");
            case "SolidMixing" -> simpleName.contains("SolidMixing");
            case "FluidMixing" -> simpleName.contains("FluidMixing");
            default -> false;
        };
    }

    // ==================== Phasor: Fluidizer Solid (1 item -> 1 fluid) ====================

    public static Optional<MachineDynamicMatch> matchFluidizerSolid(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : collectFluidizerHolders(level, "Solid", "bigreactors:fluidizersolid")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedIngredient reqItem = extractZeroCoreItemIngredient(invokeNoArg(recipe, "getIngredient"));
                FluidStack outFluid = extractZeroCoreFluidResult(invokeNoArg(recipe, "getResult"));
                if (reqItem == null || outFluid.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(List.of(), outFluid)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(reqItem.ingredient()), List.of(reqItem.count()));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = Math.min(
                        MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel),
                        Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                for (int b = maxBatch; b >= 1; b--) {
                    Optional<FluidStack> scaled = Optional.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(List.of(), scaled)) {
                        final int finalBatch = b;
                        final FluidStack flCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(1600.0, 40, finalBatch, () -> {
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

    // ==================== Phasor: Fluidizer Solid Mixing (2 items -> 1 fluid) ====================

    public static Optional<MachineDynamicMatch> matchFluidizerSolidMixing(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : collectFluidizerHolders(level, "SolidMixing", "bigreactors:fluidizersolidmixing")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedIngredient req1 = extractZeroCoreItemIngredient(invokeNoArg(recipe, "getIngredient1"));
                SizedIngredient req2 = extractZeroCoreItemIngredient(invokeNoArg(recipe, "getIngredient2"));
                FluidStack outFluid = extractZeroCoreFluidResult(invokeNoArg(recipe, "getResult"));
                if (req1 == null || req2 == null || outFluid.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(List.of(), outFluid)) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems,
                        List.of(req1.ingredient(), req2.ingredient()),
                        List.of(req1.count(), req2.count()));
                if (consumed == null) {
                    continue;
                }
                int maxBatch = Math.min(
                        MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel),
                        Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                for (int b = maxBatch; b >= 1; b--) {
                    Optional<FluidStack> scaled = Optional.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(List.of(), scaled)) {
                        final int finalBatch = b;
                        final FluidStack flCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(2000.0, 50, finalBatch, () -> {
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

    // ==================== Phasor: Reprocessor (1 waste item + 1 fluid -> 1 item) ====================

    public static Optional<MachineDynamicMatch> matchReprocessor(
            Level level, ItemStackHandler inputItems, @Nullable FluidTank fluidIn1, @Nullable FluidTank fluidIn2,
            int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "bigreactors:reprocessor")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedIngredient reqItem = extractZeroCoreItemIngredient(invokeNoArg(recipe, "getIngredient1"));
                SizedFluidIngredient reqFluid = extractZeroCoreFluidIngredient(invokeNoArg(recipe, "getIngredient2"));
                ItemStack outItem = extractZeroCoreItemResult(invokeNoArg(recipe, "getResult"));
                if (reqItem == null || reqFluid == null || outItem.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(List.of(outItem), FluidStack.EMPTY)) {
                    continue;
                }
                FluidTank matchedTank = null;
                for (FluidTank ft : tanks) {
                    if (ft != null && !ft.isEmpty() && reqFluid.test(ft.getFluid())) {
                        matchedTank = ft;
                        break;
                    }
                }
                if (matchedTank == null) {
                    continue;
                }
                int[] consumed = MachineDynamicMatch.matchIngredients(
                        inputItems, List.of(reqItem.ingredient()), List.of(reqItem.count()));
                if (consumed == null) {
                    continue;
                }
                int reqFlAmt = reqFluid.amount();
                int maxBatch = Math.min(
                        MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel),
                        matchedTank.getFluidAmount() / Math.max(1, reqFlAmt));
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(outItem), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final FluidTank ft = matchedTank;
                        final ItemStack outCopy = outItem.copy();
                        return Optional.of(new MachineDynamicMatch(2400.0, 60, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            ft.drain(reqFlAmt * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Dreamweaver: Fluidizer Fluid Mixing (2 fluid inputs!) ====================

    public static Optional<MachineDynamicMatch> matchFluidizerFluidMixing(
            Level level, @Nullable DistinctGenericKeyInv keyIn, @Nullable FluidTank fluidIn1, @Nullable FluidTank fluidIn2,
            int maxParallel, DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : collectFluidizerHolders(level, "FluidMixing", "bigreactors:fluidizerfluidmixing")) {
            Recipe<?> recipe = holder.value();
            try {
                SizedFluidIngredient req1 = extractZeroCoreFluidIngredient(invokeNoArg(recipe, "getIngredient1"));
                SizedFluidIngredient req2 = extractZeroCoreFluidIngredient(invokeNoArg(recipe, "getIngredient2"));
                FluidStack outFluid = extractZeroCoreFluidResult(invokeNoArg(recipe, "getResult"));
                if (req1 == null || req2 == null || outFluid.isEmpty()) {
                    continue;
                }
                if (!matchesWhitelist(List.of(), outFluid)) {
                    continue;
                }
                FluidSlotMatch m1 = findFluidInput(req1, keyIn, fluidIn1, fluidIn2, -1);
                if (m1 == null) {
                    continue;
                }
                FluidSlotMatch m2 = findFluidInput(req2, keyIn,
                        m1.tank == fluidIn1 ? null : fluidIn1,
                        m1.tank == fluidIn2 ? null : fluidIn2,
                        m1.keySlot);
                if (m2 == null) {
                    continue;
                }
                int maxBatch = (int) Math.min(maxParallel, Math.min(m1.available / req1.amount(), m2.available / req2.amount()));
                maxBatch = Math.min(maxBatch, Integer.MAX_VALUE / Math.max(1, outFluid.getAmount()));
                for (int b = maxBatch; b >= 1; b--) {
                    List<FluidStack> scaled = List.of(outFluid.copyWithAmount(outFluid.getAmount() * b));
                    if (sink.canFit(List.of(), scaled, List.of())) {
                        final int finalBatch = b;
                        final FluidStack flCopy = outFluid.copy();
                        return Optional.of(new MachineDynamicMatch(2400.0, 50, finalBatch, () -> {
                            m1.drain(keyIn, (long) req1.amount() * finalBatch);
                            m2.drain(keyIn, (long) req2.amount() * finalBatch);
                            sink.deliver(List.of(), List.of(flCopy.copyWithAmount(flCopy.getAmount() * finalBatch)), List.of());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== JEI Recipe Collection ====================

    public static List<SakuraJeiRecipe> collectAllJeiRecipes(Level level) {
        if (!isLoaded()) {
            return List.of();
        }
        List<SakuraJeiRecipe> out = new ArrayList<>();

        // 1. Fluidizer Solid -> Phasor
        Ingredient fsFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.ER_FLUIDIZER_SOLID);
        for (RecipeHolder<?> holder : collectFluidizerHolders(level, "Solid", "bigreactors:fluidizersolid")) {
            Recipe<?> r = holder.value();
            try {
                SizedIngredient req = extractZeroCoreItemIngredient(invokeNoArg(r, "getIngredient"));
                FluidStack flOut = extractZeroCoreFluidResult(invokeNoArg(r, "getResult"));
                if (req == null || flOut.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID,
                        fsFn, Optional.empty(), List.of(req), Optional.empty(),
                        List.of(), Optional.of(flOut), 1600.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        // 2. Fluidizer Solid Mixing -> Phasor
        Ingredient fsmFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.ER_FLUIDIZER_SOLID_MIXING);
        for (RecipeHolder<?> holder : collectFluidizerHolders(level, "SolidMixing", "bigreactors:fluidizersolidmixing")) {
            Recipe<?> r = holder.value();
            try {
                SizedIngredient req1 = extractZeroCoreItemIngredient(invokeNoArg(r, "getIngredient1"));
                SizedIngredient req2 = extractZeroCoreItemIngredient(invokeNoArg(r, "getIngredient2"));
                FluidStack flOut = extractZeroCoreFluidResult(invokeNoArg(r, "getResult"));
                if (req1 == null || req2 == null || flOut.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID,
                        fsmFn, Optional.empty(), List.of(req1, req2), Optional.empty(),
                        List.of(), Optional.of(flOut), 2000.0, 50, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        // 3. Reprocessor -> Phasor
        Ingredient repFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.ER_REPROCESSOR);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "bigreactors:reprocessor")) {
            Recipe<?> r = holder.value();
            try {
                SizedIngredient reqItem = extractZeroCoreItemIngredient(invokeNoArg(r, "getIngredient1"));
                SizedFluidIngredient reqFluid = extractZeroCoreFluidIngredient(invokeNoArg(r, "getIngredient2"));
                ItemStack outItem = extractZeroCoreItemResult(invokeNoArg(r, "getResult"));
                if (reqItem == null || reqFluid == null || outItem.isEmpty()) {
                    continue;
                }
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                        repFn, Optional.empty(), List.of(reqItem), Optional.of(reqFluid),
                        List.of(outItem), Optional.empty(), 2400.0, 60, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }

        // 4. Fluidizer Fluid Mixing -> Dreamweaver (multi-fluid inputs!)
        Ingredient ffmFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.ER_FLUIDIZER_FLUID_MIXING);
        for (RecipeHolder<?> holder : collectFluidizerHolders(level, "FluidMixing", "bigreactors:fluidizerfluidmixing")) {
            Recipe<?> r = holder.value();
            try {
                SizedFluidIngredient req1 = extractZeroCoreFluidIngredient(invokeNoArg(r, "getIngredient1"));
                SizedFluidIngredient req2 = extractZeroCoreFluidIngredient(invokeNoArg(r, "getIngredient2"));
                FluidStack flOut = extractZeroCoreFluidResult(invokeNoArg(r, "getResult"));
                if (req1 == null || req2 == null || flOut.isEmpty()) {
                    continue;
                }
                FluidStack[] in2Choices = req2.getFluids();
                SakuraJeiRecipe jei = new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                        ffmFn, Optional.empty(), List.of(), Optional.of(req1),
                        List.of(), Optional.of(flOut), 2400.0, 50, null, null
                ).withRecipeId(holder.id());
                if (in2Choices.length > 0 && !in2Choices[0].isEmpty()) {
                    AEFluidKey fk2 = AEFluidKey.of(in2Choices[0]);
                    if (fk2 != null) {
                        jei = jei.withGenericKeyInputs(List.of(new appeng.api.stacks.GenericStack(fk2, req2.amount())));
                    }
                }
                out.add(jei);
            } catch (Throwable ignored) {
            }
        }

        return out;
    }

    // ==================== Fluid Slot Helper for Dreamweaver ====================

    private record FluidSlotMatch(int keySlot, @Nullable AEFluidKey fluidKey, @Nullable FluidTank tank, long available) {
        void drain(@Nullable DistinctGenericKeyInv keyIn, long amount) {
            if (amount <= 0L) {
                return;
            }
            if (fluidKey != null && keyIn != null && keySlot >= 0) {
                keyIn.extract(keySlot, fluidKey, amount, Actionable.MODULATE);
            } else if (tank != null) {
                tank.drain((int) Math.min(Integer.MAX_VALUE, amount), IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    @Nullable
    private static FluidSlotMatch findFluidInput(
            SizedFluidIngredient req,
            @Nullable DistinctGenericKeyInv keyIn,
            @Nullable FluidTank fluidIn1,
            @Nullable FluidTank fluidIn2,
            int excludeKeySlot
    ) {
        if (keyIn != null) {
            for (int i = 0; i < keyIn.size(); i++) {
                if (i == excludeKeySlot) {
                    continue;
                }
                AEKey k = keyIn.getKey(i);
                long amt = keyIn.getAmount(i);
                if (k instanceof AEFluidKey fk && amt >= req.amount()) {
                    FluidStack probe = fk.toStack((int) Math.min(Integer.MAX_VALUE, amt));
                    if (req.test(probe)) {
                        return new FluidSlotMatch(i, fk, null, amt);
                    }
                }
            }
        }
        for (FluidTank ft : new FluidTank[]{fluidIn1, fluidIn2}) {
            if (ft != null && !ft.isEmpty() && req.test(ft.getFluid())) {
                return new FluidSlotMatch(-1, null, ft, ft.getFluidAmount());
            }
        }
        return null;
    }

    // ==================== ZeroCore Reflection Helpers ====================

    @Nullable
    private static Object invokeNoArg(@Nullable Object obj, String methodName) {
        if (obj == null) {
            return null;
        }
        try {
            Method m = obj.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    private static SizedIngredient extractZeroCoreItemIngredient(@Nullable Object zcIng) {
        if (zcIng == null) {
            return null;
        }
        Object rawList = invokeNoArg(zcIng, "getMatchingElements");
        if (rawList instanceof List<?> list && !list.isEmpty()) {
            List<ItemStack> stacks = new ArrayList<>();
            int count = 1;
            for (Object elem : list) {
                if (elem instanceof ItemStack st && !st.isEmpty()) {
                    count = Math.max(1, st.getCount());
                    stacks.add(st.copyWithCount(1));
                }
            }
            if (!stacks.isEmpty()) {
                return new SizedIngredient(Ingredient.of(stacks.stream()), count);
            }
        }
        Object vanillaRaw = invokeNoArg(zcIng, "asVanillaIngredients");
        if (vanillaRaw instanceof List<?> vList && !vList.isEmpty() && vList.getFirst() instanceof Ingredient ing && !ing.isEmpty()) {
            int amount = 1;
            try {
                java.lang.reflect.Field f = zcIng.getClass().getDeclaredField("_amount");
                f.setAccessible(true);
                Object v = f.get(zcIng);
                if (v instanceof Number n && n.intValue() > 0) {
                    amount = n.intValue();
                }
            } catch (Throwable ignored) {
            }
            return new SizedIngredient(ing, amount);
        }
        return null;
    }

    @Nullable
    private static SizedFluidIngredient extractZeroCoreFluidIngredient(@Nullable Object zcIng) {
        if (zcIng == null) {
            return null;
        }
        Object rawList = invokeNoArg(zcIng, "getMatchingElements");
        if (!(rawList instanceof List<?> list) || list.isEmpty()) {
            return null;
        }
        List<FluidStack> stacks = new ArrayList<>();
        int amount = 0;
        for (Object elem : list) {
            if (elem instanceof FluidStack fs && !fs.isEmpty()) {
                amount = Math.max(1, fs.getAmount());
                stacks.add(fs.copyWithAmount(1));
            }
        }
        if (stacks.isEmpty() || amount <= 0) {
            return null;
        }
        if (stacks.size() == 1) {
            return SizedFluidIngredient.of(stacks.get(0).getFluid(), amount);
        }
        return new SizedFluidIngredient(FluidIngredient.of(stacks.toArray(FluidStack[]::new)), amount);
    }

    private static FluidStack extractZeroCoreFluidResult(@Nullable Object zcResult) {
        Object res = invokeNoArg(zcResult, "getResult");
        return res instanceof FluidStack fs && !fs.isEmpty() ? fs.copy() : FluidStack.EMPTY;
    }

    private static ItemStack extractZeroCoreItemResult(@Nullable Object zcResult) {
        Object res = invokeNoArg(zcResult, "getResult");
        return res instanceof ItemStack st && !st.isEmpty() ? st.copy() : ItemStack.EMPTY;
    }

    private static boolean matchesWhitelist(List<ItemStack> items, FluidStack fluid) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) {
            return true;
        }
        for (ItemStack s : items) {
            if (GlobalRecipeSortCache.matchesWhitelistTarget(s, target)) {
                return true;
            }
        }
        return !fluid.isEmpty() && GlobalRecipeSortCache.matchesWhitelistFluidTarget(fluid, target);
    }
}
