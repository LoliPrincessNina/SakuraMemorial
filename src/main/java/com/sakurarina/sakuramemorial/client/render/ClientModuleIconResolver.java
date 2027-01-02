package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side resolver for {@code sakuramemorial:filled} module visuals:
 * <ul>
 *     <li>13 mold-like {@code recipe_group}s resolve to dedicated standalone {@link ModelResourceLocation}s
 *         (drawn on the new blank module base, without dynamic machine icon overlays).</li>
 *     <li>All other {@code recipe_group}s resolve to a representative machine/item {@link ItemStack}
 *         for dynamic overlay rendering on top of the blank module base.</li>
 * </ul>
 */
public final class ClientModuleIconResolver {

    private static final Map<ResourceLocation, ModelResourceLocation> MOLD_MODELS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, ModelResourceLocation> MOLD_ALIASES = new HashMap<>();
    private static final Map<ResourceLocation, List<ResourceLocation>> EXPLICIT_ICON_CANDIDATES = new HashMap<>();
    private static final Map<ResourceLocation, ItemStack> ICON_CACHE = new ConcurrentHashMap<>();

    static {
        // 13 mold-like groups -> standalone baked models (exception rendering, no dynamic icon)
        registerMold(ModuleRecipeGroups.NUGGET_MOLD, "nugget_mold", "nugget");
        registerMold(ModuleRecipeGroups.INGOT_MOLD, "ingot_mold", "ingot");
        registerMold(ModuleRecipeGroups.GEM_MOLD, "gem_mold", "gem");
        registerMold(ModuleRecipeGroups.BLOCK_MOLD, "block_mold", "block");
        registerMold(ModuleRecipeGroups.ROD_MOLD, "rod_mold", "rod");
        registerMold(ModuleRecipeGroups.BALL_MOLD, "ball_mold", "ball");
        registerMold(ModuleRecipeGroups.PLATE_MOLD, "plate_mold", "plate");
        registerMold(ModuleRecipeGroups.GEAR_MOLD, "gear_mold", "gear");
        registerMold(ModuleRecipeGroups.UNPACKING_MOLD, "unpacking_mold", "unpacking");
        registerMold(ModuleRecipeGroups.PACKING_MOLD_2X2, "packing_mold_2x2", "packing_2x2");
        registerMold(ModuleRecipeGroups.PACKING_MOLD_3X3, "packing_mold_3x3", "packing_3x3");
        registerMold(ModuleRecipeGroups.WIRE_MOLD, "wire_mold", "wire");
        registerMold(ModuleRecipeGroups.COIN_MOLD, "coin_mold", "coin");

        // ==================== Sakura Phasor ====================
        icon(ModuleRecipeGroups.MELTING, "minecraft:lava_bucket", "sakuramemorial:sakura_phasor");
        icon(ModuleRecipeGroups.SOLIDIFICATION, "minecraft:blue_ice", "sakuramemorial:sakura_phasor");
        icon(ModuleRecipeGroups.VAPORIZATION, "mekanism:rotary_condensentrator");
        icon(ModuleRecipeGroups.CONDENSATION, "mekanism:rotary_condensentrator");
        icon(ModuleRecipeGroups.SUBLIMATION, "mekanism:chemical_oxidizer");
        icon(ModuleRecipeGroups.DEPOSITION, "mekanism:chemical_crystallizer");
        icon(ModuleRecipeGroups.ADVANCED_AE_REACTION, "advanced_ae:reaction_chamber");
        icon(ModuleRecipeGroups.ECO_WORKING_STATION, "neoecoae:integrated_working_station");
        icon(ModuleRecipeGroups.ECO_LARGE_WORKING_STATION, "neoecoae:large_integrated_working_station");
        icon(ModuleRecipeGroups.ENTROPY_REACTION_CHAMBER, "ae2cs:entropy_variation_reaction_chamber");
        icon(ModuleRecipeGroups.GENESIS_SYNTHESIZER, "appgen:genesis_synthesizer");

        icon(ModuleRecipeGroups.MEK_ENRICHING, "mekanism:enrichment_chamber");
        icon(ModuleRecipeGroups.MEK_METALLURGIC_INFUSING, "mekanism:metallurgic_infuser");
        icon(ModuleRecipeGroups.MEK_COMPRESSING, "mekanism:osmium_compressor");
        icon(ModuleRecipeGroups.MEK_PURIFYING, "mekanism:purification_chamber");
        icon(ModuleRecipeGroups.MEK_INJECTING, "mekanism:chemical_injection_chamber");
        icon(ModuleRecipeGroups.MEK_DISSOLUTION, "mekanism:chemical_dissolution_chamber");
        icon(ModuleRecipeGroups.MEK_WASHING, "mekanism:chemical_washer");
        icon(ModuleRecipeGroups.MEK_REACTION, "mekanism:pressurized_reaction_chamber");
        icon(ModuleRecipeGroups.MEK_CENTRIFUGING, "mekanism:isotopic_centrifuge");
        icon(ModuleRecipeGroups.MEK_NUTRITIONAL_LIQUIFIER, "mekanism:nutritional_liquifier");
        icon(ModuleRecipeGroups.MEK_PIGMENT_EXTRACTING, "mekanism:pigment_extractor");
        icon(ModuleRecipeGroups.MEK_PAINTING, "mekanism:painting_machine");
        icon(ModuleRecipeGroups.MEK_ACTIVATING, "mekanism:solar_neutron_activator");
        icon(ModuleRecipeGroups.MEK_NUCLEOSYNTHESIZING, "mekanism:antiprotonic_nucleosynthesizer");
        icon(ModuleRecipeGroups.MEK_EVAPORATING, "mekanism:thermal_evaporation_controller");
        icon(ModuleRecipeGroups.MEK_SPS, "mekanism:sps_casing", "mekanism:supercharged_coil");
        icon(ModuleRecipeGroups.MEK_HEAVY_WATER, "mekanism:electric_pump");
        icon(ModuleRecipeGroups.MEK_CHEMICAL_CONVERSION, "mekanism:basic_chemical_tank", "mekanism:metallurgic_infuser");
        icon(ModuleRecipeGroups.MEK_BOILER, "mekanism:boiler_casing", "mekanism:boiler_valve");
        icon(ModuleRecipeGroups.MEK_EXTRAS_ADVANCED_PUMP, "mekanism_extras:advanced_electric_pump", "mekanism:electric_pump");
        icon(ModuleRecipeGroups.MEK_EXTRAS_NAQUADAH_REACTOR,
                "mekanism_extras:naquadah_reactor_controller",
                "mekanism_extras:naquadah_reactor_casing",
                "mekanism_extras:block_naquadah",
                "mekanism_extras:ingot_naquadah");

        icon(ModuleRecipeGroups.AA_CANOLA_PRESS, "actuallyadditions:canola_press");
        icon(ModuleRecipeGroups.AA_FERMENTING, "actuallyadditions:fermenting_barrel");

        // ==================== Sakura Calciner ====================
        icon(ModuleRecipeGroups.VANILLA_TOOL_RIGHT_CLICK, "minecraft:diamond_axe");
        icon(ModuleRecipeGroups.WAXING, "minecraft:honeycomb");
        icon(ModuleRecipeGroups.FURNACE, "minecraft:furnace");
        icon(ModuleRecipeGroups.BLAST_FURNACE, "minecraft:blast_furnace");
        icon(ModuleRecipeGroups.SMOKER, "minecraft:smoker");
        icon(ModuleRecipeGroups.CAMPFIRE, "minecraft:campfire");
        icon(ModuleRecipeGroups.MEK_SMELTING, "mekanism:energized_smelter");
        icon(ModuleRecipeGroups.ENDERIO_SMELTING, "enderio:alloy_smelter");
        icon(ModuleRecipeGroups.AVARITIA_STOVE, "avaritia_delight:extreme_stove");

        // ==================== Sakura Germinator ====================
        icon(ModuleRecipeGroups.CRYSTAL, "sakuramemorial:sakura_crystal");
        icon(ModuleRecipeGroups.CRYSTAL_DUST, "sakuramemorial:sakura_crystal_dust");
        icon(ModuleRecipeGroups.CRYSTAL_CLUSTER, "sakuramemorial:sakura_crystal_cluster");
        icon(ModuleRecipeGroups.LARGE_CRYSTAL_BUD, "sakuramemorial:large_sakura_crystal_bud");
        icon(ModuleRecipeGroups.MEDIUM_CRYSTAL_BUD, "sakuramemorial:medium_sakura_crystal_bud");
        icon(ModuleRecipeGroups.SMALL_CRYSTAL_BUD, "sakuramemorial:small_sakura_crystal_bud");
        icon(ModuleRecipeGroups.PLANTING, "minecraft:cherry_sapling");

        // ==================== Sakura Collapsor ====================
        icon(ModuleRecipeGroups.MATTER_BALL, "ae2:matter_ball", "ae2:condenser");
        icon(ModuleRecipeGroups.SINGULARITY, "ae2:singularity", "ae2:condenser");
        icon(ModuleRecipeGroups.SINGULARITY_BLOCK, "data_energistics:singularity_block");
        icon(ModuleRecipeGroups.EC_COMPRESSOR, "extendedcrafting:compressor");
        icon(ModuleRecipeGroups.AVARITIA_COMPRESSOR, "avaritia:neutron_compressor");

        // ==================== Sakura Synthesizer ====================
        icon(ModuleRecipeGroups.CIRCUIT_CUTTER, "extendedae:circuit_cutter");
        icon(ModuleRecipeGroups.CIRCUIT_CUTTER_PLUS, "extendedae_plus:circuit_cutter_plus");
        icon(ModuleRecipeGroups.CREATE_POLISHING, "create:sand_paper", "create:red_sand_paper");

        // ==================== Sakura Disintegrator ====================
        icon(ModuleRecipeGroups.AE_CRUSHING, "ae2:inscriber", "ae2:certus_quartz_dust");
        icon(ModuleRecipeGroups.MEK_CRUSHING, "mekanism:crusher");
        icon(ModuleRecipeGroups.ENDERIO_CRUSHING, "enderio:sag_mill", "enderio:alloy_smelter");
        icon(ModuleRecipeGroups.AA_CRUSHING, "actuallyadditions:crusher");
        icon(ModuleRecipeGroups.DECOMPOSITION, "sakuramemorial:sakura_disintegrator");
        icon(ModuleRecipeGroups.METEORITE_DISSOCIATOR, "neoecoprototype:meteorite_dissociator");
        icon(ModuleRecipeGroups.CRYSTAL_PULVERIZER, "ae2cs:crystal_pulverizer");
        icon(ModuleRecipeGroups.PULSE_CENTRIFUGE, "ae2cs:pulse_centrifuge");
        icon(ModuleRecipeGroups.MEK_SAWING, "mekanism:precision_sawmill");
        icon(ModuleRecipeGroups.MEKMM_RECYCLING, "mekmm:recycler");
        icon(ModuleRecipeGroups.CREATE_MILLING, "create:millstone");
        icon(ModuleRecipeGroups.CREATE_CRUSHING, "create:crushing_wheel");
        icon(ModuleRecipeGroups.CREATE_SPLASHING, "create:encased_fan");
        icon(ModuleRecipeGroups.CREATE_HAUNTING, "minecraft:soul_campfire", "create:encased_fan");
        icon(ModuleRecipeGroups.FD_CUTTING, "farmersdelight:cutting_board");

        // ==================== Sakura Polymerizer ====================
        icon(ModuleRecipeGroups.AE_PROCESSOR, "ae2:inscriber");
        icon(ModuleRecipeGroups.ALLOYING_2X, "sakuramemorial:sakura_ingot", "sakuramemorial:sakura_polymerizer");
        icon(ModuleRecipeGroups.ALLOYING_3X, "sakuramemorial:sakura_memorial_alloy", "sakuramemorial:sakura_polymerizer");
        icon(ModuleRecipeGroups.ECOP_PROCESSOR_ASSEMBLER, "neoecoprototype:ec9_processor_assembler");
        icon(ModuleRecipeGroups.MEK_COMBINING, "mekanism:combiner");
        icon(ModuleRecipeGroups.MEKMM_PRESSING, "mekmm:cnc_stamper", "mekmm:ultimate_pressing_factory");
        icon(ModuleRecipeGroups.CIRCUIT_ETCHER, "ae2cs:circuit_etcher");
        icon(ModuleRecipeGroups.CRYSTAL_AGGREGATOR, "ae2cs:crystal_aggregator");
        icon(ModuleRecipeGroups.CREATE_ITEM_APPLICATION, "create:brass_hand", "create:deployer");

        // ==================== Sakura Refluentor ====================
        icon(ModuleRecipeGroups.DYEING, "sakuramemorial:sakura_dye");
        icon(ModuleRecipeGroups.AE_CHARGER, "ae2:charger");
        icon(ModuleRecipeGroups.ENLIGHTENING, "sakuramemorial:enlightened_astral_ingot");
        icon(ModuleRecipeGroups.AA_LASER, "actuallyadditions:atomic_reconstructor");
        icon(ModuleRecipeGroups.AA_EMPOWERER, "actuallyadditions:empowerer");
        icon(ModuleRecipeGroups.POWAH_ENERGIZING, "powah:energizing_orb");
        icon(ModuleRecipeGroups.AE2_GVT_GRAVITY, "ae2_gvt:antigravity_crystal", "ae2_gvt:antigravity_block");
        icon(ModuleRecipeGroups.AE2LT_LIGHTNING, "minecraft:lightning_rod");
        icon(ModuleRecipeGroups.AE2LT_NATURAL_LIGHTNING, "ae2lt:thunderstorm_condensate", "minecraft:lightning_rod");
        icon(ModuleRecipeGroups.AE2LT_FIRMAMENT_CONVERSION, "ae2lt:firmament_conversion_core", "ae2lt:firmament_alloy_ingot");
        icon(ModuleRecipeGroups.DATA_ENERGISTICS_CONVERSION, "data_energistics:data_charger", "data_energistics:data_reassembler");
        icon(ModuleRecipeGroups.EXTENDEDAE_CRYSTAL_FIXER, "extendedae:crystal_fixer");
        icon(ModuleRecipeGroups.CRYSTAL_ASSEMBLER, "extendedae:crystal_assembler");
        icon(ModuleRecipeGroups.CRYSTAL_ASSEMBLER_PLUS, "extendedae_plus:crystal_assembler_plus");
        icon(ModuleRecipeGroups.CRYSTAL_INFUSER, "ae2cs:crystal_infuser");
        icon(ModuleRecipeGroups.ENDERIO_SLICING, "enderio:slice_and_splice", "enderio:alloy_smelter");
        icon(ModuleRecipeGroups.ENDERIO_SOUL_BINDING, "enderio:soul_binder", "enderio:ensouled_chassis");
        icon(ModuleRecipeGroups.AE2TS_TRANSFORM, "ae2ts:anti_entropy_block", "ae2ts:anomalous_essence");

        // ==================== Sakura Fabricator ====================
        icon(ModuleRecipeGroups.DRACONIC_FUSION_BASIC, "draconicevolution:basic_crafting_injector", "draconicevolution:crafting_core");
        icon(ModuleRecipeGroups.DRACONIC_FUSION_WYVERN, "draconicevolution:wyvern_crafting_injector", "draconicevolution:crafting_core");
        icon(ModuleRecipeGroups.DRACONIC_FUSION_DRACONIC, "draconicevolution:awakened_crafting_injector", "draconicevolution:crafting_core");
        icon(ModuleRecipeGroups.DRACONIC_FUSION_CHAOTIC, "draconicevolution:chaotic_crafting_injector", "draconicevolution:crafting_core");
        icon(ModuleRecipeGroups.CREATE_MECHANICAL_CRAFTING, "create:mechanical_crafter");
        icon(ModuleRecipeGroups.EC_BASIC_TABLE, "extendedcrafting:basic_table");
        icon(ModuleRecipeGroups.EC_ADVANCED_TABLE, "extendedcrafting:advanced_table");
        icon(ModuleRecipeGroups.EC_ELITE_TABLE, "extendedcrafting:elite_table");
        icon(ModuleRecipeGroups.EC_ULTIMATE_TABLE, "extendedcrafting:ultimate_table");
        icon(ModuleRecipeGroups.EC_COMBINATION, "extendedcrafting:crafting_core");
        icon(ModuleRecipeGroups.EC_ENDER_CRAFTING, "extendedcrafting:ender_crafter");
        icon(ModuleRecipeGroups.EC_FLUX_CRAFTING, "extendedcrafting:flux_crafter");
        icon(ModuleRecipeGroups.AVARITIA_SCULK_TABLE, "avaritia:sculk_crafting_table");
        icon(ModuleRecipeGroups.AVARITIA_NETHER_TABLE, "avaritia:nether_crafting_table");
        icon(ModuleRecipeGroups.AVARITIA_END_TABLE, "avaritia:end_crafting_table");
        icon(ModuleRecipeGroups.AVARITIA_EXTREME_TABLE, "avaritia:extreme_crafting_table");
        icon(ModuleRecipeGroups.AVARITIA_SMITHING, "avaritia:extreme_smithing_table");
        icon(ModuleRecipeGroups.FD_COOKING, "farmersdelight:cooking_pot");
        icon(ModuleRecipeGroups.AVARITIA_COOKING, "avaritia_delight:extreme_cooking_pot");

        // ==================== Sakura Dreamweaver ====================
        icon(ModuleRecipeGroups.CREATE_COMPACTING, "create:mechanical_press");
        icon(ModuleRecipeGroups.CREATE_COMPACTING_HEATED, "create:blaze_burner", "create:mechanical_press");
        icon(ModuleRecipeGroups.CREATE_COMPACTING_SUPERHEATED, "create:blaze_cake", "create:blaze_burner");
        icon(ModuleRecipeGroups.CREATE_MIXING, "create:mechanical_mixer");
        icon(ModuleRecipeGroups.CREATE_MIXING_HEATED, "create:blaze_burner", "create:mechanical_mixer");
        icon(ModuleRecipeGroups.CREATE_MIXING_SUPERHEATED, "create:blaze_cake", "create:mechanical_mixer");
        icon(ModuleRecipeGroups.CREATE_SEQUENCED_ASSEMBLY, "create:deployer", "create:precision_mechanism");
        icon(ModuleRecipeGroups.MEK_CHEMICAL_INFUSING, "mekanism:chemical_infuser");
        icon(ModuleRecipeGroups.MEK_SEPARATING, "mekanism:electrolytic_separator");
        icon(ModuleRecipeGroups.MEK_PIGMENT_MIXING, "mekanism:pigment_mixer");
        icon(ModuleRecipeGroups.AE2LT_LIGHTNING_ASSEMBLY, "ae2lt:lightning_assembly_chamber", "ae2lt:electro_chime_crystal");
        icon(ModuleRecipeGroups.AE2LT_LIGHTNING_SIMULATION, "ae2lt:lightning_simulation_room", "ae2lt:electro_chime_crystal");
        icon(ModuleRecipeGroups.AE2LT_OVERLOAD_PROCESSING, "ae2lt:overload_processing_factory", "ae2lt:crystal_catalyzer");
        icon(ModuleRecipeGroups.DATA_REASSEMBLER, "data_energistics:data_reassembler");
        icon(ModuleRecipeGroups.DATA_INTEGRATED_CHARGER, "data_energistics:data_charger", "data_energistics:data_integrated_charger");
        icon(ModuleRecipeGroups.AE2_GVT_GRAVITY_FACTORY, "ae2_gvt:gravity_processing_factory", "ae2_gvt:antigravity_block", "ae2_gvt:antigravity_crystal");

        // ==================== Immersive Engineering ====================
        icon(ModuleRecipeGroups.IE_CRUSHER, "immersiveengineering:crusher");
        icon(ModuleRecipeGroups.IE_SAWMILL, "immersiveengineering:sawmill");
        icon(ModuleRecipeGroups.IE_METAL_PRESS, "immersiveengineering:metal_press");
        icon(ModuleRecipeGroups.IE_ALLOY, "immersiveengineering:alloybrick", "immersiveengineering:alloy_smelter");
        icon(ModuleRecipeGroups.IE_BLAST_FURNACE, "immersiveengineering:blastbrick", "immersiveengineering:blast_furnace");
        icon(ModuleRecipeGroups.IE_COKE_OVEN, "immersiveengineering:cokebrick", "immersiveengineering:coke_oven");
        icon(ModuleRecipeGroups.IE_SQUEEZER, "immersiveengineering:squeezer");
        icon(ModuleRecipeGroups.IE_FERMENTER, "immersiveengineering:fermenter");
        icon(ModuleRecipeGroups.IE_BOTTLING_MACHINE, "immersiveengineering:bottling_machine");
        icon(ModuleRecipeGroups.IE_ARC_FURNACE, "immersiveengineering:arc_furnace");
        icon(ModuleRecipeGroups.IE_MIXER, "immersiveengineering:mixer");
        icon(ModuleRecipeGroups.IE_REFINERY, "immersiveengineering:refinery");
        icon(ModuleRecipeGroups.IE_BLUEPRINT, "immersiveengineering:blueprint");
        icon(ModuleRecipeGroups.IE_CLOCHE, "immersiveengineering:cloche");

        // ==================== Industrial Foregoing & Extra ====================
        icon(ModuleRecipeGroups.IF_CRUSHER, "industrialforegoing:mob_crusher");
        icon(ModuleRecipeGroups.IF_FLUID_EXTRACTOR, "industrialforegoing:fluid_extractor");
        icon(ModuleRecipeGroups.IF_DISSOLUTION_CHAMBER, "industrialforegoing:dissolution_chamber");
        icon(ModuleRecipeGroups.IFE_INFUSER, "industrialforegoingextra:infuser");
        icon(ModuleRecipeGroups.IFE_ARCANE_DRAGON_EGG_FORGING, "industrialforegoingextra:arcane_dragon_egg_forging");

        // ==================== Mystical Agriculture & Agradditions ====================
        icon(ModuleRecipeGroups.MA_INFUSION, "mysticalagriculture:infusion_altar");
        icon(ModuleRecipeGroups.MA_AWAKENING, "mysticalagriculture:awakening_altar");
        icon(ModuleRecipeGroups.MA_REPROCESSOR, "mysticalagriculture:seed_reprocessor");
        icon(ModuleRecipeGroups.MA_ENCHANTER, "mysticalagriculture:enchanter");

        // ==================== Oritech ====================
        icon(ModuleRecipeGroups.ORITECH_PULVERIZER, "oritech:pulverizer_block");
        icon(ModuleRecipeGroups.ORITECH_GRINDER, "oritech:fragment_forge_block");
        icon(ModuleRecipeGroups.ORITECH_CENTRIFUGE, "oritech:centrifuge_block");
        icon(ModuleRecipeGroups.ORITECH_ASSEMBLER, "oritech:assembler_block");
        icon(ModuleRecipeGroups.ORITECH_FOUNDRY, "oritech:foundry_block");
        icon(ModuleRecipeGroups.ORITECH_ATOMIC_FORGE, "oritech:atomic_forge_block");
        icon(ModuleRecipeGroups.ORITECH_PARTICLE_COLLISION, "oritech:accelerator_controller");
        icon(ModuleRecipeGroups.ORITECH_LASER, "oritech:laser_arm_block");
        icon(ModuleRecipeGroups.ORITECH_COOLER, "oritech:cooler_block");
        icon(ModuleRecipeGroups.ORITECH_CENTRIFUGE_FLUID, "oritech:centrifuge_block");
        icon(ModuleRecipeGroups.ORITECH_REFINERY, "oritech:refinery_block");

        // ==================== PneumaticCraft: Repressurized ====================
        icon(ModuleRecipeGroups.PNC_PRESSURE_CHAMBER, "pneumaticcraft:pressure_chamber_valve");
        icon(ModuleRecipeGroups.PNC_ASSEMBLY_DRILL, "pneumaticcraft:assembly_drill");
        icon(ModuleRecipeGroups.PNC_ASSEMBLY_LASER, "pneumaticcraft:assembly_laser");
        icon(ModuleRecipeGroups.PNC_EXPLOSION_CRAFTING, "pneumaticcraft:compressed_iron_block");
        icon(ModuleRecipeGroups.PNC_THERMO_PLANT, "pneumaticcraft:thermopneumatic_processing_plant");
        icon(ModuleRecipeGroups.PNC_HEAT_FRAME_COOLING, "pneumaticcraft:heat_frame");
        icon(ModuleRecipeGroups.PNC_REFINERY, "pneumaticcraft:refinery");
        icon(ModuleRecipeGroups.PNC_FLUID_MIXER, "pneumaticcraft:fluid_mixer");

        // ==================== Extreme Reactors (bigreactors) ====================
        icon(ModuleRecipeGroups.ER_FLUIDIZER_SOLID, "bigreactors:fluidizercontroller");
        icon(ModuleRecipeGroups.ER_FLUIDIZER_SOLID_MIXING, "bigreactors:fluidizersolidinjector");
        icon(ModuleRecipeGroups.ER_FLUIDIZER_FLUID_MIXING, "bigreactors:fluidizerfluidinjector");
        icon(ModuleRecipeGroups.ER_REPROCESSOR, "bigreactors:reprocessorcontroller");

        // ==================== Flux Networks (Flux Dust conversion only) ====================
        icon(ModuleRecipeGroups.FLUX_DUST_CRUSHING, "fluxnetworks:flux_dust");

        // ==================== NuclearCraft ====================
        icon(ModuleRecipeGroups.NC_MANUFACTORY, "nuclearcraft:manufactory");
        icon(ModuleRecipeGroups.NC_ISOTOPE_SEPARATOR, "nuclearcraft:isotope_separator");
        icon(ModuleRecipeGroups.NC_DECAY_HASTENER, "nuclearcraft:decay_hastener");
        icon(ModuleRecipeGroups.NC_ROCK_CRUSHER, "nuclearcraft:rock_crusher");
        icon(ModuleRecipeGroups.NC_FUEL_REPROCESSOR, "nuclearcraft:fuel_reprocessor");
        icon(ModuleRecipeGroups.NC_EXTRACTOR, "nuclearcraft:extractor");
        icon(ModuleRecipeGroups.NC_ALLOY_SMELTER, "nuclearcraft:alloy_smelter");
        icon(ModuleRecipeGroups.NC_ASSEMBLER, "nuclearcraft:assembler");
        icon(ModuleRecipeGroups.NC_PRESSURIZER, "nuclearcraft:pressurizer");
        icon(ModuleRecipeGroups.NC_MELTER, "nuclearcraft:melter");
        icon(ModuleRecipeGroups.NC_INGOT_FORMER, "nuclearcraft:ingot_former");
        icon(ModuleRecipeGroups.NC_FLUID_INFUSER, "nuclearcraft:fluid_infuser");
        icon(ModuleRecipeGroups.NC_CRYSTALLIZER, "nuclearcraft:crystallizer");
        icon(ModuleRecipeGroups.NC_FLUID_ENRICHER, "nuclearcraft:fluid_enricher");
        icon(ModuleRecipeGroups.NC_SUPERCOOLER, "nuclearcraft:supercooler");
        icon(ModuleRecipeGroups.NC_IRRADIATOR, "nuclearcraft:irradiator");
        icon(ModuleRecipeGroups.NC_SUBATOMIC_LIQUIFIER, "nuclearcraft:subatomic_liquifier");
        icon(ModuleRecipeGroups.NC_GAS_SCRUBBER, "nuclearcraft:gas_scrubber");
        icon(ModuleRecipeGroups.NC_FISSION_REACTOR, "nuclearcraft:fission_reactor_controller");
        icon(ModuleRecipeGroups.NC_TURBINE, "nuclearcraft:turbine_controller");
        icon(ModuleRecipeGroups.NC_CHEMICAL_REACTOR, "nuclearcraft:chemical_reactor");
        icon(ModuleRecipeGroups.NC_CENTRIFUGE, "nuclearcraft:centrifuge");
        icon(ModuleRecipeGroups.NC_ELECTROLYZER, "nuclearcraft:electrolyzer");
        icon(ModuleRecipeGroups.NC_LEACHER, "nuclearcraft:leacher");
        icon(ModuleRecipeGroups.NC_FUSION_REACTOR, "nuclearcraft:fusion_reactor_core");
        icon(ModuleRecipeGroups.NC_HEAT_EXCHANGER, "nuclearcraft:heat_exchanger_controller");

        // ==================== Occultism ====================
        icon(ModuleRecipeGroups.OCCULTISM_CRUSHING, "occultism:marid_essence", "occultism:iesnium_ingot");
        icon(ModuleRecipeGroups.OCCULTISM_CRYSTALLIZE, "occultism:spirit_attuned_crystal");
        icon(ModuleRecipeGroups.OCCULTISM_SPIRIT_FIRE, "occultism:spirit_attuned_gem");
        icon(ModuleRecipeGroups.OCCULTISM_RITUAL, "occultism:golden_sacrificial_bowl");
        icon(ModuleRecipeGroups.OCCULTISM_MINER, "occultism:dimensional_mineshaft");

        // ==================== Forbidden & Arcanus ====================
        icon(ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_1, "forbidden_arcanus:hephaestus_forge_tier_1");
        icon(ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_2, "forbidden_arcanus:hephaestus_forge_tier_2");
        icon(ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_3, "forbidden_arcanus:hephaestus_forge_tier_3");
        icon(ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_4, "forbidden_arcanus:hephaestus_forge_tier_4");
        icon(ModuleRecipeGroups.FA_HEPHAESTUS_FORGE_TIER_5, "forbidden_arcanus:hephaestus_forge_tier_5");
        icon(ModuleRecipeGroups.FA_CLIBANO_COMBUSTION, "forbidden_arcanus:clibano_core");

        // ==================== Ars Nouveau ====================
        icon(ModuleRecipeGroups.ARS_IMBUEMENT, "ars_nouveau:imbuement_chamber");
        icon(ModuleRecipeGroups.ARS_ENCHANTING_APPARATUS, "ars_nouveau:enchanting_apparatus");

        // ==================== Malum ====================
        icon(ModuleRecipeGroups.MALUM_SPIRIT_INFUSION, "malum:spirit_altar");
        icon(ModuleRecipeGroups.MALUM_RUNEWORKING, "malum:runic_workbench");
        icon(ModuleRecipeGroups.MALUM_SPIRIT_FOCUSING, "malum:spirit_crucible");
        icon(ModuleRecipeGroups.MALUM_VOID_FAVOR, "malum:void_conduit");
        icon(ModuleRecipeGroups.MALUM_UNCHAINED_TRANSMUTATION, "malum:spirit_altar");

        // ==================== EvilCraft ====================
        icon(ModuleRecipeGroups.EVILCRAFT_BLOOD_INFUSER, "evilcraft:blood_infuser");
        icon(ModuleRecipeGroups.EVILCRAFT_ENVIRONMENTAL_ACCUMULATOR, "evilcraft:environmental_accumulator");

        // ==================== Apotheosis ====================
        icon(ModuleRecipeGroups.APOTHEOSIS_SALVAGING, "apotheosis:salvaging_table");
        icon(ModuleRecipeGroups.APOTHEOSIS_INFUSION, "minecraft:enchanting_table", "apotheosis:sigil_of_enhancement");

        // ==================== Productive Bees ====================
        icon(ModuleRecipeGroups.PB_BREEDING, "productivebees:breeding_chamber");
        icon(ModuleRecipeGroups.PB_INCUBATION, "productivebees:incubator");
        icon(ModuleRecipeGroups.PB_BEE_CONVERSION, "productivebees:honey_treat");
        icon(ModuleRecipeGroups.PB_ITEM_CONVERSION, "productivebees:feeder");
        icon(ModuleRecipeGroups.PB_BLOCK_CONVERSION, "productivebees:feeder");
        icon(ModuleRecipeGroups.PB_BOTTLER, "productivebees:bottler");
        icon(ModuleRecipeGroups.PB_GENE_EXTRACTION, "productivebees:gene_indexer", "productivebees:gene_bottle");

        // ==================== Ad Astra ====================
        icon(ModuleRecipeGroups.AD_ASTRA_ALLOYING, "ad_astra:alloy_foundry", "ad_astra:steel_ingot");
        icon(ModuleRecipeGroups.AD_ASTRA_COMPRESSING, "ad_astra:compressor");
        icon(ModuleRecipeGroups.AD_ASTRA_CRYO_FREEZING, "ad_astra:cryo_freezer");
        icon(ModuleRecipeGroups.AD_ASTRA_REFINING, "ad_astra:fuel_refinery");
        icon(ModuleRecipeGroups.AD_ASTRA_OXYGEN_LOADING, "ad_astra:oxygen_loader");
        icon(ModuleRecipeGroups.AD_ASTRA_NASA_WORKBENCH, "ad_astra:nasa_workbench");
    }

    private ClientModuleIconResolver() {
    }

    private static void registerMold(ResourceLocation group, String moldName, String shortName) {
        ModelResourceLocation modelLoc = ModelResourceLocation.standalone(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "item/module/" + moldName)
        );
        MOLD_MODELS.put(group, modelLoc);
        MOLD_ALIASES.put(group, modelLoc);
        MOLD_ALIASES.put(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, shortName), modelLoc);
        MOLD_ALIASES.put(ResourceLocation.fromNamespaceAndPath("sakura_memorial", shortName), modelLoc);
        MOLD_ALIASES.put(ResourceLocation.fromNamespaceAndPath("sakura_memorial", moldName), modelLoc);
    }

    private static void icon(ResourceLocation group, String... candidateItemIds) {
        List<ResourceLocation> ids = java.util.Arrays.stream(candidateItemIds)
                .map(ResourceLocation::parse)
                .toList();
        EXPLICIT_ICON_CANDIDATES.put(group, ids);
    }

    public static Collection<ModelResourceLocation> allMoldModelLocations() {
        return Collections.unmodifiableCollection(MOLD_MODELS.values());
    }

    @Nullable
    public static ModelResourceLocation resolveMoldModelLocation(@Nullable ResourceLocation group) {
        if (group == null) {
            return null;
        }
        return MOLD_ALIASES.get(group);
    }

    public static ItemStack resolveTargetIconStack(@Nullable ResourceLocation group) {
        if (group == null || resolveMoldModelLocation(group) != null) {
            return ItemStack.EMPTY;
        }
        return ICON_CACHE.computeIfAbsent(group, ClientModuleIconResolver::computeTargetIconStack);
    }

    /**
     * Resolves only explicit/direct representative item stacks belonging to the target mod
     * (never falling back to Sakura Memorial host machines). Used for localized name lookup.
     */
    public static ItemStack resolveExplicitIconStack(@Nullable ResourceLocation group) {
        if (group == null || resolveMoldModelLocation(group) != null) {
            return ItemStack.EMPTY;
        }
        List<ResourceLocation> candidates = EXPLICIT_ICON_CANDIDATES.get(group);
        if (candidates != null) {
            for (ResourceLocation itemId : candidates) {
                ItemStack stack = stackFromItemId(itemId);
                if (!stack.isEmpty()) {
                    return stack;
                }
            }
        }
        return stackFromItemId(group);
    }

    public static void clearCache() {
        ICON_CACHE.clear();
    }

    private static ItemStack computeTargetIconStack(ResourceLocation group) {
        // 1. Explicit candidate item IDs
        List<ResourceLocation> candidates = EXPLICIT_ICON_CANDIDATES.get(group);
        if (candidates != null) {
            for (ResourceLocation itemId : candidates) {
                ItemStack stack = stackFromItemId(itemId);
                if (!stack.isEmpty()) {
                    return stack;
                }
            }
        }

        // 2. Direct registry match (great for dynamic KubeJS / datapack recipe groups)
        ItemStack direct = stackFromItemId(group);
        if (!direct.isEmpty()) {
            return direct;
        }

        // 3. Fallback to the primary Sakura Memorial machine that hosts this group
        ModuleRecipeGroups.GroupInfo info = ModuleRecipeGroups.getInfo(group);
        if (info != null && !info.machines().isEmpty()) {
            SakuraMachineType firstMachine = info.machines().iterator().next();
            ItemStack machineStack = stackFromItemId(
                    ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, firstMachine.getId())
            );
            if (!machineStack.isEmpty()) {
                return machineStack;
            }
        }

        return ItemStack.EMPTY;
    }

    private static ItemStack stackFromItemId(ResourceLocation itemId) {
        if (!BuiltInRegistries.ITEM.containsKey(itemId)) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(itemId);
        if (item == Items.AIR || item == ModItems.FILLED_MODULE.get() || item == ModItems.BLANK_MODULE.get()) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item);
    }
}
