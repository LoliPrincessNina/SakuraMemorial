package com.sakurarina.sakuramemorial.recipe;

import com.sakurarina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CaveVinesBlock;
import net.minecraft.world.level.block.CaveVinesPlantBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CoralBlock;
import net.minecraft.world.level.block.CoralFanBlock;
import net.minecraft.world.level.block.CoralPlantBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.KelpBlock;
import net.minecraft.world.level.block.KelpPlantBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SeaPickleBlock;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.SmallDripleafBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.WaterlilyBlock;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Dynamic, tag- and block-class-driven plant cultivation registry for Sakura Germinator's
 * Planting Module ({@code sakuramemorial:planting}).
 *
 * Automatically adapts vanilla and modded:
 * - Trees / Saplings ({@code #minecraft:saplings} or {@link SaplingBlock})
 * - Crops / Seeds ({@link CropBlock}, {@link StemBlock}, {@code #c:seeds}, {@code #c:crops},
 *   and standard farmable plant blocks such as sugar cane, cactus, bamboo, kelp, mushrooms, fungi,
 *   nether wart, cocoa, sweet berries, chorus flower, glow berries)
 * - Flowers ({@code #minecraft:flowers}, {@link FlowerBlock}, {@link DoublePlantBlock})
 *
 * The ONLY special-cased plant is {@link Items#CHERRY_SAPLING}, which retains its signature
 * Sakura Memorial bonus output ({@link ModItems#SAKURA_DYE}).
 */
public final class PlantCultivationRegistry {

    private static final TagKey<Item> C_SEEDS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "seeds"));
    private static final TagKey<Item> C_CROPS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "crops"));
    private static final TagKey<Item> C_MUSHROOMS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "mushrooms"));
    private static final TagKey<Item> C_AQUATIC_PLANTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "aquatic_plants"));
    private static final TagKey<Item> C_CORALS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "corals"));
    private static final TagKey<Item> C_CORAL_BLOCKS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "coral_blocks"));

    public record PlantPlan(
            Item catalyst,
            List<ItemStack> outputs,
            int waterMb,
            double energy,
            int duration
    ) {
        public List<ItemStack> copyOutputs() {
            List<ItemStack> copy = new ArrayList<>(outputs.size());
            for (ItemStack stack : outputs) {
                copy.add(stack.copy());
            }
            return copy;
        }
    }

    private static volatile Map<Item, PlantPlan> cachedPlans = null;

    private PlantCultivationRegistry() {
    }

    public static void invalidateCache() {
        cachedPlans = null;
    }

    private static Map<Item, PlantPlan> getPlans() {
        Map<Item, PlantPlan> cached = cachedPlans;
        if (cached != null) {
            return cached;
        }
        Map<Item, PlantPlan> scanned = scanAllPlants();
        cachedPlans = scanned;
        return scanned;
    }

    @Nullable
    public static PlantPlan resolve(ItemStack catalyst) {
        if (catalyst == null || catalyst.isEmpty()) {
            return null;
        }
        return getPlans().get(catalyst.getItem());
    }

    public static boolean hasAnyCatalystProducing(List<ItemStack> claimedOutputs, int waterAvailMb) {
        return !findCatalystsProducing(claimedOutputs, waterAvailMb).isEmpty();
    }

    public static List<ItemStack> findCatalystsProducing(List<ItemStack> claimedOutputs, int waterAvailMb) {
        if (claimedOutputs == null || claimedOutputs.isEmpty()) {
            return List.of();
        }
        List<ItemStack> catalysts = new ArrayList<>();
        for (PlantPlan plan : getPlans().values()) {
            if (plan.waterMb() > 0 && waterAvailMb < plan.waterMb()) {
                continue;
            }
            List<ItemStack> outs = plan.outputs();
            boolean allCovered = true;
            for (ItemStack req : claimedOutputs) {
                if (req.isEmpty()) {
                    continue;
                }
                boolean found = false;
                for (ItemStack cand : outs) {
                    if (!cand.isEmpty() && ItemStack.isSameItemSameComponents(cand, req)) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    allCovered = false;
                    break;
                }
            }
            if (allCovered) {
                ItemStack cat = new ItemStack(plan.catalyst());
                if (!cat.isEmpty()) {
                    catalysts.add(cat);
                }
            }
        }
        return catalysts;
    }

    public static List<SakuraJeiRecipe> collectJeiRecipes() {
        Map<Item, PlantPlan> plans = getPlans();
        List<SakuraJeiRecipe> results = new ArrayList<>(plans.size());
        Ingredient moduleFn = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.PLANTING);
        for (PlantPlan plan : plans.values()) {
            results.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_GERMINATOR,
                    SakuraMachineMode.PLANT_GROWTH,
                    moduleFn,
                    Optional.of(Ingredient.of(plan.catalyst())),
                    List.of(),
                    plan.waterMb() > 0
                            ? Optional.of(SizedFluidIngredient.of(Fluids.WATER, plan.waterMb()))
                            : Optional.empty(),
                    plan.copyOutputs(),
                    Optional.empty(),
                    plan.energy(),
                    plan.duration(),
                    null,
                    null
            ));
        }
        return results;
    }

    private static Map<Item, PlantPlan> scanAllPlants() {
        Map<Item, PlantPlan> map = new LinkedHashMap<>();

        // Special-case: Cherry Sapling retains its signature Sakura Dye bonus output
        map.put(Items.CHERRY_SAPLING, new PlantPlan(
                Items.CHERRY_SAPLING,
                List.of(
                        new ItemStack(Items.CHERRY_LOG, 4),
                        new ItemStack(Items.CHERRY_LEAVES, 8),
                        new ItemStack(Items.PINK_PETALS, 4),
                        new ItemStack(ModItems.SAKURA_DYE.get(), 2)
                ),
                1000,
                2000.0,
                160
        ));

        // Special-case: Moss Block produces all vanilla Bone Meal on Moss Block products (including itself)
        map.put(Items.MOSS_BLOCK, new PlantPlan(
                Items.MOSS_BLOCK,
                List.of(
                        new ItemStack(Items.MOSS_BLOCK, 4),
                        new ItemStack(Items.MOSS_CARPET, 4),
                        new ItemStack(Items.SHORT_GRASS, 4),
                        new ItemStack(Items.TALL_GRASS, 2),
                        new ItemStack(Items.AZALEA, 2),
                        new ItemStack(Items.FLOWERING_AZALEA, 1)
                ),
                500,
                1200.0,
                100
        ));

        // Special-case: Sculk cultivates the natural Sculk block family
        map.put(Items.SCULK, new PlantPlan(
                Items.SCULK,
                List.of(
                        new ItemStack(Items.SCULK, 4),
                        new ItemStack(Items.SCULK_VEIN, 4),
                        new ItemStack(Items.SCULK_SENSOR, 2),
                        new ItemStack(Items.SCULK_CATALYST, 1),
                        new ItemStack(Items.SCULK_SHRIEKER, 1)
                ),
                1000,
                3200.0,
                160
        ));

        // Special-case: Giant Mushroom cultivation plans (vanilla & Wonderland luminous mushrooms)
        map.put(Items.BROWN_MUSHROOM, new PlantPlan(
                Items.BROWN_MUSHROOM,
                List.of(
                        new ItemStack(Items.BROWN_MUSHROOM, 4),
                        new ItemStack(Items.BROWN_MUSHROOM_BLOCK, 4),
                        new ItemStack(Items.MUSHROOM_STEM, 2)
                ),
                500,
                1600.0,
                120
        ));
        map.put(Items.RED_MUSHROOM, new PlantPlan(
                Items.RED_MUSHROOM,
                List.of(
                        new ItemStack(Items.RED_MUSHROOM, 4),
                        new ItemStack(Items.RED_MUSHROOM_BLOCK, 4),
                        new ItemStack(Items.MUSHROOM_STEM, 2)
                ),
                500,
                1600.0,
                120
        ));
        map.put(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_BLUE_MUSHROOM.asItem(), new PlantPlan(
                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_BLUE_MUSHROOM.asItem(),
                List.of(
                        new ItemStack(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_BLUE_MUSHROOM.asItem(), 4),
                        new ItemStack(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_BLUE_MUSHROOM_BLOCK.asItem(), 4),
                        new ItemStack(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_MUSHROOM_STEM.asItem(), 2),
                        new ItemStack(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_SPORE_LANTERN.asItem(), 1)
                ),
                500,
                1800.0,
                120
        ));
        map.put(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_PINK_MUSHROOM.asItem(), new PlantPlan(
                com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_PINK_MUSHROOM.asItem(),
                List.of(
                        new ItemStack(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_PINK_MUSHROOM.asItem(), 4),
                        new ItemStack(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_PINK_MUSHROOM_BLOCK.asItem(), 4),
                        new ItemStack(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_MUSHROOM_STEM.asItem(), 2),
                        new ItemStack(com.sakurarina.sakuramemorial.block.ModBlocks.WONDERLAND_SPORE_LANTERN.asItem(), 1)
                ),
                500,
                1800.0,
                120
        ));

        // Special-case: Nether fungi produce their stems, wart blocks, and Shroomlight
        map.put(Items.CRIMSON_FUNGUS, new PlantPlan(
                Items.CRIMSON_FUNGUS,
                List.of(
                        new ItemStack(Items.CRIMSON_STEM, 6),
                        new ItemStack(Items.NETHER_WART_BLOCK, 8),
                        new ItemStack(Items.SHROOMLIGHT, 1),
                        new ItemStack(Items.CRIMSON_FUNGUS, 1)
                ),
                1000,
                2000.0,
                160
        ));
        map.put(Items.WARPED_FUNGUS, new PlantPlan(
                Items.WARPED_FUNGUS,
                List.of(
                        new ItemStack(Items.WARPED_STEM, 6),
                        new ItemStack(Items.WARPED_WART_BLOCK, 8),
                        new ItemStack(Items.SHROOMLIGHT, 1),
                        new ItemStack(Items.WARPED_FUNGUS, 1)
                ),
                1000,
                2000.0,
                160
        ));

        // Special-case: Mangrove Propagule also produces Mangrove Roots
        map.put(Items.MANGROVE_PROPAGULE, new PlantPlan(
                Items.MANGROVE_PROPAGULE,
                List.of(
                        new ItemStack(Items.MANGROVE_LOG, 6),
                        new ItemStack(Items.MANGROVE_LEAVES, 8),
                        new ItemStack(Items.MANGROVE_ROOTS, 2),
                        new ItemStack(Items.MANGROVE_PROPAGULE, 1)
                ),
                1000,
                2000.0,
                160
        ));

        // Special-case: Chorus Flower cultivates both Chorus Fruit and Chorus Flower
        map.put(Items.CHORUS_FLOWER, new PlantPlan(
                Items.CHORUS_FLOWER,
                List.of(
                        new ItemStack(Items.CHORUS_FRUIT, 4),
                        new ItemStack(Items.CHORUS_FLOWER, 2)
                ),
                500,
                1200.0,
                120
        ));

        // Special-case: Wild grasses, ferns, vines, hanging flora, moss carpet, spore blossom & nether roots
        for (Item wildPlant : List.of(
                Items.SHORT_GRASS,
                Items.FERN,
                Items.DEAD_BUSH,
                Items.VINE,
                Items.WEEPING_VINES,
                Items.TWISTING_VINES,
                Items.GLOW_LICHEN,
                Items.HANGING_ROOTS,
                Items.MOSS_CARPET,
                Items.SPORE_BLOSSOM,
                Items.CRIMSON_ROOTS,
                Items.WARPED_ROOTS,
                Items.NETHER_SPROUTS
        )) {
            map.put(wildPlant, new PlantPlan(
                    wildPlant,
                    List.of(new ItemStack(wildPlant, 4)),
                    250,
                    800.0,
                    80
            ));
        }

        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR || map.containsKey(item)) {
                continue;
            }
            ItemStack probe = new ItemStack(item);
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null) {
                continue;
            }

            // 1. Trees / Saplings (vanilla & modded)
            if (isSapling(item, probe)) {
                PlantPlan plan = buildSaplingPlan(item, id);
                if (plan != null) {
                    map.put(item, plan);
                }
                continue;
            }

            // 2. Crops & Seeds (vanilla & modded)
            if (isCropOrSeed(item, probe)) {
                PlantPlan plan = buildCropPlan(item, id);
                if (plan != null) {
                    map.put(item, plan);
                }
                continue;
            }

            // 3. Flowers (vanilla & modded)
            if (isFlower(item, probe)) {
                map.put(item, new PlantPlan(
                        item,
                        List.of(new ItemStack(item, 4)),
                        250,
                        800.0,
                        80
                ));
                continue;
            }

            // 4. Aquatic plants & live corals (vanilla & modded)
            if (isAquaticPlant(item, probe, id)) {
                boolean isCoralBlock = item instanceof BlockItem bi && (bi.getBlock() instanceof CoralBlock
                        || bi.getBlock().defaultBlockState().is(BlockTags.CORAL_BLOCKS));
                map.put(item, new PlantPlan(
                        item,
                        List.of(new ItemStack(item, 4)),
                        isCoralBlock ? 1000 : 500,
                        isCoralBlock ? 1600.0 : 1000.0,
                        isCoralBlock ? 120 : 100
                ));
            }
        }

        // 4. Mystical Agriculture & Mystical Agradditions crops (seed -> 2x essence)
        com.sakurarina.sakuramemorial.compat.external.MysticalAgricultureRecipeCompat.registerCropsInto(map);

        return Collections.unmodifiableMap(map);
    }

    private static boolean isSapling(Item item, ItemStack probe) {
        if (probe.is(ItemTags.SAPLINGS)) {
            return true;
        }
        if (item instanceof BlockItem bi) {
            Block block = bi.getBlock();
            return block instanceof SaplingBlock || block instanceof FungusBlock;
        }
        return false;
    }

    private static boolean isCropOrSeed(Item item, ItemStack probe) {
        if (item instanceof BlockItem bi) {
            Block b = bi.getBlock();
            if (b instanceof CropBlock
                    || b instanceof StemBlock
                    || b instanceof SweetBerryBushBlock
                    || b instanceof NetherWartBlock
                    || b instanceof CocoaBlock
                    || b instanceof SugarCaneBlock
                    || b instanceof CactusBlock
                    || b instanceof BambooStalkBlock
                    || b instanceof BambooSaplingBlock
                    || b instanceof KelpBlock
                    || b instanceof MushroomBlock
                    || b instanceof com.sakurarina.sakuramemorial.block.WonderlandMushroomPlantBlock
                    || b instanceof ChorusFlowerBlock
                    || b instanceof CaveVinesBlock
                    || b instanceof CaveVinesPlantBlock) {
                return true;
            }
        }
        return probe.is(C_SEEDS) || probe.is(C_CROPS) || probe.is(C_MUSHROOMS);
    }

    private static boolean isFlower(Item item, ItemStack probe) {
        if (probe.is(ItemTags.FLOWERS) || probe.is(ItemTags.SMALL_FLOWERS) || probe.is(ItemTags.TALL_FLOWERS)) {
            return true;
        }
        if (item instanceof BlockItem bi) {
            Block b = bi.getBlock();
            if (b instanceof FlowerBlock || b instanceof DoublePlantBlock) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAquaticPlant(Item item, ItemStack probe, ResourceLocation id) {
        String path = id.getPath();
        boolean isDead = path.startsWith("dead_") || path.contains("_dead_");

        if (!isDead && (probe.is(C_AQUATIC_PLANTS) || probe.is(C_CORALS) || probe.is(C_CORAL_BLOCKS))) {
            return true;
        }
        if (item instanceof BlockItem bi) {
            Block b = bi.getBlock();
            // Live coral blocks, live corals & live coral fans (exclude dead variants)
            if (!isDead && (b instanceof CoralBlock
                    || b instanceof CoralPlantBlock
                    || b instanceof CoralFanBlock
                    || b instanceof BaseCoralPlantTypeBlock)) {
                return true;
            }
            // Vanilla & modded aquatic plant classes
            if (b instanceof SeagrassBlock
                    || b instanceof TallSeagrassBlock
                    || b instanceof SeaPickleBlock
                    || b instanceof WaterlilyBlock
                    || b instanceof BigDripleafBlock
                    || b instanceof SmallDripleafBlock
                    || b instanceof KelpBlock
                    || b instanceof KelpPlantBlock) {
                return true;
            }
            // Modded waterlogged / underwater plant subclasses implementing LiquidBlockContainer
            if (!isDead && b instanceof LiquidBlockContainer
                    && (b instanceof BushBlock || b instanceof GrowingPlantHeadBlock || b instanceof GrowingPlantBodyBlock)) {
                return true;
            }
            // Vanilla & modded block tags for live corals and underwater plants
            var state = b.defaultBlockState();
            if (!isDead && (state.is(BlockTags.CORAL_BLOCKS)
                    || state.is(BlockTags.CORALS)
                    || state.is(BlockTags.CORAL_PLANTS)
                    || state.is(BlockTags.UNDERWATER_BONEMEALS))) {
                return true;
            }
        }
        return false;
    }

    private static PlantPlan buildSaplingPlan(Item sapling, ResourceLocation id) {
        String ns = id.getNamespace();
        String path = id.getPath();

        // Extract wood prefix (e.g. "oak_sapling" -> "oak", "mangrove_propagule" -> "mangrove", "crimson_fungus" -> "crimson")
        String prefix = path;
        for (String suffix : List.of("_tree_sapling", "_sapling", "_propagule", "_fungus", "_shoot")) {
            if (prefix.endsWith(suffix) && prefix.length() > suffix.length()) {
                prefix = prefix.substring(0, prefix.length() - suffix.length());
                break;
            }
        }

        // Resolve log / stem
        Item log = findFirstItem(ns,
                prefix + "_log",
                prefix + "_stem",
                prefix + "_wood");
        if (log == Items.AIR && (path.contains("azalea"))) {
            log = Items.OAK_LOG;
        }

        // Resolve leaves / wart block
        Item leaves = findFirstItem(ns,
                prefix + "_leaves",
                path + "_leaves",
                prefix + "_wart_block");

        List<ItemStack> outputs = new ArrayList<>();
        if (log != Items.AIR) {
            outputs.add(new ItemStack(log, 6));
        }
        if (leaves != Items.AIR) {
            outputs.add(new ItemStack(leaves, 8));
        }
        if (outputs.isEmpty()) {
            outputs.add(new ItemStack(sapling, 4));
        } else {
            outputs.add(new ItemStack(sapling, 1));
        }

        return new PlantPlan(sapling, outputs, 1000, 2000.0, 160);
    }

    private static PlantPlan buildCropPlan(Item catalyst, ResourceLocation id) {
        String ns = id.getNamespace();
        String path = id.getPath();

        // Stem crops (e.g. pumpkin_seeds -> pumpkin, melon_seeds -> melon_slice / melon)
        if (catalyst instanceof BlockItem bi && bi.getBlock() instanceof StemBlock) {
            String base = stripSeedSuffix(path);
            Item fruit = findFirstItem(ns, base, base + "_slice", base + "_block");
            List<ItemStack> outputs = new ArrayList<>();
            if (fruit != Items.AIR && fruit != catalyst) {
                outputs.add(new ItemStack(fruit, 2));
                outputs.add(new ItemStack(catalyst, 1));
            } else {
                outputs.add(new ItemStack(catalyst, 4));
            }
            return new PlantPlan(catalyst, outputs, 500, 1200.0, 120);
        }

        // Seed -> Harvest resolution (e.g. wheat_seeds -> wheat, tomato_seeds -> tomato, iron_seeds -> iron_essence)
        String base = stripSeedSuffix(path);
        if (!base.equals(path)) {
            Item harvest = findFirstItem(ns,
                    base,
                    base + "_essence",
                    base + "_crop",
                    base + "_fruit",
                    base + "_plant");
            if (harvest != Items.AIR && harvest != catalyst) {
                return new PlantPlan(
                        catalyst,
                        List.of(new ItemStack(harvest, 4), new ItemStack(catalyst, 2)),
                        500,
                        1000.0,
                        100
                );
            }
        }

        // Direct self-propagating crop / plant (carrot, potato, sugar_cane, cactus, bamboo, mushroom, etc.)
        return new PlantPlan(
                catalyst,
                List.of(new ItemStack(catalyst, 4)),
                500,
                1000.0,
                100
        );
    }

    private static String stripSeedSuffix(String path) {
        for (String suffix : List.of("_seeds", "_seed", "_pod", "_spores", "_spore")) {
            if (path.endsWith(suffix) && path.length() > suffix.length()) {
                return path.substring(0, path.length() - suffix.length());
            }
        }
        return path;
    }

    private static Item findFirstItem(String namespace, String... paths) {
        for (String p : paths) {
            ResourceLocation loc = ResourceLocation.tryBuild(namespace, p);
            if (loc != null && BuiltInRegistries.ITEM.containsKey(loc)) {
                Item item = BuiltInRegistries.ITEM.get(loc);
                if (item != Items.AIR) {
                    return item;
                }
            }
        }
        return Items.AIR;
    }
}
