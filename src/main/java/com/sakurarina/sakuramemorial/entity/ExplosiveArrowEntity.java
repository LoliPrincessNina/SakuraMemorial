package com.sakurarina.sakuramemorial.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;

/**
 * Explosive Arrow (爆炸箭) — Aurora Bow's short right-click skill projectile.
 * <ul>
 *     <li>30 ± 5 direct hit damage + fixed 50 explosion damage (with vanilla-style distance falloff, radius 4.5).</li>
 *     <li>Does not support Piercing.</li>
 *     <li>Sticks to hit block or living entity (following the target), then detonates after 2 ~ 4 seconds (40 ~ 80 ticks).</li>
 *     <li>Explosion never breaks blocks and never damages/knocks back the shooter or the shooter's Icy.</li>
 *     <li>Cyan-blue shaft with orange arrowhead and orange trail particles.</li>
 * </ul>
 */
public class ExplosiveArrowEntity extends AuroraArrowEntity {

    public static final double EXPLOSION_RADIUS = 4.5;
    public static final float EXPLOSION_MAX_DAMAGE = 50.0F;
    private static final int MIN_FUSE_TICKS = 40; // 2.0 seconds
    private static final int MAX_FUSE_TICKS = 80; // 4.0 seconds

    private static final DustParticleOptions ORANGE_TRAIL =
            new DustParticleOptions(new Vector3f(1.00F, 0.55F, 0.10F), 0.95F);

    private static final EntityDataAccessor<Boolean> DATA_ARMED =
            SynchedEntityData.defineId(ExplosiveArrowEntity.class, EntityDataSerializers.BOOLEAN);

    private int fuseTicks = -1;
    @Nullable
    private UUID attachedEntityUuid;
    private Vec3 attachedOffset = Vec3.ZERO;

    public ExplosiveArrowEntity(EntityType<? extends ExplosiveArrowEntity> type, Level level) {
        super(type, level);
        this.maxLifeTicks = 300;
    }

    public ExplosiveArrowEntity(LivingEntity owner, Level level, @Nullable ItemStack firedFromWeapon) {
        super(ModEntities.EXPLOSIVE_ARROW.get(), owner, level, firedFromWeapon);
        this.maxLifeTicks = 300;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ARMED, false);
    }

    public boolean isArmed() {
        return this.entityData.get(DATA_ARMED);
    }

    private void armFuse() {
        if (this.fuseTicks < 0) {
            this.fuseTicks = MIN_FUSE_TICKS + this.random.nextInt(MAX_FUSE_TICKS - MIN_FUSE_TICKS + 1);
            this.entityData.set(DATA_ARMED, true);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 0.75F, 1.35F);
        }
    }

    @Override
    protected @Nullable ParticleOptions getTrailParticle() {
        return ORANGE_TRAIL;
    }

    @Override
    protected boolean shouldSpawnTrail() {
        return !this.inGround && !isArmed();
    }

    @Override
    public void tick() {
        if (isArmed()) {
            this.lifeTicks++;
            if (this.level().isClientSide) {
                if (this.tickCount % 3 == 0) {
                    int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                            .scaleParticleCount(1, this.random);
                    for (int i = 0; i < count; i++) {
                        this.level().addParticle(ORANGE_TRAIL, this.getX(), this.getY() + 0.1, this.getZ(), 0.0, 0.04, 0.0);
                        this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY() + 0.1, this.getZ(), 0.0, 0.02, 0.0);
                    }
                }
                return;
            }

            // Follow attached entity if still alive; if it dies/despawns, stay in place and keep counting down
            if (this.attachedEntityUuid != null && this.level() instanceof ServerLevel serverLevel) {
                Entity target = serverLevel.getEntity(this.attachedEntityUuid);
                if (target != null && target.isAlive() && !target.isRemoved()) {
                    Vec3 followPos = target.position().add(this.attachedOffset);
                    this.setPos(followPos.x, followPos.y, followPos.z);
                    this.setDeltaMovement(Vec3.ZERO);
                } else {
                    this.attachedEntityUuid = null;
                }
            }

            if (this.fuseTicks > 0) {
                this.fuseTicks--;
            }
            if (this.fuseTicks <= 0) {
                detonate();
            }
            return;
        }

        super.tick();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (isArmed()) {
            return;
        }
        Entity target = result.getEntity();
        if (isProtectedFromOwner(this.getOwner(), target)) {
            return;
        }
        if (this.level().isClientSide) {
            return;
        }

        // Explosive Arrow ignores Piercing: deals direct damage and attaches to the target
        this.hitEntityIds.add(target.getUUID());
        applyArrowHit(target);

        this.attachedEntityUuid = target.getUUID();
        this.attachedOffset = result.getLocation().subtract(target.position());
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        this.inGround = false;
        armFuse();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide) {
            armFuse();
        }
    }

    private void detonate() {
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 center = this.position();
            Entity owner = this.getOwner();

            serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, center.x, center.y, center.z, 1, 0.0, 0.0, 0.0, 0.0);
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 8, 1.2, 1.2, 1.2, 0.0);
            serverLevel.sendParticles(ORANGE_TRAIL, center.x, center.y, center.z, 28, 1.5, 1.5, 1.5, 0.0);
            serverLevel.playSound(null, center.x, center.y, center.z,
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.2F,
                    0.9F + this.random.nextFloat() * 0.2F);

            AABB area = new AABB(center, center).inflate(EXPLOSION_RADIUS);
            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(LivingEntity.class, area,
                    e -> e.isAlive() && !e.isRemoved() && !isProtectedFromOwner(owner, e));

            DamageSource explosionSource = serverLevel.damageSources().explosion(this, owner);

            for (LivingEntity target : targets) {
                Vec3 targetCenter = target.getBoundingBox().getCenter();
                double dist = targetCenter.distanceTo(center);
                if (dist > EXPLOSION_RADIUS) {
                    continue;
                }
                // Vanilla-style distance falloff (no ±5 random fluctuation, no block destruction)
                double falloff = 1.0 - (dist / EXPLOSION_RADIUS);
                float damage = (float) (EXPLOSION_MAX_DAMAGE * falloff);
                if (damage <= 0.0F) {
                    continue;
                }
                target.invulnerableTime = 0;
                target.hurt(explosionSource, damage);

                Vec3 knockDir = targetCenter.subtract(center);
                if (knockDir.lengthSqr() > 1.0e-4) {
                    Vec3 push = knockDir.normalize().scale(falloff * 1.15);
                    target.push(push.x, Math.max(0.15, push.y + 0.25 * falloff), push.z);
                    target.hurtMarked = true;
                }
            }
        }
        this.discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AuroraFuseTicks", this.fuseTicks);
        tag.putBoolean("AuroraArmed", isArmed());
        if (this.attachedEntityUuid != null) {
            tag.putUUID("AuroraAttachedEntity", this.attachedEntityUuid);
            tag.putDouble("AuroraAttachedOffX", this.attachedOffset.x);
            tag.putDouble("AuroraAttachedOffY", this.attachedOffset.y);
            tag.putDouble("AuroraAttachedOffZ", this.attachedOffset.z);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.fuseTicks = tag.contains("AuroraFuseTicks") ? tag.getInt("AuroraFuseTicks") : -1;
        this.entityData.set(DATA_ARMED, tag.getBoolean("AuroraArmed"));
        if (tag.hasUUID("AuroraAttachedEntity")) {
            this.attachedEntityUuid = tag.getUUID("AuroraAttachedEntity");
            this.attachedOffset = new Vec3(
                    tag.getDouble("AuroraAttachedOffX"),
                    tag.getDouble("AuroraAttachedOffY"),
                    tag.getDouble("AuroraAttachedOffZ")
            );
        }
    }
}
