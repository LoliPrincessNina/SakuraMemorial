package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import org.jetbrains.annotations.Nullable;

/**
 * Unified matching engine for Function Slot items across all Sakura Memorial machines and recipes:
 * 1. Filled Module ({@code sakuramemorial:filled}): matches by its {@code recipe_group} component
 *    (unconfigured {@code filled} without {@code recipe_group} ALWAYS fails matching).
 * 2. Fluid & Chemical Containers: NEVER hardcodes bucket item IDs; extracts the contained
 *    Fluid ID via {@link FluidUtil#getFluidContained(ItemStack)} or Chemical ID via Mekanism's
 *    {@code IChemicalHandler} item capability and matches directly against Fluid ID / Chemical ID.
 * 3. Regular Items (including {@code sakuramemorial:blank}, AE2 presses, etc.): matches by Item ID.
 */
public final class FunctionItemMatcher {

    private FunctionItemMatcher() {
    }

    /**
     * Extracts the contained Fluid from any fluid container (buckets, tanks, drums, etc.)
     * using NeoForge's standard {@link FluidUtil#getFluidContained(ItemStack)} capability API.
     */
    public static Fluid extractContainedFluid(ItemStack stack) {
        if (stack.isEmpty()) {
            return Fluids.EMPTY;
        }
        FluidStack contained = FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
        if (!contained.isEmpty() && contained.getFluid() != Fluids.EMPTY) {
            return contained.getFluid();
        }
        return Fluids.EMPTY;
    }

    @Nullable
    public static ResourceLocation extractContainedFluidId(ItemStack stack) {
        Fluid fluid = extractContainedFluid(stack);
        if (fluid == Fluids.EMPTY) {
            return null;
        }
        return BuiltInRegistries.FLUID.getKey(fluid);
    }

    @Nullable
    public static ResourceLocation extractContainedChemicalId(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        return PhasorChemicalBridge.getContainedChemicalId(stack);
    }

    public static boolean isFilledFluidContainer(ItemStack stack) {
        return extractContainedFluid(stack) != Fluids.EMPTY;
    }

    public static boolean isFilledChemicalContainer(ItemStack stack) {
        return extractContainedChemicalId(stack) != null;
    }

    /**
     * Matches a required identifier (a {@code recipe_group}, Fluid ID, Chemical ID, or Item ID)
     * against the provided Function Slot {@link ItemStack}.
     */
    public static boolean matches(ResourceLocation requiredId, ItemStack providedFunctionItem) {
        if (requiredId == null || providedFunctionItem.isEmpty()) {
            return false;
        }

        // 1. Filled Module: strictly match by recipe_group component; reject unconfigured filled
        if (ModuleRecipeGroups.isFilled(providedFunctionItem)) {
            ResourceLocation actualGroup = ModuleRecipeGroups.getRecipeGroup(providedFunctionItem);
            if (actualGroup == null) {
                return false;
            }
            if (requiredId.equals(actualGroup)) {
                return true;
            }
            // Downward compatibility: ECO Large Working Station covers ECO Working Station recipes
            if (ModuleRecipeGroups.ECO_LARGE_WORKING_STATION.equals(actualGroup)
                    && ModuleRecipeGroups.ECO_WORKING_STATION.equals(requiredId)) {
                return true;
            }
            return false;
        }

        // 2. Fluid container (Capability-based Fluid ID match, no hardcoded bucket IDs)
        ResourceLocation containedFluidId = extractContainedFluidId(providedFunctionItem);
        if (containedFluidId != null) {
            if (requiredId.equals(containedFluidId)) {
                return true;
            }
            // If recipe author specified a fluid container item (e.g. a bucket), resolve its fluid via Capability too
            Item requiredItem = BuiltInRegistries.ITEM.get(requiredId);
            if (requiredItem != Items.AIR) {
                ResourceLocation reqFluidId = extractContainedFluidId(new ItemStack(requiredItem));
                if (reqFluidId != null && reqFluidId.equals(containedFluidId)) {
                    return true;
                }
            }
            return false;
        }

        // 3. Chemical container (Capability-based Chemical ID match)
        ResourceLocation containedChemId = extractContainedChemicalId(providedFunctionItem);
        if (containedChemId != null) {
            if (requiredId.equals(containedChemId)) {
                return true;
            }
            Item requiredItem = BuiltInRegistries.ITEM.get(requiredId);
            if (requiredItem != Items.AIR) {
                ResourceLocation reqChemId = extractContainedChemicalId(new ItemStack(requiredItem));
                if (reqChemId != null && reqChemId.equals(containedChemId)) {
                    return true;
                }
            }
            return false;
        }

        // 4. Regular item (blank module, presses, tiny_tnt, etc.): match by Item ID
        ResourceLocation actualItemId = BuiltInRegistries.ITEM.getKey(providedFunctionItem.getItem());
        if (requiredId.equals(actualItemId)) {
            return true;
        }

        // Universal / Cosmilite Press acts as a universal substitute for any press
        if (SakuraMachineRecipe.isUniversalPress(providedFunctionItem)) {
            Item requiredItem = BuiltInRegistries.ITEM.get(requiredId);
            if (requiredItem != Items.AIR && SakuraMachineRecipe.isAnyPress(new ItemStack(requiredItem))) {
                return true;
            }
        }

        return false;
    }
}
