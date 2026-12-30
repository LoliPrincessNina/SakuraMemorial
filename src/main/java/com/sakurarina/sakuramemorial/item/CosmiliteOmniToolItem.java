package com.sakurarina.sakuramemorial.item;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.features.IGridLinkableHandler;
import appeng.api.ids.AEComponents;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.networking.IGrid;
import com.sakurarina.sakuramemorial.client.ClientScreenOpener;
import com.sakurarina.sakuramemorial.event.CosmiliteOmniToolWrenchCompat;
import com.sakurarina.sakuramemorial.util.ModTags;
import com.sakurarina.sakuramemorial.util.WirelessLinkHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrushableBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.PumpkinBlock;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.IShearable;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.SimpleTier;
import org.jetbrains.annotations.Nullable;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Cosmilite Omni-Tool (寰宇全能工具) — Endgame AE-powered all-in-one utility tool.
 * <ul>
 * <li>AE Energy Tank: 32,768,000 AE (no durability; auto-refills via AE2
 * Wireless Access Point)</li>
 * <li>Energy Costs: 500 AE per block mined or standard right-click interaction;
 * 1,000 AE for Flint &amp; Steel</li>
 * <li>Unpowered State: acts strictly like bare hands; only Shift + Right-Click
 * air opens the config GUI</li>
 * <li>Sub-tools: Pickaxe, Axe, Shovel, Hoe, Shears, Brush (default OFF), Flint
 * &amp; Steel</li>
 * <li>Right-Click Priority: Brush &gt; Shears &gt; Axe &gt; Shovel &gt; Hoe
 * &gt; Flint &amp; Steel</li>
 * <li>Harvest Tier: Highest tier (empty {@code incorrectBlocksForDrops} tag) +
 * dedicated Allthemodium ore compat</li>
 * <li>Combat Stats: Equal to vanilla Iron Sword (6.0 total damage, 1.6 attack
 * speed)</li>
 * <li>Enchantments: Tool enchantments only (Efficiency, Fortune, Silk Touch,
 * Unbreaking); Mending &amp; weapon enchants forbidden</li>
 * </ul>
 */
public class CosmiliteOmniToolItem extends Item implements IAEItemPowerStorage, IDynamicNameItem {

    public static final double MAX_POWER = 32_768_000.0;
    public static final double STANDARD_ENERGY_COST = 500.0;
    public static final double FLINT_AND_STEEL_ENERGY_COST = 1_000.0;
    public static final double BLINK_ENERGY_COST = 50_000.0;
    public static final double LIGHTNING_NORMAL_ENERGY_COST = 24_000.0;
    public static final double LIGHTNING_NATURAL_ENERGY_COST = 240_000.0;

    private static final long LIGHTNING_DEBOUNCE_TICKS = 4L;
    private static final java.util.Map<java.util.UUID, Long> LAST_LIGHTNING_SUMMON_TICK =
            new java.util.concurrent.ConcurrentHashMap<>();

    public static int getEffectiveLightningMode(CosmiliteOmniToolData data) {
        if (data == null) {
            return CosmiliteOmniToolData.LIGHTNING_OFF;
        }
        int mode = data.lightningMode();
        if (mode == CosmiliteOmniToolData.LIGHTNING_NATURAL
                && !net.neoforged.fml.ModList.get().isLoaded("ae2lt")) {
            return CosmiliteOmniToolData.LIGHTNING_NORMAL;
        }
        return mode;
    }

    private static final double CHARGE_RATE = 512_000.0;

    private static final int BRUSH_USE_DURATION = 200;
    private static final int BRUSH_INTERVAL_TICKS = 10;

    // Vanilla Iron Sword stats: 1.0 base + 5.0 = 6.0 attack damage; 4.0 base - 2.4
    // = 1.6 attack speed
    private static final double BONUS_ATTACK_DAMAGE = 5.0;
    private static final double BONUS_ATTACK_SPEED = -2.4;

    private static final ItemAttributeModifiers POWERED_MODIFIERS = ItemAttributeModifiers.builder()
            .add(
                    Attributes.ATTACK_DAMAGE,
                    new AttributeModifier(BASE_ATTACK_DAMAGE_ID, BONUS_ATTACK_DAMAGE,
                            AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND)
            .add(
                    Attributes.ATTACK_SPEED,
                    new AttributeModifier(BASE_ATTACK_SPEED_ID, BONUS_ATTACK_SPEED,
                            AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND)
            .build();

    public static final Tier COSMILITE_TIER = new SimpleTier(
            ModTags.Blocks.INCORRECT_FOR_COSMILITE_OMNI_TOOL,
            0,
            CosmiliteOmniToolData.DEFAULT_MINING_SPEED,
            0.0F,
            22,
            () -> Ingredient.EMPTY);

    // Allthemodium ore block tags (these ores set hardness = -1.0F to block
    // quarries but allow manual player mining)
    private static final TagKey<Block> ATM_ALLTHEMODIUM_ORE = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("c", "ores/allthemodium"));
    private static final TagKey<Block> ATM_VIBRANIUM_ORE = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("c", "ores/vibranium"));
    private static final TagKey<Block> ATM_UNOBTAINIUM_ORE = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("c", "ores/unobtainium"));

    private static final ItemStack DUMMY_DIAMOND_PICKAXE = new ItemStack(Items.DIAMOND_PICKAXE);
    private static final ItemStack DUMMY_DIAMOND_SWORD = new ItemStack(Items.DIAMOND_SWORD);

    public static final IGridLinkableHandler LINKABLE_HANDLER = new IGridLinkableHandler() {
        @Override
        public boolean canLink(ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() instanceof CosmiliteOmniToolItem;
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

    private static final int[] NEON_PALETTE = {
            0xFF66CC, // 繁櫻霓虹粉
            0xB266FF, // 寰宇星紫
            0x4DEEEA, // 霜華冰青
            0xFFE66D  // 輝光星金
    };
    private static final long NEON_CYCLE_MS = 2800L;

    public CosmiliteOmniToolItem() {
        super(SakuraNameStyle.COSMILITE_OMNI_TOOL.applyTo(new Properties().stacksTo(1).fireResistant()));
    }

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return buildStaticNeonName(super.getName(stack));
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return buildDynamicNeonName(base, italic);
    }

    public static Component buildStaticNeonName(Component base) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            Component neon = buildNeonName(base, 0.0, false);
            if (neon != null) {
                return neon;
            }
        }
        return base.copy().withStyle(style -> style.withColor(TextColor.fromRgb(NEON_PALETTE[0])));
    }

    public static Component buildDynamicNeonName(Component base, boolean italic) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            double phase = (Util.getMillis() % NEON_CYCLE_MS) / (double) NEON_CYCLE_MS;
            Component neon = buildNeonName(base, phase, italic);
            if (neon != null) {
                return neon;
            }
        }
        return base.copy().withStyle(style -> {
            var updated = style.withColor(TextColor.fromRgb(NEON_PALETTE[0]));
            return italic ? updated.withItalic(true) : updated;
        });
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    @Nullable
    private static Component buildNeonName(Component base, double phase, boolean italic) {
        try {
            String text = base.getString();
            if (text.isEmpty() || text.startsWith("item.") || text.startsWith("block.")) {
                return null;
            }
            int visibleCount = 0;
            for (int i = 0; i < text.length(); ) {
                int cp = text.codePointAt(i);
                if (!Character.isWhitespace(cp)) {
                    visibleCount++;
                }
                i += Character.charCount(cp);
            }
            if (visibleCount <= 0) {
                return null;
            }

            MutableComponent out = Component.empty();
            double span = Math.max(6, visibleCount);
            int visibleIdx = 0;

            for (int i = 0; i < text.length(); ) {
                int cp = text.codePointAt(i);
                int charCount = Character.charCount(cp);
                String ch = text.substring(i, i + charCount);
                if (Character.isWhitespace(cp)) {
                    out.append(italic ? Component.literal(ch).withStyle(s -> s.withItalic(true)) : Component.literal(ch));
                } else {
                    double t = ((double) visibleIdx / span - phase) % 1.0;
                    if (t < 0.0) {
                        t += 1.0;
                    }
                    int color = sampleNeonColor(t);
                    out.append(Component.literal(ch).withStyle(s -> {
                        var styled = s.withColor(TextColor.fromRgb(color));
                        return italic ? styled.withItalic(true) : styled;
                    }));
                    visibleIdx++;
                }
                i += charCount;
            }
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int sampleNeonColor(double t) {
        int n = NEON_PALETTE.length;
        double scaled = t * n;
        int idx0 = ((int) Math.floor(scaled)) % n;
        int idx1 = (idx0 + 1) % n;
        double frac = scaled - Math.floor(scaled);
        int c0 = NEON_PALETTE[idx0];
        int c1 = NEON_PALETTE[idx1];
        int r = (int) Math.round(((c0 >> 16) & 0xFF) * (1.0 - frac) + ((c1 >> 16) & 0xFF) * frac);
        int g = (int) Math.round(((c0 >> 8) & 0xFF) * (1.0 - frac) + ((c1 >> 8) & 0xFF) * frac);
        int b = (int) Math.round((c0 & 0xFF) * (1.0 - frac) + (c1 & 0xFF) * frac);
        return (r << 16) | (g << 8) | b;
    }

    // ==================== Data & Energy Helpers ====================

    public static CosmiliteOmniToolData getData(ItemStack stack) {
        CosmiliteOmniToolData data = stack.get(ModDataComponents.COSMILITE_OMNI_TOOL_DATA.get());
        return data != null ? data : CosmiliteOmniToolData.DEFAULT;
    }

    public static void setData(ItemStack stack, CosmiliteOmniToolData data) {
        stack.set(ModDataComponents.COSMILITE_OMNI_TOOL_DATA.get(),
                data != null ? data : CosmiliteOmniToolData.DEFAULT);
    }

    @Nullable
    public static GlobalPos getLinkedPosition(ItemStack stack) {
        return stack.get(AEComponents.WIRELESS_LINK_TARGET);
    }

    public boolean hasPower(ItemStack stack, double required) {
        return getAECurrentPower(stack) >= required;
    }

    public boolean hasPowerForStandardAction(ItemStack stack) {
        return hasPower(stack, getData(stack).getMiningEnergyCost());
    }

    private boolean canAfford(ItemStack stack, @Nullable Player player, double required) {
        if (player != null && player.getAbilities().instabuild) {
            return true;
        }
        return hasPower(stack, required);
    }

    /**
     * Deducts AE energy unless the user is in creative mode or the Unbreaking
     * enchantment negates the cost
     * using vanilla's {@code 1 / (level + 1)} probability formula.
     */
    private void consumeEnergy(ItemStack stack, double cost, @Nullable LivingEntity entity, Level level) {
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

    // ==================== Attributes, Mining & Allthemodium Compat
    // ====================

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack) {
        return hasPowerForStandardAction(stack) ? POWERED_MODIFIERS : ItemAttributeModifiers.EMPTY;
    }

    /**
     * Allthemodium, Vibranium, and Unobtainium ores set {@code destroyTime = -1.0F}
     * to prevent automated
     * miners/quarries while overriding {@code getDestroyProgress} to allow manual
     * player harvesting.
     */
    public static boolean isAllthemodiumOre(BlockState state) {
        if (state.is(ATM_ALLTHEMODIUM_ORE) || state.is(ATM_VIBRANIUM_ORE) || state.is(ATM_UNOBTAINIUM_ORE)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return "allthemodium".equals(id.getNamespace()) && id.getPath().contains("ore");
    }

    private static boolean isShearableBlock(BlockState state) {
        return state.is(BlockTags.LEAVES)
                || state.is(BlockTags.WOOL)
                || state.is(Blocks.COBWEB)
                || state.is(Blocks.VINE)
                || state.is(Blocks.GLOW_LICHEN)
                || state.is(Blocks.SHORT_GRASS)
                || state.is(Blocks.TALL_GRASS)
                || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN)
                || state.is(Blocks.DEAD_BUSH)
                || state.is(Blocks.SEAGRASS)
                || state.is(Blocks.TALL_SEAGRASS)
                || state.is(Blocks.HANGING_ROOTS)
                || state.is(Blocks.TRIPWIRE)
                || state.is(Blocks.NETHER_SPROUTS)
                || state.is(Blocks.TWISTING_VINES)
                || state.is(Blocks.TWISTING_VINES_PLANT)
                || state.is(Blocks.WEEPING_VINES)
                || state.is(Blocks.WEEPING_VINES_PLANT);
    }

    public boolean canMineBlock(ItemStack stack, BlockState state) {
        return canMineBlockForPlayer(stack, state, null);
    }

    public boolean canMineBlockForPlayer(ItemStack stack, BlockState state, @Nullable Player player) {
        boolean creative = player != null && player.getAbilities().instabuild;
        if (!creative && !hasPowerForStandardAction(stack)) {
            return false;
        }
        if (state.is(COSMILITE_TIER.getIncorrectBlocksForDrops())) {
            return false;
        }

        CosmiliteOmniToolData data = getData(stack);

        if (isAllthemodiumOre(state)) {
            return data.pickaxe();
        }

        // Sakura Wonderland Border Block & Border Barrier are exclusively breakable by a powered Cosmilite Omni-Tool (or Creative Mode)
        if (state.getBlock() instanceof com.sakurarina.sakuramemorial.block.SakuraWonderlandBorderBlock) {
            return data.hasAnyMiningToolEnabled();
        }

        // Standard unbreakable blocks (Bedrock, End Portal Frame, Barrier, etc.)
        if (state.getBlock().defaultDestroyTime() < 0.0F) {
            return false;
        }

        boolean isPick = state.is(BlockTags.MINEABLE_WITH_PICKAXE);
        boolean isAxe = state.is(BlockTags.MINEABLE_WITH_AXE);
        boolean isShovel = state.is(BlockTags.MINEABLE_WITH_SHOVEL);
        boolean isHoe = state.is(BlockTags.MINEABLE_WITH_HOE);
        boolean isShearable = isShearableBlock(state);

        if (isPick || isAxe || isShovel || isHoe || isShearable) {
            return (isPick && data.pickaxe())
                    || (isAxe && data.axe())
                    || (isShovel && data.shovel())
                    || (isHoe && data.hoe())
                    || (isShearable && data.shears());
        }

        // Untagged mineable blocks (e.g., glass, glowstone, modded blocks without
        // standard tags)
        return data.hasAnyMiningToolEnabled();
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        if (!canMineBlock(stack, state)) {
            return 1.0F;
        }
        return getData(stack).miningSpeed();
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return canMineBlock(stack, state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miningEntity) {
        if (!level.isClientSide && canMineBlock(stack, state)) {
            boolean nonZeroHardness = state.getDestroySpeed(level, pos) != 0.0F;
            boolean shearedBlock = getData(stack).shears() && isShearableBlock(state);
            if (nonZeroHardness || shearedBlock) {
                consumeEnergy(stack, getData(stack).getMiningEnergyCost(), miningEntity, level);
            }
        }
        return true;
    }

    @Override
    public boolean canPerformAction(ItemStack stack, ItemAbility itemAbility) {
        CosmiliteOmniToolData data = getData(stack);

        if (!hasPowerForStandardAction(stack)) {
            return false;
        }
        if (data.pickaxe() && ItemAbilities.DEFAULT_PICKAXE_ACTIONS.contains(itemAbility)) {
            return true;
        }
        if (data.axe() && ItemAbilities.DEFAULT_AXE_ACTIONS.contains(itemAbility)) {
            return true;
        }
        if (data.shovel() && ItemAbilities.DEFAULT_SHOVEL_ACTIONS.contains(itemAbility)) {
            return true;
        }
        if (data.hoe() && ItemAbilities.DEFAULT_HOE_ACTIONS.contains(itemAbility)) {
            return true;
        }
        if (data.shears() && ItemAbilities.DEFAULT_SHEARS_ACTIONS.contains(itemAbility)) {
            return true;
        }
        if (data.brush() && itemAbility == ItemAbilities.BRUSH_BRUSH) {
            return true;
        }
        if (data.flintAndSteel()
                && hasPower(stack, FLINT_AND_STEEL_ENERGY_COST)
                && itemAbility == ItemAbilities.FIRESTARTER_LIGHT) {
            return true;
        }
        return false;
    }

    // ==================== Enchantments ====================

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
    public int getEnchantmentLevel(ItemStack stack, Holder<Enchantment> enchantment) {
        int base = super.getEnchantmentLevel(stack, enchantment);
        if (!hasPowerForStandardAction(stack)) {
            return base;
        }
        CosmiliteOmniToolData data = getData(stack);
        if (data.silkTouch() && enchantment.is(Enchantments.SILK_TOUCH)) {
            return Math.max(base, 1);
        }
        if (data.fortuneLevel() > 0 && enchantment.is(Enchantments.FORTUNE)) {
            return Math.max(base, data.fortuneLevel());
        }
        return base;
    }

    @Override
    public ItemEnchantments getAllEnchantments(ItemStack stack, HolderLookup.RegistryLookup<Enchantment> lookup) {
        ItemEnchantments base = super.getAllEnchantments(stack, lookup);
        if (!hasPowerForStandardAction(stack)) {
            return base;
        }
        CosmiliteOmniToolData data = getData(stack);
        if (!data.silkTouch() && data.fortuneLevel() <= 0) {
            return base;
        }
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(base);
        if (data.silkTouch()) {
            lookup.get(Enchantments.SILK_TOUCH).ifPresent(holder -> {
                if (mutable.getLevel(holder) < 1) {
                    mutable.set(holder, 1);
                }
            });
        } else if (data.fortuneLevel() > 0) {
            lookup.get(Enchantments.FORTUNE).ifPresent(holder -> {
                if (mutable.getLevel(holder) < data.fortuneLevel()) {
                    mutable.set(holder, data.fortuneLevel());
                }
            });
        }
        return mutable.toImmutable();
    }

    @Override
    public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment) {
        // Explicitly forbid Efficiency, Fortune, Silk Touch, Mending (and modded mending-like), and weapon enchantments
        if (enchantment.is(Enchantments.EFFICIENCY)
                || enchantment.is(Enchantments.FORTUNE)
                || enchantment.is(Enchantments.SILK_TOUCH)
                || enchantment.is(Enchantments.MENDING)) {
            return false;
        }
        var keyOpt = enchantment.unwrapKey();
        if (keyOpt.isPresent()) {
            String path = keyOpt.get().location().getPath().toLowerCase(Locale.ROOT);
            if (path.contains("mending")) {
                return false;
            }
        }

        // Explicitly allow Unbreaking
        if (enchantment.is(Enchantments.UNBREAKING)) {
            return true;
        }

        // Allow other modded tool-only enchantments that apply to pickaxes, while excluding weapon/sword enchantments
        return DUMMY_DIAMOND_PICKAXE.supportsEnchantment(enchantment)
                && !DUMMY_DIAMOND_SWORD.supportsEnchantment(enchantment);
    }

    // ==================== Right-Click Interactions ====================
    // Priority: Brush > Shears > Axe > Shovel > Hoe > Flint & Steel

    /**
     * Shift + Right-Click air opens the configuration GUI (always available, even
     * when unpowered).
     * Plain Right-Click air performs a silent, damage-free blink dash consuming
     * 50,000 AE (not reduced by Unbreaking).
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.MISS) {
            return InteractionResultHolder.pass(stack);
        }

        if (player.isShiftKeyDown()) {
            if (level.isClientSide) {
                ClientScreenOpener.openCosmiliteOmniToolScreen(hand, getData(stack));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        CosmiliteOmniToolData data = getData(stack);
        if (data.builderMode()) {
            // Mutually exclusive with Blink: when Builder Mode + Angel Core is ON, place offhand block mid-air
            if (!data.angelCore()) {
                return InteractionResultHolder.pass(stack);
            }
            if (level.isClientSide) {
                return InteractionResultHolder.success(stack);
            }
            if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer sp) {
                if (tryAngelCorePlace(serverLevel, sp, stack, hand, data)) {
                    player.swing(hand, true);
                    return InteractionResultHolder.consume(stack);
                }
            }
            return InteractionResultHolder.pass(stack);
        }

        boolean creative = player.getAbilities().instabuild;
        if (!creative && getAECurrentPower(stack) < BLINK_ENERGY_COST) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.cosmilite_omni_tool.no_energy_blink")
                                .withStyle(ChatFormatting.RED),
                        true);
            }
            return InteractionResultHolder.fail(stack);
        }

        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }

        if (level instanceof ServerLevel serverLevel) {
            if (!creative) {
                // Strictly deduct 50,000 AE (not reduced by Unbreaking)
                extractAEPower(stack, BLINK_ENERGY_COST, Actionable.MODULATE);
            }
            performBlinkDash(serverLevel, player);
            player.swing(hand, true);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    /**
     * Pure movement forward blink dash reusing {@link CryoSaberItem#computeSafeDashPath}.
     * Spawns portal particles at origin, trail, and landing without dealing damage or playing sound.
     */
    private static void performBlinkDash(ServerLevel level, Player player) {
        Vec3 feetStart = player.position();
        Vec3 look = player.getLookAngle().normalize();
        List<Vec3> pathPoints = CryoSaberItem.computeSafeDashPath(level, player, 10.0);
        Vec3 dest = pathPoints.get(pathPoints.size() - 1);

        // Origin burst
        level.sendParticles(ParticleTypes.PORTAL, feetStart.x, feetStart.y + 1.0, feetStart.z,
                24, 0.35, 0.6, 0.35, 0.25);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, feetStart.x, feetStart.y + 1.0, feetStart.z,
                14, 0.3, 0.5, 0.3, 0.08);

        // Path trail
        for (int i = 0; i < pathPoints.size(); i++) {
            Vec3 pt = pathPoints.get(i);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, pt.x, pt.y + 1.0, pt.z,
                    3, 0.2, 0.3, 0.2, 0.02);
            if (i % 2 == 0) {
                level.sendParticles(ParticleTypes.PORTAL, pt.x, pt.y + 1.0, pt.z,
                        4, 0.25, 0.35, 0.25, 0.1);
            }
        }

        // Silent teleport & zero downward Y velocity
        player.teleportTo(dest.x, dest.y, dest.z);
        Vec3 endVel = look.scale(0.45);
        player.setDeltaMovement(endVel.x, Math.max(0.0, endVel.y), endVel.z);
        player.hurtMarked = true;
        player.resetFallDistance();

        // Destination burst (no sound)
        level.sendParticles(ParticleTypes.PORTAL, dest.x, dest.y + 1.0, dest.z,
                28, 0.35, 0.6, 0.35, 0.3);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, dest.x, dest.y + 1.0, dest.z,
                16, 0.3, 0.5, 0.3, 0.08);
    }

    /**
     * Shears right-click on living entities (Sheep, Mooshroom, Snow Golem, Bogged,
     * modded IShearable).
     */
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        CosmiliteOmniToolData data = getData(stack);
        if (!data.shears() || !canAfford(stack, player, data.getMiningEnergyCost())) {
            return InteractionResult.PASS;
        }
        if (target instanceof IShearable shearable) {
            Level level = target.level();
            BlockPos pos = target.blockPosition();
            if (shearable.isShearable(player, stack, level, pos)) {
                if (!level.isClientSide) {
                    List<ItemStack> drops = shearable.onSheared(player, stack, level, pos);
                    for (ItemStack drop : drops) {
                        shearable.spawnShearedDrop(level, pos, drop);
                    }
                    consumeEnergy(stack, STANDARD_ENERGY_COST, player, level);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return InteractionResult.PASS;
    }

    /**
     * Intercepts Beehive honeycomb harvesting and Pumpkin carving before vanilla
     * block {@code useItemOn}
     * runs, so we enforce the exact 500 AE energy cost and Unbreaking check.
     */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        CosmiliteOmniToolData data = getData(stack);

        if (!data.shears() || !canAfford(stack, player, data.getMiningEnergyCost())) {
            return InteractionResult.PASS;
        }

        // 1. Beehive / Bee Nest shearing (honey_level >= 5)
        if (state.getBlock() instanceof BeehiveBlock beehive
                && state.hasProperty(BeehiveBlock.HONEY_LEVEL)
                && state.getValue(BeehiveBlock.HONEY_LEVEL) >= BeehiveBlock.MAX_HONEY_LEVELS) {
            if (!level.isClientSide) {
                level.playSound(null, pos, SoundEvents.BEEHIVE_SHEAR, SoundSource.BLOCKS, 1.0F, 1.0F);
                BeehiveBlock.dropHoneycomb(level, pos);
                if (!CampfireBlock.isSmokeyPos(level, pos)) {
                    beehive.releaseBeesAndResetHoneyLevel(
                            level, state, pos, player, BeehiveBlockEntity.BeeReleaseStatus.EMERGENCY);
                } else {
                    beehive.resetHoneyLevel(level, state, pos);
                }
                level.gameEvent(player, GameEvent.SHEAR, pos);
                consumeEnergy(stack, STANDARD_ENERGY_COST, player, level);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // 2. Pumpkin carving
        if (state.getBlock() instanceof PumpkinBlock) {
            if (!level.isClientSide) {
                Direction clicked = context.getClickedFace();
                Direction facing = clicked.getAxis() == Direction.Axis.Y
                        ? player.getDirection().getOpposite()
                        : clicked;
                level.playSound(null, pos, SoundEvents.PUMPKIN_CARVE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.setBlock(
                        pos,
                        Blocks.CARVED_PUMPKIN.defaultBlockState().setValue(CarvedPumpkinBlock.FACING, facing),
                        11);
                ItemEntity seeds = new ItemEntity(
                        level,
                        pos.getX() + 0.5 + facing.getStepX() * 0.65,
                        pos.getY() + 0.1,
                        pos.getZ() + 0.5 + facing.getStepZ() * 0.65,
                        new ItemStack(Items.PUMPKIN_SEEDS, 4));
                seeds.setDeltaMovement(
                        0.05 * facing.getStepX() + level.random.nextDouble() * 0.02,
                        0.05,
                        0.05 * facing.getStepZ() + level.random.nextDouble() * 0.02);
                level.addFreshEntity(seeds);
                level.gameEvent(player, GameEvent.SHEAR, pos);
                consumeEnergy(stack, STANDARD_ENERGY_COST, player, level);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        ItemStack toolStack = context.getItemInHand();
        CosmiliteOmniToolData toolData = getData(toolStack);
        int effLightningMode = getEffectiveLightningMode(toolData);
        if (!player.isShiftKeyDown()
                && effLightningMode > CosmiliteOmniToolData.LIGHTNING_OFF
                && context.getLevel().getBlockState(context.getClickedPos()).getBlock()
                        instanceof net.minecraft.world.level.block.LightningRodBlock) {
            double cost = (effLightningMode == CosmiliteOmniToolData.LIGHTNING_NATURAL)
                    ? LIGHTNING_NATURAL_ENERGY_COST
                    : LIGHTNING_NORMAL_ENERGY_COST;
            boolean creative = player.getAbilities().instabuild;
            if (!creative && getAECurrentPower(toolStack) < cost) {
                if (!context.getLevel().isClientSide) {
                    String formatted = NumberFormat.getIntegerInstance(Locale.ROOT).format(Math.round(cost));
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.cosmilite_omni_tool.no_energy_lightning", formatted)
                                    .withStyle(ChatFormatting.RED),
                            true);
                }
                return InteractionResult.FAIL;
            }
            if (context.getLevel().isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (context.getLevel() instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
                long now = sl.getGameTime();
                Long prev = LAST_LIGHTNING_SUMMON_TICK.get(sp.getUUID());
                if (prev != null && now >= prev && (now - prev) < LIGHTNING_DEBOUNCE_TICKS) {
                    return InteractionResult.CONSUME;
                }
                BlockPos rodPos = context.getClickedPos();
                if (com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData
                        .isInActiveProhibitionOrBuffer(sl, rodPos)) {
                    sp.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.castle_no_lightning")
                                    .withStyle(ChatFormatting.RED),
                            true);
                    return InteractionResult.CONSUME;
                }
                LAST_LIGHTNING_SUMMON_TICK.put(sp.getUUID(), now);
                if (!creative) {
                    extractAEPower(toolStack, cost, Actionable.MODULATE);
                }
                net.minecraft.world.entity.LightningBolt bolt =
                        net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(sl);
                if (bolt != null) {
                    bolt.moveTo(Vec3.atBottomCenterOf(rodPos.above()));
                    // Always visual-only so AE2LT Lightning Collector captures HV/EHV without hurting mobs/bosses or starting fires
                    bolt.setVisualOnly(true);
                    if (effLightningMode == CosmiliteOmniToolData.LIGHTNING_NATURAL) {
                        // Must be set BEFORE addFreshEntity so AE2LT's EntityJoinLevelEvent attaches NATURAL_LIGHTNING
                        bolt.getPersistentData().putBoolean("ae2lt.natural_weather_lightning", true);
                    } else {
                        bolt.setCause(sp);
                    }
                    sl.addFreshEntity(bolt);
                }
                player.swing(context.getHand(), true);
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        }
        if (toolData.builderMode() && !player.isShiftKeyDown()) {
            if (context.getLevel().isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (context.getLevel() instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
                if (tryBuilderExtendPlace(sl, sp, toolStack, context.getClickedPos(), context.getClickedFace(), toolData)) {
                    player.swing(context.getHand(), true);
                    return InteractionResult.CONSUME;
                }
            }
            return InteractionResult.PASS;
        }
        ItemStack stack = context.getItemInHand();
        CosmiliteOmniToolData data = getData(stack);
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        boolean hasStandardPower = canAfford(stack, player, data.getMiningEnergyCost());

        if (hasStandardPower) {
            // 1. Brush (highest priority — only activates on BrushableBlockEntity so other
            // tools still work on normal blocks)
            if (data.brush() && level.getBlockEntity(pos) instanceof BrushableBlockEntity) {
                player.startUsingItem(context.getHand());
                return InteractionResult.CONSUME;
            }

            // 2. Shears (Growing plant tips; Beehive & Pumpkin already handled in
            // onItemUseFirst)
            if (data.shears()) {
                InteractionResult shearResult = tryShearsUseOn(level, pos, state, player, stack);
                if (shearResult.consumesAction()) {
                    return shearResult;
                }
            }

            // 3. Axe (Strip / Scrape oxidation / Wax off)
            if (data.axe()) {
                InteractionResult axeResult = tryAxeUseOn(context, level, pos, state, player, stack);
                if (axeResult.consumesAction()) {
                    return axeResult;
                }
            }

            // 4. Shovel (Flatten to Dirt Path / Douse Campfire)
            if (data.shovel()) {
                InteractionResult shovelResult = tryShovelUseOn(context, level, pos, state, player, stack);
                if (shovelResult.consumesAction()) {
                    return shovelResult;
                }
            }

            // 5. Hoe (Till Farmland / Rooted Dirt)
            if (data.hoe()) {
                InteractionResult hoeResult = tryHoeUseOn(context, level, pos, state, player, stack);
                if (hoeResult.consumesAction()) {
                    return hoeResult;
                }
            }
        }

        // 6. Wrench (0 AE cost — works even when unpowered, as long as Wrench toggle is ON)
        if (data.wrench()) {
            InteractionResult wrenchResult = CosmiliteOmniToolWrenchCompat.tryWrenchBlock(
                    context, level, pos, state, player, stack);
            if (wrenchResult.consumesAction()) {
                return wrenchResult;
            }
        }

        // 7. Flint & Steel (lowest priority; costs 1,000 AE)
        if (data.flintAndSteel()
                && hasStandardPower
                && canAfford(stack, player, FLINT_AND_STEEL_ENERGY_COST)) {
            InteractionResult fireResult = tryFlintAndSteelUseOn(context, level, pos, state, player, stack);
            if (fireResult.consumesAction()) {
                return fireResult;
            }
        }

        return InteractionResult.PASS;
    }

    private InteractionResult tryShearsUseOn(Level level, BlockPos pos, BlockState state, Player player,
            ItemStack stack) {
        if (state.getBlock() instanceof GrowingPlantHeadBlock plant && !plant.isMaxAge(state)) {
            if (!level.isClientSide) {
                level.playSound(null, pos, SoundEvents.GROWING_PLANT_CROP, SoundSource.BLOCKS, 1.0F, 1.0F);
                BlockState maxed = plant.getMaxAgeState(state);
                level.setBlockAndUpdate(pos, maxed);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, maxed));
                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                }
                consumeEnergy(stack, STANDARD_ENERGY_COST, player, level);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    private InteractionResult tryAxeUseOn(UseOnContext context, Level level, BlockPos pos, BlockState state,
            Player player, ItemStack stack) {
        BlockState modified = state.getToolModifiedState(context, ItemAbilities.AXE_STRIP, false);
        int levelEventId = -1;
        SoundEvent sound = null;

        if (modified != null) {
            sound = SoundEvents.AXE_STRIP;
        } else {
            modified = state.getToolModifiedState(context, ItemAbilities.AXE_SCRAPE, false);
            if (modified != null) {
                sound = SoundEvents.AXE_SCRAPE;
                levelEventId = 3005;
            } else {
                modified = state.getToolModifiedState(context, ItemAbilities.AXE_WAX_OFF, false);
                if (modified != null) {
                    sound = SoundEvents.AXE_WAX_OFF;
                    levelEventId = 3004;
                }
            }
        }

        if (modified == null) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            level.playSound(null, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (levelEventId != -1) {
                level.levelEvent(player, levelEventId, pos, 0);
            }
            level.setBlock(pos, modified, 11);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, modified));
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
            }
            consumeEnergy(stack, STANDARD_ENERGY_COST, player, level);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private InteractionResult tryShovelUseOn(UseOnContext context, Level level, BlockPos pos, BlockState state,
            Player player, ItemStack stack) {
        if (context.getClickedFace() == Direction.DOWN) {
            return InteractionResult.PASS;
        }

        BlockState flattened = state.getToolModifiedState(context, ItemAbilities.SHOVEL_FLATTEN, false);
        if (flattened != null && level.getBlockState(pos.above()).isAir()) {
            if (!level.isClientSide) {
                level.playSound(null, pos, SoundEvents.SHOVEL_FLATTEN, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.setBlock(pos, flattened, 11);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, flattened));
                consumeEnergy(stack, STANDARD_ENERGY_COST, player, level);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (state.getBlock() instanceof CampfireBlock && state.getValue(CampfireBlock.LIT)) {
            BlockState doused = state.getToolModifiedState(context, ItemAbilities.SHOVEL_DOUSE, false);
            if (doused != null) {
                if (!level.isClientSide) {
                    level.levelEvent(null, 1009, pos, 0);
                    CampfireBlock.dowse(player, level, pos, state);
                    level.setBlock(pos, doused, 11);
                    level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, doused));
                    consumeEnergy(stack, STANDARD_ENERGY_COST, player, level);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
        }

        return InteractionResult.PASS;
    }

    private InteractionResult tryHoeUseOn(UseOnContext context, Level level, BlockPos pos, BlockState state,
            Player player, ItemStack stack) {
        BlockState tilled = state.getToolModifiedState(context, ItemAbilities.HOE_TILL, false);
        if (tilled == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.playSound(null, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            level.setBlock(pos, tilled, 11);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, tilled));
            if (state.is(Blocks.ROOTED_DIRT)) {
                Block.popResourceFromFace(level, pos, context.getClickedFace(), new ItemStack(Items.HANGING_ROOTS));
            }
            consumeEnergy(stack, STANDARD_ENERGY_COST, player, level);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private InteractionResult tryFlintAndSteelUseOn(UseOnContext context, Level level, BlockPos pos, BlockState state,
            Player player, ItemStack stack) {
        // 1. Vanilla TntBlock & subclasses: ignite directly instead of placing adjacent fire!
        if (state.getBlock() instanceof TntBlock) {
            if (!level.isClientSide) {
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS,
                        1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                state.onCaughtFire(level, pos, context.getClickedFace(), player);
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
                level.gameEvent(player, GameEvent.PRIME_FUSE, pos);
                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, stack);
                }
                consumeEnergy(stack, FLINT_AND_STEEL_ENERGY_COST, player, level);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // 2. Modded TNT / explosive blocks (e.g. ae2:tiny_tnt, ae2lt:overload_tnt, etc.) that check Items.FLINT_AND_STEEL
        ResourceLocation blockKey = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String blockPath = blockKey.getPath().toLowerCase(Locale.ROOT);
        String className = state.getBlock().getClass().getSimpleName().toLowerCase(Locale.ROOT);
        if (blockPath.contains("tnt") || className.contains("tnt")) {
            BlockHitResult hit = new BlockHitResult(
                    context.getClickLocation(), context.getClickedFace(), pos, context.isInside());
            ItemInteractionResult tntResult = state.useItemOn(
                    new ItemStack(Items.FLINT_AND_STEEL), level, player, context.getHand(), hit);
            if (tntResult.consumesAction()) {
                if (!level.isClientSide) {
                    consumeEnergy(stack, FLINT_AND_STEEL_ENERGY_COST, player, level);
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            }
            if (!level.isClientSide) {
                state.onCaughtFire(level, pos, context.getClickedFace(), player);
                if (!level.getBlockState(pos).equals(state)) {
                    level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS,
                            1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                    level.gameEvent(player, GameEvent.PRIME_FUSE, pos);
                    consumeEnergy(stack, FLINT_AND_STEEL_ENERGY_COST, player, level);
                    return InteractionResult.SUCCESS;
                }
            }
        }

        // 3. Standard NeoForge FIRESTARTER_LIGHT blocks (Campfires, Candles, Candle Cakes, etc.)
        BlockState litState = state.getToolModifiedState(context, ItemAbilities.FIRESTARTER_LIGHT, false);
        if (litState != null) {
            if (!level.isClientSide) {
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS,
                        1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                level.setBlock(pos, litState, 11);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                consumeEnergy(stack, FLINT_AND_STEEL_ENERGY_COST, player, level);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // 4. Fallback: light adjacent fire block
        BlockPos firePos = pos.relative(context.getClickedFace());
        if (BaseFireBlock.canBePlacedAt(level, firePos, context.getHorizontalDirection())) {
            if (!level.isClientSide) {
                level.playSound(null, firePos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS,
                        1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);
                BlockState fireState = BaseFireBlock.getState(level, firePos);
                level.setBlock(firePos, fireState, 11);
                level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);
                if (player instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, firePos, stack);
                }
                consumeEnergy(stack, FLINT_AND_STEEL_ENERGY_COST, player, level);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return InteractionResult.PASS;
    }

    // ==================== Brush Continuous-Use Mechanics ====================

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BRUSH;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return BRUSH_USE_DURATION;
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        if (remainingUseDuration < 0 || !(livingEntity instanceof Player player)) {
            livingEntity.releaseUsingItem();
            return;
        }
        CosmiliteOmniToolData data = getData(stack);
        if (!data.brush() || !canAfford(stack, player, STANDARD_ENERGY_COST)) {
            livingEntity.releaseUsingItem();
            return;
        }

        HitResult hitResult = ProjectileUtil.getHitResultOnViewVector(
                player,
                entity -> !entity.isSpectator() && entity.isPickable(),
                player.blockInteractionRange());
        if (!(hitResult instanceof BlockHitResult blockHit) || hitResult.getType() != HitResult.Type.BLOCK) {
            livingEntity.releaseUsingItem();
            return;
        }

        int elapsed = this.getUseDuration(stack, livingEntity) - remainingUseDuration + 1;
        if (elapsed % BRUSH_INTERVAL_TICKS == 5) {
            BlockPos blockPos = blockHit.getBlockPos();
            BlockState blockState = level.getBlockState(blockPos);

            HumanoidArm arm = livingEntity.getUsedItemHand() == InteractionHand.MAIN_HAND
                    ? player.getMainArm()
                    : player.getMainArm().getOpposite();

            if (blockState.shouldSpawnTerrainParticles()
                    && blockState.getRenderShape() != net.minecraft.world.level.block.RenderShape.INVISIBLE) {
                spawnBrushDustParticles(level, blockHit, blockState, livingEntity.getViewVector(0.0F), arm);
            }

            SoundEvent brushSound = blockState.getBlock() instanceof BrushableBlock brushableBlock
                    ? brushableBlock.getBrushSound()
                    : SoundEvents.BRUSH_GENERIC;
            level.playSound(player, blockPos, brushSound, SoundSource.BLOCKS);

            if (!level.isClientSide() && level.getBlockEntity(blockPos) instanceof BrushableBlockEntity brushable) {
                boolean completed = brushable.brush(level.getGameTime(), player, blockHit.getDirection());
                if (completed) {
                    consumeEnergy(stack, STANDARD_ENERGY_COST, player, level);
                }
            }
        }
    }

    private static void spawnBrushDustParticles(Level level, BlockHitResult hit, BlockState state,
            Vec3 viewVec, HumanoidArm arm) {
        int armSign = arm == HumanoidArm.RIGHT ? 1 : -1;
        int count = level.getRandom().nextInt(7, 12);
        BlockParticleOption particle = new BlockParticleOption(ParticleTypes.BLOCK, state);
        Direction face = hit.getDirection();
        Vec3 loc = hit.getLocation();

        double xd;
        double yd;
        double zd;
        switch (face) {
            case DOWN, UP -> {
                xd = viewVec.z() * armSign;
                yd = 0.0;
                zd = -viewVec.x() * armSign;
            }
            case NORTH -> {
                xd = 1.0;
                yd = 0.0;
                zd = -0.1;
            }
            case SOUTH -> {
                xd = -1.0;
                yd = 0.0;
                zd = 0.1;
            }
            case WEST -> {
                xd = -0.1;
                yd = 0.0;
                zd = -1.0;
            }
            case EAST -> {
                xd = 0.1;
                yd = 0.0;
                zd = 1.0;
            }
            default -> {
                xd = 0.0;
                yd = 0.0;
                zd = 0.0;
            }
        }

        int scaledCount = com.sakurarina.sakuramemorial.config.SakuraClientConfig
                .scaleParticleCount(count, level.getRandom());
        for (int j = 0; j < scaledCount; j++) {
            level.addParticle(
                    particle,
                    loc.x - (face == Direction.WEST ? 1.0E-6F : 0.0F),
                    loc.y,
                    loc.z - (face == Direction.NORTH ? 1.0E-6F : 0.0F),
                    xd * armSign * 3.0 * level.getRandom().nextDouble(),
                    yd,
                    zd * armSign * 3.0 * level.getRandom().nextDouble());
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

    // ==================== Energy Bar & Tooltip ====================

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
        long curAe = Math.round(getAECurrentPower(stack));
        long maxAe = Math.round(getAEMaxPower(stack));
        CosmiliteOmniToolData data = getData(stack);

        // Energy readout
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.cosmilite_omni_tool.energy",
                fmt.format(curAe), fmt.format(maxAe)).withStyle(ChatFormatting.LIGHT_PURPLE));

        // Unpowered warning
        if (!hasPowerForStandardAction(stack)) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.cosmilite_omni_tool.unpowered")
                    .withStyle(ChatFormatting.RED));
        }

        // Mining speed readout
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.cosmilite_omni_tool.mining_speed",
                formatSpeed(data.miningSpeed())).withStyle(ChatFormatting.AQUA));

        // Built-in Silk Touch / Fortune status (hidden when Fortune == 0 and Silk Touch OFF)
        if (data.silkTouch()) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.cosmilite_omni_tool.enchant_mode_silk_touch")
                    .withStyle(ChatFormatting.GOLD));
        } else if (data.fortuneLevel() > 0) {
            tooltip.add(Component.translatable(
                    "tooltip.sakuramemorial.cosmilite_omni_tool.enchant_mode_fortune",
                    toRomanNumeral(data.fortuneLevel())).withStyle(ChatFormatting.GOLD));
        }

        // Auto-Smelt status
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.cosmilite_omni_tool.auto_smelt",
                Component.translatable(data.autoSmelt()
                                ? "tooltip.sakuramemorial.common.on"
                                : "tooltip.sakuramemorial.common.off")
                        .withStyle(data.autoSmelt() ? ChatFormatting.GOLD : ChatFormatting.GRAY)
        ).withStyle(ChatFormatting.GRAY));

        // Chain Mining status & shape
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.cosmilite_omni_tool.chain_status",
                Component.translatable(data.chainEnabled()
                                ? "tooltip.sakuramemorial.common.on"
                                : "tooltip.sakuramemorial.common.off")
                        .withStyle(data.chainEnabled() ? ChatFormatting.GREEN : ChatFormatting.GRAY),
                data.chainShape().getDisplayName().copy().withStyle(ChatFormatting.AQUA),
                data.chainLimit()
        ).withStyle(ChatFormatting.GRAY));

        // Lightning rod summoning mode (when enabled)
        int effLightning = getEffectiveLightningMode(data);
        if (effLightning == CosmiliteOmniToolData.LIGHTNING_NORMAL) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.cosmilite_omni_tool.lightning_normal")
                    .withStyle(ChatFormatting.YELLOW));
        } else if (effLightning == CosmiliteOmniToolData.LIGHTNING_NATURAL) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.cosmilite_omni_tool.lightning_natural")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }

        // Sub-tool status line (no redundant prefix)
        MutableComponent modesLine = Component.empty();
        modesLine.append(formatModeChip("pickaxe", data.pickaxe()));
        modesLine.append(Component.literal(" "));
        modesLine.append(formatModeChip("axe", data.axe()));
        modesLine.append(Component.literal(" "));
        modesLine.append(formatModeChip("shovel", data.shovel()));
        modesLine.append(Component.literal(" "));
        modesLine.append(formatModeChip("hoe", data.hoe()));
        modesLine.append(Component.literal(" "));
        modesLine.append(formatModeChip("shears", data.shears()));
        modesLine.append(Component.literal(" "));
        modesLine.append(formatModeChip("brush", data.brush()));
        modesLine.append(Component.literal(" "));
        modesLine.append(formatModeChip("wrench", data.wrench()));
        modesLine.append(Component.literal(" "));
        modesLine.append(formatModeChip("flint_and_steel", data.flintAndSteel()));
        tooltip.add(modesLine);

        // Wireless Access Point link status (unified with Sakura Memorial Card)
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

        tooltip.add(Component.translatable("tooltip.sakuramemorial.cosmilite_omni_tool.hint_gui")
                .withStyle(ChatFormatting.GRAY));
    }

    private static Component formatModeChip(String key, boolean enabled) {
        return Component.translatable("tooltip.sakuramemorial.cosmilite_omni_tool.mode." + key)
                .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.GRAY);
    }

    public static String toRomanNumeral(int level) {
        return switch (level) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            case 6 -> "VI";
            case 7 -> "VII";
            case 8 -> "VIII";
            case 9 -> "IX";
            case 10 -> "X";
            default -> Integer.toString(level);
        };
    }

    public static String formatSpeed(float speed) {
        if (Math.abs(speed - Math.round(speed)) < 0.05F) {
            return Integer.toString(Math.round(speed));
        }
        return String.format(Locale.ROOT, "%.1f", speed);
    }

    // ==================== Builder Wand Mode (Extend + Angel Core, ME-First Pull) ====================

    /**
     * Computes the mid-air block position for Angel Core placement (4 blocks along the player's look vector).
     * Returns {@code null} if out of bounds, non-replaceable, or obstructed.
     */
    @Nullable
    public static BlockPos computeAngelCoreTarget(Level level, Player player, ItemStack offhand) {
        if (offhand.isEmpty() || !(offhand.getItem() instanceof net.minecraft.world.item.BlockItem blockItem)) {
            return null;
        }
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        BlockPos targetPos = BlockPos.containing(eye.add(look.scale(4.0)));
        if (!level.isInWorldBounds(targetPos) || !level.getBlockState(targetPos).canBeReplaced()) {
            return null;
        }
        BlockState placeState = blockItem.getBlock().defaultBlockState();
        if (!level.isUnobstructed(placeState, targetPos, net.minecraft.world.phys.shapes.CollisionContext.of(player))) {
            return null;
        }
        return targetPos;
    }

    /**
     * Collects all contiguous block positions that Builder Wand Extend mode will place on {@code face}.
     */
    public static java.util.List<BlockPos> collectBuilderExtendTargets(
            Level level, Player player, BlockPos clickedPos, Direction face, int maxCount
    ) {
        BlockState clickedState = level.getBlockState(clickedPos);
        if (clickedState.isAir()) {
            return java.util.List.of();
        }
        Block targetBlock = clickedState.getBlock();
        if (!(targetBlock.asItem() instanceof net.minecraft.world.item.BlockItem)) {
            return java.util.List.of();
        }
        int cap = Math.min(64, Math.max(1, maxCount));
        java.util.ArrayDeque<BlockPos> queue = new java.util.ArrayDeque<>();
        java.util.LinkedHashSet<BlockPos> visited = new java.util.LinkedHashSet<>();
        java.util.List<BlockPos> placePositions = new java.util.ArrayList<>();
        queue.add(clickedPos);
        visited.add(clickedPos);

        Direction[] planeDirs = switch (face.getAxis()) {
            case X -> new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.UP, Direction.DOWN};
            case Y -> new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
            case Z -> new Direction[]{Direction.EAST, Direction.WEST, Direction.UP, Direction.DOWN};
        };

        while (!queue.isEmpty() && placePositions.size() < cap) {
            BlockPos cur = queue.poll();
            BlockPos dst = cur.relative(face);
            if (level.isInWorldBounds(dst) && level.getBlockState(dst).canBeReplaced()
                    && level.isUnobstructed(clickedState, dst, net.minecraft.world.phys.shapes.CollisionContext.of(player))) {
                placePositions.add(dst);
            }
            for (Direction d : planeDirs) {
                BlockPos next = cur.relative(d);
                if (!visited.contains(next) && level.getBlockState(next).is(targetBlock)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }
        return placePositions;
    }

    private boolean tryAngelCorePlace(
            ServerLevel level, ServerPlayer player, ItemStack toolStack, InteractionHand hand, CosmiliteOmniToolData data
    ) {
        ItemStack offhand = player.getOffhandItem();
        BlockPos targetPos = computeAngelCoreTarget(level, player, offhand);
        if (targetPos == null || !(offhand.getItem() instanceof net.minecraft.world.item.BlockItem blockItem)) {
            return false;
        }
        double cost = data.getMiningEnergyCost();
        boolean creative = player.getAbilities().instabuild;
        if (!creative && getAECurrentPower(toolStack) < cost) {
            return false;
        }
        BlockState placeState = blockItem.getBlock().defaultBlockState();
        if (!creative && !consumeBlockMeFirst(level, player, toolStack, blockItem)) {
            return false;
        }
        if (!creative) {
            extractAEPower(toolStack, cost, Actionable.MODULATE);
        }
        level.setBlock(targetPos, placeState, Block.UPDATE_ALL);
        var soundType = placeState.getSoundType(level, targetPos, player);
        level.playSound(null, targetPos, soundType.getPlaceSound(), SoundSource.BLOCKS,
                (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
        return true;
    }

    private boolean tryBuilderExtendPlace(
            ServerLevel level, ServerPlayer player, ItemStack toolStack,
            BlockPos clickedPos, Direction face, CosmiliteOmniToolData data
    ) {
        BlockState clickedState = level.getBlockState(clickedPos);
        if (clickedState.isAir()) {
            return false;
        }
        Block targetBlock = clickedState.getBlock();
        net.minecraft.world.item.Item blockItemRaw = targetBlock.asItem();
        if (!(blockItemRaw instanceof net.minecraft.world.item.BlockItem blockItem)) {
            return false;
        }
        int maxCount = Math.min(64, Math.max(1, data.chainLimit()));
        double perBlockCost = data.getMiningEnergyCost();
        boolean creative = player.getAbilities().instabuild;

        java.util.List<BlockPos> placePositions = collectBuilderExtendTargets(level, player, clickedPos, face, maxCount);
        if (placePositions.isEmpty()) {
            return false;
        }

        int placed = 0;
        for (BlockPos pos : placePositions) {
            if (!creative && getAECurrentPower(toolStack) < perBlockCost) {
                break;
            }
            if (!creative && !consumeBlockMeFirst(level, player, toolStack, blockItem)) {
                break;
            }
            if (!creative) {
                extractAEPower(toolStack, perBlockCost, Actionable.MODULATE);
            }
            level.setBlock(pos, clickedState, Block.UPDATE_ALL);
            placed++;
        }

        if (placed > 0) {
            var soundType = clickedState.getSoundType(level, clickedPos, player);
            level.playSound(null, clickedPos, soundType.getPlaceSound(), SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
            return true;
        }
        return false;
    }

    /**
     * Pulls 1 block item strictly prioritizing:
     * 1. Linked ME Network (tool's own wireless link, or carried Wireless Mnemosyne Terminal)
     * 2. Player main inventory (slots 0..35, preserving offhand!)
     * 3. Player offhand (only when both ME and main inventory have none)
     */
    private static boolean consumeBlockMeFirst(
            ServerLevel level, ServerPlayer player, ItemStack toolStack, net.minecraft.world.item.BlockItem blockItem
    ) {
        appeng.api.stacks.AEItemKey key = appeng.api.stacks.AEItemKey.of(blockItem);
        if (key != null) {
            appeng.api.networking.security.IActionSource src = appeng.api.networking.security.IActionSource.ofPlayer(player);
            // 1a. Tool's own linked ME grid
            IGrid grid = WirelessLinkHelper.syncAndResolveLinkedGrid(level, toolStack);
            if (grid != null) {
                long taken = grid.getStorageService().getInventory().extract(key, 1L, Actionable.MODULATE, src);
                if (taken >= 1L) {
                    return true;
                }
            }
            // 1b. Carried Wireless Mnemosyne Terminal ME grid
            ItemStack wt = com.sakurarina.sakuramemorial.event.MnemosyneWirelessEvents.findWirelessTerminal(player);
            if (!wt.isEmpty()) {
                IGrid wtGrid = com.sakurarina.sakuramemorial.event.MnemosyneWirelessEvents.resolveActiveGrid(player, wt);
                if (wtGrid != null) {
                    long taken = wtGrid.getStorageService().getInventory().extract(key, 1L, Actionable.MODULATE, src);
                    if (taken >= 1L) {
                        return true;
                    }
                }
            }
        }
        // 2. Player main inventory (preserve offhand!)
        var inv = player.getInventory();
        for (int i = 0; i < inv.items.size(); i++) {
            ItemStack st = inv.items.get(i);
            if (!st.isEmpty() && st.is(blockItem)) {
                st.shrink(1);
                inv.setChanged();
                return true;
            }
        }
        // 3. Fallback to offhand
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.is(blockItem)) {
            off.shrink(1);
            inv.setChanged();
            return true;
        }
        return false;
    }
}
