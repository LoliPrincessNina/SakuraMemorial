package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Low-overhead static AABB registry preventing hostile and aggressive-capable neutral mobs
 * from spawning inside or atop (including roofs/exterior ledges) any formed multiblock structure.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class MultiblockSpawnGuard {

    private static final Map<ResourceKey<Level>, Map<BlockPos, AABB>> FORMED_BOUNDS = new ConcurrentHashMap<>();

    private MultiblockSpawnGuard() {
    }

    public static void register(Level level, BlockPos origin, Direction facing, MultiblockBlueprint blueprint) {
        if (level.isClientSide) {
            return;
        }
        BlockPos minL = blueprint.getMinLocal();
        BlockPos maxL = blueprint.getMaxLocal();
        BlockPos a = MultiblockBlueprint.toWorldPos(origin, minL, facing);
        BlockPos b = MultiblockBlueprint.toWorldPos(origin, maxL, facing);
        double minX = Math.min(a.getX(), b.getX()) - 1.0;
        double minY = Math.min(a.getY(), b.getY()) - 1.0;
        double minZ = Math.min(a.getZ(), b.getZ()) - 1.0;
        double maxX = Math.max(a.getX(), b.getX()) + 2.0;
        double maxY = Math.max(a.getY(), b.getY()) + 3.0; // protect roofs & top ledges
        double maxZ = Math.max(a.getZ(), b.getZ()) + 2.0;
        AABB box = new AABB(minX, minY, minZ, maxX, maxY, maxZ);
        FORMED_BOUNDS.computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>()).put(origin.immutable(), box);
    }

    public static void unregister(Level level, BlockPos origin) {
        if (level == null || level.isClientSide) {
            return;
        }
        Map<BlockPos, AABB> map = FORMED_BOUNDS.get(level.dimension());
        if (map != null) {
            map.remove(origin);
            if (map.isEmpty()) {
                FORMED_BOUNDS.remove(level.dimension());
            }
        }
    }

    @SubscribeEvent
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (!com.sakurarina.sakuramemorial.config.SakuraServerConfig.isEnableMultiblockSpawnGuard()) {
            return;
        }
        if (!(event.getLevel() instanceof Level level) || level.isClientSide) {
            return;
        }
        Map<BlockPos, AABB> map = FORMED_BOUNDS.get(level.dimension());
        if (map == null || map.isEmpty()) {
            return;
        }
        Mob mob = event.getEntity();
        if (!isBlockedMob(mob)) {
            return;
        }
        double x = event.getX();
        double y = event.getY();
        double z = event.getZ();
        for (AABB box : map.values()) {
            if (box.contains(x, y, z)) {
                event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
                return;
            }
        }
    }

    private static boolean isBlockedMob(Mob mob) {
        MobCategory cat = mob.getType().getCategory();
        return mob instanceof Enemy
                || mob instanceof NeutralMob
                || cat == MobCategory.MONSTER
                || cat == MobCategory.AMBIENT; // Prevents vanilla Bats inside dark multiblock interiors (e.g. Permafrost Pantheon)
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        FORMED_BOUNDS.clear();
    }
}
