package com.sakurarina.sakuramemorial.recipe;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.CompositeEntryBase;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.entries.TagEntry;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Dynamic Villager &amp; Wandering Trader trade registry for the Sakura
 * Emporium
 * ({@link SakuraMachineType#SAKURA_EMPORIUM}).
 *
 * - Top-left Function Slot accepts:
 * - Any Villager workstation block (dynamically discovered by iterating all
 * registered
 * {@link VillagerProfession}s and their matching {@link PoiType} block states,
 * automatically
 * supporting all vanilla and modded professions).
 * - Blank Module ({@code sakuramemorial:blank_module}) -> Wandering Trader
 * mode.
 * - Empty Function Slot -> machine remains idle (trading disabled).
 * - Reads levels 1~5 (and any extra levels) from {@link VillagerTrades#TRADES}
 * (which already
 * includes all {@code VillagerTradesEvent} injections) and
 * {@link VillagerTrades#WANDERING_TRADER_TRADES}
 * (which includes all {@code WandererTradesEvent} injections).
 * - Preserves full {@code DataComponents} on both inputs (cost A + cost B) and
 * outputs.
 */
public final class SakuraEmporiumRegistry {

    public static final double DEFAULT_ENERGY = 16_000.0;
    public static final int DEFAULT_DURATION = 200;

    private static final TagKey<Item> BRUSH_TAG = ItemTags
            .create(ResourceLocation.fromNamespaceAndPath("c", "tools/brush"));
    private static final ResourceLocation ATM_SUSPICIOUS_CLAY_ID = ResourceLocation.fromNamespaceAndPath("allthemodium",
            "suspicious_clay");
    private static final ResourceLocation ATM_SUSPICIOUS_SOUL_SAND_ID = ResourceLocation
            .fromNamespaceAndPath("allthemodium", "suspicious_soul_sand");
    private static final ResourceKey<LootTable> ATM_ARCH_CLAY_TABLE = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath("allthemodium", "arch"));
    private static final ResourceKey<LootTable> ATM_ARCH_SOUL_SAND_TABLE = ResourceKey.create(Registries.LOOT_TABLE,
            ResourceLocation.fromNamespaceAndPath("allthemodium", "arch2"));
    private static final ResourceLocation ATM_UPGRADE_TEMPLATE_ID = ResourceLocation
            .fromNamespaceAndPath("allthemodium", "allthemodium_upgrade_smithing_template");
    private static final ResourceLocation ATM_VIBRANIUM_TEMPLATE_ID = ResourceLocation
            .fromNamespaceAndPath("allthemodium", "vibranium_upgrade_smithing_template");

    public record TradeEntry(
            ItemStack costA,
            ItemStack costB,
            ItemStack result,
            int tier) {
        public boolean hasCostB() {
            return !costB.isEmpty();
        }
    }

    private static volatile Map<Item, VillagerProfession> cachedWorkstationToProfession = null;
    private static volatile Map<VillagerProfession, List<Item>> cachedProfessionToWorkstations = null;

    private static volatile boolean enchantBookFieldsResolved = false;
    @Nullable
    private static Field enchantBookTagField = null;
    @Nullable
    private static Field enchantBookMinLevelField = null;
    @Nullable
    private static Field enchantBookMaxLevelField = null;

    private SakuraEmporiumRegistry() {
    }

    public static void invalidateCache() {
        cachedWorkstationToProfession = null;
        cachedProfessionToWorkstations = null;
    }

    private static void ensureWorkstationCache() {
        if (cachedWorkstationToProfession != null && cachedProfessionToWorkstations != null) {
            return;
        }
        Map<Item, VillagerProfession> itemToProf = new LinkedHashMap<>();
        Map<VillagerProfession, List<Item>> profToItems = new LinkedHashMap<>();

        List<Holder.Reference<PoiType>> allPois = BuiltInRegistries.POINT_OF_INTEREST_TYPE.holders().toList();

        for (VillagerProfession profession : BuiltInRegistries.VILLAGER_PROFESSION) {
            if (profession == VillagerProfession.NONE || profession == VillagerProfession.NITWIT) {
                continue;
            }
            Set<Item> workstations = new LinkedHashSet<>();
            for (Holder.Reference<PoiType> poiHolder : allPois) {
                boolean matches = false;
                try {
                    matches = profession.heldJobSite().test(poiHolder)
                            || profession.acquirableJobSite().test(poiHolder);
                } catch (Throwable ignored) {
                }
                if (!matches) {
                    continue;
                }
                for (BlockState state : poiHolder.value().matchingStates()) {
                    Block block = state.getBlock();
                    Item item = block.asItem();
                    if (item != Items.AIR) {
                        workstations.add(item);
                        itemToProf.putIfAbsent(item, profession);
                    }
                }
            }
            if (!workstations.isEmpty()) {
                profToItems.put(profession, List.copyOf(workstations));
            }
        }

        cachedWorkstationToProfession = Collections.unmodifiableMap(itemToProf);
        cachedProfessionToWorkstations = Collections.unmodifiableMap(profToItems);
    }

    public static boolean isWorkstationItem(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ensureWorkstationCache();
        return cachedWorkstationToProfession.containsKey(stack.getItem());
    }

    @Nullable
    public static VillagerProfession resolveProfession(ItemStack fnStack) {
        if (fnStack == null || fnStack.isEmpty() || ModuleRecipeGroups.isBlank(fnStack)) {
            return null;
        }
        ensureWorkstationCache();
        return cachedWorkstationToProfession.get(fnStack.getItem());
    }

    public static boolean isWanderingTraderMode(ItemStack fnStack) {
        return fnStack != null && !fnStack.isEmpty() && ModuleRecipeGroups.isBlank(fnStack);
    }

    public static boolean isBrushItem(ItemStack fnStack) {
        if (fnStack == null || fnStack.isEmpty()) {
            return false;
        }
        return fnStack.getItem() instanceof BrushItem
                || fnStack.is(Items.BRUSH)
                || fnStack.is(BRUSH_TAG);
    }

    public static boolean isFrogspawnItem(ItemStack fnStack) {
        return fnStack != null && !fnStack.isEmpty() && fnStack.is(Items.FROGSPAWN);
    }

    /**
     * Collects Frogspawn Froglight trades: {@code 1x Magma Cream -> 1x any Froglight}.
     */
    public static List<TradeEntry> collectFroglightTrades() {
        return List.of(
                new TradeEntry(new ItemStack(Items.MAGMA_CREAM, 1), ItemStack.EMPTY,
                        new ItemStack(Items.OCHRE_FROGLIGHT, 1), 1),
                new TradeEntry(new ItemStack(Items.MAGMA_CREAM, 1), ItemStack.EMPTY,
                        new ItemStack(Items.VERDANT_FROGLIGHT, 1), 1),
                new TradeEntry(new ItemStack(Items.MAGMA_CREAM, 1), ItemStack.EMPTY,
                        new ItemStack(Items.PEARLESCENT_FROGLIGHT, 1), 1));
    }

    /**
     * Resolves the best {@link Level} for evaluating
     * {@link VillagerTrades.ItemListing}s.
     * Prefers the live ServerLevel (in singleplayer / server) so
     * ServerLevel-dependent listings
     * such as Explorer Maps resolve accurately.
     */
    private static Level resolveEvaluationLevel(Level fallbackLevel) {
        if (!fallbackLevel.isClientSide()) {
            return fallbackLevel;
        }
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && server.overworld() != null) {
            return server.overworld();
        }
        return fallbackLevel;
    }

    /**
     * Collects all trades for a specific {@link VillagerProfession} (or Wandering
     * Trader when
     * {@code profession == null}), sorted with 2-input (A+B) trades before 1-input
     * trades so
     * dual-input trades take priority when both inputs are present.
     */
    public static List<TradeEntry> collectTrades(Level level, @Nullable VillagerProfession profession) {
        Level evalLevel = resolveEvaluationLevel(level);
        Int2ObjectMap<VillagerTrades.ItemListing[]> tradeMap = (profession == null)
                ? VillagerTrades.WANDERING_TRADER_TRADES
                : VillagerTrades.TRADES.get(profession);
        if (tradeMap == null || tradeMap.isEmpty()) {
            return List.of();
        }

        Entity dummyTrader = createDummyTrader(evalLevel, profession);
        long baseSeed = (profession == null)
                ? 0x5A4B3C2D1E0F9A8BL
                : hashResourceLocation(BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession));

        int[] tiers = tradeMap.keySet().toIntArray();
        Arrays.sort(tiers);

        Map<String, TradeEntry> dedupMap = new LinkedHashMap<>();

        for (int tier : tiers) {
            VillagerTrades.ItemListing[] listings = tradeMap.get(tier);
            if (listings == null || listings.length == 0) {
                continue;
            }
            for (int idx = 0; idx < listings.length; idx++) {
                VillagerTrades.ItemListing listing = listings[idx];
                if (listing == null) {
                    continue;
                }
                long listingSeed = baseSeed ^ ((long) tier * 0x9E3779B97F4A7C15L) ^ ((long) idx * 0xBF58476D1CE4E5B9L);
                collectListingTrades(evalLevel, dummyTrader, listing, tier, listingSeed, dedupMap);
            }
        }

        List<TradeEntry> entries = new ArrayList<>(dedupMap.values());
        // Prioritize dual-input (A+B) trades before single-input trades
        entries.sort((a, b) -> Boolean.compare(b.hasCostB(), a.hasCostB()));
        return entries;
    }

    private static void collectListingTrades(
            Level evalLevel,
            @Nullable Entity dummyTrader,
            VillagerTrades.ItemListing listing,
            int tier,
            long seed,
            Map<String, TradeEntry> dedupMap) {
        if (listing instanceof VillagerTrades.TypeSpecificTrade typeSpecific) {
            List<Map.Entry<VillagerType, VillagerTrades.ItemListing>> typedEntries = new ArrayList<>(
                    typeSpecific.trades().entrySet());
            typedEntries.sort(Comparator.comparing(e -> {
                ResourceLocation key = BuiltInRegistries.VILLAGER_TYPE.getKey(e.getKey());
                return key != null ? key.toString() : "";
            }));
            int subIdx = 0;
            for (Map.Entry<VillagerType, VillagerTrades.ItemListing> sub : typedEntries) {
                if (sub.getValue() != null) {
                    collectListingTrades(
                            evalLevel,
                            dummyTrader,
                            sub.getValue(),
                            tier,
                            seed ^ ((long) (++subIdx) * 0x94D049BB133111EBL),
                            dedupMap);
                }
            }
            return;
        }

        if (listing instanceof VillagerTrades.EnchantBookForEmeralds bookListing) {
            if (expandEnchantBookListing(evalLevel, bookListing, tier, dedupMap)) {
                return;
            }
        }

        if (listing instanceof VillagerTrades.TippedArrowForItemsAndEmeralds tippedListing) {
            if (expandTippedArrowListing(evalLevel, tippedListing, tier, dedupMap)) {
                return;
            }
        }

        if (listing instanceof VillagerTrades.EmeraldsForVillagerTypeItem typeItemListing) {
            if (expandVillagerTypeItemListing(typeItemListing, tier, dedupMap)) {
                return;
            }
        }

        if (listing instanceof VillagerTrades.EnchantedItemForEmeralds enchantedItemListing) {
            if (expandEnchantedItemAsPlainMinCost(enchantedItemListing, tier, dedupMap)) {
                return;
            }
        }

        if (listing instanceof VillagerTrades.DyedArmorForEmeralds dyedArmorListing) {
            if (expandDyedArmorAsPlain(dyedArmorListing, tier, dedupMap)) {
                return;
            }
        }

        RandomSource rng = RandomSource.create(seed);
        MerchantOffer offer = null;
        try {
            offer = listing.getOffer(dummyTrader, rng);
        } catch (Throwable ignored) {
        }
        if (offer == null) {
            return;
        }
        ItemStack costA = offer.getBaseCostA();
        if (costA.isEmpty()) {
            costA = offer.getCostA();
        }
        ItemStack costB = offer.getCostB();
        ItemStack result = offer.getResult();
        if (costA.isEmpty() || result.isEmpty()) {
            return;
        }
        addDedupTrade(dedupMap, new TradeEntry(
                costA.copy(),
                costB.isEmpty() ? ItemStack.EMPTY : costB.copy(),
                result.copy(),
                tier));
    }

    private static void addDedupTrade(Map<String, TradeEntry> dedupMap, TradeEntry entry) {
        if (entry.result().is(Items.ENCHANTED_BOOK) && entry.costA().is(Items.EMERALD)) {
            String key = "ench_book_emerald|" + stackKey(entry.costB()) + "->" + stackKey(entry.result());
            TradeEntry existing = dedupMap.get(key);
            if (existing == null || entry.costA().getCount() > existing.costA().getCount()) {
                dedupMap.put(key, entry);
            }
            return;
        }
        String key = buildDedupKey(entry.costA(), entry.costB(), entry.result());
        dedupMap.putIfAbsent(key, entry);
    }

    private static void ensureEnchantBookFields() {
        if (enchantBookFieldsResolved) {
            return;
        }
        try {
            Field tagField = VillagerTrades.EnchantBookForEmeralds.class.getDeclaredField("tradeableEnchantments");
            tagField.setAccessible(true);
            enchantBookTagField = tagField;
        } catch (Throwable ignored) {
        }
        try {
            Field minField = VillagerTrades.EnchantBookForEmeralds.class.getDeclaredField("minLevel");
            minField.setAccessible(true);
            enchantBookMinLevelField = minField;
        } catch (Throwable ignored) {
        }
        try {
            Field maxField = VillagerTrades.EnchantBookForEmeralds.class.getDeclaredField("maxLevel");
            maxField.setAccessible(true);
            enchantBookMaxLevelField = maxField;
        } catch (Throwable ignored) {
        }
        enchantBookFieldsResolved = true;
    }

    @SuppressWarnings("unchecked")
    private static boolean expandEnchantBookListing(
            Level evalLevel,
            VillagerTrades.EnchantBookForEmeralds listing,
            int tier,
            Map<String, TradeEntry> dedupMap) {
        Optional<Registry<Enchantment>> registryOpt = evalLevel.registryAccess().registry(Registries.ENCHANTMENT);
        if (registryOpt.isEmpty()) {
            return false;
        }

        ensureEnchantBookFields();
        TagKey<Enchantment> tagKey = EnchantmentTags.TRADEABLE;
        int minLevel = 0;
        int maxLevel = Integer.MAX_VALUE;
        try {
            if (enchantBookTagField != null && enchantBookTagField.get(listing) instanceof TagKey<?> tk) {
                tagKey = (TagKey<Enchantment>) tk;
            }
            if (enchantBookMinLevelField != null) {
                minLevel = enchantBookMinLevelField.getInt(listing);
            }
            if (enchantBookMaxLevelField != null) {
                maxLevel = enchantBookMaxLevelField.getInt(listing);
            }
        } catch (Throwable ignored) {
        }

        Optional<HolderSet.Named<Enchantment>> tagOpt = registryOpt.get().getTag(tagKey);
        if (tagOpt.isEmpty() || tagOpt.get().size() == 0) {
            return false;
        }

        List<Holder<Enchantment>> holders = new ArrayList<>();
        for (Holder<Enchantment> holder : tagOpt.get()) {
            holders.add(holder);
        }
        holders.sort(Comparator.comparing(h -> h.unwrapKey().map(k -> k.location().toString()).orElse("")));

        boolean addedAny = false;
        for (Holder<Enchantment> holder : holders) {
            Enchantment enchantment = holder.value();
            int lo = Math.max(enchantment.getMinLevel(), minLevel);
            int hi = Math.min(enchantment.getMaxLevel(), maxLevel);
            if (lo > hi) {
                continue;
            }
            for (int enchLevel = lo; enchLevel <= hi; enchLevel++) {
                ItemStack result = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(holder, enchLevel));
                int maxEmeraldCost = computeMaxEnchantedBookEmeraldCost(holder, enchLevel);
                ItemStack costA = new ItemStack(Items.EMERALD, maxEmeraldCost);
                ItemStack costB = new ItemStack(Items.BOOK, 1);
                addDedupTrade(dedupMap, new TradeEntry(costA, costB, result, tier));
                addedAny = true;
            }
        }
        return addedAny;
    }

    /**
     * Computes the maximum possible emerald cost for a villager enchanted book
     * trade:
     * Vanilla formula: {@code 2 + random.nextInt(5 + level * 10) + 3 * level},
     * doubled for {@link EnchantmentTags#DOUBLE_TRADE_PRICE}, capped at 64.
     * Maximum random roll is {@code 4 + level * 10}, giving {@code 6 + 13 * level}.
     */
    private static int computeMaxEnchantedBookEmeraldCost(Holder<Enchantment> holder, int enchLevel) {
        int cost = 6 + 13 * enchLevel;
        if (holder.is(EnchantmentTags.DOUBLE_TRADE_PRICE)) {
            cost *= 2;
        }
        return Math.min(64, Math.max(1, cost));
    }

    private static boolean expandTippedArrowListing(
            Level evalLevel,
            VillagerTrades.TippedArrowForItemsAndEmeralds listing,
            int tier,
            Map<String, TradeEntry> dedupMap) {
        Item fromItem = Items.ARROW;
        int fromCount = 5;
        Item toItem = Items.TIPPED_ARROW;
        int toCount = 5;
        int emeraldCost = 2;
        try {
            Field fFromItem = findField(listing.getClass(), "fromItem");
            Field fFromCount = findField(listing.getClass(), "fromCount");
            Field fToItem = findField(listing.getClass(), "toItem");
            Field fToCount = findField(listing.getClass(), "toCount");
            Field fEmeraldCost = findField(listing.getClass(), "emeraldCost");
            if (fFromItem != null && fFromItem.get(listing) instanceof Item it) {
                fromItem = it;
            }
            if (fFromCount != null) {
                fromCount = Math.max(1, fFromCount.getInt(listing));
            }
            if (fToItem != null && fToItem.get(listing) instanceof ItemStack st && !st.isEmpty()) {
                toItem = st.getItem();
            }
            if (fToCount != null) {
                toCount = Math.max(1, fToCount.getInt(listing));
            }
            if (fEmeraldCost != null) {
                emeraldCost = Math.max(1, fEmeraldCost.getInt(listing));
            }
        } catch (Throwable ignored) {
        }

        List<Holder.Reference<Potion>> potions = BuiltInRegistries.POTION.holders()
                .filter(h -> !h.value().getEffects().isEmpty() && evalLevel.potionBrewing().isBrewablePotion(h))
                .sorted(Comparator.comparing(h -> h.key().location().toString()))
                .toList();
        if (potions.isEmpty()) {
            return false;
        }

        for (Holder.Reference<Potion> potionHolder : potions) {
            ItemStack result = new ItemStack(toItem, toCount);
            result.set(DataComponents.POTION_CONTENTS, new PotionContents(potionHolder));
            addDedupTrade(dedupMap, new TradeEntry(
                    new ItemStack(Items.EMERALD, emeraldCost),
                    new ItemStack(fromItem, fromCount),
                    result,
                    tier));
        }
        return true;
    }

    private static boolean expandVillagerTypeItemListing(
            VillagerTrades.EmeraldsForVillagerTypeItem listing,
            int tier,
            Map<String, TradeEntry> dedupMap) {
        try {
            Field fTrades = findField(listing.getClass(), "trades");
            Field fCost = findField(listing.getClass(), "cost");
            if (fTrades == null || fCost == null) {
                return false;
            }
            if (!(fTrades.get(listing) instanceof Map<?, ?> rawMap) || rawMap.isEmpty()) {
                return false;
            }
            int cost = Math.max(1, fCost.getInt(listing));
            List<Map.Entry<VillagerType, Item>> entries = new ArrayList<>();
            for (Map.Entry<?, ?> e : rawMap.entrySet()) {
                if (e.getKey() instanceof VillagerType vt && e.getValue() instanceof Item item && item != Items.AIR) {
                    entries.add(Map.entry(vt, item));
                }
            }
            if (entries.isEmpty()) {
                return false;
            }
            entries.sort(Comparator.comparing(e -> {
                ResourceLocation key = BuiltInRegistries.VILLAGER_TYPE.getKey(e.getKey());
                return key != null ? key.toString() : "";
            }));
            for (Map.Entry<VillagerType, Item> entry : entries) {
                addDedupTrade(dedupMap, new TradeEntry(
                        new ItemStack(entry.getValue(), cost),
                        ItemStack.EMPTY,
                        new ItemStack(Items.EMERALD, 1),
                        tier));
            }
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean expandEnchantedItemAsPlainMinCost(
            VillagerTrades.EnchantedItemForEmeralds listing,
            int tier,
            Map<String, TradeEntry> dedupMap) {
        try {
            Field fItemStack = findField(listing.getClass(), "itemStack");
            Field fBaseCost = findField(listing.getClass(), "baseEmeraldCost");
            if (fItemStack == null || fBaseCost == null) {
                return false;
            }
            if (!(fItemStack.get(listing) instanceof ItemStack baseStack) || baseStack.isEmpty()) {
                return false;
            }
            int baseCost = fBaseCost.getInt(listing);
            // Vanilla EnchantedItemForEmeralds: i = 5 + random.nextInt(15); j =
            // Math.min(baseEmeraldCost + i, 64)
            int minCost = Math.min(64, Math.max(1, baseCost + 5));
            addDedupTrade(dedupMap, new TradeEntry(
                    new ItemStack(Items.EMERALD, minCost),
                    ItemStack.EMPTY,
                    new ItemStack(baseStack.getItem(), 1),
                    tier));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static boolean expandDyedArmorAsPlain(
            VillagerTrades.DyedArmorForEmeralds listing,
            int tier,
            Map<String, TradeEntry> dedupMap) {
        try {
            Field fItem = findField(listing.getClass(), "item");
            Field fValue = findField(listing.getClass(), "value");
            if (fItem == null || fValue == null) {
                return false;
            }
            if (!(fItem.get(listing) instanceof Item item) || item == Items.AIR) {
                return false;
            }
            int value = Math.max(1, fValue.getInt(listing));
            addDedupTrade(dedupMap, new TradeEntry(
                    new ItemStack(Items.EMERALD, value),
                    ItemStack.EMPTY,
                    new ItemStack(item, 1),
                    tier));
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @Nullable
    private static Field findField(Class<?> cls, String name) {
        Class<?> cur = cls;
        while (cur != null && cur != Object.class) {
            try {
                Field f = cur.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {
                cur = cur.getSuperclass();
            }
        }
        return null;
    }

    /**
     * Collects all archaeology trades for Brush mode:
     * {@code 1x Suspicious Block + 1x Clock -> Archaeology Loot Item}.
     * Dynamically expands all vanilla suspicious sand / gravel tables, Allthemodium
     * suspicious
     * clay / soul sand tables ({@code allthemodium:arch},
     * {@code allthemodium:arch2}), and any
     * other modded {@code *:archaeology/*} loot tables.
     */
    public static List<TradeEntry> collectArchaeologyTrades(Level level) {
        Map<String, TradeEntry> dedupMap = new LinkedHashMap<>();

        Item atmClay = resolveOptionalItem(ATM_SUSPICIOUS_CLAY_ID);
        Item atmSoulSand = resolveOptionalItem(ATM_SUSPICIOUS_SOUL_SAND_ID);

        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null && level != null && !level.isClientSide()) {
            server = level.getServer();
        }

        Set<ResourceKey<LootTable>> knownTables = new LinkedHashSet<>();
        List<ResourceKey<LootTable>> sandTables = List.of(
                BuiltInLootTables.DESERT_WELL_ARCHAEOLOGY,
                BuiltInLootTables.DESERT_PYRAMID_ARCHAEOLOGY,
                BuiltInLootTables.OCEAN_RUIN_WARM_ARCHAEOLOGY);
        List<ResourceKey<LootTable>> gravelTables = List.of(
                BuiltInLootTables.OCEAN_RUIN_COLD_ARCHAEOLOGY,
                BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_COMMON,
                BuiltInLootTables.TRAIL_RUINS_ARCHAEOLOGY_RARE);
        knownTables.addAll(sandTables);
        knownTables.addAll(gravelTables);
        knownTables.add(ATM_ARCH_CLAY_TABLE);
        knownTables.add(ATM_ARCH_SOUL_SAND_TABLE);

        boolean liveSand = false;
        boolean liveGravel = false;
        boolean liveAtmClay = false;
        boolean liveAtmSoulSand = false;

        if (server != null) {
            for (ResourceKey<LootTable> tk : sandTables) {
                liveSand |= collectArchaeologyFromTable(server, tk, Items.SUSPICIOUS_SAND, dedupMap,
                        new LinkedHashSet<>());
            }
            for (ResourceKey<LootTable> tk : gravelTables) {
                liveGravel |= collectArchaeologyFromTable(server, tk, Items.SUSPICIOUS_GRAVEL, dedupMap,
                        new LinkedHashSet<>());
            }
            if (atmClay != null) {
                liveAtmClay |= collectArchaeologyFromTable(server, ATM_ARCH_CLAY_TABLE, atmClay, dedupMap,
                        new LinkedHashSet<>());
            }
            if (atmSoulSand != null) {
                liveAtmSoulSand |= collectArchaeologyFromTable(server, ATM_ARCH_SOUL_SAND_TABLE, atmSoulSand, dedupMap,
                        new LinkedHashSet<>());
            }

            // Dynamically discover any other modded *:archaeology/* loot tables
            try {
                Optional<Registry<LootTable>> ltRegistry = server.reloadableRegistries().get()
                        .registry(Registries.LOOT_TABLE);
                if (ltRegistry.isPresent()) {
                    List<ResourceKey<LootTable>> extraTables = ltRegistry.get().registryKeySet().stream()
                            .filter(k -> !knownTables.contains(k))
                            .filter(k -> {
                                String path = k.location().getPath();
                                return path.startsWith("archaeology/") || path.contains("/archaeology/");
                            })
                            .sorted(Comparator.comparing(k -> k.location().toString()))
                            .toList();
                    for (ResourceKey<LootTable> tk : extraTables) {
                        Item catalystBlock = resolveModdedArchaeologyBlock(tk.location().getPath(), atmClay,
                                atmSoulSand);
                        collectArchaeologyFromTable(server, tk, catalystBlock, dedupMap, new LinkedHashSet<>());
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        // Fallbacks when on a dedicated-server client (no live server loot tables
        // available for JEI)
        if (!liveSand) {
            populateFallbackArchaeology(Items.SUSPICIOUS_SAND, List.of(
                    Items.ARMS_UP_POTTERY_SHERD, Items.BREWER_POTTERY_SHERD,
                    Items.ARCHER_POTTERY_SHERD, Items.MINER_POTTERY_SHERD,
                    Items.PRIZE_POTTERY_SHERD, Items.SKULL_POTTERY_SHERD,
                    Items.ANGLER_POTTERY_SHERD, Items.SHELTER_POTTERY_SHERD,
                    Items.SNORT_POTTERY_SHERD, Items.SNIFFER_EGG,
                    Items.BRICK, Items.EMERALD, Items.STICK, Items.DIAMOND,
                    Items.GUNPOWDER, Items.TNT, Items.COAL, Items.WHEAT,
                    Items.GOLD_NUGGET, Items.WOODEN_HOE, Items.IRON_AXE), dedupMap);
        }
        if (!liveGravel) {
            populateFallbackArchaeology(Items.SUSPICIOUS_GRAVEL, List.of(
                    Items.BLADE_POTTERY_SHERD, Items.EXPLORER_POTTERY_SHERD,
                    Items.MOURNER_POTTERY_SHERD, Items.PLENTY_POTTERY_SHERD,
                    Items.BURN_POTTERY_SHERD, Items.DANGER_POTTERY_SHERD,
                    Items.FRIEND_POTTERY_SHERD, Items.HEART_POTTERY_SHERD,
                    Items.HEARTBREAK_POTTERY_SHERD, Items.HOWL_POTTERY_SHERD,
                    Items.SHEAF_POTTERY_SHERD,
                    Items.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE,
                    Items.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE,
                    Items.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE,
                    Items.HOST_ARMOR_TRIM_SMITHING_TEMPLATE,
                    Items.MUSIC_DISC_RELIC,
                    Items.IRON_AXE, Items.EMERALD, Items.WHEAT, Items.WOODEN_HOE,
                    Items.COAL, Items.GOLD_NUGGET, Items.BRICK, Items.CLAY,
                    Items.BLUE_DYE, Items.LIGHT_BLUE_DYE, Items.ORANGE_DYE, Items.WHITE_DYE,
                    Items.YELLOW_DYE, Items.OAK_HANGING_SIGN, Items.SPRUCE_HANGING_SIGN,
                    Items.CANDLE, Items.RED_CANDLE, Items.GREEN_CANDLE, Items.PURPLE_CANDLE,
                    Items.BROWN_CANDLE, Items.MAGENTA_STAINED_GLASS_PANE, Items.PINK_STAINED_GLASS_PANE,
                    Items.BLUE_STAINED_GLASS_PANE, Items.LIGHT_BLUE_STAINED_GLASS_PANE,
                    Items.RED_STAINED_GLASS_PANE, Items.YELLOW_STAINED_GLASS_PANE,
                    Items.PURPLE_STAINED_GLASS_PANE, Items.WHEAT_SEEDS, Items.BEETROOT_SEEDS,
                    Items.DEAD_BUSH, Items.FLOWER_POT, Items.STRING, Items.LEAD), dedupMap);
        }
        if (atmClay != null && !liveAtmClay) {
            Item atmTemplate = resolveOptionalItem(ATM_UPGRADE_TEMPLATE_ID);
            if (atmTemplate != null) {
                populateFallbackArchaeology(atmClay, List.of(atmTemplate), dedupMap);
            }
        }
        if (atmSoulSand != null && !liveAtmSoulSand) {
            Item vibTemplate = resolveOptionalItem(ATM_VIBRANIUM_TEMPLATE_ID);
            if (vibTemplate != null) {
                populateFallbackArchaeology(atmSoulSand, List.of(vibTemplate), dedupMap);
            }
        }

        return new ArrayList<>(dedupMap.values());
    }

    @Nullable
    private static Item resolveOptionalItem(ResourceLocation id) {
        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            return null;
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        return item == Items.AIR ? null : item;
    }

    private static Item resolveModdedArchaeologyBlock(String path, @Nullable Item atmClay, @Nullable Item atmSoulSand) {
        String lower = path.toLowerCase(java.util.Locale.ROOT);
        if (atmSoulSand != null && lower.contains("soul_sand")) {
            return atmSoulSand;
        }
        if (atmClay != null && lower.contains("clay")) {
            return atmClay;
        }
        if (lower.contains("gravel") || lower.contains("trail") || lower.contains("cold")) {
            return Items.SUSPICIOUS_GRAVEL;
        }
        return Items.SUSPICIOUS_SAND;
    }

    private static void populateFallbackArchaeology(Item suspiciousBlock, List<Item> outputs,
            Map<String, TradeEntry> dedupMap) {
        for (Item output : outputs) {
            if (output != null && output != Items.AIR) {
                addDedupTrade(dedupMap, new TradeEntry(
                        new ItemStack(suspiciousBlock, 1),
                        new ItemStack(Items.CLOCK, 1),
                        new ItemStack(output, 1),
                        1));
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean collectArchaeologyFromTable(
            MinecraftServer server,
            ResourceKey<LootTable> tableKey,
            Item suspiciousBlock,
            Map<String, TradeEntry> dedupMap,
            Set<ResourceKey<LootTable>> visited) {
        if (!visited.add(tableKey)) {
            return false;
        }
        try {
            LootTable table = server.reloadableRegistries().getLootTable(tableKey);
            if (table == LootTable.EMPTY) {
                return false;
            }
            Field poolsField = findField(LootTable.class, "pools");
            Field entriesField = findField(LootPool.class, "entries");
            if (poolsField == null || entriesField == null) {
                return false;
            }
            List<LootPool> pools = (List<LootPool>) poolsField.get(table);
            if (pools == null || pools.isEmpty()) {
                return false;
            }
            boolean addedAny = false;
            for (LootPool pool : pools) {
                List<LootPoolEntryContainer> containers = (List<LootPoolEntryContainer>) entriesField.get(pool);
                if (containers == null) {
                    continue;
                }
                for (LootPoolEntryContainer container : containers) {
                    addedAny |= collectArchaeologyEntry(server, container, suspiciousBlock, dedupMap, visited);
                }
            }
            return addedAny;
        } catch (Throwable ignored) {
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static boolean collectArchaeologyEntry(
            MinecraftServer server,
            LootPoolEntryContainer container,
            Item suspiciousBlock,
            Map<String, TradeEntry> dedupMap,
            Set<ResourceKey<LootTable>> visited) throws Exception {
        if (container instanceof LootItem lootItem) {
            Field itemField = findField(LootItem.class, "item");
            if (itemField == null) {
                return false;
            }
            Object itemObj = itemField.get(lootItem);
            Item item = null;
            if (itemObj instanceof Holder<?> holder && holder.value() instanceof Item hItem) {
                item = hItem;
            } else if (itemObj instanceof Item directItem) {
                item = directItem;
            }
            if (item != null && item != Items.AIR) {
                addDedupTrade(dedupMap, new TradeEntry(
                        new ItemStack(suspiciousBlock, 1),
                        new ItemStack(Items.CLOCK, 1),
                        new ItemStack(item, 1),
                        1));
                return true;
            }
            return false;
        }
        if (container instanceof TagEntry tagEntry) {
            Field tagField = findField(TagEntry.class, "tag");
            if (tagField != null && tagField.get(tagEntry) instanceof TagKey<?> rawTag) {
                TagKey<Item> itemTag = (TagKey<Item>) rawTag;
                boolean added = false;
                for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(itemTag)) {
                    Item item = holder.value();
                    if (item != Items.AIR) {
                        addDedupTrade(dedupMap, new TradeEntry(
                                new ItemStack(suspiciousBlock, 1),
                                new ItemStack(Items.CLOCK, 1),
                                new ItemStack(item, 1),
                                1));
                        added = true;
                    }
                }
                return added;
            }
            return false;
        }
        if (container instanceof NestedLootTable nested) {
            Field contentsField = findField(NestedLootTable.class, "contents");
            if (contentsField != null
                    && contentsField.get(nested) instanceof com.mojang.datafixers.util.Either<?, ?> either) {
                boolean[] added = { false };
                either.left().ifPresent(k -> {
                    if (k instanceof ResourceKey<?> rk) {
                        added[0] |= collectArchaeologyFromTable(server, (ResourceKey<LootTable>) rk, suspiciousBlock,
                                dedupMap, visited);
                    }
                });
                either.right().ifPresent(inlineTable -> {
                    if (inlineTable instanceof LootTable lt) {
                        try {
                            Field poolsField = findField(LootTable.class, "pools");
                            Field entriesField = findField(LootPool.class, "entries");
                            if (poolsField != null && entriesField != null) {
                                List<LootPool> pools = (List<LootPool>) poolsField.get(lt);
                                if (pools != null) {
                                    for (LootPool p : pools) {
                                        List<LootPoolEntryContainer> cs = (List<LootPoolEntryContainer>) entriesField
                                                .get(p);
                                        if (cs != null) {
                                            for (LootPoolEntryContainer c : cs) {
                                                added[0] |= collectArchaeologyEntry(server, c, suspiciousBlock,
                                                        dedupMap, visited);
                                            }
                                        }
                                    }
                                }
                            }
                        } catch (Exception ignored) {
                        }
                    }
                });
                return added[0];
            }
            return false;
        }
        if (container instanceof CompositeEntryBase composite) {
            Field childrenField = findField(CompositeEntryBase.class, "children");
            if (childrenField != null && childrenField.get(composite) instanceof List<?> children) {
                boolean added = false;
                for (Object child : children) {
                    if (child instanceof LootPoolEntryContainer childContainer) {
                        added |= collectArchaeologyEntry(server, childContainer, suspiciousBlock, dedupMap, visited);
                    }
                }
                return added;
            }
        }
        return false;
    }

    @Nullable
    private static Entity createDummyTrader(Level level, @Nullable VillagerProfession profession) {
        try {
            if (profession == null) {
                WanderingTrader trader = EntityType.WANDERING_TRADER.create(level);
                return trader;
            }
            Villager villager = EntityType.VILLAGER.create(level);
            if (villager != null) {
                villager.setVillagerData(villager.getVillagerData().setProfession(profession).setLevel(5));
            }
            return villager;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static long hashResourceLocation(@Nullable ResourceLocation id) {
        if (id == null) {
            return 1L;
        }
        long h = 1125899906842597L;
        String s = id.toString();
        for (int i = 0; i < s.length(); i++) {
            h = 31L * h + s.charAt(i);
        }
        return h;
    }

    private static String buildDedupKey(ItemStack costA, ItemStack costB, ItemStack result) {
        return stackKey(costA) + "|" + stackKey(costB) + "->" + stackKey(result);
    }

    private static String stackKey(ItemStack stack) {
        if (stack.isEmpty()) {
            return "empty";
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String comps = stack.isComponentsPatchEmpty() ? "" : stack.getComponentsPatch().toString();
        return id + "*" + stack.getCount() + comps;
    }

    /**
     * Checks if an input stack satisfies a trade cost stack.
     * - When the trade cost carries custom {@code DataComponents}, requires exact
     * component match.
     * - When the trade cost has no custom component patch, matches any stack of the
     * same item.
     */
    private static boolean matchesTradeCost(ItemStack input, ItemStack cost) {
        if (input.isEmpty() || cost.isEmpty()) {
            return false;
        }
        if (cost.isComponentsPatchEmpty()) {
            return input.is(cost.getItem());
        }
        return ItemStack.isSameItemSameComponents(input, cost);
    }

    /**
     * Allocates per-slot input consumption counts across all input slots for
     * {@code batch}
     * executions of a trade's costA (+ optional costB).
     * Supports costs split across multiple slots as well as multiple unstackable
     * inputs.
     * Returns an array of total consumed counts per slot, or {@code null} if inputs
     * are insufficient.
     */
    @Nullable
    private static int[] allocateBatchCosts(ItemStackHandler inputItems, ItemStack costA, ItemStack costB, int batch) {
        if (batch <= 0) {
            return null;
        }
        int slots = inputItems.getSlots();
        int[] available = new int[slots];
        for (int i = 0; i < slots; i++) {
            ItemStack st = inputItems.getStackInSlot(i);
            available[i] = com.sakurarina.sakuramemorial.item.ModItems.isPlaceholder(st) ? 0 : st.getCount();
        }
        int[] consumed = new int[slots];

        if (!allocateCost(inputItems, available, consumed, costA, (long) costA.getCount() * batch)) {
            return null;
        }
        if (!costB.isEmpty()
                && !allocateCost(inputItems, available, consumed, costB, (long) costB.getCount() * batch)) {
            return null;
        }
        return consumed;
    }

    private static boolean allocateCost(ItemStackHandler inputItems, int[] available, int[] consumed, ItemStack cost,
            long totalNeeded) {
        long remaining = totalNeeded;
        if (remaining <= 0L) {
            return true;
        }
        for (int i = 0; i < inputItems.getSlots(); i++) {
            if (available[i] <= 0) {
                continue;
            }
            ItemStack stack = inputItems.getStackInSlot(i);
            if (!matchesTradeCost(stack, cost)) {
                continue;
            }
            int take = (int) Math.min(remaining, available[i]);
            available[i] -= take;
            consumed[i] += take;
            remaining -= take;
            if (remaining <= 0L) {
                return true;
            }
        }
        return false;
    }

    private static int computeMaxTradeBatch(ItemStackHandler inputItems, ItemStack costA, ItemStack costB,
            int maxParallel) {
        if (maxParallel <= 0) {
            return 0;
        }
        long totalA = 0L;
        long totalB = 0L;
        int slots = inputItems.getSlots();
        for (int i = 0; i < slots; i++) {
            ItemStack stack = inputItems.getStackInSlot(i);
            if (stack.isEmpty() || com.sakurarina.sakuramemorial.item.ModItems.isPlaceholder(stack)) {
                continue;
            }
            if (matchesTradeCost(stack, costA)) {
                totalA += stack.getCount();
            }
            if (!costB.isEmpty() && matchesTradeCost(stack, costB)) {
                totalB += stack.getCount();
            }
        }
        long upper = Math.min(maxParallel, totalA / Math.max(1, costA.getCount()));
        if (!costB.isEmpty()) {
            upper = Math.min(upper, totalB / Math.max(1, costB.getCount()));
        }
        int hi = (int) Math.min(Integer.MAX_VALUE, upper);
        if (hi <= 0) {
            return 0;
        }
        if (allocateBatchCosts(inputItems, costA, costB, hi) != null) {
            return hi;
        }
        // Fallback binary search when costA and costB can match overlapping slots
        int lo = 1;
        int best = 0;
        hi--;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            if (allocateBatchCosts(inputItems, costA, costB, mid) != null) {
                best = mid;
                lo = mid + 1;
            } else {
                hi = mid - 1;
            }
        }
        return best;
    }

    public static Optional<MachineDynamicMatch> matchTrade(
            Level level,
            ItemStack fnStack,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink) {
        if (fnStack == null || fnStack.isEmpty()) {
            return Optional.empty();
        }
        List<TradeEntry> trades;
        if (isBrushItem(fnStack)) {
            trades = collectArchaeologyTrades(level);
        } else if (isFrogspawnItem(fnStack)) {
            trades = collectFroglightTrades();
        } else {
            VillagerProfession profession = null;
            if (!isWanderingTraderMode(fnStack)) {
                profession = resolveProfession(fnStack);
                if (profession == null) {
                    return Optional.empty();
                }
            }
            trades = collectTrades(level, profession);
        }
        if (trades.isEmpty()) {
            return Optional.empty();
        }

        for (TradeEntry trade : trades) {
            // Fast-fail if output does not match active whitelist or cannot fit even 1
            // batch
            if (!sink.canFit(List.of(trade.result()), Optional.empty())) {
                continue;
            }
            int maxBatch = computeMaxTradeBatch(inputItems, trade.costA(), trade.costB(), maxParallel);
            if (maxBatch <= 0) {
                continue;
            }

            int fitBatch = 1;
            if (maxBatch > 1) {
                if (sink.canFit(MachineDynamicMatch.scaleOutputs(List.of(trade.result()), maxBatch),
                        Optional.empty())) {
                    fitBatch = maxBatch;
                } else {
                    int lo = 2;
                    int hi = maxBatch - 1;
                    while (lo <= hi) {
                        int mid = (lo + hi) >>> 1;
                        if (sink.canFit(MachineDynamicMatch.scaleOutputs(List.of(trade.result()), mid),
                                Optional.empty())) {
                            fitBatch = mid;
                            lo = mid + 1;
                        } else {
                            hi = mid - 1;
                        }
                    }
                }
            }

            int[] totalConsumed = allocateBatchCosts(inputItems, trade.costA(), trade.costB(), fitBatch);
            if (totalConsumed == null) {
                continue;
            }

            final int finalBatch = fitBatch;
            final int[] finalConsumed = totalConsumed;
            final ItemStack resultCopy = trade.result().copy();
            return Optional.of(new MachineDynamicMatch(
                    DEFAULT_ENERGY,
                    DEFAULT_DURATION,
                    finalBatch,
                    () -> {
                        for (int i = 0; i < finalConsumed.length; i++) {
                            if (finalConsumed[i] > 0) {
                                inputItems.extractItem(i, finalConsumed[i], false);
                            }
                        }
                        sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(resultCopy), finalBatch),
                                Optional.empty());
                    }));
        }
        return Optional.empty();
    }

    /**
     * Collects JEI recipes for all Villager professions (via their workstation POI
     * blocks) and
     * the Wandering Trader (via Blank Module).
     */
    public static List<SakuraJeiRecipe> collectJeiRecipes(Level level) {
        ensureWorkstationCache();
        List<SakuraJeiRecipe> recipes = new ArrayList<>();

        // 1. Wandering Trader trades (Blank Module)
        Ingredient blankFn = ModuleRecipeGroups.ingredientOfBlank();
        List<TradeEntry> wandererTrades = collectTrades(level, null);
        int wIdx = 0;
        for (TradeEntry trade : wandererTrades) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID,
                    "emporium/wandering_trader_" + wIdx++);
            recipes.add(toJeiRecipe(blankFn, trade, id));
        }

        // 2. All registered Villager professions (vanilla & modded)
        for (Map.Entry<VillagerProfession, List<Item>> entry : cachedProfessionToWorkstations.entrySet()) {
            VillagerProfession profession = entry.getKey();
            List<Item> workstations = entry.getValue();
            if (workstations.isEmpty()) {
                continue;
            }
            List<TradeEntry> trades = collectTrades(level, profession);
            if (trades.isEmpty()) {
                continue;
            }
            Ingredient workstationFn = Ingredient.of(workstations.stream().map(ItemStack::new));
            ResourceLocation profKey = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession);
            String profSlug = profKey != null
                    ? profKey.getNamespace() + "_" + profKey.getPath()
                    : "unknown";
            int idx = 0;
            for (TradeEntry trade : trades) {
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                        SakuraMemorial.MOD_ID,
                        "emporium/" + profSlug + "_" + idx++);
                recipes.add(toJeiRecipe(workstationFn, trade, id));
            }
        }

        // 3. Archaeology trades (Brush in Function Slot: Suspicious Block + Clock ->
        // Archaeology Loot)
        List<TradeEntry> archTrades = collectArchaeologyTrades(level);
        if (!archTrades.isEmpty()) {
            List<ItemStack> brushes = BuiltInRegistries.ITEM.stream()
                    .map(ItemStack::new)
                    .filter(SakuraEmporiumRegistry::isBrushItem)
                    .toList();
            Ingredient brushFn = brushes.isEmpty()
                    ? Ingredient.of(Items.BRUSH)
                    : Ingredient.of(brushes.stream());
            int aIdx = 0;
            for (TradeEntry trade : archTrades) {
                ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                        SakuraMemorial.MOD_ID,
                        "emporium/archaeology_" + aIdx++);
                recipes.add(toJeiRecipe(brushFn, trade, id));
            }
        }

        // 4. Frogspawn Froglight trades (Frogspawn in Function Slot: 1x Magma Cream ->
        // 1x any Froglight)
        Ingredient frogspawnFn = Ingredient.of(Items.FROGSPAWN);
        int fIdx = 0;
        for (TradeEntry trade : collectFroglightTrades()) {
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID,
                    "emporium/froglight_" + fIdx++);
            recipes.add(toJeiRecipe(frogspawnFn, trade, id));
        }

        return recipes;
    }

    private static SakuraJeiRecipe toJeiRecipe(Ingredient fnItem, TradeEntry trade, ResourceLocation recipeId) {
        List<SizedIngredient> inputs = new ArrayList<>(2);
        inputs.add(toSizedIngredient(trade.costA()));
        if (trade.hasCostB()) {
            inputs.add(toSizedIngredient(trade.costB()));
        }
        return new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_EMPORIUM,
                SakuraMachineMode.TRADING,
                fnItem,
                Optional.empty(),
                inputs,
                Optional.empty(),
                List.of(trade.result().copy()),
                Optional.empty(),
                DEFAULT_ENERGY,
                DEFAULT_DURATION,
                null,
                null,
                null,
                null,
                null,
                recipeId);
    }

    private static SizedIngredient toSizedIngredient(ItemStack stack) {
        Ingredient ing = stack.isComponentsPatchEmpty()
                ? Ingredient.of(stack.getItem())
                : DataComponentIngredient.of(false, stack.copyWithCount(1));
        return new SizedIngredient(ing, Math.max(1, stack.getCount()));
    }
}
