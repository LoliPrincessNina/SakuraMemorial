package com.sakurarina.sakuramemorial.entity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Living Looking-Glass Chess Piece (Knight, Bishop, or Rook; Black or White side).
 * Neutral unless provoked or summoned by the Chess Promotion Pedestal trial.
 */
public class ChessPieceEntity extends PathfinderMob {

    public static final int ROLE_KNIGHT = 0;
    public static final int ROLE_BISHOP = 1;
    public static final int ROLE_ROOK = 2;

    private static final EntityDataAccessor<Integer> DATA_ROLE =
            SynchedEntityData.defineId(ChessPieceEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_BLACK_SIDE =
            SynchedEntityData.defineId(ChessPieceEntity.class, EntityDataSerializers.BOOLEAN);

    private int specialCooldown = 60;

    public ChessPieceEntity(EntityType<? extends ChessPieceEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 36.0D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ARMOR, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ROLE, ROLE_KNIGHT);
        builder.define(DATA_BLACK_SIDE, true);
    }

    public int getRole() {
        return this.entityData.get(DATA_ROLE);
    }

    public void setRole(int role) {
        this.entityData.set(DATA_ROLE, Math.floorMod(role, 3));
    }

    public boolean isBlackSide() {
        return this.entityData.get(DATA_BLACK_SIDE);
    }

    public void setBlackSide(boolean black) {
        this.entityData.set(DATA_BLACK_SIDE, black);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(ChessPieceEntity.class));
    }

    @SuppressWarnings("deprecation")
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        setRole(this.random.nextInt(3));
        setBlackSide(this.random.nextBoolean());
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        if (--this.specialCooldown > 0) {
            return;
        }
        double distSq = this.distanceToSqr(target);
        int role = getRole();
        if (role == ROLE_KNIGHT && this.onGround() && distSq <= 144.0D) {
            // Knight L-leap lunge
            Vec3 d = target.position().subtract(this.position()).normalize();
            this.setDeltaMovement(d.x * 0.85, 0.55, d.z * 0.85);
            this.hurtMarked = true;
            sl.playSound(null, this.blockPosition(), SoundEvents.HORSE_JUMP, SoundSource.HOSTILE, 0.8F, 1.0F);
            this.specialCooldown = 65;
        } else if (role == ROLE_BISHOP && distSq <= 100.0D && this.getSensing().hasLineOfSight(target)) {
            // Bishop diagonal magic glint strike
            sl.sendParticles(ParticleTypes.ENCHANT,
                    target.getX(), target.getY() + 1.0, target.getZ(), 10, 0.35, 0.4, 0.35, 0.1);
            target.hurt(sl.damageSources().indirectMagic(this, this), 4.0F);
            sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 0.8F, 1.4F);
            this.specialCooldown = 75;
        } else if (role == ROLE_ROOK && distSq <= 169.0D) {
            // Rook cardinal straight charge
            double dx = target.getX() - this.getX();
            double dz = target.getZ() - this.getZ();
            Vec3 charge = Math.abs(dx) >= Math.abs(dz)
                    ? new Vec3(Math.signum(dx) * 1.15, 0.15, 0.0)
                    : new Vec3(0.0, 0.15, Math.signum(dz) * 1.15);
            this.setDeltaMovement(charge);
            this.hurtMarked = true;
            sl.playSound(null, this.blockPosition(), SoundEvents.ANVIL_STEP, SoundSource.HOSTILE, 0.7F, 0.8F);
            this.specialCooldown = 80;
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Role", getRole());
        tag.putBoolean("BlackSide", isBlackSide());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setRole(tag.getInt("Role"));
        setBlackSide(tag.getBoolean("BlackSide"));
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.STONE_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.STONE_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.sakurarina.sakuramemorial.sound.ModSounds.CHESS_PIECE_DEATH.get();
    }
}
