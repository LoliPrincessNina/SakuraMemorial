package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The philosophical Blue Caterpillar of the Tulgey Mushroom Wood.
 * Turns Wonderland Blue Mushrooms into "Drink Me" shrinking bottles and
 * Wonderland Pink Mushrooms into "Eat Me" growing wonder-cakes.
 */
public class BlueCaterpillarEntity extends PathfinderMob {

    private static final EntityDataAccessor<Integer> DATA_PUFF_TICKS =
            SynchedEntityData.defineId(BlueCaterpillarEntity.class, EntityDataSerializers.INT);

    public BlueCaterpillarEntity(EntityType<? extends BlueCaterpillarEntity> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 28.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.16D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.FOLLOW_RANGE, 12.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_PUFF_TICKS, 0);
    }

    public int getPuffTicks() {
        return this.entityData.get(DATA_PUFF_TICKS);
    }

    public void setPuffTicks(int ticks) {
        this.entityData.set(DATA_PUFF_TICKS, Math.max(0, ticks));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.5D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.level() instanceof ServerLevel sl) {
            int pt = getPuffTicks();
            if (pt > 0) {
                setPuffTicks(pt - 1);
            }
            if (this.tickCount % 70 == 0) {
                setPuffTicks(18);
                sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        this.getX(), this.getY() + 1.15, this.getZ(), 2, 0.12, 0.12, 0.12, 0.015);
                sl.sendParticles(ParticleTypes.END_ROD,
                        this.getX(), this.getY() + 1.2, this.getZ(), 2, 0.18, 0.15, 0.18, 0.01);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        boolean isBlue = stack.is(ModBlocks.WONDERLAND_BLUE_MUSHROOM.get().asItem());
        boolean isPink = stack.is(ModBlocks.WONDERLAND_PINK_MUSHROOM.get().asItem());
        if (isBlue || isPink) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            ItemStack gift = isBlue
                    ? new ItemStack(ModItems.DRINK_ME_BOTTLE.get())
                    : new ItemStack(ModItems.EAT_ME_CAKE.get());
            if (!player.getInventory().add(gift)) {
                player.drop(gift, false);
            }
            setPuffTicks(25);
            if (player instanceof ServerPlayer sp) {
                String msgKey = isBlue
                        ? "message.sakuramemorial.wonderland.caterpillar_shorter"
                        : "message.sakuramemorial.wonderland.caterpillar_taller";
                sp.displayClientMessage(
                        Component.translatable(msgKey)
                                .withStyle(isBlue ? ChatFormatting.AQUA : ChatFormatting.LIGHT_PURPLE),
                        true);
            }
            if (this.level() instanceof ServerLevel sl) {
                sl.sendParticles(isBlue ? ParticleTypes.END_ROD : ParticleTypes.CHERRY_LEAVES,
                        this.getX(), this.getY() + 1.15, this.getZ(), 14, 0.35, 0.3, 0.35, 0.03);
                sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        this.getX(), this.getY() + 1.2, this.getZ(), 5, 0.2, 0.2, 0.2, 0.02);
                sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.NEUTRAL, 0.85F, isBlue ? 1.4F : 0.9F);
            }
            return InteractionResult.CONSUME;
        }
        if (player instanceof ServerPlayer sp && hand == InteractionHand.MAIN_HAND) {
            setPuffTicks(20);
            sp.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.caterpillar_hint")
                            .withStyle(ChatFormatting.AQUA),
                    true);
        }
        return InteractionResult.CONSUME;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.AMETHYST_BLOCK_RESONATE;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SLIME_HURT_SMALL;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return com.sakurarina.sakuramemorial.sound.ModSounds.BLUE_CATERPILLAR_DEATH.get();
    }
}
