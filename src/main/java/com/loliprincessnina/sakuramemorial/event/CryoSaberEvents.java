package com.loliprincessnina.sakuramemorial.event;

import appeng.api.config.Actionable;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.loliprincessnina.sakuramemorial.item.CryoSaberItem;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class CryoSaberEvents {

    private static final String DEFLECTED_TICK_KEY = "sakuramemorial_cryo_deflected_tick";
    private static final DustParticleOptions DEFLECT_SPARK = new DustParticleOptions(new Vector3f(0.36F, 0.92F, 1.00F), 1.1F);

    public static final ThreadLocal<Boolean> IN_SKILL_DAMAGE = ThreadLocal.withInitial(() -> false);

    private static final Map<UUID, Long> CRYO_BURST_READY_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> IAIJUTSU_READY_TICK = new ConcurrentHashMap<>();

    private static volatile long clientIaijutsuReadyTick = 0L;
    private static volatile long clientBurstReadyTick = 0L;

    private CryoSaberEvents() {
    }

    public static long getCryoBurstRemainingTicks(UUID playerId, long now) {
        Long ready = CRYO_BURST_READY_TICK.get(playerId);
        return ready == null ? 0L : Math.max(0L, ready - now);
    }

    public static void setCryoBurstCooldown(UUID playerId, long readyTick) {
        CRYO_BURST_READY_TICK.put(playerId, readyTick);
    }

    public static long getIaijutsuRemainingTicks(UUID playerId, long now) {
        Long ready = IAIJUTSU_READY_TICK.get(playerId);
        return ready == null ? 0L : Math.max(0L, ready - now);
    }

    public static void setIaijutsuCooldown(UUID playerId, long readyTick) {
        IAIJUTSU_READY_TICK.put(playerId, readyTick);
    }

    public static void syncClientCooldowns(long clientGameTime, int iaijutsuRemainingTicks, int burstRemainingTicks) {
        clientIaijutsuReadyTick = iaijutsuRemainingTicks > 0 ? clientGameTime + iaijutsuRemainingTicks : 0L;
        clientBurstReadyTick = burstRemainingTicks > 0 ? clientGameTime + burstRemainingTicks : 0L;
    }

    public static long getClientIaijutsuRemainingTicks(long clientGameTime) {
        long ready = clientIaijutsuReadyTick;
        return ready <= 0L ? 0L : Math.max(0L, ready - clientGameTime);
    }

    public static long getClientCryoBurstRemainingTicks(long clientGameTime) {
        long ready = clientBurstReadyTick;
        return ready <= 0L ? 0L : Math.max(0L, ready - clientGameTime);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        CRYO_BURST_READY_TICK.clear();
        IAIJUTSU_READY_TICK.clear();
        clientIaijutsuReadyTick = 0L;
        clientBurstReadyTick = 0L;
    }

    private static boolean isHoldingFallImmuneTool(Player player) {
        ItemStack main = player.getMainHandItem();
        ItemStack off = player.getOffhandItem();
        return main.getItem() instanceof CryoSaberItem
                || off.getItem() instanceof CryoSaberItem
                || main.getItem() instanceof CosmiliteOmniToolItem
                || off.getItem() instanceof CosmiliteOmniToolItem;
    }

    /**
     * Grants complete fall damage immunity while holding Cryo-Saber or Cosmilite Omni-Tool in either hand.
     */
    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && isHoldingFallImmuneTool(player)) {
            event.setDistance(0.0F);
            event.setDamageMultiplier(0.0F);
            event.setCanceled(true);
        }
    }

    /**
     * 1. Cancels any incoming {@link DamageTypes#FALL} damage while holding Cryo-Saber or Cosmilite Omni-Tool.
     * 2. When unpowered (AE < 1,000), force melee hits with Cryo-Saber to act strictly like bare hands
     * (max 1.0 base damage, preventing enchantments like Sharpness from bypassing the unpowered penalty).
     */
    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().is(DamageTypes.FALL)
                && event.getEntity() instanceof Player victim
                && isHoldingFallImmuneTool(victim)) {
            event.setCanceled(true);
            return;
        }
        if (IN_SKILL_DAMAGE.get()) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player player) || !event.getSource().isDirect()) {
            return;
        }
        if (player.getAbilities().instabuild) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof CryoSaberItem && !CryoSaberItem.hasPowerForAttack(held)) {
            event.setAmount(Math.min(event.getAmount(), 1.0F));
        }
    }

    /**
     * Consumes 1,000 AE per damaged living entity on melee/sweep hits and applies Powder Snow freezing
     * (consuming 50 mB Glacial Aether per successfully frozen target).
     */
    @SubscribeEvent
    public static void onLivingDamagePost(LivingDamageEvent.Post event) {
        if (IN_SKILL_DAMAGE.get()) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof Player player) || !event.getSource().isDirect()) {
            return;
        }
        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof CryoSaberItem saber)) {
            return;
        }

        boolean creative = player.getAbilities().instabuild;
        if (!creative && !CryoSaberItem.hasPowerForAttack(held)) {
            // Unpowered: bare-hand hit, consumes neither AE nor fluid
            return;
        }

        if (!creative) {
            saber.extractAEPower(held, CryoSaberItem.ATTACK_ENERGY_COST, Actionable.MODULATE);
        }

        LivingEntity target = event.getEntity();
        if (target.isAlive() && target.canFreeze() && (creative || CryoSaberItem.getStoredFluid(held) >= CryoSaberItem.FREEZE_FLUID_COST)) {
            if (!creative) {
                CryoSaberItem.drainFluid(held, CryoSaberItem.FREEZE_FLUID_COST, false);
            }
            CryoSaberItem.applyPowderSnowFreeze(serverLevel, target, 140);
        }
    }

    /**
     * Idle Projectile Deflection (光暈原版待機格擋):
     * While holding Cryo-Saber, not swinging, attack cooldown bar full, Glacial Aether > 0 mB, and AE >= 1,000,
     * automatically reflects incoming hostile projectiles back along their original trajectory.
     * Costs 1,000 AE per deflected projectile and 0 mB Glacial Aether.
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!player.isAlive() || player.isSpectator()) {
            return;
        }

        ItemStack saberStack = findHeldCryoSaber(player);
        if (saberStack.isEmpty() || !(saberStack.getItem() instanceof CryoSaberItem saber)) {
            return;
        }

        // Must be idle (not swinging and attack charge bar fully recovered)
        if (player.swinging || player.getAttackStrengthScale(0.0F) < 1.0F) {
            return;
        }

        // Must hold > 0 mB Glacial Aether (does not consume it on deflect)
        if (!CryoSaberItem.hasFluid(saberStack)) {
            return;
        }

        boolean creative = player.getAbilities().instabuild;
        if (!creative && saber.getAECurrentPower(saberStack) < CryoSaberItem.DEFLECT_ENERGY_COST) {
            return;
        }

        long now = serverLevel.getGameTime();
        AABB guardBox = player.getBoundingBox().inflate(2.25);
        List<Projectile> projectiles = serverLevel.getEntitiesOfClass(Projectile.class, guardBox);
        if (projectiles.isEmpty()) {
            return;
        }

        Vec3 playerCenter = player.position().add(0.0, player.getBbHeight() * 0.55, 0.0);

        for (Projectile proj : projectiles) {
            if (!proj.isAlive() || proj.isRemoved()) {
                continue;
            }
            if (proj instanceof AbstractArrow arrow && arrow.onGround()) {
                continue;
            }
            if (proj.getOwner() == player) {
                continue;
            }
            long lastDeflected = proj.getPersistentData().getLong(DEFLECTED_TICK_KEY);
            if (lastDeflected > 0 && now - lastDeflected < 10) {
                continue;
            }

            Vec3 vel = proj.getDeltaMovement();
            if (vel.lengthSqr() < 1.0e-4) {
                continue;
            }
            Vec3 toPlayer = playerCenter.subtract(proj.position());
            if (vel.dot(toPlayer) <= 0.0) {
                continue;
            }

            if (!creative && saber.getAECurrentPower(saberStack) < CryoSaberItem.DEFLECT_ENERGY_COST) {
                break;
            }

            // Reflect accurately back along the incoming path
            Vec3 reflected = vel.scale(-1.15);
            proj.setDeltaMovement(reflected);
            double horizLen = reflected.horizontalDistance();
            if (horizLen > 1.0e-4) {
                proj.setYRot((float) (Math.atan2(reflected.x, reflected.z) * (180.0 / Math.PI)));
                proj.setXRot((float) (Math.atan2(reflected.y, horizLen) * (180.0 / Math.PI)));
                proj.yRotO = proj.getYRot();
                proj.xRotO = proj.getXRot();
            }
            proj.setOwner(player);
            proj.hasImpulse = true;
            proj.hurtMarked = true;
            proj.getPersistentData().putLong(DEFLECTED_TICK_KEY, now);

            if (!creative) {
                saber.extractAEPower(saberStack, CryoSaberItem.DEFLECT_ENERGY_COST, Actionable.MODULATE);
            }

            serverLevel.playSound(null, proj.getX(), proj.getY(), proj.getZ(),
                    SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.85F, 1.35F);
            serverLevel.playSound(null, proj.getX(), proj.getY(), proj.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75F, 1.6F);
            serverLevel.sendParticles(DEFLECT_SPARK, proj.getX(), proj.getY(), proj.getZ(), 8, 0.15, 0.15, 0.15, 0.0);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, proj.getX(), proj.getY(), proj.getZ(), 5, 0.12, 0.12, 0.12, 0.04);
        }
    }

    private static ItemStack findHeldCryoSaber(Player player) {
        ItemStack main = player.getMainHandItem();
        if (main.getItem() instanceof CryoSaberItem) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (off.getItem() instanceof CryoSaberItem) {
            return off;
        }
        return ItemStack.EMPTY;
    }
}
