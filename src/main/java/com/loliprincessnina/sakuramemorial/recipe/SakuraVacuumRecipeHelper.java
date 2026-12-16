package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Reverse bottling (emptying / draining) engine & JEI collector for Sakura Vacuum Station (繁櫻真空站).
 * Works standalone without Create (buckets, water bottles, arbitrary fluid containers),
 * and automatically adapts {@code create:emptying} recipes when Create is loaded.
 */
public final class SakuraVacuumRecipeHelper {

    public static final int BUCKET_FLUID_MB = 1000;
    public static final int BOTTLE_WATER_MB = 250;
    public static final double VACUUM_ENERGY = 400.0;
    public static final int VACUUM_TICKS = 20;

    private SakuraVacuumRecipeHelper() {
    }

    public static Optional<MachineDynamicMatch> matchVacuum(
            Level level,
            ItemStackHandler inputItems,
            FluidTank outputFluidTank,
            @org.jetbrains.annotations.Nullable com.loliprincessnina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler chemicalHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        // 1. Create emptying recipes (when Create is loaded)
        if (ModList.get().isLoaded("create")) {
            Optional<MachineDynamicMatch> createMatch = CreateRecipeCompat.matchEmptying(
                    level, inputItems, maxParallel, sink);
            if (createMatch.isPresent()) {
                return createMatch;
            }
        }

        // 2. Built-in reverse bottling (Bucket, Water Bottle, arbitrary IFluidHandlerItem)
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }

            // 2a. Water Bottle -> Glass Bottle + 250 mB Water
            if (stack.is(Items.POTION)) {
                PotionContents contents = stack.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
                if (contents != null && contents.is(Potions.WATER)) {
                    int maxBatch = Math.min(maxParallel, stack.getCount());
                    for (int b = maxBatch; b >= 1; b--) {
                        List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(new ItemStack(Items.GLASS_BOTTLE)), b);
                        FluidStack flOut = new FluidStack(Fluids.WATER, BOTTLE_WATER_MB * b);
                        if (sink.canFit(outs, Optional.of(flOut))) {
                            final int targetSlot = slot;
                            final int finalBatch = b;
                            return Optional.of(new MachineDynamicMatch(
                                    VACUUM_ENERGY, VACUUM_TICKS, finalBatch,
                                    () -> {
                                        inputItems.extractItem(targetSlot, finalBatch, false);
                                        sink.deliver(
                                                MachineDynamicMatch.scaleOutputs(List.of(new ItemStack(Items.GLASS_BOTTLE)), finalBatch),
                                                Optional.of(new FluidStack(Fluids.WATER, BOTTLE_WATER_MB * finalBatch))
                                        );
                                    }
                            ));
                        }
                    }
                }
            }

            // 2b. Filled Bucket -> Empty Bucket + 1000 mB Fluid
            if (stack.getItem() instanceof BucketItem bucket && bucket.content != Fluids.EMPTY) {
                Fluid fluid = bucket.content;
                int maxBatch = Math.min(maxParallel, stack.getCount());
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(new ItemStack(Items.BUCKET)), b);
                    FluidStack flOut = new FluidStack(fluid, BUCKET_FLUID_MB * b);
                    if (sink.canFit(outs, Optional.of(flOut))) {
                        final int targetSlot = slot;
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(
                                VACUUM_ENERGY, VACUUM_TICKS, finalBatch,
                                () -> {
                                    inputItems.extractItem(targetSlot, finalBatch, false);
                                    sink.deliver(
                                            MachineDynamicMatch.scaleOutputs(List.of(new ItemStack(Items.BUCKET)), finalBatch),
                                            Optional.of(new FluidStack(fluid, BUCKET_FLUID_MB * finalBatch))
                                    );
                                }
                        ));
                    }
                }
            }

            // 2c. Arbitrary Fluid Container (IFluidHandlerItem)
            ItemStack probe = stack.copyWithCount(1);
            IFluidHandlerItem cap = probe.getCapability(Capabilities.FluidHandler.ITEM);
            if (cap != null) {
                int space = outputFluidTank.getCapacity() - outputFluidTank.getFluidAmount();
                if (space <= 0) {
                    continue;
                }
                FluidStack drained = cap.drain(space, IFluidHandler.FluidAction.SIMULATE);
                if (!drained.isEmpty()) {
                    // Simulate actual execution on probe copy to get exact remaining container
                    FluidStack realSim = cap.drain(drained.getAmount(), IFluidHandler.FluidAction.EXECUTE);
                    ItemStack remainder = cap.getContainer();
                    List<ItemStack> outs = remainder.isEmpty() ? List.of() : List.of(remainder.copy());
                    if (!realSim.isEmpty() && sink.canFit(outs, Optional.of(realSim))) {
                        final int targetSlot = slot;
                        final int drainAmt = realSim.getAmount();
                        return Optional.of(new MachineDynamicMatch(
                                VACUUM_ENERGY, VACUUM_TICKS, 1,
                                () -> {
                                    ItemStack one = inputItems.extractItem(targetSlot, 1, false);
                                    if (one.isEmpty()) {
                                        return;
                                    }
                                    IFluidHandlerItem itemCap = one.getCapability(Capabilities.FluidHandler.ITEM);
                                    if (itemCap == null) {
                                        return;
                                    }
                                    FluidStack extracted = itemCap.drain(drainAmt, IFluidHandler.FluidAction.EXECUTE);
                                    ItemStack rem = itemCap.getContainer();
                                    List<ItemStack> outList = rem.isEmpty() ? List.of() : List.of(rem);
                                    sink.deliver(outList, extracted.isEmpty() ? Optional.empty() : Optional.of(extracted));
                                }
                        ));
                    }
                }
            }
        }
        // 3. Mekanism Chemical Containers -> Chemical Output Tank
        if (chemicalHandler != null) {
            Optional<MachineDynamicMatch> chemMatch =
                    com.loliprincessnina.sakuramemorial.compat.mekanism.PhasorChemicalBridge
                            .matchChemicalContainerVacuum(inputItems, chemicalHandler, maxParallel, sink);
            if (chemMatch.isPresent()) {
                return chemMatch;
            }
        }

        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectJeiRecipes(Level level) {
        List<SakuraJeiRecipe> recipes = new ArrayList<>();
        Set<Fluid> seenFluids = new HashSet<>();

        // Water Bottle -> Glass Bottle + 250 mB Water
        recipes.add(new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_VACUUM_STATION,
                SakuraMachineMode.VACUUM,
                Ingredient.EMPTY,
                Optional.empty(),
                List.of(SizedIngredient.of(PotionContents.createItemStack(Items.POTION, Potions.WATER).getItem(), 1)),
                Optional.empty(),
                List.of(new ItemStack(Items.GLASS_BOTTLE)),
                Optional.of(new FluidStack(Fluids.WATER, BOTTLE_WATER_MB)),
                VACUUM_ENERGY, VACUUM_TICKS, null, null
        ));

        // All registered fluid buckets -> Empty Bucket + 1000 mB Fluid
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (fluid == Fluids.EMPTY || !fluid.isSource(fluid.defaultFluidState()) || !seenFluids.add(fluid)) {
                continue;
            }
            Item bucket = fluid.getBucket();
            if (bucket != Items.AIR && bucket != Items.BUCKET) {
                recipes.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_VACUUM_STATION,
                        SakuraMachineMode.VACUUM,
                        Ingredient.EMPTY,
                        Optional.empty(),
                        List.of(SizedIngredient.of(bucket, 1)),
                        Optional.empty(),
                        List.of(new ItemStack(Items.BUCKET)),
                        Optional.of(new FluidStack(fluid, BUCKET_FLUID_MB)),
                        VACUUM_ENERGY, VACUUM_TICKS, null, null
                ));
            }
        }

        // Create emptying recipes (when Create is loaded)
        if (ModList.get().isLoaded("create") && level != null) {
            recipes.addAll(CreateRecipeCompat.collectEmptyingJeiRecipes(level));
        }

        return recipes;
    }
}
