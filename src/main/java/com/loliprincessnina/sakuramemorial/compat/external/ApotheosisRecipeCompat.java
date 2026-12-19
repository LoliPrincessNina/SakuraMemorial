package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection Apotheosis (apotheosis / apothic_enchanting) recipe adapter (zero compile-time dependency).
 * Supports Salvaging Table (Disintegrator) and Enchantment Infusion (Dreamweaver).
 */
public final class ApotheosisRecipeCompat {

    public static final String MOD_ID = "apotheosis";
    public static final String ENCHANTING_MOD_ID = "apothic_enchanting";

    private ApotheosisRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    private static boolean isEnchantingLoaded() {
        return isLoaded() || ModList.get().isLoaded(ENCHANTING_MOD_ID);
    }

    // ==================== Salvaging Table ====================

    public static Optional<MachineDynamicMatch> matchSalvaging(
            Level level, ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "apotheosis:salvaging")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = invokeNoArg(recipe, "getInput");
                if (!(inObj instanceof Ingredient inIng) || inIng.isEmpty()) continue;
                List<ItemStack> outputs = extractSalvagingOutputs(recipe);
                if (outputs.isEmpty() || !matchesWhitelistAny(outputs)) continue;

                int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(inIng), List.of(1));
                if (consumed == null) continue;
                int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(outputs, b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int finalBatch = b;
                        final List<ItemStack> outsCopy = copyList(outputs);
                        return Optional.of(new MachineDynamicMatch(1200.0, 40, finalBatch, () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(outsCopy, finalBatch), Optional.empty());
                        }));
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    private static List<RecipeHolder<?>> collectInfusionHolders(Level level) {
        List<RecipeHolder<?>> out = new ArrayList<>();
        java.util.Set<ResourceLocation> seen = new java.util.HashSet<>();
        boolean foundRegisteredType = false;
        for (String typeId : List.of(
                "apothic_enchanting:infusion",
                "apothic_enchanting:enchanting",
                "apothic_enchanting:keep_nbt_infusion",
                "apotheosis:infusion",
                "apotheosis:enchanting")) {
            ResourceLocation rl = ResourceLocation.tryParse(typeId);
            if (rl != null && BuiltInRegistries.RECIPE_TYPE.containsKey(rl)) {
                foundRegisteredType = true;
            }
            for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId)) {
                if (seen.add(holder.id())) {
                    out.add(holder);
                }
            }
        }
        // Fallback scan across RecipeManager when no known infusion RecipeType ID is registered
        if (!foundRegisteredType) {
            for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
                if (seen.contains(holder.id())) {
                    continue;
                }
                Recipe<?> r = holder.value();
                if (isInfusionRecipeClass(r.getClass())) {
                    seen.add(holder.id());
                    out.add(holder);
                }
            }
        }
        return out;
    }

    private static boolean isInfusionRecipeClass(Class<?> cls) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            String name = cur.getName();
            if ((name.contains("apothic_enchanting") || name.contains("apotheosis"))
                    && (name.endsWith("InfusionRecipe") || name.endsWith("EnchantingRecipe"))) {
                return true;
            }
            cur = cur.getSuperclass();
        }
        return false;
    }

    // ==================== Enchantment Infusion (Dreamweaver) ====================

    public static Optional<MachineDynamicMatch> matchInfusion(
            Level level,
            ItemStackHandler inputItems,
            @Nullable FluidTank fluidIn1,
            @Nullable FluidTank fluidIn2,
            @Nullable DistinctGenericKeyInv keyIn,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!isEnchantingLoaded()) {
            return Optional.empty();
        }
        for (RecipeHolder<?> holder : collectInfusionHolders(level)) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient inIng = extractInfusionInput(recipe);
                if (inIng == null || inIng.isEmpty()) continue;

                boolean isCharmInfusion = recipe.getClass().getName().endsWith("CharmInfusionRecipe");
                for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                    ItemStack slotStack = inputItems.getStackInSlot(slot);
                    if (slotStack.isEmpty() || !inIng.test(slotStack)) {
                        continue;
                    }
                    // Prevent infinite re-infusion of already-unbreakable charms
                    if (isCharmInfusion && slotStack.has(net.minecraft.core.component.DataComponents.UNBREAKABLE)) {
                        continue;
                    }

                    // Completely ignore Eterna, Quanta, Arcana, level, clues, and bookshelf requirements;
                    // only validate input item and energy consumption.
                    ItemStack out = assembleInfusionOutput(recipe, slotStack, 100.0f, 100.0f, 100.0f, level);
                    if (out.isEmpty() || !matchesWhitelistAny(List.of(out))) {
                        continue;
                    }

                    int maxBatch = Math.min(slotStack.getCount(), maxParallel);
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
                        if (sink.canFit(scaled, Optional.empty())) {
                            final int finalSlot = slot;
                            final int finalBatch = b;
                            final ItemStack outCopy = out.copy();
                            return Optional.of(new MachineDynamicMatch(3200.0, 60, finalBatch, () -> {
                                inputItems.extractItem(finalSlot, finalBatch, false);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                            }));
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return Optional.empty();
    }

    // ==================== JEI Collection ====================

    public static List<SakuraJeiRecipe> collectSalvagingJeiRecipes(Level level) {
        if (!isLoaded()) return List.of();
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.APOTHEOSIS_SALVAGING);
        for (RecipeHolder<?> holder : GlobalRecipeSortCache.getSortedExternalRecipes(level, "apotheosis:salvaging")) {
            Recipe<?> recipe = holder.value();
            try {
                Object inObj = invokeNoArg(recipe, "getInput");
                if (!(inObj instanceof Ingredient inIng) || inIng.isEmpty()) continue;
                List<ItemStack> outputs = extractSalvagingOutputs(recipe);
                if (outputs.isEmpty()) continue;
                results.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING,
                        fn, Optional.empty(), List.of(new SizedIngredient(inIng, 1)),
                        Optional.empty(), outputs, Optional.empty(),
                        1200.0, 40, null, null
                ).withRecipeId(holder.id()));
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    public static List<SakuraJeiRecipe> collectInfusionJeiRecipes(Level level) {
        if (!isEnchantingLoaded()) return List.of();
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.APOTHEOSIS_INFUSION);
        for (RecipeHolder<?> holder : collectInfusionHolders(level)) {
            Recipe<?> recipe = holder.value();
            try {
                Ingredient inIng = extractInfusionInput(recipe);
                ItemStack out = extractInfusionOutput(recipe, level);
                if (inIng == null || inIng.isEmpty() || out == null || out.isEmpty()) continue;
                SakuraJeiRecipe jeiRecipe = new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                        fn, Optional.empty(), List.of(new SizedIngredient(inIng, 1)),
                        Optional.empty(), List.of(out.copy()), Optional.empty(),
                        3200.0, 60, null, null
                ).withRecipeId(holder.id());
                results.add(jeiRecipe);
            } catch (Throwable ignored) {
            }
        }
        return results;
    }

    // ==================== Helpers ====================

    private static List<ItemStack> extractSalvagingOutputs(Recipe<?> recipe) {
        List<ItemStack> outs = new ArrayList<>();
        Object raw = invokeNoArg(recipe, "getOutputs");
        if (raw instanceof List<?> list) {
            for (Object od : list) {
                if (od == null) continue;
                Object st = invokeNoArg(od, "stack");
                if (st instanceof ItemStack is && !is.isEmpty()) {
                    int min = 1;
                    Object minObj = invokeNoArg(od, "min");
                    if (minObj instanceof Number n) min = Math.max(1, n.intValue());
                    outs.add(is.copyWithCount(min));
                }
            }
        }
        return outs;
    }

    @Nullable
    private static Ingredient extractInfusionInput(Recipe<?> recipe) {
        for (String m : List.of("getInput", "input", "getIngredient", "ingredient")) {
            Object o = invokeNoArg(recipe, m);
            if (o instanceof Ingredient ing && !ing.isEmpty()) {
                return ing;
            }
        }
        for (String f : List.of("input", "ingredient")) {
            Object fieldIn = readField(recipe, f);
            if (fieldIn instanceof Ingredient ing && !ing.isEmpty()) {
                return ing;
            }
        }
        if (!recipe.getIngredients().isEmpty() && !recipe.getIngredients().get(0).isEmpty()) {
            return recipe.getIngredients().get(0);
        }
        return null;
    }

    private static ItemStack extractInfusionOutput(Recipe<?> recipe, Level level) {
        for (String m : List.of("getOutput", "output", "getResult", "result")) {
            Object o = invokeNoArg(recipe, m);
            if (o instanceof ItemStack st && !st.isEmpty()) {
                return st.copy();
            }
        }
        for (String f : List.of("output", "result")) {
            Object o = readField(recipe, f);
            if (o instanceof ItemStack st && !st.isEmpty()) {
                return st.copy();
            }
        }
        try {
            ItemStack st = recipe.getResultItem(level.registryAccess());
            if (st != null && !st.isEmpty()) {
                return st.copy();
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack assembleInfusionOutput(
            Recipe<?> recipe, ItemStack input, float eterna, float quanta, float arcana, Level level
    ) {
        try {
            Method m = recipe.getClass().getMethod("assemble", ItemStack.class, float.class, float.class, float.class);
            m.setAccessible(true);
            Object res = m.invoke(recipe, input.copyWithCount(1), eterna, quanta, arcana);
            if (res instanceof ItemStack st && !st.isEmpty()) {
                return st.copy();
            }
        } catch (Throwable ignored) {
        }
        return extractInfusionOutput(recipe, level);
    }

    private static boolean matchesWhitelistAny(List<ItemStack> outs) {
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target == null || target.isEmpty()) return true;
        for (ItemStack s : outs) {
            if (!s.isEmpty() && GlobalRecipeSortCache.matchesWhitelistTarget(s, target)) return true;
        }
        return false;
    }

    private static List<ItemStack> copyList(List<ItemStack> list) {
        List<ItemStack> res = new ArrayList<>(list.size());
        for (ItemStack s : list) res.add(s.copy());
        return res;
    }

    @Nullable
    private static Object readField(@Nullable Object target, String fieldName) {
        if (target == null) return null;
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    @Nullable
    private static Object invokeNoArg(@Nullable Object target, String methodName) {
        if (target == null) return null;
        try {
            Method m = target.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (NoSuchMethodException e) {
            Class<?> cls = target.getClass();
            while (cls != null && cls != Object.class) {
                try {
                    Method m = cls.getDeclaredMethod(methodName);
                    m.setAccessible(true);
                    return m.invoke(target);
                } catch (NoSuchMethodException ex) {
                    cls = cls.getSuperclass();
                } catch (Throwable ignored) {
                    return null;
                }
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }
}
