package com.loliprincessnina.sakuramemorial.compat.mekanism;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.DreamweaverRecipeMatcher;
import com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pure-reflection Mekanism Extras ({@code mekanism_extras}) compatibility adapter.
 * MUST ONLY be invoked via {@link MekanismRecipeBridge} when {@code mekanism_extras} is loaded.
 *
 * Adapts:
 * - Advanced Electric Pump ({@code mekanism_extras:advanced_electric_pump}) in Sakura Phasor:
 *   high-efficiency Water -> Heavy Water conversion (1,000 mB -> 1,000 mB, 500 AE, 10 ticks).
 * - Naquadah Reactor ({@code mekanism_extras:naquadah_reactor}) in Sakura Dreamweaver:
 *   1. Water (1,000 mB) + Naquadah Uranium Fuel (100 mB) -> Polonium-Containing Steam (1,000 mB)
 *   2. Water (1,000 mB) + Rich Naquadah Fuel (50 mB) + Rich Uranium Fuel (50 mB) -> Polonium-Containing Steam (1,000 mB)
 *
 * Note: All standard Mekanism Extras machine recipes (metallurgic_infusing, chemical_conversion,
 * enriching, oxidizing, rotary, dissolution, purifying, injecting, reaction, nucleosynthesizing,
 * compressing, crushing, chemical_infusing, evaporating, activating, crystallizing, combining,
 * washing) are automatically handled by {@link MekanismRecipeCompat}.
 */
public final class MekanismExtrasRecipeCompat {

    private static final ResourceLocation HEAVY_WATER_ID = ResourceLocation.parse("mekanism:heavy_water");
    private static final ResourceLocation NAQUADAH_HEXAFLUORIDE_ID = ResourceLocation.parse("mekanism_extras:naquadah_hexafluoride");
    private static final ResourceLocation URANIUM_HEXAFLUORIDE_ID = ResourceLocation.parse("mekanism:uranium_hexafluoride");
    private static final ResourceLocation NAQUADAH_URANIUM_FUEL_ID = ResourceLocation.parse("mekanism_extras:naquadah_uranium_fuel");
    private static final ResourceLocation RICH_NAQUADAH_FUEL_ID = ResourceLocation.parse("mekanism_extras:rich_naquadah_fuel");
    private static final ResourceLocation RICH_URANIUM_FUEL_ID = ResourceLocation.parse("mekanism_extras:rich_uranium_fuel");
    private static final ResourceLocation POLONIUM_STEAM_ID = ResourceLocation.parse("mekanism_extras:polonium_containing_steam");
    private static final ResourceLocation MEK_STEAM_ID = ResourceLocation.parse("mekanism:steam");
    private static final ResourceLocation MEK_POLONIUM_ID = ResourceLocation.parse("mekanism:polonium");

    private record PumpConversion(
            String idSuffix,
            Fluid inputFluid,
            Fluid outputFluid,
            int amount,
            double energyAe,
            int durationTicks
    ) {
    }

    private static List<PumpConversion> getAdvancedPumpConversions() {
        List<PumpConversion> list = new ArrayList<>(3);
        // 1. Filter upgrade: Water -> Heavy Water
        Fluid heavyWater = BuiltInRegistries.FLUID.get(HEAVY_WATER_ID);
        if (heavyWater != Fluids.EMPTY) {
            double pumpAe = MekanismRecipeCompat.computeMachineEnergyAe("electricPump", 100L, 100);
            list.add(new PumpConversion("heavy_water", Fluids.WATER, heavyWater, 1000, pumpAe, 10));
        }
        // 2. Ionic Membrane upgrade: Naquadah Hexafluoride -> Rich Naquadah Fuel
        Fluid naqHex = BuiltInRegistries.FLUID.get(NAQUADAH_HEXAFLUORIDE_ID);
        Fluid richNaq = BuiltInRegistries.FLUID.get(RICH_NAQUADAH_FUEL_ID);
        if (naqHex != Fluids.EMPTY && richNaq != Fluids.EMPTY) {
            list.add(new PumpConversion("ionic_rich_naquadah", naqHex, richNaq, 1000, 50_000.0, 20));
        }
        // 3. Ionic Membrane upgrade: Uranium Hexafluoride -> Rich Uranium Fuel
        Fluid uraHex = BuiltInRegistries.FLUID.get(URANIUM_HEXAFLUORIDE_ID);
        Fluid richUra = BuiltInRegistries.FLUID.get(RICH_URANIUM_FUEL_ID);
        if (uraHex != Fluids.EMPTY && richUra != Fluids.EMPTY) {
            list.add(new PumpConversion("ionic_rich_uranium", uraHex, richUra, 1000, 50_000.0, 20));
        }
        return list;
    }

    private MekanismExtrasRecipeCompat() {
    }

    public static Optional<MachineDynamicMatch> matchAdvancedPump(
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        ItemStack whitelist = GlobalRecipeSortCache.getActiveWhitelistTarget();
        FluidTank[] tanks = {fluidIn1, fluidIn2};
        for (PumpConversion conv : getAdvancedPumpConversions()) {
            FluidStack sampleOut = new FluidStack(conv.outputFluid(), conv.amount());
            if (whitelist != null && !whitelist.isEmpty()
                    && !GlobalRecipeSortCache.matchesWhitelistFluidTarget(sampleOut, whitelist)) {
                continue;
            }
            for (FluidTank ft : tanks) {
                if (ft == null) {
                    continue;
                }
                FluidStack inFluid = ft.getFluid();
                if (inFluid.isEmpty() || !inFluid.getFluid().isSame(conv.inputFluid()) || inFluid.getAmount() < conv.amount()) {
                    continue;
                }
                int maxBatch = Math.min(maxParallel, inFluid.getAmount() / conv.amount());
                for (int b = maxBatch; b >= 1; b--) {
                    FluidStack scaledOut = new FluidStack(conv.outputFluid(), conv.amount() * b);
                    if (sink.canFit(List.of(), Optional.of(scaledOut))) {
                        final int finalBatch = b;
                        final PumpConversion matched = conv;
                        return Optional.of(new MachineDynamicMatch(
                                matched.energyAe(),
                                matched.durationTicks(),
                                finalBatch,
                                () -> {
                                    ft.drain(matched.amount() * finalBatch, IFluidHandler.FluidAction.EXECUTE);
                                    sink.deliver(List.of(), Optional.of(new FluidStack(matched.outputFluid(), matched.amount() * finalBatch)));
                                }
                        ));
                    }
                }
            }
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchNaquadahReactor(
            FluidTank fluidIn1,
            FluidTank fluidIn2,
            DistinctGenericKeyInv keyIn,
            int maxParallel,
            DreamweaverRecipeMatcher.DreamweaverSink sink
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

            List<GenericStack> baseOutputs = new ArrayList<>(2);
            Object polSteamStack = createChemicalStack(POLONIUM_STEAM_ID, 1000L);
            if (polSteamStack != null) {
                Object outKeyObj = mekKeyOf.invoke(null, polSteamStack);
                if (outKeyObj instanceof AEKey polSteamKey) {
                    baseOutputs.add(new GenericStack(polSteamKey, 1000L));
                }
            } else {
                // Fallback when mekanismgenerators is not installed (MEKE only registers polonium_containing_steam with mekanismgenerators)
                Object steamStack = createChemicalStack(MEK_STEAM_ID, 1000L);
                if (steamStack != null && mekKeyOf.invoke(null, steamStack) instanceof AEKey steamKey) {
                    baseOutputs.add(new GenericStack(steamKey, 1000L));
                }
                Object poloniumStack = createChemicalStack(MEK_POLONIUM_ID, 10L);
                if (poloniumStack != null && mekKeyOf.invoke(null, poloniumStack) instanceof AEKey poloniumKey) {
                    baseOutputs.add(new GenericStack(poloniumKey, 10L));
                }
            }
            if (baseOutputs.isEmpty()) {
                return Optional.empty();
            }

            // Locate Water source (either fluid tank or AEFluidKey in keyIn)
            FluidTank waterTank = null;
            if (fluidIn1 != null && fluidIn1.getFluid().getFluid().isSame(Fluids.WATER) && fluidIn1.getFluidAmount() >= 1000) {
                waterTank = fluidIn1;
            } else if (fluidIn2 != null && fluidIn2.getFluid().getFluid().isSame(Fluids.WATER) && fluidIn2.getFluidAmount() >= 1000) {
                waterTank = fluidIn2;
            }
            AEKey waterKey = null;
            long waterAvail = waterTank != null ? waterTank.getFluidAmount() : 0L;
            if (waterTank == null) {
                for (int i = 0; i < keyIn.size(); i++) {
                    AEKey k = keyIn.getKey(i);
                    long amt = keyIn.getAmount(i);
                    if (k instanceof AEFluidKey fk && fk.getFluid().isSame(Fluids.WATER) && amt >= 1000L) {
                        waterKey = k;
                        waterAvail = amt;
                        break;
                    }
                }
            }
            if (waterAvail < 1000L) {
                return Optional.empty();
            }

            AEKey mixedFuelKey = null;
            long mixedFuelAmt = 0L;
            AEKey richNaqKey = null;
            long richNaqAmt = 0L;
            AEKey richUraKey = null;
            long richUraAmt = 0L;

            for (int i = 0; i < keyIn.size(); i++) {
                AEKey k = keyIn.getKey(i);
                long amt = keyIn.getAmount(i);
                if (k == null || amt <= 0L || !mekKeyClass.isInstance(k)) {
                    continue;
                }
                Object chemStack = mekKeyGetStack.invoke(k);
                Object regName = chemGetTypeRegistryName.invoke(chemStack);
                if (NAQUADAH_URANIUM_FUEL_ID.equals(regName)) {
                    mixedFuelKey = k;
                    mixedFuelAmt = amt;
                } else if (RICH_NAQUADAH_FUEL_ID.equals(regName)) {
                    richNaqKey = k;
                    richNaqAmt = amt;
                } else if (RICH_URANIUM_FUEL_ID.equals(regName)) {
                    richUraKey = k;
                    richUraAmt = amt;
                }
            }

            final FluidTank finalWaterTank = waterTank;
            final AEKey finalWaterKey = waterKey;

            // Mode A: 1,000 mB Water + 100 mB Naquadah Uranium Fuel -> Polonium-Containing Steam (or Steam + Polonium)
            if (mixedFuelKey != null && mixedFuelAmt >= 100L) {
                int maxBatch = (int) Math.min(maxParallel, Math.min(waterAvail / 1000L, mixedFuelAmt / 100L));
                final AEKey finalFuelKey = mixedFuelKey;
                for (int b = maxBatch; b >= 1; b--) {
                    List<GenericStack> scaledOuts = scaleGenericStacks(baseOutputs, b);
                    if (sink.canFit(List.of(), List.of(), scaledOuts)) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(
                                50000.0,
                                40,
                                finalBatch,
                                () -> {
                                    drainWater(finalWaterTank, finalWaterKey, keyIn, 1000L * finalBatch);
                                    int fSlot = keyIn.findSlot(finalFuelKey);
                                    if (fSlot >= 0) {
                                        keyIn.extract(fSlot, finalFuelKey, 100L * finalBatch, Actionable.MODULATE);
                                    }
                                    sink.deliver(List.of(), List.of(), scaleGenericStacks(baseOutputs, finalBatch));
                                }
                        ));
                    }
                }
            }

            // Mode B: 1,000 mB Water + 50 mB Rich Naquadah Fuel + 50 mB Rich Uranium Fuel -> Polonium-Containing Steam (or Steam + Polonium)
            if (richNaqKey != null && richUraKey != null && richNaqAmt >= 50L && richUraAmt >= 50L) {
                int maxBatch = (int) Math.min(maxParallel,
                        Math.min(waterAvail / 1000L, Math.min(richNaqAmt / 50L, richUraAmt / 50L)));
                final AEKey finalNaqKey = richNaqKey;
                final AEKey finalUraKey = richUraKey;
                for (int b = maxBatch; b >= 1; b--) {
                    List<GenericStack> scaledOuts = scaleGenericStacks(baseOutputs, b);
                    if (sink.canFit(List.of(), List.of(), scaledOuts)) {
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(
                                50000.0,
                                40,
                                finalBatch,
                                () -> {
                                    drainWater(finalWaterTank, finalWaterKey, keyIn, 1000L * finalBatch);
                                    int nSlot = keyIn.findSlot(finalNaqKey);
                                    if (nSlot >= 0) {
                                        keyIn.extract(nSlot, finalNaqKey, 50L * finalBatch, Actionable.MODULATE);
                                    }
                                    int uSlot = keyIn.findSlot(finalUraKey);
                                    if (uSlot >= 0) {
                                        keyIn.extract(uSlot, finalUraKey, 50L * finalBatch, Actionable.MODULATE);
                                    }
                                    sink.deliver(List.of(), List.of(), scaleGenericStacks(baseOutputs, finalBatch));
                                }
                        ));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return Optional.empty();
    }

    private static void drainWater(FluidTank tank, AEKey waterKey, DistinctGenericKeyInv keyIn, long amount) {
        if (tank != null) {
            tank.drain((int) Math.min(Integer.MAX_VALUE, amount), IFluidHandler.FluidAction.EXECUTE);
        } else if (waterKey != null && keyIn != null) {
            int slot = keyIn.findSlot(waterKey);
            if (slot >= 0) {
                keyIn.extract(slot, waterKey, amount, Actionable.MODULATE);
            }
        }
    }

    public static List<SakuraJeiRecipe> collectJeiRecipes() {
        List<SakuraJeiRecipe> out = new ArrayList<>();

        // 1. Advanced Electric Pump (Sakura Phasor): Filter (Heavy Water) + Ionic Membrane (Rich Naquadah / Rich Uranium Fuel)
        Ingredient pumpFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.MEK_EXTRAS_ADVANCED_PUMP);
        for (PumpConversion conv : getAdvancedPumpConversions()) {
            out.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_PHASOR,
                    SakuraMachineMode.FLUID_TO_SOLID,
                    pumpFn,
                    Optional.empty(),
                    List.of(),
                    Optional.of(SizedFluidIngredient.of(conv.inputFluid(), conv.amount())),
                    List.of(),
                    Optional.of(new FluidStack(conv.outputFluid(), conv.amount())),
                    conv.energyAe(),
                    conv.durationTicks(),
                    null,
                    null
            ).withRecipeId(ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID,
                    "mekanism_extras/advanced_electric_pump_" + conv.idSuffix())));
        }

        // 2. Naquadah Reactor (Sakura Dreamweaver)
        Object chemOut1 = createChemicalStack(POLONIUM_STEAM_ID, 1000L);
        Object chemOut2 = null;
        if (chemOut1 == null) {
            chemOut1 = createChemicalStack(MEK_STEAM_ID, 1000L);
            chemOut2 = createChemicalStack(MEK_POLONIUM_ID, 10L);
        }
        if (chemOut1 != null) {
            Ingredient reactorFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.MEK_EXTRAS_NAQUADAH_REACTOR);
            Object mixedFuel = createChemicalStack(NAQUADAH_URANIUM_FUEL_ID, 100L);
            if (mixedFuel != null) {
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        reactorFn,
                        Optional.empty(),
                        List.of(),
                        Optional.of(SizedFluidIngredient.of(Fluids.WATER, 1000)),
                        List.of(),
                        Optional.empty(),
                        50000.0,
                        40,
                        mixedFuel,
                        chemOut1,
                        null,
                        null,
                        List.of(),
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mekanism_extras/naquadah_reactor_mixed"),
                        null,
                        chemOut2
                ));
            }
            Object richNaq = createChemicalStack(RICH_NAQUADAH_FUEL_ID, 50L);
            Object richUra = createChemicalStack(RICH_URANIUM_FUEL_ID, 50L);
            if (richNaq != null && richUra != null) {
                out.add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_DREAMWEAVER,
                        SakuraMachineMode.DREAMWEAVING,
                        reactorFn,
                        Optional.empty(),
                        List.of(),
                        Optional.of(SizedFluidIngredient.of(Fluids.WATER, 1000)),
                        List.of(),
                        Optional.empty(),
                        50000.0,
                        40,
                        richNaq,
                        chemOut1,
                        null,
                        null,
                        List.of(),
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mekanism_extras/naquadah_reactor_rich"),
                        richUra,
                        chemOut2
                ));
            }
        }
        return out;
    }

    private static List<GenericStack> scaleGenericStacks(List<GenericStack> base, int batch) {
        List<GenericStack> scaled = new ArrayList<>(base.size());
        for (GenericStack gs : base) {
            scaled.add(new GenericStack(gs.what(), gs.amount() * batch));
        }
        return scaled;
    }

    private static Object createChemicalStack(ResourceLocation chemId, long amount) {
        try {
            Class<?> mekApiClass = Class.forName("mekanism.api.MekanismAPI");
            Class<?> chemStackClass = Class.forName("mekanism.api.chemical.ChemicalStack");
            Object chemRegistry = mekApiClass.getField("CHEMICAL_REGISTRY").get(null);
            Method getHolder = chemRegistry.getClass().getMethod("getHolder", ResourceLocation.class);
            Optional<?> holderOpt = (Optional<?>) getHolder.invoke(chemRegistry, chemId);
            if (holderOpt.isEmpty()) {
                return null;
            }
            return chemStackClass.getConstructor(Holder.class, long.class).newInstance(holderOpt.get(), amount);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
