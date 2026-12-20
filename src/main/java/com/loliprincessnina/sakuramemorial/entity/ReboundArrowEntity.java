package com.loliprincessnina.sakuramemorial.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Rebound Arrow (反冲箭) — Aurora Bow's sneak + right-click skill projectile.
 * <ul>
 *     <li>No gravity; pierces entities natively (unaffected by Piercing enchantment).</li>
 *     <li>Reflects off blocks along the surface normal {@code v' = v - 2(v·n)n} up to 10 times,
 *         nudging 0.05 blocks along the normal and clearing its hit-entity set after each bounce.</li>
 *     <li>30 ± 5 direct damage (scales with Power/Punch/Flame).</li>
 *     <li>Cyan-blue shaft with yellow arrowhead and yellow trail particles.</li>
 * </ul>
 */
public class ReboundArrowEntity extends AuroraArrowEntity {

    public static final int MAX_BOUNCES = 10;
    private static final double NORMAL_NUDGE = 0.05;

    private static final DustParticleOptions YELLOW_TRAIL =
            new DustParticleOptions(new Vector3f(1.00F, 0.90F, 0.20F), 0.95F);

    private int bounces = 0;

    public ReboundArrowEntity(EntityType<? extends ReboundArrowEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.maxLifeTicks = 240;
    }

    public ReboundArrowEntity(LivingEntity owner, Level level, @Nullable ItemStack firedFromWeapon) {
        super(ModEntities.REBOUND_ARROW.get(), owner, level, firedFromWeapon);
        this.setNoGravity(true);
        this.maxLifeTicks = 240;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    protected @Nullable ParticleOptions getTrailParticle() {
        return YELLOW_TRAIL;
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

        // Rebound Arrow always pierces entities without stopping; hitEntityIds is cleared on each bounce
        this.hitEntityIds.add(target.getUUID());
        applyArrowHit(target);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (this.level().isClientSide) {
            return;
        }

        if (this.bounces >= MAX_BOUNCES) {
            this.discard();
            return;
        }

        Vec3 vel = this.getDeltaMovement();
        if (vel.lengthSqr() < 1.0e-6) {
            this.discard();
            return;
        }

        Vec3 normal = Vec3.atLowerCornerOf(result.getDirection().getNormal());
        double dot = vel.dot(normal);
        Vec3 reflected = vel.subtract(normal.scale(2.0 * dot));

        Vec3 nudgedPos = result.getLocation().add(normal.scale(NORMAL_NUDGE));
        this.setPos(nudgedPos.x, nudgedPos.y, nudgedPos.z);
        this.setDeltaMovement(reflected);
        syncRotationToVelocity(reflected);
        this.hasImpulse = true;
        this.inGround = false;

        this.bounces++;
        this.hitEntityIds.clear();

        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(YELLOW_TRAIL, nudgedPos.x, nudgedPos.y, nudgedPos.z,
                    6, 0.12, 0.12, 0.12, 0.0);
        }
        this.level().playSound(null, nudgedPos.x, nudgedPos.y, nudgedPos.z,
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F,
                1.1F + this.bounces * 0.06F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("AuroraBounces", this.bounces);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.bounces = tag.getInt("AuroraBounces");
    }
}
