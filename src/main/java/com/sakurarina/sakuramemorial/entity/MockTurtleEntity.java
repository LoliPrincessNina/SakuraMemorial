package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * The weeping Mock Turtle of the Lobster Quadrille Cove — sheds gentle tears
 * and
 * shares bowls of shimmering "Beautiful Soup" in exchange for seaside treats.
 */
public class MockTurtleEntity extends PathfinderMob {

    public MockTurtleEntity(EntityType<? extends MockTurtleEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 32.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.16D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3,
                new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 0.85D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.isInWater()) {
            this.setAirSupply(this.getMaxAirSupply());
        }
        if (this.level().isClientSide && this.tickCount % 16 == 0) {
            this.level().addParticle(ParticleTypes.DRIPPING_WATER,
                    this.getX() + (this.random.nextDouble() - 0.5) * 0.35,
                    this.getEyeY() - 0.08,
                    this.getZ() + (this.random.nextDouble() - 0.5) * 0.35,
                    0.0, -0.02, 0.0);
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        boolean valid = stack.is(Items.KELP) || stack.is(Items.SEAGRASS)
                || stack.is(Items.PRISMARINE_CRYSTALS) || stack.is(Items.COD)
                || stack.is(ModItems.WONDERLAND_TEA.get());
        if (valid) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            ItemStack soup = new ItemStack(ModItems.BEAUTIFUL_SOUP.get());
            if (!player.getInventory().add(soup)) {
                player.drop(soup, false);
            }
            if (this.random.nextFloat() < 0.15F) {
                ItemStack bonus = new ItemStack(ModItems.LOOKING_GLASS_CRYSTAL.get());
                if (!player.getInventory().add(bonus)) {
                    player.drop(bonus, false);
                }
            }
            player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 2400, 0));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 400, 0));
            sl.playSound(null, this.blockPosition(),
                    com.sakurarina.sakuramemorial.sound.ModSounds.MOCK_TURTLE_SPLASH.get(), SoundSource.NEUTRAL, 0.9F,
                    1.0F);
            sl.sendParticles(ParticleTypes.NAUTILUS, this.getX(), this.getY() + 0.8, this.getZ(), 14, 0.4, 0.4, 0.4,
                    0.04);
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.mock_turtle_soup")
                            .withStyle(ChatFormatting.AQUA),
                    true);
            return InteractionResult.SUCCESS;
        }
        player.displayClientMessage(
                Component.translatable(this.random.nextBoolean()
                        ? "message.sakuramemorial.wonderland.mock_turtle_quote_1"
                        : "message.sakuramemorial.wonderland.mock_turtle_quote_2")
                        .withStyle(ChatFormatting.DARK_AQUA),
                true);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return com.sakurarina.sakuramemorial.sound.ModSounds.MOCK_TURTLE_DEATH.get();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
