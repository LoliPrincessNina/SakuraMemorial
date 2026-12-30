package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.inventories.InternalInventory;
import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import appeng.util.inv.filter.IAEItemFilter;
import com.sakurarina.sakuramemorial.block.AstralSpireUnitBlock;
import com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.menu.MultiblockLinkMenu;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockAnchorUnitHost;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockLinkUnitHost;
import com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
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

import java.util.Set;

/**
 * BlockEntity for non-energy Astral Convergence Spire functional wall units:
 * <ul>
 * <li>{@link AstralSpireUnitKind#BLANK}: Wall filler + wireless online
 * sync</li>
 * <li>{@link AstralSpireUnitKind#COOLANT}: 256,000 mB coolant tank enforcing
 * distinct T1/T2/T3 tiers per tower</li>
 * <li>{@link AstralSpireUnitKind#SOLID_FUEL}: 16-slot solid fuel buffer
 * accepting exclusive &amp; inherited fuels</li>
 * <li>{@link AstralSpireUnitKind#FLUID_FUEL}: 256,000 mB fluid fuel buffer</li>
 * <li>{@link AstralSpireUnitKind#CHEMICAL_FUEL}: 256,000 mB Mekanism chemical
 * fuel buffer (soft-compat)</li>
 * <li>{@link AstralSpireUnitKind#LINK}: Singularity chamber connecting the
 * spire to AE2 networks</li>
 * <li>{@link AstralSpireUnitKind#ANCHOR}: Scoped chunk loader covering the
 * spire's footprint chunks</li>
 * </ul>
 */
public class AstralSpireUnitBlockEntity extends BlockEntity
        implements MenuProvider, InternalInventoryHost, IMultiblockLinkUnitHost, IMultiblockAnchorUnitHost {

    public static final int TANK_CAPACITY_MB = 256_000;
    public static final int SOLID_FUEL_SLOTS = 16;
    public static final int SOLID_COOLANT_SLOTS = 4;

    private final AstralSpireUnitKind unitKind;
    @Nullable
    private BlockPos controllerPos;

    @Nullable
    private final FluidTank coolantTank;
    @Nullable
    private final FluidTank coolantByproductTank;
    @Nullable
    private final IFluidHandler coolantExternalFluidHandler;
    @Nullable
    private final ItemStackHandler solidCoolantInventory;
    @Nullable
    private final ItemStackHandler solidFuelInventory;
    @Nullable
    private final FluidTank fluidFuelTank;
    @Nullable
    private final IPhasorChemicalHandler chemicalHandler;
    private final AppEngInternalInventory singularityInventory;
    private final MultiblockQuantumLinkManager quantumLinkManager;
    private final MultiblockChunkLoadingService.AnchorTracker anchorTracker;

    public AstralSpireUnitBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            AstralSpireUnitKind unitKind) {
        super(type, pos, state);
        this.unitKind = unitKind;

        this.coolantTank = (unitKind == AstralSpireUnitKind.COOLANT)
                ? new FluidTank(TANK_CAPACITY_MB, this::canAcceptCoolantFluid) {
                    @Override
                    protected void onContentsChanged() {
                        setChanged();
                        syncToClient();
                    }
                }
                : null;

        this.coolantByproductTank = (unitKind == AstralSpireUnitKind.COOLANT)
                ? new FluidTank(TANK_CAPACITY_MB) {
                    @Override
                    protected void onContentsChanged() {
                        setChanged();
                        syncToClient();
                    }
                }
                : null;

        this.coolantExternalFluidHandler = (unitKind == AstralSpireUnitKind.COOLANT)
                ? new IFluidHandler() {
                    @Override
                    public int getTanks() {
                        return 2;
                    }

                    @Override
                    public FluidStack getFluidInTank(int tank) {
                        return tank == 0 ? coolantTank.getFluid()
                                : (tank == 1 ? coolantByproductTank.getFluid() : FluidStack.EMPTY);
                    }

                    @Override
                    public int getTankCapacity(int tank) {
                        return TANK_CAPACITY_MB;
                    }

                    @Override
                    public boolean isFluidValid(int tank, FluidStack stack) {
                        return tank == 0 && coolantTank.isFluidValid(stack);
                    }

                    @Override
                    public int fill(FluidStack resource, FluidAction action) {
                        return coolantTank.fill(resource, action);
                    }

                    @Override
                    public FluidStack drain(FluidStack resource, FluidAction action) {
                        return coolantByproductTank.drain(resource, action);
                    }

                    @Override
                    public FluidStack drain(int maxDrain, FluidAction action) {
                        return coolantByproductTank.drain(maxDrain, action);
                    }
                }
                : null;

        this.solidCoolantInventory = (unitKind == AstralSpireUnitKind.COOLANT)
                ? new ItemStackHandler(SOLID_COOLANT_SLOTS) {
                    @Override
                    public boolean isItemValid(int slot, ItemStack stack) {
                        return canAcceptCoolantSolid(stack);
                    }

                    @Override
                    protected void onContentsChanged(int slot) {
                        setChanged();
                        syncToClient();
                    }
                }
                : null;

        this.solidFuelInventory = (unitKind == AstralSpireUnitKind.SOLID_FUEL)
                ? new ItemStackHandler(SOLID_FUEL_SLOTS) {
                    @Override
                    public boolean isItemValid(int slot, ItemStack stack) {
                        return AstralSpireFuelHelper.isAllowedSolidFuel(stack);
                    }

                    @Override
                    protected void onContentsChanged(int slot) {
                        setChanged();
                    }
                }
                : null;

        this.fluidFuelTank = (unitKind == AstralSpireUnitKind.FLUID_FUEL)
                ? new FluidTank(TANK_CAPACITY_MB, AstralSpireFuelHelper::isAllowedFluidFuel) {
                    @Override
                    protected void onContentsChanged() {
                        setChanged();
                        syncToClient();
                    }
                }
                : null;

        if (unitKind == AstralSpireUnitKind.CHEMICAL_FUEL) {
            this.chemicalHandler = PhasorChemicalBridge.createSpireChemicalFuelHandler(() -> {
                setChanged();
                syncToClient();
            });
        } else if (unitKind == AstralSpireUnitKind.COOLANT) {
            this.chemicalHandler = PhasorChemicalBridge.createSpireChemicalCoolantHandler(() -> {
                setChanged();
                syncToClient();
            }, this::canAcceptCoolantChemical);
        } else {
            this.chemicalHandler = null;
        }

        this.singularityInventory = new AppEngInternalInventory(this, 1, 1, new IAEItemFilter() {
            @Override
            public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                return unitKind == AstralSpireUnitKind.LINK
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

    private boolean canAcceptCoolantFluid(FluidStack stack) {
        if ((chemicalHandler != null && !chemicalHandler.isTankEmpty(IPhasorChemicalHandler.INPUT_TANK))
                || hasSolidCoolantStored()) {
            return false;
        }
        AstralSpireFuelHelper.CoolantTier tier = AstralSpireFuelHelper.resolveCoolantTier(stack);
        if (tier == AstralSpireFuelHelper.CoolantTier.NONE) {
            return false;
        }
        // If tank already contains fluid, allow only the same tier/fluid
        if (coolantTank != null && !coolantTank.isEmpty()) {
            return FluidStack.isSameFluidSameComponents(coolantTank.getFluid(), stack);
        }
        // Enforce distinct tier per coolant unit within the formed tower (no duplicate
        // T1/T2/T3)
        AstralSpireControllerBlockEntity ctrl = getLinkedController();
        if (ctrl != null && !ctrl.canCoolantUnitAcceptTier(worldPosition, tier)) {
            return false;
        }
        return true;
    }

    private boolean canAcceptCoolantChemical(net.minecraft.resources.ResourceLocation chemId) {
        if ((coolantTank != null && !coolantTank.isEmpty()) || hasSolidCoolantStored()) {
            return false;
        }
        AstralSpireFuelHelper.CoolantTier tier = AstralSpireFuelHelper.resolveChemicalCoolantTier(chemId);
        if (tier == AstralSpireFuelHelper.CoolantTier.NONE) {
            return false;
        }
        if (chemicalHandler != null && !chemicalHandler.isTankEmpty(IPhasorChemicalHandler.INPUT_TANK)) {
            net.minecraft.resources.ResourceLocation held = chemicalHandler.getChemicalId(IPhasorChemicalHandler.INPUT_TANK);
            return chemId.equals(held);
        }
        AstralSpireControllerBlockEntity ctrl = getLinkedController();
        if (ctrl != null && !ctrl.canCoolantUnitAcceptTier(worldPosition, tier)) {
            return false;
        }
        return true;
    }

    private boolean canAcceptCoolantSolid(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if ((coolantTank != null && !coolantTank.isEmpty())
                || (chemicalHandler != null && !chemicalHandler.isTankEmpty(IPhasorChemicalHandler.INPUT_TANK))) {
            return false;
        }
        AstralSpireFuelHelper.CoolantTier tier = AstralSpireFuelHelper.resolveSolidCoolantTier(stack);
        if (tier == AstralSpireFuelHelper.CoolantTier.NONE) {
            return false;
        }
        ItemStack held = getFirstSolidCoolantStack();
        if (!held.isEmpty()) {
            return ItemStack.isSameItemSameComponents(held, stack);
        }
        AstralSpireControllerBlockEntity ctrl = getLinkedController();
        if (ctrl != null && !ctrl.canCoolantUnitAcceptTier(worldPosition, tier)) {
            return false;
        }
        return true;
    }

    public boolean hasSolidCoolantStored() {
        return !getFirstSolidCoolantStack().isEmpty();
    }

    public ItemStack getFirstSolidCoolantStack() {
        if (solidCoolantInventory == null) {
            return ItemStack.EMPTY;
        }
        for (int i = 0; i < solidCoolantInventory.getSlots(); i++) {
            ItemStack st = solidCoolantInventory.getStackInSlot(i);
            if (!st.isEmpty()) {
                return st;
            }
        }
        return ItemStack.EMPTY;
    }

    public int getTotalSolidCoolantCount() {
        if (solidCoolantInventory == null) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < solidCoolantInventory.getSlots(); i++) {
            total += solidCoolantInventory.getStackInSlot(i).getCount();
        }
        return total;
    }

    public boolean hasAnyCoolantInput() {
        return (coolantTank != null && !coolantTank.isEmpty())
                || (chemicalHandler != null && !chemicalHandler.isTankEmpty(IPhasorChemicalHandler.INPUT_TANK))
                || hasSolidCoolantStored();
    }

    public AstralSpireFuelHelper.CoolantTier getHeldCoolantTier() {
        if (coolantTank != null && !coolantTank.isEmpty()) {
            return AstralSpireFuelHelper.resolveCoolantTier(coolantTank.getFluid());
        }
        if (chemicalHandler != null && !chemicalHandler.isTankEmpty(IPhasorChemicalHandler.INPUT_TANK)) {
            return AstralSpireFuelHelper.resolveChemicalCoolantTier(
                    chemicalHandler.getChemicalId(IPhasorChemicalHandler.INPUT_TANK));
        }
        ItemStack solid = getFirstSolidCoolantStack();
        if (!solid.isEmpty()) {
            return AstralSpireFuelHelper.resolveSolidCoolantTier(solid);
        }
        return AstralSpireFuelHelper.CoolantTier.NONE;
    }

    public AstralSpireUnitKind getUnitKind() {
        return unitKind;
    }

    @Nullable
    public BlockPos getControllerPos() {
        return controllerPos;
    }

    public void setControllerPos(@Nullable BlockPos controllerPos) {
        this.controllerPos = controllerPos;
        setChanged();
    }

    @Nullable
    public AstralSpireControllerBlockEntity getLinkedController() {
        if (level == null || controllerPos == null || !level.isLoaded(controllerPos)) {
            return null;
        }
        if (level.getBlockEntity(controllerPos) instanceof AstralSpireControllerBlockEntity ctrl && ctrl.isFormed()) {
            return ctrl;
        }
        return null;
    }

    public void setOnlineState(boolean online) {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        if (state.hasProperty(AstralSpireUnitBlock.ONLINE)
                && state.getValue(AstralSpireUnitBlock.ONLINE) != online) {
            level.setBlock(worldPosition, state.setValue(AstralSpireUnitBlock.ONLINE, online), Block.UPDATE_CLIENTS);
        }
    }

    public boolean tryOpenLinkedControllerGui(Player player) {
        AstralSpireControllerBlockEntity ctrl = getLinkedController();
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
        if (level.getBlockEntity(controllerPos) instanceof AstralSpireControllerBlockEntity ctrl) {
            ctrl.requestValidation();
        }
    }

    public void notifyNearbyControllers() {
        if (level == null || level.isClientSide) {
            return;
        }
        int ox = worldPosition.getX();
        int oy = worldPosition.getY();
        int oz = worldPosition.getZ();
        int baseCx = ox >> 4;
        int baseCz = oz >> 4;
        for (int cdx = -2; cdx <= 2; cdx++) {
            for (int cdz = -2; cdz <= 2; cdz++) {
                int cx = baseCx + cdx;
                int cz = baseCz + cdz;
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                for (BlockEntity be : level.getChunk(cx, cz).getBlockEntities().values()) {
                    if (be instanceof AstralSpireControllerBlockEntity ctrl) {
                        BlockPos cp = ctrl.getBlockPos();
                        if (Math.abs(cp.getX() - ox) <= 26
                                && Math.abs(cp.getZ() - oz) <= 26
                                && Math.abs(cp.getY() - oy) <= 12) {
                            ctrl.requestValidation();
                        }
                    }
                }
            }
        }
    }

    public void dumpChemicalRadiation() {
        if (chemicalHandler != null && level != null && !level.isClientSide) {
            PhasorChemicalBridge.dumpRadiation(level, worldPosition, chemicalHandler);
        }
    }

    @Nullable
    public FluidTank getCoolantTank() {
        return coolantTank;
    }

    @Nullable
    public FluidTank getCoolantByproductTank() {
        return coolantByproductTank;
    }

    @Nullable
    public ItemStackHandler getSolidCoolantInventory() {
        return solidCoolantInventory;
    }

    @Nullable
    public ItemStackHandler getSolidFuelInventory() {
        return solidFuelInventory;
    }

    @Nullable
    public FluidTank getFluidFuelTank() {
        return fluidFuelTank;
    }

    @Nullable
    public IPhasorChemicalHandler getChemicalHandler() {
        return chemicalHandler;
    }

    @Nullable
    public IFluidHandler getExternalFluidHandler(@Nullable Direction side) {
        if (unitKind == AstralSpireUnitKind.COOLANT) {
            return coolantExternalFluidHandler;
        }
        if (unitKind == AstralSpireUnitKind.FLUID_FUEL) {
            return fluidFuelTank;
        }
        return null;
    }

    @Nullable
    public IItemHandler getExternalItemHandler(@Nullable Direction side) {
        if (unitKind == AstralSpireUnitKind.COOLANT) {
            return solidCoolantInventory;
        }
        return solidFuelInventory;
    }

    private void syncToClient() {
        if (level != null && !level.isClientSide) {
            BlockState st = getBlockState();
            level.sendBlockUpdated(worldPosition, st, st, Block.UPDATE_CLIENTS);
        }
    }

    public void disconnectQuantumLink() {
        quantumLinkManager.disconnect(level);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (unitKind == AstralSpireUnitKind.LINK) {
            quantumLinkManager.disconnect(level);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (unitKind == AstralSpireUnitKind.LINK) {
            quantumLinkManager.disconnect(level);
        }
    }

    @Override
    public Theme getLinkTheme() {
        return Theme.ASTRAL_SPIRE;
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
        AstralSpireControllerBlockEntity ctrl = getLinkedController();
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
    public void saveChangedInventory(AppEngInternalInventory inv) {
        setChanged();
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        setChanged();
        if (unitKind == AstralSpireUnitKind.LINK) {
            AstralSpireControllerBlockEntity ctrl = getLinkedController();
            if (ctrl != null) {
                ctrl.syncQuantumLinkImmediately();
            } else {
                quantumLinkManager.disconnect(level);
            }
        }
    }

    @Override
    public boolean isClientSide() {
        return level == null || level.isClientSide();
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        if (unitKind != AstralSpireUnitKind.LINK) {
            return null;
        }
        return new MultiblockLinkMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (controllerPos != null) {
            tag.putLong("ControllerPos", controllerPos.asLong());
        }
        if (coolantTank != null) {
            tag.put("CoolantTank", coolantTank.writeToNBT(registries, new CompoundTag()));
        }
        if (coolantByproductTank != null) {
            tag.put("CoolantByproductTank", coolantByproductTank.writeToNBT(registries, new CompoundTag()));
        }
        if (solidCoolantInventory != null) {
            tag.put("SolidCoolant", solidCoolantInventory.serializeNBT(registries));
        }
        if (solidFuelInventory != null) {
            tag.put("SolidFuel", solidFuelInventory.serializeNBT(registries));
        }
        if (fluidFuelTank != null) {
            tag.put("FluidFuelTank", fluidFuelTank.writeToNBT(registries, new CompoundTag()));
        }
        if (chemicalHandler != null) {
            chemicalHandler.saveToNbt(tag, registries);
        }
        if (unitKind == AstralSpireUnitKind.LINK) {
            singularityInventory.writeToNBT(tag, "Singularity", registries);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.controllerPos = tag.contains("ControllerPos") ? BlockPos.of(tag.getLong("ControllerPos")) : null;
        if (coolantTank != null && tag.contains("CoolantTank")) {
            coolantTank.readFromNBT(registries, tag.getCompound("CoolantTank"));
        }
        if (coolantByproductTank != null && tag.contains("CoolantByproductTank")) {
            coolantByproductTank.readFromNBT(registries, tag.getCompound("CoolantByproductTank"));
        }
        if (solidCoolantInventory != null && tag.contains("SolidCoolant")) {
            solidCoolantInventory.deserializeNBT(registries, tag.getCompound("SolidCoolant"));
        }
        if (solidFuelInventory != null && tag.contains("SolidFuel")) {
            solidFuelInventory.deserializeNBT(registries, tag.getCompound("SolidFuel"));
        }
        if (fluidFuelTank != null && tag.contains("FluidFuelTank")) {
            fluidFuelTank.readFromNBT(registries, tag.getCompound("FluidFuelTank"));
        }
        if (chemicalHandler != null) {
            chemicalHandler.loadFromNbt(tag, registries);
        }
        if (unitKind == AstralSpireUnitKind.LINK) {
            singularityInventory.readFromNBT(tag, "Singularity", registries);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        if (coolantTank != null) {
            tag.put("CoolantTank", coolantTank.writeToNBT(registries, new CompoundTag()));
        }
        if (coolantByproductTank != null) {
            tag.put("CoolantByproductTank", coolantByproductTank.writeToNBT(registries, new CompoundTag()));
        }
        if (solidCoolantInventory != null) {
            tag.put("SolidCoolant", solidCoolantInventory.serializeNBT(registries));
        }
        if (fluidFuelTank != null) {
            tag.put("FluidFuelTank", fluidFuelTank.writeToNBT(registries, new CompoundTag()));
        }
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
