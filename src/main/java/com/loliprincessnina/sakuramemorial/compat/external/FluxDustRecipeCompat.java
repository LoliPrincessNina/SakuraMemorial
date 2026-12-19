package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;
import java.util.Optional;

/**
 * Strictly scoped Flux Networks adapter (zero compile-time dependency).
 * ONLY adapts the Flux Dust conversion mechanic (Redstone Dust -> fluxnetworks:flux_dust,
 * simulating Obsidian-on-Bedrock world crushing) in Sakura Refluentor without altering
 * vanilla world crushing or touching any Flux Plug / Point / Controller / Storage logic.
 */
public final class FluxDustRecipeCompat {

    public static final String MOD_ID = "fluxnetworks";
    private static final ResourceLocation FLUX_DUST_ID = ResourceLocation.fromNamespaceAndPath(MOD_ID, "flux_dust");
    private static final ResourceLocation JEI_RECIPE_ID = ResourceLocation.fromNamespaceAndPath("sakuramemorial", "fluxnetworks_flux_dust_crushing");

    private FluxDustRecipeCompat() {
    }

    private static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    private static ItemStack resolveFluxDust() {
        if (!BuiltInRegistries.ITEM.containsKey(FLUX_DUST_ID)) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(FLUX_DUST_ID);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item, 1);
    }

    public static Optional<MachineDynamicMatch> matchFluxDustConversion(
            ItemStackHandler inputItems, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (!isLoaded()) {
            return Optional.empty();
        }
        ItemStack out = resolveFluxDust();
        if (out.isEmpty()) {
            return Optional.empty();
        }
        ItemStack target = GlobalRecipeSortCache.getActiveWhitelistTarget();
        if (target != null && !target.isEmpty() && !GlobalRecipeSortCache.matchesWhitelistTarget(out, target)) {
            return Optional.empty();
        }
        Ingredient redstone = Ingredient.of(Items.REDSTONE);
        int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(redstone), List.of(1));
        if (consumed == null) {
            return Optional.empty();
        }
        int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(out), b);
            if (sink.canFit(scaled, Optional.empty())) {
                final int finalBatch = b;
                final ItemStack outCopy = out.copy();
                return Optional.of(new MachineDynamicMatch(800.0, 20, finalBatch, () -> {
                    MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                }));
            }
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectAllJeiRecipes() {
        if (!isLoaded()) {
            return List.of();
        }
        ItemStack out = resolveFluxDust();
        if (out.isEmpty()) {
            return List.of();
        }
        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.FLUX_DUST_CRUSHING);
        return List.of(new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_REFLUENTOR,
                SakuraMachineMode.ENLIGHTENING,
                fn,
                Optional.empty(),
                List.of(new SizedIngredient(Ingredient.of(Items.REDSTONE), 1)),
                Optional.empty(),
                List.of(out),
                Optional.empty(),
                800.0,
                20,
                null,
                null
        ).withRecipeId(JEI_RECIPE_ID));
    }
}
