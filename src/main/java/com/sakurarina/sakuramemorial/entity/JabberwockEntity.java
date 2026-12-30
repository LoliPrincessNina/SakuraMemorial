package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Jabberwock of the deep Tulgey Wood — a mini-boss dragon with burbling flame breath
 * that takes {@code 2.5×} damage from the Vorpal Sword!
 */
public class JabberwockEntity extends Monster {

    private final ServerBossEvent bossEvent = new ServerBossEvent(
            Component.translatable("entity.sakuramemorial.jabberwock"),
            BossEvent.BossBarColor.PURPLE,
            BossEvent.BossBarOverlay.PROGRESS
    );

    private int breathCooldown = 70;
    private int gustCooldown = 110;

    public JabberwockEntity(EntityType<? extends JabberwockEntity> type, Level level) {
        super(type, level);
        this.xpReward = 150;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 320.0D)
                .add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 1.0D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 18.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Player p && p.getMainHandItem().is(ModItems.VORPAL_SWORD.get())) {
            amount *= 2.5F;
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX(), this.getY() + 1.4, this.getZ(), 2, 0.3, 0.3, 0.3, 0.0);
                sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.35F);
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        this.bossEvent.setProgress(this.getHealth() / this.getMaxHealth());
        List<ServerPlayer> want = sl.getEntitiesOfClass(ServerPlayer.class,
                this.getBoundingBox().inflate(36.0D), ServerPlayer::isAlive);
        for (ServerPlayer cur : new ArrayList<>(this.bossEvent.getPlayers())) {
            if (!want.contains(cur)) {
                this.bossEvent.removePlayer(cur);
            }
        }
        for (ServerPlayer sp : want) {
            this.bossEvent.addPlayer(sp);
        }

        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        double distSq = this.distanceToSqr(target);

        // Burbling Flame Breath cone every ~90 ticks
        if (--this.breathCooldown <= 0 && distSq <= 12.0D * 12.0D) {
            this.breathCooldown = 90;
            Vec3 eye = this.getEyePosition();
            Vec3 dir = target.getEyePosition().subtract(eye).normalize();
            sl.playSound(null, this.blockPosition(),
                    com.sakurarina.sakuramemorial.sound.ModSounds.JABBERWOCK_BREATH.get(), SoundSource.HOSTILE, 1.05F, 1.0F);
            for (int step = 1; step <= 8; step++) {
                Vec3 p = eye.add(dir.scale(step * 1.15));
                sl.sendParticles(ParticleTypes.DRAGON_BREATH, p.x, p.y, p.z, 5, 0.45, 0.35, 0.45, 0.02);
                sl.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 2, 0.3, 0.2, 0.3, 0.01);
            }
            for (Player pl : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(11.0D),
                    p -> p.isAlive() && !p.isCreative() && !p.isSpectator())) {
                Vec3 toP = pl.getEyePosition().subtract(eye).normalize();
                if (toP.dot(dir) > 0.65D) {
                    pl.hurt(sl.damageSources().magic(), 7.0F);
                    pl.igniteForSeconds(3);
                }
            }
        }

        // Wing Gust leap/knockback
        if (--this.gustCooldown <= 0 && distSq > 9.0D && distSq <= 18.0D * 18.0D && this.onGround()) {
            this.gustCooldown = 120;
            Vec3 leap = target.position().subtract(this.position()).normalize();
            this.setDeltaMovement(leap.x * 0.9, 0.52, leap.z * 0.9);
            this.hurtMarked = true;
            sl.playSound(null, this.blockPosition(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.HOSTILE, 1.1F, 0.85F);
            sl.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.5, this.getZ(), 14, 1.0, 0.3, 1.0, 0.08);
        }
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (this.level() instanceof ServerLevel && source.getEntity() instanceof ServerPlayer sp) {
            sp.sendSystemMessage(Component.translatable("message.sakuramemorial.wonderland.jabberwock_slain")
                    .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD));
        }
        this.bossEvent.removeAllPlayers();
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
        this.bossEvent.removeAllPlayers();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENDER_DRAGON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENDER_DRAGON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.sakurarina.sakuramemorial.sound.ModSounds.JABBERWOCK_DEATH.get();
    }
}
