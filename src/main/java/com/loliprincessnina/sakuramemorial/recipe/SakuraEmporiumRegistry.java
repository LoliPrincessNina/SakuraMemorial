package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Dynamic Villager &amp; Wandering Trader trade registry for the Sakura Emporium
 * ({@link SakuraMachineType#SAKURA_EMPORIUM}).
 *
 * - Top-left Function Slot accepts:
 *   - Any Villager workstation block (dynamically discovered by iterating all registered
 *     {@link VillagerProfession}s and their matching {@link PoiType} block states, automatically
 *     supporting all vanilla and modded professions).
 *   - Blank Module ({@code sakuramemorial:blank_module}) -> Wandering Trader mode.
 *   - Empty Function Slot -> machine remains idle (trading disabled).
 * - Reads levels 1~5 (and any extra levels) from {@link VillagerTrades#TRADES} (which already
 *   includes all {@code VillagerTradesEvent} injections) and {@link VillagerTrades#WANDERING_TRADER_TRADES}
 *   (which includes all {@code WandererTradesEvent} injections).
 * - Preserves full {@code DataComponents} on both inputs (cost A + cost B) and outputs.
 */
public final class SakuraEmporiumRegistry {

    public static final double DEFAULT_ENERGY = 16_000.0;
    public static final int DEFAULT_DURATION = 200;

    public record TradeEntry(
            ItemStack costA,
            ItemStack costB,
            ItemStack result,
            int tier
    ) {
        public boolean hasCostB() {
            return !costB.isEmpty();
        }
    }

    private static volatile Map<Item, VillagerProfession> cachedWorkstationToProfession = null;
    private static volatile Map<VillagerProfession, List<Item>> cachedProfessionToWorkstations = null;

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

    /**
     * Resolves the best {@link Level} for evaluating {@link VillagerTrades.ItemListing}s.
     * Prefers the live ServerLevel (in singleplayer / server) so ServerLevel-dependent listings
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
     * Collects all trades for a specific {@link VillagerProfession} (or Wandering Trader when
     * {@code profession == null}), sorted with 2-input (A+B) trades before 1-input trades so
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

        List<TradeEntry> entries = new ArrayList<>();
        Set<String> seenKeys = new LinkedHashSet<>();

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
                RandomSource rng = RandomSource.create(baseSeed ^ ((long) tier * 0x9E3779B97F4A7C15L) ^ ((long) idx * 0xBF58476D1CE4E5B9L));
                MerchantOffer offer = null;
                try {
                    offer = listing.getOffer(dummyTrader, rng);
                } catch (Throwable ignored) {
                }
                if (offer == null) {
                    continue;
                }
                ItemStack costA = offer.getBaseCostA();
                if (costA.isEmpty()) {
                    costA = offer.getCostA();
                }
                ItemStack costB = offer.getCostB();
                ItemStack result = offer.getResult();
                if (costA.isEmpty() || result.isEmpty()) {
                    continue;
                }

                String key = buildDedupKey(costA, costB, result);
                if (seenKeys.add(key)) {
                    entries.add(new TradeEntry(costA.copy(), costB.isEmpty() ? ItemStack.EMPTY : costB.copy(), result.copy(), tier));
                }
            }
        }

        // Prioritize dual-input (A+B) trades before single-input trades
        entries.sort((a, b) -> Boolean.compare(b.hasCostB(), a.hasCostB()));
        return entries;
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
     * - When the trade cost carries custom {@code DataComponents}, requires exact component match.
     * - When the trade cost has no custom component patch, matches any stack of the same item.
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
     * Allocates per-slot input consumption counts across all input slots for {@code batch}
     * executions of a trade's costA (+ optional costB).
     * Supports costs split across multiple slots as well as multiple unstackable inputs.
     * Returns an array of total consumed counts per slot, or {@code null} if inputs are insufficient.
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
            available[i] = com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(st) ? 0 : st.getCount();
        }
        int[] consumed = new int[slots];

        if (!allocateCost(inputItems, available, consumed, costA, (long) costA.getCount() * batch)) {
            return null;
        }
        if (!costB.isEmpty() && !allocateCost(inputItems, available, consumed, costB, (long) costB.getCount() * batch)) {
            return null;
        }
        return consumed;
    }

    private static boolean allocateCost(ItemStackHandler inputItems, int[] available, int[] consumed, ItemStack cost, long totalNeeded) {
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

    private static int computeMaxTradeBatch(ItemStackHandler inputItems, ItemStack costA, ItemStack costB, int maxParallel) {
        if (maxParallel <= 0) {
            return 0;
        }
        long totalA = 0L;
        long totalB = 0L;
        int slots = inputItems.getSlots();
        for (int i = 0; i < slots; i++) {
            ItemStack stack = inputItems.getStackInSlot(i);
            if (stack.isEmpty() || com.loliprincessnina.sakuramemorial.item.ModItems.isPlaceholder(stack)) {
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
            MachineDynamicMatch.OutputSink sink
    ) {
        if (fnStack == null || fnStack.isEmpty()) {
            return Optional.empty();
        }
        VillagerProfession profession = null;
        if (!isWanderingTraderMode(fnStack)) {
            profession = resolveProfession(fnStack);
            if (profession == null) {
                return Optional.empty();
            }
        }

        List<TradeEntry> trades = collectTrades(level, profession);
        if (trades.isEmpty()) {
            return Optional.empty();
        }

        for (TradeEntry trade : trades) {
            // Fast-fail if output does not match active whitelist or cannot fit even 1 batch
            if (!sink.canFit(List.of(trade.result()), Optional.empty())) {
                continue;
            }
            int maxBatch = computeMaxTradeBatch(inputItems, trade.costA(), trade.costB(), maxParallel);
            if (maxBatch <= 0) {
                continue;
            }

            int fitBatch = 1;
            if (maxBatch > 1) {
                if (sink.canFit(MachineDynamicMatch.scaleOutputs(List.of(trade.result()), maxBatch), Optional.empty())) {
                    fitBatch = maxBatch;
                } else {
                    int lo = 2;
                    int hi = maxBatch - 1;
                    while (lo <= hi) {
                        int mid = (lo + hi) >>> 1;
                        if (sink.canFit(MachineDynamicMatch.scaleOutputs(List.of(trade.result()), mid), Optional.empty())) {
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
                        sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(resultCopy), finalBatch), Optional.empty());
                    }
            ));
        }
        return Optional.empty();
    }

    /**
     * Collects JEI recipes for all Villager professions (via their workstation POI blocks) and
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
                    "emporium/wandering_trader_" + wIdx++
            );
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
                        "emporium/" + profSlug + "_" + idx++
                );
                recipes.add(toJeiRecipe(workstationFn, trade, id));
            }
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
                recipeId
        );
    }

    private static SizedIngredient toSizedIngredient(ItemStack stack) {
        Ingredient ing = stack.isComponentsPatchEmpty()
                ? Ingredient.of(stack.getItem())
                : DataComponentIngredient.of(false, stack.copyWithCount(1));
        return new SizedIngredient(ing, Math.max(1, stack.getCount()));
    }
}
