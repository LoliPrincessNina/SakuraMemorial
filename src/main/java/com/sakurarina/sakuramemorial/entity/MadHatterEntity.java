package com.sakurarina.sakuramemorial.entity;

import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.ChatFormatting;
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
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The Mad Hatter, eternal host of the Six-O'Clock Tea Party.
 * Offers Wonderland Tea, "Eat Me" Wonder-Cake, or "Drink Me" Shrinking Draught
 * in exchange for a Looking-Glass Crystal.
 */
public class MadHatterEntity extends PathfinderMob {

    private static final EntityDataAccessor<Integer> DATA_TOAST_TICKS =
            SynchedEntityData.defineId(MadHatterEntity.class, EntityDataSerializers.INT);

    private int giftIndex = 0;

    public MadHatterEntity(EntityType<? extends MadHatterEntity> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.FOLLOW_RANGE, 16.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TOAST_TICKS, 0);
    }

    public int getToastTicks() {
        return this.entityData.get(DATA_TOAST_TICKS);
    }

    public void setToastTicks(int ticks) {
        this.entityData.set(DATA_TOAST_TICKS, Math.max(0, ticks));
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.75D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.level() instanceof ServerLevel sl) {
            int tt = getToastTicks();
            if (tt > 0) {
                setToastTicks(tt - 1);
            }
            if (this.tickCount % 160 == 0) {
                sl.playSound(null, this.blockPosition(), SoundEvents.GENERIC_DRINK,
                        SoundSource.NEUTRAL, 0.35F, 1.1F);
                sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                        this.getX(), this.getY() + 1.5, this.getZ(), 4, 0.35, 0.25, 0.35, 0.02);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (stack.is(ModItems.LOOKING_GLASS_CRYSTAL.get())) {
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            ItemStack gift;
            if (player.isShiftKeyDown()) {
                gift = new ItemStack(ModItems.WONDERLAND_TEA.get());
            } else {
                int slot = this.giftIndex % 3;
                this.giftIndex = (this.giftIndex + 1) % 3;
                gift = switch (slot) {
                    case 0 -> new ItemStack(ModItems.WONDERLAND_TEA.get());
                    case 1 -> new ItemStack(ModItems.EAT_ME_CAKE.get());
                    default -> new ItemStack(ModItems.DRINK_ME_BOTTLE.get());
                };
            }
            Component giftLabel = com.sakurarina.sakuramemorial.event.AliceWonderlandSizeEvents
                    .giveRewardAndFormatName(player, gift);
            setToastTicks(30);
            if (player instanceof ServerPlayer sp) {
                sp.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.hatter_gift", giftLabel)
                                .withStyle(ChatFormatting.GOLD),
                        true);
            }
            if (this.level() instanceof ServerLevel sl) {
                sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                        SoundSource.NEUTRAL, 0.85F, 1.25F);
                sl.playSound(null, this.blockPosition(), SoundEvents.VILLAGER_CELEBRATE,
                        SoundSource.NEUTRAL, 0.65F, 1.1F);
                sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                        this.getX(), this.getY() + 1.6, this.getZ(), 16, 0.45, 0.4, 0.45, 0.04);
            }
            return InteractionResult.CONSUME;
        }
        if (player instanceof ServerPlayer sp && hand == InteractionHand.MAIN_HAND) {
            sp.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.hatter_hint")
                            .withStyle(ChatFormatting.YELLOW),
                    true);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("GiftIndex", this.giftIndex);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.giftIndex = tag.getInt("GiftIndex");
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }
}
