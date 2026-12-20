package com.loliprincessnina.sakuramemorial.item;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.implementations.items.IAEItemPowerStorage;
import com.loliprincessnina.sakuramemorial.block.BuddingSakuraCrystalBlock;
import com.loliprincessnina.sakuramemorial.client.ClientScreenOpener;
import com.loliprincessnina.sakuramemorial.recipe.CrystalGrowthRegistry;
import com.loliprincessnina.sakuramemorial.util.ChainMiningHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.EnderChestBlock;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.RedStoneOreBlock;
import net.minecraft.world.level.block.SculkCatalystBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.SculkShriekerBlock;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * AE-powered Memorial Staff (幻憶手杖):
 * - Max energy: 1,024,000 AE (1,024 uses at 1,000 AE per harvested block)
 * - Starts at 0 AE when crafted; never takes vanilla durability damage or breaks.
 * - Right-Click or Shift + Right-Click harvests:
 *   1. Unbreakable / special blocks (Budding blocks, Bedrock, Reinforced Deepslate, End Portal Frame,
 *      Spawners, Trial Spawners, Vaults, AE2LT Firmament Conversion Core, cross-mod special blocks).
 *   2. Any vanilla or modded block that requires Silk Touch to obtain intact (Glass, Ice, Ores,
 *      Sea Lantern, Glowstone, Sculk, Ender Chest, Beehive, Crystal Buds/Clusters, etc.).
 * - Supports 26-neighbor (3x3x3 including diagonals) BFS chain harvesting (default OFF, default limit 64,
 *   configurable 1..1024 via Right-Click / Shift + Right-Click air; holding Ctrl forces chain harvesting
 *   without altering the persisted toggle), deducting 1,000 AE per actually harvested block.
 */
public class MemorialStaffItem extends Item implements IAEItemPowerStorage {

    public static final double MAX_POWER = 1_024_000.0;
    public static final double USE_COST = 1_000.0;
    private static final double CHARGE_RATE = 16_000.0;

    private static final ResourceLocation FIRMAMENT_CORE_ID =
            ResourceLocation.fromNamespaceAndPath("ae2lt", "firmament_conversion_core");
    private static final Set<ResourceLocation> UNBREAKABLE_MACHINE_IDS = Set.of(
            FIRMAMENT_CORE_ID,
            ResourceLocation.fromNamespaceAndPath("evilcraft", "environmental_accumulator"),
            ResourceLocation.fromNamespaceAndPath("malum", "void_conduit"),
            ResourceLocation.fromNamespaceAndPath("malum", "weeping_well_center"),
            ResourceLocation.fromNamespaceAndPath("apotheosis", "boss_spawner")
    );

    public MemorialStaffItem() {
        super(SakuraNameStyle.MEMORIAL_STAFF.applyTo(new Properties().stacksTo(1).fireResistant()));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.MEMORIAL_STAFF.apply(super.getName(stack));
    }

    public static MemorialStaffData getData(ItemStack stack) {
        MemorialStaffData data = stack.get(ModDataComponents.MEMORIAL_STAFF_DATA.get());
        return data != null ? data : MemorialStaffData.DEFAULT;
    }

    public static void setData(ItemStack stack, MemorialStaffData data) {
        stack.set(ModDataComponents.MEMORIAL_STAFF_DATA.get(), data != null ? data : MemorialStaffData.DEFAULT);
    }

    /**
     * Right-Click or Shift + Right-Click air opens the chain configuration screen.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() == HitResult.Type.MISS) {
            if (level.isClientSide) {
                ClientScreenOpener.openMemorialStaffScreen(hand, getData(stack));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return InteractionResultHolder.pass(stack);
    }

    /**
     * Intercepts Right-Click and Shift + Right-Click on harvestable blocks (special targets + Silk Touch targets)
     * before interactive blocks like Ender Chests or Beehives open their UI.
     */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }

        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (state.isAir()) {
            return InteractionResult.PASS;
        }

        boolean specialTarget = isSpecialHarvestableTarget(block);

        if (level.isClientSide) {
            ClientScreenOpener.syncCtrlKeyIfChanged();
            return (specialTarget || isLikelySilkTouchTarget(state))
                    ? InteractionResult.SUCCESS
                    : InteractionResult.PASS;
        }

        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.PASS;
        }

        Item dropItem = block.asItem();
        if (dropItem == Items.AIR) {
            return InteractionResult.PASS;
        }

        ItemStack silkTool = ItemStack.EMPTY;
        if (!specialTarget) {
            silkTool = resolveSilkTouchToolIfRequired(serverLevel, pos, state, dropItem);
            if (silkTool.isEmpty()) {
                return InteractionResult.PASS;
            }
        }

        boolean creative = player.getAbilities().instabuild;
        int maxAffordable = Integer.MAX_VALUE;
        if (!creative) {
            double stored = getAECurrentPower(stack);
            maxAffordable = (int) Math.floor((stored + 1e-6) / USE_COST);
            if (maxAffordable <= 0) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.memorial_staff.no_energy")
                                .withStyle(ChatFormatting.RED),
                        true
                );
                return InteractionResult.FAIL;
            }
        }

        MemorialStaffData data = getData(stack);
        boolean doChain = ChainMiningHelper.isCtrlDown(player) || data.chainEnabled();
        int desiredLimit = doChain
                ? Mth.clamp(data.chainLimit(), MemorialStaffData.MIN_CHAIN_LIMIT, MemorialStaffData.MAX_CHAIN_LIMIT)
                : 1;
        int effectiveLimit = creative ? desiredLimit : Math.min(desiredLimit, maxAffordable);

        List<BlockPos> targets = collectChainBlocks(serverLevel, pos, block, effectiveLimit);
        int harvested = 0;

        for (BlockPos targetPos : targets) {
            if (!serverLevel.mayInteract(player, targetPos)) {
                continue;
            }
            BlockState targetState = serverLevel.getBlockState(targetPos);
            if (targetState.getBlock() != block) {
                continue;
            }

            List<ItemStack> drops = new ArrayList<>();
            if (specialTarget) {
                ItemStack dropStack = new ItemStack(dropItem, 1);
                BlockEntity be = serverLevel.getBlockEntity(targetPos);
                if (be != null) {
                    be.saveToItem(dropStack, serverLevel.registryAccess());
                    serverLevel.removeBlockEntity(targetPos);
                }
                drops.add(dropStack);
            } else {
                List<ItemStack> silkDrops = targetState.getDrops(buildLootParams(serverLevel, targetPos, silkTool));
                if (silkDrops.isEmpty()) {
                    ItemStack fallback = new ItemStack(dropItem, 1);
                    BlockEntity be = serverLevel.getBlockEntity(targetPos);
                    if (be != null) {
                        be.saveToItem(fallback, serverLevel.registryAccess());
                    }
                    drops.add(fallback);
                } else {
                    for (ItemStack s : silkDrops) {
                        if (!s.isEmpty()) {
                            drops.add(s.copy());
                        }
                    }
                }
                if (serverLevel.getBlockEntity(targetPos) != null) {
                    serverLevel.removeBlockEntity(targetPos);
                }
            }

            serverLevel.setBlock(targetPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);

            for (ItemStack drop : drops) {
                if (!player.getInventory().add(drop)) {
                    player.drop(drop, false);
                }
            }
            harvested++;
        }

        if (harvested <= 0) {
            return InteractionResult.PASS;
        }

        if (!creative) {
            extractAEPower(stack, harvested * USE_COST, Actionable.MODULATE);
        }

        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();

        if (harvested > 1) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.memorial_staff.harvested_chain", harvested)
                            .withStyle(ChatFormatting.AQUA),
                    true
            );
        }

        serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.9F, 1.15F);
        return InteractionResult.CONSUME;
    }

    /**
     * 26-neighbor (3x3x3 including diagonals) BFS traversal via {@link ChainMiningHelper}:
     * collects up to {@code maxTargets} connected identical blocks strictly within already-loaded chunks.
     */
    public static List<BlockPos> collectChainBlocks(
            Level level,
            BlockPos originPos,
            Block targetBlock,
            int maxTargets
    ) {
        return ChainMiningHelper.collectBfs(
                level,
                originPos,
                maxTargets,
                true,
                pos -> level.getBlockState(pos).getBlock() == targetBlock
        );
    }

    /**
     * Dynamically tests on the server whether {@code state} requires Silk Touch to drop itself intact.
     * Returns the enchanted Silk Touch dummy tool if true, or {@link ItemStack#EMPTY} otherwise.
     */
    private static ItemStack resolveSilkTouchToolIfRequired(
            ServerLevel level,
            BlockPos pos,
            BlockState state,
            Item dropItem
    ) {
        if (state.getDestroySpeed(level, pos) < 0.0F) {
            return ItemStack.EMPTY;
        }
        ItemStack normalTool = createBestDummyTool(state);
        ItemStack silkTool = normalTool.copy();
        Holder<Enchantment> silkHolder = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.SILK_TOUCH);
        silkTool.enchant(silkHolder, 1);

        List<ItemStack> silkDrops = state.getDrops(buildLootParams(level, pos, silkTool));
        if (!containsItem(silkDrops, dropItem)) {
            return ItemStack.EMPTY;
        }

        // Roll normal drops 3 times to avoid false positives on probabilistic blocks (e.g., Gravel)
        for (int i = 0; i < 3; i++) {
            List<ItemStack> normalDrops = state.getDrops(buildLootParams(level, pos, normalTool));
            if (containsItem(normalDrops, dropItem)) {
                return ItemStack.EMPTY;
            }
        }
        return silkTool;
    }

    private static ItemStack createBestDummyTool(BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_AXE)) {
            return new ItemStack(Items.NETHERITE_AXE);
        }
        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) {
            return new ItemStack(Items.NETHERITE_SHOVEL);
        }
        if (state.is(BlockTags.MINEABLE_WITH_HOE)) {
            return new ItemStack(Items.NETHERITE_HOE);
        }
        return new ItemStack(Items.NETHERITE_PICKAXE);
    }

    private static LootParams.Builder buildLootParams(ServerLevel level, BlockPos pos, ItemStack tool) {
        LootParams.Builder builder = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.TOOL, tool);
        BlockEntity be = level.getBlockEntity(pos);
        if (be != null) {
            builder.withOptionalParameter(LootContextParams.BLOCK_ENTITY, be);
        }
        return builder;
    }

    private static boolean containsItem(List<ItemStack> drops, Item target) {
        for (ItemStack s : drops) {
            if (!s.isEmpty() && s.is(target)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Client-side check for whether {@code state} can be harvested by the Memorial Staff,
     * used for instant right-click feedback and chain-selection wireframe preview.
     */
    public static boolean isClientHarvestableTarget(BlockState state) {
        if (state.isAir()) {
            return false;
        }
        Block block = state.getBlock();
        if (block.asItem() == Items.AIR) {
            return false;
        }
        return isSpecialHarvestableTarget(block) || isLikelySilkTouchTarget(state);
    }

    /**
     * Fast client-side heuristic for Silk Touch blocks so client hand-swing and UI suppression feel instant.
     * Server-side {@link #resolveSilkTouchToolIfRequired} remains authoritative for all vanilla & modded blocks.
     */
    public static boolean isLikelySilkTouchTarget(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof TransparentBlock
                || block instanceof StainedGlassBlock
                || block instanceof StainedGlassPaneBlock
                || block instanceof IceBlock
                || block instanceof DropExperienceBlock
                || block instanceof RedStoneOreBlock
                || block instanceof AmethystClusterBlock
                || block instanceof EnderChestBlock
                || block instanceof BeehiveBlock
                || block instanceof CampfireBlock
                || block instanceof SculkCatalystBlock
                || block instanceof SculkShriekerBlock
                || block instanceof SculkSensorBlock) {
            return true;
        }
        if (state.is(Tags.Blocks.ORES)
                || state.is(Tags.Blocks.GLASS_BLOCKS)
                || state.is(Tags.Blocks.GLASS_PANES)
                || state.is(BlockTags.ICE)
                || state.is(BlockTags.IMPERMEABLE)
                || state.is(BlockTags.LEAVES)) {
            return true;
        }
        return block == Blocks.GLOWSTONE
                || block == Blocks.SEA_LANTERN
                || block == Blocks.BOOKSHELF
                || block == Blocks.CHISELED_BOOKSHELF
                || block == Blocks.GRASS_BLOCK
                || block == Blocks.MYCELIUM
                || block == Blocks.PODZOL
                || block == Blocks.STONE
                || block == Blocks.DEEPSLATE
                || block == Blocks.SCULK
                || block == Blocks.SCULK_VEIN
                || block == Blocks.MELON
                || block == Blocks.TURTLE_EGG
                || block == Blocks.GLASS_PANE;
    }

    public static boolean isHarvestableTarget(Block block) {
        return isSpecialHarvestableTarget(block);
    }

    public static boolean isSpecialHarvestableTarget(Block block) {
        if (block == Blocks.BEDROCK
                || block == Blocks.REINFORCED_DEEPSLATE
                || block == Blocks.END_PORTAL_FRAME
                || block == Blocks.SPAWNER
                || block == Blocks.TRIAL_SPAWNER
                || block == Blocks.VAULT
                || block == Blocks.BUDDING_AMETHYST
                || block instanceof BuddingSakuraCrystalBlock) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (UNBREAKABLE_MACHINE_IDS.contains(id)) {
            return true;
        }
        if (CrystalGrowthRegistry.isBuddingBlock(id)) {
            return true;
        }
        String path = id.getPath();
        return path.contains("budding") || path.contains("mother_rock") || path.contains("parent_rock");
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
        return 0xFF8CC4; // Sakura pink energy bar
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        NumberFormat fmt = NumberFormat.getIntegerInstance(Locale.ROOT);
        long cur = Math.round(getAECurrentPower(stack));
        long max = Math.round(getAEMaxPower(stack));
        MemorialStaffData data = getData(stack);

        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.memorial_staff.energy",
                fmt.format(cur), fmt.format(max)
        ).withStyle(ChatFormatting.LIGHT_PURPLE));

        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.memorial_staff.chain_status",
                Component.translatable(data.chainEnabled()
                                ? "tooltip.sakuramemorial.common.on"
                                : "tooltip.sakuramemorial.common.off")
                        .withStyle(data.chainEnabled() ? ChatFormatting.GREEN : ChatFormatting.GRAY),
                data.chainLimit()
        ).withStyle(ChatFormatting.GRAY));

        tooltip.add(Component.translatable("tooltip.sakuramemorial.memorial_staff.desc")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.sakuramemorial.memorial_staff.hint_gui")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
