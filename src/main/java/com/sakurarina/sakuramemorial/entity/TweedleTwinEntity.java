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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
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
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Tweedledum &amp; Tweedledee — comic squabbling twin brothers who swap riddles and treats!
 */
public class TweedleTwinEntity extends PathfinderMob {

    private static final EntityDataAccessor<Boolean> DATA_IS_DEE =
            SynchedEntityData.defineId(TweedleTwinEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> DATA_BICKER_TICKS =
            SynchedEntityData.defineId(TweedleTwinEntity.class, EntityDataSerializers.INT);

    private long nextTradeTick = 0L;

    public TweedleTwinEntity(EntityType<? extends TweedleTwinEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_IS_DEE, false);
        builder.define(DATA_BICKER_TICKS, 0);
    }

    public boolean isDee() {
        return this.entityData.get(DATA_IS_DEE);
    }

    public void setDee(boolean dee) {
        this.entityData.set(DATA_IS_DEE, dee);
    }

    public int getBickerTicks() {
        return this.entityData.get(DATA_BICKER_TICKS);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new com.sakurarina.sakuramemorial.entity.ai.WonderlandSmartReturnHomeGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.75D));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @SuppressWarnings("deprecation")
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(
            ServerLevelAccessor level,
            DifficultyInstance difficulty,
            MobSpawnType spawnType,
            @Nullable SpawnGroupData spawnGroupData
    ) {
        boolean dee = this.random.nextBoolean();
        setDee(dee);
        // Spawn twin brother naturally beside Dum
        if ((spawnType == MobSpawnType.NATURAL || spawnType == MobSpawnType.CHUNK_GENERATION) && !dee) {
            List<TweedleTwinEntity> near = level.getEntitiesOfClass(
                    TweedleTwinEntity.class, this.getBoundingBox().inflate(8.0D), e -> e != this);
            if (near.isEmpty() && level instanceof ServerLevel sl) {
                TweedleTwinEntity twin = ModEntities.TWEEDLE_TWIN.get().create(sl);
                if (twin != null) {
                    twin.setDee(true);
                    twin.moveTo(this.getX() + 1.2, this.getY(), this.getZ(), this.getYRot(), 0.0F);
                    sl.addFreshEntity(twin);
                }
            }
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        int b = this.entityData.get(DATA_BICKER_TICKS);
        if (b > 0) {
            this.entityData.set(DATA_BICKER_TICKS, b - 1);
        } else if (this.tickCount % 60 == 0) {
            List<TweedleTwinEntity> near = this.level().getEntitiesOfClass(
                    TweedleTwinEntity.class, this.getBoundingBox().inflate(5.0D),
                    e -> e != this && e.isDee() != this.isDee());
            if (!near.isEmpty()) {
                this.getLookControl().setLookAt(near.get(0));
                this.entityData.set(DATA_BICKER_TICKS, 26);
            }
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide || !(this.level() instanceof ServerLevel sl)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = player.getItemInHand(hand);
        boolean isConsumableOffer = stack.is(Items.IRON_NUGGET) || stack.is(ModItems.LOOKING_GLASS_CRYSTAL.get());
        boolean isShowOffer = stack.is(Items.IRON_HELMET) || stack.is(Items.WOODEN_SWORD);
        if ((isConsumableOffer || isShowOffer) && sl.getGameTime() >= this.nextTradeTick) {
            this.nextTradeTick = sl.getGameTime() + 200L;
            if (isConsumableOffer && !player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            ItemStack gift = switch (this.random.nextInt(4)) {
                case 0 -> new ItemStack(ModItems.WONDERLAND_TEA.get());
                case 1 -> new ItemStack(ModItems.EAT_ME_CAKE.get());
                case 2 -> new ItemStack(ModItems.DRINK_ME_BOTTLE.get());
                default -> new ItemStack(Items.GOLDEN_CARROT);
            };
            Component giftLabel = com.sakurarina.sakuramemorial.event.AliceWonderlandSizeEvents
                    .giveRewardAndFormatName(player, gift);
            sl.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.85F, 1.25F);
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.1, this.getZ(), 8, 0.4, 0.3, 0.4, 0.02);
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.tweedle_gift", giftLabel)
                            .withStyle(ChatFormatting.YELLOW),
                    true);
            return InteractionResult.SUCCESS;
        }
        player.displayClientMessage(
                Component.translatable(isDee()
                                ? "message.sakuramemorial.wonderland.tweedle_quote_dee"
                                : "message.sakuramemorial.wonderland.tweedle_quote_dum")
                        .withStyle(ChatFormatting.GOLD),
                true);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("IsDee", isDee());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setDee(tag.getBoolean("IsDee"));
    }
}
