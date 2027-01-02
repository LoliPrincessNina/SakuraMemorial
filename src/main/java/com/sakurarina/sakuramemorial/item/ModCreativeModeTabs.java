package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class ModCreativeModeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SakuraMemorial.MOD_ID);

    /**
     * Strict display order for Tab 2 (Modules & Upgrades):
     * 1. Upgrade Cards: Acceleration -> Parallel -> Energy -> Capacity -> AE Output -> Environment Cards
     * 2. Modules: Blank module, unconfigured filled module, followed by all configured filled_module variants
     *    (configured variants are hidden from the JEI sidebar by SakuraMemorialJeiPlugin)
     */
    private static List<DeferredItem<? extends Item>> getToolsTabItems() {
        return List.of(
                // 1. 7-tier Upgrade Cards (aligned with GuideME upgrades/ order)
                ModItems.SAKURA_ACCELERATION_CARD,
                ModItems.GLACIAL_ACCELERATION_CARD,
                ModItems.ASTRAL_ACCELERATION_CARD,
                ModItems.MEMORIAL_ACCELERATION_CARD,
                ModItems.MIRACLE_ACCELERATION_CARD,
                ModItems.FATHOMLESS_ACCELERATION_CARD,
                ModItems.GENESIS_ACCELERATION_CARD,
                ModItems.SAKURA_PARALLEL_CARD,
                ModItems.GLACIAL_PARALLEL_CARD,
                ModItems.ASTRAL_PARALLEL_CARD,
                ModItems.MEMORIAL_PARALLEL_CARD,
                ModItems.MIRACLE_PARALLEL_CARD,
                ModItems.FATHOMLESS_PARALLEL_CARD,
                ModItems.GENESIS_PARALLEL_CARD,
                ModItems.SAKURA_ENERGY_CARD,
                ModItems.GLACIAL_ENERGY_CARD,
                ModItems.ASTRAL_ENERGY_CARD,
                ModItems.MEMORIAL_ENERGY_CARD,
                ModItems.MIRACLE_ENERGY_CARD,
                ModItems.FATHOMLESS_ENERGY_CARD,
                ModItems.GENESIS_ENERGY_CARD,
                ModItems.SAKURA_CAPACITY_CARD,
                ModItems.GLACIAL_CAPACITY_CARD,
                ModItems.ASTRAL_CAPACITY_CARD,
                ModItems.MEMORIAL_CAPACITY_CARD,
                ModItems.MIRACLE_CAPACITY_CARD,
                ModItems.FATHOMLESS_CAPACITY_CARD,
                ModItems.GENESIS_CAPACITY_CARD,
                ModItems.AE_OUTPUT_CARD,
                ModItems.BIOME_CARD,
                ModItems.DIMENSION_CARD,
                ModItems.HEIGHT_CARD,

                // 2. Dual Modules (base blank + unconfigured filled; configured variants appended in displayItems)
                ModItems.BLANK_MODULE,
                ModItems.FILLED_MODULE
        );
    }

    /**
     * Returns all blocks in unified category &amp; progression order shared by Creative Tab 1
     * and the JEI ingredient sidebar (JEI locks its item order to Creative Tab order):
     * <ol>
     *   <li>Ores &amp; Budding Sakura Crystal Clusters</li>
     *   <li>Tiered Crystal / Pearl / Metal / Prism / Astral / Looking-Glass / Riuri Building Blocks</li>
     *   <li>Machine Cores, Pedestal, Monoliths &amp; All 20 Single-Block Machines</li>
     *   <li>All AE2 Network Devices (Drive, Pattern Provider, Interface, 7 Energy Cells, Twin-Star Bridge, Wonderland×AE2 Devices)</li>
     *   <li>All 5 Multiblock Families (Astral Spire → Permafrost Pantheon → Somnium Planisphere → Sakura Wonderland → Mnemosyne Athenaeum)</li>
     *   <li>Alice in Wonderland Terrain, Tumtum Wood, Tea-Blossom Wood, Mushrooms/Roses, Chessboard &amp; Palace</li>
     *   <li>Plushies, Royal Teaset &amp; All 17 Character Fumos</li>
     * </ol>
     */
    public static List<DeferredBlock<? extends Block>> getOrderedBlocksForDisplay() {
        List<DeferredBlock<? extends Block>> ores = List.of(
                ModBlocks.SAKURA_ORE,
                ModBlocks.GLACIAL_ORE,
                ModBlocks.ASTRAL_ORE,
                ModBlocks.LOOKING_GLASS_ORE
        );
        List<DeferredBlock<? extends Block>> buddingCrystals = List.of(
                ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL,
                ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL,
                ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL,
                ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL,
                ModBlocks.SMALL_SAKURA_CRYSTAL_BUD,
                ModBlocks.MEDIUM_SAKURA_CRYSTAL_BUD,
                ModBlocks.LARGE_SAKURA_CRYSTAL_BUD,
                ModBlocks.SAKURA_CRYSTAL_CLUSTER
        );
        List<DeferredBlock<? extends Block>> sakuraMetalFamily = List.of(
                ModBlocks.SAKURA_BLOCK,
                ModBlocks.GALVANIZED_SAKURA_BLOCK,
                ModBlocks.SAKURA_TILES,
                ModBlocks.CRACKED_SAKURA_TILES,
                ModBlocks.SAKURA_PILLAR,
                ModBlocks.CHISELED_SAKURA_BLOCK,
                ModBlocks.SAKURA_STAIRS,
                ModBlocks.SAKURA_SLAB,
                ModBlocks.SAKURA_WALL,
                ModBlocks.SAKURA_TRAPDOOR,
                ModBlocks.SAKURA_DOOR
        );
        List<DeferredBlock<? extends Block>> lookingGlassBuilding = List.of(
                ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK,
                ModBlocks.LOOKING_GLASS_BLOCK,
                ModBlocks.LOOKING_GLASS_ANCHOR
        );
        List<DeferredBlock<? extends Block>> extraAe2Devices = List.of(
                ModBlocks.TWIN_STAR_QUANTUM_BRIDGE,
                ModBlocks.LOOKING_GLASS_PATTERN_PROVIDER,
                ModBlocks.CHESHIRE_PHASE_CONNECTOR,
                ModBlocks.CHRONO_WATCH_ACCELERATOR,
                ModBlocks.FOUR_SUIT_CELESTIAL_ANCHOR
        );
        List<DeferredBlock<? extends Block>> tumtumWoodSet = List.of(
                ModBlocks.TUMTUM_LOG,
                ModBlocks.TUMTUM_WOOD,
                ModBlocks.STRIPPED_TUMTUM_LOG,
                ModBlocks.STRIPPED_TUMTUM_WOOD,
                ModBlocks.TUMTUM_PLANKS,
                ModBlocks.TUMTUM_STAIRS,
                ModBlocks.TUMTUM_SLAB,
                ModBlocks.TUMTUM_FENCE,
                ModBlocks.TUMTUM_FENCE_GATE,
                ModBlocks.TUMTUM_DOOR,
                ModBlocks.TUMTUM_TRAPDOOR,
                ModBlocks.TUMTUM_LEAVES,
                ModBlocks.TUMTUM_SAPLING
        );
        List<DeferredBlock<? extends Block>> teaBlossomWoodSet = List.of(
                ModBlocks.TEA_BLOSSOM_LOG,
                ModBlocks.TEA_BLOSSOM_WOOD,
                ModBlocks.STRIPPED_TEA_BLOSSOM_LOG,
                ModBlocks.STRIPPED_TEA_BLOSSOM_WOOD,
                ModBlocks.TEA_BLOSSOM_PLANKS,
                ModBlocks.TEA_BLOSSOM_STAIRS,
                ModBlocks.TEA_BLOSSOM_SLAB,
                ModBlocks.TEA_BLOSSOM_FENCE,
                ModBlocks.TEA_BLOSSOM_FENCE_GATE,
                ModBlocks.TEA_BLOSSOM_DOOR,
                ModBlocks.TEA_BLOSSOM_TRAPDOOR,
                ModBlocks.TEA_BLOSSOM_LEAVES,
                ModBlocks.TEA_BLOSSOM_SAPLING
        );

        Set<DeferredBlock<? extends Block>> relocated = new LinkedHashSet<>();
        relocated.addAll(ores);
        relocated.addAll(buddingCrystals);
        relocated.addAll(sakuraMetalFamily);
        relocated.addAll(lookingGlassBuilding);
        relocated.addAll(extraAe2Devices);
        relocated.addAll(tumtumWoodSet);
        relocated.addAll(teaBlossomWoodSet);

        Set<DeferredBlock<? extends Block>> ordered = new LinkedHashSet<>(ModBlocks.ALL_BLOCKS.size());
        // 1. Ores & Budding Crystals first (unified resource-generation blocks)
        ordered.addAll(ores);
        ordered.addAll(buddingCrystals);

        boolean insertedWoods = false;
        for (DeferredBlock<? extends Block> block : ModBlocks.ALL_BLOCKS) {
            if (relocated.contains(block)) {
                if (!insertedWoods && (block == ModBlocks.STRIPPED_TUMTUM_LOG || block == ModBlocks.TUMTUM_LOG)) {
                    ordered.addAll(tumtumWoodSet);
                    ordered.addAll(teaBlossomWoodSet);
                    insertedWoods = true;
                }
                continue;
            }
            if (block == ModBlocks.GLACIAL_PRISM_BLOCK) {
                ordered.addAll(sakuraMetalFamily);
            } else if (block == ModBlocks.SAKURA_RIURI) {
                ordered.addAll(lookingGlassBuilding);
            }
            ordered.add(block);
            if (block == ModBlocks.ENERGY_CELL_GENESIS) {
                ordered.addAll(extraAe2Devices);
            }
        }
        // Guarantee zero blocks are ever omitted
        ordered.addAll(ModBlocks.ALL_BLOCKS);
        return new ArrayList<>(ordered);
    }

    /**
     * Returns all items in unified category &amp; progression order shared by Creative Tab 1
     * and the JEI ingredient sidebar (keeping fluid buckets' internal order intact):
     * <ol>
     *   <li>Core &amp; Wonderland Materials, Endgame Relics &amp; Genesis Codex</li>
     *   <li>Dusts, Nuggets &amp; Coins</li>
     *   <li>AE2 Presses, Circuits, Processors, Cable &amp; Storage Cells</li>
     *   <li>All Tools, AE2 Linkers, Weapons, Armor, Curios &amp; Music Disc</li>
     *   <li>All Wonderland Drinks, Ingredients, Meats &amp; Gourmet Dishes</li>
     *   <li>All 17 Spawn Eggs grouped together</li>
     *   <li>All Fluid Buckets (registration order preserved)</li>
     * </ol>
     */
    public static List<DeferredItem<? extends Item>> getOrderedItemsForDisplay() {
        List<DeferredItem<? extends Item>> coreMaterials = List.of(
                ModItems.SAKURA_DYE,
                ModItems.SAKURA_CRYSTAL,
                ModItems.GALVANIZED_SAKURA_CRYSTAL,
                ModItems.SAKURA_PEARL,
                ModItems.GALVANIZED_SAKURA_PEARL,
                ModItems.SAKURA_INGOT,
                ModItems.GALVANIZED_SAKURA_INGOT,
                ModItems.GLACIAL_PRISM,
                ModItems.STARDUST_SHARD,
                ModItems.ASTRAL_INGOT,
                ModItems.ENLIGHTENED_ASTRAL_INGOT,
                ModItems.SAKURA_MEMORIAL_ALLOY,
                ModItems.MEMORIAL_FOLIO,
                ModItems.MIRACLE_MATTER,
                ModItems.LOOKING_GLASS_CRYSTAL,
                ModItems.JABBERWOCK_SCALE,
                ModItems.JABBERWOCK_EYE,
                ModItems.QUEEN_SUMMON_SEAL,
                ModItems.HEART_SOVEREIGN_CORE
        );
        List<DeferredItem<? extends Item>> relicsAndGenesis = List.of(
                ModItems.ACOLYTE_RELIC,
                ModItems.SAKURA_RELIC,
                ModItems.GLACIAL_RELIC,
                ModItems.ASTRAL_RELIC,
                ModItems.MEMORIAL_RELIC,
                ModItems.MIRACLE_RELIC,
                ModItems.FATHOMLESS_SIGIL,
                ModItems.THE_COMMUNITY,
                ModItems.HIZAKURA_INGOT,
                ModItems.DREAM_ASHES,
                ModItems.EXO_PRISM,
                ModItems.YUZAKURA_INGOT,
                ModItems.MYRIAD_FEAST,
                ModItems.HYAKKA_CROWN,
                ModItems.BANBOKU_HEART,
                ModItems.BOUNTIFUL_SHEAF,
                ModItems.EVERGROWING_SOIL,
                ModItems.CELESTIAL_WOOD,
                ModItems.CALABASH_VINE,
                ModItems.ELEMENTAL_CORE,
                ModItems.SHINRA_ESSENCE,
                ModItems.GENESIS_CODEX
        );
        List<DeferredItem<? extends Item>> dustsNuggetsCoins = List.of(
                ModItems.SAKURA_CRYSTAL_DUST,
                ModItems.SAKURA_PEARL_DUST,
                ModItems.SAKURA_DUST,
                ModItems.GLACIAL_DUST,
                ModItems.ASTRAL_DUST,
                ModItems.SAKURA_MEMORIAL_DUST,
                ModItems.SAKURA_NUGGET,
                ModItems.ASTRAL_NUGGET,
                ModItems.SAKURA_MEMORIAL_NUGGET,
                ModItems.COPPER_COIN,
                ModItems.IRON_COIN,
                ModItems.GOLD_COIN,
                ModItems.SAKURA_COIN,
                ModItems.DIAMOND_COIN,
                ModItems.GLACIAL_COIN,
                ModItems.NETHERITE_COIN,
                ModItems.SAKURA_MEMORIAL_COIN,
                ModItems.MIRACLE_COIN,
                ModItems.FATHOMLESS_COIN
        );
        List<DeferredItem<? extends Item>> ae2Components = List.of(
                ModItems.ENLIGHTENED_ASTRAL_PRESS,
                ModItems.SAKURA_MEMORIAL_PRESS,
                ModItems.COSMILITE_PRESS,
                ModItems.PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT,
                ModItems.PRINTED_SAKURA_MEMORIAL_CIRCUIT,
                ModItems.SAKURA_MEMORIAL_PROCESSOR,
                ModItems.MIRACLE_WAFER,
                ModItems.MIRACLE_PROCESSOR,
                ModItems.SAKURA_MEMORIAL_CABLE,
                ModItems.SAKURA_MEMORIAL_CELL_HOUSING
        );
        List<DeferredItem<? extends Item>> toolsAndGear = new ArrayList<>(List.of(
                // AE2 & Multiblock Utility Tools
                ModItems.SAKURA_PLACEHOLDER,
                ModItems.SAKURA_MEMORIAL_CARD,
                ModItems.LOOKING_GLASS_BINDING_MIRROR,
                ModItems.CHESHIRE_PHASE_LINKER,
                ModItems.CHRONO_WEATHER_STAFF,
                ModItems.DREAMWAND,
                ModItems.WIRELESS_MNEMOSYNE_TERMINAL,
                ModItems.COSMILITE_OMNI_TOOL,
                // Weapons & Toys
                ModItems.MEMORIAL_STAFF,
                ModItems.CRYO_SABER,
                ModItems.AURORA_BOW,
                ModItems.VORPAL_SWORD,
                ModItems.FLAMINGO_MALLET,
                ModItems.HEDGEHOG_BALL,
                // Armor
                ModItems.MEMORIAL_RIURI_VEIL,
                ModItems.MEMORIAL_RIURI_PLUME,
                ModItems.MEMORIAL_RIURI_SILKS,
                ModItems.MEMORIAL_RIURI_CHIMES
        ));
        if (ModItems.CRYO_SOUL != null) {
            toolsAndGear.add(ModItems.CRYO_SOUL);
        }
        toolsAndGear.addAll(List.of(
                // Relics, Charms, Curios & Music Disc
                ModItems.WHITE_RABBIT_POCKET_WATCH,
                ModItems.WHITE_QUEEN_CROWN_CHARM,
                ModItems.LIFE_RING,
                ModItems.WATER_REPELLING_PEARL,
                ModItems.THERMAL_TRACKER,
                ModItems.WONDERLAND_MUSIC_DISC
        ));
        List<DeferredItem<? extends Item>> foodsAndDrinks = List.of(
                ModItems.WONDERLAND_TEA,
                ModItems.EAT_ME_CAKE,
                ModItems.DRINK_ME_BOTTLE,
                ModItems.BEAUTIFUL_SOUP,
                ModItems.RAW_WONDERLAND_HARE,
                ModItems.RAW_DODO_MEAT,
                ModItems.RAW_MOCK_TURTLE_MEAT,
                ModItems.RAW_GRYPHON_MEAT,
                ModItems.RAW_WONDERLAND_MORSEL,
                ModItems.RAW_JABBERWOCK_MEAT,
                ModItems.COOKED_WONDERLAND_HARE,
                ModItems.COOKED_DODO_MEAT,
                ModItems.COOKED_MOCK_TURTLE_MEAT,
                ModItems.COOKED_GRYPHON_MEAT,
                ModItems.COOKED_WONDERLAND_MORSEL,
                ModItems.COOKED_JABBERWOCK_MEAT,
                ModItems.QUEEN_STOLEN_BERRY_TART,
                ModItems.MAD_TEA_GLAZED_HARE,
                ModItems.CAUCUS_HERB_ROAST_DODO,
                ModItems.TULGEY_MUSHROOM_GRYPHON_STEW,
                ModItems.ROYAL_JABBERWOCK_BANQUET
        );
        List<DeferredItem<? extends Item>> spawnEggs = List.of(
                ModItems.WHITE_RABBIT_EGG,
                ModItems.CARD_SOLDIER_SPAWN_EGG,
                ModItems.CHESHIRE_CAT_SPAWN_EGG,
                ModItems.MAD_HATTER_SPAWN_EGG,
                ModItems.MARCH_HARE_SPAWN_EGG,
                ModItems.BLUE_CATERPILLAR_SPAWN_EGG,
                ModItems.QUEEN_OF_HEARTS_SPAWN_EGG,
                ModItems.JABBERWOCK_SPAWN_EGG,
                ModItems.CHESS_PIECE_SPAWN_EGG,
                ModItems.TWEEDLE_TWIN_SPAWN_EGG,
                ModItems.HUMPTY_DUMPTY_SPAWN_EGG,
                ModItems.DORMOUSE_SPAWN_EGG,
                ModItems.DODO_SPAWN_EGG,
                ModItems.MOCK_TURTLE_SPAWN_EGG,
                ModItems.GRYPHON_SPAWN_EGG,
                ModItems.WHITE_QUEEN_SPAWN_EGG,
                ModItems.RED_QUEEN_SPAWN_EGG
        );

        Set<DeferredItem<? extends Item>> ordered = new LinkedHashSet<>(ModItems.ALL_ITEMS.size());
        ordered.addAll(coreMaterials);
        ordered.addAll(relicsAndGenesis);
        ordered.addAll(dustsNuggetsCoins);
        ordered.addAll(ae2Components);
        ordered.addAll(ModItems.STORAGE_COMPONENTS.values());
        ordered.addAll(ModItems.STORAGE_CELLS.values());
        ordered.addAll(ModItems.PORTABLE_CELLS.values());
        ordered.addAll(ModItems.INFINITE_CELLS.values());
        ordered.add(ModItems.CREATIVE_SAKURA_MEMORIAL_CELL);
        ordered.addAll(toolsAndGear);
        ordered.addAll(foodsAndDrinks);
        ordered.addAll(spawnEggs);
        // Append any remaining items (e.g. Tab 2 cards/modules & all Fluid Buckets in exact registration order)
        ordered.addAll(ModItems.ALL_ITEMS);
        return new ArrayList<>(ordered);
    }

    // Tab 1: Main Tab (Guide Book -> Ordered Blocks -> Ordered Items & Fluid Buckets)
    public static final Supplier<CreativeModeTab> SAKURA_MEMORIAL_ITEMS_TAB = CREATIVE_MODE_TAB.register(
            "sakura_memorial_items_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.SAKURA_CRYSTAL.get()))
                    .title(Component.translatable("creativetab.sakuramemorial.items_tab"))
                    .displayItems((params, output) -> {
                        Set<Item> excludedFromMain = new LinkedHashSet<>();
                        for (DeferredItem<? extends Item> item : getToolsTabItems()) {
                            excludedFromMain.add(item.get());
                        }

                        ItemStack guideBook = com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge.createGuideItem();
                        if (!guideBook.isEmpty()) {
                            output.accept(guideBook);
                        }
                        for (DeferredBlock<? extends Block> block : getOrderedBlocksForDisplay()) {
                            if (ModItems.isCompatModuleAvailable(block.asItem())) {
                                output.accept(block);
                            }
                        }
                        for (DeferredItem<? extends Item> item : getOrderedItemsForDisplay()) {
                            if (!excludedFromMain.contains(item.get()) && ModItems.isCompatModuleAvailable(item.get())) {
                                output.accept(item);
                            }
                        }
                    })
                    .build()
    );

    // Tab 2: Functional Tab (Upgrade Cards & Dual Modules)
    public static final Supplier<CreativeModeTab> SAKURA_MEMORIAL_TOOLS_TAB = CREATIVE_MODE_TAB.register(
            "sakura_memorial_tools_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.AE_OUTPUT_CARD.get()))
                    .title(Component.translatable("creativetab.sakuramemorial.tools_tab"))
                    .displayItems((params, output) -> {
                        for (DeferredItem<? extends Item> item : getToolsTabItems()) {
                            if (ModItems.isCompatModuleAvailable(item.get())) {
                                output.accept(item);
                            }
                        }
                        for (ResourceLocation group : ModuleRecipeGroups.getAllKnownGroups()) {
                            ModuleRecipeGroups.GroupInfo info = ModuleRecipeGroups.getInfo(group);
                            if (info == null || info.isModAvailable()) {
                                output.accept(ModuleRecipeGroups.createFilled(group));
                            }
                        }
                    })
                    .build()
    );

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
