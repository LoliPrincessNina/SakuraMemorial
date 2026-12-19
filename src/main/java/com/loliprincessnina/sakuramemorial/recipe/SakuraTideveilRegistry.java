package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Fishing loot logic and JEI catalog for the Sakura Tideveil ({@link SakuraMachineType#SAKURA_TIDEVEIL}).
 *
 * - Consumes 100 mB of Water and 400 AE per cast (base duration 80 ticks).
 * - Optional unconsumed Fishing Rod in the catalyst slot:
 *   - Luck of the Sea shifts fish / junk / treasure weights and applies to LootParams luck.
 *   - Lure reduces cycle duration by 15% per level (up to 45% at Lure III).
 * - Rolls vanilla {@code gameplay/fishing/fish}, {@code gameplay/fishing/junk}, and
 *   {@code gameplay/fishing/treasure} loot tables (supporting datapacks & Global Loot Modifiers)
 *   without spawning entities.
 */
public final class SakuraTideveilRegistry {

    public static final int WATER_PER_CAST = 100;
    public static final double ENERGY_PER_CAST = 400.0;
    public static final int BASE_DURATION = 80;

    private static final String FISHING_HINT_KEY = "jei.sakuramemorial.tideveil.rod_hint";

    private SakuraTideveilRegistry() {
    }

    public static boolean isValidFishingRod(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getItem() instanceof FishingRodItem || stack.is(Tags.Items.TOOLS_FISHING_ROD);
    }

    public static boolean isWaterFluid(FluidStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return stack.getFluid().isSame(Fluids.WATER) || stack.is(FluidTags.WATER);
    }

    public static Optional<MachineDynamicMatch> matchFishing(
            Level level,
            BlockPos pos,
            ItemStackHandler catalystItems,
            FluidTank inputFluidTank,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!(level instanceof ServerLevel serverLevel) || inputFluidTank == null) {
            return Optional.empty();
        }
        FluidStack inFluid = inputFluidTank.getFluid();
        if (!isWaterFluid(inFluid) || inFluid.getAmount() < WATER_PER_CAST) {
            return Optional.empty();
        }
        int availableOps = Math.min(Math.max(1, maxParallel), inFluid.getAmount() / WATER_PER_CAST);
        if (availableOps <= 0) {
            return Optional.empty();
        }
        // Require at least one available output slot (or ME Network output via AE Output Card)
        if (!sink.canFit(List.of(new ItemStack(Items.FISHING_ROD, 1)), Optional.empty())) {
            return Optional.empty();
        }

        ItemStack rodStack = ItemStack.EMPTY;
        if (catalystItems != null && catalystItems.getSlots() > 0) {
            ItemStack candidate = catalystItems.getStackInSlot(0);
            if (isValidFishingRod(candidate)) {
                rodStack = candidate.copy();
            }
        }

        int luckLevel = 0;
        int lureLevel = 0;
        if (!rodStack.isEmpty()) {
            HolderLookup.RegistryLookup<Enchantment> enchLookup =
                    serverLevel.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            Optional<Holder.Reference<Enchantment>> luckHolder = enchLookup.get(Enchantments.LUCK_OF_THE_SEA);
            if (luckHolder.isPresent()) {
                luckLevel = rodStack.getEnchantmentLevel(luckHolder.get());
            }
            Optional<Holder.Reference<Enchantment>> lureHolder = enchLookup.get(Enchantments.LURE);
            if (lureHolder.isPresent()) {
                lureLevel = rodStack.getEnchantmentLevel(lureHolder.get());
            }
        }

        int duration = Math.max(20, (int) Math.round(BASE_DURATION * (1.0 - 0.15 * Math.min(3, lureLevel))));
        final int ops = availableOps;
        final int finalLuck = luckLevel;
        final ItemStack toolForLoot = rodStack.isEmpty() ? new ItemStack(Items.FISHING_ROD) : rodStack;

        return Optional.of(new MachineDynamicMatch(
                ENERGY_PER_CAST * ops,
                duration,
                ops,
                () -> {
                    FluidStack drained = inputFluidTank.drain(WATER_PER_CAST * ops, IFluidHandler.FluidAction.EXECUTE);
                    int actualOps = drained.getAmount() / WATER_PER_CAST;
                    if (actualOps <= 0) {
                        return;
                    }
                    List<ItemStack> drops = rollFishingLoot(serverLevel, pos, toolForLoot, finalLuck, actualOps);
                    if (!drops.isEmpty()) {
                        sink.deliver(drops, Optional.empty());
                    }
                }
        ));
    }

    /**
     * Rolls the authentic fishing loot tables (fish / junk / treasure) using vanilla's exact
     * Luck of the Sea weight formulas without spawning any FishingHook entity.
     */
    public static List<ItemStack> rollFishingLoot(
            ServerLevel level,
            BlockPos pos,
            ItemStack rodTool,
            int luckLevel,
            int rolls
    ) {
        MinecraftServer server = level.getServer();
        LootTable fishTable = server.reloadableRegistries().getLootTable(BuiltInLootTables.FISHING_FISH);
        LootTable junkTable = server.reloadableRegistries().getLootTable(BuiltInLootTables.FISHING_JUNK);
        LootTable treasureTable = server.reloadableRegistries().getLootTable(BuiltInLootTables.FISHING_TREASURE);

        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, rodTool)
                .withLuck((float) luckLevel)
                .create(LootContextParamSets.FISHING);

        int fishWeight = Math.max(0, 85 - luckLevel);
        int junkWeight = Math.max(0, 10 - 2 * luckLevel);
        int treasureWeight = Math.max(0, 5 + 2 * luckLevel);
        int totalWeight = fishWeight + junkWeight + treasureWeight;
        if (totalWeight <= 0) {
            fishWeight = 85;
            junkWeight = 10;
            treasureWeight = 5;
            totalWeight = 100;
        }

        RandomSource random = level.getRandom();
        List<ItemStack> merged = new ArrayList<>();
        for (int i = 0; i < rolls; i++) {
            int pick = random.nextInt(totalWeight);
            LootTable selected;
            if (pick < fishWeight) {
                selected = fishTable;
            } else if (pick < fishWeight + junkWeight) {
                selected = junkTable;
            } else {
                selected = treasureTable;
            }
            List<ItemStack> items = selected.getRandomItems(params);
            for (ItemStack drop : items) {
                if (!drop.isEmpty()) {
                    mergeStack(merged, drop);
                }
            }
        }
        // Productive Bees bee_fishing support: roll configured fishing bee spawn eggs
        for (ItemStack beeDrop : com.loliprincessnina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat
                .rollBeeFishingLoot(level, luckLevel, rolls)) {
            mergeStack(merged, beeDrop);
        }
        return merged;
    }

    private static void mergeStack(List<ItemStack> list, ItemStack incoming) {
        if (incoming.isEmpty()) {
            return;
        }
        int remaining = incoming.getCount();
        int maxStack = incoming.getMaxStackSize();
        if (maxStack > 1) {
            for (ItemStack existing : list) {
                if (existing.getCount() < maxStack && ItemStack.isSameItemSameComponents(existing, incoming)) {
                    int add = Math.min(remaining, maxStack - existing.getCount());
                    existing.grow(add);
                    remaining -= add;
                    if (remaining <= 0) {
                        return;
                    }
                }
            }
        }
        while (remaining > 0) {
            int piece = Math.min(remaining, maxStack);
            list.add(incoming.copyWithCount(piece));
            remaining -= piece;
        }
    }

    /**
     * Collects one JEI recipe per possible fishing loot output (fish, junk, treasure, plus any
     * modded/datapack entries discovered from the live server's fishing loot tables).
     */
    public static List<SakuraJeiRecipe> collectJeiRecipes() {
        return collectJeiRecipes(null);
    }

    public static List<SakuraJeiRecipe> collectJeiRecipes(@org.jetbrains.annotations.Nullable Level level) {
        Map<String, LootDisplayEntry> entries = new LinkedHashMap<>();

        // 1. Try inspecting live server loot tables (singleplayer / integrated server) to include datapack & modded entries
        boolean inspectedLive = tryInspectLiveLootTables(entries);

        // 2. Fallback / supplement with exact vanilla 1.21.1 fishing loot catalog (multiplayer client or missing entries)
        if (!inspectedLive || entries.isEmpty()) {
            populateVanillaCatalog(entries);
        }

        // 3. Productive Bees bee_fishing recipes -> direct Bee Spawn Egg drops in Tideveil
        if (level != null) {
            for (var beeEntry : com.loliprincessnina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat
                    .collectBeeFishingEntries(level)) {
                addEntry(entries, "pb_bee_fishing_" + beeEntry.recipeId().getPath(), beeEntry.spawnEgg(), beeEntry.chance());
            }
        }

        List<SakuraJeiRecipe> recipes = new ArrayList<>(entries.size());
        Ingredient rodCatalyst = Ingredient.of(Items.FISHING_ROD);
        SizedFluidIngredient waterInput = SizedFluidIngredient.of(Fluids.WATER, WATER_PER_CAST);

        int idx = 0;
        for (LootDisplayEntry entry : entries.values()) {
            ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(entry.stack().getItem());
            String pathSuffix = itemKey != null
                    ? itemKey.getNamespace() + "_" + itemKey.getPath()
                    : "entry_" + idx;
            ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID,
                    "tideveil/" + pathSuffix + "_" + idx
            );
            idx++;
            recipes.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_TIDEVEIL,
                    SakuraMachineMode.FISHING,
                    Ingredient.EMPTY,
                    Optional.of(rodCatalyst),
                    List.of(),
                    Optional.of(waterInput),
                    List.of(entry.stack().copy()),
                    Optional.empty(),
                    ENERGY_PER_CAST,
                    BASE_DURATION,
                    null,
                    null,
                    FISHING_HINT_KEY,
                    null,
                    List.of(entry.chance()),
                    recipeId
            ));
        }
        return recipes;
    }

    private record LootDisplayEntry(ItemStack stack, float chance) {
    }

    private static void populateVanillaCatalog(Map<String, LootDisplayEntry> out) {
        // Fish (85% category, total weight 100)
        addEntry(out, "fish_cod", new ItemStack(Items.COD, 1), 0.85F * (60.0F / 100.0F));
        addEntry(out, "fish_salmon", new ItemStack(Items.SALMON, 1), 0.85F * (25.0F / 100.0F));
        addEntry(out, "fish_pufferfish", new ItemStack(Items.PUFFERFISH, 1), 0.85F * (13.0F / 100.0F));
        addEntry(out, "fish_tropical_fish", new ItemStack(Items.TROPICAL_FISH, 1), 0.85F * (2.0F / 100.0F));

        // Junk (10% category, total weight 100 outside jungle)
        addEntry(out, "junk_lily_pad", new ItemStack(Items.LILY_PAD, 1), 0.10F * (17.0F / 100.0F));
        addEntry(out, "junk_leather_boots", new ItemStack(Items.LEATHER_BOOTS, 1), 0.10F * (10.0F / 100.0F));
        addEntry(out, "junk_leather", new ItemStack(Items.LEATHER, 1), 0.10F * (10.0F / 100.0F));
        addEntry(out, "junk_bone", new ItemStack(Items.BONE, 1), 0.10F * (10.0F / 100.0F));
        addEntry(out, "junk_water_bottle", PotionContents.createItemStack(Items.POTION, Potions.WATER), 0.10F * (10.0F / 100.0F));
        addEntry(out, "junk_bowl", new ItemStack(Items.BOWL, 1), 0.10F * (10.0F / 100.0F));
        addEntry(out, "junk_tripwire_hook", new ItemStack(Items.TRIPWIRE_HOOK, 1), 0.10F * (10.0F / 100.0F));
        addEntry(out, "junk_rotten_flesh", new ItemStack(Items.ROTTEN_FLESH, 1), 0.10F * (10.0F / 100.0F));
        addEntry(out, "junk_string", new ItemStack(Items.STRING, 1), 0.10F * (5.0F / 100.0F));
        addEntry(out, "junk_stick", new ItemStack(Items.STICK, 1), 0.10F * (5.0F / 100.0F));
        addEntry(out, "junk_fishing_rod", new ItemStack(Items.FISHING_ROD, 1), 0.10F * (2.0F / 100.0F));
        addEntry(out, "junk_ink_sac", new ItemStack(Items.INK_SAC, 10), 0.10F * (1.0F / 100.0F));
        addEntry(out, "junk_bamboo", new ItemStack(Items.BAMBOO, 1), 0.10F * (10.0F / 110.0F));

        // Treasure (5% category, total weight 6)
        addEntry(out, "treasure_bow", new ItemStack(Items.BOW, 1), 0.05F * (1.0F / 6.0F));
        addEntry(out, "treasure_enchanted_book", new ItemStack(Items.ENCHANTED_BOOK, 1), 0.05F * (1.0F / 6.0F));
        addEntry(out, "treasure_fishing_rod", new ItemStack(Items.FISHING_ROD, 1), 0.05F * (1.0F / 6.0F));
        addEntry(out, "treasure_name_tag", new ItemStack(Items.NAME_TAG, 1), 0.05F * (1.0F / 6.0F));
        addEntry(out, "treasure_nautilus_shell", new ItemStack(Items.NAUTILUS_SHELL, 1), 0.05F * (1.0F / 6.0F));
        addEntry(out, "treasure_saddle", new ItemStack(Items.SADDLE, 1), 0.05F * (1.0F / 6.0F));
    }

    private static void addEntry(Map<String, LootDisplayEntry> out, String key, ItemStack stack, float chance) {
        if (!stack.isEmpty() && chance > 0.0F) {
            out.put(key, new LootDisplayEntry(stack, chance));
        }
    }

    private static boolean tryInspectLiveLootTables(Map<String, LootDisplayEntry> out) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return false;
        }
        try {
            inspectSubTable(server, BuiltInLootTables.FISHING_FISH, 0.85F, "fish", out);
            inspectSubTable(server, BuiltInLootTables.FISHING_JUNK, 0.10F, "junk", out);
            inspectSubTable(server, BuiltInLootTables.FISHING_TREASURE, 0.05F, "treasure", out);
            return !out.isEmpty();
        } catch (Throwable ignored) {
            out.clear();
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static void inspectSubTable(
            MinecraftServer server,
            ResourceKey<LootTable> tableKey,
            float categoryChance,
            String prefix,
            Map<String, LootDisplayEntry> out
    ) throws Exception {
        LootTable table = server.reloadableRegistries().getLootTable(tableKey);
        Field poolsField = findField(LootTable.class, "pools");
        if (poolsField == null) {
            return;
        }
        List<LootPool> pools = (List<LootPool>) poolsField.get(table);
        if (pools == null) {
            return;
        }
        Field entriesField = findField(LootPool.class, "entries");
        Field weightField = findField(LootPoolSingletonContainer.class, "weight");
        Field itemField = findField(LootItem.class, "item");
        if (entriesField == null || weightField == null || itemField == null) {
            return;
        }

        for (LootPool pool : pools) {
            List<LootPoolEntryContainer> containers = (List<LootPoolEntryContainer>) entriesField.get(pool);
            if (containers == null || containers.isEmpty()) {
                continue;
            }
            int totalWeight = 0;
            for (LootPoolEntryContainer c : containers) {
                if (c instanceof LootPoolSingletonContainer singleton) {
                    totalWeight += Math.max(1, weightField.getInt(singleton));
                }
            }
            if (totalWeight <= 0) {
                continue;
            }
            int idx = 0;
            for (LootPoolEntryContainer c : containers) {
                if (c instanceof LootItem lootItem) {
                    int w = Math.max(1, weightField.getInt(lootItem));
                    float chance = categoryChance * ((float) w / (float) totalWeight);
                    Object itemObj = itemField.get(lootItem);
                    Item item = null;
                    if (itemObj instanceof Holder<?> holder && holder.value() instanceof Item hItem) {
                        item = hItem;
                    } else if (itemObj instanceof Item directItem) {
                        item = directItem;
                    }
                    if (item != null && item != Items.AIR) {
                        ItemStack stack;
                        if (item == Items.POTION) {
                            stack = PotionContents.createItemStack(Items.POTION, Potions.WATER);
                        } else if (item == Items.INK_SAC && "junk".equals(prefix)) {
                            stack = new ItemStack(Items.INK_SAC, 10);
                        } else {
                            stack = new ItemStack(item, 1);
                        }
                        ResourceLocation rl = BuiltInRegistries.ITEM.getKey(item);
                        String key = prefix + "_" + (rl != null ? rl.toString() : idx);
                        addEntry(out, key, stack, chance);
                    }
                    idx++;
                } else if (c instanceof NestedLootTable nested) {
                    int w = Math.max(1, weightField.getInt(nested));
                    float nestedChance = categoryChance * ((float) w / (float) totalWeight);
                    Field contentsField = findField(NestedLootTable.class, "contents");
                    if (contentsField != null) {
                        Object contents = contentsField.get(nested);
                        if (contents instanceof com.mojang.datafixers.util.Either<?, ?> either) {
                            either.left().ifPresent(k -> {
                                if (k instanceof ResourceKey<?> rk) {
                                    try {
                                        inspectSubTable(server, (ResourceKey<LootTable>) rk, nestedChance, prefix + "_nested", out);
                                    } catch (Exception ignored) {
                                    }
                                }
                            });
                        }
                    }
                }
            }
        }
    }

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
}
