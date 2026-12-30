package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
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
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * The Dodo of the Pool of Tears — hosts the famous Caucus-Race where everybody wins and all get prizes!
 */
public class DodoEntity extends PathfinderMob {

    private static final class RaceProgress {
        Vec3 lastPos;
        double accumulatedDist;
        long expiryTick;

        RaceProgress(Vec3 start, long expiryTick) {
            this.lastPos = start;
            this.expiryTick = expiryTick;
        }
    }

    private final Map<UUID, RaceProgress> runners = new HashMap<>();
    private final Map<UUID, Long> cooldownUntil = new HashMap<>();

    public DodoEntity(EntityType<? extends DodoEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)
                || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }
        long now = sl.getGameTime();
        Long cd = this.cooldownUntil.get(sp.getUUID());
        if (cd != null && now < cd) {
            sp.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.dodo_cooldown")
                            .withStyle(ChatFormatting.AQUA),
                    true);
            return InteractionResult.SUCCESS;
        }
        this.runners.put(sp.getUUID(), new RaceProgress(sp.position(), now + 300L));
        sl.playSound(null, this.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.NEUTRAL, 0.9F, 1.3F);
        sp.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.dodo_race_start")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl) || this.runners.isEmpty()) {
            return;
        }
        long now = sl.getGameTime();
        Iterator<Map.Entry<UUID, RaceProgress>> it = this.runners.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, RaceProgress> e = it.next();
            ServerPlayer sp = sl.getServer().getPlayerList().getPlayer(e.getKey());
            RaceProgress rp = e.getValue();
            if (sp == null || !sp.isAlive() || sp.level() != sl || now > rp.expiryTick
                    || sp.distanceToSqr(this) > 18.0D * 18.0D) {
                it.remove();
                continue;
            }
            double step = Math.hypot(sp.getX() - rp.lastPos.x, sp.getZ() - rp.lastPos.z);
            if (step > 0.05D && step < 8.0D) {
                rp.accumulatedDist += step;
                if (this.tickCount % 5 == 0) {
                    sl.sendParticles(ParticleTypes.SPLASH, sp.getX(), sp.getY() + 0.1, sp.getZ(), 4, 0.25, 0.05, 0.25, 0.02);
                    sl.sendParticles(ParticleTypes.END_ROD, sp.getX(), sp.getY() + 0.5, sp.getZ(), 1, 0.15, 0.15, 0.15, 0.01);
                }
            }
            rp.lastPos = sp.position();
            if (rp.accumulatedDist >= 28.0D) {
                it.remove();
                this.cooldownUntil.put(sp.getUUID(), now + 1200L);
                sp.clearFire();
                sp.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1));
                sp.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 2400, 0));
                sp.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 2400, 0));
                ItemStack prize = switch (this.random.nextInt(5)) {
                    case 0 -> new ItemStack(ModItems.EAT_ME_CAKE.get());
                    case 1 -> new ItemStack(ModItems.DRINK_ME_BOTTLE.get());
                    case 2 -> new ItemStack(ModItems.WONDERLAND_TEA.get());
                    case 3 -> new ItemStack(Items.GOLDEN_CARROT);
                    default -> new ItemStack(ModItems.LOOKING_GLASS_CRYSTAL.get());
                };
                Component prizeLabel = com.sakurarina.sakuramemorial.event.AliceWonderlandSizeEvents
                        .giveRewardAndFormatName(sp, prize);
                sl.playSound(null, sp.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.85F, 1.15F);
                sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, sp.getX(), sp.getY() + 1.0, sp.getZ(), 20, 0.5, 0.5, 0.5, 0.15);
                sp.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.dodo_race_win", prizeLabel)
                                .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                        true);
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
