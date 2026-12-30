package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.block.AstralSpireControllerBlock;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
 * Canonical 4-direction rotatable multiblock blueprint and runtime validator for the endgame landmark
 * <b>Astral Convergence Spire</b> (星界聚能塔 — 47×80×47 Dyson-Cage &amp; Solar-Corona Halberd Spire):
 * <ul>
 *   <li>Exact dimensions: <b>47 wide (X: -23..+23) × 80 high (Y: 0..79) × 47 deep (Z: -23..+23)</b>,
 *       exported as two stacked vanilla-legal {@code .nbt} templates ({@code astral_convergence_spire_lower.nbt}
 *       47×48×47 + {@code astral_convergence_spire_upper.nbt} 47×32×47).</li>
 *   <li>1F Central Star-Abyss Control Monolith ({@code cz=6, cx=-1..+1, ty=2..4}): Controller at {@code (0, 3, 6)}
 *       surrounded by 8 interchangeable core functional slots (Link / Anchor / Upload / Download / Coolant / Blank).</li>
 *   <li>1F Four-Quadrant Vaulted Capacitor &amp; Fuel Cloisters ({@code 4 × 2 × 10×3 = 240} shared slots):
 *       AE/FE Energy Cells, Solid/Fluid/Chemical Fuel Units, or Blank Units — 100% ground-walkable without flying!</li>
 *   <li>4 sweeping inward-curving Halberd Confinement Pillars with Sakura-Cyan Riuri conduits cradling a
 *       mid-atrium Golden Dyson Astrolabe Star ({@code ty=36}) and an apex Black Solar-Eclipse &amp; Corona Crown ({@code ty=75}).</li>
 * </ul>
 */
public final class AstralSpireBlueprint {

    public static final String ROLE_STRUCTURE = "structure";
    public static final String ROLE_CONTROLLER = "controller";
    public static final String ROLE_CORE_FUNC = "core_func";
    public static final String ROLE_LINK_UNIT = "link_unit";
    public static final String ROLE_ANCHOR_UNIT = "anchor_unit";
    public static final String ROLE_BACK_CELL = "back_cell";
    public static final String ROLE_BACK_COOLANT = "back_coolant";
    public static final String ROLE_SIDE_WALL = "side_wall";
    public static final String ROLE_CORE_AIR = "core_air";

    public static final int SIZE = 47;
    public static final int HEIGHT = 80;
    public static final int LOWER_NBT_HEIGHT = 48;
    public static final int UPPER_NBT_HEIGHT = 32;
    public static final int HALF = 23;
    public static final int TOTAL_CELL_WALL_SLOTS = 240;

    /** Template Y of the controller (1F Star-Compass plaza top is ty=1; monolith rows ty=2..4, controller at ty=3). */
    public static final int CONTROLLER_TY = 3;
    /** Template Z of the controller along the sanctuary axis (facing -Z across the Sunken Star-Abyss Forge Pit). */
    public static final int CONTROLLER_CZ = 6;

    /** Preserved pre-rework 25×59×25 rocket origin used strictly by Dreamwand one-click dismantle. */
    private static final int OLD_V1_CONTROLLER_TY = 33;
    private static final int OLD_V1_CONTROLLER_CZ = 7;

    /** Local offset from controller (0,0,0) to the Dyson Star centerpiece (cx=0, ty=36, cz=0). */
    public static final BlockPos CORE_CENTER_LOCAL = new BlockPos(0, 36 - CONTROLLER_TY, -CONTROLLER_CZ);
    /** Local offset from controller (0,0,0) to 1 block directly above the Eclipse Crown apex (cx=0, ty=80, cz=0). */
    public static final BlockPos APEX_ABOVE_LOCAL = new BlockPos(0, 80 - CONTROLLER_TY, -CONTROLLER_CZ);
    /** Local offset from controller (0,0,0) to the Sunken Star-Abyss Forge Pit base (cx=0, ty=1, cz=0). */
    public static final BlockPos THRUSTER_NOZZLE_LOCAL = new BlockPos(0, 1 - CONTROLLER_TY, -CONTROLLER_CZ);

    /** Canonical 8 core functional unit slots immediately surrounding the controller at (0, 3, 6). */
    public static final int[][] CORE_FUNC_OFFSETS = {
            {-1, 2, 6}, {0, 2, 6}, {1, 2, 6},
            {-1, 3, 6},            {1, 3, 6},
            {-1, 4, 6}, {0, 4, 6}, {1, 4, 6}
    };

    /** Cloister cell/fuel slot metadata for 3D dynamic plaque placement (canonical plaque faces -Z at yaw=0°). */
    public record CellSlotInfo(int cx, int ty, int cz, float inwardYawDeg) {
    }

    private static volatile List<CellSlotInfo> cachedCellWallSlots;

    public static List<CellSlotInfo> getCellWallSlots() {
        List<CellSlotInfo> list = cachedCellWallSlots;
        if (list == null) {
            List<CellSlotInfo> built = new ArrayList<>(TOTAL_CELL_WALL_SLOTS);
            int[] rows = {2, 3, 4};
            for (int sx : new int[]{-1, 1}) {
                for (int sz : new int[]{-1, 1}) {
                    float yawA = sx > 0 ? 90.0F : -90.0F;
                    for (int ty : rows) {
                        for (int dz = 6; dz <= 15; dz++) {
                            built.add(new CellSlotInfo(sx * 17, ty, sz * dz, yawA));
                        }
                    }
                    float yawB = sz > 0 ? 0.0F : 180.0F;
                    for (int ty : rows) {
                        for (int dx = 6; dx <= 15; dx++) {
                            built.add(new CellSlotInfo(sx * dx, ty, sz * 17, yawB));
                        }
                    }
                }
            }
            list = List.copyOf(built);
            cachedCellWallSlots = list;
        }
        return list;
    }

    public record ValidationResult(
            MultiblockBlueprint.Status status,
            @Nullable BlockPos failedWorldPos,
            @Nullable Component failureReason,
            List<BlockPos> aeCellPositions,
            List<BlockPos> feCellPositions,
            List<BlockPos> coolantUnitPositions,
            List<BlockPos> solidFuelPositions,
            List<BlockPos> fluidFuelPositions,
            List<BlockPos> chemicalFuelPositions,
            List<BlockPos> downloadUnitPositions,
            List<BlockPos> uploadUnitPositions,
            List<BlockPos> allFunctionalWallPositions,
            @Nullable BlockPos linkUnitPos,
            @Nullable BlockPos anchorUnitPos,
            boolean aeHasGenesis,
            boolean feHasGenesis
    ) {
        public static ValidationResult unloaded() {
            return new ValidationResult(MultiblockBlueprint.Status.UNLOADED, null, null,
                    List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), null, null,
                    false, false);
        }

        public static ValidationResult invalid(@Nullable BlockPos pos, Component reason) {
            return new ValidationResult(MultiblockBlueprint.Status.INVALID, pos, reason,
                    List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), List.of(), null, null,
                    false, false);
        }
    }

    private static volatile MultiblockBlueprint cachedBlueprint;
    private static volatile MultiblockBlueprint cachedLegacyV3SpireBlueprint;
    private static volatile MultiblockBlueprint cachedLegacyV2DraftBlueprint;
    private static volatile MultiblockBlueprint cachedLegacyV1RocketBlueprint;
    private static volatile Set<Block> cachedWallCtmBlocks;

    private AstralSpireBlueprint() {
    }

    public static MultiblockBlueprint get() {
        MultiblockBlueprint bp = cachedBlueprint;
        if (bp == null) {
            synchronized (AstralSpireBlueprint.class) {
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
     * Preserved pre-rework 25×59×25 rocket blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV1RocketBlueprint() {
        MultiblockBlueprint bp = cachedLegacyV1RocketBlueprint;
        if (bp == null) {
            synchronized (AstralSpireBlueprint.class) {
                bp = cachedLegacyV1RocketBlueprint;
                if (bp == null) {
                    bp = buildLegacyV1RocketBlueprint();
                    cachedLegacyV1RocketBlueprint = bp;
                }
            }
        }
        return bp;
    }

    /**
     * Preserved v2 draft 47x80x47 blueprint used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV2DraftBlueprint() {
        MultiblockBlueprint bp = cachedLegacyV2DraftBlueprint;
        if (bp == null) {
            synchronized (AstralSpireBlueprint.class) {
                bp = cachedLegacyV2DraftBlueprint;
                if (bp == null) {
                    bp = buildLegacyV2DraftBlueprint();
                    cachedLegacyV2DraftBlueprint = bp;
                }
            }
        }
        return bp;
    }

    /**
     * Preserved v3 47x80x47 blueprint (pre-24-casing/3A/4A/skylight update) used strictly by Dreamwand one-click dismantle.
     */
    public static MultiblockBlueprint getLegacyV3SpireBlueprint() {
        MultiblockBlueprint bp = cachedLegacyV3SpireBlueprint;
        if (bp == null) {
            synchronized (AstralSpireBlueprint.class) {
                bp = cachedLegacyV3SpireBlueprint;
                if (bp == null) {
                    bp = buildLegacyV3SpireBlueprint();
                    cachedLegacyV3SpireBlueprint = bp;
                }
            }
        }
        return bp;
    }

    public static List<MultiblockBlueprint> getLegacyBlueprints() {
        return List.of(getLegacyV3SpireBlueprint(), getLegacyV2DraftBlueprint(), getLegacyV1RocketBlueprint());
    }

    public static Set<Block> getWallCtmBlockSet() {
        Set<Block> set = cachedWallCtmBlocks;
        if (set == null) {
            Set<Block> built = new LinkedHashSet<>();
            built.add(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get());
            for (AstralSpireUnitKind kind : AstralSpireUnitKind.values()) {
                Block b = kind.getBlockOrNull();
                if (b != null) {
                    built.add(b);
                }
            }
            for (AstralSpireCellTier tier : AstralSpireCellTier.values()) {
                built.add(tier.getBlock());
            }
            set = Set.copyOf(built);
            cachedWallCtmBlocks = set;
        }
        return set;
    }

    private static Block resolveExternalBlock(String id, Block fallback) {
        Block block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
        return block == Blocks.AIR ? fallback : block;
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

    private static final double[][] HALBERD_CURVE = {
            {9.0, 15.5},
            {12.0, 14.5},
            {22.0, 13.0},
            {35.5, 11.3},
            {43.0, 10.3},
            {51.0, 7.5},
            {57.0, 2.9}
    };

    /** Shared analytical centerline D(y) for the four inward-curving Halberd Pillars. */
    public static double halberdD(double y) {
        if (y <= HALBERD_CURVE[0][0]) {
            return HALBERD_CURVE[0][1];
        }
        for (int i = 0; i < HALBERD_CURVE.length - 1; i++) {
            double y0 = HALBERD_CURVE[i][0], d0 = HALBERD_CURVE[i][1];
            double y1 = HALBERD_CURVE[i + 1][0], d1 = HALBERD_CURVE[i + 1][1];
            if (y <= y1) {
                double t = (y - y0) / (y1 - y0);
                return d0 + (d1 - d0) * t;
            }
        }
        return HALBERD_CURVE[HALBERD_CURVE.length - 1][1];
    }

    private static final double[][] CRADLE_CURVE = {
            {58.5, 3.10},
            {63.0, 2.40},
            {67.5, 2.05},
            {72.0, 2.45},
            {76.5, 2.95}
    };

    /** Shared analytical centerline D(y) for the four S-curve golden cradle prongs. */
    public static double cradleD(double y) {
        if (y <= CRADLE_CURVE[0][0]) {
            return CRADLE_CURVE[0][1];
        }
        for (int i = 0; i < CRADLE_CURVE.length - 1; i++) {
            double y0 = CRADLE_CURVE[i][0], d0 = CRADLE_CURVE[i][1];
            double y1 = CRADLE_CURVE[i + 1][0], d1 = CRADLE_CURVE[i + 1][1];
            if (y <= y1) {
                double t = (y - y0) / (y1 - y0);
                return d0 + (d1 - d0) * t;
            }
        }
        return CRADLE_CURVE[CRADLE_CURVE.length - 1][1];
    }

    private static boolean inSpireGround(int cx, int cz) {
        int ax = Math.abs(cx);
        int az = Math.abs(cz);
        return (ax <= 19 && az <= 19 && ax + az <= 35)
                || (ax <= 4 && az >= 20 && az <= 23)
                || (az <= 4 && ax >= 20 && ax <= 23);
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
        Block casing = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get();
        Block controller = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get();
        Block blankUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get();
        Block coolantUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_COOLANT_UNIT.get();
        Block solidFuelUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_SOLID_FUEL_UNIT.get();
        Block fluidFuelUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FLUID_FUEL_UNIT.get();
        @Nullable Block chemFuelUnit = AstralSpireUnitKind.CHEMICAL_FUEL.getBlockOrNull();
        Block downloadUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_DOWNLOAD_UNIT.get();
        Block uploadUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_UPLOAD_UNIT.get();
        Block linkUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_ANCHOR_UNIT.get();

        Block skyStoneBrick = resolveExternalBlock("ae2:sky_stone_brick", Blocks.DEEPSLATE_BRICKS);
        Block smoothSkyStone = resolveExternalBlock("ae2:smooth_sky_stone_block", Blocks.POLISHED_DEEPSLATE);

        Block smoothQuartz = Blocks.SMOOTH_QUARTZ;
        Block chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK;
        Block calcite = Blocks.CALCITE;
        Block deepslateBricks = Blocks.DEEPSLATE_BRICKS;
        Block astralBlock = ModBlocks.ASTRAL_BLOCK.get();
        Block enlightenedAstral = ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get();
        Block astralPillar = ModBlocks.ASTRAL_PILLAR.get();
        Block galvCrystal = ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get();
        Block galvPearl = ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get();
        Block memorialBlock = ModBlocks.SAKURA_MEMORIAL_BLOCK.get();
        Block memorialRiuri = ModBlocks.SAKURA_MEMORIAL_RIURI.get();

        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState astralPillarY = astralPillar.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState slabBot = slab(SlabType.BOTTOM);

        Set<Block> coreFuncAllowed = new LinkedHashSet<>();
        coreFuncAllowed.add(blankUnit);
        coreFuncAllowed.add(linkUnit);
        coreFuncAllowed.add(anchorUnit);
        coreFuncAllowed.add(uploadUnit);
        coreFuncAllowed.add(downloadUnit);
        coreFuncAllowed.add(coolantUnit);

        Set<Block> cellOrFuelAllowed = new LinkedHashSet<>();
        cellOrFuelAllowed.add(blankUnit);
        for (AstralSpireCellTier tier : AstralSpireCellTier.values()) {
            cellOrFuelAllowed.add(tier.getBlock());
        }
        cellOrFuelAllowed.add(solidFuelUnit);
        cellOrFuelAllowed.add(fluidFuelUnit);
        if (chemFuelUnit != null) {
            cellOrFuelAllowed.add(chemFuelUnit);
        }

        MultiblockBlueprint.BlockMatcher matcherCoreFunc = MultiblockBlueprint.BlockMatcher.anyOf(
                coreFuncAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.back_coolant")
        );
        MultiblockBlueprint.BlockMatcher matcherSideWall = MultiblockBlueprint.BlockMatcher.anyOf(
                cellOrFuelAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.side_wall")
        );
        MultiblockBlueprint.BlockMatcher matcherCoreAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.core_air")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("astral_convergence_spire");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // SECTION 1: GROUND FOUNDATION (ty = 0)
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inSpireGround(cx, cz)) continue;
                double r = Math.hypot(cx, cz);
                if (r <= 1.5) {
                    putBlock.accept(new int[]{cx, 0, cz}, memorialBlock);
                } else if (r <= 3.4) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((cx + cz) & 1) == 0 ? enlightenedAstral : galvCrystal);
                } else {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // SECTION 2: WALKABLE STAR-COMPASS PLAZA (ty = 1, 0 glass!) & 4 CARDINAL 2-STEP PORTALS
        for (int cx = -19; cx <= 19; cx++) {
            for (int cz = -19; cz <= 19; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (ax + az > 35) continue;
                double r = Math.hypot(cx, cz);
                if (r <= 3.3) continue;
                if (r <= 4.5) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : casing);
                    putState.accept(new int[]{cx, 2, cz}, slabBot);
                } else if (ax == 0 || az == 0 || ax == az) {
                    boolean node = (ax % 4 == 0 && az % 4 == 0) && r <= 16.5;
                    putBlock.accept(new int[]{cx, 1, cz}, node ? enlightenedAstral : (r <= 11.5 ? chiseledQuartz : galvPearl));
                } else if (Math.abs(r - 9.5) < 0.55) {
                    putBlock.accept(new int[]{cx, 1, cz}, astralBlock);
                } else if (ax == 19 || az == 19 || ax + az >= 33) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                } else {
                    int tx = Math.floorDiv(cx + 1, 2);
                    int tz = Math.floorDiv(cz + 1, 2);
                    putBlock.accept(new int[]{cx, 1, cz}, ((tx + tz) & 1) == 0 ? smoothQuartz : (Math.abs(tx - tz) % 2 == 0 ? calcite : smoothSkyStone));
                }
            }
        }

        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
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
                int wallTop = step + 1;
                for (int s : new int[]{-4, 4}) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= wallTop; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, ty == wallTop ? enlightenedAstral : casing);
                    }
                }
            }
            for (int dist = 20; dist <= 21; dist++) {
                for (int w = -3; w <= 3; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    putBlock.accept(new int[]{x, 0, z}, casing);
                    putBlock.accept(new int[]{x, 1, z}, w == 0 ? enlightenedAstral : (Math.abs(w) == 3 ? astralBlock : smoothQuartz));
                }
            }
            // Portal Jamb Piers (4A: full ty = 0..8 across dist = 19..21, zero step-down notch!)
            for (int s : new int[]{-4, 4}) {
                for (int dist = 19; dist <= 21; dist++) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= 8; ty++) {
                        if (dist == 20 && ty >= 2 && ty <= 6) {
                            putState.accept(new int[]{x, ty, z}, pillarY);
                        } else if (ty == 1 || ty == 8) {
                            putBlock.accept(new int[]{x, ty, z}, enlightenedAstral);
                        } else {
                            putBlock.accept(new int[]{x, ty, z}, casing);
                        }
                    }
                }
            }
            // Grand Portal Arch Hood strictly at dist = 20..21 (1:1 aligned with 3D hood!)
            for (int dist = 20; dist <= 21; dist++) {
                for (int w = -4; w <= 4; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    if (Math.abs(w) == 3) {
                        putBlock.accept(new int[]{x, 7, z}, smoothQuartz);
                    }
                    putBlock.accept(new int[]{x, 8, z}, w == 0 ? enlightenedAstral : (Math.abs(w) <= 2 ? smoothQuartz : casing));
                    if (Math.abs(w) <= 1) {
                        putState.accept(new int[]{x, 9, z}, slabBot);
                    }
                }
            }
        }

        // SECTION 3: 1F CENTRAL 3x3 CORE CONTROL MONOLITH (cz = 6, cx = -2..2, ty = 2..5)
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(AstralSpireControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        for (int[] off : CORE_FUNC_OFFSETS) {
            b.set(off[0], off[1] - CONTROLLER_TY, off[2] - CONTROLLER_CZ, matcherCoreFunc, ROLE_CORE_FUNC);
        }
        for (int sx : new int[]{-2, 2}) {
            for (int ty = 2; ty <= 4; ty++) {
                putState.accept(new int[]{sx, ty, 6}, astralPillarY);
            }
            putBlock.accept(new int[]{sx, 5, 6}, enlightenedAstral);
        }
        putBlock.accept(new int[]{-1, 5, 6}, smoothQuartz);
        putBlock.accept(new int[]{0, 5, 6}, memorialBlock);
        putBlock.accept(new int[]{1, 5, 6}, smoothQuartz);
        for (int cx = -1; cx <= 1; cx++) {
            putState.accept(new int[]{cx, 6, 6}, slabBot);
        }

        // SECTION 4: FOUR-QUADRANT VAULTED CAPACITOR & FUEL CLOISTERS (4 x 60 = 240 SLOTS)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int d = 5; d <= 16; d++) {
                    for (int ty = 1; ty <= 6; ty++) {
                        Block outer = (ty == 1 || ty == 6) ? casing
                                : (ty == 4 && d % 3 == 2 ? enlightenedAstral : (d % 3 == 2 ? smoothQuartz : skyStoneBrick));
                        Block back = (ty == 1 || ty == 6) ? casing : deepslateBricks;
                        putBlock.accept(new int[]{sx * 19, ty, sz * d}, outer);
                        putBlock.accept(new int[]{sx * d, ty, sz * 19}, outer);
                        putBlock.accept(new int[]{sx * 18, ty, sz * d}, back);
                        putBlock.accept(new int[]{sx * d, ty, sz * 18}, back);
                    }
                }
                for (int d = 5; d <= 16; d++) {
                    boolean pier = (d == 5 || d == 16);
                    for (int ty = 1; ty <= 6; ty++) {
                        if (pier || ty == 1 || ty == 5 || ty == 6) {
                            Block blk = (ty == 5) ? enlightenedAstral
                                    : (pier && ty == 3 ? galvPearl : casing);
                            putBlock.accept(new int[]{sx * 17, ty, sz * d}, blk);
                            putBlock.accept(new int[]{sx * d, ty, sz * 17}, blk);
                        }
                    }
                }
                for (int span = 14; span <= 18; span++) {
                    for (int ty = 1; ty <= 6; ty++) {
                        Block blk = (span == 16 && (ty == 3 || ty == 4)) ? memorialRiuri
                                : ((ty == 1 || ty == 6) ? casing : smoothQuartz);
                        putBlock.accept(new int[]{sx * span, ty, sz * 5}, blk);
                        putBlock.accept(new int[]{sx * 5, ty, sz * span}, blk);
                    }
                }
                for (int d = 5; d <= 14; d++) {
                    boolean col = (d == 5 || d == 8 || d == 11 || d == 14);
                    if (col) {
                        putBlock.accept(new int[]{sx * 14, 2, sz * d}, casing);
                        putState.accept(new int[]{sx * 14, 3, sz * d}, pillarY);
                        putState.accept(new int[]{sx * 14, 4, sz * d}, pillarY);
                        putBlock.accept(new int[]{sx * d, 2, sz * 14}, casing);
                        putState.accept(new int[]{sx * d, 3, sz * 14}, pillarY);
                        putState.accept(new int[]{sx * d, 4, sz * 14}, pillarY);
                    }
                    putBlock.accept(new int[]{sx * 14, 5, sz * d}, smoothQuartz);
                    putBlock.accept(new int[]{sx * 14, 6, sz * d}, d % 3 == 2 ? enlightenedAstral : casing);
                    putBlock.accept(new int[]{sx * d, 5, sz * 14}, smoothQuartz);
                    putBlock.accept(new int[]{sx * d, 6, sz * 14}, d % 3 == 2 ? enlightenedAstral : casing);
                }
                // Single-layer cloister roof at ty = 7 (zero floating ty = 8 blocks!)
                for (int ax = 5; ax <= 19; ax++) {
                    for (int az = 5; az <= 19; az++) {
                        if (ax + az > 35) continue;
                        if (ax < 14 && az < 14) continue;
                        if (ax >= 16 && az >= 16) continue; // Corner Bastion occupies ax,az >= 16
                        boolean onEave = ((ax == 14 && az <= 14) || (az == 14 && ax <= 14)
                                || ax == 19 || az == 19 || ax == 5 || az == 5 || ax + az == 35);
                        if (onEave) {
                            putState.accept(new int[]{sx * ax, 7, sz * az}, slabBot);
                        } else if ((ax >= 15 || az >= 15) && ax <= 18 && az <= 18 && ax >= 6 && az >= 6 && ax + az <= 34) {
                            boolean skylight = ((ax == 16 || ax == 17) && az <= 15)
                                    || ((az == 16 || az == 17) && ax <= 15);
                            Block blk = skylight
                                    ? memorialRiuri
                                    : (((ax + az) % 3 == 0) ? enlightenedAstral : smoothSkyStone);
                            putBlock.accept(new int[]{sx * ax, 7, sz * az}, blk);
                        }
                    }
                }
            }
        }
        for (CellSlotInfo slot : getCellWallSlots()) {
            b.set(slot.cx(), slot.ty() - CONTROLLER_TY, slot.cz() - CONTROLLER_CZ, matcherSideWall, ROLE_SIDE_WALL);
        }

        // SECTION 5: FOUR INWARD-CURVING HALBERD PILLARS + DYSON COLLAR + ECLIPSE CROWN (ty = 1..79)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                // Grounded Corner Bastion Base (ax, az in {16,17,18}, ax+az <= 35 -> zero conflict with d=6..15 slots!)
                for (int ty = 1; ty <= 8; ty++) {
                    for (int ax = 16; ax <= 18; ax++) {
                        for (int az = 16; az <= 18; az++) {
                            if (ax + az > 35) continue;
                            Block blk = (ty == 1 || ty == 8) ? casing
                                    : ((ax == 16 && az == 16) ? enlightenedAstral : (ty % 3 == 0 ? skyStoneBrick : smoothQuartz));
                            putBlock.accept(new int[]{sx * ax, ty, sz * az}, blk);
                        }
                    }
                }
                // Transition Plinth (ty = 9..10)
                for (int ax = 15; ax <= 17; ax++) {
                    for (int az = 15; az <= 17; az++) {
                        if (ax + az > 33) continue;
                        Block blk = (ax == 15 && az == 15) ? enlightenedAstral
                                : ((ax == 17 || az == 17) ? skyStoneBrick : smoothQuartz);
                        putBlock.accept(new int[]{sx * ax, 9, sz * az}, blk);
                    }
                }
                for (int ax = 15; ax <= 16; ax++) {
                    for (int az = 15; az <= 16; az++) {
                        Block blk = (ax == 15 && az == 15) ? enlightenedAstral
                                : ((ax == 16 && az == 16) ? skyStoneBrick : smoothQuartz);
                        putBlock.accept(new int[]{sx * ax, 10, sz * az}, blk);
                    }
                }
                // Main Sweeping Halberd Pillar following shared analytical halberdD(y) (6-connected, NO putLine6!)
                int dPrev = 15;
                for (int ty = 11; ty <= 57; ty++) {
                    double dExact = halberdD(ty + 0.5);
                    int d = (int) Math.round(dExact);
                    putBlock.accept(new int[]{sx * d, ty, sz * d}, ty % 5 == 0 ? enlightenedAstral : smoothQuartz);
                    if (d != dPrev) {
                        Block stepBlk = (ty % 3 == 0) ? skyStoneBrick : smoothQuartz;
                        putBlock.accept(new int[]{sx * dPrev, ty, sz * dPrev}, stepBlk);
                        putBlock.accept(new int[]{sx * dPrev, ty, sz * d}, stepBlk);
                        putBlock.accept(new int[]{sx * d, ty, sz * dPrev}, stepBlk);
                    } else if (ty <= 44) {
                        if (dExact >= d) {
                            Block armor = (ty % 3 == 0) ? memorialRiuri : skyStoneBrick;
                            putBlock.accept(new int[]{sx * (d + 1), ty, sz * d}, armor);
                            putBlock.accept(new int[]{sx * d, ty, sz * (d + 1)}, armor);
                        } else {
                            Block conduit = (ty % 2 == 0) ? memorialRiuri : galvCrystal;
                            putBlock.accept(new int[]{sx * (d - 1), ty, sz * d}, conduit);
                            putBlock.accept(new int[]{sx * d, ty, sz * (d - 1)}, conduit);
                        }
                    }
                    dPrev = d;
                }
                // Outer Halberd Wing-Blade Fin (ty = 31..49, clean 6-connected staircase, NO putLine6!)
                for (int ty = 31; ty <= 33; ty++) {
                    putBlock.accept(new int[]{sx * 12, ty, sz * 12}, skyStoneBrick);
                }
                putBlock.accept(new int[]{sx * 13, 33, sz * 12}, smoothQuartz);
                putBlock.accept(new int[]{sx * 12, 33, sz * 13}, smoothQuartz);
                putBlock.accept(new int[]{sx * 13, 33, sz * 13}, smoothQuartz);
                for (int ty = 34; ty <= 38; ty++) {
                    putBlock.accept(new int[]{sx * 13, ty, sz * 13}, ty % 3 == 0 ? galvPearl : smoothQuartz);
                }
                putBlock.accept(new int[]{sx * 14, 38, sz * 13}, smoothQuartz);
                putBlock.accept(new int[]{sx * 13, 38, sz * 14}, smoothQuartz);
                putBlock.accept(new int[]{sx * 14, 38, sz * 14}, smoothQuartz);
                for (int ty = 39; ty <= 49; ty++) {
                    putBlock.accept(new int[]{sx * 14, ty, sz * 14},
                            ty >= 48 ? enlightenedAstral : (ty % 2 == 0 ? smoothQuartz : skyStoneBrick));
                }
                // 3A: S-curve Golden Cradle Prongs (ty = 59..77) following analytical cradleD(y)
                int cPrev = 3;
                for (int ty = 59; ty <= 77; ty++) {
                    int d = (int) Math.round(cradleD(ty + 0.5));
                    Block blk = (ty == 59 || ty == 67 || ty == 77) ? enlightenedAstral
                            : ((ty % 2 == 0) ? smoothQuartz : galvPearl);
                    putBlock.accept(new int[]{sx * d, ty, sz * d}, blk);
                    if (d != cPrev) {
                        Block stepBlk = (ty % 2 == 0) ? smoothQuartz : galvPearl;
                        putBlock.accept(new int[]{sx * cPrev, ty, sz * cPrev}, stepBlk);
                        putBlock.accept(new int[]{sx * cPrev, ty, sz * d}, stepBlk);
                        putBlock.accept(new int[]{sx * d, ty, sz * cPrev}, stepBlk);
                    }
                    cPrev = d;
                }
                // Brackets connecting Cradle Prongs directly into Apex Horizontal Corona Ring at ty = 77
                putBlock.accept(new int[]{sx * 2, 77, sz * 3}, galvPearl);
                putBlock.accept(new int[]{sx * 3, 77, sz * 2}, galvPearl);
            }
        }

        // Mid-Tower Equatorial Dyson-Suspension Collar (ty = 35..36)
        for (int cx = -17; cx <= 17; cx++) {
            for (int cz = -17; cz <= 17; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 14.6 || r > 16.3) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                putBlock.accept(new int[]{cx, 35, cz}, (ax == 0 || az == 0 || ax == az) ? casing : smoothSkyStone);
                putBlock.accept(new int[]{cx, 36, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : galvCrystal);
            }
        }

        // Upper Confinement Crown Collar (ty = 56..58)
        for (int cx = -5; cx <= 5; cx++) {
            for (int cz = -5; cz <= 5; cz++) {
                if (Math.abs(cx) <= 1 && Math.abs(cz) <= 1) continue;
                double r = Math.hypot(cx, cz);
                if (r < 2.6 || r > 4.5) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                putBlock.accept(new int[]{cx, 56, cz}, casing);
                putBlock.accept(new int[]{cx, 57, cz}, smoothQuartz);
                putBlock.accept(new int[]{cx, 58, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : galvPearl);
            }
        }

        // Apex Horizontal Golden Corona Halo Ring (ty = 77) + 4 Cardinal Spokes
        for (int cx = -5; cx <= 5; cx++) {
            for (int cz = -5; cz <= 5; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 3.3 || r > 4.5) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                putBlock.accept(new int[]{cx, 77, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : galvPearl);
            }
        }
        for (int[] sp : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}, {3, 0}, {-3, 0}, {0, 3}, {0, -3}}) {
            putBlock.accept(new int[]{sp[0], 77, sp[1]}, enlightenedAstral);
        }

        // Black Solar-Eclipse Sphere (ty = 75..79, centered at (0, 77, 0), R = 2.05)
        for (int ty = 75; ty <= 79; ty++) {
            for (int cx = -2; cx <= 2; cx++) {
                for (int cz = -2; cz <= 2; cz++) {
                    double d = Math.sqrt(cx * cx + (ty - 77) * (ty - 77) + cz * cz);
                    if (d > 2.05) continue;
                    Block blk = (cx == 0 && ty == 77 && cz == 0) ? memorialBlock
                            : (d <= 1.25 ? smoothSkyStone : deepslateBricks);
                    putBlock.accept(new int[]{cx, ty, cz}, blk);
                }
            }
        }

        // Post-pass: guarantee solid ty = 0 foundation under every ty = 1 block
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (b.has(cx, 1 - CONTROLLER_TY, cz - CONTROLLER_CZ)
                        && !b.has(cx, -CONTROLLER_TY, cz - CONTROLLER_CZ)) {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // SECTION 6: RESERVED VFX AIR SHAFT (stops cleanly below ty = 75 Black Solar-Eclipse Sphere)
        for (int ty = 2; ty <= 26; ty++) {
            for (int cx = -3; cx <= 3; cx++) {
                for (int cz = -3; cz <= 3; cz++) {
                    if (Math.hypot(cx, cz) <= 2.6) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = cz - CONTROLLER_CZ;
                        if (!b.has(cx, ly, lz)) {
                            b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 27; ty <= 45; ty++) {
            for (int cx = -8; cx <= 8; cx++) {
                for (int cz = -8; cz <= 8; cz++) {
                    if (Math.hypot(cx, cz) <= 7.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = cz - CONTROLLER_CZ;
                        if (!b.has(cx, ly, lz)) {
                            b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 46; ty <= 55; ty++) {
            for (int cx = -2; cx <= 2; cx++) {
                for (int cz = -2; cz <= 2; cz++) {
                    if (Math.hypot(cx, cz) <= 2.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = cz - CONTROLLER_CZ;
                        if (!b.has(cx, ly, lz)) {
                            b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 56; ty <= 74; ty++) {
            for (int cx = -1; cx <= 1; cx++) {
                for (int cz = -1; cz <= 1; cz++) {
                    int ly = ty - CONTROLLER_TY;
                    int lz = cz - CONTROLLER_CZ;
                    if (!b.has(cx, ly, lz)) {
                        b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                    }
                }
            }
        }

        return b.build();
    }

    private static MultiblockBlueprint buildLegacyV3SpireBlueprint() {
        Block casing = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get();
        Block controller = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get();
        Block blankUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get();
        Block coolantUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_COOLANT_UNIT.get();
        Block solidFuelUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_SOLID_FUEL_UNIT.get();
        Block fluidFuelUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FLUID_FUEL_UNIT.get();
        @Nullable Block chemFuelUnit = AstralSpireUnitKind.CHEMICAL_FUEL.getBlockOrNull();
        Block downloadUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_DOWNLOAD_UNIT.get();
        Block uploadUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_UPLOAD_UNIT.get();
        Block linkUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_ANCHOR_UNIT.get();

        Block skyStoneBrick = resolveExternalBlock("ae2:sky_stone_brick", Blocks.DEEPSLATE_BRICKS);
        Block smoothSkyStone = resolveExternalBlock("ae2:smooth_sky_stone_block", Blocks.POLISHED_DEEPSLATE);

        Block smoothQuartz = Blocks.SMOOTH_QUARTZ;
        Block chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK;
        Block calcite = Blocks.CALCITE;
        Block deepslateBricks = Blocks.DEEPSLATE_BRICKS;
        Block astralBlock = ModBlocks.ASTRAL_BLOCK.get();
        Block enlightenedAstral = ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get();
        Block astralPillar = ModBlocks.ASTRAL_PILLAR.get();
        Block galvCrystal = ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get();
        Block galvPearl = ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get();
        Block memorialBlock = ModBlocks.SAKURA_MEMORIAL_BLOCK.get();
        Block memorialRiuri = ModBlocks.SAKURA_MEMORIAL_RIURI.get();

        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState astralPillarY = astralPillar.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState slabBot = slab(SlabType.BOTTOM);

        Set<Block> coreFuncAllowed = new LinkedHashSet<>();
        coreFuncAllowed.add(blankUnit);
        coreFuncAllowed.add(linkUnit);
        coreFuncAllowed.add(anchorUnit);
        coreFuncAllowed.add(uploadUnit);
        coreFuncAllowed.add(downloadUnit);
        coreFuncAllowed.add(coolantUnit);

        Set<Block> cellOrFuelAllowed = new LinkedHashSet<>();
        cellOrFuelAllowed.add(blankUnit);
        for (AstralSpireCellTier tier : AstralSpireCellTier.values()) {
            cellOrFuelAllowed.add(tier.getBlock());
        }
        cellOrFuelAllowed.add(solidFuelUnit);
        cellOrFuelAllowed.add(fluidFuelUnit);
        if (chemFuelUnit != null) {
            cellOrFuelAllowed.add(chemFuelUnit);
        }

        MultiblockBlueprint.BlockMatcher matcherCoreFunc = MultiblockBlueprint.BlockMatcher.anyOf(
                coreFuncAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.back_coolant")
        );
        MultiblockBlueprint.BlockMatcher matcherSideWall = MultiblockBlueprint.BlockMatcher.anyOf(
                cellOrFuelAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.side_wall")
        );
        MultiblockBlueprint.BlockMatcher matcherCoreAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.core_air")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("astral_convergence_spire");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // SECTION 1: GROUND FOUNDATION (ty = 0)
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inSpireGround(cx, cz)) continue;
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                double r = Math.hypot(cx, cz);
                boolean exposedEdge = !inSpireGround(cx + 1, cz)
                        || !inSpireGround(cx - 1, cz)
                        || !inSpireGround(cx, cz + 1)
                        || !inSpireGround(cx, cz - 1);
                if (r <= 1.5) {
                    putBlock.accept(new int[]{cx, 0, cz}, memorialBlock);
                } else if (r <= 3.4) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((cx + cz) & 1) == 0 ? enlightenedAstral : galvCrystal);
                } else if (exposedEdge) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((ax + az) % 4 == 0) ? skyStoneBrick : casing);
                } else {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // SECTION 2: WALKABLE STAR-COMPASS PLAZA (ty = 1, 0 glass!) & 4 CARDINAL 2-STEP PORTALS
        for (int cx = -19; cx <= 19; cx++) {
            for (int cz = -19; cz <= 19; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (ax + az > 35) continue;
                double r = Math.hypot(cx, cz);
                if (r <= 3.3) continue;
                if (r <= 4.5) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : casing);
                    putState.accept(new int[]{cx, 2, cz}, slabBot);
                } else if (ax == 0 || az == 0 || ax == az) {
                    boolean node = (ax % 4 == 0 && az % 4 == 0) && r <= 16.5;
                    putBlock.accept(new int[]{cx, 1, cz}, node ? enlightenedAstral : (r <= 11.5 ? chiseledQuartz : galvPearl));
                } else if (Math.abs(r - 9.5) < 0.55) {
                    putBlock.accept(new int[]{cx, 1, cz}, astralBlock);
                } else if (ax == 19 || az == 19 || ax + az >= 33) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                } else {
                    int tx = Math.floorDiv(cx + 1, 2);
                    int tz = Math.floorDiv(cz + 1, 2);
                    putBlock.accept(new int[]{cx, 1, cz}, ((tx + tz) & 1) == 0 ? smoothQuartz : (Math.abs(tx - tz) % 2 == 0 ? calcite : smoothSkyStone));
                }
            }
        }

        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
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
                int wallTop = step + 1;
                for (int s : new int[]{-4, 4}) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= wallTop; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, ty == wallTop ? enlightenedAstral : casing);
                    }
                }
            }
            for (int dist = 20; dist <= 21; dist++) {
                for (int w = -3; w <= 3; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    putBlock.accept(new int[]{x, 0, z}, casing);
                    putBlock.accept(new int[]{x, 1, z}, w == 0 ? enlightenedAstral : (Math.abs(w) == 3 ? astralBlock : smoothQuartz));
                }
            }
            // Portal Jamb Piers (dist = 19 merges cleanly with cloister outer wall; dist = 20..21 rises to ty = 8)
            for (int s : new int[]{-4, 4}) {
                int x19 = dx * 19 + px * s;
                int z19 = dz * 19 + pz * s;
                for (int ty = 0; ty <= 6; ty++) {
                    Block blk = (ty == 1) ? enlightenedAstral : ((ty == 0 || ty == 6) ? casing : smoothQuartz);
                    putBlock.accept(new int[]{x19, ty, z19}, blk);
                }
                putState.accept(new int[]{x19, 7, z19}, slabBot);
                for (int dist = 20; dist <= 21; dist++) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= 8; ty++) {
                        if (dist == 20 && ty >= 2 && ty <= 6) {
                            putState.accept(new int[]{x, ty, z}, pillarY);
                        } else if (ty == 1 || ty == 8) {
                            putBlock.accept(new int[]{x, ty, z}, enlightenedAstral);
                        } else {
                            putBlock.accept(new int[]{x, ty, z}, casing);
                        }
                    }
                }
            }
            // Grand Portal Arch Hood strictly at dist = 20..21 (1:1 aligned with 3D hood!)
            for (int dist = 20; dist <= 21; dist++) {
                for (int w = -4; w <= 4; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    if (Math.abs(w) == 3) {
                        putBlock.accept(new int[]{x, 7, z}, smoothQuartz);
                    }
                    putBlock.accept(new int[]{x, 8, z}, w == 0 ? enlightenedAstral : (Math.abs(w) <= 2 ? smoothQuartz : casing));
                    if (Math.abs(w) <= 1) {
                        putState.accept(new int[]{x, 9, z}, slabBot);
                    }
                }
            }
        }

        // SECTION 3: 1F CENTRAL 3x3 CORE CONTROL MONOLITH (cz = 6, cx = -2..2, ty = 2..5)
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(AstralSpireControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        for (int[] off : CORE_FUNC_OFFSETS) {
            b.set(off[0], off[1] - CONTROLLER_TY, off[2] - CONTROLLER_CZ, matcherCoreFunc, ROLE_CORE_FUNC);
        }
        for (int sx : new int[]{-2, 2}) {
            for (int ty = 2; ty <= 4; ty++) {
                putState.accept(new int[]{sx, ty, 6}, astralPillarY);
            }
            putBlock.accept(new int[]{sx, 5, 6}, enlightenedAstral);
        }
        putBlock.accept(new int[]{-1, 5, 6}, smoothQuartz);
        putBlock.accept(new int[]{0, 5, 6}, memorialBlock);
        putBlock.accept(new int[]{1, 5, 6}, smoothQuartz);
        for (int cx = -1; cx <= 1; cx++) {
            putState.accept(new int[]{cx, 6, 6}, slabBot);
        }

        // SECTION 4: FOUR-QUADRANT VAULTED CAPACITOR & FUEL CLOISTERS (4 x 60 = 240 SLOTS)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int d = 5; d <= 16; d++) {
                    for (int ty = 1; ty <= 6; ty++) {
                        Block outer = (ty == 1 || ty == 6) ? casing
                                : (ty == 4 && d % 3 == 2 ? enlightenedAstral : (d % 3 == 2 ? smoothQuartz : skyStoneBrick));
                        Block back = (ty == 1 || ty == 6) ? casing : deepslateBricks;
                        putBlock.accept(new int[]{sx * 19, ty, sz * d}, outer);
                        putBlock.accept(new int[]{sx * d, ty, sz * 19}, outer);
                        putBlock.accept(new int[]{sx * 18, ty, sz * d}, back);
                        putBlock.accept(new int[]{sx * d, ty, sz * 18}, back);
                    }
                }
                for (int d = 5; d <= 16; d++) {
                    boolean pier = (d == 5 || d == 16);
                    for (int ty = 1; ty <= 6; ty++) {
                        if (pier || ty == 1 || ty == 5 || ty == 6) {
                            Block blk = (ty == 5) ? enlightenedAstral
                                    : (pier && ty == 3 ? galvPearl : casing);
                            putBlock.accept(new int[]{sx * 17, ty, sz * d}, blk);
                            putBlock.accept(new int[]{sx * d, ty, sz * 17}, blk);
                        }
                    }
                }
                for (int span = 14; span <= 18; span++) {
                    for (int ty = 1; ty <= 6; ty++) {
                        Block blk = (span == 16 && (ty == 3 || ty == 4)) ? memorialRiuri
                                : ((ty == 1 || ty == 6) ? casing : smoothQuartz);
                        putBlock.accept(new int[]{sx * span, ty, sz * 5}, blk);
                        putBlock.accept(new int[]{sx * 5, ty, sz * span}, blk);
                    }
                }
                for (int d = 5; d <= 14; d++) {
                    boolean col = (d == 5 || d == 8 || d == 11 || d == 14);
                    if (col) {
                        putBlock.accept(new int[]{sx * 14, 2, sz * d}, casing);
                        putState.accept(new int[]{sx * 14, 3, sz * d}, pillarY);
                        putState.accept(new int[]{sx * 14, 4, sz * d}, pillarY);
                        putBlock.accept(new int[]{sx * d, 2, sz * 14}, casing);
                        putState.accept(new int[]{sx * d, 3, sz * 14}, pillarY);
                        putState.accept(new int[]{sx * d, 4, sz * 14}, pillarY);
                    }
                    putBlock.accept(new int[]{sx * 14, 5, sz * d}, smoothQuartz);
                    putBlock.accept(new int[]{sx * 14, 6, sz * d}, d % 3 == 2 ? enlightenedAstral : casing);
                    putBlock.accept(new int[]{sx * d, 5, sz * 14}, smoothQuartz);
                    putBlock.accept(new int[]{sx * d, 6, sz * 14}, d % 3 == 2 ? enlightenedAstral : casing);
                }
                // Single-layer cloister roof at ty = 7 (zero floating ty = 8 blocks!)
                for (int ax = 5; ax <= 19; ax++) {
                    for (int az = 5; az <= 19; az++) {
                        if (ax + az > 35) continue;
                        if (ax < 14 && az < 14) continue;
                        if (ax >= 16 && az >= 16) continue; // Corner Bastion occupies ax,az >= 16
                        boolean onEave = (ax == 14 || az == 14 || ax == 19 || az == 19
                                || ax == 5 || az == 5 || ax + az == 35);
                        if (onEave) {
                            putState.accept(new int[]{sx * ax, 7, sz * az}, slabBot);
                        } else if ((ax >= 15 || az >= 15) && ax <= 18 && az <= 18 && ax >= 6 && az >= 6 && ax + az <= 34) {
                            boolean skylight = ((ax == 16 || ax == 17) && az <= 15)
                                    || ((az == 16 || az == 17) && ax <= 15);
                            Block blk = skylight
                                    ? memorialRiuri
                                    : (((ax + az) % 3 == 0) ? enlightenedAstral : smoothSkyStone);
                            putBlock.accept(new int[]{sx * ax, 7, sz * az}, blk);
                        }
                    }
                }
            }
        }
        for (CellSlotInfo slot : getCellWallSlots()) {
            b.set(slot.cx(), slot.ty() - CONTROLLER_TY, slot.cz() - CONTROLLER_CZ, matcherSideWall, ROLE_SIDE_WALL);
        }

        // SECTION 5: FOUR INWARD-CURVING HALBERD PILLARS + DYSON COLLAR + ECLIPSE CROWN (ty = 1..79)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                // Grounded Corner Bastion Base (ax, az in {16,17,18}, ax+az <= 35 -> zero conflict with d=6..15 slots!)
                for (int ty = 1; ty <= 8; ty++) {
                    for (int ax = 16; ax <= 18; ax++) {
                        for (int az = 16; az <= 18; az++) {
                            if (ax + az > 35) continue;
                            Block blk = (ty == 1 || ty == 8) ? casing
                                    : ((ax == 16 && az == 16) ? enlightenedAstral : (ty % 3 == 0 ? skyStoneBrick : smoothQuartz));
                            putBlock.accept(new int[]{sx * ax, ty, sz * az}, blk);
                        }
                    }
                }
                // Transition Plinth (ty = 9..10)
                for (int ax = 15; ax <= 17; ax++) {
                    for (int az = 15; az <= 17; az++) {
                        if (ax + az > 33) continue;
                        Block blk = (ax == 15 && az == 15) ? enlightenedAstral
                                : ((ax == 17 || az == 17) ? skyStoneBrick : smoothQuartz);
                        putBlock.accept(new int[]{sx * ax, 9, sz * az}, blk);
                    }
                }
                for (int ax = 15; ax <= 16; ax++) {
                    for (int az = 15; az <= 16; az++) {
                        Block blk = (ax == 15 && az == 15) ? enlightenedAstral
                                : ((ax == 16 && az == 16) ? skyStoneBrick : smoothQuartz);
                        putBlock.accept(new int[]{sx * ax, 10, sz * az}, blk);
                    }
                }
                // Main Sweeping Halberd Pillar following shared analytical halberdD(y) (6-connected, NO putLine6!)
                int dPrev = 15;
                for (int ty = 11; ty <= 57; ty++) {
                    double dExact = halberdD(ty + 0.5);
                    int d = (int) Math.round(dExact);
                    putBlock.accept(new int[]{sx * d, ty, sz * d}, ty % 5 == 0 ? enlightenedAstral : smoothQuartz);
                    if (d != dPrev) {
                        Block stepBlk = (ty % 3 == 0) ? skyStoneBrick : smoothQuartz;
                        putBlock.accept(new int[]{sx * dPrev, ty, sz * dPrev}, stepBlk);
                        putBlock.accept(new int[]{sx * dPrev, ty, sz * d}, stepBlk);
                        putBlock.accept(new int[]{sx * d, ty, sz * dPrev}, stepBlk);
                    } else if (ty <= 44) {
                        if (dExact >= d) {
                            Block armor = (ty % 3 == 0) ? memorialRiuri : skyStoneBrick;
                            putBlock.accept(new int[]{sx * (d + 1), ty, sz * d}, armor);
                            putBlock.accept(new int[]{sx * d, ty, sz * (d + 1)}, armor);
                        } else {
                            Block conduit = (ty % 2 == 0) ? memorialRiuri : galvCrystal;
                            putBlock.accept(new int[]{sx * (d - 1), ty, sz * d}, conduit);
                            putBlock.accept(new int[]{sx * d, ty, sz * (d - 1)}, conduit);
                        }
                    }
                    dPrev = d;
                }
                // Outer Halberd Wing-Blade Fin (ty = 31..49, clean 6-connected staircase, NO putLine6!)
                for (int ty = 31; ty <= 33; ty++) {
                    putBlock.accept(new int[]{sx * 12, ty, sz * 12}, skyStoneBrick);
                }
                putBlock.accept(new int[]{sx * 13, 33, sz * 12}, smoothQuartz);
                putBlock.accept(new int[]{sx * 12, 33, sz * 13}, smoothQuartz);
                putBlock.accept(new int[]{sx * 13, 33, sz * 13}, smoothQuartz);
                for (int ty = 34; ty <= 38; ty++) {
                    putBlock.accept(new int[]{sx * 13, ty, sz * 13}, ty % 3 == 0 ? galvPearl : smoothQuartz);
                }
                putBlock.accept(new int[]{sx * 14, 38, sz * 13}, smoothQuartz);
                putBlock.accept(new int[]{sx * 13, 38, sz * 14}, smoothQuartz);
                putBlock.accept(new int[]{sx * 14, 38, sz * 14}, smoothQuartz);
                for (int ty = 39; ty <= 49; ty++) {
                    putBlock.accept(new int[]{sx * 14, ty, sz * 14},
                            ty >= 48 ? enlightenedAstral : (ty % 2 == 0 ? smoothQuartz : skyStoneBrick));
                }
                // Sky-Piercing Antenna Finlets (ty = 59..77)
                for (int ty = 59; ty <= 66; ty++) {
                    putBlock.accept(new int[]{sx * 3, ty, sz * 3}, ty % 3 == 0 ? enlightenedAstral : smoothQuartz);
                }
                putBlock.accept(new int[]{sx * 3, 66, sz * 2}, smoothQuartz);
                putBlock.accept(new int[]{sx * 2, 66, sz * 3}, smoothQuartz);
                putBlock.accept(new int[]{sx * 2, 66, sz * 2}, enlightenedAstral);
                for (int ty = 67; ty <= 77; ty++) {
                    putBlock.accept(new int[]{sx * 2, ty, sz * 2}, ty % 2 == 0 ? smoothQuartz : galvCrystal);
                }
                // Brackets connecting Finlets directly into Apex Horizontal Corona Ring at ty = 77
                putBlock.accept(new int[]{sx * 2, 77, sz * 3}, galvPearl);
                putBlock.accept(new int[]{sx * 3, 77, sz * 2}, galvPearl);
            }
        }

        // Mid-Tower Equatorial Dyson-Suspension Collar (ty = 35..36)
        for (int cx = -17; cx <= 17; cx++) {
            for (int cz = -17; cz <= 17; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 14.6 || r > 16.3) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                putBlock.accept(new int[]{cx, 35, cz}, (ax == 0 || az == 0 || ax == az) ? casing : smoothSkyStone);
                putBlock.accept(new int[]{cx, 36, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : galvCrystal);
            }
        }

        // Upper Confinement Crown Collar (ty = 56..58)
        for (int cx = -5; cx <= 5; cx++) {
            for (int cz = -5; cz <= 5; cz++) {
                if (Math.abs(cx) <= 1 && Math.abs(cz) <= 1) continue;
                double r = Math.hypot(cx, cz);
                if (r < 2.6 || r > 4.5) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                putBlock.accept(new int[]{cx, 56, cz}, casing);
                putBlock.accept(new int[]{cx, 57, cz}, smoothQuartz);
                putBlock.accept(new int[]{cx, 58, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : galvPearl);
            }
        }

        // Apex Horizontal Golden Corona Halo Ring (ty = 77) + 4 Cardinal Spokes
        for (int cx = -5; cx <= 5; cx++) {
            for (int cz = -5; cz <= 5; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 3.3 || r > 4.5) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                putBlock.accept(new int[]{cx, 77, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : galvPearl);
            }
        }
        for (int[] sp : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}, {3, 0}, {-3, 0}, {0, 3}, {0, -3}}) {
            putBlock.accept(new int[]{sp[0], 77, sp[1]}, enlightenedAstral);
        }

        // Black Solar-Eclipse Sphere (ty = 75..79, centered at (0, 77, 0), R = 2.05)
        for (int ty = 75; ty <= 79; ty++) {
            for (int cx = -2; cx <= 2; cx++) {
                for (int cz = -2; cz <= 2; cz++) {
                    double d = Math.sqrt(cx * cx + (ty - 77) * (ty - 77) + cz * cz);
                    if (d > 2.05) continue;
                    Block blk = (cx == 0 && ty == 77 && cz == 0) ? memorialBlock
                            : (d <= 1.25 ? smoothSkyStone : deepslateBricks);
                    putBlock.accept(new int[]{cx, ty, cz}, blk);
                }
            }
        }

        // Post-pass: guarantee solid ty = 0 foundation under every ty = 1 block
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (b.has(cx, 1 - CONTROLLER_TY, cz - CONTROLLER_CZ)
                        && !b.has(cx, -CONTROLLER_TY, cz - CONTROLLER_CZ)) {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // SECTION 6: RESERVED VFX AIR SHAFT (stops cleanly below ty = 75 Black Solar-Eclipse Sphere)
        for (int ty = 2; ty <= 26; ty++) {
            for (int cx = -3; cx <= 3; cx++) {
                for (int cz = -3; cz <= 3; cz++) {
                    if (Math.hypot(cx, cz) <= 2.6) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = cz - CONTROLLER_CZ;
                        if (!b.has(cx, ly, lz)) {
                            b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 27; ty <= 45; ty++) {
            for (int cx = -8; cx <= 8; cx++) {
                for (int cz = -8; cz <= 8; cz++) {
                    if (Math.hypot(cx, cz) <= 7.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = cz - CONTROLLER_CZ;
                        if (!b.has(cx, ly, lz)) {
                            b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 46; ty <= 55; ty++) {
            for (int cx = -2; cx <= 2; cx++) {
                for (int cz = -2; cz <= 2; cz++) {
                    if (Math.hypot(cx, cz) <= 2.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = cz - CONTROLLER_CZ;
                        if (!b.has(cx, ly, lz)) {
                            b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 56; ty <= 74; ty++) {
            for (int cx = -1; cx <= 1; cx++) {
                for (int cz = -1; cz <= 1; cz++) {
                    int ly = ty - CONTROLLER_TY;
                    int lz = cz - CONTROLLER_CZ;
                    if (!b.has(cx, ly, lz)) {
                        b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                    }
                }
            }
        }

        return b.build();
    }

    private static MultiblockBlueprint buildLegacyV2DraftBlueprint() {
        Block casing = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get();
        Block controller = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get();
        Block blankUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get();
        Block coolantUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_COOLANT_UNIT.get();
        Block solidFuelUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_SOLID_FUEL_UNIT.get();
        Block fluidFuelUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FLUID_FUEL_UNIT.get();
        @Nullable Block chemFuelUnit = AstralSpireUnitKind.CHEMICAL_FUEL.getBlockOrNull();
        Block downloadUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_DOWNLOAD_UNIT.get();
        Block uploadUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_UPLOAD_UNIT.get();
        Block linkUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_ANCHOR_UNIT.get();

        Block skyStoneBrick = resolveExternalBlock("ae2:sky_stone_brick", Blocks.DEEPSLATE_BRICKS);
        Block smoothSkyStone = resolveExternalBlock("ae2:smooth_sky_stone_block", Blocks.POLISHED_DEEPSLATE);

        Block smoothQuartz = Blocks.SMOOTH_QUARTZ;
        Block chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK;
        Block calcite = Blocks.CALCITE;
        Block deepslateBricks = Blocks.DEEPSLATE_BRICKS;
        Block astralBlock = ModBlocks.ASTRAL_BLOCK.get();
        Block enlightenedAstral = ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get();
        Block astralPillar = ModBlocks.ASTRAL_PILLAR.get();
        Block galvCrystal = ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get();
        Block galvPearl = ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get();
        Block memorialBlock = ModBlocks.SAKURA_MEMORIAL_BLOCK.get();
        Block memorialRiuri = ModBlocks.SAKURA_MEMORIAL_RIURI.get();

        BlockState pillarY = pillar(Direction.Axis.Y);
        BlockState astralPillarY = astralPillar.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState slabBot = slab(SlabType.BOTTOM);

        Set<Block> coreFuncAllowed = new LinkedHashSet<>();
        coreFuncAllowed.add(blankUnit);
        coreFuncAllowed.add(linkUnit);
        coreFuncAllowed.add(anchorUnit);
        coreFuncAllowed.add(uploadUnit);
        coreFuncAllowed.add(downloadUnit);
        coreFuncAllowed.add(coolantUnit);

        Set<Block> cellOrFuelAllowed = new LinkedHashSet<>();
        cellOrFuelAllowed.add(blankUnit);
        for (AstralSpireCellTier tier : AstralSpireCellTier.values()) {
            cellOrFuelAllowed.add(tier.getBlock());
        }
        cellOrFuelAllowed.add(solidFuelUnit);
        cellOrFuelAllowed.add(fluidFuelUnit);
        if (chemFuelUnit != null) {
            cellOrFuelAllowed.add(chemFuelUnit);
        }

        MultiblockBlueprint.BlockMatcher matcherCoreFunc = MultiblockBlueprint.BlockMatcher.anyOf(
                coreFuncAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.back_coolant")
        );
        MultiblockBlueprint.BlockMatcher matcherSideWall = MultiblockBlueprint.BlockMatcher.anyOf(
                cellOrFuelAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.side_wall")
        );
        MultiblockBlueprint.BlockMatcher matcherCoreAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.core_air")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("astral_convergence_spire");
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - CONTROLLER_TY, c[2] - CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // SECTION 1: GROUND FOUNDATION (ty = 0)
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (!inSpireGround(cx, cz)) continue;
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                double r = Math.hypot(cx, cz);
                boolean exposedEdge = !inSpireGround(cx + 1, cz)
                        || !inSpireGround(cx - 1, cz)
                        || !inSpireGround(cx, cz + 1)
                        || !inSpireGround(cx, cz - 1);
                if (r <= 1.5) {
                    putBlock.accept(new int[]{cx, 0, cz}, memorialBlock);
                } else if (r <= 3.4) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((cx + cz) & 1) == 0 ? enlightenedAstral : galvCrystal);
                } else if (exposedEdge) {
                    putBlock.accept(new int[]{cx, 0, cz}, ((ax + az) % 4 == 0) ? skyStoneBrick : casing);
                } else {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // SECTION 2: WALKABLE STAR-COMPASS PLAZA (ty = 1, 0 glass!) & 4 CARDINAL 2-STEP PORTALS
        for (int cx = -19; cx <= 19; cx++) {
            for (int cz = -19; cz <= 19; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (ax + az > 34) continue;
                double r = Math.hypot(cx, cz);
                if (r <= 3.3) continue;
                if (r <= 4.5) {
                    putBlock.accept(new int[]{cx, 1, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : casing);
                    putState.accept(new int[]{cx, 2, cz}, slabBot);
                } else if (ax == 0 || az == 0 || ax == az) {
                    boolean node = (ax % 4 == 0 && az % 4 == 0) && r <= 16.5;
                    putBlock.accept(new int[]{cx, 1, cz}, node ? enlightenedAstral : (r <= 11.5 ? chiseledQuartz : galvPearl));
                } else if (Math.abs(r - 9.5) < 0.55) {
                    putBlock.accept(new int[]{cx, 1, cz}, astralBlock);
                } else if (ax == 19 || az == 19 || ax + az >= 33) {
                    putBlock.accept(new int[]{cx, 1, cz}, casing);
                } else {
                    int tx = Math.floorDiv(cx + 1, 2);
                    int tz = Math.floorDiv(cz + 1, 2);
                    putBlock.accept(new int[]{cx, 1, cz}, ((tx + tz) & 1) == 0 ? smoothQuartz : (Math.abs(tx - tz) % 2 == 0 ? calcite : smoothSkyStone));
                }
            }
        }

        for (Direction dir : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST}) {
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
                int wallTop = step + 1;
                for (int s : new int[]{-4, 4}) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= wallTop; ty++) {
                        putBlock.accept(new int[]{x, ty, z}, ty == wallTop ? enlightenedAstral : casing);
                    }
                }
            }
            for (int dist = 20; dist <= 21; dist++) {
                for (int w = -3; w <= 3; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    putBlock.accept(new int[]{x, 0, z}, casing);
                    putBlock.accept(new int[]{x, 1, z}, w == 0 ? enlightenedAstral : (Math.abs(w) == 3 ? astralBlock : smoothQuartz));
                }
            }
            for (int s : new int[]{-4, 4}) {
                for (int dist = 19; dist <= 21; dist++) {
                    int x = dx * dist + px * s;
                    int z = dz * dist + pz * s;
                    for (int ty = 0; ty <= 7; ty++) {
                        if (dist == 20 && ty >= 2 && ty <= 6) {
                            putState.accept(new int[]{x, ty, z}, pillarY);
                        } else if (ty == 1 || ty == 7) {
                            putBlock.accept(new int[]{x, ty, z}, enlightenedAstral);
                        } else {
                            putBlock.accept(new int[]{x, ty, z}, dist == 19 ? smoothQuartz : casing);
                        }
                    }
                }
            }
            for (int dist = 19; dist <= 20; dist++) {
                for (int w = -4; w <= 4; w++) {
                    int x = dx * dist + px * w;
                    int z = dz * dist + pz * w;
                    if (Math.abs(w) >= 3) {
                        putBlock.accept(new int[]{x, 7, z}, Math.abs(w) == 4 ? enlightenedAstral : smoothQuartz);
                    }
                    putBlock.accept(new int[]{x, 8, z}, w == 0 ? enlightenedAstral : (Math.abs(w) <= 2 ? smoothQuartz : casing));
                    putState.accept(new int[]{x, 9, z}, slabBot);
                }
            }
        }

        // SECTION 3: 1F CENTRAL 3x3 CORE CONTROL MONOLITH (cz = 6, cx = -2..2, ty = 2..5)
        b.setState(0, 0, 0,
                controller.defaultBlockState().setValue(AstralSpireControllerBlock.FACING, Direction.NORTH),
                ROLE_CONTROLLER);
        for (int[] off : CORE_FUNC_OFFSETS) {
            b.set(off[0], off[1] - CONTROLLER_TY, off[2] - CONTROLLER_CZ, matcherCoreFunc, ROLE_CORE_FUNC);
        }
        for (int sx : new int[]{-2, 2}) {
            for (int ty = 2; ty <= 4; ty++) {
                putState.accept(new int[]{sx, ty, 6}, astralPillarY);
            }
            putBlock.accept(new int[]{sx, 5, 6}, enlightenedAstral);
        }
        putBlock.accept(new int[]{-1, 5, 6}, smoothQuartz);
        putBlock.accept(new int[]{0, 5, 6}, memorialBlock);
        putBlock.accept(new int[]{1, 5, 6}, smoothQuartz);
        for (int cx = -2; cx <= 2; cx++) {
            putState.accept(new int[]{cx, 6, 6}, slabBot);
        }

        // SECTION 4: FOUR-QUADRANT VAULTED CAPACITOR & FUEL CLOISTERS (4 x 60 = 240 SLOTS)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int d = 5; d <= 15; d++) {
                    for (int ty = 1; ty <= 6; ty++) {
                        Block outer = (ty == 1 || ty == 6) ? casing
                                : (ty == 4 && d % 3 == 2 ? enlightenedAstral : (d % 3 == 2 ? smoothQuartz : skyStoneBrick));
                        Block back = (ty == 1 || ty == 6) ? casing : deepslateBricks;
                        putBlock.accept(new int[]{sx * 19, ty, sz * d}, outer);
                        putBlock.accept(new int[]{sx * d, ty, sz * 19}, outer);
                        putBlock.accept(new int[]{sx * 18, ty, sz * d}, back);
                        putBlock.accept(new int[]{sx * d, ty, sz * 18}, back);
                    }
                }
                for (int ty = 1; ty <= 6; ty++) {
                    Block back = (ty == 1 || ty == 6) ? casing : deepslateBricks;
                    putBlock.accept(new int[]{sx * 18, ty, sz * 16}, back);
                    putBlock.accept(new int[]{sx * 16, ty, sz * 18}, back);
                }
                for (int d = 5; d <= 16; d++) {
                    boolean pier = (d == 5 || d == 16);
                    for (int ty = 1; ty <= 6; ty++) {
                        if (pier || ty == 1 || ty == 5 || ty == 6) {
                            Block blk = (ty == 5) ? enlightenedAstral
                                    : (pier && ty == 3 ? galvPearl : casing);
                            putBlock.accept(new int[]{sx * 17, ty, sz * d}, blk);
                            putBlock.accept(new int[]{sx * d, ty, sz * 17}, blk);
                        }
                    }
                }
                for (int span = 14; span <= 18; span++) {
                    for (int ty = 1; ty <= 6; ty++) {
                        Block blk = (span == 16 && (ty == 3 || ty == 4)) ? memorialRiuri
                                : ((ty == 1 || ty == 6) ? casing : smoothQuartz);
                        putBlock.accept(new int[]{sx * span, ty, sz * 5}, blk);
                        putBlock.accept(new int[]{sx * 5, ty, sz * span}, blk);
                    }
                }
                for (int d = 5; d <= 14; d++) {
                    boolean col = (d == 5 || d == 8 || d == 11 || d == 14);
                    if (col) {
                        putBlock.accept(new int[]{sx * 14, 2, sz * d}, casing);
                        putState.accept(new int[]{sx * 14, 3, sz * d}, pillarY);
                        putState.accept(new int[]{sx * 14, 4, sz * d}, pillarY);
                        putBlock.accept(new int[]{sx * d, 2, sz * 14}, casing);
                        putState.accept(new int[]{sx * d, 3, sz * 14}, pillarY);
                        putState.accept(new int[]{sx * d, 4, sz * 14}, pillarY);
                    }
                    putBlock.accept(new int[]{sx * 14, 5, sz * d}, smoothQuartz);
                    putBlock.accept(new int[]{sx * 14, 6, sz * d}, d % 3 == 2 ? enlightenedAstral : casing);
                    putBlock.accept(new int[]{sx * d, 5, sz * 14}, smoothQuartz);
                    putBlock.accept(new int[]{sx * d, 6, sz * 14}, d % 3 == 2 ? enlightenedAstral : casing);
                }
                for (int ax = 5; ax <= 19; ax++) {
                    for (int az = 5; az <= 19; az++) {
                        if (ax + az > 34) continue;
                        if (ax < 14 && az < 14) continue;
                        boolean onEdge = (ax == 14 || az == 14 || ax == 19 || az == 19 || ax + az == 34);
                        putBlock.accept(new int[]{sx * ax, 7, sz * az}, onEdge ? smoothQuartz : skyStoneBrick);
                        if ((ax >= 15 || az >= 15) && ax <= 18 && az <= 18 && ax + az <= 33) {
                            boolean glow = (ax == 16 || ax == 17 || az == 16 || az == 17) && ((ax + az) % 2 == 0);
                            putBlock.accept(new int[]{sx * ax, 8, sz * az}, glow ? enlightenedAstral : smoothSkyStone);
                        }
                    }
                }
            }
        }
        for (CellSlotInfo slot : getCellWallSlots()) {
            b.set(slot.cx(), slot.ty() - CONTROLLER_TY, slot.cz() - CONTROLLER_CZ, matcherSideWall, ROLE_SIDE_WALL);
        }

        // SECTION 5: FOUR INWARD-CURVING HALBERD PILLARS + DYSON COLLAR + ECLIPSE CROWN (ty = 1..79)
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                // Grounded Corner Bastion Base (ax, az in {16,17,18}, ax+az <= 34 -> zero conflict with d=6..15 slots!)
                for (int ty = 1; ty <= 8; ty++) {
                    for (int ax = 16; ax <= 18; ax++) {
                        for (int az = 16; az <= 18; az++) {
                            if (ax + az > 34) continue;
                            Block blk = (ty == 1 || ty == 8) ? casing
                                    : ((ax == 16 && az == 16) ? enlightenedAstral : (ty % 3 == 0 ? skyStoneBrick : smoothQuartz));
                            putBlock.accept(new int[]{sx * ax, ty, sz * az}, blk);
                        }
                    }
                }
                for (int ty = 8; ty <= 12; ty++) {
                    int d = (ty <= 9) ? 15 : (ty <= 11 ? 14 : 13);
                    for (int dx = 0; dx <= 2; dx++) {
                        for (int dz = 0; dz <= 2; dz++) {
                            if (ty >= 11 && dx == 2 && dz == 2) continue;
                            int ax = d + dx;
                            int az = d + dz;
                            if (ax + az > 34) continue;
                            Block blk = (dx == 0 && dz == 0) ? enlightenedAstral
                                    : ((dx == 2 || dz == 2) ? skyStoneBrick : smoothQuartz);
                            putBlock.accept(new int[]{sx * ax, ty, sz * az}, blk);
                        }
                    }
                }
                for (int ty = 12; ty <= 41; ty++) {
                    int dMain = (ty <= 21) ? 13 : (ty <= 31 ? 12 : 11);
                    int[] ds = (ty == 21) ? new int[]{13, 12} : (ty == 31 ? new int[]{12, 11} : new int[]{dMain});
                    for (int d : ds) {
                        putBlock.accept(new int[]{sx * d, ty, sz * d}, ty % 5 == 0 ? enlightenedAstral : smoothQuartz);
                        Block armor = (ty % 4 == 0) ? skyStoneBrick : smoothQuartz;
                        putBlock.accept(new int[]{sx * (d + 1), ty, sz * d}, armor);
                        putBlock.accept(new int[]{sx * d, ty, sz * (d + 1)}, armor);
                        putBlock.accept(new int[]{sx * (d + 1), ty, sz * (d + 1)}, ty % 3 == 0 ? enlightenedAstral : galvPearl);
                        putBlock.accept(new int[]{sx * (d - 1), ty, sz * (d - 1)}, ty % 2 == 0 ? memorialRiuri : galvCrystal);
                    }
                }
                // Outer Halberd Wing-Blade Spike (ty = 31..49)
                putLine6(putBlock, sx * 12, 31, sz * 12, sx * 13, 35, sz * 13, skyStoneBrick);
                putLine6(putBlock, sx * 13, 35, sz * 13, sx * 14, 41, sz * 14, smoothQuartz);
                for (int ty = 41; ty <= 49; ty++) {
                    putBlock.accept(new int[]{sx * 14, ty, sz * 14}, ty >= 48 ? enlightenedAstral : (ty % 2 == 0 ? smoothQuartz : skyStoneBrick));
                }
                for (int ty = 36; ty <= 44; ty++) {
                    putBlock.accept(new int[]{sx * 13, ty, sz * 13}, ty % 3 == 0 ? galvPearl : smoothQuartz);
                }
                // Upper Inward-Arching Halberd Vault (ty = 41..57)
                int[][] vaultPts = {
                        {11, 41}, {10, 45}, {9, 48}, {7, 52}, {5, 55}, {3, 57}
                };
                for (int i = 0; i < vaultPts.length - 1; i++) {
                    int d0 = vaultPts[i][0], y0 = vaultPts[i][1];
                    int d1 = vaultPts[i + 1][0], y1 = vaultPts[i + 1][1];
                    putLine6(putBlock, sx * d0, y0, sz * d0, sx * d1, y1, sz * d1, smoothQuartz);
                    putLine6(putBlock, sx * (d0 + 1), y0, sz * d0, sx * (d1 + 1), y1, sz * d1, skyStoneBrick);
                    putLine6(putBlock, sx * d0, y0, sz * (d0 + 1), sx * d1, y1, sz * (d1 + 1), skyStoneBrick);
                    if (y0 <= 54) {
                        int c0 = Math.max(2, d0 - 1);
                        int c1 = Math.max(2, d1 - 1);
                        putLine6(putBlock, sx * c0, y0, sz * c0, sx * c1, Math.min(54, y1), sz * c1,
                                i % 2 == 0 ? memorialRiuri : galvCrystal);
                    }
                }
                // Sky-Piercing Antenna Finlets (ty = 58..73)
                for (int ty = 58; ty <= 66; ty++) {
                    putBlock.accept(new int[]{sx * 3, ty, sz * 3}, ty % 3 == 0 ? enlightenedAstral : smoothQuartz);
                }
                putLine6(putBlock, sx * 3, 65, sz * 3, sx * 2, 65, sz * 2, smoothQuartz);
                putBlock.accept(new int[]{sx * 2, 66, sz * 2}, enlightenedAstral);
                for (int ty = 66; ty <= 73; ty++) {
                    putBlock.accept(new int[]{sx * 2, ty, sz * 2}, ty % 2 == 0 ? smoothQuartz : galvCrystal);
                }
                // Diagonal Gold Brackets anchoring Apex Solar-Eclipse & Corona Ring (ty = 73..75)
                putLine6(putBlock, sx * 2, 73, sz * 2, sx * 3, 74, sz * 3, galvPearl);
                putBlock.accept(new int[]{sx * 3, 75, sz * 3}, enlightenedAstral);
                putLine6(putBlock, sx * 2, 73, sz * 2, sx * 1, 75, sz * 1, galvPearl);
            }
        }

        // Mid-Tower Equatorial Dyson-Suspension Collar (ty = 35..36)
        for (int cx = -17; cx <= 17; cx++) {
            for (int cz = -17; cz <= 17; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 14.6 || r > 16.3) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                putBlock.accept(new int[]{cx, 35, cz}, (ax == 0 || az == 0 || ax == az) ? casing : smoothSkyStone);
                putBlock.accept(new int[]{cx, 36, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : galvCrystal);
            }
        }

        // Upper Confinement Crown Collar (ty = 56..58)
        for (int cx = -5; cx <= 5; cx++) {
            for (int cz = -5; cz <= 5; cz++) {
                if (Math.abs(cx) <= 1 && Math.abs(cz) <= 1) continue;
                double r = Math.hypot(cx, cz);
                if (r < 2.6 || r > 4.5) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                putBlock.accept(new int[]{cx, 56, cz}, casing);
                putBlock.accept(new int[]{cx, 57, cz}, smoothQuartz);
                putBlock.accept(new int[]{cx, 58, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : galvPearl);
            }
        }

        // Apex Horizontal Golden Corona Halo Ring (ty = 75) + 4 Cardinal Spokes
        for (int cx = -5; cx <= 5; cx++) {
            for (int cz = -5; cz <= 5; cz++) {
                double r = Math.hypot(cx, cz);
                if (r < 3.3 || r > 4.5) continue;
                int ax = Math.abs(cx), az = Math.abs(cz);
                putBlock.accept(new int[]{cx, 75, cz}, (ax == 0 || az == 0 || ax == az) ? enlightenedAstral : galvPearl);
            }
        }
        for (int[] sp : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}, {3, 0}, {-3, 0}, {0, 3}, {0, -3}}) {
            putBlock.accept(new int[]{sp[0], 75, sp[1]}, enlightenedAstral);
        }

        // Black Solar-Eclipse Sphere (ty = 74..78, R = 2.15) + Apex Pinnacle (ty = 79)
        for (int ty = 74; ty <= 78; ty++) {
            for (int cx = -2; cx <= 2; cx++) {
                for (int cz = -2; cz <= 2; cz++) {
                    double d = Math.sqrt(cx * cx + (ty - 76) * (ty - 76) + cz * cz);
                    if (d > 2.15) continue;
                    Block blk = (cx == 0 && ty == 76 && cz == 0) ? memorialBlock
                            : (d <= 1.25 ? smoothSkyStone : deepslateBricks);
                    putBlock.accept(new int[]{cx, ty, cz}, blk);
                }
            }
        }
        putBlock.accept(new int[]{0, 79, 0}, enlightenedAstral);

        // Post-pass: guarantee solid ty = 0 foundation under every ty = 1 block
        for (int cx = -HALF; cx <= HALF; cx++) {
            for (int cz = -HALF; cz <= HALF; cz++) {
                if (b.has(cx, 1 - CONTROLLER_TY, cz - CONTROLLER_CZ)
                        && !b.has(cx, -CONTROLLER_TY, cz - CONTROLLER_CZ)) {
                    putBlock.accept(new int[]{cx, 0, cz}, casing);
                }
            }
        }

        // SECTION 6: RESERVED VFX AIR SHAFT
        for (int ty = 2; ty <= 26; ty++) {
            for (int cx = -3; cx <= 3; cx++) {
                for (int cz = -3; cz <= 3; cz++) {
                    if (Math.hypot(cx, cz) <= 2.6) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = cz - CONTROLLER_CZ;
                        if (!b.has(cx, ly, lz)) {
                            b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 27; ty <= 45; ty++) {
            for (int cx = -8; cx <= 8; cx++) {
                for (int cz = -8; cz <= 8; cz++) {
                    if (Math.hypot(cx, cz) <= 7.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = cz - CONTROLLER_CZ;
                        if (!b.has(cx, ly, lz)) {
                            b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 46; ty <= 55; ty++) {
            for (int cx = -2; cx <= 2; cx++) {
                for (int cz = -2; cz <= 2; cz++) {
                    if (Math.hypot(cx, cz) <= 2.2) {
                        int ly = ty - CONTROLLER_TY;
                        int lz = cz - CONTROLLER_CZ;
                        if (!b.has(cx, ly, lz)) {
                            b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                        }
                    }
                }
            }
        }
        for (int ty = 56; ty <= 73; ty++) {
            for (int cx = -1; cx <= 1; cx++) {
                for (int cz = -1; cz <= 1; cz++) {
                    int ly = ty - CONTROLLER_TY;
                    int lz = cz - CONTROLLER_CZ;
                    if (!b.has(cx, ly, lz)) {
                        b.set(cx, ly, lz, matcherCoreAir, ROLE_CORE_AIR);
                    }
                }
            }
        }

        return b.build();
    }

    private static MultiblockBlueprint buildLegacyV1RocketBlueprint() {
        Block casing = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get();
        Block controller = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get();
        Block blankUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get();
        Block coolantUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_COOLANT_UNIT.get();
        Block solidFuelUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_SOLID_FUEL_UNIT.get();
        Block fluidFuelUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FLUID_FUEL_UNIT.get();
        @Nullable Block chemFuelUnit = AstralSpireUnitKind.CHEMICAL_FUEL.getBlockOrNull();
        Block downloadUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_DOWNLOAD_UNIT.get();
        Block uploadUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_UPLOAD_UNIT.get();
        Block linkUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_LINK_UNIT.get();
        Block anchorUnit = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_ANCHOR_UNIT.get();

        Block skyStoneBrick = resolveExternalBlock("ae2:sky_stone_brick", Blocks.DEEPSLATE_BRICKS);
        Block smoothSkyStone = resolveExternalBlock("ae2:smooth_sky_stone_block", Blocks.POLISHED_DEEPSLATE);

        Block deepslateBricks = Blocks.DEEPSLATE_BRICKS;
        Block ironBlock = Blocks.IRON_BLOCK;
        Block astralBlock = ModBlocks.ASTRAL_BLOCK.get();
        Block enlightenedAstral = ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get();
        Block astralPillar = ModBlocks.ASTRAL_PILLAR.get();
        Block galvCrystal = ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get();
        Block galvPearl = ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get();
        Block memorialBlock = ModBlocks.SAKURA_MEMORIAL_BLOCK.get();
        Block memorialRiuri = ModBlocks.SAKURA_MEMORIAL_RIURI.get();

        // Matcher sets for functional wall slots
        // 8 slots immediately surrounding the centered controller: Link / Anchor / Upload / Download / Coolant / Blank
        Set<Block> coreFuncAllowed = new LinkedHashSet<>();
        coreFuncAllowed.add(blankUnit);
        coreFuncAllowed.add(linkUnit);
        coreFuncAllowed.add(anchorUnit);
        coreFuncAllowed.add(uploadUnit);
        coreFuncAllowed.add(downloadUnit);
        coreFuncAllowed.add(coolantUnit);

        // Remaining 9×9 back wall + both 9×9 side walls: AE/FE Energy Cells + Solid/Fluid/Chemical Fuel Units + Blank
        Set<Block> cellOrFuelAllowed = new LinkedHashSet<>();
        cellOrFuelAllowed.add(blankUnit);
        for (AstralSpireCellTier tier : AstralSpireCellTier.values()) {
            cellOrFuelAllowed.add(tier.getBlock());
        }
        cellOrFuelAllowed.add(solidFuelUnit);
        cellOrFuelAllowed.add(fluidFuelUnit);
        if (chemFuelUnit != null) {
            cellOrFuelAllowed.add(chemFuelUnit);
        }

        MultiblockBlueprint.BlockMatcher matcherCoreFunc = MultiblockBlueprint.BlockMatcher.anyOf(
                coreFuncAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.back_coolant")
        );
        MultiblockBlueprint.BlockMatcher matcherBackCell = MultiblockBlueprint.BlockMatcher.anyOf(
                cellOrFuelAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.side_wall")
        );
        MultiblockBlueprint.BlockMatcher matcherSideWall = MultiblockBlueprint.BlockMatcher.anyOf(
                cellOrFuelAllowed,
                blankUnit::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.side_wall")
        );
        MultiblockBlueprint.BlockMatcher matcherCoreAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.spire.expected.core_air")
        );

        MultiblockBlueprint.Builder b = MultiblockBlueprint.builder("astral_convergence_spire");

        // Helper lambdas converting centered rocket coords (cx, ty, cz) -> controller-relative (dx, dy, dz)
        java.util.function.BiConsumer<int[], Block> putBlock = (c, blk) ->
                b.setBlock(c[0], c[1] - OLD_V1_CONTROLLER_TY, c[2] - OLD_V1_CONTROLLER_CZ, blk, ROLE_STRUCTURE);
        java.util.function.BiConsumer<int[], BlockState> putState = (c, st) ->
                b.setState(c[0], c[1] - OLD_V1_CONTROLLER_TY, c[2] - OLD_V1_CONTROLLER_CZ, st, ROLE_STRUCTURE);

        // =====================================================================
        // SECTION 4: THRUSTER BASE & 4 SYMMETRIC TAIL FINS (ty = 0..15)
        // =====================================================================

        // 4a. Circular/Octagonal Thruster Nozzle & Lower Engine Bell (ty = 0..5)
        for (int ty = 0; ty <= 5; ty++) {
            int r;
            int chamfer;
            if (ty == 0) {
                r = 5; chamfer = 7;
            } else if (ty == 1) {
                r = 5; chamfer = 8;
            } else if (ty == 2) {
                r = 6; chamfer = 9;
            } else if (ty == 3) {
                r = 7; chamfer = 10;
            } else if (ty == 4) {
                r = 7; chamfer = 11;
            } else {
                r = 8; chamfer = 12;
            }
            for (int cx = -r; cx <= r; cx++) {
                for (int cz = -r; cz <= r; cz++) {
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    if (ax + az > chamfer) {
                        continue;
                    }
                    boolean onRim = (ax == r || az == r || ax + az == chamfer);
                    if (ty <= 3) {
                        // Hollow nozzle interior (open downward for stardust thruster particles)
                        if (!onRim) {
                            continue;
                        }
                        Block blk;
                        if (ty == 0) {
                            blk = ((ax + az) % 2 == 0) ? deepslateBricks : skyStoneBrick;
                        } else if (ty == 3 && (ax == 0 || az == 0 || ax == az)) {
                            blk = enlightenedAstral;
                        } else if (ty == 1) {
                            blk = ironBlock;
                        } else {
                            blk = ((ax == r && az <= 1) || (az == r && ax <= 1)) ? smoothSkyStone : casing;
                        }
                        putBlock.accept(new int[]{cx, ty, cz}, blk);
                    } else if (ty == 4) {
                        // Solid lower reactor thrust plate closing above the nozzle
                        Block blk;
                        if (onRim) {
                            blk = ((ax + az) % 2 == 0) ? skyStoneBrick : casing;
                        } else if (ax <= 1 && az <= 1) {
                            blk = memorialBlock;
                        } else if (ax <= 2 && az <= 2) {
                            blk = enlightenedAstral;
                        } else {
                            blk = deepslateBricks;
                        }
                        putBlock.accept(new int[]{cx, ty, cz}, blk);
                    } else {
                        // ty == 5: full 17x17 octagon engine deck collar
                        if (onRim) {
                            Block blk = (ax == 0 || az == 0) ? enlightenedAstral
                                    : (ax + az == chamfer && ax < r && az < r) ? smoothSkyStone : casing;
                            putBlock.accept(new int[]{cx, ty, cz}, blk);
                        } else if (ax <= 4 && az <= 4) {
                            Block blk = (ax <= 2 && az <= 2)
                                    ? ((ax == 0 && az == 0) ? memorialBlock : astralBlock)
                                    : ((ax == 4 || az == 4) ? galvPearl : ironBlock);
                            putBlock.accept(new int[]{cx, ty, cz}, blk);
                        }
                    }
                }
            }
        }

        // 4b. Four Giant Symmetric Rocket Stabilizer Fins (+X, -X, +Z, -Z, extending out to ±12 -> 25×25 footprint)
        for (int dirIdx = 0; dirIdx < 4; dirIdx++) {
            int fx = (dirIdx == 0) ? 1 : (dirIdx == 1 ? -1 : 0);
            int fz = (dirIdx == 2) ? 1 : (dirIdx == 3 ? -1 : 0);
            int px = fz; // perpendicular axis
            int pz = fx;

            for (int ty = 0; ty <= 15; ty++) {
                int maxDist;
                int minDist = (ty <= 4) ? 5 : 9;
                if (ty <= 2) {
                    maxDist = 12;
                } else if (ty <= 5) {
                    maxDist = 11;
                } else if (ty <= 9) {
                    maxDist = 10;
                } else {
                    maxDist = 9;
                }
                for (int dist = minDist; dist <= maxDist; dist++) {
                    int halfThick = (ty <= 4 && dist <= maxDist - 1) ? 1 : 0;
                    if (ty == 0 && dist == 12) {
                        halfThick = 1; // wide 3-block landing pad foot
                    }
                    for (int perp = -halfThick; perp <= halfThick; perp++) {
                        int cx = fx * dist + px * perp;
                        int cz = fz * dist + pz * perp;
                        // Never overwrite main hull core inside octagon
                        if (Math.abs(cx) <= 8 && Math.abs(cz) <= 8 && Math.abs(cx) + Math.abs(cz) <= 12 && ty >= 5) {
                            continue;
                        }
                        if (ty <= 4 && Math.abs(cx) <= 5 && Math.abs(cz) <= 5) {
                            continue;
                        }
                        Block blk;
                        if (ty == 0) {
                            blk = (dist == 12) ? ironBlock : deepslateBricks;
                        } else if (dist == maxDist && perp == 0) {
                            // Glowing leading edge along fin sweep
                            blk = (ty % 3 == 0) ? enlightenedAstral
                                    : (ty % 3 == 1 ? galvCrystal : skyStoneBrick);
                        } else if (perp != 0) {
                            blk = (dist == maxDist - 1) ? smoothSkyStone : casing;
                        } else {
                            blk = (ty == 6 || ty == 12) ? astralBlock : casing;
                        }
                        putBlock.accept(new int[]{cx, ty, cz}, blk);
                    }
                }
            }
        }

        // =====================================================================
        // SECTION 3: MIDDLE REACTOR CHAMBER (ty = 6..27; 21-tall well ty = 7..27)
        // =====================================================================

        // ty = 6: Reactor Base Ring & Energy Conduit Pedestal
        for (int cx = -8; cx <= 8; cx++) {
            for (int cz = -8; cz <= 8; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (ax + az > 12) {
                    continue;
                }
                boolean onHull = (ax == 8 || az == 8 || ax + az == 12);
                boolean onWellRim = (Math.max(ax, az) == 4);
                boolean inWellCenter = (ax <= 3 && az <= 3);
                if (onHull) {
                    Block blk = (ax == 0 || az == 0) ? memorialBlock
                            : ((ax == 8 && az == 4) || (az == 8 && ax == 4)) ? ironBlock : skyStoneBrick;
                    putBlock.accept(new int[]{cx, 6, cz}, blk);
                } else if (onWellRim) {
                    Block blk = (ax == 4 && az == 4) ? memorialBlock
                            : ((ax == 0 || az == 0) ? enlightenedAstral : casing);
                    putBlock.accept(new int[]{cx, 6, cz}, blk);
                } else if (inWellCenter) {
                    Block blk = (ax == 0 && az == 0) ? memorialBlock
                            : (ax <= 1 && az <= 1) ? enlightenedAstral
                            : ((ax == 0 || az == 0) ? galvCrystal : astralBlock);
                    putBlock.accept(new int[]{cx, 6, cz}, blk);
                } else if (ax == az) {
                    // 4 diagonal power conduits linking outer hull to reactor well
                    putBlock.accept(new int[]{cx, 6, cz}, galvPearl);
                }
            }
        }

        // ty = 7..27: 21-block tall Reactor Chamber
        for (int ty = 7; ty <= 27; ty++) {
            boolean ringBand = (ty == 13 || ty == 21);
            for (int cx = -8; cx <= 8; cx++) {
                for (int cz = -8; cz <= 8; cz++) {
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    if (ax + az > 12) {
                        continue;
                    }
                    boolean onHull = (ax == 8 || az == 8 || ax + az == 12);
                    boolean onWellRim = (Math.max(ax, az) == 4);
                    boolean inWellHollow = (ax <= 3 && az <= 3);

                    if (inWellHollow) {
                        // Strict 7×7×21 hollow air core for central dynamic BlockEntityRenderer
                        b.set(cx, ty - OLD_V1_CONTROLLER_TY, cz - OLD_V1_CONTROLLER_CZ, matcherCoreAir, ROLE_CORE_AIR);
                    } else if (onWellRim) {
                        // Independent 9×9 Sakura Memorial Riuri glass reaction well
                        putBlock.accept(new int[]{cx, ty, cz}, memorialRiuri);
                    } else if (onHull) {
                        boolean cardinalFace = (ax == 8 && az <= 4) || (az == 8 && ax <= 4);
                        int faceCoord = (ax == 8) ? az : ax;
                        if (cardinalFace && faceCoord <= 2 && ty >= 9 && ty <= 25) {
                            // Large vertical panoramic viewing windows on all 4 sides
                            putBlock.accept(new int[]{cx, ty, cz}, memorialRiuri);
                        } else if (cardinalFace && faceCoord == 3 && ty >= 9 && ty <= 25) {
                            // Sleek window framing pillars
                            Block blk = (ty == 9 || ty == 17 || ty == 25) ? enlightenedAstral
                                    : (ty % 2 == 0 ? skyStoneBrick : deepslateBricks);
                            putBlock.accept(new int[]{cx, ty, cz}, blk);
                        } else if (ax == 6 && az == 6) {
                            // Diagonal chamfer central conductive energy vein
                            Block blk = switch (ty % 4) {
                                case 0 -> memorialBlock;
                                case 1 -> enlightenedAstral;
                                case 2 -> galvCrystal;
                                default -> galvPearl;
                            };
                            putBlock.accept(new int[]{cx, ty, cz}, blk);
                        } else if (ringBand) {
                            Block blk = (ax == 8 && az == 4 || az == 8 && ax == 4) ? ironBlock : smoothSkyStone;
                            putBlock.accept(new int[]{cx, ty, cz}, blk);
                        } else if ((ax == 8 && az == 4) || (az == 8 && ax == 4)) {
                            // Octagon corner vertical structural ribs
                            putBlock.accept(new int[]{cx, ty, cz}, (ty % 3 == 0) ? astralBlock : skyStoneBrick);
                        } else {
                            putBlock.accept(new int[]{cx, ty, cz}, casing);
                        }
                    } else if (ringBand && ax == az && ax >= 5 && ax <= 6) {
                        // Minimal diagonal structural bracing (never blocks cardinal viewing windows!)
                        putBlock.accept(new int[]{cx, ty, cz}, (ax == 5) ? enlightenedAstral : ironBlock);
                    }
                }
            }
        }

        // =====================================================================
        // SECTION 2: UPPER ALL-TRANSPARENT BRIDGE (ty = 28..38, 9-block interior)
        // =====================================================================

        // ty = 28: Bridge Floor — Full Sakura Memorial Riuri glass floor + octagonal collar rim
        for (int cx = -8; cx <= 8; cx++) {
            for (int cz = -8; cz <= 8; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (ax + az > 12) {
                    continue;
                }
                boolean onHull = (ax == 8 || az == 8 || ax + az == 12);
                if (onHull) {
                    Block blk = (ax == 0 || az == 0) ? memorialBlock
                            : (ax == 6 && az == 6) ? enlightenedAstral
                            : ((ax == 8 && az == 4) || (az == 8 && ax == 4)) ? ironBlock : smoothSkyStone;
                    putBlock.accept(new int[]{cx, 28, cz}, blk);
                } else {
                    // Entire walkable bridge deck paved with seamless Sakura Memorial Riuri glass!
                    putBlock.accept(new int[]{cx, 28, cz}, memorialRiuri);
                }
            }
        }

        // ty = 29..37: All-transparent Bridge Glass Hull (9 blocks tall) + Front Open Circular Boarding Hatch (cz = -8)
        for (int ty = 29; ty <= 37; ty++) {
            for (int cx = -8; cx <= 8; cx++) {
                for (int cz = -8; cz <= 8; cz++) {
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    if (ax + az > 12) {
                        continue;
                    }
                    boolean onHull = (ax == 8 || az == 8 || ax + az == 12);
                    if (!onHull) {
                        continue;
                    }
                    // Front (NORTH, cz == -8) Open Circular Boarding Hatch — NO door!
                    if (cz == -8) {
                        boolean inOpening = (ty == 29 && ax <= 2)
                                || (ty >= 30 && ty <= 34 && ax <= 3)
                                || (ty == 35 && ax <= 2);
                        if (inOpening) {
                            // Leave boarding hatch completely open air (unconstrained/air)
                            continue;
                        }
                        boolean onHatchRim = (ty == 29 && ax == 3)
                                || (ty == 35 && ax == 3)
                                || (ty == 36 && ax <= 2)
                                || (ty >= 30 && ty <= 34 && ax == 4);
                        if (onHatchRim) {
                            Block blk = (ty == 32 || (ty == 36 && ax == 0)) ? enlightenedAstral : ironBlock;
                            putBlock.accept(new int[]{cx, ty, cz}, blk);
                            continue;
                        }
                    }

                    // Structural corner ribs vs panoramic Riuri glass walls
                    if ((ax == 8 && az == 4) || (az == 8 && ax == 4)) {
                        Block blk = (ty == 33 || ty == 37) ? enlightenedAstral : skyStoneBrick;
                        putBlock.accept(new int[]{cx, ty, cz}, blk);
                    } else if (ax == 6 && az == 6) {
                        putBlock.accept(new int[]{cx, ty, cz}, (ty % 2 == 0) ? galvPearl : astralBlock);
                    } else if (ty == 37) {
                        putBlock.accept(new int[]{cx, ty, cz}, casing);
                    } else {
                        putBlock.accept(new int[]{cx, ty, cz}, memorialRiuri);
                    }
                }
            }
        }

        // Back 9×9 Core Functional Wall (cx ∈ [-4, 4], ty ∈ [29, 37], cz = +7 -> dx ∈ [-4, 4], dy ∈ [-4, 4], dz = 0),
        // flush against the +8 outer glass hull.
        // Controller sits at dead center (0, 0, 0); surrounding 8 slots hold Link/Anchor/Upload/Download/Coolant/Blank;
        // remaining 72 slots hold Energy Cells, Fuel Units, or Blank Units.
        for (int dy = -4; dy <= 4; dy++) {
            for (int dx = -4; dx <= 4; dx++) {
                if (dx == 0 && dy == 0) {
                    b.setState(0, 0, 0,
                            controller.defaultBlockState().setValue(
                                    com.sakurarina.sakuramemorial.block.AstralSpireControllerBlock.FACING,
                                    Direction.NORTH),
                            ROLE_CONTROLLER);
                } else if (Math.abs(dx) <= 1 && Math.abs(dy) <= 1) {
                    b.set(dx, dy, 0, matcherCoreFunc, ROLE_CORE_FUNC);
                } else {
                    b.set(dx, dy, 0, matcherBackCell, ROLE_BACK_CELL);
                }
            }
        }

        // Left (+X, cx = +7) & Right (-X, cx = -7) 9×9 Expansion Functional Walls (cz ∈ [-4, 4], ty ∈ [29, 37]),
        // flush against the ±8 outer glass hull.
        for (int sideX : new int[]{-7, 7}) {
            for (int ty = 29; ty <= 37; ty++) {
                for (int cz = -4; cz <= 4; cz++) {
                    b.set(sideX, ty - OLD_V1_CONTROLLER_TY, cz - OLD_V1_CONTROLLER_CZ, matcherSideWall, ROLE_SIDE_WALL);
                }
            }
        }

        // ty = 38: Upper Bridge Ceiling Ring & Skylight
        for (int cx = -8; cx <= 8; cx++) {
            for (int cz = -8; cz <= 8; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                if (ax + az > 12) {
                    continue;
                }
                boolean onHull = (ax == 8 || az == 8 || ax + az == 12);
                if (onHull) {
                    Block blk = (ax == 0 || az == 0) ? memorialBlock
                            : ((ax == 8 && az == 4) || (az == 8 && ax == 4)) ? ironBlock : skyStoneBrick;
                    putBlock.accept(new int[]{cx, 38, cz}, blk);
                } else if (ax <= 4 && az <= 4) {
                    putBlock.accept(new int[]{cx, 38, cz}, memorialRiuri);
                } else if (ax == 5 || az == 5) {
                    putBlock.accept(new int[]{cx, 38, cz}, (ax == 0 || az == 0) ? enlightenedAstral : casing);
                } else {
                    putBlock.accept(new int[]{cx, 38, cz}, memorialRiuri);
                }
            }
        }

        // =====================================================================
        // SECTION 1: SLEEK FAIRING & ASTRAL CONVERGENCE SPIRE (ty = 39..58)
        // =====================================================================
        int[][] fairingProfile = {
                // {ty, radius, chamfer}
                {39, 8, 12}, {40, 8, 12},
                {41, 7, 10}, {42, 7, 10},
                {43, 6, 9},  {44, 6, 9},
                {45, 5, 7},  {46, 5, 7},
                {47, 4, 6},  {48, 4, 6},
                {49, 3, 4},
                {50, 2, 3},  {51, 2, 3},
                {52, 1, 2},  {53, 1, 1}
        };
        for (int i = 0; i < fairingProfile.length; i++) {
            int[] layer = fairingProfile[i];
            int ty = layer[0];
            int r = layer[1];
            int chamfer = layer[2];
            int nextChamfer = (i + 1 < fairingProfile.length) ? fairingProfile[i + 1][2] : chamfer;
            boolean sealDiagonalStep = (chamfer - nextChamfer) > 1;
            for (int cx = -r; cx <= r; cx++) {
                for (int cz = -r; cz <= r; cz++) {
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    if (ax + az > chamfer) {
                        continue;
                    }
                    boolean onRim = (ax == r || az == r || ax + az == chamfer);
                    boolean onSealStep = sealDiagonalStep && (ax + az > nextChamfer);
                    if (!onRim && !onSealStep && ty < 52) {
                        continue;
                    }
                    Block blk;
                    if (ty == 39) {
                        blk = (ax == 0 || az == 0) ? enlightenedAstral : casing;
                    } else if (ty == 41 || ty == 45) {
                        blk = (ax == 0 || az == 0) ? galvCrystal : smoothSkyStone;
                    } else if (ty == 43 || ty == 47) {
                        blk = (ax == 0 || az == 0) ? galvPearl : astralBlock;
                    } else if (ty == 49) {
                        blk = (ax == 0 || az == 0) ? memorialBlock : enlightenedAstral;
                    } else if (ty == 50 || ty == 51) {
                        blk = (ax == 0 || az == 0) ? enlightenedAstral : skyStoneBrick;
                    } else if (ty == 52) {
                        blk = (ax == 0 && az == 0) ? memorialBlock : astralBlock;
                    } else if (ty == 53) {
                        blk = (ax == 0 && az == 0) ? memorialBlock : enlightenedAstral;
                    } else {
                        blk = ((ax + az) == chamfer && ax < r && az < r) ? deepslateBricks : casing;
                    }
                    putBlock.accept(new int[]{cx, ty, cz}, blk);
                }
            }
        }

        // Astral Antenna Spire Pinnacle (ty = 54..58)
        BlockState astralPillarY = astralPillar.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        putState.accept(new int[]{0, 54, 0}, astralPillarY);
        putBlock.accept(new int[]{1, 54, 0}, galvCrystal);
        putBlock.accept(new int[]{-1, 54, 0}, galvCrystal);
        putBlock.accept(new int[]{0, 54, 1}, galvCrystal);
        putBlock.accept(new int[]{0, 54, -1}, galvCrystal);

        putBlock.accept(new int[]{0, 55, 0}, enlightenedAstral);
        putState.accept(new int[]{0, 56, 0}, astralPillarY);
        putBlock.accept(new int[]{0, 57, 0}, memorialBlock);
        putBlock.accept(new int[]{0, 58, 0}, enlightenedAstral);

        return b.build();
    }


    /**
     * Performs full chunk-safe multiblock validation + collects all functional units
     * and checks minimum formation requirements:
     * <ol>
     *   <li>Controller present at {@code controllerPos}</li>
     *   <li>Required {@code astral_convergence_spire_link_unit} at {@code (+1, 31, 6)}</li>
     *   <li>At least 1 AE Energy Cell (1E/2E/4E/8E)</li>
     *   <li>At least 1 Coolant Unit</li>
     *   <li>All 5×5 back wall &amp; both 5×5 side walls completely filled with legal blocks</li>
     * </ol>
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
                    Component.translatable("gui.sakuramemorial.spire.error.block_mismatch", coordStr, expected)
            );
        }

        List<BlockPos> aeCells = new ArrayList<>();
        List<BlockPos> feCells = new ArrayList<>();
        List<BlockPos> coolantUnits = new ArrayList<>();
        List<BlockPos> solidFuels = new ArrayList<>();
        List<BlockPos> fluidFuels = new ArrayList<>();
        List<BlockPos> chemFuels = new ArrayList<>();
        List<BlockPos> downloadUnits = new ArrayList<>();
        List<BlockPos> uploadUnits = new ArrayList<>();
        List<BlockPos> allFunctionalWall = new ArrayList<>();
        BlockPos linkUnitPos = null;
        BlockPos anchorUnitPos = null;
        int aeGenesisCount = 0;
        int feGenesisCount = 0;
        boolean aeHasGenesis = false;
        boolean feHasGenesis = false;

        Block coolantBlock = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_COOLANT_UNIT.get();
        Block solidFuelBlock = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_SOLID_FUEL_UNIT.get();
        Block fluidFuelBlock = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FLUID_FUEL_UNIT.get();
        @Nullable Block chemFuelBlock = AstralSpireUnitKind.CHEMICAL_FUEL.getBlockOrNull();
        Block downloadBlock = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_DOWNLOAD_UNIT.get();
        Block uploadBlock = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_UPLOAD_UNIT.get();
        Block linkBlock = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_LINK_UNIT.get();
        Block anchorBlock = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_ANCHOR_UNIT.get();

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int ox = controllerPos.getX();
        int oy = controllerPos.getY();
        int oz = controllerPos.getZ();

        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            String role = entry.role();
            if (!ROLE_CORE_FUNC.equals(role) && !ROLE_BACK_CELL.equals(role)
                    && !ROLE_BACK_COOLANT.equals(role) && !ROLE_SIDE_WALL.equals(role)) {
                continue;
            }
            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
            BlockPos wp = cursor.immutable();
            allFunctionalWall.add(wp);
            Block block = level.getBlockState(wp).getBlock();

            if (block instanceof com.sakurarina.sakuramemorial.block.AstralSpireEnergyCellBlock cellBlock) {
                AstralSpireCellTier tier = cellBlock.getTier();
                if (tier.isAe()) {
                    aeCells.add(wp);
                    if (tier.isGenesis()) {
                        aeGenesisCount++;
                        aeHasGenesis = true;
                    }
                } else {
                    feCells.add(wp);
                    if (tier.isGenesis()) {
                        feGenesisCount++;
                        feHasGenesis = true;
                    }
                }
            } else if (block == coolantBlock) {
                coolantUnits.add(wp);
            } else if (block == solidFuelBlock) {
                solidFuels.add(wp);
            } else if (block == fluidFuelBlock) {
                fluidFuels.add(wp);
            } else if (chemFuelBlock != null && block == chemFuelBlock) {
                chemFuels.add(wp);
            } else if (block == downloadBlock) {
                downloadUnits.add(wp);
            } else if (block == uploadBlock) {
                uploadUnits.add(wp);
            } else if (block == linkBlock) {
                if (linkUnitPos != null) {
                    String coordStr = "[" + wp.getX() + ", " + wp.getY() + ", " + wp.getZ() + "]";
                    return ValidationResult.invalid(wp,
                            Component.translatable("gui.sakuramemorial.wonderland.error.duplicate_func", block.getName(), coordStr));
                }
                linkUnitPos = wp;
            } else if (block == anchorBlock) {
                if (anchorUnitPos != null) {
                    String coordStr = "[" + wp.getX() + ", " + wp.getY() + ", " + wp.getZ() + "]";
                    return ValidationResult.invalid(wp,
                            Component.translatable("gui.sakuramemorial.wonderland.error.duplicate_func", block.getName(), coordStr));
                }
                anchorUnitPos = wp;
            }
        }

        if (aeCells.isEmpty()) {
            return ValidationResult.invalid(controllerPos,
                    Component.translatable("gui.sakuramemorial.spire.error.missing_ae_cell"));
        }

        // Only Genesis (T7) cells are mutually exclusive per energy domain (max 1, cannot mix with other same-type cells).
        // Fathomless (LONG) and lower tiers may be stacked and mixed freely.
        if (aeGenesisCount > 0 && aeCells.size() > 1) {
            return ValidationResult.invalid(controllerPos,
                    Component.translatable("gui.sakuramemorial.spire.error.genesis_exclusive", "AE"));
        }
        if (feGenesisCount > 0 && feCells.size() > 1) {
            return ValidationResult.invalid(controllerPos,
                    Component.translatable("gui.sakuramemorial.spire.error.genesis_exclusive", "FE"));
        }
        boolean anyValidGenesis = aeHasGenesis || feHasGenesis;

        if (coolantUnits.isEmpty() && !anyValidGenesis) {
            return ValidationResult.invalid(controllerPos,
                    Component.translatable("gui.sakuramemorial.spire.error.missing_coolant_unit"));
        }

        return new ValidationResult(
                MultiblockBlueprint.Status.VALID,
                null,
                null,
                List.copyOf(aeCells),
                List.copyOf(feCells),
                List.copyOf(coolantUnits),
                List.copyOf(solidFuels),
                List.copyOf(fluidFuels),
                List.copyOf(chemFuels),
                List.copyOf(downloadUnits),
                List.copyOf(uploadUnits),
                List.copyOf(allFunctionalWall),
                linkUnitPos,
                anchorUnitPos,
                aeHasGenesis,
                feHasGenesis
        );
    }

    /**
     * Generates the complete default block placement map in template space ({@code 0..46, 0..79, 0..46})
     * for stacked {@code astral_convergence_spire_lower.nbt} &amp; {@code astral_convergence_spire_upper.nbt},
     * guaranteed to pass {@link #validate} immediately upon placement (with zero optional-mod blocks).
     */
    public static Map<BlockPos, BlockState> buildDefaultTemplateBlocks() {
        MultiblockBlueprint blueprint = get();
        BlockPos min = blueprint.getMinLocal();
        Map<BlockPos, BlockState> out = new LinkedHashMap<>();

        Block[] cellShowcase = {
                AstralSpireCellTier.AE_MIRACLE.getBlock(),
                AstralSpireCellTier.AE_MEMORIAL.getBlock(),
                AstralSpireCellTier.AE_ASTRAL.getBlock(),
                AstralSpireCellTier.AE_GLACIAL.getBlock(),
                AstralSpireCellTier.AE_SAKURA.getBlock(),
                AstralSpireCellTier.FE_MIRACLE.getBlock(),
                AstralSpireCellTier.FE_MEMORIAL.getBlock(),
                AstralSpireCellTier.FE_ASTRAL.getBlock(),
                AstralSpireCellTier.FE_GLACIAL.getBlock(),
                AstralSpireCellTier.FE_SAKURA.getBlock(),
                AstralSpireCellTier.AE_MIRACLE.getBlock(),
                AstralSpireCellTier.FE_MIRACLE.getBlock()
        };
        int cellIdx = 0;

        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            BlockPos local = entry.localOffset();
            BlockPos tPos = local.subtract(min);
            if (ROLE_CORE_AIR.equals(entry.role())) {
                out.put(tPos, Blocks.AIR.defaultBlockState());
                continue;
            }
            BlockState state = entry.matcher().canonicalState();
            if (ROLE_CORE_FUNC.equals(entry.role())) {
                int dx = local.getX();
                int dy = local.getY();
                if (dx == 1 && dy == 0) {
                    state = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_LINK_UNIT.get().defaultBlockState();
                } else if (dx == -1 && dy == 0) {
                    state = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_ANCHOR_UNIT.get().defaultBlockState();
                } else if (dy == 1) {
                    state = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_COOLANT_UNIT.get().defaultBlockState();
                } else if (dx == 1 && dy == -1) {
                    state = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_UPLOAD_UNIT.get().defaultBlockState();
                } else if (dx == -1 && dy == -1) {
                    state = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_DOWNLOAD_UNIT.get().defaultBlockState();
                } else {
                    state = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get().defaultBlockState();
                }
            } else if (ROLE_SIDE_WALL.equals(entry.role())) {
                int cx = local.getX();
                int ty = local.getY() + CONTROLLER_TY;
                int cz = local.getZ() + CONTROLLER_CZ;
                if (ty == 3 && cz == 17 && (cx == 10 || cx == 11)) {
                    state = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_SOLID_FUEL_UNIT.get().defaultBlockState();
                } else if (ty == 3 && cz == 17 && (cx == -10 || cx == -11)) {
                    state = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FLUID_FUEL_UNIT.get().defaultBlockState();
                } else if (ty == 3 && Math.abs(cx) == 17 && Math.abs(cz) >= 9 && Math.abs(cz) <= 11) {
                    state = cellShowcase[cellIdx % cellShowcase.length].defaultBlockState();
                    cellIdx++;
                } else {
                    state = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get().defaultBlockState();
                }
            }
            out.put(tPos, state);
        }
        return out;
    }
}
