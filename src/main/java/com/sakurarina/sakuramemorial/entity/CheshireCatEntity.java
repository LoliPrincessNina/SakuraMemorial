package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The grinning Cheshire Cat of the Tulgey Mushroom Wood.
 * Cycles between full visibility, translucent fade, and a floating luminous grin,
 * playfully blinking away if startled and granting a riddle blessing when offered fish or tea.
 */
public class CheshireCatEntity extends PathfinderMob {

    public static final int STATE_VISIBLE = 0;
    public static final int STATE_FADING = 1;
    public static final int STATE_GRIN_ONLY = 2;

    private static final EntityDataAccessor<Integer> DATA_VANISH_STATE =
            SynchedEntityData.defineId(CheshireCatEntity.class, EntityDataSerializers.INT);

    private int phaseTimer = 160;
    private int giftCooldown = 0;

    public CheshireCatEntity(EntityType<? extends CheshireCatEntity> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VANISH_STATE, STATE_VISIBLE);
    }

    public int getVanishState() {
        return this.entityData.get(DATA_VANISH_STATE);
    }

    public void setVanishState(int state) {
        this.entityData.set(DATA_VANISH_STATE, Math.max(STATE_VISIBLE, Math.min(STATE_GRIN_ONLY, state)));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.level() instanceof ServerLevel sl) {
            if (this.giftCooldown > 0) {
                this.giftCooldown--;
            }
            this.phaseTimer--;
            if (this.phaseTimer <= 0) {
                int current = getVanishState();
                if (current == STATE_VISIBLE) {
                    setVanishState(STATE_FADING);
                    this.phaseTimer = 30;
                } else if (current == STATE_FADING) {
                    setVanishState(STATE_GRIN_ONLY);
                    this.phaseTimer = 70;
                    sl.sendParticles(ParticleTypes.END_ROD,
                            this.getX(), this.getY() + 0.4, this.getZ(), 8, 0.3, 0.25, 0.3, 0.02);
                    if (this.random.nextInt(3) == 0) {
                        playfulBlink(sl, 7);
                    }
                } else {
                    setVanishState(STATE_VISIBLE);
                    this.phaseTimer = 140 + this.random.nextInt(80);
                    sl.sendParticles(ParticleTypes.WITCH,
                            this.getX(), this.getY() + 0.4, this.getZ(), 10, 0.35, 0.25, 0.35, 0.02);
                }
            }
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        return source.is(DamageTypeTags.IS_FALL) || super.isInvulnerableTo(source);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean isHeavy = source.is(DamageTypeTags.BYPASSES_INVULNERABILITY);
        float actual = isHeavy ? amount : Math.max(1.0F, amount * 0.5F);
        boolean hit = super.hurt(source, actual);
        if (hit && !isHeavy && this.isAlive() && this.level() instanceof ServerLevel sl) {
            setVanishState(STATE_GRIN_ONLY);
            this.phaseTimer = 75;
            sl.sendParticles(ParticleTypes.WITCH,
                    this.getX(), this.getY() + 0.4, this.getZ(), 16, 0.4, 0.35, 0.4, 0.04);
            playfulBlink(sl, 8);
        }
        return hit;
    }

    private void playfulBlink(ServerLevel sl, int range) {
        BlockPos origin = this.blockPosition();
        for (int attempt = 0; attempt < 10; attempt++) {
            int tx = origin.getX() + this.random.nextInt(range * 2 + 1) - range;
            int dz = origin.getZ() + this.random.nextInt(range * 2 + 1) - range;
            int ty = origin.getY() + this.random.nextInt(5) - 2;
            BlockPos dest = new BlockPos(tx, ty, dz);
            BlockState below = sl.getBlockState(dest.below());
            if (!below.isAir() && below.isSolidRender(sl, dest.below())
                    && sl.getBlockState(dest).isAir()
                    && sl.getBlockState(dest.above()).isAir()) {
                sl.sendParticles(ParticleTypes.END_ROD,
                        this.getX(), this.getY() + 0.4, this.getZ(), 10, 0.3, 0.25, 0.3, 0.03);
                this.teleportTo(tx + 0.5, ty + 0.05, dz + 0.5);
                sl.playSound(null, this.blockPosition(), SoundEvents.CAT_PURREOW,
                        net.minecraft.sounds.SoundSource.NEUTRAL, 0.7F, 1.15F);
                return;
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean isFish = stack.is(ItemTags.FISHES);
        boolean isTea = stack.is(ModItems.WONDERLAND_TEA.get());
        if (!isFish && !isTea) {
            return super.mobInteract(player, hand);
        }
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (this.giftCooldown > 0) {
            return InteractionResult.CONSUME;
        }
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
            if (isTea) {
                ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                if (!player.getInventory().add(bottle)) {
                    player.drop(bottle, false);
                }
            }
        }
        this.giftCooldown = 40;
        setVanishState(STATE_GRIN_ONLY);
        this.phaseTimer = 70;

        if (player instanceof ServerPlayer sp) {
            sp.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1800, 0));
            sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 1));
            sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 1200, 0));
            int quoteIdx = 1 + this.random.nextInt(3);
            sp.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.cheshire_quote_" + quoteIdx)
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true);
        }
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.WITCH,
                    this.getX(), this.getY() + 0.5, this.getZ(), 18, 0.4, 0.35, 0.4, 0.04);
            sl.playSound(null, this.blockPosition(), SoundEvents.CAT_PURR,
                    net.minecraft.sounds.SoundSource.NEUTRAL, 0.9F, 1.1F);
            sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    net.minecraft.sounds.SoundSource.NEUTRAL, 0.7F, 1.35F);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("VanishState", getVanishState());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setVanishState(tag.getInt("VanishState"));
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.CAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.CAT_HISS;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.CAT_DEATH;
    }
}
