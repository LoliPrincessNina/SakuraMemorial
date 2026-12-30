package com.sakurarina.sakuramemorial.menu;

import appeng.api.config.Actionable;
import appeng.api.config.FuzzyMode;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.implementations.blockentities.PatternContainerGroup;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.ITerminalHost;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.ICellWorkbenchItem;
import appeng.api.storage.cells.StorageCell;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.core.definitions.AEItems;
import appeng.helpers.patternprovider.PatternContainer;
import appeng.menu.SlotSemantic;
import appeng.menu.SlotSemantics;
import appeng.menu.me.common.MEStorageMenu;
import appeng.menu.slot.RestrictedInputSlot;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import com.sakurarina.sakuramemorial.compat.advancedae.AdvancedAeBridge;
import com.sakurarina.sakuramemorial.compat.ae2wtlib.Ae2WtLibBridge;
import com.sakurarina.sakuramemorial.compat.apothic.ApothicEnchantingBridge;
import com.sakurarina.sakuramemorial.compat.merequester.MeRequesterBridge;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneKeyHelper;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper;
import com.sakurarina.sakuramemorial.network.MnemosynePayloads;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BannerPatternTags;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BannerPatternItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Wide AE2-native 13-tab Omniterminal menu extending {@link MEStorageMenu}
 * directly for BOTH
 * the <b>Mnemosyne Reading Lectern</b> and the <b>Wireless Mnemosyne
 * Terminal</b> (including AE2WTLib WUT).
 * <p>
 * Inherits 100% of official AE2 terminal functionality (all AEKey types,
 * unlimited incremental sync,
 * auto-crafting, crafting status, sorting, filtering, view cells, upgrades,
 * official {@code ILinkStatus}
 * disconnected overlay, and locked wireless terminal slot) while adding:
 * <ul>
 * <li>4 Player Armor slots + Offhand slot + Wireless Singularity &amp; Trash
 * slots</li>
 * <li>13 complete interactive tabs: Crafting (with auto-refill + JEI), 4-Mode
 * Pattern Encoding (with
 * FakeSlots, decode, JEI &amp; Wonderland/Pantheon/Quantum upload), Full-Height
 * Pattern Access,
 * 63-slot Cell Workbench + cell upgrades, Request Manager (+ ME Requester),
 * Quantum Crafter Manager
 * (+ AdvancedAE), Stonecutter, Smithing, Anvil, Grindstone, Loom, Cartography,
 * Dual-Mode Enchanting
 * (with 3-tier clues &amp; persisted Apothic presets).</li>
 * </ul>
 */
public class MnemosyneLecternMenu extends MEStorageMenu {

    public static final int TAB_CRAFTING = 0;
    public static final int TAB_PATTERN_ENC = 1;
    public static final int TAB_PATTERN_ACCESS = 2;
    public static final int TAB_CELL_WORKBENCH = 3;
    public static final int TAB_REQUEST_MGR = 4;
    public static final int TAB_QUANTUM_MGR = 5;
    public static final int TAB_STONECUTTER = 6;
    public static final int TAB_SMITHING = 7;
    public static final int TAB_ANVIL = 8;
    public static final int TAB_GRINDSTONE = 9;
    public static final int TAB_LOOM = 10;
    public static final int TAB_CARTOGRAPHY = 11;
    public static final int TAB_ENCHANTING = 12;
    public static final int TAB_SETTINGS = 13;
    public static final int TAB_PANTHEON_MGR = 14;
    public static final int TAB_COUNT = 15;

    public static final int PAT_MODE_CRAFTING = 0;
    public static final int PAT_MODE_PROCESSING = 1;
    public static final int PAT_MODE_STONECUTTING = 2;
    public static final int PAT_MODE_SMITHING = 3;

    public static final int PATTERN_INPUT_SLOTS = 81;
    public static final int PATTERN_OUTPUT_SLOTS = 27;
    public static final int CELL_CONFIG_SLOTS = 63;
    public static final int CELL_UPGRADE_SLOTS = 5;

    private final Player player;
    @Nullable
    private final IMnemosyneTerminalHost mnemosyneHost;

    // ==================== Inventories ====================
    private boolean recomputing = false;
    private boolean loadingWorkState = false;
    private final SimpleContainer craftInv = new SimpleContainer(9) {
        @Override
        public void setChanged() {
            super.setChanged();
            recomputeCraftingResult();
            persistWorkState();
        }
    };
    private final SimpleContainer craftResultInv = new SimpleContainer(1);

    private final SimpleContainer patternSlotInv = new SimpleContainer(2) {
        @Override
        public void setChanged() {
            super.setChanged();
            markStateDirty();
            persistWorkState();
        }
    };

    private final SimpleContainer cellWorkbenchInv = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            onWorkbenchCellChanged();
            persistWorkState();
        }
    };

    // Utility inputs (0,1,2) & output (3) for Stonecutter, Smithing, Anvil,
    // Grindstone, Loom, Cartography, Enchanting
    private final SimpleContainer utilInv = new SimpleContainer(4) {
        @Override
        public void setChanged() {
            super.setChanged();
            recomputeUtilityOutput();
            persistWorkState();
        }
    };

    // Trash / Void slot (holds last trashed item for 1-step undo until next item
    // dropped or cleared)
    private final SimpleContainer trashInv = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            persistWorkState();
        }
    };

    // Ghost grids (server authoritative, synced via SyncLecternState)
    private final List<@Nullable GenericStack> patternInputs = new ArrayList<>(PATTERN_INPUT_SLOTS);
    private final List<@Nullable GenericStack> patternOutputs = new ArrayList<>(PATTERN_OUTPUT_SLOTS);

    // ==================== Tab & Feature State ====================
    private int activeTab = TAB_CRAFTING;
    private int patternMode = PAT_MODE_CRAFTING;
    private boolean patternSubstitute = false;
    private boolean patternSubstituteFluids = true;

    private String anvilRenameText = "";
    private int anvilRepairCost = 0;
    private int anvilMaterialUsed = 0;
    private int selectedStonecutterIndex = 0;
    private int selectedLoomIndex = 0;
    private boolean selfSelectEnchantMode = false;
    private ApothicEnchantingBridge.ApothicParams apothicParams = ApothicEnchantingBridge.ApothicParams.DEFAULT_MAX;

    // Enchanting preview cache
    private final int[] enchantCosts = new int[3];
    private final String[] enchantClues = new String[] { "", "", "" };
    @SuppressWarnings("unchecked")
    private final List<EnchantmentInstance>[] cachedEnchantRolls = new List[] { List.of(), List.of(), List.of() };

    // Pattern Access server registry
    private int patternAccessShowMode = 0; // 0 = VISIBLE, 1 = NOT_FULL, 2 = ALL
    private final Long2ObjectOpenHashMap<PatternContainer> providerById = new Long2ObjectOpenHashMap<>();
    private final Map<PatternContainer, Long> idByProvider = new IdentityHashMap<>();
    private final Map<Long, com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity> pantheonUnitById = new HashMap<>();
    private final Map<com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity, Long> idByPantheonUnit = new IdentityHashMap<>();
    private long nextProviderId = 1L;

    // Cell Workbench state
    private boolean cellKeepCopyMode = false;
    private ItemStack lastWorkbenchCell = ItemStack.EMPTY;

    // Sync throttling
    private boolean stateDirty = true;
    private int stateSyncTicker = 0;
    private int extraSyncTicker = 0;
    private int bigAmountSyncTicker = 0;
    private boolean bigAmountFullSyncSent = false;
    private final Map<AEKey, BigInteger> lastSentBigAmounts = new HashMap<>();

    // Client-side mirrors
    private MnemosynePayloads.SyncLecternState clientState = null;
    private List<MnemosynePayloads.PatternProviderView> clientPatternProviders = List.of();
    private int clientPatternShowMode = 0;
    private List<MnemosynePayloads.ManagerUnitView> clientRequestUnits = List.of();
    private List<MnemosynePayloads.ManagerUnitView> clientQuantumUnits = List.of();
    private final Map<AEKey, BigInteger> clientBigAmounts = new HashMap<>();
    @Nullable
    private Runnable bigAmountUpdateListener = null;

    public MnemosyneLecternMenu(int containerId, Inventory inv, ITerminalHost host) {
        super(ModMenus.MNEMOSYNE_LECTERN_TYPE, containerId, inv, host);
        this.player = inv.player;
        this.mnemosyneHost = host instanceof IMnemosyneTerminalHost mh ? mh : null;

        for (int i = 0; i < PATTERN_INPUT_SLOTS; i++)
            patternInputs.add(null);
        for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++)
            patternOutputs.add(null);

        if (mnemosyneHost != null) {
            this.activeTab = mnemosyneHost.getLastActiveTab();
            var presets = mnemosyneHost.getApothicPresets();
            if (presets.length > 0 && presets[0] != null) {
                this.apothicParams = presets[0];
            }
        }

        // 1. Player 4 Armor Slots + Offhand Slot (always visible alongside player
        // inventory!)
        addSlot(new ArmorSlot(inv, 39, EquipmentSlot.HEAD), MnemosyneSlotSemantics.ARMOR_HELMET);
        addSlot(new ArmorSlot(inv, 38, EquipmentSlot.CHEST), MnemosyneSlotSemantics.ARMOR_CHEST);
        addSlot(new ArmorSlot(inv, 37, EquipmentSlot.LEGS), MnemosyneSlotSemantics.ARMOR_LEGS);
        addSlot(new ArmorSlot(inv, 36, EquipmentSlot.FEET), MnemosyneSlotSemantics.ARMOR_BOOTS);
        boolean lockOffhand = mnemosyneHost != null && Integer.valueOf(40).equals(mnemosyneHost.getLockedPlayerSlot());
        addSlot(new OffhandSlot(inv, 40, lockOffhand), MnemosyneSlotSemantics.OFFHAND);

        // 2. Wireless Singularity (active in Tab 13) & Trash slot (active when not
        // Pattern Access)
        if (mnemosyneHost != null && mnemosyneHost.isWirelessTerminal()) {
            InternalInventory singInv = mnemosyneHost.getSingularityInventory();
            if (singInv != null) {
                addSlot(new RestrictedInputSlot(RestrictedInputSlot.PlacableItemType.QE_SINGULARITY, singInv, 0) {
                    @Override
                    public boolean isActive() {
                        return activeTab == TAB_SETTINGS;
                    }
                }, MnemosyneSlotSemantics.SINGULARITY);
            }
            addSlot(new TrashSlot(trashInv, 0), MnemosyneSlotSemantics.TRASH);
        }

        // 3. Tab 0: Real 3x3 Crafting Grid + Crafting Result Slot
        for (int i = 0; i < 9; i++) {
            addSlot(new TabSlot(craftInv, i, TAB_CRAFTING), MnemosyneSlotSemantics.CRAFT_GRID);
        }
        addSlot(new CraftingOutputSlot(craftResultInv, 0), MnemosyneSlotSemantics.CRAFT_RESULT);

        // 4. Tab 1: Pattern Encoding Blank + Encoded Slots
        addSlot(new TabSlot(patternSlotInv, 0, TAB_PATTERN_ENC) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return AEItems.BLANK_PATTERN.is(stack);
            }
        }, MnemosyneSlotSemantics.PATTERN_BLANK);
        addSlot(new TabSlot(patternSlotInv, 1, TAB_PATTERN_ENC) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return PatternDetailsHelper.isEncodedPattern(stack);
            }

            @Override
            public void set(ItemStack stack) {
                super.set(stack);
                if (!stack.isEmpty() && !player.level().isClientSide) {
                    decodeExistingPatternIntoGrid(stack);
                }
            }
        }, MnemosyneSlotSemantics.PATTERN_ENCODED);

        // 5. Tab 3: Cell Workbench Storage Cell Slot + 5 Dynamic Cell Upgrade Slots
        addSlot(new TabSlot(cellWorkbenchInv, 0, TAB_CELL_WORKBENCH) {
            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.getItem() instanceof ICellWorkbenchItem cwi && cwi.isEditable(stack);
            }
        }, MnemosyneSlotSemantics.CELL_WORKBENCH);

        for (int i = 0; i < CELL_UPGRADE_SLOTS; i++) {
            addSlot(new CellUpgradeProxySlot(i), MnemosyneSlotSemantics.CELL_UPGRADE);
        }

        // 6. Tabs 6..12: Utility Inputs (0,1,2) & Output (3)
        addSlot(new TabSlot(utilInv, 0,
                TAB_STONECUTTER, TAB_SMITHING, TAB_ANVIL, TAB_GRINDSTONE, TAB_LOOM, TAB_CARTOGRAPHY, TAB_ENCHANTING),
                MnemosyneSlotSemantics.UTIL_IN);
        addSlot(new TabSlot(utilInv, 1,
                TAB_SMITHING, TAB_ANVIL, TAB_GRINDSTONE, TAB_LOOM, TAB_CARTOGRAPHY),
                MnemosyneSlotSemantics.UTIL_IN);
        addSlot(new TabSlot(utilInv, 2,
                TAB_SMITHING, TAB_LOOM),
                MnemosyneSlotSemantics.UTIL_IN);
        addSlot(new UtilityOutputSlot(utilInv, 3), MnemosyneSlotSemantics.UTIL_OUT);

        if (!player.level().isClientSide && mnemosyneHost != null) {
            loadPersistedWorkState();
        }
    }

    // ==================== Public Accessors ====================

    @Nullable
    public IMnemosyneTerminalHost getMnemosyneHost() {
        return mnemosyneHost;
    }

    public boolean isWireless() {
        return mnemosyneHost != null && mnemosyneHost.isWirelessTerminal();
    }

    public boolean isWut() {
        return mnemosyneHost != null && mnemosyneHost.isWut();
    }

    public int getActiveTab() {
        return activeTab;
    }

    public void setActiveTabLocal(int tab) {
        this.activeTab = Math.max(0, Math.min(TAB_COUNT - 1, tab));
    }

    public int getPatternMode() {
        return clientState != null ? clientState.patternMode() : patternMode;
    }

    public boolean isPatternSubstitute() {
        return clientState != null ? clientState.substitute() : patternSubstitute;
    }

    public boolean isPatternSubstituteFluids() {
        return clientState != null ? clientState.substituteFluids() : patternSubstituteFluids;
    }

    @Nullable
    public MnemosynePayloads.SyncLecternState getClientState() {
        return clientState;
    }

    public List<MnemosynePayloads.PatternProviderView> getClientPatternProviders() {
        return clientPatternProviders;
    }

    public int getClientPatternShowMode() {
        return clientPatternShowMode;
    }

    public List<MnemosynePayloads.ManagerUnitView> getClientRequestUnits() {
        return clientRequestUnits;
    }

    public List<MnemosynePayloads.ManagerUnitView> getClientQuantumUnits() {
        return clientQuantumUnits;
    }

    public int getSelectedStonecutterIndex() {
        return selectedStonecutterIndex;
    }

    public int getSelectedLoomIndex() {
        return selectedLoomIndex;
    }

    public void setSelectedStonecutterIndexClient(int idx) {
        this.selectedStonecutterIndex = Math.max(0, idx);
    }

    public void setSelectedLoomIndexClient(int idx) {
        this.selectedLoomIndex = Math.max(0, idx);
    }

    public void applyLecternStateSync(MnemosynePayloads.SyncLecternState state) {
        this.clientState = state;
        this.activeTab = state.activeTab();
    }

    public void applyPatternAccessSync(MnemosynePayloads.SyncPatternAccess p) {
        this.clientPatternShowMode = p.showMode();
        this.clientPatternProviders = p.providers();
    }

    public void applyManagersSync(MnemosynePayloads.SyncManagers p) {
        this.clientRequestUnits = p.requestUnits();
        this.clientQuantumUnits = p.quantumUnits();
    }

    public void markStateDirty() {
        this.stateDirty = true;
        persistWorkState();
    }

    private void loadPersistedWorkState() {
        if (mnemosyneHost == null || player.level().isClientSide)
            return;
        net.minecraft.nbt.CompoundTag tag = mnemosyneHost.getPersistedWorkState();
        if (tag == null || tag.isEmpty())
            return;
        HolderLookup.Provider regs = player.level().registryAccess();
        loadingWorkState = true;
        try {
            loadContainerFromTag(tag, "CraftInv", craftInv, 9, regs);
            loadContainerFromTag(tag, "PatternSlots", patternSlotInv, 2, regs);
            loadContainerFromTag(tag, "CellWb", cellWorkbenchInv, 1, regs);
            loadContainerFromTag(tag, "UtilInv", utilInv, 3, regs);
            loadContainerFromTag(tag, "TrashInv", trashInv, 1, regs);

            if (tag.contains("PatMode")) {
                this.patternMode = Math.max(0, Math.min(3, tag.getInt("PatMode")));
            }
            if (tag.contains("PatSub")) {
                this.patternSubstitute = tag.getBoolean("PatSub");
            }
            if (tag.contains("PatFluidSub")) {
                this.patternSubstituteFluids = tag.getBoolean("PatFluidSub");
            }
            if (tag.contains("CellCopy")) {
                this.cellKeepCopyMode = tag.getBoolean("CellCopy");
            }
            if (tag.contains("AnvilName")) {
                this.anvilRenameText = tag.getString("AnvilName");
            }
            if (tag.contains("ScIdx")) {
                this.selectedStonecutterIndex = Math.max(0, tag.getInt("ScIdx"));
            }
            if (tag.contains("LoomIdx")) {
                this.selectedLoomIndex = Math.max(0, tag.getInt("LoomIdx"));
            }
            if (tag.contains("PatIn", net.minecraft.nbt.Tag.TAG_LIST)) {
                var list = tag.getList("PatIn", net.minecraft.nbt.Tag.TAG_COMPOUND);
                for (int i = 0; i < PATTERN_INPUT_SLOTS; i++)
                    patternInputs.set(i, null);
                for (int i = 0; i < list.size(); i++) {
                    var entry = list.getCompound(i);
                    int idx = entry.getInt("S");
                    if (idx >= 0 && idx < PATTERN_INPUT_SLOTS) {
                        GenericStack gs = GenericStack.readTag(regs, entry.getCompound("G"));
                        if (gs != null && gs.what() != null && gs.amount() > 0L) {
                            patternInputs.set(idx, gs);
                        }
                    }
                }
            }
            if (tag.contains("PatOut", net.minecraft.nbt.Tag.TAG_LIST)) {
                var list = tag.getList("PatOut", net.minecraft.nbt.Tag.TAG_COMPOUND);
                for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++)
                    patternOutputs.set(i, null);
                for (int i = 0; i < list.size(); i++) {
                    var entry = list.getCompound(i);
                    int idx = entry.getInt("S");
                    if (idx >= 0 && idx < PATTERN_OUTPUT_SLOTS) {
                        GenericStack gs = GenericStack.readTag(regs, entry.getCompound("G"));
                        if (gs != null && gs.what() != null && gs.amount() > 0L) {
                            patternOutputs.set(idx, gs);
                        }
                    }
                }
            }
        } finally {
            loadingWorkState = false;
        }
        recomputeCraftingResult();
        recomputeUtilityOutput();
        this.stateDirty = true;
    }

    private void persistWorkState() {
        if (loadingWorkState || mnemosyneHost == null || player == null || player.level().isClientSide)
            return;
        HolderLookup.Provider regs = player.level().registryAccess();
        net.minecraft.nbt.CompoundTag tag = mnemosyneHost.getPersistedWorkState();
        if (tag == null)
            tag = new net.minecraft.nbt.CompoundTag();

        saveContainerToTag(tag, "CraftInv", craftInv, 9, regs);
        saveContainerToTag(tag, "PatternSlots", patternSlotInv, 2, regs);
        saveContainerToTag(tag, "CellWb", cellWorkbenchInv, 1, regs);
        saveContainerToTag(tag, "UtilInv", utilInv, 3, regs);
        saveContainerToTag(tag, "TrashInv", trashInv, 1, regs);

        tag.putInt("PatMode", patternMode);
        tag.putBoolean("PatSub", patternSubstitute);
        tag.putBoolean("PatFluidSub", patternSubstituteFluids);
        tag.putBoolean("CellCopy", cellKeepCopyMode);
        tag.putString("AnvilName", anvilRenameText == null ? "" : anvilRenameText);
        tag.putInt("ScIdx", selectedStonecutterIndex);
        tag.putInt("LoomIdx", selectedLoomIndex);

        var inList = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < PATTERN_INPUT_SLOTS; i++) {
            GenericStack gs = patternInputs.get(i);
            if (gs != null && gs.what() != null && gs.amount() > 0L) {
                var e = new net.minecraft.nbt.CompoundTag();
                e.putInt("S", i);
                e.put("G", GenericStack.writeTag(regs, gs));
                inList.add(e);
            }
        }
        tag.put("PatIn", inList);

        var outList = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++) {
            GenericStack gs = patternOutputs.get(i);
            if (gs != null && gs.what() != null && gs.amount() > 0L) {
                var e = new net.minecraft.nbt.CompoundTag();
                e.putInt("S", i);
                e.put("G", GenericStack.writeTag(regs, gs));
                outList.add(e);
            }
        }
        tag.put("PatOut", outList);

        mnemosyneHost.setPersistedWorkState(tag);
    }

    private static void saveContainerToTag(
            net.minecraft.nbt.CompoundTag parent, String key, SimpleContainer inv, int count,
            HolderLookup.Provider regs) {
        var list = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < count; i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty()) {
                var e = new net.minecraft.nbt.CompoundTag();
                e.putByte("Slot", (byte) i);
                e.put("Item", st.save(regs));
                list.add(e);
            }
        }
        if (list.isEmpty()) {
            parent.remove(key);
        } else {
            parent.put(key, list);
        }
    }

    private static void loadContainerFromTag(
            net.minecraft.nbt.CompoundTag parent, String key, SimpleContainer inv, int count,
            HolderLookup.Provider regs) {
        for (int i = 0; i < count; i++)
            inv.setItem(i, ItemStack.EMPTY);
        if (!parent.contains(key, net.minecraft.nbt.Tag.TAG_LIST))
            return;
        var list = parent.getList(key, net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            var e = list.getCompound(i);
            int slot = e.getByte("Slot") & 0xFF;
            if (slot >= 0 && slot < count && e.contains("Item", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
                inv.setItem(slot, ItemStack.parseOptional(regs, e.getCompound("Item")));
            }
        }
    }

    @Nullable
    private IGrid resolveGrid() {
        if (mnemosyneHost != null) {
            return mnemosyneHost.resolveActiveGrid();
        }
        var node = getGridNode();
        return (node != null && node.isActive()) ? node.getGrid() : null;
    }

    @Nullable
    private MnemosyneAthenaeumCoreBlockEntity resolveCore() {
        return mnemosyneHost != null ? mnemosyneHost.resolveAthenaeumCore() : null;
    }

    // ==================== Client Action Dispatcher ====================

    public void handleClientAction(ServerPlayer sp, MnemosynePayloads.LecternAction p) {
        switch (p.action()) {
            case MnemosynePayloads.LecternAction.ACT_SWITCH_TAB -> {
                this.activeTab = Math.max(0, Math.min(TAB_COUNT - 1, p.intArg()));
                if (mnemosyneHost != null) {
                    mnemosyneHost.setLastActiveTab(this.activeTab);
                }
                recomputeUtilityOutput();
                recomputeCraftingResult();
                markStateDirty();
                extraSyncTicker = 0;
            }
            case MnemosynePayloads.LecternAction.ACT_ENCODE_PATTERN -> encodePattern(sp, p.intArg() != 0);
            case MnemosynePayloads.LecternAction.ACT_CLEAR_CRAFT_TO_ME -> clearCraftingGrid(sp, true);
            case MnemosynePayloads.LecternAction.ACT_CLEAR_CRAFT_TO_INV -> clearCraftingGrid(sp, false);
            case MnemosynePayloads.LecternAction.ACT_SET_ANVIL_NAME -> {
                this.anvilRenameText = p.strArg() == null ? "" : p.strArg();
                recomputeUtilityOutput();
            }
            case MnemosynePayloads.LecternAction.ACT_STONECUT_IDX -> {
                this.selectedStonecutterIndex = Math.max(0, p.intArg());
                recomputeUtilityOutput();
            }
            case MnemosynePayloads.LecternAction.ACT_LOOM_SELECT -> {
                this.selectedLoomIndex = Math.max(0, p.intArg());
                recomputeUtilityOutput();
            }
            case MnemosynePayloads.LecternAction.ACT_ENCHANT_VANILLA -> applyEnchantTier(sp, p.intArg());
            case MnemosynePayloads.LecternAction.ACT_ENCHANT_SELF -> {
                ResourceLocation id = ResourceLocation.tryParse(p.strArg());
                if (id != null)
                    applySelfSelectedEnchant(sp, id, p.intArg());
            }
            case MnemosynePayloads.LecternAction.ACT_TOGGLE_ENCH_MODE -> {
                this.selfSelectEnchantMode = !this.selfSelectEnchantMode;
                markStateDirty();
            }
            case MnemosynePayloads.LecternAction.ACT_SET_APOTHIC -> {
                String[] parts = p.strArg().split(",");
                if (parts.length == 7) {
                    try {
                        this.apothicParams = new ApothicEnchantingBridge.ApothicParams(
                                Float.parseFloat(parts[0]), Float.parseFloat(parts[1]), Float.parseFloat(parts[2]),
                                Float.parseFloat(parts[3]), Integer.parseInt(parts[4]),
                                Boolean.parseBoolean(parts[5]), Boolean.parseBoolean(parts[6])).clamped();
                        recomputeEnchantPreviews();
                        markStateDirty();
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            case MnemosynePayloads.LecternAction.ACT_SAVE_PRESET -> {
                if (mnemosyneHost != null) {
                    mnemosyneHost.saveApothicPreset(p.intArg(), this.apothicParams);
                    sp.displayClientMessage(Component.translatable("message.sakuramemorial.mnemosyne.apothic_preset_saved",
                            p.intArg() + 1).withStyle(ChatFormatting.AQUA), true);
                }
            }
            case MnemosynePayloads.LecternAction.ACT_LOAD_PRESET -> {
                if (mnemosyneHost != null) {
                    var presets = mnemosyneHost.getApothicPresets();
                    if (p.intArg() >= 0 && p.intArg() < presets.length && presets[p.intArg()] != null) {
                        this.apothicParams = presets[p.intArg()].clamped();
                        recomputeEnchantPreviews();
                        markStateDirty();
                    }
                }
            }
            case MnemosynePayloads.LecternAction.ACT_SET_PATTERN_MODE -> {
                this.patternMode = Math.max(0, Math.min(3, p.intArg()));
                recomputePatternPreviewOutput();
                markStateDirty();
            }
            case MnemosynePayloads.LecternAction.ACT_TOGGLE_SUBSTITUTE -> {
                this.patternSubstitute = !this.patternSubstitute;
                markStateDirty();
            }
            case MnemosynePayloads.LecternAction.ACT_TOGGLE_FLUID_SUBSTITUTE -> {
                this.patternSubstituteFluids = !this.patternSubstituteFluids;
                markStateDirty();
            }
            case MnemosynePayloads.LecternAction.ACT_CLEAR_PATTERN_GRID -> {
                for (int i = 0; i < PATTERN_INPUT_SLOTS; i++)
                    patternInputs.set(i, null);
                for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++)
                    patternOutputs.set(i, null);
                markStateDirty();
            }
            case MnemosynePayloads.LecternAction.ACT_CYCLE_PRIMARY_OUTPUT -> {
                cyclePrimaryPatternOutput();
                markStateDirty();
            }
            case MnemosynePayloads.LecternAction.ACT_UPLOAD_PATTERN -> uploadEncodedPattern(sp, p.intArg());
            case MnemosynePayloads.LecternAction.ACT_PAT_ACCESS_CLICK ->
                handlePatternAccessClick(sp, p.intArg(), p.strArg());
            case MnemosynePayloads.LecternAction.ACT_PAT_ACCESS_SHOW_MODE -> {
                this.patternAccessShowMode = (this.patternAccessShowMode + 1) % 3;
                extraSyncTicker = 0;
            }
            case MnemosynePayloads.LecternAction.ACT_HIGHLIGHT_POS -> handleHighlightPos(sp, p.strArg());
            case MnemosynePayloads.LecternAction.ACT_CELL_WB_PARTITION -> partitionWorkbenchCell();
            case MnemosynePayloads.LecternAction.ACT_CELL_WB_CLEAR -> clearWorkbenchCell();
            case MnemosynePayloads.LecternAction.ACT_CELL_WB_FUZZY -> cycleWorkbenchCellFuzzy();
            case MnemosynePayloads.LecternAction.ACT_CELL_WB_COPY_MODE -> {
                this.cellKeepCopyMode = !this.cellKeepCopyMode;
                markStateDirty();
            }
            case MnemosynePayloads.LecternAction.ACT_MGR_REQUEST_CLICK_TARGET ->
                handleManagerRequestClick(sp, p.intArg(), p.strArg());
            case MnemosynePayloads.LecternAction.ACT_MGR_REQUEST_CONFIG ->
                handleManagerRequestConfig(sp, p.intArg(), p.strArg());
            case MnemosynePayloads.LecternAction.ACT_MGR_QUANTUM_CLICK_SLOT ->
                handleManagerQuantumClick(sp, p.intArg(), p.strArg());
            case MnemosynePayloads.LecternAction.ACT_MGR_QUANTUM_CONFIG ->
                handleManagerQuantumConfig(sp, p.intArg(), p.strArg());
            case MnemosynePayloads.LecternAction.ACT_MGR_QUANTUM_INPUT_RESERVE ->
                handleManagerQuantumInputReserve(sp, p.intArg(), p.strArg());
            case MnemosynePayloads.LecternAction.ACT_WIRELESS_TOGGLE -> handleWirelessToggle(p.intArg());
            case MnemosynePayloads.LecternAction.ACT_CLEAR_TRASH -> trashInv.setItem(0, ItemStack.EMPTY);
            case MnemosynePayloads.LecternAction.ACT_SCALE_PROCESSING_PATTERN ->
                scaleProcessingPattern(p.intArg(), "force".equals(p.strArg()));
            case MnemosynePayloads.LecternAction.ACT_CONVERT_ADDON_PATTERN ->
                convertEncodedPatternForAddon(sp, p.intArg(), p.strArg());
            default -> {
            }
        }
    }

    private void scaleProcessingPattern(int signedFactor, boolean forceQuotient) {
        if (this.patternMode != PAT_MODE_PROCESSING || signedFactor == 0) {
            return;
        }
        long factor = Math.abs((long) signedFactor);
        if (factor < 2L || factor > 1000L) {
            return;
        }
        boolean hasAny = false;
        if (signedFactor > 0) {
            // Multiply: verify no slot overflows Long.MAX_VALUE before mutating anything
            long maxAllowed = Long.MAX_VALUE / factor;
            for (int i = 0; i < PATTERN_INPUT_SLOTS; i++) {
                GenericStack gs = patternInputs.get(i);
                if (gs != null && gs.amount() > 0L) {
                    hasAny = true;
                    if (gs.amount() > maxAllowed)
                        return;
                }
            }
            for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++) {
                GenericStack gs = patternOutputs.get(i);
                if (gs != null && gs.amount() > 0L) {
                    hasAny = true;
                    if (gs.amount() > maxAllowed)
                        return;
                }
            }
            if (!hasAny)
                return;
            for (int i = 0; i < PATTERN_INPUT_SLOTS; i++) {
                GenericStack gs = patternInputs.get(i);
                if (gs != null && gs.amount() > 0L) {
                    patternInputs.set(i, new GenericStack(gs.what(), gs.amount() * factor));
                }
            }
            for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++) {
                GenericStack gs = patternOutputs.get(i);
                if (gs != null && gs.amount() > 0L) {
                    patternOutputs.set(i, new GenericStack(gs.what(), gs.amount() * factor));
                }
            }
        } else {
            // Divide: require exact divisibility across all inputs & outputs unless
            // forceQuotient is requested
            for (int i = 0; i < PATTERN_INPUT_SLOTS; i++) {
                GenericStack gs = patternInputs.get(i);
                if (gs != null && gs.amount() > 0L) {
                    hasAny = true;
                    if (!forceQuotient && (gs.amount() < factor || gs.amount() % factor != 0L))
                        return;
                }
            }
            for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++) {
                GenericStack gs = patternOutputs.get(i);
                if (gs != null && gs.amount() > 0L) {
                    hasAny = true;
                    if (!forceQuotient && (gs.amount() < factor || gs.amount() % factor != 0L))
                        return;
                }
            }
            if (!hasAny)
                return;
            for (int i = 0; i < PATTERN_INPUT_SLOTS; i++) {
                GenericStack gs = patternInputs.get(i);
                if (gs != null && gs.amount() > 0L) {
                    patternInputs.set(i, new GenericStack(gs.what(), Math.max(1L, gs.amount() / factor)));
                }
            }
            for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++) {
                GenericStack gs = patternOutputs.get(i);
                if (gs != null && gs.amount() > 0L) {
                    patternOutputs.set(i, new GenericStack(gs.what(), Math.max(1L, gs.amount() / factor)));
                }
            }
        }
        markStateDirty();
    }

    public void handleGhostSlotEdit(int targetKind, int slotIndex, @Nullable GenericStack stack, long amountArg) {
        if (targetKind == 0 && slotIndex >= 0 && slotIndex < PATTERN_INPUT_SLOTS) {
            patternInputs.set(slotIndex, stack);
            recomputePatternPreviewOutput();
            markStateDirty();
        } else if (targetKind == 1 && slotIndex >= 0 && slotIndex < PATTERN_OUTPUT_SLOTS) {
            patternOutputs.set(slotIndex, stack);
            markStateDirty();
        } else if (targetKind == 2 && slotIndex >= 0 && slotIndex < CELL_CONFIG_SLOTS) {
            setWorkbenchCellConfigSlot(slotIndex, stack);
            markStateDirty();
        } else if (targetKind == 3 && slotIndex >= 0 && slotIndex < PATTERN_INPUT_SLOTS) {
            GenericStack cur = patternInputs.get(slotIndex);
            if (cur != null) {
                patternInputs.set(slotIndex, new GenericStack(cur.what(), Math.max(1L, amountArg)));
                markStateDirty();
            }
        } else if (targetKind == 4 && slotIndex >= 0 && slotIndex < PATTERN_OUTPUT_SLOTS) {
            GenericStack cur = patternOutputs.get(slotIndex);
            if (cur != null) {
                patternOutputs.set(slotIndex, new GenericStack(cur.what(), Math.max(1L, amountArg)));
                markStateDirty();
            }
        }
    }

    public void handleJeiRecipeTransfer(ServerPlayer sp, MnemosynePayloads.LecternJeiTransfer p) {
        if (p.isPatternMode()) {
            this.activeTab = TAB_PATTERN_ENC;
            this.patternMode = Math.max(0, Math.min(3, p.patternEncodingMode()));
            for (int i = 0; i < PATTERN_INPUT_SLOTS; i++) {
                patternInputs.set(i, null);
            }
            for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++) {
                patternOutputs.set(i, null);
            }
            if (this.patternMode == PAT_MODE_PROCESSING) {
                // Merge identical AEKey inputs & outputs (preserving order) so 9x9 Avaritia /
                // Sakura Fabricator
                // recipes never lose materials while still supporting up to 81 distinct inputs
                // & 27 outputs!
                java.util.LinkedHashMap<AEKey, Long> mergedIn = new java.util.LinkedHashMap<>();
                for (GenericStack gs : p.inputs()) {
                    if (gs != null && gs.what() != null && gs.amount() > 0L) {
                        mergedIn.merge(gs.what(), gs.amount(), (a, b) -> {
                            long sum = a + b;
                            return sum < 0L ? Long.MAX_VALUE : sum;
                        });
                    }
                }
                int idx = 0;
                for (var e : mergedIn.entrySet()) {
                    if (idx >= PATTERN_INPUT_SLOTS)
                        break;
                    patternInputs.set(idx++, new GenericStack(e.getKey(), e.getValue()));
                }
                java.util.LinkedHashMap<AEKey, Long> mergedOut = new java.util.LinkedHashMap<>();
                for (GenericStack gs : p.outputs()) {
                    if (gs != null && gs.what() != null && gs.amount() > 0L) {
                        mergedOut.merge(gs.what(), gs.amount(), (a, b) -> {
                            long sum = a + b;
                            return sum < 0L ? Long.MAX_VALUE : sum;
                        });
                    }
                }
                int oIdx = 0;
                for (var e : mergedOut.entrySet()) {
                    if (oIdx >= PATTERN_OUTPUT_SLOTS)
                        break;
                    patternOutputs.set(oIdx++, new GenericStack(e.getKey(), e.getValue()));
                }
            } else {
                for (int i = 0; i < Math.min(PATTERN_INPUT_SLOTS, p.inputs().size()); i++) {
                    patternInputs.set(i, p.inputs().get(i));
                }
                for (int i = 0; i < Math.min(PATTERN_OUTPUT_SLOTS, p.outputs().size()); i++) {
                    patternOutputs.set(i, p.outputs().get(i));
                }
            }
            recomputePatternPreviewOutput();
            markStateDirty();
            return;
        }
        // Crafting Terminal JEI transfer: clear existing crafting grid, then pull
        // ingredients from Inv + ME
        this.activeTab = TAB_CRAFTING;
        clearCraftingGrid(sp, true);
        IGrid grid = resolveGrid();
        MEStorage me = (grid != null && getLinkStatus().connected()) ? grid.getStorageService().getInventory() : null;
        IActionSource src = IActionSource.ofPlayer(sp);

        int rounds = p.maxTransfer() ? 64 : 1;
        for (int round = 0; round < rounds; round++) {
            boolean allFound = true;
            ItemStack[] pulled = new ItemStack[9];
            for (int i = 0; i < 9; i++)
                pulled[i] = ItemStack.EMPTY;

            for (int i = 0; i < Math.min(9, p.inputs().size()); i++) {
                GenericStack req = p.inputs().get(i);
                if (req == null || !(req.what() instanceof AEItemKey itemKey)) {
                    continue;
                }
                ItemStack curInGrid = craftInv.getItem(i);
                if (!curInGrid.isEmpty() && curInGrid.getCount() >= curInGrid.getMaxStackSize()) {
                    allFound = false;
                    break;
                }
                ItemStack got = pullSingleItemForCraft(sp, me, src, itemKey);
                if (got.isEmpty()) {
                    allFound = false;
                    break;
                }
                pulled[i] = got;
            }
            if (!allFound) {
                // Return partially pulled items of this round
                for (ItemStack s : pulled) {
                    if (!s.isEmpty()) {
                        returnItemToMeOrPlayer(sp, me, src, s);
                    }
                }
                break;
            }
            for (int i = 0; i < 9; i++) {
                if (!pulled[i].isEmpty()) {
                    ItemStack cur = craftInv.getItem(i);
                    if (cur.isEmpty()) {
                        craftInv.setItem(i, pulled[i]);
                    } else {
                        cur.grow(pulled[i].getCount());
                        craftInv.setItem(i, cur);
                    }
                }
            }
        }
        recomputeCraftingResult();
        markStateDirty();
    }

    private ItemStack pullSingleItemForCraft(ServerPlayer sp, @Nullable MEStorage me, IActionSource src,
            AEItemKey key) {
        // 1. Prefer player inventory
        Inventory inv = sp.getInventory();
        for (int i = 0; i < inv.items.size(); i++) {
            ItemStack st = inv.items.get(i);
            if (!st.isEmpty() && key.matches(st)) {
                ItemStack one = st.split(1);
                inv.setChanged();
                return one;
            }
        }
        // 2. Pull from ME storage
        if (me != null) {
            long taken = me.extract(key, 1L, Actionable.MODULATE, src);
            if (taken > 0L) {
                return key.toStack(1);
            }
        }
        return ItemStack.EMPTY;
    }

    private void returnItemToMeOrPlayer(ServerPlayer sp, @Nullable MEStorage me, IActionSource src, ItemStack stack) {
        if (stack.isEmpty())
            return;
        if (me != null) {
            AEItemKey k = AEItemKey.of(stack);
            if (k != null) {
                long put = me.insert(k, stack.getCount(), Actionable.MODULATE, src);
                if (put > 0L) {
                    stack.shrink((int) put);
                }
            }
        }
        if (!stack.isEmpty()) {
            sp.getInventory().placeItemBackInInventory(stack);
        }
    }

    // ==================== Tab 0: Real Crafting Table + ME Auto-Refill
    // ====================

    private void recomputeCraftingResult() {
        if (recomputing)
            return;
        Level lvl = player.level();
        if (lvl.isClientSide)
            return;
        recomputing = true;
        try {
            List<ItemStack> items = new ArrayList<>(9);
            for (int i = 0; i < 9; i++)
                items.add(craftInv.getItem(i));
            CraftingInput input = CraftingInput.of(3, 3, items);
            Optional<RecipeHolder<CraftingRecipe>> opt = lvl.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input,
                    lvl);
            if (opt.isPresent()) {
                craftResultInv.setItem(0, opt.get().value().assemble(input, lvl.registryAccess()));
            } else {
                craftResultInv.setItem(0, ItemStack.EMPTY);
            }
        } finally {
            recomputing = false;
        }
    }

    private void consumeCraftingGridAndRefill(Player p) {
        Level lvl = p.level();
        if (lvl.isClientSide)
            return;
        List<ItemStack> before = new ArrayList<>(9);
        for (int i = 0; i < 9; i++)
            before.add(craftInv.getItem(i).copy());
        CraftingInput input = CraftingInput.of(3, 3, before);
        List<ItemStack> remainders = lvl.getRecipeManager()
                .getRemainingItemsFor(RecipeType.CRAFTING, input, lvl);

        IGrid grid = resolveGrid();
        MEStorage me = (grid != null && getLinkStatus().connected()) ? grid.getStorageService().getInventory() : null;
        IActionSource src = IActionSource.ofPlayer(p);

        recomputing = true;
        try {
            for (int i = 0; i < 9; i++) {
                ItemStack cur = craftInv.getItem(i);
                ItemStack origCopy = before.get(i);
                ItemStack rem = i < remainders.size() ? remainders.get(i) : ItemStack.EMPTY;
                if (!cur.isEmpty()) {
                    cur.shrink(1);
                    if (cur.isEmpty()) {
                        // Try to auto-refill 1 item from ME network!
                        if (me != null && !origCopy.isEmpty()) {
                            AEItemKey k = AEItemKey.of(origCopy);
                            if (k != null && me.extract(k, 1L, Actionable.MODULATE, src) > 0L) {
                                craftInv.setItem(i, k.toStack(1));
                            } else {
                                craftInv.setItem(i, ItemStack.EMPTY);
                            }
                        } else {
                            craftInv.setItem(i, ItemStack.EMPTY);
                        }
                    } else {
                        craftInv.setItem(i, cur);
                    }
                }
                if (!rem.isEmpty()) {
                    if (craftInv.getItem(i).isEmpty()) {
                        craftInv.setItem(i, rem);
                    } else if (p instanceof ServerPlayer sp) {
                        returnItemToMeOrPlayer(sp, me, src, rem);
                    } else {
                        p.getInventory().placeItemBackInInventory(rem);
                    }
                }
            }
        } finally {
            recomputing = false;
        }
        recomputeCraftingResult();
    }

    private void clearCraftingGrid(ServerPlayer sp, boolean toMe) {
        IGrid grid = toMe ? resolveGrid() : null;
        MEStorage me = (toMe && grid != null && getLinkStatus().connected())
                ? grid.getStorageService().getInventory()
                : null;
        IActionSource src = IActionSource.ofPlayer(sp);
        recomputing = true;
        try {
            for (int i = 0; i < 9; i++) {
                ItemStack s = craftInv.getItem(i);
                if (!s.isEmpty()) {
                    craftInv.setItem(i, ItemStack.EMPTY);
                    returnItemToMeOrPlayer(sp, me, src, s);
                }
            }
        } finally {
            recomputing = false;
        }
        recomputeCraftingResult();
    }

    // ==================== Tab 1: Full 4-Mode AE2 Pattern Encoding + Upload
    // ====================

    private void recomputePatternPreviewOutput() {
        Level lvl = player.level();
        if (lvl.isClientSide)
            return;
        if (patternMode == PAT_MODE_CRAFTING) {
            List<ItemStack> items = new ArrayList<>(9);
            for (int i = 0; i < 9; i++) {
                GenericStack gs = patternInputs.get(i);
                items.add(gs != null && gs.what() instanceof AEItemKey ik ? ik.toStack(1) : ItemStack.EMPTY);
            }
            CraftingInput ci = CraftingInput.of(3, 3, items);
            var opt = lvl.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, ci, lvl);
            if (opt.isPresent()) {
                ItemStack res = opt.get().value().assemble(ci, lvl.registryAccess());
                patternOutputs.set(0, res.isEmpty() ? null : GenericStack.fromItemStack(res));
            } else {
                patternOutputs.set(0, null);
            }
        } else if (patternMode == PAT_MODE_SMITHING) {
            ItemStack t = toItemStack(patternInputs.get(0));
            ItemStack b = toItemStack(patternInputs.get(1));
            ItemStack a = toItemStack(patternInputs.get(2));
            if (!t.isEmpty() && !b.isEmpty()) {
                SmithingRecipeInput si = new SmithingRecipeInput(t, b, a);
                var opt = lvl.getRecipeManager().getRecipeFor(RecipeType.SMITHING, si, lvl);
                if (opt.isPresent()) {
                    ItemStack res = opt.get().value().assemble(si, lvl.registryAccess());
                    patternOutputs.set(0, res.isEmpty() ? null : GenericStack.fromItemStack(res));
                } else {
                    patternOutputs.set(0, null);
                }
            } else {
                patternOutputs.set(0, null);
            }
        } else if (patternMode == PAT_MODE_STONECUTTING) {
            ItemStack in = toItemStack(patternInputs.get(0));
            if (!in.isEmpty()) {
                var recipes = lvl.getRecipeManager().getRecipesFor(RecipeType.STONECUTTING, new SingleRecipeInput(in),
                        lvl);
                if (!recipes.isEmpty()) {
                    int idx = Math.min(selectedStonecutterIndex, recipes.size() - 1);
                    ItemStack res = recipes.get(idx).value().assemble(new SingleRecipeInput(in), lvl.registryAccess());
                    patternOutputs.set(0, res.isEmpty() ? null : GenericStack.fromItemStack(res));
                } else {
                    patternOutputs.set(0, null);
                }
            } else {
                patternOutputs.set(0, null);
            }
        }
    }

    private static ItemStack toItemStack(@Nullable GenericStack gs) {
        return (gs != null && gs.what() instanceof AEItemKey ik) ? ik.toStack(1) : ItemStack.EMPTY;
    }

    private ItemStack buildEncodedPatternStack(ServerLevel sl) {
        try {
            if (patternMode == PAT_MODE_CRAFTING) {
                ItemStack[] inArr = new ItemStack[9];
                List<ItemStack> items = new ArrayList<>(9);
                for (int i = 0; i < 9; i++) {
                    ItemStack st = toItemStack(patternInputs.get(i));
                    inArr[i] = st;
                    items.add(st);
                }
                CraftingInput ci = CraftingInput.of(3, 3, items);
                var opt = sl.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, ci, sl);
                if (opt.isPresent()) {
                    ItemStack out = opt.get().value().assemble(ci, sl.registryAccess());
                    if (!out.isEmpty()) {
                        return PatternDetailsHelper.encodeCraftingPattern(
                                opt.get(), inArr, out, patternSubstitute, patternSubstituteFluids);
                    }
                }
            } else if (patternMode == PAT_MODE_PROCESSING) {
                List<GenericStack> ins = new ArrayList<>();
                for (int i = 0; i < PATTERN_INPUT_SLOTS; i++) {
                    if (patternInputs.get(i) != null)
                        ins.add(patternInputs.get(i));
                }
                List<GenericStack> outs = new ArrayList<>();
                for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++) {
                    if (patternOutputs.get(i) != null)
                        outs.add(patternOutputs.get(i));
                }
                if (!ins.isEmpty() && !outs.isEmpty()) {
                    return PatternDetailsHelper.encodeProcessingPattern(ins, outs);
                }
            } else if (patternMode == PAT_MODE_STONECUTTING) {
                ItemStack in = toItemStack(patternInputs.get(0));
                if (!in.isEmpty()) {
                    var recipes = sl.getRecipeManager().getRecipesFor(RecipeType.STONECUTTING,
                            new SingleRecipeInput(in), sl);
                    if (!recipes.isEmpty()) {
                        int idx = Math.min(selectedStonecutterIndex, recipes.size() - 1);
                        var holder = recipes.get(idx);
                        ItemStack out = holder.value().assemble(new SingleRecipeInput(in), sl.registryAccess());
                        AEItemKey inKey = AEItemKey.of(in);
                        AEItemKey outKey = AEItemKey.of(out);
                        if (inKey != null && outKey != null) {
                            return PatternDetailsHelper.encodeStonecuttingPattern(holder, inKey, outKey,
                                    patternSubstitute);
                        }
                    }
                }
            } else if (patternMode == PAT_MODE_SMITHING) {
                ItemStack t = toItemStack(patternInputs.get(0));
                ItemStack b = toItemStack(patternInputs.get(1));
                ItemStack a = toItemStack(patternInputs.get(2));
                if (!t.isEmpty() && !b.isEmpty()) {
                    SmithingRecipeInput si = new SmithingRecipeInput(t, b, a);
                    var opt = sl.getRecipeManager().getRecipeFor(RecipeType.SMITHING, si, sl);
                    if (opt.isPresent()) {
                        ItemStack out = opt.get().value().assemble(si, sl.registryAccess());
                        AEItemKey tk = AEItemKey.of(t);
                        AEItemKey bk = AEItemKey.of(b);
                        AEItemKey ak = a.isEmpty() ? null : AEItemKey.of(a);
                        AEItemKey ok = AEItemKey.of(out);
                        if (tk != null && bk != null && ok != null) {
                            return PatternDetailsHelper.encodeSmithingTablePattern(
                                    opt.get(), tk, bk, ak, ok, patternSubstitute);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private void encodePattern(ServerPlayer sp, boolean toPlayerInv) {
        if (!(player.level() instanceof ServerLevel sl))
            return;
        ItemStack blank = patternSlotInv.getItem(0);
        ItemStack existingEncoded = patternSlotInv.getItem(1);
        boolean overwriting = !toPlayerInv && !existingEncoded.isEmpty()
                && PatternDetailsHelper.isEncodedPattern(existingEncoded);

        // Auto-pull Blank Pattern directly from connected ME Network when local blank
        // slot is empty (vanilla AE2 behavior!)
        boolean useLocalBlank = !blank.isEmpty() && AEItems.BLANK_PATTERN.is(blank);
        IGrid grid = resolveGrid();
        MEStorage me = (grid != null && getLinkStatus().connected()) ? grid.getStorageService().getInventory() : null;
        IActionSource src = IActionSource.ofPlayer(sp);
        AEItemKey blankKey = AEItemKey.of(AEItems.BLANK_PATTERN);
        boolean canPullMeBlank = !useLocalBlank && me != null && blankKey != null
                && me.extract(blankKey, 1L, Actionable.SIMULATE, src) >= 1L;

        if (!overwriting && !useLocalBlank && !canPullMeBlank) {
            return;
        }
        ItemStack encoded = buildEncodedPatternStack(sl);
        if (!encoded.isEmpty()) {
            if (!overwriting) {
                if (useLocalBlank) {
                    blank.shrink(1);
                    patternSlotInv.setItem(0, blank);
                } else if (me != null && blankKey != null) {
                    if (me.extract(blankKey, 1L, Actionable.MODULATE, src) < 1L) {
                        return;
                    }
                }
            }
            if (toPlayerInv) {
                if (!sp.getInventory().add(encoded)) {
                    if (patternSlotInv.getItem(1).isEmpty()) {
                        patternSlotInv.setItem(1, encoded);
                    } else {
                        sp.getInventory().placeItemBackInInventory(encoded);
                    }
                }
            } else {
                patternSlotInv.setItem(1, encoded);
            }
            markStateDirty();
        }
    }

    private void decodeExistingPatternIntoGrid(ItemStack patternStack) {
        Level lvl = player.level();
        IPatternDetails details = PatternDetailsHelper.decodePattern(patternStack, lvl);
        if (details == null)
            return;
        for (int i = 0; i < PATTERN_INPUT_SLOTS; i++)
            patternInputs.set(i, null);
        for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++)
            patternOutputs.set(i, null);

        if (AEItems.CRAFTING_PATTERN.is(patternStack)) {
            this.patternMode = PAT_MODE_CRAFTING;
        } else if (AEItems.STONECUTTING_PATTERN.is(patternStack)) {
            this.patternMode = PAT_MODE_STONECUTTING;
        } else if (AEItems.SMITHING_TABLE_PATTERN.is(patternStack)) {
            this.patternMode = PAT_MODE_SMITHING;
        } else {
            this.patternMode = PAT_MODE_PROCESSING;
        }

        var inputs = details.getInputs();
        for (int i = 0; i < Math.min(inputs.length, PATTERN_INPUT_SLOTS); i++) {
            var possible = inputs[i].getPossibleInputs();
            if (possible.length > 0) {
                patternInputs.set(i,
                        new GenericStack(possible[0].what(), possible[0].amount() * inputs[i].getMultiplier()));
            }
        }
        var outputs = details.getOutputs();
        for (int i = 0; i < Math.min(outputs.size(), PATTERN_OUTPUT_SLOTS); i++) {
            patternOutputs.set(i, outputs.get(i));
        }
        markStateDirty();
    }

    private void cyclePrimaryPatternOutput() {
        List<GenericStack> nonNull = new ArrayList<>();
        for (var o : patternOutputs) {
            if (o != null)
                nonNull.add(o);
        }
        if (nonNull.size() <= 1)
            return;
        GenericStack first = nonNull.removeFirst();
        nonNull.add(first);
        for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++) {
            patternOutputs.set(i, i < nonNull.size() ? nonNull.get(i) : null);
        }
    }

    private void uploadEncodedPattern(ServerPlayer sp, int target) {
        int toastTarget = target == 0
                ? com.sakurarina.sakuramemorial.network.UploadToastPayload.TARGET_WONDERLAND
                : (target == 2
                        ? com.sakurarina.sakuramemorial.network.UploadToastPayload.TARGET_QUANTUM
                        : com.sakurarina.sakuramemorial.network.UploadToastPayload.TARGET_PANTHEON);
        IGrid grid = resolveGrid();
        if (grid == null) {
            String offlineKey = target == 0
                    ? "message.sakuramemorial.upload.wonderland_offline"
                    : "message.sakuramemorial.upload.pantheon_offline";
            com.sakurarina.sakuramemorial.network.PatternUploadPayloads.sendUploadFailure(sp, toastTarget,
                    offlineKey);
            return;
        }

        ItemStack encoded = patternSlotInv.getItem(1);
        boolean autoEncoded = false;
        boolean useLocalBlank = false;
        ItemStack blank = patternSlotInv.getItem(0);
        MEStorage me = getLinkStatus().connected() ? grid.getStorageService().getInventory() : null;
        IActionSource src = IActionSource.ofPlayer(sp);
        AEItemKey blankKey = AEItemKey.of(AEItems.BLANK_PATTERN);

        // Allow direct one-click Encode & Upload when the encoded slot is empty (still
        // obeying all upload rules!)
        if (encoded.isEmpty()) {
            if (!(player.level() instanceof ServerLevel sl)) {
                return;
            }
            encoded = buildEncodedPatternStack(sl);
            if (encoded.isEmpty()) {
                com.sakurarina.sakuramemorial.network.PatternUploadPayloads.sendUploadFailure(
                        sp, toastTarget, "message.sakuramemorial.upload.empty");
                return;
            }
            useLocalBlank = !blank.isEmpty() && AEItems.BLANK_PATTERN.is(blank);
            boolean canPullMeBlank = !useLocalBlank && me != null && blankKey != null
                    && me.extract(blankKey, 1L, Actionable.SIMULATE, src) >= 1L;
            if (!useLocalBlank && !canPullMeBlank) {
                com.sakurarina.sakuramemorial.network.PatternUploadPayloads.sendUploadFailure(
                        sp, toastTarget, "message.sakuramemorial.upload.no_blank_pattern");
                return;
            }
            autoEncoded = true;
        }

        final boolean finalAutoEncoded = autoEncoded;
        final boolean finalUseLocalBlank = useLocalBlank;
        Runnable consumeSourcePattern = () -> {
            if (finalAutoEncoded) {
                if (finalUseLocalBlank) {
                    blank.shrink(1);
                    patternSlotInv.setItem(0, blank);
                } else if (me != null && blankKey != null) {
                    me.extract(blankKey, 1L, Actionable.MODULATE, src);
                }
            } else {
                ItemStack slotStack = patternSlotInv.getItem(1);
                slotStack.shrink(1);
                patternSlotInv.setItem(1, slotStack);
            }
            markStateDirty();
        };

        if (target == 0) {
            // Sakura Wonderland upload (unified Toast + failure private Chat)
            com.sakurarina.sakuramemorial.network.PatternUploadPayloads.executeWonderlandUpload(
                    sp, grid, encoded, consumeSourcePattern);
        } else if (target == 1) {
            // Permafrost Pantheon smart upload (allows missing module/catalyst, auto-pulls
            // from ME, opens craft UI)
            com.sakurarina.sakuramemorial.network.PatternUploadPayloads.executePantheonUpload(
                    sp, grid, encoded, getLocator(), consumeSourcePattern);
        } else if (target == 2) {
            // Mnemosyne Quantum Crafter Unit upload (strictly molecular-assembler-compatible patterns only)
            var validated = SakuraWonderlandPatternHelper.decodeAndValidate(encoded, sp.level());
            if (validated == null) {
                com.sakurarina.sakuramemorial.network.PatternUploadPayloads.sendUploadFailure(
                        sp,
                        com.sakurarina.sakuramemorial.network.UploadToastPayload.TARGET_QUANTUM,
                        "message.sakuramemorial.upload.quantum_invalid");
                return;
            }
            MnemosyneAthenaeumCoreBlockEntity core = resolveCore();
            if (core != null && core.getLevel() instanceof ServerLevel sl) {
                // Reject duplicate pattern signature across all Quantum Crafter units
                for (BlockPos qp : core.getQuantumPositions()) {
                    if (sl.isLoaded(qp) && sl.getBlockEntity(qp) instanceof MnemosyneAthenaeumUnitBlockEntity qu) {
                        for (var entry : qu.getQuantumEntries()) {
                            if (!entry.pattern.isEmpty()) {
                                var existingVal = SakuraWonderlandPatternHelper.decodeAndValidate(entry.pattern, sl);
                                if (existingVal != null && validated.signature().equals(existingVal.signature())) {
                                    com.sakurarina.sakuramemorial.network.PatternUploadPayloads.sendUploadFailure(
                                            sp,
                                            com.sakurarina.sakuramemorial.network.UploadToastPayload.TARGET_QUANTUM,
                                            "message.sakuramemorial.upload.quantum_duplicate");
                                    return;
                                }
                            }
                        }
                    }
                }
                BlockPos placedPos = null;
                for (BlockPos qp : core.getQuantumPositions()) {
                    if (sl.isLoaded(qp) && sl.getBlockEntity(qp) instanceof MnemosyneAthenaeumUnitBlockEntity qu) {
                        for (var entry : qu.getQuantumEntries()) {
                            if (entry.pattern.isEmpty()) {
                                entry.pattern = encoded.copyWithCount(1);
                                consumeSourcePattern.run();
                                qu.setChanged();
                                extraSyncTicker = 0;
                                placedPos = qp.immutable();
                                break;
                            }
                        }
                        if (placedPos != null) {
                            break;
                        }
                    }
                }
                if (placedPos != null) {
                    int unitFree = 0;
                    int totalFree = 0;
                    for (BlockPos qp : core.getQuantumPositions()) {
                        if (sl.isLoaded(qp) && sl.getBlockEntity(qp) instanceof MnemosyneAthenaeumUnitBlockEntity qu) {
                            int free = 0;
                            for (var entry : qu.getQuantumEntries()) {
                                if (entry.pattern.isEmpty()) {
                                    free++;
                                }
                            }
                            totalFree += free;
                            if (qp.equals(placedPos)) {
                                unitFree = free;
                            }
                        }
                    }
                    com.sakurarina.sakuramemorial.network.PatternUploadPayloads.notifyQuantumUploadSuccess(
                            sp, placedPos, unitFree, totalFree);
                    return;
                }
            }
            com.sakurarina.sakuramemorial.network.PatternUploadPayloads.sendUploadFailure(
                    sp,
                    com.sakurarina.sakuramemorial.network.UploadToastPayload.TARGET_QUANTUM,
                    "message.sakuramemorial.upload.quantum_full");
        }
    }

    private void convertEncodedPatternForAddon(ServerPlayer sp, int target, @Nullable String options) {
        if (!(player.level() instanceof ServerLevel sl))
            return;
        boolean forceFromGrid = "from_grid".equals(options);
        ItemStack source = forceFromGrid ? ItemStack.EMPTY : patternSlotInv.getItem(1);
        boolean autoEncoded = false;
        boolean useLocalBlank = false;
        ItemStack blank = patternSlotInv.getItem(0);
        IGrid grid = resolveGrid();
        MEStorage me = (grid != null && getLinkStatus().connected()) ? grid.getStorageService().getInventory() : null;
        IActionSource src = IActionSource.ofPlayer(sp);
        AEItemKey blankKey = AEItemKey.of(AEItems.BLANK_PATTERN);

        if (source.isEmpty()) {
            source = buildEncodedPatternStack(sl);
            if (source.isEmpty()) {
                sp.displayClientMessage(Component.translatable("message.sakuramemorial.upload.empty")
                        .withStyle(ChatFormatting.YELLOW), true);
                return;
            }
            if (!forceFromGrid || patternSlotInv.getItem(1).isEmpty()) {
                useLocalBlank = !blank.isEmpty() && AEItems.BLANK_PATTERN.is(blank);
                boolean canPullMeBlank = !useLocalBlank && me != null && blankKey != null
                        && me.extract(blankKey, 1L, Actionable.SIMULATE, src) >= 1L;
                if (!useLocalBlank && !canPullMeBlank) {
                    sp.displayClientMessage(Component.translatable("item.ae2.blank_pattern")
                            .append(": 0").withStyle(ChatFormatting.RED), true);
                    return;
                }
                autoEncoded = true;
            }
        }

        net.minecraft.nbt.CompoundTag workState = mnemosyneHost != null ? mnemosyneHost.getPersistedWorkState() : null;
        var outcome = com.sakurarina.sakuramemorial.compat.external.AddonPatternConverterBridge.convert(
                target, sl, source, workState, isWireless(), forceFromGrid ? null : options);
        if (!outcome.success() || outcome.result().isEmpty()) {
            sp.displayClientMessage(outcome.message().copy().withStyle(ChatFormatting.RED), true);
            return;
        }
        if (autoEncoded) {
            if (useLocalBlank) {
                blank.shrink(1);
                patternSlotInv.setItem(0, blank);
            } else if (me != null && blankKey != null) {
                me.extract(blankKey, 1L, Actionable.MODULATE, src);
            }
        }
        patternSlotInv.setItem(1, outcome.result());
        sp.displayClientMessage(outcome.message().copy().withStyle(ChatFormatting.GREEN), true);
        markStateDirty();
    }

    // ==================== Tab 2: Full-Height Pattern Access ====================

    private List<MnemosynePayloads.PatternProviderView> collectPatternProviders() {
        IGrid grid = resolveGrid();
        if (grid == null || !getLinkStatus().connected()) {
            providerById.clear();
            idByProvider.clear();
            return List.of();
        }
        List<PatternContainer> found = new ArrayList<>();
        for (var cls : grid.getMachineClasses()) {
            if (PatternContainer.class.isAssignableFrom(cls)) {
                for (Object m : grid.getMachines(cls)) {
                    if (m instanceof PatternContainer pc) {
                        if (matchesPatternShowMode(pc)) {
                            found.add(pc);
                        }
                    }
                }
            }
        }
        found.sort(Comparator.comparingLong(PatternContainer::getTerminalSortOrder));

        List<MnemosynePayloads.PatternProviderView> out = new ArrayList<>(found.size());
        for (PatternContainer pc : found) {
            long id = idByProvider.computeIfAbsent(pc, k -> {
                long newId = nextProviderId++;
                providerById.put(newId, k);
                return newId;
            });
            PatternContainerGroup grp = pc.getTerminalGroup();
            String name = grp != null && grp.name() != null
                    ? grp.name().getString()
                    : Component.translatable("gui.sakuramemorial.mnemosyne.default_pattern_provider").getString();
            ItemStack icon = (grp != null && grp.icon() != null) ? grp.icon().toStack() : ItemStack.EMPTY;
            BlockPos pos = BlockPos.ZERO;
            String dim = player.level().dimension().location().toString();
            if (pc instanceof BlockEntity be) {
                pos = be.getBlockPos();
                if (be.getLevel() != null)
                    dim = be.getLevel().dimension().location().toString();
            } else if (pc instanceof appeng.parts.AEBasePart part && part.getBlockEntity() != null) {
                BlockEntity be = part.getBlockEntity();
                pos = be.getBlockPos();
                if (be.getLevel() != null)
                    dim = be.getLevel().dimension().location().toString();
            }
            InternalInventory inv = pc.getTerminalPatternInventory();
            int size = inv.size();
            List<ItemStack> slotList = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                slotList.add(inv.getStackInSlot(i).copy());
            }
            out.add(new MnemosynePayloads.PatternProviderView(id, name, pos, dim, icon, size, slotList));
        }
        return out;
    }

    private boolean matchesPatternShowMode(PatternContainer pc) {
        if (patternAccessShowMode == 2)
            return true; // ALL
        if (!pc.isVisibleInTerminal())
            return false;
        if (patternAccessShowMode == 1) { // NOT_FULL
            InternalInventory inv = pc.getTerminalPatternInventory();
            for (int i = 0; i < inv.size(); i++) {
                if (inv.getStackInSlot(i).isEmpty())
                    return true;
            }
            return false;
        }
        return true; // VISIBLE
    }

    // ==================== Tab 14: Permafrost Pantheon Module & Catalyst Units ====================

    private List<MnemosynePayloads.PatternProviderView> collectPantheonUnits() {
        IGrid grid = resolveGrid();
        if (grid == null || !getLinkStatus().connected()) {
            pantheonUnitById.clear();
            idByPantheonUnit.clear();
            return List.of();
        }
        List<com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity> units = new ArrayList<>();
        for (var ctrl : grid.getMachines(com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity.class)) {
            if (ctrl == null || !ctrl.isFormed() || ctrl.getLevel() == null) {
                continue;
            }
            Level lvl = ctrl.getLevel();
            for (BlockPos pos : ctrl.getModuleUnitPositions()) {
                if (lvl.isLoaded(pos) && lvl.getBlockEntity(pos) instanceof com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity u
                        && u.getItemHandler() != null && matchesPantheonUnitShowMode(u)) {
                    units.add(u);
                }
            }
            for (BlockPos pos : ctrl.getCatalystUnitPositions()) {
                if (lvl.isLoaded(pos) && lvl.getBlockEntity(pos) instanceof com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity u
                        && u.getItemHandler() != null && matchesPantheonUnitShowMode(u)) {
                    units.add(u);
                }
            }
        }

        List<MnemosynePayloads.PatternProviderView> out = new ArrayList<>(units.size());
        for (var unit : units) {
            long id = idByPantheonUnit.computeIfAbsent(unit, k -> {
                long newId = nextProviderId++;
                pantheonUnitById.put(newId, k);
                return newId;
            });
            BlockPos pos = unit.getBlockPos();
            String dim = unit.getLevel() != null
                    ? unit.getLevel().dimension().location().toString()
                    : player.level().dimension().location().toString();
            ItemStack icon = new ItemStack(unit.getBlockState().getBlock());
            String name = unit.getBlockState().getBlock().getName().getString() + " [" + pos.toShortString() + "]";
            var inv = unit.getItemHandler();
            int size = inv != null ? inv.getSlots() : 0;
            List<ItemStack> slotList = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                slotList.add(inv.getStackInSlot(i).copy());
            }
            out.add(new MnemosynePayloads.PatternProviderView(id, name, pos, dim, icon, size, slotList));
        }
        return out;
    }

    private boolean matchesPantheonUnitShowMode(com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity unit) {
        if (patternAccessShowMode == 1) { // NOT_FULL
            var inv = unit.getItemHandler();
            if (inv == null) return false;
            for (int i = 0; i < inv.getSlots(); i++) {
                if (inv.getStackInSlot(i).isEmpty()) return true;
            }
            return false;
        }
        return true;
    }

    private void handlePatternAccessClick(ServerPlayer sp, int slotIdx, String strArg) {
        String[] parts = strArg.split(",");
        if (parts.length < 1)
            return;
        long id;
        boolean shift = parts.length >= 2 && "1".equals(parts[1]);
        try {
            id = Long.parseLong(parts[0]);
        } catch (NumberFormatException ignored) {
            return;
        }
        if (activeTab == TAB_PANTHEON_MGR) {
            handlePantheonUnitClick(sp, id, slotIdx, shift);
            return;
        }
        PatternContainer pc = providerById.get(id);
        if (pc == null)
            return;
        InternalInventory inv = pc.getTerminalPatternInventory();
        if (slotIdx < 0 || slotIdx >= inv.size())
            return;

        ItemStack existing = inv.getStackInSlot(slotIdx);
        ItemStack carried = getCarried();

        if (shift && !existing.isEmpty()) {
            ItemStack taken = inv.extractItem(slotIdx, existing.getCount(), false);
            if (!taken.isEmpty()) {
                sp.getInventory().placeItemBackInInventory(taken);
            }
        } else if (carried.isEmpty() && !existing.isEmpty()) {
            ItemStack taken = inv.extractItem(slotIdx, existing.getCount(), false);
            setCarried(taken);
        } else if (!carried.isEmpty() && PatternDetailsHelper.isEncodedPattern(carried)) {
            if (existing.isEmpty()) {
                ItemStack single = carried.copyWithCount(1);
                ItemStack rem = inv.insertItem(slotIdx, single, false);
                if (rem.isEmpty()) {
                    carried.shrink(1);
                }
            } else {
                // Swap
                ItemStack old = inv.extractItem(slotIdx, existing.getCount(), false);
                ItemStack single = carried.copyWithCount(1);
                ItemStack rem = inv.insertItem(slotIdx, single, false);
                if (rem.isEmpty()) {
                    carried.shrink(1);
                    if (carried.isEmpty()) {
                        setCarried(old);
                    } else {
                        sp.getInventory().placeItemBackInInventory(old);
                    }
                } else {
                    inv.insertItem(slotIdx, old, false);
                }
            }
        }
        extraSyncTicker = 0;
    }

    private void handlePantheonUnitClick(ServerPlayer sp, long id, int slotIdx, boolean shift) {
        var unit = pantheonUnitById.get(id);
        if (unit == null || unit.isRemoved()) {
            return;
        }
        var inv = unit.getItemHandler();
        if (inv == null || slotIdx < 0 || slotIdx >= inv.getSlots()) {
            return;
        }
        ItemStack existing = inv.getStackInSlot(slotIdx);
        ItemStack carried = getCarried();

        if (shift && !existing.isEmpty()) {
            ItemStack taken = inv.extractItem(slotIdx, existing.getCount(), false);
            if (!taken.isEmpty()) {
                sp.getInventory().placeItemBackInInventory(taken);
            }
        } else if (carried.isEmpty() && !existing.isEmpty()) {
            ItemStack taken = inv.extractItem(slotIdx, existing.getCount(), false);
            setCarried(taken);
        } else if (!carried.isEmpty() && inv.isItemValid(slotIdx, carried)) {
            if (existing.isEmpty()) {
                ItemStack single = carried.copyWithCount(1);
                ItemStack rem = inv.insertItem(slotIdx, single, false);
                if (rem.isEmpty()) {
                    carried.shrink(1);
                }
            } else {
                ItemStack old = inv.extractItem(slotIdx, existing.getCount(), false);
                ItemStack single = carried.copyWithCount(1);
                ItemStack rem = inv.insertItem(slotIdx, single, false);
                if (rem.isEmpty()) {
                    carried.shrink(1);
                    if (carried.isEmpty()) {
                        setCarried(old);
                    } else {
                        sp.getInventory().placeItemBackInInventory(old);
                    }
                } else {
                    inv.insertItem(slotIdx, old, false);
                }
            }
        }
        extraSyncTicker = 0;
    }

    private void handleHighlightPos(ServerPlayer sp, String strArg) {
        String[] parts = strArg.split(",");
        if (parts.length >= 3) {
            try {
                BlockPos pos = new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                        Integer.parseInt(parts[2]));
                String dim = parts.length >= 4 && !parts[3].isBlank() ? parts[3]
                        : sp.level().dimension().location().toString();
                PacketDistributor.sendToPlayer(sp, new MnemosynePayloads.HighlightBlockClient(pos, dim));
                sp.displayClientMessage(
                        Component.translatable("gui.sakuramemorial.mnemosyne.highlighted_pos", pos.toShortString())
                                .withStyle(ChatFormatting.AQUA),
                        true);
            } catch (NumberFormatException ignored) {
            }
        }
    }

    // ==================== Tab 3: Real 63-Slot Cell Workbench + Cell Upgrades
    // ====================

    private void onWorkbenchCellChanged() {
        ItemStack cur = cellWorkbenchInv.getItem(0);
        if (!cur.isEmpty() && cellKeepCopyMode && !lastWorkbenchCell.isEmpty()
                && cur.getItem() instanceof ICellWorkbenchItem newCwi
                && lastWorkbenchCell.getItem() instanceof ICellWorkbenchItem oldCwi) {
            var dst = newCwi.getConfigInventory(cur);
            var src = oldCwi.getConfigInventory(lastWorkbenchCell);
            for (int i = 0; i < Math.min(dst.size(), src.size()); i++) {
                dst.setStack(i, src.getStack(i));
            }
            newCwi.setFuzzyMode(cur, oldCwi.getFuzzyMode(lastWorkbenchCell));
        }
        if (!cur.isEmpty()) {
            lastWorkbenchCell = cur.copy();
        }
        markStateDirty();
    }

    @Nullable
    private ICellWorkbenchItem getWorkbenchCellItem() {
        ItemStack st = cellWorkbenchInv.getItem(0);
        return (!st.isEmpty() && st.getItem() instanceof ICellWorkbenchItem cwi) ? cwi : null;
    }

    private void setWorkbenchCellConfigSlot(int idx, @Nullable GenericStack gs) {
        ItemStack st = cellWorkbenchInv.getItem(0);
        ICellWorkbenchItem cwi = getWorkbenchCellItem();
        if (cwi == null)
            return;
        var cfg = cwi.getConfigInventory(st);
        if (idx >= 0 && idx < cfg.size()) {
            cfg.setStack(idx, gs == null ? null : new GenericStack(gs.what(), 1L));
        }
    }

    private void partitionWorkbenchCell() {
        ItemStack st = cellWorkbenchInv.getItem(0);
        ICellWorkbenchItem cwi = getWorkbenchCellItem();
        if (cwi == null)
            return;
        StorageCell cell = StorageCells.getCellInventory(st, null);
        if (cell == null)
            return;
        var cfg = cwi.getConfigInventory(st);
        cfg.clear();
        int idx = 0;
        for (var entry : cell.getAvailableStacks()) {
            if (idx >= cfg.size())
                break;
            if (entry.getKey() != null && entry.getLongValue() > 0L) {
                cfg.setStack(idx++, new GenericStack(entry.getKey(), 1L));
            }
        }
        markStateDirty();
    }

    private void clearWorkbenchCell() {
        ItemStack st = cellWorkbenchInv.getItem(0);
        ICellWorkbenchItem cwi = getWorkbenchCellItem();
        if (cwi == null)
            return;
        cwi.getConfigInventory(st).clear();
        markStateDirty();
    }

    private void cycleWorkbenchCellFuzzy() {
        ItemStack st = cellWorkbenchInv.getItem(0);
        ICellWorkbenchItem cwi = getWorkbenchCellItem();
        if (cwi == null)
            return;
        FuzzyMode cur = cwi.getFuzzyMode(st);
        FuzzyMode[] vals = FuzzyMode.values();
        cwi.setFuzzyMode(st, vals[(cur.ordinal() + 1) % vals.length]);
        markStateDirty();
    }

    // ==================== Tab 4 & 5: Request Manager & Quantum Crafter Manager
    // ====================

    private List<MnemosynePayloads.ManagerUnitView> collectRequestManagers() {
        List<MnemosynePayloads.ManagerUnitView> out = new ArrayList<>();
        if (!MeRequesterBridge.isLoaded()) {
            return out;
        }
        MnemosyneAthenaeumCoreBlockEntity core = resolveCore();
        if (core != null && core.getLevel() instanceof ServerLevel sl) {
            String coreDim = sl.dimension().location().toString();
            int idx = 1;
            for (BlockPos rp : core.getRequestPositions()) {
                if (sl.isLoaded(rp)
                        && sl.getBlockEntity(rp) instanceof MnemosyneAthenaeumUnitBlockEntity ru
                        && ru.getKind() == MnemosyneUnitKind.REQUEST) {
                    var entries = ru.getRequestEntries();
                    List<MnemosynePayloads.ManagerSlotView> slots = new ArrayList<>(entries.size());
                    for (int i = 0; i < entries.size(); i++) {
                        var e = entries.get(i);
                        slots.add(new MnemosynePayloads.ManagerSlotView(
                                i, MnemosyneKeyHelper.wrapKeyForDisplay(e.target),
                                e.enabled, e.threshold, e.batchSize, e.status.id()));
                    }
                    out.add(new MnemosynePayloads.ManagerUnitView(rp, coreDim,
                            Component.translatable("gui.sakuramemorial.mnemosyne.unit_request_name", idx++).getString(),
                            false, slots));
                }
            }
        }
        IGrid grid = resolveGrid();
        if (grid != null && getLinkStatus().connected()) {
            String fallbackDim = player.level().dimension().location().toString();
            for (var ext : MeRequesterBridge.listExternalRequesters(grid)) {
                List<MnemosynePayloads.ManagerSlotView> slots = new ArrayList<>(ext.slots().size());
                for (var s : ext.slots()) {
                    int statusId = MnemosyneAthenaeumUnitBlockEntity.RequestStatus.fromExternalName(s.statusName())
                            .id();
                    slots.add(new MnemosynePayloads.ManagerSlotView(
                            s.index(), MnemosyneKeyHelper.wrapKeyForDisplay(s.key()),
                            s.enabled(), s.threshold(), s.batch(), statusId));
                }
                out.add(new MnemosynePayloads.ManagerUnitView(ext.pos(), fallbackDim,
                        Component.translatable("gui.sakuramemorial.mnemosyne.ext_prefix_me_req", ext.name()).getString(),
                        true, slots));
            }
        }
        return out;
    }

    private List<MnemosynePayloads.ManagerUnitView> collectQuantumManagers() {
        List<MnemosynePayloads.ManagerUnitView> out = new ArrayList<>();
        if (!AdvancedAeBridge.isLoaded()) {
            return out;
        }
        MnemosyneAthenaeumCoreBlockEntity core = resolveCore();
        if (core != null && core.getLevel() instanceof ServerLevel sl) {
            String coreDim = sl.dimension().location().toString();
            int idx = 1;
            for (BlockPos qp : core.getQuantumPositions()) {
                if (sl.isLoaded(qp)
                        && sl.getBlockEntity(qp) instanceof MnemosyneAthenaeumUnitBlockEntity qu
                        && qu.getKind() == MnemosyneUnitKind.QUANTUM_CRAFTER) {
                    var entries = qu.getQuantumEntries();
                    List<MnemosynePayloads.ManagerSlotView> slots = new ArrayList<>(entries.size());
                    for (int i = 0; i < entries.size(); i++) {
                        var e = entries.get(i);
                        List<MnemosyneUnitConfigMenu.InputReserve> reserves = new ArrayList<>();
                        if (!e.pattern.isEmpty()) {
                            for (AEKey k : MnemosyneUnitConfigMenu.extractUniquePatternInputKeys(e.pattern, sl)) {
                                reserves.add(new MnemosyneUnitConfigMenu.InputReserve(
                                        MnemosyneKeyHelper.wrapKeyForDisplay(k),
                                        e.minInputStock.getOrDefault(k, 0L)));
                            }
                        }
                        slots.add(new MnemosynePayloads.ManagerSlotView(
                                i, e.pattern.copy(), e.enabled, e.keepStock, e.minInputStock.size(), 0, reserves));
                    }
                    out.add(new MnemosynePayloads.ManagerUnitView(qp, coreDim,
                            Component.translatable("gui.sakuramemorial.mnemosyne.unit_quantum_name", idx++).getString(),
                            false, slots));
                }
            }
        }
        IGrid grid = resolveGrid();
        if (grid != null && getLinkStatus().connected()) {
            String fallbackDim = player.level().dimension().location().toString();
            for (var ext : AdvancedAeBridge.listExternalQuantumCrafters(grid)) {
                List<MnemosynePayloads.ManagerSlotView> slots = new ArrayList<>(ext.slots().size());
                for (var s : ext.slots()) {
                    List<MnemosyneUnitConfigMenu.InputReserve> reserves = new ArrayList<>();
                    for (var re : s.inputStocks().entrySet()) {
                        reserves.add(new MnemosyneUnitConfigMenu.InputReserve(
                                MnemosyneKeyHelper.wrapKeyForDisplay(re.getKey()),
                                re.getValue() != null ? re.getValue() : 0L));
                    }
                    slots.add(new MnemosynePayloads.ManagerSlotView(
                            s.index(), s.pattern().copy(), s.enabled(), s.maxCrafted(), s.inputStocks().size(),
                            s.invalid() ? 1 : 0, reserves));
                }
                out.add(new MnemosynePayloads.ManagerUnitView(ext.pos(), fallbackDim,
                        Component.translatable("gui.sakuramemorial.mnemosyne.ext_prefix_advae", ext.name()).getString(),
                        true, slots));
            }
        }
        return out;
    }

    private void handleManagerRequestClick(ServerPlayer sp, int slotIdx, String strArg) {
        String[] parts = strArg.split(",");
        if (parts.length < 4 || !(sp.level() instanceof ServerLevel sl))
            return;
        try {
            BlockPos pos = new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]));
            boolean ext = "1".equals(parts[3]);
            ItemStack carried = getCarried();
            AEKey key = carried.isEmpty() ? null : MnemosyneKeyHelper.extractKeyFromStack(carried, null);
            if (key == null && !carried.isEmpty())
                key = MnemosyneKeyHelper.extractContainedGenericKey(carried);
            ServerLevel targetLvl = resolveTargetLevel(sl, pos, ext);
            if (ext) {
                MeRequesterBridge.setExternalRequestKey(targetLvl, pos, slotIdx, key);
            } else if (targetLvl.isLoaded(pos)
                    && targetLvl.getBlockEntity(pos) instanceof MnemosyneAthenaeumUnitBlockEntity ru) {
                if (slotIdx >= 0 && slotIdx < ru.getRequestEntries().size()) {
                    ru.getRequestEntries().get(slotIdx).target = key;
                    ru.setChanged();
                }
            }
            extraSyncTicker = 0;
        } catch (NumberFormatException ignored) {
        }
    }

    private void handleManagerRequestConfig(ServerPlayer sp, int slotIdx, String strArg) {
        String[] parts = strArg.split(",");
        if (parts.length < 7 || !(sp.level() instanceof ServerLevel sl))
            return;
        try {
            BlockPos pos = new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]));
            boolean ext = "1".equals(parts[3]);
            boolean en = "1".equals(parts[4]);
            long th = Math.max(0L, Long.parseLong(parts[5]));
            long batch = Math.max(1L, Long.parseLong(parts[6]));
            ServerLevel targetLvl = resolveTargetLevel(sl, pos, ext);
            if (ext) {
                MeRequesterBridge.updateExternalRequest(targetLvl, pos, slotIdx, en, th, batch);
            } else if (targetLvl.isLoaded(pos)
                    && targetLvl.getBlockEntity(pos) instanceof MnemosyneAthenaeumUnitBlockEntity ru) {
                if (slotIdx >= 0 && slotIdx < ru.getRequestEntries().size()) {
                    var e = ru.getRequestEntries().get(slotIdx);
                    e.enabled = en;
                    e.threshold = th;
                    e.batchSize = batch;
                    ru.setChanged();
                }
            }
            extraSyncTicker = 0;
        } catch (NumberFormatException ignored) {
        }
    }

    private void handleManagerQuantumClick(ServerPlayer sp, int slotIdx, String strArg) {
        String[] parts = strArg.split(",");
        if (parts.length < 4 || !(sp.level() instanceof ServerLevel sl))
            return;
        try {
            BlockPos pos = new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]));
            boolean ext = "1".equals(parts[3]);
            ItemStack carried = getCarried();
            if (!carried.isEmpty() && !PatternDetailsHelper.isEncodedPattern(carried)) {
                return;
            }
            ServerLevel targetLvl = resolveTargetLevel(sl, pos, ext);
            if (ext) {
                ItemStack prev = AdvancedAeBridge.swapExternalPattern(targetLvl, pos, slotIdx, carried);
                if (carried.isEmpty()) {
                    setCarried(prev);
                } else {
                    carried.shrink(1);
                    if (!prev.isEmpty())
                        sp.getInventory().placeItemBackInInventory(prev);
                }
            } else if (targetLvl.isLoaded(pos)
                    && targetLvl.getBlockEntity(pos) instanceof MnemosyneAthenaeumUnitBlockEntity qu) {
                if (slotIdx >= 0 && slotIdx < qu.getQuantumEntries().size()) {
                    var e = qu.getQuantumEntries().get(slotIdx);
                    ItemStack prev = e.pattern.copy();
                    if (carried.isEmpty()) {
                        e.pattern = ItemStack.EMPTY;
                        e.minInputStock.clear();
                        setCarried(prev);
                    } else {
                        if (SakuraWonderlandPatternHelper.decodeAndValidate(carried, targetLvl) == null) {
                            return;
                        }
                        e.pattern = carried.copyWithCount(1);
                        e.minInputStock.clear();
                        carried.shrink(1);
                        if (!prev.isEmpty())
                            sp.getInventory().placeItemBackInInventory(prev);
                    }
                    qu.setChanged();
                }
            }
            extraSyncTicker = 0;
        } catch (NumberFormatException ignored) {
        }
    }

    private void handleManagerQuantumConfig(ServerPlayer sp, int slotIdx, String strArg) {
        String[] parts = strArg.split(",");
        if (parts.length < 6 || !(sp.level() instanceof ServerLevel sl))
            return;
        try {
            BlockPos pos = new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]));
            boolean ext = "1".equals(parts[3]);
            boolean en = "1".equals(parts[4]);
            long keep = Math.max(0L, Long.parseLong(parts[5]));
            boolean toggled = parts.length >= 7 && "1".equals(parts[6]);
            ServerLevel targetLvl = resolveTargetLevel(sl, pos, ext);
            if (ext) {
                if (toggled) {
                    AdvancedAeBridge.toggleExternalPatternEnabled(targetLvl, pos, slotIdx);
                }
                AdvancedAeBridge.setExternalMaxCrafted(targetLvl, pos, slotIdx, keep);
            } else if (targetLvl.isLoaded(pos)
                    && targetLvl.getBlockEntity(pos) instanceof MnemosyneAthenaeumUnitBlockEntity qu
                    && qu.getKind() == MnemosyneUnitKind.QUANTUM_CRAFTER) {
                if (slotIdx >= 0 && slotIdx < qu.getQuantumEntries().size()) {
                    var e = qu.getQuantumEntries().get(slotIdx);
                    e.enabled = en;
                    e.keepStock = keep;
                    qu.setChanged();
                }
            }
            extraSyncTicker = 0;
        } catch (NumberFormatException ignored) {
        }
    }

    private void handleManagerQuantumInputReserve(ServerPlayer sp, int slotIdx, String strArg) {
        String[] parts = strArg.split(",");
        if (parts.length < 6 || !(sp.level() instanceof ServerLevel sl))
            return;
        try {
            BlockPos pos = new BlockPos(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]));
            boolean ext = "1".equals(parts[3]);
            int inputIdx = Integer.parseInt(parts[4]);
            long reserve = Math.max(0L, Long.parseLong(parts[5]));
            ServerLevel targetLvl = resolveTargetLevel(sl, pos, ext);
            if (ext) {
                AdvancedAeBridge.setExternalInputStock(targetLvl, pos, slotIdx, inputIdx, reserve);
            } else if (targetLvl.isLoaded(pos)
                    && targetLvl.getBlockEntity(pos) instanceof MnemosyneAthenaeumUnitBlockEntity qu
                    && qu.getKind() == MnemosyneUnitKind.QUANTUM_CRAFTER) {
                if (slotIdx >= 0 && slotIdx < qu.getQuantumEntries().size() && inputIdx >= 0) {
                    var e = qu.getQuantumEntries().get(slotIdx);
                    List<AEKey> keys = MnemosyneUnitConfigMenu.extractUniquePatternInputKeys(e.pattern, targetLvl);
                    if (inputIdx < keys.size()) {
                        AEKey k = keys.get(inputIdx);
                        if (reserve <= 0L) {
                            e.minInputStock.remove(k);
                        } else {
                            e.minInputStock.put(k, reserve);
                        }
                        qu.setChanged();
                    }
                }
            }
            extraSyncTicker = 0;
        } catch (NumberFormatException ignored) {
        }
    }

    private ServerLevel resolveTargetLevel(ServerLevel fallback, BlockPos pos, boolean external) {
        if (!external) {
            MnemosyneAthenaeumCoreBlockEntity core = resolveCore();
            if (core != null && core.getLevel() instanceof ServerLevel coreLvl) {
                return coreLvl;
            }
        }
        return fallback;
    }

    // ==================== Tabs 6..12: Complete Vanilla Workbenches + Dual-Mode
    // Enchanting ====================

    private void recomputeUtilityOutput() {
        if (recomputing)
            return;
        Level lvl = player.level();
        if (lvl.isClientSide)
            return;
        recomputing = true;
        try {
            ItemStack a = utilInv.getItem(0);
            ItemStack b = utilInv.getItem(1);
            ItemStack c = utilInv.getItem(2);
            ItemStack result = ItemStack.EMPTY;
            anvilRepairCost = 0;
            anvilMaterialUsed = 0;

            switch (activeTab) {
                case TAB_STONECUTTER -> {
                    if (!a.isEmpty()) {
                        var recipes = lvl.getRecipeManager().getRecipesFor(RecipeType.STONECUTTING,
                                new SingleRecipeInput(a), lvl);
                        if (!recipes.isEmpty()) {
                            int idx = Math.max(0, Math.min(selectedStonecutterIndex, recipes.size() - 1));
                            selectedStonecutterIndex = idx;
                            result = recipes.get(idx).value().assemble(new SingleRecipeInput(a), lvl.registryAccess());
                        }
                    }
                }
                case TAB_SMITHING -> {
                    if (!a.isEmpty() && !b.isEmpty()) {
                        SmithingRecipeInput si = new SmithingRecipeInput(a, b, c);
                        var opt = lvl.getRecipeManager().getRecipeFor(RecipeType.SMITHING, si, lvl);
                        if (opt.isPresent()) {
                            result = opt.get().value().assemble(si, lvl.registryAccess());
                        }
                    }
                }
                case TAB_ANVIL -> result = computeAnvilOutput(a, b);
                case TAB_GRINDSTONE -> result = computeGrindstoneOutput(a, b);
                case TAB_LOOM -> result = computeLoomOutput(lvl, a, b, c);
                case TAB_CARTOGRAPHY -> result = computeCartographyPreview(lvl, a, b);
                case TAB_ENCHANTING -> recomputeEnchantPreviews();
                default -> {
                }
            }
            utilInv.setItem(3, result);
            markStateDirty();
        } finally {
            recomputing = false;
        }
    }

    private ItemStack computeAnvilOutput(ItemStack left, ItemStack right) {
        if (left.isEmpty())
            return ItemStack.EMPTY;
        ItemStack out = left.copy();
        int cost = 0;
        int baseCost = left.getOrDefault(DataComponents.REPAIR_COST, 0);
        boolean modified = false;

        if (!right.isEmpty()) {
            if (out.isDamageableItem() && out.getItem().isValidRepairItem(left, right)) {
                int dmg = out.getDamageValue();
                int step = Math.max(1, out.getMaxDamage() / 4);
                int used = 0;
                while (dmg > 0 && used < right.getCount()) {
                    dmg = Math.max(0, dmg - step);
                    used++;
                    cost++;
                }
                if (used > 0) {
                    out.setDamageValue(dmg);
                    anvilMaterialUsed = used;
                    modified = true;
                }
            } else {
                boolean isBook = right.is(Items.ENCHANTED_BOOK);
                if (!isBook && (!out.is(right.getItem()) || !out.isDamageableItem())) {
                    return ItemStack.EMPTY;
                }
                if (out.isDamageableItem() && !isBook) {
                    int remL = out.getMaxDamage() - out.getDamageValue();
                    int remR = right.getMaxDamage() - right.getDamageValue();
                    int bonus = out.getMaxDamage() * 12 / 100;
                    int newDmg = Math.max(0, out.getMaxDamage() - (remL + remR + bonus));
                    if (newDmg < out.getDamageValue()) {
                        out.setDamageValue(newDmg);
                        cost += 2;
                        modified = true;
                    }
                }
                // Merge enchantments following vanilla compatibility & level rules
                ItemEnchantments.Mutable merged = new ItemEnchantments.Mutable(
                        EnchantmentHelper.getEnchantmentsForCrafting(out));
                ItemEnchantments rightEnchs = EnchantmentHelper.getEnchantmentsForCrafting(right);
                boolean anyApplied = false;
                for (Object2IntMap.Entry<Holder<Enchantment>> e : rightEnchs.entrySet()) {
                    Holder<Enchantment> holder = e.getKey();
                    int rLvl = e.getIntValue();
                    int lLvl = merged.getLevel(holder);
                    int nextLvl = (lLvl == rLvl) ? Math.min(rLvl + 1, holder.value().getMaxLevel())
                            : Math.max(lLvl, rLvl);
                    boolean compatible = out.is(Items.ENCHANTED_BOOK) || out.supportsEnchantment(holder);
                    if (compatible) {
                        for (Holder<Enchantment> existing : merged.keySet()) {
                            if (!existing.equals(holder) && !Enchantment.areCompatible(holder, existing)) {
                                compatible = false;
                                cost++;
                                break;
                            }
                        }
                    }
                    if (compatible && nextLvl > 0) {
                        merged.set(holder, nextLvl);
                        int weightCost = Math.max(1, holder.value().getAnvilCost() / (isBook ? 2 : 1));
                        cost += weightCost * nextLvl;
                        anyApplied = true;
                        modified = true;
                    }
                }
                if (anyApplied) {
                    EnchantmentHelper.setEnchantments(out, merged.toImmutable());
                } else if (!modified) {
                    return ItemStack.EMPTY;
                }
                baseCost += right.getOrDefault(DataComponents.REPAIR_COST, 0);
            }
        }

        if (!anvilRenameText.isBlank() && !anvilRenameText.equals(left.getHoverName().getString())) {
            out.set(DataComponents.CUSTOM_NAME, Component.literal(anvilRenameText));
            cost += 1;
            modified = true;
        }
        if (!modified) {
            return ItemStack.EMPTY;
        }
        this.anvilRepairCost = Math.max(1, cost + baseCost);
        out.set(DataComponents.REPAIR_COST, Math.min(39, baseCost * 2 + 1));
        return out;
    }

    private ItemStack computeGrindstoneOutput(ItemStack top, ItemStack bot) {
        if (top.isEmpty() && bot.isEmpty())
            return ItemStack.EMPTY;
        if (!top.isEmpty() && !bot.isEmpty()) {
            if (!top.is(bot.getItem()) || !top.isDamageableItem() || top.getCount() != 1 || bot.getCount() != 1) {
                return ItemStack.EMPTY;
            }
            int max = top.getMaxDamage();
            int remA = max - top.getDamageValue();
            int remB = max - bot.getDamageValue();
            int combined = Math.min(max, remA + remB + max * 5 / 100);
            ItemStack out = new ItemStack(top.getItem());
            out.setDamageValue(Math.max(0, max - combined));
            copyCursesOnly(out, top, bot);
            return out;
        }
        ItemStack src = !top.isEmpty() ? top : bot;
        ItemEnchantments enchs = EnchantmentHelper.getEnchantmentsForCrafting(src);
        boolean hasNonCurse = false;
        for (var e : enchs.entrySet()) {
            if (!e.getKey().is(EnchantmentTags.CURSE)) {
                hasNonCurse = true;
                break;
            }
        }
        if (!hasNonCurse && src.getOrDefault(DataComponents.REPAIR_COST, 0) == 0) {
            return ItemStack.EMPTY;
        }
        ItemStack out = src.is(Items.ENCHANTED_BOOK) ? new ItemStack(Items.BOOK) : src.copy();
        out.remove(DataComponents.REPAIR_COST);
        copyCursesOnly(out, src, ItemStack.EMPTY);
        return out;
    }

    private static void copyCursesOnly(ItemStack target, ItemStack a, ItemStack b) {
        ItemEnchantments.Mutable curses = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (ItemStack s : new ItemStack[] { a, b }) {
            if (s.isEmpty())
                continue;
            for (var e : EnchantmentHelper.getEnchantmentsForCrafting(s).entrySet()) {
                if (e.getKey().is(EnchantmentTags.CURSE)) {
                    curses.set(e.getKey(), Math.max(curses.getLevel(e.getKey()), e.getIntValue()));
                }
            }
        }
        ItemEnchantments imm = curses.toImmutable();
        if (target.is(Items.BOOK) && !imm.isEmpty()) {
            // Preserve curses on book
            target.set(DataComponents.STORED_ENCHANTMENTS, imm);
        } else {
            EnchantmentHelper.setEnchantments(target, imm);
        }
    }

    private List<Holder<BannerPattern>> getSelectableLoomPatterns(Level lvl, ItemStack patternItemStack) {
        var reg = lvl.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN);
        if (!patternItemStack.isEmpty() && patternItemStack.getItem() instanceof BannerPatternItem bpi) {
            return reg.get(bpi.getBannerPattern()).map(named -> named.stream().toList()).orElse(List.of());
        }
        return reg.get(BannerPatternTags.NO_ITEM_REQUIRED).map(named -> named.stream().toList()).orElse(List.of());
    }

    private ItemStack computeLoomOutput(Level lvl, ItemStack banner, ItemStack dye, ItemStack patItem) {
        if (banner.isEmpty() || dye.isEmpty()
                || !(banner.getItem() instanceof BannerItem) || !(dye.getItem() instanceof DyeItem di)) {
            return ItemStack.EMPTY;
        }
        List<Holder<BannerPattern>> patterns = getSelectableLoomPatterns(lvl, patItem);
        if (patterns.isEmpty())
            return ItemStack.EMPTY;
        int idx = Math.max(0, Math.min(selectedLoomIndex, patterns.size() - 1));
        selectedLoomIndex = idx;
        Holder<BannerPattern> chosen = patterns.get(idx);
        DyeColor color = di.getDyeColor();

        ItemStack out = banner.copyWithCount(1);
        BannerPatternLayers cur = out.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        if (cur.layers().size() >= 6)
            return ItemStack.EMPTY;
        BannerPatternLayers updated = new BannerPatternLayers.Builder().addAll(cur).add(chosen, color).build();
        out.set(DataComponents.BANNER_PATTERNS, updated);
        return out;
    }

    private ItemStack computeCartographyPreview(Level lvl, ItemStack mapStack, ItemStack extra) {
        if (mapStack.isEmpty() || !mapStack.is(Items.FILLED_MAP) || extra.isEmpty()) {
            return ItemStack.EMPTY;
        }
        MapItemSavedData data = MapItem.getSavedData(mapStack, lvl);
        if (data == null)
            return ItemStack.EMPTY;
        if (extra.is(Items.MAP)) {
            return mapStack.copyWithCount(2);
        }
        if (extra.is(Items.PAPER) && !data.locked && data.scale < 4) {
            ItemStack preview = mapStack.copyWithCount(1);
            preview.set(DataComponents.MAP_POST_PROCESSING, net.minecraft.world.item.component.MapPostProcessing.SCALE);
            return preview;
        }
        if (extra.is(Items.GLASS_PANE) && !data.locked) {
            ItemStack preview = mapStack.copyWithCount(1);
            preview.set(DataComponents.MAP_POST_PROCESSING, net.minecraft.world.item.component.MapPostProcessing.LOCK);
            return preview;
        }
        return ItemStack.EMPTY;
    }

    private void consumeUtilityInputs(Player p, ItemStack taken) {
        if (p.level().isClientSide)
            return;
        recomputing = true;
        try {
            switch (activeTab) {
                case TAB_STONECUTTER -> utilInv.getItem(0).shrink(1);
                case TAB_SMITHING -> {
                    utilInv.getItem(0).shrink(1);
                    utilInv.getItem(1).shrink(1);
                    utilInv.getItem(2).shrink(1);
                }
                case TAB_ANVIL -> {
                    if (!p.getAbilities().instabuild && anvilRepairCost > 0) {
                        p.giveExperienceLevels(-anvilRepairCost);
                    }
                    utilInv.setItem(0, ItemStack.EMPTY);
                    if (!utilInv.getItem(1).isEmpty()) {
                        utilInv.getItem(1).shrink(anvilMaterialUsed > 0 ? anvilMaterialUsed : 1);
                    }
                    p.level().playSound(null, p.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.8f, 1.0f);
                }
                case TAB_GRINDSTONE -> {
                    if (p.level() instanceof ServerLevel sl) {
                        int xp = computeGrindstoneXp(utilInv.getItem(0)) + computeGrindstoneXp(utilInv.getItem(1));
                        if (xp > 0) {
                            ExperienceOrb.award(sl, p.position(), xp);
                        }
                    }
                    utilInv.setItem(0, ItemStack.EMPTY);
                    utilInv.setItem(1, ItemStack.EMPTY);
                    p.level().playSound(null, p.blockPosition(), SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.8f,
                            1.0f);
                }
                case TAB_LOOM -> {
                    utilInv.getItem(0).shrink(1);
                    utilInv.getItem(1).shrink(1);
                    p.level().playSound(null, p.blockPosition(), SoundEvents.UI_LOOM_TAKE_RESULT, SoundSource.BLOCKS,
                            0.8f, 1.0f);
                }
                case TAB_CARTOGRAPHY -> {
                    ItemStack mapStack = utilInv.getItem(0);
                    ItemStack extra = utilInv.getItem(1);
                    // Perform real map scaling/locking on ServerLevel when taken
                    if (p.level() instanceof ServerLevel sl) {
                        MapId oldId = mapStack.get(DataComponents.MAP_ID);
                        MapItemSavedData oldData = oldId != null ? sl.getMapData(oldId) : null;
                        if (oldData != null && extra.is(Items.PAPER) && !oldData.locked && oldData.scale < 4) {
                            MapId newId = sl.getFreeMapId();
                            sl.setMapData(newId, oldData.scaled());
                            taken.set(DataComponents.MAP_ID, newId);
                            taken.remove(DataComponents.MAP_POST_PROCESSING);
                        } else if (oldData != null && extra.is(Items.GLASS_PANE) && !oldData.locked) {
                            MapId newId = sl.getFreeMapId();
                            sl.setMapData(newId, oldData.locked());
                            taken.set(DataComponents.MAP_ID, newId);
                            taken.remove(DataComponents.MAP_POST_PROCESSING);
                        }
                    }
                    // Consume BOTH inputs cleanly (fixes dupe bug!)
                    mapStack.shrink(1);
                    extra.shrink(1);
                    p.level().playSound(null, p.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT,
                            SoundSource.BLOCKS, 0.8f, 1.0f);
                }
                default -> {
                }
            }
        } finally {
            recomputing = false;
        }
        recomputeUtilityOutput();
    }

    private static int computeGrindstoneXp(ItemStack stack) {
        if (stack.isEmpty())
            return 0;
        int xp = 0;
        for (var e : EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet()) {
            if (!e.getKey().is(EnchantmentTags.CURSE)) {
                xp += e.getKey().value().getMinCost(e.getIntValue());
            }
        }
        return xp > 0 ? Math.max(1, (int) Math.ceil(xp / 2.0)) : 0;
    }

    // ==================== Tab 12: Dual-Mode Enchanting (Real Clues + Persisted
    // Apothic Presets) ====================

    private void recomputeEnchantPreviews() {
        if (!(player.level() instanceof ServerLevel sl))
            return;
        ItemStack target = utilInv.getItem(0);
        for (int i = 0; i < 3; i++) {
            enchantCosts[i] = 0;
            enchantClues[i] = "";
            cachedEnchantRolls[i] = List.of();
        }
        if (target.isEmpty() || !target.isEnchantable())
            return;

        HolderLookup.RegistryLookup<Enchantment> lookup = sl.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        MnemosyneAthenaeumCoreBlockEntity core = resolveCore();
        boolean useApothic = core != null && core.hasApothicUnit() && ApothicEnchantingBridge.isLoaded();
        int seed = player.getEnchantmentSeed();

        for (int slot = 0; slot < 3; slot++) {
            RandomSource rand = RandomSource.create(seed + slot * 31L);
            int power;
            List<EnchantmentInstance> rolled;
            if (useApothic) {
                power = ApothicEnchantingBridge.computeSlotCost(rand, slot, apothicParams.eterna(), target);
                rolled = ApothicEnchantingBridge.selectEnchantments(rand, target, Math.max(1, power), apothicParams,
                        lookup);
            } else {
                power = EnchantmentHelper.getEnchantmentCost(rand, slot, 15, target);
                rolled = EnchantmentHelper.selectEnchantment(rand, target, power,
                        lookup.listElements()
                                .filter(e -> !e.is(EnchantmentTags.TREASURE) && !e.is(EnchantmentTags.CURSE))
                                .map(h -> (Holder<Enchantment>) h));
            }
            enchantCosts[slot] = Math.max(1, power);
            cachedEnchantRolls[slot] = rolled;
            int clueLimit = useApothic ? Math.max(1, apothicParams.clues()) : 1;
            StringBuilder clueSb = new StringBuilder();
            for (int c = 0; c < Math.min(clueLimit, rolled.size()); c++) {
                if (c > 0)
                    clueSb.append(", ");
                var ei = rolled.get(c);
                clueSb.append(Enchantment.getFullname(ei.enchantment, ei.level).getString());
            }
            if (rolled.size() > clueLimit) {
                clueSb.append(" +").append(rolled.size() - clueLimit);
            }
            enchantClues[slot] = clueSb.toString();
        }
    }

    private void applyEnchantTier(ServerPlayer sp, int slotIndex) {
        if (slotIndex < 0 || slotIndex > 2 || !(sp.level() instanceof ServerLevel sl))
            return;
        ItemStack target = utilInv.getItem(0);
        if (target.isEmpty() || !target.isEnchantable())
            return;
        recomputeEnchantPreviews();
        List<EnchantmentInstance> rolled = cachedEnchantRolls[slotIndex];
        if (rolled.isEmpty())
            return;

        int reqLevel = enchantCosts[slotIndex];
        int levelCost = slotIndex + 1;
        int lapisCost = slotIndex + 1;
        if (!sp.getAbilities().instabuild) {
            if (sp.experienceLevel < reqLevel)
                return;
            if (!consumeLapisFromMeOrPlayer(sp, lapisCost))
                return;
            sp.onEnchantmentPerformed(target, levelCost);
        }
        applyEnchantInstances(target, rolled);
        sl.playSound(null, sp.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0f, 1.0f);
        recomputeEnchantPreviews();
        markStateDirty();
    }

    private void applySelfSelectedEnchant(ServerPlayer sp, ResourceLocation enchId, int level) {
        if (!(sp.level() instanceof ServerLevel sl))
            return;
        ItemStack target = utilInv.getItem(0);
        if (target.isEmpty() || enchId == null || level <= 0)
            return;
        HolderLookup.RegistryLookup<Enchantment> lookup = sl.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Optional<Holder.Reference<Enchantment>> opt = lookup.get(ResourceKey.create(Registries.ENCHANTMENT, enchId));
        if (opt.isEmpty())
            return;
        Holder<Enchantment> holder = opt.get();
        int maxAllowed = holder.value().getMaxLevel();
        MnemosyneAthenaeumCoreBlockEntity core = resolveCore();
        if (core != null && core.hasApothicUnit() && ApothicEnchantingBridge.isLoaded()) {
            maxAllowed = Math.max(maxAllowed, maxAllowed + 3);
        }
        int finalLvl = Math.min(level, maxAllowed);
        int xpCost = Math.max(1, finalLvl * 3);
        int lapisCost = Math.max(1, finalLvl);
        if (!sp.getAbilities().instabuild) {
            if (sp.experienceLevel < xpCost || !consumeLapisFromMeOrPlayer(sp, lapisCost))
                return;
            sp.giveExperienceLevels(-xpCost);
        }
        if (target.is(Items.BOOK)) {
            ItemStack enchBook = new ItemStack(Items.ENCHANTED_BOOK);
            enchBook.enchant(holder, finalLvl);
            utilInv.setItem(0, enchBook);
        } else {
            target.enchant(holder, finalLvl);
        }
        sl.playSound(null, sp.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0f, 1.15f);
        markStateDirty();
    }

    private void applyEnchantInstances(ItemStack target, List<EnchantmentInstance> rolled) {
        if (target.is(Items.BOOK)) {
            ItemStack enchBook = new ItemStack(Items.ENCHANTED_BOOK);
            for (EnchantmentInstance ei : rolled)
                enchBook.enchant(ei.enchantment, ei.level);
            utilInv.setItem(0, enchBook);
        } else {
            for (EnchantmentInstance ei : rolled)
                target.enchant(ei.enchantment, ei.level);
        }
    }

    private boolean consumeLapisFromMeOrPlayer(ServerPlayer sp, int needed) {
        IGrid grid = resolveGrid();
        AEItemKey lapisKey = AEItemKey.of(Items.LAPIS_LAZULI);
        if (grid != null && getLinkStatus().connected() && lapisKey != null) {
            MEStorage me = grid.getStorageService().getInventory();
            IActionSource src = IActionSource.ofPlayer(sp);
            if (me.extract(lapisKey, needed, Actionable.SIMULATE, src) >= needed) {
                me.extract(lapisKey, needed, Actionable.MODULATE, src);
                return true;
            }
        }
        int found = 0;
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) {
            ItemStack s = sp.getInventory().getItem(i);
            if (s.is(Items.LAPIS_LAZULI))
                found += s.getCount();
        }
        if (found < needed)
            return false;
        int rem = needed;
        for (int i = 0; i < sp.getInventory().getContainerSize() && rem > 0; i++) {
            ItemStack s = sp.getInventory().getItem(i);
            if (s.is(Items.LAPIS_LAZULI)) {
                int take = Math.min(rem, s.getCount());
                s.shrink(take);
                rem -= take;
            }
        }
        return true;
    }

    // ==================== Wireless Settings ====================

    private void handleWirelessToggle(int kind) {
        if (mnemosyneHost == null || !mnemosyneHost.isWirelessTerminal())
            return;
        var cur = mnemosyneHost.getTerminalState();
        ModDataComponents.MnemosyneTerminalState next = switch (kind) {
            case 0 -> new ModDataComponents.MnemosyneTerminalState(cur.lastTab(), !cur.restock(), cur.stow(),
                    cur.pickBlock(), cur.magnetMode(), cur.apothicPresets());
            case 1 -> new ModDataComponents.MnemosyneTerminalState(cur.lastTab(), cur.restock(), !cur.stow(),
                    cur.pickBlock(), cur.magnetMode(), cur.apothicPresets());
            case 2 -> new ModDataComponents.MnemosyneTerminalState(cur.lastTab(), cur.restock(), cur.stow(),
                    !cur.pickBlock(), cur.magnetMode(), cur.apothicPresets());
            case 3 -> new ModDataComponents.MnemosyneTerminalState(cur.lastTab(), cur.restock(), cur.stow(),
                    cur.pickBlock(), (cur.magnetMode() + 1) % 3, cur.apothicPresets());
            default -> cur;
        };
        mnemosyneHost.setTerminalState(next);
        markStateDirty();
    }

    // ==================== Server Sync Tick ====================

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (!(player instanceof ServerPlayer sp))
            return;

        if (stateDirty || stateSyncTicker-- <= 0) {
            stateDirty = false;
            stateSyncTicker = 15;
            sendLecternStateSync(sp);
        }
        if (!bigAmountFullSyncSent || bigAmountSyncTicker-- <= 0) {
            bigAmountSyncTicker = 5;
            syncBigAmounts(sp);
        }
        if ((activeTab == TAB_PATTERN_ACCESS || activeTab == TAB_PANTHEON_MGR
                || activeTab == TAB_REQUEST_MGR || activeTab == TAB_QUANTUM_MGR)
                && extraSyncTicker-- <= 0) {
            extraSyncTicker = 15;
            if (activeTab == TAB_PATTERN_ACCESS) {
                PacketDistributor.sendToPlayer(sp, new MnemosynePayloads.SyncPatternAccess(
                        containerId, patternAccessShowMode, collectPatternProviders()));
            } else if (activeTab == TAB_PANTHEON_MGR) {
                PacketDistributor.sendToPlayer(sp, new MnemosynePayloads.SyncPatternAccess(
                        containerId, patternAccessShowMode, collectPantheonUnits()));
            } else {
                PacketDistributor.sendToPlayer(sp, new MnemosynePayloads.SyncManagers(
                        containerId, collectRequestManagers(), collectQuantumManagers()));
            }
        }
    }

    private void syncBigAmounts(ServerPlayer sp) {
        Map<AEKey, BigInteger> current;
        if (getLinkStatus().connected()) {
            IGrid grid = resolveGrid();
            MEStorage root = grid != null ? grid.getStorageService().getInventory() : this.storage;
            current = com.sakurarina.sakuramemorial.ae2.BigAmountStorageCollector
                    .collectOverflowingAmounts(root, getPreviousAvailableStacks());
        } else {
            current = Map.of();
        }

        if (!bigAmountFullSyncSent) {
            bigAmountFullSyncSent = true;
            lastSentBigAmounts.clear();
            if (!current.isEmpty()) {
                lastSentBigAmounts.putAll(current);
                List<MnemosynePayloads.BigAmountEntry> updates = new ArrayList<>(current.size());
                for (Map.Entry<AEKey, BigInteger> e : current.entrySet()) {
                    updates.add(new MnemosynePayloads.BigAmountEntry(e.getKey(), e.getValue()));
                }
                PacketDistributor.sendToPlayer(sp,
                        new MnemosynePayloads.SyncLecternBigAmounts(containerId, true, updates));
            }
            return;
        }

        List<MnemosynePayloads.BigAmountEntry> delta = null;
        for (Map.Entry<AEKey, BigInteger> e : current.entrySet()) {
            BigInteger prev = lastSentBigAmounts.get(e.getKey());
            if (!e.getValue().equals(prev)) {
                if (delta == null) {
                    delta = new ArrayList<>();
                }
                delta.add(new MnemosynePayloads.BigAmountEntry(e.getKey(), e.getValue()));
            }
        }
        for (AEKey prevKey : lastSentBigAmounts.keySet()) {
            if (!current.containsKey(prevKey)) {
                if (delta == null) {
                    delta = new ArrayList<>();
                }
                delta.add(new MnemosynePayloads.BigAmountEntry(prevKey, BigInteger.ZERO));
            }
        }

        if (delta != null && !delta.isEmpty()) {
            lastSentBigAmounts.clear();
            lastSentBigAmounts.putAll(current);
            PacketDistributor.sendToPlayer(sp,
                    new MnemosynePayloads.SyncLecternBigAmounts(containerId, false, delta));
        }
    }

    public void applyBigAmountsSync(boolean fullSync, List<MnemosynePayloads.BigAmountEntry> updates) {
        if (fullSync) {
            clientBigAmounts.clear();
        }
        for (MnemosynePayloads.BigAmountEntry entry : updates) {
            if (entry.key() == null) {
                continue;
            }
            if (entry.amount() == null || entry.amount().signum() <= 0) {
                clientBigAmounts.remove(entry.key());
            } else {
                clientBigAmounts.put(entry.key(), entry.amount());
            }
        }
        if (bigAmountUpdateListener != null) {
            bigAmountUpdateListener.run();
        }
    }

    @Nullable
    public BigInteger getClientBigAmount(@Nullable AEKey key) {
        return key != null ? clientBigAmounts.get(key) : null;
    }

    public void setBigAmountUpdateListener(@Nullable Runnable listener) {
        this.bigAmountUpdateListener = listener;
    }

    private void sendLecternStateSync(ServerPlayer sp) {
        IGrid grid = resolveGrid();
        MnemosyneAthenaeumCoreBlockEntity core = resolveCore();
        boolean hasCore = core != null && core.isFormed();
        boolean hasApoth = hasCore && core.hasApothicUnit() && ApothicEnchantingBridge.isLoaded();
        long lapis = 0L;
        long meBlankPatterns = 0L;
        boolean canWonderland = false;
        boolean canPantheon = false;
        boolean canQuantum = hasCore && core.getQuantumUnitCount() > 0;

        if (grid != null && getLinkStatus().connected()) {
            var avail = grid.getStorageService().getInventory().getAvailableStacks();
            AEItemKey lk = AEItemKey.of(Items.LAPIS_LAZULI);
            if (lk != null) {
                lapis = avail.get(lk);
            }
            AEItemKey bk = AEItemKey.of(AEItems.BLANK_PATTERN);
            if (bk != null) {
                meBlankPatterns = avail.get(bk);
            }
            for (var wc : grid.getMachines(SakuraWonderlandCoreBlockEntity.class)) {
                if (wc != null && wc.isFormed() && wc.hasUploadUnit()) {
                    canWonderland = true;
                    break;
                }
            }
            for (var pc : grid.getMachines(PermafrostPantheonControllerBlockEntity.class)) {
                if (pc != null && pc.isFormed() && pc.hasUploadUnit()) {
                    canPantheon = true;
                    break;
                }
            }
        }

        // Stonecutter recipe previews
        List<ItemStack> scPre = new ArrayList<>();
        if (activeTab == TAB_STONECUTTER || (activeTab == TAB_PATTERN_ENC && patternMode == PAT_MODE_STONECUTTING)) {
            ItemStack in = activeTab == TAB_STONECUTTER ? utilInv.getItem(0) : toItemStack(patternInputs.get(0));
            if (!in.isEmpty()) {
                var recipes = sp.level().getRecipeManager().getRecipesFor(RecipeType.STONECUTTING,
                        new SingleRecipeInput(in), sp.level());
                for (var r : recipes) {
                    scPre.add(r.value().assemble(new SingleRecipeInput(in), sp.level().registryAccess()));
                }
            }
        }

        // Loom pattern list (send ResourceLocation IDs so client renders real
        // BannerPattern icon tiles & localized dye tooltips!)
        List<String> loomNames = new ArrayList<>();
        if (activeTab == TAB_LOOM) {
            for (Holder<BannerPattern> h : getSelectableLoomPatterns(sp.level(), utilInv.getItem(2))) {
                loomNames.add(h.unwrapKey().map(k -> k.location().toString()).orElse(h.value().translationKey()));
            }
        }

        // Pattern encoding ghost stacks
        List<ItemStack> patInStacks = new ArrayList<>(PATTERN_INPUT_SLOTS);
        for (int i = 0; i < PATTERN_INPUT_SLOTS; i++) {
            GenericStack gs = patternInputs.get(i);
            patInStacks
                    .add(gs != null ? MnemosyneKeyHelper.wrapKeyForDisplay(gs.what(), gs.amount()) : ItemStack.EMPTY);
        }
        List<ItemStack> patOutStacks = new ArrayList<>(PATTERN_OUTPUT_SLOTS);
        for (int i = 0; i < PATTERN_OUTPUT_SLOTS; i++) {
            GenericStack gs = patternOutputs.get(i);
            patOutStacks
                    .add(gs != null ? MnemosyneKeyHelper.wrapKeyForDisplay(gs.what(), gs.amount()) : ItemStack.EMPTY);
        }

        // Cell workbench 63 config stacks
        List<ItemStack> cellCfgStacks = new ArrayList<>(CELL_CONFIG_SLOTS);
        int cellFuzzyOrd = 0;
        ItemStack wbCell = cellWorkbenchInv.getItem(0);
        ICellWorkbenchItem cwi = getWorkbenchCellItem();
        if (cwi != null) {
            var cfg = cwi.getConfigInventory(wbCell);
            for (int i = 0; i < CELL_CONFIG_SLOTS; i++) {
                GenericStack gs = i < cfg.size() ? cfg.getStack(i) : null;
                cellCfgStacks.add(gs != null ? MnemosyneKeyHelper.wrapKeyForDisplay(gs.what(), 1L) : ItemStack.EMPTY);
            }
            cellFuzzyOrd = cwi.getFuzzyMode(wbCell).ordinal();
        } else {
            for (int i = 0; i < CELL_CONFIG_SLOTS; i++)
                cellCfgStacks.add(ItemStack.EMPTY);
        }

        String apothCsv = apothicParams.eterna() + "," + apothicParams.quanta() + "," + apothicParams.arcana()
                + "," + apothicParams.rectification() + "," + apothicParams.clues()
                + "," + apothicParams.allowTreasure() + "," + apothicParams.allowCurses();

        var wState = mnemosyneHost != null ? mnemosyneHost.getTerminalState()
                : ModDataComponents.MnemosyneTerminalState.DEFAULT;
        boolean hasMag = mnemosyneHost != null
                && Ae2WtLibBridge.hasMagnetCard(mnemosyneHost.getWirelessTerminalStack());

        PacketDistributor.sendToPlayer(sp, new MnemosynePayloads.SyncLecternState(
                containerId, activeTab, hasCore, hasApoth, lapis, meBlankPatterns,
                patternMode, patternSubstitute, patternSubstituteFluids,
                canWonderland, canPantheon, canQuantum,
                anvilRepairCost, selfSelectEnchantMode,
                enchantCosts.clone(), enchantClues.clone(), apothCsv,
                scPre.size(), scPre,
                loomNames.size(), loomNames,
                patInStacks, patOutStacks,
                cellCfgStacks, cellFuzzyOrd, cellKeepCopyMode,
                wState.restock(), wState.stow(), wState.pickBlock(), wState.magnetMode(), hasMag));
    }

    // ==================== Quick-Move (Shift-Click) ====================

    @Override
    protected int transferStackToMenu(ItemStack input) {
        // Priority transfer into active tab's real work slots when applicable
        if (activeTab == TAB_PATTERN_ENC && AEItems.BLANK_PATTERN.is(input)) {
            int moved = insertIntoContainer(patternSlotInv, 0, input);
            if (moved > 0)
                return moved;
        } else if (activeTab == TAB_CELL_WORKBENCH && input.getItem() instanceof ICellWorkbenchItem cwi
                && cwi.isEditable(input)
                && cellWorkbenchInv.getItem(0).isEmpty()) {
            cellWorkbenchInv.setItem(0, input.copyWithCount(1));
            return 1;
        }
        // Otherwise delegate directly to official MEStorageMenu (inserts straight into
        // ME Network!)
        return super.transferStackToMenu(input);
    }

    private static int insertIntoContainer(SimpleContainer inv, int slot, ItemStack input) {
        ItemStack cur = inv.getItem(slot);
        if (cur.isEmpty()) {
            inv.setItem(slot, input.copy());
            return input.getCount();
        }
        if (ItemStack.isSameItemSameComponents(cur, input)) {
            int room = cur.getMaxStackSize() - cur.getCount();
            int add = Math.min(room, input.getCount());
            if (add > 0) {
                cur.grow(add);
                inv.setItem(slot, cur);
                return add;
            }
        }
        return 0;
    }

    @Override
    public ItemStack quickMoveStack(Player p, int idx) {
        if (idx >= 0 && idx < slots.size()) {
            Slot s = slots.get(idx);
            if (s instanceof CraftingOutputSlot && s.hasItem() && !p.level().isClientSide) {
                // Shift-click crafting result: craft up to 1 full stack iteratively with ME
                // auto-refill!
                ItemStack first = s.getItem().copy();
                int maxStack = first.getMaxStackSize();
                int craftedTotal = 0;
                while (craftedTotal < maxStack && s.hasItem()
                        && ItemStack.isSameItemSameComponents(s.getItem(), first)) {
                    ItemStack curOut = s.getItem().copy();
                    if (craftedTotal + curOut.getCount() > maxStack)
                        break;
                    if (!moveItemStackToPlayerInv(p, curOut))
                        break;
                    craftedTotal += curOut.getCount();
                    consumeCraftingGridAndRefill(p);
                }
                return ItemStack.EMPTY;
            }
            if (s instanceof UtilityOutputSlot && s.hasItem() && !p.level().isClientSide) {
                if (activeTab == TAB_STONECUTTER || activeTab == TAB_SMITHING) {
                    int guard = 0;
                    while (guard++ < 64 && s.hasItem()) {
                        ItemStack curOut = s.getItem().copy();
                        if (!moveItemStackToPlayerInv(p, curOut))
                            break;
                        consumeUtilityInputs(p, curOut);
                    }
                    return ItemStack.EMPTY;
                } else {
                    ItemStack curOut = s.getItem().copy();
                    if (s.mayPickup(p) && moveItemStackToPlayerInv(p, curOut)) {
                        consumeUtilityInputs(p, curOut);
                    }
                    return ItemStack.EMPTY;
                }
            }
        }
        return super.quickMoveStack(p, idx);
    }

    private boolean moveItemStackToPlayerInv(Player p, ItemStack stack) {
        ItemStack copy = stack.copy();
        if (p.getInventory().add(copy)) {
            return true;
        }
        return false;
    }

    @Override
    protected boolean canSlotsBeHidden(SlotSemantic semantic) {
        if (semantic == SlotSemantics.UPGRADE || semantic == SlotSemantics.VIEW_CELL) {
            return false;
        }
        return true;
    }

    @Override
    public void removed(Player p) {
        super.removed(p);
        if (!p.level().isClientSide) {
            if (mnemosyneHost != null) {
                persistWorkState();
            } else {
                returnContainer(p, craftInv, 9);
                returnContainer(p, patternSlotInv, 2);
                returnContainer(p, cellWorkbenchInv, 1);
                returnContainer(p, utilInv, 3);
            }
        }
    }

    private static void returnContainer(Player p, SimpleContainer inv, int count) {
        for (int i = 0; i < count; i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty()) {
                inv.setItem(i, ItemStack.EMPTY);
                p.getInventory().placeItemBackInInventory(s);
            }
        }
    }

    // ==================== Custom Slot Types ====================

    private class TabSlot extends Slot {
        private final int[] tabs;

        TabSlot(Container container, int slot, int... tabs) {
            super(container, slot, 0, 0);
            this.tabs = tabs;
        }

        @Override
        public boolean isActive() {
            for (int t : tabs) {
                if (t == activeTab)
                    return true;
            }
            return false;
        }
    }

    private class CraftingOutputSlot extends TabSlot {
        CraftingOutputSlot(Container container, int slot) {
            super(container, slot, TAB_CRAFTING);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public void onTake(Player p, ItemStack stack) {
            consumeCraftingGridAndRefill(p);
            super.onTake(p, stack);
        }
    }

    private class UtilityOutputSlot extends TabSlot {
        UtilityOutputSlot(Container container, int slot) {
            super(container, slot,
                    TAB_STONECUTTER, TAB_SMITHING, TAB_ANVIL, TAB_GRINDSTONE, TAB_LOOM, TAB_CARTOGRAPHY);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player p) {
            if (activeTab == TAB_ANVIL && !p.getAbilities().instabuild && anvilRepairCost > 0) {
                return p.experienceLevel >= anvilRepairCost;
            }
            return super.mayPickup(p);
        }

        @Override
        public void onTake(Player p, ItemStack stack) {
            consumeUtilityInputs(p, stack);
            super.onTake(p, stack);
        }
    }

    private class CellUpgradeProxySlot extends Slot {
        private final int upgradeIdx;

        CellUpgradeProxySlot(int upgradeIdx) {
            super(new SimpleContainer(1), 0, 0, 0);
            this.upgradeIdx = upgradeIdx;
        }

        @Nullable
        private IUpgradeInventory resolveCellUpgrades() {
            ItemStack cell = cellWorkbenchInv.getItem(0);
            ICellWorkbenchItem cwi = getWorkbenchCellItem();
            if (cwi == null)
                return null;
            IUpgradeInventory upg = cwi.getUpgrades(cell);
            return (upg != null && upgradeIdx < upg.size()) ? upg : null;
        }

        @Override
        public boolean isActive() {
            return activeTab == TAB_CELL_WORKBENCH && resolveCellUpgrades() != null;
        }

        @Override
        public ItemStack getItem() {
            IUpgradeInventory upg = resolveCellUpgrades();
            return upg != null ? upg.getStackInSlot(upgradeIdx) : ItemStack.EMPTY;
        }

        @Override
        public void set(ItemStack stack) {
            IUpgradeInventory upg = resolveCellUpgrades();
            if (upg != null) {
                upg.setItemDirect(upgradeIdx, stack);
                setChanged();
            }
        }

        @Override
        public ItemStack remove(int amount) {
            IUpgradeInventory upg = resolveCellUpgrades();
            return upg != null ? upg.extractItem(upgradeIdx, amount, false) : ItemStack.EMPTY;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            IUpgradeInventory upg = resolveCellUpgrades();
            return upg != null && upg.isItemValid(upgradeIdx, stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }
    }

    private class ArmorSlot extends Slot {
        private final EquipmentSlot equipSlot;

        ArmorSlot(Inventory inv, int index, EquipmentSlot equipSlot) {
            super(inv, index, 0, 0);
            this.equipSlot = equipSlot;
        }

        @Override
        public boolean isActive() {
            return activeTab != TAB_PATTERN_ACCESS && activeTab != TAB_PANTHEON_MGR;
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.canEquip(equipSlot, player);
        }

        @Override
        public boolean mayPickup(Player p) {
            ItemStack stack = getItem();
            if (!stack.isEmpty() && !p.isCreative()
                    && EnchantmentHelper.has(stack,
                            net.minecraft.world.item.enchantment.EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE)) {
                return false;
            }
            return super.mayPickup(p);
        }
    }

    private class OffhandSlot extends Slot {
        private final boolean locked;

        OffhandSlot(Inventory inv, int index, boolean locked) {
            super(inv, index, 0, 0);
            this.locked = locked;
        }

        @Override
        public boolean isActive() {
            return activeTab != TAB_PATTERN_ACCESS && activeTab != TAB_PANTHEON_MGR;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return !locked;
        }

        @Override
        public boolean mayPickup(Player p) {
            return !locked;
        }
    }

    private class TrashSlot extends Slot {
        TrashSlot(Container container, int slot) {
            super(container, slot, 0, 0);
        }

        @Override
        public boolean isActive() {
            return activeTab != TAB_PATTERN_ACCESS && activeTab != TAB_PANTHEON_MGR;
        }

        @Override
        public void set(ItemStack stack) {
            // Keeps the most recently trashed stack for 1-click undo; dropping a new stack
            // replaces & voids previous
            super.set(stack);
        }
    }
}
