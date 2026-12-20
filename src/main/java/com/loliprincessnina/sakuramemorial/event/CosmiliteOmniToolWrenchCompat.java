package com.loliprincessnina.sakuramemorial.event;

import appeng.api.orientation.IOrientationStrategy;
import appeng.blockentity.AEBaseBlockEntity;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.SakuraMachineBlock;
import com.loliprincessnina.sakuramemorial.block.SakuraMemorialDriveBlock;
import com.loliprincessnina.sakuramemorial.item.CosmiliteOmniToolData;
import com.loliprincessnina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.loliprincessnina.sakuramemorial.util.ChainMiningHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Standard zero-cost generic Wrench integration for {@link CosmiliteOmniToolItem}.
 * <ul>
 * <li>Supports AE2, Ender IO, Powah, Ad Astra, Oritech, AE2LT, Sakura Memorial machines,
 * and generic rotatable blocks via standard wrench tags and rotation/dismantle hooks.</li>
 * <li>Works even when the Omni-Tool has 0 AE energy (always 0 AE cost).</li>
 * <li>When the Wrench toggle is disabled in the GUI, guards against external tag-based wrench event hooks
 * so no rotation or dismantling can occur.</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class CosmiliteOmniToolWrenchCompat {

    private record ActiveOmniBreakCapture(BlockPos pos, UUID playerId, long gameTime) {
    }

    private static final Map<net.minecraft.resources.ResourceKey<Level>, Map<BlockPos, ActiveOmniBreakCapture>> ACTIVE_BREAK_CAPTURES =
            new ConcurrentHashMap<>();

    private static final ThreadLocal<Boolean> IS_CHAIN_MINING = ThreadLocal.withInitial(() -> Boolean.FALSE);

    // Cached optional mod classes & methods (soft reflection, zero hard dependencies)
    private static volatile boolean reflectionInitialized = false;
    private static volatile boolean createGogglesRegistered = false;
    @Nullable private static Class<?> enderIoWrenchableClass;
    @Nullable private static Class<?> powahEnergyBlockClass;
    @Nullable private static Class<?> powahEnergizingOrbClass;
    @Nullable private static Class<?> ae2ltDisassemblableClass;

    @Nullable private static Class<?> adAstraWrenchableClass;
    @Nullable private static Method adAstraOnWrenchMethod;

    @Nullable private static Class<?> oritechWrenchableClass;
    @Nullable private static Method oritechOnWrenchUseMethod;

    private CosmiliteOmniToolWrenchCompat() {
    }

    /**
     * Registers {@link CosmiliteOmniToolItem} with Create's {@code GogglesItem.addIsWearingPredicate}
     * when Create is loaded, so holding the Omni-Tool in mainhand or offhand grants Engineer's Goggles HUD info.
     */
    public static void registerCreateGogglesCompat() {
        if (createGogglesRegistered || !ModList.get().isLoaded("create")) {
            return;
        }
        createGogglesRegistered = true;
        try {
            Class<?> gogglesClass = Class.forName("com.simibubi.create.content.equipment.goggles.GogglesItem");
            Method addPredicate = gogglesClass.getMethod("addIsWearingPredicate", Predicate.class);
            Predicate<Player> heldOmniTool = player -> player != null
                    && (player.getMainHandItem().getItem() instanceof CosmiliteOmniToolItem
                    || player.getOffhandItem().getItem() instanceof CosmiliteOmniToolItem);
            addPredicate.invoke(null, heldOmniTool);
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.warn("[Sakura Memorial] Failed to register Create Engineer's Goggles compat for Cosmilite Omni-Tool", t);
        }
    }

    private static void ensureReflectionInitialized() {
        if (reflectionInitialized) {
            return;
        }
        synchronized (CosmiliteOmniToolWrenchCompat.class) {
            if (reflectionInitialized) {
                return;
            }
            enderIoWrenchableClass = tryLoadClass("com.enderio.enderio.foundation.block.entity.Wrenchable");
            powahEnergyBlockClass = tryLoadClass("owmii.powah.lib.block.AbstractEnergyBlock");
            powahEnergizingOrbClass = tryLoadClass("owmii.powah.block.energizing.EnergizingOrbBlock");
            ae2ltDisassemblableClass = tryLoadClass("com.moakiee.ae2lt.block.WrenchDisassemblableBlock");

            adAstraWrenchableClass = tryLoadClass("earth.terrarium.adastra.common.blocks.base.Wrenchable");
            if (adAstraWrenchableClass != null) {
                adAstraOnWrenchMethod = tryGetMethod(adAstraWrenchableClass, "onWrench",
                        Level.class, BlockPos.class, BlockState.class, Direction.class, Player.class, Vec3.class);
            }

            oritechWrenchableClass = tryLoadClass("rearth.oritech.item.tools.Wrench$Wrenchable");
            if (oritechWrenchableClass != null) {
                oritechOnWrenchUseMethod = tryGetMethod(oritechWrenchableClass, "onWrenchUse",
                        BlockState.class, Level.class, BlockPos.class, Player.class, InteractionHand.class);
            }

            reflectionInitialized = true;
        }
    }

    @Nullable
    private static Class<?> tryLoadClass(String name) {
        try {
            return Class.forName(name, false, CosmiliteOmniToolWrenchCompat.class.getClassLoader());
        } catch (Throwable ignored) {
            return null;
        }
    }

    @Nullable
    private static Method tryGetMethod(Class<?> clazz, String name, Class<?>... params) {
        try {
            return clazz.getMethod(name, params);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // ==================== Toggle-Off Guards for External Tag-Based Wrench Hooks ====================

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickBlockGuard(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof CosmiliteOmniToolItem omniTool)) {
            return;
        }

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        Player player = event.getEntity();

        if (CosmiliteOmniToolItem.getData(stack).wrench()) {
            // Wrench enabled: do NOT cancel RightClickBlock here so standard tag-based wrench hooks
            // (e.g. AE2 WrenchHook) run normally before Item#useOn.
            return;
        }

        BlockEntity be = level.getBlockEntity(pos);
        if (!isHandledByExternalRightClickWrenchHook(state, be)) {
            return;
        }

        event.setCanceled(true);
        if (!player.isShiftKeyDown()) {
            // Preserve normal GUI opening / block interaction without triggering external wrench rotation
            InteractionResult blockRes = state.useWithoutItem(level, player, event.getHitVec());
            event.setCancellationResult(blockRes);
        } else {
            // Sneaking with Wrench OFF: prevent dismantling; still allow other active Omni-Tool actions (e.g. Flint & Steel)
            UseOnContext ctx = new UseOnContext(player, event.getHand(), event.getHitVec());
            InteractionResult itemRes = omniTool.useOn(ctx);
            event.setCancellationResult(itemRes);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onUseItemOnBlockGuard(UseItemOnBlockEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof CosmiliteOmniToolItem)) {
            return;
        }
        if (CosmiliteOmniToolItem.getData(stack).wrench()) {
            return;
        }
        ensureReflectionInitialized();
        if (enderIoWrenchableClass != null) {
            BlockEntity be = event.getLevel().getBlockEntity(event.getPos());
            if (be != null && enderIoWrenchableClass.isInstance(be)) {
                // Bypass Ender IO WrenchableBlockHandler so machine opens normally without wrenching
                event.cancelWithResult(ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
            }
        }
    }

    private static boolean isHandledByExternalRightClickWrenchHook(BlockState state, @Nullable BlockEntity be) {
        ensureReflectionInitialized();
        Block block = state.getBlock();

        // AE2 WrenchHook (AEBaseBlockEntity dismantle & IOrientationStrategy rotation)
        if (be instanceof AEBaseBlockEntity) {
            return true;
        }
        try {
            if (IOrientationStrategy.get(state).allowsPlayerRotation()) {
                return true;
            }
        } catch (Throwable ignored) {
        }

        // Powah AbstractEnergyBlock / EnergizingOrbBlock
        if ((powahEnergyBlockClass != null && powahEnergyBlockClass.isInstance(block))
                || (powahEnergizingOrbClass != null && powahEnergizingOrbClass.isInstance(block))) {
            return true;
        }
        // AE2LT WrenchDisassemblableBlock
        if (ae2ltDisassemblableClass != null && ae2ltDisassemblableClass.isInstance(block)) {
            return true;
        }
        return false;
    }

    // ==================== Active Wrench Execution (Priority #6, 0 AE Cost) ====================

    public static InteractionResult tryWrenchBlock(
            UseOnContext context,
            Level level,
            BlockPos pos,
            BlockState state,
            Player player,
            ItemStack stack
    ) {
        ensureReflectionInitialized();
        Block block = state.getBlock();
        boolean sneaking = player.isShiftKeyDown();

        // 1. Sakura Memorial Machines & Drive: sneak-dismantle (lossless) / right-click rotate
        if (block instanceof SakuraMachineBlock || block instanceof SakuraMemorialDriveBlock) {
            if (sneaking) {
                return dismantleLosslessly(level, pos, state, player);
            }
            return tryRotateBlockState(level, pos, state, player);
        }

        // 2. Ad Astra Wrenchable
        if (adAstraWrenchableClass != null && adAstraOnWrenchMethod != null && adAstraWrenchableClass.isInstance(block)) {
            try {
                if (!level.isClientSide) {
                    adAstraOnWrenchMethod.invoke(block, level, pos, state, context.getClickedFace(), player, context.getClickLocation());
                }
                return InteractionResult.sidedSuccess(level.isClientSide);
            } catch (Throwable ignored) {
            }
        }

        // 3. Oritech Wrenchable
        if (oritechWrenchableClass != null && oritechOnWrenchUseMethod != null && oritechWrenchableClass.isInstance(block)) {
            try {
                Object result = oritechOnWrenchUseMethod.invoke(block, state, level, pos, player, context.getHand());
                if (result instanceof InteractionResult ir && ir.consumesAction()) {
                    return ir;
                }
            } catch (Throwable ignored) {
            }
        }

        // 4. Generic fallback rotation on non-sneak right-click (skip logs/pillars to avoid interfering with building)
        if (!sneaking && !state.is(BlockTags.LOGS)) {
            return tryRotateBlockState(level, pos, state, player);
        }

        return InteractionResult.PASS;
    }

    /**
     * Auto-Smelt handler for {@link CosmiliteOmniToolItem}: when Auto-Smelt is enabled and the tool
     * has enough energy for the configured mining cost, replaces any smeltable block drops with their
     * vanilla furnace smelting output while preserving Fortune-multiplied stack counts.
     */
    @SubscribeEvent
    public static void onBlockDrops(BlockDropsEvent event) {
        ItemStack tool = event.getTool();
        if (tool.isEmpty() || !(tool.getItem() instanceof CosmiliteOmniToolItem omniTool)) {
            return;
        }
        CosmiliteOmniToolData data = CosmiliteOmniToolItem.getData(tool);
        if (!data.autoSmelt()) {
            return;
        }
        boolean creative = event.getBreaker() instanceof Player p && p.getAbilities().instabuild;
        if (!creative && !omniTool.hasPowerForStandardAction(tool)) {
            return;
        }

        ServerLevel level = event.getLevel();
        var recipeManager = level.getRecipeManager();
        var registryAccess = level.registryAccess();

        for (ItemEntity dropEntity : event.getDrops()) {
            ItemStack raw = dropEntity.getItem();
            if (raw.isEmpty()) {
                continue;
            }
            var recipeOpt = recipeManager.getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(raw), level);
            if (recipeOpt.isPresent()) {
                ItemStack result = recipeOpt.get().value().getResultItem(registryAccess);
                if (!result.isEmpty()) {
                    ItemStack smelted = result.copy();
                    smelted.setCount(result.getCount() * raw.getCount());
                    dropEntity.setItem(smelted);
                }
            }
        }
    }

    /**
     * Records a powered Cosmilite Omni-Tool block break so container contents dropped during
     * {@code Block.onRemove} / {@code Containers.dropContents} are also captured directly into the player's inventory,
     * and triggers chain mining when chain mode is enabled or Ctrl is held.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreakCapture(BlockEvent.BreakEvent event) {
        if (event.isCanceled()) {
            return;
        }
        if (!(event.getLevel() instanceof ServerLevel serverLevel)
                || !(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty() || !(tool.getItem() instanceof CosmiliteOmniToolItem omniTool)) {
            return;
        }
        boolean creative = player.getAbilities().instabuild;
        if (!creative && omniTool.getAECurrentPower(tool) <= 0.0) {
            return;
        }

        BlockPos originPos = event.getPos().immutable();
        ACTIVE_BREAK_CAPTURES
                .computeIfAbsent(serverLevel.dimension(), k -> new ConcurrentHashMap<>())
                .put(originPos, new ActiveOmniBreakCapture(originPos, player.getUUID(), serverLevel.getGameTime()));

        if (IS_CHAIN_MINING.get()) {
            return;
        }

        CosmiliteOmniToolData data = CosmiliteOmniToolItem.getData(tool);
        boolean ctrlDown = ChainMiningHelper.isCtrlDown(player);
        if (!ctrlDown && !data.chainEnabled()) {
            return;
        }
        if (!creative && !omniTool.hasPowerForStandardAction(tool)) {
            return;
        }

        int maxAffordable = creative
                ? Integer.MAX_VALUE
                : (int) Math.floor((omniTool.getAECurrentPower(tool) + 1e-6) / data.getMiningEnergyCost());
        if (maxAffordable <= 1) {
            return;
        }

        List<BlockPos> targets = ChainMiningHelper.collectOmniToolTargets(
                serverLevel, player, originPos, event.getState(), tool, data, ctrlDown, maxAffordable
        );
        if (targets.size() <= 1) {
            return;
        }

        int extraBroken = 0;
        IS_CHAIN_MINING.set(true);
        try {
            for (BlockPos targetPos : targets) {
                if (targetPos.equals(originPos)) {
                    continue;
                }
                if (!creative && !omniTool.hasPowerForStandardAction(tool)) {
                    break;
                }
                if (!ChainMiningHelper.isLoadedChunkPos(serverLevel, targetPos)) {
                    continue;
                }
                BlockState targetState = serverLevel.getBlockState(targetPos);
                if (targetState.isAir() || targetState.getBlock() instanceof LiquidBlock
                        || (data.chainShape() != com.loliprincessnina.sakuramemorial.item.OmniToolChainShape.SHAPELESS && targetState.hasBlockEntity())
                        || !omniTool.canMineBlockForPlayer(tool, targetState, player)) {
                    continue;
                }
                if (player.gameMode.destroyBlock(targetPos)) {
                    extraBroken++;
                }
            }
        } finally {
            IS_CHAIN_MINING.set(false);
        }

        if (extraBroken > 0) {
            player.displayClientMessage(
                    Component.translatable(
                            "message.sakuramemorial.cosmilite_omni_tool.mined_chain",
                            extraBroken + 1
                    ).withStyle(ChatFormatting.AQUA),
                    true
            );
        }
    }

    /**
     * Intercepts {@link ItemEntity} spawns created by {@code Block.onRemove} / {@code Containers.dropContents}
     * (e.g., chests, furnaces, barrels) during a powered Cosmilite Omni-Tool break and routes them into the player's inventory.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onContainerDropEntityJoin(EntityJoinLevelEvent event) {
        if (event.isCanceled() || !(event.getLevel() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(event.getEntity() instanceof ItemEntity itemEntity) || itemEntity.getOwner() != null) {
            return;
        }
        Map<BlockPos, ActiveOmniBreakCapture> dimCaptures = ACTIVE_BREAK_CAPTURES.get(serverLevel.dimension());
        if (dimCaptures == null || dimCaptures.isEmpty()) {
            return;
        }
        long now = serverLevel.getGameTime();
        ActiveOmniBreakCapture capture = null;
        for (ActiveOmniBreakCapture candidate : dimCaptures.values()) {
            if (candidate.gameTime() == now && itemEntity.distanceToSqr(Vec3.atCenterOf(candidate.pos())) <= 4.0) {
                capture = candidate;
                break;
            }
        }
        if (capture == null) {
            return;
        }
        ServerPlayer player = serverLevel.getServer().getPlayerList().getPlayer(capture.playerId());
        if (player == null || !player.isAlive() || player.level() != serverLevel) {
            return;
        }

        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty()) {
            return;
        }
        ItemStack copy = stack.copy();
        if (player.getInventory().add(copy)) {
            event.setCanceled(true);
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastChanges();
        } else if (copy.getCount() < stack.getCount()) {
            itemEntity.setItem(copy);
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastChanges();
        }
    }

    @SubscribeEvent
    public static void onServerTickPost(ServerTickEvent.Post event) {
        if (!ACTIVE_BREAK_CAPTURES.isEmpty()) {
            ACTIVE_BREAK_CAPTURES.clear();
        }
    }

    /**
     * Direct-to-inventory collection for {@link CosmiliteOmniToolItem}: when the tool has power (&gt; 0 AE),
     * all block drops (after Auto-Smelt and other loot modifiers) are inserted into the player's inventory first;
     * any overflow remains in {@code event.getDrops()} and drops on the ground normally.
     */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onBlockDropsDirectToInventory(BlockDropsEvent event) {
        if (event.isCanceled()) {
            return;
        }
        if (!(event.getBreaker() instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        ItemStack tool = event.getTool();
        if (tool.isEmpty() || !(tool.getItem() instanceof CosmiliteOmniToolItem omniTool)) {
            return;
        }
        Map<BlockPos, ActiveOmniBreakCapture> dimCaptures = ACTIVE_BREAK_CAPTURES.get(event.getLevel().dimension());
        ActiveOmniBreakCapture capture = dimCaptures != null ? dimCaptures.get(event.getPos()) : null;
        boolean capturedThisBreak = capture != null
                && capture.gameTime() == event.getLevel().getGameTime()
                && capture.playerId().equals(player.getUUID());
        if (!capturedThisBreak && omniTool.getAECurrentPower(tool) <= 0.0) {
            return;
        }

        boolean changed = false;
        Iterator<ItemEntity> iter = event.getDrops().iterator();
        while (iter.hasNext()) {
            ItemEntity dropEntity = iter.next();
            ItemStack raw = dropEntity.getItem();
            if (raw.isEmpty()) {
                continue;
            }
            ItemStack copy = raw.copy();
            if (player.getInventory().add(copy)) {
                iter.remove();
                changed = true;
            } else if (copy.getCount() < raw.getCount()) {
                dropEntity.setItem(copy);
                changed = true;
            }
        }
        if (changed) {
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastChanges();
        }
    }

    private static InteractionResult tryRotateBlockState(Level level, BlockPos pos, BlockState state, Player player) {
        BlockState rotated = null;
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            rotated = state.rotate(level, pos, Rotation.CLOCKWISE_90);
        } else if (state.hasProperty(BlockStateProperties.FACING)) {
            Direction current = state.getValue(BlockStateProperties.FACING);
            Direction next = Direction.from3DDataValue((current.get3DDataValue() + 1) % 6);
            rotated = state.setValue(BlockStateProperties.FACING, next);
        }

        if (rotated == null || rotated == state || !rotated.canSurvive(level, pos)) {
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            level.setBlock(pos, rotated, Block.UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.SPYGLASS_USE, SoundSource.BLOCKS, 0.85F, 1.35F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static InteractionResult dismantleLosslessly(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.mayInteract(player, pos)) {
            return InteractionResult.PASS;
        }
        Item dropItem = state.getBlock().asItem();
        if (dropItem == Items.AIR) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemStack dropStack = new ItemStack(dropItem, 1);
            BlockEntity be = level.getBlockEntity(pos);
            if (be != null) {
                be.saveToItem(dropStack, level.registryAccess());
                level.removeBlockEntity(pos);
            }
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            if (!player.getAbilities().instabuild) {
                if (!player.getInventory().add(dropStack)) {
                    player.drop(dropStack, false);
                }
            }
            level.playSound(null, pos, state.getSoundType(level, pos, player).getBreakSound(), SoundSource.BLOCKS, 0.9F, 1.1F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
