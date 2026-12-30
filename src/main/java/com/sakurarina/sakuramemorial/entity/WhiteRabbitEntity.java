package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

/**
 * The White Rabbit of Alice in Wonderland.
 * <ul>
 *   <li>Outside any formed <b>Sakura Wonderland</b>: panics and hops away wildly when players approach
 *       (including Creative-mode players so testing immediately reflects the fleeing behavior).</li>
 *   <li>Inside a formed <b>Sakura Wonderland</b>: stands upright politely in place holding its golden
 *       pocket watch, gently facing the nearest player.</li>
 * </ul>
 */
public class WhiteRabbitEntity extends PathfinderMob {

    private static final EntityDataAccessor<Boolean> DATA_POLITE_STANDING =
            SynchedEntityData.defineId(WhiteRabbitEntity.class, EntityDataSerializers.BOOLEAN);

    private int hopCooldown = 0;
    @Nullable
    private BlockPos dreamGuideAnchor = null;

    public WhiteRabbitEntity(EntityType<? extends WhiteRabbitEntity> entityType, Level level) {
        super(entityType, level);
        this.setPersistenceRequired();
        if (this.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation gpn) {
            gpn.setCanOpenDoors(true);
            gpn.setCanPassDoors(true);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_POLITE_STANDING, false);
    }

    public boolean isPoliteStanding() {
        return this.entityData.get(DATA_POLITE_STANDING);
    }

    public void setPoliteStanding(boolean standing) {
        this.entityData.set(DATA_POLITE_STANDING, standing);
    }

    @Nullable
    public BlockPos getDreamGuideAnchor() {
        return this.dreamGuideAnchor;
    }

    public void setDreamGuideAnchor(@Nullable BlockPos anchor) {
        this.dreamGuideAnchor = anchor;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new net.minecraft.world.entity.ai.goal.OpenDoorGoal(this, true));
        this.goalSelector.addGoal(1, new GatedPanicGoal(this, 2.2D));
        this.goalSelector.addGoal(2, new FleePlayersGoal(this, 9.0D, 1.95D, 2.3D));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new VisitHomeIndoorsGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new GatedStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(7, new GatedLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            if (this.tickCount % 5 == 0) {
                boolean nearMirror = this.dreamGuideAnchor != null
                        && this.blockPosition().distSqr(this.dreamGuideAnchor) <= 196.0D
                        && serverLevel.getBlockState(this.dreamGuideAnchor).is(ModBlocks.LOOKING_GLASS_ANCHOR.get());
                boolean inside = nearMirror || SakuraWonderlandCoreBlockEntity.isInsideAnyFormedWonderland(
                        serverLevel, this.blockPosition());
                if (inside != isPoliteStanding()) {
                    setPoliteStanding(inside);
                    if (inside) {
                        this.getNavigation().stop();
                    }
                }
                if (nearMirror && this.dreamGuideAnchor != null
                        && this.blockPosition().distSqr(this.dreamGuideAnchor) > 64.0D) {
                    this.teleportTo(this.dreamGuideAnchor.getX() + 1.35, this.dreamGuideAnchor.getY() + 0.1,
                            this.dreamGuideAnchor.getZ() + 0.5);
                }
            }

            if (isPoliteStanding()) {
                this.getNavigation().stop();
                Vec3 vel = this.getDeltaMovement();
                if (Math.abs(vel.x) > 1.0E-4 || Math.abs(vel.z) > 1.0E-4) {
                    this.setDeltaMovement(0.0, vel.y, 0.0);
                }
                Player nearest = this.level().getNearestPlayer(
                        this.getX(), this.getY(), this.getZ(), 12.0D, p -> p.isAlive() && !p.isSpectator());
                if (nearest != null) {
                    this.getLookControl().setLookAt(nearest, 30.0F, 30.0F);
                }
                if (this.tickCount % 28 == 0) {
                    serverLevel.sendParticles(
                            this.random.nextBoolean() ? ParticleTypes.CHERRY_LEAVES : ParticleTypes.END_ROD,
                            this.getX() + (this.random.nextDouble() - 0.5) * 0.5,
                            this.getY() + 0.5 + this.random.nextDouble() * 0.4,
                            this.getZ() + (this.random.nextDouble() - 0.5) * 0.5,
                            1, 0.08, 0.08, 0.08, 0.01);
                }
            } else {
                if (this.hopCooldown > 0) {
                    this.hopCooldown--;
                }
                if (this.onGround()
                        && this.hopCooldown <= 0
                        && this.getDeltaMovement().horizontalDistanceSqr() > 1.5E-4) {
                    this.getJumpControl().jump();
                    this.playSound(SoundEvents.RABBIT_JUMP, 0.45F, 0.9F + this.random.nextFloat() * 0.25F);
                    this.hopCooldown = 8 + this.random.nextInt(5);
                }
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("PoliteStanding", isPoliteStanding());
        if (this.dreamGuideAnchor != null) {
            tag.putLong("DreamGuideAnchor", this.dreamGuideAnchor.asLong());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setPoliteStanding(tag.getBoolean("PoliteStanding"));
        this.dreamGuideAnchor = tag.contains("DreamGuideAnchor")
                ? BlockPos.of(tag.getLong("DreamGuideAnchor"))
                : null;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RABBIT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.RABBIT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
    }

    private static final class GatedPanicGoal extends PanicGoal {
        private final WhiteRabbitEntity rabbit;

        GatedPanicGoal(WhiteRabbitEntity rabbit, double speedModifier) {
            super(rabbit, speedModifier);
            this.rabbit = rabbit;
        }

        @Override
        public boolean canUse() {
            return !rabbit.isPoliteStanding() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !rabbit.isPoliteStanding() && super.canContinueToUse();
        }
    }

    private static final class GatedStrollGoal extends WaterAvoidingRandomStrollGoal {
        private final WhiteRabbitEntity rabbit;

        GatedStrollGoal(WhiteRabbitEntity rabbit, double speedModifier) {
            super(rabbit, speedModifier);
            this.rabbit = rabbit;
        }

        @Override
        public boolean canUse() {
            return !rabbit.isPoliteStanding() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !rabbit.isPoliteStanding() && super.canContinueToUse();
        }
    }

    private static final class GatedLookAroundGoal extends RandomLookAroundGoal {
        private final WhiteRabbitEntity rabbit;

        GatedLookAroundGoal(WhiteRabbitEntity rabbit) {
            super(rabbit);
            this.rabbit = rabbit;
        }

        @Override
        public boolean canUse() {
            return !rabbit.isPoliteStanding() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !rabbit.isPoliteStanding() && super.canContinueToUse();
        }
    }

    private static final class VisitHomeIndoorsGoal extends Goal {
        private final WhiteRabbitEntity rabbit;
        private final double speed;
        private int cooldown;

        VisitHomeIndoorsGoal(WhiteRabbitEntity rabbit, double speed) {
            this.rabbit = rabbit;
            this.speed = speed;
            this.cooldown = 160 + rabbit.getRandom().nextInt(120);
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (rabbit.isPoliteStanding()
                    || !com.sakurarina.sakuramemorial.entity.ai.WonderlandHomeHelper.hasBoundHome(rabbit)) {
                return false;
            }
            if (--this.cooldown > 0) {
                return false;
            }
            this.cooldown = 160 + rabbit.getRandom().nextInt(120);
            Player nearest = rabbit.level().getNearestPlayer(rabbit, 7.0D);
            if (nearest != null && nearest.isAlive() && !nearest.isSpectator()) {
                return false;
            }
            BlockPos home = com.sakurarina.sakuramemorial.entity.ai.WonderlandHomeHelper.getHomePos(rabbit);
            return home != null && rabbit.blockPosition().distSqr(home) > 6.25D;
        }

        @Override
        public void start() {
            BlockPos home = com.sakurarina.sakuramemorial.entity.ai.WonderlandHomeHelper.getHomePos(rabbit);
            if (home != null) {
                rabbit.getNavigation().moveTo(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D, this.speed);
            }
        }

        @Override
        public boolean canContinueToUse() {
            if (rabbit.isPoliteStanding() || rabbit.getNavigation().isDone()) {
                return false;
            }
            Player nearest = rabbit.level().getNearestPlayer(rabbit, 6.0D);
            return nearest == null || !nearest.isAlive() || nearest.isSpectator();
        }
    }

    /**
     * Flees from any nearby non-spectator player (including Creative-mode players) when outside
     * a formed Sakura Wonderland.
     */
    private static final class FleePlayersGoal extends Goal {
        private final WhiteRabbitEntity rabbit;
        private final double fleeRange;
        private final double walkSpeed;
        private final double sprintSpeed;
        @Nullable
        private Player targetPlayer;
        private double posX;
        private double posY;
        private double posZ;
        private int recalcCooldown = 0;

        FleePlayersGoal(WhiteRabbitEntity rabbit, double fleeRange, double walkSpeed, double sprintSpeed) {
            this.rabbit = rabbit;
            this.fleeRange = fleeRange;
            this.walkSpeed = walkSpeed;
            this.sprintSpeed = sprintSpeed;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Nullable
        private Player findClosestThreat() {
            List<Player> players = rabbit.level().getEntitiesOfClass(
                    Player.class,
                    rabbit.getBoundingBox().inflate(fleeRange, 4.0D, fleeRange),
                    p -> p.isAlive() && !p.isSpectator()
            );
            Player best = null;
            double bestDistSq = Double.MAX_VALUE;
            for (Player p : players) {
                double dSq = rabbit.distanceToSqr(p);
                if (dSq < bestDistSq) {
                    bestDistSq = dSq;
                    best = p;
                }
            }
            return best;
        }

        @Override
        public boolean canUse() {
            if (rabbit.isPoliteStanding()) {
                return false;
            }
            this.targetPlayer = findClosestThreat();
            if (this.targetPlayer == null) {
                return false;
            }
            Vec3 away = DefaultRandomPos.getPosAway(rabbit, 12, 5, this.targetPlayer.position());
            if (away == null) {
                Vec3 dir = rabbit.position().subtract(this.targetPlayer.position());
                double len = Math.max(0.1D, Math.hypot(dir.x, dir.z));
                away = new Vec3(
                        rabbit.getX() + (dir.x / len) * 8.0D,
                        rabbit.getY(),
                        rabbit.getZ() + (dir.z / len) * 8.0D);
            }
            this.posX = away.x;
            this.posY = away.y;
            this.posZ = away.z;
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            if (rabbit.isPoliteStanding() || this.targetPlayer == null || !this.targetPlayer.isAlive()) {
                return false;
            }
            double distSq = rabbit.distanceToSqr(this.targetPlayer);
            return distSq <= (fleeRange + 4.0D) * (fleeRange + 4.0D)
                    && (!rabbit.getNavigation().isDone() || distSq < fleeRange * fleeRange);
        }

        @Override
        public void start() {
            rabbit.getNavigation().moveTo(this.posX, this.posY, this.posZ, this.sprintSpeed);
            this.recalcCooldown = 10;
        }

        @Override
        public void tick() {
            if (this.targetPlayer == null) {
                return;
            }
            double distSq = rabbit.distanceToSqr(this.targetPlayer);
            rabbit.getNavigation().setSpeedModifier(distSq < 20.0D ? this.sprintSpeed : this.walkSpeed);
            if (--this.recalcCooldown <= 0 && rabbit.getNavigation().isDone()) {
                Vec3 away = DefaultRandomPos.getPosAway(rabbit, 12, 5, this.targetPlayer.position());
                if (away != null) {
                    rabbit.getNavigation().moveTo(away.x, away.y, away.z, this.sprintSpeed);
                }
                this.recalcCooldown = 12;
            }
            // Slight bobbing rotation away from threat
            if (rabbit.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4) {
                float targetYaw = (float) (Mth.atan2(rabbit.getDeltaMovement().z, rabbit.getDeltaMovement().x)
                        * (180.0F / (float) Math.PI)) - 90.0F;
                rabbit.setYRot(targetYaw);
                rabbit.yBodyRot = targetYaw;
            }
        }

        @Override
        public void stop() {
            this.targetPlayer = null;
        }
    }
}
