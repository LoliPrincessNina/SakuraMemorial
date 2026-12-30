package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Rolling Croquet Hedgehog ball! Whack with the Flamingo Mallet to bowl through enemies
 * and score goals through the Golden-Crimson Croquet Wicket Arches.
 */
public class CroquetHedgehogEntity extends PathfinderMob {

    private static final EntityDataAccessor<Integer> DATA_ROLL_TICKS =
            SynchedEntityData.defineId(CroquetHedgehogEntity.class, EntityDataSerializers.INT);

    @Nullable
    private UUID lastStriker;
    private long nextGoalRewardGameTime = 0L;

    public CroquetHedgehogEntity(EntityType<? extends CroquetHedgehogEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ROLL_TICKS, 0);
    }

    public int getRollTicks() {
        return this.entityData.get(DATA_ROLL_TICKS);
    }

    public void strikeWithFlamingo(ServerPlayer striker, Vec3 horizontalDir) {
        Vec3 dir = new Vec3(horizontalDir.x, 0.0, horizontalDir.z);
        if (dir.lengthSqr() < 1.0e-5) {
            dir = new Vec3(0.0, 0.0, 1.0);
        }
        dir = dir.normalize();
        this.entityData.set(DATA_ROLL_TICKS, 60);
        this.lastStriker = striker.getUUID();
        this.setDeltaMovement(dir.x * 1.25D, 0.22D, dir.z * 1.25D);
        this.hurtMarked = true;
        if (this.level() instanceof ServerLevel sl) {
            sl.playSound(null, this.blockPosition(), SoundEvents.SLIME_JUMP, SoundSource.PLAYERS, 0.8F, 1.4F);
            sl.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.45, this.getZ(), 4, 0.2, 0.2, 0.2, 0.03);
            sl.sendParticles(ParticleTypes.CHERRY_LEAVES, this.getX(), this.getY() + 0.4, this.getZ(), 8, 0.25, 0.2, 0.25, 0.05);
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 0.9D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() && player.getItemInHand(hand).isEmpty()) {
            if (!this.level().isClientSide) {
                ItemStack ball = new ItemStack(ModItems.HEDGEHOG_BALL.get());
                if (!player.getInventory().add(ball)) {
                    player.drop(ball, false);
                }
                this.discard();
            }
            return InteractionResult.SUCCESS;
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        int rt = getRollTicks();
        if (rt <= 0) {
            return;
        }
        this.entityData.set(DATA_ROLL_TICKS, rt - 1);
        Vec3 v = this.getDeltaMovement();
        double friction = this.horizontalCollision ? -0.75D : 0.94D;
        if (this.horizontalCollision) {
            this.setDeltaMovement(v.x * friction, v.y, v.z * friction);
            this.hurtMarked = true;
        }

        // Bowl through hostile enemies
        for (LivingEntity hit : sl.getEntitiesOfClass(LivingEntity.class,
                this.getBoundingBox().inflate(0.55D),
                e -> e != this && e.isAlive() && e instanceof Enemy)) {
            hit.hurt(sl.damageSources().thorns(this), 10.0F);
            Vec3 push = hit.position().subtract(this.position()).normalize().scale(0.95);
            hit.push(push.x, 0.35, push.z);
            hit.hurtMarked = true;
            sl.playSound(null, hit.blockPosition(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.9F, 1.1F);
        }

        // Check Golden-Crimson Croquet Wicket goal!
        if (detectGoldenWicket(sl, this.blockPosition()) && sl.getGameTime() >= this.nextGoalRewardGameTime) {
            this.nextGoalRewardGameTime = sl.getGameTime() + 600L;
            sl.playSound(null, this.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.3F);
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, this.getX(), this.getY() + 0.8, this.getZ(), 28, 0.6, 0.8, 0.6, 0.2);
            sl.addFreshEntity(new ItemEntity(sl, this.getX(), this.getY() + 0.5, this.getZ(),
                    new ItemStack(ModItems.LOOKING_GLASS_CRYSTAL.get(), 1)));
            if (this.lastStriker != null) {
                ServerPlayer sp = sl.getServer().getPlayerList().getPlayer(this.lastStriker);
                if (sp != null) {
                    sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
                    sp.addEffect(new MobEffectInstance(MobEffects.LUCK, 1200, 0));
                    sp.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.croquet_goal")
                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                            true);
                }
            }
        }
    }

    private static boolean detectGoldenWicket(ServerLevel sl, BlockPos pos) {
        boolean hasGoldSide = false;
        boolean hasOverheadBar = false;
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos side = pos.offset(dx, 0, dz);
                if (sl.getBlockState(side).is(Blocks.GOLD_BLOCK)) {
                    hasGoldSide = true;
                }
                for (int dy = 2; dy <= 4; dy++) {
                    var st = sl.getBlockState(pos.offset(dx, dy, dz));
                    if (st.is(Blocks.RED_NETHER_BRICKS) || st.is(Blocks.GOLD_BLOCK)) {
                        hasOverheadBar = true;
                    }
                }
            }
        }
        return hasGoldSide && hasOverheadBar;
    }
}
