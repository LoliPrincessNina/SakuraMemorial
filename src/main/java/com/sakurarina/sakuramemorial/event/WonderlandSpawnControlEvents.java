package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Enemy;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;

/**
 * Natural spawn filter for the Alice in Wonderland dimension ({@code sakuramemorial:alice_in_wonderland}):
 * <ul>
 *   <li>Allows all {@code sakuramemorial} entities.</li>
 *   <li>Allows passive vanilla {@link Animal}s (excluding {@link NeutralMob} and {@link Enemy}).</li>
 *   <li>Blocks all external-mod entities and all vanilla neutral/hostile mobs from natural spawning.</li>
 *   <li>Never blocks Spawn Eggs, {@code /summon} commands, Mob Spawners, breeding, or structure spawns.</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class WonderlandSpawnControlEvents {

    private WonderlandSpawnControlEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPositionCheck(MobSpawnEvent.PositionCheck event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) {
            return;
        }
        if (!sl.dimension().equals(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL)) {
            return;
        }
        if (!isNaturalSpawnType(event.getSpawnType())) {
            return;
        }

        Mob mob = event.getEntity();
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (SakuraMemorial.MOD_ID.equals(id.getNamespace())) {
            return;
        }

        // Allow only passive vanilla animals (block all neutral mobs, hostile enemies, and external mods)
        if ("minecraft".equals(id.getNamespace())
                && mob instanceof Animal
                && !(mob instanceof NeutralMob)
                && !(mob instanceof Enemy)) {
            return;
        }

        event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
    }

    private static boolean isNaturalSpawnType(MobSpawnType type) {
        return type == MobSpawnType.NATURAL
                || type == MobSpawnType.CHUNK_GENERATION
                || type == MobSpawnType.PATROL
                || type == MobSpawnType.EVENT
                || type == MobSpawnType.REINFORCEMENT;
    }
}
