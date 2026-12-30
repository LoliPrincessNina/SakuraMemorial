package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.ChangeDimensionTrigger;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Generates the standalone Sakura Memorial advancement tab and progression tree
 * via NeoForge 1.21.1 {@link AdvancementProvider}.
 */
public final class ModAdvancementProvider extends AdvancementProvider {

    private static final ResourceLocation TAB_BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            SakuraMemorial.MOD_ID,
            "textures/block/sakura_crystal_tiles.png"
    );

    private static final ResourceLocation WONDERLAND_TAB_BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            SakuraMemorial.MOD_ID,
            "textures/block/wonderland_stone_bricks.png"
    );

    public ModAdvancementProvider(
            PackOutput output,
            CompletableFuture<HolderLookup.Provider> registries,
            ExistingFileHelper existingFileHelper
    ) {
        super(output, registries, existingFileHelper, List.of(
                new SakuraMemorialAdvancements(),
                new AliceInWonderlandAdvancements()
        ));
    }

    private static ResourceLocation advId(String path) {
        return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path);
    }

    private static Component title(String key) {
        return Component.translatable("advancement." + SakuraMemorial.MOD_ID + "." + key + ".title");
    }

    private static Component description(String key) {
        return Component.translatable("advancement." + SakuraMemorial.MOD_ID + "." + key + ".description");
    }

    private static Advancement.Builder displayBuilder(
            AdvancementHolder parent,
            ItemLike icon,
            String key,
            AdvancementType type
    ) {
        return displayBuilder(parent, icon, key, type, false);
    }

    private static Advancement.Builder displayBuilder(
            AdvancementHolder parent,
            ItemLike icon,
            String key,
            AdvancementType type,
            boolean hidden
    ) {
        return Advancement.Builder.advancement()
                .parent(parent)
                .display(icon, title(key), description(key), null, type, true, true, hidden);
    }

    private static final class SakuraMemorialAdvancements implements AdvancementGenerator {

        @Override
        public void generate(
                HolderLookup.Provider registries,
                Consumer<AdvancementHolder> saver,
                ExistingFileHelper existingFileHelper
        ) {
            HolderLookup.RegistryLookup<Structure> structures = registries.lookupOrThrow(Registries.STRUCTURE);
            HolderLookup.RegistryLookup<Biome> biomes = registries.lookupOrThrow(Registries.BIOME);

            var hallHolder = structures.getOrThrow(ModWorldgen.SAKURA_MEMORIAL_HALL);
            var observatoryHolder = structures.getOrThrow(ModWorldgen.POLAR_OBSERVATORY);
            var shipHolder = structures.getOrThrow(ModWorldgen.LOST_ASTRAL_SHIP);
            var treeHolder = structures.getOrThrow(ModWorldgen.TREE_OF_MIRACLES);
            var cherryGroveHolder = biomes.getOrThrow(Biomes.CHERRY_GROVE);

            // ==================== Root Advancement ====================
            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(
                            ModItems.SAKURA_CRYSTAL.get(),
                            title("root"),
                            description("root"),
                            TAB_BACKGROUND,
                            AdvancementType.TASK,
                            true,
                            false,
                            false
                    )
                    .addCriterion("in_sakura_memorial_hall",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(hallHolder)))
                    .addCriterion("in_polar_observatory",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(observatoryHolder)))
                    .addCriterion("in_lost_astral_ship",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(shipHolder)))
                    .addCriterion("in_tree_of_miracles",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(treeHolder)))
                    .addCriterion("in_cherry_grove",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inBiome(cherryGroveHolder)))
                    .addCriterion("has_sakura_crystal",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SAKURA_CRYSTAL.get()))
                    .addCriterion("has_sakura_dye",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SAKURA_DYE.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("root"), existingFileHelper);

            // ==================== Branch 1: Worldgen Structures ====================
            AdvancementHolder visitHall = displayBuilder(
                    root, ModBlocks.SAKURA_CRYSTAL_CLUSTER.get(), "visit_sakura_memorial_hall", AdvancementType.TASK
            )
                    .addCriterion("in_sakura_memorial_hall",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(hallHolder)))
                    .save(saver, advId("visit_sakura_memorial_hall"), existingFileHelper);

            AdvancementHolder visitObservatory = displayBuilder(
                    visitHall, ModItems.GLACIAL_PRISM.get(), "visit_polar_observatory", AdvancementType.TASK
            )
                    .addCriterion("in_polar_observatory",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(observatoryHolder)))
                    .save(saver, advId("visit_polar_observatory"), existingFileHelper);

            AdvancementHolder visitShip = displayBuilder(
                    visitObservatory, ModItems.ASTRAL_INGOT.get(), "visit_lost_astral_ship", AdvancementType.TASK
            )
                    .addCriterion("in_lost_astral_ship",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(shipHolder)))
                    .save(saver, advId("visit_lost_astral_ship"), existingFileHelper);

            AdvancementHolder visitTree = displayBuilder(
                    visitShip, ModBlocks.SAKURA_MEMORIAL_RIURI.get(), "visit_tree_of_miracles", AdvancementType.GOAL
            )
                    .addCriterion("in_tree_of_miracles",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(treeHolder)))
                    .save(saver, advId("visit_tree_of_miracles"), existingFileHelper);

            displayBuilder(
                    visitTree, ModBlocks.SAKURA_MEMORIAL_BLOCK.get(), "all_structures", AdvancementType.CHALLENGE, true
            )
                    .rewards(AdvancementRewards.Builder.experience(100))
                    .addCriterion("in_sakura_memorial_hall",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(hallHolder)))
                    .addCriterion("in_polar_observatory",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(observatoryHolder)))
                    .addCriterion("in_lost_astral_ship",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(shipHolder)))
                    .addCriterion("in_tree_of_miracles",
                            PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inStructure(treeHolder)))
                    .requirements(AdvancementRequirements.Strategy.AND)
                    .save(saver, advId("all_structures"), existingFileHelper);

            // ==================== Branch 2: Core Materials & Singleblock Industry ====================
            AdvancementHolder sakuraIngot = displayBuilder(
                    root, ModItems.SAKURA_INGOT.get(), "sakura_ingot", AdvancementType.TASK
            )
                    .addCriterion("has_sakura_ingot",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SAKURA_INGOT.get()))
                    .save(saver, advId("sakura_ingot"), existingFileHelper);

            AdvancementHolder sakuraMachineCore = displayBuilder(
                    sakuraIngot, ModBlocks.SAKURA_MACHINE_CORE.get(), "sakura_machine_core", AdvancementType.TASK
            )
                    .addCriterion("has_sakura_machine_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_MACHINE_CORE.get()))
                    .save(saver, advId("sakura_machine_core"), existingFileHelper);

            displayBuilder(
                    sakuraMachineCore, ModBlocks.SAKURA_GENERATOR.get(), "sakura_generator", AdvancementType.TASK
            )
                    .addCriterion("has_sakura_generator",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_GENERATOR.get()))
                    .save(saver, advId("sakura_generator"), existingFileHelper);

            AdvancementHolder sakuraForger = displayBuilder(
                    sakuraMachineCore, ModBlocks.SAKURA_FORGER.get(), "sakura_forger", AdvancementType.TASK
            )
                    .addCriterion("has_sakura_forger",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_FORGER.get()))
                    .save(saver, advId("sakura_forger"), existingFileHelper);

            AdvancementHolder filledModule = displayBuilder(
                    sakuraForger, ModItems.FILLED_MODULE.get(), "filled_module", AdvancementType.TASK
            )
                    .addCriterion("has_filled_module",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.FILLED_MODULE.get()))
                    .save(saver, advId("filled_module"), existingFileHelper);

            displayBuilder(
                    filledModule, ModItems.SAKURA_MEMORIAL_CARD.get(), "automation_cards", AdvancementType.TASK
            )
                    .addCriterion("has_memory_card",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SAKURA_MEMORIAL_CARD.get()))
                    .addCriterion("has_ae_output_card",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.AE_OUTPUT_CARD.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("automation_cards"), existingFileHelper);

            AdvancementHolder glacialAndAstral = displayBuilder(
                    sakuraMachineCore, ModItems.GLACIAL_PRISM.get(), "glacial_and_astral", AdvancementType.TASK
            )
                    .addCriterion("has_glacial_prism",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.GLACIAL_PRISM.get()))
                    .addCriterion("has_astral_ingot",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.ASTRAL_INGOT.get()))
                    .addCriterion("has_enlightened_astral_ingot",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.ENLIGHTENED_ASTRAL_INGOT.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("glacial_and_astral"), existingFileHelper);

            AdvancementHolder memorialAlloy = displayBuilder(
                    glacialAndAstral, ModItems.SAKURA_MEMORIAL_ALLOY.get(), "sakura_memorial_alloy", AdvancementType.GOAL
            )
                    .addCriterion("has_sakura_memorial_alloy",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SAKURA_MEMORIAL_ALLOY.get()))
                    .save(saver, advId("sakura_memorial_alloy"), existingFileHelper);

            AdvancementHolder memorialProcessor = displayBuilder(
                    memorialAlloy, ModItems.SAKURA_MEMORIAL_PROCESSOR.get(), "sakura_memorial_processor", AdvancementType.TASK
            )
                    .addCriterion("has_sakura_memorial_processor",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SAKURA_MEMORIAL_PROCESSOR.get()))
                    .save(saver, advId("sakura_memorial_processor"), existingFileHelper);

            // ==================== Branch 3: 7-Tier Energy Cells & Upgrade Cards ====================
            AdvancementHolder energyCellSakura = displayBuilder(
                    sakuraMachineCore, ModBlocks.ENERGY_CELL_SAKURA.get(), "energy_cell_sakura", AdvancementType.TASK
            )
                    .addCriterion("has_energy_cell_sakura",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.ENERGY_CELL_SAKURA.get()))
                    .save(saver, advId("energy_cell_sakura"), existingFileHelper);

            AdvancementHolder upgradeCardsSakura = displayBuilder(
                    energyCellSakura, ModItems.SAKURA_ACCELERATION_CARD.get(), "upgrade_cards_sakura", AdvancementType.TASK
            )
                    .addCriterion("has_acc",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SAKURA_ACCELERATION_CARD.get()))
                    .addCriterion("has_energy",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SAKURA_ENERGY_CARD.get()))
                    .addCriterion("has_capacity",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SAKURA_CAPACITY_CARD.get()))
                    .addCriterion("has_parallel",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SAKURA_PARALLEL_CARD.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("upgrade_cards_sakura"), existingFileHelper);

            AdvancementHolder energyCellMemorial = displayBuilder(
                    upgradeCardsSakura, ModBlocks.ENERGY_CELL_MEMORIAL.get(), "energy_cell_memorial", AdvancementType.GOAL
            )
                    .addCriterion("has_energy_cell_memorial",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.ENERGY_CELL_MEMORIAL.get()))
                    .save(saver, advId("energy_cell_memorial"), existingFileHelper);

            displayBuilder(
                    energyCellMemorial, ModItems.GENESIS_ACCELERATION_CARD.get(), "genesis_tier_mastery", AdvancementType.CHALLENGE, true
            )
                    .rewards(AdvancementRewards.Builder.experience(250))
                    .addCriterion("has_genesis_cell",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.ENERGY_CELL_GENESIS.get()))
                    .addCriterion("has_genesis_acc",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.GENESIS_ACCELERATION_CARD.get()))
                    .addCriterion("has_genesis_energy",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.GENESIS_ENERGY_CARD.get()))
                    .addCriterion("has_genesis_capacity",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.GENESIS_CAPACITY_CARD.get()))
                    .addCriterion("has_genesis_parallel",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.GENESIS_PARALLEL_CARD.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("genesis_tier_mastery"), existingFileHelper);

            // ==================== Branch 4: Endgame Gear & Arsenal ====================
            displayBuilder(
                    memorialProcessor, ModItems.MEMORIAL_STAFF.get(), "memorial_staff", AdvancementType.TASK
            )
                    .addCriterion("has_memorial_staff",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MEMORIAL_STAFF.get()))
                    .save(saver, advId("memorial_staff"), existingFileHelper);

            displayBuilder(
                    memorialProcessor, ModItems.CRYO_SABER.get(), "cryo_saber", AdvancementType.GOAL
            )
                    .addCriterion("has_cryo_saber",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.CRYO_SABER.get()))
                    .save(saver, advId("cryo_saber"), existingFileHelper);

            displayBuilder(
                    memorialProcessor, ModItems.AURORA_BOW.get(), "aurora_bow", AdvancementType.GOAL
            )
                    .addCriterion("has_aurora_bow",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.AURORA_BOW.get()))
                    .save(saver, advId("aurora_bow"), existingFileHelper);

            displayBuilder(
                    memorialProcessor, ModItems.COSMILITE_OMNI_TOOL.get(), "cosmilite_omni_tool", AdvancementType.CHALLENGE
            )
                    .rewards(AdvancementRewards.Builder.experience(100))
                    .addCriterion("has_cosmilite_omni_tool",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.COSMILITE_OMNI_TOOL.get()))
                    .save(saver, advId("cosmilite_omni_tool"), existingFileHelper);

            displayBuilder(
                    memorialProcessor, ModItems.MEMORIAL_RIURI_PLUME.get(), "memorial_riuri_armor", AdvancementType.CHALLENGE
            )
                    .rewards(AdvancementRewards.Builder.experience(150))
                    .addCriterion("has_veil",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MEMORIAL_RIURI_VEIL.get()))
                    .addCriterion("has_plume",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MEMORIAL_RIURI_PLUME.get()))
                    .addCriterion("has_silks",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MEMORIAL_RIURI_SILKS.get()))
                    .addCriterion("has_chimes",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MEMORIAL_RIURI_CHIMES.get()))
                    .requirements(AdvancementRequirements.Strategy.AND)
                    .save(saver, advId("memorial_riuri_armor"), existingFileHelper);

            // ==================== Branch 5: High-Tier Machines, Megastructures & Genesis Finale ====================
            AdvancementHolder memorialMachineCore = displayBuilder(
                    memorialProcessor, ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(), "memorial_machine_core", AdvancementType.GOAL
            )
                    .addCriterion("has_memorial_machine_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get()))
                    .save(saver, advId("memorial_machine_core"), existingFileHelper);

            displayBuilder(
                    memorialMachineCore, ModBlocks.SAKURA_MEMORIAL_DRIVE.get(), "memorial_me_network", AdvancementType.TASK
            )
                    .addCriterion("has_drive",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_MEMORIAL_DRIVE.get()))
                    .addCriterion("has_pattern_provider",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get()))
                    .addCriterion("has_interface",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_MEMORIAL_INTERFACE.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("memorial_me_network"), existingFileHelper);

            AdvancementHolder flagshipMachines = displayBuilder(
                    memorialMachineCore, ModBlocks.SAKURA_DREAMWEAVER.get(), "flagship_machines", AdvancementType.GOAL
            )
                    .addCriterion("has_dreamweaver",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_DREAMWEAVER.get()))
                    .addCriterion("has_fabricator",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_FABRICATOR.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("flagship_machines"), existingFileHelper);

            AdvancementHolder miracleMatter = displayBuilder(
                    flagshipMachines, ModItems.MIRACLE_MATTER.get(), "miracle_matter", AdvancementType.GOAL
            )
                    .addCriterion("has_miracle_matter",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MIRACLE_MATTER.get()))
                    .save(saver, advId("miracle_matter"), existingFileHelper);

            AdvancementHolder miracleProcessor = displayBuilder(
                    miracleMatter, ModItems.MIRACLE_PROCESSOR.get(), "miracle_processor", AdvancementType.TASK
            )
                    .addCriterion("has_miracle_processor",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MIRACLE_PROCESSOR.get()))
                    .save(saver, advId("miracle_processor"), existingFileHelper);

            AdvancementHolder dreamwand = displayBuilder(
                    miracleProcessor, ModItems.DREAMWAND.get(), "dreamwand", AdvancementType.TASK
            )
                    .addCriterion("has_dreamwand",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.DREAMWAND.get()))
                    .save(saver, advId("dreamwand"), existingFileHelper);

            AdvancementHolder astralSpire = displayBuilder(
                    dreamwand, ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get(), "astral_convergence_spire", AdvancementType.GOAL
            )
                    .addCriterion("has_astral_spire_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get()))
                    .save(saver, advId("astral_convergence_spire"), existingFileHelper);

            displayBuilder(
                    astralSpire, ModFluids.STELLAR_PERMAFROST.bucket().get(), "stellar_permafrost", AdvancementType.TASK
            )
                    .addCriterion("has_stellar_permafrost_bucket",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModFluids.STELLAR_PERMAFROST.bucket().get()))
                    .save(saver, advId("stellar_permafrost"), existingFileHelper);

            AdvancementHolder permafrostPantheon = displayBuilder(
                    dreamwand, ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get(), "permafrost_pantheon", AdvancementType.GOAL
            )
                    .addCriterion("has_permafrost_pantheon_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get()))
                    .save(saver, advId("permafrost_pantheon"), existingFileHelper);

            displayBuilder(
                    permafrostPantheon, ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get(), "somnium_planisphere", AdvancementType.GOAL
            )
                    .addCriterion("has_somnium_planisphere_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get()))
                    .save(saver, advId("somnium_planisphere"), existingFileHelper);

            displayBuilder(
                    permafrostPantheon, ModBlocks.SAKURA_WONDERLAND_CORE.get(), "sakura_wonderland", AdvancementType.GOAL
            )
                    .addCriterion("has_sakura_wonderland_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_WONDERLAND_CORE.get()))
                    .save(saver, advId("sakura_wonderland"), existingFileHelper);

            Advancement.Builder infiniteCellBuilder = displayBuilder(
                    permafrostPantheon,
                    ModItems.INFINITE_CELLS.get(SakuraInfiniteCellType.WATER).get(),
                    "infinite_cell",
                    AdvancementType.GOAL
            );
            for (var entry : ModItems.INFINITE_CELLS.entrySet()) {
                SakuraInfiniteCellType type = entry.getKey();
                if (!type.requiresChemicalMods() && type != SakuraInfiniteCellType.CUSTOM) {
                    infiniteCellBuilder.addCriterion(
                            "has_inf_" + type.getId(),
                            InventoryChangeTrigger.TriggerInstance.hasItems(entry.getValue().get())
                    );
                }
            }
            infiniteCellBuilder
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("infinite_cell"), existingFileHelper);

            AdvancementHolder fathomlessSigil = displayBuilder(
                    permafrostPantheon, ModItems.FATHOMLESS_SIGIL.get(), "fathomless_sigil", AdvancementType.CHALLENGE
            )
                    .rewards(AdvancementRewards.Builder.experience(150))
                    .addCriterion("has_fathomless_sigil",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.FATHOMLESS_SIGIL.get()))
                    .save(saver, advId("fathomless_sigil"), existingFileHelper);

            AdvancementHolder mnemosyneAthenaeum = displayBuilder(
                    fathomlessSigil, ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get(), "mnemosyne_athenaeum", AdvancementType.CHALLENGE
            )
                    .rewards(AdvancementRewards.Builder.experience(200))
                    .addCriterion("has_mnemosyne_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get()))
                    .save(saver, advId("mnemosyne_athenaeum"), existingFileHelper);

            Advancement.Builder omniverseBuilder = displayBuilder(
                    mnemosyneAthenaeum,
                    ModBlocks.MNEMOSYNE_UNITS.get(MnemosyneUnitKind.STORAGE_OMNIVERSE).get(),
                    "mnemosyne_omniverse",
                    AdvancementType.CHALLENGE,
                    true
            ).rewards(AdvancementRewards.Builder.experience(200));
            for (MnemosyneUnitKind kind : List.of(
                    MnemosyneUnitKind.STORAGE_OMNIVERSE,
                    MnemosyneUnitKind.INFINITE_FLUIDS,
                    MnemosyneUnitKind.INFINITE_TERRAIN,
                    MnemosyneUnitKind.INFINITE_STONE,
                    MnemosyneUnitKind.INFINITE_FROST,
                    MnemosyneUnitKind.INFINITE_DYE,
                    MnemosyneUnitKind.INFINITE_SAKURA,
                    MnemosyneUnitKind.INFINITE_AE2,
                    MnemosyneUnitKind.INFINITE_ESSENCE,
                    MnemosyneUnitKind.INFINITE_MONUMENT
            )) {
                var block = ModBlocks.MNEMOSYNE_UNITS.get(kind);
                if (block != null) {
                    omniverseBuilder.addCriterion(
                            "has_" + kind.getId(),
                            InventoryChangeTrigger.TriggerInstance.hasItems(block.get())
                    );
                }
            }
            omniverseBuilder
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("mnemosyne_omniverse"), existingFileHelper);

            displayBuilder(
                    mnemosyneAthenaeum, ModBlocks.MNEMOSYNE_ATHENAEUM_CHANDELIER.get(), "grand_architect", AdvancementType.CHALLENGE, true
            )
                    .rewards(AdvancementRewards.Builder.experience(300))
                    .addCriterion("has_astral_spire_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get()))
                    .addCriterion("has_permafrost_pantheon_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get()))
                    .addCriterion("has_somnium_planisphere_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get()))
                    .addCriterion("has_sakura_wonderland_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_WONDERLAND_CORE.get()))
                    .addCriterion("has_mnemosyne_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get()))
                    .requirements(AdvancementRequirements.Strategy.AND)
                    .save(saver, advId("grand_architect"), existingFileHelper);

            AdvancementHolder genesisCodex = displayBuilder(
                    fathomlessSigil, ModItems.GENESIS_CODEX.get(), "genesis_codex", AdvancementType.CHALLENGE, true
            )
                    .rewards(AdvancementRewards.Builder.experience(300))
                    .addCriterion("has_genesis_codex",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.GENESIS_CODEX.get()))
                    .save(saver, advId("genesis_codex"), existingFileHelper);

            displayBuilder(
                    genesisCodex, ModItems.CREATIVE_SAKURA_MEMORIAL_CELL.get(), "creative_cell", AdvancementType.CHALLENGE, true
            )
                    .rewards(AdvancementRewards.Builder.experience(500))
                    .addCriterion("has_creative_cell",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.CREATIVE_SAKURA_MEMORIAL_CELL.get()))
                    .save(saver, advId("creative_cell"), existingFileHelper);
        }
    }

    private static final class AliceInWonderlandAdvancements implements AdvancementGenerator {

        @Override
        public void generate(
                HolderLookup.Provider registries,
                Consumer<AdvancementHolder> saver,
                ExistingFileHelper existingFileHelper
        ) {
            AdvancementHolder root = Advancement.Builder.advancement()
                    .display(
                            ModBlocks.SAKURA_WONDERLAND_CORE.get(),
                            title("alice_in_wonderland.root"),
                            description("alice_in_wonderland.root"),
                            WONDERLAND_TAB_BACKGROUND,
                            AdvancementType.TASK,
                            true,
                            false,
                            false
                    )
                    .addCriterion("has_wonderland_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.SAKURA_WONDERLAND_CORE.get()))
                    .save(saver, advId("alice_in_wonderland/root"), existingFileHelper);

            AdvancementHolder rabbitEgg = displayBuilder(
                    root, ModItems.WHITE_RABBIT_EGG.get(), "alice_in_wonderland.white_rabbit_egg", AdvancementType.TASK
            )
                    .addCriterion("has_white_rabbit_egg",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.WHITE_RABBIT_EGG.get()))
                    .save(saver, advId("alice_in_wonderland/white_rabbit_egg"), existingFileHelper);

            AdvancementHolder enterWonderland = displayBuilder(
                    rabbitEgg, ModBlocks.LOOKING_GLASS_ANCHOR.get(), "alice_in_wonderland.enter_wonderland", AdvancementType.TASK
            )
                    .rewards(AdvancementRewards.Builder.experience(50))
                    .addCriterion("entered_wonderland",
                            ChangeDimensionTrigger.TriggerInstance.changedDimensionTo(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL))
                    .save(saver, advId("alice_in_wonderland/enter_wonderland"), existingFileHelper);

            AdvancementHolder sizeMagic = displayBuilder(
                    enterWonderland, ModItems.DRINK_ME_BOTTLE.get(), "alice_in_wonderland.size_magic", AdvancementType.TASK
            )
                    .addCriterion("has_eat_me",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.EAT_ME_CAKE.get()))
                    .addCriterion("has_drink_me",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.DRINK_ME_BOTTLE.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("alice_in_wonderland/size_magic"), existingFileHelper);

            displayBuilder(
                    sizeMagic, ModBlocks.WHITE_RABBIT_PLUSH.get(), "alice_in_wonderland.secret_souvenirs", AdvancementType.GOAL
            )
                    .rewards(AdvancementRewards.Builder.experience(100))
                    .addCriterion("has_rabbit_plush",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.WHITE_RABBIT_PLUSH.get()))
                    .addCriterion("has_royal_teaset",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.ROYAL_ROSE_TEASET.get()))
                    .requirements(AdvancementRequirements.Strategy.AND)
                    .save(saver, advId("alice_in_wonderland/secret_souvenirs"), existingFileHelper);

            displayBuilder(
                    enterWonderland, ModItems.WHITE_RABBIT_POCKET_WATCH.get(), "alice_in_wonderland.pocket_watch", AdvancementType.TASK
            )
                    .addCriterion("has_pocket_watch",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.WHITE_RABBIT_POCKET_WATCH.get()))
                    .save(saver, advId("alice_in_wonderland/pocket_watch"), existingFileHelper);

            displayBuilder(
                    enterWonderland, ModItems.ROYAL_JABBERWOCK_BANQUET.get(), "alice_in_wonderland.wonderland_feast", AdvancementType.TASK
            )
                    .addCriterion("has_tart",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.QUEEN_STOLEN_BERRY_TART.get()))
                    .addCriterion("has_hare",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.MAD_TEA_GLAZED_HARE.get()))
                    .addCriterion("has_dodo",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.CAUCUS_HERB_ROAST_DODO.get()))
                    .addCriterion("has_stew",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.TULGEY_MUSHROOM_GRYPHON_STEW.get()))
                    .addCriterion("has_banquet",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.ROYAL_JABBERWOCK_BANQUET.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("alice_in_wonderland/wonderland_feast"), existingFileHelper);

            displayBuilder(
                    enterWonderland, ModItems.WHITE_QUEEN_CROWN_CHARM.get(), "alice_in_wonderland.chess_promotion", AdvancementType.GOAL
            )
                    .rewards(AdvancementRewards.Builder.experience(100))
                    .addCriterion("has_white_queen_charm",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.WHITE_QUEEN_CROWN_CHARM.get()))
                    .save(saver, advId("alice_in_wonderland/chess_promotion"), existingFileHelper);

            displayBuilder(
                    enterWonderland, ModBlocks.CHRONO_WATCH_ACCELERATOR.get(), "alice_in_wonderland.wonderland_ae2", AdvancementType.GOAL
            )
                    .addCriterion("has_lg_pp",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.LOOKING_GLASS_PATTERN_PROVIDER.get()))
                    .addCriterion("has_cheshire",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.CHESHIRE_PHASE_CONNECTOR.get()))
                    .addCriterion("has_chrono",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.CHRONO_WATCH_ACCELERATOR.get()))
                    .addCriterion("has_anchor",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModBlocks.FOUR_SUIT_CELESTIAL_ANCHOR.get()))
                    .requirements(AdvancementRequirements.Strategy.OR)
                    .save(saver, advId("alice_in_wonderland/wonderland_ae2"), existingFileHelper);

            AdvancementHolder vorpalSword = displayBuilder(
                    enterWonderland, ModItems.VORPAL_SWORD.get(), "alice_in_wonderland.vorpal_sword", AdvancementType.GOAL
            )
                    .rewards(AdvancementRewards.Builder.experience(120))
                    .addCriterion("has_vorpal_sword",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.VORPAL_SWORD.get()))
                    .save(saver, advId("alice_in_wonderland/vorpal_sword"), existingFileHelper);

            displayBuilder(
                    vorpalSword, ModItems.HEART_SOVEREIGN_CORE.get(), "alice_in_wonderland.queen_of_hearts", AdvancementType.CHALLENGE
            )
                    .rewards(AdvancementRewards.Builder.experience(300))
                    .addCriterion("has_heart_sovereign_core",
                            InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.HEART_SOVEREIGN_CORE.get()))
                    .save(saver, advId("alice_in_wonderland/queen_of_hearts"), existingFileHelper);
        }
    }
}
