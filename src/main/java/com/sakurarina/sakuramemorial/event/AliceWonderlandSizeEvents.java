package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.entity.CardSoldierEntity;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.item.WhiteRabbitPocketWatchItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages Alice in Wonderland {@link Attributes#SCALE} size magic ("Eat Me" / "Drink Me"),
 * milk clearing, death cleanup, and Card Soldier anger when red roses are vandalized.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class AliceWonderlandSizeEvents {

    public static final String SIZE_TICKS_TAG = "sakuramemorial.wonderland_size_ticks";
    private static final int SIZE_DURATION_TICKS = 3600; // 3 minutes

    private static final ResourceLocation SCALE_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "wonderland_scale");
    private static final ResourceLocation BLOCK_REACH_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "wonderland_block_reach");
    private static final ResourceLocation ENTITY_REACH_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "wonderland_entity_reach");
    private static final ResourceLocation STEP_HEIGHT_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "wonderland_step_height");

    private static final class RedQueenRunTrial {
        final long startTick;
        final net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension;
        double lastX;
        double lastZ;
        double distance;

        RedQueenRunTrial(long startTick, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, double x, double z) {
            this.startTick = startTick;
            this.dimension = dimension;
            this.lastX = x;
            this.lastZ = z;
            this.distance = 0.0D;
        }
    }

    public static Component giveRewardAndFormatName(Player player, ItemStack stack) {
        int count = stack.getCount();
        Component baseName = stack.getHoverName().copy();
        Component label = count > 1
                ? Component.literal(count + "× ").append(baseName)
                : baseName;
        ItemStack copy = stack.copy();
        if (!player.getInventory().add(copy)) {
            player.drop(copy, false);
        }
        return label;
    }

    private static final int RED_QUEEN_TRIAL_TICKS = 300; // 15s
    private static final double RED_QUEEN_TRIAL_GOAL = 48.0D;
    private static final long RED_QUEEN_COOLDOWN_TICKS = 1200L; // 60s
    private static final Map<UUID, RedQueenRunTrial> RED_QUEEN_TRIALS = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> RED_QUEEN_COOLDOWNS = new ConcurrentHashMap<>();

    public static void startRedQueenRunTrial(ServerPlayer player) {
        ServerLevel sl = player.serverLevel();
        long now = sl.getGameTime();
        Long cd = RED_QUEEN_COOLDOWNS.get(player.getUUID());
        if (cd != null && now < cd) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.red_queen_cooldown")
                            .withStyle(ChatFormatting.YELLOW),
                    true);
            return;
        }
        RED_QUEEN_TRIALS.put(player.getUUID(), new RedQueenRunTrial(now, sl.dimension(), player.getX(), player.getZ()));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 320, 1));
        sl.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.9F, 1.4F);
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.red_queen_trial_start")
                        .withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
                true);
    }

    private AliceWonderlandSizeEvents() {
    }

    public static void applyEatMe(ServerPlayer player) {
        double currentMod = getCurrentScaleModifierAmount(player);
        if (currentMod < -0.01D) {
            clearSizeModifiers(player, true);
            return;
        }
        setModifier(player.getAttribute(Attributes.SCALE), SCALE_ID, 0.65D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        setModifier(player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE), BLOCK_REACH_ID, 1.5D,
                AttributeModifier.Operation.ADD_VALUE);
        setModifier(player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE), ENTITY_REACH_ID, 1.0D,
                AttributeModifier.Operation.ADD_VALUE);
        setModifier(player.getAttribute(Attributes.STEP_HEIGHT), STEP_HEIGHT_ID, 0.5D,
                AttributeModifier.Operation.ADD_VALUE);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, SIZE_DURATION_TICKS, 0));
        player.getPersistentData().putInt(SIZE_TICKS_TAG, SIZE_DURATION_TICKS);

        ServerLevel sl = player.serverLevel();
        sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                player.getX(), player.getY() + 1.0, player.getZ(), 24, 0.7, 0.9, 0.7, 0.05);
        sl.playSound(null, player.blockPosition(),
                com.sakurarina.sakuramemorial.sound.ModSounds.WONDERLAND_GROW.get(),
                SoundSource.PLAYERS, 0.9F, 1.0F);
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.size_grown")
                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                true);
    }

    public static void applyDrinkMe(ServerPlayer player) {
        double currentMod = getCurrentScaleModifierAmount(player);
        if (currentMod > 0.01D) {
            clearSizeModifiers(player, true);
            return;
        }
        setModifier(player.getAttribute(Attributes.SCALE), SCALE_ID, -0.50D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        removeModifier(player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE), BLOCK_REACH_ID);
        removeModifier(player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE), ENTITY_REACH_ID);
        removeModifier(player.getAttribute(Attributes.STEP_HEIGHT), STEP_HEIGHT_ID);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, SIZE_DURATION_TICKS, 1));
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, SIZE_DURATION_TICKS, 1));
        player.getPersistentData().putInt(SIZE_TICKS_TAG, SIZE_DURATION_TICKS);

        ServerLevel sl = player.serverLevel();
        sl.sendParticles(ParticleTypes.END_ROD,
                player.getX(), player.getY() + 0.6, player.getZ(), 20, 0.45, 0.5, 0.45, 0.04);
        sl.playSound(null, player.blockPosition(),
                com.sakurarina.sakuramemorial.sound.ModSounds.WONDERLAND_SHRINK.get(),
                SoundSource.PLAYERS, 0.9F, 1.0F);
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.size_shrunk")
                        .withStyle(ChatFormatting.AQUA),
                true);
    }

    public static void clearSizeModifiers(Player player, boolean notify) {
        removeModifier(player.getAttribute(Attributes.SCALE), SCALE_ID);
        removeModifier(player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE), BLOCK_REACH_ID);
        removeModifier(player.getAttribute(Attributes.ENTITY_INTERACTION_RANGE), ENTITY_REACH_ID);
        removeModifier(player.getAttribute(Attributes.STEP_HEIGHT), STEP_HEIGHT_ID);
        player.getPersistentData().remove(SIZE_TICKS_TAG);
        if (notify && player instanceof ServerPlayer sp) {
            sp.serverLevel().playSound(null, sp.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE,
                    SoundSource.PLAYERS, 0.7F, 1.0F);
            sp.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.size_restored")
                            .withStyle(ChatFormatting.WHITE),
                    true);
        }
    }

    private static double getCurrentScaleModifierAmount(Player player) {
        AttributeInstance attr = player.getAttribute(Attributes.SCALE);
        if (attr == null) {
            return 0.0D;
        }
        AttributeModifier mod = attr.getModifier(SCALE_ID);
        return mod != null ? mod.amount() : 0.0D;
    }

    private static void setModifier(
            AttributeInstance attr,
            ResourceLocation id,
            double amount,
            AttributeModifier.Operation op
    ) {
        if (attr != null) {
            attr.addOrReplacePermanentModifier(new AttributeModifier(id, amount, op));
        }
    }

    private static void removeModifier(AttributeInstance attr, ResourceLocation id) {
        if (attr != null) {
            attr.removeModifier(id);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        int remaining = player.getPersistentData().getInt(SIZE_TICKS_TAG);
        if (remaining > 0) {
            remaining--;
            if (remaining <= 0) {
                clearSizeModifiers(player, true);
            } else {
                player.getPersistentData().putInt(SIZE_TICKS_TAG, remaining);
            }
        }
        if (player.tickCount % 20 == 0) {
            WhiteRabbitPocketWatchItem.tickEquippedWatch(player);
        }
        tickRedQueenTrial(player);
    }

    private static void tickRedQueenTrial(ServerPlayer player) {
        RedQueenRunTrial trial = RED_QUEEN_TRIALS.get(player.getUUID());
        if (trial == null) {
            return;
        }
        if (!player.isAlive() || player.isDeadOrDying() || player.isSpectator()
                || !player.serverLevel().dimension().equals(trial.dimension)) {
            RED_QUEEN_TRIALS.remove(player.getUUID());
            return;
        }
        ServerLevel sl = player.serverLevel();
        long elapsed = sl.getGameTime() - trial.startTick;
        double dx = player.getX() - trial.lastX;
        double dz = player.getZ() - trial.lastZ;
        double horizDist = Math.hypot(dx, dz);
        // Anti-teleportation check: ignore sudden Blink / Ender Pearl / /tp jumps
        if (horizDist > 0.01D && horizDist <= 3.5D) {
            trial.distance += horizDist;
        }
        trial.lastX = player.getX();
        trial.lastZ = player.getZ();

        if (trial.distance >= RED_QUEEN_TRIAL_GOAL) {
            RED_QUEEN_TRIALS.remove(player.getUUID());
            RED_QUEEN_COOLDOWNS.put(player.getUUID(), sl.getGameTime() + RED_QUEEN_COOLDOWN_TICKS);
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 3600, 2));
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 3600, 1));
            float roll = player.getRandom().nextFloat();
            ItemStack prize;
            if (roll < 0.20F) {
                prize = new ItemStack(ModItems.WONDERLAND_MUSIC_DISC.get());
            } else if (roll < 0.35F) {
                prize = new ItemStack(ModItems.WHITE_RABBIT_POCKET_WATCH.get());
            } else if (roll < 0.70F) {
                prize = new ItemStack(ModItems.LOOKING_GLASS_CRYSTAL.get(), 4);
            } else {
                prize = new ItemStack(ModItems.WONDERLAND_TEA.get(), 2);
            }
            Component prizeLabel = giveRewardAndFormatName(player, prize);
            sl.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS, 1.0F, 1.15F);
            sl.sendParticles(ParticleTypes.TOTEM_OF_UNDYING,
                    player.getX(), player.getY() + 1.1, player.getZ(), 28, 0.6, 0.7, 0.6, 0.2);
            sl.sendParticles(ParticleTypes.FLAME,
                    player.getX(), player.getY() + 0.5, player.getZ(), 18, 0.5, 0.4, 0.5, 0.05);
            player.sendSystemMessage(
                    Component.translatable("message.sakuramemorial.wonderland.red_queen_trial_win", prizeLabel)
                            .withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            return;
        }
        if (elapsed >= RED_QUEEN_TRIAL_TICKS) {
            RED_QUEEN_TRIALS.remove(player.getUUID());
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.red_queen_trial_fail")
                            .withStyle(ChatFormatting.RED),
                    true);
            return;
        }
        if (elapsed % 10L == 0L) {
            int secsLeft = (int) Math.max(1L, (RED_QUEEN_TRIAL_TICKS - elapsed + 19L) / 20L);
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.red_queen_trial_progress",
                                    String.format("%.1f", trial.distance), secsLeft)
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true);
        }
    }

    @SubscribeEvent
    public static void onFinishMilk(LivingEntityUseItemEvent.Finish event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getItem().is(Items.MILK_BUCKET)) {
            if (player.getPersistentData().getInt(SIZE_TICKS_TAG) > 0
                    || Math.abs(getCurrentScaleModifierAmount(player)) > 0.01D) {
                clearSizeModifiers(player, true);
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp
                && RED_QUEEN_TRIALS.remove(sp.getUUID()) != null) {
            sp.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.red_queen_trial_fail")
                            .withStyle(ChatFormatting.RED),
                    true);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.isWasDeath()) {
            RED_QUEEN_TRIALS.remove(event.getEntity().getUUID());
            clearSizeModifiers(event.getEntity(), false);
        } else {
            int rem = event.getOriginal().getPersistentData().getInt(SIZE_TICKS_TAG);
            if (rem > 0) {
                event.getEntity().getPersistentData().putInt(SIZE_TICKS_TAG, rem);
            }
        }
    }

    @SubscribeEvent
    public static void onBreakRedRose(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.isCreative()) {
            return;
        }
        if (!event.getState().is(ModBlocks.WONDERLAND_RED_ROSE.get())) {
            return;
        }
        List<CardSoldierEntity> guards = player.serverLevel().getEntitiesOfClass(
                CardSoldierEntity.class,
                new AABB(event.getPos()).inflate(10.0D, 5.0D, 10.0D),
                CardSoldierEntity::isAlive
        );
        if (!guards.isEmpty()) {
            for (CardSoldierEntity guard : guards) {
                guard.setTarget(player);
            }
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.card_soldier_rose_anger")
                            .withStyle(ChatFormatting.RED),
                    true);
        }
    }
}
