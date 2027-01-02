package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.config.Actionable;
import appeng.api.config.LockCraftingMode;
import appeng.api.config.Settings;
import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.crafting.ICraftingProvider;
import appeng.api.networking.security.IActionSource;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.api.util.AECableType;
import appeng.helpers.patternprovider.PatternContainer;
import appeng.helpers.patternprovider.PatternProviderLogicHost;
import appeng.helpers.patternprovider.PatternProviderReturnInventory;
import appeng.me.service.CraftingService;
import com.sakurarina.sakuramemorial.block.LookingGlassPatternProviderBlock;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialPatternProviderBlockEntity.LockMode;
import com.sakurarina.sakuramemorial.menu.LookingGlassPatternProviderMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mirrors all encoded patterns from a linked master {@link PatternContainer} on the same ME network
 * (strictly loaded chunk, no force-loading, no mirror chaining) and pushes ingredients locally.
 */
public class LookingGlassPatternProviderBlockEntity extends BlockEntity
        implements IInWorldGridNodeHost, ICraftingProvider, MenuProvider {

    public static final int RETURN_SLOTS = PatternProviderReturnInventory.NUMBER_OF_SLOTS;
    private static final double BASE_IDLE_POWER = 3.0;

    private static final IGridNodeListener<LookingGlassPatternProviderBlockEntity> NODE_LISTENER =
            new IGridNodeListener<>() {
                @Override
                public void onSaveChanges(LookingGlassPatternProviderBlockEntity host, IGridNode node) {
                    host.setChanged();
                }

                @Override
                public void onStateChanged(LookingGlassPatternProviderBlockEntity host, IGridNode node, State state) {
                    host.updateOnlineState();
                }

                @Override
                public void onGridChanged(LookingGlassPatternProviderBlockEntity host, IGridNode node) {
                    host.updateOnlineState();
                    host.syncMirroredPatterns();
                }

                @Override
                public void onInWorldConnectionChanged(LookingGlassPatternProviderBlockEntity host, IGridNode node) {
                    host.updateOnlineState();
                }
            };

    private final IManagedGridNode mainNode;
    private final IActionSource actionSource;
    private final PatternProviderReturnInventory returnInv = new PatternProviderReturnInventory(this::setChanged);
    private final ReturnMeStorage returnMeStorage = new ReturnMeStorage();
    private final ReturnItemHandler returnItemHandler = new ReturnItemHandler();
    private final ReturnFluidHandler returnFluidHandler = new ReturnFluidHandler();

    @Nullable
    private GlobalPos masterPos = null;
    private int masterPartSide = -1;
    private String masterCachedName = "";

    private boolean followMasterSettings = true;
    private boolean blockingMode = false;
    private LockMode lockMode = LockMode.NONE;
    private int priority = 0;
    private final Map<AEKey, Long> expectedOutputs = new LinkedHashMap<>();

    private List<IPatternDetails> cachedPatterns = List.of();
    private int lastFingerprint = 0;
    private boolean masterValid = false;
    private boolean wasOnline = false;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> isNetworkOnline() ? 1 : 0;
                case 1 -> masterPos != null ? 1 : 0;
                case 2 -> masterValid ? 1 : 0;
                case 3 -> cachedPatterns.size();
                case 4 -> blockingMode ? 1 : 0;
                case 5 -> lockMode.ordinal();
                case 6 -> priority & 0xFFFF;
                case 7 -> (priority >>> 16) & 0xFFFF;
                case 8 -> followMasterSettings ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 4 -> blockingMode = value != 0;
                case 5 -> lockMode = LockMode.byOrdinal(value);
                case 6 -> priority = (priority & 0xFFFF0000) | (value & 0xFFFF);
                case 7 -> priority = ((value & 0xFFFF) << 16) | (priority & 0xFFFF);
                case 8 -> followMasterSettings = value != 0;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return 9;
        }
    };

    public LookingGlassPatternProviderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LOOKING_GLASS_PATTERN_PROVIDER.get(), pos, state);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(BASE_IDLE_POWER)
                .setExposedOnSides(EnumSet.allOf(Direction.class))
                .setVisualRepresentation(ModBlocks.LOOKING_GLASS_PATTERN_PROVIDER.get())
                .addService(ICraftingProvider.class, this)
                .setInWorldNode(true);
        this.actionSource = IActionSource.ofMachine(() -> mainNode.getNode());
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public PatternProviderReturnInventory getReturnInv() {
        return returnInv;
    }

    public MEStorage getReturnMeStorage() {
        return returnMeStorage;
    }

    public IItemHandler getReturnItemHandler() {
        return returnItemHandler;
    }

    public IFluidHandler getReturnFluidHandler() {
        return returnFluidHandler;
    }

    @Nullable
    public GlobalPos getMasterPos() {
        return masterPos;
    }

    public String getMasterCachedName() {
        return masterCachedName;
    }

    public boolean isFollowMasterSettings() {
        return followMasterSettings;
    }

    public boolean isBoundTo(GlobalPos pos, int partSide) {
        return this.masterPos != null && this.masterPos.equals(pos) && this.masterPartSide == partSide;
    }

    public boolean isMasterValid() {
        return masterValid;
    }

    public int getMirroredCount() {
        return cachedPatterns.size();
    }

    public void bindMaster(GlobalPos pos, int partSide, String targetName) {
        this.masterPos = pos;
        this.masterPartSide = partSide;
        this.masterCachedName = targetName != null ? targetName : "";
        this.lastFingerprint = 0;
        syncMirroredPatterns();
        setChanged();
        syncToClients();
    }

    public void unbindMaster() {
        this.masterPos = null;
        this.masterPartSide = -1;
        this.masterCachedName = "";
        this.masterValid = false;
        this.cachedPatterns = List.of();
        this.lastFingerprint = 0;
        ICraftingProvider.requestUpdate(mainNode);
        updateOnlineState();
        setChanged();
        syncToClients();
    }

    public void toggleFollowMasterSettings() {
        this.followMasterSettings = !this.followMasterSettings;
        if (this.followMasterSettings) {
            syncMirroredPatterns();
        }
        setChanged();
    }

    public void toggleBlockingMode() {
        this.followMasterSettings = false;
        this.blockingMode = !this.blockingMode;
        setChanged();
    }

    public void cycleLockMode() {
        this.followMasterSettings = false;
        this.lockMode = this.lockMode.next();
        if (this.lockMode != LockMode.UNTIL_RETURNED) {
            this.expectedOutputs.clear();
        }
        setChanged();
    }

    public void setPriority(int priority) {
        this.followMasterSettings = false;
        this.priority = priority;
        ICraftingProvider.requestUpdate(mainNode);
        setChanged();
    }

    public void adjustPriority(int delta) {
        this.followMasterSettings = false;
        long next = (long) this.priority + (long) delta;
        this.priority = (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, next));
        ICraftingProvider.requestUpdate(mainNode);
        setChanged();
    }

    private void syncToClients() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public boolean isNetworkOnline() {
        return mainNode.isActive() && mainNode.isPowered();
    }

    private boolean isLocked() {
        if (lockMode == LockMode.NONE) return false;
        if (lockMode == LockMode.UNTIL_RETURNED) return !expectedOutputs.isEmpty();
        if (level == null) return false;
        boolean powered = level.hasNeighborSignal(worldPosition);
        return lockMode == LockMode.UNTIL_REDSTONE_HIGH ? !powered : powered;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LookingGlassPatternProviderBlockEntity be) {
        if (level.isClientSide) return;
        if (!be.returnInv.isEmpty() && be.isNetworkOnline()) {
            be.flushReturnInventory();
        }
        long t = level.getGameTime();
        if (t % 10L == 0L) {
            be.syncMirroredPatterns();
        }
        if (t % 20L == 0L) {
            be.updateOnlineState();
        }
    }

    private void updateOnlineState() {
        if (level == null || level.isClientSide) return;
        boolean online = isNetworkOnline() && masterValid;
        if (online != wasOnline) {
            wasOnline = online;
            BlockState st = getBlockState();
            if (st.hasProperty(LookingGlassPatternProviderBlock.ONLINE)
                    && st.getValue(LookingGlassPatternProviderBlock.ONLINE) != online) {
                level.setBlock(worldPosition, st.setValue(LookingGlassPatternProviderBlock.ONLINE, online), 3);
            }
            setChanged();
        }
    }

    private enum MasterLookupStatus {
        VALID,
        PAUSED,
        DESTROYED
    }

    private record MasterLookup(MasterLookupStatus status, @Nullable PatternContainer container) {}

    private MasterLookup lookupMaster() {
        if (!(level instanceof ServerLevel sl) || masterPos == null || !isNetworkOnline()) {
            return new MasterLookup(MasterLookupStatus.PAUSED, null);
        }
        IGrid myGrid = mainNode.getGrid();
        if (myGrid == null) {
            return new MasterLookup(MasterLookupStatus.PAUSED, null);
        }
        ServerLevel targetLevel = sl.getServer().getLevel(masterPos.dimension());
        BlockPos tPos = masterPos.pos();
        // Strict loaded-chunk check (never force-load chunks — pause syncing when master chunk is unloaded)
        if (targetLevel == null
                || !targetLevel.isInWorldBounds(tPos)
                || !targetLevel.isLoaded(tPos)
                || !targetLevel.shouldTickBlocksAt(tPos)) {
            return new MasterLookup(MasterLookupStatus.PAUSED, null);
        }
        BlockEntity be = targetLevel.getBlockEntity(tPos);
        if (be == null || be.isRemoved() || be instanceof LookingGlassPatternProviderBlockEntity) {
            // Master chunk is loaded & ticking, yet master block is gone -> auto-unbind (EAE Plus behavior)
            return new MasterLookup(MasterLookupStatus.DESTROYED, null);
        }
        if (masterPartSide >= 0 && be instanceof IPartHost partHost) {
            Direction side = Direction.from3DDataValue(masterPartSide);
            IPart part = partHost.getPart(side);
            if (!(part instanceof PatternContainer pc)) {
                return new MasterLookup(MasterLookupStatus.DESTROYED, null);
            }
            return pc.getGrid() == myGrid
                    ? new MasterLookup(MasterLookupStatus.VALID, pc)
                    : new MasterLookup(MasterLookupStatus.PAUSED, null);
        }
        if (be instanceof PatternContainer pc) {
            return pc.getGrid() == myGrid
                    ? new MasterLookup(MasterLookupStatus.VALID, pc)
                    : new MasterLookup(MasterLookupStatus.PAUSED, null);
        }
        return new MasterLookup(MasterLookupStatus.DESTROYED, null);
    }

    private void syncMirroredPatterns() {
        if (level == null || level.isClientSide) return;
        MasterLookup lookup = lookupMaster();
        if (lookup.status() == MasterLookupStatus.DESTROYED) {
            unbindMaster();
            return;
        }
        PatternContainer master = lookup.container();
        if (master == null) {
            if (masterValid || !cachedPatterns.isEmpty()) {
                masterValid = false;
                cachedPatterns = List.of();
                lastFingerprint = 0;
                ICraftingProvider.requestUpdate(mainNode);
                updateOnlineState();
            }
            return;
        }

        boolean priorityChanged = false;
        if (followMasterSettings) {
            priorityChanged = syncSettingsFromMaster(master);
        }

        List<IPatternDetails> fetched = extractPatternsFromMaster(master);
        int fp = computeFingerprint(fetched);
        boolean changed = !masterValid || fp != lastFingerprint || priorityChanged;
        masterValid = true;
        if (changed) {
            cachedPatterns = List.copyOf(fetched);
            lastFingerprint = fp;
            ICraftingProvider.requestUpdate(mainNode);
            updateOnlineState();
        }
    }

    private boolean syncSettingsFromMaster(PatternContainer master) {
        boolean nextBlocking = this.blockingMode;
        LockMode nextLock = this.lockMode;
        int nextPriority = this.priority;

        if (master instanceof SakuraMemorialPatternProviderBlockEntity sm) {
            nextBlocking = sm.isBlockingMode();
            nextLock = sm.getLockMode();
            nextPriority = sm.getPriority();
        } else if (master instanceof PatternProviderLogicHost lh) {
            var logic = lh.getLogic();
            nextBlocking = logic.isBlocking();
            nextPriority = logic.getPriority();
            LockCraftingMode aeLock = logic.getConfigManager().getSetting(Settings.LOCK_CRAFTING_MODE);
            nextLock = switch (aeLock) {
                case LOCK_UNTIL_RESULT -> LockMode.UNTIL_RETURNED;
                case LOCK_WHILE_LOW, LOCK_UNTIL_PULSE -> LockMode.UNTIL_REDSTONE_HIGH;
                case LOCK_WHILE_HIGH -> LockMode.UNTIL_REDSTONE_LOW;
                default -> LockMode.NONE;
            };
        }

        boolean prioChanged = nextPriority != this.priority;
        if (nextBlocking != this.blockingMode || nextLock != this.lockMode || prioChanged) {
            this.blockingMode = nextBlocking;
            this.lockMode = nextLock;
            if (this.lockMode != LockMode.UNTIL_RETURNED) {
                this.expectedOutputs.clear();
            }
            this.priority = nextPriority;
            setChanged();
        }
        return prioChanged;
    }

    private List<IPatternDetails> extractPatternsFromMaster(PatternContainer master) {
        if (master instanceof ICraftingProvider cp) {
            List<IPatternDetails> list = cp.getAvailablePatterns();
            return list != null ? new ArrayList<>(list) : List.of();
        }
        if (master instanceof PatternProviderLogicHost lh) {
            List<IPatternDetails> list = lh.getLogic().getAvailablePatterns();
            return list != null ? new ArrayList<>(list) : List.of();
        }
        InternalInventory inv = master.getTerminalPatternInventory();
        if (inv == null || level == null) {
            return List.of();
        }
        List<IPatternDetails> decoded = new ArrayList<>();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack st = inv.getStackInSlot(i);
            if (!st.isEmpty()) {
                IPatternDetails details = PatternDetailsHelper.decodePattern(st, level);
                if (details != null) {
                    decoded.add(details);
                }
            }
        }
        return decoded;
    }

    private static int computeFingerprint(List<IPatternDetails> list) {
        int h = list.size();
        for (IPatternDetails p : list) {
            h = 31 * h + (p != null ? p.hashCode() : 0);
        }
        return h == 0 ? 1 : h;
    }

    // ==================== Lifecycle ====================

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
            syncMirroredPatterns();
            updateOnlineState();
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        mainNode.destroy();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        mainNode.destroy();
    }

    public void dropContents() {
        if (level == null || level.isClientSide) return;
        List<ItemStack> drops = new ArrayList<>();
        returnInv.addDrops(drops, level, worldPosition);
        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), drop);
            }
        }
        returnInv.clear();
    }

    // ==================== Grid & CraftingProvider ====================

    @Nullable
    @Override
    public IGridNode getGridNode(Direction dir) {
        return mainNode.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.SMART;
    }

    @Override
    public List<IPatternDetails> getAvailablePatterns() {
        return masterValid ? cachedPatterns : List.of();
    }

    @Override
    public int getPatternPriority() {
        return priority;
    }

    @Override
    public boolean isBusy() {
        return !masterValid || isLocked();
    }

    @Override
    public boolean pushPattern(IPatternDetails patternDetails, KeyCounter[] inputHolder) {
        if (level == null || level.isClientSide || !isNetworkOnline() || !masterValid || isLocked()) {
            return false;
        }
        if (patternDetails == null || inputHolder == null) {
            return false;
        }
        LinkedHashMap<AEKey, Long> aggregated = new LinkedHashMap<>();
        for (KeyCounter kc : inputHolder) {
            if (kc == null) continue;
            for (var e : kc) {
                if (e.getKey() != null && e.getLongValue() > 0L) {
                    aggregated.merge(e.getKey(), e.getLongValue(), (a, b) -> {
                        long r = a + b;
                        return r < 0L ? Long.MAX_VALUE : r;
                    });
                }
            }
        }
        if (aggregated.isEmpty()) {
            return false;
        }
        Direction pushDir = getBlockState().hasProperty(LookingGlassPatternProviderBlock.PUSH_DIRECTION)
                ? getBlockState().getValue(LookingGlassPatternProviderBlock.PUSH_DIRECTION).toDirection()
                : null;
        List<Direction> dirs = pushDir != null ? List.of(pushDir) : List.of(Direction.values());
        for (Direction dir : dirs) {
            BlockPos targetPos = worldPosition.relative(dir);
            Direction accessSide = dir.getOpposite();
            if (!level.isLoaded(targetPos)) continue;
            BlockEntity targetBe = level.getBlockEntity(targetPos);
            if (targetBe == null) continue;
            if (blockingMode && SakuraMemorialPatternProviderBlockEntity.hasAnyExistingInputAt(level, targetPos, accessSide, targetBe)) {
                continue;
            }
            if (SakuraMemorialPatternProviderBlockEntity.tryPushBatchAtomicAt(level, actionSource, targetPos, accessSide, targetBe, aggregated)) {
                if (lockMode == LockMode.UNTIL_RETURNED) {
                    expectedOutputs.clear();
                    for (GenericStack out : patternDetails.getOutputs()) {
                        if (out != null && out.what() != null && out.amount() > 0L) {
                            expectedOutputs.merge(out.what(), out.amount(), Long::sum);
                        }
                    }
                    setChanged();
                }
                return true;
            }
        }
        return false;
    }

    // ==================== Return Path ====================

    private void onOutputReturned(AEKey key, long amount) {
        if (expectedOutputs.isEmpty() || key == null || amount <= 0L) return;
        Long need = expectedOutputs.get(key);
        if (need != null) {
            if (amount >= need) expectedOutputs.remove(key);
            else expectedOutputs.put(key, need - amount);
            setChanged();
        }
    }

    private long insertIntoCpusThenMe(AEKey key, long amount, Actionable mode) {
        if (key == null || amount <= 0L) return 0L;
        IGrid grid = mainNode.getGrid();
        long accepted = 0L;
        if (grid != null && grid.getCraftingService() instanceof CraftingService cs) {
            accepted += cs.insertIntoCpus(key, amount, mode);
        }
        long rem = amount - accepted;
        if (rem > 0L && grid != null && grid.getStorageService() != null) {
            MEStorage storage = grid.getStorageService().getInventory();
            if (storage != null) accepted += storage.insert(key, rem, mode, actionSource);
        }
        if (mode == Actionable.MODULATE && accepted > 0L) {
            onOutputReturned(key, accepted);
        }
        return accepted;
    }

    public long insertReturned(AEKey key, long amount, Actionable mode) {
        long accepted = insertIntoCpusThenMe(key, amount, mode);
        long rem = amount - accepted;
        if (rem > 0L) {
            long buffered = returnInv.insert(key, rem, mode, actionSource);
            if (mode == Actionable.MODULATE && buffered > 0L) {
                onOutputReturned(key, buffered);
                setChanged();
            }
            accepted += buffered;
        }
        return accepted;
    }

    private void flushReturnInventory() {
        boolean changed = false;
        for (int i = 0; i < returnInv.size(); i++) {
            GenericStack gs = returnInv.getStack(i);
            if (gs == null || gs.what() == null || gs.amount() <= 0L) continue;
            long ins = insertIntoCpusThenMe(gs.what(), gs.amount(), Actionable.MODULATE);
            if (ins >= gs.amount()) {
                returnInv.setStack(i, null);
                changed = true;
            } else if (ins > 0L) {
                returnInv.setStack(i, new GenericStack(gs.what(), gs.amount() - ins));
                changed = true;
            }
        }
        if (changed) setChanged();
    }

    // ==================== Menu & NBT ====================

    @Override
    public Component getDisplayName() {
        return ModBlocks.LOOKING_GLASS_PATTERN_PROVIDER.get().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new LookingGlassPatternProviderMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        if (masterPos != null) {
            tag.putString("MasterDim", masterPos.dimension().location().toString());
            tag.putLong("MasterPos", masterPos.pos().asLong());
            tag.putInt("MasterSide", masterPartSide);
            tag.putString("MasterName", masterCachedName);
        }
        tag.putBoolean("FollowMaster", followMasterSettings);
        tag.putBoolean("BlockingMode", blockingMode);
        tag.putInt("LockMode", lockMode.ordinal());
        tag.putInt("Priority", priority);
        ListTag expList = new ListTag();
        for (var entry : expectedOutputs.entrySet()) {
            Tag encoded = GenericStack.writeTag(registries, new GenericStack(entry.getKey(), entry.getValue()));
            if (encoded != null) {
                CompoundTag ct = new CompoundTag();
                ct.put("Stack", encoded);
                expList.add(ct);
            }
        }
        tag.put("ExpectedOutputs", expList);
        returnInv.writeToChildTag(tag, "ReturnInv", registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        if (tag.contains("MasterPos")) {
            ResourceLocation dim = ResourceLocation.tryParse(tag.getString("MasterDim"));
            if (dim != null) {
                masterPos = GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dim), BlockPos.of(tag.getLong("MasterPos")));
                masterPartSide = tag.getInt("MasterSide");
                masterCachedName = tag.getString("MasterName");
            }
        } else {
            masterPos = null;
            masterPartSide = -1;
            masterCachedName = "";
        }
        followMasterSettings = !tag.contains("FollowMaster") || tag.getBoolean("FollowMaster");
        blockingMode = tag.getBoolean("BlockingMode");
        lockMode = LockMode.byOrdinal(tag.getInt("LockMode"));
        priority = tag.getInt("Priority");
        expectedOutputs.clear();
        ListTag expList = tag.getList("ExpectedOutputs", Tag.TAG_COMPOUND);
        for (int i = 0; i < expList.size(); i++) {
            GenericStack gs = GenericStack.readTag(registries, expList.getCompound(i).getCompound("Stack"));
            if (gs != null && gs.what() != null && gs.amount() > 0L) {
                expectedOutputs.merge(gs.what(), gs.amount(), Long::sum);
            }
        }
        returnInv.clear();
        if (tag.contains("ReturnInv")) {
            returnInv.readFromChildTag(tag, "ReturnInv", registries);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (masterPos != null) {
            tag.putString("MasterDim", masterPos.dimension().location().toString());
            tag.putLong("MasterPos", masterPos.pos().asLong());
            tag.putInt("MasterSide", masterPartSide);
            tag.putString("MasterName", masterCachedName);
        }
        tag.putBoolean("FollowMaster", followMasterSettings);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private final class ReturnMeStorage implements MEStorage {
        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            return insertReturned(what, amount, mode);
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            return 0L;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
        }

        @Override
        public Component getDescription() {
            return LookingGlassPatternProviderBlockEntity.this.getDisplayName();
        }
    }

    private final class ReturnItemHandler implements IItemHandler {
        @Override
        public int getSlots() { return RETURN_SLOTS; }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot < 0 || slot >= returnInv.size()) return ItemStack.EMPTY;
            GenericStack gs = returnInv.getStack(slot);
            return (gs != null && gs.what() instanceof AEItemKey ik && gs.amount() > 0L)
                    ? ik.toStack((int) Math.min(Integer.MAX_VALUE, gs.amount())) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) return ItemStack.EMPTY;
            AEItemKey key = AEItemKey.of(stack);
            if (key == null) return stack;
            long ins = insertReturned(key, stack.getCount(), simulate ? Actionable.SIMULATE : Actionable.MODULATE);
            int rem = stack.getCount() - (int) Math.min(stack.getCount(), ins);
            return rem <= 0 ? ItemStack.EMPTY : stack.copyWithCount(rem);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }

        @Override
        public int getSlotLimit(int slot) { return Integer.MAX_VALUE; }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) { return !stack.isEmpty(); }
    }

    private final class ReturnFluidHandler implements IFluidHandler {
        @Override
        public int getTanks() { return 1; }

        @Override
        public FluidStack getFluidInTank(int tank) { return FluidStack.EMPTY; }

        @Override
        public int getTankCapacity(int tank) { return Integer.MAX_VALUE; }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) { return !stack.isEmpty(); }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) return 0;
            AEFluidKey key = AEFluidKey.of(resource);
            if (key == null) return 0;
            long ins = insertReturned(key, resource.getAmount(),
                    action.simulate() ? Actionable.SIMULATE : Actionable.MODULATE);
            return (int) Math.min(Integer.MAX_VALUE, ins);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
    }
}
