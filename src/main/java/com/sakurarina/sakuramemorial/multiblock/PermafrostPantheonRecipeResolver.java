package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.config.Actionable;
import appeng.api.crafting.IPatternDetails;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.sakurarina.sakuramemorial.compat.ae2.Ae2RecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.AdAstraRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.ApotheosisRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.EvilCraftRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.ExtremeReactorsRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.FluxDustRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.IndustrialForegoingRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.MalumRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.MysticalAgricultureRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.NuclearCraftRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.OccultismRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.PneumaticCraftRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.SoftModRecipeBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler;
import com.sakurarina.sakuramemorial.compat.mekanism.MekanismRecipeBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.recipe.CrystalGrowthRegistry;
import com.sakurarina.sakuramemorial.recipe.DreamweaverRecipeMatcher;
import com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch;
import com.sakurarina.sakuramemorial.recipe.ModRecipes;
import com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe;
import com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipeInput;
import com.sakurarina.sakuramemorial.recipe.PlantCultivationRegistry;
import com.sakurarina.sakuramemorial.recipe.SakuraBottlingRecipeHelper;
import com.sakurarina.sakuramemorial.recipe.SakuraEmporiumRegistry;
import com.sakurarina.sakuramemorial.recipe.SakuraHarmonizerRegistry;
import com.sakurarina.sakuramemorial.recipe.SakuraMachineRecipe;
import com.sakurarina.sakuramemorial.recipe.SakuraMixerRecipeHelper;
import com.sakurarina.sakuramemorial.recipe.SakuraVacuumRecipeHelper;
import com.sakurarina.sakuramemorial.recipe.VanillaPackingRecipeHelper;
import com.sakurarina.sakuramemorial.recipe.WireMoldRecipeHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Universal recipe resolver &amp; pattern validator for the <b>Permafrost Pantheon</b> multiblock.
 * <p>
 * Unifies:
 * <ol>
 *   <li>Permafrost Pantheon exclusive recipes ({@code sakuramemorial:permafrost_pantheon})</li>
 *   <li>All module-driven {@link SakuraMachineRecipe}s (with built-in virtual Blank Module)</li>
 *   <li>Sakura Emporium villager &amp; wandering trader trades (Blank Module or workstation blocks)</li>
 *   <li>Sakura Harmonizer tag-unification conversions (pattern mode)</li>
 *   <li>All dynamic vanilla &amp; cross-mod recipes across every module-slotted Sakura machine</li>
 * </ol>
 */
public final class PermafrostPantheonRecipeResolver {

    public enum PatternStatus {
        VALID(0),
        INVALID(1),
        MISSING_MODULE(2),
        MISSING_CATALYST(3);

        private final int id;

        PatternStatus(int id) {
            this.id = id;
        }

        public int id() {
            return id;
        }

        public static PatternStatus byId(int id) {
            return switch (id) {
                case 1 -> INVALID;
                case 2 -> MISSING_MODULE;
                case 3 -> MISSING_CATALYST;
                default -> VALID;
            };
        }
    }

    public record PatternValidation(
            PatternStatus status,
            double energyPerCraft,
            PermafrostPantheonRecipe.Requirement requirement,
            PermafrostPantheonTier minTier
    ) {
        public boolean valid() {
            return status == PatternStatus.VALID;
        }

        public static final PatternValidation INVALID =
                new PatternValidation(PatternStatus.INVALID, 0.0, PermafrostPantheonRecipe.Requirement.NONE, PermafrostPantheonTier.NONE);
        public static final PatternValidation MISSING_MODULE =
                new PatternValidation(PatternStatus.MISSING_MODULE, 0.0, PermafrostPantheonRecipe.Requirement.NONE, PermafrostPantheonTier.NONE);
        public static final PatternValidation MISSING_CATALYST =
                new PatternValidation(PatternStatus.MISSING_CATALYST, 0.0, PermafrostPantheonRecipe.Requirement.NONE, PermafrostPantheonTier.NONE);
    }

    /**
     * Detailed missing-prerequisite diagnosis for Pantheon pattern upload:
     * <ul>
     *   <li>{@code candidateModules}: non-empty if the pattern needs a module; ANY ONE of these modules suffices.</li>
     *   <li>{@code missingCatalysts}: non-empty if the pattern needs a catalyst in Catalyst Units; ANY ONE suffices.</li>
     * </ul>
     * When BOTH are non-empty (e.g., IE Metal Press with neither module nor mold installed), both are reported.
     */
    public record MissingDiagnosis(
            PatternStatus status,
            List<ItemStack> candidateModules,
            List<ItemStack> missingCatalysts
    ) {
        public boolean isUploadable() {
            return status == PatternStatus.VALID
                    || status == PatternStatus.MISSING_MODULE
                    || status == PatternStatus.MISSING_CATALYST;
        }

        public static final MissingDiagnosis VALID = new MissingDiagnosis(PatternStatus.VALID, List.of(), List.of());
        public static final MissingDiagnosis INVALID = new MissingDiagnosis(PatternStatus.INVALID, List.of(), List.of());
    }

    private static volatile List<ItemStack> cachedAllKnownModules = null;

    public record ManualCraftMatch(
            java.math.BigInteger totalEnergy,
            long batchCount,
            ItemStack displayIcon,
            String displayName,
            List<GenericStack> outputs,
            Runnable consumeInputsAction
    ) {
    }

    @FunctionalInterface
    public interface ManualOutputFitChecker {
        boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid);
    }

    private PermafrostPantheonRecipeResolver() {
    }

    /**
     * Prepends the controller's built-in virtual Blank Module and deduplicates all module items
     * collected across installed Module Units.
     */
    public static List<ItemStack> buildEffectiveModules(List<ItemStack> installedModules) {
        List<ItemStack> out = new ArrayList<>(installedModules.size() + 1);
        ItemStack blank = new ItemStack(ModItems.BLANK_MODULE.get());
        out.add(blank);
        for (ItemStack s : installedModules) {
            if (s == null || s.isEmpty() || ModuleRecipeGroups.isBlank(s)) {
                continue;
            }
            boolean dup = false;
            for (ItemStack existing : out) {
                if (ItemStack.isSameItemSameComponents(existing, s)) {
                    dup = true;
                    break;
                }
            }
            if (!dup) {
                out.add(s.copyWithCount(1));
            }
        }
        return out;
    }

    /**
     * Deduplicates all non-module items collected across installed Catalyst Units.
     */
    public static List<ItemStack> buildEffectiveCatalysts(List<ItemStack> installedCatalysts) {
        if (installedCatalysts == null || installedCatalysts.isEmpty()) {
            return List.of();
        }
        List<ItemStack> out = new ArrayList<>(installedCatalysts.size());
        for (ItemStack s : installedCatalysts) {
            if (s == null || s.isEmpty() || ModuleRecipeGroups.isBlank(s) || ModuleRecipeGroups.isFilled(s)) {
                continue;
            }
            boolean dup = false;
            for (ItemStack existing : out) {
                if (ItemStack.isSameItemSameComponents(existing, s)) {
                    dup = true;
                    break;
                }
            }
            if (!dup) {
                out.add(s.copyWithCount(1));
            }
        }
        return out;
    }

    private static List<ItemStack> getAllKnownModules() {
        List<ItemStack> cached = cachedAllKnownModules;
        if (cached != null) {
            return cached;
        }
        List<ItemStack> list = new ArrayList<>();
        list.add(new ItemStack(ModItems.BLANK_MODULE.get()));
        list.add(new ItemStack(ModItems.FATHOMLESS_SIGIL.get()));
        for (ResourceLocation group : ModuleRecipeGroups.getAllKnownGroups()) {
            ModuleRecipeGroups.GroupInfo info = ModuleRecipeGroups.getInfo(group);
            if (info == null || info.isModAvailable()) {
                list.add(ModuleRecipeGroups.createFilled(group));
            }
        }
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) {
                continue;
            }
            ItemStack probe = new ItemStack(item);
            if (SakuraMachineRecipe.isAnyPress(probe)
                    || SakuraMachineType.isWorldTransformTrigger(probe)
                    || SakuraMachineType.isAe2LtOverloadTntItem(item)
                    || SakuraEmporiumRegistry.resolveProfession(probe) != null
                    || SakuraEmporiumRegistry.isBrushItem(probe)
                    || SakuraEmporiumRegistry.isFrogspawnItem(probe)) {
                list.add(probe);
            }
        }
        cachedAllKnownModules = List.copyOf(list);
        return cachedAllKnownModules;
    }

    private static List<ItemStack> computeMissingModules(List<ItemStack> effectiveModules) {
        List<ItemStack> all = getAllKnownModules();
        List<ItemStack> missing = new ArrayList<>(all.size());
        for (ItemStack cand : all) {
            boolean present = false;
            for (ItemStack eff : effectiveModules) {
                if (ItemStack.isSameItemSameComponents(cand, eff)) {
                    present = true;
                    break;
                }
            }
            if (!present) {
                missing.add(cand);
            }
        }
        return missing;
    }

    /**
     * Wraps a real/virtual item inventory with read-only non-consumed catalyst slots from Catalyst Units.
     * Any recipe matcher that attempts to consume (extract with {@code simulate == false}) a catalyst slot
     * flips {@link #wasCatalystConsumed()} so consumed-input exploits are strictly rejected.
     */
    private static final class CatalystTrackingItemHandler extends ItemStackHandler {
        private final ItemStackHandler base;
        private final List<ItemStack> catalysts;
        private final int virtualCount;
        private boolean catalystConsumed = false;

        CatalystTrackingItemHandler(ItemStackHandler base, List<ItemStack> catalysts, int virtualCount) {
            super(1);
            this.base = base;
            this.catalysts = catalysts;
            this.virtualCount = Math.max(1, virtualCount);
        }

        public boolean wasCatalystConsumed() {
            return catalystConsumed;
        }

        public int getBaseSlotCount() {
            return base.getSlots();
        }

        @Override
        public int getSlots() {
            return base.getSlots() + catalysts.size();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            int baseSlots = base.getSlots();
            if (slot < 0) {
                return ItemStack.EMPTY;
            }
            if (slot < baseSlots) {
                return base.getStackInSlot(slot);
            }
            int idx = slot - baseSlots;
            if (idx < catalysts.size()) {
                return catalysts.get(idx).copyWithCount(virtualCount);
            }
            return ItemStack.EMPTY;
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            if (slot >= 0 && slot < base.getSlots()) {
                base.setStackInSlot(slot, stack);
            }
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= 0 && slot < base.getSlots()) {
                return base.insertItem(slot, stack, simulate);
            }
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < 0) {
                return ItemStack.EMPTY;
            }
            if (slot < base.getSlots()) {
                return base.extractItem(slot, amount, simulate);
            }
            if (!simulate && amount > 0) {
                this.catalystConsumed = true;
            }
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return Integer.MAX_VALUE;
        }
    }

    // =========================================================================
    // 1. AE2 Processing Pattern Validation (Strict Anti-Cheat Dry-Run + 4-State Diagnosis)
    // =========================================================================

    // Scoped flags for Dreamweaver-compatible Pantheon addon units (Multiplication, Lightning Collapse Matrix)
    private static final ThreadLocal<boolean[]> ADDON_UNIT_FLAGS = ThreadLocal.withInitial(() -> new boolean[2]);

    public static <T> T withAddonUnits(boolean hasMultiplicationUnit, boolean hasLightningCollapseMatrixUnit,
                                       java.util.function.Supplier<T> action) {
        boolean[] prev = ADDON_UNIT_FLAGS.get();
        boolean prevMult = prev[0];
        boolean prevMatrix = prev[1];
        prev[0] = hasMultiplicationUnit;
        prev[1] = hasLightningCollapseMatrixUnit;
        try {
            return action.get();
        } finally {
            prev[0] = prevMult;
            prev[1] = prevMatrix;
        }
    }

    public static PatternValidation validatePattern(
            Level level,
            IPatternDetails pattern,
            List<ItemStack> effectiveModules,
            @Nullable IGrid grid,
            IActionSource actionSource
    ) {
        return validatePattern(level, pattern, effectiveModules, List.of(), grid, actionSource);
    }

    public static PatternValidation validatePattern(
            Level level,
            IPatternDetails pattern,
            List<ItemStack> effectiveModules,
            List<ItemStack> effectiveCatalysts,
            @Nullable IGrid grid,
            IActionSource actionSource
    ) {
        if (pattern == null || pattern.getOutputs().isEmpty()) {
            return PatternValidation.INVALID;
        }
        List<GenericStack> claimedOutputs = mergeGenericStacks(pattern.getOutputs());
        if (claimedOutputs.isEmpty()) {
            return PatternValidation.INVALID;
        }

        // Collect primary pattern inputs
        List<GenericStack> rawInputs = new ArrayList<>();
        for (IPatternDetails.IInput inp : pattern.getInputs()) {
            GenericStack[] possible = inp.getPossibleInputs();
            if (possible.length == 0 || possible[0] == null) {
                continue;
            }
            long totalAmt = Math.max(1L, possible[0].amount() * Math.max(1L, inp.getMultiplier()));
            rawInputs.add(new GenericStack(possible[0].what(), totalAmt));
        }
        List<GenericStack> mergedInputs = mergeGenericStacks(rawInputs);

        com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper.OverloadNbtInfo overloadInfo =
                com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper.inspectOverloadPattern(pattern);
        boolean allowOmniversalFluidLcm =
                com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper.isOmniversalPattern(pattern)
                        && com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                                .isPureNonItem1000MbPattern(mergedInputs, claimedOutputs);

        PatternValidation primaryResult = validatePatternCore(
                level, mergedInputs, claimedOutputs, effectiveModules, effectiveCatalysts,
                grid, actionSource, overloadInfo.ignoreNbtInputItems(), overloadInfo.ignoreNbtOutputItems(),
                allowOmniversalFluidLcm);
        if (primaryResult.valid() || !overloadInfo.hasIgnoreNbtInputs()) {
            return primaryResult;
        }

        // For Overload Patterns with ignore-NBT inputs, retry with default-component items for those input slots
        List<GenericStack> normalizedInputs = new ArrayList<>(mergedInputs.size());
        boolean changed = false;
        for (GenericStack gs : mergedInputs) {
            if (gs.what() instanceof AEItemKey itemKey
                    && overloadInfo.isIgnoreNbtInputItem(itemKey.getItem())
                    && itemKey.hasComponents()) {
                normalizedInputs.add(new GenericStack(AEItemKey.of(itemKey.getItem()), gs.amount()));
                changed = true;
            } else {
                normalizedInputs.add(gs);
            }
        }
        if (!changed) {
            return primaryResult;
        }
        PatternValidation fallbackResult = validatePatternCore(
                level, mergeGenericStacks(normalizedInputs), claimedOutputs, effectiveModules, effectiveCatalysts,
                grid, actionSource, overloadInfo.ignoreNbtInputItems(), overloadInfo.ignoreNbtOutputItems(),
                allowOmniversalFluidLcm);
        return fallbackResult.valid() || primaryResult == PatternValidation.INVALID ? fallbackResult : primaryResult;
    }

    private static PatternValidation validatePatternCore(
            Level level,
            List<GenericStack> mergedInputs,
            List<GenericStack> claimedOutputs,
            List<ItemStack> effectiveModules,
            List<ItemStack> effectiveCatalysts,
            @Nullable IGrid grid,
            IActionSource actionSource,
            Set<Item> ignoreNbtInputItems,
            Set<Item> ignoreNbtOutputItems,
            boolean allowOmniversalFluidLcm
    ) {
        // Build virtual input containers representing exactly one execution of this pattern
        ItemStackHandler virtualItems = buildVirtualItemHandler(mergedInputs);
        FluidTank virtualFluid1 = new FluidTank(Integer.MAX_VALUE);
        FluidTank virtualFluid2 = new FluidTank(Integer.MAX_VALUE);
        DistinctGenericKeyInv virtualKeys = new DistinctGenericKeyInv(() -> {}, () -> Long.MAX_VALUE);
        for (GenericStack gs : mergedInputs) {
            if (gs.what() instanceof AEFluidKey fk) {
                int amt = (int) Math.min(Integer.MAX_VALUE, gs.amount());
                if (virtualFluid1.isEmpty()) {
                    virtualFluid1.setFluid(fk.toStack(amt));
                } else if (virtualFluid2.isEmpty()) {
                    virtualFluid2.setFluid(fk.toStack(amt));
                }
                virtualKeys.insert(fk, gs.amount(), Actionable.MODULATE, actionSource);
            } else if (!(gs.what() instanceof AEItemKey)) {
                virtualKeys.insert(gs.what(), gs.amount(), Actionable.MODULATE, actionSource);
            }
        }

        // ---- PASS 1: Strict Valid Check with installed modules & installed catalysts ----

        // Step A: Permafrost Pantheon exclusive recipes
        Optional<ExclusiveMatchResult> exclusive = tryMatchExclusiveForPattern(
                level, virtualItems, virtualFluid1, virtualKeys, claimedOutputs, ignoreNbtOutputItems, allowOmniversalFluidLcm);
        if (exclusive.isPresent()) {
            return new PatternValidation(PatternStatus.VALID, exclusive.get().energy(), exclusive.get().requirement(), exclusive.get().minTier());
        }

        // Step B: Sakura Harmonizer 1:1 OreDict / Tag unification check
        Optional<Double> harmonizerEnergy = tryMatchHarmonizerForPattern(
                mergedInputs, claimedOutputs, ignoreNbtInputItems, ignoreNbtOutputItems);
        if (harmonizerEnergy.isPresent()) {
            return new PatternValidation(PatternStatus.VALID, harmonizerEnergy.get(), PermafrostPantheonRecipe.Requirement.NONE, PermafrostPantheonTier.NONE);
        }

        // Step C: Custom SakuraMachineRecipes across all Pantheon-compatible machines (including Forger, Mixer, Bottling, Vacuum!)
        Optional<Double> customMachineEnergy = tryMatchCustomMachineForPattern(
                level, effectiveModules, effectiveCatalysts, virtualItems, virtualFluid1, virtualKeys,
                claimedOutputs, false, false, ignoreNbtOutputItems, allowOmniversalFluidLcm);
        if (customMachineEnergy.isPresent()) {
            return new PatternValidation(PatternStatus.VALID, customMachineEnergy.get(), PermafrostPantheonRecipe.Requirement.NONE, PermafrostPantheonTier.NONE);
        }

        // Step C2: Built-in module-free dynamic machines (Sakura Mixer, Bottling Station, Vacuum Station)
        Optional<Double> builtInEnergy = tryMatchBuiltInMachinesForPattern(
                level, mergedInputs, virtualFluid1, claimedOutputs, ignoreNbtOutputItems);
        if (builtInEnergy.isPresent()) {
            return new PatternValidation(PatternStatus.VALID, builtInEnergy.get(), PermafrostPantheonRecipe.Requirement.NONE, PermafrostPantheonTier.NONE);
        }

        // Step D: Sakura Emporium Villager / Wandering Trader trades
        Optional<Double> tradeEnergy = tryMatchEmporiumForPattern(
                level, effectiveModules, mergedInputs, claimedOutputs, ignoreNbtOutputItems);
        if (tradeEnergy.isPresent()) {
            return new PatternValidation(PatternStatus.VALID, tradeEnergy.get(), PermafrostPantheonRecipe.Requirement.NONE, PermafrostPantheonTier.NONE);
        }

        // Step E: All dynamic vanilla & external mod recipes across held modules (with Catalyst Unit support)
        Optional<Double> dynamicEnergy = tryMatchDynamicModulesForPattern(
                level, effectiveModules, effectiveCatalysts, mergedInputs, claimedOutputs,
                grid, actionSource, ignoreNbtOutputItems, allowOmniversalFluidLcm);
        if (dynamicEnergy.isPresent()) {
            return new PatternValidation(PatternStatus.VALID, dynamicEnergy.get(), PermafrostPantheonRecipe.Requirement.NONE, PermafrostPantheonTier.NONE);
        }

        // ---- PASS 2: Missing Catalyst Diagnosis (Orange) — installed modules suffice, only catalyst is missing ----
        if (tryMatchCustomMachineForPattern(
                level, effectiveModules, List.of(), virtualItems, virtualFluid1, virtualKeys,
                claimedOutputs, false, true, ignoreNbtOutputItems, allowOmniversalFluidLcm).isPresent()) {
            return PatternValidation.MISSING_CATALYST;
        }
        if (hasMissingCatalystForDynamicModules(level, effectiveModules, virtualItems, virtualFluid1, virtualFluid2, claimedOutputs)) {
            return PatternValidation.MISSING_CATALYST;
        }

        // ---- PASS 3: Missing Module Diagnosis (Yellow) — recipe is valid once the missing module is installed ----
        if (tryMatchCustomMachineForPattern(
                level, List.of(), effectiveCatalysts, virtualItems, virtualFluid1, virtualKeys,
                claimedOutputs, true, true, ignoreNbtOutputItems, allowOmniversalFluidLcm).isPresent()) {
            return PatternValidation.MISSING_MODULE;
        }
        List<ItemStack> missingModules = computeMissingModules(effectiveModules);
        if (!missingModules.isEmpty()) {
            if (tryMatchEmporiumForPattern(level, missingModules, mergedInputs, claimedOutputs, ignoreNbtOutputItems).isPresent()) {
                return PatternValidation.MISSING_MODULE;
            }
            if (tryMatchDynamicModulesForPattern(
                    level, missingModules, effectiveCatalysts, mergedInputs, claimedOutputs,
                    grid, actionSource, ignoreNbtOutputItems, allowOmniversalFluidLcm).isPresent()) {
                return PatternValidation.MISSING_MODULE;
            }
            if (hasMissingCatalystForDynamicModules(level, missingModules, virtualItems, virtualFluid1, virtualFluid2, claimedOutputs)) {
                return PatternValidation.MISSING_MODULE;
            }
        }

        // ---- PASS 4: Illegal / Invalid Pattern (Red) ----
        return PatternValidation.INVALID;
    }

    /**
     * Performs full prerequisite diagnosis for pattern upload, identifying the exact candidate module(s)
     * (any one of which satisfies the recipe) and/or missing catalyst(s) needed by the pattern.
     */
    public static MissingDiagnosis diagnosePattern(
            Level level,
            IPatternDetails pattern,
            List<ItemStack> effectiveModules,
            List<ItemStack> effectiveCatalysts,
            @Nullable IGrid grid,
            IActionSource actionSource
    ) {
        PatternValidation base = validatePattern(level, pattern, effectiveModules, effectiveCatalysts, grid, actionSource);
        if (base.valid()) {
            return MissingDiagnosis.VALID;
        }
        if (base.status() == PatternStatus.INVALID || pattern == null || pattern.getOutputs().isEmpty()) {
            return MissingDiagnosis.INVALID;
        }

        List<GenericStack> claimedOutputs = mergeGenericStacks(pattern.getOutputs());
        List<GenericStack> rawInputs = new ArrayList<>();
        for (IPatternDetails.IInput inp : pattern.getInputs()) {
            GenericStack[] possible = inp.getPossibleInputs();
            if (possible.length == 0 || possible[0] == null) {
                continue;
            }
            long totalAmt = Math.max(1L, possible[0].amount() * Math.max(1L, inp.getMultiplier()));
            rawInputs.add(new GenericStack(possible[0].what(), totalAmt));
        }
        List<GenericStack> mergedInputs = mergeGenericStacks(rawInputs);
        var overloadInfo = com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                .inspectOverloadPattern(pattern);
        boolean allowOmniversalFluidLcm =
                com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper.isOmniversalPattern(pattern)
                        && com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                                .isPureNonItem1000MbPattern(mergedInputs, claimedOutputs);

        ItemStackHandler virtualItems = buildVirtualItemHandler(mergedInputs);
        FluidTank virtualFluid1 = new FluidTank(Integer.MAX_VALUE);
        FluidTank virtualFluid2 = new FluidTank(Integer.MAX_VALUE);
        DistinctGenericKeyInv virtualKeys = new DistinctGenericKeyInv(() -> {}, () -> Long.MAX_VALUE);
        for (GenericStack gs : mergedInputs) {
            if (gs.what() instanceof AEFluidKey fk) {
                int amt = (int) Math.min(Integer.MAX_VALUE, gs.amount());
                if (virtualFluid1.isEmpty()) {
                    virtualFluid1.setFluid(fk.toStack(amt));
                } else if (virtualFluid2.isEmpty()) {
                    virtualFluid2.setFluid(fk.toStack(amt));
                }
                virtualKeys.insert(fk, gs.amount(), Actionable.MODULATE, actionSource);
            } else if (!(gs.what() instanceof AEItemKey)) {
                virtualKeys.insert(gs.what(), gs.amount(), Actionable.MODULATE, actionSource);
            }
        }

        // 1. Installed modules already suffice — only catalyst(s) are missing
        List<ItemStack> installedOnlyMissingCats = new ArrayList<>();
        collectCustomMachineMissingPrereqs(
                level, effectiveModules, effectiveCatalysts, virtualItems, virtualFluid1, virtualKeys,
                claimedOutputs, overloadInfo.ignoreNbtOutputItems(), allowOmniversalFluidLcm,
                false, null, installedOnlyMissingCats);
        for (ItemStack mod : effectiveModules) {
            for (ItemStack cat : findMissingCatalystsForDynamicModule(
                    level, mod, virtualItems, virtualFluid1, virtualFluid2, claimedOutputs)) {
                addUniqueStack(installedOnlyMissingCats, cat);
            }
        }
        if (!installedOnlyMissingCats.isEmpty()) {
            return new MissingDiagnosis(
                    PatternStatus.MISSING_CATALYST,
                    List.of(),
                    List.copyOf(installedOnlyMissingCats)
            );
        }

        // 2. Module(s) are missing — collect all candidate modules that can run this recipe
        List<ItemStack> freeCandidateModules = new ArrayList<>();
        List<ItemStack> catalystCandidateModules = new ArrayList<>();
        List<ItemStack> catalystRequiredItems = new ArrayList<>();

        // 2a. Custom SakuraMachineRecipes
        collectCustomMachineMissingPrereqs(
                level, effectiveModules, effectiveCatalysts, virtualItems, virtualFluid1, virtualKeys,
                claimedOutputs, overloadInfo.ignoreNbtOutputItems(), allowOmniversalFluidLcm,
                true, freeCandidateModules, null);
        if (freeCandidateModules.isEmpty()) {
            collectCustomMachineMissingPrereqs(
                    level, effectiveModules, effectiveCatalysts, virtualItems, virtualFluid1, virtualKeys,
                    claimedOutputs, overloadInfo.ignoreNbtOutputItems(), allowOmniversalFluidLcm,
                    true, catalystCandidateModules, catalystRequiredItems);
        }

        // 2b. Missing Emporium / Dynamic Modules
        List<ItemStack> missingModules = computeMissingModules(effectiveModules);
        for (ItemStack mod : missingModules) {
            List<ItemStack> singleMod = List.of(mod);
            if (tryMatchEmporiumForPattern(level, singleMod, mergedInputs, claimedOutputs, overloadInfo.ignoreNbtOutputItems()).isPresent()
                    || tryMatchDynamicModulesForPattern(
                            level, singleMod, effectiveCatalysts, mergedInputs, claimedOutputs,
                            grid, actionSource, overloadInfo.ignoreNbtOutputItems(), allowOmniversalFluidLcm).isPresent()) {
                addUniqueStack(freeCandidateModules, mod);
            } else {
                List<ItemStack> neededCats = findMissingCatalystsForDynamicModule(
                        level, mod, virtualItems, virtualFluid1, virtualFluid2, claimedOutputs);
                if (!neededCats.isEmpty()) {
                    addUniqueStack(catalystCandidateModules, mod);
                    for (ItemStack cat : neededCats) {
                        addUniqueStack(catalystRequiredItems, cat);
                    }
                }
            }
        }

        if (!freeCandidateModules.isEmpty()) {
            return new MissingDiagnosis(
                    PatternStatus.MISSING_MODULE,
                    List.copyOf(freeCandidateModules),
                    List.of()
            );
        }
        if (!catalystCandidateModules.isEmpty() || !catalystRequiredItems.isEmpty()) {
            return new MissingDiagnosis(
                    PatternStatus.MISSING_MODULE,
                    List.copyOf(catalystCandidateModules),
                    List.copyOf(catalystRequiredItems)
            );
        }
        return new MissingDiagnosis(base.status(), List.of(), List.of());
    }

    private static void addUniqueStack(List<ItemStack> list, ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        for (ItemStack existing : list) {
            if (ItemStack.isSameItemSameComponents(existing, stack)) {
                return;
            }
        }
        list.add(stack.copyWithCount(1));
    }

    private static ItemStack resolveModuleItemStack(@Nullable ResourceLocation moldId) {
        if (moldId == null) {
            return ItemStack.EMPTY;
        }
        if (ModuleRecipeGroups.getInfo(moldId) != null) {
            return ModuleRecipeGroups.createFilled(moldId);
        }
        Item item = BuiltInRegistries.ITEM.get(moldId);
        return item != Items.AIR ? new ItemStack(item) : ItemStack.EMPTY;
    }

    private static void collectCustomMachineMissingPrereqs(
            Level level,
            List<ItemStack> effectiveModules,
            List<ItemStack> effectiveCatalysts,
            ItemStackHandler virtualItems,
            FluidTank virtualFluid1,
            DistinctGenericKeyInv keys,
            List<GenericStack> claimedOutputs,
            Set<Item> ignoreNbtOutputItems,
            boolean allowOmniversalFluidLcm,
            boolean allowMissingModule,
            @Nullable List<ItemStack> outCandidateModules,
            @Nullable List<ItemStack> outMissingCatalysts
    ) {
        List<ItemStack> itemList = toItemList(virtualItems);
        List<FluidStack> multiFluids = extractMultiFluids(keys, virtualFluid1);
        var all = level.getRecipeManager().getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get());

        for (RecipeHolder<SakuraMachineRecipe> holder : all) {
            SakuraMachineRecipe recipe = holder.value();
            if (!isPantheonCompatibleMachine(recipe.machine())) {
                continue;
            }
            boolean hasMod = !recipe.machine().hasFunctionSlot()
                    || hasMatchingModule(recipe.resolveEffectiveMoldId(), effectiveModules);
            if (!hasMod && !allowMissingModule) {
                continue;
            }
            boolean hasCat = true;
            if (recipe.catalyst().isPresent()) {
                hasCat = false;
                for (ItemStack c : effectiveCatalysts) {
                    if (!c.isEmpty() && recipe.catalyst().get().test(c)) {
                        hasCat = true;
                        break;
                    }
                }
                if (!hasCat) {
                    for (ItemStack s : itemList) {
                        if (!s.isEmpty() && recipe.catalyst().get().test(s)) {
                            hasCat = true;
                            break;
                        }
                    }
                }
            }
            if (!hasCat && outMissingCatalysts == null) {
                continue;
            }
            if (hasMod && hasCat) {
                continue;
            }
            int[] singleConsume = recipe.matchItemInputs(itemList);
            if (singleConsume == null) {
                continue;
            }
            int maxScale = 1_048_576;
            for (int i = 0; i < singleConsume.length; i++) {
                if (singleConsume[i] > 0) {
                    maxScale = Math.min(maxScale, itemList.get(i).getCount() / singleConsume[i]);
                }
            }
            List<SizedFluidIngredient> reqFluids = recipe.allFluidInputs();
            if (!reqFluids.isEmpty()) {
                int[] fluidConsumed = recipe.matchMultiFluidInputs(multiFluids);
                if (fluidConsumed == null) {
                    continue;
                }
                for (int i = 0; i < fluidConsumed.length; i++) {
                    if (fluidConsumed[i] > 0) {
                        maxScale = Math.min(maxScale, multiFluids.get(i).getAmount() / fluidConsumed[i]);
                    }
                }
            }
            if (!recipe.genericKeyInputs().isEmpty()) {
                boolean keysOk = true;
                for (GenericStack reqKey : recipe.genericKeyInputs()) {
                    if (reqKey == null || reqKey.what() == null || reqKey.amount() <= 0L) {
                        continue;
                    }
                    long avail = keys.getAmountOf(reqKey.what());
                    if (avail < reqKey.amount()) {
                        keysOk = false;
                        break;
                    }
                    maxScale = (int) Math.min(maxScale, Math.min(Integer.MAX_VALUE, avail / reqKey.amount()));
                }
                if (!keysOk) {
                    continue;
                }
            }
            List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> reqChems = recipe.allChemicalInputs();
            if (!reqChems.isEmpty()) {
                boolean chemsOk = true;
                for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec reqChem : reqChems) {
                    AEKey chemKey = PhasorChemicalBridge.createAeKeyById(reqChem.chemicalId());
                    if (chemKey == null) {
                        chemsOk = false;
                        break;
                    }
                    long avail = keys.getAmountOf(chemKey);
                    if (avail < reqChem.amount()) {
                        chemsOk = false;
                        break;
                    }
                    maxScale = (int) Math.min(maxScale, Math.min(Integer.MAX_VALUE, avail / reqChem.amount()));
                }
                if (!chemsOk) {
                    continue;
                }
            }
            if (maxScale <= 0) {
                continue;
            }
            List<GenericStack> combinedKeyOuts = combineKeyAndChemicalOutputs(recipe.genericKeyOutputs(), recipe.allChemicalOutputs());
            if (combinedKeyOuts == null) {
                continue;
            }
            List<GenericStack> unitOutputs = toGenericOutputs(recipe.copyItemOutputs(), recipe.fluidOutput(), combinedKeyOuts);
            int allowedScale = 1;
            if (allowOmniversalFluidLcm && recipe.itemInputs().isEmpty() && recipe.copyItemOutputs().isEmpty()) {
                List<Long> unitAmounts = collectNonItemUnitAmounts(reqFluids, recipe.genericKeyInputs(), reqChems, unitOutputs);
                allowedScale = (int) com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                        .computeFluidBucketLcmScale(unitAmounts);
            }
            int scale = findCoveringScale(unitOutputs, claimedOutputs, Math.min(maxScale, allowedScale), ignoreNbtOutputItems);
            if (scale == 1 || (allowOmniversalFluidLcm && allowedScale > 1 && scale == allowedScale)) {
                if (!hasMod && outCandidateModules != null) {
                    addUniqueStack(outCandidateModules, resolveModuleItemStack(recipe.resolveEffectiveMoldId()));
                }
                if (!hasCat && outMissingCatalysts != null && recipe.catalyst().isPresent()) {
                    for (ItemStack c : recipe.catalyst().get().getItems()) {
                        if (!c.isEmpty()) {
                            addUniqueStack(outMissingCatalysts, c);
                        }
                    }
                }
            }
        }
    }

    private static boolean hasMissingCatalystForDynamicModules(
            Level level,
            List<ItemStack> modules,
            ItemStackHandler virtualItems,
            FluidTank virtualFluid1,
            FluidTank virtualFluid2,
            List<GenericStack> claimedOutputs
    ) {
        for (ItemStack mod : modules) {
            if (!findMissingCatalystsForDynamicModule(level, mod, virtualItems, virtualFluid1, virtualFluid2, claimedOutputs).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static List<ItemStack> findMissingCatalystsForDynamicModule(
            Level level,
            ItemStack mod,
            ItemStackHandler virtualItems,
            FluidTank virtualFluid1,
            FluidTank virtualFluid2,
            List<GenericStack> claimedOutputs
    ) {
        ResourceLocation fnGroup = ModuleRecipeGroups.getRecipeGroup(mod);
        if (fnGroup == null || claimedOutputs == null || claimedOutputs.isEmpty()) {
            return List.of();
        }
        List<ItemStack> claimedItems = new ArrayList<>();
        FluidStack claimedFluid = FluidStack.EMPTY;
        boolean allItems = true;
        for (GenericStack gs : claimedOutputs) {
            if (gs.what() instanceof AEItemKey ik) {
                claimedItems.add(ik.toStack((int) Math.min(Integer.MAX_VALUE, Math.max(1L, gs.amount()))));
            } else if (gs.what() instanceof AEFluidKey fk && claimedOutputs.size() == 1) {
                allItems = false;
                claimedFluid = fk.toStack((int) Math.min(Integer.MAX_VALUE, Math.max(1L, gs.amount())));
            } else {
                allItems = false;
            }
        }

        if (allItems && !claimedItems.isEmpty()) {
            if (ModuleRecipeGroups.CRYSTAL.equals(fnGroup)
                    || ModuleRecipeGroups.CRYSTAL_DUST.equals(fnGroup)
                    || ModuleRecipeGroups.CRYSTAL_CLUSTER.equals(fnGroup)
                    || ModuleRecipeGroups.LARGE_CRYSTAL_BUD.equals(fnGroup)
                    || ModuleRecipeGroups.MEDIUM_CRYSTAL_BUD.equals(fnGroup)
                    || ModuleRecipeGroups.SMALL_CRYSTAL_BUD.equals(fnGroup)) {
                List<ItemStack> unitClaimed = claimedItems.stream().map(s -> s.copyWithCount(1)).toList();
                return CrystalGrowthRegistry.findCatalystsProducing(fnGroup, unitClaimed);
            }
            if (ModuleRecipeGroups.PLANTING.equals(fnGroup)) {
                int waterMb = (!virtualFluid1.isEmpty() && virtualFluid1.getFluid().getFluid() == Fluids.WATER)
                        ? virtualFluid1.getFluidAmount() : 0;
                List<ItemStack> unitClaimed = claimedItems.stream().map(s -> s.copyWithCount(1)).toList();
                return PlantCultivationRegistry.findCatalystsProducing(unitClaimed, waterMb);
            }
            if (ModuleRecipeGroups.IE_METAL_PRESS.equals(fnGroup)) {
                return ImmersiveEngineeringRecipeCompat.findMetalPressMissingMolds(level, virtualItems, claimedItems);
            }
            if (ModuleRecipeGroups.IE_CLOCHE.equals(fnGroup)) {
                List<ItemStack> unitClaimed = claimedItems.stream().map(s -> s.copyWithCount(1)).toList();
                return ImmersiveEngineeringRecipeCompat.findClocheMissingSeeds(level, virtualFluid1, unitClaimed);
            }
        }
        if (!claimedFluid.isEmpty() && ModuleRecipeGroups.IE_REFINERY.equals(fnGroup)) {
            return ImmersiveEngineeringRecipeCompat.findRefineryMissingCatalysts(level, virtualFluid1, virtualFluid2, claimedFluid);
        }
        return List.of();
    }

    private static Optional<Double> tryMatchBuiltInMachinesForPattern(
            Level level,
            List<GenericStack> mergedInputs,
            FluidTank virtualFluid1,
            List<GenericStack> claimedOutputs,
            Set<Item> ignoreNbtOutputItems
    ) {
        int maxScale = 1;
        // 1. Sakura Bottling Station
        if (!virtualFluid1.isEmpty()) {
            ItemStackHandler items = buildVirtualItemHandler(mergedInputs);
            FluidTank fl = new FluidTank(Integer.MAX_VALUE);
            fl.setFluid(virtualFluid1.getFluid().copy());
            CapturingSink cap = new CapturingSink();
            Optional<MachineDynamicMatch> bottling = SakuraBottlingRecipeHelper.matchBottling(items, fl, null, maxScale, cap);
            if (bottling.isPresent()) {
                bottling.get().completeAction().run();
                if (coversClaimedOutputs(cap.getCaptured(), claimedOutputs, ignoreNbtOutputItems)) {
                    return Optional.of(Math.max(1.0, bottling.get().baseEnergy() * Math.max(1, bottling.get().batchCount())));
                }
            }
        }
        // 2. Sakura Vacuum Station
        {
            ItemStackHandler items = buildVirtualItemHandler(mergedInputs);
            FluidTank outTank = new FluidTank(Integer.MAX_VALUE);
            CapturingSink cap = new CapturingSink();
            Optional<MachineDynamicMatch> vacuum = SakuraVacuumRecipeHelper.matchVacuum(level, items, outTank, null, maxScale, cap);
            if (vacuum.isPresent()) {
                vacuum.get().completeAction().run();
                if (coversClaimedOutputs(cap.getCaptured(), claimedOutputs, ignoreNbtOutputItems)) {
                    return Optional.of(Math.max(1.0, vacuum.get().baseEnergy() * Math.max(1, vacuum.get().batchCount())));
                }
            }
        }
        // 3. Sakura Mixer (Brewing & Water Filling: 3 identical bottles + optional reagent / water)
        {
            ItemStackHandler mixerInv = buildMixerVirtualHandler(level, mergedInputs);
            if (mixerInv != null) {
                FluidTank fl = new FluidTank(Integer.MAX_VALUE);
                if (!virtualFluid1.isEmpty()) {
                    fl.setFluid(virtualFluid1.getFluid().copy());
                }
                CapturingSink cap = new CapturingSink();
                Optional<MachineDynamicMatch> mixer = SakuraMixerRecipeHelper.matchMixer(level, mixerInv, fl, maxScale, cap);
                if (mixer.isPresent()) {
                    mixer.get().completeAction().run();
                    if (coversClaimedOutputs(cap.getCaptured(), claimedOutputs, ignoreNbtOutputItems)) {
                        return Optional.of(Math.max(1.0, mixer.get().baseEnergy() * Math.max(1, mixer.get().batchCount())));
                    }
                }
            }
        }
        return Optional.empty();
    }

    @Nullable
    private static ItemStackHandler buildMixerVirtualHandler(Level level, List<GenericStack> mergedInputs) {
        ItemStack bottleTemplate = ItemStack.EMPTY;
        int bottleGroups = 0;
        ItemStack reagent = ItemStack.EMPTY;
        for (GenericStack gs : mergedInputs) {
            if (!(gs.what() instanceof AEItemKey ik) || gs.amount() <= 0L) {
                continue;
            }
            ItemStack probe = ik.toStack(1);
            if (bottleTemplate.isEmpty() && gs.amount() >= 3L && SakuraMixerRecipeHelper.isBottleInput(level, probe)) {
                bottleTemplate = probe;
                bottleGroups = (int) Math.min(Integer.MAX_VALUE, gs.amount() / 3L);
            } else if (reagent.isEmpty() && SakuraMixerRecipeHelper.isReagentInput(level, probe)) {
                reagent = ik.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount()));
            }
        }
        if (bottleTemplate.isEmpty() || bottleGroups <= 0) {
            return null;
        }
        ItemStackHandler inv = new ItemStackHandler(4) {
            @Override
            public int getSlotLimit(int slot) {
                return Integer.MAX_VALUE;
            }
        };
        if (!reagent.isEmpty()) {
            inv.setStackInSlot(0, reagent);
        }
        inv.setStackInSlot(1, bottleTemplate.copyWithCount(bottleGroups));
        inv.setStackInSlot(2, bottleTemplate.copyWithCount(bottleGroups));
        inv.setStackInSlot(3, bottleTemplate.copyWithCount(bottleGroups));
        return inv;
    }

    private record ExclusiveMatchResult(
            double energy,
            PermafrostPantheonRecipe.Requirement requirement,
            PermafrostPantheonTier minTier
    ) {
    }

    private static List<FluidStack> extractFluidsFromGenericKeys(
            @Nullable DistinctGenericKeyInv keys,
            @Nullable FluidTank fallbackFluid
    ) {
        List<FluidStack> result = new ArrayList<>();
        if (keys != null) {
            for (int i = 0; i < keys.size(); i++) {
                AEKey k = keys.getKey(i);
                long amt = keys.getAmount(i);
                if (k instanceof AEFluidKey fk && amt > 0L) {
                    result.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, amt)));
                }
            }
        }
        if (result.isEmpty() && fallbackFluid != null && !fallbackFluid.isEmpty()) {
            result.add(fallbackFluid.getFluid().copy());
        }
        return result;
    }

    private static Optional<ExclusiveMatchResult> tryMatchExclusiveForPattern(
            Level level,
            ItemStackHandler items,
            FluidTank fluid,
            DistinctGenericKeyInv keys,
            List<GenericStack> claimedOutputs,
            Set<Item> ignoreNbtOutputItems,
            boolean allowOmniversalFluidLcm
    ) {
        List<ItemStack> itemList = toItemList(items);
        List<FluidStack> multiFluids = extractFluidsFromGenericKeys(keys, fluid);
        List<RecipeHolder<PermafrostPantheonRecipe>> recipes = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.PERMAFROST_PANTHEON_TYPE.get());
        for (RecipeHolder<PermafrostPantheonRecipe> holder : recipes) {
            PermafrostPantheonRecipe recipe = holder.value();
            int[] singleConsume = recipe.matchItemInputs(itemList);
            if (singleConsume == null) {
                continue;
            }
            int maxScale = Integer.MAX_VALUE;
            for (int i = 0; i < singleConsume.length; i++) {
                if (singleConsume[i] > 0) {
                    maxScale = Math.min(maxScale, itemList.get(i).getCount() / singleConsume[i]);
                }
            }
            List<SizedFluidIngredient> reqFluids = recipe.allFluidInputs();
            if (!reqFluids.isEmpty()) {
                int[] fluidConsumed = recipe.matchMultiFluidInputs(multiFluids);
                if (fluidConsumed == null) {
                    continue;
                }
                for (int i = 0; i < fluidConsumed.length; i++) {
                    if (fluidConsumed[i] > 0) {
                        maxScale = Math.min(maxScale, multiFluids.get(i).getAmount() / fluidConsumed[i]);
                    }
                }
            }
            if (!recipe.genericKeyInputs().isEmpty()) {
                boolean keysOk = true;
                for (GenericStack reqKey : recipe.genericKeyInputs()) {
                    if (reqKey == null || reqKey.what() == null || reqKey.amount() <= 0L) {
                        continue;
                    }
                    long avail = keys.getAmountOf(reqKey.what());
                    if (avail < reqKey.amount()) {
                        keysOk = false;
                        break;
                    }
                    long scaleByKey = avail / reqKey.amount();
                    maxScale = (int) Math.min(maxScale, Math.min(Integer.MAX_VALUE, scaleByKey));
                }
                if (!keysOk) {
                    continue;
                }
            }
            List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> reqChems = recipe.allChemicalInputs();
            if (!reqChems.isEmpty()) {
                boolean chemsOk = true;
                for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec reqChem : reqChems) {
                    AEKey chemKey = PhasorChemicalBridge.createAeKeyById(reqChem.chemicalId());
                    if (chemKey == null) {
                        chemsOk = false;
                        break;
                    }
                    long avail = keys.getAmountOf(chemKey);
                    if (avail < reqChem.amount()) {
                        chemsOk = false;
                        break;
                    }
                    long scaleByChem = avail / reqChem.amount();
                    maxScale = (int) Math.min(maxScale, Math.min(Integer.MAX_VALUE, scaleByChem));
                }
                if (!chemsOk) {
                    continue;
                }
            }
            if (maxScale <= 0) {
                continue;
            }
            List<GenericStack> combinedKeyOuts = combineKeyAndChemicalOutputs(recipe.genericKeyOutputs(), recipe.allChemicalOutputs());
            if (combinedKeyOuts == null) {
                continue;
            }
            List<GenericStack> unitOutputs = toGenericOutputs(
                    recipe.copyItemOutputs(), recipe.fluidOutput(), combinedKeyOuts);
            int allowedScale = 1;
            if (allowOmniversalFluidLcm && recipe.itemInputs().isEmpty() && recipe.copyItemOutputs().isEmpty()) {
                List<Long> unitAmounts = collectNonItemUnitAmounts(reqFluids, recipe.genericKeyInputs(), reqChems, unitOutputs);
                allowedScale = (int) com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                        .computeFluidBucketLcmScale(unitAmounts);
            }
            // Strictly enforce 1:1 original recipe, except exact 1B (1000 mB) LCM scale for pure fluid/chemical Omniversal Patterns
            int scale = findCoveringScale(unitOutputs, claimedOutputs, Math.min(maxScale, allowedScale), ignoreNbtOutputItems);
            if (scale == 1 || (allowOmniversalFluidLcm && allowedScale > 1 && scale == allowedScale)) {
                return Optional.of(new ExclusiveMatchResult(
                        Math.max(1.0, recipe.energy() * scale),
                        recipe.requirement(),
                        recipe.minTier()
                ));
            }
        }
        return Optional.empty();
    }

    private static Optional<Double> tryMatchHarmonizerForPattern(
            List<GenericStack> inputs,
            List<GenericStack> outputs,
            Set<Item> ignoreNbtInputItems,
            Set<Item> ignoreNbtOutputItems
    ) {
        if (inputs.size() != 1 || outputs.size() != 1) {
            return Optional.empty();
        }
        GenericStack in = inputs.getFirst();
        GenericStack out = outputs.getFirst();
        if (!(in.what() instanceof AEItemKey inKey) || !(out.what() instanceof AEItemKey outKey)) {
            return Optional.empty();
        }
        if (in.amount() != 1L || out.amount() != 1L) {
            return Optional.empty();
        }
        ItemStack inStack = inKey.toStack(1);
        ItemStack outStack = outKey.toStack(1);
        if (!ignoreNbtInputItems.contains(inStack.getItem()) && (inStack.isDamaged() || inStack.isEnchanted())) {
            return Optional.empty();
        }
        if (!ignoreNbtOutputItems.contains(outStack.getItem()) && (outStack.isDamaged() || outStack.isEnchanted())) {
            return Optional.empty();
        }
        Set<TagKey<Item>> inTags = SakuraHarmonizerRegistry.getValidTags(inStack.getItem());
        Set<TagKey<Item>> outTags = SakuraHarmonizerRegistry.getValidTags(outStack.getItem());
        if (inTags.isEmpty() || outTags.isEmpty()) {
            return Optional.empty();
        }
        for (TagKey<Item> t : inTags) {
            if (outTags.contains(t)) {
                return Optional.of(SakuraHarmonizerRegistry.ENERGY_PER_ITEM * in.amount());
            }
        }
        return Optional.empty();
    }

    private static Optional<Double> tryMatchCustomMachineForPattern(
            Level level,
            List<ItemStack> effectiveModules,
            List<ItemStack> effectiveCatalysts,
            ItemStackHandler items,
            FluidTank fluid,
            DistinctGenericKeyInv keys,
            List<GenericStack> claimedOutputs,
            boolean ignoreModule,
            boolean ignoreCatalyst,
            Set<Item> ignoreNbtOutputItems,
            boolean allowOmniversalFluidLcm
    ) {
        List<ItemStack> itemList = toItemList(items);
        List<FluidStack> multiFluids = extractMultiFluids(keys, fluid);
        List<RecipeHolder<SakuraMachineRecipe>> all = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get());

        for (RecipeHolder<SakuraMachineRecipe> holder : all) {
            SakuraMachineRecipe recipe = holder.value();
            if (!isPantheonCompatibleMachine(recipe.machine())) {
                continue;
            }
            if (!ignoreModule && recipe.machine().hasFunctionSlot()
                    && !hasMatchingModule(recipe.resolveEffectiveMoldId(), effectiveModules)) {
                continue;
            }
            // Optional catalyst check (Germinator etc.): check Catalyst Units first, then pattern inputs
            if (!ignoreCatalyst && recipe.catalyst().isPresent()) {
                boolean hasCat = false;
                for (ItemStack c : effectiveCatalysts) {
                    if (!c.isEmpty() && recipe.catalyst().get().test(c)) {
                        hasCat = true;
                        break;
                    }
                }
                if (!hasCat) {
                    for (ItemStack s : itemList) {
                        if (!s.isEmpty() && recipe.catalyst().get().test(s)) {
                            hasCat = true;
                            break;
                        }
                    }
                }
                if (!hasCat) {
                    continue;
                }
            }
            int[] singleConsume = recipe.matchItemInputs(itemList);
            if (singleConsume == null) {
                continue;
            }
            int maxScale = 1_048_576;
            for (int i = 0; i < singleConsume.length; i++) {
                if (singleConsume[i] > 0) {
                    maxScale = Math.min(maxScale, itemList.get(i).getCount() / singleConsume[i]);
                }
            }
            List<SizedFluidIngredient> reqFluids = recipe.allFluidInputs();
            if (!reqFluids.isEmpty()) {
                int[] fluidConsumed = recipe.matchMultiFluidInputs(multiFluids);
                if (fluidConsumed == null) {
                    continue;
                }
                for (int i = 0; i < fluidConsumed.length; i++) {
                    if (fluidConsumed[i] > 0) {
                        maxScale = Math.min(maxScale, multiFluids.get(i).getAmount() / fluidConsumed[i]);
                    }
                }
            }
            if (!recipe.genericKeyInputs().isEmpty()) {
                boolean keysOk = true;
                for (GenericStack reqKey : recipe.genericKeyInputs()) {
                    if (reqKey == null || reqKey.what() == null || reqKey.amount() <= 0L) {
                        continue;
                    }
                    long avail = keys.getAmountOf(reqKey.what());
                    if (avail < reqKey.amount()) {
                        keysOk = false;
                        break;
                    }
                    maxScale = (int) Math.min(maxScale, Math.min(Integer.MAX_VALUE, avail / reqKey.amount()));
                }
                if (!keysOk) {
                    continue;
                }
            }
            List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> reqChems = recipe.allChemicalInputs();
            if (!reqChems.isEmpty()) {
                boolean chemsOk = true;
                for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec reqChem : reqChems) {
                    AEKey chemKey = PhasorChemicalBridge.createAeKeyById(reqChem.chemicalId());
                    if (chemKey == null) {
                        chemsOk = false;
                        break;
                    }
                    long avail = keys.getAmountOf(chemKey);
                    if (avail < reqChem.amount()) {
                        chemsOk = false;
                        break;
                    }
                    maxScale = (int) Math.min(maxScale, Math.min(Integer.MAX_VALUE, avail / reqChem.amount()));
                }
                if (!chemsOk) {
                    continue;
                }
            }
            if (maxScale <= 0) {
                continue;
            }
            List<GenericStack> combinedKeyOuts = combineKeyAndChemicalOutputs(recipe.genericKeyOutputs(), recipe.allChemicalOutputs());
            if (combinedKeyOuts == null) {
                continue;
            }
            List<GenericStack> unitOutputs = toGenericOutputs(recipe.copyItemOutputs(), recipe.fluidOutput(), combinedKeyOuts);
            int allowedScale = 1;
            if (allowOmniversalFluidLcm && recipe.itemInputs().isEmpty() && recipe.copyItemOutputs().isEmpty()) {
                List<Long> unitAmounts = collectNonItemUnitAmounts(reqFluids, recipe.genericKeyInputs(), reqChems, unitOutputs);
                allowedScale = (int) com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                        .computeFluidBucketLcmScale(unitAmounts);
            }
            // Strictly enforce 1:1 original recipe, except exact 1B (1000 mB) LCM scale for pure fluid/chemical Omniversal Patterns
            int scale = findCoveringScale(unitOutputs, claimedOutputs, Math.min(maxScale, allowedScale), ignoreNbtOutputItems);
            if (scale == 1 || (allowOmniversalFluidLcm && allowedScale > 1 && scale == allowedScale)) {
                return Optional.of(Math.max(1.0, recipe.energy() * scale));
            }
        }
        return Optional.empty();
    }

    private static List<Long> collectNonItemUnitAmounts(
            List<SizedFluidIngredient> reqFluids,
            List<GenericStack> genericInputs,
            List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> reqChems,
            List<GenericStack> unitOutputs
    ) {
        List<Long> amounts = new ArrayList<>();
        for (SizedFluidIngredient fl : reqFluids) {
            if (fl != null && fl.amount() > 0) {
                amounts.add((long) fl.amount());
            }
        }
        for (GenericStack gs : genericInputs) {
            if (gs != null && gs.amount() > 0L) {
                amounts.add(gs.amount());
            }
        }
        for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec ch : reqChems) {
            if (ch != null && ch.amount() > 0L) {
                amounts.add(ch.amount());
            }
        }
        for (GenericStack out : unitOutputs) {
            if (out != null && out.amount() > 0L) {
                amounts.add(out.amount());
            }
        }
        return amounts;
    }

    @Nullable
    private static List<GenericStack> combineKeyAndChemicalOutputs(
            List<GenericStack> genericOuts,
            List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> chemOuts
    ) {
        if (chemOuts == null || chemOuts.isEmpty()) {
            return genericOuts == null ? List.of() : genericOuts;
        }
        List<GenericStack> merged = new ArrayList<>((genericOuts == null ? 0 : genericOuts.size()) + chemOuts.size());
        if (genericOuts != null) {
            merged.addAll(genericOuts);
        }
        for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : chemOuts) {
            AEKey chemKey = PhasorChemicalBridge.createAeKeyById(cs.chemicalId());
            if (chemKey == null) {
                return null;
            }
            merged.add(new GenericStack(chemKey, cs.amount()));
        }
        return merged;
    }

    private static Optional<Double> tryMatchEmporiumForPattern(
            Level level,
            List<ItemStack> effectiveModules,
            List<GenericStack> inputs,
            List<GenericStack> claimedOutputs,
            Set<Item> ignoreNbtOutputItems
    ) {
        if (claimedOutputs.size() != 1 || !(claimedOutputs.getFirst().what() instanceof AEItemKey outKey)) {
            return Optional.empty();
        }
        boolean ignoreOutNbt = ignoreNbtOutputItems.contains(outKey.getItem());
        long claimedOutAmt = claimedOutputs.getFirst().amount();
        ItemStackHandler inv = buildVirtualItemHandler(inputs);

        for (ItemStack mod : effectiveModules) {
            boolean brush = SakuraEmporiumRegistry.isBrushItem(mod);
            boolean frog = !brush && SakuraEmporiumRegistry.isFrogspawnItem(mod);
            boolean wanderer = !brush && !frog && SakuraEmporiumRegistry.isWanderingTraderMode(mod);
            var prof = (brush || frog || wanderer) ? null : SakuraEmporiumRegistry.resolveProfession(mod);
            if (!brush && !frog && !wanderer && prof == null) {
                continue;
            }
            List<SakuraEmporiumRegistry.TradeEntry> trades = brush
                    ? SakuraEmporiumRegistry.collectArchaeologyTrades(level)
                    : frog
                            ? SakuraEmporiumRegistry.collectFroglightTrades()
                            : SakuraEmporiumRegistry.collectTrades(level, prof);
            for (SakuraEmporiumRegistry.TradeEntry trade : trades) {
                ItemStack res = trade.result();
                boolean sameOut = ignoreOutNbt
                        ? ItemStack.isSameItem(res, outKey.toStack(1))
                        : ItemStack.isSameItemSameComponents(res, outKey.toStack(1));
                if (!sameOut) {
                    continue;
                }
                int unitOut = Math.max(1, res.getCount());
                if (claimedOutAmt > unitOut) {
                    continue;
                }
                int neededScale = 1;
                // Check if virtual inv satisfies 1 execution of costA + costB
                CapturingSink cap = new CapturingSink();
                ItemStackHandler copyInv = cloneItemHandler(inv);
                Optional<MachineDynamicMatch> match = SakuraEmporiumRegistry.matchTrade(
                        level, mod, copyInv, neededScale, new FilteringTradeSink(res, ignoreOutNbt, cap));
                if (match.isPresent()) {
                    match.get().completeAction().run();
                    if (coversClaimedOutputs(cap.getCaptured(), claimedOutputs, ignoreNbtOutputItems)) {
                        return Optional.of(Math.max(1.0, match.get().baseEnergy() * match.get().batchCount()));
                    }
                }
            }
        }
        return Optional.empty();
    }

    private static Optional<Double> tryMatchDynamicModulesForPattern(
            Level level,
            List<ItemStack> effectiveModules,
            List<ItemStack> effectiveCatalysts,
            List<GenericStack> inputs,
            List<GenericStack> claimedOutputs,
            @Nullable IGrid grid,
            IActionSource actionSource,
            Set<Item> ignoreNbtOutputItems,
            boolean allowOmniversalFluidLcm
    ) {
        int maxScale = allowOmniversalFluidLcm
                ? (int) com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper.BUCKET_MB
                : 1;
        for (int pass = 0; pass < (effectiveCatalysts.isEmpty() ? 1 : 2); pass++) {
            boolean useCatalysts = (pass == 1);
            for (ItemStack mod : effectiveModules) {
                ItemStackHandler baseItems = buildVirtualItemHandler(inputs);
                CatalystTrackingItemHandler tracked = useCatalysts
                        ? new CatalystTrackingItemHandler(baseItems, effectiveCatalysts, maxScale)
                        : null;
                ItemStackHandler virtualItems = tracked != null ? tracked : baseItems;
                FluidTank virtualFluid1 = new FluidTank(Integer.MAX_VALUE);
                FluidTank virtualFluid2 = new FluidTank(Integer.MAX_VALUE);
                DistinctGenericKeyInv virtualKeys = new DistinctGenericKeyInv(() -> {}, () -> Long.MAX_VALUE);
                for (GenericStack gs : inputs) {
                    if (gs.what() instanceof AEFluidKey fk) {
                        int amt = (int) Math.min(Integer.MAX_VALUE, gs.amount());
                        if (virtualFluid1.isEmpty()) {
                            virtualFluid1.setFluid(fk.toStack(amt));
                        } else if (virtualFluid2.isEmpty()) {
                            virtualFluid2.setFluid(fk.toStack(amt));
                        }
                        virtualKeys.insert(fk, gs.amount(), Actionable.MODULATE, actionSource);
                    } else if (!(gs.what() instanceof AEItemKey)) {
                        virtualKeys.insert(gs.what(), gs.amount(), Actionable.MODULATE, actionSource);
                    }
                }

                CapturingSink cap = new CapturingSink();
                Optional<MachineDynamicMatch> match = runDynamicMatcherForModule(
                        level, mod, virtualItems, virtualFluid1, virtualFluid2, virtualKeys,
                        null, maxScale, cap, grid, actionSource
                );
                if (match.isPresent()) {
                    match.get().completeAction().run();
                    if (tracked != null && tracked.wasCatalystConsumed()) {
                        continue;
                    }
                    List<GenericStack> captured = cap.getCaptured();
                    int batch = Math.max(1, match.get().batchCount());
                    if (allowOmniversalFluidLcm
                            && !com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                                    .isValidOmniversalFluidLcmBatch(inputs, captured, batch)) {
                        continue;
                    }
                    if (coversClaimedOutputs(captured, claimedOutputs, ignoreNbtOutputItems)) {
                        return Optional.of(Math.max(1.0, match.get().baseEnergy() * batch));
                    }
                }
            }
        }
        return Optional.empty();
    }

    // =========================================================================
    // 2. Patternless Manual / Pipe I/O Mode
    // =========================================================================

    public static Optional<ManualCraftMatch> matchManualIo(
            Level level,
            @Nullable ItemStackHandler itemIn,
            @Nullable FluidTank fluidIn,
            @Nullable IPhasorChemicalHandler chemIn,
            List<ItemStack> effectiveModules,
            long maxParallel,
            ManualOutputFitChecker fitChecker,
            @Nullable IGrid grid,
            IActionSource actionSource
    ) {
        return matchManualIo(level, itemIn, fluidIn, chemIn, effectiveModules, List.of(),
                maxParallel, fitChecker, grid, actionSource);
    }

    public static Optional<ManualCraftMatch> matchManualIo(
            Level level,
            @Nullable ItemStackHandler itemIn,
            @Nullable FluidTank fluidIn,
            @Nullable IPhasorChemicalHandler chemIn,
            List<ItemStack> effectiveModules,
            List<ItemStack> effectiveCatalysts,
            long maxParallel,
            ManualOutputFitChecker fitChecker,
            @Nullable IGrid grid,
            IActionSource actionSource
    ) {
        ItemStackHandler safeItems = itemIn != null ? itemIn : new ItemStackHandler(1);
        FluidTank safeFluid = fluidIn != null ? fluidIn : new FluidTank(1);

        // Quick exit when all inputs are empty
        boolean anyItem = false;
        for (int i = 0; i < safeItems.getSlots(); i++) {
            if (!safeItems.getStackInSlot(i).isEmpty()) {
                anyItem = true;
                break;
            }
        }
        boolean anyFluid = !safeFluid.isEmpty();
        boolean anyChem = chemIn != null && !chemIn.isTankEmpty(IPhasorChemicalHandler.INPUT_TANK);
        if (!anyItem && !anyFluid && !anyChem && effectiveCatalysts.isEmpty()) {
            return Optional.empty();
        }

        // Priority 1: Permafrost Pantheon Exclusive Recipes (so players immediately craft Pattern Unit first!)
        Optional<ManualCraftMatch> exclusive = matchExclusiveManual(level, safeItems, safeFluid, maxParallel, fitChecker);
        if (exclusive.isPresent()) {
            return exclusive;
        }

        // Priority 2: Custom SakuraMachineRecipes matching held modules (including built-in Blank Module & Forger)
        Optional<ManualCraftMatch> custom = matchCustomMachineManual(
                level, safeItems, safeFluid, effectiveModules, effectiveCatalysts, maxParallel, fitChecker);
        if (custom.isPresent()) {
            return custom;
        }

        int cappedParallel = (int) Math.min(Integer.MAX_VALUE, Math.max(1L, maxParallel));

        // Priority 3: Dynamic vanilla & cross-mod recipes across all held modules (first without catalysts, then with Catalyst Units)
        for (int pass = 0; pass < (effectiveCatalysts.isEmpty() ? 1 : 2); pass++) {
            boolean useCatalysts = (pass == 1);
            for (ItemStack mod : effectiveModules) {
                CapturingSink cap = new CapturingSink();
                MachineDynamicMatch.OutputSink checkedSink = new MachineDynamicMatch.OutputSink() {
                    @Override
                    public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
                        return fitChecker.canFit(items, fluid);
                    }

                    @Override
                    public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
                        cap.deliver(items, fluid);
                    }
                };
                DistinctGenericKeyInv tempKeyInv = new DistinctGenericKeyInv(() -> {}, () -> Long.MAX_VALUE);
                if (!safeFluid.isEmpty()) {
                    tempKeyInv.insert(AEFluidKey.of(safeFluid.getFluid()), safeFluid.getFluidAmount(), Actionable.MODULATE, actionSource);
                }
                ItemStackHandler realInputView = useCatalysts
                        ? new CatalystTrackingItemHandler(safeItems, effectiveCatalysts, cappedParallel)
                        : safeItems;
                Optional<MachineDynamicMatch> dyn = runDynamicMatcherForModule(
                        level, mod, realInputView, safeFluid, null, tempKeyInv, chemIn,
                        cappedParallel, checkedSink, grid, actionSource
                );
                if (dyn.isPresent()) {
                    MachineDynamicMatch m = dyn.get();
                    ItemStackHandler previewBase = cloneItemHandler(safeItems);
                    CatalystTrackingItemHandler previewTracked = useCatalysts
                            ? new CatalystTrackingItemHandler(previewBase, effectiveCatalysts, cappedParallel)
                            : null;
                    ItemStackHandler previewItems = previewTracked != null ? previewTracked : previewBase;
                    FluidTank previewFluid = new FluidTank(Math.max(1, safeFluid.getCapacity()));
                    if (!safeFluid.isEmpty()) {
                        previewFluid.setFluid(safeFluid.getFluid().copy());
                    }
                    DistinctGenericKeyInv previewKeys = new DistinctGenericKeyInv(() -> {}, () -> Long.MAX_VALUE);
                    if (!previewFluid.isEmpty()) {
                        previewKeys.insert(AEFluidKey.of(previewFluid.getFluid()), previewFluid.getFluidAmount(), Actionable.MODULATE, actionSource);
                    }
                    CapturingSink previewCap = new CapturingSink();
                    MachineDynamicMatch.OutputSink previewSink = new MachineDynamicMatch.OutputSink() {
                        @Override
                        public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
                            return fitChecker.canFit(items, fluid);
                        }

                        @Override
                        public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
                            previewCap.deliver(items, fluid);
                        }
                    };
                    Optional<MachineDynamicMatch> previewMatch = runDynamicMatcherForModule(
                            level, mod, previewItems, previewFluid, null, previewKeys, null,
                            cappedParallel, previewSink, grid, actionSource
                    );
                    if (previewMatch.isPresent()) {
                        previewMatch.get().completeAction().run();
                        if (previewTracked != null && previewTracked.wasCatalystConsumed()) {
                            continue;
                        }
                        List<GenericStack> produced = previewCap.getCaptured();
                        if (!produced.isEmpty()) {
                            GenericStack primary = produced.getFirst();
                            ItemStack icon = iconForKey(primary.what());
                            String name = primary.what().getDisplayName().getString();
                            long batch = Math.max(1L, m.batchCount());
                            java.math.BigInteger totalEnergy = safeEnergyMul(m.baseEnergy(), batch);
                            return Optional.of(new ManualCraftMatch(
                                    totalEnergy,
                                    batch,
                                    icon,
                                    name,
                                    produced,
                                    () -> m.completeAction().run()
                            ));
                        }
                    }
                }
            }
        }

        // Priority 4: Sakura Emporium Villager / Wandering Trader / Brush Archaeology / Frogspawn Froglight trades
        for (ItemStack mod : effectiveModules) {
            boolean brush = SakuraEmporiumRegistry.isBrushItem(mod);
            boolean frog = !brush && SakuraEmporiumRegistry.isFrogspawnItem(mod);
            boolean wanderer = !brush && !frog && SakuraEmporiumRegistry.isWanderingTraderMode(mod);
            var prof = (brush || frog || wanderer) ? null : SakuraEmporiumRegistry.resolveProfession(mod);
            if (!brush && !frog && !wanderer && prof == null) {
                continue;
            }
            ItemStackHandler previewItems = cloneItemHandler(safeItems);
            CapturingSink previewCap = new CapturingSink();
            MachineDynamicMatch.OutputSink previewSink = new MachineDynamicMatch.OutputSink() {
                @Override
                public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
                    return fitChecker.canFit(items, fluid);
                }

                @Override
                public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
                    previewCap.deliver(items, fluid);
                }
            };
            Optional<MachineDynamicMatch> tradePreview = SakuraEmporiumRegistry.matchTrade(
                    level, mod, previewItems, cappedParallel, previewSink);
            if (tradePreview.isPresent()) {
                tradePreview.get().completeAction().run();
                List<GenericStack> produced = previewCap.getCaptured();
                if (!produced.isEmpty()) {
                    CapturingSink realDiscard = new CapturingSink();
                    MachineDynamicMatch.OutputSink realSink = new MachineDynamicMatch.OutputSink() {
                        @Override
                        public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
                            return fitChecker.canFit(items, fluid);
                        }

                        @Override
                        public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
                            realDiscard.deliver(items, fluid);
                        }
                    };
                    Optional<MachineDynamicMatch> realTrade = SakuraEmporiumRegistry.matchTrade(
                            level, mod, safeItems, cappedParallel, realSink);
                    if (realTrade.isPresent()) {
                        GenericStack primary = produced.getFirst();
                        long batch = Math.max(1L, realTrade.get().batchCount());
                        return Optional.of(new ManualCraftMatch(
                                safeEnergyMul(realTrade.get().baseEnergy(), batch),
                                batch,
                                iconForKey(primary.what()),
                                primary.what().getDisplayName().getString(),
                                produced,
                                () -> realTrade.get().completeAction().run()
                        ));
                    }
                }
            }
        }

        return Optional.empty();
    }

    private static Optional<ManualCraftMatch> matchExclusiveManual(
            Level level,
            ItemStackHandler items,
            FluidTank fluid,
            long maxParallel,
            ManualOutputFitChecker fitChecker
    ) {
        List<ItemStack> itemList = toItemList(items);
        List<RecipeHolder<PermafrostPantheonRecipe>> recipes = new ArrayList<>(
                level.getRecipeManager().getAllRecipesFor(ModRecipes.PERMAFROST_PANTHEON_TYPE.get()));
        recipes.sort(Comparator.comparingInt(h -> h.value().order()));

        PermafrostPantheonRecipeInput input = new PermafrostPantheonRecipeInput(itemList, fluid.getFluid().copy());
        for (RecipeHolder<PermafrostPantheonRecipe> holder : recipes) {
            PermafrostPantheonRecipe recipe = holder.value();
            if (!recipe.matches(input, level)) {
                continue;
            }
            int[] singleConsume = recipe.matchItemInputs(itemList);
            if (singleConsume == null) {
                continue;
            }
            long maxBatch = Math.max(1L, maxParallel);
            for (int i = 0; i < singleConsume.length; i++) {
                if (singleConsume[i] > 0) {
                    maxBatch = Math.min(maxBatch, itemList.get(i).getCount() / (long) singleConsume[i]);
                }
            }
            if (recipe.fluidInput().isPresent()) {
                long reqMb = Math.max(1L, recipe.fluidInput().get().amount());
                maxBatch = Math.min(maxBatch, fluid.getFluidAmount() / reqMb);
            }
            if (maxBatch <= 0L) {
                continue;
            }
            int fitBatch = findMaxFitBatch(recipe.copyItemOutputs(), recipe.fluidOutput(),
                    (int) Math.min(Integer.MAX_VALUE, maxBatch), fitChecker);
            if (fitBatch <= 0) {
                continue;
            }
            List<GenericStack> outputs = scaleGenericOutputs(
                    toGenericOutputs(recipe.copyItemOutputs(), recipe.fluidOutput()), fitBatch);
            GenericStack primary = outputs.getFirst();
            final long finalBatch = fitBatch;
            final int drainMb = recipe.fluidInput().map(f -> safeScaleInt(f.amount(), fitBatch)).orElse(0);
            return Optional.of(new ManualCraftMatch(
                    safeEnergyMul(recipe.energy(), finalBatch),
                    finalBatch,
                    iconForKey(primary.what()),
                    primary.what().getDisplayName().getString(),
                    outputs,
                    () -> {
                        for (int i = 0; i < singleConsume.length; i++) {
                            if (singleConsume[i] > 0) {
                                items.extractItem(i, safeScaleInt(singleConsume[i], fitBatch), false);
                            }
                        }
                        if (drainMb > 0) {
                            fluid.drain(drainMb, IFluidHandler.FluidAction.EXECUTE);
                        }
                    }
            ));
        }
        return Optional.empty();
    }

    private static Optional<ManualCraftMatch> matchCustomMachineManual(
            Level level,
            ItemStackHandler items,
            FluidTank fluid,
            List<ItemStack> effectiveModules,
            List<ItemStack> effectiveCatalysts,
            long maxParallel,
            ManualOutputFitChecker fitChecker
    ) {
        List<ItemStack> itemList = toItemList(items);
        List<RecipeHolder<SakuraMachineRecipe>> all = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get());

        for (RecipeHolder<SakuraMachineRecipe> holder : all) {
            SakuraMachineRecipe recipe = holder.value();
            if (!isPantheonCompatibleMachine(recipe.machine())) {
                continue;
            }
            if (recipe.machine().hasFunctionSlot() && !hasMatchingModule(recipe.resolveEffectiveMoldId(), effectiveModules)) {
                continue;
            }
            if (!recipe.genericKeyInputs().isEmpty() || !recipe.genericKeyOutputs().isEmpty()
                    || !recipe.allChemicalInputs().isEmpty() || !recipe.allChemicalOutputs().isEmpty()) {
                // Patternless manual mode only has item + fluid input/output units
                continue;
            }
            List<SizedFluidIngredient> reqFluids = recipe.allFluidInputs();
            if (reqFluids.size() > 1) {
                // Patternless manual mode has single fluid input unit
                continue;
            }
            if (reqFluids.size() == 1 && !reqFluids.getFirst().test(fluid.getFluid())) {
                continue;
            }
            if (recipe.catalyst().isPresent()) {
                boolean hasCat = false;
                for (ItemStack c : effectiveCatalysts) {
                    if (!c.isEmpty() && recipe.catalyst().get().test(c)) {
                        hasCat = true;
                        break;
                    }
                }
                if (!hasCat) {
                    for (ItemStack s : itemList) {
                        if (!s.isEmpty() && recipe.catalyst().get().test(s)) {
                            hasCat = true;
                            break;
                        }
                    }
                }
                if (!hasCat) {
                    continue;
                }
            }
            int[] singleConsume = recipe.matchItemInputs(itemList);
            if (singleConsume == null) {
                continue;
            }
            long maxBatch = Math.max(1L, maxParallel);
            for (int i = 0; i < singleConsume.length; i++) {
                if (singleConsume[i] > 0) {
                    maxBatch = Math.min(maxBatch, itemList.get(i).getCount() / (long) singleConsume[i]);
                }
            }
            if (reqFluids.size() == 1) {
                maxBatch = Math.min(maxBatch, fluid.getFluidAmount() / Math.max(1L, reqFluids.getFirst().amount()));
            }
            if (maxBatch <= 0L) {
                continue;
            }
            int fitBatch = findMaxFitBatch(recipe.copyItemOutputs(), recipe.fluidOutput(),
                    (int) Math.min(Integer.MAX_VALUE, maxBatch), fitChecker);
            if (fitBatch <= 0) {
                continue;
            }
            List<GenericStack> outputs = scaleGenericOutputs(
                    toGenericOutputs(recipe.copyItemOutputs(), recipe.fluidOutput()), fitBatch);
            if (outputs.isEmpty()) {
                continue;
            }
            GenericStack primary = outputs.getFirst();
            final long finalBatch = fitBatch;
            final int drainMb = reqFluids.size() == 1 ? safeScaleInt(reqFluids.getFirst().amount(), fitBatch) : 0;
            return Optional.of(new ManualCraftMatch(
                    safeEnergyMul(recipe.energy(), finalBatch),
                    finalBatch,
                    iconForKey(primary.what()),
                    primary.what().getDisplayName().getString(),
                    outputs,
                    () -> {
                        for (int i = 0; i < singleConsume.length; i++) {
                            if (singleConsume[i] > 0) {
                                items.extractItem(i, safeScaleInt(singleConsume[i], fitBatch), false);
                            }
                        }
                        if (drainMb > 0) {
                            fluid.drain(drainMb, IFluidHandler.FluidAction.EXECUTE);
                        }
                    }
            ));
        }
        return Optional.empty();
    }

    // =========================================================================
    // 3. Unified Dynamic Dispatcher Across All Module-Slotted Machines
    // =========================================================================

    private static Optional<MachineDynamicMatch> runDynamicMatcherForModule(
            Level level,
            ItemStack fnStack,
            ItemStackHandler inputItems,
            @Nullable FluidTank fluidIn1,
            @Nullable FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            @Nullable IPhasorChemicalHandler chemHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink,
            @Nullable IGrid grid,
            IActionSource actionSource
    ) {
        ResourceLocation fnGroup = ModuleRecipeGroups.getRecipeGroup(fnStack);

        // 1. Dreamweaver (handles Blank Module built-in recipes + Create / Mek / AE2LT / DataEnergistics / IE / IF / MA / Oritech / PNC / ER / NC / FA / Ars / Apotheosis)
        DreamweaverRecipeMatcher.DreamweaverSink dwSink = new DreamweaverRecipeMatcher.DreamweaverSink() {
            @Override
            public boolean canFit(List<ItemStack> items, List<FluidStack> fluids, List<GenericStack> genericKeys) {
                Optional<FluidStack> firstFluid = fluids.stream().filter(f -> f != null && !f.isEmpty()).findFirst();
                return sink.canFit(items, firstFluid);
            }

            @Override
            public void deliver(List<ItemStack> items, List<FluidStack> fluids, List<GenericStack> genericKeys) {
                if (sink instanceof CapturingSink cap) {
                    cap.deliverDreamweaver(items, fluids, genericKeys);
                } else {
                    Optional<FluidStack> firstFluid = fluids.stream().filter(f -> f != null && !f.isEmpty()).findFirst();
                    sink.deliver(items, firstFluid);
                }
            }
        };
        boolean[] addonFlags = ADDON_UNIT_FLAGS.get();
        Optional<MachineDynamicMatch> dw = DreamweaverRecipeMatcher.match(
                level, fnStack, inputItems, fluidIn1, fluidIn2, keyIn, maxParallel,
                addonFlags[0], addonFlags[1], dwSink);
        if (dw.isPresent()) {
            return dw;
        }

        // 2. Non-module special triggers (presses, buckets, tiny TNT, overload TNT)
        if (SakuraMachineRecipe.isAnyPress(fnStack)) {
            Optional<MachineDynamicMatch> press = Ae2RecipeCompat.matchInscriberPress(level, fnStack, inputItems, maxParallel, sink);
            if (press.isPresent()) {
                return press;
            }
        }
        if (SakuraMachineType.isWorldTransformTrigger(fnStack)) {
            Optional<MachineDynamicMatch> tf = Ae2RecipeCompat.matchTransform(level, fnStack, inputItems, maxParallel, sink);
            if (tf.isPresent()) {
                return tf;
            }
        }
        if (SakuraMachineType.isAe2LtOverloadTntItem(fnStack.getItem())) {
            Optional<MachineDynamicMatch> lt = SoftModRecipeBridge.matchAe2LtLightning(
                    level, fnStack, grid, actionSource, inputItems, maxParallel, sink);
            if (lt.isPresent()) {
                return lt;
            }
        }

        if (fnGroup == null) {
            return Optional.empty();
        }

        // 3. Vanilla Cooking (Calciner: Furnace / Blast Furnace / Smoker / Campfire)
        Optional<MachineDynamicMatch> cooking = matchVanillaCooking(level, fnGroup, inputItems, maxParallel, sink);
        if (cooking.isPresent()) {
            return cooking;
        }
        if (ModuleRecipeGroups.MEK_SMELTING.equals(fnGroup)) {
            return MekanismRecipeBridge.matchSmeltingSimultaneous(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ENDERIO_SMELTING.equals(fnGroup)) {
            return SoftModRecipeBridge.matchEnderIoSingleSmelting(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AVARITIA_STOVE.equals(fnGroup) && ModList.get().isLoaded("avaritia_delight")) {
            return ExtendedCraftingAndDelightRecipeCompat.matchAvaritiaStove(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_BLAST_FURNACE.equals(fnGroup)) {
            return ImmersiveEngineeringRecipeCompat.matchBlastFurnace(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.FA_CLIBANO_COMBUSTION.equals(fnGroup)) {
            return ForbiddenArcanusRecipeCompat.matchClibanoCombustion(level, inputItems, maxParallel, sink);
        }

        // 4. Synthesizer (Packing, Unpacking, Wire Mold, AllTheOres, Create Polishing/Pressing, ExtendedAE Circuit Cutter, IE/PNC/AdAstra)
        if (ModuleRecipeGroups.WIRE_MOLD.equals(fnGroup)) {
            return WireMoldRecipeHelper.matchWireMold(inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PACKING_MOLD_2X2.equals(fnGroup)
                || ModuleRecipeGroups.PACKING_MOLD_3X3.equals(fnGroup)
                || ModuleRecipeGroups.UNPACKING_MOLD.equals(fnGroup)) {
            Optional<MachineDynamicMatch> pack = VanillaPackingRecipeHelper.matchPackingOrUnpacking(level, fnStack, inputItems, maxParallel, sink);
            if (pack.isPresent()) {
                return pack;
            }
        }
        if (ModuleRecipeGroups.isMoldGroup(fnGroup) || ModuleRecipeGroups.SOLIDIFICATION.equals(fnGroup)) {
            Optional<MachineDynamicMatch> atoSynth = SoftModRecipeBridge.matchAllTheOresSynthesizer(fnStack, inputItems, maxParallel, sink);
            if (atoSynth.isPresent()) {
                return atoSynth;
            }
            if (fluidIn1 != null && !fluidIn1.isEmpty()) {
                Optional<MachineDynamicMatch> atoCast = SoftModRecipeBridge.matchAllTheOresPhasorCasting(fnStack, fluidIn1, maxParallel, sink);
                if (atoCast.isPresent()) {
                    return atoCast;
                }
            }
            if (ModuleRecipeGroups.PLATE_MOLD.equals(fnGroup) && ModList.get().isLoaded("create")) {
                Optional<MachineDynamicMatch> press = CreateRecipeCompat.matchSingleItemProcessing(
                        level, "create:pressing", inputItems, maxParallel, 800.0, 20, sink);
                if (press.isPresent()) {
                    return press;
                }
            }
        }
        if (ModuleRecipeGroups.CIRCUIT_CUTTER.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "extendedae", List.of("extendedae:circuit_cutter"), inputItems, null, maxParallel, sink);
        }
        if (ModuleRecipeGroups.CIRCUIT_CUTTER_PLUS.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "extendedae_plus",
                    List.of("extendedae_plus:super_circuit_cutter", "extendedae_plus:circuit_cutter_plus", "extendedae:circuit_cutter"),
                    inputItems, null, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_METAL_PRESS.equals(fnGroup)) {
            return ImmersiveEngineeringRecipeCompat.matchMetalPress(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PNC_ASSEMBLY_DRILL.equals(fnGroup)) {
            return PneumaticCraftRecipeCompat.matchAssembly(level, "pneumaticcraft:assembly_drill", inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PNC_ASSEMBLY_LASER.equals(fnGroup)) {
            return PneumaticCraftRecipeCompat.matchAssembly(level, "pneumaticcraft:assembly_laser", inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AD_ASTRA_COMPRESSING.equals(fnGroup)) {
            return AdAstraRecipeCompat.matchCompressing(level, inputItems, maxParallel, sink);
        }

        // 5. Polymerizer
        if (ModuleRecipeGroups.AE_PROCESSOR.equals(fnGroup)) {
            return Ae2RecipeCompat.matchInscriberProcessor(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ECOP_PROCESSOR_ASSEMBLER.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "neoecoprototype", List.of("neoecoprototype:processor_assembler"), inputItems, fluidIn1, maxParallel, sink);
        }
        if (ModuleRecipeGroups.CIRCUIT_ETCHER.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "ae2cs", List.of("ae2cs:circuit_etcher_recipe", "ae2cs:circuit_etcher"), inputItems, fluidIn1, maxParallel, sink);
        }
        if (ModuleRecipeGroups.CRYSTAL_AGGREGATOR.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "ae2cs", List.of("ae2cs:crystal_aggregator_recipe", "ae2cs:crystal_aggregator"), inputItems, fluidIn1, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEK_COMBINING.equals(fnGroup)) {
            return MekanismRecipeBridge.matchCombining(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEKMM_PRESSING.equals(fnGroup)) {
            return MekanismRecipeBridge.matchMekmmPressing(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_ALLOY.equals(fnGroup)) {
            return ImmersiveEngineeringRecipeCompat.matchAlloy(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_ASSEMBLER.equals(fnGroup)) {
            return OritechRecipeCompat.matchItemRecipe(level, "oritech:assembler", 1600.0, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_FOUNDRY.equals(fnGroup)) {
            return OritechRecipeCompat.matchItemRecipe(level, "oritech:foundry", 1400.0, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_ATOMIC_FORGE.equals(fnGroup)) {
            return OritechRecipeCompat.matchItemRecipe(level, "oritech:atomic_forge", 4000.0, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_PARTICLE_COLLISION.equals(fnGroup)) {
            return OritechRecipeCompat.matchItemRecipe(level, "oritech:particle_collision", 8000.0, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.NC_ALLOY_SMELTER.equals(fnGroup)
                || ModuleRecipeGroups.NC_ASSEMBLER.equals(fnGroup)
                || ModuleRecipeGroups.NC_PRESSURIZER.equals(fnGroup)) {
            return NuclearCraftRecipeCompat.matchProcessor(level, fnGroup.toString(), inputItems, null, null, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MALUM_RUNEWORKING.equals(fnGroup)) {
            return MalumRecipeCompat.matchRuneworking(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PB_BREEDING.equals(fnGroup)) {
            return ProductiveBeesRecipeCompat.matchBeeBreeding(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PB_INCUBATION.equals(fnGroup)) {
            return ProductiveBeesRecipeCompat.matchIncubation(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PB_BEE_CONVERSION.equals(fnGroup)) {
            return ProductiveBeesRecipeCompat.matchBeeConversion(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PB_ITEM_CONVERSION.equals(fnGroup)) {
            return ProductiveBeesRecipeCompat.matchItemConversion(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PB_BLOCK_CONVERSION.equals(fnGroup)) {
            return ProductiveBeesRecipeCompat.matchBlockConversion(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AD_ASTRA_ALLOYING.equals(fnGroup)) {
            return AdAstraRecipeCompat.matchAlloying(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ALLOYING_2X.equals(fnGroup)) {
            return SoftModRecipeBridge.matchEnderIoAlloySmelter(level, 2, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ALLOYING_3X.equals(fnGroup)) {
            return SoftModRecipeBridge.matchEnderIoAlloySmelter(level, 3, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.CREATE_ITEM_APPLICATION.equals(fnGroup) && ModList.get().isLoaded("create")) {
            return CreateRecipeCompat.matchDeployingOrItemApplication(level, inputItems, maxParallel, sink);
        }

        // 6. Disintegrator
        if (ModuleRecipeGroups.DECOMPOSITION.equals(fnGroup)) {
            return SakuraMachineBlockEntity.matchForgerDecomposition(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AE_CRUSHING.equals(fnGroup)) {
            return Ae2RecipeCompat.matchInscriberCrushing(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEK_CRUSHING.equals(fnGroup)) {
            return MekanismRecipeBridge.matchCrushing(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ENDERIO_CRUSHING.equals(fnGroup)) {
            return SoftModRecipeBridge.matchEnderIoSagMill(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AA_CRUSHING.equals(fnGroup)) {
            return SoftModRecipeBridge.matchActuallyAdditionsCrusher(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.METEORITE_DISSOCIATOR.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "neoecoprototype", List.of("neoecoprototype:dissociation"), inputItems, fluidIn1, maxParallel, sink);
        }
        if (ModuleRecipeGroups.CRYSTAL_PULVERIZER.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "ae2cs", List.of("ae2cs:crystal_pulverizer_recipe", "ae2cs:crystal_pulverizer"), inputItems, fluidIn1, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PULSE_CENTRIFUGE.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "ae2cs", List.of("ae2cs:pulse_centrifuge_recipe", "ae2cs:pulse_centrifuge"), inputItems, null, maxParallel, sink);
        }
        if (ModuleRecipeGroups.CRYSTAL_INFUSER.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "ae2cs", List.of("ae2cs:crystal_infuser_recipe", "ae2cs:crystal_infuser"), inputItems, fluidIn1, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEK_SAWING.equals(fnGroup)) {
            return MekanismRecipeBridge.matchSawing(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEKMM_RECYCLING.equals(fnGroup)) {
            return MekanismRecipeBridge.matchMekmmRecycling(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.FD_CUTTING.equals(fnGroup) && ModList.get().isLoaded("farmersdelight")) {
            return ExtendedCraftingAndDelightRecipeCompat.matchFarmersDelightCutting(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_CRUSHER.equals(fnGroup)) {
            return ImmersiveEngineeringRecipeCompat.matchCrusher(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_SAWMILL.equals(fnGroup)) {
            return ImmersiveEngineeringRecipeCompat.matchSawmill(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IF_CRUSHER.equals(fnGroup)) {
            return IndustrialForegoingRecipeCompat.matchCrusher(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MA_REPROCESSOR.equals(fnGroup)) {
            return MysticalAgricultureRecipeCompat.matchReprocessor(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_PULVERIZER.equals(fnGroup)) {
            return OritechRecipeCompat.matchItemRecipe(level, "oritech:pulverizer", 1000.0, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_GRINDER.equals(fnGroup)) {
            return OritechRecipeCompat.matchItemRecipe(level, "oritech:grinder", 1200.0, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_CENTRIFUGE.equals(fnGroup)) {
            return OritechRecipeCompat.matchItemRecipe(level, "oritech:centrifuge", 1200.0, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.NC_MANUFACTORY.equals(fnGroup)
                || ModuleRecipeGroups.NC_ISOTOPE_SEPARATOR.equals(fnGroup)
                || ModuleRecipeGroups.NC_DECAY_HASTENER.equals(fnGroup)
                || ModuleRecipeGroups.NC_ROCK_CRUSHER.equals(fnGroup)
                || ModuleRecipeGroups.NC_FUEL_REPROCESSOR.equals(fnGroup)
                || ModuleRecipeGroups.NC_EXTRACTOR.equals(fnGroup)) {
            return NuclearCraftRecipeCompat.matchProcessor(level, fnGroup.toString(), inputItems, null, null, maxParallel, sink);
        }
        if (ModuleRecipeGroups.OCCULTISM_CRUSHING.equals(fnGroup)) {
            return OccultismRecipeCompat.matchSingleInput(level, "occultism:crushing", 1000.0, 40, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.OCCULTISM_CRYSTALLIZE.equals(fnGroup)) {
            return OccultismRecipeCompat.matchSingleInput(level, "occultism:crystallize", 1000.0, 40, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.OCCULTISM_MINER.equals(fnGroup)) {
            return OccultismRecipeCompat.matchSingleInput(level, "occultism:miner", 2000.0, 60, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.APOTHEOSIS_SALVAGING.equals(fnGroup)) {
            return ApotheosisRecipeCompat.matchSalvaging(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PB_GENE_EXTRACTION.equals(fnGroup)) {
            return ProductiveBeesRecipeCompat.matchGeneExtraction(level, inputItems, maxParallel, sink);
        }

        // 7. Refluentor
        if (ModuleRecipeGroups.AE_CHARGER.equals(fnGroup)) {
            return Ae2RecipeCompat.matchCharger(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AA_LASER.equals(fnGroup)) {
            return SoftModRecipeBridge.matchActuallyAdditionsLaser(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AA_EMPOWERER.equals(fnGroup)) {
            return SoftModRecipeBridge.matchActuallyAdditionsEmpowerer(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.POWAH_ENERGIZING.equals(fnGroup)) {
            return SoftModRecipeBridge.matchPowahEnergizing(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_LASER.equals(fnGroup)) {
            return OritechRecipeCompat.matchItemRecipe(level, "oritech:laser", 2000.0, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PNC_EXPLOSION_CRAFTING.equals(fnGroup)) {
            return PneumaticCraftRecipeCompat.matchExplosionCrafting(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.FLUX_DUST_CRUSHING.equals(fnGroup)) {
            return FluxDustRecipeCompat.matchFluxDustConversion(inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.OCCULTISM_SPIRIT_FIRE.equals(fnGroup)) {
            return OccultismRecipeCompat.matchSingleInput(level, "occultism:spirit_fire", 800.0, 20, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MALUM_SPIRIT_FOCUSING.equals(fnGroup)) {
            return MalumRecipeCompat.matchSpiritFocusing(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MALUM_VOID_FAVOR.equals(fnGroup)) {
            return MalumRecipeCompat.matchSingleInput(level, "malum:void_favor", "input", "result", 1600.0, 40, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MALUM_UNCHAINED_TRANSMUTATION.equals(fnGroup)) {
            return MalumRecipeCompat.matchSingleInput(level, "malum:unchained_transmutation", "ingredient", "output", 1200.0, 40, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.EVILCRAFT_ENVIRONMENTAL_ACCUMULATOR.equals(fnGroup)) {
            return EvilCraftRecipeCompat.matchEnvironmentalAccumulator(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AE2_GVT_GRAVITY.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2GvtGravity(inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AE2LT_LIGHTNING.equals(fnGroup)
                || ModuleRecipeGroups.AE2LT_NATURAL_LIGHTNING.equals(fnGroup)
                || ModuleRecipeGroups.AE2LT_FIRMAMENT_CONVERSION.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2LtLightning(level, fnStack, grid, actionSource, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.DATA_ENERGISTICS_CONVERSION.equals(fnGroup)) {
            return SoftModRecipeBridge.matchDataEnergisticsConversion(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.EXTENDEDAE_CRYSTAL_FIXER.equals(fnGroup)) {
            return SoftModRecipeBridge.matchExtendedAeCrystalFixer(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AE2TS_TRANSFORM.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "ae2ts", List.of("ae2ts:transform"), inputItems, null, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AE2CS_CRYSTAL_GROWTH_CHAMBER.equals(fnGroup)) {
            return CrystalGrowthRegistry.matchAe2csSeedGrowth(inputItems, maxParallel, sink);
        }

        // 8. Phasor
        if (ModuleRecipeGroups.MELTING.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAllTheOresPhasorMelting(inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ENTROPY_REACTION_CHAMBER.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(level, "ae2cs", List.of("ae2:entropy", "ae2cs:entropy_variation_reaction_chamber"), inputItems, fluidIn1, maxParallel, sink);
        }
        if (ModuleRecipeGroups.isMekanismPhasorGroup(fnGroup)) {
            return MekanismRecipeBridge.matchPhasorModule(level, fnGroup, inputItems, fluidIn1, fluidIn2, chemHandler, maxParallel, sink);
        }
        if (ModuleRecipeGroups.VAPORIZATION.equals(fnGroup)
                || ModuleRecipeGroups.CONDENSATION.equals(fnGroup)
                || ModuleRecipeGroups.SUBLIMATION.equals(fnGroup)
                || ModuleRecipeGroups.DEPOSITION.equals(fnGroup)) {
            return MekanismRecipeBridge.matchPhasorChemical(level, fnGroup, inputItems, fluidIn1, fluidIn2, chemHandler, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AA_CANOLA_PRESS.equals(fnGroup)) {
            return SoftModRecipeBridge.matchActuallyAdditionsPressing(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AA_FERMENTING.equals(fnGroup)) {
            return SoftModRecipeBridge.matchActuallyAdditionsFermenting(level, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_COKE_OVEN.equals(fnGroup)) {
            return ImmersiveEngineeringRecipeCompat.matchCokeOven(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_SQUEEZER.equals(fnGroup)) {
            return ImmersiveEngineeringRecipeCompat.matchSqueezerOrFermenter(level, "immersiveengineering:squeezer", inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_FERMENTER.equals(fnGroup)) {
            return ImmersiveEngineeringRecipeCompat.matchSqueezerOrFermenter(level, "immersiveengineering:fermenter", inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_BOTTLING_MACHINE.equals(fnGroup)) {
            return ImmersiveEngineeringRecipeCompat.matchBottling(level, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IF_FLUID_EXTRACTOR.equals(fnGroup)) {
            return IndustrialForegoingRecipeCompat.matchFluidExtractor(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IFE_INFUSER.equals(fnGroup)) {
            return IndustrialForegoingRecipeCompat.matchExtraInfuser(level, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_COOLER.equals(fnGroup)) {
            return OritechRecipeCompat.matchSingleFluidRecipe(level, "oritech:cooler", 1000.0, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_CENTRIFUGE_FLUID.equals(fnGroup)) {
            return OritechRecipeCompat.matchSingleFluidRecipe(level, "oritech:centrifuge_fluid", 1600.0, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PNC_THERMO_PLANT.equals(fnGroup)) {
            return PneumaticCraftRecipeCompat.matchThermoPlant(level, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PNC_HEAT_FRAME_COOLING.equals(fnGroup)) {
            return PneumaticCraftRecipeCompat.matchHeatFrameCooling(level, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ER_FLUIDIZER_SOLID.equals(fnGroup)) {
            return ExtremeReactorsRecipeCompat.matchFluidizerSolid(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ER_FLUIDIZER_SOLID_MIXING.equals(fnGroup)) {
            return ExtremeReactorsRecipeCompat.matchFluidizerSolidMixing(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ER_REPROCESSOR.equals(fnGroup)) {
            return ExtremeReactorsRecipeCompat.matchReprocessor(level, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.NC_MELTER.equals(fnGroup)
                || ModuleRecipeGroups.NC_INGOT_FORMER.equals(fnGroup)
                || ModuleRecipeGroups.NC_FLUID_INFUSER.equals(fnGroup)
                || ModuleRecipeGroups.NC_CRYSTALLIZER.equals(fnGroup)
                || ModuleRecipeGroups.NC_FLUID_ENRICHER.equals(fnGroup)
                || ModuleRecipeGroups.NC_SUPERCOOLER.equals(fnGroup)
                || ModuleRecipeGroups.NC_IRRADIATOR.equals(fnGroup)
                || ModuleRecipeGroups.NC_SUBATOMIC_LIQUIFIER.equals(fnGroup)
                || ModuleRecipeGroups.NC_GAS_SCRUBBER.equals(fnGroup)) {
            return NuclearCraftRecipeCompat.matchProcessor(level, fnGroup.toString(), inputItems, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.NC_FISSION_REACTOR.equals(fnGroup)) {
            return NuclearCraftRecipeCompat.matchFissionReactor(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.NC_TURBINE.equals(fnGroup)) {
            return NuclearCraftRecipeCompat.matchTurbine(level, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.EVILCRAFT_BLOOD_INFUSER.equals(fnGroup)) {
            return EvilCraftRecipeCompat.matchBloodInfuser(level, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PB_BOTTLER.equals(fnGroup)) {
            return ProductiveBeesRecipeCompat.matchBottler(level, inputItems, fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AD_ASTRA_CRYO_FREEZING.equals(fnGroup)) {
            return AdAstraRecipeCompat.matchCryoFreezing(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AD_ASTRA_REFINING.equals(fnGroup)) {
            return AdAstraRecipeCompat.matchFluidToFluid(level, "ad_astra:refining", fluidIn1, fluidIn2, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AD_ASTRA_OXYGEN_LOADING.equals(fnGroup)) {
            return AdAstraRecipeCompat.matchFluidToFluid(level, "ad_astra:oxygen_loading", fluidIn1, fluidIn2, maxParallel, sink);
        }

        // 9. Germinator (Crystal Growth & Plant Cultivation)
        if (ModuleRecipeGroups.PLANTING.equals(fnGroup)) {
            return matchPlanting(inputItems, fluidIn1, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_CLOCHE.equals(fnGroup) && fluidIn1 != null) {
            return ImmersiveEngineeringRecipeCompat.matchCloche(level, inputItems, fluidIn1, maxParallel, sink);
        }
        if (ModuleRecipeGroups.CRYSTAL.equals(fnGroup)
                || ModuleRecipeGroups.CRYSTAL_DUST.equals(fnGroup)
                || ModuleRecipeGroups.CRYSTAL_CLUSTER.equals(fnGroup)
                || ModuleRecipeGroups.LARGE_CRYSTAL_BUD.equals(fnGroup)
                || ModuleRecipeGroups.MEDIUM_CRYSTAL_BUD.equals(fnGroup)
                || ModuleRecipeGroups.SMALL_CRYSTAL_BUD.equals(fnGroup)) {
            return matchCrystalGrowth(fnGroup, inputItems, fluidIn1, maxParallel, sink);
        }

        // 10. Collapsor
        if (ModuleRecipeGroups.MATTER_BALL.equals(fnGroup)
                || ModuleRecipeGroups.SINGULARITY.equals(fnGroup)
                || ModuleRecipeGroups.SINGULARITY_BLOCK.equals(fnGroup)) {
            return VanillaPackingRecipeHelper.matchCollapsor(fnStack, inputItems, fluidIn1, maxParallel, sink);
        }

        // 11. Fabricator (Draconic Fusion, ExtendedCrafting, Avaritia, FD/AD Cooking, MA, Occultism, Malum, AdAstra, PNC)
        if (ModList.get().isLoaded("extendedcrafting")) {
            if (ModuleRecipeGroups.EC_BASIC_TABLE.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchExtendedCraftingTable(level, 1, inputItems, maxParallel, sink);
            }
            if (ModuleRecipeGroups.EC_ADVANCED_TABLE.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchExtendedCraftingTable(level, 2, inputItems, maxParallel, sink);
            }
            if (ModuleRecipeGroups.EC_ELITE_TABLE.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchExtendedCraftingTable(level, 3, inputItems, maxParallel, sink);
            }
            if (ModuleRecipeGroups.EC_ULTIMATE_TABLE.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchExtendedCraftingTable(level, 4, inputItems, maxParallel, sink);
            }
            if (ModuleRecipeGroups.EC_COMBINATION.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchExtendedCombination(level, inputItems, maxParallel, sink);
            }
            if (ModuleRecipeGroups.EC_ENDER_CRAFTING.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchExtendedSimpleType(
                        level, "extendedcrafting:ender_crafter", inputItems, maxParallel,
                        ExtendedCraftingAndDelightRecipeCompat.DEFAULT_FALLBACK_ENERGY,
                        ExtendedCraftingAndDelightRecipeCompat.DEFAULT_FALLBACK_TIME, sink);
            }
            if (ModuleRecipeGroups.EC_FLUX_CRAFTING.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchExtendedSimpleType(
                        level, "extendedcrafting:flux_crafter", inputItems, maxParallel,
                        ExtendedCraftingAndDelightRecipeCompat.DEFAULT_FALLBACK_ENERGY,
                        ExtendedCraftingAndDelightRecipeCompat.DEFAULT_FALLBACK_TIME, sink);
            }
        }
        if (ModList.get().isLoaded("avaritia")) {
            if (ModuleRecipeGroups.AVARITIA_SCULK_TABLE.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchAvaritiaTable(level, 1, inputItems, maxParallel, sink);
            }
            if (ModuleRecipeGroups.AVARITIA_NETHER_TABLE.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchAvaritiaTable(level, 2, inputItems, maxParallel, sink);
            }
            if (ModuleRecipeGroups.AVARITIA_END_TABLE.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchAvaritiaTable(level, 3, inputItems, maxParallel, sink);
            }
            if (ModuleRecipeGroups.AVARITIA_EXTREME_TABLE.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchAvaritiaTable(level, 4, inputItems, maxParallel, sink);
            }
            if (ModuleRecipeGroups.AVARITIA_SMITHING.equals(fnGroup)) {
                return ExtendedCraftingAndDelightRecipeCompat.matchAvaritiaExtremeSmithing(level, inputItems, maxParallel, sink);
            }
        }
        if (ModList.get().isLoaded("farmersdelight") && ModuleRecipeGroups.FD_COOKING.equals(fnGroup)) {
            return ExtendedCraftingAndDelightRecipeCompat.matchCookingPot(level, "farmersdelight:cooking", inputItems, maxParallel, sink);
        }
        if (ModList.get().isLoaded("avaritia_delight") && ModuleRecipeGroups.AVARITIA_COOKING.equals(fnGroup)) {
            return ExtendedCraftingAndDelightRecipeCompat.matchAvaritiaCooking(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MA_INFUSION.equals(fnGroup)) {
            return MysticalAgricultureRecipeCompat.matchInfusion(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MA_AWAKENING.equals(fnGroup)) {
            return MysticalAgricultureRecipeCompat.matchAwakening(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.OCCULTISM_RITUAL.equals(fnGroup)) {
            return OccultismRecipeCompat.matchRitual(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MALUM_SPIRIT_INFUSION.equals(fnGroup)) {
            return MalumRecipeCompat.matchSpiritInfusion(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AD_ASTRA_NASA_WORKBENCH.equals(fnGroup)) {
            return AdAstraRecipeCompat.matchNasaWorkbench(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PNC_PRESSURE_CHAMBER.equals(fnGroup)) {
            return PneumaticCraftRecipeCompat.matchPressureChamber(level, inputItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.DRACONIC_FUSION_BASIC.equals(fnGroup)
                || ModuleRecipeGroups.DRACONIC_FUSION_WYVERN.equals(fnGroup)
                || ModuleRecipeGroups.DRACONIC_FUSION_DRACONIC.equals(fnGroup)
                || ModuleRecipeGroups.DRACONIC_FUSION_CHAOTIC.equals(fnGroup)) {
            return SoftModRecipeBridge.matchDraconicFusion(level, fnStack, inputItems, maxParallel, sink);
        }

        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchVanillaCooking(
            Level level,
            ResourceLocation fnGroup,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        RecipeType<? extends AbstractCookingRecipe> cookingType;
        if (ModuleRecipeGroups.BLAST_FURNACE.equals(fnGroup)) {
            cookingType = RecipeType.BLASTING;
        } else if (ModuleRecipeGroups.SMOKER.equals(fnGroup)) {
            cookingType = RecipeType.SMOKING;
        } else if (ModuleRecipeGroups.CAMPFIRE.equals(fnGroup)) {
            cookingType = RecipeType.CAMPFIRE_COOKING;
        } else if (ModuleRecipeGroups.FURNACE.equals(fnGroup)) {
            cookingType = RecipeType.SMELTING;
        } else {
            return Optional.empty();
        }
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty() || ModItems.isPlaceholder(stack)) {
                continue;
            }
            SingleRecipeInput single = new SingleRecipeInput(stack);
            Optional<? extends RecipeHolder<? extends AbstractCookingRecipe>> match =
                    level.getRecipeManager().getRecipeFor(cookingType, single, level);
            if (match.isEmpty()) {
                continue;
            }
            AbstractCookingRecipe recipe = match.get().value();
            ItemStack result = recipe.assemble(single, level.registryAccess());
            if (result.isEmpty()) {
                continue;
            }
            int avail = 0;
            for (int i = 0; i < inputItems.getSlots(); i++) {
                ItemStack s = inputItems.getStackInSlot(i);
                if (ItemStack.isSameItemSameComponents(s, stack)) {
                    avail += s.getCount();
                }
            }
            int maxBatch = Math.min(maxParallel, avail);
            int fitBatch = findMaxFitBatch(List.of(result), Optional.empty(), maxBatch, sink::canFit);
            if (fitBatch <= 0) {
                continue;
            }
            int cookTime = Math.max(1, recipe.getCookingTime());
            double energyPer = cookTime * SakuraMachineBlockEntity.VANILLA_SMELT_AE_PER_TICK;
            final ItemStack template = stack.copyWithCount(1);
            final ItemStack outCopy = result.copy();
            final int finalBatch = fitBatch;
            return Optional.of(new MachineDynamicMatch(
                    energyPer,
                    cookTime,
                    finalBatch,
                    () -> {
                        int rem = finalBatch;
                        for (int i = 0; i < inputItems.getSlots() && rem > 0; i++) {
                            ItemStack s = inputItems.getStackInSlot(i);
                            if (ItemStack.isSameItemSameComponents(s, template)) {
                                int take = Math.min(rem, s.getCount());
                                inputItems.extractItem(i, take, false);
                                rem -= take;
                            }
                        }
                        sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                    }
            ));
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchCrystalGrowth(
            ResourceLocation fnGroup,
            ItemStackHandler inputItems,
            @Nullable FluidTank fluidIn,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        int waterCost = CrystalGrowthRegistry.CRYSTAL_GROWTH_WATER_MB;
        int waterAvail = (fluidIn != null && !fluidIn.isEmpty() && fluidIn.getFluid().getFluid() == Fluids.WATER)
                ? fluidIn.getFluidAmount() : 0;
        if (waterAvail < waterCost) {
            return Optional.empty();
        }
        for (int s = 0; s < inputItems.getSlots(); s++) {
            ItemStack cat = inputItems.getStackInSlot(s);
            if (cat.isEmpty()) {
                continue;
            }
            ItemStack singleOut = CrystalGrowthRegistry.resolveOutput(cat.getItem(), fnGroup);
            if (singleOut.isEmpty()) {
                continue;
            }
            // Only 1 catalyst needed in the Catalyst Unit; parallel scales purely with Pantheon Parallel Units & water
            int maxBatch = Math.min(Math.max(1, maxParallel), waterAvail / waterCost);
            int fitBatch = findMaxFitBatch(List.of(singleOut), Optional.empty(), maxBatch, sink::canFit);
            if (fitBatch > 0) {
                final int finalBatch = fitBatch;
                final int drainWater = waterCost * finalBatch;
                final ItemStack outCopy = singleOut.copy();
                return Optional.of(new MachineDynamicMatch(
                        1500.0,
                        100,
                        finalBatch,
                        () -> {
                            if (drainWater > 0 && fluidIn != null) {
                                fluidIn.drain(drainWater, IFluidHandler.FluidAction.EXECUTE);
                            }
                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    private static Optional<MachineDynamicMatch> matchPlanting(
            ItemStackHandler inputItems,
            @Nullable FluidTank fluidIn,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        int baseSlots = inputItems instanceof CatalystTrackingItemHandler ct ? ct.getBaseSlotCount() : inputItems.getSlots();
        int waterAvail = (fluidIn != null && !fluidIn.isEmpty() && fluidIn.getFluid().getFluid() == Fluids.WATER)
                ? fluidIn.getFluidAmount() : 0;
        for (int s = 0; s < inputItems.getSlots(); s++) {
            ItemStack cat = inputItems.getStackInSlot(s);
            if (cat.isEmpty()) {
                continue;
            }
            PlantCultivationRegistry.PlantPlan plan = PlantCultivationRegistry.resolve(cat);
            if (plan == null) {
                continue;
            }
            boolean fromPatternInput = s < baseSlots;
            // Only 1 catalyst needed in the Catalyst Unit; parallel scales with Pantheon Parallel Units & water
            int maxBatch = Math.max(1, maxParallel);
            if (plan.waterMb() > 0) {
                if (waterAvail < plan.waterMb()) {
                    continue;
                }
                maxBatch = Math.min(maxBatch, waterAvail / plan.waterMb());
            }
            int fitBatch = findMaxFitBatch(plan.copyOutputs(), Optional.empty(), maxBatch, sink::canFit);
            if (fitBatch > 0) {
                final int finalBatch = fitBatch;
                final int drainWater = plan.waterMb() * finalBatch;
                final ItemStack returnedCatalyst = fromPatternInput ? cat.copyWithCount(finalBatch) : ItemStack.EMPTY;
                return Optional.of(new MachineDynamicMatch(
                        plan.energy(),
                        plan.duration(),
                        finalBatch,
                        () -> {
                            if (drainWater > 0 && fluidIn != null) {
                                fluidIn.drain(drainWater, IFluidHandler.FluidAction.EXECUTE);
                            }
                            List<ItemStack> delivered = new ArrayList<>(MachineDynamicMatch.scaleOutputs(plan.copyOutputs(), finalBatch));
                            if (!returnedCatalyst.isEmpty()) {
                                delivered.add(returnedCatalyst.copy());
                            }
                            sink.deliver(delivered, Optional.empty());
                        }
                ));
            }
        }
        return Optional.empty();
    }

    // =========================================================================
    // 4. Shared Helpers
    // =========================================================================

    private static boolean isPantheonCompatibleMachine(SakuraMachineType type) {
        return type != SakuraMachineType.SAKURA_GENERATOR
                && type != SakuraMachineType.SAKURA_GALVANIZER
                && type != SakuraMachineType.SAKURA_TIDEVEIL
                && type != SakuraMachineType.SAKURA_STARBREAKER;
    }

    private static boolean hasMatchingModule(ResourceLocation reqMoldId, List<ItemStack> effectiveModules) {
        for (ItemStack mod : effectiveModules) {
            if (SakuraMachineRecipe.matchesMold(reqMoldId, mod)) {
                return true;
            }
        }
        return false;
    }

    public static List<GenericStack> mergeGenericStacks(List<GenericStack> list) {
        Map<AEKey, Long> merged = new LinkedHashMap<>();
        for (GenericStack gs : list) {
            if (gs == null || gs.what() == null || gs.amount() <= 0L) {
                continue;
            }
            merged.merge(gs.what(), gs.amount(), (a, b) -> {
                long sum = a + b;
                return sum < 0L ? Long.MAX_VALUE : sum;
            });
        }
        List<GenericStack> out = new ArrayList<>(merged.size());
        for (Map.Entry<AEKey, Long> e : merged.entrySet()) {
            out.add(new GenericStack(e.getKey(), e.getValue()));
        }
        return out;
    }

    public static ItemStack iconForKey(AEKey key) {
        if (key == null) {
            return ItemStack.EMPTY;
        }
        if (key instanceof AEItemKey itemKey) {
            return itemKey.toStack(1);
        }
        return appeng.items.misc.WrappedGenericStack.wrap(key, 0);
    }

    private static ItemStackHandler buildVirtualItemHandler(List<GenericStack> mergedInputs) {
        List<ItemStack> expanded = new ArrayList<>();
        for (GenericStack gs : mergedInputs) {
            if (gs.what() instanceof AEItemKey itemKey) {
                long rem = gs.amount();
                while (rem > 0L && expanded.size() < 255) {
                    int chunk = (int) Math.min(64L, rem);
                    expanded.add(itemKey.toStack(chunk));
                    rem -= chunk;
                }
                if (rem > 0L) {
                    expanded.add(itemKey.toStack((int) Math.min(Integer.MAX_VALUE, rem)));
                }
            }
        }
        ItemStackHandler handler = new ItemStackHandler(Math.max(1, expanded.size())) {
            @Override
            public int getSlotLimit(int slot) {
                return Integer.MAX_VALUE;
            }
        };
        for (int i = 0; i < expanded.size(); i++) {
            handler.setStackInSlot(i, expanded.get(i));
        }
        return handler;
    }

    private static ItemStackHandler cloneItemHandler(ItemStackHandler src) {
        ItemStackHandler copy = new ItemStackHandler(src.getSlots()) {
            @Override
            public int getSlotLimit(int slot) {
                return Integer.MAX_VALUE;
            }
        };
        for (int i = 0; i < src.getSlots(); i++) {
            ItemStack s = src.getStackInSlot(i);
            if (!s.isEmpty()) {
                copy.setStackInSlot(i, s.copy());
            }
        }
        return copy;
    }

    private static List<ItemStack> toItemList(ItemStackHandler handler) {
        List<ItemStack> out = new ArrayList<>(handler.getSlots());
        for (int i = 0; i < handler.getSlots(); i++) {
            out.add(handler.getStackInSlot(i));
        }
        return out;
    }

    private static List<FluidStack> extractMultiFluids(DistinctGenericKeyInv keys, FluidTank fallback) {
        List<FluidStack> fluids = new ArrayList<>();
        for (int i = 0; i < keys.size(); i++) {
            AEKey k = keys.getKey(i);
            long amt = keys.getAmount(i);
            if (k instanceof AEFluidKey fk && amt > 0L) {
                fluids.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, amt)));
            }
        }
        if (fluids.isEmpty() && !fallback.isEmpty()) {
            fluids.add(fallback.getFluid().copy());
        }
        return fluids;
    }

    private static List<GenericStack> toGenericOutputs(List<ItemStack> items, Optional<FluidStack> fluid) {
        return toGenericOutputs(items, fluid, List.of());
    }

    private static List<GenericStack> toGenericOutputs(
            List<ItemStack> items, Optional<FluidStack> fluid, List<GenericStack> extraKeys
    ) {
        List<GenericStack> list = new ArrayList<>();
        for (ItemStack s : items) {
            if (!s.isEmpty()) {
                list.add(new GenericStack(AEItemKey.of(s), s.getCount()));
            }
        }
        fluid.filter(f -> !f.isEmpty()).ifPresent(f ->
                list.add(new GenericStack(AEFluidKey.of(f), f.getAmount())));
        for (GenericStack gs : extraKeys) {
            if (gs != null && gs.what() != null && gs.amount() > 0L) {
                list.add(gs);
            }
        }
        return mergeGenericStacks(list);
    }

    private static java.math.BigInteger safeEnergyMul(double unitEnergy, long batch) {
        if (batch <= 0L || unitEnergy <= 0.0 || !Double.isFinite(unitEnergy)) {
            return java.math.BigInteger.ONE;
        }
        java.math.BigDecimal prod = java.math.BigDecimal.valueOf(unitEnergy)
                .multiply(java.math.BigDecimal.valueOf(batch));
        java.math.BigInteger res = prod.setScale(0, java.math.RoundingMode.CEILING).toBigInteger();
        return res.max(java.math.BigInteger.ONE);
    }

    private static List<GenericStack> scaleGenericOutputs(List<GenericStack> unit, long batch) {
        if (batch <= 1L) {
            return unit;
        }
        List<GenericStack> out = new ArrayList<>(unit.size());
        for (GenericStack gs : unit) {
            long amt = gs.amount();
            long scaled = (amt > 0L && batch > Long.MAX_VALUE / amt) ? Long.MAX_VALUE : (amt * batch);
            out.add(new GenericStack(gs.what(), scaled));
        }
        return out;
    }

    private static boolean matchesOutputKey(AEKey produced, AEKey claimed, Set<Item> ignoreNbtOutputItems) {
        if (produced.equals(claimed)) {
            return true;
        }
        if (!ignoreNbtOutputItems.isEmpty()
                && produced instanceof AEItemKey prodItem
                && claimed instanceof AEItemKey claimedItem
                && ignoreNbtOutputItems.contains(claimedItem.getItem())) {
            return prodItem.getItem() == claimedItem.getItem();
        }
        return false;
    }

    private static int findCoveringScale(
            List<GenericStack> unitOutputs,
            List<GenericStack> claimedOutputs,
            int maxScale,
            Set<Item> ignoreNbtOutputItems
    ) {
        if (unitOutputs.isEmpty() || claimedOutputs.isEmpty() || maxScale <= 0) {
            return 0;
        }
        int requiredScale = 1;
        for (GenericStack claimed : claimedOutputs) {
            long unitAmt = 0L;
            for (GenericStack u : unitOutputs) {
                if (matchesOutputKey(u.what(), claimed.what(), ignoreNbtOutputItems)) {
                    long sum = unitAmt + u.amount();
                    unitAmt = sum < 0L ? Long.MAX_VALUE : sum;
                }
            }
            if (unitAmt <= 0L) {
                return 0;
            }
            long need = (claimed.amount() - 1L) / unitAmt + 1L;
            if (need > maxScale) {
                return 0;
            }
            requiredScale = Math.max(requiredScale, (int) need);
        }
        return requiredScale <= maxScale ? requiredScale : 0;
    }

    private static boolean coversClaimedOutputs(
            List<GenericStack> actual,
            List<GenericStack> claimed,
            Set<Item> ignoreNbtOutputItems
    ) {
        if (actual.isEmpty() || claimed.isEmpty()) {
            return false;
        }
        List<GenericStack> mergedActual = mergeGenericStacks(actual);
        for (GenericStack req : claimed) {
            long got = 0L;
            for (GenericStack a : mergedActual) {
                if (matchesOutputKey(a.what(), req.what(), ignoreNbtOutputItems)) {
                    long sum = got + a.amount();
                    got = sum < 0L ? Long.MAX_VALUE : sum;
                }
            }
            if (got < req.amount()) {
                return false;
            }
        }
        return true;
    }

    private static int findMaxFitBatch(
            List<ItemStack> unitItems,
            Optional<FluidStack> unitFluid,
            int maxBatch,
            ManualOutputFitChecker fitChecker
    ) {
        if (maxBatch <= 0) {
            return 0;
        }
        if (!fitChecker.canFit(unitItems, unitFluid)) {
            return 0;
        }
        if (maxBatch == 1) {
            return 1;
        }
        if (fitChecker.canFit(
                MachineDynamicMatch.scaleOutputs(unitItems, maxBatch),
                unitFluid.map(f -> f.copyWithAmount(safeScaleInt(f.getAmount(), maxBatch))))) {
            return maxBatch;
        }
        int lo = 1;
        int hi = maxBatch - 1;
        int best = 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            boolean ok = fitChecker.canFit(
                    MachineDynamicMatch.scaleOutputs(unitItems, mid),
                    unitFluid.map(f -> f.copyWithAmount(safeScaleInt(f.getAmount(), mid)))
            );
            if (ok) {
                best = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return best;
    }

    private static int safeScaleInt(int base, long mult) {
        if (base <= 0 || mult <= 0L) {
            return 0;
        }
        if (mult > Integer.MAX_VALUE / base) {
            return Integer.MAX_VALUE;
        }
        return (int) (base * mult);
    }

    private static final class CapturingSink implements MachineDynamicMatch.OutputSink {
        private final List<GenericStack> captured = new ArrayList<>();

        @Override
        public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
            return true;
        }

        @Override
        public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
            for (ItemStack s : items) {
                if (!s.isEmpty()) {
                    captured.add(new GenericStack(AEItemKey.of(s), s.getCount()));
                }
            }
            fluid.filter(f -> !f.isEmpty()).ifPresent(f ->
                    captured.add(new GenericStack(AEFluidKey.of(f), f.getAmount())));
        }

        public void deliverDreamweaver(List<ItemStack> items, List<FluidStack> fluids, List<GenericStack> genericKeys) {
            for (ItemStack s : items) {
                if (!s.isEmpty()) {
                    captured.add(new GenericStack(AEItemKey.of(s), s.getCount()));
                }
            }
            for (FluidStack f : fluids) {
                if (f != null && !f.isEmpty()) {
                    captured.add(new GenericStack(AEFluidKey.of(f), f.getAmount()));
                }
            }
            for (GenericStack gs : genericKeys) {
                if (gs != null && gs.what() != null && gs.amount() > 0L) {
                    captured.add(gs);
                }
            }
        }

        public List<GenericStack> getCaptured() {
            return mergeGenericStacks(captured);
        }
    }

    private record FilteringTradeSink(ItemStack targetOut, boolean ignoreNbt, CapturingSink delegate) implements MachineDynamicMatch.OutputSink {
        @Override
        public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
            for (ItemStack s : items) {
                if (ignoreNbt ? ItemStack.isSameItem(s, targetOut) : ItemStack.isSameItemSameComponents(s, targetOut)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
            delegate.deliver(items, fluid);
        }
    }
}
