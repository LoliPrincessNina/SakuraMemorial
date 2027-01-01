package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem;
import com.sakurarina.sakuramemorial.network.SyncMemorialRiuriCooldownPayload;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles all runtime mechanics of the Memorial Riuri Armor Set:
 * <ul>
 * <li>Cherry blossom particle showers every 60 ticks, scaling with powered worn
 * pieces (1–4)</li>
 * <li>Full-set creative flight via {@link NeoForgeMod#CREATIVE_FLIGHT} (0
 * AE)</li>
 * <li>Full-set immunities: freezing, fire, burning, knockback, suffocation,
 * drowning, fall (0 AE)</li>
 * <li>Full-set AE damage absorption: 16,000 AE/pt direct, 256,000 AE/pt magic
 * &amp; sonic boom</li>
 * <li>Full-set Phantom of the Past fatal damage totem fallback (5s
 * invulnerability, 45s cooldown, half max AE)</li>
 * <li>Strict exclusion of {@link DamageTypeTags#BYPASSES_INVULNERABILITY}
 * (Void, /kill, etc.)</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class MemorialRiuriArmorEvents {

    public static final double DIRECT_DAMAGE_AE_PER_POINT = 16_000.0;
    public static final double MAGIC_SONIC_AE_PER_POINT = 256_000.0;
    public static final double TOTEM_ENERGY_COST = MemorialRiuriArmorItem.MAX_POWER * 0.5;
    public static final int TOTEM_INVULN_TICKS = 100; // 5 seconds
    public static final int TOTEM_COOLDOWN_TICKS = 900; // 45 seconds
    private static final int PARTICLE_INTERVAL_TICKS = 60; // 3 seconds

    private static final int[] CHERRY_PARTICLE_COUNTS = { 0, 3, 6, 10, 16 };

    private static final ResourceLocation FLIGHT_MODIFIER_ID = ResourceLocation
            .fromNamespaceAndPath(SakuraMemorial.MOD_ID, "memorial_riuri_flight");
    private static final AttributeModifier FLIGHT_MODIFIER = new AttributeModifier(FLIGHT_MODIFIER_ID, 1.0,
            AttributeModifier.Operation.ADD_VALUE);

    private static final String NBT_TOTEM_READY_TICK = "sakuramemorial_riuri_totem_ready_tick";

    private static final Map<UUID, Long> TOTEM_READY_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> TOTEM_INVULN_UNTIL_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Float> LAST_SHIELDED_DAMAGE = new ConcurrentHashMap<>();

    private static volatile long clientTotemReadyTick = 0L;

    private MemorialRiuriArmorEvents() {
    }

    // ==================== Client Cooldown Sync ====================

    public static void syncClientTotemCooldown(long clientGameTime, int remainingTicks) {
        clientTotemReadyTick = remainingTicks > 0 ? clientGameTime + remainingTicks : 0L;
    }

    public static long getClientTotemRemainingTicks(long clientGameTime) {
        long ready = clientTotemReadyTick;
        return ready <= 0L ? 0L : Math.max(0L, ready - clientGameTime);
    }

    private static long getServerTime(ServerPlayer player) {
        return player.server.overworld().getGameTime();
    }

    private static long getTotemReadyTick(ServerPlayer player) {
        Long cached = TOTEM_READY_TICK.get(player.getUUID());
        if (cached != null) {
            return cached;
        }
        long stored = player.getPersistentData().getLong(NBT_TOTEM_READY_TICK);
        if (stored > 0L) {
            TOTEM_READY_TICK.put(player.getUUID(), stored);
        }
        return stored;
    }

    private static void setTotemReadyTick(ServerPlayer player, long readyTick) {
        TOTEM_READY_TICK.put(player.getUUID(), readyTick);
        player.getPersistentData().putLong(NBT_TOTEM_READY_TICK, readyTick);
    }

    private static void syncCooldownToPlayer(ServerPlayer player) {
        long now = getServerTime(player);
        long ready = getTotemReadyTick(player);
        int remaining = (int) Math.max(0L, Math.min(Integer.MAX_VALUE, ready - now));
        PacketDistributor.sendToPlayer(player, new SyncMemorialRiuriCooldownPayload(remaining));
    }

    public static boolean isPlayerInTotemInvulnerability(Player player) {
        return isInTotemInvulnerability(player);
    }

    private static boolean isInTotemInvulnerability(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return false;
        }
        Long until = TOTEM_INVULN_UNTIL_TICK.get(serverPlayer.getUUID());
        if (until == null) {
            return false;
        }
        if (getServerTime(serverPlayer) < until) {
            return true;
        }
        TOTEM_INVULN_UNTIL_TICK.remove(serverPlayer.getUUID());
        return false;
    }

    // ==================== Lifecycle & Sync Events ====================

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        TOTEM_READY_TICK.clear();
        TOTEM_INVULN_UNTIL_TICK.clear();
        LAST_SHIELDED_DAMAGE.clear();
        clientTotemReadyTick = 0L;
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null) {
            LAST_SHIELDED_DAMAGE.remove(event.getEntity().getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncCooldownToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncCooldownToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            syncCooldownToPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        long oldReady = event.getOriginal().getPersistentData().getLong(NBT_TOTEM_READY_TICK);
        if (oldReady > 0L) {
            event.getEntity().getPersistentData().putLong(NBT_TOTEM_READY_TICK, oldReady);
        }
    }

    // ==================== Tick: Flight, Passive Protections & Cherry Particles
    // ====================

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        int poweredPieces = MemorialRiuriArmorItem.countPoweredWornPieces(player);
        boolean fullSet = poweredPieces == 4;

        // 1. Creative flight via NeoForgeMod.CREATIVE_FLIGHT attribute (compatible with
        // other flight mods)
        AttributeInstance flightAttr = player.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (flightAttr != null) {
            boolean hasModifier = flightAttr.hasModifier(FLIGHT_MODIFIER_ID);
            if (fullSet && !hasModifier) {
                flightAttr.addTransientModifier(FLIGHT_MODIFIER);
            } else if (!fullSet && hasModifier) {
                flightAttr.removeModifier(FLIGHT_MODIFIER_ID);
            }
        }

        // 2. Full-set passive environmental protections (0 AE cost)
        if (fullSet && player.isAlive()) {
            if (player.isOnFire() || player.getRemainingFireTicks() > 0) {
                player.clearFire();
            }
            if (player.getTicksFrozen() > 0) {
                player.setTicksFrozen(0);
            }
            if (player.getAirSupply() < player.getMaxAirSupply()) {
                player.setAirSupply(player.getMaxAirSupply());
            }
        }

        // 3. Cherry blossom particles every 60 ticks (3 seconds), scaling with powered
        // pieces (1..4)
        if (poweredPieces > 0
                && player.isAlive()
                && !player.isSpectator()
                && serverLevel.getGameTime() % PARTICLE_INTERVAL_TICKS == 0) {
            int count = CHERRY_PARTICLE_COUNTS[Math.min(poweredPieces, 4)];
            // Single lightweight packet with 2-block radius spread around the player
            serverLevel.sendParticles(
                    ParticleTypes.CHERRY_LEAVES,
                    player.getX(),
                    player.getY() + 1.6,
                    player.getZ(),
                    count,
                    1.0,
                    0.5,
                    1.0,
                    0.015);
        }
    }

    // ==================== Knockback & Fall Immunity ====================

    @SubscribeEvent
    public static void onLivingKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof Player player && MemorialRiuriArmorItem.isFullSetActive(player)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && MemorialRiuriArmorItem.isFullSetActive(player)) {
            event.setDistance(0.0F);
            event.setDamageMultiplier(0.0F);
            event.setCanceled(true);
        }
    }

    // ==================== Damage Immunity & AE Absorption ====================

    private static boolean isBypassDamage(DamageSource source) {
        return source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
    }

    private static boolean isFullSetFreeImmune(DamageSource source) {
        return source.is(DamageTypeTags.IS_FREEZING)
                || source.is(DamageTypeTags.IS_FIRE)
                || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypes.FALL)
                || source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypes.DROWN);
    }

    private static boolean isMagicOrSonicDamage(DamageSource source) {
        return source.is(DamageTypeTags.WITCH_RESISTANT_TO)
                || source.is(DamageTypes.MAGIC)
                || source.is(DamageTypes.INDIRECT_MAGIC)
                || source.is(DamageTypes.SONIC_BOOM);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        DamageSource source = event.getSource();
        // Highest priority: never interfere with Bypass damage (Void, /kill, etc.)
        // Exception: allow post-totem invulnerability to also protect against
        // Queen of Hearts' Royal Guillotine Execution.
        if (isBypassDamage(source)) {
            if (source.is(com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity.ROYAL_EXECUTION)
                    && isInTotemInvulnerability(player)) {
                event.setCanceled(true);
            }
            return;
        }
        // Post-totem 5-second invulnerability
        if (isInTotemInvulnerability(player)) {
            event.setCanceled(true);
            return;
        }
        // Full-set zero-AE immunities
        if (MemorialRiuriArmorItem.isFullSetActive(player) && isFullSetFreeImmune(source)) {
            if (source.is(DamageTypeTags.IS_FIRE)) {
                player.clearFire();
            }
            if (source.is(DamageTypeTags.IS_FREEZING)) {
                player.setTicksFrozen(0);
            }
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onLivingIncomingDamageShield(LivingIncomingDamageEvent event) {
        if (event.isCanceled()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)
                || player.level().isClientSide
                || !(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        DamageSource source = event.getSource();
        // Highest priority: never interfere with Bypass damage (Void, /kill, etc.)
        if (isBypassDamage(source)) {
            return;
        }
        // Do not attempt to AE-shield Queen of Hearts' Float.MAX_VALUE Guillotine
        // Execution,
        // otherwise it drains all armor AE and blocks Phantom of the Past totem
        // activation!
        if (source.is(com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity.ROYAL_EXECUTION)) {
            return;
        }
        if (!MemorialRiuriArmorItem.isFullSetActive(player)) {
            return;
        }

        float damage = event.getAmount();
        if (damage <= 0.0F) {
            return;
        }

        // Mirror vanilla invulnerability-frame rule to avoid draining AE every tick on
        // continuous damage sources
        boolean respectsCooldown = !source.is(DamageTypeTags.BYPASSES_COOLDOWN);
        float effectiveDamage = damage;
        if (respectsCooldown) {
            if (player.invulnerableTime > 10) {
                float prevHurt = LAST_SHIELDED_DAMAGE.getOrDefault(player.getUUID(), 0.0F);
                if (damage <= prevHurt) {
                    event.setCanceled(true);
                    return;
                }
                effectiveDamage = damage - prevHurt;
            } else {
                LAST_SHIELDED_DAMAGE.remove(player.getUUID());
            }
        }

        boolean isMagic = isMagicOrSonicDamage(source);
        double costPerPoint = isMagic
                ? com.sakurarina.sakuramemorial.config.SakuraServerConfig.getMemorialRiuriMagicDamageAePerPoint()
                : com.sakurarina.sakuramemorial.config.SakuraServerConfig.getMemorialRiuriDirectDamageAePerPoint();
        double extracted;
        float overflowDamage;
        if (costPerPoint <= 0.0) {
            extracted = 0.0;
            overflowDamage = 0.0F;
        } else {
            double requiredAe = effectiveDamage * costPerPoint;
            extracted = MemorialRiuriArmorItem.extractDistributedPower(player, requiredAe);
            if (extracted <= 0.0) {
                return;
            }
            double absorbed = extracted / costPerPoint;
            overflowDamage = (float) Math.max(0.0, effectiveDamage - absorbed);
            if (overflowDamage < 1.0e-4F) {
                overflowDamage = 0.0F;
            }
        }

        if (overflowDamage <= 0.0F) {
            // Full absorption: cancel event to eliminate camera shake, red flash, and
            // vanilla hurt sound
            event.setCanceled(true);
            if (respectsCooldown) {
                player.invulnerableTime = 20;
                LAST_SHIELDED_DAMAGE.put(player.getUUID(), damage);
            }

            // ActionBar notification with absorbed damage & AE cost (silenced intentionally
            // during active Queen combat)
            boolean suppressHudInQueenTrial = com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData
                    .isPlayerInActiveQueenCombat(serverLevel, player.getUUID(), player.blockPosition());
            if (!suppressHudInQueenTrial) {
                NumberFormat intFmt = NumberFormat.getIntegerInstance(Locale.ROOT);
                String dmgStr = String.format(Locale.ROOT, "%.1f", effectiveDamage);
                String aeStr = intFmt.format(Math.round(extracted));
                player.displayClientMessage(
                        Component.translatable(
                                "message.sakuramemorial.memorial_riuri_armor.shield_absorbed",
                                dmgStr, aeStr).withStyle(isMagic ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA),
                        true);
            }

            // Instant cherry blossom + frost crystal particle feedback
            serverLevel.sendParticles(
                    ParticleTypes.CHERRY_LEAVES,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    8, 0.45, 0.55, 0.45, 0.04);
            serverLevel.sendParticles(
                    ParticleTypes.SNOWFLAKE,
                    player.getX(), player.getY() + 1.0, player.getZ(),
                    6, 0.40, 0.50, 0.40, 0.03);

            // Custom Riuri shield sound (also silenced during active Queen of Hearts
            // combat)
            if (!suppressHudInQueenTrial) {
                playRiuriShieldSound(serverLevel, player, isMagic);
            }
        } else {
            // Partial absorption: let remaining overflow damage proceed with normal vanilla
            // hit feedback
            event.setAmount(overflowDamage);
        }
    }

    public static void playRiuriShieldSound(ServerLevel level, Player player, boolean isMagicDamage) {
        RandomSource rand = level.getRandom();
        double x = player.getX();
        double y = player.getY() + 1.0;
        double z = player.getZ();

        level.playSound(null, x, y, z,
                com.sakurarina.sakuramemorial.sound.ModSounds.ARMOR_SHIELD_ABSORB.get(),
                SoundSource.PLAYERS,
                isMagicDamage ? 0.85F : 0.72F,
                (isMagicDamage ? 0.90F : 1.02F) + rand.nextFloat() * 0.12F);
    }

    // ==================== Phantom of the Past: Fatal Damage Totem Fallback
    // ====================

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        // Highest priority: NEVER trigger on Bypass damage (Void, /kill, etc.)
        // Exception: Queen of Hearts' Royal Guillotine Execution is explicitly allowed
        // to be caught by Phantom of the Past.
        DamageSource source = event.getSource();
        if (isBypassDamage(source)
                && !source.is(com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity.ROYAL_EXECUTION)) {
            return;
        }
        if (!MemorialRiuriArmorItem.isFullSetActive(player)) {
            return;
        }

        long now = getServerTime(player);
        if (now < getTotemReadyTick(player)) {
            return;
        }

        // Cancel death and trigger Totem of Undying fallback
        event.setCanceled(true);

        // Deduct half of a single piece's max power across all 4 pieces (if
        // insufficient, drain all & still trigger)
        MemorialRiuriArmorItem.extractDistributedPower(player, TOTEM_ENERGY_COST);

        // Restore base health & clear negative effects
        player.setHealth(1.0F);
        List<Holder<MobEffect>> harmful = new ArrayList<>();
        for (MobEffectInstance inst : player.getActiveEffects()) {
            if (!inst.getEffect().value().isBeneficial()) {
                harmful.add(inst.getEffect());
            }
        }
        for (Holder<MobEffect> effect : harmful) {
            player.removeEffect(effect);
        }
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));

        // Play Totem animation/particles + custom Memorial Totem sound
        player.level().broadcastEntityEvent(player, EntityEvent.TALISMAN_ACTIVATE);
        if (player.level() instanceof ServerLevel sl) {
            sl.playSound(null, player.getX(), player.getY() + 1.0, player.getZ(),
                    com.sakurarina.sakuramemorial.sound.ModSounds.MEMORIAL_TOTEM_TRIGGER.get(),
                    SoundSource.PLAYERS, 1.05F, 1.0F);
        }

        // Grant 5 seconds (100 ticks) of invulnerability
        player.invulnerableTime = Math.max(player.invulnerableTime, TOTEM_INVULN_TICKS);
        TOTEM_INVULN_UNTIL_TICK.put(player.getUUID(), now + TOTEM_INVULN_TICKS);

        // Enter configured cooldown and sync to client (0 = no cooldown)
        int totemCooldown = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getMemorialRiuriTotemCooldownTicks();
        setTotemReadyTick(player, totemCooldown > 0 ? now + totemCooldown : 0L);
        PacketDistributor.sendToPlayer(player, new SyncMemorialRiuriCooldownPayload(totemCooldown));
    }
}
