package com.loliprincessnina.sakuramemorial.compat.external;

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
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Isolated soft-dependency adapter for ae2_gvt (Gravity World Interaction Module).
 * MUST ONLY be called via {@link SoftModRecipeBridge} when ModList.get().isLoaded("ae2_gvt").
 *
 * Sakura Refluentor + Gravity World Interaction Module:
 * 1. ae2:singularity -> ae2_gvt:anti_singularity
 * 2. ae2_gvt:black_hole -> ae2_gvt:chaos_matter (1:1)
 * 3. ae2_gvt:white_hole -> ae2_gvt:chaos_matter (1:1)
 * 4. ae2_gvt:paradox_crystal_seed + ae2:fluix_block -> ae2_gvt:almost_flawless_budding_paradox
 */
public final class Ae2GvtCompat {

    private static final ResourceLocation SINGULARITY_ID = ResourceLocation.parse("ae2:singularity");
    private static final ResourceLocation ANTI_SINGULARITY_ID = ResourceLocation.parse("ae2_gvt:anti_singularity");
    private static final ResourceLocation BLACK_HOLE_ID = ResourceLocation.parse("ae2_gvt:black_hole");
    private static final ResourceLocation WHITE_HOLE_ID = ResourceLocation.parse("ae2_gvt:white_hole");
    private static final ResourceLocation CHAOS_MATTER_ID = ResourceLocation.parse("ae2_gvt:chaos_matter");
    private static final ResourceLocation PARADOX_CRYSTAL_SEED_ID = ResourceLocation.parse("ae2_gvt:paradox_crystal_seed");
    private static final ResourceLocation FLUIX_BLOCK_ID = ResourceLocation.parse("ae2:fluix_block");
    private static final ResourceLocation ALMOST_FLAWLESS_BUDDING_PARADOX_ID =
            ResourceLocation.parse("ae2_gvt:almost_flawless_budding_paradox");

    private Ae2GvtCompat() {
    }

    public static Optional<MachineDynamicMatch> matchGravity(
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        // 1. Singularity -> Anti-Singularity
        Optional<MachineDynamicMatch> match = tryMatchSimple(
                inputItems, maxParallel, sink,
                List.of(SINGULARITY_ID), ANTI_SINGULARITY_ID, 8000.0, 100
        );
        if (match.isPresent()) {
            return match;
        }
        // 2a. Black Hole -> Chaos Matter (1:1)
        match = tryMatchSimple(
                inputItems, maxParallel, sink,
                List.of(BLACK_HOLE_ID), CHAOS_MATTER_ID, 8000.0, 100
        );
        if (match.isPresent()) {
            return match;
        }
        // 2b. White Hole -> Chaos Matter (1:1)
        match = tryMatchSimple(
                inputItems, maxParallel, sink,
                List.of(WHITE_HOLE_ID), CHAOS_MATTER_ID, 8000.0, 100
        );
        if (match.isPresent()) {
            return match;
        }
        // 3. Paradox Crystal Seed + Fluix Block -> Almost Flawless Budding Paradox Crystal
        return tryMatchSimple(
                inputItems, maxParallel, sink,
                List.of(PARADOX_CRYSTAL_SEED_ID, FLUIX_BLOCK_ID), ALMOST_FLAWLESS_BUDDING_PARADOX_ID, 8000.0, 100
        );
    }

    private static Optional<MachineDynamicMatch> tryMatchSimple(
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink,
            List<ResourceLocation> inputIds,
            ResourceLocation outputId,
            double energy,
            int duration
    ) {
        Item outItem = BuiltInRegistries.ITEM.get(outputId);
        if (outItem == Items.AIR) {
            return Optional.empty();
        }
        List<Ingredient> ings = new ArrayList<>(inputIds.size());
        List<Integer> counts = new ArrayList<>(inputIds.size());
        for (ResourceLocation inId : inputIds) {
            Item inItem = BuiltInRegistries.ITEM.get(inId);
            if (inItem == Items.AIR) {
                return Optional.empty();
            }
            ings.add(Ingredient.of(inItem));
            counts.add(1);
        }
        int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, counts);
        if (consumed == null) {
            return Optional.empty();
        }
        ItemStack singleOut = new ItemStack(outItem, 1);
        int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
            if (sink.canFit(scaled, Optional.empty())) {
                final int finalBatch = b;
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        duration,
                        finalBatch,
                        () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(singleOut), finalBatch), Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectJeiRecipes() {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.AE2_GVT_GRAVITY);

        addJeiRecipe(results, fn, List.of(SINGULARITY_ID), ANTI_SINGULARITY_ID, 8000.0, 100);
        addJeiRecipe(results, fn, List.of(BLACK_HOLE_ID), CHAOS_MATTER_ID, 8000.0, 100);
        addJeiRecipe(results, fn, List.of(WHITE_HOLE_ID), CHAOS_MATTER_ID, 8000.0, 100);
        addJeiRecipe(results, fn, List.of(PARADOX_CRYSTAL_SEED_ID, FLUIX_BLOCK_ID), ALMOST_FLAWLESS_BUDDING_PARADOX_ID, 8000.0, 100);

        return results;
    }

    private static void addJeiRecipe(
            List<SakuraJeiRecipe> results,
            Ingredient fn,
            List<ResourceLocation> inputIds,
            ResourceLocation outputId,
            double energy,
            int duration
    ) {
        Item outItem = BuiltInRegistries.ITEM.get(outputId);
        if (outItem == Items.AIR) {
            return;
        }
        List<SizedIngredient> inputs = new ArrayList<>(inputIds.size());
        for (ResourceLocation inId : inputIds) {
            Item inItem = BuiltInRegistries.ITEM.get(inId);
            if (inItem == Items.AIR) {
                return;
            }
            inputs.add(SizedIngredient.of(inItem, 1));
        }
        results.add(new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_REFLUENTOR,
                SakuraMachineMode.GRAVITY_TRANSFORM,
                fn,
                Optional.empty(),
                inputs,
                Optional.empty(),
                List.of(new ItemStack(outItem, 1)),
                Optional.empty(),
                energy,
                duration,
                null,
                null
        ));
    }
}
