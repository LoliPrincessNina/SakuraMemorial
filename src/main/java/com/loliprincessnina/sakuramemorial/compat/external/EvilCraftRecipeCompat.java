package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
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
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection EvilCraft (evilcraft) recipe adapter (zero compile-time dependency).
 * Supports Blood Infuser (item + blood fluid -> item) and Environmental Accumulator (item -> item).
 */
public final class EvilCraftRecipeCompat {

    public static final String MOD_ID = "evilcraft";

    private EvilCraftRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    // ==================== Blood Infuser (Item + Blood Fluid -> Item) ====================

    public static Optional<MachineDynamicMatch> matchBloodInfuser(
            Level level,
            ItemStackHandler inputItems,
            @Nullable FluidTank fluidTank1,
            @Nullable FluidTank fluidTank2,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "evilcraft:blood_infuser")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient reqItem = unwrapOptionalIngredient(invokeNoArg(recipe, "getInputIngredient"));
                FluidStack reqFluid = unwrapOptionalFluid(invokeNoArg(recipe, "getInputFluid"));
                ItemStack out = extractOutputItem(level, recipe);
                if (out.isEmpty() || (reqItem == null && reqFluid.isEmpty())) {
                    continue;
                }
                if (!matchesWhitelist(out)) {
                    continue;
                }

                int[] consumed = null;
                int itemMaxBatch = maxParallel;
                if (reqItem != null && !reqItem.isEmpty()) {
                    consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(reqItem), List.of(1));
                    if (consumed == null) continue;
                    itemMaxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                }

                FluidTank matchedTank = null;
                int fluidNeed = 0;
                int fluidMaxBatch = maxParallel;
                if (!reqFluid.isEmpty()) {
                    fluidNeed = Math.max(1, reqFluid.getAmount());
                    matchedTank = findMatchingFluidTank(reqFluid, fluidTank1, fluidTank2);
                    if (matchedTank == null) continue;
                    fluidMaxBatch = matchedTank.getFluidAmount() / fluidNeed;
                }

                int maxBatch = Math.min(itemMaxBatch, fluidMaxBatch);
                if (maxBatch <= 0) continue;

                int duration = Math.min(200, Math.max(20, extractInt(invokeNoArg(recipe, "getDuration"), 100) / 5));
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final int[] finalConsumed = consumed;
                        final FluidTank finalTank = matchedTank;
                        final int finalFluidNeed = fluidNeed;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(1600.0, duration, finalBatch, () -> {
                            if (finalConsumed != null) {
                                MachineDynamicMatch.extractAll(inputItems, finalConsumed, finalBatch);
                            }
                            if (finalTank != null && finalFluidNeed > 0) {
                                finalTank.drain(finalFluidNeed * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                            }
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== Environmental Accumulator (Item -> Item) ====================

    public static Optional<MachineDynamicMatch> matchEnvironmentalAccumulator(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "evilcraft:environmental_accumulator")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = invokeNoArg(recipe, "getInputIngredient");
                if (!(inObj instanceof Ingredient inIng) || inIng.isEmpty()) continue;
                ItemStack out = extractOutputItem(level, recipe);
                if (out.isEmpty() || !matchesWhitelist(out)) continue;

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(inIng), List.of(1));
                if (consumed == null) continue;
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                int duration = Math.min(200, Math.max(20, extractInt(invokeNoArg(recipe, "getDuration"), 100) / 4));
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final ItemStack outCopy = out.copy();
                        return Optional.of(new MachineDynamicMatch(2400.0, duration, finalBatch, () -> {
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

    public static List<SakuraJeiRecipe> collectBloodInfuserJeiRecipes(Level level) {
        if (!isLoaded()) return List.of();
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.EVILCRAFT_BLOOD_INFUSER);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "evilcraft:blood_infuser")) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient reqItem = unwrapOptionalIngredient(invokeNoArg(recipe, "getInputIngredient"));
                FluidStack reqFluid = unwrapOptionalFluid(invokeNoArg(recipe, "getInputFluid"));
                ItemStack out = extractOutputItem(level, recipe);
                if (out.isEmpty() || (reqItem == null && reqFluid.isEmpty())) continue;
                List<SizedIngredient> inputs = (reqItem != null && !reqItem.isEmpty())
                        ? List.of(new SizedIngredient(reqItem, 1))
                        : List.of();
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                        fn, Optional.empty(), inputs,
                        reqFluid.isEmpty() ? Optional.empty() : Optional.of(net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient.of(reqFluid)),
                        List.of(out), Optional.empty(),
                        1600.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    public static List<SakuraJeiRecipe> collectEnvironmentalAccumulatorJeiRecipes(Level level) {
        if (!isLoaded()) return List.of();
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.EVILCRAFT_ENVIRONMENTAL_ACCUMULATOR);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "evilcraft:environmental_accumulator")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = invokeNoArg(recipe, "getInputIngredient");
                if (!(inObj instanceof Ingredient inIng) || inIng.isEmpty()) continue;
                ItemStack out = extractOutputItem(level, recipe);
                if (out.isEmpty()) continue;
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING,
                        fn, Optional.empty(), List.of(new SizedIngredient(inIng, 1)),
                        Optional.empty(), List.of(out), Optional.empty(),
                        2400.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    // ==================== Helpers ====================

    @Nullable
    private static Ingredient unwrapOptionalIngredient(@Nullable Object o) {
        if (o instanceof Optional<?> opt) {
            o = opt.orElse(null);
        }
        return o instanceof Ingredient ing && !ing.isEmpty() ? ing : null;
    }

    private static FluidStack unwrapOptionalFluid(@Nullable Object o) {
        if (o instanceof Optional<?> opt) {
            o = opt.orElse(null);
        }
        return o instanceof FluidStack fs && !fs.isEmpty() ? fs.copy() : FluidStack.EMPTY;
    }

    private static ItemStack extractOutputItem(Level level, Recipe<?> recipe) {
        Object first = invokeNoArg(recipe, "getOutputItemFirst");
        if (first instanceof ItemStack is && !is.isEmpty()) {
            return is.copy();
        }
        ItemStack res = recipe.getResultItem(level.registryAccess());
        return res != null && !res.isEmpty() ? res.copy() : ItemStack.EMPTY;
    }

    @Nullable
    private static FluidTank findMatchingFluidTank(FluidStack req, @Nullable FluidTank t1, @Nullable FluidTank t2) {
        int need = Math.max(1, req.getAmount());
        if (t1 != null && t1.getFluidAmount() >= need && FluidStack.isSameFluidSameComponents(t1.getFluid(), req)) {
            return t1;
        }
        if (t2 != null && t2.getFluidAmount() >= need && FluidStack.isSameFluidSameComponents(t2.getFluid(), req)) {
            return t2;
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
    private static Object invokeNoArg(@Nullable Object target, String methodName) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
