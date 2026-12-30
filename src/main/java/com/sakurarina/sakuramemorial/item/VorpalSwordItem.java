package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.entity.JabberwockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.WitherSkeleton;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The Vorpal Sword — legendary blade forged from Jabberwock relics.
 * Every 3rd strike triggers <i>Snicker-Snack!</i> (+12 bonus damage &amp;
 * guaranteed skull drops);
 * deals {@code 2.5×} damage against the Jabberwock; right-click performs a
 * 6-block slash dash.
 */
public class VorpalSwordItem extends Item {

    private static final Map<UUID, Integer> HIT_COUNTS = new ConcurrentHashMap<>();

    public VorpalSwordItem() {
        super(new Properties()
                .stacksTo(1)
                .fireResistant()
                .rarity(Rarity.EPIC)
                .attributes(ItemAttributeModifiers.builder()
                        .add(Attributes.ATTACK_DAMAGE,
                                new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 12.0D,
                                        AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .add(Attributes.ATTACK_SPEED,
                                new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4D,
                                        AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND)
                        .build()));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.WONDERLAND_CORE.apply(super.getName(stack));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (attacker.level() instanceof ServerLevel sl && attacker instanceof Player player) {
            int count = HIT_COUNTS.merge(player.getUUID(), 1, Integer::sum);
            if (count % 3 == 0) {
                float bonus = (target instanceof JabberwockEntity) ? 30.0F : 12.0F;
                target.hurt(sl.damageSources().playerAttack(player), bonus);
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK,
                        target.getX(), target.getY() + target.getBbHeight() * 0.6, target.getZ(), 2, 0.25, 0.25, 0.25,
                        0.0);
                sl.playSound(null, target.blockPosition(),
                        com.sakurarina.sakuramemorial.sound.ModSounds.VORPAL_SWORD_CRIT.get(), SoundSource.PLAYERS,
                        1.0F, 1.0F);
            }
            if (!target.isAlive()) {
                dropVanillaSkullIfApplicable(sl, target);
            }
        }
        return true;
    }

    private static void dropVanillaSkullIfApplicable(ServerLevel sl, LivingEntity target) {
        ItemStack skull = ItemStack.EMPTY;
        if (target instanceof WitherSkeleton)
            skull = new ItemStack(Items.WITHER_SKELETON_SKULL);
        else if (target instanceof Skeleton)
            skull = new ItemStack(Items.SKELETON_SKULL);
        else if (target instanceof Zombie)
            skull = new ItemStack(Items.ZOMBIE_HEAD);
        else if (target instanceof Creeper)
            skull = new ItemStack(Items.CREEPER_HEAD);
        else if (target instanceof Piglin)
            skull = new ItemStack(Items.PIGLIN_HEAD);
        if (!skull.isEmpty()) {
            sl.addFreshEntity(new ItemEntity(sl, target.getX(), target.getY() + 0.4, target.getZ(), skull));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide && level instanceof ServerLevel sl) {
            Vec3 look = player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
            Vec3 start = player.position();
            Vec3 dashVel = look.scale(1.85D).add(0.0, 0.12D, 0.0);
            player.setDeltaMovement(dashVel);
            player.hurtMarked = true;
            AABB path = new AABB(start, start.add(look.scale(6.0D))).inflate(1.6D, 1.2D, 1.6D);
            for (LivingEntity hit : sl.getEntitiesOfClass(LivingEntity.class, path,
                    e -> e != player && e.isAlive() && e instanceof Enemy)) {
                hit.hurt(sl.damageSources().playerAttack(player), 16.0F);
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK, hit.getX(), hit.getY() + 1.0, hit.getZ(), 1, 0, 0, 0, 0);
            }
            sl.playSound(null, player.blockPosition(),
                    com.sakurarina.sakuramemorial.sound.ModSounds.VORPAL_SWORD_CRIT.get(), SoundSource.PLAYERS, 0.9F,
                    1.15F);
            player.getCooldowns().addCooldown(this, 60);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.sakuramemorial.vorpal_sword").withStyle(ChatFormatting.AQUA));
    }
}
