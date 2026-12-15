package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.fluid.ModFluids;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

import java.util.concurrent.CompletableFuture;

import static com.loliprincessnina.sakuramemorial.datagen.ModRecipeHelper.*;

public class ModRecipeProvider extends RecipeProvider {

    public static final ModLoadedCondition MEK_LOADED = new ModLoadedCondition("mekanism");
    public static final ModLoadedCondition MEKMM_LOADED = new ModLoadedCondition("mekmm");

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        buildModSpecificRecipes(output);
        buildStage1CraftingRecipes(output);
        buildMachineRecipes(output);
    }

    private static ResourceLocation machineRecipeId(String path) {
        return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "machine/" + path);
    }

    private void buildMachineRecipes(RecipeOutput output) {
        final int TICKS = 150;
        final double AE = 2000.0;

        // ====== 1. Sakura Phasor (繁櫻嬗變儀) ======
        // Solid -> Liquid
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.SOLID_TO_FLUID)
                .input(Items.ICE, 1)
                .fluidOutput(Fluids.WATER, 1000)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/water_from_ice"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.SOLID_TO_FLUID)
                .input(Items.PACKED_ICE, 1)
                .fluidOutput(Fluids.WATER, 9000)
                .energy(2000.0).time(80)
                .save(output, machineRecipeId("phasor/water_from_packed_ice"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.SOLID_TO_FLUID)
                .input(Items.BLUE_ICE, 1)
                .fluidOutput(Fluids.WATER, 81000)
                .energy(4000.0).time(120)
                .save(output, machineRecipeId("phasor/water_from_blue_ice"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.SOLID_TO_FLUID)
                .input(Items.SNOW_BLOCK, 1)
                .fluidOutput(Fluids.WATER, 1000)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/water_from_snow_block"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.SOLID_TO_FLUID)
                .input(Items.SNOWBALL, 1)
                .fluidOutput(Fluids.WATER, 250)
                .energy(400.0).time(40)
                .save(output, machineRecipeId("phasor/water_from_snowball"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.SOLID_TO_FLUID)
                .input(Tags.Items.COBBLESTONES, 4)
                .fluidOutput(Fluids.LAVA, 1000)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("phasor/lava_from_cobblestone"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.SOLID_TO_FLUID)
                .input(Items.OBSIDIAN, 1)
                .fluidOutput(Fluids.LAVA, 1000)
                .energy(AE).time(120)
                .save(output, machineRecipeId("phasor/lava_from_obsidian"));

        // Liquid -> Solid
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.FLUID_TO_SOLID)
                .fluidInput(Fluids.WATER, 250)
                .output(Items.SNOWBALL, 1)
                .energy(400.0).time(40)
                .save(output, machineRecipeId("phasor/snowball_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.FLUID_TO_SOLID)
                .fluidInput(Fluids.WATER, 1000)
                .output(Items.SNOW_BLOCK, 1)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/snow_block_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.FLUID_TO_SOLID)
                .fluidInput(Fluids.WATER, 1000)
                .output(Items.ICE, 1)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/ice_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.FLUID_TO_SOLID)
                .fluidInput(Fluids.LAVA, 1000)
                .output(Items.OBSIDIAN, 1)
                .energy(AE).time(120)
                .save(output, machineRecipeId("phasor/obsidian_from_lava"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.FLUID_TO_SOLID)
                .fluidInput(Fluids.WATER, 250)
                .input(ModTags.Items.DUSTS_SAKURA_CRYSTAL, 1)
                .output(ModItems.SAKURA_CRYSTAL.get(), 1)
                .energy(1200.0).time(80)
                .save(output, machineRecipeId("phasor/sakura_crystal_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.FLUID_TO_SOLID)
                .fluidInput(Fluids.WATER, 250)
                .input(ModTags.Items.DUSTS_SAKURA_PEARL, 1)
                .output(ModItems.SAKURA_PEARL.get(), 1)
                .energy(1200.0).time(80)
                .save(output, machineRecipeId("phasor/sakura_pearl_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.FLUID_TO_SOLID)
                .fluidInput(Fluids.LAVA, 250)
                .input(ModTags.Items.DUSTS_SAKURA, 1)
                .output(ModItems.SAKURA_INGOT.get(), 1)
                .energy(1600.0).time(100)
                .save(output, machineRecipeId("phasor/sakura_ingot_from_lava"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.FLUID_TO_SOLID)
                .fluidInput(Fluids.LAVA, 250)
                .input(ModTags.Items.DUSTS_ASTRAL, 1)
                .output(ModItems.ASTRAL_INGOT.get(), 1)
                .energy(AE).time(120)
                .save(output, machineRecipeId("phasor/astral_ingot_from_lava"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.FLUID_TO_SOLID)
                .fluidInput(Fluids.LAVA, 250)
                .input(ModTags.Items.DUSTS_SAKURA_MEMORIAL, 1)
                .output(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1)
                .energy(3000.0).time(140)
                .save(output, machineRecipeId("phasor/sakura_memorial_alloy_from_lava"));

        // Magma & Slime bidirectional melting (Melting Module) <-> casting (Ball Mold / Block Mold)
        addPhasorFluidPair(output, "magma_cream", Items.MAGMA_CREAM, ModFluids.MAGMA.source().get(), 250, ModItems.BALL_MOLD.get());
        addPhasorFluidPair(output, "magma_block", Items.MAGMA_BLOCK, ModFluids.MAGMA.source().get(), 1000, ModItems.BLOCK_MOLD.get());
        addPhasorFluidPair(output, "slime_ball", Items.SLIME_BALL, ModFluids.SLIME.source().get(), 250, ModItems.BALL_MOLD.get());
        addPhasorFluidPair(output, "slime_block", Items.SLIME_BLOCK, ModFluids.SLIME.source().get(), 2250, ModItems.BLOCK_MOLD.get());

        // Mod's 3 Molten Fluids (90 mB/ingot: 10 mB nugget, 30 mB coin, 90 mB ingot/dust/crystal, 810 mB block)
        // 1) Molten Sakura
        addPhasorFluidPair(output, "sakura_nugget", ModItems.SAKURA_NUGGET.get(), ModFluids.MOLTEN_SAKURA.source().get(), 10, ModItems.NUGGET_MOLD.get());
        addPhasorFluidPair(output, "sakura_ingot", ModItems.SAKURA_INGOT.get(), ModFluids.MOLTEN_SAKURA.source().get(), 90, ModItems.INGOT_MOLD.get());
        addPhasorFluidPair(output, "sakura_crystal", ModItems.SAKURA_CRYSTAL.get(), ModFluids.MOLTEN_SAKURA.source().get(), 90, ModItems.GEM_MOLD.get());
        addPhasorFluidPair(output, "sakura_block", ModBlocks.SAKURA_BLOCK.get(), ModFluids.MOLTEN_SAKURA.source().get(), 810, ModItems.BLOCK_MOLD.get());
        addPhasorMeltOnly(output, "sakura_dust", ModItems.SAKURA_DUST.get(), ModFluids.MOLTEN_SAKURA.source().get(), 90);
        addPhasorMeltOnly(output, "sakura_crystal_dust", ModItems.SAKURA_CRYSTAL_DUST.get(), ModFluids.MOLTEN_SAKURA.source().get(), 90);
        addPhasorMeltOnly(output, "sakura_crystal_block", ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModFluids.MOLTEN_SAKURA.source().get(), 810);

        // 2) Molten Astral
        addPhasorFluidPair(output, "astral_nugget", ModItems.ASTRAL_NUGGET.get(), ModFluids.MOLTEN_ASTRAL.source().get(), 10, ModItems.NUGGET_MOLD.get());
        addPhasorFluidPair(output, "astral_ingot", ModItems.ASTRAL_INGOT.get(), ModFluids.MOLTEN_ASTRAL.source().get(), 90, ModItems.INGOT_MOLD.get());
        addPhasorFluidPair(output, "astral_block", ModBlocks.ASTRAL_BLOCK.get(), ModFluids.MOLTEN_ASTRAL.source().get(), 810, ModItems.BLOCK_MOLD.get());
        addPhasorMeltOnly(output, "astral_dust", ModItems.ASTRAL_DUST.get(), ModFluids.MOLTEN_ASTRAL.source().get(), 90);

        // 3) Molten Sakura Memorial
        addPhasorFluidPair(output, "sakura_memorial_nugget", ModItems.SAKURA_MEMORIAL_NUGGET.get(), ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 10, ModItems.NUGGET_MOLD.get());
        addPhasorFluidPair(output, "sakura_memorial_coin", ModItems.SAKURA_MEMORIAL_COIN.get(), ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 30, ModItems.COIN_MOLD.get());
        addPhasorFluidPair(output, "sakura_memorial_alloy", ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 90, ModItems.INGOT_MOLD.get());
        addPhasorFluidPair(output, "sakura_memorial_block", ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 810, ModItems.BLOCK_MOLD.get());
        addPhasorMeltOnly(output, "sakura_memorial_dust", ModItems.SAKURA_MEMORIAL_DUST.get(), ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 90);

        // ====== 2. Sakura Calciner (繁櫻鍛冶儀) ======
        // No custom recipes: Calciner strictly executes vanilla Smelting / Blasting / Smoking / Campfire recipes (10 AE/tick)

        // ====== 3. Sakura Germinator (繁櫻培育儀) ======
        // Budding crystals are dynamically driven by Crystal Modules; planting module adapts all vanilla saplings, seeds & flowers
        addGerminatorPlantingRecipes(output, AE, TICKS);

        // ====== 4. Sakura Collapsor (繁櫻坍縮儀) ======
        // Strictly runs its 3 fixed recipes in code (Matter Ball / Singularity / Data Energistics Singularity Block)

        // ====== 5. Sakura Synthesizer (繁櫻模造儀) ======
        // Presses (also registered as AE2 Inscriber JSON recipes)
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .mode(SakuraMachineMode.INSCRIBE)
                .catalyst(ModItems.ENLIGHTENED_ASTRAL_PRESS.get())
                .input(ModTags.Items.INGOTS_ENLIGHTENED_ASTRAL, 1)
                .output(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("synthesizer/printed_enlightened_astral_circuit"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .mode(SakuraMachineMode.INSCRIBE)
                .catalyst(ModItems.SAKURA_MEMORIAL_PRESS.get())
                .input(ModTags.Items.INGOTS_SAKURA_MEMORIAL, 1)
                .output(ModItems.PRINTED_SAKURA_MEMORIAL_CIRCUIT.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("synthesizer/printed_sakura_memorial_circuit"));

        // Rod Mold vanilla recipes
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .mode(SakuraMachineMode.INSCRIBE)
                .catalyst(ModItems.ROD_MOLD.get())
                .input(Items.BLAZE_POWDER, 4)
                .output(Items.BLAZE_ROD, 1)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("synthesizer/blaze_rod_from_mold"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .mode(SakuraMachineMode.INSCRIBE)
                .catalyst(ModItems.ROD_MOLD.get())
                .input(Items.WIND_CHARGE, 6)
                .output(Items.BREEZE_ROD, 1)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("synthesizer/breeze_rod_from_mold"));

        // Coin Mold solid stamping recipes (1 ingot/gem -> 3 coins, 3 nuggets -> 1 coin)
        addCoinStampIngot(output, "copper", Tags.Items.INGOTS_COPPER, ModItems.COPPER_COIN.get());
        addCoinStampIngot(output, "iron", Tags.Items.INGOTS_IRON, ModItems.IRON_COIN.get());
        addCoinStampIngot(output, "gold", Tags.Items.INGOTS_GOLD, ModItems.GOLD_COIN.get());
        addCoinStampIngot(output, "diamond", Tags.Items.GEMS_DIAMOND, ModItems.DIAMOND_COIN.get());
        addCoinStampIngot(output, "netherite", Tags.Items.INGOTS_NETHERITE, ModItems.NETHERITE_COIN.get());
        addCoinStampIngot(output, "sakura_memorial", ModTags.Items.INGOTS_SAKURA_MEMORIAL, ModItems.SAKURA_MEMORIAL_COIN.get());

        addCoinStampNugget(output, "iron", Tags.Items.NUGGETS_IRON, ModItems.IRON_COIN.get());
        addCoinStampNugget(output, "gold", Tags.Items.NUGGETS_GOLD, ModItems.GOLD_COIN.get());
        addCoinStampNugget(output, "sakura_memorial", ModTags.Items.NUGGETS_SAKURA_MEMORIAL, ModItems.SAKURA_MEMORIAL_COIN.get());

        // ====== 6. Sakura Disintegrator (繁櫻解絡儀) ======
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .mode(SakuraMachineMode.CRUSHING)
                .input(ModTags.Items.INGOTS_ASTRAL, 1)
                .output(ModItems.ASTRAL_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/astral_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .mode(SakuraMachineMode.CRUSHING)
                .input(ModTags.Items.INGOTS_SAKURA, 1)
                .output(ModItems.SAKURA_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/sakura_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .mode(SakuraMachineMode.CRUSHING)
                .input(ModTags.Items.GEMS_SAKURA_CRYSTAL, 1)
                .output(ModItems.SAKURA_CRYSTAL_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/sakura_crystal_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .mode(SakuraMachineMode.CRUSHING)
                .input(ModTags.Items.GEMS_SAKURA_PEARL, 1)
                .output(ModItems.SAKURA_PEARL_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/sakura_pearl_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .mode(SakuraMachineMode.CRUSHING)
                .input(ModTags.Items.INGOTS_SAKURA_MEMORIAL, 1)
                .output(ModItems.SAKURA_MEMORIAL_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/sakura_memorial_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .mode(SakuraMachineMode.CRUSHING)
                .input(Items.PINK_PETALS, 2)
                .output(ModItems.SAKURA_DYE.get(), 2)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/sakura_dye_from_petals"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .mode(SakuraMachineMode.CRUSHING)
                .input(Items.BLAZE_ROD, 1)
                .output(Items.BLAZE_POWDER, 4)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("disintegrator/blaze_powder_from_rod"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .mode(SakuraMachineMode.CRUSHING)
                .input(Items.BREEZE_ROD, 1)
                .output(Items.WIND_CHARGE, 6)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("disintegrator/wind_charge_from_rod"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .mode(SakuraMachineMode.DECOMPOSE)
                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1)
                .output(ModItems.GALVANIZED_SAKURA_CRYSTAL.get(), 4)
                .output(ModItems.GALVANIZED_SAKURA_INGOT.get(), 4)
                .output(ModItems.GALVANIZED_SAKURA_PEARL.get(), 4)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/decompose_alloy"));

        // ====== 7. Sakura Polymerizer (繁櫻匯鑄儀) ======
        // Processor Module dynamically adapts AE2 3-input Inscriber recipes.
        // Alloying Module 3x: Sakura Memorial Alloy
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_POLYMERIZER)
                .mode(SakuraMachineMode.POLYMERIZE)
                .input(ModTags.Items.INGOTS_GALVANIZED_SAKURA, 4)
                .input(ModTags.Items.GEMS_GALVANIZED_SAKURA_CRYSTAL, 4)
                .input(ModTags.Items.GEMS_GALVANIZED_SAKURA_PEARL, 4)
                .output(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1)
                .energy(4000.0).time(TICKS)
                .save(output, machineRecipeId("polymerizer/sakura_memorial_alloy"));

        // ====== 8. Sakura Refluentor (繁櫻迴流儀) ======
        // Dyeing Module
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.GLASS, 1)
                .output(ModBlocks.SAKURA_RIURI.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_riuri"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.QUARTZ, 1)
                .output(ModItems.SAKURA_CRYSTAL.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_crystal_nether"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:certus_quartz_crystal")), 1)
                .output(ModItems.SAKURA_CRYSTAL.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_crystal_certus"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.ENDER_PEARL, 1)
                .output(ModItems.SAKURA_PEARL.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_pearl"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.GOLD_INGOT, 1)
                .output(ModItems.SAKURA_INGOT.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_ingot_gold"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.IRON_INGOT, 2)
                .output(ModItems.SAKURA_INGOT.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_ingot_iron"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.COPPER_INGOT, 4)
                .output(ModItems.SAKURA_INGOT.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_ingot_copper"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(ModBlocks.SAKURA_RIURI.get(), 1)
                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                .output(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 1)
                .energy(4000.0).time(120)
                .save(output, machineRecipeId("refluentor/dye_sakura_memorial_riuri"));

        // 染色模塊：同階 AE2 賽特斯母岩 + 繁櫻染料 => 對應程度繁櫻水晶母岩
        addBuddingDyeRecipe(output, "damaged", "ae2:damaged_budding_quartz", ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL.get());
        addBuddingDyeRecipe(output, "chipped", "ae2:chipped_budding_quartz", ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL.get());
        addBuddingDyeRecipe(output, "flawed", "ae2:flawed_budding_quartz", ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get());
        addBuddingDyeRecipe(output, "flawless", "ae2:flawless_budding_quartz", ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL.get());

        // Enlightening Module
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.ENLIGHTENING)
                .input(ModItems.ASTRAL_INGOT.get(), 1)
                .output(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 1)
                .energy(4000.0).time(120)
                .save(output, machineRecipeId("refluentor/enlightened_astral_ingot"));

        // Blank Module (Fluid Infusion: Astral Ingot)
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.FLUID_INFUSION)
                .fluidInput(Fluids.LAVA, 1000)
                .input(ModItems.ASTRAL_DUST.get(), 1)
                .input(Items.IRON_INGOT, 1)
                .output(ModItems.ASTRAL_INGOT.get(), 1)
                .energy(2000.0).time(100)
                .save(output, machineRecipeId("refluentor/astral_ingot_infusion"));
    }

    private void addGerminatorPlantingRecipes(RecipeOutput output, double ae, int ticks) {
        // ---- Vanilla Saplings ----
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                .mode(SakuraMachineMode.PLANT_GROWTH)
                .catalyst(Items.CHERRY_SAPLING)
                .fluidInput(Fluids.WATER, 1000)
                .output(Items.CHERRY_LOG, 4)
                .output(Items.CHERRY_LEAVES, 8)
                .output(Items.PINK_PETALS, 4)
                .output(ModItems.SAKURA_DYE.get(), 2)
                .energy(ae).time(ticks)
                .save(output, machineRecipeId("germinator/cherry_sapling"));

        addSaplingPlanting(output, "oak_sapling", Items.OAK_SAPLING, Items.OAK_LOG, 6, Items.OAK_LEAVES, 8, Items.APPLE, 1, ae, ticks);
        addSaplingPlanting(output, "spruce_sapling", Items.SPRUCE_SAPLING, Items.SPRUCE_LOG, 6, Items.SPRUCE_LEAVES, 8, Items.SPRUCE_SAPLING, 1, ae, ticks);
        addSaplingPlanting(output, "birch_sapling", Items.BIRCH_SAPLING, Items.BIRCH_LOG, 6, Items.BIRCH_LEAVES, 8, Items.BIRCH_SAPLING, 1, ae, ticks);
        addSaplingPlanting(output, "jungle_sapling", Items.JUNGLE_SAPLING, Items.JUNGLE_LOG, 6, Items.JUNGLE_LEAVES, 8, Items.COCOA_BEANS, 2, ae, ticks);
        addSaplingPlanting(output, "acacia_sapling", Items.ACACIA_SAPLING, Items.ACACIA_LOG, 6, Items.ACACIA_LEAVES, 8, Items.ACACIA_SAPLING, 1, ae, ticks);
        addSaplingPlanting(output, "dark_oak_sapling", Items.DARK_OAK_SAPLING, Items.DARK_OAK_LOG, 6, Items.DARK_OAK_LEAVES, 8, Items.APPLE, 1, ae, ticks);
        addSaplingPlanting(output, "mangrove_propagule", Items.MANGROVE_PROPAGULE, Items.MANGROVE_LOG, 6, Items.MANGROVE_LEAVES, 8, Items.MANGROVE_ROOTS, 2, ae, ticks);
        addSaplingPlanting(output, "azalea", Items.AZALEA, Items.OAK_LOG, 4, Items.AZALEA_LEAVES, 6, Items.AZALEA, 2, ae, ticks);
        addSaplingPlanting(output, "flowering_azalea", Items.FLOWERING_AZALEA, Items.OAK_LOG, 4, Items.FLOWERING_AZALEA_LEAVES, 6, Items.FLOWERING_AZALEA, 2, ae, ticks);

        // ---- Vanilla Seeds ----
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                .mode(SakuraMachineMode.PLANT_GROWTH)
                .catalyst(Items.WHEAT_SEEDS)
                .fluidInput(Fluids.WATER, 500)
                .output(Items.WHEAT, 4)
                .output(Items.WHEAT_SEEDS, 2)
                .energy(1000.0).time(100)
                .save(output, machineRecipeId("germinator/wheat_seeds"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                .mode(SakuraMachineMode.PLANT_GROWTH)
                .catalyst(Items.MELON_SEEDS)
                .fluidInput(Fluids.WATER, 500)
                .output(Items.MELON, 2)
                .output(Items.MELON_SLICE, 4)
                .output(Items.MELON_SEEDS, 2)
                .energy(1000.0).time(100)
                .save(output, machineRecipeId("germinator/melon_seeds"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                .mode(SakuraMachineMode.PLANT_GROWTH)
                .catalyst(Items.PUMPKIN_SEEDS)
                .fluidInput(Fluids.WATER, 500)
                .output(Items.PUMPKIN, 2)
                .output(Items.PUMPKIN_SEEDS, 2)
                .energy(1000.0).time(100)
                .save(output, machineRecipeId("germinator/pumpkin_seeds"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                .mode(SakuraMachineMode.PLANT_GROWTH)
                .catalyst(Items.BEETROOT_SEEDS)
                .fluidInput(Fluids.WATER, 500)
                .output(Items.BEETROOT, 4)
                .output(Items.BEETROOT_SEEDS, 2)
                .energy(1000.0).time(100)
                .save(output, machineRecipeId("germinator/beetroot_seeds"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                .mode(SakuraMachineMode.PLANT_GROWTH)
                .catalyst(Items.TORCHFLOWER_SEEDS)
                .fluidInput(Fluids.WATER, 500)
                .output(Items.TORCHFLOWER, 2)
                .output(Items.TORCHFLOWER_SEEDS, 1)
                .energy(1200.0).time(120)
                .save(output, machineRecipeId("germinator/torchflower_seeds"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                .mode(SakuraMachineMode.PLANT_GROWTH)
                .catalyst(Items.PITCHER_POD)
                .fluidInput(Fluids.WATER, 500)
                .output(Items.PITCHER_PLANT, 2)
                .output(Items.PITCHER_POD, 1)
                .energy(1200.0).time(120)
                .save(output, machineRecipeId("germinator/pitcher_pod"));

        // ---- Vanilla Flowers ----
        var vanillaFlowers = java.util.List.of(
                Items.DANDELION, Items.POPPY, Items.BLUE_ORCHID, Items.ALLIUM,
                Items.AZURE_BLUET, Items.RED_TULIP, Items.ORANGE_TULIP, Items.WHITE_TULIP,
                Items.PINK_TULIP, Items.OXEYE_DAISY, Items.CORNFLOWER, Items.LILY_OF_THE_VALLEY,
                Items.TORCHFLOWER, Items.SUNFLOWER, Items.LILAC, Items.ROSE_BUSH,
                Items.PEONY, Items.PITCHER_PLANT, Items.PINK_PETALS, Items.SPORE_BLOSSOM
        );
        for (var flower : vanillaFlowers) {
            String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(flower).getPath();
            SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                    .mode(SakuraMachineMode.PLANT_GROWTH)
                    .catalyst(flower)
                    .fluidInput(Fluids.WATER, 250)
                    .output(flower, 4)
                    .energy(800.0).time(80)
                    .save(output, machineRecipeId("germinator/flower_" + path));
        }

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                .mode(SakuraMachineMode.PLANT_GROWTH)
                .catalyst(Items.WITHER_ROSE)
                .fluidInput(Fluids.WATER, 500)
                .output(Items.WITHER_ROSE, 2)
                .energy(2000.0).time(150)
                .save(output, machineRecipeId("germinator/flower_wither_rose"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                .mode(SakuraMachineMode.PLANT_GROWTH)
                .catalyst(Items.CHORUS_FLOWER)
                .fluidInput(Fluids.WATER, 500)
                .output(Items.CHORUS_FRUIT, 4)
                .output(Items.CHORUS_FLOWER, 1)
                .energy(1600.0).time(120)
                .save(output, machineRecipeId("germinator/flower_chorus_flower"));
    }

    private void addSaplingPlanting(
            RecipeOutput output, String name,
            net.minecraft.world.level.ItemLike sapling,
            net.minecraft.world.level.ItemLike log, int logCount,
            net.minecraft.world.level.ItemLike leaves, int leavesCount,
            net.minecraft.world.level.ItemLike bonus, int bonusCount,
            double ae, int ticks
    ) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_GERMINATOR)
                .mode(SakuraMachineMode.PLANT_GROWTH)
                .catalyst(sapling)
                .fluidInput(Fluids.WATER, 1000)
                .output(log, logCount)
                .output(leaves, leavesCount)
                .output(bonus, bonusCount)
                .energy(ae).time(ticks)
                .save(output, machineRecipeId("germinator/" + name));
    }

    private void buildModSpecificRecipes(RecipeOutput output) {
        // Strict compression/unpacking rules:
        // 星宇塊、繁櫻塊、繁櫻水晶塊、繁櫻珍珠塊：僅保留使用 9 個對應普通物品的合成表
        packing3x3(ModBlocks.ASTRAL_BLOCK.get(), ModItems.ASTRAL_INGOT.get(), output);
        packing3x3(ModBlocks.SAKURA_BLOCK.get(), ModItems.SAKURA_INGOT.get(), output);
        packing3x3(ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModItems.SAKURA_CRYSTAL.get(), output);
        packing3x3(ModBlocks.SAKURA_PEARL_BLOCK.get(), ModItems.SAKURA_PEARL.get(), output);

        // 星宇粒、繁櫻粒：僅保留使用 1 個對應普通物品分解的合成表
        unpacking3x3(ModItems.ASTRAL_NUGGET.get(), ModItems.ASTRAL_INGOT.get(), output);
        unpacking3x3(ModItems.SAKURA_NUGGET.get(), ModItems.SAKURA_INGOT.get(), output);

        // 凝能繁櫻錠 ⇄ 凝能繁櫻塊
        packing3x3(ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), ModItems.GALVANIZED_SAKURA_INGOT.get(), output);
        unpacking3x3(ModItems.GALVANIZED_SAKURA_INGOT.get(), ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), output);

        // 輝光星宇粒 ⇄ 輝光星宇錠 ⇄ 輝光星宇塊
        packing3x3(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), ModItems.ENLIGHTENED_ASTRAL_NUGGET.get(), output);
        unpacking3x3(ModItems.ENLIGHTENED_ASTRAL_NUGGET.get(), ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), output);
        packing3x3(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), output);
        unpacking3x3(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), output);

        // 繁櫻幻憶合金粒 ⇄ 繁櫻幻憶合金 ⇄ 繁櫻幻憶塊
        packing3x3(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.NUGGETS_SAKURA_MEMORIAL, output);
        unpacking3x3(ModItems.SAKURA_MEMORIAL_NUGGET.get(), ModTags.Items.INGOTS_SAKURA_MEMORIAL, output);
        packing3x3(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), ModTags.Items.INGOTS_SAKURA_MEMORIAL, output);
        unpacking3x3(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.STORAGE_BLOCKS_SAKURA_MEMORIAL, output);

        // 粉 ⇄ 錠/水晶/珍珠 (原版燒煉與 Mekanism 條件配方)
        crushing(ModItems.SAKURA_CRYSTAL_DUST.get(), 1, ModTags.Items.GEMS_SAKURA_CRYSTAL, 1, output, MEK_LOADED);
        enriching(ModItems.SAKURA_CRYSTAL.get(), 1, ModTags.Items.DUSTS_SAKURA_CRYSTAL, 1, output, MEK_LOADED);
        crushing(ModItems.SAKURA_PEARL_DUST.get(), 1, ModTags.Items.GEMS_SAKURA_PEARL, 1, output, MEK_LOADED);
        enriching(ModItems.SAKURA_PEARL.get(), 1, ModTags.Items.DUSTS_SAKURA_PEARL, 1, output, MEK_LOADED);
        crushing(ModItems.ASTRAL_DUST.get(), 1, ModTags.Items.INGOTS_ASTRAL, 1, output, MEK_LOADED);
        smelting(ModItems.SAKURA_INGOT.get(), ModTags.Items.DUSTS_SAKURA, output, 0.7f, 200);
        blasting(ModItems.SAKURA_INGOT.get(), ModTags.Items.DUSTS_SAKURA, output, 0.7f, 100);
        crushing(ModItems.SAKURA_DUST.get(), 1, ModTags.Items.INGOTS_SAKURA, 1, output, MEK_LOADED);
        smelting(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.DUSTS_SAKURA_MEMORIAL, output, 0.7f, 200);
        blasting(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.DUSTS_SAKURA_MEMORIAL, output, 0.7f, 100);
        crushing(ModItems.SAKURA_MEMORIAL_DUST.get(), 1, ModTags.Items.INGOTS_SAKURA_MEMORIAL, 1, output, MEK_LOADED);

        alloying(
                ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1,
                ModTags.Items.GEMS_GALVANIZED_SAKURA_CRYSTAL, 4,
                ModTags.Items.INGOTS_GALVANIZED_SAKURA, 4,
                ModTags.Items.GEMS_GALVANIZED_SAKURA_PEARL, 4,
                "ingot", output, MEKMM_LOADED
        );
    }

    private void buildStage1CraftingRecipes(RecipeOutput output) {
        // 1. 空白模具切石機配方 -> 切出本模組所有其他模具
        var allMolds = java.util.List.of(
                ModItems.NUGGET_MOLD.get(), ModItems.INGOT_MOLD.get(), ModItems.GEM_MOLD.get(),
                ModItems.BLOCK_MOLD.get(), ModItems.ROD_MOLD.get(), ModItems.PLATE_MOLD.get(),
                ModItems.GEAR_MOLD.get(), ModItems.WIRE_MOLD.get(), ModItems.BALL_MOLD.get(),
                ModItems.COIN_MOLD.get(), ModItems.UNPACKING_MOLD.get(), ModItems.PACKING_MOLD_2X2.get(),
                ModItems.PACKING_MOLD_3X3.get()
        );
        for (var mold : allMolds) {
            net.minecraft.data.recipes.SingleItemRecipeBuilder.stonecutting(
                    net.minecraft.world.item.crafting.Ingredient.of(ModItems.BLANK_MOLD.get()),
                    net.minecraft.data.recipes.RecipeCategory.MISC, mold)
                    .unlockedBy("has_blank_mold", has(ModItems.BLANK_MOLD.get()))
                    .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                            "stonecutting/" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(mold).getPath()));
        }

        // 2. 材料與機器工作台合成表 (B 節)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.SAKURA_DYE.get(), 16)
                .pattern("LPL").pattern("PSP").pattern("LPL")
                .define('L', Items.CHERRY_LEAVES).define('P', Items.PINK_PETALS).define('S', Items.CHERRY_SAPLING)
                .unlockedBy("has_cherry_leaves", has(Items.CHERRY_LEAVES))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_dye"));

        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.SAKURA_INGOT.get())
                .requires(ModItems.SAKURA_DYE.get())
                .requires(Items.COPPER_INGOT, 4).requires(Items.IRON_INGOT, 2).requires(Items.GOLD_INGOT, 1)
                .unlockedBy("has_sakura_dye", has(ModItems.SAKURA_DYE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_ingot"));

        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.ASTRAL_DUST.get(), 64)
                .requires(Items.NETHER_STAR)
                .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:sky_dust")), 8)
                .unlockedBy("has_nether_star", has(Items.NETHER_STAR))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/astral_dust"));

        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.ASTRAL_INGOT.get())
                .requires(ModItems.ASTRAL_DUST.get()).requires(Items.NETHERITE_INGOT)
                .unlockedBy("has_astral_dust", has(ModItems.ASTRAL_DUST.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/astral_ingot"));

        // 繁櫻琉璃 (0D0 / DGD / 0D0)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.SAKURA_RIURI.get())
                .pattern(" D ").pattern("DGD").pattern(" D ")
                .define('D', ModItems.SAKURA_DYE.get())
                .define('G', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:quartz_glass")))
                .unlockedBy("has_sakura_dye", has(ModItems.SAKURA_DYE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_riuri"));

        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_MACHINE_CORE.get())
                .pattern("IGI").pattern("GCG").pattern("IGI")
                .define('I', ModItems.SAKURA_INGOT.get())
                .define('G', ModBlocks.SAKURA_RIURI.get())
                .define('C', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:quartz_block")))
                .unlockedBy("has_sakura_ingot", has(ModItems.SAKURA_INGOT.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_machine_core"));

        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .pattern("IGI").pattern("GPG").pattern("IGI")
                .define('I', ModItems.SAKURA_MEMORIAL_ALLOY.get())
                .define('G', ModBlocks.SAKURA_MEMORIAL_RIURI.get())
                .define('P', ModItems.SAKURA_MEMORIAL_PROCESSOR.get())
                .unlockedBy("has_sakura_memorial_processor", has(ModItems.SAKURA_MEMORIAL_PROCESSOR.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_memorial_machine_core"));

        // 15. 繁櫻嬗變儀
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_PHASOR.get())
                .pattern("ISI").pattern("WCW").pattern("ILI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .define('W', Items.WATER_BUCKET)
                .define('L', Items.LAVA_BUCKET)
                .define('S', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:entropy_manipulator")))
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_phasor"));

        // 16. 繁櫻鍛冶儀
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_CALCINER.get())
                .pattern("IFI").pattern("RCR").pattern("INI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .define('F', Items.FLINT_AND_STEEL)
                .define('R', Items.BLAZE_ROD)
                .define('N', Items.NETHERRACK)
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_calciner"));

        // 17. 繁櫻培育儀
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_GERMINATOR.get())
                .pattern("IQI").pattern("PCP").pattern("IQI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .define('P', Items.FLOWER_POT)
                .define('Q', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:quartz_block")))
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_germinator"));

        // 18. 繁櫻坍縮儀
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_COLLAPSOR.get())
                .pattern("INI").pattern("MCM").pattern("IMI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .define('M', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:condenser")))
                .define('N', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:matter_cannon")))
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_collapsor"));

        // 19. 繁櫻模造儀
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_SYNTHESIZER.get())
                .pattern("IPI").pattern("ECS").pattern("IMI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .define('M', ModItems.BLANK_MOLD.get())
                .define('E', ModItems.ENLIGHTENED_ASTRAL_PRESS.get())
                .define('S', ModItems.SAKURA_MEMORIAL_PRESS.get())
                .define('P', Items.STICKY_PISTON)
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_synthesizer"));

        // 20. 繁櫻解絡儀
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_DISINTEGRATOR.get())
                .pattern("IPI").pattern("PCP").pattern("IHI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .define('P', Items.PISTON)
                .define('H', Items.HOPPER)
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_disintegrator"));

        // 21. 繁櫻匯鑄儀
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_POLYMERIZER.get())
                .pattern("IBI").pattern("BCB").pattern("IHI")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                .define('B', Tags.Items.CHESTS)
                .define('H', Items.HOPPER)
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_polymerizer"));

        // 22. 繁櫻迴流儀
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_REFLUENTOR.get())
                .pattern("ISI").pattern("LCL").pattern("ITI")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                .define('S', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:charged_staff")))
                .define('T', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:sky_stone_tank")))
                .define('L', Items.SEA_LANTERN)
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_refluentor"));

        // 22b. 萬象凝能儀 (Omni Galvanizer)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.OMNI_GALVANIZER.get())
                .pattern("IGI").pattern("ECE").pattern("IGI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .define('G', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:charger")))
                .define('E', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:energy_cell")))
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/omni_galvanizer"));

        // 22c. 繁櫻發電儀 (Sakura Generator)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_GENERATOR.get())
                .pattern("SFS").pattern("RCR").pattern("GIG")
                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                .define('S', ModItems.SAKURA_INGOT.get())
                .define('F', Items.BLAST_FURNACE)
                .define('R', Items.REDSTONE_BLOCK)
                .define('G', ModItems.GALVANIZED_SAKURA_CRYSTAL.get())
                .define('I', ModItems.ASTRAL_INGOT.get())
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_generator"));

        // 22d. 4 階繁櫻幻憶能源元件 (8 × 上一級元件 圍繞 1 × 繁櫻幻憶處理器)
        net.minecraft.world.item.Item denseEnergyCell = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:dense_energy_cell"));
        if (denseEnergyCell != Items.AIR) {
            upgradeCardSurround(output, "crafting/basic_sakura_memorial_energy_cell",
                    ModBlocks.BASIC_SAKURA_MEMORIAL_ENERGY_CELL.get(), ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), denseEnergyCell);
        }
        upgradeCardSurround(output, "crafting/advanced_sakura_memorial_energy_cell",
                ModBlocks.ADVANCED_SAKURA_MEMORIAL_ENERGY_CELL.get(), ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), ModBlocks.BASIC_SAKURA_MEMORIAL_ENERGY_CELL.get());
        upgradeCardSurround(output, "crafting/elite_sakura_memorial_energy_cell",
                ModBlocks.ELITE_SAKURA_MEMORIAL_ENERGY_CELL.get(), ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), ModBlocks.ADVANCED_SAKURA_MEMORIAL_ENERGY_CELL.get());
        upgradeCardSurround(output, "crafting/ultimate_sakura_memorial_energy_cell",
                ModBlocks.ULTIMATE_SAKURA_MEMORIAL_ENERGY_CELL.get(), ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), ModBlocks.ELITE_SAKURA_MEMORIAL_ENERGY_CELL.get());

        // 23. 繁櫻幻憶驅動器
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_MEMORIAL_DRIVE.get())
                .pattern("IDI").pattern("DCD").pattern("IDI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .define('D', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:drive")))
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_memorial_drive"));

        // 幻憶手杖: 00P / 0A0 / A00
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.TOOLS, ModItems.MEMORIAL_STAFF.get())
                .pattern("  P").pattern(" A ").pattern("A  ")
                .define('A', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('P', ModItems.SAKURA_MEMORIAL_PROCESSOR.get())
                .unlockedBy("has_sakura_memorial_processor", has(ModItems.SAKURA_MEMORIAL_PROCESSOR.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/memorial_staff"));

        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.BLANK_MOLD.get())
                .pattern(" I ").pattern("ICI").pattern(" I ")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModItems.SOLIDIFICATION_MODULE.get())
                .unlockedBy("has_astral_ingot", has(ModItems.ASTRAL_INGOT.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/blank_mold"));

        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.BLANK_MODULE.get())
                .pattern(" I ").pattern("ICI").pattern(" I ")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModItems.SAKURA_INGOT.get())
                .unlockedBy("has_blank_mold", has(ModItems.BLANK_MOLD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/blank_module"));

        // 繁櫻幻憶壓印模板: ALA / CBE / AIA
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.SAKURA_MEMORIAL_PRESS.get())
                .pattern("ALA").pattern("CBE").pattern("AIA")
                .define('A', ModItems.SAKURA_MEMORIAL_ALLOY.get())
                .define('L', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:logic_processor_press")))
                .define('C', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:calculation_processor_press")))
                .define('B', ModBlocks.SAKURA_CRYSTAL_BLOCK.get())
                .define('E', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:engineering_processor_press")))
                .define('I', Items.IRON_BLOCK)
                .unlockedBy("has_sakura_memorial_alloy", has(ModItems.SAKURA_MEMORIAL_ALLOY.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_memorial_press"));

        // 輝光星宇壓印模板: ISI / GBG / IGI
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.ENLIGHTENED_ASTRAL_PRESS.get())
                .pattern("ISI").pattern("GBG").pattern("IGI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('S', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:silicon_press")))
                .define('G', Items.GLOWSTONE)
                .define('B', ModBlocks.SAKURA_CRYSTAL_BLOCK.get())
                .unlockedBy("has_enlightened_astral_ingot", has(ModItems.ENLIGHTENED_ASTRAL_INGOT.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/enlightened_astral_press"));

        // 寰宇壓印模板 (通用壓印模板): LGC / IBI / EMS
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.COSMILITE_PRESS.get())
                .pattern("LGC").pattern("IBI").pattern("EMS")
                .define('L', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:logic_processor_press")))
                .define('C', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:calculation_processor_press")))
                .define('E', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:engineering_processor_press")))
                .define('S', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:silicon_press")))
                .define('G', ModItems.ENLIGHTENED_ASTRAL_PRESS.get())
                .define('M', ModItems.SAKURA_MEMORIAL_PRESS.get())
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('B', ModItems.SAKURA_MEMORIAL_ALLOY.get())
                .unlockedBy("has_sakura_memorial_alloy", has(ModItems.SAKURA_MEMORIAL_ALLOY.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/cosmilite_press"));

        // 3. 升級卡與功能模塊無序合成表 (C 節)
        var basicCard = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:basic_card"));
        var advCard = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:advanced_card"));
        var speedCard = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:speed_card"));
        var energyCard = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:energy_card"));
        var capacityCard = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:capacity_card"));

        shapelessRecipe(output, "crafting/sakura_card", ModItems.SAKURA_CARD.get(), basicCard, 1, ModItems.SAKURA_INGOT.get(), 4);
        shapelessRecipe(output, "crafting/sakura_memorial_card", ModItems.SAKURA_MEMORIAL_CARD.get(), advCard, 1, ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 4);

        // 基礎升級卡：繁櫻卡 + 對應原版 AE2 升級卡（容量卡為繁櫻幻憶卡 + AE2 容量卡 + 潛影殼）
        shapelessRecipe(output, "crafting/acceleration_card", ModItems.ACCELERATION_CARD.get(), ModItems.SAKURA_CARD.get(), 1, speedCard, 1);
        shapelessRecipe(output, "crafting/energy_card", ModItems.ENERGY_CARD.get(), ModItems.SAKURA_CARD.get(), 1, energyCard, 1);
        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.CAPACITY_CARD.get())
                .requires(ModItems.SAKURA_MEMORIAL_CARD.get())
                .requires(capacityCard)
                .requires(Items.SHULKER_SHELL)
                .unlockedBy("has_sakura_memorial_card", has(ModItems.SAKURA_MEMORIAL_CARD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/capacity_card"));

        // 全系列進階升級卡：1 張繁櫻幻憶卡（置中） + 8 張低一級對應升級卡
        upgradeCardSurround(output, "crafting/advanced_acceleration_card", ModItems.ADVANCED_ACCELERATION_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.ACCELERATION_CARD.get());
        upgradeCardSurround(output, "crafting/elite_acceleration_card", ModItems.ELITE_ACCELERATION_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.ADVANCED_ACCELERATION_CARD.get());
        upgradeCardSurround(output, "crafting/ultimate_acceleration_card", ModItems.ULTIMATE_ACCELERATION_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.ELITE_ACCELERATION_CARD.get());

        upgradeCardSurround(output, "crafting/advanced_energy_card", ModItems.ADVANCED_ENERGY_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.ENERGY_CARD.get());
        upgradeCardSurround(output, "crafting/elite_energy_card", ModItems.ELITE_ENERGY_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.ADVANCED_ENERGY_CARD.get());
        upgradeCardSurround(output, "crafting/ultimate_energy_card", ModItems.ULTIMATE_ENERGY_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.ELITE_ENERGY_CARD.get());

        upgradeCardSurround(output, "crafting/advanced_capacity_card", ModItems.ADVANCED_CAPACITY_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.CAPACITY_CARD.get());
        upgradeCardSurround(output, "crafting/elite_capacity_card", ModItems.ELITE_CAPACITY_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.ADVANCED_CAPACITY_CARD.get());
        upgradeCardSurround(output, "crafting/ultimate_capacity_card", ModItems.ULTIMATE_CAPACITY_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.ELITE_CAPACITY_CARD.get());

        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.PARALLEL_CARD.get())
                .requires(ModItems.SAKURA_MEMORIAL_CARD.get()).requires(Items.HEART_OF_THE_SEA).requires(Items.NETHER_STAR).requires(Items.END_CRYSTAL)
                .unlockedBy("has_sakura_memorial_card", has(ModItems.SAKURA_MEMORIAL_CARD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/parallel_card"));
        upgradeCardSurround(output, "crafting/advanced_parallel_card", ModItems.ADVANCED_PARALLEL_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.PARALLEL_CARD.get());
        upgradeCardSurround(output, "crafting/elite_parallel_card", ModItems.ELITE_PARALLEL_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.ADVANCED_PARALLEL_CARD.get());
        upgradeCardSurround(output, "crafting/ultimate_parallel_card", ModItems.ULTIMATE_PARALLEL_CARD.get(), ModItems.SAKURA_MEMORIAL_CARD.get(), ModItems.ELITE_PARALLEL_CARD.get());

        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.AE_OUTPUT_CARD.get())
                .requires(ModItems.SAKURA_MEMORIAL_CARD.get())
                .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:wireless_receiver")))
                .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:wireless_booster")), 4)
                .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:storage_bus")))
                .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:interface")))
                .unlockedBy("has_sakura_memorial_card", has(ModItems.SAKURA_MEMORIAL_CARD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/ae_output_card"));

        // 基礎功能模塊
        shapelessRecipe(output, "crafting/melting_module", ModItems.MELTING_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, Items.FIRE_CHARGE, 1);
        shapelessRecipe(output, "crafting/solidification_module_ice", ModItems.SOLIDIFICATION_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, Items.ICE, 1);
        shapelessRecipe(output, "crafting/solidification_module_snow", ModItems.SOLIDIFICATION_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, Items.SNOW_BLOCK, 1);
        shapelessRecipe(output, "crafting/furnace_module", ModItems.FURNACE_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, Items.FURNACE, 1);
        shapelessRecipe(output, "crafting/blast_furnace_module", ModItems.BLAST_FURNACE_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, Items.BLAST_FURNACE, 1);
        shapelessRecipe(output, "crafting/smoker_module", ModItems.SMOKER_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, Items.SMOKER, 1);
        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.CAMPFIRE_MODULE.get())
                .requires(ModItems.BLANK_MODULE.get())
                .requires(net.minecraft.tags.ItemTags.create(ResourceLocation.withDefaultNamespace("campfires")))
                .unlockedBy("has_blank_module", has(ModItems.BLANK_MODULE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/campfire_module"));

        shapelessRecipe(output, "crafting/crystal_module", ModItems.CRYSTAL_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, ModItems.SAKURA_CRYSTAL.get(), 1);
        shapelessRecipe(output, "crafting/crystal_dust_module", ModItems.CRYSTAL_DUST_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, ModItems.SAKURA_CRYSTAL_DUST.get(), 1);
        shapelessRecipe(output, "crafting/crystal_cluster_module", ModItems.CRYSTAL_CLUSTER_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:quartz_cluster")), 1);
        shapelessRecipe(output, "crafting/large_crystal_bud_module", ModItems.LARGE_CRYSTAL_BUD_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:large_quartz_bud")), 1);
        shapelessRecipe(output, "crafting/medium_crystal_bud_module", ModItems.MEDIUM_CRYSTAL_BUD_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:medium_quartz_bud")), 1);
        shapelessRecipe(output, "crafting/small_crystal_bud_module", ModItems.SMALL_CRYSTAL_BUD_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:small_quartz_bud")), 1);

        shapelessRecipe(output, "crafting/matter_ball_module", ModItems.MATTER_BALL_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:matter_ball")), 1);
        shapelessRecipe(output, "crafting/singularity_module", ModItems.SINGULARITY_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:singularity")), 1);
        shapelessRecipe(output, "crafting/ae_crushing_module", ModItems.AE_CRUSHING_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:certus_quartz_dust")), 1);
        shapelessRecipe(output, "crafting/decomposition_module", ModItems.DECOMPOSITION_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:fluix_dust")), 1);
        shapelessRecipe(output, "crafting/processor_module", ModItems.PROCESSOR_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:inscriber")), 1);
        shapelessRecipe(output, "crafting/alloying_module_2x", ModItems.ALLOYING_MODULE_2X.get(), ModItems.BLANK_MODULE.get(), 1, Items.HOPPER, 2);
        shapelessRecipe(output, "crafting/alloying_module_3x", ModItems.ALLOYING_MODULE_3X.get(), ModItems.BLANK_MODULE.get(), 1, Items.HOPPER, 3);
        shapelessRecipe(output, "crafting/dyeing_module", ModItems.DYEING_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, ModItems.SAKURA_DYE.get(), 1);
        shapelessRecipe(output, "crafting/charger_module", ModItems.CHARGER_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:charger")), 1);
        shapelessRecipe(output, "crafting/enlightening_module", ModItems.ENLIGHTENING_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, Items.GLOWSTONE, 1);

        // 種植模塊：空白模塊 + #c:seeds + #minecraft:saplings + #minecraft:flowers
        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.PLANTING_MODULE.get())
                .requires(ModItems.BLANK_MODULE.get())
                .requires(Tags.Items.SEEDS)
                .requires(net.minecraft.tags.ItemTags.SAPLINGS)
                .requires(net.minecraft.tags.ItemTags.FLOWERS)
                .unlockedBy("has_blank_module", has(ModItems.BLANK_MODULE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/planting_module"));

        // Mekanism 條件模塊配方 (neoforge:mod_loaded = mekanism)
        RecipeOutput mekOut = output.withConditions(MEK_LOADED);
        var mekRotary = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanism:rotary_condensentrator"));
        var mekChemTank = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanism:basic_chemical_tank"));
        var mekFluidTank = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanism:basic_fluid_tank"));
        var mekOxidizer = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanism:chemical_oxidizer"));
        var mekCrystallizer = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanism:chemical_crystallizer"));
        var mekCrusher = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("mekanism:crusher"));

        if (mekRotary != Items.AIR && mekChemTank != Items.AIR) {
            net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.VAPORIZATION_MODULE.get())
                    .requires(ModItems.BLANK_MODULE.get()).requires(mekRotary).requires(mekChemTank)
                    .unlockedBy("has_blank_module", has(ModItems.BLANK_MODULE.get()))
                    .save(mekOut, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/vaporization_module"));
        }
        if (mekRotary != Items.AIR && mekFluidTank != Items.AIR) {
            net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.CONDENSATION_MODULE.get())
                    .requires(ModItems.BLANK_MODULE.get()).requires(mekRotary).requires(mekFluidTank)
                    .unlockedBy("has_blank_module", has(ModItems.BLANK_MODULE.get()))
                    .save(mekOut, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/condensation_module"));
        }
        // 固體 => 氣體（昇華模塊）：空白模塊 + Mekanism Chemical Oxidizer (化學氧化機)
        if (mekOxidizer != Items.AIR) {
            shapelessRecipe(mekOut, "crafting/sublimation_module", ModItems.SUBLIMATION_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, mekOxidizer, 1);
        }
        // 氣體 => 固體（凝華模塊）：空白模塊 + Mekanism Chemical Crystallizer (化學結晶器)
        if (mekCrystallizer != Items.AIR) {
            shapelessRecipe(mekOut, "crafting/deposition_module", ModItems.DEPOSITION_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, mekCrystallizer, 1);
        }
        if (mekCrusher != Items.AIR) {
            shapelessRecipe(mekOut, "crafting/mekanism_crushing_module", ModItems.MEKANISM_CRUSHING_MODULE.get(), ModItems.BLANK_MODULE.get(), 1, mekCrusher, 1);
        }
    }

    private void upgradeCardSurround(RecipeOutput output, String path, net.minecraft.world.level.ItemLike result,
                                     net.minecraft.world.level.ItemLike baseCard, net.minecraft.world.level.ItemLike lowerCard) {
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, result)
                .pattern("LLL").pattern("LBL").pattern("LLL")
                .define('B', baseCard)
                .define('L', lowerCard)
                .unlockedBy("has_base_card", has(baseCard))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path));
    }

    private void shapelessRecipe(RecipeOutput output, String path, net.minecraft.world.level.ItemLike result,
                                 net.minecraft.world.level.ItemLike item1, int count1,
                                 net.minecraft.world.level.ItemLike item2, int count2) {
        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, result)
                .requires(item1, count1).requires(item2, count2)
                .unlockedBy("has_item", has(item1))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path));
    }

    private void addPhasorFluidPair(RecipeOutput output, String name, net.minecraft.world.level.ItemLike solid,
                                    net.minecraft.world.level.material.Fluid fluid, int amountMb,
                                    net.minecraft.world.level.ItemLike castMold) {
        addPhasorMeltOnly(output, name, solid, fluid, amountMb);
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.FLUID_TO_SOLID)
                .catalyst(castMold)
                .fluidInput(fluid, amountMb)
                .output(solid, 1)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/cast_" + name));
    }

    private void addPhasorMeltOnly(RecipeOutput output, String name, net.minecraft.world.level.ItemLike solid,
                                   net.minecraft.world.level.material.Fluid fluid, int amountMb) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .mode(SakuraMachineMode.SOLID_TO_FLUID)
                .input(solid, 1)
                .fluidOutput(fluid, amountMb)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/melt_" + name));
    }

    private void addCoinStampIngot(RecipeOutput output, String name, net.minecraft.tags.TagKey<net.minecraft.world.item.Item> inputTag,
                                   net.minecraft.world.level.ItemLike coin) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .mode(SakuraMachineMode.INSCRIBE)
                .catalyst(ModItems.COIN_MOLD.get())
                .input(inputTag, 1)
                .output(coin, 3)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("synthesizer/coin_" + name + "_from_ingot"));
    }

    private void addCoinStampNugget(RecipeOutput output, String name, net.minecraft.tags.TagKey<net.minecraft.world.item.Item> nuggetTag,
                                    net.minecraft.world.level.ItemLike coin) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .mode(SakuraMachineMode.INSCRIBE)
                .catalyst(ModItems.COIN_MOLD.get())
                .input(nuggetTag, 3)
                .output(coin, 1)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("synthesizer/coin_" + name + "_from_nugget"));
    }

    private void addBuddingDyeRecipe(RecipeOutput output, String tier, String ae2BuddingId,
                                     net.minecraft.world.level.ItemLike result) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .mode(SakuraMachineMode.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(ae2BuddingId)), 1)
                .output(result, 1)
                .energy(2000.0).time(100)
                .save(output, machineRecipeId("refluentor/dye_" + tier + "_budding_sakura_crystal"));
    }
}