package com.sakurarina.sakuramemorial.item;

import appeng.api.config.Actionable;
import appeng.api.features.IGridLinkableHandler;
import appeng.api.ids.AEComponents;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.sakurarina.sakuramemorial.client.ClientScreenOpener;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.network.ApplyMemoryCardPayload;
import com.sakurarina.sakuramemorial.util.ChainMiningHelper;
import com.sakurarina.sakuramemorial.util.WirelessLinkHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Sakura Memorial Card (繁櫻幻憶卡) — Mod-specific advanced configuration card.
 * - Supports linking in an AE2 Wireless Access Point (via {@link #LINKABLE_HANDLER}).
 * - Shift + Right-Click air: opens configuration GUI (6 sync checkboxes + chain toggle + 1..1024 slider/input).
 * - Shift + Right-Click machine: saves machine config (including upgrade slots & module/rod/tool slot) into the card.
 * - Right-Click machine: applies selected config items to that machine (or BFS chain if chain toggle is enabled).
 * - Ctrl + Right-Click machine: forces BFS chain paste across adjacent identical machines in loaded chunks.
 */
public class SakuraMemoryCardItem extends Item {

    public static final IGridLinkableHandler LINKABLE_HANDLER = new IGridLinkableHandler() {
        @Override
        public boolean canLink(ItemStack stack) {
            return !stack.isEmpty() && stack.getItem() instanceof SakuraMemoryCardItem;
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

    /**
     * Abstraction used while applying upgrade/module slots so {@link SakuraMachineBlockEntity}
     * can extract items in Player Inventory -> Linked AE Network order and safely return displaced items.
     */
    public interface MemoryCardItemAccess {
        boolean matches(ItemStack current, ItemStack desired, boolean allowDamageVariance);

        ItemStack acquire(ItemStack desired, boolean allowDamageVariance);

        void refund(ItemStack displaced);

        void recordMissing();
    }

    public SakuraMemoryCardItem() {
        super(SakuraNameStyle.MEMORY_CARD.applyTo(new Properties().stacksTo(1)));
    }

    @Override
    public Component getName(ItemStack stack) {
        return SakuraNameStyle.MEMORY_CARD.apply(super.getName(stack));
    }

    public static SakuraMemoryCardData getData(ItemStack stack) {
        SakuraMemoryCardData data = stack.get(ModDataComponents.MEMORY_CARD_DATA.get());
        return data != null ? data : SakuraMemoryCardData.DEFAULT;
    }

    public static void setData(ItemStack stack, SakuraMemoryCardData data) {
        stack.set(ModDataComponents.MEMORY_CARD_DATA.get(), data);
    }

    @Nullable
    public static GlobalPos getLinkedPosition(ItemStack stack) {
        return stack.get(AEComponents.WIRELESS_LINK_TARGET);
    }

    @Nullable
    public static MEStorage resolveLinkedAeStorage(ServerLevel currentLevel, ItemStack cardStack) {
        IGrid grid = WirelessLinkHelper.syncAndResolveLinkedGrid(currentLevel, cardStack);
        if (grid == null) {
            return null;
        }
        return grid.getStorageService().getInventory();
    }

    public static boolean matchesItemForPaste(ItemStack current, ItemStack desired, boolean allowDamageVariance) {
        if (current.isEmpty() && desired.isEmpty()) {
            return true;
        }
        if (current.isEmpty() || desired.isEmpty()) {
            return false;
        }
        if (ItemStack.isSameItemSameComponents(current, desired)) {
            return true;
        }
        if (allowDamageVariance && desired.isDamageableItem() && current.is(desired.getItem())) {
            ItemStack c0 = current.copyWithCount(1);
            c0.setDamageValue(0);
            ItemStack d0 = desired.copyWithCount(1);
            d0.setDamageValue(0);
            return ItemStack.isSameItemSameComponents(c0, d0);
        }
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (level.isClientSide || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (serverLevel.getGameTime() % 20L != 0L) {
            return;
        }
        WirelessLinkHelper.syncAndResolveLinkedGrid(serverLevel, stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (level.isClientSide) {
                ClientScreenOpener.openMemoryCardScreen(hand, getData(stack));
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof SakuraMachineBlockEntity machine)) {
            return InteractionResult.PASS;
        }

        if (player.isShiftKeyDown()) {
            // Save target machine configuration into card
            if (!level.isClientSide) {
                CompoundTag configTag = machine.exportMemoryCardConfig(level.registryAccess());
                ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(machine.getBlockState().getBlock());
                SakuraMemoryCardData updated = getData(stack).withSavedConfig(blockId.toString(), configTag);
                setData(stack, updated);
                player.displayClientMessage(
                        Component.translatable(
                                "message.sakuramemorial.memory_card.saved",
                                machine.getMachineType().getDisplayName()
                        ).withStyle(ChatFormatting.LIGHT_PURPLE),
                        true
                );
                level.playSound(null, pos,
                        com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.85F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        // Paste (single or chain): client detects Ctrl key and sends C2S ApplyMemoryCardPayload
        if (level.isClientSide) {
            boolean forceChain = ClientScreenOpener.isControlDown();
            PacketDistributor.sendToServer(new ApplyMemoryCardPayload(
                    pos,
                    context.getHand() == InteractionHand.MAIN_HAND,
                    forceChain
            ));
            return InteractionResult.SUCCESS;
        }
        // Consume on server so the machine GUI does not open; ApplyMemoryCardPayload executes the paste.
        return InteractionResult.CONSUME;
    }

    /**
     * Executes single or BFS chain paste on the server.
     * Strictly restricts BFS traversal to already-loaded chunks so no unloaded chunks are ever forced to load.
     */
    public static void applyToMachine(
            ServerLevel level,
            ServerPlayer player,
            BlockPos originPos,
            ItemStack stack,
            boolean forceChain
    ) {
        SakuraMemoryCardData data = getData(stack);
        if (!data.hasConfig()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.memory_card.no_config")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }
        if (!data.hasAnySyncOption()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.memory_card.no_sync_option")
                            .withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }
        if (!isLoadedChunkPos(level, originPos)) {
            return;
        }
        BlockEntity originBe = level.getBlockEntity(originPos);
        if (!(originBe instanceof SakuraMachineBlockEntity originMachine)) {
            return;
        }
        if (!isTargetMachineCompatible(originMachine, data)) {
            player.displayClientMessage(
                    Component.translatable(
                            "message.sakuramemorial.memory_card.machine_mismatch",
                            resolveSourceMachineName(data.sourceMachineId())
                    ).withStyle(ChatFormatting.RED),
                    true
            );
            return;
        }

        List<BlockPos> targets = collectTargetMachines(level, originPos, data, forceChain);
        if (targets.isEmpty()) {
            return;
        }

        CompoundTag configTag = data.configTag();
        var registries = level.registryAccess();
        boolean doChain = forceChain || data.chainEnabled();

        MEStorage linkedAe = (data.syncUpgrades() || data.syncModule())
                ? resolveLinkedAeStorage(level, stack)
                : null;
        ServerItemAccess itemAccess = new ServerItemAccess(player, linkedAe);

        for (BlockPos targetPos : targets) {
            BlockEntity be = level.getBlockEntity(targetPos);
            if (be instanceof SakuraMachineBlockEntity targetMachine) {
                targetMachine.applyMemoryCardConfig(
                        configTag,
                        data.syncIo(),
                        data.syncWhitelist(),
                        data.syncRedstone(),
                        data.syncAutoBalance(),
                        data.syncUpgrades(),
                        data.syncModule(),
                        itemAccess,
                        registries
                );
            }
        }

        if (itemAccess.inventoryChanged) {
            player.getInventory().setChanged();
            player.inventoryMenu.broadcastChanges();
        }

        if (itemAccess.missingCount > 0) {
            if (!doChain) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.memory_card.applied_single_missing", itemAccess.missingCount)
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
            } else {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.memory_card.applied_chain_missing", targets.size(), itemAccess.missingCount)
                                .withStyle(ChatFormatting.YELLOW),
                        true
                );
            }
            level.playSound(null, originPos,
                    com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.85F, 0.96F);
        } else if (!doChain) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.memory_card.applied_single")
                            .withStyle(ChatFormatting.GREEN),
                    true
            );
            level.playSound(null, originPos,
                    com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.8F, 1.04F);
        } else {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.memory_card.applied_chain", targets.size())
                            .withStyle(ChatFormatting.AQUA),
                    true
            );
            level.playSound(null, originPos,
                    com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.9F, 1.10F);
        }
    }

    private static final class ServerItemAccess implements MemoryCardItemAccess {
        private final ServerPlayer player;
        @Nullable
        private final MEStorage aeStorage;
        private final IActionSource aeSource;
        boolean inventoryChanged = false;
        int missingCount = 0;

        ServerItemAccess(ServerPlayer player, @Nullable MEStorage aeStorage) {
            this.player = player;
            this.aeStorage = aeStorage;
            this.aeSource = IActionSource.ofPlayer(player);
        }

        @Override
        public boolean matches(ItemStack current, ItemStack desired, boolean allowDamageVariance) {
            return matchesItemForPaste(current, desired, allowDamageVariance);
        }

        @Override
        public ItemStack acquire(ItemStack desired, boolean allowDamageVariance) {
            if (desired == null || desired.isEmpty()) {
                return ItemStack.EMPTY;
            }
            if (player.isCreative()) {
                return desired.copyWithCount(1);
            }

            Inventory inv = player.getInventory();

            // Pass 1 (Exact component match): Player Inventory -> Linked AE Network
            for (int i = 0; i < inv.items.size(); i++) {
                ItemStack s = inv.items.get(i);
                if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, desired)) {
                    inventoryChanged = true;
                    return s.split(1);
                }
            }
            for (int i = 0; i < inv.offhand.size(); i++) {
                ItemStack s = inv.offhand.get(i);
                if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, desired)) {
                    inventoryChanged = true;
                    return s.split(1);
                }
            }
            if (aeStorage != null) {
                AEItemKey exactKey = AEItemKey.of(desired);
                if (exactKey != null && aeStorage.extract(exactKey, 1L, Actionable.MODULATE, aeSource) >= 1L) {
                    return exactKey.toStack(1);
                }
            }

            // Pass 2 (Durability-only variance fallback for tools/fishing rods): Player Inventory -> Linked AE Network
            if (allowDamageVariance && desired.isDamageableItem()) {
                for (int i = 0; i < inv.items.size(); i++) {
                    ItemStack s = inv.items.get(i);
                    if (!s.isEmpty() && matchesItemForPaste(s, desired, true)) {
                        inventoryChanged = true;
                        return s.split(1);
                    }
                }
                for (int i = 0; i < inv.offhand.size(); i++) {
                    ItemStack s = inv.offhand.get(i);
                    if (!s.isEmpty() && matchesItemForPaste(s, desired, true)) {
                        inventoryChanged = true;
                        return s.split(1);
                    }
                }
                if (aeStorage != null) {
                    AEItemKey matchedKey = null;
                    for (var entry : aeStorage.getAvailableStacks()) {
                        if (entry.getKey() instanceof AEItemKey ik
                                && entry.getLongValue() > 0L
                                && ik.getItem() == desired.getItem()) {
                            if (matchesItemForPaste(ik.toStack(1), desired, true)) {
                                matchedKey = ik;
                                break;
                            }
                        }
                    }
                    if (matchedKey != null && aeStorage.extract(matchedKey, 1L, Actionable.MODULATE, aeSource) >= 1L) {
                        return matchedKey.toStack(1);
                    }
                }
            }

            return ItemStack.EMPTY;
        }

        @Override
        public void refund(ItemStack displaced) {
            if (displaced == null || displaced.isEmpty()) {
                return;
            }
            ItemStack rem = displaced.copy();
            Inventory inv = player.getInventory();

            if (player.isCreative()) {
                // In Creative mode, preserve custom/unique displaced items without flooding duplicate stacks
                boolean alreadyHas = false;
                for (ItemStack s : inv.items) {
                    if (!s.isEmpty() && ItemStack.isSameItemSameComponents(s, rem)) {
                        alreadyHas = true;
                        break;
                    }
                }
                if (!alreadyHas && inv.add(rem)) {
                    inventoryChanged = true;
                }
                return;
            }

            // Survival mode: 1) Player Inventory -> 2) Linked AE Network -> 3) Drop at player's feet (never swallow!)
            int before = rem.getCount();
            inv.add(rem);
            if (rem.getCount() != before) {
                inventoryChanged = true;
            }
            if (!rem.isEmpty() && aeStorage != null) {
                AEItemKey key = AEItemKey.of(rem);
                if (key != null) {
                    long inserted = aeStorage.insert(key, rem.getCount(), Actionable.MODULATE, aeSource);
                    if (inserted > 0L) {
                        rem.shrink((int) Math.min(rem.getCount(), inserted));
                    }
                }
            }
            if (!rem.isEmpty()) {
                Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), rem);
            }
        }

        @Override
        public void recordMissing() {
            this.missingCount++;
        }
    }

    /**
     * Checks whether {@code targetMachine} is eligible to receive pasted configuration under the card's
     * current Paste Mode:
     * <ul>
     * <li><b>Exact Mode (default)</b>: target block ID must match {@code data.sourceMachineId()} exactly.</li>
     * <li><b>Fuzzy Mode</b>: any {@link SakuraMachineBlockEntity} from this mod is eligible.</li>
     * </ul>
     */
    public static boolean isTargetMachineCompatible(SakuraMachineBlockEntity targetMachine, SakuraMemoryCardData data) {
        if (targetMachine == null || data == null || !data.hasConfig()) {
            return false;
        }
        if (data.fuzzyMode()) {
            return true;
        }
        String sourceId = data.sourceMachineId();
        if (sourceId == null || sourceId.isEmpty()) {
            return true;
        }
        ResourceLocation targetBlockId = BuiltInRegistries.BLOCK.getKey(targetMachine.getBlockState().getBlock());
        return sourceId.equals(targetBlockId.toString());
    }

    /**
     * Collects all target machines that will receive configuration from a single or BFS chain paste,
     * shared identically between server execution and client wireframe preview.
     * Strictly restricts traversal to already-loaded chunks and compatible machines according to Paste Mode.
     */
    public static List<BlockPos> collectTargetMachines(
            Level level,
            BlockPos originPos,
            SakuraMemoryCardData data,
            boolean forceChain
    ) {
        if (data == null || !data.hasConfig() || !data.hasAnySyncOption()) {
            return List.of();
        }
        if (!isLoadedChunkPos(level, originPos)) {
            return List.of();
        }
        BlockEntity originBe = level.getBlockEntity(originPos);
        if (!(originBe instanceof SakuraMachineBlockEntity originMachine)
                || !isTargetMachineCompatible(originMachine, data)) {
            return List.of();
        }

        boolean doChain = forceChain || data.chainEnabled();
        BlockPos start = originPos.immutable();
        if (!doChain) {
            return List.of(start);
        }

        boolean fuzzy = data.fuzzyMode();
        SakuraMachineType targetType = originMachine.getMachineType();
        int maxTargets = Mth.clamp(
                data.chainLimit(),
                SakuraMemoryCardData.MIN_CHAIN_LIMIT,
                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit());

        return ChainMiningHelper.collectBfs(level, start, maxTargets, true, pos -> {
            BlockEntity be = level.getBlockEntity(pos);
            return be instanceof SakuraMachineBlockEntity machine
                    && (fuzzy || machine.getMachineType() == targetType);
        });
    }

    /**
     * Checks world bounds and chunk loaded state without ever triggering chunk loading.
     */
    public static boolean isLoadedChunkPos(Level level, BlockPos pos) {
        return ChainMiningHelper.isLoadedChunkPos(level, pos);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        SakuraMemoryCardData data = getData(stack);

        // 1. Stored config / Empty
        if (data.hasConfig()) {
            Component machineName = resolveSourceMachineName(data.sourceMachineId());
            tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.stored", machineName)
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        } else {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.empty")
                    .withStyle(ChatFormatting.GRAY));
        }

        // 2. Paste mode
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.memory_card.paste_mode",
                Component.translatable(data.fuzzyMode()
                                ? "tooltip.sakuramemorial.memory_card.paste_mode.fuzzy"
                                : "tooltip.sakuramemorial.memory_card.paste_mode.exact")
                        .withStyle(data.fuzzyMode() ? ChatFormatting.GOLD : ChatFormatting.AQUA)
        ).withStyle(ChatFormatting.GRAY));

        // 3. Chain paste status
        tooltip.add(Component.translatable(
                "tooltip.sakuramemorial.memory_card.chain_status",
                Component.translatable(data.chainEnabled()
                                ? "tooltip.sakuramemorial.common.on"
                                : "tooltip.sakuramemorial.common.off")
                        .withStyle(data.chainEnabled() ? ChatFormatting.GREEN : ChatFormatting.GRAY),
                data.chainLimit()
        ).withStyle(ChatFormatting.GRAY));

        // 4. Sync options as [Tag] chips (2 rows of 3 chips to keep tooltip compact across all locales)
        MutableComponent syncRow1 = Component.empty();
        syncRow1.append(formatSyncChip("gui.sakuramemorial.memory_card.sync_io", data.syncIo()));
        syncRow1.append(Component.literal(" "));
        syncRow1.append(formatSyncChip("gui.sakuramemorial.memory_card.sync_whitelist", data.syncWhitelist()));
        syncRow1.append(Component.literal(" "));
        syncRow1.append(formatSyncChip("gui.sakuramemorial.memory_card.sync_redstone", data.syncRedstone()));
        tooltip.add(syncRow1);

        MutableComponent syncRow2 = Component.empty();
        syncRow2.append(formatSyncChip("gui.sakuramemorial.memory_card.sync_auto_balance", data.syncAutoBalance()));
        syncRow2.append(Component.literal(" "));
        syncRow2.append(formatSyncChip("gui.sakuramemorial.memory_card.sync_upgrades", data.syncUpgrades()));
        syncRow2.append(Component.literal(" "));
        syncRow2.append(formatSyncChip("gui.sakuramemorial.memory_card.sync_module", data.syncModule()));
        tooltip.add(syncRow2);

        // 5. AE2 Wireless Access Point link status
        GlobalPos linkedPos = getLinkedPosition(stack);
        if (linkedPos != null) {
            BlockPos p = linkedPos.pos();
            String dim = linkedPos.dimension().location().toString();
            tooltip.add(Component.translatable(
                    "tooltip.sakuramemorial.memory_card.wireless_linked",
                    p.getX(), p.getY(), p.getZ(), dim
            ).withStyle(WirelessLinkHelper.isNetworkOnline(stack) ? ChatFormatting.GREEN : ChatFormatting.RED));
        } else {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.wireless_unlinked")
                    .withStyle(ChatFormatting.GRAY));
        }

        // 6. Usage hints
        tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.hint_gui")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.sakuramemorial.memory_card.hint_use")
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    private static Component formatSyncChip(String key, boolean enabled) {
        return Component.literal("[")
                .append(Component.translatable(key))
                .append("]")
                .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY);
    }

    public static Component resolveSourceMachineName(String sourceMachineId) {
        if (sourceMachineId != null && !sourceMachineId.isEmpty()) {
            ResourceLocation id = ResourceLocation.tryParse(sourceMachineId);
            if (id != null && BuiltInRegistries.BLOCK.containsKey(id)) {
                Block block = BuiltInRegistries.BLOCK.get(id);
                return block.getName();
            }
        }
        return Component.translatable("gui.sakuramemorial.jade.none");
    }
}
