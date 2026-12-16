package com.loliprincessnina.sakuramemorial.item;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class ModCreativeModeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SakuraMemorial.MOD_ID);

    private static List<DeferredItem<Item>> getPressItems() {
        return List.of(
                ModItems.ENLIGHTENED_ASTRAL_PRESS,
                ModItems.SAKURA_MEMORIAL_PRESS,
                ModItems.COSMILITE_PRESS
        );
    }

    /**
     * Strict display order for Tab 2 (Modules & Upgrades):
     * 1. Upgrade Cards: Blank cards (Sakura Card, Sakura Memorial Card) -> all upgrade cards by category & tier
     * 2. Molds: Blank Mold -> all molds
     * 3. Modules: Blank Module -> all modules
     */
    private static List<DeferredItem<Item>> getToolsTabItems() {
        return List.of(
                // 1. Upgrade Cards
                ModItems.SAKURA_CARD,
                ModItems.SAKURA_MEMORIAL_CARD,
                ModItems.ACCELERATION_CARD,
                ModItems.ADVANCED_ACCELERATION_CARD,
                ModItems.ELITE_ACCELERATION_CARD,
                ModItems.ULTIMATE_ACCELERATION_CARD,
                ModItems.ENERGY_CARD,
                ModItems.ADVANCED_ENERGY_CARD,
                ModItems.ELITE_ENERGY_CARD,
                ModItems.ULTIMATE_ENERGY_CARD,
                ModItems.CAPACITY_CARD,
                ModItems.ADVANCED_CAPACITY_CARD,
                ModItems.ELITE_CAPACITY_CARD,
                ModItems.ULTIMATE_CAPACITY_CARD,
                ModItems.PARALLEL_CARD,
                ModItems.ADVANCED_PARALLEL_CARD,
                ModItems.ELITE_PARALLEL_CARD,
                ModItems.ULTIMATE_PARALLEL_CARD,
                ModItems.AE_OUTPUT_CARD,

                // 2. Molds
                ModItems.BLANK_MOLD,
                ModItems.NUGGET_MOLD,
                ModItems.INGOT_MOLD,
                ModItems.GEM_MOLD,
                ModItems.BLOCK_MOLD,
                ModItems.ROD_MOLD,
                ModItems.PLATE_MOLD,
                ModItems.GEAR_MOLD,
                ModItems.WIRE_MOLD,
                ModItems.BALL_MOLD,
                ModItems.COIN_MOLD,
                ModItems.UNPACKING_MOLD,
                ModItems.PACKING_MOLD_2X2,
                ModItems.PACKING_MOLD_3X3,

                // 3. Modules (strictly grouped by target machine)
                ModItems.BLANK_MODULE,
                // Phasor
                ModItems.MELTING_MODULE,
                ModItems.SOLIDIFICATION_MODULE,
                ModItems.VAPORIZATION_MODULE,
                ModItems.CONDENSATION_MODULE,
                ModItems.SUBLIMATION_MODULE,
                ModItems.DEPOSITION_MODULE,
                ModItems.REACTION_CHAMBER_MODULE,
                ModItems.ENTROPY_REACTION_CHAMBER_MODULE,
                ModItems.GENESIS_SYNTHESIZER_MODULE,
                ModItems.ECO_WORKING_STATION_MODULE,
                ModItems.ECO_LARGE_WORKING_STATION_MODULE,
                ModItems.METALLURGIC_INFUSER_MODULE,
                ModItems.OSMIUM_COMPRESSOR_MODULE,
                ModItems.PURIFICATION_CHAMBER_MODULE,
                ModItems.CHEMICAL_INJECTION_CHAMBER_MODULE,
                ModItems.CHEMICAL_DISSOLUTION_CHAMBER_MODULE,
                ModItems.CHEMICAL_WASHER_MODULE,
                ModItems.PRESSURIZED_REACTION_CHAMBER_MODULE,
                ModItems.ISOTOPIC_CENTRIFUGE_MODULE,
                ModItems.NUTRITIONAL_LIQUIFIER_MODULE,
                ModItems.PIGMENT_EXTRACTOR_MODULE,
                ModItems.PAINTING_MACHINE_MODULE,
                ModItems.SOLAR_NEUTRON_ACTIVATOR_MODULE,
                ModItems.ANTIPROTONIC_NUCLEOSYNTHESIZER_MODULE,
                ModItems.THERMAL_EVAPORATION_MODULE,
                ModItems.SPS_MODULE,
                ModItems.HEAVY_WATER_MODULE,
                ModItems.CANOLA_PRESS_MODULE,
                ModItems.FERMENTING_BARREL_MODULE,
                // Calciner
                ModItems.FURNACE_MODULE,
                ModItems.BLAST_FURNACE_MODULE,
                ModItems.SMOKER_MODULE,
                ModItems.CAMPFIRE_MODULE,
                ModItems.MEKANISM_SMELTING_MODULE,
                ModItems.ENDERIO_SMELTING_MODULE,
                // Germinator
                ModItems.CRYSTAL_MODULE,
                ModItems.CRYSTAL_DUST_MODULE,
                ModItems.CRYSTAL_CLUSTER_MODULE,
                ModItems.LARGE_CRYSTAL_BUD_MODULE,
                ModItems.MEDIUM_CRYSTAL_BUD_MODULE,
                ModItems.SMALL_CRYSTAL_BUD_MODULE,
                ModItems.PLANTING_MODULE,
                // Collapsor
                ModItems.MATTER_BALL_MODULE,
                ModItems.SINGULARITY_MODULE,
                ModItems.SINGULARITY_BLOCK_MODULE,
                // Synthesizer
                ModItems.CIRCUIT_CUTTER_MODULE,
                ModItems.CIRCUIT_CUTTER_PLUS_MODULE,
                // Disintegrator
                ModItems.AE_CRUSHING_MODULE,
                ModItems.MEKANISM_CRUSHING_MODULE,
                ModItems.ENDERIO_CRUSHING_MODULE,
                ModItems.ACTUALLY_ADDITIONS_CRUSHING_MODULE,
                ModItems.DECOMPOSITION_MODULE,
                ModItems.METEORITE_DISSOCIATOR_MODULE,
                ModItems.CRYSTAL_PULVERIZER_MODULE,
                ModItems.PULSE_CENTRIFUGE_MODULE,
                ModItems.PRECISION_SAWMILL_MODULE,
                ModItems.RECYCLER_MODULE,
                // Polymerizer
                ModItems.PROCESSOR_MODULE,
                ModItems.ALLOYING_MODULE_2X,
                ModItems.ALLOYING_MODULE_3X,
                ModItems.ECOP_PROCESSOR_ASSEMBLER_MODULE,
                ModItems.CIRCUIT_ETCHER_MODULE,
                ModItems.CRYSTAL_AGGREGATOR_MODULE,
                // Refluentor
                ModItems.DYEING_MODULE,
                ModItems.CHARGER_MODULE,
                ModItems.ENLIGHTENING_MODULE,
                ModItems.ATOMIC_RECONSTRUCTOR_MODULE,
                ModItems.EMPOWERER_MODULE,
                ModItems.ENERGIZING_ORB_MODULE,
                ModItems.GRAVITY_MODULE,
                ModItems.LIGHTNING_MODULE,
                ModItems.NATURAL_LIGHTNING_MODULE,
                ModItems.FIRMAMENT_CONVERSION_MODULE,
                ModItems.DATA_ENERGISTICS_CONVERSION_MODULE,
                ModItems.CRYSTAL_FIXER_MODULE,
                ModItems.CRYSTAL_ASSEMBLER_MODULE,
                ModItems.CRYSTAL_ASSEMBLER_PLUS_MODULE,
                ModItems.CRYSTAL_INFUSER_MODULE,
                ModItems.SLICE_N_SPLICE_MODULE,
                ModItems.SOUL_BINDER_MODULE,
                ModItems.TIME_TRANSFORM_MODULE,
                // Dreamweaver
                ModItems.CHEMICAL_INFUSER_MODULE,
                ModItems.ELECTROLYTIC_SEPARATOR_MODULE,
                ModItems.PIGMENT_MIXER_MODULE,
                ModItems.LIGHTNING_ASSEMBLY_MODULE,
                ModItems.LIGHTNING_SIMULATION_MODULE,
                ModItems.OVERLOAD_PROCESSING_MODULE,
                ModItems.DATA_REASSEMBLER_MODULE,
                ModItems.DATA_INTEGRATED_CHARGER_MODULE,
                ModItems.GRAVITY_FACTORY_MODULE,
                // Fusion Core
                ModItems.BASIC_FUSION_MODULE,
                ModItems.WYVERN_FUSION_MODULE,
                ModItems.DRACONIC_FUSION_MODULE,
                ModItems.CHAOTIC_FUSION_MODULE,
                ModItems.CREATE_MECHANICAL_CRAFTING_MODULE,
                ModItems.EC_BASIC_TABLE_MODULE,
                ModItems.EC_ADVANCED_TABLE_MODULE,
                ModItems.EC_ELITE_TABLE_MODULE,
                ModItems.EC_ULTIMATE_TABLE_MODULE,
                ModItems.EC_COMBINATION_MODULE,
                ModItems.EC_ENDER_CRAFTING_MODULE,
                ModItems.EC_FLUX_CRAFTING_MODULE,
                ModItems.AVARITIA_SCULK_TABLE_MODULE,
                ModItems.AVARITIA_NETHER_TABLE_MODULE,
                ModItems.AVARITIA_END_TABLE_MODULE,
                ModItems.AVARITIA_EXTREME_TABLE_MODULE,
                ModItems.AVARITIA_SMITHING_MODULE,
                ModItems.FD_COOKING_MODULE,
                ModItems.AVARITIA_COOKING_MODULE,
                // Create / Heating / Collapsor / Disintegrator / Calciner Compat
                ModItems.HEAT_MODULE,
                ModItems.SUPERHEAT_MODULE,
                ModItems.CREATE_COMPACTING_MODULE,
                ModItems.CREATE_COMPACTING_HEATED_MODULE,
                ModItems.CREATE_COMPACTING_SUPERHEATED_MODULE,
                ModItems.CREATE_MIXING_MODULE,
                ModItems.CREATE_MIXING_HEATED_MODULE,
                ModItems.CREATE_MIXING_SUPERHEATED_MODULE,
                ModItems.CREATE_SEQUENCED_ASSEMBLY_MODULE,
                ModItems.CREATE_MILLING_MODULE,
                ModItems.CREATE_CRUSHING_MODULE,
                ModItems.CREATE_SPLASHING_MODULE,
                ModItems.CREATE_HAUNTING_MODULE,
                ModItems.CREATE_POLISHING_MODULE,
                ModItems.FD_CUTTING_MODULE,
                ModItems.AVARITIA_STOVE_MODULE,
                ModItems.EC_COMPRESSOR_MODULE,
                ModItems.AVARITIA_COMPRESSOR_MODULE
        );
    }

    // Tab 1: Main Tab (Blocks, Machines, Fluid Buckets, Materials & General Items, ending with Presses)
    public static final Supplier<CreativeModeTab> SAKURA_MEMORIAL_ITEMS_TAB = CREATIVE_MODE_TAB.register(
            "sakura_memorial_items_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.SAKURA_CRYSTAL.get()))
                    .title(Component.translatable("creativetab.sakuramemorial.items_tab"))
                    .displayItems((params, output) -> {
                        Set<Item> excludedFromMain = new LinkedHashSet<>();
                        for (DeferredItem<Item> item : getToolsTabItems()) {
                            excludedFromMain.add(item.get());
                        }
                        List<DeferredItem<Item>> presses = getPressItems();
                        for (DeferredItem<Item> press : presses) {
                            excludedFromMain.add(press.get());
                        }

                        for (DeferredBlock<? extends Block> block : ModBlocks.ALL_BLOCKS) {
                            if (ModItems.isCompatModuleAvailable(block.asItem())) {
                                output.accept(block);
                            }
                        }
                        for (DeferredItem<? extends Item> item : ModItems.ALL_ITEMS) {
                            if (!excludedFromMain.contains(item.get()) && ModItems.isCompatModuleAvailable(item.get())) {
                                output.accept(item);
                            }
                        }
                        for (DeferredItem<Item> press : presses) {
                            output.accept(press);
                        }
                    })
                    .build()
    );

    // Tab 2: Functional Tab (Upgrade Cards, Molds, Modules)
    public static final Supplier<CreativeModeTab> SAKURA_MEMORIAL_TOOLS_TAB = CREATIVE_MODE_TAB.register(
            "sakura_memorial_tools_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.SAKURA_MEMORIAL_CARD.get()))
                    .title(Component.translatable("creativetab.sakuramemorial.tools_tab"))
                    .displayItems((params, output) -> {
                        for (DeferredItem<Item> item : getToolsTabItems()) {
                            if (ModItems.isCompatModuleAvailable(item.get())) {
                                output.accept(item);
                            }
                        }
                    })
                    .build()
    );

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
