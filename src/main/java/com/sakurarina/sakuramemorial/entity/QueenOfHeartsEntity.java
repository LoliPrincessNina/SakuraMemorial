package com.sakurarina.sakuramemorial.entity;

import appeng.api.config.Actionable;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.event.CosmiliteOmniToolExtraEvents;
import com.sakurarina.sakuramemorial.event.CryoSaberEvents;
import com.sakurarina.sakuramemorial.event.QueenCastleDomainEvents;
import com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The Queen of Hearts ({@code sakuramemorial:queen_of_hearts}) — Royal Endgame Boss of Alice in Wonderland.
 * <ul>
 *   <li>True Max HP: {@code 2,500.0F} stored in {@link #DATA_ROYAL_HP} (bypassing vanilla 1,024 attribute cap).</li>
 *   <li>Strict anti-cheat: rejects Creative/Spectator, {@code /damage}, FakePlayers, outside attackers,
 *       external mods, lightning, and direct {@code setHealth()}. {@code /kill} clears entity with ZERO drops/XP.</li>
 *   <li>Allowed {@code minecraft}/{@code ae2} hits ignore enchants &amp; Apotheosis and cap at {@code 20.0F}.</li>
 *   <li>{@code sakuramemorial} weapons keep full mechanics with enchants capped at Lv.10 &amp; Apotheosis stripped.</li>
 *   <li>High-frequency AE-draining attacks, anti-fly 3D Chessboard Judgment, anti-phase purge,
 *       and anti-camp Royal Guillotine Execution ({@code sakuramemorial:royal_execution}).</li>
 * </ul>
 */
public class QueenOfHeartsEntity extends Monster {

    public static final float ROYAL_MAX_HP = 2500.0F;
    private static final float VANILLA_MAX_HP_CAP = 1024.0F;

    public static final ResourceKey<DamageType> ROYAL_EXECUTION = ResourceKey.create(
            Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "royal_execution"));

    private static final EntityDataAccessor<Float> DATA_ROYAL_HP =
            SynchedEntityData.defineId(QueenOfHeartsEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_PHASE =
            SynchedEntityData.defineId(QueenOfHeartsEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_SHIELD_ACTIVE =
            SynchedEntityData.defineId(QueenOfHeartsEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_CASTING_STATE =
            SynchedEntityData.defineId(QueenOfHeartsEntity.class, EntityDataSerializers.INT);

    private static final DustParticleOptions CRIMSON_PARTICLE =
            new DustParticleOptions(new Vector3f(0.95F, 0.12F, 0.30F), 1.35F);
    private static final DustParticleOptions GOLD_PARTICLE =
            new DustParticleOptions(new Vector3f(0.96F, 0.80F, 0.28F), 1.2F);

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("bossbar.sakuramemorial.queen_of_hearts"),
            BossEvent.BossBarColor.RED,
            BossEvent.BossBarOverlay.PROGRESS
    );

    @Nullable
    private UUID castleId;
    private boolean inLegitDamage = false;
    private boolean cheatedKill = false;
    private boolean p3CaptainsSpawned = false;

    private int skillCooldown = 45;
    private int cardFlurryRemaining = 0;
    private int cardFlurryInterval = 0;
    private int castVisualTimer = 0;

    // Anti-camp stationary tracking per combatant
    private static final class CampTracker {
        Vec3 lastPos;
        int stationaryTicks;
        int inSolidTicks;
        boolean warned;

        CampTracker(Vec3 pos) {
            this.lastPos = pos;
        }
    }

    // Active telegraphing / erupting 3D Chessboard Judgment pillars
    private static final class ChessPillar {
        final double x;
        final double z;
        final int minY;
        final int maxY;
        int timer; // 0..24 telegraph, 25..49 erupting (5 rapid pulses every 5 ticks)

        ChessPillar(double x, double z, int minY, int maxY) {
            this.x = x;
            this.z = z;
            this.minY = minY;
            this.maxY = maxY;
        }
    }

    private final Map<UUID, CampTracker> campTrackers = new HashMap<>();
    private final List<ChessPillar> activePillars = new ArrayList<>();

    public QueenOfHeartsEntity(EntityType<? extends QueenOfHeartsEntity> type, Level level) {
        super(type, level);
        this.xpReward = 0; // We award 500 XP explicitly only on legitimate kills
        this.setPersistenceRequired();
        this.bossEvent.setDarkenScreen(false);
        this.bossEvent.setPlayBossMusic(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, VANILLA_MAX_HP_CAP)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 96.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ROYAL_HP, ROYAL_MAX_HP);
        builder.define(DATA_PHASE, 1);
        builder.define(DATA_SHIELD_ACTIVE, false);
        builder.define(DATA_CASTING_STATE, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.05D, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0F));
    }

    public void bindToCastle(@Nullable UUID castleId) {
        this.castleId = castleId;
    }

    @Nullable
    public UUID getCastleId() {
        return this.castleId;
    }

    public int getPhase() {
        return this.entityData != null ? this.entityData.get(DATA_PHASE) : 1;
    }

    public boolean isShieldActive() {
        return this.entityData != null && this.entityData.get(DATA_SHIELD_ACTIVE);
    }

    public int getCastingState() {
        return this.entityData != null ? this.entityData.get(DATA_CASTING_STATE) : 0;
    }

    private void setCastingState(int state, int durationTicks) {
        this.entityData.set(DATA_CASTING_STATE, state);
        this.castVisualTimer = durationTicks;
    }

    // ==================== True 2,500 HP + Anti-Cheat setHealth ====================

    public float getRoyalMaxHealth() {
        return ROYAL_MAX_HP;
    }

    public float getRoyalHealth() {
        if (this.entityData == null) {
            return ROYAL_MAX_HP;
        }
        return this.entityData.get(DATA_ROYAL_HP);
    }

    private void setRoyalHealth(float royalValue) {
        if (this.entityData == null) {
            return;
        }
        float clamped = Mth.clamp(royalValue, 0.0F, ROYAL_MAX_HP);
        this.entityData.set(DATA_ROYAL_HP, clamped);
        float vanillaScaled = clamped <= 0.0F ? 0.0F : Math.max(1.0F, (clamped / ROYAL_MAX_HP) * VANILLA_MAX_HP_CAP);
        this.inLegitDamage = true;
        try {
            super.setHealth(vanillaScaled);
        } finally {
            this.inLegitDamage = false;
        }
        if (this.bossEvent != null) {
            this.bossEvent.setProgress(clamped / ROYAL_MAX_HP);
        }
    }

    @Override
    public void setHealth(float value) {
        if (this.entityData == null || this.inLegitDamage) {
            super.setHealth(value);
        }
        // Anti-cheat: ignore external direct setHealth() calls outside legitimate damage or NBT load
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl) || !this.isAlive()) {
            return false;
        }

        // 1. Allow /kill command to clear entity, but mark as CHEATED (0 drops, 0 XP, no CLEARED)
        if (source.is(DamageTypes.GENERIC_KILL)
                && source.getEntity() == null
                && !Boolean.TRUE.equals(CryoSaberEvents.IN_SKILL_DAMAGE.get())) {
            this.cheatedKill = true;
            this.setRoyalHealth(0.0F);
            this.die(source);
            return true;
        }

        // 2. Reject /damage command
        if (isFromDamageCommand()) {
            return false;
        }

        // 3. Reject void / fall / lightning / environmental cheese
        if (source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            teleportToArenaCenter(sl);
            return false;
        }
        if (source.is(DamageTypes.LIGHTNING_BOLT)
                || source.getDirectEntity() instanceof LightningBolt
                || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypeTags.IS_FIRE)
                || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypes.CRAMMING)
                || source.is(DamageTypes.CACTUS)
                || source.is(DamageTypes.SWEET_BERRY_BUSH)
                || source.is(DamageTypes.STARVE)) {
            return false;
        }

        // 4. Resolve real survival ServerPlayer attacker (supports IcyEntity owned by player)
        Entity direct = source.getDirectEntity();
        Entity attacker = source.getEntity();
        ServerPlayer player = resolveRealPlayer(sl, attacker);
        boolean isIcyAttack = (attacker instanceof IcyEntity) || (direct instanceof IcyBoltEntity);
        if (player == null) {
            return false;
        }
        if (player.isCreative() || player.isSpectator()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.boss_no_creative")
                            .withStyle(ChatFormatting.RED),
                    true);
            return false;
        }

        // 5. Reject attackers outside the Castle combat box
        WonderlandCastleSavedData.CastleRecord castle = getCastle(sl);
        if (castle != null && !castle.castleBox.isInside(player.blockPosition())) {
            return false;
        }

        // 6. Namespace whitelist on direct projectile & held weapon
        boolean sakuraSource = isIcyAttack;
        if (direct != null && direct != player) {
            String directNs = BuiltInRegistries.ENTITY_TYPE.getKey(direct.getType()).getNamespace();
            if (!QueenCastleDomainEvents.isAllowedNamespace(directNs)) {
                return false;
            }
            if (directNs.equals(SakuraMemorial.MOD_ID)) {
                sakuraSource = true;
            }
        }

        ItemStack weapon = resolveWeaponStack(player, direct);
        if (!weapon.isEmpty()) {
            String weaponNs = BuiltInRegistries.ITEM.getKey(weapon.getItem()).getNamespace();
            if (!QueenCastleDomainEvents.isAllowedNamespace(weaponNs)) {
                return false;
            }
            if (weaponNs.equals(SakuraMemorial.MOD_ID)) {
                sakuraSource = true;
            }
        }

        // 7. Compute clean allowed damage
        float finalDmg;
        if (!sakuraSource) {
            // minecraft / ae2 / bare hands: ignore ALL weapon enchantments & Apotheosis affixes, hard-cap 20.0F
            finalDmg = Math.min(20.0F, computeCleanVanillaDamage(player, weapon, direct));
        } else {
            // sakuramemorial weapon: full mechanics, enchantments > Lv.10 clamped to Lv.10, Apotheosis stripped
            finalDmg = Math.max(0.0F, amount);
            if (direct == null || direct == player) {
                finalDmg = clampMeleeExcessAboveLv10(finalDmg, weapon);
                finalDmg = stripApotheosisMeleeBonus(player, finalDmg);
            }
            // Guard against external Apotheosis % HP spikes
            if (!Boolean.TRUE.equals(CryoSaberEvents.IN_SKILL_DAMAGE.get()) && finalDmg > 260.0F) {
                finalDmg = 260.0F;
            }
        }

        if (finalDmg <= 0.0F) {
            return false;
        }

        // 8. Phase 3 4-Captain Shield: 75% damage reduction while any Royal Suit Captain lives
        if (isShieldActive()) {
            finalDmg *= 0.25F;
        }

        // 9. Apply legitimate HP reduction
        float prevHp = getRoyalHealth();
        float nextHp = Math.max(0.0F, prevHp - finalDmg);
        this.setRoyalHealth(nextHp);

        this.lastHurtByPlayerTime = 100;
        this.setLastHurtByMob(player);
        if (this.getTarget() == null) {
            this.setTarget(player);
        }
        this.hurtTime = 6;
        this.hurtDuration = 6;
        sl.broadcastEntityEvent(this, (byte) 2);
        sl.playSound(null, this.blockPosition(), getHurtSound(source), SoundSource.HOSTILE, 0.9F,
                0.92F + this.random.nextFloat() * 0.16F);

        updatePhase(sl, nextHp);

        if (nextHp <= 0.0F) {
            this.die(source);
        }
        return true;
    }

    private static boolean isFromDamageCommand() {
        return StackWalker.getInstance().walk(frames ->
                frames.anyMatch(f -> f.getClassName().equals("net.minecraft.server.commands.DamageCommand")));
    }

    @Nullable
    private static ServerPlayer resolveRealPlayer(ServerLevel sl, @Nullable Entity attacker) {
        if (attacker instanceof IcyEntity icy && icy.getOwnerUUID() != null) {
            ServerPlayer owner = sl.getServer().getPlayerList().getPlayer(icy.getOwnerUUID());
            return isGenuineServerPlayer(owner) ? owner : null;
        }
        if (attacker instanceof ServerPlayer sp) {
            return isGenuineServerPlayer(sp) ? sp : null;
        }
        return null;
    }

    private static boolean isGenuineServerPlayer(@Nullable ServerPlayer sp) {
        return sp != null
                && !sp.isFakePlayer()
                && sp.connection != null
                && sp.server.getPlayerList().getPlayers().contains(sp);
    }

    private static ItemStack resolveWeaponStack(ServerPlayer player, @Nullable Entity direct) {
        if (direct instanceof Projectile) {
            ItemStack main = player.getMainHandItem();
            if (!main.isEmpty()) {
                return main;
            }
            return player.getOffhandItem();
        }
        return player.getMainHandItem();
    }

    private static float computeCleanVanillaDamage(ServerPlayer player, ItemStack weapon, @Nullable Entity direct) {
        if (direct instanceof AbstractArrow) {
            return 6.0F;
        }
        if (direct instanceof Projectile) {
            return 4.0F;
        }
        double base = 1.0D;
        ItemAttributeModifiers mods = weapon.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (mods != null) {
            for (var entry : mods.modifiers()) {
                if (entry.attribute().value() == Attributes.ATTACK_DAMAGE.value()
                        && entry.slot().test(EquipmentSlot.MAINHAND)) {
                    String ns = entry.modifier().id().getNamespace();
                    if (ns.equals("minecraft") || ns.equals("ae2")) {
                        base += entry.modifier().amount();
                    }
                }
            }
        }
        // Account for vanilla critical jump hit lightly without Apotheosis/enchantments
        boolean crit = player.fallDistance > 0.0F && !player.onGround() && !player.isInWater();
        if (crit) {
            base *= 1.5D;
        }
        return (float) Math.max(1.0D, base);
    }

    private float clampMeleeExcessAboveLv10(float incoming, ItemStack weapon) {
        ItemEnchantments ench = weapon.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (ench.isEmpty()) {
            return incoming;
        }
        var enchReg = this.level().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        var sharpOpt = enchReg.getHolder(Enchantments.SHARPNESS);
        float excess = 0.0F;
        if (sharpOpt.isPresent()) {
            int lvl = ench.getLevel(sharpOpt.get());
            if (lvl > 10) {
                excess += (lvl - 10) * 0.5F;
            }
        }
        return Math.max(1.0F, incoming - excess);
    }

    private static float stripApotheosisMeleeBonus(ServerPlayer player, float incoming) {
        var inst = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (inst == null) {
            return incoming;
        }
        double apothAdd = 0.0D;
        double apothMult = 1.0D;
        for (var mod : inst.getModifiers()) {
            if (mod.id().getNamespace().contains("apoth") && mod.amount() > 0.0D) {
                switch (mod.operation()) {
                    case ADD_VALUE -> apothAdd += mod.amount();
                    case ADD_MULTIPLIED_BASE, ADD_MULTIPLIED_TOTAL -> apothMult += mod.amount();
                }
            }
        }
        if (apothAdd <= 0.0D && apothMult <= 1.0D) {
            return incoming;
        }
        return (float) Math.max(1.0D, (incoming / Math.max(1.0D, apothMult)) - apothAdd);
    }

    private void updatePhase(ServerLevel sl, float hp) {
        float ratio = hp / ROYAL_MAX_HP;
        int nextPhase = ratio > 0.65F ? 1 : (ratio > 0.30F ? 2 : 3);
        int curPhase = getPhase();
        if (nextPhase != curPhase) {
            this.entityData.set(DATA_PHASE, nextPhase);
            sl.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 0.9F,
                    nextPhase == 3 ? 1.25F : 1.0F);
            sl.sendParticles(CRIMSON_PARTICLE, this.getX(), this.getY() + 1.2, this.getZ(),
                    36, 1.8, 1.2, 1.8, 0.05);
            if (nextPhase == 3 && !this.p3CaptainsSpawned) {
                this.p3CaptainsSpawned = true;
                spawnFourRoyalCaptains(sl);
                this.entityData.set(DATA_SHIELD_ACTIVE, true);
                broadcastToCombatants(sl, Component.translatable("message.sakuramemorial.wonderland.queen_p3_shield")
                        .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            }
        }
    }

    // ==================== Combat AI, Skills & Anti-Cheat Tick ====================

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl) || !this.isAlive()) {
            return;
        }

        if (this.castVisualTimer > 0) {
            this.castVisualTimer--;
            if (this.castVisualTimer == 0) {
                this.entityData.set(DATA_CASTING_STATE, 0);
            }
        }

        WonderlandCastleSavedData.CastleRecord castle = getCastle(sl);

        // Always keep Queen inside her arena combat bounds
        if (castle != null && !castle.arenaBox.isInside(this.blockPosition())) {
            double cx = Mth.clamp(this.getX(), castle.arenaBox.minX() + 1.5, castle.arenaBox.maxX() - 0.5);
            double cy = Mth.clamp(this.getY(), castle.arenaBox.minY() + 0.5, castle.arenaBox.maxY() - 2.5);
            double cz = Mth.clamp(this.getZ(), castle.arenaBox.minZ() + 1.5, castle.arenaBox.maxZ() - 0.5);
            this.teleportTo(cx, cy, cz);
            this.setDeltaMovement(Vec3.ZERO);
        }

        // Sync BossBar audience
        updateBossBarPlayers(sl, castle);
        this.bossEvent.setProgress(this.getRoyalHealth() / ROYAL_MAX_HP);

        // Update Phase 3 Captain Shield
        if (this.p3CaptainsSpawned && this.tickCount % 10 == 0) {
            boolean hasCaptain = hasLivingCaptains(sl);
            if (isShieldActive() && !hasCaptain) {
                this.entityData.set(DATA_SHIELD_ACTIVE, false);
                sl.playSound(null, this.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 0.9F, 0.85F);
                broadcastToCombatants(sl, Component.translatable("message.sakuramemorial.wonderland.queen_shield_broken")
                        .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
            }
        }

        // Find active survival targets
        List<ServerPlayer> targets = findActiveTargets(sl, castle);
        if (targets.isEmpty()) {
            this.campTrackers.clear();
            return;
        }
        if (this.getTarget() == null || !this.getTarget().isAlive()
                || !(this.getTarget() instanceof ServerPlayer sp && targets.contains(sp))) {
            this.setTarget(targets.get(0));
        }

        // Anti-camp Guillotine & Anti-Phase Purge
        tickAntiCampAndAntiPhase(sl, castle, targets);

        // Ongoing Card Flurry volley
        if (this.cardFlurryRemaining > 0) {
            if (--this.cardFlurryInterval <= 0) {
                fireHomingCard(sl, targets.get(this.random.nextInt(targets.size())));
                this.cardFlurryRemaining--;
                this.cardFlurryInterval = getPhase() == 3 ? 4 : 6;
            }
        }

        // Active 3D Chessboard Judgment pillars
        tickChessPillars(sl, targets);

        // Primary skill rotation
        if (--this.skillCooldown <= 0) {
            int phase = getPhase();
            int roll = this.random.nextInt(100);
            if (roll < 42) {
                // Card Flurry (wall-passing homing razor cards)
                this.cardFlurryRemaining = phase == 3 ? 9 : (phase == 2 ? 7 : 5);
                this.cardFlurryInterval = 1;
                setCastingState(1, 30);
                sl.playSound(null, this.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.HOSTILE, 1.3F, 1.2F);
                this.skillCooldown = phase == 3 ? 65 : (phase == 2 ? 85 : 105);
            } else if (roll < 82) {
                // Full-Height 3D Chessboard Judgment (hits grounded AND flying players + pull-down)
                castChessboardJudgment(sl, castle, targets);
                setCastingState(2, 40);
                this.skillCooldown = phase == 3 ? 75 : (phase == 2 ? 95 : 115);
            } else {
                // Reinforce with 2 Card Soldier minions if fewer than 6 alive
                int aliveMinions = sl.getEntitiesOfClass(CardSoldierEntity.class,
                        this.getBoundingBox().inflate(96.0D), CardSoldierEntity::isSummonedMinion).size();
                if (aliveMinions < 6) {
                    for (int i = 0; i < 2; i++) {
                        double ang = this.random.nextDouble() * Math.PI * 2.0;
                        double sx = this.getX() + Math.cos(ang) * 3.0;
                        double sz = this.getZ() + Math.sin(ang) * 3.0;
                        CardSoldierEntity cs = ModEntities.CARD_SOLDIER.get().create(sl);
                        if (cs != null) {
                            cs.setSuit(this.random.nextInt(4));
                            cs.markAsSummonedMinion(null);
                            cs.moveTo(sx, this.getY(), sz, this.getYRot(), 0.0F);
                            cs.setTarget(targets.get(0));
                            sl.addFreshEntity(cs);
                        }
                    }
                    sl.playSound(null, this.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.HOSTILE, 1.0F, 1.0F);
                }
                this.skillCooldown = 55;
            }
        }
    }

    private void tickAntiCampAndAntiPhase(
            ServerLevel sl,
            @Nullable WonderlandCastleSavedData.CastleRecord castle,
            List<ServerPlayer> targets
    ) {
        Iterator<UUID> it = this.campTrackers.keySet().iterator();
        while (it.hasNext()) {
            UUID id = it.next();
            if (targets.stream().noneMatch(p -> p.getUUID().equals(id))) {
                it.remove();
            }
        }

        for (ServerPlayer sp : targets) {
            CampTracker ct = this.campTrackers.computeIfAbsent(sp.getUUID(), u -> new CampTracker(sp.position()));

            // 1. Anti-Phase Purge
            boolean inSolid = !sl.getBlockState(sp.blockPosition()).getCollisionShape(sl, sp.blockPosition()).isEmpty()
                    && !sl.getBlockState(sp.blockPosition().above()).getCollisionShape(sl, sp.blockPosition().above()).isEmpty();
            if (sp.noPhysics || inSolid) {
                ct.inSolidTicks++;
            } else {
                ct.inSolidTicks = 0;
            }
            if (sp.noPhysics || ct.inSolidTicks > 15) {
                ct.inSolidTicks = 0;
                CosmiliteOmniToolExtraEvents.suppressPhase(sp, sl.getGameTime() + 60L);
                BlockPos center = castle != null ? castle.getArenaCenterPos() : this.blockPosition();
                sp.teleportTo(center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5);
                sp.setDeltaMovement(Vec3.ZERO);
                sp.hurtMarked = true;
                dealHighFreqRoyalDamage(sl, sp, this, 6.0F, 0.025D);
                setCastingState(4, 20);
                sp.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.queen_anti_phase")
                                .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
                        true);
            }

            // 2. Anti-Camp Royal Guillotine Execution (50t warn, 90t execute)
            double horizMove = Math.hypot(sp.getX() - ct.lastPos.x, sp.getZ() - ct.lastPos.z);
            if (horizMove < 0.45D) {
                ct.stationaryTicks++;
            } else {
                ct.stationaryTicks = 0;
                ct.warned = false;
                ct.lastPos = sp.position();
            }
            if (ct.stationaryTicks >= 50 && !ct.warned) {
                ct.warned = true;
                setCastingState(3, 35);
                sl.playSound(null, sp.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 1.1F, 0.65F);
                sp.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.guillotine_warn")
                                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
                        true);
            }
            if (ct.stationaryTicks >= 50 && ct.stationaryTicks < 90 && (ct.stationaryTicks % 5 == 0)) {
                double r = 1.15;
                for (int i = 0; i < 10; i++) {
                    double ang = (Math.PI * 2.0 * i) / 10.0;
                    sl.sendParticles(CRIMSON_PARTICLE,
                            sp.getX() + Math.cos(ang) * r, sp.getY() + 0.25, sp.getZ() + Math.sin(ang) * r,
                            1, 0.0, 0.0, 0.0, 0.0);
                }
            }
            if (ct.stationaryTicks >= 90) {
                ct.stationaryTicks = 0;
                ct.warned = false;
                executeRoyalGuillotine(sl, sp);
            }
        }
    }

    private void executeRoyalGuillotine(ServerLevel sl, ServerPlayer target) {
        sl.playSound(null, target.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.3F, 0.55F);
        sl.playSound(null, target.blockPosition(), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1.0F, 0.8F);
        for (int dy = 0; dy <= 12; dy++) {
            sl.sendParticles(CRIMSON_PARTICLE, target.getX(), target.getY() + dy, target.getZ(),
                    4, 0.35, 0.1, 0.35, 0.02);
        }
        sl.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 1.0, target.getZ(), 1, 0, 0, 0, 0);
        target.sendSystemMessage(
                Component.translatable("message.sakuramemorial.wonderland.guillotine_execute")
                        .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
        DamageSource execSource = new DamageSource(
                sl.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ROYAL_EXECUTION),
                this);
        target.invulnerableTime = 0;
        target.hurt(execSource, Float.MAX_VALUE);
        if (!target.isAlive()) {
            this.bossEvent.removePlayer(target);
        }
    }

    private void fireHomingCard(ServerLevel sl, ServerPlayer target) {
        int suit = this.random.nextInt(4);
        QueenCardProjectileEntity card = new QueenCardProjectileEntity(sl, this, suit);
        card.setPos(this.getX(), this.getEyeY() - 0.15, this.getZ());
        card.setTarget(target);
        float dmg = getPhase() == 3 ? 6.5F : 5.0F;
        card.configure(dmg, 0.015D);
        Vec3 to = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(card.position());
        double spreadX = (this.random.nextDouble() - 0.5) * 0.35;
        double spreadY = (this.random.nextDouble() - 0.5) * 0.25;
        double spreadZ = (this.random.nextDouble() - 0.5) * 0.35;
        card.launch(to.normalize().add(spreadX, spreadY, spreadZ), 0.72D);
        sl.addFreshEntity(card);
        sl.playSound(null, this.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 0.65F, 1.35F);
    }

    private void castChessboardJudgment(
            ServerLevel sl,
            @Nullable WonderlandCastleSavedData.CastleRecord castle,
            List<ServerPlayer> targets
    ) {
        int minY = castle != null ? castle.arenaBox.minY() : this.blockPosition().getY() - 2;
        int maxY = castle != null ? castle.arenaBox.maxY() : this.blockPosition().getY() + 18;
        int count = getPhase() == 3 ? 6 : 4;
        for (int i = 0; i < count; i++) {
            ServerPlayer t = targets.get(i % targets.size());
            double ox = (i < targets.size()) ? 0.0 : (this.random.nextDouble() - 0.5) * 9.0;
            double oz = (i < targets.size()) ? 0.0 : (this.random.nextDouble() - 0.5) * 9.0;
            this.activePillars.add(new ChessPillar(t.getX() + ox, t.getZ() + oz, minY, maxY));
        }
        sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1.3F, 0.6F);
    }

    private void tickChessPillars(ServerLevel sl, List<ServerPlayer> targets) {
        Iterator<ChessPillar> it = this.activePillars.iterator();
        while (it.hasNext()) {
            ChessPillar p = it.next();
            p.timer++;
            if (p.timer <= 24) {
                if (p.timer % 4 == 0) {
                    for (int i = 0; i < 12; i++) {
                        double ang = (Math.PI * 2.0 * i) / 12.0;
                        sl.sendParticles(GOLD_PARTICLE,
                                p.x + Math.cos(ang) * 1.8, p.minY + 1.1, p.z + Math.sin(ang) * 1.8,
                                1, 0.0, 0.0, 0.0, 0.0);
                    }
                }
            } else if (p.timer <= 49) {
                boolean pulseTick = ((p.timer - 25) % 5 == 0);
                if (pulseTick) {
                    for (int y = p.minY; y <= p.maxY; y += 2) {
                        sl.sendParticles(CRIMSON_PARTICLE, p.x, y, p.z, 3, 0.9, 0.3, 0.9, 0.02);
                    }
                    sl.playSound(null, BlockPos.containing(p.x, p.minY + 2, p.z),
                            SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 0.45F, 1.5F);
                    for (ServerPlayer sp : targets) {
                        double dHoriz = Math.hypot(sp.getX() - p.x, sp.getZ() - p.z);
                        if (dHoriz <= 2.15D && sp.getY() >= p.minY - 1 && sp.getY() <= p.maxY + 2) {
                            // High-frequency multi-hit pulse + aerial pull-down
                            dealHighFreqRoyalDamage(sl, sp, this, 4.5F, 0.018D);
                            if (sp.getY() > p.minY + 4.0) {
                                Vec3 v = sp.getDeltaMovement();
                                sp.setDeltaMovement(v.x, -1.35D, v.z);
                                sp.hurtMarked = true;
                            }
                        }
                    }
                }
            } else {
                it.remove();
            }
        }
    }

    private void spawnFourRoyalCaptains(ServerLevel sl) {
        int[][] offsets = {{4, 0}, {-4, 0}, {0, 4}, {0, -4}};
        for (int s = 0; s < 4; s++) {
            CardSoldierEntity cap = ModEntities.CARD_SOLDIER.get().create(sl);
            if (cap != null) {
                cap.setSuit(s);
                cap.markAsSummonedMinion(this.getUUID());
                cap.moveTo(this.getX() + offsets[s][0], this.getY(), this.getZ() + offsets[s][1], 0.0F, 0.0F);
                sl.addFreshEntity(cap);
                sl.sendParticles(GOLD_PARTICLE, cap.getX(), cap.getY() + 1.0, cap.getZ(),
                        16, 0.4, 0.6, 0.4, 0.04);
            }
        }
    }

    private boolean hasLivingCaptains(ServerLevel sl) {
        UUID selfId = this.getUUID();
        AABB box = this.getBoundingBox().inflate(96.0D);
        return !sl.getEntitiesOfClass(CardSoldierEntity.class, box,
                cs -> cs.isAlive() && cs.isCaptainOf(selfId)).isEmpty();
    }

    public static boolean dealHighFreqRoyalDamage(
            ServerLevel sl, ServerPlayer target, Entity attacker, float damage, double maxArmorPowerDrainPct
    ) {
        if (!target.isAlive() || target.isCreative() || target.isSpectator()) {
            return false;
        }
        target.invulnerableTime = 0;
        drainRiuriArmorPercent(target, maxArmorPowerDrainPct);
        LivingEntity livingAttacker = attacker instanceof LivingEntity le ? le : null;
        DamageSource src = livingAttacker != null
                ? sl.damageSources().mobAttack(livingAttacker)
                : sl.damageSources().magic();
        return target.hurt(src, damage);
    }

    private static void drainRiuriArmorPercent(ServerPlayer player, double pct) {
        if (pct <= 0.0D) {
            return;
        }
        List<ItemStack> pieces = new ArrayList<>(4);
        for (EquipmentSlot slot : MemorialRiuriArmorItem.ARMOR_SLOTS) {
            ItemStack st = player.getItemBySlot(slot);
            if (st.getItem() instanceof MemorialRiuriArmorItem item && item.getAECurrentPower(st) > 0.0D) {
                pieces.add(st);
            }
        }
        if (pieces.isEmpty()) {
            return;
        }
        double totalDrain = MemorialRiuriArmorItem.MAX_POWER * pct;
        double perPiece = totalDrain / pieces.size();
        for (ItemStack st : pieces) {
            if (st.getItem() instanceof MemorialRiuriArmorItem item) {
                item.extractAEPower(st, perPiece, Actionable.MODULATE);
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        if (this.level() instanceof ServerLevel sl && entity instanceof ServerPlayer sp) {
            return dealHighFreqRoyalDamage(sl, sp, this, 7.5F, 0.02D);
        }
        return super.doHurtTarget(entity);
    }

    // ==================== Death, Anti-Cheat Loot Gate & Rewards ====================

    @Override
    protected void dropAllDeathLoot(ServerLevel sl, DamageSource source) {
        if (this.cheatedKill) {
            return; // ZERO drops, ZERO XP on /kill cheat!
        }
        spawnDrop(sl, new ItemStack(ModItems.HEART_SOVEREIGN_CORE.get(), 1));
        spawnDrop(sl, new ItemStack(ModBlocks.QUEEN_OF_HEARTS_TROPHY.asItem(), 1));
        spawnDrop(sl, new ItemStack(ModItems.LOOKING_GLASS_CRYSTAL.get(), 16 + this.random.nextInt(17)));
        spawnDrop(sl, new ItemStack(ModItems.MIRACLE_MATTER.get(), 4 + this.random.nextInt(5)));

        List<Item> cardPool = List.of(
                ModItems.MEMORIAL_ACCELERATION_CARD.get(),
                ModItems.MEMORIAL_ENERGY_CARD.get(),
                ModItems.MEMORIAL_CAPACITY_CARD.get(),
                ModItems.MEMORIAL_PARALLEL_CARD.get(),
                ModItems.MIRACLE_ACCELERATION_CARD.get(),
                ModItems.MIRACLE_ENERGY_CARD.get(),
                ModItems.MIRACLE_CAPACITY_CARD.get(),
                ModItems.MIRACLE_PARALLEL_CARD.get()
        );
        spawnDrop(sl, new ItemStack(cardPool.get(this.random.nextInt(cardPool.size())), 1));
        ExperienceOrb.award(sl, this.position(), 500);
    }

    private void spawnDrop(ServerLevel sl, ItemStack stack) {
        ItemEntity ie = new ItemEntity(sl, this.getX(), this.getY() + 0.6, this.getZ(), stack);
        ie.setNoPickUpDelay();
        sl.addFreshEntity(ie);
    }

    @Override
    public void die(DamageSource cause) {
        if (this.level() instanceof ServerLevel sl) {
            WonderlandCastleSavedData sd = WonderlandCastleSavedData.get(sl);
            WonderlandCastleSavedData.CastleRecord castle = getCastle(sl);
            if (castle != null) {
                castle.activeQueenId = null;
                castle.lockedCombatants.clear();
                castle.state = this.cheatedKill
                        ? WonderlandCastleSavedData.CastleState.PROHIBITED_DORMANT
                        : WonderlandCastleSavedData.CastleState.CLEARED;
                sd.setDirty();
            }
            // Discard remaining summoned minions tied to this Queen
            UUID selfId = this.getUUID();
            for (CardSoldierEntity cs : sl.getEntitiesOfClass(CardSoldierEntity.class,
                    this.getBoundingBox().inflate(96.0D), cs -> cs.isCaptainOf(selfId))) {
                cs.discard();
            }
            Component msg = this.cheatedKill
                    ? Component.translatable("message.sakuramemorial.wonderland.queen_cheated").withStyle(ChatFormatting.RED)
                    : Component.translatable("message.sakuramemorial.wonderland.queen_defeated").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD);
            for (ServerPlayer sp : this.bossEvent.getPlayers()) {
                sp.sendSystemMessage(msg);
            }
        }
        super.die(cause);
        this.bossEvent.removeAllPlayers();
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossEvent.removeAllPlayers();
    }

    @Override
    protected boolean shouldDropLoot() {
        return !this.cheatedKill;
    }

    @Override
    public boolean shouldDropExperience() {
        return false; // Explicit award inside dropAllDeathLoot
    }

    // ==================== Helpers ====================

    @Nullable
    private WonderlandCastleSavedData.CastleRecord getCastle(ServerLevel sl) {
        if (this.castleId == null) {
            return null;
        }
        return WonderlandCastleSavedData.get(sl).getCastleById(this.castleId);
    }

    private void teleportToArenaCenter(ServerLevel sl) {
        WonderlandCastleSavedData.CastleRecord castle = getCastle(sl);
        if (castle != null) {
            BlockPos c = castle.getArenaCenterPos();
            this.teleportTo(c.getX() + 0.5, c.getY() + 0.5, c.getZ() + 0.5);
            this.setDeltaMovement(Vec3.ZERO);
        }
    }

    private List<ServerPlayer> findActiveTargets(
            ServerLevel sl, @Nullable WonderlandCastleSavedData.CastleRecord castle
    ) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer sp : sl.players()) {
            if (!sp.isAlive() || sp.isCreative() || sp.isSpectator() || sp.isFakePlayer()) {
                continue;
            }
            if (castle != null) {
                if (castle.castleBox.isInside(sp.blockPosition())) {
                    out.add(sp);
                }
            } else if (sp.distanceToSqr(this) <= 32.0D * 32.0D) {
                out.add(sp);
            }
        }
        return out;
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossEvent.removePlayer(player);
    }

    public void removeBossBarPlayer(ServerPlayer player) {
        this.bossEvent.removePlayer(player);
    }

    private void updateBossBarPlayers(
            ServerLevel sl, @Nullable WonderlandCastleSavedData.CastleRecord castle
    ) {
        List<ServerPlayer> want = new ArrayList<>();
        for (ServerPlayer sp : sl.players()) {
            if (!sp.isAlive() || sp.isRemoved() || sp.serverLevel() != sl) {
                continue;
            }
            if (castle != null) {
                if (castle.castleBox.inflatedBy(4).isInside(sp.blockPosition())) {
                    want.add(sp);
                }
            } else if (sp.distanceToSqr(this) <= 48.0D * 48.0D) {
                want.add(sp);
            }
        }
        for (ServerPlayer cur : new ArrayList<>(this.bossEvent.getPlayers())) {
            if (!want.contains(cur)) {
                this.bossEvent.removePlayer(cur);
            }
        }
        for (ServerPlayer sp : want) {
            this.bossEvent.addPlayer(sp);
        }
    }

    private void broadcastToCombatants(ServerLevel sl, Component msg) {
        for (ServerPlayer sp : this.bossEvent.getPlayers()) {
            sp.sendSystemMessage(msg);
        }
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return effect.getEffect().value().isBeneficial();
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void checkDespawn() {
        // Boss never despawns naturally
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.castleId != null) {
            tag.putUUID("CastleId", this.castleId);
        }
        tag.putFloat("RoyalHp", getRoyalHealth());
        tag.putInt("Phase", getPhase());
        tag.putBoolean("ShieldActive", isShieldActive());
        tag.putBoolean("P3CaptainsSpawned", this.p3CaptainsSpawned);
        tag.putBoolean("CheatedKill", this.cheatedKill);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.castleId = tag.hasUUID("CastleId") ? tag.getUUID("CastleId") : null;
        if (tag.contains("RoyalHp")) {
            this.setRoyalHealth(tag.getFloat("RoyalHp"));
        }
        if (tag.contains("Phase")) {
            this.entityData.set(DATA_PHASE, Mth.clamp(tag.getInt("Phase"), 1, 3));
        }
        this.entityData.set(DATA_SHIELD_ACTIVE, tag.getBoolean("ShieldActive"));
        this.p3CaptainsSpawned = tag.getBoolean("P3CaptainsSpawned");
        this.cheatedKill = tag.getBoolean("CheatedKill");
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.BLAZE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_DEATH;
    }
}
