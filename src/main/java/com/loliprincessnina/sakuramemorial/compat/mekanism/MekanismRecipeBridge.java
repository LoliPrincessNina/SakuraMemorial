package com.loliprincessnina.sakuramemorial.compat.mekanism;

import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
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
            SakuraMachineMode mode,
            ItemStackHandler inputItems,
            FluidTank inputFluidTank,
            @Nullable IPhasorChemicalHandler chemicalHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(MEKANISM_MOD_ID) || chemicalHandler == null) {
            return Optional.empty();
        }
        return MekanismRecipeCompat.matchPhasorChemical(level, mode, inputItems, inputFluidTank, chemicalHandler, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchPhasorModule(
            Level level,
            net.minecraft.world.item.Item functionItem,
            ItemStackHandler inputItems,
            FluidTank inputFluidTank1,
            FluidTank inputFluidTank2,
            @Nullable IPhasorChemicalHandler chemicalHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(MEKANISM_MOD_ID) || chemicalHandler == null) {
            return Optional.empty();
        }
        return MekanismRecipeCompat.matchPhasorModule(
                level, functionItem, inputItems, inputFluidTank1, inputFluidTank2, chemicalHandler, maxParallel, sink);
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
}
