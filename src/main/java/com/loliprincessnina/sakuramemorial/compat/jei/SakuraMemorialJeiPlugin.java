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
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import com.loliprincessnina.sakuramemorial.recipe.CrystalGrowthRegistry;
import com.loliprincessnina.sakuramemorial.recipe.ModRecipes;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMachineRecipe;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMixerRecipeHelper;
import com.loliprincessnina.sakuramemorial.recipe.VanillaPackingRecipeHelper;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.handlers.IGhostIngredientHandler;
import mezz.jei.api.gui.handlers.IGuiClickableArea;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusFactory;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IModIngredientRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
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
 * - All processing machines use dedicated Sakura Memorial JEI categories that clearly display the
 *   required Function Slot module/mold/press, without polluting vanilla or other mods' JEI categories.
 * - Sakura Calciner: vanilla Smelting, Blasting, Smoking, and Campfire Cooking catalysts removed.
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
            if (machineType == SakuraMachineType.SAKURA_GALVANIZER
                    || machineType == SakuraMachineType.SAKURA_GENERATOR
                    || machineType == SakuraMachineType.SAKURA_HARMONIZER
                    || machineType == SakuraMachineType.SAKURA_STARBREAKER) {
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
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ModItems.FILLED_MODULE.get(), new ISubtypeInterpreter<ItemStack>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                ResourceLocation group = ModuleRecipeGroups.getRecipeGroup(stack);
                return group != null ? group.toString() : "unset";
            }

            @Override
            @Deprecated
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                ResourceLocation group = ModuleRecipeGroups.getRecipeGroup(stack);
                return group != null ? group.toString() : "unset";
            }
        });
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
        registration.register(
                SakuraMemorialKeyJeiIngredients.EXTERNAL_TYPE,
                List.of(),
                SakuraMemorialKeyJeiIngredients.EXTERNAL_HELPER,
                SakuraMemorialKeyJeiIngredients.EXTERNAL_RENDERER,
                SakuraMemorialKeyJeiIngredients.EXTERNAL_CODEC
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
        com.loliprincessnina.sakuramemorial.recipe.PlantCultivationRegistry.invalidateCache();
        com.loliprincessnina.sakuramemorial.recipe.SakuraEmporiumRegistry.invalidateCache();
        Map<SakuraMachineType, List<SakuraJeiRecipe>> byMachine = new EnumMap<>(SakuraMachineType.class);
        for (SakuraMachineType type : RECIPE_TYPES.keySet()) {
            byMachine.put(type, new ArrayList<>());
        }

        // 1. Custom SakuraMachineRecipes (sorted deterministically with Memorial Riuri Armor right after Cosmilite Omni-Tool)
        List<RecipeHolder<SakuraMachineRecipe>> customHolders = new ArrayList<>(
                level.getRecipeManager().getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get()));
        customHolders.sort(java.util.Comparator
                .comparingInt((RecipeHolder<SakuraMachineRecipe> h) -> getCustomJeiOrderPriority(h.id()))
                .thenComparing(h -> h.id().toString()));
        for (RecipeHolder<SakuraMachineRecipe> holder : customHolders) {
            SakuraMachineRecipe recipe = holder.value();
            List<SakuraJeiRecipe> list = byMachine.get(recipe.machine());
            if (list != null) {
                list.add(SakuraJeiRecipe.fromMachineRecipe(holder));
            }
        }

        // 1b. Sakura Calciner: vanilla Smelting, Blasting, Smoking & Campfire Cooking module recipes
        collectVanillaCalcinerJeiRecipes(level, byMachine.get(SakuraMachineType.SAKURA_CALCINER));

        // 2. Sakura Collapsor: 3 strict fixed recipes
        addCollapsorJeiRecipes(byMachine.get(SakuraMachineType.SAKURA_COLLAPSOR));

        // 3. Sakura Germinator: unified crystal growth catalog + dynamic plant cultivation catalog
        byMachine.get(SakuraMachineType.SAKURA_GERMINATOR).addAll(CrystalGrowthRegistry.collectJeiRecipes());
        byMachine.get(SakuraMachineType.SAKURA_GERMINATOR).addAll(
                com.loliprincessnina.sakuramemorial.recipe.PlantCultivationRegistry.collectJeiRecipes());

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
        // Universal Tag-driven Wire Mold recipes (c:wires/<mat> from c:ingots/<mat>)
        synthesizerRecipes.addAll(
                com.loliprincessnina.sakuramemorial.recipe.WireMoldRecipeHelper.collectJeiRecipes(synthesizerRecipes));

        // AllTheOres molten fluid casting & solid/raw-ore melting recipes for Sakura Phasor
        byMachine.get(SakuraMachineType.SAKURA_PHASOR)
                .addAll(SoftModRecipeBridge.collectAllTheOresPhasorJeiRecipes());
        // ECO Large Integrated Working Station recipes for Sakura Dreamweaver
        byMachine.get(SakuraMachineType.SAKURA_DREAMWEAVER)
                .addAll(SoftModRecipeBridge.collectEcoLargeWorkingStationJeiRecipes(level));
        // Heavy Water Module: 1,000 mB Water -> 1,000 mB Mekanism Heavy Water (dedicated Phasor JEI page)
        if (ModList.get().isLoaded("mekanism")) {
            net.minecraft.world.level.material.Fluid heavyWater =
                    BuiltInRegistries.FLUID.get(ResourceLocation.parse("mekanism:heavy_water"));
            if (heavyWater != Fluids.EMPTY) {
                byMachine.get(SakuraMachineType.SAKURA_PHASOR).add(new SakuraJeiRecipe(
                        SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID,
                        ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.MEK_HEAVY_WATER), Optional.empty(),
                        List.of(),
                        Optional.of(SizedFluidIngredient.of(Fluids.WATER, 1000)),
                        List.of(),
                        Optional.of(new FluidStack(heavyWater, 1000)),
                        com.loliprincessnina.sakuramemorial.compat.mekanism.MekanismRecipeCompat
                                .computeMachineEnergyAe("electricPump", 100L, 200),
                        20, null, null
                ));
            }
        }

        byMachine.get(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .addAll(Ae2RecipeCompat.collectInscriberCrushingJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_POLYMERIZER)
                .addAll(Ae2RecipeCompat.collectInscriberProcessorJeiRecipes(level));

        // 5. Sakura Refluentor + unified cross-mod JEI recipes (merged directly into Sakura Memorial machine pages)
        List<SakuraJeiRecipe> refluentorRecipes = byMachine.get(SakuraMachineType.SAKURA_REFLUENTOR);
        refluentorRecipes.addAll(Ae2RecipeCompat.collectChargerJeiRecipes(level));
        refluentorRecipes.addAll(Ae2RecipeCompat.collectTransformJeiRecipes(level));
        refluentorRecipes.addAll(SoftModRecipeBridge.collectAe2GvtJeiRecipes());
        refluentorRecipes.addAll(SoftModRecipeBridge.collectAe2LtJeiRecipes(level));
        refluentorRecipes.addAll(SoftModRecipeBridge.collectDataEnergisticsConversionJeiRecipes(level));
        refluentorRecipes.addAll(SoftModRecipeBridge.collectExtendedAeCrystalFixerJeiRecipes(level));
        refluentorRecipes.addAll(SoftModRecipeBridge.collectPowahJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_DREAMWEAVER)
                .addAll(SoftModRecipeBridge.collectEnderIoSlicingAndSoulBindingJeiRecipes(level));

        byMachine.get(SakuraMachineType.SAKURA_DISINTEGRATOR)
                .addAll(SoftModRecipeBridge.collectEnderIoSagMillJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_POLYMERIZER)
                .addAll(SoftModRecipeBridge.collectEnderIoAlloyJeiRecipes(level));
        for (SakuraJeiRecipe aaRecipe : SoftModRecipeBridge.collectActuallyAdditionsJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(aaRecipe.machine());
            if (target != null) {
                target.add(aaRecipe);
            }
        }

        // Cross-mod AE2 addons, Mekanism/Mekmm & ExtendedCrafting / Avaritia / Farmer's Delight / Avaritia Delight
        collectCrossModAddonJeiRecipes(level, byMachine);
        for (SakuraJeiRecipe mekRecipe : com.loliprincessnina.sakuramemorial.compat.mekanism.MekanismRecipeBridge.collectJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(mekRecipe.machine());
            if (target != null) {
                target.add(mekRecipe);
            }
        }
        for (SakuraJeiRecipe t45 : com.loliprincessnina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(t45.machine());
            if (target != null) {
                target.add(t45);
            }
        }
        for (SakuraJeiRecipe ieRecipe : com.loliprincessnina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(ieRecipe.machine());
            if (target != null) {
                target.add(ieRecipe);
            }
        }
        for (SakuraJeiRecipe ifRecipe : com.loliprincessnina.sakuramemorial.compat.external.IndustrialForegoingRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(ifRecipe.machine());
            if (target != null) {
                target.add(ifRecipe);
            }
        }
        for (SakuraJeiRecipe maRecipe : com.loliprincessnina.sakuramemorial.compat.external.MysticalAgricultureRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(maRecipe.machine());
            if (target != null) {
                target.add(maRecipe);
            }
        }
        for (SakuraJeiRecipe oriRecipe : com.loliprincessnina.sakuramemorial.compat.external.OritechRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(oriRecipe.machine());
            if (target != null) {
                target.add(oriRecipe);
            }
        }
        for (SakuraJeiRecipe pncRecipe : com.loliprincessnina.sakuramemorial.compat.external.PneumaticCraftRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(pncRecipe.machine());
            if (target != null) {
                target.add(pncRecipe);
            }
        }
        for (SakuraJeiRecipe erRecipe : com.loliprincessnina.sakuramemorial.compat.external.ExtremeReactorsRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(erRecipe.machine());
            if (target != null) {
                target.add(erRecipe);
            }
        }
        for (SakuraJeiRecipe fluxRecipe : com.loliprincessnina.sakuramemorial.compat.external.FluxDustRecipeCompat.collectAllJeiRecipes()) {
            List<SakuraJeiRecipe> target = byMachine.get(fluxRecipe.machine());
            if (target != null) {
                target.add(fluxRecipe);
            }
        }
        for (SakuraJeiRecipe ncRecipe : com.loliprincessnina.sakuramemorial.compat.external.NuclearCraftRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(ncRecipe.machine());
            if (target != null) {
                target.add(ncRecipe);
            }
        }
        byMachine.get(SakuraMachineType.SAKURA_DISINTEGRATOR).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.OccultismRecipeCompat.collectSingleInputJeiRecipes(
                        level, "occultism:crushing", ModuleRecipeGroups.OCCULTISM_CRUSHING,
                        SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING, 1000.0, 40));
        byMachine.get(SakuraMachineType.SAKURA_DISINTEGRATOR).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.OccultismRecipeCompat.collectSingleInputJeiRecipes(
                        level, "occultism:crystallize", ModuleRecipeGroups.OCCULTISM_CRYSTALLIZE,
                        SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING, 1000.0, 40));
        byMachine.get(SakuraMachineType.SAKURA_DISINTEGRATOR).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.OccultismRecipeCompat.collectSingleInputJeiRecipes(
                        level, "occultism:miner", ModuleRecipeGroups.OCCULTISM_MINER,
                        SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING, 2000.0, 60));
        byMachine.get(SakuraMachineType.SAKURA_REFLUENTOR).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.OccultismRecipeCompat.collectSingleInputJeiRecipes(
                        level, "occultism:spirit_fire", ModuleRecipeGroups.OCCULTISM_SPIRIT_FIRE,
                        SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING, 800.0, 20));
        byMachine.get(SakuraMachineType.SAKURA_FABRICATOR).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.OccultismRecipeCompat.collectRitualJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_DREAMWEAVER).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat.collectHephaestusForgeJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_DREAMWEAVER).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat.collectEssenceConversionJeiRecipes());
        byMachine.get(SakuraMachineType.SAKURA_DREAMWEAVER).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.ArsNouveauRecipeCompat.collectAllJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_CALCINER).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat.collectClibanoJeiRecipes(level));
        for (SakuraJeiRecipe malumRecipe : com.loliprincessnina.sakuramemorial.compat.external.MalumRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(malumRecipe.machine());
            if (target != null) {
                target.add(malumRecipe);
            }
        }
        byMachine.get(SakuraMachineType.SAKURA_PHASOR).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.EvilCraftRecipeCompat.collectBloodInfuserJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_REFLUENTOR).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.EvilCraftRecipeCompat.collectEnvironmentalAccumulatorJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_DISINTEGRATOR).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.ApotheosisRecipeCompat.collectSalvagingJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_DREAMWEAVER).addAll(
                com.loliprincessnina.sakuramemorial.compat.external.ApotheosisRecipeCompat.collectInfusionJeiRecipes(level));
        for (SakuraJeiRecipe pbRecipe : com.loliprincessnina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(pbRecipe.machine());
            if (target != null) {
                target.add(pbRecipe);
            }
        }
        for (SakuraJeiRecipe adAstraRecipe : com.loliprincessnina.sakuramemorial.compat.external.AdAstraRecipeCompat.collectAllJeiRecipes(level)) {
            List<SakuraJeiRecipe> target = byMachine.get(adAstraRecipe.machine());
            if (target != null) {
                target.add(adAstraRecipe);
            }
        }

        // 6. Sakura Mixer: dedicated category (Water Filling + all vanilla/modded PotionBrewing recipes)
        byMachine.get(SakuraMachineType.SAKURA_MIXER)
                .addAll(SakuraMixerRecipeHelper.collectJeiRecipes(level));

        // 6b. Sakura Calciner: dedicated category for EnderIO single-item smelting (plus any custom SakuraMachineRecipe)
        byMachine.get(SakuraMachineType.SAKURA_CALCINER)
                .addAll(SoftModRecipeBridge.collectEnderIoSingleSmeltingJeiRecipes(level));

        // 6c. Sakura Bottling Station & Sakura Vacuum Station & Sakura Tideveil
        byMachine.get(SakuraMachineType.SAKURA_BOTTLING_STATION)
                .addAll(com.loliprincessnina.sakuramemorial.recipe.SakuraBottlingRecipeHelper.collectJeiRecipes());
        byMachine.get(SakuraMachineType.SAKURA_VACUUM_STATION)
                .addAll(com.loliprincessnina.sakuramemorial.recipe.SakuraVacuumRecipeHelper.collectJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_TIDEVEIL)
                .addAll(com.loliprincessnina.sakuramemorial.recipe.SakuraTideveilRegistry.collectJeiRecipes(level));
        byMachine.get(SakuraMachineType.SAKURA_EMPORIUM)
                .addAll(com.loliprincessnina.sakuramemorial.recipe.SakuraEmporiumRegistry.collectJeiRecipes(level));

        // 7. Sakura Fabricator: Draconic Evolution Fusion Crafting (when loaded)
        if (ModList.get().isLoaded(DraconicEvolutionCompat.MOD_ID)) {
            byMachine.get(SakuraMachineType.SAKURA_FABRICATOR)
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
                for (SakuraJeiRecipe createRecipe : com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.collectOtherCreateJeiRecipes(level)) {
                    List<SakuraJeiRecipe> target = byMachine.get(createRecipe.machine());
                    if (target != null) {
                        target.add(createRecipe);
                    }
                }
            }
        }

        for (Map.Entry<SakuraMachineType, RecipeType<SakuraJeiRecipe>> entry : RECIPE_TYPES.entrySet()) {
            registration.addRecipes(entry.getValue(), byMachine.get(entry.getKey()));
        }
    }

    private static int getCustomJeiOrderPriority(ResourceLocation recipeId) {
        String path = recipeId.getPath();
        if (path.endsWith("/cryo_saber")) return 98;
        if (path.endsWith("/aurora_bow")) return 99;
        if (path.endsWith("/cosmilite_omni_tool")) return 100;
        if (path.endsWith("/memorial_riuri_veil")) return 101;
        if (path.endsWith("/memorial_riuri_plume")) return 102;
        if (path.endsWith("/memorial_riuri_silks")) return 103;
        if (path.endsWith("/memorial_riuri_chimes")) return 104;
        return 0;
    }

    private static void collectVanillaCalcinerJeiRecipes(Level level, List<SakuraJeiRecipe> out) {
        if (out == null) {
            return;
        }
        collectVanillaCookingGroup(level, "minecraft:smelting",
                ModuleRecipeGroups.FURNACE, SakuraMachineMode.SMELTING, "calciner_smelting", out);
        collectVanillaCookingGroup(level, "minecraft:blasting",
                ModuleRecipeGroups.BLAST_FURNACE, SakuraMachineMode.BLASTING, "calciner_blasting", out);
        collectVanillaCookingGroup(level, "minecraft:smoking",
                ModuleRecipeGroups.SMOKER, SakuraMachineMode.SMOKING, "calciner_smoking", out);
        collectVanillaCookingGroup(level, "minecraft:campfire_cooking",
                ModuleRecipeGroups.CAMPFIRE, SakuraMachineMode.CAMPFIRE, "calciner_campfire", out);
    }

    private static void collectVanillaCookingGroup(
            Level level,
            String recipeTypeId,
            ResourceLocation moduleGroup,
            SakuraMachineMode mode,
            String idPrefix,
            List<SakuraJeiRecipe> out
    ) {
        Ingredient fn = ModuleRecipeGroups.ingredientOf(moduleGroup);
        for (RecipeHolder<?> holder : com.loliprincessnina.sakuramemorial.recipe.GlobalRecipeSortCache
                .getSortedExternalRecipes(level, recipeTypeId)) {
            if (!(holder.value() instanceof net.minecraft.world.item.crafting.AbstractCookingRecipe recipe)) {
                continue;
            }
            if (recipe.isSpecial() || recipe.getIngredients().isEmpty() || recipe.getIngredients().getFirst().isEmpty()) {
                continue;
            }
            ItemStack result = recipe.getResultItem(level.registryAccess());
            if (result == null || result.isEmpty()) {
                continue;
            }
            int cookTime = Math.max(1, recipe.getCookingTime());
            double energyAe = cookTime
                    * com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity.VANILLA_SMELT_AE_PER_TICK;
            ResourceLocation synthId = ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID,
                    idPrefix + "/" + holder.id().getNamespace() + "_" + holder.id().getPath().replace('/', '_')
            );
            out.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_CALCINER,
                    mode,
                    fn,
                    Optional.empty(),
                    List.of(new SizedIngredient(recipe.getIngredients().getFirst(), 1)),
                    Optional.empty(),
                    List.of(result.copy()),
                    Optional.empty(),
                    energyAe,
                    cookTime,
                    null,
                    null
            ).withRecipeId(synthId));
        }
    }

    private static void addCollapsorJeiRecipes(List<SakuraJeiRecipe> list) {
        Item matterBall = BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:matter_ball"));
        Item singularity = BuiltInRegistries.ITEM.get(ResourceLocation.parse("ae2:singularity"));
        if (matterBall != Items.AIR) {
            list.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE,
                    ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.MATTER_BALL), Optional.empty(),
                    List.of(SizedIngredient.of(Items.COBBLESTONE, VanillaPackingRecipeHelper.COLLAPSOR_ITEM_MATTER_COST)),
                    Optional.empty(),
                    List.of(new ItemStack(matterBall, 1)), Optional.empty(),
                    2000.0, 60, null, null,
                    "jei.sakuramemorial.collapsor.any_item"
            ));
            list.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE,
                    ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.MATTER_BALL), Optional.empty(),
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
                    ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.SINGULARITY), Optional.empty(),
                    List.of(SizedIngredient.of(matterBall, 64)), Optional.empty(),
                    List.of(new ItemStack(singularity, 1)), Optional.empty(),
                    8000.0, 100, null, null
            ));
        }
        if (singularity != Items.AIR && ModList.get().isLoaded("data_energistics")) {
            DataEnergisticsCompat.getSingularityBlock().ifPresent(blockItem -> list.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE,
                    ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.SINGULARITY_BLOCK), Optional.empty(),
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

    private static void collectCrossModAddonJeiRecipes(Level level, Map<SakuraMachineType, List<SakuraJeiRecipe>> byMachine) {
        addAddonJei(level, byMachine, "ae2ts", List.of("ae2ts:transform"), SakuraMachineType.SAKURA_REFLUENTOR, ModuleRecipeGroups.AE2TS_TRANSFORM);
        addAddonJei(level, byMachine, "ae2lt", List.of("ae2lt:firmament_conversion"), SakuraMachineType.SAKURA_REFLUENTOR, ModuleRecipeGroups.AE2LT_FIRMAMENT_CONVERSION);
        addAddonJei(level, byMachine, "ae2lt", List.of("ae2lt:lightning_assembly"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.AE2LT_LIGHTNING_ASSEMBLY);
        addAddonJei(level, byMachine, "ae2lt", List.of("ae2lt:lightning_simulation"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.AE2LT_LIGHTNING_SIMULATION);
        addAddonJei(level, byMachine, "ae2lt", List.of("ae2lt:overload_processing"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.AE2LT_OVERLOAD_PROCESSING);
        addAddonJei(level, byMachine, "data_energistics", List.of("data_energistics:data_reassembler"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.DATA_REASSEMBLER);
        addAddonJei(level, byMachine, "data_energistics", List.of("data_energistics:data_charge_press", "data_energistics:data_integrated_charger", "data_energistics:data_charger"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.DATA_INTEGRATED_CHARGER);
        addAddonJei(level, byMachine, "ae2_gvt", List.of("ae2_gvt:gravity_processing"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.AE2_GVT_GRAVITY_FACTORY);
        addAddonJei(level, byMachine, "extendedae", List.of("extendedae:circuit_cutter"), SakuraMachineType.SAKURA_SYNTHESIZER, ModuleRecipeGroups.CIRCUIT_CUTTER);
        addAddonJei(level, byMachine, "extendedae", List.of("extendedae:crystal_assembler"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.CRYSTAL_ASSEMBLER);
        addAddonJei(level, byMachine, "extendedae_plus", List.of("extendedae_plus:super_circuit_cutter", "extendedae_plus:circuit_cutter_plus"), SakuraMachineType.SAKURA_SYNTHESIZER, ModuleRecipeGroups.CIRCUIT_CUTTER_PLUS);
        addAddonJei(level, byMachine, "extendedae_plus", List.of("extendedae_plus:super_crystal_assembler", "extendedae_plus:crystal_assembler_plus"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.CRYSTAL_ASSEMBLER_PLUS);
        addAddonJei(level, byMachine, "advanced_ae", List.of("advanced_ae:reaction", "advanced_ae:reaction_chamber"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.ADVANCED_AE_REACTION);
        addAddonJei(level, byMachine, "neoecoae", List.of("neoecoae:integrated_working_station"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.ECO_WORKING_STATION);
        addAddonJei(level, byMachine, "neoecoprototype", List.of("neoecoprototype:processor_assembler", "neoecoprototype:ec9_processor_assembler"), SakuraMachineType.SAKURA_POLYMERIZER, ModuleRecipeGroups.ECOP_PROCESSOR_ASSEMBLER);
        addAddonJei(level, byMachine, "neoecoprototype", List.of("neoecoprototype:dissociation"), SakuraMachineType.SAKURA_DISINTEGRATOR, ModuleRecipeGroups.METEORITE_DISSOCIATOR);
        addAddonJei(level, byMachine, "ae2cs", List.of("ae2cs:circuit_etcher_recipe", "ae2cs:circuit_etcher"), SakuraMachineType.SAKURA_POLYMERIZER, ModuleRecipeGroups.CIRCUIT_ETCHER);
        addAddonJei(level, byMachine, "ae2cs", List.of("ae2cs:crystal_aggregator_recipe", "ae2cs:crystal_aggregator"), SakuraMachineType.SAKURA_POLYMERIZER, ModuleRecipeGroups.CRYSTAL_AGGREGATOR);
        addAddonJei(level, byMachine, "ae2cs", List.of("ae2cs:crystal_infuser_recipe", "ae2cs:crystal_infuser"), SakuraMachineType.SAKURA_DISINTEGRATOR, ModuleRecipeGroups.CRYSTAL_INFUSER);
        addAddonJei(level, byMachine, "ae2cs", List.of("ae2cs:crystal_pulverizer_recipe", "ae2cs:crystal_pulverizer"), SakuraMachineType.SAKURA_DISINTEGRATOR, ModuleRecipeGroups.CRYSTAL_PULVERIZER);
        addAddonJei(level, byMachine, "ae2cs", List.of("ae2:entropy", "ae2cs:entropy_variation_reaction_chamber"), SakuraMachineType.SAKURA_PHASOR, ModuleRecipeGroups.ENTROPY_REACTION_CHAMBER);
        addAddonJei(level, byMachine, "ae2cs", List.of("ae2cs:pulse_centrifuge_recipe", "ae2cs:pulse_centrifuge"), SakuraMachineType.SAKURA_DISINTEGRATOR, ModuleRecipeGroups.PULSE_CENTRIFUGE);
        addAddonJei(level, byMachine, "appgen", List.of("appgen:synthesizing"), SakuraMachineType.SAKURA_DREAMWEAVER, ModuleRecipeGroups.GENESIS_SYNTHESIZER);
    }

    private static void addAddonJei(
            Level level,
            Map<SakuraMachineType, List<SakuraJeiRecipe>> byMachine,
            String modId,
            List<String> recipeTypeIds,
            SakuraMachineType machine,
            ResourceLocation moduleGroup
    ) {
        List<SakuraJeiRecipe> target = byMachine.get(machine);
        if (target != null) {
            target.addAll(SoftModRecipeBridge.collectGenericAddonJeiRecipes(level, modId, recipeTypeIds, machine, moduleGroup));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        // Dedicated Sakura Memorial categories: register ONLY each machine (never modules)
        for (Map.Entry<SakuraMachineType, RecipeType<SakuraJeiRecipe>> entry : RECIPE_TYPES.entrySet()) {
            registration.addRecipeCatalyst(new ItemStack(entry.getKey().getBlock()), entry.getValue());
        }
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        // Enforce strict JEI ordering: Blocks -> Items -> Fluid Buckets -> Fluids -> AEKey
        List<ItemStack> orderedModItems = new ArrayList<>();
        List<ItemStack> allModItems = new ArrayList<>();
        java.util.Set<Item> bucketItems = new java.util.HashSet<>();
        for (ModFluids.FluidEntry entry : ModFluids.ALL_FLUIDS) {
            bucketItems.add(entry.bucket().get());
        }
        // 1. Blocks (strict registration order)
        for (var deferredBlock : ModBlocks.ALL_BLOCKS) {
            Item blockItem = deferredBlock.asItem();
            if (blockItem != Items.AIR) {
                ItemStack stack = new ItemStack(blockItem);
                allModItems.add(stack);
                if (ModItems.isCompatModuleAvailable(blockItem)) {
                    orderedModItems.add(stack);
                }
            }
        }
        // 2. Non-bucket Items (strict registration order)
        for (var deferredItem : ModItems.ALL_ITEMS) {
            Item item = deferredItem.get();
            if (bucketItems.contains(item)) {
                continue;
            }
            ItemStack stack = new ItemStack(item);
            allModItems.add(stack);
            if (ModItems.isCompatModuleAvailable(item)) {
                orderedModItems.add(stack);
            }
        }
        // 3. Fluid Buckets (strict registration order)
        for (ModFluids.FluidEntry entry : ModFluids.ALL_FLUIDS) {
            ItemStack bucket = new ItemStack(entry.bucket().get());
            allModItems.add(bucket);
            orderedModItems.add(bucket);
        }
        if (!allModItems.isEmpty()) {
            jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, allModItems);
        }
        if (!orderedModItems.isEmpty()) {
            jeiRuntime.getIngredientManager().addIngredientsAtRuntime(VanillaTypes.ITEM_STACK, orderedModItems);
        }

        // Hide mod item variants with custom DataComponents / non-empty NBT (e.g. configured filled_module)
        // from the JEI sidebar while keeping base items visible and preserving Creative Tab & R/U lookups.
        var ingredientManager = jeiRuntime.getIngredientManager();
        List<ItemStack> variantItemsToHide = new ArrayList<>();
        for (ItemStack stack : ingredientManager.getAllIngredients(VanillaTypes.ITEM_STACK)) {
            if (stack.isEmpty()) {
                continue;
            }
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (!SakuraMemorial.MOD_ID.equals(itemId.getNamespace())) {
                continue;
            }
            if (!stack.getComponentsPatch().isEmpty()) {
                variantItemsToHide.add(stack);
            }
        }
        if (!variantItemsToHide.isEmpty()) {
            jeiRuntime.getJeiHelpers().getIngredientVisibility().hideIngredients(
                    VanillaTypes.ITEM_STACK,
                    variantItemsToHide,
                    List.of(UidContext.Ingredient)
            );
        }

        // 4. Fluids (strict registration order)
        List<FluidStack> modFluids = new ArrayList<>();
        for (ModFluids.FluidEntry entry : ModFluids.ALL_FLUIDS) {
            modFluids.add(new FluidStack(entry.source().get(), 1000));
        }
        if (!modFluids.isEmpty()) {
            jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(NeoForgeTypes.FLUID_STACK, modFluids);
            jeiRuntime.getIngredientManager().addIngredientsAtRuntime(NeoForgeTypes.FLUID_STACK, modFluids);
        }

        // 5. AEKeys (strict registration order)
        if (!SakuraMemorialKeyJeiIngredients.INGREDIENTS.isEmpty()) {
            jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(
                    SakuraMemorialKeyJeiIngredients.TYPE, SakuraMemorialKeyJeiIngredients.INGREDIENTS);
            jeiRuntime.getIngredientManager().addIngredientsAtRuntime(
                    SakuraMemorialKeyJeiIngredients.TYPE, SakuraMemorialKeyJeiIngredients.INGREDIENTS);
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
                        screen.getTopLeftWingHeight()
                ));
                if (screen.isIoConfigOpen()) {
                    areas.add(new Rect2i(
                            screen.getGuiLeft() - SakuraMachineScreen.IO_PANEL_W,
                            screen.getGuiTop() + screen.getIoPanelOffsetY(),
                            SakuraMachineScreen.IO_PANEL_W,
                            SakuraMachineScreen.IO_PANEL_H
                    ));
                }
                if (screen.isWhitelistOpen()) {
                    areas.add(new Rect2i(
                            screen.getGuiLeft() - SakuraMachineScreen.WHITELIST_PANEL_W,
                            screen.getGuiTop() + screen.getWhitelistPanelOffsetY(),
                            SakuraMachineScreen.WHITELIST_PANEL_W,
                            SakuraMachineScreen.WHITELIST_PANEL_H
                    ));
                }
                return areas;
            }

            @Override
            public Collection<IGuiClickableArea> getGuiClickableAreas(SakuraMachineScreen screen, double guiMouseX, double guiMouseY) {
                SakuraMachineType type = screen.getMenu().getMachineType();
                if (type == SakuraMachineType.SAKURA_GALVANIZER || type == SakuraMachineType.SAKURA_GENERATOR) {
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
                        RecipeType<SakuraJeiRecipe> recipeType = RECIPE_TYPES.get(type);
                        if (recipeType != null) {
                            recipesGui.showTypes(List.of(recipeType));
                        }
                    }
                });
            }
        });

        registration.addGhostIngredientHandler(SakuraMachineScreen.class, new IGhostIngredientHandler<>() {
            @Override
            public <I> List<Target<I>> getTargetsTyped(SakuraMachineScreen gui, ITypedIngredient<I> ingredient, boolean doStart) {
                if (!gui.isWhitelistOpen()) {
                    return List.of();
                }
                ItemStack resolved = convertJeiIngredientToWhitelistStack(ingredient.getIngredient());
                if (resolved.isEmpty()) {
                    return List.of();
                }
                int count = com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity.WHITELIST_SLOTS;
                List<Target<I>> targets = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    final int slotIdx = i;
                    final Rect2i area = new Rect2i(gui.getWhitelistSlotX(i), gui.getWhitelistSlotY(i), 18, 18);
                    targets.add(new Target<>() {
                        @Override
                        public Rect2i getArea() {
                            return area;
                        }

                        @Override
                        public void accept(I value) {
                            ItemStack stack = convertJeiIngredientToWhitelistStack(value);
                            if (!stack.isEmpty()) {
                                gui.setWhitelistSlotFromClient(slotIdx, stack);
                            }
                        }
                    });
                }
                return targets;
            }

            @Override
            public void onComplete() {
            }
        });

        // Fallback JEI ghost-drop handler for AE2 screens (Import/Export/Storage Bus, Interface, Pattern Terminal, etc.)
        // when ae2jeiintegration is not installed, ensuring SakuraMemorialKey ingredients can always be dragged into AE2 filter slots.
        if (!ModList.get().isLoaded("ae2jeiintegration")) {
            registerFallbackAe2GhostHandler(registration);
        }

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

    @SuppressWarnings("unchecked")
    private static void registerFallbackAe2GhostHandler(IGuiHandlerRegistration registration) {
        Class<appeng.client.gui.AEBaseScreen<?>> screenClass =
                (Class<appeng.client.gui.AEBaseScreen<?>>) (Class<?>) appeng.client.gui.AEBaseScreen.class;
        registration.addGhostIngredientHandler(screenClass, new IGhostIngredientHandler<>() {
            @Override
            public <I> List<Target<I>> getTargetsTyped(
                    appeng.client.gui.AEBaseScreen<?> gui, ITypedIngredient<I> ingredient, boolean doStart
            ) {
                if (!(ingredient.getIngredient() instanceof SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack ks)) {
                    return List.of();
                }
                ItemStack wrapped = GenericStack.wrapInItemStack(ks.key(), Math.max(1L, ks.amount()));
                if (wrapped.isEmpty()) {
                    return List.of();
                }
                List<Target<I>> targets = new ArrayList<>();
                for (net.minecraft.world.inventory.Slot slot : gui.getMenu().slots) {
                    if (slot.isActive() && slot instanceof appeng.menu.slot.FakeSlot fakeSlot
                            && fakeSlot.canSetFilterTo(wrapped)) {
                        Rect2i area = new Rect2i(gui.getGuiLeft() + fakeSlot.x, gui.getGuiTop() + fakeSlot.y, 16, 16);
                        targets.add(new Target<>() {
                            @Override
                            public Rect2i getArea() {
                                return area;
                            }

                            @Override
                            public void accept(I value) {
                                if (value instanceof SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack dropped) {
                                    ItemStack dropWrapped = GenericStack.wrapInItemStack(dropped.key(), Math.max(1L, dropped.amount()));
                                    if (!dropWrapped.isEmpty()) {
                                        fakeSlot.setFilterTo(dropWrapped);
                                    }
                                }
                            }
                        });
                    }
                }
                return targets;
            }

            @Override
            public void onComplete() {
            }
        });
    }

    private static ItemStack convertJeiIngredientToWhitelistStack(Object ingredient) {
        if (ingredient == null) {
            return ItemStack.EMPTY;
        }
        if (ingredient instanceof ItemStack stack) {
            return stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        }
        if (ingredient instanceof FluidStack fluid) {
            if (fluid.isEmpty()) {
                return ItemStack.EMPTY;
            }
            appeng.api.stacks.AEFluidKey fluidKey = appeng.api.stacks.AEFluidKey.of(fluid);
            return fluidKey != null ? GenericStack.wrapInItemStack(fluidKey, 1L) : ItemStack.EMPTY;
        }
        if (ingredient instanceof SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack ks) {
            return GenericStack.wrapInItemStack(ks.key(), 1L);
        }
        if (ingredient instanceof appeng.api.stacks.AEKey aeKey) {
            return GenericStack.wrapInItemStack(aeKey, 1L);
        }
        if (ingredient instanceof GenericStack gs) {
            return GenericStack.wrapInItemStack(gs.what(), 1L);
        }
        // Mekanism ChemicalStack -> MekanismKey (AEKey)
        appeng.api.stacks.AEKey chemKey = com.loliprincessnina.sakuramemorial.compat.mekanism.DreamweaverChemicalBridge.toAeKey(ingredient);
        if (chemKey != null) {
            return GenericStack.wrapInItemStack(chemKey, 1L);
        }
        // Fallback: ae2jeiintegration IngredientConverters (supports any modded AEKey ingredient in JEI)
        if (ModList.get().isLoaded("ae2jeiintegration")) {
            try {
                Class<?> convertersClass = Class.forName("tamaized.ae2jeiintegration.api.integrations.jei.IngredientConverters");
                java.lang.reflect.Method getConverters = convertersClass.getMethod("getConverters");
                Object listObj = getConverters.invoke(null);
                if (listObj instanceof Iterable<?> converters) {
                    for (Object converter : converters) {
                        java.lang.reflect.Method getType = converter.getClass().getMethod("getIngredientType");
                        Object typeObj = getType.invoke(converter);
                        if (typeObj instanceof mezz.jei.api.ingredients.IIngredientType<?> ingType
                                && ingType.getIngredientClass().isInstance(ingredient)) {
                            java.lang.reflect.Method getStack = converter.getClass().getMethod("getStackFromIngredient", Object.class);
                            Object stackObj = getStack.invoke(converter, ingredient);
                            if (stackObj instanceof GenericStack gs) {
                                return GenericStack.wrapInItemStack(gs.what(), 1L);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        return ItemStack.EMPTY;
    }
}
