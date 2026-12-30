package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Resolves reversible crafting compression chains (e.g. {@code iron_nugget} 1 ↔ {@code iron_ingot} 9 ↔ {@code iron_block} 81,
 * {@code glowstone_dust} 1 ↔ {@code glowstone} 4) for the <b>Mnemosyne Bulk Storage Unit</b>'s
 * Compression View ({@code bulkCompressedView}).
 */
public final class BulkCompressionChain {

    public record Variant(AEItemKey key, BigInteger factor) {
    }

    private static final Map<RecipeManager, Map<Item, BulkCompressionChain>> CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    private final List<Variant> variants; // Ordered from smallest (factor = 1) to largest
    private final Map<AEItemKey, BigInteger> factorByKey;

    private BulkCompressionChain(List<Variant> variants) {
        this.variants = List.copyOf(variants);
        Map<AEItemKey, BigInteger> map = new LinkedHashMap<>();
        for (Variant v : variants) {
            map.put(v.key(), v.factor());
        }
        this.factorByKey = Collections.unmodifiableMap(map);
    }

    public List<Variant> getVariants() {
        return variants;
    }

    public boolean contains(AEKey key) {
        return key instanceof AEItemKey ik && factorByKey.containsKey(ik);
    }

    @Nullable
    public BigInteger getFactor(AEKey key) {
        return key instanceof AEItemKey ik ? factorByKey.get(ik) : null;
    }

    public BigInteger getBaseUnitFactor(AEKey lockedKey) {
        BigInteger f = getFactor(lockedKey);
        return f != null ? f : BigInteger.ONE;
    }

    public boolean isMultiTier() {
        return variants.size() > 1;
    }

    /**
     * Resolves (and caches) the full reversible compression chain containing {@code seed}.
     */
    public static BulkCompressionChain resolve(@Nullable Level level, AEItemKey seed) {
        if (level == null || seed == null) {
            return single(seed);
        }
        RecipeManager rm = level.getRecipeManager();
        Map<Item, BulkCompressionChain> perRm = CACHE.computeIfAbsent(rm, k -> new HashMap<>());
        synchronized (perRm) {
            BulkCompressionChain existing = perRm.get(seed.getItem());
            if (existing != null) {
                return existing;
            }
        }
        BulkCompressionChain built = buildChain(level, seed);
        synchronized (perRm) {
            for (Variant v : built.variants) {
                perRm.put(v.key().getItem(), built);
            }
        }
        return built;
    }

    public static void invalidateCache() {
        CACHE.clear();
    }

    private static BulkCompressionChain single(AEItemKey seed) {
        return new BulkCompressionChain(List.of(new Variant(seed, BigInteger.ONE)));
    }

    private static BulkCompressionChain buildChain(Level level, AEItemKey seed) {
        if (!seed.toStack().getComponentsPatch().isEmpty()) {
            // Only compress/decompress plain vanilla-component items to avoid NBT loss
            return single(seed);
        }
        List<Item> lower = new ArrayList<>();
        List<Integer> lowerFactors = new ArrayList<>();
        Set<Item> visited = new HashSet<>();
        visited.add(seed.getItem());

        // Walk downward (decompress: 1 X -> 9 Y or 4 Y, verified reversible via 3x3 / 2x2)
        Item cursor = seed.getItem();
        for (int depth = 0; depth < 4; depth++) {
            Step down = findDecompressStep(level, cursor);
            if (down == null || !visited.add(down.target)) {
                break;
            }
            lower.add(down.target);
            lowerFactors.add(down.factor);
            cursor = down.target;
        }

        // Walk upward (compress: 9 X -> 1 Y or 4 X -> 1 Y, verified reversible via 1 Y -> 9 X / 4 X)
        List<Item> upper = new ArrayList<>();
        List<Integer> upperFactors = new ArrayList<>();
        cursor = seed.getItem();
        for (int depth = 0; depth < 4; depth++) {
            Step up = findCompressStep(level, cursor);
            if (up == null || !visited.add(up.target)) {
                break;
            }
            upper.add(up.target);
            upperFactors.add(up.factor);
            cursor = up.target;
        }

        // Assemble ordered from smallest -> largest with exact BigInteger factors (smallest = 1)
        List<Item> orderedItems = new ArrayList<>();
        List<Integer> stepUpFactors = new ArrayList<>(); // factor from item[i] -> item[i+1]
        for (int i = lower.size() - 1; i >= 0; i--) {
            orderedItems.add(lower.get(i));
            stepUpFactors.add(lowerFactors.get(i));
        }
        orderedItems.add(seed.getItem());
        for (int i = 0; i < upper.size(); i++) {
            stepUpFactors.add(upperFactors.get(i));
            orderedItems.add(upper.get(i));
        }

        List<Variant> variants = new ArrayList<>(orderedItems.size());
        BigInteger factor = BigInteger.ONE;
        for (int i = 0; i < orderedItems.size(); i++) {
            if (i > 0) {
                factor = factor.multiply(BigInteger.valueOf(stepUpFactors.get(i - 1)));
            }
            AEItemKey key = AEItemKey.of(orderedItems.get(i));
            if (key != null) {
                variants.add(new Variant(key, factor));
            }
        }
        return variants.isEmpty() ? single(seed) : new BulkCompressionChain(variants);
    }

    private record Step(Item target, int factor) {
    }

    @Nullable
    private static Step findCompressStep(Level level, Item input) {
        // Try 3x3 (9) first, then 2x2 (4)
        for (int grid : new int[]{3, 2}) {
            int count = grid * grid;
            ItemStack output = simulateSquareCraft(level, input, grid);
            if (output.isEmpty() || output.getCount() != 1 || output.getItem() == input
                    || !output.getComponentsPatch().isEmpty()) {
                continue;
            }
            // Verify strictly reversible: 1 output -> `count` input
            ItemStack reversed = simulateSingleCraft(level, output.getItem());
            if (!reversed.isEmpty() && reversed.getItem() == input && reversed.getCount() == count
                    && reversed.getComponentsPatch().isEmpty()) {
                return new Step(output.getItem(), count);
            }
        }
        return null;
    }

    @Nullable
    private static Step findDecompressStep(Level level, Item input) {
        ItemStack output = simulateSingleCraft(level, input);
        if (output.isEmpty() || output.getItem() == input || !output.getComponentsPatch().isEmpty()) {
            return null;
        }
        int cnt = output.getCount();
        if (cnt != 9 && cnt != 4) {
            return null;
        }
        int grid = cnt == 9 ? 3 : 2;
        // Verify strictly reversible: grid x grid output -> 1 input
        ItemStack reversed = simulateSquareCraft(level, output.getItem(), grid);
        if (!reversed.isEmpty() && reversed.getItem() == input && reversed.getCount() == 1
                && reversed.getComponentsPatch().isEmpty()) {
            return new Step(output.getItem(), cnt);
        }
        return null;
    }

    private static ItemStack simulateSquareCraft(Level level, Item item, int size) {
        List<ItemStack> items = new ArrayList<>(size * size);
        for (int i = 0; i < size * size; i++) {
            items.add(new ItemStack(item, 1));
        }
        CraftingInput input = CraftingInput.of(size, size, items);
        return assemble(level, input);
    }

    private static ItemStack simulateSingleCraft(Level level, Item item) {
        CraftingInput input = CraftingInput.of(1, 1, List.of(new ItemStack(item, 1)));
        return assemble(level, input);
    }

    private static ItemStack assemble(Level level, CraftingInput input) {
        RegistryAccess ra = level.registryAccess();
        Optional<RecipeHolder<CraftingRecipe>> opt =
                level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level);
        if (opt.isEmpty()) {
            return ItemStack.EMPTY;
        }
        CraftingRecipe recipe = opt.get().value();
        if (recipe.isSpecial()) {
            return ItemStack.EMPTY;
        }
        // Reject recipes that leave behind container items
        for (ItemStack rem : recipe.getRemainingItems(input)) {
            if (!rem.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }
        return recipe.assemble(input, ra);
    }
}
