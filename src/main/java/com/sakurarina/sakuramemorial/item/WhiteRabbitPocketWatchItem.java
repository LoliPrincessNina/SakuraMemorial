package com.sakurarina.sakuramemorial.item;

import appeng.api.config.Actionable;
import appeng.api.implementations.items.IAEItemPowerStorage;
import com.sakurarina.sakuramemorial.compat.curios.CuriosBridge;
import com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * White Rabbit's Golden Pocket Watch Curio/Offhand charm.
 * <ul>
 *   <li>Passive (equipped in Curios or Offhand): gentle Speed I &amp; Haste I, plus
 *       400 AE/sec trickle-charge into carried AE2 items outside active Queen's Castles.</li>
 *   <li>Active (right-click, 25s cooldown, blocked inside active Queen's Castles):
 *       "Late-for-Tea Dash" burst with Speed III, Haste II &amp; Slow Falling.</li>
 * </ul>
 */
public class WhiteRabbitPocketWatchItem extends Item {

    private static final double TRICKLE_AE_PER_SEC = 400.0D;
    private static final int DASH_COOLDOWN_TICKS = 500; // 25s

    public WhiteRabbitPocketWatchItem() {
        super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.RARE));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.WONDERLAND_CORE.apply(super.getName(stack));
    }

    public static boolean isEquippedOrOffhand(ServerPlayer player) {
        Item watch = ModItems.WHITE_RABBIT_POCKET_WATCH.get();
        return player.getOffhandItem().is(watch) || CuriosBridge.hasEquippedCurio(player, watch);
    }

    public static void tickEquippedWatch(ServerPlayer player) {
        if (!isEquippedOrOffhand(player)) {
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0, true, false, true));
        player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 80, 0, true, false, true));

        boolean inActiveCastle = WonderlandCastleSavedData.get(player.serverLevel())
                .findActiveCastleContaining(player.blockPosition()) != null;
        if (inActiveCastle) {
            return;
        }

        double budget = TRICKLE_AE_PER_SEC;
        for (EquipmentSlot slot : new EquipmentSlot[]{
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
                EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
        }) {
            if (budget <= 1.0D) break;
            budget -= chargeStack(player.getItemBySlot(slot), budget);
        }
        if (budget > 1.0D) {
            for (int i = 0; i < Math.min(9, player.getInventory().items.size()); i++) {
                if (budget <= 1.0D) break;
                budget -= chargeStack(player.getInventory().items.get(i), budget);
            }
        }
        if (budget > 1.0D) {
            CuriosBridge.trickleChargeCryoSoul(player, budget);
        }
    }

    private static double chargeStack(ItemStack stack, double maxAe) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IAEItemPowerStorage storage)) {
            return 0.0D;
        }
        double cur = storage.getAECurrentPower(stack);
        double max = storage.getAEMaxPower(stack);
        if (cur >= max - 0.5D) {
            return 0.0D;
        }
        double toInject = Math.min(maxAe, max - cur);
        double leftover = storage.injectAEPower(stack, toInject, Actionable.MODULATE);
        return Math.max(0.0D, toInject - leftover);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            if (WonderlandCastleSavedData.get(sl).findActiveCastleContaining(sp.blockPosition()) != null) {
                sp.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.watch_blocked_in_castle")
                                .withStyle(ChatFormatting.RED),
                        true);
                return InteractionResultHolder.fail(stack);
            }
            Vec3 look = sp.getLookAngle();
            sp.push(look.x * 1.15D, 0.22D, look.z * 1.15D);
            sp.hurtMarked = true;
            sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 2));
            sp.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 160, 1));
            sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 160, 0));
            sl.playSound(null, sp.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.7F, 1.6F);
            sl.playSound(null, sp.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.35F);
            sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 0.9, sp.getZ(), 18, 0.45, 0.5, 0.45, 0.08);
            sl.sendParticles(ParticleTypes.WAX_ON, sp.getX(), sp.getY() + 0.9, sp.getZ(), 12, 0.4, 0.4, 0.4, 0.05);
            sp.getCooldowns().addCooldown(this, DASH_COOLDOWN_TICKS);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.white_rabbit_pocket_watch").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.sakuramemorial.white_rabbit_pocket_watch.active").withStyle(ChatFormatting.GRAY));
    }
}
