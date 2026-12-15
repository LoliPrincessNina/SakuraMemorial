package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;
import java.util.Optional;

/**
 * Isolated soft-dependency adapter for ae2_gvt.
 * MUST ONLY be called via {@link SoftModRecipeBridge} when ModList.get().isLoaded("ae2_gvt").
 *
 * Sakura Refluentor + ae2_gvt:black_hole (unconsumed) -> ae2:singularity => ae2_gvt:anti_singularity
 */
public final class Ae2GvtCompat {

    private static final ResourceLocation BLACK_HOLE_ID = ResourceLocation.parse("ae2_gvt:black_hole");
    private static final ResourceLocation ANTI_SINGULARITY_ID = ResourceLocation.parse("ae2_gvt:anti_singularity");
    private static final ResourceLocation SINGULARITY_ID = ResourceLocation.parse("ae2:singularity");

    private Ae2GvtCompat() {
    }

    public static Optional<MachineDynamicMatch> matchGravity(
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        Item singularity = BuiltInRegistries.ITEM.get(SINGULARITY_ID);
        Item antiSingularity = BuiltInRegistries.ITEM.get(ANTI_SINGULARITY_ID);
        if (singularity == Items.AIR || antiSingularity == Items.AIR) {
            return Optional.empty();
        }
        int[] consumed = MachineDynamicMatch.matchIngredients(
                inputItems, List.of(Ingredient.of(singularity)), List.of(1)
        );
        if (consumed == null) {
            return Optional.empty();
        }
        ItemStack singleOut = new ItemStack(antiSingularity, 1);
        int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
            if (sink.canFit(scaled, Optional.empty())) {
                final int finalBatch = b;
                return Optional.of(new MachineDynamicMatch(
                        8000.0,
                        100,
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
        Item singularity = BuiltInRegistries.ITEM.get(SINGULARITY_ID);
        Item antiSingularity = BuiltInRegistries.ITEM.get(ANTI_SINGULARITY_ID);
        if (singularity == Items.AIR || antiSingularity == Items.AIR) {
            return List.of();
        }
        return List.of(new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_REFLUENTOR,
                SakuraMachineMode.GRAVITY_TRANSFORM,
                Ingredient.of(ModItems.GRAVITY_MODULE.get()),
                Optional.empty(),
                List.of(SizedIngredient.of(singularity, 1)),
                Optional.empty(),
                List.of(new ItemStack(antiSingularity, 1)),
                Optional.empty(),
                8000.0,
                100,
                null,
                null
        ));
    }
}
