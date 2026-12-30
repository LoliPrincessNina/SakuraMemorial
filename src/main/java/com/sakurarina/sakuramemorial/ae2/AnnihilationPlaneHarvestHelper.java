package com.sakurarina.sakuramemorial.ae2;

import appeng.api.behaviors.PickupSink;
import appeng.api.behaviors.PickupStrategy;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.ids.AETags;
import appeng.api.networking.energy.IEnergySource;
import appeng.core.AppEng;
import appeng.core.network.clientbound.BlockTransitionEffectPacket;
import appeng.parts.automation.ItemPickupStrategy;
import appeng.util.Platform;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.compat.external.ExperienceCostHelper;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.UUID;

/**
 * Custom ME Annihilation Plane harvesting rules for Sakura Memorial AE Keys.
 *
 * <p>
 * Air harvesting rules follow the exact same 200-tick (10s) cycle and IDLE tick
 * rate
 * as AE2 Sky Stone Dust / Sakura Memorial Nether Astral Dust, while explicitly
 * avoiding
 * the world-top Sky Stone / Astral Dust layer ({@code Y < maxBuildHeight - 1}).
 * </p>
 *
 * <p>
 * Block and fluid harvesting rules follow vanilla AE2 Annihilation Plane
 * mechanics
 * ({@code URGENT} / {@code IDLE}), consuming the target block or fluid source
 * without
 * spawning normal drops and inserting the resulting AE Key directly into the ME
 * Network.
 * </p>
 */
public final class AnnihilationPlaneHarvestHelper {

    public static final int AIR_HARVEST_INTERVAL_TICKS = 200;

    // Air harvest yields per 200-tick cycle
    public static final long ETHEREAL_HAZE_AIR_YIELD = 250L;
    public static final long ABYSSAL_DREAD_DEEP_DARK_YIELD = 400L;
    public static final long ABYSSAL_DREAD_SOUL_SAND_VALLEY_YIELD = 100L;
    public static final long BLIGHT_ICHOR_AIR_YIELD = 250L;

    // Weeping Rime yields (Cold biomes #c:is_cold)
    public static final long WEEPING_RIME_WATER_YIELD = 20L;
    public static final long WEEPING_RIME_GLACIAL_AETHER_YIELD = 200L;
    public static final long WEEPING_RIME_STELLAR_PERMAFROST_YIELD = 1_000L;
    public static final long WEEPING_RIME_SNOW_BLOCK_YIELD = 25L;
    public static final long WEEPING_RIME_ICE_YIELD = 50L;
    public static final long WEEPING_RIME_PACKED_ICE_YIELD = 100L;
    public static final long WEEPING_RIME_BLUE_ICE_YIELD = 250L;
    /** Strictly 8x T2 Glacial Aether yield (200 * 8 = 1,600). */
    public static final long WEEPING_RIME_GLACIAL_PRISM_BLOCK_YIELD = WEEPING_RIME_GLACIAL_AETHER_YIELD * 8L;

    // Vitality Prima yields (Flower Forest; excludes logs)
    public static final long VITALITY_PRIMA_FLOWER_YIELD = 100L;
    public static final long VITALITY_PRIMA_SAPLING_YIELD = 80L;
    public static final long VITALITY_PRIMA_LEAVES_YIELD = 40L;

    // Chrono Echo yield from 1,000 mB liquid experience source block (20 mB = 1 XP
    // = 1 Chrono Echo)
    public static final long CHRONO_ECHO_PER_XP_SOURCE_BLOCK = 1_000L / ExperienceCostHelper.MB_PER_XP;

    // Biome tags
    public static final TagKey<Biome> C_IS_MOUNTAIN = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath("c", "is_mountain"));
    public static final TagKey<Biome> C_IS_SWAMP = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath("c", "is_swamp"));
    public static final TagKey<Biome> C_IS_COLD = TagKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath("c", "is_cold"));

    public record AirHarvestOutput(SakuraMemorialKey key, long amountPerCycle) {
    }

    public record BlockHarvestOutput(SakuraMemorialKey key, long amount, boolean isFluid) {
    }

    private AnnihilationPlaneHarvestHelper() {
    }

    // ==================== Pure Eligibility & Yield Formulas (Unit-Testable)
    // ====================

    public static boolean isMountainAirEligible(boolean isMountainBiome, int hostY, int maxBuildHeight) {
        return isMountainBiome && hostY > 128 && hostY < maxBuildHeight - 1;
    }

    public static boolean isSwampAirEligible(boolean isSwampBiome, int hostY, int seaLevel, int maxBuildHeight) {
        return isSwampBiome && hostY > seaLevel && hostY < maxBuildHeight - 1;
    }

    /**
     * Computes Radiant Gleam yield for a non-SakuraMemorial light-emitting block
     * based on BOTH
     * its item {@link Rarity} and its {@code lightEmission} (1–15).
     *
     * <ul>
     * <li>COMMON: {@code light × 10 × 1} (e.g. Torch 140, Glowstone/Lantern 150,
     * Glow Lichen 70)</li>
     * <li>UNCOMMON: {@code light × 10 × 4} (e.g. light 15 = 600)</li>
     * <li>RARE: {@code light × 10 × 16} (e.g. Beacon/Conduit 2,400)</li>
     * <li>EPIC: {@code light × 10 × 64} (e.g. Dragon Egg 640; light 15 =
     * 9,600)</li>
     * </ul>
     */
    public static long computeRadiantGleamYield(Rarity rarity, int lightEmission) {
        if (lightEmission <= 0) {
            return 0L;
        }
        long basePerLight = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getRadiantGleamBasePerLight();
        if (basePerLight <= 0L) {
            return 0L;
        }
        long rarityMultiplier = switch (rarity) {
            case COMMON -> 1L;
            case UNCOMMON -> 4L;
            case RARE -> 16L;
            case EPIC -> 64L;
        };
        return (long) lightEmission * basePerLight * rarityMultiplier;
    }

    // ==================== Air Harvesting (200-tick cycle, identical to Sky Stone /
    // Astral Dust) ====================

    public static Optional<AirHarvestOutput> resolveAirHarvest(ServerLevel level, BlockPos hostPos,
            BlockPos targetPos) {
        if (!level.isInWorldBounds(targetPos) || !level.isLoaded(targetPos)) {
            return Optional.empty();
        }
        if (!level.getBlockState(targetPos).isAir()) {
            return Optional.empty();
        }

        Holder<Biome> biome = level.getBiome(targetPos);
        int hostY = hostPos.getY();
        int maxBuildHeight = level.getMaxBuildHeight();

        // 1. Abyssal Dread: Deep Dark (high yield) or Soul Sand Valley (low yield)
        if (biome.is(Biomes.DEEP_DARK)) {
            long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getAbyssalDreadDeepDarkYield();
            return yield > 0L ? Optional.of(new AirHarvestOutput(SakuraMemorialKey.ABYSSAL_DREAD, yield))
                    : Optional.empty();
        }
        if (biome.is(Biomes.SOUL_SAND_VALLEY)) {
            long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getAbyssalDreadSoulSandValleyYield();
            return yield > 0L ? Optional.of(new AirHarvestOutput(SakuraMemorialKey.ABYSSAL_DREAD, yield))
                    : Optional.empty();
        }

        // 2. Ethereal Haze: Mountain biomes (#minecraft:is_mountain or #c:is_mountain),
        // Y > 128 && Y < maxBuildHeight - 1
        boolean isMountain = biome.is(BiomeTags.IS_MOUNTAIN) || biome.is(C_IS_MOUNTAIN);
        if (isMountainAirEligible(isMountain, hostY, maxBuildHeight)) {
            long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getEtherealHazeAirYield();
            return yield > 0L ? Optional.of(new AirHarvestOutput(SakuraMemorialKey.ETHEREAL_HAZE, yield))
                    : Optional.empty();
        }

        // 3. Blight Ichor: Swamp biomes (#c:is_swamp), Y > seaLevel && Y <
        // maxBuildHeight - 1
        boolean isSwamp = biome.is(C_IS_SWAMP) || biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP);
        @SuppressWarnings("deprecation")
        int seaLevel = level.getSeaLevel();
        if (isSwampAirEligible(isSwamp, hostY, seaLevel, maxBuildHeight)) {
            long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getBlightIchorAirYield();
            return yield > 0L ? Optional.of(new AirHarvestOutput(SakuraMemorialKey.BLIGHT_ICHOR, yield))
                    : Optional.empty();
        }

        return Optional.empty();
    }

    /**
     * Same biome and Y-level rules as {@link #resolveAirHarvest}, evaluated at the Sakura Starbreaker's
     * own position without requiring the machine's block position itself to be air.
     */
    public static Optional<AirHarvestOutput> resolveStarbreakerAirHarvest(ServerLevel level, BlockPos machinePos) {
        return resolveStarbreakerAirHarvest(level, machinePos, java.util.List.of(), java.util.List.of());
    }

    /**
     * Same biome and Y-level rules as {@link #resolveAirHarvest}, evaluated at the Sakura Starbreaker's
     * own position with optional sampled Biome Card and Height Card overrides.
     */
    public static Optional<AirHarvestOutput> resolveStarbreakerAirHarvest(
            ServerLevel level,
            BlockPos machinePos,
            java.util.List<ResourceLocation> overrideBiomes,
            java.util.List<com.sakurarina.sakuramemorial.item.ModDataComponents.EnvironmentCardData> overrideHeights
    ) {
        if (!level.isInWorldBounds(machinePos) || !level.isLoaded(machinePos)) {
            return Optional.empty();
        }
        java.util.List<Holder<Biome>> candidateBiomes;
        if (overrideBiomes != null && !overrideBiomes.isEmpty()) {
            candidateBiomes = new java.util.ArrayList<>(overrideBiomes.size());
            var lookup = level.registryAccess().lookupOrThrow(Registries.BIOME);
            for (ResourceLocation biomeId : overrideBiomes) {
                lookup.get(net.minecraft.resources.ResourceKey.create(Registries.BIOME, biomeId))
                        .ifPresent(candidateBiomes::add);
            }
            if (candidateBiomes.isEmpty()) {
                return Optional.empty();
            }
        } else {
            candidateBiomes = java.util.List.of(level.getBiome(machinePos));
        }

        int hostY = machinePos.getY();
        int maxBuildHeight = level.getMaxBuildHeight();
        @SuppressWarnings("deprecation")
        int seaLevel = level.getSeaLevel();

        boolean hasHeightOverride = overrideHeights != null && !overrideHeights.isEmpty();
        boolean mountainHeightOk;
        boolean swampHeightOk;
        if (hasHeightOverride) {
            boolean mOk = false;
            boolean sOk = false;
            for (var h : overrideHeights) {
                if (!h.topBuildLayer() && h.yLevel() > 128) {
                    mOk = true;
                }
                if (!h.topBuildLayer() && h.yLevel() > seaLevel) {
                    sOk = true;
                }
            }
            mountainHeightOk = mOk;
            swampHeightOk = sOk;
        } else {
            mountainHeightOk = isMountainAirEligible(true, hostY, maxBuildHeight);
            swampHeightOk = isSwampAirEligible(true, hostY, seaLevel, maxBuildHeight);
        }

        for (Holder<Biome> biome : candidateBiomes) {
            if (biome.is(Biomes.DEEP_DARK)) {
                long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getAbyssalDreadDeepDarkYield();
                return yield > 0L ? Optional.of(new AirHarvestOutput(SakuraMemorialKey.ABYSSAL_DREAD, yield))
                        : Optional.empty();
            }
            if (biome.is(Biomes.SOUL_SAND_VALLEY)) {
                long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                        .getAbyssalDreadSoulSandValleyYield();
                return yield > 0L ? Optional.of(new AirHarvestOutput(SakuraMemorialKey.ABYSSAL_DREAD, yield))
                        : Optional.empty();
            }

            boolean isMountain = biome.is(BiomeTags.IS_MOUNTAIN) || biome.is(C_IS_MOUNTAIN);
            if (isMountain && mountainHeightOk) {
                long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getEtherealHazeAirYield();
                return yield > 0L ? Optional.of(new AirHarvestOutput(SakuraMemorialKey.ETHEREAL_HAZE, yield))
                        : Optional.empty();
            }

            boolean isSwamp = biome.is(C_IS_SWAMP) || biome.is(Biomes.SWAMP) || biome.is(Biomes.MANGROVE_SWAMP);
            if (isSwamp && swampHeightOk) {
                long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getBlightIchorAirYield();
                return yield > 0L ? Optional.of(new AirHarvestOutput(SakuraMemorialKey.BLIGHT_ICHOR, yield))
                        : Optional.empty();
            }
        }

        return Optional.empty();
    }

    // ==================== Block & Fluid Harvesting (Vanilla Annihilation Plane
    // cycle) ====================

    public static Optional<BlockHarvestOutput> resolveBlockOrFluidHarvest(
            ServerLevel level,
            BlockPos targetPos,
            BlockState state) {
        return resolveBlockOrFluidHarvest(level, targetPos, state, java.util.List.of());
    }

    public static Optional<BlockHarvestOutput> resolveBlockOrFluidHarvest(
            ServerLevel level,
            BlockPos targetPos,
            BlockState state,
            java.util.List<Holder<Biome>> extraBiomes) {
        if (state.isAir()) {
            return Optional.empty();
        }

        FluidState fluidState = state.getFluidState();
        Fluid fluid = fluidState.getType();

        // 1. Liquid Experience (#c:experience / #forge:experience / known compat XP
        // fluids) -> Chrono Echo
        if (fluid != Fluids.EMPTY && fluidState.isSource() && ExperienceCostHelper.isExperienceFluid(fluid)) {
            if (isFluidBlacklisted(fluid)) {
                return Optional.empty();
            }
            long chronoYield = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getChronoEchoPerXpSourceBlock();
            return chronoYield > 0L
                    ? Optional.of(new BlockHarvestOutput(SakuraMemorialKey.CHRONO_ECHO, chronoYield, true))
                    : Optional.empty();
        }

        Holder<Biome> biome = level.getBiome(targetPos);
        boolean isColdBiome = biome.is(C_IS_COLD);
        boolean isFlowerForest = biome.is(Biomes.FLOWER_FOREST);
        if (extraBiomes != null && !extraBiomes.isEmpty()) {
            for (Holder<Biome> extra : extraBiomes) {
                if (extra.is(C_IS_COLD)) {
                    isColdBiome = true;
                }
                if (extra.is(Biomes.FLOWER_FOREST)) {
                    isFlowerForest = true;
                }
            }
        }

        // 2. Weeping Rime: Cold biomes (#c:is_cold) facing coolants, snow block, ice
        // variants, or Glacial Prism Block
        if (isColdBiome) {
            if (fluid != Fluids.EMPTY && fluidState.isSource() && !isFluidBlacklisted(fluid)) {
                long coolantYield = resolveCoolantWeepingRimeYield(fluid);
                if (coolantYield > 0L) {
                    return Optional.of(new BlockHarvestOutput(SakuraMemorialKey.WEEPING_RIME, coolantYield, true));
                }
            }
            if (state.getFluidState().isEmpty()) {
                long coldBlockYield = resolveColdBlockWeepingRimeYield(state);
                if (coldBlockYield > 0L) {
                    return Optional.of(new BlockHarvestOutput(SakuraMemorialKey.WEEPING_RIME, coldBlockYield, false));
                }
            }
        }

        // 3. Vitality Prima: Flower Forest facing flowers, saplings, or leaves
        // (strictly excludes logs)
        if (isFlowerForest && state.getFluidState().isEmpty()) {
            if (!state.is(BlockTags.LOGS)) {
                if (state.is(BlockTags.FLOWERS)) {
                    long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                            .getVitalityPrimaFlowerYield();
                    return yield > 0L
                            ? Optional.of(new BlockHarvestOutput(SakuraMemorialKey.VITALITY_PRIMA, yield, false))
                            : Optional.empty();
                }
                if (state.is(BlockTags.SAPLINGS)) {
                    long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                            .getVitalityPrimaSaplingYield();
                    return yield > 0L
                            ? Optional.of(new BlockHarvestOutput(SakuraMemorialKey.VITALITY_PRIMA, yield, false))
                            : Optional.empty();
                }
                if (state.is(BlockTags.LEAVES)) {
                    long yield = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                            .getVitalityPrimaLeavesYield();
                    return yield > 0L
                            ? Optional.of(new BlockHarvestOutput(SakuraMemorialKey.VITALITY_PRIMA, yield, false))
                            : Optional.empty();
                }
            }
        }

        // 4. Radiant Gleam: Any biome, any non-SakuraMemorial light-emitting block
        // (lightEmission > 0)
        if (state.getFluidState().isEmpty()) {
            ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            if (!SakuraMemorial.MOD_ID.equals(blockId.getNamespace())) {
                int light = state.getLightEmission(level, targetPos);
                if (light > 0) {
                    Item blockItem = state.getBlock().asItem();
                    if (blockItem != Items.AIR) {
                        Rarity rarity = blockItem.getDefaultInstance().getRarity();
                        long yield = computeRadiantGleamYield(rarity, light);
                        if (yield > 0L) {
                            return Optional.of(new BlockHarvestOutput(SakuraMemorialKey.RADIANT_GLEAM, yield, false));
                        }
                    }
                }
            }
        }

        return Optional.empty();
    }

    public static long computeWeepingRimeYieldFromMultiplier(double coolantMultiplier) {
        long base = com.sakurarina.sakuramemorial.config.SakuraServerConfig.getWeepingRimePerCoolantMultiplier();
        if (base <= 0L || !Double.isFinite(coolantMultiplier) || coolantMultiplier <= 0.0) {
            return 0L;
        }
        return Math.max(1L, Math.round(coolantMultiplier * (double) base));
    }

    public static long resolveCoolantWeepingRimeYield(Fluid fluid) {
        var spec = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper
                .resolveWeepingRimeFluidCoolantSpec(fluid);
        if (spec == null) {
            return 0L;
        }
        return computeWeepingRimeYieldFromMultiplier(spec.multiplier());
    }

    public static long resolveColdBlockWeepingRimeYield(BlockState state) {
        Block block = state.getBlock();
        // 1. Block-form Powder Snow -> uses Powder Snow fluid coolant efficiency
        if (block == Blocks.POWDER_SNOW) {
            var spec = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper
                    .resolveCoolantSpec(ModFluids.POWDER_SNOW.source().get());
            double mult = spec != null ? spec.multiplier() : 4.0;
            return computeWeepingRimeYieldFromMultiplier(mult);
        }
        // 2. Snow layers -> single-layer solid coolant yield * layers (1..8)
        if (block == Blocks.SNOW) {
            var spec = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper
                    .resolveSolidCoolantSpec(Items.SNOW);
            if (spec == null) {
                return 0L;
            }
            long perLayer = computeWeepingRimeYieldFromMultiplier(spec.multiplier());
            int layers = state.hasProperty(SnowLayerBlock.LAYERS) ? state.getValue(SnowLayerBlock.LAYERS) : 1;
            return perLayer * Math.max(1, layers);
        }
        // 3. Any solid coolant block registered in AstralSpireFuelHelper
        Item blockItem = block.asItem();
        if (blockItem != Items.AIR) {
            var spec = com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper
                    .resolveSolidCoolantSpec(blockItem);
            if (spec != null) {
                return computeWeepingRimeYieldFromMultiplier(spec.multiplier());
            }
        }
        return 0L;
    }

    public static PickupStrategy.Result tryBlockOrFluidHarvest(
            ServerLevel level,
            BlockPos targetPos,
            Direction planeOppositeSide,
            @Nullable UUID ownerUuid,
            IEnergySource energySource,
            PickupSink sink) {
        if (!com.sakurarina.sakuramemorial.config.SakuraServerConfig.isAnnihilationEnableNonAirHarvest()) {
            return PickupStrategy.Result.CANT_PICKUP;
        }
        if (!level.isInWorldBounds(targetPos) || !level.isLoaded(targetPos)) {
            return PickupStrategy.Result.CANT_PICKUP;
        }

        BlockState state = level.getBlockState(targetPos);
        Optional<BlockHarvestOutput> opt = resolveBlockOrFluidHarvest(level, targetPos, state);
        if (opt.isEmpty()) {
            return PickupStrategy.Result.CANT_PICKUP;
        }
        BlockHarvestOutput output = opt.get();

        var fakePlayer = Platform.getFakePlayer(level, ownerUuid);
        if (!level.mayInteract(fakePlayer, targetPos)) {
            return PickupStrategy.Result.CANT_PICKUP;
        }

        // Verify storage can accept the entire AE Key output BEFORE touching the world
        long simInserted = sink.insert(output.key(), output.amount(), Actionable.SIMULATE);
        if (simInserted < output.amount()) {
            return PickupStrategy.Result.CANT_STORE;
        }

        if (output.isFluid()) {
            boolean consumed = consumeFluidSource(level, targetPos, state, fakePlayer);
            if (!consumed) {
                return PickupStrategy.Result.CANT_PICKUP;
            }
            sink.insert(output.key(), output.amount(), Actionable.MODULATE);
            AppEng.instance().sendToAllNearExcept(
                    null, targetPos.getX(), targetPos.getY(), targetPos.getZ(), 64, level,
                    new BlockTransitionEffectPacket(targetPos, state, planeOppositeSide,
                            BlockTransitionEffectPacket.SoundMode.FLUID));
            return PickupStrategy.Result.PICKED_UP;
        }

        // Solid / non-fluid block harvesting
        if (ItemPickupStrategy.isBlockBlacklisted(state.getBlock())) {
            return PickupStrategy.Result.CANT_PICKUP;
        }
        float hardness = state.getDestroySpeed(level, targetPos);
        if (hardness < 0.0F) {
            return PickupStrategy.Result.CANT_PICKUP;
        }

        float requiredPower = Math.max(1.0F, 1.0F + hardness);
        double simPower = energySource.extractAEPower(requiredPower, Actionable.SIMULATE, PowerMultiplier.CONFIG);
        if (simPower <= requiredPower - 0.1) {
            return PickupStrategy.Result.CANT_STORE;
        }

        if (!consumeBlockWithoutDrops(level, targetPos, state, fakePlayer)) {
            return PickupStrategy.Result.CANT_PICKUP;
        }

        energySource.extractAEPower(requiredPower, Actionable.MODULATE, PowerMultiplier.CONFIG);
        sink.insert(output.key(), output.amount(), Actionable.MODULATE);
        AppEng.instance().sendToAllNearExcept(
                null, targetPos.getX(), targetPos.getY(), targetPos.getZ(), 64, level,
                new BlockTransitionEffectPacket(targetPos, state, planeOppositeSide,
                        BlockTransitionEffectPacket.SoundMode.NONE));
        return PickupStrategy.Result.PICKED_UP;
    }

    private static boolean consumeFluidSource(
            ServerLevel level,
            BlockPos targetPos,
            BlockState state,
            net.minecraft.world.entity.player.Player fakePlayer) {
        if (state.getBlock() instanceof BucketPickup bucketPickup) {
            var picked = bucketPickup.pickupBlock(fakePlayer, level, targetPos, state);
            if (!picked.isEmpty()) {
                return true;
            }
            // Some modded fluid blocks may clear the source even if returning empty
            return !level.getFluidState(targetPos).isSource();
        }
        if (state.getBlock() instanceof LiquidBlock) {
            return level.setBlock(targetPos, Blocks.AIR.defaultBlockState(),
                    Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
        }
        return false;
    }

    private static boolean consumeBlockWithoutDrops(
            ServerLevel level,
            BlockPos targetPos,
            BlockState state,
            net.minecraft.world.entity.player.Player fakePlayer) {
        // Handle double-tall plants (e.g. Rose Bush, Peony, Lilac, Sunflower) cleanly
        // so the paired half drops nothing
        if (state.hasProperty(DoublePlantBlock.HALF)) {
            BlockPos otherPos = state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.LOWER
                    ? targetPos.above()
                    : targetPos.below();
            if (level.isInWorldBounds(otherPos) && level.isLoaded(otherPos)
                    && level.getBlockState(otherPos).is(state.getBlock())
                    && level.mayInteract(fakePlayer, otherPos)) {
                level.setBlock(
                        otherPos,
                        Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
        return level.setBlock(
                targetPos,
                Blocks.AIR.defaultBlockState(),
                Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
    }

    private static boolean isFluidBlacklisted(Fluid fluid) {
        return BuiltInRegistries.FLUID.wrapAsHolder(fluid).is(AETags.ANNIHILATION_PLANE_FLUID_BLACKLIST);
    }
}
