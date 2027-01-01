package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

/**
 * Playing-Card Soldier of the Queen of Hearts (Heart, Spade, Diamond, Club).
 * Spade and Club gardeners paint white roses red; all suits rally together when attacked
 * or when someone breaks a red rose nearby.
 */
public class CardSoldierEntity extends PathfinderMob {

    public static final int SUIT_HEART = 0;
    public static final int SUIT_SPADE = 1;
    public static final int SUIT_DIAMOND = 2;
    public static final int SUIT_CLUB = 3;

    private static final EntityDataAccessor<Integer> DATA_SUIT =
            SynchedEntityData.defineId(CardSoldierEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_PAINTING_TICKS =
            SynchedEntityData.defineId(CardSoldierEntity.class, EntityDataSerializers.INT);

    private boolean summonedMinion = false;
    @Nullable
    private UUID summonerQueenId = null;
    private boolean royalCaptain = false;

    public CardSoldierEntity(EntityType<? extends CardSoldierEntity> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 26.0D)
                .add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SUIT, SUIT_HEART);
        builder.define(DATA_PAINTING_TICKS, 0);
    }

    public int getSuit() {
        return this.entityData.get(DATA_SUIT);
    }

    public void setSuit(int suit) {
        this.entityData.set(DATA_SUIT, Math.floorMod(suit, 4));
    }

    public int getPaintingTicks() {
        return this.entityData.get(DATA_PAINTING_TICKS);
    }

    public void setPaintingTicks(int ticks) {
        this.entityData.set(DATA_PAINTING_TICKS, Math.max(0, ticks));
    }

    public void markAsSummonedMinion(@Nullable UUID queenId) {
        markAsSummonedMinion(queenId, queenId != null);
    }

    public void markAsSummonedMinion(@Nullable UUID queenId, boolean captain) {
        this.summonedMinion = true;
        this.summonerQueenId = queenId;
        this.royalCaptain = captain;
        this.setPersistenceRequired();
        if (captain) {
            var maxHp = this.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp != null && maxHp.getBaseValue() < 40.0D) {
                maxHp.setBaseValue(40.0D);
                this.setHealth(40.0F);
            }
            var armor = this.getAttribute(Attributes.ARMOR);
            if (armor != null) {
                armor.setBaseValue(8.0D);
            }
        }
    }

    public boolean isSummonedMinion() {
        return this.summonedMinion;
    }

    public boolean isCaptainOf(UUID queenId) {
        return this.royalCaptain && queenId.equals(this.summonerQueenId);
    }

    public boolean isMinionOf(UUID queenId) {
        return this.summonedMinion && (this.summonerQueenId == null || queenId.equals(this.summonerQueenId));
    }

    @Override
    protected boolean shouldDropLoot() {
        return !this.summonedMinion;
    }

    @Override
    public boolean shouldDropExperience() {
        return !this.summonedMinion;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.is(DamageTypeTags.IS_FALL) || super.isInvulnerableTo(source);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !this.summonedMinion && super.removeWhenFarAway(distanceToClosestPlayer);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(3, new PaintWhiteRosesGoal(this));
        this.goalSelector.addGoal(4, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(CardSoldierEntity.class));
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
        SpawnGroupData data = super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
        Holder<Biome> biome = level.getBiome(this.blockPosition());
        if (biome.is(ModWorldgen.QUEEN_ROSE_LABYRINTH)) {
            int r = this.random.nextInt(10);
            if (r < 4) {
                setSuit(SUIT_SPADE);
            } else if (r < 8) {
                setSuit(SUIT_CLUB);
            } else {
                setSuit(SUIT_HEART);
            }
        } else {
            setSuit(this.random.nextInt(4));
        }
        return data;
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            int pt = getPaintingTicks();
            if (pt > 0) {
                setPaintingTicks(pt - 1);
            }
            if (this.tickCount % 20 == 0 && this.level() instanceof ServerLevel sl) {
                if (this.summonedMinion && this.summonerQueenId != null) {
                    Entity q = sl.getEntity(this.summonerQueenId);
                    if (!(q instanceof QueenOfHeartsEntity queen && queen.isAlive() && queen.isCombatActive(sl))) {
                        this.discard();
                        return;
                    }
                    if (this.royalCaptain && this.getTarget() == null) {
                        LivingEntity qt = queen.getTarget();
                        if (qt != null && qt.isAlive()) {
                            this.setTarget(qt);
                        }
                    }
                }
                LivingEntity curTarget = this.getTarget();
                if (curTarget != null) {
                    boolean tooFar = !curTarget.isAlive() || this.distanceToSqr(curTarget) > 28.0D * 28.0D;
                    if (!tooFar && !this.summonedMinion
                            && com.sakurarina.sakuramemorial.entity.ai.WonderlandHomeHelper.hasBoundHome(this)) {
                        BlockPos home = com.sakurarina.sakuramemorial.entity.ai.WonderlandHomeHelper.getHomePos(this);
                        if (curTarget.distanceToSqr(home.getX() + 0.5D, home.getY(), home.getZ() + 0.5D) > 30.0D * 30.0D) {
                            tooFar = true;
                        }
                    }
                    if (tooFar) {
                        this.setTarget(null);
                        this.getNavigation().stop();
                    }
                }
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Suit", getSuit());
        tag.putBoolean("SummonedMinion", this.summonedMinion);
        tag.putBoolean("RoyalCaptain", this.royalCaptain);
        if (this.summonerQueenId != null) {
            tag.putUUID("SummonerQueen", this.summonerQueenId);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setSuit(tag.getInt("Suit"));
        this.summonedMinion = tag.getBoolean("SummonedMinion");
        if (tag.hasUUID("SummonerQueen")) {
            this.summonerQueenId = tag.getUUID("SummonerQueen");
            this.royalCaptain = tag.getBoolean("RoyalCaptain");
        } else if (tag.hasUUID("CaptainOfQueen")) {
            this.summonerQueenId = tag.getUUID("CaptainOfQueen");
            this.royalCaptain = true;
        } else {
            this.summonerQueenId = null;
            this.royalCaptain = false;
        }
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ARMOR_STAND_FALL;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.WOOD_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.sakurarina.sakuramemorial.sound.ModSounds.CARD_SOLDIER_DEATH.get();
    }

    /**
     * Spade and Club soldiers faithfully patrol and paint white/half-painted roses red.
     */
    private static final class PaintWhiteRosesGoal extends Goal {
        private final CardSoldierEntity soldier;
        @Nullable
        private BlockPos targetRose;
        private int scanCooldown = 40;
        private int paintTimer = 0;
        private int repathCooldown = 0;
        private int tryTicks = 0;
        private final long[] failedRosePos = new long[6];
        private final int[] failedRoseExpire = new int[6];
        private int failCursor = 0;

        PaintWhiteRosesGoal(CardSoldierEntity soldier) {
            this.soldier = soldier;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private void markFailed(BlockPos pos) {
            this.failedRosePos[this.failCursor] = pos.asLong();
            this.failedRoseExpire[this.failCursor] = this.soldier.tickCount + 300;
            this.failCursor = (this.failCursor + 1) % this.failedRosePos.length;
            this.targetRose = null;
        }

        private boolean isRecentlyFailed(BlockPos pos) {
            long packed = pos.asLong();
            int now = this.soldier.tickCount;
            for (int i = 0; i < this.failedRosePos.length; i++) {
                if (this.failedRosePos[i] == packed && now < this.failedRoseExpire[i]) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean canUse() {
            int suit = soldier.getSuit();
            if (suit != SUIT_SPADE && suit != SUIT_CLUB) {
                return false;
            }
            if (soldier.getTarget() != null) {
                return false;
            }
            if (--this.scanCooldown > 0) {
                return false;
            }
            this.scanCooldown = 70 + soldier.getRandom().nextInt(50);
            this.targetRose = findNearestUnpaintedRose();
            return this.targetRose != null;
        }

        @Override
        public boolean canContinueToUse() {
            if (soldier.getTarget() != null || this.targetRose == null) {
                return false;
            }
            BlockState st = soldier.level().getBlockState(this.targetRose);
            return isPaintableRose(st) && soldier.blockPosition().distSqr(this.targetRose) < 144.0D;
        }

        @Override
        public void start() {
            this.paintTimer = 0;
            this.tryTicks = 0;
            this.repathCooldown = 25;
            if (this.targetRose != null) {
                if (!soldier.getNavigation().moveTo(
                        this.targetRose.getX() + 0.5, this.targetRose.getY(), this.targetRose.getZ() + 0.5, 0.95D)) {
                    markFailed(this.targetRose);
                }
            }
        }

        @Override
        public void tick() {
            if (this.targetRose == null) {
                return;
            }
            this.tryTicks++;
            if (this.tryTicks > 100) {
                markFailed(this.targetRose);
                return;
            }
            double distSq = soldier.distanceToSqr(
                    this.targetRose.getX() + 0.5, this.targetRose.getY(), this.targetRose.getZ() + 0.5);
            if (distSq > 3.6D) {
                if (--this.repathCooldown <= 0 && soldier.getNavigation().isDone()) {
                    this.repathCooldown = 25;
                    if (!soldier.getNavigation().moveTo(
                            this.targetRose.getX() + 0.5, this.targetRose.getY(), this.targetRose.getZ() + 0.5, 0.95D)) {
                        markFailed(this.targetRose);
                    }
                }
                return;
            }
            soldier.getNavigation().stop();
            soldier.getLookControl().setLookAt(
                    this.targetRose.getX() + 0.5, this.targetRose.getY() + 0.4, this.targetRose.getZ() + 0.5);
            if (this.paintTimer == 0) {
                soldier.setPaintingTicks(16);
                soldier.playSound(SoundEvents.BRUSH_GENERIC, 0.7F, 1.0F);
            }
            this.paintTimer++;
            if (this.paintTimer >= 16 && soldier.level() instanceof ServerLevel sl) {
                BlockState st = sl.getBlockState(this.targetRose);
                if (st.is(ModBlocks.WONDERLAND_WHITE_ROSE.get())) {
                    sl.setBlock(this.targetRose, ModBlocks.WONDERLAND_PAINTED_ROSE.get().defaultBlockState(), 3);
                } else if (st.is(ModBlocks.WONDERLAND_PAINTED_ROSE.get())) {
                    sl.setBlock(this.targetRose, ModBlocks.WONDERLAND_RED_ROSE.get().defaultBlockState(), 3);
                }
                sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                        this.targetRose.getX() + 0.5, this.targetRose.getY() + 0.5, this.targetRose.getZ() + 0.5,
                        8, 0.25, 0.25, 0.25, 0.03);
                this.targetRose = null;
            }
        }

        @Override
        public void stop() {
            this.targetRose = null;
            this.paintTimer = 0;
        }

        @Nullable
        private BlockPos findNearestUnpaintedRose() {
            BlockPos center = soldier.blockPosition();
            BlockPos best = null;
            double bestDistSq = Double.MAX_VALUE;
            BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    for (int dy = -2; dy <= 2; dy++) {
                        cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                        if (!isRecentlyFailed(cursor) && isPaintableRose(soldier.level().getBlockState(cursor))) {
                            double dSq = center.distSqr(cursor);
                            if (dSq < bestDistSq) {
                                bestDistSq = dSq;
                                best = cursor.immutable();
                            }
                        }
                    }
                }
            }
            return best;
        }

        private static boolean isPaintableRose(BlockState st) {
            return st.is(ModBlocks.WONDERLAND_WHITE_ROSE.get())
                    || st.is(ModBlocks.WONDERLAND_PAINTED_ROSE.get());
        }
    }
}
