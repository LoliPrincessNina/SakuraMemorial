package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.inventories.InternalInventory;
import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import appeng.util.inv.filter.IAEItemFilter;
import com.sakurarina.sakuramemorial.block.SakuraWonderlandUnitBlock;
import com.sakurarina.sakuramemorial.menu.MultiblockLinkMenu;
import com.sakurarina.sakuramemorial.menu.SakuraWonderlandPatternUnitMenu;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockAnchorUnitHost;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockLinkUnitHost;
import com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandPatternHelper;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Set;

/**
 * Unified BlockEntity for all <b>Sakura Wonderland</b> functional units:
 * <ul>
 *   <li>{@link SakuraWonderlandUnitKind#PATTERN}: 54-slot molecular pattern bank ({@link AppEngInternalInventory})
 *       with deduplication filtering and illegal-pattern slot flagging.</li>
 *   <li>{@link SakuraWonderlandUnitKind#BLANK}, {@link SakuraWonderlandUnitKind#UPLOAD}, and all 18 Speed / Parallel / Thread units:
 *       lightweight linked units that mirror online glow state and open the linked Core GUI on right-click.</li>
 * </ul>
 */
public class SakuraWonderlandUnitBlockEntity extends BlockEntity
        implements MenuProvider, InternalInventoryHost, IMultiblockLinkUnitHost, IMultiblockAnchorUnitHost {

    public static final int PATTERN_SLOTS = 54;

    private final SakuraWonderlandUnitKind unitKind;
    @Nullable
    private BlockPos corePos;

    @Nullable
    private final AppEngInternalInventory patternInventory;
    @Nullable
    private final ItemStackHandler patternItemHandler;
    private final boolean[] illegalSlots = new boolean[PATTERN_SLOTS];
    private final AppEngInternalInventory singularityInventory;
    private final MultiblockQuantumLinkManager quantumLinkManager;
    private final MultiblockChunkLoadingService.AnchorTracker anchorTracker;

    public SakuraWonderlandUnitBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            SakuraWonderlandUnitKind unitKind
    ) {
        super(type, pos, state);
        this.unitKind = unitKind;

        if (unitKind == SakuraWonderlandUnitKind.PATTERN) {
            this.patternInventory = new AppEngInternalInventory(this, PATTERN_SLOTS, 1, new IAEItemFilter() {
                @Override
                public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                    return canAcceptPatternInSlot(stack, slot);
                }

                @Override
                public boolean allowExtract(InternalInventory inv, int slot, int amount) {
                    return true;
                }
            });
            this.patternItemHandler = new PatternInventoryItemHandler(this.patternInventory);
        } else {
            this.patternInventory = null;
            this.patternItemHandler = null;
        }

        this.singularityInventory = new AppEngInternalInventory(this, 1, 1, new IAEItemFilter() {
            @Override
            public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                return unitKind == SakuraWonderlandUnitKind.LINK
                        && QuantumBridgeBlockEntity.isValidEntangledSingularity(stack);
            }

            @Override
            public boolean allowExtract(InternalInventory inv, int slot, int amount) {
                return true;
            }
        });
        this.quantumLinkManager = new MultiblockQuantumLinkManager(this, this.singularityInventory);
        this.anchorTracker = new MultiblockChunkLoadingService.AnchorTracker(this);
    }

    public SakuraWonderlandUnitKind getUnitKind() {
        return unitKind;
    }

    @Nullable
    public AppEngInternalInventory getPatternInventory() {
        return patternInventory;
    }

    @Nullable
    public ItemStackHandler getPatternItemHandler() {
        return patternItemHandler;
    }

    public int getOccupiedPatternCount() {
        if (patternInventory == null) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < patternInventory.size(); i++) {
            if (!patternInventory.getStackInSlot(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public boolean isSlotIllegal(int slot) {
        return slot >= 0 && slot < PATTERN_SLOTS && illegalSlots[slot];
    }

    public void setSlotIllegal(int slot, boolean illegal) {
        if (slot >= 0 && slot < PATTERN_SLOTS) {
            illegalSlots[slot] = illegal;
        }
    }

    public void clearAllIllegalFlags() {
        Arrays.fill(illegalSlots, false);
    }

    /**
     * Ejects all patterns currently marked illegal in this Pattern Unit back to {@code player}
     * (dropping overflow safely at the player's feet) and notifies the linked Wonderland Core.
     */
    public int ejectIllegalPatterns(Player player) {
        if (patternInventory == null) {
            return 0;
        }
        int ejected = 0;
        for (int i = 0; i < PATTERN_SLOTS; i++) {
            if (!illegalSlots[i]) {
                continue;
            }
            illegalSlots[i] = false;
            ItemStack stack = patternInventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                ItemStack copy = stack.copy();
                patternInventory.setItemDirect(i, ItemStack.EMPTY);
                if (!player.getInventory().add(copy)) {
                    player.drop(copy, false);
                }
                ejected++;
            }
        }
        if (ejected > 0) {
            setChanged();
            SakuraWonderlandCoreBlockEntity core = getLinkedCore();
            if (core != null && core.isFormed()) {
                core.onPatternUnitsChanged();
            }
        }
        return ejected;
    }

    public enum InsertCheckStatus {
        ALLOWED,
        INVALID_PATTERN,
        DUPLICATE
    }

    /**
     * Checks whether {@code stack} may be inserted into {@code slot}, returning a specific status
     * for player feedback in manual GUI interactions.
     */
    public InsertCheckStatus checkPatternInsert(ItemStack stack, int slot) {
        if (stack.isEmpty()) {
            return InsertCheckStatus.INVALID_PATTERN;
        }
        if (level == null) {
            return SakuraWonderlandPatternHelper.isValidMolecularPattern(stack, null)
                    ? InsertCheckStatus.ALLOWED
                    : InsertCheckStatus.INVALID_PATTERN;
        }
        SakuraWonderlandPatternHelper.ValidatedPattern validated =
                SakuraWonderlandPatternHelper.decodeAndValidate(stack, level);
        if (validated == null) {
            return InsertCheckStatus.INVALID_PATTERN;
        }
        SakuraWonderlandCoreBlockEntity core = getLinkedCore();
        if (core != null && core.isFormed()) {
            if (core.hasDuplicateSignature(validated.signature(), worldPosition, slot)) {
                return InsertCheckStatus.DUPLICATE;
            }
        } else if (hasLocalDuplicateSignature(validated.signature(), slot)) {
            return InsertCheckStatus.DUPLICATE;
        }
        return InsertCheckStatus.ALLOWED;
    }

    public boolean canAcceptPatternInSlot(ItemStack stack, int slot) {
        return checkPatternInsert(stack, slot) == InsertCheckStatus.ALLOWED;
    }

    private boolean hasLocalDuplicateSignature(SakuraWonderlandPatternHelper.PatternSignature target, int ignoreSlot) {
        if (patternInventory == null || level == null) {
            return false;
        }
        for (int i = 0; i < patternInventory.size(); i++) {
            if (i == ignoreSlot) {
                continue;
            }
            ItemStack existing = patternInventory.getStackInSlot(i);
            if (existing.isEmpty()) {
                continue;
            }
            SakuraWonderlandPatternHelper.ValidatedPattern vp =
                    SakuraWonderlandPatternHelper.decodeAndValidate(existing, level);
            if (vp != null && target.equals(vp.signature())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Inserts a validated pattern directly into the first empty slot of this Pattern Unit.
     * Returns the target slot index or {@code -1} if full.
     */
    public int findFirstEmptyPatternSlot() {
        if (patternInventory == null) {
            return -1;
        }
        for (int i = 0; i < patternInventory.size(); i++) {
            if (patternInventory.getStackInSlot(i).isEmpty()) {
                return i;
            }
        }
        return -1;
    }

    public boolean setPatternDirect(int slot, ItemStack stack) {
        if (patternInventory == null || slot < 0 || slot >= patternInventory.size()) {
            return false;
        }
        patternInventory.setItemDirect(slot, stack);
        return true;
    }

    // ==================== Core Linking ====================

    @Nullable
    public BlockPos getCorePos() {
        return corePos;
    }

    public void setCorePos(@Nullable BlockPos pos) {
        BlockPos next = pos == null ? null : pos.immutable();
        if (!java.util.Objects.equals(this.corePos, next)) {
            this.corePos = next;
            setChanged();
        }
    }

    @Nullable
    public SakuraWonderlandCoreBlockEntity getLinkedCore() {
        if (level == null || corePos == null || !level.isLoaded(corePos)) {
            return null;
        }
        return level.getBlockEntity(corePos) instanceof SakuraWonderlandCoreBlockEntity core ? core : null;
    }

    public void setOnlineState(boolean online) {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState cur = getBlockState();
        if (cur.hasProperty(SakuraWonderlandUnitBlock.ONLINE)
                && cur.getValue(SakuraWonderlandUnitBlock.ONLINE) != online) {
            level.setBlock(worldPosition, cur.setValue(SakuraWonderlandUnitBlock.ONLINE, online), Block.UPDATE_CLIENTS);
        }
    }

    public boolean tryOpenLinkedCoreGui(Player player) {
        SakuraWonderlandCoreBlockEntity core = getLinkedCore();
        if (core != null && core.isFormed()) {
            core.revalidateImmediately();
            player.openMenu(core, core.getBlockPos());
            return true;
        }
        return false;
    }

    public void notifyCoreOnRemoval() {
        SakuraWonderlandCoreBlockEntity core = getLinkedCore();
        if (core != null) {
            core.requestValidation();
        }
    }

    /**
     * Scans nearby Sakura Wonderland Core positions within the 31×29×31 footprint when a unit is placed
     * so swapping Blank Units for functional or Pattern Units immediately updates the multiblock.
     */
    public void notifyNearbyCores() {
        if (level == null || level.isClientSide) {
            return;
        }
        SakuraWonderlandCoreBlockEntity existing = getLinkedCore();
        if (existing != null) {
            existing.requestValidation();
            return;
        }
        // Core is at ty=4 while functional/pattern slots are at ty=2..5 (dy ∈ [-2, +2]) and |dx|,|dz| <= 11
        int minY = Math.max(level.getMinBuildHeight(), worldPosition.getY() - 3);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, worldPosition.getY() + 3);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = minY; y <= maxY; y++) {
            for (int dx = -12; dx <= 12; dx++) {
                for (int dz = -12; dz <= 12; dz++) {
                    cursor.set(worldPosition.getX() + dx, y, worldPosition.getZ() + dz);
                    if (level.isLoaded(cursor)
                            && level.getBlockEntity(cursor) instanceof SakuraWonderlandCoreBlockEntity core) {
                        core.requestValidation();
                    }
                }
            }
        }
    }

    // ==================== InternalInventoryHost ====================

    @Override
    public void saveChangedInventory(AppEngInternalInventory inv) {
        setChanged();
    }

    public void disconnectQuantumLink() {
        quantumLinkManager.disconnect(level);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (unitKind == SakuraWonderlandUnitKind.LINK) {
            quantumLinkManager.disconnect(level);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (unitKind == SakuraWonderlandUnitKind.LINK) {
            quantumLinkManager.disconnect(level);
        }
    }

    @Override
    public Theme getLinkTheme() {
        return Theme.SAKURA_WONDERLAND;
    }

    @Override
    public AppEngInternalInventory getSingularityInventory() {
        return singularityInventory;
    }

    @Override
    public MultiblockQuantumLinkManager getQuantumLinkManager() {
        return quantumLinkManager;
    }

    @Override
    public boolean isLinkUnitFormed() {
        SakuraWonderlandCoreBlockEntity core = getLinkedCore();
        return core != null && core.isFormed();
    }

    @Override
    public boolean isLinkUnitGridOnline() {
        SakuraWonderlandCoreBlockEntity core = getLinkedCore();
        return core != null && core.isFormed() && core.isGridOnline();
    }

    @Override
    public void restoreForcedChunk(ChunkPos chunkPos) {
        anchorTracker.restoreChunk(chunkPos);
    }

    @Override
    public void syncAnchorChunks(ServerLevel serverLevel, boolean formed, boolean gridOnline, Set<ChunkPos> coveredChunks) {
        anchorTracker.tick(serverLevel, formed, gridOnline, coveredChunks);
    }

    @Override
    public void releaseAllForcedChunks() {
        if (level instanceof ServerLevel serverLevel) {
            anchorTracker.releaseAll(serverLevel);
        }
    }

    @Override
    public int getForcedChunkCount() {
        return anchorTracker.getForcedChunkCount();
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        if (inv == this.singularityInventory && unitKind == SakuraWonderlandUnitKind.LINK) {
            setChanged();
            SakuraWonderlandCoreBlockEntity core = getLinkedCore();
            if (core != null && core.isFormed()) {
                core.syncQuantumLinkImmediately();
            } else {
                quantumLinkManager.disconnect(level);
            }
            return;
        }
        if (slot >= 0 && slot < PATTERN_SLOTS) {
            illegalSlots[slot] = false;
        }
        setChanged();
        SakuraWonderlandCoreBlockEntity core = getLinkedCore();
        if (core != null && core.isFormed()) {
            core.onPatternUnitsChanged();
        }
    }

    @Override
    public boolean isClientSide() {
        return level == null || level.isClientSide();
    }

    // ==================== MenuProvider ====================

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        if (unitKind == SakuraWonderlandUnitKind.LINK) {
            return new MultiblockLinkMenu(containerId, playerInventory, this);
        }
        if (!unitKind.hasOwnInventoryGui()) {
            return null;
        }
        return new SakuraWonderlandPatternUnitMenu(containerId, playerInventory, this);
    }

    // ==================== NBT Persistence ====================

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (corePos != null) {
            tag.putLong("CorePos", corePos.asLong());
        }
        if (patternInventory != null) {
            patternInventory.writeToNBT(tag, "Patterns", registries);
        }
        if (unitKind == SakuraWonderlandUnitKind.LINK) {
            singularityInventory.writeToNBT(tag, "Singularity", registries);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.corePos = tag.contains("CorePos") ? BlockPos.of(tag.getLong("CorePos")) : null;
        if (patternInventory != null) {
            patternInventory.readFromNBT(tag, "Patterns", registries);
        }
        if (unitKind == SakuraWonderlandUnitKind.LINK) {
            singularityInventory.readFromNBT(tag, "Singularity", registries);
        }
    }

    // ==================== Internal Handler Wrapper ====================

    private final class PatternInventoryItemHandler extends ItemStackHandler {
        private final AppEngInternalInventory backing;

        PatternInventoryItemHandler(AppEngInternalInventory backing) {
            super(1);
            this.backing = backing;
        }

        @Override
        public int getSlots() {
            return backing.size();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return backing.getStackInSlot(slot);
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            backing.setItemDirect(slot, stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return backing.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return backing.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return backing.isItemValid(slot, stack);
        }
    }
}
