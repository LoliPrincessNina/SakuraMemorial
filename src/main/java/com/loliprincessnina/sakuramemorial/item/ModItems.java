package com.loliprincessnina.sakuramemorial.item;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.item.cell.CreativeSakuraMemorialCellItem;
import com.loliprincessnina.sakuramemorial.item.cell.SakuraMemorialPortableCellItem;
import com.loliprincessnina.sakuramemorial.item.cell.SakuraMemorialStorageCellItem;
import com.loliprincessnina.sakuramemorial.item.cell.SakuraStorageComponentItem;
import com.loliprincessnina.sakuramemorial.item.cell.SakuraStorageTier;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

public class ModItems {

        public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SakuraMemorial.MOD_ID);
        public static final List<DeferredItem<? extends Item>> ALL_ITEMS = new ArrayList<>();

        public static final DeferredItem<Item> SAKURA_DYE = registerItem("sakura_dye",
                        () -> SakuraNameStyle.SAKURA_DYE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SAKURA_CRYSTAL = registerItem("sakura_crystal",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GALVANIZED_SAKURA_CRYSTAL = registerItem("galvanized_sakura_crystal",
                        () -> SakuraNameStyle.GALVANIZED_SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SAKURA_PEARL = registerItem("sakura_pearl",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GALVANIZED_SAKURA_PEARL = registerItem("galvanized_sakura_pearl",
                        () -> SakuraNameStyle.GALVANIZED_SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GLACIAL_PRISM = registerItem("glacial_prism",
                        () -> SakuraNameStyle.GLACIAL.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ASTRAL_INGOT = registerItem("astral_ingot",
                        () -> SakuraNameStyle.ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> ENLIGHTENED_ASTRAL_INGOT = registerItem("enlightened_astral_ingot",
                        () -> SakuraNameStyle.ENLIGHTENED_ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_INGOT = registerItem("sakura_ingot",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GALVANIZED_SAKURA_INGOT = registerItem("galvanized_sakura_ingot",
                        () -> SakuraNameStyle.GALVANIZED_SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_ALLOY = registerItem("sakura_memorial_alloy",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties().fireResistant()));

        public static final DeferredItem<Item> SAKURA_CRYSTAL_DUST = registerItem("sakura_crystal_dust",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SAKURA_PEARL_DUST = registerItem("sakura_pearl_dust",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GLACIAL_DUST = registerItem("glacial_dust",
                        () -> SakuraNameStyle.GLACIAL.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ASTRAL_DUST = registerItem("astral_dust",
                        () -> SakuraNameStyle.ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_DUST = registerItem("sakura_dust",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_DUST = registerItem("sakura_memorial_dust",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties().fireResistant()));

        public static final DeferredItem<Item> ASTRAL_NUGGET = registerItem("astral_nugget",
                        () -> SakuraNameStyle.ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_NUGGET = registerItem("sakura_nugget",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_NUGGET = registerItem("sakura_memorial_nugget",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties().fireResistant()));

        // 硬幣（6 種）
        public static final DeferredItem<Item> COPPER_COIN = registerItem("copper_coin",
                        () -> SakuraNameStyle.COIN_COPPER.createItem(new Item.Properties()));
        public static final DeferredItem<Item> IRON_COIN = registerItem("iron_coin",
                        () -> SakuraNameStyle.COIN_IRON.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GOLD_COIN = registerItem("gold_coin",
                        () -> SakuraNameStyle.COIN_GOLD.createItem(new Item.Properties()));
        public static final DeferredItem<Item> DIAMOND_COIN = registerItem("diamond_coin",
                        () -> SakuraNameStyle.COIN_DIAMOND.createItem(new Item.Properties()));
        public static final DeferredItem<Item> NETHERITE_COIN = registerItem("netherite_coin",
                        () -> SakuraNameStyle.COIN_NETHERITE.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_COIN = registerItem("sakura_memorial_coin",
                        () -> SakuraNameStyle.COIN_MEMORIAL.createItem(new Item.Properties().fireResistant()));

        // 壓印模板（AE2 Press）
        public static final DeferredItem<Item> ENLIGHTENED_ASTRAL_PRESS = registerItem("enlightened_astral_press",
                        () -> SakuraNameStyle.ENLIGHTENED_ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_PRESS = registerItem("sakura_memorial_press",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> COSMILITE_PRESS = registerItem("cosmilite_press",
                        () -> SakuraNameStyle.ENLIGHTENED_ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> PRINTED_ENLIGHTENED_ASTRAL_CIRCUIT = registerItem(
                        "printed_enlightened_astral_circuit",
                        () -> SakuraNameStyle.ENLIGHTENED_ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> PRINTED_SAKURA_MEMORIAL_CIRCUIT = registerItem(
                        "printed_sakura_memorial_circuit",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_PROCESSOR = registerItem("sakura_memorial_processor",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties().fireResistant()));

        // 工具
        // 繁櫻占位符（背包堆疊 64，放入機器鎖定為 1，完全免疫外部 IO／容量卡／AE 輸出卡／配方搜尋）
        public static final DeferredItem<Item> SAKURA_PLACEHOLDER = registerItem("sakura_placeholder",
                        () -> SakuraNameStyle.PLACEHOLDER.createItem(new Item.Properties()));
        // 繁櫻幻憶卡（模組專屬高級配置卡，支援選擇性同步與高上限 BFS 連鎖貼上）
        public static final DeferredItem<SakuraMemoryCardItem> SAKURA_MEMORIAL_CARD = registerItem("sakura_memorial_card",
                        SakuraMemoryCardItem::new);
        public static final DeferredItem<MemorialStaffItem> MEMORIAL_STAFF = registerItem("memorial_staff",
                        MemorialStaffItem::new);
        public static final DeferredItem<CryoSaberItem> CRYO_SABER = registerItem("cryo_saber",
                        CryoSaberItem::new);
        public static final DeferredItem<AuroraBowItem> AURORA_BOW = registerItem("aurora_bow",
                        AuroraBowItem::new);
        public static final DeferredItem<CosmiliteOmniToolItem> COSMILITE_OMNI_TOOL = registerItem("cosmilite_omni_tool",
                        CosmiliteOmniToolItem::new);

        // 幻憶琉璃套裝（緊跟在寰宇全能工具之後：頭 -> 胸 -> 腿 -> 腳）
        public static final DeferredItem<MemorialRiuriArmorItem> MEMORIAL_RIURI_VEIL = registerItem("memorial_riuri_veil",
                        () -> new MemorialRiuriArmorItem(net.minecraft.world.item.ArmorItem.Type.HELMET));
        public static final DeferredItem<MemorialRiuriArmorItem> MEMORIAL_RIURI_PLUME = registerItem("memorial_riuri_plume",
                        () -> new MemorialRiuriArmorItem(net.minecraft.world.item.ArmorItem.Type.CHESTPLATE));
        public static final DeferredItem<MemorialRiuriArmorItem> MEMORIAL_RIURI_SILKS = registerItem("memorial_riuri_silks",
                        () -> new MemorialRiuriArmorItem(net.minecraft.world.item.ArmorItem.Type.LEGGINGS));
        public static final DeferredItem<MemorialRiuriArmorItem> MEMORIAL_RIURI_CHIMES = registerItem("memorial_riuri_chimes",
                        () -> new MemorialRiuriArmorItem(net.minecraft.world.item.ArmorItem.Type.BOOTS));

        // 機器升級卡（名稱顏色對應各自卡框顏色；AE 輸出卡為粉色）
        public static final DeferredItem<Item> BLANK_SAKURA_CARD = registerItem("blank_sakura_card",
                        () -> SakuraNameStyle.CARD_SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> BLANK_SAKURA_MEMORIAL_CARD = registerItem("blank_sakura_memorial_card",
                        () -> SakuraNameStyle.CARD_MEMORIAL.createItem(new Item.Properties()));
        public static final DeferredItem<Item> BASIC_ACCELERATION_CARD = registerItem("basic_acceleration_card",
                        () -> SakuraNameStyle.TIER_BASIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ADVANCED_ACCELERATION_CARD = registerItem("advanced_acceleration_card",
                        () -> SakuraNameStyle.TIER_ADVANCED.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ELITE_ACCELERATION_CARD = registerItem("elite_acceleration_card",
                        () -> SakuraNameStyle.TIER_ELITE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ULTIMATE_ACCELERATION_CARD = registerItem("ultimate_acceleration_card",
                        () -> SakuraNameStyle.TIER_ULTIMATE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ABSOLUTE_ACCELERATION_CARD = registerItem("absolute_acceleration_card",
                        () -> SakuraNameStyle.TIER_ABSOLUTE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SUPREME_ACCELERATION_CARD = registerItem("supreme_acceleration_card",
                        () -> SakuraNameStyle.TIER_SUPREME.createItem(new Item.Properties()));
        public static final DeferredItem<Item> COSMIC_ACCELERATION_CARD = registerItem("cosmic_acceleration_card",
                        () -> SakuraNameStyle.TIER_COSMIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> INFINITE_ACCELERATION_CARD = registerItem("infinite_acceleration_card",
                        () -> SakuraNameStyle.TIER_INFINITE.createItem(new Item.Properties()));

        public static final DeferredItem<Item> BASIC_ENERGY_CARD = registerItem("basic_energy_card",
                        () -> SakuraNameStyle.TIER_BASIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ADVANCED_ENERGY_CARD = registerItem("advanced_energy_card",
                        () -> SakuraNameStyle.TIER_ADVANCED.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ELITE_ENERGY_CARD = registerItem("elite_energy_card",
                        () -> SakuraNameStyle.TIER_ELITE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ULTIMATE_ENERGY_CARD = registerItem("ultimate_energy_card",
                        () -> SakuraNameStyle.TIER_ULTIMATE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ABSOLUTE_ENERGY_CARD = registerItem("absolute_energy_card",
                        () -> SakuraNameStyle.TIER_ABSOLUTE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SUPREME_ENERGY_CARD = registerItem("supreme_energy_card",
                        () -> SakuraNameStyle.TIER_SUPREME.createItem(new Item.Properties()));
        public static final DeferredItem<Item> COSMIC_ENERGY_CARD = registerItem("cosmic_energy_card",
                        () -> SakuraNameStyle.TIER_COSMIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> INFINITE_ENERGY_CARD = registerItem("infinite_energy_card",
                        () -> SakuraNameStyle.TIER_INFINITE.createItem(new Item.Properties()));

        public static final DeferredItem<Item> BASIC_CAPACITY_CARD = registerItem("basic_capacity_card",
                        () -> SakuraNameStyle.TIER_BASIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ADVANCED_CAPACITY_CARD = registerItem("advanced_capacity_card",
                        () -> SakuraNameStyle.TIER_ADVANCED.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ELITE_CAPACITY_CARD = registerItem("elite_capacity_card",
                        () -> SakuraNameStyle.TIER_ELITE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ULTIMATE_CAPACITY_CARD = registerItem("ultimate_capacity_card",
                        () -> SakuraNameStyle.TIER_ULTIMATE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ABSOLUTE_CAPACITY_CARD = registerItem("absolute_capacity_card",
                        () -> SakuraNameStyle.TIER_ABSOLUTE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SUPREME_CAPACITY_CARD = registerItem("supreme_capacity_card",
                        () -> SakuraNameStyle.TIER_SUPREME.createItem(new Item.Properties()));
        public static final DeferredItem<Item> COSMIC_CAPACITY_CARD = registerItem("cosmic_capacity_card",
                        () -> SakuraNameStyle.TIER_COSMIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> INFINITE_CAPACITY_CARD = registerItem("infinite_capacity_card",
                        () -> SakuraNameStyle.TIER_INFINITE.createItem(new Item.Properties()));

        public static final DeferredItem<Item> BASIC_PARALLEL_CARD = registerItem("basic_parallel_card",
                        () -> SakuraNameStyle.TIER_BASIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ADVANCED_PARALLEL_CARD = registerItem("advanced_parallel_card",
                        () -> SakuraNameStyle.TIER_ADVANCED.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ELITE_PARALLEL_CARD = registerItem("elite_parallel_card",
                        () -> SakuraNameStyle.TIER_ELITE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ULTIMATE_PARALLEL_CARD = registerItem("ultimate_parallel_card",
                        () -> SakuraNameStyle.TIER_ULTIMATE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ABSOLUTE_PARALLEL_CARD = registerItem("absolute_parallel_card",
                        () -> SakuraNameStyle.TIER_ABSOLUTE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SUPREME_PARALLEL_CARD = registerItem("supreme_parallel_card",
                        () -> SakuraNameStyle.TIER_SUPREME.createItem(new Item.Properties()));
        public static final DeferredItem<Item> COSMIC_PARALLEL_CARD = registerItem("cosmic_parallel_card",
                        () -> SakuraNameStyle.TIER_COSMIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> INFINITE_PARALLEL_CARD = registerItem("infinite_parallel_card",
                        () -> SakuraNameStyle.TIER_INFINITE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> AE_OUTPUT_CARD = registerItem("ae_output_card",
                        () -> SakuraNameStyle.CARD_AE_OUTPUT.createItem(new Item.Properties()));

        // 雙模塊底層架構：全局僅註冊 blank_module（空白模塊）與 filled_module（已填充模塊）
        public static final DeferredItem<SakuraModuleItem> BLANK_MODULE = registerItem("blank_module",
                        () -> new SakuraModuleItem(false, SakuraNameStyle.BLANK_MODULE.applyTo(new Item.Properties())));
        public static final DeferredItem<SakuraModuleItem> FILLED_MODULE = registerItem("filled_module",
                        () -> new SakuraModuleItem(true, SakuraNameStyle.FILLED_MODULE.applyTo(new Item.Properties())));

        public static boolean isPlaceholder(net.minecraft.world.item.ItemStack stack) {
                return stack != null && !stack.isEmpty() && stack.is(SAKURA_PLACEHOLDER.get());
        }

        @org.jetbrains.annotations.Nullable
        public static String getRequiredCompatModId(Item item) {
                return null;
        }

        public static boolean isCompatModuleAvailable(Item item) {
                String reqMod = getRequiredCompatModId(item);
                return reqMod == null || net.neoforged.fml.ModList.get().isLoaded(reqMod);
        }

        // Sakura Memorial Cell Housing + Storage Components, Storage Cells & Portable
        // Storage Cells (1k ~ 256M)
        public static final DeferredItem<Item> SAKURA_MEMORIAL_CELL_HOUSING = registerItem(
                        "sakura_memorial_cell_housing",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties()));

        public static final DeferredItem<CreativeSakuraMemorialCellItem> CREATIVE_SAKURA_MEMORIAL_CELL = registerTypedItem(
                        "creative_sakura_memorial_cell",
                        () -> new CreativeSakuraMemorialCellItem(new Item.Properties()));

        public static final Map<SakuraStorageTier, DeferredItem<SakuraStorageComponentItem>> STORAGE_COMPONENTS = new EnumMap<>(
                        SakuraStorageTier.class);
        public static final Map<SakuraStorageTier, DeferredItem<SakuraMemorialStorageCellItem>> STORAGE_CELLS = new EnumMap<>(
                        SakuraStorageTier.class);
        public static final Map<SakuraStorageTier, DeferredItem<SakuraMemorialPortableCellItem>> PORTABLE_CELLS = new EnumMap<>(
                        SakuraStorageTier.class);

        static {
                for (SakuraStorageTier tier : SakuraStorageTier.values()) {
                        SakuraNameStyle style = SakuraNameStyle.forStorageTier(tier);
                        DeferredItem<SakuraStorageComponentItem> comp = registerTypedItem(
                                        "sakura_memorial_storage_component_" + tier.suffix(),
                                        () -> new SakuraStorageComponentItem(tier,
                                                        style.applyTo(new Item.Properties())));
                        STORAGE_COMPONENTS.put(tier, comp);
                }
                for (SakuraStorageTier tier : SakuraStorageTier.values()) {
                        SakuraNameStyle style = SakuraNameStyle.forStorageTier(tier);
                        DeferredItem<SakuraMemorialStorageCellItem> cell = registerTypedItem(
                                        "sakura_memorial_storage_cell_" + tier.suffix(),
                                        () -> new SakuraMemorialStorageCellItem(tier,
                                                        style.applyTo(new Item.Properties())));
                        STORAGE_CELLS.put(tier, cell);
                }
                for (SakuraStorageTier tier : SakuraStorageTier.values()) {
                        SakuraNameStyle style = SakuraNameStyle.forStorageTier(tier);
                        DeferredItem<SakuraStorageComponentItem> comp = STORAGE_COMPONENTS.get(tier);
                        DeferredItem<SakuraMemorialPortableCellItem> portable = registerTypedItem(
                                        "portable_sakura_memorial_cell_" + tier.suffix(),
                                        () -> new SakuraMemorialPortableCellItem(tier, comp::get,
                                                        style.applyTo(new Item.Properties())));
                        PORTABLE_CELLS.put(tier, portable);
                }
        }

        private static <T extends Item> DeferredItem<T> registerTypedItem(String name, Supplier<T> sup) {
                DeferredItem<T> toReturn = ITEMS.register(name, sup);
                ALL_ITEMS.add(toReturn);
                return toReturn;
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
