package com.loliprincessnina.sakuramemorial.compat.jei;

import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.client.screen.SakuraMachineScreen;
import com.loliprincessnina.sakuramemorial.compat.ae2.Ae2RecipeCompat;
import com.loliprincessnina.sakuramemorial.compat.external.DataEnergisticsCompat;
import com.loliprincessnina.sakuramemorial.compat.external.DraconicEvolutionCompat;
import com.loliprincessnina.sakuramemorial.compat.external.SoftModRecipeBridge;
import com.loliprincessnina.sakuramemorial.fluid.ModFluids;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.recipe.CrystalGrowthRegistry;
import com.loliprincessnina.sakuramemorial.recipe.ModRecipes;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMachineRecipe;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMixerRecipeHelper;
import com.loliprincessnina.sakuramemorial.recipe.VanillaPackingRecipeHelper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import mezz.jei.api.runtime.IRecipesGui;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * JEI integration plugin for Sakura Memorial.
 * - Sakura Calciner: no custom category; registers machine + each furnace module as catalysts
 *   for vanilla Smelting, Blasting, Smoking, and Campfire Cooking, and opens all 4 on GUI click.
 * - All other 7 machines: dedicated Sakura Memorial JEI categories that clearly display the
 *   required Function Slot module/mold/press, without polluting other mods' JEI categories.
 * - Sakura Synthesizer: Smithing catalyst removed.
 */
@JeiPlugin
public class SakuraMemorialJeiPlugin implements IModPlugin {

    private static final ResourceLocation PLUGIN_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "jei_plugin");

    private static final Map<SakuraMachineType, RecipeType<SakuraJeiRecipe>> RECIPE_TYPES =
            new EnumMap<>(SakuraMachineType.class);

    static {
        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            if (machineType == SakuraMachineType.OMNI_GALVANIZER
                    || machineType == SakuraMachineType.SAKURA_GENERATOR) {
                continue;
            }
            RECIPE_TYPES.put(machineType, SakuraMachineJeiCategory.createRecipeType(machineType));
        }
    }

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_ID;
    }

    @Override
    public void registerIngredients(IModIngredientRegistration registration) {
        registration.register(
                SakuraMemorialKeyJeiIngredients.TYPE,
                SakuraMemorialKeyJeiIngredients.INGREDIENTS,
                SakuraMemorialKeyJeiIngredients.HELPER,
                SakuraMemorialKeyJeiIngredients.RENDERER,
                SakuraMemorialKeyJeiIngredients.CODEC
        );
        SakuraMemorialKeyJeiIngredients.registerAe2JeiConverterIfLoaded();
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        for (Map.Entry<SakuraMachineType, RecipeType<SakuraJeiRecipe>> entry : RECIPE_TYPES.entrySet()) {
            registration.addRecipeCategories(new SakuraMachineJeiCategory(
                    entry.getKey(),
                    entry.getValue(),
                    guiHelper
            ));
        }
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        // Ensure all wildcard Tag-driven caches are freshly scanned against the synced client tags
        SoftModRecipeBridge.refreshDynamicTagCaches();
        VanillaPackingRecipeHelper.invalidateTagCache();
        Map<SakuraMachineType, List<SakuraJeiRecipe>> byMachine = new EnumMap<>(SakuraMachineType.class);
        for (SakuraMachineType type : RECIPE_TYPES.keySet()) {
            byMachine.put(type, new ArrayList<>());
        }

        // 1. Custom SakuraMachineRecipes
        for (RecipeHolder<SakuraMachineRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get())) {
            SakuraMachineRecipe recipe = holder.value();
            List<SakuraJeiRecipe> list = byMachine.get(recipe.machine());
            if (list != null) {
                list.add(SakuraJeiRecipe.fromMachineRecipe(recipe));
            }
        }

        // 2. Sakura Collapsor: 3 strict fixed recipes
        addCollapsorJeiRecipes(byMachine.get(SakuraMachineType.SAKURA_COLLAPSOR));

        // 3. Sakura Germinator: unified crystal growth catalog (Vanilla, AE2, Sakura, ae2_gvt, data_energistics, ae2lt, ae2cs)
        byMachine.get(SakuraMachineType.SAKURA_GERMINATOR).addAll(CrystalGrowthRegistry.collectJeiRecipes());

        // 4. AE2 Inscriber (3 modes: Press -> Synthesizer, Crushing -> Disintegrator, Combining -> Polymerizer)
        // Displayed in Sakura Memorial's own machine JEI categories instead of AE2's Inscriber catalysts.
        List<SakuraJeiRecipe> synthesizerRecipes = byMachine.get(SakuraMachineType.SAKURA_SYNTHESIZER);
        addInscriberRecipesDeduplicated(synthesizerRecipes,
                Ae2RecipeCompat.collectInscriberPressJeiRecipes(level));
        // Universal 2x2, 3x3 & Unpacking crafting recipes (deduplicated against manual recipes)
        synthesizerRecipes.addAll(
                VanillaPackingRecipeHelper.collectPackingAndUnpackingJeiRecipes(level, synthesizerRecipes));
        // AllTheOres Plate / Rod / Gear molding recipes (only when alltheores is loaded)
        synthesizerRecipes.addAll(
                SoftModRecipeBridge.collectAllTheOresSynthesizerJeiRecipes(synthesizerRecipes));

        // AllTheOres molten fluid casting & solid/raw-ore melting recipes for Sakura Phasor
        byMachine.get(SakuraMachineType.SAKURA_PHASOR)
                .addAll(SoftModRecipeBridge.collectAllTheOresPhasorJeiRecipes());
        // ECO Large Integrated Working Station pure recipes (without neoforge:mod_loaded) for Sakura Phasor
        byMachine.get(SakuraMachineType.SAKURA_PHASOR)
                .addAll(SoftModRecipeBridge.collectEcoLargeWorkingStationJeiRecipes(level));
        // Heavy Water Module: 1,000 mB Water -> 1,000 mB Mekanism Heavy Water (dedicated Phasor JEI page)
        if (ModList.get().isLoaded("mekanism")) {
            net.minecraft.world.level.material.Fluid heavyWater =
                    BuiltInRegistries.FLUID.get(ResourceLocation.parse("mekanism:heavy_water"));
            if (heavyWater != Fluids.EMPTY) {
                byMachine.get(SakuraMachineType.SAKURA_PHASOR).add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                        Ingredient.of(ModItems.HEAVY_WATER_MODULE.get()), Optional.empty(),
                        List.of(),
                        Optional.of(SizedFluidIngredient.of(Fluids.WATER, 1000)),
                        List.of(),
                        Optional.of(new FluidStack(heavyWater, 1000)),
                        1000.0, 20, null, null
                ));
            }
        }

        byMachine.get(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .addAll(Ae2RecipeCompat.collectInscriberCrushingJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_POLYMERIZER)
                .addAll(Ae2RecipeCompat.collectInscriberProcessorJeiRecipes(level));

        // 5. Sakura Refluentor:
        // Per unified JEI rule: recipes that already have native mod JEI categories (AE2 Charger,
        // Mekanism Rotary/Oxidizing/Crystallizing/Crushing, EnderIO, Powah, AA, ae2lt firmament_conversion)
        // are NOT duplicated here; they receive Sakura machine + module Catalysts on their native JEI pages.
        // Kept here: AE2 In-World Transform, ae2_gvt gravity, and ae2lt lightning_strike / lightning_transform.
        List<SakuraJeiRecipe> refluentorRecipes = byMachine.get(SakuraMachineType.SAKURA_REFLUENTOR);
        refluentorRecipes.addAll(Ae2RecipeCompat.collectTransformJeiRecipes(level));
        refluentorRecipes.addAll(SoftModRecipeBridge.collectAe2GvtJeiRecipes());
        refluentorRecipes.addAll(SoftModRecipeBridge.collectAe2LtJeiRecipes(level));
        refluentorRecipes.addAll(SoftModRecipeBridge.collectExtendedAeCrystalFixerJeiRecipes(level));

        // 6. Sakura Mixer: dedicated category (Water Filling + all vanilla/modded PotionBrewing recipes)
        byMachine.get(SakuraMachineType.SAKURA_MIXER)
                .addAll(SakuraMixerRecipeHelper.collectJeiRecipes(level));

        // 6b. Sakura Calciner: dedicated category for EnderIO single-item smelting (plus any custom SakuraMachineRecipe)
        byMachine.get(SakuraMachineType.SAKURA_CALCINER)
                .addAll(SoftModRecipeBridge.collectEnderIoSingleSmeltingJeiRecipes(level));

        // 6c. Sakura Bottling Station & Sakura Vacuum Station
        byMachine.get(SakuraMachineType.SAKURA_BOTTLING_STATION)
                .addAll(com.loliprincessnina.sakuramemorial.recipe.SakuraBottlingRecipeHelper.collectJeiRecipes());
        byMachine.get(SakuraMachineType.SAKURA_VACUUM_STATION)
                .addAll(com.loliprincessnina.sakuramemorial.recipe.SakuraVacuumRecipeHelper.collectJeiRecipes(level));

        // 7. Sakura Fusion Core: Draconic Evolution Fusion Crafting (when loaded)
        if (ModList.get().isLoaded(DraconicEvolutionCompat.MOD_ID)) {
            byMachine.get(SakuraMachineType.SAKURA_FUSION_CORE)
                    .addAll(SoftModRecipeBridge.collectDraconicFusionJeiRecipes(level));
        }

        // 8. Sakura Dreamweaver: built-in default recipes + Create compacting (deduplicated) & sequenced_assembly
        List<SakuraJeiRecipe> dreamweaverRecipes = byMachine.get(SakuraMachineType.SAKURA_DREAMWEAVER);
        if (dreamweaverRecipes != null) {
            dreamweaverRecipes.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                    Ingredient.of(ModItems.BLANK_MODULE.get()), Optional.empty(),
                    List.of(SizedIngredient.of(ModItems.SAKURA_INGOT.get(), 1)), Optional.empty(),
                    List.of(new ItemStack(ModItems.SAKURA_MEMORIAL_ALLOY.get(), 1)), Optional.empty(),
                    4000.0, 40, null, null, null,
                    new GenericStack(SakuraMemorialKey.SAKURA_MEMORIAL, 1000L)
            ));
            dreamweaverRecipes.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING,
                    Ingredient.of(ModItems.BLANK_MODULE.get()), Optional.empty(),
                    List.of(SizedIngredient.of(ModBlocks.SAKURA_BLOCK.get(), 1)), Optional.empty(),
                    List.of(new ItemStack(ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), 1)), Optional.empty(),
                    16000.0, 80, null, null, null,
                    new GenericStack(SakuraMemorialKey.SAKURA_MEMORIAL, 8000L)
            ));
            if (ModList.get().isLoaded("create")) {
                dreamweaverRecipes.addAll(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.collectCompactingJeiRecipes(level));
                dreamweaverRecipes.addAll(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.collectSequencedAssemblyJeiRecipes(level));
            }
        }

        for (Map.Entry<SakuraMachineType, RecipeType<SakuraJeiRecipe>> entry : RECIPE_TYPES.entrySet()) {
            registration.addRecipes(entry.getValue(), byMachine.get(entry.getKey()));
        }
    }

    private static void addCollapsorJeiRecipes(List<SakuraJeiRecipe> list) {
        Item matterBall = BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:matter_ball"));
        Item singularity = BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:singularity"));
        if (matterBall != Items.AIR) {
            list.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE,
                    Ingredient.of(ModItems.MATTER_BALL_MODULE.get()), Optional.empty(),
                    List.of(SizedIngredient.of(Items.COBBLESTONE, VanillaPackingRecipeHelper.COLLAPSOR_ITEM_MATTER_COST)),
                    Optional.empty(),
                    List.of(new ItemStack(matterBall, 1)), Optional.empty(),
                    2000.0, 60, null, null,
                    "jei.sakuramemorial.collapsor.any_item"
            ));
            list.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE,
                    Ingredient.of(ModItems.MATTER_BALL_MODULE.get()), Optional.empty(),
                    List.of(),
                    Optional.of(SizedFluidIngredient.of(Fluids.WATER, VanillaPackingRecipeHelper.COLLAPSOR_FLUID_MATTER_COST)),
                    List.of(new ItemStack(matterBall, 1)), Optional.empty(),
                    2000.0, 60, null, null,
                    "jei.sakuramemorial.collapsor.any_fluid"
            ));
        }
        if (matterBall != Items.AIR && singularity != Items.AIR) {
            list.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE,
                    Ingredient.of(ModItems.SINGULARITY_MODULE.get()), Optional.empty(),
                    List.of(SizedIngredient.of(matterBall, 64)), Optional.empty(),
                    List.of(new ItemStack(singularity, 1)), Optional.empty(),
                    8000.0, 100, null, null
            ));
        }
        if (singularity != Items.AIR && ModList.get().isLoaded("data_energistics")) {
            DataEnergisticsCompat.getSingularityBlock().ifPresent(blockItem -> list.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE,
                    Ingredient.of(ModItems.SINGULARITY_BLOCK_MODULE.get()), Optional.empty(),
                    List.of(SizedIngredient.of(singularity, 32)), Optional.empty(),
                    List.of(new ItemStack(blockItem, 1)), Optional.empty(),
                    32000.0, 160, null, null
            )));
        }
    }

    private static void addInscriberRecipesDeduplicated(List<SakuraJeiRecipe> target, List<SakuraJeiRecipe> incoming) {
        java.util.Set<Item> existingOutputs = new java.util.HashSet<>();
        for (SakuraJeiRecipe existing : target) {
            if (existing.itemOutputs().size() == 1 && !existing.itemOutputs().getFirst().isEmpty()) {
                existingOutputs.add(existing.itemOutputs().getFirst().getItem());
            }
        }
        for (SakuraJeiRecipe recipe : incoming) {
            if (recipe.itemOutputs().size() == 1 && existingOutputs.contains(recipe.itemOutputs().getFirst().getItem())) {
                continue;
            }
            target.add(recipe);
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        // 1. Dedicated Sakura Memorial categories: register ONLY each machine (recipes already display required modules)
        for (Map.Entry<SakuraMachineType, RecipeType<SakuraJeiRecipe>> entry : RECIPE_TYPES.entrySet()) {
            registration.addRecipeCatalyst(new ItemStack(entry.getKey().getBlock()), entry.getValue());
        }

        // 2. Sakura Calciner: register machine + corresponding module for the 4 vanilla cooking categories
        ItemStack calciner = new ItemStack(SakuraMachineType.SAKURA_CALCINER.getBlock());
        registration.addRecipeCatalyst(calciner, RecipeTypes.SMELTING);
        registration.addRecipeCatalyst(new ItemStack(ModItems.FURNACE_MODULE.get()), RecipeTypes.SMELTING);

        registration.addRecipeCatalyst(calciner, RecipeTypes.BLASTING);
        registration.addRecipeCatalyst(new ItemStack(ModItems.BLAST_FURNACE_MODULE.get()), RecipeTypes.BLASTING);

        registration.addRecipeCatalyst(calciner, RecipeTypes.SMOKING);
        registration.addRecipeCatalyst(new ItemStack(ModItems.SMOKER_MODULE.get()), RecipeTypes.SMOKING);

        registration.addRecipeCatalyst(calciner, RecipeTypes.CAMPFIRE_COOKING);
        registration.addRecipeCatalyst(new ItemStack(ModItems.CAMPFIRE_MODULE.get()), RecipeTypes.CAMPFIRE_COOKING);

        // 3. External mod JEI categories (soft-dependency safe lookup by ResourceLocation)
        // Note: ae2:inscriber is intentionally omitted here and displayed in our own Synthesizer / Disintegrator / Polymerizer JEI pages.
        addExternalCatalysts(registration, "ae2:charger",
                new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                new ItemStack(ModItems.CHARGER_MODULE.get()));
        // AE2 In-World Transformation (ae2:transform): register Refluentor + Water Bucket + Lava Bucket + Tiny TNT + any modpack fluid buckets
        List<ItemStack> transformCatalysts = new ArrayList<>();
        transformCatalysts.add(new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()));
        transformCatalysts.add(new ItemStack(Items.WATER_BUCKET));
        transformCatalysts.add(new ItemStack(Items.LAVA_BUCKET));
        Item tinyTnt = BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:tiny_tnt"));
        if (tinyTnt != Items.AIR) {
            transformCatalysts.add(new ItemStack(tinyTnt));
        }
        Level clientLevel = Minecraft.getInstance().level;
        if (clientLevel != null) {
            for (ItemStack extraBucket : Ae2RecipeCompat.collectTransformTriggerBuckets(clientLevel)) {
                Item bucketItem = extraBucket.getItem();
                if (bucketItem != Items.WATER_BUCKET && bucketItem != Items.LAVA_BUCKET) {
                    transformCatalysts.add(extraBucket);
                }
            }
        }
        addExternalCatalysts(registration, "ae2:transform", transformCatalysts.toArray(ItemStack[]::new));

        if (ModList.get().isLoaded("mekanism")) {
            // Mekanism 10.7 Rotary Condensentrator uses two separate JEI categories:
            // mekanism:decondensentrating (Liquid -> Gas) and mekanism:condensentrating (Gas -> Liquid)
            addExternalCatalysts(registration, "mekanism:decondensentrating",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.VAPORIZATION_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:condensentrating",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.CONDENSATION_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:rotary",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.VAPORIZATION_MODULE.get()),
                    new ItemStack(ModItems.CONDENSATION_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:oxidizing",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.SUBLIMATION_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:crystallizing",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.DEPOSITION_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:smelting",
                    new ItemStack(SakuraMachineType.SAKURA_CALCINER.getBlock()),
                    new ItemStack(ModItems.MEKANISM_SMELTING_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:crushing",
                    new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock()),
                    new ItemStack(ModItems.MEKANISM_CRUSHING_MODULE.get()));
            // Polymizer: Mekanism Combiner -> Alloying Module 2X
            addExternalCatalysts(registration, "mekanism:combining",
                    new ItemStack(SakuraMachineType.SAKURA_POLYMERIZER.getBlock()),
                    new ItemStack(ModItems.ALLOYING_MODULE_2X.get()));
            // Phasor: 16 Mekanism machine modules (13 single-tank + 3 dual-tank)
            ItemStack phasorStack = new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock());
            addExternalCatalysts(registration, "mekanism:metallurgic_infusing", phasorStack, new ItemStack(ModItems.METALLURGIC_INFUSER_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:compressing", phasorStack, new ItemStack(ModItems.OSMIUM_COMPRESSOR_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:purifying", phasorStack, new ItemStack(ModItems.PURIFICATION_CHAMBER_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:injecting", phasorStack, new ItemStack(ModItems.CHEMICAL_INJECTION_CHAMBER_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:dissolution", phasorStack, new ItemStack(ModItems.CHEMICAL_DISSOLUTION_CHAMBER_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:washing", phasorStack, new ItemStack(ModItems.CHEMICAL_WASHER_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:reaction", phasorStack, new ItemStack(ModItems.PRESSURIZED_REACTION_CHAMBER_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:centrifuging", phasorStack, new ItemStack(ModItems.ISOTOPIC_CENTRIFUGE_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:nutritional_liquifier", phasorStack, new ItemStack(ModItems.NUTRITIONAL_LIQUIFIER_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:pigment_extracting", phasorStack, new ItemStack(ModItems.PIGMENT_EXTRACTOR_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:painting", phasorStack, new ItemStack(ModItems.PAINTING_MACHINE_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:activating", phasorStack, new ItemStack(ModItems.SOLAR_NEUTRON_ACTIVATOR_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:nucleosynthesizing", phasorStack, new ItemStack(ModItems.ANTIPROTONIC_NUCLEOSYNTHESIZER_MODULE.get()));
            ItemStack dreamweaverMek = new ItemStack(SakuraMachineType.SAKURA_DREAMWEAVER.getBlock());
            addExternalCatalysts(registration, "mekanism:chemical_infusing", dreamweaverMek, new ItemStack(ModItems.CHEMICAL_INFUSER_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:separating", dreamweaverMek, new ItemStack(ModItems.ELECTROLYTIC_SEPARATOR_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:pigment_mixing", dreamweaverMek, new ItemStack(ModItems.PIGMENT_MIXER_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:evaporating", phasorStack, new ItemStack(ModItems.THERMAL_EVAPORATION_MODULE.get()));
            addExternalCatalysts(registration, "mekanism:sps_casing", phasorStack, new ItemStack(ModItems.SPS_MODULE.get()));
            // Disintegrator: Mekanism Precision Sawmill
            addExternalCatalysts(registration, "mekanism:sawing",
                    new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock()),
                    new ItemStack(ModItems.PRECISION_SAWMILL_MODULE.get()));
        }
        if (ModList.get().isLoaded("mekmm")) {
            // Polymizer: Mekanism MoreMachine Pressor -> Alloying Module 3X
            addExternalCatalysts(registration, "mekanism:pressing",
                    new ItemStack(SakuraMachineType.SAKURA_POLYMERIZER.getBlock()),
                    new ItemStack(ModItems.ALLOYING_MODULE_3X.get()));
            // Disintegrator: Mekanism MoreMachine Recycler
            addExternalCatalysts(registration, "mekanism:recycling",
                    new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock()),
                    new ItemStack(ModItems.RECYCLER_MODULE.get()));
        }
        if (ModList.get().isLoaded("enderio")) {
            // EnderIO 8.x SagMillCategory uses "enderio:sagmilling" (no underscore); register both IDs for safety.
            addExternalCatalysts(registration, "enderio:sagmilling",
                    new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock()),
                    new ItemStack(ModItems.ENDERIO_CRUSHING_MODULE.get()));
            addExternalCatalysts(registration, "enderio:sag_milling",
                    new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock()),
                    new ItemStack(ModItems.ENDERIO_CRUSHING_MODULE.get()));
            addExternalCatalysts(registration, "enderio:alloy_smelting",
                    new ItemStack(SakuraMachineType.SAKURA_POLYMERIZER.getBlock()),
                    new ItemStack(ModItems.ALLOYING_MODULE_2X.get()),
                    new ItemStack(ModItems.ALLOYING_MODULE_3X.get()));
            addExternalCatalysts(registration, "enderio:slicing",
                    new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                    new ItemStack(ModItems.SLICE_N_SPLICE_MODULE.get()));
            addExternalCatalysts(registration, "enderio:soul_binding",
                    new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                    new ItemStack(ModItems.SOUL_BINDER_MODULE.get()));
        }
        if (ModList.get().isLoaded("powah")) {
            addExternalCatalysts(registration, "powah:energizing",
                    new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                    new ItemStack(ModItems.ENERGIZING_ORB_MODULE.get()));
        }
        if (ModList.get().isLoaded("actuallyadditions")) {
            addExternalCatalysts(registration, "actuallyadditions:laser",
                    new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                    new ItemStack(ModItems.ATOMIC_RECONSTRUCTOR_MODULE.get()));
            // Register both actuallyadditions:empowering and actuallyadditions:empowerer for cross-version JEI category ID safety
            addExternalCatalysts(registration, "actuallyadditions:empowering",
                    new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                    new ItemStack(ModItems.EMPOWERER_MODULE.get()));
            addExternalCatalysts(registration, "actuallyadditions:empowerer",
                    new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                    new ItemStack(ModItems.EMPOWERER_MODULE.get()));
            addExternalCatalysts(registration, "actuallyadditions:crushing",
                    new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock()),
                    new ItemStack(ModItems.ACTUALLY_ADDITIONS_CRUSHING_MODULE.get()));
            addExternalCatalysts(registration, "actuallyadditions:pressing",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.CANOLA_PRESS_MODULE.get()));
            addExternalCatalysts(registration, "actuallyadditions:fermenting",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.FERMENTING_BARREL_MODULE.get()));
        }
        if (ModList.get().isLoaded("ae2ts")) {
            addExternalCatalysts(registration, "ae2ts:transform",
                    new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                    new ItemStack(ModItems.TIME_TRANSFORM_MODULE.get()));
        }
        if (ModList.get().isLoaded("ae2lt")) {
            // ae2lt:lightning_strike & ae2lt:lightning_transform are displayed in Sakura Refluentor's own JEI page
            // without registering catalysts on ae2lt's native JEI pages.
            ItemStack refluentor = new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock());
            addExternalCatalysts(registration, "ae2lt:firmament_conversion",
                    refluentor,
                    new ItemStack(ModItems.FIRMAMENT_CONVERSION_MODULE.get()));
            ItemStack dreamweaver = new ItemStack(SakuraMachineType.SAKURA_DREAMWEAVER.getBlock());
            addExternalCatalysts(registration, "ae2lt:lightning_assembly",
                    dreamweaver, new ItemStack(ModItems.LIGHTNING_ASSEMBLY_MODULE.get()));
            addExternalCatalysts(registration, "ae2lt:lightning_simulation",
                    dreamweaver, new ItemStack(ModItems.LIGHTNING_SIMULATION_MODULE.get()));
            addExternalCatalysts(registration, "ae2lt:overload_processing",
                    dreamweaver, new ItemStack(ModItems.OVERLOAD_PROCESSING_MODULE.get()));
        }
        if (ModList.get().isLoaded("data_energistics")) {
            ItemStack refluentor = new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock());
            ItemStack module = new ItemStack(ModItems.DATA_ENERGISTICS_CONVERSION_MODULE.get());
            // Data Energistics hosts incineration, time_shift & right_click under data_energistics:world_interaction
            addExternalCatalysts(registration, "data_energistics:world_interaction", refluentor, module);
            addExternalCatalysts(registration, "data_energistics:incineration", refluentor, module);
            addExternalCatalysts(registration, "data_energistics:time_shift", refluentor, module);
            addExternalCatalysts(registration, "data_energistics:right_click", refluentor, module);

            ItemStack dreamweaver = new ItemStack(SakuraMachineType.SAKURA_DREAMWEAVER.getBlock());
            addExternalCatalysts(registration, "data_energistics:data_reassembler",
                    dreamweaver, new ItemStack(ModItems.DATA_REASSEMBLER_MODULE.get()));
            addExternalCatalysts(registration, "data_energistics:data_charge_press",
                    dreamweaver, new ItemStack(ModItems.DATA_INTEGRATED_CHARGER_MODULE.get()));
            addExternalCatalysts(registration, "data_energistics:data_charger",
                    dreamweaver, new ItemStack(ModItems.DATA_INTEGRATED_CHARGER_MODULE.get()));
        }
        if (ModList.get().isLoaded("ae2_gvt")) {
            ItemStack dreamweaver = new ItemStack(SakuraMachineType.SAKURA_DREAMWEAVER.getBlock());
            addExternalCatalysts(registration, "ae2_gvt:gravity_processing",
                    dreamweaver, new ItemStack(ModItems.GRAVITY_FACTORY_MODULE.get()));
        }

        // 7 AE2 Addon Mods JEI Catalysts (exact Category IDs from JEI recipe-category-sort-order.ini)
        if (ModList.get().isLoaded("extendedae")) {
            addExternalCatalysts(registration, "extendedae:circuit_cutter",
                    new ItemStack(SakuraMachineType.SAKURA_SYNTHESIZER.getBlock()),
                    new ItemStack(ModItems.CIRCUIT_CUTTER_MODULE.get()));
            addExternalCatalysts(registration, "extendedae:crystal_assembler",
                    new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                    new ItemStack(ModItems.CRYSTAL_ASSEMBLER_MODULE.get()));
        }
        if (ModList.get().isLoaded("extendedae_plus")) {
            addExternalCatalysts(registration, "extendedae_plus:circuit_cutter_plus",
                    new ItemStack(SakuraMachineType.SAKURA_SYNTHESIZER.getBlock()),
                    new ItemStack(ModItems.CIRCUIT_CUTTER_PLUS_MODULE.get()));
            addExternalCatalysts(registration, "extendedae_plus:crystal_assembler_plus",
                    new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                    new ItemStack(ModItems.CRYSTAL_ASSEMBLER_PLUS_MODULE.get()));
        }
        if (ModList.get().isLoaded("advanced_ae")) {
            addExternalCatalysts(registration, "advanced_ae:reaction_chamber",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.REACTION_CHAMBER_MODULE.get()));
        }
        if (ModList.get().isLoaded("neoecoae")) {
            // Small Workstation uses native JEI catalyst; Large Workstation pure recipes are registered directly in Sakura Phasor's JEI category
            addExternalCatalysts(registration, "neoecoae:integrated_working_station",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.ECO_WORKING_STATION_MODULE.get()));
        }
        if (ModList.get().isLoaded("neoecoprototype")) {
            addExternalCatalysts(registration, "neoecoprototype:processor_assembler",
                    new ItemStack(SakuraMachineType.SAKURA_POLYMERIZER.getBlock()),
                    new ItemStack(ModItems.ECOP_PROCESSOR_ASSEMBLER_MODULE.get()));
            addExternalCatalysts(registration, "neoecoprototype:ec9_processor_assembler",
                    new ItemStack(SakuraMachineType.SAKURA_POLYMERIZER.getBlock()),
                    new ItemStack(ModItems.ECOP_PROCESSOR_ASSEMBLER_MODULE.get()));
            addExternalCatalysts(registration, "neoecoprototype:dissociation",
                    new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock()),
                    new ItemStack(ModItems.METEORITE_DISSOCIATOR_MODULE.get()));
        }
        if (ModList.get().isLoaded("ae2cs")) {
            addExternalCatalysts(registration, "ae2cs:circuit_etcher",
                    new ItemStack(SakuraMachineType.SAKURA_POLYMERIZER.getBlock()),
                    new ItemStack(ModItems.CIRCUIT_ETCHER_MODULE.get()));
            addExternalCatalysts(registration, "ae2cs:crystal_aggregator",
                    new ItemStack(SakuraMachineType.SAKURA_POLYMERIZER.getBlock()),
                    new ItemStack(ModItems.CRYSTAL_AGGREGATOR_MODULE.get()));
            addExternalCatalysts(registration, "ae2cs:crystal_infuser",
                    new ItemStack(SakuraMachineType.SAKURA_REFLUENTOR.getBlock()),
                    new ItemStack(ModItems.CRYSTAL_INFUSER_MODULE.get()));
            addExternalCatalysts(registration, "ae2cs:crystal_pulverizer",
                    new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock()),
                    new ItemStack(ModItems.CRYSTAL_PULVERIZER_MODULE.get()));
            addExternalCatalysts(registration, "ae2cs:entropy_variation_reaction_chamber",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.ENTROPY_REACTION_CHAMBER_MODULE.get()));
            addExternalCatalysts(registration, "ae2cs:pulse_centrifuge",
                    new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock()),
                    new ItemStack(ModItems.PULSE_CENTRIFUGE_MODULE.get()));
        }
        if (ModList.get().isLoaded("appgen")) {
            addExternalCatalysts(registration, "appgen:genesis_synthesizer",
                    new ItemStack(SakuraMachineType.SAKURA_PHASOR.getBlock()),
                    new ItemStack(ModItems.GENESIS_SYNTHESIZER_MODULE.get()));
        }
        // Task 3: Create JEI Catalysts
        if (ModList.get().isLoaded("create")) {
            ItemStack synth = new ItemStack(SakuraMachineType.SAKURA_SYNTHESIZER.getBlock());
            ItemStack dream = new ItemStack(SakuraMachineType.SAKURA_DREAMWEAVER.getBlock());
            ItemStack disint = new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock());
            ItemStack poly = new ItemStack(SakuraMachineType.SAKURA_POLYMERIZER.getBlock());
            ItemStack bottle = new ItemStack(SakuraMachineType.SAKURA_BOTTLING_STATION.getBlock());
            ItemStack vacuum = new ItemStack(SakuraMachineType.SAKURA_VACUUM_STATION.getBlock());
            ItemStack fusion = new ItemStack(SakuraMachineType.SAKURA_FUSION_CORE.getBlock());

            addExternalCatalysts(registration, "create:pressing", synth, new ItemStack(ModItems.PLATE_MOLD.get()));
            addExternalCatalysts(registration, "create:sandpaper_polishing", synth, new ItemStack(ModItems.CREATE_POLISHING_MODULE.get()));
            addExternalCatalysts(registration, "create:mixing", dream,
                    new ItemStack(ModItems.CREATE_MIXING_MODULE.get()),
                    new ItemStack(ModItems.CREATE_MIXING_HEATED_MODULE.get()),
                    new ItemStack(ModItems.CREATE_MIXING_SUPERHEATED_MODULE.get()));
            addExternalCatalysts(registration, "create:milling", disint, new ItemStack(ModItems.CREATE_MILLING_MODULE.get()));
            addExternalCatalysts(registration, "create:crushing", disint, new ItemStack(ModItems.CREATE_CRUSHING_MODULE.get()));
            addExternalCatalysts(registration, "create:fan_washing", disint, new ItemStack(ModItems.CREATE_SPLASHING_MODULE.get()));
            addExternalCatalysts(registration, "create:fan_haunting", disint, new ItemStack(ModItems.CREATE_HAUNTING_MODULE.get()));
            addExternalCatalysts(registration, "create:spout_filling", bottle);
            addExternalCatalysts(registration, "create:filling", bottle);
            addExternalCatalysts(registration, "create:draining", vacuum);
            addExternalCatalysts(registration, "create:emptying", vacuum);
            addExternalCatalysts(registration, "create:deploying", poly, new ItemStack(ModItems.ALLOYING_MODULE_2X.get()));
            addExternalCatalysts(registration, "create:item_application", poly, new ItemStack(ModItems.ALLOYING_MODULE_2X.get()));
            addExternalCatalysts(registration, "create:mechanical_crafting", fusion, new ItemStack(ModItems.CREATE_MECHANICAL_CRAFTING_MODULE.get()));
        }
        // Task 4 & 5: Extended Crafting, Re-Avaritia, Farmer's Delight, Avaritia Delight Catalysts
        if (ModList.get().isLoaded("extendedcrafting")) {
            ItemStack fusion = new ItemStack(SakuraMachineType.SAKURA_FUSION_CORE.getBlock());
            ItemStack collapsor = new ItemStack(SakuraMachineType.SAKURA_COLLAPSOR.getBlock());
            addExternalCatalysts(registration, "extendedcrafting:basic_crafting", fusion, new ItemStack(ModItems.EC_BASIC_TABLE_MODULE.get()));
            addExternalCatalysts(registration, "extendedcrafting:advanced_crafting", fusion, new ItemStack(ModItems.EC_ADVANCED_TABLE_MODULE.get()));
            addExternalCatalysts(registration, "extendedcrafting:elite_crafting", fusion, new ItemStack(ModItems.EC_ELITE_TABLE_MODULE.get()));
            addExternalCatalysts(registration, "extendedcrafting:ultimate_crafting", fusion, new ItemStack(ModItems.EC_ULTIMATE_TABLE_MODULE.get()));
            addExternalCatalysts(registration, "extendedcrafting:combination", fusion, new ItemStack(ModItems.EC_COMBINATION_MODULE.get()));
            addExternalCatalysts(registration, "extendedcrafting:ender_crafting", fusion, new ItemStack(ModItems.EC_ENDER_CRAFTING_MODULE.get()));
            addExternalCatalysts(registration, "extendedcrafting:flux_crafting", fusion, new ItemStack(ModItems.EC_FLUX_CRAFTING_MODULE.get()));
            addExternalCatalysts(registration, "extendedcrafting:compressor", collapsor, new ItemStack(ModItems.EC_COMPRESSOR_MODULE.get()));
        }
        if (ModList.get().isLoaded("avaritia")) {
            ItemStack fusion = new ItemStack(SakuraMachineType.SAKURA_FUSION_CORE.getBlock());
            ItemStack collapsor = new ItemStack(SakuraMachineType.SAKURA_COLLAPSOR.getBlock());
            addExternalCatalysts(registration, "avaritia:sculk_crafting", fusion, new ItemStack(ModItems.AVARITIA_SCULK_TABLE_MODULE.get()));
            addExternalCatalysts(registration, "avaritia:nether_crafting", fusion, new ItemStack(ModItems.AVARITIA_NETHER_TABLE_MODULE.get()));
            addExternalCatalysts(registration, "avaritia:end_crafting", fusion, new ItemStack(ModItems.AVARITIA_END_TABLE_MODULE.get()));
            addExternalCatalysts(registration, "avaritia:extreme_crafting", fusion, new ItemStack(ModItems.AVARITIA_EXTREME_TABLE_MODULE.get()));
            addExternalCatalysts(registration, "avaritia:extreme_smithing", fusion, new ItemStack(ModItems.AVARITIA_SMITHING_MODULE.get()));
            addExternalCatalysts(registration, "avaritia:compressor", collapsor, new ItemStack(ModItems.AVARITIA_COMPRESSOR_MODULE.get()));
        }
        if (ModList.get().isLoaded("farmersdelight")) {
            addExternalCatalysts(registration, "farmersdelight:cooking",
                    new ItemStack(SakuraMachineType.SAKURA_FUSION_CORE.getBlock()),
                    new ItemStack(ModItems.FD_COOKING_MODULE.get()));
            addExternalCatalysts(registration, "farmersdelight:cutting",
                    new ItemStack(SakuraMachineType.SAKURA_DISINTEGRATOR.getBlock()),
                    new ItemStack(ModItems.FD_CUTTING_MODULE.get()));
        }
        if (ModList.get().isLoaded("avaritia_delight")) {
            addExternalCatalysts(registration, "avaritia_delight:extreme_cooking",
                    new ItemStack(SakuraMachineType.SAKURA_FUSION_CORE.getBlock()),
                    new ItemStack(ModItems.AVARITIA_COOKING_MODULE.get()));
            addExternalCatalysts(registration, "avaritia_delight:extreme_stove",
                    new ItemStack(SakuraMachineType.SAKURA_CALCINER.getBlock()),
                    new ItemStack(ModItems.AVARITIA_STOVE_MODULE.get()));
        }
    }

    private static void addExternalCatalysts(IRecipeCatalystRegistration reg, String recipeTypeId, ItemStack... catalysts) {
        reg.getJeiHelpers().getRecipeType(ResourceLocation.parse(recipeTypeId)).ifPresent(type -> {
            for (ItemStack stack : catalysts) {
                if (stack != null && !stack.isEmpty()) {
                    reg.addRecipeCatalyst(stack, type);
                }
            }
        });
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        List<FluidStack> modFluids = new ArrayList<>();
        for (ModFluids.FluidEntry entry : ModFluids.ALL_FLUIDS) {
            modFluids.add(new FluidStack(entry.source().get(), 1000));
        }
        if (!modFluids.isEmpty()) {
            jeiRuntime.getIngredientManager().addIngredientsAtRuntime(NeoForgeTypes.FLUID_STACK, modFluids);
        }

        // Hide cross-mod compat modules & machines whose required addon mod is not installed
        List<ItemStack> hiddenCompatModules = new ArrayList<>();
        for (var deferredItem : ModItems.ALL_ITEMS) {
            Item item = deferredItem.get();
            if (!ModItems.isCompatModuleAvailable(item)) {
                hiddenCompatModules.add(new ItemStack(item));
            }
        }
        for (var deferredBlock : ModBlocks.ALL_BLOCKS) {
            Item blockItem = deferredBlock.asItem();
            if (!ModItems.isCompatModuleAvailable(blockItem)) {
                hiddenCompatModules.add(new ItemStack(blockItem));
            }
        }
        if (!hiddenCompatModules.isEmpty()) {
            jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hiddenCompatModules);
        }
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(SakuraMachineScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(SakuraMachineScreen screen) {
                SakuraMachineType type = screen.getMenu().getMachineType();
                List<Rect2i> areas = new ArrayList<>();
                areas.add(new Rect2i(
                        screen.getGuiLeft() + type.getGuiWidth(),
                        screen.getGuiTop(),
                        SakuraMachineType.UPGRADE_PANEL_WIDTH,
                        SakuraMachineType.UPGRADE_PANEL_HEIGHT
                ));
                areas.add(new Rect2i(
                        screen.getGuiLeft() - SakuraMachineScreen.LEFT_WING_W,
                        screen.getGuiTop(),
                        SakuraMachineScreen.LEFT_WING_W,
                        SakuraMachineScreen.LEFT_WING_H
                ));
                if (screen.isIoConfigOpen()) {
                    areas.add(new Rect2i(
                            screen.getGuiLeft() - SakuraMachineScreen.IO_PANEL_W,
                            screen.getGuiTop() + screen.getIoPanelOffsetY(),
                            SakuraMachineScreen.IO_PANEL_W,
                            SakuraMachineScreen.IO_PANEL_H
                    ));
                }
                return areas;
            }

            @Override
            public Collection<IGuiClickableArea> getGuiClickableAreas(SakuraMachineScreen screen, double guiMouseX, double guiMouseY) {
                SakuraMachineType type = screen.getMenu().getMachineType();
                if (type == SakuraMachineType.OMNI_GALVANIZER || type == SakuraMachineType.SAKURA_GENERATOR) {
                    return List.of();
                }
                Rect2i area = new Rect2i(type.getProgressX(), type.getProgressY(), 18, 18);
                return List.of(new IGuiClickableArea() {
                    @Override
                    public Rect2i getArea() {
                        return area;
                    }

                    @Override
                    public void getTooltip(ITooltipBuilder tooltip) {
                        int max = screen.getMenu().getMaxProgress();
                        int prog = screen.getMenu().getProgress();
                        if (max > 0 && prog > 0) {
                            int pct = Math.min(100, (prog * 100) / max);
                            tooltip.add(Component.translatable("gui.sakuramemorial.jade.progress", pct + "%"));
                        }
                        tooltip.add(Component.translatable("gui.sakuramemorial.show_recipes"));
                    }

                    @Override
                    public void onClick(IFocusFactory focusFactory, IRecipesGui recipesGui) {
                        if (type == SakuraMachineType.SAKURA_CALCINER) {
                            List<RecipeType<?>> calcinerTypes = new ArrayList<>();
                            calcinerTypes.add(RecipeTypes.SMELTING);
                            calcinerTypes.add(RecipeTypes.BLASTING);
                            calcinerTypes.add(RecipeTypes.SMOKING);
                            calcinerTypes.add(RecipeTypes.CAMPFIRE_COOKING);
                            RecipeType<SakuraJeiRecipe> ownCalciner = RECIPE_TYPES.get(SakuraMachineType.SAKURA_CALCINER);
                            if (ownCalciner != null) {
                                calcinerTypes.add(ownCalciner);
                            }
                            recipesGui.showTypes(calcinerTypes);
                        } else {
                            RecipeType<SakuraJeiRecipe> recipeType = RECIPE_TYPES.get(type);
                            if (recipeType != null) {
                                recipesGui.showTypes(List.of(recipeType));
                            }
                        }
                    }
                });
            }
        });

        registration.addGuiContainerHandler(com.loliprincessnina.sakuramemorial.client.screen.SakuraMemorialDriveScreen.class, new IGuiContainerHandler<>() {
            @Override
            public List<Rect2i> getGuiExtraAreas(com.loliprincessnina.sakuramemorial.client.screen.SakuraMemorialDriveScreen screen) {
                List<Rect2i> areas = new ArrayList<>();
                areas.add(new Rect2i(
                        screen.getGuiLeft() - SakuraMachineScreen.LEFT_WING_W,
                        screen.getGuiTop(),
                        SakuraMachineScreen.LEFT_WING_W,
                        SakuraMachineScreen.LEFT_WING_H
                ));
                if (screen.isPriorityPanelOpen()) {
                    areas.add(new Rect2i(
                            screen.getGuiLeft() - com.loliprincessnina.sakuramemorial.client.screen.SakuraMemorialDriveScreen.PRIORITY_PANEL_W,
                            screen.getGuiTop() + screen.getPriorityPanelOffsetY(),
                            com.loliprincessnina.sakuramemorial.client.screen.SakuraMemorialDriveScreen.PRIORITY_PANEL_W,
                            com.loliprincessnina.sakuramemorial.client.screen.SakuraMemorialDriveScreen.PRIORITY_PANEL_H
                    ));
                }
                return areas;
            }
        });
    }
}
