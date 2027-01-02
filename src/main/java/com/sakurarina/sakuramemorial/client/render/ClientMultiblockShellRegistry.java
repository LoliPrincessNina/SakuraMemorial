package com.sakurarina.sakuramemorial.client.render;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.sakurarina.sakuramemorial.mixin.LevelRendererAccessor;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Thread-safe client registry of multiblock constituent block positions whose vanilla/Sodium
 * block models are hidden while that specific multiblock instance has its Custom 3D Model mode enabled.
 * <p>
 * Uses exact controller-relative {@link MultiblockBlueprint.Entry#localOffset()} coordinates directly
 * from each blueprint so every constituent block (casings, glass, controller, units, vanilla blocks)
 * aligns 1:1 with zero offset drift.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class ClientMultiblockShellRegistry {

    public enum StructureKind {
        SOMNIUM_PLANISPHERE,
        ASTRAL_SPIRE,
        PERMAFROST_PANTHEON,
        SAKURA_WONDERLAND,
        MNEMOSYNE_ATHENAEUM
    }

    private static final long LEASE_TIMEOUT_TICKS = 20L;
    private static final long READY_SETTLE_TICKS = 3L;

    private static volatile boolean hasAnyHidden = false;
    private static volatile ResourceKey<Level> activeDimension = null;
    private static volatile long clientTickCounter = 0L;

    private static final Set<Long> HIDDEN_POSITIONS = ConcurrentHashMap.newKeySet();
    private static final Map<Long, ActiveEntry> ACTIVE_STRUCTURES = new ConcurrentHashMap<>();
    private static final Map<StructureKind, BlockPos[]> LOCAL_OFFSET_CACHE = new EnumMap<>(StructureKind.class);

    private static final class ActiveEntry {
        final StructureKind kind;
        final Direction facing;
        final long[] worldPositions;
        final long[] affectedSections;
        final long[] coveredChunks;
        final long[] samplePositions;
        final long registeredTick;
        volatile long lastSeenTick;
        volatile boolean allChunksLoaded = false;
        volatile boolean hiddenApplied = false;
        volatile long allChunksLoadedTick = -1L;
        boolean didPostReadyRedirty = false;

        ActiveEntry(
                StructureKind kind,
                Direction facing,
                long[] worldPositions,
                long[] affectedSections,
                long[] coveredChunks,
                long[] samplePositions,
                long tick
        ) {
            this.kind = kind;
            this.facing = facing;
            this.worldPositions = worldPositions;
            this.affectedSections = affectedSections;
            this.coveredChunks = coveredChunks;
            this.samplePositions = samplePositions;
            this.registeredTick = tick;
            this.lastSeenTick = tick;
        }

        boolean coversChunk(long chunkKey) {
            for (long c : coveredChunks) {
                if (c == chunkKey) {
                    return true;
                }
            }
            return false;
        }
    }

    private ClientMultiblockShellRegistry() {
    }

    /**
     * Fast, thread-safe check called by both vanilla BlockRenderDispatcher and Sodium BlockRenderer worker threads.
     */
    public static boolean isHidden(BlockPos pos) {
        if (!hasAnyHidden) {
            return false;
        }
        return HIDDEN_POSITIONS.contains(pos.asLong());
    }

    /**
     * Allocation-free coordinate check for hot chunk-meshing &amp; face-occlusion loops.
     */
    public static boolean isHidden(int x, int y, int z) {
        if (!hasAnyHidden) {
            return false;
        }
        return HIDDEN_POSITIONS.contains(BlockPos.asLong(x, y, z));
    }

    /**
     * Registers/refreshes the structure entry and returns {@code true} only once EVERY chunk
     * and sampled constituent block of the multiblock is loaded on the client and chunk
     * sections have settled after a priority remesh, preventing half-loaded Z-fighting
     * and invisible holes at the edge of render distance.
     */
    public static boolean markActiveAndCheckReady(Level level, BlockPos controllerPos, Direction facing, StructureKind kind) {
        if (level == null || !level.isClientSide) {
            return false;
        }
        markActive(level, controllerPos, facing, kind);
        ActiveEntry entry = ACTIVE_STRUCTURES.get(controllerPos.asLong());
        if (entry == null) {
            return false;
        }
        boolean readyNow = areAllStructureBlocksLoaded(level, entry);
        if (!readyNow) {
            if (entry.hiddenApplied) {
                entry.hiddenApplied = false;
                rebuildHiddenSet();
                markSectionsDirty(entry.affectedSections, true);
            }
            entry.allChunksLoaded = false;
            entry.allChunksLoadedTick = -1L;
            entry.didPostReadyRedirty = false;
            return false;
        }
        if (!entry.allChunksLoaded || !entry.hiddenApplied) {
            entry.allChunksLoaded = true;
            entry.hiddenApplied = true;
            entry.allChunksLoadedTick = clientTickCounter;
            entry.didPostReadyRedirty = false;
            for (long p : entry.worldPositions) {
                HIDDEN_POSITIONS.add(p);
            }
            hasAnyHidden = !HIDDEN_POSITIONS.isEmpty();
            markSectionsDirty(entry.affectedSections, true);
        }
        return (clientTickCounter - entry.allChunksLoadedTick) >= READY_SETTLE_TICKS;
    }

    private static boolean areAllStructureBlocksLoaded(Level level, ActiveEntry entry) {
        for (long chunkKey : entry.coveredChunks) {
            if (!level.hasChunk(ChunkPos.getX(chunkKey), ChunkPos.getZ(chunkKey))) {
                return false;
            }
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (long packedPos : entry.samplePositions) {
            cursor.set(packedPos);
            if (!level.isLoaded(cursor) || level.getBlockState(cursor).isAir()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Registers or refreshes a formed multiblock's hidden shell lease.
     * Called from the client render thread when this specific multiblock has Custom 3D Model enabled.
     */
    public static void markActive(Level level, BlockPos controllerPos, Direction facing, StructureKind kind) {
        if (level == null || !level.isClientSide) {
            return;
        }
        if (DreamwandAnimationRenderer.isDismantling(controllerPos)) {
            markInactive(controllerPos);
            return;
        }
        ResourceKey<Level> dim = level.dimension();
        if (activeDimension != dim) {
            clearAllAndMarkDirty();
            activeDimension = dim;
        }
        long key = controllerPos.asLong();
        ActiveEntry existing = ACTIVE_STRUCTURES.get(key);
        if (existing != null && existing.kind == kind && existing.facing == facing) {
            existing.lastSeenTick = clientTickCounter;
            return;
        }
        if (existing != null) {
            unregisterInternal(key, existing);
        }

        BlockPos[] locals = getLocalOffsets(kind);
        long[] worldPos = new long[locals.length];
        Set<Long> sections = new HashSet<>();
        Set<Long> chunks = new HashSet<>();
        for (int i = 0; i < locals.length; i++) {
            BlockPos off = MultiblockBlueprint.transformOffset(locals[i], facing);
            int wx = controllerPos.getX() + off.getX();
            int wy = controllerPos.getY() + off.getY();
            int wz = controllerPos.getZ() + off.getZ();
            worldPos[i] = BlockPos.asLong(wx, wy, wz);
            int sx = wx >> 4;
            int sy = wy >> 4;
            int sz = wz >> 4;
            chunks.add(ChunkPos.asLong(sx, sz));
            sections.add(SectionPos.asLong(sx, sy, sz));
            // Also include immediate neighbor sections when a block sits on a section boundary
            // so adjacent terrain/grass faces and VisGraph occlusion always rebuild cleanly.
            if ((wx & 15) == 0) sections.add(SectionPos.asLong(sx - 1, sy, sz));
            if ((wx & 15) == 15) sections.add(SectionPos.asLong(sx + 1, sy, sz));
            if ((wy & 15) == 0) sections.add(SectionPos.asLong(sx, sy - 1, sz));
            if ((wy & 15) == 15) sections.add(SectionPos.asLong(sx, sy + 1, sz));
            if ((wz & 15) == 0) sections.add(SectionPos.asLong(sx, sy, sz - 1));
            if ((wz & 15) == 15) sections.add(SectionPos.asLong(sx, sy, sz + 1));
        }
        long[] secArr = new long[sections.size()];
        int idx = 0;
        for (Long s : sections) {
            secArr[idx++] = s;
        }
        long[] chunkArr = new long[chunks.size()];
        idx = 0;
        for (Long c : chunks) {
            chunkArr[idx++] = c;
        }
        int sampleCount = Math.min(16, worldPos.length);
        long[] samples = new long[sampleCount];
        if (sampleCount > 0) {
            for (int i = 0; i < sampleCount; i++) {
                int posIdx = (int) ((long) i * (worldPos.length - 1) / Math.max(1, sampleCount - 1));
                samples[i] = worldPos[posIdx];
            }
        }

        ActiveEntry entry = new ActiveEntry(kind, facing, worldPos, secArr, chunkArr, samples, clientTickCounter);
        ACTIVE_STRUCTURES.put(key, entry);
        if (areAllStructureBlocksLoaded(level, entry)) {
            entry.allChunksLoaded = true;
            entry.hiddenApplied = true;
            entry.allChunksLoadedTick = clientTickCounter;
            for (long p : worldPos) {
                HIDDEN_POSITIONS.add(p);
            }
            hasAnyHidden = !HIDDEN_POSITIONS.isEmpty();
            markSectionsDirty(secArr, true);
        }
    }

    /**
     * Explicitly unregisters a controller (e.g. when switched back to block view or unformed) and restores blocks.
     */
    public static void markInactive(BlockPos controllerPos) {
        long key = controllerPos.asLong();
        ActiveEntry existing = ACTIVE_STRUCTURES.get(key);
        if (existing != null) {
            unregisterInternal(key, existing);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        clientTickCounter++;
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        if (level == null) {
            if (!ACTIVE_STRUCTURES.isEmpty()) {
                ACTIVE_STRUCTURES.clear();
                HIDDEN_POSITIONS.clear();
                hasAnyHidden = false;
                activeDimension = null;
            }
            return;
        }
        if (activeDimension != null && activeDimension != level.dimension()) {
            clearAllAndMarkDirty();
            activeDimension = level.dimension();
            return;
        }
        if (ACTIVE_STRUCTURES.isEmpty()) {
            return;
        }

        long now = clientTickCounter;
        List<Long> expired = null;
        for (var e : ACTIVE_STRUCTURES.entrySet()) {
            ActiveEntry ae = e.getValue();
            if (now - ae.lastSeenTick > LEASE_TIMEOUT_TICKS) {
                if (isStructureStillValid(mc, level, e.getKey(), ae)) {
                    ae.lastSeenTick = now;
                } else {
                    if (expired == null) {
                        expired = new ArrayList<>();
                    }
                    expired.add(e.getKey());
                    continue;
                }
            }
            // Follow-up dirty pass catches adjacent chunks that were mid-meshing on Sodium
            // worker threads when hiddenApplied first flipped true.
            if (ae.allChunksLoaded && ae.hiddenApplied && !ae.didPostReadyRedirty && (now - ae.allChunksLoadedTick) >= 6L) {
                ae.didPostReadyRedirty = true;
                markSectionsDirty(ae.affectedSections, true);
            }
        }
        if (expired != null) {
            for (Long key : expired) {
                ActiveEntry removed = ACTIVE_STRUCTURES.get(key);
                if (removed != null) {
                    unregisterInternal(key, removed);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onClientChunkLoad(ChunkEvent.Load event) {
        if (!hasAnyHidden || !(event.getLevel() instanceof ClientLevel)) {
            return;
        }
        ChunkPos cp = event.getChunk().getPos();
        long chunkKey = cp.toLong();
        Minecraft mc = Minecraft.getInstance();
        if (mc.levelRenderer == null) {
            return;
        }
        for (ActiveEntry ae : ACTIVE_STRUCTURES.values()) {
            if (!ae.coversChunk(chunkKey)) {
                continue;
            }
            for (long sec : ae.affectedSections) {
                int sx = SectionPos.x(sec);
                int sz = SectionPos.z(sec);
                if (Math.abs(sx - cp.x) <= 1 && Math.abs(sz - cp.z) <= 1) {
                    ((LevelRendererAccessor) mc.levelRenderer)
                            .sakuramemorial$setSectionDirty(sx, SectionPos.y(sec), sz, true);
                }
            }
        }
    }

    private static boolean isStructureStillValid(Minecraft mc, ClientLevel level, long key, ActiveEntry ae) {
        BlockPos pos = BlockPos.of(key);
        if (!level.isLoaded(pos)) {
            return false;
        }
        if (mc.player != null && mc.player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 384.0 * 384.0) {
            return false;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || be.isRemoved()) {
            return false;
        }
        return switch (ae.kind) {
            case SOMNIUM_PLANISPHERE -> be instanceof SomniumPlanisphereControllerBlockEntity c
                    && c.isFormed() && c.isShowCustomModel() && c.getFacing() == ae.facing;
            case SAKURA_WONDERLAND -> be instanceof SakuraWonderlandCoreBlockEntity c
                    && c.isFormed() && c.isShowCustomModel() && c.getFacing() == ae.facing;
            case MNEMOSYNE_ATHENAEUM -> be instanceof MnemosyneAthenaeumCoreBlockEntity c
                    && c.isFormed() && c.isShowCustomModel() && c.getFacing() == ae.facing;
            case ASTRAL_SPIRE -> be instanceof AstralSpireControllerBlockEntity c
                    && c.isFormed() && c.isShowCustomModel() && c.getFacing() == ae.facing;
            case PERMAFROST_PANTHEON -> be instanceof PermafrostPantheonControllerBlockEntity c
                    && c.isFormed() && c.isShowCustomModel() && c.getFacing() == ae.facing;
        };
    }

    private static void unregisterInternal(long key, ActiveEntry entry) {
        ACTIVE_STRUCTURES.remove(key);
        rebuildHiddenSet();
        markSectionsDirty(entry.affectedSections, true);
    }

    private static void clearAllAndMarkDirty() {
        Set<Long> allSections = new HashSet<>();
        for (ActiveEntry e : ACTIVE_STRUCTURES.values()) {
            for (long s : e.affectedSections) {
                allSections.add(s);
            }
        }
        ACTIVE_STRUCTURES.clear();
        HIDDEN_POSITIONS.clear();
        hasAnyHidden = false;
        if (!allSections.isEmpty()) {
            long[] arr = new long[allSections.size()];
            int i = 0;
            for (Long s : allSections) {
                arr[i++] = s;
            }
            markSectionsDirty(arr, true);
        }
    }

    private static void rebuildHiddenSet() {
        HIDDEN_POSITIONS.clear();
        for (ActiveEntry e : ACTIVE_STRUCTURES.values()) {
            if (!e.hiddenApplied) {
                continue;
            }
            for (long p : e.worldPositions) {
                HIDDEN_POSITIONS.add(p);
            }
        }
        hasAnyHidden = !HIDDEN_POSITIONS.isEmpty();
    }

    private static void markSectionsDirty(long[] sections, boolean immediate) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.levelRenderer == null) {
            return;
        }
        for (long sec : sections) {
            ((LevelRendererAccessor) mc.levelRenderer).sakuramemorial$setSectionDirty(
                    SectionPos.x(sec),
                    SectionPos.y(sec),
                    SectionPos.z(sec),
                    immediate
            );
        }
    }

    private static synchronized BlockPos[] getLocalOffsets(StructureKind kind) {
        BlockPos[] cached = LOCAL_OFFSET_CACHE.get(kind);
        if (cached != null) {
            return cached;
        }
        MultiblockBlueprint bp = switch (kind) {
            case SOMNIUM_PLANISPHERE -> SomniumPlanisphereBlueprint.get();
            case ASTRAL_SPIRE -> AstralSpireBlueprint.get();
            case PERMAFROST_PANTHEON -> PermafrostPantheonBlueprint.get();
            case SAKURA_WONDERLAND -> SakuraWonderlandBlueprint.get();
            case MNEMOSYNE_ATHENAEUM -> MnemosyneAthenaeumBlueprint.get();
        };
        List<BlockPos> list = new ArrayList<>(bp.getEntries().size());
        for (MultiblockBlueprint.Entry entry : bp.getEntries()) {
            String role = entry.role();
            if ("vfx_air".equals(role) || "core_air".equals(role) || entry.matcher().canonicalState().isAir()) {
                continue;
            }
            list.add(entry.localOffset().immutable());
        }
        BlockPos[] arr = list.toArray(BlockPos[]::new);
        LOCAL_OFFSET_CACHE.put(kind, arr);
        return arr;
    }
}
