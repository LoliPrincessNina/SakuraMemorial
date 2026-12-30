package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.compat.curios.CuriosBridge;
import com.sakurarina.sakuramemorial.entity.IcyEntity;
import com.sakurarina.sakuramemorial.item.CryoSaberItem;
import com.sakurarina.sakuramemorial.item.IcySummonState;
import com.sakurarina.sakuramemorial.item.IcyTotemState;
import com.sakurarina.sakuramemorial.util.ModTags;
import com.sakurarina.sakuramemorial.worlddata.IcySavedData;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.joml.Vector3f;

import java.util.UUID;

/**
 * Global NeoForge event handlers for {@link IcyEntity}:
 * <ul>
 *     <li>Projectile reflection for all non-ice projectiles hitting Icy (preserving Master as Owner if shot by Master,
 *     otherwise reassigning Owner to Icy). Ice projectiles ({@code #sakuramemorial:ice_projectiles}) are never reflected
 *     and pass through to heal Icy.</li>
 *     <li>Owner death handling: removes loaded Icy with her 12-bolt exit barrage and clears {@link IcySavedData}.</li>
 *     <li>Immediate Cryo-Saber tooltip state sync on dimension change.</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class IcyEvents {

    private static final String ICY_DEFLECTED_TICK_KEY = "sakuramemorial_icy_deflected_tick";
    private static final String ICY_DEFLECTED_BY_KEY = "sakuramemorial_icy_deflected_by";
    private static final DustParticleOptions ICY_DEFLECT_SPARK =
            new DustParticleOptions(new Vector3f(0.42F, 0.90F, 1.00F), 1.05F);

    private IcyEvents() {
    }

    public static boolean isModItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key != null && SakuraMemorial.MOD_ID.equals(key.getNamespace());
    }

    public static boolean isHoldingModItem(Player player) {
        return isModItem(player.getMainHandItem()) || isModItem(player.getOffhandItem());
    }

    /**
     * Prevents Icy's owner from left-click attacking her while holding any item from this mod
     * or while wearing a powered Cryo-Soul in the active cryo_soul slot.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttackEntity(AttackEntityEvent event) {
        if (event.getTarget() instanceof IcyEntity icy
                && icy.isOwnedBy(event.getEntity())
                && (isHoldingModItem(event.getEntity()) || CuriosBridge.hasPoweredCryoSoul(event.getEntity()))) {
            event.setCanceled(true);
        }
    }

    /**
     * Blocks:
     * <ul>
     *   <li>All non-ice damage during Icy's 3s post-totem invulnerability window</li>
     *   <li>All non-ice damage from Icy's owner when wearing a powered Cryo-Soul (0 AE)</li>
     *   <li>Direct player-attack damage (e.g. sword sweep) when owner is holding any item from this mod</li>
     * </ul>
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof IcyEntity icy)) {
            return;
        }
        // Always let freezing damage / ice projectiles reach IcyEntity#hurt so she absorbs & heals
        boolean isIceHeal = event.getSource().is(DamageTypeTags.IS_FREEZING)
                || (event.getSource().getDirectEntity() != null
                && event.getSource().getDirectEntity().getType().is(ModTags.EntityTypes.ICE_PROJECTILES));
        if (isIceHeal) {
            return;
        }

        // 1. Post-totem 3-second (60 ticks) true invulnerability window (immune to everything except /kill)
        if (icy.getTotemInvulnTicks() > 0 && !event.getSource().is(DamageTypes.GENERIC_KILL)) {
            event.setCanceled(true);
            return;
        }

        // 2. Cryo-Soul: complete immunity to all owner friendly fire (melee, projectiles, AoE, etc.)
        Entity attacker = event.getSource().getEntity();
        Entity direct = event.getSource().getDirectEntity();
        Player ownerAttacker = null;
        if (attacker instanceof Player p && icy.isOwnedBy(p)) {
            ownerAttacker = p;
        } else if (direct instanceof Player p && icy.isOwnedBy(p)) {
            ownerAttacker = p;
        }
        if (ownerAttacker != null && CuriosBridge.hasPoweredCryoSoul(ownerAttacker)) {
            event.setCanceled(true);
            return;
        }

        // 3. Base mod-item sweep protection
        if (event.getSource().is(DamageTypes.PLAYER_ATTACK)
                && event.getSource().isDirect()
                && attacker instanceof Player player
                && icy.isOwnedBy(player)
                && isHoldingModItem(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (!(event.getRayTraceResult() instanceof EntityHitResult entityHit)) {
            return;
        }
        if (!(entityHit.getEntity() instanceof IcyEntity icy) || !icy.isAlive()) {
            return;
        }

        Projectile projectile = event.getProjectile();
        if (projectile == null || !projectile.isAlive() || projectile.isRemoved()) {
            return;
        }

        // Ice projectiles (snowball, icy_bolt, etc.) are NOT reflected — let them impact & heal Icy
        if (projectile.getType().is(ModTags.EntityTypes.ICE_PROJECTILES)) {
            return;
        }

        // Aurora Bow arrows fired by Icy's owner completely ignore Icy
        if (projectile instanceof com.sakurarina.sakuramemorial.entity.AuroraArrowEntity
                && projectile.getOwner() != null
                && icy.isOwnedBy(projectile.getOwner())) {
            event.setCanceled(true);
            return;
        }

        // Ignore already-grounded arrows
        if (projectile instanceof AbstractArrow arrow && arrow.onGround()) {
            return;
        }

        // Cancel impact on both sides so client doesn't predict sticking/detonation
        event.setCanceled(true);

        if (!(icy.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        long now = serverLevel.getGameTime();
        CompoundTag persistent = projectile.getPersistentData();
        if (persistent.hasUUID(ICY_DEFLECTED_BY_KEY)
                && icy.getUUID().equals(persistent.getUUID(ICY_DEFLECTED_BY_KEY))) {
            long lastTick = persistent.getLong(ICY_DEFLECTED_TICK_KEY);
            if (lastTick > 0L && now - lastTick < 5L) {
                return;
            }
        }

        Vec3 vel = projectile.getDeltaMovement();
        Vec3 reversed;
        if (vel.lengthSqr() > 1.0e-5) {
            reversed = vel.scale(-1.0);
        } else {
            Vec3 away = projectile.position().subtract(icy.position().add(0.0, icy.getBbHeight() * 0.5, 0.0));
            reversed = (away.lengthSqr() > 1.0e-5 ? away.normalize() : new Vec3(0.0, 0.0, 1.0)).scale(0.6);
        }

        projectile.setDeltaMovement(reversed);
        double horizLen = reversed.horizontalDistance();
        if (horizLen > 1.0e-4 || Math.abs(reversed.y) > 1.0e-4) {
            projectile.setYRot((float) (Math.atan2(reversed.x, reversed.z) * (180.0 / Math.PI)));
            projectile.setXRot((float) (Math.atan2(reversed.y, horizLen) * (180.0 / Math.PI)));
            projectile.yRotO = projectile.getYRot();
            projectile.xRotO = projectile.getXRot();
        }

        // Push slightly outside Icy's bounding box along the reversed path so it leaves cleanly
        Vec3 nudge = reversed.normalize().scale(0.25);
        projectile.setPos(projectile.getX() + nudge.x, projectile.getY() + nudge.y, projectile.getZ() + nudge.z);

        // Owner rule: preserve Master if Master fired it; otherwise change Owner to Icy
        Entity originalOwner = projectile.getOwner();
        UUID masterUUID = icy.getOwnerUUID();
        boolean shotByMaster = originalOwner != null
                && masterUUID != null
                && masterUUID.equals(originalOwner.getUUID());
        if (!shotByMaster) {
            projectile.setOwner(icy);
        }

        projectile.hasImpulse = true;
        projectile.hurtMarked = true;
        persistent.putLong(ICY_DEFLECTED_TICK_KEY, now);
        persistent.putUUID(ICY_DEFLECTED_BY_KEY, icy.getUUID());

        serverLevel.playSound(null, projectile.getX(), projectile.getY(), projectile.getZ(),
                SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 0.65F, 1.45F);
        serverLevel.playSound(null, projectile.getX(), projectile.getY(), projectile.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.70F, 1.7F);
        serverLevel.sendParticles(ICY_DEFLECT_SPARK,
                projectile.getX(), projectile.getY(), projectile.getZ(), 8, 0.15, 0.15, 0.15, 0.0);
        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                projectile.getX(), projectile.getY(), projectile.getZ(), 5, 0.12, 0.12, 0.12, 0.04);
    }

    /**
     * Secondary highest-priority guard for Cryo-Soul's one-time Totem of Undying on {@link LivingDeathEvent}
     * (primary interception already runs at the very top of {@link IcyEntity#die(net.minecraft.world.damagesource.DamageSource)}
     * before {@code super.die()} or the 12-bolt exit barrage can execute).
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIcyFatalDamage(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof IcyEntity icy)) {
            return;
        }
        if (icy.tryTriggerCryoSoulTotem(event.getSource())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        IcySavedData data = IcySavedData.get(server);
        IcySavedData.IcyRecord record = data.getRecord(player.getUUID());
        if (record == null) {
            return;
        }

        IcyEntity icy = data.findLoadedIcy(server, record);
        if (icy != null) {
            icy.triggerExitBarrageAndRemoveOnOwnerDeath();
        }
        data.removeRecord(player.getUUID());
        syncSabersInInventory(player, IcySummonState.NONE);
        CuriosBridge.syncTotemStateForPlayer(player, IcyTotemState.UNSUMMONED);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        IcySavedData data = IcySavedData.get(server);
        IcySummonState state = data.resolvePlayerIcyState(server, player.getUUID());
        syncSabersInInventory(player, state);
        CuriosBridge.syncTotemStateForPlayer(player, data.resolvePlayerIcyTotemState(server, player.getUUID()));
    }

    public static void syncSabersInInventory(ServerPlayer player, IcySummonState state) {
        int size = player.getInventory().getContainerSize();
        for (int i = 0; i < size; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof CryoSaberItem) {
                CryoSaberItem.setIcyState(stack, state);
            }
        }
    }
}
