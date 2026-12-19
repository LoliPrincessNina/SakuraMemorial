package com.loliprincessnina.sakuramemorial.compat.external;

import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import com.loliprincessnina.sakuramemorial.recipe.VanillaPackingRecipeHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Isolated soft-dependency adapter for AllTheOres ({@code alltheores}):
 * 1. Sakura Synthesizer: Plate Mold (1 -> 1), Rod Mold (1 -> 2), Gear Mold (4 -> 1)
 *    for every material in {@code alltheores} that defines {@code _plate}, {@code _rod}, or {@code _gear}.
 * 2. Sakura Phasor: Molten fluid casting (Nugget / Ingot / Gem / Block molds) and solid melting
 *    (Melting Module) for every {@code alltheores} molten fluid, plus 2x raw ore / raw block melting.
 *
 * Standard molten fluid ratio (1 Block = 9 Ingots = 81 Nuggets):
 * - Nugget: 10 mB
 * - Ingot / Gem: 90 mB
 * - Storage Block: 810 mB
 * - Raw Material (2x): 180 mB
 * - Raw Storage Block (18x): 1,620 mB
 */
public final class AllTheOresRecipeCompat {

    public static final int FLUID_PER_NUGGET = 10;
    public static final int FLUID_PER_COIN = 30;
    public static final int FLUID_PER_ROD = 45;
    public static final int FLUID_PER_DUST = 90;
    public static final int FLUID_PER_INGOT = 90;
    public static final int FLUID_PER_GEM = 90;
    public static final int FLUID_PER_PLATE = 90;
    public static final int FLUID_PER_GEAR = 360;
    public static final int FLUID_PER_BLOCK = 810;
    public static final int FLUID_PER_RAW = FLUID_PER_INGOT * 2;
    public static final int FLUID_PER_RAW_BLOCK = FLUID_PER_BLOCK * 2;

    private static final double SYNTH_ENERGY = 800.0;
    private static final int SYNTH_TIME = 60;
    private static final double PHASOR_ENERGY = 1000.0;
    private static final int PHASOR_TIME = 60;

    private static volatile List<SynthMoldEntry> cachedSynthesizerEntries = null;
    private static volatile List<CastingEntry> cachedCastingEntries = null;
    private static volatile List<MeltingEntry> cachedMeltingEntries = null;

    private AllTheOresRecipeCompat() {
    }

    /**
     * Returns true once Minecraft/NeoForge has bound item tags to {@link BuiltInRegistries#ITEM}.
     */
    public static boolean areItemTagsReady() {
        return BuiltInRegistries.ITEM.getTagNames().findAny().isPresent();
    }

    /**
     * Clears old caches and immediately re-scans all wildcard Tag-driven recipes
     * when {@code TagsUpdatedEvent} fires or before JEI recipe registration.
     */
    public static void invalidateAndRefresh() {
        cachedSynthesizerEntries = null;
        cachedCastingEntries = null;
        cachedMeltingEntries = null;
        if (areItemTagsReady()) {
            cachedSynthesizerEntries = List.copyOf(scanSynthesizerEntries());
            cachedCastingEntries = List.copyOf(scanCastingEntries());
            cachedMeltingEntries = List.copyOf(scanMeltingEntries());
        }
    }

    private static List<SynthMoldEntry> getSynthesizerEntries() {
        List<SynthMoldEntry> cached = cachedSynthesizerEntries;
        if (cached != null) {
            return cached;
        }
        if (!areItemTagsReady()) {
            return List.of();
        }
        List<SynthMoldEntry> scanned = List.copyOf(scanSynthesizerEntries());
        cachedSynthesizerEntries = scanned;
        return scanned;
    }

    private static List<CastingEntry> getCastingEntries() {
        List<CastingEntry> cached = cachedCastingEntries;
        if (cached != null) {
            return cached;
        }
        if (!areItemTagsReady()) {
            return List.of();
        }
        List<CastingEntry> scanned = List.copyOf(scanCastingEntries());
        cachedCastingEntries = scanned;
        return scanned;
    }

    private static List<MeltingEntry> getMeltingEntries() {
        List<MeltingEntry> cached = cachedMeltingEntries;
        if (cached != null) {
            return cached;
        }
        if (!areItemTagsReady()) {
            return List.of();
        }
        List<MeltingEntry> scanned = List.copyOf(scanMeltingEntries());
        cachedMeltingEntries = scanned;
        return scanned;
    }

    // ==================== 1. Sakura Synthesizer: Plate / Rod / Gear ====================

    private record SynthMoldEntry(
            ResourceLocation moldGroup,
            Ingredient input,
            int inputCount,
            ItemStack output
    ) {
    }

    public static Optional<MachineDynamicMatch> matchSynthesizer(
            ItemStack functionStack,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        ResourceLocation fnGroup = ModuleRecipeGroups.getRecipeGroup(functionStack);
        if (fnGroup == null) {
            return Optional.empty();
        }
        if (!ModuleRecipeGroups.PLATE_MOLD.equals(fnGroup)
                && !ModuleRecipeGroups.ROD_MOLD.equals(fnGroup)
                && !ModuleRecipeGroups.GEAR_MOLD.equals(fnGroup)) {
            return Optional.empty();
        }

        for (SynthMoldEntry entry : getSynthesizerEntries()) {
            if (!entry.moldGroup().equals(fnGroup)) {
                continue;
            }
            int[] consumed = MachineDynamicMatch.matchIngredients(
                    inputItems, List.of(entry.input()), List.of(entry.inputCount()));
            if (consumed == null) {
                continue;
            }
            int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(entry.output()), b);
                if (sink.canFit(scaled, Optional.empty())) {
                    final int finalBatch = b;
                    final ItemStack outCopy = entry.output().copy();
                    return Optional.of(new MachineDynamicMatch(
                            SYNTH_ENERGY,
                            SYNTH_TIME,
                            finalBatch,
                            () -> {
                                MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectSynthesizerJeiRecipes(List<SakuraJeiRecipe> existingSynthesizerRecipes) {
        Set<String> existingKeys = new HashSet<>();
        for (SakuraJeiRecipe existing : existingSynthesizerRecipes) {
            ResourceLocation moldId = firstFunctionId(existing.functionItem());
            Item out = existing.itemOutputs().isEmpty() ? Items.AIR : existing.itemOutputs().getFirst().getItem();
            if (moldId != null && out != Items.AIR) {
                existingKeys.add(moldId + "->" + BuiltInRegistries.ITEM.getKey(out));
            }
        }

        List<SakuraJeiRecipe> results = new ArrayList<>();
        for (SynthMoldEntry entry : getSynthesizerEntries()) {
            String key = entry.moldGroup() + "->" + BuiltInRegistries.ITEM.getKey(entry.output().getItem());
            if (!existingKeys.add(key)) {
                continue;
            }
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_SYNTHESIZER,
                    SakuraMachineMode.INSCRIBE,
                    ModuleRecipeGroups.ingredientOf(entry.moldGroup()),
                    Optional.empty(),
                    List.of(new SizedIngredient(entry.input(), entry.inputCount())),
                    Optional.empty(),
                    List.of(entry.output().copy()),
                    Optional.empty(),
                    SYNTH_ENERGY,
                    SYNTH_TIME,
                    null,
                    null
            ));
        }
        return results;
    }

    private static List<SynthMoldEntry> scanSynthesizerEntries() {
        List<SynthMoldEntry> entries = new ArrayList<>();
        List<Map.Entry<ResourceLocation, Item>> atoItems = new ArrayList<>();
        for (var e : BuiltInRegistries.ITEM.entrySet()) {
            ResourceLocation id = e.getKey().location();
            if ("alltheores".equals(id.getNamespace())) {
                atoItems.add(Map.entry(id, e.getValue()));
            }
        }
        atoItems.sort(Comparator.comparing(e -> e.getKey().getPath()));

        for (var e : atoItems) {
            String path = e.getKey().getPath();
            Item outItem = e.getValue();
            if (outItem == Items.AIR) {
                continue;
            }

            if (path.endsWith("_plate")) {
                String mat = path.substring(0, path.length() - "_plate".length());
                Ingredient in = resolvePrimaryMaterialIngredient(mat);
                if (!in.isEmpty()) {
                    entries.add(new SynthMoldEntry(ModuleRecipeGroups.PLATE_MOLD, in, 1, new ItemStack(outItem, 1)));
                }
            } else if (path.endsWith("_rod")) {
                String mat = path.substring(0, path.length() - "_rod".length());
                Ingredient in = resolvePrimaryMaterialIngredient(mat);
                if (!in.isEmpty()) {
                    entries.add(new SynthMoldEntry(ModuleRecipeGroups.ROD_MOLD, in, 1, new ItemStack(outItem, 2)));
                }
            } else if (path.endsWith("_gear")) {
                String mat = path.substring(0, path.length() - "_gear".length());
                Ingredient in = resolvePrimaryMaterialIngredient(mat);
                if (!in.isEmpty()) {
                    entries.add(new SynthMoldEntry(ModuleRecipeGroups.GEAR_MOLD, in, 4, new ItemStack(outItem, 1)));
                }
            }
        }
        return entries;
    }

    // ==================== 2. Sakura Phasor: Molten Fluid Casting & Melting ====================

    private record CastingEntry(
            ResourceLocation moldGroup,
            Fluid fluid,
            int fluidAmount,
            ItemStack output
    ) {
    }

    private record MeltingEntry(
            Ingredient input,
            Fluid fluid,
            int fluidAmount
    ) {
    }

    public static Optional<MachineDynamicMatch> matchPhasorCasting(
            ItemStack functionStack,
            FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        ResourceLocation fnGroup = ModuleRecipeGroups.getRecipeGroup(functionStack);
        if (fnGroup == null || inputFluidTank.isEmpty()) {
            return Optional.empty();
        }
        if (!ModuleRecipeGroups.NUGGET_MOLD.equals(fnGroup)
                && !ModuleRecipeGroups.INGOT_MOLD.equals(fnGroup)
                && !ModuleRecipeGroups.GEM_MOLD.equals(fnGroup)
                && !ModuleRecipeGroups.BLOCK_MOLD.equals(fnGroup)
                && !ModuleRecipeGroups.COIN_MOLD.equals(fnGroup)) {
            return Optional.empty();
        }

        FluidStack tankFluid = inputFluidTank.getFluid();
        for (CastingEntry entry : getCastingEntries()) {
            if (!entry.moldGroup().equals(fnGroup) || tankFluid.getFluid() != entry.fluid()) {
                continue;
            }
            if (tankFluid.getAmount() < entry.fluidAmount()) {
                continue;
            }
            int maxBatch = Math.min(maxParallel, tankFluid.getAmount() / entry.fluidAmount());
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(entry.output()), b);
                if (sink.canFit(scaled, Optional.empty())) {
                    final int finalBatch = b;
                    final int drainAmt = entry.fluidAmount() * finalBatch;
                    final ItemStack outCopy = entry.output().copy();
                    return Optional.of(new MachineDynamicMatch(
                            PHASOR_ENERGY,
                            PHASOR_TIME,
                            finalBatch,
                            () -> {
                                inputFluidTank.drain(drainAmt, IFluidHandler.FluidAction.EXECUTE);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    public static Optional<MachineDynamicMatch> matchPhasorMelting(
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        for (MeltingEntry entry : getMeltingEntries()) {
            int[] consumed = MachineDynamicMatch.matchIngredients(inputItems, List.of(entry.input()), List.of(1));
            if (consumed == null) {
                continue;
            }
            int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
            for (int b = maxBatch; b >= 1; b--) {
                FluidStack outFluid = new FluidStack(entry.fluid(), entry.fluidAmount() * b);
                if (sink.canFit(List.of(), Optional.of(outFluid))) {
                    final int finalBatch = b;
                    final FluidStack deliveredFluid = outFluid.copy();
                    return Optional.of(new MachineDynamicMatch(
                            PHASOR_ENERGY,
                            PHASOR_TIME,
                            finalBatch,
                            () -> {
                                MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                sink.deliver(List.of(), Optional.of(deliveredFluid));
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectPhasorJeiRecipes() {
        List<SakuraJeiRecipe> results = new ArrayList<>();

        // Casting recipes (Fluid -> Solid with Nugget / Ingot / Gem / Block molds)
        for (CastingEntry entry : getCastingEntries()) {
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_PHASOR,
                    SakuraMachineMode.FLUID_TO_SOLID,
                    ModuleRecipeGroups.ingredientOf(entry.moldGroup()),
                    Optional.empty(),
                    List.of(),
                    Optional.of(SizedFluidIngredient.of(entry.fluid(), entry.fluidAmount())),
                    List.of(entry.output().copy()),
                    Optional.empty(),
                    PHASOR_ENERGY,
                    PHASOR_TIME,
                    null,
                    null
            ));
        }

        // Melting recipes (Solid -> Fluid with Melting Module, including 2x Raw Ore & Raw Block)
        Ingredient meltingMod = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.MELTING);
        for (MeltingEntry entry : getMeltingEntries()) {
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_PHASOR,
                    SakuraMachineMode.SOLID_TO_FLUID,
                    meltingMod,
                    Optional.empty(),
                    List.of(new SizedIngredient(entry.input(), 1)),
                    Optional.empty(),
                    List.of(),
                    Optional.of(new FluidStack(entry.fluid(), entry.fluidAmount())),
                    PHASOR_ENERGY,
                    PHASOR_TIME,
                    null,
                    null
            ));
        }
        return results;
    }

    private static Map<String, Fluid> scanMoltenFluids() {
        List<Map.Entry<String, Fluid>> found = new ArrayList<>();
        for (var e : BuiltInRegistries.FLUID.entrySet()) {
            ResourceLocation id = e.getKey().location();
            if (!"alltheores".equals(id.getNamespace())) {
                continue;
            }
            Fluid fluid = e.getValue();
            if (fluid == Fluids.EMPTY || !fluid.isSource(fluid.defaultFluidState())) {
                continue;
            }
            String path = id.getPath();
            if (path.startsWith("flowing_") || path.endsWith("_flowing")) {
                continue;
            }
            String mat = null;
            if (path.startsWith("molten_")) {
                mat = path.substring("molten_".length());
            } else if (path.endsWith("_molten")) {
                mat = path.substring(0, path.length() - "_molten".length());
            }
            if (mat != null && !mat.isEmpty()) {
                found.add(Map.entry(mat, fluid));
            }
        }
        found.sort(Map.Entry.comparingByKey());
        Map<String, Fluid> map = new LinkedHashMap<>();
        for (var e : found) {
            map.putIfAbsent(e.getKey(), e.getValue());
        }
        return map;
    }

    private static List<CastingEntry> scanCastingEntries() {
        List<CastingEntry> entries = new ArrayList<>();
        for (var e : scanMoltenFluids().entrySet()) {
            String mat = e.getKey();
            Fluid fluid = e.getValue();

            // Nugget Mold
            Ingredient nuggetIng = resolveTagOrDirect("c:nuggets/" + mat,
                    "alltheores:" + mat + "_nugget", "minecraft:" + mat + "_nugget");
            ItemStack nuggetOut = VanillaPackingRecipeHelper.pickRepresentativeItem(nuggetIng, 1);
            if (!nuggetOut.isEmpty()) {
                entries.add(new CastingEntry(ModuleRecipeGroups.NUGGET_MOLD, fluid, FLUID_PER_NUGGET, nuggetOut));
            }

            // Ingot Mold
            Ingredient ingotIng = resolveTagOrDirect("c:ingots/" + mat,
                    "alltheores:" + mat + "_ingot", "minecraft:" + mat + "_ingot");
            ItemStack ingotOut = VanillaPackingRecipeHelper.pickRepresentativeItem(ingotIng, 1);
            if (!ingotOut.isEmpty()) {
                entries.add(new CastingEntry(ModuleRecipeGroups.INGOT_MOLD, fluid, FLUID_PER_INGOT, ingotOut));
            }

            // Gem / Crystal Mold
            Ingredient gemIng = resolveTagOrDirect("c:gems/" + mat,
                    "alltheores:" + mat, "minecraft:" + mat);
            ItemStack gemOut = VanillaPackingRecipeHelper.pickRepresentativeItem(gemIng, 1);
            if (!gemOut.isEmpty()) {
                entries.add(new CastingEntry(ModuleRecipeGroups.GEM_MOLD, fluid, FLUID_PER_GEM, gemOut));
            }

            // Storage Block Mold
            Ingredient blockIng = resolveTagOrDirect("c:storage_blocks/" + mat,
                    "alltheores:" + mat + "_block", "minecraft:" + mat + "_block");
            ItemStack blockOut = VanillaPackingRecipeHelper.pickRepresentativeItem(blockIng, 1);
            if (!blockOut.isEmpty()) {
                entries.add(new CastingEntry(ModuleRecipeGroups.BLOCK_MOLD, fluid, FLUID_PER_BLOCK, blockOut));
            }

            // Coin Mold (3 nuggets = 30 mB -> 1 coin)
            Ingredient coinIng = resolveTagOrDirect("c:coins/" + mat);
            ItemStack coinOut = VanillaPackingRecipeHelper.pickRepresentativeItem(coinIng, 1);
            if (!coinOut.isEmpty()) {
                entries.add(new CastingEntry(ModuleRecipeGroups.COIN_MOLD, fluid, FLUID_PER_COIN, coinOut));
            }
        }
        return entries;
    }

    private static List<MeltingEntry> scanMeltingEntries() {
        List<MeltingEntry> entries = new ArrayList<>();
        for (var e : scanMoltenFluids().entrySet()) {
            String mat = e.getKey();
            Fluid fluid = e.getValue();

            // 1. Nugget -> 10 mB (1/9 ingot)
            Ingredient nuggetIng = resolveTagOrDirect("c:nuggets/" + mat,
                    "alltheores:" + mat + "_nugget", "minecraft:" + mat + "_nugget");
            if (!nuggetIng.isEmpty()) {
                entries.add(new MeltingEntry(nuggetIng, fluid, FLUID_PER_NUGGET));
            }

            // 2. Coin -> 30 mB (3 nuggets = 1/3 ingot)
            Ingredient coinIng = resolveTagOrDirect("c:coins/" + mat);
            if (!coinIng.isEmpty()) {
                entries.add(new MeltingEntry(coinIng, fluid, FLUID_PER_COIN));
            }

            // 3. Rod -> 45 mB (1/2 ingot)
            Ingredient rodIng = resolveTagOrDirect("c:rods/" + mat, "alltheores:" + mat + "_rod");
            if (!rodIng.isEmpty()) {
                entries.add(new MeltingEntry(rodIng, fluid, FLUID_PER_ROD));
            }

            // 4. Dust -> 90 mB (1 ingot)
            Ingredient dustIng = resolveTagOrDirect("c:dusts/" + mat, "alltheores:" + mat + "_dust");
            if (!dustIng.isEmpty()) {
                entries.add(new MeltingEntry(dustIng, fluid, FLUID_PER_DUST));
            }

            // 5. Ingot -> 90 mB (1 ingot)
            Ingredient ingotIng = resolveTagOrDirect("c:ingots/" + mat,
                    "alltheores:" + mat + "_ingot", "minecraft:" + mat + "_ingot");
            if (!ingotIng.isEmpty()) {
                entries.add(new MeltingEntry(ingotIng, fluid, FLUID_PER_INGOT));
            }

            // 6. Gem / Crystal -> 90 mB (1 ingot)
            Ingredient gemIng = resolveTagOrDirect("c:gems/" + mat,
                    "alltheores:" + mat, "minecraft:" + mat);
            if (!gemIng.isEmpty()) {
                entries.add(new MeltingEntry(gemIng, fluid, FLUID_PER_GEM));
            }

            // 7. Plate -> 90 mB (1 ingot)
            Ingredient plateIng = resolveTagOrDirect("c:plates/" + mat, "alltheores:" + mat + "_plate");
            if (!plateIng.isEmpty()) {
                entries.add(new MeltingEntry(plateIng, fluid, FLUID_PER_PLATE));
            }

            // 8. Gear -> 360 mB (4 ingots)
            Ingredient gearIng = resolveTagOrDirect("c:gears/" + mat, "alltheores:" + mat + "_gear");
            if (!gearIng.isEmpty()) {
                entries.add(new MeltingEntry(gearIng, fluid, FLUID_PER_GEAR));
            }

            // 9. Storage Block -> 810 mB (9 ingots)
            Ingredient blockIng = resolveTagOrDirect("c:storage_blocks/" + mat,
                    "alltheores:" + mat + "_block", "minecraft:" + mat + "_block");
            if (!blockIng.isEmpty()) {
                entries.add(new MeltingEntry(blockIng, fluid, FLUID_PER_BLOCK));
            }

            // 10. Raw Material (2x) -> 180 mB
            Ingredient rawIng = resolveTagOrDirect("c:raw_materials/" + mat,
                    "alltheores:raw_" + mat, "minecraft:raw_" + mat);
            if (!rawIng.isEmpty()) {
                entries.add(new MeltingEntry(rawIng, fluid, FLUID_PER_RAW));
            }

            // 11. Raw Storage Block (18x) -> 1,620 mB
            Ingredient rawBlockIng = resolveTagOrDirect("c:storage_blocks/raw_" + mat,
                    "alltheores:raw_" + mat + "_block", "minecraft:raw_" + mat + "_block");
            if (!rawBlockIng.isEmpty()) {
                entries.add(new MeltingEntry(rawBlockIng, fluid, FLUID_PER_RAW_BLOCK));
            }
        }
        return entries;
    }

    // ==================== Helpers ====================

    private static Ingredient resolvePrimaryMaterialIngredient(String material) {
        Ingredient ingot = resolveTagOrDirect("c:ingots/" + material,
                "alltheores:" + material + "_ingot", "minecraft:" + material + "_ingot");
        if (!ingot.isEmpty()) {
            return ingot;
        }
        return resolveTagOrDirect("c:gems/" + material,
                "alltheores:" + material, "minecraft:" + material);
    }

    private static Ingredient resolveTagOrDirect(String tagId, String... fallbackItemIds) {
        TagKey<Item> tagKey = TagKey.create(Registries.ITEM, ResourceLocation.parse(tagId));
        var holderSet = BuiltInRegistries.ITEM.getTag(tagKey);
        if (holderSet.isPresent() && holderSet.get().size() > 0) {
            return Ingredient.of(tagKey);
        }
        for (String itemId : fallbackItemIds) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemId));
            if (item != Items.AIR) {
                return Ingredient.of(item);
            }
        }
        return Ingredient.EMPTY;
    }

    private static ResourceLocation firstFunctionId(Ingredient ing) {
        ItemStack[] items = ing.getItems();
        if (items.length == 0 || items[0].isEmpty()) {
            return null;
        }
        ResourceLocation group = ModuleRecipeGroups.getRecipeGroup(items[0]);
        return group != null ? group : BuiltInRegistries.ITEM.getKey(items[0].getItem());
    }
}
