package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.PermafrostPantheonControllerBlock;
import com.sakurarina.sakuramemorial.block.PermafrostPantheonUnitBlock;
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
import net.minecraft.world.level.block.state.properties.WallSide;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reusable 4-direction rotatable multiblock blueprint and runtime validator for the endgame megastructure
 * <b>Permafrost Pantheon</b> (永凍聖殿 — B+C Fusion: Glacial Monolith Cathedral + Snowflake Floor &amp; Sky Halo):
 * <ul>
 *   <li>Exact dimensions: <b>47 wide (X: -23..+23) × 46 high (Y: 0..45) × 47 deep (Z: -23..+23)</b></li>
 *   <li>North elevated "Frost Throne" console (cz=17):
 *       {@code ty=4: [+3 Perf] [+2 FluidIn] [+1 ItemIn] [0 Controller] [-1 ItemOut] [-2 FluidOut] [-3 Perf]}
 *       {@code ty=5:           [+2 Perf] [+1 Perf]  [0 PrismBlock] [-1 Perf]  [-2 Perf]}
 *       backed by a sealed North Snowflake Blind-Portal matching the 4-way symmetric 47×47 base.</li>
 *   <li>Four-quadrant two-tier cloister shrine galleries (4 quadrants × 2 orthogonal 6×3 CTM panels × 2 floors = <b>288 slots</b>):
 *       Pattern / Module / Catalyst / Blank units only. Every row (ty=2..4 on 1F, ty=7..9 on 2F) is reachable without jumping.</li>
 *   <li>12 soaring glacial monolith spires + 8 iridescent flying-buttress arches converging to an open sky crown ring.</li>
 *   <li>Reserved central Cryo-Forge pit &amp; polar aurora beam VFX volume is ALWAYS strictly validated as AIR.</li>
 * </ul>
 */
public final class PermafrostPantheonBlueprint {

    public static final String ROLE_STRUCTURE = "structure";
    public static final String ROLE_CONTROLLER = "controller";
    public static final String ROLE_LINK_UNIT = "link_unit";
    public static final String ROLE_ANCHOR_UNIT = "anchor_unit";
    public static final String ROLE_SHRINE_WALL = "shrine_wall";
    public static final String ROLE_FLUID_INPUT_SLOT = "fluid_input_slot";
    public static final String ROLE_ITEM_INPUT_SLOT = "item_input_slot";
    public static final String ROLE_ITEM_OUTPUT_SLOT = "item_output_slot";
    public static final String ROLE_FLUID_OUTPUT_SLOT = "fluid_output_slot";
    public static final String ROLE_PERF_SLOT = "perf_slot";
    public static final String ROLE_ADDON_PERF_SLOT = "addon_perf_slot";
    public static final String ROLE_VFX_AIR = "vfx_air";

    public static final int SIZE = 47;
    public static final int HEIGHT = 46;
    public static final int HALF = 23;

    /** Total replaceable side-wall slots (4 quadrants × 2 panels × 6 cols × [3 1F + 3 2F] rows = 288). */
    public static final int TOTAL_SHRINE_SLOTS = 288;

    /** Template Y of the controller (Frost Throne dais top is Y=4, controller sits at ty=4). */
    public static final int CONTROLLER_TY = 4;
    /** Template Z of the controller along the sanctuary axis (cz ∈ [-23, +23]). */
    public static final int CONTROLLER_CZ = 17;

    /** Dome / central Cryo-Forge pit center in template coordinates: (cx=0, cz=0). */
    public static final int DOME_CZ = 0;

    /** Legacy pre-rework 43×35×47 origin preserved for Dreamwand one-click dismantle compatibility. */
    private static final int OLD_V1_CONTROLLER_TY = 5;
    private static final int OLD_V1_CONTROLLER_CZ = 15;
    private static final int OLD_V1_DOME_CZ = 6;

    /** Local offset from controller (0,0,0) to central altar beam base (cx=0, ty=2, cz=0). */
    public static final BlockPos ALTAR_BASE_LOCAL = new BlockPos(0, 2 - CONTROLLER_TY, -CONTROLLER_CZ);
    /** Local offset from controller (0,0,0) to floating holographic synthesis focus (cx=0, ty=7, cz=0). */
    public static final BlockPos ALTAR_FOCUS_LOCAL = new BlockPos(0, 7 - CONTROLLER_TY, -CONTROLLER_CZ);

    /** Canonical 6 interchangeable core performance unit slots (template coords cx, ty, cz). */
    public static final int[][] PERF_SLOT_OFFSETS = {
            {3, 4, 17}, {-3, 4, 17},
            {2, 5, 17}, {1, 5, 17}, {-1, 5, 17}, {-2, 5, 17}
    };

    /** Canonical 4 front-row I/O unit slots (template coords cx, ty, cz). */
    public static final int[][] IO_SLOT_OFFSETS = {
            {2, 4, 17}, {1, 4, 17}, {-1, 4, 17}, {-2, 4, 17}
    };

    /** Shrine slot metadata for 3D dynamic plaque placement (canonical plaque faces -Z at yaw=0°). */
    public record ShrineSlotInfo(int cx, int ty, int cz, float inwardYawDeg) {
    }

    private static volatile List<ShrineSlotInfo> cachedShrineSlots;

    public static List<ShrineSlotInfo> getShrineSlots() {
        List<ShrineSlotInfo> list = cachedShrineSlots;
        if (list == null) {
            List<ShrineSlotInfo> built = new ArrayList<>(TOTAL_SHRINE_SLOTS);
            int[] rows = {2, 3, 4, 7, 8, 9};
            for (int sx : new int[]{-1, 1}) {
                for (int sz : new int[]{-1, 1}) {
                    // Panel A: cx = sx * 16, cz = sz * (6..11), faces -sx along X
                    float yawA = sx > 0 ? 90.0F : -90.0F;
                    for (int ty : rows) {
                        for (int dz = 6; dz <= 11; dz++) {
                            built.add(new ShrineSlotInfo(sx * 16, ty, sz * dz, yawA));
                        }
                    }
                    // Panel B: cz = sz * 16, cx = sx * (6..11), faces -sz along Z
                    float yawB = sz > 0 ? 0.0F : 180.0F;
                    for (int ty : rows) {
                        for (int dx = 6; dx <= 11; dx++) {
                            built.add(new ShrineSlotInfo(sx * dx, ty, sz * 16, yawB));
                        }
                    }
                }
            }
            list = List.copyOf(built);
            cachedShrineSlots = list;
        }
        return list;
    }

    public record ValidationResult(
            MultiblockBlueprint.Status status,
            @Nullable BlockPos failedWorldPos,
            @Nullable Component failureReason,
            @Nullable BlockPos linkUnitPos,
            @Nullable BlockPos anchorUnitPos,
            List<BlockPos> allFunctionalWallPositions,
            List<BlockPos> patternUnitPositions,
            List<BlockPos> moduleUnitPositions,
            List<BlockPos> catalystUnitPositions,
            @Nullable BlockPos itemInputPos,
            @Nullable BlockPos itemOutputPos,
            @Nullable BlockPos fluidInputPos,
            @Nullable BlockPos fluidOutputPos,
            PermafrostPantheonTier speedTier,
            PermafrostPantheonTier parallelTier,
            PermafrostPantheonTier threadTier,
            boolean hasUploadUnit,
            boolean hasAnyBlankUnit,
            boolean hasAnyIoUnit,
            boolean hasMultiplicationUnit,
            boolean hasLightningCollapseMatrixUnit
    ) {
        public static ValidationResult unloaded() {
            return new ValidationResult(
                    MultiblockBlueprint.Status.UNLOADED, null, null, null, null,
                    List.of(), List.of(), List.of(), List.of(),
                    null, null, null, null,
                    PermafrostPantheonTier.NONE, PermafrostPantheonTier.NONE, PermafrostPantheonTier.NONE,
                    false, false, false, false, false
            );
        }

        public static ValidationResult invalid(@Nullable BlockPos pos, Component reason) {
            return new ValidationResult(
                    MultiblockBlueprint.Status.INVALID, pos, reason, null, null,
                    List.of(), List.of(), List.of(), List.of(),
                    null, null, null, null,
                    PermafrostPantheonTier.NONE, PermafrostPantheonTier.NONE, PermafrostPantheonTier.NONE,
                    false, false, false, false, false
            );
        }
    }

    private static volatile MultiblockBlueprint cachedBlueprint;
    private static volatile MultiblockBlueprint cachedLegacyV5RearStairwayBlueprint;
    private static volatile MultiblockBlueprint cachedLegacyV4Chamfer30InitialBlueprint;
    private static volatile MultiblockBlueprint cachedLegacyV3Chamfer28Blueprint;
    private static volatile MultiblockBlueprint cachedLegacyV2Initial47Blueprint;
    private static volatile MultiblockBlueprint cachedLegacyV1Blueprint;
    private static volatile Set<Block> cachedWallCtmBlocks;

    private PermafrostPantheonBlueprint() {
    }

    public static MultiblockBlueprint get() {
        MultiblockBlueprint bp = cachedBlueprint;
        if (bp == null) {
            synchronized (PermafrostPantheonBlueprint.class) {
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
     * Preserved pre-rework 43×35×47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV1Blueprint() {
        MultiblockBlueprint bp = cachedLegacyV1Blueprint;
        if (bp == null) {
            synchronized (PermafrostPantheonBlueprint.class) {
                bp = cachedLegacyV1Blueprint;
                if (bp == null) {
                    bp = buildLegacyV1Blueprint();
                    cachedLegacyV1Blueprint = bp;
                }
            }
        }
        return bp;
    }


    /**
     * Preserved v5 (rear service stairway) 47×46×47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    private static MultiblockBlueprint buildLegacyV5RearStairwayBlueprint() {
        Block casing = ModBlocks.PERMAFROST_PANTHEON_CASING.get();
        Block glass = ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get();
        Block controller = ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get();
        Block blankUnit = ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.PERMAFROST_PANTHEON_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.PERMAFROST_PANTHEON_ANCHOR_UNIT.get();

        Block blueIce = Blocks.BLUE_ICE;
        Block packedIce = Blocks.PACKED_ICE;
        Block smoothQuartz = Blocks.SMOOTH_QUARTZ;
        Block quartzBricks = Blocks.QUARTZ_BRICKS;
        Block chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK;
        Block calcite = Blocks.CALCITE;
        Block prismBlock = ModBlocks.GLACIAL_PRISM_BLOCK.get();
        Block prismWall = ModBlocks.GLACIAL_PRISM_WALL.get();

        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState slabBot = slab(SlabType.BOTTOM);

        // 1. Interior 288 shrine slots (4 quadrants × 2 orthogonal 6×3 panels × 2 floors = 288)
        Set<Block> shrineAllowed = Set.of(
                blankUnit,
                ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_MODULE_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_CATALYST_UNIT.get()
        );
        MultiblockBlueprint.BlockMatcher matcherShrineWall = MultiblockBlueprint.BlockMatcher.anyOf(
                shrineAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.shrine_wall")
        );

        // 2. Front row 4 I/O slots: corresponding I/O unit, Blank Unit, OR Permafrost Pantheon Casing
        MultiblockBlueprint.BlockMatcher matcherFluidIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_input")
        );
        MultiblockBlueprint.BlockMatcher matcherItemIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_input")
        );
        MultiblockBlueprint.BlockMatcher matcherItemOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_output")
        );
        MultiblockBlueprint.BlockMatcher matcherFluidOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_output")
        );

        // 3. 6 interchangeable core functional slots
        Set<Block> perfAllowed = new LinkedHashSet<>();
        perfAllowed.add(blankUnit);
        perfAllowed.add(casing);
        perfAllowed.add(linkUnit);
        perfAllowed.add(anchorUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isCoreFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    perfAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                perfAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.perf_slot")
        );
        Set<Block> addonPerfAllowed = new LinkedHashSet<>();
        addonPerfAllowed.add(casing);
        addonPerfAllowed.add(blankUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isAddonFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    addonPerfAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherAddonPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                addonPerfAllowed,
                casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.addon_perf_slot")
        );

        MultiblockBlueprint.BlockMatcher matcherVfxAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.multiblock.expected.vfx_air")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("permafrost_pantheon");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // =====================================================================
        // SECTION 1: SOLID 47×47 GROUND FOUNDATION (ty = 0, ZERO exposed inner tiles!)
        // =====================================================================
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inPantheonGround(cx, cz)) continue;
                double r = Math.hypot(cx, cz);
                boolean exposedEdge = r >= 20.6
                        || !inPantheonGround(cx + 1, cz)
                        || !inPantheonGround(cx - 1, cz)
                        || !inPantheonGround(cx, cz + 1)
                        || !inPantheonGround(cx, cz - 1);
                if (r <= 1.6) {
                    putBlock.accept(new int[]{cx, 0, cz}, prismBlock);
                } else if (r <= 3.7) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((cx + cz) & 1) == 0 ? blueIce : packedIce);
                } else if (exposedEdge) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((Math.abs(cx) + Math.abs(cz)) % 4 == 0) ? blueIce : casing);
                } else {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // =====================================================================
        // SECTION 2: C2 SNOWFLAKE MIRROR-ICE PLAZA FLOOR (ty = 1, 0 glass!) & B3 SUNKEN PIT (r <= 3.6)
        // =====================================================================
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                if (cz >= 18 && Math.abs(cx) <= 5) continue; // North rear porch & stairs handled cleanly by Section 4!
                double r = Math.hypot(cx, cz);
                if (r > 21.8 && Math.abs(cx) > 4 && Math.abs(cz) > 4) continue;
                if (r <= 3.6) continue; // Sunken abyssal cryo-forge pit!
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (r <= 4.6) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 0 || az == 0 || ax == az) ? blueIce : casing);
                    putState.accept(new int[]{cx, 2, cz}, slabBot);
                } else if (ax == 0 || az == 0 || ax == az) {
                    // 8-pointed snowflake crystalline rays
                    boolean node = (ax % 4 == 0 && az % 4 == 0) && r <= 17.0;
                    putBlock.accept(new int[]{cx, 1, cz}, node ? prismBlock : (r <= 14.0 ? blueIce : chiseledQuartz));
                } else if (Math.abs(r - 8.2) < 0.55 || Math.abs(r - 12.2) < 0.55) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 4 || az == 4) ? prismBlock : blueIce);
                } else if (r > 20.5) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                } else {
                    int tx = Math.floorDiv(cx + 1, 2);
                    int tz = Math.floorDiv(cz + 1, 2);
                    putBlock.accept(new int[]{cx, 1, cz}, ((tx + tz) & 1) == 0 ? smoothQuartz : (Math.abs(tx - tz) % 2 == 0 ? packedIce : calcite));
                }
            }
        }

        // Ground-flush 2-step portal stairs at South (cz=-23), West (cx=-23), East (cx=+23)
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.WEST, Direction.EAST}) {
            // Note: Direction.NORTH has stepZ=-1 (South portal at cz=-23 in template space)
            int dx = dir.getStepX();
            int dz = dir.getStepZ();
            int px = -dz;
            int pz = dx;
            Direction inwardFacing = dir.getOpposite();
            for (int step = 0; step < 2; step++) {
                int dist = 23 - step;
                for (int w = -3; w <= 3; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    for (int ty = 0; ty < step; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, casing);
                    }
                    putState.accept(new int[]{x, step, z}, stairs(inwardFacing, Half.BOTTOM));
                }
                // Flanking low cheek walls at |w| == 4 (1 block above step)
                int wallTop = step + 1;
                for (int s : new int[]{-4, 4}) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= wallTop; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, ty == wallTop ? blueIce : casing);
                    }
                }
            }
            // Threshold landing flush behind stairs (dist = 21, |w| <= 3)
            for (int w = -3; w <= 3; w++) {
                int x = dx * 21 + px * w;
                int z = dz * 21 + pz * w;
                putBlock.accept(new int[]{x, 0, z}, casing);
                putBlock.accept(new int[]{x, 1, z}, w == 0 ? prismBlock : (Math.abs(w) == 3 ? blueIce : smoothQuartz));
            }
            // Portal arch jamb piers flanking the 7-wide avenue (|w| == 4, dist = 20..21)
            for (int s : new int[]{-4, 4}) {
                int x20 = dx * 20 + px * s;
                int z20 = dz * 20 + pz * s;
                int x21 = dx * 21 + px * s;
                int z21 = dz * 21 + pz * s;
                for (int ty = 0; ty <= 11; ty++) {
                    putState.accept(new int[]{x20, ty, z20}, (ty <= 2 || ty >= 10) ? casing.defaultBlockState() : pillarY);
                    putBlock.accept(new int[]{x21, ty, z21}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                }
                putBlock.accept(new int[]{x20, 12, z20}, blueIce);
                putBlock.accept(new int[]{x21, 12, z21}, blueIce);
            }
        }

        // =====================================================================
        // SECTION 3: FOUR-QUADRANT 2-STORY CLOISTER GALLERIES (4 × 72 = 288 SHRINE SLOTS)
        //            + 4 SMOOTH QUADRANT STAIRCASES (ty = 1 -> 6)
        //            + SEALED OUTER CURTAIN WALL (ZERO grass/void leaks!)
        // =====================================================================
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                // 3a. Solid backing walls & piers framing Panel A (|cx|=16) and Panel B (|cz|=16)
                for (int ty = 1; ty <= 11; ty++) {
                    // Panel A backing wall (cx = sx*17, cz = sz*(5..12))
                    for (int dz = 5; dz <= 12; dz++) {
                        boolean pier = (dz == 5 || dz == 12);
                        Block blk = (ty == 1 || ty == 6 || ty == 11) ? casing
                                : (pier ? ((ty == 3 || ty == 8) ? prismBlock : blueIce) : quartzBricks);
                        putBlock.accept(new int[]{sx * 17, ty, sz * dz}, blk);
                    }
                    // Panel B backing wall (cz = sz*17, cx = sx*(5..12))
                    for (int dx = 5; dx <= 12; dx++) {
                        boolean pier = (dx == 5 || dx == 12);
                        Block blk = (ty == 1 || ty == 6 || ty == 11) ? casing
                                : (pier ? ((ty == 3 || ty == 8) ? prismBlock : blueIce) : quartzBricks);
                        putBlock.accept(new int[]{sx * dx, ty, sz * 17}, blk);
                    }
                    // Panel A side piers & horizontal bands (cx = sx*16, cz = sz*(5..12))
                    for (int dz = 5; dz <= 12; dz++) {
                        boolean pier = (dz == 5 || dz == 12);
                        boolean band = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                        if (pier || band) {
                            Block blk = (pier && (ty == 3 || ty == 8)) ? prismBlock
                                    : (band && (ty == 5 || ty == 10) ? blueIce : casing);
                            putBlock.accept(new int[]{sx * 16, ty, sz * dz}, blk);
                        }
                    }
                    // Panel B side piers & horizontal bands (cz = sz*16, cx = sx*(5..12))
                    for (int dx = 5; dx <= 12; dx++) {
                        boolean pier = (dx == 5 || dx == 12);
                        boolean band = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                        if (pier || band) {
                            Block blk = (pier && (ty == 3 || ty == 8)) ? prismBlock
                                    : (band && (ty == 5 || ty == 10) ? blueIce : casing);
                            putBlock.accept(new int[]{sx * dx, ty, sz * 16}, blk);
                        }
                    }
                    // 45° chamfered corner cloister wall (|cx| + |cz| == 30) with wide open 2F passage (#1!)
                    boolean bandY = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                    putBlock.accept(new int[]{sx * 16, ty, sz * 13}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 13, ty, sz * 16}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 17, ty, sz * 13}, bandY ? casing : quartzBricks);
                    putBlock.accept(new int[]{sx * 13, ty, sz * 17}, bandY ? casing : quartzBricks);
                    putBlock.accept(new int[]{sx * 16, ty, sz * 14}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 14, ty, sz * 16}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 15, ty, sz * 15}, bandY ? casing : glass);
                    putBlock.accept(new int[]{sx * 16, ty, sz * 15}, bandY ? casing : blueIce);
                    putBlock.accept(new int[]{sx * 15, ty, sz * 16}, bandY ? casing : blueIce);
                }
                // Cap chamfered corner wall at ty = 12
                for (int[] capPt : new int[][]{{16, 13}, {17, 13}, {13, 16}, {13, 17}, {16, 14}, {15, 15}, {14, 16}, {16, 15}, {15, 16}}) {
                    putState.accept(new int[]{sx * capPt[0], 12, sz * capPt[1]}, slabBot);
                }

                // 3b. Curved outer sealed curtain wall (17.2 <= r <= 21.05, ty = 1..11) + solid avenue return walls
                for (int dx = 5; dx <= 21; dx++) {
                    for (int dz = 5; dz <= 21; dz++) {
                        double r = Math.hypot(dx, dz);
                        if (r < 17.2 || r > 21.05) continue;
                        // Keep interior walkways, shrine walls & chamfered corner completely clear while preserving outer drum & return walls!
                        if (dx <= 15 && dz <= 15) continue;
                        if ((dx == 16 && dz <= 14) || (dz == 16 && dx <= 14)) continue;
                        if (dx >= 14 && dz >= 14 && (dx + dz) <= 30) continue;
                        int cx = sx * dx;
                        int cz = sz * dz;
                        // Keep North Frost Throne & rear pipe porch (cz >= 18, |cx| <= 5) handled by Section 4
                        if (sz > 0 && cz >= 18 && dx <= 5) continue;
                        if (b.has(cx, 2 - CONTROLLER_TY, cz - CONTROLLER_CZ)) continue;
                        if (r >= 19.4 || dx == 5 || dz == 5) {
                            for (int ty = 1; ty <= 11; ty++) {
                                putBlock.accept(new int[]{cx, ty, cz}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                            }
                            putState.accept(new int[]{cx, 12, cz}, slabBot);
                        } else {
                            putBlock.accept(new int[]{cx, 1, cz}, casing);
                            putBlock.accept(new int[]{cx, 11, cz}, casing);
                            putState.accept(new int[]{cx, 12, cz}, slabBot);
                        }
                    }
                }
                // Cap the top of shrine backing walls & panel rims at ty = 12
                for (int d = 5; d <= 13; d++) {
                    putState.accept(new int[]{sx * 16, 12, sz * d}, slabBot);
                    putState.accept(new int[]{sx * 17, 12, sz * d}, slabBot);
                    putState.accept(new int[]{sx * d, 12, sz * 16}, slabBot);
                    putState.accept(new int[]{sx * d, 12, sz * 17}, slabBot);
                }

                // 3c. 2F Mezzanine Balcony (ty = 6, wide open passage to |cx|+|cz|==30 chamfered wall #1!)
                for (int ax = 13; ax <= 15; ax++) {
                    for (int az = 4; az <= 13; az++) {
                        Block fBlk = (ax == 13 && (az == 6 || az == 13)) ? blueIce
                                : (ax == 14 && (az == 8 || az == 10)) ? prismBlock
                                : (((ax + az) & 1) == 0 ? smoothQuartz : quartzBricks);
                        putBlock.accept(new int[]{sx * ax, 6, sz * az}, fBlk);
                    }
                }
                for (int ax = 5; ax <= 13; ax++) {
                    for (int az = 13; az <= 15; az++) {
                        Block fBlk = (az == 13 && (ax == 5 || ax == 13)) ? blueIce
                                : (az == 14 && (ax == 8 || ax == 10)) ? prismBlock
                                : (((ax + az) & 1) == 0 ? smoothQuartz : quartzBricks);
                        putBlock.accept(new int[]{sx * ax, 6, sz * az}, fBlk);
                    }
                }
                for (int[] cornerPt : new int[][]{{14, 14}, {15, 14}, {14, 15}}) {
                    putBlock.accept(new int[]{sx * cornerPt[0], 6, sz * cornerPt[1]}, smoothQuartz);
                }
                // Mezzanine support columns (ty = 2..5): 1 corner column at {13,13} + outer column at {5,13} (#4!)
                for (int[] col : new int[][]{{13, 6}, {13, 13}, {5, 13}}) {
                    for (int ty = 2; ty <= 5; ty++) {
                        putState.accept(new int[]{sx * col[0], ty, sz * col[1]}, (ty == 2 || ty == 5) ? casing.defaultBlockState() : pillarY);
                    }
                }
                // Connected Glacial Prism Wall balustrades along inner edge of 2F balcony (ty = 7)
                // Panel A edge: |cx| = 13, |cz| = 6..13 (|cz| = 4..5 left open for stair landing!)
                for (int dz = 6; dz <= 13; dz++) {
                    boolean isPost = (dz == 6 || dz == 13);
                    if (isPost) {
                        putBlock.accept(new int[]{sx * 13, 7, sz * dz}, chiseledQuartz);
                    } else {
                        putState.accept(new int[]{sx * 13, 7, sz * dz}, connectedWall(prismWall, true, true, false, false));
                    }
                }
                // Panel B edge: |cz| = 13, |cx| = 5..12
                for (int dx = 5; dx <= 12; dx++) {
                    if (dx == 5) {
                        putBlock.accept(new int[]{sx * 5, 7, sz * 13}, chiseledQuartz);
                    } else {
                        putState.accept(new int[]{sx * dx, 7, sz * 13}, connectedWall(prismWall, false, false, true, true));
                    }
                }
                // Safety end-return rail on Panel B edge onto structural pier (|cx| = 5, |cz| = 14..15 — clear of col 6!)
                for (int dz = 14; dz <= 15; dz++) {
                    putState.accept(new int[]{sx * 5, 7, sz * dz}, connectedWall(prismWall, true, true, false, false));
                }

                // 3d. Straight 2-wide Quadrant Staircase (|cz| = 4..5, |cx| = 8..12, ty = 2..6 -> lands on ty = 6 balcony!)
                Direction climbFacing = sx > 0 ? Direction.EAST : Direction.WEST;
                Direction backFacing = climbFacing.getOpposite();
                for (int step = 0; step < 5; step++) {
                    int ax = 8 + step;
                    int sy = 2 + step;
                    for (int dz = 4; dz <= 5; dz++) {
                        putState.accept(new int[]{sx * ax, sy, sz * dz}, stairs(climbFacing, Half.BOTTOM));
                        if (step > 0) {
                            putState.accept(new int[]{sx * ax, sy - 1, sz * dz}, stairs(backFacing, Half.TOP));
                        }
                    }
                    // Flanking low stepped cheek walls + prism-wall guardrail at |cz| = 3 & |cz| = 6
                    for (int dz : new int[]{3, 6}) {
                        for (int ty = 1; ty <= sy; ty++) {
                            putBlock.accept(new int[]{sx * ax, ty, sz * dz}, ty == sy ? blueIce : casing);
                        }
                        putState.accept(new int[]{sx * ax, sy + 1, sz * dz}, connectedWall(prismWall, false, false, true, true));
                    }
                }
                // Connect stair top cheek post at |cx| = 13, |cz| = 3 cleanly
                putBlock.accept(new int[]{sx * 13, 6, sz * 3}, casing);
                putBlock.accept(new int[]{sx * 13, 7, sz * 3}, chiseledQuartz);
                for (int ty = 2; ty <= 5; ty++) {
                    putState.accept(new int[]{sx * 13, ty, sz * 3}, pillarY);
                }
            }
        }

        // 3e. Register ALL 288 Shrine Unit Slots via canonical getShrineSlots()
        for (ShrineSlotInfo slot : getShrineSlots()) {
            b.set(slot.cx(), slot.ty() - CONTROLLER_TY, slot.cz() - CONTROLLER_CZ, matcherShrineWall, ROLE_SHRINE_WALL);
        }

        // =====================================================================
        // SECTION 4: NORTH "FROST THRONE" HIGH ALTAR (cz = 13..20), REAR PIPE ALCOVE,
        //            AURORA ROSE WINDOW & SWEEPING ICE-WINGS (ty = 1..45)
        // =====================================================================
        // Dais steps ascending toward +Z (FACING = SOUTH for Half.BOTTOM climbing +Z)
        for (int cx = -3; cx <= 3; cx++) {
            putState.accept(new int[]{cx, 2, 13}, stairs(Direction.SOUTH, Half.BOTTOM));
            putBlock.accept(new int[]{cx, 2, 14}, casing);
            putState.accept(new int[]{cx, 3, 14}, stairs(Direction.SOUTH, Half.BOTTOM));
        }
        // Dais deck (ty = 2..3, |cx| <= 4, cz = 15..16)
        for (int cx = -4; cx <= 4; cx++) {
            for (int cz = 15; cz <= 16; cz++) {
                putBlock.accept(new int[]{cx, 2, cz}, casing);
                putBlock.accept(new int[]{cx, 3, cz}, (Math.abs(cx) == 4 || Math.abs(cx) == 0) ? blueIce : quartzBricks);
            }
        }
        // Flanking dais cheek steps at |cx| == 4
        for (int sx : new int[]{-4, 4}) {
            putBlock.accept(new int[]{sx, 2, 13}, blueIce);
            putBlock.accept(new int[]{sx, 2, 14}, casing);
            putBlock.accept(new int[]{sx, 3, 14}, chiseledQuartz);
            for (int ty = 4; ty <= 11; ty++) {
                putState.accept(new int[]{sx, ty, 17}, (ty == 4 || ty == 11) ? casing.defaultBlockState() : pillarY);
            }
        }
        // Solid rear pipe-service porch terrace (ty = 1..3, |cx| <= 3, cz = 17..19) + 4 continuous ground-flush rear stairs (cz = 23 -> 20)
        for (int cx = -3; cx <= 3; cx++) {
            for (int cz = 17; cz <= 19; cz++) {
                for (int ty = 1; ty <= 3; ty++) {
                    Block blk = (ty == 3) ? (cx == 0 ? prismBlock : smoothQuartz) : casing;
                    putBlock.accept(new int[]{cx, ty, cz}, blk);
                }
            }
        }
        for (int step = 0; step < 4; step++) {
            int cz = 23 - step; // 23 (ty=0), 22 (ty=1), 21 (ty=2), 20 (ty=3)
            for (int cx = -3; cx <= 3; cx++) {
                for (int ty = 0; ty < step; ty++) {
                    putBlock.accept(new int[]{cx, ty, cz}, casing);
                }
                putState.accept(new int[]{cx, step, cz}, stairs(Direction.NORTH, Half.BOTTOM));
            }
            // Flanking stepped cheek curbs at |cx| == 4 (ty = 0 .. step + 1, capped with blueIce)
            int wallTop = step + 1;
            for (int sx : new int[]{-4, 4}) {
                for (int ty = 0; ty <= wallTop; ty++) {
                    putBlock.accept(new int[]{sx, ty, cz}, ty == wallTop ? blueIce : casing);
                }
            }
        }

        // Front Controller row (ty = 4, cz = 17) — EXACT preserved slot order!
        b.set(3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);
        b.set(2, 0, 0, matcherFluidIn, ROLE_FLUID_INPUT_SLOT);
        b.set(1, 0, 0, matcherItemIn, ROLE_ITEM_INPUT_SLOT);
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(PermafrostPantheonControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        b.set(-1, 0, 0, matcherItemOut, ROLE_ITEM_OUTPUT_SLOT);
        b.set(-2, 0, 0, matcherFluidOut, ROLE_FLUID_OUTPUT_SLOT);
        b.set(-3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);

        // Exposed upper functional unit row (ty = 5, cz = 17)
        for (int cx : new int[]{-3, -2, -1, 1, 2, 3}) {
            b.set(cx, 5 - CONTROLLER_TY, 0, matcherPerfSlot, ROLE_PERF_SLOT);
        }
        putBlock.accept(new int[]{0, 5, 17}, prismBlock);

        // Seal North rear flanking buttresses (±5, ty=1..12, cz=18..19) & porch pilasters (±4, ty=1..12, cz=18..19)
        for (int sx : new int[]{-1, 1}) {
            for (int cz = 18; cz <= 19; cz++) {
                for (int ty = 1; ty <= 11; ty++) {
                    putBlock.accept(new int[]{sx * 5, ty, cz}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                    if (ty <= 3) {
                        putBlock.accept(new int[]{sx * 4, ty, cz}, casing);
                    } else if (ty == 6 || ty == 11) {
                        putBlock.accept(new int[]{sx * 4, ty, cz}, blueIce);
                    } else {
                        putState.accept(new int[]{sx * 4, ty, cz}, cz == 19 ? pillarY : casing.defaultBlockState());
                    }
                }
                putState.accept(new int[]{sx * 5, 12, cz}, slabBot);
                putState.accept(new int[]{sx * 4, 12, cz}, slabBot);
            }
        }
        // Solid arched lintel hood at ty = 6 above console (cz = 17..19) + sloped weather-hood roof (ty = 7, cz = 19)
        // Rear pipe alcove: (±1..±2, ty=4..5, cz=18..23) is intentionally LEFT OPEN AIR!
        for (int cx = -3; cx <= 3; cx++) {
            putBlock.accept(new int[]{cx, 6, 17}, Math.abs(cx) <= 2 ? blueIce : casing);
            putBlock.accept(new int[]{cx, 6, 18}, Math.abs(cx) <= 2 ? blueIce : casing);
            putBlock.accept(new int[]{cx, 6, 19}, casing);
            putState.accept(new int[]{cx, 7, 19}, stairs(Direction.NORTH, Half.BOTTOM));
        }
        // Frame the open rear pipe alcove (ty = 4..5; leave ±1..±2 ty=4..5 open!)
        for (int ty = 4; ty <= 5; ty++) {
            putBlock.accept(new int[]{0, ty, 18}, ty == 4 ? blueIce : prismBlock);
            for (int sx : new int[]{-1, 1}) {
                putBlock.accept(new int[]{sx * 3, ty, 18}, casing);
                putState.accept(new int[]{sx * 3, ty, 19}, pillarY);
            }
        }
        // Connect (±5, ty=1..12, cz=17) seamlessly into Panel B piers
        for (int sx : new int[]{-5, 5}) {
            for (int ty = 1; ty <= 12; ty++) {
                putBlock.accept(new int[]{sx, ty, 17}, (ty == 3 || ty == 8) ? prismBlock : (ty == 1 || ty == 6 || ty == 11 ? blueIce : casing));
            }
        }
        // Solid architecturally patterned reredos masonry bridging ty = 7..12 seamlessly up to the Rose Window rim
        for (int ty = 7; ty <= 12; ty++) {
            for (int cx = -5; cx <= 5; cx++) {
                if (Math.hypot(cx, ty - 16) < 6.0) continue;
                Block backBlk = Math.abs(cx) >= 4 ? casing
                        : ((cx == 0 && ty == 8) ? prismBlock : (ty == 10 ? blueIce : smoothQuartz));
                putBlock.accept(new int[]{cx, ty, 18}, backBlk);
                if (ty <= 11) {
                    putBlock.accept(new int[]{cx, ty, 17}, backBlk);
                } else {
                    putState.accept(new int[]{cx, 12, 17}, slabBot);
                }
            }
        }

        // Giant Circular Aurora Rose Window Wall (cz = 18, centered at (0, 16, 18), R = 6.2)
        for (int ty = 7; ty <= 25; ty++) {
            for (int cx = -7; cx <= 7; cx++) {
                int dy = ty - 16;
                double d = Math.hypot(cx, dy);
                if (d > 7.4) continue;
                if (d >= 6.0) {
                    putBlock.accept(new int[]{cx, ty, 18}, ((Math.abs(cx) + Math.abs(dy)) % 2 == 0) ? blueIce : casing);
                } else if (d <= 1.2) {
                    putBlock.accept(new int[]{cx, ty, 18}, prismBlock);
                } else if (cx == 0 || dy == 0 || Math.abs(cx) == Math.abs(dy) || Math.abs(d - 3.6) < 0.45) {
                    putBlock.accept(new int[]{cx, ty, 18}, d < 3.2 ? smoothQuartz : blueIce);
                } else {
                    putBlock.accept(new int[]{cx, ty, 18}, glass);
                }
            }
        }
        // Side ties anchoring the Rose Window base down onto the Panel B buttresses at (±6, 1..20, 18..20)
        for (int sx : new int[]{-1, 1}) {
            putLine6(putBlock, sx * 7, 16, 18, sx * 6, 16, 20, casing);
            putLine6(putBlock, sx * 7, 10, 18, sx * 6, 10, 20, casing);
        }

        // Sweeping B3 Ice-Wings flanking the Aurora Rose Window (cz = 18, 6-connected feathers!)
        for (int sx : new int[]{-1, 1}) {
            // Main sweeping upper wing feather starting outside Rose Window rim (6,16) -> (13,33)
            int[][] wingPath = {
                    {6, 16}, {8, 20}, {10, 24}, {12, 29}, {13, 33}
            };
            for (int i = 0; i < wingPath.length - 1; i++) {
                putLine6(putBlock, sx * wingPath[i][0], wingPath[i][1], 18,
                        sx * wingPath[i + 1][0], wingPath[i + 1][1], 18, blueIce);
                putLine6(putBlock, sx * (wingPath[i][0] + 1), wingPath[i][1] + 1, 18,
                        sx * (wingPath[i + 1][0] + 1), wingPath[i + 1][1] + 1, 18, i % 2 == 0 ? glass : packedIce);
            }
            // Secondary middle wing feather (7,13) -> (12,24)
            putLine6(putBlock, sx * 7, 13, 18, sx * 10, 18, 18, packedIce);
            putLine6(putBlock, sx * 10, 18, 18, sx * 12, 24, 18, blueIce);
            // Lower wing accent connecting to monolith (6,20)
            putLine6(putBlock, sx * 6, 12, 18, sx * 6, 12, 20, casing);
        }

        // Central Frost Throne Spire rising cleanly up to ty = 45 (EXACT HEIGHT = 46!)
        for (int ty = 22; ty <= 45; ty++) {
            Block blk = (ty % 5 == 0) ? prismBlock : (ty >= 36 ? blueIce : (ty % 2 == 0 ? casing : smoothQuartz));
            putBlock.accept(new int[]{0, ty, 18}, blk);
            if (ty <= 34) {
                putBlock.accept(new int[]{-1, ty, 18}, ty % 3 == 0 ? blueIce : casing);
                putBlock.accept(new int[]{1, ty, 18}, ty % 3 == 0 ? blueIce : casing);
            } else if (ty <= 40) {
                putBlock.accept(new int[]{-1, ty, 18}, packedIce);
                putBlock.accept(new int[]{1, ty, 18}, packedIce);
            }
        }

        // =====================================================================
        // SECTION 5: 12 GLACIAL MONOLITH SPIRES, 8 FLYING-BUTTRESS ARCHES & OPEN SKY CROWN RING
        // =====================================================================
        int[][] monoliths = {
                {-16, -16, 37}, {16, -16, 37}, {-16, 16, 37}, {16, 16, 37},
                {-6, -20, 33}, {6, -20, 33}, {-6, 20, 33}, {6, 20, 33},
                {-20, -6, 33}, {20, -6, 33}, {-20, 6, 33}, {20, 6, 33}
        };
        for (int[] m : monoliths) {
            int mx = m[0], mz = m[1], topH = m[2];
            // Grounded octagonal-chamfered 3×3 base plinth (ty = 1..4)
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(mx + dx) == 17 && Math.abs(mz + dz) == 17) continue;
                    if (Math.abs(mx) == 16 && Math.abs(mz) == 16 && Math.abs(mx + dx) == 15 && Math.abs(mz + dz) == 15) continue;
                    for (int ty = 1; ty <= 4; ty++) {
                        boolean center = (dx == 0 && dz == 0);
                        boolean corner = (Math.abs(dx) == 1 && Math.abs(dz) == 1);
                        if (ty >= 4 && corner) continue;
                        putBlock.accept(new int[]{mx + dx, ty, mz + dz}, center ? blueIce : casing);
                    }
                }
            }
            // Tapering faceted monolith shaft
            for (int ty = 5; ty <= topH; ty++) {
                Block shaft = (ty == topH - 2) ? prismBlock : (ty >= topH - 6 ? blueIce : (ty % 3 == 0 ? packedIce : casing));
                putBlock.accept(new int[]{mx, ty, mz}, shaft);
                if (ty <= 24) {
                    putBlock.accept(new int[]{mx + 1, ty, mz}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx - 1, ty, mz}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx, ty, mz + 1}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx, ty, mz - 1}, ty % 4 == 0 ? blueIce : smoothQuartz);
                } else if (ty <= topH - 5) {
                    // Slender chamfer buttresses
                    putBlock.accept(new int[]{mx + (mx > 0 ? -1 : 1), ty, mz}, packedIce);
                    putBlock.accept(new int[]{mx, ty, mz + (mz > 0 ? -1 : 1)}, packedIce);
                }
            }
        }

        // Open Octagonal Sky Crown Ring (7.8 <= r <= 9.2, ty = 35..36; r < 7.8 is 100% OPEN SKY!)
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 7.8 || r > 9.2) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                boolean cardinal = (ax == 0 || az == 0);
                boolean diag = (ax == az);
                putBlock.accept(new int[]{cx, 35, cz}, (cardinal || diag) ? blueIce : casing);
                if (r >= 7.8 && r <= 9.2) {
                    putBlock.accept(new int[]{cx, 36, cz}, (cardinal || diag) ? prismBlock : smoothQuartz);
                }
            }
        }

        // 8 Sweeping 6-Connected Flying-Buttress Arches (ty = 21 -> 35) + 8 Crown Pinnacles (ty = 37..40)
        for (int k = 0; k < 8; k++) {
            double ang = Math.PI * 2.0 * k / 8.0;
            double dirX = Math.cos(ang);
            double dirZ = Math.sin(ang);
            boolean isCardinal = (k % 2 == 0);
            int prevX = (int) Math.round(dirX * (isCardinal ? 19.0 : 22.6));
            int prevZ = (int) Math.round(dirZ * (isCardinal ? 19.0 : 22.6));
            int prevY = 21;

            // Anchor cardinal arches down to their supporting walls/piers (South/East/West portals or North rose frame!)
            if (isCardinal) {
                if (prevZ == 19 && prevX == 0) {
                    putLine6(putBlock, 0, 21, 18, 0, 21, 19, casing);
                } else {
                    // Connect cardinal arch springer to nearest twin monolith pair (±6, ±20) or (±20, ±6)
                    if (Math.abs(prevZ) >= Math.abs(prevX)) {
                        int az = prevZ > 0 ? 20 : -20;
                        putLine6(putBlock, -6, 21, az, 6, 21, az, casing);
                        putLine6(putBlock, 0, 21, az, prevX, 21, prevZ, casing);
                    } else {
                        int ax = prevX > 0 ? 20 : -20;
                        putLine6(putBlock, ax, 21, -6, ax, 21, 6, casing);
                        putLine6(putBlock, ax, 21, 0, prevX, 21, prevZ, casing);
                    }
                }
            }

            int steps = 12;
            for (int s = 1; s <= steps; s++) {
                double t = s / (double) steps;
                double r = (isCardinal ? 19.0 : 22.6) * (1.0 - t) + 8.5 * t;
                int y = (int) Math.round(21.0 + 14.0 * Math.sin(t * Math.PI * 0.5));
                int nx = (int) Math.round(dirX * r);
                int nz = (int) Math.round(dirZ * r);
                putLine6(putBlock, prevX, prevY, prevZ, nx, y, nz, s % 3 == 0 ? blueIce : casing);
                // 2-block-tall iridescent aurora glass web tucked cleanly under the arch spine
                if (t > 0.10 && t < 0.90) {
                    putBlock.accept(new int[]{nx, y - 1, nz}, glass);
                    if (t > 0.20 && t < 0.80) {
                        putBlock.accept(new int[]{nx, y - 2, nz}, glass);
                    }
                }
                prevX = nx;
                prevZ = nz;
                prevY = y;
            }
            // Ensure crisp junction directly onto sky crown ring + crown pinnacle (ty = 37..40)
            putLine6(putBlock, prevX, prevY, prevZ, (int) Math.round(dirX * 8.5), 35, (int) Math.round(dirZ * 8.5), casing);
            int px = (int) Math.round(dirX * 8.5);
            int pz = (int) Math.round(dirZ * 8.5);
            putBlock.accept(new int[]{px, 36, pz}, prismBlock);
            for (int ty = 37; ty <= 40; ty++) {
                putBlock.accept(new int[]{px, ty, pz}, ty == 40 ? prismBlock : blueIce);
            }
        }

        // Post-pass: guarantee solid casing foundation at ty = 0 under every ty = 1 block (Bottom holes: 0)
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (b.has(cx, 1 - CONTROLLER_TY, cz - CONTROLLER_CZ)
                        && !b.has(cx, -CONTROLLER_TY, cz - CONTROLLER_CZ)) {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // =====================================================================
        // SECTION 6: RESERVED VFX AIR ZONE (ALWAYS CHECKED, REGARDLESS OF TOGGLE)
        // =====================================================================
        for (int ty = 2; ty <= 12; ty++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (Math.hypot(dx, dz) <= 3.5) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = dz - CONTROLLER_CZ;
                        if (!b.has(dx, ly, lz)) {
                            b.set(dx, ly, lz, matcherVfxAir, ROLE_VFX_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 13; ty <= 34; ty++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.hypot(dx, dz) <= 2.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = dz - CONTROLLER_CZ;
                        if (!b.has(dx, ly, lz)) {
                            b.set(dx, ly, lz, matcherVfxAir, ROLE_VFX_AIR);
                        }
                    }
                }
            }
        }

        return b.build();
    }

    /**
     * Preserved initial 47×46×47 (v1) blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV2Initial47Blueprint() {
        MultiblockBlueprint bp = cachedLegacyV2Initial47Blueprint;
        if (bp == null) {
            synchronized (PermafrostPantheonBlueprint.class) {
                bp = cachedLegacyV2Initial47Blueprint;
                if (bp == null) {
                    bp = buildLegacyV2Initial47Blueprint();
                    cachedLegacyV2Initial47Blueprint = bp;
                }
            }
        }
        return bp;
    }

    /**
     * Preserved v3 (chamfer-28) 47×46×47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV3Chamfer28Blueprint() {
        MultiblockBlueprint bp = cachedLegacyV3Chamfer28Blueprint;
        if (bp == null) {
            synchronized (PermafrostPantheonBlueprint.class) {
                bp = cachedLegacyV3Chamfer28Blueprint;
                if (bp == null) {
                    bp = buildLegacyV3Chamfer28Blueprint();
                    cachedLegacyV3Chamfer28Blueprint = bp;
                }
            }
        }
        return bp;
    }

    /**
     * Preserved v4 (chamfer-30 initial) 47×46×47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV4Chamfer30InitialBlueprint() {
        MultiblockBlueprint bp = cachedLegacyV4Chamfer30InitialBlueprint;
        if (bp == null) {
            synchronized (PermafrostPantheonBlueprint.class) {
                bp = cachedLegacyV4Chamfer30InitialBlueprint;
                if (bp == null) {
                    bp = buildLegacyV4Chamfer30InitialBlueprint();
                    cachedLegacyV4Chamfer30InitialBlueprint = bp;
                }
            }
        }
        return bp;
    }

    /**
     * Preserved v5 (rear service stairway) 47×46×47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV5RearStairwayBlueprint() {
        MultiblockBlueprint bp = cachedLegacyV5RearStairwayBlueprint;
        if (bp == null) {
            synchronized (PermafrostPantheonBlueprint.class) {
                bp = cachedLegacyV5RearStairwayBlueprint;
                if (bp == null) {
                    bp = buildLegacyV5RearStairwayBlueprint();
                    cachedLegacyV5RearStairwayBlueprint = bp;
                }
            }
        }
        return bp;
    }

    public static List<MultiblockBlueprint> getLegacyBlueprints() {
        return List.of(
                getLegacyV5RearStairwayBlueprint(),
                getLegacyV4Chamfer30InitialBlueprint(),
                getLegacyV3Chamfer28Blueprint(),
                getLegacyV2Initial47Blueprint(),
                getLegacyV1Blueprint()
        );
    }

    /**
     * Returns all functional blocks (Controller + all registered Permafrost Pantheon units)
     * that mutually connect seamlessly via 32x32 5-tile CTM.
     */
    public static Set<Block> getWallCtmBlockSet() {
        Set<Block> set = cachedWallCtmBlocks;
        if (set == null) {
            Set<Block> built = new LinkedHashSet<>();
            built.add(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get());
            for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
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

    private static BlockState stairs(Direction facing, Half half) {
        return Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half);
    }

    private static BlockState slab(SlabType type) {
        return Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState()
                .setValue(SlabBlock.TYPE, type);
    }

    private static BlockState pillar(Direction.Axis axis) {
        return Blocks.QUARTZ_PILLAR.defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, axis);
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

    private static boolean inPantheonGround(int cx, int cz) {
        double r = Math.hypot(cx, cz);
        return r <= 21.15
                || (cz <= -20 && Math.abs(cx) <= 4)
                || (Math.abs(cx) >= 20 && Math.abs(cz) <= 4)
                || (cz >= 17 && cz <= 20 && Math.abs(cx) <= 5)
                || (cz >= 20 && cz <= 23 && Math.abs(cx) <= 4);
    }

    private static void putLine6(
            java.util.function.BiConsumer<int[], Block> putBlock,
            int x0, int y0, int z0,
            int x1, int y1, int z1,
            Block blk
    ) {
        int x = x0, y = y0, z = z0;
        putBlock.accept(new int[]{x, y, z}, blk);
        while (x != x1) {
            x += Integer.compare(x1, x);
            putBlock.accept(new int[]{x, y, z}, blk);
        }
        while (z != z1) {
            z += Integer.compare(z1, z);
            putBlock.accept(new int[]{x, y, z}, blk);
        }
        while (y != y1) {
            y += Integer.compare(y1, y);
            putBlock.accept(new int[]{x, y, z}, blk);
        }
    }

    private static MultiblockBlueprint buildBlueprint() {
        Block casing = ModBlocks.PERMAFROST_PANTHEON_CASING.get();
        Block glass = ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get();
        Block controller = ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get();
        Block blankUnit = ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.PERMAFROST_PANTHEON_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.PERMAFROST_PANTHEON_ANCHOR_UNIT.get();

        Block blueIce = Blocks.BLUE_ICE;
        Block packedIce = Blocks.PACKED_ICE;
        Block smoothQuartz = Blocks.SMOOTH_QUARTZ;
        Block quartzBricks = Blocks.QUARTZ_BRICKS;
        Block chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK;
        Block calcite = Blocks.CALCITE;
        Block prismBlock = ModBlocks.GLACIAL_PRISM_BLOCK.get();
        Block prismWall = ModBlocks.GLACIAL_PRISM_WALL.get();

        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState slabBot = slab(SlabType.BOTTOM);

        // 1. Interior 288 shrine slots (4 quadrants × 2 orthogonal 6×3 panels × 2 floors = 288)
        Set<Block> shrineAllowed = Set.of(
                blankUnit,
                ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_MODULE_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_CATALYST_UNIT.get()
        );
        MultiblockBlueprint.BlockMatcher matcherShrineWall = MultiblockBlueprint.BlockMatcher.anyOf(
                shrineAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.shrine_wall")
        );

        // 2. Front row 4 I/O slots: corresponding I/O unit, Blank Unit, OR Permafrost Pantheon Casing
        MultiblockBlueprint.BlockMatcher matcherFluidIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_input")
        );
        MultiblockBlueprint.BlockMatcher matcherItemIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_input")
        );
        MultiblockBlueprint.BlockMatcher matcherItemOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_output")
        );
        MultiblockBlueprint.BlockMatcher matcherFluidOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_output")
        );

        // 3. 6 interchangeable core functional slots
        Set<Block> perfAllowed = new LinkedHashSet<>();
        perfAllowed.add(blankUnit);
        perfAllowed.add(casing);
        perfAllowed.add(linkUnit);
        perfAllowed.add(anchorUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isCoreFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    perfAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                perfAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.perf_slot")
        );
        Set<Block> addonPerfAllowed = new LinkedHashSet<>();
        addonPerfAllowed.add(casing);
        addonPerfAllowed.add(blankUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isAddonFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    addonPerfAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherAddonPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                addonPerfAllowed,
                casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.addon_perf_slot")
        );

        MultiblockBlueprint.BlockMatcher matcherVfxAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.multiblock.expected.vfx_air")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("permafrost_pantheon");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // =====================================================================
        // SECTION 1: SOLID 47×47 GROUND FOUNDATION (ty = 0, ZERO exposed inner tiles!)
        // =====================================================================
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inPantheonGround(cx, cz)) continue;
                double r = Math.hypot(cx, cz);
                boolean exposedEdge = r >= 20.6
                        || !inPantheonGround(cx + 1, cz)
                        || !inPantheonGround(cx - 1, cz)
                        || !inPantheonGround(cx, cz + 1)
                        || !inPantheonGround(cx, cz - 1);
                if (r <= 1.6) {
                    putBlock.accept(new int[]{cx, 0, cz}, prismBlock);
                } else if (r <= 3.7) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((cx + cz) & 1) == 0 ? blueIce : packedIce);
                } else if (exposedEdge) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((Math.abs(cx) + Math.abs(cz)) % 4 == 0) ? blueIce : casing);
                } else {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // =====================================================================
        // SECTION 2: C2 SNOWFLAKE MIRROR-ICE PLAZA FLOOR (ty = 1, 0 glass!) & B3 SUNKEN PIT (r <= 3.6)
        // =====================================================================
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                if (cz >= 18 && Math.abs(cx) <= 4) continue; // North blind portal & stairs handled cleanly by Section 2/4!
                double r = Math.hypot(cx, cz);
                if (r > 21.8 && Math.abs(cx) > 4 && Math.abs(cz) > 4) continue;
                if (r <= 3.6) continue; // Sunken abyssal cryo-forge pit!
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (r <= 4.6) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 0 || az == 0 || ax == az) ? blueIce : casing);
                    putState.accept(new int[]{cx, 2, cz}, slabBot);
                } else if (ax == 0 || az == 0 || ax == az) {
                    // 8-pointed snowflake crystalline rays
                    boolean node = (ax % 4 == 0 && az % 4 == 0) && r <= 17.0;
                    putBlock.accept(new int[]{cx, 1, cz}, node ? prismBlock : (r <= 14.0 ? blueIce : chiseledQuartz));
                } else if (Math.abs(r - 8.2) < 0.55 || Math.abs(r - 12.2) < 0.55) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 4 || az == 4) ? prismBlock : blueIce);
                } else if (r > 20.5) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                } else {
                    int tx = Math.floorDiv(cx + 1, 2);
                    int tz = Math.floorDiv(cz + 1, 2);
                    putBlock.accept(new int[]{cx, 1, cz}, ((tx + tz) & 1) == 0 ? smoothQuartz : (Math.abs(tx - tz) % 2 == 0 ? packedIce : calcite));
                }
            }
        }

        // Ground-flush 2-step portal stairs at all 4 cardinal sides (South, North, West, East)
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
            // Note: Direction.NORTH has stepZ=-1 (South portal at cz=-23 in template space)
            int dx = dir.getStepX();
            int dz = dir.getStepZ();
            int px = -dz;
            int pz = dx;
            Direction inwardFacing = dir.getOpposite();
            for (int step = 0; step < 2; step++) {
                int dist = 23 - step;
                for (int w = -3; w <= 3; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    for (int ty = 0; ty < step; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, casing);
                    }
                    putState.accept(new int[]{x, step, z}, stairs(inwardFacing, Half.BOTTOM));
                }
                // Flanking low cheek walls at |w| == 4 (1 block above step)
                int wallTop = step + 1;
                for (int s : new int[]{-4, 4}) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= wallTop; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, ty == wallTop ? blueIce : casing);
                    }
                }
            }
            // Threshold landing flush behind stairs (dist = 21, |w| <= 3)
            for (int w = -3; w <= 3; w++) {
                int x = dx * 21 + px * w;
                int z = dz * 21 + pz * w;
                putBlock.accept(new int[]{x, 0, z}, casing);
                putBlock.accept(new int[]{x, 1, z}, w == 0 ? prismBlock : (Math.abs(w) == 3 ? blueIce : smoothQuartz));
            }
            // Portal arch jamb piers flanking the 7-wide avenue (|w| == 4, dist = 20..21)
            for (int s : new int[]{-4, 4}) {
                int x20 = dx * 20 + px * s;
                int z20 = dz * 20 + pz * s;
                int x21 = dx * 21 + px * s;
                int z21 = dz * 21 + pz * s;
                for (int ty = 0; ty <= 11; ty++) {
                    putState.accept(new int[]{x20, ty, z20}, (ty <= 2 || ty >= 10) ? casing.defaultBlockState() : pillarY);
                    putBlock.accept(new int[]{x21, ty, z21}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                }
                putBlock.accept(new int[]{x20, 12, z20}, blueIce);
                putBlock.accept(new int[]{x21, 12, z21}, blueIce);
            }
        }

        // =====================================================================
        // SECTION 3: FOUR-QUADRANT 2-STORY CLOISTER GALLERIES (4 × 72 = 288 SHRINE SLOTS)
        //            + 4 SMOOTH QUADRANT STAIRCASES (ty = 1 -> 6)
        //            + SEALED OUTER CURTAIN WALL (ZERO grass/void leaks!)
        // =====================================================================
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                // 3a. Solid backing walls & piers framing Panel A (|cx|=16) and Panel B (|cz|=16)
                for (int ty = 1; ty <= 11; ty++) {
                    // Panel A backing wall (cx = sx*17, cz = sz*(5..12))
                    for (int dz = 5; dz <= 12; dz++) {
                        boolean pier = (dz == 5 || dz == 12);
                        Block blk = (ty == 1 || ty == 6 || ty == 11) ? casing
                                : (pier ? ((ty == 3 || ty == 8) ? prismBlock : blueIce) : quartzBricks);
                        putBlock.accept(new int[]{sx * 17, ty, sz * dz}, blk);
                    }
                    // Panel B backing wall (cz = sz*17, cx = sx*(5..12))
                    for (int dx = 5; dx <= 12; dx++) {
                        boolean pier = (dx == 5 || dx == 12);
                        Block blk = (ty == 1 || ty == 6 || ty == 11) ? casing
                                : (pier ? ((ty == 3 || ty == 8) ? prismBlock : blueIce) : quartzBricks);
                        putBlock.accept(new int[]{sx * dx, ty, sz * 17}, blk);
                    }
                    // Panel A side piers & horizontal bands (cx = sx*16, cz = sz*(5..12))
                    for (int dz = 5; dz <= 12; dz++) {
                        boolean pier = (dz == 5 || dz == 12);
                        boolean band = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                        if (pier || band) {
                            Block blk = (pier && (ty == 3 || ty == 8)) ? prismBlock
                                    : (band && (ty == 5 || ty == 10) ? blueIce : casing);
                            putBlock.accept(new int[]{sx * 16, ty, sz * dz}, blk);
                        }
                    }
                    // Panel B side piers & horizontal bands (cz = sz*16, cx = sx*(5..12))
                    for (int dx = 5; dx <= 12; dx++) {
                        boolean pier = (dx == 5 || dx == 12);
                        boolean band = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                        if (pier || band) {
                            Block blk = (pier && (ty == 3 || ty == 8)) ? prismBlock
                                    : (band && (ty == 5 || ty == 10) ? blueIce : casing);
                            putBlock.accept(new int[]{sx * dx, ty, sz * 16}, blk);
                        }
                    }
                    // 45° chamfered corner cloister wall (|cx| + |cz| == 30) with wide open 2F passage (#1!)
                    boolean bandY = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                    putBlock.accept(new int[]{sx * 16, ty, sz * 13}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 13, ty, sz * 16}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 17, ty, sz * 13}, bandY ? casing : quartzBricks);
                    putBlock.accept(new int[]{sx * 13, ty, sz * 17}, bandY ? casing : quartzBricks);
                    putBlock.accept(new int[]{sx * 16, ty, sz * 14}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 14, ty, sz * 16}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 15, ty, sz * 15}, bandY ? casing : glass);
                    putBlock.accept(new int[]{sx * 16, ty, sz * 15}, bandY ? casing : blueIce);
                    putBlock.accept(new int[]{sx * 15, ty, sz * 16}, bandY ? casing : blueIce);
                }
                // Cap chamfered corner wall at ty = 12
                for (int[] capPt : new int[][]{{16, 13}, {17, 13}, {13, 16}, {13, 17}, {16, 14}, {15, 15}, {14, 16}, {16, 15}, {15, 16}}) {
                    putState.accept(new int[]{sx * capPt[0], 12, sz * capPt[1]}, slabBot);
                }

                // 3b. Curved outer sealed curtain wall (17.2 <= r <= 21.05, ty = 1..11) + solid avenue return walls
                for (int dx = 5; dx <= 21; dx++) {
                    for (int dz = 5; dz <= 21; dz++) {
                        double r = Math.hypot(dx, dz);
                        if (r < 17.2 || r > 21.05) continue;
                        // Keep interior walkways, shrine walls & chamfered corner completely clear while preserving outer drum & return walls!
                        if (dx <= 15 && dz <= 15) continue;
                        if ((dx == 16 && dz <= 14) || (dz == 16 && dx <= 14)) continue;
                        if (dx >= 14 && dz >= 14 && (dx + dz) <= 30) continue;
                        int cx = sx * dx;
                        int cz = sz * dz;
                        // Keep North Frost Throne & blind portal (cz >= 18, |cx| <= 4) handled by Section 4
                        if (sz > 0 && cz >= 18 && dx <= 4) continue;
                        if (b.has(cx, 2 - CONTROLLER_TY, cz - CONTROLLER_CZ)) continue;
                        if (r >= 19.4 || dx == 5 || dz == 5) {
                            for (int ty = 1; ty <= 11; ty++) {
                                putBlock.accept(new int[]{cx, ty, cz}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                            }
                            putState.accept(new int[]{cx, 12, cz}, slabBot);
                        } else {
                            // Solid wall core (ty = 1..11) so ZERO pitch-black hollow cavities remain for bats to spawn inside
                            for (int ty = 1; ty <= 11; ty++) {
                                putBlock.accept(new int[]{cx, ty, cz}, casing);
                            }
                            putState.accept(new int[]{cx, 12, cz}, slabBot);
                        }
                    }
                }
                // Cap the top of shrine backing walls & panel rims at ty = 12
                for (int d = 5; d <= 13; d++) {
                    putState.accept(new int[]{sx * 16, 12, sz * d}, slabBot);
                    putState.accept(new int[]{sx * 17, 12, sz * d}, slabBot);
                    putState.accept(new int[]{sx * d, 12, sz * 16}, slabBot);
                    putState.accept(new int[]{sx * d, 12, sz * 17}, slabBot);
                }

                // 3c. 2F Mezzanine Balcony (ty = 6, wide open passage to |cx|+|cz|==30 chamfered wall #1!)
                for (int ax = 13; ax <= 15; ax++) {
                    for (int az = 4; az <= 13; az++) {
                        Block fBlk = (ax == 13 && (az == 6 || az == 13)) ? blueIce
                                : (ax == 14 && (az == 8 || az == 10)) ? prismBlock
                                : (((ax + az) & 1) == 0 ? smoothQuartz : quartzBricks);
                        putBlock.accept(new int[]{sx * ax, 6, sz * az}, fBlk);
                    }
                }
                for (int ax = 5; ax <= 13; ax++) {
                    for (int az = 13; az <= 15; az++) {
                        Block fBlk = (az == 13 && (ax == 5 || ax == 13)) ? blueIce
                                : (az == 14 && (ax == 8 || ax == 10)) ? prismBlock
                                : (((ax + az) & 1) == 0 ? smoothQuartz : quartzBricks);
                        putBlock.accept(new int[]{sx * ax, 6, sz * az}, fBlk);
                    }
                }
                for (int[] cornerPt : new int[][]{{14, 14}, {15, 14}, {14, 15}}) {
                    putBlock.accept(new int[]{sx * cornerPt[0], 6, sz * cornerPt[1]}, smoothQuartz);
                }
                // Mezzanine support columns (ty = 2..5): 1 corner column at {13,13} + outer column at {5,13} (#4!)
                for (int[] col : new int[][]{{13, 6}, {13, 13}, {5, 13}}) {
                    for (int ty = 2; ty <= 5; ty++) {
                        putState.accept(new int[]{sx * col[0], ty, sz * col[1]}, (ty == 2 || ty == 5) ? casing.defaultBlockState() : pillarY);
                    }
                }
                // Connected Glacial Prism Wall balustrades along inner edge of 2F balcony (ty = 7)
                // Panel A edge: |cx| = 13, |cz| = 6..13 (|cz| = 4..5 left open for stair landing!)
                for (int dz = 6; dz <= 13; dz++) {
                    boolean isPost = (dz == 6 || dz == 13);
                    if (isPost) {
                        putBlock.accept(new int[]{sx * 13, 7, sz * dz}, chiseledQuartz);
                    } else {
                        putState.accept(new int[]{sx * 13, 7, sz * dz}, connectedWall(prismWall, true, true, false, false));
                    }
                }
                // Panel B edge: |cz| = 13, |cx| = 5..12
                for (int dx = 5; dx <= 12; dx++) {
                    if (dx == 5) {
                        putBlock.accept(new int[]{sx * 5, 7, sz * 13}, chiseledQuartz);
                    } else {
                        putState.accept(new int[]{sx * dx, 7, sz * 13}, connectedWall(prismWall, false, false, true, true));
                    }
                }
                // Safety end-return rail on Panel B edge onto structural pier (|cx| = 5, |cz| = 14..15 — clear of col 6!)
                for (int dz = 14; dz <= 15; dz++) {
                    putState.accept(new int[]{sx * 5, 7, sz * dz}, connectedWall(prismWall, true, true, false, false));
                }

                // 3d. Straight 2-wide Quadrant Staircase (|cz| = 4..5, |cx| = 8..12, ty = 2..6 -> lands on ty = 6 balcony!)
                Direction climbFacing = sx > 0 ? Direction.EAST : Direction.WEST;
                Direction backFacing = climbFacing.getOpposite();
                for (int step = 0; step < 5; step++) {
                    int ax = 8 + step;
                    int sy = 2 + step;
                    for (int dz = 4; dz <= 5; dz++) {
                        putState.accept(new int[]{sx * ax, sy, sz * dz}, stairs(climbFacing, Half.BOTTOM));
                        if (step > 0) {
                            putState.accept(new int[]{sx * ax, sy - 1, sz * dz}, stairs(backFacing, Half.TOP));
                        }
                    }
                    // Flanking low stepped cheek walls + prism-wall guardrail at |cz| = 3 & |cz| = 6
                    for (int dz : new int[]{3, 6}) {
                        for (int ty = 1; ty <= sy; ty++) {
                            putBlock.accept(new int[]{sx * ax, ty, sz * dz}, ty == sy ? blueIce : casing);
                        }
                        putState.accept(new int[]{sx * ax, sy + 1, sz * dz}, connectedWall(prismWall, false, false, true, true));
                    }
                }
                // Connect stair top cheek post at |cx| = 13, |cz| = 3 cleanly
                putBlock.accept(new int[]{sx * 13, 6, sz * 3}, casing);
                putBlock.accept(new int[]{sx * 13, 7, sz * 3}, chiseledQuartz);
                for (int ty = 2; ty <= 5; ty++) {
                    putState.accept(new int[]{sx * 13, ty, sz * 3}, pillarY);
                }
            }
        }

        // 3e. Register ALL 288 Shrine Unit Slots via canonical getShrineSlots()
        for (ShrineSlotInfo slot : getShrineSlots()) {
            b.set(slot.cx(), slot.ty() - CONTROLLER_TY, slot.cz() - CONTROLLER_CZ, matcherShrineWall, ROLE_SHRINE_WALL);
        }

        // =====================================================================
        // SECTION 4: NORTH "FROST THRONE" HIGH ALTAR (cz = 13..20), SEALED SNOWFLAKE BLIND-PORTAL,
        //            AURORA ROSE WINDOW & SWEEPING ICE-WINGS (ty = 1..45)
        // =====================================================================
        // Dais steps ascending toward +Z (FACING = SOUTH for Half.BOTTOM climbing +Z)
        for (int cx = -3; cx <= 3; cx++) {
            putState.accept(new int[]{cx, 2, 13}, stairs(Direction.SOUTH, Half.BOTTOM));
            putBlock.accept(new int[]{cx, 2, 14}, casing);
            putState.accept(new int[]{cx, 3, 14}, stairs(Direction.SOUTH, Half.BOTTOM));
        }
        // Dais deck (ty = 2..3, |cx| <= 4, cz = 15..16)
        for (int cx = -4; cx <= 4; cx++) {
            for (int cz = 15; cz <= 16; cz++) {
                putBlock.accept(new int[]{cx, 2, cz}, casing);
                putBlock.accept(new int[]{cx, 3, cz}, (Math.abs(cx) == 4 || Math.abs(cx) == 0) ? blueIce : quartzBricks);
            }
        }
        // Flanking dais cheek steps at |cx| == 4
        for (int sx : new int[]{-4, 4}) {
            putBlock.accept(new int[]{sx, 2, 13}, blueIce);
            putBlock.accept(new int[]{sx, 2, 14}, casing);
            putBlock.accept(new int[]{sx, 3, 14}, chiseledQuartz);
            for (int ty = 1; ty <= 3; ty++) {
                putBlock.accept(new int[]{sx, ty, 17}, casing);
            }
            for (int ty = 4; ty <= 11; ty++) {
                putState.accept(new int[]{sx, ty, 17}, (ty == 4 || ty == 11) ? casing.defaultBlockState() : pillarY);
            }
            putState.accept(new int[]{sx, 12, 17}, slabBot);
        }
        // Solid interior console plinth at cz = 17 (rear terrace & rear stairs removed for Option A)
        for (int cx = -3; cx <= 3; cx++) {
            for (int ty = 1; ty <= 3; ty++) {
                putBlock.accept(new int[]{cx, ty, 17}, casing);
            }
        }

        // Front Controller row (ty = 4, cz = 17) — EXACT preserved slot order!
        b.set(3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);
        b.set(2, 0, 0, matcherFluidIn, ROLE_FLUID_INPUT_SLOT);
        b.set(1, 0, 0, matcherItemIn, ROLE_ITEM_INPUT_SLOT);
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(PermafrostPantheonControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        b.set(-1, 0, 0, matcherItemOut, ROLE_ITEM_OUTPUT_SLOT);
        b.set(-2, 0, 0, matcherFluidOut, ROLE_FLUID_OUTPUT_SLOT);
        b.set(-3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);

        // Exposed upper functional unit row (ty = 5, cz = 17)
        for (int cx : new int[]{-3, -2, -1, 1, 2, 3}) {
            b.set(cx, 5 - CONTROLLER_TY, 0, matcherPerfSlot, ROLE_PERF_SLOT);
        }
        putBlock.accept(new int[]{0, 5, 17}, prismBlock);

        // 1. Flanking North apse side masonry (sx in {-4, 4}, cz = 18..19)
        for (int sx : new int[]{-4, 4}) {
            for (int cz = 18; cz <= 19; cz++) {
                for (int ty = 1; ty <= 11; ty++) {
                    putBlock.accept(new int[]{sx, ty, cz}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                }
                putState.accept(new int[]{sx, 12, cz}, slabBot);
            }
        }
        // 2. Console lintel & solid lower backing at cz = 17..18 (cx = -3..3)
        for (int cx = -3; cx <= 3; cx++) {
            putBlock.accept(new int[]{cx, 6, 17}, Math.abs(cx) <= 2 ? blueIce : casing);
            for (int ty = 1; ty <= 6; ty++) {
                putBlock.accept(new int[]{cx, ty, 18}, ty == 6 ? (Math.abs(cx) <= 2 ? blueIce : casing) : casing);
            }
        }
        // 3. Solid Blind-Portal backplate at cz = 19 (cx = -3..3, ty = 1..10; keeps ty >= 11 Rose Window unobstructed!)
        for (int cx = -3; cx <= 3; cx++) {
            for (int ty = 1; ty <= 10; ty++) {
                Block blk = (ty == 1) ? casing
                        : (ty == 10 ? (Math.abs(cx) <= 2 ? blueIce : casing)
                        : (Math.abs(cx) == 3 ? blueIce : smoothQuartz));
                putBlock.accept(new int[]{cx, ty, 19}, blk);
            }
        }
        // 4. Carved 1-block-deep Voxel Snowflake Blind-Portal Relief at cz = 20 (anchored to cz = 19 on -Z!)
        for (int cx = -3; cx <= 3; cx++) {
            putBlock.accept(new int[]{cx, 1, 20}, casing);
            putBlock.accept(new int[]{cx, 2, 20}, Math.abs(cx) == 3 ? casing : chiseledQuartz);
            putBlock.accept(new int[]{cx, 10, 20}, cx == 0 ? prismBlock : blueIce);
        }
        for (int ty = 3; ty <= 9; ty++) {
            putState.accept(new int[]{-3, ty, 20}, pillarY);
            putState.accept(new int[]{3, ty, 20}, pillarY);
        }
        putBlock.accept(new int[]{-2, 9, 20}, blueIce);
        putBlock.accept(new int[]{2, 9, 20}, blueIce);
        // Snowflake relief protruding on cz = 20 (|cx| <= 2, ty = 4..8)
        putBlock.accept(new int[]{0, 6, 20}, prismBlock);
        for (int[] bIce : new int[][]{
                {0, 4}, {0, 5}, {0, 7}, {0, 8},
                {-2, 6}, {-1, 6}, {1, 6}, {2, 6}
        }) {
            putBlock.accept(new int[]{bIce[0], bIce[1], 20}, blueIce);
        }
        for (int[] bPrism : new int[][]{{-1, 5}, {1, 5}, {-1, 7}, {1, 7}}) {
            putBlock.accept(new int[]{bPrism[0], bPrism[1], 20}, prismBlock);
        }
        // Connect (±5, ty=1..12, cz=17) seamlessly into Panel B piers
        for (int sx : new int[]{-5, 5}) {
            for (int ty = 1; ty <= 12; ty++) {
                putBlock.accept(new int[]{sx, ty, 17}, (ty == 3 || ty == 8) ? prismBlock : (ty == 1 || ty == 6 || ty == 11 ? blueIce : casing));
            }
        }
        // Solid architecturally patterned reredos masonry bridging ty = 7..12 seamlessly up to the Rose Window rim
        for (int ty = 7; ty <= 12; ty++) {
            for (int cx = -5; cx <= 5; cx++) {
                if (Math.hypot(cx, ty - 16) < 6.0) continue;
                Block backBlk = Math.abs(cx) >= 4 ? casing
                        : ((cx == 0 && ty == 8) ? prismBlock : (ty == 10 ? blueIce : smoothQuartz));
                putBlock.accept(new int[]{cx, ty, 18}, backBlk);
                if (ty <= 11) {
                    putBlock.accept(new int[]{cx, ty, 17}, backBlk);
                } else {
                    putState.accept(new int[]{cx, 12, 17}, slabBot);
                }
            }
        }

        // Giant Circular Aurora Rose Window Wall (cz = 18, centered at (0, 16, 18), R = 6.2)
        for (int ty = 7; ty <= 25; ty++) {
            for (int cx = -7; cx <= 7; cx++) {
                int dy = ty - 16;
                double d = Math.hypot(cx, dy);
                if (d > 7.4) continue;
                if (d >= 6.0) {
                    putBlock.accept(new int[]{cx, ty, 18}, ((Math.abs(cx) + Math.abs(dy)) % 2 == 0) ? blueIce : casing);
                } else if (d <= 1.2) {
                    putBlock.accept(new int[]{cx, ty, 18}, prismBlock);
                } else if (cx == 0 || dy == 0 || Math.abs(cx) == Math.abs(dy) || Math.abs(d - 3.6) < 0.45) {
                    putBlock.accept(new int[]{cx, ty, 18}, d < 3.2 ? smoothQuartz : blueIce);
                } else {
                    putBlock.accept(new int[]{cx, ty, 18}, glass);
                }
            }
        }
        // Side ties anchoring the Rose Window base down onto the Panel B buttresses at (±6, 1..20, 18..20)
        for (int sx : new int[]{-1, 1}) {
            putLine6(putBlock, sx * 7, 16, 18, sx * 6, 16, 20, casing);
            putLine6(putBlock, sx * 7, 10, 18, sx * 6, 10, 20, casing);
        }

        // Sweeping B3 Ice-Wings flanking the Aurora Rose Window (cz = 18, 6-connected feathers!)
        for (int sx : new int[]{-1, 1}) {
            // Main sweeping upper wing feather starting outside Rose Window rim (6,16) -> (13,33)
            int[][] wingPath = {
                    {6, 16}, {8, 20}, {10, 24}, {12, 29}, {13, 33}
            };
            for (int i = 0; i < wingPath.length - 1; i++) {
                putLine6(putBlock, sx * wingPath[i][0], wingPath[i][1], 18,
                        sx * wingPath[i + 1][0], wingPath[i + 1][1], 18, blueIce);
                putLine6(putBlock, sx * (wingPath[i][0] + 1), wingPath[i][1] + 1, 18,
                        sx * (wingPath[i + 1][0] + 1), wingPath[i + 1][1] + 1, 18, i % 2 == 0 ? glass : packedIce);
            }
            // Secondary middle wing feather (7,13) -> (12,24)
            putLine6(putBlock, sx * 7, 13, 18, sx * 10, 18, 18, packedIce);
            putLine6(putBlock, sx * 10, 18, 18, sx * 12, 24, 18, blueIce);
            // Lower wing accent connecting to monolith (6,20)
            putLine6(putBlock, sx * 6, 12, 18, sx * 6, 12, 20, casing);
        }

        // Central Frost Throne Spire rising cleanly up to ty = 45 (EXACT HEIGHT = 46!)
        for (int ty = 22; ty <= 45; ty++) {
            Block blk = (ty % 5 == 0) ? prismBlock : (ty >= 36 ? blueIce : (ty % 2 == 0 ? casing : smoothQuartz));
            putBlock.accept(new int[]{0, ty, 18}, blk);
            if (ty <= 34) {
                putBlock.accept(new int[]{-1, ty, 18}, ty % 3 == 0 ? blueIce : casing);
                putBlock.accept(new int[]{1, ty, 18}, ty % 3 == 0 ? blueIce : casing);
            } else if (ty <= 40) {
                putBlock.accept(new int[]{-1, ty, 18}, packedIce);
                putBlock.accept(new int[]{1, ty, 18}, packedIce);
            }
        }

        // =====================================================================
        // SECTION 5: 12 GLACIAL MONOLITH SPIRES, 8 FLYING-BUTTRESS ARCHES & OPEN SKY CROWN RING
        // =====================================================================
        int[][] monoliths = {
                {-16, -16, 37}, {16, -16, 37}, {-16, 16, 37}, {16, 16, 37},
                {-6, -20, 33}, {6, -20, 33}, {-6, 20, 33}, {6, 20, 33},
                {-20, -6, 33}, {20, -6, 33}, {-20, 6, 33}, {20, 6, 33}
        };
        for (int[] m : monoliths) {
            int mx = m[0], mz = m[1], topH = m[2];
            // Grounded octagonal-chamfered 3×3 base plinth (ty = 1..4)
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(mx + dx) == 17 && Math.abs(mz + dz) == 17) continue;
                    if (Math.abs(mx) == 16 && Math.abs(mz) == 16 && Math.abs(mx + dx) == 15 && Math.abs(mz + dz) == 15) continue;
                    for (int ty = 1; ty <= 4; ty++) {
                        boolean center = (dx == 0 && dz == 0);
                        boolean corner = (Math.abs(dx) == 1 && Math.abs(dz) == 1);
                        if (ty >= 4 && corner) continue;
                        putBlock.accept(new int[]{mx + dx, ty, mz + dz}, center ? blueIce : casing);
                    }
                }
            }
            // Tapering faceted monolith shaft
            for (int ty = 5; ty <= topH; ty++) {
                Block shaft = (ty == topH - 2) ? prismBlock : (ty >= topH - 6 ? blueIce : (ty % 3 == 0 ? packedIce : casing));
                putBlock.accept(new int[]{mx, ty, mz}, shaft);
                if (ty <= 24) {
                    putBlock.accept(new int[]{mx + 1, ty, mz}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx - 1, ty, mz}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx, ty, mz + 1}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx, ty, mz - 1}, ty % 4 == 0 ? blueIce : smoothQuartz);
                } else if (ty <= topH - 5) {
                    // Slender chamfer buttresses
                    putBlock.accept(new int[]{mx + (mx > 0 ? -1 : 1), ty, mz}, packedIce);
                    putBlock.accept(new int[]{mx, ty, mz + (mz > 0 ? -1 : 1)}, packedIce);
                }
            }
        }

        // Open Octagonal Sky Crown Ring (7.8 <= r <= 9.2, ty = 35..36; r < 7.8 is 100% OPEN SKY!)
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 7.8 || r > 9.2) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                boolean cardinal = (ax == 0 || az == 0);
                boolean diag = (ax == az);
                putBlock.accept(new int[]{cx, 35, cz}, (cardinal || diag) ? blueIce : casing);
                if (r >= 7.8 && r <= 9.2) {
                    putBlock.accept(new int[]{cx, 36, cz}, (cardinal || diag) ? prismBlock : smoothQuartz);
                }
            }
        }

        // 8 Sweeping 6-Connected Flying-Buttress Arches (ty = 21 -> 35) + 8 Crown Pinnacles (ty = 37..40)
        for (int k = 0; k < 8; k++) {
            double ang = Math.PI * 2.0 * k / 8.0;
            double dirX = Math.cos(ang);
            double dirZ = Math.sin(ang);
            boolean isCardinal = (k % 2 == 0);
            int prevX = (int) Math.round(dirX * (isCardinal ? 19.0 : 22.6));
            int prevZ = (int) Math.round(dirZ * (isCardinal ? 19.0 : 22.6));
            int prevY = 21;

            // Anchor cardinal arches down to their supporting walls/piers (South/East/West portals or North rose frame!)
            if (isCardinal) {
                if (prevZ == 19 && prevX == 0) {
                    putLine6(putBlock, 0, 21, 18, 0, 21, 19, casing);
                } else {
                    // Connect cardinal arch springer to nearest twin monolith pair (±6, ±20) or (±20, ±6)
                    if (Math.abs(prevZ) >= Math.abs(prevX)) {
                        int az = prevZ > 0 ? 20 : -20;
                        putLine6(putBlock, -6, 21, az, 6, 21, az, casing);
                        putLine6(putBlock, 0, 21, az, prevX, 21, prevZ, casing);
                    } else {
                        int ax = prevX > 0 ? 20 : -20;
                        putLine6(putBlock, ax, 21, -6, ax, 21, 6, casing);
                        putLine6(putBlock, ax, 21, 0, prevX, 21, prevZ, casing);
                    }
                }
            }

            int steps = 12;
            for (int s = 1; s <= steps; s++) {
                double t = s / (double) steps;
                double r = (isCardinal ? 19.0 : 22.6) * (1.0 - t) + 8.5 * t;
                int y = (int) Math.round(21.0 + 14.0 * Math.sin(t * Math.PI * 0.5));
                int nx = (int) Math.round(dirX * r);
                int nz = (int) Math.round(dirZ * r);
                putLine6(putBlock, prevX, prevY, prevZ, nx, y, nz, s % 3 == 0 ? blueIce : casing);
                // 2-block-tall iridescent aurora glass web tucked cleanly under the arch spine
                if (t > 0.10 && t < 0.90) {
                    putBlock.accept(new int[]{nx, y - 1, nz}, glass);
                    if (t > 0.20 && t < 0.80) {
                        putBlock.accept(new int[]{nx, y - 2, nz}, glass);
                    }
                }
                prevX = nx;
                prevZ = nz;
                prevY = y;
            }
            // Ensure crisp junction directly onto sky crown ring + crown pinnacle (ty = 37..40)
            putLine6(putBlock, prevX, prevY, prevZ, (int) Math.round(dirX * 8.5), 35, (int) Math.round(dirZ * 8.5), casing);
            int px = (int) Math.round(dirX * 8.5);
            int pz = (int) Math.round(dirZ * 8.5);
            putBlock.accept(new int[]{px, 36, pz}, prismBlock);
            for (int ty = 37; ty <= 40; ty++) {
                putBlock.accept(new int[]{px, ty, pz}, ty == 40 ? prismBlock : blueIce);
            }
        }

        // Post-pass: guarantee solid casing foundation at ty = 0 under every ty = 1 block (Bottom holes: 0)
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (b.has(cx, 1 - CONTROLLER_TY, cz - CONTROLLER_CZ)
                        && !b.has(cx, -CONTROLLER_TY, cz - CONTROLLER_CZ)) {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // =====================================================================
        // SECTION 6: RESERVED VFX AIR ZONE (ALWAYS CHECKED, REGARDLESS OF TOGGLE)
        // =====================================================================
        for (int ty = 2; ty <= 12; ty++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (Math.hypot(dx, dz) <= 3.5) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = dz - CONTROLLER_CZ;
                        if (!b.has(dx, ly, lz)) {
                            b.set(dx, ly, lz, matcherVfxAir, ROLE_VFX_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 13; ty <= 34; ty++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.hypot(dx, dz) <= 2.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = dz - CONTROLLER_CZ;
                        if (!b.has(dx, ly, lz)) {
                            b.set(dx, ly, lz, matcherVfxAir, ROLE_VFX_AIR);
                        }
                    }
                }
            }
        }

        return b.build();
    }

    /**
     * Preserved initial 47×46×47 (v1) blueprint used strictly by Dreamwand one-click dismantle.
     */

    /**
     * Preserved v3 (chamfer-28) 47×46×47 blueprint used strictly by Dreamwand one-click dismantle.
     */

    /**
     * Preserved v4 (chamfer-30 initial) 47×46×47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    private static MultiblockBlueprint buildLegacyV4Chamfer30InitialBlueprint() {
        Block casing = ModBlocks.PERMAFROST_PANTHEON_CASING.get();
        Block glass = ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get();
        Block controller = ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get();
        Block blankUnit = ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.PERMAFROST_PANTHEON_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.PERMAFROST_PANTHEON_ANCHOR_UNIT.get();

        Block blueIce = Blocks.BLUE_ICE;
        Block packedIce = Blocks.PACKED_ICE;
        Block smoothQuartz = Blocks.SMOOTH_QUARTZ;
        Block quartzBricks = Blocks.QUARTZ_BRICKS;
        Block chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK;
        Block calcite = Blocks.CALCITE;
        Block prismBlock = ModBlocks.GLACIAL_PRISM_BLOCK.get();
        Block prismWall = ModBlocks.GLACIAL_PRISM_WALL.get();

        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState slabBot = slab(SlabType.BOTTOM);

        // 1. Interior 288 shrine slots (4 quadrants × 2 orthogonal 6×3 panels × 2 floors = 288)
        Set<Block> shrineAllowed = Set.of(
                blankUnit,
                ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_MODULE_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_CATALYST_UNIT.get()
        );
        MultiblockBlueprint.BlockMatcher matcherShrineWall = MultiblockBlueprint.BlockMatcher.anyOf(
                shrineAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.shrine_wall")
        );

        // 2. Front row 4 I/O slots: corresponding I/O unit, Blank Unit, OR Permafrost Pantheon Casing
        MultiblockBlueprint.BlockMatcher matcherFluidIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_input")
        );
        MultiblockBlueprint.BlockMatcher matcherItemIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_input")
        );
        MultiblockBlueprint.BlockMatcher matcherItemOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_output")
        );
        MultiblockBlueprint.BlockMatcher matcherFluidOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_output")
        );

        // 3. 6 interchangeable core functional slots
        Set<Block> perfAllowed = new LinkedHashSet<>();
        perfAllowed.add(blankUnit);
        perfAllowed.add(casing);
        perfAllowed.add(linkUnit);
        perfAllowed.add(anchorUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isCoreFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    perfAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                perfAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.perf_slot")
        );
        Set<Block> addonPerfAllowed = new LinkedHashSet<>();
        addonPerfAllowed.add(casing);
        addonPerfAllowed.add(blankUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isAddonFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    addonPerfAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherAddonPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                addonPerfAllowed,
                casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.addon_perf_slot")
        );

        MultiblockBlueprint.BlockMatcher matcherVfxAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.multiblock.expected.vfx_air")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("permafrost_pantheon");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // =====================================================================
        // SECTION 1: SOLID 47×47 GROUND FOUNDATION (ty = 0, ZERO exposed inner tiles!)
        // =====================================================================
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inPantheonGround(cx, cz)) continue;
                double r = Math.hypot(cx, cz);
                boolean exposedEdge = r >= 20.6
                        || !inPantheonGround(cx + 1, cz)
                        || !inPantheonGround(cx - 1, cz)
                        || !inPantheonGround(cx, cz + 1)
                        || !inPantheonGround(cx, cz - 1);
                if (r <= 1.6) {
                    putBlock.accept(new int[]{cx, 0, cz}, prismBlock);
                } else if (r <= 3.7) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((cx + cz) & 1) == 0 ? blueIce : packedIce);
                } else if (exposedEdge) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((Math.abs(cx) + Math.abs(cz)) % 4 == 0) ? blueIce : casing);
                } else {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // =====================================================================
        // SECTION 2: C2 SNOWFLAKE MIRROR-ICE PLAZA FLOOR (ty = 1, 0 glass!) & B3 SUNKEN PIT (r <= 3.6)
        // =====================================================================
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                double r = Math.hypot(cx, cz);
                if (r > 21.8 && Math.abs(cx) > 4 && Math.abs(cz) > 4) continue;
                if (r <= 3.6) continue; // Sunken abyssal cryo-forge pit!
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (r <= 4.6) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 0 || az == 0 || ax == az) ? blueIce : casing);
                    putState.accept(new int[]{cx, 2, cz}, slabBot);
                } else if (ax == 0 || az == 0 || ax == az) {
                    // 8-pointed snowflake crystalline rays
                    boolean node = (ax % 4 == 0 && az % 4 == 0) && r <= 17.0;
                    putBlock.accept(new int[]{cx, 1, cz}, node ? prismBlock : (r <= 14.0 ? blueIce : chiseledQuartz));
                } else if (Math.abs(r - 8.2) < 0.55 || Math.abs(r - 12.2) < 0.55) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 4 || az == 4) ? prismBlock : blueIce);
                } else if (r > 20.5) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                } else {
                    int tx = Math.floorDiv(cx + 1, 2);
                    int tz = Math.floorDiv(cz + 1, 2);
                    putBlock.accept(new int[]{cx, 1, cz}, ((tx + tz) & 1) == 0 ? smoothQuartz : (Math.abs(tx - tz) % 2 == 0 ? packedIce : calcite));
                }
            }
        }

        // Ground-flush 2-step portal stairs at South (cz=-23), West (cx=-23), East (cx=+23)
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.WEST, Direction.EAST}) {
            // Note: Direction.NORTH has stepZ=-1 (South portal at cz=-23 in template space)
            int dx = dir.getStepX();
            int dz = dir.getStepZ();
            int px = -dz;
            int pz = dx;
            Direction inwardFacing = dir.getOpposite();
            for (int step = 0; step < 2; step++) {
                int dist = 23 - step;
                for (int w = -3; w <= 3; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    for (int ty = 0; ty < step; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, casing);
                    }
                    putState.accept(new int[]{x, step, z}, stairs(inwardFacing, Half.BOTTOM));
                }
                // Flanking low cheek walls at |w| == 4 (1 block above step)
                int wallTop = step + 1;
                for (int s : new int[]{-4, 4}) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= wallTop; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, ty == wallTop ? blueIce : casing);
                    }
                }
            }
            // Threshold landing flush behind stairs (dist = 21, |w| <= 3)
            for (int w = -3; w <= 3; w++) {
                int x = dx * 21 + px * w;
                int z = dz * 21 + pz * w;
                putBlock.accept(new int[]{x, 0, z}, casing);
                putBlock.accept(new int[]{x, 1, z}, w == 0 ? prismBlock : (Math.abs(w) == 3 ? blueIce : smoothQuartz));
            }
            // Portal arch jamb piers flanking the 7-wide avenue (|w| == 4, dist = 20..21)
            for (int s : new int[]{-4, 4}) {
                int x20 = dx * 20 + px * s;
                int z20 = dz * 20 + pz * s;
                int x21 = dx * 21 + px * s;
                int z21 = dz * 21 + pz * s;
                for (int ty = 0; ty <= 11; ty++) {
                    putState.accept(new int[]{x20, ty, z20}, (ty <= 2 || ty >= 10) ? casing.defaultBlockState() : pillarY);
                    putBlock.accept(new int[]{x21, ty, z21}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                }
                putBlock.accept(new int[]{x20, 12, z20}, blueIce);
                putBlock.accept(new int[]{x21, 12, z21}, blueIce);
            }
        }

        // =====================================================================
        // SECTION 3: FOUR-QUADRANT 2-STORY CLOISTER GALLERIES (4 × 72 = 288 SHRINE SLOTS)
        //            + 4 SMOOTH QUADRANT STAIRCASES (ty = 1 -> 6)
        //            + SEALED OUTER CURTAIN WALL (ZERO grass/void leaks!)
        // =====================================================================
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                // 3a. Solid backing walls & piers framing Panel A (|cx|=16) and Panel B (|cz|=16)
                for (int ty = 1; ty <= 11; ty++) {
                    // Panel A backing wall (cx = sx*17, cz = sz*(5..12))
                    for (int dz = 5; dz <= 12; dz++) {
                        boolean pier = (dz == 5 || dz == 12);
                        Block blk = (ty == 1 || ty == 6 || ty == 11) ? casing
                                : (pier ? ((ty == 3 || ty == 8) ? prismBlock : blueIce) : quartzBricks);
                        putBlock.accept(new int[]{sx * 17, ty, sz * dz}, blk);
                    }
                    // Panel B backing wall (cz = sz*17, cx = sx*(5..12))
                    for (int dx = 5; dx <= 12; dx++) {
                        boolean pier = (dx == 5 || dx == 12);
                        Block blk = (ty == 1 || ty == 6 || ty == 11) ? casing
                                : (pier ? ((ty == 3 || ty == 8) ? prismBlock : blueIce) : quartzBricks);
                        putBlock.accept(new int[]{sx * dx, ty, sz * 17}, blk);
                    }
                    // Panel A side piers & horizontal bands (cx = sx*16, cz = sz*(5..12))
                    for (int dz = 5; dz <= 12; dz++) {
                        boolean pier = (dz == 5 || dz == 12);
                        boolean band = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                        if (pier || band) {
                            Block blk = (pier && (ty == 3 || ty == 8)) ? prismBlock
                                    : (band && (ty == 5 || ty == 10) ? blueIce : casing);
                            putBlock.accept(new int[]{sx * 16, ty, sz * dz}, blk);
                        }
                    }
                    // Panel B side piers & horizontal bands (cz = sz*16, cx = sx*(5..12))
                    for (int dx = 5; dx <= 12; dx++) {
                        boolean pier = (dx == 5 || dx == 12);
                        boolean band = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                        if (pier || band) {
                            Block blk = (pier && (ty == 3 || ty == 8)) ? prismBlock
                                    : (band && (ty == 5 || ty == 10) ? blueIce : casing);
                            putBlock.accept(new int[]{sx * dx, ty, sz * 16}, blk);
                        }
                    }
                    // 45° chamfered corner cloister wall (|cx| + |cz| == 30) with wide open 2F passage (#1!)
                    boolean bandY = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                    putBlock.accept(new int[]{sx * 16, ty, sz * 13}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 13, ty, sz * 16}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 17, ty, sz * 13}, bandY ? casing : quartzBricks);
                    putBlock.accept(new int[]{sx * 13, ty, sz * 17}, bandY ? casing : quartzBricks);
                    putBlock.accept(new int[]{sx * 16, ty, sz * 14}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 14, ty, sz * 16}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 15, ty, sz * 15}, bandY ? casing : glass);
                    putBlock.accept(new int[]{sx * 16, ty, sz * 15}, bandY ? casing : blueIce);
                    putBlock.accept(new int[]{sx * 15, ty, sz * 16}, bandY ? casing : blueIce);
                }
                // Cap chamfered corner wall at ty = 12
                for (int[] capPt : new int[][]{{16, 13}, {17, 13}, {13, 16}, {13, 17}, {16, 14}, {15, 15}, {14, 16}, {16, 15}, {15, 16}}) {
                    putState.accept(new int[]{sx * capPt[0], 12, sz * capPt[1]}, slabBot);
                }

                // 3b. Curved outer sealed curtain wall (17.2 <= r <= 21.05, ty = 1..11) + solid avenue return walls
                for (int dx = 5; dx <= 21; dx++) {
                    for (int dz = 5; dz <= 21; dz++) {
                        double r = Math.hypot(dx, dz);
                        if (r < 17.2 || r > 21.05) continue;
                        // Keep interior walkways, shrine walls & chamfered corner completely clear (zero overhang eave #3/#7!)
                        if ((dx <= 15 && dz <= 15) || (dx + dz <= 30)) continue;
                        if ((dx == 16 && dz <= 14) || (dz == 16 && dx <= 14)) continue;
                        int cx = sx * dx;
                        int cz = sz * dz;
                        // Keep North Frost Throne & rear pipe porch (cz >= 18, |cx| <= 5) handled by Section 4
                        if (sz > 0 && cz >= 18 && dx <= 5) continue;
                        if (b.has(cx, 2 - CONTROLLER_TY, cz - CONTROLLER_CZ)) continue;
                        if (r >= 19.4 || dx == 5 || dz == 5) {
                            for (int ty = 1; ty <= 11; ty++) {
                                putBlock.accept(new int[]{cx, ty, cz}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                            }
                            putState.accept(new int[]{cx, 12, cz}, slabBot);
                        } else {
                            putBlock.accept(new int[]{cx, 1, cz}, casing);
                            putBlock.accept(new int[]{cx, 11, cz}, casing);
                            putState.accept(new int[]{cx, 12, cz}, slabBot);
                        }
                    }
                }
                // Cap the top of shrine backing walls & panel rims at ty = 12
                for (int d = 5; d <= 12; d++) {
                    putState.accept(new int[]{sx * 16, 12, sz * d}, slabBot);
                    putState.accept(new int[]{sx * 17, 12, sz * d}, slabBot);
                    putState.accept(new int[]{sx * d, 12, sz * 16}, slabBot);
                    putState.accept(new int[]{sx * d, 12, sz * 17}, slabBot);
                }

                // 3c. 2F Mezzanine Balcony (ty = 6, wide open passage to |cx|+|cz|==30 chamfered wall #1!)
                for (int ax = 13; ax <= 15; ax++) {
                    for (int az = 4; az <= 13; az++) {
                        Block fBlk = (ax == 13 && (az == 6 || az == 13)) ? blueIce
                                : (ax == 14 && (az == 8 || az == 10)) ? prismBlock
                                : (((ax + az) & 1) == 0 ? smoothQuartz : quartzBricks);
                        putBlock.accept(new int[]{sx * ax, 6, sz * az}, fBlk);
                    }
                }
                for (int ax = 5; ax <= 13; ax++) {
                    for (int az = 13; az <= 15; az++) {
                        Block fBlk = (az == 13 && (ax == 5 || ax == 13)) ? blueIce
                                : (az == 14 && (ax == 8 || ax == 10)) ? prismBlock
                                : (((ax + az) & 1) == 0 ? smoothQuartz : quartzBricks);
                        putBlock.accept(new int[]{sx * ax, 6, sz * az}, fBlk);
                    }
                }
                for (int[] cornerPt : new int[][]{{14, 14}, {15, 14}, {14, 15}}) {
                    putBlock.accept(new int[]{sx * cornerPt[0], 6, sz * cornerPt[1]}, smoothQuartz);
                }
                // Mezzanine support columns (ty = 2..5): 1 corner column at {13,13} + outer column at {5,13} (#4!)
                for (int[] col : new int[][]{{13, 6}, {13, 13}, {5, 13}}) {
                    for (int ty = 2; ty <= 5; ty++) {
                        putState.accept(new int[]{sx * col[0], ty, sz * col[1]}, (ty == 2 || ty == 5) ? casing.defaultBlockState() : pillarY);
                    }
                }
                // Connected Glacial Prism Wall balustrades along inner edge of 2F balcony (ty = 7)
                // Panel A edge: |cx| = 13, |cz| = 6..13 (|cz| = 4..5 left open for stair landing!)
                for (int dz = 6; dz <= 13; dz++) {
                    boolean isPost = (dz == 6 || dz == 13);
                    if (isPost) {
                        putBlock.accept(new int[]{sx * 13, 7, sz * dz}, chiseledQuartz);
                    } else {
                        putState.accept(new int[]{sx * 13, 7, sz * dz}, connectedWall(prismWall, true, true, false, false));
                    }
                }
                // Panel B edge: |cz| = 13, |cx| = 5..12
                for (int dx = 5; dx <= 12; dx++) {
                    if (dx == 5) {
                        putBlock.accept(new int[]{sx * 5, 7, sz * 13}, chiseledQuartz);
                    } else {
                        putState.accept(new int[]{sx * dx, 7, sz * 13}, connectedWall(prismWall, false, false, true, true));
                    }
                }
                // Safety end-return rail on Panel B edge onto structural pier (|cx| = 5, |cz| = 14..15 — clear of col 6!)
                for (int dz = 14; dz <= 15; dz++) {
                    putState.accept(new int[]{sx * 5, 7, sz * dz}, connectedWall(prismWall, true, true, false, false));
                }

                // 3d. Straight 2-wide Quadrant Staircase (|cz| = 4..5, |cx| = 8..12, ty = 2..6 -> lands on ty = 6 balcony!)
                Direction climbFacing = sx > 0 ? Direction.EAST : Direction.WEST;
                Direction backFacing = climbFacing.getOpposite();
                for (int step = 0; step < 5; step++) {
                    int ax = 8 + step;
                    int sy = 2 + step;
                    for (int dz = 4; dz <= 5; dz++) {
                        putState.accept(new int[]{sx * ax, sy, sz * dz}, stairs(climbFacing, Half.BOTTOM));
                        if (step > 0) {
                            putState.accept(new int[]{sx * ax, sy - 1, sz * dz}, stairs(backFacing, Half.TOP));
                        }
                    }
                    // Flanking low stepped cheek walls + prism-wall guardrail at |cz| = 3 & |cz| = 6
                    for (int dz : new int[]{3, 6}) {
                        for (int ty = 1; ty <= sy; ty++) {
                            putBlock.accept(new int[]{sx * ax, ty, sz * dz}, ty == sy ? blueIce : casing);
                        }
                        putState.accept(new int[]{sx * ax, sy + 1, sz * dz}, connectedWall(prismWall, false, false, true, true));
                    }
                }
                // Connect stair top cheek post at |cx| = 13, |cz| = 3 cleanly
                putBlock.accept(new int[]{sx * 13, 6, sz * 3}, casing);
                putBlock.accept(new int[]{sx * 13, 7, sz * 3}, chiseledQuartz);
                for (int ty = 2; ty <= 5; ty++) {
                    putState.accept(new int[]{sx * 13, ty, sz * 3}, pillarY);
                }
            }
        }

        // 3e. Register ALL 288 Shrine Unit Slots via canonical getShrineSlots()
        for (ShrineSlotInfo slot : getShrineSlots()) {
            b.set(slot.cx(), slot.ty() - CONTROLLER_TY, slot.cz() - CONTROLLER_CZ, matcherShrineWall, ROLE_SHRINE_WALL);
        }

        // =====================================================================
        // SECTION 4: NORTH "FROST THRONE" HIGH ALTAR (cz = 13..20), REAR PIPE ALCOVE,
        //            AURORA ROSE WINDOW & SWEEPING ICE-WINGS (ty = 1..45)
        // =====================================================================
        // Dais steps ascending toward +Z (FACING = SOUTH for Half.BOTTOM climbing +Z)
        for (int cx = -3; cx <= 3; cx++) {
            putState.accept(new int[]{cx, 2, 13}, stairs(Direction.SOUTH, Half.BOTTOM));
            putBlock.accept(new int[]{cx, 2, 14}, casing);
            putState.accept(new int[]{cx, 3, 14}, stairs(Direction.SOUTH, Half.BOTTOM));
        }
        // Dais deck (ty = 2..3, |cx| <= 4, cz = 15..16)
        for (int cx = -4; cx <= 4; cx++) {
            for (int cz = 15; cz <= 16; cz++) {
                putBlock.accept(new int[]{cx, 2, cz}, casing);
                putBlock.accept(new int[]{cx, 3, cz}, (Math.abs(cx) == 4 || Math.abs(cx) == 0) ? blueIce : quartzBricks);
            }
        }
        // Flanking dais cheek steps at |cx| == 4
        for (int sx : new int[]{-4, 4}) {
            putBlock.accept(new int[]{sx, 2, 13}, blueIce);
            putBlock.accept(new int[]{sx, 2, 14}, casing);
            putBlock.accept(new int[]{sx, 3, 14}, chiseledQuartz);
            for (int ty = 4; ty <= 11; ty++) {
                putState.accept(new int[]{sx, ty, 17}, (ty == 4 || ty == 11) ? casing.defaultBlockState() : pillarY);
            }
        }
        // Solid rear pipe-service porch terrace (ty = 1..3, |cx| <= 5, cz = 17..19) + rear stairs descending +Z
        for (int cx = -5; cx <= 5; cx++) {
            for (int cz = 17; cz <= 19; cz++) {
                for (int ty = 1; ty <= 3; ty++) {
                    Block blk = (ty == 3)
                            ? (Math.abs(cx) == 0 ? prismBlock : (Math.abs(cx) >= 4 ? blueIce : quartzBricks))
                            : casing;
                    putBlock.accept(new int[]{cx, ty, cz}, blk);
                }
            }
        }
        for (int cx = -3; cx <= 3; cx++) {
            putBlock.accept(new int[]{cx, 1, 20}, casing);
            putState.accept(new int[]{cx, 2, 20}, stairs(Direction.NORTH, Half.BOTTOM));
            putState.accept(new int[]{cx, 1, 21}, stairs(Direction.NORTH, Half.BOTTOM));
            putBlock.accept(new int[]{cx, 0, 22}, casing);
            putBlock.accept(new int[]{cx, 0, 23}, (Math.abs(cx) == 3 || cx == 0) ? blueIce : casing);
        }
        for (int sx : new int[]{-1, 1}) {
            for (int ax = 4; ax <= 5; ax++) {
                for (int ty = 1; ty <= 3; ty++) {
                    putBlock.accept(new int[]{sx * ax, ty, 20}, ty == 3 ? blueIce : casing);
                }
                for (int ty = 1; ty <= 2; ty++) {
                    putBlock.accept(new int[]{sx * ax, ty, 21}, ty == 2 ? blueIce : casing);
                }
            }
        }

        // Front Controller row (ty = 4, cz = 17) — EXACT preserved slot order!
        b.set(3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);
        b.set(2, 0, 0, matcherFluidIn, ROLE_FLUID_INPUT_SLOT);
        b.set(1, 0, 0, matcherItemIn, ROLE_ITEM_INPUT_SLOT);
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(PermafrostPantheonControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        b.set(-1, 0, 0, matcherItemOut, ROLE_ITEM_OUTPUT_SLOT);
        b.set(-2, 0, 0, matcherFluidOut, ROLE_FLUID_OUTPUT_SLOT);
        b.set(-3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);

        // Exposed upper functional unit row (ty = 5, cz = 17)
        for (int cx : new int[]{-3, -2, -1, 1, 2, 3}) {
            b.set(cx, 5 - CONTROLLER_TY, 0, matcherPerfSlot, ROLE_PERF_SLOT);
        }
        putBlock.accept(new int[]{0, 5, 17}, prismBlock);

        // Solid arched lintel hood at ty = 6 above console (cz = 17..19)
        // Rear pipe alcove: (±1..±2, ty=4..5, cz=18..23) is intentionally LEFT OPEN AIR!
        for (int cx = -5; cx <= 5; cx++) {
            putBlock.accept(new int[]{cx, 6, 17}, Math.abs(cx) <= 2 ? blueIce : casing);
            putBlock.accept(new int[]{cx, 6, 18}, Math.abs(cx) <= 2 ? blueIce : casing);
            putBlock.accept(new int[]{cx, 6, 19}, casing);
        }
        // Rear buttress piers flanking the open pipe alcove (cz = 18..19; leave ±1..±2 ty=4..5 open!)
        for (int ty = 4; ty <= 5; ty++) {
            putBlock.accept(new int[]{0, ty, 18}, ty == 4 ? blueIce : prismBlock);
            for (int sx : new int[]{-1, 1}) {
                putBlock.accept(new int[]{sx * 3, ty, 18}, casing);
                putBlock.accept(new int[]{sx * 4, ty, 18}, casing);
                putBlock.accept(new int[]{sx * 5, ty, 18}, casing);
                putState.accept(new int[]{sx * 3, ty, 19}, pillarY);
                putBlock.accept(new int[]{sx * 4, ty, 19}, casing);
                putBlock.accept(new int[]{sx * 5, ty, 19}, casing);
            }
        }
        // Connect (±5, ty=1..12, cz=17) seamlessly into Panel B piers
        for (int sx : new int[]{-5, 5}) {
            for (int ty = 1; ty <= 12; ty++) {
                putBlock.accept(new int[]{sx, ty, 17}, (ty == 3 || ty == 8) ? prismBlock : (ty == 1 || ty == 6 || ty == 11 ? blueIce : casing));
            }
        }
        // Solid reredos masonry bridging ty = 7..12 seamlessly up to the circular Rose Window rim (#7 fix!)
        for (int ty = 7; ty <= 12; ty++) {
            for (int cx = -5; cx <= 5; cx++) {
                if (Math.hypot(cx, ty - 16) < 6.0) continue;
                Block backBlk = (ty == 11 || Math.abs(cx) == 5) ? blueIce : quartzBricks;
                putBlock.accept(new int[]{cx, ty, 18}, backBlk);
                if (ty <= 11) {
                    putBlock.accept(new int[]{cx, ty, 17}, backBlk);
                } else {
                    putState.accept(new int[]{cx, 12, 17}, slabBot);
                }
            }
        }

        // Giant Circular Aurora Rose Window Wall (cz = 18, centered at (0, 16, 18), R = 6.2)
        for (int ty = 7; ty <= 25; ty++) {
            for (int cx = -7; cx <= 7; cx++) {
                int dy = ty - 16;
                double d = Math.hypot(cx, dy);
                if (d > 7.4) continue;
                if (d >= 6.0) {
                    putBlock.accept(new int[]{cx, ty, 18}, ((Math.abs(cx) + Math.abs(dy)) % 2 == 0) ? blueIce : casing);
                } else if (d <= 1.2) {
                    putBlock.accept(new int[]{cx, ty, 18}, prismBlock);
                } else if (cx == 0 || dy == 0 || Math.abs(cx) == Math.abs(dy) || Math.abs(d - 3.6) < 0.45) {
                    putBlock.accept(new int[]{cx, ty, 18}, d < 3.2 ? smoothQuartz : blueIce);
                } else {
                    putBlock.accept(new int[]{cx, ty, 18}, glass);
                }
            }
        }
        // Side ties anchoring the Rose Window base down onto the Panel B buttresses at (±6, 1..20, 18..20)
        for (int sx : new int[]{-1, 1}) {
            putLine6(putBlock, sx * 7, 16, 18, sx * 6, 16, 20, casing);
            putLine6(putBlock, sx * 7, 10, 18, sx * 6, 10, 20, casing);
        }

        // Sweeping B3 Ice-Wings flanking the Aurora Rose Window (cz = 18, 6-connected feathers!)
        for (int sx : new int[]{-1, 1}) {
            // Main sweeping upper wing feather starting outside Rose Window rim (6,16) -> (13,33)
            int[][] wingPath = {
                    {6, 16}, {8, 20}, {10, 24}, {12, 29}, {13, 33}
            };
            for (int i = 0; i < wingPath.length - 1; i++) {
                putLine6(putBlock, sx * wingPath[i][0], wingPath[i][1], 18,
                        sx * wingPath[i + 1][0], wingPath[i + 1][1], 18, blueIce);
                putLine6(putBlock, sx * (wingPath[i][0] + 1), wingPath[i][1] + 1, 18,
                        sx * (wingPath[i + 1][0] + 1), wingPath[i + 1][1] + 1, 18, i % 2 == 0 ? glass : packedIce);
            }
            // Secondary middle wing feather (7,13) -> (12,24)
            putLine6(putBlock, sx * 7, 13, 18, sx * 10, 18, 18, packedIce);
            putLine6(putBlock, sx * 10, 18, 18, sx * 12, 24, 18, blueIce);
            // Lower wing accent connecting to monolith (6,20)
            putLine6(putBlock, sx * 6, 12, 18, sx * 6, 12, 20, casing);
        }

        // Central Frost Throne Spire rising cleanly up to ty = 45 (EXACT HEIGHT = 46!)
        for (int ty = 22; ty <= 45; ty++) {
            Block blk = (ty % 5 == 0) ? prismBlock : (ty >= 36 ? blueIce : (ty % 2 == 0 ? casing : smoothQuartz));
            putBlock.accept(new int[]{0, ty, 18}, blk);
            if (ty <= 34) {
                putBlock.accept(new int[]{-1, ty, 18}, ty % 3 == 0 ? blueIce : casing);
                putBlock.accept(new int[]{1, ty, 18}, ty % 3 == 0 ? blueIce : casing);
            } else if (ty <= 40) {
                putBlock.accept(new int[]{-1, ty, 18}, packedIce);
                putBlock.accept(new int[]{1, ty, 18}, packedIce);
            }
        }

        // =====================================================================
        // SECTION 5: 12 GLACIAL MONOLITH SPIRES, 8 FLYING-BUTTRESS ARCHES & OPEN SKY CROWN RING
        // =====================================================================
        int[][] monoliths = {
                {-16, -16, 37}, {16, -16, 37}, {-16, 16, 37}, {16, 16, 37},
                {-6, -20, 33}, {6, -20, 33}, {-6, 20, 33}, {6, 20, 33},
                {-20, -6, 33}, {20, -6, 33}, {-20, 6, 33}, {20, 6, 33}
        };
        for (int[] m : monoliths) {
            int mx = m[0], mz = m[1], topH = m[2];
            // Grounded octagonal-chamfered 3×3 base plinth (ty = 1..4)
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(mx + dx) == 17 && Math.abs(mz + dz) == 17) continue;
                    if (Math.abs(mx) == 16 && Math.abs(mz) == 16 && Math.abs(mx + dx) == 15 && Math.abs(mz + dz) == 15) continue;
                    for (int ty = 1; ty <= 4; ty++) {
                        boolean center = (dx == 0 && dz == 0);
                        boolean corner = (Math.abs(dx) == 1 && Math.abs(dz) == 1);
                        if (ty >= 4 && corner) continue;
                        putBlock.accept(new int[]{mx + dx, ty, mz + dz}, center ? blueIce : casing);
                    }
                }
            }
            // Tapering faceted monolith shaft
            for (int ty = 5; ty <= topH; ty++) {
                Block shaft = (ty == topH - 2) ? prismBlock : (ty >= topH - 6 ? blueIce : (ty % 3 == 0 ? packedIce : casing));
                putBlock.accept(new int[]{mx, ty, mz}, shaft);
                if (ty <= 24) {
                    putBlock.accept(new int[]{mx + 1, ty, mz}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx - 1, ty, mz}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx, ty, mz + 1}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx, ty, mz - 1}, ty % 4 == 0 ? blueIce : smoothQuartz);
                } else if (ty <= topH - 5) {
                    // Slender chamfer buttresses
                    putBlock.accept(new int[]{mx + (mx > 0 ? -1 : 1), ty, mz}, packedIce);
                    putBlock.accept(new int[]{mx, ty, mz + (mz > 0 ? -1 : 1)}, packedIce);
                }
            }
        }

        // Open Octagonal Sky Crown Ring (7.8 <= r <= 9.2, ty = 35..36; r < 7.8 is 100% OPEN SKY!)
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 7.8 || r > 9.2) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                boolean cardinal = (ax == 0 || az == 0);
                boolean diag = (ax == az);
                putBlock.accept(new int[]{cx, 35, cz}, (cardinal || diag) ? blueIce : casing);
                if (r >= 7.8 && r <= 9.2) {
                    putBlock.accept(new int[]{cx, 36, cz}, (cardinal || diag) ? prismBlock : smoothQuartz);
                }
            }
        }

        // 8 Sweeping 6-Connected Flying-Buttress Arches (ty = 21 -> 35) + 8 Crown Pinnacles (ty = 37..40)
        for (int k = 0; k < 8; k++) {
            double ang = Math.PI * 2.0 * k / 8.0;
            double dirX = Math.cos(ang);
            double dirZ = Math.sin(ang);
            boolean isCardinal = (k % 2 == 0);
            int prevX = (int) Math.round(dirX * (isCardinal ? 19.0 : 22.6));
            int prevZ = (int) Math.round(dirZ * (isCardinal ? 19.0 : 22.6));
            int prevY = 21;

            // Anchor cardinal arches down to their supporting walls/piers (South/East/West portals or North rose frame!)
            if (isCardinal) {
                if (prevZ == 19 && prevX == 0) {
                    putLine6(putBlock, 0, 21, 18, 0, 21, 19, casing);
                } else {
                    // Connect cardinal arch springer to nearest twin monolith pair (±6, ±20) or (±20, ±6)
                    if (Math.abs(prevZ) >= Math.abs(prevX)) {
                        int az = prevZ > 0 ? 20 : -20;
                        putLine6(putBlock, -6, 21, az, 6, 21, az, casing);
                        putLine6(putBlock, 0, 21, az, prevX, 21, prevZ, casing);
                    } else {
                        int ax = prevX > 0 ? 20 : -20;
                        putLine6(putBlock, ax, 21, -6, ax, 21, 6, casing);
                        putLine6(putBlock, ax, 21, 0, prevX, 21, prevZ, casing);
                    }
                }
            }

            int steps = 12;
            for (int s = 1; s <= steps; s++) {
                double t = s / (double) steps;
                double r = (isCardinal ? 19.0 : 22.6) * (1.0 - t) + 8.5 * t;
                int y = (int) Math.round(21.0 + 14.0 * Math.sin(t * Math.PI * 0.5));
                int nx = (int) Math.round(dirX * r);
                int nz = (int) Math.round(dirZ * r);
                putLine6(putBlock, prevX, prevY, prevZ, nx, y, nz, s % 3 == 0 ? blueIce : casing);
                // 2-block-tall iridescent aurora glass web tucked cleanly under the arch spine
                if (t > 0.10 && t < 0.90) {
                    putBlock.accept(new int[]{nx, y - 1, nz}, glass);
                    if (t > 0.20 && t < 0.80) {
                        putBlock.accept(new int[]{nx, y - 2, nz}, glass);
                    }
                }
                prevX = nx;
                prevZ = nz;
                prevY = y;
            }
            // Ensure crisp junction directly onto sky crown ring + crown pinnacle (ty = 37..40)
            putLine6(putBlock, prevX, prevY, prevZ, (int) Math.round(dirX * 8.5), 35, (int) Math.round(dirZ * 8.5), casing);
            int px = (int) Math.round(dirX * 8.5);
            int pz = (int) Math.round(dirZ * 8.5);
            putBlock.accept(new int[]{px, 36, pz}, prismBlock);
            for (int ty = 37; ty <= 40; ty++) {
                putBlock.accept(new int[]{px, ty, pz}, ty == 40 ? prismBlock : blueIce);
            }
        }

        // Post-pass: guarantee solid casing foundation at ty = 0 under every ty = 1 block (Bottom holes: 0)
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (b.has(cx, 1 - CONTROLLER_TY, cz - CONTROLLER_CZ)
                        && !b.has(cx, -CONTROLLER_TY, cz - CONTROLLER_CZ)) {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // =====================================================================
        // SECTION 6: RESERVED VFX AIR ZONE (ALWAYS CHECKED, REGARDLESS OF TOGGLE)
        // =====================================================================
        for (int ty = 2; ty <= 12; ty++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (Math.hypot(dx, dz) <= 3.5) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = dz - CONTROLLER_CZ;
                        if (!b.has(dx, ly, lz)) {
                            b.set(dx, ly, lz, matcherVfxAir, ROLE_VFX_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 13; ty <= 34; ty++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.hypot(dx, dz) <= 2.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = dz - CONTROLLER_CZ;
                        if (!b.has(dx, ly, lz)) {
                            b.set(dx, ly, lz, matcherVfxAir, ROLE_VFX_AIR);
                        }
                    }
                }
            }
        }

        return b.build();
    }

    /**
     * Preserved initial 47×46×47 (v1) blueprint used strictly by Dreamwand one-click dismantle.
     */

    /**
     * Preserved v3 (chamfer-28) 47×46×47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    private static MultiblockBlueprint buildLegacyV3Chamfer28Blueprint() {
        Block casing = ModBlocks.PERMAFROST_PANTHEON_CASING.get();
        Block glass = ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get();
        Block controller = ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get();
        Block blankUnit = ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.PERMAFROST_PANTHEON_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.PERMAFROST_PANTHEON_ANCHOR_UNIT.get();

        Block blueIce = Blocks.BLUE_ICE;
        Block packedIce = Blocks.PACKED_ICE;
        Block smoothQuartz = Blocks.SMOOTH_QUARTZ;
        Block quartzBricks = Blocks.QUARTZ_BRICKS;
        Block chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK;
        Block calcite = Blocks.CALCITE;
        Block prismBlock = ModBlocks.GLACIAL_PRISM_BLOCK.get();
        Block prismWall = ModBlocks.GLACIAL_PRISM_WALL.get();

        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState slabBot = slab(SlabType.BOTTOM);

        // 1. Interior 288 shrine slots (4 quadrants × 2 orthogonal 6×3 panels × 2 floors = 288)
        Set<Block> shrineAllowed = Set.of(
                blankUnit,
                ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_MODULE_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_CATALYST_UNIT.get()
        );
        MultiblockBlueprint.BlockMatcher matcherShrineWall = MultiblockBlueprint.BlockMatcher.anyOf(
                shrineAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.shrine_wall")
        );

        // 2. Front row 4 I/O slots: corresponding I/O unit, Blank Unit, OR Permafrost Pantheon Casing
        MultiblockBlueprint.BlockMatcher matcherFluidIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_input")
        );
        MultiblockBlueprint.BlockMatcher matcherItemIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_input")
        );
        MultiblockBlueprint.BlockMatcher matcherItemOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_output")
        );
        MultiblockBlueprint.BlockMatcher matcherFluidOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_output")
        );

        // 3. 6 interchangeable core functional slots
        Set<Block> perfAllowed = new LinkedHashSet<>();
        perfAllowed.add(blankUnit);
        perfAllowed.add(casing);
        perfAllowed.add(linkUnit);
        perfAllowed.add(anchorUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isCoreFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    perfAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                perfAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.perf_slot")
        );
        Set<Block> addonPerfAllowed = new LinkedHashSet<>();
        addonPerfAllowed.add(casing);
        addonPerfAllowed.add(blankUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isAddonFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    addonPerfAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherAddonPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                addonPerfAllowed,
                casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.addon_perf_slot")
        );

        MultiblockBlueprint.BlockMatcher matcherVfxAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.multiblock.expected.vfx_air")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("permafrost_pantheon");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // =====================================================================
        // SECTION 1: SOLID 47×47 GROUND FOUNDATION (ty = 0, ZERO exposed inner tiles!)
        // =====================================================================
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inPantheonGround(cx, cz)) continue;
                double r = Math.hypot(cx, cz);
                boolean exposedEdge = r >= 20.6
                        || !inPantheonGround(cx + 1, cz)
                        || !inPantheonGround(cx - 1, cz)
                        || !inPantheonGround(cx, cz + 1)
                        || !inPantheonGround(cx, cz - 1);
                if (r <= 1.6) {
                    putBlock.accept(new int[]{cx, 0, cz}, prismBlock);
                } else if (r <= 3.7) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((cx + cz) & 1) == 0 ? blueIce : packedIce);
                } else if (exposedEdge) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((Math.abs(cx) + Math.abs(cz)) % 4 == 0) ? blueIce : casing);
                } else {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // =====================================================================
        // SECTION 2: C2 SNOWFLAKE MIRROR-ICE PLAZA FLOOR (ty = 1, 0 glass!) & B3 SUNKEN PIT (r <= 3.6)
        // =====================================================================
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                double r = Math.hypot(cx, cz);
                if (r > 21.8 && Math.abs(cx) > 4 && Math.abs(cz) > 4) continue;
                if (r <= 3.6) continue; // Sunken abyssal cryo-forge pit!
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (r <= 4.6) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 0 || az == 0 || ax == az) ? blueIce : casing);
                    putState.accept(new int[]{cx, 2, cz}, slabBot);
                } else if (ax == 0 || az == 0 || ax == az) {
                    // 8-pointed snowflake crystalline rays
                    boolean node = (ax % 4 == 0 && az % 4 == 0) && r <= 17.0;
                    putBlock.accept(new int[]{cx, 1, cz}, node ? prismBlock : (r <= 14.0 ? blueIce : chiseledQuartz));
                } else if (Math.abs(r - 8.2) < 0.55 || Math.abs(r - 12.2) < 0.55) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 4 || az == 4) ? prismBlock : blueIce);
                } else if (r > 20.5) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                } else {
                    int tx = Math.floorDiv(cx + 1, 2);
                    int tz = Math.floorDiv(cz + 1, 2);
                    putBlock.accept(new int[]{cx, 1, cz}, ((tx + tz) & 1) == 0 ? smoothQuartz : (Math.abs(tx - tz) % 2 == 0 ? packedIce : calcite));
                }
            }
        }

        // Ground-flush 2-step portal stairs at South (cz=-23), West (cx=-23), East (cx=+23)
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.WEST, Direction.EAST}) {
            // Note: Direction.NORTH has stepZ=-1 (South portal at cz=-23 in template space)
            int dx = dir.getStepX();
            int dz = dir.getStepZ();
            int px = -dz;
            int pz = dx;
            Direction inwardFacing = dir.getOpposite();
            for (int step = 0; step < 2; step++) {
                int dist = 23 - step;
                for (int w = -3; w <= 3; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    for (int ty = 0; ty < step; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, casing);
                    }
                    putState.accept(new int[]{x, step, z}, stairs(inwardFacing, Half.BOTTOM));
                }
                // Flanking low cheek walls at |w| == 4 (1 block above step)
                int wallTop = step + 1;
                for (int s : new int[]{-4, 4}) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= wallTop; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, ty == wallTop ? blueIce : casing);
                    }
                }
            }
            // Threshold landing flush behind stairs (dist = 21, |w| <= 3)
            for (int w = -3; w <= 3; w++) {
                int x = dx * 21 + px * w;
                int z = dz * 21 + pz * w;
                putBlock.accept(new int[]{x, 0, z}, casing);
                putBlock.accept(new int[]{x, 1, z}, w == 0 ? prismBlock : (Math.abs(w) == 3 ? blueIce : smoothQuartz));
            }
            // Portal arch jamb piers flanking the 7-wide avenue (|w| == 4, dist = 20..21)
            for (int s : new int[]{-4, 4}) {
                int x20 = dx * 20 + px * s;
                int z20 = dz * 20 + pz * s;
                int x21 = dx * 21 + px * s;
                int z21 = dz * 21 + pz * s;
                for (int ty = 0; ty <= 11; ty++) {
                    putState.accept(new int[]{x20, ty, z20}, (ty <= 2 || ty >= 10) ? casing.defaultBlockState() : pillarY);
                    putBlock.accept(new int[]{x21, ty, z21}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                }
                putBlock.accept(new int[]{x20, 12, z20}, blueIce);
                putBlock.accept(new int[]{x21, 12, z21}, blueIce);
            }
        }

        // =====================================================================
        // SECTION 3: FOUR-QUADRANT 2-STORY CLOISTER GALLERIES (4 × 72 = 288 SHRINE SLOTS)
        //            + 4 SMOOTH QUADRANT STAIRCASES (ty = 1 -> 6)
        //            + SEALED OUTER CURTAIN WALL (ZERO grass/void leaks!)
        // =====================================================================
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                // 3a. Solid backing walls & piers framing Panel A (|cx|=16) and Panel B (|cz|=16)
                for (int ty = 1; ty <= 11; ty++) {
                    // Panel A backing wall (cx = sx*17, cz = sz*(5..12))
                    for (int dz = 5; dz <= 12; dz++) {
                        boolean pier = (dz == 5 || dz == 12);
                        Block blk = (ty == 1 || ty == 6 || ty == 11) ? casing
                                : (pier ? ((ty == 3 || ty == 8) ? prismBlock : blueIce) : quartzBricks);
                        putBlock.accept(new int[]{sx * 17, ty, sz * dz}, blk);
                    }
                    // Panel B backing wall (cz = sz*17, cx = sx*(5..12))
                    for (int dx = 5; dx <= 12; dx++) {
                        boolean pier = (dx == 5 || dx == 12);
                        Block blk = (ty == 1 || ty == 6 || ty == 11) ? casing
                                : (pier ? ((ty == 3 || ty == 8) ? prismBlock : blueIce) : quartzBricks);
                        putBlock.accept(new int[]{sx * dx, ty, sz * 17}, blk);
                    }
                    // Panel A side piers & horizontal bands (cx = sx*16, cz = sz*(5..12))
                    for (int dz = 5; dz <= 12; dz++) {
                        boolean pier = (dz == 5 || dz == 12);
                        boolean band = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                        if (pier || band) {
                            Block blk = (pier && (ty == 3 || ty == 8)) ? prismBlock
                                    : (band && (ty == 5 || ty == 10) ? blueIce : casing);
                            putBlock.accept(new int[]{sx * 16, ty, sz * dz}, blk);
                        }
                    }
                    // Panel B side piers & horizontal bands (cz = sz*16, cx = sx*(5..12))
                    for (int dx = 5; dx <= 12; dx++) {
                        boolean pier = (dx == 5 || dx == 12);
                        boolean band = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                        if (pier || band) {
                            Block blk = (pier && (ty == 3 || ty == 8)) ? prismBlock
                                    : (band && (ty == 5 || ty == 10) ? blueIce : casing);
                            putBlock.accept(new int[]{sx * dx, ty, sz * 16}, blk);
                        }
                    }
                    // 45° chamfered corner cloister wall (|cx| + |cz| == 28) with glowing lancet glass
                    boolean bandY = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                    putBlock.accept(new int[]{sx * 15, ty, sz * 13}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 13, ty, sz * 15}, bandY ? casing : smoothQuartz);
                    putBlock.accept(new int[]{sx * 14, ty, sz * 14}, bandY ? casing : glass);
                    putBlock.accept(new int[]{sx * 15, ty, sz * 14}, bandY ? casing : blueIce);
                    putBlock.accept(new int[]{sx * 14, ty, sz * 15}, bandY ? casing : blueIce);
                }
                // Cap chamfered corner wall at ty = 12
                for (int[] capPt : new int[][]{{15, 13}, {13, 15}, {14, 14}, {15, 14}, {14, 15}}) {
                    putState.accept(new int[]{sx * capPt[0], 12, sz * capPt[1]}, slabBot);
                }

                // 3b. Curved outer sealed curtain wall (17.2 <= r <= 21.05, ty = 1..11) + solid avenue return walls
                for (int dx = 5; dx <= 21; dx++) {
                    for (int dz = 5; dz <= 21; dz++) {
                        double r = Math.hypot(dx, dz);
                        if (r < 17.2 || r > 21.05) continue;
                        // Keep shrine panel corridors & chamfered corner interior clear
                        if ((dx == 16 && dz <= 12) || (dz == 16 && dx <= 12)) continue;
                        if (dx >= 13 && dz >= 13 && (dx + dz) <= 28) continue;
                        int cx = sx * dx;
                        int cz = sz * dz;
                        // Keep North Frost Throne & rear pipe porch (cz >= 18, |cx| <= 5) handled by Section 4
                        if (sz > 0 && cz >= 18 && dx <= 5) continue;
                        if (b.has(cx, 2 - CONTROLLER_TY, cz - CONTROLLER_CZ)) continue;
                        if (r >= 19.4 || dx == 5 || dz == 5) {
                            for (int ty = 1; ty <= 11; ty++) {
                                putBlock.accept(new int[]{cx, ty, cz}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                            }
                            putState.accept(new int[]{cx, 12, cz}, slabBot);
                        } else {
                            putBlock.accept(new int[]{cx, 1, cz}, casing);
                            putBlock.accept(new int[]{cx, 11, cz}, casing);
                            putState.accept(new int[]{cx, 12, cz}, slabBot);
                        }
                    }
                }
                // Cap the top of shrine backing walls & panel rims at ty = 12
                for (int d = 5; d <= 12; d++) {
                    putState.accept(new int[]{sx * 16, 12, sz * d}, slabBot);
                    putState.accept(new int[]{sx * 17, 12, sz * d}, slabBot);
                    putState.accept(new int[]{sx * d, 12, sz * 16}, slabBot);
                    putState.accept(new int[]{sx * d, 12, sz * 17}, slabBot);
                }

                // 3c. 2F Mezzanine Balcony (ty = 6, chamfered corner matching 45° wall, clear walkway!)
                for (int ax = 13; ax <= 15; ax++) {
                    for (int az = 4; az <= 12; az++) {
                        Block fBlk = (ax == 13 && (az == 6 || az == 12)) ? blueIce
                                : (ax == 14 && (az == 8 || az == 10)) ? prismBlock
                                : (((ax + az) & 1) == 0 ? smoothQuartz : quartzBricks);
                        putBlock.accept(new int[]{sx * ax, 6, sz * az}, fBlk);
                    }
                }
                for (int ax = 5; ax <= 12; ax++) {
                    for (int az = 13; az <= 15; az++) {
                        Block fBlk = (az == 13 && (ax == 6 || ax == 12)) ? blueIce
                                : (az == 14 && (ax == 8 || ax == 10)) ? prismBlock
                                : (((ax + az) & 1) == 0 ? smoothQuartz : quartzBricks);
                        putBlock.accept(new int[]{sx * ax, 6, sz * az}, fBlk);
                    }
                }
                for (int[] triPt : new int[][]{{13, 13}, {14, 13}, {13, 14}}) {
                    putBlock.accept(new int[]{sx * triPt[0], 6, sz * triPt[1]}, smoothQuartz);
                }
                // Mezzanine support columns (ty = 2..5)
                for (int[] col : new int[][]{{13, 6}, {13, 12}, {12, 13}, {6, 13}}) {
                    for (int ty = 2; ty <= 5; ty++) {
                        putState.accept(new int[]{sx * col[0], ty, sz * col[1]}, (ty == 2 || ty == 5) ? casing.defaultBlockState() : pillarY);
                    }
                }
                // Connected Glacial Prism Wall balustrades along inner edge of 2F balcony (ty = 7)
                // Panel A edge: |cx| = 13, |cz| = 6..13 (|cz| = 4..5 left open for stair landing!)
                for (int dz = 6; dz <= 13; dz++) {
                    boolean isPost = (dz == 6 || dz == 13);
                    if (isPost) {
                        putBlock.accept(new int[]{sx * 13, 7, sz * dz}, chiseledQuartz);
                    } else {
                        putState.accept(new int[]{sx * 13, 7, sz * dz}, connectedWall(prismWall, true, true, false, false));
                    }
                }
                // Panel B edge: |cz| = 13, |cx| = 5..12
                for (int dx = 5; dx <= 12; dx++) {
                    if (dx == 5) {
                        putBlock.accept(new int[]{sx * 5, 7, sz * 13}, chiseledQuartz);
                    } else {
                        putState.accept(new int[]{sx * dx, 7, sz * 13}, connectedWall(prismWall, false, false, true, true));
                    }
                }
                // Safety end-return rail on Panel B edge onto structural pier (|cx| = 5, |cz| = 14..15 — clear of col 6!)
                for (int dz = 14; dz <= 15; dz++) {
                    putState.accept(new int[]{sx * 5, 7, sz * dz}, connectedWall(prismWall, true, true, false, false));
                }

                // 3d. Straight 2-wide Quadrant Staircase (|cz| = 4..5, |cx| = 8..12, ty = 2..6 -> lands on ty = 6 balcony!)
                Direction climbFacing = sx > 0 ? Direction.EAST : Direction.WEST;
                Direction backFacing = climbFacing.getOpposite();
                for (int step = 0; step < 5; step++) {
                    int ax = 8 + step;
                    int sy = 2 + step;
                    for (int dz = 4; dz <= 5; dz++) {
                        putState.accept(new int[]{sx * ax, sy, sz * dz}, stairs(climbFacing, Half.BOTTOM));
                        if (step > 0) {
                            putState.accept(new int[]{sx * ax, sy - 1, sz * dz}, stairs(backFacing, Half.TOP));
                        }
                    }
                    // Flanking low stepped cheek walls + prism-wall guardrail at |cz| = 3 & |cz| = 6
                    for (int dz : new int[]{3, 6}) {
                        for (int ty = 1; ty <= sy; ty++) {
                            putBlock.accept(new int[]{sx * ax, ty, sz * dz}, ty == sy ? blueIce : casing);
                        }
                        if (step == 4) {
                            putBlock.accept(new int[]{sx * ax, sy + 1, sz * dz}, chiseledQuartz);
                        } else {
                            putState.accept(new int[]{sx * ax, sy + 1, sz * dz}, connectedWall(prismWall, false, false, true, true));
                        }
                    }
                }
                // Connect stair top cheek post at |cx| = 13, |cz| = 3 cleanly
                putBlock.accept(new int[]{sx * 13, 6, sz * 3}, casing);
                putBlock.accept(new int[]{sx * 13, 7, sz * 3}, chiseledQuartz);
                for (int ty = 2; ty <= 5; ty++) {
                    putState.accept(new int[]{sx * 13, ty, sz * 3}, pillarY);
                }
            }
        }

        // 3e. Register ALL 288 Shrine Unit Slots via canonical getShrineSlots()
        for (ShrineSlotInfo slot : getShrineSlots()) {
            b.set(slot.cx(), slot.ty() - CONTROLLER_TY, slot.cz() - CONTROLLER_CZ, matcherShrineWall, ROLE_SHRINE_WALL);
        }

        // =====================================================================
        // SECTION 4: NORTH "FROST THRONE" HIGH ALTAR (cz = 13..20), REAR PIPE ALCOVE,
        //            AURORA ROSE WINDOW & SWEEPING ICE-WINGS (ty = 1..45)
        // =====================================================================
        // Dais steps ascending toward +Z (FACING = SOUTH for Half.BOTTOM climbing +Z)
        for (int cx = -3; cx <= 3; cx++) {
            putState.accept(new int[]{cx, 2, 13}, stairs(Direction.SOUTH, Half.BOTTOM));
            putBlock.accept(new int[]{cx, 2, 14}, casing);
            putState.accept(new int[]{cx, 3, 14}, stairs(Direction.SOUTH, Half.BOTTOM));
        }
        // Dais deck (ty = 2..3, |cx| <= 4, cz = 15..16)
        for (int cx = -4; cx <= 4; cx++) {
            for (int cz = 15; cz <= 16; cz++) {
                putBlock.accept(new int[]{cx, 2, cz}, casing);
                putBlock.accept(new int[]{cx, 3, cz}, (Math.abs(cx) == 4 || Math.abs(cx) == 0) ? blueIce : quartzBricks);
            }
        }
        // Flanking dais cheek steps at |cx| == 4
        for (int sx : new int[]{-4, 4}) {
            putBlock.accept(new int[]{sx, 2, 13}, blueIce);
            putBlock.accept(new int[]{sx, 2, 14}, casing);
            putBlock.accept(new int[]{sx, 3, 14}, chiseledQuartz);
            for (int ty = 4; ty <= 11; ty++) {
                putState.accept(new int[]{sx, ty, 17}, (ty == 4 || ty == 11) ? casing.defaultBlockState() : pillarY);
            }
        }
        // Solid rear pipe-service porch terrace (ty = 1..3, |cx| <= 5, cz = 17..19) + rear stairs descending +Z
        for (int cx = -5; cx <= 5; cx++) {
            for (int cz = 17; cz <= 19; cz++) {
                for (int ty = 1; ty <= 3; ty++) {
                    Block blk = (ty == 3)
                            ? (Math.abs(cx) == 0 ? prismBlock : (Math.abs(cx) >= 4 ? blueIce : quartzBricks))
                            : casing;
                    putBlock.accept(new int[]{cx, ty, cz}, blk);
                }
            }
        }
        for (int cx = -3; cx <= 3; cx++) {
            putBlock.accept(new int[]{cx, 1, 20}, casing);
            putState.accept(new int[]{cx, 2, 20}, stairs(Direction.NORTH, Half.BOTTOM));
            putState.accept(new int[]{cx, 1, 21}, stairs(Direction.NORTH, Half.BOTTOM));
            putBlock.accept(new int[]{cx, 0, 22}, casing);
            putBlock.accept(new int[]{cx, 0, 23}, (Math.abs(cx) == 3 || cx == 0) ? blueIce : casing);
        }
        for (int sx : new int[]{-1, 1}) {
            for (int ax = 4; ax <= 5; ax++) {
                for (int ty = 1; ty <= 3; ty++) {
                    putBlock.accept(new int[]{sx * ax, ty, 20}, ty == 3 ? blueIce : casing);
                }
                for (int ty = 1; ty <= 2; ty++) {
                    putBlock.accept(new int[]{sx * ax, ty, 21}, ty == 2 ? blueIce : casing);
                }
            }
        }

        // Front Controller row (ty = 4, cz = 17) — EXACT preserved slot order!
        b.set(3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);
        b.set(2, 0, 0, matcherFluidIn, ROLE_FLUID_INPUT_SLOT);
        b.set(1, 0, 0, matcherItemIn, ROLE_ITEM_INPUT_SLOT);
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(PermafrostPantheonControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        b.set(-1, 0, 0, matcherItemOut, ROLE_ITEM_OUTPUT_SLOT);
        b.set(-2, 0, 0, matcherFluidOut, ROLE_FLUID_OUTPUT_SLOT);
        b.set(-3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);

        // Exposed upper functional unit row (ty = 5, cz = 17)
        for (int cx : new int[]{-3, -2, -1, 1, 2, 3}) {
            b.set(cx, 5 - CONTROLLER_TY, 0, matcherPerfSlot, ROLE_PERF_SLOT);
        }
        putBlock.accept(new int[]{0, 5, 17}, prismBlock);

        // Solid arched lintel hood at ty = 6 above console (cz = 17..19)
        // Rear pipe alcove: (±1..±2, ty=4..5, cz=18..23) is intentionally LEFT OPEN AIR!
        for (int cx = -5; cx <= 5; cx++) {
            putBlock.accept(new int[]{cx, 6, 17}, Math.abs(cx) <= 2 ? blueIce : casing);
            putBlock.accept(new int[]{cx, 6, 18}, Math.abs(cx) <= 2 ? blueIce : casing);
            putBlock.accept(new int[]{cx, 6, 19}, casing);
        }
        // Rear buttress piers flanking the open pipe alcove (cz = 18..19; leave ±1..±2 ty=4..5 open!)
        for (int ty = 4; ty <= 5; ty++) {
            putBlock.accept(new int[]{0, ty, 18}, ty == 4 ? blueIce : prismBlock);
            for (int sx : new int[]{-1, 1}) {
                putBlock.accept(new int[]{sx * 3, ty, 18}, casing);
                putBlock.accept(new int[]{sx * 4, ty, 18}, casing);
                putBlock.accept(new int[]{sx * 5, ty, 18}, casing);
                putState.accept(new int[]{sx * 3, ty, 19}, pillarY);
                putBlock.accept(new int[]{sx * 4, ty, 19}, casing);
                putBlock.accept(new int[]{sx * 5, ty, 19}, casing);
            }
        }
        // Connect (±5, ty=1..12, cz=17) seamlessly into Panel B piers
        for (int sx : new int[]{-5, 5}) {
            for (int ty = 1; ty <= 12; ty++) {
                putBlock.accept(new int[]{sx, ty, 17}, (ty == 3 || ty == 8) ? prismBlock : (ty == 1 || ty == 6 || ty == 11 ? blueIce : casing));
            }
        }
        // Solid reredos masonry bridging ty = 7..12 seamlessly up to the circular Rose Window rim (#7 fix!)
        for (int ty = 7; ty <= 12; ty++) {
            for (int cx = -5; cx <= 5; cx++) {
                if (Math.hypot(cx, ty - 16) < 6.0) continue;
                Block backBlk = (ty == 11 || Math.abs(cx) == 5) ? blueIce : quartzBricks;
                putBlock.accept(new int[]{cx, ty, 18}, backBlk);
                if (ty <= 11) {
                    putBlock.accept(new int[]{cx, ty, 17}, backBlk);
                } else {
                    putState.accept(new int[]{cx, 12, 17}, slabBot);
                }
            }
        }

        // Giant Circular Aurora Rose Window Wall (cz = 18, centered at (0, 16, 18), R = 6.2)
        for (int ty = 7; ty <= 25; ty++) {
            for (int cx = -7; cx <= 7; cx++) {
                int dy = ty - 16;
                double d = Math.hypot(cx, dy);
                if (d > 7.4) continue;
                if (d >= 6.0) {
                    putBlock.accept(new int[]{cx, ty, 18}, ((Math.abs(cx) + Math.abs(dy)) % 2 == 0) ? blueIce : casing);
                } else if (d <= 1.2) {
                    putBlock.accept(new int[]{cx, ty, 18}, prismBlock);
                } else if (cx == 0 || dy == 0 || Math.abs(cx) == Math.abs(dy) || Math.abs(d - 3.6) < 0.45) {
                    putBlock.accept(new int[]{cx, ty, 18}, d < 3.2 ? smoothQuartz : blueIce);
                } else {
                    putBlock.accept(new int[]{cx, ty, 18}, glass);
                }
            }
        }
        // Side ties anchoring the Rose Window base down onto the Panel B buttresses at (±6, 1..20, 18..20)
        for (int sx : new int[]{-1, 1}) {
            putLine6(putBlock, sx * 7, 16, 18, sx * 6, 16, 20, casing);
            putLine6(putBlock, sx * 7, 10, 18, sx * 6, 10, 20, casing);
        }

        // Sweeping B3 Ice-Wings flanking the Aurora Rose Window (cz = 18, 6-connected feathers!)
        for (int sx : new int[]{-1, 1}) {
            // Main sweeping upper wing feather starting outside Rose Window rim (6,16) -> (13,33)
            int[][] wingPath = {
                    {6, 16}, {8, 20}, {10, 24}, {12, 29}, {13, 33}
            };
            for (int i = 0; i < wingPath.length - 1; i++) {
                putLine6(putBlock, sx * wingPath[i][0], wingPath[i][1], 18,
                        sx * wingPath[i + 1][0], wingPath[i + 1][1], 18, blueIce);
                putLine6(putBlock, sx * (wingPath[i][0] + 1), wingPath[i][1] + 1, 18,
                        sx * (wingPath[i + 1][0] + 1), wingPath[i + 1][1] + 1, 18, i % 2 == 0 ? glass : packedIce);
            }
            // Secondary middle wing feather (7,13) -> (12,24)
            putLine6(putBlock, sx * 7, 13, 18, sx * 10, 18, 18, packedIce);
            putLine6(putBlock, sx * 10, 18, 18, sx * 12, 24, 18, blueIce);
            // Lower wing accent connecting to monolith (6,20)
            putLine6(putBlock, sx * 6, 12, 18, sx * 6, 12, 20, casing);
        }

        // Central Frost Throne Spire rising cleanly up to ty = 45 (EXACT HEIGHT = 46!)
        for (int ty = 22; ty <= 45; ty++) {
            Block blk = (ty % 5 == 0) ? prismBlock : (ty >= 36 ? blueIce : (ty % 2 == 0 ? casing : smoothQuartz));
            putBlock.accept(new int[]{0, ty, 18}, blk);
            if (ty <= 34) {
                putBlock.accept(new int[]{-1, ty, 18}, ty % 3 == 0 ? blueIce : casing);
                putBlock.accept(new int[]{1, ty, 18}, ty % 3 == 0 ? blueIce : casing);
            } else if (ty <= 40) {
                putBlock.accept(new int[]{-1, ty, 18}, packedIce);
                putBlock.accept(new int[]{1, ty, 18}, packedIce);
            }
        }

        // =====================================================================
        // SECTION 5: 12 GLACIAL MONOLITH SPIRES, 8 FLYING-BUTTRESS ARCHES & OPEN SKY CROWN RING
        // =====================================================================
        int[][] monoliths = {
                {-16, -16, 37}, {16, -16, 37}, {-16, 16, 37}, {16, 16, 37},
                {-6, -20, 33}, {6, -20, 33}, {-6, 20, 33}, {6, 20, 33},
                {-20, -6, 33}, {20, -6, 33}, {-20, 6, 33}, {20, 6, 33}
        };
        for (int[] m : monoliths) {
            int mx = m[0], mz = m[1], topH = m[2];
            // Grounded octagonal-chamfered 3×3 base plinth (ty = 1..4)
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (Math.abs(mx + dx) == 17 && Math.abs(mz + dz) == 17) continue;
                    for (int ty = 1; ty <= 4; ty++) {
                        boolean center = (dx == 0 && dz == 0);
                        boolean corner = (Math.abs(dx) == 1 && Math.abs(dz) == 1);
                        if (ty >= 4 && corner) continue;
                        putBlock.accept(new int[]{mx + dx, ty, mz + dz}, center ? blueIce : casing);
                    }
                }
            }
            // Tapering faceted monolith shaft
            for (int ty = 5; ty <= topH; ty++) {
                Block shaft = (ty == topH - 2) ? prismBlock : (ty >= topH - 6 ? blueIce : (ty % 3 == 0 ? packedIce : casing));
                putBlock.accept(new int[]{mx, ty, mz}, shaft);
                if (ty <= 24) {
                    putBlock.accept(new int[]{mx + 1, ty, mz}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx - 1, ty, mz}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx, ty, mz + 1}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx, ty, mz - 1}, ty % 4 == 0 ? blueIce : smoothQuartz);
                } else if (ty <= topH - 5) {
                    // Slender chamfer buttresses
                    putBlock.accept(new int[]{mx + (mx > 0 ? -1 : 1), ty, mz}, packedIce);
                    putBlock.accept(new int[]{mx, ty, mz + (mz > 0 ? -1 : 1)}, packedIce);
                }
            }
        }

        // Open Octagonal Sky Crown Ring (7.8 <= r <= 9.2, ty = 35..36; r < 7.8 is 100% OPEN SKY!)
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 7.8 || r > 9.2) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                boolean cardinal = (ax == 0 || az == 0);
                boolean diag = (ax == az);
                putBlock.accept(new int[]{cx, 35, cz}, (cardinal || diag) ? blueIce : casing);
                if (r >= 7.8 && r <= 9.2) {
                    putBlock.accept(new int[]{cx, 36, cz}, (cardinal || diag) ? prismBlock : smoothQuartz);
                }
            }
        }

        // 8 Sweeping 6-Connected Flying-Buttress Arches (ty = 21 -> 35) + 8 Crown Pinnacles (ty = 37..40)
        for (int k = 0; k < 8; k++) {
            double ang = Math.PI * 2.0 * k / 8.0;
            double dirX = Math.cos(ang);
            double dirZ = Math.sin(ang);
            boolean isCardinal = (k % 2 == 0);
            int prevX = (int) Math.round(dirX * (isCardinal ? 19.0 : 22.6));
            int prevZ = (int) Math.round(dirZ * (isCardinal ? 19.0 : 22.6));
            int prevY = 21;

            // Anchor cardinal arches down to their supporting walls/piers (South/East/West portals or North rose frame!)
            if (isCardinal) {
                if (prevZ == 19 && prevX == 0) {
                    putLine6(putBlock, 0, 21, 18, 0, 21, 19, casing);
                } else {
                    // Connect cardinal arch springer to nearest twin monolith pair (±6, ±20) or (±20, ±6)
                    if (Math.abs(prevZ) >= Math.abs(prevX)) {
                        int az = prevZ > 0 ? 20 : -20;
                        putLine6(putBlock, -6, 21, az, 6, 21, az, casing);
                        putLine6(putBlock, 0, 21, az, prevX, 21, prevZ, casing);
                    } else {
                        int ax = prevX > 0 ? 20 : -20;
                        putLine6(putBlock, ax, 21, -6, ax, 21, 6, casing);
                        putLine6(putBlock, ax, 21, 0, prevX, 21, prevZ, casing);
                    }
                }
            }

            int steps = 12;
            for (int s = 1; s <= steps; s++) {
                double t = s / (double) steps;
                double r = (isCardinal ? 19.0 : 22.6) * (1.0 - t) + 8.5 * t;
                int y = (int) Math.round(21.0 + 14.0 * Math.sin(t * Math.PI * 0.5));
                int nx = (int) Math.round(dirX * r);
                int nz = (int) Math.round(dirZ * r);
                putLine6(putBlock, prevX, prevY, prevZ, nx, y, nz, s % 3 == 0 ? blueIce : casing);
                // 2-block-tall iridescent aurora glass web tucked cleanly under the arch spine
                if (t > 0.10 && t < 0.90) {
                    putBlock.accept(new int[]{nx, y - 1, nz}, glass);
                    if (t > 0.20 && t < 0.80) {
                        putBlock.accept(new int[]{nx, y - 2, nz}, glass);
                    }
                }
                prevX = nx;
                prevZ = nz;
                prevY = y;
            }
            // Ensure crisp junction directly onto sky crown ring + crown pinnacle (ty = 37..40)
            putLine6(putBlock, prevX, prevY, prevZ, (int) Math.round(dirX * 8.5), 35, (int) Math.round(dirZ * 8.5), casing);
            int px = (int) Math.round(dirX * 8.5);
            int pz = (int) Math.round(dirZ * 8.5);
            putBlock.accept(new int[]{px, 36, pz}, prismBlock);
            for (int ty = 37; ty <= 40; ty++) {
                putBlock.accept(new int[]{px, ty, pz}, ty == 40 ? prismBlock : blueIce);
            }
        }

        // Post-pass: guarantee solid casing foundation at ty = 0 under every ty = 1 block (Bottom holes: 0)
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (b.has(cx, 1 - CONTROLLER_TY, cz - CONTROLLER_CZ)
                        && !b.has(cx, -CONTROLLER_TY, cz - CONTROLLER_CZ)) {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // =====================================================================
        // SECTION 6: RESERVED VFX AIR ZONE (ALWAYS CHECKED, REGARDLESS OF TOGGLE)
        // =====================================================================
        for (int ty = 2; ty <= 12; ty++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (Math.hypot(dx, dz) <= 3.5) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = dz - CONTROLLER_CZ;
                        if (!b.has(dx, ly, lz)) {
                            b.set(dx, ly, lz, matcherVfxAir, ROLE_VFX_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 13; ty <= 34; ty++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.hypot(dx, dz) <= 2.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = dz - CONTROLLER_CZ;
                        if (!b.has(dx, ly, lz)) {
                            b.set(dx, ly, lz, matcherVfxAir, ROLE_VFX_AIR);
                        }
                    }
                }
            }
        }

        return b.build();
    }

    /**
     * Preserved initial 47×46×47 (v1) blueprint used strictly by Dreamwand one-click dismantle.
     */
    private static MultiblockBlueprint buildLegacyV2Initial47Blueprint() {
        Block casing = ModBlocks.PERMAFROST_PANTHEON_CASING.get();
        Block glass = ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get();
        Block controller = ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get();
        Block blankUnit = ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.PERMAFROST_PANTHEON_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.PERMAFROST_PANTHEON_ANCHOR_UNIT.get();

        Block blueIce = Blocks.BLUE_ICE;
        Block packedIce = Blocks.PACKED_ICE;
        Block smoothQuartz = Blocks.SMOOTH_QUARTZ;
        Block quartzBricks = Blocks.QUARTZ_BRICKS;
        Block chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK;
        Block calcite = Blocks.CALCITE;
        Block prismBlock = ModBlocks.GLACIAL_PRISM_BLOCK.get();
        Block prismWall = ModBlocks.GLACIAL_PRISM_WALL.get();

        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState slabBot = slab(SlabType.BOTTOM);

        // 1. Interior 288 shrine slots (4 quadrants × 2 orthogonal 6×3 panels × 2 floors = 288)
        Set<Block> shrineAllowed = Set.of(
                blankUnit,
                ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_MODULE_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_CATALYST_UNIT.get()
        );
        MultiblockBlueprint.BlockMatcher matcherShrineWall = MultiblockBlueprint.BlockMatcher.anyOf(
                shrineAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.shrine_wall")
        );

        // 2. Front row 4 I/O slots: corresponding I/O unit, Blank Unit, OR Permafrost Pantheon Casing
        MultiblockBlueprint.BlockMatcher matcherFluidIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_input")
        );
        MultiblockBlueprint.BlockMatcher matcherItemIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_input")
        );
        MultiblockBlueprint.BlockMatcher matcherItemOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_output")
        );
        MultiblockBlueprint.BlockMatcher matcherFluidOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_output")
        );

        // 3. 6 interchangeable core functional slots
        Set<Block> perfAllowed = new LinkedHashSet<>();
        perfAllowed.add(blankUnit);
        perfAllowed.add(casing);
        perfAllowed.add(linkUnit);
        perfAllowed.add(anchorUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isCoreFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    perfAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                perfAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.perf_slot")
        );
        Set<Block> addonPerfAllowed = new LinkedHashSet<>();
        addonPerfAllowed.add(casing);
        addonPerfAllowed.add(blankUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isAddonFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    addonPerfAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherAddonPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                addonPerfAllowed,
                casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.addon_perf_slot")
        );

        MultiblockBlueprint.BlockMatcher matcherVfxAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.multiblock.expected.vfx_air")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("permafrost_pantheon");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // =====================================================================
        // SECTION 1: SOLID 47×47 GROUND FOUNDATION (ty = 0, ZERO exposed inner tiles!)
        // =====================================================================
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inPantheonGround(cx, cz)) continue;
                double r = Math.hypot(cx, cz);
                boolean exposedEdge = r >= 20.6
                        || !inPantheonGround(cx + 1, cz)
                        || !inPantheonGround(cx - 1, cz)
                        || !inPantheonGround(cx, cz + 1)
                        || !inPantheonGround(cx, cz - 1);
                if (r <= 1.6) {
                    putBlock.accept(new int[]{cx, 0, cz}, prismBlock);
                } else if (r <= 3.7) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((cx + cz) & 1) == 0 ? blueIce : packedIce);
                } else if (exposedEdge) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((Math.abs(cx) + Math.abs(cz)) % 4 == 0) ? blueIce : casing);
                } else {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // =====================================================================
        // SECTION 2: C2 SNOWFLAKE MIRROR-ICE PLAZA FLOOR (ty = 1, 0 glass!) & B3 SUNKEN PIT (r <= 3.6)
        // =====================================================================
        for (int cx = -22; cx <= 22; cx++) {
            for (int cz = -22; cz <= 22; cz++) {
                double r = Math.hypot(cx, cz);
                if (r > 21.8 && Math.abs(cx) > 4 && Math.abs(cz) > 4) continue;
                if (r <= 3.6) continue; // Sunken abyssal cryo-forge pit!
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (r <= 4.6) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 0 || az == 0 || ax == az) ? blueIce : casing);
                    putState.accept(new int[]{cx, 2, cz}, slabBot);
                } else if (ax == 0 || az == 0 || ax == az) {
                    // 8-pointed snowflake crystalline rays
                    boolean node = (ax % 4 == 0 && az % 4 == 0) && r <= 17.0;
                    putBlock.accept(new int[]{cx, 1, cz}, node ? prismBlock : (r <= 14.0 ? blueIce : chiseledQuartz));
                } else if (Math.abs(r - 8.2) < 0.55 || Math.abs(r - 12.2) < 0.55) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 4 || az == 4) ? prismBlock : blueIce);
                } else if (r > 20.5) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                } else {
                    int tx = Math.floorDiv(cx + 1, 2);
                    int tz = Math.floorDiv(cz + 1, 2);
                    putBlock.accept(new int[]{cx, 1, cz}, ((tx + tz) & 1) == 0 ? smoothQuartz : (Math.abs(tx - tz) % 2 == 0 ? packedIce : calcite));
                }
            }
        }

        // Ground-flush 2-step portal stairs at South (cz=-23), West (cx=-23), East (cx=+23)
        for (Direction dir : new Direction[]{Direction.NORTH, Direction.WEST, Direction.EAST}) {
            // Note: Direction.NORTH has stepZ=-1 (South portal at cz=-23 in template space)
            int dx = dir.getStepX();
            int dz = dir.getStepZ();
            int px = -dz;
            int pz = dx;
            Direction inwardFacing = dir.getOpposite();
            for (int step = 0; step < 2; step++) {
                int dist = 23 - step;
                for (int w = -3; w <= 3; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    for (int ty = 0; ty < step; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, casing);
                    }
                    putState.accept(new int[]{x, step, z}, stairs(inwardFacing, Half.BOTTOM));
                }
                // Flanking low cheek walls at |w| == 4 (1 block above step)
                int wallTop = step + 1;
                for (int s : new int[]{-4, 4}) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= wallTop; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, ty == wallTop ? blueIce : casing);
                    }
                }
            }
            // Threshold landing flush behind stairs (dist = 21, |w| <= 3)
            for (int w = -3; w <= 3; w++) {
                int x = dx * 21 + px * w;
                int z = dz * 21 + pz * w;
                putBlock.accept(new int[]{x, 0, z}, casing);
                putBlock.accept(new int[]{x, 1, z}, w == 0 ? prismBlock : (Math.abs(w) == 3 ? blueIce : smoothQuartz));
            }
            // Portal arch columns flanking the 7-wide avenue (|w| == 4, dist = 19..21)
            for (int s : new int[]{-4, 4}) {
                int x = dx * 20 + px * s;
                int z = dz * 20 + pz * s;
                for (int ty = 0; ty <= 11; ty++) {
                    putState.accept(new int[]{x, ty, z}, (ty <= 2 || ty >= 10) ? casing.defaultBlockState() : pillarY);
                }
                putBlock.accept(new int[]{x, 12, z}, blueIce);
            }
        }

        // =====================================================================
        // SECTION 3: FOUR-QUADRANT 2-STORY CLOISTER GALLERIES (4 × 72 = 288 SHRINE SLOTS)
        //            + 4 SMOOTH QUADRANT STAIRCASES (ty = 1 -> 6)
        //            + SEALED OUTER CURTAIN WALL (ZERO grass/void leaks!)
        // =====================================================================
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                // 3a. Solid backing walls & piers framing Panel A (|cx|=16) and Panel B (|cz|=16)
                for (int ty = 1; ty <= 11; ty++) {
                    // Panel A backing wall (cx = sx*17, cz = sz*(5..12))
                    for (int dz = 5; dz <= 12; dz++) {
                        boolean pier = (dz == 5 || dz == 12);
                        Block blk = (ty == 1 || ty == 6 || ty == 11) ? casing
                                : (pier ? ((ty == 3 || ty == 8) ? prismBlock : blueIce) : quartzBricks);
                        putBlock.accept(new int[]{sx * 17, ty, sz * dz}, blk);
                    }
                    // Panel B backing wall (cz = sz*17, cx = sx*(5..12))
                    for (int dx = 5; dx <= 12; dx++) {
                        boolean pier = (dx == 5 || dx == 12);
                        Block blk = (ty == 1 || ty == 6 || ty == 11) ? casing
                                : (pier ? ((ty == 3 || ty == 8) ? prismBlock : blueIce) : quartzBricks);
                        putBlock.accept(new int[]{sx * dx, ty, sz * 17}, blk);
                    }
                    // Panel A side piers & horizontal bands (cx = sx*16, cz = sz*(5..12))
                    for (int dz = 5; dz <= 12; dz++) {
                        boolean pier = (dz == 5 || dz == 12);
                        boolean band = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                        if (pier || band) {
                            Block blk = (pier && (ty == 3 || ty == 8)) ? prismBlock
                                    : (band && (ty == 5 || ty == 10) ? blueIce : casing);
                            putBlock.accept(new int[]{sx * 16, ty, sz * dz}, blk);
                        }
                    }
                    // Panel B side piers & horizontal bands (cz = sz*16, cx = sx*(5..12))
                    for (int dx = 5; dx <= 12; dx++) {
                        boolean pier = (dx == 5 || dx == 12);
                        boolean band = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11);
                        if (pier || band) {
                            Block blk = (pier && (ty == 3 || ty == 8)) ? prismBlock
                                    : (band && (ty == 5 || ty == 10) ? blueIce : casing);
                            putBlock.accept(new int[]{sx * dx, ty, sz * 16}, blk);
                        }
                    }
                    // Solid quadrant corner cloister mass (|cx| ∈ 13..17, |cz| ∈ 13..17 outer rim)
                    putBlock.accept(new int[]{sx * 16, ty, sz * 16}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                    for (int dc = 13; dc <= 15; dc++) {
                        putBlock.accept(new int[]{sx * dc, ty, sz * 17}, (ty == 1 || ty == 6 || ty == 11) ? casing : quartzBricks);
                        putBlock.accept(new int[]{sx * 17, ty, sz * dc}, (ty == 1 || ty == 6 || ty == 11) ? casing : quartzBricks);
                        if (dc == 13 || dc == 15) {
                            putBlock.accept(new int[]{sx * 16, ty, sz * dc}, (ty == 1 || ty == 6 || ty == 11) ? casing : smoothQuartz);
                            putBlock.accept(new int[]{sx * dc, ty, sz * 16}, (ty == 1 || ty == 6 || ty == 11) ? casing : smoothQuartz);
                        } else {
                            // Iridescent stained-glass corner lancet window
                            Block wBlk = (ty == 1 || ty == 5 || ty == 6 || ty == 10 || ty == 11) ? casing : glass;
                            putBlock.accept(new int[]{sx * 16, ty, sz * dc}, wBlk);
                            putBlock.accept(new int[]{sx * dc, ty, sz * 16}, wBlk);
                        }
                    }
                    putBlock.accept(new int[]{sx * 16, ty, sz * 17}, casing);
                    putBlock.accept(new int[]{sx * 17, ty, sz * 16}, casing);
                    putBlock.accept(new int[]{sx * 17, ty, sz * 17}, casing);
                }

                // 3b. Curved outer sealed curtain wall in quadrant (17.2 <= r <= 20.6, ty = 1..11) + cornice ty = 12
                for (int dx = 5; dx <= 21; dx++) {
                    for (int dz = 5; dz <= 21; dz++) {
                        double r = Math.hypot(dx, dz);
                        if (r < 17.2 || r > 20.6) continue;
                        int cx = sx * dx;
                        int cz = sz * dz;
                        if (b.has(cx, 2 - CONTROLLER_TY, cz - CONTROLLER_CZ)) continue;
                        // Keep outer side of rear pipe alcove (cz >= 18, |cx| <= 4) clear!
                        if (sz > 0 && cz >= 18 && dx <= 4) continue;
                        if (r >= 19.6) {
                            for (int ty = 1; ty <= 11; ty++) {
                                putBlock.accept(new int[]{cx, ty, cz}, (ty == 1 || ty == 6 || ty == 11) ? blueIce : casing);
                            }
                            putState.accept(new int[]{cx, 12, cz}, slabBot);
                        } else {
                            // Solid roof/walkway deck behind shrine backing wall so zero dark voids exist
                            putBlock.accept(new int[]{cx, 1, cz}, casing);
                            putBlock.accept(new int[]{cx, 11, cz}, casing);
                            putState.accept(new int[]{cx, 12, cz}, slabBot);
                        }
                    }
                }
                // Cap the top of shrine backing walls & panel rims at ty = 12
                for (int d = 5; d <= 16; d++) {
                    putState.accept(new int[]{sx * 16, 12, sz * d}, slabBot);
                    putState.accept(new int[]{sx * 17, 12, sz * d}, slabBot);
                    putState.accept(new int[]{sx * d, 12, sz * 16}, slabBot);
                    putState.accept(new int[]{sx * d, 12, sz * 17}, slabBot);
                }

                // 3c. 2F Mezzanine Balcony (ty = 6, 3-wide clear walkway in front of both panels!)
                for (int ax = 13; ax <= 15; ax++) {
                    for (int az = 4; az <= 15; az++) {
                        Block fBlk = (ax == 13 && (az == 6 || az == 12)) ? blueIce
                                : (ax == 14 && (az == 8 || az == 10)) ? prismBlock
                                : (((ax + az) & 1) == 0 ? smoothQuartz : quartzBricks);
                        putBlock.accept(new int[]{sx * ax, 6, sz * az}, fBlk);
                    }
                }
                for (int ax = 6; ax <= 12; ax++) {
                    for (int az = 13; az <= 15; az++) {
                        Block fBlk = (az == 13 && (ax == 6 || ax == 12)) ? blueIce
                                : (az == 14 && (ax == 8 || ax == 10)) ? prismBlock
                                : (((ax + az) & 1) == 0 ? smoothQuartz : quartzBricks);
                        putBlock.accept(new int[]{sx * ax, 6, sz * az}, fBlk);
                    }
                }
                // Mezzanine support columns (ty = 2..5)
                for (int[] col : new int[][]{{13, 6}, {13, 12}, {12, 13}, {6, 13}}) {
                    for (int ty = 2; ty <= 5; ty++) {
                        putState.accept(new int[]{sx * col[0], ty, sz * col[1]}, (ty == 2 || ty == 5) ? casing.defaultBlockState() : pillarY);
                    }
                }
                // Connected Glacial Prism Wall balustrades along inner edge of 2F balcony (ty = 7)
                // Panel A edge: |cx| = 13, |cz| = 6..13 (|cz| = 4..5 left open for stair landing!)
                for (int dz = 6; dz <= 13; dz++) {
                    boolean isPost = (dz == 6 || dz == 13);
                    if (isPost) {
                        putBlock.accept(new int[]{sx * 13, 7, sz * dz}, chiseledQuartz);
                    } else {
                        boolean cn = (dz - sz) >= 6 && (dz - sz) <= 13;
                        boolean cs = (dz + sz) >= 6 && (dz + sz) <= 13;
                        putState.accept(new int[]{sx * 13, 7, sz * dz}, connectedWall(prismWall, cn || sz < 0, cs || sz > 0, false, false));
                    }
                }
                // Panel B edge: |cz| = 13, |cx| = 6..12
                for (int dx = 6; dx <= 12; dx++) {
                    if (dx == 6) {
                        putBlock.accept(new int[]{sx * 6, 7, sz * 13}, chiseledQuartz);
                    } else {
                        putState.accept(new int[]{sx * dx, 7, sz * 13}, connectedWall(prismWall, false, false, true, true));
                    }
                }
                // Safety end-return rail on Panel B edge toward Panel B pier (|cx| = 6, |cz| = 14..15)
                for (int dz = 14; dz <= 15; dz++) {
                    putState.accept(new int[]{sx * 6, 7, sz * dz}, connectedWall(prismWall, true, true, false, false));
                }

                // 3d. Straight 2-wide Quadrant Staircase (|cz| = 4..5, |cx| = 8..12, ty = 2..6 -> lands on ty = 6 balcony!)
                Direction climbFacing = sx > 0 ? Direction.EAST : Direction.WEST;
                Direction backFacing = climbFacing.getOpposite();
                for (int step = 0; step < 5; step++) {
                    int ax = 8 + step;
                    int sy = 2 + step;
                    for (int dz = 4; dz <= 5; dz++) {
                        putState.accept(new int[]{sx * ax, sy, sz * dz}, stairs(climbFacing, Half.BOTTOM));
                        if (step > 0) {
                            putState.accept(new int[]{sx * ax, sy - 1, sz * dz}, stairs(backFacing, Half.TOP));
                        }
                    }
                    // Flanking low stepped cheek walls + prism-wall guardrail at |cz| = 3 & |cz| = 6
                    for (int dz : new int[]{3, 6}) {
                        for (int ty = 1; ty <= sy; ty++) {
                            putBlock.accept(new int[]{sx * ax, ty, sz * dz}, ty == sy ? blueIce : casing);
                        }
                        if (step == 4) {
                            putBlock.accept(new int[]{sx * ax, sy + 1, sz * dz}, chiseledQuartz);
                        } else {
                            putState.accept(new int[]{sx * ax, sy + 1, sz * dz}, connectedWall(prismWall, false, false, true, true));
                        }
                    }
                }
                // Connect stair top cheek post at |cx| = 13, |cz| = 3 cleanly
                putBlock.accept(new int[]{sx * 13, 6, sz * 3}, casing);
                putBlock.accept(new int[]{sx * 13, 7, sz * 3}, chiseledQuartz);
                for (int ty = 2; ty <= 5; ty++) {
                    putState.accept(new int[]{sx * 13, ty, sz * 3}, pillarY);
                }
            }
        }

        // 3e. Register ALL 288 Shrine Unit Slots via canonical getShrineSlots()
        for (ShrineSlotInfo slot : getShrineSlots()) {
            b.set(slot.cx(), slot.ty() - CONTROLLER_TY, slot.cz() - CONTROLLER_CZ, matcherShrineWall, ROLE_SHRINE_WALL);
        }

        // =====================================================================
        // SECTION 4: NORTH "FROST THRONE" HIGH ALTAR (cz = 13..20), REAR PIPE ALCOVE,
        //            AURORA ROSE WINDOW & SWEEPING ICE-WINGS (ty = 1..45)
        // =====================================================================
        // Dais steps ascending toward +Z (FACING = SOUTH for Half.BOTTOM climbing +Z)
        for (int cx = -3; cx <= 3; cx++) {
            putState.accept(new int[]{cx, 2, 13}, stairs(Direction.SOUTH, Half.BOTTOM));
            putBlock.accept(new int[]{cx, 2, 14}, casing);
            putState.accept(new int[]{cx, 3, 14}, stairs(Direction.SOUTH, Half.BOTTOM));
        }
        // Dais deck (ty = 2..3, |cx| <= 4, cz = 15..16)
        for (int cx = -4; cx <= 4; cx++) {
            for (int cz = 15; cz <= 16; cz++) {
                putBlock.accept(new int[]{cx, 2, cz}, casing);
                putBlock.accept(new int[]{cx, 3, cz}, (Math.abs(cx) == 4 || Math.abs(cx) == 0) ? blueIce : quartzBricks);
            }
        }
        // Flanking dais cheek steps at |cx| == 4
        for (int sx : new int[]{-4, 4}) {
            putBlock.accept(new int[]{sx, 2, 13}, blueIce);
            putBlock.accept(new int[]{sx, 2, 14}, casing);
            putBlock.accept(new int[]{sx, 3, 14}, chiseledQuartz);
            for (int ty = 4; ty <= 11; ty++) {
                putState.accept(new int[]{sx, ty, 17}, (ty == 4 || ty == 11) ? casing.defaultBlockState() : pillarY);
            }
        }
        // Solid foundation under console (ty = 1..3, |cx| <= 4, cz = 17..19)
        for (int cx = -4; cx <= 4; cx++) {
            for (int cz = 17; cz <= 19; cz++) {
                for (int ty = 1; ty <= 3; ty++) {
                    putBlock.accept(new int[]{cx, ty, cz}, (ty == 3 && Math.abs(cx) == 0) ? prismBlock : casing);
                }
            }
        }

        // Front Controller row (ty = 4, cz = 17) — EXACT preserved slot order!
        b.set(3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);
        b.set(2, 0, 0, matcherFluidIn, ROLE_FLUID_INPUT_SLOT);
        b.set(1, 0, 0, matcherItemIn, ROLE_ITEM_INPUT_SLOT);
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(PermafrostPantheonControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        b.set(-1, 0, 0, matcherItemOut, ROLE_ITEM_OUTPUT_SLOT);
        b.set(-2, 0, 0, matcherFluidOut, ROLE_FLUID_OUTPUT_SLOT);
        b.set(-3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);

        // Exposed upper functional unit row (ty = 5, cz = 17)
        for (int cx : new int[]{-3, -2, -1, 1, 2, 3}) {
            b.set(cx, 5 - CONTROLLER_TY, 0, matcherPerfSlot, ROLE_PERF_SLOT);
        }
        putBlock.accept(new int[]{0, 5, 17}, prismBlock);

        // Solid frame directly at ty = 6 above console (bridging into Rose Window wall)
        // Rear pipe alcove: (±1..±2, ty=4..5, cz=18..23) is intentionally LEFT OPEN AIR!
        for (int cx = -5; cx <= 5; cx++) {
            putBlock.accept(new int[]{cx, 6, 17}, Math.abs(cx) <= 2 ? blueIce : casing);
            putBlock.accept(new int[]{cx, 6, 18}, casing);
        }
        // Rear buttress piers flanking the open pipe alcove (leave ±1..±2 ty=4..5 open!)
        for (int ty = 4; ty <= 5; ty++) {
            putBlock.accept(new int[]{0, ty, 18}, ty == 4 ? blueIce : prismBlock);
            putBlock.accept(new int[]{-3, ty, 18}, casing);
            putBlock.accept(new int[]{3, ty, 18}, casing);
            putBlock.accept(new int[]{-4, ty, 18}, casing);
            putBlock.accept(new int[]{4, ty, 18}, casing);
        }
        // Connect (±5, ty=1..12, cz=17) seamlessly into Panel B piers
        for (int sx : new int[]{-5, 5}) {
            for (int ty = 1; ty <= 12; ty++) {
                putBlock.accept(new int[]{sx, ty, 17}, (ty == 3 || ty == 8) ? prismBlock : (ty == 1 || ty == 6 || ty == 11 ? blueIce : casing));
            }
        }

        // Giant Circular Aurora Rose Window Wall (cz = 18, centered at (0, 16, 18), R = 6.2)
        for (int ty = 7; ty <= 25; ty++) {
            for (int cx = -7; cx <= 7; cx++) {
                int dy = ty - 16;
                double d = Math.hypot(cx, dy);
                if (d > 7.4) continue;
                if (d >= 6.0) {
                    putBlock.accept(new int[]{cx, ty, 18}, ((Math.abs(cx) + Math.abs(dy)) % 2 == 0) ? blueIce : casing);
                } else if (d <= 1.2) {
                    putBlock.accept(new int[]{cx, ty, 18}, prismBlock);
                } else if (cx == 0 || dy == 0 || Math.abs(cx) == Math.abs(dy) || Math.abs(d - 3.6) < 0.45) {
                    putBlock.accept(new int[]{cx, ty, 18}, d < 3.2 ? smoothQuartz : blueIce);
                } else {
                    putBlock.accept(new int[]{cx, ty, 18}, glass);
                }
            }
        }
        // Side ties anchoring the Rose Window base down onto the Panel B buttresses at (±6, 1..20, 18..20)
        for (int sx : new int[]{-1, 1}) {
            putLine6(putBlock, sx * 7, 16, 18, sx * 6, 16, 20, casing);
            putLine6(putBlock, sx * 7, 10, 18, sx * 6, 10, 20, casing);
        }

        // Sweeping B3 Ice-Wings flanking the Aurora Rose Window (cz = 18, 6-connected feathers!)
        for (int sx : new int[]{-1, 1}) {
            // Main sweeping upper wing feather (4,14) -> (13,33)
            int[][] wingPath = {
                    {4, 15}, {6, 17}, {8, 20}, {10, 24}, {12, 29}, {13, 33}
            };
            for (int i = 0; i < wingPath.length - 1; i++) {
                putLine6(putBlock, sx * wingPath[i][0], wingPath[i][1], 18,
                        sx * wingPath[i + 1][0], wingPath[i + 1][1], 18, blueIce);
                putLine6(putBlock, sx * (wingPath[i][0] - 1), wingPath[i][1] + 1, 18,
                        sx * (wingPath[i + 1][0] - 1), wingPath[i + 1][1] + 1, 18, i % 2 == 0 ? glass : packedIce);
            }
            // Secondary middle wing feather (6,13) -> (12,24)
            putLine6(putBlock, sx * 6, 13, 18, sx * 10, 18, 18, packedIce);
            putLine6(putBlock, sx * 10, 18, 18, sx * 12, 24, 18, blueIce);
            // Lower wing accent connecting to monolith (6,20)
            putLine6(putBlock, sx * 6, 12, 18, sx * 6, 12, 20, casing);
        }

        // Central Frost Throne Spire rising cleanly up to ty = 45 (EXACT HEIGHT = 46!)
        for (int ty = 22; ty <= 45; ty++) {
            Block blk = (ty % 5 == 0) ? prismBlock : (ty >= 36 ? blueIce : (ty % 2 == 0 ? casing : smoothQuartz));
            putBlock.accept(new int[]{0, ty, 18}, blk);
            if (ty <= 34) {
                putBlock.accept(new int[]{-1, ty, 18}, ty % 3 == 0 ? blueIce : casing);
                putBlock.accept(new int[]{1, ty, 18}, ty % 3 == 0 ? blueIce : casing);
            } else if (ty <= 40) {
                putBlock.accept(new int[]{-1, ty, 18}, packedIce);
                putBlock.accept(new int[]{1, ty, 18}, packedIce);
            }
        }

        // =====================================================================
        // SECTION 5: 12 GLACIAL MONOLITH SPIRES, 8 FLYING-BUTTRESS ARCHES & OPEN SKY CROWN RING
        // =====================================================================
        int[][] monoliths = {
                {-15, -15, 37}, {15, -15, 37}, {-15, 15, 37}, {15, 15, 37},
                {-6, -20, 33}, {6, -20, 33}, {-6, 20, 33}, {6, 20, 33},
                {-20, -6, 33}, {20, -6, 33}, {-20, 6, 33}, {20, 6, 33}
        };
        for (int[] m : monoliths) {
            int mx = m[0], mz = m[1], topH = m[2];
            // Grounded 3×3 base plinth (ty = 1..5)
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (int ty = 1; ty <= 4; ty++) {
                        boolean center = (dx == 0 && dz == 0);
                        boolean corner = (Math.abs(dx) == 1 && Math.abs(dz) == 1);
                        if (ty >= 4 && corner) continue;
                        putBlock.accept(new int[]{mx + dx, ty, mz + dz}, center ? blueIce : casing);
                    }
                }
            }
            // Tapering faceted monolith shaft
            for (int ty = 5; ty <= topH; ty++) {
                Block shaft = (ty == topH - 2) ? prismBlock : (ty >= topH - 6 ? blueIce : (ty % 3 == 0 ? packedIce : casing));
                putBlock.accept(new int[]{mx, ty, mz}, shaft);
                if (ty <= 24) {
                    putBlock.accept(new int[]{mx + 1, ty, mz}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx - 1, ty, mz}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx, ty, mz + 1}, ty % 4 == 0 ? blueIce : smoothQuartz);
                    putBlock.accept(new int[]{mx, ty, mz - 1}, ty % 4 == 0 ? blueIce : smoothQuartz);
                } else if (ty <= topH - 5) {
                    // Slender chamfer buttresses
                    putBlock.accept(new int[]{mx + (mx > 0 ? -1 : 1), ty, mz}, packedIce);
                    putBlock.accept(new int[]{mx, ty, mz + (mz > 0 ? -1 : 1)}, packedIce);
                }
            }
        }

        // Open Octagonal Sky Crown Ring (7.8 <= r <= 9.2, ty = 35..36; r < 7.8 is 100% OPEN SKY!)
        for (int cx = -10; cx <= 10; cx++) {
            for (int cz = -10; cz <= 10; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 7.8 || r > 9.2) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                boolean cardinal = (ax == 0 || az == 0);
                boolean diag = (ax == az);
                putBlock.accept(new int[]{cx, 35, cz}, (cardinal || diag) ? blueIce : casing);
                if (r >= 8.1 && r <= 8.9) {
                    putBlock.accept(new int[]{cx, 36, cz}, (cardinal || diag) ? prismBlock : smoothQuartz);
                }
            }
        }

        // 8 Sweeping 6-Connected Flying-Buttress Arches (ty = 21 -> 35) + 8 Crown Pinnacles (ty = 37..40)
        for (int k = 0; k < 8; k++) {
            double ang = Math.PI * 2.0 * k / 8.0;
            double dirX = Math.cos(ang);
            double dirZ = Math.sin(ang);
            boolean isCardinal = (k % 2 == 0);
            int prevX = (int) Math.round(dirX * (isCardinal ? 19.0 : 21.2));
            int prevZ = (int) Math.round(dirZ * (isCardinal ? 19.0 : 21.2));
            int prevY = 21;

            // Anchor cardinal arches down to their supporting walls/piers (South/East/West portals or North rose frame!)
            if (isCardinal) {
                if (prevZ == 19 && prevX == 0) {
                    putLine6(putBlock, 0, 21, 18, 0, 21, 19, casing);
                } else {
                    // Connect cardinal arch springer to nearest twin monolith pair (±6, ±20) or (±20, ±6)
                    if (Math.abs(prevZ) >= Math.abs(prevX)) {
                        int az = prevZ > 0 ? 20 : -20;
                        putLine6(putBlock, -6, 21, az, 6, 21, az, casing);
                        putLine6(putBlock, 0, 21, az, prevX, 21, prevZ, casing);
                    } else {
                        int ax = prevX > 0 ? 20 : -20;
                        putLine6(putBlock, ax, 21, -6, ax, 21, 6, casing);
                        putLine6(putBlock, ax, 21, 0, prevX, 21, prevZ, casing);
                    }
                }
            }

            int steps = 12;
            for (int s = 1; s <= steps; s++) {
                double t = s / (double) steps;
                double r = (isCardinal ? 19.0 : 21.0) * (1.0 - t) + 8.5 * t;
                int y = (int) Math.round(21.0 + 14.0 * Math.sin(t * Math.PI * 0.5));
                int nx = (int) Math.round(dirX * r);
                int nz = (int) Math.round(dirZ * r);
                putLine6(putBlock, prevX, prevY, prevZ, nx, y, nz, s % 3 == 0 ? blueIce : casing);
                // 2-block-tall iridescent aurora glass web tucked cleanly under the arch spine
                if (t > 0.10 && t < 0.90) {
                    putBlock.accept(new int[]{nx, y - 1, nz}, glass);
                    if (t > 0.20 && t < 0.80) {
                        putBlock.accept(new int[]{nx, y - 2, nz}, glass);
                    }
                }
                prevX = nx;
                prevZ = nz;
                prevY = y;
            }
            // Ensure crisp junction directly onto sky crown ring + crown pinnacle (ty = 37..40)
            putLine6(putBlock, prevX, prevY, prevZ, (int) Math.round(dirX * 8.5), 35, (int) Math.round(dirZ * 8.5), casing);
            int px = (int) Math.round(dirX * 8.5);
            int pz = (int) Math.round(dirZ * 8.5);
            for (int ty = 37; ty <= 40; ty++) {
                putBlock.accept(new int[]{px, ty, pz}, ty == 40 ? prismBlock : blueIce);
            }
        }

        // =====================================================================
        // SECTION 6: RESERVED VFX AIR ZONE (ALWAYS CHECKED, REGARDLESS OF TOGGLE)
        // =====================================================================
        for (int ty = 2; ty <= 12; ty++) {
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    if (Math.hypot(dx, dz) <= 3.5) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = dz - CONTROLLER_CZ;
                        if (!b.has(dx, ly, lz)) {
                            b.set(dx, ly, lz, matcherVfxAir, ROLE_VFX_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 13; ty <= 34; ty++) {
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.hypot(dx, dz) <= 2.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = dz - CONTROLLER_CZ;
                        if (!b.has(dx, ly, lz)) {
                            b.set(dx, ly, lz, matcherVfxAir, ROLE_VFX_AIR);
                        }
                    }
                }
            }
        }

        return b.build();
    }

    /**
     * Exact pre-rework 43×35×47 Permafrost Pantheon blueprint preserved strictly for Dreamwand one-click dismantle.
     */
    private static MultiblockBlueprint buildLegacyV1Blueprint() {
        Block casing = ModBlocks.PERMAFROST_PANTHEON_CASING.get();
        Block glass = ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get();
        Block controller = ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get();
        Block blankUnit = ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get();
        Block linkUnit = ModBlocks.PERMAFROST_PANTHEON_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.PERMAFROST_PANTHEON_ANCHOR_UNIT.get();
        Block blueIce = Blocks.BLUE_ICE;
        Block packedIce = Blocks.PACKED_ICE;
        Block smoothQuartz = Blocks.SMOOTH_QUARTZ;
        Block quartzBricks = Blocks.QUARTZ_BRICKS;
        Block chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK;
        Block calcite = Blocks.CALCITE;
        Block snow = Blocks.SNOW_BLOCK;
        Block seaLantern = ModBlocks.GLACIAL_PRISM_BLOCK.get();
        Block glacialPrismWall = ModBlocks.GLACIAL_PRISM_WALL.get();
        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState pillarX = pillar(Direction.Axis.X);
        BlockState pillarZ = pillar(Direction.Axis.Z);
        BlockState slabBot = slab(SlabType.BOTTOM);

        Set<Block> shrineAllowed = Set.of(
                blankUnit,
                ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_MODULE_UNIT.get(),
                ModBlocks.PERMAFROST_PANTHEON_CATALYST_UNIT.get()
        );
        MultiblockBlueprint.BlockMatcher matcherShrineWall = MultiblockBlueprint.BlockMatcher.anyOf(
                shrineAllowed, blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.shrine_wall"));
        MultiblockBlueprint.BlockMatcher matcherFluidIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_input"));
        MultiblockBlueprint.BlockMatcher matcherItemIn = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_input"));
        MultiblockBlueprint.BlockMatcher matcherItemOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.item_output"));
        MultiblockBlueprint.BlockMatcher matcherFluidOut = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get(), blankUnit, casing),
                () -> ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get().defaultBlockState(),
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.fluid_output"));
        Set<Block> perfAllowed = new LinkedHashSet<>();
        perfAllowed.add(blankUnit);
        perfAllowed.add(casing);
        perfAllowed.add(linkUnit);
        perfAllowed.add(anchorUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isCoreFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) perfAllowed.add(blk);
            }
        }
        MultiblockBlueprint.BlockMatcher matcherPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                perfAllowed, blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.perf_slot"));
        Set<Block> addonPerfAllowed = new LinkedHashSet<>();
        addonPerfAllowed.add(casing);
        addonPerfAllowed.add(blankUnit);
        for (PermafrostPantheonUnitKind kind : PermafrostPantheonUnitKind.values()) {
            if (kind.isAddonFunctionalUnit()) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) addonPerfAllowed.add(blk);
            }
        }
        MultiblockBlueprint.BlockMatcher matcherAddonPerfSlot = MultiblockBlueprint.BlockMatcher.anyOf(
                addonPerfAllowed, casing::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.pantheon.expected.addon_perf_slot"));

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("permafrost_pantheon_legacy_v1");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - OLD_V1_CONTROLLER_TY, c[2] - OLD_V1_CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - OLD_V1_CONTROLLER_TY, c[2] - OLD_V1_CONTROLLER_CZ, st, ROLE_STRUCTURE);

        for (int cx = -21; cx <= 21; cx++) {
            for (int cz = -23; cz <= 23; cz++) {
                int ax = Math.abs(cx), az = Math.abs(cz);
                Block blk = (ax >= 19 && az >= 21) ? ((ax == 21 || az == 23) ? casing : blueIce)
                        : (ax == 21 || az == 23) ? (((ax + az) % 4 == 0) ? blueIce : casing)
                        : (ax == 20 || az == 22) ? packedIce
                        : (((cx + cz) % 2 == 0) ? smoothQuartz : calcite);
                putBlock.accept(new int[]{cx, 0, cz}, blk);
            }
        }
        for (int ty = 1; ty <= 2; ty++) {
            int maxX = 21 - ty, maxZ = 23 - ty;
            for (int cx = -maxX; cx <= maxX; cx++) {
                for (int cz = -maxZ; cz <= maxZ; cz++) {
                    int ax = Math.abs(cx), az = Math.abs(cz);
                    if (ax == maxX && az == maxZ) putBlock.accept(new int[]{cx, ty, cz}, ty == 1 ? casing : blueIce);
                    else if (cz == -maxZ) {
                        if (ax == maxX - 1 || ax == 14) putBlock.accept(new int[]{cx, ty, cz}, casing);
                        else putState.accept(new int[]{cx, ty, cz}, stairs(Direction.SOUTH, Half.BOTTOM));
                    } else if (cz == maxZ) putState.accept(new int[]{cx, ty, cz}, stairs(Direction.NORTH, Half.BOTTOM));
                    else if (cx == -maxX) putState.accept(new int[]{cx, ty, cz}, stairs(Direction.EAST, Half.BOTTOM));
                    else if (cx == maxX) putState.accept(new int[]{cx, ty, cz}, stairs(Direction.WEST, Half.BOTTOM));
                    else if (ax == maxX - 1 || az == maxZ - 1) putBlock.accept(new int[]{cx, ty, cz}, ((ax + az) % 3 == 0) ? packedIce : quartzBricks);
                    else putBlock.accept(new int[]{cx, ty, cz}, ((cx + cz) % 2 == 0) ? calcite : smoothQuartz);
                }
            }
        }
        for (int cx = -18; cx <= 18; cx++) {
            for (int cz = -20; cz <= 20; cz++) {
                int ax = Math.abs(cx), az = Math.abs(cz);
                double ad = Math.hypot(cx, cz - OLD_V1_DOME_CZ);
                if (ax == 18 || az == 20) {
                    if (cz == -20 && ax <= 12) putState.accept(new int[]{cx, 3, cz}, stairs(Direction.SOUTH, Half.BOTTOM));
                    else if (ax == 18 && az == 20) putBlock.accept(new int[]{cx, 3, cz}, blueIce);
                    else putBlock.accept(new int[]{cx, 3, cz}, ((ax + az) % 2 == 0) ? casing : quartzBricks);
                } else if (ad <= 4.5) {
                    putBlock.accept(new int[]{cx, 3, cz}, (cx == 0 && cz == OLD_V1_DOME_CZ) ? seaLantern : ((ax == 0 || cz == OLD_V1_DOME_CZ || ax == Math.abs(cz - OLD_V1_DOME_CZ)) ? blueIce : (ad >= 3.6 ? casing : packedIce)));
                } else if (ax <= 2 && cz >= -19 && cz <= 14) {
                    putBlock.accept(new int[]{cx, 3, cz}, ax == 2 ? (cz % 4 == 0 ? seaLantern : blueIce) : (ax == 0 && cz % 3 == 0 ? chiseledQuartz : (ax == 1 ? packedIce : smoothQuartz)));
                } else if (ax == 16 && cz >= -7 && cz <= 14) putBlock.accept(new int[]{cx, 3, cz}, casing);
                else if ((ax == 13 || ax == 8 || ax == 4) && (cz == -14 || cz == -4 || cz == 3 || cz == 10 || cz == 15)) putBlock.accept(new int[]{cx, 3, cz}, seaLantern);
                else putBlock.accept(new int[]{cx, 3, cz}, (ax + az) % 4 == 0 ? snow : (((cx + cz) % 2 == 0) ? smoothQuartz : quartzBricks));
            }
        }
        for (int sx : new int[]{-19, 19}) {
            putBlock.accept(new int[]{sx, 3, -21}, casing);
            putBlock.accept(new int[]{sx, 4, -21}, blueIce);
            putBlock.accept(new int[]{sx, 5, -21}, seaLantern);
            putState.accept(new int[]{sx, 6, -21}, slabBot);
        }
        int[][] porticoPillars = {{-16, -18}, {-12, -18}, {-8, -18}, {-4, -18}, {4, -18}, {8, -18}, {12, -18}, {16, -18}, {-16, -14}, {16, -14}};
        for (int[] col : porticoPillars) {
            int px = col[0], pz = col[1];
            putBlock.accept(new int[]{px, 4, pz}, chiseledQuartz);
            putState.accept(new int[]{px - 1, 4, pz}, stairs(Direction.EAST, Half.BOTTOM));
            putState.accept(new int[]{px + 1, 4, pz}, stairs(Direction.WEST, Half.BOTTOM));
            putState.accept(new int[]{px, 4, pz - 1}, stairs(Direction.SOUTH, Half.BOTTOM));
            putState.accept(new int[]{px, 4, pz + 1}, stairs(Direction.NORTH, Half.BOTTOM));
            for (int ty = 5; ty <= 12; ty++) putState.accept(new int[]{px, ty, pz}, (ty == 8 || ty == 9) ? blueIce.defaultBlockState() : pillarY);
            putBlock.accept(new int[]{px, 13, pz}, chiseledQuartz);
            putState.accept(new int[]{px - 1, 13, pz}, stairs(Direction.EAST, Half.TOP));
            putState.accept(new int[]{px + 1, 13, pz}, stairs(Direction.WEST, Half.TOP));
            putState.accept(new int[]{px, 13, pz - 1}, stairs(Direction.SOUTH, Half.TOP));
            putState.accept(new int[]{px, 13, pz + 1}, stairs(Direction.NORTH, Half.TOP));
        }
        for (int cx = -17; cx <= 17; cx++) {
            int ax = Math.abs(cx);
            putBlock.accept(new int[]{cx, 14, -19}, (ax % 4 == 0) ? blueIce : casing);
            putBlock.accept(new int[]{cx, 14, -18}, smoothQuartz);
            putBlock.accept(new int[]{cx, 14, -17}, (ax % 4 == 0) ? seaLantern : quartzBricks);
        }
        for (int cz = -18; cz <= -10; cz++) {
            for (int sx : new int[]{-17, 17}) {
                putBlock.accept(new int[]{sx, 14, cz}, (cz % 4 == 0) ? blueIce : casing);
                putBlock.accept(new int[]{sx > 0 ? 16 : -16, 14, cz}, smoothQuartz);
            }
        }
        for (int cz = -19; cz <= -10; cz++) {
            boolean ff = (cz == -19);
            for (int step = 0; step <= 3; step++) {
                int ty = 15 + step, edgeX = 17 - step * 4, nextEdge = Math.max(0, edgeX - 4);
                for (int cx = -edgeX; cx <= edgeX; cx++) {
                    int ax = Math.abs(cx);
                    if (step < 3 && ax <= nextEdge) {
                        if (ff) putBlock.accept(new int[]{cx, ty, cz}, ((ty == 15 && ax <= 3) || (ty == 16 && ax <= 2)) ? glass : (((ty == 15 && ax == 4) || (ty == 16 && ax == 3)) ? blueIce : snow));
                        continue;
                    }
                    if (ax == edgeX) putState.accept(new int[]{cx, ty, cz}, stairs(cx < 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM));
                    else if (ax == edgeX - 1) putBlock.accept(new int[]{cx, ty, cz}, ff ? casing : snow);
                    else putBlock.accept(new int[]{cx, ty, cz}, (step == 3 && ax == 0) ? blueIce : smoothQuartz);
                }
            }
        }
        for (int ty = 4; ty <= 18; ty++) {
            for (int cx = -17; cx <= 17; cx++) {
                int ax = Math.abs(cx);
                if ((ty <= 11 && ax <= 3) || (ty == 12 && ax <= 2) || (ty == 13 && ax <= 1)) continue;
                if (ax == 17 || ax == 13 || ax == 9 || ax == 4) putState.accept(new int[]{cx, ty, -9}, (ty == 4 || ty == 18) ? casing.defaultBlockState() : pillarY);
                else if ((ty == 15 && ax <= 2) || (ty == 16 && ax <= 1) || (ax >= 5 && ax <= 8 && ty >= 6 && ty <= 15) || (ax >= 10 && ax <= 12 && ((ty >= 6 && ty <= 8) || (ty >= 11 && ty <= 15)))) putBlock.accept(new int[]{cx, ty, -9}, glass);
                else if (ax >= 10 && ax <= 12 && ty == 9) putBlock.accept(new int[]{cx, ty, -9}, casing);
                else if (ty == 4 || ty == 5 || ty == 17 || ty == 18) putBlock.accept(new int[]{cx, ty, -9}, (ax % 2 == 0) ? casing : quartzBricks);
                else putBlock.accept(new int[]{cx, ty, -9}, smoothQuartz);
            }
        }
        for (int sx : new int[]{-17, 17}) {
            for (int cz = -8; cz <= 19; cz++) {
                boolean bt = (cz == -7 || cz == -2 || cz == 3 || cz == 4 || cz == 9 || cz == 14 || cz == 19);
                for (int ty = 4; ty <= 18; ty++) {
                    if (bt) {
                        putState.accept(new int[]{sx, ty, cz}, (ty == 4 || ty == 11 || ty == 18) ? casing.defaultBlockState() : ((ty == 10 || ty == 12) ? blueIce.defaultBlockState() : pillarY));
                        int ox = sx > 0 ? 18 : -18;
                        if (ty >= 4 && ty <= 15 && cz < 19) putBlock.accept(new int[]{ox, ty, cz}, (ty == 4 || ty == 15) ? casing : (ty % 3 == 0 ? blueIce : quartzBricks));
                        else if (ty == 16 && cz < 19) putState.accept(new int[]{ox, ty, cz}, stairs(sx > 0 ? Direction.WEST : Direction.EAST, Half.BOTTOM));
                    } else if (ty == 4 || ty == 5) putBlock.accept(new int[]{sx, ty, cz}, ty == 4 ? casing : quartzBricks);
                    else if (ty == 17 || ty == 18) putBlock.accept(new int[]{sx, ty, cz}, ty == 18 ? casing : smoothQuartz);
                    else if (cz == -8 || cz >= 15) putBlock.accept(new int[]{sx, ty, cz}, ty == 9 ? casing : (((ty >= 6 && ty <= 7) || (ty >= 11 && ty <= 15)) ? glass : smoothQuartz));
                    else putBlock.accept(new int[]{sx, ty, cz}, glass);
                }
            }
        }
        for (int ty = 4; ty <= 18; ty++) {
            for (int cx = -16; cx <= 16; cx++) {
                int ax = Math.abs(cx);
                if (ax == 15 || ax == 10 || ax == 4) putState.accept(new int[]{cx, ty, 19}, (ty == 4 || ty == 18) ? casing.defaultBlockState() : pillarY);
                else if (ax >= 11 && ax <= 14) putBlock.accept(new int[]{cx, ty, 19}, (ty == 4 || ty == 9 || ty == 18) ? casing : (((ty >= 6 && ty <= 7) || (ty >= 11 && ty <= 15)) ? glass : (ty == 5 ? quartzBricks : smoothQuartz)));
                else if (ty >= 8 && ty <= 15 && ((ax >= 5 && ax <= 9) || (ax <= 3 && ty >= 10))) putBlock.accept(new int[]{cx, ty, 19}, glass);
                else if (ty == 4 || ty == 18) putBlock.accept(new int[]{cx, ty, 19}, casing);
                else if (ax <= 3 && ty == 9) putBlock.accept(new int[]{cx, ty, 19}, blueIce);
                else putBlock.accept(new int[]{cx, ty, 19}, ty == 5 ? quartzBricks : smoothQuartz);
            }
        }
        for (int cx = -18; cx <= 18; cx++) {
            for (int cz = -10; cz <= 20; cz++) {
                double dd = Math.hypot(cx, cz - OLD_V1_DOME_CZ);
                if (dd < 9.2) continue;
                int ax = Math.abs(cx);
                putBlock.accept(new int[]{cx, 19, cz}, (ax == 18 || cz == -10 || cz == 20) ? (((ax + Math.abs(cz)) % 3 == 0) ? blueIce : casing) : (dd <= 10.6 ? casing : ((ax == 17 || cz == -9 || cz == 19) ? quartzBricks : (((cx + cz) % 2 == 0) ? snow : smoothQuartz))));
            }
        }
        for (int cz = -9; cz <= -4; cz++) {
            putBlock.accept(new int[]{0, 20, cz}, blueIce);
            putState.accept(new int[]{-1, 20, cz}, slabBot);
            putState.accept(new int[]{1, 20, cz}, slabBot);
        }
        for (int cx = -2; cx <= 2; cx++) {
            for (int cz = OLD_V1_DOME_CZ - 2; cz <= OLD_V1_DOME_CZ + 2; cz++) {
                int ax = Math.abs(cx), az = Math.abs(cz - OLD_V1_DOME_CZ);
                if (ax == 2 && az == 2) putBlock.accept(new int[]{cx, 4, cz}, casing);
                else if (ax == 2) putState.accept(new int[]{cx, 4, cz}, stairs(cx < 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM));
                else if (az == 2) putState.accept(new int[]{cx, 4, cz}, stairs(cz < OLD_V1_DOME_CZ ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM));
                else putBlock.accept(new int[]{cx, 4, cz}, (ax == 0 && az == 0) ? seaLantern : (ax + az == 1 ? blueIce : chiseledQuartz));
            }
        }
        for (int sign : new int[]{-1, 1}) {
            int wx = sign * 16;
            for (int cz = -7; cz <= 14; cz++) {
                boolean p = (cz == -7 || cz == 3 || cz == 4 || cz == 14), a = p || cz == -2 || cz == 9;
                for (int ty : new int[]{4, 9, 10, 15}) putBlock.accept(new int[]{wx, ty, cz}, a ? blueIce : casing);
                if (p) {
                    for (int ty = 5; ty <= 8; ty++) putBlock.accept(new int[]{wx, ty, cz}, (ty == 6 || ty == 7) ? seaLantern : casing);
                    for (int ty = 11; ty <= 14; ty++) putBlock.accept(new int[]{wx, ty, cz}, (ty == 12 || ty == 13) ? seaLantern : casing);
                }
            }
            for (int cz = -6; cz <= 13; cz++) putState.accept(new int[]{wx, 16, cz}, (cz % 2 == 0) ? slabBot : packedIce.defaultBlockState());
            for (int[] bay : new int[][]{{-6, 2}, {5, 13}})
                for (int[] fl : new int[][]{{5, 8}, {11, 14}})
                    for (int ty = fl[0]; ty <= fl[1]; ty++)
                        for (int cz = bay[0]; cz <= bay[1]; cz++)
                            b.set(wx, ty - OLD_V1_CONTROLLER_TY, cz - OLD_V1_CONTROLLER_CZ, matcherShrineWall, ROLE_SHRINE_WALL);
            for (int cz = -8; cz <= 14; cz++) {
                int mx = (cz == -8) ? 16 : 15;
                for (int ax = 10; ax <= mx; ax++) putBlock.accept(new int[]{sign * ax, 9, cz}, (ax == 10 || (cz == -8 && ax == 16)) ? ((cz == -6 || cz == 3 || cz == 4 || cz == 14) ? blueIce : casing) : ((ax == 13 && (cz == -2 || cz == 9)) ? seaLantern : (((ax + cz) % 2 == 0) ? smoothQuartz : quartzBricks)));
                if (cz >= -6) putBlock.accept(new int[]{sign * 10, 10, cz}, (cz == -6 || cz == 3 || cz == 4 || cz == 14) ? chiseledQuartz : glacialPrismWall);
            }
            for (int pz : new int[]{-7, 3, 4, 14}) {
                putBlock.accept(new int[]{sign * 10, 4, pz}, casing);
                for (int ty = 5; ty <= 7; ty++) putState.accept(new int[]{sign * 10, ty, pz}, pillarY);
                putBlock.accept(new int[]{sign * 10, 8, pz}, casing);
            }
            for (int cz = 15; cz <= 18; cz++) {
                for (int ax = 10; ax <= 16; ax++) putBlock.accept(new int[]{sign * ax, 9, cz}, (ax == 13 && cz == 16) ? seaLantern : ((ax == 10 || cz == 15) ? casing : (((ax + cz) % 2 == 0) ? smoothQuartz : quartzBricks)));
                putBlock.accept(new int[]{sign * 10, 10, cz}, cz == 18 ? chiseledQuartz : glacialPrismWall);
            }
            Direction cf = sign > 0 ? Direction.EAST : Direction.WEST, uf = cf.getOpposite();
            for (int step = 0; step < 6; step++) {
                int sx = sign * (4 + step), sy = 4 + step;
                for (int cz = -8; cz <= -7; cz++) {
                    putState.accept(new int[]{sx, sy, cz}, stairs(cf, Half.BOTTOM));
                    if (step > 0) putState.accept(new int[]{sx, sy - 1, cz}, stairs(uf, Half.TOP));
                }
                putBlock.accept(new int[]{sx, sy, -6}, step == 5 ? casing : smoothQuartz);
                if (step > 0) putState.accept(new int[]{sx, sy - 1, -6}, stairs(uf, Half.TOP));
                putBlock.accept(new int[]{sx, sy + 1, -6}, glacialPrismWall);
            }
        }
        for (int cx = -3; cx <= 3; cx++) for (int cz = 14; cz <= 18; cz++) {
            if (cz == 14) putState.accept(new int[]{cx, 4, cz}, Math.abs(cx) <= 2 ? stairs(Direction.SOUTH, Half.BOTTOM) : chiseledQuartz.defaultBlockState());
            else putBlock.accept(new int[]{cx, 4, cz}, (Math.abs(cx) == 3 || cz == 18) ? casing : quartzBricks);
        }
        for (int sx : new int[]{-4, 4}) {
            Direction inw = sx < 0 ? Direction.EAST : Direction.WEST;
            putState.accept(new int[]{sx, 4, 14}, stairs(inw, Half.BOTTOM));
            putState.accept(new int[]{sx, 4, 15}, stairs(inw, Half.BOTTOM));
            putBlock.accept(new int[]{sx, 4, 16}, chiseledQuartz);
            putBlock.accept(new int[]{sx, 5, 16}, casing);
            putState.accept(new int[]{sx, 6, 16}, pillarY);
            putState.accept(new int[]{sx, 7, 16}, pillarY);
            putBlock.accept(new int[]{sx, 8, 16}, chiseledQuartz);
            putBlock.accept(new int[]{sx, 9, 16}, seaLantern);
            putState.accept(new int[]{sx, 10, 16}, slabBot);
            putBlock.accept(new int[]{sx, 4, 17}, casing);
            putState.accept(new int[]{sx, 5, 17}, stairs(Direction.NORTH, Half.BOTTOM));
            putBlock.accept(new int[]{sx, 4, 18}, quartzBricks);
            putBlock.accept(new int[]{sx, 5, 18}, glacialPrismWall);
        }
        b.set(3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);
        b.set(2, 0, 0, matcherFluidIn, ROLE_FLUID_INPUT_SLOT);
        b.set(1, 0, 0, matcherItemIn, ROLE_ITEM_INPUT_SLOT);
        b.setState(0, 0, 0, controller.defaultBlockState().setValue(PermafrostPantheonControllerBlock.FACING, Direction.NORTH), ROLE_CONTROLLER);
        b.set(-1, 0, 0, matcherItemOut, ROLE_ITEM_OUTPUT_SLOT);
        b.set(-2, 0, 0, matcherFluidOut, ROLE_FLUID_OUTPUT_SLOT);
        b.set(-3, 0, 0, matcherAddonPerfSlot, ROLE_ADDON_PERF_SLOT);
        for (int cx : new int[]{-3, -2, -1, 1, 2, 3}) b.set(cx, 1, 0, matcherPerfSlot, ROLE_PERF_SLOT);
        putBlock.accept(new int[]{0, 6, 15}, blueIce);
        for (int cx = -3; cx <= 3; cx++) for (int cz = 16; cz <= 18; cz++) {
            int ax = Math.abs(cx);
            if (ax == 3) {
                if (cz != 17) putBlock.accept(new int[]{cx, 5, cz}, cz == 16 ? casing : smoothQuartz);
                if (cz == 16) putState.accept(new int[]{cx, 6, cz}, stairs(cx < 0 ? Direction.EAST : Direction.WEST, Half.BOTTOM));
                else if (cz == 17) putBlock.accept(new int[]{cx, 6, cz}, glacialPrismWall);
            } else {
                putBlock.accept(new int[]{cx, 5, cz}, (ax == 0 || cz == 18) ? casing : quartzBricks);
                putBlock.accept(new int[]{cx, 6, cz}, cz == 16 ? (ax == 0 ? seaLantern : (ax == 1 ? blueIce : casing)) : (cz == 17 ? (ax <= 1 ? blueIce : smoothQuartz) : (ax == 0 ? blueIce : casing)));
            }
        }
        putBlock.accept(new int[]{0, 7, 17}, seaLantern);
        putBlock.accept(new int[]{-1, 7, 17}, blueIce);
        putBlock.accept(new int[]{1, 7, 17}, blueIce);
        putState.accept(new int[]{-2, 7, 17}, stairs(Direction.EAST, Half.BOTTOM));
        putState.accept(new int[]{2, 7, 17}, stairs(Direction.WEST, Half.BOTTOM));
        putBlock.accept(new int[]{-2, 7, 18}, casing);
        putBlock.accept(new int[]{-1, 7, 18}, chiseledQuartz);
        putBlock.accept(new int[]{0, 7, 18}, blueIce);
        putBlock.accept(new int[]{1, 7, 18}, chiseledQuartz);
        putBlock.accept(new int[]{2, 7, 18}, casing);
        putState.accept(new int[]{-2, 8, 18}, slabBot);
        putState.accept(new int[]{-1, 8, 18}, stairs(Direction.EAST, Half.BOTTOM));
        putBlock.accept(new int[]{0, 8, 18}, seaLantern);
        putState.accept(new int[]{1, 8, 18}, stairs(Direction.WEST, Half.BOTTOM));
        putState.accept(new int[]{2, 8, 18}, slabBot);
        putState.accept(new int[]{-3, 8, 16}, stairs(Direction.WEST, Half.TOP));
        putState.accept(new int[]{3, 8, 16}, stairs(Direction.EAST, Half.TOP));
        putState.accept(new int[]{0, 9, 18}, slabBot);
        for (int ty = 20; ty <= 24; ty++) {
            for (int cx = -11; cx <= 11; cx++) for (int cz = OLD_V1_DOME_CZ - 11; cz <= OLD_V1_DOME_CZ + 11; cz++) {
                int dz = cz - OLD_V1_DOME_CZ;
                double r = Math.hypot(cx, dz);
                if (r < 9.0 || r > 10.35) continue;
                int adx = Math.abs(cx), adz = Math.abs(dz);
                boolean cr = (adx <= 1 || adz <= 1), dr = (Math.abs(adx - adz) <= 1), rib = cr || dr;
                if (ty == 20) putBlock.accept(new int[]{cx, ty, cz}, rib ? casing : quartzBricks);
                else if (ty == 24) putBlock.accept(new int[]{cx, ty, cz}, cr ? blueIce : (dr ? seaLantern : casing));
                else putState.accept(new int[]{cx, ty, cz}, cr ? ((adx == 0 || adz == 0) ? blueIce.defaultBlockState() : pillarY) : (dr ? casing.defaultBlockState() : glass.defaultBlockState()));
            }
        }
        double[] radii = {9.2, 8.5, 7.6, 6.5, 5.2, 3.8, 2.4};
        for (int idx = 0; idx < radii.length; idx++) {
            int ty = 25 + idx;
            double ro = radii[idx], ri = Math.max(0.8, ro - 1.35);
            int bn = (int) Math.ceil(ro + 1.0);
            for (int dx = -bn; dx <= bn; dx++) for (int dz = -bn; dz <= bn; dz++) {
                double r = Math.hypot(dx, dz);
                if (r < ri || r > ro) continue;
                int adx = Math.abs(dx), adz = Math.abs(dz);
                putBlock.accept(new int[]{dx, ty, OLD_V1_DOME_CZ + dz}, (adx == 0 || adz == 0) ? (ty % 2 == 0 ? blueIce : casing) : ((Math.abs(adx - adz) <= 1 && adx >= 2) ? ((ty == 28 || ty == 30) ? seaLantern : casing) : (ty == 31 ? casing : (ty == 25 ? smoothQuartz : glass))));
            }
        }
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            int cz = OLD_V1_DOME_CZ + dz, mh = Math.abs(dx) + Math.abs(dz);
            if (mh == 2) putBlock.accept(new int[]{dx, 32, cz}, casing);
            else if (mh == 1) { putBlock.accept(new int[]{dx, 32, cz}, glass); putBlock.accept(new int[]{dx, 33, cz}, blueIce); }
            else { putBlock.accept(new int[]{dx, 32, cz}, seaLantern); putBlock.accept(new int[]{dx, 33, cz}, seaLantern); putBlock.accept(new int[]{dx, 34, cz}, casing); }
        }
        putState.accept(new int[]{-2, 32, OLD_V1_DOME_CZ}, pillarX);
        putState.accept(new int[]{2, 32, OLD_V1_DOME_CZ}, pillarX);
        putState.accept(new int[]{0, 32, OLD_V1_DOME_CZ - 2}, pillarZ);
        putState.accept(new int[]{0, 32, OLD_V1_DOME_CZ + 2}, pillarZ);
        return b.build();
    }

    /**
     * Performs full chunk-safe multiblock validation, enforces:
     * <ul>
     *   <li>Reserved VFX air space is strictly air.</li>
     *   <li>Front row I/O slots hold their matching I/O unit, Blank Unit, or Casing.</li>
     *   <li>6 core performance slots hold Speed / Parallel / Thread / Upload / Link / Anchor / Blank / Casing with NO mixing (max 1 per category).</li>
     *   <li>288 interior two-tier shrine wall slots hold ONLY Pattern, Module, Catalyst, or Blank units.</li>
     * </ul>
     */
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
                    Component.translatable("gui.sakuramemorial.pantheon.error.block_mismatch", coordStr, expected)
            );
        }

        List<BlockPos> allFunctionalWall = new ArrayList<>();
        List<BlockPos> patternUnits = new ArrayList<>();
        List<BlockPos> moduleUnits = new ArrayList<>();
        List<BlockPos> catalystUnits = new ArrayList<>();

        BlockPos itemInputPos = null;
        BlockPos itemOutputPos = null;
        BlockPos fluidInputPos = null;
        BlockPos fluidOutputPos = null;
        BlockPos linkUnitPos = null;
        BlockPos anchorUnitPos = null;

        PermafrostPantheonTier speedTier = PermafrostPantheonTier.NONE;
        PermafrostPantheonTier parallelTier = PermafrostPantheonTier.NONE;
        PermafrostPantheonTier threadTier = PermafrostPantheonTier.NONE;
        boolean hasSpeed = false;
        boolean hasParallel = false;
        boolean hasThread = false;
        boolean hasUploadUnit = false;
        boolean hasAnyBlankUnit = false;
        boolean hasAnyIoUnit = false;
        boolean hasMultiplicationUnit = false;
        boolean hasLightningCollapseMatrixUnit = false;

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
                allFunctionalWall.add(wp);
                continue;
            }
            if (ROLE_ANCHOR_UNIT.equals(role)) {
                MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
                BlockPos wp = cursor.immutable();
                Block anchorBlk = level.getBlockState(wp).getBlock();
                if (anchorBlk instanceof PermafrostPantheonUnitBlock unitBlock) {
                    allFunctionalWall.add(wp);
                    if (unitBlock.getUnitKind().getCategory() == PermafrostPantheonUnitKind.Category.ANCHOR) {
                        anchorUnitPos = wp;
                    } else if (unitBlock.getUnitKind().getCategory() == PermafrostPantheonUnitKind.Category.BLANK) {
                        hasAnyBlankUnit = true;
                    }
                }
                continue;
            }
            boolean isFrontIo = ROLE_FLUID_INPUT_SLOT.equals(role)
                    || ROLE_ITEM_INPUT_SLOT.equals(role)
                    || ROLE_ITEM_OUTPUT_SLOT.equals(role)
                    || ROLE_FLUID_OUTPUT_SLOT.equals(role);
            if (!ROLE_SHRINE_WALL.equals(role) && !ROLE_PERF_SLOT.equals(role)
                    && !ROLE_ADDON_PERF_SLOT.equals(role) && !isFrontIo) {
                continue;
            }

            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
            BlockPos wp = cursor.immutable();
            Block blk = level.getBlockState(wp).getBlock();

            if (!(blk instanceof PermafrostPantheonUnitBlock unitBlock)) {
                continue;
            }
            allFunctionalWall.add(wp);
            PermafrostPantheonUnitKind kind = unitBlock.getUnitKind();

            switch (role) {
                case ROLE_SHRINE_WALL -> {
                    switch (kind.getCategory()) {
                        case PATTERN -> patternUnits.add(wp);
                        case MODULE -> moduleUnits.add(wp);
                        case CATALYST -> catalystUnits.add(wp);
                        case BLANK -> hasAnyBlankUnit = true;
                        default -> {
                        }
                    }
                }
                case ROLE_FLUID_INPUT_SLOT -> {
                    if (kind.getCategory() == PermafrostPantheonUnitKind.Category.FLUID_INPUT) {
                        fluidInputPos = wp;
                        hasAnyIoUnit = true;
                    } else if (kind.getCategory() == PermafrostPantheonUnitKind.Category.BLANK) {
                        hasAnyBlankUnit = true;
                    }
                }
                case ROLE_ITEM_INPUT_SLOT -> {
                    if (kind.getCategory() == PermafrostPantheonUnitKind.Category.ITEM_INPUT) {
                        itemInputPos = wp;
                        hasAnyIoUnit = true;
                    } else if (kind.getCategory() == PermafrostPantheonUnitKind.Category.BLANK) {
                        hasAnyBlankUnit = true;
                    }
                }
                case ROLE_ITEM_OUTPUT_SLOT -> {
                    if (kind.getCategory() == PermafrostPantheonUnitKind.Category.ITEM_OUTPUT) {
                        itemOutputPos = wp;
                        hasAnyIoUnit = true;
                    } else if (kind.getCategory() == PermafrostPantheonUnitKind.Category.BLANK) {
                        hasAnyBlankUnit = true;
                    }
                }
                case ROLE_FLUID_OUTPUT_SLOT -> {
                    if (kind.getCategory() == PermafrostPantheonUnitKind.Category.FLUID_OUTPUT) {
                        fluidOutputPos = wp;
                        hasAnyIoUnit = true;
                    } else if (kind.getCategory() == PermafrostPantheonUnitKind.Category.BLANK) {
                        hasAnyBlankUnit = true;
                    }
                }
                case ROLE_ADDON_PERF_SLOT -> {
                    switch (kind.getCategory()) {
                        case MULTIPLICATION -> {
                            if (hasMultiplicationUnit) return duplicatePerfError(wp, blk);
                            hasMultiplicationUnit = true;
                        }
                        case LIGHTNING_COLLAPSE_MATRIX -> {
                            if (hasLightningCollapseMatrixUnit) return duplicatePerfError(wp, blk);
                            hasLightningCollapseMatrixUnit = true;
                        }
                        case BLANK -> hasAnyBlankUnit = true;
                        default -> {
                        }
                    }
                }
                case ROLE_PERF_SLOT -> {
                    switch (kind.getCategory()) {
                        case SPEED -> {
                            if (hasSpeed) return duplicatePerfError(wp, blk);
                            hasSpeed = true;
                            speedTier = kind.getTier();
                        }
                        case PARALLEL -> {
                            if (hasParallel) return duplicatePerfError(wp, blk);
                            hasParallel = true;
                            parallelTier = kind.getTier();
                        }
                        case THREAD -> {
                            if (hasThread) return duplicatePerfError(wp, blk);
                            hasThread = true;
                            threadTier = kind.getTier();
                        }
                        case UPLOAD -> {
                            if (hasUploadUnit) return duplicatePerfError(wp, blk);
                            hasUploadUnit = true;
                        }
                        case LINK -> {
                            if (linkUnitPos != null) return duplicatePerfError(wp, blk);
                            linkUnitPos = wp;
                        }
                        case ANCHOR -> {
                            if (anchorUnitPos != null) return duplicatePerfError(wp, blk);
                            anchorUnitPos = wp;
                        }
                        case BLANK -> hasAnyBlankUnit = true;
                        default -> {
                        }
                    }
                }
                default -> {
                }
            }
        }

        return new ValidationResult(
                MultiblockBlueprint.Status.VALID,
                null,
                null,
                linkUnitPos,
                anchorUnitPos,
                List.copyOf(allFunctionalWall),
                List.copyOf(patternUnits),
                List.copyOf(moduleUnits),
                List.copyOf(catalystUnits),
                itemInputPos,
                itemOutputPos,
                fluidInputPos,
                fluidOutputPos,
                speedTier,
                parallelTier,
                threadTier,
                hasUploadUnit,
                hasAnyBlankUnit,
                hasAnyIoUnit,
                hasMultiplicationUnit,
                hasLightningCollapseMatrixUnit
        );
    }

    private static ValidationResult duplicatePerfError(BlockPos wp, Block block) {
        String coordStr = "[" + wp.getX() + ", " + wp.getY() + ", " + wp.getZ() + "]";
        return ValidationResult.invalid(
                wp,
                Component.translatable("gui.sakuramemorial.pantheon.error.duplicate_perf", block.getName(), coordStr)
        );
    }

    /**
     * Generates the complete default block placement map in template space ({@code 47 × 46 × 47})
     * for {@code /place template sakuramemorial:permafrost_pantheon}.
     */
    public static Map<BlockPos, BlockState> buildDefaultTemplateBlocks() {
        MultiblockBlueprint blueprint = get();
        Map<BlockPos, BlockState> out = new LinkedHashMap<>();

        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            BlockPos local = entry.localOffset();
            BlockPos tPos = new BlockPos(local.getX() + HALF, local.getY() + CONTROLLER_TY, local.getZ() + CONTROLLER_CZ + HALF);
            String role = entry.role();

            if (ROLE_VFX_AIR.equals(role)) {
                out.put(tPos, Blocks.AIR.defaultBlockState());
                continue;
            }

            BlockState state = entry.matcher().canonicalState();
            switch (role) {
                case ROLE_FLUID_INPUT_SLOT -> state = ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get().defaultBlockState();
                case ROLE_ITEM_INPUT_SLOT -> state = ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get().defaultBlockState();
                case ROLE_ITEM_OUTPUT_SLOT -> state = ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get().defaultBlockState();
                case ROLE_FLUID_OUTPUT_SLOT -> state = ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get().defaultBlockState();
                case ROLE_ADDON_PERF_SLOT -> state = ModBlocks.PERMAFROST_PANTHEON_CASING.get().defaultBlockState();
                case ROLE_PERF_SLOT -> {
                    int lx = local.getX();
                    if (lx == 3) state = ModBlocks.PERMAFROST_PANTHEON_LINK_UNIT.get().defaultBlockState();
                    else if (lx == -3) state = ModBlocks.PERMAFROST_PANTHEON_ANCHOR_UNIT.get().defaultBlockState();
                    else if (lx == 2) state = ModBlocks.PERMAFROST_PANTHEON_SPEED_UNIT_MIRACLE.get().defaultBlockState();
                    else if (lx == 1) state = ModBlocks.PERMAFROST_PANTHEON_PARALLEL_UNIT_MIRACLE.get().defaultBlockState();
                    else if (lx == -1) state = ModBlocks.PERMAFROST_PANTHEON_THREAD_UNIT_MIRACLE.get().defaultBlockState();
                    else state = ModBlocks.PERMAFROST_PANTHEON_UPLOAD_UNIT.get().defaultBlockState();
                }
                case ROLE_SHRINE_WALL -> {
                    int ty = local.getY() + CONTROLLER_TY;
                    int cx = local.getX();
                    int cz = local.getZ() + CONTROLLER_CZ;
                    state = pickDefaultShrineUnit(cx, ty, cz).defaultBlockState();
                }
                default -> {
                }
            }
            out.put(tPos, state);
        }
        return out;
    }

    private static Block pickDefaultShrineUnit(int cx, int ty, int cz) {
        if (ty == 3 && cz > 0) {
            if (cx > 0 && Math.abs(cz) >= 6 && Math.abs(cz) <= 8) return ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get();
            if (cx > 0 && Math.abs(cz) == 9) return ModBlocks.PERMAFROST_PANTHEON_MODULE_UNIT.get();
            if (cx < 0 && Math.abs(cz) >= 6 && Math.abs(cz) <= 8) return ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get();
            if (cx < 0 && Math.abs(cz) == 9) return ModBlocks.PERMAFROST_PANTHEON_CATALYST_UNIT.get();
        }
        return ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get();
    }
}
