package com.sakurarina.sakuramemorial.compat.external;

import com.sakurarina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch;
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
 * 1. 2× ae2:singularity + 2× ae2_gvt:paradox_dust + 1× ae2_gvt:anti_singularity -> 2× ae2_gvt:paradox_quantum_entangled_singularity
 * 2. ae2:singularity -> ae2_gvt:anti_singularity
 * 3. ae2_gvt:black_hole -> ae2_gvt:chaos_matter (1:1)
 * 4. ae2_gvt:white_hole -> ae2_gvt:chaos_matter (1:1)
 * 5. ae2_gvt:paradox_crystal_seed + ae2:fluix_block -> ae2_gvt:almost_flawless_budding_paradox
 */
public final class Ae2GvtCompat {

    private static final ResourceLocation SINGULARITY_ID = ResourceLocation.parse("ae2:singularity");
    private static final ResourceLocation ANTI_SINGULARITY_ID = ResourceLocation.parse("ae2_gvt:anti_singularity");
    private static final ResourceLocation PARADOX_DUST_ID = ResourceLocation.parse("ae2_gvt:paradox_dust");
    private static final ResourceLocation PARADOX_QUANTUM_ENTANGLED_SINGULARITY_ID =
            ResourceLocation.parse("ae2_gvt:paradox_quantum_entangled_singularity");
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
        // 1. 2× Singularity + 2× Paradox Dust + 1× Anti-Singularity -> 2× Paradox Quantum Entangled Singularity
        // (Checked before single-Singularity -> Anti-Singularity so the 3-ingredient recipe isn't shadowed.)
        Optional<MachineDynamicMatch> match = tryMatch(
                inputItems, maxParallel, sink,
                List.of(SINGULARITY_ID, PARADOX_DUST_ID, ANTI_SINGULARITY_ID),
                List.of(2, 2, 1),
                PARADOX_QUANTUM_ENTANGLED_SINGULARITY_ID, 2,
                8000.0, 100
        );
        if (match.isPresent()) {
            return match;
        }
        // 2. Singularity -> Anti-Singularity
        match = tryMatch(
                inputItems, maxParallel, sink,
                List.of(SINGULARITY_ID), List.of(1),
                ANTI_SINGULARITY_ID, 1, 8000.0, 100
        );
        if (match.isPresent()) {
            return match;
        }
        // 3a. Black Hole -> Chaos Matter (1:1)
        match = tryMatch(
                inputItems, maxParallel, sink,
                List.of(BLACK_HOLE_ID), List.of(1),
                CHAOS_MATTER_ID, 1, 8000.0, 100
        );
        if (match.isPresent()) {
            return match;
        }
        // 3b. White Hole -> Chaos Matter (1:1)
        match = tryMatch(
                inputItems, maxParallel, sink,
                List.of(WHITE_HOLE_ID), List.of(1),
                CHAOS_MATTER_ID, 1, 8000.0, 100
        );
        if (match.isPresent()) {
            return match;
        }
        // 4. Paradox Crystal Seed + Fluix Block -> Almost Flawless Budding Paradox Crystal
        return tryMatch(
                inputItems, maxParallel, sink,
                List.of(PARADOX_CRYSTAL_SEED_ID, FLUIX_BLOCK_ID), List.of(1, 1),
                ALMOST_FLAWLESS_BUDDING_PARADOX_ID, 1, 8000.0, 100
        );
    }

    private static Optional<MachineDynamicMatch> tryMatch(
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink,
            List<ResourceLocation> inputIds,
            List<Integer> inputCounts,
            ResourceLocation outputId,
            int outputCount,
            double energy,
            int duration
    ) {
        Item outItem = BuiltInRegistries.ITEM.get(outputId);
        if (outItem == Items.AIR) {
            return Optional.empty();
        }
        List<Ingredient> ings = new ArrayList<>(inputIds.size());
        for (ResourceLocation inId : inputIds) {
            Item inItem = BuiltInRegistries.ITEM.get(inId);
            if (inItem == Items.AIR) {
                return Optional.empty();
            }
            ings.add(Ingredient.of(inItem));
        }
        int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, ings, inputCounts);
        if (consumed == null) {
            return Optional.empty();
        }
        ItemStack singleOut = new ItemStack(outItem, outputCount);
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

        addJeiRecipe(results, fn,
                List.of(SINGULARITY_ID, PARADOX_DUST_ID, ANTI_SINGULARITY_ID), List.of(2, 2, 1),
                PARADOX_QUANTUM_ENTANGLED_SINGULARITY_ID, 2, 8000.0, 100);
        addJeiRecipe(results, fn, List.of(SINGULARITY_ID), List.of(1), ANTI_SINGULARITY_ID, 1, 8000.0, 100);
        addJeiRecipe(results, fn, List.of(BLACK_HOLE_ID), List.of(1), CHAOS_MATTER_ID, 1, 8000.0, 100);
        addJeiRecipe(results, fn, List.of(WHITE_HOLE_ID), List.of(1), CHAOS_MATTER_ID, 1, 8000.0, 100);
        addJeiRecipe(results, fn, List.of(PARADOX_CRYSTAL_SEED_ID, FLUIX_BLOCK_ID), List.of(1, 1),
                ALMOST_FLAWLESS_BUDDING_PARADOX_ID, 1, 8000.0, 100);

        return results;
    }

    private static void addJeiRecipe(
            List<SakuraJeiRecipe> results,
            Ingredient fn,
            List<ResourceLocation> inputIds,
            List<Integer> inputCounts,
            ResourceLocation outputId,
            int outputCount,
            double energy,
            int duration
    ) {
        Item outItem = BuiltInRegistries.ITEM.get(outputId);
        if (outItem == Items.AIR) {
            return;
        }
        List<SizedIngredient> inputs = new ArrayList<>(inputIds.size());
        for (int i = 0; i < inputIds.size(); i++) {
            Item inItem = BuiltInRegistries.ITEM.get(inputIds.get(i));
            if (inItem == Items.AIR) {
                return;
            }
            inputs.add(SizedIngredient.of(inItem, inputCounts.get(i)));
        }
        results.add(new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_REFLUENTOR,
                SakuraMachineMode.GRAVITY_TRANSFORM,
                fn,
                Optional.empty(),
                inputs,
                Optional.empty(),
                List.of(new ItemStack(outItem, outputCount)),
                Optional.empty(),
                energy,
                duration,
                null,
                null
        ));
    }
}
