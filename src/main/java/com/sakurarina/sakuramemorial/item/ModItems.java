package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.cell.CreativeSakuraMemorialCellItem;
import com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellItem;
import com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType;
import com.sakurarina.sakuramemorial.item.cell.SakuraMemorialPortableCellItem;
import com.sakurarina.sakuramemorial.item.cell.SakuraMemorialStorageCellItem;
import com.sakurarina.sakuramemorial.item.cell.SakuraStorageComponentItem;
import com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier;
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

        // 核心材料（嚴格依 T0 -> T7 進度順序註冊，確保創造欄與 JEI 循序排列）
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
        public static final DeferredItem<Item> SAKURA_INGOT = registerItem("sakura_ingot",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GALVANIZED_SAKURA_INGOT = registerItem("galvanized_sakura_ingot",
                        () -> SakuraNameStyle.GALVANIZED_SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GLACIAL_PRISM = registerItem("glacial_prism",
                        () -> SakuraNameStyle.GLACIAL.createItem(new Item.Properties()));
        public static final DeferredItem<Item> STARDUST_SHARD = registerItem("stardust_shard",
                        () -> SakuraNameStyle.STARDUST_SHARD.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ASTRAL_INGOT = registerItem("astral_ingot",
                        () -> SakuraNameStyle.ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> ENLIGHTENED_ASTRAL_INGOT = registerItem("enlightened_astral_ingot",
                        () -> SakuraNameStyle.ENLIGHTENED_ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_ALLOY = registerItem("sakura_memorial_alloy",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> MEMORIAL_FOLIO = registerItem("memorial_folio",
                        () -> SakuraNameStyle.MEMORIAL_FOLIO.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> MIRACLE_MATTER = registerItem("miracle_matter",
                        () -> SakuraNameStyle.MIRACLE_MATTER.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> ACOLYTE_RELIC = registerItem("acolyte_relic",
                        () -> SakuraNameStyle.RELIC_ACOLYTE.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_RELIC = registerItem("sakura_relic",
                        () -> SakuraNameStyle.RELIC_SAKURA.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> GLACIAL_RELIC = registerItem("glacial_relic",
                        () -> SakuraNameStyle.RELIC_GLACIAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> ASTRAL_RELIC = registerItem("astral_relic",
                        () -> SakuraNameStyle.RELIC_ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> MEMORIAL_RELIC = registerItem("memorial_relic",
                        () -> SakuraNameStyle.RELIC_MEMORIAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> MIRACLE_RELIC = registerItem("miracle_relic",
                        () -> SakuraNameStyle.RELIC_MIRACLE.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> FATHOMLESS_SIGIL = registerItem("fathomless_sigil",
                        () -> SakuraNameStyle.FATHOMLESS.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> GENESIS_CODEX = registerItem("genesis_codex",
                        () -> SakuraNameStyle.GENESIS.createItem(new Item.Properties().fireResistant()));

        // 粉末（T1 -> T4）
        public static final DeferredItem<Item> SAKURA_CRYSTAL_DUST = registerItem("sakura_crystal_dust",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SAKURA_PEARL_DUST = registerItem("sakura_pearl_dust",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SAKURA_DUST = registerItem("sakura_dust",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GLACIAL_DUST = registerItem("glacial_dust",
                        () -> SakuraNameStyle.GLACIAL.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ASTRAL_DUST = registerItem("astral_dust",
                        () -> SakuraNameStyle.ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_DUST = registerItem("sakura_memorial_dust",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties().fireResistant()));

        // 粒（T1 -> T4）
        public static final DeferredItem<Item> SAKURA_NUGGET = registerItem("sakura_nugget",
                        () -> SakuraNameStyle.SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ASTRAL_NUGGET = registerItem("astral_nugget",
                        () -> SakuraNameStyle.ASTRAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_NUGGET = registerItem("sakura_memorial_nugget",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties().fireResistant()));

        // 硬幣（10 種，嚴格依價值進度排序）
        public static final DeferredItem<Item> COPPER_COIN = registerItem("copper_coin",
                        () -> SakuraNameStyle.COIN_COPPER.createItem(new Item.Properties()));
        public static final DeferredItem<Item> IRON_COIN = registerItem("iron_coin",
                        () -> SakuraNameStyle.COIN_IRON.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GOLD_COIN = registerItem("gold_coin",
                        () -> SakuraNameStyle.COIN_GOLD.createItem(new Item.Properties()));
        public static final DeferredItem<Item> SAKURA_COIN = registerItem("sakura_coin",
                        () -> SakuraNameStyle.COIN_SAKURA.createItem(new Item.Properties()));
        public static final DeferredItem<Item> DIAMOND_COIN = registerItem("diamond_coin",
                        () -> SakuraNameStyle.COIN_DIAMOND.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GLACIAL_COIN = registerItem("glacial_coin",
                        () -> SakuraNameStyle.COIN_GLACIAL.createItem(new Item.Properties()));
        public static final DeferredItem<Item> NETHERITE_COIN = registerItem("netherite_coin",
                        () -> SakuraNameStyle.COIN_NETHERITE.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> SAKURA_MEMORIAL_COIN = registerItem("sakura_memorial_coin",
                        () -> SakuraNameStyle.COIN_MEMORIAL.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> MIRACLE_COIN = registerItem("miracle_coin",
                        () -> SakuraNameStyle.COIN_MIRACLE.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> FATHOMLESS_COIN = registerItem("fathomless_coin",
                        () -> new Item(SakuraNameStyle.COIN_FATHOMLESS.applyTo(new Item.Properties().fireResistant())) {
                                @Override
                                public void appendHoverText(net.minecraft.world.item.ItemStack stack, Item.TooltipContext context,
                                                java.util.List<net.minecraft.network.chat.Component> tooltipComponents,
                                                net.minecraft.world.item.TooltipFlag tooltipFlag) {
                                        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
                                        tooltipComponents.add(net.minecraft.network.chat.Component
                                                        .translatable("tooltip.sakuramemorial.fathomless_coin.emporium_1")
                                                        .withStyle(net.minecraft.ChatFormatting.AQUA));
                                        tooltipComponents.add(net.minecraft.network.chat.Component
                                                        .translatable("tooltip.sakuramemorial.fathomless_coin.emporium_2")
                                                        .withStyle(net.minecraft.ChatFormatting.AQUA));
                                        tooltipComponents.add(net.minecraft.network.chat.Component
                                                        .translatable("tooltip.sakuramemorial.fathomless_coin.instant_1")
                                                        .withStyle(net.minecraft.ChatFormatting.GOLD));
                                        tooltipComponents.add(net.minecraft.network.chat.Component
                                                        .translatable("tooltip.sakuramemorial.fathomless_coin.instant_2")
                                                        .withStyle(net.minecraft.ChatFormatting.GOLD));
                                }
                        });

        // 壓印模板、電路板與處理器（T3 -> T5）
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
        public static final DeferredItem<Item> MIRACLE_WAFER = registerItem("miracle_wafer",
                        () -> SakuraNameStyle.PERMAFROST_TIER_MIRACLE.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<Item> MIRACLE_PROCESSOR = registerItem("miracle_processor",
                        () -> SakuraNameStyle.PERMAFROST_TIER_MIRACLE.createItem(new Item.Properties().fireResistant()));
        public static final DeferredItem<appeng.items.parts.ColoredPartItem<com.sakurarina.sakuramemorial.part.SakuraMemorialCablePart>> SAKURA_MEMORIAL_CABLE = registerItem(
                        "sakura_memorial_cable",
                        () -> new appeng.items.parts.ColoredPartItem<>(
                                        SakuraNameStyle.MNEMOSYNE_NODE.applyTo(new Item.Properties()),
                                        com.sakurarina.sakuramemorial.part.SakuraMemorialCablePart.class,
                                        com.sakurarina.sakuramemorial.part.SakuraMemorialCablePart::new,
                                        appeng.api.util.AEColor.TRANSPARENT));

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
        @org.jetbrains.annotations.Nullable
        public static final DeferredItem<Item> WIRELESS_MNEMOSYNE_TERMINAL = registerAe2WtLibTerminal();

        // 幻憶琉璃套裝（緊跟在寰宇全能工具之後：頭 -> 胸 -> 腿 -> 腳）
        public static final DeferredItem<MemorialRiuriArmorItem> MEMORIAL_RIURI_VEIL = registerItem("memorial_riuri_veil",
                        () -> new MemorialRiuriArmorItem(net.minecraft.world.item.ArmorItem.Type.HELMET));
        public static final DeferredItem<MemorialRiuriArmorItem> MEMORIAL_RIURI_PLUME = registerItem("memorial_riuri_plume",
                        () -> new MemorialRiuriArmorItem(net.minecraft.world.item.ArmorItem.Type.CHESTPLATE));
        public static final DeferredItem<MemorialRiuriArmorItem> MEMORIAL_RIURI_SILKS = registerItem("memorial_riuri_silks",
                        () -> new MemorialRiuriArmorItem(net.minecraft.world.item.ArmorItem.Type.LEGGINGS));
        public static final DeferredItem<MemorialRiuriArmorItem> MEMORIAL_RIURI_CHIMES = registerItem("memorial_riuri_chimes",
                        () -> new MemorialRiuriArmorItem(net.minecraft.world.item.ArmorItem.Type.BOOTS));

        // 仙劍冰魂（Curios 軟依賴專屬飾品，緊跟在幻憶琉璃套裝之後；未安裝 Curios 時完全跳過註冊）
        @org.jetbrains.annotations.Nullable
        public static final DeferredItem<Item> CRYO_SOUL = registerCuriosItem("cryo_soul");
        // 幻夢法杖（緊接在仙劍冰魂之後註冊；無需電量，支援四大終局多方塊全息預覽與自動搭建）
        public static final DeferredItem<DreamwandItem> DREAMWAND = registerItem("dreamwand",
                        DreamwandItem::new);

        // 機器升級卡（名稱顏色對應各自卡框顏色；AE 輸出卡為粉色）
        // 7-Tier Upgrade Cards (Sakura -> Glacial -> Astral -> Memorial -> Miracle -> Fathomless -> Genesis)
        public static final DeferredItem<Item> SAKURA_ACCELERATION_CARD = registerItem("sakura_acceleration_card",
                        () -> SakuraNameStyle.TIER_BASIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GLACIAL_ACCELERATION_CARD = registerItem("glacial_acceleration_card",
                        () -> SakuraNameStyle.TIER_ADVANCED.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ASTRAL_ACCELERATION_CARD = registerItem("astral_acceleration_card",
                        () -> SakuraNameStyle.TIER_ELITE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> MEMORIAL_ACCELERATION_CARD = registerItem("memorial_acceleration_card",
                        () -> SakuraNameStyle.TIER_ULTIMATE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> MIRACLE_ACCELERATION_CARD = registerItem("miracle_acceleration_card",
                        () -> SakuraNameStyle.TIER_ABSOLUTE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> FATHOMLESS_ACCELERATION_CARD = registerItem("fathomless_acceleration_card",
                        () -> SakuraNameStyle.TIER_COSMIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GENESIS_ACCELERATION_CARD = registerItem("genesis_acceleration_card",
                        () -> SakuraNameStyle.TIER_INFINITE.createItem(new Item.Properties()));

        public static final DeferredItem<Item> SAKURA_ENERGY_CARD = registerItem("sakura_energy_card",
                        () -> SakuraNameStyle.TIER_BASIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GLACIAL_ENERGY_CARD = registerItem("glacial_energy_card",
                        () -> SakuraNameStyle.TIER_ADVANCED.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ASTRAL_ENERGY_CARD = registerItem("astral_energy_card",
                        () -> SakuraNameStyle.TIER_ELITE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> MEMORIAL_ENERGY_CARD = registerItem("memorial_energy_card",
                        () -> SakuraNameStyle.TIER_ULTIMATE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> MIRACLE_ENERGY_CARD = registerItem("miracle_energy_card",
                        () -> SakuraNameStyle.TIER_ABSOLUTE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> FATHOMLESS_ENERGY_CARD = registerItem("fathomless_energy_card",
                        () -> SakuraNameStyle.TIER_COSMIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GENESIS_ENERGY_CARD = registerItem("genesis_energy_card",
                        () -> SakuraNameStyle.TIER_INFINITE.createItem(new Item.Properties()));

        public static final DeferredItem<Item> SAKURA_CAPACITY_CARD = registerItem("sakura_capacity_card",
                        () -> SakuraNameStyle.TIER_BASIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GLACIAL_CAPACITY_CARD = registerItem("glacial_capacity_card",
                        () -> SakuraNameStyle.TIER_ADVANCED.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ASTRAL_CAPACITY_CARD = registerItem("astral_capacity_card",
                        () -> SakuraNameStyle.TIER_ELITE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> MEMORIAL_CAPACITY_CARD = registerItem("memorial_capacity_card",
                        () -> SakuraNameStyle.TIER_ULTIMATE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> MIRACLE_CAPACITY_CARD = registerItem("miracle_capacity_card",
                        () -> SakuraNameStyle.TIER_ABSOLUTE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> FATHOMLESS_CAPACITY_CARD = registerItem("fathomless_capacity_card",
                        () -> SakuraNameStyle.TIER_COSMIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GENESIS_CAPACITY_CARD = registerItem("genesis_capacity_card",
                        () -> SakuraNameStyle.TIER_INFINITE.createItem(new Item.Properties()));

        public static final DeferredItem<Item> SAKURA_PARALLEL_CARD = registerItem("sakura_parallel_card",
                        () -> SakuraNameStyle.TIER_BASIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GLACIAL_PARALLEL_CARD = registerItem("glacial_parallel_card",
                        () -> SakuraNameStyle.TIER_ADVANCED.createItem(new Item.Properties()));
        public static final DeferredItem<Item> ASTRAL_PARALLEL_CARD = registerItem("astral_parallel_card",
                        () -> SakuraNameStyle.TIER_ELITE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> MEMORIAL_PARALLEL_CARD = registerItem("memorial_parallel_card",
                        () -> SakuraNameStyle.TIER_ULTIMATE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> MIRACLE_PARALLEL_CARD = registerItem("miracle_parallel_card",
                        () -> SakuraNameStyle.TIER_ABSOLUTE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> FATHOMLESS_PARALLEL_CARD = registerItem("fathomless_parallel_card",
                        () -> SakuraNameStyle.TIER_COSMIC.createItem(new Item.Properties()));
        public static final DeferredItem<Item> GENESIS_PARALLEL_CARD = registerItem("genesis_parallel_card",
                        () -> SakuraNameStyle.TIER_INFINITE.createItem(new Item.Properties()));
        public static final DeferredItem<Item> AE_OUTPUT_CARD = registerItem("ae_output_card",
                        () -> SakuraNameStyle.CARD_AE_OUTPUT.createItem(new Item.Properties()));
        public static final DeferredItem<EnvironmentCardItem> BIOME_CARD = registerTypedItem("biome_card",
                        () -> new EnvironmentCardItem(EnvironmentCardItem.Kind.BIOME, new Item.Properties()));
        public static final DeferredItem<EnvironmentCardItem> DIMENSION_CARD = registerTypedItem("dimension_card",
                        () -> new EnvironmentCardItem(EnvironmentCardItem.Kind.DIMENSION, new Item.Properties()));
        public static final DeferredItem<EnvironmentCardItem> HEIGHT_CARD = registerTypedItem("height_card",
                        () -> new EnvironmentCardItem(EnvironmentCardItem.Kind.HEIGHT, new Item.Properties()));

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
                if (item == com.sakurarina.sakuramemorial.block.ModBlocks.PERMAFROST_PANTHEON_LIGHTNING_COLLAPSE_MATRIX_UNIT.get().asItem()) {
                        return "ae2lt";
                }
                if (item == com.sakurarina.sakuramemorial.block.ModBlocks.PERMAFROST_PANTHEON_MULTIPLICATION_UNIT.get().asItem()) {
                        return "data_energistics";
                }
                return null;
        }

        public static boolean isCompatModuleAvailable(Item item) {
                String reqMod = getRequiredCompatModId(item);
                return reqMod == null || net.neoforged.fml.ModList.get().isLoaded(reqMod);
        }

        // Sakura Memorial Cell Housing + Storage Components, Storage Cells, Portable Cells (1k ~ 256M),
        // Infinite Storage Cells (grouped by theme & progression), and Creative Sakura Memorial Cell (endgame)
        public static final DeferredItem<Item> SAKURA_MEMORIAL_CELL_HOUSING = registerItem(
                        "sakura_memorial_cell_housing",
                        () -> SakuraNameStyle.SAKURA_MEMORIAL.createItem(new Item.Properties()));

        public static final Map<SakuraStorageTier, DeferredItem<SakuraStorageComponentItem>> STORAGE_COMPONENTS = new EnumMap<>(
                        SakuraStorageTier.class);
        public static final Map<SakuraStorageTier, DeferredItem<SakuraMemorialStorageCellItem>> STORAGE_CELLS = new EnumMap<>(
                        SakuraStorageTier.class);
        public static final Map<SakuraStorageTier, DeferredItem<SakuraMemorialPortableCellItem>> PORTABLE_CELLS = new EnumMap<>(
                        SakuraStorageTier.class);
        public static final Map<SakuraInfiniteCellType, DeferredItem<SakuraInfiniteCellItem>> INFINITE_CELLS = new EnumMap<>(
                        SakuraInfiniteCellType.class);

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
                for (SakuraInfiniteCellType cellType : SakuraInfiniteCellType.values()) {
                        if (!cellType.isAvailable()) {
                                continue;
                        }
                        DeferredItem<SakuraInfiniteCellItem> inf = registerTypedItem(
                                        cellType.getId(),
                                        () -> new SakuraInfiniteCellItem(cellType, new Item.Properties()));
                        INFINITE_CELLS.put(cellType, inf);
                }
        }

        public static final DeferredItem<CreativeSakuraMemorialCellItem> CREATIVE_SAKURA_MEMORIAL_CELL = registerTypedItem(
                        "creative_sakura_memorial_cell",
                        () -> new CreativeSakuraMemorialCellItem(new Item.Properties()));

        // ==================== Alice in Wonderland Items ====================
        // 1. Entry Spawn Egg (strictly first)
        public static final DeferredItem<WhiteRabbitEggItem> WHITE_RABBIT_EGG = registerItem(
                        "white_rabbit_egg",
                        WhiteRabbitEggItem::new);

        // 2. Wonderland Materials
        public static final DeferredItem<Item> LOOKING_GLASS_CRYSTAL = registerItem(
                        "looking_glass_crystal",
                        () -> SakuraNameStyle.WONDERLAND_BARRIER.createItem(new Item.Properties()));

        public static final DeferredItem<Item> JABBERWOCK_SCALE = registerItem(
                        "jabberwock_scale",
                        () -> SakuraNameStyle.WONDERLAND_CORE.createItem(new Item.Properties().fireResistant()));

        public static final DeferredItem<Item> JABBERWOCK_EYE = registerItem(
                        "jabberwock_eye",
                        () -> SakuraNameStyle.WONDERLAND_CORE.createItem(new Item.Properties().fireResistant()));

        public static final DeferredItem<Item> QUEEN_SUMMON_SEAL = registerItem(
                        "queen_summon_seal",
                        () -> new Item(SakuraNameStyle.WONDERLAND_CORE.applyTo(new Item.Properties().stacksTo(16))) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.WONDERLAND_CORE.apply(super.getName(stack));
                                }

                                @Override
                                public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext ctx,
                                                            java.util.List<net.minecraft.network.chat.Component> tooltip,
                                                            net.minecraft.world.item.TooltipFlag flag) {
                                        tooltip.add(net.minecraft.network.chat.Component
                                                .translatable("tooltip.sakuramemorial.queen_summon_seal")
                                                .withStyle(net.minecraft.ChatFormatting.GRAY));
                                }
                        });

        public static final DeferredItem<Item> HEART_SOVEREIGN_CORE = registerItem(
                        "heart_sovereign_core",
                        () -> new Item(SakuraNameStyle.WONDERLAND_CORE.applyTo(new Item.Properties().stacksTo(16).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.WONDERLAND_CORE.apply(super.getName(stack));
                                }

                                @Override
                                public void appendHoverText(net.minecraft.world.item.ItemStack stack, TooltipContext ctx,
                                                            java.util.List<net.minecraft.network.chat.Component> tooltip,
                                                            net.minecraft.world.item.TooltipFlag flag) {
                                        tooltip.add(net.minecraft.network.chat.Component
                                                .translatable("tooltip.sakuramemorial.heart_sovereign_core")
                                                .withStyle(net.minecraft.ChatFormatting.GRAY));
                                }
                        });

        // 3. Relics, Weapons, Toys & Music Disc
        public static final DeferredItem<WhiteRabbitPocketWatchItem> WHITE_RABBIT_POCKET_WATCH = registerItem(
                        "white_rabbit_pocket_watch",
                        WhiteRabbitPocketWatchItem::new);

        public static final DeferredItem<WhiteQueenCrownCharmItem> WHITE_QUEEN_CROWN_CHARM = registerItem(
                        "white_queen_crown_charm",
                        WhiteQueenCrownCharmItem::new);

        public static final DeferredItem<VorpalSwordItem> VORPAL_SWORD = registerItem(
                        "vorpal_sword",
                        VorpalSwordItem::new);

        public static final DeferredItem<FlamingoMalletItem> FLAMINGO_MALLET = registerItem(
                        "flamingo_mallet",
                        FlamingoMalletItem::new);

        public static final DeferredItem<HedgehogBallItem> HEDGEHOG_BALL = registerItem(
                        "hedgehog_ball",
                        HedgehogBallItem::new);

        public static final DeferredItem<WonderlandMusicDiscItem> WONDERLAND_MUSIC_DISC = registerItem(
                        "wonderland_music_disc",
                        WonderlandMusicDiscItem::new);

        // 4. Wonderland x AE2 Tools
        public static final DeferredItem<LookingGlassBindingMirrorItem> LOOKING_GLASS_BINDING_MIRROR = registerItem(
                        "looking_glass_binding_mirror",
                        LookingGlassBindingMirrorItem::new);

        public static final DeferredItem<CheshirePhaseLinkerItem> CHESHIRE_PHASE_LINKER = registerItem(
                        "cheshire_phase_linker",
                        CheshirePhaseLinkerItem::new);

        public static final DeferredItem<ChronoWeatherStaffItem> CHRONO_WEATHER_STAFF = registerItem(
                        "chrono_weather_staff",
                        ChronoWeatherStaffItem::new);

        // 5. Tea, Magic Treats, Raw Meats, Cooked Meats & Royal Dishes
        public static final DeferredItem<WonderlandConsumableItem> WONDERLAND_TEA = registerItem(
                        "wonderland_tea",
                        () -> new WonderlandConsumableItem(WonderlandConsumableItem.Kind.TEA));

        public static final DeferredItem<WonderlandConsumableItem> EAT_ME_CAKE = registerItem(
                        "eat_me_cake",
                        () -> new WonderlandConsumableItem(WonderlandConsumableItem.Kind.EAT_ME));

        public static final DeferredItem<WonderlandConsumableItem> DRINK_ME_BOTTLE = registerItem(
                        "drink_me_bottle",
                        () -> new WonderlandConsumableItem(WonderlandConsumableItem.Kind.DRINK_ME));

        public static final DeferredItem<WonderlandConsumableItem> BEAUTIFUL_SOUP = registerItem(
                        "beautiful_soup",
                        () -> new WonderlandConsumableItem(WonderlandConsumableItem.Kind.BEAUTIFUL_SOUP));

        public static final DeferredItem<WonderlandDishItem> RAW_WONDERLAND_HARE = registerItem(
                        "raw_wonderland_hare",
                        () -> new WonderlandDishItem(SakuraNameStyle.WONDERLAND_BARRIER, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(3).saturationModifier(0.3F).build(), null));
        public static final DeferredItem<WonderlandDishItem> RAW_DODO_MEAT = registerItem(
                        "raw_dodo_meat",
                        () -> new WonderlandDishItem(SakuraNameStyle.WONDERLAND_BARRIER, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(3).saturationModifier(0.35F).build(), null));
        public static final DeferredItem<WonderlandDishItem> RAW_MOCK_TURTLE_MEAT = registerItem(
                        "raw_mock_turtle_meat",
                        () -> new WonderlandDishItem(SakuraNameStyle.GLACIAL, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(4).saturationModifier(0.4F).build(), null));
        public static final DeferredItem<WonderlandDishItem> RAW_GRYPHON_MEAT = registerItem(
                        "raw_gryphon_meat",
                        () -> new WonderlandDishItem(SakuraNameStyle.WONDERLAND_BARRIER, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(4).saturationModifier(0.4F).build(), null));
        public static final DeferredItem<WonderlandDishItem> RAW_WONDERLAND_MORSEL = registerItem(
                        "raw_wonderland_morsel",
                        () -> new WonderlandDishItem(SakuraNameStyle.WONDERLAND_BARRIER, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(2).saturationModifier(0.3F).build(), null));
        public static final DeferredItem<WonderlandDishItem> RAW_JABBERWOCK_MEAT = registerItem(
                        "raw_jabberwock_meat",
                        () -> new WonderlandDishItem(SakuraNameStyle.TIER_SUPREME, 64, true,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(5).saturationModifier(0.45F).build(), null));

        public static final DeferredItem<WonderlandDishItem> COOKED_WONDERLAND_HARE = registerItem(
                        "cooked_wonderland_hare",
                        () -> new WonderlandDishItem(SakuraNameStyle.WONDERLAND_CORE, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(7).saturationModifier(0.75F).build(), null));
        public static final DeferredItem<WonderlandDishItem> COOKED_DODO_MEAT = registerItem(
                        "cooked_dodo_meat",
                        () -> new WonderlandDishItem(SakuraNameStyle.WONDERLAND_CORE, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(8).saturationModifier(0.8F).build(), null));
        public static final DeferredItem<WonderlandDishItem> COOKED_MOCK_TURTLE_MEAT = registerItem(
                        "cooked_mock_turtle_meat",
                        () -> new WonderlandDishItem(SakuraNameStyle.GLACIAL, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(9).saturationModifier(0.85F).build(), null));
        public static final DeferredItem<WonderlandDishItem> COOKED_GRYPHON_MEAT = registerItem(
                        "cooked_gryphon_meat",
                        () -> new WonderlandDishItem(SakuraNameStyle.WONDERLAND_CORE, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(10).saturationModifier(0.9F).build(), null));
        public static final DeferredItem<WonderlandDishItem> COOKED_WONDERLAND_MORSEL = registerItem(
                        "cooked_wonderland_morsel",
                        () -> new WonderlandDishItem(SakuraNameStyle.WONDERLAND_CORE, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(6).saturationModifier(0.75F).build(), null));
        public static final DeferredItem<WonderlandDishItem> COOKED_JABBERWOCK_MEAT = registerItem(
                        "cooked_jabberwock_meat",
                        () -> new WonderlandDishItem(SakuraNameStyle.TIER_SUPREME, 64, true,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(12).saturationModifier(1.0F).build(), null));

        public static final DeferredItem<WonderlandDishItem> QUEEN_STOLEN_BERRY_TART = registerItem(
                        "queen_stolen_berry_tart",
                        () -> new WonderlandDishItem(SakuraNameStyle.TIER_SUPREME, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(9).saturationModifier(0.9F).alwaysEdible()
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.REGENERATION, 400, 1), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 1800, 1), 1.0F)
                                                        .build(),
                                        null));

        public static final DeferredItem<WonderlandDishItem> MAD_TEA_GLAZED_HARE = registerItem(
                        "mad_tea_glazed_hare",
                        () -> new WonderlandDishItem(SakuraNameStyle.WONDERLAND_CORE, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(12).saturationModifier(0.95F).alwaysEdible()
                                                        .usingConvertsTo(net.minecraft.world.item.Items.BOWL)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 3600, 1), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.JUMP, 3600, 1), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.DIG_SPEED, 3600, 0), 1.0F)
                                                        .build(),
                                        null));

        public static final DeferredItem<WonderlandDishItem> CAUCUS_HERB_ROAST_DODO = registerItem(
                        "caucus_herb_roast_dodo",
                        () -> new WonderlandDishItem(SakuraNameStyle.WONDERLAND_BARRIER, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(13).saturationModifier(0.95F)
                                                        .usingConvertsTo(net.minecraft.world.item.Items.BOWL)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.DOLPHINS_GRACE, 3600, 0), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 2400, 1), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.REGENERATION, 900, 0), 1.0F)
                                                        .build(),
                                        null));

        public static final DeferredItem<WonderlandDishItem> TULGEY_MUSHROOM_GRYPHON_STEW = registerItem(
                        "tulgey_mushroom_gryphon_stew",
                        () -> new WonderlandDishItem(SakuraNameStyle.GLACIAL, 64, false,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(14).saturationModifier(1.0F).alwaysEdible()
                                                        .usingConvertsTo(net.minecraft.world.item.Items.BOWL)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.SLOW_FALLING, 4800, 0), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.NIGHT_VISION, 4800, 0), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 3600, 0), 1.0F)
                                                        .build(),
                                        null));

        public static final DeferredItem<WonderlandDishItem> ROYAL_JABBERWOCK_BANQUET = registerItem(
                        "royal_jabberwock_banquet",
                        () -> new WonderlandDishItem(SakuraNameStyle.TIER_SUPREME, 64, true,
                                        new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(18).saturationModifier(1.1F).alwaysEdible()
                                                        .usingConvertsTo(net.minecraft.world.item.Items.BOWL)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 6000, 1), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, 6000, 0), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 3600, 1), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.ABSORPTION, 4800, 2), 1.0F)
                                                        .build(),
                                        null));

        // 6. All Wonderland Denizen & Boss Spawn Eggs (16)
        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.CardSoldierEntity>> CARD_SOLDIER_SPAWN_EGG = registerItem(
                        "card_soldier_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.CARD_SOLDIER,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        "tooltip.sakuramemorial.card_soldier_spawn_egg",
                                        net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_IRON.value()));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.CheshireCatEntity>> CHESHIRE_CAT_SPAWN_EGG = registerItem(
                        "cheshire_cat_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.CHESHIRE_CAT,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        "tooltip.sakuramemorial.cheshire_cat_spawn_egg",
                                        net.minecraft.sounds.SoundEvents.CAT_PURREOW));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.MadHatterEntity>> MAD_HATTER_SPAWN_EGG = registerItem(
                        "mad_hatter_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.MAD_HATTER,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        "tooltip.sakuramemorial.mad_hatter_spawn_egg",
                                        net.minecraft.sounds.SoundEvents.VILLAGER_CELEBRATE));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.MarchHareEntity>> MARCH_HARE_SPAWN_EGG = registerItem(
                        "march_hare_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.MARCH_HARE,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        "tooltip.sakuramemorial.march_hare_spawn_egg",
                                        net.minecraft.sounds.SoundEvents.RABBIT_AMBIENT));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.BlueCaterpillarEntity>> BLUE_CATERPILLAR_SPAWN_EGG = registerItem(
                        "blue_caterpillar_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.BLUE_CATERPILLAR,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        "tooltip.sakuramemorial.blue_caterpillar_spawn_egg",
                                        net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity>> QUEEN_OF_HEARTS_SPAWN_EGG = registerItem(
                        "queen_of_hearts_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.QUEEN_OF_HEARTS,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        "tooltip.sakuramemorial.queen_of_hearts_spawn_egg",
                                        net.minecraft.sounds.SoundEvents.WITHER_SPAWN));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.JabberwockEntity>> JABBERWOCK_SPAWN_EGG = registerItem(
                        "jabberwock_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.JABBERWOCK,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        "tooltip.sakuramemorial.jabberwock_spawn_egg",
                                        net.minecraft.sounds.SoundEvents.ENDER_DRAGON_GROWL));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.ChessPieceEntity>> CHESS_PIECE_SPAWN_EGG = registerItem(
                        "chess_piece_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.CHESS_PIECE,
                                        SakuraNameStyle.WONDERLAND_BARRIER,
                                        null,
                                        net.minecraft.sounds.SoundEvents.STONE_PLACE));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.TweedleTwinEntity>> TWEEDLE_TWIN_SPAWN_EGG = registerItem(
                        "tweedle_twin_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.TWEEDLE_TWIN,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        null,
                                        net.minecraft.sounds.SoundEvents.VILLAGER_AMBIENT));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.HumptyDumptyEntity>> HUMPTY_DUMPTY_SPAWN_EGG = registerItem(
                        "humpty_dumpty_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.HUMPTY_DUMPTY,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        null,
                                        net.minecraft.sounds.SoundEvents.TURTLE_EGG_CRACK));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.DormouseEntity>> DORMOUSE_SPAWN_EGG = registerItem(
                        "dormouse_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.DORMOUSE,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        null,
                                        net.minecraft.sounds.SoundEvents.CAT_PURR));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.DodoEntity>> DODO_SPAWN_EGG = registerItem(
                        "dodo_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.DODO,
                                        SakuraNameStyle.WONDERLAND_BARRIER,
                                        null,
                                        net.minecraft.sounds.SoundEvents.CHICKEN_AMBIENT));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.MockTurtleEntity>> MOCK_TURTLE_SPAWN_EGG = registerItem(
                        "mock_turtle_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.MOCK_TURTLE,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        null,
                                        net.minecraft.sounds.SoundEvents.TURTLE_AMBIENT_LAND));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.GryphonEntity>> GRYPHON_SPAWN_EGG = registerItem(
                        "gryphon_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.GRYPHON,
                                        SakuraNameStyle.WONDERLAND_BARRIER,
                                        null,
                                        net.minecraft.sounds.SoundEvents.PARROT_AMBIENT));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.WhiteQueenEntity>> WHITE_QUEEN_SPAWN_EGG = registerItem(
                        "white_queen_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.WHITE_QUEEN,
                                        SakuraNameStyle.WONDERLAND_BARRIER,
                                        null,
                                        net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME));

        public static final DeferredItem<WonderlandSpawnEggItem<com.sakurarina.sakuramemorial.entity.RedQueenEntity>> RED_QUEEN_SPAWN_EGG = registerItem(
                        "red_queen_spawn_egg",
                        () -> new WonderlandSpawnEggItem<>(
                                        com.sakurarina.sakuramemorial.entity.ModEntities.RED_QUEEN,
                                        SakuraNameStyle.WONDERLAND_CORE,
                                        null,
                                        net.minecraft.sounds.SoundEvents.BELL_BLOCK));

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

        // ==================== Independent Curios Accessories & Community Relic ====================
        public static final DeferredItem<Item> THE_COMMUNITY = registerItem(
                        "the_community",
                        () -> new Item(SakuraNameStyle.GENESIS.applyTo(new Item.Properties().stacksTo(16).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.GENESIS.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> HIZAKURA_INGOT = registerItem(
                        "hizakura_ingot",
                        () -> new Item(SakuraNameStyle.RELIC_ASTRAL.applyTo(new Item.Properties().stacksTo(64).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.RELIC_ASTRAL.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> DREAM_ASHES = registerItem(
                        "dream_ashes",
                        () -> new Item(SakuraNameStyle.RELIC_MEMORIAL.applyTo(new Item.Properties().stacksTo(64).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.RELIC_MEMORIAL.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> EXO_PRISM = registerItem(
                        "exo_prism",
                        () -> new Item(SakuraNameStyle.GENESIS.applyTo(new Item.Properties().stacksTo(16).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.GENESIS.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> YUZAKURA_INGOT = registerItem(
                        "yuzakura_ingot",
                        () -> new Item(SakuraNameStyle.PERMAFROST_TIER_GENESIS.applyTo(new Item.Properties().stacksTo(64).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.PERMAFROST_TIER_GENESIS.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> MYRIAD_FEAST = registerItem(
                        "myriad_feast",
                        () -> new Item(SakuraNameStyle.WONDERLAND_CORE.applyTo(new Item.Properties().stacksTo(64).fireResistant()
                                        .food(new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(20).saturationModifier(1.2F).alwaysEdible()
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.REGENERATION, 400, 1), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.ABSORPTION, 2400, 2), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 2400, 1), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.WATER_BREATHING, 2400, 0), 1.0F)
                                                        .build()))) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.WONDERLAND_CORE.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> HYAKKA_CROWN = registerItem(
                        "hyakka_crown",
                        () -> new Item(SakuraNameStyle.RELIC_SAKURA.applyTo(new Item.Properties().stacksTo(64).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.RELIC_SAKURA.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> BANBOKU_HEART = registerItem(
                        "banboku_heart",
                        () -> new Item(SakuraNameStyle.WONDERLAND_UNIT.applyTo(new Item.Properties().stacksTo(64).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.WONDERLAND_UNIT.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> BOUNTIFUL_SHEAF = registerItem(
                        "bountiful_sheaf",
                        () -> new Item(SakuraNameStyle.RELIC_ASTRAL.applyTo(new Item.Properties().stacksTo(64).fireResistant()
                                        .food(new net.minecraft.world.food.FoodProperties.Builder()
                                                        .nutrition(20).saturationModifier(1.2F).alwaysEdible()
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.SATURATION, 200, 0), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.DIG_SPEED, 2400, 1), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 2400, 1), 1.0F)
                                                        .effect(() -> new net.minecraft.world.effect.MobEffectInstance(
                                                                        net.minecraft.world.effect.MobEffects.LUCK, 2400, 1), 1.0F)
                                                        .build()))) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.RELIC_ASTRAL.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> EVERGROWING_SOIL = registerItem(
                        "evergrowing_soil",
                        () -> new Item(SakuraNameStyle.RELIC_ASTRAL.applyTo(new Item.Properties().stacksTo(64).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.RELIC_ASTRAL.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> CELESTIAL_WOOD = registerItem(
                        "celestial_wood",
                        () -> new Item(SakuraNameStyle.GLACIAL.applyTo(new Item.Properties().stacksTo(64).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.GLACIAL.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> CALABASH_VINE = registerItem(
                        "calabash_vine",
                        () -> new Item(SakuraNameStyle.WONDERLAND_UNIT.applyTo(new Item.Properties().stacksTo(64).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.WONDERLAND_UNIT.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> ELEMENTAL_CORE = registerItem(
                        "elemental_core",
                        () -> new Item(SakuraNameStyle.ASTRAL.applyTo(new Item.Properties().stacksTo(64).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.ASTRAL.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<Item> SHINRA_ESSENCE = registerItem(
                        "shinra_essence",
                        () -> new Item(SakuraNameStyle.PERMAFROST_TIER_GENESIS.applyTo(new Item.Properties().stacksTo(16).fireResistant())) {
                                @Override
                                public net.minecraft.network.chat.Component getName(net.minecraft.world.item.ItemStack stack) {
                                        return SakuraNameStyle.PERMAFROST_TIER_GENESIS.apply(super.getName(stack));
                                }

                                @Override
                                public boolean isFoil(net.minecraft.world.item.ItemStack stack) {
                                        return true;
                                }
                        });
        public static final DeferredItem<FloriaCurioItem> LIFE_RING = registerItem("life_ring", () -> new FloriaCurioItem("life_ring"));
        public static final DeferredItem<FloriaCurioItem> WATER_REPELLING_PEARL = registerItem("water_repelling_pearl", () -> new FloriaCurioItem("water_repelling_pearl"));
        public static final DeferredItem<FloriaCurioItem> THERMAL_TRACKER = registerItem("thermal_tracker", () -> new FloriaCurioItem("thermal_tracker"));

        private static <T extends Item> DeferredItem<T> registerItem(String name, Supplier<T> sup) {
                DeferredItem<T> toReturn = ITEMS.register(name, sup);
                ALL_ITEMS.add(toReturn);
                return toReturn;
        }

        @org.jetbrains.annotations.Nullable
        private static DeferredItem<Item> registerCuriosItem(String name) {
                if (!com.sakurarina.sakuramemorial.compat.curios.CuriosBridge.isLoaded()) {
                        return null;
                }
                DeferredItem<Item> toReturn = ITEMS.register(name,
                                com.sakurarina.sakuramemorial.compat.curios.CuriosBridge::createCryoSoulItem);
                ALL_ITEMS.add(toReturn);
                return toReturn;
        }

        @org.jetbrains.annotations.Nullable
        private static DeferredItem<Item> registerAe2WtLibTerminal() {
                if (!com.sakurarina.sakuramemorial.compat.ae2wtlib.Ae2WtLibBridge.isLoaded()) {
                        return null;
                }
                DeferredItem<Item> toReturn = ITEMS.register("wireless_mnemosyne_terminal",
                                com.sakurarina.sakuramemorial.compat.ae2wtlib.Ae2WtLibBridge::createWirelessMnemosyneTerminalItem);
                ALL_ITEMS.add(toReturn);
                return toReturn;
        }

        public static void register(IEventBus eventBus) {
                ITEMS.register(eventBus);
        }
}
