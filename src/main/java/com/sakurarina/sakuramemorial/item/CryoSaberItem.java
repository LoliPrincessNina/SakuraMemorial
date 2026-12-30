package com.sakurarina.sakuramemorial.item;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.features.IGridLinkableHandler;
import appeng.api.ids.AEComponents;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.storage.MEStorage;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.IcyEntity;
import com.sakurarina.sakuramemorial.entity.ModEntities;
import com.sakurarina.sakuramemorial.event.CryoSaberEvents;
import com.sakurarina.sakuramemorial.event.IcyEvents;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.sakurarina.sakuramemorial.network.SyncCryoSaberCooldownPayload;
import com.sakurarina.sakuramemorial.util.WirelessLinkHelper;
import com.sakurarina.sakuramemorial.worlddata.IcySavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Cryo-Saber (霜華光劍) — Endgame dual-tank AE energy & Glacial Aether weapon.
 * <ul>
 * <li>AE Energy Tank: 8,192,000 AE (no durability; 1,000 AE/hit, 1,000
 * AE/deflect, 500 AE/axe or hoe block with Unbreaking support, 80,000
 * AE/skill)</li>
 * <li>Glacial Aether Tank: 256,000 mB (50 mB per successful entity freeze;
 * 1,000 mB per Cryo Burst; required &gt; 0 mB for full blade, sweep, deflect,
 * axe &amp; hoe)</li>
 * <li>AE2 Wireless Access Point linking: auto-refills both AE energy and
 * Glacial Aether from the linked ME network</li>
 * <li>Degraded Short-Blade mode: triggered when Glacial Aether == 0 mB or AE is
 * depleted</li>
 * <li>Idle projectile reflection: reflects hostile projectiles along their
 * incoming path when held and attack bar is full</li>
 * <li>Skills: Right-Click Glacial Iaijutsu (7.5s CD, 80k AE), Shift +
 * Right-Click
 * Cryo Burst (7.5s CD, 80k AE, 1,000 mB Glacial Aether)</li>
 * </ul>
 */
public class CryoSaberItem extends Item implements IAEItemPowerStorage, IDynamicNameItem {

    public static final double MAX_POWER = 8_192_000.0;
    public static final int MAX_FLUID = 256_000;

    public static final double ATTACK_ENERGY_COST = 1_000.0;
    public static final double DEFLECT_ENERGY_COST = 1_000.0;
    public static final double AXE_ENERGY_COST = 500.0;
    public static final double SKILL_ENERGY_COST = 80_000.0;
    public static final double SUMMON_ICY_ENERGY_THRESHOLD = 100_000.0;
    public static final double SUMMON_ICY_ENERGY_COST = 100_000.0;
    public static final int FREEZE_FLUID_COST = 50;
    public static final int CRYO_BURST_FLUID_COST = 1_000;
    public static final int SUMMON_ICY_FLUID_REQUIRED = 8_000;

    public static final int CHARGE_THRESHOLD = 10; // ticks held to trigger Summon / Recall Icy
    private static final int MAX_USE_DURATION = 72_000;

    public static final int CRYO_BURST_COOLDOWN_TICKS = 100; // 5 seconds
    public static final int IAIJUTSU_COOLDOWN_TICKS = 100; // 5 seconds

    private static final double CHARGE_RATE = 128_000.0;

    // Powered without Glacial Aether: 16 attack damage (1 + 15), 1.6 attack speed (4.0 - 2.4)
    private static final double NO_FLUID_ATTACK_DAMAGE = 15.0;
    private static final double NO_FLUID_ATTACK_SPEED = -2.4;
    // Powered with Glacial Aether (Full Blade): 24 attack damage (1 + 23), 2.0 attack speed (4.0 - 2.0)
    private static final double FULL_BLADE_ATTACK_DAMAGE = 23.0;
    private static final double FULL_BLADE_ATTACK_SPEED = -2.0;
    private static final double BONUS_ENTITY_REACH = 2.0; // 3.0 base + 2.0 = 5.0 blocks reach

    private static final ResourceLocation REACH_MODIFIER_ID = ResourceLocation
            .fromNamespaceAndPath(SakuraMemorial.MOD_ID, "cryo_saber_entity_reach");

    private static final ItemAttributeModifiers POWERED_MODIFIERS = ItemAttributeModifiers.builder()
            .add(
                    Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(BASE_ATTACK_DAMAGE_ID, FULL_BLADE_ATTACK_DAMAGE,
                            AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND)
            .add(
                    Attributes.ATTACK_SPEED,
                    new AttributeModifier(BASE_ATTACK_SPEED_ID, FULL_BLADE_ATTACK_SPEED,
                            AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND)
            .add(
                    Attributes.ENTITY_INTERACTION_RANGE,
                    new AttributeModifier(REACH_MODIFIER_ID, BONUS_ENTITY_REACH, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND)
            .build();

    private static final ItemAttributeModifiers POWERED_NO_REACH_MODIFIERS = ItemAttributeModifiers.builder()
            .add(
                    Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(BASE_ATTACK_DAMAGE_ID, NO_FLUID_ATTACK_DAMAGE,
                            AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND)
            .add(
                    Attributes.ATTACK_SPEED,
                    new AttributeModifier(BASE_ATTACK_SPEED_ID, NO_FLUID_ATTACK_SPEED,
                            AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND)
            .build();

    private static final ItemStack DUMMY_DIAMOND_SWORD = new ItemStack(Items.DIAMOND_SWORD);
    private static final ItemStack DUMMY_DIAMOND_AXE = new ItemStack(Items.DIAMOND_AXE);
    private static final ItemStack DUMMY_DIAMOND_HOE = new ItemStack(Items.DIAMOND_HOE);

    private static final DustParticleOptions CYAN_DUST = new DustParticleOptions(new Vector3f(0.20F, 0.90F, 1.00F),
            1.3F);
    private static final DustParticleOptions ICE_WHITE_DUST = new DustParticleOptions(new Vector3f(0.85F, 0.98F, 1.00F),
            1.0F);

    public static final IGridLinkableHandler LINKABLE_HANDLER = new IGridLinkableHandler() {
        @Override
        public boolean canLink(ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() instanceof CryoSaberItem;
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

    public CryoSaberItem() {
        super(SakuraNameStyle.CRYO_SABER.applyTo(new Properties().stacksTo(1).fireResistant()));
    }

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return SakuraNameStyle.CRYO_SABER.apply(super.getName(stack));
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return SakuraNameStyle.CRYO_SABER.applyDynamic(base, italic);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    // ==================== State Helpers ====================

    public static int getStoredFluid(ItemStack stack) {
        Integer val = stack.get(ModDataComponents.STORED_FLUID.get());
        return val != null ? Mth.clamp(val, 0, MAX_FLUID) : 0;
    }

    public static void setStoredFluid(ItemStack stack, int amount) {
        stack.set(ModDataComponents.STORED_FLUID.get(), Mth.clamp(amount, 0, MAX_FLUID));
    }

    public static int addFluid(ItemStack stack, int amount, boolean simulate) {
        if (amount <= 0) {
            return 0;
        }
        int current = getStoredFluid(stack);
        int accepted = Math.min(amount, MAX_FLUID - current);
        if (accepted > 0 && !simulate) {
            setStoredFluid(stack, current + accepted);
        }
        return accepted;
    }

    public static int drainFluid(ItemStack stack, int amount, boolean simulate) {
        if (amount <= 0) {
            return 0;
        }
        int current = getStoredFluid(stack);
        int drained = Math.min(amount, current);
        if (drained > 0 && !simulate) {
            setStoredFluid(stack, current - drained);
        }
        return drained;
    }

    public static boolean hasFluid(ItemStack stack) {
        return getStoredFluid(stack) > 0;
    }

    public static boolean hasPowerForAttack(ItemStack stack) {
        return stack.getItem() instanceof CryoSaberItem item && item.getAECurrentPower(stack) >= ATTACK_ENERGY_COST;
    }

    public static boolean hasPowerForMining(ItemStack stack) {
        return stack.getItem() instanceof CryoSaberItem item && item.getAECurrentPower(stack) >= AXE_ENERGY_COST;
    }

    /**
     * Full Cryo-Saber form requires both sufficient AE power (>= 1,000 AE) and
     * Glacial Aether (> 0 mB).
     * When either is missing, the saber degrades to its short-blade form.
     */
    public static boolean isFullBlade(ItemStack stack) {
        return hasPowerForAttack(stack) && hasFluid(stack);
    }

    @Nullable
    public static GlobalPos getLinkedPosition(ItemStack stack) {
        return stack.get(AEComponents.WIRELESS_LINK_TARGET);
    }

    public static IcySummonState getIcyState(ItemStack stack) {
        IcySummonState state = stack.get(ModDataComponents.ICY_STATE.get());
        return state != null ? state : IcySummonState.NONE;
    }

    public static void setIcyState(ItemStack stack, IcySummonState state) {
        if (getIcyState(stack) != state) {
            stack.set(ModDataComponents.ICY_STATE.get(), state);
        }
    }

    // ==================== Wireless Auto-Refill & Icy Status Sync ====================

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

        // Synchronize Icy summon status (NONE / ACTIVE / UNLOADED) to DataComponent for live Tooltip display
        if (entity instanceof ServerPlayer serverPlayer) {
            MinecraftServer server = serverLevel.getServer();
            IcySummonState state = IcySavedData.get(server).resolvePlayerIcyState(server, serverPlayer.getUUID());
            setIcyState(stack, state);
        }

        IGrid grid = WirelessLinkHelper.syncAndResolveLinkedGrid(serverLevel, stack);
        if (grid == null) {
            return;
        }

        double currentPower = getAECurrentPower(stack);
        int currentFluid = getStoredFluid(stack);
        if (currentPower >= MAX_POWER - 1e-6 && currentFluid >= MAX_FLUID) {
            return;
        }

        // 1. Refill AE energy from linked ME network
        if (currentPower < MAX_POWER - 1e-6) {
            double refillAe = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .computeWirelessAeRefillPerPulse(MAX_POWER);
            double needed = Math.min(MAX_POWER - currentPower, refillAe);
            double extracted = grid.getEnergyService().extractAEPower(needed, Actionable.MODULATE,
                    PowerMultiplier.CONFIG);
            if (extracted > 0.0) {
                injectAEPower(stack, extracted, Actionable.MODULATE);
            }
        }

        // 2. Refill Glacial Aether fluid from linked ME network
        if (currentFluid < MAX_FLUID) {
            int refillFluid = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .computeWirelessFluidRefillPerPulse(MAX_FLUID);
            int neededFluid = Math.min(MAX_FLUID - currentFluid, refillFluid);
            MEStorage storage = grid.getStorageService().getInventory();
            AEFluidKey glacialKey = AEFluidKey.of(ModFluids.GLACIAL_AETHER.source().get());
            IActionSource source = entity instanceof Player player ? IActionSource.ofPlayer(player)
                    : IActionSource.empty();
            long extracted = storage.extract(glacialKey, neededFluid, Actionable.MODULATE, source);
            if (extracted > 0) {
                addFluid(stack, (int) extracted, false);
            }
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
    }

    // ==================== Attributes, Reach, Sweep, Axe & Hoe Mechanics
    // ====================

    @Override
    public boolean canAttackBlock(BlockState state, Level level, BlockPos pos, Player player) {
        return !player.isCreative();
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        if (!hasPowerForAttack(stack)) {
            return ItemAttributeModifiers.EMPTY;
        }
        return hasFluid(stack) ? POWERED_MODIFIERS : POWERED_NO_REACH_MODIFIERS;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
        if (itemAbility == ItemAbilities.SWORD_SWEEP) {
            return isFullBlade(stack);
        }
        if (itemAbility == ItemAbilities.AXE_DIG || itemAbility == ItemAbilities.HOE_DIG) {
            return hasPowerForMining(stack) && hasFluid(stack);
        }
        // Right-click block actions (strip, scrape, wax off, hoe till) are
        // intentionally forbidden
        return false;
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (!hasPowerForMining(stack) || !hasFluid(stack)) {
            return 1.0F;
        }
        if (state.is(BlockTags.MINEABLE_WITH_AXE) || state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return 12.0F;
        }
        if (state.is(Blocks.COBWEB)) {
            return 15.0F;
        }
        if (state.is(BlockTags.SWORD_EFFICIENT)) {
            return 1.5F;
        }
        return 1.0F;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        if (!hasPowerForMining(stack) || !hasFluid(stack)) {
            return false;
        }
        return state.is(BlockTags.MINEABLE_WITH_AXE)
                || state.is(BlockTags.MINEABLE_WITH_HOE)
                || state.is(Blocks.COBWEB);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (!level.isClientSide && state.getDestroySpeed(level, pos) != 0.0F) {
            boolean isToolBlock = state.is(BlockTags.MINEABLE_WITH_AXE) || state.is(BlockTags.MINEABLE_WITH_HOE);
            if (isToolBlock && hasPowerForMining(stack) && hasFluid(stack)) {
                consumeMiningEnergy(stack, AXE_ENERGY_COST, miningEntity, level);
            }
        }
        return true;
    }

    private void consumeMiningEnergy(ItemStack stack, double cost, @Nullable LivingEntity entity, Level level) {
        if (cost <= 0.0 || level.isClientSide) {
            return;
        }
        if (entity instanceof Player player && player.getAbilities().instabuild) {
            return;
        }
        int unbreakingLevel = getUnbreakingLevel(stack, level);
        if (unbreakingLevel > 0 && level.getRandom().nextInt(unbreakingLevel + 1) > 0) {
            return;
        }
        extractAEPower(stack, cost, Actionable.MODULATE);
    }

    private static int getUnbreakingLevel(ItemStack stack, Level level) {
        try {
            Holder<Enchantment> unbreaking = level.registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.UNBREAKING);
            return stack.getEnchantmentLevel(unbreaking);
        } catch (Exception ignored) {
            return 0;
        }
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return true;
    }

    @Override
    public int getEnchantmentValue(ItemStack stack) {
        return 22;
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        if (super.supportsEnchantment(stack, enchantment)) {
            return true;
        }
        return DUMMY_DIAMOND_SWORD.supportsEnchantment(enchantment)
                || DUMMY_DIAMOND_AXE.supportsEnchantment(enchantment)
                || DUMMY_DIAMOND_HOE.supportsEnchantment(enchantment);
    }

    // ==================== Active Skills ====================

    @Override
    public InteractionResult useOn(UseOnContext context) {
        // Always pass block right-click through so holding RMB on a block still starts charging
        return InteractionResult.PASS;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return MAX_USE_DURATION;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int usedTicks = getUseDuration(stack, livingEntity) - remainingUseDuration;
        if (usedTicks == CHARGE_THRESHOLD) {
            serverLevel.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75F, 1.55F);
            serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                    livingEntity.getX(), livingEntity.getY() + 1.0, livingEntity.getZ(),
                    10, 0.4, 0.4, 0.4, 0.05);
            serverLevel.sendParticles(CYAN_DUST,
                    livingEntity.getX(), livingEntity.getY() + 1.0, livingEntity.getZ(),
                    8, 0.35, 0.35, 0.35, 0.0);
        } else if (usedTicks >= 4 && usedTicks < CHARGE_THRESHOLD && usedTicks % 2 == 0) {
            serverLevel.sendParticles(CYAN_DUST,
                    livingEntity.getX(), livingEntity.getY() + 1.0, livingEntity.getZ(),
                    3, 0.35, 0.3, 0.35, 0.0);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean creative = player.getAbilities().instabuild;
        boolean shift = player.isShiftKeyDown();

        if (!shift) {
            // Non-shift right-click enters item use so short tap triggers Glacial Iaijutsu
            // and holding >= CHARGE_THRESHOLD ticks triggers Summon / Recall Icy on release.
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        // Shift + Right-Click: Cryo Burst (5s CD, 80,000 AE, 1,000 mB Glacial Aether)
        if (!creative && getAECurrentPower(stack) < SKILL_ENERGY_COST) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.cryo_saber.no_energy_skill")
                                .withStyle(ChatFormatting.RED),
                        true);
            }
            return InteractionResultHolder.fail(stack);
        }

        if (!creative && getStoredFluid(stack) < CRYO_BURST_FLUID_COST) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.cryo_saber.no_fluid_burst")
                                .withStyle(ChatFormatting.AQUA),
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
        long remaining = CryoSaberEvents.getCryoBurstRemainingTicks(player.getUUID(), now);
        if (remaining > 0 && !creative) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.cryo_saber.burst_cooldown",
                            String.format(Locale.ROOT, "%.1f", remaining / 20.0))
                            .withStyle(ChatFormatting.AQUA),
                    true);
            return InteractionResultHolder.fail(stack);
        }

        if (!creative) {
            extractAEPower(stack, SKILL_ENERGY_COST, Actionable.MODULATE);
            drainFluid(stack, CRYO_BURST_FLUID_COST, false);
            int burstCd = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getCryoSaberBurstCooldownTicks();
            if (burstCd > 0) {
                CryoSaberEvents.setCryoBurstCooldown(player.getUUID(), now + burstCd);
            }
            syncCooldownToClient(player, now);
        }
        performCryoBurst(serverLevel, player);

        player.swing(hand, true);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel) || !(livingEntity instanceof Player player)) {
            return;
        }

        int usedTicks = getUseDuration(stack, livingEntity) - timeCharged;
        InteractionHand hand = player.getUsedItemHand();

        if (usedTicks >= CHARGE_THRESHOLD) {
            performIcySummonOrRecall(serverLevel, player, stack, hand);
            return;
        }

        // Short right-click (< CHARGE_THRESHOLD): Glacial Iaijutsu
        boolean creative = player.getAbilities().instabuild;
        if (!creative && getAECurrentPower(stack) < SKILL_ENERGY_COST) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.cryo_saber.no_energy_skill")
                            .withStyle(ChatFormatting.RED),
                    true);
            return;
        }

        if (!creative && getStoredFluid(stack) < CRYO_BURST_FLUID_COST) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.cryo_saber.no_fluid_burst")
                            .withStyle(ChatFormatting.AQUA),
                    true);
            return;
        }

        long now = serverLevel.getGameTime();
        long remaining = CryoSaberEvents.getIaijutsuRemainingTicks(player.getUUID(), now);
        if (remaining > 0 && !creative) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.cryo_saber.iaijutsu_cooldown",
                            String.format(Locale.ROOT, "%.1f", remaining / 20.0))
                            .withStyle(ChatFormatting.AQUA),
                    true);
            return;
        }

        if (!creative) {
            extractAEPower(stack, SKILL_ENERGY_COST, Actionable.MODULATE);
            int iaijutsuCd = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getCryoSaberIaijutsuCooldownTicks();
            if (iaijutsuCd > 0) {
                CryoSaberEvents.setIaijutsuCooldown(player.getUUID(), now + iaijutsuCd);
            }
            syncCooldownToClient(player, now);
        }
        performGlacialIaijutsu(serverLevel, player, stack, creative);
        player.swing(hand, true);
    }

    /**
     * Charged Right-Click Skill (3rd Skill): Summon or Actively Recall Icy (冰兒).
     */
    private void performIcySummonOrRecall(ServerLevel serverLevel, Player player, ItemStack stack, InteractionHand hand) {
        MinecraftServer server = serverLevel.getServer();
        IcySavedData savedData = IcySavedData.get(server);
        IcySummonState state = savedData.resolvePlayerIcyState(server, player.getUUID());

        if (state == IcySummonState.ACTIVE) {
            IcyEntity icy = savedData.findRecallableIcy(server, player.getUUID());
            if (icy != null) {
                float icyHp = icy.getHealth();
                // Directly add Icy's remaining HP back to owner without firing heal events; clamp to max HP
                float restored = Math.min(player.getMaxHealth(), player.getHealth() + icyHp);
                player.setHealth(restored);
                icy.recallByOwner();
                savedData.removeRecord(player.getUUID());

                setIcyState(stack, IcySummonState.NONE);
                if (player instanceof ServerPlayer serverPlayer) {
                    IcyEvents.syncSabersInInventory(serverPlayer, IcySummonState.NONE);
                    com.sakurarina.sakuramemorial.compat.curios.CuriosBridge.syncTotemStateForPlayer(
                            serverPlayer, IcyTotemState.UNSUMMONED);
                }

                serverLevel.sendParticles(CYAN_DUST,
                        player.getX(), player.getY() + 1.0, player.getZ(), 14, 0.4, 0.5, 0.4, 0.0);
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                        player.getX(), player.getY() + 1.0, player.getZ(), 12, 0.35, 0.45, 0.35, 0.05);
                serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.4F);
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.cryo_saber.icy_recalled")
                                .withStyle(ChatFormatting.AQUA),
                        true);
                player.swing(hand, true);
                return;
            }
            // Became unloaded between checks
            state = IcySummonState.UNLOADED;
        }

        if (state == IcySummonState.UNLOADED) {
            setIcyState(stack, IcySummonState.UNLOADED);
            if (player instanceof ServerPlayer serverPlayer) {
                IcyEvents.syncSabersInInventory(serverPlayer, IcySummonState.UNLOADED);
            }
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65F, 0.65F);
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.cryo_saber.icy_unloaded")
                            .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC),
                    true);
            return;
        }

        // Summon new Icy
        boolean creative = player.getAbilities().instabuild;
        if (!creative && getAECurrentPower(stack) <= SUMMON_ICY_ENERGY_THRESHOLD) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.cryo_saber.no_energy_icy")
                            .withStyle(ChatFormatting.RED),
                    true);
            return;
        }
        if (!creative && getStoredFluid(stack) < SUMMON_ICY_FLUID_REQUIRED) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.cryo_saber.no_fluid_icy")
                            .withStyle(ChatFormatting.AQUA),
                    true);
            return;
        }

        // Compute Icy's HP and apply survival health sacrifice (no hurt event / invulnerability frames)
        float icyHp;
        if (creative) {
            icyHp = Math.max(1.0F, player.getMaxHealth());
        } else {
            float currentHp = player.getHealth();
            if (currentHp <= 2.0F) {
                // Low-HP protection: do not deduct player HP; spawn Icy at 1.0F / 1.0F
                icyHp = 1.0F;
            } else {
                float sacrifice = currentHp * 0.5F;
                player.setHealth(currentHp - sacrifice);
                icyHp = sacrifice;
            }
            // Deduct 100,000 AE in survival (fluid >= 8,000 mB is check-only and NOT deducted)
            extractAEPower(stack, SUMMON_ICY_ENERGY_COST, Actionable.MODULATE);
        }

        IcyEntity icy = ModEntities.ICY.get().create(serverLevel);
        if (icy == null) {
            return;
        }

        icy.setOwnerUUID(player.getUUID());
        AttributeInstance maxHealthAttr = icy.getAttribute(Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.setBaseValue(icyHp);
        }
        icy.setHealth(icyHp);

        Vec3 spawnPos = icy.findSafeSpotNearOwner(serverLevel, player);
        icy.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, player.getYRot(), 0.0F);
        savedData.putRecord(player.getUUID(), icy.getUUID(), serverLevel.dimension(), icy.blockPosition());
        serverLevel.addFreshEntity(icy);

        setIcyState(stack, IcySummonState.ACTIVE);
        if (player instanceof ServerPlayer serverPlayer) {
            IcyEvents.syncSabersInInventory(serverPlayer, IcySummonState.ACTIVE);
            com.sakurarina.sakuramemorial.compat.curios.CuriosBridge.syncTotemStateForPlayer(
                    serverPlayer, IcyTotemState.ACTIVE);
        }

        serverLevel.sendParticles(ParticleTypes.SNOWFLAKE,
                spawnPos.x, spawnPos.y + 0.45, spawnPos.z, 22, 0.35, 0.4, 0.35, 0.06);
        serverLevel.sendParticles(CYAN_DUST,
                spawnPos.x, spawnPos.y + 0.45, spawnPos.z, 18, 0.35, 0.4, 0.35, 0.0);
        serverLevel.sendParticles(ParticleTypes.END_ROD,
                spawnPos.x, spawnPos.y + 0.5, spawnPos.z, 10, 0.25, 0.35, 0.25, 0.04);
        serverLevel.playSound(null, spawnPos.x, spawnPos.y, spawnPos.z,
                SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 0.9F, 1.35F);
        serverLevel.playSound(null, spawnPos.x, spawnPos.y, spawnPos.z,
                SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, SoundSource.PLAYERS, 0.75F, 1.3F);

        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.cryo_saber.icy_summoned")
                        .withStyle(ChatFormatting.AQUA),
                true);
        player.swing(hand, true);
    }

    private static void syncCooldownToClient(Player player, long now) {
        if (player instanceof ServerPlayer serverPlayer) {
            int iaijutsuRem = (int) CryoSaberEvents.getIaijutsuRemainingTicks(player.getUUID(), now);
            int burstRem = (int) CryoSaberEvents.getCryoBurstRemainingTicks(player.getUUID(), now);
            PacketDistributor.sendToPlayer(serverPlayer, new SyncCryoSaberCooldownPayload(iaijutsuRem, burstRem));
        }
    }

    /**
     * Shift + Right-Click Skill: Cryo Burst (冰氣爆發 — tribute to Royal Ice Sword).
     * Consumes 1,000 mB Glacial Aether on cast and emits an expanding freezing
     * shockwave around the player, damaging, slowing, and deeply freezing nearby
     * hostiles.
     */
    private static void performCryoBurst(ServerLevel level, Player player) {
        Vec3 center = player.position().add(0.0, 0.9, 0.0);
        double radius = 7.0;

        // Expanding rings of glacial mist, snowflakes, and frost shockwave particles
        for (int ring = 1; ring <= 4; ring++) {
            double r = radius * (ring / 4.0);
            int points = 16 + ring * 10;
            for (int i = 0; i < points; i++) {
                double angle = (2.0 * Math.PI * i) / points;
                double px = center.x + Math.cos(angle) * r;
                double pz = center.z + Math.sin(angle) * r;
                double py = center.y + (ring == 2 ? 0.35 : 0.0);
                level.sendParticles(ParticleTypes.SNOWFLAKE, px, py, pz, 2, 0.15, 0.35, 0.15, 0.06);
                if (i % 2 == 0) {
                    level.sendParticles(CYAN_DUST, px, py + 0.15, pz, 1, 0.1, 0.2, 0.1, 0.0);
                }
            }
        }
        level.sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 28, 2.2, 0.6, 2.2, 0.12);
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 0.4, center.z, 20, 1.8, 0.7, 1.8, 0.08);

        // Multi-track layered frost shockwave audio
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.PLAYERS, 1.0F, 0.8F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.0F, 0.75F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1.0F, 0.95F);
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 0.85F, 1.1F);

        AABB area = player.getBoundingBox().inflate(radius, 3.5, radius);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                target -> isValidSkillTarget(player, target)
                        && isHostileTargetForCryoBurst(player, target)
                        && target.distanceToSqr(player) <= radius * radius);

        DamageSource trueDamageSource = new DamageSource(
                level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.GENERIC_KILL),
                player);

        for (LivingEntity target : targets) {
            boolean deepFreeze = target.canFreeze();
            boolean isQueen = target instanceof com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity;
            boolean creative = player.getAbilities().instabuild || player.isSpectator();

            CryoSaberEvents.IN_SKILL_DAMAGE.set(true);
            boolean hurtApplied;
            try {
                hurtApplied = target.hurt(trueDamageSource, 14.0F);
            } finally {
                CryoSaberEvents.IN_SKILL_DAMAGE.set(false);
            }
            if (isQueen && (!hurtApplied || creative)) {
                continue;
            }
            target.addEffect(
                    new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, deepFreeze ? 140 : 100, deepFreeze ? 4 : 3));
            applyPowderSnowFreeze(level, target, deepFreeze ? 260 : 120);

            Vec3 knock = target.position().subtract(player.position());
            Vec3 horiz = new Vec3(knock.x, 0.0, knock.z);
            if (horiz.lengthSqr() > 1e-4) {
                horiz = horiz.normalize().scale(0.85);
                target.push(horiz.x, 0.32, horiz.z);
                target.hurtMarked = true;
            }
        }
    }

    /**
     * Right-Click Skill: Glacial Iaijutsu (居合斬 — tribute to Sky Shadow Ice
     * Sword).
     * High-speed forward dash with a razor-sharp cyan blade slash, hitting all
     * enemies along the path. Uses raycast + step-by-step AABB collision checking
     * and safe Y-nudge to guarantee the player never clips into ground or walls.
     */
    private static boolean isHostileTargetForCryoBurst(Player player, LivingEntity target) {
        if (target instanceof net.minecraft.world.entity.monster.Enemy) {
            return true;
        }
        if (target instanceof net.minecraft.world.entity.NeutralMob neutral && neutral.isAngry()) {
            return true;
        }
        return target instanceof net.minecraft.world.entity.Mob mob && mob.getTarget() == player;
    }

    /**
     * Computes a collision-safe forward dash path using eye-level raycast +
     * step-by-step AABB collision checks and upward Y-nudge so the player never
     * clips into ground, slopes, or walls. Shared with Cosmilite Omni-Tool.
     */
    public static List<Vec3> computeSafeDashPath(ServerLevel level, Player player, double maxDashDist) {
        double stepSize = 0.25;
        Vec3 eyeStart = player.getEyePosition();
        Vec3 feetStart = player.position();
        Vec3 look = player.getLookAngle().normalize();
        AABB baseBox = player.getBoundingBox();

        Vec3 targetEye = eyeStart.add(look.scale(maxDashDist));
        BlockHitResult eyeHit = level.clip(new ClipContext(
                eyeStart,
                targetEye,
                ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE,
                player));

        double cappedDist = eyeHit.getType() == HitResult.Type.MISS
                ? maxDashDist
                : Math.max(0.0, eyeHit.getLocation().distanceTo(eyeStart) - 0.55);

        Vec3 safePos = feetStart;
        List<Vec3> pathPoints = new ArrayList<>();
        pathPoints.add(feetStart);

        int totalSteps = (int) Math.floor(cappedDist / stepSize);
        Vec3 stepVec = look.scale(stepSize);

        for (int step = 1; step <= totalSteps; step++) {
            Vec3 candidate = safePos.add(stepVec);
            if (isSafeStandingPosition(level, player, baseBox, feetStart, candidate)) {
                safePos = candidate;
                pathPoints.add(safePos);
                continue;
            }

            Vec3 nudged = findUpwardSafePosition(level, player, baseBox, feetStart, safePos, candidate);
            if (nudged != null) {
                safePos = nudged;
                pathPoints.add(safePos);
            } else {
                break;
            }
        }

        if (!isSafeStandingPosition(level, player, baseBox, feetStart, safePos)) {
            Vec3 rescued = findUpwardSafePosition(level, player, baseBox, feetStart, feetStart, safePos);
            safePos = rescued != null ? rescued : feetStart;
            pathPoints.set(pathPoints.size() - 1, safePos);
        }

        return pathPoints;
    }

    private static void performGlacialIaijutsu(ServerLevel level, Player player, ItemStack stack, boolean creative) {
        Vec3 feetStart = player.position();
        Vec3 look = player.getLookAngle().normalize();
        List<Vec3> pathPoints = computeSafeDashPath(level, player, 10.0);
        Vec3 dest = pathPoints.get(pathPoints.size() - 1);

        // Collect all valid enemies along the actual safe dash path
        Set<LivingEntity> hitTargets = new HashSet<>();
        int pointCount = pathPoints.size();
        for (int s = 0; s < pointCount; s++) {
            Vec3 pt = pathPoints.get(s);
            Vec3 trailPt = pt.add(0.0, 1.0, 0.0);

            // Sleek cyan-blue blade afterimage trail
            level.sendParticles(CYAN_DUST, trailPt.x, trailPt.y, trailPt.z, 3, 0.25, 0.25, 0.25, 0.0);
            if (s % 2 == 0) {
                level.sendParticles(ICE_WHITE_DUST, trailPt.x, trailPt.y + 0.1, trailPt.z, 2, 0.15, 0.15, 0.15, 0.0);
                level.sendParticles(ParticleTypes.SNOWFLAKE, trailPt.x, trailPt.y, trailPt.z, 2, 0.25, 0.25, 0.25,
                        0.04);
            }
            if (s % 4 == 0) {
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, trailPt.x, trailPt.y, trailPt.z, 1, 0.0, 0.0, 0.0, 0.0);
            }

            AABB sliceBox = new AABB(pt, pt).inflate(1.75, 1.6, 1.75);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, sliceBox,
                    e -> isValidSkillTarget(player, e))) {
                hitTargets.add(target);
            }
        }

        // Perform the instant dash and clear any downward Y velocity to prevent burying
        // into ground
        player.teleportTo(dest.x, dest.y, dest.z);
        Vec3 endVel = look.scale(0.45);
        player.setDeltaMovement(endVel.x, Math.max(0.0, endVel.y), endVel.z);
        player.hurtMarked = true;
        player.resetFallDistance();

        // Multi-track layered iaijutsu audio at start & destination
        playIaijutsuSounds(level, feetStart);
        if (dest.distanceToSqr(feetStart) > 0.25) {
            playIaijutsuSounds(level, dest);
        }

        // Apply distance-interpolated burst damage (25..53) + 2x multiplier (cap 105) if harmful effect or already frozen
        for (LivingEntity target : hitTargets) {
            double minHorizDist = computeMinHorizontalDistanceToPath(target.getX(), target.getZ(), pathPoints);
            double t = Mth.clamp(minHorizDist / 1.75, 0.0, 1.0);
            float damage = (float) Mth.lerp(t, 53.0, 25.0);

            boolean hasHarmfulEffect = target.getActiveEffects().stream()
                    .anyMatch(inst -> inst.getEffect().value().getCategory() == MobEffectCategory.HARMFUL);
            boolean wasFrozen = target.getTicksFrozen() > 0;
            if (hasHarmfulEffect || wasFrozen) {
                damage = Math.min(damage * 2.0F, 105.0F);
            }

            boolean isQueen = target instanceof com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity;
            boolean allowFreeze = target.canFreeze()
                    && !(isQueen && (creative || player.isSpectator()))
                    && (creative || getStoredFluid(stack) >= FREEZE_FLUID_COST);

            CryoSaberEvents.IN_SKILL_DAMAGE.set(true);
            boolean hurtApplied;
            try {
                hurtApplied = target.hurt(level.damageSources().playerAttack(player), damage);
            } finally {
                CryoSaberEvents.IN_SKILL_DAMAGE.set(false);
            }
            if (isQueen && (!hurtApplied || creative || player.isSpectator())) {
                continue;
            }
            if (allowFreeze) {
                if (!creative) {
                    drainFluid(stack, FREEZE_FLUID_COST, false);
                }
                applyPowderSnowFreeze(level, target, 220);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2));
            }
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() * 0.5,
                    target.getZ(), 1, 0, 0, 0, 0);
            level.sendParticles(CYAN_DUST, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 6,
                    0.35, 0.35, 0.35, 0.0);
        }
    }

    /**
     * Computes the shortest horizontal (XZ) distance from point (px, pz) to the polyline formed by {@code pathPoints}
     * (the Y-axis centerline of the Glacial Iaijutsu hitbox).
     */
    private static double computeMinHorizontalDistanceToPath(double px, double pz, List<Vec3> pathPoints) {
        if (pathPoints.isEmpty()) {
            return 0.0;
        }
        if (pathPoints.size() == 1) {
            Vec3 p = pathPoints.get(0);
            return Math.hypot(px - p.x, pz - p.z);
        }
        double minDistSq = Double.POSITIVE_INFINITY;
        for (int i = 0; i < pathPoints.size() - 1; i++) {
            Vec3 a = pathPoints.get(i);
            Vec3 b = pathPoints.get(i + 1);
            double abx = b.x - a.x;
            double abz = b.z - a.z;
            double lenSq = abx * abx + abz * abz;
            double proj = lenSq > 1e-8
                    ? Mth.clamp(((px - a.x) * abx + (pz - a.z) * abz) / lenSq, 0.0, 1.0)
                    : 0.0;
            double cx = a.x + proj * abx;
            double cz = a.z + proj * abz;
            double dx = px - cx;
            double dz = pz - cz;
            double distSq = dx * dx + dz * dz;
            if (distSq < minDistSq) {
                minDistSq = distSq;
            }
        }
        return Math.sqrt(minDistSq);
    }

    private static void playIaijutsuSounds(ServerLevel level, Vec3 pos) {
        level.playSound(null, pos.x, pos.y, pos.z,
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.6F);
        level.playSound(null, pos.x, pos.y, pos.z,
                SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 0.7F, 1.4F);
        level.playSound(null, pos.x, pos.y, pos.z,
                SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.8F);
        level.playSound(null, pos.x, pos.y, pos.z,
                SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.35F, 1.5F);
    }

    private static boolean isSafeStandingPosition(ServerLevel level, Player player, AABB baseBox,
            Vec3 feetStart, Vec3 candidate) {
        AABB targetBox = baseBox.move(candidate.subtract(feetStart));
        return level.noCollision(player, targetBox);
    }

    @Nullable
    private static Vec3 findUpwardSafePosition(ServerLevel level, Player player, AABB baseBox,
            Vec3 feetStart, Vec3 prevSafe, Vec3 candidate) {
        for (int i = 1; i <= 10; i++) {
            double yOffset = i * 0.1;
            Vec3 adjusted = candidate.add(0.0, yOffset, 0.0);
            if (!isSafeStandingPosition(level, player, baseBox, feetStart, adjusted)) {
                continue;
            }
            // Ensure torso line-of-sight between previous safe position and adjusted
            // position is unobstructed
            Vec3 fromTorso = prevSafe.add(0.0, 1.0, 0.0);
            Vec3 toTorso = adjusted.add(0.0, 1.0, 0.0);
            BlockHitResult torsoHit = level.clip(new ClipContext(
                    fromTorso,
                    toTorso,
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE,
                    player));
            if (torsoHit.getType() == HitResult.Type.MISS) {
                return adjusted;
            }
        }
        return null;
    }

    public static void applyPowderSnowFreeze(ServerLevel level, LivingEntity target, int freezeTicks) {
        if (target.isOnFire()) {
            target.clearFire();
        }
        if (target.canFreeze()) {
            int maxFreeze = target.getTicksRequiredToFreeze() + 140;
            target.setTicksFrozen(Math.min(maxFreeze, target.getTicksFrozen() + freezeTicks));
        }
        level.sendParticles(
                ParticleTypes.SNOWFLAKE,
                target.getX(),
                target.getY() + target.getBbHeight() * 0.5,
                target.getZ(),
                8, 0.35, 0.4, 0.35, 0.04);
    }

    private static boolean isValidSkillTarget(Player player, LivingEntity target) {
        if (target == player || !target.isAlive() || target.isRemoved()) {
            return false;
        }
        if (target instanceof Player otherPlayer && (otherPlayer.isCreative() || otherPlayer.isSpectator())) {
            return false;
        }
        if (target.isAlliedTo(player)) {
            return false;
        }
        if (target instanceof TamableAnimal tamable && tamable.isOwnedBy(player)) {
            return false;
        }
        if (target instanceof OwnableEntity ownable && player.getUUID().equals(ownable.getOwnerUUID())) {
            return false;
        }
        return true;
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

    // ==================== Dual Bars (Rendered via CryoSaberItemDecorator) & Tooltip ====================

    @Override
    public boolean isBarVisible(ItemStack stack) {
        // Both Glacial Aether (y + 11) and AE Energy (y + 13) bars are rendered
        // together in CryoSaberItemDecorator for pixel-perfect alignment.
        return false;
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
        long curAe = Math.round(getAECurrentPower(stack));
        long maxAe = Math.round(getAEMaxPower(stack));
        int curFluid = getStoredFluid(stack);

        // Classic Ice Sword quote easter egg
        tooltip.add(Component.translatable("tooltip.sakuramemorial.cryo_saber.quote")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));

        // Dual tank readouts
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.cryo_saber.energy",
                fmt.format(curAe), fmt.format(maxAe)).withStyle(ChatFormatting.LIGHT_PURPLE));

        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.cryo_saber.fluid",
                fmt.format(curFluid), fmt.format(MAX_FLUID)).withStyle(ChatFormatting.AQUA));

        // State readout
        if (isFullBlade(stack)) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.cryo_saber.state_full")
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.cryo_saber.state_lost")
                    .withStyle(!hasPowerForAttack(stack) ? ChatFormatting.RED : ChatFormatting.YELLOW));
        }

        // Wireless Access Point link readout (unified with Sakura Memorial Card)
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

        // Three separate skill lines with live cooldown / ready / unavailable status
        // Key hints are shown in gray parentheses on the right ONLY when the action is currently executable.
        Level tipLevel = context.level();
        long now = tipLevel != null ? tipLevel.getGameTime() : 0L;
        long iaijutsuRem = tipLevel != null ? CryoSaberEvents.getClientIaijutsuRemainingTicks(now) : 0L;
        long burstRem = tipLevel != null ? CryoSaberEvents.getClientCryoBurstRemainingTicks(now) : 0L;

        boolean hasSkillEnergy = getAECurrentPower(stack) >= SKILL_ENERGY_COST;
        boolean hasSkillFluid = curFluid >= CRYO_BURST_FLUID_COST;
        boolean canCastSkill = hasSkillEnergy && hasSkillFluid;

        MutableComponent iaijutsuLine = Component.translatable(
                "tooltip.sakuramemorial.cryo_saber.skill_iaijutsu",
                formatSkillStatus(canCastSkill, iaijutsuRem)
        ).withStyle(ChatFormatting.AQUA);
        if (canCastSkill && iaijutsuRem <= 0L) {
            iaijutsuLine.append(" ").append(
                    Component.translatable("tooltip.sakuramemorial.cryo_saber.skill_hint_iaijutsu")
                            .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(iaijutsuLine);

        MutableComponent burstLine = Component.translatable(
                "tooltip.sakuramemorial.cryo_saber.skill_burst",
                formatSkillStatus(canCastSkill, burstRem)
        ).withStyle(ChatFormatting.AQUA);
        if (canCastSkill && burstRem <= 0L) {
            burstLine.append(" ").append(
                    Component.translatable("tooltip.sakuramemorial.cryo_saber.skill_hint_burst")
                            .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(burstLine);

        IcySummonState icyState = getIcyState(stack);
        if (icyState == IcySummonState.UNLOADED) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.cryo_saber.skill_icy_lonely")
                    .withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC));
        } else if (icyState == IcySummonState.ACTIVE) {
            MutableComponent icyLine = Component.translatable(
                    "tooltip.sakuramemorial.cryo_saber.skill_icy",
                    Component.translatable("tooltip.sakuramemorial.cryo_saber.icy_active")
                            .withStyle(ChatFormatting.AQUA)
            ).withStyle(ChatFormatting.AQUA);
            icyLine.append(" ").append(
                    Component.translatable("tooltip.sakuramemorial.cryo_saber.skill_hint_icy_recall")
                            .withStyle(ChatFormatting.GRAY));
            tooltip.add(icyLine);
        } else {
            boolean canSummonIcy = getAECurrentPower(stack) > SUMMON_ICY_ENERGY_THRESHOLD
                    && curFluid >= SUMMON_ICY_FLUID_REQUIRED;
            Component icyStatus = canSummonIcy
                    ? Component.translatable("tooltip.sakuramemorial.cryo_saber.icy_ready")
                            .withStyle(ChatFormatting.GREEN)
                    : Component.translatable("tooltip.sakuramemorial.cryo_saber.skill_unavailable")
                            .withStyle(ChatFormatting.RED);
            MutableComponent icyLine = Component.translatable(
                    "tooltip.sakuramemorial.cryo_saber.skill_icy",
                    icyStatus
            ).withStyle(ChatFormatting.AQUA);
            if (canSummonIcy) {
                icyLine.append(" ").append(
                        Component.translatable("tooltip.sakuramemorial.cryo_saber.skill_hint_icy_summon")
                                .withStyle(ChatFormatting.GRAY));
            }
            tooltip.add(icyLine);
        }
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

    // ==================== NeoForge Item Fluid Capability ====================

    public static class FluidHandler implements IFluidHandlerItem {

        private final ItemStack container;

        public FluidHandler(ItemStack container) {
            this.container = container;
        }

        @Override
        public ItemStack getContainer() {
            return container;
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            int amount = getStoredFluid(container);
            return amount > 0 ? new FluidStack(ModFluids.GLACIAL_AETHER.source().get(), amount) : FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return MAX_FLUID;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return !stack.isEmpty() && stack.getFluid().isSame(ModFluids.GLACIAL_AETHER.source().get());
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !isFluidValid(0, resource)) {
                return 0;
            }
            return addFluid(container, resource.getAmount(), action.simulate());
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            // Disallow external draining so right-clicking machines/tanks never pours Glacial Aether out of the Cryo-Saber
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }
}
