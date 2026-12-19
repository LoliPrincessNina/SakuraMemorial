package com.loliprincessnina.sakuramemorial.compat.mekanism;

import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Safe bridge guarding all calls to {@link MekanismRecipeCompat} behind ModList.get().isLoaded("mekanism").
 */
public final class MekanismRecipeBridge {
    private static final String MEKANISM_MOD_ID = "mekanism";

    private MekanismRecipeBridge() {
    }

    public static Optional<MachineDynamicMatch> matchPhasorChemical(
            Level level,
            @Nullable ResourceLocation recipeGroup,
            ItemStackHandler inputItems,
            FluidTank inputFluidTank,
            FluidTank inputFluidTank2,
            @Nullable IPhasorChemicalHandler chemicalHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(MEKANISM_MOD_ID) || chemicalHandler == null || recipeGroup == null) {
            return Optional.empty();
        }
        return MekanismRecipeCompat.matchPhasorChemical(level, recipeGroup, inputItems, inputFluidTank, inputFluidTank2, chemicalHandler, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchPhasorModule(
            Level level,
            @Nullable net.minecraft.resources.ResourceLocation recipeGroup,
            ItemStackHandler inputItems,
            FluidTank inputFluidTank1,
            FluidTank inputFluidTank2,
            @Nullable IPhasorChemicalHandler chemicalHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(MEKANISM_MOD_ID) || chemicalHandler == null || recipeGroup == null) {
            return Optional.empty();
        }
        return MekanismRecipeCompat.matchPhasorModule(
                level, recipeGroup, inputItems, inputFluidTank1, inputFluidTank2, chemicalHandler, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchCombining(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(MEKANISM_MOD_ID)) {
            return Optional.empty();
        }
        return MekanismRecipeCompat.matchCombining(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchMekmmPressing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("mekmm")) {
            return Optional.empty();
        }
        return MekmmRecipeCompat.matchPressing(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchSawing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(MEKANISM_MOD_ID)) {
            return Optional.empty();
        }
        return MekanismRecipeCompat.matchSawing(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchMekmmRecycling(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("mekmm")) {
            return Optional.empty();
        }
        return MekmmRecipeCompat.matchRecycling(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchCrushing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(MEKANISM_MOD_ID)) {
            return Optional.empty();
        }
        return MekanismRecipeCompat.matchCrushing(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchSmeltingSimultaneous(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(MEKANISM_MOD_ID)) {
            return Optional.empty();
        }
        return MekanismRecipeCompat.matchSmeltingSimultaneous(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchEvaporating(
            Level level,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(MEKANISM_MOD_ID)) {
            return Optional.empty();
        }
        return MekanismRecipeCompat.matchEvaporating(level, fluidIn1, fluidIn2, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchMekanismExtrasNaquadahReactor(
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv keyIn,
            int maxParallel,
            com.loliprincessnina.sakuramemorial.recipe.DreamweaverRecipeMatcher.DreamweaverSink sink
    ) {
        if (!ModList.get().isLoaded("mekanism_extras")) {
            return Optional.empty();
        }
        return MekanismExtrasRecipeCompat.matchNaquadahReactor(fluidIn1, fluidIn2, keyIn, maxParallel, sink);
    }

    public static java.util.List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> collectJeiRecipes(Level level) {
        java.util.List<com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe> out = new java.util.ArrayList<>();
        if (ModList.get().isLoaded(MEKANISM_MOD_ID)) {
            out.addAll(MekanismRecipeCompat.collectJeiRecipes(level));
        }
        if (ModList.get().isLoaded("mekmm")) {
            out.addAll(MekmmRecipeCompat.collectJeiRecipes(level));
        }
        if (ModList.get().isLoaded("mekanism_extras")) {
            out.addAll(MekanismExtrasRecipeCompat.collectJeiRecipes());
        }
        return out;
    }
}
