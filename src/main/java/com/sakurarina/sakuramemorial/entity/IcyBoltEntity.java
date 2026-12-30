package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.CryoSaberItem;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Homing Ice Qi Bolt (追蹤冰氣彈) fired by {@link IcyEntity}.
 * <ul>
 *     <li>Deals {@value #BASE_DAMAGE} freezing damage ({@link DamageTypes#FREEZE}).</li>
 *     <li>Smoothly tracks valid targets; can NEVER hit Icy's master.</li>
 *     <li>Tagged in {@code #sakuramemorial:ice_projectiles} so hitting an Icy heals her instead of deflecting.</li>
 * </ul>
 */
public class IcyBoltEntity extends Projectile {

    public static final float BASE_DAMAGE = 14.0F;
    public static final double DEFAULT_SPEED = 0.85D;
    private static final int MAX_LIFETIME_TICKS = 80;
    private static final double HOMING_TURN_RATE = 0.24D;
    private static final double AUTO_ACQUIRE_RANGE = 12.0D;

    private static final DustParticleOptions ICE_TRAIL_CYAN =
            new DustParticleOptions(new Vector3f(0.32F, 0.88F, 1.00F), 0.95F);
    private static final DustParticleOptions ICE_TRAIL_WHITE =
            new DustParticleOptions(new Vector3f(0.84F, 0.96F, 1.00F), 0.75F);

    @Nullable
    private UUID masterUUID;
    @Nullable
    private UUID targetUUID;
    @Nullable
    private Entity cachedTarget;
    private int homingDelayTicks;
    private boolean homingEnabled = true;
    private float damage = BASE_DAMAGE;

    public IcyBoltEntity(EntityType<? extends IcyBoltEntity> entityType, Level level) {
        super(entityType, level);
        this.setNoGravity(true);
    }

    public IcyBoltEntity(Level level, LivingEntity shooter, @Nullable UUID masterUUID) {
        this(ModEntities.ICY_BOLT.get(), level);
        this.setOwner(shooter);
        this.masterUUID = masterUUID;
    }

    public void setMasterUUID(@Nullable UUID masterUUID) {
        this.masterUUID = masterUUID;
    }

    @Nullable
    public UUID getMasterUUID() {
        return this.masterUUID;
    }

    public void setTarget(@Nullable Entity target) {
        this.cachedTarget = target;
        this.targetUUID = target != null ? target.getUUID() : null;
    }

    public void setHomingDelayTicks(int delayTicks) {
        this.homingDelayTicks = Math.max(0, delayTicks);
    }

    public void setHomingEnabled(boolean enabled) {
        this.homingEnabled = enabled;
    }

    public boolean isHomingEnabled() {
        return this.homingEnabled;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    public float getDamage() {
        return this.damage;
    }

    public void launchInDirection(Vec3 direction, double speed) {
        Vec3 dir = direction.lengthSqr() > 1.0e-6 ? direction.normalize() : new Vec3(0.0, 0.0, 1.0);
        this.setDeltaMovement(dir.scale(speed));
        this.hasImpulse = true;
        syncRotationToVelocity();
    }

    private void syncRotationToVelocity() {
        Vec3 vel = this.getDeltaMovement();
        double horiz = vel.horizontalDistance();
        if (horiz > 1.0e-4 || Math.abs(vel.y) > 1.0e-4) {
            this.setYRot((float) (Math.atan2(vel.x, vel.z) * (180.0 / Math.PI)));
            this.setXRot((float) (Math.atan2(vel.y, horiz) * (180.0 / Math.PI)));
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0 * 128.0;
    }

    private boolean isMaster(@Nullable Entity entity) {
        return entity != null && this.masterUUID != null && this.masterUUID.equals(entity.getUUID());
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        if (isMaster(target)) {
            return false;
        }
        Entity owner = this.getOwner();
        if (owner != null && target == owner) {
            return false;
        }
        return true;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide) {
            if (this.tickCount > MAX_LIFETIME_TICKS) {
                this.discard();
                return;
            }
            if (this.homingEnabled && this.tickCount >= this.homingDelayTicks) {
                updateHomingSteering();
            }
        }

        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hitResult.getType() != HitResult.Type.MISS && !EventHooks.onProjectileImpact(this, hitResult)) {
            this.hitTargetOrDeflectSelf(hitResult);
        }

        if (this.isRemoved()) {
            return;
        }

        Vec3 vel = this.getDeltaMovement();
        this.setPos(this.getX() + vel.x, this.getY() + vel.y, this.getZ() + vel.z);
        this.updateRotation();
        this.checkInsideBlocks();

        if (this.level().isClientSide) {
            spawnClientTrailParticles();
        }
    }

    private void updateHomingSteering() {
        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        LivingEntity target = resolveHomingTarget(serverLevel);
        if (target == null) {
            return;
        }

        Vec3 currentVel = this.getDeltaMovement();
        double speed = currentVel.length();
        if (speed < 0.25) {
            speed = DEFAULT_SPEED;
        }

        Vec3 targetCenter = target.position().add(0.0, target.getBbHeight() * 0.5, 0.0);
        Vec3 toTarget = targetCenter.subtract(this.position());
        if (toTarget.lengthSqr() < 1.0e-6) {
            return;
        }

        Vec3 desiredDir = toTarget.normalize();
        Vec3 currentDir = currentVel.lengthSqr() > 1.0e-6 ? currentVel.normalize() : desiredDir;
        Vec3 blended = currentDir.lerp(desiredDir, HOMING_TURN_RATE);
        if (blended.lengthSqr() > 1.0e-6) {
            this.setDeltaMovement(blended.normalize().scale(speed));
            this.hasImpulse = true;
            this.hurtMarked = true;
        }
    }

    @Nullable
    private LivingEntity resolveHomingTarget(ServerLevel serverLevel) {
        if (this.cachedTarget instanceof LivingEntity living && isValidHomingTarget(living)) {
            return living;
        }
        if (this.targetUUID != null) {
            Entity found = serverLevel.getEntity(this.targetUUID);
            if (found instanceof LivingEntity living && isValidHomingTarget(living)) {
                this.cachedTarget = living;
                return living;
            }
            this.targetUUID = null;
            this.cachedTarget = null;
        }

        // Auto-acquire nearest hostile target (for exit barrage bolts or if previous target died)
        AABB box = this.getBoundingBox().inflate(AUTO_ACQUIRE_RANGE);
        List<LivingEntity> candidates = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                box,
                this::isValidAutoAcquireTarget
        );
        if (candidates.isEmpty()) {
            return null;
        }
        LivingEntity nearest = candidates.stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(this)))
                .orElse(null);
        if (nearest != null) {
            this.setTarget(nearest);
        }
        return nearest;
    }

    private boolean isValidHomingTarget(LivingEntity target) {
        if (!target.isAlive() || target.isRemoved() || target.level() != this.level()) {
            return false;
        }
        if (isMaster(target) || target == this.getOwner()) {
            return false;
        }
        if (target instanceof Player player && (player.isCreative() || player.isSpectator())) {
            return false;
        }
        return target.distanceToSqr(this) <= 28.0 * 28.0;
    }

    private boolean isValidAutoAcquireTarget(LivingEntity target) {
        if (!isValidHomingTarget(target)) {
            return false;
        }
        if (target instanceof IcyEntity) {
            return false;
        }
        if (this.masterUUID != null && target instanceof OwnableEntity ownable
                && this.masterUUID.equals(ownable.getOwnerUUID())) {
            return false;
        }
        if (!(target instanceof Enemy)) {
            return false;
        }
        if (target instanceof NeutralMob neutral && !neutral.isAngry()) {
            return false;
        }
        return true;
    }

    private void spawnClientTrailParticles() {
        if (com.sakurarina.sakuramemorial.config.SakuraClientConfig.getParticleDensityMultiplier() <= 0.0) {
            return;
        }
        Vec3 pos = this.position();
        Vec3 vel = this.getDeltaMovement();
        int mainCount = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                .scaleParticleCount(1, this.random);
        for (int i = 0; i < mainCount; i++) {
            this.level().addParticle(ICE_TRAIL_CYAN, pos.x, pos.y, pos.z, -vel.x * 0.08, -vel.y * 0.08, -vel.z * 0.08);
        }
        if (this.tickCount % 2 == 0) {
            int subCount = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                    .scaleParticleCount(1, this.random);
            for (int i = 0; i < subCount; i++) {
                this.level().addParticle(ParticleTypes.SNOWFLAKE, pos.x, pos.y, pos.z,
                        (this.random.nextDouble() - 0.5) * 0.04,
                        (this.random.nextDouble() - 0.5) * 0.04,
                        (this.random.nextDouble() - 0.5) * 0.04);
                this.level().addParticle(ICE_TRAIL_WHITE,
                        pos.x - vel.x * 0.35, pos.y - vel.y * 0.35, pos.z - vel.z * 0.35,
                        0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        if (isMaster(target)) {
            return;
        }

        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            Entity cause = this.getOwner() != null ? this.getOwner() : this;
            DamageSource frostSource = new DamageSource(
                    serverLevel.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(DamageTypes.FREEZE),
                    this,
                    cause
            );
            boolean hurt = target.hurt(frostSource, this.damage);
            if (hurt && target instanceof LivingEntity living && !(living instanceof IcyEntity) && living.isAlive()) {
                boolean skipQueenFreeze = living instanceof QueenOfHeartsEntity
                        && this.getOwner() instanceof net.minecraft.world.entity.player.Player ownerPlayer
                        && (ownerPlayer.isCreative() || ownerPlayer.isSpectator());
                if (!skipQueenFreeze) {
                    CryoSaberItem.applyPowderSnowFreeze(serverLevel, living, 60);
                }
            }
            spawnImpactEffects(serverLevel, result.getLocation());
            this.discard();
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            spawnImpactEffects(serverLevel, result.getLocation());
            this.discard();
        }
    }

    private void spawnImpactEffects(ServerLevel serverLevel, Vec3 loc) {
        serverLevel.sendParticles(ICE_TRAIL_CYAN, loc.x, loc.y, loc.z, 8, 0.18, 0.18, 0.18, 0.0);
        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, loc.x, loc.y, loc.z, 6, 0.2, 0.2, 0.2, 0.05);
        serverLevel.playSound(null, loc.x, loc.y, loc.z,
                SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 0.35F, 1.75F);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.masterUUID != null) {
            compound.putUUID("Master", this.masterUUID);
        }
        if (this.targetUUID != null) {
            compound.putUUID("Target", this.targetUUID);
        }
        compound.putInt("HomingDelay", this.homingDelayTicks);
        compound.putBoolean("HomingEnabled", this.homingEnabled);
        compound.putFloat("Damage", this.damage);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.masterUUID = compound.hasUUID("Master") ? compound.getUUID("Master") : null;
        this.targetUUID = compound.hasUUID("Target") ? compound.getUUID("Target") : null;
        this.cachedTarget = null;
        this.homingDelayTicks = compound.getInt("HomingDelay");
        this.homingEnabled = !compound.contains("HomingEnabled") || compound.getBoolean("HomingEnabled");
        if (compound.contains("Damage")) {
            this.damage = compound.getFloat("Damage");
        }
    }
}
