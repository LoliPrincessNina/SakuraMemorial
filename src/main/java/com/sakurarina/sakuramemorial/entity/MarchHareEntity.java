package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The energetic March Hare of the Mad Tea-Party Grove.
 * Bounds cheerfully around the meadow and gifts tea-blossom saplings or painted roses
 * when offered a Golden Carrot or Dandelion.
 */
public class MarchHareEntity extends PathfinderMob {

    private int hopCooldown = 0;

    public MarchHareEntity(EntityType<? extends MarchHareEntity> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.8D));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 1.05D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.level() instanceof ServerLevel sl) {
            if (this.hopCooldown > 0) {
                this.hopCooldown--;
            }
            if (this.onGround()
                    && this.hopCooldown <= 0
                    && this.getDeltaMovement().horizontalDistanceSqr() > 1.5E-4) {
                this.getJumpControl().jump();
                sl.playSound(null, this.blockPosition(), SoundEvents.RABBIT_JUMP,
                        SoundSource.NEUTRAL, 0.45F, 0.85F + this.random.nextFloat() * 0.2F);
                this.hopCooldown = 14 + this.random.nextInt(10);
            }
            if (this.tickCount % 90 == 0) {
                sl.sendParticles(ParticleTypes.NOTE,
                        this.getX(), this.getY() + 1.4, this.getZ(), 1, 0.2, 0.1, 0.2, 0.1);
                sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                        this.getX(), this.getY() + 1.2, this.getZ(), 2, 0.25, 0.15, 0.25, 0.02);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.is(Items.GOLDEN_CARROT) && !stack.is(Items.DANDELION)) {
            return super.mobInteract(player, hand);
        }
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        int count = 1 + this.random.nextInt(2);
        ItemStack gift = this.random.nextBoolean()
                ? new ItemStack(ModBlocks.TEA_BLOSSOM_SAPLING.get().asItem(), count)
                : new ItemStack(ModBlocks.WONDERLAND_PAINTED_ROSE.get().asItem(), count);
        if (!player.getInventory().add(gift)) {
            player.drop(gift, false);
        }
        this.getJumpControl().jump();
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HEART,
                    this.getX(), this.getY() + 1.3, this.getZ(), 6, 0.3, 0.25, 0.3, 0.02);
            sl.playSound(null, this.blockPosition(), SoundEvents.RABBIT_AMBIENT,
                    SoundSource.NEUTRAL, 0.9F, 1.15F);
        }
        return InteractionResult.CONSUME;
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
}
