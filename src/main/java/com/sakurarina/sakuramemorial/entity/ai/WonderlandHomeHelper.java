package com.sakurarina.sakuramemorial.entity.ai;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * Persists Wonderland structure resident home positions and tether radii in {@code NeoForgeData}
 * so {@link Mob#restrictTo(BlockPos, int)} is automatically restored across chunk reloads and restarts.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class WonderlandHomeHelper {

    public static final String KEY_HOME_BOUND = "sakuramemorial.home_bound";
    public static final String KEY_HOME_X = "sakuramemorial.home_x";
    public static final String KEY_HOME_Y = "sakuramemorial.home_y";
    public static final String KEY_HOME_Z = "sakuramemorial.home_z";
    public static final String KEY_HOME_RADIUS = "sakuramemorial.home_radius";

    private WonderlandHomeHelper() {
    }

    public static void bindHome(Mob mob, BlockPos pos, int radius) {
        int clampedRadius = Math.max(1, radius);
        CompoundTag data = mob.getPersistentData();
        data.putBoolean(KEY_HOME_BOUND, true);
        data.putInt(KEY_HOME_X, pos.getX());
        data.putInt(KEY_HOME_Y, pos.getY());
        data.putInt(KEY_HOME_Z, pos.getZ());
        data.putInt(KEY_HOME_RADIUS, clampedRadius);
        mob.restrictTo(pos, clampedRadius);
    }

    public static boolean hasBoundHome(Mob mob) {
        return mob.getPersistentData().getBoolean(KEY_HOME_BOUND);
    }

    public static BlockPos getHomePos(Mob mob) {
        CompoundTag data = mob.getPersistentData();
        return new BlockPos(
                data.getInt(KEY_HOME_X),
                data.getInt(KEY_HOME_Y),
                data.getInt(KEY_HOME_Z)
        );
    }

    public static int getHomeRadius(Mob mob) {
        return Math.max(1, mob.getPersistentData().getInt(KEY_HOME_RADIUS));
    }

    public static boolean isOutsideHome(Mob mob) {
        if (!hasBoundHome(mob)) {
            return false;
        }
        BlockPos home = getHomePos(mob);
        double radius = getHomeRadius(mob);
        return mob.distanceToSqr(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D) > radius * radius;
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob && hasBoundHome(mob)) {
            mob.restrictTo(getHomePos(mob), getHomeRadius(mob));
        }
    }
}
