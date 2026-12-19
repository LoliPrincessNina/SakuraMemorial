package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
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

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Isolated soft-dependency adapter for ExtendedAE's {@code extendedae:crystal_fixer} recipes.
 * MUST ONLY be called via {@link SoftModRecipeBridge} when ModList.get().isLoaded("extendedae").
 *
 * Conversion rule: input (1x) + fuel (fuelCount x) => output (1x),
 * where {@code fuelCount = Math.max(1, (int) Math.ceil((10000 - chance) / 50.0))}.
 * Displayed directly in Sakura Refluentor's own JEI category (NOT as a catalyst on ExtendedAE's category).
 */
public final class ExtendedAeCompat {

    private static final ResourceLocation TYPE_CRYSTAL_FIXER =
            ResourceLocation.fromNamespaceAndPath("extendedae", "crystal_fixer");

    private ExtendedAeCompat() {
    }

    private record CrystalFixerEntry(Item inputItem, Ingredient fuel, int fuelCount, Item outputItem) {
    }

    public static Optional<MachineDynamicMatch> matchCrystalFixer(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (CrystalFixerEntry entry : collectEntries(level)) {
            List<Ingredient> ings = List.of(Ingredient.of(entry.inputItem()), entry.fuel());
            List<Integer> counts = List.of(1, entry.fuelCount());
            int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, counts);
            if (consumed == null) {
                continue;
            }
            ItemStack singleOut = new ItemStack(entry.outputItem(), 1);
            int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                if (sink.canFit(scaled, Optional.empty())) {
                    final int finalBatch = b;
                    return Optional.of(new MachineDynamicMatch(
                            4000.0,
                            80,
                            finalBatch,
                            () -> {
                                MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(singleOut), finalBatch), Optional.empty());
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectJeiRecipes(Level level) {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient module = com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.ingredientOf(com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups.EXTENDEDAE_CRYSTAL_FIXER);
        for (CrystalFixerEntry entry : collectEntries(level)) {
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_REFLUENTOR,
                    SakuraMachineMode.CRYSTAL_FIXER,
                    module,
                    Optional.empty(),
                    List.of(
                            SizedIngredient.of(entry.inputItem(), 1),
                            new SizedIngredient(entry.fuel(), entry.fuelCount())
                    ),
                    Optional.empty(),
                    List.of(new ItemStack(entry.outputItem(), 1)),
                    Optional.empty(),
                    4000.0,
                    80,
                    null,
                    null
            ));
        }
        return results;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<CrystalFixerEntry> collectEntries(Level level) {
        RecipeType type = BuiltInRegistries.RECIPE_TYPE.get(TYPE_CRYSTAL_FIXER);
        if (type == null) {
            return List.of();
        }
        List<CrystalFixerEntry> list = new ArrayList<>();
        List<RecipeHolder<?>> holders = level.getRecipeManager().getAllRecipesFor(type);
        for (RecipeHolder<?> holder : holders) {
            Recipe<?> recipe = holder.value();
            Object inObj = invokeRaw(recipe, "getInput");
            Object outObj = invokeRaw(recipe, "getOutput");
            Object fuelObj = invokeRaw(recipe, "getFuel");
            Object chanceObj = invokeRaw(recipe, "getChance");

            if (!(inObj instanceof Block inBlock) || !(outObj instanceof Block outBlock) || fuelObj == null) {
                continue;
            }
            Item inItem = inBlock.asItem();
            Item outItem = outBlock.asItem();
            if (inItem == Items.AIR || outItem == Items.AIR) {
                continue;
            }
            Object fuelIngObj = invokeRaw(fuelObj, "getIngredient");
            if (!(fuelIngObj instanceof Ingredient fuelIng) || fuelIng.isEmpty()) {
                continue;
            }
            // CrystalFixerRecipe#getChance() returns rawChance / 10000.0 (e.g. 0.8 for 8000)
            int rawChance = 10000;
            if (chanceObj instanceof Number n) {
                double d = n.doubleValue();
                rawChance = d <= 1.0 ? (int) Math.round(d * 10000.0) : (int) Math.round(d);
            }
            rawChance = Math.max(0, Math.min(10000, rawChance));
            int fuelCount = Math.max(1, (int) Math.ceil((10000 - rawChance) / 50.0));
            list.add(new CrystalFixerEntry(inItem, fuelIng, fuelCount, outItem));
        }
        return list;
    }

    @Nullable
    private static Object invokeRaw(@Nullable Object target, String methodName) {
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
