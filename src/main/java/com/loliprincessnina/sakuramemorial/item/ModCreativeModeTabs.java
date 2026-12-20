package com.loliprincessnina.sakuramemorial.item;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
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

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class ModCreativeModeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, SakuraMemorial.MOD_ID);

    /**
     * Strict display order for Tab 2 (Modules & Upgrades):
     * 1. Upgrade Cards: Blank cards -> all upgrade cards by category & tier
     * 2. Modules: Blank module, unconfigured filled module, followed by all configured filled_module variants
     *    (configured variants are hidden from the JEI sidebar by SakuraMemorialJeiPlugin)
     */
    private static List<DeferredItem<? extends Item>> getToolsTabItems() {
        return List.of(
                // 1. Upgrade Cards
                ModItems.BLANK_SAKURA_CARD,
                ModItems.BLANK_SAKURA_MEMORIAL_CARD,
                ModItems.BASIC_ACCELERATION_CARD,
                ModItems.ADVANCED_ACCELERATION_CARD,
                ModItems.ELITE_ACCELERATION_CARD,
                ModItems.ULTIMATE_ACCELERATION_CARD,
                ModItems.ABSOLUTE_ACCELERATION_CARD,
                ModItems.SUPREME_ACCELERATION_CARD,
                ModItems.COSMIC_ACCELERATION_CARD,
                ModItems.INFINITE_ACCELERATION_CARD,
                ModItems.BASIC_ENERGY_CARD,
                ModItems.ADVANCED_ENERGY_CARD,
                ModItems.ELITE_ENERGY_CARD,
                ModItems.ULTIMATE_ENERGY_CARD,
                ModItems.ABSOLUTE_ENERGY_CARD,
                ModItems.SUPREME_ENERGY_CARD,
                ModItems.COSMIC_ENERGY_CARD,
                ModItems.INFINITE_ENERGY_CARD,
                ModItems.BASIC_CAPACITY_CARD,
                ModItems.ADVANCED_CAPACITY_CARD,
                ModItems.ELITE_CAPACITY_CARD,
                ModItems.ULTIMATE_CAPACITY_CARD,
                ModItems.ABSOLUTE_CAPACITY_CARD,
                ModItems.SUPREME_CAPACITY_CARD,
                ModItems.COSMIC_CAPACITY_CARD,
                ModItems.INFINITE_CAPACITY_CARD,
                ModItems.BASIC_PARALLEL_CARD,
                ModItems.ADVANCED_PARALLEL_CARD,
                ModItems.ELITE_PARALLEL_CARD,
                ModItems.ULTIMATE_PARALLEL_CARD,
                ModItems.ABSOLUTE_PARALLEL_CARD,
                ModItems.SUPREME_PARALLEL_CARD,
                ModItems.COSMIC_PARALLEL_CARD,
                ModItems.INFINITE_PARALLEL_CARD,
                ModItems.AE_OUTPUT_CARD,

                // 2. Dual Modules (base blank + unconfigured filled; configured variants appended in displayItems)
                ModItems.BLANK_MODULE,
                ModItems.FILLED_MODULE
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
                        for (DeferredItem<? extends Item> item : getToolsTabItems()) {
                            excludedFromMain.add(item.get());
                        }

                        ItemStack guideBook = com.loliprincessnina.sakuramemorial.compat.guideme.GuideMeBridge.createGuideItem();
                        if (!guideBook.isEmpty()) {
                            output.accept(guideBook);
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
                    })
                    .build()
    );

    // Tab 2: Functional Tab (Upgrade Cards & Dual Modules)
    public static final Supplier<CreativeModeTab> SAKURA_MEMORIAL_TOOLS_TAB = CREATIVE_MODE_TAB.register(
            "sakura_memorial_tools_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.BLANK_SAKURA_MEMORIAL_CARD.get()))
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
