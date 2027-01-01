package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Allows throwing a <b>Sakura Pearl</b> like a vanilla Ender Pearl with zero teleport damage
 * and cherry-blossom particle effects on arrival.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class SakuraPearlThrowEvents {

    private static final String SAKURA_PEARL_TAG = "sakuramemorial_sakura_pearl";

    private SakuraPearlThrowEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickSakuraPearl(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(ModItems.SAKURA_PEARL.get())) {
            return;
        }
        Player player = event.getEntity();
        Level level = event.getLevel();
        if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            return;
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_PEARL_THROW, SoundSource.NEUTRAL, 0.5F,
                0.4F / (level.getRandom().nextFloat() * 0.4F + 0.8F));
        player.getCooldowns().addCooldown(stack.getItem(), 15);

        if (!level.isClientSide) {
            ThrownEnderpearl pearl = new ThrownEnderpearl(level, player);
            pearl.setItem(stack.copyWithCount(1));
            pearl.getPersistentData().putBoolean(SAKURA_PEARL_TAG, true);
            pearl.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(pearl);
            player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
    }

    @SubscribeEvent
    public static void onSakuraPearlTeleport(EntityTeleportEvent.EnderPearl event) {
        ThrownEnderpearl pearl = event.getPearlEntity();
        if (pearl != null && pearl.getPersistentData().getBoolean(SAKURA_PEARL_TAG)) {
            event.setAttackDamage(0.0F);
            if (event.getPlayer() instanceof ServerPlayer sp) {
                sp.serverLevel().sendParticles(ParticleTypes.CHERRY_LEAVES,
                        event.getTargetX(), event.getTargetY() + 1.0, event.getTargetZ(),
                        24, 0.7, 0.8, 0.7, 0.06);
            }
        }
    }
}
