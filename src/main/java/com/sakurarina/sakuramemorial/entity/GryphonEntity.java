package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The spirited Gryphon — dances the Lobster Quadrille with the Mock Turtle and
 * occasionally gifts the "Golden Six-O'Clock Waltz" music disc.
 */
public class GryphonEntity extends PathfinderMob {

    private static final Map<UUID, Long> DANCE_COOLDOWNS = new ConcurrentHashMap<>();

    public GryphonEntity(EntityType<? extends GryphonEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 48.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        boolean valid = stack.is(Items.TROPICAL_FISH) || stack.is(Items.NAUTILUS_SHELL)
                || stack.is(Items.GOLDEN_CARROT);
        if (valid) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            this.getJumpControl().jump();
            this.push(0.0D, 0.42D, 0.0D);
            this.hurtMarked = true;
            ItemStack gift = this.random.nextFloat() < 0.18F
                    ? new ItemStack(ModItems.WONDERLAND_MUSIC_DISC.get())
                    : new ItemStack(ModItems.LOOKING_GLASS_CRYSTAL.get(), 2 + this.random.nextInt(3));
            Component giftLabel = com.sakurarina.sakuramemorial.event.AliceWonderlandSizeEvents
                    .giveRewardAndFormatName(player, gift);
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 2400, 0));
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 2400, 1));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1));
            sl.playSound(null, this.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.9F, 1.3F);
            sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.0, this.getZ(), 16, 0.5, 0.6, 0.5, 0.08);
            sl.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 1.3, this.getZ(), 8, 0.4, 0.3, 0.4, 0.1);
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.gryphon_dance_gift", giftLabel)
                            .withStyle(ChatFormatting.GOLD),
                    true);
            return InteractionResult.SUCCESS;
        }
        long now = sl.getGameTime();
        Long cd = DANCE_COOLDOWNS.get(player.getUUID());
        if (cd == null || now >= cd) {
            DANCE_COOLDOWNS.put(player.getUUID(), now + 600L); // 30s
            this.getJumpControl().jump();
            player.addEffect(new MobEffectInstance(MobEffects.JUMP, 600, 1));
            player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 600, 0));
            sl.playSound(null, this.blockPosition(), SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.NEUTRAL, 0.9F, 1.2F);
            sl.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 1.3, this.getZ(), 6, 0.4, 0.3, 0.4, 0.1);
        }
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.gryphon_quadrille")
                        .withStyle(ChatFormatting.YELLOW),
                true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
