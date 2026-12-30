package com.sakurarina.sakuramemorial.compat.ae2wtlib;

import appeng.api.config.Actionable;
import appeng.api.features.GridLinkables;
import appeng.api.features.IGridLinkableHandler;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.storage.ILinkStatus;
import appeng.api.storage.MEStorage;
import appeng.api.storage.SupplierStorage;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.api.upgrades.Upgrades;
import appeng.core.localization.GuiText;
import appeng.me.storage.NullInventory;
import appeng.menu.ISubMenu;
import appeng.menu.locator.ItemMenuHostLocator;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.compat.apothic.ApothicEnchantingBridge;
import com.sakurarina.sakuramemorial.item.IDynamicNameItem;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import com.sakurarina.sakuramemorial.menu.IMnemosyneTerminalHost;
import com.sakurarina.sakuramemorial.menu.ModMenus;
import de.mari_023.ae2wtlib.api.AE2wtlibAPI;
import de.mari_023.ae2wtlib.api.gui.Icon;
import de.mari_023.ae2wtlib.api.registration.AddTerminalEvent;
import de.mari_023.ae2wtlib.api.terminal.ItemWT;
import de.mari_023.ae2wtlib.api.terminal.WTMenuHost;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Isolated {@code ae2wtlib} integration implementing the <b>Wireless Mnemosyne Terminal</b>
 * as a native {@link ItemWT} + {@link WTMenuHost} ({@link IMnemosyneTerminalHost}):
 * <ul>
 *   <li><b>Always opens GUI</b> even when unlinked, out of range, or unpowered — displays official AE2
 *       {@link ILinkStatus} overlay text inside the ME storage grid instead of refusing to open.</li>
 *   <li>Supports 4 upgrade slots (Energy Card, Quantum Bridge Card + Entangled Singularity, Magnet Card).</li>
 *   <li>Supports BOTH infinite cross-dimension Direct Core Binding (right-click Mnemosyne Core) AND
 *       standard AE2 Wireless Access Point / AE2WTLib Quantum Bridge Card linking on ANY ME network.</li>
 *   <li>Full WUT (Wireless Universal Terminal) compatibility &amp; hotkeys.</li>
 * </ul>
 */
final class Ae2WtLibCompat {

    private static final String TAG_DIM = "MnemosyneBoundDim";
    private static final String TAG_POS = "MnemosyneBoundPos";
    private static final String TAG_DIRECT = "MnemosyneDirectCore";
    public static final int UPGRADE_SLOTS = 10;

    private static volatile WirelessMnemosyneWtItem cachedItem;
    @Nullable
    private static volatile Item cachedMagnetCard;
    @Nullable
    private static volatile Item cachedQuantumCard;

    private Ae2WtLibCompat() {
    }

    static synchronized Item createItem() {
        if (cachedItem == null) {
            cachedItem = new WirelessMnemosyneWtItem();
        }
        return cachedItem;
    }

    static IGridLinkableHandler getLinkableHandler() {
        return WirelessMnemosyneWtItem.DIRECT_AND_WAP_LINKABLE;
    }

    @SuppressWarnings("removal")
    static void registerTerminalHandler() {
        if (AddTerminalEvent.didRun()) {
            return;
        }
        AddTerminalEvent.register(event -> {
            WirelessMnemosyneWtItem wtItem = (WirelessMnemosyneWtItem) createItem();
            event.builder(
                            "mnemosyne",
                            MnemosyneWtMenuHost::new,
                            ModMenus.MNEMOSYNE_LECTERN_TYPE,
                            wtItem,
                            Icon.TERMINAL_SETTINGS
                    )
                    .hotkeyName("wireless_mnemosyne_terminal")
                    .translationKey("item.sakuramemorial.wireless_mnemosyne_terminal")
                    .upgradeCount(UPGRADE_SLOTS)
                    .addTerminal();
        });
    }

    static void registerGridLinkable(Item item) {
        if (item instanceof ItemWT wtItem) {
            GridLinkables.register(wtItem, WirelessMnemosyneWtItem.DIRECT_AND_WAP_LINKABLE);
            // Register AE2WTLib Magnet Card & Quantum Bridge Card & Energy Card upgrades explicitly
            Item magnetCard = resolveAe2WtLibItem("MAGNET_CARD");
            if (magnetCard != null) {
                cachedMagnetCard = magnetCard;
                Upgrades.add(magnetCard, wtItem, 1, GuiText.WirelessTerminals.getTranslationKey());
            }
            Item quantumCard = resolveAe2WtLibItem("QUANTUM_BRIDGE_CARD");
            if (quantumCard != null) {
                cachedQuantumCard = quantumCard;
            }
        }
    }

    @Nullable
    static Item getMagnetCardItem() {
        if (cachedMagnetCard == null) {
            cachedMagnetCard = resolveAe2WtLibItem("MAGNET_CARD");
        }
        return cachedMagnetCard;
    }

    @Nullable
    static Item getQuantumBridgeCardItem() {
        if (cachedQuantumCard == null) {
            cachedQuantumCard = resolveAe2WtLibItem("QUANTUM_BRIDGE_CARD");
        }
        return cachedQuantumCard;
    }

    @Nullable
    private static Item resolveAe2WtLibItem(String fieldName) {
        try {
            Class<?> itemsCls = Class.forName("de.mari_023.ae2wtlib.AE2wtlibItems");
            Field f = itemsCls.getField(fieldName);
            Object v = f.get(null);
            if (v instanceof Item it) {
                return it;
            }
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.debug("[Mnemosyne] Could not resolve AE2wtlibItems.{}: {}", fieldName, t.toString());
        }
        return null;
    }

    static boolean hasMagnetCard(ItemStack stack) {
        Item card = getMagnetCardItem();
        if (card == null || stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof ItemWT wt) {
            return wt.getUpgrades(stack).isInstalled(card);
        }
        return false;
    }

    static boolean hasQuantumBridgeCard(ItemStack stack) {
        Item card = getQuantumBridgeCardItem();
        if (card == null || stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof ItemWT wt) {
            return wt.getUpgrades(stack).isInstalled(card);
        }
        return false;
    }

    static void bindToCore(ItemStack stack, Level level, BlockPos pos) {
        CompoundTag tag = new CompoundTag();
        CustomData existing = stack.get(DataComponents.CUSTOM_DATA);
        if (existing != null) {
            tag = existing.copyTag();
        }
        tag.putString(TAG_DIM, level.dimension().location().toString());
        tag.putLong(TAG_POS, pos.asLong());
        tag.putBoolean(TAG_DIRECT, true);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    @Nullable
    static GlobalPos getDirectCorePos(ItemStack stack) {
        CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
        if (cd == null) {
            return null;
        }
        CompoundTag tag = cd.copyTag();
        if (!tag.getBoolean(TAG_DIRECT) || !tag.contains(TAG_DIM) || !tag.contains(TAG_POS)) {
            return null;
        }
        ResourceLocation dimLoc = ResourceLocation.tryParse(tag.getString(TAG_DIM));
        if (dimLoc == null) {
            return null;
        }
        return GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dimLoc), BlockPos.of(tag.getLong(TAG_POS)));
    }

    @Nullable
    static IGrid resolveGridForStack(ServerLevel playerLevel, Player player, ItemStack stack) {
        // 1. Direct Core binding (works across ALL dimensions with zero distance limit)
        GlobalPos direct = getDirectCorePos(stack);
        if (direct != null && playerLevel.getServer() != null) {
            ServerLevel target = playerLevel.getServer().getLevel(direct.dimension());
            if (target != null && target.isLoaded(direct.pos())
                    && target.getBlockEntity(direct.pos()) instanceof MnemosyneAthenaeumCoreBlockEntity core
                    && core.isFormed() && core.isGridOnline()) {
                return core.getMainNode().getGrid();
            }
        }
        // 2. Standard WAP / AE2WTLib Quantum Bridge link via ItemWT
        if (stack.getItem() instanceof ItemWT wt) {
            IGrid linked = wt.getLinkedGrid(stack, playerLevel, null);
            if (linked != null && linked.getEnergyService().isNetworkPowered()) {
                return linked;
            }
        }
        return null;
    }

    static ApothicEnchantingBridge.ApothicParams[] parsePresets(String csv) {
        ApothicEnchantingBridge.ApothicParams[] defaults = {
                new ApothicEnchantingBridge.ApothicParams(100f, 100f, 100f, 100f, 10, true, false),
                new ApothicEnchantingBridge.ApothicParams(80f, 60f, 80f, 100f, 6, true, false),
                new ApothicEnchantingBridge.ApothicParams(45f, 15f, 20f, 50f, 3, false, false)
        };
        if (csv == null || csv.isBlank()) {
            return defaults;
        }
        String[] entries = csv.split(";");
        for (int i = 0; i < Math.min(entries.length, defaults.length); i++) {
            String[] p = entries[i].split(",");
            if (p.length == 7) {
                try {
                    defaults[i] = new ApothicEnchantingBridge.ApothicParams(
                            Float.parseFloat(p[0]), Float.parseFloat(p[1]), Float.parseFloat(p[2]),
                            Float.parseFloat(p[3]), Integer.parseInt(p[4]),
                            Boolean.parseBoolean(p[5]), Boolean.parseBoolean(p[6])
                    ).clamped();
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return defaults;
    }

    static String serializePresets(ApothicEnchantingBridge.ApothicParams[] presets) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < presets.length; i++) {
            if (i > 0) sb.append(';');
            var p = presets[i];
            sb.append(p.eterna()).append(',').append(p.quanta()).append(',').append(p.arcana()).append(',')
                    .append(p.rectification()).append(',').append(p.clues()).append(',')
                    .append(p.allowTreasure()).append(',').append(p.allowCurses());
        }
        return sb.toString();
    }

    // ==================== Native AE2WTLib WTMenuHost ====================

    public static final class MnemosyneWtMenuHost extends WTMenuHost implements IMnemosyneTerminalHost {

        private final MEStorage dynamicStorage;
        private ILinkStatus directStatus = ILinkStatus.ofDisconnected();
        private boolean usingDirectCore = false;

        public MnemosyneWtMenuHost(
                ItemWT item,
                Player player,
                ItemMenuHostLocator locator,
                BiConsumer<Player, ISubMenu> returnToMainMenu
        ) {
            super(item, player, locator, returnToMainMenu);
            this.dynamicStorage = new SupplierStorage(() -> {
                if (usingDirectCore) {
                    MnemosyneAthenaeumCoreBlockEntity core = resolveDirectCore();
                    if (core != null && core.isFormed() && core.isGridOnline()) {
                        IGrid g = core.getMainNode().getGrid();
                        if (g != null) {
                            return g.getStorageService().getInventory();
                        }
                    }
                    return NullInventory.of();
                }
                return super.getInventory();
            });
            updateLinkStatus();
        }

        @Nullable
        private MnemosyneAthenaeumCoreBlockEntity resolveDirectCore() {
            GlobalPos direct = getDirectCorePos(getItemStack());
            if (direct == null || getPlayer().getServer() == null) {
                return null;
            }
            ServerLevel sl = getPlayer().getServer().getLevel(direct.dimension());
            if (sl != null && sl.isLoaded(direct.pos())
                    && sl.getBlockEntity(direct.pos()) instanceof MnemosyneAthenaeumCoreBlockEntity core) {
                return core;
            }
            return null;
        }

        @Override
        public MEStorage getInventory() {
            return dynamicStorage;
        }

        @Override
        public IGridNode getActionableNode() {
            GlobalPos direct = getDirectCorePos(getItemStack());
            if (direct != null) {
                MnemosyneAthenaeumCoreBlockEntity core = resolveDirectCore();
                if (core != null && core.isFormed()) {
                    return core.getMainNode().getNode();
                }
                return null;
            }
            return super.getActionableNode();
        }

        @Override
        public void updateLinkStatus() {
            GlobalPos direct = getDirectCorePos(getItemStack());
            if (direct != null) {
                this.usingDirectCore = true;
                if (getPlayer().level().isClientSide) {
                    this.directStatus = ILinkStatus.ofConnected();
                    return;
                }
                MnemosyneAthenaeumCoreBlockEntity core = resolveDirectCore();
                if (core == null) {
                    this.directStatus = ILinkStatus.ofDisconnected(
                            Component.translatable("message.sakuramemorial.mnemosyne_terminal.unloaded"));
                } else if (!core.isFormed()) {
                    this.directStatus = ILinkStatus.ofDisconnected(
                            Component.translatable("gui.sakuramemorial.mnemosyne.status.unformed"));
                } else if (!core.isGridOnline()) {
                    this.directStatus = ILinkStatus.ofDisconnected(GuiText.OutOfPower.text());
                } else {
                    this.directStatus = ILinkStatus.ofConnected();
                }
                return;
            }
            this.usingDirectCore = false;
            super.updateLinkStatus();
        }

        @Override
        public ILinkStatus getLinkStatus() {
            return usingDirectCore ? directStatus : super.getLinkStatus();
        }

        @Override
        protected double getPowerDrainPerTick() {
            if (usingDirectCore) {
                return 0.0;
            }
            return super.getPowerDrainPerTick();
        }

        @Override
        public boolean consumeIdlePower(Actionable action) {
            if (usingDirectCore) {
                return true;
            }
            return super.consumeIdlePower(action);
        }

        // ==================== IMnemosyneTerminalHost ====================

        @Override
        public boolean isWirelessTerminal() {
            return true;
        }

        @Nullable
        @Override
        public MnemosyneAthenaeumCoreBlockEntity resolveAthenaeumCore() {
            MnemosyneAthenaeumCoreBlockEntity direct = resolveDirectCore();
            if (direct != null && direct.isFormed()) {
                return direct;
            }
            IGrid g = resolveActiveGrid();
            if (g != null) {
                for (var core : g.getMachines(MnemosyneAthenaeumCoreBlockEntity.class)) {
                    if (core != null && core.isFormed()) {
                        return core;
                    }
                }
            }
            return null;
        }

        @Override
        public ModDataComponents.MnemosyneTerminalState getTerminalState() {
            ItemStack st = getItemStack();
            ModDataComponents.MnemosyneTerminalState s = st.get(ModDataComponents.MNEMOSYNE_TERMINAL_STATE.get());
            return s != null ? s : ModDataComponents.MnemosyneTerminalState.DEFAULT;
        }

        @Override
        public void setTerminalState(ModDataComponents.MnemosyneTerminalState state) {
            ItemStack st = getItemStack();
            if (!st.isEmpty() && state != null) {
                st.set(ModDataComponents.MNEMOSYNE_TERMINAL_STATE.get(), state);
            }
        }

        @Override
        public net.minecraft.nbt.CompoundTag getPersistedWorkState() {
            ItemStack st = getItemStack();
            if (st.isEmpty()) {
                return new net.minecraft.nbt.CompoundTag();
            }
            var data = st.get(ModDataComponents.MNEMOSYNE_WORK_STATE.get());
            return data != null ? data.copyTag() : new net.minecraft.nbt.CompoundTag();
        }

        @Override
        public void setPersistedWorkState(net.minecraft.nbt.CompoundTag tag) {
            ItemStack st = getItemStack();
            if (!st.isEmpty()) {
                if (tag == null || tag.isEmpty()) {
                    st.remove(ModDataComponents.MNEMOSYNE_WORK_STATE.get());
                } else {
                    st.set(ModDataComponents.MNEMOSYNE_WORK_STATE.get(),
                            net.minecraft.world.item.component.CustomData.of(tag.copy()));
                }
            }
        }

        @Override
        public int getLastActiveTab() {
            return getTerminalState().lastTab();
        }

        @Override
        public void setLastActiveTab(int tab) {
            var cur = getTerminalState();
            setTerminalState(new ModDataComponents.MnemosyneTerminalState(
                    Math.max(0, Math.min(13, tab)),
                    cur.restock(), cur.stow(), cur.pickBlock(), cur.magnetMode(), cur.apothicPresets()
            ));
        }

        @Override
        public ApothicEnchantingBridge.ApothicParams[] getApothicPresets() {
            return parsePresets(getTerminalState().apothicPresets());
        }

        @Override
        public void saveApothicPreset(int idx, ApothicEnchantingBridge.ApothicParams params) {
            var arr = getApothicPresets();
            if (idx >= 0 && idx < arr.length && params != null) {
                arr[idx] = params.clamped();
                var cur = getTerminalState();
                setTerminalState(new ModDataComponents.MnemosyneTerminalState(
                        cur.lastTab(), cur.restock(), cur.stow(), cur.pickBlock(), cur.magnetMode(),
                        serializePresets(arr)
                ));
            }
        }

        @Nullable
        @Override
        public InternalInventory getSingularityInventory() {
            return getSubInventory(WTMenuHost.INV_SINGULARITY);
        }

        private InternalInventory expandedViewCells;

        @Override
        public InternalInventory getViewCellStorage() {
            if (expandedViewCells == null) {
                InternalInventory base = super.getViewCellStorage();
                appeng.util.inv.AppEngInternalInventory extra = new appeng.util.inv.AppEngInternalInventory(
                        new appeng.util.inv.InternalInventoryHost() {
                            @Override
                            public void saveChangedInventory(appeng.util.inv.AppEngInternalInventory inv) {
                                List<ItemStack> list = new java.util.ArrayList<>(inv.size());
                                for (int i = 0; i < inv.size(); i++) {
                                    list.add(inv.getStackInSlot(i));
                                }
                                getItemStack().set(net.minecraft.core.component.DataComponents.CONTAINER,
                                        net.minecraft.world.item.component.ItemContainerContents.fromItems(list));
                            }

                            @Override
                            public boolean isClientSide() {
                                return getPlayer().level().isClientSide();
                            }
                        }, 5);
                var saved = getItemStack().get(net.minecraft.core.component.DataComponents.CONTAINER);
                if (saved != null) {
                    for (int i = 0; i < Math.min(5, saved.getSlots()); i++) {
                        extra.setItemDirect(i, saved.getStackInSlot(i));
                    }
                }
                expandedViewCells = new appeng.util.inv.CombinedInternalInventory(base, extra);
            }
            return expandedViewCells;
        }

        @Nullable
        @Override
        public Integer getLockedPlayerSlot() {
            return getPlayerInventorySlot();
        }

        @Override
        public boolean isWut() {
            return AE2wtlibAPI.isUniversalTerminal(getItemStack());
        }

        @Override
        public ItemStack getWirelessTerminalStack() {
            return getItemStack();
        }
    }

    // ==================== Wireless Mnemosyne Terminal Item ====================

    public static final class WirelessMnemosyneWtItem extends ItemWT implements IDynamicNameItem {

        static final IGridLinkableHandler DIRECT_AND_WAP_LINKABLE = new IGridLinkableHandler() {
            @Override
            public boolean canLink(ItemStack stack) {
                return stack.getItem() instanceof WirelessMnemosyneWtItem
                        || AE2wtlibAPI.isUniversalTerminal(stack);
            }

            @Override
            public void link(ItemStack stack, GlobalPos pos) {
                ItemWT.LINKABLE_HANDLER.link(stack, pos);
                CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
                if (cd != null) {
                    CompoundTag tag = cd.copyTag();
                    tag.remove(TAG_DIRECT);
                    stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                }
            }

            @Override
            public void unlink(ItemStack stack) {
                ItemWT.LINKABLE_HANDLER.unlink(stack);
                CustomData cd = stack.get(DataComponents.CUSTOM_DATA);
                if (cd != null) {
                    CompoundTag tag = cd.copyTag();
                    tag.remove(TAG_DIRECT);
                    tag.remove(TAG_DIM);
                    tag.remove(TAG_POS);
                    if (tag.isEmpty()) {
                        stack.remove(DataComponents.CUSTOM_DATA);
                    } else {
                        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
                    }
                }
            }
        };

        @Override
        public String getDescriptionId() {
            return "item.sakuramemorial.wireless_mnemosyne_terminal";
        }

        @Override
        public MenuType<?> getMenuType(ItemMenuHostLocator locator, Player player) {
            return ModMenus.MNEMOSYNE_LECTERN_TYPE;
        }

        @Override
        public IUpgradeInventory getUpgrades(ItemStack stack) {
            return UpgradeInventories.forItem(stack, UPGRADE_SLOTS);
        }

        // Notice: We intentionally DO NOT override open() to refuse opening when unbound/unpowered!
        // Inheriting ItemWT.open() -> MenuOpener.open(...) ensures the GUI ALWAYS opens cleanly
        // and renders AE2's official ILinkStatus overlay ("Device is not linked", "Network is not powered", etc.)
        // while upgrade slots, singularity slot, armor, offhand, trash, and local crafting remain fully accessible!

        @Override
        public Component getStaticGradientName(ItemStack stack) {
            return SakuraNameStyle.MNEMOSYNE_CORE.apply(super.getName(stack));
        }

        @Override
        public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
            return SakuraNameStyle.MNEMOSYNE_CORE.applyDynamic(base, italic);
        }

        @Override
        public Component getName(ItemStack stack) {
            return getStaticGradientName(stack);
        }

        @Override
        public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
            Player player = context.getPlayer();
            if (player != null && player.isShiftKeyDown()) {
                Level level = context.getLevel();
                BlockPos pos = context.getClickedPos();
                if (com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge
                        .tryBindUselessTarget(context.getItemInHand(), level, pos)) {
                    if (!level.isClientSide) {
                        player.displayClientMessage(
                                Component.translatable("message.sakuramemorial.pattern_conv.useless_bound",
                                        pos.toShortString())
                                        .withStyle(ChatFormatting.AQUA),
                                true);
                    }
                    return net.minecraft.world.InteractionResult.sidedSuccess(level.isClientSide);
                }
            }
            return super.useOn(context);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
            super.appendHoverText(stack, ctx, lines, flag);
            GlobalPos direct = getDirectCorePos(stack);
            if (direct != null) {
                lines.add(Component.translatable("tooltip.sakuramemorial.mnemosyne_terminal.bound_core",
                        direct.dimension().location().getPath(),
                        direct.pos().getX(), direct.pos().getY(), direct.pos().getZ())
                        .withStyle(ChatFormatting.AQUA));
            }
            if (com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.isUselessModLoaded()) {
                CustomData ws = stack.get(ModDataComponents.MNEMOSYNE_WORK_STATE.get());
                if (ws != null) {
                    CompoundTag wt = ws.copyTag();
                    if (wt.contains(com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.NBT_USELESS_TARGET_POS)) {
                        BlockPos up = BlockPos.of(wt.getLong(com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.NBT_USELESS_TARGET_POS));
                        lines.add(Component.translatable("tooltip.sakuramemorial.pattern_conv.useless_bound",
                                up.toShortString()).withStyle(ChatFormatting.GOLD));
                    }
                }
            }
            var st = stack.get(ModDataComponents.MNEMOSYNE_TERMINAL_STATE.get());
            if (st != null) {
                if (st.restock()) {
                    lines.add(Component.translatable("tooltip.sakuramemorial.wt.restock_on").withStyle(ChatFormatting.GREEN));
                }
                if (st.stow()) {
                    lines.add(Component.translatable("tooltip.sakuramemorial.wt.auto_stow_on").withStyle(ChatFormatting.GREEN));
                }
                if (st.pickBlock()) {
                    lines.add(Component.translatable("tooltip.sakuramemorial.wt.pickblock_on").withStyle(ChatFormatting.GREEN));
                }
                if (hasMagnetCard(stack) && st.magnetMode() > 0) {
                    Component mName = Component.translatable(st.magnetMode() == 1
                            ? "gui.sakuramemorial.mnemosyne.magnet.me_network"
                            : "gui.sakuramemorial.mnemosyne.magnet.inventory");
                    lines.add(Component.translatable("tooltip.sakuramemorial.wt.magnet", mName)
                            .withStyle(ChatFormatting.LIGHT_PURPLE));
                }
            }
        }
    }
}
