package com.sakurarina.sakuramemorial.recipe;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Recipe matcher for Sakura Dreamweaver.
 * Supports:
 * 1. Built-in default recipes (Blank Module):
 *    - Sakura Ingot + 1,000 Sakura Memorial -> Sakura Memorial Alloy
 *    - Sakura Block + 8,000 Sakura Memorial -> Sakura Memorial Block
 * 2. AE2 Lightning Tech (ae2lt): Lightning Assembly, Lightning Simulation, Overload Processing
 * 3. Data Energistics (data_energistics): Data Reassembler, Data Charge Press, Data Charger
 * 4. AE2 GVT (ae2_gvt): Gravity Processing Factory only
 */
public final class DreamweaverRecipeMatcher {

    public interface DreamweaverSink {
        boolean canFit(List<ItemStack> items, List<FluidStack> fluids, List<GenericStack> genericKeys);
        void deliver(List<ItemStack> items, List<FluidStack> fluids, List<GenericStack> genericKeys);
    }

    private static final double DEFAULT_FALLBACK_ENERGY = 16_000.0;
    private static final int DEFAULT_FALLBACK_TIME = 200;

    private DreamweaverRecipeMatcher() {
    }

    /**
     * FluidTank adapter backed by an {@link AEFluidKey} slot inside a {@link DistinctGenericKeyInv},
     * allowing Create / Mekanism / AE2-addon matchers that expect a {@link FluidTank} to read and
     * drain fluids directly from Dreamweaver's 4x4 AEKey slots.
     */
    private static final class KeyBackedFluidTank extends FluidTank {
        private final DistinctGenericKeyInv keyInv;
        private final AEFluidKey fluidKey;

        KeyBackedFluidTank(DistinctGenericKeyInv keyInv, AEFluidKey fluidKey, int amount) {
            super(Math.max(1, amount));
            this.keyInv = keyInv;
            this.fluidKey = fluidKey;
            this.fluid = fluidKey.toStack(amount);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (maxDrain <= 0 || fluidKey == null) {
                return FluidStack.EMPTY;
            }
            int slot = keyInv.findSlot(fluidKey);
            if (slot < 0) {
                return FluidStack.EMPTY;
            }
            Actionable act = action.execute() ? Actionable.MODULATE : Actionable.SIMULATE;
            long extracted = keyInv.extract(slot, fluidKey, maxDrain, act);
            if (extracted <= 0L) {
                return FluidStack.EMPTY;
            }
            if (action.execute()) {
                long rem = keyInv.getAmountOf(fluidKey);
                this.fluid = rem > 0L ? fluidKey.toStack((int) Math.min(Integer.MAX_VALUE, rem)) : FluidStack.EMPTY;
            }
            return fluidKey.toStack((int) Math.min(Integer.MAX_VALUE, extracted));
        }
    }

    private static FluidTank[] buildFluidAdapters(@org.jetbrains.annotations.Nullable FluidTank f1,
                                                  @org.jetbrains.annotations.Nullable FluidTank f2,
                                                  @org.jetbrains.annotations.Nullable DistinctGenericKeyInv keyIn) {
        if (f1 != null || f2 != null) {
            return new FluidTank[]{f1, f2};
        }
        FluidTank a = null;
        FluidTank b = null;
        if (keyIn != null) {
            for (int i = 0; i < keyIn.size(); i++) {
                AEKey k = keyIn.getKey(i);
                long amt = keyIn.getAmount(i);
                if (k instanceof AEFluidKey fk && amt > 0L) {
                    FluidTank t = new KeyBackedFluidTank(keyIn, fk, (int) Math.min(Integer.MAX_VALUE, amt));
                    if (a == null) {
                        a = t;
                    } else if (b == null) {
                        b = t;
                        break;
                    }
                }
            }
        }
        return new FluidTank[]{a, b};
    }

    /**
     * Tries matching an AE2-addon recipe against every {@link AEFluidKey} present in {@code keyIn}
     * (falling back to {@code fallbackFluid} / {@code null} for fluidless recipes), so recipes
     * succeed even when multiple fluids are buffered across Dreamweaver's 16 generic AEKey slots.
     */
    private static Optional<MachineDynamicMatch> matchAe2AddonAcrossFluids(
            Level level,
            String modId,
            List<String> recipeTypeIds,
            ItemStackHandler inputItems,
            @org.jetbrains.annotations.Nullable FluidTank fallbackFluid,
            @org.jetbrains.annotations.Nullable DistinctGenericKeyInv keyIn,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (keyIn != null) {
            for (int i = 0; i < keyIn.size(); i++) {
                AEKey k = keyIn.getKey(i);
                long amt = keyIn.getAmount(i);
                if (k instanceof AEFluidKey fk && amt > 0L) {
                    FluidTank tank = new KeyBackedFluidTank(keyIn, fk, (int) Math.min(Integer.MAX_VALUE, amt));
                    Optional<MachineDynamicMatch> matched = com.sakurarina.sakuramemorial.compat.external.SoftModRecipeBridge.matchAe2AddonModule(
                            level, modId, recipeTypeIds, inputItems, tank, maxParallel, sink);
                    if (matched.isPresent()) {
                        return matched;
                    }
                }
            }
        }
        return com.sakurarina.sakuramemorial.compat.external.SoftModRecipeBridge.matchAe2AddonModule(
                level, modId, recipeTypeIds, inputItems, fallbackFluid, maxParallel, sink);
    }

    public static Optional<MachineDynamicMatch> match(
            Level level,
            ItemStack fnStack,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            boolean hasMultiplicationCard,
            boolean hasLightningMatrix,
            DreamweaverSink sink
    ) {
        if (fnStack.isEmpty()) {
            return Optional.empty();
        }
        FluidTank[] adaptedFluids = buildFluidAdapters(fluidIn1, fluidIn2, keyIn);
        FluidTank effFluid1 = adaptedFluids[0];
        FluidTank effFluid2 = adaptedFluids[1];
        if (ModuleRecipeGroups.isBlank(fnStack)) {
            return matchDefaultRecipes(inputItems, keyIn, maxParallel, sink);
        }
        ResourceLocation fnGroup = ModuleRecipeGroups.getRecipeGroup(fnStack);
        if (fnGroup == null) {
            return Optional.empty();
        }
        if (ModList.get().isLoaded("create")) {
            if (ModuleRecipeGroups.CREATE_COMPACTING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:compacting", "NONE", true, inputItems, effFluid1, effFluid2, maxParallel, sink);
            }
            if (ModuleRecipeGroups.CREATE_COMPACTING_HEATED.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:compacting", "HEATED", true, inputItems, effFluid1, effFluid2, maxParallel, sink);
            }
            if (ModuleRecipeGroups.CREATE_COMPACTING_SUPERHEATED.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:compacting", "SUPERHEATED", true, inputItems, effFluid1, effFluid2, maxParallel, sink);
            }
            if (ModuleRecipeGroups.CREATE_MIXING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:mixing", "NONE", false, inputItems, effFluid1, effFluid2, maxParallel, sink);
            }
            if (ModuleRecipeGroups.CREATE_MIXING_HEATED.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:mixing", "HEATED", false, inputItems, effFluid1, effFluid2, maxParallel, sink);
            }
            if (ModuleRecipeGroups.CREATE_MIXING_SUPERHEATED.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchBasinRecipe(
                        level, "create:mixing", "SUPERHEATED", false, inputItems, effFluid1, effFluid2, maxParallel, sink);
            }
            if (ModuleRecipeGroups.CREATE_SEQUENCED_ASSEMBLY.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchSequencedAssembly(
                        level, inputItems, effFluid1, effFluid2, maxParallel, sink);
            }
            if (ModuleRecipeGroups.CREATE_MILLING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                        level, "create:milling", inputItems, maxParallel, 600.0, 30, toOutputSink(sink));
            }
            if (ModuleRecipeGroups.CREATE_CRUSHING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                        level, "create:crushing", inputItems, maxParallel, 1000.0, 40, toOutputSink(sink));
            }
            if (ModuleRecipeGroups.CREATE_SPLASHING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                        level, "create:splashing", inputItems, maxParallel, 600.0, 20, toOutputSink(sink));
            }
            if (ModuleRecipeGroups.CREATE_HAUNTING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                        level, "create:haunting", inputItems, maxParallel, 600.0, 20, toOutputSink(sink));
            }
            if (ModuleRecipeGroups.CREATE_POLISHING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                        level, "create:sandpaper_polishing", inputItems, maxParallel, 600.0, 20, toOutputSink(sink));
            }
            if (ModuleRecipeGroups.CREATE_MECHANICAL_CRAFTING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchMechanicalCrafting(
                        level, inputItems, maxParallel, toOutputSink(sink));
            }
        }
        if (ModuleRecipeGroups.CRYSTAL_ASSEMBLER.equals(fnGroup)) {
            return matchAe2AddonAcrossFluids(
                    level, "extendedae", List.of("extendedae:crystal_assembler"),
                    inputItems, effFluid1, keyIn, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.CRYSTAL_ASSEMBLER_PLUS.equals(fnGroup)) {
            return matchAe2AddonAcrossFluids(
                    level, "extendedae_plus", List.of("extendedae_plus:super_crystal_assembler", "extendedae_plus:crystal_assembler_plus", "extendedae:crystal_assembler"),
                    inputItems, effFluid1, keyIn, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.ADVANCED_AE_REACTION.equals(fnGroup)) {
            return matchAe2AddonAcrossFluids(
                    level, "advanced_ae", List.of("advanced_ae:reaction", "advanced_ae:reaction_chamber"),
                    inputItems, effFluid1, keyIn, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.ECO_WORKING_STATION.equals(fnGroup)) {
            return matchAe2AddonAcrossFluids(
                    level, "neoecoae", List.of("neoecoae:integrated_working_station"),
                    inputItems, effFluid1, keyIn, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.ECO_LARGE_WORKING_STATION.equals(fnGroup)) {
            return matchAe2AddonAcrossFluids(
                    level, "neoecoae", List.of("neoecoae:large_integrated_working_station", "neoecoae:integrated_working_station"),
                    inputItems, effFluid1, keyIn, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.GENESIS_SYNTHESIZER.equals(fnGroup)) {
            return matchAe2AddonAcrossFluids(
                    level, "appgen", List.of("appgen:synthesizing"),
                    inputItems, effFluid1, keyIn, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.ENDERIO_SLICING.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.SoftModRecipeBridge.matchEnderIoSlicing(
                    level, inputItems, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.ENDERIO_SOUL_BINDING.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.SoftModRecipeBridge.matchEnderIoSoulBinding(
                    level, inputItems, effFluid1, effFluid2, keyIn, maxParallel, toOutputSink(sink));
        }
        if (ModList.get().isLoaded("mekanism")) {
            if (ModuleRecipeGroups.MEK_EVAPORATING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.mekanism.MekanismRecipeBridge.matchEvaporating(
                        level, effFluid1, effFluid2, maxParallel, toOutputSink(sink));
            }
            if (ModList.get().isLoaded("appmek")) {
                if (ModuleRecipeGroups.MEK_CHEMICAL_INFUSING.equals(fnGroup)) {
                    double infuserAe = com.sakurarina.sakuramemorial.compat.mekanism.MekanismRecipeCompat
                            .computeMachineEnergyAe("chemicalInfuser", 200L, 200);
                    return matchMekChemChemToChem(level, "mekanism:chemical_infusing", keyIn, maxParallel, infuserAe, 40, sink);
                }
                if (ModuleRecipeGroups.MEK_PIGMENT_MIXING.equals(fnGroup)) {
                    double mixerAe = com.sakurarina.sakuramemorial.compat.mekanism.MekanismRecipeCompat
                            .computeMachineEnergyAe("pigmentMixer", 200L, 200);
                    return matchMekChemChemToChem(level, "mekanism:pigment_mixing", keyIn, maxParallel, mixerAe, 40, sink);
                }
                if (ModuleRecipeGroups.MEK_SEPARATING.equals(fnGroup)) {
                    return matchMekSeparating(level, effFluid1, effFluid2, maxParallel, sink);
                }
                if (ModuleRecipeGroups.MEK_SPS.equals(fnGroup)) {
                    return matchMekSps(keyIn, maxParallel, sink);
                }
                if (ModuleRecipeGroups.MEK_EXTRAS_NAQUADAH_REACTOR.equals(fnGroup)) {
                    return com.sakurarina.sakuramemorial.compat.mekanism.MekanismRecipeBridge
                            .matchMekanismExtrasNaquadahReactor(effFluid1, effFluid2, keyIn, maxParallel, sink);
                }
            }
        }
        if (ModList.get().isLoaded("ae2lt")) {
            if (ModuleRecipeGroups.AE2LT_LIGHTNING_ASSEMBLY.equals(fnGroup)) {
                return matchAe2Lt(level, "ae2lt:lightning_assembly", inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, hasLightningMatrix, sink);
            }
            if (ModuleRecipeGroups.AE2LT_LIGHTNING_SIMULATION.equals(fnGroup)) {
                return matchAe2Lt(level, "ae2lt:lightning_simulation", inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, hasLightningMatrix, sink);
            }
            if (ModuleRecipeGroups.AE2LT_OVERLOAD_PROCESSING.equals(fnGroup)) {
                return matchAe2Lt(level, "ae2lt:overload_processing", inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, hasLightningMatrix, sink);
            }
        }
        if (ModList.get().isLoaded("data_energistics")) {
            if (ModuleRecipeGroups.DATA_REASSEMBLER.equals(fnGroup)) {
                return matchDataReassembler(level, inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, hasMultiplicationCard, sink);
            }
            if (ModuleRecipeGroups.DATA_INTEGRATED_CHARGER.equals(fnGroup)) {
                Optional<MachineDynamicMatch> press = matchDataChargePress(level, inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, hasMultiplicationCard, sink);
                if (press.isPresent()) {
                    return press;
                }
                Optional<MachineDynamicMatch> integrated = matchDataIntegratedCharger(level, inputItems, keyIn, maxParallel, hasMultiplicationCard, sink);
                if (integrated.isPresent()) {
                    return integrated;
                }
                return matchDataCharger(level, inputItems, keyIn, maxParallel, hasMultiplicationCard, sink);
            }
        }
        if (ModList.get().isLoaded("ae2_gvt") && ModuleRecipeGroups.AE2_GVT_GRAVITY_FACTORY.equals(fnGroup)) {
            return matchGravityFactory(level, inputItems, fluidIn1, fluidIn2, keyIn, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_ARC_FURNACE.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                    .matchArcFurnace(level, inputItems, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.IE_MIXER.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                    .matchMixer(level, inputItems, effFluid1, effFluid2, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.IE_REFINERY.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                    .matchRefinery(level, inputItems, effFluid1, effFluid2, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.IE_BLUEPRINT.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                    .matchBlueprint(level, inputItems, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.IF_DISSOLUTION_CHAMBER.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.IndustrialForegoingRecipeCompat
                    .matchDissolutionChamber(level, inputItems, effFluid1, effFluid2, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.IFE_ARCANE_DRAGON_EGG_FORGING.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.IndustrialForegoingRecipeCompat
                    .matchArcaneDragonEggForging(level, inputItems, effFluid1, effFluid2, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.MA_ENCHANTER.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.MysticalAgricultureRecipeCompat
                    .matchEnchanter(level, inputItems, maxParallel, toOutputSink(sink));
        }
        if (ModuleRecipeGroups.ORITECH_REFINERY.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                    .matchRefinery(level, inputItems, keyIn, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PNC_REFINERY.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.PneumaticCraftRecipeCompat
                    .matchRefinery(level, keyIn, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PNC_FLUID_MIXER.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.PneumaticCraftRecipeCompat
                    .matchFluidMixer(level, keyIn, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ER_FLUIDIZER_FLUID_MIXING.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ExtremeReactorsRecipeCompat
                    .matchFluidizerFluidMixing(level, keyIn, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.NC_CHEMICAL_REACTOR.equals(fnGroup)
                || ModuleRecipeGroups.NC_CENTRIFUGE.equals(fnGroup)
                || ModuleRecipeGroups.NC_ELECTROLYZER.equals(fnGroup)
                || ModuleRecipeGroups.NC_LEACHER.equals(fnGroup)
                || ModuleRecipeGroups.NC_FUSION_REACTOR.equals(fnGroup)
                || ModuleRecipeGroups.NC_HEAT_EXCHANGER.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.NuclearCraftRecipeCompat
                    .matchDreamweaverRecipe(level, fnGroup.toString(), inputItems, keyIn, maxParallel, sink);
        }
        if (ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_1.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat
                    .matchHephaestusForge(level, 1, inputItems, keyIn, maxParallel, sink);
        }
        if (ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_2.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat
                    .matchHephaestusForge(level, 2, inputItems, keyIn, maxParallel, sink);
        }
        if (ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_3.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat
                    .matchHephaestusForge(level, 3, inputItems, keyIn, maxParallel, sink);
        }
        if (ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_4.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat
                    .matchHephaestusForge(level, 4, inputItems, keyIn, maxParallel, sink);
        }
        if (ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_5.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat
                    .matchHephaestusForge(level, 5, inputItems, keyIn, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ARS_IMBUEMENT.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ArsNouveauRecipeCompat
                    .matchImbuement(level, inputItems, keyIn, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ARS_ENCHANTING_APPARATUS.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ArsNouveauRecipeCompat
                    .matchEnchantingApparatus(level, inputItems, keyIn, maxParallel, sink);
        }
        if (ModuleRecipeGroups.APOTHEOSIS_INFUSION.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ApotheosisRecipeCompat
                    .matchInfusion(level, inputItems, effFluid1, effFluid2, keyIn, maxParallel, toOutputSink(sink));
        }
        return Optional.empty();
    }

    // ==================== 1. Built-in Default Recipes (Blank Module) ====================

    private static Optional<MachineDynamicMatch> matchDefaultRecipes(
            ItemStackHandler inputItems,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverSink sink
    ) {
        // Recipe A: 1x Sakura Block + 8,000 Sakura Memorial -> 1x Sakura Memorial Block
        Optional<MachineDynamicMatch> blockMatch = matchSingleKeyRecipe(
                inputItems, keyIn,
                Ingredient.of(ModBlocks.SAKURA_BLOCK.get()), 1,
                SakuraMemorialKey.SAKURA_MEMORIAL, 8000L,
                new ItemStack(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 1),
                16000.0, 80, maxParallel, sink
        );
        if (blockMatch.isPresent()) {
            return blockMatch;
        }
        // Recipe B: 1x Sakura Ingot + 1,000 Sakura Memorial -> 1x Sakura Memorial Alloy
        Optional<MachineDynamicMatch> alloyMatch = matchSingleKeyRecipe(
                inputItems, keyIn,
                Ingredient.of(ModItems.SAKURA_INGOT.get()), 1,
                SakuraMemorialKey.SAKURA_MEMORIAL, 1000L,
                new ItemStack(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1),
                4000.0, 40, maxParallel, sink
        );
        if (alloyMatch.isPresent()) {
            return alloyMatch;
        }
        // Recipe C: Forbidden & Arcanus essence items / storage -> radiant_gleam / abyssal_dread / chrono_echo / vitality_prima
        Optional<MachineDynamicMatch> faEssenceMatch = com.sakurarina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat
                .matchEssenceConversion(inputItems, maxParallel, sink);
        if (faEssenceMatch.isPresent()) {
            return faEssenceMatch;
        }
        // Recipe D: Ars Energistique SourceKey -> genesis_quintessence (1:1)
        Optional<MachineDynamicMatch> arsSourceMatch = com.sakurarina.sakuramemorial.compat.external.ArsNouveauRecipeCompat
                .matchArsEngSourceConversion(keyIn, maxParallel, sink);
        if (arsSourceMatch.isPresent()) {
            return arsSourceMatch;
        }
        // Recipe E: Data Energistics ExperienceKey -> chrono_echo (1:1) and BloodKey -> vitality_prima (1:1)
        Optional<MachineDynamicMatch> deMatch = matchDataEnergisticsKeyConversion(keyIn, maxParallel, sink);
        if (deMatch.isPresent()) {
            return deMatch;
        }
        // Recipe F: AE2LT Lightning conversions (8,000 VOLTAIC_SURGE -> 1 HV; 8 HV + 64,000 VOLTAIC_SURGE -> 1 EHV)
        return matchAe2LtLightningConversion(keyIn, maxParallel, sink);
    }

    public static final long AE2LT_HV_VOLTAIC_COST = 8_000L;
    public static final long AE2LT_EHV_HV_COST = 8L;
    public static final long AE2LT_EHV_VOLTAIC_COST = 64_000L;

    private static Optional<MachineDynamicMatch> matchAe2LtLightningConversion(
            @org.jetbrains.annotations.Nullable DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverSink sink
    ) {
        if (keyIn == null || !ModList.get().isLoaded("ae2lt")) {
            return Optional.empty();
        }
        AEKey hvKey = SakuraStarbreakerSpecialHelper.getHighVoltageLightningKey();
        AEKey ehvKey = SakuraStarbreakerSpecialHelper.getExtremeHighVoltageLightningKey();
        long voltaicAvail = keyIn.getAmountOf(SakuraMemorialKey.VOLTAIC_SURGE);
        if (voltaicAvail <= 0L) {
            return Optional.empty();
        }
        // Try EHV first (8 HV + 64,000 VOLTAIC_SURGE -> 1 EHV)
        if (hvKey != null && ehvKey != null) {
            long hvAvail = keyIn.getAmountOf(hvKey);
            long maxByInput = Math.min(hvAvail / AE2LT_EHV_HV_COST, voltaicAvail / AE2LT_EHV_VOLTAIC_COST);
            long target = Math.min(maxByInput, Math.max(1, maxParallel));
            if (target > 0L) {
                long finalBatches = fitMaxBatches(sink, ehvKey, target);
                if (finalBatches > 0L) {
                    return Optional.of(new MachineDynamicMatch(
                            512_000.0 * finalBatches,
                            200,
                            (int) Math.min(Integer.MAX_VALUE, finalBatches),
                            () -> {
                                extractGenericFromKeyInv(keyIn, hvKey, finalBatches * AE2LT_EHV_HV_COST);
                                extractGenericFromKeyInv(keyIn, SakuraMemorialKey.VOLTAIC_SURGE, finalBatches * AE2LT_EHV_VOLTAIC_COST);
                                sink.deliver(List.of(), List.of(), List.of(new GenericStack(ehvKey, finalBatches)));
                            }
                    ));
                }
            }
        }
        // HV (8,000 VOLTAIC_SURGE -> 1 HV)
        if (hvKey != null) {
            long target = Math.min(voltaicAvail / AE2LT_HV_VOLTAIC_COST, Math.max(1, maxParallel));
            if (target > 0L) {
                long finalBatches = fitMaxBatches(sink, hvKey, target);
                if (finalBatches > 0L) {
                    return Optional.of(new MachineDynamicMatch(
                            64_000.0 * finalBatches,
                            100,
                            (int) Math.min(Integer.MAX_VALUE, finalBatches),
                            () -> {
                                extractGenericFromKeyInv(keyIn, SakuraMemorialKey.VOLTAIC_SURGE, finalBatches * AE2LT_HV_VOLTAIC_COST);
                                sink.deliver(List.of(), List.of(), List.of(new GenericStack(hvKey, finalBatches)));
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    private static long fitMaxBatches(DreamweaverSink sink, AEKey outKey, long target) {
        if (sink.canFit(List.of(), List.of(), List.of(new GenericStack(outKey, target)))) {
            return target;
        }
        long lo = 1L;
        long hi = target;
        long best = 0L;
        while (lo <= hi) {
            long mid = lo + (hi - lo) / 2L;
            if (sink.canFit(List.of(), List.of(), List.of(new GenericStack(outKey, mid)))) {
                best = mid;
                lo = mid + 1L;
            } else {
                hi = mid - 1L;
            }
        }
        return best;
    }

    private static void extractGenericFromKeyInv(DistinctGenericKeyInv keyIn, AEKey key, long amount) {
        long remaining = amount;
        while (remaining > 0L) {
            int slot = keyIn.findSlot(key);
            if (slot < 0) {
                break;
            }
            long got = keyIn.extract(slot, key, remaining, Actionable.MODULATE);
            if (got <= 0L) {
                break;
            }
            remaining -= got;
        }
    }

    private static Optional<MachineDynamicMatch> matchDataEnergisticsKeyConversion(
            @org.jetbrains.annotations.Nullable DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverSink sink
    ) {
        if (keyIn == null || !ModList.get().isLoaded("data_energistics")) {
            return Optional.empty();
        }
        Optional<MachineDynamicMatch> xpMatch = matchOneToOneGenericKeyConversion(
                keyIn,
                SakuraStarbreakerSpecialHelper.getExperienceKey(),
                SakuraMemorialKey.CHRONO_ECHO,
                maxParallel,
                sink
        );
        if (xpMatch.isPresent()) {
            return xpMatch;
        }
        return matchOneToOneGenericKeyConversion(
                keyIn,
                SakuraStarbreakerSpecialHelper.getBloodKey(),
                SakuraMemorialKey.VITALITY_PRIMA,
                maxParallel,
                sink
        );
    }

    private static Optional<MachineDynamicMatch> matchOneToOneGenericKeyConversion(
            DistinctGenericKeyInv keyIn,
            @org.jetbrains.annotations.Nullable AEKey inputKey,
            SakuraMemorialKey outputKey,
            int maxParallel,
            DreamweaverSink sink
    ) {
        if (inputKey == null) {
            return Optional.empty();
        }
        long avail = keyIn.getAmountOf(inputKey);
        if (avail <= 0L) {
            return Optional.empty();
        }
        long maxConvert = Math.min(avail, 1000L * Math.max(1, maxParallel));
        long targetConvert = maxConvert;
        if (!sink.canFit(List.of(), List.of(), List.of(new GenericStack(outputKey, targetConvert)))) {
            long lo = 1L;
            long hi = targetConvert;
            long best = 0L;
            while (lo <= hi) {
                long mid = lo + (hi - lo) / 2L;
                if (sink.canFit(List.of(), List.of(), List.of(new GenericStack(outputKey, mid)))) {
                    best = mid;
                    lo = mid + 1L;
                } else {
                    hi = mid - 1L;
                }
            }
            targetConvert = best;
        }
        if (targetConvert <= 0L) {
            return Optional.empty();
        }
        final long finalAmount = targetConvert;
        final AEKey finalInKey = inputKey;
        return Optional.of(new MachineDynamicMatch(
                100.0,
                20,
                1,
                () -> {
                    int slot = keyIn.findSlot(finalInKey);
                    if (slot >= 0) {
                        long extracted = keyIn.extract(slot, finalInKey, finalAmount, Actionable.MODULATE);
                        if (extracted > 0L) {
                            sink.deliver(List.of(), List.of(), List.of(new GenericStack(outputKey, extracted)));
                        }
                    }
                }
        ));
    }

    private static Optional<MachineDynamicMatch> matchSingleKeyRecipe(
            ItemStackHandler inputItems,
            DistinctGenericKeyInv keyIn,
            Ingredient itemIng, int itemCount,
            AEKey requiredKey, long keyAmount,
            ItemStack outputItem,
            double energy, int duration,
            int maxParallel,
            DreamweaverSink sink
    ) {
        long availKey = keyIn.getAmountOf(requiredKey);
        if (availKey < keyAmount) {
            return Optional.empty();
        }
        int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(itemIng), List.of(itemCount));
        if (consumed == null) {
            return Optional.empty();
        }
        int itemBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
        int keyBatch = (int) Math.min(maxParallel, availKey / keyAmount);
        int maxBatch = Math.min(itemBatch, keyBatch);
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(outputItem), b);
            if (sink.canFit(scaled, List.of(), List.of())) {
                final int finalBatch = b;
                final ItemStack outCopy = outputItem.copy();
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        duration,
                        finalBatch,
                        () -> {
                            MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                            int slot = keyIn.findSlot(requiredKey);
                            if (slot >= 0) {
                                keyIn.extract(slot, requiredKey, keyAmount * finalBatch, Actionable.MODULATE);
                            }
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), List.of(), List.of());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    // ==================== 1b. Mekanism Dual-Chemical Modules (via Applied Mekanistics MekanismKey) ====================

    private static Optional<MachineDynamicMatch> matchMekChemChemToChem(
            Level level,
            String recipeTypeId,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            double energy,
            int duration,
            DreamweaverSink sink
    ) {
        if (keyIn == null) {
            return Optional.empty();
        }
        try {
            Class<?> mekKeyClass = Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey");
            Class<?> chemStackClass = Class.forName("mekanism.api.chemical.ChemicalStack");
            Method mekKeyOf = mekKeyClass.getMethod("of", chemStackClass);
            Method mekKeyGetStack = mekKeyClass.getMethod("getStack");
            Method chemGetAmount = chemStackClass.getMethod("getAmount");
            Method chemCopyWithAmount = chemStackClass.getMethod("copyWithAmount", long.class);
            Method chemIsEmpty = chemStackClass.getMethod("isEmpty");

            // Collect all MekanismKey stacks currently in keyIn
            List<AEKey> availKeys = new ArrayList<>();
            List<Object> availChemStacks = new ArrayList<>();
            List<Long> availAmounts = new ArrayList<>();
            for (int i = 0; i < keyIn.size(); i++) {
                AEKey k = keyIn.getKey(i);
                long amt = keyIn.getAmount(i);
                if (k != null && amt > 0L && mekKeyClass.isInstance(k)) {
                    availKeys.add(k);
                    availAmounts.add(amt);
                    Object base = mekKeyGetStack.invoke(k);
                    availChemStacks.add(chemCopyWithAmount.invoke(base, amt));
                }
            }
            if (availKeys.size() < 2) {
                return Optional.empty();
            }

            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, recipeTypeId);
            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                Object leftIng = invokeNoArg(recipe, "getLeftInput");
                Object rightIng = invokeNoArg(recipe, "getRightInput");
                if (leftIng == null || rightIng == null) {
                    continue;
                }
                Method testMethod = leftIng.getClass().getMethod("test", chemStackClass);
                Method getNeededMethod = leftIng.getClass().getMethod("getNeededAmount", chemStackClass);
                Method getOutputMethod = recipe.getClass().getMethod("getOutput", chemStackClass, chemStackClass);

                for (int a = 0; a < availKeys.size(); a++) {
                    for (int b = 0; b < availKeys.size(); b++) {
                        if (a == b) {
                            continue;
                        }
                        Object stackA = availChemStacks.get(a);
                        Object stackB = availChemStacks.get(b);
                        if (!((boolean) testMethod.invoke(leftIng, stackA))
                                || !((boolean) testMethod.invoke(rightIng, stackB))) {
                            continue;
                        }
                        long needA = (long) getNeededMethod.invoke(leftIng, stackA);
                        long needB = (long) getNeededMethod.invoke(rightIng, stackB);
                        if (needA <= 0L || needB <= 0L || availAmounts.get(a) < needA || availAmounts.get(b) < needB) {
                            continue;
                        }
                        Object outChem = getOutputMethod.invoke(recipe, stackA, stackB);
                        if (outChem == null || (boolean) chemIsEmpty.invoke(outChem)) {
                            continue;
                        }
                        long outAmt = (long) chemGetAmount.invoke(outChem);
                        Object outKeyObj = mekKeyOf.invoke(null, outChem);
                        if (!(outKeyObj instanceof AEKey outKey) || outAmt <= 0L) {
                            continue;
                        }
                        int maxBatch = (int) Math.min(maxParallel, Math.min(availAmounts.get(a) / needA, availAmounts.get(b) / needB));
                        for (int batch = maxBatch; batch >= 1; batch--) {
                            GenericStack scaledOut = new GenericStack(outKey, outAmt * batch);
                            if (sink.canFit(List.of(), List.of(), List.of(scaledOut))) {
                                final int finalBatch = batch;
                                final AEKey kA = availKeys.get(a);
                                final AEKey kB = availKeys.get(b);
                                return Optional.of(new MachineDynamicMatch(
                                        energy,
                                        duration,
                                        finalBatch,
                                        () -> {
                                            int sA = keyIn.findSlot(kA);
                                            if (sA >= 0) {
                                                keyIn.extract(sA, kA, needA * finalBatch, Actionable.MODULATE);
                                            }
                                            int sB = keyIn.findSlot(kB);
                                            if (sB >= 0) {
                                                keyIn.extract(sB, kB, needB * finalBatch, Actionable.MODULATE);
                                            }
                                            sink.deliver(List.of(), List.of(), List.of(new GenericStack(outKey, outAmt * finalBatch)));
                                        }
                                ));
                            }
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    private static MachineDynamicMatch.OutputSink toOutputSink(DreamweaverSink sink) {
        return new MachineDynamicMatch.OutputSink() {
            @Override
            public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
                List<FluidStack> fluids = fluid.filter(f -> !f.isEmpty()).map(List::of).orElse(List.of());
                return sink.canFit(items, fluids, List.of());
            }

            @Override
            public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
                List<FluidStack> fluids = fluid.filter(f -> !f.isEmpty()).map(List::of).orElse(List.of());
                sink.deliver(items, fluids, List.of());
            }
        };
    }

    private static Optional<MachineDynamicMatch> matchMekSps(
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverSink sink
    ) {
        if (keyIn == null) {
            return Optional.empty();
        }
        try {
            Class<?> mekKeyClass = Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey");
            Class<?> chemStackClass = Class.forName("mekanism.api.chemical.ChemicalStack");
            Method mekKeyOf = mekKeyClass.getMethod("of", chemStackClass);
            Method mekKeyGetStack = mekKeyClass.getMethod("getStack");
            Method chemGetTypeRegistryName = chemStackClass.getMethod("getTypeRegistryName");

            final long poloniumPerAntimatter = com.sakurarina.sakuramemorial.compat.mekanism.MekanismRecipeCompat
                    .readSpsInputPerAntimatter();
            final double spsEnergyAe = com.sakurarina.sakuramemorial.compat.mekanism.MekanismRecipeCompat
                    .computeSpsEnergyAe();
            AEKey poloniumKey = null;
            long poloniumAmt = 0L;
            for (int i = 0; i < keyIn.size(); i++) {
                AEKey k = keyIn.getKey(i);
                long amt = keyIn.getAmount(i);
                if (k != null && amt >= poloniumPerAntimatter && mekKeyClass.isInstance(k)) {
                    Object chemStack = mekKeyGetStack.invoke(k);
                    Object regName = chemGetTypeRegistryName.invoke(chemStack);
                    if (ResourceLocation.parse("mekanism:polonium").equals(regName)) {
                        poloniumKey = k;
                        poloniumAmt = amt;
                        break;
                    }
                }
            }
            if (poloniumKey == null) {
                return Optional.empty();
            }
            Class<?> mekApiClass = Class.forName("mekanism.api.MekanismAPI");
            Object chemRegistry = mekApiClass.getField("CHEMICAL_REGISTRY").get(null);
            Method getHolder = chemRegistry.getClass().getMethod("getHolder", ResourceLocation.class);
            Optional<?> antimatterHolder = (Optional<?>) getHolder.invoke(chemRegistry, ResourceLocation.parse("mekanism:antimatter"));
            if (antimatterHolder.isEmpty()) {
                return Optional.empty();
            }
            Object antimatterStack = chemStackClass
                    .getConstructor(net.minecraft.core.Holder.class, long.class)
                    .newInstance(antimatterHolder.get(), 1L);
            Object outKeyObj = mekKeyOf.invoke(null, antimatterStack);
            if (!(outKeyObj instanceof AEKey antimatterKey)) {
                return Optional.empty();
            }
            int maxBatch = (int) Math.min(maxParallel, poloniumAmt / poloniumPerAntimatter);
            final AEKey finalPolKey = poloniumKey;
            for (int b = maxBatch; b >= 1; b--) {
                GenericStack scaledOut = new GenericStack(antimatterKey, b);
                if (sink.canFit(List.of(), List.of(), List.of(scaledOut))) {
                    final int finalBatch = b;
                    return Optional.of(new MachineDynamicMatch(
                            spsEnergyAe,
                            100,
                            finalBatch,
                            () -> {
                                int slot = keyIn.findSlot(finalPolKey);
                                if (slot >= 0) {
                                    keyIn.extract(slot, finalPolKey, poloniumPerAntimatter * finalBatch, Actionable.MODULATE);
                                }
                                sink.deliver(List.of(), List.of(), List.of(new GenericStack(antimatterKey, finalBatch)));
                            }
                    ));
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchMekSeparating(
            Level level,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            int maxParallel,
            DreamweaverSink sink
    ) {
        try {
            Class<?> mekKeyClass = Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey");
            Class<?> chemStackClass = Class.forName("mekanism.api.chemical.ChemicalStack");
            Method mekKeyOf = mekKeyClass.getMethod("of", chemStackClass);
            Method chemGetAmount = chemStackClass.getMethod("getAmount");
            Method chemIsEmpty = chemStackClass.getMethod("isEmpty");

            FluidTank[] tanks = {fluidIn1, fluidIn2};
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "mekanism:separating");
            for (FluidTank ft : tanks) {
                if (ft == null || ft.isEmpty()) {
                    continue;
                }
                FluidStack inFluid = ft.getFluid();
                for (RecipeHolder<?> holder : holders) {
                    Recipe<?> recipe = holder.value();
                    Object fluidIng = invokeNoArg(recipe, "getInput");
                    if (fluidIng == null) {
                        continue;
                    }
                    Method testFluid = fluidIng.getClass().getMethod("test", FluidStack.class);
                    if (!((boolean) testFluid.invoke(fluidIng, inFluid))) {
                        continue;
                    }
                    Method getNeeded = fluidIng.getClass().getMethod("getNeededAmount", FluidStack.class);
                    int needFluid = ((Number) getNeeded.invoke(fluidIng, inFluid)).intValue();
                    if (needFluid <= 0 || inFluid.getAmount() < needFluid) {
                        continue;
                    }
                    Method getOutput = recipe.getClass().getMethod("getOutput", FluidStack.class);
                    Object pair = getOutput.invoke(recipe, inFluid);
                    if (pair == null) {
                        continue;
                    }
                    Object leftOut = invokeNoArg(pair, "left");
                    if (leftOut == null) {
                        leftOut = invokeNoArg(pair, "getLeft");
                    }
                    Object rightOut = invokeNoArg(pair, "right");
                    if (rightOut == null) {
                        rightOut = invokeNoArg(pair, "getRight");
                    }
                    List<GenericStack> keyOuts = new ArrayList<>();
                    if (leftOut != null && !((boolean) chemIsEmpty.invoke(leftOut))) {
                        Object lk = mekKeyOf.invoke(null, leftOut);
                        long la = (long) chemGetAmount.invoke(leftOut);
                        if (lk instanceof AEKey k && la > 0L) {
                            keyOuts.add(new GenericStack(k, la));
                        }
                    }
                    if (rightOut != null && !((boolean) chemIsEmpty.invoke(rightOut))) {
                        Object rk = mekKeyOf.invoke(null, rightOut);
                        long ra = (long) chemGetAmount.invoke(rightOut);
                        if (rk instanceof AEKey k && ra > 0L) {
                            keyOuts.add(new GenericStack(k, ra));
                        }
                    }
                    if (keyOuts.isEmpty()) {
                        continue;
                    }
                    int maxBatch = Math.min(maxParallel, inFluid.getAmount() / needFluid);
                    double sepEnergyAe = com.sakurarina.sakuramemorial.compat.mekanism.MekanismRecipeCompat
                            .computeSeparatingEnergyAe(recipe, needFluid);
                    for (int batch = maxBatch; batch >= 1; batch--) {
                        List<GenericStack> scaled = scaleKeys(keyOuts, batch);
                        if (sink.canFit(List.of(), List.of(), scaled)) {
                            final int finalBatch = batch;
                            final FluidTank chosenTank = ft;
                            return Optional.of(new MachineDynamicMatch(
                                    sepEnergyAe,
                                    20,
                                    finalBatch,
                                    () -> {
                                        chosenTank.drain(needFluid * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                                        sink.deliver(List.of(), List.of(), scaleKeys(keyOuts, finalBatch));
                                    }
                            ));
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== 2. AE2 Lightning Tech (ae2lt) ====================

    private static Optional<MachineDynamicMatch> matchAe2Lt(
            Level level,
            String recipeTypeId,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            boolean hasLightningMatrix,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getAe2LtRecipes(level, recipeTypeId);
            if (holders.isEmpty()) {
                return Optional.empty();
            }
            Class<?> lightningKeyClass = Class.forName("com.moakiee.ae2lt.me.key.LightningKey");
            AEKey hvKey = (AEKey) lightningKeyClass.getField("HIGH_VOLTAGE").get(null);
            AEKey ehvKey = (AEKey) lightningKeyClass.getField("EXTREME_HIGH_VOLTAGE").get(null);
            Method keyOfTier = null;
            for (Method m : lightningKeyClass.getMethods()) {
                if (m.getName().equals("of") && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].getName().endsWith("LightningKey$Tier")) {
                    keyOfTier = m;
                    break;
                }
            }

            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                List<GenericStack> keyInputs = new ArrayList<>();
                List<ItemStack> itemOutputs = new ArrayList<>();
                List<FluidStack> fluidOutputs = new ArrayList<>();
                List<GenericStack> keyOutputs = new ArrayList<>();

                List<FluidStack> fluidInputs = new ArrayList<>();
                boolean needsEhv = false;
                long ehvCost = 0L;

                // Extract inputs (supports record-style, getter-style, and private field accessors)
                Object inputsObj = invokeOrReadAny(recipe, "inputs", "getInputs", "itemInputs", "getItemInputs", "inputItems", "getInputItems");
                if (inputsObj instanceof Collection<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && gs.amount() > 0L) {
                            if (gs.what() instanceof AEFluidKey fk) {
                                fluidInputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                            } else if (DistinctGenericKeyInv.isAllowedGenericKey(gs.what())) {
                                keyInputs.add(gs);
                                if (gs.what().equals(ehvKey)) {
                                    needsEhv = true;
                                    ehvCost += gs.amount();
                                }
                            }
                            continue;
                        }
                        if (elem instanceof FluidStack fs && !fs.isEmpty()) {
                            fluidInputs.add(fs.copy());
                            continue;
                        }
                        Ingredient ing = extractIngredient(elem);
                        int count = extractCount(elem);
                        if (ing != null && !ing.isEmpty() && count > 0) {
                            itemIngs.add(ing);
                            itemCounts.add(count);
                        }
                    }
                }
                Object fluidInList = invokeOrReadAny(recipe, "fluidInputs", "getFluidInputs");
                if (fluidInList instanceof Collection<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof FluidStack fs && !fs.isEmpty()) {
                            fluidInputs.add(fs.copy());
                        } else if (elem instanceof GenericStack gs && gs.what() instanceof AEFluidKey fk && gs.amount() > 0L) {
                            fluidInputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                        } else if (elem instanceof SizedFluidIngredient sfi && sfi.amount() > 0) {
                            FluidStack resolved = resolveMatchingFluidInput(sfi, fluidIn1, fluidIn2, keyIn);
                            if (!resolved.isEmpty()) {
                                fluidInputs.add(resolved);
                            }
                        }
                    }
                }
                // OverloadProcessingRecipe single fluidInput() or borrowedFluidInput (SizedFluidIngredient)
                boolean addedSingleFluid = false;
                Object singleFluidIn = invokeOrReadAny(recipe, "fluidInput", "getFluidInput");
                if (singleFluidIn instanceof FluidStack fs && !fs.isEmpty()) {
                    fluidInputs.add(fs.copy());
                    addedSingleFluid = true;
                } else if (singleFluidIn instanceof SizedFluidIngredient sfi && sfi.amount() > 0) {
                    FluidStack resolved = resolveMatchingFluidInput(sfi, fluidIn1, fluidIn2, keyIn);
                    if (!resolved.isEmpty()) {
                        fluidInputs.add(resolved);
                        addedSingleFluid = true;
                    }
                }
                if (!addedSingleFluid) {
                    Object borrowedFluid = readField(recipe, "borrowedFluidInput");
                    if (borrowedFluid instanceof SizedFluidIngredient sfi && sfi.amount() > 0) {
                        FluidStack resolved = resolveMatchingFluidInput(sfi, fluidIn1, fluidIn2, keyIn);
                        if (!resolved.isEmpty()) {
                            fluidInputs.add(resolved);
                            addedSingleFluid = true;
                        }
                    }
                }

                // Extract lightning key requirement (HV / EHV) if present
                Object costObj = invokeOrReadAny(recipe, "lightningCost", "getLightningCost");
                Object tierObj = invokeOrReadAny(recipe, "lightningTier", "getLightningTier");
                if (costObj instanceof Number num && num.longValue() > 0 && tierObj != null && keyOfTier != null) {
                    Object lk = keyOfTier.invoke(null, tierObj);
                    if (lk instanceof AEKey aeKey) {
                        keyInputs.add(new GenericStack(aeKey, num.longValue()));
                        if (aeKey.equals(ehvKey)) {
                            needsEhv = true;
                            ehvCost += num.longValue();
                        }
                    }
                }
                Object hvCostObj = invokeOrReadAny(recipe, "hvCost", "getHvCost", "highVoltageCost");
                if (hvCostObj instanceof Number n && n.longValue() > 0 && hvKey != null) {
                    keyInputs.add(new GenericStack(hvKey, n.longValue()));
                }
                Object ehvCostObj = invokeOrReadAny(recipe, "ehvCost", "getEhvCost", "extremeHighVoltageCost");
                if (ehvCostObj instanceof Number n && n.longValue() > 0 && ehvKey != null) {
                    keyInputs.add(new GenericStack(ehvKey, n.longValue()));
                    needsEhv = true;
                    ehvCost += n.longValue();
                }

                // Extract output(s): check multi-output lists BEFORE single-output getters so multi-output recipes never drop outputs 2..N
                Object resultsList = invokeOrReadAny(
                        recipe,
                        "itemResults", "getItemResults", "getResultStacks",
                        "results", "getResults", "getItemOutputs", "outputs", "getOutputs"
                );
                if (resultsList instanceof Collection<?> list) {
                    for (Object o : list) {
                        if (o instanceof ItemStack s && !s.isEmpty()) {
                            itemOutputs.add(s.copy());
                        } else if (o instanceof FluidStack f && !f.isEmpty()) {
                            fluidOutputs.add(f.copy());
                        } else if (o instanceof GenericStack gs) {
                            distributeGenericOutput(gs, itemOutputs, fluidOutputs, keyOutputs);
                        }
                    }
                }
                if (itemOutputs.isEmpty() && fluidOutputs.isEmpty() && keyOutputs.isEmpty()) {
                    Object resObj = invokeOrReadAny(recipe, "getResultStack", "result", "getResult", "output", "getOutput");
                    if (resObj instanceof ItemStack stack && !stack.isEmpty()) {
                        itemOutputs.add(stack.copy());
                    } else if (resObj instanceof FluidStack fs && !fs.isEmpty()) {
                        fluidOutputs.add(fs.copy());
                    } else if (resObj instanceof GenericStack gs) {
                        distributeGenericOutput(gs, itemOutputs, fluidOutputs, keyOutputs);
                    }
                }
                Object fluidResObj = invokeOrReadAny(recipe, "fluidResult", "getFluidResult");
                if (fluidResObj instanceof FluidStack fs && !fs.isEmpty()) {
                    fluidOutputs.add(fs.copy());
                }
                if (itemOutputs.isEmpty() && fluidOutputs.isEmpty() && keyOutputs.isEmpty()) {
                    ItemStack fallback = recipe.getResultItem(level.registryAccess());
                    if (fallback != null && !fallback.isEmpty()) {
                        itemOutputs.add(fallback.copy());
                    }
                }

                if (itemIngs.isEmpty() && fluidInputs.isEmpty() && keyInputs.isEmpty()) {
                    continue;
                }
                if (itemOutputs.isEmpty() && fluidOutputs.isEmpty() && keyOutputs.isEmpty()) {
                    continue;
                }

                double energy = DEFAULT_FALLBACK_ENERGY;
                Object energyObj = invokeAny(recipe, "totalEnergy", "getTotalEnergy", "energy", "getEnergy");
                if (energyObj instanceof Number n && n.doubleValue() > 0) {
                    energy = n.doubleValue();
                }
                int duration = DEFAULT_FALLBACK_TIME;
                Object timeObj = invokeAny(recipe, "time", "getTime", "duration", "getDuration", "processTime", "getProcessTime");
                if (timeObj instanceof Number n && n.intValue() > 0) {
                    duration = n.intValue();
                }

                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, fluidIn1, fluidIn2, keyIn,
                        itemIngs, itemCounts, List.of(),
                        fluidInputs, keyInputs,
                        itemOutputs, fluidOutputs, keyOutputs,
                        energy, duration, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
                // Lightning Collapse Matrix allows substituting 8x HV for EHV!
                if (hasLightningMatrix && needsEhv && ehvCost > 0L && hvKey != null) {
                    List<GenericStack> substituted = new ArrayList<>();
                    for (GenericStack gs : keyInputs) {
                        if (gs.what().equals(ehvKey)) {
                            substituted.add(new GenericStack(hvKey, gs.amount() * 8L));
                        } else {
                            substituted.add(gs);
                        }
                    }
                    Optional<MachineDynamicMatch> subMatch = tryMatchUnified(
                            inputItems, fluidIn1, fluidIn2, keyIn,
                            itemIngs, itemCounts, List.of(),
                            fluidInputs, substituted,
                            itemOutputs, fluidOutputs, keyOutputs,
                            energy, duration, maxParallel, sink
                    );
                    if (subMatch.isPresent()) {
                        return subMatch;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== 3. Data Energistics (data_energistics) ====================

    private static Optional<MachineDynamicMatch> matchDataReassembler(
            Level level,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            boolean hasMultiplicationCard,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "data_energistics:data_reassembler");
            int outMult = hasMultiplicationCard ? 2 : 1;
            double energyMult = hasMultiplicationCard ? 1.5 : 1.0;
            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                List<FluidStack> fluidInputs = new ArrayList<>();
                List<GenericStack> keyInputs = new ArrayList<>();
                List<ItemStack> itemOutputs = new ArrayList<>();
                List<FluidStack> fluidOutputs = new ArrayList<>();
                List<GenericStack> keyOutputs = new ArrayList<>();

                Object itemInObj = invokeNoArg(recipe, "getItemInputs");
                if (itemInObj instanceof List<?> list) {
                    for (Object elem : list) {
                        Ingredient ing = extractIngredient(elem);
                        int count = extractCount(elem);
                        if (ing != null && !ing.isEmpty() && count > 0) {
                            itemIngs.add(ing);
                            itemCounts.add(count);
                        }
                    }
                }

                Object fluidInObj = invokeNoArg(recipe, "getFluidInputs");
                if (fluidInObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && gs.what() instanceof AEFluidKey fk && gs.amount() > 0) {
                            fluidInputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                        }
                    }
                }

                Object keyInObj = invokeAny(recipe, "getKeyInput", "keyInput", "getResourceInput", "resourceInput");
                if (keyInObj instanceof GenericStack gs && DistinctGenericKeyInv.isAllowedGenericKey(gs.what()) && gs.amount() > 0) {
                    keyInputs.add(gs);
                }
                Object keyInsObj = invokeAny(recipe, "getKeyInputs", "keyInputs", "getResourceInputs", "resourceInputs");
                if (keyInsObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && DistinctGenericKeyInv.isAllowedGenericKey(gs.what()) && gs.amount() > 0) {
                            keyInputs.add(gs);
                        }
                    }
                }

                Object itemOutObj = invokeNoArg(recipe, "getItemOutputs");
                if (itemOutObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof ItemStack s && !s.isEmpty()) {
                            itemOutputs.add(s.copyWithCount(s.getCount() * outMult));
                        }
                    }
                }

                Object fluidOutObj = invokeNoArg(recipe, "getFluidOutputs");
                if (fluidOutObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && gs.what() instanceof AEFluidKey fk && gs.amount() > 0) {
                            fluidOutputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount() * outMult)));
                        }
                    }
                }

                Object keyOutObj = invokeAny(recipe, "getKeyOutput", "keyOutput", "getResourceOutput", "resourceOutput");
                if (keyOutObj instanceof GenericStack gs && DistinctGenericKeyInv.isAllowedGenericKey(gs.what()) && gs.amount() > 0) {
                    keyOutputs.add(new GenericStack(gs.what(), gs.amount() * outMult));
                }
                Object keyOutsObj = invokeAny(recipe, "getKeyOutputs", "keyOutputs", "getResourceOutputs", "resourceOutputs");
                if (keyOutsObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && DistinctGenericKeyInv.isAllowedGenericKey(gs.what()) && gs.amount() > 0) {
                            keyOutputs.add(new GenericStack(gs.what(), gs.amount() * outMult));
                        }
                    }
                }

                int duration = DEFAULT_FALLBACK_TIME;
                Object ticksObj = invokeAny(recipe, "getProcessTicks", "processTicks", "getTime", "time");
                if (ticksObj instanceof Number n && n.intValue() > 0) {
                    duration = n.intValue();
                }

                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, fluidIn1, fluidIn2, keyIn,
                        itemIngs, itemCounts, List.of(),
                        fluidInputs, keyInputs,
                        itemOutputs, fluidOutputs, keyOutputs,
                        DEFAULT_FALLBACK_ENERGY * energyMult, duration, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchDataChargePress(
            Level level,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            boolean hasMultiplicationCard,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "data_energistics:data_charge_press");
            int outMult = hasMultiplicationCard ? 2 : 1;
            double energyMult = hasMultiplicationCard ? 1.5 : 1.0;
            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                List<FluidStack> fluidInputs = new ArrayList<>();
                List<GenericStack> keyInputs = new ArrayList<>();

                Object inputsObj = invokeAny(recipe, "inputs", "getInputs");
                if (inputsObj instanceof List<?> list) {
                    for (Object elem : list) {
                        Ingredient ing = extractIngredient(elem);
                        int count = extractCount(elem);
                        if (ing != null && !ing.isEmpty() && count > 0) {
                            itemIngs.add(ing);
                            itemCounts.add(count);
                        }
                    }
                }

                Object fluidInObj = invokeAny(recipe, "getFluidInput", "fluidInput");
                if (fluidInObj instanceof GenericStack gs && gs.what() instanceof AEFluidKey fk && gs.amount() > 0) {
                    fluidInputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                }
                Object keyInObj = invokeAny(recipe, "getKeyInput", "keyInput");
                if (keyInObj instanceof GenericStack gs && DistinctGenericKeyInv.isAllowedGenericKey(gs.what()) && gs.amount() > 0) {
                    keyInputs.add(gs);
                }

                Object resObj = invokeAny(recipe, "result", "getResult");
                if (!(resObj instanceof ItemStack out) || out.isEmpty()) {
                    continue;
                }

                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, fluidIn1, fluidIn2, keyIn,
                        itemIngs, itemCounts, List.of(),
                        fluidInputs, keyInputs,
                        List.of(out.copyWithCount(out.getCount() * outMult)), List.of(), List.of(),
                        DEFAULT_FALLBACK_ENERGY * energyMult, DEFAULT_FALLBACK_TIME, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchDataIntegratedCharger(
            Level level,
            ItemStackHandler inputItems,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            boolean hasMultiplicationCard,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "data_energistics:data_integrated_charger");
            int outMult = hasMultiplicationCard ? 2 : 1;
            double energyMult = hasMultiplicationCard ? 1.5 : 1.0;
            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                Object inputsObj = invokeAny(recipe, "inputs", "getInputs");
                if (inputsObj instanceof List<?> list) {
                    for (Object elem : list) {
                        Ingredient ing = extractIngredient(elem);
                        int count = extractCount(elem);
                        if (ing != null && !ing.isEmpty() && count > 0) {
                            itemIngs.add(ing);
                            itemCounts.add(count);
                        }
                    }
                }
                Object resObj = invokeAny(recipe, "result", "getResult");
                if (itemIngs.isEmpty() || !(resObj instanceof ItemStack out) || out.isEmpty()) {
                    continue;
                }
                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, null, null, keyIn,
                        itemIngs, itemCounts, List.of(),
                        List.of(), List.of(),
                        List.of(out.copyWithCount(out.getCount() * outMult)), List.of(), List.of(),
                        DEFAULT_FALLBACK_ENERGY * energyMult, DEFAULT_FALLBACK_TIME, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchDataCharger(
            Level level,
            ItemStackHandler inputItems,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            boolean hasMultiplicationCard,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "data_energistics:data_charger");
            int outMult = hasMultiplicationCard ? 2 : 1;
            double energyMult = hasMultiplicationCard ? 1.5 : 1.0;
            AEKey dataFlowKey = null;
            try {
                Class<?> dfClass = Class.forName("com.fish_dan_.data_energistics.integration.ae.ae2.key.DataFlowKey");
                dataFlowKey = (AEKey) dfClass.getField("INSTANCE").get(null);
            } catch (Throwable ignored) {
            }
            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> ings = recipe.getIngredients();
                if (ings.isEmpty()) {
                    continue;
                }
                ItemStack out = recipe.getResultItem(level.registryAccess());
                if (out.isEmpty()) {
                    continue;
                }
                List<Integer> counts = new ArrayList<>();
                for (int i = 0; i < ings.size(); i++) {
                    counts.add(1);
                }
                List<GenericStack> keyInputs = new ArrayList<>();
                Object keyInObj = invokeAny(recipe, "getKeyInput", "keyInput");
                if (keyInObj instanceof GenericStack gs && DistinctGenericKeyInv.isAllowedGenericKey(gs.what()) && gs.amount() > 0) {
                    keyInputs.add(gs);
                } else if (dataFlowKey != null) {
                    Object dfObj = invokeAny(recipe, "getDataFlow", "dataFlow");
                    if (dfObj instanceof Number n && n.longValue() > 0L) {
                        keyInputs.add(new GenericStack(dataFlowKey, n.longValue()));
                    }
                }
                double energy = DEFAULT_FALLBACK_ENERGY;
                Object powerObj = invokeAny(recipe, "getPower", "power");
                if (powerObj instanceof Number n && n.doubleValue() > 0.0) {
                    energy = Math.max(400.0, n.doubleValue());
                }
                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, null, null, keyIn,
                        ings, counts, List.of(),
                        List.of(), keyInputs,
                        List.of(out.copyWithCount(out.getCount() * outMult)), List.of(), List.of(),
                        energy * energyMult, DEFAULT_FALLBACK_TIME, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== 4. AE2 GVT Gravity Processing Factory ONLY ====================

    private static Optional<MachineDynamicMatch> matchGravityFactory(
            Level level,
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverSink sink
    ) {
        try {
            Collection<? extends RecipeHolder<?>> holders = getRecipesByType(level, "ae2_gvt:gravity_processing");
            if (holders.isEmpty()) {
                return Optional.empty();
            }
            Class<?> gravitonKeyClass = Class.forName("com.lumina.ae2_gvt.graviton.GravitonKey");
            AEKey gravitonKey = (AEKey) gravitonKeyClass.getField("GRAVITON").get(null);
            AEKey antiGravitonKey = (AEKey) gravitonKeyClass.getField("ANTIGRAVITON").get(null);

            for (RecipeHolder<?> holder : holders) {
                Recipe<?> recipe = holder.value();
                List<Ingredient> itemIngs = new ArrayList<>();
                List<Integer> itemCounts = new ArrayList<>();
                List<Ingredient> catalysts = new ArrayList<>();
                List<FluidStack> fluidInputs = new ArrayList<>();
                List<GenericStack> keyInputs = new ArrayList<>();
                List<ItemStack> itemOutputs = new ArrayList<>();
                List<FluidStack> fluidOutputs = new ArrayList<>();
                List<GenericStack> keyOutputs = new ArrayList<>();

                Object ingsObj = invokeNoArg(recipe, "ingredients");
                if (ingsObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof SizedIngredient si && !si.ingredient().isEmpty() && si.count() > 0) {
                            itemIngs.add(si.ingredient());
                            itemCounts.add(si.count());
                        }
                    }
                }

                Object catObj = invokeNoArg(recipe, "catalysts");
                if (catObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof Ingredient ing && !ing.isEmpty()) {
                            catalysts.add(ing);
                        }
                    }
                }

                Object fluidInObj = invokeNoArg(recipe, "fluidIngredients");
                if (fluidInObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof SizedFluidIngredient sfi && sfi.amount() > 0) {
                            FluidStack[] matching = sfi.getFluids();
                            if (matching.length > 0 && !matching[0].isEmpty()) {
                                fluidInputs.add(matching[0].copyWithAmount(sfi.amount()));
                            }
                        }
                    }
                }

                Object gravObj = invokeAny(recipe, "gravitons", "getGravitons", "gravitonCost", "getGravitonCost");
                if (gravObj instanceof Number n && n.longValue() > 0) {
                    keyInputs.add(new GenericStack(gravitonKey, n.longValue()));
                }
                Object antiGravObj = invokeAny(recipe, "antigravitons", "getAntigravitons", "antiGravitons", "getAntiGravitons", "antigravitonCost", "getAntiGravitonCost");
                if (antiGravObj instanceof Number n && n.longValue() > 0) {
                    keyInputs.add(new GenericStack(antiGravitonKey, n.longValue()));
                }

                Object netCostsObj = invokeAny(recipe, "networkCosts", "getNetworkCosts");
                if (netCostsObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && gs.amount() > 0) {
                            if (gs.what() instanceof AEFluidKey fk) {
                                fluidInputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
                            } else if (DistinctGenericKeyInv.isAllowedGenericKey(gs.what())) {
                                keyInputs.add(gs);
                            }
                        }
                    }
                }

                Object resObj = invokeNoArg(recipe, "results");
                if (resObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof ItemStack s && !s.isEmpty()) {
                            itemOutputs.add(s.copy());
                        }
                    }
                }
                Object fluidResObj = invokeNoArg(recipe, "fluidResults");
                if (fluidResObj instanceof List<?> list) {
                    for (Object elem : list) {
                        if (elem instanceof FluidStack f && !f.isEmpty()) {
                            fluidOutputs.add(f.copy());
                        }
                    }
                }
                Object outputsObj = invokeNoArg(recipe, "outputs");
                if (outputsObj instanceof List<?> list && itemOutputs.isEmpty() && fluidOutputs.isEmpty()) {
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs) {
                            distributeGenericOutput(gs, itemOutputs, fluidOutputs, keyOutputs);
                        }
                    }
                } else if (outputsObj instanceof List<?> list) {
                    // Only collect non-item/non-fluid outputs from outputs() so we don't duplicate results/fluidResults
                    for (Object elem : list) {
                        if (elem instanceof GenericStack gs && DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what()) && gs.amount() > 0) {
                            keyOutputs.add(gs);
                        }
                    }
                }

                int duration = DEFAULT_FALLBACK_TIME;
                Object timeObj = invokeAny(recipe, "time", "getTime", "duration", "getDuration");
                if (timeObj instanceof Number n && n.intValue() > 0) {
                    duration = n.intValue();
                }
                double energy = DEFAULT_FALLBACK_ENERGY;
                Object energyObj = invokeAny(recipe, "energy", "getEnergy", "totalEnergy", "getTotalEnergy");
                if (energyObj instanceof Number n && n.doubleValue() > 0) {
                    energy = n.doubleValue();
                }

                Optional<MachineDynamicMatch> match = tryMatchUnified(
                        inputItems, fluidIn1, fluidIn2, keyIn,
                        itemIngs, itemCounts, catalysts,
                        fluidInputs, keyInputs,
                        itemOutputs, fluidOutputs, keyOutputs,
                        energy, duration, maxParallel, sink
                );
                if (match.isPresent()) {
                    return match;
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    // ==================== Unified Multi-Resource Matcher ====================

    private static Optional<MachineDynamicMatch> tryMatchUnified(
            ItemStackHandler inputItems,
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            List<Ingredient> itemIngs,
            List<Integer> itemCounts,
            List<Ingredient> unconsumedCatalysts,
            List<FluidStack> fluidInputs,
            List<GenericStack> keyInputs,
            List<ItemStack> itemOutputs,
            List<FluidStack> fluidOutputs,
            List<GenericStack> keyOutputs,
            double energy,
            int duration,
            int maxParallel,
            DreamweaverSink sink
    ) {
        // 1. Check item inputs
        int[] consumedItems = itemIngs.isEmpty()
                ? new int[inputItems.getSlots()]
                : MachineDynamicMatch.matchIngredients(inputItems, itemIngs, itemCounts);
        if (consumedItems == null) {
            return Optional.empty();
        }

        // 2. Check fluid inputs (route directly into AEKey slots as AEFluidKey when standalone tanks are absent)
        boolean fluidsInGenericKeys = (fluidIn1 == null && fluidIn2 == null && keyIn != null);
        int[] fluidTankAssignments = new int[fluidInputs.size()];
        int maxFluidBatch = maxParallel;
        Map<AEKey, Long> mergedKeys = new LinkedHashMap<>();
        if (fluidsInGenericKeys) {
            for (FluidStack req : fluidInputs) {
                if (req != null && !req.isEmpty()) {
                    mergedKeys.merge(AEFluidKey.of(req), (long) req.getAmount(), Long::sum);
                }
            }
        } else {
            for (int i = 0; i < fluidInputs.size(); i++) {
                FluidStack req = fluidInputs.get(i);
                if (fluidIn1 != null && !fluidIn1.isEmpty()
                        && FluidStack.isSameFluidSameComponents(fluidIn1.getFluid(), req)
                        && fluidIn1.getFluidAmount() >= req.getAmount()) {
                    fluidTankAssignments[i] = 1;
                    maxFluidBatch = Math.min(maxFluidBatch, fluidIn1.getFluidAmount() / req.getAmount());
                } else if (fluidIn2 != null && !fluidIn2.isEmpty()
                        && FluidStack.isSameFluidSameComponents(fluidIn2.getFluid(), req)
                        && fluidIn2.getFluidAmount() >= req.getAmount()) {
                    fluidTankAssignments[i] = 2;
                    maxFluidBatch = Math.min(maxFluidBatch, fluidIn2.getFluidAmount() / req.getAmount());
                } else {
                    return Optional.empty();
                }
            }
        }

        // 3. Check generic AEKey inputs (merge duplicate keys, including fluid keys if merged above)
        for (GenericStack gs : keyInputs) {
            if (gs != null && gs.amount() > 0L) {
                mergedKeys.merge(gs.what(), gs.amount(), Long::sum);
            }
        }
        int maxKeyBatch = maxParallel;
        for (Map.Entry<AEKey, Long> e : mergedKeys.entrySet()) {
            if (keyIn == null) {
                return Optional.empty();
            }
            long avail = keyIn.getAmountOf(e.getKey());
            if (avail < e.getValue()) {
                return Optional.empty();
            }
            maxKeyBatch = (int) Math.min(maxKeyBatch, avail / e.getValue());
        }

        int maxItemBatch = itemIngs.isEmpty()
                ? maxParallel
                : MachineDynamicMatch.computeMaxBatch(inputItems, consumedItems, maxParallel);
        int maxBatch = Math.min(maxItemBatch, Math.min(maxFluidBatch, maxKeyBatch));

        // 4. Verify unconsumed catalysts remain present in inputItems
        if (!unconsumedCatalysts.isEmpty()) {
            while (maxBatch > 0 && !hasCatalysts(inputItems, consumedItems, maxBatch, unconsumedCatalysts)) {
                maxBatch--;
            }
        }

        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaledItems = MachineDynamicMatch.scaleOutputs(itemOutputs, b);
            List<FluidStack> scaledFluids = scaleFluids(fluidOutputs, b);
            List<GenericStack> scaledKeys = scaleKeys(keyOutputs, b);
            if (sink.canFit(scaledItems, scaledFluids, scaledKeys)) {
                final int finalBatch = b;
                final List<FluidStack> flInCopy = fluidInputs.stream().map(FluidStack::copy).toList();
                final List<ItemStack> itOutCopy = itemOutputs.stream().map(ItemStack::copy).toList();
                final List<FluidStack> flOutCopy = fluidOutputs.stream().map(FluidStack::copy).toList();
                final List<GenericStack> keyOutCopy = List.copyOf(keyOutputs);
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        duration,
                        finalBatch,
                        () -> {
                            if (!itemIngs.isEmpty()) {
                                MachineDynamicMatch.extractAll(inputItems, consumedItems, finalBatch);
                            }
                            for (int i = 0; i < flInCopy.size(); i++) {
                                int amt = flInCopy.get(i).getAmount() * finalBatch;
                                if (fluidTankAssignments[i] == 1 && fluidIn1 != null) {
                                    fluidIn1.drain(amt, IFluidHandler.FluidAction.EXECUTE);
                                } else if (fluidTankAssignments[i] == 2 && fluidIn2 != null) {
                                    fluidIn2.drain(amt, IFluidHandler.FluidAction.EXECUTE);
                                }
                            }
                            if (keyIn != null) {
                                for (Map.Entry<AEKey, Long> e : mergedKeys.entrySet()) {
                                    int slot = keyIn.findSlot(e.getKey());
                                    if (slot >= 0) {
                                        keyIn.extract(slot, e.getKey(), e.getValue() * finalBatch, Actionable.MODULATE);
                                    }
                                }
                            }
                            sink.deliver(
                                    MachineDynamicMatch.scaleOutputs(itOutCopy, finalBatch),
                                    scaleFluids(flOutCopy, finalBatch),
                                    scaleKeys(keyOutCopy, finalBatch)
                            );
                        }
                ));
            }
        }
        return Optional.empty();
    }

    private static boolean hasCatalysts(
            ItemStackHandler inputItems,
            int[] consumed,
            int batch,
            List<Ingredient> catalysts
    ) {
        int slots = inputItems.getSlots();
        int[] rem = new int[slots];
        for (int i = 0; i < slots; i++) {
            rem[i] = Math.max(0, inputItems.getStackInSlot(i).getCount() - consumed[i] * batch);
        }
        for (Ingredient cat : catalysts) {
            boolean found = false;
            for (int i = 0; i < slots; i++) {
                if (rem[i] > 0 && cat.test(inputItems.getStackInSlot(i))) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    private static List<FluidStack> scaleFluids(List<FluidStack> list, int batch) {
        if (list.isEmpty()) {
            return List.of();
        }
        List<FluidStack> res = new ArrayList<>(list.size());
        for (FluidStack f : list) {
            res.add(f.copyWithAmount(f.getAmount() * batch));
        }
        return res;
    }

    private static List<GenericStack> scaleKeys(List<GenericStack> list, int batch) {
        if (list.isEmpty()) {
            return List.of();
        }
        List<GenericStack> res = new ArrayList<>(list.size());
        for (GenericStack gs : list) {
            res.add(new GenericStack(gs.what(), gs.amount() * batch));
        }
        return res;
    }

    private static void distributeGenericOutput(
            GenericStack gs,
            List<ItemStack> itemOutputs,
            List<FluidStack> fluidOutputs,
            List<GenericStack> keyOutputs
    ) {
        if (gs == null || gs.amount() <= 0L) {
            return;
        }
        if (gs.what() instanceof AEItemKey ik) {
            itemOutputs.add(ik.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
        } else if (gs.what() instanceof AEFluidKey fk) {
            fluidOutputs.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())));
        } else if (DistinctGenericKeyInv.isNonItemNonFluidKey(gs.what())) {
            keyOutputs.add(gs);
        }
    }

    private static Collection<? extends RecipeHolder<?>> getAe2LtRecipes(Level level, String typeId) {
        if ("ae2lt:overload_processing".equals(typeId)) {
            try {
                Class<?> catalogCls = Class.forName("com.moakiee.ae2lt.machine.overloadfactory.recipe.OverloadProcessingRecipeCatalog");
                Method recipesMethod = catalogCls.getMethod("recipes", net.minecraft.world.item.crafting.RecipeManager.class);
                Object raw = recipesMethod.invoke(null, level.getRecipeManager());
                if (raw instanceof List<?> list && !list.isEmpty()) {
                    List<RecipeHolder<?>> holders = new ArrayList<>(list.size());
                    for (Object elem : list) {
                        if (elem instanceof RecipeHolder<?> h) {
                            holders.add(h);
                        }
                    }
                    if (!holders.isEmpty()) {
                        return holders;
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return getRecipesByType(level, typeId);
    }

    private static FluidStack resolveMatchingFluidInput(
            SizedFluidIngredient sfi,
            @org.jetbrains.annotations.Nullable FluidTank fluidIn1,
            @org.jetbrains.annotations.Nullable FluidTank fluidIn2,
            @org.jetbrains.annotations.Nullable DistinctGenericKeyInv keyIn
    ) {
        int required = Math.max(1, sfi.amount());
        FluidStack bestPresent = FluidStack.EMPTY;
        long bestAvail = -1L;
        if (fluidIn1 == null && fluidIn2 == null && keyIn != null) {
            for (int i = 0; i < keyIn.size(); i++) {
                AEKey k = keyIn.getKey(i);
                long amt = keyIn.getAmount(i);
                if (k instanceof AEFluidKey fk && amt > 0L) {
                    FluidStack candidate = fk.toStack((int) Math.min(Integer.MAX_VALUE, amt));
                    if (sfi.ingredient().test(candidate) && amt > bestAvail) {
                        bestAvail = amt;
                        bestPresent = fk.toStack(required);
                    }
                }
            }
        } else {
            if (fluidIn1 != null && !fluidIn1.isEmpty() && sfi.ingredient().test(fluidIn1.getFluid())) {
                bestAvail = fluidIn1.getFluidAmount();
                bestPresent = fluidIn1.getFluid().copyWithAmount(required);
            }
            if (fluidIn2 != null && !fluidIn2.isEmpty() && sfi.ingredient().test(fluidIn2.getFluid())
                    && fluidIn2.getFluidAmount() > bestAvail) {
                bestAvail = fluidIn2.getFluidAmount();
                bestPresent = fluidIn2.getFluid().copyWithAmount(required);
            }
        }
        if (!bestPresent.isEmpty()) {
            return bestPresent;
        }
        FluidStack[] matching = sfi.getFluids();
        return (matching.length > 0 && !matching[0].isEmpty())
                ? matching[0].copyWithAmount(required)
                : FluidStack.EMPTY;
    }

    private static Collection<? extends RecipeHolder<?>> getRecipesByType(Level level, String typeId) {
        return GlobalRecipeSortCache.getSortedExternalRecipes(level, typeId);
    }

    private static Object invokeOrReadAny(Object target, String... names) {
        for (String name : names) {
            Object val = invokeNoArg(target, name);
            if (val != null) {
                return val;
            }
        }
        for (String name : names) {
            Object val = readField(target, name);
            if (val != null) {
                return val;
            }
        }
        return null;
    }

    private static Object invokeAny(Object target, String... methodNames) {
        for (String name : methodNames) {
            Object val = invokeNoArg(target, name);
            if (val != null) {
                return val;
            }
        }
        return null;
    }

    private static Object invokeNoArg(Object target, String methodName) {
        if (target == null) {
            return null;
        }
        try {
            Method m = target.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Object readField(Object target, String fieldName) {
        if (target == null) {
            return null;
        }
        Class<?> cls = target.getClass();
        while (cls != null && cls != Object.class) {
            try {
                Field f = cls.getDeclaredField(fieldName);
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

    private static Ingredient extractIngredient(Object elem) {
        if (elem instanceof Ingredient ing) {
            return ing;
        }
        if (elem instanceof SizedIngredient si) {
            return si.ingredient();
        }
        Object o = invokeNoArg(elem, "ingredient");
        if (o == null) {
            o = invokeNoArg(elem, "getIngredient");
        }
        if (o == null) {
            o = readField(elem, "ingredient");
        }
        return o instanceof Ingredient ing ? ing : null;
    }

    private static int extractCount(Object elem) {
        if (elem instanceof SizedIngredient si) {
            return si.count();
        }
        Object o = invokeNoArg(elem, "count");
        if (o == null) {
            o = invokeNoArg(elem, "getCount");
        }
        if (o == null) {
            o = invokeNoArg(elem, "amount");
        }
        if (o == null) {
            o = invokeNoArg(elem, "getAmount");
        }
        if (o == null) {
            o = readField(elem, "count");
        }
        if (o == null) {
            o = readField(elem, "amount");
        }
        return o instanceof Number n ? n.intValue() : 1;
    }
}
