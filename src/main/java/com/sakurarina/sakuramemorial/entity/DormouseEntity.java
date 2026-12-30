package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * The sleepy Dormouse of the Mad Tea-Party!
 * Offer Sugar, Honey, or Wonderland Tea to wake him for Regeneration II and sweet gifts.
 */
public class DormouseEntity extends PathfinderMob {

    private static final EntityDataAccessor<Integer> DATA_AWAKE_TICKS =
            SynchedEntityData.defineId(DormouseEntity.class, EntityDataSerializers.INT);

    public DormouseEntity(EntityType<? extends DormouseEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.20D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_AWAKE_TICKS, 0);
    }

    public int getAwakeTicks() {
        return this.entityData.get(DATA_AWAKE_TICKS);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 0.9D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return;
        }
        int aw = getAwakeTicks();
        if (aw > 0) {
            this.entityData.set(DATA_AWAKE_TICKS, aw - 1);
        } else {
            this.getNavigation().stop();
            if (this.tickCount % 35 == 0) {
                sl.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 0.55, this.getZ(), 1, 0.1, 0.1, 0.1, 0.02);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.SUGAR) || stack.is(Items.HONEY_BOTTLE) || stack.is(ModItems.WONDERLAND_TEA.get())) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            this.entityData.set(DATA_AWAKE_TICKS, 200);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 1));
            ItemStack gift = this.random.nextBoolean()
                    ? new ItemStack(Items.HONEYCOMB)
                    : new ItemStack(ModItems.LOOKING_GLASS_CRYSTAL.get());
            Component giftLabel = com.sakurarina.sakuramemorial.event.AliceWonderlandSizeEvents
                    .giveRewardAndFormatName(player, gift);
            sl.playSound(null, this.blockPosition(), SoundEvents.CAT_PURR, SoundSource.NEUTRAL, 0.85F, 1.4F);
            sl.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + 0.6, this.getZ(), 5, 0.25, 0.2, 0.25, 0.02);
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.dormouse_wake", giftLabel)
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true);
            return InteractionResult.SUCCESS;
        }
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.dormouse_sleep")
                        .withStyle(ChatFormatting.GRAY),
                true);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return com.sakurarina.sakuramemorial.sound.ModSounds.DORMOUSE_DEATH.get();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
