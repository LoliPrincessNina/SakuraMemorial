package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.entity.CroquetHedgehogEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Whimsical Flamingo Croquet Mallet! Strike or right-click a {@link CroquetHedgehogEntity}
 * to launch it safely through Golden-Crimson Croquet Wicket arches or enemies.
 */
public class FlamingoMalletItem extends Item {

    public FlamingoMalletItem() {
        super(new Properties()
                .stacksTo(1)
                .rarity(Rarity.UNCOMMON)
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE,
                                new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 4.0D, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED,
                                new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.6D, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .build()));
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        if (entity instanceof CroquetHedgehogEntity hh) {
            if (player instanceof ServerPlayer sp) {
                Vec3 dir = hh.position().subtract(player.position());
                hh.strikeWithFlamingo(sp, dir.lengthSqr() > 0.01 ? dir : player.getLookAngle());
            }
            return true; // Cancel normal damage — never hurt the hedgehog!
        }
        return false;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (target instanceof CroquetHedgehogEntity hh) {
            if (player instanceof ServerPlayer sp) {
                hh.strikeWithFlamingo(sp, player.getLookAngle());
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Vec3 push = target.position().subtract(attacker.position()).normalize().scale(1.1D);
        target.push(push.x, 0.3D, push.z);
        target.hurtMarked = true;
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.flamingo_mallet").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
