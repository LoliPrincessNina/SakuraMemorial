package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler;
import com.loliprincessnina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Bottling engine & JEI recipe collector for Sakura Bottling Station (繁櫻灌裝站).
 * <ul>
 *   <li>Standard Bucket &amp; Glass Bottle filling: listed in JEI, supports Parallel Card.</li>
 *   <li>Arbitrary Fluid &amp; Mekanism Chemical container filling (non-bucket, non-glass-bottle):
 *       fills as much as possible from the input tank (leaving overflow in input tank, and keeping
 *       a single partially filled container in the input slot until full); NOT listed in JEI,
 *       Parallel Card has NO effect.</li>
 * </ul>
 */
public final class SakuraBottlingRecipeHelper {

    public static final int BUCKET_FLUID_MB = 1000;
    public static final int BOTTLE_WATER_MB = 250;
    public static final double BOTTLING_ENERGY = 400.0;
    public static final int BOTTLING_TICKS = 20;

    private SakuraBottlingRecipeHelper() {
    }

    public static Optional<MachineDynamicMatch> matchBottling(
            ItemStackHandler inputItems,
            FluidTank inputFluidTank,
            @Nullable IPhasorChemicalHandler chemicalHandler,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        // 1. Standard Bucket & Glass Bottle filling (supports Parallel Card)
        if (!inputFluidTank.isEmpty()) {
            FluidStack tankFluid = inputFluidTank.getFluid();
            for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                ItemStack stack = inputItems.getStackInSlot(slot);
                if (stack.isEmpty()) {
                    continue;
                }

                // 1a. Empty Bucket + 1000 mB Fluid -> Filled Bucket
                if (stack.is(Items.BUCKET) && tankFluid.getAmount() >= BUCKET_FLUID_MB) {
                    Item bucketItem = tankFluid.getFluid().getBucket();
                    ItemStack singleResult = (bucketItem != Items.AIR && bucketItem != Items.BUCKET)
                            ? new ItemStack(bucketItem)
                            : ItemStack.EMPTY;
                    if (singleResult.isEmpty()) {
                        FluidTank simTank = new FluidTank(BUCKET_FLUID_MB);
                        simTank.setFluid(tankFluid.copyWithAmount(BUCKET_FLUID_MB));
                        FluidActionResult filled = FluidUtil.tryFillContainer(new ItemStack(Items.BUCKET), simTank, BUCKET_FLUID_MB, null, true);
                        if (filled.isSuccess() && !filled.getResult().isEmpty() && simTank.isEmpty()) {
                            singleResult = filled.getResult();
                        }
                    }
                    if (!singleResult.isEmpty()) {
                        int maxBatch = Math.min(maxParallel, Math.min(stack.getCount(), tankFluid.getAmount() / BUCKET_FLUID_MB));
                        for (int b = maxBatch; b >= 1; b--) {
                            List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(singleResult), b);
                            if (sink.canFit(outs, Optional.empty())) {
                                final int targetSlot = slot;
                                final int finalBatch = b;
                                final ItemStack outTemplate = singleResult.copy();
                                return Optional.of(new MachineDynamicMatch(
                                        BOTTLING_ENERGY,
                                        BOTTLING_TICKS,
                                        finalBatch,
                                        () -> {
                                            inputItems.extractItem(targetSlot, finalBatch, false);
                                            inputFluidTank.drain(BUCKET_FLUID_MB * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outTemplate), finalBatch), Optional.empty());
                                        }
                                ));
                            }
                        }
                    }
                }

                // 1b. Glass Bottle + Water (250 mB) -> Water Bottle, or modded bottle-fillable fluid
                if (stack.is(Items.GLASS_BOTTLE)) {
                    int costMb = 0;
                    ItemStack singleResult = ItemStack.EMPTY;
                    if (tankFluid.getFluid() == Fluids.WATER && tankFluid.getAmount() >= BOTTLE_WATER_MB) {
                        costMb = BOTTLE_WATER_MB;
                        singleResult = PotionContents.createItemStack(Items.POTION, Potions.WATER);
                    } else {
                        int probeAmt = Math.min(tankFluid.getAmount(), BUCKET_FLUID_MB);
                        FluidTank simTank = new FluidTank(probeAmt);
                        simTank.setFluid(tankFluid.copyWithAmount(probeAmt));
                        FluidActionResult filled = FluidUtil.tryFillContainer(new ItemStack(Items.GLASS_BOTTLE), simTank, probeAmt, null, true);
                        if (filled.isSuccess() && !filled.getResult().isEmpty()) {
                            int drained = probeAmt - simTank.getFluidAmount();
                            if (drained > 0) {
                                costMb = drained;
                                singleResult = filled.getResult();
                            }
                        }
                    }
                    if (costMb > 0 && !singleResult.isEmpty()) {
                        int maxBatch = Math.min(maxParallel, Math.min(stack.getCount(), tankFluid.getAmount() / costMb));
                        for (int b = maxBatch; b >= 1; b--) {
                            List<ItemStack> outs = MachineDynamicMatch.scaleOutputs(List.of(singleResult), b);
                            if (sink.canFit(outs, Optional.empty())) {
                                final int targetSlot = slot;
                                final int finalBatch = b;
                                final int drainPer = costMb;
                                final ItemStack outTemplate = singleResult.copy();
                                return Optional.of(new MachineDynamicMatch(
                                        BOTTLING_ENERGY,
                                        BOTTLING_TICKS,
                                        finalBatch,
                                        () -> {
                                            inputItems.extractItem(targetSlot, finalBatch, false);
                                            inputFluidTank.drain(drainPer * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                                            sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outTemplate), finalBatch), Optional.empty());
                                        }
                                ));
                            }
                        }
                    }
                }
            }
        }

        // 2. Arbitrary Fluid Containers (non-bucket, non-glass-bottle; Parallel Card scales per-cycle fill volume: 1,000 mB * maxParallel)
        if (!inputFluidTank.isEmpty()) {
            FluidStack tankFluid = inputFluidTank.getFluid();
            int maxTransferPerCycle = (int) Math.min(Integer.MAX_VALUE, (long) BUCKET_FLUID_MB * Math.max(1, maxParallel));
            int attemptAmt = Math.min(tankFluid.getAmount(), maxTransferPerCycle);
            for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                ItemStack stack = inputItems.getStackInSlot(slot);
                if (stack.isEmpty() || stack.is(Items.BUCKET) || stack.is(Items.GLASS_BOTTLE)) {
                    continue;
                }
                ItemStack singleCopy = stack.copyWithCount(1);
                IFluidHandlerItem itemCap = singleCopy.getCapability(Capabilities.FluidHandler.ITEM);
                if (itemCap == null) {
                    continue;
                }
                int filled = itemCap.fill(tankFluid.copyWithAmount(attemptAmt), IFluidHandler.FluidAction.EXECUTE);
                if (filled <= 0) {
                    continue;
                }
                ItemStack filledStack = itemCap.getContainer();
                boolean isFull = itemCap.fill(tankFluid.copyWithAmount(1), IFluidHandler.FluidAction.SIMULATE) == 0;
                boolean moveToOutput = isFull || stack.getCount() > 1;
                if (moveToOutput && !sink.canFit(List.of(filledStack), Optional.empty())) {
                    continue;
                }
                final int targetSlot = slot;
                final int finalCap = maxTransferPerCycle;
                double energy = BOTTLING_ENERGY * Math.max(1.0, Math.ceil(filled / (double) BUCKET_FLUID_MB));
                return Optional.of(new MachineDynamicMatch(
                        energy,
                        BOTTLING_TICKS,
                        1,
                        () -> {
                            ItemStack cur = inputItems.getStackInSlot(targetSlot);
                            if (cur.isEmpty() || inputFluidTank.isEmpty()) {
                                return;
                            }
                            ItemStack execCopy = cur.copyWithCount(1);
                            IFluidHandlerItem execCap = execCopy.getCapability(Capabilities.FluidHandler.ITEM);
                            if (execCap == null) {
                                return;
                            }
                            FluidStack avail = inputFluidTank.getFluid();
                            int execAttempt = Math.min(avail.getAmount(), finalCap);
                            int actualFilled = execCap.fill(avail.copyWithAmount(execAttempt), IFluidHandler.FluidAction.EXECUTE);
                            if (actualFilled <= 0) {
                                return;
                            }
                            inputFluidTank.drain(actualFilled, IFluidHandler.FluidAction.EXECUTE);
                            ItemStack resultContainer = execCap.getContainer();
                            boolean nowFull = execCap.fill(avail.copyWithAmount(1), IFluidHandler.FluidAction.SIMULATE) == 0;
                            if (nowFull || cur.getCount() > 1) {
                                inputItems.extractItem(targetSlot, 1, false);
                                sink.deliver(List.of(resultContainer), Optional.empty());
                            } else {
                                // Partially filled single container stays in input slot until full
                                inputItems.setStackInSlot(targetSlot, resultContainer);
                            }
                        }
                ));
            }
        }

        // 3. Arbitrary Mekanism Chemical Containers (non-bucket, non-glass-bottle; Parallel Card scales per-cycle fill volume)
        if (chemicalHandler != null) {
            Optional<MachineDynamicMatch> chemMatch =
                    PhasorChemicalBridge.matchChemicalContainerBottling(inputItems, chemicalHandler, maxParallel, sink);
            if (chemMatch.isPresent()) {
                return chemMatch;
            }
        }

        return Optional.empty();
    }

    /**
     * Collects JEI recipes for Sakura Bottling Station:
     * - All fluids + Bucket -> Filled Bucket
     * - Water (and any bottle-fillable modded fluid) + Glass Bottle -> Water/Potion Bottle
     * Arbitrary fluid/chemical containers are intentionally excluded from JEI (documented in GuideME only).
     */
    public static List<SakuraJeiRecipe> collectJeiRecipes() {
        List<SakuraJeiRecipe> recipes = new ArrayList<>();
        Set<Item> seenBuckets = new HashSet<>();

        // Water Bottle recipe first for high visibility
        ItemStack waterBottle = PotionContents.createItemStack(Items.POTION, Potions.WATER);
        recipes.add(new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_BOTTLING_STATION,
                SakuraMachineMode.BOTTLING,
                Ingredient.EMPTY,
                Optional.empty(),
                List.of(SizedIngredient.of(Items.GLASS_BOTTLE, 1)),
                Optional.of(SizedFluidIngredient.of(Fluids.WATER, BOTTLE_WATER_MB)),
                List.of(waterBottle),
                Optional.empty(),
                BOTTLING_ENERGY,
                BOTTLING_TICKS,
                null,
                null
        ));

        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (fluid == Fluids.EMPTY || !fluid.isSource(fluid.defaultFluidState())) {
                continue;
            }
            Item bucket = fluid.getBucket();
            if (bucket != Items.AIR && bucket != Items.BUCKET && seenBuckets.add(bucket)) {
                recipes.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_BOTTLING_STATION,
                        SakuraMachineMode.BOTTLING,
                        Ingredient.EMPTY,
                        Optional.empty(),
                        List.of(SizedIngredient.of(Items.BUCKET, 1)),
                        Optional.of(SizedFluidIngredient.of(fluid, BUCKET_FLUID_MB)),
                        List.of(new ItemStack(bucket)),
                        Optional.empty(),
                        BOTTLING_ENERGY,
                        BOTTLING_TICKS,
                        null,
                        null
                ));
            }

            if (fluid != Fluids.WATER) {
                try {
                    FluidTank simTank = new FluidTank(BUCKET_FLUID_MB);
                    simTank.setFluid(new FluidStack(fluid, BUCKET_FLUID_MB));
                    FluidActionResult filled = FluidUtil.tryFillContainer(new ItemStack(Items.GLASS_BOTTLE), simTank, BUCKET_FLUID_MB, null, true);
                    if (filled.isSuccess() && !filled.getResult().isEmpty()) {
                        int drained = BUCKET_FLUID_MB - simTank.getFluidAmount();
                        if (drained > 0) {
                            recipes.add(new SakuraJeiRecipe(
                                    SakuraMachineType.SAKURA_BOTTLING_STATION,
                                    SakuraMachineMode.BOTTLING,
                                    Ingredient.EMPTY,
                                    Optional.empty(),
                                    List.of(SizedIngredient.of(Items.GLASS_BOTTLE, 1)),
                                    Optional.of(SizedFluidIngredient.of(fluid, drained)),
                                    List.of(filled.getResult()),
                                    Optional.empty(),
                                    BOTTLING_ENERGY,
                                    BOTTLING_TICKS,
                                    null,
                                    null
                            ));
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return recipes;
    }
}
