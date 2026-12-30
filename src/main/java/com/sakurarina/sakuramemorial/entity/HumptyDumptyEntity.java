package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Humpty Dumpty — politely perched atop high Wonderland walls; survives comic tumbles with egg bursts!
 */
public class HumptyDumptyEntity extends PathfinderMob {

    public HumptyDumptyEntity(EntityType<? extends HumptyDumptyEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.16D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 0.85D));
        this.goalSelector.addGoal(4, new net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal(this, 0.65D) {
            @Override
            public boolean canUse() {
                return (!com.sakurarina.sakuramemorial.entity.ai.WonderlandHomeHelper.hasBoundHome(HumptyDumptyEntity.this)
                        || !HumptyDumptyEntity.this.hasRestriction()) && super.canUse();
            }
        });
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        if (fallDistance > 2.5F && this.level() instanceof ServerLevel sl) {
            sl.playSound(null, this.blockPosition(), SoundEvents.TURTLE_EGG_CRACK, SoundSource.NEUTRAL, 1.0F, 0.9F);
            sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.EGG)),
                    this.getX(), this.getY() + 0.5, this.getZ(), 18, 0.4, 0.3, 0.4, 0.12);
            for (Player p : sl.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(14.0D))) {
                p.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.humpty_fall")
                        .withStyle(ChatFormatting.YELLOW), true);
            }
        }
        return super.causeFallDamage(fallDistance, multiplier * 0.2F, source);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.EGG) || stack.is(Items.GOLDEN_CARROT)) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            ItemStack gift = this.random.nextBoolean()
                    ? new ItemStack(ModItems.LOOKING_GLASS_CRYSTAL.get(), 1 + this.random.nextInt(2))
                    : new ItemStack(ModItems.WONDERLAND_TEA.get(), 1);
            Component giftLabel = com.sakurarina.sakuramemorial.event.AliceWonderlandSizeEvents
                    .giveRewardAndFormatName(player, gift);
            sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.8F, 1.15F);
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.humpty_gift", giftLabel)
                            .withStyle(ChatFormatting.GOLD),
                    true);
            return InteractionResult.SUCCESS;
        }
        player.displayClientMessage(
                Component.translatable(this.random.nextBoolean()
                                ? "message.sakuramemorial.wonderland.humpty_quote_1"
                                : "message.sakuramemorial.wonderland.humpty_quote_2")
                        .withStyle(ChatFormatting.WHITE),
                true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
