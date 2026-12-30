package com.sakurarina.sakuramemorial.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;

/**
 * Homing wall-passing razor playing card projectile fired by {@link QueenOfHeartsEntity}.
 * Tracks both grounded and airborne/phasing players and delivers high-frequency AE-draining hits.
 */
public class QueenCardProjectileEntity extends Projectile {

    private static final EntityDataAccessor<Integer> DATA_SUIT =
            SynchedEntityData.defineId(QueenCardProjectileEntity.class, EntityDataSerializers.INT);

    private static final DustParticleOptions TRAIL_CRIMSON =
            new DustParticleOptions(new Vector3f(0.95F, 0.16F, 0.34F), 0.9F);
    private static final DustParticleOptions TRAIL_GOLD =
            new DustParticleOptions(new Vector3f(0.98F, 0.80F, 0.28F), 0.7F);

    private static final int MAX_LIFETIME_TICKS = 110;
    private static final double HOMING_TURN_RATE = 0.14D;

    @Nullable
    private UUID targetUuid;
    private float damage = 5.5F;
    private double armorPowerDrainPct = 0.015D;

    public QueenCardProjectileEntity(EntityType<? extends QueenCardProjectileEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.noPhysics = true;
    }

    public QueenCardProjectileEntity(Level level, LivingEntity shooter, int suit) {
        this(ModEntities.QUEEN_CARD_PROJECTILE.get(), level);
        this.setOwner(shooter);
        setSuit(suit);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_SUIT, 0);
    }

    public int getSuit() {
        return this.entityData.get(DATA_SUIT);
    }

    public void setSuit(int suit) {
        this.entityData.set(DATA_SUIT, Math.floorMod(suit, 4));
    }

    public void setTarget(@Nullable Entity target) {
        this.targetUuid = target != null ? target.getUUID() : null;
    }

    public void configure(float damage, double armorPowerDrainPct) {
        this.damage = damage;
        this.armorPowerDrainPct = armorPowerDrainPct;
    }

    public void launch(Vec3 direction, double speed) {
        Vec3 dir = direction.lengthSqr() > 1.0e-6 ? direction.normalize() : new Vec3(0.0, 0.0, 1.0);
        this.setDeltaMovement(dir.scale(speed));
        this.hasImpulse = true;
        syncRotation();
    }

    private void syncRotation() {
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
    public boolean isNoGravity() {
        return true;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    public void tick() {
        super.tick();
        this.noPhysics = true;

        if (!this.level().isClientSide && this.level() instanceof ServerLevel sl) {
            if (this.tickCount > MAX_LIFETIME_TICKS) {
                this.discard();
                return;
            }
            if (this.targetUuid != null && this.tickCount >= 4) {
                Entity found = sl.getEntity(this.targetUuid);
                if (found instanceof ServerPlayer sp && sp.isAlive() && !sp.isCreative() && !sp.isSpectator()) {
                    Vec3 targetCenter = sp.position().add(0.0, sp.getBbHeight() * 0.55, 0.0);
                    Vec3 toTarget = targetCenter.subtract(this.position());
                    if (toTarget.lengthSqr() > 1.0e-5) {
                        Vec3 vel = this.getDeltaMovement();
                        double speed = Math.max(0.55D, vel.length());
                        Vec3 curDir = vel.lengthSqr() > 1.0e-5 ? vel.normalize() : toTarget.normalize();
                        Vec3 blended = curDir.lerp(toTarget.normalize(), HOMING_TURN_RATE);
                        if (blended.lengthSqr() > 1.0e-5) {
                            this.setDeltaMovement(blended.normalize().scale(speed));
                            this.hurtMarked = true;
                        }
                    }
                }
            }

            // Check direct hit against survival players (passes cleanly through walls & pillars)
            Vec3 vel = this.getDeltaMovement();
            AABB sweep = this.getBoundingBox().expandTowards(vel).inflate(0.55D);
            List<ServerPlayer> hits = sl.getEntitiesOfClass(ServerPlayer.class, sweep,
                    p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
            if (!hits.isEmpty()) {
                ServerPlayer target = hits.get(0);
                Entity owner = this.getOwner();
                QueenOfHeartsEntity.dealHighFreqRoyalDamage(
                        sl, target, owner != null ? owner : this, this.damage, this.armorPowerDrainPct);
                sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                        target.getX(), target.getY() + 1.0, target.getZ(), 8, 0.25, 0.35, 0.25, 0.05);
                this.discard();
                return;
            }
        }

        Vec3 vel = this.getDeltaMovement();
        this.setPos(this.getX() + vel.x, this.getY() + vel.y, this.getZ() + vel.z);
        syncRotation();

        if (this.level().isClientSide) {
            this.level().addParticle(
                    (this.tickCount & 1) == 0 ? TRAIL_CRIMSON : TRAIL_GOLD,
                    this.getX(), this.getY() + 0.15, this.getZ(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Suit", getSuit());
        tag.putFloat("Damage", this.damage);
        tag.putDouble("PowerDrainPct", this.armorPowerDrainPct);
        if (this.targetUuid != null) {
            tag.putUUID("Target", this.targetUuid);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSuit(tag.getInt("Suit"));
        if (tag.contains("Damage")) {
            this.damage = tag.getFloat("Damage");
        }
        if (tag.contains("PowerDrainPct")) {
            this.armorPowerDrainPct = tag.getDouble("PowerDrainPct");
        }
        this.targetUuid = tag.hasUUID("Target") ? tag.getUUID("Target") : null;
    }
}
