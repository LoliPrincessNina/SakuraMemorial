package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.crafting.IPatternDetails;
import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.inventories.InternalInventory;
import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import appeng.util.inv.filter.IAEItemFilter;
import com.sakurarina.sakuramemorial.block.PermafrostPantheonUnitBlock;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.menu.MultiblockLinkMenu;
import com.sakurarina.sakuramemorial.menu.PermafrostPantheonUnitMenu;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockAnchorUnitHost;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockLinkUnitHost;
import com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import java.util.Set;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Unified BlockEntity for all Permafrost Pantheon functional units:
 * <ul>
 * <li>{@link PermafrostPantheonUnitKind#ITEM_INPUT} /
 * {@link PermafrostPantheonUnitKind#ITEM_OUTPUT}: 27-slot item I/O</li>
 * <li>{@link PermafrostPantheonUnitKind#FLUID_INPUT} /
 * {@link PermafrostPantheonUnitKind#FLUID_OUTPUT}: 1,024,000 mB fluid I/O</li>
 * <li>{@link PermafrostPantheonUnitKind#PATTERN}: 54-slot processing pattern
 * bank (AppEngInternalInventory for Pattern Access Terminal)</li>
 * <li>{@link PermafrostPantheonUnitKind#MODULE}: 54-slot module &amp; villager
 * workstation bank</li>
 * <li>{@link PermafrostPantheonUnitKind#BLANK} &amp; 21 Speed/Parallel/Thread
 * tier units (Sakura ~ Genesis)</li>
 * </ul>
 */
public class PermafrostPantheonUnitBlockEntity extends BlockEntity
        implements MenuProvider, InternalInventoryHost, IMultiblockLinkUnitHost, IMultiblockAnchorUnitHost {

    public static final int IO_ITEM_SLOTS = 27;
    public static final int PATTERN_SLOTS = 54;
    public static final int MODULE_SLOTS = 54;
    public static final int CATALYST_SLOTS = 54;
    public static final int FLUID_TANK_CAPACITY_MB = 1_024_000;

    private final PermafrostPantheonUnitKind unitKind;
    @Nullable
    private BlockPos controllerPos;

    private final byte[] patternSlotStatuses = new byte[PATTERN_SLOTS];

    @Nullable
    private final ItemStackHandler itemHandler;
    @Nullable
    private final AppEngInternalInventory patternInventory;
    @Nullable
    private final IItemHandler externalItemHandler;
    @Nullable
    private final FluidTank fluidTank;
    @Nullable
    private final IFluidHandler externalFluidHandler;
    private final AppEngInternalInventory singularityInventory;
    private final MultiblockQuantumLinkManager quantumLinkManager;
    private final MultiblockChunkLoadingService.AnchorTracker anchorTracker;

    public PermafrostPantheonUnitBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            PermafrostPantheonUnitKind unitKind) {
        super(type, pos, state);
        this.unitKind = unitKind;

        if (unitKind == PermafrostPantheonUnitKind.PATTERN) {
            this.patternInventory = new AppEngInternalInventory(this, PATTERN_SLOTS, 1, new IAEItemFilter() {
                @Override
                public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                    return isValidProcessingPattern(stack, level);
                }

                @Override
                public boolean allowExtract(InternalInventory inv, int slot, int amount) {
                    return true;
                }
            });
            this.itemHandler = new PatternInventoryItemHandler(this.patternInventory);
            this.externalItemHandler = null;
        } else if (unitKind == PermafrostPantheonUnitKind.MODULE) {
            this.patternInventory = null;
            this.itemHandler = new ItemStackHandler(MODULE_SLOTS) {
                @Override
                public int getSlotLimit(int slot) {
                    return 1;
                }

                @Override
                public boolean isItemValid(int slot, ItemStack stack) {
                    return isValidModuleItem(stack);
                }

                @Override
                protected void onContentsChanged(int slot) {
                    setChanged();
                    notifyControllerModulesChanged();
                }
            };
            this.externalItemHandler = null;
        } else if (unitKind == PermafrostPantheonUnitKind.CATALYST) {
            this.patternInventory = null;
            this.itemHandler = new ItemStackHandler(CATALYST_SLOTS) {
                @Override
                public int getSlotLimit(int slot) {
                    return 1;
                }

                @Override
                public boolean isItemValid(int slot, ItemStack stack) {
                    return isValidCatalystItem(stack);
                }

                @Override
                protected void onContentsChanged(int slot) {
                    setChanged();
                    notifyControllerCatalystsChanged();
                }
            };
            this.externalItemHandler = null;
        } else if (unitKind == PermafrostPantheonUnitKind.ITEM_INPUT) {
            this.patternInventory = null;
            this.itemHandler = new ItemStackHandler(IO_ITEM_SLOTS) {
                @Override
                protected void onContentsChanged(int slot) {
                    setChanged();
                }
            };
            this.externalItemHandler = new InsertOnlyItemHandler(this.itemHandler);
        } else if (unitKind == PermafrostPantheonUnitKind.ITEM_OUTPUT) {
            this.patternInventory = null;
            this.itemHandler = new ItemStackHandler(IO_ITEM_SLOTS) {
                @Override
                protected void onContentsChanged(int slot) {
                    setChanged();
                }
            };
            this.externalItemHandler = new ExtractOnlyItemHandler(this.itemHandler);
        } else {
            this.patternInventory = null;
            this.itemHandler = null;
            this.externalItemHandler = null;
        }

        if (unitKind == PermafrostPantheonUnitKind.FLUID_INPUT) {
            this.fluidTank = new FluidTank(FLUID_TANK_CAPACITY_MB) {
                @Override
                protected void onContentsChanged() {
                    setChanged();
                    syncToClient();
                }
            };
            this.externalFluidHandler = new FluidIoWrapper(this.fluidTank, true, true);
        } else if (unitKind == PermafrostPantheonUnitKind.FLUID_OUTPUT) {
            this.fluidTank = new FluidTank(FLUID_TANK_CAPACITY_MB) {
                @Override
                protected void onContentsChanged() {
                    setChanged();
                    syncToClient();
                }
            };
            this.externalFluidHandler = new FluidIoWrapper(this.fluidTank, false, true);
        } else {
            this.fluidTank = null;
            this.externalFluidHandler = null;
        }

        this.singularityInventory = new AppEngInternalInventory(this, 1, 1, new IAEItemFilter() {
            @Override
            public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                return unitKind == PermafrostPantheonUnitKind.LINK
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

    public static boolean isValidProcessingPattern(ItemStack stack, @Nullable Level level) {
        if (stack.isEmpty() || !PatternDetailsHelper.isEncodedPattern(stack)) {
            return false;
        }
        if (level != null) {
            IPatternDetails details = PatternDetailsHelper.decodePattern(stack, level);
            return com.sakurarina.sakuramemorial.compat.external.SpecialPatternCompatHelper
                    .isAcceptedSpecialProcessingPattern(details);
        }
        return true;
    }

    public static boolean isValidModuleItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        for (SakuraMachineType type : SakuraMachineType.values()) {
            if (type == SakuraMachineType.SAKURA_STARBREAKER || !type.hasFunctionSlot()) {
                continue;
            }
            if (type.isFunctionItemAllowed(stack)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Catalyst Units accept ANY non-module item (e.g., budding crystals, seeds,
     * saplings,
     * IE metal press molds, catalysts, or any other non-consumed recipe item).
     */
    public static boolean isValidCatalystItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return !com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.isBlank(stack)
                && !com.sakurarina.sakuramemorial.module.ModuleRecipeGroups.isFilled(stack);
    }

    public int getPatternSlotStatus(int slot) {
        if (slot < 0 || slot >= patternSlotStatuses.length) {
            return 0;
        }
        return patternSlotStatuses[slot] & 0x3;
    }

    public void setPatternSlotStatus(int slot, int statusId) {
        if (slot >= 0 && slot < patternSlotStatuses.length) {
            patternSlotStatuses[slot] = (byte) (statusId & 0x3);
        }
    }

    public void clearPatternSlotStatuses() {
        java.util.Arrays.fill(patternSlotStatuses, (byte) 0);
    }

    public PermafrostPantheonUnitKind getUnitKind() {
        return unitKind;
    }

    // ==================== Inventories & Capabilities ====================

    @Nullable
    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    @Nullable
    public AppEngInternalInventory getPatternInventory() {
        return patternInventory;
    }

    public int getOccupiedSlotCount() {
        if (unitKind == PermafrostPantheonUnitKind.PATTERN && patternInventory != null) {
            int count = 0;
            for (int i = 0; i < patternInventory.size(); i++) {
                if (!patternInventory.getStackInSlot(i).isEmpty()) {
                    count++;
                }
            }
            return count;
        }
        if ((unitKind == PermafrostPantheonUnitKind.MODULE || unitKind == PermafrostPantheonUnitKind.CATALYST)
                && itemHandler != null) {
            int count = 0;
            for (int i = 0; i < itemHandler.getSlots(); i++) {
                if (!itemHandler.getStackInSlot(i).isEmpty()) {
                    count++;
                }
            }
            return count;
        }
        return 0;
    }

    public int getSlotCapacity() {
        return switch (unitKind) {
            case PATTERN -> PATTERN_SLOTS;
            case MODULE -> MODULE_SLOTS;
            case CATALYST -> CATALYST_SLOTS;
            default -> 0;
        };
    }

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

    @Nullable
    public IItemHandler getExternalItemHandler(@Nullable Direction side) {
        return externalItemHandler;
    }

    @Nullable
    public FluidTank getFluidTank() {
        return fluidTank;
    }

    @Nullable
    public IFluidHandler getExternalFluidHandler(@Nullable Direction side) {
        return externalFluidHandler;
    }

    // ==================== Controller Linking ====================

    @Nullable
    public BlockPos getControllerPos() {
        return controllerPos;
    }

    public void setControllerPos(@Nullable BlockPos controllerPos) {
        BlockPos next = controllerPos == null ? null : controllerPos.immutable();
        if (!java.util.Objects.equals(this.controllerPos, next)) {
            this.controllerPos = next;
            setChanged();
        }
    }

    @Nullable
    public PermafrostPantheonControllerBlockEntity getLinkedController() {
        if (level == null || controllerPos == null || !level.isLoaded(controllerPos)) {
            return null;
        }
        if (level.getBlockEntity(controllerPos) instanceof PermafrostPantheonControllerBlockEntity ctrl
                && ctrl.isFormed()) {
            return ctrl;
        }
        return null;
    }

    public void setOnlineState(boolean online) {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        if (state.hasProperty(PermafrostPantheonUnitBlock.ONLINE)
                && state.getValue(PermafrostPantheonUnitBlock.ONLINE) != online) {
            level.setBlock(worldPosition, state.setValue(PermafrostPantheonUnitBlock.ONLINE, online),
                    Block.UPDATE_CLIENTS);
        }
    }

    public boolean tryOpenLinkedControllerGui(Player player) {
        PermafrostPantheonControllerBlockEntity ctrl = getLinkedController();
        if (ctrl != null) {
            ctrl.revalidateImmediately();
            player.openMenu(ctrl, ctrl.getBlockPos());
            return true;
        }
        return false;
    }

    public void notifyControllerOnRemoval() {
        if (level == null || level.isClientSide || controllerPos == null || !level.isLoaded(controllerPos)) {
            return;
        }
        if (level.getBlockEntity(controllerPos) instanceof PermafrostPantheonControllerBlockEntity ctrl) {
            ctrl.requestValidation();
        }
    }

    public void notifyNearbyControllers() {
        if (level == null || level.isClientSide) {
            return;
        }
        int baseChunkX = worldPosition.getX() >> 4;
        int baseChunkZ = worldPosition.getZ() >> 4;
        for (int cx = baseChunkX - 3; cx <= baseChunkX + 3; cx++) {
            for (int cz = baseChunkZ - 3; cz <= baseChunkZ + 3; cz++) {
                net.minecraft.world.level.chunk.LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof PermafrostPantheonControllerBlockEntity ctrl) {
                        BlockPos cp = be.getBlockPos();
                        if (Math.abs(cp.getX() - worldPosition.getX()) <= 26
                                && Math.abs(cp.getZ() - worldPosition.getZ()) <= 38
                                && Math.abs(cp.getY() - worldPosition.getY()) <= 16) {
                            ctrl.requestValidation();
                        }
                    }
                }
            }
        }
    }

    private void notifyControllerPatternsChanged() {
        PermafrostPantheonControllerBlockEntity ctrl = getLinkedController();
        if (ctrl != null) {
            ctrl.onPatternUnitsChanged();
        }
    }

    private void notifyControllerModulesChanged() {
        PermafrostPantheonControllerBlockEntity ctrl = getLinkedController();
        if (ctrl != null) {
            ctrl.onModuleUnitsChanged();
        }
    }

    private void notifyControllerCatalystsChanged() {
        PermafrostPantheonControllerBlockEntity ctrl = getLinkedController();
        if (ctrl != null) {
            ctrl.onCatalystUnitsChanged();
        }
    }

    // ==================== InternalInventoryHost (AE2 Pattern Inventory)
    // ====================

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
        if (unitKind == PermafrostPantheonUnitKind.LINK) {
            quantumLinkManager.disconnect(level);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (unitKind == PermafrostPantheonUnitKind.LINK) {
            quantumLinkManager.disconnect(level);
        }
    }

    @Override
    public Theme getLinkTheme() {
        return Theme.PERMAFROST_PANTHEON;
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
        return getLinkedController() != null;
    }

    @Override
    public boolean isLinkUnitGridOnline() {
        PermafrostPantheonControllerBlockEntity ctrl = getLinkedController();
        return ctrl != null && ctrl.isGridOnline();
    }

    @Override
    public void restoreForcedChunk(ChunkPos chunkPos) {
        anchorTracker.restoreChunk(chunkPos);
    }

    @Override
    public void syncAnchorChunks(ServerLevel serverLevel, boolean formed, boolean gridOnline,
            Set<ChunkPos> coveredChunks) {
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
        setChanged();
        if (inv == this.singularityInventory && unitKind == PermafrostPantheonUnitKind.LINK) {
            PermafrostPantheonControllerBlockEntity ctrl = getLinkedController();
            if (ctrl != null) {
                ctrl.syncQuantumLinkImmediately();
            } else {
                quantumLinkManager.disconnect(level);
            }
            return;
        }
        notifyControllerPatternsChanged();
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
        if (unitKind == PermafrostPantheonUnitKind.LINK) {
            return new MultiblockLinkMenu(containerId, playerInventory, this);
        }
        if (!unitKind.isOwnInventoryGui()) {
            return null;
        }
        return new PermafrostPantheonUnitMenu(containerId, playerInventory, this);
    }

    // ==================== NBT & Sync ====================

    private void syncToClient() {
        if (level != null && !level.isClientSide) {
            BlockState st = getBlockState();
            level.sendBlockUpdated(worldPosition, st, st, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (controllerPos != null) {
            tag.putLong("ControllerPos", controllerPos.asLong());
        }
        if (patternInventory != null) {
            patternInventory.writeToNBT(tag, "Patterns", registries);
        } else if (itemHandler != null) {
            tag.put("Items", itemHandler.serializeNBT(registries));
        }
        if (fluidTank != null) {
            tag.put("FluidTank", fluidTank.writeToNBT(registries, new CompoundTag()));
        }
        if (unitKind == PermafrostPantheonUnitKind.LINK) {
            singularityInventory.writeToNBT(tag, "Singularity", registries);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.controllerPos = tag.contains("ControllerPos") ? BlockPos.of(tag.getLong("ControllerPos")) : null;
        if (patternInventory != null) {
            patternInventory.readFromNBT(tag, "Patterns", registries);
        } else if (itemHandler != null && tag.contains("Items")) {
            itemHandler.deserializeNBT(registries, tag.getCompound("Items"));
        }
        if (fluidTank != null && tag.contains("FluidTank")) {
            fluidTank.readFromNBT(registries, tag.getCompound("FluidTank"));
        }
        if (unitKind == PermafrostPantheonUnitKind.LINK) {
            singularityInventory.readFromNBT(tag, "Singularity", registries);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        if (fluidTank != null) {
            tag.put("FluidTank", fluidTank.writeToNBT(registries, new CompoundTag()));
        }
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // ==================== Internal Helper Wrappers ====================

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

    private record InsertOnlyItemHandler(ItemStackHandler delegate) implements IItemHandler {
        @Override
        public int getSlots() {
            return delegate.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return delegate.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return delegate.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return delegate.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return delegate.isItemValid(slot, stack);
        }
    }

    private record ExtractOnlyItemHandler(ItemStackHandler delegate) implements IItemHandler {
        @Override
        public int getSlots() {
            return delegate.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return delegate.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return delegate.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return delegate.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }

    private record FluidIoWrapper(FluidTank tank, boolean allowFill, boolean allowDrain) implements IFluidHandler {
        @Override
        public int getTanks() {
            return tank.getTanks();
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluidInTank(t);
        }

        @Override
        public int getTankCapacity(int t) {
            return tank.getTankCapacity(t);
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return allowFill && tank.isFluidValid(t, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return allowFill ? tank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return allowDrain ? tank.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return allowDrain ? tank.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }
}
