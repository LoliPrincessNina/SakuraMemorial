package com.sakurarina.sakuramemorial.recipe;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import com.sakurarina.sakuramemorial.ae2.AnnihilationPlaneHarvestHelper;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.compat.external.ExperienceCostHelper;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.config.SakuraServerConfig;
import com.sakurarina.sakuramemorial.item.EnvironmentCardItem;
import com.sakurarina.sakuramemorial.item.ModDataComponents.EnvironmentCardData;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.items.IItemHandler;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Isolated soft-compat helper for <b>Sakura Starbreaker</b> special collector modes
 * (strictly requires an installed AE Output Card + online ME network):
 * <ol>
 *   <li><b>ME Annihilation Plane</b>: Sakura AE Keys (biome/Y/block/fluid/chemical container),
 *       Sky Dust / Astral Dust / Firmament Dust (strictly at top build layer {@code Y == maxBuildHeight - 1}),
 *       and AE2LT Floating Matter (Silk Touch + Shulker Shell consumed / Shulker Spawn Egg non-consumed).</li>
 *   <li><b>AE2LT Lightning Collector</b>: Powah Charged Snowball / Lightning Rod -> High Voltage Lightning (1:1),
 *       Thunderstorm Condensate -> Extreme High Voltage Lightning (1:1).</li>
 *   <li><b>AE2GVT Graviton Collector</b>: Any junk item (consumed) + Black Hole / White Hole (non-consumed)
 *       -> Graviton / Anti-Graviton (1:1).</li>
 *   <li><b>Omnisequence Star Sea Calculation Mainframe</b>: Night + Sky or Detached Signal Realm
 *       -> Star Signal Flow.</li>
 * </ol>
 */
public final class SakuraStarbreakerSpecialHelper {

    public static final int CONTAINER_SETTLE_MB = 1_000;
    public static final long STAR_SIGNAL_BASE_YIELD = 100L;
    /** Data Energistics DataExtractor default cycle: 5 seconds = 100 ticks. */
    public static final int DATA_EXTRACTOR_CYCLE_TICKS = 100;
    /** Data Energistics DataExtractor default base Data Flow (no sword, baseDamage=5): 100 + 5*20 = 200. */
    public static final long DATA_EXTRACTOR_BASE_DATA_FLOW = 200L;
    /** Data Energistics DataExtractor Witch non-lethal blood yield per cycle (effectiveDamage = baseDamage = 5). */
    public static final long DATA_EXTRACTOR_WITCH_BLOOD = 5L;
    /** Data Energistics DataSanctum Black Hole cycle: 200 ticks (10 seconds). */
    public static final int DATA_SANCTUM_CYCLE_TICKS = 200;
    /** Data Energistics DataSanctum Black Hole Data Flow per consumed junk item: 1,000. */
    public static final long DATA_SANCTUM_DATA_FLOW_PER_ITEM = 1_000L;

    public static final ResourceLocation ID_ANNIHILATION_PLANE = ResourceLocation.parse("ae2:annihilation_plane");
    public static final ResourceLocation ID_SKY_DUST = ResourceLocation.parse("ae2:sky_dust");
    public static final ResourceLocation ID_FIRMAMENT_DUST = ResourceLocation.parse("ae2lt:firmament_dust");
    public static final ResourceLocation ID_FLOATING_MATTER = ResourceLocation.parse("ae2lt:floating_matter");
    public static final ResourceLocation ID_LIGHTNING_COLLECTOR = ResourceLocation.parse("ae2lt:lightning_collector");
    public static final ResourceLocation ID_THUNDERSTORM_CONDENSATE = ResourceLocation.parse("ae2lt:thunderstorm_condensate");
    public static final ResourceLocation ID_CHARGED_SNOWBALL = ResourceLocation.parse("powah:charged_snowball");
    public static final ResourceLocation ID_GRAVITON_COLLECTOR = ResourceLocation.parse("ae2_gvt:graviton_collector");
    public static final ResourceLocation ID_BLACK_HOLE = ResourceLocation.parse("ae2_gvt:black_hole");
    public static final ResourceLocation ID_WHITE_HOLE = ResourceLocation.parse("ae2_gvt:white_hole");
    public static final ResourceLocation ID_STAR_MAINFRAME = ResourceLocation.parse("molecularmanipulator:star_sea_calculation_mainframe");
    public static final ResourceLocation ID_DETACHED_SIGNAL_REALM = ResourceLocation.parse("molecularmanipulator:detached_signal_realm");
    public static final ResourceLocation ID_DATA_EXTRACTOR = ResourceLocation.parse("data_energistics:data_extractor");
    public static final ResourceLocation ID_DATA_SANCTUM = ResourceLocation.parse("data_energistics:data_sanctum");
    public static final ResourceLocation ID_RESIDUAL_DATA_ORE = ResourceLocation.parse("data_energistics:residual_data_ore");
    public static final ResourceLocation ID_DATA_METEORITE_0 = ResourceLocation.parse("data_energistics:data_meteorite_0");
    public static final ResourceLocation ID_DATA_METEORITE_1 = ResourceLocation.parse("data_energistics:data_meteorite_1");
    public static final ResourceLocation ID_DATA_METEORITE_2 = ResourceLocation.parse("data_energistics:data_meteorite_2");

    private static volatile boolean externalKeysLoaded = false;
    @Nullable private static AEKey cachedHvLightning = null;
    @Nullable private static AEKey cachedEhvLightning = null;
    @Nullable private static AEKey cachedGraviton = null;
    @Nullable private static AEKey cachedAntiGraviton = null;
    @Nullable private static AEKey cachedStarSignal = null;
    @Nullable private static AEKey cachedDataFlow = null;
    @Nullable private static AEKey cachedBlood = null;
    @Nullable private static AEKey cachedExperience = null;
    @Nullable private static AEKey cachedBinaryData = null;

    private static final Map<EntityType<?>, long[]> SPAWN_EGG_BIOLOGY_CACHE = new ConcurrentHashMap<>();

    public enum SpecialMode {
        NONE,
        ANNIHILATION_PLANE,
        LIGHTNING_COLLECTOR,
        GRAVITON_COLLECTOR,
        STAR_SIGNAL_MAINFRAME,
        DATA_EXTRACTOR,
        DATA_SANCTUM
    }

    public record DataExtractorYield(
            boolean consumeInput,
            long dataFlow,
            long blood,
            long experience
    ) {
    }

    public record ContainerSettleResult(
            AEKey outputKey,
            long outputAmount,
            ItemStack resultingContainer,
            boolean moveContainerToOutput
    ) {
    }

    public record StarbreakerEnvOverrides(
            List<ResourceLocation> biomes,
            List<ResourceLocation> dimensions,
            List<EnvironmentCardData> heights
    ) {
        public static final StarbreakerEnvOverrides EMPTY =
                new StarbreakerEnvOverrides(List.of(), List.of(), List.of());

        public static StarbreakerEnvOverrides fromInputHandler(@Nullable IItemHandler inputItems) {
            if (inputItems == null) {
                return EMPTY;
            }
            List<ResourceLocation> biomes = null;
            List<ResourceLocation> dimensions = null;
            List<EnvironmentCardData> heights = null;
            int slots = Math.min(16, inputItems.getSlots());
            for (int s = 0; s < slots; s++) {
                ItemStack st = inputItems.getStackInSlot(s);
                if (!EnvironmentCardItem.isEnvironmentCard(st)) {
                    continue;
                }
                EnvironmentCardData data = EnvironmentCardItem.getSampledData(st);
                if (data == null) {
                    continue;
                }
                EnvironmentCardItem card = (EnvironmentCardItem) st.getItem();
                switch (card.getKind()) {
                    case BIOME -> {
                        ResourceLocation id = ResourceLocation.tryParse(data.targetId());
                        if (id != null) {
                            if (biomes == null) biomes = new ArrayList<>();
                            if (!biomes.contains(id)) biomes.add(id);
                        }
                    }
                    case DIMENSION -> {
                        ResourceLocation id = ResourceLocation.tryParse(data.targetId());
                        if (id != null) {
                            if (dimensions == null) dimensions = new ArrayList<>();
                            if (!dimensions.contains(id)) dimensions.add(id);
                        }
                    }
                    case HEIGHT -> {
                        if (heights == null) heights = new ArrayList<>();
                        heights.add(data);
                    }
                }
            }
            if (biomes == null && dimensions == null && heights == null) {
                return EMPTY;
            }
            return new StarbreakerEnvOverrides(
                    biomes != null ? List.copyOf(biomes) : List.of(),
                    dimensions != null ? List.copyOf(dimensions) : List.of(),
                    heights != null ? List.copyOf(heights) : List.of()
            );
        }

        public List<Holder<Biome>> resolveBiomeHolders(ServerLevel level) {
            if (biomes.isEmpty()) {
                return List.of();
            }
            var lookup = level.registryAccess().lookupOrThrow(Registries.BIOME);
            List<Holder<Biome>> out = new ArrayList<>(biomes.size());
            for (ResourceLocation id : biomes) {
                lookup.get(ResourceKey.create(Registries.BIOME, id)).ifPresent(out::add);
            }
            return out;
        }
    }

    private SakuraStarbreakerSpecialHelper() {
    }

    public static SpecialMode detectMode(@Nullable ItemStack functionStack) {
        if (functionStack == null || functionStack.isEmpty()) {
            return SpecialMode.NONE;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(functionStack.getItem());
        if (ID_ANNIHILATION_PLANE.equals(id)) {
            return SakuraServerConfig.isStarbreakerEnableAnnihilationPlane()
                    ? SpecialMode.ANNIHILATION_PLANE : SpecialMode.NONE;
        }
        if (ID_LIGHTNING_COLLECTOR.equals(id)) {
            return (ModList.get().isLoaded("ae2lt") && SakuraServerConfig.isStarbreakerEnableAe2LtCompat())
                    ? SpecialMode.LIGHTNING_COLLECTOR : SpecialMode.NONE;
        }
        if (ID_GRAVITON_COLLECTOR.equals(id)) {
            return (ModList.get().isLoaded("ae2_gvt") && SakuraServerConfig.isStarbreakerEnableAe2GvtCompat())
                    ? SpecialMode.GRAVITON_COLLECTOR : SpecialMode.NONE;
        }
        if (ID_STAR_MAINFRAME.equals(id)) {
            return (ModList.get().isLoaded("molecularmanipulator") && SakuraServerConfig.isStarbreakerEnableOmnisequenceCompat())
                    ? SpecialMode.STAR_SIGNAL_MAINFRAME : SpecialMode.NONE;
        }
        if (ID_DATA_EXTRACTOR.equals(id)) {
            return (ModList.get().isLoaded("data_energistics") && SakuraServerConfig.isStarbreakerEnableDataEnergisticsCompat())
                    ? SpecialMode.DATA_EXTRACTOR : SpecialMode.NONE;
        }
        if (ID_DATA_SANCTUM.equals(id)) {
            return (ModList.get().isLoaded("data_energistics") && SakuraServerConfig.isStarbreakerEnableDataEnergisticsCompat())
                    ? SpecialMode.DATA_SANCTUM : SpecialMode.NONE;
        }
        return SpecialMode.NONE;
    }

    /**
     * Checks whether an item is any of the special collector devices allowed in Starbreaker's function slot.
     */
    public static boolean isAllowedSpecialFunctionItem(ItemStack stack) {
        return detectMode(stack) != SpecialMode.NONE;
    }

    /**
     * Checks whether an input stack is allowed in Starbreaker's 4×4 input grid under the given special mode.
     */
    public static boolean isAllowedSpecialInput(SpecialMode mode, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return switch (mode) {
            case ANNIHILATION_PLANE -> EnvironmentCardItem.isEnvironmentCard(stack)
                    || isAllowedAnnihilationInput(stack);
            case LIGHTNING_COLLECTOR -> isAllowedLightningInput(stack);
            case GRAVITON_COLLECTOR -> isBlackHole(stack) || isWhiteHole(stack)
                    || !JunkCondenseFilter.isProtectedFromJunkConsumption(stack);
            case STAR_SIGNAL_MAINFRAME -> EnvironmentCardItem.isEnvironmentCard(stack);
            case DATA_EXTRACTOR -> isAllowedDataExtractorInput(stack);
            case DATA_SANCTUM -> !JunkCondenseFilter.isProtectedFromJunkConsumption(stack);
            case NONE -> false;
        };
    }

    private static boolean isAllowedAnnihilationInput(ItemStack stack) {
        Item item = stack.getItem();
        if (item == Items.POWDER_SNOW_BUCKET || isWaterBottle(stack)) {
            return true;
        }
        if (ModList.get().isLoaded("ae2lt") && SakuraServerConfig.isStarbreakerEnableAe2LtCompat()) {
            if (item == Items.SHULKER_SHELL || item == Items.SHULKER_SPAWN_EGG) {
                return true;
            }
        }
        if (FluidUtil.getFluidContained(stack).isPresent()) {
            return true;
        }
        if (PhasorChemicalBridge.isMekanismLoaded() && PhasorChemicalBridge.getContainedChemicalId(stack) != null) {
            return true;
        }
        if (item instanceof BlockItem bi && bi.getBlock() != Blocks.AIR) {
            return bi.getBlock().defaultDestroyTime() >= 0.0F;
        }
        return false;
    }

    public static boolean isAllowedDataExtractorInput(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.is(Items.ARMOR_STAND) || stack.getItem() instanceof SpawnEggItem;
    }

    /**
     * Resolves Data Energistics Data Extractor output rules for a single input stack:
     * <ul>
     *   <li>Armor Stand: non-consumed, Data Flow only (200).</li>
     *   <li>Witch Spawn Egg: non-consumed, Data Flow (200) + Blood (5, matching baseDamage=5).</li>
     *   <li>Other Spawn Eggs: consumed (1), Data Flow (200) + Blood (round(maxHealth)) + Experience (vanilla xpReward).</li>
     * </ul>
     */
    @Nullable
    public static DataExtractorYield resolveDataExtractorInput(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        if (stack.is(Items.ARMOR_STAND)) {
            return new DataExtractorYield(false, DATA_EXTRACTOR_BASE_DATA_FLOW, 0L, 0L);
        }
        if (stack.is(Items.WITCH_SPAWN_EGG)) {
            return new DataExtractorYield(false, DATA_EXTRACTOR_BASE_DATA_FLOW, DATA_EXTRACTOR_WITCH_BLOOD, 0L);
        }
        if (stack.getItem() instanceof SpawnEggItem egg) {
            EntityType<?> entityType = egg.getType(stack);
            long[] bio = SPAWN_EGG_BIOLOGY_CACHE.computeIfAbsent(entityType, type -> measureMobBiology(level, type));
            return new DataExtractorYield(true, DATA_EXTRACTOR_BASE_DATA_FLOW, bio[0], bio[1]);
        }
        return null;
    }

    private static long[] measureMobBiology(ServerLevel level, EntityType<?> entityType) {
        long blood = 20L;
        long xp = 5L;
        try {
            Entity entity = entityType.create(level);
            if (entity instanceof LivingEntity living) {
                blood = Math.max(1L, Math.round((double) living.getMaxHealth()));
                int reward = 0;
                try {
                    reward = living.getExperienceReward(level, null);
                } catch (Throwable ignored) {
                }
                if (reward > 0) {
                    xp = reward;
                } else if (living instanceof Enemy) {
                    xp = 5L;
                } else if (living instanceof Mob) {
                    xp = 2L;
                } else {
                    xp = 1L;
                }
            }
            if (entity != null) {
                entity.discard();
            }
        } catch (Throwable ignored) {
        }
        return new long[]{blood, xp};
    }

    public static int getFortuneLevel(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        try {
            HolderLookup.RegistryLookup<Enchantment> lookup =
                    level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            Optional<Holder.Reference<Enchantment>> fortune = lookup.get(Enchantments.FORTUNE);
            return fortune.map(stack::getEnchantmentLevel).orElse(0);
        } catch (Throwable ignored) {
            return 0;
        }
    }

    /**
     * Rolls bonus Binary ({@code DataKey}) yield when breaking Data Energistics Digitalized Meteorite
     * ({@code data_meteorite_0/1/2}) or Residual Data Ore ({@code residual_data_ore}) without Silk Touch,
     * faithfully matching Data Energistics' vanilla drop &amp; Fortune formulas.
     */
    public static long rollDataEnergisticsBinaryDrops(ServerLevel level, BlockState state, ItemStack tool) {
        if (!ModList.get().isLoaded("data_energistics")
                || !SakuraServerConfig.isStarbreakerEnableDataEnergisticsCompat()) {
            return 0L;
        }
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        boolean isResidualOre = ID_RESIDUAL_DATA_ORE.equals(blockId);
        float meteorChance = 0.0F;
        boolean meteorTeleport = false;
        if (!isResidualOre) {
            if (ID_DATA_METEORITE_0.equals(blockId)) {
                meteorChance = 0.05F;
            } else if (ID_DATA_METEORITE_1.equals(blockId)) {
                meteorChance = 0.10F;
            } else if (ID_DATA_METEORITE_2.equals(blockId)) {
                meteorChance = 0.15F;
                meteorTeleport = true;
            } else {
                return 0L;
            }
        }
        if (hasSilkTouch(level, tool)) {
            return 0L;
        }
        RandomSource random = level.getRandom();
        int fortune = Math.max(0, getFortuneLevel(level, tool));
        if (isResidualOre) {
            long count = 1L + random.nextInt(3); // 1..3
            for (int i = 0; i < fortune; i++) {
                count += random.nextInt(2); // +0..1 per fortune level
            }
            return count;
        }
        // EnderCohesionMeteoriteBlock: fortune capped at 3
        int cappedFortune = Math.min(3, fortune);
        float scaled = meteorChance * (cappedFortune + 1);
        int rolls = (int) scaled;
        if (random.nextFloat() < (scaled - (float) rolls)) {
            rolls++;
        }
        long count = 0L;
        for (int i = 0; i < rolls; i++) {
            count += meteorTeleport ? (1L + random.nextInt(2)) : 1L;
        }
        return count;
    }

    public static boolean isAllowedLightningInput(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return stack.is(Items.LIGHTNING_ROD)
                || ID_CHARGED_SNOWBALL.equals(id)
                || ID_THUNDERSTORM_CONDENSATE.equals(id);
    }

    public static boolean isBlackHole(ItemStack stack) {
        return !stack.isEmpty() && ID_BLACK_HOLE.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean isWhiteHole(ItemStack stack) {
        return !stack.isEmpty() && ID_WHITE_HOLE.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    public static boolean isWaterBottle(ItemStack stack) {
        if (!stack.is(Items.POTION)) {
            return false;
        }
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        return contents != null && contents.is(Potions.WATER);
    }

    public static boolean hasSilkTouch(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        try {
            HolderLookup.RegistryLookup<Enchantment> lookup =
                    level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            Optional<Holder.Reference<Enchantment>> silk = lookup.get(Enchantments.SILK_TOUCH);
            return silk.isPresent() && stack.getEnchantmentLevel(silk.get()) > 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /**
     * Resolves top-layer air dust (strictly {@code Y == maxBuildHeight - 1}, matching AE2 Annihilation Plane):
     * Overworld -> Sky Stone Dust, Nether -> Astral Dust, End -> Firmament Dust (if ae2lt enabled).
     */
    @Nullable
    public static AEKey resolveTopLayerDust(ServerLevel level, BlockPos pos) {
        return resolveTopLayerDust(level, pos, StarbreakerEnvOverrides.EMPTY);
    }

    @Nullable
    public static AEKey resolveTopLayerDust(ServerLevel level, BlockPos pos, StarbreakerEnvOverrides overrides) {
        boolean heightOk;
        if (!overrides.heights().isEmpty()) {
            heightOk = false;
            int maxTop = level.getMaxBuildHeight() - 1;
            for (EnvironmentCardData h : overrides.heights()) {
                if (h.topBuildLayer() || h.yLevel() >= maxTop) {
                    heightOk = true;
                    break;
                }
            }
        } else {
            heightOk = pos.getY() == level.getMaxBuildHeight() - 1;
        }
        if (!heightOk) {
            return null;
        }
        List<ResourceLocation> dims = !overrides.dimensions().isEmpty()
                ? overrides.dimensions()
                : List.of(level.dimension().location());
        for (ResourceLocation dimLoc : dims) {
            if (Level.OVERWORLD.location().equals(dimLoc)) {
                Item skyDust = BuiltInRegistries.ITEM.get(ID_SKY_DUST);
                if (skyDust != Items.AIR) {
                    return AEItemKey.of(skyDust);
                }
            } else if (Level.NETHER.location().equals(dimLoc)) {
                return AEItemKey.of(ModItems.ASTRAL_DUST.get());
            } else if (Level.END.location().equals(dimLoc)
                    && ModList.get().isLoaded("ae2lt")
                    && SakuraServerConfig.isStarbreakerEnableAe2LtCompat()) {
                Item firmamentDust = BuiltInRegistries.ITEM.get(ID_FIRMAMENT_DUST);
                if (firmamentDust != Items.AIR) {
                    return AEItemKey.of(firmamentDust);
                }
            }
        }
        return null;
    }

    @Nullable
    public static AEKey getFloatingMatterKey() {
        if (!ModList.get().isLoaded("ae2lt") || !SakuraServerConfig.isStarbreakerEnableAe2LtCompat()) {
            return null;
        }
        Item item = BuiltInRegistries.ITEM.get(ID_FLOATING_MATTER);
        return item != Items.AIR ? AEItemKey.of(item) : null;
    }

    /**
     * Checks Omnisequence Transfinite Star Signal environmental rules:
     * either inside Detached Signal Realm ({@code molecularmanipulator:detached_signal_realm})
     * or during night with clear sky view.
     */
    public static boolean isStarSignalEnvironmentValid(ServerLevel level, BlockPos pos) {
        if (ID_DETACHED_SIGNAL_REALM.equals(level.dimension().location())) {
            return true;
        }
        if (level.dimensionType().hasFixedTime()) {
            return false;
        }
        return level.isNight() && level.canSeeSky(pos.above());
    }

    public static boolean isStarSignalEnvironmentValid(
            ServerLevel level,
            BlockPos pos,
            StarbreakerEnvOverrides overrides
    ) {
        if (overrides != null && overrides.dimensions().contains(ID_DETACHED_SIGNAL_REALM)) {
            return true;
        }
        return isStarSignalEnvironmentValid(level, pos);
    }

    /**
     * Evaluates a single container settlement (Water Bottle, Powder Snow Bucket, Fluid Bucket/Tank,
     * or Mekanism Chemical Tank) for Sakura AE Keys (Weeping Rime in cold biomes, Chrono Echo for liquid XP).
     * When {@code execute} is true, drains 1 settlement unit from a single-item copy and returns the resulting container
     * plus whether it should move to the output grid (when remaining volume is below a single settlement unit).
     */
    @Nullable
    public static ContainerSettleResult settleContainer(
            ServerLevel level,
            BlockPos pos,
            ItemStack rawStack,
            boolean execute
    ) {
        return settleContainer(level, pos, rawStack, execute, StarbreakerEnvOverrides.EMPTY);
    }

    @Nullable
    public static ContainerSettleResult settleContainer(
            ServerLevel level,
            BlockPos pos,
            ItemStack rawStack,
            boolean execute,
            StarbreakerEnvOverrides overrides
    ) {
        if (rawStack.isEmpty()) {
            return null;
        }
        boolean isCold = level.getBiome(pos).is(AnnihilationPlaneHarvestHelper.C_IS_COLD);
        if (!isCold && overrides != null && !overrides.biomes().isEmpty()) {
            for (Holder<Biome> extra : overrides.resolveBiomeHolders(level)) {
                if (extra.is(AnnihilationPlaneHarvestHelper.C_IS_COLD)) {
                    isCold = true;
                    break;
                }
            }
        }

        // 1. Water Bottle -> 1/4 of Water Weeping Rime yield -> Glass Bottle
        if (isWaterBottle(rawStack)) {
            if (!isCold) {
                return null;
            }
            long fullWater = AnnihilationPlaneHarvestHelper.resolveCoolantWeepingRimeYield(net.minecraft.world.level.material.Fluids.WATER);
            if (fullWater <= 0L) {
                return null;
            }
            long bottleYield = Math.max(1L, fullWater / 4L);
            return new ContainerSettleResult(SakuraMemorialKey.WEEPING_RIME, bottleYield, new ItemStack(Items.GLASS_BOTTLE), true);
        }

        // 2. Powder Snow Bucket -> Powder Snow Weeping Rime yield -> Empty Bucket
        if (rawStack.is(Items.POWDER_SNOW_BUCKET)) {
            if (!isCold) {
                return null;
            }
            long yield = AnnihilationPlaneHarvestHelper.resolveColdBlockWeepingRimeYield(Blocks.POWDER_SNOW.defaultBlockState());
            if (yield <= 0L) {
                return null;
            }
            return new ContainerSettleResult(SakuraMemorialKey.WEEPING_RIME, yield, new ItemStack(Items.BUCKET), true);
        }

        // 3. Fluid Container (Bucket / Tank) -> 1,000 mB settlement
        ItemStack singleFluidCopy = rawStack.copyWithCount(1);
        IFluidHandlerItem fluidHandler = singleFluidCopy.getCapability(Capabilities.FluidHandler.ITEM);
        if (fluidHandler != null) {
            FluidStack contained = FluidStack.EMPTY;
            for (int t = 0; t < fluidHandler.getTanks(); t++) {
                FluidStack fs = fluidHandler.getFluidInTank(t);
                if (!fs.isEmpty()) {
                    contained = fs;
                    break;
                }
            }
            if (!contained.isEmpty() && contained.getAmount() >= CONTAINER_SETTLE_MB) {
                AEKey outKey = null;
                long outAmt = 0L;
                if (ExperienceCostHelper.isExperienceFluid(contained.getFluid())) {
                    long xpYield = SakuraServerConfig.getChronoEchoPerXpSourceBlock();
                    if (xpYield > 0L) {
                        outKey = SakuraMemorialKey.CHRONO_ECHO;
                        outAmt = xpYield;
                    }
                } else if (isCold) {
                    long rimeYield = AnnihilationPlaneHarvestHelper.resolveCoolantWeepingRimeYield(contained.getFluid());
                    if (rimeYield > 0L) {
                        outKey = SakuraMemorialKey.WEEPING_RIME;
                        outAmt = rimeYield;
                    }
                }
                if (outKey != null && outAmt > 0L) {
                    FluidStack drained = fluidHandler.drain(
                            new FluidStack(contained.getFluid(), CONTAINER_SETTLE_MB),
                            execute ? IFluidHandler.FluidAction.EXECUTE : IFluidHandler.FluidAction.SIMULATE);
                    if (drained.getAmount() >= CONTAINER_SETTLE_MB) {
                        int remAfter = contained.getAmount() - drained.getAmount();
                        ItemStack resContainer = execute ? fluidHandler.getContainer() : singleFluidCopy;
                        boolean moveToOut = (remAfter < CONTAINER_SETTLE_MB) || rawStack.getCount() > 1;
                        return new ContainerSettleResult(outKey, outAmt, resContainer, moveToOut);
                    }
                }
            }
        }

        // 4. Mekanism Chemical Container (Chemical Tank) -> 1,000 mB settlement in cold biomes
        if (isCold && PhasorChemicalBridge.isMekanismLoaded()) {
            ResourceLocation chemId = PhasorChemicalBridge.getContainedChemicalId(rawStack);
            long chemAmt = PhasorChemicalBridge.getContainedChemicalAmount(rawStack);
            if (chemId != null && chemAmt >= CONTAINER_SETTLE_MB) {
                AstralSpireFuelHelper.CoolantSpec spec = AstralSpireFuelHelper.resolveChemicalCoolantSpec(chemId);
                if (spec != null) {
                    long rimeYield = AnnihilationPlaneHarvestHelper.computeWeepingRimeYieldFromMultiplier(spec.multiplier());
                    if (rimeYield > 0L) {
                        ItemStack singleChemCopy = rawStack.copyWithCount(1);
                        long[] res = PhasorChemicalBridge.drainFromChemicalContainerItem(singleChemCopy, CONTAINER_SETTLE_MB, execute);
                        if (res[0] >= CONTAINER_SETTLE_MB) {
                            boolean moveToOut = (res[1] < CONTAINER_SETTLE_MB) || rawStack.getCount() > 1;
                            return new ContainerSettleResult(SakuraMemorialKey.WEEPING_RIME, rimeYield, singleChemCopy, moveToOut);
                        }
                    }
                }
            }
        }

        return null;
    }

    /**
     * Resolves a block input item (for Weeping Rime / Vitality Prima / Radiant Gleam) in Annihilation Plane mode.
     */
    @Nullable
    public static AnnihilationPlaneHarvestHelper.BlockHarvestOutput resolveBlockItemHarvest(
            ServerLevel level,
            BlockPos pos,
            ItemStack stack
    ) {
        return resolveBlockItemHarvest(level, pos, stack, StarbreakerEnvOverrides.EMPTY);
    }

    @Nullable
    public static AnnihilationPlaneHarvestHelper.BlockHarvestOutput resolveBlockItemHarvest(
            ServerLevel level,
            BlockPos pos,
            ItemStack stack,
            StarbreakerEnvOverrides overrides
    ) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem bi)) {
            return null;
        }
        BlockState state = bi.getBlock().defaultBlockState();
        List<Holder<Biome>> extraBiomes = overrides != null ? overrides.resolveBiomeHolders(level) : List.of();
        Optional<AnnihilationPlaneHarvestHelper.BlockHarvestOutput> opt =
                AnnihilationPlaneHarvestHelper.resolveBlockOrFluidHarvest(level, pos, state, extraBiomes);
        if (opt.isPresent() && !opt.get().isFluid()) {
            return opt.get();
        }
        return null;
    }

    // ==================== Reflection-Cached External AEKeys ====================

    private static void ensureExternalKeysLoaded() {
        if (externalKeysLoaded) {
            return;
        }
        synchronized (SakuraStarbreakerSpecialHelper.class) {
            if (externalKeysLoaded) {
                return;
            }
            if (ModList.get().isLoaded("ae2lt")) {
                try {
                    Class<?> cls = Class.forName("com.moakiee.ae2lt.me.key.LightningKey");
                    cachedHvLightning = (AEKey) cls.getField("HIGH_VOLTAGE").get(null);
                    cachedEhvLightning = (AEKey) cls.getField("EXTREME_HIGH_VOLTAGE").get(null);
                } catch (Throwable ignored) {
                }
            }
            if (ModList.get().isLoaded("ae2_gvt")) {
                try {
                    Class<?> cls = Class.forName("com.lumina.ae2_gvt.graviton.GravitonKey");
                    cachedGraviton = (AEKey) cls.getField("GRAVITON").get(null);
                    cachedAntiGraviton = (AEKey) cls.getField("ANTIGRAVITON").get(null);
                } catch (Throwable ignored) {
                }
            }
            if (ModList.get().isLoaded("molecularmanipulator")) {
                try {
                    Class<?> cls = Class.forName("com.atir.molecularmanipulator.ae2.StarSignalKey");
                    cachedStarSignal = (AEKey) cls.getField("INSTANCE").get(null);
                } catch (Throwable ignored) {
                }
            }
            if (ModList.get().isLoaded("data_energistics")) {
                try {
                    Class<?> dfCls = Class.forName("com.fish_dan_.data_energistics.integration.ae.ae2.key.DataFlowKey");
                    cachedDataFlow = (AEKey) dfCls.getField("INSTANCE").get(null);
                } catch (Throwable ignored) {
                }
                try {
                    Class<?> blCls = Class.forName("com.fish_dan_.data_energistics.integration.ae.ae2.key.BloodKey");
                    cachedBlood = (AEKey) blCls.getField("INSTANCE").get(null);
                } catch (Throwable ignored) {
                }
                try {
                    Class<?> xpCls = Class.forName("com.fish_dan_.data_energistics.integration.ae.ae2.key.ExperienceKey");
                    cachedExperience = (AEKey) xpCls.getField("INSTANCE").get(null);
                } catch (Throwable ignored) {
                }
                try {
                    Class<?> dkCls = Class.forName("com.fish_dan_.data_energistics.integration.ae.ae2.key.DataKey");
                    cachedBinaryData = (AEKey) dkCls.getField("INSTANCE").get(null);
                } catch (Throwable ignored) {
                }
            }
            externalKeysLoaded = true;
        }
    }

    @Nullable
    public static AEKey getHighVoltageLightningKey() {
        ensureExternalKeysLoaded();
        return cachedHvLightning;
    }

    @Nullable
    public static AEKey getExtremeHighVoltageLightningKey() {
        ensureExternalKeysLoaded();
        return cachedEhvLightning;
    }

    @Nullable
    public static AEKey getGravitonKey() {
        ensureExternalKeysLoaded();
        return cachedGraviton;
    }

    @Nullable
    public static AEKey getAntiGravitonKey() {
        ensureExternalKeysLoaded();
        return cachedAntiGraviton;
    }

    @Nullable
    public static AEKey getStarSignalKey() {
        ensureExternalKeysLoaded();
        return cachedStarSignal;
    }

    @Nullable
    public static AEKey getDataFlowKey() {
        ensureExternalKeysLoaded();
        return cachedDataFlow;
    }

    @Nullable
    public static AEKey getBloodKey() {
        ensureExternalKeysLoaded();
        return cachedBlood;
    }

    @Nullable
    public static AEKey getExperienceKey() {
        ensureExternalKeysLoaded();
        return cachedExperience;
    }

    @Nullable
    public static AEKey getBinaryDataKey() {
        ensureExternalKeysLoaded();
        return cachedBinaryData;
    }
}
