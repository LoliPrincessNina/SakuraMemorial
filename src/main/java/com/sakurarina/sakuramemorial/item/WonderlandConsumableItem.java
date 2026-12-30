package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.event.AliceWonderlandSizeEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Iconic Alice in Wonderland consumables:
 * <ul>
 *   <li>{@link Kind#TEA} — Six-O'Clock Wonderland Tea (clears debuffs, Regeneration II, Absorption II).</li>
 *   <li>{@link Kind#EAT_ME} — "Eat Me" Wonder-Cake (grows player to 1.65× size or neutralizes shrink).</li>
 *   <li>{@link Kind#DRINK_ME} — "Drink Me" Shrinking Draught (shrinks player to 0.5× size or neutralizes growth).</li>
 * </ul>
 */
public class WonderlandConsumableItem extends Item {

    public enum Kind {
        TEA(UseAnim.DRINK, "tooltip.sakuramemorial.wonderland_tea", SakuraNameStyle.WONDERLAND_CORE),
        EAT_ME(UseAnim.EAT, "tooltip.sakuramemorial.eat_me_cake", SakuraNameStyle.WONDERLAND_BARRIER),
        DRINK_ME(UseAnim.DRINK, "tooltip.sakuramemorial.drink_me_bottle", SakuraNameStyle.WONDERLAND_BARRIER),
        BEAUTIFUL_SOUP(UseAnim.DRINK, "tooltip.sakuramemorial.beautiful_soup", SakuraNameStyle.WONDERLAND_CORE);

        final UseAnim useAnim;
        final String tooltipKey;
        final SakuraNameStyle style;

        Kind(UseAnim useAnim, String tooltipKey, SakuraNameStyle style) {
            this.useAnim = useAnim;
            this.tooltipKey = tooltipKey;
            this.style = style;
        }
    }

    private final Kind kind;

    public WonderlandConsumableItem(Kind kind) {
        super(buildProperties(kind));
        this.kind = kind;
    }

    private static Properties buildProperties(Kind kind) {
        FoodProperties.Builder food = new FoodProperties.Builder().alwaysEdible();
        switch (kind) {
            case TEA -> food.nutrition(6).saturationModifier(0.8F).usingConvertsTo(Items.GLASS_BOTTLE);
            case EAT_ME -> food.nutrition(5).saturationModifier(0.6F);
            case DRINK_ME -> food.nutrition(2).saturationModifier(0.4F).usingConvertsTo(Items.GLASS_BOTTLE);
            case BEAUTIFUL_SOUP -> food.nutrition(8).saturationModifier(0.9F).usingConvertsTo(Items.BOWL);
        }
        return kind.style.applyTo(new Properties().stacksTo(16).food(food.build()));
    }

    @Override
    public Component getName(ItemStack stack) {
        return this.kind.style.apply(super.getName(stack));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return this.kind.useAnim;
    }

    @Override
    public SoundEvent getDrinkingSound() {
        return this.kind == Kind.TEA ? SoundEvents.HONEY_DRINK : SoundEvents.GENERIC_DRINK;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        ItemStack result = super.finishUsingItem(stack, level, livingEntity);
        if (!level.isClientSide && livingEntity instanceof ServerPlayer player) {
            ServerLevel sl = player.serverLevel();
            switch (this.kind) {
                case TEA -> {
                    player.removeEffect(MobEffects.POISON);
                    player.removeEffect(MobEffects.WITHER);
                    player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                    player.removeEffect(MobEffects.WEAKNESS);
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 1));
                    player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 1));
                    sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                            player.getX(), player.getY() + 1.0, player.getZ(), 18, 0.6, 0.6, 0.6, 0.04);
                    sl.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                            SoundSource.PLAYERS, 0.8F, 1.3F);
                }
                case EAT_ME -> AliceWonderlandSizeEvents.applyEatMe(player);
                case DRINK_ME -> AliceWonderlandSizeEvents.applyDrinkMe(player);
                case BEAUTIFUL_SOUP -> {
                    player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 3600, 0));
                    player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 2400, 0));
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 2400, 0));
                    sl.sendParticles(ParticleTypes.NAUTILUS,
                            player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.55, 0.65, 0.55, 0.05);
                    sl.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                            SoundSource.PLAYERS, 0.8F, 1.1F);
                }
            }
        }
        return result;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable(this.kind.tooltipKey).withStyle(ChatFormatting.GRAY));
    }
}
