package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Whitelist-driven Ore Dictionary / Tag unification registry for the Sakura Harmonizer
 * ({@link SakuraMachineType#SAKURA_HARMONIZER}).
 *
 * <p>Anti-exploit Tag rules:
 * <ul>
 *   <li>Only tags in standard unification namespaces ({@code c}, {@code forge}) are considered.</li>
 *   <li>Only hierarchical material-specific tags of the form {@code namespace:category/material}
 *       (e.g. {@code c:ingots/silver}, {@code c:dusts/copper}, {@code c:raw_materials/tin},
 *       {@code c:storage_blocks/lead}, {@code c:plates/steel}) are permitted.</li>
 *   <li>Broad parent or generic tags without a material sub-path (e.g. {@code c:ingots},
 *       {@code c:ores}, {@code c:dusts}, {@code c:gems}, {@code c:nuggets}, {@code c:plates},
 *       {@code c:gears}, {@code c:rods}, {@code c:wires}, {@code c:storage_blocks},
 *       {@code c:raw_materials}, {@code minecraft:planks}, {@code minecraft:logs}) and broad
 *       non-material categories (e.g. {@code c:ores_in_ground/*}, {@code c:ore_rates/*},
 *       {@code c:dyed/*}, {@code c:foods/*}, {@code c:tools/*}, {@code c:armors/*}) are
 *       strictly forbidden.</li>
 *   <li>Broad wildcard material segments (e.g. {@code all}, {@code all_metal}, {@code metal},
 *       {@code alloy}) are also rejected.</li>
 * </ul>
 */
public final class SakuraHarmonizerRegistry {

    public static final double ENERGY_PER_ITEM = 100.0;
    public static final int DEFAULT_DURATION = 20;

    private static final Set<String> ALLOWED_NAMESPACES = Set.of("c", "forge");

    private static final Set<String> ALLOWED_CATEGORIES = Set.of(
            "ingots",
            "nuggets",
            "dusts",
            "small_dusts",
            "tiny_dusts",
            "dirty_dusts",
            "ores",
            "raw_materials",
            "raw_blocks",
            "storage_blocks",
            "gems",
            "plates",
            "gears",
            "rods",
            "wires",
            "sheets",
            "crystals",
            "shards",
            "clumps",
            "crushed_raw_materials",
            "pellets",
            "bolts",
            "screws",
            "rings",
            "springs",
            "rotors",
            "foils",
            "fine_wires",
            "rounds",
            "casings",
            "crops",
            "seeds",
            "dyes"
    );

    private static final Set<String> DENIED_MATERIAL_SEGMENTS = Set.of(
            "all",
            "all_metal",
            "metal",
            "metals",
            "alloy",
            "alloys",
            "misc",
            "generic",
            "common",
            "any",
            "other",
            "vanilla",
            "modded",
            "basic",
            "advanced",
            "elite",
            "ultimate",
            "stone",
            "deepslate",
            "netherrack",
            "end_stone",
            "colorless",
            "cheap"
    );

    private static final Map<Item, Set<TagKey<Item>>> VALID_TAG_CACHE = new ConcurrentHashMap<>();

    private SakuraHarmonizerRegistry() {
    }

    public static void invalidateCache() {
        VALID_TAG_CACHE.clear();
    }

    /**
     * Returns {@code true} if and only if {@code tag} is a strict, material-specific unification tag
     * of the form {@code (c|forge):<allowed_category>/<specific_material>}.
     */
    public static boolean isValidHarmonizerTag(TagKey<Item> tag) {
        if (tag == null) {
            return false;
        }
        ResourceLocation id = tag.location();
        if (!ALLOWED_NAMESPACES.contains(id.getNamespace())) {
            return false;
        }
        String path = id.getPath();
        int slash = path.indexOf('/');
        if (slash <= 0 || slash >= path.length() - 1) {
            return false;
        }
        String category = path.substring(0, slash);
        if (!ALLOWED_CATEGORIES.contains(category)) {
            return false;
        }
        String remainder = path.substring(slash + 1);
        if (remainder.isEmpty() || remainder.endsWith("/")) {
            return false;
        }
        String[] segments = remainder.split("/");
        for (String seg : segments) {
            if (seg.isEmpty() || DENIED_MATERIAL_SEGMENTS.contains(seg)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns all valid material-specific unification tags attached to {@code item}.
     */
    public static Set<TagKey<Item>> getValidTags(Item item) {
        if (item == null || item == Items.AIR) {
            return Set.of();
        }
        return VALID_TAG_CACHE.computeIfAbsent(item, it -> {
            Set<TagKey<Item>> valid = new HashSet<>();
            BuiltInRegistries.ITEM.wrapAsHolder(it).tags().forEach(tag -> {
                if (isValidHarmonizerTag(tag)) {
                    valid.add(tag);
                }
            });
            return valid.isEmpty() ? Set.of() : Set.copyOf(valid);
        });
    }

    /**
     * Resolves the 1:1 whitelist conversion target for {@code input}.
     * Iterates the 16-slot whitelist in order (0 -> 15).
     * <ul>
     *   <li>Returns {@link ItemStack#EMPTY} if {@code input} is empty, a placeholder, damaged,
     *       enchanted, has no valid material tags, or has no matching whitelist target.</li>
     *   <li>Returns {@link ItemStack#EMPTY} if {@code input} is already the matched whitelist item
     *       (prevents redundant conversion and feedback loops).</li>
     * </ul>
     */
    public static ItemStack findTargetForInput(ItemStack input, ItemStackHandler whitelistItems) {
        if (input == null || input.isEmpty() || ModItems.isPlaceholder(input)
                || input.isDamaged() || input.isEnchanted()) {
            return ItemStack.EMPTY;
        }
        Set<TagKey<Item>> inputTags = getValidTags(input.getItem());
        if (inputTags.isEmpty()) {
            return ItemStack.EMPTY;
        }
        int slots = whitelistItems.getSlots();
        for (int w = 0; w < slots; w++) {
            ItemStack target = whitelistItems.getStackInSlot(w);
            if (target.isEmpty() || ModItems.isPlaceholder(target)) {
                continue;
            }
            if (input.is(target.getItem())) {
                return ItemStack.EMPTY;
            }
            Set<TagKey<Item>> targetTags = getValidTags(target.getItem());
            if (targetTags.isEmpty()) {
                continue;
            }
            if (sharesAnyTag(inputTags, targetTags)) {
                return new ItemStack(target.getItem(), 1);
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean sharesAnyTag(Set<TagKey<Item>> a, Set<TagKey<Item>> b) {
        Set<TagKey<Item>> smaller = a.size() <= b.size() ? a : b;
        Set<TagKey<Item>> larger = a.size() <= b.size() ? b : a;
        for (TagKey<Item> tag : smaller) {
            if (larger.contains(tag)) {
                return true;
            }
        }
        return false;
    }
}
