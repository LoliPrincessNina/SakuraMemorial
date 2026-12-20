package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.fluid.ModFluids;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

import static com.loliprincessnina.sakuramemorial.datagen.ModRecipeHelper.*;

public class ModRecipeProvider extends RecipeProvider {

    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, lookupProvider);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        buildModSpecificRecipes(output);
        buildStage1CraftingRecipes(output);
        buildMoldStonecuttingRecipes(output);
        buildMachineRecipes(output);
    }

    /**
     * 13 mold-like modules cut from {@code filled(recipe_group = sakuramemorial:solidification)} via Stonecutter.
     * Uses {@link net.neoforged.neoforge.common.crafting.DataComponentIngredient} to strictly validate the
     * {@code recipe_group} component, preventing unconfigured or unrelated {@code filled} modules from cutting molds.
     */
    private void buildMoldStonecuttingRecipes(RecipeOutput output) {
        net.minecraft.world.item.crafting.Ingredient solidificationModule =
                ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.SOLIDIFICATION);
        for (ResourceLocation moldGroup : ModuleRecipeGroups.ALL_MOLD_GROUPS) {
            net.minecraft.world.item.crafting.StonecutterRecipe recipe =
                    new net.minecraft.world.item.crafting.StonecutterRecipe(
                            "",
                            solidificationModule,
                            ModuleRecipeGroups.createFilled(moldGroup)
                    );
            output.accept(
                    ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "stonecutting/" + moldGroup.getPath()),
                    recipe,
                    null
            );
        }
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
                .recipeGroup(ModuleRecipeGroups.MELTING)
                .input(Items.ICE, 1)
                .fluidOutput(Fluids.WATER, 1000)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/water_from_ice"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.MELTING)
                .input(Items.PACKED_ICE, 1)
                .fluidOutput(Fluids.WATER, 9000)
                .energy(2000.0).time(80)
                .save(output, machineRecipeId("phasor/water_from_packed_ice"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.MELTING)
                .input(Items.BLUE_ICE, 1)
                .fluidOutput(Fluids.WATER, 81000)
                .energy(4000.0).time(120)
                .save(output, machineRecipeId("phasor/water_from_blue_ice"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.MELTING)
                .input(Items.SNOW_BLOCK, 1)
                .fluidOutput(Fluids.WATER, 1000)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/water_from_snow_block"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.MELTING)
                .input(Items.SNOWBALL, 1)
                .fluidOutput(Fluids.WATER, 250)
                .energy(400.0).time(40)
                .save(output, machineRecipeId("phasor/water_from_snowball"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.MELTING)
                .input(Tags.Items.COBBLESTONES, 4)
                .fluidOutput(Fluids.LAVA, 1000)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("phasor/lava_from_cobblestone"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.MELTING)
                .input(Items.OBSIDIAN, 1)
                .fluidOutput(Fluids.LAVA, 1000)
                .energy(AE).time(120)
                .save(output, machineRecipeId("phasor/lava_from_obsidian"));

        // Liquid -> Solid
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.SOLIDIFICATION)
                .fluidInput(Fluids.WATER, 250)
                .output(Items.SNOWBALL, 1)
                .energy(400.0).time(40)
                .save(output, machineRecipeId("phasor/snowball_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.SOLIDIFICATION)
                .fluidInput(Fluids.WATER, 1000)
                .output(Items.SNOW_BLOCK, 1)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/snow_block_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.SOLIDIFICATION)
                .fluidInput(Fluids.WATER, 1000)
                .output(Items.ICE, 1)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/ice_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.SOLIDIFICATION)
                .fluidInput(Fluids.LAVA, 1000)
                .output(Items.OBSIDIAN, 1)
                .energy(AE).time(120)
                .save(output, machineRecipeId("phasor/obsidian_from_lava"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.SOLIDIFICATION)
                .fluidInput(Fluids.WATER, 250)
                .input(ModTags.Items.DUSTS_SAKURA_CRYSTAL, 1)
                .output(ModItems.SAKURA_CRYSTAL.get(), 1)
                .energy(1200.0).time(80)
                .save(output, machineRecipeId("phasor/sakura_crystal_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.SOLIDIFICATION)
                .fluidInput(Fluids.WATER, 250)
                .input(ModTags.Items.DUSTS_SAKURA_PEARL, 1)
                .output(ModItems.SAKURA_PEARL.get(), 1)
                .energy(1200.0).time(80)
                .save(output, machineRecipeId("phasor/sakura_pearl_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.SOLIDIFICATION)
                .fluidInput(Fluids.WATER, 250)
                .input(ModTags.Items.DUSTS_GLACIAL_PRISM, 1)
                .output(ModItems.GLACIAL_PRISM.get(), 1)
                .energy(1200.0).time(80)
                .save(output, machineRecipeId("phasor/glacial_prism_from_water"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.SOLIDIFICATION)
                .fluidInput(Fluids.LAVA, 250)
                .input(ModTags.Items.DUSTS_SAKURA, 1)
                .output(ModItems.SAKURA_INGOT.get(), 1)
                .energy(1600.0).time(100)
                .save(output, machineRecipeId("phasor/sakura_ingot_from_lava"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.SOLIDIFICATION)
                .fluidInput(Fluids.LAVA, 250)
                .input(ModTags.Items.DUSTS_SAKURA_MEMORIAL, 1)
                .output(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1)
                .energy(3000.0).time(140)
                .save(output, machineRecipeId("phasor/sakura_memorial_alloy_from_lava"));

        // Magma & Slime bidirectional melting (Melting Module) <-> casting (Ball Mold / Block Mold)
        addPhasorFluidPair(output, "magma_cream", Items.MAGMA_CREAM, ModFluids.MAGMA.source().get(), 250, ModuleRecipeGroups.BALL_MOLD);
        addPhasorFluidPair(output, "magma_block", Items.MAGMA_BLOCK, ModFluids.MAGMA.source().get(), 1000, ModuleRecipeGroups.BLOCK_MOLD);
        addPhasorFluidPair(output, "slime_ball", Items.SLIME_BALL, ModFluids.SLIME.source().get(), 250, ModuleRecipeGroups.BALL_MOLD);
        addPhasorFluidPair(output, "slime_block", Items.SLIME_BLOCK, ModFluids.SLIME.source().get(), 2250, ModuleRecipeGroups.BLOCK_MOLD);

        // Glacial Aether (Irreversible melting only: 1,000 mB per prism/dust, 9,000 mB per block)
        addPhasorMeltOnly(output, "glacial_prism", ModItems.GLACIAL_PRISM.get(), ModFluids.GLACIAL_AETHER.source().get(), 1000);
        addPhasorMeltOnly(output, "glacial_dust", ModItems.GLACIAL_DUST.get(), ModFluids.GLACIAL_AETHER.source().get(), 1000);
        addPhasorMeltOnly(output, "glacial_prism_block", ModBlocks.GLACIAL_PRISM_BLOCK.get(), ModFluids.GLACIAL_AETHER.source().get(), 9000);

        // Mod's 3 Molten Fluids (90 mB/ingot: 10 mB nugget, 30 mB coin, 90 mB ingot/dust/crystal, 810 mB block)
        // 1) Molten Sakura (Sakura Crystal series is intentionally NOT meltable into Molten Sakura)
        addPhasorFluidPair(output, "sakura_nugget", ModItems.SAKURA_NUGGET.get(), ModFluids.MOLTEN_SAKURA.source().get(), 10, ModuleRecipeGroups.NUGGET_MOLD);
        addPhasorFluidPair(output, "sakura_ingot", ModItems.SAKURA_INGOT.get(), ModFluids.MOLTEN_SAKURA.source().get(), 90, ModuleRecipeGroups.INGOT_MOLD);
        addPhasorCastOnly(output, "sakura_crystal", ModItems.SAKURA_CRYSTAL.get(), ModFluids.MOLTEN_SAKURA.source().get(), 90, ModuleRecipeGroups.GEM_MOLD);
        addPhasorFluidPair(output, "sakura_block", ModBlocks.SAKURA_BLOCK.get(), ModFluids.MOLTEN_SAKURA.source().get(), 810, ModuleRecipeGroups.BLOCK_MOLD);
        addPhasorMeltOnly(output, "sakura_dust", ModItems.SAKURA_DUST.get(), ModFluids.MOLTEN_SAKURA.source().get(), 90);

        // 2) Molten Astral (Astral Dust is intentionally NOT meltable directly into Molten Astral)
        addPhasorFluidPair(output, "astral_nugget", ModItems.ASTRAL_NUGGET.get(), ModFluids.MOLTEN_ASTRAL.source().get(), 10, ModuleRecipeGroups.NUGGET_MOLD);
        addPhasorFluidPair(output, "astral_ingot", ModItems.ASTRAL_INGOT.get(), ModFluids.MOLTEN_ASTRAL.source().get(), 90, ModuleRecipeGroups.INGOT_MOLD);
        addPhasorFluidPair(output, "astral_block", ModBlocks.ASTRAL_BLOCK.get(), ModFluids.MOLTEN_ASTRAL.source().get(), 810, ModuleRecipeGroups.BLOCK_MOLD);

        // 3) Molten Sakura Memorial
        addPhasorFluidPair(output, "sakura_memorial_nugget", ModItems.SAKURA_MEMORIAL_NUGGET.get(), ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 10, ModuleRecipeGroups.NUGGET_MOLD);
        addPhasorFluidPair(output, "sakura_memorial_coin", ModItems.SAKURA_MEMORIAL_COIN.get(), ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 30, ModuleRecipeGroups.COIN_MOLD);
        addPhasorFluidPair(output, "sakura_memorial_alloy", ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 90, ModuleRecipeGroups.INGOT_MOLD);
        addPhasorFluidPair(output, "sakura_memorial_block", ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 810, ModuleRecipeGroups.BLOCK_MOLD);
        addPhasorMeltOnly(output, "sakura_memorial_dust", ModItems.SAKURA_MEMORIAL_DUST.get(), ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 90);

        // ====== 2. Sakura Calciner (繁櫻鍛冶儀) ======
        // No custom recipes: Calciner strictly executes vanilla Smelting / Blasting / Smoking / Campfire recipes (10 AE/tick)

        // ====== 3. Sakura Germinator (繁櫻培育儀) ======
        // Budding crystals and plant cultivation are both dynamically driven (CrystalGrowthRegistry & PlantCultivationRegistry)

        // ====== 4. Sakura Collapsor (繁櫻坍縮儀) ======
        // Strictly runs its 3 fixed recipes in code (Matter Ball / Singularity / Data Energistics Singularity Block)

        // ====== 5. Sakura Synthesizer (繁櫻模造儀) ======
        // Presses (also registered as AE2 Inscriber JSON recipes)
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .mold(ModItems.ENLIGHTENED_ASTRAL_PRESS.get())
                .input(ModTags.Items.INGOTS_ENLIGHTENED_ASTRAL, 1)
                .output(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("synthesizer/printed_enlightened_astral_circuit"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .mold(ModItems.SAKURA_MEMORIAL_PRESS.get())
                .input(ModTags.Items.INGOTS_SAKURA_MEMORIAL, 1)
                .output(ModItems.PRINTED_SAKURA_MEMORIAL_CIRCUIT.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("synthesizer/printed_sakura_memorial_circuit"));

        // Rod Mold vanilla recipes
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .recipeGroup(ModuleRecipeGroups.ROD_MOLD)
                .input(Items.BLAZE_POWDER, 4)
                .output(Items.BLAZE_ROD, 1)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("synthesizer/blaze_rod_from_mold"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .recipeGroup(ModuleRecipeGroups.ROD_MOLD)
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
                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                .input(ModTags.Items.INGOTS_ASTRAL, 1)
                .output(ModItems.ASTRAL_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/astral_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                .input(ModTags.Items.INGOTS_SAKURA, 1)
                .output(ModItems.SAKURA_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/sakura_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                .input(ModTags.Items.GEMS_SAKURA_CRYSTAL, 1)
                .output(ModItems.SAKURA_CRYSTAL_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/sakura_crystal_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                .input(ModTags.Items.GEMS_SAKURA_PEARL, 1)
                .output(ModItems.SAKURA_PEARL_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/sakura_pearl_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                .input(ModTags.Items.GEMS_GLACIAL_PRISM, 1)
                .output(ModItems.GLACIAL_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/glacial_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                .input(ModTags.Items.INGOTS_SAKURA_MEMORIAL, 1)
                .output(ModItems.SAKURA_MEMORIAL_DUST.get(), 1)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/sakura_memorial_dust"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                .input(Items.PINK_PETALS, 2)
                .output(ModItems.SAKURA_DYE.get(), 2)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/sakura_dye_from_petals"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                .input(Items.BLAZE_ROD, 1)
                .output(Items.BLAZE_POWDER, 4)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("disintegrator/blaze_powder_from_rod"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                .input(Items.BREEZE_ROD, 1)
                .output(Items.WIND_CHARGE, 6)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("disintegrator/wind_charge_from_rod"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .recipeGroup(ModuleRecipeGroups.DECOMPOSITION)
                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1)
                .output(ModItems.GALVANIZED_SAKURA_CRYSTAL.get(), 4)
                .output(ModItems.GALVANIZED_SAKURA_INGOT.get(), 4)
                .output(ModItems.GALVANIZED_SAKURA_PEARL.get(), 4)
                .energy(AE).time(TICKS)
                .save(output, machineRecipeId("disintegrator/decompose_alloy"));

        // ====== 7. Sakura Polymerizer (繁櫻匯鑄儀) ======
        // Processor Module dynamically adapts AE2 3-input Inscriber recipes.
        // Blank Module: Sakura Memorial Alloy & Glacial Prism
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_POLYMERIZER)
                .module(ModItems.BLANK_MODULE.get())
                .input(ModTags.Items.INGOTS_GALVANIZED_SAKURA, 4)
                .input(ModTags.Items.GEMS_GALVANIZED_SAKURA_CRYSTAL, 4)
                .input(ModTags.Items.GEMS_GALVANIZED_SAKURA_PEARL, 4)
                .output(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1)
                .energy(4000.0).time(TICKS)
                .save(output, machineRecipeId("polymerizer/sakura_memorial_alloy"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_POLYMERIZER)
                .module(ModItems.BLANK_MODULE.get())
                .input(Items.BLUE_ICE, 1)
                .input(Items.SNOW_BLOCK, 8)
                .input(Items.SEA_LANTERN, 2)
                .input(Tags.Items.DUSTS_REDSTONE, 8)
                .output(ModItems.GLACIAL_PRISM.get(), 1)
                .energy(4000.0).time(TICKS)
                .save(output, machineRecipeId("polymerizer/glacial_prism"));

        // ====== 8. Sakura Refluentor (繁櫻迴流儀) ======
        // Dyeing Module
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .recipeGroup(ModuleRecipeGroups.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.GLASS, 1)
                .output(ModBlocks.SAKURA_RIURI.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_riuri"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .recipeGroup(ModuleRecipeGroups.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.QUARTZ, 1)
                .output(ModItems.SAKURA_CRYSTAL.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_crystal_nether"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .recipeGroup(ModuleRecipeGroups.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:certus_quartz_crystal")), 1)
                .output(ModItems.SAKURA_CRYSTAL.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_crystal_certus"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .recipeGroup(ModuleRecipeGroups.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.ENDER_PEARL, 1)
                .output(ModItems.SAKURA_PEARL.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_pearl"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .recipeGroup(ModuleRecipeGroups.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.GOLD_INGOT, 1)
                .output(ModItems.SAKURA_INGOT.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_ingot_gold"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .recipeGroup(ModuleRecipeGroups.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.IRON_INGOT, 2)
                .output(ModItems.SAKURA_INGOT.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_ingot_iron"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .recipeGroup(ModuleRecipeGroups.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(Items.COPPER_INGOT, 4)
                .output(ModItems.SAKURA_INGOT.get(), 1)
                .energy(1000.0).time(80)
                .save(output, machineRecipeId("refluentor/dye_sakura_ingot_copper"));

        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .recipeGroup(ModuleRecipeGroups.DYEING)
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
                .recipeGroup(ModuleRecipeGroups.ENLIGHTENING)
                .input(ModItems.ASTRAL_INGOT.get(), 1)
                .output(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 1)
                .energy(4000.0).time(120)
                .save(output, machineRecipeId("refluentor/enlightened_astral_ingot"));

        // Blank Module (Fluid Infusion: Astral Ingot)
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .module(ModItems.BLANK_MODULE.get())
                .fluidInput(Fluids.LAVA, 1000)
                .input(ModItems.ASTRAL_DUST.get(), 1)
                .input(Items.IRON_INGOT, 1)
                .output(ModItems.ASTRAL_INGOT.get(), 1)
                .energy(2000.0).time(100)
                .save(output, machineRecipeId("refluentor/astral_ingot_infusion"));

        // Blank Module (Fluid Infusion: Cryo-Saber)
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .module(ModItems.BLANK_MODULE.get())
                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 16_000)
                .input(Items.DIAMOND_SWORD, 1)
                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 4)
                .input(ModTags.Items.INGOTS_ENLIGHTENED_ASTRAL, 8)
                .input(ModTags.Items.INGOTS_SAKURA_MEMORIAL, 4)
                .input(ModItems.GLACIAL_DUST.get(), 64)
                .input(ModTags.Items.GEMS_GALVANIZED_SAKURA_PEARL, 64)
                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16)
                .input(com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier.ELITE.getBlock(), 1)
                .output(ModItems.CRYO_SABER.get(), 1)
                .energy(64_000.0).time(200)
                .save(output, machineRecipeId("refluentor/cryo_saber"));

        // Blank Module (Fluid Infusion: Aurora Bow)
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .module(ModItems.BLANK_MODULE.get())
                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 256_000)
                .input(Items.BOW, 1)
                .input(Items.CROSSBOW, 1)
                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 4)
                .input(ModTags.Items.INGOTS_ENLIGHTENED_ASTRAL, 16)
                .input(ModTags.Items.INGOTS_SAKURA_MEMORIAL, 32)
                .input(ModItems.GLACIAL_DUST.get(), 256)
                .input(ModTags.Items.GEMS_GALVANIZED_SAKURA_CRYSTAL, 1024)
                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                .input(com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier.ELITE.getBlock(), 1)
                .output(ModItems.AURORA_BOW.get(), 1)
                .energy(128_000.0).time(200)
                .save(output, machineRecipeId("refluentor/aurora_bow"));

        // Blank Module (Fluid Infusion: Cosmilite Omni-Tool)
        var certusWrench = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                ResourceLocation.parse("ae2:certus_quartz_wrench"));
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .module(ModItems.BLANK_MODULE.get())
                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 32_000)
                .input(ModTags.Items.INGOTS_SAKURA_MEMORIAL, 4)
                .input(ModTags.Items.INGOTS_ENLIGHTENED_ASTRAL, 8)
                .input(ModItems.GLACIAL_DUST.get(), 64)
                .input(Items.DIAMOND_PICKAXE, 1)
                .input(Items.DIAMOND_AXE, 1)
                .input(Items.DIAMOND_SHOVEL, 1)
                .input(Items.DIAMOND_HOE, 1)
                .input(Items.SHEARS, 1)
                .input(Items.FLINT_AND_STEEL, 1)
                .input(Items.BRUSH, 1)
                .input(certusWrench, 1)
                .output(ModItems.COSMILITE_OMNI_TOOL.get(), 1)
                .energy(128_000.0).time(200)
                .save(output, machineRecipeId("refluentor/cosmilite_omni_tool"));

        // Memorial Riuri Armor Set (4 pieces, immediately following Cosmilite Omni-Tool)
        addMemorialRiuriArmorRecipe(output, Items.NETHERITE_HELMET, ModItems.MEMORIAL_RIURI_VEIL.get(), "memorial_riuri_veil");
        addMemorialRiuriArmorRecipe(output, Items.NETHERITE_CHESTPLATE, ModItems.MEMORIAL_RIURI_PLUME.get(), "memorial_riuri_plume");
        addMemorialRiuriArmorRecipe(output, Items.NETHERITE_LEGGINGS, ModItems.MEMORIAL_RIURI_SILKS.get(), "memorial_riuri_silks");
        addMemorialRiuriArmorRecipe(output, Items.NETHERITE_BOOTS, ModItems.MEMORIAL_RIURI_CHIMES.get(), "memorial_riuri_chimes");
    }

    private void addMemorialRiuriArmorRecipe(RecipeOutput output, net.minecraft.world.level.ItemLike netheriteBase,
                                             net.minecraft.world.level.ItemLike result, String idSuffix) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .module(ModItems.BLANK_MODULE.get())
                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 64_000)
                .input(netheriteBase, 1)
                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 16)
                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 4)
                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 4)
                .input(ModItems.GLACIAL_PRISM.get(), 64)
                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16)
                .input(com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier.SUPREME.getBlock(), 1)
                .output(result, 1)
                .energy(256_000.0).time(200)
                .save(output, machineRecipeId("refluentor/" + idSuffix));
    }

    private void buildModSpecificRecipes(RecipeOutput output) {
        // Strict compression/unpacking rules:
        // 星宇塊、繁櫻塊、繁櫻水晶塊、繁櫻珍珠塊：僅保留使用 9 個對應普通物品的合成表
        packing3x3(ModBlocks.ASTRAL_BLOCK.get(), ModItems.ASTRAL_INGOT.get(), output);
        packing3x3(ModBlocks.SAKURA_BLOCK.get(), ModItems.SAKURA_INGOT.get(), output);
        packing3x3(ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModItems.SAKURA_CRYSTAL.get(), output);
        packing3x3(ModBlocks.SAKURA_PEARL_BLOCK.get(), ModItems.SAKURA_PEARL.get(), output);

        // 霜華靈髓 ⇄ 霜華靈髓塊
        packing3x3(ModBlocks.GLACIAL_PRISM_BLOCK.get(), ModItems.GLACIAL_PRISM.get(), output);
        unpacking3x3(ModItems.GLACIAL_PRISM.get(), ModBlocks.GLACIAL_PRISM_BLOCK.get(), output);

        // 星宇粒、繁櫻粒：僅保留使用 1 個對應普通物品分解的合成表
        unpacking3x3(ModItems.ASTRAL_NUGGET.get(), ModItems.ASTRAL_INGOT.get(), output);
        unpacking3x3(ModItems.SAKURA_NUGGET.get(), ModItems.SAKURA_INGOT.get(), output);

        // 凝能繁櫻錠 ⇄ 凝能繁櫻塊
        packing3x3(ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), ModItems.GALVANIZED_SAKURA_INGOT.get(), output);
        unpacking3x3(ModItems.GALVANIZED_SAKURA_INGOT.get(), ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), output);

        // 輝光星宇錠 ⇄ 輝光星宇塊
        packing3x3(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), output);
        unpacking3x3(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), output);

        // 繁櫻幻憶合金粒 ⇄ 繁櫻幻憶合金 ⇄ 繁櫻幻憶塊
        packing3x3(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.NUGGETS_SAKURA_MEMORIAL, output);
        unpacking3x3(ModItems.SAKURA_MEMORIAL_NUGGET.get(), ModTags.Items.INGOTS_SAKURA_MEMORIAL, output);
        packing3x3(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), ModTags.Items.INGOTS_SAKURA_MEMORIAL, output);
        unpacking3x3(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.STORAGE_BLOCKS_SAKURA_MEMORIAL, output);

        // 粉 ⇄ 錠/水晶/珍珠 (原版燒煉；Mekanism/MekMM 條件配方位於 src/main/resources/data/sakuramemorial/recipe/mekanism/)
        smelting(ModItems.SAKURA_INGOT.get(), ModTags.Items.DUSTS_SAKURA, output, 0.7f, 200);
        blasting(ModItems.SAKURA_INGOT.get(), ModTags.Items.DUSTS_SAKURA, output, 0.7f, 100);
        smelting(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.DUSTS_SAKURA_MEMORIAL, output, 0.7f, 200);
        blasting(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.DUSTS_SAKURA_MEMORIAL, output, 0.7f, 100);
    }

    private void buildStage1CraftingRecipes(RecipeOutput output) {
        // 1. 材料與機器工作台合成表 (B 節)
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
                .define('M', ModItems.BLANK_MODULE.get())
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

        // 22b. 繁櫻凝能儀 (Sakura Galvanizer)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_GALVANIZER.get())
                .pattern("IGI").pattern("ECE").pattern("IGI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .define('G', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:charger")))
                .define('E', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:energy_cell")))
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_galvanizer"));

        // 22b2. 繁櫻匠作站 (Sakura Forger)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_FORGER.get())
                .pattern("IBI").pattern("ACA").pattern("IMI")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('B', ModItems.BLANK_MODULE.get())
                .define('A', Items.ANVIL)
                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                .define('M', Items.CRAFTING_TABLE)
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_forger"));

        // 繁櫻占位符 (16x): CCC / CSC / CCC (S = 繁櫻塊, C = #c:coins)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.SAKURA_PLACEHOLDER.get(), 16)
                .pattern("CCC").pattern("CSC").pattern("CCC")
                .define('C', ModTags.Items.COINS)
                .define('S', ModBlocks.SAKURA_BLOCK.get())
                .unlockedBy("has_sakura_block", has(ModBlocks.SAKURA_BLOCK.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_placeholder"));

        // 繁櫻幻憶卡: CCC / CMC / CCC (C = 繁櫻水晶, M = AE2 記憶卡)
        net.minecraft.world.item.Item ae2MemoryCard = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:memory_card"));
        if (ae2MemoryCard != Items.AIR) {
            net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.TOOLS, ModItems.SAKURA_MEMORIAL_CARD.get())
                    .pattern("CCC").pattern("CMC").pattern("CCC")
                    .define('C', ModItems.SAKURA_CRYSTAL.get())
                    .define('M', ae2MemoryCard)
                    .unlockedBy("has_sakura_crystal", has(ModItems.SAKURA_CRYSTAL.get()))
                    .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_memorial_card"));
        }

        // 隱藏機器 NBT 清空配方（CustomRecipe，JEI 預設不顯示）
        net.minecraft.data.recipes.SpecialRecipeBuilder.special(com.loliprincessnina.sakuramemorial.recipe.ClearMachineNbtRecipe::new)
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/clear_machine_nbt"));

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

        // 22c2. 繁櫻混合儀 (Sakura Mixer)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_MIXER.get())
                .pattern("IBI").pattern("GCG").pattern("ITI")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                .define('B', Items.BREWING_STAND)
                .define('G', Items.GLASS_BOTTLE)
                .define('T', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:sky_stone_tank")))
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_mixer"));

        // 22c3. 繁櫻灌裝站 (Sakura Bottling Station)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_BOTTLING_STATION.get())
                .pattern("IBI").pattern("GCG").pattern("ITI")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                .define('B', Items.BUCKET)
                .define('G', Items.GLASS_BOTTLE)
                .define('T', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:sky_stone_tank")))
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_bottling_station"));

        // 22c4. 繁櫻汐影儀 (Sakura Tideveil)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_TIDEVEIL.get())
                .pattern("IRI").pattern("WCG").pattern("ITI")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                .define('R', Items.FISHING_ROD)
                .define('W', Items.WATER_BUCKET)
                .define('G', Items.COD)
                .define('T', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:sky_stone_tank")))
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_tideveil"));

        // 22c5. 繁櫻共鳴儀 (Sakura Harmonizer)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_HARMONIZER.get())
                .pattern("IPI").pattern("ACA").pattern("ISI")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                .define('P', ModItems.SAKURA_PEARL.get())
                .define('A', Items.AMETHYST_SHARD)
                .define('S', Items.BOOKSHELF)
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_harmonizer"));

        // 22c6. 繁櫻百匯儀 (Sakura Emporium)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_EMPORIUM.get())
                .pattern("IEI").pattern("BCM").pattern("IEI")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                .define('E', Items.EMERALD_BLOCK)
                .define('B', Items.BELL)
                .define('M', ModItems.BLANK_MODULE.get())
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_emporium"));

        // 22c7. 繁櫻碎星儀 (Sakura Starbreaker)
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_STARBREAKER.get())
                .pattern("IPI").pattern("ACA").pattern("ISI")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                .define('P', Items.DIAMOND_PICKAXE)
                .define('A', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:annihilation_core")))
                .define('S', Items.DIAMOND_SHOVEL)
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_starbreaker"));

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
        upgradeCardSurround(output, "crafting/absolute_sakura_memorial_energy_cell",
                ModBlocks.ABSOLUTE_SAKURA_MEMORIAL_ENERGY_CELL.get(), ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), ModBlocks.ULTIMATE_SAKURA_MEMORIAL_ENERGY_CELL.get());
        upgradeCardSurround(output, "crafting/supreme_sakura_memorial_energy_cell",
                ModBlocks.SUPREME_SAKURA_MEMORIAL_ENERGY_CELL.get(), ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), ModBlocks.ABSOLUTE_SAKURA_MEMORIAL_ENERGY_CELL.get());
        upgradeCardSurround(output, "crafting/cosmic_sakura_memorial_energy_cell",
                ModBlocks.COSMIC_SAKURA_MEMORIAL_ENERGY_CELL.get(), ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), ModBlocks.SUPREME_SAKURA_MEMORIAL_ENERGY_CELL.get());
        upgradeCardSurround(output, "crafting/infinite_sakura_memorial_energy_cell",
                ModBlocks.INFINITE_SAKURA_MEMORIAL_ENERGY_CELL.get(), ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), ModBlocks.COSMIC_SAKURA_MEMORIAL_ENERGY_CELL.get());

        // 23. 繁櫻幻憶驅動器
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_MEMORIAL_DRIVE.get())
                .pattern("IDI").pattern("DCD").pattern("IDI")
                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('C', ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get())
                .define('D', net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:drive")))
                .unlockedBy("has_core", has(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/sakura_memorial_drive"));

        // 幻憶手杖: 00M / 0A0 / A00
        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.TOOLS, ModItems.MEMORIAL_STAFF.get())
                .pattern("  M").pattern(" A ").pattern("A  ")
                .define('A', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                .define('M', ModItems.SAKURA_MEMORIAL_ALLOY.get())
                .unlockedBy("has_sakura_memorial_alloy", has(ModItems.SAKURA_MEMORIAL_ALLOY.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/memorial_staff"));

        net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.BLANK_MODULE.get())
                .pattern(" I ").pattern("ICI").pattern(" I ")
                .define('I', ModItems.ASTRAL_INGOT.get())
                .define('C', ModItems.SAKURA_INGOT.get())
                .unlockedBy("has_astral_ingot", has(ModItems.ASTRAL_INGOT.get()))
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

        shapelessRecipe(output, "crafting/blank_sakura_card", ModItems.BLANK_SAKURA_CARD.get(), basicCard, 1, ModItems.SAKURA_INGOT.get(), 4);
        shapelessRecipe(output, "crafting/blank_sakura_memorial_card", ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), advCard, 1, ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 4);

        // 基礎升級卡：空白繁櫻卡 + 對應原版 AE2 升級卡（容量卡為空白繁櫻幻憶卡 + AE2 容量卡 + 潛影殼）
        shapelessRecipe(output, "crafting/basic_acceleration_card", ModItems.BASIC_ACCELERATION_CARD.get(), ModItems.BLANK_SAKURA_CARD.get(), 1, speedCard, 1);
        shapelessRecipe(output, "crafting/basic_energy_card", ModItems.BASIC_ENERGY_CARD.get(), ModItems.BLANK_SAKURA_CARD.get(), 1, energyCard, 1);
        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.BASIC_CAPACITY_CARD.get())
                .requires(ModItems.BLANK_SAKURA_MEMORIAL_CARD.get())
                .requires(capacityCard)
                .requires(Items.SHULKER_SHELL)
                .unlockedBy("has_blank_sakura_memorial_card", has(ModItems.BLANK_SAKURA_MEMORIAL_CARD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/basic_capacity_card"));

        // 全系列進階升級卡：1 張空白繁櫻幻憶卡（置中） + 8 張低一級對應升級卡
        upgradeCardSurround(output, "crafting/advanced_acceleration_card", ModItems.ADVANCED_ACCELERATION_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.BASIC_ACCELERATION_CARD.get());
        upgradeCardSurround(output, "crafting/elite_acceleration_card", ModItems.ELITE_ACCELERATION_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ADVANCED_ACCELERATION_CARD.get());
        upgradeCardSurround(output, "crafting/ultimate_acceleration_card", ModItems.ULTIMATE_ACCELERATION_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ELITE_ACCELERATION_CARD.get());
        upgradeCardSurround(output, "crafting/absolute_acceleration_card", ModItems.ABSOLUTE_ACCELERATION_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ULTIMATE_ACCELERATION_CARD.get());
        upgradeCardSurround(output, "crafting/supreme_acceleration_card", ModItems.SUPREME_ACCELERATION_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ABSOLUTE_ACCELERATION_CARD.get());
        upgradeCardSurround(output, "crafting/cosmic_acceleration_card", ModItems.COSMIC_ACCELERATION_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.SUPREME_ACCELERATION_CARD.get());
        upgradeCardSurround(output, "crafting/infinite_acceleration_card", ModItems.INFINITE_ACCELERATION_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.COSMIC_ACCELERATION_CARD.get());

        upgradeCardSurround(output, "crafting/advanced_energy_card", ModItems.ADVANCED_ENERGY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.BASIC_ENERGY_CARD.get());
        upgradeCardSurround(output, "crafting/elite_energy_card", ModItems.ELITE_ENERGY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ADVANCED_ENERGY_CARD.get());
        upgradeCardSurround(output, "crafting/ultimate_energy_card", ModItems.ULTIMATE_ENERGY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ELITE_ENERGY_CARD.get());
        upgradeCardSurround(output, "crafting/absolute_energy_card", ModItems.ABSOLUTE_ENERGY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ULTIMATE_ENERGY_CARD.get());
        upgradeCardSurround(output, "crafting/supreme_energy_card", ModItems.SUPREME_ENERGY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ABSOLUTE_ENERGY_CARD.get());
        upgradeCardSurround(output, "crafting/cosmic_energy_card", ModItems.COSMIC_ENERGY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.SUPREME_ENERGY_CARD.get());
        upgradeCardSurround(output, "crafting/infinite_energy_card", ModItems.INFINITE_ENERGY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.COSMIC_ENERGY_CARD.get());

        upgradeCardSurround(output, "crafting/advanced_capacity_card", ModItems.ADVANCED_CAPACITY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.BASIC_CAPACITY_CARD.get());
        upgradeCardSurround(output, "crafting/elite_capacity_card", ModItems.ELITE_CAPACITY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ADVANCED_CAPACITY_CARD.get());
        upgradeCardSurround(output, "crafting/ultimate_capacity_card", ModItems.ULTIMATE_CAPACITY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ELITE_CAPACITY_CARD.get());
        upgradeCardSurround(output, "crafting/absolute_capacity_card", ModItems.ABSOLUTE_CAPACITY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ULTIMATE_CAPACITY_CARD.get());
        upgradeCardSurround(output, "crafting/supreme_capacity_card", ModItems.SUPREME_CAPACITY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ABSOLUTE_CAPACITY_CARD.get());
        upgradeCardSurround(output, "crafting/cosmic_capacity_card", ModItems.COSMIC_CAPACITY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.SUPREME_CAPACITY_CARD.get());
        upgradeCardSurround(output, "crafting/infinite_capacity_card", ModItems.INFINITE_CAPACITY_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.COSMIC_CAPACITY_CARD.get());

        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.BASIC_PARALLEL_CARD.get())
                .requires(ModItems.BLANK_SAKURA_MEMORIAL_CARD.get()).requires(Items.HEART_OF_THE_SEA).requires(Items.NETHER_STAR).requires(Items.END_CRYSTAL)
                .unlockedBy("has_blank_sakura_memorial_card", has(ModItems.BLANK_SAKURA_MEMORIAL_CARD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/basic_parallel_card"));
        upgradeCardSurround(output, "crafting/advanced_parallel_card", ModItems.ADVANCED_PARALLEL_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.BASIC_PARALLEL_CARD.get());
        upgradeCardSurround(output, "crafting/elite_parallel_card", ModItems.ELITE_PARALLEL_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ADVANCED_PARALLEL_CARD.get());
        upgradeCardSurround(output, "crafting/ultimate_parallel_card", ModItems.ULTIMATE_PARALLEL_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ELITE_PARALLEL_CARD.get());
        upgradeCardSurround(output, "crafting/absolute_parallel_card", ModItems.ABSOLUTE_PARALLEL_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ULTIMATE_PARALLEL_CARD.get());
        upgradeCardSurround(output, "crafting/supreme_parallel_card", ModItems.SUPREME_PARALLEL_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.ABSOLUTE_PARALLEL_CARD.get());
        upgradeCardSurround(output, "crafting/cosmic_parallel_card", ModItems.COSMIC_PARALLEL_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.SUPREME_PARALLEL_CARD.get());
        upgradeCardSurround(output, "crafting/infinite_parallel_card", ModItems.INFINITE_PARALLEL_CARD.get(), ModItems.BLANK_SAKURA_MEMORIAL_CARD.get(), ModItems.COSMIC_PARALLEL_CARD.get());

        net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.AE_OUTPUT_CARD.get())
                .requires(ModItems.BLANK_SAKURA_MEMORIAL_CARD.get())
                .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:wireless_receiver")))
                .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:wireless_booster")), 4)
                .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:storage_bus")))
                .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:interface")))
                .unlockedBy("has_blank_sakura_memorial_card", has(ModItems.BLANK_SAKURA_MEMORIAL_CARD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/ae_output_card"));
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
                                    ResourceLocation castGroup) {
        addPhasorMeltOnly(output, name, solid, fluid, amountMb);
        addPhasorCastOnly(output, name, solid, fluid, amountMb, castGroup);
    }

    private void addPhasorCastOnly(RecipeOutput output, String name, net.minecraft.world.level.ItemLike solid,
                                   net.minecraft.world.level.material.Fluid fluid, int amountMb,
                                   ResourceLocation castGroup) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(castGroup)
                .fluidInput(fluid, amountMb)
                .output(solid, 1)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/cast_" + name));
    }

    private void addPhasorMeltOnly(RecipeOutput output, String name, net.minecraft.world.level.ItemLike solid,
                                   net.minecraft.world.level.material.Fluid fluid, int amountMb) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                .recipeGroup(ModuleRecipeGroups.MELTING)
                .input(solid, 1)
                .fluidOutput(fluid, amountMb)
                .energy(1000.0).time(60)
                .save(output, machineRecipeId("phasor/melt_" + name));
    }

    private void addCoinStampIngot(RecipeOutput output, String name, net.minecraft.tags.TagKey<net.minecraft.world.item.Item> inputTag,
                                   net.minecraft.world.level.ItemLike coin) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .recipeGroup(ModuleRecipeGroups.COIN_MOLD)
                .input(inputTag, 1)
                .output(coin, 3)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("synthesizer/coin_" + name + "_from_ingot"));
    }

    private void addCoinStampNugget(RecipeOutput output, String name, net.minecraft.tags.TagKey<net.minecraft.world.item.Item> nuggetTag,
                                    net.minecraft.world.level.ItemLike coin) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                .recipeGroup(ModuleRecipeGroups.COIN_MOLD)
                .input(nuggetTag, 3)
                .output(coin, 1)
                .energy(800.0).time(60)
                .save(output, machineRecipeId("synthesizer/coin_" + name + "_from_nugget"));
    }

    private void addBuddingDyeRecipe(RecipeOutput output, String tier, String ae2BuddingId,
                                     net.minecraft.world.level.ItemLike result) {
        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                .recipeGroup(ModuleRecipeGroups.DYEING)
                .input(ModTags.Items.DYES_SAKURA, 1)
                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation.parse(ae2BuddingId)), 1)
                .output(result, 1)
                .energy(2000.0).time(100)
                .save(output, machineRecipeId("refluentor/dye_" + tier + "_budding_sakura_crystal"));
    }
}