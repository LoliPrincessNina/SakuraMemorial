package com.sakurarina.sakuramemorial.client.screen;

import appeng.api.client.AEKeyRendering;
import appeng.api.config.FuzzyMode;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AmountFormat;
import appeng.api.stacks.GenericStack;
import appeng.client.Point;
import appeng.client.gui.Icon;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.client.gui.me.common.RepoSlot;
import appeng.client.gui.style.ScreenStyle;
import appeng.client.gui.style.TerminalStyle;
import appeng.client.gui.widgets.AETextField;
import appeng.client.gui.widgets.IconButton;
import appeng.client.gui.widgets.Scrollbar;
import appeng.core.definitions.AEItems;
import appeng.crafting.pattern.EncodedPatternItem;
import appeng.menu.SlotSemantics;
import appeng.menu.slot.AppEngSlot;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.compat.advancedae.AdvancedAeBridge;
import com.sakurarina.sakuramemorial.compat.guideme.GuideMeBridge;
import com.sakurarina.sakuramemorial.compat.merequester.MeRequesterBridge;
import com.sakurarina.sakuramemorial.menu.MnemosyneLecternMenu;
import com.sakurarina.sakuramemorial.menu.MnemosyneSlotSemantics;
import com.sakurarina.sakuramemorial.menu.MnemosyneUnitConfigMenu;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneKeyHelper;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import com.sakurarina.sakuramemorial.network.MnemosynePayloads;
import com.sakurarina.sakuramemorial.util.SakuraNumberParser;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Wide AE2-native 14-tab Omniterminal screen extending {@link MEStorageScreen}
 * directly.
 * <ul>
 * <li>Dynamic selectable width: <b>9 / 12 (default) / 15 / 18 columns</b> with
 * synchronized {@code repo.setRowSize(cols)}
 * and AE2-style pinned crafting-output row highlight.</li>
 * <li>Character preview + 4 Armor + Offhand + Trash docked cleanly ABOVE the
 * player inventory (left of work panel),
 * and hidden completely on Pattern Access so the provider list spans full
 * width.</li>
 * <li>Graphical AE2 &amp; item icons across all mode tabs, work buttons, and
 * empty-slot watermarks.</li>
 * <li>Pattern Encoding displays live ME Blank Pattern stock &amp; auto-pulls
 * directly from ME storage.</li>
 * <li>Pattern Access displays each encoded pattern's crafted output (hold Shift
 * to inspect raw pattern).</li>
 * <li>Dedicated Tab 13 hosts Upgrade Cards (10+ slots with scroll), Quantum
 * Singularity, View Cells, and Wireless Toggles.</li>
 * </ul>
 */
public class MnemosyneLecternScreen extends MEStorageScreen<MnemosyneLecternMenu> {

    private static final MultiblockGuiDraw.Theme THEME = MultiblockGuiDraw.Theme.MNEMOSYNE;
    private static final int HEADER_H = 37;
    private static final int BOTTOM_H = 186;
    private static final int RIBBON_Y = 19;
    private static final int RIBBON_H = 16;
    private static final int CHAR_CARD_W = 64;

    private static final String[] TAB_NAME_KEYS = {
            "gui.sakuramemorial.mnemosyne.tab.craft",
            "gui.sakuramemorial.mnemosyne.tab.pattern_enc",
            "gui.sakuramemorial.mnemosyne.tab.pattern_access",
            "gui.sakuramemorial.mnemosyne.tab.cell_wb",
            "gui.sakuramemorial.mnemosyne.tab.request",
            "gui.sakuramemorial.mnemosyne.tab.quantum",
            "gui.sakuramemorial.mnemosyne.tab.stonecutter",
            "gui.sakuramemorial.mnemosyne.tab.smithing",
            "gui.sakuramemorial.mnemosyne.tab.anvil",
            "gui.sakuramemorial.mnemosyne.tab.grindstone",
            "gui.sakuramemorial.mnemosyne.tab.loom",
            "gui.sakuramemorial.mnemosyne.tab.cartography",
            "gui.sakuramemorial.mnemosyne.tab.enchant",
            "gui.sakuramemorial.mnemosyne.tab.settings",
            "gui.sakuramemorial.mnemosyne.tab.pantheon_mgr"
    };

    private static final String[] PAT_MODE_TIP_KEYS = {
            "gui.sakuramemorial.mnemosyne.pattern_mode.crafting",
            "gui.sakuramemorial.mnemosyne.pattern_mode.processing",
            "gui.sakuramemorial.mnemosyne.pattern_mode.stonecutting",
            "gui.sakuramemorial.mnemosyne.pattern_mode.smithing"
    };
    private static final String[] SHOW_MODE_TIP_KEYS = {
            "gui.sakuramemorial.mnemosyne.show_mode.visible",
            "gui.sakuramemorial.mnemosyne.show_mode.not_full",
            "gui.sakuramemorial.mnemosyne.show_mode.all"
    };

    private static final int[] TAB_DISPLAY_ORDER = {
            MnemosyneLecternMenu.TAB_CRAFTING,
            MnemosyneLecternMenu.TAB_PATTERN_ENC,
            MnemosyneLecternMenu.TAB_PATTERN_ACCESS,
            MnemosyneLecternMenu.TAB_PANTHEON_MGR,
            MnemosyneLecternMenu.TAB_CELL_WORKBENCH,
            MnemosyneLecternMenu.TAB_REQUEST_MGR,
            MnemosyneLecternMenu.TAB_QUANTUM_MGR,
            MnemosyneLecternMenu.TAB_STONECUTTER,
            MnemosyneLecternMenu.TAB_SMITHING,
            MnemosyneLecternMenu.TAB_ANVIL,
            MnemosyneLecternMenu.TAB_GRINDSTONE,
            MnemosyneLecternMenu.TAB_LOOM,
            MnemosyneLecternMenu.TAB_CARTOGRAPHY,
            MnemosyneLecternMenu.TAB_ENCHANTING,
            MnemosyneLecternMenu.TAB_SETTINGS
    };

    private static boolean isFullListTab(int tab) {
        return tab == MnemosyneLecternMenu.TAB_PATTERN_ACCESS
                || tab == MnemosyneLecternMenu.TAB_PANTHEON_MGR;
    }
    private static final String[] MAGNET_LABEL_KEYS = {
            "gui.sakuramemorial.mnemosyne.magnet.off",
            "gui.sakuramemorial.mnemosyne.magnet.inventory",
            "gui.sakuramemorial.mnemosyne.magnet.me_network"
    };
    private static final String[] REQ_STATUS_LABEL_KEYS = {
            "gui.sakuramemorial.mnemosyne.req_status.idle",
            "gui.sakuramemorial.mnemosyne.req_status.craft",
            "gui.sakuramemorial.mnemosyne.req_status.miss",
            "gui.sakuramemorial.mnemosyne.req_status.link",
            "gui.sakuramemorial.mnemosyne.req_status.err"
    };
    private static final int[] REQ_STATUS_COLORS = { 0xFF7FA2CC, 0xFF4CD97B, 0xFFE86A6A, 0xFFE8B75B, 0xFFD9534F };

    private static final ResourceLocation[] ARMOR_EMPTY_SPRITES = {
            InventoryMenu.EMPTY_ARMOR_SLOT_HELMET,
            InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
            InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
            InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS
    };

    private static final ItemStack[] PAT_MODE_ICONS = {
            new ItemStack(Items.CRAFTING_TABLE),
            new ItemStack(Items.FURNACE),
            new ItemStack(Items.STONECUTTER),
            new ItemStack(Items.SMITHING_TABLE)
    };

    private static final ItemStack COMPASS_ICON = new ItemStack(Items.COMPASS);
    private static final ItemStack CHEST_ICON = new ItemStack(Items.CHEST);
    private static final ItemStack RESTOCK_ICON = new ItemStack(Items.DISPENSER);
    private static final ItemStack STOW_ICON = new ItemStack(Items.ENDER_CHEST);
    private static final ItemStack PICK_ICON = new ItemStack(Items.DIAMOND_PICKAXE);

    @Nullable
    private static ItemStack[] cachedTabIcons;
    @Nullable
    private static ItemStack cachedMagnetIcon;

    // Cached references to AE2 child widgets
    @Nullable
    private AETextField aeSearchField;
    @Nullable
    private Scrollbar aeScrollbar;

    // Auxiliary tab inputs
    @Nullable
    private EditBox anvilNameBox;
    @Nullable
    private EditBox enchSearchBox;
    @Nullable
    private EditBox mgrValABox;
    @Nullable
    private EditBox mgrValBBox;

    // Active dynamic geometry
    private MnemosyneTerminalWidth activeWidth = MnemosyneTerminalWidth.W12;
    private int lastPositionedTab = -1;
    private int lastPositionedCols = -1;

    // Scroll & selection state per tab
    private int patInScroll = 0;
    private int patOutScroll = 0;
    private int patAccessScroll = 0;
    /** Filter mode for Tab 14 (Pantheon Units): 0 = All (default), 1 = Module Units only, 2 = Catalyst Units only. */
    private int pantheonFilterMode = 0;
    private static final String[] PANTHEON_FILTER_KEYS = {
            "gui.sakuramemorial.mnemosyne.pantheon_filter.all",
            "gui.sakuramemorial.mnemosyne.pantheon_filter.module",
            "gui.sakuramemorial.mnemosyne.pantheon_filter.catalyst"
    };
    private int cellWbScroll = 0;
    private int reqMgrScroll = 0;
    private int qcMgrScroll = 0;
    private int stonecutScroll = 0;
    private int loomScroll = 0;
    private int enchListScroll = 0;
    private int settingsUpgScroll = 0;
    private int settingsVcScroll = 0;
    private int selectedEnchLevel = 1;
    @Nullable
    private ResourceLocation selectedEnchId = null;
    private final Map<String, ItemStack> loomPreviewCache = new HashMap<>();

    // Manager inline editor selection
    @Nullable
    private MnemosynePayloads.ManagerUnitView editUnit = null;
    private int editSlotIdx = -1;
    private boolean editIsQuantum = false;
    private int editInputIdx = 0;

    // Middle-click Processing Pattern Amount Modal
    private static final int PAT_POPUP_W = 246;
    private static final int PAT_POPUP_H = 110;
    private static final int PAT_SCALE_DOCK_W = 66;
    private static final int PAT_SCALE_DOCK_H = 94;
    private static final int[] PAT_SCALE_FACTORS = { 2, 3, 5, 10, 16, 32, 64, 100 };
    private static final long[] PAT_STEP_VALUES = { 1L, 10L, 16L, 32L, 64L, 100L, 1000L };
    private static final String[] PAT_STEP_ITEM_LABELS = { "1", "10", "16", "32", "64", "100", "1000" };
    private static final String[] PAT_STEP_FLUID_LABELS = { "1B", "10B", "16B", "32B", "64B", "100B", "1000B" };
    private boolean patAmtPopupOpen = false;
    private int patAmtTargetKind = 0; // 0 = input, 1 = output
    private int patAmtSlotIdx = -1;

    // Addon pattern converter configuration popup (-1 = closed, 0 = AdvancedAE
    // directions, 2 = AE2LT ignore-NBT)
    private static final int ADDON_POPUP_W = 196;
    private static final int ADDON_POPUP_H = 148;
    private int addonConvPopupTarget = -1;
    private final java.util.Map<Integer, net.minecraft.core.Direction> advAeDirOverrides = new java.util.HashMap<>();
    private final java.util.Set<Integer> ae2ltIgnoreIn = new java.util.HashSet<>();
    private final java.util.Set<Integer> ae2ltIgnoreOut = new java.util.HashSet<>();
    private List<GenericStack> addonPopupInputs = List.of();
    private List<GenericStack> addonPopupOutputs = List.of();
    @Nullable
    private AEKey patAmtKey = null;
    private boolean patAmtIsFluid = false;
    @Nullable
    private EditBox patAmtBox;

    // Local Apothic state (synced from server)
    private float apEterna = 50f;
    private float apQuanta = 50f;
    private float apArcana = 100f;
    private float apRect = 100f;
    private int apClues = 4;
    private boolean apTreasure = true;
    private boolean apCurses = false;
    private String lastApothicCsv = "";

    private final List<Component> deferredTooltip = new ArrayList<>();

    public MnemosyneLecternScreen(
            MnemosyneLecternMenu menu,
            Inventory playerInventory,
            Component title,
            ScreenStyle style) {
        super(menu, playerInventory, title, style);
        this.addToLeftToolbar(new WidthCycleButton());
        if (this.repo instanceof com.sakurarina.sakuramemorial.ae2.BigAmountRepoBridge bridge) {
            bridge.sakuramemorial$setBigAmountLookup(menu::getClientBigAmount);
        }
        menu.setBigAmountUpdateListener(() -> {
            if (!this.repo.isPaused()) {
                this.repo.updateView();
            }
        });
    }

    private static ItemStack resolveItemStack(String id, Item fallback) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        if (rl != null && BuiltInRegistries.ITEM.containsKey(rl)) {
            Item item = BuiltInRegistries.ITEM.get(rl);
            if (item != Items.AIR) {
                return new ItemStack(item);
            }
        }
        return new ItemStack(fallback);
    }

    private static ItemStack[] getTabIcons() {
        if (cachedTabIcons == null) {
            cachedTabIcons = new ItemStack[] {
                    new ItemStack(Items.CRAFTING_TABLE),
                    AEItems.BLANK_PATTERN.stack(),
                    resolveItemStack("ae2:pattern_access_terminal", Items.BOOKSHELF),
                    resolveItemStack("ae2:cell_workbench", Items.CHEST),
                    resolveItemStack("merequester:requester", Items.HOPPER),
                    resolveItemStack("advanced_ae:quantum_crafter", Items.CRAFTER),
                    new ItemStack(Items.STONECUTTER),
                    new ItemStack(Items.SMITHING_TABLE),
                    new ItemStack(Items.ANVIL),
                    new ItemStack(Items.GRINDSTONE),
                    new ItemStack(Items.LOOM),
                    new ItemStack(Items.CARTOGRAPHY_TABLE),
                    new ItemStack(Items.ENCHANTING_TABLE),
                    AEItems.ADVANCED_CARD.stack(),
                    new ItemStack(com.sakurarina.sakuramemorial.item.ModItems.BLANK_MODULE.get())
            };
        }
        return cachedTabIcons;
    }

    private static ItemStack getMagnetIcon() {
        if (cachedMagnetIcon == null) {
            cachedMagnetIcon = resolveItemStack("ae2wtlib:magnet_card", Items.COMPASS);
        }
        return cachedMagnetIcon;
    }

    // ==================== Layout Geometry Helpers ====================

    private boolean isCharInsidePanel() {
        return activeWidth.cols() >= 12;
    }

    /**
     * Relative X of the active-tab work card (leaving 64px on left for
     * Character+Armor when W12+).
     */
    private int workLeftRel() {
        return isCharInsidePanel() ? (8 + CHAR_CARD_W + 3) : 8;
    }

    /** Width of the active-tab work card. */
    private int workWidth() {
        return imageWidth - workLeftRel() - 8;
    }

    // ==================== Init & Dynamic Width Geometry ====================

    @Override
    public void init() {
        applyDynamicWidthToStyle();
        super.init();

        // Sync AE2 Repo rowSize with current column count so pinned crafting-output row
        // fills the ENTIRE row!
        syncRepoRowSize();

        aeSearchField = null;
        aeScrollbar = null;
        for (GuiEventListener child : this.children()) {
            if (child instanceof AETextField tf && aeSearchField == null) {
                aeSearchField = tf;
            }
        }
        if (aeSearchField != null) {
            int searchW = computeSearchWidth(imageWidth);
            int searchLeft = computeSearchLeft(imageWidth, searchW);
            aeSearchField.resize(searchW, 12);
            aeSearchField.move(new Point(leftPos + searchLeft, topPos + 4));
        }
        try {
            var f = MEStorageScreen.class.getDeclaredField("scrollbar");
            f.setAccessible(true);
            if (f.get(this) instanceof Scrollbar sb) {
                aeScrollbar = sb;
            }
        } catch (Throwable ignored) {
        }

        int bottomY = topPos + imageHeight - BOTTOM_H;
        int wx = leftPos + workLeftRel();
        int ww = workWidth();

        String prevAnvil = anvilNameBox != null ? anvilNameBox.getValue() : "";
        anvilNameBox = new EditBox(font, wx + 6, bottomY + 14, Math.max(84, ww - 12), 14,
                Component.translatable("gui.sakuramemorial.mnemosyne.box.rename"));
        anvilNameBox.setMaxLength(50);
        anvilNameBox.setValue(prevAnvil);
        anvilNameBox.setResponder(s -> sendAct(MnemosynePayloads.LecternAction.ACT_SET_ANVIL_NAME, 0, s));
        addRenderableWidget(anvilNameBox);

        String prevEnch = enchSearchBox != null ? enchSearchBox.getValue() : "";
        enchSearchBox = new EditBox(font, wx + 32, bottomY + 18, Math.max(70, ww - 84), 12,
                Component.translatable("gui.sakuramemorial.mnemosyne.box.search"));
        enchSearchBox.setMaxLength(40);
        enchSearchBox.setValue(prevEnch);
        addRenderableWidget(enchSearchBox);

        String prevA = mgrValABox != null ? mgrValABox.getValue() : "64";
        String prevB = mgrValBBox != null ? mgrValBBox.getValue() : "1";
        mgrValABox = new EditBox(font, wx + 28, bottomY + 76, 40, 12,
                Component.translatable("gui.sakuramemorial.mnemosyne.box.value_a"));
        mgrValABox.setMaxLength(24);
        mgrValABox.setFilter(SakuraNumberParser::isNumericExprFilter);
        mgrValABox.setValue(prevA);
        addRenderableWidget(mgrValABox);

        mgrValBBox = new EditBox(font, wx + 86, bottomY + 76, 36, 12,
                Component.translatable("gui.sakuramemorial.mnemosyne.box.value_b"));
        mgrValBBox.setMaxLength(24);
        mgrValBBox.setFilter(SakuraNumberParser::isNumericExprFilter);
        mgrValBBox.setValue(prevB);
        addRenderableWidget(mgrValBBox);

        String prevPatAmt = patAmtBox != null ? patAmtBox.getValue() : "";
        patAmtBox = new EditBox(font, patPopupX() + 5, patPopupY() + 42, 182, 14,
                Component.translatable("gui.sakuramemorial.pattern.set_amount"));
        patAmtBox.setMaxLength(28);
        patAmtBox.setFilter(SakuraNumberParser::isNumericExprFilter);
        patAmtBox.setValue(prevPatAmt);
        patAmtBox.setVisible(patAmtPopupOpen);
        patAmtBox.setFocused(patAmtPopupOpen);

        lastPositionedTab = -1;
        repositionAllCustomSlots();
        positionSettingsTabSlots();
        updateAuxiliaryWidgetsVisibility();
    }

    private void syncRepoRowSize() {
        int cols = activeWidth.cols();
        if (this.repo != null && this.repo.getRowSize() != cols) {
            this.repo.setRowSize(cols);
            this.repo.updateView();
        }
    }

    private int computeSearchWidth(int panelW) {
        int minLeft = activeWidth.cols() >= 12 ? 96 : 80;
        // Leave 46px on the right for the craftingStatus hammer button + scrollbar
        // margin,
        // and cap at 128px (AETextField's native BLITTER texture width) to avoid
        // two-tone background splits.
        return Math.min(128, Math.max(56, (panelW - 46) - minLeft));
    }

    private int computeSearchLeft(int panelW, int searchW) {
        int minLeft = activeWidth.cols() >= 12 ? 96 : 80;
        return Math.max(minLeft, (panelW - 46) - searchW);
    }

    private void applyDynamicWidthToStyle() {
        this.activeWidth = MnemosyneTerminalWidth.getCurrent().fitForScreen(this.width > 0 ? this.width : 480);
        int cols = activeWidth.cols();
        int panelW = activeWidth.screenWidth();

        TerminalStyle ts = this.getStyle().getTerminalStyle();
        ts.setSlotsPerRow(cols);
        ts.getHeader().srcWidth(panelW).srcHeight(HEADER_H);
        ts.getFirstRow().srcWidth(panelW).srcHeight(18);
        ts.getRow().srcWidth(panelW).srcHeight(18);
        ts.getLastRow().srcWidth(panelW).srcHeight(18);
        ts.getBottom().srcWidth(panelW).srcHeight(BOTTOM_H);
        this.imageWidth = panelW;

        var searchStyle = this.getStyle().getWidget("search");
        if (searchStyle != null) {
            int searchW = computeSearchWidth(panelW);
            int searchLeft = computeSearchLeft(panelW, searchW);
            searchStyle.setLeft(searchLeft);
            searchStyle.setRight(null);
            searchStyle.setTop(4);
            searchStyle.setWidth(searchW);
            searchStyle.setHeight(12);
        }
        // Keep AE2's floating right-side panels parked off-screen; Tab 13 owns
        // Upgrades, Singularity & View Cells!
        for (String wKey : new String[] { "upgrades", "scrollingUpgrades", "upgradeScrollbar", "viewCells" }) {
            var ws = this.getStyle().getWidget(wKey);
            if (ws != null) {
                ws.setLeft(-9999);
                ws.setTop(-9999);
                ws.setRight(null);
            }
        }
        syncRepoRowSize();
    }

    private void cycleWidth(boolean backwards) {
        MnemosyneTerminalWidth cur = MnemosyneTerminalWidth.getCurrent();
        MnemosyneTerminalWidth next = backwards ? cur.prev() : cur.next();
        MnemosyneTerminalWidth.setCurrent(next);
        if (this.minecraft != null) {
            this.init(this.minecraft, this.width, this.height);
        }
    }

    @Override
    protected void updateBeforeRender() {
        syncRepoRowSize();
        super.updateBeforeRender();

        var st = menu.getClientState();
        if (st != null && st.apothicCsv() != null && !st.apothicCsv().equals(lastApothicCsv)) {
            lastApothicCsv = st.apothicCsv();
            parseApothicCsv(lastApothicCsv);
        }

        if (menu.getActiveTab() != lastPositionedTab || activeWidth.cols() != lastPositionedCols) {
            repositionAllCustomSlots();
        }
        // Always override AE2 UpgradesPanel / ViewCells / CellWorkbench slot
        // coordinates AFTER super.updateBeforeRender()!
        positionCellWorkbenchSlots();
        positionSettingsTabSlots();
        updateAuxiliaryWidgetsVisibility();
    }

    private void updateAuxiliaryWidgetsVisibility() {
        int tab = menu.getActiveTab();
        var st = menu.getClientState();
        if (aeScrollbar != null) {
            aeScrollbar.setVisible(!isFullListTab(tab));
        }
        if (anvilNameBox != null) {
            anvilNameBox.visible = (tab == MnemosyneLecternMenu.TAB_ANVIL);
            if (!anvilNameBox.visible && anvilNameBox.isFocused())
                anvilNameBox.setFocused(false);
        }
        if (enchSearchBox != null) {
            enchSearchBox.visible = (tab == MnemosyneLecternMenu.TAB_ENCHANTING && st != null
                    && st.selfSelectEnchant());
            if (!enchSearchBox.visible && enchSearchBox.isFocused())
                enchSearchBox.setFocused(false);
        }
        boolean showMgrEd = (tab == MnemosyneLecternMenu.TAB_REQUEST_MGR && MeRequesterBridge.isLoaded()
                && !editIsQuantum && editUnit != null && editSlotIdx >= 0)
                || (tab == MnemosyneLecternMenu.TAB_QUANTUM_MGR && AdvancedAeBridge.isLoaded() && editIsQuantum
                        && editUnit != null && editSlotIdx >= 0);
        boolean hasQuantumReserves = showMgrEd && editIsQuantum && !getEditedQuantumReserves().isEmpty();
        if (mgrValABox != null) {
            mgrValABox.visible = showMgrEd;
            if (!showMgrEd && mgrValABox.isFocused())
                mgrValABox.setFocused(false);
        }
        if (mgrValBBox != null) {
            mgrValBBox.visible = showMgrEd && (!editIsQuantum || hasQuantumReserves);
            if (!mgrValBBox.visible && mgrValBBox.isFocused())
                mgrValBBox.setFocused(false);
        }
        if (patAmtPopupOpen && tab != MnemosyneLecternMenu.TAB_PATTERN_ENC) {
            closePatAmtPopup();
        }
        if (addonConvPopupTarget >= 0 && tab != MnemosyneLecternMenu.TAB_PATTERN_ENC) {
            addonConvPopupTarget = -1;
        }
    }

    // ==================== Middle-Click Pattern Amount Modal ====================

    private int patPopupX() {
        int raw = leftPos + (imageWidth - PAT_POPUP_W) / 2;
        return Mth.clamp(raw, 4, Math.max(4, this.width - PAT_POPUP_W - 4));
    }

    private int patPopupY() {
        int raw = topPos + Math.max(20, (imageHeight - PAT_POPUP_H) / 2 - 10);
        return Mth.clamp(raw, 4, Math.max(4, this.height - PAT_POPUP_H - 4));
    }

    private void openPatAmtPopup(int targetKind, int slotIdx, ItemStack disp) {
        GenericStack gs = GenericStack.unwrapItemStack(disp);
        AEKey key = gs != null ? gs.what() : MnemosyneKeyHelper.extractKeyFromStack(disp, null);
        if (key == null)
            return;
        long curAmt = gs != null ? Math.max(1L, gs.amount()) : Math.max(1L, disp.getCount());
        clearAuxFocus();
        if (aeSearchField != null)
            aeSearchField.setFocused(false);
        patAmtTargetKind = targetKind;
        patAmtSlotIdx = slotIdx;
        patAmtKey = key;
        patAmtIsFluid = key.getAmountPerUnit() >= 1000;
        patAmtPopupOpen = true;
        if (patAmtBox != null) {
            patAmtBox.setPosition(patPopupX() + 5, patPopupY() + 42);
            patAmtBox.setValue(Long.toString(curAmt));
            patAmtBox.setVisible(true);
            patAmtBox.setFocused(true);
            patAmtBox.moveCursorToEnd(false);
            patAmtBox.setHighlightPos(0);
        }
    }

    private void closePatAmtPopup() {
        patAmtPopupOpen = false;
        patAmtSlotIdx = -1;
        patAmtKey = null;
        if (patAmtBox != null) {
            patAmtBox.setFocused(false);
            patAmtBox.setVisible(false);
        }
    }

    private void confirmPatAmtPopup() {
        if (!patAmtPopupOpen || patAmtSlotIdx < 0 || patAmtBox == null) {
            closePatAmtPopup();
            return;
        }
        long parsed = SakuraNumberParser.parseLongClamped(
                patAmtBox.getValue(), 0L, Long.MAX_VALUE, -1L, patAmtIsFluid);
        if (parsed == 0L) {
            PacketDistributor.sendToServer(new MnemosynePayloads.LecternGhostSlot(
                    patAmtTargetKind, patAmtSlotIdx, null, 0L));
            closePatAmtPopup();
        } else if (parsed > 0L) {
            PacketDistributor.sendToServer(new MnemosynePayloads.LecternGhostSlot(
                    patAmtTargetKind == 0 ? 3 : 4, patAmtSlotIdx, null, parsed));
            closePatAmtPopup();
        }
    }

    private void renderPatAmtPopup(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        if (!patAmtPopupOpen || patAmtKey == null || patAmtBox == null)
            return;
        int px = patPopupX();
        int py = patPopupY();

        g.pose().pushPose();
        g.pose().translate(0.0F, 0.0F, 350.0F);
        g.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0x77101928);
        MultiblockGuiDraw.drawThemedPanel(g, px, py, PAT_POPUP_W, PAT_POPUP_H, THEME);

        if (minecraft != null) {
            AEKeyRendering.drawInGui(minecraft, g, px + 6, py + 5, patAmtKey);
        }
        String hdr = MultiblockGuiDraw.truncPx(font, patAmtKey.getDisplayName().getString(), PAT_POPUP_W - 34);
        g.drawString(font, hdr, px + 26, py + 6, THEME.textDark(), false);
        String subKey = patAmtTargetKind == 0
                ? "gui.sakuramemorial.pattern.slot_input"
                : "gui.sakuramemorial.pattern.slot_output";
        String sub = Component.translatable(subKey, patAmtSlotIdx + 1).getString()
                + (patAmtIsFluid ? " (mB / B)" : "");
        MultiblockGuiDraw.drawScaled(g, font, sub, px + 26, py + 15, 0.68F, 0xFF4B6FA8, false);

        // Top positive step row (+1, +10, +16, +32, +64, +100, +1000)
        String[] stepLabels = patAmtIsFluid ? PAT_STEP_FLUID_LABELS : PAT_STEP_ITEM_LABELS;
        int sw = 32;
        int sGap = 2;
        int sx = px + 5;
        int posY = py + 25;
        for (int i = 0; i < stepLabels.length; i++) {
            int bx = sx + i * (sw + sGap);
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, bx, posY, sw, 13);
            MultiblockGuiDraw.drawLightButton(g, font, bx, posY, sw, 13, "+" + stepLabels[i], hov, false, 0xFF4CA3D6,
                    THEME.textDark());
        }

        // Middle input box + ×2 / ÷2 buttons
        patAmtBox.setPosition(px + 5, py + 42);
        patAmtBox.render(g, mouseX, mouseY, partialTick);
        int mulX = px + 190;
        int divX = px + 216;
        MultiblockGuiDraw.drawLightButton(g, font, mulX, py + 42, 24, 14, "×2",
                MultiblockGuiDraw.isInside(mouseX, mouseY, mulX, py + 42, 24, 14), false, 0xFF4CA3D6, THEME.textDark());
        MultiblockGuiDraw.drawLightButton(g, font, divX, py + 42, 25, 14, "÷2",
                MultiblockGuiDraw.isInside(mouseX, mouseY, divX, py + 42, 25, 14), false, 0xFFD46A8E, THEME.textDark());

        // Live parsed preview / validation hint
        String raw = patAmtBox.getValue().trim();
        var parsedOpt = SakuraNumberParser.parseLong(raw, patAmtIsFluid);
        String preview;
        int prevColor;
        if (raw.isEmpty() || parsedOpt.isEmpty() || parsedOpt.getAsLong() < 0L) {
            preview = Component.translatable("gui.sakuramemorial.number.invalid").getString();
            prevColor = 0xFFD93B4E;
        } else {
            long val = parsedOpt.getAsLong();
            preview = "= " + (val == 0L
                    ? Component.translatable("gui.sakuramemorial.interface.clear").getString()
                    : patAmtKey.formatAmount(val, AmountFormat.FULL));
            prevColor = 0xFF1F6E43;
        }
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, preview, Math.round((PAT_POPUP_W - 14) / 0.68F)),
                px + 6, py + 58, 0.68F, prevColor, false);

        // Bottom negative step row (-1, -10, -16, -32, -64, -100, -1000)
        int negY = py + 69;
        for (int i = 0; i < stepLabels.length; i++) {
            int bx = sx + i * (sw + sGap);
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, bx, negY, sw, 13);
            MultiblockGuiDraw.drawLightButton(g, font, bx, negY, sw, 13, "-" + stepLabels[i], hov, false, 0xFFD46A8E,
                    THEME.textDark());
        }

        // Bottom Clear / Cancel / Confirm (76 * 3 + 8 = 236px, exact flush)
        int bw = 76;
        int by = py + 89;
        int bxClear = px + 5;
        int bxCancel = bxClear + bw + 4;
        int bxOk = bxCancel + bw + 4;
        MultiblockGuiDraw.drawLightButton(g, font, bxClear, by, bw, 15,
                Component.translatable("gui.sakuramemorial.interface.clear").getString(),
                MultiblockGuiDraw.isInside(mouseX, mouseY, bxClear, by, bw, 15), false, 0xFFD9534F, THEME.textDark());
        MultiblockGuiDraw.drawLightButton(g, font, bxCancel, by, bw, 15,
                Component.translatable("gui.sakuramemorial.interface.cancel").getString(),
                MultiblockGuiDraw.isInside(mouseX, mouseY, bxCancel, by, bw, 15), false, 0xFF6B89B5, THEME.textDark());
        MultiblockGuiDraw.drawLightButton(g, font, bxOk, by, bw, 15,
                Component.translatable("gui.sakuramemorial.interface.confirm").getString(),
                MultiblockGuiDraw.isInside(mouseX, mouseY, bxOk, by, bw, 15), parsedOpt.isPresent(), 0xFF3E9C66,
                THEME.textDark());
        g.pose().popPose();
    }

    private boolean handlePatAmtPopupClick(double mx, double my, int button) {
        int px = patPopupX();
        int py = patPopupY();
        if (!MultiblockGuiDraw.isInside(mx, my, px, py, PAT_POPUP_W, PAT_POPUP_H)) {
            closePatAmtPopup();
            return true;
        }
        if (patAmtBox != null && patAmtBox.mouseClicked(mx, my, button)) {
            patAmtBox.setFocused(true);
            return true;
        }
        if (button != 0)
            return true;

        int sw = 32;
        int sGap = 2;
        int sx = px + 5;
        int posY = py + 25;
        int negY = py + 69;
        long unitMul = patAmtIsFluid ? 1000L : 1L;
        if (patAmtBox != null) {
            for (int i = 0; i < PAT_STEP_VALUES.length; i++) {
                int bx = sx + i * (sw + sGap);
                if (MultiblockGuiDraw.isInside(mx, my, bx, posY, sw, 13)) {
                    long curVal = SakuraNumberParser.parseLongClamped(patAmtBox.getValue(), 0L, Long.MAX_VALUE, 0L,
                            patAmtIsFluid);
                    long delta = PAT_STEP_VALUES[i] * unitMul;
                    long nextVal = curVal > Long.MAX_VALUE - delta ? Long.MAX_VALUE : curVal + delta;
                    patAmtBox.setValue(Long.toString(Math.max(1L, nextVal)));
                    return true;
                }
                if (MultiblockGuiDraw.isInside(mx, my, bx, negY, sw, 13)) {
                    long curVal = SakuraNumberParser.parseLongClamped(patAmtBox.getValue(), 0L, Long.MAX_VALUE, 0L,
                            patAmtIsFluid);
                    long delta = PAT_STEP_VALUES[i] * unitMul;
                    long nextVal = Math.max(1L, curVal - delta);
                    patAmtBox.setValue(Long.toString(nextVal));
                    return true;
                }
            }
            if (MultiblockGuiDraw.isInside(mx, my, px + 190, py + 42, 24, 14)) {
                long curVal = SakuraNumberParser.parseLongClamped(patAmtBox.getValue(), 0L, Long.MAX_VALUE, 0L,
                        patAmtIsFluid);
                long nextVal = curVal <= 0L ? unitMul : (curVal > Long.MAX_VALUE / 2L ? Long.MAX_VALUE : curVal * 2L);
                patAmtBox.setValue(Long.toString(nextVal));
                return true;
            }
            if (MultiblockGuiDraw.isInside(mx, my, px + 216, py + 42, 25, 14)) {
                long curVal = SakuraNumberParser.parseLongClamped(patAmtBox.getValue(), 0L, Long.MAX_VALUE, 0L,
                        patAmtIsFluid);
                patAmtBox.setValue(Long.toString(Math.max(1L, curVal / 2L)));
                return true;
            }
        }

        int bw = 76;
        int by = py + 89;
        int bxClear = px + 5;
        int bxCancel = bxClear + bw + 4;
        int bxOk = bxCancel + bw + 4;
        if (MultiblockGuiDraw.isInside(mx, my, bxClear, by, bw, 15)) {
            if (patAmtBox != null)
                patAmtBox.setValue("0");
            confirmPatAmtPopup();
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, bxCancel, by, bw, 15)) {
            closePatAmtPopup();
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, bxOk, by, bw, 15)) {
            confirmPatAmtPopup();
            return true;
        }
        return true;
    }

    private void repositionAllCustomSlots() {
        int tab = menu.getActiveTab();
        int cols = activeWidth.cols();
        lastPositionedTab = tab;
        lastPositionedCols = cols;
        int bottomY = imageHeight - BOTTOM_H;
        int wx = workLeftRel();
        int ww = workWidth();

        // 1. RepoSlots (ME Storage Grid): visible on all tabs EXCEPT TAB_PATTERN_ACCESS
        int repoIdx = 0;
        TerminalStyle ts = this.getStyle().getTerminalStyle();
        for (Slot s : menu.slots) {
            if (s instanceof RepoSlot) {
                if (isFullListTab(tab)) {
                    MultiblockGuiDraw.hideSlot(s);
                } else {
                    int r = repoIdx / cols;
                    int c = repoIdx % cols;
                    var pt = ts.getSlotPos(r, c);
                    MultiblockGuiDraw.setSlotPos(s, pt.getX(), pt.getY());
                }
                repoIdx++;
            }
        }

        // 2. Centered 9-column Player Inventory + Hotbar at bottom (ALWAYS
        // symmetrical!)
        int invX = (imageWidth - 162) / 2 + 1;
        List<Slot> pInv = menu.getSlots(SlotSemantics.PLAYER_INVENTORY);
        for (int i = 0; i < pInv.size(); i++) {
            MultiblockGuiDraw.setSlotPos(pInv.get(i), invX + (i % 9) * 18, bottomY + 102 + (i / 9) * 18);
        }
        List<Slot> pHot = menu.getSlots(SlotSemantics.PLAYER_HOTBAR);
        for (int i = 0; i < pHot.size(); i++) {
            MultiblockGuiDraw.setSlotPos(pHot.get(i), invX + i * 18, bottomY + 160);
        }

        // 3. Player 4 Armor + Offhand + Trash ABOVE Player Inventory (left side of work
        // band), HIDDEN on Pattern Access!
        if (isFullListTab(tab)) {
            hideSemantic(MnemosyneSlotSemantics.ARMOR_HELMET);
            hideSemantic(MnemosyneSlotSemantics.ARMOR_CHEST);
            hideSemantic(MnemosyneSlotSemantics.ARMOR_LEGS);
            hideSemantic(MnemosyneSlotSemantics.ARMOR_BOOTS);
            hideSemantic(MnemosyneSlotSemantics.OFFHAND);
            hideSemantic(MnemosyneSlotSemantics.TRASH);
        } else {
            int charRelX = isCharInsidePanel() ? 8 : -CHAR_CARD_W - 2;
            int armorX = charRelX + 4;
            int offhandX = charRelX + 24;
            int trashX = charRelX + 43;
            setFirstSlotPos(MnemosyneSlotSemantics.ARMOR_HELMET, armorX, bottomY + 11);
            setFirstSlotPos(MnemosyneSlotSemantics.ARMOR_CHEST, armorX, bottomY + 29);
            setFirstSlotPos(MnemosyneSlotSemantics.ARMOR_LEGS, armorX, bottomY + 47);
            setFirstSlotPos(MnemosyneSlotSemantics.ARMOR_BOOTS, armorX, bottomY + 65);
            setFirstSlotPos(MnemosyneSlotSemantics.OFFHAND, offhandX, bottomY + 65);
            setFirstSlotPos(MnemosyneSlotSemantics.TRASH, trashX, bottomY + 65);
        }

        // 4. Hide all tab-specific slots first, then position only the active tab's
        // slots inside [wx .. wx + ww]
        hideSemantic(MnemosyneSlotSemantics.CRAFT_GRID);
        hideSemantic(MnemosyneSlotSemantics.CRAFT_RESULT);
        hideSemantic(MnemosyneSlotSemantics.PATTERN_BLANK);
        hideSemantic(MnemosyneSlotSemantics.PATTERN_ENCODED);
        hideSemantic(MnemosyneSlotSemantics.CELL_WORKBENCH);
        hideSemantic(MnemosyneSlotSemantics.CELL_UPGRADE);
        hideSemantic(MnemosyneSlotSemantics.UTIL_IN);
        hideSemantic(MnemosyneSlotSemantics.UTIL_OUT);

        switch (tab) {
            case MnemosyneLecternMenu.TAB_CRAFTING -> {
                int cx = wx + Math.max(6, (ww - 122) / 2);
                List<Slot> grid = menu.getSlots(MnemosyneSlotSemantics.CRAFT_GRID);
                for (int i = 0; i < grid.size(); i++) {
                    MultiblockGuiDraw.setSlotPos(grid.get(i), cx + (i % 3) * 18, bottomY + 21 + (i / 3) * 18);
                }
                setFirstSlotPos(MnemosyneSlotSemantics.CRAFT_RESULT, cx + 98, bottomY + 39);
            }
            case MnemosyneLecternMenu.TAB_PATTERN_ENC -> {
                int colX = wx + ww - 22;
                setFirstSlotPos(MnemosyneSlotSemantics.PATTERN_BLANK, colX, bottomY + 22);
                setFirstSlotPos(MnemosyneSlotSemantics.PATTERN_ENCODED, colX, bottomY + 58);
            }
            case MnemosyneLecternMenu.TAB_CELL_WORKBENCH -> {
                positionCellWorkbenchSlots();
            }
            case MnemosyneLecternMenu.TAB_STONECUTTER -> {
                List<Slot> in = menu.getSlots(MnemosyneSlotSemantics.UTIL_IN);
                if (!in.isEmpty())
                    MultiblockGuiDraw.setSlotPos(in.get(0), wx + 6, bottomY + 39);
                setFirstSlotPos(MnemosyneSlotSemantics.UTIL_OUT, wx + ww - 22, bottomY + 39);
            }
            case MnemosyneLecternMenu.TAB_SMITHING -> {
                int cx = wx + Math.max(6, (ww - 116) / 2);
                List<Slot> in = menu.getSlots(MnemosyneSlotSemantics.UTIL_IN);
                for (int i = 0; i < Math.min(3, in.size()); i++) {
                    MultiblockGuiDraw.setSlotPos(in.get(i), cx + i * 20, bottomY + 39);
                }
                setFirstSlotPos(MnemosyneSlotSemantics.UTIL_OUT, cx + 92, bottomY + 39);
            }
            case MnemosyneLecternMenu.TAB_ANVIL -> {
                int cx = wx + Math.max(6, (ww - 112) / 2);
                List<Slot> in = menu.getSlots(MnemosyneSlotSemantics.UTIL_IN);
                if (in.size() > 0)
                    MultiblockGuiDraw.setSlotPos(in.get(0), cx, bottomY + 42);
                if (in.size() > 1)
                    MultiblockGuiDraw.setSlotPos(in.get(1), cx + 34, bottomY + 42);
                setFirstSlotPos(MnemosyneSlotSemantics.UTIL_OUT, cx + 90, bottomY + 42);
            }
            case MnemosyneLecternMenu.TAB_GRINDSTONE -> {
                int cx = wx + Math.max(6, (ww - 92) / 2);
                List<Slot> in = menu.getSlots(MnemosyneSlotSemantics.UTIL_IN);
                if (in.size() > 0)
                    MultiblockGuiDraw.setSlotPos(in.get(0), cx, bottomY + 24);
                if (in.size() > 1)
                    MultiblockGuiDraw.setSlotPos(in.get(1), cx, bottomY + 52);
                setFirstSlotPos(MnemosyneSlotSemantics.UTIL_OUT, cx + 66, bottomY + 38);
            }
            case MnemosyneLecternMenu.TAB_CARTOGRAPHY -> {
                List<Slot> in = menu.getSlots(MnemosyneSlotSemantics.UTIL_IN);
                if (in.size() > 0)
                    MultiblockGuiDraw.setSlotPos(in.get(0), wx + 10, bottomY + 24);
                if (in.size() > 1)
                    MultiblockGuiDraw.setSlotPos(in.get(1), wx + 10, bottomY + 52);
                setFirstSlotPos(MnemosyneSlotSemantics.UTIL_OUT, wx + ww - 24, bottomY + 38);
            }
            case MnemosyneLecternMenu.TAB_LOOM -> {
                List<Slot> in = menu.getSlots(MnemosyneSlotSemantics.UTIL_IN);
                for (int i = 0; i < Math.min(3, in.size()); i++) {
                    MultiblockGuiDraw.setSlotPos(in.get(i), wx + 6, bottomY + 18 + i * 20);
                }
                setFirstSlotPos(MnemosyneSlotSemantics.UTIL_OUT, wx + ww - 22, bottomY + 38);
            }
            case MnemosyneLecternMenu.TAB_ENCHANTING -> {
                List<Slot> in = menu.getSlots(MnemosyneSlotSemantics.UTIL_IN);
                if (!in.isEmpty())
                    MultiblockGuiDraw.setSlotPos(in.get(0), wx + 6, bottomY + 39);
            }
            default -> {
            }
        }
    }

    /**
     * Dynamically updates the Cell Workbench storage cell slot &amp; 5 cell upgrade
     * slots every frame
     * so inserting/removing a cell immediately activates and positions all 5
     * upgrade slots in a clean
     * 2-column block ({@code wx+5..wx+42}) with zero overlap against the 63-slot
     * filter grid!
     */
    private void positionCellWorkbenchSlots() {
        int tab = menu.getActiveTab();
        if (tab != MnemosyneLecternMenu.TAB_CELL_WORKBENCH) {
            hideSemantic(MnemosyneSlotSemantics.CELL_WORKBENCH);
            hideSemantic(MnemosyneSlotSemantics.CELL_UPGRADE);
            return;
        }
        int bottomY = imageHeight - BOTTOM_H;
        int wx = workLeftRel();
        setFirstSlotPos(MnemosyneSlotSemantics.CELL_WORKBENCH, wx + 6, bottomY + 24);

        // 5 Upgrade Slots arranged neatly in a 2-col × 3-row block alongside/below the
        // cell slot:
        // [Cell] [Upg0]
        // [Upg1] [Upg2]
        // [Upg3] [Upg4]
        int[][] upgOffsets = {
                { 25, 24 },
                { 6, 43 }, { 25, 43 },
                { 6, 62 }, { 25, 62 }
        };
        List<Slot> upgs = menu.getSlots(MnemosyneSlotSemantics.CELL_UPGRADE);
        for (int i = 0; i < upgs.size() && i < upgOffsets.length; i++) {
            Slot s = upgs.get(i);
            if (s.isActive()) {
                MultiblockGuiDraw.setSlotPos(s, wx + upgOffsets[i][0], bottomY + upgOffsets[i][1]);
            } else {
                MultiblockGuiDraw.hideSlot(s);
            }
        }
    }

    /**
     * Positions (or hides) all Upgrade Cards, Quantum Singularity, and View Cell
     * slots inside Tab 13.
     * Explicitly re-activates AE2's {@link AppEngSlot}s (which
     * {@code terminal.json} marks hidden by default)
     * every frame AFTER {@code super.updateBeforeRender()}!
     */
    private void positionSettingsTabSlots() {
        int tab = menu.getActiveTab();
        List<Slot> upgSlots = menu.getSlots(SlotSemantics.UPGRADE);
        List<Slot> vcSlots = menu.getSlots(SlotSemantics.VIEW_CELL);

        if (tab != MnemosyneLecternMenu.TAB_SETTINGS) {
            for (Slot s : upgSlots) {
                if (s instanceof AppEngSlot aes)
                    aes.setActive(false);
                MultiblockGuiDraw.hideSlot(s);
            }
            for (Slot s : vcSlots) {
                if (s instanceof AppEngSlot aes)
                    aes.setActive(false);
                MultiblockGuiDraw.hideSlot(s);
            }
            hideSemantic(MnemosyneSlotSemantics.SINGULARITY);
            return;
        }

        int bottomY = imageHeight - BOTTOM_H;
        int wx = workLeftRel();
        int ww = workWidth();
        boolean wireless = menu.isWireless();

        // 1. Upgrade Cards Grid (fills full available width before wrapping to row 2;
        // scrollable if > 2 rows)
        int rightReserve = wireless ? 50 : 8;
        int upgCols = Math.max(5, (ww - rightReserve - 10) / 18);
        int totalRows = upgSlots.isEmpty() ? 0 : (upgSlots.size() + upgCols - 1) / upgCols;
        int visUpgRows = Math.min(2, totalRows);
        settingsUpgScroll = Mth.clamp(settingsUpgScroll, 0, Math.max(0, totalRows - 2));

        int upgStartX = wx + 7;
        int upgStartY = bottomY + 18;
        for (int i = 0; i < upgSlots.size(); i++) {
            Slot s = upgSlots.get(i);
            int row = i / upgCols;
            int col = i % upgCols;
            int visRow = row - settingsUpgScroll;
            boolean shouldShow = (visRow >= 0 && visRow < 2);
            if (s instanceof AppEngSlot aes) {
                aes.setSlotEnabled(true);
                aes.setActive(shouldShow);
            }
            if (shouldShow && s.isActive()) {
                MultiblockGuiDraw.setSlotPos(s, upgStartX + col * 18, upgStartY + visRow * 18);
            } else {
                MultiblockGuiDraw.hideSlot(s);
            }
        }

        // 2. View Cells Grid (up to 10 slots, scrollable when wrapped beyond available
        // rows)
        int vcStartX = wx + 7;
        int vcStartY = upgSlots.isEmpty() ? (bottomY + 18) : (visUpgRows <= 1 ? (bottomY + 49) : (bottomY + 67));
        int maxVcRows = (visUpgRows <= 1 || upgSlots.isEmpty()) ? 2 : 1;
        int totalVcRows = vcSlots.isEmpty() ? 0 : (vcSlots.size() + upgCols - 1) / upgCols;
        settingsVcScroll = Mth.clamp(settingsVcScroll, 0, Math.max(0, totalVcRows - maxVcRows));
        for (int i = 0; i < vcSlots.size(); i++) {
            Slot s = vcSlots.get(i);
            int row = i / upgCols;
            int col = i % upgCols;
            int visRow = row - settingsVcScroll;
            boolean shouldShow = (visRow >= 0 && visRow < maxVcRows);
            if (s instanceof AppEngSlot aes) {
                aes.setSlotEnabled(true);
                aes.setActive(shouldShow);
            }
            if (shouldShow && s.isActive()) {
                MultiblockGuiDraw.setSlotPos(s, vcStartX + col * 18, vcStartY + visRow * 18);
            } else {
                MultiblockGuiDraw.hideSlot(s);
            }
        }

        // 3. Wireless Singularity slot on right column of Tab 13
        if (wireless) {
            setFirstSlotPos(MnemosyneSlotSemantics.SINGULARITY, wx + ww - 31, bottomY + 18);
        } else {
            hideSemantic(MnemosyneSlotSemantics.SINGULARITY);
        }
    }

    private void setFirstSlotPos(appeng.menu.SlotSemantic semantic, int x, int y) {
        List<Slot> list = menu.getSlots(semantic);
        if (!list.isEmpty()) {
            MultiblockGuiDraw.setSlotPos(list.get(0), x, y);
        }
    }

    private void hideSemantic(appeng.menu.SlotSemantic semantic) {
        for (Slot s : menu.getSlots(semantic)) {
            MultiblockGuiDraw.hideSlot(s);
        }
    }

    // ==================== Rendering: Background ====================

    @Override
    public void drawBG(GuiGraphics g, int offsetX, int offsetY, int mouseX, int mouseY, float partialTicks) {
        deferredTooltip.clear();
        // Re-apply Tab 13 slot positions AFTER AE2's widgets.updateBeforeRender() so
        // UpgradesPanel cannot park them off-screen
        positionSettingsTabSlots();
        int tab = menu.getActiveTab();
        int bottomY = offsetY + imageHeight - BOTTOM_H;

        // 1. Main beveled Mnemosyne dynamic-width panel
        MultiblockGuiDraw.drawThemedPanel(g, offsetX, offsetY, imageWidth, imageHeight, THEME);

        // 1b. Dynamic concise title (Lectern vs Wireless Terminal) strictly clipped
        // before Search Field!
        String rawTitle = Component.translatable(menu.isWireless()
                ? "gui.sakuramemorial.mnemosyne_wireless.short_title"
                : "gui.sakuramemorial.mnemosyne_lectern.short_title").getString();
        int searchLeftRel = aeSearchField != null ? (aeSearchField.getX() - offsetX)
                : (activeWidth.cols() >= 12 ? 96 : 80);
        int maxTitlePx = Math.max(40, searchLeftRel - 14);
        float titleScale = 0.82f;
        String fitTitle = MultiblockGuiDraw.truncPx(font, rawTitle, Math.round(maxTitlePx / titleScale));
        MultiblockGuiDraw.drawScaled(g, font, fitTitle, offsetX + 8, offsetY + 6, titleScale, THEME.textDark(), false);

        // 3. Top 14-Tab Mode Ribbon
        drawTabRibbon(g, offsetX, offsetY, mouseX, mouseY);

        // 4. ME Storage Grid (all tabs except Pattern Access) OR Full-Height Pattern
        // Access
        if (!isFullListTab(tab)) {
            int cols = activeWidth.cols();
            boolean showPinnedRow = repo.hasPinnedRow() && (aeScrollbar == null || aeScrollbar.getCurrentScroll() == 0);

            int pinnedBarTop = Integer.MAX_VALUE;
            int pinnedBarLeft = Integer.MAX_VALUE;
            int pinnedBarRight = Integer.MIN_VALUE;

            int repoIdx = 0;
            for (Slot s : menu.slots) {
                if (s instanceof RepoSlot && s.x > -1000) {
                    int sx = offsetX + s.x - 1;
                    int sy = offsetY + s.y - 1;
                    boolean inPinnedRow = showPinnedRow && repoIdx < cols;
                    if (inPinnedRow) {
                        pinnedBarTop = Math.min(pinnedBarTop, sy);
                        pinnedBarLeft = Math.min(pinnedBarLeft, sx);
                        pinnedBarRight = Math.max(pinnedBarRight, sx + 18);
                        // Distinct cool-cyan crafting output row recess (matches AE2 pinned-row
                        // semantics!)
                        MultiblockGuiDraw.drawSlotRecess(g, sx, sy, 0xFF346296, 0xFFD9EEFF, 0xFF8CBBE3);
                    } else {
                        MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
                    }
                    repoIdx++;
                }
            }
            if (showPinnedRow && pinnedBarLeft < pinnedBarRight) {
                // Luminous subtle azure-gold highlight border & divider under pinned crafting
                // row
                g.fill(pinnedBarLeft, pinnedBarTop - 1, pinnedBarRight, pinnedBarTop, 0xFF4FA8E8);
                g.fill(pinnedBarLeft, pinnedBarTop + 18, pinnedBarRight, pinnedBarTop + 19, 0xFF3E8BC7);
            }

            // Scrollbar track well on right side of ME grid
            if (aeScrollbar != null && aeScrollbar.isVisible()) {
                int sbX = offsetX + imageWidth - 21;
                int sbY = offsetY + HEADER_H;
                int sbH = getVisibleRows() * 18;
                g.fill(sbX, sbY, sbX + 14, sbY + sbH, 0xFF5D7DA8);
                g.fill(sbX + 1, sbY + 1, sbX + 13, sbY + sbH - 1, 0xFF9EB5D1);
            }

            // Character Preview + Armor Card (ABOVE player inventory, left of work panel)
            drawCharacterAndArmorCard(g, offsetX, bottomY, mouseX, mouseY);
            // Active Tab Work Panel (right of character card)
            drawWorkPanel(g, offsetX, bottomY, mouseX, mouseY);
        } else {
            // Full-height Pattern Access Panel (Character preview & armor hidden!)
            drawPatternAccessFullHeight(g, offsetX, offsetY, bottomY + 95, mouseX, mouseY);
        }

        // 5. Divider + Centered 9-column Player Inventory & Hotbar
        MultiblockGuiDraw.drawHeaderDivider(g, offsetX, bottomY + 96, imageWidth, THEME);
        drawSemanticSlotRecesses(g, offsetX, topPos, SlotSemantics.PLAYER_INVENTORY);
        drawSemanticSlotRecesses(g, offsetX, topPos, SlotSemantics.PLAYER_HOTBAR);
    }

    private void drawTabRibbon(GuiGraphics g, int offsetX, int offsetY, int mouseX, int mouseY) {
        int activeTab = menu.getActiveTab();
        int count = TAB_DISPLAY_ORDER.length;
        ItemStack[] icons = getTabIcons();
        int divTotal = 6; // two 3px dividers (after 7 ME/automation tabs and after 7 vanilla tool tabs)
        int availW = imageWidth - 10;
        int btnW = Math.min(18, (availW - divTotal) / count);
        int gap = activeWidth.cols() >= 18 ? 2 : (activeWidth.cols() >= 15 ? 1 : 0);
        int totalW = count * btnW + (count - 1) * gap + divTotal;
        int startX = offsetX + (imageWidth - totalW) / 2;
        int y = offsetY + RIBBON_Y;

        for (int visIdx = 0; visIdx < count; visIdx++) {
            int tabId = TAB_DISPLAY_ORDER[visIdx];
            int extraDiv = (visIdx >= 7 ? 3 : 0) + (visIdx >= 14 ? 3 : 0);
            int bx = startX + visIdx * (btnW + gap) + extraDiv;
            if (visIdx == 7 || visIdx == 14) {
                g.fill(bx - 2, y + 2, bx - 1, y + RIBBON_H - 2, THEME.cornerMain());
            }
            boolean active = (tabId == activeTab);
            boolean hov = MultiblockGuiDraw.isInside(mouseX, mouseY, bx, y, btnW, RIBBON_H);
            int accent = visIdx < 7 ? 0xFF4CA3D6 : (visIdx < 14 ? 0xFFD49A4A : 0xFF9C5AD9);
            int border = active ? accent : (hov ? 0xFF5A7FB0 : 0xFF6A85AC);
            int top = active ? 0xFF28466E : (hov ? 0xFFD9E7F7 : 0xFFBACCE2);
            int bot = active ? 0xFF1A3152 : (hov ? 0xFFC5D8EE : 0xFFA4B9D4);
            g.fill(bx, y, bx + btnW, y + RIBBON_H, border);
            g.fillGradient(bx + 1, y + 1, bx + btnW - 1, y + RIBBON_H - 1, top, bot);
            if (active) {
                g.fill(bx + 1, y + RIBBON_H - 2, bx + btnW - 1, y + RIBBON_H - 1, accent);
            }
            float sc = btnW >= 18 ? 0.78f : (btnW >= 15 ? 0.70f : 0.58f);
            int iconPx = Math.round(16 * sc);
            g.pose().pushPose();
            g.pose().translate(bx + (btnW - iconPx) / 2.0f, y + (RIBBON_H - iconPx) / 2.0f, 0);
            g.pose().scale(sc, sc, 1.0f);
            g.renderFakeItem(icons[tabId], 0, 0);
            g.pose().popPose();

            if (hov) {
                deferredTooltip.add(
                        Component.translatable(TAB_NAME_KEYS[tabId]).withStyle(active ? ChatFormatting.AQUA : ChatFormatting.WHITE));
            }
        }
    }

    private int hitTestTabRibbon(double mx, double my) {
        int count = TAB_DISPLAY_ORDER.length;
        int divTotal = 6;
        int availW = imageWidth - 10;
        int btnW = Math.min(18, (availW - divTotal) / count);
        int gap = activeWidth.cols() >= 18 ? 2 : (activeWidth.cols() >= 15 ? 1 : 0);
        int totalW = count * btnW + (count - 1) * gap + divTotal;
        int startX = leftPos + (imageWidth - totalW) / 2;
        int y = topPos + RIBBON_Y;
        for (int visIdx = 0; visIdx < count; visIdx++) {
            int extraDiv = (visIdx >= 7 ? 3 : 0) + (visIdx >= 14 ? 3 : 0);
            int bx = startX + visIdx * (btnW + gap) + extraDiv;
            if (MultiblockGuiDraw.isInside(mx, my, bx, y, btnW, RIBBON_H)) {
                return TAB_DISPLAY_ORDER[visIdx];
            }
        }
        return -1;
    }

    /**
     * Renders the 4 Armor slots, 3D live player preview, Offhand slot, and Trash
     * slot
     * ABOVE the player inventory (left of the work panel in W12+, docked upper-left
     * in W9).
     * Completely hidden when on Tab 2 (Pattern Access).
     */
    private void drawCharacterAndArmorCard(GuiGraphics g, int offsetX, int bottomY, int mouseX, int mouseY) {
        boolean inside = isCharInsidePanel();
        int cardX = inside ? (offsetX + 8) : (offsetX - CHAR_CARD_W - 2);
        int cardY = bottomY + 3;
        if (inside) {
            MultiblockGuiDraw.drawLightCard(g, cardX, cardY, CHAR_CARD_W, 90, 0xFF6B89B5, 0xFF4CA3D6);
        } else {
            MultiblockGuiDraw.drawThemedPanel(g, cardX - 2, cardY - 2, CHAR_CARD_W + 4, 94, THEME);
        }

        // 3D Player Entity Preview box (to the right of the 4 vertical armor slots)
        int entityBoxX = cardX + 23;
        int entityBoxY = bottomY + 10;
        int entityBoxW = 38;
        int entityBoxH = 52;
        MultiblockGuiDraw.drawScreenWell(g, entityBoxX, entityBoxY, entityBoxW, entityBoxH, THEME);
        if (minecraft != null && minecraft.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                    g,
                    entityBoxX + 2, entityBoxY + 2,
                    entityBoxX + entityBoxW - 2, entityBoxY + entityBoxH - 2,
                    21, 0.0625f,
                    (float) mouseX, (float) mouseY,
                    minecraft.player);
        }

        // 4 Armor slots with vanilla silhouette sprites (zero text letters!)
        appeng.menu.SlotSemantic[] sems = {
                MnemosyneSlotSemantics.ARMOR_HELMET,
                MnemosyneSlotSemantics.ARMOR_CHEST,
                MnemosyneSlotSemantics.ARMOR_LEGS,
                MnemosyneSlotSemantics.ARMOR_BOOTS
        };
        for (int i = 0; i < 4; i++) {
            for (Slot s : menu.getSlots(sems[i])) {
                if (s.x <= -1000)
                    continue;
                int sx = offsetX + s.x - 1;
                int sy = topPos + s.y - 1;
                MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
                if (!s.hasItem()) {
                    drawBlockAtlasSprite(g, ARMOR_EMPTY_SPRITES[i], sx + 1, sy + 1);
                }
            }
        }
        // Offhand slot with vanilla shield silhouette
        for (Slot s : menu.getSlots(MnemosyneSlotSemantics.OFFHAND)) {
            if (s.x <= -1000)
                continue;
            int sx = offsetX + s.x - 1;
            int sy = topPos + s.y - 1;
            MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
            if (!s.hasItem()) {
                drawBlockAtlasSprite(g, InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD, sx + 1, sy + 1);
            }
        }
        // Trash slot with AE2 Icon.BACKGROUND_TRASH
        for (Slot s : menu.getSlots(MnemosyneSlotSemantics.TRASH)) {
            if (s.x <= -1000)
                continue;
            int sx = offsetX + s.x - 1;
            int sy = topPos + s.y - 1;
            MultiblockGuiDraw.drawSlotRecess(g, sx, sy, 0xFF7D3B47, 0xFFEBC8CE, 0xFFC79CA6);
            if (!s.hasItem()) {
                Icon.BACKGROUND_TRASH.getBlitter().dest(sx + 1, sy + 1).blit(g);
            }
            if (MultiblockGuiDraw.isInside(mouseX, mouseY, sx, sy, 18, 18) && !s.hasItem()) {
                deferredTooltip.add(
                        Component.translatable("gui.sakuramemorial.mnemosyne.trash_slot")
                                .withStyle(ChatFormatting.RED));
            }
        }
    }

    private void drawBlockAtlasSprite(GuiGraphics g, ResourceLocation spriteLoc, int x, int y) {
        if (minecraft == null)
            return;
        TextureAtlasSprite sprite = minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(spriteLoc);
        g.blit(x, y, 0, 16, 16, sprite);
    }

    private void drawSemanticSlotRecesses(GuiGraphics g, int ox, int oy, appeng.menu.SlotSemantic sem) {
        for (Slot s : menu.getSlots(sem)) {
            if (s.x > -1000 && s.isActive()) {
                MultiblockGuiDraw.drawSlotRecess(g, ox + s.x - 1, oy + s.y - 1, THEME);
            }
        }
    }

    // ==================== Graphical Button Helpers (Zero Text Clutter!)
    // ====================

    private static void drawIconBtn(GuiGraphics g, int x, int y, int w, int h, Icon icon, boolean hovered,
            boolean active, int accent) {
        int border = active ? accent : (hovered ? 0xFF4A74A8 : 0xFF6B85AA);
        int top = active ? 0xFFD9ECFF : (hovered ? 0xFFE6F0FA : 0xFFC9D9EC);
        int bot = active ? 0xFFBDDDFC : (hovered ? 0xFFD2E2F5 : 0xFFB0C4DC);
        g.fill(x, y, x + w, y + h, border);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, top, bot);
        if (active) {
            g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, accent);
        }
        int ix = x + (w - icon.width) / 2;
        int iy = y + (h - icon.height) / 2;
        icon.getBlitter().dest(ix, iy).blit(g);
    }

    private static void drawDarkIconBtn(GuiGraphics g, int x, int y, int w, int h, Icon icon, boolean hovered,
            boolean active, int accent) {
        int border = active ? accent : (hovered ? 0xFF6BA8E8 : 0xFF4B6891);
        int top = active ? 0xFF284870 : (hovered ? 0xFF2E4B70 : 0xFF1F324D);
        int bot = active ? 0xFF1A3252 : (hovered ? 0xFF223A59 : 0xFF16253A);
        g.fill(x, y, x + w, y + h, border);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, top, bot);
        int ix = x + (w - icon.width) / 2;
        int iy = y + (h - icon.height) / 2;
        icon.getBlitter().dest(ix, iy).blit(g);
    }

    private static void drawItemBtn(GuiGraphics g, int x, int y, int w, int h, ItemStack item, boolean hovered,
            boolean active, int accent) {
        int border = active ? accent : (hovered ? 0xFF4A74A8 : 0xFF6B85AA);
        int top = active ? 0xFFD9ECFF : (hovered ? 0xFFE6F0FA : 0xFFC9D9EC);
        int bot = active ? 0xFFBDDDFC : (hovered ? 0xFFD2E2F5 : 0xFFB0C4DC);
        g.fill(x, y, x + w, y + h, border);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, top, bot);
        if (active) {
            g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, accent);
        }
        float sc = Math.min((w - 2) / 16.0f, (h - 2) / 16.0f);
        sc = Math.min(sc, 0.82f);
        int px = Math.round(16 * sc);
        g.pose().pushPose();
        g.pose().translate(x + (w - px) / 2.0f, y + (h - px) / 2.0f, 0);
        g.pose().scale(sc, sc, 1.0f);
        g.renderFakeItem(item, 0, 0);
        g.pose().popPose();
    }

    private static void drawPixelArrowRight(GuiGraphics g, int x, int y, int color) {
        g.fill(x, y + 3, x + 8, y + 5, color);
        g.fill(x + 6, y + 1, x + 8, y + 7, color);
        g.fill(x + 8, y + 2, x + 10, y + 6, color);
        g.fill(x + 10, y + 3, x + 11, y + 5, color);
    }

    // ==================== Active Tab Work Panels ====================

    private void drawWorkPanel(GuiGraphics g, int offsetX, int bottomY, int mouseX, int mouseY) {
        int wx = offsetX + workLeftRel();
        int wy = bottomY + 3;
        int ww = workWidth();
        int wh = 90;
        MultiblockGuiDraw.drawLightCard(g, wx, wy, ww, wh, 0xFF6B89B5, 0xFF4CA3D6);

        int tab = menu.getActiveTab();
        switch (tab) {
            case MnemosyneLecternMenu.TAB_CRAFTING -> drawCraftingWork(g, wx, ww, bottomY, mouseX, mouseY);
            case MnemosyneLecternMenu.TAB_PATTERN_ENC -> drawPatternEncodingWork(g, wx, ww, bottomY, mouseX, mouseY);
            case MnemosyneLecternMenu.TAB_CELL_WORKBENCH -> drawCellWorkbenchWork(g, wx, ww, bottomY, mouseX, mouseY);
            case MnemosyneLecternMenu.TAB_REQUEST_MGR -> drawManagerWork(g, wx, ww, bottomY, false, mouseX, mouseY);
            case MnemosyneLecternMenu.TAB_QUANTUM_MGR -> drawManagerWork(g, wx, ww, bottomY, true, mouseX, mouseY);
            case MnemosyneLecternMenu.TAB_STONECUTTER -> drawStonecutterWork(g, wx, ww, bottomY, mouseX, mouseY);
            case MnemosyneLecternMenu.TAB_SMITHING -> drawSmithingWork(g, wx, ww, bottomY);
            case MnemosyneLecternMenu.TAB_ANVIL -> drawAnvilWork(g, wx, ww, bottomY);
            case MnemosyneLecternMenu.TAB_GRINDSTONE -> drawGrindstoneWork(g, wx, ww, bottomY);
            case MnemosyneLecternMenu.TAB_LOOM -> drawLoomWork(g, wx, ww, bottomY, mouseX, mouseY);
            case MnemosyneLecternMenu.TAB_CARTOGRAPHY -> drawCartographyWork(g, wx, ww, bottomY);
            case MnemosyneLecternMenu.TAB_ENCHANTING -> drawEnchantingWork(g, wx, ww, bottomY, mouseX, mouseY);
            case MnemosyneLecternMenu.TAB_SETTINGS -> drawSettingsWork(g, wx, ww, bottomY, mouseX, mouseY);
            default -> {
            }
        }
    }

    // ---- Tab 0: Crafting (Graphical Clear-to-ME / Clear-to-Inv Buttons & Drawn
    // Arrow) ----
    private void drawCraftingWork(GuiGraphics g, int wx, int ww, int bottomY, int mx, int my) {
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.CRAFT_GRID);
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.CRAFT_RESULT);

        int cx = wx + Math.max(6, (ww - 122) / 2);
        drawPixelArrowRight(g, cx + 68, bottomY + 43, 0xFF3E6394);

        int bx = cx + 58;
        boolean hMe = MultiblockGuiDraw.isInside(mx, my, bx, bottomY + 21, 16, 16);
        boolean hInv = MultiblockGuiDraw.isInside(mx, my, bx, bottomY + 57, 16, 16);
        drawIconBtn(g, bx, bottomY + 21, 16, 16, Icon.S_CLEAR, hMe, false, 0xFF4CA3D6);
        drawItemBtn(g, bx, bottomY + 57, 16, 16, CHEST_ICON, hInv, false, 0xFF6B89B5);
        if (hMe)
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.clear_grid.me")
                    .withStyle(ChatFormatting.AQUA));
        if (hInv)
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.clear_grid.inventory")
                    .withStyle(ChatFormatting.WHITE));
    }

    // ---- Tab 1: 4-Mode Pattern Encoding (Auto-Pull ME Blank Patterns + Graphical
    // Icons!) ----
    private void drawPatternEncodingWork(GuiGraphics g, int wx, int ww, int bottomY, int mx, int my) {
        var st = menu.getClientState();
        int mode = menu.getPatternMode();

        // Top-left: 4 graphical pattern mode buttons (item icons instead of text!)
        for (int i = 0; i < 4; i++) {
            int bx = wx + 4 + i * 18;
            int by = bottomY + 5;
            boolean hov = MultiblockGuiDraw.isInside(mx, my, bx, by, 16, 14);
            drawItemBtn(g, bx, by, 16, 14, PAT_MODE_ICONS[i], hov, mode == i, 0xFF4CA3D6);
            if (hov)
                deferredTooltip.add(Component.translatable(PAT_MODE_TIP_KEYS[i])
                        .withStyle(mode == i ? ChatFormatting.AQUA : ChatFormatting.WHITE));
        }

        // Top-right: 4 graphical AE2 small-icon controls (Sub, FlSub, Clear, Cycle)
        int rx = wx + ww - 68;
        int ry = bottomY + 5;
        boolean hSub = MultiblockGuiDraw.isInside(mx, my, rx, ry, 15, 14);
        boolean hFSub = MultiblockGuiDraw.isInside(mx, my, rx + 17, ry, 15, 14);
        boolean hClr = MultiblockGuiDraw.isInside(mx, my, rx + 34, ry, 15, 14);
        boolean hCyc = MultiblockGuiDraw.isInside(mx, my, rx + 51, ry, 15, 14);

        drawIconBtn(g, rx, ry, 15, 14,
                menu.isPatternSubstitute() ? Icon.S_SUBSTITUTION_ENABLED : Icon.S_SUBSTITUTION_DISABLED,
                hSub, menu.isPatternSubstitute(), 0xFF3E9C66);
        drawIconBtn(g, rx + 17, ry, 15, 14,
                menu.isPatternSubstituteFluids() ? Icon.S_FLUID_SUBSTITUTION_ENABLED
                        : Icon.S_FLUID_SUBSTITUTION_DISABLED,
                hFSub, menu.isPatternSubstituteFluids(), 0xFF3E9C66);
        drawIconBtn(g, rx + 34, ry, 15, 14, Icon.S_CLEAR, hClr, false, 0xFFD9534F);
        drawIconBtn(g, rx + 51, ry, 15, 14, Icon.S_CYCLE, hCyc, false, 0xFFD49A4A);

        if (hSub)
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.pattern.substitutions",
                    Component.translatable(menu.isPatternSubstitute()
                            ? "gui.sakuramemorial.state.on"
                            : "gui.sakuramemorial.state.off")));
        if (hFSub)
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.pattern.fluid_substitutions",
                    Component.translatable(menu.isPatternSubstituteFluids()
                            ? "gui.sakuramemorial.state.on"
                            : "gui.sakuramemorial.state.off")));
        if (hClr)
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.pattern.clear_grid"));
        if (hCyc)
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.pattern.cycle_output"));

        // Ghost inputs & outputs
        List<ItemStack> ins = st != null ? st.patternInputStacks() : List.of();
        List<ItemStack> outs = st != null ? st.patternOutputStacks() : List.of();
        boolean isProcessing = (mode == MnemosyneLecternMenu.PAT_MODE_PROCESSING);

        for (GhostTarget gt : getPatternGhostTargets()) {
            if (gt.targetKind != 0 && gt.targetKind != 1)
                continue;
            Rect2i r = gt.area;
            MultiblockGuiDraw.drawSlotRecess(g, r.getX(), r.getY(), THEME);
            List<ItemStack> src = gt.targetKind == 0 ? ins : outs;
            ItemStack disp = gt.slotIndex < src.size() ? src.get(gt.slotIndex) : ItemStack.EMPTY;
            if (!disp.isEmpty()) {
                renderGenericDisplayInSlot(g, disp, r.getX() + 1, r.getY() + 1);
            }
            if (MultiblockGuiDraw.isInside(mx, my, r.getX(), r.getY(), r.getWidth(), r.getHeight())) {
                g.fill(r.getX() + 1, r.getY() + 1, r.getX() + 17, r.getY() + 17, 0x55FFFFFF);
                if (!disp.isEmpty()) {
                    addGenericTooltip(disp, isProcessing
                            ? Component.translatable("gui.sakuramemorial.pattern.slot_hint_processing").getString()
                            : Component.translatable("gui.sakuramemorial.pattern.slot_hint_normal").getString());
                } else {
                    deferredTooltip.add(Component.translatable(
                                    gt.targetKind == 0
                                            ? "gui.sakuramemorial.mnemosyne.pattern.input_slot"
                                            : "gui.sakuramemorial.mnemosyne.pattern.output_slot",
                                    gt.slotIndex + 1)
                            .withStyle(ChatFormatting.GRAY));
                }
            }
        }

        // Scrollbars for 81-slot Processing Input grid & 27-slot Processing Output grid
        if (isProcessing) {
            int[] procLayout = computeProcessingLayout(ww);
            int inCols = procLayout[0];
            int outCols = procLayout[1];
            int inTotalRows = (MnemosyneLecternMenu.PATTERN_INPUT_SLOTS + inCols - 1) / inCols;
            int outTotalRows = (MnemosyneLecternMenu.PATTERN_OUTPUT_SLOTS + outCols - 1) / outCols;
            int gx = wx + 5;
            int gy = bottomY + 21;
            int inBarX = gx + inCols * 18 + 1;
            MultiblockGuiDraw.drawScrollbar(g, inBarX, gy, 54, inTotalRows, 3, patInScroll,
                    0xFF7B96BA, 0xFF426799, 0xFF284369);
            int outX = inBarX + 6;
            int outBarX = outX + outCols * 18 + 1;
            MultiblockGuiDraw.drawScrollbar(g, outBarX, gy, 54, outTotalRows, 3, patOutScroll,
                    0xFF7B96BA, 0xFF426799, 0xFF284369);
        }

        // Blank Pattern slot (with automatic ME Blank Pattern stock counter just like
        // vanilla AE2!)
        long meBlanks = st != null ? st.meBlankPatternCount() : 0L;
        for (Slot s : menu.getSlots(MnemosyneSlotSemantics.PATTERN_BLANK)) {
            int sx = leftPos + s.x - 1;
            int sy = topPos + s.y - 1;
            MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
            if (!s.hasItem()) {
                if (meBlanks > 0L) {
                    g.renderFakeItem(AEItems.BLANK_PATTERN.stack(), sx + 1, sy + 1);
                } else {
                    Icon.BACKGROUND_BLANK_PATTERN.getBlitter().dest(sx + 1, sy + 1).blit(g);
                }
                String cntStr = formatCompactCount(meBlanks);
                int cntW = Math.round(font.width(cntStr) * 0.56f);
                MultiblockGuiDraw.drawScaled(g, font, cntStr, sx + 17 - cntW, sy + 11, 0.56f,
                        meBlanks > 0L ? 0xFF7BFF9F : 0xFFFF7A7A, true);
                if (MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18)) {
                    String tipCount = com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper
                            .isInfiniteAmount(meBlanks)
                                    ? "∞"
                                    : Long.toString(meBlanks);
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.pattern.blank_in_me",
                                    tipCount)
                            .withStyle(meBlanks > 0L ? ChatFormatting.GREEN : ChatFormatting.RED));
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.pattern.blank_auto_pull")
                            .withStyle(ChatFormatting.GRAY));
                }
            }
        }
        // Encoded Pattern slot with watermark
        for (Slot s : menu.getSlots(MnemosyneSlotSemantics.PATTERN_ENCODED)) {
            int sx = leftPos + s.x - 1;
            int sy = topPos + s.y - 1;
            MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
            if (!s.hasItem()) {
                Icon.BACKGROUND_ENCODED_PATTERN.getBlitter().dest(sx + 1, sy + 1).blit(g);
            }
        }

        // Graphical Encode Arrow Button right between Blank & Encoded
        int encX = wx + ww - 23;
        int encY = bottomY + 41;
        boolean hEnc = MultiblockGuiDraw.isInside(mx, my, encX, encY, 18, 14);
        drawIconBtn(g, encX, encY, 18, 14, Icon.S_ARROW_DOWN, hEnc, meBlanks > 0L, 0xFF4CA3D6);
        if (hEnc) {
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.pattern.encode_tip")
                    .withStyle(ChatFormatting.AQUA));
        }

        // Quick Upload graphical block-icon buttons at bottom of encoding panel
        int upY = bottomY + 76;
        boolean canW = st != null && st.canUploadWonderland();
        boolean canP = st != null && st.canUploadPantheon();
        boolean canQ = st != null && st.canUploadQuantum();
        drawUploadIconBtn(g, wx + 4, upY, new ItemStack(ModBlocks.SAKURA_WONDERLAND_CORE.get()),
                canW, mx, my,
                Component.translatable("gui.sakuramemorial.mnemosyne.pattern.encode_upload_wonderland").getString());
        drawUploadIconBtn(g, wx + 25, upY, new ItemStack(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get()),
                canP, mx, my,
                Component.translatable("gui.sakuramemorial.mnemosyne.pattern.encode_upload_pantheon").getString());
        ItemStack quantumIcon = MnemosyneUnitKind.QUANTUM_CRAFTER.isRegistered()
                ? new ItemStack(MnemosyneUnitKind.QUANTUM_CRAFTER.getBlock())
                : resolveItemStack("advanced_ae:quantum_crafter", Items.CRAFTER);
        drawUploadIconBtn(g, wx + 46, upY, quantumIcon,
                canQ, mx, my,
                Component.translatable("gui.sakuramemorial.mnemosyne.pattern.encode_upload_quantum").getString());

        // Addon Pattern Converter buttons (AdvancedAE, AE2CS, AE2LT, Useless Mod
        // [wireless only])
        int convX = wx + 70;
        if (com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.isAdvancedAeLoaded()) {
            drawUploadIconBtn(g, convX, upY, resolveItemStack("advanced_ae:adv_pattern_encoder", Items.PAPER),
                    true, mx, my, Component.translatable("gui.sakuramemorial.lectern.conv.adv_ae").getString());
            convX += 20;
        }
        if (com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.isAe2csLoaded()) {
            drawUploadIconBtn(g, convX, upY, resolveItemStack("ae2cs:resonating_pattern_converter", Items.PAPER),
                    true, mx, my, Component.translatable("gui.sakuramemorial.lectern.conv.ae2cs").getString());
            convX += 20;
        }
        if (com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.isAe2ltLoaded()) {
            drawUploadIconBtn(g, convX, upY, resolveItemStack("ae2lt:overload_pattern_encoder", Items.PAPER),
                    true, mx, my, Component.translatable("gui.sakuramemorial.lectern.conv.ae2lt").getString());
            convX += 20;
        }
        if (com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.isUselessModLoaded()
                && menu.isWireless()) {
            drawUploadIconBtn(g, convX, upY, resolveItemStack("useless_mod:omniversal_pattern_converter", Items.PAPER),
                    true, mx, my, Component.translatable("gui.sakuramemorial.lectern.conv.useless").getString());
        }

        // Right-side Processing Pattern whole-recipe scaling dock (×2..×100 / ÷2..÷100)
        if (isProcessing) {
            drawPatternScaleDock(g, bottomY, ins, outs, mx, my);
        }
    }

    private int patScaleDockX() {
        return Math.min(leftPos + imageWidth + 2, Math.max(4, this.width - PAT_SCALE_DOCK_W - 2));
    }

    private int patScaleDockY(int bottomY) {
        return bottomY + 1;
    }

    private static long extractDisplayAmount(ItemStack disp) {
        if (disp == null || disp.isEmpty())
            return 0L;
        GenericStack gs = GenericStack.unwrapItemStack(disp);
        return gs != null ? Math.max(0L, gs.amount()) : Math.max(0L, disp.getCount());
    }

    private static boolean hasAnyPatternEntry(List<ItemStack> ins, List<ItemStack> outs) {
        for (ItemStack s : ins) {
            if (extractDisplayAmount(s) > 0L)
                return true;
        }
        for (ItemStack s : outs) {
            if (extractDisplayAmount(s) > 0L)
                return true;
        }
        return false;
    }

    private static boolean canMultiplyAll(List<ItemStack> ins, List<ItemStack> outs, int factor) {
        boolean any = false;
        long maxAllowed = Long.MAX_VALUE / factor;
        for (ItemStack s : ins) {
            long amt = extractDisplayAmount(s);
            if (amt > 0L) {
                any = true;
                if (amt > maxAllowed)
                    return false;
            }
        }
        for (ItemStack s : outs) {
            long amt = extractDisplayAmount(s);
            if (amt > 0L) {
                any = true;
                if (amt > maxAllowed)
                    return false;
            }
        }
        return any;
    }

    private static boolean canDivideAllExact(List<ItemStack> ins, List<ItemStack> outs, int factor) {
        boolean any = false;
        for (ItemStack s : ins) {
            long amt = extractDisplayAmount(s);
            if (amt > 0L) {
                any = true;
                if (amt < factor || amt % factor != 0L)
                    return false;
            }
        }
        for (ItemStack s : outs) {
            long amt = extractDisplayAmount(s);
            if (amt > 0L) {
                any = true;
                if (amt < factor || amt % factor != 0L)
                    return false;
            }
        }
        return any;
    }

    private void drawPatternScaleDock(
            GuiGraphics g, int bottomY, List<ItemStack> ins, List<ItemStack> outs, int mx, int my) {
        int dx = patScaleDockX();
        int dy = patScaleDockY(bottomY);
        MultiblockGuiDraw.drawThemedPanel(g, dx, dy, PAT_SCALE_DOCK_W, PAT_SCALE_DOCK_H, THEME);

        boolean hasAny = hasAnyPatternEntry(ins, outs);
        int btnW = 29;
        int btnH = 10;
        int rowPitch = 11;
        int mulX = dx + 3;
        int divX = dx + 34;

        for (int i = 0; i < PAT_SCALE_FACTORS.length; i++) {
            int f = PAT_SCALE_FACTORS[i];
            int ry = dy + 3 + i * rowPitch;

            boolean canMul = hasAny && canMultiplyAll(ins, outs, f);
            boolean hovMul = MultiblockGuiDraw.isInside(mx, my, mulX, ry, btnW, btnH);
            drawScaleMiniBtn(g, mulX, ry, btnW, btnH, "×" + f, hovMul, canMul, 0xFF4CA3D6);
            if (hovMul) {
                deferredTooltip.add(Component.translatable("gui.sakuramemorial.pattern.scale_mul", f)
                        .withStyle(canMul ? ChatFormatting.AQUA : ChatFormatting.GRAY));
            }

            boolean canDivExact = hasAny && canDivideAllExact(ins, outs, f);
            boolean hovDiv = MultiblockGuiDraw.isInside(mx, my, divX, ry, btnW, btnH);
            drawScaleMiniBtn(g, divX, ry, btnW, btnH, "÷" + f, hovDiv, canDivExact, 0xFFD46A8E);
            if (hovDiv) {
                if (!hasAny) {
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.pattern.scale_div_exact", f)
                            .withStyle(ChatFormatting.GRAY));
                } else if (canDivExact) {
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.pattern.scale_div_exact", f)
                            .withStyle(ChatFormatting.LIGHT_PURPLE));
                } else {
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.pattern.scale_div_inexact", f)
                            .withStyle(ChatFormatting.GOLD));
                }
            }
        }
    }

    private void drawScaleMiniBtn(
            GuiGraphics g, int x, int y, int w, int h, String label, boolean hovered, boolean enabled, int accent) {
        int border = enabled ? (hovered ? accent : 0xFF6B85AA) : (hovered ? 0xFF8B99AD : 0xFF8FA2B8);
        int top = enabled ? (hovered ? 0xFFE6F0FA : 0xFFD6E4F5) : (hovered ? 0xFFD6DEE8 : 0xFFC5D0DE);
        int bot = enabled ? (hovered ? 0xFFCCDFF2 : 0xFFBDD0E8) : (hovered ? 0xFFC3CDDA : 0xFFB4C0CF);
        int txt = enabled ? THEME.textDark() : 0xFF6E7F96;
        g.fill(x, y, x + w, y + h, border);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, top, bot);
        if (enabled && hovered) {
            g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, accent);
        }
        MultiblockGuiDraw.drawCenteredScaled(g, font, label, x, y, w, h, 0.72F, txt, false);
    }

    private void drawUploadIconBtn(GuiGraphics g, int x, int y, ItemStack icon, boolean avail, int mx, int my,
            String tip) {
        boolean hov = MultiblockGuiDraw.isInside(mx, my, x, y, 18, 15);
        drawItemBtn(g, x, y, 18, 15, icon, hov, avail, avail ? 0xFF3E9C66 : 0xFF7B8CA3);
        g.fill(x + 14, y + 2, x + 17, y + 5, avail ? 0xFF3ED472 : 0xFF7A8899);
        if (hov) {
            deferredTooltip.add(Component.literal(tip).withStyle(avail ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        }
    }

    // ---- Tab 2: Full-Height Pattern Access (Shows Encoded Outputs! Shift = Raw
    // Pattern!) ----
    private void drawPatternAccessFullHeight(GuiGraphics g, int ox, int oy, int maxBottomY, int mx, int my) {
        int px = ox + 8;
        int py = oy + HEADER_H + 1;
        int pw = imageWidth - 16;
        int ph = maxBottomY - py;
        MultiblockGuiDraw.drawScreenWell(g, px, py, pw, ph, THEME);

        if (!menu.getLinkStatus().connected()) {
            Component msg = menu.getLinkStatus().statusDescription();
            String s = msg != null
                    ? msg.getString()
                    : Component.translatable("gui.sakuramemorial.mnemosyne.network_offline").getString();
            MultiblockGuiDraw.drawCenteredScaled(g, font, s, px, py, pw, ph, 0.9f, 0xFFFF8888, true);
            return;
        }

        // Top control bar: AE2 native Show-Mode Icon button (no text box!)
        int showMode = Math.max(0, Math.min(2, menu.getClientPatternShowMode()));
        Icon showIcon = switch (showMode) {
            case 1 -> Icon.PATTERN_TERMINAL_NOT_FULL;
            case 2 -> Icon.PATTERN_TERMINAL_ALL;
            default -> Icon.PATTERN_TERMINAL_VISIBLE;
        };
        boolean hMode = MultiblockGuiDraw.isInside(mx, my, px + 4, py + 2, 18, 16);
        drawDarkIconBtn(g, px + 4, py + 2, 18, 16, showIcon, hMode, true, 0xFF4CA3D6);
        if (hMode)
            deferredTooltip.add(Component.translatable(SHOW_MODE_TIP_KEYS[showMode]).withStyle(ChatFormatting.AQUA));

        boolean isPantheonTab = menu.getActiveTab() == MnemosyneLecternMenu.TAB_PANTHEON_MGR;
        int countLabelX = px + 26;
        if (isPantheonTab) {
            int fx = px + 25;
            int fy = py + 2;
            int fw = 64;
            int fh = 16;
            boolean hFilter = MultiblockGuiDraw.isInside(mx, my, fx, fy, fw, fh);
            int accent = pantheonFilterMode == 0 ? 0xFF4CA3D6 : (pantheonFilterMode == 1 ? 0xFF9E7BFF : 0xFFE6A24C);
            g.fill(fx, fy, fx + fw, fy + fh, hFilter ? accent : 0xFF3E5678);
            g.fill(fx + 1, fy + 1, fx + fw - 1, fy + fh - 1, hFilter ? 0xFF283D5C : 0xFF1A293D);
            String fLbl = Component.translatable(PANTHEON_FILTER_KEYS[pantheonFilterMode]).getString();
            MultiblockGuiDraw.drawCenteredScaled(g, font, fLbl, fx + 2, fy + 1, fw - 4, fh - 2, 0.72f, 0xFFEAF4FF, true);
            if (hFilter) {
                deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.pantheon_filter.tip")
                        .withStyle(ChatFormatting.AQUA));
            }
            countLabelX = px + 94;
        }

        String query = repo.getSearchString() == null ? "" : repo.getSearchString().trim().toLowerCase(Locale.ROOT);
        List<MnemosynePayloads.PatternProviderView> filtered = getFilteredPatternProviders(query);
        MultiblockGuiDraw.drawScaled(g, font, filtered.size() + (query.isEmpty() ? "" : " · " + query),
                countLabelX, py + 6, 0.76f, 0xFFB8D4F5, true);

        int colsPerRow = Math.max(9, activeWidth.cols());
        List<PatAccessRow> visualRows = buildPatternAccessRows(filtered, colsPerRow);

        int listTop = py + 20;
        int listH = ph - 23;
        int rowH = 19;
        int visibleRows = Math.max(1, listH / rowH);
        int maxScroll = Math.max(0, visualRows.size() - visibleRows);
        patAccessScroll = Mth.clamp(patAccessScroll, 0, maxScroll);

        for (int r = 0; r < visibleRows; r++) {
            int idx = patAccessScroll + r;
            if (idx >= visualRows.size())
                break;
            PatAccessRow row = visualRows.get(idx);
            int ry = listTop + r * rowH;

            if (row.isHeader) {
                g.fill(px + 3, ry, px + pw - 9, ry + rowH - 1, 0xFF23344D);
                g.renderFakeItem(row.provider.icon(), px + 5, ry + 1);
                String name = MultiblockGuiDraw.truncPx(font, row.provider.name(), pw - 52);
                MultiblockGuiDraw.drawScaled(g, font, name, px + 24, ry + 5, 0.78f, 0xFFEAF4FF, true);
                // Graphical Compass highlight-in-world button (instead of "Loc" text!)
                int hbx = px + pw - 28;
                boolean hHi = MultiblockGuiDraw.isInside(mx, my, hbx, ry + 1, 16, 16);
                drawItemBtn(g, hbx, ry + 1, 16, 16, COMPASS_ICON, hHi, false, 0xFFE5B94C);
                if (hHi) {
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.highlight_in_world",
                            row.provider.pos().toShortString()).withStyle(ChatFormatting.GOLD));
                }
            } else {
                int startSlot = row.slotOffset;
                int count = Math.min(colsPerRow, row.provider.totalSlots() - startSlot);
                boolean isPantheonMgr = menu.getActiveTab() == MnemosyneLecternMenu.TAB_PANTHEON_MGR;
                for (int c = 0; c < count; c++) {
                    int sIdx = startSlot + c;
                    int sx = px + 4 + c * 18;
                    int sy = ry;
                    MultiblockGuiDraw.drawSlotRecess(g, sx, sy, 0xFF1A293D, 0xFF4F6B91, 0xFF2A3E59);
                    ItemStack pat = sIdx < row.provider.slots().size() ? row.provider.slots().get(sIdx)
                            : ItemStack.EMPTY;
                    if (!pat.isEmpty()) {
                        if (isPantheonMgr) {
                            g.renderFakeItem(pat, sx + 1, sy + 1);
                            g.renderItemDecorations(font, pat, sx + 1, sy + 1);
                        } else {
                            renderPatternOrOutputInSlot(g, pat, sx + 1, sy + 1);
                        }
                    }
                    if (MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18)) {
                        g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x55FFFFFF);
                        if (!pat.isEmpty()) {
                            deferredTooltip.addAll(getTooltipFromItem(minecraft, pat));
                        } else {
                            deferredTooltip.add(Component.translatable(
                                    isPantheonMgr
                                            ? "gui.sakuramemorial.mnemosyne.empty_pantheon_slot"
                                            : "gui.sakuramemorial.mnemosyne.empty_pattern_slot",
                                    sIdx + 1).withStyle(ChatFormatting.GRAY));
                        }
                    }
                }
            }
        }
        MultiblockGuiDraw.drawScrollbar(g, px + pw - 6, listTop, listH, visualRows.size(), visibleRows, patAccessScroll,
                0xFF162233, 0xFF60A8E8, 0xFF3976B5);
    }

    /**
     * Renders an encoded pattern's crafted output icon (matching vanilla AE2
     * Pattern Access Terminal
     * and Sakura Memorial Pattern Provider); holding Shift reveals the raw encoded
     * pattern item.
     */
    private void renderPatternOrOutputInSlot(GuiGraphics g, ItemStack pat, int x, int y) {
        if (!hasShiftDown() && pat.getItem() instanceof EncodedPatternItem<?> encodedPattern) {
            ItemStack out = encodedPattern.getOutput(pat);
            if (!out.isEmpty()) {
                g.renderFakeItem(out, x, y);
                g.renderItemDecorations(font, out, x, y);
                return;
            }
            if (minecraft != null && minecraft.level != null) {
                IPatternDetails details = PatternDetailsHelper.decodePattern(pat, minecraft.level);
                if (details != null && details.getPrimaryOutput() != null
                        && details.getPrimaryOutput().what() != null) {
                    GenericStack primary = details.getPrimaryOutput();
                    AEKeyRendering.drawInGui(minecraft, g, x, y, primary.what());
                    if (primary.amount() > 1L) {
                        String amt = primary.what().formatAmount(primary.amount(), AmountFormat.SLOT);
                        MultiblockGuiDraw.drawScaled(g, font, amt, x + 16 - Math.round(font.width(amt) * 0.55f), y + 10,
                                0.55f, 0xFFFFFFFF, true);
                    }
                    return;
                }
            }
        }
        g.renderFakeItem(pat, x, y);
        g.renderItemDecorations(font, pat, x, y);
    }

    // ---- Tab 3: Cell Workbench (Graphical AE2 Icons + 63-Slot Generic Partition)
    // ----
    private void drawCellWorkbenchWork(GuiGraphics g, int wx, int ww, int bottomY, int mx, int my) {
        var st = menu.getClientState();
        int bx = wx + 5;
        int by = bottomY + 5;
        boolean hPart = MultiblockGuiDraw.isInside(mx, my, bx, by, 16, 15);
        boolean hClr = MultiblockGuiDraw.isInside(mx, my, bx + 18, by, 16, 15);
        boolean hFuz = MultiblockGuiDraw.isInside(mx, my, bx + 36, by, 16, 15);
        boolean hCopy = MultiblockGuiDraw.isInside(mx, my, bx + 54, by, 16, 15);

        FuzzyMode fm = FuzzyMode
                .values()[st != null ? Math.max(0, Math.min(FuzzyMode.values().length - 1, st.cellFuzzyOrdinal())) : 0];
        boolean keepCopy = st != null && st.cellKeepCopyMode();
        Icon fuzzyIcon = switch (fm) {
            case PERCENT_99 -> Icon.FUZZY_PERCENT_99;
            case PERCENT_75 -> Icon.FUZZY_PERCENT_75;
            case PERCENT_50 -> Icon.FUZZY_PERCENT_50;
            case PERCENT_25 -> Icon.FUZZY_PERCENT_25;
            default -> Icon.FUZZY_IGNORE;
        };

        drawIconBtn(g, bx, by, 16, 15, Icon.STORAGE_FILTER_EXTRACTABLE_ONLY, hPart, false, 0xFF4CA3D6);
        drawIconBtn(g, bx + 18, by, 16, 15, Icon.S_CLEAR, hClr, false, 0xFFD9534F);
        drawIconBtn(g, bx + 36, by, 16, 15, fuzzyIcon, hFuz, false, 0xFF6B89B5);
        drawIconBtn(g, bx + 54, by, 16, 15, keepCopy ? Icon.COPY_MODE_ON : Icon.COPY_MODE_OFF, hCopy, keepCopy,
                0xFF3E9C66);

        if (hPart)
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.cell.partition_contents"));
        if (hClr)
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.cell.clear_filters"));
        if (hFuz)
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.cell.fuzzy_mode", fm.name()));
        if (hCopy)
            deferredTooltip.add(Component.translatable(keepCopy
                    ? "gui.sakuramemorial.mnemosyne.cell.copy_mode_keep"
                    : "gui.sakuramemorial.mnemosyne.cell.copy_mode_clear"));

        for (Slot s : menu.getSlots(MnemosyneSlotSemantics.CELL_WORKBENCH)) {
            if (s.x <= -1000)
                continue;
            int sx = leftPos + s.x - 1;
            int sy = topPos + s.y - 1;
            MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
            if (!s.hasItem())
                Icon.BACKGROUND_STORAGE_CELL.getBlitter().dest(sx + 1, sy + 1).blit(g);
        }
        // Always display all 5 Cell Upgrade slot recesses neatly in the 2-col × 3-row
        // block (active or dimmed placeholder!)
        int[][] upgOffsets = {
                { 25, 24 },
                { 6, 43 }, { 25, 43 },
                { 6, 62 }, { 25, 62 }
        };
        List<Slot> cellUpgs = menu.getSlots(MnemosyneSlotSemantics.CELL_UPGRADE);
        for (int i = 0; i < upgOffsets.length; i++) {
            Slot s = i < cellUpgs.size() ? cellUpgs.get(i) : null;
            boolean activeSlot = s != null && s.isActive() && s.x > -1000;
            int sx = wx + upgOffsets[i][0] - 1;
            int sy = bottomY + upgOffsets[i][1] - 1;
            if (activeSlot) {
                MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
                if (!s.hasItem()) {
                    Icon.BACKGROUND_UPGRADE.getBlitter().dest(sx + 1, sy + 1).blit(g);
                }
            } else {
                MultiblockGuiDraw.drawSlotRecess(g, sx, sy, 0xFF7B8FA8, 0xFFB8C6D8, 0xFF96A9C2);
                Icon.BACKGROUND_UPGRADE.getBlitter().dest(sx + 1, sy + 1).blit(g);
                if (MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18)) {
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.cell.upgrade_slot", i + 1)
                            .withStyle(ChatFormatting.GRAY));
                }
            }
        }

        List<ItemStack> cfg = st != null ? st.cellConfigStacks() : List.of();
        for (GhostTarget gt : getPatternGhostTargets()) {
            if (gt.targetKind != 2)
                continue;
            Rect2i r = gt.area;
            MultiblockGuiDraw.drawSlotRecess(g, r.getX(), r.getY(), THEME);
            ItemStack disp = gt.slotIndex < cfg.size() ? cfg.get(gt.slotIndex) : ItemStack.EMPTY;
            if (!disp.isEmpty()) {
                renderGenericDisplayInSlot(g, disp, r.getX() + 1, r.getY() + 1);
            }
            if (MultiblockGuiDraw.isInside(mx, my, r.getX(), r.getY(), r.getWidth(), r.getHeight())) {
                g.fill(r.getX() + 1, r.getY() + 1, r.getX() + 17, r.getY() + 17, 0x55FFFFFF);
                if (!disp.isEmpty()) {
                    addGenericTooltip(disp,
                            Component.translatable("gui.sakuramemorial.mnemosyne.cell.right_click_clear").getString());
                } else {
                    deferredTooltip.add(
                            Component.translatable("gui.sakuramemorial.mnemosyne.cell.filter_slot", gt.slotIndex + 1)
                                    .withStyle(ChatFormatting.GRAY));
                }
            }
        }
        int gridCols = getCellWorkbenchCols();
        int totalRows = (MnemosyneLecternMenu.CELL_CONFIG_SLOTS + gridCols - 1) / gridCols;
        MultiblockGuiDraw.drawScrollbar(g, wx + ww - 7, bottomY + 23, 54, totalRows, 3, cellWbScroll,
                0xFF7B96BA, 0xFF426799, 0xFF284369);
    }

    private record MgrVisualRow(MnemosynePayloads.ManagerUnitView unit, boolean isHeader, int slotOffset) {
    }

    private List<MgrVisualRow> buildManagerVisualRows(List<MnemosynePayloads.ManagerUnitView> units, int colsPerRow) {
        List<MgrVisualRow> rows = new ArrayList<>();
        for (var u : units) {
            rows.add(new MgrVisualRow(u, true, 0));
            int total = u.slots().size();
            for (int off = 0; off < total; off += colsPerRow) {
                rows.add(new MgrVisualRow(u, false, off));
            }
        }
        return rows;
    }

    // ---- Tabs 4 & 5: Request Manager & Quantum Crafter Manager ----
    private void drawManagerWork(GuiGraphics g, int wx, int ww, int bottomY, boolean quantum, int mx, int my) {
        boolean modLoaded = quantum ? AdvancedAeBridge.isLoaded() : MeRequesterBridge.isLoaded();
        if (!modLoaded) {
            String title = Component.translatable(quantum
                    ? "gui.sakuramemorial.mnemosyne.mgr.quantum_crafters"
                    : "gui.sakuramemorial.mnemosyne.mgr.auto_requesters").getString();
            MultiblockGuiDraw.drawScaled(g, font, title, wx + 5, bottomY + 6, 0.72f, THEME.textDark(), false);
            String msg = Component.translatable(quantum
                    ? "gui.sakuramemorial.mnemosyne.mod_not_installed_advanced_ae"
                    : "gui.sakuramemorial.mnemosyne.mod_not_installed_merequester").getString();
            MultiblockGuiDraw.drawCenteredScaled(g, font, msg,
                    wx + 8, bottomY + 30, ww - 16, 40, 0.76f, 0xFFB84A58, false);
            return;
        }

        List<MnemosynePayloads.ManagerUnitView> units = quantum ? menu.getClientQuantumUnits()
                : menu.getClientRequestUnits();
        String title = Component.translatable(quantum
                ? "gui.sakuramemorial.mnemosyne.mgr.quantum_crafters"
                : "gui.sakuramemorial.mnemosyne.mgr.auto_requesters").getString() + " [" + units.size() + "]";
        MultiblockGuiDraw.drawScaled(g, font, title, wx + 5, bottomY + 6, 0.72f, THEME.textDark(), false);

        if (units.isEmpty()) {
            MultiblockGuiDraw.drawCenteredScaled(g, font,
                    Component.translatable(quantum
                            ? "gui.sakuramemorial.mnemosyne.mgr.no_quantum_crafters"
                            : "gui.sakuramemorial.mnemosyne.mgr.no_requesters").getString(),
                    wx + 6, bottomY + 24, ww - 12, 48, 0.72f, 0xFF5A6E8C, false);
            return;
        }

        int listTop = bottomY + 16;
        boolean hasEditor = (editUnit != null && editSlotIdx >= 0 && editIsQuantum == quantum);
        int listH = hasEditor ? 54 : 72;
        int rowH = 18;
        int vis = Math.max(1, listH / rowH);
        int colsPerRow = Math.max(4, (ww - 20) / 18);
        List<MgrVisualRow> vRows = buildManagerVisualRows(units, colsPerRow);

        int curScroll = quantum ? qcMgrScroll : reqMgrScroll;
        int maxSc = Math.max(0, vRows.size() - vis);
        curScroll = Mth.clamp(curScroll, 0, maxSc);
        if (quantum)
            qcMgrScroll = curScroll;
        else
            reqMgrScroll = curScroll;

        for (int i = 0; i < vis; i++) {
            int idx = curScroll + i;
            if (idx >= vRows.size())
                break;
            MgrVisualRow vr = vRows.get(idx);
            var u = vr.unit();
            int ry = listTop + i * rowH;

            if (vr.isHeader()) {
                g.fill(wx + 4, ry + 1, wx + ww - 9, ry + rowH - 1, u.external() ? 0xFFB8CCE6 : 0xFFC5D8EE);
                String hdr = u.external()
                        ? Component.translatable("gui.sakuramemorial.mnemosyne.mgr.ext_prefix", u.name()).getString()
                        : u.name();
                MultiblockGuiDraw.drawScaled(g, font, MultiblockGuiDraw.truncPx(font, hdr, ww - 36),
                        wx + 6, ry + 5, 0.68f, THEME.textDark(), false);
                int hbx = wx + ww - 23;
                boolean hHi = MultiblockGuiDraw.isInside(mx, my, hbx, ry + 3, 12, 12);
                drawItemBtn(g, hbx, ry + 3, 12, 12, COMPASS_ICON, hHi, false, 0xFFD49A4A);
                if (hHi)
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.mgr.highlight_pos",
                            u.pos().toShortString()));
            } else {
                int count = Math.min(colsPerRow, u.slots().size() - vr.slotOffset());
                for (int c = 0; c < count; c++) {
                    var sv = u.slots().get(vr.slotOffset() + c);
                    int sx = wx + 5 + c * 18;
                    int sy = ry;
                    boolean sel = hasEditor && editUnit.pos().equals(u.pos()) && editSlotIdx == sv.index();
                    MultiblockGuiDraw.drawSlotRecess(g, sx, sy, sel ? 0xFFE5A93B : THEME.slotDark(), THEME.slotLight(),
                            THEME.slotBg());
                    if (!sv.displayStack().isEmpty()) {
                        if (quantum) {
                            renderPatternOrOutputInSlot(g, sv.displayStack(), sx + 1, sy + 1);
                        } else {
                            renderGenericDisplayInSlot(g, sv.displayStack(), sx + 1, sy + 1);
                        }
                    }
                    int dotCol = quantum
                            ? (sv.enabled() ? 0xFF3ED472 : 0xFF8899AA)
                            : REQ_STATUS_COLORS[Math.max(0,
                                    Math.min(REQ_STATUS_COLORS.length - 1, sv.statusOrFlags()))];
                    g.fill(sx + 13, sy + 1, sx + 17, sy + 5, dotCol);

                    if (MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18)) {
                        g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x44FFFFFF);
                        if (!sv.displayStack().isEmpty()) {
                            addGenericTooltip(sv.displayStack(), null);
                        } else {
                            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.mgr.empty_slot",
                                            sv.index() + 1)
                                    .withStyle(ChatFormatting.GRAY));
                        }
                        if (quantum) {
                            long resCnt = sv.inputReserves().stream().filter(r -> r.reserve() > 0L).count();
                            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.mgr.quantum_slot_info",
                                            Component.translatable(sv.enabled()
                                                    ? "gui.sakuramemorial.state.on"
                                                    : "gui.sakuramemorial.state.off"),
                                            sv.valueA() <= 0 ? "∞" : Long.toString(sv.valueA()),
                                            resCnt)
                                    .withStyle(ChatFormatting.AQUA));
                            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.mgr.quantum_slot_hint")
                                    .withStyle(ChatFormatting.DARK_GRAY));
                        } else {
                            Component stLbl = Component.translatable(REQ_STATUS_LABEL_KEYS[Math.max(0,
                                    Math.min(REQ_STATUS_LABEL_KEYS.length - 1, sv.statusOrFlags()))]);
                            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.mgr.req_slot_info",
                                            stLbl, sv.valueA(), sv.valueB())
                                    .withStyle(ChatFormatting.AQUA));
                            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.mgr.req_slot_hint")
                                    .withStyle(ChatFormatting.DARK_GRAY));
                        }
                    }
                }
            }
        }
        MultiblockGuiDraw.drawScrollbar(g, wx + ww - 7, listTop, listH, vRows.size(), vis, curScroll,
                0xFF7B96BA, 0xFF426799, 0xFF284369);

        if (hasEditor) {
            int ey = bottomY + 75;
            if (mgrValABox != null) {
                mgrValABox.setX(wx + 24);
                mgrValABox.setY(ey + 1);
                mgrValABox.setWidth(36);
            }
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable(quantum
                            ? "gui.sakuramemorial.mnemosyne.mgr.short_out"
                            : "gui.sakuramemorial.mnemosyne.mgr.short_thr").getString(),
                    wx + 5, ey + 3, 0.68f, THEME.textDark(), false);
            if (!quantum) {
                MultiblockGuiDraw.drawScaled(g, font,
                        Component.translatable("gui.sakuramemorial.mnemosyne.mgr.short_bat").getString(),
                        wx + 64, ey + 3, 0.68f, THEME.textDark(), false);
                if (mgrValBBox != null) {
                    mgrValBBox.setX(wx + 80);
                    mgrValBBox.setY(ey + 1);
                    mgrValBBox.setWidth(36);
                    mgrValBBox.visible = true;
                }
            } else {
                var reserves = getEditedQuantumReserves();
                if (editInputIdx >= reserves.size())
                    editInputIdx = 0;
                if (!reserves.isEmpty()) {
                    int ix = wx + 63;
                    boolean hPrev = MultiblockGuiDraw.isInside(mx, my, ix, ey, 10, 14);
                    boolean hNext = MultiblockGuiDraw.isInside(mx, my, ix + 28, ey, 10, 14);
                    MultiblockGuiDraw.drawLightButton(g, font, ix, ey, 10, 14, "<", hPrev, false, 0xFF4CA3D6,
                            THEME.textDark());
                    MultiblockGuiDraw.drawSlotRecess(g, ix + 10, ey - 1, THEME);
                    var curRes = reserves.get(editInputIdx);
                    renderGenericDisplayInSlot(g, curRes.displayStack(), ix + 11, ey);
                    if (MultiblockGuiDraw.isInside(mx, my, ix + 10, ey - 1, 18, 16)) {
                        addGenericTooltip(curRes.displayStack(),
                                Component.translatable("gui.sakuramemorial.mnemosyne.mgr.keep_ingredient",
                                        curRes.reserve()).getString());
                    }
                    MultiblockGuiDraw.drawLightButton(g, font, ix + 28, ey, 10, 14, ">", hNext, false, 0xFF4CA3D6,
                            THEME.textDark());
                    if (mgrValBBox != null) {
                        mgrValBBox.setX(ix + 40);
                        mgrValBBox.setY(ey + 1);
                        mgrValBBox.setWidth(Math.max(30, Math.min(44, wx + ww - 38 - (ix + 40))));
                        mgrValBBox.visible = true;
                    }
                } else if (mgrValBBox != null) {
                    mgrValBBox.visible = false;
                    if (mgrValBBox.isFocused())
                        mgrValBBox.setFocused(false);
                }
            }
            int ax = wx + ww - 36;
            boolean hEn = MultiblockGuiDraw.isInside(mx, my, ax, ey, 16, 14);
            boolean hAp = MultiblockGuiDraw.isInside(mx, my, ax + 18, ey, 16, 14);
            boolean curEn = isEditedSlotEnabled();
            drawIconBtn(g, ax, ey, 16, 14, curEn ? Icon.VALID : Icon.INVALID, hEn, curEn, 0xFF3E9C66);
            drawIconBtn(g, ax + 18, ey, 16, 14, Icon.ENTER, hAp, false, 0xFF4CA3D6);
            if (hEn)
                deferredTooltip.add(Component.translatable(curEn
                        ? "gui.sakuramemorial.mnemosyne.mgr.enabled_click_disable"
                        : "gui.sakuramemorial.mnemosyne.mgr.disabled_click_enable"));
            if (hAp)
                deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.mgr.apply_values"));
        }
    }

    // ---- Tab 6: Stonecutter ----
    private void drawStonecutterWork(GuiGraphics g, int wx, int ww, int bottomY, int mx, int my) {
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_IN);
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_OUT);

        var st = menu.getClientState();
        List<ItemStack> previews = st != null ? st.stonecutterPreviews() : List.of();
        int gx = wx + 28;
        int gy = bottomY + 12;
        int gw = ww - 62;
        int cols = Math.max(3, gw / 18);
        int rowsVis = 4;
        int totalRows = (previews.size() + cols - 1) / cols;
        stonecutScroll = Mth.clamp(stonecutScroll, 0, Math.max(0, totalRows - rowsVis));

        for (int r = 0; r < rowsVis; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = (stonecutScroll + r) * cols + c;
                if (idx >= previews.size())
                    break;
                int sx = gx + c * 18;
                int sy = gy + r * 18;
                boolean sel = idx == menu.getSelectedStonecutterIndex();
                boolean hov = MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18);
                MultiblockGuiDraw.drawSlotRecess(g, sx, sy, sel ? 0xFFE5A93B : THEME.slotDark(), THEME.slotLight(),
                        sel ? 0xFFD9C38F : THEME.slotBg());
                g.renderFakeItem(previews.get(idx), sx + 1, sy + 1);
                if (hov) {
                    deferredTooltip.addAll(getTooltipFromItem(minecraft, previews.get(idx)));
                }
            }
        }
        if (totalRows > rowsVis) {
            MultiblockGuiDraw.drawScrollbar(g, gx + cols * 18 + 2, gy, rowsVis * 18, totalRows, rowsVis, stonecutScroll,
                    0xFF7B96BA, 0xFF426799, 0xFF284369);
        }
    }

    // ---- Tab 7: Smithing ----
    private void drawSmithingWork(GuiGraphics g, int wx, int ww, int bottomY) {
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_IN);
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_OUT);
        int cx = wx + Math.max(6, (ww - 116) / 2);
        drawPixelArrowRight(g, cx + 68, bottomY + 43, 0xFF3E6394);
    }

    // ---- Tab 8: Anvil ----
    private void drawAnvilWork(GuiGraphics g, int wx, int ww, int bottomY) {
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_IN);
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_OUT);
        int cx = wx + Math.max(6, (ww - 112) / 2);
        MultiblockGuiDraw.drawScaled(g, font, "+", cx + 21, bottomY + 46, 1.0f, THEME.textDark(), false);
        drawPixelArrowRight(g, cx + 63, bottomY + 46, 0xFF3E6394);
        var st = menu.getClientState();
        if (st != null && st.anvilCost() > 0) {
            boolean enough = getPlayer().getAbilities().instabuild || getPlayer().experienceLevel >= st.anvilCost();
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.level_short", st.anvilCost()).getString(),
                    wx + 6, bottomY + 74, 0.8f,
                    enough ? 0xFF1F7A38 : 0xFFB82E2E, false);
        }
    }

    // ---- Tab 9: Grindstone ----
    private void drawGrindstoneWork(GuiGraphics g, int wx, int ww, int bottomY) {
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_IN);
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_OUT);
        int cx = wx + Math.max(6, (ww - 92) / 2);
        drawPixelArrowRight(g, cx + 34, bottomY + 42, 0xFF3E6394);
    }

    // ---- Tab 10: Loom (Visual Banner Pattern Tile Grid + Properly Localized Dye
    // Tooltips!) ----
    private void drawLoomWork(GuiGraphics g, int wx, int ww, int bottomY, int mx, int my) {
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_IN);
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_OUT);

        var st = menu.getClientState();
        List<String> patternIds = st != null ? st.loomPatternNames() : List.of();
        List<Slot> utilIn = menu.getSlots(MnemosyneSlotSemantics.UTIL_IN);
        ItemStack bannerStack = utilIn.size() > 0 ? utilIn.get(0).getItem() : ItemStack.EMPTY;
        ItemStack dyeStack = utilIn.size() > 1 ? utilIn.get(1).getItem() : ItemStack.EMPTY;
        DyeColor dyeColor = (!dyeStack.isEmpty() && dyeStack.getItem() instanceof DyeItem di)
                ? di.getDyeColor()
                : DyeColor.LIGHT_BLUE;

        int gx = wx + 28;
        int gy = bottomY + 12;
        int gw = ww - 62;
        int cols = Math.max(4, gw / 18);
        int rowsVis = 4;
        int totalRows = (patternIds.size() + cols - 1) / cols;
        loomScroll = Mth.clamp(loomScroll, 0, Math.max(0, totalRows - rowsVis));

        HolderLookup.RegistryLookup<BannerPattern> patReg = (minecraft != null && minecraft.level != null)
                ? minecraft.level.registryAccess().lookup(Registries.BANNER_PATTERN).orElse(null)
                : null;

        for (int r = 0; r < rowsVis; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = (loomScroll + r) * cols + c;
                if (idx >= patternIds.size())
                    break;
                int sx = gx + c * 18;
                int sy = gy + r * 18;
                boolean sel = idx == menu.getSelectedLoomIndex();
                boolean hov = MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18);
                MultiblockGuiDraw.drawSlotRecess(g, sx, sy,
                        sel ? 0xFF3E8BC7 : (hov ? 0xFF5A7FB0 : THEME.slotDark()),
                        THEME.slotLight(),
                        sel ? 0xFFD9EEFF : (hov ? 0xFFCDE0F5 : THEME.slotBg()));

                String rawId = patternIds.get(idx);
                Holder<BannerPattern> patHolder = resolveBannerPatternHolder(patReg, rawId);
                if (patHolder != null) {
                    ItemStack preview = buildBannerPreviewStack(bannerStack, patHolder, dyeColor);
                    g.renderFakeItem(preview, sx + 1, sy + 1);
                    if (hov) {
                        String key = patHolder.value().translationKey() + "." + dyeColor.getName();
                        deferredTooltip.add(Component.translatable(key)
                                .withStyle(sel ? ChatFormatting.AQUA : ChatFormatting.WHITE));
                    }
                } else if (hov) {
                    deferredTooltip.add(Component.translatable(rawId + "." + dyeColor.getName()));
                }
            }
        }
        MultiblockGuiDraw.drawScrollbar(g, gx + cols * 18 + 2, gy, rowsVis * 18, totalRows, rowsVis, loomScroll,
                0xFF7B96BA, 0xFF426799, 0xFF284369);
    }

    @Nullable
    private Holder<BannerPattern> resolveBannerPatternHolder(
            @Nullable HolderLookup.RegistryLookup<BannerPattern> reg, String rawId) {
        if (reg == null || rawId == null || rawId.isEmpty())
            return null;
        ResourceLocation rl = ResourceLocation.tryParse(rawId);
        if (rl != null) {
            var opt = reg.get(ResourceKey.create(Registries.BANNER_PATTERN, rl));
            if (opt.isPresent())
                return opt.get();
        }
        return reg.listElements()
                .filter(h -> rawId.equals(h.value().translationKey()))
                .findFirst()
                .orElse(null);
    }

    private ItemStack buildBannerPreviewStack(ItemStack baseBanner, Holder<BannerPattern> patHolder,
            DyeColor dyeColor) {
        boolean hasCustomBase = !baseBanner.isEmpty() && baseBanner.getItem() instanceof BannerItem;
        if (hasCustomBase) {
            ItemStack preview = baseBanner.copyWithCount(1);
            BannerPatternLayers cur = preview.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
            BannerPatternLayers updated = new BannerPatternLayers.Builder().addAll(cur).add(patHolder, dyeColor)
                    .build();
            preview.set(DataComponents.BANNER_PATTERNS, updated);
            return preview;
        }
        String cacheKey = patHolder.unwrapKey().map(k -> k.location().toString())
                .orElse(patHolder.value().translationKey())
                + "|" + dyeColor.getName();
        return loomPreviewCache.computeIfAbsent(cacheKey, k -> {
            ItemStack preview = new ItemStack(dyeColor == DyeColor.WHITE ? Items.GRAY_BANNER : Items.WHITE_BANNER);
            BannerPatternLayers layers = new BannerPatternLayers.Builder().add(patHolder, dyeColor).build();
            preview.set(DataComponents.BANNER_PATTERNS, layers);
            return preview;
        });
    }

    // ---- Tab 11: Cartography (Live Framed Minecraft Map Preview Canvas!) ----
    private void drawCartographyWork(GuiGraphics g, int wx, int ww, int bottomY) {
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_IN);
        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_OUT);

        List<Slot> utilIn = menu.getSlots(MnemosyneSlotSemantics.UTIL_IN);
        ItemStack mapStack = utilIn.size() > 0 ? utilIn.get(0).getItem() : ItemStack.EMPTY;
        ItemStack extra = utilIn.size() > 1 ? utilIn.get(1).getItem() : ItemStack.EMPTY;

        // Centered framed map canvas (60x60) between inputs and output
        int canvasSize = 60;
        int mapX = wx + 36 + Math.max(0, (ww - 36 - 44 - canvasSize) / 2);
        int mapY = bottomY + 18;
        // Wooden parchment frame
        g.fill(mapX - 2, mapY - 2, mapX + canvasSize + 2, mapY + canvasSize + 2, 0xFF5A4028);
        g.fill(mapX - 1, mapY - 1, mapX + canvasSize + 1, mapY + canvasSize + 1, 0xFFA6865B);
        g.fill(mapX, mapY, mapX + canvasSize, mapY + canvasSize, 0xFFD9C79E);

        MapId mapId = mapStack.is(Items.FILLED_MAP) ? mapStack.get(DataComponents.MAP_ID) : null;
        MapItemSavedData mapData = (mapId != null && minecraft != null && minecraft.level != null)
                ? MapItem.getSavedData(mapId, minecraft.level)
                : null;

        if (mapId != null && mapData != null && minecraft != null) {
            boolean isClone = extra.is(Items.MAP);
            boolean isScale = extra.is(Items.PAPER) && !mapData.locked && mapData.scale < 4;
            boolean isLock = extra.is(Items.GLASS_PANE) && !mapData.locked;

            if (isClone) {
                // Two offset miniature map cards (matching vanilla CartographyTableScreen)
                drawMiniMap(g, mapId, mapData, mapX + 3, mapY + 3, 38);
                drawMiniMap(g, mapId, mapData, mapX + 19, mapY + 19, 38);
            } else if (isScale) {
                // Zoomed-out miniature map inside expanded parchment border
                g.fill(mapX + 3, mapY + 3, mapX + canvasSize - 3, mapY + canvasSize - 3, 0xFFC5B184);
                drawMiniMap(g, mapId, mapData, mapX + 14, mapY + 14, 32);
            } else {
                drawMiniMap(g, mapId, mapData, mapX + 3, mapY + 3, canvasSize - 6);
                if (isLock || mapData.locked) {
                    // Padlock badge in lower-right corner
                    int lx = mapX + canvasSize - 13;
                    int ly = mapY + canvasSize - 13;
                    g.fill(lx, ly, lx + 11, ly + 11, 0xCC222C3D);
                    g.fill(lx + 3, ly + 2, lx + 8, ly + 5, 0xFFD9C79E);
                    g.fill(lx + 4, ly + 3, lx + 7, ly + 5, 0xCC222C3D);
                    g.fill(lx + 2, ly + 5, lx + 9, ly + 10, 0xFFE8B75B);
                }
            }
            String modeTag = isClone ? "×2"
                    : (isScale ? ("1:" + (1 << (mapData.scale + 1)))
                            : ((isLock || mapData.locked)
                                    ? Component.translatable("gui.sakuramemorial.mnemosyne.map_locked").getString()
                                    : ("1:" + (1 << mapData.scale))));
            MultiblockGuiDraw.drawScaled(g, font, modeTag, mapX + 2, bottomY + 80, 0.65f, THEME.textDark(), false);
        } else {
            // Subtle centered filled-map icon watermark when empty
            g.pose().pushPose();
            g.pose().translate(mapX + (canvasSize - 24) / 2.0f, mapY + (canvasSize - 24) / 2.0f, 0);
            g.pose().scale(1.5f, 1.5f, 1.0f);
            g.renderFakeItem(new ItemStack(Items.FILLED_MAP), 0, 0);
            g.pose().popPose();
        }

        drawPixelArrowRight(g, wx + ww - 40, bottomY + 42, 0xFF3E6394);
    }

    private void drawMiniMap(GuiGraphics g, MapId mapId, MapItemSavedData data, int x, int y, int sizePx) {
        if (minecraft == null)
            return;
        g.fill(x - 1, y - 1, x + sizePx + 1, y + sizePx + 1, 0xFF6E5338);
        g.flush();
        float scale = sizePx / 128.0f;
        g.pose().pushPose();
        g.pose().translate(x, y, 2.0f);
        g.pose().scale(scale, scale, 1.0f);
        minecraft.gameRenderer.getMapRenderer().render(
                g.pose(), g.bufferSource(), mapId, data, true, LightTexture.FULL_BRIGHT);
        g.flush();
        g.pose().popPose();
    }

    // ---- Tab 12: Dual-Mode Enchanting + Apothic Sliders & Presets ----
    private void drawEnchantingWork(GuiGraphics g, int wx, int ww, int bottomY, int mx, int my) {
        var st = menu.getClientState();
        boolean selfMode = st != null && st.selfSelectEnchant();
        boolean hasApoth = st != null && st.hasApothic();
        long lapis = st != null ? st.lapisCount() : 0L;

        drawSemanticSlotRecesses(g, leftPos, topPos, MnemosyneSlotSemantics.UTIL_IN);

        // Top bar: Mode icon + Lapis icon + count + Apothic Presets P1..P3
        boolean hMode = MultiblockGuiDraw.isInside(mx, my, wx + 5, bottomY + 5, 16, 13);
        drawItemBtn(g, wx + 5, bottomY + 5, 16, 13,
                new ItemStack(selfMode ? Items.ENCHANTED_BOOK : Items.ENCHANTING_TABLE),
                hMode, selfMode, 0xFF8C5AD9);
        if (hMode)
            deferredTooltip.add(Component.translatable(selfMode
                    ? "gui.sakuramemorial.mnemosyne.ench.mode_self"
                    : "gui.sakuramemorial.mnemosyne.ench.mode_tier"));

        // Lapis icon + count
        g.pose().pushPose();
        g.pose().translate(wx + 24, bottomY + 6, 0);
        g.pose().scale(0.68f, 0.68f, 1.0f);
        g.renderFakeItem(new ItemStack(Items.LAPIS_LAZULI), 0, 0);
        g.pose().popPose();
        MultiblockGuiDraw.drawScaled(g, font, formatCompactCount(lapis), wx + 37, bottomY + 8, 0.70f, 0xFF28559A,
                false);

        if (hasApoth) {
            for (int p = 0; p < 3; p++) {
                int px = wx + ww - 66 + p * 21;
                boolean hp = MultiblockGuiDraw.isInside(mx, my, px, bottomY + 5, 19, 12);
                MultiblockGuiDraw.drawLightButton(g, font, px, bottomY + 5, 19, 12, "P" + (p + 1), hp, false,
                        0xFF9C5AD9, THEME.textDark());
                if (hp)
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.ench.apothic_preset",
                            p + 1));
            }
        }

        if (!selfMode) {
            int bx = wx + 28;
            int bw = hasApoth ? Math.max(66, (ww - 36) / 2) : (ww - 34);
            int[] costs = st != null ? st.enchantCosts() : new int[3];
            String[] clues = st != null ? st.enchantClues() : new String[] { "", "", "" };
            for (int i = 0; i < 3; i++) {
                int by = bottomY + 21 + i * 22;
                int c = i < costs.length ? costs[i] : 0;
                String clue = (i < clues.length && clues[i] != null && !clues[i].isEmpty()) ? clues[i] : "—";
                boolean canAfford = c > 0
                        && (getPlayer().getAbilities().instabuild || getPlayer().experienceLevel >= c);
                boolean hov = MultiblockGuiDraw.isInside(mx, my, bx, by, bw, 19);
                String lbl = c > 0
                        ? (Component.translatable("gui.sakuramemorial.mnemosyne.level_short", c).getString() + " "
                                + MultiblockGuiDraw.truncPx(font, clue, bw - 28))
                        : "—";
                MultiblockGuiDraw.drawLightButton(g, font, bx, by, bw, 19, lbl, hov, canAfford, 0xFF8C5AD9,
                        canAfford ? THEME.textDark() : 0xFF7B8CA3);
                if (hov && c > 0) {
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.ench.tier_tip",
                                    i + 1, c, i + 1)
                            .withStyle(ChatFormatting.LIGHT_PURPLE));
                    deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.ench.clue", clue)
                            .withStyle(ChatFormatting.AQUA));
                }
            }

            if (hasApoth) {
                int ax = bx + bw + 4;
                int aw = wx + ww - 4 - ax;
                String[] names = {
                        Component.translatable("gui.sakuramemorial.mnemosyne.ench.stat_eterna", Math.round(apEterna)).getString(),
                        Component.translatable("gui.sakuramemorial.mnemosyne.ench.stat_quanta", Math.round(apQuanta)).getString(),
                        Component.translatable("gui.sakuramemorial.mnemosyne.ench.stat_arcana", Math.round(apArcana)).getString(),
                        Component.translatable("gui.sakuramemorial.mnemosyne.ench.stat_rectification", Math.round(apRect)).getString()
                };
                for (int i = 0; i < 4; i++) {
                    int ry = bottomY + 21 + i * 16;
                    boolean hMinus = MultiblockGuiDraw.isInside(mx, my, ax, ry, 11, 14);
                    boolean hPlus = MultiblockGuiDraw.isInside(mx, my, ax + aw - 11, ry, 11, 14);
                    MultiblockGuiDraw.drawLightButton(g, font, ax, ry, 11, 14, "-", hMinus, false, 0xFF6B89B5,
                            THEME.textDark());
                    MultiblockGuiDraw.drawLightButton(g, font, ax + aw - 11, ry, 11, 14, "+", hPlus, false, 0xFF6B89B5,
                            THEME.textDark());
                    MultiblockGuiDraw.drawCenteredScaled(g, font, names[i], ax + 11, ry, aw - 22, 14, 0.66f,
                            THEME.textDark(), false);
                }
            }
        } else {
            List<Holder.Reference<Enchantment>> list = getFilteredCompatibleEnchantments();
            int lx = wx + 28;
            int ly = bottomY + 32;
            int lw = Math.max(60, ww - 76);
            int vis = 4;
            enchListScroll = Mth.clamp(enchListScroll, 0, Math.max(0, list.size() - vis));
            for (int i = 0; i < vis; i++) {
                int idx = enchListScroll + i;
                if (idx >= list.size())
                    break;
                var h = list.get(idx);
                ResourceLocation id = h.key().location();
                int ry = ly + i * 14;
                boolean sel = id.equals(selectedEnchId);
                boolean hov = MultiblockGuiDraw.isInside(mx, my, lx, ry, lw, 13);
                String name = Enchantment.getFullname(h, 1).getString().replace(" I", "");
                MultiblockGuiDraw.drawLightButton(g, font, lx, ry, lw, 13,
                        MultiblockGuiDraw.truncPx(font, name, lw - 6), hov, sel, 0xFF8C5AD9, THEME.textDark());
            }
            if (list.size() > vis) {
                MultiblockGuiDraw.drawScrollbar(g, lx + lw + 1, ly, vis * 14 - 1, list.size(), vis, enchListScroll,
                        0xFF7B96BA, 0xFF426799, 0xFF284369);
            }

            int rx = wx + ww - 44;
            boolean hLm = MultiblockGuiDraw.isInside(mx, my, rx, bottomY + 32, 13, 14);
            boolean hLp = MultiblockGuiDraw.isInside(mx, my, rx + 26, bottomY + 32, 13, 14);
            MultiblockGuiDraw.drawLightButton(g, font, rx, bottomY + 32, 13, 14, "-", hLm, false, 0xFF6B89B5,
                    THEME.textDark());
            MultiblockGuiDraw.drawLightButton(g, font, rx + 26, bottomY + 32, 13, 14, "+", hLp, false, 0xFF6B89B5,
                    THEME.textDark());
            MultiblockGuiDraw.drawCenteredScaled(g, font, String.valueOf(selectedEnchLevel), rx + 13, bottomY + 32, 13,
                    14, 0.78f, THEME.textDark(), false);

            boolean hApply = MultiblockGuiDraw.isInside(mx, my, rx, bottomY + 52, 39, 18);
            drawIconBtn(g, rx, bottomY + 52, 39, 18, Icon.ENTER, hApply, selectedEnchId != null, 0xFF8C5AD9);
            if (hApply) {
                deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.ench.apply_tip",
                        selectedEnchLevel * 3, selectedEnchLevel));
            }
        }
    }

    // ---- Tab 13: Dedicated Upgrades / Quantum Singularity / View Cells / Wireless
    // Toggles Tab ----
    private void drawSettingsWork(GuiGraphics g, int wx, int ww, int bottomY, int mx, int my) {
        List<Slot> upgSlots = menu.getSlots(SlotSemantics.UPGRADE);
        List<Slot> vcSlots = menu.getSlots(SlotSemantics.VIEW_CELL);
        boolean wireless = menu.isWireless();

        // Zone A: Upgrade Cards Grid
        int rightReserve = wireless ? 50 : 8;
        int upgCols = Math.max(5, (ww - rightReserve - 10) / 18);
        int totalUpgRows = upgSlots.isEmpty() ? 0 : (upgSlots.size() + upgCols - 1) / upgCols;
        if (!upgSlots.isEmpty()) {
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.settings.upgrades", upgSlots.size()).getString(),
                    wx + 6, bottomY + 7, 0.70f, THEME.textDark(), false);

            for (Slot s : upgSlots) {
                if (s.x <= -1000 || !s.isActive())
                    continue;
                int sx = leftPos + s.x - 1;
                int sy = topPos + s.y - 1;
                MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
                if (!s.hasItem()) {
                    Icon.BACKGROUND_UPGRADE.getBlitter().dest(sx + 1, sy + 1).blit(g);
                }
            }
            if (totalUpgRows > 2) {
                MultiblockGuiDraw.drawScrollbar(g, wx + 7 + upgCols * 18 + 2, bottomY + 17, 36, totalUpgRows, 2,
                        settingsUpgScroll,
                        0xFF7B96BA, 0xFF426799, 0xFF284369);
            }
        }

        // Zone B: View Cells Grid (with scrollbar when wrapped beyond available rows)
        if (!vcSlots.isEmpty()) {
            int visUpgRows = Math.min(2, totalUpgRows);
            int maxVcRows = (visUpgRows <= 1 || upgSlots.isEmpty()) ? 2 : 1;
            int totalVcRows = (vcSlots.size() + upgCols - 1) / upgCols;
            int vcLblY = upgSlots.isEmpty() ? (bottomY + 7) : (visUpgRows <= 1 ? (bottomY + 38) : (bottomY + 56));
            int vcGridY = upgSlots.isEmpty() ? (bottomY + 17) : (visUpgRows <= 1 ? (bottomY + 48) : (bottomY + 66));
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.mnemosyne.settings.view_cells", vcSlots.size()).getString(),
                    wx + 6, vcLblY, 0.70f, THEME.textDark(), false);
            for (Slot s : vcSlots) {
                if (s.x <= -1000 || !s.isActive())
                    continue;
                int sx = leftPos + s.x - 1;
                int sy = topPos + s.y - 1;
                MultiblockGuiDraw.drawSlotRecess(g, sx, sy, THEME);
                if (!s.hasItem()) {
                    Icon.BACKGROUND_VIEW_CELL.getBlitter().dest(sx + 1, sy + 1).blit(g);
                }
            }
            if (totalVcRows > maxVcRows) {
                MultiblockGuiDraw.drawScrollbar(g, wx + 7 + upgCols * 18 + 2, vcGridY, maxVcRows * 18, totalVcRows,
                        maxVcRows, settingsVcScroll,
                        0xFF7B96BA, 0xFF426799, 0xFF284369);
            }
        }

        // Zone C: Wireless Singularity + 2x2 Graphical Quick Toggles (Restock, Stow,
        // PickBlock, Magnet)
        if (wireless) {
            int divX = wx + ww - 46;
            g.fill(divX, bottomY + 7, divX + 1, bottomY + 89, 0x886B89B5);

            for (Slot s : menu.getSlots(MnemosyneSlotSemantics.SINGULARITY)) {
                if (s.x <= -1000)
                    continue;
                int sx = leftPos + s.x - 1;
                int sy = topPos + s.y - 1;
                MultiblockGuiDraw.drawSlotRecess(g, sx, sy, 0xFF4B3D78, 0xFFD9D1F2, 0xFFA296C7);
                if (!s.hasItem()) {
                    Icon.BACKGROUND_SINGULARITY.getBlitter().dest(sx + 1, sy + 1).blit(g);
                }
                if (MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18) && !s.hasItem()) {
                    deferredTooltip.add(
                            Component.translatable("gui.sakuramemorial.mnemosyne.settings.singularity_title")
                                    .withStyle(ChatFormatting.LIGHT_PURPLE));
                    deferredTooltip.add(
                            Component.translatable("gui.sakuramemorial.mnemosyne.settings.singularity_desc")
                                    .withStyle(ChatFormatting.GRAY));
                }
            }

            var st = menu.getClientState();
            boolean restock = st != null && st.wirelessRestock();
            boolean stow = st != null && st.wirelessStow();
            boolean pick = st != null && st.wirelessPickBlock();
            int magMode = st != null ? st.wirelessMagnetMode() : 0;
            boolean hasMag = st != null && st.hasMagnetCard();

            ItemStack[] tIcons = { RESTOCK_ICON, STOW_ICON, PICK_ICON, getMagnetIcon() };
            boolean[] active = { restock, stow, pick, hasMag && magMode > 0 };
            Component onComp = Component.translatable("gui.sakuramemorial.state.on");
            Component offComp = Component.translatable("gui.sakuramemorial.state.off");
            Component[] tips = {
                    Component.translatable("gui.sakuramemorial.mnemosyne.settings.auto_restock",
                            restock ? onComp : offComp),
                    Component.translatable("gui.sakuramemorial.mnemosyne.settings.auto_stow",
                            stow ? onComp : offComp),
                    Component.translatable("gui.sakuramemorial.mnemosyne.settings.me_pickblock",
                            pick ? onComp : offComp),
                    hasMag ? Component.translatable("gui.sakuramemorial.mnemosyne.settings.magnet_card",
                            Component.translatable(MAGNET_LABEL_KEYS[Math.max(0, Math.min(2, magMode))]))
                            : Component.translatable("gui.sakuramemorial.mnemosyne.settings.magnet_not_installed")
            };
            int gx = divX + 4;
            int gy = bottomY + 42;
            for (int i = 0; i < 4; i++) {
                int bx = gx + (i % 2) * 20;
                int by = gy + (i / 2) * 20;
                boolean hov = MultiblockGuiDraw.isInside(mx, my, bx, by, 18, 18);
                drawItemBtn(g, bx, by, 18, 18, tIcons[i], hov, active[i],
                        active[i] ? 0xFF3E9C66 : 0xFF5D7DA8);
                g.fill(bx + 14, by + 2, bx + 17, by + 5, active[i] ? 0xFF3ED472 : 0xFF7B8CA3);
                if (hov) {
                    deferredTooltip.add(tips[i].copy()
                            .withStyle(active[i] ? ChatFormatting.GREEN : ChatFormatting.GRAY));
                }
            }
        }
    }

    // ==================== Foreground, Slots & Tooltips ====================

    @Override
    public void drawFG(GuiGraphics g, int offsetX, int offsetY, int mouseX, int mouseY) {
        if (!isFullListTab(menu.getActiveTab())) {
            super.drawFG(g, offsetX, offsetY, mouseX, mouseY);
        }
    }

    @Override
    public void renderSlot(GuiGraphics g, Slot slot) {
        if (slot instanceof RepoSlot && isFullListTab(menu.getActiveTab())) {
            return;
        }
        if (slot.x < -1000) {
            return;
        }
        // Render decoded output icon directly on the encoded pattern slot (hold Shift
        // to view raw pattern)
        if (!hasShiftDown() && slot.hasItem()) {
            ItemStack st = slot.getItem();
            if (appeng.api.crafting.PatternDetailsHelper.isEncodedPattern(st)) {
                GenericStack primaryOut = null;
                if (st.getItem() instanceof appeng.crafting.pattern.EncodedPatternItem<?> epi) {
                    ItemStack outStack = epi.getOutput(st);
                    if (!outStack.isEmpty()) {
                        primaryOut = GenericStack.unwrapItemStack(outStack);
                        if (primaryOut == null) {
                            primaryOut = GenericStack.fromItemStack(outStack);
                        }
                    }
                }
                if (primaryOut == null && minecraft != null && minecraft.level != null) {
                    var details = appeng.api.crafting.PatternDetailsHelper.decodePattern(st, minecraft.level);
                    if (details != null && details.getPrimaryOutput() != null) {
                        primaryOut = details.getPrimaryOutput();
                    }
                }
                if (primaryOut != null && primaryOut.what() != null) {
                    appeng.api.client.AEKeyRendering.drawInGui(
                            minecraft, g, slot.x, slot.y, primaryOut.what());
                    return;
                }
            }
        }
        super.renderSlot(g, slot);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (patAmtPopupOpen) {
            renderPatAmtPopup(g, mouseX, mouseY, partialTick);
        } else if (addonConvPopupTarget >= 0) {
            renderAddonConvPopup(g, mouseX, mouseY);
        }
    }

    @Override
    protected void renderTooltip(GuiGraphics g, int x, int y) {
        if (patAmtPopupOpen || addonConvPopupTarget >= 0) {
            return;
        }
        if (!deferredTooltip.isEmpty()) {
            g.renderComponentTooltip(font, deferredTooltip, x, y);
            return;
        }
        super.renderTooltip(g, x, y);
    }

    private void renderGenericDisplayInSlot(GuiGraphics g, ItemStack disp, int x, int y) {
        GenericStack gs = GenericStack.unwrapItemStack(disp);
        if (gs != null && gs.what() != null) {
            AEKeyRendering.drawInGui(minecraft, g, x, y, gs.what());
            if (gs.amount() > 1L) {
                String amt = gs.what().formatAmount(gs.amount(), AmountFormat.SLOT);
                MultiblockGuiDraw.drawScaled(g, font, amt, x + 16 - Math.round(font.width(amt) * 0.55f), y + 10, 0.55f,
                        0xFFFFFFFF, true);
            }
        } else {
            g.renderFakeItem(disp, x, y);
            g.renderItemDecorations(font, disp, x, y);
        }
    }

    private void addGenericTooltip(ItemStack disp, @Nullable String hint) {
        GenericStack gs = GenericStack.unwrapItemStack(disp);
        if (gs != null && gs.what() != null) {
            deferredTooltip.add(gs.what().getDisplayName());
            deferredTooltip.add(Component.translatable("gui.sakuramemorial.mnemosyne.generic_amount",
                            gs.what().formatAmount(gs.amount(), AmountFormat.FULL))
                    .withStyle(ChatFormatting.AQUA));
        } else if (minecraft != null) {
            deferredTooltip.addAll(getTooltipFromItem(minecraft, disp));
        }
        if (hint != null) {
            deferredTooltip.add(Component.literal(hint).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static String formatCompactCount(long n) {
        if (com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper.isInfiniteAmount(n))
            return "∞";
        if (n >= 1_000_000_000_000_000_000L)
            return (n / 1_000_000_000_000_000_000L) + "E";
        if (n >= 1_000_000_000_000_000L)
            return (n / 1_000_000_000_000_000L) + "P";
        if (n >= 1_000_000_000_000L)
            return (n / 1_000_000_000_000L) + "T";
        if (n >= 1_000_000_000L)
            return (n / 1_000_000_000L) + "G";
        if (n >= 1_000_000L)
            return (n / 1_000_000L) + "M";
        if (n >= 10_000L)
            return (n / 1_000L) + "k";
        if (n >= 1_000L)
            return String.format(Locale.ROOT, "%.1fk", n / 1000.0);
        return Long.toString(Math.max(0L, n));
    }

    // ==================== Mouse, Scroll & Keyboard Handling ====================

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (patAmtPopupOpen) {
            return handlePatAmtPopupClick(mx, my, button);
        }
        if (addonConvPopupTarget >= 0) {
            return handleAddonConvPopupClick(mx, my, button);
        }
        int hitTab = hitTestTabRibbon(mx, my);
        if (hitTab >= 0) {
            menu.setActiveTabLocal(hitTab);
            sendAct(MnemosynePayloads.LecternAction.ACT_SWITCH_TAB, hitTab, "");
            if (this.minecraft != null) {
                this.minecraft.getSoundManager().play(
                        net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                                com.sakurarina.sakuramemorial.sound.ModSounds.LECTERN_PAGE_TURN.get(), 1.0F, 0.9F));
            }
            repositionAllCustomSlots();
            positionSettingsTabSlots();
            updateAuxiliaryWidgetsVisibility();
            return true;
        }

        int tab = menu.getActiveTab();
        int bottomY = topPos + imageHeight - BOTTOM_H;
        int wx = leftPos + workLeftRel();
        int ww = workWidth();

        if (tab == MnemosyneLecternMenu.TAB_CRAFTING && handleCraftingClick(mx, my, wx, ww, bottomY))
            return true;
        if (tab == MnemosyneLecternMenu.TAB_PATTERN_ENC && handlePatternEncClick(mx, my, button, wx, ww, bottomY))
            return true;
        if (isFullListTab(tab) && handlePatternAccessClick(mx, my, button, bottomY))
            return true;
        if (tab == MnemosyneLecternMenu.TAB_CELL_WORKBENCH && handleCellWorkbenchClick(mx, my, button, wx, bottomY))
            return true;
        if (tab == MnemosyneLecternMenu.TAB_REQUEST_MGR && handleManagerClick(mx, my, button, wx, ww, bottomY, false))
            return true;
        if (tab == MnemosyneLecternMenu.TAB_QUANTUM_MGR && handleManagerClick(mx, my, button, wx, ww, bottomY, true))
            return true;
        if (tab == MnemosyneLecternMenu.TAB_STONECUTTER && handleStonecutterClick(mx, my, wx, ww, bottomY))
            return true;
        if (tab == MnemosyneLecternMenu.TAB_LOOM && handleLoomClick(mx, my, wx, ww, bottomY))
            return true;
        if (tab == MnemosyneLecternMenu.TAB_ENCHANTING && handleEnchantingClick(mx, my, button, wx, ww, bottomY))
            return true;
        if (tab == MnemosyneLecternMenu.TAB_SETTINGS && handleSettingsClick(mx, my, wx, ww, bottomY))
            return true;

        return super.mouseClicked(mx, my, button);
    }

    private boolean handleCraftingClick(double mx, double my, int wx, int ww, int bottomY) {
        int bx = wx + Math.max(6, (ww - 122) / 2) + 58;
        if (MultiblockGuiDraw.isInside(mx, my, bx, bottomY + 21, 16, 16)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_CLEAR_CRAFT_TO_ME, 0, "");
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, bx, bottomY + 57, 16, 16)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_CLEAR_CRAFT_TO_INV, 0, "");
            return true;
        }
        return false;
    }

    private boolean handlePatternEncClick(double mx, double my, int button, int wx, int ww, int bottomY) {
        for (int i = 0; i < 4; i++) {
            if (MultiblockGuiDraw.isInside(mx, my, wx + 4 + i * 18, bottomY + 5, 16, 14)) {
                sendAct(MnemosynePayloads.LecternAction.ACT_SET_PATTERN_MODE, i, "");
                return true;
            }
        }
        int rx = wx + ww - 68;
        int ry = bottomY + 5;
        if (MultiblockGuiDraw.isInside(mx, my, rx, ry, 15, 14)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_TOGGLE_SUBSTITUTE, 0, "");
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, rx + 17, ry, 15, 14)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_TOGGLE_FLUID_SUBSTITUTE, 0, "");
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, rx + 34, ry, 15, 14)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_CLEAR_PATTERN_GRID, 0, "");
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, rx + 51, ry, 15, 14)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_CYCLE_PRIMARY_OUTPUT, 0, "");
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, wx + ww - 23, bottomY + 41, 18, 14)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_ENCODE_PATTERN, hasShiftDown() ? 1 : 0, "");
            return true;
        }
        int upY = bottomY + 76;
        if (MultiblockGuiDraw.isInside(mx, my, wx + 4, upY, 18, 15)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_UPLOAD_PATTERN, 0, "");
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, wx + 25, upY, 18, 15)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_UPLOAD_PATTERN, 1, "");
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, wx + 46, upY, 18, 15)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_UPLOAD_PATTERN, 2, "");
            return true;
        }
        int convX = wx + 70;
        if (com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.isAdvancedAeLoaded()) {
            if (MultiblockGuiDraw.isInside(mx, my, convX, upY, 18, 15)) {
                if (hasShiftDown()) {
                    sendAct(MnemosynePayloads.LecternAction.ACT_CONVERT_ADDON_PATTERN, 0, "");
                } else {
                    openAddonConvPopup(0);
                }
                return true;
            }
            convX += 20;
        }
        if (com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.isAe2csLoaded()) {
            if (MultiblockGuiDraw.isInside(mx, my, convX, upY, 18, 15)) {
                sendAct(MnemosynePayloads.LecternAction.ACT_CONVERT_ADDON_PATTERN, 1, "");
                return true;
            }
            convX += 20;
        }
        if (com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.isAe2ltLoaded()) {
            if (MultiblockGuiDraw.isInside(mx, my, convX, upY, 18, 15)) {
                if (hasShiftDown()) {
                    sendAct(MnemosynePayloads.LecternAction.ACT_CONVERT_ADDON_PATTERN, 2, "");
                } else {
                    openAddonConvPopup(2);
                }
                return true;
            }
            convX += 20;
        }
        if (com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.isUselessModLoaded()
                && menu.isWireless()) {
            if (MultiblockGuiDraw.isInside(mx, my, convX, upY, 18, 15)) {
                sendAct(MnemosynePayloads.LecternAction.ACT_CONVERT_ADDON_PATTERN, 3, "");
                return true;
            }
        }
        if (menu.getPatternMode() == MnemosyneLecternMenu.PAT_MODE_PROCESSING && button == 0) {
            int dx = patScaleDockX();
            int dy = patScaleDockY(bottomY);
            if (MultiblockGuiDraw.isInside(mx, my, dx, dy, PAT_SCALE_DOCK_W, PAT_SCALE_DOCK_H)) {
                int btnW = 29;
                int btnH = 10;
                int rowPitch = 11;
                int mulX = dx + 3;
                int divX = dx + 34;
                for (int i = 0; i < PAT_SCALE_FACTORS.length; i++) {
                    int f = PAT_SCALE_FACTORS[i];
                    int rowY = dy + 3 + i * rowPitch;
                    if (MultiblockGuiDraw.isInside(mx, my, mulX, rowY, btnW, btnH)) {
                        sendAct(MnemosynePayloads.LecternAction.ACT_SCALE_PROCESSING_PATTERN, f, "");
                        return true;
                    }
                    if (MultiblockGuiDraw.isInside(mx, my, divX, rowY, btnW, btnH)) {
                        sendAct(MnemosynePayloads.LecternAction.ACT_SCALE_PROCESSING_PATTERN, -f,
                                hasControlDown() ? "force" : "");
                        return true;
                    }
                }
                return true;
            }
        }
        for (GhostTarget gt : getPatternGhostTargets()) {
            if (gt.targetKind != 0 && gt.targetKind != 1)
                continue;
            if (MultiblockGuiDraw.isInside(mx, my, gt.area.getX(), gt.area.getY(), gt.area.getWidth(),
                    gt.area.getHeight())) {
                if (button == 2 && menu.getPatternMode() == MnemosyneLecternMenu.PAT_MODE_PROCESSING) {
                    var st = menu.getClientState();
                    List<ItemStack> src = gt.targetKind == 0
                            ? (st != null ? st.patternInputStacks() : List.of())
                            : (st != null ? st.patternOutputStacks() : List.of());
                    ItemStack cur = gt.slotIndex < src.size() ? src.get(gt.slotIndex) : ItemStack.EMPTY;
                    if (!cur.isEmpty()) {
                        openPatAmtPopup(gt.targetKind, gt.slotIndex, cur);
                    }
                    return true;
                }
                ItemStack carried = menu.getCarried();
                if (button == 1 && carried.isEmpty()) {
                    PacketDistributor.sendToServer(
                            new MnemosynePayloads.LecternGhostSlot(gt.targetKind, gt.slotIndex, null, 0L));
                } else if (!carried.isEmpty()) {
                    AEKey key = button == 1
                            ? MnemosyneKeyHelper.extractContainedGenericKey(carried)
                            : MnemosyneKeyHelper.extractKeyFromStack(carried, null);
                    if (key != null) {
                        long amt = carried.getCount();
                        if (button == 1 && !(key instanceof appeng.api.stacks.AEItemKey))
                            amt = 1000L;
                        PacketDistributor.sendToServer(new MnemosynePayloads.LecternGhostSlot(
                                gt.targetKind, gt.slotIndex, new GenericStack(key, Math.max(1L, amt)), amt));
                    }
                }
                return true;
            }
        }
        return false;
    }

    private boolean handlePatternAccessClick(double mx, double my, int button, int bottomY) {
        int px = leftPos + 8;
        int py = topPos + HEADER_H + 1;
        int pw = imageWidth - 16;
        int ph = (bottomY + 95) - py;
        if (!MultiblockGuiDraw.isInside(mx, my, px, py, pw, ph))
            return false;

        if (MultiblockGuiDraw.isInside(mx, my, px + 4, py + 2, 18, 16)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_PAT_ACCESS_SHOW_MODE, 0, "");
            return true;
        }
        if (menu.getActiveTab() == MnemosyneLecternMenu.TAB_PANTHEON_MGR
                && MultiblockGuiDraw.isInside(mx, my, px + 25, py + 2, 64, 16)) {
            pantheonFilterMode = (pantheonFilterMode + (button == 1 ? 2 : 1)) % 3;
            patAccessScroll = 0;
            return true;
        }
        String query = repo.getSearchString() == null ? "" : repo.getSearchString().trim().toLowerCase(Locale.ROOT);
        int colsPerRow = Math.max(9, activeWidth.cols());
        List<PatAccessRow> visualRows = buildPatternAccessRows(getFilteredPatternProviders(query), colsPerRow);
        int listTop = py + 20;
        int rowH = 19;
        int visibleRows = Math.max(1, (ph - 23) / rowH);
        for (int r = 0; r < visibleRows; r++) {
            int idx = patAccessScroll + r;
            if (idx >= visualRows.size())
                break;
            PatAccessRow row = visualRows.get(idx);
            int ry = listTop + r * rowH;
            if (row.isHeader) {
                int hbx = px + pw - 28;
                if (MultiblockGuiDraw.isInside(mx, my, hbx, ry + 1, 16, 16)) {
                    var p = row.provider.pos();
                    sendAct(MnemosynePayloads.LecternAction.ACT_HIGHLIGHT_POS, 0,
                            p.getX() + "," + p.getY() + "," + p.getZ() + "," + row.provider.dimension());
                    onClose();
                    return true;
                }
            } else {
                int count = Math.min(colsPerRow, row.provider.totalSlots() - row.slotOffset);
                for (int c = 0; c < count; c++) {
                    int sx = px + 4 + c * 18;
                    if (MultiblockGuiDraw.isInside(mx, my, sx, ry, 18, 18)) {
                        int sIdx = row.slotOffset + c;
                        String arg = row.provider.id() + "," + (hasShiftDown() ? "1" : "0");
                        sendAct(MnemosynePayloads.LecternAction.ACT_PAT_ACCESS_CLICK, sIdx, arg);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean handleCellWorkbenchClick(double mx, double my, int button, int wx, int bottomY) {
        int bx = wx + 5;
        int by = bottomY + 5;
        if (MultiblockGuiDraw.isInside(mx, my, bx, by, 16, 15)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_CELL_WB_PARTITION, 0, "");
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, bx + 18, by, 16, 15)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_CELL_WB_CLEAR, 0, "");
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, bx + 36, by, 16, 15)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_CELL_WB_FUZZY, 0, "");
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, bx + 54, by, 16, 15)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_CELL_WB_COPY_MODE, 0, "");
            return true;
        }
        for (GhostTarget gt : getPatternGhostTargets()) {
            if (gt.targetKind != 2)
                continue;
            if (MultiblockGuiDraw.isInside(mx, my, gt.area.getX(), gt.area.getY(), gt.area.getWidth(),
                    gt.area.getHeight())) {
                ItemStack carried = menu.getCarried();
                if (button == 1 && carried.isEmpty()) {
                    PacketDistributor.sendToServer(new MnemosynePayloads.LecternGhostSlot(2, gt.slotIndex, null, 0L));
                } else if (!carried.isEmpty()) {
                    AEKey key = button == 1
                            ? MnemosyneKeyHelper.extractContainedGenericKey(carried)
                            : MnemosyneKeyHelper.extractKeyFromStack(carried, null);
                    if (key != null) {
                        PacketDistributor.sendToServer(
                                new MnemosynePayloads.LecternGhostSlot(2, gt.slotIndex, new GenericStack(key, 1L), 1L));
                    }
                }
                return true;
            }
        }
        return false;
    }

    private boolean handleManagerClick(double mx, double my, int button, int wx, int ww, int bottomY, boolean quantum) {
        boolean modLoaded = quantum ? AdvancedAeBridge.isLoaded() : MeRequesterBridge.isLoaded();
        if (!modLoaded) {
            return false;
        }
        boolean hasEditor = (editUnit != null && editSlotIdx >= 0 && editIsQuantum == quantum);
        if (hasEditor) {
            int ey = bottomY + 75;
            if (quantum) {
                var reserves = getEditedQuantumReserves();
                if (!reserves.isEmpty()) {
                    int ix = wx + 63;
                    if (MultiblockGuiDraw.isInside(mx, my, ix, ey, 10, 14)) {
                        editInputIdx = (editInputIdx - 1 + reserves.size()) % reserves.size();
                        if (mgrValBBox != null)
                            mgrValBBox.setValue(String.valueOf(reserves.get(editInputIdx).reserve()));
                        return true;
                    }
                    if (MultiblockGuiDraw.isInside(mx, my, ix + 28, ey, 10, 14)) {
                        editInputIdx = (editInputIdx + 1) % reserves.size();
                        if (mgrValBBox != null)
                            mgrValBBox.setValue(String.valueOf(reserves.get(editInputIdx).reserve()));
                        return true;
                    }
                }
            }
            int ax = wx + ww - 36;
            if (MultiblockGuiDraw.isInside(mx, my, ax, ey, 16, 14)) {
                sendManagerSlotConfig(!isEditedSlotEnabled(), true);
                return true;
            }
            if (MultiblockGuiDraw.isInside(mx, my, ax + 18, ey, 16, 14)) {
                sendManagerSlotConfig(isEditedSlotEnabled(), false);
                return true;
            }
        }
        List<MnemosynePayloads.ManagerUnitView> units = quantum ? menu.getClientQuantumUnits()
                : menu.getClientRequestUnits();
        int listTop = bottomY + 16;
        int listH = hasEditor ? 54 : 72;
        int rowH = 18;
        int vis = Math.max(1, listH / rowH);
        int colsPerRow = Math.max(4, (ww - 20) / 18);
        List<MgrVisualRow> vRows = buildManagerVisualRows(units, colsPerRow);
        int curScroll = Mth.clamp(quantum ? qcMgrScroll : reqMgrScroll, 0, Math.max(0, vRows.size() - vis));

        for (int i = 0; i < vis; i++) {
            int idx = curScroll + i;
            if (idx >= vRows.size())
                break;
            MgrVisualRow vr = vRows.get(idx);
            var u = vr.unit();
            int ry = listTop + i * rowH;
            if (vr.isHeader()) {
                int hbx = wx + ww - 23;
                if (MultiblockGuiDraw.isInside(mx, my, hbx, ry + 3, 12, 12)) {
                    var p = u.pos();
                    String dim = (u.dimension() != null && !u.dimension().isBlank())
                            ? u.dimension()
                            : getPlayer().level().dimension().location().toString();
                    sendAct(MnemosynePayloads.LecternAction.ACT_HIGHLIGHT_POS, 0,
                            p.getX() + "," + p.getY() + "," + p.getZ() + "," + dim);
                    onClose();
                    return true;
                }
            } else {
                int count = Math.min(colsPerRow, u.slots().size() - vr.slotOffset());
                for (int c = 0; c < count; c++) {
                    var sv = u.slots().get(vr.slotOffset() + c);
                    int sx = wx + 5 + c * 18;
                    int sy = ry;
                    if (MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18)) {
                        if (button == 1) {
                            editUnit = u;
                            editSlotIdx = sv.index();
                            editIsQuantum = quantum;
                            editInputIdx = 0;
                            if (mgrValABox != null)
                                mgrValABox.setValue(String.valueOf(sv.valueA()));
                            if (mgrValBBox != null) {
                                if (quantum) {
                                    long r0 = !sv.inputReserves().isEmpty() ? sv.inputReserves().getFirst().reserve()
                                            : 0L;
                                    mgrValBBox.setValue(String.valueOf(r0));
                                } else {
                                    mgrValBBox.setValue(String.valueOf(Math.max(1L, sv.valueB())));
                                }
                            }
                            updateAuxiliaryWidgetsVisibility();
                        } else {
                            var p = u.pos();
                            String arg = p.getX() + "," + p.getY() + "," + p.getZ() + "," + (u.external() ? "1" : "0");
                            sendAct(quantum ? MnemosynePayloads.LecternAction.ACT_MGR_QUANTUM_CLICK_SLOT
                                    : MnemosynePayloads.LecternAction.ACT_MGR_REQUEST_CLICK_TARGET, sv.index(), arg);
                        }
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean handleSettingsClick(double mx, double my, int wx, int ww, int bottomY) {
        if (!menu.isWireless())
            return false;
        int divX = wx + ww - 46;
        int gx = divX + 4;
        int gy = bottomY + 42;
        for (int i = 0; i < 4; i++) {
            int bx = gx + (i % 2) * 20;
            int by = gy + (i / 2) * 20;
            if (MultiblockGuiDraw.isInside(mx, my, bx, by, 18, 18)) {
                sendAct(MnemosynePayloads.LecternAction.ACT_WIRELESS_TOGGLE, i, "");
                return true;
            }
        }
        return false;
    }

    private List<MnemosyneUnitConfigMenu.InputReserve> getEditedQuantumReserves() {
        if (!editIsQuantum || editUnit == null || editSlotIdx < 0)
            return List.of();
        for (var u : menu.getClientQuantumUnits()) {
            if (u.pos().equals(editUnit.pos())) {
                for (var sv : u.slots()) {
                    if (sv.index() == editSlotIdx)
                        return sv.inputReserves();
                }
            }
        }
        return List.of();
    }

    private boolean isEditedSlotEnabled() {
        if (editUnit == null || editSlotIdx < 0)
            return true;
        List<MnemosynePayloads.ManagerUnitView> units = editIsQuantum ? menu.getClientQuantumUnits()
                : menu.getClientRequestUnits();
        for (var u : units) {
            if (u.pos().equals(editUnit.pos())) {
                for (var sv : u.slots()) {
                    if (sv.index() == editSlotIdx)
                        return sv.enabled();
                }
            }
        }
        return true;
    }

    private void sendManagerSlotConfig(boolean enabled) {
        sendManagerSlotConfig(enabled, false);
    }

    private void sendManagerSlotConfig(boolean enabled, boolean toggled) {
        if (editUnit == null || editSlotIdx < 0)
            return;
        long vA = parsePositiveLong(mgrValABox != null ? mgrValABox.getValue() : "0", 0L);
        long vB = parsePositiveLong(mgrValBBox != null ? mgrValBBox.getValue() : "0", 0L);
        var p = editUnit.pos();
        String unitPrefix = p.getX() + "," + p.getY() + "," + p.getZ() + "," + (editUnit.external() ? "1" : "0");
        String base = unitPrefix + "," + (enabled ? "1" : "0");
        if (editIsQuantum) {
            sendAct(MnemosynePayloads.LecternAction.ACT_MGR_QUANTUM_CONFIG, editSlotIdx,
                    base + "," + vA + "," + (toggled ? "1" : "0"));
            var reserves = getEditedQuantumReserves();
            if (!toggled && !reserves.isEmpty() && editInputIdx < reserves.size()) {
                sendAct(MnemosynePayloads.LecternAction.ACT_MGR_QUANTUM_INPUT_RESERVE, editSlotIdx,
                        unitPrefix + "," + editInputIdx + "," + vB);
            }
        } else {
            sendAct(MnemosynePayloads.LecternAction.ACT_MGR_REQUEST_CONFIG, editSlotIdx,
                    base + "," + Math.max(1L, vA) + "," + Math.max(1L, vB));
        }
    }

    private boolean handleStonecutterClick(double mx, double my, int wx, int ww, int bottomY) {
        var st = menu.getClientState();
        List<ItemStack> previews = st != null ? st.stonecutterPreviews() : List.of();
        int gx = wx + 28;
        int gy = bottomY + 12;
        int cols = Math.max(3, (ww - 62) / 18);
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = (stonecutScroll + r) * cols + c;
                if (idx >= previews.size())
                    break;
                if (MultiblockGuiDraw.isInside(mx, my, gx + c * 18, gy + r * 18, 18, 18)) {
                    menu.setSelectedStonecutterIndexClient(idx);
                    sendAct(MnemosynePayloads.LecternAction.ACT_STONECUT_IDX, idx, "");
                    return true;
                }
            }
        }
        return false;
    }

    private boolean handleLoomClick(double mx, double my, int wx, int ww, int bottomY) {
        var st = menu.getClientState();
        List<String> names = st != null ? st.loomPatternNames() : List.of();
        int gx = wx + 28;
        int gy = bottomY + 12;
        int cols = Math.max(4, (ww - 62) / 18);
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < cols; c++) {
                int idx = (loomScroll + r) * cols + c;
                if (idx >= names.size())
                    break;
                if (MultiblockGuiDraw.isInside(mx, my, gx + c * 18, gy + r * 18, 18, 18)) {
                    menu.setSelectedLoomIndexClient(idx);
                    sendAct(MnemosynePayloads.LecternAction.ACT_LOOM_SELECT, idx, "");
                    return true;
                }
            }
        }
        return false;
    }

    private boolean handleEnchantingClick(double mx, double my, int button, int wx, int ww, int bottomY) {
        var st = menu.getClientState();
        boolean selfMode = st != null && st.selfSelectEnchant();
        boolean hasApoth = st != null && st.hasApothic();

        if (MultiblockGuiDraw.isInside(mx, my, wx + 5, bottomY + 5, 16, 13)) {
            sendAct(MnemosynePayloads.LecternAction.ACT_TOGGLE_ENCH_MODE, 0, "");
            return true;
        }
        if (hasApoth) {
            for (int p = 0; p < 3; p++) {
                int px = wx + ww - 66 + p * 21;
                if (MultiblockGuiDraw.isInside(mx, my, px, bottomY + 5, 19, 12)) {
                    sendAct(button == 1 ? MnemosynePayloads.LecternAction.ACT_SAVE_PRESET
                            : MnemosynePayloads.LecternAction.ACT_LOAD_PRESET, p, "");
                    return true;
                }
            }
        }

        if (!selfMode) {
            int bx = wx + 28;
            int bw = hasApoth ? Math.max(66, (ww - 36) / 2) : (ww - 34);
            for (int i = 0; i < 3; i++) {
                if (MultiblockGuiDraw.isInside(mx, my, bx, bottomY + 21 + i * 22, bw, 19)) {
                    sendAct(MnemosynePayloads.LecternAction.ACT_ENCHANT_VANILLA, i, "");
                    return true;
                }
            }
            if (hasApoth) {
                int ax = bx + bw + 4;
                int aw = wx + ww - 4 - ax;
                float step = hasShiftDown() ? 10f : 5f;
                for (int i = 0; i < 4; i++) {
                    int ry = bottomY + 21 + i * 16;
                    float delta = 0f;
                    if (MultiblockGuiDraw.isInside(mx, my, ax, ry, 11, 14))
                        delta = -step;
                    else if (MultiblockGuiDraw.isInside(mx, my, ax + aw - 11, ry, 11, 14))
                        delta = step;
                    if (delta != 0f) {
                        if (i == 0)
                            apEterna = Mth.clamp(apEterna + delta, 0f, 50f);
                        else if (i == 1)
                            apQuanta = Mth.clamp(apQuanta + delta, 0f, 100f);
                        else if (i == 2)
                            apArcana = Mth.clamp(apArcana + delta, 0f, 100f);
                        else
                            apRect = Mth.clamp(apRect + delta, 0f, 100f);
                        sendApothicUpdate();
                        return true;
                    }
                }
            }
        } else {
            List<Holder.Reference<Enchantment>> list = getFilteredCompatibleEnchantments();
            int lx = wx + 28;
            int ly = bottomY + 32;
            int lw = Math.max(60, ww - 76);
            for (int i = 0; i < 4; i++) {
                int idx = enchListScroll + i;
                if (idx >= list.size())
                    break;
                if (MultiblockGuiDraw.isInside(mx, my, lx, ly + i * 14, lw, 13)) {
                    selectedEnchId = list.get(idx).key().location();
                    selectedEnchLevel = Math.min(selectedEnchLevel,
                            Math.max(1, list.get(idx).value().getMaxLevel() + (hasApoth ? 3 : 0)));
                    return true;
                }
            }
            int rx = wx + ww - 44;
            if (MultiblockGuiDraw.isInside(mx, my, rx, bottomY + 32, 13, 14)) {
                selectedEnchLevel = Math.max(1, selectedEnchLevel - 1);
                return true;
            }
            if (MultiblockGuiDraw.isInside(mx, my, rx + 26, bottomY + 32, 13, 14)) {
                selectedEnchLevel = Math.min(10, selectedEnchLevel + 1);
                return true;
            }
            if (MultiblockGuiDraw.isInside(mx, my, rx, bottomY + 52, 39, 18) && selectedEnchId != null) {
                sendAct(MnemosynePayloads.LecternAction.ACT_ENCHANT_SELF, selectedEnchLevel, selectedEnchId.toString());
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (patAmtPopupOpen) {
            if (patAmtBox != null)
                patAmtBox.mouseDragged(mx, my, button, dx, dy);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        if (patAmtPopupOpen) {
            if (patAmtBox != null)
                patAmtBox.mouseReleased(mx, my, button);
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (patAmtPopupOpen) {
            return true;
        }
        int delta = scrollY > 0 ? -1 : 1;
        int tab = menu.getActiveTab();
        int bottomY = topPos + imageHeight - BOTTOM_H;
        int wx = leftPos + workLeftRel();
        int ww = workWidth();

        if (isFullListTab(tab)) {
            patAccessScroll = Math.max(0, patAccessScroll + delta);
            return true;
        }
        if (tab == MnemosyneLecternMenu.TAB_PATTERN_ENC) {
            var st = menu.getClientState();
            boolean isProc = menu.getPatternMode() == MnemosyneLecternMenu.PAT_MODE_PROCESSING;
            // In Processing mode: Shift/Ctrl+Scroll adjusts item amount; plain Scroll
            // scrolls the 81-in / 27-out grid!
            boolean wantAdjustAmt = !isProc || hasShiftDown() || hasControlDown();
            if (wantAdjustAmt) {
                for (GhostTarget gt : getPatternGhostTargets()) {
                    if ((gt.targetKind == 0 || gt.targetKind == 1)
                            && MultiblockGuiDraw.isInside(mx, my, gt.area.getX(), gt.area.getY(), gt.area.getWidth(),
                                    gt.area.getHeight())) {
                        List<ItemStack> src = gt.targetKind == 0
                                ? (st != null ? st.patternInputStacks() : List.of())
                                : (st != null ? st.patternOutputStacks() : List.of());
                        ItemStack cur = gt.slotIndex < src.size() ? src.get(gt.slotIndex) : ItemStack.EMPTY;
                        GenericStack gs = GenericStack.unwrapItemStack(cur);
                        long curAmt = gs != null ? gs.amount() : cur.getCount();
                        if (curAmt > 0) {
                            long step = (hasShiftDown() && hasControlDown()) ? 1000L
                                    : (hasControlDown() ? 64L : (hasShiftDown() ? (isProc ? 1L : 64L) : 1L));
                            long nextAmt = Math.max(1L, curAmt + (scrollY > 0 ? step : -step));
                            PacketDistributor.sendToServer(new MnemosynePayloads.LecternGhostSlot(
                                    gt.targetKind == 0 ? 3 : 4, gt.slotIndex, null, nextAmt));
                            return true;
                        }
                    }
                }
            }
            if (isProc && MultiblockGuiDraw.isInside(mx, my, wx, bottomY + 18, ww - 24, 58)) {
                int[] procLayout = computeProcessingLayout(ww);
                int inCols = procLayout[0];
                int outCols = procLayout[1];
                int inSplitX = wx + 5 + inCols * 18 + 6;
                if (mx < inSplitX) {
                    int maxIn = Math.max(0, (MnemosyneLecternMenu.PATTERN_INPUT_SLOTS + inCols - 1) / inCols - 3);
                    patInScroll = Mth.clamp(patInScroll + delta, 0, maxIn);
                } else {
                    int maxOut = Math.max(0, (MnemosyneLecternMenu.PATTERN_OUTPUT_SLOTS + outCols - 1) / outCols - 3);
                    patOutScroll = Mth.clamp(patOutScroll + delta, 0, maxOut);
                }
                return true;
            }
        }
        if (MultiblockGuiDraw.isInside(mx, my, wx, bottomY + 3, ww, 90)) {
            switch (tab) {
                case MnemosyneLecternMenu.TAB_CELL_WORKBENCH -> {
                    cellWbScroll = Math.max(0, cellWbScroll + delta);
                    return true;
                }
                case MnemosyneLecternMenu.TAB_REQUEST_MGR -> {
                    reqMgrScroll = Math.max(0, reqMgrScroll + delta);
                    return true;
                }
                case MnemosyneLecternMenu.TAB_QUANTUM_MGR -> {
                    qcMgrScroll = Math.max(0, qcMgrScroll + delta);
                    return true;
                }
                case MnemosyneLecternMenu.TAB_STONECUTTER -> {
                    stonecutScroll = Math.max(0, stonecutScroll + delta);
                    return true;
                }
                case MnemosyneLecternMenu.TAB_LOOM -> {
                    loomScroll = Math.max(0, loomScroll + delta);
                    return true;
                }
                case MnemosyneLecternMenu.TAB_ENCHANTING -> {
                    enchListScroll = Math.max(0, enchListScroll + delta);
                    return true;
                }
                case MnemosyneLecternMenu.TAB_SETTINGS -> {
                    List<Slot> upgSlots = menu.getSlots(SlotSemantics.UPGRADE);
                    List<Slot> vcSlots = menu.getSlots(SlotSemantics.VIEW_CELL);
                    int rightReserve = menu.isWireless() ? 50 : 8;
                    int upgCols = Math.max(5, (ww - rightReserve - 10) / 18);
                    int totalUpgRows = upgSlots.isEmpty() ? 0 : (upgSlots.size() + upgCols - 1) / upgCols;
                    int visUpgRows = Math.min(2, totalUpgRows);
                    int maxVcRows = (visUpgRows <= 1 || upgSlots.isEmpty()) ? 2 : 1;
                    int totalVcRows = vcSlots.isEmpty() ? 0 : (vcSlots.size() + upgCols - 1) / upgCols;
                    boolean upgCanScroll = totalUpgRows > 2;
                    boolean vcCanScroll = totalVcRows > maxVcRows;
                    int vcSplitY = upgSlots.isEmpty() ? (bottomY + 3)
                            : (visUpgRows <= 1 ? (bottomY + 37) : (bottomY + 55));

                    if (vcCanScroll && (!upgCanScroll || my >= vcSplitY)) {
                        settingsVcScroll = Mth.clamp(settingsVcScroll + delta, 0, Math.max(0, totalVcRows - maxVcRows));
                    } else if (upgCanScroll) {
                        settingsUpgScroll = Mth.clamp(settingsUpgScroll + delta, 0, Math.max(0, totalUpgRows - 2));
                    }
                    positionSettingsTabSlots();
                    return true;
                }
                default -> {
                }
            }
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (addonConvPopupTarget >= 0) {
            if (keyCode == 256) {
                addonConvPopupTarget = -1;
                return true;
            }
            return true;
        }
        if (patAmtPopupOpen) {
            if (keyCode == 256) { // ESC
                closePatAmtPopup();
                return true;
            }
            if (keyCode == 257 || keyCode == 335) { // ENTER / KP_ENTER
                confirmPatAmtPopup();
                return true;
            }
            if (patAmtBox != null) {
                patAmtBox.keyPressed(keyCode, scanCode, modifiers);
            }
            return true;
        }
        if (isAuxEditBoxFocused()) {
            if (keyCode == 256) {
                clearAuxFocus();
                return true;
            }
            if (keyCode == 257
                    && (mgrValABox != null && mgrValABox.isFocused() || mgrValBBox != null && mgrValBBox.isFocused())) {
                sendManagerSlotConfig(isEditedSlotEnabled());
                return true;
            }
            if (anvilNameBox != null && anvilNameBox.isFocused())
                return anvilNameBox.keyPressed(keyCode, scanCode, modifiers);
            if (enchSearchBox != null && enchSearchBox.isFocused())
                return enchSearchBox.keyPressed(keyCode, scanCode, modifiers);
            if (mgrValABox != null && mgrValABox.isFocused())
                return mgrValABox.keyPressed(keyCode, scanCode, modifiers);
            if (mgrValBBox != null && mgrValBBox.isFocused())
                return mgrValBBox.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (patAmtPopupOpen) {
            return patAmtBox != null && patAmtBox.charTyped(codePoint, modifiers);
        }
        if (isAuxEditBoxFocused()) {
            if (anvilNameBox != null && anvilNameBox.isFocused())
                return anvilNameBox.charTyped(codePoint, modifiers);
            if (enchSearchBox != null && enchSearchBox.isFocused())
                return enchSearchBox.charTyped(codePoint, modifiers);
            if (mgrValABox != null && mgrValABox.isFocused())
                return mgrValABox.charTyped(codePoint, modifiers);
            if (mgrValBBox != null && mgrValBBox.isFocused())
                return mgrValBBox.charTyped(codePoint, modifiers);
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    private boolean isAuxEditBoxFocused() {
        return (anvilNameBox != null && anvilNameBox.visible && anvilNameBox.isFocused())
                || (enchSearchBox != null && enchSearchBox.visible && enchSearchBox.isFocused())
                || (mgrValABox != null && mgrValABox.visible && mgrValABox.isFocused())
                || (mgrValBBox != null && mgrValBBox.visible && mgrValBBox.isFocused());
    }

    private void clearAuxFocus() {
        if (anvilNameBox != null)
            anvilNameBox.setFocused(false);
        if (enchSearchBox != null)
            enchSearchBox.setFocused(false);
        if (mgrValABox != null)
            mgrValABox.setFocused(false);
        if (mgrValBBox != null)
            mgrValBBox.setFocused(false);
    }

    // ==================== GuideME Help Override ====================

    @Override
    protected void openHelp() {
        GuideMeBridge.openPage(getPlayer(), "sakuramemorial/multiblocks/mnemosyne_athenaeum.md");
    }

    // ==================== Public JEI Integration Hooks ====================

    public record GhostTarget(int targetKind, int slotIndex, Rect2i area) {
    }

    public record GhostIngredientHit(GenericStack stack, Rect2i area) {
    }

    private int addonPopupX() {
        return leftPos + (imageWidth - ADDON_POPUP_W) / 2;
    }

    private int addonPopupY() {
        return topPos + (imageHeight - ADDON_POPUP_H) / 2;
    }

    private void openAddonConvPopup(int target) {
        var st = menu.getClientState();
        List<GenericStack> ins = new ArrayList<>();
        List<GenericStack> outs = new ArrayList<>();
        if (st != null) {
            for (ItemStack raw : st.patternInputStacks()) {
                GenericStack gs = unwrapDisplayStack(raw);
                if (gs != null && gs.what() != null)
                    ins.add(gs);
            }
            for (ItemStack raw : st.patternOutputStacks()) {
                GenericStack gs = unwrapDisplayStack(raw);
                if (gs != null && gs.what() != null)
                    outs.add(gs);
            }
        }
        if (ins.isEmpty() && outs.isEmpty()) {
            sendAct(MnemosynePayloads.LecternAction.ACT_CONVERT_ADDON_PATTERN, target, "");
            return;
        }
        this.addonPopupInputs = ins;
        this.addonPopupOutputs = outs;
        this.advAeDirOverrides.clear();
        this.ae2ltIgnoreIn.clear();
        this.ae2ltIgnoreOut.clear();
        this.addonConvPopupTarget = target;
    }

    private void renderAddonConvPopup(GuiGraphics g, int mx, int my) {
        int px = addonPopupX();
        int py = addonPopupY();
        g.pose().pushPose();
        g.pose().translate(0, 0, 350);

        g.fill(px - 2, py - 2, px + ADDON_POPUP_W + 2, py + ADDON_POPUP_H + 2, 0xCC0D0916);
        g.fill(px, py, px + ADDON_POPUP_W, py + ADDON_POPUP_H, 0xFF231832);
        g.renderOutline(px, py, ADDON_POPUP_W, ADDON_POPUP_H, 0xFFB07CE0);

        boolean isAdvAe = addonConvPopupTarget == 0;
        Component hdr = Component.translatable(isAdvAe
                ? "gui.sakuramemorial.lectern.conv.popup.adv_ae_title"
                : "gui.sakuramemorial.lectern.conv.popup.ae2lt_title");
        g.drawString(font, MultiblockGuiDraw.truncPx(font, hdr.getString(), ADDON_POPUP_W - 12),
                px + 6, py + 6, 0xFFFCE2F4, false);

        Component hint = Component.translatable(isAdvAe
                ? "gui.sakuramemorial.lectern.conv.popup.adv_ae_hint"
                : "gui.sakuramemorial.lectern.conv.popup.ae2lt_hint");
        MultiblockGuiDraw.drawScaled(g, font,
                MultiblockGuiDraw.truncPx(font, hint.getString(), Math.round((ADDON_POPUP_W - 12) / 0.72F)),
                px + 6, py + 17, 0.72F, 0xFFC8B0DE, false);

        // Input grid (max 18 visible: 9x2)
        int inY = py + 30;
        int maxIn = Math.min(18, addonPopupInputs.size());
        List<Component> hoverTip = null;
        for (int i = 0; i < maxIn; i++) {
            int sx = px + 8 + (i % 9) * 20;
            int sy = inY + (i / 9) * 22;
            boolean hov = MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18);
            boolean active = isAdvAe ? advAeDirOverrides.containsKey(i) : ae2ltIgnoreIn.contains(i);
            g.fill(sx, sy, sx + 18, sy + 18, active ? 0xFF4F2E6E : (hov ? 0xFF392850 : 0xFF1A1226));
            g.renderOutline(sx, sy, 18, 18, active ? 0xFFFF9CE0 : (hov ? 0xFFB580E0 : 0xFF563C74));
            appeng.api.client.AEKeyRendering.drawInGui(minecraft, g, sx + 1, sy + 1, addonPopupInputs.get(i).what());
            if (active) {
                // Crisp top-right indicator dot above slot border (never occluded by item icon)
                g.fill(sx + 13, sy + 1, sx + 17, sy + 5, isAdvAe ? 0xFFFFEE55 : 0xFF66FFFF);
            }
            if (hov) {
                hoverTip = buildAddonSlotTooltip(addonPopupInputs.get(i).what(), isAdvAe, true, i);
            }
        }

        // Output grid for AE2LT (max 9 visible: 9x1)
        if (!isAdvAe && !addonPopupOutputs.isEmpty()) {
            int outLblY = py + 78;
            MultiblockGuiDraw.drawScaled(g, font,
                    Component.translatable("gui.sakuramemorial.lectern.conv.popup.outputs").getString(),
                    px + 8, outLblY, 0.72F, 0xFFB8E8FF, false);
            int outY = outLblY + 10;
            int maxOut = Math.min(9, addonPopupOutputs.size());
            for (int i = 0; i < maxOut; i++) {
                int sx = px + 8 + i * 20;
                int sy = outY;
                boolean hov = MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18);
                boolean active = ae2ltIgnoreOut.contains(i);
                g.fill(sx, sy, sx + 18, sy + 18, active ? 0xFF2E4F6E : (hov ? 0xFF283950 : 0xFF1A1226));
                g.renderOutline(sx, sy, 18, 18, active ? 0xFF88E4FF : (hov ? 0xFF80B5E0 : 0xFF563C74));
                appeng.api.client.AEKeyRendering.drawInGui(minecraft, g, sx + 1, sy + 1,
                        addonPopupOutputs.get(i).what());
                if (active) {
                    g.fill(sx + 13, sy + 1, sx + 17, sy + 5, 0xFF66FFFF);
                }
                if (hov) {
                    hoverTip = buildAddonSlotTooltip(addonPopupOutputs.get(i).what(), false, false, i);
                }
            }
        }

        // Bottom buttons: Confirm & Cancel
        int btnY = py + ADDON_POPUP_H - 24;
        MultiblockGuiDraw.drawDarkButton(g, font, px + 8, btnY, 86, 18,
                Component.translatable("gui.sakuramemorial.lectern.conv.popup.confirm").getString(),
                MultiblockGuiDraw.isInside(mx, my, px + 8, btnY, 86, 18), true, 0xFF5AE896, 0xFFA6FFD0);
        MultiblockGuiDraw.drawDarkButton(g, font, px + ADDON_POPUP_W - 94, btnY, 86, 18,
                Component.translatable("gui.sakuramemorial.lectern.conv.popup.cancel").getString(),
                MultiblockGuiDraw.isInside(mx, my, px + ADDON_POPUP_W - 94, btnY, 86, 18), false, 0xFF9C72BA,
                0xFFFFD8EC);

        g.pose().popPose();

        if (hoverTip != null) {
            g.pose().pushPose();
            g.pose().translate(0, 0, 450);
            g.renderComponentTooltip(font, hoverTip, mx, my);
            g.pose().popPose();
        }
    }

    private List<Component> buildAddonSlotTooltip(AEKey key, boolean isAdvAe, boolean isInput, int index) {
        List<Component> lines = new ArrayList<>();
        lines.add(key.getDisplayName().copy().withStyle(ChatFormatting.WHITE));
        if (isAdvAe) {
            net.minecraft.core.Direction dir = advAeDirOverrides.get(index);
            Component dirVal = dir == null
                    ? Component.translatable("gui.sakuramemorial.lectern.conv.dir.none").withStyle(ChatFormatting.GRAY)
                    : Component.translatable("gui.sakuramemorial.lectern.conv.dir." + dir.getName())
                            .withStyle(ChatFormatting.YELLOW);
            lines.add(Component.translatable("gui.sakuramemorial.lectern.conv.tip.direction", dirVal)
                    .withStyle(ChatFormatting.AQUA));
            lines.add(Component.translatable("gui.sakuramemorial.lectern.conv.popup.adv_ae_hint")
                    .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            boolean ignore = isInput ? ae2ltIgnoreIn.contains(index) : ae2ltIgnoreOut.contains(index);
            Component modeVal = Component.translatable(ignore
                    ? "gui.sakuramemorial.lectern.conv.mode.id_only"
                    : "gui.sakuramemorial.lectern.conv.mode.strict")
                    .withStyle(ignore ? ChatFormatting.AQUA : ChatFormatting.GRAY);
            lines.add(Component.translatable("gui.sakuramemorial.lectern.conv.tip.match_mode", modeVal)
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
            lines.add(Component.translatable("gui.sakuramemorial.lectern.conv.popup.ae2lt_hint")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        return lines;
    }

    private boolean handleAddonConvPopupClick(double mx, double my, int button) {
        int px = addonPopupX();
        int py = addonPopupY();
        if (!MultiblockGuiDraw.isInside(mx, my, px, py, ADDON_POPUP_W, ADDON_POPUP_H)) {
            addonConvPopupTarget = -1;
            return true;
        }
        boolean isAdvAe = addonConvPopupTarget == 0;
        int inY = py + 30;
        int maxIn = Math.min(18, addonPopupInputs.size());
        for (int i = 0; i < maxIn; i++) {
            int sx = px + 8 + (i % 9) * 20;
            int sy = inY + (i / 9) * 22;
            if (MultiblockGuiDraw.isInside(mx, my, sx, sy, 18, 18)) {
                if (isAdvAe) {
                    if (button == 1) {
                        advAeDirOverrides.remove(i);
                    } else {
                        net.minecraft.core.Direction cur = advAeDirOverrides.get(i);
                        net.minecraft.core.Direction[] dirs = net.minecraft.core.Direction.values();
                        if (cur == null) {
                            advAeDirOverrides.put(i, dirs[0]);
                        } else if (cur.ordinal() + 1 < dirs.length) {
                            advAeDirOverrides.put(i, dirs[cur.ordinal() + 1]);
                        } else {
                            advAeDirOverrides.remove(i);
                        }
                    }
                } else {
                    if (!ae2ltIgnoreIn.remove(i))
                        ae2ltIgnoreIn.add(i);
                }
                return true;
            }
        }
        if (!isAdvAe && !addonPopupOutputs.isEmpty()) {
            int outY = py + 88;
            int maxOut = Math.min(9, addonPopupOutputs.size());
            for (int i = 0; i < maxOut; i++) {
                int sx = px + 8 + i * 20;
                if (MultiblockGuiDraw.isInside(mx, my, sx, outY, 18, 18)) {
                    if (!ae2ltIgnoreOut.remove(i))
                        ae2ltIgnoreOut.add(i);
                    return true;
                }
            }
        }
        int btnY = py + ADDON_POPUP_H - 24;
        if (MultiblockGuiDraw.isInside(mx, my, px + 8, btnY, 86, 18)) {
            String opts;
            if (isAdvAe) {
                StringBuilder sb = new StringBuilder();
                if (!advAeDirOverrides.isEmpty()) {
                    sb.append("dir:");
                    boolean first = true;
                    for (var e : advAeDirOverrides.entrySet()) {
                        if (!first)
                            sb.append(',');
                        first = false;
                        sb.append(e.getKey()).append('=').append(e.getValue().getName());
                    }
                }
                opts = sb.toString();
            } else {
                StringBuilder sb = new StringBuilder();
                if (!ae2ltIgnoreIn.isEmpty()) {
                    sb.append("in:");
                    boolean first = true;
                    for (int idx : ae2ltIgnoreIn) {
                        if (!first)
                            sb.append(',');
                        first = false;
                        sb.append(idx);
                    }
                }
                if (!ae2ltIgnoreOut.isEmpty()) {
                    if (!sb.isEmpty())
                        sb.append(';');
                    sb.append("out:");
                    boolean first = true;
                    for (int idx : ae2ltIgnoreOut) {
                        if (!first)
                            sb.append(',');
                        first = false;
                        sb.append(idx);
                    }
                }
                opts = sb.toString();
            }
            sendAct(MnemosynePayloads.LecternAction.ACT_CONVERT_ADDON_PATTERN, addonConvPopupTarget, opts);
            addonConvPopupTarget = -1;
            return true;
        }
        if (MultiblockGuiDraw.isInside(mx, my, px + ADDON_POPUP_W - 94, btnY, 86, 18)) {
            addonConvPopupTarget = -1;
            return true;
        }
        return true;
    }

    @Nullable
    private static GenericStack unwrapDisplayStack(@Nullable ItemStack raw) {
        if (raw == null || raw.isEmpty())
            return null;
        GenericStack unwrapped = GenericStack.unwrapItemStack(raw);
        return unwrapped != null ? unwrapped : GenericStack.fromItemStack(raw);
    }

    @Nullable
    public GhostIngredientHit getGhostIngredientUnderMouse(double mouseX, double mouseY) {
        var st = menu.getClientState();
        if (st == null) {
            return null;
        }
        for (GhostTarget gt : getPatternGhostTargets()) {
            Rect2i r = gt.area();
            if (mouseX >= r.getX() && mouseX < r.getX() + r.getWidth()
                    && mouseY >= r.getY() && mouseY < r.getY() + r.getHeight()) {
                List<ItemStack> list = switch (gt.targetKind()) {
                    case 0 -> st.patternInputStacks();
                    case 1 -> st.patternOutputStacks();
                    case 2 -> st.cellConfigStacks();
                    default -> null;
                };
                if (list != null && gt.slotIndex() >= 0 && gt.slotIndex() < list.size()) {
                    GenericStack gs = unwrapDisplayStack(list.get(gt.slotIndex()));
                    if (gs != null && gs.what() != null) {
                        return new GhostIngredientHit(gs, r);
                    }
                }
                return null;
            }
        }
        return null;
    }

    public List<GhostTarget> getPatternGhostTargets() {
        List<GhostTarget> list = new ArrayList<>();
        int tab = menu.getActiveTab();
        int bottomY = topPos + imageHeight - BOTTOM_H;
        int wx = leftPos + workLeftRel();
        int ww = workWidth();

        if (tab == MnemosyneLecternMenu.TAB_PATTERN_ENC) {
            int mode = menu.getPatternMode();
            int gx = wx + 5;
            int gy = bottomY + 21;
            if (mode == MnemosyneLecternMenu.PAT_MODE_CRAFTING) {
                for (int i = 0; i < 9; i++) {
                    list.add(new GhostTarget(0, i, new Rect2i(gx + (i % 3) * 18, gy + (i / 3) * 18, 18, 18)));
                }
                list.add(new GhostTarget(1, 0, new Rect2i(gx + 70, gy + 18, 18, 18)));
            } else if (mode == MnemosyneLecternMenu.PAT_MODE_PROCESSING) {
                int[] procLayout = computeProcessingLayout(ww);
                int inCols = procLayout[0];
                int outCols = procLayout[1];
                int inTotalRows = (MnemosyneLecternMenu.PATTERN_INPUT_SLOTS + inCols - 1) / inCols;
                int outTotalRows = (MnemosyneLecternMenu.PATTERN_OUTPUT_SLOTS + outCols - 1) / outCols;
                patInScroll = Mth.clamp(patInScroll, 0, Math.max(0, inTotalRows - 3));
                patOutScroll = Mth.clamp(patOutScroll, 0, Math.max(0, outTotalRows - 3));
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < inCols; c++) {
                        int idx = (patInScroll + r) * inCols + c;
                        if (idx >= MnemosyneLecternMenu.PATTERN_INPUT_SLOTS)
                            break;
                        list.add(new GhostTarget(0, idx, new Rect2i(gx + c * 18, gy + r * 18, 18, 18)));
                    }
                }
                int outX = gx + inCols * 18 + 7;
                for (int r = 0; r < 3; r++) {
                    for (int c = 0; c < outCols; c++) {
                        int idx = (patOutScroll + r) * outCols + c;
                        if (idx >= MnemosyneLecternMenu.PATTERN_OUTPUT_SLOTS)
                            break;
                        list.add(new GhostTarget(1, idx, new Rect2i(outX + c * 18, gy + r * 18, 18, 18)));
                    }
                }
            } else if (mode == MnemosyneLecternMenu.PAT_MODE_STONECUTTING) {
                list.add(new GhostTarget(0, 0, new Rect2i(gx + 10, gy + 18, 18, 18)));
                list.add(new GhostTarget(1, 0, new Rect2i(gx + 64, gy + 18, 18, 18)));
            } else if (mode == MnemosyneLecternMenu.PAT_MODE_SMITHING) {
                for (int i = 0; i < 3; i++) {
                    list.add(new GhostTarget(0, i, new Rect2i(gx + i * 20, gy + 18, 18, 18)));
                }
                list.add(new GhostTarget(1, 0, new Rect2i(gx + 76, gy + 18, 18, 18)));
            }
        } else if (tab == MnemosyneLecternMenu.TAB_CELL_WORKBENCH) {
            int gridCols = getCellWorkbenchCols();
            int gx = wx + 47;
            int gy = bottomY + 23;
            int totalRows = (MnemosyneLecternMenu.CELL_CONFIG_SLOTS + gridCols - 1) / gridCols;
            cellWbScroll = Mth.clamp(cellWbScroll, 0, Math.max(0, totalRows - 3));
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < gridCols; c++) {
                    int idx = (cellWbScroll + r) * gridCols + c;
                    if (idx >= MnemosyneLecternMenu.CELL_CONFIG_SLOTS)
                        break;
                    list.add(new GhostTarget(2, idx, new Rect2i(gx + c * 18, gy + r * 18, 18, 18)));
                }
            }
        }
        return list;
    }

    private static int[] computeProcessingLayout(int ww) {
        // Reserve: left margin 5 + two 5px scrollbars + gaps (13px) + right
        // blank/encoded column (26px) = 44px
        int availCols = Math.max(4, (ww - 44) / 18);
        int outCols = availCols >= 7 ? 2 : 1;
        int inCols = Math.min(9, Math.max(3, availCols - outCols));
        return new int[] { inCols, outCols };
    }

    private int getCellWorkbenchCols() {
        return Math.max(5, (workWidth() - 57) / 18);
    }

    public List<Rect2i> getExtraJeiAreas() {
        List<Rect2i> areas = new ArrayList<>();
        for (Rect2i z : super.getExclusionZones()) {
            // Filter out parked off-screen AE2 upgrade/viewCell widgets
            if (z.getX() > -1000 && z.getY() > -1000) {
                areas.add(z);
            }
        }
        areas.add(new Rect2i(leftPos - 22, topPos, 22, 188));
        if (!isCharInsidePanel() && !isFullListTab(menu.getActiveTab())) {
            areas.add(new Rect2i(leftPos - CHAR_CARD_W - 4, topPos + imageHeight - BOTTOM_H + 1, CHAR_CARD_W + 4, 94));
        }
        if (menu.getActiveTab() == MnemosyneLecternMenu.TAB_PATTERN_ENC
                && menu.getPatternMode() == MnemosyneLecternMenu.PAT_MODE_PROCESSING) {
            int bottomY = topPos + imageHeight - BOTTOM_H;
            areas.add(new Rect2i(patScaleDockX(), patScaleDockY(bottomY), PAT_SCALE_DOCK_W + 2, PAT_SCALE_DOCK_H));
        }
        return areas;
    }

    // ==================== Internal Helpers ====================

    private record PatAccessRow(boolean isHeader, MnemosynePayloads.PatternProviderView provider, int slotOffset) {
    }

    private List<MnemosynePayloads.PatternProviderView> getFilteredPatternProviders(String query) {
        List<MnemosynePayloads.PatternProviderView> raw = menu.getClientPatternProviders();
        List<MnemosynePayloads.PatternProviderView> all = raw;
        if (menu.getActiveTab() == MnemosyneLecternMenu.TAB_PANTHEON_MGR && pantheonFilterMode != 0) {
            net.minecraft.world.item.Item wantItem = (pantheonFilterMode == 1
                    ? com.sakurarina.sakuramemorial.block.ModBlocks.PERMAFROST_PANTHEON_MODULE_UNIT.get()
                    : com.sakurarina.sakuramemorial.block.ModBlocks.PERMAFROST_PANTHEON_CATALYST_UNIT.get())
                    .asItem();
            all = new ArrayList<>();
            for (var pv : raw) {
                if (pv.icon() != null && pv.icon().is(wantItem)) {
                    all.add(pv);
                }
            }
        }
        if (query.isEmpty())
            return all;
        List<MnemosynePayloads.PatternProviderView> out = new ArrayList<>();
        for (var pv : all) {
            if (pv.name().toLowerCase(Locale.ROOT).contains(query)) {
                out.add(pv);
                continue;
            }
            boolean hit = false;
            for (ItemStack s : pv.slots()) {
                if (s.isEmpty())
                    continue;
                if (s.getHoverName().getString().toLowerCase(Locale.ROOT).contains(query)) {
                    hit = true;
                    break;
                }
                if (s.getItem() instanceof EncodedPatternItem<?> ep) {
                    ItemStack pOut = ep.getOutput(s);
                    if (!pOut.isEmpty() && pOut.getHoverName().getString().toLowerCase(Locale.ROOT).contains(query)) {
                        hit = true;
                        break;
                    }
                    if (minecraft != null && minecraft.level != null) {
                        IPatternDetails details = PatternDetailsHelper.decodePattern(s, minecraft.level);
                        if (details != null && details.getPrimaryOutput() != null
                                && details.getPrimaryOutput().what() != null
                                && details.getPrimaryOutput().what().getDisplayName().getString()
                                        .toLowerCase(Locale.ROOT).contains(query)) {
                            hit = true;
                            break;
                        }
                    }
                }
            }
            if (hit)
                out.add(pv);
        }
        return out;
    }

    private static List<PatAccessRow> buildPatternAccessRows(
            List<MnemosynePayloads.PatternProviderView> providers, int colsPerRow) {
        List<PatAccessRow> out = new ArrayList<>();
        for (var pv : providers) {
            out.add(new PatAccessRow(true, pv, 0));
            for (int off = 0; off < pv.totalSlots(); off += colsPerRow) {
                out.add(new PatAccessRow(false, pv, off));
            }
        }
        return out;
    }

    private List<Holder.Reference<Enchantment>> getFilteredCompatibleEnchantments() {
        if (minecraft == null || minecraft.level == null)
            return List.of();
        HolderLookup.RegistryLookup<Enchantment> lookup = minecraft.level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT);
        List<Slot> utilIn = menu.getSlots(MnemosyneSlotSemantics.UTIL_IN);
        ItemStack target = !utilIn.isEmpty() ? utilIn.get(0).getItem() : ItemStack.EMPTY;
        String q = enchSearchBox != null ? enchSearchBox.getValue().trim().toLowerCase(Locale.ROOT) : "";

        return lookup.listElements()
                .filter(h -> target.isEmpty() || target.is(Items.BOOK) || target.is(Items.ENCHANTED_BOOK)
                        || target.supportsEnchantment(h))
                .filter(h -> q.isEmpty()
                        || Enchantment.getFullname(h, 1).getString().toLowerCase(Locale.ROOT).contains(q)
                        || h.key().location().toString().toLowerCase(Locale.ROOT).contains(q))
                .sorted(Comparator.comparing(h -> h.key().location().toString()))
                .toList();
    }

    private void parseApothicCsv(String csv) {
        String[] p = csv.split(",");
        if (p.length == 7) {
            try {
                apEterna = Float.parseFloat(p[0]);
                apQuanta = Float.parseFloat(p[1]);
                apArcana = Float.parseFloat(p[2]);
                apRect = Float.parseFloat(p[3]);
                apClues = Integer.parseInt(p[4]);
                apTreasure = Boolean.parseBoolean(p[5]);
                apCurses = Boolean.parseBoolean(p[6]);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    private void sendApothicUpdate() {
        String csv = apEterna + "," + apQuanta + "," + apArcana + "," + apRect + "," + apClues + "," + apTreasure + ","
                + apCurses;
        sendAct(MnemosynePayloads.LecternAction.ACT_SET_APOTHIC, 0, csv);
    }

    private static long parsePositiveLong(String s, long fallback) {
        return SakuraNumberParser.parseLongClamped(s, 0L, Long.MAX_VALUE, fallback);
    }

    private static void sendAct(int action, int intArg, String strArg) {
        PacketDistributor.sendToServer(new MnemosynePayloads.LecternAction(action, intArg, strArg, ItemStack.EMPTY));
    }

    // ==================== Left Toolbar Width Cycle Button ====================

    private class WidthCycleButton extends IconButton {
        WidthCycleButton() {
            super(btn -> cycleWidth(isHandlingRightClick()));
        }

        @Override
        protected Icon getIcon() {
            return Icon.TERMINAL_STYLE_FULL;
        }

        @Override
        public void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
            super.renderWidget(g, mouseX, mouseY, partialTicks);
            String lbl = MnemosyneTerminalWidth.getCurrent().label();
            MultiblockGuiDraw.drawScaled(g, font, lbl, getX() + 3, getY() + 9, 0.65f, 0xFF0B2545, false);
        }

        @Override
        public List<Component> getTooltipMessage() {
            MnemosyneTerminalWidth cur = MnemosyneTerminalWidth.getCurrent();
            return List.of(
                    Component.translatable("gui.sakuramemorial.mnemosyne.terminal_width.title", cur.cols()),
                    Component.translatable("gui.sakuramemorial.mnemosyne.terminal_width.hint")
                            .withStyle(ChatFormatting.GRAY));
        }
    }
}
