package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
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

import java.util.ArrayList;
import java.util.List;

/**
 * The dreamy White Queen of the Looking-Glass Chessboard — trades sweet treats for jam-day wisdom
 * and exchanges 4 Looking-Glass Crystals for the "Six Impossible Things" blessing and rare relics.
 */
public class WhiteQueenEntity extends PathfinderMob {

    public WhiteQueenEntity(EntityType<? extends WhiteQueenEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 60.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.55D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 0.85D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.65D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.SWEET_BERRIES) || stack.is(Items.GLOW_BERRIES) || stack.is(Items.HONEY_BOTTLE)) {
            boolean wasBottle = stack.is(Items.HONEY_BOTTLE);
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
                if (wasBottle) {
                    ItemStack empty = new ItemStack(Items.GLASS_BOTTLE);
                    if (!player.getInventory().add(empty)) {
                        player.drop(empty, false);
                    }
                }
            }
            ItemStack gift = switch (this.random.nextInt(3)) {
                case 0 -> new ItemStack(ModItems.EAT_ME_CAKE.get());
                case 1 -> new ItemStack(ModItems.DRINK_ME_BOTTLE.get());
                default -> new ItemStack(ModItems.WONDERLAND_TEA.get());
            };
            Component giftLabel = com.sakurarina.sakuramemorial.event.AliceWonderlandSizeEvents
                    .giveRewardAndFormatName(player, gift);
            sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.85F, 1.35F);
            sl.sendParticles(ParticleTypes.CHERRY_LEAVES, this.getX(), this.getY() + 1.4, this.getZ(), 14, 0.45, 0.5, 0.45, 0.04);
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.white_queen_jam", giftLabel)
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true);
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ModItems.LOOKING_GLASS_CRYSTAL.get()) && stack.getCount() >= 4) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(4);
            }
            List<Holder<MobEffect>> bad = new ArrayList<>();
            for (MobEffectInstance inst : player.getActiveEffects()) {
                if (!inst.getEffect().value().isBeneficial()) {
                    bad.add(inst.getEffect());
                }
            }
            bad.forEach(player::removeEffect);
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 3600, 3));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 1800, 1));
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, 3600, 1));
            float roll = this.random.nextFloat();
            ItemStack gift;
            if (roll < 0.15F) {
                gift = new ItemStack(ModItems.WHITE_QUEEN_CROWN_CHARM.get());
            } else if (roll < 0.30F) {
                gift = new ItemStack(ModItems.WONDERLAND_MUSIC_DISC.get());
            } else if (roll < 0.65F) {
                gift = new ItemStack(ModItems.DRINK_ME_BOTTLE.get(), 2);
            } else {
                gift = new ItemStack(ModItems.EAT_ME_CAKE.get(), 2);
            }
            Component giftLabel = com.sakurarina.sakuramemorial.event.AliceWonderlandSizeEvents
                    .giveRewardAndFormatName(player, gift);
            sl.playSound(null, this.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.NEUTRAL, 0.85F, 1.25F);
            sl.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 1.4, this.getZ(), 26, 0.6, 0.7, 0.6, 0.08);
            player.sendSystemMessage(
                    Component.translatable("message.sakuramemorial.wonderland.white_queen_impossible", giftLabel)
                            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            return InteractionResult.SUCCESS;
        }
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.white_queen_quote")
                        .withStyle(ChatFormatting.WHITE),
                true);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return com.sakurarina.sakuramemorial.sound.ModSounds.CHESS_QUEEN_DEATH.get();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
