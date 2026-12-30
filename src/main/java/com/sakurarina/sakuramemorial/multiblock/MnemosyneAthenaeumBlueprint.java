package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reusable 4-direction rotatable multiblock blueprint and runtime validator for the 5th endgame
 * wonder: <b>Mnemosyne Athenaeum</b> (幻憶秘閣).
 * <ul>
 *   <li>Exact size: <b>47 × 64 × 47</b> (X: -23..+23, Y: 0..63, Z: -23..+23), exported as two stacked
 *       {@code .nbt} templates ({@code mnemosyne_athenaeum_lower.nbt} 47×48×47 + {@code mnemosyne_athenaeum_upper.nbt} 47×16×47).</li>
 *   <li>Stepped 3-story octagonal grand library with 4-step 47-wide ivory plinth, corner buttresses + turret caps,
 *       solid 1F side walls, wide open 1F+2F North archways, 2F/3F stained-glass windows, and a physical stained-glass dome + spire.</li>
 *   <li>Preserves all <b>342</b> zoned functional slots:
 *     <ul>
 *       <li>1F Central Sanctuary ({@code ty=4}): 1 Core + 1 Lectern + 4 Central Hall slots (AE2 Wireless &amp; IO Port flanking entrance).</li>
 *       <li>1F Left/Right Wing Walls: <b>128</b> Storage Unit slots (64 left + 64 right).</li>
 *       <li>1F Rear Quiet Alcove: <b>16</b> Request Unit slots + <b>16</b> Quantum Crafter Unit slots.</li>
 *       <li>2F Stepped Ring Gallery ({@code ty=19..32}): <b>128</b> Channel Unit slots (40 left + 48 rear + 40 right).</li>
 *       <li>3F Starlight Gallery ({@code ty=33..46}): <b>48</b> Cabin Unit slots (6 per octagon face × 8 faces).</li>
 *     </ul>
 *   </li>
 * </ul>
 */
public final class MnemosyneAthenaeumBlueprint {

    public static final String ROLE_STRUCTURE = "structure";
    public static final String ROLE_CORE = "core";
    public static final String ROLE_CENTRAL_HALL_SLOT = "central_hall_slot";
    public static final String ROLE_LECTERN = "lectern";
    public static final String ROLE_WIRELESS = "wireless";
    public static final String ROLE_IO_PORT = "io_port";
    public static final String ROLE_APOTHIC_SLOT = "apothic_slot";
    public static final String ROLE_STORAGE_SLOT = "storage_slot";
    public static final String ROLE_REQUEST_SLOT = "request_slot";
    public static final String ROLE_QUANTUM_CRAFTER_SLOT = "quantum_crafter_slot";
    public static final String ROLE_CHANNEL_SLOT = "channel_slot";
    public static final String ROLE_CABIN_SLOT = "cabin_slot";
    public static final String ROLE_VFX_AIR = "vfx_air";

    public static final int SIZE = 47;
    public static final int HEIGHT = 64;
    public static final int LOWER_NBT_HEIGHT = 48;
    public static final int UPPER_NBT_HEIGHT = 16;
    public static final int HALF = 23;
    public static final int CORE_TY = 4;

    /** Local offset from Core (0, 4, 0) to the vertical center of the floating crystal (ty = 25). */
    public static final BlockPos VFX_CENTER_LOCAL = new BlockPos(0, 21, 0);

    /** Horizontal radius (blocks) of the reserved cylindrical atrium VFX air volume (ty = 7..40). */
    public static final double VFX_AIR_RADIUS = 5.5;
    public static final int VFX_AIR_MIN_TY = 7;
    public static final int VFX_AIR_MAX_TY = 40;

    public static final int EXPECTED_CENTRAL_HALL_SLOTS = 4;
    public static final int EXPECTED_STORAGE_SLOTS = 128;
    public static final int EXPECTED_REQUEST_SLOTS = 16;
    public static final int EXPECTED_QUANTUM_CRAFTER_SLOTS = 16;
    public static final int EXPECTED_CHANNEL_SLOTS = 128;
    public static final int EXPECTED_CABIN_SLOTS = 48;

    /** Canonical 4 interchangeable Central Hall pedestal slot coordinates (cx, ty, cz). */
    public static final int[][] CENTRAL_HALL_OFFSETS = {
            {-4, 4, -4}, {4, 4, -4}, {-4, 4, 4}, {4, 4, 4}
    };

    public enum WallSlotZone {
        STORAGE,
        REQUEST,
        QUANTUM_CRAFTER,
        CHANNEL,
        CABIN
    }

    /** Metadata for dynamic 3D badge rendering on all 336 wall-mounted unit slots (canonical badge faces -Z at yaw=0°). */
    public record WallSlotInfo(int cx, int ty, int cz, WallSlotZone zone, float inwardYawDeg) {
    }

    private static volatile List<WallSlotInfo> cachedWallSlots;

    public static List<WallSlotInfo> getWallSlots() {
        List<WallSlotInfo> list = cachedWallSlots;
        if (list == null) {
            List<WallSlotInfo> built = new ArrayList<>(344);
            // 1. 128 Storage Unit slots (1F left & right wing walls)
            int[] wingZCols = {-8, -7, -6, -5, -4, -3, -2, -1, 1, 2, 3, 4, 5, 6, 7, 8};
            for (int side : new int[]{-1, 1}) {
                int wallX = side * 16;
                float yaw = side > 0 ? 90.0F : -90.0F;
                for (int cz : wingZCols) {
                    for (int ty = 4; ty <= 7; ty++) {
                        built.add(new WallSlotInfo(wallX, ty, cz, WallSlotZone.STORAGE, yaw));
                    }
                }
            }
            // 2. 16 Request + 16 Quantum Crafter slots (1F rear alcove, facing -Z)
            int[][] rearArcLeft = {
                    {-9, 13}, {-8, 14}, {-7, 15}, {-6, 15}, {-5, 16}, {-4, 16}, {-3, 16}, {-2, 16}
            };
            for (int[] p : rearArcLeft) {
                built.add(new WallSlotInfo(p[0], 4, p[1], WallSlotZone.REQUEST, 0.0F));
                built.add(new WallSlotInfo(p[0], 5, p[1], WallSlotZone.REQUEST, 0.0F));
                int rx = -p[0];
                built.add(new WallSlotInfo(rx, 4, p[1], WallSlotZone.QUANTUM_CRAFTER, 0.0F));
                built.add(new WallSlotInfo(rx, 5, p[1], WallSlotZone.QUANTUM_CRAFTER, 0.0F));
            }
            // 3. 128 Channel Unit slots (2F gallery)
            int[] rearChanCols = {-6, -5, -4, -3, -2, -1, 1, 2, 3, 4, 5, 6};
            for (int cx : rearChanCols) {
                for (int ty = 20; ty <= 23; ty++) {
                    built.add(new WallSlotInfo(cx, ty, 15, WallSlotZone.CHANNEL, 0.0F));
                }
            }
            int[] sideChanCols = {-5, -4, -3, -2, -1, 1, 2, 3, 4, 5};
            for (int side : new int[]{-1, 1}) {
                int wallX = side * 15;
                float yaw = side > 0 ? 90.0F : -90.0F;
                for (int cz : sideChanCols) {
                    for (int ty = 20; ty <= 23; ty++) {
                        built.add(new WallSlotInfo(wallX, ty, cz, WallSlotZone.CHANNEL, yaw));
                    }
                }
            }
            // 4. 48 Cabin Unit slots (3F shrines; diagonal corner (8,8) exposes both -sz and -sx faces)
            for (int sign : new int[]{-1, 1}) {
                float yawZ = sign > 0 ? 0.0F : 180.0F;
                float yawX = sign > 0 ? 90.0F : -90.0F;
                for (int c = -1; c <= 1; c++) {
                    built.add(new WallSlotInfo(c, 34, sign * 11, WallSlotZone.CABIN, yawZ));
                    built.add(new WallSlotInfo(c, 35, sign * 11, WallSlotZone.CABIN, yawZ));
                    built.add(new WallSlotInfo(sign * 11, 34, c, WallSlotZone.CABIN, yawX));
                    built.add(new WallSlotInfo(sign * 11, 35, c, WallSlotZone.CABIN, yawX));
                }
            }
            for (int sx : new int[]{-1, 1}) {
                for (int sz : new int[]{-1, 1}) {
                    float yawZ = sz > 0 ? 0.0F : 180.0F;
                    float yawX = sx > 0 ? 90.0F : -90.0F;
                    for (int ty = 34; ty <= 35; ty++) {
                        built.add(new WallSlotInfo(sx * 7, ty, sz * 9, WallSlotZone.CABIN, yawZ));
                        built.add(new WallSlotInfo(sx * 9, ty, sz * 7, WallSlotZone.CABIN, yawX));
                        built.add(new WallSlotInfo(sx * 8, ty, sz * 8, WallSlotZone.CABIN, yawZ));
                        built.add(new WallSlotInfo(sx * 8, ty, sz * 8, WallSlotZone.CABIN, yawX));
                    }
                }
            }
            list = List.copyOf(built);
            cachedWallSlots = list;
        }
        return list;
    }

    public record ValidationResult(
            MultiblockBlueprint.Status status,
            @Nullable BlockPos failedWorldPos,
            @Nullable Component failureReason,
            @Nullable BlockPos lecternPos,
            @Nullable BlockPos wirelessPos,
            @Nullable BlockPos ioPortPos,
            @Nullable BlockPos anchorPos,
            boolean hasAnchorUnit,
            @Nullable BlockPos apothicPos,
            boolean hasApothicUnit,
            List<BlockPos> storagePositions,
            List<BlockPos> requestPositions,
            List<BlockPos> quantumCrafterPositions,
            List<BlockPos> channelPositions,
            List<BlockPos> cabinPositions,
            List<BlockPos> allFunctionalPositions
    ) {
        public static ValidationResult unloaded() {
            return new ValidationResult(
                    MultiblockBlueprint.Status.UNLOADED, null, null,
                    null, null, null, null, false, null, false,
                    List.of(), List.of(), List.of(), List.of(), List.of(), List.of()
            );
        }

        public static ValidationResult invalid(@Nullable BlockPos pos, Component reason) {
            return new ValidationResult(
                    MultiblockBlueprint.Status.INVALID, pos, reason,
                    null, null, null, null, false, null, false,
                    List.of(), List.of(), List.of(), List.of(), List.of(), List.of()
            );
        }
    }

    private static volatile MultiblockBlueprint cachedBlueprint;
    private static volatile Set<Block> cachedAllowedCentralHallBlocks;
    private static volatile Set<Block> cachedAllowedStorageBlocks;
    private static volatile Set<Block> cachedAllowedRequestBlocks;
    private static volatile Set<Block> cachedAllowedQuantumBlocks;
    private static volatile Set<Block> cachedAllowedChannelBlocks;
    private static volatile Set<Block> cachedAllowedCabinBlocks;
    private static volatile Set<Block> cachedAllowedApothicBlocks;
    private static volatile Set<Block> cachedWallCtmBlocks;

    private MnemosyneAthenaeumBlueprint() {
    }

    public static MultiblockBlueprint get() {
        MultiblockBlueprint bp = cachedBlueprint;
        if (bp == null) {
            synchronized (MnemosyneAthenaeumBlueprint.class) {
                bp = cachedBlueprint;
                if (bp == null) {
                    bp = buildBlueprint();
                    cachedBlueprint = bp;
                }
            }
        }
        return bp;
    }

    public static Set<Block> getAllowedStorageBlocks() {
        if (cachedAllowedStorageBlocks == null) {
            Set<Block> s = new LinkedHashSet<>();
            s.add(MnemosyneUnitKind.BLANK.getBlock());
            for (MnemosyneUnitKind kind : MnemosyneUnitKind.values()) {
                if (kind.isStorageUnit() && kind.isRegistered()) {
                    s.add(kind.getBlock());
                }
            }
            cachedAllowedStorageBlocks = Set.copyOf(s);
        }
        return cachedAllowedStorageBlocks;
    }

    public static Set<Block> getAllowedRequestBlocks() {
        if (cachedAllowedRequestBlocks == null) {
            Set<Block> s = new LinkedHashSet<>();
            s.add(MnemosyneUnitKind.BLANK.getBlock());
            if (MnemosyneUnitKind.REQUEST.isRegistered()) {
                s.add(MnemosyneUnitKind.REQUEST.getBlock());
            }
            cachedAllowedRequestBlocks = Set.copyOf(s);
        }
        return cachedAllowedRequestBlocks;
    }

    public static Set<Block> getAllowedQuantumBlocks() {
        if (cachedAllowedQuantumBlocks == null) {
            Set<Block> s = new LinkedHashSet<>();
            s.add(MnemosyneUnitKind.BLANK.getBlock());
            if (MnemosyneUnitKind.QUANTUM_CRAFTER.isRegistered()) {
                s.add(MnemosyneUnitKind.QUANTUM_CRAFTER.getBlock());
            }
            cachedAllowedQuantumBlocks = Set.copyOf(s);
        }
        return cachedAllowedQuantumBlocks;
    }

    public static Set<Block> getAllowedChannelBlocks() {
        if (cachedAllowedChannelBlocks == null) {
            cachedAllowedChannelBlocks = Set.of(
                    MnemosyneUnitKind.BLANK.getBlock(),
                    MnemosyneUnitKind.CHANNEL.getBlock()
            );
        }
        return cachedAllowedChannelBlocks;
    }

    public static Set<Block> getAllowedCabinBlocks() {
        if (cachedAllowedCabinBlocks == null) {
            cachedAllowedCabinBlocks = Set.of(
                    MnemosyneUnitKind.BLANK.getBlock(),
                    MnemosyneUnitKind.CABIN.getBlock()
            );
        }
        return cachedAllowedCabinBlocks;
    }

    public static Set<Block> getAllowedCentralHallBlocks() {
        if (cachedAllowedCentralHallBlocks == null) {
            Set<Block> s = new LinkedHashSet<>();
            s.add(MnemosyneUnitKind.WIRELESS.getBlock());
            s.add(MnemosyneUnitKind.IO_PORT.getBlock());
            s.add(MnemosyneUnitKind.ANCHOR.getBlock());
            s.add(MnemosyneUnitKind.BLANK.getBlock());
            if (MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered()) {
                s.add(MnemosyneUnitKind.APOTHIC_ENCHANTING.getBlock());
            }
            cachedAllowedCentralHallBlocks = Set.copyOf(s);
        }
        return cachedAllowedCentralHallBlocks;
    }

    public static Set<Block> getAllowedApothicBlocks() {
        if (cachedAllowedApothicBlocks == null) {
            Set<Block> s = new LinkedHashSet<>();
            s.add(Blocks.SEA_LANTERN);
            s.add(MnemosyneUnitKind.BLANK.getBlock());
            if (MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered()) {
                s.add(MnemosyneUnitKind.APOTHIC_ENCHANTING.getBlock());
            }
            cachedAllowedApothicBlocks = Set.copyOf(s);
        }
        return cachedAllowedApothicBlocks;
    }

    public static Set<Block> getWallCtmBlockSet() {
        if (cachedWallCtmBlocks == null) {
            Set<Block> s = new LinkedHashSet<>();
            s.add(ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get());
            for (MnemosyneUnitKind kind : MnemosyneUnitKind.values()) {
                if (kind == MnemosyneUnitKind.LECTERN || !kind.isRegistered()) {
                    continue;
                }
                Block blk = kind.getBlockOrNull();
                if (blk != null) {
                    s.add(blk);
                }
            }
            cachedWallCtmBlocks = Set.copyOf(s);
        }
        return cachedWallCtmBlocks;
    }

    // ==================== Exact Template Geometry Builder (47 x 64 x 47) ====================

    private record SlotSpec(String role, MultiblockBlueprint.BlockMatcher matcher) {
    }

    private static int octNorm(int cx, int cz) {
        int ax = Math.abs(cx);
        int az = Math.abs(cz);
        return Math.max(Math.max(ax, az), (ax + az) * 7 / 10);
    }

    /**
     * True if (cx, cz) is on the 6-connected watertight boundary of the disk {@code octNorm(cx, cz) <= radius}.
     * Guarantees zero diagonal pinholes on all 4 diagonal octagon faces and corners!
     */
    private static boolean isWatertightOctWall(int cx, int cz, int radius) {
        if (octNorm(cx, cz) > radius) {
            return false;
        }
        return octNorm(cx + 1, cz) > radius
                || octNorm(cx - 1, cz) > radius
                || octNorm(cx, cz + 1) > radius
                || octNorm(cx, cz - 1) > radius;
    }

    private static int domeRadius(int ty) {
        if (ty <= 47) {
            return 12;
        }
        if (ty >= 59) {
            return 2;
        }
        double sinA = Math.min(1.0, (ty - 47.0) / 12.6);
        double cosA = Math.sqrt(Math.max(0.0, 1.0 - sinA * sinA));
        return Math.max(2, (int) Math.round(2.0 + 10.2 * cosA));
    }

    /**
     * Exact template-space map (0..46, 0..63, 0..46) used identically by:
     * 1) Blueprint validator
     * 2) Two-part `.nbt` datagen ({@code mnemosyne_athenaeum_lower.nbt} + {@code mnemosyne_athenaeum_upper.nbt})
     * 3) Dreamwand preview/auto-build &amp; JEI 3D block preview
     */
    public static Map<BlockPos, BlockState> buildDefaultTemplateBlocks() {
        Map<BlockPos, BlockState> out = new LinkedHashMap<>();
        Map<BlockPos, SlotSpec> slots = new LinkedHashMap<>();
        populateStructure(out, slots);
        return out;
    }

    private static MultiblockBlueprint buildBlueprint() {
        Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();
        Map<BlockPos, SlotSpec> slots = new LinkedHashMap<>();
        populateStructure(blocks, slots);

        MultiblockBlueprint.Builder builder = MultiblockBlueprint.builder("mnemosyne_athenaeum");

        for (Map.Entry<BlockPos, BlockState> e : blocks.entrySet()) {
            BlockPos tp = e.getKey();
            int lx = tp.getX() - HALF;
            int ly = tp.getY() - CORE_TY;
            int lz = tp.getZ() - HALF;
            SlotSpec spec = slots.get(tp);
            if (spec != null) {
                builder.set(lx, ly, lz, spec.matcher(), spec.role());
            } else {
                BlockState state = e.getValue();
                if (!state.isAir()) {
                    builder.set(lx, ly, lz, MultiblockBlueprint.BlockMatcher.exact(state), ROLE_STRUCTURE);
                }
            }
        }

        // Strict central atrium air volume reserved for the floating Memory Crystal, Golden Rune Rings & Grimoires
        MultiblockBlueprint.BlockMatcher matcherVfxAir = MultiblockBlueprint.BlockMatcher.predicate(
                BlockState::isAir,
                Blocks.AIR::defaultBlockState,
                () -> Component.translatable("gui.sakuramemorial.multiblock.expected.vfx_air")
        );
        if (!builder.has(0, 6 - CORE_TY, 0)) {
            builder.set(0, 6 - CORE_TY, 0, matcherVfxAir, ROLE_VFX_AIR);
        }
        int rCeil = (int) Math.ceil(VFX_AIR_RADIUS);
        for (int ty = VFX_AIR_MIN_TY; ty <= VFX_AIR_MAX_TY; ty++) {
            int ly = ty - CORE_TY;
            for (int cx = -rCeil; cx <= rCeil; cx++) {
                for (int cz = -rCeil; cz <= rCeil; cz++) {
                    if (Math.hypot(cx, cz) <= VFX_AIR_RADIUS && !builder.has(cx, ly, cz)) {
                        builder.set(cx, ly, cz, matcherVfxAir, ROLE_VFX_AIR);
                    }
                }
            }
        }
        return builder.build();
    }

    private static void put(Map<BlockPos, BlockState> map, int cx, int ty, int cz, BlockState state) {
        if (cx < -HALF || cx > HALF || ty < 0 || ty >= HEIGHT || cz < -HALF || cz > HALF) {
            return;
        }
        map.put(new BlockPos(cx + HALF, ty, cz + HALF), state);
    }

    private static void putSlot(
            Map<BlockPos, BlockState> map,
            Map<BlockPos, SlotSpec> slots,
            int cx, int ty, int cz,
            BlockState defaultState,
            String role,
            MultiblockBlueprint.BlockMatcher matcher
    ) {
        BlockPos tp = new BlockPos(cx + HALF, ty, cz + HALF);
        map.put(tp, defaultState);
        slots.put(tp, new SlotSpec(role, matcher));
    }

    private static void populateStructure(Map<BlockPos, BlockState> map, Map<BlockPos, SlotSpec> slots) {
        BlockState casing = ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get().defaultBlockState();
        BlockState bookshelf = ModBlocks.MNEMOSYNE_ATHENAEUM_BOOKSHELF.get().defaultBlockState();
        BlockState glass = ModBlocks.MNEMOSYNE_ATHENAEUM_STAINED_GLASS.get().defaultBlockState();
        BlockState chandelier = ModBlocks.MNEMOSYNE_ATHENAEUM_CHANDELIER.get().defaultBlockState();
        BlockState blank = MnemosyneUnitKind.BLANK.getBlock().defaultBlockState();

        BlockState quartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState quartzPillar = Blocks.QUARTZ_PILLAR.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState calcite = Blocks.CALCITE.defaultBlockState();
        BlockState whiteConcrete = Blocks.WHITE_CONCRETE.defaultBlockState();
        BlockState lightBlueConcrete = Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState();
        BlockState pinkConcrete = Blocks.PINK_CONCRETE.defaultBlockState();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState glacialPrism = ModBlocks.GLACIAL_PRISM_BLOCK.get().defaultBlockState();
        BlockState glacialPillar = ModBlocks.GLACIAL_PRISM_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState sakuraCrystal = ModBlocks.SAKURA_CRYSTAL_BLOCK.get().defaultBlockState();
        BlockState sakuraCrystalWall = ModBlocks.SAKURA_CRYSTAL_WALL.get().defaultBlockState();
        BlockState sakuraPearl = ModBlocks.SAKURA_PEARL_BLOCK.get().defaultBlockState();
        BlockState galvSakura = ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get().defaultBlockState();
        BlockState chiseledQuartz = Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState();
        BlockState quartzSlab = Blocks.QUARTZ_SLAB.defaultBlockState();

        // ===== 1. Full 47-Wide 4-Step Octagonal Plinth & 1F Sanctuary Floor (ty = 0..3) =====
        for (int ty = 0; ty <= 3; ty++) {
            int maxOct = (ty == 3) ? 21 : (23 - ty); // 23 -> 22 -> 21 -> 21 (widened top step supports all 1F corner buttresses!)
            for (int cx = -HALF; cx <= HALF; cx++) {
                for (int cz = -HALF; cz <= HALF; cz++) {
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    int oct = octNorm(cx, cz);
                    if (oct > maxOct) {
                        continue;
                    }
                    // Keep the 4-step grand north stair recess open at ty = 3 (cz == -21, ax <= 5)
                    if (ty == 3 && cz == -21 && ax <= 5) {
                        continue;
                    }
                    if (ty < 3) {
                        // 100% solid octagonal plinth foundation & closed bottom floor (zero hollow void, zero loose blocks!)
                        put(map, cx, ty, cz, oct == maxOct ? quartz : casing);
                    } else {
                        // Ground walking floor (ty = 3) with radiant star-compass rune array
                        BlockState floor;
                        if (oct == 21) {
                            floor = quartz;
                        } else if (oct == 20) {
                            floor = casing;
                        } else if (ax <= 4 && az <= 4 && (ax + az) <= 5) {
                            floor = (ax == 0 && az == 0) ? seaLantern
                                    : ((ax + az) % 2 == 0 ? sakuraPearl : glacialPrism);
                        } else if (ax <= 3 && cz < -4 && cz >= -19) {
                            floor = ax == 0 ? pinkConcrete : (ax <= 2 ? whiteConcrete : lightBlueConcrete);
                        } else if (ax == 0 || az == 0 || ax == az) {
                            floor = (ax + az) % 4 == 0 ? seaLantern : sakuraCrystal;
                        } else if (oct == 10 || oct == 15) {
                            floor = galvSakura;
                        } else if ((ax + az) % 2 == 0) {
                            floor = calcite;
                        } else {
                            floor = whiteConcrete;
                        }
                        put(map, cx, 3, cz, floor);
                    }
                }
            }
        }

        // Wide Grand Front Staircase ascending all 4 plinth steps on NORTH (-Z)
        BlockState northStair = Blocks.SMOOTH_QUARTZ_STAIRS.defaultBlockState()
                .setValue(StairBlock.FACING, Direction.SOUTH).setValue(StairBlock.HALF, Half.BOTTOM);
        for (int step = 0; step < 4; step++) {
            int cz = -23 + step;
            for (int cx = -5; cx <= 5; cx++) {
                put(map, cx, step, cz, northStair);
            }
        }

        // ===== 2. 1F Watertight Octagonal Wall, Recessed Bookshelf Alcoves, Wide North Archway & Buttresses (ty = 4..18, oct <= 20) =====
        for (int ty = 4; ty <= 18; ty++) {
            for (int cx = -20; cx <= 20; cx++) {
                for (int cz = -20; cz <= 20; cz++) {
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    if (!isWatertightOctWall(cx, cz, 20)) {
                        continue;
                    }
                    // Wide & Tall North Front Entrance Archway (cz <= -19, ax <= 5, ty = 4..16, semicircular arch)
                    if (cz <= -19 && ax <= 5 && ty <= 16) {
                        double archH = Math.sqrt(Math.max(0.0, 25.0 - ax * ax));
                        if (ty < 11 + (int) Math.round(archH)) {
                            continue; // intentional open entrance archway
                        }
                        put(map, cx, ty, cz, ty == 16 && ax == 0 ? seaLantern : chiseledQuartz);
                        continue;
                    }
                    boolean isCornerPier = (ax == 20 && az == 8) || (az == 20 && ax == 8) || (ax == 14 && az == 14);
                    boolean isBelt = (ty == 4 || ty == 18);
                    if (isCornerPier) {
                        put(map, cx, ty, cz, ty % 5 == 0 ? seaLantern : glacialPillar);
                    } else if (isBelt) {
                        put(map, cx, ty, cz, ty == 18 ? sakuraCrystal : casing);
                    } else if (ty == 5) {
                        put(map, cx, ty, cz, sakuraPearl);
                    } else if (ty >= 6 && ty <= 15) {
                        put(map, cx, ty, cz, bookshelf);
                    } else {
                        put(map, cx, ty, cz, casing);
                    }
                }
            }
        }
        // 1F 8 Square-Column Corner Buttresses + Turret Capstones (ty = 4..16)
        placeCornerButtresses(map, 21, 4, 15, casing, chiseledQuartz, sakuraCrystal, seaLantern);

        // ===== 3. 2F Stepped-In Octagonal Gallery & Watertight 1F Roof Terrace (ty = 19..32, outer oct <= 16, inner balcony oct = 11) =====
        for (int cx = -20; cx <= 20; cx++) {
            for (int cz = -20; cz <= 20; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                int oct = octNorm(cx, cz);
                // Complete 1F roof step-in terrace sealing oct 16..20 across ALL 4 sides & diagonals (ty = 19)
                if (oct >= 16 && oct <= 20) {
                    put(map, cx, 19, cz, oct == 20 ? casing : quartz);
                }
                // 2F walking ring deck (oct 11..16 at ty = 19) + inner K-1 diagonal curb cells (ax+az==15)
                boolean isDiagInner2 = (ax >= 5 && az >= 5 && ax <= 10 && az <= 10 && (ax + az == 15));
                if ((oct >= 11 && oct <= 16) || isDiagInner2) {
                    BlockState f2 = (oct == 11 || isDiagInner2) ? sakuraCrystal
                            : ((ax + az) % 5 == 0 ? seaLantern : (oct % 2 == 0 ? quartz : calcite));
                    put(map, cx, 19, cz, f2);
                    // 2F Inner Balustrade (ty = 20): 100% 4-connected closed loop!
                    // Cardinal edges connect directly into the 8 octagon corner posts (±11, ±5) / (±5, ±11);
                    // diagonal edges pair outer K (ax+az==16) with inner elbow K-1 (ax+az==15) so WallBlocks connect seamlessly!
                    boolean isCardRail = (ax == 11 && az <= 5) || (az == 11 && ax <= 5);
                    boolean isDiagRail = (ax >= 5 && az >= 5 && ax <= 10 && az <= 10 && (ax + az == 16));
                    if (isCardRail || isDiagRail || isDiagInner2) {
                        boolean isPost = (ax == 11 && az == 5) || (az == 11 && ax == 5) || (ax == 8 && az == 8);
                        put(map, cx, 20, cz, isPost ? chiseledQuartz : sakuraCrystalWall);
                        if (isPost) {
                            put(map, cx, 21, cz, quartzSlab);
                        }
                    }
                }
            }
        }
        // 2F Watertight Outer Wall (ty = 20..32, oct <= 16): Open North front archway + Stained-Glass side windows!
        for (int ty = 20; ty <= 32; ty++) {
            for (int cx = -16; cx <= 16; cx++) {
                for (int cz = -16; cz <= 16; cz++) {
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    if (!isWatertightOctWall(cx, cz, 16)) {
                        continue;
                    }
                    // Open 2F North front balcony archway (cz <= -15, ax <= 4, ty = 20..30)
                    if (cz <= -15 && ax <= 4 && ty <= 30) {
                        if (ty == 20) {
                            put(map, cx, ty, cz, sakuraCrystalWall);
                            continue;
                        }
                        double archH = Math.sqrt(Math.max(0.0, 16.0 - ax * ax));
                        if (ty < 26 + (int) Math.round(archH)) {
                            continue; // intentional open balcony archway
                        }
                        put(map, cx, ty, cz, chiseledQuartz);
                        continue;
                    }
                    boolean isCornerPier = (ax == 16 && az == 6) || (az == 16 && ax == 6) || (ax == 11 && az == 11);
                    if (isCornerPier) {
                        put(map, cx, ty, cz, ty % 5 == 0 ? seaLantern : glacialPillar);
                    } else if (ty == 20 || ty == 32) {
                        put(map, cx, ty, cz, ty == 32 ? sakuraCrystal : casing);
                    } else if (ty >= 22 && ty <= 30) {
                        // Arched window top at ty = 28..30: curve corners into casing spandrels
                        int span = (ax == 16) ? az : (az == 16 ? ax : Math.abs(ax - az));
                        boolean inArch = (ty <= 27) || (ty == 28 && span <= 4) || (ty == 29 && span <= 3) || (ty == 30 && span <= 1);
                        put(map, cx, ty, cz, inArch ? glass : casing);
                    } else {
                        put(map, cx, ty, cz, casing);
                    }
                }
            }
        }
        placeCornerButtresses(map, 17, 20, 30, casing, chiseledQuartz, sakuraCrystal, seaLantern);

        // ===== 4. 3F Stepped-In Starlight Gallery & Watertight 2F Roof Terrace (ty = 33..46, outer oct <= 12, inner balcony oct = 8) =====
        for (int cx = -16; cx <= 16; cx++) {
            for (int cz = -16; cz <= 16; cz++) {
                int ax = Math.abs(cx);
                int az = Math.abs(cz);
                int oct = octNorm(cx, cz);
                // Complete 2F roof step-in terrace sealing oct 12..16 across ALL 4 sides & diagonals (ty = 33)
                if (oct >= 12 && oct <= 16) {
                    put(map, cx, 33, cz, oct == 16 ? casing : quartz);
                }
                // 3F walking ring deck (oct 8..12 at ty = 33) + inner K-1 diagonal curb cells (ax+az==11)
                boolean isDiagInner3 = (ax >= 4 && az >= 4 && ax <= 7 && az <= 7 && (ax + az == 11));
                if ((oct >= 8 && oct <= 12) || isDiagInner3) {
                    BlockState f3 = (oct == 8 || isDiagInner3) ? glacialPrism
                            : ((ax + az) % 5 == 0 ? seaLantern : (oct % 2 == 0 ? quartz : calcite));
                    put(map, cx, 33, cz, f3);
                    // 3F Inner Balustrade (ty = 34): 100% 4-connected closed loop!
                    // Corner posts sit at exact octagon vertices (±8, ±4) / (±4, ±8) with no mid-diagonal pillar interruption;
                    // diagonal edges pair outer K (ax+az==12) with inner elbow K-1 (ax+az==11) for continuous pink crystal wall!
                    boolean isCardRail3 = (ax == 8 && az <= 4) || (az == 8 && ax <= 4);
                    boolean isDiagRail3 = (ax >= 4 && az >= 4 && ax <= 7 && az <= 7 && (ax + az == 12));
                    if (isCardRail3 || isDiagRail3 || isDiagInner3) {
                        boolean isPost = (ax == 8 && az == 4) || (az == 8 && ax == 4);
                        put(map, cx, 34, cz, isPost ? chiseledQuartz : sakuraCrystalWall);
                        if (isPost) {
                            put(map, cx, 35, cz, quartzSlab);
                        }
                    }
                }
            }
        }
        // 3F Watertight Outer Wall (ty = 34..46, oct <= 12): Stained-Glass windows all around!
        for (int ty = 34; ty <= 46; ty++) {
            for (int cx = -12; cx <= 12; cx++) {
                for (int cz = -12; cz <= 12; cz++) {
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    if (!isWatertightOctWall(cx, cz, 12)) {
                        continue;
                    }
                    boolean isCornerPier = (ax == 12 && az == 5) || (az == 12 && ax == 5) || (ax == 8 && az == 8);
                    if (isCornerPier) {
                        put(map, cx, ty, cz, ty % 5 == 0 ? seaLantern : glacialPillar);
                    } else if (ty == 34 || ty == 46) {
                        put(map, cx, ty, cz, ty == 46 ? sakuraCrystal : casing);
                    } else if (ty >= 36 && ty <= 44) {
                        // Arched window top at ty = 42..44
                        int span = (ax == 12) ? az : (az == 12 ? ax : Math.abs(ax - az));
                        boolean inArch = (ty <= 41) || (ty == 42 && span <= 3) || (ty == 43 && span <= 2) || (ty == 44 && span <= 1);
                        put(map, cx, ty, cz, inArch ? glass : casing);
                    } else {
                        put(map, cx, ty, cz, casing);
                    }
                }
            }
        }
        placeCornerButtresses(map, 13, 34, 43, casing, chiseledQuartz, sakuraCrystal, seaLantern);

        // ===== 5. Watertight Stained-Glass Dome, Sealed Oculus, Armillary Finial & Hanging Chandelier (ty = 47..63) =====
        for (int ty = 47; ty <= 59; ty++) {
            int rCur = domeRadius(ty);
            int rNext = (ty < 59) ? domeRadius(ty + 1) : 0;
            for (int cx = -12; cx <= 12; cx++) {
                for (int cz = -12; cz <= 12; cz++) {
                    int ax = Math.abs(cx);
                    int az = Math.abs(cz);
                    int oct = octNorm(cx, cz);
                    // 6-connected watertight dome band: covers [rNext .. rCur] plus watertight boundary at rCur,
                    // and seals the entire apex cap (oct <= 2) at ty = 59 with stained glass + sea lantern oculus!
                    boolean inShell;
                    if (ty == 59) {
                        inShell = (oct <= 2);
                    } else {
                        inShell = (oct >= Math.max(0, rNext - 1) && oct <= rCur)
                                || (oct <= rCur && isWatertightOctWall(cx, cz, rCur));
                    }
                    if (!inShell) {
                        continue;
                    }
                    boolean isRib = (ax == 0 || az == 0 || ax == az || ty == 47 || ty == 53 || (ty == 59 && oct == 2));
                    if (isRib) {
                        boolean isLantern = (ty == 59 && (ax == 0 || az == 0)) || (ty == 53 && ax == az);
                        put(map, cx, ty, cz, isLantern ? seaLantern : (ty == 59 ? sakuraCrystal : casing));
                    } else {
                        put(map, cx, ty, cz, glass);
                    }
                }
            }
        }
        // Armillary Spire Finial reaching exact ty = 63 (total height = 64; ZERO end_rods, 100% connected!)
        put(map, 0, 59, 0, seaLantern);
        put(map, 0, 60, 0, glacialPillar);
        put(map, 0, 61, 0, sakuraCrystal);
        put(map, 1, 61, 0, glacialPrism);
        put(map, -1, 61, 0, glacialPrism);
        put(map, 0, 61, 1, glacialPrism);
        put(map, 0, 61, -1, glacialPrism);
        put(map, 0, 62, 0, glacialPillar);
        put(map, 0, 63, 0, seaLantern);

        // Hanging Crystal Chandelier suspended from dome oculus (ty = 52..58, 100% connected via spokes — ZERO floating blocks!)
        for (int ty = 53; ty <= 58; ty++) {
            put(map, 0, ty, 0, ty == 55 ? seaLantern : glacialPillar);
        }
        put(map, 0, 52, 0, chandelier);
        for (int[] s : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            put(map, s[0], 55, s[1], sakuraCrystal);
        }
        for (int[] p : new int[][]{{2, 0}, {-2, 0}, {0, 2}, {0, -2}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1}}) {
            put(map, p[0], 55, p[1], glacialPrism);
            put(map, p[0], 54, p[1], chandelier);
        }

        // ===== 6. 1F Central Sanctuary: Core (0,4,0) + Lectern (0,5,0) + 4 Cardinal Central Hall Slots around Core =====
        putSlot(map, slots, 0, 4, 0, ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get().defaultBlockState(),
                ROLE_CORE, MultiblockBlueprint.BlockMatcher.exact(ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get()));
        MultiblockBlueprint.BlockMatcher lecternMatcher = MultiblockBlueprint.BlockMatcher.anyOf(
                Set.of(MnemosyneUnitKind.LECTERN.getBlock(), MnemosyneUnitKind.BLANK.getBlock()),
                () -> MnemosyneUnitKind.LECTERN.getBlock().defaultBlockState(),
                () -> MnemosyneUnitKind.LECTERN.getBlock().getName()
        );
        putSlot(map, slots, 0, 5, 0, MnemosyneUnitKind.LECTERN.getBlock().defaultBlockState(),
                ROLE_LECTERN, lecternMatcher);

        // 4 interchangeable Central Hall slots spaced cleanly on the 4 diagonal compass points (±4, 4, ±4)
        // framing the Core (0,4,0) & Lectern (0,5,0) without crowding the central view or front aisle:
        //   - (-4, 4, -4): Wireless Access Unit (AE2-connectable)
        //   - (4, 4, -4):  IO Port
        //   - (-4, 4, 4):  Apothic Enchanting Unit (or Blank)
        //   - (4, 4, 4):   Blank / Anchor Unit
        BlockState apothicDefault = MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered()
                ? MnemosyneUnitKind.APOTHIC_ENCHANTING.getBlock().defaultBlockState()
                : blank;
        MultiblockBlueprint.BlockMatcher centralHallMatcher = MultiblockBlueprint.BlockMatcher.anyOf(
                getAllowedCentralHallBlocks(),
                () -> blank,
                () -> Component.translatable("tooltip.sakuramemorial.mnemosyne.slot.central_hall")
        );
        putSlot(map, slots, -4, 4, -4, MnemosyneUnitKind.WIRELESS.getBlock().defaultBlockState(),
                ROLE_CENTRAL_HALL_SLOT, centralHallMatcher);
        putSlot(map, slots, 4, 4, -4, MnemosyneUnitKind.IO_PORT.getBlock().defaultBlockState(),
                ROLE_CENTRAL_HALL_SLOT, centralHallMatcher);
        putSlot(map, slots, -4, 4, 4, apothicDefault,
                ROLE_CENTRAL_HALL_SLOT, centralHallMatcher);
        putSlot(map, slots, 4, 4, 4, blank,
                ROLE_CENTRAL_HALL_SLOT, centralHallMatcher);

        // ===== 7. 1F Left & Right Wing Bookshelf Walls — EXACTLY 128 Storage Unit Slots (64 + 64) =====
        MultiblockBlueprint.BlockMatcher storageMatcher = MultiblockBlueprint.BlockMatcher.anyOf(
                getAllowedStorageBlocks(),
                () -> blank,
                () -> Component.translatable("tooltip.sakuramemorial.mnemosyne.slot.storage")
        );
        int[] wingZCols = {-8, -7, -6, -5, -4, -3, -2, -1, 1, 2, 3, 4, 5, 6, 7, 8};
        for (int side : new int[]{-1, 1}) {
            int wallX = side * 16;
            for (int cz = -9; cz <= 9; cz++) {
                for (int ty = 4; ty <= 16; ty++) {
                    if (cz == 0) {
                        put(map, wallX, ty, cz, ty % 4 == 0 ? seaLantern : glacialPillar);
                    } else if (Math.abs(cz) == 9) {
                        put(map, wallX, ty, cz, quartzPillar);
                    } else {
                        put(map, wallX, ty, cz, ty >= 8 ? bookshelf : casing);
                    }
                }
            }
            for (int cz : wingZCols) {
                for (int ty = 4; ty <= 7; ty++) {
                    putSlot(map, slots, wallX, ty, cz, blank, ROLE_STORAGE_SLOT, storageMatcher);
                }
            }
        }

        // Cap 1F storage wing walls cleanly at ty = 17 with quartz slabs/lanterns
        for (int side : new int[]{-1, 1}) {
            int wallX = side * 16;
            for (int cz = -9; cz <= 9; cz++) {
                put(map, wallX, 17, cz, (cz == 0 || Math.abs(cz) == 9) ? seaLantern : quartzSlab);
            }
        }

        // ===== 8. 1F Rear Quiet Alcove — EXACTLY 16 Request + 16 Quantum Crafter Slots =====
        MultiblockBlueprint.BlockMatcher requestMatcher = MultiblockBlueprint.BlockMatcher.anyOf(
                getAllowedRequestBlocks(),
                () -> blank,
                () -> Component.translatable("block.sakuramemorial.mnemosyne_athenaeum_request_unit")
        );
        MultiblockBlueprint.BlockMatcher quantumMatcher = MultiblockBlueprint.BlockMatcher.anyOf(
                getAllowedQuantumBlocks(),
                () -> blank,
                () -> Component.translatable("block.sakuramemorial.mnemosyne_athenaeum_quantum_crafter_unit")
        );
        int[][] rearArcLeft = {
                {-9, 13}, {-8, 14}, {-7, 15}, {-6, 15}, {-5, 16}, {-4, 16}, {-3, 16}, {-2, 16}
        };
        for (int[] p : rearArcLeft) {
            put(map, p[0], 6, p[1], bookshelf);
            put(map, p[0], 7, p[1], seaLantern);
            put(map, p[0], 8, p[1], quartzSlab);
            putSlot(map, slots, p[0], 4, p[1], blank, ROLE_REQUEST_SLOT, requestMatcher);
            putSlot(map, slots, p[0], 5, p[1], blank, ROLE_REQUEST_SLOT, requestMatcher);

            int rx = -p[0];
            put(map, rx, 6, p[1], bookshelf);
            put(map, rx, 7, p[1], seaLantern);
            put(map, rx, 8, p[1], quartzSlab);
            putSlot(map, slots, rx, 4, p[1], blank, ROLE_QUANTUM_CRAFTER_SLOT, quantumMatcher);
            putSlot(map, slots, rx, 5, p[1], blank, ROLE_QUANTUM_CRAFTER_SLOT, quantumMatcher);
        }

        // ===== 9. 2F Stepped Ring Gallery — EXACTLY 128 Channel Unit Slots (40 + 48 + 40) =====
        MultiblockBlueprint.BlockMatcher channelMatcher = MultiblockBlueprint.BlockMatcher.anyOf(
                getAllowedChannelBlocks(),
                () -> blank,
                () -> Component.translatable("block.sakuramemorial.mnemosyne_athenaeum_channel_unit")
        );
        // Rear 2F wall (cz = +15, 12 cols × 4 rows ty=20..23 = 48 slots) + capped cornice trim
        int[] rearChanCols = {-6, -5, -4, -3, -2, -1, 1, 2, 3, 4, 5, 6};
        for (int cx : rearChanCols) {
            for (int ty = 20; ty <= 23; ty++) {
                putSlot(map, slots, cx, ty, 15, blank, ROLE_CHANNEL_SLOT, channelMatcher);
            }
            put(map, cx, 24, 15, bookshelf);
            put(map, cx, 25, 15, quartzSlab);
        }
        // Left & Right 2F walls (cx = ±15, 10 cols × 4 rows ty=20..23 = 40 + 40 = 80 slots) + capped cornice trim
        int[] sideChanCols = {-5, -4, -3, -2, -1, 1, 2, 3, 4, 5};
        for (int side : new int[]{-1, 1}) {
            int wallX = side * 15;
            for (int cz : sideChanCols) {
                for (int ty = 20; ty <= 23; ty++) {
                    putSlot(map, slots, wallX, ty, cz, blank, ROLE_CHANNEL_SLOT, channelMatcher);
                }
                put(map, wallX, 24, cz, bookshelf);
                put(map, wallX, 25, cz, quartzSlab);
            }
        }

        // ===== 10. 3F Starlight Gallery — EXACTLY 48 Cabin Unit Slots (6 × 8 Octagon Faces) =====
        MultiblockBlueprint.BlockMatcher cabinMatcher = MultiblockBlueprint.BlockMatcher.anyOf(
                getAllowedCabinBlocks(),
                () -> blank,
                () -> Component.translatable("block.sakuramemorial.mnemosyne_athenaeum_cabin_unit")
        );
        // 4 Cardinal Shrines at dist 11: 3 wide × 2 tall (ty = 34..35) = 24 slots + capped trim
        for (int sign : new int[]{-1, 1}) {
            for (int c = -1; c <= 1; c++) {
                putSlot(map, slots, c, 34, sign * 11, blank, ROLE_CABIN_SLOT, cabinMatcher);
                putSlot(map, slots, c, 35, sign * 11, blank, ROLE_CABIN_SLOT, cabinMatcher);
                put(map, c, 36, sign * 11, c == 0 ? seaLantern : sakuraCrystal);
                put(map, c, 37, sign * 11, quartzSlab);

                putSlot(map, slots, sign * 11, 34, c, blank, ROLE_CABIN_SLOT, cabinMatcher);
                putSlot(map, slots, sign * 11, 35, c, blank, ROLE_CABIN_SLOT, cabinMatcher);
                put(map, sign * 11, 36, c, c == 0 ? seaLantern : sakuraCrystal);
                put(map, sign * 11, 37, c, quartzSlab);
            }
        }
        // 4 Diagonal Shrines at oct == 11: 3 cols × 2 tall (ty = 34..35) = 24 slots + capped trim -> Total 48!
        int[][] diagShrines = {{7, 9}, {8, 8}, {9, 7}};
        for (int sx : new int[]{-1, 1}) {
            for (int sz : new int[]{-1, 1}) {
                for (int i = 0; i < diagShrines.length; i++) {
                    int cx = sx * diagShrines[i][0];
                    int cz = sz * diagShrines[i][1];
                    putSlot(map, slots, cx, 34, cz, blank, ROLE_CABIN_SLOT, cabinMatcher);
                    putSlot(map, slots, cx, 35, cz, blank, ROLE_CABIN_SLOT, cabinMatcher);
                    put(map, cx, 36, cz, i == 1 ? seaLantern : sakuraCrystal);
                    put(map, cx, 37, cz, quartzSlab);
                }
            }
        }
    }

    private static void placeCornerButtresses(
            Map<BlockPos, BlockState> map, int octDist, int yMin, int yMax,
            BlockState casing, BlockState cap, BlockState crystal, BlockState lantern
    ) {
        // Exact 8 octagon corners matching the smooth v7 OBJ buttresses (ang = pi/8 + i*pi/4)
        int minor = (int) Math.round(octDist * 0.4142);
        int[][] dirs = {
                {octDist, minor}, {octDist, -minor}, {-octDist, minor}, {-octDist, -minor},
                {minor, octDist}, {-minor, octDist}, {minor, -octDist}, {-minor, -octDist}
        };
        for (int[] d : dirs) {
            for (int ty = yMin; ty <= yMax; ty++) {
                put(map, d[0], ty, d[1], ty == yMax ? cap : (ty % 5 == 0 ? lantern : casing));
            }
            put(map, d[0], yMax + 1, d[1], crystal);
        }
    }

    // ==================== Runtime Multiblock Validator ====================

    public static ValidationResult validate(Level level, BlockPos controllerPos, Direction facing) {
        MultiblockBlueprint bp = get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int ox = controllerPos.getX();
        int oy = controllerPos.getY();
        int oz = controllerPos.getZ();

        BlockPos lecternPos = null;
        BlockPos wirelessPos = null;
        BlockPos ioPortPos = null;
        BlockPos anchorPos = null;
        boolean hasAnchor = false;
        BlockPos apothicPos = null;
        boolean hasApothic = false;

        int lecternCount = 0;
        int wirelessCount = 0;
        int ioPortCount = 0;
        int anchorCount = 0;
        int apothicCount = 0;
        int centralSlotCount = 0;

        List<BlockPos> storage = new ArrayList<>(EXPECTED_STORAGE_SLOTS);
        List<BlockPos> request = new ArrayList<>(EXPECTED_REQUEST_SLOTS);
        List<BlockPos> quantum = new ArrayList<>(EXPECTED_QUANTUM_CRAFTER_SLOTS);
        List<BlockPos> channel = new ArrayList<>(EXPECTED_CHANNEL_SLOTS);
        List<BlockPos> cabin = new ArrayList<>(EXPECTED_CABIN_SLOTS);
        List<BlockPos> allFunc = new ArrayList<>();

        for (MultiblockBlueprint.Entry entry : bp.getEntries()) {
            MultiblockBlueprint.setTransformed(cursor, ox, oy, oz, entry.localOffset(), facing);
            if (!level.isLoaded(cursor)) {
                return ValidationResult.unloaded();
            }
            BlockState actual = level.getBlockState(cursor);
            if (!entry.matcher().matches(actual)) {
                BlockPos fail = cursor.immutable();
                return ValidationResult.invalid(fail,
                        Component.translatable("tooltip.sakuramemorial.mnemosyne.missing_block",
                                entry.matcher().describeExpected(), fail.getX(), fail.getY(), fail.getZ()));
            }
            String role = entry.role();
            if (ROLE_STRUCTURE.equals(role) || ROLE_CORE.equals(role) || ROLE_VFX_AIR.equals(role)) {
                continue;
            }
            BlockPos imm = cursor.immutable();
            allFunc.add(imm);
            switch (role) {
                case ROLE_LECTERN -> {
                    if (actual.is(MnemosyneUnitKind.LECTERN.getBlock())) {
                        lecternCount++;
                        lecternPos = imm;
                    }
                }
                case ROLE_CENTRAL_HALL_SLOT -> {
                    centralSlotCount++;
                    if (actual.is(MnemosyneUnitKind.WIRELESS.getBlock())) {
                        wirelessCount++;
                        wirelessPos = imm;
                    } else if (actual.is(MnemosyneUnitKind.IO_PORT.getBlock())) {
                        ioPortCount++;
                        ioPortPos = imm;
                    } else if (actual.is(MnemosyneUnitKind.ANCHOR.getBlock())) {
                        anchorCount++;
                        anchorPos = imm;
                        hasAnchor = true;
                    } else if (MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered()
                            && actual.is(MnemosyneUnitKind.APOTHIC_ENCHANTING.getBlock())) {
                        apothicCount++;
                        apothicPos = imm;
                        hasApothic = true;
                    }
                }
                case ROLE_APOTHIC_SLOT -> {
                    apothicPos = imm;
                    if (MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered()
                            && actual.is(MnemosyneUnitKind.APOTHIC_ENCHANTING.getBlock())) {
                        apothicCount++;
                        hasApothic = true;
                    }
                }
                case ROLE_STORAGE_SLOT -> storage.add(imm);
                case ROLE_REQUEST_SLOT -> request.add(imm);
                case ROLE_QUANTUM_CRAFTER_SLOT -> quantum.add(imm);
                case ROLE_CHANNEL_SLOT -> channel.add(imm);
                case ROLE_CABIN_SLOT -> cabin.add(imm);
                default -> {}
            }
        }

        if (centralSlotCount != EXPECTED_CENTRAL_HALL_SLOTS
                || storage.size() != EXPECTED_STORAGE_SLOTS
                || request.size() != EXPECTED_REQUEST_SLOTS
                || quantum.size() != EXPECTED_QUANTUM_CRAFTER_SLOTS
                || channel.size() != EXPECTED_CHANNEL_SLOTS
                || cabin.size() != EXPECTED_CABIN_SLOTS) {
            return ValidationResult.invalid(controllerPos,
                    Component.translatable("tooltip.sakuramemorial.mnemosyne.invalid_layout"));
        }

        if (lecternCount > 1) {
            return ValidationResult.invalid(controllerPos,
                    Component.translatable("tooltip.sakuramemorial.mnemosyne.duplicate_central_unit",
                            MnemosyneUnitKind.LECTERN.getBlock().getName()));
        }
        if (wirelessCount > 1) {
            return ValidationResult.invalid(controllerPos,
                    Component.translatable("tooltip.sakuramemorial.mnemosyne.duplicate_central_unit",
                            MnemosyneUnitKind.WIRELESS.getBlock().getName()));
        }
        if (ioPortCount > 1) {
            return ValidationResult.invalid(controllerPos,
                    Component.translatable("tooltip.sakuramemorial.mnemosyne.duplicate_central_unit",
                            MnemosyneUnitKind.IO_PORT.getBlock().getName()));
        }
        if (anchorCount > 1) {
            return ValidationResult.invalid(controllerPos,
                    Component.translatable("tooltip.sakuramemorial.mnemosyne.duplicate_central_unit",
                            MnemosyneUnitKind.ANCHOR.getBlock().getName()));
        }
        if (apothicCount > 1 && MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered()) {
            return ValidationResult.invalid(controllerPos,
                    Component.translatable("tooltip.sakuramemorial.mnemosyne.duplicate_central_unit",
                            MnemosyneUnitKind.APOTHIC_ENCHANTING.getBlock().getName()));
        }

        return new ValidationResult(
                MultiblockBlueprint.Status.VALID, null, null,
                lecternPos, wirelessPos, ioPortPos, anchorPos, hasAnchor, apothicPos, hasApothic,
                List.copyOf(storage), List.copyOf(request), List.copyOf(quantum),
                List.copyOf(channel), List.copyOf(cabin), List.copyOf(allFunc)
        );
    }
}
