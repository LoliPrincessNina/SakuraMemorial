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
     * Returns all blocks in canonical progression & category display order shared by Creative Tab 1
     * and the JEI ingredient sidebar without altering registry order:
     * <ul>
     *   <li>Sakura Metal decorative family (T1) placed before Glacial Prism (T2) and Astral (T3)</li>
     *   <li>Unstripped Tumtum Log/Wood placed before Stripped Tumtum Log/Wood</li>
     *   <li>Twin-Star Quantum Bridge grouped with AE2 network devices right after Energy Cells</li>
     * </ul>
     */
    public static List<DeferredBlock<? extends Block>> getOrderedBlocksForDisplay() {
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
        List<DeferredBlock<? extends Block>> tumtumUnstripped = List.of(
                ModBlocks.TUMTUM_LOG,
                ModBlocks.TUMTUM_WOOD
        );
        Set<DeferredBlock<? extends Block>> relocated = new LinkedHashSet<>();
        relocated.addAll(sakuraMetalFamily);
        relocated.addAll(tumtumUnstripped);
        relocated.add(ModBlocks.TWIN_STAR_QUANTUM_BRIDGE);

        List<DeferredBlock<? extends Block>> ordered = new ArrayList<>(ModBlocks.ALL_BLOCKS.size());
        for (DeferredBlock<? extends Block> block : ModBlocks.ALL_BLOCKS) {
            if (relocated.contains(block)) {
                continue;
            }
            if (block == ModBlocks.GLACIAL_PRISM_BLOCK) {
                ordered.addAll(sakuraMetalFamily);
            } else if (block == ModBlocks.STRIPPED_TUMTUM_LOG) {
                ordered.addAll(tumtumUnstripped);
            }
            ordered.add(block);
            if (block == ModBlocks.ENERGY_CELL_GENESIS) {
                ordered.add(ModBlocks.TWIN_STAR_QUANTUM_BRIDGE);
            }
        }
        return ordered;
    }

    /**
     * Returns all items in canonical progression & category display order shared by Creative Tab 1
     * and the JEI ingredient sidebar (keeping fluid buckets' internal order intact):
     * <ul>
     *   <li>The Community &amp; the 13 Genesis Codex relic intermediates placed right before Genesis Codex</li>
     *   <li>The 3 independent Curios accessories placed right after Cryo-Soul (before Dreamwand)</li>
     * </ul>
     */
    public static List<DeferredItem<? extends Item>> getOrderedItemsForDisplay() {
        List<DeferredItem<? extends Item>> genesisRelics = List.of(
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
                ModItems.SHINRA_ESSENCE
        );
        List<DeferredItem<? extends Item>> curiosAccessories = List.of(
                ModItems.LIFE_RING,
                ModItems.WATER_REPELLING_PEARL,
                ModItems.THERMAL_TRACKER
        );
        Set<DeferredItem<? extends Item>> relocated = new LinkedHashSet<>();
        relocated.addAll(genesisRelics);
        relocated.addAll(curiosAccessories);

        List<DeferredItem<? extends Item>> ordered = new ArrayList<>(ModItems.ALL_ITEMS.size());
        for (DeferredItem<? extends Item> item : ModItems.ALL_ITEMS) {
            if (relocated.contains(item)) {
                continue;
            }
            if (item == ModItems.GENESIS_CODEX) {
                ordered.addAll(genesisRelics);
            }
            ordered.add(item);
            if (item == ModItems.CRYO_SOUL) {
                ordered.addAll(curiosAccessories);
            }
        }
        return ordered;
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
