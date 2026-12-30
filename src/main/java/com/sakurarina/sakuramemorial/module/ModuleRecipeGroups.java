package com.sakurarina.sakuramemorial.module;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Central registry for the dual-module architecture ({@code sakuramemorial:blank} + {@code sakuramemorial:filled}).
 * Each {@code filled} module carries a single {@code recipe_group} ({@link ResourceLocation}) data component.
 * Multi-tier recipe types are differentiated via sub-paths (e.g. {@code create:mixing_heated},
 * {@code draconicevolution:fusion_wyvern}) without adding extra tier fields.
 */
public final class ModuleRecipeGroups {

    private ModuleRecipeGroups() {
    }

    // ==================== 13 Mold-like Modules ====================
    public static final ResourceLocation NUGGET_MOLD = sm("nugget_mold");
    public static final ResourceLocation INGOT_MOLD = sm("ingot_mold");
    public static final ResourceLocation GEM_MOLD = sm("gem_mold");
    public static final ResourceLocation BLOCK_MOLD = sm("block_mold");
    public static final ResourceLocation ROD_MOLD = sm("rod_mold");
    public static final ResourceLocation PLATE_MOLD = sm("plate_mold");
    public static final ResourceLocation GEAR_MOLD = sm("gear_mold");
    public static final ResourceLocation WIRE_MOLD = sm("wire_mold");
    public static final ResourceLocation BALL_MOLD = sm("ball_mold");
    public static final ResourceLocation COIN_MOLD = sm("coin_mold");
    public static final ResourceLocation UNPACKING_MOLD = sm("unpacking_mold");
    public static final ResourceLocation PACKING_MOLD_2X2 = sm("packing_mold_2x2");
    public static final ResourceLocation PACKING_MOLD_3X3 = sm("packing_mold_3x3");

    public static final Set<ResourceLocation> ALL_MOLD_GROUPS = Set.of(
            NUGGET_MOLD, INGOT_MOLD, GEM_MOLD, BLOCK_MOLD, ROD_MOLD, PLATE_MOLD,
            GEAR_MOLD, WIRE_MOLD, BALL_MOLD, COIN_MOLD, UNPACKING_MOLD, PACKING_MOLD_2X2, PACKING_MOLD_3X3
    );

    // ==================== Sakura Phasor ====================
    public static final ResourceLocation MELTING = sm("melting");
    public static final ResourceLocation SOLIDIFICATION = sm("solidification");
    public static final ResourceLocation VAPORIZATION = rl("mekanism:vaporization");
    public static final ResourceLocation CONDENSATION = rl("mekanism:condensation");
    public static final ResourceLocation SUBLIMATION = rl("mekanism:oxidizing");
    public static final ResourceLocation DEPOSITION = rl("mekanism:crystallizing");

    public static final ResourceLocation ADVANCED_AE_REACTION = rl("advanced_ae:reaction");
    public static final ResourceLocation ECO_WORKING_STATION = rl("neoecoae:integrated_working_station");
    public static final ResourceLocation ECO_LARGE_WORKING_STATION = rl("neoecoae:large_integrated_working_station");
    public static final ResourceLocation ENTROPY_REACTION_CHAMBER = rl("ae2cs:entropy_variation_reaction_chamber");
    public static final ResourceLocation GENESIS_SYNTHESIZER = rl("appgen:synthesizing");

    public static final ResourceLocation MEK_ENRICHING = rl("mekanism:enriching");
    public static final ResourceLocation MEK_METALLURGIC_INFUSING = rl("mekanism:metallurgic_infusing");
    public static final ResourceLocation MEK_COMPRESSING = rl("mekanism:compressing");
    public static final ResourceLocation MEK_PURIFYING = rl("mekanism:purifying");
    public static final ResourceLocation MEK_INJECTING = rl("mekanism:injecting");
    public static final ResourceLocation MEK_DISSOLUTION = rl("mekanism:dissolution");
    public static final ResourceLocation MEK_WASHING = rl("mekanism:washing");
    public static final ResourceLocation MEK_REACTION = rl("mekanism:reaction");
    public static final ResourceLocation MEK_CENTRIFUGING = rl("mekanism:centrifuging");
    public static final ResourceLocation MEK_NUTRITIONAL_LIQUIFIER = rl("mekanism:nutritional_liquifier");
    public static final ResourceLocation MEK_PIGMENT_EXTRACTING = rl("mekanism:pigment_extracting");
    public static final ResourceLocation MEK_PAINTING = rl("mekanism:painting");
    public static final ResourceLocation MEK_ACTIVATING = rl("mekanism:activating");
    public static final ResourceLocation MEK_NUCLEOSYNTHESIZING = rl("mekanism:nucleosynthesizing");
    public static final ResourceLocation MEK_EVAPORATING = rl("mekanism:evaporating");
    public static final ResourceLocation MEK_SPS = rl("mekanism:sps");
    public static final ResourceLocation MEK_HEAVY_WATER = rl("mekanism:heavy_water");
    public static final ResourceLocation MEK_CHEMICAL_CONVERSION = rl("mekanism:chemical_conversion");
    public static final ResourceLocation MEK_BOILER = rl("mekanism:boiler");
    public static final ResourceLocation MEK_EXTRAS_ADVANCED_PUMP = rl("mekanism_extras:advanced_electric_pump");
    public static final ResourceLocation MEK_EXTRAS_NAQUADAH_REACTOR = rl("mekanism_extras:naquadah_reactor");

    public static final ResourceLocation AA_CANOLA_PRESS = rl("actuallyadditions:pressing");
    public static final ResourceLocation AA_FERMENTING = rl("actuallyadditions:fermenting");

    // ==================== Sakura Calciner ====================
    public static final ResourceLocation FURNACE = rl("minecraft:smelting");
    public static final ResourceLocation BLAST_FURNACE = rl("minecraft:blasting");
    public static final ResourceLocation SMOKER = rl("minecraft:smoking");
    public static final ResourceLocation CAMPFIRE = rl("minecraft:campfire_cooking");
    public static final ResourceLocation MEK_SMELTING = rl("mekanism:smelting");
    public static final ResourceLocation ENDERIO_SMELTING = rl("enderio:smelting");
    public static final ResourceLocation AVARITIA_STOVE = rl("avaritia_delight:stove");

    // ==================== Sakura Germinator ====================
    public static final ResourceLocation CRYSTAL = sm("crystal");
    public static final ResourceLocation CRYSTAL_DUST = sm("crystal_dust");
    public static final ResourceLocation CRYSTAL_CLUSTER = sm("crystal_cluster");
    public static final ResourceLocation LARGE_CRYSTAL_BUD = sm("large_crystal_bud");
    public static final ResourceLocation MEDIUM_CRYSTAL_BUD = sm("medium_crystal_bud");
    public static final ResourceLocation SMALL_CRYSTAL_BUD = sm("small_crystal_bud");
    public static final ResourceLocation PLANTING = sm("planting");

    // ==================== Sakura Collapsor ====================
    public static final ResourceLocation MATTER_BALL = rl("ae2:matter_ball");
    public static final ResourceLocation SINGULARITY = rl("ae2:singularity");
    public static final ResourceLocation SINGULARITY_BLOCK = rl("data_energistics:singularity_block");
    public static final ResourceLocation EC_COMPRESSOR = rl("extendedcrafting:compressor");
    public static final ResourceLocation AVARITIA_COMPRESSOR = rl("avaritia:compressor");

    // ==================== Sakura Synthesizer ====================
    public static final ResourceLocation CIRCUIT_CUTTER = rl("extendedae:circuit_cutter");
    public static final ResourceLocation CIRCUIT_CUTTER_PLUS = rl("extendedae_plus:circuit_cutter_plus");
    public static final ResourceLocation CREATE_POLISHING = rl("create:sandpaper_polishing");

    // ==================== Sakura Disintegrator ====================
    public static final ResourceLocation AE_CRUSHING = rl("ae2:crushing");
    public static final ResourceLocation MEK_CRUSHING = rl("mekanism:crushing");
    public static final ResourceLocation ENDERIO_CRUSHING = rl("enderio:sag_milling");
    public static final ResourceLocation AA_CRUSHING = rl("actuallyadditions:crushing");
    public static final ResourceLocation DECOMPOSITION = sm("decomposition");
    public static final ResourceLocation METEORITE_DISSOCIATOR = rl("neoecoprototype:dissociation");
    public static final ResourceLocation CRYSTAL_PULVERIZER = rl("ae2cs:crystal_pulverizer");
    public static final ResourceLocation PULSE_CENTRIFUGE = rl("ae2cs:pulse_centrifuge");
    public static final ResourceLocation MEK_SAWING = rl("mekanism:sawing");
    public static final ResourceLocation MEKMM_RECYCLING = rl("mekmm:recycling");
    public static final ResourceLocation CREATE_MILLING = rl("create:milling");
    public static final ResourceLocation CREATE_CRUSHING = rl("create:crushing");
    public static final ResourceLocation CREATE_SPLASHING = rl("create:splashing");
    public static final ResourceLocation CREATE_HAUNTING = rl("create:haunting");
    public static final ResourceLocation FD_CUTTING = rl("farmersdelight:cutting");

    // ==================== Sakura Polymerizer ====================
    public static final ResourceLocation AE_PROCESSOR = rl("ae2:processor");
    public static final ResourceLocation ALLOYING_2X = rl("enderio:alloying_2x");
    public static final ResourceLocation ALLOYING_3X = rl("enderio:alloying_3x");
    public static final ResourceLocation ECOP_PROCESSOR_ASSEMBLER = rl("neoecoprototype:processor_assembler");
    public static final ResourceLocation MEK_COMBINING = rl("mekanism:combining");
    public static final ResourceLocation MEKMM_PRESSING = rl("mekmm:pressing");
    public static final ResourceLocation CIRCUIT_ETCHER = rl("ae2cs:circuit_etcher");
    public static final ResourceLocation CRYSTAL_AGGREGATOR = rl("ae2cs:crystal_aggregator");
    public static final ResourceLocation CREATE_ITEM_APPLICATION = rl("create:item_application");

    // ==================== Sakura Starbreaker ====================
    public static final ResourceLocation VANILLA_TOOL_RIGHT_CLICK = sm("vanilla_tool_right_click");
    public static final ResourceLocation WAXING = sm("waxing");

    // ==================== Sakura Refluentor ====================
    public static final ResourceLocation DYEING = sm("dyeing");
    public static final ResourceLocation AE_CHARGER = rl("ae2:charger");
    public static final ResourceLocation ENLIGHTENING = sm("enlightening");
    public static final ResourceLocation AA_LASER = rl("actuallyadditions:laser");
    public static final ResourceLocation AA_EMPOWERER = rl("actuallyadditions:empowering");
    public static final ResourceLocation POWAH_ENERGIZING = rl("powah:energizing");
    public static final ResourceLocation AE2_GVT_GRAVITY = rl("ae2_gvt:world_transform");
    public static final ResourceLocation AE2LT_LIGHTNING = rl("ae2lt:lightning");
    public static final ResourceLocation AE2LT_NATURAL_LIGHTNING = rl("ae2lt:natural_lightning");
    public static final ResourceLocation AE2LT_FIRMAMENT_CONVERSION = rl("ae2lt:firmament_conversion");
    public static final ResourceLocation DATA_ENERGISTICS_CONVERSION = rl("data_energistics:world_transform");
    public static final ResourceLocation EXTENDEDAE_CRYSTAL_FIXER = rl("extendedae:crystal_fixer");
    public static final ResourceLocation CRYSTAL_ASSEMBLER = rl("extendedae:crystal_assembler");
    public static final ResourceLocation CRYSTAL_ASSEMBLER_PLUS = rl("extendedae_plus:crystal_assembler_plus");
    public static final ResourceLocation CRYSTAL_INFUSER = rl("ae2cs:crystal_infuser");
    public static final ResourceLocation ENDERIO_SLICING = rl("enderio:slicing");
    public static final ResourceLocation ENDERIO_SOUL_BINDING = rl("enderio:soul_binding");
    public static final ResourceLocation AE2TS_TRANSFORM = rl("ae2ts:world_transform");
    public static final ResourceLocation AE2CS_CRYSTAL_GROWTH_CHAMBER = rl("ae2cs:crystal_growth_chamber");

    // ==================== Sakura Fabricator ====================
    public static final ResourceLocation DRACONIC_FUSION_BASIC = rl("draconicevolution:fusion_basic");
    public static final ResourceLocation DRACONIC_FUSION_WYVERN = rl("draconicevolution:fusion_wyvern");
    public static final ResourceLocation DRACONIC_FUSION_DRACONIC = rl("draconicevolution:fusion_draconic");
    public static final ResourceLocation DRACONIC_FUSION_CHAOTIC = rl("draconicevolution:fusion_chaotic");
    public static final ResourceLocation CREATE_MECHANICAL_CRAFTING = rl("create:mechanical_crafting");
    public static final ResourceLocation EC_BASIC_TABLE = rl("extendedcrafting:basic_table");
    public static final ResourceLocation EC_ADVANCED_TABLE = rl("extendedcrafting:advanced_table");
    public static final ResourceLocation EC_ELITE_TABLE = rl("extendedcrafting:elite_table");
    public static final ResourceLocation EC_ULTIMATE_TABLE = rl("extendedcrafting:ultimate_table");
    public static final ResourceLocation EC_COMBINATION = rl("extendedcrafting:combination");
    public static final ResourceLocation EC_ENDER_CRAFTING = rl("extendedcrafting:ender_crafting");
    public static final ResourceLocation EC_FLUX_CRAFTING = rl("extendedcrafting:flux_crafting");
    public static final ResourceLocation AVARITIA_SCULK_TABLE = rl("avaritia:sculk_table");
    public static final ResourceLocation AVARITIA_NETHER_TABLE = rl("avaritia:nether_table");
    public static final ResourceLocation AVARITIA_END_TABLE = rl("avaritia:end_table");
    public static final ResourceLocation AVARITIA_EXTREME_TABLE = rl("avaritia:extreme_table");
    public static final ResourceLocation AVARITIA_SMITHING = rl("avaritia:extreme_smithing");
    public static final ResourceLocation FD_COOKING = rl("farmersdelight:cooking");
    public static final ResourceLocation AVARITIA_COOKING = rl("avaritia_delight:cooking");

    // ==================== Sakura Dreamweaver ====================
    public static final ResourceLocation CREATE_COMPACTING = rl("create:compacting");
    public static final ResourceLocation CREATE_COMPACTING_HEATED = rl("create:compacting_heated");
    public static final ResourceLocation CREATE_COMPACTING_SUPERHEATED = rl("create:compacting_superheated");
    public static final ResourceLocation CREATE_MIXING = rl("create:mixing");
    public static final ResourceLocation CREATE_MIXING_HEATED = rl("create:mixing_heated");
    public static final ResourceLocation CREATE_MIXING_SUPERHEATED = rl("create:mixing_superheated");
    public static final ResourceLocation CREATE_SEQUENCED_ASSEMBLY = rl("create:sequenced_assembly");
    public static final ResourceLocation MEK_CHEMICAL_INFUSING = rl("mekanism:chemical_infusing");
    public static final ResourceLocation MEK_SEPARATING = rl("mekanism:separating");
    public static final ResourceLocation MEK_PIGMENT_MIXING = rl("mekanism:pigment_mixing");
    public static final ResourceLocation AE2LT_LIGHTNING_ASSEMBLY = rl("ae2lt:lightning_assembly");
    public static final ResourceLocation AE2LT_LIGHTNING_SIMULATION = rl("ae2lt:lightning_simulation");
    public static final ResourceLocation AE2LT_OVERLOAD_PROCESSING = rl("ae2lt:overload_processing");
    public static final ResourceLocation DATA_REASSEMBLER = rl("data_energistics:data_reassembler");
    public static final ResourceLocation DATA_INTEGRATED_CHARGER = rl("data_energistics:data_integrated_charger");
    public static final ResourceLocation AE2_GVT_GRAVITY_FACTORY = rl("ae2_gvt:gravity_factory");

    // ==================== Immersive Engineering ====================
    public static final ResourceLocation IE_CRUSHER = rl("immersiveengineering:crusher");
    public static final ResourceLocation IE_SAWMILL = rl("immersiveengineering:sawmill");
    public static final ResourceLocation IE_METAL_PRESS = rl("immersiveengineering:metal_press");
    public static final ResourceLocation IE_ALLOY = rl("immersiveengineering:alloy");
    public static final ResourceLocation IE_BLAST_FURNACE = rl("immersiveengineering:blast_furnace");
    public static final ResourceLocation IE_COKE_OVEN = rl("immersiveengineering:coke_oven");
    public static final ResourceLocation IE_SQUEEZER = rl("immersiveengineering:squeezer");
    public static final ResourceLocation IE_FERMENTER = rl("immersiveengineering:fermenter");
    public static final ResourceLocation IE_BOTTLING_MACHINE = rl("immersiveengineering:bottling_machine");
    public static final ResourceLocation IE_ARC_FURNACE = rl("immersiveengineering:arc_furnace");
    public static final ResourceLocation IE_MIXER = rl("immersiveengineering:mixer");
    public static final ResourceLocation IE_REFINERY = rl("immersiveengineering:refinery");
    public static final ResourceLocation IE_BLUEPRINT = rl("immersiveengineering:blueprint");
    public static final ResourceLocation IE_CLOCHE = rl("immersiveengineering:cloche");

    // ==================== Industrial Foregoing & Extra ====================
    public static final ResourceLocation IF_CRUSHER = rl("industrialforegoing:crusher");
    public static final ResourceLocation IF_FLUID_EXTRACTOR = rl("industrialforegoing:fluid_extractor");
    public static final ResourceLocation IF_DISSOLUTION_CHAMBER = rl("industrialforegoing:dissolution_chamber");
    public static final ResourceLocation IFE_INFUSER = rl("industrialforegoingextra:infuser");
    public static final ResourceLocation IFE_ARCANE_DRAGON_EGG_FORGING = rl("industrialforegoingextra:arcane_dragon_egg_forging");

    // ==================== Mystical Agriculture & Agradditions ====================
    public static final ResourceLocation MA_INFUSION = rl("mysticalagriculture:infusion");
    public static final ResourceLocation MA_AWAKENING = rl("mysticalagriculture:awakening");
    public static final ResourceLocation MA_REPROCESSOR = rl("mysticalagriculture:reprocessor");
    public static final ResourceLocation MA_ENCHANTER = rl("mysticalagriculture:enchanter");

    // ==================== Oritech ====================
    public static final ResourceLocation ORITECH_PULVERIZER = rl("oritech:pulverizer");
    public static final ResourceLocation ORITECH_GRINDER = rl("oritech:grinder");
    public static final ResourceLocation ORITECH_CENTRIFUGE = rl("oritech:centrifuge");
    public static final ResourceLocation ORITECH_ASSEMBLER = rl("oritech:assembler");
    public static final ResourceLocation ORITECH_FOUNDRY = rl("oritech:foundry");
    public static final ResourceLocation ORITECH_ATOMIC_FORGE = rl("oritech:atomic_forge");
    public static final ResourceLocation ORITECH_PARTICLE_COLLISION = rl("oritech:particle_collision");
    public static final ResourceLocation ORITECH_LASER = rl("oritech:laser");
    public static final ResourceLocation ORITECH_COOLER = rl("oritech:cooler");
    public static final ResourceLocation ORITECH_CENTRIFUGE_FLUID = rl("oritech:centrifuge_fluid");
    public static final ResourceLocation ORITECH_REFINERY = rl("oritech:refinery");

    // ==================== PneumaticCraft: Repressurized ====================
    public static final ResourceLocation PNC_PRESSURE_CHAMBER = rl("pneumaticcraft:pressure_chamber");
    public static final ResourceLocation PNC_ASSEMBLY_DRILL = rl("pneumaticcraft:assembly_drill");
    public static final ResourceLocation PNC_ASSEMBLY_LASER = rl("pneumaticcraft:assembly_laser");
    public static final ResourceLocation PNC_EXPLOSION_CRAFTING = rl("pneumaticcraft:explosion_crafting");
    public static final ResourceLocation PNC_THERMO_PLANT = rl("pneumaticcraft:thermo_plant");
    public static final ResourceLocation PNC_HEAT_FRAME_COOLING = rl("pneumaticcraft:heat_frame_cooling");
    public static final ResourceLocation PNC_REFINERY = rl("pneumaticcraft:refinery");
    public static final ResourceLocation PNC_FLUID_MIXER = rl("pneumaticcraft:fluid_mixer");

    // ==================== Extreme Reactors (bigreactors) ====================
    public static final ResourceLocation ER_FLUIDIZER_SOLID = rl("bigreactors:fluidizersolid");
    public static final ResourceLocation ER_FLUIDIZER_SOLID_MIXING = rl("bigreactors:fluidizersolidmixing");
    public static final ResourceLocation ER_FLUIDIZER_FLUID_MIXING = rl("bigreactors:fluidizerfluidmixing");
    public static final ResourceLocation ER_REPROCESSOR = rl("bigreactors:reprocessor");

    // ==================== Flux Networks (Strictly Flux Dust conversion only) ====================
    public static final ResourceLocation FLUX_DUST_CRUSHING = rl("fluxnetworks:flux_dust");

    // ==================== NuclearCraft (nuclearcraft) ====================
    public static final ResourceLocation NC_MANUFACTORY = rl("nuclearcraft:manufactory");
    public static final ResourceLocation NC_ISOTOPE_SEPARATOR = rl("nuclearcraft:isotope_separator");
    public static final ResourceLocation NC_DECAY_HASTENER = rl("nuclearcraft:decay_hastener");
    public static final ResourceLocation NC_ROCK_CRUSHER = rl("nuclearcraft:rock_crusher");
    public static final ResourceLocation NC_FUEL_REPROCESSOR = rl("nuclearcraft:fuel_reprocessor");
    public static final ResourceLocation NC_EXTRACTOR = rl("nuclearcraft:extractor");
    public static final ResourceLocation NC_ALLOY_SMELTER = rl("nuclearcraft:alloy_smelter");
    public static final ResourceLocation NC_ASSEMBLER = rl("nuclearcraft:assembler");
    public static final ResourceLocation NC_PRESSURIZER = rl("nuclearcraft:pressurizer");
    public static final ResourceLocation NC_MELTER = rl("nuclearcraft:melter");
    public static final ResourceLocation NC_INGOT_FORMER = rl("nuclearcraft:ingot_former");
    public static final ResourceLocation NC_FLUID_INFUSER = rl("nuclearcraft:fluid_infuser");
    public static final ResourceLocation NC_CRYSTALLIZER = rl("nuclearcraft:crystallizer");
    public static final ResourceLocation NC_FLUID_ENRICHER = rl("nuclearcraft:fluid_enricher");
    public static final ResourceLocation NC_SUPERCOOLER = rl("nuclearcraft:supercooler");
    public static final ResourceLocation NC_IRRADIATOR = rl("nuclearcraft:irradiator");
    public static final ResourceLocation NC_SUBATOMIC_LIQUIFIER = rl("nuclearcraft:subatomic_liquifier");
    public static final ResourceLocation NC_GAS_SCRUBBER = rl("nuclearcraft:gas_scrubber");
    public static final ResourceLocation NC_FISSION_REACTOR = rl("nuclearcraft:fission_reactor");
    public static final ResourceLocation NC_TURBINE = rl("nuclearcraft:turbine");
    public static final ResourceLocation NC_CHEMICAL_REACTOR = rl("nuclearcraft:chemical_reactor");
    public static final ResourceLocation NC_CENTRIFUGE = rl("nuclearcraft:centrifuge");
    public static final ResourceLocation NC_ELECTROLYZER = rl("nuclearcraft:electrolyzer");
    public static final ResourceLocation NC_LEACHER = rl("nuclearcraft:leacher");
    public static final ResourceLocation NC_FUSION_REACTOR = rl("nuclearcraft:fusion_reactor");
    public static final ResourceLocation NC_HEAT_EXCHANGER = rl("nuclearcraft:heat_exchanger");

    // ==================== Occultism (occultism) ====================
    public static final ResourceLocation OCCULTISM_CRUSHING = rl("occultism:crushing");
    public static final ResourceLocation OCCULTISM_CRYSTALLIZE = rl("occultism:crystallize");
    public static final ResourceLocation OCCULTISM_SPIRIT_FIRE = rl("occultism:spirit_fire");
    public static final ResourceLocation OCCULTISM_RITUAL = rl("occultism:ritual");
    public static final ResourceLocation OCCULTISM_MINER = rl("occultism:miner");

    // ==================== Forbidden & Arcanus (forbidden_arcanus) ====================
    public static final ResourceLocation FA_HEPHAESTUS_FORGE_TIER_1 = rl("forbidden_arcanus:hephaestus_forge_tier_1");
    public static final ResourceLocation FA_HEPHAESTUS_FORGE_TIER_2 = rl("forbidden_arcanus:hephaestus_forge_tier_2");
    public static final ResourceLocation FA_HEPHAESTUS_FORGE_TIER_3 = rl("forbidden_arcanus:hephaestus_forge_tier_3");
    public static final ResourceLocation FA_HEPHAESTUS_FORGE_TIER_4 = rl("forbidden_arcanus:hephaestus_forge_tier_4");
    public static final ResourceLocation FA_HEPHAESTUS_FORGE_TIER_5 = rl("forbidden_arcanus:hephaestus_forge_tier_5");
    public static final ResourceLocation FA_CLIBANO_COMBUSTION = rl("forbidden_arcanus:clibano_combustion");

    // ==================== Ars Nouveau (ars_nouveau) ====================
    public static final ResourceLocation ARS_IMBUEMENT = rl("ars_nouveau:imbuement");
    public static final ResourceLocation ARS_ENCHANTING_APPARATUS = rl("ars_nouveau:enchanting_apparatus");

    // ==================== Malum (malum) ====================
    public static final ResourceLocation MALUM_SPIRIT_INFUSION = rl("malum:spirit_infusion");
    public static final ResourceLocation MALUM_RUNEWORKING = rl("malum:runeworking");
    public static final ResourceLocation MALUM_SPIRIT_FOCUSING = rl("malum:spirit_focusing");
    public static final ResourceLocation MALUM_VOID_FAVOR = rl("malum:void_favor");
    public static final ResourceLocation MALUM_UNCHAINED_TRANSMUTATION = rl("malum:unchained_transmutation");

    // ==================== EvilCraft (evilcraft) ====================
    public static final ResourceLocation EVILCRAFT_BLOOD_INFUSER = rl("evilcraft:blood_infuser");
    public static final ResourceLocation EVILCRAFT_ENVIRONMENTAL_ACCUMULATOR = rl("evilcraft:environmental_accumulator");

    // ==================== Apotheosis (apotheosis) ====================
    public static final ResourceLocation APOTHEOSIS_SALVAGING = rl("apotheosis:salvaging");
    public static final ResourceLocation APOTHEOSIS_INFUSION = rl("apotheosis:infusion");

    // ==================== Productive Bees (productivebees) ====================
    public static final ResourceLocation PB_BREEDING = rl("productivebees:bee_breeding");
    public static final ResourceLocation PB_INCUBATION = rl("productivebees:incubation");
    public static final ResourceLocation PB_BEE_CONVERSION = rl("productivebees:bee_conversion");
    public static final ResourceLocation PB_ITEM_CONVERSION = rl("productivebees:item_conversion");
    public static final ResourceLocation PB_BLOCK_CONVERSION = rl("productivebees:block_conversion");
    public static final ResourceLocation PB_BOTTLER = rl("productivebees:bottler");
    public static final ResourceLocation PB_GENE_EXTRACTION = rl("productivebees:gene_extraction");

    // ==================== Ad Astra (ad_astra) ====================
    public static final ResourceLocation AD_ASTRA_ALLOYING = rl("ad_astra:alloying");
    public static final ResourceLocation AD_ASTRA_COMPRESSING = rl("ad_astra:compressing");
    public static final ResourceLocation AD_ASTRA_CRYO_FREEZING = rl("ad_astra:cryo_freezing");
    public static final ResourceLocation AD_ASTRA_REFINING = rl("ad_astra:refining");
    public static final ResourceLocation AD_ASTRA_OXYGEN_LOADING = rl("ad_astra:oxygen_loading");
    public static final ResourceLocation AD_ASTRA_NASA_WORKBENCH = rl("ad_astra:nasa_workbench");

    public static final Set<ResourceLocation> MEKANISM_PHASOR_GROUPS = Set.of(
            MEK_ENRICHING, MEK_METALLURGIC_INFUSING, MEK_COMPRESSING, MEK_PURIFYING, MEK_INJECTING,
            MEK_DISSOLUTION, MEK_WASHING, MEK_REACTION, MEK_CENTRIFUGING,
            MEK_NUTRITIONAL_LIQUIFIER, MEK_PIGMENT_EXTRACTING, MEK_PAINTING,
            MEK_ACTIVATING, MEK_NUCLEOSYNTHESIZING, MEK_HEAVY_WATER,
            MEK_CHEMICAL_CONVERSION, MEK_BOILER, MEK_EXTRAS_ADVANCED_PUMP
    );

    public record GroupInfo(
            ResourceLocation id,
            @Nullable String requiredModId,
            Set<SakuraMachineType> machines,
            Map<SakuraMachineType, SakuraMachineMode> modes
    ) {
        public boolean isModAvailable() {
            if (requiredModId == null) {
                return true;
            }
            if (ModList.get().isLoaded(requiredModId)) {
                return true;
            }
            return APOTHEOSIS_INFUSION.equals(id) && ModList.get().isLoaded("apothic_enchanting");
        }
    }

    private static final Map<ResourceLocation, GroupInfo> BUILTIN_GROUPS = new LinkedHashMap<>();
    private static final Map<SakuraMachineType, Set<ResourceLocation>> MACHINE_GROUPS = new EnumMap<>(SakuraMachineType.class);
    private static final Map<SakuraMachineType, Set<ResourceLocation>> DYNAMIC_RECIPE_GROUPS = new EnumMap<>(SakuraMachineType.class);

    static {
        for (SakuraMachineType t : SakuraMachineType.values()) {
            MACHINE_GROUPS.put(t, new LinkedHashSet<>());
            DYNAMIC_RECIPE_GROUPS.put(t, ConcurrentHashMap.newKeySet());
        }

        // ==================== 4.2 繁櫻匯鑄儀 (Polymerizer) ====================
        reg(AE_PROCESSOR, null, SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(CIRCUIT_ETCHER, "ae2cs", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(CRYSTAL_AGGREGATOR, "ae2cs", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(ECOP_PROCESSOR_ASSEMBLER, "neoecoprototype", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(MEK_COMBINING, "mekanism", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(MEKMM_PRESSING, "mekmm", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(ALLOYING_2X, null, SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(ALLOYING_3X, null, SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(CREATE_ITEM_APPLICATION, "create", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(IE_ALLOY, "immersiveengineering", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(ORITECH_ASSEMBLER, "oritech", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(ORITECH_FOUNDRY, "oritech", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(ORITECH_ATOMIC_FORGE, "oritech", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(ORITECH_PARTICLE_COLLISION, "oritech", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(NC_ALLOY_SMELTER, "nuclearcraft", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(NC_ASSEMBLER, "nuclearcraft", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(NC_PRESSURIZER, "nuclearcraft", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(MALUM_RUNEWORKING, "malum", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(PB_BREEDING, "productivebees", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(PB_INCUBATION, "productivebees", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(PB_BEE_CONVERSION, "productivebees", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(PB_ITEM_CONVERSION, "productivebees", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(PB_BLOCK_CONVERSION, "productivebees", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);
        reg(AD_ASTRA_ALLOYING, "ad_astra", SakuraMachineType.SAKURA_POLYMERIZER, SakuraMachineMode.POLYMERIZE);

        // ==================== 4.3 繁櫻迴流儀 (Refluentor) ====================
        reg(DYEING, null, SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.DYEING);
        reg(ENLIGHTENING, null, SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING);
        reg(AE_CHARGER, null, SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.AE_CHARGER);
        reg(EXTENDEDAE_CRYSTAL_FIXER, "extendedae", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.CRYSTAL_FIXER);
        reg(AE2LT_LIGHTNING, "ae2lt", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.LIGHTNING_TRANSFORM);
        reg(AE2LT_NATURAL_LIGHTNING, "ae2lt", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.LIGHTNING_TRANSFORM);
        reg(AE2LT_FIRMAMENT_CONVERSION, "ae2lt", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.LIGHTNING_TRANSFORM);
        reg(DATA_ENERGISTICS_CONVERSION, "data_energistics", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.DATA_CONVERSION);
        reg(AE2_GVT_GRAVITY, "ae2_gvt", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.GRAVITY_TRANSFORM);
        reg(AE2TS_TRANSFORM, "ae2ts", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.FLUID_INFUSION);
        reg(AE2CS_CRYSTAL_GROWTH_CHAMBER, "ae2cs", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.FLUID_INFUSION);
        reg(AA_LASER, "actuallyadditions", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ATOMIC_RECONSTRUCTOR);
        reg(AA_EMPOWERER, "actuallyadditions", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.EMPOWERER);
        reg(POWAH_ENERGIZING, "powah", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.POWAH_ENERGIZING);
        reg(ORITECH_LASER, "oritech", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING);
        reg(PNC_EXPLOSION_CRAFTING, "pneumaticcraft", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING);
        reg(FLUX_DUST_CRUSHING, "fluxnetworks", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING);
        reg(OCCULTISM_SPIRIT_FIRE, "occultism", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING);
        reg(MALUM_SPIRIT_FOCUSING, "malum", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING);
        reg(MALUM_VOID_FAVOR, "malum", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING);
        reg(MALUM_UNCHAINED_TRANSMUTATION, "malum", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING);
        reg(EVILCRAFT_ENVIRONMENTAL_ACCUMULATOR, "evilcraft", SakuraMachineType.SAKURA_REFLUENTOR, SakuraMachineMode.ENLIGHTENING);

        // ==================== 4.4 繁櫻鍛冶儀 (Calciner) ====================
        reg(CAMPFIRE, null, SakuraMachineType.SAKURA_CALCINER, SakuraMachineMode.CAMPFIRE);
        reg(FURNACE, null, SakuraMachineType.SAKURA_CALCINER, SakuraMachineMode.SMELTING);
        reg(BLAST_FURNACE, null, SakuraMachineType.SAKURA_CALCINER, SakuraMachineMode.BLASTING);
        reg(SMOKER, null, SakuraMachineType.SAKURA_CALCINER, SakuraMachineMode.SMOKING);
        reg(MEK_SMELTING, "mekanism", SakuraMachineType.SAKURA_CALCINER, SakuraMachineMode.SMELTING);
        reg(ENDERIO_SMELTING, "enderio", SakuraMachineType.SAKURA_CALCINER, SakuraMachineMode.SMELTING);
        reg(AVARITIA_STOVE, "avaritia_delight", SakuraMachineType.SAKURA_CALCINER, SakuraMachineMode.SMELTING);
        reg(IE_BLAST_FURNACE, "immersiveengineering", SakuraMachineType.SAKURA_CALCINER, SakuraMachineMode.SMELTING);
        reg(FA_CLIBANO_COMBUSTION, "forbidden_arcanus", SakuraMachineType.SAKURA_CALCINER, SakuraMachineMode.SMELTING);

        // ==================== 4.5 繁櫻培育儀 (Germinator) ====================
        reg(PLANTING, null, SakuraMachineType.SAKURA_GERMINATOR, SakuraMachineMode.PLANT_GROWTH);
        reg(IE_CLOCHE, "immersiveengineering", SakuraMachineType.SAKURA_GERMINATOR, SakuraMachineMode.PLANT_GROWTH);
        reg(CRYSTAL, null, SakuraMachineType.SAKURA_GERMINATOR, SakuraMachineMode.CRYSTAL_GROWTH);
        reg(CRYSTAL_DUST, null, SakuraMachineType.SAKURA_GERMINATOR, SakuraMachineMode.CRYSTAL_GROWTH);
        reg(SMALL_CRYSTAL_BUD, null, SakuraMachineType.SAKURA_GERMINATOR, SakuraMachineMode.CRYSTAL_GROWTH);
        reg(MEDIUM_CRYSTAL_BUD, null, SakuraMachineType.SAKURA_GERMINATOR, SakuraMachineMode.CRYSTAL_GROWTH);
        reg(LARGE_CRYSTAL_BUD, null, SakuraMachineType.SAKURA_GERMINATOR, SakuraMachineMode.CRYSTAL_GROWTH);
        reg(CRYSTAL_CLUSTER, null, SakuraMachineType.SAKURA_GERMINATOR, SakuraMachineMode.CRYSTAL_GROWTH);

        // ==================== 4.6 繁櫻解絡儀 (Disintegrator) ====================
        reg(DECOMPOSITION, null, SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.DECOMPOSE);
        reg(AE_CRUSHING, null, SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(CRYSTAL_INFUSER, "ae2cs", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(CRYSTAL_PULVERIZER, "ae2cs", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(PULSE_CENTRIFUGE, "ae2cs", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(METEORITE_DISSOCIATOR, "neoecoprototype", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(MEK_CRUSHING, "mekanism", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(MEK_SAWING, "mekanism", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(MEKMM_RECYCLING, "mekmm", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(AA_CRUSHING, "actuallyadditions", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(ENDERIO_CRUSHING, "enderio", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(FD_CUTTING, "farmersdelight", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(IE_CRUSHER, "immersiveengineering", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(IE_SAWMILL, "immersiveengineering", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(IF_CRUSHER, "industrialforegoing", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(MA_REPROCESSOR, "mysticalagriculture", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(ORITECH_PULVERIZER, "oritech", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(ORITECH_GRINDER, "oritech", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(ORITECH_CENTRIFUGE, "oritech", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(NC_MANUFACTORY, "nuclearcraft", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(NC_ISOTOPE_SEPARATOR, "nuclearcraft", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(NC_DECAY_HASTENER, "nuclearcraft", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(NC_ROCK_CRUSHER, "nuclearcraft", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(NC_FUEL_REPROCESSOR, "nuclearcraft", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(NC_EXTRACTOR, "nuclearcraft", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(OCCULTISM_CRUSHING, "occultism", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(OCCULTISM_CRYSTALLIZE, "occultism", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(OCCULTISM_MINER, "occultism", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(APOTHEOSIS_SALVAGING, "apotheosis", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);
        reg(PB_GENE_EXTRACTION, "productivebees", SakuraMachineType.SAKURA_DISINTEGRATOR, SakuraMachineMode.CRUSHING);

        // ==================== 4.7 繁櫻嬗變儀 (Phasor) ====================
        reg(MELTING, null, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID);
        reg(SOLIDIFICATION, null, SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(VAPORIZATION, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.VAPORIZATION);
        reg(CONDENSATION, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.CONDENSATION);
        reg(SUBLIMATION, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SUBLIMATION);
        reg(DEPOSITION, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.DEPOSITION);
        reg(ENTROPY_REACTION_CHAMBER, "ae2cs", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_ENRICHING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_METALLURGIC_INFUSING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_PURIFYING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_INJECTING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_COMPRESSING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_REACTION, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_DISSOLUTION, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_WASHING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_HEAVY_WATER, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_CENTRIFUGING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_ACTIVATING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_NUCLEOSYNTHESIZING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_NUTRITIONAL_LIQUIFIER, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_PIGMENT_EXTRACTING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_PAINTING, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(MEK_CHEMICAL_CONVERSION, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SUBLIMATION);
        reg(MEK_BOILER, "mekanism", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.VAPORIZATION);
        reg(MEK_EXTRAS_ADVANCED_PUMP, "mekanism_extras", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(AA_CANOLA_PRESS, "actuallyadditions", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(AA_FERMENTING, "actuallyadditions", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(IE_COKE_OVEN, "immersiveengineering", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID);
        reg(IE_SQUEEZER, "immersiveengineering", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID);
        reg(IE_FERMENTER, "immersiveengineering", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID);
        reg(IE_BOTTLING_MACHINE, "immersiveengineering", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(IF_FLUID_EXTRACTOR, "industrialforegoing", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID);
        reg(IFE_INFUSER, "industrialforegoingextra", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(ORITECH_COOLER, "oritech", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(ORITECH_CENTRIFUGE_FLUID, "oritech", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(PNC_THERMO_PLANT, "pneumaticcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(PNC_HEAT_FRAME_COOLING, "pneumaticcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(ER_FLUIDIZER_SOLID, "bigreactors", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID);
        reg(ER_FLUIDIZER_SOLID_MIXING, "bigreactors", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID);
        reg(ER_REPROCESSOR, "bigreactors", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(NC_MELTER, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID);
        reg(NC_INGOT_FORMER, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(NC_FLUID_INFUSER, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(NC_CRYSTALLIZER, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(NC_FLUID_ENRICHER, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(NC_SUPERCOOLER, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(NC_IRRADIATOR, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(NC_SUBATOMIC_LIQUIFIER, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID);
        reg(NC_GAS_SCRUBBER, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(NC_FISSION_REACTOR, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(NC_TURBINE, "nuclearcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(EVILCRAFT_BLOOD_INFUSER, "evilcraft", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(PB_BOTTLER, "productivebees", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(AD_ASTRA_CRYO_FREEZING, "ad_astra", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.SOLID_TO_FLUID);
        reg(AD_ASTRA_REFINING, "ad_astra", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);
        reg(AD_ASTRA_OXYGEN_LOADING, "ad_astra", SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID);

        // ==================== 4.8 繁櫻模造儀 (Synthesizer) ====================
        // 13 Mold-like Modules (cut from filled(solidification) via stonecutter; forbidden from decomposition)
        regMulti(NUGGET_MOLD, null, Map.of(
                SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE,
                SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        regMulti(INGOT_MOLD, null, Map.of(
                SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE,
                SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        regMulti(GEM_MOLD, null, Map.of(
                SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE,
                SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        regMulti(BLOCK_MOLD, null, Map.of(
                SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE,
                SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        reg(ROD_MOLD, null, SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        regMulti(BALL_MOLD, null, Map.of(
                SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE,
                SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        reg(PLATE_MOLD, null, SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        reg(GEAR_MOLD, null, SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        reg(UNPACKING_MOLD, null, SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        reg(PACKING_MOLD_2X2, null, SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        reg(PACKING_MOLD_3X3, null, SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        reg(WIRE_MOLD, null, SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        regMulti(COIN_MOLD, null, Map.of(
                SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE,
                SakuraMachineType.SAKURA_PHASOR, SakuraMachineMode.FLUID_TO_SOLID));
        reg(CIRCUIT_CUTTER, "extendedae", SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        reg(CIRCUIT_CUTTER_PLUS, "extendedae_plus", SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        reg(IE_METAL_PRESS, "immersiveengineering", SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        reg(PNC_ASSEMBLY_DRILL, "pneumaticcraft", SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        reg(PNC_ASSEMBLY_LASER, "pneumaticcraft", SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);
        reg(AD_ASTRA_COMPRESSING, "ad_astra", SakuraMachineType.SAKURA_SYNTHESIZER, SakuraMachineMode.INSCRIBE);

        // ==================== 4.9 繁櫻坍縮儀 (Collapsor) ====================
        reg(MATTER_BALL, null, SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE);
        reg(SINGULARITY, null, SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE);
        reg(SINGULARITY_BLOCK, "data_energistics", SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE);
        reg(AVARITIA_COMPRESSOR, "avaritia", SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE);
        reg(EC_COMPRESSOR, "extendedcrafting", SakuraMachineType.SAKURA_COLLAPSOR, SakuraMachineMode.CONDENSE);

        // ==================== 4.10 繁櫻織夢儀 (Dreamweaver) ====================
        reg(CRYSTAL_ASSEMBLER, "extendedae", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CRYSTAL_ASSEMBLER_PLUS, "extendedae_plus", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(ADVANCED_AE_REACTION, "advanced_ae", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(ECO_WORKING_STATION, "neoecoae", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(ECO_LARGE_WORKING_STATION, "neoecoae", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(AE2LT_LIGHTNING_SIMULATION, "ae2lt", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(AE2LT_LIGHTNING_ASSEMBLY, "ae2lt", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(AE2LT_OVERLOAD_PROCESSING, "ae2lt", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(GENESIS_SYNTHESIZER, "appgen", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(DATA_REASSEMBLER, "data_energistics", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(DATA_INTEGRATED_CHARGER, "data_energistics", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(AE2_GVT_GRAVITY_FACTORY, "ae2_gvt", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(MEK_CHEMICAL_INFUSING, "mekanism", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(MEK_SEPARATING, "mekanism", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(MEK_PIGMENT_MIXING, "mekanism", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(MEK_EVAPORATING, "mekanism", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(MEK_SPS, "mekanism", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(MEK_EXTRAS_NAQUADAH_REACTOR, "mekanism_extras", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(ENDERIO_SLICING, "enderio", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(ENDERIO_SOUL_BINDING, "enderio", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_COMPACTING, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_COMPACTING_HEATED, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_COMPACTING_SUPERHEATED, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_MIXING, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_MIXING_HEATED, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_MIXING_SUPERHEATED, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_MILLING, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_CRUSHING, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_SPLASHING, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_HAUNTING, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_POLISHING, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_MECHANICAL_CRAFTING, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(CREATE_SEQUENCED_ASSEMBLY, "create", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(IE_ARC_FURNACE, "immersiveengineering", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(IE_MIXER, "immersiveengineering", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(IE_REFINERY, "immersiveengineering", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(IE_BLUEPRINT, "immersiveengineering", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(IF_DISSOLUTION_CHAMBER, "industrialforegoing", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(IFE_ARCANE_DRAGON_EGG_FORGING, "industrialforegoingextra", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(MA_ENCHANTER, "mysticalagriculture", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        // Multi-fluid inputs / outputs strictly assigned to Sakura Dreamweaver
        reg(ORITECH_REFINERY, "oritech", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(PNC_REFINERY, "pneumaticcraft", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(PNC_FLUID_MIXER, "pneumaticcraft", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(ER_FLUIDIZER_FLUID_MIXING, "bigreactors", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(NC_CHEMICAL_REACTOR, "nuclearcraft", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(NC_CENTRIFUGE, "nuclearcraft", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(NC_ELECTROLYZER, "nuclearcraft", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(NC_LEACHER, "nuclearcraft", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(NC_FUSION_REACTOR, "nuclearcraft", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(NC_HEAT_EXCHANGER, "nuclearcraft", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);

        // ==================== 4.11 繁櫻構築儀 (Sakura Fabricator) ====================
        reg(DRACONIC_FUSION_BASIC, "draconicevolution", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(DRACONIC_FUSION_WYVERN, "draconicevolution", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(DRACONIC_FUSION_DRACONIC, "draconicevolution", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(DRACONIC_FUSION_CHAOTIC, "draconicevolution", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(EC_BASIC_TABLE, "extendedcrafting", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(EC_ADVANCED_TABLE, "extendedcrafting", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(EC_ELITE_TABLE, "extendedcrafting", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(EC_ULTIMATE_TABLE, "extendedcrafting", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(EC_COMBINATION, "extendedcrafting", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(EC_ENDER_CRAFTING, "extendedcrafting", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(EC_FLUX_CRAFTING, "extendedcrafting", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(AVARITIA_SCULK_TABLE, "avaritia", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(AVARITIA_NETHER_TABLE, "avaritia", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(AVARITIA_END_TABLE, "avaritia", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(AVARITIA_EXTREME_TABLE, "avaritia", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(AVARITIA_SMITHING, "avaritia", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(FD_COOKING, "farmersdelight", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(AVARITIA_COOKING, "avaritia_delight", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(MA_INFUSION, "mysticalagriculture", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(MA_AWAKENING, "mysticalagriculture", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(OCCULTISM_RITUAL, "occultism", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(FA_HEPHAESTUS_FORGE_TIER_1, "forbidden_arcanus", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(FA_HEPHAESTUS_FORGE_TIER_2, "forbidden_arcanus", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(FA_HEPHAESTUS_FORGE_TIER_3, "forbidden_arcanus", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(FA_HEPHAESTUS_FORGE_TIER_4, "forbidden_arcanus", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(FA_HEPHAESTUS_FORGE_TIER_5, "forbidden_arcanus", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(ARS_IMBUEMENT, "ars_nouveau", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(ARS_ENCHANTING_APPARATUS, "ars_nouveau", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(APOTHEOSIS_INFUSION, "apotheosis", SakuraMachineType.SAKURA_DREAMWEAVER, SakuraMachineMode.DREAMWEAVING);
        reg(MALUM_SPIRIT_INFUSION, "malum", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(AD_ASTRA_NASA_WORKBENCH, "ad_astra", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(PNC_PRESSURE_CHAMBER, "pneumaticcraft", SakuraMachineType.SAKURA_FABRICATOR, SakuraMachineMode.FUSION_CRAFTING);
        reg(VANILLA_TOOL_RIGHT_CLICK, null, SakuraMachineType.SAKURA_STARBREAKER, SakuraMachineMode.STARBREAKING);
        reg(WAXING, null, SakuraMachineType.SAKURA_STARBREAKER, SakuraMachineMode.STARBREAKING);
    }

    private static void reg(ResourceLocation id, @Nullable String requiredModId, SakuraMachineType machine, SakuraMachineMode mode) {
        regMulti(id, requiredModId, Map.of(machine, mode));
    }

    private static void regMulti(ResourceLocation id, @Nullable String requiredModId, Map<SakuraMachineType, SakuraMachineMode> modes) {
        Set<SakuraMachineType> machineSet = EnumSet.copyOf(modes.keySet());
        GroupInfo info = new GroupInfo(id, requiredModId, Collections.unmodifiableSet(machineSet), Map.copyOf(modes));
        BUILTIN_GROUPS.put(id, info);
        for (SakuraMachineType machine : machineSet) {
            MACHINE_GROUPS.get(machine).add(id);
        }
    }

    // ==================== Stack & Component Helpers ====================

    public static ItemStack createBlank() {
        return new ItemStack(ModItems.BLANK_MODULE.get());
    }

    public static ItemStack createFilled(ResourceLocation recipeGroup) {
        ItemStack stack = new ItemStack(ModItems.FILLED_MODULE.get());
        stack.set(ModDataComponents.RECIPE_GROUP.get(), recipeGroup);
        return stack;
    }

    public static Ingredient ingredientOf(ResourceLocation recipeGroup) {
        return DataComponentIngredient.of(false, createFilled(recipeGroup));
    }

    public static Ingredient ingredientOfBlank() {
        return Ingredient.of(ModItems.BLANK_MODULE.get());
    }

    public static boolean isBlank(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModItems.BLANK_MODULE.get());
    }

    public static boolean isFilled(ItemStack stack) {
        return !stack.isEmpty() && stack.is(ModItems.FILLED_MODULE.get());
    }

    @Nullable
    public static ResourceLocation getRecipeGroup(ItemStack stack) {
        if (!isFilled(stack)) {
            return null;
        }
        return stack.get(ModDataComponents.RECIPE_GROUP.get());
    }

    public static boolean isUnconfiguredFilled(ItemStack stack) {
        return isFilled(stack) && getRecipeGroup(stack) == null;
    }

    public static boolean hasRecipeGroup(ItemStack stack, ResourceLocation expectedGroup) {
        ResourceLocation actual = getRecipeGroup(stack);
        return actual != null && actual.equals(expectedGroup);
    }

    public static boolean isMoldGroup(@Nullable ResourceLocation group) {
        return group != null && ALL_MOLD_GROUPS.contains(group);
    }

    public static boolean isMekanismPhasorGroup(@Nullable ResourceLocation group) {
        return group != null && MEKANISM_PHASOR_GROUPS.contains(group);
    }

    // ==================== Machine Whitelist & Dynamic KJS Groups ====================

    public static void clearDynamicGroups() {
        for (Set<ResourceLocation> set : DYNAMIC_RECIPE_GROUPS.values()) {
            set.clear();
        }
    }

    public static void registerDynamicGroup(SakuraMachineType machine, ResourceLocation group) {
        if (machine == null || group == null) {
            return;
        }
        // Never treat builtin groups, regular registered items (e.g. AE2/Sakura presses, tiny_tnt),
        // or registered fluids as dynamic filled_module recipe_groups.
        if (BUILTIN_GROUPS.containsKey(group) || ModItems.BLANK_MODULE.getId().equals(group)) {
            return;
        }
        if (net.minecraft.core.registries.BuiltInRegistries.ITEM.get(group) != net.minecraft.world.item.Items.AIR) {
            return;
        }
        if (net.minecraft.core.registries.BuiltInRegistries.FLUID.get(group) != net.minecraft.world.level.material.Fluids.EMPTY) {
            return;
        }
        DYNAMIC_RECIPE_GROUPS.get(machine).add(group);
    }

    @Nullable
    public static GroupInfo getInfo(ResourceLocation group) {
        return BUILTIN_GROUPS.get(group);
    }

    public static boolean isGroupAllowedInMachine(SakuraMachineType machine, @Nullable ResourceLocation group) {
        if (group == null) {
            return false;
        }
        GroupInfo info = BUILTIN_GROUPS.get(group);
        if (info != null) {
            return info.machines().contains(machine) && info.isModAvailable();
        }
        // Custom KJS / datapack recipe groups registered for this machine
        return DYNAMIC_RECIPE_GROUPS.get(machine).contains(group);
    }

    public static boolean isGroupForMachineDisplay(SakuraMachineType machine, @Nullable ResourceLocation group) {
        if (group == null) {
            return false;
        }
        GroupInfo info = BUILTIN_GROUPS.get(group);
        if (info != null) {
            return info.machines().contains(machine);
        }
        return DYNAMIC_RECIPE_GROUPS.get(machine).contains(group);
    }

    @Nullable
    public static SakuraMachineMode resolveModeForGroup(SakuraMachineType machine, @Nullable ResourceLocation group) {
        if (group == null) {
            return null;
        }
        GroupInfo info = BUILTIN_GROUPS.get(group);
        if (info != null) {
            return info.modes().get(machine);
        }
        if (DYNAMIC_RECIPE_GROUPS.get(machine).contains(group)) {
            return machine.getDefaultMode();
        }
        return null;
    }

    public static List<ResourceLocation> getAllKnownGroups() {
        Set<ResourceLocation> all = new LinkedHashSet<>(BUILTIN_GROUPS.keySet());
        for (Set<ResourceLocation> dyn : DYNAMIC_RECIPE_GROUPS.values()) {
            all.addAll(dyn);
        }
        return new ArrayList<>(all);
    }

    public static Set<ResourceLocation> getBuiltinGroupsForMachine(SakuraMachineType machine) {
        return Collections.unmodifiableSet(MACHINE_GROUPS.get(machine));
    }

    public static Set<ResourceLocation> getAllBuiltinGroups() {
        return Collections.unmodifiableSet(BUILTIN_GROUPS.keySet());
    }

    public static String getOverrideTranslationKey(ResourceLocation group) {
        return "recipe_group." + SakuraMemorial.MOD_ID + "." + group.getNamespace() + "." + group.getPath();
    }

    private static ResourceLocation sm(String path) {
        return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path);
    }

    private static ResourceLocation rl(String id) {
        return ResourceLocation.parse(id);
    }
}
