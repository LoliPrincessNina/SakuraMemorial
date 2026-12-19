package com.loliprincessnina.sakuramemorial.compat.external;

import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

/**
 * Central ModList-guarded dispatcher for optional external mod recipe adapters
 * (EnderIO, Powah, Actually Additions).
 */
public final class SoftModRecipeBridge {

    private SoftModRecipeBridge() {
    }

    public static Optional<MachineDynamicMatch> matchEnderIoSagMill(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("enderio")) {
            return Optional.empty();
        }
        return EnderIoRecipeCompat.matchSagMill(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchEnderIoAlloySmelter(
            Level level,
            int expectedInputs,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("enderio")) {
            return Optional.empty();
        }
        return EnderIoRecipeCompat.matchAlloySmelter(level, expectedInputs, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchPowahEnergizing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("powah")) {
            return Optional.empty();
        }
        return PowahRecipeCompat.matchEnergizing(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchActuallyAdditionsLaser(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("actuallyadditions")) {
            return Optional.empty();
        }
        return ActuallyAdditionsRecipeCompat.matchLaser(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchActuallyAdditionsEmpowerer(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("actuallyadditions")) {
            return Optional.empty();
        }
        return ActuallyAdditionsRecipeCompat.matchEmpowerer(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchActuallyAdditionsCrusher(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("actuallyadditions")) {
            return Optional.empty();
        }
        return ActuallyAdditionsRecipeCompat.matchCrusher(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchAe2GvtGravity(
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("ae2_gvt")) {
            return Optional.empty();
        }
        return Ae2GvtCompat.matchGravity(inputItems, maxParallel, sink);
    }

    public static List<SakuraJeiRecipe> collectAe2GvtJeiRecipes() {
        if (!ModList.get().isLoaded("ae2_gvt")) {
            return List.of();
        }
        return Ae2GvtCompat.collectJeiRecipes();
    }

    public static Optional<MachineDynamicMatch> matchAe2LtLightning(
            Level level,
            ItemStack functionStack,
            @Nullable IGrid grid,
            IActionSource actionSource,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("ae2lt")) {
            return Optional.empty();
        }
        return Ae2LtCompat.matchLightning(level, functionStack, grid, actionSource, inputItems, maxParallel, sink);
    }

    public static List<SakuraJeiRecipe> collectAe2LtJeiRecipes(Level level) {
        if (!ModList.get().isLoaded("ae2lt")) {
            return List.of();
        }
        return Ae2LtCompat.collectJeiRecipes(level);
    }

    public static Optional<MachineDynamicMatch> matchDataEnergisticsConversion(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("data_energistics")) {
            return Optional.empty();
        }
        return DataEnergisticsCompat.matchConversion(level, inputItems, maxParallel, sink);
    }

    public static List<SakuraJeiRecipe> collectDataEnergisticsConversionJeiRecipes(Level level) {
        if (!ModList.get().isLoaded("data_energistics")) {
            return List.of();
        }
        return DataEnergisticsCompat.collectJeiRecipes(level);
    }

    public static Optional<MachineDynamicMatch> matchExtendedAeCrystalFixer(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("extendedae")) {
            return Optional.empty();
        }
        return ExtendedAeCompat.matchCrystalFixer(level, inputItems, maxParallel, sink);
    }

    public static List<SakuraJeiRecipe> collectExtendedAeCrystalFixerJeiRecipes(Level level) {
        if (!ModList.get().isLoaded("extendedae")) {
            return List.of();
        }
        return ExtendedAeCompat.collectJeiRecipes(level);
    }

    public static List<SakuraJeiRecipe> collectEnderIoSagMillJeiRecipes(Level level) {
        if (!ModList.get().isLoaded("enderio")) {
            return List.of();
        }
        return EnderIoRecipeCompat.collectSagMillJeiRecipes(level);
    }

    public static List<SakuraJeiRecipe> collectEnderIoAlloyJeiRecipes(Level level) {
        if (!ModList.get().isLoaded("enderio")) {
            return List.of();
        }
        return EnderIoRecipeCompat.collectAlloySmelterJeiRecipes(level);
    }

    public static Optional<MachineDynamicMatch> matchEnderIoSingleSmelting(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("enderio")) {
            return Optional.empty();
        }
        return EnderIoRecipeCompat.matchSingleItemSmeltingSimultaneous(level, inputItems, maxParallel, sink);
    }

    public static List<SakuraJeiRecipe> collectEnderIoSingleSmeltingJeiRecipes(Level level) {
        if (!ModList.get().isLoaded("enderio")) {
            return List.of();
        }
        return EnderIoRecipeCompat.collectSingleItemSmeltingJeiRecipes(level);
    }

    public static List<SakuraJeiRecipe> collectPowahJeiRecipes(Level level) {
        if (!ModList.get().isLoaded("powah")) {
            return List.of();
        }
        return PowahRecipeCompat.collectJeiRecipes(level);
    }

    public static List<SakuraJeiRecipe> collectActuallyAdditionsJeiRecipes(Level level) {
        if (!ModList.get().isLoaded("actuallyadditions")) {
            return List.of();
        }
        return ActuallyAdditionsRecipeCompat.collectJeiRecipes(level);
    }

    public static void refreshDynamicTagCaches() {
        if (ModList.get().isLoaded("alltheores")) {
            AllTheOresRecipeCompat.invalidateAndRefresh();
        }
    }

    public static Optional<MachineDynamicMatch> matchAllTheOresSynthesizer(
            ItemStack functionStack,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("alltheores")) {
            return Optional.empty();
        }
        return AllTheOresRecipeCompat.matchSynthesizer(functionStack, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchAllTheOresPhasorCasting(
            ItemStack functionStack,
            FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("alltheores")) {
            return Optional.empty();
        }
        return AllTheOresRecipeCompat.matchPhasorCasting(functionStack, inputFluidTank, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchAllTheOresPhasorMelting(
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("alltheores")) {
            return Optional.empty();
        }
        return AllTheOresRecipeCompat.matchPhasorMelting(inputItems, maxParallel, sink);
    }

    public static List<SakuraJeiRecipe> collectAllTheOresSynthesizerJeiRecipes(List<SakuraJeiRecipe> existingSynthesizerRecipes) {
        if (!ModList.get().isLoaded("alltheores")) {
            return List.of();
        }
        return AllTheOresRecipeCompat.collectSynthesizerJeiRecipes(existingSynthesizerRecipes);
    }

    public static List<SakuraJeiRecipe> collectAllTheOresPhasorJeiRecipes() {
        if (!ModList.get().isLoaded("alltheores")) {
            return List.of();
        }
        return AllTheOresRecipeCompat.collectPhasorJeiRecipes();
    }

    public static Optional<MachineDynamicMatch> matchActuallyAdditionsPressing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("actuallyadditions")) {
            return Optional.empty();
        }
        return ActuallyAdditionsRecipeCompat.matchPressing(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchActuallyAdditionsFermenting(
            Level level,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("actuallyadditions")) {
            return Optional.empty();
        }
        return ActuallyAdditionsRecipeCompat.matchFermenting(level, fluidIn1, fluidIn2, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchEnderIoSlicing(
            Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("enderio")) {
            return Optional.empty();
        }
        return EnderIoRecipeCompat.matchSlicing(level, inputItems, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchEnderIoSoulBinding(
            Level level,
            ItemStackHandler inputItems,
            @Nullable FluidTank fluidIn1,
            @Nullable FluidTank fluidIn2,
            @Nullable DistinctGenericKeyInv keyIn,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("enderio")) {
            return Optional.empty();
        }
        return EnderIoRecipeCompat.matchSoulBinding(level, inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> matchAe2AddonModule(
            Level level,
            String requiredModId,
            List<String> recipeTypeIds,
            ItemStackHandler inputItems,
            @Nullable FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(requiredModId)) {
            return Optional.empty();
        }
        return Ae2AddonsRecipeCompat.matchGenericAddonRecipe(
                level, recipeTypeIds, inputItems, inputFluidTank, maxParallel, sink
        );
    }

    public static Optional<MachineDynamicMatch> matchEcoLargeWorkingStation(
            Level level,
            ItemStackHandler inputItems,
            @Nullable FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("neoecoae")) {
            return Optional.empty();
        }
        return Ae2AddonsRecipeCompat.matchEcoLargeWorkingStation(
                level, inputItems, inputFluidTank, maxParallel, sink
        );
    }

    public static List<SakuraJeiRecipe> collectEcoLargeWorkingStationJeiRecipes(Level level) {
        if (!ModList.get().isLoaded("neoecoae")) {
            return List.of();
        }
        return Ae2AddonsRecipeCompat.collectEcoLargeWorkingStationJeiRecipes(level);
    }

    public static Optional<MachineDynamicMatch> matchDraconicFusion(
            Level level,
            ItemStack functionStack,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded(DraconicEvolutionCompat.MOD_ID)) {
            return Optional.empty();
        }
        return DraconicEvolutionCompat.matchFusion(level, functionStack, inputItems, maxParallel, sink);
    }

    public static List<SakuraJeiRecipe> collectEnderIoSlicingAndSoulBindingJeiRecipes(Level level) {
        if (!ModList.get().isLoaded("enderio")) {
            return List.of();
        }
        return EnderIoRecipeCompat.collectSlicingAndSoulBindingJeiRecipes(level);
    }

    public static List<SakuraJeiRecipe> collectGenericAddonJeiRecipes(
            Level level,
            String requiredModId,
            List<String> recipeTypeIds,
            com.loliprincessnina.sakuramemorial.machine.SakuraMachineType machine,
            net.minecraft.resources.ResourceLocation moduleGroup
    ) {
        if (!ModList.get().isLoaded(requiredModId)) {
            return List.of();
        }
        return Ae2AddonsRecipeCompat.collectGenericAddonJeiRecipes(level, recipeTypeIds, machine, moduleGroup);
    }

    public static List<SakuraJeiRecipe> collectDraconicFusionJeiRecipes(Level level) {
        if (!ModList.get().isLoaded(DraconicEvolutionCompat.MOD_ID)) {
            return List.of();
        }
        return DraconicEvolutionCompat.collectJeiRecipes(level);
    }
}
