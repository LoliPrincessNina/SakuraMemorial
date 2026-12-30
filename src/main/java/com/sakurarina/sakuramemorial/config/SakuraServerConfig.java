package com.sakurarina.sakuramemorial.config;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

/**
 * Server-side configuration ({@code <world>/serverconfig/sakuramemorial-server.toml}).
 * <p>
 * All runtime consumers read volatile baked static fields initialized to legal defaults,
 * NEVER calling {@code ConfigValue#get()} in static initializers or prior to config load.
 */
public final class SakuraServerConfig {

    public static final ModConfigSpec SPEC;

    // ==================== Spec Values ====================

    // [machines]
    private static final ModConfigSpec.IntValue GENERATOR_PASSIVE_AE_PER_TICK;
    private static final ModConfigSpec.IntValue MACHINE_AUTO_IO_INTERVAL_TICKS;
    private static final ModConfigSpec.IntValue GENESIS_OUTPUT_MULTIPLIER;
    private static final ModConfigSpec.IntValue STARBREAKER_MIN_ENERGY_PER_BLOCK;
    private static final ModConfigSpec.BooleanValue STARBREAKER_ENABLE_ANNIHILATION_PLANE;
    private static final ModConfigSpec.BooleanValue STARBREAKER_ENABLE_AE2LT_COMPAT;
    private static final ModConfigSpec.BooleanValue STARBREAKER_ENABLE_AE2GVT_COMPAT;
    private static final ModConfigSpec.BooleanValue STARBREAKER_ENABLE_OMNISEQUENCE_COMPAT;
    private static final ModConfigSpec.BooleanValue STARBREAKER_ENABLE_DATA_ENERGISTICS_COMPAT;

    // [machines.junk_protection]
    private static final ModConfigSpec.BooleanValue JUNK_PROTECTION_ENABLED;
    private static final ModConfigSpec.BooleanValue JUNK_EXCLUDE_TOOLS_AND_ARMOR;
    private static final ModConfigSpec.BooleanValue JUNK_EXCLUDE_CONTAINERS;
    private static final ModConfigSpec.BooleanValue JUNK_EXCLUDE_STORAGE_AND_MODULES;
    private static final ModConfigSpec.BooleanValue JUNK_EXCLUDE_ENCHANTED_OR_NAMED;
    private static final ModConfigSpec.BooleanValue JUNK_EXCLUDE_ENERGY_ITEMS;
    private static final ModConfigSpec.BooleanValue JUNK_EXCLUDE_RARE_ITEMS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> JUNK_EXTRA_BLACKLIST;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> JUNK_EXTRA_WHITELIST;

    // [multiblocks]
    private static final ModConfigSpec.BooleanValue ENABLE_MULTIBLOCK_SPAWN_GUARD;
    private static final ModConfigSpec.IntValue MULTIBLOCK_REVALIDATE_INTERVAL_TICKS;
    private static final ModConfigSpec.IntValue DREAMWAND_MAX_BLOCKS_PER_TICK;

    // [multiblocks.astral_spire]
    private static final ModConfigSpec.BooleanValue SPIRE_INHERIT_BASIC_GENERATOR_FUELS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> SPIRE_SOLID_FUELS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> SPIRE_FLUID_FUELS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> SPIRE_CHEMICAL_FUELS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> SPIRE_COOLANTS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> SPIRE_CHEMICAL_COOLANTS;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> SPIRE_SOLID_COOLANTS;
    private static final ModConfigSpec.BooleanValue SPIRE_COOLANT_BYPRODUCT_BLOCK_WHEN_FULL;
    private static final ModConfigSpec.LongValue SPIRE_BYPRODUCT_AE_THRESHOLD;
    private static final ModConfigSpec.LongValue SPIRE_BYPRODUCT_VOLTAIC_AMOUNT;

    // [multiblocks.wonderland]
    private static final ModConfigSpec.LongValue WONDERLAND_CATALYSIS_RIME_COST;
    private static final ModConfigSpec.IntValue WONDERLAND_CATALYSIS_CONSUME_INTERVAL;
    private static final ModConfigSpec.IntValue WONDERLAND_BYPRODUCT_CRAFT_INTERVAL;
    private static final ModConfigSpec.LongValue WONDERLAND_BYPRODUCT_SAKURA_AMOUNT;

    // [multiblocks.somnium]
    private static final ModConfigSpec.IntValue SOMNIUM_TICK_PUSH_BUDGET_MS;
    private static final ModConfigSpec.IntValue SOMNIUM_CYCLE_PLANNER_TIMEOUT_MS;
    private static final ModConfigSpec.IntValue SOMNIUM_BYPRODUCT_DISPATCH_INTERVAL;
    private static final ModConfigSpec.LongValue SOMNIUM_BYPRODUCT_COSMIC_AMOUNT;

    // [multiblocks.pantheon]
    private static final ModConfigSpec.IntValue PANTHEON_BYPRODUCT_CRAFT_INTERVAL;
    private static final ModConfigSpec.LongValue PANTHEON_BYPRODUCT_DEVOTION_AMOUNT;

    // [multiblocks.mnemosyne]
    private static final ModConfigSpec.IntValue MNEMOSYNE_CHANNELS_PER_UNIT;

    // [equipment]
    private static final ModConfigSpec.IntValue WIRELESS_REFILL_INTERVAL_TICKS;
    private static final ModConfigSpec.DoubleValue WIRELESS_REFILL_PERCENT_PER_PULSE;
    private static final ModConfigSpec.IntValue TOOL_MAX_CHAIN_LIMIT;

    // [equipment.cryo_saber]
    private static final ModConfigSpec.IntValue CRYO_SABER_BURST_COOLDOWN_TICKS;
    private static final ModConfigSpec.IntValue CRYO_SABER_IAIJUTSU_COOLDOWN_TICKS;

    // [equipment.aurora_bow]
    private static final ModConfigSpec.IntValue AURORA_BOW_CRYSTAL_ARROW_COOLDOWN_TICKS;
    private static final ModConfigSpec.IntValue AURORA_BOW_EXPLOSIVE_ARROW_COOLDOWN_TICKS;
    private static final ModConfigSpec.IntValue AURORA_BOW_REBOUND_ARROW_COOLDOWN_TICKS;
    private static final ModConfigSpec.IntValue AURORA_BOW_SKY_ARROW_COOLDOWN_TICKS;

    // [equipment.memorial_riuri]
    private static final ModConfigSpec.IntValue MEMORIAL_RIURI_TOTEM_COOLDOWN_TICKS;
    private static final ModConfigSpec.DoubleValue MEMORIAL_RIURI_DIRECT_DAMAGE_AE_PER_POINT;
    private static final ModConfigSpec.DoubleValue MEMORIAL_RIURI_MAGIC_DAMAGE_AE_PER_POINT;

    // [equipment.memorial_staff]
    private static final ModConfigSpec.ConfigValue<List<? extends String>> MEMORIAL_STAFF_SPECIAL_HARVEST_WHITELIST;

    // [world_and_ae2.annihilation_plane]
    private static final ModConfigSpec.BooleanValue ANNIHILATION_ENABLE_NON_AIR_HARVEST;
    private static final ModConfigSpec.IntValue ANNIHILATION_AIR_HARVEST_INTERVAL_TICKS;
    private static final ModConfigSpec.LongValue ETHEREAL_HAZE_AIR_YIELD;
    private static final ModConfigSpec.LongValue ABYSSAL_DREAD_DEEP_DARK_YIELD;
    private static final ModConfigSpec.LongValue ABYSSAL_DREAD_SOUL_SAND_VALLEY_YIELD;
    private static final ModConfigSpec.LongValue BLIGHT_ICHOR_AIR_YIELD;
    private static final ModConfigSpec.LongValue WEEPING_RIME_PER_COOLANT_MULTIPLIER;
    private static final ModConfigSpec.LongValue WEEPING_RIME_WATER_YIELD;
    private static final ModConfigSpec.LongValue WEEPING_RIME_GLACIAL_AETHER_YIELD;
    private static final ModConfigSpec.LongValue WEEPING_RIME_STELLAR_PERMAFROST_YIELD;
    private static final ModConfigSpec.LongValue WEEPING_RIME_SNOW_BLOCK_YIELD;
    private static final ModConfigSpec.LongValue WEEPING_RIME_ICE_YIELD;
    private static final ModConfigSpec.LongValue WEEPING_RIME_PACKED_ICE_YIELD;
    private static final ModConfigSpec.LongValue WEEPING_RIME_BLUE_ICE_YIELD;
    private static final ModConfigSpec.LongValue WEEPING_RIME_GLACIAL_PRISM_BLOCK_YIELD;
    private static final ModConfigSpec.LongValue VITALITY_PRIMA_FLOWER_YIELD;
    private static final ModConfigSpec.LongValue VITALITY_PRIMA_SAPLING_YIELD;
    private static final ModConfigSpec.LongValue VITALITY_PRIMA_LEAVES_YIELD;
    private static final ModConfigSpec.LongValue CHRONO_ECHO_PER_XP_SOURCE_BLOCK;
    private static final ModConfigSpec.LongValue RADIANT_GLEAM_BASE_PER_LIGHT;

    // [world_and_ae2.budding_crystal]
    private static final ModConfigSpec.IntValue BUDDING_GROWTH_CHANCE;
    private static final ModConfigSpec.IntValue BUDDING_DECAY_CHANCE;

    // [world_and_ae2.cheshire_phase]
    private static final ModConfigSpec.IntValue CHESHIRE_PHASE_MAX_RANGE;

    // [world_and_ae2.queen_castle]
    private static final ModConfigSpec.ConfigValue<List<? extends String>> QUEEN_CASTLE_ALLOWED_ITEMS;

    // [world_and_ae2.infinite_cells]
    private static final ModConfigSpec.ConfigValue<List<? extends String>> EXTRA_INFINITE_RESOURCE_STORAGE_CLASSES;
    private static final ModConfigSpec.ConfigValue<List<? extends String>> EXCLUDE_INFINITE_RESOURCE_STORAGE_CLASSES;

    // ==================== Default Whitelist Lists ====================

    public static final List<String> DEFAULT_SPIRE_SOLID_FUELS = List.of(
            // 15 Direct solid fuels
            "minecraft:dragon_breath|16000|200",
            "minecraft:nether_star|80000|400",
            "sakuramemorial:astral_dust|32000|200",
            "sakuramemorial:astral_ingot|32000|200",
            "sakuramemorial:enlightened_astral_ingot|36000|200",
            "sakuramemorial:enlightened_astral_block|360000|200",
            "sakuramemorial:galvanized_sakura_crystal|64000|400",
            "sakuramemorial:galvanized_sakura_pearl|64000|400",
            "sakuramemorial:galvanized_sakura_ingot|64000|400",
            "sakuramemorial:sakura_memorial_dust|160000|600",
            "sakuramemorial:sakura_memorial_alloy|160000|600",
            "sakuramemorial:sakura_memorial_block|1600000|600",
            "sakuramemorial:miracle_matter|500000|6000",
            "sakuramemorial:fathomless_sigil|4000000|12000",
            "sakuramemorial:genesis_codex|64000000|72000",
            // 35 Cross-mod solid fuels (+ legacy aliases)
            "ae2:charged_certus_quartz_crystal|4000|100",
            "ae2:matter_ball|8000|100",
            "ae2:singularity|96000|600",
            "ae2_gvt:anti_singularity|192000|800",
            "ae2_gvt:chaos_matter|640000|2400",
            "mekanism:pellet_plutonium|96000|400",
            "mekanism:pellet_polonium|160000|600",
            "mekanism:pellet_antimatter|2000000|2400",
            "powah:uraninite|8000|160",
            "powah:uraninite_block|80000|160",
            "powah:crystal_blazing|12000|200",
            "powah:blazing_crystal|12000|200",
            "powah:blazing_crystal_block|120000|200",
            "powah:crystal_niotic|24000|240",
            "powah:niotic_crystal|24000|240",
            "powah:niotic_crystal_block|240000|240",
            "powah:crystal_spirited|40000|300",
            "powah:spirited_crystal|40000|300",
            "powah:spirited_crystal_block|400000|300",
            "powah:crystal_nitro|64000|400",
            "powah:nitro_crystal|64000|400",
            "powah:nitro_crystal_block|640000|400",
            "draconicevolution:draconium_ingot|24000|240",
            "draconicevolution:draconium_block|240000|240",
            "draconicevolution:awakened_draconium_ingot|120000|400",
            "draconicevolution:awakened_draconium_block|1200000|400",
            "draconicevolution:small_chaos_frag|32000|100",
            "draconicevolution:medium_chaos_frag|160000|200",
            "draconicevolution:large_chaos_frag|800000|400",
            "draconicevolution:chaos_shard|3200000|1000",
            "bigreactors:yellorium_ingot|8000|160",
            "bigreactors:yellorium_block|80000|160",
            "bigreactors:blutonium_ingot|16000|200",
            "bigreactors:blutonium_block|160000|200",
            "bigreactors:ludicrite_ingot|32000|300",
            "bigreactors:ludicrite_block|320000|300",
            "bigreactors:ridiculite_ingot|64000|400",
            "bigreactors:ridiculite_block|640000|400",
            "bigreactors:inanite_ingot|128000|500",
            "bigreactors:inanite_block|1280000|500",
            "bigreactors:insanite_ingot|256000|600",
            "bigreactors:insanite_block|2560000|600"
    );

    public static final List<String> DEFAULT_SPIRE_FLUID_FUELS = List.of(
            // 5 Direct fluid fuels
            "sakuramemorial:magma|4000|100|100",
            "sakuramemorial:molten_sakura|20000|160|90",
            "sakuramemorial:molten_astral|45000|200|90",
            "sakuramemorial:molten_sakura_memorial|200000|600|90",
            "sakuramemorial:liquid_memory|320000|800|100",
            // 24 Cross-mod fluid fuels (+ source aliases)
            "bigreactors:yellorium|10000|16|100",
            "bigreactors:yellorium_still|10000|16|100",
            "bigreactors:yellorium_source|10000|16|100",
            "bigreactors:blutonium|20000|20|100",
            "bigreactors:blutonium_still|20000|20|100",
            "bigreactors:blutonium_source|20000|20|100",
            "bigreactors:ludicrite|40000|30|100",
            "bigreactors:ludicrite_still|40000|30|100",
            "bigreactors:ludicrite_source|40000|30|100",
            "bigreactors:ridiculite|80000|40|100",
            "bigreactors:ridiculite_still|80000|40|100",
            "bigreactors:ridiculite_source|80000|40|100",
            "bigreactors:inanite|160000|50|100",
            "bigreactors:inanite_still|160000|50|100",
            "bigreactors:inanite_source|160000|50|100",
            "bigreactors:insanite|320000|60|100",
            "bigreactors:insanite_still|320000|60|100",
            "bigreactors:insanite_source|320000|60|100",
            "industrialforegoing:biofuel|5000|100|100",
            "industrialforegoing:ether_gas|48000|200|100",
            "immersiveengineering:plant_oil|2500|80|100",
            "immersiveengineering:plantoil|2500|80|100",
            "immersiveengineering:ethanol|4000|100|100",
            "immersiveengineering:biodiesel|8000|100|100",
            "ad_astra:fuel|12000|120|100",
            "ad_astra:cryo_fuel|32000|200|100",
            "oritech:still_biofuel|5000|100|100",
            "oritech:biofuel|5000|100|100",
            "oritech:still_fuel|12000|120|100",
            "oritech:fuel|12000|120|100",
            "oritech:still_turbofuel|24000|160|100",
            "oritech:turbofuel|24000|160|100",
            "pneumaticcraft:oil|2000|80|100",
            "pneumaticcraft:ethanol|4000|100|100",
            "pneumaticcraft:biodiesel|8000|100|100",
            "pneumaticcraft:diesel|10000|120|100",
            "pneumaticcraft:kerosene|12000|120|100",
            "pneumaticcraft:gasoline|16000|140|100",
            "pneumaticcraft:lpg|20000|160|100"
    );

    public static final List<String> DEFAULT_SPIRE_CHEMICAL_FUELS = List.of(
            "mekanismgenerators:deuterium|16000|80|100",
            "mekanismgenerators:tritium|16000|80|100",
            "mekanism:fissile_fuel|32000|100|100",
            "mekanismgenerators:fusion_fuel|64000|160|100",
            "mekanism:plutonium|108000|40|100",
            "mekanism:polonium|180000|60|100",
            "mekanism:antimatter|2200000|240|100"
    );

    public static final List<String> DEFAULT_SPIRE_COOLANTS = List.of(
            "minecraft:water|1|1|1|1.5|chemical:mekanism:steam|1",
            "sakuramemorial:powder_snow|1|1|1|4.0",
            "sakuramemorial:glacial_aether|2|1|1|16.0",
            "sakuramemorial:liquid_memory|2|5|25|24.0",
            "neoecoae:cryotheum_solution|3|10|50|32.0",
            "sakuramemorial:stellar_permafrost|3|20|125|64.0"
    );

    public static final List<String> DEFAULT_SPIRE_CHEMICAL_COOLANTS = List.of(
            "mekanism:oxygen|1|1|2|2.0",
            "mekanism:chlorine|1|1|2|2.25",
            "mekanism:brine|1|1|2|2.5",
            "mekanism:lithium|1|1|2|3.0",
            "mekanismelements:nitrogen|1|1|2|3.5",
            "mekanismelements:ammonia|2|1|4|8.0",
            "mekanism:sodium|2|1|5|12.0|chemical:mekanism:superheated_sodium|5",
            "mekmm:unstable_dimensional_gas|2|2|10|24.0",
            "mekanismelements:helium|3|5|25|48.0|chemical:mekanismelements:superheated_helium|25",
            "mekmm:uu_matter|3|10|25|56.0"
    );

    public static final List<String> DEFAULT_SPIRE_SOLID_COOLANTS = List.of(
            "minecraft:snow|1|20|1|0.25",
            "minecraft:snowball|1|20|1|1.25",
            "minecraft:snow_block|1|40|1|2.0",
            "minecraft:ice|1|40|1|2.5",
            "minecraft:packed_ice|1|60|1|3.0",
            "ad_astra:ice_shard|1|60|1|3.25",
            "minecraft:blue_ice|1|80|1|3.5",
            "powah:dry_ice|2|40|1|10.0",
            "neoecoae:cryotheum|2|40|1|10.0",
            "nuclearcraft:supercold_ice_block|2|40|1|12.0",
            "sakuramemorial:glacial_prism_block|2|60|1|14.0",
            "neoecoae:cryotheum_crystal|2|60|1|14.0",
            "neoecoprototype:cryotheum_ice_cream_block|2|60|1|16.0"
    );

    public static final List<String> DEFAULT_QUEEN_CASTLE_ALLOWED_ITEMS = List.of(
            "explorerscompass:explorerscompass",
            "naturescompass:naturescompass"
    );

    public static final List<String> DEFAULT_MEMORIAL_STAFF_WHITELIST = List.of(
            // Vanilla (7)
            "minecraft:bedrock",
            "minecraft:reinforced_deepslate",
            "minecraft:end_portal_frame",
            "minecraft:spawner",
            "minecraft:trial_spawner",
            "minecraft:vault",
            "minecraft:budding_amethyst",
            // Sakura Memorial budding crystals (4)
            "sakuramemorial:damaged_budding_sakura_crystal",
            "sakuramemorial:chipped_budding_sakura_crystal",
            "sakuramemorial:flawed_budding_sakura_crystal",
            "sakuramemorial:flawless_budding_sakura_crystal",
            // Cross-mod unbreakable / special blocks (5)
            "ae2lt:firmament_conversion_core",
            "evilcraft:environmental_accumulator",
            "malum:void_conduit",
            "malum:weeping_well_center",
            "apotheosis:boss_spawner"
    );

    // ==================== Baked Runtime Cache (Initialized to Legal Defaults) ====================

    private static volatile int generatorPassiveAePerTick = 100;
    private static volatile int machineAutoIoIntervalTicks = 5;
    private static volatile int genesisOutputMultiplier = 4;
    private static volatile int starbreakerMinEnergyPerBlock = 10;
    private static volatile boolean starbreakerEnableAnnihilationPlane = true;
    private static volatile boolean starbreakerEnableAe2LtCompat = true;
    private static volatile boolean starbreakerEnableAe2GvtCompat = true;
    private static volatile boolean starbreakerEnableOmnisequenceCompat = true;
    private static volatile boolean starbreakerEnableDataEnergisticsCompat = true;

    private static volatile boolean junkProtectionEnabled = true;
    private static volatile boolean junkExcludeToolsAndArmor = true;
    private static volatile boolean junkExcludeContainers = true;
    private static volatile boolean junkExcludeStorageAndModules = true;
    private static volatile boolean junkExcludeEnchantedOrNamed = true;
    private static volatile boolean junkExcludeEnergyItems = true;
    private static volatile boolean junkExcludeRareItems = true;
    private static volatile java.util.Set<net.minecraft.resources.ResourceLocation> junkExtraBlacklistIds = java.util.Set.of();
    private static volatile java.util.Set<net.minecraft.resources.ResourceLocation> junkExtraBlacklistTags = java.util.Set.of();
    private static volatile java.util.Set<net.minecraft.resources.ResourceLocation> junkExtraWhitelistIds = java.util.Set.of();
    private static volatile java.util.Set<net.minecraft.resources.ResourceLocation> junkExtraWhitelistTags = java.util.Set.of();

    private static volatile boolean enableMultiblockSpawnGuard = true;
    private static volatile int multiblockRevalidateIntervalTicks = 80;
    private static volatile int dreamwandMaxBlocksPerTick = 256;

    private static volatile boolean spireInheritBasicGeneratorFuels = true;
    private static volatile List<ConfigSanitizer.ParsedSolidFuel> spireSolidFuels =
            ConfigSanitizer.parseSolidFuels(DEFAULT_SPIRE_SOLID_FUELS);
    private static volatile List<ConfigSanitizer.ParsedFluidFuel> spireFluidFuels =
            ConfigSanitizer.parseFluidFuels(DEFAULT_SPIRE_FLUID_FUELS);
    private static volatile List<ConfigSanitizer.ParsedChemicalFuel> spireChemicalFuels =
            ConfigSanitizer.parseChemicalFuels(DEFAULT_SPIRE_CHEMICAL_FUELS);
    private static volatile List<ConfigSanitizer.ParsedCoolant> spireCoolants =
            ConfigSanitizer.parseCoolants(DEFAULT_SPIRE_COOLANTS);
    private static volatile List<ConfigSanitizer.ParsedCoolant> spireChemicalCoolants =
            ConfigSanitizer.parseChemicalCoolants(DEFAULT_SPIRE_CHEMICAL_COOLANTS);
    private static volatile List<ConfigSanitizer.ParsedCoolant> spireSolidCoolants =
            ConfigSanitizer.parseSolidCoolants(DEFAULT_SPIRE_SOLID_COOLANTS);
    private static volatile boolean spireCoolantByproductBlockWhenFull = false;
    private static volatile long spireByproductAeThreshold = 16_000_000L;
    private static volatile long spireByproductVoltaicAmount = 1_000L;

    private static volatile long wonderlandCatalysisRimeCost = 100L;
    private static volatile int wonderlandCatalysisConsumeInterval = 1;
    private static volatile int wonderlandByproductCraftInterval = 64;
    private static volatile long wonderlandByproductSakuraAmount = 1_000L;

    private static volatile int somniumTickPushBudgetMs = 25;
    private static volatile int somniumCyclePlannerTimeoutMs = 200;
    private static volatile int somniumByproductDispatchInterval = 64;
    private static volatile long somniumByproductCosmicAmount = 1_000L;

    private static volatile int pantheonByproductCraftInterval = 32;
    private static volatile long pantheonByproductDevotionAmount = 1_000L;

    private static volatile int mnemosyneChannelsPerUnit = 32;

    private static volatile int wirelessRefillIntervalTicks = 10;
    private static volatile double wirelessRefillPercentPerPulse = 1.5625;
    private static volatile int toolMaxChainLimit = 1_024;

    private static volatile int cryoSaberBurstCooldownTicks = 100;
    private static volatile int cryoSaberIaijutsuCooldownTicks = 100;

    private static volatile int auroraBowCrystalArrowCooldownTicks = 12;
    private static volatile int auroraBowExplosiveArrowCooldownTicks = 100;
    private static volatile int auroraBowReboundArrowCooldownTicks = 100;
    private static volatile int auroraBowSkyArrowCooldownTicks = 100;

    private static volatile int memorialRiuriTotemCooldownTicks = 900;
    private static volatile double memorialRiuriDirectDamageAePerPoint = 16_000.0;
    private static volatile double memorialRiuriMagicDamageAePerPoint = 256_000.0;

    private static volatile ConfigSanitizer.ParsedBlockWhitelist memorialStaffSpecialHarvestWhitelist =
            ConfigSanitizer.parseBlockWhitelist(DEFAULT_MEMORIAL_STAFF_WHITELIST, "equipment.memorial_staff.specialHarvestWhitelist");

    private static volatile boolean annihilationEnableNonAirHarvest = true;
    private static volatile int annihilationAirHarvestIntervalTicks = 200;
    private static volatile long etherealHazeAirYield = 250L;
    private static volatile long abyssalDreadDeepDarkYield = 400L;
    private static volatile long abyssalDreadSoulSandValleyYield = 100L;
    private static volatile long blightIchorAirYield = 250L;
    private static volatile long weepingRimePerCoolantMultiplier = 16L;
    private static volatile long weepingRimeWaterYield = 20L;
    private static volatile long weepingRimeGlacialAetherYield = 200L;
    private static volatile long weepingRimeStellarPermafrostYield = 1_000L;
    private static volatile long weepingRimeSnowBlockYield = 25L;
    private static volatile long weepingRimeIceYield = 50L;
    private static volatile long weepingRimePackedIceYield = 100L;
    private static volatile long weepingRimeBlueIceYield = 250L;
    private static volatile long weepingRimeGlacialPrismBlockYield = 1_600L;
    private static volatile long vitalityPrimaFlowerYield = 100L;
    private static volatile long vitalityPrimaSaplingYield = 80L;
    private static volatile long vitalityPrimaLeavesYield = 40L;
    private static volatile long chronoEchoPerXpSourceBlock = 50L;
    private static volatile long radiantGleamBasePerLight = 10L;

    private static volatile int buddingGrowthChance = 5;
    private static volatile int buddingDecayChance = 12;
    private static volatile int cheshirePhaseMaxRange = 32;
    private static volatile java.util.Set<net.minecraft.resources.ResourceLocation> queenCastleAllowedItemIds =
            parseIdOrTagSet(DEFAULT_QUEEN_CASTLE_ALLOWED_ITEMS, false);
    private static volatile java.util.Set<net.minecraft.resources.ResourceLocation> queenCastleAllowedItemTags =
            parseIdOrTagSet(DEFAULT_QUEEN_CASTLE_ALLOWED_ITEMS, true);

    private static volatile List<String> extraInfiniteResourceStorageClasses = List.of();
    private static volatile List<String> excludeInfiniteResourceStorageClasses = List.of();

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        // ==================== [machines] ====================
        b.translation("sakuramemorial.configuration.machines").push("machines");
        GENERATOR_PASSIVE_AE_PER_TICK = b
                .comment("Passive AE/t generated by the Sakura Generator without fuel (0 disables passive generation).")
                .translation("sakuramemorial.configuration.machines.generatorPassiveAePerTick")
                .defineInRange("generatorPassiveAePerTick", 100, 0, 1_000_000);
        MACHINE_AUTO_IO_INTERVAL_TICKS = b
                .comment("Interval in ticks between single-block Sakura machine automatic I/O cycles.")
                .translation("sakuramemorial.configuration.machines.machineAutoIoIntervalTicks")
                .defineInRange("machineAutoIoIntervalTicks", 5, 1, 200);
        GENESIS_OUTPUT_MULTIPLIER = b
                .comment("Output multiplier applied by Genesis Speed Cards and Genesis Speed Units (1 disables multiplication).")
                .translation("sakuramemorial.configuration.machines.genesisOutputMultiplier")
                .defineInRange("genesisOutputMultiplier", 4, 1, 64);
        STARBREAKER_MIN_ENERGY_PER_BLOCK = b
                .comment("Minimum AE energy consumed per simulated block mined by the Sakura Starbreaker.")
                .translation("sakuramemorial.configuration.machines.starbreakerMinEnergyPerBlock")
                .defineInRange("starbreakerMinEnergyPerBlock", 10, 1, Integer.MAX_VALUE);
        STARBREAKER_ENABLE_ANNIHILATION_PLANE = b
                .comment("Allow Sakura Starbreaker with an ME Annihilation Plane + AE Output Card to harvest Sakura AE Keys, Sky Dust, and Astral Dust.")
                .translation("sakuramemorial.configuration.machines.starbreakerEnableAnnihilationPlane")
                .define("starbreakerEnableAnnihilationPlane", true);
        STARBREAKER_ENABLE_AE2LT_COMPAT = b
                .comment("Allow Sakura Starbreaker compatibility with AE2 Lightning Tech (Firmament Dust, Floating Matter, and Lightning Collector).")
                .translation("sakuramemorial.configuration.machines.starbreakerEnableAe2LtCompat")
                .define("starbreakerEnableAe2LtCompat", true);
        STARBREAKER_ENABLE_AE2GVT_COMPAT = b
                .comment("Allow Sakura Starbreaker compatibility with AE2 Gravity Tech (Graviton Collector with Black Hole / White Hole).")
                .translation("sakuramemorial.configuration.machines.starbreakerEnableAe2GvtCompat")
                .define("starbreakerEnableAe2GvtCompat", true);
        STARBREAKER_ENABLE_OMNISEQUENCE_COMPAT = b
                .comment("Allow Sakura Starbreaker compatibility with Omnisequence Transfinite (Star Sea Calculation Mainframe -> Star Signal Flow).")
                .translation("sakuramemorial.configuration.machines.starbreakerEnableOmnisequenceCompat")
                .define("starbreakerEnableOmnisequenceCompat", true);
        STARBREAKER_ENABLE_DATA_ENERGISTICS_COMPAT = b
                .comment("Allow Sakura Starbreaker compatibility with Data Energistics (Data Extractor, Data Sanctum, and bonus Binary drops from Digitalized Meteorite / Residual Data Ore).")
                .translation("sakuramemorial.configuration.machines.starbreakerEnableDataEnergisticsCompat")
                .define("starbreakerEnableDataEnergisticsCompat", true);

        // [machines.junk_protection]
        b.translation("sakuramemorial.configuration.machines.junk_protection").push("junk_protection");
        JUNK_PROTECTION_ENABLED = b
                .comment("Master switch for protecting valuable items from being consumed as junk by Sakura Collapsor (Matter Ball) and Sakura Starbreaker (Graviton Collector / Data Sanctum).")
                .translation("sakuramemorial.configuration.machines.junk_protection.enabled")
                .define("enabled", true);
        JUNK_EXCLUDE_TOOLS_AND_ARMOR = b
                .comment("Prevent tools, armor, weapons, equipables, Curios, and damageable gear from being consumed as junk.")
                .translation("sakuramemorial.configuration.machines.junk_protection.excludeToolsAndArmor")
                .define("excludeToolsAndArmor", true);
        JUNK_EXCLUDE_CONTAINERS = b
                .comment("Prevent container items carrying an inventory or bundle contents (Shulker Boxes, Bundles, Backpacks, etc.) from being consumed as junk.")
                .translation("sakuramemorial.configuration.machines.junk_protection.excludeContainers")
                .define("excludeContainers", true);
        JUNK_EXCLUDE_STORAGE_AND_MODULES = b
                .comment("Prevent AE2 storage cells, encoded patterns, network tools, Sakura Memorial modules, and multiblock cores/units from being consumed as junk.")
                .translation("sakuramemorial.configuration.machines.junk_protection.excludeStorageAndModules")
                .define("excludeStorageAndModules", true);
        JUNK_EXCLUDE_ENCHANTED_OR_NAMED = b
                .comment("Prevent enchanted items, enchanted books, and custom-named items from being consumed as junk.")
                .translation("sakuramemorial.configuration.machines.junk_protection.excludeEnchantedOrNamed")
                .define("excludeEnchantedOrNamed", true);
        JUNK_EXCLUDE_ENERGY_ITEMS = b
                .comment("Prevent FE or AE rechargeable / energy-storing items from being consumed as junk.")
                .translation("sakuramemorial.configuration.machines.junk_protection.excludeEnergyItems")
                .define("excludeEnergyItems", true);
        JUNK_EXCLUDE_RARE_ITEMS = b
                .comment("Prevent items with RARE or EPIC rarity (e.g. Nether Star, Dragon Egg, Beacon, Enchanted Golden Apple, endgame cores) from being consumed as junk.")
                .translation("sakuramemorial.configuration.machines.junk_protection.excludeRareItems")
                .define("excludeRareItems", true);
        JUNK_EXTRA_BLACKLIST = b
                .comment("Additional item IDs (e.g. 'minecraft:nether_star') or item tags prefixed with '#' (e.g. '#c:gems/diamond') that are NEVER consumed as junk.")
                .translation("sakuramemorial.configuration.machines.junk_protection.extraBlacklist")
                .defineListAllowEmpty("extraBlacklist", List.of(), () -> "", o -> o instanceof String);
        JUNK_EXTRA_WHITELIST = b
                .comment("Override list of item IDs or '#tag' entries that are ALLOWED to be consumed as junk even if matched by a protection category above.")
                .translation("sakuramemorial.configuration.machines.junk_protection.extraWhitelist")
                .defineListAllowEmpty("extraWhitelist", List.of(), () -> "", o -> o instanceof String);
        b.pop();
        b.pop();

        // ==================== [multiblocks] ====================
        b.translation("sakuramemorial.configuration.multiblocks").push("multiblocks");
        ENABLE_MULTIBLOCK_SPAWN_GUARD = b
                .comment("Whether formed endgame multiblocks block hostile mob spawns inside their footprint.")
                .translation("sakuramemorial.configuration.multiblocks.enableMultiblockSpawnGuard")
                .define("enableMultiblockSpawnGuard", true);
        MULTIBLOCK_REVALIDATE_INTERVAL_TICKS = b
                .comment("Interval in ticks between periodic multiblock structure revalidations.")
                .translation("sakuramemorial.configuration.multiblocks.multiblockRevalidateIntervalTicks")
                .defineInRange("multiblockRevalidateIntervalTicks", 80, 20, 1_200);
        DREAMWAND_MAX_BLOCKS_PER_TICK = b
                .comment("Maximum blocks placed or dismantled per tick per active Dreamwand construction task.")
                .translation("sakuramemorial.configuration.multiblocks.dreamwandMaxBlocksPerTick")
                .defineInRange("dreamwandMaxBlocksPerTick", 256, 1, 2_048);

        // [multiblocks.astral_spire]
        b.translation("sakuramemorial.configuration.multiblocks.astral_spire").push("astral_spire");
        SPIRE_INHERIT_BASIC_GENERATOR_FUELS = b
                .comment("Whether Astral Convergence Spire also inherits basic Sakura Generator solid/fluid fuels.")
                .translation("sakuramemorial.configuration.multiblocks.astral_spire.inheritBasicGeneratorFuels")
                .define("inheritBasicGeneratorFuels", true);
        SPIRE_SOLID_FUELS = b
                .comment("Astral Spire solid fuel whitelist. Format: \"modid:item_id|baseAePerTick|burnTicks\"")
                .translation("sakuramemorial.configuration.multiblocks.astral_spire.solidFuels")
                .defineListAllowEmpty("solidFuels", () -> DEFAULT_SPIRE_SOLID_FUELS, () -> "", o -> o instanceof String);
        SPIRE_FLUID_FUELS = b
                .comment("Astral Spire fluid fuel whitelist. Format: \"modid:fluid_id|baseAePerTick|burnTicksPerUnit|unitMb\"")
                .translation("sakuramemorial.configuration.multiblocks.astral_spire.fluidFuels")
                .defineListAllowEmpty("fluidFuels", () -> DEFAULT_SPIRE_FLUID_FUELS, () -> "", o -> o instanceof String);
        SPIRE_CHEMICAL_FUELS = b
                .comment("Astral Spire Mekanism chemical fuel whitelist. Format: \"modid:chemical_id|baseAePerTick|burnTicksPerUnit|unitMb\"")
                .translation("sakuramemorial.configuration.multiblocks.astral_spire.chemicalFuels")
                .defineListAllowEmpty("chemicalFuels", () -> DEFAULT_SPIRE_CHEMICAL_FUELS, () -> "", o -> o instanceof String);
        SPIRE_COOLANTS = b
                .comment("Astral Spire fluid coolant whitelist. Format: \"modid:fluid_id|tier(1-3)|intervalTicks|mbPerInterval|multiplier\" or with optional byproduct \"...|fluid:modid:id|byproductMb\" / \"...|chemical:modid:id|byproductMb\"")
                .translation("sakuramemorial.configuration.multiblocks.astral_spire.coolants")
                .defineListAllowEmpty("coolants", () -> DEFAULT_SPIRE_COOLANTS, () -> "", o -> o instanceof String);
        SPIRE_CHEMICAL_COOLANTS = b
                .comment("Astral Spire Mekanism chemical coolant whitelist. Format: \"modid:chemical_id|tier(1-3)|intervalTicks|mbPerInterval|multiplier\" or with optional byproduct \"...|chemical:modid:id|byproductMb\" / \"...|fluid:modid:id|byproductMb\"")
                .translation("sakuramemorial.configuration.multiblocks.astral_spire.chemicalCoolants")
                .defineListAllowEmpty("chemicalCoolants", () -> DEFAULT_SPIRE_CHEMICAL_COOLANTS, () -> "", o -> o instanceof String);
        SPIRE_SOLID_COOLANTS = b
                .comment("Astral Spire solid coolant whitelist. Format: \"modid:item_id|tier(1-3)|intervalTicks|countPerInterval|multiplier\" or with optional byproduct \"...|fluid:modid:id|byproductMb\" / \"...|chemical:modid:id|byproductMb\"")
                .translation("sakuramemorial.configuration.multiblocks.astral_spire.solidCoolants")
                .defineListAllowEmpty("solidCoolants", () -> DEFAULT_SPIRE_SOLID_COOLANTS, () -> "", o -> o instanceof String);
        SPIRE_COOLANT_BYPRODUCT_BLOCK_WHEN_FULL = b
                .comment("If true, a coolant with a byproduct stops operating when its byproduct output tank is full (unless an Upload Unit can export it to ME). If false (default), excess byproduct is discarded and cooling continues.")
                .translation("sakuramemorial.configuration.multiblocks.astral_spire.coolantByproductBlockWhenFull")
                .define("coolantByproductBlockWhenFull", false);
        SPIRE_BYPRODUCT_AE_THRESHOLD = b
                .comment("Amount of AE generated required to produce one Voltaic Surge byproduct cycle in Astral Convergence Spire.")
                .translation("sakuramemorial.configuration.multiblocks.astral_spire.byproductAeThreshold")
                .defineInRange("byproductAeThreshold", 16_000_000L, 1_000L, 1_000_000_000_000L);
        SPIRE_BYPRODUCT_VOLTAIC_AMOUNT = b
                .comment("Amount of Voltaic Surge produced per byproduct cycle in Astral Convergence Spire (0 disables).")
                .translation("sakuramemorial.configuration.multiblocks.astral_spire.byproductVoltaicAmount")
                .defineInRange("byproductVoltaicAmount", 1_000L, 0L, 1_000_000L);
        b.pop();

        // [multiblocks.wonderland]
        b.translation("sakuramemorial.configuration.multiblocks.wonderland").push("wonderland");
        WONDERLAND_CATALYSIS_RIME_COST = b
                .comment("Amount of Weeping Rime consumed per catalysis consumption cycle in Sakura Wonderland (0 disables catalysis).")
                .translation("sakuramemorial.configuration.multiblocks.wonderland.catalysisRimeCost")
                .defineInRange("catalysisRimeCost", 100L, 0L, 1_000_000L);
        WONDERLAND_CATALYSIS_CONSUME_INTERVAL = b
                .comment("Number of catalyzed crafts between each Weeping Rime consumption in Sakura Wonderland.")
                .translation("sakuramemorial.configuration.multiblocks.wonderland.catalysisConsumeInterval")
                .defineInRange("catalysisConsumeInterval", 1, 1, 10_000);
        WONDERLAND_BYPRODUCT_CRAFT_INTERVAL = b
                .comment("Number of completed crafts required to produce one Sakura Memorial byproduct in Sakura Wonderland.")
                .translation("sakuramemorial.configuration.multiblocks.wonderland.byproductCraftInterval")
                .defineInRange("byproductCraftInterval", 64, 1, 10_000);
        WONDERLAND_BYPRODUCT_SAKURA_AMOUNT = b
                .comment("Amount of Sakura Memorial produced per byproduct cycle (0 disables byproduct generation).")
                .translation("sakuramemorial.configuration.multiblocks.wonderland.byproductSakuraAmount")
                .defineInRange("byproductSakuraAmount", 1_000L, 0L, 1_000_000L);
        b.pop();

        // [multiblocks.somnium]
        b.translation("sakuramemorial.configuration.multiblocks.somnium").push("somnium");
        SOMNIUM_TICK_PUSH_BUDGET_MS = b
                .comment("Per-tick time budget (ms) for Somnium Planisphere sub-CPU pattern pushing.")
                .translation("sakuramemorial.configuration.multiblocks.somnium.tickPushBudgetMs")
                .defineInRange("tickPushBudgetMs", 25, 1, 100);
        SOMNIUM_CYCLE_PLANNER_TIMEOUT_MS = b
                .comment("Time budget (ms) for Somnium Planisphere cyclic crafting plan calculation.")
                .translation("sakuramemorial.configuration.multiblocks.somnium.cyclePlannerTimeoutMs")
                .defineInRange("cyclePlannerTimeoutMs", 200, 10, 5_000);
        SOMNIUM_BYPRODUCT_DISPATCH_INTERVAL = b
                .comment("Number of dispatched pattern ingredient sets required to produce one Cosmic Reverie byproduct cycle in Somnium Planisphere.")
                .translation("sakuramemorial.configuration.multiblocks.somnium.byproductDispatchInterval")
                .defineInRange("byproductDispatchInterval", 64, 1, 10_000);
        SOMNIUM_BYPRODUCT_COSMIC_AMOUNT = b
                .comment("Amount of Cosmic Reverie produced per byproduct cycle in Somnium Planisphere (0 disables).")
                .translation("sakuramemorial.configuration.multiblocks.somnium.byproductCosmicAmount")
                .defineInRange("byproductCosmicAmount", 1_000L, 0L, 1_000_000L);
        b.pop();

        // [multiblocks.pantheon]
        b.translation("sakuramemorial.configuration.multiblocks.pantheon").push("pantheon");
        PANTHEON_BYPRODUCT_CRAFT_INTERVAL = b
                .comment("Number of completed recipe crafts required to produce one Mortal Devotion byproduct cycle in Permafrost Pantheon.")
                .translation("sakuramemorial.configuration.multiblocks.pantheon.byproductCraftInterval")
                .defineInRange("byproductCraftInterval", 32, 1, 10_000);
        PANTHEON_BYPRODUCT_DEVOTION_AMOUNT = b
                .comment("Amount of Mortal Devotion produced per byproduct cycle in Permafrost Pantheon (0 disables).")
                .translation("sakuramemorial.configuration.multiblocks.pantheon.byproductDevotionAmount")
                .defineInRange("byproductDevotionAmount", 1_000L, 0L, 1_000_000L);
        b.pop();

        // [multiblocks.mnemosyne]
        b.translation("sakuramemorial.configuration.multiblocks.mnemosyne").push("mnemosyne");
        MNEMOSYNE_CHANNELS_PER_UNIT = b
                .comment("AE2 channel capacity provided by each Mnemosyne Athenaeum Channel Unit.")
                .translation("sakuramemorial.configuration.multiblocks.mnemosyne.channelsPerUnit")
                .defineInRange("channelsPerUnit", 32, 1, 512);
        b.pop();

        b.pop(); // end [multiblocks]

        // ==================== [equipment] ====================
        b.translation("sakuramemorial.configuration.equipment").push("equipment");
        WIRELESS_REFILL_INTERVAL_TICKS = b
                .comment("Interval in ticks between wireless ME energy/fluid refill pulses for bound Sakura gear.")
                .translation("sakuramemorial.configuration.equipment.wirelessRefillIntervalTicks")
                .defineInRange("wirelessRefillIntervalTicks", 10, 1, 200);
        WIRELESS_REFILL_PERCENT_PER_PULSE = b
                .comment("Percentage of an item's maximum AE/fluid capacity refilled per wireless pulse (100.0 = instant full).")
                .translation("sakuramemorial.configuration.equipment.wirelessRefillPercentPerPulse")
                .defineInRange("wirelessRefillPercentPerPulse", 1.5625, 0.01, 100.0);
        TOOL_MAX_CHAIN_LIMIT = b
                .comment("Global maximum chain-operation block count for Cosmilite Omni-Tool, Memorial Staff, and Sakura Memory Card.")
                .translation("sakuramemorial.configuration.equipment.toolMaxChainLimit")
                .defineInRange("toolMaxChainLimit", 1_024, 1, 4_096);

        // [equipment.cryo_saber]
        b.translation("sakuramemorial.configuration.equipment.cryo_saber").push("cryo_saber");
        CRYO_SABER_BURST_COOLDOWN_TICKS = b
                .comment("Cooldown in ticks for Cryo-Saber Frost Burst (Shift + Right-Click).")
                .translation("sakuramemorial.configuration.equipment.cryo_saber.burstCooldownTicks")
                .defineInRange("burstCooldownTicks", 100, 0, 6_000);
        CRYO_SABER_IAIJUTSU_COOLDOWN_TICKS = b
                .comment("Cooldown in ticks for Cryo-Saber Frost Iaijutsu (Right-Click).")
                .translation("sakuramemorial.configuration.equipment.cryo_saber.iaijutsuCooldownTicks")
                .defineInRange("iaijutsuCooldownTicks", 100, 0, 6_000);
        b.pop();

        // [equipment.aurora_bow]
        b.translation("sakuramemorial.configuration.equipment.aurora_bow").push("aurora_bow");
        AURORA_BOW_CRYSTAL_ARROW_COOLDOWN_TICKS = b
                .comment("Cooldown in ticks for Aurora Bow Crystal Arrow (Left-Click).")
                .translation("sakuramemorial.configuration.equipment.aurora_bow.crystalArrowCooldownTicks")
                .defineInRange("crystalArrowCooldownTicks", 12, 0, 6_000);
        AURORA_BOW_EXPLOSIVE_ARROW_COOLDOWN_TICKS = b
                .comment("Cooldown in ticks for Aurora Bow Explosive Arrow (Short Right-Click).")
                .translation("sakuramemorial.configuration.equipment.aurora_bow.explosiveArrowCooldownTicks")
                .defineInRange("explosiveArrowCooldownTicks", 100, 0, 6_000);
        AURORA_BOW_REBOUND_ARROW_COOLDOWN_TICKS = b
                .comment("Cooldown in ticks for Aurora Bow Rebound Arrow (Shift + Right-Click).")
                .translation("sakuramemorial.configuration.equipment.aurora_bow.reboundArrowCooldownTicks")
                .defineInRange("reboundArrowCooldownTicks", 100, 0, 6_000);
        AURORA_BOW_SKY_ARROW_COOLDOWN_TICKS = b
                .comment("Cooldown in ticks for Aurora Bow Sky Arrow Barrage (Long Right-Click).")
                .translation("sakuramemorial.configuration.equipment.aurora_bow.skyArrowCooldownTicks")
                .defineInRange("skyArrowCooldownTicks", 100, 0, 6_000);
        b.pop();

        // [equipment.memorial_riuri]
        b.translation("sakuramemorial.configuration.equipment.memorial_riuri").push("memorial_riuri");
        MEMORIAL_RIURI_TOTEM_COOLDOWN_TICKS = b
                .comment("Cooldown in ticks for Memorial Riuri Armor death-prevention totem (0 = no cooldown).")
                .translation("sakuramemorial.configuration.equipment.memorial_riuri.totemCooldownTicks")
                .defineInRange("totemCooldownTicks", 900, 0, 72_000);
        MEMORIAL_RIURI_DIRECT_DAMAGE_AE_PER_POINT = b
                .comment("AE energy consumed per 1.0 point of direct damage absorbed by Memorial Riuri Armor.")
                .translation("sakuramemorial.configuration.equipment.memorial_riuri.directDamageAePerPoint")
                .defineInRange("directDamageAePerPoint", 16_000.0, 0.0, 10_000_000.0);
        MEMORIAL_RIURI_MAGIC_DAMAGE_AE_PER_POINT = b
                .comment("AE energy consumed per 1.0 point of magic/sonic damage absorbed by Memorial Riuri Armor.")
                .translation("sakuramemorial.configuration.equipment.memorial_riuri.magicDamageAePerPoint")
                .defineInRange("magicDamageAePerPoint", 256_000.0, 0.0, 100_000_000.0);
        b.pop();

        // [equipment.memorial_staff]
        b.translation("sakuramemorial.configuration.equipment.memorial_staff").push("memorial_staff");
        MEMORIAL_STAFF_SPECIAL_HARVEST_WHITELIST = b
                .comment("Blocks & block tags (#modid:tag) harvestable by the Memorial Staff's special harvest mode.")
                .translation("sakuramemorial.configuration.equipment.memorial_staff.specialHarvestWhitelist")
                .defineListAllowEmpty("specialHarvestWhitelist", () -> DEFAULT_MEMORIAL_STAFF_WHITELIST, () -> "", o -> o instanceof String);
        b.pop();

        b.pop(); // end [equipment]

        // ==================== [world_and_ae2] ====================
        b.translation("sakuramemorial.configuration.world_and_ae2").push("world_and_ae2");

        // [world_and_ae2.annihilation_plane]
        b.translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane").push("annihilation_plane");
        ANNIHILATION_ENABLE_NON_AIR_HARVEST = b
                .comment("Allow in-world ME Annihilation Planes to convert non-air blocks and fluid sources into Sakura AE Keys (Weeping Rime, Vitality Prima, Radiant Gleam, and Chrono Echo from liquid XP). When false, Annihilation Planes break blocks and pick up fluids normally, and these keys can only be harvested via Sakura Starbreaker.")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.enableNonAirHarvest")
                .define("enableNonAirHarvest", true);
        ANNIHILATION_AIR_HARVEST_INTERVAL_TICKS = b
                .comment("Cycle interval in ticks for ME Annihilation Plane air-harvesting of Sakura AE Keys.")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.airHarvestIntervalTicks")
                .defineInRange("airHarvestIntervalTicks", 200, 20, 6_000);
        ETHEREAL_HAZE_AIR_YIELD = b
                .comment("Ethereal Haze yield from mountain high-altitude air (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.etherealHazeAirYield")
                .defineInRange("etherealHazeAirYield", 250L, 0L, 1_000_000L);
        ABYSSAL_DREAD_DEEP_DARK_YIELD = b
                .comment("Abyssal Dread yield from Deep Dark air (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.abyssalDreadDeepDarkYield")
                .defineInRange("abyssalDreadDeepDarkYield", 400L, 0L, 1_000_000L);
        ABYSSAL_DREAD_SOUL_SAND_VALLEY_YIELD = b
                .comment("Abyssal Dread yield from Soul Sand Valley air (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.abyssalDreadSoulSandValleyYield")
                .defineInRange("abyssalDreadSoulSandValleyYield", 100L, 0L, 1_000_000L);
        BLIGHT_ICHOR_AIR_YIELD = b
                .comment("Blight Ichor yield from Swamp air (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.blightIchorAirYield")
                .defineInRange("blightIchorAirYield", 250L, 0L, 1_000_000L);
        WEEPING_RIME_PER_COOLANT_MULTIPLIER = b
                .comment("Base Weeping Rime yield per 1.0x Astral Spire coolant multiplier when harvesting coolants/cold blocks in cold biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimePerCoolantMultiplier")
                .defineInRange("weepingRimePerCoolantMultiplier", 16L, 0L, 100_000L);
        WEEPING_RIME_WATER_YIELD = b
                .comment("Weeping Rime yield from Water sources in cold biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeWaterYield")
                .defineInRange("weepingRimeWaterYield", 20L, 0L, 1_000_000L);
        WEEPING_RIME_GLACIAL_AETHER_YIELD = b
                .comment("Weeping Rime yield from Glacial Aether sources in cold biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeGlacialAetherYield")
                .defineInRange("weepingRimeGlacialAetherYield", 200L, 0L, 1_000_000L);
        WEEPING_RIME_STELLAR_PERMAFROST_YIELD = b
                .comment("Weeping Rime yield from Stellar Permafrost sources in cold biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeStellarPermafrostYield")
                .defineInRange("weepingRimeStellarPermafrostYield", 1_000L, 0L, 1_000_000L);
        WEEPING_RIME_SNOW_BLOCK_YIELD = b
                .comment("Weeping Rime yield from Snow Blocks in cold biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeSnowBlockYield")
                .defineInRange("weepingRimeSnowBlockYield", 25L, 0L, 1_000_000L);
        WEEPING_RIME_ICE_YIELD = b
                .comment("Weeping Rime yield from Ice blocks in cold biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeIceYield")
                .defineInRange("weepingRimeIceYield", 50L, 0L, 1_000_000L);
        WEEPING_RIME_PACKED_ICE_YIELD = b
                .comment("Weeping Rime yield from Packed Ice blocks in cold biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimePackedIceYield")
                .defineInRange("weepingRimePackedIceYield", 100L, 0L, 1_000_000L);
        WEEPING_RIME_BLUE_ICE_YIELD = b
                .comment("Weeping Rime yield from Blue Ice blocks in cold biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeBlueIceYield")
                .defineInRange("weepingRimeBlueIceYield", 250L, 0L, 1_000_000L);
        WEEPING_RIME_GLACIAL_PRISM_BLOCK_YIELD = b
                .comment("Weeping Rime yield from Glacial Prism Blocks in cold biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.weepingRimeGlacialPrismBlockYield")
                .defineInRange("weepingRimeGlacialPrismBlockYield", 1_600L, 0L, 1_000_000L);
        VITALITY_PRIMA_FLOWER_YIELD = b
                .comment("Vitality Prima yield from flowers in Flower Forest biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.vitalityPrimaFlowerYield")
                .defineInRange("vitalityPrimaFlowerYield", 100L, 0L, 1_000_000L);
        VITALITY_PRIMA_SAPLING_YIELD = b
                .comment("Vitality Prima yield from saplings in Flower Forest biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.vitalityPrimaSaplingYield")
                .defineInRange("vitalityPrimaSaplingYield", 80L, 0L, 1_000_000L);
        VITALITY_PRIMA_LEAVES_YIELD = b
                .comment("Vitality Prima yield from leaves in Flower Forest biomes (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.vitalityPrimaLeavesYield")
                .defineInRange("vitalityPrimaLeavesYield", 40L, 0L, 1_000_000L);
        CHRONO_ECHO_PER_XP_SOURCE_BLOCK = b
                .comment("Chrono Echo yield per liquid experience source block (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.chronoEchoPerXpSourceBlock")
                .defineInRange("chronoEchoPerXpSourceBlock", 50L, 0L, 1_000_000L);
        RADIANT_GLEAM_BASE_PER_LIGHT = b
                .comment("Base Radiant Gleam yield per light emission level before rarity multiplier (0 disables).")
                .translation("sakuramemorial.configuration.world_and_ae2.annihilation_plane.radiantGleamBasePerLight")
                .defineInRange("radiantGleamBasePerLight", 10L, 0L, 10_000L);
        b.pop();

        // [world_and_ae2.budding_crystal]
        b.translation("sakuramemorial.configuration.world_and_ae2.budding_crystal").push("budding_crystal");
        BUDDING_GROWTH_CHANCE = b
                .comment("1/N chance per random tick for Budding Sakura Crystal to grow/advance a bud (1 = 100%).")
                .translation("sakuramemorial.configuration.world_and_ae2.budding_crystal.growthChance")
                .defineInRange("growthChance", 5, 1, 100);
        BUDDING_DECAY_CHANCE = b
                .comment("1/N chance after growth for non-flawless Budding Sakura Crystal to decay (0 = never decay).")
                .translation("sakuramemorial.configuration.world_and_ae2.budding_crystal.decayChance")
                .defineInRange("decayChance", 12, 0, 100);
        b.pop();

        // [world_and_ae2.cheshire_phase]
        b.translation("sakuramemorial.configuration.world_and_ae2.cheshire_phase").push("cheshire_phase");
        CHESHIRE_PHASE_MAX_RANGE = b
                .comment("Maximum block distance for Cheshire Phase Connector point-to-point links in the same dimension.")
                .translation("sakuramemorial.configuration.world_and_ae2.cheshire_phase.cheshirePhaseMaxRange")
                .defineInRange("cheshirePhaseMaxRange", 32, 16, 128);
        b.pop();

        // [world_and_ae2.queen_castle]
        b.translation("sakuramemorial.configuration.world_and_ae2.queen_castle").push("queen_castle");
        QUEEN_CASTLE_ALLOWED_ITEMS = b
                .comment("External mod item IDs (e.g. 'explorerscompass:explorerscompass') or item tags prefixed with '#' allowed inside the Queen of Hearts' Royal Castle.")
                .translation("sakuramemorial.configuration.world_and_ae2.queen_castle.allowedExternalItems")
                .defineListAllowEmpty("allowedExternalItems", () -> DEFAULT_QUEEN_CASTLE_ALLOWED_ITEMS, () -> "", o -> o instanceof String);
        b.pop();

        // [world_and_ae2.infinite_cells]
        b.translation("sakuramemorial.configuration.world_and_ae2.infinite_cells").push("infinite_cells");
        EXTRA_INFINITE_RESOURCE_STORAGE_CLASSES = b
                .comment("Additional MEStorage class names or package+class prefixes (case-insensitive) to treat as true infinite resource cells (displaying ∞ in terminals and unbounded supply in crafting).")
                .translation("sakuramemorial.configuration.world_and_ae2.infinite_cells.extraInfiniteResourceStorageClasses")
                .defineListAllowEmpty("extraInfiniteResourceStorageClasses", List.of(), () -> "", o -> o instanceof String);
        EXCLUDE_INFINITE_RESOURCE_STORAGE_CLASSES = b
                .comment("MEStorage class names or package+class prefixes (case-insensitive) to NEVER promote to ∞, overriding the built-in allowlist.")
                .translation("sakuramemorial.configuration.world_and_ae2.infinite_cells.excludeInfiniteResourceStorageClasses")
                .defineListAllowEmpty("excludeInfiniteResourceStorageClasses", List.of(), () -> "", o -> o instanceof String);
        b.pop();

        b.pop(); // end [world_and_ae2]

        SPEC = b.build();
    }

    private SakuraServerConfig() {
    }

    /**
     * Re-reads all server config values into volatile caches with full sanitization.
     * Must ONLY be called from {@code ModConfigEvent.Loading} / {@code ModConfigEvent.Reloading}.
     */
    public static void bake() {
        try {
            generatorPassiveAePerTick = ConfigSanitizer.clampInt(
                    GENERATOR_PASSIVE_AE_PER_TICK.get(), 0, 1_000_000, 100, "machines.generatorPassiveAePerTick");
            machineAutoIoIntervalTicks = ConfigSanitizer.clampInt(
                    MACHINE_AUTO_IO_INTERVAL_TICKS.get(), 1, 200, 5, "machines.machineAutoIoIntervalTicks");
            genesisOutputMultiplier = ConfigSanitizer.clampInt(
                    GENESIS_OUTPUT_MULTIPLIER.get(), 1, 64, 4, "machines.genesisOutputMultiplier");
            starbreakerMinEnergyPerBlock = ConfigSanitizer.clampInt(
                    STARBREAKER_MIN_ENERGY_PER_BLOCK.get(), 1, Integer.MAX_VALUE, 10, "machines.starbreakerMinEnergyPerBlock");
            starbreakerEnableAnnihilationPlane = ConfigSanitizer.safeBoolean(STARBREAKER_ENABLE_ANNIHILATION_PLANE.get(), true);
            starbreakerEnableAe2LtCompat = ConfigSanitizer.safeBoolean(STARBREAKER_ENABLE_AE2LT_COMPAT.get(), true);
            starbreakerEnableAe2GvtCompat = ConfigSanitizer.safeBoolean(STARBREAKER_ENABLE_AE2GVT_COMPAT.get(), true);
            starbreakerEnableOmnisequenceCompat = ConfigSanitizer.safeBoolean(STARBREAKER_ENABLE_OMNISEQUENCE_COMPAT.get(), true);
            starbreakerEnableDataEnergisticsCompat = ConfigSanitizer.safeBoolean(STARBREAKER_ENABLE_DATA_ENERGISTICS_COMPAT.get(), true);

            junkProtectionEnabled = ConfigSanitizer.safeBoolean(JUNK_PROTECTION_ENABLED.get(), true);
            junkExcludeToolsAndArmor = ConfigSanitizer.safeBoolean(JUNK_EXCLUDE_TOOLS_AND_ARMOR.get(), true);
            junkExcludeContainers = ConfigSanitizer.safeBoolean(JUNK_EXCLUDE_CONTAINERS.get(), true);
            junkExcludeStorageAndModules = ConfigSanitizer.safeBoolean(JUNK_EXCLUDE_STORAGE_AND_MODULES.get(), true);
            junkExcludeEnchantedOrNamed = ConfigSanitizer.safeBoolean(JUNK_EXCLUDE_ENCHANTED_OR_NAMED.get(), true);
            junkExcludeEnergyItems = ConfigSanitizer.safeBoolean(JUNK_EXCLUDE_ENERGY_ITEMS.get(), true);
            junkExcludeRareItems = ConfigSanitizer.safeBoolean(JUNK_EXCLUDE_RARE_ITEMS.get(), true);
            parseJunkIdOrTagList(JUNK_EXTRA_BLACKLIST.get(), true);
            parseJunkIdOrTagList(JUNK_EXTRA_WHITELIST.get(), false);

            enableMultiblockSpawnGuard = ConfigSanitizer.safeBoolean(ENABLE_MULTIBLOCK_SPAWN_GUARD.get(), true);
            multiblockRevalidateIntervalTicks = ConfigSanitizer.clampInt(
                    MULTIBLOCK_REVALIDATE_INTERVAL_TICKS.get(), 20, 1_200, 80, "multiblocks.multiblockRevalidateIntervalTicks");
            dreamwandMaxBlocksPerTick = ConfigSanitizer.clampInt(
                    DREAMWAND_MAX_BLOCKS_PER_TICK.get(), 1, 2_048, 256, "multiblocks.dreamwandMaxBlocksPerTick");

            spireInheritBasicGeneratorFuels = ConfigSanitizer.safeBoolean(SPIRE_INHERIT_BASIC_GENERATOR_FUELS.get(), true);
            spireSolidFuels = ConfigSanitizer.parseSolidFuels(SPIRE_SOLID_FUELS.get());
            spireFluidFuels = ConfigSanitizer.parseFluidFuels(SPIRE_FLUID_FUELS.get());
            spireChemicalFuels = ConfigSanitizer.parseChemicalFuels(SPIRE_CHEMICAL_FUELS.get());
            spireCoolants = ConfigSanitizer.parseCoolants(SPIRE_COOLANTS.get());
            spireChemicalCoolants = ConfigSanitizer.parseChemicalCoolants(SPIRE_CHEMICAL_COOLANTS.get());
            spireSolidCoolants = ConfigSanitizer.parseSolidCoolants(SPIRE_SOLID_COOLANTS.get());
            spireCoolantByproductBlockWhenFull = ConfigSanitizer.safeBoolean(SPIRE_COOLANT_BYPRODUCT_BLOCK_WHEN_FULL.get(), false);
            spireByproductAeThreshold = ConfigSanitizer.clampLong(
                    SPIRE_BYPRODUCT_AE_THRESHOLD.get(), 1_000L, 1_000_000_000_000L, 16_000_000L, "multiblocks.astral_spire.byproductAeThreshold");
            spireByproductVoltaicAmount = ConfigSanitizer.clampLong(
                    SPIRE_BYPRODUCT_VOLTAIC_AMOUNT.get(), 0L, 1_000_000L, 1_000L, "multiblocks.astral_spire.byproductVoltaicAmount");

            wonderlandCatalysisRimeCost = ConfigSanitizer.clampLong(
                    WONDERLAND_CATALYSIS_RIME_COST.get(), 0L, 1_000_000L, 100L, "multiblocks.wonderland.catalysisRimeCost");
            wonderlandCatalysisConsumeInterval = ConfigSanitizer.clampInt(
                    WONDERLAND_CATALYSIS_CONSUME_INTERVAL.get(), 1, 10_000, 1, "multiblocks.wonderland.catalysisConsumeInterval");
            wonderlandByproductCraftInterval = ConfigSanitizer.clampInt(
                    WONDERLAND_BYPRODUCT_CRAFT_INTERVAL.get(), 1, 10_000, 64, "multiblocks.wonderland.byproductCraftInterval");
            wonderlandByproductSakuraAmount = ConfigSanitizer.clampLong(
                    WONDERLAND_BYPRODUCT_SAKURA_AMOUNT.get(), 0L, 1_000_000L, 1_000L, "multiblocks.wonderland.byproductSakuraAmount");

            somniumTickPushBudgetMs = ConfigSanitizer.clampInt(
                    SOMNIUM_TICK_PUSH_BUDGET_MS.get(), 1, 100, 25, "multiblocks.somnium.tickPushBudgetMs");
            somniumCyclePlannerTimeoutMs = ConfigSanitizer.clampInt(
                    SOMNIUM_CYCLE_PLANNER_TIMEOUT_MS.get(), 10, 5_000, 200, "multiblocks.somnium.cyclePlannerTimeoutMs");
            somniumByproductDispatchInterval = ConfigSanitizer.clampInt(
                    SOMNIUM_BYPRODUCT_DISPATCH_INTERVAL.get(), 1, 10_000, 64, "multiblocks.somnium.byproductDispatchInterval");
            somniumByproductCosmicAmount = ConfigSanitizer.clampLong(
                    SOMNIUM_BYPRODUCT_COSMIC_AMOUNT.get(), 0L, 1_000_000L, 1_000L, "multiblocks.somnium.byproductCosmicAmount");

            pantheonByproductCraftInterval = ConfigSanitizer.clampInt(
                    PANTHEON_BYPRODUCT_CRAFT_INTERVAL.get(), 1, 10_000, 32, "multiblocks.pantheon.byproductCraftInterval");
            pantheonByproductDevotionAmount = ConfigSanitizer.clampLong(
                    PANTHEON_BYPRODUCT_DEVOTION_AMOUNT.get(), 0L, 1_000_000L, 1_000L, "multiblocks.pantheon.byproductDevotionAmount");

            mnemosyneChannelsPerUnit = ConfigSanitizer.clampInt(
                    MNEMOSYNE_CHANNELS_PER_UNIT.get(), 1, 512, 32, "multiblocks.mnemosyne.channelsPerUnit");

            wirelessRefillIntervalTicks = ConfigSanitizer.clampInt(
                    WIRELESS_REFILL_INTERVAL_TICKS.get(), 1, 200, 10, "equipment.wirelessRefillIntervalTicks");
            wirelessRefillPercentPerPulse = ConfigSanitizer.clampDouble(
                    WIRELESS_REFILL_PERCENT_PER_PULSE.get(), 0.01, 100.0, 1.5625, "equipment.wirelessRefillPercentPerPulse");
            toolMaxChainLimit = ConfigSanitizer.clampInt(
                    TOOL_MAX_CHAIN_LIMIT.get(), 1, 4_096, 1_024, "equipment.toolMaxChainLimit");

            cryoSaberBurstCooldownTicks = ConfigSanitizer.clampInt(
                    CRYO_SABER_BURST_COOLDOWN_TICKS.get(), 0, 6_000, 100, "equipment.cryo_saber.burstCooldownTicks");
            cryoSaberIaijutsuCooldownTicks = ConfigSanitizer.clampInt(
                    CRYO_SABER_IAIJUTSU_COOLDOWN_TICKS.get(), 0, 6_000, 100, "equipment.cryo_saber.iaijutsuCooldownTicks");

            auroraBowCrystalArrowCooldownTicks = ConfigSanitizer.clampInt(
                    AURORA_BOW_CRYSTAL_ARROW_COOLDOWN_TICKS.get(), 0, 6_000, 12, "equipment.aurora_bow.crystalArrowCooldownTicks");
            auroraBowExplosiveArrowCooldownTicks = ConfigSanitizer.clampInt(
                    AURORA_BOW_EXPLOSIVE_ARROW_COOLDOWN_TICKS.get(), 0, 6_000, 100, "equipment.aurora_bow.explosiveArrowCooldownTicks");
            auroraBowReboundArrowCooldownTicks = ConfigSanitizer.clampInt(
                    AURORA_BOW_REBOUND_ARROW_COOLDOWN_TICKS.get(), 0, 6_000, 100, "equipment.aurora_bow.reboundArrowCooldownTicks");
            auroraBowSkyArrowCooldownTicks = ConfigSanitizer.clampInt(
                    AURORA_BOW_SKY_ARROW_COOLDOWN_TICKS.get(), 0, 6_000, 100, "equipment.aurora_bow.skyArrowCooldownTicks");

            memorialRiuriTotemCooldownTicks = ConfigSanitizer.clampInt(
                    MEMORIAL_RIURI_TOTEM_COOLDOWN_TICKS.get(), 0, 72_000, 900, "equipment.memorial_riuri.totemCooldownTicks");
            memorialRiuriDirectDamageAePerPoint = ConfigSanitizer.clampDouble(
                    MEMORIAL_RIURI_DIRECT_DAMAGE_AE_PER_POINT.get(), 0.0, 10_000_000.0, 16_000.0, "equipment.memorial_riuri.directDamageAePerPoint");
            memorialRiuriMagicDamageAePerPoint = ConfigSanitizer.clampDouble(
                    MEMORIAL_RIURI_MAGIC_DAMAGE_AE_PER_POINT.get(), 0.0, 100_000_000.0, 256_000.0, "equipment.memorial_riuri.magicDamageAePerPoint");

            memorialStaffSpecialHarvestWhitelist = ConfigSanitizer.parseBlockWhitelist(
                    MEMORIAL_STAFF_SPECIAL_HARVEST_WHITELIST.get(), "equipment.memorial_staff.specialHarvestWhitelist");

            annihilationEnableNonAirHarvest = ConfigSanitizer.safeBoolean(
                    ANNIHILATION_ENABLE_NON_AIR_HARVEST.get(), true);
            annihilationAirHarvestIntervalTicks = ConfigSanitizer.clampInt(
                    ANNIHILATION_AIR_HARVEST_INTERVAL_TICKS.get(), 20, 6_000, 200, "world_and_ae2.annihilation_plane.airHarvestIntervalTicks");
            etherealHazeAirYield = ConfigSanitizer.clampLong(
                    ETHEREAL_HAZE_AIR_YIELD.get(), 0L, 1_000_000L, 250L, "world_and_ae2.annihilation_plane.etherealHazeAirYield");
            abyssalDreadDeepDarkYield = ConfigSanitizer.clampLong(
                    ABYSSAL_DREAD_DEEP_DARK_YIELD.get(), 0L, 1_000_000L, 400L, "world_and_ae2.annihilation_plane.abyssalDreadDeepDarkYield");
            abyssalDreadSoulSandValleyYield = ConfigSanitizer.clampLong(
                    ABYSSAL_DREAD_SOUL_SAND_VALLEY_YIELD.get(), 0L, 1_000_000L, 100L, "world_and_ae2.annihilation_plane.abyssalDreadSoulSandValleyYield");
            blightIchorAirYield = ConfigSanitizer.clampLong(
                    BLIGHT_ICHOR_AIR_YIELD.get(), 0L, 1_000_000L, 250L, "world_and_ae2.annihilation_plane.blightIchorAirYield");
            weepingRimePerCoolantMultiplier = ConfigSanitizer.clampLong(
                    WEEPING_RIME_PER_COOLANT_MULTIPLIER.get(), 0L, 100_000L, 16L, "world_and_ae2.annihilation_plane.weepingRimePerCoolantMultiplier");
            weepingRimeWaterYield = ConfigSanitizer.clampLong(
                    WEEPING_RIME_WATER_YIELD.get(), 0L, 1_000_000L, 20L, "world_and_ae2.annihilation_plane.weepingRimeWaterYield");
            weepingRimeGlacialAetherYield = ConfigSanitizer.clampLong(
                    WEEPING_RIME_GLACIAL_AETHER_YIELD.get(), 0L, 1_000_000L, 200L, "world_and_ae2.annihilation_plane.weepingRimeGlacialAetherYield");
            weepingRimeStellarPermafrostYield = ConfigSanitizer.clampLong(
                    WEEPING_RIME_STELLAR_PERMAFROST_YIELD.get(), 0L, 1_000_000L, 1_000L, "world_and_ae2.annihilation_plane.weepingRimeStellarPermafrostYield");
            weepingRimeSnowBlockYield = ConfigSanitizer.clampLong(
                    WEEPING_RIME_SNOW_BLOCK_YIELD.get(), 0L, 1_000_000L, 25L, "world_and_ae2.annihilation_plane.weepingRimeSnowBlockYield");
            weepingRimeIceYield = ConfigSanitizer.clampLong(
                    WEEPING_RIME_ICE_YIELD.get(), 0L, 1_000_000L, 50L, "world_and_ae2.annihilation_plane.weepingRimeIceYield");
            weepingRimePackedIceYield = ConfigSanitizer.clampLong(
                    WEEPING_RIME_PACKED_ICE_YIELD.get(), 0L, 1_000_000L, 100L, "world_and_ae2.annihilation_plane.weepingRimePackedIceYield");
            weepingRimeBlueIceYield = ConfigSanitizer.clampLong(
                    WEEPING_RIME_BLUE_ICE_YIELD.get(), 0L, 1_000_000L, 250L, "world_and_ae2.annihilation_plane.weepingRimeBlueIceYield");
            weepingRimeGlacialPrismBlockYield = ConfigSanitizer.clampLong(
                    WEEPING_RIME_GLACIAL_PRISM_BLOCK_YIELD.get(), 0L, 1_000_000L, 1_600L, "world_and_ae2.annihilation_plane.weepingRimeGlacialPrismBlockYield");
            vitalityPrimaFlowerYield = ConfigSanitizer.clampLong(
                    VITALITY_PRIMA_FLOWER_YIELD.get(), 0L, 1_000_000L, 100L, "world_and_ae2.annihilation_plane.vitalityPrimaFlowerYield");
            vitalityPrimaSaplingYield = ConfigSanitizer.clampLong(
                    VITALITY_PRIMA_SAPLING_YIELD.get(), 0L, 1_000_000L, 80L, "world_and_ae2.annihilation_plane.vitalityPrimaSaplingYield");
            vitalityPrimaLeavesYield = ConfigSanitizer.clampLong(
                    VITALITY_PRIMA_LEAVES_YIELD.get(), 0L, 1_000_000L, 40L, "world_and_ae2.annihilation_plane.vitalityPrimaLeavesYield");
            chronoEchoPerXpSourceBlock = ConfigSanitizer.clampLong(
                    CHRONO_ECHO_PER_XP_SOURCE_BLOCK.get(), 0L, 1_000_000L, 50L, "world_and_ae2.annihilation_plane.chronoEchoPerXpSourceBlock");
            radiantGleamBasePerLight = ConfigSanitizer.clampLong(
                    RADIANT_GLEAM_BASE_PER_LIGHT.get(), 0L, 10_000L, 10L, "world_and_ae2.annihilation_plane.radiantGleamBasePerLight");

            buddingGrowthChance = ConfigSanitizer.clampInt(
                    BUDDING_GROWTH_CHANCE.get(), 1, 100, 5, "world_and_ae2.budding_crystal.growthChance");
            buddingDecayChance = ConfigSanitizer.clampInt(
                    BUDDING_DECAY_CHANCE.get(), 0, 100, 12, "world_and_ae2.budding_crystal.decayChance");
            cheshirePhaseMaxRange = ConfigSanitizer.clampInt(
                    CHESHIRE_PHASE_MAX_RANGE.get(), 16, 128, 32, "world_and_ae2.cheshire_phase.cheshirePhaseMaxRange");
            List<? extends String> castleWhitelist = QUEEN_CASTLE_ALLOWED_ITEMS.get();
            queenCastleAllowedItemIds = parseIdOrTagSet(castleWhitelist, false);
            queenCastleAllowedItemTags = parseIdOrTagSet(castleWhitelist, true);

            extraInfiniteResourceStorageClasses = sanitizeClassPrefixList(EXTRA_INFINITE_RESOURCE_STORAGE_CLASSES.get());
            excludeInfiniteResourceStorageClasses = sanitizeClassPrefixList(EXCLUDE_INFINITE_RESOURCE_STORAGE_CLASSES.get());
        } catch (Exception ex) {
            SakuraMemorial.LOGGER.error("[SakuraConfig] Failed to bake server config, keeping last valid values", ex);
        }

        // Notify downstream caches
        com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper.bakeFromConfig();
        com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity.onConfigReloaded();
    }

    // ==================== Safe Baked Getters ====================

    public static int getGeneratorPassiveAePerTick() {
        return generatorPassiveAePerTick;
    }

    public static int getMachineAutoIoIntervalTicks() {
        return machineAutoIoIntervalTicks;
    }

    public static int getGenesisOutputMultiplier() {
        return genesisOutputMultiplier;
    }

    public static int getStarbreakerMinEnergyPerBlock() {
        return starbreakerMinEnergyPerBlock;
    }

    public static boolean isStarbreakerEnableAnnihilationPlane() {
        return starbreakerEnableAnnihilationPlane;
    }

    public static boolean isStarbreakerEnableAe2LtCompat() {
        return starbreakerEnableAe2LtCompat;
    }

    public static boolean isStarbreakerEnableAe2GvtCompat() {
        return starbreakerEnableAe2GvtCompat;
    }

    public static boolean isStarbreakerEnableOmnisequenceCompat() {
        return starbreakerEnableOmnisequenceCompat;
    }

    public static boolean isStarbreakerEnableDataEnergisticsCompat() {
        return starbreakerEnableDataEnergisticsCompat;
    }

    public static boolean isEnableMultiblockSpawnGuard() {
        return enableMultiblockSpawnGuard;
    }

    public static int getMultiblockRevalidateIntervalTicks() {
        return multiblockRevalidateIntervalTicks;
    }

    public static int getMultiblockUnloadedRetryIntervalTicks() {
        return Math.min(40, multiblockRevalidateIntervalTicks);
    }

    public static int getDreamwandMaxBlocksPerTick() {
        return dreamwandMaxBlocksPerTick;
    }

    public static boolean isSpireInheritBasicGeneratorFuels() {
        return spireInheritBasicGeneratorFuels;
    }

    public static List<ConfigSanitizer.ParsedSolidFuel> getSpireSolidFuels() {
        return spireSolidFuels;
    }

    public static List<ConfigSanitizer.ParsedFluidFuel> getSpireFluidFuels() {
        return spireFluidFuels;
    }

    public static List<ConfigSanitizer.ParsedChemicalFuel> getSpireChemicalFuels() {
        return spireChemicalFuels;
    }

    public static List<ConfigSanitizer.ParsedCoolant> getSpireCoolants() {
        return spireCoolants;
    }

    public static List<ConfigSanitizer.ParsedCoolant> getSpireChemicalCoolants() {
        return spireChemicalCoolants;
    }

    public static List<ConfigSanitizer.ParsedCoolant> getSpireSolidCoolants() {
        return spireSolidCoolants;
    }

    public static boolean isSpireCoolantByproductBlockWhenFull() {
        return spireCoolantByproductBlockWhenFull;
    }

    public static long getSpireByproductAeThreshold() {
        return spireByproductAeThreshold;
    }

    public static long getSpireByproductVoltaicAmount() {
        return spireByproductVoltaicAmount;
    }

    public static long getWonderlandCatalysisRimeCost() {
        return wonderlandCatalysisRimeCost;
    }

    public static int getWonderlandCatalysisConsumeInterval() {
        return wonderlandCatalysisConsumeInterval;
    }

    public static int getWonderlandByproductCraftInterval() {
        return wonderlandByproductCraftInterval;
    }

    public static long getWonderlandByproductSakuraAmount() {
        return wonderlandByproductSakuraAmount;
    }

    public static int getSomniumTickPushBudgetMs() {
        return somniumTickPushBudgetMs;
    }

    public static long getSomniumTickPushBudgetNanos() {
        return somniumTickPushBudgetMs * 1_000_000L;
    }

    public static int getSomniumCyclePlannerTimeoutMs() {
        return somniumCyclePlannerTimeoutMs;
    }

    public static long getSomniumCyclePlannerTimeoutNanos() {
        return somniumCyclePlannerTimeoutMs * 1_000_000L;
    }

    public static int getSomniumByproductDispatchInterval() {
        return somniumByproductDispatchInterval;
    }

    public static long getSomniumByproductCosmicAmount() {
        return somniumByproductCosmicAmount;
    }

    public static int getPantheonByproductCraftInterval() {
        return pantheonByproductCraftInterval;
    }

    public static long getPantheonByproductDevotionAmount() {
        return pantheonByproductDevotionAmount;
    }

    public static int getMnemosyneChannelsPerUnit() {
        return mnemosyneChannelsPerUnit;
    }

    public static int getWirelessRefillIntervalTicks() {
        return wirelessRefillIntervalTicks;
    }

    public static double getWirelessRefillPercentPerPulse() {
        return wirelessRefillPercentPerPulse;
    }

    public static double computeWirelessAeRefillPerPulse(double maxPower) {
        if (maxPower <= 0.0 || !Double.isFinite(maxPower)) {
            return 1.0;
        }
        return Math.max(1.0, maxPower * (wirelessRefillPercentPerPulse / 100.0));
    }

    public static int computeWirelessFluidRefillPerPulse(int maxFluid) {
        if (maxFluid <= 0) {
            return 1;
        }
        return Math.max(1, (int) Math.round(maxFluid * (wirelessRefillPercentPerPulse / 100.0)));
    }

    public static int getToolMaxChainLimit() {
        return toolMaxChainLimit;
    }

    public static int getCryoSaberBurstCooldownTicks() {
        return cryoSaberBurstCooldownTicks;
    }

    public static int getCryoSaberIaijutsuCooldownTicks() {
        return cryoSaberIaijutsuCooldownTicks;
    }

    public static int getAuroraBowCrystalArrowCooldownTicks() {
        return auroraBowCrystalArrowCooldownTicks;
    }

    public static int getAuroraBowExplosiveArrowCooldownTicks() {
        return auroraBowExplosiveArrowCooldownTicks;
    }

    public static int getAuroraBowReboundArrowCooldownTicks() {
        return auroraBowReboundArrowCooldownTicks;
    }

    public static int getAuroraBowSkyArrowCooldownTicks() {
        return auroraBowSkyArrowCooldownTicks;
    }

    public static int getMemorialRiuriTotemCooldownTicks() {
        return memorialRiuriTotemCooldownTicks;
    }

    public static double getMemorialRiuriDirectDamageAePerPoint() {
        return memorialRiuriDirectDamageAePerPoint;
    }

    public static double getMemorialRiuriMagicDamageAePerPoint() {
        return memorialRiuriMagicDamageAePerPoint;
    }

    public static ConfigSanitizer.ParsedBlockWhitelist getMemorialStaffSpecialHarvestWhitelist() {
        return memorialStaffSpecialHarvestWhitelist;
    }

    public static boolean isAnnihilationEnableNonAirHarvest() {
        return annihilationEnableNonAirHarvest;
    }

    public static int getAnnihilationAirHarvestIntervalTicks() {
        return annihilationAirHarvestIntervalTicks;
    }

    public static long getEtherealHazeAirYield() {
        return etherealHazeAirYield;
    }

    public static long getAbyssalDreadDeepDarkYield() {
        return abyssalDreadDeepDarkYield;
    }

    public static long getAbyssalDreadSoulSandValleyYield() {
        return abyssalDreadSoulSandValleyYield;
    }

    public static long getBlightIchorAirYield() {
        return blightIchorAirYield;
    }

    public static long getWeepingRimePerCoolantMultiplier() {
        return weepingRimePerCoolantMultiplier;
    }

    public static long getWeepingRimeWaterYield() {
        return weepingRimeWaterYield;
    }

    public static long getWeepingRimeGlacialAetherYield() {
        return weepingRimeGlacialAetherYield;
    }

    public static long getWeepingRimeStellarPermafrostYield() {
        return weepingRimeStellarPermafrostYield;
    }

    public static long getWeepingRimeSnowBlockYield() {
        return weepingRimeSnowBlockYield;
    }

    public static long getWeepingRimeIceYield() {
        return weepingRimeIceYield;
    }

    public static long getWeepingRimePackedIceYield() {
        return weepingRimePackedIceYield;
    }

    public static long getWeepingRimeBlueIceYield() {
        return weepingRimeBlueIceYield;
    }

    public static long getWeepingRimeGlacialPrismBlockYield() {
        return weepingRimeGlacialPrismBlockYield;
    }

    public static long getVitalityPrimaFlowerYield() {
        return vitalityPrimaFlowerYield;
    }

    public static long getVitalityPrimaSaplingYield() {
        return vitalityPrimaSaplingYield;
    }

    public static long getVitalityPrimaLeavesYield() {
        return vitalityPrimaLeavesYield;
    }

    public static long getChronoEchoPerXpSourceBlock() {
        return chronoEchoPerXpSourceBlock;
    }

    public static long getRadiantGleamBasePerLight() {
        return radiantGleamBasePerLight;
    }

    public static int getBuddingGrowthChance() {
        return buddingGrowthChance;
    }

    public static int getBuddingDecayChance() {
        return buddingDecayChance;
    }

    public static int getCheshirePhaseMaxRange() {
        return cheshirePhaseMaxRange;
    }

    public static boolean isQueenCastleWhitelistedItem(net.minecraft.world.item.ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (queenCastleAllowedItemIds.contains(id)) {
            return true;
        }
        for (net.minecraft.resources.ResourceLocation tagId : queenCastleAllowedItemTags) {
            if (stack.is(net.minecraft.tags.ItemTags.create(tagId))) {
                return true;
            }
        }
        return false;
    }

    private static java.util.Set<net.minecraft.resources.ResourceLocation> parseIdOrTagSet(List<? extends String> raw, boolean tagsOnly) {
        java.util.Set<net.minecraft.resources.ResourceLocation> out = new java.util.HashSet<>();
        if (raw != null) {
            for (String entry : raw) {
                if (entry == null) continue;
                String s = entry.trim();
                if (s.isEmpty()) continue;
                boolean isTag = s.startsWith("#");
                if (isTag != tagsOnly) continue;
                net.minecraft.resources.ResourceLocation rl = net.minecraft.resources.ResourceLocation.tryParse(isTag ? s.substring(1).trim() : s);
                if (rl != null) out.add(rl);
            }
        }
        return out.isEmpty() ? java.util.Set.of() : java.util.Set.copyOf(out);
    }

    private static List<String> sanitizeClassPrefixList(List<? extends String> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        java.util.ArrayList<String> out = new java.util.ArrayList<>(raw.size());
        for (String s : raw) {
            if (s == null) continue;
            String trimmed = s.trim().toLowerCase(java.util.Locale.ROOT);
            if (!trimmed.isEmpty()) {
                out.add(trimmed);
            }
        }
        return out.isEmpty() ? List.of() : List.copyOf(out);
    }

    public static List<String> getExtraInfiniteResourceStorageClasses() {
        return extraInfiniteResourceStorageClasses;
    }

    public static List<String> getExcludeInfiniteResourceStorageClasses() {
        return excludeInfiniteResourceStorageClasses;
    }

    private static void parseJunkIdOrTagList(List<? extends String> raw, boolean blacklist) {
        java.util.Set<net.minecraft.resources.ResourceLocation> ids = new java.util.HashSet<>();
        java.util.Set<net.minecraft.resources.ResourceLocation> tags = new java.util.HashSet<>();
        if (raw != null) {
            for (String entry : raw) {
                if (entry == null) continue;
                String s = entry.trim();
                if (s.isEmpty()) continue;
                if (s.startsWith("#")) {
                    net.minecraft.resources.ResourceLocation rl = net.minecraft.resources.ResourceLocation.tryParse(s.substring(1).trim());
                    if (rl != null) tags.add(rl);
                } else {
                    net.minecraft.resources.ResourceLocation rl = net.minecraft.resources.ResourceLocation.tryParse(s);
                    if (rl != null) ids.add(rl);
                }
            }
        }
        if (blacklist) {
            junkExtraBlacklistIds = java.util.Set.copyOf(ids);
            junkExtraBlacklistTags = java.util.Set.copyOf(tags);
        } else {
            junkExtraWhitelistIds = java.util.Set.copyOf(ids);
            junkExtraWhitelistTags = java.util.Set.copyOf(tags);
        }
    }

    public static boolean isJunkProtectionEnabled() {
        return junkProtectionEnabled;
    }

    public static boolean isJunkExcludeToolsAndArmor() {
        return junkExcludeToolsAndArmor;
    }

    public static boolean isJunkExcludeContainers() {
        return junkExcludeContainers;
    }

    public static boolean isJunkExcludeStorageAndModules() {
        return junkExcludeStorageAndModules;
    }

    public static boolean isJunkExcludeEnchantedOrNamed() {
        return junkExcludeEnchantedOrNamed;
    }

    public static boolean isJunkExcludeEnergyItems() {
        return junkExcludeEnergyItems;
    }

    public static boolean isJunkExcludeRareItems() {
        return junkExcludeRareItems;
    }

    public static java.util.Set<net.minecraft.resources.ResourceLocation> getJunkExtraBlacklistIds() {
        return junkExtraBlacklistIds;
    }

    public static java.util.Set<net.minecraft.resources.ResourceLocation> getJunkExtraBlacklistTags() {
        return junkExtraBlacklistTags;
    }

    public static java.util.Set<net.minecraft.resources.ResourceLocation> getJunkExtraWhitelistIds() {
        return junkExtraWhitelistIds;
    }

    public static java.util.Set<net.minecraft.resources.ResourceLocation> getJunkExtraWhitelistTags() {
        return junkExtraWhitelistTags;
    }
}
