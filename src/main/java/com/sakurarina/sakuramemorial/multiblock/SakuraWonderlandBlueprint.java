package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SakuraWonderlandCoreBlock;
import com.sakurarina.sakuramemorial.block.SakuraWonderlandUnitBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reusable 4-direction rotatable multiblock blueprint and runtime validator for the endgame
 * <b>Sakura Wonderland</b> (繁櫻幻夢仙境) — <i>Mad Hatter's Sakura Tea Pavilion</i>:
 * <ul>
 *   <li>Exact dimensions: <b>47 wide (X: -23..+23) × 48 high (Y: 0..47) × 47 deep (Z: -23..+23)</b>,
 *       exported as single {@code sakura_wonderland.nbt} + {@code sakura_wonderland_layout.json}.</li>
 *   <li>Solid 4-tier ivory-marble &amp; sakura-pink chessboard garden plinth ({@code ty = 0..3}),
 *       single North entrance staircase &amp; gate ({@code cz = -23, |cx| <= 3}).</li>
 *   <li>Mathematically 6-connected watertight {@code sakura_wonderland_border_barrier} dome
 *       sealing the entire enchanted garden ({@code leaks = 0}).</li>
 *   <li>Twin arching sakura trees tucked strictly inside the barrier dome with clear headroom.</li>
 *   <li>Preserves all functional slots: <b>1 Core</b> {@code (0,4,0)} + <b>8 central func slots</b>
 *       on the pocket-watch chapter ring + <b>288 pattern slots</b> (4 L-shaped quadrant galleries × 72).</li>
 * </ul>
 */
public final class SakuraWonderlandBlueprint {

    public static final String ROLE_STRUCTURE = "structure";
    public static final String ROLE_CORE = "core";
    public static final String ROLE_LINK_UNIT = "link_unit";
    public static final String ROLE_ANCHOR_UNIT = "anchor_unit";
    public static final String ROLE_FUNC_SLOT = "func_slot";
    public static final String ROLE_PATTERN_SLOT = "pattern_slot";
    public static final String ROLE_VFX_AIR = "vfx_air";

    public static final int SIZE = 47;
    public static final int HEIGHT = 48;
    public static final int HALF = 23;

    /** Template Y of Core (at exact center cx=0, ty=4, cz=0). */
    public static final int CORE_TY = 4;
    public static final int CORE_CZ = 0;

    /** Expected fixed slot counts for verification. */
    public static final int EXPECTED_FUNC_SLOTS = 8;
    public static final int EXPECTED_PATTERN_SLOTS = 288;

    /** Local offset from Core (0, 0, 0) to the floating Wonderland Crystal Teapot & Clockwork core (ty = 14). */
    public static final BlockPos HEART_CENTER_LOCAL = new BlockPos(0, 14 - CORE_TY, 0); // (0, +10, 0)

    /** Canonical pattern-slot metadata for dynamic 3D cartridge plaques (canonical plaque faces -Z at yaw=0°). */
    public record PatternSlotInfo(int cx, int ty, int cz, float inwardYawDeg) {
    }

    private static volatile List<PatternSlotInfo> cachedPatternSlots;

    public static List<PatternSlotInfo> getPatternSlots() {
        List<PatternSlotInfo> list = cachedPatternSlots;
        if (list == null) {
            List<PatternSlotInfo> built = new ArrayList<>(EXPECTED_PATTERN_SLOTS);
            for (int sx : new int[]{-1, 1}) {
                for (int sz : new int[]{-1, 1}) {
                    float yawA = sx > 0 ? 90.0F : -90.0F;
                    float yawB = sz > 0 ? 0.0F : 180.0F;
                    for (int k = 6; k <= 14; k++) {
                        for (int ty = 4; ty <= 7; ty++) {
                            built.add(new PatternSlotInfo(sx * 16, ty, sz * k, yawA));
                            built.add(new PatternSlotInfo(sx * k, ty, sz * 16, yawB));
                        }
                    }
                }
            }
            list = List.copyOf(built);
            cachedPatternSlots = list;
        }
        return list;
    }

    /** 8 interchangeable central functional slot offsets relative to (0, 4, 0) spaced on the pocket-watch dial. */
    public static final int[][] FUNC_SLOT_OFFSETS = {
            {0, -4},   // North — default Speed Unit
            {4, 0},    // East  — default Parallel Unit
            {0, 4},    // South — default Thread Unit
            {-4, 0},   // West  — default Upload Unit
            {3, -3},   // NE    — default Link Unit (AE2 Quantum Ring)
            {-3, -3},  // NW    — default Anchor Unit
            {-3, 3},   // SW    — default Border Block / Blank
            {3, 3}     // SE    — default Border Block / Blank
    };

    public record ValidationResult(
            MultiblockBlueprint.Status status,
            @Nullable BlockPos failedWorldPos,
            @Nullable Component failureReason,
            @Nullable BlockPos linkUnitPos,
            @Nullable BlockPos anchorUnitPos,
            List<BlockPos> allFunctionalUnitPositions,
            List<BlockPos> patternUnitPositions,
            SakuraWonderlandTier speedTier,
            SakuraWonderlandTier parallelTier,
            SakuraWonderlandTier threadTier,
            boolean hasUploadUnit
    ) {
        public static ValidationResult unloaded() {
            return new ValidationResult(
                    MultiblockBlueprint.Status.UNLOADED, null, null, null, null,
                    List.of(), List.of(),
                    SakuraWonderlandTier.NONE, SakuraWonderlandTier.NONE, SakuraWonderlandTier.NONE, false
            );
        }

        public static ValidationResult invalid(@Nullable BlockPos pos, Component reason) {
            return new ValidationResult(
                    MultiblockBlueprint.Status.INVALID, pos, reason, null, null,
                    List.of(), List.of(),
                    SakuraWonderlandTier.NONE, SakuraWonderlandTier.NONE, SakuraWonderlandTier.NONE, false
            );
        }
    }

    private static volatile MultiblockBlueprint cachedBlueprint;
    private static volatile Set<Block> cachedWallCtmBlocks;

    private SakuraWonderlandBlueprint() {
    }

    public static MultiblockBlueprint get() {
        MultiblockBlueprint bp = cachedBlueprint;
        if (bp == null) {
            synchronized (SakuraWonderlandBlueprint.class) {
                bp = cachedBlueprint;
                if (bp == null) {
                    bp = buildBlueprint();
                    cachedBlueprint = bp;
                }
            }
        }
        return bp;
    }

    public static Set<Block> getWallCtmBlockSet() {
        Set<Block> set = cachedWallCtmBlocks;
        if (set == null) {
            Set<Block> built = new LinkedHashSet<>();
            built.add(ModBlocks.SAKURA_WONDERLAND_CORE.get());
            for (SakuraWonderlandUnitKind kind : SakuraWonderlandUnitKind.values()) {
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

    /** Exact concave magical barrier dome heightmap used identically by NBT, OBJ, and verifiers. */
    public static int domeSurfaceY(int cx, int cz) {
        double rBlend = 0.62 * Math.max(Math.abs(cx), Math.abs(cz)) + 0.38 * Math.hypot(cx, cz);
        double t = Math.min(1.0, rBlend / 23.0);
        int y = (int) Math.round(47.0 - 21.0 * t * t);
        return Math.max(18, Math.min(47, y));
    }

    /** Exact Victorian gazebo cupola glass dome heightmap (ty = 16..24, R = 9.15). */
    private static int cupolaTopY(int cx, int cz) {
        double r = Math.hypot(cx, cz);
        if (r > 9.15) return 16;
        double t = Math.min(1.0, r / 9.15);
        return 16 + (int) Math.round(8.0 * Math.sqrt(Math.max(0.0, 1.0 - t * t)));
    }

    private static BlockState quartzStairs(Direction facing, Half half) {
        return Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half);
    }

    private static BlockState quartzSlab(SlabType type) {
        return Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    private static BlockState quartzPillar(Direction.Axis axis) {
        return Blocks.QUARTZ_PILLAR.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static BlockState cherryLog(Direction.Axis axis) {
        return Blocks.STRIPPED_CHERRY_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }

    private static BlockState persistentLeaves(Block leavesBlock) {
        return leavesBlock.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
    }

    private static Set<Block> collectUnitsByCategory(SakuraWonderlandUnitKind.Category category, Block blankUnit) {
        Set<Block> allowed = new LinkedHashSet<>();
        allowed.add(blankUnit);
        for (SakuraWonderlandUnitKind kind : SakuraWonderlandUnitKind.values()) {
            if (kind.getCategory() == category) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    allowed.add(blk);
                }
            }
        }
        return allowed;
    }

    private static boolean inNorthGate(int cx, int ty, int cz) {
        return cz == -23 && Math.abs(cx) <= 3 && ty >= 1 && ty <= 11;
    }

    private static MultiblockBlueprint buildBlueprint() {
        Block borderBlock = ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get();
        Block borderBarrier = ModBlocks.SAKURA_WONDERLAND_BORDER_BARRIER.get();
        Block core = ModBlocks.SAKURA_WONDERLAND_CORE.get();
        Block blankUnit = ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get();

        Block smoothQuartz = Blocks.SMOOTH_QUARTZ;
        Block seaLantern = Blocks.SEA_LANTERN;
        Block greenTerracotta = Blocks.GREEN_TERRACOTTA;
        Block cherryPlanks = Blocks.CHERRY_PLANKS;
        Block strippedCherryWood = Blocks.STRIPPED_CHERRY_WOOD;
        BlockState quartzPillarY = quartzPillar(Direction.Axis.Y);
        BlockState quartzSlabBot = quartzSlab(SlabType.BOTTOM);
        BlockState cherryLogY = cherryLog(Direction.Axis.Y);
        BlockState cherryLeaves = persistentLeaves(Blocks.CHERRY_LEAVES);

        Block sakuraRiuri = ModBlocks.SAKURA_RIURI.get();
        Block sakuraBlock = ModBlocks.SAKURA_BLOCK.get();
        Block linkUnit = ModBlocks.SAKURA_WONDERLAND_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.SAKURA_WONDERLAND_ANCHOR_UNIT.get();

        Set<Block> funcAllowed = new LinkedHashSet<>();
        funcAllowed.add(borderBlock);
        funcAllowed.add(blankUnit);
        funcAllowed.add(linkUnit);
        funcAllowed.add(anchorUnit);
        for (SakuraWonderlandUnitKind kind : SakuraWonderlandUnitKind.values()) {
            SakuraWonderlandUnitKind.Category cat = kind.getCategory();
            if (cat == SakuraWonderlandUnitKind.Category.SPEED
                    || cat == SakuraWonderlandUnitKind.Category.PARALLEL
                    || cat == SakuraWonderlandUnitKind.Category.THREAD
                    || cat == SakuraWonderlandUnitKind.Category.UPLOAD) {
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    funcAllowed.add(blk);
                }
            }
        }
        MultiblockBlueprint.BlockMatcher matcherFunc = MultiblockBlueprint.BlockMatcher.anyOf(
                funcAllowed,
                borderBlock::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.wonderland.expected.func_slot")
        );
        MultiblockBlueprint.BlockMatcher matcherPattern = MultiblockBlueprint.BlockMatcher.anyOf(
                collectUnitsByCategory(SakuraWonderlandUnitKind.Category.PATTERN, blankUnit),
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.wonderland.expected.pattern_slot")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("sakura_wonderland");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CORE_TY, c[2] - CORE_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CORE_TY, c[2] - CORE_CZ, st, ROLE_STRUCTURE);

        // =====================================================================
        // 1. SOLID 4-TIER PLINTH & CHESSBOARD GARDEN PLAZA (ty = 0..3)
        // =====================================================================
        for (int ty = 0; ty <= 3; ty++) {
            for (int cx = -HALF; cx <= HALF; cx++) {
                for (int cz = -HALF; cz <= HALF; cz++) {
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    // Carve clean 4-step grand North entrance staircase recess (cz = -23..-20, |cx| <= 3)
                    if (cz >= -23 && cz <= -20 && ax <= 3 && ty >= (cz + 23)) {
                        if (ty == (cz + 23)) {
                            putState.accept(new int[]{cx, ty, cz}, quartzStairs(Direction.SOUTH, Half.BOTTOM));
                        }
                        continue;
                    }
                    if (ty < 3) {
                        // 100% solid foundation: ty=0 border, ty=1 smooth quartz, ty=2 cherry planks
                        boolean rim = (ax == 23 || az == 23);
                        Block fill = (ty == 0) ? borderBlock : ((ty == 1) ? smoothQuartz : cherryPlanks);
                        putBlock.accept(new int[]{cx, ty, cz}, rim ? borderBlock : fill);
                    } else {
                        // Walkable ground plaza (ty = 3, top surface y = 4.0)
                        double dist = Math.hypot(cx, cz);
                        if (ax == 23 || az == 23) {
                            putBlock.accept(new int[]{cx, 3, cz}, borderBlock);
                        } else if (ax >= 18 && az >= 18) {
                            // Corner mushroom garden beds (green terracotta — same mossy tone, immune to bone meal)
                            putBlock.accept(new int[]{cx, 3, cz}, greenTerracotta);
                        } else if (dist <= 8.6) {
                            // Giant pocket-watch chapter ring floor inlay (100% solid opaque blocks, zero glass!)
                            if (Math.abs(dist - 8.2) < 0.65 || (ax == 0 && az <= 7) || (az == 0 && ax <= 7)) {
                                putBlock.accept(new int[]{cx, 3, cz}, (Math.round(dist) % 2 == 0) ? seaLantern : borderBlock);
                            } else {
                                int tx = Math.floorDiv(cx + 1, 3);
                                int tz = Math.floorDiv(cz + 1, 3);
                                boolean light = ((tx + tz) & 1) == 0;
                                putBlock.accept(new int[]{cx, 3, cz}, light ? smoothQuartz : sakuraBlock);
                            }
                        } else {
                            // 3×3 crisp Sakura-Pink & Ivory-White chessboard plaza (45 = 15×3, 100% 4-way symmetric, 0 edge cuts!)
                            int tx = Math.floorDiv(cx + 1, 3);
                            int tz = Math.floorDiv(cz + 1, 3);
                            boolean light = ((tx + tz) & 1) == 0;
                            boolean lamp = (ax % 9 == 0 && az % 9 == 0) || (ax == 12 && az == 12);
                            putBlock.accept(new int[]{cx, 3, cz}, lamp ? seaLantern : (light ? smoothQuartz : sakuraBlock));
                        }
                    }
                }
            }
        }

        // =====================================================================
        // 2. CENTRAL CORE (0,4,0) + 8 FUNCTIONAL SLOTS ON POCKET-WATCH DIAL
        // =====================================================================
        b.setState(0, 0, 0,
                core.defaultBlockState().setValue(SakuraWonderlandCoreBlock.FACING, Direction.NORTH),
                ROLE_CORE);
        for (int[] off : FUNC_SLOT_OFFSETS) {
            b.set(off[0], 0, off[1], matcherFunc, ROLE_FUNC_SLOT);
        }

        // =====================================================================
        // 3. CENTRAL VICTORIAN GAZEBO PAVILION (R ≈ 9.2, ty = 4..26)
        // =====================================================================
        int[][] gazeboCols = {
                {9, 4}, {9, -4}, {-9, 4}, {-9, -4},
                {4, 9}, {-4, 9}, {4, -9}, {-4, -9}
        };
        for (int[] col : gazeboCols) {
            int cx = col[0], cz = col[1];
            for (int ty = 4; ty <= 15; ty++) {
                if (ty == 4 || ty == 15) {
                    putBlock.accept(new int[]{cx, ty, cz}, borderBlock);
                } else if (ty == 10) {
                    putBlock.accept(new int[]{cx, ty, cz}, seaLantern);
                } else {
                    putState.accept(new int[]{cx, ty, cz}, quartzPillarY);
                }
            }
        }
        // Upside-down Smooth Quartz Stair arch corbels (ty = 15, Half.TOP) framing all 8 gazebo bays (Option 8A)
        putState.accept(new int[]{9, 15, -3}, quartzStairs(Direction.NORTH, Half.TOP));
        putState.accept(new int[]{-9, 15, -3}, quartzStairs(Direction.NORTH, Half.TOP));
        putState.accept(new int[]{9, 15, 3}, quartzStairs(Direction.SOUTH, Half.TOP));
        putState.accept(new int[]{-9, 15, 3}, quartzStairs(Direction.SOUTH, Half.TOP));
        putState.accept(new int[]{-3, 15, 9}, quartzStairs(Direction.WEST, Half.TOP));
        putState.accept(new int[]{-3, 15, -9}, quartzStairs(Direction.WEST, Half.TOP));
        putState.accept(new int[]{3, 15, 9}, quartzStairs(Direction.EAST, Half.TOP));
        putState.accept(new int[]{3, 15, -9}, quartzStairs(Direction.EAST, Half.TOP));
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                putState.accept(new int[]{sx * 8, 15, sz * 4}, quartzStairs(sx > 0 ? Direction.EAST : Direction.WEST, Half.TOP));
                putState.accept(new int[]{sx * 4, 15, sz * 8}, quartzStairs(sz > 0 ? Direction.SOUTH : Direction.NORTH, Half.TOP));
            }
        }
        // Octagonal gazebo ring beam at ty = 16 (6-connected closed loop resting on all 8 columns)
        for (int cx = -9; cx <= 9; cx++) {
            for (int cz = -9; cz <= 9; cz++) {
                double d = Math.hypot(cx, cz);
                if (d >= 8.35 && d <= 9.90) {
                    putBlock.accept(new int[]{cx, 16, cz}, ((Math.abs(cx) + Math.abs(cz)) % 3 == 0) ? seaLantern : smoothQuartz);
                }
            }
        }
        // Open 8-ribbed Victorian cupola dome (ty = 17..24, strictly 6-connected) + finial (ty = 25..26)
        for (int i = 0; i < 8; i++) {
            double ang = (Math.PI / 8.0) + i * (Math.PI / 4.0);
            int prevX = (int) Math.round(Math.cos(ang) * 9.0);
            int prevZ = (int) Math.round(Math.sin(ang) * 9.0);
            int prevY = 16;
            for (int s = 0; s <= 14; s++) {
                double t = s / 14.0;
                double r = 9.0 * Math.cos(t * Math.PI * 0.5);
                int x = (int) Math.round(Math.cos(ang) * r);
                int z = (int) Math.round(Math.sin(ang) * r);
                int y = 17 + (int) Math.round(7.5 * Math.sin(t * Math.PI * 0.5));
                Block blk = (s % 4 == 0) ? seaLantern : ((s % 2 == 0) ? smoothQuartz : sakuraRiuri);
                while (prevY != y) {
                    prevY += Integer.compare(y, prevY);
                    if (!b.has(prevX, prevY - CORE_TY, prevZ - CORE_CZ)) {
                        putBlock.accept(new int[]{prevX, prevY, prevZ}, blk);
                    }
                }
                while (prevX != x) {
                    prevX += Integer.compare(x, prevX);
                    if (!b.has(prevX, prevY - CORE_TY, prevZ - CORE_CZ)) {
                        putBlock.accept(new int[]{prevX, prevY, prevZ}, blk);
                    }
                }
                while (prevZ != z) {
                    prevZ += Integer.compare(z, prevZ);
                    if (!b.has(prevX, prevY - CORE_TY, prevZ - CORE_CZ)) {
                        putBlock.accept(new int[]{prevX, prevY, prevZ}, blk);
                    }
                }
            }
        }
        // Complete 6-connected sakura_riuri Cupola Glass Dome + ty=21 horizontal ring band (Option 8A + #4/#5)
        for (int cx = -9; cx <= 9; cx++) {
            for (int cz = -9; cz <= 9; cz++) {
                if (Math.hypot(cx, cz) > 9.15) continue;
                int yTop = cupolaTopY(cx, cz);
                int minNb = yTop;
                minNb = Math.min(minNb, cupolaTopY(cx - 1, cz));
                minNb = Math.min(minNb, cupolaTopY(cx + 1, cz));
                minNb = Math.min(minNb, cupolaTopY(cx, cz - 1));
                minNb = Math.min(minNb, cupolaTopY(cx, cz + 1));
                for (int ty = Math.max(17, minNb); ty <= yTop; ty++) {
                    if (!b.has(cx, ty - CORE_TY, cz - CORE_CZ)) {
                        if (ty == 21) {
                            putBlock.accept(new int[]{cx, ty, cz}, ((Math.abs(cx) + Math.abs(cz)) % 3 == 0) ? seaLantern : borderBlock);
                        } else {
                            putBlock.accept(new int[]{cx, ty, cz}, sakuraRiuri);
                        }
                    }
                }
            }
        }
        putBlock.accept(new int[]{0, 24, 0}, seaLantern);
        putBlock.accept(new int[]{0, 25, 0}, sakuraRiuri);
        putBlock.accept(new int[]{0, 26, 0}, borderBlock);

        // =====================================================================
        // 4. FOUR QUADRANT L-SHAPED PATTERN GALLERIES — EXACTLY 288 PATTERN SLOTS!
        //    Each quadrant: cx=±16, cz=±(6..14) [9×4=36] + cz=±16, cx=±(6..14) [9×4=36] = 72 slots
        // =====================================================================
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int k = 6; k <= 14; k++) {
                    for (int ty = 4; ty <= 7; ty++) {
                        b.set(sx * 16, ty - CORE_TY, sz * k - CORE_CZ, matcherPattern, ROLE_PATTERN_SLOT);
                        b.set(sx * k, ty - CORE_TY, sz * 16 - CORE_CZ, matcherPattern, ROLE_PATTERN_SLOT);
                    }
                    // Outer sakura hedge backing (|x|=17 or |z|=17) — 100% persistent cherry leaves (#3)
                    for (int ty = 4; ty <= 8; ty++) {
                        putState.accept(new int[]{sx * 17, ty, sz * k}, cherryLeaves);
                        putState.accept(new int[]{sx * k, ty, sz * 17}, cherryLeaves);
                    }
                    // Unified bottom quartz slab cornice cap atop gallery wall (ty = 8, #6)
                    putState.accept(new int[]{sx * 16, 8, sz * k}, quartzSlabBot);
                    putState.accept(new int[]{sx * k, 8, sz * 16}, quartzSlabBot);
                }

                // Gallery end pilasters & corner card-suit hub pillar (sx*16, ty=4..10, sz*16)
                int[][] posts = {
                        {sx * 16, sz * 5}, {sx * 16, sz * 15},
                        {sx * 5, sz * 16}, {sx * 15, sz * 16},
                        {sx * 16, sz * 16}
                };
                for (int[] p : posts) {
                    int px = p[0], pz = p[1];
                    boolean hub = (Math.abs(px) == 16 && Math.abs(pz) == 16);
                    int maxY = hub ? 10 : 8;
                    for (int ty = 4; ty <= maxY; ty++) {
                        if (ty == 4 || ty == maxY) {
                            putBlock.accept(new int[]{px, ty, pz}, hub ? borderBlock : seaLantern);
                        } else {
                            putState.accept(new int[]{px, ty, pz}, hub ? strippedCherryWood.defaultBlockState() : cherryLogY);
                        }
                    }
                    if (hub) {
                        putBlock.accept(new int[]{px, 11, pz}, sakuraBlock);
                        putBlock.accept(new int[]{px, 12, pz}, seaLantern);
                    }
                }
            }
        }

        // =====================================================================
        // 5. TWIN CURVING SAKURA TREES (block mode, thick 6-sided bark trunk + branches, inside dome!)
        //    Rooted at (±13, 4, +3) — clear of R=9.2 gazebo and ±16 galleries
        // =====================================================================
        BlockState cherryWood = strippedCherryWood.defaultBlockState();
        for (int sx : new int[]{-1, 1}) {
            // Broad root base on ty = 4 (3x3 core + 4 cardinal root flares) and ty = 5 (3x3 collar)
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (dx * dx + dz * dz <= 4) {
                        putState.accept(new int[]{sx * 13 + dx, 4, 3 + dz}, cherryWood);
                    }
                }
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    putState.accept(new int[]{sx * 13 + dx, 5, 3 + dz}, cherryWood);
                }
            }
            // Thick tapering curved main trunk (ty = 5..26, 6-sided stripped_cherry_wood -> no pale rings!)
            int prevX = sx * 13, prevZ = 3;
            for (int ty = 5; ty <= 26; ty++) {
                double u = (ty - 5.0) / 21.0;
                double cxF = sx * (13.0 + 1.3 * Math.sin(u * Math.PI) - 4.8 * u * u);
                double czF = 2.9 - 1.4 * u;
                double rTrunk = 1.45 - 0.78 * u;
                int tx = (int) Math.round(cxF);
                int tz = (int) Math.round(czF);
                // 6-connected spine anchored at previous (X, Z) on the new Y first
                putState.accept(new int[]{prevX, ty, prevZ}, cherryWood);
                while (prevX != tx) {
                    prevX += Integer.compare(tx, prevX);
                    putState.accept(new int[]{prevX, ty, prevZ}, cherryWood);
                }
                while (prevZ != tz) {
                    prevZ += Integer.compare(tz, prevZ);
                    putState.accept(new int[]{prevX, ty, prevZ}, cherryWood);
                }
                // Fill tapered circular cross-section clear of gazebo (R>=10.4) and pattern galleries
                int rCeil = (int) Math.ceil(rTrunk);
                for (int ox = -rCeil; ox <= rCeil; ox++) {
                    for (int oz = -rCeil; oz <= rCeil; oz++) {
                        int lx = tx + ox;
                        int lz = tz + oz;
                        double d2 = (lx - cxF) * (lx - cxF) + (lz - czF) * (lz - czF);
                        if (d2 > rTrunk * rTrunk) continue;
                        if (Math.hypot(lx, lz) < 10.4) continue;
                        if (Math.abs(lx) >= 15 && Math.abs(lz) >= 5) continue;
                        putState.accept(new int[]{lx, ty, lz}, cherryWood);
                    }
                }
            }

            // 3 6-connected wooden secondary branches per tree
            int[][] branchSpecs = {
                    {sx * 14, 16, 3, sx * 15, 22, 6},
                    {sx * 14, 17, 2, sx * 12, 25, -2},
                    {sx * 10, 23, 2, sx * 7,  29, 2}
            };
            for (int[] br : branchSpecs) {
                int bx = br[0], by = br[1], bz = br[2];
                putState.accept(new int[]{bx, by, bz}, cherryWood);
                for (int s = 1; s <= 16; s++) {
                    double frac = s / 16.0;
                    int nx = (int) Math.round(br[0] + (br[3] - br[0]) * frac);
                    int ny = (int) Math.round(br[1] + (br[4] - br[1]) * frac);
                    int nz = (int) Math.round(br[2] + (br[5] - br[2]) * frac);
                    while (by != ny) {
                        by += Integer.compare(ny, by);
                        putState.accept(new int[]{bx, by, bz}, cherryWood);
                    }
                    while (bx != nx) {
                        bx += Integer.compare(nx, bx);
                        putState.accept(new int[]{bx, by, bz}, cherryWood);
                    }
                    while (bz != nz) {
                        bz += Integer.compare(nz, bz);
                        putState.accept(new int[]{bx, by, bz}, cherryWood);
                    }
                    if (s <= 8) {
                        int tx_ = bx + sx;
                        if (Math.abs(tx_) < 22 && !(Math.abs(tx_) >= 15 && Math.abs(bz) >= 5)) {
                            putState.accept(new int[]{tx_, by, bz}, cherryWood);
                        }
                    }
                }
            }

            // Fuller 7-lobe sakura blossom canopy clouds (ty = 21..35, strictly <= domeY - 3!)
            int[][] canopyCenters = {
                    {sx * 15, 23, 6, 3},
                    {sx * 14, 24, -2, 3},
                    {sx * 13, 27, 3, 4},
                    {sx * 11, 29, -2, 3},
                    {sx * 11, 30, 2, 4},
                    {sx * 8,  32, 2, 4},
                    {sx * 6,  33, 1, 3}
            };
            for (int[] cc : canopyCenters) {
                int ox = cc[0], oy = cc[1], oz = cc[2], rad = cc[3];
                for (int dx = -rad; dx <= rad; dx++) {
                    for (int dy = -2; dy <= 2; dy++) {
                        for (int dz = -rad; dz <= rad; dz++) {
                            double e = (dx * dx + dz * dz) / (double) (rad * rad) + (dy * dy) / 4.5;
                            if (e > 1.0) continue;
                            int lx = ox + dx, ly = oy + dy, lz = oz + dz;
                            if (Math.abs(lx) >= 22 || Math.abs(lz) >= 22) continue;
                            if (ly > domeSurfaceY(lx, lz) - 3) continue; // strict clearance under barrier dome!
                            if (!b.has(lx, ly - CORE_TY, lz - CORE_CZ)) {
                                // 100% cherry leaves with hidden internal sea_lantern core (#3 — no sakura_block)
                                BlockState leaf = (e < 0.25 && dy == 0 && dx == 0 && dz == 0)
                                        ? seaLantern.defaultBlockState()
                                        : cherryLeaves;
                                putState.accept(new int[]{lx, ly, lz}, leaf);
                            }
                        }
                    }
                }
            }
        }

        // =====================================================================
        // 6. CORNER VICTORIAN TEA-GARDEN LANTERNS & SAKURA TOPIARY PARTERRES (Option M2)
        // =====================================================================
        Block sakuraPearlWall = ModBlocks.SAKURA_PEARL_WALL.get();
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                // Central Victorian garden streetlamp at (sx*20, ty=4..9, sz*20)
                int lx = sx * 20, lz = sz * 20;
                putBlock.accept(new int[]{lx, 4, lz}, borderBlock);
                putState.accept(new int[]{lx, 5, lz}, quartzPillarY);
                putBlock.accept(new int[]{lx, 6, lz}, sakuraPearlWall);
                putBlock.accept(new int[]{lx, 7, lz}, sakuraPearlWall);
                putBlock.accept(new int[]{lx, 8, lz}, seaLantern);
                putState.accept(new int[]{lx, 9, lz}, quartzSlabBot);

                // Twin sculpted round sakura topiary trees at (sx*18, sz*21) and (sx*21, sz*18)
                int[][] topiaries = {{sx * 18, sz * 21}, {sx * 21, sz * 18}};
                for (int[] tp : topiaries) {
                    int tx = tp[0], tz = tp[1];
                    putState.accept(new int[]{tx, 4, tz}, cherryWood);
                    int[][] cross = {{tx, tz}, {tx + 1, tz}, {tx - 1, tz}, {tx, tz + 1}, {tx, tz - 1}};
                    for (int[] c : cross) {
                        if (Math.abs(c[0]) <= 22 && Math.abs(c[1]) <= 22) {
                            putState.accept(new int[]{c[0], 5, c[1]}, cherryLeaves);
                        }
                    }
                    putState.accept(new int[]{tx, 6, tz}, cherryLeaves);
                }

                // Outer corner mini sakura topiary shrub at (sx*21, sz*21)
                int mx = sx * 21, mz = sz * 21;
                putBlock.accept(new int[]{mx, 4, mz}, borderBlock);
                putState.accept(new int[]{mx, 5, mz}, cherryLeaves);
            }
        }

        // =====================================================================
        // 7. 100% 6-CONNECTED WATERTIGHT BARRIER DOME & PERIMETER WALLS
        // =====================================================================
        // 7a. Perimeter walls (ty = 1 .. domeSurfaceY) with ONLY North entrance gate open
        for (int i = -HALF; i <= HALF; i++) {
            int ai = Math.abs(i);
            for (int side = 0; side < 4; side++) {
                int x = switch (side) {
                    case 0, 1 -> i;
                    case 2 -> -HALF;
                    default -> HALF;
                };
                int z = switch (side) {
                    case 0 -> -HALF;
                    case 1 -> HALF;
                    default -> i;
                };
                int yTop = domeSurfaceY(x, z);
                boolean isGatePillar = (side == 0 && ai == 4);
                for (int ty = 4; ty <= yTop; ty++) {
                    if (inNorthGate(x, ty, z)) {
                        continue;
                    }
                    if (side == 0 && ai <= 3 && ty == 12) {
                        putBlock.accept(new int[]{x, ty, z}, (ai == 0) ? seaLantern : borderBlock);
                    } else if (isGatePillar && ty <= 12) {
                        putBlock.accept(new int[]{x, ty, z}, (ty == 4 || ty == 12) ? borderBlock : quartzPillarY.getBlock());
                    } else {
                        putBlock.accept(new int[]{x, ty, z}, borderBarrier);
                    }
                }
                // Fill ty=1..3 perimeter solid (except gate threshold steps already placed)
                for (int ty = 1; ty <= 3; ty++) {
                    if (!b.has(x, ty - CORE_TY, z - CORE_CZ) && !inNorthGate(x, ty, z)) {
                        putBlock.accept(new int[]{x, ty, z}, borderBlock);
                    }
                }
            }
        }
        // 7b. Interior barrier dome ceiling bridged across 4 cardinal neighbors (ZERO diagonal pinholes!)
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                int yTop = domeSurfaceY(cx, cz);
                int minNb = yTop;
                if (cx > -HALF) minNb = Math.min(minNb, domeSurfaceY(cx - 1, cz));
                if (cx < HALF) minNb = Math.min(minNb, domeSurfaceY(cx + 1, cz));
                if (cz > -HALF) minNb = Math.min(minNb, domeSurfaceY(cx, cz - 1));
                if (cz < HALF) minNb = Math.min(minNb, domeSurfaceY(cx, cz + 1));
                for (int ty = minNb; ty <= yTop; ty++) {
                    if (!b.has(cx, ty - CORE_TY, cz - CORE_CZ)) {
                        putBlock.accept(new int[]{cx, ty, cz}, borderBarrier);
                    }
                }
            }
        }

        // =====================================================================
        // 8. RESERVED VFX AIR ZONE around floating teapot core (ty = 5..15)
        // =====================================================================
        MultiblockBlueprint.BlockMatcher matcherVfxAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.multiblock.expected.vfx_air")
        );
        for (int ty = 6; ty <= 15; ty++) {
            for (int cx = -4; cx <= 4; cx++) {
                for (int cz = -4; cz <= 4; cz++) {
                    if (!b.has(cx, ty - CORE_TY, cz - CORE_CZ)) {
                        b.set(cx, ty - CORE_TY, cz - CORE_CZ, matcherVfxAir, ROLE_VFX_AIR);
                    }
                }
            }
        }

        return b.build();
    }

    public static ValidationResult validate(Level level, BlockPos corePos, Direction facing) {
        MultiblockBlueprint blueprint = get();
        MultiblockBlueprint.ScanResult scan = blueprint.scanBlocks(level, corePos, facing);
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
                    Component.translatable("gui.sakuramemorial.wonderland.error.block_mismatch", coordStr, expected)
            );
        }

        List<BlockPos> allFunctionalUnits = new ArrayList<>(132);
        List<BlockPos> patternUnits = new ArrayList<>(EXPECTED_PATTERN_SLOTS);
        SakuraWonderlandTier speedTier = SakuraWonderlandTier.NONE;
        SakuraWonderlandTier parallelTier = SakuraWonderlandTier.NONE;
        SakuraWonderlandTier threadTier = SakuraWonderlandTier.NONE;
        boolean hasSpeed = false;
        boolean hasParallel = false;
        boolean hasThread = false;
        boolean hasUploadUnit = false;
        BlockPos linkUnitPos = null;
        BlockPos anchorUnitPos = null;

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int ox = corePos.getX();
        int oy = corePos.getY();
        int oz = corePos.getZ();

        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            String role = entry.role();
            if (ROLE_LINK_UNIT.equals(role)) {
                MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
                BlockPos wp = cursor.immutable();
                linkUnitPos = wp;
                allFunctionalUnits.add(wp);
                continue;
            }
            if (ROLE_ANCHOR_UNIT.equals(role)) {
                MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
                BlockPos wp = cursor.immutable();
                Block anchorBlk = level.getBlockState(wp).getBlock();
                if (anchorBlk instanceof SakuraWonderlandUnitBlock unitBlock) {
                    allFunctionalUnits.add(wp);
                    if (unitBlock.getUnitKind().getCategory() == SakuraWonderlandUnitKind.Category.ANCHOR) {
                        anchorUnitPos = wp;
                    }
                }
                continue;
            }
            if (!isUnitRole(role)) {
                continue;
            }

            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
            BlockPos wp = cursor.immutable();

            Block blk = level.getBlockState(wp).getBlock();
            if (!(blk instanceof SakuraWonderlandUnitBlock unitBlock)) {
                continue;
            }
            allFunctionalUnits.add(wp);
            SakuraWonderlandUnitKind kind = unitBlock.getUnitKind();
            switch (role) {
                case ROLE_FUNC_SLOT -> {
                    switch (kind.getCategory()) {
                        case SPEED -> {
                            if (hasSpeed) return duplicateFuncError(wp, blk);
                            hasSpeed = true;
                            speedTier = kind.getTier();
                        }
                        case PARALLEL -> {
                            if (hasParallel) return duplicateFuncError(wp, blk);
                            hasParallel = true;
                            parallelTier = kind.getTier();
                        }
                        case THREAD -> {
                            if (hasThread) return duplicateFuncError(wp, blk);
                            hasThread = true;
                            threadTier = kind.getTier();
                        }
                        case UPLOAD -> {
                            if (hasUploadUnit) return duplicateFuncError(wp, blk);
                            hasUploadUnit = true;
                        }
                        case LINK -> {
                            if (linkUnitPos != null) return duplicateFuncError(wp, blk);
                            linkUnitPos = wp;
                        }
                        case ANCHOR -> {
                            if (anchorUnitPos != null) return duplicateFuncError(wp, blk);
                            anchorUnitPos = wp;
                        }
                        default -> {
                        }
                    }
                }
                case ROLE_PATTERN_SLOT -> {
                    if (kind.getCategory() == SakuraWonderlandUnitKind.Category.PATTERN) {
                        patternUnits.add(wp);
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
                List.copyOf(allFunctionalUnits),
                List.copyOf(patternUnits),
                speedTier,
                parallelTier,
                threadTier,
                hasUploadUnit
        );
    }

    private static ValidationResult duplicateFuncError(BlockPos wp, Block block) {
        String coordStr = "[" + wp.getX() + ", " + wp.getY() + ", " + wp.getZ() + "]";
        return ValidationResult.invalid(
                wp,
                Component.translatable("gui.sakuramemorial.wonderland.error.duplicate_func", block.getName(), coordStr)
        );
    }

    private static boolean isUnitRole(String role) {
        return ROLE_FUNC_SLOT.equals(role) || ROLE_PATTERN_SLOT.equals(role);
    }

    /**
     * Generates the complete default block placement map in template space ({@code 47 × 48 × 47}).
     */
    public static Map<BlockPos, BlockState> buildDefaultTemplateBlocks() {
        MultiblockBlueprint blueprint = get();
        BlockPos min = blueprint.getMinLocal();
        Map<BlockPos, BlockState> out = new LinkedHashMap<>();

        boolean[] placedQuadrantPattern = new boolean[4];

        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            BlockPos local = entry.localOffset();
            BlockPos tPos = local.subtract(min);
            String role = entry.role();

            if (ROLE_VFX_AIR.equals(role)) {
                out.put(tPos, Blocks.AIR.defaultBlockState());
                continue;
            }

            BlockState state = entry.matcher().canonicalState();
            switch (role) {
                case ROLE_FUNC_SLOT -> {
                    int lx = local.getX();
                    int lz = local.getZ();
                    if (lx == 0 && lz == -4) {
                        state = ModBlocks.SAKURA_WONDERLAND_SPEED_UNIT_MIRACLE.get().defaultBlockState();
                    } else if (lx == 4 && lz == 0) {
                        state = ModBlocks.SAKURA_WONDERLAND_PARALLEL_UNIT_MIRACLE.get().defaultBlockState();
                    } else if (lx == 0 && lz == 4) {
                        state = ModBlocks.SAKURA_WONDERLAND_THREAD_UNIT_MIRACLE.get().defaultBlockState();
                    } else if (lx == -4 && lz == 0) {
                        state = ModBlocks.SAKURA_WONDERLAND_UPLOAD_UNIT.get().defaultBlockState();
                    } else if (lx == 3 && lz == -3) {
                        state = ModBlocks.SAKURA_WONDERLAND_LINK_UNIT.get().defaultBlockState();
                    } else if (lx == -3 && lz == -3) {
                        state = ModBlocks.SAKURA_WONDERLAND_ANCHOR_UNIT.get().defaultBlockState();
                    } else {
                        state = ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get().defaultBlockState();
                    }
                }
                case ROLE_PATTERN_SLOT -> {
                    int qIdx = (local.getX() >= 0 ? 1 : 0) + (local.getZ() >= 0 ? 2 : 0);
                    int ty = local.getY() + CORE_TY;
                    if (ty == 4 && !placedQuadrantPattern[qIdx]) {
                        state = ModBlocks.SAKURA_WONDERLAND_PATTERN_UNIT.get().defaultBlockState();
                        placedQuadrantPattern[qIdx] = true;
                    }
                }
                default -> {
                }
            }
            out.put(tPos, state);
        }
        return out;
    }
}
