package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SomniumPlanisphereControllerBlock;
import com.sakurarina.sakuramemorial.block.SomniumPlanisphereUnitBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reusable 4-direction rotatable multiblock blueprint and runtime validator for the endgame
 * <b>Somnium Planisphere</b> (織夢星盤):
 * <ul>
 *   <li>Exact dimensions: <b>45 wide (X: -22..+22) × 27 high (Y: 0..26) × 45 deep (Z: -22..+22)</b></li>
 *   <li>Controller centered at {@code (0, 4, 0)} with solid plinth underneath (no hidden quantum ring).</li>
 *   <li>Adjacent core slots {@code (-1, 4, 0)} and {@code (+1, 4, 0)} accept
 *       <b>Parallel Unit / Thread Unit / Blank Unit</b>; front corners hold
 *       <b>Link Unit</b> {@code (+1, 4, -1)} [required] and <b>Anchor Unit</b> {@code (-1, 4, -1)} [optional].</li>
 *   <li>Inner celestial ring ({@code ty = 8..13}) strictly accepts <b>Storage Units or Blank Units</b>.</li>
 *   <li>All {@code sakura_pearl_*} blocks replaced with the {@code sakura_crystal_*} series.</li>
 *   <li>Storage rule: T6/T7 strictly mutually exclusive; T1–T5 stacked total must be strictly less than
 *       1× next-tier single-unit capacity of the highest present tier (no per-tier cap).</li>
 * </ul>
 */
public final class SomniumPlanisphereBlueprint {

    public static final String ROLE_STRUCTURE = "structure";
    /**
     * Delicate curved equatorial rings &amp; meridian arcs that can be selectively hidden and replaced
     * by high-precision textured 3D astronomical machinery when the machine's Custom 3D toggle is ON.
     * The sanctuary base, 4 cardinal pylons, controller, and all functional/storage units remain
     * 100% solid and visible!
     */
    public static final String ROLE_PRECISION_SHELL = "precision_shell";
    public static final String ROLE_CONTROLLER = "controller";
    public static final String ROLE_LINK_UNIT = "link_unit";
    public static final String ROLE_ANCHOR_UNIT = "anchor_unit";
    public static final String ROLE_CORE_UNIT_SLOT = "core_unit_slot";
    public static final String ROLE_STORAGE_SLOT = "storage_slot";
    public static final String ROLE_VFX_AIR = "vfx_air";

    public static final int SIZE = 47;
    public static final int HEIGHT = 44;
    public static final int HALF = 23;

    /** Template coordinates of Controller: Central Floating Star-Skiff hovering above (0, 1, 0) Star-Pool. */
    public static final int CONTROLLER_TY = 5;
    public static final int CONTROLLER_CZ = 0;

    /** Legacy pre-rework Controller origins preserved for Dreamwand one-click dismantle compatibility. */
    private static final int OLD_V5_CONTROLLER_TY = 5;
    private static final int OLD_V5_CONTROLLER_CZ = -19;
    private static final int OLD_V4_CONTROLLER_TY = 1;
    private static final int OLD_V4_CONTROLLER_CZ = -21;
    private static final int LEGACY_CONTROLLER_TY = 4;
    private static final int LEGACY_CONTROLLER_CZ = 0;

    /** Expected fixed slot counts for verification (Scale S: 16 inner + 48 outer = 64, 1:3 ratio). */
    public static final int EXPECTED_CORE_SLOTS = 8;
    public static final int EXPECTED_INNER_STORAGE_SLOTS = 16;
    public static final int EXPECTED_OUTER_NICHE_SLOTS = 48;
    public static final int EXPECTED_STORAGE_SLOTS = EXPECTED_INNER_STORAGE_SLOTS + EXPECTED_OUTER_NICHE_SLOTS;

    /** 8 interchangeable Core Unit slots flanking the 4 Cross Star-Bridge entrances on the 2F Oculus Ring Deck (D4 symmetric). */
    public static final int[][] CORE_SLOT_OFFSETS = {
            {-2, 5, -6}, {2, 5, -6},
            {6, 5, -2}, {6, 5, 2},
            {2, 5, 6}, {-2, 5, 6},
            {-6, 5, 2}, {-6, 5, -2}
    };

    /** 16 inner Hollow Oculus Ring lotus-calyx storage pedestal template coords (ty = 5, 4 per quadrant, D4 symmetric). */
    public static final int[][] INNER_PEDESTAL_OFFSETS = {
            {3, 5, 8}, {8, 5, 3}, {5, 5, 7}, {7, 5, 5},
            {-3, 5, 8}, {-8, 5, 3}, {-5, 5, 7}, {-7, 5, 5},
            {3, 5, -8}, {8, 5, -3}, {5, 5, -7}, {7, 5, -5},
            {-3, 5, -8}, {-8, 5, -3}, {-5, 5, -7}, {-7, 5, -5}
    };

    /** Canonical (+X, +Z) quadrant 12 outer twin-niche slots (ty = 4, mirrored ×4 = 48 slots total). */
    public static final int[][] OUTER_NICHE_QUADRANT = {
            {20, 5}, {20, 6},
            {19, 9}, {19, 10},
            {16, 13}, {16, 14},
            {14, 16}, {13, 16},
            {10, 19}, {9, 19},
            {6, 20}, {5, 20}
    };

    /** Returns true if template coordinate (cx, ty, cz) belongs to the 16 inner lotus-calyx pedestals. */
    public static boolean isInnerPedestalSlot(int cx, int ty, int cz) {
        return ty == 5 && Math.hypot(cx, cz) < 12.0;
    }

    /** Local offset from Controller (0, 0, 0) to the floating clockwork gear wheel &amp; 3A star spire center (cx=0, ty=26, cz=0). */
    public static final BlockPos CORE_CENTER_LOCAL =
            new BlockPos(0, 26 - CONTROLLER_TY, -CONTROLLER_CZ); // (0, +21, +19)

    // Locked v4 analytical Bezier arch geometry (shared 1:1 between voxel blueprint & smooth 3D model)
    public static final double[] ARCH_R = {19.6, 22.2, 17.2, 6.2};
    public static final double[] ARCH_Y = {0.4, 11.5, 24.8, 30.0};

    public static double bezier3(double[] p, double t) {
        double u = 1.0 - t;
        return u * u * u * p[0] + 3.0 * u * u * t * p[1] + 3.0 * u * t * t * p[2] + t * t * t * p[3];
    }

    public static double bezier3Deriv(double[] p, double t) {
        double u = 1.0 - t;
        return 3.0 * u * u * (p[1] - p[0]) + 6.0 * u * t * (p[2] - p[1]) + 3.0 * t * t * (p[3] - p[2]);
    }

    public static double archWidth(double t) {
        return 2.05 * Math.pow(1.0 - t, 1.18) + 0.50;
    }

    public static double archThick(double t) {
        return 1.52 * Math.pow(1.0 - t, 1.12) + 0.38;
    }

    public record ValidationResult(
            MultiblockBlueprint.Status status,
            @Nullable BlockPos failedWorldPos,
            @Nullable Component failureReason,
            @Nullable BlockPos linkUnitPos,
            @Nullable BlockPos anchorUnitPos,
            List<BlockPos> ignoreComponentUnitPositions,
            List<BlockPos> allFunctionalUnitPositions,
            BigInteger totalStorageBytes,
            boolean infiniteStorage,
            boolean genesisStorage,
            SomniumPlanisphereTier highestStorageTier,
            int storageUnitCount,
            SomniumPlanisphereTier parallelTier,
            boolean unlimitedThreads
    ) {
        public static ValidationResult unloaded() {
            return new ValidationResult(
                    MultiblockBlueprint.Status.UNLOADED, null, null, null, null,
                    List.of(), List.of(), BigInteger.ZERO, false, false, SomniumPlanisphereTier.NONE, 0,
                    SomniumPlanisphereTier.NONE, false
            );
        }

        public static ValidationResult invalid(@Nullable BlockPos pos, Component reason) {
            return new ValidationResult(
                    MultiblockBlueprint.Status.INVALID, pos, reason, null, null,
                    List.of(), List.of(), BigInteger.ZERO, false, false, SomniumPlanisphereTier.NONE, 0,
                    SomniumPlanisphereTier.NONE, false
            );
        }
    }

    private static volatile MultiblockBlueprint cachedBlueprint;
    private static volatile MultiblockBlueprint cachedLegacyV5CenterV3Blueprint;
    private static volatile MultiblockBlueprint cachedLegacyV5CenterV2Blueprint;
    private static volatile MultiblockBlueprint cachedLegacyV5NorthBlueprint;
    private static volatile MultiblockBlueprint cachedLegacyV4Blueprint;
    private static volatile MultiblockBlueprint cachedLegacyBlueprint;
    private static volatile Set<Block> cachedWallCtmBlocks;

    private SomniumPlanisphereBlueprint() {
    }

    public static MultiblockBlueprint get() {
        MultiblockBlueprint bp = cachedBlueprint;
        if (bp == null) {
            synchronized (SomniumPlanisphereBlueprint.class) {
                bp = cachedBlueprint;
                if (bp == null) {
                    bp = buildBlueprint();
                    cachedBlueprint = bp;
                }
            }
        }
        return bp;
    }

    /**
     * Preserved v3 central-skiff 47×44×47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV5CenterV3Blueprint() {
        MultiblockBlueprint bp = cachedLegacyV5CenterV3Blueprint;
        if (bp == null) {
            synchronized (SomniumPlanisphereBlueprint.class) {
                bp = cachedLegacyV5CenterV3Blueprint;
                if (bp == null) {
                    bp = buildLegacyV5CenterV3Blueprint();
                    cachedLegacyV5CenterV3Blueprint = bp;
                }
            }
        }
        return bp;
    }

    /**
     * Preserved v2 central-skiff 47×44×47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV5CenterV2Blueprint() {
        MultiblockBlueprint bp = cachedLegacyV5CenterV2Blueprint;
        if (bp == null) {
            synchronized (SomniumPlanisphereBlueprint.class) {
                bp = cachedLegacyV5CenterV2Blueprint;
                if (bp == null) {
                    bp = buildLegacyV5CenterV2Blueprint();
                    cachedLegacyV5CenterV2Blueprint = bp;
                }
            }
        }
        return bp;
    }

    /**
     * Preserved v1 North-bastion 47×44×47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV5NorthBlueprint() {
        MultiblockBlueprint bp = cachedLegacyV5NorthBlueprint;
        if (bp == null) {
            synchronized (SomniumPlanisphereBlueprint.class) {
                bp = cachedLegacyV5NorthBlueprint;
                if (bp == null) {
                    bp = buildLegacyV5NorthBlueprint();
                    cachedLegacyV5NorthBlueprint = bp;
                }
            }
        }
        return bp;
    }

    /**
     * Preserved pre-rework 43×35×43 (v4) blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV4Blueprint() {
        MultiblockBlueprint bp = cachedLegacyV4Blueprint;
        if (bp == null) {
            synchronized (SomniumPlanisphereBlueprint.class) {
                bp = cachedLegacyV4Blueprint;
                if (bp == null) {
                    bp = buildLegacyV4Blueprint();
                    cachedLegacyV4Blueprint = bp;
                }
            }
        }
        return bp;
    }

    /**
     * Returns all preserved legacy blueprints for Dreamwand one-click dismantle compatibility.
     */
    public static List<MultiblockBlueprint> getLegacyBlueprints() {
        return List.of(getLegacyV5CenterV3Blueprint(), getLegacyV5CenterV2Blueprint(), getLegacyV5NorthBlueprint(), getLegacyV4Blueprint(), getLegacyBlueprint());
    }

    /**
     * Preserved pre-rework 45×27×45 blueprint used strictly by Dreamwand one-click dismantle
     * so existing saves can cleanly dismantle old Somnium Planisphere structures without manual mining.
     */
    public static MultiblockBlueprint getLegacyBlueprint() {
        MultiblockBlueprint bp = cachedLegacyBlueprint;
        if (bp == null) {
            synchronized (SomniumPlanisphereBlueprint.class) {
                bp = cachedLegacyBlueprint;
                if (bp == null) {
                    bp = buildLegacyBlueprint();
                    cachedLegacyBlueprint = bp;
                }
            }
        }
        return bp;
    }

    public static Set<Block> getWallCtmBlockSet() {
        Set<Block> set = cachedWallCtmBlocks;
        if (set == null) {
            Set<Block> built = new LinkedHashSet<>();
            built.add(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get());
            built.add(ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get());
            for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
                Block b = kind.getBlockOrNull();
                if (b != null) {
                    built.add(b);
                }
            }
            set = Set.copyOf(built);
            cachedWallCtmBlocks = set;
        }
        return set;
    }

    private static BlockState crystalStairs(Direction facing, Half half) {
        return ModBlocks.SAKURA_CRYSTAL_STAIRS.get().defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half);
    }

    private static BlockState astralStairs(Direction facing, Half half) {
        return ModBlocks.ASTRAL_STAIRS.get().defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half);
    }

    private static BlockState connectedWall(Block wallBlk, boolean n, boolean s, boolean e, boolean w) {
        boolean straightNS = n && s && !e && !w;
        boolean straightEW = !n && !s && e && w;
        return wallBlk.defaultBlockState()
                .setValue(WallBlock.NORTH_WALL, n ? WallSide.LOW : WallSide.NONE)
                .setValue(WallBlock.SOUTH_WALL, s ? WallSide.LOW : WallSide.NONE)
                .setValue(WallBlock.EAST_WALL, e ? WallSide.LOW : WallSide.NONE)
                .setValue(WallBlock.WEST_WALL, w ? WallSide.LOW : WallSide.NONE)
                .setValue(WallBlock.UP, !(straightNS || straightEW));
    }

    private static boolean inSomniumV2Ground(int cx, int cz) {
        double r = Math.hypot(cx, cz);
        return r <= 22.4 || (Math.abs(cx) <= 3 && Math.abs(cz) <= 23) || (Math.abs(cz) <= 3 && Math.abs(cx) <= 23);
    }

    private static boolean inOculusHole(int cx, int cz) {
        return inOctagon(cx, cz, 3, 5);
    }

    private static boolean isOculusInnerRim(int cx, int cz) {
        if (inOculusHole(cx, cz)) return false;
        return inOculusHole(cx + 1, cz) || inOculusHole(cx - 1, cz)
                || inOculusHole(cx, cz + 1) || inOculusHole(cx, cz - 1);
    }

    private static BlockState crystalSlab(SlabType type) {
        return ModBlocks.SAKURA_CRYSTAL_SLAB.get().defaultBlockState()
                .setValue(SlabBlock.TYPE, type);
    }

    private static BlockState astralSlab(SlabType type) {
        return ModBlocks.ASTRAL_SLAB.get().defaultBlockState()
                .setValue(SlabBlock.TYPE, type);
    }

    private static BlockState crystalPillar(Direction.Axis axis) {
        return ModBlocks.SAKURA_CRYSTAL_PILLAR.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static BlockState astralPillar(Direction.Axis axis) {
        return ModBlocks.ASTRAL_PILLAR.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static boolean inOctagon(int cx, int cz, int radius, int diagSum) {
        int ax = Math.abs(cx);
        int az = Math.abs(cz);
        return ax <= radius && az <= radius && (ax + az) <= diagSum;
    }

    private static boolean onOctagonRim(int cx, int cz, int radius, int diagSum) {
        int ax = Math.abs(cx);
        int az = Math.abs(cz);
        return inOctagon(cx, cz, radius, diagSum)
                && (ax == radius || az == radius || (ax + az) == diagSum);
    }

    private static MultiblockBlueprint buildBlueprint() {
        Block casing = ModBlocks.SOMNIUM_PLANISPHERE_CASING.get();
        Block controller = ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get();
        Block blankUnit = ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.SOMNIUM_PLANISPHERE_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.SOMNIUM_PLANISPHERE_ANCHOR_UNIT.get();

        Block sakuraRiuri = ModBlocks.SAKURA_RIURI.get();
        Block memorialBlock = ModBlocks.SAKURA_MEMORIAL_BLOCK.get();
        Block crystalBlock = ModBlocks.SAKURA_CRYSTAL_BLOCK.get();
        Block galvanizedCrystal = ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get();
        Block enlightenedAstral = ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get();
        Block astralBlock = ModBlocks.ASTRAL_BLOCK.get();
        Block astralTiles = ModBlocks.ASTRAL_TILES.get();
        Block amethystBlock = Blocks.AMETHYST_BLOCK;
        Block cryingObsidian = Blocks.CRYING_OBSIDIAN;

        BlockState crystalSlabBot = crystalSlab(SlabType.BOTTOM);
        BlockState astralSlabBot = astralSlab(SlabType.BOTTOM);
        BlockState astralPillarY = astralPillar(Direction.Axis.Y);
        Block astralWallBlk = ModBlocks.ASTRAL_WALL.get();
        Block crystalWallBlk = ModBlocks.SAKURA_CRYSTAL_WALL.get();

        // Storage / Ignore-Component slots (16 inner lotus pedestals + 48 outer parapet niches = 64 interchangeable slots)
        Set<Block> allowedStorageUnits = new LinkedHashSet<>();
        allowedStorageUnits.add(blankUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.STORAGE
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.IGNORE_COMPONENT) {
                Block unitBlk = kind.getBlockOrNull();
                if (unitBlk != null) {
                    allowedStorageUnits.add(unitBlk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherStorageSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedStorageUnits,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot")
        );

        // 8 interchangeable core unit slots flanking the 4 Cross Star-Bridge entrances on the 2F Oculus Ring Deck
        Set<Block> allowedCoreUnits = new LinkedHashSet<>();
        allowedCoreUnits.add(blankUnit);
        allowedCoreUnits.add(casing);
        allowedCoreUnits.add(linkUnit);
        allowedCoreUnits.add(anchorUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.PARALLEL
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.THREAD) {
                Block unitBlk = kind.getBlockOrNull();
                if (unitBlk != null) {
                    allowedCoreUnits.add(unitBlk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherCoreUnitSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedCoreUnits,
                casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("somnium_planisphere");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // Collect all 48 outer twin-slot niche coordinates across 4 quadrants
        Set<Long> outerNicheSet = new LinkedHashSet<>();
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int[] p : OUTER_NICHE_QUADRANT) {
                    outerNicheSet.add(BlockPos.asLong(sx * p[0], 4, sz * p[1]));
                }
            }
        }

        // =====================================================================
        // 1. SOLID 47×47 GROUND FOUNDATION (ty = 0, ZERO exposed astral_tiles on ANY perimeter edge!)
        // =====================================================================
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inSomniumV2Ground(cx, cz)) continue;
                double r = Math.hypot(cx, cz);
                boolean exposedEdge = r >= 20.0
                        || !inSomniumV2Ground(cx + 1, cz)
                        || !inSomniumV2Ground(cx - 1, cz)
                        || !inSomniumV2Ground(cx, cz + 1)
                        || !inSomniumV2Ground(cx, cz - 1);
                putBlock.accept(new int[]{cx, 0, cz}, exposedEdge ? casing : astralTiles);
            }
        }

        // =====================================================================
        // 2. SUNKEN C-STYLE NEBULA-PURPLE 8-POINTED STAR-COMPASS FLOOR & (0,0) STAR-POOL (ty = 1, 0 glass!)
        // =====================================================================
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                double r = Math.hypot(cx, cz);
                if (r > 17.6) continue;
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (r <= 1.4) {
                    putBlock.accept(new int[]{cx, 1, cz}, memorialBlock);
                } else if (r <= 2.9) {
                    putBlock.accept(new int[]{cx, 1, cz}, ((cx + cz) & 1) == 0 ? amethystBlock : galvanizedCrystal);
                } else if (r <= 4.3) {
                    putBlock.accept(new int[]{cx, 1, cz}, ((cx * cz) & 1) == 0 ? cryingObsidian : astralBlock);
                } else if (r <= 5.3) {
                    putBlock.accept(new int[]{cx, 1, cz}, enlightenedAstral);
                    putState.accept(new int[]{cx, 2, cz}, crystalSlabBot);
                } else {
                    boolean goldLine = (ax == 0 || az == 0 || ax == az
                            || Math.abs(r - 11.0) < 0.52 || Math.abs(r - 16.0) < 0.52);
                    if (goldLine) {
                        putBlock.accept(new int[]{cx, 1, cz}, enlightenedAstral);
                    } else {
                        int tx = Math.floorDiv(cx + 1, 3);
                        int tz = Math.floorDiv(cz + 1, 3);
                        putBlock.accept(new int[]{cx, 1, cz}, ((tx + tz) & 1) == 0 ? astralTiles : astralBlock);
                    }
                }
            }
        }

        // =====================================================================
        // 3. OUTER CURVED GALLERY WALKWAY (ty = 1..3, 17.6 < r < 21.45) & LOW PARAPET (ty = 1..5, r >= 21.45)
        //    ZERO protruding non-niche filler blocks inside r < 21.45 so all 48 twin niches stay 100% clear!
        // =====================================================================
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                double r = Math.hypot(cx, cz);
                if (r <= 17.6 || r > 22.4) continue;
                if (ax < 4 || az < 4) continue; // cardinal bridges/bastions handled below

                long key = BlockPos.asLong(cx, 4, cz);
                boolean isOuterNiche = outerNicheSet.contains(key);
                boolean isCornerPilaster = (ax == 15 && az == 15);
                if (r < 21.45 && !isOuterNiche && !isCornerPilaster) {
                    // Solid walkable terrace rising to ty = 3 (top y = 4.0)
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                    putBlock.accept(new int[]{cx, 2, cz}, astralTiles);
                    boolean rim = r < 18.4;
                    putBlock.accept(new int[]{cx, 3, cz}, rim ? enlightenedAstral : astralTiles);
                } else {
                    // Solid outer parapet base (ty = 1..3) ensuring every ty = 4 slot rests on solid blocks
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                    putBlock.accept(new int[]{cx, 2, cz}, casing);
                    putBlock.accept(new int[]{cx, 3, cz}, casing);
                    if (isOuterNiche) {
                        b.set(cx, 4 - CONTROLLER_TY, cz - CONTROLLER_CZ, matcherStorageSlot, ROLE_STORAGE_SLOT);
                    } else if (isCornerPilaster) {
                        putBlock.accept(new int[]{cx, 4, cz}, enlightenedAstral);
                        putBlock.accept(new int[]{cx, 5, cz}, enlightenedAstral);
                    } else {
                        putBlock.accept(new int[]{cx, 4, cz}, casing);
                    }
                    // Low sleek coping slab at ty = 5 along outer parapet drum (not overwriting corner pilaster)
                    if (!isCornerPilaster && r <= 22.25) {
                        putState.accept(new int[]{cx, 5, cz}, astralSlabBot);
                    }
                }
            }
        }
        // Explicitly back every outer niche slot (ensure 100% solid backing block at ty = 4 even near r = 22.4 edge)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int[] p : OUTER_NICHE_QUADRANT) {
                    int nx = sx * p[0];
                    int nz = sz * p[1];
                    int bx = p[0] >= p[1] ? nx + sx : nx;
                    int bz = p[1] > p[0] ? nz + sz : nz;
                    if (!b.has(bx, 4 - CONTROLLER_TY, bz - CONTROLLER_CZ)) {
                        putBlock.accept(new int[]{bx, 0, bz}, casing);
                        putBlock.accept(new int[]{bx, 1, bz}, casing);
                        putBlock.accept(new int[]{bx, 2, bz}, casing);
                        putBlock.accept(new int[]{bx, 3, bz}, casing);
                        putBlock.accept(new int[]{bx, 4, bz}, casing);
                    }
                }
            }
        }

        // 4 Clean Unobstructed Diagonal Corner Staircases descending ty = 3 -> 1 (0 head-bonk overhead!)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                Direction faceX = sx > 0 ? Direction.EAST : Direction.WEST;
                Direction faceZ = sz > 0 ? Direction.SOUTH : Direction.NORTH;
                // Quadrant-exact outer corner shape for the rising convex step facing away from (0,0)
                StairsShape outerCornerShape = (sx * sz > 0) ? StairsShape.OUTER_RIGHT : StairsShape.OUTER_LEFT;
                BlockState cornerStair = crystalStairs(faceZ, Half.BOTTOM).setValue(StairBlock.SHAPE, outerCornerShape);

                // Upper landing tiles cleanly tied into ty = 3 outer walkway
                for (int[] lp : new int[][]{{14, 12}, {14, 13}, {13, 14}, {12, 14}}) {
                    putBlock.accept(new int[]{sx * lp[0], 1, sz * lp[1]}, casing);
                    putBlock.accept(new int[]{sx * lp[0], 2, sz * lp[1]}, casing);
                    putBlock.accept(new int[]{sx * lp[0], 3, sz * lp[1]}, astralTiles);
                }
                // Upper flight at ty = 3 (backed by solid casing at ty = 1..2)
                for (int[] sp : new int[][]{{13, 12}, {12, 13}, {13, 13}}) {
                    putBlock.accept(new int[]{sx * sp[0], 1, sz * sp[1]}, casing);
                    putBlock.accept(new int[]{sx * sp[0], 2, sz * sp[1]}, casing);
                }
                putState.accept(new int[]{sx * 13, 3, sz * 12}, crystalStairs(faceX, Half.BOTTOM));
                putState.accept(new int[]{sx * 12, 3, sz * 13}, crystalStairs(faceZ, Half.BOTTOM));
                putState.accept(new int[]{sx * 13, 3, sz * 13}, cornerStair);

                // Lower flight at ty = 2 (backed by solid casing at ty = 1, 100% open air at ty = 3..4)
                for (int[] sp : new int[][]{{12, 11}, {11, 12}, {12, 12}}) {
                    putBlock.accept(new int[]{sx * sp[0], 1, sz * sp[1]}, casing);
                }
                putState.accept(new int[]{sx * 12, 2, sz * 11}, crystalStairs(faceX, Half.BOTTOM));
                putState.accept(new int[]{sx * 11, 2, sz * 12}, crystalStairs(faceZ, Half.BOTTOM));
                putState.accept(new int[]{sx * 12, 2, sz * 12}, cornerStair);

                // Flanking low golden cheek curbs & golden entry tile on sunken plaza
                putBlock.accept(new int[]{sx * 13, 1, sz * 11}, casing);
                putBlock.accept(new int[]{sx * 13, 2, sz * 11}, enlightenedAstral);
                putBlock.accept(new int[]{sx * 11, 1, sz * 13}, casing);
                putBlock.accept(new int[]{sx * 11, 2, sz * 13}, enlightenedAstral);
                putBlock.accept(new int[]{sx * 11, 1, sz * 11}, enlightenedAstral);
            }
        }

        // =====================================================================
        // 4. FOUR SYMMETRIC CARDINAL ENTRANCE STAIRS (ty = 0..4 GROUND-FLUSH), BASTIONS & ARCHED BRIDGES
        // =====================================================================
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            int dx = dir.getStepX();
            int dz = dir.getStepZ();
            int px = -dz; // perpendicular X
            int pz = dx;  // perpendicular Z
            Direction inwardFacing = dir.getOpposite();
            boolean bridgeAlongZ = (dz != 0);

            // Ground-flush 5-step grand entrance staircase (dist = 23 -> 19, rising ty = 0 -> 4, ZERO jump!)
            for (int step = 0; step < 5; step++) {
                int dist = 23 - step;
                int topY = step;
                for (int w = -2; w <= 2; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    for (int ty = 0; ty < topY; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, casing);
                    }
                    putState.accept(new int[]{x, topY, z}, crystalStairs(inwardFacing, Half.BOTTOM));
                }
                // Flanking stair cheek walls at |w| == 3 (rising 1 block above each stair step: ty = 0..step+1)
                int wallTopY = topY + 1;
                for (int s : new int[]{-3, 3}) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= wallTopY; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, ty == wallTopY ? enlightenedAstral : casing);
                    }
                }
            }

            // Solid 4-way symmetric Bridgehead Bastion Deck (dist = 18, |w| <= 3, fully solid underside ty = 1..3!)
            for (int w = -3; w <= 3; w++) {
                int x = dx * 18 + px * w;
                int z = dz * 18 + pz * w;
                putBlock.accept(new int[]{x, 1, z}, Math.abs(w) == 2 ? enlightenedAstral : casing);
                putState.accept(new int[]{x, 2, z}, Math.abs(w) == 2 ? astralPillarY : astralBlock.defaultBlockState());
                putBlock.accept(new int[]{x, 3, z}, Math.abs(w) == 2 ? enlightenedAstral : (Math.abs(w) == 3 ? casing : astralBlock));
                Block deckBlk = (w == 0) ? enlightenedAstral
                        : (Math.abs(w) == 1 ? astralBlock : crystalBlock);
                putBlock.accept(new int[]{x, 4, z}, deckBlk);
                if (Math.abs(w) == 3) {
                    putBlock.accept(new int[]{x, 5, z}, enlightenedAstral);
                }
            }

            // Arched Cross Star-Bridge (dist = 9..17, |w| <= 2; continuous connected ASTRAL_WALL railings!)
            BlockState bridgeWall = connectedWall(astralWallBlk, bridgeAlongZ, bridgeAlongZ, !bridgeAlongZ, !bridgeAlongZ);
            for (int dist = 9; dist <= 17; dist++) {
                for (int w = -2; w <= 2; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    Block deckBlk = (w == 0) ? enlightenedAstral
                            : (Math.abs(w) == 1 ? astralBlock : crystalBlock);
                    putBlock.accept(new int[]{x, 4, z}, deckBlk);

                    // Continuous connected astral_wall railings including slim end-posts at dist = 10 & 17!
                    if (Math.abs(w) == 2 && dist >= 10) {
                        if (dist == 10) {
                            boolean cn = dir == Direction.NORTH;
                            boolean cs = dir == Direction.SOUTH;
                            boolean ce = dir == Direction.EAST;
                            boolean cw = dir == Direction.WEST;
                            putState.accept(new int[]{x, 5, z}, connectedWall(astralWallBlk, cn, cs, ce, cw));
                        } else if (dist == 17) {
                            boolean cn = inwardFacing == Direction.NORTH;
                            boolean cs = inwardFacing == Direction.SOUTH;
                            boolean ce = inwardFacing == Direction.EAST;
                            boolean cw = inwardFacing == Direction.WEST;
                            putState.accept(new int[]{x, 5, z}, connectedWall(astralWallBlk, cn, cs, ce, cw));
                        } else {
                            putState.accept(new int[]{x, 5, z}, bridgeWall);
                        }
                    }

                    // 2-leg bridge piers strictly at |w| == 2 (dist = 9..10); leave w = -1..+1 ty = 2..3 OPEN AIR (1:1 with 3D vault!)
                    if (dist == 9 || dist == 10) {
                        if (Math.abs(w) == 2) {
                            for (int ty = 1; ty <= 3; ty++) {
                                putBlock.accept(new int[]{x, ty, z}, ty < 3 ? casing : enlightenedAstral);
                            }
                        }
                    } else if (dist == 11 && Math.abs(w) == 2) {
                        putState.accept(new int[]{x, 3, z}, astralStairs(inwardFacing, Half.TOP));
                    } else if (dist == 17 && Math.abs(w) == 2) {
                        putState.accept(new int[]{x, 3, z}, astralStairs(dir, Half.TOP));
                    }
                }
            }
        }

        // =====================================================================
        // 5. HOLLOW CENTRAL OCULUS RING DECK (ty = 4, octagon hole r<=3,5) + 16 LOTUS PEDESTALS + 8 CORE SLOTS
        //    + CONNECTED SAKURA_CRYSTAL_WALL INNER RAILING (ty = 5)
        // =====================================================================
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (inOculusHole(cx, cz) || r > 9.6) continue;
                boolean innerRim = isOculusInnerRim(cx, cz);
                boolean rim = (innerRim || r > 8.9);
                putBlock.accept(new int[]{cx, 4, cz}, rim ? enlightenedAstral : astralBlock);
                if (innerRim) {
                    boolean wn = isOculusInnerRim(cx, cz - 1);
                    boolean ws = isOculusInnerRim(cx, cz + 1);
                    boolean we = isOculusInnerRim(cx + 1, cz);
                    boolean ww = isOculusInnerRim(cx - 1, cz);
                    putState.accept(new int[]{cx, 5, cz}, connectedWall(crystalWallBlk, wn, ws, we, ww));
                }
            }
        }
        // 8 slender colonnade piers supporting the Hollow Oculus Ring Deck (leaving (0,0) star-pool open!)
        int[][] colonnadePiers = {
                {3, 6}, {6, 3}, {-3, 6}, {-6, 3},
                {3, -6}, {6, -3}, {-3, -6}, {-6, -3}
        };
        for (int[] p : colonnadePiers) {
            putBlock.accept(new int[]{p[0], 1, p[1]}, enlightenedAstral);
            putState.accept(new int[]{p[0], 2, p[1]}, astralPillarY);
            putBlock.accept(new int[]{p[0], 3, p[1]}, enlightenedAstral);
            // Subtle astral arch corbels tucked neatly toward neighboring piers at ty = 3
            int sx = p[0] > 0 ? 1 : -1;
            int sz = p[1] > 0 ? 1 : -1;
            if (Math.abs(p[0]) == 3) {
                putState.accept(new int[]{p[0] - sx, 3, p[1]}, astralStairs(sx > 0 ? Direction.EAST : Direction.WEST, Half.TOP));
            } else {
                putState.accept(new int[]{p[0], 3, p[1] - sz}, astralStairs(sz > 0 ? Direction.SOUTH : Direction.NORTH, Half.TOP));
            }
        }
        // 16 Inner Lotus-Calyx Storage Pedestals (ty = 5)
        for (int[] p : INNER_PEDESTAL_OFFSETS) {
            b.set(p[0], p[1] - CONTROLLER_TY, p[2] - CONTROLLER_CZ, matcherStorageSlot, ROLE_STORAGE_SLOT);
        }
        // 8 Interchangeable Core Unit Slots symmetrically flanking the 4 Star-Bridge entrances on the 2F ring
        for (int[] off : CORE_SLOT_OFFSETS) {
            b.set(off[0], off[1] - CONTROLLER_TY, off[2] - CONTROLLER_CZ, matcherCoreUnitSlot, ROLE_CORE_UNIT_SLOT);
        }

        // =====================================================================
        // 5b. CENTRAL FLOATING STAR-SKIFF & CONTROLLER (0, 5, 0)
        //     Hovering directly above (0, 1, 0) Star-Pool; reachable from cardinal inner rim (4.10 < 4.50)!
        // =====================================================================
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(SomniumPlanisphereControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        putState.accept(new int[]{0, 3, 0}, crystalSlab(SlabType.TOP));
        putBlock.accept(new int[]{0, 4, 0}, enlightenedAstral);
        putState.accept(new int[]{1, 4, 0}, crystalStairs(Direction.WEST, Half.TOP));
        putState.accept(new int[]{-1, 4, 0}, crystalStairs(Direction.EAST, Half.TOP));
        putState.accept(new int[]{0, 4, 1}, crystalStairs(Direction.NORTH, Half.TOP));
        putState.accept(new int[]{0, 4, -1}, crystalStairs(Direction.SOUTH, Half.TOP));

        // =====================================================================
        // 6. SUSPENDED SKY CENTERPIECE (ty = 14..43, SINGLE 6-CONNECTED COMPONENT ANCHORED TO (0, 25, 0))
        //    Horizontal Golden Clockwork Planisphere Gear Wheel (R = 15 + teeth 16.2)
        //    + Vertical 3A Sakura-Diamond Spire & Twin Helical Golden Ribbons
        // =====================================================================
        // 6a. Vertical 3A Sakura-Diamond Spire (ty = 14..43)
        for (int ty = 14; ty <= 43; ty++) {
            double rad;
            if (ty <= 25) {
                rad = 2.9 * ((ty - 14.0) / 11.0);
            } else {
                rad = 2.9 * ((43.0 - ty) / 17.0);
            }
            int ri = (int) Math.ceil(rad);
            for (int cx = -ri; cx <= ri; cx++) {
                for (int cz = -ri; cz <= ri; cz++) {
                    double d = Math.abs(cx) + Math.abs(cz); // crisp faceted diamond silhouette
                    if (d <= Math.max(0.0, rad)) {
                        boolean isSpine = (cx == 0 && cz == 0);
                        Block blk = isSpine
                                ? (ty % 3 == 0 ? memorialBlock : galvanizedCrystal)
                                : sakuraRiuri;
                        putBlock.accept(new int[]{cx, ty, cz}, blk);
                    }
                }
            }
        }
        // Twin 6-connected helical golden ribbons wrapping the spire (ty = 17..39, bridged into spire at y=17,25,39)
        for (int arm = 0; arm < 2; arm++) {
            int prevX = 0, prevZ = 0;
            for (int ty = 17; ty <= 39; ty++) {
                double t = (ty - 17.0) / 22.0;
                double ang = arm * Math.PI + t * Math.PI * 3.0;
                double rHelix = 1.6 + 2.1 * Math.sin(t * Math.PI);
                int hx = (int) Math.round(Math.cos(ang) * rHelix);
                int hz = (int) Math.round(Math.sin(ang) * rHelix);
                if (ty == 17) {
                    prevX = hx;
                    prevZ = hz;
                    // Radial bridge into spire
                    for (int s = 0; s <= 4; s++) {
                        putBlock.accept(new int[]{(int) Math.round(hx * s / 4.0), ty, (int) Math.round(hz * s / 4.0)}, enlightenedAstral);
                    }
                } else {
                    while (prevX != hx) {
                        prevX += Integer.compare(hx, prevX);
                        putBlock.accept(new int[]{prevX, ty - 1, prevZ}, enlightenedAstral);
                    }
                    while (prevZ != hz) {
                        prevZ += Integer.compare(hz, prevZ);
                        putBlock.accept(new int[]{prevX, ty - 1, prevZ}, enlightenedAstral);
                    }
                }
                putBlock.accept(new int[]{hx, ty, hz}, enlightenedAstral);
                if (ty == 39) {
                    for (int s = 0; s <= 4; s++) {
                        putBlock.accept(new int[]{(int) Math.round(hx * s / 4.0), ty, (int) Math.round(hz * s / 4.0)}, enlightenedAstral);
                    }
                }
            }
        }

        // 6b. Horizontal Golden Clockwork Planisphere Gear Wheel (ty = 25..26, R = 15.0 + 16 gear teeth out to 16.2)
        for (int cx = -17; cx <= 17; cx++) {
            for (int cz = -17; cz <= 17; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (ax + az <= 2) continue; // Keep Section 6a's central spine (0,25,0) + 12 sakura_riuri diamond crystal glass blocks untouched!
                double r = Math.hypot(cx, cz);
                boolean inHub = (r >= 3.0 && r <= 4.3);
                boolean inMidRing = (r >= 8.2 && r <= 9.5);
                boolean inOuterRing = (r >= 13.4 && r <= 15.1);
                boolean inSpoke = ((r >= 3.1 && r <= 14.8) && (ax == 0 || az == 0 || Math.abs(ax - az) <= 1))
                        || ((r <= 3.1) && (ax == 0 || az == 0));
                boolean inSubGear = false;
                for (int sx : new int[]{-7, 7}) {
                    for (int sz : new int[]{-7, 7}) {
                        double d = Math.hypot(cx - sx, cz - sz);
                        if (d >= 2.0 && d <= 3.1) {
                            inSubGear = true;
                            break;
                        }
                    }
                }
                if (inHub || inMidRing || inOuterRing || inSpoke || inSubGear) {
                    putBlock.accept(new int[]{cx, 25, cz}, enlightenedAstral);
                    if (inOuterRing && r >= 13.8 && r <= 14.7) {
                        putBlock.accept(new int[]{cx, 26, cz}, enlightenedAstral);
                    }
                    if (inHub && r >= 2.5 && r <= 4.1) {
                        putBlock.accept(new int[]{cx, 26, cz}, enlightenedAstral);
                    }
                }
            }
        }
        // 16 radial outer clockwork gear teeth (strictly 6-connected to outer ring at r = 14.8..16.2)
        for (int ti = 0; ti < 16; ti++) {
            double ang = Math.PI * 2.0 * ti / 16.0;
            int tx0 = (int) Math.round(Math.cos(ang) * 14.5);
            int tz0 = (int) Math.round(Math.sin(ang) * 14.5);
            int tx1 = (int) Math.round(Math.cos(ang) * 16.0);
            int tz1 = (int) Math.round(Math.sin(ang) * 16.0);
            int cx_ = tx0, cz_ = tz0;
            putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral);
            while (cx_ != tx1) {
                cx_ += Integer.compare(tx1, cx_);
                putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral);
            }
            while (cz_ != tz1) {
                cz_ += Integer.compare(tz1, cz_);
                putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral);
            }
        }

        // =====================================================================
        // 7. RESERVED VFX AIR ZONE (inside hollow Oculus & around lower spire tip, ty = 6..13)
        // =====================================================================
        MultiblockBlueprint.BlockMatcher matcherVfxAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.multiblock.expected.vfx_air")
        );
        for (int ty = 6; ty <= 13; ty++) {
            for (int cx = -5; cx <= 5; cx++) {
                for (int cz = -5; cz <= 5; cz++) {
                    if (Math.hypot(cx, cz) <= 4.8 && !b.has(cx, ty - CONTROLLER_TY, cz - CONTROLLER_CZ)) {
                        b.set(cx, ty - CONTROLLER_TY, cz - CONTROLLER_CZ, matcherVfxAir, ROLE_VFX_AIR);
                    }
                }
            }
        }

        return b.build();
    }

    /**
     * Exact v3 central-skiff 47×44×47 blueprint preserved strictly for Dreamwand one-click dismantle compatibility.
     */
    private static MultiblockBlueprint buildLegacyV5CenterV3Blueprint() {
        Block casing = ModBlocks.SOMNIUM_PLANISPHERE_CASING.get();
        Block controller = ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get();
        Block blankUnit = ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.SOMNIUM_PLANISPHERE_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.SOMNIUM_PLANISPHERE_ANCHOR_UNIT.get();
        Block sakuraRiuri = ModBlocks.SAKURA_RIURI.get();
        Block memorialBlock = ModBlocks.SAKURA_MEMORIAL_BLOCK.get();
        Block crystalBlock = ModBlocks.SAKURA_CRYSTAL_BLOCK.get();
        Block galvanizedCrystal = ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get();
        Block enlightenedAstral = ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get();
        Block astralBlock = ModBlocks.ASTRAL_BLOCK.get();
        Block astralTiles = ModBlocks.ASTRAL_TILES.get();
        Block amethystBlock = Blocks.AMETHYST_BLOCK;
        Block cryingObsidian = Blocks.CRYING_OBSIDIAN;
        BlockState crystalSlabBot = crystalSlab(SlabType.BOTTOM);
        BlockState astralSlabBot = astralSlab(SlabType.BOTTOM);
        BlockState astralPillarY = astralPillar(Direction.Axis.Y);
        Block astralWallBlk = ModBlocks.ASTRAL_WALL.get();
        Block crystalWallBlk = ModBlocks.SAKURA_CRYSTAL_WALL.get();

        Set<Block> allowedStorageUnits = new LinkedHashSet<>();
        allowedStorageUnits.add(blankUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.STORAGE
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.IGNORE_COMPONENT) {
                Block u = kind.getBlockOrNull();
                if (u != null) allowedStorageUnits.add(u);
            }
        }
        MultiblockBlueprint.BlockMatcher matcherStorageSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedStorageUnits, blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot"));

        Set<Block> allowedCoreUnits = new LinkedHashSet<>();
        allowedCoreUnits.add(blankUnit);
        allowedCoreUnits.add(casing);
        allowedCoreUnits.add(linkUnit);
        allowedCoreUnits.add(anchorUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.PARALLEL
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.THREAD) {
                Block u = kind.getBlockOrNull();
                if (u != null) allowedCoreUnits.add(u);
            }
        }
        MultiblockBlueprint.BlockMatcher matcherCoreUnitSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedCoreUnits, casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot"));

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("somnium_planisphere_legacy_v5_center_v3");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        Set<Long> outerNicheSet = new LinkedHashSet<>();
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int[] p : OUTER_NICHE_QUADRANT) outerNicheSet.add(BlockPos.asLong(sx * p[0], 4, sz * p[1]));
            }
        }
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inSomniumV2Ground(cx, cz)) continue;
                boolean edge = Math.hypot(cx, cz) >= 20.0 || !inSomniumV2Ground(cx + 1, cz) || !inSomniumV2Ground(cx - 1, cz)
                        || !inSomniumV2Ground(cx, cz + 1) || !inSomniumV2Ground(cx, cz - 1);
                putBlock.accept(new int[]{cx, 0, cz}, edge ? casing : astralTiles);
            }
        }
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                double r = Math.hypot(cx, cz);
                if (r > 17.6) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                if (r <= 1.4) putBlock.accept(new int[]{cx, 1, cz}, memorialBlock);
                else if (r <= 2.9) putBlock.accept(new int[]{cx, 1, cz}, ((cx + cz) & 1) == 0 ? amethystBlock : galvanizedCrystal);
                else if (r <= 4.3) putBlock.accept(new int[]{cx, 1, cz}, ((cx * cz) & 1) == 0 ? cryingObsidian : astralBlock);
                else if (r <= 5.3) { putBlock.accept(new int[]{cx, 1, cz}, enlightenedAstral); putState.accept(new int[]{cx, 2, cz}, crystalSlabBot); }
                else {
                    boolean gold = (ax == 0 || az == 0 || ax == az || Math.abs(r - 11.0) < 0.52 || Math.abs(r - 16.0) < 0.52);
                    putBlock.accept(new int[]{cx, 1, cz}, gold ? enlightenedAstral : (((Math.floorDiv(cx + 1, 3) + Math.floorDiv(cz + 1, 3)) & 1) == 0 ? astralTiles : astralBlock));
                }
            }
        }
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                int ax = Math.abs(cx), az = Math.abs(cz);
                double r = Math.hypot(cx, cz);
                if (r <= 17.6 || r > 22.4 || ax < 4 || az < 4) continue;
                boolean isOuterNiche = outerNicheSet.contains(BlockPos.asLong(cx, 4, cz));
                boolean isCornerPilaster = (ax == 15 && az == 15);
                if (r < 21.45 && !isOuterNiche && !isCornerPilaster) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                    putBlock.accept(new int[]{cx, 2, cz}, astralTiles);
                    putBlock.accept(new int[]{cx, 3, cz}, r < 18.4 ? enlightenedAstral : astralTiles);
                } else {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                    putBlock.accept(new int[]{cx, 2, cz}, casing);
                    putBlock.accept(new int[]{cx, 3, cz}, casing);
                    if (isOuterNiche) b.set(cx, 4 - CONTROLLER_TY, cz - CONTROLLER_CZ, matcherStorageSlot, ROLE_STORAGE_SLOT);
                    else if (isCornerPilaster) {
                        putBlock.accept(new int[]{cx, 4, cz}, enlightenedAstral);
                        putBlock.accept(new int[]{cx, 5, cz}, enlightenedAstral);
                    } else putBlock.accept(new int[]{cx, 4, cz}, casing);
                    if (!isCornerPilaster && r <= 22.25) putState.accept(new int[]{cx, 5, cz}, astralSlabBot);
                }
            }
        }
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int[] p : OUTER_NICHE_QUADRANT) {
                    int nx = sx * p[0], nz = sz * p[1];
                    int bx = p[0] >= p[1] ? nx + sx : nx, bz = p[1] > p[0] ? nz + sz : nz;
                    if (!b.has(bx, 4 - CONTROLLER_TY, bz - CONTROLLER_CZ)) {
                        for (int ty = 0; ty <= 4; ty++) putBlock.accept(new int[]{bx, ty, bz}, casing);
                    }
                }
                Direction fx = sx > 0 ? Direction.EAST : Direction.WEST, fz = sz > 0 ? Direction.SOUTH : Direction.NORTH;
                BlockState cs = crystalStairs(fz, Half.BOTTOM).setValue(StairBlock.SHAPE, (sx * sz > 0) ? StairsShape.OUTER_RIGHT : StairsShape.OUTER_LEFT);
                for (int[] lp : new int[][]{{14, 12}, {14, 13}, {13, 14}, {12, 14}}) { putBlock.accept(new int[]{sx * lp[0], 1, sz * lp[1]}, casing); putBlock.accept(new int[]{sx * lp[0], 2, sz * lp[1]}, casing); putBlock.accept(new int[]{sx * lp[0], 3, sz * lp[1]}, astralTiles); }
                for (int[] sp : new int[][]{{13, 12}, {12, 13}, {13, 13}}) { putBlock.accept(new int[]{sx * sp[0], 1, sz * sp[1]}, casing); putBlock.accept(new int[]{sx * sp[0], 2, sz * sp[1]}, casing); }
                putState.accept(new int[]{sx * 13, 3, sz * 12}, crystalStairs(fx, Half.BOTTOM)); putState.accept(new int[]{sx * 12, 3, sz * 13}, crystalStairs(fz, Half.BOTTOM)); putState.accept(new int[]{sx * 13, 3, sz * 13}, cs);
                for (int[] sp : new int[][]{{12, 11}, {11, 12}, {12, 12}}) putBlock.accept(new int[]{sx * sp[0], 1, sz * sp[1]}, casing);
                putState.accept(new int[]{sx * 12, 2, sz * 11}, crystalStairs(fx, Half.BOTTOM)); putState.accept(new int[]{sx * 11, 2, sz * 12}, crystalStairs(fz, Half.BOTTOM)); putState.accept(new int[]{sx * 12, 2, sz * 12}, cs);
                putBlock.accept(new int[]{sx * 13, 1, sz * 11}, casing); putBlock.accept(new int[]{sx * 13, 2, sz * 11}, enlightenedAstral);
                putBlock.accept(new int[]{sx * 11, 1, sz * 13}, casing); putBlock.accept(new int[]{sx * 11, 2, sz * 13}, enlightenedAstral);
                putBlock.accept(new int[]{sx * 11, 1, sz * 11}, enlightenedAstral);
            }
        }
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            int dx = dir.getStepX(), dz = dir.getStepZ(), px = -dz, pz = dx;
            Direction inF = dir.getOpposite();
            boolean alongZ = (dz != 0);
            for (int step = 0; step < 5; step++) {
                int dist = 23 - step;
                for (int w = -2; w <= 2; w++) {
                    int x = dx * dist + px * w, z = dz * dist + pz * w;
                    for (int ty = 0; ty < step; ty++) putBlock.accept(new int[]{x, ty, z}, casing);
                    putState.accept(new int[]{x, step, z}, crystalStairs(inF, Half.BOTTOM));
                }
                for (int s : new int[]{-3, 3}) {
                    int x = dx * dist + px * s, z = dz * dist + pz * s;
                    for (int ty = 0; ty <= step; ty++) putBlock.accept(new int[]{x, ty, z}, ty == step ? enlightenedAstral : casing);
                }
            }
            for (int w = -3; w <= 3; w++) {
                int x = dx * 18 + px * w, z = dz * 18 + pz * w;
                putBlock.accept(new int[]{x, 1, z}, Math.abs(w) == 2 ? enlightenedAstral : casing);
                putState.accept(new int[]{x, 2, z}, Math.abs(w) == 2 ? astralPillarY : astralBlock.defaultBlockState());
                putBlock.accept(new int[]{x, 3, z}, Math.abs(w) == 2 ? enlightenedAstral : (Math.abs(w) == 3 ? casing : astralBlock));
                putBlock.accept(new int[]{x, 4, z}, w == 0 ? enlightenedAstral : (Math.abs(w) == 1 ? astralBlock : crystalBlock));
                if (Math.abs(w) == 3) putBlock.accept(new int[]{x, 5, z}, enlightenedAstral);
            }
            BlockState bw = connectedWall(astralWallBlk, alongZ, alongZ, !alongZ, !alongZ);
            for (int dist = 9; dist <= 17; dist++) {
                for (int w = -2; w <= 2; w++) {
                    int x = dx * dist + px * w, z = dz * dist + pz * w;
                    putBlock.accept(new int[]{x, 4, z}, w == 0 ? enlightenedAstral : (Math.abs(w) == 1 ? astralBlock : crystalBlock));
                    if (Math.abs(w) == 2 && dist >= 10) {
                        if (dist == 10) putState.accept(new int[]{x, 5, z}, connectedWall(astralWallBlk, dir == Direction.NORTH, dir == Direction.SOUTH, dir == Direction.EAST, dir == Direction.WEST));
                        else if (dist == 17) putState.accept(new int[]{x, 5, z}, connectedWall(astralWallBlk, inF == Direction.NORTH, inF == Direction.SOUTH, inF == Direction.EAST, inF == Direction.WEST));
                        else putState.accept(new int[]{x, 5, z}, bw);
                    }
                    if (dist == 9 || dist == 10) {
                        if (Math.abs(w) == 2) {
                            for (int ty = 1; ty <= 3; ty++) putBlock.accept(new int[]{x, ty, z}, ty < 3 ? casing : enlightenedAstral);
                        }
                    } else if (dist == 11 && Math.abs(w) == 2) putState.accept(new int[]{x, 3, z}, astralStairs(inF, Half.TOP));
                    else if (dist == 17 && Math.abs(w) == 2) putState.accept(new int[]{x, 3, z}, astralStairs(dir, Half.TOP));
                }
            }
        }
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (inOculusHole(cx, cz) || r > 9.6) continue;
                boolean ir = isOculusInnerRim(cx, cz);
                putBlock.accept(new int[]{cx, 4, cz}, (ir || r > 8.9) ? enlightenedAstral : astralBlock);
                if (ir) putState.accept(new int[]{cx, 5, cz}, connectedWall(crystalWallBlk, isOculusInnerRim(cx, cz - 1), isOculusInnerRim(cx, cz + 1), isOculusInnerRim(cx + 1, cz), isOculusInnerRim(cx - 1, cz)));
            }
        }
        for (int[] p : new int[][]{{3, 6}, {6, 3}, {-3, 6}, {-6, 3}, {3, -6}, {6, -3}, {-3, -6}, {-6, -3}}) {
            putBlock.accept(new int[]{p[0], 1, p[1]}, enlightenedAstral);
            putState.accept(new int[]{p[0], 2, p[1]}, astralPillarY);
            putBlock.accept(new int[]{p[0], 3, p[1]}, enlightenedAstral);
            int sx = p[0] > 0 ? 1 : -1, sz = p[1] > 0 ? 1 : -1;
            if (Math.abs(p[0]) == 3) putState.accept(new int[]{p[0] - sx, 3, p[1]}, astralStairs(sx > 0 ? Direction.EAST : Direction.WEST, Half.TOP));
            else putState.accept(new int[]{p[0], 3, p[1] - sz}, astralStairs(sz > 0 ? Direction.SOUTH : Direction.NORTH, Half.TOP));
        }
        for (int[] p : INNER_PEDESTAL_OFFSETS) b.set(p[0], p[1] - CONTROLLER_TY, p[2] - CONTROLLER_CZ, matcherStorageSlot, ROLE_STORAGE_SLOT);
        for (int[] off : CORE_SLOT_OFFSETS) b.set(off[0], off[1] - CONTROLLER_TY, off[2] - CONTROLLER_CZ, matcherCoreUnitSlot, ROLE_CORE_UNIT_SLOT);
        b.setState(0, 0, 0, controller.defaultBlockState().setValue(SomniumPlanisphereControllerBlock.FACING, Direction.NORTH), ROLE_CONTROLLER);
        putState.accept(new int[]{0, 3, 0}, crystalSlab(SlabType.TOP));
        putBlock.accept(new int[]{0, 4, 0}, enlightenedAstral);
        putState.accept(new int[]{1, 4, 0}, crystalStairs(Direction.WEST, Half.TOP)); putState.accept(new int[]{-1, 4, 0}, crystalStairs(Direction.EAST, Half.TOP));
        putState.accept(new int[]{0, 4, 1}, crystalStairs(Direction.NORTH, Half.TOP)); putState.accept(new int[]{0, 4, -1}, crystalStairs(Direction.SOUTH, Half.TOP));
        for (int ty = 14; ty <= 43; ty++) {
            double rad = ty <= 25 ? 2.9 * ((ty - 14.0) / 11.0) : 2.9 * ((43.0 - ty) / 17.0);
            int ri = (int) Math.ceil(rad);
            for (int cx = -ri; cx <= ri; cx++) for (int cz = -ri; cz <= ri; cz++) if (Math.abs(cx) + Math.abs(cz) <= Math.max(0.0, rad))
                putBlock.accept(new int[]{cx, ty, cz}, (cx == 0 && cz == 0) ? (ty % 3 == 0 ? memorialBlock : galvanizedCrystal) : sakuraRiuri);
        }
        for (int arm = 0; arm < 2; arm++) {
            int px = 0, pz = 0;
            for (int ty = 17; ty <= 39; ty++) {
                double t = (ty - 17.0) / 22.0, ang = arm * Math.PI + t * Math.PI * 3.0, rh = 1.6 + 2.1 * Math.sin(t * Math.PI);
                int hx = (int) Math.round(Math.cos(ang) * rh), hz = (int) Math.round(Math.sin(ang) * rh);
                if (ty == 17) { px = hx; pz = hz; for (int s = 0; s <= 4; s++) putBlock.accept(new int[]{(int) Math.round(hx * s / 4.0), ty, (int) Math.round(hz * s / 4.0)}, enlightenedAstral); }
                else { while (px != hx) { px += Integer.compare(hx, px); putBlock.accept(new int[]{px, ty - 1, pz}, enlightenedAstral); } while (pz != hz) { pz += Integer.compare(hz, pz); putBlock.accept(new int[]{px, ty - 1, pz}, enlightenedAstral); } }
                putBlock.accept(new int[]{hx, ty, hz}, enlightenedAstral);
                if (ty == 39) for (int s = 0; s <= 4; s++) putBlock.accept(new int[]{(int) Math.round(hx * s / 4.0), ty, (int) Math.round(hz * s / 4.0)}, enlightenedAstral);
            }
        }
        for (int cx = -17; cx <= 17; cx++) {
            for (int cz = -17; cz <= 17; cz++) {
                double r = Math.hypot(cx, cz);
                int ax = Math.abs(cx), az = Math.abs(cz);
                boolean ih = r >= 3.0 && r <= 4.3, im = r >= 8.2 && r <= 9.5, io = r >= 13.4 && r <= 15.1;
                boolean isp = ((r >= 3.1 && r <= 14.8) && (ax == 0 || az == 0 || Math.abs(ax - az) <= 1)) || ((r <= 3.1) && (ax == 0 || az == 0));
                boolean isg = false;
                for (int sx : new int[]{-7, 7}) for (int sz : new int[]{-7, 7}) { double d = Math.hypot(cx - sx, cz - sz); if (d >= 2.0 && d <= 3.1) isg = true; }
                if (ih || im || io || isp || isg) {
                    putBlock.accept(new int[]{cx, 25, cz}, enlightenedAstral);
                    if (io && r >= 13.8 && r <= 14.7) putBlock.accept(new int[]{cx, 26, cz}, enlightenedAstral);
                    if (ih && r >= 2.5 && r <= 4.1) putBlock.accept(new int[]{cx, 26, cz}, enlightenedAstral);
                }
            }
        }
        for (int ti = 0; ti < 16; ti++) {
            double ang = Math.PI * 2.0 * ti / 16.0;
            int tx0 = (int) Math.round(Math.cos(ang) * 14.5), tz0 = (int) Math.round(Math.sin(ang) * 14.5), tx1 = (int) Math.round(Math.cos(ang) * 16.0), tz1 = (int) Math.round(Math.sin(ang) * 16.0);
            int cx_ = tx0, cz_ = tz0; putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral);
            while (cx_ != tx1) { cx_ += Integer.compare(tx1, cx_); putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral); }
            while (cz_ != tz1) { cz_ += Integer.compare(tz1, cz_); putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral); }
        }
        return b.build();
    }

    /**
     * Exact v2 central-skiff 47×44×47 blueprint preserved strictly for Dreamwand one-click dismantle compatibility.
     */
    private static MultiblockBlueprint buildLegacyV5CenterV2Blueprint() {
        Block casing = ModBlocks.SOMNIUM_PLANISPHERE_CASING.get();
        Block controller = ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get();
        Block blankUnit = ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.SOMNIUM_PLANISPHERE_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.SOMNIUM_PLANISPHERE_ANCHOR_UNIT.get();
        Block sakuraRiuri = ModBlocks.SAKURA_RIURI.get();
        Block memorialBlock = ModBlocks.SAKURA_MEMORIAL_BLOCK.get();
        Block crystalBlock = ModBlocks.SAKURA_CRYSTAL_BLOCK.get();
        Block galvanizedCrystal = ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get();
        Block enlightenedAstral = ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get();
        Block astralBlock = ModBlocks.ASTRAL_BLOCK.get();
        Block astralTiles = ModBlocks.ASTRAL_TILES.get();
        Block astralWallBlk = ModBlocks.ASTRAL_WALL.get();
        Block crystalWallBlk = ModBlocks.SAKURA_CRYSTAL_WALL.get();
        BlockState crystalSlabBot = crystalSlab(SlabType.BOTTOM);
        BlockState astralSlabBot = astralSlab(SlabType.BOTTOM);
        BlockState astralPillarY = astralPillar(Direction.Axis.Y);

        Set<Block> allowedStorageUnits = new LinkedHashSet<>();
        allowedStorageUnits.add(blankUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.STORAGE
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.IGNORE_COMPONENT) {
                Block u = kind.getBlockOrNull();
                if (u != null) allowedStorageUnits.add(u);
            }
        }
        MultiblockBlueprint.BlockMatcher matcherStorageSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedStorageUnits, blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot"));

        Set<Block> allowedCoreUnits = new LinkedHashSet<>();
        allowedCoreUnits.add(blankUnit);
        allowedCoreUnits.add(casing);
        allowedCoreUnits.add(linkUnit);
        allowedCoreUnits.add(anchorUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.PARALLEL
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.THREAD) {
                Block u = kind.getBlockOrNull();
                if (u != null) allowedCoreUnits.add(u);
            }
        }
        MultiblockBlueprint.BlockMatcher matcherCoreUnitSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedCoreUnits, casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot"));

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("somnium_planisphere_legacy_v5_center_v2");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) -> b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) -> b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        Set<Long> outerNicheSet = new LinkedHashSet<>();
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int[] p : OUTER_NICHE_QUADRANT) outerNicheSet.add(BlockPos.asLong(sx * p[0], 4, sz * p[1]));
            }
        }
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inSomniumV2Ground(cx, cz)) continue;
                boolean edge = Math.hypot(cx, cz) >= 20.0 || !inSomniumV2Ground(cx + 1, cz) || !inSomniumV2Ground(cx - 1, cz)
                        || !inSomniumV2Ground(cx, cz + 1) || !inSomniumV2Ground(cx, cz - 1);
                putBlock.accept(new int[]{cx, 0, cz}, edge ? casing : astralTiles);
            }
        }
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                double r = Math.hypot(cx, cz);
                if (r > 17.6) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                if (r <= 1.4) putBlock.accept(new int[]{cx, 1, cz}, memorialBlock);
                else if (r <= 2.9) putBlock.accept(new int[]{cx, 1, cz}, ((cx + cz) & 1) == 0 ? Blocks.AMETHYST_BLOCK : galvanizedCrystal);
                else if (r <= 4.3) putBlock.accept(new int[]{cx, 1, cz}, ((cx * cz) & 1) == 0 ? Blocks.CRYING_OBSIDIAN : astralBlock);
                else if (r <= 5.3) { putBlock.accept(new int[]{cx, 1, cz}, enlightenedAstral); putState.accept(new int[]{cx, 2, cz}, crystalSlabBot); }
                else {
                    boolean gold = (ax == 0 || az == 0 || ax == az || Math.abs(r - 11.0) < 0.52 || Math.abs(r - 16.0) < 0.52);
                    putBlock.accept(new int[]{cx, 1, cz}, gold ? enlightenedAstral : (((Math.floorDiv(cx + 1, 3) + Math.floorDiv(cz + 1, 3)) & 1) == 0 ? astralTiles : astralBlock));
                }
            }
        }
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                int ax = Math.abs(cx), az = Math.abs(cz);
                double r = Math.hypot(cx, cz);
                if (r <= 17.6 || r > 22.4 || ax < 4 || az < 4) continue;
                boolean isOuterNiche = outerNicheSet.contains(BlockPos.asLong(cx, 4, cz));
                if (r <= 20.55 && !isOuterNiche) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                    putBlock.accept(new int[]{cx, 2, cz}, astralTiles);
                    putBlock.accept(new int[]{cx, 3, cz}, r < 18.4 ? enlightenedAstral : astralTiles);
                } else {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                    putBlock.accept(new int[]{cx, 2, cz}, casing);
                    putBlock.accept(new int[]{cx, 3, cz}, casing);
                    if (isOuterNiche) b.set(cx, 4 - CONTROLLER_TY, cz - CONTROLLER_CZ, matcherStorageSlot, ROLE_STORAGE_SLOT);
                    else {
                        boolean pil = (Math.abs(ax - az) <= 1 && r <= 21.6) || (ax == 20 && az == 4) || (ax == 4 && az == 20)
                                || (ax == 20 && az == 7) || (ax == 7 && az == 20) || (ax == 18 && az == 11) || (ax == 11 && az == 18);
                        putBlock.accept(new int[]{cx, 4, cz}, pil ? enlightenedAstral : casing);
                    }
                    if (r >= 20.6 && r <= 22.2) {
                        boolean cap = (ax == 15 && az == 15) || (ax == 20 && az == 4) || (ax == 4 && az == 20);
                        if (cap) putBlock.accept(new int[]{cx, 5, cz}, enlightenedAstral);
                        else putState.accept(new int[]{cx, 5, cz}, astralSlabBot);
                    }
                }
            }
        }
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int[] p : OUTER_NICHE_QUADRANT) {
                    int nx = sx * p[0], nz = sz * p[1];
                    int bx = p[0] >= p[1] ? nx + sx : nx, bz = p[1] > p[0] ? nz + sz : nz;
                    if (!b.has(bx, 4 - CONTROLLER_TY, bz - CONTROLLER_CZ)) {
                        for (int ty = 0; ty <= 4; ty++) putBlock.accept(new int[]{bx, ty, bz}, casing);
                    }
                }
                Direction fx = sx > 0 ? Direction.EAST : Direction.WEST, fz = sz > 0 ? Direction.SOUTH : Direction.NORTH;
                BlockState cs = crystalStairs(fz, Half.BOTTOM).setValue(StairBlock.SHAPE, (sx * sz > 0) ? StairsShape.OUTER_RIGHT : StairsShape.OUTER_LEFT);
                for (int[] lp : new int[][]{{14, 12}, {14, 13}, {13, 14}, {12, 14}}) { putBlock.accept(new int[]{sx * lp[0], 1, sz * lp[1]}, casing); putBlock.accept(new int[]{sx * lp[0], 2, sz * lp[1]}, casing); putBlock.accept(new int[]{sx * lp[0], 3, sz * lp[1]}, astralTiles); }
                for (int[] sp : new int[][]{{13, 12}, {12, 13}, {13, 13}}) { putBlock.accept(new int[]{sx * sp[0], 1, sz * sp[1]}, casing); putBlock.accept(new int[]{sx * sp[0], 2, sz * sp[1]}, casing); }
                putState.accept(new int[]{sx * 13, 3, sz * 12}, crystalStairs(fx, Half.BOTTOM)); putState.accept(new int[]{sx * 12, 3, sz * 13}, crystalStairs(fz, Half.BOTTOM)); putState.accept(new int[]{sx * 13, 3, sz * 13}, cs);
                for (int[] sp : new int[][]{{12, 11}, {11, 12}, {12, 12}}) putBlock.accept(new int[]{sx * sp[0], 1, sz * sp[1]}, casing);
                putState.accept(new int[]{sx * 12, 2, sz * 11}, crystalStairs(fx, Half.BOTTOM)); putState.accept(new int[]{sx * 11, 2, sz * 12}, crystalStairs(fz, Half.BOTTOM)); putState.accept(new int[]{sx * 12, 2, sz * 12}, cs);
                putBlock.accept(new int[]{sx * 13, 1, sz * 11}, casing); putBlock.accept(new int[]{sx * 13, 2, sz * 11}, enlightenedAstral);
                putBlock.accept(new int[]{sx * 11, 1, sz * 13}, casing); putBlock.accept(new int[]{sx * 11, 2, sz * 13}, enlightenedAstral);
                putBlock.accept(new int[]{sx * 11, 1, sz * 11}, enlightenedAstral);
            }
        }
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            int dx = dir.getStepX(), dz = dir.getStepZ(), px = -dz, pz = dx;
            Direction inF = dir.getOpposite();
            boolean alongZ = (dz != 0);
            for (int step = 0; step < 5; step++) {
                int dist = 23 - step;
                for (int w = -2; w <= 2; w++) {
                    int x = dx * dist + px * w, z = dz * dist + pz * w;
                    for (int ty = 0; ty < step; ty++) putBlock.accept(new int[]{x, ty, z}, casing);
                    putState.accept(new int[]{x, step, z}, crystalStairs(inF, Half.BOTTOM));
                }
                for (int s : new int[]{-3, 3}) {
                    int x = dx * dist + px * s, z = dz * dist + pz * s;
                    for (int ty = 0; ty <= step; ty++) putBlock.accept(new int[]{x, ty, z}, ty == step ? enlightenedAstral : casing);
                }
            }
            for (int w = -3; w <= 3; w++) {
                int x = dx * 18 + px * w, z = dz * 18 + pz * w;
                putBlock.accept(new int[]{x, 1, z}, Math.abs(w) == 2 ? enlightenedAstral : casing);
                putState.accept(new int[]{x, 2, z}, Math.abs(w) == 2 ? astralPillarY : astralBlock.defaultBlockState());
                putBlock.accept(new int[]{x, 3, z}, Math.abs(w) == 2 ? enlightenedAstral : (Math.abs(w) == 3 ? casing : astralBlock));
                putBlock.accept(new int[]{x, 4, z}, w == 0 ? enlightenedAstral : (Math.abs(w) == 1 ? astralBlock : crystalBlock));
                if (Math.abs(w) == 3) putBlock.accept(new int[]{x, 5, z}, enlightenedAstral);
            }
            BlockState bw = connectedWall(astralWallBlk, alongZ, alongZ, !alongZ, !alongZ);
            for (int dist = 9; dist <= 17; dist++) {
                for (int w = -2; w <= 2; w++) {
                    int x = dx * dist + px * w, z = dz * dist + pz * w;
                    putBlock.accept(new int[]{x, 4, z}, w == 0 ? enlightenedAstral : (Math.abs(w) == 1 ? astralBlock : crystalBlock));
                    if (Math.abs(w) == 2 && dist >= 10) putState.accept(new int[]{x, 5, z}, (dist == 10 || dist == 17) ? enlightenedAstral.defaultBlockState() : bw);
                    if (dist == 9 || dist == 10) {
                        for (int ty = 1; ty <= 3; ty++) putBlock.accept(new int[]{x, ty, z}, (Math.abs(w) == 2 && ty < 3) ? casing : (Math.abs(w) == 2 ? enlightenedAstral : astralBlock));
                    } else if (dist == 11) putState.accept(new int[]{x, 3, z}, astralStairs(inF, Half.TOP));
                    else if (dist == 17) putState.accept(new int[]{x, 3, z}, astralStairs(dir, Half.TOP));
                }
            }
        }
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (inOculusHole(cx, cz) || r > 9.6) continue;
                boolean ir = isOculusInnerRim(cx, cz);
                putBlock.accept(new int[]{cx, 4, cz}, (ir || r > 8.9) ? enlightenedAstral : astralBlock);
                if (ir) putState.accept(new int[]{cx, 5, cz}, connectedWall(crystalWallBlk, isOculusInnerRim(cx, cz - 1), isOculusInnerRim(cx, cz + 1), isOculusInnerRim(cx + 1, cz), isOculusInnerRim(cx - 1, cz)));
            }
        }
        for (int[] p : new int[][]{{3, 6}, {6, 3}, {-3, 6}, {-6, 3}, {3, -6}, {6, -3}, {-3, -6}, {-6, -3}}) {
            putBlock.accept(new int[]{p[0], 1, p[1]}, enlightenedAstral);
            putState.accept(new int[]{p[0], 2, p[1]}, astralPillarY);
            putBlock.accept(new int[]{p[0], 3, p[1]}, enlightenedAstral);
            int sx = p[0] > 0 ? 1 : -1, sz = p[1] > 0 ? 1 : -1;
            if (Math.abs(p[0]) == 3) putState.accept(new int[]{p[0] - sx, 3, p[1]}, astralStairs(sx > 0 ? Direction.EAST : Direction.WEST, Half.TOP));
            else putState.accept(new int[]{p[0], 3, p[1] - sz}, astralStairs(sz > 0 ? Direction.SOUTH : Direction.NORTH, Half.TOP));
        }
        for (int[] p : INNER_PEDESTAL_OFFSETS) b.set(p[0], p[1] - CONTROLLER_TY, p[2] - CONTROLLER_CZ, matcherStorageSlot, ROLE_STORAGE_SLOT);
        for (int[] off : CORE_SLOT_OFFSETS) b.set(off[0], off[1] - CONTROLLER_TY, off[2] - CONTROLLER_CZ, matcherCoreUnitSlot, ROLE_CORE_UNIT_SLOT);
        b.setState(0, 0, 0, controller.defaultBlockState().setValue(SomniumPlanisphereControllerBlock.FACING, Direction.NORTH), ROLE_CONTROLLER);
        putBlock.accept(new int[]{0, 4, 0}, enlightenedAstral);
        putState.accept(new int[]{1, 4, 0}, crystalStairs(Direction.WEST, Half.TOP)); putState.accept(new int[]{-1, 4, 0}, crystalStairs(Direction.EAST, Half.TOP));
        putState.accept(new int[]{0, 4, 1}, crystalStairs(Direction.NORTH, Half.TOP)); putState.accept(new int[]{0, 4, -1}, crystalStairs(Direction.SOUTH, Half.TOP));
        for (int ty = 14; ty <= 43; ty++) {
            double rad = ty <= 25 ? 2.9 * ((ty - 14.0) / 11.0) : 2.9 * ((43.0 - ty) / 17.0);
            int ri = (int) Math.ceil(rad);
            for (int cx = -ri; cx <= ri; cx++) for (int cz = -ri; cz <= ri; cz++) if (Math.abs(cx) + Math.abs(cz) <= Math.max(0.0, rad))
                putBlock.accept(new int[]{cx, ty, cz}, (cx == 0 && cz == 0) ? (ty % 3 == 0 ? memorialBlock : galvanizedCrystal) : sakuraRiuri);
        }
        for (int arm = 0; arm < 2; arm++) {
            int px = 0, pz = 0;
            for (int ty = 17; ty <= 39; ty++) {
                double t = (ty - 17.0) / 22.0, ang = arm * Math.PI + t * Math.PI * 3.0, rh = 1.6 + 2.1 * Math.sin(t * Math.PI);
                int hx = (int) Math.round(Math.cos(ang) * rh), hz = (int) Math.round(Math.sin(ang) * rh);
                if (ty == 17) { px = hx; pz = hz; for (int s = 0; s <= 4; s++) putBlock.accept(new int[]{(int) Math.round(hx * s / 4.0), ty, (int) Math.round(hz * s / 4.0)}, enlightenedAstral); }
                else { while (px != hx) { px += Integer.compare(hx, px); putBlock.accept(new int[]{px, ty - 1, pz}, enlightenedAstral); } while (pz != hz) { pz += Integer.compare(hz, pz); putBlock.accept(new int[]{px, ty - 1, pz}, enlightenedAstral); } }
                putBlock.accept(new int[]{hx, ty, hz}, enlightenedAstral);
                if (ty == 39) for (int s = 0; s <= 4; s++) putBlock.accept(new int[]{(int) Math.round(hx * s / 4.0), ty, (int) Math.round(hz * s / 4.0)}, enlightenedAstral);
            }
        }
        for (int cx = -17; cx <= 17; cx++) {
            for (int cz = -17; cz <= 17; cz++) {
                double r = Math.hypot(cx, cz);
                int ax = Math.abs(cx), az = Math.abs(cz);
                boolean ih = r >= 3.0 && r <= 4.3, im = r >= 8.2 && r <= 9.5, io = r >= 13.4 && r <= 15.1;
                boolean isp = ((r >= 3.1 && r <= 14.8) && (ax == 0 || az == 0 || Math.abs(ax - az) <= 1)) || ((r <= 3.1) && (ax == 0 || az == 0));
                boolean isg = false;
                for (int sx : new int[]{-7, 7}) for (int sz : new int[]{-7, 7}) { double d = Math.hypot(cx - sx, cz - sz); if (d >= 2.0 && d <= 3.1) isg = true; }
                if (ih || im || io || isp || isg) {
                    putBlock.accept(new int[]{cx, 25, cz}, (io && r >= 14.2) ? casing : ((im || io || ih || isg) ? enlightenedAstral : casing));
                    if (io && r >= 13.8 && r <= 14.7) putBlock.accept(new int[]{cx, 26, cz}, enlightenedAstral);
                    if (ih && r >= 2.5 && r <= 4.1) putBlock.accept(new int[]{cx, 26, cz}, enlightenedAstral);
                }
            }
        }
        for (int ti = 0; ti < 16; ti++) {
            double ang = Math.PI * 2.0 * ti / 16.0;
            int tx0 = (int) Math.round(Math.cos(ang) * 14.5), tz0 = (int) Math.round(Math.sin(ang) * 14.5), tx1 = (int) Math.round(Math.cos(ang) * 16.0), tz1 = (int) Math.round(Math.sin(ang) * 16.0);
            int cx_ = tx0, cz_ = tz0; putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral);
            while (cx_ != tx1) { cx_ += Integer.compare(tx1, cx_); putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral); }
            while (cz_ != tz1) { cz_ += Integer.compare(tz1, cz_); putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral); }
        }
        return b.build();
    }

    /**
     * Exact v1 North-bastion 47×44×47 blueprint preserved strictly for Dreamwand one-click dismantle compatibility.
     */
    private static MultiblockBlueprint buildLegacyV5NorthBlueprint() {
        Block casing = ModBlocks.SOMNIUM_PLANISPHERE_CASING.get();
        Block controller = ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get();
        Block blankUnit = ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.SOMNIUM_PLANISPHERE_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.SOMNIUM_PLANISPHERE_ANCHOR_UNIT.get();

        Block sakuraRiuri = ModBlocks.SAKURA_RIURI.get();
        Block memorialBlock = ModBlocks.SAKURA_MEMORIAL_BLOCK.get();
        Block crystalBlock = ModBlocks.SAKURA_CRYSTAL_BLOCK.get();
        Block galvanizedCrystal = ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get();
        Block enlightenedAstral = ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get();
        Block astralBlock = ModBlocks.ASTRAL_BLOCK.get();
        Block astralTiles = ModBlocks.ASTRAL_TILES.get();
        Block amethystBlock = Blocks.AMETHYST_BLOCK;
        Block cryingObsidian = Blocks.CRYING_OBSIDIAN;

        BlockState crystalSlabBot = crystalSlab(SlabType.BOTTOM);
        BlockState astralSlabBot = astralSlab(SlabType.BOTTOM);
        BlockState astralPillarY = astralPillar(Direction.Axis.Y);
        BlockState astralWall = ModBlocks.ASTRAL_WALL.get().defaultBlockState();

        Set<Block> allowedStorageUnits = new LinkedHashSet<>();
        allowedStorageUnits.add(blankUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.STORAGE
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.IGNORE_COMPONENT) {
                Block unitBlk = kind.getBlockOrNull();
                if (unitBlk != null) allowedStorageUnits.add(unitBlk);
            }
        }
        MultiblockBlueprint.BlockMatcher matcherStorageSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedStorageUnits, blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot"));

        Set<Block> allowedCoreUnits = new LinkedHashSet<>();
        allowedCoreUnits.add(blankUnit);
        allowedCoreUnits.add(casing);
        allowedCoreUnits.add(linkUnit);
        allowedCoreUnits.add(anchorUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.PARALLEL
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.THREAD) {
                Block unitBlk = kind.getBlockOrNull();
                if (unitBlk != null) allowedCoreUnits.add(unitBlk);
            }
        }
        MultiblockBlueprint.BlockMatcher matcherCoreUnitSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedCoreUnits, casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot"));

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("somnium_planisphere_legacy_v5_north");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - OLD_V5_CONTROLLER_TY, c[2] - OLD_V5_CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - OLD_V5_CONTROLLER_TY, c[2] - OLD_V5_CONTROLLER_CZ, st, ROLE_STRUCTURE);

        Set<Long> outerNicheSet = new LinkedHashSet<>();
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int[] p : OUTER_NICHE_QUADRANT) {
                    outerNicheSet.add(BlockPos.asLong(sx * p[0], 4, sz * p[1]));
                }
            }
        }

        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                double r = Math.hypot(cx, cz);
                boolean inNorthBastion = (cz <= 0 && cz >= -23 && ax <= 4);
                boolean inSouthBastion = (cz >= 0 && cz <= 23 && ax <= 3);
                boolean inSideBastion = (ax <= 23 && az <= 3);
                if (r <= 22.4 || inNorthBastion || inSouthBastion || inSideBastion) {
                    boolean rim = r >= 21.6 || ax == 23 || az == 23;
                    putBlock.accept(new int[]{cx, 0, cz}, rim ? casing : astralTiles);
                }
            }
        }
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                double r = Math.hypot(cx, cz);
                if (r > 17.6) continue;
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (r <= 1.4) {
                    putBlock.accept(new int[]{cx, 1, cz}, memorialBlock);
                } else if (r <= 2.9) {
                    putBlock.accept(new int[]{cx, 1, cz}, ((cx + cz) & 1) == 0 ? amethystBlock : galvanizedCrystal);
                } else if (r <= 4.3) {
                    putBlock.accept(new int[]{cx, 1, cz}, ((cx * cz) & 1) == 0 ? cryingObsidian : astralBlock);
                } else if (r <= 5.3) {
                    putBlock.accept(new int[]{cx, 1, cz}, enlightenedAstral);
                    putState.accept(new int[]{cx, 2, cz}, crystalSlabBot);
                } else {
                    boolean goldLine = (ax == 0 || az == 0 || ax == az
                            || Math.abs(r - 11.0) < 0.52 || Math.abs(r - 16.0) < 0.52);
                    if (goldLine) {
                        putBlock.accept(new int[]{cx, 1, cz}, enlightenedAstral);
                    } else {
                        int tx = Math.floorDiv(cx + 1, 3);
                        int tz = Math.floorDiv(cz + 1, 3);
                        putBlock.accept(new int[]{cx, 1, cz}, ((tx + tz) & 1) == 0 ? astralTiles : astralBlock);
                    }
                }
            }
        }
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                double r = Math.hypot(cx, cz);
                if (r <= 17.6 || r > 22.4 || ax < 4 || az < 4) continue;
                if (r <= 20.2) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                    putBlock.accept(new int[]{cx, 2, cz}, astralTiles);
                    putBlock.accept(new int[]{cx, 3, cz}, r < 18.4 ? enlightenedAstral : astralTiles);
                } else {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                    putBlock.accept(new int[]{cx, 2, cz}, casing);
                    putBlock.accept(new int[]{cx, 3, cz}, casing);
                    if (outerNicheSet.contains(BlockPos.asLong(cx, 4, cz))) {
                        b.set(cx, 4 - OLD_V5_CONTROLLER_TY, cz - OLD_V5_CONTROLLER_CZ, matcherStorageSlot, ROLE_STORAGE_SLOT);
                    } else {
                        boolean isPilaster = (Math.abs(ax - az) <= 1 && r <= 21.6)
                                || (ax == 20 && az == 4) || (ax == 4 && az == 20)
                                || (ax == 20 && az == 7) || (ax == 7 && az == 20)
                                || (ax == 18 && az == 11) || (ax == 11 && az == 18);
                        putBlock.accept(new int[]{cx, 4, cz}, isPilaster ? enlightenedAstral : casing);
                    }
                    if (r >= 20.4 && r <= 22.2) {
                        boolean isCornerCap = (ax == 15 && az == 15) || (ax == 20 && az == 4) || (ax == 4 && az == 20);
                        if (isCornerCap) putBlock.accept(new int[]{cx, 5, cz}, enlightenedAstral);
                        else putState.accept(new int[]{cx, 5, cz}, astralSlabBot);
                    }
                }
            }
        }
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int[] p : OUTER_NICHE_QUADRANT) {
                    int nx = sx * p[0], nz = sz * p[1];
                    int bx = p[0] >= p[1] ? nx + sx : nx;
                    int bz = p[1] > p[0] ? nz + sz : nz;
                    if (!b.has(bx, 4 - OLD_V5_CONTROLLER_TY, bz - OLD_V5_CONTROLLER_CZ)) {
                        for (int ty = 0; ty <= 4; ty++) putBlock.accept(new int[]{bx, ty, bz}, casing);
                    }
                }
            }
        }
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                putBlock.accept(new int[]{sx * 12, 1, sz * 12}, enlightenedAstral);
                putBlock.accept(new int[]{sx * 13, 1, sz * 12}, casing);
                putState.accept(new int[]{sx * 13, 2, sz * 12}, crystalStairs(sx > 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM));
                putBlock.accept(new int[]{sx * 13, 1, sz * 13}, casing);
                putBlock.accept(new int[]{sx * 13, 2, sz * 13}, casing);
                putState.accept(new int[]{sx * 13, 3, sz * 13}, crystalStairs(sz < 0 ? Direction.NORTH : Direction.SOUTH, Half.BOTTOM));
                putBlock.accept(new int[]{sx * 14, 1, sz * 13}, casing);
                putBlock.accept(new int[]{sx * 14, 2, sz * 13}, casing);
                putBlock.accept(new int[]{sx * 14, 3, sz * 13}, astralTiles);
                putBlock.accept(new int[]{sx * 13, 1, sz * 14}, casing);
                putBlock.accept(new int[]{sx * 13, 2, sz * 14}, casing);
                putBlock.accept(new int[]{sx * 13, 3, sz * 14}, astralTiles);
            }
        }
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            int dx = dir.getStepX(), dz = dir.getStepZ(), px = -dz, pz = dx;
            Direction inwardFacing = dir.getOpposite();
            boolean isNorth = (dir == Direction.NORTH);
            for (int step = 0; step < 4; step++) {
                int dist = 23 - step, topY = 1 + step;
                for (int w = -2; w <= 2; w++) {
                    int x = dx * dist + px * w, z = dz * dist + pz * w;
                    for (int ty = 1; ty < topY; ty++) putBlock.accept(new int[]{x, ty, z}, casing);
                    putState.accept(new int[]{x, topY, z}, crystalStairs(inwardFacing, Half.BOTTOM));
                }
                for (int s : new int[]{-3, 3}) {
                    int x = dx * dist + px * s, z = dz * dist + pz * s;
                    for (int ty = 1; ty <= topY; ty++) putBlock.accept(new int[]{x, ty, z}, ty == topY ? enlightenedAstral : casing);
                }
            }
            int halfW = isNorth ? 4 : 3;
            for (int dist = 18; dist <= 19; dist++) {
                for (int w = -halfW; w <= halfW; w++) {
                    int x = dx * dist + px * w, z = dz * dist + pz * w;
                    for (int ty = 1; ty <= 3; ty++) putBlock.accept(new int[]{x, ty, z}, ty == 3 && Math.abs(w) == halfW ? astralBlock : casing);
                    putBlock.accept(new int[]{x, 4, z}, w == 0 ? enlightenedAstral : (Math.abs(w) >= 2 ? crystalBlock : astralBlock));
                    if (!isNorth && dist == 19 && Math.abs(w) == 3) putBlock.accept(new int[]{x, 5, z}, enlightenedAstral);
                }
            }
            if (isNorth) {
                for (int s : new int[]{-4, 4}) {
                    int x = dx * 20 + px * s, z = dz * 20 + pz * s;
                    for (int ty = 1; ty <= 4; ty++) putBlock.accept(new int[]{x, ty, z}, ty == 4 ? enlightenedAstral : casing);
                }
            }
            for (int dist = 9; dist <= 17; dist++) {
                for (int w = -2; w <= 2; w++) {
                    int x = dx * dist + px * w, z = dz * dist + pz * w;
                    putBlock.accept(new int[]{x, 4, z}, w == 0 ? enlightenedAstral : (Math.abs(w) == 1 ? astralBlock : crystalBlock));
                    if (Math.abs(w) == 2 && dist >= 10) {
                        if (dist == 10 || dist == 17) putBlock.accept(new int[]{x, 5, z}, enlightenedAstral);
                        else if (dist % 2 == 0) putState.accept(new int[]{x, 5, z}, astralWall);
                        else putState.accept(new int[]{x, 5, z}, crystalSlabBot);
                    }
                    if (dist == 9 || dist == 10) {
                        for (int ty = 1; ty <= 3; ty++) putBlock.accept(new int[]{x, ty, z}, (Math.abs(w) == 2 && ty < 3) ? casing : (Math.abs(w) == 2 ? enlightenedAstral : astralBlock));
                    } else if (dist == 11 && Math.abs(w) == 2) {
                        putState.accept(new int[]{x, 3, z}, crystalStairs(inwardFacing, Half.TOP));
                    } else if (dist == 17 && Math.abs(w) == 2) {
                        putState.accept(new int[]{x, 3, z}, crystalStairs(dir, Half.TOP));
                    }
                }
            }
            for (int w = -3; w <= 3; w++) {
                if (Math.abs(w) <= 1) continue;
                int x = dx * 18 + px * w, z = dz * 18 + pz * w;
                putBlock.accept(new int[]{x, 1, z}, casing);
                putBlock.accept(new int[]{x, 2, z}, casing);
                putBlock.accept(new int[]{x, 3, z}, casing);
            }
        }
        b.setState(0, 0, 0, controller.defaultBlockState().setValue(SomniumPlanisphereControllerBlock.FACING, Direction.NORTH), ROLE_CONTROLLER);
        int[][] oldV5Core = {{-4, 5, -19}, {-3, 5, -19}, {3, 5, -19}, {4, 5, -19}, {-4, 5, -18}, {-3, 5, -18}, {3, 5, -18}, {4, 5, -18}};
        for (int[] off : oldV5Core) {
            b.set(off[0], off[1] - OLD_V5_CONTROLLER_TY, off[2] - OLD_V5_CONTROLLER_CZ, matcherCoreUnitSlot, ROLE_CORE_UNIT_SLOT);
        }
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 5.4 || r > 9.6) continue;
                putBlock.accept(new int[]{cx, 4, cz}, (r < 6.1 || r > 8.9) ? enlightenedAstral : astralBlock);
                if (r < 6.1) putState.accept(new int[]{cx, 5, cz}, crystalSlabBot);
            }
        }
        for (int[] p : new int[][]{{3, 6}, {6, 3}, {-3, 6}, {-6, 3}, {3, -6}, {6, -3}, {-3, -6}, {-6, -3}}) {
            putBlock.accept(new int[]{p[0], 1, p[1]}, enlightenedAstral);
            putState.accept(new int[]{p[0], 2, p[1]}, astralPillarY);
            putBlock.accept(new int[]{p[0], 3, p[1]}, enlightenedAstral);
        }
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                putState.accept(new int[]{sx * 4, 3, sz * 6}, crystalStairs(sx > 0 ? Direction.WEST : Direction.EAST, Half.TOP));
                putState.accept(new int[]{sx * 6, 3, sz * 4}, crystalStairs(sz > 0 ? Direction.NORTH : Direction.SOUTH, Half.TOP));
                putState.accept(new int[]{sx * 5, 3, sz * 5}, crystalStairs(sx > 0 ? Direction.WEST : Direction.EAST, Half.TOP));
            }
        }
        for (int[] p : INNER_PEDESTAL_OFFSETS) {
            b.set(p[0], p[1] - OLD_V5_CONTROLLER_TY, p[2] - OLD_V5_CONTROLLER_CZ, matcherStorageSlot, ROLE_STORAGE_SLOT);
        }
        for (int ty = 14; ty <= 43; ty++) {
            double rad = ty <= 25 ? 2.9 * ((ty - 14.0) / 11.0) : 2.9 * ((43.0 - ty) / 17.0);
            int ri = (int) Math.ceil(rad);
            for (int cx = -ri; cx <= ri; cx++) {
                for (int cz = -ri; cz <= ri; cz++) {
                    if (Math.abs(cx) + Math.abs(cz) <= Math.max(0.0, rad)) {
                        putBlock.accept(new int[]{cx, ty, cz}, (cx == 0 && cz == 0) ? (ty % 3 == 0 ? memorialBlock : galvanizedCrystal) : sakuraRiuri);
                    }
                }
            }
        }
        for (int arm = 0; arm < 2; arm++) {
            int prevX = 0, prevZ = 0;
            for (int ty = 17; ty <= 39; ty++) {
                double t = (ty - 17.0) / 22.0;
                double ang = arm * Math.PI + t * Math.PI * 3.0;
                double rHelix = 1.6 + 2.1 * Math.sin(t * Math.PI);
                int hx = (int) Math.round(Math.cos(ang) * rHelix);
                int hz = (int) Math.round(Math.sin(ang) * rHelix);
                if (ty == 17) {
                    prevX = hx; prevZ = hz;
                    for (int s = 0; s <= 4; s++) putBlock.accept(new int[]{(int) Math.round(hx * s / 4.0), ty, (int) Math.round(hz * s / 4.0)}, enlightenedAstral);
                } else {
                    while (prevX != hx) { prevX += Integer.compare(hx, prevX); putBlock.accept(new int[]{prevX, ty - 1, prevZ}, enlightenedAstral); }
                    while (prevZ != hz) { prevZ += Integer.compare(hz, prevZ); putBlock.accept(new int[]{prevX, ty - 1, prevZ}, enlightenedAstral); }
                }
                putBlock.accept(new int[]{hx, ty, hz}, enlightenedAstral);
                if (ty == 39) {
                    for (int s = 0; s <= 4; s++) putBlock.accept(new int[]{(int) Math.round(hx * s / 4.0), ty, (int) Math.round(hz * s / 4.0)}, enlightenedAstral);
                }
            }
        }
        for (int cx = -17; cx <= 17; cx++) {
            for (int cz = -17; cz <= 17; cz++) {
                double r = Math.hypot(cx, cz);
                int ax = Math.abs(cx), az = Math.abs(cz);
                boolean inHub = (r <= 4.3), inMidRing = (r >= 8.2 && r <= 9.5), inOuterRing = (r >= 13.4 && r <= 15.1);
                boolean inSpoke = (r <= 14.8) && (ax == 0 || az == 0 || Math.abs(ax - az) <= 1);
                boolean inSubGear = false;
                for (int sx : new int[]{-7, 7}) {
                    for (int sz : new int[]{-7, 7}) {
                        double d = Math.hypot(cx - sx, cz - sz);
                        if (d >= 2.0 && d <= 3.1) inSubGear = true;
                    }
                }
                if (inHub || inMidRing || inOuterRing || inSpoke || inSubGear) {
                    Block blk = (inOuterRing && r >= 14.2) ? casing : ((inMidRing || inOuterRing || inHub || inSubGear) ? enlightenedAstral : casing);
                    putBlock.accept(new int[]{cx, 25, cz}, blk);
                    if (inOuterRing && r >= 13.8 && r <= 14.7) putBlock.accept(new int[]{cx, 26, cz}, enlightenedAstral);
                    if (inHub && r >= 2.5 && r <= 4.1) putBlock.accept(new int[]{cx, 26, cz}, enlightenedAstral);
                }
            }
        }
        for (int ti = 0; ti < 16; ti++) {
            double ang = Math.PI * 2.0 * ti / 16.0;
            int tx0 = (int) Math.round(Math.cos(ang) * 14.5), tz0 = (int) Math.round(Math.sin(ang) * 14.5);
            int tx1 = (int) Math.round(Math.cos(ang) * 16.0), tz1 = (int) Math.round(Math.sin(ang) * 16.0);
            int cx_ = tx0, cz_ = tz0;
            putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral);
            while (cx_ != tx1) { cx_ += Integer.compare(tx1, cx_); putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral); }
            while (cz_ != tz1) { cz_ += Integer.compare(tz1, cz_); putBlock.accept(new int[]{cx_, 25, cz_}, enlightenedAstral); }
        }
        return b.build();
    }

    /**
     * Exact legacy v4 43×35×43 blueprint preserved strictly for Dreamwand one-click dismantle compatibility.
     */
    private static MultiblockBlueprint buildLegacyV4Blueprint() {
        Block casing = ModBlocks.SOMNIUM_PLANISPHERE_CASING.get();
        Block controller = ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get();
        Block blankUnit = ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.SOMNIUM_PLANISPHERE_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.SOMNIUM_PLANISPHERE_ANCHOR_UNIT.get();

        Block sakuraRiuri = ModBlocks.SAKURA_RIURI.get();
        Block memorialBlock = ModBlocks.SAKURA_MEMORIAL_BLOCK.get();
        Block crystalBlock = ModBlocks.SAKURA_CRYSTAL_BLOCK.get();
        Block enlightenedAstral = ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get();
        Block astralTiles = ModBlocks.ASTRAL_TILES.get();

        // Inner ring strictly accepts Blank, Storage, or Component-Ignore units
        Set<Block> allowedStorageUnits = new LinkedHashSet<>();
        allowedStorageUnits.add(blankUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.STORAGE
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.IGNORE_COMPONENT) {
                Block unitBlk = kind.getBlockOrNull();
                if (unitBlk != null) {
                    allowedStorageUnits.add(unitBlk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherStorageSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedStorageUnits,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot")
        );

        // 8 interchangeable core surrounding slots accept Parallel, Thread, Link, Anchor, Blank, or Casing
        Set<Block> allowedCoreUnits = new LinkedHashSet<>();
        allowedCoreUnits.add(blankUnit);
        allowedCoreUnits.add(casing);
        allowedCoreUnits.add(linkUnit);
        allowedCoreUnits.add(anchorUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.PARALLEL
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.THREAD) {
                Block unitBlk = kind.getBlockOrNull();
                if (unitBlk != null) {
                    allowedCoreUnits.add(unitBlk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherCoreUnitSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedCoreUnits,
                casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("somnium_planisphere_legacy_v4");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - OLD_V4_CONTROLLER_TY, c[2] - OLD_V4_CONTROLLER_CZ, blk, ROLE_STRUCTURE);

        // =====================================================================
        // LOCKED V4 BLUEPRINT (43 × 35 × 43, 8,165 blocks, 100% 4-way symmetrical, 0 floating)
        // Strict Palette Ratio: ~60% Deep Purple | ~30% Warm Ivory | ~8% Gold | ~2% Sakura Pink (crystals only)
        // =====================================================================

        // 1. THREE-TIER OCTAGONAL STEPPED BASE (ty = 0..4, total height 5 blocks)
        //    Calm ivory top terraces (~30%), deep purple risers, gold ONLY on clean step rims!
        for (int cx = -21; cx <= 21; cx++) {
            for (int cz = -21; cz <= 21; cz++) {
                if (inOctagon(cx, cz, 21, 30)) {
                    boolean rim = onOctagonRim(cx, cz, 21, 30);
                    putBlock.accept(new int[]{cx, 0, cz}, rim ? casing : astralTiles);
                }
                if (inOctagon(cx, cz, 21, 29)) {
                    boolean rim = onOctagonRim(cx, cz, 21, 29);
                    boolean exposedTop = !inOctagon(cx, cz, 17, 24);
                    putBlock.accept(new int[]{cx, 1, cz}, rim ? enlightenedAstral : (exposedTop ? crystalBlock : astralTiles));
                }
                if (inOctagon(cx, cz, 17, 24)) {
                    boolean rim = onOctagonRim(cx, cz, 17, 24);
                    putBlock.accept(new int[]{cx, 2, cz}, rim ? casing : astralTiles);
                }
                if (inOctagon(cx, cz, 16, 23)) {
                    boolean rim = onOctagonRim(cx, cz, 16, 23);
                    boolean exposedTop = !inOctagon(cx, cz, 13, 18);
                    putBlock.accept(new int[]{cx, 3, cz}, rim ? enlightenedAstral : (exposedTop ? crystalBlock : astralTiles));
                }
                if (inOctagon(cx, cz, 13, 18)) {
                    boolean rim = onOctagonRim(cx, cz, 13, 18);
                    putBlock.accept(new int[]{cx, 4, cz}, rim ? enlightenedAstral : crystalBlock);
                }
            }
        }

        // 2. MUSCULAR FOCUSING ALTAR (ty = 5..9, top surface at ty = 10)
        //    Deep cosmic-purple waist (ty = 5..8), warm ivory upper crown rim (ty = 9),
        //    108 symmetrical Storage Unit slots integrated into ty = 6..8 outer octagon faces!
        int[][] altarProfile = {
                {5, 7, 10},
                {6, 6, 9},
                {7, 7, 10},
                {8, 8, 11},
                {9, 8, 12}
        };
        for (int[] row : altarProfile) {
            int ty = row[0], r = row[1], k = row[2];
            for (int cx = -9; cx <= 9; cx++) {
                for (int cz = -9; cz <= 9; cz++) {
                    if (!inOctagon(cx, cz, r, k)) continue;
                    if (ty == 9 && inOctagon(cx, cz, 5, 7)) {
                        continue; // Recessed top focal bowl
                    }
                    boolean rim = onOctagonRim(cx, cz, r, k);
                    if (ty >= 6 && ty <= 8 && rim && cx != 0 && cz != 0) {
                        b.set(cx, ty - OLD_V4_CONTROLLER_TY, cz - OLD_V4_CONTROLLER_CZ, matcherStorageSlot, ROLE_STORAGE_SLOT);
                    } else if (ty == 9) {
                        boolean cardinal = (cx == 0 || cz == 0);
                        putBlock.accept(new int[]{cx, ty, cz}, (cardinal && rim) ? enlightenedAstral : crystalBlock);
                    } else {
                        putBlock.accept(new int[]{cx, ty, cz}, (rim && (cx == 0 || cz == 0)) ? enlightenedAstral : casing);
                    }
                }
            }
        }

        // 3. FOUR CONTINUOUS GROUND-TO-SKY TAPERED CRESCENT ARCH ARMS (ty = 0..30)
        //    Generated from canonical +X/+Z diagonal arm and mirrored 4× by exact 90° rotations.
        //    Main body = Deep Purple (casing); recessed >=1x1 outer groove floor = Gold (enlightenedAstral)!
        Set<BlockPos> arm0Blocks = new LinkedHashSet<>();
        Set<BlockPos> grooveCarve = new LinkedHashSet<>();
        Set<BlockPos> grooveFloor = new LinkedHashSet<>();
        double ang = Math.PI / 4.0;
        double ca = Math.cos(ang), sa = Math.sin(ang);

        for (int s = 0; s < 320; s++) {
            double t = s / 319.0;
            double rx = bezier3(ARCH_R, t);
            double ry = bezier3(ARCH_Y, t);
            double dx = bezier3Deriv(ARCH_R, t);
            double dy = bezier3Deriv(ARCH_Y, t);
            double ln = Math.hypot(dx, dy) + 1e-6;
            double nx = dy / ln, ny = -dx / ln;
            double w = archWidth(t);
            double th = archThick(t);

            int stepsN = Math.max(4, (int) Math.ceil(th * 4.0));
            int stepsW = Math.max(4, (int) Math.ceil(w * 4.0));
            for (int inI = -stepsN; inI <= stepsN; inI++) {
                double u = (inI / (double) stepsN) * th;
                for (int iwI = -stepsW; iwI <= stepsW; iwI++) {
                    double v = (iwI / (double) stepsW) * w;
                    double lr = rx + nx * u;
                    double ly = ry + ny * u;
                    int bx = (int) Math.round(lr * ca - v * sa);
                    int by = (int) Math.round(ly);
                    int bz = (int) Math.round(lr * sa + v * ca);
                    if (by >= 0 && by <= 30 && bx >= -21 && bx <= 21 && bz >= -21 && bz <= 21) {
                        BlockPos bp = new BlockPos(bx, by, bz);
                        if (u > th - 1.15 && Math.abs(v) <= 0.72 && w >= 1.15) {
                            grooveCarve.add(bp);
                        } else {
                            arm0Blocks.add(bp);
                            if (u > th - 2.05 && Math.abs(v) <= 0.72 && w >= 1.15) {
                                grooveFloor.add(bp);
                            }
                        }
                    }
                }
            }
        }
        arm0Blocks.removeAll(grooveCarve);
        // Ensure strict 6-face connectivity along arm0 (0 floating blocks)
        List<BlockPos> snapshot = new ArrayList<>(arm0Blocks);
        for (BlockPos bp : snapshot) {
            int bx = bp.getX(), by = bp.getY(), bz = bp.getZ();
            if (by > 0
                    && !arm0Blocks.contains(new BlockPos(bx + 1, by, bz))
                    && !arm0Blocks.contains(new BlockPos(bx - 1, by, bz))
                    && !arm0Blocks.contains(new BlockPos(bx, by - 1, bz))
                    && !arm0Blocks.contains(new BlockPos(bx, by, bz + 1))
                    && !arm0Blocks.contains(new BlockPos(bx, by, bz - 1))) {
                arm0Blocks.add(new BlockPos(bx, by - 1, bz));
            }
        }
        // Solid face-connected neck bridging arch tip to diamond crystal base
        arm0Blocks.add(new BlockPos(4, 30, 4));
        arm0Blocks.add(new BlockPos(4, 29, 4));
        arm0Blocks.add(new BlockPos(5, 29, 4));
        arm0Blocks.add(new BlockPos(4, 29, 5));
        arm0Blocks.add(new BlockPos(5, 29, 5));

        // 4. FOUR CRISP VERTICAL DIAMOND OCTAHEDRON CRYSTALS (ty = 30..34, 21 blocks each — ONLY Sakura Pink!)
        List<BlockPos> crystal0Blocks = new ArrayList<>(21);
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int ad = Math.abs(dx) + Math.abs(dz);
                    boolean keep = (dy == -2 || dy == 2) ? (ad == 0)
                            : (dy == -1 || dy == 1) ? (ad <= 1)
                            : (Math.max(Math.abs(dx), Math.abs(dz)) <= 1);
                    if (keep) {
                        crystal0Blocks.add(new BlockPos(4 + dx, 32 + dy, 4 + dz));
                    }
                }
            }
        }

        for (int rot = 0; rot < 4; rot++) {
            for (BlockPos bp : arm0Blocks) {
                int rx = bp.getX(), rz = bp.getZ();
                for (int r = 0; r < rot; r++) {
                    int nx = -rz;
                    rz = rx;
                    rx = nx;
                }
                putBlock.accept(new int[]{rx, bp.getY(), rz}, grooveFloor.contains(bp) ? enlightenedAstral : casing);
            }
            for (BlockPos bp : crystal0Blocks) {
                int rx = bp.getX(), rz = bp.getZ();
                for (int r = 0; r < rot; r++) {
                    int nx = -rz;
                    rz = rx;
                    rx = nx;
                }
                boolean isCore = (bp.getX() == 4 && bp.getZ() == 4 && bp.getY() == 32);
                putBlock.accept(new int[]{rx, bp.getY(), rz}, isCore ? memorialBlock : sakuraRiuri);
            }
        }

        // 5. FRONT NORTH CONSOLE BAY (cz = -21, ty = 0..1):
        //    Controller at (0, 1, -21) facing NORTH (directly clickable from ground outside!)
        //    8 symmetrical Core Functional Unit slots flanking Controller (Parallel / Thread / Link / Anchor)
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(SomniumPlanisphereControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        for (int dx : new int[]{-2, -1, 1, 2}) {
            b.set(dx, 1 - OLD_V4_CONTROLLER_TY, -21 - OLD_V4_CONTROLLER_CZ, matcherCoreUnitSlot, ROLE_CORE_UNIT_SLOT);
            b.set(dx, 0 - OLD_V4_CONTROLLER_TY, -21 - OLD_V4_CONTROLLER_CZ, matcherCoreUnitSlot, ROLE_CORE_UNIT_SLOT);
        }

        // 6. RESERVED VFX AIR ZONE (strictly clear around the 3 tilted rings & suspended core, ty = 11..28)
        MultiblockBlueprint.BlockMatcher matcherVfxAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.multiblock.expected.vfx_air")
        );
        for (int ty = 11; ty <= 27; ty++) {
            for (int cx = -9; cx <= 9; cx++) {
                for (int cz = -9; cz <= 9; cz++) {
                    double dy = ty - 18.0;
                    if (Math.sqrt(cx * cx + dy * dy + cz * cz) <= 9.2
                            && !b.has(cx, ty - OLD_V4_CONTROLLER_TY, cz - OLD_V4_CONTROLLER_CZ)) {
                        b.set(cx, ty - OLD_V4_CONTROLLER_TY, cz - OLD_V4_CONTROLLER_CZ, matcherVfxAir, ROLE_VFX_AIR);
                    }
                }
            }
        }

        return b.build();
    }

    /**
     * Exact legacy 45×27×45 blueprint preserved strictly for Dreamwand one-click dismantle compatibility.
     */
    private static MultiblockBlueprint buildLegacyBlueprint() {
        Block casing = ModBlocks.SOMNIUM_PLANISPHERE_CASING.get();
        Block controller = ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get();
        Block blankUnit = ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.SOMNIUM_PLANISPHERE_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.SOMNIUM_PLANISPHERE_ANCHOR_UNIT.get();

        Block sakuraRiuri = ModBlocks.SAKURA_RIURI.get();
        Block memorialRiuri = ModBlocks.SAKURA_MEMORIAL_RIURI.get();
        Block memorialBlock = ModBlocks.SAKURA_MEMORIAL_BLOCK.get();
        Block sakuraTiles = ModBlocks.SAKURA_TILES.get();
        Block crystalBlock = ModBlocks.SAKURA_CRYSTAL_BLOCK.get();
        Block chiseledCrystal = ModBlocks.CHISELED_SAKURA_CRYSTAL_BLOCK.get();
        Block enlightenedAstral = ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get();
        Block astralTiles = ModBlocks.ASTRAL_TILES.get();

        BlockState crystalSlabBot = crystalSlab(SlabType.BOTTOM);
        BlockState crystalSlabTop = crystalSlab(SlabType.TOP);
        BlockState astralSlabBot = astralSlab(SlabType.BOTTOM);
        BlockState astralSlabTop = astralSlab(SlabType.TOP);
        BlockState crystalPillarY = crystalPillar(Direction.Axis.Y);
        BlockState astralPillarY = astralPillar(Direction.Axis.Y);

        Set<Block> allowedStorageUnits = new LinkedHashSet<>();
        allowedStorageUnits.add(blankUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.STORAGE
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.IGNORE_COMPONENT) {
                Block unitBlk = kind.getBlockOrNull();
                if (unitBlk != null) allowedStorageUnits.add(unitBlk);
            }
        }
        MultiblockBlueprint.BlockMatcher matcherStorageSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedStorageUnits,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot")
        );

        Set<Block> allowedCoreUnits = new LinkedHashSet<>();
        allowedCoreUnits.add(blankUnit);
        allowedCoreUnits.add(casing);
        allowedCoreUnits.add(linkUnit);
        allowedCoreUnits.add(anchorUnit);
        for (SomniumPlanisphereUnitKind kind : SomniumPlanisphereUnitKind.values()) {
            if (kind.getCategory() == SomniumPlanisphereUnitKind.Category.PARALLEL
                    || kind.getCategory() == SomniumPlanisphereUnitKind.Category.THREAD) {
                Block unitBlk = kind.getBlockOrNull();
                if (unitBlk != null) allowedCoreUnits.add(unitBlk);
            }
        }
        MultiblockBlueprint.BlockMatcher matcherCoreUnitSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                allowedCoreUnits,
                casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.planisphere.expected.unit_slot")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("somnium_planisphere_legacy");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - LEGACY_CONTROLLER_TY, c[2] - LEGACY_CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - LEGACY_CONTROLLER_TY, c[2] - LEGACY_CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // =====================================================================
        // LAYER 1: OCTAGONAL SAKURA CRYSTAL BASE PLINTH (ty = 0..4)
        //          Centered vertical 3×3 Quantum Ring (cx ∈ [-1,1], ty ∈ [1,3], cz = 0)
        // =====================================================================

        // ty = 0: Broad Octagonal Plinth Foundation (R = 13, K = 18)
        for (int cx = -13; cx <= 13; cx++) {
            for (int cz = -13; cz <= 13; cz++) {
                if (!inOctagon(cx, cz, 13, 18)) continue;
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (onOctagonRim(cx, cz, 13, 18)) {
                    putBlock.accept(new int[]{cx, 0, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : casing);
                } else if (ax <= 2 && az <= 2) {
                    putBlock.accept(new int[]{cx, 0, cz}, (ax == 0 && az == 0) ? memorialBlock : astralTiles);
                } else if (ax == 0 || az == 0 || ax == az) {
                    putBlock.accept(new int[]{cx, 0, cz}, sakuraTiles);
                } else {
                    putBlock.accept(new int[]{cx, 0, cz}, ((cx + cz) % 2 == 0) ? crystalBlock : sakuraTiles);
                }
            }
        }

        // ty = 1..3: Stepped Octagonal Plinth surrounding the concealed central 3×3 vertical Quantum Ring
        int[][] plinthDims = {{1, 11, 15}, {2, 10, 14}, {3, 9, 13}};
        for (int[] dim : plinthDims) {
            int ty = dim[0], R = dim[1], K = dim[2];
            for (int cx = -R; cx <= R; cx++) {
                for (int cz = -R; cz <= R; cz++) {
                    if (!inOctagon(cx, cz, R, K)) continue;
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    // Reserve central 3×3 quantum ring + 3×3 casing shroud + north trapdoor shaft
                    if (ax <= 2 && az <= 1) continue;
                    if (onOctagonRim(cx, cz, R, K)) {
                        putBlock.accept(new int[]{cx, ty, cz}, (ax == 0 || az == 0) ? enlightenedAstral : (((ax + az) % 2 == 0) ? casing : crystalBlock));
                    } else if (ax <= 3 && az <= 3) {
                        putBlock.accept(new int[]{cx, ty, cz}, ((cx + cz) % 2 == 0) ? chiseledCrystal : astralTiles);
                    } else if (ax == 0 || az == 0 || ax == az) {
                        putBlock.accept(new int[]{cx, ty, cz}, sakuraRiuri);
                    } else {
                        putBlock.accept(new int[]{cx, ty, cz}, ((cx + cz) % 2 == 0) ? crystalBlock : astralTiles);
                    }
                }
            }
        }
        // Ceremonial crystal stairs on all 4 cardinal sides ascending the stepped plinth (ty = 1..3)
        for (int k = -2; k <= 2; k++) {
            putState.accept(new int[]{k, 1, -12}, crystalStairs(Direction.SOUTH, Half.BOTTOM));
            putState.accept(new int[]{k, 1, 12}, crystalStairs(Direction.NORTH, Half.BOTTOM));
            putState.accept(new int[]{-12, 1, k}, crystalStairs(Direction.EAST, Half.BOTTOM));
            putState.accept(new int[]{12, 1, k}, crystalStairs(Direction.WEST, Half.BOTTOM));

            putState.accept(new int[]{k, 2, -11}, crystalStairs(Direction.SOUTH, Half.BOTTOM));
            putState.accept(new int[]{k, 2, 11}, crystalStairs(Direction.NORTH, Half.BOTTOM));
            putState.accept(new int[]{-11, 2, k}, crystalStairs(Direction.EAST, Half.BOTTOM));
            putState.accept(new int[]{11, 2, k}, crystalStairs(Direction.WEST, Half.BOTTOM));

            putState.accept(new int[]{k, 3, -10}, crystalStairs(Direction.SOUTH, Half.BOTTOM));
            putState.accept(new int[]{k, 3, 10}, crystalStairs(Direction.NORTH, Half.BOTTOM));
            putState.accept(new int[]{-10, 3, k}, crystalStairs(Direction.EAST, Half.BOTTOM));
            putState.accept(new int[]{10, 3, k}, crystalStairs(Direction.WEST, Half.BOTTOM));
        }

        // Solid casing core directly beneath the 3×3 platform (ty = 1..3, cx ∈ [-2, 2], cz ∈ [-1, 1])
        for (int ty = 1; ty <= 3; ty++) {
            for (int cx = -2; cx <= 2; cx++) {
                for (int cz = -1; cz <= 1; cz++) {
                    putBlock.accept(new int[]{cx, ty, cz}, casing);
                }
            }
        }

        // ty = 4: Central Core Sanctuary Platform (3×3 Casing Rim framing Controller, Parallel, Thread, and Astral Trapdoor!)
        for (int cx = -8; cx <= 8; cx++) {
            for (int cz = -8; cz <= 8; cz++) {
                if (!inOctagon(cx, cz, 8, 11)) continue;
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (ax <= 1 && az <= 1) continue; // handled explicitly below
                if (ax == 2 && az <= 2) {
                    // Keep the central dark core deck strictly 3×3 (cx ∈ [-1,1], cz ∈ [-1,1])
                    putBlock.accept(new int[]{cx, 4, cz}, (ax == 2 && az == 2) ? enlightenedAstral : crystalBlock);
                } else if (onOctagonRim(cx, cz, 8, 11)) {
                    putBlock.accept(new int[]{cx, 4, cz}, (ax == 0 || az == 0) ? enlightenedAstral : casing);
                } else if (ax == 0 || az == 0 || ax == az) {
                    putBlock.accept(new int[]{cx, 4, cz}, sakuraRiuri);
                } else {
                    putBlock.accept(new int[]{cx, 4, cz}, crystalBlock);
                }
            }
        }
        // Center 3×3 deck (ty = 4, cx ∈ [-1,1], cz ∈ [-1,1]):
        //   (0, 4, 0) = Controller (facing NORTH)
        //   All 8 surrounding positions = interchangeable functional slots (Parallel / Thread / Link / Anchor / Blank / Casing)
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(SomniumPlanisphereControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                b.set(dx, 0, dz, matcherCoreUnitSlot, ROLE_CORE_UNIT_SLOT);
            }
        }

        // 4 graceful diagonal star-pillars extending solidly from the ty=0 plinth up through ty=1..7 at (±7, ±7)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int ty = 1; ty <= 6; ty++) {
                    putState.accept(new int[]{sx * 7, ty, sz * 7}, astralPillarY);
                }
                putBlock.accept(new int[]{sx * 7, 7, sz * 7}, enlightenedAstral);
            }
        }

        // =====================================================================
        // LAYER 2: MAIN FLOATING CONCENTRIC PLANISPHERE RINGS (ty = 7..16, full 45×45 span!)
        // =====================================================================

        // 2a. Inner Ring Floor Collar (ty = 7, r ∈ [7.2, 10.0])
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 7.2 || r > 10.0) continue;
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                boolean cardinal = (ax == 0 || az == 0);
                putBlock.accept(new int[]{cx, 7, cz}, cardinal ? enlightenedAstral : (r > 9.2 ? casing : crystalBlock));
            }
        }

        // 2b. INNER STORAGE RING (ty = 8..13, r ∈ [7.4, 9.75])
        //     ONLY the single innermost layer facing central air accepts STORAGE/BLANK units;
        //     outer backing blocks are casing so the ring is strictly 1-block thick for units!
        for (int ty = 8; ty <= 13; ty++) {
            for (int cx = -10; cx <= 10; cx++) {
                for (int cz = -10; cz <= 10; cz++) {
                    double r = Math.hypot(cx, cz);
                    if (r < 7.4 || r > 9.75) continue;
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    boolean cardinalPillar = (ax == 0 || az == 0);
                    if (cardinalPillar) {
                        boolean outerNode = (r >= 9.0);
                        putBlock.accept(new int[]{cx, ty, cz}, (outerNode && (ty == 10 || ty == 11)) ? enlightenedAstral : casing);
                    } else {
                        boolean touchesInnerAir = Math.hypot(cx - 1, cz) < 7.4
                                || Math.hypot(cx + 1, cz) < 7.4
                                || Math.hypot(cx, cz - 1) < 7.4
                                || Math.hypot(cx, cz + 1) < 7.4;
                        if (touchesInnerAir) {
                            b.set(cx, ty - LEGACY_CONTROLLER_TY, cz - LEGACY_CONTROLLER_CZ, matcherStorageSlot, ROLE_STORAGE_SLOT);
                        } else {
                            putBlock.accept(new int[]{cx, ty, cz}, casing);
                        }
                    }
                }
            }
        }

        // Inner Ring Top Crown Trim (ty = 14, r ∈ [7.3, 9.85])
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 7.3 || r > 9.85) continue;
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (ax == 0 || az == 0) {
                    putBlock.accept(new int[]{cx, 14, cz}, enlightenedAstral);
                } else if (Math.abs(ax - az) <= 1) {
                    putBlock.accept(new int[]{cx, 14, cz}, memorialBlock);
                } else if (r >= 8.9) {
                    putBlock.accept(new int[]{cx, 14, cz}, casing);
                } else {
                    putBlock.accept(new int[]{cx, 14, cz}, sakuraRiuri);
                }
            }
        }

        // 2c. Radial Celestial Light Bridges (ty = 11..12) linking Inner -> Middle -> Outer Ring
        for (int dist = 10; dist <= 19; dist++) {
            for (int[] d : new int[][]{{0, -1}, {0, 1}, {-1, 0}, {1, 0}}) {
                int x = d[0] * dist;
                int z = d[1] * dist;
                putBlock.accept(new int[]{x, 11, z}, (dist % 2 == 0) ? enlightenedAstral : casing);
                putBlock.accept(new int[]{x, 12, z}, (dist == 14) ? memorialBlock : sakuraRiuri);
                int px = d[1];
                int pz = d[0];
                if (dist == 11 || dist == 17) {
                    putState.accept(new int[]{x + px, 11, z + pz}, crystalSlabTop);
                    putState.accept(new int[]{x - px, 11, z - pz}, crystalSlabTop);
                }
            }
        }
        for (int k = 7; k <= 14; k++) {
            for (int sx : new int[]{-1, 1}) {
                for (int sz : new int[]{-1, 1}) {
                    int x = sx * k;
                    int z = sz * k;
                    double r = Math.hypot(x, z);
                    if (r >= 9.9 && r <= 19.6) {
                        putBlock.accept(new int[]{x, 11, z}, (k % 2 == 0) ? memorialRiuri : casing);
                        // Resting directly on top of ty=11 solid block -> BOTTOM slab
                        putState.accept(new int[]{x, 12, z}, astralSlabBot);
                    }
                }
            }
        }

        // 2d. MIDDLE FLOATING CELESTIAL RING (ty = 10..15, r ∈ [13.5, 15.5])
        for (int cx = -16; cx <= 16; cx++) {
            for (int cz = -16; cz <= 16; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 13.5 || r > 15.5) continue;
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                boolean cardinal = (ax <= 1 || az <= 1);
                boolean diag = (Math.abs(ax - az) <= 1);

                if (r >= 14.0) {
                    putBlock.accept(new int[]{cx, 10, cz}, cardinal ? enlightenedAstral : (diag ? casing : crystalBlock));
                }
                putBlock.accept(new int[]{cx, 11, cz}, cardinal ? casing : (diag ? enlightenedAstral : memorialRiuri));
                putBlock.accept(new int[]{cx, 12, cz}, cardinal ? enlightenedAstral : (diag ? memorialBlock : sakuraRiuri));
                if (r >= 13.8 && r <= 15.2) {
                    putBlock.accept(new int[]{cx, 13, cz}, cardinal ? casing : crystalBlock);
                }
                if (cardinal && (ax == 0 || az == 0)) {
                    putBlock.accept(new int[]{cx, 14, cz}, enlightenedAstral);
                } else if (diag && r >= 14.0 && r <= 15.2) {
                    // Resting on top of ty=13 solid block -> BOTTOM slab
                    putState.accept(new int[]{cx, 14, cz}, astralSlabBot);
                }
            }
        }

        // 2e. OUTER SWEEPING HORIZONTAL PLANISPHERE RING (ty = 11..14, r ∈ [19.4, 21.8], full 45×45 span!)
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 19.4 || r > 21.8) continue;

                double angleDeg = Math.toDegrees(Math.atan2(cz, cx));
                if (angleDeg < 0) angleDeg += 360.0;
                double mod30 = angleDeg % 30.0;
                boolean isClockTick = (mod30 <= 3.0 || mod30 >= 27.0);
                boolean isCardinal = (Math.abs(cx) <= 1 || Math.abs(cz) <= 1);

                if (r >= 19.8 && r <= 21.5) {
                    putBlock.accept(new int[]{cx, 11, cz}, isClockTick ? enlightenedAstral : casing);
                }
                if (isCardinal) {
                    putBlock.accept(new int[]{cx, 12, cz}, (cx == 0 || cz == 0) ? enlightenedAstral : memorialBlock);
                } else if (isClockTick) {
                    putBlock.accept(new int[]{cx, 12, cz}, enlightenedAstral);
                } else if (r >= 20.6) {
                    putBlock.accept(new int[]{cx, 12, cz}, casing);
                } else {
                    putBlock.accept(new int[]{cx, 12, cz}, sakuraRiuri);
                }
                if (r >= 19.9 && r <= 21.4) {
                    if (isClockTick) {
                        putBlock.accept(new int[]{cx, 13, cz}, enlightenedAstral);
                    } else if ((Math.abs(cx) + Math.abs(cz)) % 2 == 0) {
                        putState.accept(new int[]{cx, 13, cz}, crystalSlabBot);
                    } else {
                        putBlock.accept(new int[]{cx, 13, cz}, crystalBlock);
                    }
                }
            }
        }

        // 4 Cardinal Sweeping Astrolabe Pointer Fins on outer rim (extending up to ty = 16)
        for (int[] d : new int[][]{{0, -1}, {0, 1}, {-1, 0}, {1, 0}}) {
            int dx = d[0], dz = d[1];
            putBlock.accept(new int[]{dx * 21, 13, dz * 21}, memorialBlock);
            putBlock.accept(new int[]{dx * 21, 14, dz * 21}, enlightenedAstral);
            putBlock.accept(new int[]{dx * 20, 14, dz * 20}, casing);
            putBlock.accept(new int[]{dx * 20, 15, dz * 20}, crystalBlock);
            // Floating inward pointer tip (air underneath!) -> TOP slab aligns cleanly with pointer fin!
            putState.accept(new int[]{dx * 19, 15, dz * 19}, astralSlabTop);
            putBlock.accept(new int[]{dx * 22, 12, dz * 22}, enlightenedAstral);
        }

        // =====================================================================
        // LAYER 3: OPEN-SKY CELESTIAL ARMILLARY ARCS & FINIALS (ty = 15..26 -> EXACT HEIGHT 27!)
        // =====================================================================
        int[][] arcProfile = {
                {15, 15, 0},
                {15, 16, 1},
                {14, 17, 0},
                {14, 18, 3},
                {13, 19, 0},
                {12, 20, 2},
                {11, 21, 0},
                {10, 22, 3},
                {9, 23, 0},
                {8, 24, 2},
                {7, 25, 0},
                {6, 26, 2}
        };
        for (int[] d : new int[][]{{0, -1}, {0, 1}, {-1, 0}, {1, 0}}) {
            for (int[] pt : arcProfile) {
                int x = d[0] * pt[0];
                int z = d[1] * pt[0];
                int ty = pt[1];
                switch (pt[2]) {
                    case 0 -> putBlock.accept(new int[]{x, ty, z}, casing);
                    case 1 -> putState.accept(new int[]{x, ty, z}, crystalPillarY);
                    case 2 -> putBlock.accept(new int[]{x, ty, z}, enlightenedAstral);
                    default -> putBlock.accept(new int[]{x, ty, z}, memorialRiuri);
                }
            }
            // Floating upper arc filigree tip (air underneath!) -> TOP slab curves cleanly with apex!
            putState.accept(new int[]{d[0] * 5, 26, d[1] * 5}, astralSlabTop);
        }

        // =====================================================================
        // LAYER 4: RESERVED VFX AIR ZONE (ALWAYS CHECKED, REGARDLESS OF TOGGLE)
        // =====================================================================
        MultiblockBlueprint.BlockMatcher matcherVfxAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.multiblock.expected.vfx_air")
        );
        for (int ty = 6; ty <= 26; ty++) {
            for (int cx = -6; cx <= 6; cx++) {
                for (int cz = -6; cz <= 6; cz++) {
                    if (Math.hypot(cx, cz) <= 6.2 && !b.has(cx, ty - LEGACY_CONTROLLER_TY, cz - LEGACY_CONTROLLER_CZ)) {
                        b.set(cx, ty - LEGACY_CONTROLLER_TY, cz - LEGACY_CONTROLLER_CZ, matcherVfxAir, ROLE_VFX_AIR);
                    }
                }
            }
        }

        return b.build();
    }

    public static ValidationResult validate(Level level, BlockPos controllerPos, Direction facing) {
        MultiblockBlueprint blueprint = get();
        MultiblockBlueprint.ScanResult scan = blueprint.scanBlocks(level, controllerPos, facing);
        if (scan.status() == MultiblockBlueprint.Status.UNLOADED) {
            return ValidationResult.unloaded();
        }
        if (scan.status() == MultiblockBlueprint.Status.INVALID) {
            BlockPos failPos = scan.failedWorldPos();
            Component expected = scan.expectedDescription() != null
                    ? scan.expectedDescription()
                    : Component.literal("?");
            String coordStr = failPos != null
                    ? ("[" + failPos.getX() + ", " + failPos.getY() + ", " + failPos.getZ() + "]")
                    : "";
            return ValidationResult.invalid(
                    failPos,
                    Component.translatable("gui.sakuramemorial.planisphere.error.block_mismatch", coordStr, expected)
            );
        }

        List<BlockPos> allUnits = new ArrayList<>();
        List<BlockPos> ignoreComponentUnits = new ArrayList<>();
        Map<SomniumPlanisphereTier, Integer> storageCounts = new EnumMap<>(SomniumPlanisphereTier.class);
        Map<SomniumPlanisphereTier, BlockPos> firstStoragePosByTier = new EnumMap<>(SomniumPlanisphereTier.class);

        SomniumPlanisphereTier parallelTier = SomniumPlanisphereTier.NONE;
        boolean unlimitedThreads = false;
        BlockPos linkUnitPos = null;
        BlockPos anchorUnitPos = null;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int ox = controllerPos.getX();
        int oy = controllerPos.getY();
        int oz = controllerPos.getZ();

        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            String role = entry.role();
            if (ROLE_LINK_UNIT.equals(role)) {
                MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
                BlockPos wp = cursor.immutable();
                linkUnitPos = wp;
                allUnits.add(wp);
                continue;
            }
            if (ROLE_ANCHOR_UNIT.equals(role)) {
                MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
                BlockPos wp = cursor.immutable();
                Block anchorBlk = level.getBlockState(wp).getBlock();
                if (anchorBlk instanceof SomniumPlanisphereUnitBlock unitBlock) {
                    allUnits.add(wp);
                    if (unitBlock.getUnitKind().getCategory() == SomniumPlanisphereUnitKind.Category.ANCHOR) {
                        anchorUnitPos = wp;
                    }
                }
                continue;
            }
            if (!ROLE_STORAGE_SLOT.equals(role) && !ROLE_CORE_UNIT_SLOT.equals(role)) {
                continue;
            }
            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
            BlockPos wp = cursor.immutable();

            Block blk = level.getBlockState(wp).getBlock();
            if (!(blk instanceof SomniumPlanisphereUnitBlock unitBlock)) {
                continue;
            }
            allUnits.add(wp);
            SomniumPlanisphereUnitKind kind = unitBlock.getUnitKind();
            switch (kind.getCategory()) {
                case STORAGE -> {
                    SomniumPlanisphereTier t = kind.getTier();
                    storageCounts.merge(t, 1, Integer::sum);
                    firstStoragePosByTier.putIfAbsent(t, wp);
                }
                case PARALLEL -> parallelTier = SomniumPlanisphereTier.max(parallelTier, kind.getTier());
                case THREAD -> unlimitedThreads = true;
                case LINK -> {
                    if (linkUnitPos != null) {
                        String coordStr = "[" + wp.getX() + ", " + wp.getY() + ", " + wp.getZ() + "]";
                        return ValidationResult.invalid(
                                wp,
                                Component.translatable("gui.sakuramemorial.wonderland.error.duplicate_func", blk.getName(), coordStr)
                        );
                    }
                    linkUnitPos = wp;
                }
                case ANCHOR -> {
                    if (anchorUnitPos != null) {
                        String coordStr = "[" + wp.getX() + ", " + wp.getY() + ", " + wp.getZ() + "]";
                        return ValidationResult.invalid(
                                wp,
                                Component.translatable("gui.sakuramemorial.wonderland.error.duplicate_func", blk.getName(), coordStr)
                        );
                    }
                    anchorUnitPos = wp;
                }
                case IGNORE_COMPONENT -> ignoreComponentUnits.add(wp);
                case BLANK -> {
                }
            }
        }

        StorageCheckOutcome check = validateStorageCounts(storageCounts);
        if (!check.valid()) {
            BlockPos failPos = check.offendingTier() != null ? firstStoragePosByTier.get(check.offendingTier()) : null;
            return ValidationResult.invalid(failPos, check.errorReason());
        }

        return new ValidationResult(
                MultiblockBlueprint.Status.VALID,
                null,
                null,
                linkUnitPos,
                anchorUnitPos,
                List.copyOf(ignoreComponentUnits),
                List.copyOf(allUnits),
                check.totalBytes(),
                check.infiniteStorage(),
                check.genesisStorage(),
                check.highestTier(),
                check.totalUnits(),
                parallelTier,
                unlimitedThreads
        );
    }

    public record StorageCheckOutcome(
            boolean valid,
            BigInteger totalBytes,
            boolean infiniteStorage,
            boolean genesisStorage,
            SomniumPlanisphereTier highestTier,
            int totalUnits,
            @Nullable SomniumPlanisphereTier offendingTier,
            @Nullable Component errorReason
    ) {
    }

    /**
     * Pure storage legality validator enforcing:
     * <ol>
     *   <li>T7 Genesis / T6 Fathomless mutual exclusion: if present, total storage units MUST be exactly 1.</li>
     *   <li>T1–T5 overall cap ONLY (no per-tier cap): combined sum across all installed T1–T5 units must be
     *       strictly less than 1× next-tier single-unit capacity of the highest present tier.</li>
     * </ol>
     */
    public static StorageCheckOutcome validateStorageCounts(Map<SomniumPlanisphereTier, Integer> counts) {
        int totalUnits = 0;
        int genesisCount = counts.getOrDefault(SomniumPlanisphereTier.GENESIS, 0);
        int fathomlessCount = counts.getOrDefault(SomniumPlanisphereTier.FATHOMLESS, 0);
        for (Map.Entry<SomniumPlanisphereTier, Integer> e : counts.entrySet()) {
            int c = Math.max(0, e.getValue());
            totalUnits += c;
        }

        // Rule 1a: T7 Genesis strict mutual exclusion
        if (genesisCount > 0) {
            if (totalUnits > 1) {
                return new StorageCheckOutcome(
                        false, BigInteger.ZERO, false, false, SomniumPlanisphereTier.GENESIS, totalUnits,
                        SomniumPlanisphereTier.GENESIS,
                        Component.translatable("gui.sakuramemorial.planisphere.error.genesis_exclusive", totalUnits)
                );
            }
            return new StorageCheckOutcome(
                    true, GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED, true, true, SomniumPlanisphereTier.GENESIS, 1, null, null
            );
        }

        // Rule 1b: T6 Fathomless strict mutual exclusion
        if (fathomlessCount > 0) {
            if (totalUnits > 1) {
                return new StorageCheckOutcome(
                        false, BigInteger.ZERO, false, false, SomniumPlanisphereTier.FATHOMLESS, totalUnits,
                        SomniumPlanisphereTier.FATHOMLESS,
                        Component.translatable("gui.sakuramemorial.planisphere.error.fathomless_exclusive", totalUnits)
                );
            }
            return new StorageCheckOutcome(
                    true, GenesisTierHelper.LONG_MAX_BIG, true, false, SomniumPlanisphereTier.FATHOMLESS, 1, null, null
            );
        }

        if (totalUnits == 0) {
            return new StorageCheckOutcome(
                    true, BigInteger.ZERO, false, false, SomniumPlanisphereTier.NONE, 0, null, null
            );
        }

        // Rule 2: T1–T5 overall cap ONLY against next tier of highest present tier (strictly less than `<`)
        BigInteger grandTotal = BigInteger.ZERO;
        SomniumPlanisphereTier highestTier = SomniumPlanisphereTier.NONE;

        for (SomniumPlanisphereTier tier : new SomniumPlanisphereTier[]{
                SomniumPlanisphereTier.SAKURA,
                SomniumPlanisphereTier.GLACIAL,
                SomniumPlanisphereTier.ASTRAL,
                SomniumPlanisphereTier.MEMORIAL,
                SomniumPlanisphereTier.MIRACLE
        }) {
            int count = Math.max(0, counts.getOrDefault(tier, 0));
            if (count <= 0) {
                continue;
            }
            highestTier = SomniumPlanisphereTier.max(highestTier, tier);
            grandTotal = grandTotal.add(BigInteger.valueOf(count).multiply(tier.storageBytesBig()));
        }

        BigInteger overallCap = highestTier.nextTierCapBytesBig();
        if (grandTotal.compareTo(overallCap) >= 0) {
            return new StorageCheckOutcome(
                    false, BigInteger.ZERO, false, false, highestTier, totalUnits, highestTier,
                    Component.translatable(
                            "gui.sakuramemorial.planisphere.error.storage_overflow",
                            Component.translatable(highestTier.translationKey()),
                            SomniumPlanisphereTier.formatBytes(grandTotal),
                            SomniumPlanisphereTier.formatBytes(overallCap)
                    )
            );
        }

        return new StorageCheckOutcome(
                true, grandTotal, false, false, highestTier, totalUnits, null, null
        );
    }

    /**
     * Generates the complete default block placement map in template space ({@code 45 × 27 × 45}).
     */
    public static Map<BlockPos, BlockState> buildDefaultTemplateBlocks() {
        MultiblockBlueprint blueprint = get();
        BlockPos min = blueprint.getMinLocal();
        Map<BlockPos, BlockState> out = new LinkedHashMap<>();

        boolean placedStorage = false;

        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            BlockPos local = entry.localOffset();
            BlockPos tPos = local.subtract(min);
            String role = entry.role();

            if (ROLE_VFX_AIR.equals(role)) {
                out.put(tPos, Blocks.AIR.defaultBlockState());
                continue;
            }

            BlockState state = entry.matcher().canonicalState();
            if (ROLE_CORE_UNIT_SLOT.equals(role)) {
                int lx = local.getX();
                int lz = local.getZ();
                if (lx == -2 && lz == -6) {
                    state = ModBlocks.SOMNIUM_PLANISPHERE_LINK_UNIT.get().defaultBlockState();
                } else if (lx == 2 && lz == -6) {
                    state = ModBlocks.SOMNIUM_PLANISPHERE_ANCHOR_UNIT.get().defaultBlockState();
                } else if (lx == 6 && lz == -2) {
                    state = ModBlocks.SOMNIUM_PLANISPHERE_PARALLEL_UNIT_MIRACLE.get().defaultBlockState();
                } else if (lx == -6 && lz == -2) {
                    state = ModBlocks.SOMNIUM_PLANISPHERE_THREAD_UNIT.get().defaultBlockState();
                } else {
                    state = ModBlocks.SOMNIUM_PLANISPHERE_CASING.get().defaultBlockState();
                }
            } else if (ROLE_STORAGE_SLOT.equals(role) && !placedStorage) {
                int ty = local.getY() + CONTROLLER_TY;
                int cz = local.getZ() + CONTROLLER_CZ;
                if (isInnerPedestalSlot(local.getX(), ty, cz) && local.getX() == -3 && cz == -8) {
                    state = ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_MIRACLE.get().defaultBlockState();
                    placedStorage = true;
                }
            }
            out.put(tPos, state);
        }

        // Fill remaining sky/air cells cleanly within 47×44×47 bounds
        for (int ty = 1; ty < HEIGHT; ty++) {
            for (int cx = -HALF; cx <= HALF; cx++) {
                for (int cz = -HALF; cz <= HALF; cz++) {
                    if (Math.hypot(cx, cz) <= 22.8 || (Math.abs(cx) <= 4 && Math.abs(cz) <= 23) || (Math.abs(cz) <= 4 && Math.abs(cx) <= 23)) {
                        BlockPos tPos = new BlockPos(cx, ty - CONTROLLER_TY, cz - CONTROLLER_CZ).subtract(min);
                        out.putIfAbsent(tPos, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }

        return out;
    }
}
