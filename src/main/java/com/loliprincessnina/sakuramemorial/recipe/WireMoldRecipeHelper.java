package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Universal wildcard Tag-driven recipe helper for the Wire Mold ({@link ModuleRecipeGroups#WIRE_MOLD}).
 * Automatically scans all {@code c:wires/<material>} item tags and pairs each with its matching
 * {@code c:ingots/<material>} (or {@code c:plates/<material>} / {@code c:gems/<material>}) tag
 * so wires from any mod (e.g. Immersive Engineering, Create Crafts &amp; Additions, etc.) can be
 * pressed in the Sakura Synthesizer without hardcoded mod dependencies.
 */
public final class WireMoldRecipeHelper {

    public static final double WIRE_ENERGY = 800.0;
    public static final int WIRE_TIME = 20;
    public static final int WIRE_OUTPUT_COUNT = 2;

    private static volatile List<WireEntry> cachedEntries = null;

    private record WireEntry(
            String material,
            Ingredient input,
            int inputCount,
            ItemStack output
    ) {
    }

    private WireMoldRecipeHelper() {
    }

    public static void invalidateTagCache() {
        cachedEntries = null;
    }

    public static Optional<MachineDynamicMatch> matchWireMold(
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        ItemStack whitelist = GlobalRecipeSortCache.getActiveWhitelistTarget();
        for (WireEntry entry : getEntries()) {
            if (whitelist != null && !whitelist.isEmpty()
                    && !GlobalRecipeSortCache.matchesWhitelistTarget(entry.output(), whitelist)) {
                continue;
            }
            int[] consumed = MachineDynamicMatch.matchIngredients(
                    inputItems, List.of(entry.input()), List.of(entry.inputCount()));
            if (consumed == null) {
                continue;
            }
            int maxBatch = MachineDynamicMatch.computeMaxBatch(inputItems, consumed, maxParallel);
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(entry.output()), b);
                if (sink.canFit(scaled, Optional.empty())) {
                    final int finalBatch = b;
                    final ItemStack outCopy = entry.output().copy();
                    return Optional.of(new MachineDynamicMatch(
                            WIRE_ENERGY,
                            WIRE_TIME,
                            finalBatch,
                            () -> {
                                MachineDynamicMatch.extractAll(inputItems, consumed, finalBatch);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(outCopy), finalBatch), Optional.empty());
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectJeiRecipes(List<SakuraJeiRecipe> existingSynthesizerRecipes) {
        Set<ResourceLocation> existingWireOutputs = new HashSet<>();
        for (SakuraJeiRecipe existing : existingSynthesizerRecipes) {
            if (isWireMoldIngredient(existing.functionItem()) && !existing.itemOutputs().isEmpty()) {
                Item out = existing.itemOutputs().getFirst().getItem();
                if (out != Items.AIR) {
                    existingWireOutputs.add(BuiltInRegistries.ITEM.getKey(out));
                }
            }
        }

        Ingredient fn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.WIRE_MOLD);
        List<SakuraJeiRecipe> results = new ArrayList<>();
        for (WireEntry entry : getEntries()) {
            ResourceLocation outId = BuiltInRegistries.ITEM.getKey(entry.output().getItem());
            if (!existingWireOutputs.add(outId)) {
                continue;
            }
            ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID,
                    "wire_mold/" + entry.material().replace('/', '_')
            );
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_SYNTHESIZER,
                    SakuraMachineMode.INSCRIBE,
                    fn,
                    Optional.empty(),
                    List.of(new SizedIngredient(entry.input(), entry.inputCount())),
                    Optional.empty(),
                    List.of(entry.output().copy()),
                    Optional.empty(),
                    WIRE_ENERGY,
                    WIRE_TIME,
                    null,
                    null
            ).withRecipeId(recipeId));
        }
        return results;
    }

    private static boolean isWireMoldIngredient(Ingredient ing) {
        if (ing == null || ing.isEmpty()) {
            return false;
        }
        for (ItemStack st : ing.getItems()) {
            if (ModuleRecipeGroups.WIRE_MOLD.equals(ModuleRecipeGroups.getRecipeGroup(st))) {
                return true;
            }
        }
        return false;
    }

    private static List<WireEntry> getEntries() {
        List<WireEntry> snapshot = cachedEntries;
        if (snapshot != null) {
            return snapshot;
        }
        List<WireEntry> built = scanWireTags();
        if (!built.isEmpty()) {
            cachedEntries = built;
        }
        return built;
    }

    private static List<WireEntry> scanWireTags() {
        Map<String, Item> materialToWire = new LinkedHashMap<>();
        List<TagKey<Item>> wireTags = new ArrayList<>();
        BuiltInRegistries.ITEM.getTagNames().forEach(tagKey -> {
            ResourceLocation loc = tagKey.location();
            if ("c".equals(loc.getNamespace()) && loc.getPath().startsWith("wires/")) {
                String mat = loc.getPath().substring("wires/".length());
                if (!mat.isEmpty() && !mat.contains("/")) {
                    wireTags.add(tagKey);
                }
            }
        });
        wireTags.sort(Comparator.comparing(t -> t.location().getPath()));

        for (TagKey<Item> wireTag : wireTags) {
            String mat = wireTag.location().getPath().substring("wires/".length());
            Item repWire = pickRepresentativeItem(wireTag);
            if (repWire != Items.AIR) {
                materialToWire.putIfAbsent(mat, repWire);
            }
        }

        List<WireEntry> entries = new ArrayList<>(materialToWire.size());
        for (Map.Entry<String, Item> e : materialToWire.entrySet()) {
            String mat = e.getKey();
            Ingredient input = resolveMaterialInput(mat);
            if (!input.isEmpty()) {
                entries.add(new WireEntry(mat, input, 1, new ItemStack(e.getValue(), WIRE_OUTPUT_COUNT)));
            }
        }
        return List.copyOf(entries);
    }

    private static Ingredient resolveMaterialInput(String material) {
        for (String prefix : List.of("ingots/", "plates/", "gems/")) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", prefix + material));
            if (hasTagMembers(tag)) {
                return Ingredient.of(tag);
            }
        }
        // Special-case alias: c:wires/aluminum <-> c:ingots/aluminium
        if ("aluminum".equals(material)) {
            TagKey<Item> alt = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/aluminium"));
            if (hasTagMembers(alt)) {
                return Ingredient.of(alt);
            }
        } else if ("aluminium".equals(material)) {
            TagKey<Item> alt = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/aluminum"));
            if (hasTagMembers(alt)) {
                return Ingredient.of(alt);
            }
        }
        return Ingredient.EMPTY;
    }

    private static boolean hasTagMembers(TagKey<Item> tag) {
        var opt = BuiltInRegistries.ITEM.getTag(tag);
        return opt.isPresent() && opt.get().size() > 0;
    }

    private static Item pickRepresentativeItem(TagKey<Item> tag) {
        var opt = BuiltInRegistries.ITEM.getTag(tag);
        if (opt.isEmpty() || opt.get().size() == 0) {
            return Items.AIR;
        }
        List<Item> candidates = new ArrayList<>();
        for (Holder<Item> h : opt.get()) {
            Item item = h.value();
            if (item != Items.AIR) {
                candidates.add(item);
            }
        }
        if (candidates.isEmpty()) {
            return Items.AIR;
        }
        // Prefer well-known canonical wire providers deterministically
        List<String> preferredNamespaces = List.of(
                "immersiveengineering", "alltheores", "createaddition", "mekanism", "minecraft"
        );
        for (String ns : preferredNamespaces) {
            for (Item item : candidates) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                if (id != null && ns.equals(id.getNamespace())) {
                    return item;
                }
            }
        }
        candidates.sort(Comparator.comparing(i -> String.valueOf(BuiltInRegistries.ITEM.getKey(i))));
        return candidates.getFirst();
    }
}
