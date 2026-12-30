package com.sakurarina.sakuramemorial.recipe;

import com.sakurarina.sakuramemorial.compat.jei.SakuraJeiRecipe;
import com.sakurarina.sakuramemorial.machine.SakuraMachineMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Unified crystal growth catalog for Sakura Germinator (both machine execution and JEI display).
 *
 * Output rules:
 * - Normal Crystal Block: ONLY Crystal Module (1x crystal) and Crystal Dust Module (1x dust).
 * - Budding Block: Crystal Module (4x crystal), Crystal Dust Module (4x dust),
 *   PLUS unlocks Cluster (1x) and Small / Medium / Large Bud (1x) modules.
 *
 * All cross-mod families and conditional dust outputs are strictly gated by {@code ModList.get().isLoaded(...)}.
 */
public final class CrystalGrowthRegistry {

    private static final List<CrystalFamily> FAMILIES = buildFamilies();

    public static List<CrystalFamily> getAllFamilies() {
        return java.util.Collections.unmodifiableList(FAMILIES);
    }

    private CrystalGrowthRegistry() {
    }

    public record CrystalFamily(
            @Nullable String requiredModId,
            List<ResourceLocation> buddingBlocks,
            @Nullable ResourceLocation crystalBlock,
            @Nullable ResourceLocation crystal,
            @Nullable ResourceLocation dust,
            @Nullable String dustRequiredModId,
            @Nullable ResourceLocation cluster,
            @Nullable ResourceLocation smallBud,
            @Nullable ResourceLocation mediumBud,
            @Nullable ResourceLocation largeBud
    ) {
        public CrystalFamily(
                @Nullable String requiredModId,
                List<ResourceLocation> buddingBlocks,
                @Nullable ResourceLocation crystalBlock,
                @Nullable ResourceLocation crystal,
                @Nullable ResourceLocation dust,
                @Nullable ResourceLocation cluster,
                @Nullable ResourceLocation smallBud,
                @Nullable ResourceLocation mediumBud,
                @Nullable ResourceLocation largeBud
        ) {
            this(requiredModId, buddingBlocks, crystalBlock, crystal, dust, null, cluster, smallBud, mediumBud, largeBud);
        }

        public boolean isLoaded() {
            return requiredModId == null || ModList.get().isLoaded(requiredModId);
        }

        public boolean isDustLoaded() {
            return dust != null && (dustRequiredModId == null || ModList.get().isLoaded(dustRequiredModId));
        }
    }

    private static List<CrystalFamily> buildFamilies() {
        List<CrystalFamily> list = new ArrayList<>();

        // 1. Vanilla Amethyst (unlocks data_energistics:amethyst_dust when data_energistics is loaded)
        list.add(new CrystalFamily(
                null,
                List.of(rl("minecraft:budding_amethyst")),
                rl("minecraft:amethyst_block"),
                rl("minecraft:amethyst_shard"),
                rl("data_energistics:amethyst_dust"),
                "data_energistics",
                rl("minecraft:amethyst_cluster"),
                rl("minecraft:small_amethyst_bud"),
                rl("minecraft:medium_amethyst_bud"),
                rl("minecraft:large_amethyst_bud")
        ));

        // 2. Vanilla Nether Quartz Block (normal crystal block; unlocks ae2cs:nether_quartz_dust when ae2cs is loaded)
        list.add(new CrystalFamily(
                null,
                List.of(),
                rl("minecraft:quartz_block"),
                rl("minecraft:quartz"),
                rl("ae2cs:nether_quartz_dust"),
                "ae2cs",
                null,
                null,
                null,
                null
        ));

        // 3. AE2 Certus Quartz (strictly Flawless Budding Quartz ONLY + normal Quartz Block)
        list.add(new CrystalFamily(
                null,
                List.of(rl("ae2:flawless_budding_quartz")),
                rl("ae2:quartz_block"),
                rl("ae2:certus_quartz_crystal"),
                rl("ae2:certus_quartz_dust"),
                rl("ae2:quartz_cluster"),
                rl("ae2:small_quartz_bud"),
                rl("ae2:medium_quartz_bud"),
                rl("ae2:large_quartz_bud")
        ));

        // 4. Sakura Memorial: Flawless Budding Sakura Crystal (4x crystal/dust + cluster & buds) + Sakura Crystal Block (1x crystal/dust)
        list.add(new CrystalFamily(
                null,
                List.of(rl("sakuramemorial:flawless_budding_sakura_crystal")),
                rl("sakuramemorial:sakura_crystal_block"),
                rl("sakuramemorial:sakura_crystal"),
                rl("sakuramemorial:sakura_crystal_dust"),
                rl("sakuramemorial:sakura_crystal_cluster"),
                rl("sakuramemorial:small_sakura_crystal_bud"),
                rl("sakuramemorial:medium_sakura_crystal_bud"),
                rl("sakuramemorial:large_sakura_crystal_bud")
        ));

        // 5. Gravity Tech (ae2_gvt)
        list.add(new CrystalFamily(
                "ae2_gvt",
                List.of(rl("ae2_gvt:black_hole")),
                rl("ae2_gvt:gravity_block"),
                rl("ae2_gvt:gravity_crystal"),
                rl("ae2_gvt:gravity_dust"),
                rl("ae2_gvt:gravity_cluster"),
                rl("ae2_gvt:small_gravity_bud"),
                rl("ae2_gvt:medium_gravity_bud"),
                rl("ae2_gvt:large_gravity_bud")
        ));
        list.add(new CrystalFamily(
                "ae2_gvt",
                List.of(rl("ae2_gvt:white_hole")),
                rl("ae2_gvt:antigravity_block"),
                rl("ae2_gvt:antigravity_crystal"),
                rl("ae2_gvt:antigravity_dust"),
                rl("ae2_gvt:antigravity_cluster"),
                rl("ae2_gvt:small_antigravity_bud"),
                rl("ae2_gvt:medium_antigravity_bud"),
                rl("ae2_gvt:large_antigravity_bud")
        ));
        list.add(new CrystalFamily(
                "ae2_gvt",
                List.of(rl("ae2_gvt:almost_flawless_budding_paradox")),
                rl("ae2_gvt:paradox_block"),
                rl("ae2_gvt:paradox_crystal"),
                rl("ae2_gvt:paradox_dust"),
                rl("ae2_gvt:paradox_cluster"),
                rl("ae2_gvt:small_paradox_bud"),
                rl("ae2_gvt:medium_paradox_bud"),
                rl("ae2_gvt:large_paradox_bud")
        ));

        // 6. Data Energistics (data_energistics)
        list.add(new CrystalFamily(
                "data_energistics",
                List.of(rl("data_energistics:budding_data_crystal_4")),
                rl("data_energistics:data_crystal_block"),
                rl("data_energistics:data_crystal"),
                rl("data_energistics:data_dust"),
                rl("data_energistics:data_crystal_cluster"),
                rl("data_energistics:small_data_crystal_bud"),
                rl("data_energistics:medium_data_crystal_bud"),
                rl("data_energistics:large_data_crystal_bud")
        ));
        list.add(new CrystalFamily(
                "data_energistics",
                List.of(rl("data_energistics:resonance_crystal_block")),
                null,
                rl("data_energistics:resonance_crystal"),
                null,
                rl("data_energistics:resonance_crystal_cluster"),
                rl("data_energistics:small_resonance_crystal_bud"),
                rl("data_energistics:medium_resonance_crystal_bud"),
                rl("data_energistics:large_resonance_crystal_bud")
        ));

        // 7. AE2 Lightning Tech (ae2lt)
        list.add(new CrystalFamily(
                "ae2lt",
                List.of(rl("ae2lt:flawless_budding_overload_crystal")),
                rl("ae2lt:overload_crystal_block"),
                rl("ae2lt:overload_crystal"),
                rl("ae2lt:overload_crystal_dust"),
                rl("ae2lt:overload_crystal_cluster"),
                rl("ae2lt:small_overload_crystal_bud"),
                rl("ae2lt:medium_overload_crystal_bud"),
                rl("ae2lt:large_overload_crystal_bud")
        ));

        // 8. AE2 Crystal Synthesis (ae2cs) - 11 budding rocks + 5 dust recipes
        Map<String, String> ae2csDusts = Map.of(
                "nether_quartz", "ae2cs:nether_quartz_dust",
                "redstone", "ae2cs:redstone_crystal_dust",
                "resonating", "ae2cs:resonating_crystal_dust",
                "quantum", "ae2cs:quantum_crystal_dust",
                "link", "ae2cs:link_crystal_dust"
        );
        List<String> ae2csTypes = List.of(
                "nether_quartz",
                "charged_certus_quartz",
                "ender_quartz",
                "energized_fluix",
                "fluix",
                "redstone",
                "resonating",
                "quantum",
                "link",
                "meteor",
                "entro"
        );
        for (String prefix : ae2csTypes) {
            ResourceLocation crystalOut;
            if ("charged_certus_quartz".equals(prefix)) {
                crystalOut = rl("ae2:charged_certus_quartz_crystal");
            } else if ("ender_quartz".equals(prefix)) {
                crystalOut = rl("ae2cs:purified_ender_quartz");
            } else {
                crystalOut = rl("ae2cs:purified_" + prefix + "_crystal");
            }
            ResourceLocation dustOut = ae2csDusts.containsKey(prefix) ? rl(ae2csDusts.get(prefix)) : null;
            list.add(new CrystalFamily(
                    "ae2cs",
                    List.of(rl("ae2cs:" + prefix + "_budding_rock")),
                    null,
                    crystalOut,
                    dustOut,
                    rl("ae2cs:" + prefix + "_crystal_cluster"),
                    rl("ae2cs:" + prefix + "_small_crystal_bud"),
                    rl("ae2cs:" + prefix + "_medium_crystal_bud"),
                    rl("ae2cs:" + prefix + "_large_crystal_bud")
            ));
        }

        // 9. Applied Generators (appgen) - Ember
        list.add(new CrystalFamily(
                "appgen",
                List.of(rl("appgen:budding_ember_flawless")),
                rl("appgen:ember_block"),
                rl("appgen:ember_crystal"),
                rl("appgen:ember_dust"),
                rl("appgen:ember_cluster"),
                rl("appgen:ember_bud_small"),
                rl("appgen:ember_bud_medium"),
                rl("appgen:ember_bud_large")
        ));

        // 10. ExtendedAE (extendedae) - Entro
        list.add(new CrystalFamily(
                "extendedae",
                List.of(rl("extendedae:entro_budding_fully")),
                rl("extendedae:entro_block"),
                rl("extendedae:entro_crystal"),
                rl("extendedae:entro_dust"),
                rl("extendedae:entro_cluster"),
                rl("extendedae:entro_cluster_small"),
                rl("extendedae:entro_cluster_medium"),
                rl("extendedae:entro_cluster_large")
        ));

        // 11. EAEP (extendedae_plus) - Lattra
        list.add(new CrystalFamily(
                "extendedae_plus",
                List.of(rl("extendedae_plus:lattra_budding_fully")),
                rl("extendedae_plus:lattra_crystal_block"),
                rl("extendedae_plus:lattra_crystal"),
                rl("extendedae_plus:lattra_dust"),
                rl("extendedae_plus:lattra_crystal_cluster"),
                rl("extendedae_plus:lattra_crystal_bud_small"),
                rl("extendedae_plus:lattra_crystal_bud_medium"),
                rl("extendedae_plus:lattra_crystal_bud_large")
        ));

        // 12. ECO (neoecoae) - Energized & Energized Fluix
        list.add(new CrystalFamily(
                "neoecoae",
                List.of(rl("neoecoae:flawless_budding_energized_crystal")),
                rl("neoecoae:energized_crystal_block"),
                rl("neoecoae:energized_crystal"),
                rl("neoecoae:energized_crystal_dust"),
                rl("neoecoae:energized_crystal_cluster"),
                rl("neoecoae:small_energized_crystal_bud"),
                rl("neoecoae:medium_energized_crystal_bud"),
                rl("neoecoae:large_energized_crystal_bud")
        ));
        list.add(new CrystalFamily(
                "neoecoae",
                List.of(),
                rl("neoecoae:energized_fluix_crystal_block"),
                rl("neoecoae:energized_fluix_crystal"),
                rl("neoecoae:energized_fluix_crystal_dust"),
                null,
                null,
                null,
                null
        ));

        // 13. ECOP (neoecoprototype) - Grette
        list.add(new CrystalFamily(
                "neoecoprototype",
                List.of(rl("neoecoprototype:flawless_budding_grette")),
                rl("neoecoprototype:grette_crystal_block"),
                rl("neoecoprototype:grette_crystal"),
                rl("neoecoprototype:grette_crystal_dust"),
                rl("neoecoprototype:grette_cluster"),
                rl("neoecoprototype:small_grette_bud"),
                rl("neoecoprototype:medium_grette_bud"),
                rl("neoecoprototype:large_grette_bud")
        ));

        // 14. Time Tech (ae2ts) - Time, Spatial, Lux
        list.add(new CrystalFamily(
                "ae2ts",
                List.of(rl("ae2ts:entropy_increased_flawless_time_crystal_mother_rock")),
                rl("ae2ts:time_crystal_block"),
                rl("ae2ts:time_crystal"),
                rl("ae2ts:time_crystal_dust"),
                rl("ae2ts:time_crystal_cluster"),
                rl("ae2ts:time_crystal_spore"),
                rl("ae2ts:time_crystal_sprout"),
                rl("ae2ts:time_crystal_plant")
        ));
        list.add(new CrystalFamily(
                "ae2ts",
                List.of(rl("ae2ts:flawless_spatial_crystal_mother_rock")),
                rl("ae2ts:spatial_crystal_block"),
                rl("ae2ts:spatial_crystal"),
                rl("ae2ts:spatial_crystal_dust"),
                rl("ae2ts:spatial_crystal_cluster"),
                rl("ae2ts:spatial_crystal_bud"),
                rl("ae2ts:spatial_crystal_seedling"),
                rl("ae2ts:spatial_crystal_plant")
        ));
        list.add(new CrystalFamily(
                "ae2ts",
                List.of(rl("ae2ts:sparkling_lux_mother_rock")),
                rl("ae2ts:lux_crystal_block"),
                rl("ae2ts:lux_crystal"),
                rl("ae2ts:lux_crystal_dust"),
                rl("ae2ts:lux_crystal_cluster"),
                rl("ae2ts:lux_crystal_bud"),
                rl("ae2ts:sunlight_collecting_lux_crystal_seedling"),
                rl("ae2ts:lustrous_lux_crystal_plant")
        ));

        // 15. Molecular Manipulator (molecularmanipulator) - Star Marrow
        list.add(new CrystalFamily(
                "molecularmanipulator",
                List.of(rl("molecularmanipulator:flawless_star_marrow_parent_rock")),
                rl("molecularmanipulator:star_marrow_crystal_block"),
                rl("molecularmanipulator:star_marrow_crystal"),
                rl("molecularmanipulator:star_marrow_crystal_dust"),
                null,
                rl("molecularmanipulator:star_marrow_crystal_bud_small"),
                rl("molecularmanipulator:star_marrow_crystal_bud_medium"),
                rl("molecularmanipulator:star_marrow_crystal_bud_large")
        ));

        return List.copyOf(list);
    }

    public static boolean isBuddingBlock(ResourceLocation blockId) {
        for (CrystalFamily family : FAMILIES) {
            if (family.buddingBlocks().contains(blockId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Resolves the single-batch output stack for a catalyst block + crystal module pair.
     * Returns {@link ItemStack#EMPTY} if no matching crystal growth recipe exists.
     */
    public static ItemStack resolveOutput(Item catalystItem, @Nullable ResourceLocation moduleGroup) {
        if (catalystItem == Items.AIR || moduleGroup == null) {
            return ItemStack.EMPTY;
        }
        ResourceLocation catId = BuiltInRegistries.ITEM.getKey(catalystItem);

        for (CrystalFamily family : FAMILIES) {
            if (!family.isLoaded()) {
                continue;
            }
            boolean isBudding = family.buddingBlocks().contains(catId);
            boolean isCrystalBlock = !isBudding && catId.equals(family.crystalBlock());
            if (!isBudding && !isCrystalBlock) {
                continue;
            }

            if (ModuleRecipeGroups.CRYSTAL.equals(moduleGroup)) {
                return resolveStack(family.crystal(), isBudding ? 4 : 1);
            }
            if (ModuleRecipeGroups.CRYSTAL_DUST.equals(moduleGroup)) {
                return family.isDustLoaded() ? resolveStack(family.dust(), isBudding ? 4 : 1) : ItemStack.EMPTY;
            }
            // Cluster and Bud modules are ONLY unlocked for Budding blocks
            if (isBudding) {
                if (ModuleRecipeGroups.CRYSTAL_CLUSTER.equals(moduleGroup)) {
                    return resolveStack(family.cluster(), 1);
                }
                if (ModuleRecipeGroups.LARGE_CRYSTAL_BUD.equals(moduleGroup)) {
                    return resolveStack(family.largeBud(), 1);
                }
                if (ModuleRecipeGroups.MEDIUM_CRYSTAL_BUD.equals(moduleGroup)) {
                    return resolveStack(family.mediumBud(), 1);
                }
                if (ModuleRecipeGroups.SMALL_CRYSTAL_BUD.equals(moduleGroup)) {
                    return resolveStack(family.smallBud(), 1);
                }
            }
            return ItemStack.EMPTY;
        }
        return ItemStack.EMPTY;
    }

    public static boolean hasAnyCatalystProducing(ResourceLocation fnGroup, List<ItemStack> claimedOutputs) {
        return !findCatalystsProducing(fnGroup, claimedOutputs).isEmpty();
    }

    public static List<ItemStack> findCatalystsProducing(ResourceLocation fnGroup, List<ItemStack> claimedOutputs) {
        if (fnGroup == null || claimedOutputs == null || claimedOutputs.isEmpty()) {
            return List.of();
        }
        List<ItemStack> catalysts = new ArrayList<>();
        for (CrystalFamily family : FAMILIES) {
            if (!family.isLoaded()) {
                continue;
            }
            ItemStack candidate = ItemStack.EMPTY;
            boolean allowCrystalBlock = false;
            if (ModuleRecipeGroups.CRYSTAL.equals(fnGroup)) {
                candidate = resolveStack(family.crystal(), 1);
                allowCrystalBlock = true;
            } else if (ModuleRecipeGroups.CRYSTAL_DUST.equals(fnGroup) && family.isDustLoaded()) {
                candidate = resolveStack(family.dust(), 1);
                allowCrystalBlock = true;
            } else if (ModuleRecipeGroups.CRYSTAL_CLUSTER.equals(fnGroup) && !family.buddingBlocks().isEmpty()) {
                candidate = resolveStack(family.cluster(), 1);
            } else if (ModuleRecipeGroups.LARGE_CRYSTAL_BUD.equals(fnGroup) && !family.buddingBlocks().isEmpty()) {
                candidate = resolveStack(family.largeBud(), 1);
            } else if (ModuleRecipeGroups.MEDIUM_CRYSTAL_BUD.equals(fnGroup) && !family.buddingBlocks().isEmpty()) {
                candidate = resolveStack(family.mediumBud(), 1);
            } else if (ModuleRecipeGroups.SMALL_CRYSTAL_BUD.equals(fnGroup) && !family.buddingBlocks().isEmpty()) {
                candidate = resolveStack(family.smallBud(), 1);
            }
            if (candidate.isEmpty()) {
                continue;
            }
            boolean allCovered = true;
            for (ItemStack req : claimedOutputs) {
                if (req.isEmpty()) {
                    continue;
                }
                if (!ItemStack.isSameItemSameComponents(candidate, req)) {
                    allCovered = false;
                    break;
                }
            }
            if (allCovered) {
                for (ResourceLocation budId : family.buddingBlocks()) {
                    ItemStack bud = resolveStack(budId, 1);
                    if (!bud.isEmpty()) {
                        catalysts.add(bud);
                    }
                }
                if (allowCrystalBlock && family.crystalBlock() != null) {
                    ItemStack blk = resolveStack(family.crystalBlock(), 1);
                    if (!blk.isEmpty()) {
                        catalysts.add(blk);
                    }
                }
            }
        }
        return catalysts;
    }

    /**
     * Collects all active crystal growth recipes (for loaded mods only) for Sakura Germinator JEI display.
     */
    public static List<SakuraJeiRecipe> collectJeiRecipes() {
        List<SakuraJeiRecipe> results = new ArrayList<>();
        for (CrystalFamily family : FAMILIES) {
            if (!family.isLoaded()) {
                continue;
            }

            // 1. Budding block recipes (4x crystal/dust + 1x cluster & buds)
            List<ItemStack> buddingStacks = new ArrayList<>();
            for (ResourceLocation id : family.buddingBlocks()) {
                Item item = BuiltInRegistries.ITEM.get(id);
                if (item != Items.AIR) {
                    buddingStacks.add(new ItemStack(item));
                }
            }
            if (!buddingStacks.isEmpty()) {
                Ingredient buddingIng = Ingredient.of(buddingStacks.stream());
                addJeiEntry(results, buddingIng, ModuleRecipeGroups.CRYSTAL, family.crystal(), 4);
                if (family.isDustLoaded()) {
                    addJeiEntry(results, buddingIng, ModuleRecipeGroups.CRYSTAL_DUST, family.dust(), 4);
                }
                addJeiEntry(results, buddingIng, ModuleRecipeGroups.CRYSTAL_CLUSTER, family.cluster(), 1);
                addJeiEntry(results, buddingIng, ModuleRecipeGroups.LARGE_CRYSTAL_BUD, family.largeBud(), 1);
                addJeiEntry(results, buddingIng, ModuleRecipeGroups.MEDIUM_CRYSTAL_BUD, family.mediumBud(), 1);
                addJeiEntry(results, buddingIng, ModuleRecipeGroups.SMALL_CRYSTAL_BUD, family.smallBud(), 1);
            }

            // 2. Normal crystal block recipes (1x crystal / 1x dust ONLY)
            if (family.crystalBlock() != null) {
                Item blockItem = BuiltInRegistries.ITEM.get(family.crystalBlock());
                if (blockItem != Items.AIR) {
                    Ingredient blockIng = Ingredient.of(blockItem);
                    addJeiEntry(results, blockIng, ModuleRecipeGroups.CRYSTAL, family.crystal(), 1);
                    if (family.isDustLoaded()) {
                        addJeiEntry(results, blockIng, ModuleRecipeGroups.CRYSTAL_DUST, family.dust(), 1);
                    }
                }
            }
        }
        return results;
    }

    public static final int CRYSTAL_GROWTH_WATER_MB = 1;

    private static void addJeiEntry(
            List<SakuraJeiRecipe> list,
            Ingredient catalyst,
            ResourceLocation moduleGroup,
            @Nullable ResourceLocation outputId,
            int count
    ) {
        ItemStack out = resolveStack(outputId, count);
        if (out.isEmpty()) {
            return;
        }
        list.add(new SakuraJeiRecipe(
                SakuraMachineType.SAKURA_GERMINATOR,
                SakuraMachineMode.CRYSTAL_GROWTH,
                ModuleRecipeGroups.ingredientOf(moduleGroup),
                Optional.of(catalyst),
                List.of(),
                Optional.of(net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient.of(
                        net.minecraft.world.level.material.Fluids.WATER, CRYSTAL_GROWTH_WATER_MB)),
                List.of(out),
                Optional.empty(),
                1500.0,
                100,
                null,
                null
        ));
    }

    private static ItemStack resolveStack(@Nullable ResourceLocation id, int count) {
        if (id == null || count <= 0) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        return item != Items.AIR ? new ItemStack(item, count) : ItemStack.EMPTY;
    }

    private static ResourceLocation rl(String id) {
        return ResourceLocation.parse(id);
    }

    // ==================== AE2CS Crystal Growth Chamber (Seed -> Purified Crystal, Sakura Refluentor) ====================

    private static final List<String[]> AE2CS_SEED_TO_PURIFIED = List.of(
            new String[]{"ae2cs:certus_quartz_seed", "ae2cs:purified_certus_quartz_crystal"},
            new String[]{"ae2cs:fluix_crystal_seed", "ae2cs:purified_fluix_crystal"},
            new String[]{"ae2cs:nether_quartz_seed", "ae2cs:purified_nether_quartz_crystal"},
            new String[]{"ae2cs:ender_quartz_seed", "ae2cs:purified_ender_quartz"},
            new String[]{"ae2cs:meteor_seed", "ae2cs:purified_meteor_crystal"},
            new String[]{"ae2cs:resonating_seed", "ae2cs:purified_resonating_crystal"},
            new String[]{"ae2cs:entro_crystal_seed", "ae2cs:purified_entro_crystal"},
            new String[]{"ae2cs:redstone_crystal_seed", "ae2cs:purified_redstone_crystal"},
            new String[]{"ae2cs:quantum_crystal_seed", "ae2cs:purified_quantum_crystal"},
            new String[]{"ae2cs:rose_quartz_seed", "ae2cs:purified_rose_quartz"},
            new String[]{"ae2cs:irradiated_seed", "ae2cs:purified_irradiated_crystal"},
            new String[]{"ae2cs:ember_seed", "ae2cs:purified_ember_crystal"},
            new String[]{"ae2cs:link_crystal_seed", "ae2cs:purified_link_crystal"},
            new String[]{"ae2cs:overload_crystal_seed", "ae2cs:purified_overload_crystal"},
            new String[]{"ae2cs:data_crystal_seed", "ae2cs:purified_data_crystal"},
            new String[]{"ae2cs:energized_fluix_crystal_seed", "ae2cs:purified_energized_fluix_crystal"},
            new String[]{"ae2cs:energized_certus_quartz_seed", "ae2cs:purified_energized_certus_quartz_crystal"},
            new String[]{"ae2cs:lattra_crystal_seed", "ae2cs:purified_lattra_crystal"}
    );

    public static Optional<MachineDynamicMatch> matchAe2csSeedGrowth(
            net.neoforged.neoforge.items.ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (!ModList.get().isLoaded("ae2cs")) {
            return Optional.empty();
        }
        for (int s = 0; s < inputItems.getSlots(); s++) {
            ItemStack st = inputItems.getStackInSlot(s);
            if (st.isEmpty()) continue;
            ResourceLocation inId = BuiltInRegistries.ITEM.getKey(st.getItem());
            String inStr = inId.toString();
            for (String[] pair : AE2CS_SEED_TO_PURIFIED) {
                if (!pair[0].equals(inStr)) continue;
                Item outItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse(pair[1]));
                if (outItem == Items.AIR) continue;
                ItemStack singleOut = new ItemStack(outItem, 1);
                int maxBatch = Math.min(Math.max(1, maxParallel), st.getCount());
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(singleOut), b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int slotIdx = s;
                        final int finalBatch = b;
                        return Optional.of(new MachineDynamicMatch(
                                800.0,
                                40,
                                finalBatch,
                                () -> {
                                    inputItems.extractItem(slotIdx, finalBatch, false);
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(singleOut), finalBatch), Optional.empty());
                                }
                        ));
                    }
                }
            }
        }
        return Optional.empty();
    }

    public static List<SakuraJeiRecipe> collectAe2csSeedJeiRecipes() {
        if (!ModList.get().isLoaded("ae2cs")) {
            return List.of();
        }
        List<SakuraJeiRecipe> out = new ArrayList<>();
        Ingredient moduleIng = ModuleRecipeGroups.ingredientOf(ModuleRecipeGroups.AE2CS_CRYSTAL_GROWTH_CHAMBER);
        for (String[] pair : AE2CS_SEED_TO_PURIFIED) {
            Item seedItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse(pair[0]));
            Item crystalItem = BuiltInRegistries.ITEM.get(ResourceLocation.parse(pair[1]));
            if (seedItem == Items.AIR || crystalItem == Items.AIR) continue;
            out.add(new SakuraJeiRecipe(
                    SakuraMachineType.SAKURA_REFLUENTOR,
                    SakuraMachineMode.FLUID_INFUSION,
                    moduleIng,
                    Optional.empty(),
                    List.of(new net.neoforged.neoforge.common.crafting.SizedIngredient(Ingredient.of(seedItem), 1)),
                    Optional.empty(),
                    List.of(new ItemStack(crystalItem, 1)),
                    Optional.empty(),
                    800.0,
                    40,
                    null,
                    null
            ));
        }
        return out;
    }
}
