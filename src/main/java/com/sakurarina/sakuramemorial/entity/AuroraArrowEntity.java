package com.sakurarina.sakuramemorial.entity;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Shared base class for all four Aurora Bow projectile entities.
 * <ul>
 *     <li>Never hits or damages the shooter or the shooter's summoned {@link IcyEntity}.</li>
 *     <li>Applies exact base damage (with optional ±5 random fluctuation), Power, Punch, Flame, and Piercing.</li>
 *     <li>Cannot be picked up by players and automatically despawns after its maximum lifetime.</li>
 * </ul>
 */
public abstract class AuroraArrowEntity extends AbstractArrow {

    protected int lifeTicks = 0;
    protected int maxLifeTicks = 200;
    protected double auroraBaseDamage = 30.0;
    protected boolean fluctuateDamage = true;
    protected int powerLevel = 0;
    protected int punchLevel = 0;
    protected boolean flameEnabled = false;
    protected int auroraPierceLevel = 0;

    protected final Set<UUID> hitEntityIds = new HashSet<>();

    protected AuroraArrowEntity(EntityType<? extends AuroraArrowEntity> type, Level level) {
        super(type, level);
        this.pickup = Pickup.DISALLOWED;
    }

    protected AuroraArrowEntity(
            EntityType<? extends AuroraArrowEntity> type,
            LivingEntity owner,
            Level level,
            @Nullable ItemStack firedFromWeapon
    ) {
        super(type, owner, level, new ItemStack(Items.ARROW), firedFromWeapon);
        this.pickup = Pickup.DISALLOWED;
    }

    protected AuroraArrowEntity(
            EntityType<? extends AuroraArrowEntity> type,
            double x,
            double y,
            double z,
            Level level,
            @Nullable ItemStack firedFromWeapon
    ) {
        super(type, x, y, z, level, new ItemStack(Items.ARROW), firedFromWeapon);
        this.pickup = Pickup.DISALLOWED;
    }

    public void configureCombat(
            double baseDamage,
            boolean fluctuate,
            int powerLevel,
            int punchLevel,
            boolean flame,
            int pierceLevel
    ) {
        this.auroraBaseDamage = baseDamage;
        this.fluctuateDamage = fluctuate;
        this.powerLevel = Math.max(0, powerLevel);
        this.punchLevel = Math.max(0, punchLevel);
        this.flameEnabled = flame;
        this.auroraPierceLevel = Math.max(0, pierceLevel);
        if (flame) {
            this.igniteForSeconds(100);
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(Items.ARROW);
    }

    /**
     * Returns true if {@code target} is the shooter or the shooter's summoned Icy companion.
     */
    public static boolean isProtectedFromOwner(@Nullable Entity owner, @Nullable Entity target) {
        if (owner == null || target == null) {
            return false;
        }
        if (target == owner) {
            return true;
        }
        return target instanceof IcyEntity icy && icy.isOwnedBy(owner);
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (isProtectedFromOwner(this.getOwner(), target)) {
            return false;
        }
        if (this.hitEntityIds.contains(target.getUUID())) {
            return false;
        }
        return super.canHitEntity(target);
    }

    @Nullable
    protected ParticleOptions getTrailParticle() {
        return null;
    }

    protected boolean shouldSpawnTrail() {
        return !this.inGround;
    }

    @Override
    public void tick() {
        super.tick();
        this.lifeTicks++;

        if (this.level().isClientSide) {
            ParticleOptions trail = getTrailParticle();
            if (trail != null && shouldSpawnTrail()) {
                int count = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                        .scaleParticleCount(2, this.random);
                if (count > 0) {
                    Vec3 vel = this.getDeltaMovement();
                    for (int i = 0; i < count; i++) {
                        double frac = count == 1 ? 0.0 : (double) i / (double) (count - 1) * 0.25;
                        double px = this.getX() - vel.x * frac;
                        double py = this.getY() - vel.y * frac;
                        double pz = this.getZ() - vel.z * frac;
                        this.level().addParticle(trail, px, py, pz, 0.0, 0.0, 0.0);
                    }
                }
            }
        } else {
            if (this.lifeTicks >= this.maxLifeTicks || (this.inGround && this.inGroundTime >= 40)) {
                this.discard();
            }
        }
    }

    protected float computeHitDamage() {
        double dmg = this.auroraBaseDamage;
        if (this.fluctuateDamage) {
            // Uniform random fluctuation in [-5, +5]
            dmg += (this.random.nextDouble() * 10.0) - 5.0;
        }
        if (this.powerLevel > 0) {
            // Mirrors vanilla Power enchantment scaling (+25% * (level + 1))
            dmg *= (1.0 + 0.25 * (this.powerLevel + 1));
        }
        return (float) Math.max(1.0, dmg);
    }

    /**
     * Against {@link QueenOfHeartsEntity}, enchantments above Level 10 are treated as Level 10.
     */
    protected float computeHitDamageFor(@Nullable Entity target) {
        float dmg = computeHitDamage();
        if (target instanceof QueenOfHeartsEntity && this.powerLevel > 10) {
            double rawScale = 1.0 + 0.25 * (this.powerLevel + 1);
            double capScale = 1.0 + 0.25 * (10 + 1);
            dmg = (float) Math.max(1.0, dmg * (capScale / rawScale));
        }
        return dmg;
    }

    protected boolean applyArrowHit(Entity target) {
        if (isProtectedFromOwner(this.getOwner(), target)) {
            return false;
        }
        Entity owner = this.getOwner();
        DamageSource source = this.damageSources().arrow(this, owner != null ? owner : this);
        float damage = computeHitDamageFor(target);

        int prevFireTicks = target.getRemainingFireTicks();
        if (this.flameEnabled || this.isOnFire()) {
            target.igniteForSeconds(5);
        }

        // Reset invulnerability frames so rapid multi-arrow skills (Multishot, Sky Arrow, Rebound)
        // register every individual arrow impact cleanly.
        target.invulnerableTime = 0;
        boolean hurt = target.hurt(source, damage);
        if (hurt) {
            if (target instanceof LivingEntity living) {
                int effPunch = target instanceof QueenOfHeartsEntity
                        ? Math.min(this.punchLevel, 10)
                        : this.punchLevel;
                if (effPunch > 0) {
                    Vec3 horiz = this.getDeltaMovement().multiply(1.0, 0.0, 1.0);
                    if (horiz.lengthSqr() > 1.0e-4) {
                        Vec3 push = horiz.normalize().scale(effPunch * 0.6);
                        living.push(push.x, 0.1, push.z);
                        living.hurtMarked = true;
                    }
                }
                this.doPostHurtEffects(living);
            }
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ARROW_HIT, SoundSource.PLAYERS, 1.0F,
                    1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
        } else {
            target.setRemainingFireTicks(prevFireTicks);
        }
        return hurt;
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        Entity target = result.getEntity();
        if (isProtectedFromOwner(this.getOwner(), target)) {
            return;
        }
        if (this.level().isClientSide) {
            return;
        }

        this.hitEntityIds.add(target.getUUID());
        applyArrowHit(target);

        if (this.hitEntityIds.size() > this.auroraPierceLevel) {
            this.discard();
        }
    }

    protected void syncRotationToVelocity(Vec3 vel) {
        double horizLen = vel.horizontalDistance();
        if (horizLen > 1.0e-5 || Math.abs(vel.y) > 1.0e-5) {
            this.setYRot((float) (Mth.atan2(vel.x, vel.z) * (180.0 / Math.PI)));
            this.setXRot((float) (Mth.atan2(vel.y, horizLen) * (180.0 / Math.PI)));
            this.yRotO = this.getYRot();
            this.xRotO = this.getXRot();
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AuroraLifeTicks", this.lifeTicks);
        tag.putInt("AuroraMaxLifeTicks", this.maxLifeTicks);
        tag.putDouble("AuroraBaseDamage", this.auroraBaseDamage);
        tag.putBoolean("AuroraFluctuate", this.fluctuateDamage);
        tag.putInt("AuroraPower", this.powerLevel);
        tag.putInt("AuroraPunch", this.punchLevel);
        tag.putBoolean("AuroraFlame", this.flameEnabled);
        tag.putInt("AuroraPierce", this.auroraPierceLevel);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.lifeTicks = tag.getInt("AuroraLifeTicks");
        if (tag.contains("AuroraMaxLifeTicks")) {
            this.maxLifeTicks = tag.getInt("AuroraMaxLifeTicks");
        }
        if (tag.contains("AuroraBaseDamage")) {
            this.auroraBaseDamage = tag.getDouble("AuroraBaseDamage");
        }
        if (tag.contains("AuroraFluctuate")) {
            this.fluctuateDamage = tag.getBoolean("AuroraFluctuate");
        }
        this.powerLevel = tag.getInt("AuroraPower");
        this.punchLevel = tag.getInt("AuroraPunch");
        this.flameEnabled = tag.getBoolean("AuroraFlame");
        this.auroraPierceLevel = tag.getInt("AuroraPierce");
        this.pickup = Pickup.DISALLOWED;
    }
}
