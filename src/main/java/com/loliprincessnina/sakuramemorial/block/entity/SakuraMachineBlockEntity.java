package com.loliprincessnina.sakuramemorial.block.entity;

import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.config.AccessRestriction;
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
import appeng.api.stacks.GenericStack;
import appeng.api.storage.MEStorage;
import appeng.api.util.AECableType;
import com.loliprincessnina.sakuramemorial.block.SakuraMachineBlock;
import com.loliprincessnina.sakuramemorial.compat.ae2.Ae2RecipeCompat;
import com.loliprincessnina.sakuramemorial.compat.external.SoftModRecipeBridge;
import com.loliprincessnina.sakuramemorial.compat.mekanism.DreamweaverChemicalBridge;
import com.loliprincessnina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler;
import com.loliprincessnina.sakuramemorial.compat.mekanism.MekanismRecipeBridge;
import com.loliprincessnina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.loliprincessnina.sakuramemorial.machine.MachineUpgradeStats;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineMode;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.loliprincessnina.sakuramemorial.machine.SideIoMode;
import com.loliprincessnina.sakuramemorial.menu.SakuraMachineMenu;
import com.loliprincessnina.sakuramemorial.recipe.CrystalGrowthRegistry;
import com.loliprincessnina.sakuramemorial.recipe.DreamweaverRecipeMatcher;
import com.loliprincessnina.sakuramemorial.recipe.MachineDynamicMatch;
import com.loliprincessnina.sakuramemorial.recipe.ModRecipes;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMachineRecipe;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMachineRecipeInput;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMixerRecipeHelper;
import com.loliprincessnina.sakuramemorial.recipe.VanillaPackingRecipeHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
 * - Long-precision AE energy storage (up to 256M AE; up to 2E AE with Draconic module + Ultimate Energy Card on Sakura Fusion Core)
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
    private final ItemStackHandler dreamweaverSpecialSlots;
    private final ItemStackHandler batterySlot;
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
    @Nullable
    private final DistinctGenericKeyInv inputGenericKeys;
    @Nullable
    private final DistinctGenericKeyInv outputGenericKeys;
    @Nullable
    private final GenericInternalInventory externalGenericKeyHandler;
    @Nullable
    private final GenericInternalInventory inputOnlyGenericKeyHandler;
    @Nullable
    private final GenericInternalInventory outputOnlyGenericKeyHandler;

    private final IItemHandler externalItemHandler;
    private final IItemHandler inputOnlyItemHandler;
    private final IItemHandler outputOnlyItemHandler;
    private final IFluidHandler externalFluidHandler;
    private final IFluidHandler inputOnlyFluidHandler;
    private final IFluidHandler outputOnlyFluidHandler;
    private final IEnergyStorage forgeEnergyAdapter;

    private boolean autoInput = false;
    private boolean autoOutput = false;
    private boolean aeExportFirst = true;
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
    private boolean clientGridPowered = false;
    private boolean balancingMixerSlots = false;

    // Sakura Generator runtime state (persisted in NBT to prevent fuel removal exploits)
    private int genBurnTicks = 0;
    private int genMaxBurnTicks = 0;
    private int genActiveParallel = 0;
    private long genBonusAePerTick = 0L;
    private long genCurrentTotalAePerTick = 100L;

    // Task 5: Sakura Collapsor cumulative singularity compression buffer (persisted in NBT for >64 large counts)
    @Nullable
    private net.minecraft.resources.ResourceLocation singularityRecipeId = null;
    private long singularityAccumulated = 0L;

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
                case 10 -> clientGridPowered = value != 0;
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
                if (machineType == SakuraMachineType.SAKURA_FUSION_CORE) {
                    recalculateUpgrades(true);
                }
                onInventoryChanged();
                syncToClients();
            }
        };

        this.batterySlot = new LargeStackItemHandler(machineType.hasBatterySlot() ? 1 : 0) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return machineType.hasBatterySlot() && isBatterySlotAllowed(machineType, stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                onInventoryChanged();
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
                if (machineType == SakuraMachineType.SAKURA_MIXER && slot >= SakuraMixerRecipeHelper.BOTTLE_SLOT_START) {
                    return getMixerBottleStackLimit(stack);
                }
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
                if (machineType == SakuraMachineType.SAKURA_MIXER) {
                    if (slot == SakuraMixerRecipeHelper.REAGENT_SLOT) {
                        return isMixerReagentValidForSlot(stack);
                    }
                    return isMixerBottleValidForSlot(stack);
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
                if (machineType == SakuraMachineType.SAKURA_MIXER) {
                    return getMixerBottleStackLimit(stack);
                }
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

        this.chemicalHandler = machineType.hasChemicalSlots()
                ? PhasorChemicalBridge.create(this::onFluidChanged)
                : null;
        this.dreamweaverSpecialSlots = machineType == SakuraMachineType.SAKURA_DREAMWEAVER
                ? new ItemStackHandler(2) {
                    @Override
                    public int getSlotLimit(int slot) {
                        return 1;
                    }

                    @Override
                    public boolean isItemValid(int slot, ItemStack stack) {
                        return isDreamweaverSpecialSlotValid(slot, stack);
                    }

                    @Override
                    protected void onContentsChanged(int slot) {
                        onInventoryChanged();
                    }
                }
                : new ItemStackHandler(0);
        if (machineType.hasGenericKeySlots()) {
            this.inputGenericKeys = new DistinctGenericKeyInv(this::onFluidChanged, this::getGenericKeyCapacity);
            this.outputGenericKeys = new DistinctGenericKeyInv(this::onFluidChanged, this::getGenericKeyCapacity);
            this.externalGenericKeyHandler = new DistinctGenericKeyInv.SidedView(inputGenericKeys, outputGenericKeys, true, true);
            this.inputOnlyGenericKeyHandler = new DistinctGenericKeyInv.SidedView(inputGenericKeys, outputGenericKeys, true, false);
            this.outputOnlyGenericKeyHandler = new DistinctGenericKeyInv.SidedView(inputGenericKeys, outputGenericKeys, false, true);
        } else {
            this.inputGenericKeys = null;
            this.outputGenericKeys = null;
            this.externalGenericKeyHandler = null;
            this.inputOnlyGenericKeyHandler = null;
            this.outputOnlyGenericKeyHandler = null;
        }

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
            public boolean isFluidValid(FluidStack stack) {
                if (machineType == SakuraMachineType.SAKURA_MIXER) {
                    return !stack.isEmpty() && stack.getFluid() == net.minecraft.world.level.material.Fluids.WATER;
                }
                return super.isFluidValid(stack);
            }

            @Override
            protected void onContentsChanged() {
                onFluidChanged();
            }
        };
    }

    public boolean isMixerReagentValidForSlot(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return level == null || SakuraMixerRecipeHelper.isReagentInput(level, stack);
    }

    public boolean isMixerBottleValidForSlot(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (level != null && !SakuraMixerRecipeHelper.isBottleInput(level, stack)) {
            return false;
        }
        for (int s = SakuraMixerRecipeHelper.BOTTLE_SLOT_START;
             s < SakuraMixerRecipeHelper.BOTTLE_SLOT_START + SakuraMixerRecipeHelper.BOTTLE_SLOT_COUNT; s++) {
            ItemStack existing = inputItems.getStackInSlot(s);
            if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, stack)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the effective stack limit for Sakura Mixer bottle input & potion output slots.
     * When a Capacity Card is installed (itemInputLimit > BASE_ITEM_INPUT_LIMIT), even maxStackSize==1
     * potions/bottles scale up to the Capacity Card limit.
     */
    public int getMixerBottleStackLimit(ItemStack stack) {
        int limit = upgradeStats.itemInputLimit();
        if (stack.getMaxStackSize() == 1) {
            return limit > MachineUpgradeStats.BASE_ITEM_INPUT_LIMIT ? limit : 1;
        }
        return limit;
    }

    public void rebalanceMixerBottleSlots() {
        if (machineType != SakuraMachineType.SAKURA_MIXER || balancingMixerSlots || inputItems.getSlots() < 4) {
            return;
        }
        balancingMixerSlots = true;
        try {
            ItemStack template = ItemStack.EMPTY;
            int total = 0;
            for (int s = 1; s <= 3; s++) {
                ItemStack st = inputItems.getStackInSlot(s);
                if (!st.isEmpty()) {
                    if (template.isEmpty()) {
                        template = st.copyWithCount(1);
                    } else if (!ItemStack.isSameItemSameComponents(template, st)) {
                        return;
                    }
                    total += st.getCount();
                }
            }
            if (template.isEmpty() || total <= 0) {
                return;
            }
            int limit = getMixerBottleStackLimit(template);
            int base = total / 3;
            int rem = total % 3;
            int c1 = Math.min(limit, base + (rem > 0 ? 1 : 0));
            int c2 = Math.min(limit, base + (rem > 1 ? 1 : 0));
            int c3 = Math.min(limit, base);
            inputItems.setStackInSlot(1, c1 > 0 ? template.copyWithCount(c1) : ItemStack.EMPTY);
            inputItems.setStackInSlot(2, c2 > 0 ? template.copyWithCount(c2) : ItemStack.EMPTY);
            inputItems.setStackInSlot(3, c3 > 0 ? template.copyWithCount(c3) : ItemStack.EMPTY);
            onInventoryChanged();
        } finally {
            balancingMixerSlots = false;
        }
    }

    public ItemStack insertMixerBottleBalanced(ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !isMixerBottleValidForSlot(stack) || inputItems.getSlots() < 4) {
            return stack;
        }
        int limit = getMixerBottleStackLimit(stack);
        int c1 = inputItems.getStackInSlot(1).getCount();
        int c2 = inputItems.getStackInSlot(2).getCount();
        int c3 = inputItems.getStackInSlot(3).getCount();
        int freeSpace = Math.max(0, limit - c1) + Math.max(0, limit - c2) + Math.max(0, limit - c3);
        int toInsert = Math.min(stack.getCount(), freeSpace);
        if (toInsert <= 0) {
            return stack;
        }
        if (!simulate) {
            balancingMixerSlots = true;
            try {
                int total = c1 + c2 + c3 + toInsert;
                int base = total / 3;
                int rem = total % 3;
                int n1 = Math.min(limit, base + (rem > 0 ? 1 : 0));
                int n2 = Math.min(limit, base + (rem > 1 ? 1 : 0));
                int n3 = Math.min(limit, base);
                ItemStack template = stack.copyWithCount(1);
                inputItems.setStackInSlot(1, n1 > 0 ? template.copyWithCount(n1) : ItemStack.EMPTY);
                inputItems.setStackInSlot(2, n2 > 0 ? template.copyWithCount(n2) : ItemStack.EMPTY);
                inputItems.setStackInSlot(3, n3 > 0 ? template.copyWithCount(n3) : ItemStack.EMPTY);
                onInventoryChanged();
            } finally {
                balancingMixerSlots = false;
            }
        }
        return toInsert >= stack.getCount()
                ? ItemStack.EMPTY
                : stack.copyWithCount(stack.getCount() - toInsert);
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
            if (machineType == SakuraMachineType.SAKURA_FUSION_CORE) {
                recalculateUpgrades(true);
            }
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

    /**
     * Draconic module tier (0..3) in the function slot of the Sakura Fusion Core, or -1.
     * Used for the Draconic + Ultimate Energy Card energy overdrive.
     */
    private int getDraconicEnergyModuleTier() {
        if (machineType != SakuraMachineType.SAKURA_FUSION_CORE || functionSlot == null || functionSlot.getSlots() == 0) {
            return -1;
        }
        return com.loliprincessnina.sakuramemorial.compat.external.DraconicEvolutionCompat
                .getMoldTier(functionSlot.getStackInSlot(0));
    }

    /**
     * Energy above the new (lower) capacity after a module / Ultimate Energy Card is removed:
     * first try to give it back to the connected ME network (even if currently unpowered so empty
     * energy cells can absorb it); anything the network cannot hold is voided
     * (the caller clamps storedEnergy to maxEnergy, so it never goes negative or overflows).
     */
    private void handleExcessEnergy(long excess) {
        if (excess <= 0L || level == null || level.isClientSide) {
            return;
        }
        try {
            IGrid grid = mainNode.getGrid();
            if (grid != null) {
                grid.getEnergyService().injectPower((double) excess, Actionable.MODULATE);
            }
        } catch (Throwable ignored) {
        }
    }

    private void recalculateUpgrades(boolean clampStored) {
        this.upgradeStats = MachineUpgradeStats.compute(upgradeItems, getDraconicEnergyModuleTier());
        this.maxEnergy = Math.max(DEFAULT_MAX_ENERGY, upgradeStats.energyCapacity());
        if (clampStored && this.storedEnergy > this.maxEnergy) {
            handleExcessEnergy(this.storedEnergy - this.maxEnergy);
            this.storedEnergy = this.maxEnergy;
        }
        if (this.storedEnergy < 0L) {
            this.storedEnergy = 0L;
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
            return clientGridPowered;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null) {
            return false;
        }
        return mainNode.isOnline() || grid.getEnergyService().isNetworkPowered();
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
        if (machineType.hasBatterySlot() && machineType != SakuraMachineType.SAKURA_GENERATOR) {
            pullBatterySlotPower(1);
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

    public boolean isAeExportFirst() {
        return aeExportFirst;
    }

    public void setAeExportFirst(boolean aeExportFirst) {
        if (this.aeExportFirst != aeExportFirst) {
            this.aeExportFirst = aeExportFirst;
            setChanged();
            wakeTicking();
            syncToClients();
        }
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
                    if (machineType == SakuraMachineType.SAKURA_MIXER && isMixerBottleValidForSlot(simExtract)) {
                        ItemStack remSim = insertMixerBottleBalanced(simExtract, true);
                        int accepted = simExtract.getCount() - remSim.getCount();
                        if (accepted <= 0) {
                            continue;
                        }
                        ItemStack actual = neighborInv.extractItem(slot, accepted, false);
                        if (!actual.isEmpty()) {
                            insertMixerBottleBalanced(actual, false);
                            remainingBudget -= actual.getCount();
                            moved = true;
                        }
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
            long maxPull = Math.min(missing, MachineUpgradeStats.saturatedMultiply(upgradeStats.maxEnergyIo(), Math.max(1L, ticks)));
            double extracted = energyService.extractAEPower((double) maxPull, Actionable.MODULATE, PowerMultiplier.CONFIG);
            if (extracted > 0.0) {
                storedEnergy = Math.min(maxEnergy, MachineUpgradeStats.saturatedAdd(storedEnergy, Math.round(extracted)));
                setChanged();
            }
        }
    }

    public static boolean isBatterySlotAllowed(SakuraMachineType type, ItemStack stack) {
        return type == SakuraMachineType.SAKURA_GENERATOR
                ? isChargeableBatteryItem(stack)
                : isBatteryItem(stack);
    }

    public static boolean isChargeableBatteryItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof IAEItemPowerStorage aeItem) {
            AccessRestriction flow = aeItem.getPowerFlow(stack);
            if (aeItem.getAEMaxPower(stack) > 0.0
                    && (flow == AccessRestriction.WRITE || flow == AccessRestriction.READ_WRITE)) {
                return true;
            }
        }
        IEnergyStorage feCap = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return feCap != null && feCap.canReceive() && feCap.getMaxEnergyStored() > 0;
    }

    public static boolean isBatteryItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof IAEItemPowerStorage aeItem) {
            AccessRestriction flow = aeItem.getPowerFlow(stack);
            if (aeItem.getAEMaxPower(stack) > 0.0
                    && (flow == AccessRestriction.READ || flow == AccessRestriction.READ_WRITE)) {
                return true;
            }
        }
        IEnergyStorage feCap = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return feCap != null && feCap.canExtract() && feCap.getMaxEnergyStored() > 0;
    }

    private void pullBatterySlotPower(int ticks) {
        if (!machineType.hasBatterySlot() || batterySlot.getSlots() == 0) {
            return;
        }
        long missing = maxEnergy - storedEnergy;
        if (missing <= 0L) {
            return;
        }
        ItemStack stack = batterySlot.getStackInSlot(0);
        if (stack.isEmpty()) {
            return;
        }
        long maxPullAe = Math.min(missing, MachineUpgradeStats.saturatedMultiply(upgradeStats.maxEnergyIo(), Math.max(1L, ticks)));
        if (maxPullAe <= 0L) {
            return;
        }
        if (stack.getItem() instanceof IAEItemPowerStorage aeItem) {
            AccessRestriction flow = aeItem.getPowerFlow(stack);
            if ((flow == AccessRestriction.READ || flow == AccessRestriction.READ_WRITE)
                    && aeItem.getAECurrentPower(stack) > 0.0) {
                double extracted = aeItem.extractAEPower(stack, (double) maxPullAe, Actionable.MODULATE);
                if (extracted > 0.0) {
                    long gained = Math.max(1L, Math.round(extracted));
                    storedEnergy = Math.min(maxEnergy, MachineUpgradeStats.saturatedAdd(storedEnergy, gained));
                    setChanged();
                    if (!isWorking) {
                        wakeTicking();
                    }
                    return;
                }
            }
        }
        IEnergyStorage feCap = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (feCap != null && feCap.canExtract() && feCap.getEnergyStored() >= 2) {
            long maxPullFeLong = Math.min(Integer.MAX_VALUE, MachineUpgradeStats.saturatedMultiply(maxPullAe, 2L));
            int maxPullFe = (int) Math.min(maxPullFeLong, feCap.getEnergyStored());
            int alignedRequest = (maxPullFe / 2) * 2;
            if (alignedRequest >= 2) {
                int simFe = feCap.extractEnergy(alignedRequest, true);
                int alignedFe = (simFe / 2) * 2;
                if (alignedFe >= 2) {
                    int extractedFe = feCap.extractEnergy(alignedFe, false);
                    long gainedAe = extractedFe / 2L;
                    if (gainedAe > 0L) {
                        storedEnergy = Math.min(maxEnergy, MachineUpgradeStats.saturatedAdd(storedEnergy, gainedAe));
                        setChanged();
                        if (!isWorking) {
                            wakeTicking();
                        }
                    }
                }
            }
        }
    }

    private void pushBatterySlotPower(int ticks) {
        if (batterySlot.getSlots() == 0 || storedEnergy <= 0L) {
            return;
        }
        ItemStack stack = batterySlot.getStackInSlot(0);
        if (stack.isEmpty()) {
            return;
        }
        long maxPushAe = Math.min(storedEnergy, MachineUpgradeStats.saturatedMultiply(upgradeStats.maxEnergyIo(), Math.max(1L, ticks)));
        if (maxPushAe <= 0L) {
            return;
        }
        if (stack.getItem() instanceof IAEItemPowerStorage aeItem) {
            AccessRestriction flow = aeItem.getPowerFlow(stack);
            if (flow == AccessRestriction.WRITE || flow == AccessRestriction.READ_WRITE) {
                double missing = aeItem.getAEMaxPower(stack) - aeItem.getAECurrentPower(stack);
                if (missing > 1e-4) {
                    double attempt = Math.min(missing, (double) maxPushAe);
                    double remainder = aeItem.injectAEPower(stack, attempt, Actionable.MODULATE);
                    double injected = attempt - remainder;
                    if (injected > 1e-4) {
                        long spent = Math.min(storedEnergy, Math.max(1L, Math.round(injected)));
                        storedEnergy -= spent;
                        setChanged();
                        return;
                    }
                }
            }
        }
        IEnergyStorage feCap = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (feCap != null && feCap.canReceive()) {
            int missingFe = feCap.getMaxEnergyStored() - feCap.getEnergyStored();
            if (missingFe >= 2) {
                long maxPushFeLong = Math.min(Integer.MAX_VALUE, MachineUpgradeStats.saturatedMultiply(maxPushAe, 2L));
                int maxPushFe = (int) Math.min(maxPushFeLong, missingFe);
                int alignedOffer = (maxPushFe / 2) * 2;
                if (alignedOffer >= 2) {
                    int simFe = feCap.receiveEnergy(alignedOffer, true);
                    int alignedFe = (simFe / 2) * 2;
                    if (alignedFe >= 2) {
                        int receivedFe = feCap.receiveEnergy(alignedFe, false);
                        long spentAe = Math.min(storedEnergy, receivedFe / 2L);
                        if (spentAe > 0L) {
                            storedEnergy -= spentAe;
                            setChanged();
                        }
                    }
                }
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
        if (!upgradeStats.hasAeOutput() || !aeExportFirst) {
            return;
        }
        exportItemsAndFluidToAe(outputItems, outputFluidTank, machineType.hasFluidOutput(), IPhasorChemicalHandler.OUTPUT_TANK);
        if (machineType.hasDualFluidTanks()) {
            exportItemsAndFluidToAe(outputItems, outputFluidTank2, true, IPhasorChemicalHandler.OUTPUT_TANK_2);
        }
        if (outputGenericKeys != null) {
            exportGenericKeysToAe(outputGenericKeys);
        }
    }

    private void exportGenericKeysToAe(DistinctGenericKeyInv inv) {
        IGrid grid = mainNode.getGrid();
        if (grid == null || !grid.getEnergyService().isNetworkPowered()) {
            return;
        }
        MEStorage storage = grid.getStorageService().getInventory();
        boolean changed = false;
        for (int i = 0; i < inv.size(); i++) {
            GenericStack stack = inv.getStack(i);
            if (stack == null || stack.amount() <= 0L) {
                continue;
            }
            long sim = storage.insert(stack.what(), stack.amount(), Actionable.SIMULATE, actionSource);
            if (sim > 0L) {
                long inserted = storage.insert(stack.what(), sim, Actionable.MODULATE, actionSource);
                if (inserted > 0L) {
                    inv.extract(i, stack.what(), inserted, Actionable.MODULATE);
                    changed = true;
                }
            }
        }
        if (changed) {
            setChanged();
            syncToClients();
        }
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
            if (inputGenericKeys != null) {
                exportGenericKeysToAe(inputGenericKeys);
            }
        } else {
            exportItemsAndFluidToAe(outputItems, outputFluidTank, machineType.hasFluidOutput(), IPhasorChemicalHandler.OUTPUT_TANK);
            if (machineType.hasDualFluidTanks()) {
                exportItemsAndFluidToAe(outputItems, outputFluidTank2, true, IPhasorChemicalHandler.OUTPUT_TANK_2);
            }
            if (outputGenericKeys != null) {
                exportGenericKeysToAe(outputGenericKeys);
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

    /**
     * Handles direct GUI click on a fluid or chemical tank while holding a container item on cursor.
     * - Left-click (isExtract = false): insert into tank (rejected on output tanks).
     * - Right-click (isExtract = true): extract from tank.
     * - Normal click: up to 1,000 mB (or 1 bucket/bottle). Shift-click: transfer as much as possible.
     */
    public void interactTankWithCarriedItem(
            net.minecraft.server.level.ServerPlayer player,
            AbstractContainerMenu menu,
            int tankKind,
            boolean isExtract,
            boolean isShift
    ) {
        if (level == null || level.isClientSide) {
            return;
        }
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) {
            return;
        }

        // Chemical tanks: 2 = input1, 3 = output1, 6 = input2, 7 = output2
        if (tankKind == 2 || tankKind == 3 || tankKind == 6 || tankKind == 7) {
            if (chemicalHandler == null) {
                return;
            }
            int chemTank = switch (tankKind) {
                case 2 -> IPhasorChemicalHandler.INPUT_TANK;
                case 3 -> IPhasorChemicalHandler.OUTPUT_TANK;
                case 6 -> IPhasorChemicalHandler.INPUT_TANK_2;
                case 7 -> IPhasorChemicalHandler.OUTPUT_TANK_2;
                default -> -1;
            };
            if (chemTank < 0) {
                return;
            }
            boolean isOutput = (tankKind == 3 || tankKind == 7);
            if (!machineType.hasDualChemicalTanks() && chemTank != IPhasorChemicalHandler.INPUT_TANK) {
                return;
            }
            PhasorChemicalBridge.interactChemicalTankWithCarriedItem(
                    chemicalHandler, chemTank, isOutput, machineType.hasDualChemicalTanks(),
                    player, menu, isExtract, isShift);
            return;
        }

        // Dreamweaver generic AEKey slots (100..107 input, 108..115 output): strictly chemical tank interaction only
        if (tankKind >= 100 && tankKind < 116 && machineType.hasGenericKeySlots()) {
            boolean isOutputKey = tankKind >= 108;
            int keySlot = isOutputKey ? (tankKind - 108) : (tankKind - 100);
            DistinctGenericKeyInv targetKeyInv = isOutputKey ? outputGenericKeys : inputGenericKeys;
            if (targetKeyInv != null) {
                DreamweaverChemicalBridge.interactWithCarriedChemicalTank(
                        targetKeyInv, keySlot, isOutputKey, player, menu, isExtract, isShift);
            }
            return;
        }

        // Fluid tanks: 0 = input1, 1 = output1, 4 = input2, 5 = output2
        boolean isOutput = (tankKind == 1 || tankKind == 5);
        if (isOutput && !isExtract) {
            // Output tanks strictly reject insertion
            return;
        }
        FluidTank targetTank = switch (tankKind) {
            case 0 -> machineType.hasFluidInput() ? inputFluidTank : null;
            case 1 -> machineType.hasFluidOutput() ? outputFluidTank : null;
            case 4 -> machineType.hasDualFluidTanks() ? inputFluidTank2 : null;
            case 5 -> machineType.hasDualFluidTanks() ? outputFluidTank2 : null;
            default -> null;
        };
        if (targetTank == null) {
            return;
        }

        if (!isExtract) {
            // LEFT-CLICK: Insert from carried item -> fluid tank
            FluidTank otherInputTank = machineType.hasDualFluidTanks()
                    ? (tankKind == 0 ? inputFluidTank2 : inputFluidTank)
                    : null;

            // 1. Water Bottle -> 250 mB Water + Glass Bottle
            if (carried.is(net.minecraft.world.item.Items.POTION)) {
                var contents = carried.get(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
                if (contents != null && contents.is(net.minecraft.world.item.alchemy.Potions.WATER)) {
                    FluidStack waterUnit = new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 250);
                    if (isFluidAllowedForInputTank(targetTank, otherInputTank, waterUnit)) {
                        int maxBottles = isShift ? carried.getCount() : Math.min(carried.getCount(), 4);
                        int space = targetTank.getCapacity() - targetTank.getFluidAmount();
                        int count = Math.min(maxBottles, space / 250);
                        if (count > 0) {
                            targetTank.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, count * 250),
                                    IFluidHandler.FluidAction.EXECUTE);
                            ItemStack emptyBottles = new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE, count);
                            carried.shrink(count);
                            if (carried.isEmpty()) {
                                menu.setCarried(emptyBottles);
                            } else {
                                player.getInventory().placeItemBackInInventory(emptyBottles);
                            }
                            onFluidChanged();
                        }
                    }
                    return;
                }
            }

            // 2. Fluid Bucket or any Fluid Container (Capabilities.FluidHandler.ITEM)
            int maxTransfer = isShift ? Integer.MAX_VALUE : 1000;
            int maxItems = isShift ? carried.getCount() : 1;
            boolean changed = false;
            for (int i = 0; i < maxItems && !carried.isEmpty(); i++) {
                int space = targetTank.getCapacity() - targetTank.getFluidAmount();
                if (space <= 0) {
                    break;
                }
                ItemStack single = carried.copyWithCount(1);
                var itemCap = single.getCapability(Capabilities.FluidHandler.ITEM);
                if (itemCap == null) {
                    break;
                }
                int req = Math.min(space, maxTransfer);
                FluidStack simDrain = itemCap.drain(req, IFluidHandler.FluidAction.SIMULATE);
                if (simDrain.isEmpty() || !isFluidAllowedForInputTank(targetTank, otherInputTank, simDrain)) {
                    break;
                }
                int simFill = targetTank.fill(simDrain, IFluidHandler.FluidAction.SIMULATE);
                if (simFill <= 0) {
                    break;
                }
                FluidStack actualDrain = itemCap.drain(simFill, IFluidHandler.FluidAction.EXECUTE);
                if (actualDrain.isEmpty()) {
                    break;
                }
                targetTank.fill(actualDrain, IFluidHandler.FluidAction.EXECUTE);
                ItemStack returned = itemCap.getContainer();
                changed = true;
                if (carried.getCount() == 1) {
                    menu.setCarried(returned);
                    carried = returned;
                    break;
                } else {
                    carried.shrink(1);
                    if (carried.isEmpty()) {
                        menu.setCarried(returned);
                    } else if (!returned.isEmpty()) {
                        player.getInventory().placeItemBackInInventory(returned);
                    }
                }
            }
            if (changed) {
                onFluidChanged();
            }
        } else {
            // RIGHT-CLICK: Extract from fluid tank -> carried item
            if (targetTank.isEmpty()) {
                return;
            }
            FluidStack tankFluid = targetTank.getFluid();

            // 1. Glass Bottle -> Water Bottle (250 mB) or modded bottle-fillable fluid
            if (carried.is(net.minecraft.world.item.Items.GLASS_BOTTLE)) {
                if (tankFluid.getFluid() == net.minecraft.world.level.material.Fluids.WATER
                        && targetTank.getFluidAmount() >= 250) {
                    int maxBottles = isShift ? carried.getCount() : 1;
                    int count = Math.min(maxBottles, targetTank.getFluidAmount() / 250);
                    if (count > 0) {
                        targetTank.drain(count * 250, IFluidHandler.FluidAction.EXECUTE);
                        carried.shrink(count);
                        for (int b = 0; b < count; b++) {
                            ItemStack wb = net.minecraft.world.item.alchemy.PotionContents.createItemStack(
                                    net.minecraft.world.item.Items.POTION, net.minecraft.world.item.alchemy.Potions.WATER);
                            if (carried.isEmpty() && count == 1) {
                                menu.setCarried(wb);
                            } else {
                                player.getInventory().placeItemBackInInventory(wb);
                            }
                        }
                        onFluidChanged();
                    }
                    return;
                }
                int maxOps = isShift ? carried.getCount() : 1;
                boolean changed = false;
                for (int i = 0; i < maxOps && !carried.isEmpty() && !targetTank.isEmpty(); i++) {
                    var res = net.neoforged.neoforge.fluids.FluidUtil.tryFillContainer(
                            new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE),
                            targetTank,
                            Math.min(1000, targetTank.getFluidAmount()),
                            player,
                            true);
                    if (!res.isSuccess() || res.getResult().isEmpty()) {
                        break;
                    }
                    changed = true;
                    carried.shrink(1);
                    if (carried.isEmpty() && maxOps == 1) {
                        menu.setCarried(res.getResult());
                    } else {
                        player.getInventory().placeItemBackInInventory(res.getResult());
                    }
                }
                if (changed) {
                    onFluidChanged();
                }
                return;
            }

            // 2. Empty Bucket -> Filled Bucket (1,000 mB each)
            if (carried.is(net.minecraft.world.item.Items.BUCKET)) {
                int maxBuckets = isShift ? Math.min(carried.getCount(), targetTank.getFluidAmount() / 1000) : 1;
                boolean changed = false;
                for (int i = 0; i < maxBuckets && !carried.isEmpty() && targetTank.getFluidAmount() >= 1000; i++) {
                    var res = net.neoforged.neoforge.fluids.FluidUtil.tryFillContainer(
                            new ItemStack(net.minecraft.world.item.Items.BUCKET),
                            targetTank,
                            1000,
                            player,
                            true);
                    if (!res.isSuccess() || res.getResult().isEmpty()) {
                        break;
                    }
                    changed = true;
                    carried.shrink(1);
                    if (carried.isEmpty() && maxBuckets == 1) {
                        menu.setCarried(res.getResult());
                    } else {
                        player.getInventory().placeItemBackInInventory(res.getResult());
                    }
                }
                if (changed) {
                    onFluidChanged();
                }
                return;
            }

            // 3. Any Fluid Container (Capabilities.FluidHandler.ITEM)
            int maxTransfer = isShift ? Integer.MAX_VALUE : 1000;
            int maxItems = isShift ? carried.getCount() : 1;
            boolean changed = false;
            for (int i = 0; i < maxItems && !carried.isEmpty() && !targetTank.isEmpty(); i++) {
                ItemStack single = carried.copyWithCount(1);
                var itemCap = single.getCapability(Capabilities.FluidHandler.ITEM);
                if (itemCap == null) {
                    break;
                }
                int attempt = Math.min(targetTank.getFluidAmount(), maxTransfer);
                int filled = itemCap.fill(targetTank.getFluid().copyWithAmount(attempt), IFluidHandler.FluidAction.EXECUTE);
                if (filled <= 0) {
                    break;
                }
                targetTank.drain(filled, IFluidHandler.FluidAction.EXECUTE);
                ItemStack returned = itemCap.getContainer();
                changed = true;
                if (carried.getCount() == 1) {
                    menu.setCarried(returned);
                    carried = returned;
                    break;
                } else {
                    carried.shrink(1);
                    if (carried.isEmpty()) {
                        menu.setCarried(returned);
                    } else if (!returned.isEmpty()) {
                        player.getInventory().placeItemBackInInventory(returned);
                    }
                }
            }
            if (changed) {
                onFluidChanged();
            }
        }
    }

    private boolean isFluidAllowedForInputTank(FluidTank targetTank, @Nullable FluidTank otherInputTank, FluidStack stack) {
        if (stack.isEmpty() || !targetTank.isFluidValid(stack)) {
            return false;
        }
        if (machineType == SakuraMachineType.SAKURA_GENERATOR
                && !com.loliprincessnina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedFluidFuel(stack)) {
            return false;
        }
        if (otherInputTank != null && !otherInputTank.isEmpty()
                && FluidStack.isSameFluidSameComponents(otherInputTank.getFluid(), stack)) {
            return false;
        }
        return true;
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
            if (progress != 0 || maxProgress != 0) {
                progress = 0;
                maxProgress = 0;
                setChanged();
            }
            return false;
        }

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
        if (activeMode == null || (fnStack.isEmpty()
                && machineType != SakuraMachineType.SAKURA_MIXER
                && machineType != SakuraMachineType.SAKURA_BOTTLING_STATION)) {
            return Optional.empty();
        }

        int maxParallel = upgradeStats.parallelCount();
        Item fnItem = fnStack.getItem();

        // Check custom data-driven SakuraMachineRecipe entries first (strictly matched by machine + mold item ID)
        Optional<ResolvedTask> customRecipe = findCustomRecipeTask(maxParallel);
        if (customRecipe.isPresent()) {
            return customRecipe;
        }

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
                if (fnItem == ModItems.ECO_WORKING_STATION_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "neoecoae", List.of("neoecoae:integrated_working_station"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (fnItem == ModItems.ECO_LARGE_WORKING_STATION_MODULE.get()) {
                    Optional<ResolvedTask> largeEco = wrapDynamic(SoftModRecipeBridge.matchEcoLargeWorkingStation(
                            level, inputItems, inputFluidTank, maxParallel, sink));
                    if (largeEco.isPresent()) {
                        yield largeEco;
                    }
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "neoecoae", List.of("neoecoae:integrated_working_station"),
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
                if (activeMode == SakuraMachineMode.SOLID_TO_FLUID && fnItem == ModItems.MELTING_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAllTheOresPhasorMelting(inputItems, maxParallel, sink));
                }
                if (activeMode == SakuraMachineMode.FLUID_TO_SOLID) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAllTheOresPhasorCasting(fnStack, inputFluidTank, maxParallel, sink));
                }
                yield Optional.empty();
            }

            case SAKURA_CALCINER -> {
                if (fnItem == ModItems.MEKANISM_SMELTING_MODULE.get()) {
                    yield wrapDynamic(MekanismRecipeBridge.matchSmeltingSimultaneous(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.ENDERIO_SMELTING_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchEnderIoSingleSmelting(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.AVARITIA_STOVE_MODULE.get()
                        && net.neoforged.fml.ModList.get().isLoaded("avaritia_delight")) {
                    yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchAvaritiaStove(
                            level, inputItems, maxParallel, sink));
                }
                // Calciner adapts vanilla Smelting / Blasting / Smoking / Campfire recipes (10 AE/tick, simultaneous across all 16 slots)
                yield findVanillaCookingTask(activeMode, maxParallel);
            }

            case SAKURA_GERMINATOR -> {
                if (fnItem == ModItems.PLANTING_MODULE.get()) {
                    yield Optional.empty();
                }
                yield findGerminatorBuddingTask(fnItem, maxParallel, sink);
            }

            case SAKURA_COLLAPSOR -> {
                if (fnItem == ModItems.EC_COMPRESSOR_MODULE.get()
                        && net.neoforged.fml.ModList.get().isLoaded("extendedcrafting")) {
                    yield wrapDynamic(matchCollapsorSingularity(true, maxParallel, sink));
                }
                if (fnItem == ModItems.AVARITIA_COMPRESSOR_MODULE.get()
                        && net.neoforged.fml.ModList.get().isLoaded("avaritia")) {
                    yield wrapDynamic(matchCollapsorSingularity(false, maxParallel, sink));
                }
                // Collapsor runs Matter Ball (any 256 items excluding Matter Ball/Singularity/Singularity Cube, or any 256,000 mB fluid),
                // Singularity, and Data Energistics Singularity Block
                yield wrapDynamic(VanillaPackingRecipeHelper.matchCollapsor(fnStack, inputItems, inputFluidTank, maxParallel, sink));
            }

            case SAKURA_SYNTHESIZER -> {
                if (fnItem == ModItems.CREATE_POLISHING_MODULE.get()
                        && net.neoforged.fml.ModList.get().isLoaded("create")) {
                    yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                            level, "create:sandpaper_polishing", inputItems, maxParallel, 600.0, 20, sink));
                }
                if (fnItem == ModItems.PLATE_MOLD.get()
                        && net.neoforged.fml.ModList.get().isLoaded("create")) {
                    Optional<ResolvedTask> pressing = wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                            level, "create:pressing", inputItems, maxParallel, 800.0, 20, sink));
                    if (pressing.isPresent()) {
                        yield pressing;
                    }
                }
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
                if (net.neoforged.fml.ModList.get().isLoaded("create")) {
                    if (fnItem == ModItems.CREATE_MILLING_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                                level, "create:milling", inputItems, maxParallel, 600.0, 30, sink));
                    }
                    if (fnItem == ModItems.CREATE_CRUSHING_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                                level, "create:crushing", inputItems, maxParallel, 1000.0, 40, sink));
                    }
                    if (fnItem == ModItems.CREATE_SPLASHING_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                                level, "create:splashing", inputItems, maxParallel, 600.0, 20, sink));
                    }
                    if (fnItem == ModItems.CREATE_HAUNTING_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchSingleItemProcessing(
                                level, "create:haunting", inputItems, maxParallel, 600.0, 20, sink));
                    }
                }
                if (fnItem == ModItems.FD_CUTTING_MODULE.get()
                        && net.neoforged.fml.ModList.get().isLoaded("farmersdelight")) {
                    yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchFarmersDelightCutting(
                            level, inputItems, maxParallel, sink));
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
                    Optional<ResolvedTask> eio = wrapDynamic(SoftModRecipeBridge.matchEnderIoAlloySmelter(level, 2, inputItems, maxParallel, sink));
                    if (eio.isPresent()) {
                        yield eio;
                    }
                    Optional<ResolvedTask> mekComb = wrapDynamic(MekanismRecipeBridge.matchCombining(level, inputItems, maxParallel, sink));
                    if (mekComb.isPresent()) {
                        yield mekComb;
                    }
                    if (net.neoforged.fml.ModList.get().isLoaded("create")) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchDeployingOrItemApplication(
                                level, inputItems, maxParallel, sink));
                    }
                    yield Optional.empty();
                }
                if (fnItem == ModItems.ALLOYING_MODULE_3X.get()) {
                    Optional<ResolvedTask> eio = wrapDynamic(SoftModRecipeBridge.matchEnderIoAlloySmelter(level, 3, inputItems, maxParallel, sink));
                    if (eio.isPresent()) {
                        yield eio;
                    }
                    yield wrapDynamic(MekanismRecipeBridge.matchMekmmPressing(level, inputItems, maxParallel, sink));
                }
                yield Optional.empty();
            }

            case SAKURA_REFLUENTOR -> {
                if (fnItem == ModItems.CHARGER_MODULE.get()) {
                    yield wrapDynamic(Ae2RecipeCompat.matchCharger(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.ATOMIC_RECONSTRUCTOR_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchActuallyAdditionsLaser(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.EMPOWERER_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchActuallyAdditionsEmpowerer(level, inputItems, maxParallel, sink));
                }
                if (fnItem == ModItems.ENERGIZING_ORB_MODULE.get()) {
                    yield wrapDynamic(SoftModRecipeBridge.matchPowahEnergizing(level, inputItems, maxParallel, sink));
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
            case SAKURA_MIXER -> {
                MachineDynamicMatch.OutputSink mixerSink = new MachineDynamicMatch.OutputSink() {
                    @Override
                    public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
                        return canFitMixerPerSlotOutputs(items);
                    }

                    @Override
                    public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
                        deliverMixerPerSlotOutputs(items);
                    }
                };
                yield wrapDynamic(SakuraMixerRecipeHelper.matchMixer(
                        level, inputItems, inputFluidTank, maxParallel, mixerSink));
            }
            case SAKURA_FUSION_CORE -> {
                if (net.neoforged.fml.ModList.get().isLoaded("create")
                        && fnItem == ModItems.CREATE_MECHANICAL_CRAFTING_MODULE.get()) {
                    yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchMechanicalCrafting(
                            level, inputItems, maxParallel, sink));
                }
                if (net.neoforged.fml.ModList.get().isLoaded("extendedcrafting")) {
                    if (fnItem == ModItems.EC_BASIC_TABLE_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchExtendedCraftingTable(level, 1, inputItems, maxParallel, sink));
                    }
                    if (fnItem == ModItems.EC_ADVANCED_TABLE_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchExtendedCraftingTable(level, 2, inputItems, maxParallel, sink));
                    }
                    if (fnItem == ModItems.EC_ELITE_TABLE_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchExtendedCraftingTable(level, 3, inputItems, maxParallel, sink));
                    }
                    if (fnItem == ModItems.EC_ULTIMATE_TABLE_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchExtendedCraftingTable(level, 4, inputItems, maxParallel, sink));
                    }
                    if (fnItem == ModItems.EC_COMBINATION_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchExtendedCombination(level, inputItems, maxParallel, sink));
                    }
                    if (fnItem == ModItems.EC_ENDER_CRAFTING_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchExtendedSimpleType(level, "extendedcrafting:ender_crafter", inputItems, maxParallel, 4000.0, 40, sink));
                    }
                    if (fnItem == ModItems.EC_FLUX_CRAFTING_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchExtendedSimpleType(level, "extendedcrafting:flux_crafter", inputItems, maxParallel, 4000.0, 40, sink));
                    }
                }
                if (net.neoforged.fml.ModList.get().isLoaded("avaritia")) {
                    if (fnItem == ModItems.AVARITIA_SCULK_TABLE_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchAvaritiaTable(level, 1, inputItems, maxParallel, sink));
                    }
                    if (fnItem == ModItems.AVARITIA_NETHER_TABLE_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchAvaritiaTable(level, 2, inputItems, maxParallel, sink));
                    }
                    if (fnItem == ModItems.AVARITIA_END_TABLE_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchAvaritiaTable(level, 3, inputItems, maxParallel, sink));
                    }
                    if (fnItem == ModItems.AVARITIA_EXTREME_TABLE_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchAvaritiaTable(level, 4, inputItems, maxParallel, sink));
                    }
                    if (fnItem == ModItems.AVARITIA_SMITHING_MODULE.get()) {
                        yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchAvaritiaExtremeSmithing(level, inputItems, maxParallel, sink));
                    }
                }
                if (net.neoforged.fml.ModList.get().isLoaded("farmersdelight") && fnItem == ModItems.FD_COOKING_MODULE.get()) {
                    yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchCookingPot(level, "farmersdelight:cooking", inputItems, maxParallel, sink));
                }
                if (net.neoforged.fml.ModList.get().isLoaded("avaritia_delight") && fnItem == ModItems.AVARITIA_COOKING_MODULE.get()) {
                    yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.matchAvaritiaCooking(level, inputItems, maxParallel, sink));
                }
                yield wrapDynamic(SoftModRecipeBridge.matchDraconicFusion(
                        level, fnStack, inputItems, maxParallel, sink));
            }
            case SAKURA_BOTTLING_STATION -> {
                Optional<ResolvedTask> builtIn = wrapDynamic(com.loliprincessnina.sakuramemorial.recipe.SakuraBottlingRecipeHelper.matchBottling(
                        inputItems, inputFluidTank, chemicalHandler, maxParallel, sink));
                if (builtIn.isPresent()) {
                    yield builtIn;
                }
                if (net.neoforged.fml.ModList.get().isLoaded("create")) {
                    yield wrapDynamic(com.loliprincessnina.sakuramemorial.compat.external.CreateRecipeCompat.matchFilling(
                            level, inputItems, inputFluidTank, maxParallel, sink));
                }
                yield Optional.empty();
            }
            case SAKURA_VACUUM_STATION -> wrapDynamic(com.loliprincessnina.sakuramemorial.recipe.SakuraVacuumRecipeHelper.matchVacuum(
                    level, inputItems, outputFluidTank, chemicalHandler, maxParallel, sink));
            case SAKURA_DREAMWEAVER -> {
                DreamweaverRecipeMatcher.DreamweaverSink dwSink = new DreamweaverRecipeMatcher.DreamweaverSink() {
                    @Override
                    public boolean canFit(List<ItemStack> items, List<FluidStack> fluids, List<GenericStack> genericKeys) {
                        if (!items.isEmpty() && !canFitOutputs(items, Optional.empty())) {
                            return false;
                        }
                        if (!canFitDualOutputFluids(fluids)) {
                            return false;
                        }
                        return outputGenericKeys == null || outputGenericKeys.canFitAll(genericKeys);
                    }

                    @Override
                    public void deliver(List<ItemStack> items, List<FluidStack> fluids, List<GenericStack> genericKeys) {
                        if (!items.isEmpty()) {
                            deliverOutputs(items, Optional.empty());
                        }
                        deliverDualOutputFluids(fluids);
                        if (outputGenericKeys != null && !genericKeys.isEmpty()) {
                            for (GenericStack gs : genericKeys) {
                                if (gs != null && gs.amount() > 0L) {
                                    outputGenericKeys.insert(gs.what(), gs.amount(), Actionable.MODULATE, actionSource);
                                }
                            }
                        }
                    }
                };
                yield wrapDynamic(DreamweaverRecipeMatcher.match(
                        level, fnStack, inputItems, inputFluidTank, inputFluidTank2, inputGenericKeys,
                        maxParallel, hasDreamweaverMultiplicationCard(), hasDreamweaverLightningMatrix(), dwSink));
            }
        };
    }

    // ==================== Sakura Generator (Passive 100 AE/t + Parallel Fuel Burning) ====================

    private boolean tickSakuraGenerator(int ticks) {
        int effTicks = Math.max(1, ticks);
        int speedMult = upgradeStats.speedMultiplier();

        // 0. Dispatch any buffered power according to AE Output Card priority
        IGrid grid = mainNode.getGrid();
        dispatchGeneratorPower(grid, effTicks);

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

        // 3. Buffer into storedEnergy and dispatch according to AE Output Card priority
        long genLong = Math.round(generated);
        if (genLong > 0L) {
            storedEnergy = Math.min(maxEnergy, MachineUpgradeStats.saturatedAdd(storedEnergy, genLong));
        }
        dispatchGeneratorPower(grid, effTicks);

        this.progress = genBurnTicks;
        this.maxProgress = genMaxBurnTicks;
        setChanged();
        return burning;
    }

    private void dispatchGeneratorPower(@Nullable IGrid grid, int effTicks) {
        if (storedEnergy <= 0L) {
            return;
        }
        boolean aeFirst = upgradeStats.hasAeOutput() && aeExportFirst;
        if (aeFirst) {
            pushGeneratorEnergyToGrid(grid, effTicks);
            pushBatterySlotPower(effTicks);
        } else {
            pushBatterySlotPower(effTicks);
            pushGeneratorEnergyToGrid(grid, effTicks);
        }
    }

    private void pushGeneratorEnergyToGrid(@Nullable IGrid grid, int effTicks) {
        if (grid == null || storedEnergy <= 0L) {
            return;
        }
        long maxOut = MachineUpgradeStats.saturatedMultiply(
                Math.max(upgradeStats.maxEnergyIo(), Math.max(100L, genCurrentTotalAePerTick)),
                Math.max(1L, effTicks)
        );
        double toInject = Math.min(storedEnergy, maxOut);
        double leftover = grid.getEnergyService().injectPower(toInject, Actionable.MODULATE);
        long injected = Math.round(toInject - leftover);
        if (injected > 0L) {
            storedEnergy = Math.max(0L, storedEnergy - injected);
        }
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
        MEStorage aeStorage = (upgradeStats.hasAeOutput() && aeExportFirst && grid != null && grid.getEnergyService().isNetworkPowered())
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

    private Optional<ResolvedTask> findCustomRecipeTask(int maxParallel) {
        if (level == null) {
            return Optional.empty();
        }
        if (machineType == SakuraMachineType.SAKURA_GERMINATOR && catalystItems.getSlots() > 1) {
            return findGerminatorCustomTasks(maxParallel);
        }
        SakuraMachineRecipeInput input = buildRecipeInput();
        for (RecipeHolder<SakuraMachineRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get())) {
            SakuraMachineRecipe recipe = holder.value();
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

    private Optional<ResolvedTask> findGerminatorCustomTasks(int maxParallel) {
        if (level == null || catalystItems.getSlots() <= 0) {
            return Optional.empty();
        }
        record GerminatorCustomPlan(SakuraMachineRecipe recipe, int batch) {}
        List<GerminatorCustomPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedItems = new ArrayList<>();
        FluidStack accumulatedFluid = FluidStack.EMPTY;
        int remainingFluidMb = inputFluidTank.getFluidAmount();
        double totalBaseEnergy = 0.0;
        int maxTime = 0;

        ItemStack functionItem = functionSlot.getStackInSlot(0).copy();
        var allRecipes = level.getRecipeManager().getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get());

        for (int s = 0; s < catalystItems.getSlots(); s++) {
            ItemStack cat = catalystItems.getStackInSlot(s);
            if (cat.isEmpty()) {
                continue;
            }
            FluidStack availFluid = remainingFluidMb > 0 && !inputFluidTank.getFluid().isEmpty()
                    ? inputFluidTank.getFluid().copyWithAmount(remainingFluidMb)
                    : FluidStack.EMPTY;
            SakuraMachineRecipeInput slotInput = new SakuraMachineRecipeInput(
                    machineType, functionItem, cat.copy(), List.of(), availFluid);

            for (RecipeHolder<SakuraMachineRecipe> holder : allRecipes) {
                SakuraMachineRecipe recipe = holder.value();
                if (!recipe.matches(slotInput, level)) {
                    continue;
                }
                int maxBatch = Math.min(maxParallel, Math.max(1, cat.getCount()));
                int reqFluidMb = recipe.fluidInput().map(f -> f.amount()).orElse(0);
                if (reqFluidMb > 0) {
                    maxBatch = Math.min(maxBatch, remainingFluidMb / reqFluidMb);
                }
                if (maxBatch <= 0) {
                    continue;
                }
                int fitBatch = 0;
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> slotItems = scaleItemOutputs(recipe.copyItemOutputs(), b);
                    List<ItemStack> candItems = new ArrayList<>(accumulatedItems.size() + slotItems.size());
                    candItems.addAll(accumulatedItems);
                    candItems.addAll(slotItems);

                    FluidStack candFluid = accumulatedFluid;
                    if (recipe.fluidOutput().isPresent()) {
                        FluidStack slotFluid = recipe.fluidOutput().get().copyWithAmount(recipe.fluidOutput().get().getAmount() * b);
                        if (candFluid.isEmpty()) {
                            candFluid = slotFluid;
                        } else if (FluidStack.isSameFluidSameComponents(candFluid, slotFluid)) {
                            candFluid = candFluid.copyWithAmount(candFluid.getAmount() + slotFluid.getAmount());
                        } else {
                            continue;
                        }
                    }
                    Optional<FluidStack> optCandFluid = candFluid.isEmpty() ? Optional.empty() : Optional.of(candFluid);
                    if (canFitOutputs(candItems, optCandFluid)) {
                        fitBatch = b;
                        accumulatedItems.addAll(slotItems);
                        accumulatedFluid = candFluid;
                        break;
                    }
                }
                if (fitBatch > 0) {
                    plans.add(new GerminatorCustomPlan(recipe, fitBatch));
                    if (reqFluidMb > 0) {
                        remainingFluidMb -= reqFluidMb * fitBatch;
                    }
                    totalBaseEnergy += recipe.energy() * fitBatch;
                    maxTime = Math.max(maxTime, recipe.time());
                    break;
                }
            }
        }
        if (plans.isEmpty()) {
            return Optional.empty();
        }
        final List<GerminatorCustomPlan> finalPlans = List.copyOf(plans);
        return Optional.of(new ResolvedTask(
                totalBaseEnergy,
                Math.max(1, maxTime),
                1,
                () -> {
                    List<ItemStack> allItems = new ArrayList<>();
                    FluidStack totalFluidOut = FluidStack.EMPTY;
                    for (GerminatorCustomPlan plan : finalPlans) {
                        plan.recipe().fluidInput().ifPresent(req ->
                                inputFluidTank.drain(req.amount() * plan.batch(), IFluidHandler.FluidAction.EXECUTE));
                        allItems.addAll(scaleItemOutputs(plan.recipe().copyItemOutputs(), plan.batch()));
                        if (plan.recipe().fluidOutput().isPresent()) {
                            FluidStack fOut = plan.recipe().fluidOutput().get();
                            FluidStack scaled = fOut.copyWithAmount(fOut.getAmount() * plan.batch());
                            if (totalFluidOut.isEmpty()) {
                                totalFluidOut = scaled;
                            } else if (FluidStack.isSameFluidSameComponents(totalFluidOut, scaled)) {
                                totalFluidOut = totalFluidOut.copyWithAmount(totalFluidOut.getAmount() + scaled.getAmount());
                            }
                        }
                    }
                    deliverOutputs(allItems, totalFluidOut.isEmpty() ? Optional.empty() : Optional.of(totalFluidOut));
                    syncToClients();
                }
        ));
    }

    /**
     * Germinator crystal growth logic: evaluates each of the 4 vertical catalyst slots independently
     * via {@link CrystalGrowthRegistry}, enforcing:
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
        record BuddingSlotPlan(ItemStack singleOut, int batch) {}
        List<BuddingSlotPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedOutputs = new ArrayList<>();
        double totalBaseEnergy = 0.0;

        for (int s = 0; s < catalystItems.getSlots(); s++) {
            ItemStack catalyst = catalystItems.getStackInSlot(s);
            if (catalyst.isEmpty()) {
                continue;
            }
            ItemStack singleOut = CrystalGrowthRegistry.resolveOutput(catalyst.getItem(), fnItem);
            if (singleOut.isEmpty()) {
                continue;
            }
            int maxBatch = Math.min(maxParallel, Math.max(1, catalyst.getCount()));
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> slotOuts = scaleItemOutputs(List.of(singleOut), b);
                List<ItemStack> cand = new ArrayList<>(accumulatedOutputs.size() + slotOuts.size());
                cand.addAll(accumulatedOutputs);
                cand.addAll(slotOuts);
                if (sink.canFit(cand, Optional.empty())) {
                    plans.add(new BuddingSlotPlan(singleOut.copy(), b));
                    accumulatedOutputs.addAll(slotOuts);
                    totalBaseEnergy += 1500.0 * b;
                    break;
                }
            }
        }
        if (plans.isEmpty()) {
            return Optional.empty();
        }
        final List<BuddingSlotPlan> finalPlans = List.copyOf(plans);
        return Optional.of(new ResolvedTask(
                totalBaseEnergy,
                100,
                1,
                () -> {
                    List<ItemStack> allDeliver = new ArrayList<>();
                    for (BuddingSlotPlan plan : finalPlans) {
                        allDeliver.addAll(scaleItemOutputs(List.of(plan.singleOut().copy()), plan.batch()));
                    }
                    sink.deliver(allDeliver, Optional.empty());
                }
        ));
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

        record VanillaSlotPlan(int slot, int batch, ItemStack singleOut) {}
        List<VanillaSlotPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedOutputs = new ArrayList<>();
        double totalBaseEnergy = 0.0;
        int maxCookTime = 0;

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
                    List<ItemStack> slotOuts = scaleItemOutputs(List.of(result), b);
                    List<ItemStack> candidateAll = new ArrayList<>(accumulatedOutputs.size() + slotOuts.size());
                    candidateAll.addAll(accumulatedOutputs);
                    candidateAll.addAll(slotOuts);
                    if (canFitOutputs(candidateAll, Optional.empty())) {
                        fitBatch = b;
                        accumulatedOutputs.addAll(slotOuts);
                        break;
                    }
                }
                if (fitBatch > 0) {
                    int cookTime = Math.max(1, recipe.getCookingTime());
                    plans.add(new VanillaSlotPlan(slot, fitBatch, result.copy()));
                    totalBaseEnergy += cookTime * VANILLA_SMELT_AE_PER_TICK * fitBatch;
                    if (cookTime > maxCookTime) {
                        maxCookTime = cookTime;
                    }
                }
            }
        }
        if (plans.isEmpty()) {
            return Optional.empty();
        }
        final List<VanillaSlotPlan> finalPlans = List.copyOf(plans);
        return Optional.of(new ResolvedTask(
                totalBaseEnergy,
                Math.max(1, maxCookTime),
                1,
                () -> {
                    List<ItemStack> allDeliver = new ArrayList<>();
                    for (VanillaSlotPlan plan : finalPlans) {
                        inputItems.extractItem(plan.slot(), plan.batch(), false);
                        allDeliver.addAll(scaleItemOutputs(List.of(plan.singleOut().copy()), plan.batch()));
                    }
                    deliverOutputs(allDeliver, Optional.empty());
                }
        ));
    }

    private SakuraMachineRecipeInput buildRecipeInput() {
        ItemStack functionItem = functionSlot.getStackInSlot(0).copy();
        ItemStack catalyst = machineType.hasCatalystSlot() && catalystItems.getSlots() > 0
                ? catalystItems.getStackInSlot(0).copy()
                : ItemStack.EMPTY;
        List<ItemStack> inputs = new ArrayList<>(inputItems.getSlots());
        for (int i = 0; i < inputItems.getSlots(); i++) {
            inputs.add(inputItems.getStackInSlot(i).copy());
        }
        FluidStack fluid = inputFluidTank.getFluid().copy();
        return new SakuraMachineRecipeInput(machineType, functionItem, catalyst, inputs, fluid);
    }

    private void applyCustomRecipe(SakuraMachineRecipe recipe, int batch) {
        SakuraMachineRecipeInput input = buildRecipeInput();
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

    /**
     * Checks whether each of the 3 Sakura Mixer output stacks fits into its corresponding output slot (0, 1, 2),
     * or into the connected ME network when the AE Output Card is installed.
     */
    private boolean canFitMixerPerSlotOutputs(List<ItemStack> slotOutputs) {
        IGrid grid = upgradeStats.hasAeOutput() ? mainNode.getGrid() : null;
        MEStorage aeStorage = (grid != null && grid.getEnergyService().isNetworkPowered())
                ? grid.getStorageService().getInventory()
                : null;

        int slots = Math.min(slotOutputs.size(), outputItems.getSlots());
        if (aeStorage != null && slots > 0 && !slotOutputs.getFirst().isEmpty()) {
            long totalNeeded = 0L;
            for (int i = 0; i < slots; i++) {
                totalNeeded += slotOutputs.get(i).getCount();
            }
            AEItemKey key = AEItemKey.of(slotOutputs.getFirst());
            if (key != null && totalNeeded > 0L) {
                long sim = aeStorage.insert(key, totalNeeded, Actionable.SIMULATE, actionSource);
                if (sim >= totalNeeded) {
                    return true;
                }
            }
        }

        for (int i = 0; i < slots; i++) {
            ItemStack st = slotOutputs.get(i);
            if (st.isEmpty()) {
                continue;
            }
            ItemStack existing = outputItems.getStackInSlot(i);
            int maxStack = getMixerBottleStackLimit(st);
            if (existing.isEmpty()) {
                if (st.getCount() > maxStack) {
                    return false;
                }
            } else {
                if (!ItemStack.isSameItemSameComponents(existing, st)) {
                    return false;
                }
                if (existing.getCount() + st.getCount() > maxStack) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Delivers each of the 3 Sakura Mixer output stacks directly to its corresponding output slot (0, 1, 2),
     * exporting to ME storage first if the AE Output Card is installed.
     */
    private void deliverMixerPerSlotOutputs(List<ItemStack> slotOutputs) {
        IGrid grid = upgradeStats.hasAeOutput() ? mainNode.getGrid() : null;
        MEStorage aeStorage = (grid != null && grid.getEnergyService().isNetworkPowered())
                ? grid.getStorageService().getInventory()
                : null;

        int slots = Math.min(slotOutputs.size(), outputItems.getSlots());
        for (int i = 0; i < slots; i++) {
            ItemStack st = slotOutputs.get(i);
            if (st.isEmpty()) {
                continue;
            }
            int remaining = st.getCount();
            if (aeExportFirst) {
                if (aeStorage != null) {
                    AEItemKey key = AEItemKey.of(st);
                    if (key != null) {
                        long inserted = aeStorage.insert(key, remaining, Actionable.MODULATE, actionSource);
                        remaining -= (int) Math.min(remaining, inserted);
                    }
                }
                if (remaining > 0) {
                    outputItems.insertItem(i, st.copyWithCount(remaining), false);
                }
            } else {
                ItemStack leftover = outputItems.insertItem(i, st.copyWithCount(remaining), false);
                if (!leftover.isEmpty() && aeStorage != null) {
                    AEItemKey key = AEItemKey.of(leftover);
                    if (key != null) {
                        aeStorage.insert(key, leftover.getCount(), Actionable.MODULATE, actionSource);
                    }
                }
            }
        }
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
            if (aeExportFirst) {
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
            } else {
                ItemStack remaining = stack.copyWithCount(remainingCount);
                for (int i = 0; i < outputItems.getSlots() && !remaining.isEmpty(); i++) {
                    remaining = outputItems.insertItem(i, remaining, false);
                }
                if (!remaining.isEmpty() && aeStorage != null) {
                    AEItemKey key = AEItemKey.of(remaining);
                    if (key != null) {
                        aeStorage.insert(key, remaining.getCount(), Actionable.MODULATE, actionSource);
                    }
                }
            }
        }

        if (fluidToAdd.isPresent()) {
            FluidStack fluid = fluidToAdd.get();
            int remainingAmt = fluid.getAmount();
            if (aeExportFirst) {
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
            } else {
                if (machineType.hasFluidOutput()) {
                    int filled = outputFluidTank.fill(fluid.copyWithAmount(remainingAmt), IFluidHandler.FluidAction.EXECUTE);
                    remainingAmt -= filled;
                }
                if (remainingAmt > 0 && aeStorage != null) {
                    AEFluidKey key = AEFluidKey.of(fluid);
                    if (key != null) {
                        aeStorage.insert(key, remainingAmt, Actionable.MODULATE, actionSource);
                    }
                }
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

    public ItemStackHandler getFunctionSlot() {
        return functionSlot;
    }

    public ItemStackHandler getDreamweaverSpecialSlots() {
        return dreamweaverSpecialSlots;
    }

    public static boolean isDreamweaverSpecialSlotValid(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (slot == 0) {
            return net.neoforged.fml.ModList.get().isLoaded("data_energistics")
                    && "data_energistics".equals(id.getNamespace())
                    && "multiplication_card".equals(id.getPath());
        }
        if (slot == 1) {
            return net.neoforged.fml.ModList.get().isLoaded("ae2lt")
                    && "ae2lt".equals(id.getNamespace())
                    && "lightning_collapse_matrix".equals(id.getPath());
        }
        return false;
    }

    public boolean hasDreamweaverMultiplicationCard() {
        return machineType == SakuraMachineType.SAKURA_DREAMWEAVER
                && dreamweaverSpecialSlots.getSlots() >= 1
                && isDreamweaverSpecialSlotValid(0, dreamweaverSpecialSlots.getStackInSlot(0));
    }

    public boolean hasDreamweaverLightningMatrix() {
        return machineType == SakuraMachineType.SAKURA_DREAMWEAVER
                && dreamweaverSpecialSlots.getSlots() >= 2
                && isDreamweaverSpecialSlotValid(1, dreamweaverSpecialSlots.getStackInSlot(1));
    }

    public ItemStackHandler getBatterySlot() {
        return batterySlot;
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

    private long getGenericKeyCapacity() {
        return Math.max(64_000L, upgradeStats.fluidCapacity());
    }

    @Nullable
    public DistinctGenericKeyInv getInputGenericKeys() {
        return inputGenericKeys;
    }

    @Nullable
    public DistinctGenericKeyInv getOutputGenericKeys() {
        return outputGenericKeys;
    }

    @Nullable
    public GenericInternalInventory getExternalGenericKeyHandler(@Nullable Direction side) {
        if (!machineType.hasGenericKeySlots() || externalGenericKeyHandler == null) {
            return null;
        }
        if (side == null) {
            return externalGenericKeyHandler;
        }
        return switch (getSideMode(side)) {
            case NONE -> null;
            case INPUT -> inputOnlyGenericKeyHandler;
            case OUTPUT -> outputOnlyGenericKeyHandler;
            case BOTH -> externalGenericKeyHandler;
        };
    }

    private Optional<MachineDynamicMatch> matchCollapsorSingularity(
            boolean isExtendedCrafting, int maxParallel, MachineDynamicMatch.OutputSink sink
    ) {
        if (level == null) {
            return Optional.empty();
        }
        List<com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.SingularityRecipeInfo> recipes =
                com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.collectSingularityRecipes(level, isExtendedCrafting);
        if (recipes.isEmpty()) {
            return Optional.empty();
        }

        // First try continuing the active cumulative singularity recipe (for >64 large counts)
        if (singularityRecipeId != null && singularityAccumulated > 0L) {
            for (var info : recipes) {
                if (info.recipeId().equals(singularityRecipeId)) {
                    Optional<MachineDynamicMatch> cont = tryRunSingularityInfo(info, maxParallel, sink);
                    if (cont.isPresent()) {
                        return cont;
                    }
                    break;
                }
            }
        }

        // Otherwise match any singularity recipe whose input + unconsumed catalyst are present
        for (var info : recipes) {
            Optional<MachineDynamicMatch> m = tryRunSingularityInfo(info, maxParallel, sink);
            if (m.isPresent()) {
                return m;
            }
        }
        return Optional.empty();
    }

    private Optional<MachineDynamicMatch> tryRunSingularityInfo(
            com.loliprincessnina.sakuramemorial.compat.external.Task4And5Compat.SingularityRecipeInfo info,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink
    ) {
        // Verify unconsumed catalyst (e.g. Extended Crafting Quantum Compressor catalyst)
        if (!info.catalyst().isEmpty()) {
            boolean hasCatalyst = false;
            for (int i = 0; i < inputItems.getSlots(); i++) {
                if (info.catalyst().test(inputItems.getStackInSlot(i))) {
                    hasCatalyst = true;
                    break;
                }
            }
            if (!hasCatalyst) {
                return Optional.empty();
            }
        }

        // Count total available matching input across all 16 slots
        long totalAvail = 0L;
        for (int i = 0; i < inputItems.getSlots(); i++) {
            ItemStack st = inputItems.getStackInSlot(i);
            if (!st.isEmpty() && info.input().test(st)) {
                totalAvail += st.getCount();
            }
        }
        long existingAcc = info.recipeId().equals(singularityRecipeId) ? singularityAccumulated : 0L;
        long totalWithAcc = totalAvail + existingAcc;
        if (totalAvail <= 0L && existingAcc < info.inputCount()) {
            return Optional.empty();
        }

        // Case A: Enough to produce >= 1 singularity right now
        if (totalWithAcc >= info.inputCount()) {
            int maxBatch = (int) Math.min(maxParallel, totalWithAcc / info.inputCount());
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(List.of(info.output()), b);
                if (sink.canFit(scaled, Optional.empty())) {
                    final int finalBatch = b;
                    return Optional.of(new MachineDynamicMatch(
                            info.energy(),
                            info.duration(),
                            finalBatch,
                            () -> {
                                long totalNeed = (long) info.inputCount() * finalBatch;
                                long fromAcc = Math.min(existingAcc, totalNeed);
                                long remaining = totalNeed - fromAcc;
                                singularityAccumulated = existingAcc - fromAcc;
                                if (singularityAccumulated <= 0L) {
                                    singularityRecipeId = null;
                                    singularityAccumulated = 0L;
                                }
                                extractMatchingAcrossSlots(info.input(), remaining);
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(info.output()), finalBatch), Optional.empty());
                                setChanged();
                            }
                    ));
                }
            }
            return Optional.empty();
        }

        // Case B: Not enough for a full singularity yet -> absorb available items into cumulative buffer
        if (totalAvail > 0L) {
            final long toAbsorb = Math.min(totalAvail, info.inputCount() - existingAcc);
            if (toAbsorb > 0L) {
                return Optional.of(new MachineDynamicMatch(
                        Math.max(200.0, info.energy() * 0.05),
                        4,
                        1,
                        () -> {
                            long extracted = extractMatchingAcrossSlots(info.input(), toAbsorb);
                            if (extracted > 0L) {
                                singularityRecipeId = info.recipeId();
                                singularityAccumulated = existingAcc + extracted;
                                setChanged();
                            }
                        }
                ));
            }
        }
        return Optional.empty();
    }

    private long extractMatchingAcrossSlots(net.minecraft.world.item.crafting.Ingredient ing, long amount) {
        long extracted = 0L;
        for (int i = 0; i < inputItems.getSlots() && extracted < amount; i++) {
            ItemStack st = inputItems.getStackInSlot(i);
            if (!st.isEmpty() && ing.test(st)) {
                int take = (int) Math.min(st.getCount(), amount - extracted);
                ItemStack res = inputItems.extractItem(i, take, false);
                extracted += res.getCount();
            }
        }
        return extracted;
    }

    private boolean canFitDualOutputFluids(List<FluidStack> fluids) {
        if (fluids == null || fluids.isEmpty()) {
            return true;
        }
        FluidStack t1 = outputFluidTank.getFluid().copy();
        FluidStack t2 = outputFluidTank2.getFluid().copy();
        int cap1 = outputFluidTank.getCapacity();
        int cap2 = outputFluidTank2.getCapacity();
        for (FluidStack f : fluids) {
            if (f.isEmpty()) {
                continue;
            }
            if (!t1.isEmpty() && FluidStack.isSameFluidSameComponents(t1, f)) {
                if (t1.getAmount() + f.getAmount() > cap1) {
                    return false;
                }
                t1.grow(f.getAmount());
            } else if (!t2.isEmpty() && FluidStack.isSameFluidSameComponents(t2, f)) {
                if (t2.getAmount() + f.getAmount() > cap2) {
                    return false;
                }
                t2.grow(f.getAmount());
            } else if (t1.isEmpty() && f.getAmount() <= cap1) {
                t1 = f.copy();
            } else if (t2.isEmpty() && f.getAmount() <= cap2) {
                t2 = f.copy();
            } else {
                return false;
            }
        }
        return true;
    }

    private void deliverDualOutputFluids(List<FluidStack> fluids) {
        if (fluids == null || fluids.isEmpty()) {
            return;
        }
        for (FluidStack f : fluids) {
            if (f.isEmpty()) {
                continue;
            }
            if (!outputFluidTank.isEmpty() && FluidStack.isSameFluidSameComponents(outputFluidTank.getFluid(), f)) {
                outputFluidTank.fill(f, IFluidHandler.FluidAction.EXECUTE);
            } else if (!outputFluidTank2.isEmpty() && FluidStack.isSameFluidSameComponents(outputFluidTank2.getFluid(), f)) {
                outputFluidTank2.fill(f, IFluidHandler.FluidAction.EXECUTE);
            } else if (outputFluidTank.isEmpty()) {
                outputFluidTank.fill(f, IFluidHandler.FluidAction.EXECUTE);
            } else if (outputFluidTank2.isEmpty()) {
                outputFluidTank2.fill(f, IFluidHandler.FluidAction.EXECUTE);
            }
        }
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
        if (machineType == SakuraMachineType.SAKURA_DREAMWEAVER) {
            collectDrops(dreamweaverSpecialSlots, drops);
        }
        collectDrops(batterySlot, drops);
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
        if (machineType == SakuraMachineType.SAKURA_DREAMWEAVER) {
            tag.put("DreamweaverSpecialSlots", dreamweaverSpecialSlots.serializeNBT(registries));
        }
        if (machineType.hasBatterySlot()) {
            tag.put("BatterySlot", batterySlot.serializeNBT(registries));
        }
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
        if (inputGenericKeys != null) {
            inputGenericKeys.writeToChildTag(tag, "InputGenericKeys", registries);
        }
        if (outputGenericKeys != null) {
            outputGenericKeys.writeToChildTag(tag, "OutputGenericKeys", registries);
        }
        tag.putLong("StoredEnergy", storedEnergy);
        tag.putLong("MaxEnergy", maxEnergy);
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putBoolean("IsWorking", isWorking);
        tag.putBoolean("AutoInput", autoInput);
        tag.putBoolean("AutoOutput", autoOutput);
        tag.putBoolean("AeExportFirst", aeExportFirst);
        if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
            tag.putInt("GenBurnTicks", genBurnTicks);
            tag.putInt("GenMaxBurnTicks", genMaxBurnTicks);
            tag.putInt("GenActiveParallel", genActiveParallel);
            tag.putLong("GenBonusAePerTick", genBonusAePerTick);
            tag.putLong("GenCurrentTotalAe", genCurrentTotalAePerTick);
        }
        if (machineType == SakuraMachineType.SAKURA_COLLAPSOR && singularityRecipeId != null && singularityAccumulated > 0L) {
            tag.putString("SingularityRecipeId", singularityRecipeId.toString());
            tag.putLong("SingularityAccumulated", singularityAccumulated);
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
        if (tag.contains("FunctionSlot", Tag.TAG_COMPOUND)) {
            functionSlot.deserializeNBT(registries, tag.getCompound("FunctionSlot"));
        }
        // Recalculate after BOTH upgrade + function slots are loaded (Draconic energy overdrive depends on both)
        recalculateUpgrades(false);
        if (machineType == SakuraMachineType.SAKURA_DREAMWEAVER && tag.contains("DreamweaverSpecialSlots", Tag.TAG_COMPOUND)) {
            dreamweaverSpecialSlots.deserializeNBT(registries, tag.getCompound("DreamweaverSpecialSlots"));
        }
        if (machineType.hasBatterySlot() && tag.contains("BatterySlot", Tag.TAG_COMPOUND)) {
            batterySlot.deserializeNBT(registries, tag.getCompound("BatterySlot"));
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
        if (inputGenericKeys != null) {
            inputGenericKeys.readFromChildTag(tag, "InputGenericKeys", registries);
        }
        if (outputGenericKeys != null) {
            outputGenericKeys.readFromChildTag(tag, "OutputGenericKeys", registries);
        }
        this.maxEnergy = Math.max(upgradeStats.energyCapacity(), tag.getLong("MaxEnergy"));
        this.storedEnergy = Math.min(this.maxEnergy, Math.max(0L, tag.getLong("StoredEnergy")));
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
        if (machineType == SakuraMachineType.SAKURA_COLLAPSOR) {
            this.singularityRecipeId = tag.contains("SingularityRecipeId", Tag.TAG_STRING)
                    ? net.minecraft.resources.ResourceLocation.tryParse(tag.getString("SingularityRecipeId"))
                    : null;
            this.singularityAccumulated = Math.max(0L, tag.getLong("SingularityAccumulated"));
        }
        this.autoInput = tag.getBoolean("AutoInput");
        this.autoOutput = tag.getBoolean("AutoOutput");
        this.aeExportFirst = !tag.contains("AeExportFirst") || tag.getBoolean("AeExportFirst");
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
                if (machineType == SakuraMachineType.SAKURA_MIXER) {
                    if (slot == SakuraMixerRecipeHelper.REAGENT_SLOT) {
                        if (!isMixerReagentValidForSlot(stack)) {
                            return stack;
                        }
                        return inputItems.insertItem(slot, stack, simulate);
                    }
                    return insertMixerBottleBalanced(stack, simulate);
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
            if (machineType == SakuraMachineType.SAKURA_MIXER) {
                if (slot == SakuraMixerRecipeHelper.REAGENT_SLOT) {
                    return isMixerReagentValidForSlot(stack);
                }
                return isMixerBottleValidForSlot(stack);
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
            if (machineType == SakuraMachineType.SAKURA_MIXER) {
                return tank == 0 && stack.getFluid() == net.minecraft.world.level.material.Fluids.WATER;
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
            if (machineType == SakuraMachineType.SAKURA_MIXER
                    && resource.getFluid() != net.minecraft.world.level.material.Fluids.WATER) {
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
            if (machineType == SakuraMachineType.SAKURA_GENERATOR || toReceive <= 0) {
                return 0;
            }
            long spaceAe = Math.max(0L, maxEnergy - storedEnergy);
            long maxRateFe = MachineUpgradeStats.saturatedMultiply(upgradeStats.maxEnergyIo(), FE_PER_AE);
            long spaceFe = Math.min(Integer.MAX_VALUE, MachineUpgradeStats.saturatedMultiply(spaceAe, FE_PER_AE));
            int acceptedFe = (int) Math.min(toReceive, Math.min(spaceFe, maxRateFe));
            if (!simulate && acceptedFe > 0) {
                storedEnergy = Math.min(maxEnergy, MachineUpgradeStats.saturatedAdd(storedEnergy, acceptedFe / FE_PER_AE));
                setChanged();
                wakeTicking();
            }
            return acceptedFe;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            if (machineType == SakuraMachineType.SAKURA_GENERATOR && toExtract > 0 && storedEnergy > 0L) {
                long maxRateFe = MachineUpgradeStats.saturatedMultiply(Math.max(upgradeStats.maxEnergyIo(), Math.max(100L, genCurrentTotalAePerTick)), FE_PER_AE);
                long availFe = Math.min(Integer.MAX_VALUE, MachineUpgradeStats.saturatedMultiply(storedEnergy, FE_PER_AE));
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
            return (int) Math.min(Integer.MAX_VALUE, MachineUpgradeStats.saturatedMultiply(storedEnergy, FE_PER_AE));
        }

        @Override
        public int getMaxEnergyStored() {
            return (int) Math.min(Integer.MAX_VALUE, MachineUpgradeStats.saturatedMultiply(maxEnergy, FE_PER_AE));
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
