package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.compat.curios.CuriosBridge;
import com.sakurarina.sakuramemorial.event.IcyEvents;
import com.sakurarina.sakuramemorial.item.IcyTotemState;
import com.sakurarina.sakuramemorial.util.ModTags;
import com.sakurarina.sakuramemorial.worlddata.IcySavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.OldUsersConverter;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Icy (冰兒) — Cryo-Saber's 3rd-skill ice spirit companion.
 * <ul>
 *     <li>Implements {@link OwnableEntity} with synced owner UUID for native Jade MC-ID owner display.</li>
 *     <li>Allay-like floating flight locked to owner's Y coordinate (with automatic obstacle-avoidance Y adjustment).</li>
 *     <li>Ranged-only combat AI (16-block range, 20-tick cooldown, 14.0F homing {@link IcyBoltEntity}, never hits master).</li>
 *     <li>Strict leash radius around owner + automatic far-distance and cross-dimension teleportation when chunk-loaded.</li>
 *     <li>Cannot be leashed and cannot ride boats, minecarts, or any other vehicle.</li>
 *     <li>Permanent immunity to powder snow, freezing, drowning, fall, suffocation; +50% fire weakness; heals on ice damage/projectiles (min +1.0F).</li>
 *     <li>Reflects non-ice projectiles (handled in {@link com.sakurarina.sakuramemorial.event.IcyEvents}); emits 12-bolt horizontal exit barrage on any non-recall death/removal.</li>
 * </ul>
 */
public class IcyEntity extends PathfinderMob implements OwnableEntity {

    public static final double ATTACK_RANGE = 16.0D;
    public static final int ATTACK_COOLDOWN_TICKS = 20;
    public static final int EXIT_BARRAGE_COUNT = 12;

    private static final double IDLE_FORWARD_OFFSET = 1.0D;
    private static final double IDLE_SIDE_OFFSET = 0.75D;
    private static final double DEFAULT_HOVER_Y_OFFSET = 1.0D;
    private static final double COMBAT_LEASH_RADIUS = 5.5D;
    private static final double HARD_PULLBACK_DIST = 7.5D;
    private static final double TELEPORT_DIST = 18.0D;

    private static final double[] CLEAR_Y_OFFSETS = {0.0, -0.25, -0.5, -0.75, -1.0, 0.5, 1.0, 1.5, 2.0};

    private static final EntityDataAccessor<Optional<UUID>> DATA_OWNER_UUID =
            SynchedEntityData.defineId(IcyEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private static final DustParticleOptions ICE_HEAL_PARTICLE =
            new DustParticleOptions(new Vector3f(0.45F, 0.94F, 1.00F), 1.15F);
    private static final DustParticleOptions ICE_AMBIENT_PARTICLE =
            new DustParticleOptions(new Vector3f(0.65F, 0.92F, 1.00F), 0.70F);

    private boolean recalledByOwner = false;
    private boolean exitBarrageTriggered = false;
    private boolean isTotemUsed = false;
    private int totemInvulnTicks = 0;
    private int pendingDoubleBoltDelay = 0;
    @Nullable
    private UUID pendingDoubleBoltTargetUUID;
    @Nullable
    private Vec3 pendingDoubleBoltDir;
    @Nullable
    private BlockPos lastRecordedPos;

    public IcyEntity(EntityType<? extends IcyEntity> entityType, Level level) {
        super(entityType, level);
        this.moveControl = new IcyMoveControl(this);
        this.setNoGravity(true);
        this.setPersistenceRequired();
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.FLYING_SPEED, 0.55D)
                .add(Attributes.MOVEMENT_SPEED, 0.35D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_OWNER_UUID, Optional.empty());
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
        nav.setCanOpenDoors(false);
        nav.setCanFloat(true);
        nav.setCanPassDoors(true);
        return nav;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new IcyFollowAndHoverGoal(this));
        this.goalSelector.addGoal(2, new IcyRangedAttackGoal(this));
    }

    // ==================== OwnableEntity ====================

    @Nullable
    @Override
    public UUID getOwnerUUID() {
        return this.entityData.get(DATA_OWNER_UUID).orElse(null);
    }

    public void setOwnerUUID(@Nullable UUID ownerUUID) {
        this.entityData.set(DATA_OWNER_UUID, Optional.ofNullable(ownerUUID));
    }

    @Nullable
    public ServerPlayer getServerOwner() {
        UUID ownerId = getOwnerUUID();
        if (ownerId == null || !(this.level() instanceof ServerLevel serverLevel)) {
            return null;
        }
        return serverLevel.getServer().getPlayerList().getPlayer(ownerId);
    }

    public boolean isOwnedBy(@Nullable Entity entity) {
        UUID ownerId = getOwnerUUID();
        return entity != null && ownerId != null && ownerId.equals(entity.getUUID());
    }

    public boolean isTotemUsed() {
        return this.isTotemUsed;
    }

    public void setTotemUsed(boolean used) {
        this.isTotemUsed = used;
    }

    public int getTotemInvulnTicks() {
        return this.totemInvulnTicks;
    }

    public void setTotemInvulnTicks(int ticks) {
        this.totemInvulnTicks = Math.max(0, ticks);
    }

    /**
     * Attempts to trigger Cryo-Soul's one-time Totem of Undying protection for Icy BEFORE any vanilla death
     * state, exit barrage, or {@link IcySavedData} cleanup can occur.
     *
     * @return {@code true} if the fatal blow was intercepted and Icy was restored to full health with 60 ticks
     *         (3 seconds) of independent true invulnerability; {@code false} otherwise.
     */
    public boolean tryTriggerCryoSoulTotem(DamageSource damageSource) {
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel serverLevel)) {
            return false;
        }
        // Only /kill (GENERIC_KILL) bypasses the one-time Cryo-Soul Totem
        if (damageSource.is(DamageTypes.GENERIC_KILL)) {
            return false;
        }
        if (this.isTotemUsed) {
            return false;
        }
        ServerPlayer owner = getServerOwner();
        if (owner == null || !CuriosBridge.consumeCryoSoulEnergy(owner, CuriosBridge.TOTEM_ENERGY_COST)) {
            return false;
        }

        // 1. Mark totem consumed and keep SavedData record intact so tick() never discards Icy
        this.isTotemUsed = true;
        this.exitBarrageTriggered = false;
        IcySavedData.get(serverLevel.getServer()).putRecord(
                owner.getUUID(),
                this.getUUID(),
                serverLevel.dimension(),
                this.blockPosition(),
                true
        );
        CuriosBridge.syncTotemStateForPlayer(owner, IcyTotemState.USED);

        // 2. Immediately restore full health, reset death/fire state, and grant independent 3s (60t) true invulnerability
        this.setHealth(this.getMaxHealth());
        this.deathTime = 0;
        this.hurtTime = 0;
        this.clearFire();
        this.removeAllEffects();
        this.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
        this.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        this.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
        this.totemInvulnTicks = 60;

        // 3. Play totem activation particles + custom Icy Cryo-Soul Totem sound
        serverLevel.broadcastEntityEvent(this, EntityEvent.TALISMAN_ACTIVATE);
        serverLevel.playSound(null, this.getX(), this.getY() + 0.5, this.getZ(),
                com.sakurarina.sakuramemorial.sound.ModSounds.ICY_TOTEM_TRIGGER.get(),
                SoundSource.PLAYERS, 1.05F, 1.0F);
        return true;
    }

    void scheduleDoubleBolt(UUID targetUUID, Vec3 originalDir) {
        this.pendingDoubleBoltDelay = 6; // 0.3 seconds (6 ticks)
        this.pendingDoubleBoltTargetUUID = targetUUID;
        this.pendingDoubleBoltDir = originalDir.lengthSqr() > 1.0e-6
                ? originalDir.normalize()
                : new Vec3(0.0, 0.0, 1.0);
    }

    // ==================== Lifecycle, AI & Cross-Dimension Tracking ====================

    @Override
    public boolean isEffectiveAi() {
        // Ownerless Icy has AI completely disabled: no active movement or attacks
        return super.isEffectiveAi() && this.getOwnerUUID() != null;
    }

    @Override
    protected void customServerAiStep() {
        if (this.getOwnerUUID() == null) {
            this.setTarget(null);
            this.setDeltaMovement(Vec3.ZERO);
            this.setZza(0.0F);
            this.setYya(0.0F);
            this.setXxa(0.0F);
            return;
        }
        super.customServerAiStep();
    }

    @Override
    public void tick() {
        this.setNoGravity(true);
        super.tick();

        if (this.level().isClientSide) {
            spawnClientAmbientParticles();
            return;
        }

        if (!(this.level() instanceof ServerLevel serverLevel) || !this.isAlive()) {
            return;
        }

        if (this.totemInvulnTicks > 0) {
            this.totemInvulnTicks--;
        }
        if (this.pendingDoubleBoltDelay > 0) {
            this.pendingDoubleBoltDelay--;
            if (this.pendingDoubleBoltDelay == 0) {
                firePendingDoubleBolt(serverLevel);
            }
        }

        UUID ownerId = this.getOwnerUUID();
        if (ownerId == null) {
            this.setDeltaMovement(Vec3.ZERO);
            return;
        }

        MinecraftServer server = serverLevel.getServer();
        IcySavedData savedData = IcySavedData.get(server);
        IcySavedData.IcyRecord record = savedData.getRecord(ownerId);

        // If owner died while Icy was unloaded (or another Icy replaced her), trigger exit barrage & clean up
        if (record == null || !record.icyUUID().equals(this.getUUID())) {
            triggerExitBarrage();
            this.discard();
            return;
        }

        // Update last known dimension & BlockPos in SavedData as Icy moves
        BlockPos currentPos = this.blockPosition();
        if (this.lastRecordedPos == null || !this.lastRecordedPos.equals(currentPos)
                || !record.dimensionKey().equals(serverLevel.dimension())) {
            this.lastRecordedPos = currentPos.immutable();
            savedData.updatePositionIfMatches(ownerId, this.getUUID(), serverLevel.dimension(), this.lastRecordedPos);
        }

        // Far-distance & cross-dimension teleportation to online owner
        if (this.tickCount % 5 == 0) {
            ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
            if (owner != null && owner.isAlive() && !owner.isSpectator()) {
                if (owner.level() != this.level()) {
                    teleportAcrossDimensionToOwner(owner, savedData);
                } else if (this.distanceToSqr(owner) > TELEPORT_DIST * TELEPORT_DIST) {
                    teleportNearOwnerSameDimension(owner, savedData);
                }
            }
        }
    }

    private void teleportNearOwnerSameDimension(ServerPlayer owner, IcySavedData savedData) {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Vec3 dest = findSafeSpotNearOwner(serverLevel, owner);
        this.teleportTo(dest.x, dest.y, dest.z);
        this.setDeltaMovement(Vec3.ZERO);
        this.getNavigation().stop();
        this.lastRecordedPos = this.blockPosition().immutable();
        savedData.updatePositionIfMatches(owner.getUUID(), this.getUUID(), serverLevel.dimension(), this.lastRecordedPos);
        spawnTeleportBurst(serverLevel, dest);
    }

    private void teleportAcrossDimensionToOwner(ServerPlayer owner, IcySavedData savedData) {
        ServerLevel targetLevel = owner.serverLevel();
        Vec3 dest = findSafeSpotNearOwner(targetLevel, owner);
        DimensionTransition transition = new DimensionTransition(
                targetLevel,
                dest,
                Vec3.ZERO,
                owner.getYRot(),
                0.0F,
                DimensionTransition.DO_NOTHING
        );
        Entity moved = this.changeDimension(transition);
        if (moved instanceof IcyEntity newIcy) {
            newIcy.lastRecordedPos = newIcy.blockPosition().immutable();
            savedData.putRecord(owner.getUUID(), newIcy.getUUID(), targetLevel.dimension(), newIcy.lastRecordedPos, newIcy.isTotemUsed());
            spawnTeleportBurst(targetLevel, newIcy.position());
        }
    }

    public Vec3 findSafeSpotNearOwner(ServerLevel targetLevel, LivingEntity owner) {
        double desiredY = owner.getY() + DEFAULT_HOVER_Y_OFFSET;
        float yawRad = owner.getYRot() * Mth.DEG_TO_RAD;
        double forwardX = -Math.sin(yawRad);
        double forwardZ = Math.cos(yawRad);
        double rightX = -Math.cos(yawRad);
        double rightZ = -Math.sin(yawRad);

        // Prefer owner's front-right and front-left (avoiding center crosshair), then fallback around owner
        double[][] localOffsets = {
                {IDLE_FORWARD_OFFSET, IDLE_SIDE_OFFSET},
                {IDLE_FORWARD_OFFSET, -IDLE_SIDE_OFFSET},
                {0.8D, 0.65D},
                {0.8D, -0.65D},
                {0.0D, 1.0D},
                {0.0D, -1.0D},
                {-1.0D, 0.75D},
                {-1.0D, -0.75D},
                {-1.2D, 0.0D}
        };
        for (double[] off : localOffsets) {
            double tx = owner.getX() + forwardX * off[0] + rightX * off[1];
            double tz = owner.getZ() + forwardZ * off[0] + rightZ * off[1];
            double clearY = findClearHoverY(targetLevel, tx, desiredY, tz);
            if (isCollisionFreeAt(targetLevel, tx, clearY, tz)) {
                return new Vec3(tx, clearY, tz);
            }
        }
        double fallbackY = findClearHoverY(targetLevel, owner.getX(), desiredY, owner.getZ());
        return new Vec3(owner.getX(), fallbackY, owner.getZ());
    }

    public Vec3 findSafeHoverPosition(Level targetLevel, LivingEntity owner, double preferredX, double desiredY, double preferredZ) {
        double clearY = findClearHoverY(targetLevel, preferredX, desiredY, preferredZ);
        if (isCollisionFreeAt(targetLevel, preferredX, clearY, preferredZ)) {
            return new Vec3(preferredX, clearY, preferredZ);
        }
        // Preferred spot is blocked (e.g. wall/ceiling): try horizontal adjustments around owner's front & sides
        float yawRad = owner.getYRot() * Mth.DEG_TO_RAD;
        double forwardX = -Math.sin(yawRad);
        double forwardZ = Math.cos(yawRad);
        double rightX = -Math.cos(yawRad);
        double rightZ = -Math.sin(yawRad);
        double[][] fallbackOffsets = {
                {IDLE_FORWARD_OFFSET, -IDLE_SIDE_OFFSET},
                {0.8D, 0.65D},
                {0.8D, -0.65D},
                {0.3D, 0.85D},
                {0.3D, -0.85D},
                {-0.6D, 0.75D},
                {-0.6D, -0.75D},
                {0.0D, 0.0D}
        };
        for (double[] off : fallbackOffsets) {
            double tx = owner.getX() + forwardX * off[0] + rightX * off[1];
            double tz = owner.getZ() + forwardZ * off[0] + rightZ * off[1];
            double altY = findClearHoverY(targetLevel, tx, desiredY, tz);
            if (isCollisionFreeAt(targetLevel, tx, altY, tz)) {
                return new Vec3(tx, altY, tz);
            }
        }
        return new Vec3(owner.getX(), findClearHoverY(targetLevel, owner.getX(), owner.getY(), owner.getZ()), owner.getZ());
    }

    public double findClearHoverY(Level targetLevel, double x, double desiredY, double z) {
        for (double offset : CLEAR_Y_OFFSETS) {
            double candidateY = desiredY + offset;
            if (isCollisionFreeAt(targetLevel, x, candidateY, z)) {
                return candidateY;
            }
        }
        return desiredY;
    }

    private boolean isCollisionFreeAt(Level targetLevel, double x, double y, double z) {
        AABB box = this.getType().getDimensions().makeBoundingBox(x, y, z);
        return targetLevel.noCollision(this, box);
    }

    private static void spawnTeleportBurst(ServerLevel serverLevel, Vec3 pos) {
        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, pos.x, pos.y + 0.4, pos.z, 14, 0.3, 0.35, 0.3, 0.05);
        serverLevel.sendParticles(ICE_HEAL_PARTICLE, pos.x, pos.y + 0.4, pos.z, 10, 0.25, 0.3, 0.25, 0.0);
        serverLevel.playSound(null, pos.x, pos.y, pos.z,
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.6F, 1.55F);
    }

    private void spawnClientAmbientParticles() {
        if (com.sakurarina.sakuramemorial.config.SakuraClientConfig.getParticleDensityMultiplier() <= 0.0) {
            return;
        }
        if (this.tickCount % 6 == 0) {
            int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                    .scaleParticleCount(1, this.random);
            for (int i = 0; i < count; i++) {
                double ox = (this.random.nextDouble() - 0.5) * 0.5;
                double oy = this.random.nextDouble() * 0.55;
                double oz = (this.random.nextDouble() - 0.5) * 0.5;
                this.level().addParticle(ICE_AMBIENT_PARTICLE,
                        this.getX() + ox, this.getY() + oy, this.getZ() + oz,
                        0.0, 0.015, 0.0);
            }
        }
        if (this.tickCount % 18 == 0) {
            int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                    .scaleParticleCount(1, this.random);
            for (int i = 0; i < count; i++) {
                this.level().addParticle(ParticleTypes.SNOWFLAKE,
                        this.getX() + (this.random.nextDouble() - 0.5) * 0.45,
                        this.getY() + 0.2 + this.random.nextDouble() * 0.35,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 0.45,
                        0.0, -0.01, 0.0);
            }
        }
    }

    // ==================== Floating Travel ====================

    @Override
    public void travel(Vec3 travelVector) {
        if (this.getOwnerUUID() == null) {
            this.setDeltaMovement(Vec3.ZERO);
            this.calculateEntityAnimation(false);
            return;
        }
        if (this.isEffectiveAi() || this.isControlledByLocalInstance()) {
            this.moveRelative(this.getSpeed(), travelVector);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.86D));
        }
        this.calculateEntityAnimation(false);
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
    }

    // ==================== Recall, Death & Exit Barrage ====================

    /**
     * Active recall by owner via charged Cryo-Saber right-click.
     * Removes Icy cleanly WITHOUT triggering the 12-bolt exit barrage.
     */
    public void recallByOwner() {
        this.recalledByOwner = true;
        this.exitBarrageTriggered = true;
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ICE_HEAL_PARTICLE,
                    this.getX(), this.getY() + 0.4, this.getZ(), 18, 0.35, 0.35, 0.35, 0.0);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 0.4, this.getZ(), 16, 0.3, 0.35, 0.3, 0.06);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    com.sakurarina.sakuramemorial.sound.ModSounds.ICY_RECALL.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
            clearSavedDataIfMatching(serverLevel);
        }
        this.discard();
    }

    /**
     * Called when the owner dies while Icy is loaded: triggers 12-bolt exit barrage and removes Icy immediately.
     */
    public void triggerExitBarrageAndRemoveOnOwnerDeath() {
        triggerExitBarrage();
        if (this.level() instanceof ServerLevel serverLevel) {
            clearSavedDataIfMatching(serverLevel);
        }
        this.discard();
    }

    /**
     * Emits a horizontal ring of 12 homing Ice Qi Bolts (equal Y coordinate, every 30 degrees)
     * that can never hit Icy's master. Guarded so it fires at most once.
     */
    public void triggerExitBarrage() {
        if (this.recalledByOwner || this.exitBarrageTriggered) {
            return;
        }
        this.exitBarrageTriggered = true;

        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        double originX = this.getX();
        double originY = this.getY() + this.getBbHeight() * 0.5;
        double originZ = this.getZ();
        UUID ownerId = this.getOwnerUUID();

        for (int i = 0; i < EXIT_BARRAGE_COUNT; i++) {
            double angle = i * (Math.PI * 2.0 / EXIT_BARRAGE_COUNT);
            Vec3 horizontalDir = new Vec3(Math.cos(angle), 0.0, Math.sin(angle));

            IcyBoltEntity bolt = new IcyBoltEntity(serverLevel, this, ownerId);
            bolt.setPos(originX, originY, originZ);
            bolt.setDamage(IcyBoltEntity.BASE_DAMAGE);
            bolt.setHomingDelayTicks(4);
            bolt.launchInDirection(horizontalDir, IcyBoltEntity.DEFAULT_SPEED);
            serverLevel.addFreshEntity(bolt);
        }

        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, originX, originY, originZ, 28, 0.6, 0.25, 0.6, 0.1);
        serverLevel.sendParticles(ICE_HEAL_PARTICLE, originX, originY, originZ, 22, 0.55, 0.2, 0.55, 0.0);
        serverLevel.playSound(null, originX, originY, originZ,
                com.sakurarina.sakuramemorial.sound.ModSounds.ICY_BOLT_HIT.get(), SoundSource.NEUTRAL, 1.0F, 0.85F);
    }

    @Override
    public void die(DamageSource damageSource) {
        // Intercept BEFORE super.die(), exit barrage, or SavedData removal so totem completely prevents death!
        if (!this.level().isClientSide && tryTriggerCryoSoulTotem(damageSource)) {
            return;
        }
        super.die(damageSource);
        // Only trigger exit barrage & clear SavedData if death was genuinely NOT canceled by any LivingDeathEvent handler
        if (!this.level().isClientSide && this.isDeadOrDying() && this.level() instanceof ServerLevel serverLevel) {
            triggerExitBarrage();
            clearSavedDataIfMatching(serverLevel);
            UUID ownerId = this.getOwnerUUID();
            if (ownerId != null) {
                ServerPlayer owner = serverLevel.getServer().getPlayerList().getPlayer(ownerId);
                if (owner != null) {
                    CuriosBridge.syncTotemStateForPlayer(owner, IcyTotemState.UNSUMMONED);
                    owner.sendSystemMessage(
                            Component.translatable("message.sakuramemorial.icy.retreated_to_saber")
                                    .withStyle(ChatFormatting.AQUA)
                    );
                }
            }
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            UUID ownerId = this.getOwnerUUID();
            if (reason == RemovalReason.UNLOADED_TO_CHUNK || reason == RemovalReason.UNLOADED_WITH_PLAYER) {
                if (ownerId != null) {
                    IcySavedData.get(serverLevel.getServer())
                            .updatePositionIfMatches(ownerId, this.getUUID(), serverLevel.dimension(), this.blockPosition());
                }
            } else if (reason == RemovalReason.KILLED || reason == RemovalReason.DISCARDED) {
                if (!this.recalledByOwner) {
                    triggerExitBarrage();
                }
                clearSavedDataIfMatching(serverLevel);
            }
        }
        super.remove(reason);
    }

    private void clearSavedDataIfMatching(ServerLevel serverLevel) {
        UUID ownerId = this.getOwnerUUID();
        if (ownerId != null) {
            IcySavedData.get(serverLevel.getServer()).removeRecordIfMatches(ownerId, this.getUUID());
        }
    }

    // ==================== Immunities, Fire Weakness & Ice Healing ====================

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public void setTicksFrozen(int ticksFrozen) {
        super.setTicksFrozen(0);
    }

    @Override
    public int getTicksFrozen() {
        return 0;
    }

    @Override
    public void makeStuckInBlock(BlockState state, Vec3 motionMultiplier) {
        if (state.is(Blocks.POWDER_SNOW)) {
            return;
        }
        super.makeStuckInBlock(state, motionMultiplier);
    }

    @Override
    public boolean canDrownInFluidType(FluidType type) {
        return false;
    }

    @Override
    public int getAirSupply() {
        return this.getMaxAirSupply();
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        // Independent 3-second (60 ticks) post-totem true invulnerability (immune to everything except /kill)
        if (this.totemInvulnTicks > 0 && !source.is(DamageTypes.GENERIC_KILL)) {
            return true;
        }
        if (source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypeTags.IS_DROWNING)
                || source.is(DamageTypes.IN_WALL)) {
            return true;
        }
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean skipAttackInteraction(Entity attacker) {
        if (attacker instanceof Player player && this.isOwnedBy(player)
                && (IcyEvents.isHoldingModItem(player) || CuriosBridge.hasPoweredCryoSoul(player))) {
            return true;
        }
        return super.skipAttackInteraction(attacker);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide || !this.isAlive() || this.isDeadOrDying()) {
            return false;
        }

        // Ice damage or ice projectile: immune + heal instead (guaranteed minimum +1.0F)
        boolean isIceProjectile = source.getDirectEntity() != null
                && source.getDirectEntity().getType().is(ModTags.EntityTypes.ICE_PROJECTILES);
        if (source.is(DamageTypeTags.IS_FREEZING) || isIceProjectile) {
            absorbIceHeal(Math.max(1.0F, amount));
            return false;
        }

        // Independent 3-second (60 ticks) post-totem true invulnerability: blocks ALL damage except /kill (GENERIC_KILL)
        if (this.totemInvulnTicks > 0 && !source.is(DamageTypes.GENERIC_KILL)) {
            return false;
        }

        // Fire weakness: +50% damage
        if (source.is(DamageTypeTags.IS_FIRE)) {
            amount *= 1.5F;
        }

        return super.hurt(source, amount);
    }

    public void absorbIceHeal(float healAmount) {
        if (this.level().isClientSide || !this.isAlive()) {
            return;
        }
        this.heal(Math.max(1.0F, healAmount));
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ICE_HEAL_PARTICLE,
                    this.getX(), this.getY() + 0.45, this.getZ(), 10, 0.25, 0.3, 0.25, 0.0);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    this.getX(), this.getY() + 0.45, this.getZ(), 6, 0.22, 0.25, 0.22, 0.04);
            serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(),
                    com.sakurarina.sakuramemorial.sound.ModSounds.ICY_HEAL.get(), SoundSource.NEUTRAL, 0.78F, 1.0F);
        }
    }

    /**
     * Safety fallback for non-standard projectiles that bypass NeoForge's {@code ProjectileImpactEvent}.
     * Standard projectiles are intercepted and reflected with full owner rules in {@link com.sakurarina.sakuramemorial.event.IcyEvents}.
     */
    @Override
    public ProjectileDeflection deflection(Projectile projectile) {
        if (projectile.getType().is(ModTags.EntityTypes.ICE_PROJECTILES)) {
            return ProjectileDeflection.NONE;
        }
        return (proj, entity, random) -> {
            Vec3 reversed = proj.getDeltaMovement().scale(-1.0);
            proj.setDeltaMovement(reversed);
            proj.hasImpulse = true;
            proj.hurtMarked = true;
        };
    }

    // ==================== Lead & Riding Restrictions ====================

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean mayBeLeashed() {
        return false;
    }

    @Override
    public boolean canHaveALeashAttachedToIt() {
        return false;
    }

    @Override
    public void setLeashedTo(Entity leashHolder, boolean broadcastPacket) {
        // Intentionally forbidden
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force) {
        return false;
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    // ==================== Sounds ====================

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ALLAY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.sakurarina.sakuramemorial.sound.ModSounds.ICY_DEATH.get();
    }

    @Override
    protected float getSoundVolume() {
        return 0.55F;
    }

    // ==================== NBT Persistence ====================

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        UUID ownerId = this.getOwnerUUID();
        if (ownerId != null) {
            compound.putUUID("Owner", ownerId);
        }
        compound.putBoolean("IsTotemUsed", this.isTotemUsed);
        compound.putInt("TotemInvulnTicks", this.totemInvulnTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        UUID ownerId = null;
        if (compound.hasUUID("Owner")) {
            ownerId = compound.getUUID("Owner");
        } else if (compound.contains("Owner")) {
            String legacyName = compound.getString("Owner");
            if (!legacyName.isEmpty()) {
                ownerId = OldUsersConverter.convertMobOwnerIfNecessary(this.getServer(), legacyName);
            }
        }
        this.setOwnerUUID(ownerId);
        this.isTotemUsed = compound.getBoolean("IsTotemUsed");
        this.totemInvulnTicks = Math.max(0, compound.getInt("TotemInvulnTicks"));
    }

    private void firePendingDoubleBolt(ServerLevel serverLevel) {
        UUID targetUuid = this.pendingDoubleBoltTargetUUID;
        Vec3 fallbackDir = this.pendingDoubleBoltDir;
        this.pendingDoubleBoltTargetUUID = null;
        this.pendingDoubleBoltDir = null;

        if (fallbackDir == null) {
            return;
        }
        ServerPlayer owner = getServerOwner();
        if (owner == null || !owner.isAlive()) {
            return;
        }
        // Consume 5,000 AE from the active Cryo-Soul; cancel 2nd bolt if insufficient
        if (!CuriosBridge.consumeCryoSoulEnergy(owner, CuriosBridge.DOUBLE_BOLT_ENERGY_COST)) {
            return;
        }

        Vec3 spawnPos = new Vec3(this.getX(), this.getY() + this.getBbHeight() * 0.55, this.getZ());
        IcyBoltEntity bolt = new IcyBoltEntity(serverLevel, this, this.getOwnerUUID());
        bolt.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        bolt.setDamage(IcyBoltEntity.BASE_DAMAGE);
        bolt.setHomingDelayTicks(0);

        Entity origTarget = targetUuid != null ? serverLevel.getEntity(targetUuid) : null;
        if (origTarget instanceof LivingEntity living && living.isAlive() && !living.isRemoved()
                && living.level() == serverLevel) {
            Vec3 targetCenter = new Vec3(living.getX(), living.getY() + living.getBbHeight() * 0.5, living.getZ());
            bolt.setTarget(living);
            bolt.setHomingEnabled(true);
            bolt.launchInDirection(targetCenter.subtract(spawnPos), IcyBoltEntity.DEFAULT_SPEED);
        } else {
            // Original target is already dead: fire along original direction without homing
            bolt.setTarget(null);
            bolt.setHomingEnabled(false);
            bolt.launchInDirection(fallbackDir, IcyBoltEntity.DEFAULT_SPEED);
        }

        serverLevel.addFreshEntity(bolt);
        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, spawnPos.x, spawnPos.y, spawnPos.z, 5, 0.15, 0.15, 0.15, 0.04);
        serverLevel.playSound(null, spawnPos.x, spawnPos.y, spawnPos.z,
                com.sakurarina.sakuramemorial.sound.ModSounds.ICY_BOLT_CAST.get(), SoundSource.NEUTRAL, 0.72F, 1.08F);
    }

    // ==================== Combat Target Validation ====================

    boolean isValidCombatTarget(@Nullable LivingEntity candidate, LivingEntity owner) {
        if (candidate == null || !candidate.isAlive() || candidate.isRemoved() || candidate.level() != this.level()) {
            return false;
        }
        if (candidate == this || candidate == owner) {
            return false;
        }
        if (candidate instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        if (candidate instanceof QueenOfHeartsEntity queen && !queen.isCombatActive()) {
            return false;
        }
        if (candidate.isAlliedTo(owner)) {
            return false;
        }
        if (candidate instanceof OwnableEntity ownable && owner.getUUID().equals(ownable.getOwnerUUID())) {
            return false;
        }
        if (candidate.distanceToSqr(this) > ATTACK_RANGE * ATTACK_RANGE) {
            return false;
        }
        if (candidate.distanceToSqr(owner) > (ATTACK_RANGE + 2.0D) * (ATTACK_RANGE + 2.0D)) {
            return false;
        }
        return this.getSensing().hasLineOfSight(candidate);
    }

    @Nullable
    LivingEntity selectTargetForOwner(LivingEntity owner) {
        // 1. Defend owner from recent attackers
        LivingEntity hurtOwnerBy = owner.getLastHurtByMob();
        if (hurtOwnerBy != null
                && owner.tickCount - owner.getLastHurtByMobTimestamp() <= 100
                && isValidCombatTarget(hurtOwnerBy, owner)) {
            return hurtOwnerBy;
        }

        // 2. Assist owner against their current combat target
        LivingEntity ownerAttacked = owner.getLastHurtMob();
        if (ownerAttacked != null
                && owner.tickCount - owner.getLastHurtMobTimestamp() <= 100
                && isValidCombatTarget(ownerAttacked, owner)) {
            return ownerAttacked;
        }

        // 3. Retaliate against mobs that hurt Icy
        LivingEntity hurtIcyBy = this.getLastHurtByMob();
        if (hurtIcyBy != null
                && this.tickCount - this.getLastHurtByMobTimestamp() <= 100
                && isValidCombatTarget(hurtIcyBy, owner)) {
            return hurtIcyBy;
        }

        // 4. Proactively engage hostile Enemy mobs approaching the owner (skipping unprovoked neutral mobs)
        AABB searchArea = owner.getBoundingBox().inflate(ATTACK_RANGE);
        List<LivingEntity> hostiles = this.level().getEntitiesOfClass(
                LivingEntity.class,
                searchArea,
                entity -> entity instanceof Enemy
                        && !(entity instanceof NeutralMob neutral && !neutral.isAngry())
                        && isValidCombatTarget(entity, owner)
        );
        if (hostiles.isEmpty()) {
            return null;
        }
        return hostiles.stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(owner)))
                .orElse(null);
    }

    // ==================== Smooth 3D Hover MoveControl ====================

    private static class IcyMoveControl extends MoveControl {
        private final IcyEntity icy;

        IcyMoveControl(IcyEntity icy) {
            super(icy);
            this.icy = icy;
        }

        @Override
        public void tick() {
            if (icy.getOwnerUUID() == null) {
                this.operation = Operation.WAIT;
                icy.setDeltaMovement(Vec3.ZERO);
                return;
            }
            if (this.operation != Operation.MOVE_TO) {
                return;
            }

            double dx = this.wantedX - icy.getX();
            double dy = this.wantedY - icy.getY();
            double dz = this.wantedZ - icy.getZ();
            double distSq = dx * dx + dy * dy + dz * dz;

            if (distSq < 0.04D) {
                this.operation = Operation.WAIT;
                icy.setDeltaMovement(icy.getDeltaMovement().scale(0.5D));
                return;
            }

            double dist = Math.sqrt(distSq);
            double baseSpeed = this.speedModifier * icy.getAttributeValue(Attributes.FLYING_SPEED);
            // Smoothly slow down as we approach the exact hover spot
            double desiredSpeed = Math.min(baseSpeed, Math.max(0.08D, dist * 0.35D));
            Vec3 desiredVel = new Vec3(dx / dist, dy / dist, dz / dist).scale(desiredSpeed);
            icy.setDeltaMovement(icy.getDeltaMovement().lerp(desiredVel, 0.35D));

            // Turn body smoothly toward movement direction when not locked onto a combat target
            if (icy.getTarget() == null && (dx * dx + dz * dz) > 0.02D) {
                float targetYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
                icy.setYRot(this.rotlerp(icy.getYRot(), targetYaw, 20.0F));
                icy.yBodyRot = icy.getYRot();
            }
        }
    }

    // ==================== Follow & Hover Goal ====================

    private static class IcyFollowAndHoverGoal extends Goal {
        private final IcyEntity icy;
        private double orbitAngle;

        IcyFollowAndHoverGoal(IcyEntity icy) {
            this.icy = icy;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return icy.getOwnerUUID() != null && icy.getOwner() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void tick() {
            LivingEntity owner = icy.getOwner();
            if (owner == null || owner.level() != icy.level()) {
                return;
            }

            double ownerDist = icy.distanceTo(owner);
            double desiredY = owner.getY() + DEFAULT_HOVER_Y_OFFSET;

            // Hard leash enforcement: never stray far from master
            if (ownerDist > HARD_PULLBACK_DIST) {
                Vec3 safePull = icy.findSafeHoverPosition(icy.level(), owner, owner.getX(), desiredY, owner.getZ());
                icy.getMoveControl().setWantedPosition(safePull.x, safePull.y, safePull.z, 1.55D);
                return;
            }

            LivingEntity combatTarget = icy.getTarget();
            double targetX;
            double targetZ;
            double speedMod;

            if (combatTarget != null && combatTarget.isAlive() && !combatTarget.isRemoved()) {
                // Orbit gently around owner on the side facing the enemy while strictly obeying leash radius
                this.orbitAngle += 0.045D;
                Vec3 ownerToEnemy = combatTarget.position().subtract(owner.position());
                Vec3 horiz = new Vec3(ownerToEnemy.x, 0.0, ownerToEnemy.z);
                double baseAngle = horiz.lengthSqr() > 1.0e-4
                        ? Math.atan2(horiz.z, horiz.x)
                        : (owner.getYRot() * Mth.DEG_TO_RAD + Math.PI * 0.5);
                double swayAngle = baseAngle + Math.sin(this.orbitAngle) * 0.75D;
                double radius = Math.min(3.2D, COMBAT_LEASH_RADIUS - 1.5D);
                targetX = owner.getX() + Math.cos(swayAngle) * radius;
                targetZ = owner.getZ() + Math.sin(swayAngle) * radius;
                speedMod = 1.15D;
            } else {
                // Idle: hover slightly in front of owner and offset to the right side to avoid blocking center crosshair
                float yawRad = owner.getYRot() * Mth.DEG_TO_RAD;
                double forwardX = -Math.sin(yawRad);
                double forwardZ = Math.cos(yawRad);
                double rightX = -Math.cos(yawRad);
                double rightZ = -Math.sin(yawRad);
                targetX = owner.getX() + forwardX * IDLE_FORWARD_OFFSET + rightX * IDLE_SIDE_OFFSET;
                targetZ = owner.getZ() + forwardZ * IDLE_FORWARD_OFFSET + rightZ * IDLE_SIDE_OFFSET;
                speedMod = ownerDist > 4.0D ? 1.3D : 0.95D;
            }

            // Clamp destination strictly within COMBAT_LEASH_RADIUS of owner
            double offX = targetX - owner.getX();
            double offZ = targetZ - owner.getZ();
            double offLen = Math.hypot(offX, offZ);
            if (offLen > COMBAT_LEASH_RADIUS) {
                targetX = owner.getX() + (offX / offLen) * COMBAT_LEASH_RADIUS;
                targetZ = owner.getZ() + (offZ / offLen) * COMBAT_LEASH_RADIUS;
            }

            // Default to owner.getY() + 1.0; if blocked, adjust downward or horizontally to a collision-free spot
            Vec3 safeTarget = icy.findSafeHoverPosition(icy.level(), owner, targetX, desiredY, targetZ);
            targetX = safeTarget.x;
            double targetY = safeTarget.y;
            targetZ = safeTarget.z;

            double midX = (icy.getX() + targetX) * 0.5;
            double midZ = (icy.getZ() + targetZ) * 0.5;
            double midClearY = icy.findClearHoverY(icy.level(), midX, desiredY, midZ);
            if (icy.isCollisionFreeAt(icy.level(), targetX, midClearY, targetZ) && midClearY > targetY) {
                targetY = midClearY;
            }

            double distToTargetSq = icy.distanceToSqr(targetX, targetY, targetZ);
            if (distToTargetSq > 0.30D || Math.abs(icy.getY() - targetY) > 0.25D) {
                icy.getMoveControl().setWantedPosition(targetX, targetY, targetZ, speedMod);
            }

            // When idle, gently face owner's look direction or owner
            if (combatTarget == null) {
                icy.getLookControl().setLookAt(owner, 15.0F, 15.0F);
            }
        }
    }

    // ==================== Ranged Ice Bolt Attack Goal (No Melee) ====================

    private static class IcyRangedAttackGoal extends Goal {
        private final IcyEntity icy;
        private int cooldownTicks = 0;

        IcyRangedAttackGoal(IcyEntity icy) {
            this.icy = icy;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return icy.getOwnerUUID() != null && icy.getOwner() != null;
        }

        @Override
        public boolean canContinueToUse() {
            return canUse();
        }

        @Override
        public void tick() {
            if (this.cooldownTicks > 0) {
                this.cooldownTicks--;
            }

            LivingEntity owner = icy.getOwner();
            if (owner == null || owner.level() != icy.level()) {
                icy.setTarget(null);
                return;
            }

            // Re-validate or acquire target within 16-block range & near owner
            LivingEntity current = icy.getTarget();
            if (!icy.isValidCombatTarget(current, owner)) {
                current = icy.selectTargetForOwner(owner);
                icy.setTarget(current);
            } else if (icy.tickCount % 10 == 0) {
                // Allow higher-priority threat (e.g. mob actively hitting owner) to preempt
                LivingEntity better = icy.selectTargetForOwner(owner);
                if (better != null) {
                    current = better;
                    icy.setTarget(current);
                }
            }

            if (current == null) {
                return;
            }

            icy.getLookControl().setLookAt(current, 35.0F, 35.0F);
            double dx = current.getX() - icy.getX();
            double dz = current.getZ() - icy.getZ();
            float targetYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            icy.setYRot(Mth.rotLerp(0.35F, icy.getYRot(), targetYaw));
            icy.yBodyRot = icy.getYRot();

            if (this.cooldownTicks <= 0 && icy.distanceToSqr(current) <= ATTACK_RANGE * ATTACK_RANGE) {
                fireHomingIceBolt(current);
                this.cooldownTicks = ATTACK_COOLDOWN_TICKS;
            }
        }

        private void fireHomingIceBolt(LivingEntity target) {
            if (!(icy.level() instanceof ServerLevel serverLevel)) {
                return;
            }

            Vec3 spawnPos = new Vec3(icy.getX(), icy.getY() + icy.getBbHeight() * 0.55, icy.getZ());
            Vec3 targetCenter = new Vec3(target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
            Vec3 dir = targetCenter.subtract(spawnPos);

            IcyBoltEntity bolt = new IcyBoltEntity(serverLevel, icy, icy.getOwnerUUID());
            bolt.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            bolt.setTarget(target);
            bolt.setDamage(IcyBoltEntity.BASE_DAMAGE);
            bolt.setHomingDelayTicks(0);
            bolt.launchInDirection(dir, IcyBoltEntity.DEFAULT_SPEED);
            serverLevel.addFreshEntity(bolt);

            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, spawnPos.x, spawnPos.y, spawnPos.z, 5, 0.15, 0.15, 0.15, 0.04);
            serverLevel.playSound(null, spawnPos.x, spawnPos.y, spawnPos.z,
                    com.sakurarina.sakuramemorial.sound.ModSounds.ICY_BOLT_CAST.get(), SoundSource.NEUTRAL, 0.72F, 1.0F);

            // Cryo-Soul synergy: schedule follow-up ice bolt 6 ticks (0.3s) later if >= 5,000 AE available
            ServerPlayer owner = icy.getServerOwner();
            if (owner != null && CuriosBridge.hasCryoSoulEnergy(owner, CuriosBridge.DOUBLE_BOLT_ENERGY_COST)) {
                icy.scheduleDoubleBolt(target.getUUID(), dir);
            }
        }
    }
}
