package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Reflection-isolated generic adapter for the 7 AE2 addon mods:
 * - extendedae: circuit_cutter, crystal_assembler
 * - extendedae_plus: circuit_cutter_plus / super_circuit_cutter, crystal_assembler_plus / super_crystal_assembler
 * - advanced_ae: reaction
 * - neoecoae: integrated_working_station (Small Workstation ONLY)
 * - neoecoprototype: processor_assembler, dissociation
 * - ae2cs: circuit_etcher, crystal_aggregator, crystal_infuser, crystal_pulverizer,
 *          entropy_variation_reaction_chamber, pulse_centrifuge
 * - appgen: synthesizing (Genesis Synthesizer)
 */
public final class Ae2AddonsRecipeCompat {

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
        List<Recipe<?>> recipes = new ArrayList<>();
        for (String idStr : candidateRecipeTypeIds) {
            recipes.addAll(getRecipesOfType(level, ResourceLocation.parse(idStr)));
        }

        for (Recipe<?> recipe : recipes) {
            try {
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
                        double energy = extractEnergy(recipe, 2000.0);
                        int time = extractTime(recipe, 60);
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
        // 1. Multi-input list getters
        for (String method : List.of("getInputs", "getItemInputs", "getInputItems", "inputs", "inputItems")) {
            Object raw = invokeRaw(recipe, method);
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
        for (String method : List.of("getInput", "input", "getIngredient")) {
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
        // Glodium IngredientStack$Item or custom wrapper (getIngredient() + getAmount()/count())
        Object innerIng = invokeRaw(elem, "getIngredient");
        if (innerIng == null) innerIng = invokeRaw(elem, "ingredient");
        if (innerIng instanceof Ingredient ing && !ing.isEmpty()) {
            int amt = 1;
            Object amtObj = invokeRaw(elem, "getAmount");
            if (amtObj == null) amtObj = invokeRaw(elem, "amount");
            if (amtObj == null) amtObj = invokeRaw(elem, "count");
            if (amtObj instanceof Number n && n.intValue() > 0) {
                amt = n.intValue();
            }
            ings.add(ing);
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
                Object ok = invokeWithArg(glodiumFluidStack, "checkType", stack);
                if (ok instanceof Boolean b) {
                    return b;
                }
                Object ing = invokeRaw(glodiumFluidStack, "getIngredient");
                if (ing != null) {
                    Object test = invokeWithArg(ing, "test", stack);
                    if (test instanceof Boolean b) {
                        return b;
                    }
                }
            }
            return false;
        }
    }

    private static Optional<FluidReq> extractFluidInput(Recipe<?> recipe) {
        for (String method : List.of("getFluid", "getFluidInput", "getInputFluid", "fluidInput", "inputFluid")) {
            Object raw = invokeRaw(recipe, method);
            Optional<FluidReq> parsed = parseFluidReq(raw);
            if (parsed.isPresent()) {
                return parsed;
            }
        }
        return Optional.empty();
    }

    private static Optional<FluidReq> parseFluidReq(Object raw) {
        if (raw == null) {
            return Optional.empty();
        }
        if (raw instanceof Optional<?> opt) {
            return opt.isPresent() ? parseFluidReq(opt.get()) : Optional.empty();
        }
        if (raw instanceof SizedFluidIngredient sfi) {
            return sfi.amount() > 0 ? Optional.of(new FluidReq(sfi.amount(), sfi, null, null)) : Optional.empty();
        }
        if (raw instanceof FluidStack fs) {
            return !fs.isEmpty() ? Optional.of(new FluidReq(fs.getAmount(), null, fs, null)) : Optional.empty();
        }
        // Glodium IngredientStack$Fluid
        Object isEmpty = invokeRaw(raw, "isEmpty");
        if (isEmpty instanceof Boolean b && b) {
            return Optional.empty();
        }
        Object amtObj = invokeRaw(raw, "getAmount");
        if (amtObj instanceof Number n && n.intValue() > 0) {
            return Optional.of(new FluidReq(n.intValue(), null, null, raw));
        }
        return Optional.empty();
    }

    // ==================== Output Extraction ====================

    private static List<ItemStack> extractItemOutputs(Recipe<?> recipe, Level level) {
        List<ItemStack> out = new ArrayList<>();

        // Multi-output list (e.g. CrystalInfuserRecipe#results, DissociationRecipe#products)
        for (String method : List.of("results", "getResults", "getOutputs", "products", "getProducts")) {
            Object raw = invokeRaw(recipe, method);
            if (raw instanceof Collection<?> col) {
                for (Object elem : col) {
                    if (elem instanceof ItemStack st && !st.isEmpty()) {
                        out.add(st.copy());
                    } else if (elem != null) {
                        Object stObj = invokeRaw(elem, "getStack");
                        if (stObj == null) stObj = invokeRaw(elem, "stack");
                        if (stObj == null) stObj = invokeRaw(elem, "item");
                        if (stObj instanceof ItemStack st && !st.isEmpty()) {
                            out.add(st.copy());
                        }
                    }
                }
                if (!out.isEmpty()) {
                    return out;
                }
            }
        }

        // Single ItemStack getters
        for (String method : List.of("getResultItem", "getOutput", "getItemOutput", "result", "itemOutput")) {
            Object raw = invokeRaw(recipe, method);
            if (raw instanceof ItemStack st && !st.isEmpty()) {
                out.add(st.copy());
                return out;
            }
        }

        ItemStack vanillaRes = recipe.getResultItem(level.registryAccess());
        if (vanillaRes != null && !vanillaRes.isEmpty()) {
            out.add(vanillaRes.copy());
        }
        return out;
    }

    private static Optional<FluidStack> extractFluidOutput(Recipe<?> recipe) {
        for (String method : List.of("getResultFluid", "getFluidOutput", "fluidOutput")) {
            Object raw = invokeRaw(recipe, method);
            if (raw instanceof FluidStack fs && !fs.isEmpty()) {
                return Optional.of(fs.copy());
            }
            if (raw instanceof Optional<?> opt && opt.isPresent() && opt.get() instanceof FluidStack fs && !fs.isEmpty()) {
                return Optional.of(fs.copy());
            }
        }
        // Check GenericStack output (AdvancedAE / AppGen)
        Object gs = readFieldRaw(recipe, "output");
        if (gs != null && gs.getClass().getSimpleName().equals("GenericStack")) {
            Object what = invokeRaw(gs, "what");
            Object amtObj = invokeRaw(gs, "amount");
            if (what != null && amtObj instanceof Number n && n.intValue() > 0) {
                Object fluidObj = invokeRaw(what, "getFluid");
                if (fluidObj instanceof Fluid fl) {
                    return Optional.of(new FluidStack(fl, n.intValue()));
                }
            }
        }
        return Optional.empty();
    }

    // ==================== Energy, Time & Reflection Helpers ====================

    private static double extractEnergy(Recipe<?> recipe, double fallback) {
        for (String m : List.of("getEnergy", "energy", "energyCost", "getEnergyCost", "power")) {
            Object v = invokeRaw(recipe, m);
            if (v instanceof Number n && n.doubleValue() > 0) {
                return Math.max(400.0, n.doubleValue());
            }
        }
        return fallback;
    }

    private static int extractTime(Recipe<?> recipe, int fallback) {
        for (String m : List.of("getTime", "time", "ticks", "getTicks", "getDuration")) {
            Object v = invokeRaw(recipe, m);
            if (v instanceof Number n && n.intValue() > 0) {
                return n.intValue();
            }
        }
        return fallback;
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

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<Recipe<?>> getRecipesOfType(Level level, ResourceLocation typeId) {
        RecipeType type = BuiltInRegistries.RECIPE_TYPE.get(typeId);
        if (type == null) {
            return List.of();
        }
        List<RecipeHolder<?>> holders = level.getRecipeManager().getAllRecipesFor(type);
        List<Recipe<?>> result = new ArrayList<>(holders.size());
        for (RecipeHolder<?> holder : holders) {
            result.add(holder.value());
        }
        return result;
    }
}
