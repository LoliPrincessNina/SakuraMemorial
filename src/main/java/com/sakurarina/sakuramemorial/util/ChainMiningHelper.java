package com.sakurarina.sakuramemorial.util;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolData;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.sakurarina.sakuramemorial.item.OmniToolChainShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Shared chain-action / vein-mining adapter used by {@code SakuraMemoryCardItem},
 * {@code MemorialStaffItem}, and {@code CosmiliteOmniToolItem}, plus Omni-Tool
 * geometric shape selection and server-side Ctrl modifier tracking.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class ChainMiningHelper {

    public static final int MIN_CHAIN_LIMIT = 1;
    public static final int HARD_MAX_CHAIN_LIMIT = 4096;
    public static final int MAX_CHAIN_LIMIT = 1024;
    public static final int DEFAULT_CHAIN_LIMIT = 64;

    public static int getEffectiveMaxChainLimit() {
        return com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit();
    }

    private static final Map<UUID, Boolean> SERVER_CTRL_STATE = new ConcurrentHashMap<>();

    /**
     * 6 face-adjacent offsets (Manhattan distance 1).
     */
    private static final int[][] OFFSETS_6 = {
            {1, 0, 0}, {-1, 0, 0},
            {0, 1, 0}, {0, -1, 0},
            {0, 0, 1}, {0, 0, -1}
    };

    /**
     * 26 cubic-neighborhood offsets (3x3x3 excluding origin), ordered by Manhattan distance
     * (6 faces -> 12 edges -> 8 corners) for natural radial BFS expansion.
     */
    private static final int[][] OFFSETS_26 = buildOffsets26();

    private ChainMiningHelper() {
    }

    private static int[][] buildOffsets26() {
        List<int[]> list = new ArrayList<>(26);
        for (int dist = 1; dist <= 3; dist++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (Math.abs(dx) + Math.abs(dy) + Math.abs(dz) == dist) {
                            list.add(new int[]{dx, dy, dz});
                        }
                    }
                }
            }
        }
        return list.toArray(new int[0][]);
    }

    // ==================== Server-Side Ctrl State ====================

    public static void setCtrlDown(Player player, boolean down) {
        if (player == null) {
            return;
        }
        if (down) {
            SERVER_CTRL_STATE.put(player.getUUID(), Boolean.TRUE);
        } else {
            SERVER_CTRL_STATE.remove(player.getUUID());
        }
    }

    public static boolean isCtrlDown(Player player) {
        if (player == null) {
            return false;
        }
        return Boolean.TRUE.equals(SERVER_CTRL_STATE.get(player.getUUID()));
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null) {
            SERVER_CTRL_STATE.remove(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        SERVER_CTRL_STATE.clear();
    }

    // ==================== Core BFS Adapter ====================

    public static boolean isLoadedChunkPos(Level level, BlockPos pos) {
        return level.isInWorldBounds(pos)
                && level.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4);
    }

    /**
     * Generic BFS chain collector strictly restricted to already-loaded chunks.
     *
     * @param includeDiagonals {@code true} for 3x3x3 (26-neighbor) expansion, {@code false} for 6-face expansion
     */
    public static List<BlockPos> collectBfs(
            Level level,
            BlockPos originPos,
            int maxTargets,
            boolean includeDiagonals,
            Predicate<BlockPos> matcher
    ) {
        if (maxTargets <= 0 || !isLoadedChunkPos(level, originPos)) {
            return List.of();
        }
        BlockPos start = originPos.immutable();
        if (!matcher.test(start)) {
            return List.of();
        }
        if (maxTargets == 1) {
            return List.of(start);
        }

        int[][] offsets = includeDiagonals ? OFFSETS_26 : OFFSETS_6;
        List<BlockPos> result = new ArrayList<>(Math.min(maxTargets, 64));
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty() && result.size() < maxTargets) {
            BlockPos current = queue.poll();
            if (!isLoadedChunkPos(level, current) || !matcher.test(current)) {
                continue;
            }
            result.add(current);
            if (result.size() >= maxTargets) {
                break;
            }
            for (int[] off : offsets) {
                BlockPos next = current.offset(off[0], off[1], off[2]);
                if (!visited.add(next) || !isLoadedChunkPos(level, next)) {
                    continue;
                }
                if (matcher.test(next)) {
                    queue.add(next);
                }
            }
        }
        return result;
    }

    // ==================== Omni-Tool Geometric & Shapeless Collector ====================

    /**
     * Computes all blocks to be mined by {@link CosmiliteOmniToolItem} for the active shape,
     * shared identically between server execution and client wireframe preview.
     */
    public static List<BlockPos> collectOmniToolTargets(
            Level level,
            Player player,
            BlockPos originPos,
            BlockState originState,
            ItemStack toolStack,
            CosmiliteOmniToolData data,
            boolean forceChain,
            int maxAffordable
    ) {
        if (!(toolStack.getItem() instanceof CosmiliteOmniToolItem omniTool)) {
            return List.of();
        }
        if (maxAffordable <= 0 || !isLoadedChunkPos(level, originPos)) {
            return List.of();
        }
        if (!isOmniToolMineable(level, player, originPos, originState, toolStack, omniTool)) {
            return List.of();
        }

        boolean doChain = forceChain || data.chainEnabled();
        if (!doChain) {
            return List.of(originPos.immutable());
        }

        int maxChain = getEffectiveMaxChainLimit();
        int configuredLimit = Mth.clamp(data.chainLimit(), MIN_CHAIN_LIMIT, maxChain);
        OmniToolChainShape shape = data.chainShape();

        if (shape == OmniToolChainShape.SHAPELESS) {
            int effectiveLimit = Math.min(configuredLimit, maxAffordable);
            Block originBlock = originState.getBlock();
            return collectBfs(level, originPos, effectiveLimit, true, pos -> {
                BlockState state = level.getBlockState(pos);
                return state.getBlock() == originBlock
                        && isOmniToolMineable(level, player, pos, state, toolStack, omniTool);
            });
        }

        // Geometric shapes never chain-break containers / blocks with BlockEntities (e.g. chests, furnaces, machines)
        if (originState.hasBlockEntity()) {
            return List.of();
        }

        Direction facing = player.getDirection();
        Direction right = facing.getClockWise();
        int playerFootY = player.getBlockY();

        LinkedHashSet<BlockPos> candidates = new LinkedHashSet<>();

        switch (shape) {
            case TUNNEL_1X2 -> {
                // 1 wide x 2 high tunnel along horizontal facing, 2 blocks per group, max 1024 blocks (512 slices)
                int slices = Mth.clamp((configuredLimit + 1) / 2, 1, 512);
                int baseY = (originPos.getY() == playerFootY + 1) ? playerFootY : originPos.getY();
                for (int d = 0; d < slices; d++) {
                    int x = originPos.getX() + facing.getStepX() * d;
                    int z = originPos.getZ() + facing.getStepZ() * d;
                    candidates.add(new BlockPos(x, baseY, z));
                    candidates.add(new BlockPos(x, baseY + 1, z));
                }
            }
            case TUNNEL_3X3 -> {
                // 3 wide x 3 high tunnel along horizontal facing, strictly 9 blocks per group, max 100 slices (900 blocks)
                int slices = Mth.clamp((configuredLimit + 8) / 9, 1, 100);
                int baseY = originPos.getY() >= playerFootY
                        ? Math.max(originPos.getY() - 1, playerFootY)
                        : originPos.getY() - 1;
                for (int d = 0; d < slices; d++) {
                    int cx = originPos.getX() + facing.getStepX() * d;
                    int cz = originPos.getZ() + facing.getStepZ() * d;
                    for (int dy = 0; dy < 3; dy++) {
                        for (int w = -1; w <= 1; w++) {
                            candidates.add(new BlockPos(
                                    cx + right.getStepX() * w,
                                    baseY + dy,
                                    cz + right.getStepZ() * w
                            ));
                        }
                    }
                }
            }
            case STAIRCASE_UP -> {
                // 1 wide x 3 high 45-degree upward staircase, 3 blocks per group, max 300 steps (900 blocks)
                int steps = Mth.clamp((configuredLimit + 2) / 3, 1, 300);
                int baseY = (originPos.getY() == playerFootY + 1) ? playerFootY : originPos.getY();
                for (int d = 0; d < steps; d++) {
                    int x = originPos.getX() + facing.getStepX() * d;
                    int z = originPos.getZ() + facing.getStepZ() * d;
                    int sy = baseY + d;
                    candidates.add(new BlockPos(x, sy, z));
                    candidates.add(new BlockPos(x, sy + 1, z));
                    candidates.add(new BlockPos(x, sy + 2, z));
                }
            }
            case STAIRCASE_DOWN -> {
                // 1 wide x 3 high 45-degree downward staircase, 3 blocks per group, max 300 steps (900 blocks)
                int steps = Mth.clamp((configuredLimit + 2) / 3, 1, 300);
                int baseY = (originPos.getY() == playerFootY + 1) ? playerFootY : originPos.getY();
                for (int d = 0; d < steps; d++) {
                    int x = originPos.getX() + facing.getStepX() * d;
                    int z = originPos.getZ() + facing.getStepZ() * d;
                    int sy = baseY - d;
                    candidates.add(new BlockPos(x, sy, z));
                    candidates.add(new BlockPos(x, sy + 1, z));
                    candidates.add(new BlockPos(x, sy + 2, z));
                }
            }
            case HORIZONTAL_PLANE -> {
                // Same-Y regular rectangle (width * length <= min(configuredLimit, shape max))
                int effLimit = Math.min(configuredLimit, shape.getMaxBlocks());
                int w = Math.max(1, (int) Math.floor(Math.sqrt(effLimit)));
                int l = Math.max(1, effLimit / w);
                int uStart = -(w / 2);
                int vStart = -(l / 2);
                int y = originPos.getY();
                for (int v = vStart; v < vStart + l; v++) {
                    for (int u = uStart; u < uStart + w; u++) {
                        int x = originPos.getX() + right.getStepX() * u + facing.getStepX() * v;
                        int z = originPos.getZ() + right.getStepZ() * u + facing.getStepZ() * v;
                        candidates.add(new BlockPos(x, y, z));
                    }
                }
            }
            case VERTICAL_PLANE -> {
                // Regular rectangular wall perpendicular to facing (X-Y when facing N/S, Z-Y when facing E/W)
                // Bottom Y is strictly clamped to >= player.getBlockY()
                int effLimit = Math.min(configuredLimit, shape.getMaxBlocks());
                int w = Math.max(1, (int) Math.floor(Math.sqrt(effLimit)));
                int h = Math.max(1, effLimit / w);
                int uStart = -(w / 2);
                int yStart = Math.max(originPos.getY() - (h / 2), playerFootY);
                for (int dy = 0; dy < h; dy++) {
                    int y = yStart + dy;
                    for (int u = uStart; u < uStart + w; u++) {
                        int x = originPos.getX() + right.getStepX() * u;
                        int z = originPos.getZ() + right.getStepZ() * u;
                        candidates.add(new BlockPos(x, y, z));
                    }
                }
            }
            case CUBE_9X9X9 -> {
                // Solid 9x9x9 cube (729 blocks), bottom Y strictly clamped to >= player.getBlockY()
                int yStart = Math.max(originPos.getY() - 4, playerFootY);
                for (int dy = 0; dy < 9; dy++) {
                    int y = yStart + dy;
                    for (int dx = -4; dx <= 4; dx++) {
                        for (int dz = -4; dz <= 4; dz++) {
                            candidates.add(new BlockPos(originPos.getX() + dx, y, originPos.getZ() + dz));
                        }
                    }
                }
            }
            default -> {
            }
        }

        int hardCap = Math.min(Math.min(shape.getMaxBlocks(), maxChain), maxAffordable);
        List<BlockPos> result = new ArrayList<>(Math.min(candidates.size(), hardCap));

        // Ensure origin is first if it satisfies the shape's floor constraint
        boolean floorClamped = (shape == OmniToolChainShape.VERTICAL_PLANE || shape == OmniToolChainShape.CUBE_9X9X9);
        if (!floorClamped || originPos.getY() >= playerFootY) {
            BlockPos start = originPos.immutable();
            if (candidates.contains(start)) {
                result.add(start);
            }
        }

        for (BlockPos pos : candidates) {
            if (result.size() >= hardCap) {
                break;
            }
            if (pos.equals(originPos)) {
                continue;
            }
            if (floorClamped && pos.getY() < playerFootY) {
                continue;
            }
            if (!isLoadedChunkPos(level, pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.hasBlockEntity()) {
                continue;
            }
            if (isOmniToolMineable(level, player, pos, state, toolStack, omniTool)) {
                result.add(pos);
            }
        }

        return result;
    }

    private static boolean isOmniToolMineable(
            Level level,
            Player player,
            BlockPos pos,
            BlockState state,
            ItemStack toolStack,
            CosmiliteOmniToolItem omniTool
    ) {
        if (state.isAir() || state.getBlock() instanceof LiquidBlock) {
            return false;
        }
        if (!level.mayInteract(player, pos)) {
            return false;
        }
        return omniTool.canMineBlockForPlayer(toolStack, state, player);
    }
}
