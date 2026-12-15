package com.loliprincessnina.sakuramemorial.block.entity;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.implementations.items.IAEItemPowerStorage;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.security.IActionHost;
import appeng.api.networking.security.IActionSource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.storage.MEStorage;
import appeng.api.util.AECableType;
import com.loliprincessnina.sakuramemorial.block.SakuraMachineBlock;
import com.loliprincessnina.sakuramemorial.compat.ae2.Ae2RecipeCompat;
import com.loliprincessnina.sakuramemorial.compat.external.SoftModRecipeBridge;
import com.loliprincessnina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler;
import com.loliprincessnina.sakuramemorial.compat.mekanism.MekanismRecipeBridge;
import com.loliprincessnina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.MachineUpgradeStats;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.machine.SideIoMode;
import com.loliprincessnina.sakuramemorial.menu.SakuraMachineMenu;
import com.loliprincessnina.sakuramemorial.recipe.CrystalGrowthRegistry;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import com.loliprincessnina.sakuramemorial.recipe.ModRecipes;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMachineRecipe;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMachineRecipeInput;
import com.loliprincessnina.sakuramemorial.recipe.VanillaPackingRecipeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Shared BlockEntity implementation for all 8 Sakura Memorial AE2-networked machines.
 * Features:
 * - Function Slot (top-left above energy bar) driving machine mode & recipe matching
 * - 1 + 4 vertical upgrade slots (Slot 0: AE Output Card; Slots 1..4: Acceleration/Parallel/Energy/Capacity)
 * - Long-precision AE energy storage (up to 256M AE)
 * - Large-stack input/catalyst slots (up to 8,192 / 256) and fluid/chemical tanks (up to 8,192,000 mB)
 * - Conditional Mekanism dual chemical tanks on Sakura Phasor via isolated compat bridge
 */
public class SakuraMachineBlockEntity extends BlockEntity
        implements IInWorldGridNodeHost, IGridTickable, IActionHost, MenuProvider {

    public static final long DEFAULT_MAX_ENERGY = MachineUpgradeStats.BASE_ENERGY_CAPACITY;
    public static final double VANILLA_SMELT_AE_PER_TICK = 10.0;

    private static final IGridNodeListener<SakuraMachineBlockEntity> NODE_LISTENER =
            new IGridNodeListener<>() {
                @Override
                public void onSaveChanges(SakuraMachineBlockEntity host, IGridNode node) {
                    host.setChanged();
                }

                @Override
                public void onStateChanged(SakuraMachineBlockEntity host, IGridNode node, State state) {
                    host.wakeTicking();
                }
            };

    private final SakuraMachineType machineType;
    private final IManagedGridNode mainNode;
    private final IActionSource actionSource;

    private final ItemStackHandler functionSlot;
    private final ItemStackHandler upgradeItems;
    private final ItemStackHandler inputItems;
    private final ItemStackHandler catalystItems;
    private final ItemStackHandler outputItems;
    private final FluidTank inputFluidTank;
    private final FluidTank inputFluidTank2;
    private final FluidTank outputFluidTank;
    private final FluidTank outputFluidTank2;

    @Nullable
    private final IPhasorChemicalHandler chemicalHandler;

    private final IItemHandler externalItemHandler;
    private final IItemHandler inputOnlyItemHandler;
    private final IItemHandler outputOnlyItemHandler;
    private final IFluidHandler externalFluidHandler;
    private final IFluidHandler inputOnlyFluidHandler;
    private final IFluidHandler outputOnlyFluidHandler;
    private final IEnergyStorage forgeEnergyAdapter;

    private boolean autoInput = false;
    private boolean autoOutput = false;
    private final SideIoMode[] sideModes = new SideIoMode[]{
            SideIoMode.NONE, SideIoMode.NONE, SideIoMode.NONE,
            SideIoMode.NONE, SideIoMode.NONE, SideIoMode.NONE
    };

    private MachineUpgradeStats upgradeStats = MachineUpgradeStats.DEFAULT;
    private long storedEnergy = 0L;
    private long maxEnergy = DEFAULT_MAX_ENERGY;
    private int progress = 0;
    private int maxProgress = 0;
    private boolean isWorking = false;
    private String activeRecipeCategoryKey = "";

    // Sakura Generator runtime state (persisted in NBT to prevent fuel removal exploits)
    private int genBurnTicks = 0;
    private int genMaxBurnTicks = 0;
    private int genActiveParallel = 0;
    private long genBonusAePerTick = 0L;
    private long genCurrentTotalAePerTick = 100L;

    /**
     * ContainerData layout (11 shorts synced to client):
     * 0: progress
     * 1: maxProgress
     * 2..5: storedEnergy (64-bit long split into 4 x 16-bit chunks, LSB first)
     * 6..9: maxEnergy (64-bit long split into 4 x 16-bit chunks, LSB first)
     * 10: gridPowered (1 or 0)
     */
    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> maxProgress;
                case 2 -> (int) (storedEnergy & 0xFFFFL);
                case 3 -> (int) ((storedEnergy >>> 16) & 0xFFFFL);
                case 4 -> (int) ((storedEnergy >>> 32) & 0xFFFFL);
                case 5 -> (int) ((storedEnergy >>> 48) & 0xFFFFL);
                case 6 -> (int) (maxEnergy & 0xFFFFL);
                case 7 -> (int) ((maxEnergy >>> 16) & 0xFFFFL);
                case 8 -> (int) ((maxEnergy >>> 32) & 0xFFFFL);
                case 9 -> (int) ((maxEnergy >>> 48) & 0xFFFFL);
                case 10 -> isGridPowered() ? 1 : 0;
                case 11 -> (int) (genCurrentTotalAePerTick & 0xFFFFL);
                case 12 -> (int) ((genCurrentTotalAePerTick >>> 16) & 0xFFFFL);
                case 13 -> genActiveParallel;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            long bits = value & 0xFFFFL;
            switch (index) {
                case 0 -> progress = value;
                case 1 -> maxProgress = value;
                case 2 -> storedEnergy = (storedEnergy & ~0xFFFFL) | bits;
                case 3 -> storedEnergy = (storedEnergy & ~(0xFFFFL << 16)) | (bits << 16);
                case 4 -> storedEnergy = (storedEnergy & ~(0xFFFFL << 32)) | (bits << 32);
                case 5 -> storedEnergy = (storedEnergy & ~(0xFFFFL << 48)) | (bits << 48);
                case 6 -> maxEnergy = (maxEnergy & ~0xFFFFL) | bits;
                case 7 -> maxEnergy = (maxEnergy & ~(0xFFFFL << 16)) | (bits << 16);
                case 8 -> maxEnergy = (maxEnergy & ~(0xFFFFL << 32)) | (bits << 32);
                case 9 -> maxEnergy = (maxEnergy & ~(0xFFFFL << 48)) | (bits << 48);
                case 11 -> genCurrentTotalAePerTick = (genCurrentTotalAePerTick & ~0xFFFFL) | bits;
                case 12 -> genCurrentTotalAePerTick = (genCurrentTotalAePerTick & ~(0xFFFFL << 16)) | (bits << 16);
                case 13 -> genActiveParallel = value;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return 14;
        }
    };

    public SakuraMachineBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            SakuraMachineType machineType
    ) {
        super(type, pos, state);
        this.machineType = machineType;
        this.actionSource = IActionSource.ofMachine(this);

        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setVisualRepresentation(machineType.getBlock())
                .setInWorldNode(true)
                .setTagName("proxy")
                .setIdlePowerUsage(0.0)
                .addService(IGridTickable.class, this);

        this.functionSlot = new LargeStackItemHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return machineType.isFunctionItemAllowed(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                progress = 0;
                maxProgress = 0;
                onInventoryChanged();
                syncToClients();
            }
        };

        this.upgradeItems = new LargeStackItemHandler(SakuraMachineType.UPGRADE_SLOTS) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return machineType.isUpgradeAllowedForSlot(slot, stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                onUpgradesChanged();
            }
        };

        this.inputItems = new LargeStackItemHandler(machineType.getItemInputCount()) {
            @Override
            public int getSlotLimit(int slot) {
                return upgradeStats.itemInputLimit();
            }

            @Override
            protected int getStackLimit(int slot, ItemStack stack) {
                if (stack.getMaxStackSize() == 1) {
                    return 1;
                }
                return getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                    return com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedSolidFuel(stack);
                }
                return super.isItemValid(slot, stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                onInventoryChanged();
            }
        };

        this.catalystItems = new LargeStackItemHandler(machineType.getCatalystSlotCount()) {
            @Override
            public int getSlotLimit(int slot) {
                return upgradeStats.catalystLimit();
            }

            @Override
            protected int getStackLimit(int slot, ItemStack stack) {
                return getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                    return com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedSolidFuel(stack);
                }
                return super.isItemValid(slot, stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                onInventoryChanged();
            }
        };

        this.outputItems = new LargeStackItemHandler(machineType.getItemOutputCount()) {
            @Override
            public int getSlotLimit(int slot) {
                return upgradeStats.itemInputLimit();
            }

            @Override
            protected int getStackLimit(int slot, ItemStack stack) {
                if (stack.getMaxStackSize() == 1) {
                    return 1;
                }
                return getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                    return com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedSolidFuel(stack);
                }
                return super.isItemValid(slot, stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                onInventoryChanged();
            }
        };

        this.inputFluidTank = machineType.hasFluidInput() ? createFluidTank() : new FluidTank(0);
        this.inputFluidTank2 = machineType.hasDualFluidTanks() ? createFluidTank() : new FluidTank(0);
        this.outputFluidTank = machineType.hasFluidOutput() ? createFluidTank() : new FluidTank(0);
        this.outputFluidTank2 = machineType.hasDualFluidTanks() ? createFluidTank() : new FluidTank(0);

        this.chemicalHandler = (machineType == SakuraMachineType.SAKURA_PHASOR)
                ? PhasorChemicalBridge.create(this::onFluidChanged)
                : null;

        this.externalItemHandler = new ExternalItemHandler(true, true);
        this.inputOnlyItemHandler = new ExternalItemHandler(true, false);
        this.outputOnlyItemHandler = new ExternalItemHandler(false, true);
        this.externalFluidHandler = new ExternalFluidHandler(true, true);
        this.inputOnlyFluidHandler = new ExternalFluidHandler(true, false);
        this.outputOnlyFluidHandler = new ExternalFluidHandler(false, true);
        this.forgeEnergyAdapter = new ForgeEnergyBridge();

        recalculateUpgrades(false);
    }

    private FluidTank createFluidTank() {
        return new FluidTank(MachineUpgradeStats.BASE_FLUID_CAPACITY) {
            @Override
            protected void onContentsChanged() {
                onFluidChanged();
            }
        };
    }

    private void onInventoryChanged() {
        setChanged();
        wakeTicking();
    }

    private void onFluidChanged() {
        setChanged();
        wakeTicking();
        syncToClients();
    }

    private void onUpgradesChanged() {
        recalculateUpgrades(true);
        setChanged();
        wakeTicking();
        syncToClients();
    }

    /**
     * Called by menu slots whenever the player mutates an ItemStack in-place (split, merge, place, take),
     * ensuring the chunk is always marked dirty so data is never lost on chunk unload or world save.
     */
    public void onMenuSlotChanged(boolean isFunctionSlot, boolean isUpgradeSlot) {
        if (isUpgradeSlot) {
            onUpgradesChanged();
        } else if (isFunctionSlot) {
            progress = 0;
            maxProgress = 0;
            onInventoryChanged();
            syncToClients();
        } else {
            onInventoryChanged();
        }
    }

    public int getEffectiveFluidCapacity() {
        int base = upgradeStats.fluidCapacity();
        return machineType == SakuraMachineType.SAKURA_COLLAPSOR ? base * 4 : base;
    }

    private void recalculateUpgrades(boolean clampStored) {
        this.upgradeStats = MachineUpgradeStats.compute(upgradeItems);
        this.maxEnergy = Math.max(DEFAULT_MAX_ENERGY, upgradeStats.energyCapacity());
        if (clampStored && this.storedEnergy > this.maxEnergy) {
            this.storedEnergy = this.maxEnergy;
        }
        int fluidCap = getEffectiveFluidCapacity();
        if (machineType.hasFluidInput()) {
            inputFluidTank.setCapacity(fluidCap);
            if (!inputFluidTank.getFluid().isEmpty() && inputFluidTank.getFluidAmount() > fluidCap) {
                inputFluidTank.getFluid().setAmount(fluidCap);
            }
        }
        if (machineType.hasDualFluidTanks()) {
            inputFluidTank2.setCapacity(fluidCap);
            if (!inputFluidTank2.getFluid().isEmpty() && inputFluidTank2.getFluidAmount() > fluidCap) {
                inputFluidTank2.getFluid().setAmount(fluidCap);
            }
        }
        if (machineType.hasFluidOutput()) {
            outputFluidTank.setCapacity(fluidCap);
            if (!outputFluidTank.getFluid().isEmpty() && outputFluidTank.getFluidAmount() > fluidCap) {
                outputFluidTank.getFluid().setAmount(fluidCap);
            }
        }
        if (machineType.hasDualFluidTanks()) {
            outputFluidTank2.setCapacity(fluidCap);
            if (!outputFluidTank2.getFluid().isEmpty() && outputFluidTank2.getFluidAmount() > fluidCap) {
                outputFluidTank2.getFluid().setAmount(fluidCap);
            }
        }
        if (chemicalHandler != null) {
            chemicalHandler.setTankCapacity(fluidCap);
        }
    }

    private void syncToClients() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private void wakeTicking() {
        mainNode.ifPresent((grid, node) -> grid.getTickManager().wakeDevice(node));
    }

    // ==================== Lifecycle & AE2 Grid ====================

    @Override
    public void clearRemoved() {
        super.clearRemoved();
        GridHelper.onFirstTick(this, SakuraMachineBlockEntity::onFirstTick);
    }

    private void onFirstTick() {
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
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

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    @Override
    @Nullable
    public IGridNode getGridNode(Direction dir) {
        return mainNode.getNode();
    }

    @Override
    @Nullable
    public IGridNode getActionableNode() {
        return mainNode.getNode();
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.COVERED;
    }

    public boolean isGridPowered() {
        if (level != null && level.isClientSide) {
            return storedEnergy > 0;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return false;
        }
        return grid.getEnergyService().isNetworkPowered();
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(1, 20, false);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (level == null || level.isClientSide) {
            return TickRateModulation.SLEEP;
        }

        if (machineType != SakuraMachineType.SAKURA_GENERATOR) {
            pullGridPower(ticksSinceLastCall);
        }
        boolean worked = tickProcessing(ticksSinceLastCall);
        updateWorkingBlockState(worked);

        return (worked || machineType == SakuraMachineType.SAKURA_GENERATOR)
                ? TickRateModulation.URGENT
                : TickRateModulation.IDLE;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        if ((autoInput || autoOutput) && (level.getGameTime() % 5L == 0L)) {
            tickAutoIo();
        }
        if (mainNode.isReady()) {
            return;
        }
        boolean worked = tickProcessing(1);
        updateWorkingBlockState(worked);
    }

    // ==================== 6-Side IO Configuration & Auto Input/Output ====================

    public boolean isAutoInput() {
        return autoInput;
    }

    public void setAutoInput(boolean autoInput) {
        if (this.autoInput != autoInput) {
            this.autoInput = autoInput;
            setChanged();
            wakeTicking();
            syncToClients();
        }
    }

    public boolean isAutoOutput() {
        return autoOutput;
    }

    public void setAutoOutput(boolean autoOutput) {
        if (this.autoOutput != autoOutput) {
            this.autoOutput = autoOutput;
            setChanged();
            wakeTicking();
            syncToClients();
        }
    }

    public SideIoMode getSideMode(Direction direction) {
        return sideModes[direction.get3DDataValue()];
    }

    public void setSideMode(Direction direction, SideIoMode mode) {
        int idx = direction.get3DDataValue();
        if (sideModes[idx] != mode) {
            sideModes[idx] = mode;
            setChanged();
            if (level != null && !level.isClientSide) {
                level.invalidateCapabilities(worldPosition);
            }
            wakeTicking();
            syncToClients();
        }
    }

    public void cycleSideMode(Direction direction, boolean forward) {
        SideIoMode current = getSideMode(direction);
        setSideMode(direction, forward ? current.next() : current.previous());
    }

    public void resetSideIoConfig() {
        boolean changed = autoInput || autoOutput;
        autoInput = false;
        autoOutput = false;
        for (int i = 0; i < sideModes.length; i++) {
            if (sideModes[i] != SideIoMode.NONE) {
                sideModes[i] = SideIoMode.NONE;
                changed = true;
            }
        }
        if (changed) {
            setChanged();
            if (level != null && !level.isClientSide) {
                level.invalidateCapabilities(worldPosition);
            }
            syncToClients();
        }
    }

    private void tickAutoIo() {
        if (level == null || level.isClientSide) {
            return;
        }
        boolean movedIn = false;
        boolean movedOut = false;
        for (Direction dir : Direction.values()) {
            SideIoMode mode = getSideMode(dir);
            if (autoInput && mode.canInput()) {
                if (autoPullFromSide(dir)) {
                    movedIn = true;
                }
            }
            if (autoOutput && mode.canOutput()) {
                if (autoPushToSide(dir)) {
                    movedOut = true;
                }
            }
        }
        if (movedIn || movedOut) {
            setChanged();
            if (movedIn) {
                wakeTicking();
            }
        }
    }

    private boolean autoPullFromSide(Direction dir) {
        if (level == null) {
            return false;
        }
        BlockPos neighborPos = worldPosition.relative(dir);
        Direction neighborSide = dir.getOpposite();
        boolean moved = false;

        // 1. Items
        if (inputItems.getSlots() > 0) {
            IItemHandler neighborInv = level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, neighborSide);
            if (neighborInv != null) {
                int remainingBudget = Math.max(64, upgradeStats.itemInputLimit());
                for (int slot = 0; slot < neighborInv.getSlots() && remainingBudget > 0; slot++) {
                    ItemStack simExtract = neighborInv.extractItem(slot, remainingBudget, true);
                    if (simExtract.isEmpty()) {
                        continue;
                    }
                    if (machineType == SakuraMachineType.OMNI_GALVANIZER && !isChargeableAndNotFull(simExtract)) {
                        continue;
                    }
                    ItemStack remainderSim = ItemHandlerHelper.insertItemStacked(inputItems, simExtract, true);
                    int accepted = simExtract.getCount() - remainderSim.getCount();
                    if (accepted <= 0) {
                        continue;
                    }
                    ItemStack actual = neighborInv.extractItem(slot, accepted, false);
                    if (!actual.isEmpty()) {
                        ItemHandlerHelper.insertItemStacked(inputItems, actual, false);
                        remainingBudget -= actual.getCount();
                        moved = true;
                    }
                }
            }
        }

        // 2. Fluids
        if (machineType.hasFluidInput()) {
            int space = inputFluidTank.getSpace();
            if (space > 0) {
                IFluidHandler neighborFluid = level.getCapability(Capabilities.FluidHandler.BLOCK, neighborPos, neighborSide);
                if (neighborFluid != null) {
                    int maxDrain = Math.min(space, 16_000);
                    FluidStack simDrain = inputFluidTank.isEmpty()
                            ? neighborFluid.drain(maxDrain, IFluidHandler.FluidAction.SIMULATE)
                            : neighborFluid.drain(inputFluidTank.getFluid().copyWithAmount(maxDrain), IFluidHandler.FluidAction.SIMULATE);
                    if (!simDrain.isEmpty()) {
                        int simFill = inputFluidTank.fill(simDrain, IFluidHandler.FluidAction.SIMULATE);
                        if (simFill > 0) {
                            FluidStack actualDrain = neighborFluid.drain(simDrain.copyWithAmount(simFill), IFluidHandler.FluidAction.EXECUTE);
                            if (!actualDrain.isEmpty()) {
                                inputFluidTank.fill(actualDrain, IFluidHandler.FluidAction.EXECUTE);
                                moved = true;
                            }
                        }
                    }
                }
            }
        }

        // 3. Chemicals (Sakura Phasor + Mekanism only)
        if (chemicalHandler != null && PhasorChemicalBridge.autoPullChemical(level, neighborPos, neighborSide, chemicalHandler)) {
            moved = true;
        }
        return moved;
    }

    private boolean autoPushToSide(Direction dir) {
        if (level == null) {
            return false;
        }
        BlockPos neighborPos = worldPosition.relative(dir);
        Direction neighborSide = dir.getOpposite();
        boolean moved = false;

        // 1. Items
        ItemStackHandler pushSource = (machineType == SakuraMachineType.OMNI_GALVANIZER) ? inputItems : outputItems;
        if (pushSource.getSlots() > 0) {
            IItemHandler neighborInv = level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, neighborSide);
            if (neighborInv != null) {
                int remainingBudget = Math.max(64, upgradeStats.itemInputLimit());
                for (int slot = 0; slot < pushSource.getSlots() && remainingBudget > 0; slot++) {
                    ItemStack available = pushSource.getStackInSlot(slot);
                    if (available.isEmpty()) {
                        continue;
                    }
                    if (machineType == SakuraMachineType.OMNI_GALVANIZER && !isChargeableAndFull(available)) {
                        continue;
                    }
                    int attempt = Math.min(remainingBudget, available.getCount());
                    ItemStack simExtract = pushSource.extractItem(slot, attempt, true);
                    if (simExtract.isEmpty()) {
                        continue;
                    }
                    ItemStack remainderSim = ItemHandlerHelper.insertItemStacked(neighborInv, simExtract, true);
                    int accepted = simExtract.getCount() - remainderSim.getCount();
                    if (accepted <= 0) {
                        continue;
                    }
                    ItemStack actual = pushSource.extractItem(slot, accepted, false);
                    if (!actual.isEmpty()) {
                        ItemHandlerHelper.insertItemStacked(neighborInv, actual, false);
                        remainingBudget -= actual.getCount();
                        moved = true;
                    }
                }
            }
        }

        // 2. Fluids
        if (machineType.hasFluidOutput() && !outputFluidTank.isEmpty()) {
            IFluidHandler neighborFluid = level.getCapability(Capabilities.FluidHandler.BLOCK, neighborPos, neighborSide);
            if (neighborFluid != null) {
                int maxPush = Math.min(outputFluidTank.getFluidAmount(), 16_000);
                FluidStack toPush = outputFluidTank.getFluid().copyWithAmount(maxPush);
                int simFill = neighborFluid.fill(toPush, IFluidHandler.FluidAction.SIMULATE);
                if (simFill > 0) {
                    int actualFill = neighborFluid.fill(outputFluidTank.getFluid().copyWithAmount(simFill), IFluidHandler.FluidAction.EXECUTE);
                    if (actualFill > 0) {
                        outputFluidTank.drain(actualFill, IFluidHandler.FluidAction.EXECUTE);
                        moved = true;
                    }
                }
            }
        }

        // 3. Chemicals (Sakura Phasor + Mekanism only)
        if (chemicalHandler != null && PhasorChemicalBridge.autoPushChemical(level, neighborPos, neighborSide, chemicalHandler)) {
            moved = true;
        }
        return moved;
    }

    private void pullGridPower(int ticks) {
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return;
        }
        IEnergyService energyService = grid.getEnergyService();
        if (!energyService.isNetworkPowered()) {
            return;
        }
        long missing = maxEnergy - storedEnergy;
        if (missing > 0L) {
            long maxPull = Math.min(missing, upgradeStats.maxEnergyIo() * Math.max(1L, ticks));
            double extracted = energyService.extractAEPower((double) maxPull, Actionable.MODULATE, PowerMultiplier.CONFIG);
            if (extracted > 0.0) {
                storedEnergy = Math.min(maxEnergy, storedEnergy + Math.round(extracted));
                setChanged();
            }
        }
    }

    // ==================== AE Output Card Auto & Manual Export ====================

    private void exportItemsAndFluidToAe(ItemStackHandler itemHandler, FluidTank fluidTank, boolean hasFluid, int chemicalTankIndex) {
        IGrid grid = mainNode.getGrid();
        if (grid == null || !grid.getEnergyService().isNetworkPowered()) {
            return;
        }
        MEStorage storage = grid.getStorageService().getInventory();
        boolean changed = false;

        for (int i = 0; i < itemHandler.getSlots(); i++) {
            ItemStack stack = itemHandler.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }
            AEItemKey key = AEItemKey.of(stack);
            if (key == null) {
                continue;
            }
            long sim = storage.insert(key, stack.getCount(), Actionable.SIMULATE, actionSource);
            if (sim > 0) {
                long inserted = storage.insert(key, sim, Actionable.MODULATE, actionSource);
                if (inserted > 0) {
                    itemHandler.extractItem(i, (int) Math.min(stack.getCount(), inserted), false);
                    changed = true;
                }
            }
        }

        if (hasFluid && !fluidTank.isEmpty()) {
            FluidStack fluid = fluidTank.getFluid();
            AEFluidKey fluidKey = AEFluidKey.of(fluid);
            if (fluidKey != null) {
                long sim = storage.insert(fluidKey, fluid.getAmount(), Actionable.SIMULATE, actionSource);
                if (sim > 0) {
                    long inserted = storage.insert(fluidKey, sim, Actionable.MODULATE, actionSource);
                    if (inserted > 0) {
                        fluidTank.drain((int) Math.min(fluid.getAmount(), inserted), IFluidHandler.FluidAction.EXECUTE);
                        changed = true;
                    }
                }
            }
        }

        // Chemical export to AE network strictly checks whether Applied Mekanistics (appmek) is loaded.
        if (chemicalHandler != null && chemicalTankIndex >= 0
                && PhasorChemicalBridge.exportChemicalToAe(chemicalHandler, chemicalTankIndex, storage, actionSource)) {
            changed = true;
        }

        if (changed) {
            setChanged();
            syncToClients();
        }
    }

    /**
     * Triggered automatically ONLY when a recipe finishes and the AE Output Card is installed.
     * Any items/fluids/chemicals that cannot fit into the AE network remain safely in the output slots/tanks.
     */
    private void pushOutputsToAeOnRecipeComplete() {
        if (!upgradeStats.hasAeOutput()) {
            return;
        }
        exportItemsAndFluidToAe(outputItems, outputFluidTank, machineType.hasFluidOutput(), IPhasorChemicalHandler.OUTPUT_TANK);
    }

    /**
     * Triggered by the client GUI manual export buttons (only allowed when AE Output Card is installed).
     */
    public void manualExportToAe(boolean exportInput) {
        if (level == null || level.isClientSide || !upgradeStats.hasAeOutput()) {
            return;
        }
        if (exportInput) {
            exportItemsAndFluidToAe(inputItems, inputFluidTank, machineType.hasFluidInput(), IPhasorChemicalHandler.INPUT_TANK);
            if (machineType.hasDualFluidTanks()) {
                exportItemsAndFluidToAe(inputItems, inputFluidTank2, true, IPhasorChemicalHandler.INPUT_TANK_2);
            }
        } else {
            exportItemsAndFluidToAe(outputItems, outputFluidTank, machineType.hasFluidOutput(), IPhasorChemicalHandler.OUTPUT_TANK);
            if (machineType.hasDualFluidTanks()) {
                exportItemsAndFluidToAe(outputItems, outputFluidTank2, true, IPhasorChemicalHandler.OUTPUT_TANK_2);
            }
        }
    }

    /**
     * Triggered by the client GUI clear-tank (X) buttons.
     * 0 = input fluid 1, 1 = output fluid 1, 2 = input chemical 1, 3 = output chemical 1,
     * 4 = input fluid 2, 5 = output fluid 2, 6 = input chemical 2, 7 = output chemical 2.
     */
    public void clearTank(int tankKind) {
        if (level == null || level.isClientSide) {
            return;
        }
        switch (tankKind) {
            case 0 -> {
                if (machineType.hasFluidInput() && !inputFluidTank.isEmpty()) {
                    inputFluidTank.setFluid(FluidStack.EMPTY);
                    onFluidChanged();
                }
            }
            case 1 -> {
                if (machineType.hasFluidOutput() && !outputFluidTank.isEmpty()) {
                    outputFluidTank.setFluid(FluidStack.EMPTY);
                    onFluidChanged();
                }
            }
            case 2 -> {
                if (chemicalHandler != null) {
                    chemicalHandler.clearTank(IPhasorChemicalHandler.INPUT_TANK);
                }
            }
            case 3 -> {
                if (chemicalHandler != null) {
                    chemicalHandler.clearTank(IPhasorChemicalHandler.OUTPUT_TANK);
                }
            }
            case 4 -> {
                if (machineType.hasDualFluidTanks() && !inputFluidTank2.isEmpty()) {
                    inputFluidTank2.setFluid(FluidStack.EMPTY);
                    onFluidChanged();
                }
            }
            case 5 -> {
                if (machineType.hasDualFluidTanks() && !outputFluidTank2.isEmpty()) {
                    outputFluidTank2.setFluid(FluidStack.EMPTY);
                    onFluidChanged();
                }
            }
            case 6 -> {
                if (chemicalHandler != null) {
                    chemicalHandler.clearTank(IPhasorChemicalHandler.INPUT_TANK_2);
                }
            }
            case 7 -> {
                if (chemicalHandler != null) {
                    chemicalHandler.clearTank(IPhasorChemicalHandler.OUTPUT_TANK_2);
                }
            }
            default -> {}
        }
    }

    // ==================== Processing Logic ====================

    private boolean tickProcessing(int ticks) {
        if (level == null) {
            return false;
        }
        if (machineType == SakuraMachineType.OMNI_GALVANIZER) {
            return tickOmniGalvanizer(ticks);
        }
        if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
            return tickSakuraGenerator(ticks);
        }

        Optional<ResolvedTask> maybeTask = findActiveTask();
        if (maybeTask.isEmpty()) {
            if (progress != 0 || maxProgress != 0 || !activeRecipeCategoryKey.isEmpty()) {
                progress = 0;
                maxProgress = 0;
                activeRecipeCategoryKey = "";
                setChanged();
            }
            return false;
        }

        SakuraMachineMode currentMode = getActiveMode();
        this.activeRecipeCategoryKey = resolveActiveCategoryKey(currentMode);

        ResolvedTask task = maybeTask.get();
        int effectiveDuration = upgradeStats.effectiveDuration(task.baseDuration());
        double effectiveTotalEnergy = upgradeStats.effectiveEnergy(task.baseEnergy(), task.batchCount());

        this.maxEnergy = Math.max(upgradeStats.energyCapacity(), Math.round(effectiveTotalEnergy));
        this.maxProgress = Math.max(1, effectiveDuration);

        int step = Math.min(Math.max(1, ticks), this.maxProgress - this.progress);
        if (step <= 0) {
            step = 1;
        }
        double energyPerTick = effectiveTotalEnergy / (double) this.maxProgress;
        double neededPower = energyPerTick * step;

        if (!consumeEnergy(neededPower)) {
            return false;
        }

        this.progress += step;
        if (this.progress >= this.maxProgress) {
            task.complete();
            pushOutputsToAeOnRecipeComplete();
            this.progress = 0;
            this.maxProgress = 0;
        }
        setChanged();
        return true;
    }

    private boolean consumeEnergy(double amount) {
        long needed = Math.max(0L, (long) Math.ceil(amount));
        if (needed == 0L) {
            return true;
        }
        if (storedEnergy >= needed) {
            storedEnergy -= needed;
            return true;
        }
        IGrid grid = mainNode.getGrid();
        if (grid != null) {
            IEnergyService energyService = grid.getEnergyService();
            if (energyService.isNetworkPowered()) {
                long neededFromGrid = needed - storedEnergy;
                double sim = energyService.extractAEPower((double) neededFromGrid, Actionable.SIMULATE, PowerMultiplier.CONFIG);
                if (sim + 1e-4 >= neededFromGrid) {
                    energyService.extractAEPower((double) neededFromGrid, Actionable.MODULATE, PowerMultiplier.CONFIG);
                    storedEnergy = 0L;
                    return true;
                }
            }
        }
        return false;
    }

    private void updateWorkingBlockState(boolean working) {
        if (level == null || this.isWorking == working) {
            return;
        }
        this.isWorking = working;
        BlockState state = getBlockState();
        if (state.hasProperty(SakuraMachineBlock.WORKING) && state.getValue(SakuraMachineBlock.WORKING) != working) {
            level.setBlock(worldPosition, state.setValue(SakuraMachineBlock.WORKING, working), Block.UPDATE_CLIENTS);
        }
    }

    private Optional<ResolvedTask> findActiveTask() {
        if (level == null) {
            return Optional.empty();
        }

        ItemStack fnStack = functionSlot.getStackInSlot(0);
        SakuraMachineMode activeMode = getActiveMode();
        if (fnStack.isEmpty() || activeMode == null) {
            return Optional.empty();
        }

        int maxParallel = upgradeStats.parallelCount();
        Item fnItem = fnStack.getItem();
        MachineDynamicMatch.OutputSink sink = new MachineDynamicMatch.OutputSink() {
            @Override
            public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
                return canFitOutputs(items, fluid);
            }

            @Override
            public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
                deliverOutputs(items, fluid);
                syncToClients();
            }
        };

        return switch (machineType) {
            case SAKURA_PHASOR -> {
                if (fnItem == ModItems.REACTION_CHAMBER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "advanced_ae", List.of("advanced_ae:reaction"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (fnItem == ModItems.ENTROPY_REACTION_CHAMBER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs", List.of("ae2cs:entropy_variation_reaction_chamber"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (fnItem == ModItems.GENESIS_SYNTHESIZER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "appgen", List.of("appgen:synthesizing"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (SakuraMachineType.isMekanismPhasorModule(fnItem)) {
                    yield wrapDynamic(MekanismRecipeBridge.matchPhasorModule(
                            level, fnItem, inputItems, inputFluidTank, inputFluidTank2, chemicalHandler, maxParallel, sink));
                }
                if (fnItem == ModItems.CANOLA_PRESS_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchActuallyAdditionsPressing(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.FERMENTING_BARREL_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchActuallyAdditionsFermenting(
                            level, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (activeMode == SakuraMachineMode.VAPORIZATION
                        || activeMode == SakuraMachineMode.CONDENSATION
                        || activeMode == SakuraMachineMode.SUBLIMATION
                        || activeMode == SakuraMachineMode.DEPOSITION) {
                    yield wrapDynamic(MekanismRecipeBridge.matchPhasorChemical(
                            level, activeMode, inputItems, inputFluidTank, chemicalHandler, maxParallel, sink
                    ));
                }
                Optional<ResolvedTask> custom = findCustomRecipeTask(activeMode, maxParallel, -1);
                if (custom.isPresent()) {
                    yield custom;
                }
                if (activeMode == SakuraMachineMode.SOLID_TO_FLUID && fnItem == ModItems.MELTING_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAllTheOresPhasorMelting(inputItems, maxParallel, sink));
                }
                if (activeMode == SakuraMachineMode.FLUID_TO_SOLID) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAllTheOresPhasorCasting(fnStack, inputFluidTank, maxParallel, sink));
                }
                yield Optional.empty();
            }

            case SAKURA_CALCINER ->
                    // Calciner strictly adapts vanilla Smelting / Blasting / Smoking / Campfire recipes (10 AE/tick)
                    findVanillaCookingTask(activeMode, maxParallel);

            case SAKURA_GERMINATOR -> {
                if (fnItem == ModItems.PLANTING_MODULE.get()) {
                    yield findCustomRecipeTask(SakuraMachineMode.PLANT_GROWTH, maxParallel, -1);
                }
                Optional<ResolvedTask> buddingTask = findGerminatorBuddingTask(fnItem, maxParallel, sink);
                if (buddingTask.isPresent()) {
                    yield buddingTask;
                }
                yield findCustomRecipeTask(SakuraMachineMode.CRYSTAL_GROWTH, maxParallel, -1);
            }

            case SAKURA_COLLAPSOR ->
                    // Collapsor runs Matter Ball (any 256 items excluding Matter Ball/Singularity/Singularity Cube, or any 256,000 mB fluid),
                    // Singularity, and Data Energistics Singularity Block
                    wrapDynamic(VanillaPackingRecipeHelper.matchCollapsor(fnStack, inputItems, inputFluidTank, maxParallel, sink));

            case SAKURA_SYNTHESIZER -> {
                if (fnItem == ModItems.CIRCUIT_CUTTER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "extendedae", List.of("extendedae:circuit_cutter"),
                            inputItems, null, maxParallel, sink));
                }
                if (fnItem == ModItems.CIRCUIT_CUTTER_PLUS_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "extendedae_plus", List.of("extendedae_plus:super_circuit_cutter", "extendedae_plus:circuit_cutter_plus", "extendedae:circuit_cutter"),
                            inputItems, null, maxParallel, sink));
                }
                Optional<ResolvedTask> custom = findCustomRecipeTask(SakuraMachineMode.INSCRIBE, maxParallel, -1);
                if (custom.isPresent()) {
                    yield custom;
                }
                Optional<ResolvedTask> packing = wrapDynamic(
                        VanillaPackingRecipeHelper.matchPackingOrUnpacking(level, fnStack, inputItems, maxParallel, sink)
                );
                if (packing.isPresent()) {
                    yield packing;
                }
                Optional<ResolvedTask> atoSynth = wrapDynamic(
                        SoftModRecipeBridge.matchAllTheOresSynthesizer(fnStack, inputItems, maxParallel, sink)
                );
                if (atoSynth.isPresent()) {
                    yield atoSynth;
                }
                yield wrapDynamic(Ae2RecipeCompat.matchInscriberPress(level, fnStack, inputItems, maxParallel, sink));
            }

            case SAKURA_DISINTEGRATOR -> {
                if (fnItem == ModItems.AE_CRUSHING_MODULE.get()) {
                    Optional<ResolvedTask> custom = findCustomRecipeTask(SakuraMachineMode.CRUSHING, maxParallel, -1);
                    if (custom.isPresent()) {
                        yield custom;
                    }
                    yield wrapDynamic(Ae2RecipeCompat.matchInscriberCrushing(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.MEKANISM_CRUSHING_MODULE.get()) {
                    yield wrapDynamic(MekanismRecipeBridge.matchCrushing(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.ENDERIO_CRUSHING_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchEnderIoSagMill(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.ACTUALLY_ADDITIONS_CRUSHING_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchActuallyAdditionsCrusher(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.DECOMPOSITION_MODULE.get()) {
                    yield findCustomRecipeTask(SakuraMachineMode.DECOMPOSE, maxParallel, -1);
                }
                if (fnItem == ModItems.METEORITE_DISSOCIATOR_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "neoecoprototype", List.of("neoecoprototype:dissociation"),
                            inputItems, null, maxParallel, sink));
                }
                if (fnItem == ModItems.CRYSTAL_PULVERIZER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs", List.of("ae2cs:crystal_pulverizer", "ae2cs:crystal_pulverizer_recipe_serializer"),
                            inputItems, null, maxParallel, sink));
                }
                if (fnItem == ModItems.PULSE_CENTRIFUGE_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs", List.of("ae2cs:pulse_centrifuge"),
                            inputItems, null, maxParallel, sink));
                }
                if (fnItem == ModItems.PRECISION_SAWMILL_MODULE.get()) {
                    yield wrapDynamic(MekanismRecipeBridge.matchSawing(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.RECYCLER_MODULE.get()) {
                    yield wrapDynamic(MekanismRecipeBridge.matchMekmmRecycling(level, inputItems, maxParallel, sink));
                }
                yield Optional.empty();
            }

            case SAKURA_POLYMERIZER -> {
                if (fnItem == ModItems.ECOP_PROCESSOR_ASSEMBLER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "neoecoprototype", List.of("neoecoprototype:processor_assembler"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (fnItem == ModItems.CIRCUIT_ETCHER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs", List.of("ae2cs:circuit_etcher", "ae2cs:circuit_etcher_recipe_serializer"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (fnItem == ModItems.CRYSTAL_AGGREGATOR_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs", List.of("ae2cs:crystal_aggregator", "ae2cs:crystal_aggregator_recipe_serializer"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (fnItem == ModItems.PROCESSOR_MODULE.get()) {
                    yield wrapDynamic(Ae2RecipeCompat.matchInscriberProcessor(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.ALLOYING_MODULE_2X.get()) {
                    Optional<ResolvedTask> custom = findCustomRecipeTask(SakuraMachineMode.POLYMERIZE, maxParallel, 2);
                    if (custom.isPresent()) {
                        yield custom;
                    }
                    Optional<ResolvedTask> eio = wrapDynamic(SoftModRecipeBridge.matchEnderIoAlloySmelter(level, 2, inputItems, maxParallel, sink));
                    if (eio.isPresent()) {
                        yield eio;
                    }
                    yield wrapDynamic(MekanismRecipeBridge.matchCombining(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.ALLOYING_MODULE_3X.get()) {
                    Optional<ResolvedTask> custom = findCustomRecipeTask(SakuraMachineMode.POLYMERIZE, maxParallel, 3);
                    if (custom.isPresent()) {
                        yield custom;
                    }
                    Optional<ResolvedTask> eio = wrapDynamic(SoftModRecipeBridge.matchEnderIoAlloySmelter(level, 3, inputItems, maxParallel, sink));
                    if (eio.isPresent()) {
                        yield eio;
                    }
                    yield wrapDynamic(MekanismRecipeBridge.matchMekmmPressing(level, inputItems, maxParallel, sink));
                }
                yield Optional.empty();
            }

            case SAKURA_REFLUENTOR -> {
                if (fnItem == ModItems.DYEING_MODULE.get()) {
                    yield findCustomRecipeTask(SakuraMachineMode.DYEING, maxParallel, -1);
                }
                if (fnItem == ModItems.CHARGER_MODULE.get()) {
                    Optional<ResolvedTask> aeCharger = wrapDynamic(Ae2RecipeCompat.matchCharger(level, inputItems, maxParallel, sink));
                    if (aeCharger.isPresent()) {
                        yield aeCharger;
                    }
                    yield findCustomRecipeTask(SakuraMachineMode.AE_CHARGER, maxParallel, -1);
                }
                if (fnItem == ModItems.ENLIGHTENING_MODULE.get()) {
                    yield findCustomRecipeTask(SakuraMachineMode.ENLIGHTENING, maxParallel, -1);
                }
                if (fnItem == ModItems.ATOMIC_RECONSTRUCTOR_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchActuallyAdditionsLaser(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.EMPOWERER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchActuallyAdditionsEmpowerer(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.ENERGIZING_ORB_MODULE.get()) {
                    Optional<ResolvedTask> powah = wrapDynamic(SoftModRecipeBridge.matchPowahEnergizing(level, inputItems, maxParallel, sink));
                    if (powah.isPresent()) {
                        yield powah;
                    }
                    yield findCustomRecipeTask(SakuraMachineMode.POWAH_ENERGIZING, maxParallel, -1);
                }
                if (fnItem == ModItems.BLANK_MODULE.get()) {
                    yield findCustomRecipeTask(SakuraMachineMode.FLUID_INFUSION, maxParallel, -1);
                }
                if (activeMode == SakuraMachineMode.WORLD_TRANSFORM) {
                    yield wrapDynamic(Ae2RecipeCompat.matchTransform(level, fnStack, inputItems, maxParallel, sink));
                }
                if (activeMode == SakuraMachineMode.GRAVITY_TRANSFORM) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2GvtGravity(inputItems, maxParallel, sink));
                }
                if (activeMode == SakuraMachineMode.LIGHTNING_TRANSFORM) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2LtLightning(
                            level, fnStack, mainNode.getGrid(), actionSource, inputItems, maxParallel, sink
                    ));
                }
                if (activeMode == SakuraMachineMode.DATA_CONVERSION) {
                    yield wrapDynamic(SoftModRecipeBridge.matchDataEnergisticsConversion(
                            level, inputItems, maxParallel, sink
                    ));
                }
                if (activeMode == SakuraMachineMode.CRYSTAL_FIXER) {
                    yield wrapDynamic(SoftModRecipeBridge.matchExtendedAeCrystalFixer(
                            level, inputItems, maxParallel, sink
                    ));
                }
                if (fnItem == ModItems.CRYSTAL_ASSEMBLER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "extendedae", List.of("extendedae:crystal_assembler"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (fnItem == ModItems.CRYSTAL_ASSEMBLER_PLUS_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "extendedae_plus", List.of("extendedae_plus:super_crystal_assembler", "extendedae_plus:crystal_assembler_plus", "extendedae:crystal_assembler"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (fnItem == ModItems.ECO_WORKING_STATION_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "neoecoae", List.of("neoecoae:integrated_working_station"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (fnItem == ModItems.CRYSTAL_INFUSER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs", List.of("ae2cs:crystal_infuser", "ae2cs:crystal_infuser_recipe_serializer"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (fnItem == ModItems.SLICE_N_SPLICE_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchEnderIoSlicing(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.SOUL_BINDER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchEnderIoSoulBinding(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.TIME_TRANSFORM_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2ts", List.of("ae2ts:transform"),
                            inputItems, null, maxParallel, sink));
                }
                yield Optional.empty();
            }
            case OMNI_GALVANIZER, SAKURA_GENERATOR -> Optional.empty();
        };
    }

    // ==================== Sakura Generator (Passive 100 AE/t + Parallel Fuel Burning) ====================

    private boolean tickSakuraGenerator(int ticks) {
        int effTicks = Math.max(1, ticks);
        int speedMult = upgradeStats.speedMultiplier();

        // 0. Push any buffered power into connected ME Network first
        IGrid grid = mainNode.getGrid();
        if (grid != null && storedEnergy > 0L) {
            long maxOut = Math.max(upgradeStats.maxEnergyIo(), Math.max(100L, genCurrentTotalAePerTick)) * effTicks;
            double toInject = Math.min(storedEnergy, maxOut);
            double leftover = grid.getEnergyService().injectPower(toInject, Actionable.MODULATE);
            long injected = Math.round(toInject - leftover);
            if (injected > 0L) {
                storedEnergy = Math.max(0L, storedEnergy - injected);
            }
        }

        // Full-buffer auto-stop: when internal buffer is full and ME network cannot accept more, stop completely (0 AE/t)
        if (storedEnergy >= maxEnergy) {
            genCurrentTotalAePerTick = 0L;
            this.progress = genBurnTicks;
            this.maxProgress = genMaxBurnTicks;
            return false;
        }

        double generated = com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.PASSIVE_AE_PER_TICK * effTicks;

        // 1. If no active burn remaining, immediately consume up to maxParallel fuel units (anti-exploit)
        if (genBurnTicks <= 0) {
            int maxParallel = Math.max(1, upgradeStats.parallelCount());
            int unitsConsumed = 0;
            double totalBurnTicks = 0.0;

            for (int slot = 0; slot < inputItems.getSlots() && unitsConsumed < maxParallel; slot++) {
                ItemStack stack = inputItems.getStackInSlot(slot);
                int burn = com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.getSolidBurnTicks(stack);
                if (burn <= 0) {
                    continue;
                }
                int take = Math.min(maxParallel - unitsConsumed, stack.getCount());
                ItemStack extracted = inputItems.extractItem(slot, take, false);
                if (!extracted.isEmpty()) {
                    unitsConsumed += extracted.getCount();
                    totalBurnTicks += (double) burn * extracted.getCount();
                }
            }

            if (unitsConsumed < maxParallel && !inputFluidTank.isEmpty()) {
                double ticksPerMb = com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.getFluidBurnTicksPerMb(inputFluidTank.getFluid());
                int unitMb = com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.FLUID_UNIT_MB;
                if (ticksPerMb > 0.0 && inputFluidTank.getFluidAmount() >= unitMb) {
                    int availUnits = inputFluidTank.getFluidAmount() / unitMb;
                    int takeUnits = Math.min(maxParallel - unitsConsumed, availUnits);
                    FluidStack drained = inputFluidTank.drain(takeUnits * unitMb, IFluidHandler.FluidAction.EXECUTE);
                    if (!drained.isEmpty()) {
                        int actualUnits = Math.max(1, drained.getAmount() / unitMb);
                        unitsConsumed += actualUnits;
                        totalBurnTicks += drained.getAmount() * ticksPerMb;
                    }
                }
            }

            if (unitsConsumed > 0) {
                genActiveParallel = unitsConsumed;
                genMaxBurnTicks = Math.max(1, (int) Math.round(totalBurnTicks / (double) unitsConsumed));
                genBurnTicks = genMaxBurnTicks;
                genBonusAePerTick = Math.round(unitsConsumed * com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.AE_PER_BURN_TICK);
                setChanged();
            }
        }

        // 2. Burn active ticks (Acceleration Card speeds up burn & output proportionally, strictly conserving total AE)
        boolean burning = false;
        if (genBurnTicks > 0) {
            int step = Math.min(genBurnTicks, speedMult * effTicks);
            generated += step * (double) genBonusAePerTick;
            genBurnTicks -= step;
            genCurrentTotalAePerTick = Math.round(com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.PASSIVE_AE_PER_TICK)
                    + (genBonusAePerTick * speedMult);
            burning = true;
            if (genBurnTicks <= 0) {
                genBurnTicks = 0;
                genMaxBurnTicks = 0;
                genActiveParallel = 0;
                genBonusAePerTick = 0L;
            }
        } else {
            genCurrentTotalAePerTick = Math.round(com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.PASSIVE_AE_PER_TICK);
        }

        // 3. Buffer into storedEnergy and push to connected ME Network
        long genLong = Math.round(generated);
        if (genLong > 0L) {
            storedEnergy = Math.min(maxEnergy, storedEnergy + genLong);
        }
        if (grid != null && storedEnergy > 0L) {
            long maxOut = Math.max(upgradeStats.maxEnergyIo(), genCurrentTotalAePerTick) * effTicks;
            double toInject = Math.min(storedEnergy, maxOut);
            double leftover = grid.getEnergyService().injectPower(toInject, Actionable.MODULATE);
            long injected = Math.round(toInject - leftover);
            if (injected > 0L) {
                storedEnergy = Math.max(0L, storedEnergy - injected);
            }
        }

        this.progress = genBurnTicks;
        this.maxProgress = genMaxBurnTicks;
        setChanged();
        return burning;
    }

    public long getGeneratorAePerTick() {
        return genCurrentTotalAePerTick;
    }

    public int getGeneratorActiveParallel() {
        return genActiveParallel;
    }

    public int getGeneratorRemainingBurnTicks() {
        return genBurnTicks;
    }

    // ==================== Omni Galvanizer (24-Slot Parallel AE + FE Charger) ====================

    private boolean tickOmniGalvanizer(int ticks) {
        boolean worked = false;
        boolean changed = false;
        int effTicks = Math.max(1, ticks);
        double maxPerSlotAe = upgradeStats.forceOneTick()
                ? 1_000_000_000.0
                : 500.0 * upgradeStats.speedMultiplier() * effTicks;

        IGrid grid = mainNode.getGrid();
        MEStorage aeStorage = (upgradeStats.hasAeOutput() && grid != null && grid.getEnergyService().isNetworkPowered())
                ? grid.getStorageService().getInventory()
                : null;

        for (int i = 0; i < inputItems.getSlots(); i++) {
            ItemStack stack = inputItems.getStackInSlot(i);
            if (stack.isEmpty()) {
                continue;
            }

            boolean chargedThisSlot = false;
            // 1. AE2 IAEItemPowerStorage (direct AE)
            if (stack.getItem() instanceof IAEItemPowerStorage aeItem) {
                double missing = aeItem.getAEMaxPower(stack) - aeItem.getAECurrentPower(stack);
                if (missing > 1e-4) {
                    double attempt = Math.min(missing, maxPerSlotAe);
                    double simRem = aeItem.injectAEPower(stack, attempt, Actionable.SIMULATE);
                    double canAccept = attempt - simRem;
                    if (canAccept > 1e-4) {
                        double availAe = getAvailableAeBudget(canAccept);
                        if (availAe > 1e-4 && consumeEnergy(availAe)) {
                            aeItem.injectAEPower(stack, availAe, Actionable.MODULATE);
                            chargedThisSlot = true;
                        }
                    }
                }
            } else {
                // 2. NeoForge / FE Capabilities.EnergyStorage.ITEM (1 AE = 2 FE)
                IEnergyStorage feCap = stack.getCapability(Capabilities.EnergyStorage.ITEM);
                if (feCap != null && feCap.canReceive()) {
                    int missingFe = feCap.getMaxEnergyStored() - feCap.getEnergyStored();
                    if (missingFe > 0) {
                        int maxFe = maxPerSlotAe >= 500_000_000.0
                                ? missingFe
                                : (int) Math.min(missingFe, Math.round(maxPerSlotAe * 2.0));
                        if (maxFe > 0) {
                            int simFe = feCap.receiveEnergy(maxFe, true);
                            if (simFe > 0) {
                                double aeNeeded = simFe / 2.0;
                                double availAe = getAvailableAeBudget(aeNeeded);
                                int feToGive = (int) Math.min(simFe, Math.floor(availAe * 2.0));
                                if (feToGive > 0 && consumeEnergy(feToGive / 2.0)) {
                                    feCap.receiveEnergy(feToGive, false);
                                    chargedThisSlot = true;
                                }
                            }
                        }
                    }
                }
            }

            if (chargedThisSlot) {
                worked = true;
                changed = true;
            }

            // AE Output Card: export ONLY fully charged items back into ME network
            if (aeStorage != null && isChargeableAndFull(stack)) {
                AEItemKey key = AEItemKey.of(stack);
                if (key != null) {
                    long sim = aeStorage.insert(key, stack.getCount(), Actionable.SIMULATE, actionSource);
                    if (sim > 0) {
                        long inserted = aeStorage.insert(key, sim, Actionable.MODULATE, actionSource);
                        if (inserted > 0) {
                            inputItems.extractItem(i, (int) Math.min(stack.getCount(), inserted), false);
                            changed = true;
                        }
                    }
                }
            }
        }

        if (changed) {
            setChanged();
            syncToClients();
        }
        return worked;
    }

    private double getAvailableAeBudget(double desiredAe) {
        double budget = storedEnergy;
        IGrid grid = mainNode.getGrid();
        if (grid != null && grid.getEnergyService().isNetworkPowered() && budget < desiredAe) {
            double extra = grid.getEnergyService().extractAEPower(
                    desiredAe - budget, Actionable.SIMULATE, PowerMultiplier.CONFIG);
            budget += extra;
        }
        return Math.min(desiredAe, budget);
    }

    public static boolean isChargeableAndNotFull(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof IAEItemPowerStorage aeItem) {
            double max = aeItem.getAEMaxPower(stack);
            double cur = aeItem.getAECurrentPower(stack);
            if (max <= 0 || cur >= max - 1e-4) {
                return false;
            }
            return aeItem.injectAEPower(stack, 1.0, Actionable.SIMULATE) < 1.0;
        }
        IEnergyStorage feCap = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return feCap != null && feCap.canReceive() && feCap.getMaxEnergyStored() > 0
                && feCap.getEnergyStored() < feCap.getMaxEnergyStored();
    }

    public static boolean isChargeableAndFull(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof IAEItemPowerStorage aeItem) {
            double max = aeItem.getAEMaxPower(stack);
            return max > 0 && aeItem.getAECurrentPower(stack) >= max - 1e-4;
        }
        IEnergyStorage feCap = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return feCap != null && feCap.getMaxEnergyStored() > 0
                && feCap.getEnergyStored() >= feCap.getMaxEnergyStored();
    }

    private Optional<ResolvedTask> wrapDynamic(Optional<MachineDynamicMatch> match) {
        return match.map(m -> new ResolvedTask(m.baseEnergy(), m.baseDuration(), m.batchCount(), m.completeAction()));
    }

    private Optional<ResolvedTask> findCustomRecipeTask(SakuraMachineMode activeMode, int maxParallel, int requiredInputGroups) {
        if (level == null) {
            return Optional.empty();
        }
        SakuraMachineRecipeInput input = buildRecipeInput(activeMode);
        for (RecipeHolder<SakuraMachineRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get())) {
            SakuraMachineRecipe recipe = holder.value();
            if (requiredInputGroups > 0 && recipe.itemInputs().size() != requiredInputGroups) {
                continue;
            }
            if (recipe.matches(input, level)) {
                int batch = computeCustomRecipeBatch(recipe, input, maxParallel);
                if (batch > 0) {
                    final int finalBatch = batch;
                    return Optional.of(new ResolvedTask(
                            recipe.energy(),
                            recipe.time(),
                            finalBatch,
                            () -> applyCustomRecipe(recipe, finalBatch)
                    ));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Germinator crystal growth logic: delegates to {@link CrystalGrowthRegistry}, enforcing:
     * - Normal Crystal Blocks: 1x crystal or 1x dust ONLY.
     * - Budding Blocks: 4x crystal/dust + unlocks Cluster and Small/Medium/Large Bud modules.
     */
    private Optional<ResolvedTask> findGerminatorBuddingTask(
            Item fnItem,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        if (catalystItems.getSlots() <= 0) {
            return Optional.empty();
        }
        ItemStack catalyst = catalystItems.getStackInSlot(0);
        if (catalyst.isEmpty()) {
            return Optional.empty();
        }
        ItemStack singleOut = CrystalGrowthRegistry.resolveOutput(catalyst.getItem(), fnItem);
        if (singleOut.isEmpty()) {
            return Optional.empty();
        }

        int maxBatch = Math.min(maxParallel, Math.max(1, catalyst.getCount()));
        for (int b = maxBatch; b >= 1; b--) {
            List<ItemStack> scaled = scaleItemOutputs(List.of(singleOut), b);
            if (sink.canFit(scaled, Optional.empty())) {
                final int finalBatch = b;
                return Optional.of(new ResolvedTask(
                        1500.0,
                        100,
                        finalBatch,
                        () -> sink.deliver(scaleItemOutputs(List.of(singleOut), finalBatch), Optional.empty())
                ));
            }
        }
        return Optional.empty();
    }

    private int computeCustomRecipeBatch(SakuraMachineRecipe recipe, SakuraMachineRecipeInput input, int maxParallel) {
        int[] singleConsume = recipe.matchItemInputs(input.itemInputs());
        if (singleConsume == null) {
            return 0;
        }
        int maxByItems = maxParallel;
        for (int i = 0; i < singleConsume.length; i++) {
            if (singleConsume[i] > 0) {
                int avail = inputItems.getStackInSlot(i).getCount();
                maxByItems = Math.min(maxByItems, avail / singleConsume[i]);
            }
        }
        int maxByFluid = maxByItems;
        if (recipe.fluidInput().isPresent()) {
            int reqAmt = recipe.fluidInput().get().amount();
            if (reqAmt > 0) {
                maxByFluid = Math.min(maxByFluid, inputFluidTank.getFluidAmount() / reqAmt);
            }
        }
        if (maxByFluid <= 0) {
            return 0;
        }
        // Find largest batch <= maxByFluid that fits in outputs (or AE network if AE Output Card installed)
        for (int b = maxByFluid; b >= 1; b--) {
            final int batchCandidate = b;
            List<ItemStack> scaledItems = scaleItemOutputs(recipe.copyItemOutputs(), batchCandidate);
            Optional<FluidStack> scaledFluid = recipe.fluidOutput().map(f -> f.copyWithAmount(f.getAmount() * batchCandidate));
            if (canFitOutputs(scaledItems, scaledFluid)) {
                return batchCandidate;
            }
        }
        return 0;
    }

    private Optional<ResolvedTask> findVanillaCookingTask(SakuraMachineMode activeMode, int maxParallel) {
        if (level == null) {
            return Optional.empty();
        }
        RecipeType<? extends AbstractCookingRecipe> cookingType = switch (activeMode) {
            case BLASTING -> RecipeType.BLASTING;
            case SMOKING -> RecipeType.SMOKING;
            case CAMPFIRE -> RecipeType.CAMPFIRE_COOKING;
            case SMELTING -> RecipeType.SMELTING;
            default -> null;
        };
        if (cookingType == null) {
            return Optional.empty();
        }

        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            SingleRecipeInput singleInput = new SingleRecipeInput(stack);
            Optional<? extends RecipeHolder<? extends AbstractCookingRecipe>> match =
                    level.getRecipeManager().getRecipeFor(cookingType, singleInput, level);
            if (match.isPresent()) {
                AbstractCookingRecipe recipe = match.get().value();
                ItemStack result = recipe.assemble(singleInput, level.registryAccess());
                if (result.isEmpty()) {
                    continue;
                }
                int maxBatch = Math.min(maxParallel, stack.getCount());
                int fitBatch = 0;
                for (int b = maxBatch; b >= 1; b--) {
                    if (canFitOutputs(scaleItemOutputs(List.of(result), b), Optional.empty())) {
                        fitBatch = b;
                        break;
                    }
                }
                if (fitBatch > 0) {
                    final int targetSlot = slot;
                    final int finalBatch = fitBatch;
                    int cookTime = Math.max(1, recipe.getCookingTime());
                    double baseEnergy = cookTime * VANILLA_SMELT_AE_PER_TICK;
                    return Optional.of(new ResolvedTask(
                            baseEnergy,
                            cookTime,
                            finalBatch,
                            () -> {
                                inputItems.extractItem(targetSlot, finalBatch, false);
                                deliverOutputs(scaleItemOutputs(List.of(result.copy()), finalBatch), Optional.empty());
                            }
                    ));
                }
            }
        }
        return Optional.empty();
    }

    private SakuraMachineRecipeInput buildRecipeInput(SakuraMachineMode activeMode) {
        ItemStack catalyst = machineType.hasCatalystSlot() && catalystItems.getSlots() > 0
                ? catalystItems.getStackInSlot(0).copy()
                : functionSlot.getStackInSlot(0).copy();
        List<ItemStack> inputs = new ArrayList<>(inputItems.getSlots());
        for (int i = 0; i < inputItems.getSlots(); i++) {
            inputs.add(inputItems.getStackInSlot(i).copy());
        }
        FluidStack fluid = inputFluidTank.getFluid().copy();
        return new SakuraMachineRecipeInput(machineType, activeMode, catalyst, inputs, fluid);
    }

    private void applyCustomRecipe(SakuraMachineRecipe recipe, int batch) {
        SakuraMachineMode mode = getActiveMode();
        if (mode == null) {
            return;
        }
        SakuraMachineRecipeInput input = buildRecipeInput(mode);
        int[] consumed = recipe.matchItemInputs(input.itemInputs());
        if (consumed == null) {
            return;
        }
        for (int i = 0; i < consumed.length; i++) {
            if (consumed[i] > 0) {
                inputItems.extractItem(i, consumed[i] * batch, false);
            }
        }
        recipe.fluidInput().ifPresent(req -> inputFluidTank.drain(req.amount() * batch, IFluidHandler.FluidAction.EXECUTE));
        List<ItemStack> scaledItems = scaleItemOutputs(recipe.copyItemOutputs(), batch);
        Optional<FluidStack> scaledFluid = recipe.fluidOutput().map(f -> f.copyWithAmount(f.getAmount() * batch));
        deliverOutputs(scaledItems, scaledFluid);
        syncToClients();
    }

    private static List<ItemStack> scaleItemOutputs(List<ItemStack> baseOutputs, int batch) {
        if (batch <= 1) {
            return baseOutputs;
        }
        List<ItemStack> scaled = new ArrayList<>(baseOutputs.size());
        for (ItemStack stack : baseOutputs) {
            if (!stack.isEmpty()) {
                scaled.add(stack.copyWithCount(stack.getCount() * batch));
            }
        }
        return scaled;
    }

    private boolean canFitOutputs(List<ItemStack> itemsToAdd, Optional<FluidStack> fluidToAdd) {
        IGrid grid = upgradeStats.hasAeOutput() ? mainNode.getGrid() : null;
        MEStorage aeStorage = (grid != null && grid.getEnergyService().isNetworkPowered())
                ? grid.getStorageService().getInventory()
                : null;

        if (fluidToAdd.isPresent()) {
            FluidStack fluid = fluidToAdd.get();
            int remainingFluid = fluid.getAmount();
            if (aeStorage != null) {
                AEFluidKey key = AEFluidKey.of(fluid);
                if (key != null) {
                    long sim = aeStorage.insert(key, remainingFluid, Actionable.SIMULATE, actionSource);
                    remainingFluid -= (int) Math.min(remainingFluid, sim);
                }
            }
            if (remainingFluid > 0) {
                if (!machineType.hasFluidOutput()) {
                    return false;
                }
                int filled = outputFluidTank.fill(fluid.copyWithAmount(remainingFluid), IFluidHandler.FluidAction.SIMULATE);
                if (filled < remainingFluid) {
                    return false;
                }
            }
        }

        if (itemsToAdd.isEmpty()) {
            return true;
        }

        int slotLimit = upgradeStats.itemInputLimit();
        List<ItemStack> simulated = new ArrayList<>(outputItems.getSlots());
        for (int i = 0; i < outputItems.getSlots(); i++) {
            simulated.add(outputItems.getStackInSlot(i).copy());
        }

        for (ItemStack toInsert : itemsToAdd) {
            if (toInsert.isEmpty()) {
                continue;
            }
            int remaining = toInsert.getCount();
            if (aeStorage != null) {
                AEItemKey key = AEItemKey.of(toInsert);
                if (key != null) {
                    long sim = aeStorage.insert(key, remaining, Actionable.SIMULATE, actionSource);
                    remaining -= (int) Math.min(remaining, sim);
                }
            }
            if (remaining <= 0) {
                continue;
            }
            int maxStack = toInsert.getMaxStackSize() == 1 ? 1 : slotLimit;
            for (ItemStack slotStack : simulated) {
                if (!slotStack.isEmpty() && ItemStack.isSameItemSameComponents(slotStack, toInsert)) {
                    int space = maxStack - slotStack.getCount();
                    if (space > 0) {
                        int move = Math.min(remaining, space);
                        slotStack.grow(move);
                        remaining -= move;
                        if (remaining <= 0) {
                            break;
                        }
                    }
                }
            }
            for (int i = 0; i < simulated.size() && remaining > 0; i++) {
                if (simulated.get(i).isEmpty()) {
                    int move = Math.min(remaining, maxStack);
                    simulated.set(i, toInsert.copyWithCount(move));
                    remaining -= move;
                }
            }
            if (remaining > 0) {
                return false;
            }
        }
        return true;
    }

    private void deliverOutputs(List<ItemStack> itemsToAdd, Optional<FluidStack> fluidToAdd) {
        IGrid grid = upgradeStats.hasAeOutput() ? mainNode.getGrid() : null;
        MEStorage aeStorage = (grid != null && grid.getEnergyService().isNetworkPowered())
                ? grid.getStorageService().getInventory()
                : null;

        for (ItemStack stack : itemsToAdd) {
            if (stack.isEmpty()) {
                continue;
            }
            int remainingCount = stack.getCount();
            if (aeStorage != null) {
                AEItemKey key = AEItemKey.of(stack);
                if (key != null) {
                    long inserted = aeStorage.insert(key, remainingCount, Actionable.MODULATE, actionSource);
                    remainingCount -= (int) Math.min(remainingCount, inserted);
                }
            }
            if (remainingCount > 0) {
                ItemStack remaining = stack.copyWithCount(remainingCount);
                for (int i = 0; i < outputItems.getSlots() && !remaining.isEmpty(); i++) {
                    remaining = outputItems.insertItem(i, remaining, false);
                }
            }
        }

        if (fluidToAdd.isPresent()) {
            FluidStack fluid = fluidToAdd.get();
            int remainingAmt = fluid.getAmount();
            if (aeStorage != null) {
                AEFluidKey key = AEFluidKey.of(fluid);
                if (key != null) {
                    long inserted = aeStorage.insert(key, remainingAmt, Actionable.MODULATE, actionSource);
                    remainingAmt -= (int) Math.min(remainingAmt, inserted);
                }
            }
            if (remainingAmt > 0 && machineType.hasFluidOutput()) {
                outputFluidTank.fill(fluid.copyWithAmount(remainingAmt), IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    // ==================== Accessors & Drops ====================

    public SakuraMachineType getMachineType() {
        return machineType;
    }

    @Nullable
    public SakuraMachineMode getActiveMode() {
        return machineType.resolveMode(functionSlot.getStackInSlot(0));
    }

    public ItemStack getFunctionItem() {
        return functionSlot.getStackInSlot(0);
    }

    public int getProgress() {
        return progress;
    }

    public int getMaxProgress() {
        return maxProgress;
    }

    public long getStoredEnergy() {
        return storedEnergy;
    }

    public long getMaxEnergy() {
        return maxEnergy;
    }

    public String getActiveRecipeCategoryKey() {
        return isWorking ? activeRecipeCategoryKey : "";
    }

    private String resolveActiveCategoryKey(@Nullable SakuraMachineMode mode) {
        if (mode == null) {
            return "";
        }
        Item fn = functionSlot.getStackInSlot(0).getItem();
        if (machineType == SakuraMachineType.SAKURA_POLYMERIZER && fn == ModItems.PROCESSOR_MODULE.get()) {
            return "gui.sakuramemorial.jade.cat_processor";
        }
        return mode.getTranslationKey();
    }

    public ItemStackHandler getFunctionSlot() {
        return functionSlot;
    }

    public ItemStackHandler getUpgradeItems() {
        return upgradeItems;
    }

    public MachineUpgradeStats getUpgradeStats() {
        return upgradeStats;
    }

    public ItemStackHandler getInputItems() {
        return inputItems;
    }

    public ItemStackHandler getCatalystItems() {
        return catalystItems;
    }

    public ItemStackHandler getOutputItems() {
        return outputItems;
    }

    public FluidTank getInputFluidTank() {
        return inputFluidTank;
    }

    public FluidTank getInputFluidTank2() {
        return inputFluidTank2;
    }

    public FluidTank getOutputFluidTank() {
        return outputFluidTank;
    }

    public FluidTank getOutputFluidTank2() {
        return outputFluidTank2;
    }

    @Nullable
    public IPhasorChemicalHandler getChemicalHandler() {
        return chemicalHandler;
    }

    @Nullable
    public IItemHandler getExternalItemHandler(@Nullable Direction side) {
        if (side == null) {
            return externalItemHandler;
        }
        return switch (getSideMode(side)) {
            case NONE -> null;
            case INPUT -> inputOnlyItemHandler;
            case OUTPUT -> outputOnlyItemHandler;
            case BOTH -> externalItemHandler;
        };
    }

    @Nullable
    public IFluidHandler getExternalFluidHandler(@Nullable Direction side) {
        if (!machineType.hasFluidInput() && !machineType.hasFluidOutput()) {
            return null;
        }
        if (side == null) {
            return externalFluidHandler;
        }
        return switch (getSideMode(side)) {
            case NONE -> null;
            case INPUT -> inputOnlyFluidHandler;
            case OUTPUT -> outputOnlyFluidHandler;
            case BOTH -> externalFluidHandler;
        };
    }

    public IEnergyStorage getEnergyStorage() {
        return forgeEnergyAdapter;
    }

    public void dropContents() {
        if (level == null || level.isClientSide) {
            return;
        }
        // Trigger native Mekanism radiation leak if any radioactive chemical remains in internal tanks
        if (chemicalHandler != null) {
            PhasorChemicalBridge.dumpRadiation(level, worldPosition, chemicalHandler);
        }
        NonNullList<ItemStack> drops = NonNullList.create();
        collectDrops(functionSlot, drops);
        collectDrops(upgradeItems, drops);
        collectDrops(inputItems, drops);
        collectDrops(catalystItems, drops);
        collectDrops(outputItems, drops);
        SimpleContainer container = new SimpleContainer(drops.size());
        for (int i = 0; i < drops.size(); i++) {
            container.setItem(i, drops.get(i));
        }
        Containers.dropContents(level, worldPosition, container);
    }

    private static void collectDrops(IItemHandlerModifiable handler, NonNullList<ItemStack> drops) {
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack stack = handler.getStackInSlot(i);
            if (!stack.isEmpty()) {
                int remaining = stack.getCount();
                int max = Math.max(1, stack.getMaxStackSize());
                while (remaining > 0) {
                    int chunk = Math.min(remaining, max);
                    drops.add(stack.copyWithCount(chunk));
                    remaining -= chunk;
                }
            }
        }
    }

    // ==================== NBT & Sync ====================

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        tag.put("FunctionSlot", functionSlot.serializeNBT(registries));
        tag.put("UpgradeItems", upgradeItems.serializeNBT(registries));
        tag.put("InputItems", inputItems.serializeNBT(registries));
        if (machineType.hasCatalystSlot()) {
            tag.put("CatalystItems", catalystItems.serializeNBT(registries));
        }
        tag.put("OutputItems", outputItems.serializeNBT(registries));
        if (machineType.hasFluidInput()) {
            CompoundTag fluidInTag = new CompoundTag();
            inputFluidTank.writeToNBT(registries, fluidInTag);
            tag.put("InputFluid", fluidInTag);
        }
        if (machineType.hasDualFluidTanks()) {
            CompoundTag fluidInTag2 = new CompoundTag();
            inputFluidTank2.writeToNBT(registries, fluidInTag2);
            tag.put("InputFluid2", fluidInTag2);
        }
        if (machineType.hasFluidOutput()) {
            CompoundTag fluidOutTag = new CompoundTag();
            outputFluidTank.writeToNBT(registries, fluidOutTag);
            tag.put("OutputFluid", fluidOutTag);
        }
        if (machineType.hasDualFluidTanks()) {
            CompoundTag fluidOutTag2 = new CompoundTag();
            outputFluidTank2.writeToNBT(registries, fluidOutTag2);
            tag.put("OutputFluid2", fluidOutTag2);
        }
        if (chemicalHandler != null) {
            chemicalHandler.saveToNbt(tag, registries);
        }
        tag.putLong("StoredEnergy", storedEnergy);
        tag.putLong("MaxEnergy", maxEnergy);
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putBoolean("IsWorking", isWorking);
        if (!activeRecipeCategoryKey.isEmpty()) {
            tag.putString("ActiveCategoryKey", activeRecipeCategoryKey);
        }
        tag.putBoolean("AutoInput", autoInput);
        tag.putBoolean("AutoOutput", autoOutput);
        if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
            tag.putInt("GenBurnTicks", genBurnTicks);
            tag.putInt("GenMaxBurnTicks", genMaxBurnTicks);
            tag.putInt("GenActiveParallel", genActiveParallel);
            tag.putLong("GenBonusAePerTick", genBonusAePerTick);
            tag.putLong("GenCurrentTotalAe", genCurrentTotalAePerTick);
        }
        byte[] sideBytes = new byte[6];
        for (int i = 0; i < 6; i++) {
            sideBytes[i] = (byte) sideModes[i].getId();
        }
        tag.putByteArray("SideIo", sideBytes);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        if (tag.contains("UpgradeItems", Tag.TAG_COMPOUND)) {
            upgradeItems.deserializeNBT(registries, tag.getCompound("UpgradeItems"));
        }
        recalculateUpgrades(false);
        if (tag.contains("FunctionSlot", Tag.TAG_COMPOUND)) {
            functionSlot.deserializeNBT(registries, tag.getCompound("FunctionSlot"));
        }
        if (tag.contains("InputItems", Tag.TAG_COMPOUND)) {
            inputItems.deserializeNBT(registries, tag.getCompound("InputItems"));
        }
        if (machineType.hasCatalystSlot() && tag.contains("CatalystItems", Tag.TAG_COMPOUND)) {
            catalystItems.deserializeNBT(registries, tag.getCompound("CatalystItems"));
        }
        if (tag.contains("OutputItems", Tag.TAG_COMPOUND)) {
            outputItems.deserializeNBT(registries, tag.getCompound("OutputItems"));
        }
        if (machineType.hasFluidInput() && tag.contains("InputFluid", Tag.TAG_COMPOUND)) {
            inputFluidTank.readFromNBT(registries, tag.getCompound("InputFluid"));
        }
        if (machineType.hasDualFluidTanks() && tag.contains("InputFluid2", Tag.TAG_COMPOUND)) {
            inputFluidTank2.readFromNBT(registries, tag.getCompound("InputFluid2"));
        }
        if (machineType.hasFluidOutput() && tag.contains("OutputFluid", Tag.TAG_COMPOUND)) {
            outputFluidTank.readFromNBT(registries, tag.getCompound("OutputFluid"));
        }
        if (machineType.hasDualFluidTanks() && tag.contains("OutputFluid2", Tag.TAG_COMPOUND)) {
            outputFluidTank2.readFromNBT(registries, tag.getCompound("OutputFluid2"));
        }
        if (chemicalHandler != null) {
            chemicalHandler.loadFromNbt(tag, registries);
        }
        this.storedEnergy = Math.max(0L, tag.getLong("StoredEnergy"));
        this.maxEnergy = Math.max(upgradeStats.energyCapacity(), tag.getLong("MaxEnergy"));
        this.progress = Math.max(0, tag.getInt("Progress"));
        this.maxProgress = Math.max(0, tag.getInt("MaxProgress"));
        this.isWorking = tag.getBoolean("IsWorking");
        if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
            this.genBurnTicks = Math.max(0, tag.getInt("GenBurnTicks"));
            this.genMaxBurnTicks = Math.max(0, tag.getInt("GenMaxBurnTicks"));
            this.genActiveParallel = Math.max(0, tag.getInt("GenActiveParallel"));
            this.genBonusAePerTick = Math.max(0L, tag.getLong("GenBonusAePerTick"));
            this.genCurrentTotalAePerTick = Math.max(100L, tag.getLong("GenCurrentTotalAe"));
        }
        this.activeRecipeCategoryKey = tag.contains("ActiveCategoryKey", Tag.TAG_STRING)
                ? tag.getString("ActiveCategoryKey")
                : "";
        this.autoInput = tag.getBoolean("AutoInput");
        this.autoOutput = tag.getBoolean("AutoOutput");
        if (tag.contains("SideIo", Tag.TAG_BYTE_ARRAY)) {
            byte[] sideBytes = tag.getByteArray("SideIo");
            for (int i = 0; i < 6; i++) {
                this.sideModes[i] = i < sideBytes.length ? SideIoMode.byId(sideBytes[i]) : SideIoMode.NONE;
            }
        } else {
            for (int i = 0; i < 6; i++) {
                this.sideModes[i] = SideIoMode.NONE;
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            loadAdditional(tag, lookupProvider);
        }
    }

    // ==================== MenuProvider ====================

    @Override
    public Component getDisplayName() {
        return machineType.getDisplayName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new SakuraMachineMenu(containerId, playerInventory, this);
    }

    // ==================== Capability Wrappers ====================

    /**
     * Custom ItemStackHandler that bypasses Minecraft 1.21.1's ItemStack.CODEC [1..99] count cap
     * by storing the true count in "RealCount" and serializing a count-1 template in "Item".
     * Remains backwards-compatible with legacy NBT entries that lack the "Item" sub-tag.
     */
    private static class LargeStackItemHandler extends ItemStackHandler {
        private final int fixedSize;

        LargeStackItemHandler(int size) {
            super(size);
            this.fixedSize = size;
        }

        @Override
        public CompoundTag serializeNBT(HolderLookup.Provider provider) {
            ListTag nbtTagList = new ListTag();
            for (int i = 0; i < stacks.size(); i++) {
                ItemStack stack = stacks.get(i);
                if (!stack.isEmpty() && stack.getCount() > 0) {
                    try {
                        CompoundTag itemTag = new CompoundTag();
                        itemTag.putInt("Slot", i);
                        itemTag.putInt("RealCount", stack.getCount());
                        itemTag.put("Item", stack.copyWithCount(1).save(provider));
                        nbtTagList.add(itemTag);
                    } catch (Throwable ignored) {
                    }
                }
            }
            CompoundTag nbt = new CompoundTag();
            nbt.put("Items", nbtTagList);
            nbt.putInt("Size", fixedSize);
            return nbt;
        }

        @Override
        public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
            setSize(fixedSize);
            for (int i = 0; i < stacks.size(); i++) {
                stacks.set(i, ItemStack.EMPTY);
            }
            ListTag tagList = nbt.getList("Items", Tag.TAG_COMPOUND);
            for (int i = 0; i < tagList.size(); i++) {
                CompoundTag itemTag = tagList.getCompound(i);
                int slot = itemTag.getInt("Slot");
                if (slot >= 0 && slot < stacks.size()) {
                    try {
                        if (itemTag.contains("Item", Tag.TAG_COMPOUND)) {
                            ItemStack.parse(provider, itemTag.getCompound("Item")).ifPresent(stack -> {
                                int realCount = itemTag.getInt("RealCount");
                                if (realCount > 0) {
                                    stack.setCount(realCount);
                                }
                                stacks.set(slot, stack);
                            });
                        } else {
                            ItemStack.parse(provider, itemTag).ifPresent(stack -> stacks.set(slot, stack));
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
            onLoad();
        }
    }

    private record ResolvedTask(double baseEnergy, int baseDuration, int batchCount, Runnable action) {
        void complete() {
            action.run();
        }
    }

    private class ExternalItemHandler implements IItemHandler {
        private final int inCount = inputItems.getSlots();
        private final int outCount = outputItems.getSlots();
        private final boolean allowInput;
        private final boolean allowOutput;

        ExternalItemHandler(boolean allowInput, boolean allowOutput) {
            this.allowInput = allowInput;
            this.allowOutput = allowOutput;
        }

        @Override
        public int getSlots() {
            return inCount + outCount;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot < inCount) {
                return inputItems.getStackInSlot(slot);
            }
            return outputItems.getStackInSlot(slot - inCount);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (allowInput && slot < inCount) {
                if (machineType == SakuraMachineType.OMNI_GALVANIZER && !isChargeableAndNotFull(stack)) {
                    return stack;
                }
                return inputItems.insertItem(slot, stack, simulate);
            }
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (machineType == SakuraMachineType.OMNI_GALVANIZER) {
                if (allowOutput && slot < inCount) {
                    ItemStack st = inputItems.getStackInSlot(slot);
                    if (isChargeableAndFull(st)) {
                        return inputItems.extractItem(slot, amount, simulate);
                    }
                }
                return ItemStack.EMPTY;
            }
            if (allowOutput && slot >= inCount) {
                return outputItems.extractItem(slot - inCount, amount, simulate);
            }
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return upgradeStats.itemInputLimit();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (!allowInput || slot >= inCount) {
                return false;
            }
            if (machineType == SakuraMachineType.OMNI_GALVANIZER) {
                return isChargeableAndNotFull(stack);
            }
            if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                return com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedSolidFuel(stack);
            }
            return true;
        }
    }

    private class ExternalFluidHandler implements IFluidHandler {
        private final boolean allowInput;
        private final boolean allowOutput;

        ExternalFluidHandler(boolean allowInput, boolean allowOutput) {
            this.allowInput = allowInput;
            this.allowOutput = allowOutput;
        }

        @Override
        public int getTanks() {
            if (machineType.hasDualFluidTanks()) {
                return 4;
            }
            return (machineType.hasFluidInput() ? 1 : 0) + (machineType.hasFluidOutput() ? 1 : 0);
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            if (machineType.hasDualFluidTanks()) {
                return switch (tank) {
                    case 0 -> inputFluidTank.getFluid();
                    case 1 -> inputFluidTank2.getFluid();
                    case 2 -> outputFluidTank.getFluid();
                    case 3 -> outputFluidTank2.getFluid();
                    default -> FluidStack.EMPTY;
                };
            }
            if (machineType.hasFluidInput() && tank == 0) {
                return inputFluidTank.getFluid();
            }
            return outputFluidTank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return getEffectiveFluidCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            if (!allowInput || !machineType.hasFluidInput() || stack.isEmpty()) {
                return false;
            }
            if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                return tank == 0 && com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedFluidFuel(stack);
            }
            if (machineType.hasDualFluidTanks()) {
                if (tank == 0) {
                    return inputFluidTank2.isEmpty() || !FluidStack.isSameFluidSameComponents(inputFluidTank2.getFluid(), stack);
                }
                if (tank == 1) {
                    return inputFluidTank.isEmpty() || !FluidStack.isSameFluidSameComponents(inputFluidTank.getFluid(), stack);
                }
                return false;
            }
            return tank == 0;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!allowInput || !machineType.hasFluidInput() || resource.isEmpty()) {
                return 0;
            }
            if (machineType == SakuraMachineType.SAKURA_GENERATOR
                    && !com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedFluidFuel(resource)) {
                return 0;
            }
            if (machineType.hasDualFluidTanks()) {
                // Anti-duplicate: route strictly to matching tank if already present, never duplicate across Tank 1 & 2
                if (!inputFluidTank.isEmpty() && FluidStack.isSameFluidSameComponents(inputFluidTank.getFluid(), resource)) {
                    return inputFluidTank.fill(resource, action);
                }
                if (!inputFluidTank2.isEmpty() && FluidStack.isSameFluidSameComponents(inputFluidTank2.getFluid(), resource)) {
                    return inputFluidTank2.fill(resource, action);
                }
                if (inputFluidTank.isEmpty()) {
                    return inputFluidTank.fill(resource, action);
                }
                if (inputFluidTank2.isEmpty()) {
                    return inputFluidTank2.fill(resource, action);
                }
                return 0;
            }
            return inputFluidTank.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (!allowOutput || !machineType.hasFluidOutput() || resource.isEmpty()) {
                return FluidStack.EMPTY;
            }
            FluidStack d1 = outputFluidTank.drain(resource, action);
            if (!d1.isEmpty() || !machineType.hasDualFluidTanks()) {
                return d1;
            }
            return outputFluidTank2.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (!allowOutput || !machineType.hasFluidOutput() || maxDrain <= 0) {
                return FluidStack.EMPTY;
            }
            FluidStack d1 = outputFluidTank.drain(maxDrain, action);
            if (!d1.isEmpty() || !machineType.hasDualFluidTanks()) {
                return d1;
            }
            return outputFluidTank2.drain(maxDrain, action);
        }
    }

    private class ForgeEnergyBridge implements IEnergyStorage {
        private static final int FE_PER_AE = 2;

        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                return 0;
            }
            long spaceAe = Math.max(0L, maxEnergy - storedEnergy);
            long maxRateFe = upgradeStats.maxEnergyIo() * FE_PER_AE;
            long spaceFe = Math.min(Integer.MAX_VALUE, spaceAe * FE_PER_AE);
            int acceptedFe = (int) Math.min(toReceive, Math.min(spaceFe, maxRateFe));
            if (!simulate && acceptedFe > 0) {
                storedEnergy = Math.min(maxEnergy, storedEnergy + (acceptedFe / FE_PER_AE));
                setChanged();
                wakeTicking();
            }
            return acceptedFe;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            if (machineType == SakuraMachineType.SAKURA_GENERATOR && toExtract > 0 && storedEnergy > 0L) {
                long maxRateFe = Math.max(upgradeStats.maxEnergyIo(), Math.max(100L, genCurrentTotalAePerTick)) * FE_PER_AE;
                long availFe = Math.min(Integer.MAX_VALUE, storedEnergy * FE_PER_AE);
                int extractedFe = (int) Math.min(toExtract, Math.min(availFe, maxRateFe));
                if (!simulate && extractedFe > 0) {
                    storedEnergy = Math.max(0L, storedEnergy - (extractedFe / FE_PER_AE));
                    setChanged();
                }
                return extractedFe;
            }
            return 0;
        }

        @Override
        public int getEnergyStored() {
            return (int) Math.min(Integer.MAX_VALUE, storedEnergy * FE_PER_AE);
        }

        @Override
        public int getMaxEnergyStored() {
            return (int) Math.min(Integer.MAX_VALUE, maxEnergy * FE_PER_AE);
        }

        @Override
        public boolean canExtract() {
            return machineType == SakuraMachineType.SAKURA_GENERATOR;
        }

        @Override
        public boolean canReceive() {
            return machineType != SakuraMachineType.SAKURA_GENERATOR;
        }
    }
}
