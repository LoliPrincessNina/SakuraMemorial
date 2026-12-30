package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.PermafrostPantheonUnitBlock;
import com.sakurarina.sakuramemorial.block.SomniumPlanisphereUnitBlock;
import com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandUnitBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.sakurarina.sakuramemorial.item.DreamwandAnimationMode;
import com.sakurarina.sakuramemorial.item.DreamwandBlueprint;
import com.sakurarina.sakuramemorial.item.DreamwandData;
import com.sakurarina.sakuramemorial.item.DreamwandItem;
import com.sakurarina.sakuramemorial.network.SyncDreamwandAnimationPayload;
import com.sakurarina.sakuramemorial.util.WirelessLinkHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Server-tick scheduler that performs Dreamwand automated multiblock construction:
 * <ul>
 *   <li>Strictly bottom-to-top ({@code Y} ascending).</li>
 *   <li>Rate-limited to {@link #MAX_BLOCKS_PER_TICK} placed blocks per tick per task.</li>
 *   <li>Never destroys obstructing non-air player blocks; skips them and reports a summary.</li>
 *   <li>Draws materials from player inventory first, then the bound ME network (zero AE energy cost).</li>
 *   <li>Fills configurable unit slots with the highest available tier respecting structure caps, falling back to Blank Units.</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class DreamwandBuildManager {

    public static final int MAX_BLOCKS_PER_TICK = 256;
    private static final int MAX_INSPECT_PER_TICK = 2048;

    private static final Map<GlobalPos, BuildTask> ACTIVE_TASKS = new LinkedHashMap<>();
    private static final Map<GlobalPos, DismantleTask> ACTIVE_DISMANTLE_TASKS = new LinkedHashMap<>();

    // Cached priority lists (highest tier first)
    private static final PermafrostPantheonUnitKind[] PANTHEON_SPEED_PRIORITY = {
            PermafrostPantheonUnitKind.SPEED_GENESIS,
            PermafrostPantheonUnitKind.SPEED_FATHOMLESS,
            PermafrostPantheonUnitKind.SPEED_MIRACLE,
            PermafrostPantheonUnitKind.SPEED_MEMORIAL,
            PermafrostPantheonUnitKind.SPEED_ASTRAL,
            PermafrostPantheonUnitKind.SPEED_GLACIAL,
            PermafrostPantheonUnitKind.SPEED_SAKURA
    };
    private static final PermafrostPantheonUnitKind[] PANTHEON_PARALLEL_PRIORITY = {
            PermafrostPantheonUnitKind.PARALLEL_GENESIS,
            PermafrostPantheonUnitKind.PARALLEL_FATHOMLESS,
            PermafrostPantheonUnitKind.PARALLEL_MIRACLE,
            PermafrostPantheonUnitKind.PARALLEL_MEMORIAL,
            PermafrostPantheonUnitKind.PARALLEL_ASTRAL,
            PermafrostPantheonUnitKind.PARALLEL_GLACIAL,
            PermafrostPantheonUnitKind.PARALLEL_SAKURA
    };
    private static final PermafrostPantheonUnitKind[] PANTHEON_THREAD_PRIORITY = {
            PermafrostPantheonUnitKind.THREAD_GENESIS,
            PermafrostPantheonUnitKind.THREAD_FATHOMLESS,
            PermafrostPantheonUnitKind.THREAD_MIRACLE,
            PermafrostPantheonUnitKind.THREAD_MEMORIAL,
            PermafrostPantheonUnitKind.THREAD_ASTRAL,
            PermafrostPantheonUnitKind.THREAD_GLACIAL,
            PermafrostPantheonUnitKind.THREAD_SAKURA
    };

    private static final SomniumPlanisphereUnitKind[] SOMNIUM_STORAGE_PRIORITY = {
            SomniumPlanisphereUnitKind.STORAGE_MIRACLE,
            SomniumPlanisphereUnitKind.STORAGE_MEMORIAL,
            SomniumPlanisphereUnitKind.STORAGE_ASTRAL,
            SomniumPlanisphereUnitKind.STORAGE_GLACIAL,
            SomniumPlanisphereUnitKind.STORAGE_SAKURA
    };
    private static final SomniumPlanisphereUnitKind[] SOMNIUM_PARALLEL_PRIORITY = {
            SomniumPlanisphereUnitKind.PARALLEL_GENESIS,
            SomniumPlanisphereUnitKind.PARALLEL_FATHOMLESS,
            SomniumPlanisphereUnitKind.PARALLEL_MIRACLE,
            SomniumPlanisphereUnitKind.PARALLEL_MEMORIAL,
            SomniumPlanisphereUnitKind.PARALLEL_ASTRAL,
            SomniumPlanisphereUnitKind.PARALLEL_GLACIAL,
            SomniumPlanisphereUnitKind.PARALLEL_SAKURA
    };

    private static final SakuraWonderlandUnitKind[] WONDERLAND_SPEED_PRIORITY = {
            SakuraWonderlandUnitKind.SPEED_GENESIS,
            SakuraWonderlandUnitKind.SPEED_FATHOMLESS,
            SakuraWonderlandUnitKind.SPEED_MIRACLE,
            SakuraWonderlandUnitKind.SPEED_MEMORIAL,
            SakuraWonderlandUnitKind.SPEED_ASTRAL,
            SakuraWonderlandUnitKind.SPEED_GLACIAL,
            SakuraWonderlandUnitKind.SPEED_SAKURA
    };
    private static final SakuraWonderlandUnitKind[] WONDERLAND_PARALLEL_PRIORITY = {
            SakuraWonderlandUnitKind.PARALLEL_GENESIS,
            SakuraWonderlandUnitKind.PARALLEL_FATHOMLESS,
            SakuraWonderlandUnitKind.PARALLEL_MIRACLE,
            SakuraWonderlandUnitKind.PARALLEL_MEMORIAL,
            SakuraWonderlandUnitKind.PARALLEL_ASTRAL,
            SakuraWonderlandUnitKind.PARALLEL_GLACIAL,
            SakuraWonderlandUnitKind.PARALLEL_SAKURA
    };
    private static final SakuraWonderlandUnitKind[] WONDERLAND_THREAD_PRIORITY = {
            SakuraWonderlandUnitKind.THREAD_GENESIS,
            SakuraWonderlandUnitKind.THREAD_FATHOMLESS,
            SakuraWonderlandUnitKind.THREAD_MIRACLE,
            SakuraWonderlandUnitKind.THREAD_MEMORIAL,
            SakuraWonderlandUnitKind.THREAD_ASTRAL,
            SakuraWonderlandUnitKind.THREAD_GLACIAL,
            SakuraWonderlandUnitKind.THREAD_SAKURA
    };

    private DreamwandBuildManager() {
    }

    public static void startBuild(
            ServerLevel level,
            ServerPlayer player,
            ItemStack wandStack,
            DreamwandBlueprint blueprintType,
            BlockPos controllerPos,
            Direction facing
    ) {
        GlobalPos key = GlobalPos.of(level.dimension(), controllerPos);
        if (ACTIVE_TASKS.containsKey(key) || ACTIVE_DISMANTLE_TASKS.containsKey(key)) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.dreamwand.build_already_running")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        MultiblockBlueprint blueprint = blueprintType.getBlueprint();
        if (blueprint == null) {
            return;
        }

        List<PlannedBlock> queue = new ArrayList<>(blueprint.getEntries().size());
        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            if (blueprintType.isControllerRole(entry.role())
                    || blueprintType.isFreeAccessRole(entry.role())
                    || blueprintType.isRequiredAirRole(entry.role())) {
                continue;
            }
            BlockPos worldPos = MultiblockBlueprint.toWorldPos(controllerPos, entry.localOffset(), facing);
            queue.add(new PlannedBlock(worldPos, entry));
        }
        // Strictly bottom-to-top by Y ascending (tie-break by X then Z for clean wave build)
        queue.sort(Comparator
                .comparingInt((PlannedBlock pb) -> pb.worldPos.getY())
                .thenComparingInt(pb -> pb.worldPos.getX())
                .thenComparingInt(pb -> pb.worldPos.getZ()));

        UnitFillState fillState = UnitFillState.scanExisting(level, blueprintType, queue);
        DreamwandData wandData = DreamwandItem.getData(wandStack);
        DreamwandAnimationMode animMode = wandData.animationMode();
        int durationTicks = wandData.animationTicks();
        GlobalPos linkedAccessPoint = DreamwandItem.getLinkedPosition(wandStack);

        int initUnloaded = 0;
        int initConflicts = 0;
        List<PlannedBlock> taskQueue = queue;
        if (animMode != DreamwandAnimationMode.INSTANT) {
            List<PlannedBlock> actionable = new ArrayList<>(queue.size());
            for (PlannedBlock pb : queue) {
                BlockPos wp = pb.worldPos;
                if (!level.isInWorldBounds(wp) || !level.isLoaded(wp)) {
                    initUnloaded++;
                    continue;
                }
                BlockState existing = level.getBlockState(wp);
                if (pb.entry.matcher().matches(existing)) {
                    continue;
                }
                if (!existing.isAir()) {
                    initConflicts++;
                    continue;
                }
                actionable.add(pb);
            }
            double[] centerXZ = computeStructureCenterXZ(blueprint, controllerPos, facing);
            actionable.sort(Comparator
                    .comparingInt((PlannedBlock pb) -> pb.worldPos.getY())
                    .thenComparingDouble(pb -> distSqXZ(pb.worldPos, centerXZ[0], centerXZ[1])));
            taskQueue = actionable;
        }

        BuildTask task = new BuildTask(
                level.dimension(),
                controllerPos.immutable(),
                facing,
                blueprintType,
                player.getUUID(),
                linkedAccessPoint,
                taskQueue,
                fillState,
                animMode,
                durationTicks,
                initConflictOrUnloaded(initConflicts),
                initConflictOrUnloaded(initUnloaded)
        );
        if (animMode != DreamwandAnimationMode.INSTANT && taskQueue.isEmpty()) {
            task.finish(level, player);
            return;
        }
        ACTIVE_TASKS.put(key, task);
        if (animMode != DreamwandAnimationMode.INSTANT) {
            sendAnimPacket(level, controllerPos, facing,
                    SyncDreamwandAnimationPayload.STATUS_UPDATE,
                    animMode, false, blueprintType, 0.0F, task.initialScanY(), task.flightLead,
                    List.of(), List.of(), List.of(), List.of());
        }

        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.dreamwand.build_started", blueprintType.displayName())
                        .withStyle(ChatFormatting.AQUA),
                true
        );
        level.playSound(null, controllerPos,
                com.sakurarina.sakuramemorial.sound.ModSounds.DREAMWAND_BUILD_START.get(), SoundSource.PLAYERS, 0.85F, 1.0F);
    }

    private static int initConflictOrUnloaded(int v) {
        return Math.max(0, v);
    }

    private static double[] computeStructureCenterXZ(
            MultiblockBlueprint blueprint, BlockPos controllerPos, Direction facing
    ) {
        if (blueprint == null || blueprint.getEntries().isEmpty()) {
            return new double[]{controllerPos.getX() + 0.5, controllerPos.getZ() + 0.5};
        }
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (MultiblockBlueprint.Entry e : blueprint.getEntries()) {
            BlockPos p = e.localOffset();
            if (p.getX() < minX) minX = p.getX();
            if (p.getX() > maxX) maxX = p.getX();
            if (p.getZ() < minZ) minZ = p.getZ();
            if (p.getZ() > maxZ) maxZ = p.getZ();
        }
        int localCx = Math.round((minX + maxX) * 0.5F);
        int localCz = Math.round((minZ + maxZ) * 0.5F);
        BlockPos rotated = MultiblockBlueprint.transformOffset(new BlockPos(localCx, 0, localCz), facing);
        return new double[]{controllerPos.getX() + rotated.getX() + 0.5, controllerPos.getZ() + rotated.getZ() + 0.5};
    }

    private static double distSqXZ(BlockPos a, double cx, double cz) {
        double dx = (a.getX() + 0.5) - cx;
        double dz = (a.getZ() + 0.5) - cz;
        return dx * dx + dz * dz;
    }

    /**
     * Exact Y-layer-synchronized sweep schedule so every block placed/removed on tick {@code t}
     * strictly lies at {@code floor(scanY)} currently intersected by the magic circle plane.
     */
    private static final class LayerSweepSchedule {
        private record Segment(int startIdx, int endIdx, float yStart, float yEnd, double cumStart, double cumEnd) {
        }

        private final List<Segment> segments;
        private final int totalSize;

        private LayerSweepSchedule(List<Segment> segments, int totalSize) {
            this.segments = segments;
            this.totalSize = totalSize;
        }

        static LayerSweepSchedule build(List<PlannedBlock> queue, boolean dismantle, float fallbackY) {
            int n = queue.size();
            if (n == 0) {
                return new LayerSweepSchedule(List.of(new Segment(0, 0, fallbackY, fallbackY, 0.0, 1.0)), 0);
            }
            List<Segment> raw = new ArrayList<>();
            List<Double> weights = new ArrayList<>();
            int runStart = 0;
            float prevYEnd = Float.NaN;
            while (runStart < n) {
                int layerY = queue.get(runStart).worldPos.getY();
                int runEnd = runStart + 1;
                while (runEnd < n && queue.get(runEnd).worldPos.getY() == layerY) {
                    runEnd++;
                }
                int count = runEnd - runStart;
                float yStart = dismantle ? (layerY + 1.0F) : (float) layerY;
                float yEnd = dismantle ? (float) layerY : (layerY + 1.0F);
                if (!Float.isNaN(prevYEnd)) {
                    float gap = dismantle ? (prevYEnd - yStart) : (yStart - prevYEnd);
                    if (gap > 0.01F) {
                        raw.add(new Segment(runStart, runStart, prevYEnd, yStart, 0.0, 0.0));
                        weights.add(gap * 1.2);
                    }
                }
                raw.add(new Segment(runStart, runEnd, yStart, yEnd, 0.0, 0.0));
                weights.add(Math.pow(count, 0.45));
                prevYEnd = yEnd;
                runStart = runEnd;
            }
            double totalW = 0.0;
            for (double w : weights) {
                totalW += w;
            }
            if (totalW <= 1e-9) {
                totalW = 1.0;
            }
            List<Segment> normalized = new ArrayList<>(raw.size());
            double cum = 0.0;
            for (int i = 0; i < raw.size(); i++) {
                Segment s = raw.get(i);
                double nextCum = (i == raw.size() - 1) ? 1.0 : (cum + weights.get(i) / totalW);
                normalized.add(new Segment(s.startIdx, s.endIdx, s.yStart, s.yEnd, cum, nextCum));
                cum = nextCum;
            }
            return new LayerSweepSchedule(normalized, n);
        }

        float initialScanY() {
            return segments.get(0).yStart;
        }

        float finalScanY() {
            return segments.get(segments.size() - 1).yEnd;
        }

        private Segment segmentAt(double p) {
            for (Segment s : segments) {
                if (p <= s.cumEnd) {
                    return s;
                }
            }
            return segments.get(segments.size() - 1);
        }

        int evalTargetIndex(int elapsed, int duration) {
            if (elapsed >= duration || totalSize == 0) {
                return totalSize;
            }
            double p = Mth.clamp((double) elapsed / Math.max(1, duration), 0.0, 1.0);
            Segment s = segmentAt(p);
            double f = Mth.clamp((p - s.cumStart) / Math.max(1e-9, s.cumEnd - s.cumStart), 0.0, 1.0);
            return s.startIdx + (int) Math.round(f * (s.endIdx - s.startIdx));
        }

        float evalScanY(int elapsed, int duration) {
            if (elapsed >= duration) {
                return finalScanY();
            }
            double p = Mth.clamp((double) elapsed / Math.max(1, duration), 0.0, 1.0);
            Segment s = segmentAt(p);
            float f = (float) Mth.clamp((p - s.cumStart) / Math.max(1e-9, s.cumEnd - s.cumStart), 0.0, 1.0);
            return Mth.lerp(f, s.yStart, s.yEnd);
        }
    }

    private static int computeFlightLead(int durationTicks) {
        return Math.min(8, Math.max(3, durationTicks / 5));
    }

    private static int targetAtStream(int t, int size, int flightLead, int durationTicks) {
        if (t <= flightLead) return 0;
        if (t >= durationTicks) return size;
        return (int) Math.round((double) (t - flightLead) * size / (durationTicks - flightLead));
    }

    private static void revalidateControllerImmediately(ServerLevel level, BlockPos controllerPos) {
        if (!level.isLoaded(controllerPos)) {
            return;
        }
        BlockEntity be = level.getBlockEntity(controllerPos);
        if (be instanceof AstralSpireControllerBlockEntity spire) {
            spire.revalidateImmediately();
        } else if (be instanceof PermafrostPantheonControllerBlockEntity pantheon) {
            pantheon.revalidateImmediately();
        } else if (be instanceof SomniumPlanisphereControllerBlockEntity planisphere) {
            planisphere.revalidateImmediately();
        } else if (be instanceof SakuraWonderlandCoreBlockEntity wonderland) {
            wonderland.revalidateImmediately();
        } else if (be instanceof com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity mnemosyne) {
            mnemosyne.forceValidateNow();
        }
    }

    private static void sendAnimPacket(
            ServerLevel level,
            BlockPos controllerPos,
            Direction facing,
            byte status,
            DreamwandAnimationMode animMode,
            boolean dismantle,
            DreamwandBlueprint blueprintType,
            float progress,
            float scanY,
            int flightTicks,
            List<Long> pPos, List<Integer> pCol,
            List<Long> lPos, List<Integer> lCol
    ) {
        SyncDreamwandAnimationPayload payload = new SyncDreamwandAnimationPayload(
                controllerPos, facing, status,
                (byte) animMode.ordinal(), dismantle, (byte) blueprintType.ordinal(),
                Mth.clamp(progress, 0.0F, 1.0F), scanY, flightTicks,
                toLongArray(pPos), toIntArray(pCol),
                toLongArray(lPos), toIntArray(lCol)
        );
        PacketDistributor.sendToPlayersTrackingChunk(level, new ChunkPos(controllerPos), payload);
    }

    private static long[] toLongArray(List<Long> list) {
        long[] arr = new long[list.size()];
        for (int i = 0; i < list.size(); i++) arr[i] = list.get(i);
        return arr;
    }

    private static int[] toIntArray(List<Integer> list) {
        int[] arr = new int[list.size()];
        for (int i = 0; i < list.size(); i++) arr[i] = list.get(i);
        return arr;
    }

    private static void sampleEntries(
            ServerLevel level,
            List<PlannedBlock> slice,
            boolean useExistingState,
            List<Long> outPos,
            List<Integer> outCol
    ) {
        int n = slice.size();
        if (n <= 0) return;
        int stride = Math.max(1, (int) Math.ceil(n / (double) SyncDreamwandAnimationPayload.MAX_SAMPLES));
        for (int i = 0; i < n && outPos.size() < SyncDreamwandAnimationPayload.MAX_SAMPLES; i += stride) {
            PlannedBlock pb = slice.get(i);
            BlockState st = useExistingState ? level.getBlockState(pb.worldPos) : pb.entry.matcher().canonicalState();
            int rgb = st.getMapColor(level, pb.worldPos).col;
            if (rgb == 0) rgb = 0xE8B8D8;
            outPos.add(pb.worldPos.asLong());
            outCol.add(rgb);
        }
    }

    /**
     * Counts how many non-air, non-controller blocks in {@code blueprint} currently match the world.
     */
    private static int countBlueprintMatches(
            ServerLevel level,
            BlockPos controllerPos,
            Direction facing,
            DreamwandBlueprint blueprintType,
            MultiblockBlueprint blueprint
    ) {
        int matches = 0;
        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            if (blueprintType.isFreeAccessRole(entry.role())
                    || blueprintType.isRequiredAirRole(entry.role())
                    || blueprintType.isControllerRole(entry.role())) {
                continue;
            }
            BlockPos wp = MultiblockBlueprint.toWorldPos(controllerPos, entry.localOffset(), facing);
            if (level.isLoaded(wp) && entry.matcher().matches(level.getBlockState(wp))) {
                matches++;
            }
        }
        return matches;
    }

    /**
     * Starts safe automated multiblock dismantling using the exact same blueprint positioning:
     * removes matching machine blocks top-to-bottom (Y descending) and dismantles the controller/core
     * <b>strictly last</b>. In Survival mode, verifies player inventory + bound ME storage have enough
     * space before removing each block; stops immediately if full so nothing is lost or left orphaned.
     * In Creative mode, removes blocks directly without cluttering inventory or dropping contents.
     */
    public static void startDismantle(
            ServerLevel level,
            ServerPlayer player,
            ItemStack wandStack,
            DreamwandBlueprint blueprintType,
            BlockPos controllerPos,
            Direction facing
    ) {
        GlobalPos key = GlobalPos.of(level.dimension(), controllerPos);
        if (ACTIVE_TASKS.containsKey(key) || ACTIVE_DISMANTLE_TASKS.containsKey(key)) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.dreamwand.dismantle_already_running")
                            .withStyle(ChatFormatting.YELLOW),
                    true
            );
            return;
        }

        MultiblockBlueprint blueprint = blueprintType.getBlueprint();
        if (blueprint == null) {
            return;
        }
        // Seamless legacy dismantle compatibility: if dismantling an older pre-rework structure,
        // automatically pick whichever blueprint matches more existing blocks in the world!
        if (blueprintType == DreamwandBlueprint.SOMNIUM_PLANISPHERE) {
            int bestMatches = countBlueprintMatches(level, controllerPos, facing, blueprintType, blueprint);
            for (MultiblockBlueprint legacy : SomniumPlanisphereBlueprint.getLegacyBlueprints()) {
                int legacyMatches = countBlueprintMatches(level, controllerPos, facing, blueprintType, legacy);
                if (legacyMatches > bestMatches) {
                    bestMatches = legacyMatches;
                    blueprint = legacy;
                }
            }
        } else if (blueprintType == DreamwandBlueprint.PERMAFROST_PANTHEON) {
            int bestMatches = countBlueprintMatches(level, controllerPos, facing, blueprintType, blueprint);
            for (MultiblockBlueprint legacy : PermafrostPantheonBlueprint.getLegacyBlueprints()) {
                int legacyMatches = countBlueprintMatches(level, controllerPos, facing, blueprintType, legacy);
                if (legacyMatches > bestMatches) {
                    bestMatches = legacyMatches;
                    blueprint = legacy;
                }
            }
        } else if (blueprintType == DreamwandBlueprint.ASTRAL_CONVERGENCE_SPIRE) {
            int bestMatches = countBlueprintMatches(level, controllerPos, facing, blueprintType, blueprint);
            for (MultiblockBlueprint legacy : AstralSpireBlueprint.getLegacyBlueprints()) {
                int legacyMatches = countBlueprintMatches(level, controllerPos, facing, blueprintType, legacy);
                if (legacyMatches > bestMatches) {
                    bestMatches = legacyMatches;
                    blueprint = legacy;
                }
            }
        }

        List<PlannedBlock> queue = new ArrayList<>(blueprint.getEntries().size());
        for (MultiblockBlueprint.Entry entry : blueprint.getEntries()) {
            if (blueprintType.isFreeAccessRole(entry.role())
                    || blueprintType.isRequiredAirRole(entry.role())
                    || blueprintType.isControllerRole(entry.role())) {
                continue;
            }
            BlockPos worldPos = MultiblockBlueprint.toWorldPos(controllerPos, entry.localOffset(), facing);
            queue.add(new PlannedBlock(worldPos, entry));
        }
        // Top-to-bottom (Y descending) so upper layers clear before foundations
        queue.sort(Comparator
                .comparingInt((PlannedBlock pb) -> pb.worldPos.getY()).reversed()
                .thenComparingInt(pb -> pb.worldPos.getX())
                .thenComparingInt(pb -> pb.worldPos.getZ()));
        // Controller/core is intentionally NOT dismantled by the Dreamwand — players break it with a wrench.

        DreamwandData wandData = DreamwandItem.getData(wandStack);
        DreamwandAnimationMode animMode = wandData.animationMode();
        int durationTicks = wandData.animationTicks();
        int initSkipped = 0;
        List<PlannedBlock> taskQueue = queue;
        if (animMode != DreamwandAnimationMode.INSTANT) {
            List<PlannedBlock> actionable = new ArrayList<>(queue.size());
            for (PlannedBlock pb : queue) {
                BlockPos wp = pb.worldPos;
                if (!level.isInWorldBounds(wp) || !level.isLoaded(wp)) {
                    initSkipped++;
                    continue;
                }
                BlockState existing = level.getBlockState(wp);
                if (existing.isAir() || !pb.entry.matcher().matches(existing)) {
                    continue;
                }
                actionable.add(pb);
            }
            double[] centerXZ = computeStructureCenterXZ(blueprint, controllerPos, facing);
            actionable.sort(Comparator
                    .comparingInt((PlannedBlock pb) -> pb.worldPos.getY()).reversed()
                    .thenComparing(Comparator.comparingDouble((PlannedBlock pb) -> distSqXZ(pb.worldPos, centerXZ[0], centerXZ[1])).reversed()));
            taskQueue = actionable;
        }

        GlobalPos linkedAccessPoint = DreamwandItem.getLinkedPosition(wandStack);
        DismantleTask task = new DismantleTask(
                level.dimension(),
                controllerPos.immutable(),
                facing,
                blueprintType,
                player.getUUID(),
                linkedAccessPoint,
                taskQueue,
                animMode,
                durationTicks,
                initSkipped
        );
        if (animMode != DreamwandAnimationMode.INSTANT && taskQueue.isEmpty()) {
            task.finish(level, player);
            return;
        }
        ACTIVE_DISMANTLE_TASKS.put(key, task);
        if (animMode != DreamwandAnimationMode.INSTANT) {
            sendAnimPacket(level, controllerPos, facing,
                    SyncDreamwandAnimationPayload.STATUS_UPDATE,
                    animMode, true, blueprintType, 0.0F, task.initialScanY(), task.flightLead,
                    List.of(), List.of(), List.of(), List.of());
        }

        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.dreamwand.dismantle_started", blueprintType.displayName())
                        .withStyle(ChatFormatting.GOLD),
                true
        );
        level.playSound(null, controllerPos,
                com.sakurarina.sakuramemorial.sound.ModSounds.DREAMWAND_BUILD_START.get(), SoundSource.PLAYERS, 0.8F, 0.88F);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        if (ACTIVE_TASKS.isEmpty() && ACTIVE_DISMANTLE_TASKS.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        Iterator<Map.Entry<GlobalPos, BuildTask>> it = ACTIVE_TASKS.entrySet().iterator();
        while (it.hasNext()) {
            BuildTask task = it.next().getValue();
            if (task.step(server)) {
                it.remove();
            }
        }
        Iterator<Map.Entry<GlobalPos, DismantleTask>> dit = ACTIVE_DISMANTLE_TASKS.entrySet().iterator();
        while (dit.hasNext()) {
            DismantleTask task = dit.next().getValue();
            if (task.step(server)) {
                dit.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ACTIVE_TASKS.clear();
        ACTIVE_DISMANTLE_TASKS.clear();
    }

    private record PlannedBlock(BlockPos worldPos, MultiblockBlueprint.Entry entry) {
    }

    private static final class UnitFillState {
        // Permafrost Pantheon tracking (core functional units; I/O units occupy fixed front slots)
        boolean pantheonHasSpeed = false;
        boolean pantheonHasParallel = false;
        boolean pantheonHasThread = false;
        boolean pantheonHasUpload = false;
        boolean pantheonHasLink = false;
        boolean pantheonHasAnchor = false;

        // Sakura Wonderland tracking (8 interchangeable core surrounding slots)
        boolean wonderlandHasSpeed = false;
        boolean wonderlandHasParallel = false;
        boolean wonderlandHasThread = false;
        boolean wonderlandHasUpload = false;
        boolean wonderlandHasLink = false;
        boolean wonderlandHasAnchor = false;

        // Somnium Planisphere tracking
        final Map<SomniumPlanisphereTier, Integer> somniumStorageCounts = new EnumMap<>(SomniumPlanisphereTier.class);
        boolean somniumHasParallel = false;
        boolean somniumHasThread = false;
        boolean somniumHasLink = false;
        boolean somniumHasAnchor = false;

        // Astral Spire tracking
        final Set<AstralSpireUnitKind> spireFuelTypesPlaced = EnumSet.noneOf(AstralSpireUnitKind.class);
        int spireCoolantPlacedCount = 0;
        boolean spireHasLink = false;
        boolean spireHasAnchor = false;
        boolean spireHasUpload = false;
        boolean spireHasDownload = false;
        int spireAePlacedCount = 0;
        int spireFePlacedCount = 0;
        boolean spireAeExclusivePlaced = false;
        boolean spireFeExclusivePlaced = false;

        // Mnemosyne Athenaeum 1F central 4 interchangeable hall slots tracking
        boolean mnemosyneHasWireless = false;
        boolean mnemosyneHasIoPort = false;
        boolean mnemosyneHasAnchor = false;
        boolean mnemosyneHasApothic = false;

        static UnitFillState scanExisting(ServerLevel level, DreamwandBlueprint type, List<PlannedBlock> queue) {
            UnitFillState s = new UnitFillState();
            for (PlannedBlock pb : queue) {
                if (!level.isLoaded(pb.worldPos)) {
                    continue;
                }
                Block blk = level.getBlockState(pb.worldPos).getBlock();
                if (type == DreamwandBlueprint.PERMAFROST_PANTHEON && blk instanceof PermafrostPantheonUnitBlock pub) {
                    PermafrostPantheonUnitKind k = pub.getUnitKind();
                    switch (k.getCategory()) {
                        case SPEED -> s.pantheonHasSpeed = true;
                        case PARALLEL -> s.pantheonHasParallel = true;
                        case THREAD -> s.pantheonHasThread = true;
                        case UPLOAD -> s.pantheonHasUpload = true;
                        case LINK -> s.pantheonHasLink = true;
                        case ANCHOR -> s.pantheonHasAnchor = true;
                        default -> {
                        }
                    }
                } else if (type == DreamwandBlueprint.SAKURA_WONDERLAND && blk instanceof com.sakurarina.sakuramemorial.block.SakuraWonderlandUnitBlock wub) {
                    SakuraWonderlandUnitKind k = wub.getUnitKind();
                    switch (k.getCategory()) {
                        case SPEED -> s.wonderlandHasSpeed = true;
                        case PARALLEL -> s.wonderlandHasParallel = true;
                        case THREAD -> s.wonderlandHasThread = true;
                        case UPLOAD -> s.wonderlandHasUpload = true;
                        case LINK -> s.wonderlandHasLink = true;
                        case ANCHOR -> s.wonderlandHasAnchor = true;
                        default -> {
                        }
                    }
                } else if (type == DreamwandBlueprint.SOMNIUM_PLANISPHERE && blk instanceof SomniumPlanisphereUnitBlock sub) {
                    SomniumPlanisphereUnitKind k = sub.getUnitKind();
                    switch (k.getCategory()) {
                        case STORAGE -> s.somniumStorageCounts.merge(k.getTier(), 1, Integer::sum);
                        case PARALLEL -> s.somniumHasParallel = true;
                        case THREAD -> s.somniumHasThread = true;
                        case LINK -> s.somniumHasLink = true;
                        case ANCHOR -> s.somniumHasAnchor = true;
                        default -> {
                        }
                    }
                } else if (type == DreamwandBlueprint.ASTRAL_CONVERGENCE_SPIRE) {
                    if (blk instanceof com.sakurarina.sakuramemorial.block.AstralSpireEnergyCellBlock cellBlk) {
                        AstralSpireCellTier cTier = cellBlk.getTier();
                        if (cTier.isAe()) {
                            s.spireAePlacedCount++;
                            if (cTier.isGenesis()) {
                                s.spireAeExclusivePlaced = true;
                            }
                        } else {
                            s.spireFePlacedCount++;
                            if (cTier.isGenesis()) {
                                s.spireFeExclusivePlaced = true;
                            }
                        }
                    } else if (AstralSpireBlueprint.ROLE_CORE_FUNC.equals(pb.entry.role())) {
                        if (blk == AstralSpireUnitKind.COOLANT.getBlockOrNull()) s.spireCoolantPlacedCount++;
                        else if (blk == AstralSpireUnitKind.LINK.getBlockOrNull()) s.spireHasLink = true;
                        else if (blk == AstralSpireUnitKind.ANCHOR.getBlockOrNull()) s.spireHasAnchor = true;
                        else if (blk == AstralSpireUnitKind.UPLOAD.getBlockOrNull()) s.spireHasUpload = true;
                        else if (blk == AstralSpireUnitKind.DOWNLOAD.getBlockOrNull()) s.spireHasDownload = true;
                    } else if (AstralSpireBlueprint.ROLE_SIDE_WALL.equals(pb.entry.role())
                            || AstralSpireBlueprint.ROLE_BACK_CELL.equals(pb.entry.role())) {
                        for (AstralSpireUnitKind fuelKind : new AstralSpireUnitKind[]{
                                AstralSpireUnitKind.SOLID_FUEL, AstralSpireUnitKind.FLUID_FUEL,
                                AstralSpireUnitKind.CHEMICAL_FUEL
                        }) {
                            if (blk == fuelKind.getBlockOrNull()) {
                                s.spireFuelTypesPlaced.add(fuelKind);
                            }
                        }
                    }
                } else if (type == DreamwandBlueprint.MNEMOSYNE_ATHENAEUM
                        && MnemosyneAthenaeumBlueprint.ROLE_CENTRAL_HALL_SLOT.equals(pb.entry.role())) {
                    if (blk == MnemosyneUnitKind.WIRELESS.getBlockOrNull()) s.mnemosyneHasWireless = true;
                    else if (blk == MnemosyneUnitKind.IO_PORT.getBlockOrNull()) s.mnemosyneHasIoPort = true;
                    else if (blk == MnemosyneUnitKind.ANCHOR.getBlockOrNull()) s.mnemosyneHasAnchor = true;
                    else if (MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered()
                            && blk == MnemosyneUnitKind.APOTHIC_ENCHANTING.getBlockOrNull()) s.mnemosyneHasApothic = true;
                }
            }
            return s;
        }
    }

    private static final class BuildTask {
        private final ResourceKey<Level> dimension;
        private final BlockPos controllerPos;
        private final Direction facing;
        private final DreamwandBlueprint blueprintType;
        private final UUID playerUuid;
        @Nullable
        private final GlobalPos linkedAccessPoint;
        private final List<PlannedBlock> queue;
        private final UnitFillState fillState;
        private final DreamwandAnimationMode animMode;
        private final int durationTicks;
        private final LayerSweepSchedule sweepSchedule;
        private final int flightLead;

        private int cursor = 0;
        private int elapsedTicks = 0;
        private int placedCount = 0;
        private int conflictCount;
        private int unloadedCount;
        private final Map<Item, Integer> missingItems = new LinkedHashMap<>();

        BuildTask(
                ResourceKey<Level> dimension,
                BlockPos controllerPos,
                Direction facing,
                DreamwandBlueprint blueprintType,
                UUID playerUuid,
                @Nullable GlobalPos linkedAccessPoint,
                List<PlannedBlock> queue,
                UnitFillState fillState,
                DreamwandAnimationMode animMode,
                int durationTicks,
                int initialConflicts,
                int initialUnloaded
        ) {
            this.dimension = dimension;
            this.controllerPos = controllerPos;
            this.facing = facing;
            this.blueprintType = blueprintType;
            this.playerUuid = playerUuid;
            this.linkedAccessPoint = linkedAccessPoint;
            this.queue = queue;
            this.fillState = fillState;
            this.animMode = animMode;
            this.durationTicks = Math.max(DreamwandData.MIN_ANIMATION_TICKS, durationTicks);
            this.flightLead = computeFlightLead(this.durationTicks);
            this.conflictCount = initialConflicts;
            this.unloadedCount = initialUnloaded;
            this.sweepSchedule = (animMode == DreamwandAnimationMode.MINIMAL || animMode == DreamwandAnimationMode.SAKURA_RING)
                    ? LayerSweepSchedule.build(queue, false, controllerPos.getY())
                    : null;
        }

        float initialScanY() {
            if (sweepSchedule != null) {
                return sweepSchedule.initialScanY();
            }
            return queue.isEmpty() ? controllerPos.getY() + 0.5F : queue.get(0).worldPos.getY() + 0.5F;
        }

        /**
         * Advances the build (instant 256/tick or strictly synced to animationMode/durationTicks).
         * Returns {@code true} when the task is complete and should be removed.
         */
        boolean step(MinecraftServer server) {
            ServerLevel level = server.getLevel(dimension);
            ServerPlayer player = server.getPlayerList().getPlayer(playerUuid);
            if (level == null || player == null) {
                return true;
            }

            IGrid grid = linkedAccessPoint != null
                    ? WirelessLinkHelper.resolveActivePoweredGrid(level, linkedAccessPoint)
                    : null;
            MEStorage meStorage = grid != null ? grid.getStorageService().getInventory() : null;
            IActionSource actionSource = IActionSource.ofPlayer(player);
            boolean creative = player.getAbilities().instabuild;

            if (animMode == DreamwandAnimationMode.INSTANT) {
                int placedThisTick = 0;
                int inspectedThisTick = 0;
                int maxBlocksPerTick = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                        .getDreamwandMaxBlocksPerTick();
                int maxInspectPerTick = Math.max(MAX_INSPECT_PER_TICK, maxBlocksPerTick * 4);

                while (cursor < queue.size() && placedThisTick < maxBlocksPerTick && inspectedThisTick < maxInspectPerTick) {
                    PlannedBlock pb = queue.get(cursor++);
                    inspectedThisTick++;
                    if (processOne(level, player, meStorage, actionSource, creative, pb)) {
                        placedThisTick++;
                    }
                }
                if (placedThisTick > 0) {
                    player.getInventory().setChanged();
                    player.inventoryMenu.broadcastChanges();
                }
                if (cursor >= queue.size()) {
                    finish(level, player);
                    return true;
                }
                return false;
            }

            elapsedTicks++;
            int size = queue.size();
            List<Long> primPos = new ArrayList<>();
            List<Integer> primCol = new ArrayList<>();
            List<Long> launchPos = new ArrayList<>();
            List<Integer> launchCol = new ArrayList<>();
            int placedThisTick = 0;

            float scanY;
            if (animMode == DreamwandAnimationMode.STAR_STREAM) {
                int tLaunch = elapsedTicks + flightLead;
                if (tLaunch <= durationTicks) {
                    int l0 = targetAtStream(tLaunch - 1, size, flightLead, durationTicks);
                    int l1 = targetAtStream(tLaunch, size, flightLead, durationTicks);
                    if (l1 > l0) {
                        sampleEntries(level, queue.subList(l0, l1), false, launchPos, launchCol);
                    }
                }
                if (elapsedTicks > flightLead) {
                    int target = targetAtStream(elapsedTicks, size, flightLead, durationTicks);
                    List<PlannedBlock> arrived = new ArrayList<>(Math.max(0, target - cursor));
                    while (cursor < target && cursor < size) {
                        PlannedBlock pb = queue.get(cursor++);
                        if (processOne(level, player, meStorage, actionSource, creative, pb)) {
                            placedThisTick++;
                            arrived.add(pb);
                        }
                    }
                    sampleEntries(level, arrived, true, primPos, primCol);
                }
                scanY = size == 0 ? controllerPos.getY() + 0.5F
                        : queue.get(Math.min(size - 1, Math.max(0, cursor - 1))).worldPos.getY() + 0.5F;
            } else {
                int target = sweepSchedule.evalTargetIndex(elapsedTicks, durationTicks);
                scanY = sweepSchedule.evalScanY(elapsedTicks, durationTicks);
                List<PlannedBlock> placedSlice = new ArrayList<>(Math.max(0, target - cursor));
                while (cursor < target && cursor < size) {
                    PlannedBlock pb = queue.get(cursor++);
                    if (processOne(level, player, meStorage, actionSource, creative, pb)) {
                        placedThisTick++;
                        placedSlice.add(pb);
                    }
                }
                sampleEntries(level, placedSlice, true, primPos, primCol);
            }

            if (placedThisTick > 0) {
                player.getInventory().setChanged();
                player.inventoryMenu.broadcastChanges();
            }

            float progress = Mth.clamp((float) elapsedTicks / (float) durationTicks, 0.0F, 1.0F);
            boolean done = elapsedTicks >= durationTicks;
            if (elapsedTicks % 10 == 0 && !done) {
                level.playSound(null, controllerPos, SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.PLAYERS, 0.35F, 1.05F + 0.45F * progress);
            }

            sendAnimPacket(level, controllerPos, facing,
                    done ? SyncDreamwandAnimationPayload.STATUS_FINISHED : SyncDreamwandAnimationPayload.STATUS_UPDATE,
                    animMode, false, blueprintType, progress, scanY, flightLead,
                    primPos, primCol, launchPos, launchCol);

            if (done) {
                finish(level, player);
                return true;
            }
            return false;
        }

        private boolean processOne(
                ServerLevel level, ServerPlayer player, @Nullable MEStorage meStorage,
                IActionSource actionSource, boolean creative, PlannedBlock pb
        ) {
            BlockPos wp = pb.worldPos;
            if (!level.isInWorldBounds(wp) || !level.isLoaded(wp)) {
                unloadedCount++;
                return false;
            }
            if (com.sakurarina.sakuramemorial.util.UnbreakableBlockHelper.isInProtectedRegion(level, wp)) {
                return false;
            }

            BlockState existing = level.getBlockState(wp);
            if (pb.entry.matcher().matches(existing)) {
                return false;
            }

            // Never break non-air obstructing blocks
            if (!existing.isAir()) {
                conflictCount++;
                return false;
            }

            BlockState targetState = resolveStateToPlace(pb.entry, player, meStorage, actionSource, creative);
            if (targetState == null || targetState.isAir()) {
                return false;
            }

            Item neededItem = targetState.getBlock().asItem();
            if (neededItem == Items.AIR) {
                return false;
            }

            if (!creative && !extractItemFromSupplies(player.getInventory(), meStorage, actionSource, neededItem)) {
                missingItems.merge(neededItem, 1, Integer::sum);
                return false;
            }

            BlockState rotatedState = MultiblockBlueprint.transformState(targetState, facing);
            level.setBlock(wp, rotatedState, Block.UPDATE_ALL);
            placedCount++;
            return true;
        }

        private void finish(ServerLevel level, ServerPlayer player) {
            // Ask controller to immediately re-validate so the structure forms right away
            revalidateControllerImmediately(level, controllerPos);

            player.sendSystemMessage(Component.translatable(
                    "message.sakuramemorial.dreamwand.build_done",
                    blueprintType.displayName(),
                    placedCount,
                    conflictCount
            ).withStyle(ChatFormatting.GREEN));

            if (unloadedCount > 0) {
                player.sendSystemMessage(Component.translatable(
                        "message.sakuramemorial.dreamwand.build_unloaded",
                        unloadedCount
                ).withStyle(ChatFormatting.YELLOW));
            }

            if (!missingItems.isEmpty()) {
                player.sendSystemMessage(Component.translatable(
                        "message.sakuramemorial.dreamwand.build_missing_header",
                        missingItems.size()
                ).withStyle(ChatFormatting.RED));
                int shown = 0;
                for (Map.Entry<Item, Integer> e : missingItems.entrySet()) {
                    if (shown >= 8) {
                        player.sendSystemMessage(Component.translatable(
                                "message.sakuramemorial.dreamwand.build_missing_more",
                                missingItems.size() - shown
                        ).withStyle(ChatFormatting.GRAY));
                        break;
                    }
                    player.sendSystemMessage(Component.translatable(
                            "message.sakuramemorial.dreamwand.build_missing_line",
                            e.getKey().getDescription(),
                            e.getValue()
                    ).withStyle(ChatFormatting.GRAY));
                    shown++;
                }
            }

            level.playSound(null, controllerPos,
                    com.sakurarina.sakuramemorial.sound.ModSounds.DREAMWAND_BUILD_COMPLETE.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
        }

        // ==================== Smart Unit Slot Filling (Highest Tier First + Blank Fallback) ====================

        @Nullable
        private BlockState resolveStateToPlace(
                MultiblockBlueprint.Entry entry,
                ServerPlayer player,
                @Nullable MEStorage meStorage,
                IActionSource actionSource,
                boolean creative
        ) {
            String role = entry.role();
            return switch (blueprintType) {
                case ASTRAL_CONVERGENCE_SPIRE -> resolveAstralSpireState(entry, role, player, meStorage, actionSource);
                case PERMAFROST_PANTHEON -> resolvePantheonState(entry, role, player, meStorage, actionSource);
                case SOMNIUM_PLANISPHERE -> resolveSomniumState(entry, role, player, meStorage, actionSource);
                case SAKURA_WONDERLAND -> resolveWonderlandState(entry, role, player, meStorage, actionSource);
                case MNEMOSYNE_ATHENAEUM -> resolveMnemosyneState(entry, role, player, meStorage, actionSource);
                case NONE -> null;
            };
        }

        @Nullable
        private BlockState resolveMnemosyneState(
                MultiblockBlueprint.Entry entry,
                String role,
                ServerPlayer player,
                @Nullable MEStorage meStorage,
                IActionSource src
        ) {
            if (MnemosyneAthenaeumBlueprint.ROLE_CORE.equals(role)
                    || MnemosyneAthenaeumBlueprint.ROLE_LECTERN.equals(role)
                    || MnemosyneAthenaeumBlueprint.ROLE_STRUCTURE.equals(role)) {
                return entry.matcher().canonicalState();
            }
            Inventory inv = player.getInventory();
            if (MnemosyneAthenaeumBlueprint.ROLE_APOTHIC_SLOT.equals(role)) {
                if (MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered()) {
                    Block apothic = MnemosyneUnitKind.APOTHIC_ENCHANTING.getBlock();
                    if (hasItemAvailable(inv, meStorage, src, apothic.asItem())) {
                        return apothic.defaultBlockState();
                    }
                }
                return Blocks.SEA_LANTERN.defaultBlockState();
            }
            if (MnemosyneAthenaeumBlueprint.ROLE_CENTRAL_HALL_SLOT.equals(role)) {
                if (!fillState.mnemosyneHasWireless) {
                    fillState.mnemosyneHasWireless = true;
                    return MnemosyneUnitKind.WIRELESS.getBlock().defaultBlockState();
                }
                if (!fillState.mnemosyneHasIoPort) {
                    fillState.mnemosyneHasIoPort = true;
                    return MnemosyneUnitKind.IO_PORT.getBlock().defaultBlockState();
                }
                if (!fillState.mnemosyneHasAnchor) {
                    Block anchor = MnemosyneUnitKind.ANCHOR.getBlock();
                    if (hasItemAvailable(inv, meStorage, src, anchor.asItem())) {
                        fillState.mnemosyneHasAnchor = true;
                        return anchor.defaultBlockState();
                    }
                }
                if (!fillState.mnemosyneHasApothic && MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered()) {
                    Block apothic = MnemosyneUnitKind.APOTHIC_ENCHANTING.getBlock();
                    if (hasItemAvailable(inv, meStorage, src, apothic.asItem())) {
                        fillState.mnemosyneHasApothic = true;
                        return apothic.defaultBlockState();
                    }
                }
                return MnemosyneUnitKind.BLANK.getBlock().defaultBlockState();
            }
            return MnemosyneUnitKind.BLANK.getBlock().defaultBlockState();
        }

        private static final AstralSpireCellTier[] SPIRE_CELL_PRIORITY = {
                AstralSpireCellTier.AE_GENESIS, AstralSpireCellTier.AE_FATHOMLESS,
                AstralSpireCellTier.AE_MIRACLE, AstralSpireCellTier.AE_MEMORIAL,
                AstralSpireCellTier.AE_ASTRAL, AstralSpireCellTier.AE_GLACIAL, AstralSpireCellTier.AE_SAKURA,
                AstralSpireCellTier.FE_GENESIS, AstralSpireCellTier.FE_FATHOMLESS,
                AstralSpireCellTier.FE_MIRACLE, AstralSpireCellTier.FE_MEMORIAL,
                AstralSpireCellTier.FE_ASTRAL, AstralSpireCellTier.FE_GLACIAL, AstralSpireCellTier.FE_SAKURA
        };

        @Nullable
        private BlockState tryPickSpireCell(ServerPlayer player, @Nullable MEStorage meStorage, IActionSource src) {
            for (AstralSpireCellTier tier : SPIRE_CELL_PRIORITY) {
                if (tier.isAe()) {
                    if (fillState.spireAeExclusivePlaced) continue;
                    if (tier.isGenesis() && fillState.spireAePlacedCount > 0) continue;
                } else {
                    if (fillState.spireFeExclusivePlaced) continue;
                    if (tier.isGenesis() && fillState.spireFePlacedCount > 0) continue;
                }
                Block cell = tier.getBlock();
                if (hasItemAvailable(player.getInventory(), meStorage, src, cell.asItem())) {
                    if (tier.isAe()) {
                        fillState.spireAePlacedCount++;
                        if (tier.isGenesis()) fillState.spireAeExclusivePlaced = true;
                    } else {
                        fillState.spireFePlacedCount++;
                        if (tier.isGenesis()) fillState.spireFeExclusivePlaced = true;
                    }
                    return cell.defaultBlockState();
                }
            }
            return null;
        }

        private BlockState resolveAstralSpireState(
                MultiblockBlueprint.Entry entry,
                String role,
                ServerPlayer player,
                @Nullable MEStorage meStorage,
                IActionSource src
        ) {
            Block blank = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get();
            if (AstralSpireBlueprint.ROLE_CORE_FUNC.equals(role)) {
                if (!fillState.spireHasLink) {
                    Block link = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_LINK_UNIT.get();
                    if (hasItemAvailable(player.getInventory(), meStorage, src, link.asItem())) {
                        fillState.spireHasLink = true;
                        return link.defaultBlockState();
                    }
                }
                if (!fillState.spireHasAnchor) {
                    Block anchor = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_ANCHOR_UNIT.get();
                    if (hasItemAvailable(player.getInventory(), meStorage, src, anchor.asItem())) {
                        fillState.spireHasAnchor = true;
                        return anchor.defaultBlockState();
                    }
                }
                if (fillState.spireCoolantPlacedCount < 3) {
                    Block coolant = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_COOLANT_UNIT.get();
                    if (hasItemAvailable(player.getInventory(), meStorage, src, coolant.asItem())) {
                        fillState.spireCoolantPlacedCount++;
                        return coolant.defaultBlockState();
                    }
                }
                if (!fillState.spireHasUpload) {
                    Block upload = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_UPLOAD_UNIT.get();
                    if (hasItemAvailable(player.getInventory(), meStorage, src, upload.asItem())) {
                        fillState.spireHasUpload = true;
                        return upload.defaultBlockState();
                    }
                }
                if (!fillState.spireHasDownload) {
                    Block download = ModBlocks.ASTRAL_CONVERGENCE_SPIRE_DOWNLOAD_UNIT.get();
                    if (hasItemAvailable(player.getInventory(), meStorage, src, download.asItem())) {
                        fillState.spireHasDownload = true;
                        return download.defaultBlockState();
                    }
                }
                return blank.defaultBlockState();
            }
            if (AstralSpireBlueprint.ROLE_BACK_CELL.equals(role)
                    || AstralSpireBlueprint.ROLE_SIDE_WALL.equals(role)) {
                // Ensure 1 of each available fuel unit type first, then highest-tier AE/FE cells (respecting exclusivity), then remaining fuel units, then blank
                for (AstralSpireUnitKind fuelKind : new AstralSpireUnitKind[]{
                        AstralSpireUnitKind.SOLID_FUEL, AstralSpireUnitKind.FLUID_FUEL,
                        AstralSpireUnitKind.CHEMICAL_FUEL
                }) {
                    if (fillState.spireFuelTypesPlaced.contains(fuelKind)) {
                        continue;
                    }
                    Block blk = fuelKind.getBlockOrNull();
                    if (blk != null && hasItemAvailable(player.getInventory(), meStorage, src, blk.asItem())) {
                        fillState.spireFuelTypesPlaced.add(fuelKind);
                        return blk.defaultBlockState();
                    }
                }
                BlockState picked = tryPickSpireCell(player, meStorage, src);
                if (picked != null) {
                    return picked;
                }
                for (AstralSpireUnitKind fuelKind : new AstralSpireUnitKind[]{
                        AstralSpireUnitKind.SOLID_FUEL, AstralSpireUnitKind.FLUID_FUEL, AstralSpireUnitKind.CHEMICAL_FUEL
                }) {
                    Block blk = fuelKind.getBlockOrNull();
                    if (blk != null && hasItemAvailable(player.getInventory(), meStorage, src, blk.asItem())) {
                        return blk.defaultBlockState();
                    }
                }
                return blank.defaultBlockState();
            }
            return entry.matcher().canonicalState();
        }

        private BlockState resolvePantheonState(
                MultiblockBlueprint.Entry entry,
                String role,
                ServerPlayer player,
                @Nullable MEStorage meStorage,
                IActionSource src
        ) {
            Inventory inv = player.getInventory();
            Block blank = ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get();
            Block casing = ModBlocks.PERMAFROST_PANTHEON_CASING.get();

            // Optional anchor slot (falls back to casing so Genesis Codex requirements stay intact)
            if (PermafrostPantheonBlueprint.ROLE_ANCHOR_UNIT.equals(role)) {
                Block anchor = ModBlocks.PERMAFROST_PANTHEON_ANCHOR_UNIT.get();
                if (hasItemAvailable(inv, meStorage, src, anchor.asItem())) {
                    return anchor.defaultBlockState();
                }
                return casing.defaultBlockState();
            }

            // Front row fixed I/O slots (may be substituted by Blank Unit or Casing)
            PermafrostPantheonUnitKind frontIoKind = switch (role) {
                case PermafrostPantheonBlueprint.ROLE_FLUID_INPUT_SLOT -> PermafrostPantheonUnitKind.FLUID_INPUT;
                case PermafrostPantheonBlueprint.ROLE_ITEM_INPUT_SLOT -> PermafrostPantheonUnitKind.ITEM_INPUT;
                case PermafrostPantheonBlueprint.ROLE_ITEM_OUTPUT_SLOT -> PermafrostPantheonUnitKind.ITEM_OUTPUT;
                case PermafrostPantheonBlueprint.ROLE_FLUID_OUTPUT_SLOT -> PermafrostPantheonUnitKind.FLUID_OUTPUT;
                default -> null;
            };
            if (frontIoKind != null) {
                Block ioBlk = frontIoKind.getBlockOrNull();
                if (ioBlk != null && hasItemAvailable(inv, meStorage, src, ioBlk.asItem())) {
                    return ioBlk.defaultBlockState();
                }
                if (hasItemAvailable(inv, meStorage, src, blank.asItem())) {
                    return blank.defaultBlockState();
                }
                return casing.defaultBlockState();
            }

            // 4 core functional unit slots at side-rear (max 1 Speed, 1 Parallel, 1 Thread, 1 Upload)
            if (PermafrostPantheonBlueprint.ROLE_PERF_SLOT.equals(role)) {
                if (!fillState.pantheonHasSpeed) {
                    for (PermafrostPantheonUnitKind k : PANTHEON_SPEED_PRIORITY) {
                        Block blk = k.getBlockOrNull();
                        if (blk != null && hasItemAvailable(inv, meStorage, src, blk.asItem())) {
                            fillState.pantheonHasSpeed = true;
                            return blk.defaultBlockState();
                        }
                    }
                }
                if (!fillState.pantheonHasParallel) {
                    for (PermafrostPantheonUnitKind k : PANTHEON_PARALLEL_PRIORITY) {
                        Block blk = k.getBlockOrNull();
                        if (blk != null && hasItemAvailable(inv, meStorage, src, blk.asItem())) {
                            fillState.pantheonHasParallel = true;
                            return blk.defaultBlockState();
                        }
                    }
                }
                if (!fillState.pantheonHasThread) {
                    for (PermafrostPantheonUnitKind k : PANTHEON_THREAD_PRIORITY) {
                        Block blk = k.getBlockOrNull();
                        if (blk != null && hasItemAvailable(inv, meStorage, src, blk.asItem())) {
                            fillState.pantheonHasThread = true;
                            return blk.defaultBlockState();
                        }
                    }
                }
                if (!fillState.pantheonHasUpload) {
                    Block upload = ModBlocks.PERMAFROST_PANTHEON_UPLOAD_UNIT.get();
                    if (hasItemAvailable(inv, meStorage, src, upload.asItem())) {
                        fillState.pantheonHasUpload = true;
                        return upload.defaultBlockState();
                    }
                }
                if (!fillState.pantheonHasLink) {
                    Block link = ModBlocks.PERMAFROST_PANTHEON_LINK_UNIT.get();
                    if (hasItemAvailable(inv, meStorage, src, link.asItem())) {
                        fillState.pantheonHasLink = true;
                        return link.defaultBlockState();
                    }
                }
                if (!fillState.pantheonHasAnchor) {
                    Block anchor = ModBlocks.PERMAFROST_PANTHEON_ANCHOR_UNIT.get();
                    if (hasItemAvailable(inv, meStorage, src, anchor.asItem())) {
                        fillState.pantheonHasAnchor = true;
                        return anchor.defaultBlockState();
                    }
                }
                return blank.defaultBlockState();
            }

            // 288 interior shrine gallery slots: Pattern Unit / Module Unit / Catalyst Unit / Blank Unit only
            if (PermafrostPantheonBlueprint.ROLE_SHRINE_WALL.equals(role)) {
                for (PermafrostPantheonUnitKind utilKind : new PermafrostPantheonUnitKind[]{
                        PermafrostPantheonUnitKind.PATTERN, PermafrostPantheonUnitKind.MODULE,
                        PermafrostPantheonUnitKind.CATALYST
                }) {
                    Block blk = utilKind.getBlockOrNull();
                    if (blk != null && hasItemAvailable(inv, meStorage, src, blk.asItem())) {
                        return blk.defaultBlockState();
                    }
                }
                return blank.defaultBlockState();
            }

            return entry.matcher().canonicalState();
        }

        private BlockState resolveSomniumState(
                MultiblockBlueprint.Entry entry,
                String role,
                ServerPlayer player,
                @Nullable MEStorage meStorage,
                IActionSource src
        ) {
            Inventory inv = player.getInventory();
            if (SomniumPlanisphereBlueprint.ROLE_ANCHOR_UNIT.equals(role)) {
                Block anchor = ModBlocks.SOMNIUM_PLANISPHERE_ANCHOR_UNIT.get();
                if (hasItemAvailable(inv, meStorage, src, anchor.asItem())) {
                    return anchor.defaultBlockState();
                }
                return ModBlocks.SOMNIUM_PLANISPHERE_CASING.get().defaultBlockState();
            }
            if (SomniumPlanisphereBlueprint.ROLE_CORE_UNIT_SLOT.equals(role)) {
                // Core slots directly above the vertical quantum ring: Parallel & Thread units (or Blank)
                if (!fillState.somniumHasParallel) {
                    for (SomniumPlanisphereUnitKind k : SOMNIUM_PARALLEL_PRIORITY) {
                        Block blk = k.getBlockOrNull();
                        if (blk != null && hasItemAvailable(inv, meStorage, src, blk.asItem())) {
                            fillState.somniumHasParallel = true;
                            return blk.defaultBlockState();
                        }
                    }
                }
                if (!fillState.somniumHasThread) {
                    Block threadBlk = ModBlocks.SOMNIUM_PLANISPHERE_THREAD_UNIT.get();
                    if (hasItemAvailable(inv, meStorage, src, threadBlk.asItem())) {
                        fillState.somniumHasThread = true;
                        return threadBlk.defaultBlockState();
                    }
                }
                if (!fillState.somniumHasLink) {
                    Block linkBlk = ModBlocks.SOMNIUM_PLANISPHERE_LINK_UNIT.get();
                    if (hasItemAvailable(inv, meStorage, src, linkBlk.asItem())) {
                        fillState.somniumHasLink = true;
                        return linkBlk.defaultBlockState();
                    }
                }
                if (!fillState.somniumHasAnchor) {
                    Block anchorBlk = ModBlocks.SOMNIUM_PLANISPHERE_ANCHOR_UNIT.get();
                    if (hasItemAvailable(inv, meStorage, src, anchorBlk.asItem())) {
                        fillState.somniumHasAnchor = true;
                        return anchorBlk.defaultBlockState();
                    }
                }
                return ModBlocks.SOMNIUM_PLANISPHERE_CASING.get().defaultBlockState();
            }

            if (!SomniumPlanisphereBlueprint.ROLE_STORAGE_SLOT.equals(role)) {
                return entry.matcher().canonicalState();
            }

            // Inner ring slots strictly accept Storage Units or Blank Units (respecting T6/T7 mutual exclusion & overall highest-tier cap)
            boolean hasAnyStorage = !fillState.somniumStorageCounts.isEmpty();
            boolean hasInfinite = fillState.somniumStorageCounts.getOrDefault(SomniumPlanisphereTier.FATHOMLESS, 0) > 0
                    || fillState.somniumStorageCounts.getOrDefault(SomniumPlanisphereTier.GENESIS, 0) > 0;
            if (!hasAnyStorage) {
                Block gBlk = ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_GENESIS.get();
                if (hasItemAvailable(inv, meStorage, src, gBlk.asItem())) {
                    fillState.somniumStorageCounts.put(SomniumPlanisphereTier.GENESIS, 1);
                    return gBlk.defaultBlockState();
                }
                Block fBlk = ModBlocks.SOMNIUM_PLANISPHERE_STORAGE_UNIT_FATHOMLESS.get();
                if (hasItemAvailable(inv, meStorage, src, fBlk.asItem())) {
                    fillState.somniumStorageCounts.put(SomniumPlanisphereTier.FATHOMLESS, 1);
                    return fBlk.defaultBlockState();
                }
            }
            if (!hasInfinite) {
                for (SomniumPlanisphereUnitKind k : SOMNIUM_STORAGE_PRIORITY) {
                    Block blk = k.getBlockOrNull();
                    if (blk == null || !hasItemAvailable(inv, meStorage, src, blk.asItem())) {
                        continue;
                    }
                    Map<SomniumPlanisphereTier, Integer> sim = new EnumMap<>(SomniumPlanisphereTier.class);
                    sim.putAll(fillState.somniumStorageCounts);
                    sim.merge(k.getTier(), 1, Integer::sum);
                    if (SomniumPlanisphereBlueprint.validateStorageCounts(sim).valid()) {
                        fillState.somniumStorageCounts.merge(k.getTier(), 1, Integer::sum);
                        return blk.defaultBlockState();
                    }
                }
            }

            // 4. Fallback: Blank Unit
            return ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get().defaultBlockState();
        }

        private BlockState resolveWonderlandState(
                MultiblockBlueprint.Entry entry,
                String role,
                ServerPlayer player,
                @Nullable MEStorage meStorage,
                IActionSource src
        ) {
            Inventory inv = player.getInventory();
            Block blank = ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get();
            return switch (role) {
                case SakuraWonderlandBlueprint.ROLE_FUNC_SLOT -> {
                    if (!fillState.wonderlandHasSpeed) {
                        Block chosen = pickFirstAvailableWonderland(inv, meStorage, src, WONDERLAND_SPEED_PRIORITY, null);
                        if (chosen != null) {
                            fillState.wonderlandHasSpeed = true;
                            yield chosen.defaultBlockState();
                        }
                    }
                    if (!fillState.wonderlandHasParallel) {
                        Block chosen = pickFirstAvailableWonderland(inv, meStorage, src, WONDERLAND_PARALLEL_PRIORITY, null);
                        if (chosen != null) {
                            fillState.wonderlandHasParallel = true;
                            yield chosen.defaultBlockState();
                        }
                    }
                    if (!fillState.wonderlandHasThread) {
                        Block chosen = pickFirstAvailableWonderland(inv, meStorage, src, WONDERLAND_THREAD_PRIORITY, null);
                        if (chosen != null) {
                            fillState.wonderlandHasThread = true;
                            yield chosen.defaultBlockState();
                        }
                    }
                    if (!fillState.wonderlandHasUpload) {
                        Block upload = ModBlocks.SAKURA_WONDERLAND_UPLOAD_UNIT.get();
                        if (hasItemAvailable(inv, meStorage, src, upload.asItem())) {
                            fillState.wonderlandHasUpload = true;
                            yield upload.defaultBlockState();
                        }
                    }
                    if (!fillState.wonderlandHasLink) {
                        Block link = ModBlocks.SAKURA_WONDERLAND_LINK_UNIT.get();
                        if (hasItemAvailable(inv, meStorage, src, link.asItem())) {
                            fillState.wonderlandHasLink = true;
                            yield link.defaultBlockState();
                        }
                    }
                    if (!fillState.wonderlandHasAnchor) {
                        Block anchor = ModBlocks.SAKURA_WONDERLAND_ANCHOR_UNIT.get();
                        if (hasItemAvailable(inv, meStorage, src, anchor.asItem())) {
                            fillState.wonderlandHasAnchor = true;
                            yield anchor.defaultBlockState();
                        }
                    }
                    yield ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get().defaultBlockState();
                }
                case SakuraWonderlandBlueprint.ROLE_PATTERN_SLOT -> {
                    Block pattern = ModBlocks.SAKURA_WONDERLAND_PATTERN_UNIT.get();
                    yield hasItemAvailable(inv, meStorage, src, pattern.asItem())
                            ? pattern.defaultBlockState()
                            : blank.defaultBlockState();
                }
                default -> entry.matcher().canonicalState();
            };
        }

        @Nullable
        private static Block pickFirstAvailableWonderland(
                Inventory inv,
                @Nullable MEStorage meStorage,
                IActionSource src,
                SakuraWonderlandUnitKind[] priority,
                @Nullable Block fallback
        ) {
            for (SakuraWonderlandUnitKind k : priority) {
                Block blk = k.getBlockOrNull();
                if (blk != null && hasItemAvailable(inv, meStorage, src, blk.asItem())) {
                    return blk;
                }
            }
            return fallback;
        }
    }

    private static final class DismantleTask {
        private final ResourceKey<Level> dimension;
        private final BlockPos controllerPos;
        private final Direction facing;
        private final DreamwandBlueprint blueprintType;
        private final UUID playerUuid;
        @Nullable
        private final GlobalPos linkedAccessPoint;
        private final List<PlannedBlock> queue;
        private final DreamwandAnimationMode animMode;
        private final int durationTicks;
        private final LayerSweepSchedule sweepSchedule;
        private final int flightLead;

        private int cursor = 0;
        private int elapsedTicks = 0;
        private int removedCount = 0;
        private int skippedCount;
        private boolean stoppedForSpace = false;
        private boolean didUnformRevalidate = false;

        DismantleTask(
                ResourceKey<Level> dimension,
                BlockPos controllerPos,
                Direction facing,
                DreamwandBlueprint blueprintType,
                UUID playerUuid,
                @Nullable GlobalPos linkedAccessPoint,
                List<PlannedBlock> queue,
                DreamwandAnimationMode animMode,
                int durationTicks,
                int initialSkipped
        ) {
            this.dimension = dimension;
            this.controllerPos = controllerPos;
            this.facing = facing;
            this.blueprintType = blueprintType;
            this.playerUuid = playerUuid;
            this.linkedAccessPoint = linkedAccessPoint;
            this.queue = queue;
            this.animMode = animMode;
            this.durationTicks = Math.max(DreamwandData.MIN_ANIMATION_TICKS, durationTicks);
            this.flightLead = computeFlightLead(this.durationTicks);
            this.skippedCount = initialSkipped;
            this.sweepSchedule = (animMode == DreamwandAnimationMode.MINIMAL || animMode == DreamwandAnimationMode.SAKURA_RING)
                    ? LayerSweepSchedule.build(queue, true, controllerPos.getY() + 1.0F)
                    : null;
        }

        float initialScanY() {
            if (sweepSchedule != null) {
                return sweepSchedule.initialScanY();
            }
            return queue.isEmpty() ? controllerPos.getY() + 0.5F : queue.get(0).worldPos.getY() + 0.5F;
        }

        boolean step(MinecraftServer server) {
            ServerLevel level = server.getLevel(dimension);
            ServerPlayer player = server.getPlayerList().getPlayer(playerUuid);
            if (level == null || player == null) {
                return true;
            }

            IGrid grid = linkedAccessPoint != null
                    ? WirelessLinkHelper.resolveActivePoweredGrid(level, linkedAccessPoint)
                    : null;
            MEStorage meStorage = grid != null ? grid.getStorageService().getInventory() : null;
            IActionSource actionSource = IActionSource.ofPlayer(player);
            boolean creative = player.getAbilities().instabuild;

            if (animMode == DreamwandAnimationMode.INSTANT) {
                int removedThisTick = 0;
                int inspectedThisTick = 0;
                int maxBlocksPerTick = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                        .getDreamwandMaxBlocksPerTick();
                int maxInspectPerTick = Math.max(MAX_INSPECT_PER_TICK, maxBlocksPerTick * 4);

                while (cursor < queue.size() && removedThisTick < maxBlocksPerTick && inspectedThisTick < maxInspectPerTick) {
                    PlannedBlock pb = queue.get(cursor++);
                    inspectedThisTick++;
                    int r = processOneRemove(level, player, meStorage, actionSource, creative, pb, null, null);
                    if (r < 0) {
                        finish(level, player);
                        return true;
                    }
                    removedThisTick += r;
                }
                if (removedThisTick > 0) {
                    player.getInventory().setChanged();
                    player.inventoryMenu.broadcastChanges();
                }
                if (cursor >= queue.size()) {
                    finish(level, player);
                    return true;
                }
                return false;
            }

            elapsedTicks++;
            int size = queue.size();
            List<Long> primPos = new ArrayList<>();
            List<Integer> primCol = new ArrayList<>();
            List<Long> launchPos = new ArrayList<>();
            List<Integer> launchCol = new ArrayList<>();
            int removedThisTick = 0;

            float scanY;
            if (animMode == DreamwandAnimationMode.STAR_STREAM) {
                int tLaunch = elapsedTicks + flightLead;
                if (tLaunch <= durationTicks) {
                    int l0 = targetAtStream(tLaunch - 1, size, flightLead, durationTicks);
                    int l1 = targetAtStream(tLaunch, size, flightLead, durationTicks);
                    if (l1 > l0) {
                        sampleEntries(level, queue.subList(l0, l1), true, launchPos, launchCol);
                    }
                }
                if (elapsedTicks > flightLead) {
                    int target = targetAtStream(elapsedTicks, size, flightLead, durationTicks);
                    while (cursor < target && cursor < size) {
                        PlannedBlock pb = queue.get(cursor++);
                        int r = processOneRemove(level, player, meStorage, actionSource, creative, pb, primPos, primCol);
                        if (r < 0) {
                            float abortY = size == 0 ? controllerPos.getY() + 0.5F
                                    : queue.get(Math.min(size - 1, Math.max(0, cursor - 1))).worldPos.getY() + 0.5F;
                            sendAnimPacket(level, controllerPos, facing, SyncDreamwandAnimationPayload.STATUS_ABORTED,
                                    animMode, true, blueprintType, (float) elapsedTicks / durationTicks,
                                    abortY, flightLead, List.of(), List.of(), List.of(), List.of());
                            finish(level, player);
                            return true;
                        }
                        removedThisTick += r;
                    }
                }
                scanY = size == 0 ? controllerPos.getY() + 0.5F
                        : queue.get(Math.min(size - 1, Math.max(0, cursor - 1))).worldPos.getY() + 0.5F;
            } else {
                int target = sweepSchedule.evalTargetIndex(elapsedTicks, durationTicks);
                scanY = sweepSchedule.evalScanY(elapsedTicks, durationTicks);
                while (cursor < target && cursor < size) {
                    PlannedBlock pb = queue.get(cursor++);
                    int r = processOneRemove(level, player, meStorage, actionSource, creative, pb, primPos, primCol);
                    if (r < 0) {
                        sendAnimPacket(level, controllerPos, facing, SyncDreamwandAnimationPayload.STATUS_ABORTED,
                                animMode, true, blueprintType, (float) elapsedTicks / durationTicks,
                                scanY, flightLead, List.of(), List.of(), List.of(), List.of());
                        finish(level, player);
                        return true;
                    }
                    removedThisTick += r;
                }
            }

            if (removedThisTick > 0) {
                player.getInventory().setChanged();
                player.inventoryMenu.broadcastChanges();
            }

            float progress = Mth.clamp((float) elapsedTicks / (float) durationTicks, 0.0F, 1.0F);
            boolean done = elapsedTicks >= durationTicks;
            if (elapsedTicks % 10 == 0 && !done) {
                level.playSound(null, controllerPos, SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.PLAYERS, 0.35F, 1.45F - 0.45F * progress);
            }

            sendAnimPacket(level, controllerPos, facing,
                    done ? SyncDreamwandAnimationPayload.STATUS_FINISHED : SyncDreamwandAnimationPayload.STATUS_UPDATE,
                    animMode, true, blueprintType, progress, scanY, flightLead,
                    capLong(primPos), capInt(primCol), launchPos, launchCol);

            if (done) {
                finish(level, player);
                return true;
            }
            return false;
        }

        private static List<Long> capLong(List<Long> src) {
            if (src.size() <= SyncDreamwandAnimationPayload.MAX_SAMPLES) return src;
            List<Long> out = new ArrayList<>(SyncDreamwandAnimationPayload.MAX_SAMPLES);
            int stride = Math.max(1, (int) Math.ceil(src.size() / (double) SyncDreamwandAnimationPayload.MAX_SAMPLES));
            for (int i = 0; i < src.size() && out.size() < SyncDreamwandAnimationPayload.MAX_SAMPLES; i += stride) {
                out.add(src.get(i));
            }
            return out;
        }

        private static List<Integer> capInt(List<Integer> src) {
            if (src.size() <= SyncDreamwandAnimationPayload.MAX_SAMPLES) return src;
            List<Integer> out = new ArrayList<>(SyncDreamwandAnimationPayload.MAX_SAMPLES);
            int stride = Math.max(1, (int) Math.ceil(src.size() / (double) SyncDreamwandAnimationPayload.MAX_SAMPLES));
            for (int i = 0; i < src.size() && out.size() < SyncDreamwandAnimationPayload.MAX_SAMPLES; i += stride) {
                out.add(src.get(i));
            }
            return out;
        }

        private int processOneRemove(
                ServerLevel level, ServerPlayer player, @Nullable MEStorage meStorage,
                IActionSource actionSource, boolean creative, PlannedBlock pb,
                @Nullable List<Long> outPos, @Nullable List<Integer> outCol
        ) {
            BlockPos wp = pb.worldPos;
            if (!level.isInWorldBounds(wp) || !level.isLoaded(wp)) {
                skippedCount++;
                return 0;
            }
            if (!creative && com.sakurarina.sakuramemorial.util.UnbreakableBlockHelper.isInProtectedRegion(level, wp)) {
                skippedCount++;
                return 0;
            }

            BlockState existing = level.getBlockState(wp);
            if (existing.isAir() || !pb.entry.matcher().matches(existing)) {
                return 0;
            }

            int rgb = existing.getMapColor(level, wp).col;
            if (rgb == 0) rgb = 0xE8B8D8;

            BlockEntity be = level.getBlockEntity(wp);
            if (creative) {
                clearInternalUnitInventories(be);
                level.removeBlockEntity(wp);
                level.setBlock(wp, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                removedCount++;
                if (!didUnformRevalidate) {
                    didUnformRevalidate = true;
                    revalidateControllerImmediately(level, controllerPos);
                }
                if (outPos != null && outCol != null) {
                    outPos.add(wp.asLong());
                    outCol.add(rgb);
                }
                return 1;
            }

            List<ItemStack> drops = collectDismantleDrops(level, wp, existing, be, player);
            if (!canStoreAllDrops(player.getInventory(), meStorage, actionSource, drops)) {
                stoppedForSpace = true;
                return -1;
            }

            // Clear internal inventories before setBlock(AIR) so onRemove never duplicates dropped stacks
            clearInternalUnitInventories(be);
            level.removeBlockEntity(wp);
            level.setBlock(wp, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            storeAllDrops(level, player, meStorage, actionSource, drops);
            removedCount++;
            if (!didUnformRevalidate) {
                didUnformRevalidate = true;
                revalidateControllerImmediately(level, controllerPos);
            }
            if (outPos != null && outCol != null) {
                outPos.add(wp.asLong());
                outCol.add(rgb);
            }
            return 1;
        }

        private void finish(ServerLevel level, ServerPlayer player) {
            if (stoppedForSpace) {
                player.sendSystemMessage(Component.translatable(
                        "message.sakuramemorial.dreamwand.dismantle_stopped_full",
                        blueprintType.displayName(),
                        removedCount
                ).withStyle(ChatFormatting.RED));
                level.playSound(null, controllerPos,
                        com.sakurarina.sakuramemorial.sound.ModSounds.DREAMWAND_BUILD_ERROR.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
            } else {
                player.sendSystemMessage(Component.translatable(
                        "message.sakuramemorial.dreamwand.dismantle_done",
                        blueprintType.displayName(),
                        removedCount,
                        skippedCount
                ).withStyle(ChatFormatting.GREEN));
                level.playSound(null, controllerPos,
                        com.sakurarina.sakuramemorial.sound.ModSounds.DREAMWAND_BUILD_COMPLETE.get(), SoundSource.PLAYERS, 0.85F, 0.92F);
            }
        }
    }

    private static List<ItemStack> collectDismantleDrops(
            ServerLevel level,
            BlockPos pos,
            BlockState state,
            @Nullable BlockEntity be,
            ServerPlayer player
    ) {
        List<ItemStack> all = new ArrayList<>();
        List<ItemStack> blockDrops = Block.getDrops(state, level, pos, be, player, ItemStack.EMPTY);
        if (!blockDrops.isEmpty()) {
            for (ItemStack s : blockDrops) {
                if (!s.isEmpty()) {
                    all.add(s.copy());
                }
            }
        } else {
            Item item = state.getBlock().asItem();
            if (item != Items.AIR) {
                all.add(new ItemStack(item));
            }
        }
        if (be instanceof PermafrostPantheonUnitBlockEntity pUnit && pUnit.getItemHandler() != null) {
            var inv = pUnit.getItemHandler();
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (!s.isEmpty()) {
                    all.add(s.copy());
                }
            }
        } else if (be instanceof SakuraWonderlandUnitBlockEntity wUnit && wUnit.getPatternInventory() != null) {
            var inv = wUnit.getPatternInventory();
            for (int i = 0; i < inv.size(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (!s.isEmpty()) {
                    all.add(s.copy());
                }
            }
        }
        if (be instanceof IMultiblockLinkUnitHost linkHost) {
            ItemStack sing = linkHost.getSingularityInventory().getStackInSlot(0);
            if (!sing.isEmpty()) {
                all.add(sing.copy());
            }
        }
        return all;
    }

    private static void clearInternalUnitInventories(@Nullable BlockEntity be) {
        if (be instanceof IMultiblockLinkUnitHost linkHost) {
            linkHost.getSingularityInventory().setItemDirect(0, ItemStack.EMPTY);
        }
        if (be instanceof IMultiblockAnchorUnitHost anchorHost) {
            anchorHost.releaseAllForcedChunks();
        }
        if (be instanceof PermafrostPantheonUnitBlockEntity pUnit && pUnit.getItemHandler() != null) {
            var inv = pUnit.getItemHandler();
            for (int i = 0; i < inv.getSlots(); i++) {
                inv.setStackInSlot(i, ItemStack.EMPTY);
            }
        } else if (be instanceof SakuraWonderlandUnitBlockEntity wUnit && wUnit.getPatternInventory() != null) {
            var inv = wUnit.getPatternInventory();
            for (int i = 0; i < inv.size(); i++) {
                wUnit.setPatternDirect(i, ItemStack.EMPTY);
            }
        }
    }

    private static boolean canStoreAllDrops(
            Inventory inv,
            @Nullable MEStorage meStorage,
            IActionSource src,
            List<ItemStack> drops
    ) {
        if (drops.isEmpty()) {
            return true;
        }
        int invSize = inv.items.size();
        ItemStack[] virtualInv = new ItemStack[invSize];
        for (int i = 0; i < invSize; i++) {
            ItemStack st = inv.items.get(i);
            virtualInv[i] = st.isEmpty() ? ItemStack.EMPTY : st.copy();
        }

        Map<AEItemKey, Long> aeNeed = new LinkedHashMap<>();
        for (ItemStack drop : drops) {
            if (drop.isEmpty()) {
                continue;
            }
            int remaining = drop.getCount();
            int maxStack = drop.getMaxStackSize();
            for (int i = 0; i < invSize && remaining > 0; i++) {
                ItemStack slot = virtualInv[i];
                if (!slot.isEmpty() && ItemStack.isSameItemSameComponents(slot, drop) && slot.getCount() < maxStack) {
                    int canAdd = Math.min(remaining, maxStack - slot.getCount());
                    slot.grow(canAdd);
                    remaining -= canAdd;
                }
            }
            for (int i = 0; i < invSize && remaining > 0; i++) {
                if (virtualInv[i].isEmpty()) {
                    int canAdd = Math.min(remaining, maxStack);
                    virtualInv[i] = drop.copyWithCount(canAdd);
                    remaining -= canAdd;
                }
            }
            if (remaining > 0) {
                if (meStorage == null) {
                    return false;
                }
                AEItemKey key = AEItemKey.of(drop);
                if (key == null) {
                    return false;
                }
                aeNeed.merge(key, (long) remaining, Long::sum);
            }
        }

        for (Map.Entry<AEItemKey, Long> e : aeNeed.entrySet()) {
            long needed = e.getValue();
            if (needed <= 0L) {
                continue;
            }
            long canInsert = meStorage.insert(e.getKey(), needed, Actionable.SIMULATE, src);
            if (canInsert < needed) {
                return false;
            }
        }
        return true;
    }

    private static void storeAllDrops(
            ServerLevel level,
            ServerPlayer player,
            @Nullable MEStorage meStorage,
            IActionSource src,
            List<ItemStack> drops
    ) {
        Inventory inv = player.getInventory();
        for (ItemStack drop : drops) {
            if (drop.isEmpty()) {
                continue;
            }
            ItemStack rem = drop.copy();
            // 1. Insert into linked ME Network FIRST
            if (meStorage != null) {
                AEItemKey key = AEItemKey.of(rem);
                if (key != null) {
                    long inserted = meStorage.insert(key, rem.getCount(), Actionable.MODULATE, src);
                    if (inserted > 0L) {
                        rem.shrink((int) Math.min(rem.getCount(), inserted));
                    }
                }
            }
            // 2. Fallback to player inventory
            if (!rem.isEmpty()) {
                inv.add(rem);
            }
            // 3. Fallback drop in world if both ME and inventory are full
            if (!rem.isEmpty()) {
                Containers.dropItemStack(level, player.getX(), player.getY(), player.getZ(), rem);
            }
        }
    }

    private static boolean hasItemAvailable(
            Inventory inv,
            @Nullable MEStorage meStorage,
            IActionSource src,
            Item item
    ) {
        if (item == Items.AIR) {
            return false;
        }
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(item)) {
                return true;
            }
        }
        if (meStorage != null) {
            AEItemKey key = AEItemKey.of(item);
            if (key != null && meStorage.extract(key, 1L, Actionable.SIMULATE, src) >= 1L) {
                return true;
            }
        }
        return false;
    }

    private static boolean extractItemFromSupplies(
            Inventory inv,
            @Nullable MEStorage meStorage,
            IActionSource src,
            Item item
    ) {
        // 1. Player inventory first
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.is(item)) {
                st.shrink(1);
                if (st.isEmpty()) {
                    inv.setItem(i, ItemStack.EMPTY);
                }
                return true;
            }
        }
        // 2. Bound ME network (zero energy cost!)
        if (meStorage != null) {
            AEItemKey key = AEItemKey.of(item);
            if (key != null && meStorage.extract(key, 1L, Actionable.SIMULATE, src) >= 1L) {
                return meStorage.extract(key, 1L, Actionable.MODULATE, src) >= 1L;
            }
        }
        return false;
    }
}
