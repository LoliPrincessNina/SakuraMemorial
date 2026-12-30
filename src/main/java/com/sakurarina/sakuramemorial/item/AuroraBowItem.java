package com.sakurarina.sakuramemorial.item;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.features.IGridLinkableHandler;
import appeng.api.ids.AEComponents;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.networking.IGrid;
import com.sakurarina.sakuramemorial.entity.AuroraArrowEntity;
import com.sakurarina.sakuramemorial.entity.CrystalArrowEntity;
import com.sakurarina.sakuramemorial.entity.ExplosiveArrowEntity;
import com.sakurarina.sakuramemorial.entity.ReboundArrowEntity;
import com.sakurarina.sakuramemorial.entity.SkyArrowEntity;
import com.sakurarina.sakuramemorial.event.AuroraBowEvents;
import com.sakurarina.sakuramemorial.network.SyncAuroraBowCooldownPayload;
import com.sakurarina.sakuramemorial.util.WirelessLinkHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Aurora Bow (棱光晶弓) — Endgame AE-powered crystalline bow with four distinct arrow modes.
 * <ul>
 *     <li>AE Energy Capacity: 8,192,000 AE (auto-refills via AE2 Wireless Access Point)</li>
 *     <li>Left-Click: Crystal Arrow (1,000 AE / 1,500 AE with Multishot, 0.6s vanilla cooldown, 30 ± 5 dmg, no gravity)</li>
 *     <li>Short Right-Click (≤ 7 ticks): Explosive Arrow (16,000 AE, 5s CD, 30 ± 5 direct + 50 explosion dmg)</li>
 *     <li>Sneak + Right-Click: Rebound Arrow (16,000 AE, 5s CD, 30 ± 5 dmg, no gravity, 10 bounces)</li>
 *     <li>Charged Right-Click (> 7 ticks): Sky Arrow (2,000 AE/arrow, 5s CD, 5~16 arrows, fixed 15 dmg/arrow)</li>
 * </ul>
 */
public class AuroraBowItem extends Item implements IAEItemPowerStorage, IDynamicNameItem {

    public static final double MAX_POWER = 8_192_000.0;
    public static final double NORMAL_ENERGY_COST = 1_000.0;
    public static final double MULTISHOT_ENERGY_COST = 1_500.0;
    public static final double EXPLOSIVE_ENERGY_COST = 16_000.0;
    public static final double REBOUND_ENERGY_COST = 16_000.0;
    public static final double SKY_ARROW_ENERGY_COST = 2_000.0;

    public static final int LEFT_CLICK_COOLDOWN_TICKS = 12; // 0.6 seconds
    public static final int SKILL_COOLDOWN_TICKS = 100;     // 5.0 seconds
    public static final int SHORT_PRESS_MAX_TICKS = 7;      // <= 7 ticks -> Explosive Arrow; > 7 ticks -> Sky Arrow
    public static final int SKY_FULL_CHARGE_TICKS = 30;     // 1.5 seconds -> max 16 Sky Arrows
    public static final int SKY_MIN_ARROWS = 5;
    public static final int SKY_MAX_ARROWS = 16;

    private static final int MAX_USE_DURATION = 72_000;
    private static final double CHARGE_RATE = 128_000.0;

    private static final double SKY_MAX_RAYCAST_RANGE = 256.0;
    private static final int SKY_OPEN_HEIGHT_CHECK = 20;

    private static final ItemStack DUMMY_BOW = new ItemStack(Items.BOW);
    private static final ItemStack DUMMY_CROSSBOW = new ItemStack(Items.CROSSBOW);

    private static final DustParticleOptions CYAN_CHARGE_DUST =
            new DustParticleOptions(new Vector3f(0.25F, 0.85F, 1.00F), 1.0F);
    private static final DustParticleOptions BLUE_CHARGE_DUST =
            new DustParticleOptions(new Vector3f(0.20F, 0.55F, 1.00F), 1.15F);

    public static final IGridLinkableHandler LINKABLE_HANDLER = new IGridLinkableHandler() {
        @Override
        public boolean canLink(ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() instanceof AuroraBowItem;
        }

        @Override
        public void link(ItemStack itemStack, GlobalPos pos) {
            WirelessLinkHelper.onLink(itemStack, pos);
        }

        @Override
        public void unlink(ItemStack itemStack) {
            WirelessLinkHelper.onUnlink(itemStack);
        }
    };

    public AuroraBowItem() {
        super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC));
    }

    // ==================== Flowing Neon Name ====================

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return CosmiliteOmniToolItem.buildStaticNeonName(super.getName(stack));
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return CosmiliteOmniToolItem.buildDynamicNeonName(base, italic);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    // ==================== State Helpers ====================

    public static boolean hasPowerForNormalAttack(ItemStack stack) {
        return stack.getItem() instanceof AuroraBowItem bow
                && bow.getAECurrentPower(stack) >= NORMAL_ENERGY_COST;
    }

    @Nullable
    public static GlobalPos getLinkedPosition(ItemStack stack) {
        return stack.get(AEComponents.WIRELESS_LINK_TARGET);
    }

    // ==================== Wireless Auto-Refill ====================

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int pulseInterval = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getWirelessRefillIntervalTicks();
        if (serverLevel.getGameTime() % pulseInterval != 0) {
            return;
        }
        IGrid grid = WirelessLinkHelper.syncAndResolveLinkedGrid(serverLevel, stack);
        if (grid == null) {
            return;
        }
        double currentPower = getAECurrentPower(stack);
        if (currentPower >= MAX_POWER - 1e-6) {
            return;
        }
        double refillAe = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .computeWirelessAeRefillPerPulse(MAX_POWER);
        double needed = Math.min(MAX_POWER - currentPower, refillAe);
        double extracted = grid.getEnergyService().extractAEPower(needed, Actionable.MODULATE, PowerMultiplier.CONFIG);
        if (extracted > 0.0) {
            injectAEPower(stack, extracted, Actionable.MODULATE);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    // ==================== Indestructible & Enchantment Rules ====================

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return false;
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        // AE-powered bow never takes durability damage
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 22;
    }

    private static boolean isForbiddenEnchantment(Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.QUICK_CHARGE)
                || enchantment.is(Enchantments.INFINITY)
                || enchantment.is(Enchantments.MENDING);
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        if (isForbiddenEnchantment(enchantment)) {
            return false;
        }
        if (super.supportsEnchantment(stack, enchantment)) {
            return true;
        }
        return DUMMY_BOW.supportsEnchantment(enchantment) || DUMMY_CROSSBOW.supportsEnchantment(enchantment);
    }

    @Override
    public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment) {
        if (isForbiddenEnchantment(enchantment)) {
            return false;
        }
        return supportsEnchantment(stack, enchantment);
    }

    private static int getEnchantLevel(ItemStack stack, Level level, ResourceKey<Enchantment> key) {
        try {
            Holder<Enchantment> holder = level.registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(key);
            return stack.getEnchantmentLevel(holder);
        } catch (Exception ignored) {
            return 0;
        }
    }

    // ==================== Left-Click Primary Attack: Crystal Arrow ====================

    public void tryFireCrystalArrow(ServerLevel level, Player player, ItemStack stack) {
        if (player.isSpectator() || player.getCooldowns().isOnCooldown(this)) {
            return;
        }

        boolean creative = player.getAbilities().instabuild;
        int multishotLevel = getEnchantLevel(stack, level, Enchantments.MULTISHOT);
        boolean multishot = multishotLevel > 0;
        double energyCost = multishot ? MULTISHOT_ENERGY_COST : NORMAL_ENERGY_COST;

        if (!creative && getAECurrentPower(stack) < energyCost) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.aurora_bow.no_energy_normal",
                            NumberFormat.getIntegerInstance(Locale.ROOT).format(Math.round(energyCost)))
                            .withStyle(ChatFormatting.RED),
                    true);
            return;
        }

        int power = getEnchantLevel(stack, level, Enchantments.POWER);
        int punch = getEnchantLevel(stack, level, Enchantments.PUNCH);
        boolean flame = getEnchantLevel(stack, level, Enchantments.FLAME) > 0;
        int piercing = getEnchantLevel(stack, level, Enchantments.PIERCING);

        float[] yawOffsets = multishot ? new float[]{-10.0F, 0.0F, 10.0F} : new float[]{0.0F};
        for (float yawOffset : yawOffsets) {
            CrystalArrowEntity arrow = new CrystalArrowEntity(player, level, stack);
            arrow.configureCombat(30.0, true, power, punch, flame, piercing);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot() + yawOffset, 0.0F, 3.2F, 0.4F);
            level.addFreshEntity(arrow);
        }

        if (!creative) {
            extractAEPower(stack, energyCost, Actionable.MODULATE);
        }
        int leftCd = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getAuroraBowCrystalArrowCooldownTicks();
        if (leftCd > 0) {
            player.getCooldowns().addCooldown(this, leftCd);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.9F,
                1.25F + level.getRandom().nextFloat() * 0.2F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.45F, 1.7F);
    }

    // ==================== Right-Click Skills ====================

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return InteractionResult.PASS;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return MAX_USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean creative = player.getAbilities().instabuild;

        // Sneak + Right-Click: Rebound Arrow
        if (player.isShiftKeyDown()) {
            if (!creative && getAECurrentPower(stack) < REBOUND_ENERGY_COST) {
                if (!level.isClientSide) {
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.aurora_bow.no_energy_rebound")
                                    .withStyle(ChatFormatting.RED),
                            true);
                }
                return InteractionResultHolder.fail(stack);
            }
            if (level.isClientSide) {
                return InteractionResultHolder.success(stack);
            }
            if (!(level instanceof ServerLevel serverLevel)) {
                return InteractionResultHolder.pass(stack);
            }

            long now = serverLevel.getGameTime();
            long remaining = AuroraBowEvents.getReboundRemainingTicks(player.getUUID(), now);
            if (remaining > 0 && !creative) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.aurora_bow.rebound_cooldown",
                                String.format(Locale.ROOT, "%.1f", remaining / 20.0))
                                .withStyle(ChatFormatting.YELLOW),
                        true);
                return InteractionResultHolder.fail(stack);
            }

            int power = getEnchantLevel(stack, serverLevel, Enchantments.POWER);
            int punch = getEnchantLevel(stack, serverLevel, Enchantments.PUNCH);
            boolean flame = getEnchantLevel(stack, serverLevel, Enchantments.FLAME) > 0;

            ReboundArrowEntity arrow = new ReboundArrowEntity(player, serverLevel, stack);
            // Rebound Arrow always pierces natively; Piercing enchantment does not apply
            arrow.configureCombat(30.0, true, power, punch, flame, 0);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 3.2F, 0.2F);
            serverLevel.addFreshEntity(arrow);

            if (!creative) {
                extractAEPower(stack, REBOUND_ENERGY_COST, Actionable.MODULATE);
                int reboundCd = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                        .getAuroraBowReboundArrowCooldownTicks();
                if (reboundCd > 0) {
                    AuroraBowEvents.setReboundCooldown(player.getUUID(), now + reboundCd);
                }
                syncCooldownToClient(player, now);
            }

            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.35F);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.4F);
            player.swing(hand, true);
            return InteractionResultHolder.consume(stack);
        }

        // Non-Sneak Right-Click: start bow draw (<= 7 ticks -> Explosive Arrow; > 7 ticks -> Sky Arrow)
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int usedTicks = getUseDuration(stack, livingEntity) - remainingUseDuration;
        if (usedTicks == SHORT_PRESS_MAX_TICKS + 1) {
            serverLevel.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65F, 1.3F);
            serverLevel.sendParticles(CYAN_CHARGE_DUST,
                    livingEntity.getX(), livingEntity.getY() + 1.1, livingEntity.getZ(),
                    6, 0.35, 0.35, 0.35, 0.0);
        } else if (usedTicks == SKY_FULL_CHARGE_TICKS) {
            serverLevel.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.85F, 1.8F);
            serverLevel.sendParticles(BLUE_CHARGE_DUST,
                    livingEntity.getX(), livingEntity.getY() + 1.2, livingEntity.getZ(),
                    14, 0.45, 0.45, 0.45, 0.0);
        } else if (usedTicks > SHORT_PRESS_MAX_TICKS && usedTicks < SKY_FULL_CHARGE_TICKS && usedTicks % 4 == 0) {
            serverLevel.sendParticles(BLUE_CHARGE_DUST,
                    livingEntity.getX(), livingEntity.getY() + 1.1, livingEntity.getZ(),
                    3, 0.35, 0.3, 0.35, 0.0);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel) || !(livingEntity instanceof Player player)) {
            return;
        }

        int usedTicks = getUseDuration(stack, livingEntity) - timeCharged;
        boolean creative = player.getAbilities().instabuild;
        long now = serverLevel.getGameTime();

        if (usedTicks <= SHORT_PRESS_MAX_TICKS) {
            performExplosiveArrow(serverLevel, player, stack, creative, now);
        } else {
            performSkyArrowBarrage(serverLevel, player, stack, usedTicks, creative, now);
        }
    }

    private void performExplosiveArrow(ServerLevel level, Player player, ItemStack stack, boolean creative, long now) {
        if (!creative && getAECurrentPower(stack) < EXPLOSIVE_ENERGY_COST) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.aurora_bow.no_energy_explosive")
                            .withStyle(ChatFormatting.RED),
                    true);
            return;
        }

        long remaining = AuroraBowEvents.getExplosiveRemainingTicks(player.getUUID(), now);
        if (remaining > 0 && !creative) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.aurora_bow.explosive_cooldown",
                            String.format(Locale.ROOT, "%.1f", remaining / 20.0))
                            .withStyle(ChatFormatting.GOLD),
                    true);
            return;
        }

        int power = getEnchantLevel(stack, level, Enchantments.POWER);
        int punch = getEnchantLevel(stack, level, Enchantments.PUNCH);
        boolean flame = getEnchantLevel(stack, level, Enchantments.FLAME) > 0;

        ExplosiveArrowEntity arrow = new ExplosiveArrowEntity(player, level, stack);
        // Explosive Arrow ignores Piercing enchantment
        arrow.configureCombat(30.0, true, power, punch, flame, 0);
        arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.8F, 0.3F);
        level.addFreshEntity(arrow);

        if (!creative) {
            extractAEPower(stack, EXPLOSIVE_ENERGY_COST, Actionable.MODULATE);
            int explosiveCd = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getAuroraBowExplosiveArrowCooldownTicks();
            if (explosiveCd > 0) {
                AuroraBowEvents.setExplosiveCooldown(player.getUUID(), now + explosiveCd);
            }
            syncCooldownToClient(player, now);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 0.9F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.55F, 1.25F);
    }

    private void performSkyArrowBarrage(
            ServerLevel level,
            Player player,
            ItemStack stack,
            int usedTicks,
            boolean creative,
            long now
    ) {
        long remaining = AuroraBowEvents.getSkyRemainingTicks(player.getUUID(), now);
        if (remaining > 0 && !creative) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.aurora_bow.sky_cooldown",
                            String.format(Locale.ROOT, "%.1f", remaining / 20.0))
                            .withStyle(ChatFormatting.AQUA),
                    true);
            return;
        }

        double chargeProgress = Mth.clamp(
                (usedTicks - (SHORT_PRESS_MAX_TICKS + 1)) / (double) (SKY_FULL_CHARGE_TICKS - (SHORT_PRESS_MAX_TICKS + 1)),
                0.0, 1.0);
        int desiredArrows = Mth.clamp(
                SKY_MIN_ARROWS + (int) Math.round(chargeProgress * (SKY_MAX_ARROWS - SKY_MIN_ARROWS)),
                SKY_MIN_ARROWS, SKY_MAX_ARROWS);

        int affordableArrows = creative
                ? desiredArrows
                : (int) Math.floor((getAECurrentPower(stack) + 1e-6) / SKY_ARROW_ENERGY_COST);
        if (!creative && affordableArrows < SKY_MIN_ARROWS) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.aurora_bow.no_energy_sky")
                            .withStyle(ChatFormatting.RED),
                    true);
            return;
        }

        int actualArrows = Math.min(desiredArrows, affordableArrows);
        SkyTarget target = resolveSkyTarget(level, player);

        int power = getEnchantLevel(stack, level, Enchantments.POWER);
        int punch = getEnchantLevel(stack, level, Enchantments.PUNCH);
        boolean flame = getEnchantLevel(stack, level, Enchantments.FLAME) > 0;
        int piercing = getEnchantLevel(stack, level, Enchantments.PIERCING);

        for (int i = 0; i < actualArrows; i++) {
            double ox = 0.0;
            double oz = 0.0;
            if (i > 0) {
                double angle = level.getRandom().nextDouble() * Math.PI * 2.0;
                double radius = 0.25 + level.getRandom().nextDouble() * 1.25;
                ox = Math.cos(angle) * radius;
                oz = Math.sin(angle) * radius;
            }
            double spawnX = target.pos.x + ox;
            double spawnZ = target.pos.z + oz;
            double spawnY = computeSkyArrowSpawnY(level, spawnX, target.pos.y, spawnZ, target.topY, i);

            SkyArrowEntity arrow = new SkyArrowEntity(player, spawnX, spawnY, spawnZ, level, stack);
            arrow.configureCombat(15.0, false, power, punch, flame, piercing);
            arrow.shoot(0.0, -1.0, 0.0, 2.6F, 0.0F);
            level.addFreshEntity(arrow);

            level.sendParticles(BLUE_CHARGE_DUST, spawnX, spawnY, spawnZ, 2, 0.1, 0.1, 0.1, 0.0);
        }

        if (!creative) {
            extractAEPower(stack, actualArrows * SKY_ARROW_ENERGY_COST, Actionable.MODULATE);
            int skyCd = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getAuroraBowSkyArrowCooldownTicks();
            if (skyCd > 0) {
                AuroraBowEvents.setSkyCooldown(player.getUUID(), now + skyCd);
            }
            syncCooldownToClient(player, now);
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.45F);
        level.playSound(null, target.pos.x, target.pos.y, target.pos.z,
                SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS, 0.55F, 1.7F);
    }

    private record SkyTarget(Vec3 pos, double topY) {
    }

    /**
     * Raycasts along the player's crosshair through loaded chunks only, finding either
     * a targeted entity, a targeted block, or the furthest loaded point along the ray.
     */
    private static SkyTarget resolveSkyTarget(ServerLevel level, Player player) {
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();

        // Clamp max ray distance to loaded chunks
        double maxLoadedDist = 0.0;
        for (double d = 4.0; d <= SKY_MAX_RAYCAST_RANGE; d += 4.0) {
            Vec3 probe = eye.add(look.scale(d));
            if (!level.isLoaded(BlockPos.containing(probe))) {
                break;
            }
            maxLoadedDist = d;
        }
        if (maxLoadedDist <= 0.0) {
            return new SkyTarget(player.position().add(look.scale(4.0)), player.getY() + 1.0);
        }

        Vec3 rayEnd = eye.add(look.scale(maxLoadedDist));
        BlockHitResult blockHit = level.clip(new ClipContext(
                eye, rayEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 effectiveEnd = blockHit.getType() != HitResult.Type.MISS ? blockHit.getLocation() : rayEnd;
        double maxDistSq = eye.distanceToSqr(effectiveEnd);

        AABB searchBox = player.getBoundingBox().expandTowards(look.scale(maxLoadedDist)).inflate(1.5);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                level,
                player,
                eye,
                effectiveEnd,
                searchBox,
                e -> !e.isSpectator() && e.isPickable() && !AuroraArrowEntity.isProtectedFromOwner(player, e),
                0.3F
        );

        if (entityHit != null && eye.distanceToSqr(entityHit.getLocation()) <= maxDistSq) {
            Entity target = entityHit.getEntity();
            AABB box = target.getBoundingBox();
            Vec3 center = new Vec3(target.getX(), (box.minY + box.maxY) * 0.5, target.getZ());
            return new SkyTarget(center, box.maxY);
        }

        if (blockHit.getType() != HitResult.Type.MISS) {
            Vec3 loc = blockHit.getLocation();
            return new SkyTarget(loc, loc.y + 0.25);
        }

        return new SkyTarget(rayEnd, rayEnd.y);
    }

    /**
     * Computes spawn Y for a Sky Arrow above (x, baseY, z):
     * <ul>
     *     <li>Open sky: spawns high overhead (baseY + 16..20) for a dramatic rain of arrows.</li>
     *     <li>Ceiling overhead: spawns at the highest air block strictly below the first obstructing ceiling block.</li>
     *     <li>Completely enclosed (no air above target): spawns directly inside the target's hitbox at {@code baseY}.</li>
     * </ul>
     */
    private static double computeSkyArrowSpawnY(
            ServerLevel level,
            double x,
            double baseY,
            double z,
            double targetTopY,
            int index
    ) {
        int bx = Mth.floor(x);
        int bz = Mth.floor(z);
        int startBlockY = Mth.floor(targetTopY);
        int maxScanY = Math.min(level.getMaxBuildHeight() - 1, startBlockY + SKY_OPEN_HEIGHT_CHECK);

        int highestAirY = -1;
        boolean obstructed = false;

        for (int y = startBlockY; y <= maxScanY; y++) {
            BlockPos pos = new BlockPos(bx, y, bz);
            if (!level.isLoaded(pos)) {
                break;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.getCollisionShape(level, pos).isEmpty()) {
                obstructed = true;
                break;
            }
            highestAirY = y;
        }

        if (!obstructed) {
            double stagger = (index % 5) * 0.75 + level.getRandom().nextDouble() * 0.5;
            return Math.min(level.getMaxBuildHeight() - 1.0, targetTopY + 16.0 + stagger);
        }

        if (highestAirY < startBlockY || highestAirY < 0) {
            // Completely enclosed overhead — spawn directly inside target hitbox
            return baseY;
        }

        return highestAirY + 0.65;
    }

    private static void syncCooldownToClient(Player player, long now) {
        if (player instanceof ServerPlayer serverPlayer) {
            int explosiveRem = (int) AuroraBowEvents.getExplosiveRemainingTicks(player.getUUID(), now);
            int reboundRem = (int) AuroraBowEvents.getReboundRemainingTicks(player.getUUID(), now);
            int skyRem = (int) AuroraBowEvents.getSkyRemainingTicks(player.getUUID(), now);
            PacketDistributor.sendToPlayer(serverPlayer,
                    new SyncAuroraBowCooldownPayload(explosiveRem, reboundRem, skyRem));
        }
    }

    // ==================== IAEItemPowerStorage ====================

    @Override
    public double injectAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0) {
            return 0;
        }
        double current = getAECurrentPower(stack);
        double max = getAEMaxPower(stack);
        double accepted = Math.min(amount, max - current);
        if (accepted > 0 && mode == Actionable.MODULATE) {
            setAECurrentPower(stack, current + accepted);
        }
        return amount - accepted;
    }

    @Override
    public double extractAEPower(ItemStack stack, double amount, Actionable mode) {
        if (amount <= 0) {
            return 0;
        }
        double current = getAECurrentPower(stack);
        double extracted = Math.min(amount, current);
        if (extracted > 0 && mode == Actionable.MODULATE) {
            setAECurrentPower(stack, Math.max(0.0, current - extracted));
        }
        return extracted;
    }

    @Override
    public double getAEMaxPower(ItemStack stack) {
        return MAX_POWER;
    }

    @Override
    public double getAECurrentPower(ItemStack stack) {
        Double val = stack.get(ModDataComponents.STORED_ENERGY.get());
        return val != null ? Mth.clamp(val, 0.0, MAX_POWER) : 0.0;
    }

    private static void setAECurrentPower(ItemStack stack, double power) {
        stack.set(ModDataComponents.STORED_ENERGY.get(), Mth.clamp(power, 0.0, MAX_POWER));
    }

    @Override
    public AccessRestriction getPowerFlow(ItemStack stack) {
        return AccessRestriction.READ_WRITE;
    }

    @Override
    public double getChargeRate(ItemStack stack) {
        return CHARGE_RATE;
    }

    // ==================== Energy Bar & Tooltip (matching Cryo-Saber layout) ====================

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        double ratio = getAECurrentPower(stack) / getAEMaxPower(stack);
        return Mth.clamp((int) Math.round(ratio * 13.0), 0, 13);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xFF8CC4; // Sakura pink AE energy bar
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.ROOT);
        double curEnergy = getAECurrentPower(stack);
        long curAe = Math.round(curEnergy);
        long maxAe = Math.round(getAEMaxPower(stack));

        // Flavor quote
        tooltip.add(Component.translatable("tooltip.sakuramemorial.aurora_bow.quote")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));

        // AE Energy readout
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.aurora_bow.energy",
                fmt.format(curAe), fmt.format(maxAe)).withStyle(ChatFormatting.LIGHT_PURPLE));

        // Power status readout
        if (hasPowerForNormalAttack(stack)) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.aurora_bow.state_powered")
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.aurora_bow.state_offline")
                    .withStyle(ChatFormatting.RED));
        }

        // Wireless Access Point link readout
        GlobalPos linked = getLinkedPosition(stack);
        if (linked != null) {
            BlockPos p = linked.pos();
            String dim = linked.dimension().location().toString();
            tooltip.add(Component.translatable(
                    "tooltip.sakuramemorial.memory_card.wireless_linked",
                    p.getX(), p.getY(), p.getZ(), dim
            ).withStyle(WirelessLinkHelper.isNetworkOnline(stack) ? ChatFormatting.GREEN : ChatFormatting.RED));
        } else {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.wireless_unlinked")
                    .withStyle(ChatFormatting.GRAY));
        }

        // Three right-click skill lines with live cooldown / ready / unavailable status
        Level tipLevel = context.level();
        long now = tipLevel != null ? tipLevel.getGameTime() : 0L;
        long explosiveRem = tipLevel != null ? AuroraBowEvents.getClientExplosiveRemainingTicks(now) : 0L;
        long reboundRem = tipLevel != null ? AuroraBowEvents.getClientReboundRemainingTicks(now) : 0L;
        long skyRem = tipLevel != null ? AuroraBowEvents.getClientSkyRemainingTicks(now) : 0L;

        boolean canExplosive = curEnergy >= EXPLOSIVE_ENERGY_COST;
        MutableComponent explosiveLine = Component.translatable(
                "tooltip.sakuramemorial.aurora_bow.skill_explosive",
                formatSkillStatus(canExplosive, explosiveRem)
        ).withStyle(ChatFormatting.AQUA);
        if (canExplosive && explosiveRem <= 0L) {
            explosiveLine.append(" ").append(
                    Component.translatable("tooltip.sakuramemorial.aurora_bow.skill_hint_explosive")
                            .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(explosiveLine);

        boolean canRebound = curEnergy >= REBOUND_ENERGY_COST;
        MutableComponent reboundLine = Component.translatable(
                "tooltip.sakuramemorial.aurora_bow.skill_rebound",
                formatSkillStatus(canRebound, reboundRem)
        ).withStyle(ChatFormatting.AQUA);
        if (canRebound && reboundRem <= 0L) {
            reboundLine.append(" ").append(
                    Component.translatable("tooltip.sakuramemorial.aurora_bow.skill_hint_rebound")
                            .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(reboundLine);

        boolean canSky = curEnergy >= SKY_MIN_ARROWS * SKY_ARROW_ENERGY_COST;
        MutableComponent skyLine = Component.translatable(
                "tooltip.sakuramemorial.aurora_bow.skill_sky",
                formatSkillStatus(canSky, skyRem)
        ).withStyle(ChatFormatting.AQUA);
        if (canSky && skyRem <= 0L) {
            skyLine.append(" ").append(
                    Component.translatable("tooltip.sakuramemorial.aurora_bow.skill_hint_sky")
                            .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(skyLine);
    }

    private static Component formatSkillStatus(boolean canCast, long remainingTicks) {
        if (!canCast) {
            return Component.translatable("tooltip.sakuramemorial.cryo_saber.skill_unavailable")
                    .withStyle(ChatFormatting.RED);
        }
        if (remainingTicks > 0L) {
            return Component.translatable(
                    "tooltip.sakuramemorial.cryo_saber.skill_cooldown",
                    remainingTicks,
                    String.format(Locale.ROOT, "%.1f", remainingTicks / 20.0)
            ).withStyle(ChatFormatting.AQUA);
        }
        return Component.translatable("tooltip.sakuramemorial.cryo_saber.skill_ready")
                .withStyle(ChatFormatting.GREEN);
    }
}
