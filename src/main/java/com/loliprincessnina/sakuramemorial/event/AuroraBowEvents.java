package com.loliprincessnina.sakuramemorial.event;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.item.AuroraBowItem;
import com.loliprincessnina.sakuramemorial.network.AuroraBowLeftClickPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles Aurora Bow left-click interception (air, block, entity) and tracks independent
 * server/client cooldowns for Explosive Arrow, Rebound Arrow, and Sky Arrow.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class AuroraBowEvents {

    private static final Map<UUID, Long> EXPLOSIVE_READY_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> REBOUND_READY_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> SKY_READY_TICK = new ConcurrentHashMap<>();

    private static volatile long clientExplosiveReadyTick = 0L;
    private static volatile long clientReboundReadyTick = 0L;
    private static volatile long clientSkyReadyTick = 0L;

    private AuroraBowEvents() {
    }

    public static long getExplosiveRemainingTicks(UUID playerId, long now) {
        Long ready = EXPLOSIVE_READY_TICK.get(playerId);
        return ready == null ? 0L : Math.max(0L, ready - now);
    }

    public static void setExplosiveCooldown(UUID playerId, long readyTick) {
        EXPLOSIVE_READY_TICK.put(playerId, readyTick);
    }

    public static long getReboundRemainingTicks(UUID playerId, long now) {
        Long ready = REBOUND_READY_TICK.get(playerId);
        return ready == null ? 0L : Math.max(0L, ready - now);
    }

    public static void setReboundCooldown(UUID playerId, long readyTick) {
        REBOUND_READY_TICK.put(playerId, readyTick);
    }

    public static long getSkyRemainingTicks(UUID playerId, long now) {
        Long ready = SKY_READY_TICK.get(playerId);
        return ready == null ? 0L : Math.max(0L, ready - now);
    }

    public static void setSkyCooldown(UUID playerId, long readyTick) {
        SKY_READY_TICK.put(playerId, readyTick);
    }

    public static void syncClientCooldowns(long clientGameTime, int explosiveRem, int reboundRem, int skyRem) {
        clientExplosiveReadyTick = explosiveRem > 0 ? clientGameTime + explosiveRem : 0L;
        clientReboundReadyTick = reboundRem > 0 ? clientGameTime + reboundRem : 0L;
        clientSkyReadyTick = skyRem > 0 ? clientGameTime + skyRem : 0L;
    }

    public static long getClientExplosiveRemainingTicks(long clientGameTime) {
        long ready = clientExplosiveReadyTick;
        return ready <= 0L ? 0L : Math.max(0L, ready - clientGameTime);
    }

    public static long getClientReboundRemainingTicks(long clientGameTime) {
        long ready = clientReboundReadyTick;
        return ready <= 0L ? 0L : Math.max(0L, ready - clientGameTime);
    }

    public static long getClientSkyRemainingTicks(long clientGameTime) {
        long ready = clientSkyReadyTick;
        return ready <= 0L ? 0L : Math.max(0L, ready - clientGameTime);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        EXPLOSIVE_READY_TICK.clear();
        REBOUND_READY_TICK.clear();
        SKY_READY_TICK.clear();
        clientExplosiveReadyTick = 0L;
        clientReboundReadyTick = 0L;
        clientSkyReadyTick = 0L;
    }

    /**
     * Cancels melee attack when holding Aurora Bow and fires a Crystal Arrow instead.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttackEntity(AttackEntityEvent event) {
        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof AuroraBowItem bow)) {
            return;
        }
        event.setCanceled(true);
        if (player.level() instanceof ServerLevel serverLevel) {
            bow.tryFireCrystalArrow(serverLevel, player, held);
        }
    }

    /**
     * Cancels left-click block mining (including Creative mode breaking) and fires a Crystal Arrow instead.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof AuroraBowItem bow)) {
            return;
        }
        event.setCanceled(true);
        if (event.getLevel() instanceof ServerLevel serverLevel
                && event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) {
            bow.tryFireCrystalArrow(serverLevel, player, held);
        }
    }

    /**
     * Client-side empty air left-click sends a custom packet to fire a Crystal Arrow on the server.
     */
    @SubscribeEvent
    public static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
        Player player = event.getEntity();
        if (player.getMainHandItem().getItem() instanceof AuroraBowItem) {
            PacketDistributor.sendToServer(AuroraBowLeftClickPayload.INSTANCE);
        }
    }
}
