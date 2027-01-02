package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.util.ModTags;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.Tags;

import java.util.concurrent.CompletableFuture;

import static com.sakurarina.sakuramemorial.datagen.ModRecipeHelper.*;

public class ModRecipeProvider extends RecipeProvider {

        public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
                super(output, lookupProvider);
        }

        @Override
        protected void buildRecipes(RecipeOutput output) {
                buildModSpecificRecipes(output);
                buildStage1CraftingRecipes(output);
                buildMoldStonecuttingRecipes(output);
                buildDecorativeAndMonolithRecipes(output);
                buildMachineRecipes(output);
                buildAliceWonderlandRecipes(output);
        }

        /**
         * 13 mold-like modules cut from
         * {@code filled(recipe_group = sakuramemorial:solidification)} via Stonecutter.
         * Uses {@link net.neoforged.neoforge.common.crafting.DataComponentIngredient}
         * to strictly validate the
         * {@code recipe_group} component, preventing unconfigured or unrelated
         * {@code filled} modules from cutting molds.
         */
        private void buildDecorativeAndMonolithRecipes(RecipeOutput output) {
                // 1. Stonecutter decorative variants (irreversible, pure decorative: Slabs
                // 1->2, Panes 1->4, others 1->1)
                // Glacial Prism Block variants
                addStonecut(output, ModBlocks.GLACIAL_PRISM_BLOCK.get(), ModBlocks.GLACIAL_PRISM_LAMP.get(), 1);
                addStonecut(output, ModBlocks.GLACIAL_PRISM_BLOCK.get(), ModBlocks.GLACIAL_PRISM_PILLAR.get(), 1);
                addStonecut(output, ModBlocks.GLACIAL_PRISM_BLOCK.get(), ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK.get(),
                                1);
                addStonecut(output, ModBlocks.GLACIAL_PRISM_BLOCK.get(), ModBlocks.GLACIAL_PRISM_STAIRS.get(), 1);
                addStonecut(output, ModBlocks.GLACIAL_PRISM_BLOCK.get(), ModBlocks.GLACIAL_PRISM_SLAB.get(), 2);
                addStonecut(output, ModBlocks.GLACIAL_PRISM_BLOCK.get(), ModBlocks.GLACIAL_PRISM_WALL.get(), 1);

                // Sakura Block variants
                addStonecut(output, ModBlocks.SAKURA_BLOCK.get(), ModBlocks.SAKURA_TILES.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_BLOCK.get(), ModBlocks.CRACKED_SAKURA_TILES.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_BLOCK.get(), ModBlocks.SAKURA_PILLAR.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_BLOCK.get(), ModBlocks.CHISELED_SAKURA_BLOCK.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_BLOCK.get(), ModBlocks.SAKURA_STAIRS.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_BLOCK.get(), ModBlocks.SAKURA_SLAB.get(), 2);
                addStonecut(output, ModBlocks.SAKURA_BLOCK.get(), ModBlocks.SAKURA_WALL.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_BLOCK.get(), ModBlocks.SAKURA_TRAPDOOR.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_BLOCK.get(), ModBlocks.SAKURA_DOOR.get(), 1);

                // Sakura Crystal Block variants
                addStonecut(output, ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModBlocks.SAKURA_CRYSTAL_TILES.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModBlocks.SAKURA_CRYSTAL_PILLAR.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModBlocks.CHISELED_SAKURA_CRYSTAL_BLOCK.get(),
                                1);
                addStonecut(output, ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModBlocks.SAKURA_CRYSTAL_STAIRS.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModBlocks.SAKURA_CRYSTAL_SLAB.get(), 2);
                addStonecut(output, ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModBlocks.SAKURA_CRYSTAL_FENCE.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModBlocks.SAKURA_CRYSTAL_FENCE_GATE.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), ModBlocks.SAKURA_CRYSTAL_WALL.get(), 1);

                // Sakura Pearl Block variants
                addStonecut(output, ModBlocks.SAKURA_PEARL_BLOCK.get(), ModBlocks.SAKURA_PEARL_TILES.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_PEARL_BLOCK.get(), ModBlocks.SAKURA_PEARL_PILLAR.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_PEARL_BLOCK.get(), ModBlocks.CHISELED_SAKURA_PEARL_BLOCK.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_PEARL_BLOCK.get(), ModBlocks.SAKURA_PEARL_STAIRS.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_PEARL_BLOCK.get(), ModBlocks.SAKURA_PEARL_SLAB.get(), 2);
                addStonecut(output, ModBlocks.SAKURA_PEARL_BLOCK.get(), ModBlocks.SAKURA_PEARL_FENCE.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_PEARL_BLOCK.get(), ModBlocks.SAKURA_PEARL_FENCE_GATE.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_PEARL_BLOCK.get(), ModBlocks.SAKURA_PEARL_WALL.get(), 1);

                // Astral Block variants
                addStonecut(output, ModBlocks.ASTRAL_BLOCK.get(), ModBlocks.ASTRAL_TILES.get(), 1);
                addStonecut(output, ModBlocks.ASTRAL_BLOCK.get(), ModBlocks.CRACKED_ASTRAL_TILES.get(), 1);
                addStonecut(output, ModBlocks.ASTRAL_BLOCK.get(), ModBlocks.ASTRAL_PILLAR.get(), 1);
                addStonecut(output, ModBlocks.ASTRAL_BLOCK.get(), ModBlocks.CHISELED_ASTRAL_BLOCK.get(), 1);
                addStonecut(output, ModBlocks.ASTRAL_BLOCK.get(), ModBlocks.ASTRAL_STAIRS.get(), 1);
                addStonecut(output, ModBlocks.ASTRAL_BLOCK.get(), ModBlocks.ASTRAL_SLAB.get(), 2);
                addStonecut(output, ModBlocks.ASTRAL_BLOCK.get(), ModBlocks.ASTRAL_WALL.get(), 1);
                addStonecut(output, ModBlocks.ASTRAL_BLOCK.get(), ModBlocks.ASTRAL_TRAPDOOR.get(), 1);
                addStonecut(output, ModBlocks.ASTRAL_BLOCK.get(), ModBlocks.ASTRAL_DOOR.get(), 1);

                // Sakura Riuri variants
                addStonecut(output, ModBlocks.SAKURA_RIURI.get(), ModBlocks.SAKURA_RIURI_PANE.get(), 4);
                addStonecut(output, ModBlocks.SAKURA_RIURI.get(), ModBlocks.SAKURA_RIURI_TRAPDOOR.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_RIURI.get(), ModBlocks.SAKURA_RIURI_DOOR.get(), 1);

                // Sakura Memorial Riuri variants
                addStonecut(output, ModBlocks.SAKURA_MEMORIAL_RIURI.get(), ModBlocks.SAKURA_MEMORIAL_RIURI_PANE.get(),
                                4);
                addStonecut(output, ModBlocks.SAKURA_MEMORIAL_RIURI.get(),
                                ModBlocks.SAKURA_MEMORIAL_RIURI_TRAPDOOR.get(), 1);
                addStonecut(output, ModBlocks.SAKURA_MEMORIAL_RIURI.get(), ModBlocks.SAKURA_MEMORIAL_RIURI_DOOR.get(),
                                1);

                // 2. Astral Pedestal: S G S / 0 A 0 / 0 A 0
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.DECORATIONS,
                                ModBlocks.ASTRAL_PEDESTAL.get())
                                .pattern("SGS")
                                .pattern(" A ")
                                .pattern(" A ")
                                .define('S', ModBlocks.ASTRAL_SLAB.get())
                                .define('G', ModBlocks.SAKURA_MEMORIAL_RIURI.get())
                                .define('A', ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get())
                                .unlockedBy("has_enlightened_astral_block",
                                                has(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/astral_pedestal"));

                // 3. Three Ambient Monoliths: 0 C 0 / 0 P 0 / 0 P 0
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.DECORATIONS,
                                ModBlocks.SAKURA_MONOLITH.get())
                                .pattern(" C ")
                                .pattern(" P ")
                                .pattern(" P ")
                                .define('C', ModItems.SAKURA_CRYSTAL.get())
                                .define('P', ModBlocks.SAKURA_CRYSTAL_PILLAR.get())
                                .unlockedBy("has_sakura_crystal_pillar", has(ModBlocks.SAKURA_CRYSTAL_PILLAR.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_monolith"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.DECORATIONS,
                                ModBlocks.FROST_MONOLITH.get())
                                .pattern(" C ")
                                .pattern(" P ")
                                .pattern(" P ")
                                .define('C', ModItems.GLACIAL_PRISM.get())
                                .define('P', ModBlocks.GLACIAL_PRISM_PILLAR.get())
                                .unlockedBy("has_glacial_prism_pillar", has(ModBlocks.GLACIAL_PRISM_PILLAR.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/frost_monolith"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.DECORATIONS,
                                ModBlocks.STARDUST_MONOLITH.get())
                                .pattern(" C ")
                                .pattern(" P ")
                                .pattern(" P ")
                                .define('C', ModItems.ASTRAL_DUST.get())
                                .define('P', ModBlocks.ASTRAL_PILLAR.get())
                                .unlockedBy("has_astral_pillar", has(ModBlocks.ASTRAL_PILLAR.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/stardust_monolith"));
        }

        private void addStonecut(
                        RecipeOutput output,
                        net.minecraft.world.level.ItemLike baseBlock,
                        net.minecraft.world.level.ItemLike variantBlock,
                        int count) {
                String targetPath = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(variantBlock.asItem())
                                .getPath();
                String basePath = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(baseBlock.asItem())
                                .getPath();
                net.minecraft.data.recipes.SingleItemRecipeBuilder.stonecutting(
                                net.minecraft.world.item.crafting.Ingredient.of(baseBlock),
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS,
                                variantBlock,
                                count)
                                .unlockedBy("has_" + basePath, has(baseBlock))
                                .save(output, ResourceLocation.fromNamespaceAndPath(
                                                SakuraMemorial.MOD_ID,
                                                "stonecutting/" + targetPath + "_from_" + basePath));
        }

        private void buildMoldStonecuttingRecipes(RecipeOutput output) {
                net.minecraft.world.item.crafting.Ingredient solidificationModule = ModuleRecipeGroups
                                .ingredientOf(ModuleRecipeGroups.SOLIDIFICATION);
                for (ResourceLocation moldGroup : ModuleRecipeGroups.ALL_MOLD_GROUPS) {
                        net.minecraft.world.item.crafting.StonecutterRecipe recipe = new net.minecraft.world.item.crafting.StonecutterRecipe(
                                        "",
                                        solidificationModule,
                                        ModuleRecipeGroups.createFilled(moldGroup));
                        output.accept(
                                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                        "stonecutting/" + moldGroup.getPath()),
                                        recipe,
                                        null);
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

                // Magma & Slime bidirectional melting (Melting Module) <-> casting (Ball Mold /
                // Block Mold)
                addPhasorFluidPair(output, "magma_cream", Items.MAGMA_CREAM, ModFluids.MAGMA.source().get(), 250,
                                ModuleRecipeGroups.BALL_MOLD);
                addPhasorFluidPair(output, "magma_block", Items.MAGMA_BLOCK, ModFluids.MAGMA.source().get(), 1000,
                                ModuleRecipeGroups.BLOCK_MOLD);
                addPhasorFluidPair(output, "slime_ball", Items.SLIME_BALL, ModFluids.SLIME.source().get(), 250,
                                ModuleRecipeGroups.BALL_MOLD);
                addPhasorFluidPair(output, "slime_block", Items.SLIME_BLOCK, ModFluids.SLIME.source().get(), 2250,
                                ModuleRecipeGroups.BLOCK_MOLD);

                // Glacial Aether (Irreversible melting only: 1,000 mB per prism/dust, 9,000 mB
                // per block)
                addPhasorMeltOnly(output, "glacial_prism", ModItems.GLACIAL_PRISM.get(),
                                ModFluids.GLACIAL_AETHER.source().get(), 1000);
                addPhasorMeltOnly(output, "glacial_dust", ModItems.GLACIAL_DUST.get(),
                                ModFluids.GLACIAL_AETHER.source().get(), 1000);
                addPhasorMeltOnly(output, "glacial_prism_block", ModBlocks.GLACIAL_PRISM_BLOCK.get(),
                                ModFluids.GLACIAL_AETHER.source().get(), 9000);

                // Mod's 3 Molten Fluids (90 mB/ingot: 10 mB nugget, 30 mB coin, 90 mB
                // ingot/dust, 810 mB block)
                // 1) Molten Sakura (Sakura Crystal series is intentionally NOT meltable into or
                // castable from Molten Sakura)
                addPhasorFluidPair(output, "sakura_nugget", ModItems.SAKURA_NUGGET.get(),
                                ModFluids.MOLTEN_SAKURA.source().get(), 10, ModuleRecipeGroups.NUGGET_MOLD);
                addPhasorFluidPair(output, "sakura_coin", ModItems.SAKURA_COIN.get(),
                                ModFluids.MOLTEN_SAKURA.source().get(), 30, ModuleRecipeGroups.COIN_MOLD);
                addPhasorFluidPair(output, "sakura_ingot", ModItems.SAKURA_INGOT.get(),
                                ModFluids.MOLTEN_SAKURA.source().get(), 90, ModuleRecipeGroups.INGOT_MOLD);
                addPhasorFluidPair(output, "sakura_block", ModBlocks.SAKURA_BLOCK.get(),
                                ModFluids.MOLTEN_SAKURA.source().get(), 810, ModuleRecipeGroups.BLOCK_MOLD);
                addPhasorMeltOnly(output, "sakura_dust", ModItems.SAKURA_DUST.get(),
                                ModFluids.MOLTEN_SAKURA.source().get(), 90);

                // 2) Molten Astral (Astral Dust is intentionally NOT meltable directly into
                // Molten Astral)
                addPhasorFluidPair(output, "astral_nugget", ModItems.ASTRAL_NUGGET.get(),
                                ModFluids.MOLTEN_ASTRAL.source().get(), 10, ModuleRecipeGroups.NUGGET_MOLD);
                addPhasorFluidPair(output, "astral_ingot", ModItems.ASTRAL_INGOT.get(),
                                ModFluids.MOLTEN_ASTRAL.source().get(), 90, ModuleRecipeGroups.INGOT_MOLD);
                addPhasorFluidPair(output, "astral_block", ModBlocks.ASTRAL_BLOCK.get(),
                                ModFluids.MOLTEN_ASTRAL.source().get(), 810, ModuleRecipeGroups.BLOCK_MOLD);

                // 3) Molten Sakura Memorial
                addPhasorFluidPair(output, "sakura_memorial_nugget", ModItems.SAKURA_MEMORIAL_NUGGET.get(),
                                ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 10, ModuleRecipeGroups.NUGGET_MOLD);
                addPhasorFluidPair(output, "sakura_memorial_coin", ModItems.SAKURA_MEMORIAL_COIN.get(),
                                ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 30, ModuleRecipeGroups.COIN_MOLD);
                addPhasorFluidPair(output, "sakura_memorial_alloy", ModItems.SAKURA_MEMORIAL_ALLOY.get(),
                                ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 90, ModuleRecipeGroups.INGOT_MOLD);
                addPhasorFluidPair(output, "sakura_memorial_block", ModBlocks.SAKURA_MEMORIAL_BLOCK.get(),
                                ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 810, ModuleRecipeGroups.BLOCK_MOLD);
                addPhasorMeltOnly(output, "sakura_memorial_dust", ModItems.SAKURA_MEMORIAL_DUST.get(),
                                ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 90);

                // ====== 2. Sakura Calciner (繁櫻鍛冶儀) ======
                // No custom recipes: Calciner strictly executes vanilla Smelting / Blasting /
                // Smoking / Campfire recipes (10 AE/tick)

                // ====== 3. Sakura Germinator (繁櫻培育儀) ======
                // Budding crystals and plant cultivation are both dynamically driven
                // (CrystalGrowthRegistry & PlantCultivationRegistry)

                // ====== 4. Sakura Collapsor (繁櫻坍縮儀) ======
                // Strictly runs its 3 fixed recipes in code (Matter Ball / Singularity / Data
                // Energistics Singularity Block)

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

                // Coin Mold solid stamping recipes (1 ingot/gem -> 3 coins, 3 nuggets -> 1
                // coin; ordered strictly by tier)
                addCoinStampIngot(output, "copper", Tags.Items.INGOTS_COPPER, ModItems.COPPER_COIN.get());
                addCoinStampIngot(output, "iron", Tags.Items.INGOTS_IRON, ModItems.IRON_COIN.get());
                addCoinStampIngot(output, "gold", Tags.Items.INGOTS_GOLD, ModItems.GOLD_COIN.get());
                addCoinStampIngot(output, "sakura", ModTags.Items.INGOTS_SAKURA, ModItems.SAKURA_COIN.get());
                addCoinStampIngot(output, "diamond", Tags.Items.GEMS_DIAMOND, ModItems.DIAMOND_COIN.get());
                addCoinStampIngot(output, "glacial", ModTags.Items.GEMS_GLACIAL_PRISM, ModItems.GLACIAL_COIN.get());
                addCoinStampIngot(output, "netherite", Tags.Items.INGOTS_NETHERITE, ModItems.NETHERITE_COIN.get());
                addCoinStampIngot(output, "sakura_memorial", ModTags.Items.INGOTS_SAKURA_MEMORIAL,
                                ModItems.SAKURA_MEMORIAL_COIN.get());
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                                .recipeGroup(ModuleRecipeGroups.COIN_MOLD)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_MATTER.get(), 16)
                                .output(ModItems.MIRACLE_COIN.get(), 16)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("synthesizer/coin_miracle_from_relic"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                                .recipeGroup(ModuleRecipeGroups.COIN_MOLD)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 1)
                                .output(ModItems.FATHOMLESS_COIN.get(), 3)
                                .energy(3200.0).time(100)
                                .save(output, machineRecipeId("synthesizer/coin_fathomless_from_ingot"));

                addCoinStampNugget(output, "iron", Tags.Items.NUGGETS_IRON, ModItems.IRON_COIN.get());
                addCoinStampNugget(output, "gold", Tags.Items.NUGGETS_GOLD, ModItems.GOLD_COIN.get());
                addCoinStampNugget(output, "sakura", ModTags.Items.NUGGETS_SAKURA, ModItems.SAKURA_COIN.get());
                addCoinStampNugget(output, "sakura_memorial", ModTags.Items.NUGGETS_SAKURA_MEMORIAL,
                                ModItems.SAKURA_MEMORIAL_COIN.get());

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

                // Underground Wonderland Ores (Sakura & Astral -> 2x Dust; Glacial -> 2x Prism like Diamond Ore)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                                .input(ModBlocks.SAKURA_ORE.get(), 1)
                                .output(ModItems.SAKURA_DUST.get(), 2)
                                .energy(AE).time(TICKS)
                                .save(output, machineRecipeId("disintegrator/sakura_dust_from_ore"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                                .input(ModBlocks.GLACIAL_ORE.get(), 1)
                                .output(ModItems.GLACIAL_PRISM.get(), 2)
                                .energy(AE).time(TICKS)
                                .save(output, machineRecipeId("disintegrator/glacial_prism_from_ore"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                                .input(ModBlocks.ASTRAL_ORE.get(), 1)
                                .output(ModItems.ASTRAL_DUST.get(), 2)
                                .energy(AE).time(TICKS)
                                .save(output, machineRecipeId("disintegrator/astral_dust_from_ore"));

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

                // Basic terrain & utility crushing chain: Cobblestone -> Gravel -> Dirt ->
                // Sand, Granite -> Red Sand, Sand -> Silicon, Flint -> Gunpowder
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                                .input(Items.COBBLESTONE, 1)
                                .output(Items.GRAVEL, 1)
                                .energy(800.0).time(60)
                                .save(output, machineRecipeId("disintegrator/gravel_from_cobblestone"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                                .input(Items.GRAVEL, 1)
                                .output(Items.DIRT, 1)
                                .energy(800.0).time(60)
                                .save(output, machineRecipeId("disintegrator/dirt_from_gravel"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                                .input(Items.DIRT, 1)
                                .output(Items.SAND, 1)
                                .energy(800.0).time(60)
                                .save(output, machineRecipeId("disintegrator/sand_from_dirt"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                                .input(Items.GRANITE, 1)
                                .output(Items.RED_SAND, 1)
                                .energy(800.0).time(60)
                                .save(output, machineRecipeId("disintegrator/red_sand_from_granite"));

                var ae2Silicon = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:silicon"));
                if (ae2Silicon != Items.AIR) {
                        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                                        .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                                        .input(Tags.Items.SANDS, 1)
                                        .output(ae2Silicon, 1)
                                        .energy(800.0).time(60)
                                        .save(output, machineRecipeId("disintegrator/silicon_from_sand"));
                }

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DISINTEGRATOR)
                                .recipeGroup(ModuleRecipeGroups.AE_CRUSHING)
                                .input(Items.FLINT, 1)
                                .output(Items.GUNPOWDER, 1)
                                .energy(800.0).time(60)
                                .save(output, machineRecipeId("disintegrator/gunpowder_from_flint"));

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

                // Block-tier bulk discount (4+4+4 galvanized blocks -> 1 Sakura Memorial Block
                // at 8x energy cost)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_POLYMERIZER)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(ModTags.Items.STORAGE_BLOCKS_GALVANIZED_SAKURA, 4)
                                .input(ModTags.Items.STORAGE_BLOCKS_GALVANIZED_SAKURA_CRYSTAL, 4)
                                .input(ModTags.Items.STORAGE_BLOCKS_GALVANIZED_SAKURA_PEARL, 4)
                                .output(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 1)
                                .energy(32_000.0).time(TICKS)
                                .save(output, machineRecipeId("polymerizer/sakura_memorial_block"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_POLYMERIZER)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(Items.BLUE_ICE, 1)
                                .input(Items.SNOW_BLOCK, 8)
                                .input(Items.SEA_LANTERN, 2)
                                .input(Tags.Items.DUSTS_REDSTONE, 8)
                                .output(ModItems.GLACIAL_PRISM.get(), 1)
                                .energy(4000.0).time(TICKS)
                                .save(output, machineRecipeId("polymerizer/glacial_prism"));

                // T2.5 Stardust Shard (星輝碎晶): transitions Glacial T2 -> Astral T3 (uses Water
                // so available before Phasor!)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_POLYMERIZER)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(Fluids.WATER, 500)
                                .input(ModItems.GLACIAL_PRISM.get(), 2)
                                .input(ModTags.Items.DUSTS_SAKURA_CRYSTAL, 4)
                                .input(Items.GLOWSTONE_DUST, 2)
                                .input(Items.QUARTZ, 2)
                                .output(ModItems.STARDUST_SHARD.get(), 4)
                                .energy(4000.0).time(120)
                                .save(output, machineRecipeId("polymerizer/stardust_shard"));

                // Suspicious Sand & Suspicious Gravel for Sakura Emporium Brush Archaeology
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_POLYMERIZER)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(Items.SAND, 64)
                                .input(Items.EMERALD, 64)
                                .output(Items.SUSPICIOUS_SAND, 16)
                                .energy(8000.0).time(TICKS)
                                .save(output, machineRecipeId("polymerizer/suspicious_sand"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_POLYMERIZER)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(Items.GRAVEL, 64)
                                .input(Items.DIAMOND, 64)
                                .output(Items.SUSPICIOUS_GRAVEL, 16)
                                .energy(8000.0).time(TICKS)
                                .save(output, machineRecipeId("polymerizer/suspicious_gravel"));

                // Frogspawn crafting recipe (for Sakura Emporium 1:1 Magma Cream -> any Froglight)
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, Items.FROGSPAWN, 1)
                                .pattern("SLS")
                                .pattern("LEL")
                                .pattern("SLS")
                                .define('S', Items.SLIME_BALL)
                                .define('L', Items.LILY_PAD)
                                .define('E', Items.EGG)
                                .unlockedBy("has_slime_ball", has(Items.SLIME_BALL))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/frogspawn"));

                // Tall Grass (2x Short Grass) & Large Fern (2x Fern)
                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.MISC, Items.TALL_GRASS, 1)
                                .requires(Items.SHORT_GRASS, 2)
                                .unlockedBy("has_short_grass", has(Items.SHORT_GRASS))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/tall_grass_from_short_grass"));

                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.MISC, Items.LARGE_FERN, 1)
                                .requires(Items.FERN, 2)
                                .unlockedBy("has_fern", has(Items.FERN))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/large_fern_from_fern"));

                // T1.5 Liquid Powder Snow (細雪流體) in Sakura Dreamweaver (replaces
                // iron-bucket-eating powder_snow_bucket!)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DREAMWEAVER)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(Fluids.WATER, 1000)
                                .input(Items.SNOW_BLOCK, 4)
                                .input(Items.PACKED_ICE, 2)
                                .fluidOutput(ModFluids.POWDER_SNOW.source().get(), 1000)
                                .energy(8_000.0).time(80)
                                .save(output, machineRecipeId("dreamweaver/powder_snow"));

                // T4.5 Memorial Folio (幻憶典頁) in Sakura Dreamweaver
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DREAMWEAVER)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 500)
                                .genericKeyInput(
                                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO,
                                                500L)
                                .input(Items.BOOK, 4)
                                .input(ModTags.Items.DUSTS_SAKURA_PEARL, 4)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 2)
                                .output(ModItems.MEMORIAL_FOLIO.get(), 4)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("dreamweaver/memorial_folio"));

                // T5 Liquid Memory (幻憶靈泉) in Sakura Dreamweaver
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DREAMWEAVER)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 4000)
                                .genericKeyInput(
                                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.SAKURA_MEMORIAL,
                                                1000L)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 2)
                                .input(ModTags.Items.DUSTS_SAKURA_PEARL, 4)
                                .fluidOutput(ModFluids.LIQUID_MEMORY.source().get(), 1000)
                                .energy(64_000.0).time(200)
                                .save(output, machineRecipeId("dreamweaver/liquid_memory"));

                // T0 Faith Relic: Acolyte's Devout Pact (初信·虔信聖契) in Sakura Dreamweaver
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DREAMWEAVER)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 2000)
                                .genericKeyInput(
                                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM,
                                                1000L)
                                .genericKeyInput(
                                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO,
                                                500L)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 4)
                                .output(ModItems.ACOLYTE_RELIC.get(), 1)
                                .energy(64_000.0).time(200)
                                .save(output, machineRecipeId("dreamweaver/acolyte_relic"));

                // Blank Module: T3 Coolant — Stellar Permafrost (de-miracled, uses Weeping Rime + Enlightened Astral)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DREAMWEAVER)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 4000)
                                .fluidInput(ModFluids.POWDER_SNOW.source().get(), 1000)
                                .genericKeyInput(
                                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME,
                                                500L)
                                .input(ModItems.STARDUST_SHARD.get(), 2)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 1)
                                .input(ModItems.SAKURA_DYE.get(), 1)
                                .fluidOutput(ModFluids.STELLAR_PERMAFROST.source().get(), 1000)
                                .energy(64_000.0).time(200)
                                .save(output, machineRecipeId("dreamweaver/stellar_permafrost"));

                // T5 Miracle Matter (1->4), Miracle Wafer & Miracle Processor moved into Permafrost Pantheon (minTier = MEMORIAL)

                // Transmuter (Sakura Phasor): Liquid Powder Snow <-> Vanilla Powder Snow Bucket
                // (both directions)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.POWDER_SNOW.source().get(), 1000)
                                .input(Items.BUCKET, 1)
                                .output(Items.POWDER_SNOW_BUCKET, 1)
                                .energy(2_000.0).time(60)
                                .save(output, machineRecipeId("phasor/powder_snow_bucket"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_PHASOR)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(Items.POWDER_SNOW_BUCKET, 1)
                                .fluidOutput(ModFluids.POWDER_SNOW.source().get(), 1000)
                                .output(Items.BUCKET, 1)
                                .energy(2_000.0).time(60)
                                .save(output, machineRecipeId("phasor/powder_snow_from_vanilla_bucket"));

                // Direct 1:1 crafting conversion between mod Powder Snow Bucket and vanilla
                // Powder Snow Bucket (zero bucket dupe!)
                addNoRemainderConvert(output,
                                ModFluids.POWDER_SNOW.bucket().get(),
                                Items.POWDER_SNOW_BUCKET,
                                "crafting/powder_snow_bucket_to_vanilla");
                addNoRemainderConvert(output,
                                Items.POWDER_SNOW_BUCKET,
                                ModFluids.POWDER_SNOW.bucket().get(),
                                "crafting/powder_snow_bucket_from_vanilla");

                // Blank Module: Sakura Pearl 1 -> 4 replication (Sakura Pearl + Sakura Dye +
                // Sakura Crystal Dust -> 4x Sakura Pearl)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_POLYMERIZER)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(ModItems.SAKURA_PEARL.get(), 1)
                                .input(ModItems.SAKURA_DYE.get(), 1)
                                .input(ModItems.SAKURA_CRYSTAL_DUST.get(), 1)
                                .output(ModItems.SAKURA_PEARL.get(), 4)
                                .energy(4_000.0).time(TICKS)
                                .save(output, machineRecipeId("polymerizer/sakura_pearl_replication"));

                // Blank Module: Sakura Dust 1 -> 4 replication (Sakura Dust + Sakura Dye +
                // Sakura Pearl Dust -> 4x Sakura Dust)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_POLYMERIZER)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(ModItems.SAKURA_DUST.get(), 1)
                                .input(ModItems.SAKURA_DYE.get(), 1)
                                .input(ModItems.SAKURA_PEARL_DUST.get(), 1)
                                .output(ModItems.SAKURA_DUST.get(), 4)
                                .energy(4_000.0).time(TICKS)
                                .save(output, machineRecipeId("polymerizer/sakura_dust_replication"));

                // Miracle Matter 1 -> 4 replication moved to Permafrost Pantheon (minTier = MEMORIAL)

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
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:certus_quartz_crystal")), 1)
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
                addBuddingDyeRecipe(output, "damaged", "ae2:damaged_budding_quartz",
                                ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL.get());
                addBuddingDyeRecipe(output, "chipped", "ae2:chipped_budding_quartz",
                                ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL.get());
                addBuddingDyeRecipe(output, "flawed", "ae2:flawed_budding_quartz",
                                ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get());
                addBuddingDyeRecipe(output, "flawless", "ae2:flawless_budding_quartz",
                                ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL.get());

                // Enlightening Module
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                .recipeGroup(ModuleRecipeGroups.ENLIGHTENING)
                                .input(ModItems.ASTRAL_INGOT.get(), 1)
                                .output(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 1)
                                .energy(4000.0).time(120)
                                .save(output, machineRecipeId("refluentor/enlightened_astral_ingot"));

                // Blank Module (Gravel -> Flint refinement in Sakura Refluentor)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(Items.GRAVEL, 1)
                                .output(Items.FLINT, 1)
                                .energy(800.0).time(60)
                                .save(output, machineRecipeId("refluentor/flint_from_gravel"));

                // Blank Module (Fluid Infusion: Astral Ingot — balanced with Stardust Shard +
                // Gold Ingot)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(Fluids.LAVA, 1000)
                                .input(ModItems.ASTRAL_DUST.get(), 1)
                                .input(ModItems.STARDUST_SHARD.get(), 2)
                                .input(Items.GOLD_INGOT, 1)
                                .output(ModItems.ASTRAL_INGOT.get(), 1)
                                .energy(4000.0).time(120)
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
                                .input(com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier.ASTRAL.getBlock(),
                                                1)
                                .output(ModItems.CRYO_SABER.get(), 1)
                                .energy(64_000.0).time(200)
                                .save(output, machineRecipeId("refluentor/cryo_saber"));

                // Blank Module (Fluid Infusion: Aurora Bow — 64B Glacial Aether, all other
                // ingredients unchanged)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 64_000)
                                .input(Items.BOW, 1)
                                .input(Items.CROSSBOW, 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 4)
                                .input(ModTags.Items.INGOTS_ENLIGHTENED_ASTRAL, 16)
                                .input(ModTags.Items.INGOTS_SAKURA_MEMORIAL, 32)
                                .input(ModItems.GLACIAL_DUST.get(), 256)
                                .input(ModTags.Items.GEMS_GALVANIZED_SAKURA_CRYSTAL, 1024)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .input(com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier.ASTRAL.getBlock(),
                                                1)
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

                // Memorial Riuri Armor Set (4 pieces, immediately following Cosmilite
                // Omni-Tool)
                addMemorialRiuriArmorRecipe(output, Items.NETHERITE_HELMET, ModItems.MEMORIAL_RIURI_VEIL.get(),
                                "memorial_riuri_veil");
                addMemorialRiuriArmorRecipe(output, Items.NETHERITE_CHESTPLATE, ModItems.MEMORIAL_RIURI_PLUME.get(),
                                "memorial_riuri_plume");
                addMemorialRiuriArmorRecipe(output, Items.NETHERITE_LEGGINGS, ModItems.MEMORIAL_RIURI_SILKS.get(),
                                "memorial_riuri_silks");
                addMemorialRiuriArmorRecipe(output, Items.NETHERITE_BOOTS, ModItems.MEMORIAL_RIURI_CHIMES.get(),
                                "memorial_riuri_chimes");

                // Blank Module (Fluid Infusion: Cryo-Soul — Curios soft-dependency accessory)
                if (ModItems.CRYO_SOUL != null) {
                        SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                        .module(ModItems.BLANK_MODULE.get())
                                        .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 16_000)
                                        .input(Items.SHIELD, 1)
                                        .input(Items.TOTEM_OF_UNDYING, 1)
                                        .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 4)
                                        .input(ModTags.Items.DUSTS_SAKURA_CRYSTAL, 64)
                                        .input(ModTags.Items.DUSTS_SAKURA_PEARL, 64)
                                        .input(ModTags.Items.DUSTS_SAKURA, 64)
                                        .input(ModTags.Items.DUSTS_SAKURA_MEMORIAL, 16)
                                        .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                        .input(com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier.ASTRAL
                                                        .getBlock(), 1)
                                        .output(ModItems.CRYO_SOUL.get(), 1)
                                        .energy(64_000.0).time(200)
                                        .save(output, machineRecipeId("refluentor/cryo_soul"),
                                                        new net.neoforged.neoforge.common.conditions.ModLoadedCondition(
                                                                        "curios"));
                }

                buildAstralSpireRecipes(output);
                buildPermafrostPantheonRecipes(output);
                buildSomniumPlanisphereRecipes(output);
                buildSakuraWonderlandRecipes(output);
                buildMnemosyneAthenaeumRecipes(output);
        }

        private void buildAstralSpireRecipes(RecipeOutput output) {
                var skyStoneBrick = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:sky_stone_brick"));
                var ae2Controller = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:controller"));
                var ae2QuantumLink = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:quantum_link"));
                var milkFluid = net.neoforged.neoforge.common.NeoForgeMod.MILK.get();

                // 1. Casing & Blank Unit: Permafrost Pantheon (NONE / Base tier, unchanged cost)
                PermafrostPantheonRecipeBuilder.create()
                                .order(47)
                                .input(Items.IRON_INGOT, 4)
                                .input(Items.DEEPSLATE_BRICKS, 3)
                                .input(skyStoneBrick != Items.AIR ? skyStoneBrick : Items.DEEPSLATE_BRICKS, 1)
                                .input(ModItems.SAKURA_INGOT.get(), 1)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 8)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_casing"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(47)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 4)
                                .input(ModBlocks.SAKURA_RIURI.get(), 4)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 1)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 4)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_blank_unit"));

                // 2. Controller: Permafrost Pantheon (requires MEMORIAL tier)
                PermafrostPantheonRecipeBuilder controllerBuilder = PermafrostPantheonRecipeBuilder.create()
                                .order(48)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 16_000)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 32)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 8)
                                .input(ModBlocks.SAKURA_GENERATOR.get(), 8)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 16)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 16)
                                .input(ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), 16)
                                .input(ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get(), 16)
                                .input(ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .input(ModItems.MEMORIAL_RELIC.get(), 4)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModBlocks.ENERGY_CELL_MEMORIAL.get(), 4);
                if (ae2Controller != Items.AIR) {
                        controllerBuilder.input(ae2Controller, 8);
                }
                if (ae2QuantumLink != Items.AIR) {
                        controllerBuilder.input(ae2QuantumLink, 2);
                }
                controllerBuilder
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_core"));

                // 3. Functional Units (Permafrost Pantheon, NONE / Base tier)
                // 3a. Coolant Unit: Water + Glacial Aether + Stellar Permafrost (rebalanced)
                var spireCondenser = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:condenser"));
                PermafrostPantheonRecipeBuilder coolantBuilder = PermafrostPantheonRecipeBuilder.create()
                                .order(49)
                                .fluidInput(Fluids.WATER, 8000)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 2000)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 12)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 8);
                if (spireCondenser != Items.AIR) {
                        coolantBuilder.input(spireCondenser, 4);
                }
                coolantBuilder
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 8)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 8)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 4)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_COOLANT_UNIT.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_coolant_unit"));

                // 3b. Solid Fuel Unit: Lava + Molten Magma (rebalanced, de-miracled)
                PermafrostPantheonRecipeBuilder.create()
                                .order(49)
                                .fluidInput(Fluids.LAVA, 8000)
                                .fluidInput(ModFluids.MAGMA.source().get(), 8000)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 12)
                                .input(ModBlocks.SAKURA_GENERATOR.get(), 8)
                                .input(ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 8)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 4)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_SOLID_FUEL_UNIT.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_solid_fuel_unit"));

                // 3c. Fluid Fuel Unit: Lava + Molten Slime + Water (rebalanced, de-miracled)
                PermafrostPantheonRecipeBuilder.create()
                                .order(49)
                                .fluidInput(Fluids.LAVA, 8000)
                                .fluidInput(ModFluids.SLIME.source().get(), 8000)
                                .fluidInput(Fluids.WATER, 8000)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 12)
                                .input(ModBlocks.SAKURA_VACUUM_STATION.get(), 8)
                                .input(ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 8)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 4)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FLUID_FUEL_UNIT.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_fluid_fuel_unit"));

                // 3c-2. Download Unit (auto-pulls coolants & fuels from ME Network) — de-miracled, Pantheon NONE
                var spireExportBus = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:export_bus"));
                var spireImportBus = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:import_bus"));
                PermafrostPantheonRecipeBuilder dlBuilder = PermafrostPantheonRecipeBuilder.create()
                                .order(49)
                                .fluidInput(ModFluids.MOLTEN_ASTRAL.source().get(), 4320)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 12)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 4);
                if (spireExportBus != Items.AIR) {
                        dlBuilder.input(spireExportBus, 8);
                }
                dlBuilder
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_DOWNLOAD_UNIT.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_download_unit"));

                // 3c-3. Upload Unit (Applied Flux FE -> ME export) — de-miracled, Pantheon NONE
                PermafrostPantheonRecipeBuilder ulBuilder = PermafrostPantheonRecipeBuilder.create()
                                .order(49)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 4320)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 12)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 4)
                                .input(ModItems.AE_OUTPUT_CARD.get(), 2)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 4);
                if (spireImportBus != Items.AIR) {
                        ulBuilder.input(spireImportBus, 8);
                }
                ulBuilder
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_UPLOAD_UNIT.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_upload_unit"));

                // 3c-4. Link Unit & Anchor Unit (Permafrost Pantheon, NONE / Base tier, unchanged cost)
                var ae2QuantumRingSpire = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:quantum_ring"));
                var ae2SpatialAnchorSpire = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:spatial_anchor"));
                PermafrostPantheonRecipeBuilder spireLink = PermafrostPantheonRecipeBuilder.create()
                                .order(49)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 1);
                if (ae2QuantumLink != Items.AIR) {
                        spireLink.input(ae2QuantumLink, 1);
                }
                if (ae2QuantumRingSpire != Items.AIR) {
                        spireLink.input(ae2QuantumRingSpire, 8);
                }
                spireLink.output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_LINK_UNIT.get(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_link_unit"));

                PermafrostPantheonRecipeBuilder spireAnchor = PermafrostPantheonRecipeBuilder.create()
                                .order(49)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 1);
                if (ae2SpatialAnchorSpire != Items.AIR) {
                        spireAnchor.input(ae2SpatialAnchorSpire, 1);
                }
                spireAnchor.output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_ANCHOR_UNIT.get(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_anchor_unit"));

                // 3d. AE Energy Cells: T1 Sakura in Permafrost Pantheon (SAKURA tier, 16P, relic-gated)
                PermafrostPantheonRecipeBuilder.create()
                                .order(49)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4320)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 1_000L)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 16)
                                .input(ModBlocks.ENERGY_CELL_SAKURA.get(), 4)
                                .input(ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_SAKURA.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_ae_cell_sakura"));

                // 3e. FE Energy Cells: T1 Sakura in Permafrost Pantheon (SAKURA tier, 16P, relic-gated)
                PermafrostPantheonRecipeBuilder.create()
                                .order(49)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(Fluids.LAVA, 8000)
                                .fluidInput(ModFluids.MAGMA.source().get(), 8000)
                                .fluidInput(milkFluid, 4000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 1_000L)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 16)
                                .input(ModBlocks.ENERGY_CELL_SAKURA.get(), 4)
                                .input(ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_SAKURA.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_fe_cell_sakura"));

                // 4. T2 Glacial (64P) ~ T6 Fathomless (LONG) & T7 Genesis (BIG_INT / Infinite)
                // T2 Glacial (64P)
                PermafrostPantheonRecipeBuilder.create()
                                .order(50)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8_000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 2_000L)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_SAKURA.get(), 2)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 16)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.ENERGY_CELL_GLACIAL.get(), 4)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_GLACIAL.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_ae_cell_glacial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(51)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8_000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 2_000L)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_SAKURA.get(), 2)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 16)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.ENERGY_CELL_GLACIAL.get(), 4)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_GLACIAL.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_fe_cell_glacial"));

                // T3 Astral (256P)
                PermafrostPantheonRecipeBuilder.create()
                                .order(52)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.MOLTEN_ASTRAL.source().get(), 8_640)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 2_000L)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_GLACIAL.get(), 2)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 24)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 24)
                                .input(ModBlocks.ENERGY_CELL_ASTRAL.get(), 4)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 32)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_ASTRAL.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_ae_cell_astral"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(53)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.MOLTEN_ASTRAL.source().get(), 8_640)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 2_000L)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_GLACIAL.get(), 2)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 24)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 24)
                                .input(ModBlocks.ENERGY_CELL_ASTRAL.get(), 4)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 32)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_ASTRAL.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_fe_cell_astral"));

                // T4 Memorial (1E)
                PermafrostPantheonRecipeBuilder.create()
                                .order(54)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 11_520)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 4_000L)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_ASTRAL.get(), 2)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.ENERGY_CELL_MEMORIAL.get(), 4)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_MEMORIAL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_ae_cell_memorial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(55)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 11_520)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 4_000L)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_ASTRAL.get(), 2)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.ENERGY_CELL_MEMORIAL.get(), 4)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_MEMORIAL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_fe_cell_memorial"));

                // T5 Miracle (4E)
                PermafrostPantheonRecipeBuilder.create()
                                .order(56)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 24_000)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_MEMORIAL.get(), 2)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 48)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 128)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_MIRACLE.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_ae_cell_miracle"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(57)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 24_000)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_MEMORIAL.get(), 2)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 48)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 128)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_MIRACLE.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_fe_cell_miracle"));

                // T6 Fathomless (LONG / Long.MAX_VALUE)
                PermafrostPantheonRecipeBuilder.create()
                                .order(58)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 64_000)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_MIRACLE.get(), 2)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 64)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_MATTER.get(), 192)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_FATHOMLESS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_ae_cell_fathomless"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(59)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 64_000)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_MIRACLE.get(), 2)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get(), 64)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_MATTER.get(), 192)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_FATHOMLESS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_fe_cell_fathomless"));

                // T7 Genesis (BIG_INT / Infinite AE & FE, disables coolant; requires GENESIS_STRICT)
                PermafrostPantheonRecipeBuilder.create()
                                .order(60)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_FATHOMLESS.get(), 1)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_AE_CELL_GENESIS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_ae_cell_genesis"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(61)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                .input(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_FATHOMLESS.get(), 1)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FE_CELL_GENESIS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_convergence_spire_fe_cell_genesis"));
        }

        private void buildPermafrostPantheonRecipes(RecipeOutput output) {
                var ae2Controller = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:controller"));
                var ae2QuantumLink = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:quantum_link"));
                var ae2ImportBus = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:import_bus"));
                var ae2ExportBus = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:export_bus"));
                var ae2SpeedCard = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:speed_card"));
                var ae2CraftingAccel = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:crafting_accelerator"));
                var ae2Crafting64k = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:64k_crafting_storage"));

                // 1. Casing & Blank Unit: Sakura Forger (bootstrap option A)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(Items.SMOOTH_QUARTZ, 4)
                                .input(Items.BLUE_ICE, 1)
                                .input(Items.PACKED_ICE, 2)
                                .input(ModItems.GLACIAL_PRISM.get(), 1)
                                .input(ModItems.SAKURA_INGOT.get(), 1)
                                .output(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 8)
                                .energy(4_000.0).time(60)
                                .save(output, machineRecipeId("forger/permafrost_pantheon_casing"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 4)
                                .input(Items.BLUE_ICE, 4)
                                .input(ModItems.GLACIAL_PRISM.get(), 1)
                                .output(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 4)
                                .energy(4_000.0).time(60)
                                .save(output, machineRecipeId("forger/permafrost_pantheon_blank_unit"));

                // 1b. Link Unit & Anchor Unit (Permafrost Pantheon, NONE / Base tier, unchanged cost)
                var ae2QuantumRingPantheon = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:quantum_ring"));
                var ae2SpatialAnchorPantheon = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:spatial_anchor"));
                PermafrostPantheonRecipeBuilder pantheonLink = PermafrostPantheonRecipeBuilder.create()
                                .order(2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1);
                if (ae2QuantumLink != Items.AIR) {
                        pantheonLink.input(ae2QuantumLink, 1);
                }
                if (ae2QuantumRingPantheon != Items.AIR) {
                        pantheonLink.input(ae2QuantumRingPantheon, 8);
                }
                pantheonLink.output(ModBlocks.PERMAFROST_PANTHEON_LINK_UNIT.get(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_link_unit"));

                PermafrostPantheonRecipeBuilder pantheonAnchor = PermafrostPantheonRecipeBuilder.create()
                                .order(2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1);
                if (ae2SpatialAnchorPantheon != Items.AIR) {
                        pantheonAnchor.input(ae2SpatialAnchorPantheon, 1);
                }
                pantheonAnchor.output(ModBlocks.PERMAFROST_PANTHEON_ANCHOR_UNIT.get(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_anchor_unit"));

                // 2. Iridescent Glass: Sakura Refluentor (繁櫻回流儀)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 1000)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 8)
                                .input(ModItems.GLACIAL_PRISM.get(), 8)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 4)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 8)
                                .output(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 8)
                                .energy(256_000.0).time(200)
                                .save(output, machineRecipeId("refluentor/permafrost_pantheon_iridescent_glass"));

                // 3. Controller: Sakura Fabricator (繁櫻構築儀)
                SakuraMachineRecipeBuilder controllerBuilder = SakuraMachineRecipeBuilder
                                .of(SakuraMachineType.SAKURA_FABRICATOR)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 64)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 24)
                                .input(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 32)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 32)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .input(ModItems.ACOLYTE_RELIC.get(), 4)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModBlocks.ENERGY_CELL_MEMORIAL.get(), 4);
                if (ae2Controller != Items.AIR) {
                        controllerBuilder.input(ae2Controller, 8);
                }
                if (ae2QuantumLink != Items.AIR) {
                        controllerBuilder.input(ae2QuantumLink, 2);
                }
                controllerBuilder
                                .output(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get(), 1)
                                .energy(16_384_000.0).time(400)
                                .save(output, machineRecipeId("fabricator/permafrost_pantheon_core"));

                // 4. I/O Units: Sakura Dreamweaver (bootstrap option A; each requires 1x Sakura Memorial Interface)
                SakuraMachineRecipeBuilder itemInBuilder = SakuraMachineRecipeBuilder
                                .of(SakuraMachineType.SAKURA_DREAMWEAVER)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4320)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 12)
                                .input(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get(), 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 4)
                                .input(Items.HOPPER, 4);
                if (ae2ImportBus != Items.AIR) {
                        itemInBuilder.input(ae2ImportBus, 4);
                }
                itemInBuilder
                                .output(ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get(), 1)
                                .energy(1_024_000.0).time(200)
                                .save(output, machineRecipeId("dreamweaver/permafrost_pantheon_item_input_unit"));

                SakuraMachineRecipeBuilder itemOutBuilder = SakuraMachineRecipeBuilder
                                .of(SakuraMachineType.SAKURA_DREAMWEAVER)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4320)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 12)
                                .input(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get(), 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 4)
                                .input(Items.CHEST, 4);
                if (ae2ExportBus != Items.AIR) {
                        itemOutBuilder.input(ae2ExportBus, 4);
                }
                itemOutBuilder
                                .output(ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get(), 1)
                                .energy(1_024_000.0).time(200)
                                .save(output, machineRecipeId("dreamweaver/permafrost_pantheon_item_output_unit"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DREAMWEAVER)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 2000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 12)
                                .input(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get(), 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 4)
                                .input(ModBlocks.SAKURA_VACUUM_STATION.get(), 2)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 4)
                                .output(ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get(), 1)
                                .energy(1_024_000.0).time(200)
                                .save(output, machineRecipeId("dreamweaver/permafrost_pantheon_fluid_input_unit"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_DREAMWEAVER)
                                .module(ModItems.BLANK_MODULE.get())
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 2000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 12)
                                .input(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get(), 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 4)
                                .input(ModBlocks.SAKURA_BOTTLING_STATION.get(), 2)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 4)
                                .output(ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get(), 1)
                                .energy(1_024_000.0).time(200)
                                .save(output, machineRecipeId("dreamweaver/permafrost_pantheon_fluid_output_unit"));

                // 4b. T1 Consecration Relic: Votary's Sakura Oath (侍祭·繁櫻誓章, NONE tier)
                PermafrostPantheonRecipeBuilder.create()
                                .order(3)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.NONE)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 2_000L)
                                .input(ModItems.ACOLYTE_RELIC.get(), 1)
                                .input(ModItems.GALVANIZED_SAKURA_INGOT.get(), 16)
                                .input(ModItems.GALVANIZED_SAKURA_CRYSTAL.get(), 16)
                                .input(ModItems.GALVANIZED_SAKURA_PEARL.get(), 16)
                                .input(ModItems.SAKURA_COIN.get(), 16)
                                .output(ModItems.SAKURA_RELIC.get(), 1)
                                .energy(256_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_relic"));

                // 5. Tier 1 (Sakura) Performance Units: Permafrost Pantheon (NONE / Base tier, relic-gated)
                PermafrostPantheonRecipeBuilder spdSakura = PermafrostPantheonRecipeBuilder.create()
                                .order(4)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4320)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 1_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 12)
                                .input(ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16);
                if (ae2SpeedCard != Items.AIR) {
                        spdSakura.input(ae2SpeedCard, 8);
                }
                spdSakura
                                .output(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_SAKURA.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_speed_unit_sakura"));

                PermafrostPantheonRecipeBuilder parSakura = PermafrostPantheonRecipeBuilder.create()
                                .order(4)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4320)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 1_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 12)
                                .input(ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16);
                if (ae2CraftingAccel != Items.AIR) {
                        parSakura.input(ae2CraftingAccel, 8);
                }
                parSakura
                                .output(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_SAKURA.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_parallel_unit_sakura"));

                PermafrostPantheonRecipeBuilder thrSakura = PermafrostPantheonRecipeBuilder.create()
                                .order(4)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4320)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 1_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 12)
                                .input(ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16);
                if (ae2Crafting64k != Items.AIR) {
                        thrSakura.input(ae2Crafting64k, 4);
                }
                thrSakura
                                .output(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_SAKURA.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_thread_unit_sakura"));

                // 6. Permafrost Pantheon Exclusive Recipes (single fluid input max so
                // patternless I/O mode can craft them!)
                // 6a. FIRST Exclusive Recipe (order = 1): Pattern Unit (樣板單元 — uses 1x Sakura Memorial Pattern Provider)
                PermafrostPantheonRecipeBuilder.create()
                                .order(1)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 2000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(), 1)
                                .output(ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get(), 1)
                                .energy(512_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_pattern_unit"));

                // 6b. Module Unit (模塊單元)
                PermafrostPantheonRecipeBuilder.create()
                                .order(2)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 4000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 8)
                                .input(ModItems.BLANK_MODULE.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 8)
                                .output(ModBlocks.PERMAFROST_PANTHEON_MODULE_UNIT.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_module_unit"));

                // 6b0. Catalyst Unit (催化劑單元 — holds any non-module unconsumed recipe catalyst)
                PermafrostPantheonRecipeBuilder.create()
                                .order(2)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 4000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 8)
                                .input(ModItems.GLACIAL_PRISM.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 8)
                                .output(ModBlocks.PERMAFROST_PANTHEON_CATALYST_UNIT.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_catalyst_unit"));

                // 6b1. Upload Unit (上傳單元 — de-miracled, uses Molten Sakura Memorial for manual I/O compatibility)
                PermafrostPantheonRecipeBuilder pantheonUploadBuilder = PermafrostPantheonRecipeBuilder.create()
                                .order(3)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 4000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 16)
                                .input(ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get(), 2)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 48)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 12)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 8);
                if (ae2ImportBus != Items.AIR) {
                        pantheonUploadBuilder.input(ae2ImportBus, 8);
                } else {
                        pantheonUploadBuilder.input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 4);
                }
                pantheonUploadBuilder
                                .output(ModBlocks.PERMAFROST_PANTHEON_UPLOAD_UNIT.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_upload_unit"));

                // 6b1b. T2 Consecration Relic: Priest's Glacial Emblem (司祭·霜華聖徽, SAKURA tier)
                PermafrostPantheonRecipeBuilder.create()
                                .order(4)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 4_000L)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.GLACIAL_PRISM.get(), 32)
                                .input(ModItems.STARDUST_SHARD.get(), 32)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 4)
                                .input(ModItems.GLACIAL_COIN.get(), 16)
                                .output(ModItems.GLACIAL_RELIC.get(), 1)
                                .energy(512_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/glacial_relic"));

                // 6b2. Tier 2 (Glacial / 霜華階) Performance Units — de-miracled & relic-gated
                PermafrostPantheonRecipeBuilder.create()
                                .order(5)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 2_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_SAKURA.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 16)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 4)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_GLACIAL.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_speed_unit_glacial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(6)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 2_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_SAKURA.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 16)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 4)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_GLACIAL.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_parallel_unit_glacial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(7)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 2_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_SAKURA.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 16)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 4)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_GLACIAL.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_thread_unit_glacial"));

                // 6b3. T3 Consecration Relic: Envoy's Astral Seal (星使·星宇聖印, GLACIAL tier)
                PermafrostPantheonRecipeBuilder.create()
                                .order(9)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE, 4_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 4_000L)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 32)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 16)
                                .input(ModBlocks.ENERGY_CELL_ASTRAL.get(), 2)
                                .output(ModItems.ASTRAL_RELIC.get(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/astral_relic"));

                // 6c. Tier 3 (Astral / 星宇階) Performance Units — de-miracled & relic-gated
                PermafrostPantheonRecipeBuilder.create()
                                .order(10)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE, 2_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 2_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_GLACIAL.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 24)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 24)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 32)
                                .output(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_ASTRAL.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_speed_unit_astral"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(11)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE, 2_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 2_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_GLACIAL.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 24)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 24)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 32)
                                .output(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_ASTRAL.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_parallel_unit_astral"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(12)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE, 2_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 2_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_GLACIAL.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 24)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 24)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 32)
                                .output(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_ASTRAL.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_thread_unit_astral"));

                // 6c2. Late-game Mass Production of Non-Galvanized Base Materials (order
                // 15..19, outputs compressed blocks within [1..64])
                PermafrostPantheonRecipeBuilder.create()
                                .order(15)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(Fluids.WATER, 4000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.SAKURA_MEMORIAL,
                                                1000L)
                                .input(Items.QUARTZ, 64)
                                .output(ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), 32)
                                .energy(256_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mass_sakura_crystal"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(16)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(Fluids.WATER, 4000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.SAKURA_MEMORIAL,
                                                1000L)
                                .input(Items.ENDER_PEARL, 64)
                                .output(ModBlocks.SAKURA_PEARL_BLOCK.get(), 32)
                                .energy(256_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mass_sakura_pearl"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(17)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(Fluids.LAVA, 4000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.SAKURA_MEMORIAL,
                                                1000L)
                                .input(Items.IRON_INGOT, 64)
                                .output(ModBlocks.SAKURA_BLOCK.get(), 32)
                                .energy(256_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mass_sakura_ingot"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(18)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.POWDER_SNOW.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME,
                                                2000L)
                                .input(Items.BLUE_ICE, 16)
                                .output(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 32)
                                .energy(512_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mass_glacial_prism"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(19)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(Fluids.LAVA, 4000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM,
                                                2000L)
                                .input(ModItems.ASTRAL_DUST.get(), 16)
                                .input(ModItems.STARDUST_SHARD.get(), 16)
                                .output(ModBlocks.ASTRAL_BLOCK.get(), 16)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mass_astral_ingot"));

                // 6c3. T4 Consecration Relic: Saint's Memorial Reliquary (聖徒·幻憶聖匣, ASTRAL tier)
                PermafrostPantheonRecipeBuilder.create()
                                .order(19)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 16_000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 8_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ABYSSAL_DREAD, 4_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.BLIGHT_ICHOR, 4_000L)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_COIN.get(), 16)
                                .output(ModItems.MEMORIAL_RELIC.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/memorial_relic"));

                // 6d. Tier 4 (Memorial / 幻憶階) Performance Units — de-miracled & relic-gated
                PermafrostPantheonRecipeBuilder.create()
                                .order(20)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 11_520)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 4_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_ASTRAL.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 32)
                                .input(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 8)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .output(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_MEMORIAL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_speed_unit_memorial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(21)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 11_520)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 4_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_ASTRAL.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 32)
                                .input(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 8)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .output(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_MEMORIAL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_parallel_unit_memorial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(22)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 11_520)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 4_000L)
                                .input(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_ASTRAL.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 32)
                                .input(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 8)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .output(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_MEMORIAL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_thread_unit_memorial"));

                // 6d2. T5 Miracle Production Chain (gated in MEMORIAL Pantheon!)
                PermafrostPantheonRecipeBuilder.create()
                                .order(25)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 1_000)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 2_000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.MORTAL_DEVOTION, 500L)
                                .input(ModItems.MIRACLE_MATTER.get(), 1)
                                .input(ModTags.Items.DUSTS_ASTRAL, 4)
                                .input(ModTags.Items.DUSTS_SAKURA_MEMORIAL, 4)
                                .input(ModItems.BLANK_MODULE.get(), 1)
                                .output(ModItems.MIRACLE_MATTER.get(), 4)
                                .energy(512_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/miracle_matter"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(26)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 500)
                                .input(ModItems.MIRACLE_MATTER.get(), 2)
                                .input(ModItems.PRINTED_SAKURA_MEMORIAL_CIRCUIT.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 1)
                                .output(ModItems.MIRACLE_WAFER.get(), 2)
                                .energy(256_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/miracle_wafer"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(27)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 500)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 500L)
                                .input(ModItems.MIRACLE_WAFER.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 2)
                                .input(ModItems.STARDUST_SHARD.get(), 2)
                                .output(ModItems.MIRACLE_PROCESSOR.get(), 2)
                                .energy(512_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/miracle_processor"));

                // 6d3. T5 Consecration Relic: Oracle's Miracle Diadem (神諭·奇蹟聖冕, MEMORIAL tier)
                PermafrostPantheonRecipeBuilder.create()
                                .order(28)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 16_000)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 16_000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.SAKURA_MEMORIAL, 4_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.MORTAL_DEVOTION, 4_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VOLTAIC_SURGE, 2_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.COSMIC_REVERIE, 2_000L)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_MATTER.get(), 16)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 8)
                                .input(ModBlocks.ENERGY_CELL_MEMORIAL.get(), 2)
                                .output(ModItems.MIRACLE_RELIC.get(), 1)
                                .energy(8_192_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/miracle_relic"));

                // 6e. Tier 5 (Miracle / 奇蹟階) Performance Units — requires MIRACLE_RELIC
                PermafrostPantheonRecipeBuilder.create()
                                .order(30)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 32_000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_MEMORIAL.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 48)
                                .input(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 128)
                                .output(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_MIRACLE.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_speed_unit_miracle"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(31)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 32_000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_MEMORIAL.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 48)
                                .input(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 128)
                                .output(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_MIRACLE.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_parallel_unit_miracle"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(32)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 32_000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_MEMORIAL.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 48)
                                .input(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 128)
                                .output(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_MIRACLE.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_thread_unit_miracle"));

                // 6f. Endgame Fathomless Resource Recipes (Fathomless Sigil & Genesis Quintessence ×1,024,000)
                PermafrostPantheonRecipeBuilder.create()
                                .order(35)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(net.minecraft.world.level.material.Fluids.WATER, 256_000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE,
                                                8_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ABYSSAL_DREAD,
                                                8_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.BLIGHT_ICHOR,
                                                8_000L)
                                .input(ModItems.MIRACLE_RELIC.get(), 2)
                                .input(ModItems.MIRACLE_MATTER.get(), 16)
                                .input(ModItems.COPPER_COIN.get(), 64)
                                .input(ModItems.IRON_COIN.get(), 64)
                                .input(ModItems.GOLD_COIN.get(), 64)
                                .input(ModItems.SAKURA_COIN.get(), 64)
                                .input(ModItems.DIAMOND_COIN.get(), 64)
                                .input(ModItems.GLACIAL_COIN.get(), 64)
                                .input(ModItems.NETHERITE_COIN.get(), 64)
                                .input(ModItems.SAKURA_MEMORIAL_COIN.get(), 64)
                                .input(ModItems.MIRACLE_COIN.get(), 64)
                                .input(ModItems.ASTRAL_NUGGET.get(), 36)
                                .input(ModItems.SAKURA_NUGGET.get(), 36)
                                .input(ModItems.SAKURA_MEMORIAL_NUGGET.get(), 36)
                                .output(ModItems.FATHOMLESS_SIGIL.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/fathomless_sigil"));

                // Genesis Quintessence ×1,024,000: All other 11 AE Keys ×1,000 + Water 64,000 mB + Lava 64,000 mB
                PermafrostPantheonRecipeBuilder.create()
                                .order(36)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS)
                                .fluidInput(net.minecraft.world.level.material.Fluids.WATER, 64_000)
                                .fluidInput(net.minecraft.world.level.material.Fluids.LAVA, 64_000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.SAKURA_MEMORIAL,
                                                1_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VOLTAIC_SURGE,
                                                1_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.COSMIC_REVERIE,
                                                1_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.MORTAL_DEVOTION,
                                                1_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO,
                                                1_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE,
                                                1_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME,
                                                1_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ABYSSAL_DREAD,
                                                1_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA,
                                                1_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.BLIGHT_ICHOR,
                                                1_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM,
                                                1_000L)
                                .input(ModItems.MIRACLE_MATTER.get(), 16)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 4)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 16)
                                .keyOutput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.GENESIS_QUINTESSENCE,
                                                1_024_000L)
                                .energy(524_288_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/genesis_quintessence"));

                // 6g. Tier 6 (Fathomless / 溟瀚級) Permafrost Pantheon Speed (1t), Parallel (∞) &
                // Thread (∞) Units
                PermafrostPantheonRecipeBuilder.create()
                                .order(40)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 64_000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_MIRACLE.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 64)
                                .input(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_MATTER.get(), 192)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                .output(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_FATHOMLESS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_speed_unit_fathomless"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(41)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 64_000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_MIRACLE.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 64)
                                .input(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_MATTER.get(), 192)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                .output(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_FATHOMLESS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_parallel_unit_fathomless"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(42)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 64_000)
                                .input(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_MIRACLE.get(), 2)
                                .input(ModBlocks.PERMAFROST_PANTHEON_CASING.get(), 64)
                                .input(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_MATTER.get(), 192)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                .output(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_FATHOMLESS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_thread_unit_fathomless"));

                // 6h. Ultimate Relic Material: Genesis Codex (創世原典) — STRICT Fathomless/Genesis
                // Full Pantheon required!
                // Ingredients ordered largest to smallest:
                // Genesis Quintessence x Long.MAX_VALUE (9,223,372,036,854,775,807)
                // 6h-0. Hizakura Ingot (緋櫻錠), Ashes of Dream (幻夢餘燼), Nexus Prism (星樞稜晶),
                // Yuzakura Ingot (幽櫻錠) & The Community (同心之契) — Memorial-tier+ Pantheon relics
                PermafrostPantheonRecipeBuilder.create()
                                .order(37)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(Items.IRON_INGOT, 64)
                                .input(Items.COPPER_INGOT, 64)
                                .input(Items.GOLD_INGOT, 64)
                                .input(Items.NETHERITE_INGOT, 64)
                                .input(Items.DIAMOND, 64)
                                .input(Items.EMERALD, 64)
                                .input(Items.LAPIS_LAZULI, 64)
                                .input(Items.QUARTZ, 64)
                                .input(Items.AMETHYST_SHARD, 64)
                                .input(Items.PRISMARINE_SHARD, 64)
                                .input(Items.PRISMARINE_CRYSTALS, 64)
                                .input(Items.ECHO_SHARD, 64)
                                .input(Items.REDSTONE, 64)
                                .input(Items.GLOWSTONE_DUST, 64)
                                .input(Items.GUNPOWDER, 64)
                                .input(Items.BLAZE_POWDER, 64)
                                .input(Items.SUGAR, 64)
                                .input(Items.BONE_MEAL, 64)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:certus_quartz_crystal")), 64)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:charged_certus_quartz_crystal")), 64)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:fluix_crystal")), 64)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:sky_dust")), 64)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:ender_dust")), 64)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:silicon")), 64)
                                .input(ModItems.HEART_SOVEREIGN_CORE.get(), 1)
                                .output(ModItems.HIZAKURA_INGOT.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/hizakura_ingot"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(38)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(ModItems.MEMORIAL_STAFF.get(), 1)
                                .input(ModItems.CRYO_SABER.get(), 1)
                                .input(ModItems.AURORA_BOW.get(), 1)
                                .input(ModItems.COSMILITE_OMNI_TOOL.get(), 1)
                                .input(ModItems.MEMORIAL_RIURI_VEIL.get(), 1)
                                .input(ModItems.MEMORIAL_RIURI_PLUME.get(), 1)
                                .input(ModItems.MEMORIAL_RIURI_SILKS.get(), 1)
                                .input(ModItems.MEMORIAL_RIURI_CHIMES.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_CARD.get(), 1)
                                .input(ModItems.DREAMWAND.get(), 1)
                                .input(ModItems.VORPAL_SWORD.get(), 1)
                                .input(ModItems.FLAMINGO_MALLET.get(), 1)
                                .input(ModItems.HEDGEHOG_BALL.get(), 1)
                                .input(ModItems.WHITE_RABBIT_POCKET_WATCH.get(), 1)
                                .input(ModItems.WHITE_QUEEN_CROWN_CHARM.get(), 1)
                                .input(ModItems.LOOKING_GLASS_BINDING_MIRROR.get(), 1)
                                .input(ModItems.CHESHIRE_PHASE_LINKER.get(), 1)
                                .input(ModItems.CHRONO_WEATHER_STAFF.get(), 1)
                                .output(ModItems.DREAM_ASHES.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/dream_ashes"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(38)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(ModBlocks.SAKURA_GENERATOR.get(), 1)
                                .input(ModBlocks.SAKURA_GALVANIZER.get(), 1)
                                .input(ModBlocks.SAKURA_FORGER.get(), 1)
                                .input(ModBlocks.SAKURA_VACUUM_STATION.get(), 1)
                                .input(ModBlocks.SAKURA_BOTTLING_STATION.get(), 1)
                                .input(ModBlocks.SAKURA_MIXER.get(), 1)
                                .input(ModBlocks.SAKURA_TIDEVEIL.get(), 1)
                                .input(ModBlocks.SAKURA_HARMONIZER.get(), 1)
                                .input(ModBlocks.SAKURA_EMPORIUM.get(), 1)
                                .input(ModBlocks.SAKURA_STARBREAKER.get(), 1)
                                .input(ModBlocks.SAKURA_POLYMERIZER.get(), 1)
                                .input(ModBlocks.SAKURA_REFLUENTOR.get(), 1)
                                .input(ModBlocks.SAKURA_CALCINER.get(), 1)
                                .input(ModBlocks.SAKURA_GERMINATOR.get(), 1)
                                .input(ModBlocks.SAKURA_DISINTEGRATOR.get(), 1)
                                .input(ModBlocks.SAKURA_PHASOR.get(), 1)
                                .input(ModBlocks.SAKURA_SYNTHESIZER.get(), 1)
                                .input(ModBlocks.SAKURA_COLLAPSOR.get(), 1)
                                .input(ModBlocks.SAKURA_DREAMWEAVER.get(), 1)
                                .input(ModBlocks.SAKURA_FABRICATOR.get(), 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_DRIVE.get(), 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(), 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get(), 1)
                                .input(ModBlocks.ENERGY_CELL_MEMORIAL.get(), 1)
                                .input(ModBlocks.MNEMOSYNE_NODE.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_CABLE.get(), 64)
                                .input(ModBlocks.LOOKING_GLASS_PATTERN_PROVIDER.get(), 1)
                                .input(ModBlocks.CHESHIRE_PHASE_CONNECTOR.get(), 1)
                                .input(ModBlocks.CHRONO_WATCH_ACCELERATOR.get(), 1)
                                .input(ModBlocks.FOUR_SUIT_CELESTIAL_ANCHOR.get(), 1)
                                .output(ModItems.EXO_PRISM.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/exo_prism"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(39)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(ModItems.HIZAKURA_INGOT.get(), 1)
                                .input(ModItems.DREAM_ASHES.get(), 1)
                                .input(ModItems.EXO_PRISM.get(), 1)
                                .output(ModItems.YUZAKURA_INGOT.get(), 1)
                                .energy(131_072_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/yuzakura_ingot"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(39)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(Items.BEEF, 1)
                                .input(Items.PORKCHOP, 1)
                                .input(Items.MUTTON, 1)
                                .input(Items.CHICKEN, 1)
                                .input(Items.RABBIT, 1)
                                .input(Items.LEATHER, 1)
                                .input(Items.FEATHER, 1)
                                .input(Items.WHITE_WOOL, 1)
                                .input(Items.EGG, 1)
                                .input(Items.RABBIT_HIDE, 1)
                                .input(Items.RABBIT_FOOT, 1)
                                .input(Items.ARMADILLO_SCUTE, 1)
                                .input(Items.COD, 1)
                                .input(Items.SALMON, 1)
                                .input(Items.TROPICAL_FISH, 1)
                                .input(Items.PUFFERFISH, 1)
                                .input(Items.INK_SAC, 1)
                                .input(Items.GLOW_INK_SAC, 1)
                                .input(Items.TURTLE_SCUTE, 1)
                                .input(Items.HONEYCOMB, 1)
                                .input(Items.HONEY_BOTTLE, 1)
                                .input(Items.MILK_BUCKET, 1)
                                .input(ModItems.RAW_WONDERLAND_HARE.get(), 1)
                                .input(ModItems.RAW_DODO_MEAT.get(), 1)
                                .input(ModItems.RAW_MOCK_TURTLE_MEAT.get(), 1)
                                .input(ModItems.RAW_GRYPHON_MEAT.get(), 1)
                                .input(ModItems.RAW_WONDERLAND_MORSEL.get(), 1)
                                .input(ModItems.RAW_JABBERWOCK_MEAT.get(), 1)
                                .output(ModItems.MYRIAD_FEAST.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/myriad_feast"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(39)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(Items.DANDELION, 1)
                                .input(Items.POPPY, 1)
                                .input(Items.BLUE_ORCHID, 1)
                                .input(Items.ALLIUM, 1)
                                .input(Items.AZURE_BLUET, 1)
                                .input(Items.RED_TULIP, 1)
                                .input(Items.ORANGE_TULIP, 1)
                                .input(Items.WHITE_TULIP, 1)
                                .input(Items.PINK_TULIP, 1)
                                .input(Items.OXEYE_DAISY, 1)
                                .input(Items.CORNFLOWER, 1)
                                .input(Items.LILY_OF_THE_VALLEY, 1)
                                .input(Items.WITHER_ROSE, 1)
                                .input(Items.SUNFLOWER, 1)
                                .input(Items.LILAC, 1)
                                .input(Items.ROSE_BUSH, 1)
                                .input(Items.PEONY, 1)
                                .input(Items.PINK_PETALS, 1)
                                .input(Items.SPORE_BLOSSOM, 1)
                                .input(Items.TORCHFLOWER, 1)
                                .input(Items.PITCHER_PLANT, 1)
                                .input(ModBlocks.WONDERLAND_RED_ROSE.get(), 1)
                                .input(ModBlocks.WONDERLAND_PAINTED_ROSE.get(), 1)
                                .input(ModBlocks.WONDERLAND_WHITE_ROSE.get(), 1)
                                .output(ModItems.HYAKKA_CROWN.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/hyakka_crown"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(39)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(Items.OAK_SAPLING, 1)
                                .input(Items.SPRUCE_SAPLING, 1)
                                .input(Items.BIRCH_SAPLING, 1)
                                .input(Items.JUNGLE_SAPLING, 1)
                                .input(Items.ACACIA_SAPLING, 1)
                                .input(Items.DARK_OAK_SAPLING, 1)
                                .input(Items.MANGROVE_PROPAGULE, 1)
                                .input(Items.CHERRY_SAPLING, 1)
                                .input(Items.AZALEA, 1)
                                .input(Items.FLOWERING_AZALEA, 1)
                                .input(Items.RED_MUSHROOM, 1)
                                .input(Items.BROWN_MUSHROOM, 1)
                                .input(Items.CRIMSON_FUNGUS, 1)
                                .input(Items.WARPED_FUNGUS, 1)
                                .input(ModBlocks.TUMTUM_SAPLING.get(), 1)
                                .input(ModBlocks.TEA_BLOSSOM_SAPLING.get(), 1)
                                .input(ModBlocks.WONDERLAND_BLUE_MUSHROOM.get(), 1)
                                .input(ModBlocks.WONDERLAND_PINK_MUSHROOM.get(), 1)
                                .input(Items.OAK_LEAVES, 1)
                                .input(Items.SPRUCE_LEAVES, 1)
                                .input(Items.BIRCH_LEAVES, 1)
                                .input(Items.JUNGLE_LEAVES, 1)
                                .input(Items.ACACIA_LEAVES, 1)
                                .input(Items.DARK_OAK_LEAVES, 1)
                                .input(Items.MANGROVE_LEAVES, 1)
                                .input(Items.CHERRY_LEAVES, 1)
                                .input(Items.AZALEA_LEAVES, 1)
                                .input(Items.FLOWERING_AZALEA_LEAVES, 1)
                                .input(ModBlocks.TUMTUM_LEAVES.get(), 1)
                                .input(ModBlocks.TEA_BLOSSOM_LEAVES.get(), 1)
                                .output(ModItems.BANBOKU_HEART.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/banboku_heart"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(39)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(Items.WHEAT, 1)
                                .input(Items.CARROT, 1)
                                .input(Items.POTATO, 1)
                                .input(Items.POISONOUS_POTATO, 1)
                                .input(Items.BEETROOT, 1)
                                .input(Items.MELON_SLICE, 1)
                                .input(Items.PUMPKIN, 1)
                                .input(Items.COCOA_BEANS, 1)
                                .input(Items.SUGAR_CANE, 1)
                                .input(Items.CACTUS, 1)
                                .input(Items.BAMBOO, 1)
                                .input(Items.SWEET_BERRIES, 1)
                                .input(Items.GLOW_BERRIES, 1)
                                .input(Items.NETHER_WART, 1)
                                .input(Items.CHORUS_FRUIT, 1)
                                .input(Items.APPLE, 1)
                                .input(Items.KELP, 1)
                                .input(Items.SEA_PICKLE, 1)
                                .input(Items.TUBE_CORAL_FAN, 1)
                                .input(Items.BRAIN_CORAL_FAN, 1)
                                .input(Items.BUBBLE_CORAL_FAN, 1)
                                .input(Items.FIRE_CORAL_FAN, 1)
                                .input(Items.HORN_CORAL_FAN, 1)
                                .input(Items.WHEAT_SEEDS, 1)
                                .input(Items.BEETROOT_SEEDS, 1)
                                .input(Items.MELON_SEEDS, 1)
                                .input(Items.PUMPKIN_SEEDS, 1)
                                .input(Items.TORCHFLOWER_SEEDS, 1)
                                .input(Items.PITCHER_POD, 1)
                                .input(Items.CHORUS_FLOWER, 1)
                                .output(ModItems.BOUNTIFUL_SHEAF.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/bountiful_sheaf"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(39)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(Items.GRASS_BLOCK, 1)
                                .input(Items.DIRT, 1)
                                .input(Items.COARSE_DIRT, 1)
                                .input(Items.ROOTED_DIRT, 1)
                                .input(Items.PODZOL, 1)
                                .input(Items.MYCELIUM, 1)
                                .input(Items.MUD, 1)
                                .input(Items.MUDDY_MANGROVE_ROOTS, 1)
                                .input(Items.MOSS_BLOCK, 1)
                                .input(Items.CRIMSON_NYLIUM, 1)
                                .input(Items.WARPED_NYLIUM, 1)
                                .input(Items.DIRT_PATH, 1)
                                .input(Items.FARMLAND, 1)
                                .input(Items.NETHERRACK, 1)
                                .input(Items.END_STONE, 1)
                                .input(ModBlocks.WONDERLAND_GRASS_BLOCK.get(), 1)
                                .input(ModBlocks.WONDERLAND_SOIL.get(), 1)
                                .input(Items.CLAY, 1)
                                .input(Items.SAND, 1)
                                .input(Items.RED_SAND, 1)
                                .input(Items.GRAVEL, 1)
                                .input(Items.SOUL_SAND, 1)
                                .input(Items.SOUL_SOIL, 1)
                                .input(Items.SUSPICIOUS_SAND, 1)
                                .input(Items.SUSPICIOUS_GRAVEL, 1)
                                .input(Items.SNOW_BLOCK, 1)
                                .input(Items.ICE, 1)
                                .input(Items.PACKED_ICE, 1)
                                .input(Items.BLUE_ICE, 1)
                                .input(Items.SCULK, 1)
                                .input(Items.SCULK_CATALYST, 1)
                                .output(ModItems.EVERGROWING_SOIL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/evergrowing_soil"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(39)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(Items.OAK_LOG, 1)
                                .input(Items.SPRUCE_LOG, 1)
                                .input(Items.BIRCH_LOG, 1)
                                .input(Items.JUNGLE_LOG, 1)
                                .input(Items.ACACIA_LOG, 1)
                                .input(Items.DARK_OAK_LOG, 1)
                                .input(Items.MANGROVE_LOG, 1)
                                .input(Items.CHERRY_LOG, 1)
                                .input(Items.CRIMSON_STEM, 1)
                                .input(Items.WARPED_STEM, 1)
                                .input(Items.BAMBOO_BLOCK, 1)
                                .input(Items.MANGROVE_ROOTS, 1)
                                .input(ModBlocks.TUMTUM_LOG.get(), 1)
                                .input(ModBlocks.TEA_BLOSSOM_LOG.get(), 1)
                                .input(ModBlocks.ROYAL_HEDGE.get(), 1)
                                .input(Items.RED_MUSHROOM_BLOCK, 1)
                                .input(Items.BROWN_MUSHROOM_BLOCK, 1)
                                .input(Items.MUSHROOM_STEM, 1)
                                .input(Items.NETHER_WART_BLOCK, 1)
                                .input(Items.WARPED_WART_BLOCK, 1)
                                .input(ModBlocks.WONDERLAND_BLUE_MUSHROOM_BLOCK.get(), 1)
                                .input(ModBlocks.WONDERLAND_PINK_MUSHROOM_BLOCK.get(), 1)
                                .input(ModBlocks.WONDERLAND_MUSHROOM_STEM.get(), 1)
                                .input(ModBlocks.WONDERLAND_SPORE_LANTERN.get(), 1)
                                .input(Items.SHROOMLIGHT, 1)
                                .input(Items.OCHRE_FROGLIGHT, 1)
                                .input(Items.VERDANT_FROGLIGHT, 1)
                                .input(Items.PEARLESCENT_FROGLIGHT, 1)
                                .input(Items.SCULK_SENSOR, 1)
                                .input(Items.SCULK_SHRIEKER, 1)
                                .output(ModItems.CELESTIAL_WOOD.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/celestial_wood"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(39)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(Items.SHORT_GRASS, 1)
                                .input(Items.TALL_GRASS, 1)
                                .input(Items.FERN, 1)
                                .input(Items.LARGE_FERN, 1)
                                .input(Items.DEAD_BUSH, 1)
                                .input(Items.SEAGRASS, 1)
                                .input(Items.VINE, 1)
                                .input(Items.WEEPING_VINES, 1)
                                .input(Items.TWISTING_VINES, 1)
                                .input(Items.GLOW_LICHEN, 1)
                                .input(Items.HANGING_ROOTS, 1)
                                .input(Items.MOSS_CARPET, 1)
                                .input(Items.LILY_PAD, 1)
                                .input(Items.BIG_DRIPLEAF, 1)
                                .input(Items.SMALL_DRIPLEAF, 1)
                                .input(Items.CRIMSON_ROOTS, 1)
                                .input(Items.WARPED_ROOTS, 1)
                                .input(Items.NETHER_SPROUTS, 1)
                                .output(ModItems.CALABASH_VINE.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/calabash_vine"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(39)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(Items.STONE, 1)
                                .input(Items.DEEPSLATE, 1)
                                .input(Items.GRANITE, 1)
                                .input(Items.DIORITE, 1)
                                .input(Items.ANDESITE, 1)
                                .input(Items.TUFF, 1)
                                .input(Items.CALCITE, 1)
                                .input(Items.DRIPSTONE_BLOCK, 1)
                                .input(Items.POINTED_DRIPSTONE, 1)
                                .input(Items.SANDSTONE, 1)
                                .input(Items.RED_SANDSTONE, 1)
                                .input(Items.TERRACOTTA, 1)
                                .input(Items.AMETHYST_BLOCK, 1)
                                .input(Items.SMOOTH_BASALT, 1)
                                .input(Items.OBSIDIAN, 1)
                                .input(Items.CRYING_OBSIDIAN, 1)
                                .input(Items.BLACKSTONE, 1)
                                .input(Items.GILDED_BLACKSTONE, 1)
                                .input(Items.BASALT, 1)
                                .input(Items.MAGMA_BLOCK, 1)
                                .input(Items.PRISMARINE, 1)
                                .input(Items.GLOWSTONE, 1)
                                .input(Items.COBBLESTONE, 1)
                                .input(Items.MOSSY_COBBLESTONE, 1)
                                .input(Items.COBBLED_DEEPSLATE, 1)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:sky_stone_block")), 1)
                                .input(ModBlocks.WONDERLAND_STONE.get(), 1)
                                .input(ModBlocks.WONDERLAND_COBBLESTONE.get(), 1)
                                .output(ModItems.ELEMENTAL_CORE.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/elemental_core"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(42)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(ModItems.MYRIAD_FEAST.get(), 1)
                                .input(ModItems.HYAKKA_CROWN.get(), 1)
                                .input(ModItems.BANBOKU_HEART.get(), 1)
                                .input(ModItems.BOUNTIFUL_SHEAF.get(), 1)
                                .input(ModItems.EVERGROWING_SOIL.get(), 1)
                                .input(ModItems.CELESTIAL_WOOD.get(), 1)
                                .input(ModItems.CALABASH_VINE.get(), 1)
                                .input(ModItems.ELEMENTAL_CORE.get(), 1)
                                .output(ModItems.SHINRA_ESSENCE.get(), 1)
                                .energy(131_072_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/shinra_essence"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(42)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .input(ModBlocks.AUTHOR_FUMO.get(), 1)
                                .input(ModBlocks.RIURI_FUMO.get(), 1)
                                .input(ModBlocks.SHIORI_FUMO.get(), 1)
                                .input(ModBlocks.VIVIAN_FUMO.get(), 1)
                                .input(ModBlocks.FROSTELLA_FUMO.get(), 1)
                                .input(ModBlocks.AYA_FUMO.get(), 1)
                                .input(ModBlocks.ANN_FUMO.get(), 1)
                                .input(ModBlocks.FREYNIA_FUMO.get(), 1)
                                .input(ModBlocks.SHADOW_MISTRESS_FUMO.get(), 1)
                                .input(ModBlocks.YINXIN_FUMO.get(), 1)
                                .input(ModBlocks.ARTEMIS_FUMO.get(), 1)
                                .input(ModBlocks.FLAMING_SPIRIT_FUMO.get(), 1)
                                .input(ModBlocks.MERCENARY_F_FUMO.get(), 1)
                                .input(ModBlocks.GINA_FUMO.get(), 1)
                                .input(ModBlocks.ZHIMENG_FUMO.get(), 1)
                                .input(ModBlocks.EDITH_FUMO.get(), 1)
                                .input(ModBlocks.ICY_FUMO.get(), 1)
                                .output(ModItems.THE_COMMUNITY.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/the_community"));

                // Sakura Crystal x 1,073,741,824
                // Glacial Prism x 16,777,216
                // Enlightened Astral x 262,144
                // Miracle Matter x 65,536
                // Fathomless Sigil x 8,192
                PermafrostPantheonRecipeBuilder.create()
                                .order(43)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.FATHOMLESS_STRICT)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.GENESIS_QUINTESSENCE,
                                                Long.MAX_VALUE)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 1_073_741_824)
                                .input(ModItems.GLACIAL_PRISM.get(), 16_777_216)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 262_144)
                                .input(ModItems.MIRACLE_MATTER.get(), 65_536)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 8_192)
                                .input(ModItems.THE_COMMUNITY.get(), 1)
                                .input(ModItems.YUZAKURA_INGOT.get(), 1)
                                .input(ModItems.SHINRA_ESSENCE.get(), 1)
                                .output(ModItems.GENESIS_CODEX.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/genesis_codex"));

                // 6i. Tier 7 (Genesis / 創世級) Permafrost Pantheon Units (FATHOMLESS_STRICT full Pantheon)
                PermafrostPantheonRecipeBuilder.create()
                                .order(44)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.FATHOMLESS_STRICT)
                                .input(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_FATHOMLESS.get(), 1)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_GENESIS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_speed_unit_genesis"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(45)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.FATHOMLESS_STRICT)
                                .input(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_FATHOMLESS.get(), 1)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_GENESIS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_parallel_unit_genesis"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(46)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.FATHOMLESS_STRICT)
                                .input(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_FATHOMLESS.get(), 1)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_GENESIS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/permafrost_pantheon_thread_unit_genesis"));

                // 6j. Creative Sakura Memorial Storage Disk — STRICT Genesis Full Pantheon
                // (1x Genesis Codex + all 12 AE Keys x65,536 + Infinite Essence & Monument Units + 16x 256M)
                PermafrostPantheonRecipeBuilder creativeCellBuilder = PermafrostPantheonRecipeBuilder.create()
                                .order(190)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT);
                for (var key : com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.all()) {
                        creativeCellBuilder.keyInput(key, 65_536L);
                }
                creativeCellBuilder
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_ESSENCE.getBlock(), 1)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_MONUMENT.getBlock(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_CELL_HOUSING.get(), 16)
                                .input(ModItems.STORAGE_COMPONENTS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_256M)
                                                .get(), 16)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModItems.CREATIVE_SAKURA_MEMORIAL_CELL.get(), 1)
                                .energy(4_194_304_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/creative_sakura_memorial_cell"));

                // 6k. AE2 Creative Energy Cell — STRICT Genesis Full Pantheon required
                // (1,000x Genesis Quintessence + 1x Genesis Codex + 1x Paradox Infinite Sakura
                // Memorial Energy Cell)
                var ae2CreativeEnergyCell = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                                ResourceLocation.parse("ae2:creative_energy_cell"));
                PermafrostPantheonRecipeBuilder.create()
                                .order(191)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.GENESIS_QUINTESSENCE,
                                                1_000L)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .input(ModBlocks.ENERGY_CELL_GENESIS.get(), 1)
                                .output(ae2CreativeEnergyCell, 1)
                                .energy((double) Long.MAX_VALUE)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/creative_energy_cell"));
        }

        private void buildSomniumPlanisphereRecipes(RecipeOutput output) {
                var ae2Controller = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:controller"));
                var ae2QuantumLink = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:quantum_link"));
                var ae2Crafting256k = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:256k_crafting_storage"));
                var ae2CraftingAccel = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:crafting_accelerator"));

                // 1. Casing & Blank Unit: Permafrost Pantheon (cheap energy, no tier
                // requirement)
                PermafrostPantheonRecipeBuilder.create()
                                .order(70)
                                .input(ModBlocks.SAKURA_PEARL_BLOCK.get(), 4)
                                .input(ModBlocks.SAKURA_RIURI.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 2)
                                .input(ModBlocks.SAKURA_BLOCK.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 8)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_casing"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(70)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 4)
                                .input(ModItems.SAKURA_PEARL.get(), 4)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 1)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get(), 8)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_blank_unit"));

                // 1b. Link Unit, Anchor Unit & Ignore Component Unit (Permafrost Pantheon, NONE / Base tier, unchanged cost)
                var ae2QuantumRingPlanisphere = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:quantum_ring"));
                var ae2SpatialAnchorPlanisphere = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:spatial_anchor"));
                PermafrostPantheonRecipeBuilder planisphereLink = PermafrostPantheonRecipeBuilder.create()
                                .order(70)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get(), 1);
                if (ae2QuantumLink != Items.AIR) {
                        planisphereLink.input(ae2QuantumLink, 1);
                }
                if (ae2QuantumRingPlanisphere != Items.AIR) {
                        planisphereLink.input(ae2QuantumRingPlanisphere, 8);
                }
                planisphereLink.output(ModBlocks.SOMNIUM_PLANISPHERE_LINK_UNIT.get(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_link_unit"));

                PermafrostPantheonRecipeBuilder planisphereAnchor = PermafrostPantheonRecipeBuilder.create()
                                .order(70)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get(), 1);
                if (ae2SpatialAnchorPlanisphere != Items.AIR) {
                        planisphereAnchor.input(ae2SpatialAnchorPlanisphere, 1);
                }
                planisphereAnchor.output(ModBlocks.SOMNIUM_PLANISPHERE_ANCHOR_UNIT.get(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_anchor_unit"));

                var ae2FuzzyCardPlanisphere = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:fuzzy_card"));
                PermafrostPantheonRecipeBuilder planisphereIgnoreComp = PermafrostPantheonRecipeBuilder.create()
                                .order(70)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 4);
                if (ae2FuzzyCardPlanisphere != Items.AIR) {
                        planisphereIgnoreComp.input(ae2FuzzyCardPlanisphere, 1);
                }
                planisphereIgnoreComp.output(ModBlocks.SOMNIUM_PLANISPHERE_IGNORE_COMPONENT_UNIT.get(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_ignore_component_unit"));

                // 2. Controller: Permafrost Pantheon (requires MEMORIAL tier, de-miracled & relic-gated)
                PermafrostPantheonRecipeBuilder ctrlBuilder = PermafrostPantheonRecipeBuilder.create()
                                .order(71)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 16_000)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 64)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get(), 24)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 32)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .input(ModItems.MEMORIAL_RELIC.get(), 4)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModBlocks.ENERGY_CELL_MEMORIAL.get(), 4);
                if (ae2Controller != Items.AIR) {
                        ctrlBuilder.input(ae2Controller, 8);
                }
                if (ae2QuantumLink != Items.AIR) {
                        ctrlBuilder.input(ae2QuantumLink, 2);
                }
                if (ae2Crafting256k != Items.AIR) {
                        ctrlBuilder.input(ae2Crafting256k, 8);
                }
                if (ae2CraftingAccel != Items.AIR) {
                        ctrlBuilder.input(ae2CraftingAccel, 8);
                }
                ctrlBuilder
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_core"));

                // 3. T1 Sakura Units: Permafrost Pantheon (requires SAKURA tier, de-miracled & relic-gated)
                PermafrostPantheonRecipeBuilder stoSakura = PermafrostPantheonRecipeBuilder.create()
                                .order(72)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 1_000L)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 12)
                                .input(ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16);
                if (ae2Crafting256k != Items.AIR) {
                        stoSakura.input(ae2Crafting256k, 8);
                }
                stoSakura
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_SAKURA.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_storage_unit_sakura"));

                PermafrostPantheonRecipeBuilder parSakura = PermafrostPantheonRecipeBuilder.create()
                                .order(73)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 1_000L)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 12)
                                .input(ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16);
                if (ae2CraftingAccel != Items.AIR) {
                        parSakura.input(ae2CraftingAccel, 16);
                }
                parSakura
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_SAKURA.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_parallel_unit_sakura"));

                // 4. T2 Glacial ~ T7 Genesis & Unlimited Thread Unit
                PermafrostPantheonRecipeBuilder.create()
                                .order(74)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 2_000L)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_SAKURA.get(), 2)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 16)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 4)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_GLACIAL.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_storage_unit_glacial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(75)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 2_000L)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_SAKURA.get(), 2)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 16)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 4)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_GLACIAL.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_parallel_unit_glacial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(76)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE, 2_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 2_000L)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_GLACIAL.get(), 2)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 24)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 24)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 32)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_ASTRAL.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_storage_unit_astral"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(77)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE, 2_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 2_000L)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_GLACIAL.get(), 2)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 24)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 24)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 32)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_ASTRAL.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_parallel_unit_astral"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(78)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 11_520)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 4_000L)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_ASTRAL.get(), 2)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 8)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_MEMORIAL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_storage_unit_memorial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(79)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 11_520)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 4_000L)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_ASTRAL.get(), 2)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 8)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_MEMORIAL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_parallel_unit_memorial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(80)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 32_000)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_MEMORIAL.get(), 2)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 48)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 128)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_MIRACLE.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_storage_unit_miracle"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(81)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 32_000)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_MEMORIAL.get(), 2)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 48)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 128)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_MIRACLE.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_parallel_unit_miracle"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(82)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 64_000)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_MIRACLE.get(), 2)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 64)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_MATTER.get(), 192)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_FATHOMLESS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_storage_unit_fathomless"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(83)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 64_000)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_MIRACLE.get(), 2)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 64)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_MATTER.get(), 192)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_FATHOMLESS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_parallel_unit_fathomless"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(84)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 32_000)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get(), 48)
                                .input(ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_MIRACLE.get(), 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 96)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 6)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_THREAD_UNIT.get(), 1)
                                .energy(524_288_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_thread_unit"));

                // Tier 7 (Genesis / 創世級) Somnium Planisphere Units (requires GENESIS_STRICT)
                PermafrostPantheonRecipeBuilder.create()
                                .order(85)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_FATHOMLESS.get(), 1)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_GENESIS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_storage_unit_genesis"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(86)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                .input(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_FATHOMLESS.get(), 1)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_GENESIS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/somnium_planisphere_parallel_unit_genesis"));
        }

        private void buildSakuraWonderlandRecipes(RecipeOutput output) {
                var ae2Controller = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:controller"));
                var ae2QuantumLink = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:quantum_link"));
                var ae2MolecularAssembler = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:molecular_assembler"));
                var ae2SpeedCard = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:speed_card"));
                var ae2CraftingAccel = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:crafting_accelerator"));
                var ae2ImportBus = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:import_bus"));

                // 1. Border Block, Border Barrier & Blank Unit: Permafrost Pantheon (cheap
                // energy, no tier requirement)
                PermafrostPantheonRecipeBuilder.create()
                                .order(90)
                                .input(Items.LIME_CONCRETE, 4)
                                .input(Items.SMOOTH_QUARTZ, 1)
                                .input(Items.CHERRY_PLANKS, 2)
                                .input(ModBlocks.SAKURA_BLOCK.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1)
                                .output(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 8)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_border_block"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(90)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 1)
                                .input(ModBlocks.SAKURA_RIURI.get(), 3)
                                .input(Items.LIME_STAINED_GLASS, 3)
                                .input(Items.WHITE_STAINED_GLASS, 2)
                                .output(ModBlocks.SAKURA_WONDERLAND_BORDER_BARRIER.get(), 8)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_border_barrier"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(90)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 4)
                                .input(Items.SMOOTH_QUARTZ, 2)
                                .input(ModItems.SAKURA_PEARL.get(), 2)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 1)
                                .output(ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get(), 8)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_blank_unit"));

                // 1b. Link Unit & Anchor Unit (Permafrost Pantheon, NONE / Base tier, unchanged cost)
                var ae2QuantumRingWonderland = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:quantum_ring"));
                var ae2SpatialAnchorWonderland = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:spatial_anchor"));
                PermafrostPantheonRecipeBuilder wonderlandLink = PermafrostPantheonRecipeBuilder.create()
                                .order(90)
                                .input(ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get(), 1);
                if (ae2QuantumLink != Items.AIR) {
                        wonderlandLink.input(ae2QuantumLink, 1);
                }
                if (ae2QuantumRingWonderland != Items.AIR) {
                        wonderlandLink.input(ae2QuantumRingWonderland, 8);
                }
                wonderlandLink.output(ModBlocks.SAKURA_WONDERLAND_LINK_UNIT.get(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_link_unit"));

                PermafrostPantheonRecipeBuilder wonderlandAnchor = PermafrostPantheonRecipeBuilder.create()
                                .order(90)
                                .input(ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get(), 1);
                if (ae2SpatialAnchorWonderland != Items.AIR) {
                        wonderlandAnchor.input(ae2SpatialAnchorWonderland, 1);
                }
                wonderlandAnchor.output(ModBlocks.SAKURA_WONDERLAND_ANCHOR_UNIT.get(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_anchor_unit"));

                // 2. Sakura Wonderland Core: Permafrost Pantheon (requires MEMORIAL tier, de-miracled & relic-gated)
                PermafrostPantheonRecipeBuilder coreBuilder = PermafrostPantheonRecipeBuilder.create()
                                .order(91)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 16_000)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 64)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BARRIER.get(), 32)
                                .input(ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get(), 24)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 32)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .input(ModItems.MEMORIAL_RELIC.get(), 4)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModBlocks.ENERGY_CELL_MEMORIAL.get(), 4);
                if (ae2Controller != Items.AIR) {
                        coreBuilder.input(ae2Controller, 8);
                }
                if (ae2QuantumLink != Items.AIR) {
                        coreBuilder.input(ae2QuantumLink, 2);
                }
                if (ae2MolecularAssembler != Items.AIR) {
                        coreBuilder.input(ae2MolecularAssembler, 32);
                }
                coreBuilder
                                .output(ModBlocks.SAKURA_WONDERLAND_CORE.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_core"));

                // 3. Pattern Unit (uses 1x Sakura Memorial Pattern Provider), Upload Unit & T1
                // Sakura Performance Units
                PermafrostPantheonRecipeBuilder patBuilder = PermafrostPantheonRecipeBuilder.create()
                                .order(92)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 1440)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 2000)
                                .input(ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(), 1);
                if (ae2MolecularAssembler != Items.AIR) {
                        patBuilder.input(ae2MolecularAssembler, 4);
                }
                patBuilder
                                .output(ModBlocks.SAKURA_WONDERLAND_PATTERN_UNIT.get(), 1)
                                .energy(512_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_pattern_unit"));

                PermafrostPantheonRecipeBuilder uploadBuilder = PermafrostPantheonRecipeBuilder.create()
                                .order(93)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 4000)
                                .input(ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 16)
                                .input(ModBlocks.SAKURA_WONDERLAND_PATTERN_UNIT.get(), 2)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 48)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 12)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 8);
                if (ae2ImportBus != Items.AIR) {
                        uploadBuilder.input(ae2ImportBus, 8);
                }
                uploadBuilder
                                .output(ModBlocks.SAKURA_WONDERLAND_UPLOAD_UNIT.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_upload_unit"));

                // T1 Sakura Speed / Parallel / Thread (de-miracled & relic-gated)
                PermafrostPantheonRecipeBuilder wSpdSakura = PermafrostPantheonRecipeBuilder.create()
                                .order(94)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 1_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 12)
                                .input(ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16);
                if (ae2SpeedCard != Items.AIR) {
                        wSpdSakura.input(ae2SpeedCard, 12);
                }
                wSpdSakura
                                .output(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_SAKURA.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_speed_unit_sakura"));

                PermafrostPantheonRecipeBuilder wParSakura = PermafrostPantheonRecipeBuilder.create()
                                .order(95)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 1_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 12)
                                .input(ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16);
                if (ae2CraftingAccel != Items.AIR) {
                        wParSakura.input(ae2CraftingAccel, 12);
                }
                wParSakura
                                .output(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_SAKURA.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_parallel_unit_sakura"));

                PermafrostPantheonRecipeBuilder wThrSakura = PermafrostPantheonRecipeBuilder.create()
                                .order(96)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA)
                                .fluidInput(ModFluids.MOLTEN_SAKURA.source().get(), 4000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA, 1_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get(), 1)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 12)
                                .input(ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16);
                if (ae2MolecularAssembler != Items.AIR) {
                        wThrSakura.input(ae2MolecularAssembler, 16);
                }
                wThrSakura
                                .output(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_SAKURA.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_thread_unit_sakura"));

                // T2 Glacial (order 97..99)
                PermafrostPantheonRecipeBuilder.create()
                                .order(97)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 2_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_SAKURA.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 16)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 4)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_GLACIAL.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_speed_unit_glacial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(98)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 2_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_SAKURA.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 16)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 4)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_GLACIAL.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_parallel_unit_glacial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(99)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME, 2_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_SAKURA.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 16)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 16)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 4)
                                .input(ModItems.GLACIAL_RELIC.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_GLACIAL.get(), 1)
                                .energy(4_096_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_thread_unit_glacial"));

                // T3 Astral (order 100..102)
                PermafrostPantheonRecipeBuilder.create()
                                .order(100)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE, 2_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 2_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_GLACIAL.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 24)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 24)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 32)
                                .output(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_ASTRAL.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_speed_unit_astral"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(101)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE, 2_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 2_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_GLACIAL.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 24)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 24)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 32)
                                .output(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_ASTRAL.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_parallel_unit_astral"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(102)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL)
                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 8000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE, 2_000L)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM, 2_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_GLACIAL.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 24)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 24)
                                .input(ModItems.ASTRAL_RELIC.get(), 1)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 32)
                                .output(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_ASTRAL.get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_thread_unit_astral"));

                // T4 Memorial (order 103..105)
                PermafrostPantheonRecipeBuilder.create()
                                .order(103)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 11_520)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 4_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_ASTRAL.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 8)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .output(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_MEMORIAL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_speed_unit_memorial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(104)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 11_520)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 4_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_ASTRAL.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 8)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .output(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_MEMORIAL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_parallel_unit_memorial"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(105)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), 11_520)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO, 4_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_ASTRAL.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 8)
                                .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .output(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_MEMORIAL.get(), 1)
                                .energy(65_536_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_thread_unit_memorial"));

                // T5 Miracle (order 106..108)
                PermafrostPantheonRecipeBuilder.create()
                                .order(106)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 32_000)
                                .input(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_MEMORIAL.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 48)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 128)
                                .output(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_MIRACLE.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_speed_unit_miracle"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(107)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 32_000)
                                .input(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_MEMORIAL.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 48)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 128)
                                .output(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_MIRACLE.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_parallel_unit_miracle"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(108)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 32_000)
                                .input(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_MEMORIAL.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 48)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 128)
                                .output(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_MIRACLE.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_thread_unit_miracle"));

                // T6 Fathomless (order 109..111) — Rebalanced to 2,048,000 Weeping Rime +
                // endgame T6 materials
                PermafrostPantheonRecipeBuilder.create()
                                .order(109)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 64_000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME,
                                                2_048_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_MIRACLE.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 64)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_MATTER.get(), 192)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                .output(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_FATHOMLESS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_speed_unit_fathomless"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(110)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 64_000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME,
                                                2_048_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_MIRACLE.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 64)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_MATTER.get(), 192)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                .output(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_FATHOMLESS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_parallel_unit_fathomless"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(111)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 64_000)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME,
                                                2_048_000L)
                                .input(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_MIRACLE.get(), 2)
                                .input(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get(), 64)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 64)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_MATTER.get(), 192)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                .output(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_FATHOMLESS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_thread_unit_fathomless"));

                // Tier 7 (Genesis / 創世級) Sakura Wonderland Units (requires GENESIS_STRICT)
                PermafrostPantheonRecipeBuilder.create()
                                .order(112)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                .input(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_FATHOMLESS.get(), 1)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_GENESIS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_speed_unit_genesis"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(113)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                .input(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_FATHOMLESS.get(), 1)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_GENESIS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_parallel_unit_genesis"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(114)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                .input(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_FATHOMLESS.get(), 1)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .output(ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_GENESIS.get(), 1)
                                .energy(1_048_576_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/sakura_wonderland_thread_unit_genesis"));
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
                                .input(com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier.MEMORIAL
                                                .getBlock(), 1)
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
                unpacking3x3(ModItems.SAKURA_CRYSTAL.get(), ModBlocks.SAKURA_CRYSTAL_BLOCK.get(), output);
                packing3x3(ModBlocks.SAKURA_PEARL_BLOCK.get(), ModItems.SAKURA_PEARL.get(), output);
                unpacking3x3(ModItems.SAKURA_PEARL.get(), ModBlocks.SAKURA_PEARL_BLOCK.get(), output);

                // 霜華靈髓 ⇄ 霜華靈髓塊
                packing3x3(ModBlocks.GLACIAL_PRISM_BLOCK.get(), ModItems.GLACIAL_PRISM.get(), output);
                unpacking3x3(ModItems.GLACIAL_PRISM.get(), ModBlocks.GLACIAL_PRISM_BLOCK.get(), output);

                // 星宇粒 ⇄ 星宇錠、繁櫻粒 ⇄ 繁櫻錠
                packing3x3(ModItems.ASTRAL_INGOT.get(), ModTags.Items.NUGGETS_ASTRAL, output);
                unpacking3x3(ModItems.ASTRAL_NUGGET.get(), ModItems.ASTRAL_INGOT.get(), output);
                packing3x3(ModItems.SAKURA_INGOT.get(), ModTags.Items.NUGGETS_SAKURA, output);
                unpacking3x3(ModItems.SAKURA_NUGGET.get(), ModItems.SAKURA_INGOT.get(), output);

                // 凝能繁櫻錠 ⇄ 凝能繁櫻塊、凝能繁櫻水晶 ⇄ 凝能繁櫻水晶塊、凝能繁櫻珍珠 ⇄ 凝能繁櫻珍珠塊
                packing3x3(ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), ModItems.GALVANIZED_SAKURA_INGOT.get(), output);
                unpacking3x3(ModItems.GALVANIZED_SAKURA_INGOT.get(), ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), output);
                packing3x3(ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get(), ModItems.GALVANIZED_SAKURA_CRYSTAL.get(),
                                output);
                unpacking3x3(ModItems.GALVANIZED_SAKURA_CRYSTAL.get(), ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get(),
                                output);
                packing3x3(ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get(), ModItems.GALVANIZED_SAKURA_PEARL.get(),
                                output);
                unpacking3x3(ModItems.GALVANIZED_SAKURA_PEARL.get(), ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get(),
                                output);

                // 輝光星宇錠 ⇄ 輝光星宇塊
                packing3x3(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), output);
                unpacking3x3(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), output);

                // 繁櫻幻憶合金粒 ⇄ 繁櫻幻憶合金 ⇄ 繁櫻幻憶塊
                packing3x3(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.NUGGETS_SAKURA_MEMORIAL, output);
                unpacking3x3(ModItems.SAKURA_MEMORIAL_NUGGET.get(), ModTags.Items.INGOTS_SAKURA_MEMORIAL, output);
                packing3x3(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), ModTags.Items.INGOTS_SAKURA_MEMORIAL, output);
                unpacking3x3(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.STORAGE_BLOCKS_SAKURA_MEMORIAL,
                                output);

                // 粉 ⇄ 錠/水晶/珍珠 (原版燒煉；Mekanism/MekMM 條件配方位於
                // src/main/resources/data/sakuramemorial/recipe/mekanism/)
                smelting(ModItems.SAKURA_INGOT.get(), ModTags.Items.DUSTS_SAKURA, output, 0.7f, 200);
                blasting(ModItems.SAKURA_INGOT.get(), ModTags.Items.DUSTS_SAKURA, output, 0.7f, 100);
                smelting(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.DUSTS_SAKURA_MEMORIAL, output, 0.7f, 200);
                blasting(ModItems.SAKURA_MEMORIAL_ALLOY.get(), ModTags.Items.DUSTS_SAKURA_MEMORIAL, output, 0.7f, 100);
        }

        private void buildStage1CraftingRecipes(RecipeOutput output) {
                // 1. 材料與機器工作台合成表 (B 節)
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.SAKURA_DYE.get(), 16)
                                .pattern("LPL").pattern("PSP").pattern("LPL")
                                .define('L', Items.CHERRY_LEAVES).define('P', Items.PINK_PETALS)
                                .define('S', Items.CHERRY_SAPLING)
                                .unlockedBy("has_cherry_leaves", has(Items.CHERRY_LEAVES))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_dye"));

                net.minecraft.data.recipes.ShapelessRecipeBuilder
                                .shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.SAKURA_INGOT.get())
                                .requires(ModItems.SAKURA_DYE.get())
                                .requires(Items.COPPER_INGOT, 4).requires(Items.IRON_INGOT, 2)
                                .requires(Items.GOLD_INGOT, 1)
                                .unlockedBy("has_sakura_dye", has(ModItems.SAKURA_DYE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_ingot"));

                net.minecraft.data.recipes.ShapelessRecipeBuilder
                                .shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.ASTRAL_DUST.get(),
                                                64)
                                .requires(Items.NETHER_STAR)
                                .requires(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:sky_dust")), 8)
                                .unlockedBy("has_nether_star", has(Items.NETHER_STAR))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/astral_dust"));

                // Astral Ingot crafting table: 1 Astral Dust + 1 Netherite Ingot -> 4 Astral
                // Ingots!
                net.minecraft.data.recipes.ShapelessRecipeBuilder
                                .shapeless(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.ASTRAL_INGOT.get(),
                                                4)
                                .requires(ModItems.ASTRAL_DUST.get()).requires(Items.NETHERITE_INGOT)
                                .unlockedBy("has_astral_dust", has(ModItems.ASTRAL_DUST.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/astral_ingot"));

                // 繁櫻琉璃 (0D0 / DGD / 0D0)
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS,
                                                ModBlocks.SAKURA_RIURI.get())
                                .pattern(" D ").pattern("DGD").pattern(" D ")
                                .define('D', ModItems.SAKURA_DYE.get())
                                .define('G', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:quartz_glass")))
                                .unlockedBy("has_sakura_dye", has(ModItems.SAKURA_DYE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_riuri"));

                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC,
                                                ModBlocks.SAKURA_MACHINE_CORE.get())
                                .pattern("IGI").pattern("GCG").pattern("IGI")
                                .define('I', ModItems.SAKURA_INGOT.get())
                                .define('G', ModBlocks.SAKURA_RIURI.get())
                                .define('C', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:quartz_block")))
                                .unlockedBy("has_sakura_ingot", has(ModItems.SAKURA_INGOT.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_machine_core"));

                // T2.5 霜櫻晶核 (Frost-Sakura Core) — Sakura Forger
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MACHINE_CORE.get(), 1)
                                .input(ModItems.GLACIAL_PRISM.get(), 8)
                                .input(ModItems.STARDUST_SHARD.get(), 4)
                                .input(ModBlocks.SAKURA_RIURI.get(), 4)
                                .input(ModItems.GALVANIZED_SAKURA_INGOT.get(), 4)
                                .output(ModBlocks.FROST_SAKURA_CORE.get(), 1)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("forger/frost_sakura_core"));

                // T4 繁櫻幻憶機器核心 (Sakura Memorial Machine Core) — Sakura Forger, chained from Frost-Sakura Core
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 8)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 4)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 4)
                                .output(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .energy(32_000.0).time(120)
                                .save(output, machineRecipeId("forger/sakura_memorial_machine_core"));

                // 15. 繁櫻嬗變儀 (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(Items.WATER_BUCKET, 2)
                                .input(Items.LAVA_BUCKET, 2)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:entropy_manipulator")), 1)
                                .output(ModBlocks.SAKURA_PHASOR.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_phasor"));

                // 16. 繁櫻鍛冶儀 (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(Items.FLINT_AND_STEEL, 1)
                                .input(Items.BLAZE_ROD, 8)
                                .input(Items.MAGMA_BLOCK, 4)
                                .input(Items.BLAST_FURNACE, 2)
                                .output(ModBlocks.SAKURA_CALCINER.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_calciner"));

                // 17. 繁櫻培育儀 (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(Items.FLOWER_POT, 4)
                                .input(appeng.core.definitions.AEBlocks.GROWTH_ACCELERATOR.asItem(), 4)
                                .input(Items.MOSS_BLOCK, 4)
                                .output(ModBlocks.SAKURA_GERMINATOR.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_germinator"));

                // 18. 繁櫻坍縮儀 (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 8)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:condenser")), 4)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:matter_cannon")), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 4)
                                .output(ModBlocks.SAKURA_COLLAPSOR.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_collapsor"));

                // 19. 繁櫻模造儀 (Sakura Forger — NO blank_module!)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(ModItems.ENLIGHTENED_ASTRAL_PRESS.get(), 1)
                                .input(ModItems.SAKURA_MEMORIAL_PRESS.get(), 1)
                                .input(Items.STICKY_PISTON, 4)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:inscriber")), 2)
                                .output(ModBlocks.SAKURA_SYNTHESIZER.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_synthesizer"));

                // 20. 繁櫻解絡儀 (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(Items.PISTON, 4)
                                .input(Items.HOPPER, 4)
                                .input(Items.IRON_BARS, 8)
                                .output(ModBlocks.SAKURA_DISINTEGRATOR.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_disintegrator"));

                // 21. 繁櫻匯鑄儀
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC,
                                                ModBlocks.SAKURA_POLYMERIZER.get())
                                .pattern("IBI").pattern("BCB").pattern("IHI")
                                .define('I', ModItems.ASTRAL_INGOT.get())
                                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                                .define('B', Tags.Items.CHESTS)
                                .define('H', Items.HOPPER)
                                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_polymerizer"));

                // 22. 繁櫻迴流儀
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC,
                                                ModBlocks.SAKURA_REFLUENTOR.get())
                                .pattern("ISI").pattern("LCL").pattern("ITI")
                                .define('I', ModItems.ASTRAL_INGOT.get())
                                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                                .define('S', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:charged_staff")))
                                .define('T', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:sky_stone_tank")))
                                .define('L', Items.SEA_LANTERN)
                                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_refluentor"));

                // 22b. 繁櫻凝能儀 (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:charger")), 4)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:dense_energy_cell")), 2)
                                .input(ModBlocks.GALVANIZED_SAKURA_BLOCK.get(), 2)
                                .output(ModBlocks.SAKURA_GALVANIZER.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_galvanizer"));

                // 22b2. 繁櫻匠作站 (Sakura Forger)
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.SAKURA_FORGER.get())
                                .pattern("IBI").pattern("ACA").pattern("IMI")
                                .define('I', ModItems.ASTRAL_INGOT.get())
                                .define('B', ModItems.BLANK_MODULE.get())
                                .define('A', Items.ANVIL)
                                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                                .define('M', Items.CRAFTING_TABLE)
                                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_forger"));

                // 繁櫻占位符 (16x): CCC / CSC / CCC (S = 繁櫻塊, C = #c:coins)
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC,
                                                ModItems.SAKURA_PLACEHOLDER.get(), 16)
                                .pattern("CCC").pattern("CSC").pattern("CCC")
                                .define('C', ModTags.Items.COINS)
                                .define('S', ModBlocks.SAKURA_BLOCK.get())
                                .unlockedBy("has_sakura_block", has(ModBlocks.SAKURA_BLOCK.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_placeholder"));

                // 繁櫻幻憶卡: CCC / CMC / CCC (C = 繁櫻水晶, M = AE2 記憶卡)
                net.minecraft.world.item.Item ae2MemoryCard = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:memory_card"));
                if (ae2MemoryCard != Items.AIR) {
                        net.minecraft.data.recipes.ShapedRecipeBuilder
                                        .shaped(net.minecraft.data.recipes.RecipeCategory.TOOLS,
                                                        ModItems.SAKURA_MEMORIAL_CARD.get())
                                        .pattern("CCC").pattern("CMC").pattern("CCC")
                                        .define('C', ModItems.SAKURA_CRYSTAL.get())
                                        .define('M', ae2MemoryCard)
                                        .unlockedBy("has_sakura_crystal", has(ModItems.SAKURA_CRYSTAL.get()))
                                        .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                        "crafting/sakura_memorial_card"));
                }

                // 隱藏機器 NBT 清空配方（CustomRecipe，JEI 預設不顯示）
                net.minecraft.data.recipes.SpecialRecipeBuilder
                                .special(com.sakurarina.sakuramemorial.recipe.ClearMachineNbtRecipe::new)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/clear_machine_nbt"));

                // 22c. 繁櫻發電儀 (Sakura Generator)
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC,
                                                ModBlocks.SAKURA_GENERATOR.get())
                                .pattern("SFS").pattern("RCR").pattern("GIG")
                                .define('C', ModBlocks.SAKURA_MACHINE_CORE.get())
                                .define('S', ModItems.SAKURA_INGOT.get())
                                .define('F', Items.BLAST_FURNACE)
                                .define('R', Items.REDSTONE_BLOCK)
                                .define('G', ModItems.GALVANIZED_SAKURA_CRYSTAL.get())
                                .define('I', ModItems.ASTRAL_INGOT.get())
                                .unlockedBy("has_core", has(ModBlocks.SAKURA_MACHINE_CORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_generator"));

                // 22c2. 繁櫻混合儀 (Sakura Forger — T2.5 霜櫻晶核)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 1)
                                .input(ModItems.ASTRAL_INGOT.get(), 8)
                                .input(Items.BREWING_STAND, 2)
                                .input(Items.GLASS_BOTTLE, 4)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:sky_stone_tank")), 2)
                                .input(ModItems.GLACIAL_PRISM.get(), 4)
                                .output(ModBlocks.SAKURA_MIXER.get(), 1)
                                .energy(24_000.0).time(120)
                                .save(output, machineRecipeId("forger/sakura_mixer"));

                // 22c3. 繁櫻灌裝站 (Sakura Forger — T2.5 霜櫻晶核)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 1)
                                .input(ModItems.ASTRAL_INGOT.get(), 8)
                                .input(Items.BUCKET, 2)
                                .input(Items.DISPENSER, 1)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:sky_stone_tank")), 2)
                                .input(ModItems.GLACIAL_PRISM.get(), 4)
                                .output(ModBlocks.SAKURA_BOTTLING_STATION.get(), 1)
                                .energy(24_000.0).time(120)
                                .save(output, machineRecipeId("forger/sakura_bottling_station"));

                // 22c4. 繁櫻汐影儀 (Sakura Forger — T2.5 霜櫻晶核)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 1)
                                .input(ModItems.ASTRAL_INGOT.get(), 8)
                                .input(Items.FISHING_ROD, 1)
                                .input(Items.WATER_BUCKET, 2)
                                .input(Items.PRISMARINE_SHARD, 4)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:sky_stone_tank")), 2)
                                .output(ModBlocks.SAKURA_TIDEVEIL.get(), 1)
                                .energy(24_000.0).time(120)
                                .save(output, machineRecipeId("forger/sakura_tideveil"));

                // 22c5. 繁櫻共鳴儀 (Sakura Forger — T2.5 霜櫻晶核)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 1)
                                .input(ModItems.ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_PEARL.get(), 4)
                                .input(Items.AMETHYST_BLOCK, 4)
                                .input(Items.BOOKSHELF, 4)
                                .input(Items.NOTE_BLOCK, 2)
                                .output(ModBlocks.SAKURA_HARMONIZER.get(), 1)
                                .energy(24_000.0).time(120)
                                .save(output, machineRecipeId("forger/sakura_harmonizer"));

                // 22c6. 繁櫻百匯儀 (Sakura Forger — T2.5 霜櫻晶核, NO blank_module!)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 1)
                                .input(ModItems.ASTRAL_INGOT.get(), 8)
                                .input(Items.EMERALD_BLOCK, 4)
                                .input(Items.BELL, 1)
                                .input(Items.GOLD_BLOCK, 4)
                                .input(Items.CHEST, 2)
                                .output(ModBlocks.SAKURA_EMPORIUM.get(), 1)
                                .energy(24_000.0).time(120)
                                .save(output, machineRecipeId("forger/sakura_emporium"));

                // 22c6b. 繁櫻真空站 (Sakura Forger — T2.5 霜櫻晶核)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.FROST_SAKURA_CORE.get(), 1)
                                .input(ModItems.ASTRAL_INGOT.get(), 8)
                                .input(ModBlocks.SAKURA_RIURI.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 2)
                                .input(Items.BUCKET, 4)
                                .input(Items.HOPPER, 2)
                                .output(ModBlocks.SAKURA_VACUUM_STATION.get(), 1)
                                .energy(24_000.0).time(120)
                                .save(output, machineRecipeId("forger/sakura_vacuum_station"));

                // 22c7. 繁櫻碎星儀 (Sakura Forger — T4 繁櫻幻憶機器核心)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(Items.NETHERITE_PICKAXE, 1)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:annihilation_plane")), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 4)
                                .output(ModBlocks.SAKURA_STARBREAKER.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_starbreaker"));

                // 22c8. 繁櫻織夢儀 & 繁櫻構築儀 (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 2)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 12)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 8)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 8)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 4)
                                .output(ModBlocks.SAKURA_DREAMWEAVER.get(), 1)
                                .energy(96_000.0).time(180)
                                .save(output, machineRecipeId("forger/sakura_dreamweaver"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 2)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 12)
                                .input(ModBlocks.ENERGY_CELL_MEMORIAL.get(), 2)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:molecular_assembler")), 8)
                                .output(ModBlocks.SAKURA_FABRICATOR.get(), 1)
                                .energy(96_000.0).time(180)
                                .save(output, machineRecipeId("forger/sakura_fabricator"));

                // 22d. 7-tier Energy Cells (Sakura -> Glacial -> Astral -> Memorial -> Miracle
                // -> Fathomless -> Genesis)
                net.minecraft.world.item.Item denseEnergyCell = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:dense_energy_cell"));
                if (denseEnergyCell != Items.AIR) {
                        upgradeCardSurround(output, "crafting/energy_cell_sakura",
                                        ModBlocks.ENERGY_CELL_SAKURA.get(), denseEnergyCell,
                                        ModItems.SAKURA_CRYSTAL.get());
                }
                upgradeCardSurround(output, "crafting/energy_cell_glacial",
                                ModBlocks.ENERGY_CELL_GLACIAL.get(), ModBlocks.ENERGY_CELL_SAKURA.get(),
                                ModItems.GLACIAL_PRISM.get());
                upgradeCardSurround(output, "crafting/energy_cell_astral",
                                ModBlocks.ENERGY_CELL_ASTRAL.get(), ModBlocks.ENERGY_CELL_GLACIAL.get(),
                                ModItems.ENLIGHTENED_ASTRAL_INGOT.get());
                upgradeCardSurround(output, "crafting/energy_cell_memorial",
                                ModBlocks.ENERGY_CELL_MEMORIAL.get(), ModBlocks.ENERGY_CELL_ASTRAL.get(),
                                ModItems.SAKURA_MEMORIAL_ALLOY.get());
                // T5 Miracle Energy Cell: moved to Permafrost Pantheon (MIRACLE tier, requires MIRACLE_RELIC)
                PermafrostPantheonRecipeBuilder.create()
                                .order(159)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModBlocks.ENERGY_CELL_MEMORIAL.get(), 1)
                                .input(ModItems.MIRACLE_MATTER.get(), 8)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 4)
                                .input(Items.NETHER_STAR, 1)
                                .output(ModBlocks.ENERGY_CELL_MIRACLE.get(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/energy_cell_miracle"));
                PermafrostPantheonRecipeBuilder.create()
                                .order(160)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ABYSSAL_DREAD,
                                                1_000L)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 4)
                                .input(ModBlocks.ENERGY_CELL_MIRACLE.get(), 1)
                                .output(ModBlocks.ENERGY_CELL_FATHOMLESS.get(), 1)
                                .energy(16_000_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/energy_cell_fathomless"));
                PermafrostPantheonRecipeBuilder.create()
                                .order(161)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.GENESIS_QUINTESSENCE,
                                                1_000L)
                                .input(ModItems.GENESIS_CODEX.get(), 1)
                                .input(ModBlocks.ENERGY_CELL_FATHOMLESS.get(), 1)
                                .output(ModBlocks.ENERGY_CELL_GENESIS.get(), 1)
                                .energy(1_000_000_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/energy_cell_genesis"));

                // 23. 繁櫻幻憶驅動器 (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:drive")), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 4)
                                .output(ModBlocks.SAKURA_MEMORIAL_DRIVE.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_memorial_drive"));

                // 24. 繁櫻幻憶樣板供應器 (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:pattern_provider")), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 4)
                                .output(ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_memorial_pattern_provider"));

                // 25. 繁櫻幻憶接口 (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:interface")), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 4)
                                .output(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get(), 1)
                                .energy(48_000.0).time(140)
                                .save(output, machineRecipeId("forger/sakura_memorial_interface"));

                // 26. 1M ~ 256M Storage Components (Sakura Forger — 1k..256k remain on Crafting Table)
                var comp256kForForger = ModItems.STORAGE_COMPONENTS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_256K).get();
                var comp1mForForger = ModItems.STORAGE_COMPONENTS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_1M).get();
                var comp4mForForger = ModItems.STORAGE_COMPONENTS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_4M).get();
                var comp16mForForger = ModItems.STORAGE_COMPONENTS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_16M).get();
                var comp64mForForger = ModItems.STORAGE_COMPONENTS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_64M).get();
                var comp256mForForger = ModItems.STORAGE_COMPONENTS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_256M).get();
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(comp256kForForger, 3)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 8)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4)
                                .output(comp1mForForger, 1)
                                .energy(16_000.0).time(80)
                                .save(output, machineRecipeId("forger/sakura_memorial_storage_component_1m"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(comp1mForForger, 3)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 12)
                                .input(ModBlocks.SAKURA_MEMORIAL_RIURI.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 8)
                                .output(comp4mForForger, 1)
                                .energy(32_000.0).time(100)
                                .save(output, machineRecipeId("forger/sakura_memorial_storage_component_4m"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(comp4mForForger, 3)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 12)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 12)
                                .output(comp16mForForger, 1)
                                .energy(64_000.0).time(120)
                                .save(output, machineRecipeId("forger/sakura_memorial_storage_component_16m"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(comp16mForForger, 3)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 2)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 12)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 8)
                                .output(comp64mForForger, 1)
                                .energy(128_000.0).time(200)
                                .save(output, machineRecipeId("forger/sakura_memorial_storage_component_64m"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(comp64mForForger, 3)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 4)
                                .input(ModItems.MIRACLE_MATTER.get(), 12)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 8)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 4)
                                .output(comp256mForForger, 1)
                                .energy(256_000.0).time(160)
                                .save(output, machineRecipeId("forger/sakura_memorial_storage_component_256m"));

                // 27. Fathomless Coin Emporium Trades (function slot: Fathomless Sigil, unconsumed)
                ResourceLocation fathomlessSigilGroup = ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "fathomless_sigil");
                // 6 Spawn Eggs (all output x1)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 2)
                                .input(Items.SCULK_CATALYST, 4)
                                .output(Items.WARDEN_SPAWN_EGG, 1)
                                .energy(32_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_warden_spawn_egg"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 2)
                                .input(Items.PURPUR_BLOCK, 16)
                                .output(Items.SHULKER_SPAWN_EGG, 1)
                                .energy(32_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_shulker_spawn_egg"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 2)
                                .input(Items.FERMENTED_SPIDER_EYE, 16)
                                .output(Items.WITCH_SPAWN_EGG, 1)
                                .energy(32_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_witch_spawn_egg"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 1)
                                .input(Items.BONE_BLOCK, 16)
                                .output(Items.SKELETON_SPAWN_EGG, 1)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_skeleton_spawn_egg"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 1)
                                .input(Items.BLAZE_ROD, 16)
                                .output(Items.BLAZE_SPAWN_EGG, 1)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_blaze_spawn_egg"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 1)
                                .input(Items.ENDER_PEARL, 16)
                                .output(Items.ENDERMAN_SPAWN_EGG, 1)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_enderman_spawn_egg"));
                // 10 Exploration Treasures
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 1)
                                .input(Items.SCULK, 16)
                                .output(Items.ECHO_SHARD, 16)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_echo_shard"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 1)
                                .input(Items.GOLDEN_APPLE, 8)
                                .output(Items.ENCHANTED_GOLDEN_APPLE, 8)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_enchanted_golden_apple"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 1)
                                .input(Items.DIAMOND, 7)
                                .input(Items.NETHERITE_INGOT, 1)
                                .output(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE, 1)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_netherite_upgrade"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 4)
                                .input(Items.GLASS_BOTTLE, 64)
                                .output(Items.DRAGON_BREATH, 64)
                                .energy(32_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_dragon_breath"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 1)
                                .input(Items.SEA_LANTERN, 64)
                                .output(Items.HEART_OF_THE_SEA, 1)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_heart_of_the_sea"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 1)
                                .input(Items.DIAMOND_SWORD, 1)
                                .input(Items.HEART_OF_THE_SEA, 1)
                                .output(Items.TRIDENT, 1)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_trident"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 2)
                                .input(Items.ANVIL, 4)
                                .input(Items.HEART_OF_THE_SEA, 1)
                                .output(Items.HEAVY_CORE, 1)
                                .energy(32_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_heavy_core"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 2)
                                .input(Items.PHANTOM_MEMBRANE, 8)
                                .input(Items.END_ROD, 4)
                                .input(Items.PURPUR_BLOCK, 16)
                                .output(Items.ELYTRA, 1)
                                .energy(32_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_elytra"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 2)
                                .input(Items.WITHER_SKELETON_SKULL, 1)
                                .input(Items.DRAGON_BREATH, 8)
                                .output(Items.DRAGON_HEAD, 1)
                                .energy(32_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_dragon_head"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_EMPORIUM)
                                .recipeGroup(fathomlessSigilGroup)
                                .input(ModItems.FATHOMLESS_COIN.get(), 3)
                                .input(Items.DRAGON_EGG, 1)
                                .output(Items.DRAGON_EGG, 2)
                                .energy(32_000.0).time(100)
                                .save(output, machineRecipeId("emporium/fathomless_dragon_egg"));

                // 28. Option Alpha Mob Heads in Sakura Refluentor (function slot: ae2:tiny_tnt)
                ResourceLocation tinyTntGroup = ResourceLocation.parse("ae2:tiny_tnt");
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                .recipeGroup(tinyTntGroup)
                                .input(Items.LIGHTNING_ROD, 1)
                                .input(Items.GUNPOWDER, 8)
                                .input(Items.BONE_BLOCK, 16)
                                .output(Items.SKELETON_SKULL, 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("refluentor/mob_head_skeleton_skull"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                .recipeGroup(tinyTntGroup)
                                .input(Items.LIGHTNING_ROD, 1)
                                .input(Items.GUNPOWDER, 8)
                                .input(Items.ROTTEN_FLESH, 64)
                                .output(Items.ZOMBIE_HEAD, 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("refluentor/mob_head_zombie_head"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                .recipeGroup(tinyTntGroup)
                                .input(Items.LIGHTNING_ROD, 1)
                                .input(Items.GUNPOWDER, 8)
                                .input(Items.TNT, 8)
                                .output(Items.CREEPER_HEAD, 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("refluentor/mob_head_creeper_head"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                .recipeGroup(tinyTntGroup)
                                .input(Items.LIGHTNING_ROD, 1)
                                .input(Items.GUNPOWDER, 8)
                                .input(Items.GOLD_BLOCK, 4)
                                .input(Items.PORKCHOP, 16)
                                .output(Items.PIGLIN_HEAD, 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("refluentor/mob_head_piglin_head"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_REFLUENTOR)
                                .recipeGroup(tinyTntGroup)
                                .input(Items.SKELETON_SKULL, 1)
                                .input(Items.COAL_BLOCK, 8)
                                .input(Items.WITHER_ROSE, 1)
                                .output(Items.WITHER_SKELETON_SKULL, 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("refluentor/mob_head_wither_skeleton_skull"));

                // 幻憶手杖: 00M / 0A0 / A00
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.TOOLS, ModItems.MEMORIAL_STAFF.get())
                                .pattern("  M").pattern(" A ").pattern("A  ")
                                .define('A', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                                .define('M', ModItems.SAKURA_MEMORIAL_ALLOY.get())
                                .unlockedBy("has_sakura_memorial_alloy", has(ModItems.SAKURA_MEMORIAL_ALLOY.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/memorial_staff"));

                // 幻夢法杖: M00 / 0S0 / 00S（斜向左上擺放，呈法杖形態，已去奇蹟化）
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.TOOLS, ModItems.DREAMWAND.get())
                                .pattern("M  ").pattern(" S ").pattern("  S")
                                .define('M', ModItems.SAKURA_MEMORIAL_PROCESSOR.get())
                                .define('S', ModItems.SAKURA_MEMORIAL_ALLOY.get())
                                .unlockedBy("has_sakura_memorial_processor", has(ModItems.SAKURA_MEMORIAL_PROCESSOR.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/dreamwand"));

                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.BLANK_MODULE.get())
                                .pattern(" I ").pattern("ICI").pattern(" I ")
                                .define('I', ModItems.ASTRAL_INGOT.get())
                                .define('C', ModItems.SAKURA_INGOT.get())
                                .unlockedBy("has_astral_ingot", has(ModItems.ASTRAL_INGOT.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/blank_module"));

                // 繁櫻幻憶壓印模板: ALA / CBE / AIA
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC,
                                                ModItems.SAKURA_MEMORIAL_PRESS.get())
                                .pattern("ALA").pattern("CBE").pattern("AIA")
                                .define('A', ModItems.SAKURA_MEMORIAL_ALLOY.get())
                                .define('L', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:logic_processor_press")))
                                .define('C', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:calculation_processor_press")))
                                .define('B', ModBlocks.SAKURA_CRYSTAL_BLOCK.get())
                                .define('E', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:engineering_processor_press")))
                                .define('I', Items.IRON_BLOCK)
                                .unlockedBy("has_sakura_memorial_alloy", has(ModItems.SAKURA_MEMORIAL_ALLOY.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/sakura_memorial_press"));

                // 輝光星宇壓印模板: ISI / GBG / IGI
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC,
                                                ModItems.ENLIGHTENED_ASTRAL_PRESS.get())
                                .pattern("ISI").pattern("GBG").pattern("IGI")
                                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                                .define('S', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:silicon_press")))
                                .define('G', Items.GLOWSTONE)
                                .define('B', ModBlocks.SAKURA_CRYSTAL_BLOCK.get())
                                .unlockedBy("has_enlightened_astral_ingot",
                                                has(ModItems.ENLIGHTENED_ASTRAL_INGOT.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/enlightened_astral_press"));

                // 寰宇壓印模板 (通用壓印模板): LGC / IBI / EMS
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.COSMILITE_PRESS.get())
                                .pattern("LGC").pattern("IBI").pattern("EMS")
                                .define('L', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:logic_processor_press")))
                                .define('C', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:calculation_processor_press")))
                                .define('E', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:engineering_processor_press")))
                                .define('S', net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:silicon_press")))
                                .define('G', ModItems.ENLIGHTENED_ASTRAL_PRESS.get())
                                .define('M', ModItems.SAKURA_MEMORIAL_PRESS.get())
                                .define('I', ModItems.ENLIGHTENED_ASTRAL_INGOT.get())
                                .define('B', ModItems.SAKURA_MEMORIAL_ALLOY.get())
                                .unlockedBy("has_sakura_memorial_alloy", has(ModItems.SAKURA_MEMORIAL_ALLOY.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "crafting/cosmilite_press"));

                // 3. Upgrade Cards (T1~T3 + AE Output + Environment -> Sakura Forger; T4~T7 -> Permafrost Pantheon)
                var speedCard = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:speed_card"));
                var energyCard = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:energy_card"));
                var capacityCard = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:capacity_card"));
                var advancedCard = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:advanced_card"));
                var importBus = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:import_bus"));
                var storageBus = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:storage_bus"));
                var ae2Interface = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:interface"));
                var wirelessReceiver = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:wireless_receiver"));
                var wirelessBooster = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:wireless_booster"));
                var denseCellItem = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:dense_energy_cell"));
                var craftingAccel = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:crafting_accelerator"));
                var cellComp16k = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:cell_component_16k"));
                var cellComp64k = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:cell_component_64k"));
                var cellComp256k = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:cell_component_256k"));
                var skyDust = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:sky_dust"));

                // Environment Sampling Cards (Sakura Forger, T4 Memorial tier)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(advancedCard, 1)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 2)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 1)
                                .input(Items.COMPASS, 1)
                                .input(ModItems.GLACIAL_PRISM.get(), 2)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 2)
                                .output(ModItems.BIOME_CARD.get(), 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("forger/biome_card"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(advancedCard, 1)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 2)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 1)
                                .input(ModItems.SAKURA_PEARL.get(), 2)
                                .input(Items.ENDER_EYE, 2)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 2)
                                .output(ModItems.DIMENSION_CARD.get(), 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("forger/dimension_card"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(advancedCard, 1)
                                .input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 2)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 1)
                                .input(skyDust, 4)
                                .input(ModItems.STARDUST_SHARD.get(), 2)
                                .input(Items.CLOCK, 1)
                                .output(ModItems.HEIGHT_CARD.get(), 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("forger/height_card"));

                // AE Output Card (Sakura Forger — restored full bus/interface/wireless base + Galvanized Sakura)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(importBus, 1)
                                .input(storageBus, 1)
                                .input(ae2Interface, 1)
                                .input(wirelessReceiver, 1)
                                .input(wirelessBooster, 4)
                                .input(ModItems.GALVANIZED_SAKURA_CRYSTAL.get(), 4)
                                .input(ModItems.GALVANIZED_SAKURA_PEARL.get(), 2)
                                .output(ModItems.AE_OUTPUT_CARD.get(), 1)
                                .energy(16_000.0).time(100)
                                .save(output, machineRecipeId("forger/ae_output_card"));

                // T1 Sakura tier (Sakura Forger, rebalanced)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(speedCard, 2)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 8)
                                .input(ModItems.GALVANIZED_SAKURA_CRYSTAL.get(), 4)
                                .output(ModItems.SAKURA_ACCELERATION_CARD.get(), 1)
                                .energy(8_000.0).time(80)
                                .save(output, machineRecipeId("forger/sakura_acceleration_card"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(energyCard, 2)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 8)
                                .input(ModItems.GALVANIZED_SAKURA_INGOT.get(), 4)
                                .input(denseCellItem, 1)
                                .output(ModItems.SAKURA_ENERGY_CARD.get(), 1)
                                .energy(8_000.0).time(80)
                                .save(output, machineRecipeId("forger/sakura_energy_card"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(capacityCard, 2)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 8)
                                .input(Items.SHULKER_SHELL, 2)
                                .input(cellComp16k, 1)
                                .output(ModItems.SAKURA_CAPACITY_CARD.get(), 1)
                                .energy(8_000.0).time(80)
                                .save(output, machineRecipeId("forger/sakura_capacity_card"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(advancedCard, 4)
                                .input(ModItems.GALVANIZED_SAKURA_INGOT.get(), 8)
                                .input(Items.SEA_LANTERN, 2)
                                .input(Items.END_ROD, 2)
                                .input(Items.GLOWSTONE, 2)
                                .input(craftingAccel, 2)
                                .output(ModItems.SAKURA_PARALLEL_CARD.get(), 1)
                                .energy(8_000.0).time(80)
                                .save(output, machineRecipeId("forger/sakura_parallel_card"));

                // Upgrade chains for all 4 card types (T2~T3 in Forger; T4~T7 in Permafrost Pantheon)
                String[] cardKinds = { "acceleration", "parallel", "energy", "capacity" };
                net.minecraft.world.item.Item[][] cardTiers = {
                                { ModItems.SAKURA_ACCELERATION_CARD.get(), ModItems.GLACIAL_ACCELERATION_CARD.get(),
                                                ModItems.ASTRAL_ACCELERATION_CARD.get(),
                                                ModItems.MEMORIAL_ACCELERATION_CARD.get(),
                                                ModItems.MIRACLE_ACCELERATION_CARD.get(),
                                                ModItems.FATHOMLESS_ACCELERATION_CARD.get(),
                                                ModItems.GENESIS_ACCELERATION_CARD.get() },
                                { ModItems.SAKURA_PARALLEL_CARD.get(), ModItems.GLACIAL_PARALLEL_CARD.get(),
                                                ModItems.ASTRAL_PARALLEL_CARD.get(),
                                                ModItems.MEMORIAL_PARALLEL_CARD.get(),
                                                ModItems.MIRACLE_PARALLEL_CARD.get(),
                                                ModItems.FATHOMLESS_PARALLEL_CARD.get(),
                                                ModItems.GENESIS_PARALLEL_CARD.get() },
                                { ModItems.SAKURA_ENERGY_CARD.get(), ModItems.GLACIAL_ENERGY_CARD.get(),
                                                ModItems.ASTRAL_ENERGY_CARD.get(),
                                                ModItems.MEMORIAL_ENERGY_CARD.get(), ModItems.MIRACLE_ENERGY_CARD.get(),
                                                ModItems.FATHOMLESS_ENERGY_CARD.get(),
                                                ModItems.GENESIS_ENERGY_CARD.get() },
                                { ModItems.SAKURA_CAPACITY_CARD.get(), ModItems.GLACIAL_CAPACITY_CARD.get(),
                                                ModItems.ASTRAL_CAPACITY_CARD.get(),
                                                ModItems.MEMORIAL_CAPACITY_CARD.get(),
                                                ModItems.MIRACLE_CAPACITY_CARD.get(),
                                                ModItems.FATHOMLESS_CAPACITY_CARD.get(),
                                                ModItems.GENESIS_CAPACITY_CARD.get() }
                };
                var comp1mCard = ModItems.STORAGE_COMPONENTS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_1M).get();
                var comp16mCard = ModItems.STORAGE_COMPONENTS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_16M).get();

                for (int k = 0; k < cardKinds.length; k++) {
                        String kind = cardKinds[k];
                        boolean isParallel = "parallel".equals(kind);
                        boolean isCapacity = "capacity".equals(kind);
                        boolean isDoubleFathomless = isParallel || isCapacity;
                        net.minecraft.world.item.Item[] t = cardTiers[k];

                        // T2 Glacial (Sakura Forger, 16,000 AE, 100t)
                        var glacialB = SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                        .input(t[0], 1);
                        if (isParallel) {
                                glacialB.input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 4)
                                                .input(ModItems.STARDUST_SHARD.get(), 16)
                                                .input(craftingAccel, 4);
                        } else if (isCapacity) {
                                glacialB.input(ModItems.GLACIAL_PRISM.get(), 16)
                                                .input(Items.SHULKER_SHELL, 4)
                                                .input(cellComp64k, 1);
                        } else {
                                glacialB.input(ModItems.GLACIAL_PRISM.get(), 8)
                                                .input(ModItems.STARDUST_SHARD.get(), 4);
                        }
                        glacialB.output(t[1], 1)
                                        .energy(16_000.0).time(100)
                                        .save(output, machineRecipeId("forger/glacial_" + kind + "_card"));

                        // T3 Astral (Sakura Forger, 32,000 AE, 120t)
                        var astralB = SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                        .input(t[1], 1);
                        if (isParallel) {
                                astralB.input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 4)
                                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 16)
                                                .input(ModBlocks.SAKURA_PEARL_BLOCK.get(), 2);
                        } else if (isCapacity) {
                                astralB.input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 16)
                                                .input(Items.SHULKER_SHELL, 8)
                                                .input(cellComp256k, 1);
                        } else {
                                astralB.input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 8)
                                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 4);
                        }
                        astralB.output(t[2], 1)
                                        .energy(32_000.0).time(120)
                                        .save(output, machineRecipeId("forger/astral_" + kind + "_card"));

                        // T4 Memorial (Permafrost Pantheon, minTier = MEMORIAL, de-liquid-memoried & relic-gated)
                        var memorialB = PermafrostPantheonRecipeBuilder.create()
                                        .order(162 + k * 4)
                                        .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL)
                                        .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source().get(), isParallel ? 8_000 : 4_000)
                                        .input(ModItems.MEMORIAL_RELIC.get(), 1)
                                        .input(t[2], 1);
                        if (isParallel) {
                                memorialB.input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 4)
                                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 24)
                                                .input(ModItems.MEMORIAL_FOLIO.get(), 8);
                        } else if (isCapacity) {
                                memorialB.input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 24)
                                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 12)
                                                .input(comp1mCard, 1);
                        } else {
                                memorialB.input(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 16)
                                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 8);
                        }
                        memorialB.output(t[3], 1)
                                        .energy(4_096_000.0)
                                        .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                        "pantheon/memorial_" + kind + "_card"));

                        // T5 Miracle (Permafrost Pantheon, minTier = MIRACLE, requires MIRACLE_RELIC)
                        var miracleB = PermafrostPantheonRecipeBuilder.create()
                                        .order(163 + k * 4)
                                        .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                        .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), isParallel ? 16_000 : 8_000)
                                        .input(ModItems.MIRACLE_RELIC.get(), 1)
                                        .input(t[3], 1);
                        if (isParallel) {
                                miracleB.input(ModItems.MIRACLE_MATTER.get(), 32)
                                                .input(ModItems.MIRACLE_PROCESSOR.get(), 16)
                                                .input(Items.NETHER_STAR, 4);
                        } else if (isCapacity) {
                                miracleB.input(ModItems.MIRACLE_MATTER.get(), 24)
                                                .input(ModItems.MIRACLE_PROCESSOR.get(), 12)
                                                .input(comp16mCard, 1);
                        } else {
                                miracleB.input(ModItems.MIRACLE_MATTER.get(), 16)
                                                .input(ModItems.MIRACLE_PROCESSOR.get(), 8)
                                                .input(Items.NETHER_STAR, 2);
                        }
                        miracleB.output(t[4], 1)
                                        .energy(16_384_000.0)
                                        .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                        "pantheon/miracle_" + kind + "_card"));

                        // T6 Fathomless (Permafrost Pantheon, minTier = FATHOMLESS; 2x for parallel & capacity!)
                        int mult = isDoubleFathomless ? 2 : 1;
                        PermafrostPantheonRecipeBuilder.create()
                                        .order(164 + k * 4)
                                        .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS)
                                        .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(), 16_000 * mult)
                                        .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ABYSSAL_DREAD,
                                                        16_000L * mult)
                                        .input(ModItems.FATHOMLESS_SIGIL.get(), 4 * mult)
                                        .input(ModItems.MIRACLE_PROCESSOR.get(), 16 * mult)
                                        .input(ModItems.MIRACLE_MATTER.get(), 64 * mult)
                                        .input(t[4], 1)
                                        .output(t[5], 1)
                                        .energy(256_000_000.0)
                                        .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                        "pantheon/fathomless_" + kind + "_card"));

                        // T7 Genesis (Permafrost Pantheon, Requirement.GENESIS_STRICT)
                        PermafrostPantheonRecipeBuilder.create()
                                        .order(165 + k * 4)
                                        .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                        .keyInput(com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.GENESIS_QUINTESSENCE,
                                                        1_000L)
                                        .input(ModItems.GENESIS_CODEX.get(), 1)
                                        .input(t[5], 1)
                                        .output(t[6], 1)
                                        .energy(1_000_000_000.0)
                                        .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                        "pantheon/genesis_" + kind + "_card"));
                }
        }

        private void upgradeCardSurround(RecipeOutput output, String path, net.minecraft.world.level.ItemLike result,
                        net.minecraft.world.level.ItemLike baseCard, net.minecraft.world.level.ItemLike lowerCard) {
                net.minecraft.data.recipes.ShapedRecipeBuilder
                                .shaped(net.minecraft.data.recipes.RecipeCategory.MISC, result)
                                .pattern("LLL").pattern("LBL").pattern("LLL")
                                .define('B', baseCard)
                                .define('L', lowerCard)
                                .unlockedBy("has_base_card", has(baseCard))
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

        private void addCoinStampIngot(RecipeOutput output, String name,
                        net.minecraft.tags.TagKey<net.minecraft.world.item.Item> inputTag,
                        net.minecraft.world.level.ItemLike coin) {
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_SYNTHESIZER)
                                .recipeGroup(ModuleRecipeGroups.COIN_MOLD)
                                .input(inputTag, 1)
                                .output(coin, 3)
                                .energy(800.0).time(60)
                                .save(output, machineRecipeId("synthesizer/coin_" + name + "_from_ingot"));
        }

        private void addCoinStampNugget(RecipeOutput output, String name,
                        net.minecraft.tags.TagKey<net.minecraft.world.item.Item> nuggetTag,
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
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse(ae2BuddingId)), 1)
                                .output(result, 1)
                                .energy(2000.0).time(100)
                                .save(output, machineRecipeId("refluentor/dye_" + tier + "_budding_sakura_crystal"));
        }

        // ==================== Mnemosyne Athenaeum Recipes ====================
        private void buildMnemosyneAthenaeumRecipes(RecipeOutput output) {
                // Building blocks & bulk essentials (Permafrost Pantheon, NONE / Base tier, unchanged cost)
                PermafrostPantheonRecipeBuilder.create()
                                .order(118)
                                .input(Items.SMOOTH_QUARTZ, 4)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 4)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 1)
                                .output(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 8)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_casing"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(118)
                                .input(ModBlocks.SAKURA_PEARL_BLOCK.get(), 6)
                                .input(Items.BOOK, 2)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 1)
                                .output(ModBlocks.MNEMOSYNE_ATHENAEUM_BOOKSHELF.get(), 4)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_bookshelf"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(118)
                                .input(Items.WHITE_STAINED_GLASS, 8)
                                .input(ModItems.SAKURA_DYE.get(), 1)
                                .output(ModBlocks.MNEMOSYNE_ATHENAEUM_STAINED_GLASS.get(), 8)
                                .energy(32_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_stained_glass"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(118)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 1)
                                .input(Items.END_ROD, 2)
                                .input(Items.SEA_LANTERN, 1)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 1)
                                .output(ModBlocks.MNEMOSYNE_ATHENAEUM_CHANDELIER.get(), 1)
                                .energy(32_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_chandelier"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(118)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 4)
                                .input(ModItems.SAKURA_PEARL.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 1)
                                .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK.getBlock(), 4)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_blank_unit"));

                // Core (Permafrost Pantheon, order 120 — Miracle tier, no Fathomless Sigil
                // required)
                PermafrostPantheonRecipeBuilder.create()
                                .order(120)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 32_000)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 64)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_BOOKSHELF.get(), 32)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 32)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 32)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 64)
                                .input(ModItems.MIRACLE_RELIC.get(), 2)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 24)
                                .input(ModItems.MIRACLE_MATTER.get(), 64)
                                .output(ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get(), 1)
                                .energy(32_768_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_core"));

                // Node (Pantheon NONE, unchanged cost) & Sakura Memorial Cable (Forger, unchanged cost)
                PermafrostPantheonRecipeBuilder.create()
                                .order(118)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 4)
                                .input(Items.ENDER_PEARL, 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 1)
                                .output(ModBlocks.MNEMOSYNE_NODE.get(), 2)
                                .energy(64_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_node"));

                var ae2SmartCable = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:fluix_smart_cable"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ae2SmartCable != Items.AIR ? ae2SmartCable : Items.GLASS, 4)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 4)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 1)
                                .output(ModItems.SAKURA_MEMORIAL_CABLE.get(), 8)
                                .energy(4_000.0).time(60)
                                .save(output, machineRecipeId("forger/sakura_memorial_cable"));

                var ae2Wap = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:wireless_access_point"));
                var ae2Io = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:io_port"));
                var ae2QLink = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:quantum_link"));
                var ae2SpatialAnchorMnemosyne = net.minecraft.core.registries.BuiltInRegistries.ITEM
                                .get(ResourceLocation.parse("ae2:spatial_anchor"));

                // Anchor & Lectern (Pantheon NONE, unchanged cost)
                PermafrostPantheonRecipeBuilder.create()
                                .order(119)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 2)
                                .input(ae2SpatialAnchorMnemosyne != Items.AIR ? ae2SpatialAnchorMnemosyne : Items.ENDER_PEARL, 2)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK.getBlock(), 1)
                                .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.ANCHOR.getBlock(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_anchor_unit"));

                // Channel Unit (Pantheon NONE, output x1 instead of x2, rebalanced per 3.1)
                PermafrostPantheonRecipeBuilder.create()
                                .order(119)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 4_000)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK.getBlock(), 1)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 8)
                                .input(ModBlocks.MNEMOSYNE_NODE.get(), 8)
                                .input(ModItems.SAKURA_MEMORIAL_CABLE.get(), 32)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 4)
                                .input(ModItems.MIRACLE_MATTER.get(), 8)
                                .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.CHANNEL.getBlock(), 1)
                                .energy(2_048_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_channel_unit"));

                // Lectern (Pantheon NONE, unchanged cost)
                PermafrostPantheonRecipeBuilder.create()
                                .order(119)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 4)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 1)
                                .input(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 2)
                                .input(Items.LECTERN, 1)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK.getBlock(), 1)
                                .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.LECTERN.getBlock(), 1)
                                .energy(1_024_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_lectern"));

                // Note: wireless_mnemosyne_terminal is emitted as a conditional static Forger recipe
                // at src/main/resources/data/sakuramemorial/recipe/machine/forger/wireless_mnemosyne_terminal.json

                // Mnemosyne Special Functional Units (Permafrost Pantheon, NONE / Base tier, rebalanced per 3.4!)
                PermafrostPantheonRecipeBuilder.create()
                                .order(121)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 8_000)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                .getBlock(), 1)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 2)
                                .input(ae2Wap != Items.AIR ? ae2Wap : Items.ENDER_EYE, 8)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 8)
                                .input(ModItems.MIRACLE_MATTER.get(), 16)
                                .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.WIRELESS
                                                .getBlock(), 1)
                                .energy(8_192_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_wireless_unit"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(122)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 8_000)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                .getBlock(), 1)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 2)
                                .input(ae2Io != Items.AIR ? ae2Io : Items.HOPPER, 8)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 8)
                                .input(ModItems.MIRACLE_MATTER.get(), 16)
                                .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.IO_PORT
                                                .getBlock(), 1)
                                .energy(8_192_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_io_port"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(123)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 16_000)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                .getBlock(), 1)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 24)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 4)
                                .input(ae2QLink != Items.AIR ? ae2QLink : Items.NETHER_STAR, 8)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 24)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 16)
                                .input(ModItems.MIRACLE_MATTER.get(), 32)
                                .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.CABIN
                                                .getBlock(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_cabin_unit"));

                // Request Unit (strictly conditional when merequester loaded)
                if (com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.REQUEST.isRegistered()) {
                        PermafrostPantheonRecipeBuilder.create()
                                        .order(124)
                                        .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 16_000)
                                        .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                        .getBlock(), 1)
                                        .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 24)
                                        .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 4)
                                        .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                        .get(ResourceLocation.parse("merequester:requester")), 8)
                                        .input(ModItems.MEMORIAL_FOLIO.get(), 24)
                                        .input(ModItems.MIRACLE_PROCESSOR.get(), 16)
                                        .input(ModItems.MIRACLE_MATTER.get(), 32)
                                        .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.REQUEST
                                                        .getBlock(), 1)
                                        .energy(16_384_000.0)
                                        .save(output.withConditions(
                                                        new net.neoforged.neoforge.common.conditions.ModLoadedCondition(
                                                                        "merequester")),
                                                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                                        "pantheon/mnemosyne_athenaeum_request_unit"));
                }

                // Quantum Crafter Unit (strictly conditional when advanced_ae loaded)
                if (com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.QUANTUM_CRAFTER.isRegistered()) {
                        PermafrostPantheonRecipeBuilder.create()
                                        .order(125)
                                        .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 24_000)
                                        .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                        .getBlock(), 1)
                                        .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 32)
                                        .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 4)
                                        .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                        .get(ResourceLocation.parse("advanced_ae:quantum_crafter")), 8)
                                        .input(ModItems.MEMORIAL_FOLIO.get(), 32)
                                        .input(ModItems.MIRACLE_PROCESSOR.get(), 24)
                                        .input(ModItems.MIRACLE_MATTER.get(), 48)
                                        .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.QUANTUM_CRAFTER
                                                        .getBlock(), 1)
                                        .energy(32_768_000.0)
                                        .save(output.withConditions(
                                                        new net.neoforged.neoforge.common.conditions.ModLoadedCondition(
                                                                        "advanced_ae")),
                                                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                                        "pantheon/mnemosyne_athenaeum_quantum_crafter_unit"));
                }

                // Apothic Enchanting Unit (strictly conditional when apothic_enchanting loaded)
                if (com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.APOTHIC_ENCHANTING
                                .isRegistered()) {
                        PermafrostPantheonRecipeBuilder ap = PermafrostPantheonRecipeBuilder.create()
                                        .order(126)
                                        .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 16_000)
                                        .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                        .getBlock(), 1)
                                        .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 24)
                                        .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 2)
                                        .input(Items.ENCHANTING_TABLE, 2)
                                        .input(ModItems.MEMORIAL_FOLIO.get(), 24)
                                        .input(ModItems.MIRACLE_PROCESSOR.get(), 16)
                                        .input(ModItems.MIRACLE_MATTER.get(), 32)
                                        .input(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                                                        ResourceLocation.parse("apothic_enchanting:draconic_endshelf")),
                                                        4)
                                        .input(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation
                                                        .parse("apothic_enchanting:echoing_sculkshelf")), 4)
                                        .input(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(ResourceLocation
                                                        .parse("apothic_enchanting:soul_touched_sculkshelf")), 4)
                                        .input(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                                                        ResourceLocation.parse("apothic_enchanting:sightshelf_t2")), 2)
                                        .input(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                                                        ResourceLocation.parse("apothic_enchanting:treasure_shelf")), 2)
                                        .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.APOTHIC_ENCHANTING
                                                        .getBlock(), 1)
                                        .energy(16_384_000.0);
                        ap.save(output.withConditions(new net.neoforged.neoforge.common.conditions.ModLoadedCondition(
                                        "apothic_enchanting")),
                                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                        "pantheon/mnemosyne_athenaeum_apothic_unit"));
                }

                // Single-tier special storage units (Pantheon NONE / Base tier, rebalanced per 3.4!)
                PermafrostPantheonRecipeBuilder.create()
                                .order(127)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 16_000)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                .getBlock(), 1)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 2)
                                .input(ModItems.STORAGE_COMPONENTS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_16M)
                                                .get(), 4)
                                .input(ModBlocks.SAKURA_MEMORIAL_DRIVE.get(), 2)
                                .input(Items.CHEST, 16)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 12)
                                .input(ModItems.MIRACLE_MATTER.get(), 24)
                                .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.STORAGE_UNSTACKABLE
                                                .getBlock(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_storage_unstackable"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(128)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 16_000)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                .getBlock(), 1)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 24)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 4)
                                .input(ModItems.STORAGE_COMPONENTS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_64M)
                                                .get(), 4)
                                .input(ModBlocks.SAKURA_SYNTHESIZER.get(), 4)
                                .input(ModBlocks.SAKURA_FORGER.get(), 4)
                                .input(Items.BARREL, 16)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 24)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 16)
                                .input(ModItems.MIRACLE_MATTER.get(), 32)
                                .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.STORAGE_BULK
                                                .getBlock(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_storage_bulk"));

                PermafrostPantheonRecipeBuilder.create()
                                .order(129)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 8_000)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                .getBlock(), 1)
                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 16)
                                .input(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), 2)
                                .input(ModItems.STORAGE_COMPONENTS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_16M)
                                                .get(), 2)
                                .input(Items.LAVA_BUCKET, 4)
                                .input(Items.COMPARATOR, 16)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 8)
                                .input(ModItems.MIRACLE_MATTER.get(), 16)
                                .output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.STORAGE_OVERFLOW
                                                .getBlock(), 1)
                                .energy(8_192_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_storage_overflow"));

                // 4×7 Tiered Storage Units — progressive tier gating, Sakura Storage
                // Components, Memorial Folio, Miracle Processor & Liquid Memory!
                for (var media : com.sakurarina.sakuramemorial.multiblock.MnemosyneStorageMedia.values()) {
                        var mediaCatalyst = switch (media) {
                                case ITEM -> Items.CHEST;
                                case FLUID -> Items.BUCKET;
                                case CHEMICAL -> Items.BREWING_STAND;
                                case SPECIAL -> Items.NETHER_STAR;
                        };
                        RecipeOutput targetOut = media.requiresChemicalMods()
                                        ? output.withConditions(
                                                        new net.neoforged.neoforge.common.conditions.ModLoadedCondition(
                                                                        "mekanism"),
                                                        new net.neoforged.neoforge.common.conditions.ModLoadedCondition(
                                                                        "appmek"))
                                        : output;
                        com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind prevKind = null;
                        for (var tier : com.sakurarina.sakuramemorial.multiblock.MnemosyneStorageTier.values()) {
                                var kind = com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind
                                                .getTiered(media, tier);
                                if (kind == null || !kind.isRegistered()) {
                                        continue;
                                }
                                var reqPantheonTier = switch (tier) {
                                        case SAKURA ->
                                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.SAKURA;
                                        case GLACIAL ->
                                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GLACIAL;
                                        case ASTRAL ->
                                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.ASTRAL;
                                        case MEMORIAL ->
                                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MEMORIAL;
                                        case MIRACLE ->
                                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE;
                                        case FATHOMLESS ->
                                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS;
                                        case GENESIS ->
                                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.GENESIS;
                                };
                                PermafrostPantheonRecipeBuilder rb = PermafrostPantheonRecipeBuilder.create()
                                                .order(130 + tier.getRank());

                                if (tier == com.sakurarina.sakuramemorial.multiblock.MnemosyneStorageTier.GENESIS) {
                                        rb.requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.GENESIS_STRICT)
                                                        .input(prevKind != null ? prevKind.getBlock()
                                                                        : com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                                                        .getBlock(),
                                                                        1)
                                                        .input(ModItems.GENESIS_CODEX.get(), 1)
                                                        .output(kind.getBlock(), 1)
                                                        .energy(1_048_576_000.0);
                                } else {
                                        rb.minTier(reqPantheonTier);
                                        int prevCount = (prevKind == null) ? 1 : 2;
                                        var comp256mStorage = ModItems.STORAGE_COMPONENTS.get(
                                                        com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_256M)
                                                        .get();
                                        rb.input(prevKind != null ? prevKind.getBlock()
                                                        : com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                                        .getBlock(),
                                                        prevCount)
                                                        .input(mediaCatalyst, 4);
                                        switch (tier) {
                                                case SAKURA -> rb
                                                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(),
                                                                                4_000)
                                                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 8)
                                                                .input(comp256mStorage, 1)
                                                                .input(ModItems.MEMORIAL_FOLIO.get(), 8)
                                                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16)
                                                                .input(ModItems.MIRACLE_PROCESSOR.get(), 4)
                                                                .input(ModItems.MIRACLE_MATTER.get(), 12)
                                                                .energy(4_096_000.0);
                                                case GLACIAL -> rb
                                                                .fluidInput(ModFluids.STELLAR_PERMAFROST.source().get(),
                                                                                4_000)
                                                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 12)
                                                                .input(comp256mStorage, 2)
                                                                .input(ModItems.MEMORIAL_FOLIO.get(), 12)
                                                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                                                .input(ModItems.MIRACLE_PROCESSOR.get(), 8)
                                                                .input(ModItems.MIRACLE_MATTER.get(), 24)
                                                                .energy(8_192_000.0);
                                                case ASTRAL -> rb
                                                                .fluidInput(ModFluids.MOLTEN_ASTRAL.source().get(),
                                                                                8_640)
                                                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 16)
                                                                .input(comp256mStorage, 4)
                                                                .input(ModItems.MEMORIAL_FOLIO.get(), 16)
                                                                .input(ModItems.MIRACLE_PROCESSOR.get(), 16)
                                                                .input(ModItems.MIRACLE_MATTER.get(), 48)
                                                                .energy(16_384_000.0);
                                                case MEMORIAL -> rb
                                                                .fluidInput(ModFluids.MOLTEN_SAKURA_MEMORIAL.source()
                                                                                .get(), 11_520)
                                                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 24)
                                                                .input(comp256mStorage, 8)
                                                                .input(ModItems.MEMORIAL_FOLIO.get(), 24)
                                                                .input(ModItems.MIRACLE_PROCESSOR.get(), 24)
                                                                .input(ModItems.MIRACLE_MATTER.get(), 96)
                                                                .energy(65_536_000.0);
                                                case MIRACLE -> rb
                                                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(),
                                                                                24_000)
                                                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 32)
                                                                .input(comp256mStorage, 16)
                                                                .input(ModItems.MEMORIAL_FOLIO.get(), 32)
                                                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                                                .input(ModItems.MIRACLE_PROCESSOR.get(), 48)
                                                                .input(ModItems.MIRACLE_MATTER.get(), 160)
                                                                .input(ModItems.FATHOMLESS_SIGIL.get(), 2)
                                                                .energy(262_144_000.0);
                                                case FATHOMLESS -> rb
                                                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(),
                                                                                48_000)
                                                                .input(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get(), 48)
                                                                .input(comp256mStorage, 32)
                                                                .input(ModItems.MEMORIAL_FOLIO.get(), 48)
                                                                .input(ModItems.MIRACLE_PROCESSOR.get(), 64)
                                                                .input(ModItems.MIRACLE_MATTER.get(), 256)
                                                                .input(ModItems.FATHOMLESS_SIGIL.get(), 12)
                                                                .energy(1_048_576_000.0);
                                                default -> {
                                                }
                                        }
                                        rb.output(kind.getBlock(), 1);
                                }
                                rb.save(targetOut, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/" + kind.getId()));
                                prevKind = kind;
                        }
                }

                // Omniverse Storage Unit is emitted as two mutually exclusive conditional
                // static recipes
                // under src/main/resources/data/sakuramemorial/recipe/pantheon/ so it requires
                // Full Genesis
                // Pantheon and adds Chemical Genesis Storage Unit when both mekanism and appmek
                // are loaded.

                buildInfiniteCellsAndUnitsRecipes(output);
        }

        private void addNoRemainderConvert(
                        RecipeOutput output,
                        net.minecraft.world.level.ItemLike from,
                        net.minecraft.world.level.ItemLike to,
                        String path) {
                net.minecraft.core.NonNullList<net.minecraft.world.item.crafting.Ingredient> ings = net.minecraft.core.NonNullList
                                .of(
                                                net.minecraft.world.item.crafting.Ingredient.EMPTY,
                                                net.minecraft.world.item.crafting.Ingredient.of(from));
                var recipe = new com.sakurarina.sakuramemorial.recipe.NoRemainderShapelessRecipe(
                                "",
                                net.minecraft.world.item.crafting.CraftingBookCategory.MISC,
                                new net.minecraft.world.item.ItemStack(to, 1),
                                ings);
                output.accept(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path), recipe, null);
        }

        // ==================== Infinite Storage Cells & Mnemosyne Themed Infinite Units
        // ====================
        private void buildInfiniteCellsAndUnitsRecipes(RecipeOutput output) {
                var misc = net.minecraft.data.recipes.RecipeCategory.MISC;
                var housing = ModItems.SAKURA_MEMORIAL_CELL_HOUSING.get();
                var comp16k = ModItems.STORAGE_COMPONENTS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_16K).get();
                var comp256m = ModItems.STORAGE_COMPONENTS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_256M).get();

                // 1. Cheap Starter Infinite Cells (ONLY Water & Cobblestone — Crafting Table)
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(misc,
                                ModItems.INFINITE_CELLS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.WATER)
                                                .get(),
                                1)
                                .pattern("CWC").pattern("WHW").pattern("CKC")
                                .define('C', ModItems.SAKURA_CRYSTAL.get())
                                .define('W', Items.WATER_BUCKET)
                                .define('H', housing)
                                .define('K', comp16k)
                                .unlockedBy("has_cell_housing", has(housing))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "infinite_cell/water"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(misc,
                                ModItems.INFINITE_CELLS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.COBBLESTONE)
                                                .get(),
                                1)
                                .pattern("SWS").pattern("SHS").pattern("LKL")
                                .define('S', Items.COBBLESTONE)
                                .define('W', Items.WATER_BUCKET)
                                .define('L', Items.LAVA_BUCKET)
                                .define('H', housing)
                                .define('K', comp16k)
                                .unlockedBy("has_cell_housing", has(housing))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "infinite_cell/cobblestone"));

                // 2. Basic Fluids (non-Water: MIRACLE tier + 256M component + MIRACLE_RELIC)
                addInfFluidCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.LAVA,
                                Fluids.LAVA, 1_000_000, comp256m, ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4,
                                2_048_000.0, 140);
                addInfFluidCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.MILK,
                                net.neoforged.neoforge.common.NeoForgeMod.MILK.get(), 512_000, comp256m,
                                ModItems.SAKURA_MEMORIAL_ALLOY.get(), 4, 2_048_000.0, 140);
                addInfFluidCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.POWDER_SNOW,
                                ModFluids.POWDER_SNOW.source().get(), 512_000, comp256m, ModItems.GLACIAL_PRISM.get(),
                                16, 4_096_000.0, 140);

                // 3. Basic Terrain (non-stone, 5 cells)
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.GRAVEL,
                                Items.GRAVEL, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 141);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.DIRT,
                                Items.DIRT, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 141);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.SAND,
                                Items.SAND, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 141);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.CLAY_BALL,
                                Items.CLAY_BALL, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 141);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.MUD,
                                Items.MUD, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 141);

                // 4. Basic Stone (10 non-cobble cells)
                addInfItemCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.COBBLED_DEEPSLATE,
                                Items.COBBLED_DEEPSLATE, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 142);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.ANDESITE,
                                Items.ANDESITE, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 142);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.DIORITE,
                                Items.DIORITE, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 142);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.GRANITE,
                                Items.GRANITE, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 142);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.TUFF,
                                Items.TUFF, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 142);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.CALCITE,
                                Items.CALCITE, 16_384, comp256m, ModItems.SAKURA_INGOT.get(), 16, 2_048_000.0, 142);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.NETHERRACK,
                                Items.NETHERRACK, 16_384, comp256m, ModItems.GLACIAL_PRISM.get(), 8, 4_096_000.0, 142);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.BLACKSTONE,
                                Items.BLACKSTONE, 16_384, comp256m, ModItems.GLACIAL_PRISM.get(), 8, 4_096_000.0, 142);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.OBSIDIAN,
                                Items.OBSIDIAN, 8_192, comp256m, ModItems.GLACIAL_PRISM.get(), 16, 4_096_000.0, 142);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.END_STONE,
                                Items.END_STONE, 16_384, comp256m, ModItems.GLACIAL_PRISM.get(), 16, 4_096_000.0, 142);

                // 5. Basic Frost (4 cells incl. Liquid Memory!)
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.ICE,
                                Items.ICE, 16_384, comp256m, ModItems.GLACIAL_PRISM.get(), 16, 4_096_000.0, 143);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.SNOWBALL,
                                Items.SNOWBALL, 32_768, comp256m, ModItems.GLACIAL_PRISM.get(), 16, 4_096_000.0, 143);
                PermafrostPantheonRecipeBuilder.create()
                                .order(143)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.GLACIAL_AETHER.source().get(), 1_000_000)
                                .input(housing, 1)
                                .input(comp256m, 1)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModBlocks.GLACIAL_PRISM_BLOCK.get(), 32)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16)
                                .output(ModItems.INFINITE_CELLS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.GLACIAL_AETHER)
                                                .get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/infinite_cell_glacial_aether"));
                PermafrostPantheonRecipeBuilder.create()
                                .order(143)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 256_000)
                                .input(housing, 1)
                                .input(comp256m, 1)
                                .input(ModItems.MIRACLE_RELIC.get(), 2)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 64)
                                .input(ModItems.MEMORIAL_FOLIO.get(), 64)
                                .output(ModItems.INFINITE_CELLS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.LIQUID_MEMORY)
                                                .get(), 1)
                                .energy(131_072_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/infinite_cell_liquid_memory"));

                // 6. Basic Dyes (16 dyes x2,048) & Concrete (16 concretes x2,048)
                net.minecraft.world.item.Item[] allDyes = {
                                Items.WHITE_DYE, Items.ORANGE_DYE, Items.MAGENTA_DYE, Items.LIGHT_BLUE_DYE,
                                Items.YELLOW_DYE, Items.LIME_DYE, Items.PINK_DYE, Items.GRAY_DYE,
                                Items.LIGHT_GRAY_DYE, Items.CYAN_DYE, Items.PURPLE_DYE, Items.BLUE_DYE,
                                Items.BROWN_DYE, Items.GREEN_DYE, Items.RED_DYE, Items.BLACK_DYE
                };
                SakuraMachineRecipeBuilder dyesRb = SakuraMachineRecipeBuilder
                                .of(SakuraMachineType.SAKURA_FABRICATOR)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(housing, 1)
                                .input(comp16k, 1);
                for (var dye : allDyes) {
                        dyesRb.input(dye, 64);
                }
                dyesRb.output(ModItems.INFINITE_CELLS
                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.DYES).get(),
                                1)
                                .energy(16_000.0).time(200)
                                .save(output, machineRecipeId("fabricator/infinite_cell_dyes"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FABRICATOR)
                                .module(ModItems.BLANK_MODULE.get())
                                .input(housing, 1)
                                .input(comp16k, 1)
                                .input(Items.SAND, 256)
                                .input(Items.GRAVEL, 256)
                                .input(ModItems.INFINITE_CELLS
                                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.WATER)
                                                .get(), 1)
                                .input(ModItems.INFINITE_CELLS
                                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.DYES)
                                                .get(), 1)
                                .output(ModItems.INFINITE_CELLS
                                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.CONCRETE)
                                                .get(), 1)
                                .energy(32_000.0).time(200)
                                .save(output, machineRecipeId("fabricator/infinite_cell_concrete"));

                // 7. Sakura Series (4 cells)
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.CHERRY_LOG,
                                Items.CHERRY_LOG, 16_384, comp256m, ModItems.SAKURA_CRYSTAL.get(), 32, 2_048_000.0, 145);
                addInfItemCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.CHERRY_LEAVES,
                                Items.CHERRY_LEAVES, 16_384, comp256m, ModItems.SAKURA_CRYSTAL.get(), 32, 2_048_000.0, 145);
                addInfItemCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.CHERRY_SAPLING,
                                Items.CHERRY_SAPLING, 4_096, comp256m, ModItems.SAKURA_CRYSTAL.get(), 32, 2_048_000.0, 145);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.PINK_PETALS,
                                Items.PINK_PETALS, 16_384, comp256m, ModItems.SAKURA_CRYSTAL.get(), 32, 2_048_000.0, 145);

                // 8. Basic AE2 Materials (4 cells)
                addInfItemCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.SKY_STONE_DUST,
                                appeng.core.definitions.AEItems.SKY_DUST.asItem(), 16_384, comp256m,
                                ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 16, 8_192_000.0, 146);
                addInfItemCell(output, com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.MATTER_BALL,
                                appeng.core.definitions.AEItems.MATTER_BALL.asItem(), 1_048_576, comp256m,
                                ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32, 16_384_000.0, 146);
                PermafrostPantheonRecipeBuilder.create()
                                .order(146)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .input(housing, 1)
                                .input(comp256m, 1)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(appeng.core.definitions.AEItems.SINGULARITY.asItem(), 65_536)
                                .input(ModItems.ENLIGHTENED_ASTRAL_INGOT.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 16)
                                .output(ModItems.INFINITE_CELLS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.SINGULARITY)
                                                .get(), 1)
                                .energy(32_768_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/infinite_cell_singularity"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(housing, 1)
                                .input(ModItems.STORAGE_COMPONENTS
                                                .get(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_256K)
                                                .get(), 1)
                                .input(appeng.core.definitions.AEItems.BLANK_PATTERN.asItem(), 256)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:printed_logic_processor")), 8)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:printed_calculation_processor")), 8)
                                .input(net.minecraft.core.registries.BuiltInRegistries.ITEM
                                                .get(ResourceLocation.parse("ae2:printed_engineering_processor")), 8)
                                .input(ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT.get(), 8)
                                .input(ModItems.PRINTED_SAKURA_MEMORIAL_CIRCUIT.get(), 8)
                                .output(ModItems.INFINITE_CELLS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.BLANK_PATTERN)
                                                .get(), 1)
                                .energy(64_000.0).time(200)
                                .save(output, machineRecipeId("forger/infinite_cell_blank_pattern"));

                // 9. Monument (Multiblock Byproduct) Infinite Cells (4 cells — FATHOMLESS_STRICT, 256M aspect, 4x Fathomless Sigil)
                addInfMonumentCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.SAKURA_MEMORIAL,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.SAKURA_MEMORIAL);
                addInfMonumentCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.VOLTAIC_SURGE,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VOLTAIC_SURGE);
                addInfMonumentCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.COSMIC_REVERIE,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.COSMIC_REVERIE);
                addInfMonumentCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.MORTAL_DEVOTION,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.MORTAL_DEVOTION);

                // 9b. Environmental Essences (8 cells: Astral Dust + 7 base Sakura Memorial aspects — MIRACLE tier)
                PermafrostPantheonRecipeBuilder.create()
                                .order(148)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .input(housing, 1)
                                .input(comp256m, 1)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.ASTRAL_DUST.get(), 16_384)
                                .input(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(), 16)
                                .input(ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), 32)
                                .output(ModItems.INFINITE_CELLS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.ASTRAL_DUST)
                                                .get(), 1)
                                .energy(16_384_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/infinite_cell_astral_dust"));

                addInfAspectCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.CHRONO_ECHO,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.CHRONO_ECHO);
                addInfAspectCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.ETHEREAL_HAZE,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ETHEREAL_HAZE);
                addInfAspectCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.WEEPING_RIME,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.WEEPING_RIME);
                addInfAspectCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.ABYSSAL_DREAD,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.ABYSSAL_DREAD);
                addInfAspectCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.VITALITY_PRIMA,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.VITALITY_PRIMA);
                addInfAspectCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.BLIGHT_ICHOR,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.BLIGHT_ICHOR);
                addInfAspectCell(output,
                                com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.RADIANT_GLEAM,
                                com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey.RADIANT_GLEAM);

                // 10. Basic Chemicals (6 cells — soft-dep Mekanism + AppMek; Brine is Fluid!)
                // Emitted as static conditional recipes under
                // src/main/resources/data/sakuramemorial/recipe/pantheon/
                // gated on neoforge:mod_loaded ["mekanism", "appmek"] so they are always
                // packaged even when runData runs without Mekanism.

                // 11. 10 Mnemosyne Athenaeum Themed Infinite Units
                addMnemosyneInfiniteUnitRecipe(output,
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_FLUIDS,
                                ModFluids.LIQUID_MEMORY.source().get(), 16_000, 16, 8, 0,
                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS,
                                16_384_000.0, 150);
                addMnemosyneInfiniteUnitRecipe(output,
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_TERRAIN,
                                ModFluids.LIQUID_MEMORY.source().get(), 16_000, 16, 8, 0,
                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS,
                                16_384_000.0, 151);
                addMnemosyneInfiniteUnitRecipe(output,
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_STONE,
                                ModFluids.LIQUID_MEMORY.source().get(), 24_000, 24, 12, 0,
                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS,
                                32_768_000.0, 152);
                addMnemosyneInfiniteUnitRecipe(output,
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_FROST,
                                ModFluids.STELLAR_PERMAFROST.source().get(), 16_000, 16, 8, 0,
                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS,
                                16_384_000.0, 153);
                addMnemosyneInfiniteUnitRecipe(output,
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_DYE,
                                ModFluids.LIQUID_MEMORY.source().get(), 16_000, 16, 8, 0,
                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS,
                                16_384_000.0, 154);
                addMnemosyneInfiniteUnitRecipe(output,
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_SAKURA,
                                ModFluids.LIQUID_MEMORY.source().get(), 16_000, 16, 8, 0,
                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS,
                                16_384_000.0, 155);
                addMnemosyneInfiniteUnitRecipe(output,
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_AE2,
                                ModFluids.LIQUID_MEMORY.source().get(), 24_000, 24, 16, 16,
                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS,
                                32_768_000.0, 156);
                addMnemosyneInfiniteUnitRecipe(output,
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_ESSENCE,
                                ModFluids.LIQUID_MEMORY.source().get(), 32_000, 32, 24, 32,
                                com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.FATHOMLESS,
                                65_536_000.0, 158);
                PermafrostPantheonRecipeBuilder monUnitRb = PermafrostPantheonRecipeBuilder.create()
                                .order(157)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.FATHOMLESS_STRICT)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 64_000)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK.getBlock(), 1)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 4)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 64);
                for (var cellType : com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType
                                .forGroup(com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType.ThemeGroup.MONUMENT)) {
                        var holder = ModItems.INFINITE_CELLS.get(cellType);
                        if (holder != null) {
                                monUnitRb.input(holder.get(), 1);
                        }
                }
                monUnitRb.output(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.INFINITE_MONUMENT.getBlock(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/mnemosyne_athenaeum_infinite_monument"));
                // mnemosyne_athenaeum_infinite_chemicals recipe is emitted as a static
                // conditional recipe under
                // src/main/resources/data/sakuramemorial/recipe/pantheon/mnemosyne_athenaeum_infinite_chemicals.json
                // Note: custom_infinite_cell & mnemosyne_athenaeum_infinite_custom
                // intentionally have NO default recipe (KubeJS API templates).
        }

        private void addInfItemCell(
                        RecipeOutput output,
                        com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType type,
                        net.minecraft.world.level.ItemLike target,
                        int targetCount,
                        net.minecraft.world.level.ItemLike component,
                        net.minecraft.world.level.ItemLike tierMat,
                        int tierMatCount,
                        double energy,
                        int order) {
                var holder = ModItems.INFINITE_CELLS.get(type);
                if (holder == null)
                        return;
                PermafrostPantheonRecipeBuilder.create()
                                .order(order)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .input(ModItems.SAKURA_MEMORIAL_CELL_HOUSING.get(), 1)
                                .input(component, 1)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(target, targetCount)
                                .input(tierMat, tierMatCount)
                                .output(holder.get(), 1)
                                .energy(energy)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/" + type.getId()));
        }

        private void addInfFluidCell(
                        RecipeOutput output,
                        com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType type,
                        net.minecraft.world.level.material.Fluid fluid,
                        int fluidMb,
                        net.minecraft.world.level.ItemLike component,
                        net.minecraft.world.level.ItemLike tierMat,
                        int tierMatCount,
                        double energy,
                        int order) {
                var holder = ModItems.INFINITE_CELLS.get(type);
                if (holder == null || fluid == Fluids.EMPTY)
                        return;
                PermafrostPantheonRecipeBuilder.create()
                                .order(order)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(fluid, fluidMb)
                                .input(ModItems.SAKURA_MEMORIAL_CELL_HOUSING.get(), 1)
                                .input(component, 1)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(tierMat, tierMatCount)
                                .output(holder.get(), 1)
                                .energy(energy)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/" + type.getId()));
        }

        private void addInfAspectCell(
                        RecipeOutput output,
                        com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType type,
                        com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey aspectKey) {
                var holder = ModItems.INFINITE_CELLS.get(type);
                if (holder == null)
                        return;
                PermafrostPantheonRecipeBuilder.create()
                                .order(149)
                                .minTier(com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier.MIRACLE)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 16_000)
                                .keyInput(aspectKey, 262_144L)
                                .input(ModItems.SAKURA_MEMORIAL_CELL_HOUSING.get(), 1)
                                .input(ModItems.STORAGE_COMPONENTS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_256M)
                                                .get(), 1)
                                .input(ModItems.MIRACLE_RELIC.get(), 1)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 8)
                                .input(ModItems.MIRACLE_MATTER.get(), 16)
                                .output(holder.get(), 1)
                                .energy(32_768_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/" + type.getId()));
        }

        private void addInfMonumentCell(
                        RecipeOutput output,
                        com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType type,
                        com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey aspectKey) {
                var holder = ModItems.INFINITE_CELLS.get(type);
                if (holder == null)
                        return;
                PermafrostPantheonRecipeBuilder.create()
                                .order(147)
                                .requirement(com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe.Requirement.FATHOMLESS_STRICT)
                                .fluidInput(ModFluids.LIQUID_MEMORY.source().get(), 128_000)
                                .keyInput(aspectKey, 268_435_456L)
                                .input(ModItems.SAKURA_MEMORIAL_CELL_HOUSING.get(), 1)
                                .input(ModItems.STORAGE_COMPONENTS.get(
                                                com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier.TIER_256M)
                                                .get(), 1)
                                .input(ModItems.FATHOMLESS_SIGIL.get(), 4)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), 32)
                                .input(ModItems.MIRACLE_MATTER.get(), 64)
                                .output(holder.get(), 1)
                                .energy(262_144_000.0)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/" + type.getId()));
        }

        private void addMnemosyneInfiniteUnitRecipe(
                        RecipeOutput output,
                        com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind unitKind,
                        net.minecraft.world.level.material.Fluid fluid,
                        int fluidMb,
                        int folioCount,
                        int miracleProcCount,
                        int miracleMatterCount,
                        com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier minTier,
                        double energy,
                        int order) {
                if (!unitKind.isRegistered() || unitKind.getInfiniteThemeGroup() == null)
                        return;
                PermafrostPantheonRecipeBuilder rb = PermafrostPantheonRecipeBuilder.create()
                                .order(order)
                                .minTier(minTier)
                                .fluidInput(fluid, fluidMb)
                                .input(com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.BLANK
                                                .getBlock(), 1)
                                .input(ModItems.MEMORIAL_FOLIO.get(), folioCount)
                                .input(ModItems.MIRACLE_PROCESSOR.get(), miracleProcCount);
                if (miracleMatterCount > 0) {
                        rb.input(ModItems.MIRACLE_MATTER.get(), miracleMatterCount);
                }
                for (var cellType : com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType
                                .forGroup(unitKind.getInfiniteThemeGroup())) {
                        var holder = ModItems.INFINITE_CELLS.get(cellType);
                        if (holder != null) {
                                rb.input(holder.get(), 1);
                        }
                }
                rb.output(unitKind.getBlock(), 1)
                                .energy(energy)
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID,
                                                "pantheon/" + unitKind.getId()));
        }

        private void buildAliceWonderlandRecipes(RecipeOutput output) {
                // 1. White Rabbit Egg (Sakura Forger: 1x Egg + 1x Golden Carrot + 1x Clock)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(Items.EGG, 1)
                                .input(Items.GOLDEN_CARROT, 1)
                                .input(Items.CLOCK, 1)
                                .output(ModItems.WHITE_RABBIT_EGG.get(), 1)
                                .energy(4_000.0)
                                .time(80)
                                .save(output, machineRecipeId("forger/white_rabbit_egg"));

                // 1b. Wonderland Consumables (Sakura Forger)
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(Items.GLASS_BOTTLE, 1)
                                .input(ModBlocks.TEA_BLOSSOM_LEAVES.get(), 2)
                                .input(Items.SUGAR, 1)
                                .input(ModItems.LOOKING_GLASS_CRYSTAL.get(), 1)
                                .output(ModItems.WONDERLAND_TEA.get(), 1)
                                .energy(2_000.0)
                                .time(40)
                                .save(output, machineRecipeId("forger/wonderland_tea"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(Items.WHEAT, 1)
                                .input(Items.SUGAR, 1)
                                .input(Items.SWEET_BERRIES, 1)
                                .input(ModBlocks.WONDERLAND_PINK_MUSHROOM.get(), 1)
                                .input(ModItems.LOOKING_GLASS_CRYSTAL.get(), 1)
                                .output(ModItems.EAT_ME_CAKE.get(), 2)
                                .energy(3_000.0)
                                .time(60)
                                .save(output, machineRecipeId("forger/eat_me_cake"));

                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(Items.GLASS_BOTTLE, 1)
                                .input(Items.SUGAR, 1)
                                .input(ModBlocks.WONDERLAND_BLUE_MUSHROOM.get(), 1)
                                .input(ModItems.LOOKING_GLASS_CRYSTAL.get(), 1)
                                .output(ModItems.DRINK_ME_BOTTLE.get(), 1)
                                .energy(3_000.0)
                                .time(60)
                                .save(output, machineRecipeId("forger/drink_me_bottle"));

                // 2. Smelting / Blasting
                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.smelting(
                                net.minecraft.world.item.crafting.Ingredient.of(ModBlocks.WONDERLAND_COBBLESTONE.get()),
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS,
                                ModBlocks.WONDERLAND_STONE.get(), 0.1F, 200)
                                .unlockedBy("has_wonderland_cobble", has(ModBlocks.WONDERLAND_COBBLESTONE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smelting/wonderland_stone"));

                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.smelting(
                                net.minecraft.world.item.crafting.Ingredient.of(ModBlocks.LOOKING_GLASS_ORE.get()),
                                net.minecraft.data.recipes.RecipeCategory.MISC,
                                ModItems.LOOKING_GLASS_CRYSTAL.get(), 0.7F, 200)
                                .unlockedBy("has_looking_glass_ore", has(ModBlocks.LOOKING_GLASS_ORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smelting/looking_glass_crystal"));

                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.blasting(
                                net.minecraft.world.item.crafting.Ingredient.of(ModBlocks.LOOKING_GLASS_ORE.get()),
                                net.minecraft.data.recipes.RecipeCategory.MISC,
                                ModItems.LOOKING_GLASS_CRYSTAL.get(), 0.7F, 100)
                                .unlockedBy("has_looking_glass_ore", has(ModBlocks.LOOKING_GLASS_ORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "blasting/looking_glass_crystal"));

                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.smelting(
                                net.minecraft.world.item.crafting.Ingredient.of(ModBlocks.SAKURA_ORE.get()),
                                net.minecraft.data.recipes.RecipeCategory.MISC,
                                ModItems.SAKURA_INGOT.get(), 0.7F, 200)
                                .unlockedBy("has_sakura_ore", has(ModBlocks.SAKURA_ORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smelting/sakura_ingot_from_ore"));

                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.blasting(
                                net.minecraft.world.item.crafting.Ingredient.of(ModBlocks.SAKURA_ORE.get()),
                                net.minecraft.data.recipes.RecipeCategory.MISC,
                                ModItems.SAKURA_INGOT.get(), 0.7F, 100)
                                .unlockedBy("has_sakura_ore", has(ModBlocks.SAKURA_ORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "blasting/sakura_ingot_from_ore"));

                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.smelting(
                                net.minecraft.world.item.crafting.Ingredient.of(ModBlocks.GLACIAL_ORE.get()),
                                net.minecraft.data.recipes.RecipeCategory.MISC,
                                ModItems.GLACIAL_PRISM.get(), 1.0F, 200)
                                .unlockedBy("has_glacial_ore", has(ModBlocks.GLACIAL_ORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smelting/glacial_prism_from_ore"));

                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.blasting(
                                net.minecraft.world.item.crafting.Ingredient.of(ModBlocks.GLACIAL_ORE.get()),
                                net.minecraft.data.recipes.RecipeCategory.MISC,
                                ModItems.GLACIAL_PRISM.get(), 1.0F, 100)
                                .unlockedBy("has_glacial_ore", has(ModBlocks.GLACIAL_ORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "blasting/glacial_prism_from_ore"));

                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.smelting(
                                net.minecraft.world.item.crafting.Ingredient.of(ModBlocks.ASTRAL_ORE.get()),
                                net.minecraft.data.recipes.RecipeCategory.MISC,
                                ModItems.ASTRAL_INGOT.get(), 1.0F, 200)
                                .unlockedBy("has_astral_ore", has(ModBlocks.ASTRAL_ORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smelting/astral_ingot_from_ore"));

                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.blasting(
                                net.minecraft.world.item.crafting.Ingredient.of(ModBlocks.ASTRAL_ORE.get()),
                                net.minecraft.data.recipes.RecipeCategory.MISC,
                                ModItems.ASTRAL_INGOT.get(), 1.0F, 100)
                                .unlockedBy("has_astral_ore", has(ModBlocks.ASTRAL_ORE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "blasting/astral_ingot_from_ore"));

                // 3. Looking-Glass Crystal Block & Glass & Return Mirror
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS,
                                ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get())
                                .pattern("CCC").pattern("CCC").pattern("CCC")
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/looking_glass_crystal_block"));

                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.MISC,
                                ModItems.LOOKING_GLASS_CRYSTAL.get(), 9)
                                .requires(ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get())
                                .unlockedBy("has_lg_block", has(ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/looking_glass_crystal_unpack"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS,
                                ModBlocks.LOOKING_GLASS_BLOCK.get(), 4)
                                .pattern(" G ").pattern("GCG").pattern(" G ")
                                .define('G', Tags.Items.GLASS_BLOCKS)
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/looking_glass_block"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.DECORATIONS,
                                ModBlocks.LOOKING_GLASS_ANCHOR.get())
                                .pattern("GCG").pattern("CBC").pattern("GCG")
                                .define('G', Items.GOLD_INGOT)
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('B', ModBlocks.LOOKING_GLASS_BLOCK.get())
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/looking_glass_anchor"));

                // 4. Wonderland Stone Bricks + variants
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS,
                                ModBlocks.WONDERLAND_STONE_BRICKS.get(), 4)
                                .pattern("SS").pattern("SS")
                                .define('S', ModBlocks.WONDERLAND_STONE.get())
                                .unlockedBy("has_wonderland_stone", has(ModBlocks.WONDERLAND_STONE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/wonderland_stone_bricks"));
                addStonecut(output, ModBlocks.WONDERLAND_STONE.get(), ModBlocks.WONDERLAND_STONE_BRICKS.get(), 1);
                addStonecut(output, ModBlocks.WONDERLAND_STONE_BRICKS.get(), ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), 1);
                addStonecut(output, ModBlocks.WONDERLAND_STONE_BRICKS.get(), ModBlocks.WONDERLAND_STONE_BRICK_SLAB.get(), 2);
                addStonecut(output, ModBlocks.WONDERLAND_STONE_BRICKS.get(), ModBlocks.WONDERLAND_STONE_BRICK_WALL.get(), 1);

                // 5. Tumtum Wood Set
                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS,
                                ModBlocks.TUMTUM_PLANKS.get(), 4)
                                .requires(net.minecraft.world.item.crafting.Ingredient.of(
                                        ModBlocks.TUMTUM_LOG.get(),
                                        ModBlocks.STRIPPED_TUMTUM_LOG.get(),
                                        ModBlocks.TUMTUM_WOOD.get(),
                                        ModBlocks.STRIPPED_TUMTUM_WOOD.get()))
                                .unlockedBy("has_tumtum_log", has(ModBlocks.TUMTUM_LOG.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tumtum_planks"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.TUMTUM_WOOD.get(), 3)
                                .pattern("LL").pattern("LL").define('L', ModBlocks.TUMTUM_LOG.get())
                                .unlockedBy("has_tumtum_log", has(ModBlocks.TUMTUM_LOG.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tumtum_wood"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.STRIPPED_TUMTUM_WOOD.get(), 3)
                                .pattern("LL").pattern("LL").define('L', ModBlocks.STRIPPED_TUMTUM_LOG.get())
                                .unlockedBy("has_stripped_tumtum_log", has(ModBlocks.STRIPPED_TUMTUM_LOG.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/stripped_tumtum_wood"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.TUMTUM_STAIRS.get(), 4)
                                .pattern("P  ").pattern("PP ").pattern("PPP").define('P', ModBlocks.TUMTUM_PLANKS.get())
                                .unlockedBy("has_tumtum_planks", has(ModBlocks.TUMTUM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tumtum_stairs"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.TUMTUM_SLAB.get(), 6)
                                .pattern("PPP").define('P', ModBlocks.TUMTUM_PLANKS.get())
                                .unlockedBy("has_tumtum_planks", has(ModBlocks.TUMTUM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tumtum_slab"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.DECORATIONS, ModBlocks.TUMTUM_FENCE.get(), 3)
                                .pattern("PSP").pattern("PSP")
                                .define('P', ModBlocks.TUMTUM_PLANKS.get()).define('S', Items.STICK)
                                .unlockedBy("has_tumtum_planks", has(ModBlocks.TUMTUM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tumtum_fence"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.REDSTONE, ModBlocks.TUMTUM_FENCE_GATE.get(), 1)
                                .pattern("SPS").pattern("SPS")
                                .define('P', ModBlocks.TUMTUM_PLANKS.get()).define('S', Items.STICK)
                                .unlockedBy("has_tumtum_planks", has(ModBlocks.TUMTUM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tumtum_fence_gate"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.REDSTONE, ModBlocks.TUMTUM_DOOR.get(), 3)
                                .pattern("PP").pattern("PP").pattern("PP").define('P', ModBlocks.TUMTUM_PLANKS.get())
                                .unlockedBy("has_tumtum_planks", has(ModBlocks.TUMTUM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tumtum_door"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.REDSTONE, ModBlocks.TUMTUM_TRAPDOOR.get(), 2)
                                .pattern("PPP").pattern("PPP").define('P', ModBlocks.TUMTUM_PLANKS.get())
                                .unlockedBy("has_tumtum_planks", has(ModBlocks.TUMTUM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tumtum_trapdoor"));

                // 5b. Tea-Blossom Wood Set
                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS,
                                ModBlocks.TEA_BLOSSOM_PLANKS.get(), 4)
                                .requires(net.minecraft.world.item.crafting.Ingredient.of(
                                        ModBlocks.TEA_BLOSSOM_LOG.get(),
                                        ModBlocks.STRIPPED_TEA_BLOSSOM_LOG.get(),
                                        ModBlocks.TEA_BLOSSOM_WOOD.get(),
                                        ModBlocks.STRIPPED_TEA_BLOSSOM_WOOD.get()))
                                .unlockedBy("has_tea_blossom_log", has(ModBlocks.TEA_BLOSSOM_LOG.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tea_blossom_planks"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.TEA_BLOSSOM_WOOD.get(), 3)
                                .pattern("LL").pattern("LL").define('L', ModBlocks.TEA_BLOSSOM_LOG.get())
                                .unlockedBy("has_tea_blossom_log", has(ModBlocks.TEA_BLOSSOM_LOG.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tea_blossom_wood"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.STRIPPED_TEA_BLOSSOM_WOOD.get(), 3)
                                .pattern("LL").pattern("LL").define('L', ModBlocks.STRIPPED_TEA_BLOSSOM_LOG.get())
                                .unlockedBy("has_stripped_tea_blossom_log", has(ModBlocks.STRIPPED_TEA_BLOSSOM_LOG.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/stripped_tea_blossom_wood"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.TEA_BLOSSOM_STAIRS.get(), 4)
                                .pattern("P  ").pattern("PP ").pattern("PPP").define('P', ModBlocks.TEA_BLOSSOM_PLANKS.get())
                                .unlockedBy("has_tea_blossom_planks", has(ModBlocks.TEA_BLOSSOM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tea_blossom_stairs"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.TEA_BLOSSOM_SLAB.get(), 6)
                                .pattern("PPP").define('P', ModBlocks.TEA_BLOSSOM_PLANKS.get())
                                .unlockedBy("has_tea_blossom_planks", has(ModBlocks.TEA_BLOSSOM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tea_blossom_slab"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.DECORATIONS, ModBlocks.TEA_BLOSSOM_FENCE.get(), 3)
                                .pattern("PSP").pattern("PSP")
                                .define('P', ModBlocks.TEA_BLOSSOM_PLANKS.get()).define('S', Items.STICK)
                                .unlockedBy("has_tea_blossom_planks", has(ModBlocks.TEA_BLOSSOM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tea_blossom_fence"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.REDSTONE, ModBlocks.TEA_BLOSSOM_FENCE_GATE.get(), 1)
                                .pattern("SPS").pattern("SPS")
                                .define('P', ModBlocks.TEA_BLOSSOM_PLANKS.get()).define('S', Items.STICK)
                                .unlockedBy("has_tea_blossom_planks", has(ModBlocks.TEA_BLOSSOM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tea_blossom_fence_gate"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.REDSTONE, ModBlocks.TEA_BLOSSOM_DOOR.get(), 3)
                                .pattern("PP").pattern("PP").pattern("PP").define('P', ModBlocks.TEA_BLOSSOM_PLANKS.get())
                                .unlockedBy("has_tea_blossom_planks", has(ModBlocks.TEA_BLOSSOM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tea_blossom_door"));
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.REDSTONE, ModBlocks.TEA_BLOSSOM_TRAPDOOR.get(), 2)
                                .pattern("PPP").pattern("PPP").define('P', ModBlocks.TEA_BLOSSOM_PLANKS.get())
                                .unlockedBy("has_tea_blossom_planks", has(ModBlocks.TEA_BLOSSOM_PLANKS.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tea_blossom_trapdoor"));

                // 6. Chessboard Tiles & Card-Suit Emblem Blocks (Stonecutting)
                addStonecut(output, ModBlocks.IVORY_CHESS_TILE.get(), ModBlocks.IVORY_CHESS_STAIRS.get(), 1);
                addStonecut(output, ModBlocks.IVORY_CHESS_TILE.get(), ModBlocks.IVORY_CHESS_SLAB.get(), 2);
                addStonecut(output, ModBlocks.IVORY_CHESS_TILE.get(), ModBlocks.IVORY_CHESS_WALL.get(), 1);
                addStonecut(output, ModBlocks.IVORY_CHESS_TILE.get(), ModBlocks.IVORY_CHESS_PILLAR.get(), 1);
                addStonecut(output, ModBlocks.IVORY_CHESS_TILE.get(), ModBlocks.CARD_SUIT_HEART_BLOCK.get(), 1);
                addStonecut(output, ModBlocks.IVORY_CHESS_TILE.get(), ModBlocks.CARD_SUIT_DIAMOND_BLOCK.get(), 1);

                addStonecut(output, ModBlocks.ONYX_CHESS_TILE.get(), ModBlocks.ONYX_CHESS_STAIRS.get(), 1);
                addStonecut(output, ModBlocks.ONYX_CHESS_TILE.get(), ModBlocks.ONYX_CHESS_SLAB.get(), 2);
                addStonecut(output, ModBlocks.ONYX_CHESS_TILE.get(), ModBlocks.ONYX_CHESS_WALL.get(), 1);
                addStonecut(output, ModBlocks.ONYX_CHESS_TILE.get(), ModBlocks.ONYX_CHESS_PILLAR.get(), 1);
                addStonecut(output, ModBlocks.ONYX_CHESS_TILE.get(), ModBlocks.CARD_SUIT_SPADE_BLOCK.get(), 1);
                addStonecut(output, ModBlocks.ONYX_CHESS_TILE.get(), ModBlocks.CARD_SUIT_CLUB_BLOCK.get(), 1);

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.IVORY_CHESS_TILE.get(), 4)
                                .pattern("SQ").pattern("QS")
                                .define('S', ModBlocks.WONDERLAND_STONE.get()).define('Q', Items.QUARTZ)
                                .unlockedBy("has_wonderland_stone", has(ModBlocks.WONDERLAND_STONE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/ivory_chess_tile"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.ONYX_CHESS_TILE.get(), 4)
                                .pattern("SD").pattern("DS")
                                .define('S', ModBlocks.WONDERLAND_STONE.get()).define('D', Items.BLACK_DYE)
                                .unlockedBy("has_wonderland_stone", has(ModBlocks.WONDERLAND_STONE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/onyx_chess_tile"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.DECORATIONS, ModBlocks.HEART_PALACE_LAMP.get(), 4)
                                .pattern(" G ").pattern("GCG").pattern(" G ")
                                .define('G', Items.GOLD_NUGGET)
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/heart_palace_lamp"));

                // 7. Queen's Rose Dyes
                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.MISC, Items.WHITE_DYE, 1)
                                .requires(ModBlocks.WONDERLAND_WHITE_ROSE.get())
                                .unlockedBy("has_white_rose", has(ModBlocks.WONDERLAND_WHITE_ROSE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/white_dye_from_wonderland_rose"));
                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.MISC, Items.PINK_DYE, 1)
                                .requires(ModBlocks.WONDERLAND_PAINTED_ROSE.get())
                                .unlockedBy("has_painted_rose", has(ModBlocks.WONDERLAND_PAINTED_ROSE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/pink_dye_from_wonderland_rose"));
                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.MISC, Items.RED_DYE, 1)
                                .requires(ModBlocks.WONDERLAND_RED_ROSE.get())
                                .unlockedBy("has_red_rose", has(ModBlocks.WONDERLAND_RED_ROSE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/red_dye_from_wonderland_rose"));

                // 8. Queen's Summon Seal (3x3 Crafting Table)
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.QUEEN_SUMMON_SEAL.get(), 1)
                                .pattern("RGR")
                                .pattern("CHC")
                                .pattern("ISO")
                                .define('R', ModBlocks.WONDERLAND_RED_ROSE.get())
                                .define('G', Items.GOLDEN_APPLE)
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('H', ModBlocks.CARD_SUIT_HEART_BLOCK.get())
                                .define('I', ModBlocks.IVORY_CHESS_TILE.get())
                                .define('S', ModItems.SAKURA_CRYSTAL.get())
                                .define('O', ModBlocks.ONYX_CHESS_TILE.get())
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/queen_summon_seal"));

                // 9. Phase 4: Vorpal Sword, Flamingo Croquet Mallet & Hedgehog Ball
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.COMBAT, ModItems.VORPAL_SWORD.get(), 1)
                                .pattern(" S ")
                                .pattern("CEC")
                                .pattern(" D ")
                                .define('S', ModItems.JABBERWOCK_SCALE.get())
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('E', ModItems.JABBERWOCK_EYE.get())
                                .define('D', Items.DIAMOND_SWORD)
                                .unlockedBy("has_jabberwock_eye", has(ModItems.JABBERWOCK_EYE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/vorpal_sword"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.FLAMINGO_MALLET.get(), 1)
                                .pattern("WF ")
                                .pattern("CW ")
                                .pattern(" P ")
                                .define('W', Items.PINK_WOOL)
                                .define('F', Items.FEATHER)
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('P', ModBlocks.TUMTUM_PLANKS.get())
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/flamingo_mallet"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.HEDGEHOG_BALL.get(), 1)
                                .pattern(" B ")
                                .pattern("WCW")
                                .pattern(" A ")
                                .define('B', Items.BROWN_WOOL)
                                .define('W', Items.SWEET_BERRIES)
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('A', Items.APPLE)
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/hedgehog_ball"));

                // 10. Phase 5: White Rabbit Pocket Watch, Wonderland Music Disc & Keyhole Door
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.WHITE_RABBIT_POCKET_WATCH.get(), 1)
                                .pattern(" G ")
                                .pattern("CKC")
                                .pattern(" S ")
                                .define('G', Items.GOLD_INGOT)
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('K', Items.CLOCK)
                                .define('S', ModItems.SAKURA_CRYSTAL.get())
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/white_rabbit_pocket_watch"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.WONDERLAND_MUSIC_DISC.get(), 1)
                                .pattern(" C ")
                                .pattern("RNR")
                                .pattern(" C ")
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('R', ModBlocks.WONDERLAND_RED_ROSE.get())
                                .define('N', Items.NOTE_BLOCK)
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/wonderland_music_disc"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.BUILDING_BLOCKS, ModBlocks.WONDERLAND_KEYHOLE_DOOR.get(), 1)
                                .pattern("IGI")
                                .pattern("GHG")
                                .pattern("IGI")
                                .define('I', ModBlocks.IVORY_CHESS_TILE.get())
                                .define('G', Items.GOLD_INGOT)
                                .define('H', ModBlocks.CARD_SUIT_HEART_BLOCK.get())
                                .unlockedBy("has_ivory_chess", has(ModBlocks.IVORY_CHESS_TILE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/wonderland_keyhole_door"));

                // 11. Phase 6: Wonderland x AE2 Devices & Dedicated Tools
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.LOOKING_GLASS_PATTERN_PROVIDER.get(), 1)
                                .pattern("CLC")
                                .pattern("GPG")
                                .pattern("CLC")
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('L', ModBlocks.LOOKING_GLASS_BLOCK.get())
                                .define('G', Items.GOLD_INGOT)
                                .define('P', ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get())
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/looking_glass_pattern_provider"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.LOOKING_GLASS_BINDING_MIRROR.get(), 1)
                                .pattern(" CL")
                                .pattern(" GC")
                                .pattern("S  ")
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('L', ModBlocks.LOOKING_GLASS_BLOCK.get())
                                .define('G', Items.GOLD_INGOT)
                                .define('S', ModItems.SAKURA_CRYSTAL.get())
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/looking_glass_binding_mirror"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.CHESHIRE_PHASE_CONNECTOR.get(), 2)
                                .pattern("DCD")
                                .pattern("OEO")
                                .pattern("DCD")
                                .define('D', ModItems.JABBERWOCK_SCALE.get())
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('O', ModBlocks.ONYX_CHESS_TILE.get())
                                .define('E', Items.ENDER_PEARL)
                                .unlockedBy("has_jabberwock_scale", has(ModItems.JABBERWOCK_SCALE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/cheshire_phase_connector"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.CHESHIRE_PHASE_LINKER.get(), 1)
                                .pattern(" CE")
                                .pattern(" OC")
                                .pattern("S  ")
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('E', Items.ENDER_PEARL)
                                .define('O', ModBlocks.ONYX_CHESS_TILE.get())
                                .define('S', Items.AMETHYST_SHARD)
                                .unlockedBy("has_lg_crystal", has(ModItems.LOOKING_GLASS_CRYSTAL.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/cheshire_phase_linker"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.CHRONO_WATCH_ACCELERATOR.get(), 1)
                                .pattern("CWC")
                                .pattern("IBI")
                                .pattern("CGC")
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('W', ModItems.WHITE_RABBIT_POCKET_WATCH.get())
                                .define('I', ModBlocks.IVORY_CHESS_TILE.get())
                                .define('B', ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get())
                                .define('G', ModItems.SAKURA_MEMORIAL_PROCESSOR.get())
                                .unlockedBy("has_pocket_watch", has(ModItems.WHITE_RABBIT_POCKET_WATCH.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/chrono_watch_accelerator"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModItems.CHRONO_WEATHER_STAFF.get(), 1)
                                .pattern(" CW")
                                .pattern(" SC")
                                .pattern("G  ")
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('W', ModItems.WHITE_RABBIT_POCKET_WATCH.get())
                                .define('S', ModItems.SAKURA_MEMORIAL_PROCESSOR.get())
                                .define('G', Items.GOLD_INGOT)
                                .unlockedBy("has_pocket_watch", has(ModItems.WHITE_RABBIT_POCKET_WATCH.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/chrono_weather_staff"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.MISC, ModBlocks.FOUR_SUIT_CELESTIAL_ANCHOR.get(), 1)
                                .pattern("HPS")
                                .pattern("CWC")
                                .pattern("DMD")
                                .define('H', ModBlocks.CARD_SUIT_HEART_BLOCK.get())
                                .define('S', ModBlocks.CARD_SUIT_SPADE_BLOCK.get())
                                .define('D', ModBlocks.CARD_SUIT_DIAMOND_BLOCK.get())
                                .define('M', ModBlocks.CARD_SUIT_CLUB_BLOCK.get())
                                .define('P', ModItems.SAKURA_MEMORIAL_PROCESSOR.get())
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('W', ModItems.WHITE_RABBIT_POCKET_WATCH.get())
                                .unlockedBy("has_pocket_watch", has(ModItems.WHITE_RABBIT_POCKET_WATCH.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/four_suit_celestial_anchor"));

                // 12. Phase 7: Wonderland Meat Cooking (Furnace / Smoker / Campfire) & Culinary Dishes
                addWonderlandMeatCooking(output, ModItems.RAW_WONDERLAND_HARE.get(), ModItems.COOKED_WONDERLAND_HARE.get(), "wonderland_hare");
                addWonderlandMeatCooking(output, ModItems.RAW_DODO_MEAT.get(), ModItems.COOKED_DODO_MEAT.get(), "dodo_meat");
                addWonderlandMeatCooking(output, ModItems.RAW_MOCK_TURTLE_MEAT.get(), ModItems.COOKED_MOCK_TURTLE_MEAT.get(), "mock_turtle_meat");
                addWonderlandMeatCooking(output, ModItems.RAW_GRYPHON_MEAT.get(), ModItems.COOKED_GRYPHON_MEAT.get(), "gryphon_meat");
                addWonderlandMeatCooking(output, ModItems.RAW_WONDERLAND_MORSEL.get(), ModItems.COOKED_WONDERLAND_MORSEL.get(), "wonderland_morsel");
                addWonderlandMeatCooking(output, ModItems.RAW_JABBERWOCK_MEAT.get(), ModItems.COOKED_JABBERWOCK_MEAT.get(), "jabberwock_meat");

                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.FOOD, ModItems.BEAUTIFUL_SOUP.get(), 1)
                                .requires(ModItems.COOKED_MOCK_TURTLE_MEAT.get())
                                .requires(Items.KELP)
                                .requires(ModBlocks.WONDERLAND_BLUE_MUSHROOM.get())
                                .requires(Items.BOWL)
                                .unlockedBy("has_mock_turtle_meat", has(ModItems.COOKED_MOCK_TURTLE_MEAT.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/beautiful_soup"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.FOOD, ModItems.QUEEN_STOLEN_BERRY_TART.get(), 2)
                                .pattern("SRS")
                                .pattern("BEB")
                                .pattern("WHW")
                                .define('S', Items.SUGAR)
                                .define('R', ModBlocks.WONDERLAND_RED_ROSE.get())
                                .define('B', Items.SWEET_BERRIES)
                                .define('E', Items.EGG)
                                .define('W', Items.WHEAT)
                                .define('H', Items.HONEY_BOTTLE)
                                .unlockedBy("has_red_rose", has(ModBlocks.WONDERLAND_RED_ROSE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/queen_stolen_berry_tart"));

                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.FOOD, ModItems.MAD_TEA_GLAZED_HARE.get(), 1)
                                .requires(ModItems.COOKED_WONDERLAND_HARE.get())
                                .requires(ModItems.WONDERLAND_TEA.get())
                                .requires(Items.GOLDEN_CARROT)
                                .requires(Items.BOWL)
                                .unlockedBy("has_cooked_hare", has(ModItems.COOKED_WONDERLAND_HARE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/mad_tea_glazed_hare"));

                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.FOOD, ModItems.CAUCUS_HERB_ROAST_DODO.get(), 1)
                                .requires(ModItems.COOKED_DODO_MEAT.get())
                                .requires(ModItems.COOKED_WONDERLAND_MORSEL.get())
                                .requires(Items.BAKED_POTATO)
                                .requires(ModBlocks.WONDERLAND_PAINTED_ROSE.get())
                                .requires(Items.BOWL)
                                .unlockedBy("has_cooked_dodo", has(ModItems.COOKED_DODO_MEAT.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/caucus_herb_roast_dodo"));

                net.minecraft.data.recipes.ShapelessRecipeBuilder.shapeless(
                                net.minecraft.data.recipes.RecipeCategory.FOOD, ModItems.TULGEY_MUSHROOM_GRYPHON_STEW.get(), 1)
                                .requires(ModItems.COOKED_GRYPHON_MEAT.get())
                                .requires(ModBlocks.WONDERLAND_BLUE_MUSHROOM.get())
                                .requires(ModBlocks.WONDERLAND_PINK_MUSHROOM.get())
                                .requires(ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .requires(Items.BOWL)
                                .unlockedBy("has_cooked_gryphon", has(ModItems.COOKED_GRYPHON_MEAT.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/tulgey_mushroom_gryphon_stew"));

                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.FOOD, ModItems.ROYAL_JABBERWOCK_BANQUET.get(), 1)
                                .pattern("GCG")
                                .pattern("MJT")
                                .pattern("RBP")
                                .define('G', Items.GOLDEN_CARROT)
                                .define('C', ModItems.LOOKING_GLASS_CRYSTAL.get())
                                .define('M', ModItems.COOKED_MOCK_TURTLE_MEAT.get())
                                .define('J', ModItems.COOKED_JABBERWOCK_MEAT.get())
                                .define('T', ModItems.COOKED_GRYPHON_MEAT.get())
                                .define('R', ModBlocks.WONDERLAND_RED_ROSE.get())
                                .define('B', Items.BOWL)
                                .define('P', Items.BAKED_POTATO)
                                .unlockedBy("has_cooked_jabberwock", has(ModItems.COOKED_JABBERWOCK_MEAT.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/royal_jabberwock_banquet"));

                // Author Fumo plushie: Sakura Forger recipe
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(Items.PINK_WOOL, 1)
                                .input(Items.WHITE_WOOL, 1)
                                .input(ModItems.SAKURA_CRYSTAL.get(), 1)
                                .input(ModItems.LOOKING_GLASS_CRYSTAL.get(), 1)
                                .output(ModBlocks.AUTHOR_FUMO.get(), 1)
                                .energy(2_000.0).time(60)
                                .save(output, machineRecipeId("forger/author_fumo"));

                // Character Fumo plushies: Sakura Forger recipes
                addFumoForgerRecipe(output, "riuri_fumo", ModBlocks.RIURI_FUMO.get(),
                                Items.LIGHT_BLUE_WOOL, Items.WHITE_WOOL, ModItems.SAKURA_CRYSTAL.get(), ModItems.SAKURA_PEARL.get());
                addFumoForgerRecipe(output, "shiori_fumo", ModBlocks.SHIORI_FUMO.get(),
                                Items.YELLOW_WOOL, Items.WHITE_WOOL, ModItems.SAKURA_CRYSTAL.get(), ModItems.SAKURA_PEARL.get());
                addFumoForgerRecipe(output, "vivian_fumo", ModBlocks.VIVIAN_FUMO.get(),
                                Items.PURPLE_WOOL, Items.RED_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.AMETHYST_SHARD);
                addFumoForgerRecipe(output, "frostella_fumo", ModBlocks.FROSTELLA_FUMO.get(),
                                Items.CYAN_WOOL, Items.WHITE_WOOL, ModItems.GLACIAL_PRISM.get(), Items.BLUE_ICE);
                addFumoForgerRecipe(output, "aya_fumo", ModBlocks.AYA_FUMO.get(),
                                Items.BROWN_WOOL, Items.ORANGE_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.QUARTZ);
                addFumoForgerRecipe(output, "ann_fumo", ModBlocks.ANN_FUMO.get(),
                                Items.YELLOW_WOOL, Items.WHITE_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.EMERALD);
                addFumoForgerRecipe(output, "freynia_fumo", ModBlocks.FREYNIA_FUMO.get(),
                                Items.LIME_WOOL, Items.LIGHT_BLUE_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.GLOWSTONE_DUST);
                addFumoForgerRecipe(output, "shadow_mistress_fumo", ModBlocks.SHADOW_MISTRESS_FUMO.get(),
                                Items.BLACK_WOOL, Items.PINK_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.ENDER_PEARL);
                addFumoForgerRecipe(output, "yinxin_fumo", ModBlocks.YINXIN_FUMO.get(),
                                Items.CYAN_WOOL, Items.RED_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.AMETHYST_SHARD);
                addFumoForgerRecipe(output, "artemis_fumo", ModBlocks.ARTEMIS_FUMO.get(),
                                Items.YELLOW_WOOL, Items.WHITE_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.GOLDEN_APPLE);
                addFumoForgerRecipe(output, "flaming_spirit_fumo", ModBlocks.FLAMING_SPIRIT_FUMO.get(),
                                Items.RED_WOOL, Items.BLACK_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.BLAZE_POWDER);
                addFumoForgerRecipe(output, "mercenary_f_fumo", ModBlocks.MERCENARY_F_FUMO.get(),
                                Items.BLACK_WOOL, Items.ORANGE_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.IRON_INGOT);
                addFumoForgerRecipe(output, "gina_fumo", ModBlocks.GINA_FUMO.get(),
                                Items.BROWN_WOOL, Items.ORANGE_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.COPPER_INGOT);
                addFumoForgerRecipe(output, "zhimeng_fumo", ModBlocks.ZHIMENG_FUMO.get(),
                                Items.RED_WOOL, Items.PURPLE_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.EMERALD);
                addFumoForgerRecipe(output, "edith_fumo", ModBlocks.EDITH_FUMO.get(),
                                Items.YELLOW_WOOL, Items.WHITE_WOOL, ModItems.SAKURA_CRYSTAL.get(), Items.GOLD_INGOT);
                addFumoForgerRecipe(output, "icy_fumo", ModBlocks.ICY_FUMO.get(),
                                Items.LIGHT_BLUE_WOOL, Items.WHITE_WOOL, ModItems.GLACIAL_PRISM.get(), Items.PACKED_ICE);

                // Twin-Star Quantum Bridge: Sakura Forger recipe
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(appeng.core.definitions.AEBlocks.QUANTUM_RING.asItem(), 16)
                                .input(appeng.core.definitions.AEBlocks.QUANTUM_LINK.asItem(), 2)
                                .input(ModBlocks.RIURI_FUMO.get(), 1)
                                .input(ModBlocks.SHIORI_FUMO.get(), 1)
                                .input(ModItems.SAKURA_PEARL.get(), 16)
                                .input(appeng.core.definitions.AEItems.SINGULARITY.asItem(), 16)
                                .output(ModBlocks.TWIN_STAR_QUANTUM_BRIDGE.get(), 2)
                                .energy(64_000.0).time(200)
                                .save(output, machineRecipeId("forger/twin_star_quantum_bridge"));

                // Curios accessories: Sakura Forger recipes
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(ModItems.ASTRAL_INGOT.get(), 4)
                                .input(Items.GOLDEN_APPLE, 4)
                                .input(Items.GLISTERING_MELON_SLICE, 4)
                                .input(ModItems.SAKURA_PEARL.get(), 4)
                                .output(ModItems.LIFE_RING.get(), 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("forger/life_ring"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(Items.SPYGLASS, 1)
                                .input(Items.GLOWSTONE_DUST, 8)
                                .input(appeng.core.definitions.AEItems.CALCULATION_PROCESSOR.asItem(), 2)
                                .input(ModItems.ASTRAL_INGOT.get(), 2)
                                .output(ModItems.THERMAL_TRACKER.get(), 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("forger/thermal_tracker"));
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(Items.HEART_OF_THE_SEA, 1)
                                .input(Items.NAUTILUS_SHELL, 4)
                                .input(ModItems.SAKURA_PEARL.get(), 4)
                                .input(ModItems.GLACIAL_PRISM.get(), 4)
                                .output(ModItems.WATER_REPELLING_PEARL.get(), 1)
                                .energy(16_000.0).time(120)
                                .save(output, machineRecipeId("forger/water_repelling_pearl"));

                // Royal Hedge: survival crafting recipe from Wonderland leaves & red rose
                net.minecraft.data.recipes.ShapedRecipeBuilder.shaped(
                                net.minecraft.data.recipes.RecipeCategory.DECORATIONS, ModBlocks.ROYAL_HEDGE.get(), 8)
                                .pattern(" L ")
                                .pattern("LRL")
                                .pattern(" L ")
                                .define('L', net.minecraft.world.item.crafting.Ingredient.of(
                                                ModBlocks.TUMTUM_LEAVES.get(),
                                                ModBlocks.TEA_BLOSSOM_LEAVES.get(),
                                                Items.CHERRY_LEAVES))
                                .define('R', ModBlocks.WONDERLAND_RED_ROSE.get())
                                .unlockedBy("has_red_rose", has(ModBlocks.WONDERLAND_RED_ROSE.get()))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "crafting/royal_hedge"));
        }

        private static void addFumoForgerRecipe(
                        RecipeOutput output,
                        String name,
                        net.minecraft.world.level.ItemLike fumoBlock,
                        net.minecraft.world.level.ItemLike woolA,
                        net.minecraft.world.level.ItemLike woolB,
                        net.minecraft.world.level.ItemLike crystal,
                        net.minecraft.world.level.ItemLike accent) {
                SakuraMachineRecipeBuilder.of(SakuraMachineType.SAKURA_FORGER)
                                .input(woolA, 1)
                                .input(woolB, 1)
                                .input(crystal, 4)
                                .input(accent, 1)
                                .output(fumoBlock, 1)
                                .energy(2_000.0).time(60)
                                .save(output, machineRecipeId("forger/" + name));
        }

        private static void addWonderlandMeatCooking(
                        RecipeOutput output,
                        net.minecraft.world.level.ItemLike raw,
                        net.minecraft.world.level.ItemLike cooked,
                        String name) {
                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.smelting(
                                net.minecraft.world.item.crafting.Ingredient.of(raw),
                                net.minecraft.data.recipes.RecipeCategory.FOOD,
                                cooked, 0.35F, 200)
                                .unlockedBy("has_raw_" + name, has(raw))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smelting/cooked_" + name));
                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.smoking(
                                net.minecraft.world.item.crafting.Ingredient.of(raw),
                                net.minecraft.data.recipes.RecipeCategory.FOOD,
                                cooked, 0.35F, 100)
                                .unlockedBy("has_raw_" + name, has(raw))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "smoking/cooked_" + name));
                net.minecraft.data.recipes.SimpleCookingRecipeBuilder.campfireCooking(
                                net.minecraft.world.item.crafting.Ingredient.of(raw),
                                net.minecraft.data.recipes.RecipeCategory.FOOD,
                                cooked, 0.35F, 600)
                                .unlockedBy("has_raw_" + name, has(raw))
                                .save(output, ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "campfire/cooked_" + name));
        }
}