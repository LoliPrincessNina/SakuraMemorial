package com.sakurarina.sakuramemorial.machine;

import com.sakurarina.sakuramemorial.fluid.ModFluids;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Map;

/**
 * Fuel validation and burn-time conversion rules for {@link SakuraMachineType#SAKURA_GENERATOR}:
 * - Solid fuels: any item with {@code getBurnTime(RecipeType.SMELTING) > 0}, strictly rejecting
 *   all bucket items ({@link BucketItem}) and container-returning items ({@code hasCraftingRemainingItem()}).
 * - Fluid fuels (3-tier dynamic lookup):
 *   1. Vanilla Lava ({@code minecraft:lava}): 20.0 burn ticks/mB (20,000 ticks / 1,000 mB).
 *   2. Generic bucket derivation: {@code fluid.getBucket()} burn time / 1000.0 ticks/mB.
 *   3. Common tech-mod fuel fluids (Ender IO, Actually Additions) and {@code #c:fuels} / {@code #c:liquid_fuels} tags.
 */
public final class GeneratorFuelHelper {

    public static final int FLUID_UNIT_MB = 100;
    public static final int CHEMICAL_UNIT_MB = 10;
    public static final int COOLANT_BATCH_MB = 10;
    public static final double PASSIVE_AE_PER_TICK = 100.0;
    public static final double AE_PER_BURN_TICK = 20.0;
    /**
     * Mekanism Generators Bio-Generator yields 70,000 J (28,000 FE = 14,000 AE) per Bio-Fuel item
     * (200 ticks at 350 J/t = 70 AE/t). At 20 AE/burn tick, 14,000 / 20 = 700 burn ticks.
     */
    public static final int BIO_FUEL_BURN_TICKS = 700;
    public static final double WATER_COOLANT_MULTIPLIER = 1.5;
    public static final double POWDER_SNOW_COOLANT_MULTIPLIER = 4.0;
    public static final double GLACIAL_AETHER_COOLANT_MULTIPLIER = 16.0;

    private static final TagKey<Fluid> TAG_FUELS =
            TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "fuels"));
    private static final TagKey<Fluid> TAG_LIQUID_FUELS =
            TagKey.create(Registries.FLUID, ResourceLocation.fromNamespaceAndPath("c", "liquid_fuels"));
    private static final TagKey<Item> TAG_BIO_FUELS =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "fuels/bio"));
    private static final TagKey<Item> TAG_REDSTONE_DUST =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "dusts/redstone"));
    private static final TagKey<Item> TAG_REDSTONE_BLOCK =
            TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/redstone"));

    /**
     * Fallback Mekanism Gas-Burning Generator chemical fuel densities (in burn ticks per 1 mB,
     * where 1 burn tick = 20 AE = 40 FE = 100 J):
     * - Hydrogen: 200 J/mB = 40 AE/mB -> 2.0 burn ticks/mB
     * - Ethene (Ethylene): 56,320 J/mB (40 ticks * 1,408 J/t) = 11,264 AE/mB -> 563.2 burn ticks/mB
     */
    private static final Map<ResourceLocation, Double> KNOWN_CHEMICAL_FUEL_TICKS_PER_MB = Map.of(
            ResourceLocation.parse("mekanism:hydrogen"), 2.0,
            ResourceLocation.parse("mekanism:ethene"), 563.2
    );

    private static final Map<ResourceLocation, Double> KNOWN_MOD_FLUID_TICKS_PER_MB = Map.ofEntries(
            // Ender IO
            Map.entry(ResourceLocation.parse("enderio:hootch"), 6.0),
            Map.entry(ResourceLocation.parse("enderio:fire_water"), 15.0),
            Map.entry(ResourceLocation.parse("enderio:rocket_fuel"), 16.0),
            Map.entry(ResourceLocation.parse("enderio:vapor_of_levity"), 12.0),
            // Actually Additions
            Map.entry(ResourceLocation.parse("actuallyadditions:canola_oil"), 8.0),
            Map.entry(ResourceLocation.parse("actuallyadditions:refined_canola_oil"), 16.0),
            Map.entry(ResourceLocation.parse("actuallyadditions:crystallized_oil"), 28.0),
            Map.entry(ResourceLocation.parse("actuallyadditions:empowered_oil"), 48.0)
    );

    private GeneratorFuelHelper() {
    }

    /**
     * Strictly rejects bucket items and container-returning items so liquid fuels can only enter via the fluid tank.
     */
    public static boolean isAllowedSolidFuel(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof BucketItem || stack.hasCraftingRemainingItem()) {
            return false;
        }
        return getBioFuelBurnTicks(stack) > 0
                || stack.getBurnTime(RecipeType.SMELTING) > 0
                || getMekanismEnergyConversionBurnTicks(stack) > 0;
    }

    public static int getSolidBurnTicks(ItemStack stack) {
        if (!isAllowedSolidFuel(stack)) {
            return 0;
        }
        // Priority 1: #c:fuels/bio (Mekanism Bio-Generator fuel) strictly before vanilla furnace fuel
        int bioTicks = getBioFuelBurnTicks(stack);
        if (bioTicks > 0) {
            return bioTicks;
        }
        // Priority 2: Standard furnace fuels
        int vanilla = Math.max(0, stack.getBurnTime(RecipeType.SMELTING));
        if (vanilla > 0) {
            return vanilla;
        }
        // Priority 3: Mekanism energy conversion items (Redstone Dust / Block)
        return getMekanismEnergyConversionBurnTicks(stack);
    }

    /**
     * Recognizes {@code #c:fuels/bio} items (e.g. Mekanism Bio-Fuel) with Mekanism Bio-Generator
     * energy equivalence before generic furnace burn-time checks.
     */
    public static int getBioFuelBurnTicks(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (stack.is(TAG_BIO_FUELS)) {
            return BIO_FUEL_BURN_TICKS;
        }
        return 0;
    }

    /**
     * Fallback lookup for known Mekanism Gas-Burning Generator chemical fuels by registry ID.
     */
    public static double getKnownChemicalFuelBurnTicksPerMb(@org.jetbrains.annotations.Nullable ResourceLocation chemId) {
        if (chemId == null) {
            return 0.0;
        }
        return KNOWN_CHEMICAL_FUEL_TICKS_PER_MB.getOrDefault(chemId, 0.0);
    }

    /**
     * Adapts Mekanism {@code mekanism:energy_conversion} items (Redstone Dust = 10,000 J -> 200 ticks,
     * Redstone Block = 90,000 J -> 1,800 ticks) as solid fuels in Sakura Generator when Mekanism is loaded.
     */
    private static int getMekanismEnergyConversionBurnTicks(ItemStack stack) {
        if (!ModList.get().isLoaded("mekanism")) {
            return 0;
        }
        if (stack.is(TAG_REDSTONE_BLOCK) || stack.is(Items.REDSTONE_BLOCK)) {
            return 1800;
        }
        if (stack.is(TAG_REDSTONE_DUST) || stack.is(Items.REDSTONE)) {
            return 200;
        }
        return 0;
    }

    /**
     * Returns burn ticks per 1 mB of fluid, or 0.0 if the fluid is not a valid fuel.
     */
    public static double getFluidBurnTicksPerMb(FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0.0;
        }
        return getFluidBurnTicksPerMb(stack.getFluid());
    }

    public static double getFluidBurnTicksPerMb(Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return 0.0;
        }
        // 1. Vanilla Lava baseline: 20,000 ticks / 1,000 mB = 20.0 ticks/mB
        if (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) {
            return 20.0;
        }
        // 2. Known tech-mod liquid fuels (Ender IO / Actually Additions)
        ResourceLocation fluidId = BuiltInRegistries.FLUID.getKey(fluid);
        Double known = KNOWN_MOD_FLUID_TICKS_PER_MB.get(fluidId);
        if (known != null && known > 0.0) {
            return known;
        }
        // 3. Generic bucket-item burn time derivation: burnTime / 1000.0
        Item bucket = fluid.getBucket();
        if (bucket != Items.AIR) {
            int bucketBurn = new ItemStack(bucket).getBurnTime(RecipeType.SMELTING);
            if (bucketBurn > 0) {
                return bucketBurn / 1000.0;
            }
        }
        // 4. Generic #c:fuels / #c:liquid_fuels tag fallback
        if (fluid.defaultFluidState().is(TAG_FUELS) || fluid.defaultFluidState().is(TAG_LIQUID_FUELS)) {
            return 10.0;
        }
        return 0.0;
    }

    public static boolean isAllowedFluidFuel(FluidStack stack) {
        return getFluidBurnTicksPerMb(stack) > 0.0;
    }

    /**
     * Returns the efficiency multiplier for generator coolants, or 1.0 if the fluid is not a coolant.
     * - Glacial Aether ({@code sakuramemorial:glacial_aether}): 16.0x
     * - Water ({@code minecraft:water}): 1.5x
     */
    public static double getCoolantMultiplier(FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 1.0;
        }
        return getCoolantMultiplier(stack.getFluid());
    }

    public static double getCoolantMultiplier(Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return 1.0;
        }
        if (fluid == ModFluids.GLACIAL_AETHER.source().get() || fluid == ModFluids.GLACIAL_AETHER.flowing().get()) {
            return GLACIAL_AETHER_COOLANT_MULTIPLIER;
        }
        if (fluid == ModFluids.POWDER_SNOW.source().get() || fluid == ModFluids.POWDER_SNOW.flowing().get()) {
            return POWDER_SNOW_COOLANT_MULTIPLIER;
        }
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) {
            return WATER_COOLANT_MULTIPLIER;
        }
        return 1.0;
    }

    public static boolean isAllowedCoolant(FluidStack stack) {
        return getCoolantMultiplier(stack) > 1.0;
    }
}
