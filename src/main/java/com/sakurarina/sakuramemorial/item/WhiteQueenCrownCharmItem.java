package com.sakurarina.sakuramemorial.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * Relic charm awarded upon winning the 8th-Rank Chess Promotion trial.
 * Right-click (60s cooldown) to cleanse negative effects, heal 12 HP, and gain Absorption III + Speed II.
 */
public class WhiteQueenCrownCharmItem extends Item {

    public WhiteQueenCrownCharmItem() {
        super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.WONDERLAND_BARRIER.apply(super.getName(stack));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            List<net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>> bad = new ArrayList<>();
            for (MobEffectInstance inst : player.getActiveEffects()) {
                if (!inst.getEffect().value().isBeneficial()) {
                    bad.add(inst.getEffect());
                }
            }
            bad.forEach(player::removeEffect);
            player.heal(12.0F);
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 900, 2));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 900, 1));
            sl.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.7F, 1.35F);
            sl.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.0F, 1.2F);
            sl.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 1.2F, 1.35F);
            sl.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.1F);
            sl.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.5, 0.7, 0.5, 0.05);
            player.getCooldowns().addCooldown(this, 1200);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.white_queen_crown_charm").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
