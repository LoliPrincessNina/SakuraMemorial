package com.loliprincessnina.sakuramemorial.item;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class ModItems {

        public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SakuraMemorial.MOD_ID);
        public static final List<DeferredItem<? extends Item>> ALL_ITEMS = new ArrayList<>();

        public static final DeferredItem<Item> SAKURA_DYE = registerItem("sakura_dye",
                        () -> new Item(new Item.Properties().rarity(Rarity.COMMON)));
        public static final DeferredItem<Item> SAKURA_CRYSTAL = registerItem("sakura_crystal",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> GALVANIZED_SAKURA_CRYSTAL = registerItem("galvanized_sakura_crystal",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> SAKURA_PEARL = registerItem("sakura_pearl",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> GALVANIZED_SAKURA_PEARL = registerItem("galvanized_sakura_pearl",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));

        public static final DeferredItem<Item> ASTRAL_INGOT = registerItem("astral_ingot",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> ENLIGHTENED_ASTRAL_INGOT = registerItem("enlightened_astral_ingot",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> SAKURA_INGOT = registerItem("sakura_ingot",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> GALVANIZED_SAKURA_INGOT = registerItem("galvanized_sakura_ingot",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_ALLOY = registerItem("sakura_memorial_alloy",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));

        public static final DeferredItem<Item> ASTRAL_DUST = registerItem("astral_dust",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> SAKURA_DUST = registerItem("sakura_dust",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> SAKURA_CRYSTAL_DUST = registerItem("sakura_crystal_dust",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> SAKURA_PEARL_DUST = registerItem("sakura_pearl_dust",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_DUST = registerItem("sakura_memorial_dust",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));

        public static final DeferredItem<Item> ASTRAL_NUGGET = registerItem("astral_nugget",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> ENLIGHTENED_ASTRAL_NUGGET = registerItem("enlightened_astral_nugget",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> SAKURA_NUGGET = registerItem("sakura_nugget",
                        () -> new Item(new Item.Properties()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_NUGGET = registerItem("sakura_memorial_nugget",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));

        // 硬幣（6 種）
        public static final DeferredItem<Item> COPPER_COIN = registerItem("copper_coin",
                        () -> new Item(new Item.Properties().rarity(Rarity.COMMON)));
        public static final DeferredItem<Item> IRON_COIN = registerItem("iron_coin",
                        () -> new Item(new Item.Properties().rarity(Rarity.COMMON)));
        public static final DeferredItem<Item> GOLD_COIN = registerItem("gold_coin",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> DIAMOND_COIN = registerItem("diamond_coin",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> NETHERITE_COIN = registerItem("netherite_coin",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_COIN = registerItem("sakura_memorial_coin",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));

        public static final DeferredItem<Item> PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT = registerItem("printed_enlightened_astral_circuit",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> PRINTED_SAKURA_MEMORIAL_CIRCUIT = registerItem("printed_sakura_memorial_circuit",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_PROCESSOR = registerItem("sakura_memorial_processor",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));

        // 工具
        public static final DeferredItem<MemorialStaffItem> MEMORIAL_STAFF = registerItem("memorial_staff",
                        MemorialStaffItem::new);

        // 機器升級卡
        public static final DeferredItem<Item> SAKURA_CARD = registerItem("sakura_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_CARD = registerItem("sakura_memorial_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> ACCELERATION_CARD = registerItem("acceleration_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.COMMON)));
        public static final DeferredItem<Item> ADVANCED_ACCELERATION_CARD = registerItem("advanced_acceleration_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ELITE_ACCELERATION_CARD = registerItem("elite_acceleration_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> ULTIMATE_ACCELERATION_CARD = registerItem("ultimate_acceleration_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> ENERGY_CARD = registerItem("energy_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.COMMON)));
        public static final DeferredItem<Item> ADVANCED_ENERGY_CARD = registerItem("advanced_energy_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ELITE_ENERGY_CARD = registerItem("elite_energy_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> ULTIMATE_ENERGY_CARD = registerItem("ultimate_energy_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> CAPACITY_CARD = registerItem("capacity_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.COMMON)));
        public static final DeferredItem<Item> ADVANCED_CAPACITY_CARD = registerItem("advanced_capacity_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ELITE_CAPACITY_CARD = registerItem("elite_capacity_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> ULTIMATE_CAPACITY_CARD = registerItem("ultimate_capacity_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> PARALLEL_CARD = registerItem("parallel_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.COMMON)));
        public static final DeferredItem<Item> ADVANCED_PARALLEL_CARD = registerItem("advanced_parallel_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ELITE_PARALLEL_CARD = registerItem("elite_parallel_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> ULTIMATE_PARALLEL_CARD = registerItem("ultimate_parallel_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> AE_OUTPUT_CARD = registerItem("ae_output_card",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));

        public static final DeferredItem<Item> ENLIGHTENED_ASTRAL_PRESS = registerItem("enlightened_astral_press",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_PRESS = registerItem("sakura_memorial_press",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> COSMILITE_PRESS = registerItem("cosmilite_press",
                        () -> new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> BLANK_MOLD = registerItem("blank_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> NUGGET_MOLD = registerItem("nugget_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> INGOT_MOLD = registerItem("ingot_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> GEM_MOLD = registerItem("gem_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> BLOCK_MOLD = registerItem("block_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ROD_MOLD = registerItem("rod_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> PLATE_MOLD = registerItem("plate_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> GEAR_MOLD = registerItem("gear_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> WIRE_MOLD = registerItem("wire_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> BALL_MOLD = registerItem("ball_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> COIN_MOLD = registerItem("coin_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> UNPACKING_MOLD = registerItem("unpacking_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> PACKING_MOLD_2X2 = registerItem("packing_mold_2x2",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> PACKING_MOLD_3X3 = registerItem("packing_mold_3x3",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        // Draconic Evolution 聚合模具 (4 階)
        public static final DeferredItem<Item> BASIC_FUSION_MOLD = registerItem("basic_fusion_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> WYVERN_FUSION_MOLD = registerItem("wyvern_fusion_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> DRACONIC_FUSION_MOLD = registerItem("draconic_fusion_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> CHAOTIC_FUSION_MOLD = registerItem("chaotic_fusion_mold",
                        () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));

        // 各機器專用功能模塊
        public static final DeferredItem<Item> BLANK_MODULE = registerItem("blank_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        // Sakura Phasor 繁櫻嬗變儀
        public static final DeferredItem<Item> MELTING_MODULE = registerItem("melting_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> SOLIDIFICATION_MODULE = registerItem("solidification_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> VAPORIZATION_MODULE = registerItem("vaporization_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CONDENSATION_MODULE = registerItem("condensation_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> SUBLIMATION_MODULE = registerItem("sublimation_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> DEPOSITION_MODULE = registerItem("deposition_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        // Sakura Calciner 繁櫻鍛冶儀
        public static final DeferredItem<Item> FURNACE_MODULE = registerItem("furnace_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> BLAST_FURNACE_MODULE = registerItem("blast_furnace_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> SMOKER_MODULE = registerItem("smoker_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CAMPFIRE_MODULE = registerItem("campfire_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> MEKANISM_SMELTING_MODULE = registerItem("mekanism_smelting_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ENDERIO_SMELTING_MODULE = registerItem("enderio_smelting_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        // Sakura Germinator 繁櫻培育儀
        public static final DeferredItem<Item> CRYSTAL_MODULE = registerItem("crystal_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CRYSTAL_DUST_MODULE = registerItem("crystal_dust_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CRYSTAL_CLUSTER_MODULE = registerItem("crystal_cluster_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> LARGE_CRYSTAL_BUD_MODULE = registerItem("large_crystal_bud_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> MEDIUM_CRYSTAL_BUD_MODULE = registerItem("medium_crystal_bud_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> SMALL_CRYSTAL_BUD_MODULE = registerItem("small_crystal_bud_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> PLANTING_MODULE = registerItem("planting_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        // Sakura Collapsor 繁櫻坍縮儀
        public static final DeferredItem<Item> MATTER_BALL_MODULE = registerItem("matter_ball_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> SINGULARITY_MODULE = registerItem("singularity_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> SINGULARITY_BLOCK_MODULE = registerItem("singularity_block_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        // Sakura Disintegrator 繁櫻解絡儀
        public static final DeferredItem<Item> AE_CRUSHING_MODULE = registerItem("ae_crushing_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> MEKANISM_CRUSHING_MODULE = registerItem("mekanism_crushing_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ENDERIO_CRUSHING_MODULE = registerItem("enderio_crushing_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ACTUALLY_ADDITIONS_CRUSHING_MODULE = registerItem(
                        "actually_additions_crushing_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> DECOMPOSITION_MODULE = registerItem("decomposition_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        // Sakura Polymerizer 繁櫻匯鑄儀
        public static final DeferredItem<Item> PROCESSOR_MODULE = registerItem("processor_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ALLOYING_MODULE_2X = registerItem("alloying_module_2x",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ALLOYING_MODULE_3X = registerItem("alloying_module_3x",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        // Sakura Refluentor 繁櫻迴流儀
        public static final DeferredItem<Item> DYEING_MODULE = registerItem("dyeing_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CHARGER_MODULE = registerItem("charger_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ENLIGHTENING_MODULE = registerItem("enlightening_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ATOMIC_RECONSTRUCTOR_MODULE = registerItem("atomic_reconstructor_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> EMPOWERER_MODULE = registerItem("empowerer_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ENERGIZING_ORB_MODULE = registerItem("energizing_orb_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> GRAVITY_MODULE = registerItem("gravity_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> LIGHTNING_MODULE = registerItem("lightning_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> NATURAL_LIGHTNING_MODULE = registerItem("natural_lightning_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> FIRMAMENT_CONVERSION_MODULE = registerItem("firmament_conversion_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> DATA_ENERGISTICS_CONVERSION_MODULE = registerItem(
                        "data_energistics_conversion_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CRYSTAL_FIXER_MODULE = registerItem("crystal_fixer_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        // 七大 AE2 附屬模組專屬功能模塊
        public static final DeferredItem<Item> CIRCUIT_CUTTER_MODULE = registerItem("circuit_cutter_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CRYSTAL_ASSEMBLER_MODULE = registerItem("crystal_assembler_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CIRCUIT_CUTTER_PLUS_MODULE = registerItem("circuit_cutter_plus_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> CRYSTAL_ASSEMBLER_PLUS_MODULE = registerItem("crystal_assembler_plus_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> REACTION_CHAMBER_MODULE = registerItem("reaction_chamber_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> ECO_WORKING_STATION_MODULE = registerItem("eco_working_station_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> ECO_LARGE_WORKING_STATION_MODULE = registerItem("eco_large_working_station_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> ECOP_PROCESSOR_ASSEMBLER_MODULE = registerItem("ecop_processor_assembler_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> METEORITE_DISSOCIATOR_MODULE = registerItem("meteorite_dissociator_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> CIRCUIT_ETCHER_MODULE = registerItem("circuit_etcher_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CRYSTAL_AGGREGATOR_MODULE = registerItem("crystal_aggregator_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CRYSTAL_INFUSER_MODULE = registerItem("crystal_infuser_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CRYSTAL_PULVERIZER_MODULE = registerItem("crystal_pulverizer_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ENTROPY_REACTION_CHAMBER_MODULE = registerItem("entropy_reaction_chamber_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> PULSE_CENTRIFUGE_MODULE = registerItem("pulse_centrifuge_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> GENESIS_SYNTHESIZER_MODULE = registerItem("genesis_synthesizer_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));

        // Mekanism Phasor 專屬功能模塊 (13 單槽 + 3 雙槽)
        public static final DeferredItem<Item> METALLURGIC_INFUSER_MODULE = registerItem("metallurgic_infuser_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> OSMIUM_COMPRESSOR_MODULE = registerItem("osmium_compressor_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> PURIFICATION_CHAMBER_MODULE = registerItem("purification_chamber_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CHEMICAL_INJECTION_CHAMBER_MODULE = registerItem("chemical_injection_chamber_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> CHEMICAL_DISSOLUTION_CHAMBER_MODULE = registerItem("chemical_dissolution_chamber_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> CHEMICAL_WASHER_MODULE = registerItem("chemical_washer_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> PRESSURIZED_REACTION_CHAMBER_MODULE = registerItem("pressurized_reaction_chamber_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> ISOTOPIC_CENTRIFUGE_MODULE = registerItem("isotopic_centrifuge_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> NUTRITIONAL_LIQUIFIER_MODULE = registerItem("nutritional_liquifier_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> PIGMENT_EXTRACTOR_MODULE = registerItem("pigment_extractor_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> PAINTING_MACHINE_MODULE = registerItem("painting_machine_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> SOLAR_NEUTRON_ACTIVATOR_MODULE = registerItem("solar_neutron_activator_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> ANTIPROTONIC_NUCLEOSYNTHESIZER_MODULE = registerItem("antiprotonic_nucleosynthesizer_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> CHEMICAL_INFUSER_MODULE = registerItem("chemical_infuser_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> ELECTROLYTIC_SEPARATOR_MODULE = registerItem("electrolytic_separator_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> PIGMENT_MIXER_MODULE = registerItem("pigment_mixer_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        // 追加跨模組聯動專屬模塊 (Phasor / Disintegrator / Refluentor)
        public static final DeferredItem<Item> THERMAL_EVAPORATION_MODULE = registerItem("thermal_evaporation_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> SPS_MODULE = registerItem("sps_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.EPIC)));
        public static final DeferredItem<Item> CANOLA_PRESS_MODULE = registerItem("canola_press_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> FERMENTING_BARREL_MODULE = registerItem("fermenting_barrel_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> PRECISION_SAWMILL_MODULE = registerItem("precision_sawmill_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
        public static final DeferredItem<Item> RECYCLER_MODULE = registerItem("recycler_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> SLICE_N_SPLICE_MODULE = registerItem("slice_n_splice_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> SOUL_BINDER_MODULE = registerItem("soul_binder_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
        public static final DeferredItem<Item> TIME_TRANSFORM_MODULE = registerItem("time_transform_module",
                        () -> new Item(new Item.Properties().rarity(Rarity.RARE)));

        /**
         * Returns the optional external mod ID required for a cross-mod compat module,
         * or {@code null} if the item only relies on Minecraft / AE2 / Sakura Memorial.
         */
        @org.jetbrains.annotations.Nullable
        public static String getRequiredCompatModId(Item item) {
                if (item == VAPORIZATION_MODULE.get()
                                || item == CONDENSATION_MODULE.get()
                                || item == SUBLIMATION_MODULE.get()
                                || item == DEPOSITION_MODULE.get()
                                || item == MEKANISM_CRUSHING_MODULE.get()
                                || item == METALLURGIC_INFUSER_MODULE.get()
                                || item == OSMIUM_COMPRESSOR_MODULE.get()
                                || item == PURIFICATION_CHAMBER_MODULE.get()
                                || item == CHEMICAL_INJECTION_CHAMBER_MODULE.get()
                                || item == CHEMICAL_DISSOLUTION_CHAMBER_MODULE.get()
                                || item == CHEMICAL_WASHER_MODULE.get()
                                || item == PRESSURIZED_REACTION_CHAMBER_MODULE.get()
                                || item == ISOTOPIC_CENTRIFUGE_MODULE.get()
                                || item == NUTRITIONAL_LIQUIFIER_MODULE.get()
                                || item == PIGMENT_EXTRACTOR_MODULE.get()
                                || item == PAINTING_MACHINE_MODULE.get()
                                || item == SOLAR_NEUTRON_ACTIVATOR_MODULE.get()
                                || item == ANTIPROTONIC_NUCLEOSYNTHESIZER_MODULE.get()
                                || item == CHEMICAL_INFUSER_MODULE.get()
                                || item == ELECTROLYTIC_SEPARATOR_MODULE.get()
                                || item == PIGMENT_MIXER_MODULE.get()
                                || item == THERMAL_EVAPORATION_MODULE.get()
                                || item == SPS_MODULE.get()
                                || item == PRECISION_SAWMILL_MODULE.get()
                                || item == MEKANISM_SMELTING_MODULE.get()) {
                        return "mekanism";
                }
                if (item == RECYCLER_MODULE.get()) {
                        return "mekmm";
                }
                if (item == ENDERIO_CRUSHING_MODULE.get()
                                || item == ENDERIO_SMELTING_MODULE.get()
                                || item == SLICE_N_SPLICE_MODULE.get()
                                || item == SOUL_BINDER_MODULE.get()) {
                        return "enderio";
                }
                if (item == ATOMIC_RECONSTRUCTOR_MODULE.get()
                                || item == EMPOWERER_MODULE.get()
                                || item == ACTUALLY_ADDITIONS_CRUSHING_MODULE.get()
                                || item == CANOLA_PRESS_MODULE.get()
                                || item == FERMENTING_BARREL_MODULE.get()) {
                        return "actuallyadditions";
                }
                if (item == TIME_TRANSFORM_MODULE.get()) {
                        return "ae2ts";
                }
                if (item == ENERGIZING_ORB_MODULE.get()) {
                        return "powah";
                }
                if (item == GRAVITY_MODULE.get()) {
                        return "ae2_gvt";
                }
                if (item == LIGHTNING_MODULE.get()
                                || item == NATURAL_LIGHTNING_MODULE.get()
                                || item == FIRMAMENT_CONVERSION_MODULE.get()) {
                        return "ae2lt";
                }
                if (item == SINGULARITY_BLOCK_MODULE.get()
                                || item == DATA_ENERGISTICS_CONVERSION_MODULE.get()) {
                        return "data_energistics";
                }
                if (item == CRYSTAL_FIXER_MODULE.get()
                                || item == CIRCUIT_CUTTER_MODULE.get()
                                || item == CRYSTAL_ASSEMBLER_MODULE.get()) {
                        return "extendedae";
                }
                if (item == CIRCUIT_CUTTER_PLUS_MODULE.get()
                                || item == CRYSTAL_ASSEMBLER_PLUS_MODULE.get()) {
                        return "extendedae_plus";
                }
                if (item == REACTION_CHAMBER_MODULE.get()) {
                        return "advanced_ae";
                }
                if (item == ECO_WORKING_STATION_MODULE.get()
                                || item == ECO_LARGE_WORKING_STATION_MODULE.get()) {
                        return "neoecoae";
                }
                if (item == ECOP_PROCESSOR_ASSEMBLER_MODULE.get()
                                || item == METEORITE_DISSOCIATOR_MODULE.get()) {
                        return "neoecoprototype";
                }
                if (item == CIRCUIT_ETCHER_MODULE.get()
                                || item == CRYSTAL_AGGREGATOR_MODULE.get()
                                || item == CRYSTAL_INFUSER_MODULE.get()
                                || item == CRYSTAL_PULVERIZER_MODULE.get()
                                || item == ENTROPY_REACTION_CHAMBER_MODULE.get()
                                || item == PULSE_CENTRIFUGE_MODULE.get()) {
                        return "ae2cs";
                }
                if (item == GENESIS_SYNTHESIZER_MODULE.get()) {
                        return "appgen";
                }
                if (item == BASIC_FUSION_MOLD.get()
                                || item == WYVERN_FUSION_MOLD.get()
                                || item == DRACONIC_FUSION_MOLD.get()
                                || item == CHAOTIC_FUSION_MOLD.get()
                                || item == com.loliprincessnina.sakuramemorial.block.ModBlocks.SAKURA_FUSION_CORE.asItem()) {
                        return "draconicevolution";
                }
                return null;
        }

        public static boolean isCompatModuleAvailable(Item item) {
                String reqMod = getRequiredCompatModId(item);
                return reqMod == null || net.neoforged.fml.ModList.get().isLoaded(reqMod);
        }

        public static <T extends Item> DeferredItem<T> registerBucket(String name, Supplier<T> sup) {
                DeferredItem<T> toReturn = ITEMS.register(name, sup);
                ALL_ITEMS.add(toReturn);
                return toReturn;
        }

        private static <T extends Item> DeferredItem<T> registerItem(String name, Supplier<T> sup) {
                DeferredItem<T> toReturn = ITEMS.register(name, sup);
                ALL_ITEMS.add(toReturn);
                return toReturn;
        }

        public static void register(IEventBus eventBus) {
                ITEMS.register(eventBus);
        }
}
