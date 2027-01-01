package com.sakurarina.sakuramemorial.block.entity;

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
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.api.util.AECableType;
import appeng.block.networking.CreativeEnergyCellBlock;
import com.sakurarina.sakuramemorial.block.SakuraMachineBlock;
import com.sakurarina.sakuramemorial.compat.ae2.Ae2RecipeCompat;
import com.sakurarina.sakuramemorial.compat.external.SoftModRecipeBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.DreamweaverChemicalBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.IPhasorChemicalHandler;
import com.sakurarina.sakuramemorial.compat.mekanism.MekanismRecipeBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.DistinctGenericKeyInv;
import com.sakurarina.sakuramemorial.machine.MachineUpgradeStats;
import com.sakurarina.sakuramemorial.machine.RedstoneControlMode;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.machine.SideIoMode;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.menu.SakuraMachineMenu;
import com.sakurarina.sakuramemorial.recipe.CrystalGrowthRegistry;
import com.sakurarina.sakuramemorial.recipe.PlantCultivationRegistry;
import com.sakurarina.sakuramemorial.recipe.DreamweaverRecipeMatcher;
import com.sakurarina.sakuramemorial.recipe.GlobalRecipeSortCache;
import com.sakurarina.sakuramemorial.recipe.MachineDynamicMatch;
import com.sakurarina.sakuramemorial.recipe.ModRecipes;
import com.sakurarina.sakuramemorial.recipe.SakuraMachineRecipe;
import com.sakurarina.sakuramemorial.recipe.SakuraMachineRecipeInput;
import com.sakurarina.sakuramemorial.recipe.SakuraMixerRecipeHelper;
import com.sakurarina.sakuramemorial.recipe.VanillaPackingRecipeHelper;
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
import net.minecraft.world.item.BlockItem;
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
 * Shared BlockEntity implementation for all 8 Sakura Memorial AE2-networked
 * machines.
 * Features:
 * - Function Slot (top-left above energy bar) driving machine mode & recipe
 * matching
 * - 1 + 4 vertical upgrade slots (Slot 0: AE Output Card; Slots 1..4:
 * Acceleration/Parallel/Energy/Capacity)
 * - Long-precision AE energy storage (up to 256M AE; up to 2E AE with Draconic
 * module + Ultimate Energy Card on Sakura Fabricator)
 * - Large-stack input/catalyst slots (up to 8,192 / 256) and fluid/chemical
 * tanks (up to 8,192,000 mB)
 * - Conditional Mekanism dual chemical tanks on Sakura Phasor via isolated
 * compat bridge
 */
public class SakuraMachineBlockEntity extends BlockEntity
        implements IInWorldGridNodeHost, IGridTickable, IActionHost, MenuProvider {

    public static final long DEFAULT_MAX_ENERGY = MachineUpgradeStats.BASE_ENERGY_CAPACITY;
    public static final double VANILLA_SMELT_AE_PER_TICK = 10.0;
    public static final int WHITELIST_SLOTS = 16;

    private static final IGridNodeListener<SakuraMachineBlockEntity> NODE_LISTENER = new IGridNodeListener<>() {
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
    @Nullable
    private final MEStorage externalMeStorage;
    @Nullable
    private final MEStorage inputOnlyMeStorage;
    @Nullable
    private final MEStorage outputOnlyMeStorage;

    private final IItemHandler externalItemHandler;
    private final IItemHandler inputOnlyItemHandler;
    private final IItemHandler outputOnlyItemHandler;
    private final IFluidHandler externalFluidHandler;
    private final IFluidHandler inputOnlyFluidHandler;
    private final IFluidHandler outputOnlyFluidHandler;
    private final IEnergyStorage forgeEnergyAdapter;

    private boolean autoInput = false;
    private boolean autoOutput = false;
    private int autoIoTickCounter = 0;
    private boolean aeExportFirst = true;
    private RedstoneControlMode redstoneMode = RedstoneControlMode.IGNORE;
    private boolean lastRedstonePowered = false;
    private boolean pulsePending = false;
    private boolean autoBalance = false;
    private final SideIoMode[] sideModes = new SideIoMode[] {
            SideIoMode.NONE, SideIoMode.NONE, SideIoMode.NONE,
            SideIoMode.NONE, SideIoMode.NONE, SideIoMode.NONE
    };

    // 16-slot ghost recipe whitelist & local recipe cache (never rebuilt on tick)
    private final ItemStackHandler whitelistItems = new ItemStackHandler(WHITELIST_SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };
    private ItemStack lastActiveModule = ItemStack.EMPTY;
    @SuppressWarnings("unchecked")
    private final List<RecipeHolder<SakuraMachineRecipe>>[] cachedWhitelistRecipes = new List[WHITELIST_SLOTS];
    private boolean whitelistCacheDirty = true;
    private boolean whitelistMatchComponents = true;
    private long cachedRecipeGeneration = -1L;
    private boolean loadingNbt = false;

    private MachineUpgradeStats upgradeStats = MachineUpgradeStats.DEFAULT;
    private long storedEnergy = 0L;
    private long maxEnergy = DEFAULT_MAX_ENERGY;
    private int progress = 0;
    private int maxProgress = 0;
    private boolean isWorking = false;
    private ItemStack pendingTargetItem = ItemStack.EMPTY;
    private String pendingTargetName = "";
    private ItemStack activeTargetItem = ItemStack.EMPTY;
    private String activeTargetName = "";
    private boolean clientGridPowered = false;
    private boolean balancingInputSlots = false;

    // Sakura Generator runtime state (persisted in NBT to prevent fuel removal
    // exploits)
    private int genBurnTicks = 0;
    private int genMaxBurnTicks = 0;
    private int genActiveParallel = 0;
    private long genBonusAePerTick = 0L;
    private long genCurrentTotalAePerTick = 100L;
    private int genCoolantTicks = 0;
    private int genCoolantMultiplierTenths = 10;

    // Task 5: Sakura Collapsor cumulative singularity compression buffer (persisted
    // in NBT for >64 large counts)
    @Nullable
    private net.minecraft.resources.ResourceLocation singularityRecipeId = null;
    private long singularityAccumulated = 0L;

    // Sakura Starbreaker per-slot independent breaking timers (16 parallel input slots)
    private final int[] starbreakerProgress = new int[16];
    private final int[] starbreakerMaxProgress = new int[16];
    private final net.minecraft.world.item.Item[] starbreakerLastItem = new net.minecraft.world.item.Item[16];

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
                case 13 -> (int) ((genCurrentTotalAePerTick >>> 32) & 0xFFFFL);
                case 14 -> (int) ((genCurrentTotalAePerTick >>> 48) & 0xFFFFL);
                case 15 -> genActiveParallel;
                case 16 -> genCoolantMultiplierTenths;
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
                case 13 -> genCurrentTotalAePerTick = (genCurrentTotalAePerTick & ~(0xFFFFL << 32)) | (bits << 32);
                case 14 -> genCurrentTotalAePerTick = (genCurrentTotalAePerTick & ~(0xFFFFL << 48)) | (bits << 48);
                case 15 -> genActiveParallel = value;
                case 16 -> genCoolantMultiplierTenths = value;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 17;
        }
    };

    public SakuraMachineBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            SakuraMachineType machineType) {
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
                handleFunctionSlotChanged();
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
                if (machineType == SakuraMachineType.SAKURA_MIXER
                        && slot >= SakuraMixerRecipeHelper.BOTTLE_SLOT_START) {
                    return getMixerBottleStackLimit(stack);
                }
                return getEffectiveItemStackLimit(stack, getSlotLimit(slot));
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (ModItems.isPlaceholder(stack)) {
                    return true;
                }
                if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                    return com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedSolidFuel(stack);
                }
                if (machineType == SakuraMachineType.SAKURA_STARBREAKER) {
                    ItemStack fn = functionSlot.getStackInSlot(0);
                    if (ModuleRecipeGroups.hasRecipeGroup(fn, ModuleRecipeGroups.VANILLA_TOOL_RIGHT_CLICK)) {
                        return com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerRightClickHelper.isAllowedInput(level, stack);
                    }
                    if (ModuleRecipeGroups.hasRecipeGroup(fn, ModuleRecipeGroups.WAXING)) {
                        return com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerRightClickHelper.isAllowedWaxingInput(stack);
                    }
                    var specialMode = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                            .detectMode(fn);
                    if (specialMode != com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.SpecialMode.NONE) {
                        return com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                                .isAllowedSpecialInput(specialMode, stack);
                    }
                    if (!(stack.getItem() instanceof net.minecraft.world.item.BlockItem bi)) {
                        return false;
                    }
                    net.minecraft.world.level.block.Block block = bi.getBlock();
                    if (block == net.minecraft.world.level.block.Blocks.AIR) {
                        return false;
                    }
                    if (level != null) {
                        return block.defaultBlockState().getDestroySpeed(level, worldPosition) >= 0.0F;
                    }
                    return block.defaultDestroyTime() >= 0.0F;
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
                if (ModItems.isPlaceholder(stack)) {
                    return 1;
                }
                if (machineType == SakuraMachineType.SAKURA_TIDEVEIL) {
                    return 1;
                }
                return getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (ModItems.isPlaceholder(stack)) {
                    return true;
                }
                if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                    return com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedSolidFuel(stack);
                }
                if (machineType == SakuraMachineType.SAKURA_TIDEVEIL) {
                    return com.sakurarina.sakuramemorial.recipe.SakuraTideveilRegistry.isValidFishingRod(stack);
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
                if (ModItems.isPlaceholder(stack)) {
                    return 1;
                }
                if (machineType == SakuraMachineType.SAKURA_MIXER) {
                    return getMixerBottleStackLimit(stack);
                }
                return getEffectiveItemStackLimit(stack, getSlotLimit(slot));
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                if (ModItems.isPlaceholder(stack)) {
                    return true;
                }
                if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                    return com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedSolidFuel(stack);
                }
                return super.isItemValid(slot, stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                onInventoryChanged();
            }
        };

        this.inputFluidTank = machineType.hasFluidInput() ? createFluidTank() : new FluidTank(0);
        this.inputFluidTank2 = machineType.hasSecondaryInputFluidTank() ? createFluidTank() : new FluidTank(0);
        this.outputFluidTank = machineType.hasFluidOutput() ? createFluidTank() : new FluidTank(0);
        this.outputFluidTank2 = machineType.hasDualFluidTanks() ? createFluidTank() : new FluidTank(0);

        this.chemicalHandler = machineType.hasChemicalSlots()
                ? (machineType == SakuraMachineType.SAKURA_GENERATOR
                        ? PhasorChemicalBridge.createGeneratorChemicalHandler(this::onFluidChanged)
                        : PhasorChemicalBridge.create(this::onFluidChanged))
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
            this.externalGenericKeyHandler = new DistinctGenericKeyInv.SidedView(inputGenericKeys, outputGenericKeys,
                    true, true);
            this.inputOnlyGenericKeyHandler = new DistinctGenericKeyInv.SidedView(inputGenericKeys, outputGenericKeys,
                    true, false);
            this.outputOnlyGenericKeyHandler = new DistinctGenericKeyInv.SidedView(inputGenericKeys, outputGenericKeys,
                    false, true);
            this.externalMeStorage = new DreamweaverMeStorage(true, true);
            this.inputOnlyMeStorage = new DreamweaverMeStorage(true, false);
            this.outputOnlyMeStorage = new DreamweaverMeStorage(false, true);
        } else {
            this.inputGenericKeys = null;
            this.outputGenericKeys = null;
            this.externalGenericKeyHandler = null;
            this.inputOnlyGenericKeyHandler = null;
            this.outputOnlyGenericKeyHandler = null;
            this.externalMeStorage = null;
            this.inputOnlyMeStorage = null;
            this.outputOnlyMeStorage = null;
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
                if (machineType == SakuraMachineType.SAKURA_TIDEVEIL) {
                    return com.sakurarina.sakuramemorial.recipe.SakuraTideveilRegistry.isWaterFluid(stack);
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
        for (int s = SakuraMixerRecipeHelper.BOTTLE_SLOT_START; s < SakuraMixerRecipeHelper.BOTTLE_SLOT_START
                + SakuraMixerRecipeHelper.BOTTLE_SLOT_COUNT; s++) {
            ItemStack existing = inputItems.getStackInSlot(s);
            if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, stack)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Returns the effective stack limit for Sakura Mixer bottle input & potion
     * output slots.
     * When a Capacity Card is installed (itemInputLimit > BASE_ITEM_INPUT_LIMIT),
     * even maxStackSize==1
     * potions/bottles scale up to the Capacity Card limit.
     */
    public int getMixerBottleStackLimit(ItemStack stack) {
        int limit = upgradeStats.itemInputLimit();
        if (stack.getMaxStackSize() == 1) {
            return limit > MachineUpgradeStats.BASE_ITEM_INPUT_LIMIT ? limit : 1;
        }
        return limit;
    }

    /**
     * Effective per-slot stack limit for machine item input and output inventories.
     * Sakura Dreamweaver and Sakura Refluentor allow stacking identical {@code maxStackSize == 1}
     * items (e.g. {@code 64x minecraft:totem_of_undying} or {@code 16x minecraft:milk_bucket}
     * required by AE2LT Lightning Assembly recipes) up to the machine's slot capacity.
     */
    public int getEffectiveItemStackLimit(ItemStack stack, int slotLimit) {
        if (ModItems.isPlaceholder(stack)) {
            return 1;
        }
        if (stack.getMaxStackSize() == 1
                && machineType != SakuraMachineType.SAKURA_DREAMWEAVER
                && machineType != SakuraMachineType.SAKURA_REFLUENTOR) {
            return 1;
        }
        return slotLimit;
    }

    public void rebalanceInputsIfEnabled() {
        if (!autoBalance) {
            return;
        }
        if (machineType == SakuraMachineType.SAKURA_MIXER) {
            rebalanceMixerBottleSlots();
        } else if (machineType.supportsInputGridAutoBalance()) {
            rebalanceCalcinerInputSlots();
        } else if (machineType == SakuraMachineType.SAKURA_GERMINATOR) {
            rebalanceGerminatorCatalystSlots();
        }
    }

    public void rebalanceGerminatorCatalystSlots() {
        if (machineType != SakuraMachineType.SAKURA_GERMINATOR || !autoBalance || balancingInputSlots) {
            return;
        }
        int slotCount = catalystItems.getSlots();
        if (slotCount <= 1) {
            return;
        }
        balancingInputSlots = true;
        try {
            List<Integer> eligibleSlots = new ArrayList<>(slotCount);
            List<ItemStack> groupTemplates = new ArrayList<>();
            List<Integer> groupTotals = new ArrayList<>();

            for (int s = 0; s < slotCount; s++) {
                ItemStack st = catalystItems.getStackInSlot(s);
                if (ModItems.isPlaceholder(st)) {
                    continue;
                }
                eligibleSlots.add(s);
                if (st.isEmpty()) {
                    continue;
                }
                int found = -1;
                for (int g = 0; g < groupTemplates.size(); g++) {
                    if (ItemStack.isSameItemSameComponents(groupTemplates.get(g), st)) {
                        found = g;
                        break;
                    }
                }
                if (found >= 0) {
                    groupTotals.set(found, groupTotals.get(found) + st.getCount());
                } else {
                    groupTemplates.add(st.copyWithCount(1));
                    groupTotals.add(st.getCount());
                }
            }
            if (groupTemplates.isEmpty() || eligibleSlots.isEmpty()) {
                return;
            }
            int numGroups = groupTemplates.size();
            int[] allocatedSlots = new int[numGroups];
            int remainingSlots = eligibleSlots.size();

            for (int g = 0; g < numGroups; g++) {
                ItemStack tpl = groupTemplates.get(g);
                int limit = tpl.getMaxStackSize() == 1 ? 1 : upgradeStats.catalystLimit();
                int minSlots = Math.max(1, (groupTotals.get(g) + limit - 1) / limit);
                allocatedSlots[g] = Math.min(minSlots, remainingSlots);
                remainingSlots -= allocatedSlots[g];
            }
            while (remainingSlots > 0) {
                int bestGroup = -1;
                int bestPerSlot = 1;
                for (int g = 0; g < numGroups; g++) {
                    int total = groupTotals.get(g);
                    int curSlots = allocatedSlots[g];
                    if (curSlots <= 0 || curSlots >= total) {
                        continue;
                    }
                    int perSlot = (total + curSlots - 1) / curSlots;
                    if (perSlot > bestPerSlot) {
                        bestPerSlot = perSlot;
                        bestGroup = g;
                    }
                }
                if (bestGroup < 0) {
                    break;
                }
                allocatedSlots[bestGroup]++;
                remainingSlots--;
            }

            int cursor = 0;
            for (int g = 0; g < numGroups; g++) {
                ItemStack tpl = groupTemplates.get(g);
                int limit = tpl.getMaxStackSize() == 1 ? 1 : upgradeStats.catalystLimit();
                int total = groupTotals.get(g);
                int slots = allocatedSlots[g];
                if (slots <= 0) {
                    continue;
                }
                int base = total / slots;
                int rem = total % slots;
                for (int k = 0; k < slots && cursor < eligibleSlots.size(); k++) {
                    int count = Math.min(limit, base + (k < rem ? 1 : 0));
                    int targetSlot = eligibleSlots.get(cursor++);
                    catalystItems.setStackInSlot(targetSlot, count > 0 ? tpl.copyWithCount(count) : ItemStack.EMPTY);
                }
            }
            while (cursor < eligibleSlots.size()) {
                int targetSlot = eligibleSlots.get(cursor++);
                if (!catalystItems.getStackInSlot(targetSlot).isEmpty()) {
                    catalystItems.setStackInSlot(targetSlot, ItemStack.EMPTY);
                }
            }
            onInventoryChanged();
        } finally {
            balancingInputSlots = false;
        }
    }

    public void rebalanceCalcinerInputSlots() {
        if (!machineType.supportsInputGridAutoBalance()
                || !autoBalance || balancingInputSlots) {
            return;
        }
        int slotCount = inputItems.getSlots();
        if (slotCount <= 1) {
            return;
        }
        balancingInputSlots = true;
        try {
            List<Integer> eligibleSlots = new ArrayList<>(slotCount);
            List<ItemStack> groupTemplates = new ArrayList<>();
            List<Integer> groupTotals = new ArrayList<>();

            for (int s = 0; s < slotCount; s++) {
                ItemStack st = inputItems.getStackInSlot(s);
                if (ModItems.isPlaceholder(st)
                        || (machineType == SakuraMachineType.SAKURA_STARBREAKER
                        && (com.sakurarina.sakuramemorial.item.EnvironmentCardItem.isEnvironmentCard(st)
                        || com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isBlackHole(st)
                        || com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isWhiteHole(st)))) {
                    continue;
                }
                eligibleSlots.add(s);
                if (st.isEmpty()) {
                    continue;
                }
                int found = -1;
                for (int g = 0; g < groupTemplates.size(); g++) {
                    if (ItemStack.isSameItemSameComponents(groupTemplates.get(g), st)) {
                        found = g;
                        break;
                    }
                }
                if (found >= 0) {
                    groupTotals.set(found, groupTotals.get(found) + st.getCount());
                } else {
                    groupTemplates.add(st.copyWithCount(1));
                    groupTotals.add(st.getCount());
                }
            }
            if (groupTemplates.isEmpty() || eligibleSlots.isEmpty()) {
                return;
            }
            int numGroups = groupTemplates.size();
            int[] allocatedSlots = new int[numGroups];
            int remainingSlots = eligibleSlots.size();

            // Each group gets at least 1 slot (or enough slots to hold all items if capped
            // by stack limit)
            for (int g = 0; g < numGroups; g++) {
                ItemStack tpl = groupTemplates.get(g);
                int limit = tpl.getMaxStackSize() == 1 ? 1 : upgradeStats.itemInputLimit();
                int minSlots = Math.max(1, (groupTotals.get(g) + limit - 1) / limit);
                allocatedSlots[g] = Math.min(minSlots, remainingSlots);
                remainingSlots -= allocatedSlots[g];
            }
            // Greedily allocate remaining empty slots to the group with the highest
            // per-slot count
            while (remainingSlots > 0) {
                int bestGroup = -1;
                int bestPerSlot = 1;
                for (int g = 0; g < numGroups; g++) {
                    int total = groupTotals.get(g);
                    int curSlots = allocatedSlots[g];
                    if (curSlots <= 0 || curSlots >= total) {
                        continue;
                    }
                    int perSlot = (total + curSlots - 1) / curSlots;
                    if (perSlot > bestPerSlot) {
                        bestPerSlot = perSlot;
                        bestGroup = g;
                    }
                }
                if (bestGroup < 0) {
                    break;
                }
                allocatedSlots[bestGroup]++;
                remainingSlots--;
            }

            int cursor = 0;
            for (int g = 0; g < numGroups; g++) {
                ItemStack tpl = groupTemplates.get(g);
                int limit = tpl.getMaxStackSize() == 1 ? 1 : upgradeStats.itemInputLimit();
                int total = groupTotals.get(g);
                int slots = allocatedSlots[g];
                if (slots <= 0) {
                    continue;
                }
                int base = total / slots;
                int rem = total % slots;
                for (int k = 0; k < slots && cursor < eligibleSlots.size(); k++) {
                    int count = Math.min(limit, base + (k < rem ? 1 : 0));
                    int targetSlot = eligibleSlots.get(cursor++);
                    inputItems.setStackInSlot(targetSlot, count > 0 ? tpl.copyWithCount(count) : ItemStack.EMPTY);
                }
            }
            while (cursor < eligibleSlots.size()) {
                int targetSlot = eligibleSlots.get(cursor++);
                if (!inputItems.getStackInSlot(targetSlot).isEmpty()) {
                    inputItems.setStackInSlot(targetSlot, ItemStack.EMPTY);
                }
            }
            onInventoryChanged();
        } finally {
            balancingInputSlots = false;
        }
    }

    public void rebalanceMixerBottleSlots() {
        if (machineType != SakuraMachineType.SAKURA_MIXER || !autoBalance || balancingInputSlots
                || inputItems.getSlots() < 4) {
            return;
        }
        balancingInputSlots = true;
        try {
            ItemStack template = ItemStack.EMPTY;
            int total = 0;
            List<Integer> activeSlots = new ArrayList<>(3);
            for (int s = 1; s <= 3; s++) {
                ItemStack st = inputItems.getStackInSlot(s);
                if (ModItems.isPlaceholder(st)) {
                    continue;
                }
                activeSlots.add(s);
                if (!st.isEmpty()) {
                    if (template.isEmpty()) {
                        template = st.copyWithCount(1);
                    } else if (!ItemStack.isSameItemSameComponents(template, st)) {
                        return;
                    }
                    total += st.getCount();
                }
            }
            if (template.isEmpty() || total <= 0 || activeSlots.isEmpty()) {
                return;
            }
            int limit = getMixerBottleStackLimit(template);
            int slotCount = activeSlots.size();
            int base = total / slotCount;
            int rem = total % slotCount;
            for (int i = 0; i < slotCount; i++) {
                int c = Math.min(limit, base + (i < rem ? 1 : 0));
                inputItems.setStackInSlot(activeSlots.get(i), c > 0 ? template.copyWithCount(c) : ItemStack.EMPTY);
            }
            onInventoryChanged();
        } finally {
            balancingInputSlots = false;
        }
    }

    public ItemStack insertMixerBottleBalanced(ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !isMixerBottleValidForSlot(stack) || inputItems.getSlots() < 4) {
            return stack;
        }
        if (!autoBalance) {
            ItemStack remaining = stack.copy();
            for (int s = 1; s <= 3 && !remaining.isEmpty(); s++) {
                if (ModItems.isPlaceholder(inputItems.getStackInSlot(s))) {
                    continue;
                }
                remaining = inputItems.insertItem(s, remaining, simulate);
            }
            return remaining;
        }
        int limit = getMixerBottleStackLimit(stack);
        List<Integer> activeSlots = new ArrayList<>(3);
        int existingTotal = 0;
        int freeSpace = 0;
        for (int s = 1; s <= 3; s++) {
            ItemStack st = inputItems.getStackInSlot(s);
            if (ModItems.isPlaceholder(st)) {
                continue;
            }
            activeSlots.add(s);
            int c = st.getCount();
            existingTotal += c;
            freeSpace += Math.max(0, limit - c);
        }
        if (activeSlots.isEmpty()) {
            return stack;
        }
        int toInsert = Math.min(stack.getCount(), freeSpace);
        if (toInsert <= 0) {
            return stack;
        }
        if (!simulate) {
            balancingInputSlots = true;
            try {
                int total = existingTotal + toInsert;
                int slotCount = activeSlots.size();
                int base = total / slotCount;
                int rem = total % slotCount;
                ItemStack template = stack.copyWithCount(1);
                for (int i = 0; i < slotCount; i++) {
                    int n = Math.min(limit, base + (i < rem ? 1 : 0));
                    inputItems.setStackInSlot(activeSlots.get(i), n > 0 ? template.copyWithCount(n) : ItemStack.EMPTY);
                }
                onInventoryChanged();
            } finally {
                balancingInputSlots = false;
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

    private static boolean isSameActiveModule(ItemStack a, ItemStack b) {
        if (a.isEmpty() || b.isEmpty()) {
            return false;
        }
        if (ModuleRecipeGroups.isFilled(a) && ModuleRecipeGroups.isFilled(b)) {
            ResourceLocation ga = ModuleRecipeGroups.getRecipeGroup(a);
            ResourceLocation gb = ModuleRecipeGroups.getRecipeGroup(b);
            return ga != null && ga.equals(gb);
        }
        return ItemStack.isSameItemSameComponents(a, b);
    }

    private void handleFunctionSlotChanged() {
        if (loadingNbt) {
            return;
        }
        ItemStack current = functionSlot.getStackInSlot(0);
        if (!current.isEmpty()
                && machineType.isFunctionItemAllowed(current)
                && !ModuleRecipeGroups.isUnconfiguredFilled(current)) {
            if (lastActiveModule.isEmpty()) {
                lastActiveModule = current.copyWithCount(1);
                whitelistCacheDirty = true;
            } else if (!isSameActiveModule(current, lastActiveModule)) {
                lastActiveModule = current.copyWithCount(1);
                progress = 0;
                maxProgress = 0;
                whitelistCacheDirty = true;
            }
        }
        if (machineType == SakuraMachineType.SAKURA_FABRICATOR) {
            recalculateUpgrades(true);
        }
        onInventoryChanged();
        syncToClients();
    }

    /**
     * Called by menu slots whenever the player mutates an ItemStack in-place
     * (split, merge, place, take),
     * ensuring the chunk is always marked dirty so data is never lost on chunk
     * unload or world save.
     */
    public void onMenuSlotChanged(boolean isFunctionSlot, boolean isUpgradeSlot) {
        if (isUpgradeSlot) {
            onUpgradesChanged();
        } else if (isFunctionSlot) {
            handleFunctionSlotChanged();
        } else {
            onInventoryChanged();
        }
    }

    public int getEffectiveFluidCapacity() {
        int base = upgradeStats.fluidCapacity();
        return machineType == SakuraMachineType.SAKURA_COLLAPSOR ? base * 4 : base;
    }

    /**
     * Draconic module tier (0..3) in the function slot of the Sakura Fabricator,
     * or -1.
     * Used for the Draconic + Ultimate Energy Card energy overdrive.
     */
    private int getDraconicEnergyModuleTier() {
        if (machineType != SakuraMachineType.SAKURA_FABRICATOR || functionSlot == null
                || functionSlot.getSlots() == 0) {
            return -1;
        }
        return com.sakurarina.sakuramemorial.compat.external.DraconicEvolutionCompat
                .getMoldTier(functionSlot.getStackInSlot(0));
    }

    /**
     * Energy above the new (lower) capacity after a module / Ultimate Energy Card
     * is removed:
     * first try to give it back to the connected ME network (even if currently
     * unpowered so empty
     * energy cells can absorb it); anything the network cannot hold is voided
     * (the caller clamps storedEnergy to maxEnergy, so it never goes negative or
     * overflows).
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
        if (machineType.hasSecondaryInputFluidTank()) {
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

    public void syncToClients() {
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
        if (upgradeStats.hasAeOutput() && aeExportFirst && level.getGameTime() % 10L == 0L) {
            pushOutputsToAeOnRecipeComplete();
        }
        updateWorkingBlockState(worked);

        return (worked || machineType == SakuraMachineType.SAKURA_GENERATOR)
                ? TickRateModulation.URGENT
                : TickRateModulation.IDLE;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) {
            return;
        }
        onNeighborRedstoneChanged();
        if (machineType.hasBatterySlot() && machineType != SakuraMachineType.SAKURA_GENERATOR) {
            pullBatterySlotPower(1);
        }
        if (autoInput || autoOutput) {
            int autoIoInterval = com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getMachineAutoIoIntervalTicks();
            if (++autoIoTickCounter >= autoIoInterval) {
                autoIoTickCounter = 0;
                tickAutoIo();
            }
        } else {
            autoIoTickCounter = 0;
        }
        if (mainNode.isReady()) {
            return;
        }
        boolean worked = tickProcessing(1);
        updateWorkingBlockState(worked);
    }

    // ==================== Redstone Control, Auto-Balance & 16-Slot Recipe
    // Whitelist ====================

    public RedstoneControlMode getRedstoneMode() {
        return redstoneMode;
    }

    public void setRedstoneMode(RedstoneControlMode mode) {
        if (mode == null) {
            mode = RedstoneControlMode.IGNORE;
        }
        if (this.redstoneMode != mode) {
            this.redstoneMode = mode;
            if (mode != RedstoneControlMode.PULSE) {
                this.pulsePending = false;
            }
            if (level != null && !level.isClientSide) {
                this.lastRedstonePowered = level.hasNeighborSignal(worldPosition);
            }
            setChanged();
            wakeTicking();
            syncToClients();
        }
    }

    public void cycleRedstoneMode(boolean forward) {
        setRedstoneMode(forward ? redstoneMode.next() : redstoneMode.previous());
    }

    public void onNeighborRedstoneChanged() {
        if (level == null || level.isClientSide) {
            return;
        }
        boolean powered = level.hasNeighborSignal(worldPosition);
        if (powered && !lastRedstonePowered) {
            if (redstoneMode == RedstoneControlMode.PULSE) {
                pulsePending = true;
                setChanged();
                wakeTicking();
            } else if (redstoneMode == RedstoneControlMode.HIGH) {
                wakeTicking();
            }
        } else if (!powered && lastRedstonePowered && redstoneMode == RedstoneControlMode.LOW) {
            wakeTicking();
        }
        lastRedstonePowered = powered;
    }

    public boolean canWorkByRedstone() {
        if (level == null) {
            return true;
        }
        return switch (redstoneMode) {
            case IGNORE -> true;
            case HIGH -> level.hasNeighborSignal(worldPosition);
            case LOW -> !level.hasNeighborSignal(worldPosition);
            case PULSE -> pulsePending || progress > 0;
        };
    }

    public boolean isAutoBalance() {
        return machineType.supportsAutoBalance() && autoBalance;
    }

    public void setAutoBalance(boolean autoBalance) {
        if (!machineType.supportsAutoBalance()) {
            return;
        }
        if (this.autoBalance != autoBalance) {
            this.autoBalance = autoBalance;
            if (autoBalance) {
                rebalanceInputsIfEnabled();
            }
            setChanged();
            wakeTicking();
            syncToClients();
        }
    }

    public ItemStackHandler getWhitelistItems() {
        return whitelistItems;
    }

    public ItemStack getWhitelistStack(int slot) {
        if (slot < 0 || slot >= WHITELIST_SLOTS) {
            return ItemStack.EMPTY;
        }
        return whitelistItems.getStackInSlot(slot);
    }

    public void setWhitelistSlot(int slot, ItemStack stack) {
        if (slot < 0 || slot >= WHITELIST_SLOTS) {
            return;
        }
        ItemStack ghost = (stack == null || stack.isEmpty()) ? ItemStack.EMPTY : stack.copyWithCount(1);
        whitelistItems.setStackInSlot(slot, ghost);
        whitelistCacheDirty = true;
        setChanged();
        wakeTicking();
        syncToClients();
    }

    public boolean hasActiveWhitelist() {
        for (int i = 0; i < WHITELIST_SLOTS; i++) {
            if (!whitelistItems.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public int getWhitelistActiveCount() {
        int count = 0;
        for (int i = 0; i < WHITELIST_SLOTS; i++) {
            if (!whitelistItems.getStackInSlot(i).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public boolean isWhitelistMatchComponents() {
        return whitelistMatchComponents;
    }

    public void setWhitelistMatchComponents(boolean matchComponents) {
        if (this.whitelistMatchComponents != matchComponents) {
            this.whitelistMatchComponents = matchComponents;
            this.whitelistCacheDirty = true;
            setChanged();
            wakeTicking();
            syncToClients();
        }
    }

    public boolean isWorking() {
        return isWorking;
    }

    public boolean isForceOneTick() {
        return upgradeStats.forceOneTick();
    }

    public ItemStack getActiveTargetItem() {
        return activeTargetItem;
    }

    public String getActiveTargetName() {
        return activeTargetName;
    }

    private void recordPendingTarget(List<ItemStack> items, Optional<FluidStack> fluid) {
        if (items != null) {
            for (ItemStack st : items) {
                if (st != null && !st.isEmpty()) {
                    pendingTargetItem = st.copyWithCount(1);
                    pendingTargetName = "";
                    return;
                }
            }
        }
        if (fluid != null && fluid.isPresent() && !fluid.get().isEmpty()) {
            pendingTargetItem = ItemStack.EMPTY;
            pendingTargetName = fluid.get().getHoverName().getString();
        }
    }

    private void ensureWhitelistCacheUpToDate() {
        if (level == null) {
            return;
        }
        long currentGen = GlobalRecipeSortCache.getGeneration();
        if (!whitelistCacheDirty && cachedRecipeGeneration == currentGen) {
            return;
        }
        rebuildWhitelistCache(currentGen);
    }

    private void rebuildWhitelistCache(long currentGen) {
        if (level == null) {
            return;
        }
        ItemStack fnItem = functionSlot.getStackInSlot(0);
        List<RecipeHolder<SakuraMachineRecipe>> allSorted = GlobalRecipeSortCache.getSortedSakuraRecipes(level,
                machineType);

        for (int s = 0; s < WHITELIST_SLOTS; s++) {
            ItemStack target = whitelistItems.getStackInSlot(s);
            if (target.isEmpty()) {
                cachedWhitelistRecipes[s] = List.of();
                continue;
            }
            List<RecipeHolder<SakuraMachineRecipe>> matches = null;
            for (RecipeHolder<SakuraMachineRecipe> holder : allSorted) {
                SakuraMachineRecipe r = holder.value();
                if (machineType.hasFunctionSlot()
                        && !SakuraMachineRecipe.matchesMold(r.resolveEffectiveMoldId(), fnItem)) {
                    continue;
                }
                boolean outMatch = false;
                for (ItemStack out : r.itemOutputs()) {
                    if (GlobalRecipeSortCache.matchesWhitelistTarget(out, target, whitelistMatchComponents)) {
                        outMatch = true;
                        break;
                    }
                }
                if (!outMatch && r.fluidOutput().isPresent()
                        && GlobalRecipeSortCache.matchesWhitelistFluidTarget(r.fluidOutput().get(), target)) {
                    outMatch = true;
                }
                if (!outMatch && r.genericKeyOutputs() != null) {
                    for (GenericStack gs : r.genericKeyOutputs()) {
                        if (gs != null && GlobalRecipeSortCache.matchesWhitelistGenericKeyTarget(gs.what(), target)) {
                            outMatch = true;
                            break;
                        }
                    }
                }
                if (!outMatch) {
                    for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : r.allChemicalOutputs()) {
                        AEKey chemKey = PhasorChemicalBridge.createAeKeyById(cs.chemicalId());
                        if (chemKey != null && GlobalRecipeSortCache.matchesWhitelistGenericKeyTarget(chemKey, target)) {
                            outMatch = true;
                            break;
                        }
                    }
                }
                if (outMatch) {
                    if (matches == null) {
                        matches = new ArrayList<>(2);
                    }
                    matches.add(holder);
                }
            }
            cachedWhitelistRecipes[s] = (matches == null) ? List.of() : List.copyOf(matches);
        }
        whitelistCacheDirty = false;
        cachedRecipeGeneration = currentGen;
    }

    // ==================== 6-Side IO Configuration & Auto Input/Output
    // ====================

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
                    if (simExtract.isEmpty() || ModItems.isPlaceholder(simExtract)) {
                        continue;
                    }
                    if (machineType == SakuraMachineType.SAKURA_GALVANIZER && !isChargeableAndNotFull(simExtract)) {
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
                if (moved && machineType.supportsInputGridAutoBalance() && autoBalance) {
                    rebalanceCalcinerInputSlots();
                }
            }
        }

        // 2. Fluids
        if (machineType.hasFluidInput()) {
            int space = inputFluidTank.getSpace();
            if (space > 0) {
                IFluidHandler neighborFluid = level.getCapability(Capabilities.FluidHandler.BLOCK, neighborPos,
                        neighborSide);
                if (neighborFluid != null) {
                    int maxDrain = Math.min(space, 16_000);
                    FluidStack simDrain = inputFluidTank.isEmpty()
                            ? neighborFluid.drain(maxDrain, IFluidHandler.FluidAction.SIMULATE)
                            : neighborFluid.drain(inputFluidTank.getFluid().copyWithAmount(maxDrain),
                                    IFluidHandler.FluidAction.SIMULATE);
                    if (!simDrain.isEmpty()) {
                        int simFill = inputFluidTank.fill(simDrain, IFluidHandler.FluidAction.SIMULATE);
                        if (simFill > 0) {
                            FluidStack actualDrain = neighborFluid.drain(simDrain.copyWithAmount(simFill),
                                    IFluidHandler.FluidAction.EXECUTE);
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
        if (chemicalHandler != null
                && PhasorChemicalBridge.autoPullChemical(level, neighborPos, neighborSide, chemicalHandler)) {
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
        ItemStackHandler pushSource = (machineType == SakuraMachineType.SAKURA_GALVANIZER) ? inputItems : outputItems;
        if (pushSource.getSlots() > 0) {
            IItemHandler neighborInv = level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, neighborSide);
            if (neighborInv != null) {
                int remainingBudget = Math.max(64, upgradeStats.itemInputLimit());
                for (int slot = 0; slot < pushSource.getSlots() && remainingBudget > 0; slot++) {
                    ItemStack available = pushSource.getStackInSlot(slot);
                    if (available.isEmpty() || ModItems.isPlaceholder(available)) {
                        continue;
                    }
                    if (machineType == SakuraMachineType.SAKURA_GALVANIZER && !isChargeableAndFull(available)) {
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
            IFluidHandler neighborFluid = level.getCapability(Capabilities.FluidHandler.BLOCK, neighborPos,
                    neighborSide);
            if (neighborFluid != null) {
                int maxPush = Math.min(outputFluidTank.getFluidAmount(), 16_000);
                FluidStack toPush = outputFluidTank.getFluid().copyWithAmount(maxPush);
                int simFill = neighborFluid.fill(toPush, IFluidHandler.FluidAction.SIMULATE);
                if (simFill > 0) {
                    int actualFill = neighborFluid.fill(outputFluidTank.getFluid().copyWithAmount(simFill),
                            IFluidHandler.FluidAction.EXECUTE);
                    if (actualFill > 0) {
                        outputFluidTank.drain(actualFill, IFluidHandler.FluidAction.EXECUTE);
                        moved = true;
                    }
                }
            }
        }

        // 3. Chemicals (Sakura Phasor + Mekanism only)
        if (chemicalHandler != null
                && PhasorChemicalBridge.autoPushChemical(level, neighborPos, neighborSide, chemicalHandler)) {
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
            long maxPull = Math.min(missing,
                    MachineUpgradeStats.saturatedMultiply(upgradeStats.maxEnergyIo(), Math.max(1L, ticks)));
            double extracted = energyService.extractAEPower((double) maxPull, Actionable.MODULATE,
                    PowerMultiplier.CONFIG);
            if (extracted > 0.0) {
                storedEnergy = Math.min(maxEnergy,
                        MachineUpgradeStats.saturatedAdd(storedEnergy, Math.round(extracted)));
                setChanged();
            }
        }
    }

    public static boolean isBatterySlotAllowed(SakuraMachineType type, ItemStack stack) {
        if (ModItems.isPlaceholder(stack)) {
            return true;
        }
        if (type == SakuraMachineType.SAKURA_GENERATOR) {
            return isChargeableBatteryItem(stack);
        }
        // Reject all Sakura Memorial power-storing items (tools, weapons, armor, staff, portable cells, etc.)
        // from non-Generator machine battery slots, EXCEPT Sakura Memorial Energy Cells.
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (itemId != null
                && com.sakurarina.sakuramemorial.SakuraMemorial.MOD_ID.equals(itemId.getNamespace())
                && !(stack.getItem() instanceof com.sakurarina.sakuramemorial.item.SakuraEnergyCellBlockItem)) {
            return false;
        }
        return isBatteryItem(stack);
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

    public static boolean isCreativeAeEnergyCell(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.getItem() instanceof BlockItem blockItem
                && blockItem.getBlock() instanceof CreativeEnergyCellBlock) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id != null) {
            String ns = id.getNamespace();
            String path = id.getPath();
            if (("ae2".equals(ns) || "megacells".equals(ns) || "appflux".equals(ns)
                    || "extendedae".equals(ns) || "advanced_ae".equals(ns))
                    && path.contains("creative") && path.contains("energy_cell")) {
                return true;
            }
        }
        return false;
    }

    public static boolean isBatteryItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (isCreativeAeEnergyCell(stack)) {
            return true;
        }
        if (stack.getItem() instanceof IAEItemPowerStorage aeItem) {
            // Note: AE2's EnergyCellBlockItem & AEBasePoweredItem return AccessRestriction.WRITE from getPowerFlow()
            // (used by AE2 Charger), yet still support extractAEPower(). Allow any non-NO_ACCESS AE power storage.
            AccessRestriction flow = aeItem.getPowerFlow(stack);
            if (aeItem.getAEMaxPower(stack) > 0.0 && flow != AccessRestriction.NO_ACCESS) {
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
        if (stack.isEmpty() || ModItems.isPlaceholder(stack)) {
            return;
        }
        if (isCreativeAeEnergyCell(stack)) {
            storedEnergy = maxEnergy;
            setChanged();
            if (!isWorking) {
                wakeTicking();
            }
            return;
        }
        long maxPullAe = Math.min(missing,
                MachineUpgradeStats.saturatedMultiply(upgradeStats.maxEnergyIo(), Math.max(1L, ticks)));
        if (maxPullAe <= 0L) {
            return;
        }
        if (stack.getItem() instanceof IAEItemPowerStorage aeItem) {
            AccessRestriction flow = aeItem.getPowerFlow(stack);
            if (flow != AccessRestriction.NO_ACCESS && aeItem.getAECurrentPower(stack) > 0.0) {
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
        if (stack.isEmpty() || ModItems.isPlaceholder(stack)) {
            return;
        }
        long maxPushAe = Math.min(storedEnergy,
                MachineUpgradeStats.saturatedMultiply(upgradeStats.maxEnergyIo(), Math.max(1L, ticks)));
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

    private void exportItemsAndFluidToAe(ItemStackHandler itemHandler, FluidTank fluidTank, boolean hasFluid,
            int chemicalTankIndex) {
        IGrid grid = mainNode.getGrid();
        if (grid == null || !grid.getEnergyService().isNetworkPowered()) {
            return;
        }
        MEStorage storage = grid.getStorageService().getInventory();
        boolean changed = false;

        for (int i = 0; i < itemHandler.getSlots(); i++) {
            ItemStack stack = itemHandler.getStackInSlot(i);
            if (stack.isEmpty() || ModItems.isPlaceholder(stack)) {
                continue;
            }
            AEItemKey key = AEItemKey.of(stack);
            if (key == null) {
                continue;
            }
            long inserted = insertIntoCpusThenMe(grid, storage, key, stack.getCount());
            if (inserted > 0) {
                itemHandler.extractItem(i, (int) Math.min(stack.getCount(), inserted), false);
                changed = true;
            }
        }

        if (hasFluid && !fluidTank.isEmpty()) {
            FluidStack fluid = fluidTank.getFluid();
            AEFluidKey fluidKey = AEFluidKey.of(fluid);
            if (fluidKey != null) {
                long inserted = insertIntoCpusThenMe(grid, storage, fluidKey, fluid.getAmount());
                if (inserted > 0) {
                    fluidTank.drain((int) Math.min(fluid.getAmount(), inserted), IFluidHandler.FluidAction.EXECUTE);
                    changed = true;
                }
            }
        }

        // Chemical export to AE network strictly checks whether Applied Mekanistics
        // (appmek) is loaded.
        if (chemicalHandler != null && chemicalTankIndex >= 0
                && PhasorChemicalBridge.exportChemicalToAe(chemicalHandler, chemicalTankIndex, grid, storage, actionSource)) {
            changed = true;
        }

        if (changed) {
            setChanged();
            syncToClients();
        }
    }

    /**
     * Triggered automatically ONLY when a recipe finishes and the AE Output Card is
     * installed.
     * Any items/fluids/chemicals that cannot fit into the AE network remain safely
     * in the output slots/tanks.
     */
    private void pushOutputsToAeOnRecipeComplete() {
        if (!upgradeStats.hasAeOutput() || !aeExportFirst) {
            return;
        }
        exportItemsAndFluidToAe(outputItems, outputFluidTank, machineType.hasFluidOutput(),
                IPhasorChemicalHandler.OUTPUT_TANK);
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
            long inserted = insertIntoCpusThenMe(grid, storage, stack.what(), stack.amount());
            if (inserted > 0L) {
                inv.extract(i, stack.what(), inserted, Actionable.MODULATE);
                changed = true;
            }
        }
        if (changed) {
            setChanged();
            syncToClients();
        }
    }

    /**
     * Triggered by the client GUI manual export buttons (only allowed when AE
     * Output Card is installed).
     */
    public void manualExportToAe(boolean exportInput) {
        if (level == null || level.isClientSide || !upgradeStats.hasAeOutput()) {
            return;
        }
        if (exportInput) {
            exportItemsAndFluidToAe(inputItems, inputFluidTank, machineType.hasFluidInput(),
                    IPhasorChemicalHandler.INPUT_TANK);
            if (machineType.hasSecondaryInputFluidTank()) {
                exportItemsAndFluidToAe(inputItems, inputFluidTank2, true, IPhasorChemicalHandler.INPUT_TANK_2);
            }
            if (inputGenericKeys != null) {
                exportGenericKeysToAe(inputGenericKeys);
            }
        } else {
            exportItemsAndFluidToAe(outputItems, outputFluidTank, machineType.hasFluidOutput(),
                    IPhasorChemicalHandler.OUTPUT_TANK);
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
     * 0 = input fluid 1, 1 = output fluid 1, 2 = input chemical 1, 3 = output
     * chemical 1,
     * 4 = input fluid 2, 5 = output fluid 2, 6 = input chemical 2, 7 = output
     * chemical 2.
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
                if (machineType.hasSecondaryInputFluidTank() && !inputFluidTank2.isEmpty()) {
                    inputFluidTank2.setFluid(FluidStack.EMPTY);
                    if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                        genCoolantTicks = 0;
                        genCoolantMultiplierTenths = 10;
                    }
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
            default -> {
            }
        }
    }

    /**
     * Handles direct GUI click on a fluid or chemical tank while holding a
     * container item on cursor.
     * - Left-click (isExtract = false): insert into tank (rejected on output
     * tanks).
     * - Right-click (isExtract = true): extract from tank.
     * - Normal click: up to 1,000 mB (or 1 bucket/bottle). Shift-click: transfer as
     * much as possible.
     */
    /**
     * Interacts a Dreamweaver generic AEKey slot with any fluid container item on cursor.
     * Returns {@code true} if the carried item is a fluid container (handled or rejected),
     * or {@code false} if the carried item is NOT a fluid container (so non-fluid items are ignored).
     */
    private boolean interactGenericKeySlotWithFluidContainer(
            DistinctGenericKeyInv targetKeyInv,
            int keySlot,
            boolean isOutputKey,
            net.minecraft.server.level.ServerPlayer player,
            AbstractContainerMenu menu,
            boolean isExtract,
            boolean isShift) {
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty() || keySlot < 0 || keySlot >= targetKeyInv.size()) {
            return false;
        }
        ItemStack probe = carried.copyWithCount(1);
        if (net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(probe).isEmpty()) {
            return false;
        }
        if (!isExtract) {
            // Left-click: insert fluid from container into input AEKey slot
            if (isOutputKey) {
                return true;
            }
            int maxIterations = isShift ? carried.getCount() : 1;
            int transferPerUse = isShift ? Integer.MAX_VALUE : 1000;
            for (int iter = 0; iter < maxIterations; iter++) {
                ItemStack current = menu.getCarried();
                if (current.isEmpty()) {
                    break;
                }
                ItemStack single = current.copyWithCount(1);
                var handlerOpt = net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(single);
                if (handlerOpt.isEmpty()) {
                    break;
                }
                var handler = handlerOpt.get();
                FluidStack simDrain = handler.drain(transferPerUse, IFluidHandler.FluidAction.SIMULATE);
                if (simDrain.isEmpty()) {
                    break;
                }
                appeng.api.stacks.AEFluidKey fluidKey = appeng.api.stacks.AEFluidKey.of(simDrain);
                appeng.api.stacks.AEKey existingKey = targetKeyInv.getKey(keySlot);
                if (existingKey != null && !existingKey.equals(fluidKey)) {
                    break;
                }
                int otherSlot = targetKeyInv.findSlot(fluidKey);
                if (otherSlot >= 0 && otherSlot != keySlot) {
                    break;
                }
                long canInsert = targetKeyInv.insert(keySlot, fluidKey, simDrain.getAmount(), Actionable.SIMULATE);
                if (canInsert <= 0L) {
                    break;
                }
                FluidStack drained = handler.drain((int) Math.min(Integer.MAX_VALUE, canInsert),
                        IFluidHandler.FluidAction.EXECUTE);
                if (drained.isEmpty()) {
                    break;
                }
                targetKeyInv.insert(keySlot, fluidKey, drained.getAmount(), Actionable.MODULATE);
                ItemStack resultContainer = handler.getContainer();
                current.shrink(1);
                if (current.isEmpty()) {
                    menu.setCarried(resultContainer);
                } else if (!resultContainer.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(resultContainer);
                }
                setChanged();
                onFluidChanged();
            }
            return true;
        } else {
            // Right-click: extract fluid from AEKey slot into fluid container
            appeng.api.stacks.AEKey existingKey = targetKeyInv.getKey(keySlot);
            if (!(existingKey instanceof appeng.api.stacks.AEFluidKey fk)) {
                return true;
            }
            int maxIterations = isShift ? carried.getCount() : 1;
            int transferPerUse = isShift ? Integer.MAX_VALUE : 1000;
            for (int iter = 0; iter < maxIterations; iter++) {
                long avail = targetKeyInv.getAmount(keySlot);
                if (avail <= 0L) {
                    break;
                }
                ItemStack current = menu.getCarried();
                if (current.isEmpty()) {
                    break;
                }
                ItemStack single = current.copyWithCount(1);
                var handlerOpt = net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(single);
                if (handlerOpt.isEmpty()) {
                    break;
                }
                var handler = handlerOpt.get();
                int req = (int) Math.min(transferPerUse, Math.min(Integer.MAX_VALUE, avail));
                int simFill = handler.fill(fk.toStack(req), IFluidHandler.FluidAction.SIMULATE);
                if (simFill <= 0) {
                    break;
                }
                long extracted = targetKeyInv.extract(keySlot, fk, simFill, Actionable.MODULATE);
                if (extracted <= 0L) {
                    break;
                }
                handler.fill(fk.toStack((int) Math.min(Integer.MAX_VALUE, extracted)),
                        IFluidHandler.FluidAction.EXECUTE);
                ItemStack resultContainer = handler.getContainer();
                current.shrink(1);
                if (current.isEmpty()) {
                    menu.setCarried(resultContainer);
                } else if (!resultContainer.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(resultContainer);
                }
                setChanged();
                onFluidChanged();
            }
            return true;
        }
    }

    public void interactTankWithCarriedItem(
            net.minecraft.server.level.ServerPlayer player,
            AbstractContainerMenu menu,
            int tankKind,
            boolean isExtract,
            boolean isShift) {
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
            boolean tankExists = switch (chemTank) {
                case IPhasorChemicalHandler.INPUT_TANK -> machineType.getChemicalInX() >= 0;
                case IPhasorChemicalHandler.OUTPUT_TANK -> machineType.getChemicalOutX() >= 0;
                case IPhasorChemicalHandler.INPUT_TANK_2, IPhasorChemicalHandler.OUTPUT_TANK_2 -> machineType.hasDualChemicalTanks();
                default -> false;
            };
            if (!tankExists) {
                return;
            }
            PhasorChemicalBridge.interactChemicalTankWithCarriedItem(
                    chemicalHandler, chemTank, isOutput, machineType.hasDualChemicalTanks(),
                    player, menu, isExtract, isShift);
            return;
        }

        // Dreamweaver generic AEKey slots (100..115 input, 116..131 output):
        // Fluid containers interact with AEFluidKey; chemical containers interact with MekanismKey;
        // all other items are strictly ignored.
        int genericTotal = DistinctGenericKeyInv.SLOT_COUNT * 2;
        if (tankKind >= 100 && tankKind < 100 + genericTotal && machineType.hasGenericKeySlots()) {
            boolean isOutputKey = tankKind >= 100 + DistinctGenericKeyInv.SLOT_COUNT;
            int keySlot = isOutputKey
                    ? (tankKind - (100 + DistinctGenericKeyInv.SLOT_COUNT))
                    : (tankKind - 100);
            DistinctGenericKeyInv targetKeyInv = isOutputKey ? outputGenericKeys : inputGenericKeys;
            if (targetKeyInv != null && !carried.isEmpty()) {
                if (interactGenericKeySlotWithFluidContainer(targetKeyInv, keySlot, isOutputKey, player, menu, isExtract, isShift)) {
                    return;
                }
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
            case 4 -> machineType.hasSecondaryInputFluidTank() ? inputFluidTank2 : null;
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
                            targetTank.fill(
                                    new FluidStack(net.minecraft.world.level.material.Fluids.WATER, count * 250),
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
                                    net.minecraft.world.item.Items.POTION,
                                    net.minecraft.world.item.alchemy.Potions.WATER);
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
                int filled = itemCap.fill(targetTank.getFluid().copyWithAmount(attempt),
                        IFluidHandler.FluidAction.EXECUTE);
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

    private boolean isFluidAllowedForInputTank(FluidTank targetTank, @Nullable FluidTank otherInputTank,
            FluidStack stack) {
        if (stack.isEmpty() || !targetTank.isFluidValid(stack)) {
            return false;
        }
        if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
            if (targetTank == inputFluidTank) {
                return com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedFluidFuel(stack);
            }
            if (targetTank == inputFluidTank2) {
                return com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedCoolant(stack);
            }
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
        if (!canWorkByRedstone()) {
            return false;
        }
        if (machineType == SakuraMachineType.SAKURA_GALVANIZER) {
            boolean worked = tickOmniGalvanizer(ticks);
            if (redstoneMode == RedstoneControlMode.PULSE && pulsePending) {
                pulsePending = false;
                setChanged();
            }
            return worked;
        }
        if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
            boolean worked = tickSakuraGenerator(ticks);
            if (redstoneMode == RedstoneControlMode.PULSE && pulsePending && genBurnTicks > 0) {
                pulsePending = false;
                setChanged();
            }
            return worked;
        }
        if (machineType == SakuraMachineType.SAKURA_STARBREAKER) {
            return tickStarbreaker(ticks);
        }

        // Removing the module temporarily (AIR) pauses the machine WITHOUT resetting
        // progress
        if (machineType.hasFunctionSlot() && functionSlot.getStackInSlot(0).isEmpty()) {
            return false;
        }

        pendingTargetItem = ItemStack.EMPTY;
        pendingTargetName = "";
        Optional<ResolvedTask> maybeTask = findActiveTask();
        if (maybeTask.isEmpty()) {
            activeTargetItem = ItemStack.EMPTY;
            activeTargetName = "";
            if (redstoneMode == RedstoneControlMode.PULSE && pulsePending) {
                pulsePending = false;
                setChanged();
            }
            if (progress != 0 || maxProgress != 0) {
                progress = 0;
                maxProgress = 0;
                setChanged();
            }
            return false;
        }

        if (!pendingTargetItem.isEmpty() || !pendingTargetName.isEmpty()) {
            activeTargetItem = pendingTargetItem;
            activeTargetName = pendingTargetName;
        }

        if (redstoneMode == RedstoneControlMode.PULSE && pulsePending && this.progress == 0) {
            pulsePending = false;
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

    /**
     * Right-click interaction with {@link ModItems#FATHOMLESS_COIN}: atomically consumes remaining
     * AE energy for 1 processing cycle (scaled by installed Parallel Cards) and completes it
     * immediately without consuming the coin on failure.
     */
    public boolean tryInstantCompleteWithCoin(Player player, ItemStack coinStack) {
        if (level == null || level.isClientSide || coinStack.isEmpty()) {
            return false;
        }
        if (machineType == SakuraMachineType.SAKURA_GENERATOR
                || machineType == SakuraMachineType.SAKURA_GALVANIZER) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.fathomless_coin.unsupported"), true);
            return false;
        }

        recalculateUpgrades(false);

        if (machineType == SakuraMachineType.SAKURA_STARBREAKER) {
            return tryInstantCompleteStarbreaker(player, coinStack);
        }

        if (machineType.hasFunctionSlot() && functionSlot.getStackInSlot(0).isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.fathomless_coin.idle"), true);
            return false;
        }

        Optional<ResolvedTask> maybeTask = findActiveTask();
        if (maybeTask.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.fathomless_coin.idle"), true);
            return false;
        }

        ResolvedTask task = maybeTask.get();
        double fullEnergy = upgradeStats.effectiveEnergy(task.baseEnergy(), task.batchCount());
        double remainingEnergy = (this.maxProgress > 0 && this.progress > 0)
                ? Math.max(0.0, fullEnergy * (1.0 - (double) this.progress / (double) this.maxProgress))
                : fullEnergy;

        if (!consumeEnergy(remainingEnergy)) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.fathomless_coin.no_energy"), true);
            return false;
        }

        task.complete();
        pushOutputsToAeOnRecipeComplete();
        this.progress = 0;
        this.maxProgress = 0;
        if (redstoneMode == RedstoneControlMode.PULSE && pulsePending) {
            pulsePending = false;
        }
        if (!player.getAbilities().instabuild) {
            coinStack.shrink(1);
        }
        level.playSound(null, worldPosition,
                com.sakurarina.sakuramemorial.sound.ModSounds.MACHINE_INTERACT.get(),
                net.minecraft.sounds.SoundSource.BLOCKS, 0.9F, 1.0F);
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.fathomless_coin.success", task.batchCount()), true);
        setChanged();
        syncToClients();
        return true;
    }

    private boolean tryInstantCompleteStarbreaker(Player player, ItemStack coinStack) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return false;
        }
        ItemStack rawTool = functionSlot.getStackInSlot(0);
        if (ModuleRecipeGroups.hasRecipeGroup(rawTool, ModuleRecipeGroups.VANILLA_TOOL_RIGHT_CLICK)) {
            return tickStarbreakerRightClick(serverLevel, 10000);
        }
        if (ModuleRecipeGroups.hasRecipeGroup(rawTool, ModuleRecipeGroups.WAXING)) {
            return tickStarbreakerWaxing(10000);
        }
        var specialMode = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.detectMode(rawTool);
        if (specialMode != com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.SpecialMode.NONE) {
            return tryInstantCompleteStarbreakerSpecial(player, coinStack, serverLevel, specialMode, rawTool);
        }

        ItemStack virtualTool = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper
                .createVirtualToolCopy(rawTool);
        int slotCount = Math.min(16, inputItems.getSlots());
        int parallel = Math.max(1, upgradeStats.parallelCount());
        double minPerBlock = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getStarbreakerMinEnergyPerBlock();

        record SlotPlan(int slot, int count, List<ItemStack> drops, BlockState state, boolean correctTool) {}
        List<SlotPlan> plans = new ArrayList<>();
        double totalNeeded = 0.0;
        int totalBatches = 0;

        for (int s = 0; s < slotCount; s++) {
            ItemStack inStack = inputItems.getStackInSlot(s);
            if (inStack.isEmpty() || ModItems.isPlaceholder(inStack)
                    || com.sakurarina.sakuramemorial.item.EnvironmentCardItem.isEnvironmentCard(inStack)) {
                continue;
            }
            BlockState targetState = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper
                    .resolveBreakableBlock(level, worldPosition, inStack);
            if (targetState == null) {
                continue;
            }
            var plan = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper
                    .computeBreakPlan(level, worldPosition, targetState, virtualTool);
            if (!plan.breakable()) {
                continue;
            }
            int effDuration = Math.max(1, upgradeStats.effectiveDuration(plan.baseTicks()));
            double rawPerBlock = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper.BASE_ENERGY_PER_TICK_PER_SLOT
                    * upgradeStats.powerMultiplier() * (double) effDuration;
            double perBlockEnergy = (!Double.isFinite(rawPerBlock) || rawPerBlock < 0.0)
                    ? (Double.MAX_VALUE / 4.0)
                    : Math.min(Double.MAX_VALUE / 4.0, Math.max(minPerBlock, rawPerBlock));

            int maxBatch = Math.max(1, Math.min(parallel, inStack.getCount()));
            int sampleCount = Math.min(maxBatch, 64);
            List<ItemStack> sampleDrops = new ArrayList<>();
            int fitCount = 0;
            for (int b = 0; b < sampleCount; b++) {
                List<ItemStack> rolled = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper
                        .rollBlockDrops(serverLevel, worldPosition, targetState, virtualTool, plan.correctTool());
                if (!rolled.isEmpty()) {
                    List<ItemStack> combined = new ArrayList<>(sampleDrops.size() + rolled.size());
                    combined.addAll(sampleDrops);
                    combined.addAll(rolled);
                    if (!canFitOutputs(combined, Optional.empty())) {
                        break;
                    }
                    sampleDrops = combined;
                }
                fitCount++;
            }
            List<ItemStack> slotDrops = sampleDrops;
            if (fitCount == sampleCount && maxBatch > sampleCount) {
                if (sampleDrops.isEmpty()) {
                    fitCount = maxBatch;
                } else {
                    int lo = sampleCount;
                    int hi = maxBatch;
                    int best = sampleCount;
                    List<ItemStack> bestScaled = sampleDrops;
                    while (lo <= hi) {
                        int mid = lo + ((hi - lo) >>> 1);
                        double ratio = (double) mid / (double) sampleCount;
                        List<ItemStack> scaled = new ArrayList<>(sampleDrops.size());
                        for (ItemStack st : sampleDrops) {
                            if (st.isEmpty()) continue;
                            long amt = Math.min(Integer.MAX_VALUE, Math.max(1L, (long) Math.ceil(st.getCount() * ratio)));
                            scaled.add(st.copyWithCount((int) amt));
                        }
                        if (canFitOutputs(scaled, Optional.empty())) {
                            best = mid;
                            bestScaled = scaled;
                            lo = mid + 1;
                        } else {
                            hi = mid - 1;
                        }
                    }
                    fitCount = best;
                    slotDrops = bestScaled;
                }
            }
            if (fitCount <= 0) {
                continue;
            }
            double remFirst = (starbreakerLastItem[s] == inStack.getItem()
                    && starbreakerMaxProgress[s] > 0 && starbreakerProgress[s] > 0)
                    ? Math.max(0.0, perBlockEnergy * (1.0 - (double) starbreakerProgress[s] / (double) effDuration))
                    : perBlockEnergy;
            double slotEnergy = remFirst + perBlockEnergy * (double) Math.max(0, fitCount - 1);
            totalNeeded += slotEnergy;
            totalBatches += fitCount;
            plans.add(new SlotPlan(s, fitCount, slotDrops, targetState, plan.correctTool()));
        }

        if (plans.isEmpty() || totalBatches <= 0) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.fathomless_coin.idle"), true);
            return false;
        }
        if (!consumeEnergy(totalNeeded)) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.fathomless_coin.no_energy"), true);
            return false;
        }

        IGrid deGrid = (upgradeStats.hasAeOutput() && mainNode.isOnline()) ? mainNode.getGrid() : null;
        appeng.api.stacks.AEKey binaryKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                .getBinaryDataKey();
        for (SlotPlan sp : plans) {
            inputItems.extractItem(sp.slot(), sp.count(), false);
            if (!sp.drops().isEmpty()) {
                deliverOutputs(sp.drops(), Optional.empty());
            }
            if (sp.correctTool() && deGrid != null && binaryKey != null) {
                int binSample = Math.min(sp.count(), 64);
                long sampleBin = 0L;
                for (int b = 0; b < binSample; b++) {
                    sampleBin += com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                            .rollDataEnergisticsBinaryDrops(serverLevel, sp.state(), virtualTool);
                }
                long totalBin = (sp.count() > binSample && sampleBin > 0L)
                        ? Math.round((double) sampleBin * ((double) sp.count() / (double) binSample))
                        : sampleBin;
                if (totalBin > 0L) {
                    insertStarbreakerAeKey(deGrid, deGrid.getStorageService().getInventory(),
                            binaryKey, totalBin, true);
                }
            }
            starbreakerProgress[sp.slot()] = 0;
        }

        pushOutputsToAeOnRecipeComplete();
        this.progress = 0;
        this.maxProgress = 0;
        if (redstoneMode == RedstoneControlMode.PULSE && pulsePending) {
            pulsePending = false;
        }
        if (!player.getAbilities().instabuild) {
            coinStack.shrink(1);
        }
        level.playSound(null, worldPosition,
                com.sakurarina.sakuramemorial.sound.ModSounds.MACHINE_INTERACT.get(),
                net.minecraft.sounds.SoundSource.BLOCKS, 0.9F, 1.0F);
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.fathomless_coin.success", totalBatches), true);
        setChanged();
        syncToClients();
        return true;
    }

    private boolean tryInstantCompleteStarbreakerSpecial(
            Player player,
            ItemStack coinStack,
            net.minecraft.server.level.ServerLevel serverLevel,
            com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.SpecialMode mode,
            ItemStack functionStack
    ) {
        if (!upgradeStats.hasAeOutput() || !mainNode.isOnline() || mainNode.getGrid() == null) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.fathomless_coin.idle"), true);
            return false;
        }
        IGrid grid = mainNode.getGrid();
        MEStorage storage = grid.getStorageService().getInventory();
        int parallel = Math.max(1, upgradeStats.parallelCount());
        double minPerOp = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getStarbreakerMinEnergyPerBlock();
        int slotCount = Math.min(16, inputItems.getSlots());

        double totalNeeded = 0.0;
        int totalBatches = 0;
        List<Runnable> commits = new ArrayList<>();

        switch (mode) {
            case ANNIHILATION_PLANE -> {
                var envOverrides = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.StarbreakerEnvOverrides
                        .fromInputHandler(inputItems);
                appeng.api.stacks.AEKey airKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                        .resolveTopLayerDust(serverLevel, worldPosition, envOverrides);
                long airBaseAmt = 1L;
                if (airKey == null) {
                    var airOpt = com.sakurarina.sakuramemorial.ae2.AnnihilationPlaneHarvestHelper
                            .resolveStarbreakerAirHarvest(serverLevel, worldPosition, envOverrides.biomes(), envOverrides.heights());
                    if (airOpt.isPresent()) {
                        airKey = airOpt.get().key();
                        airBaseAmt = airOpt.get().amountPerCycle();
                    }
                }
                if (airKey != null && airBaseAmt > 0L) {
                    long wantAmt = airBaseAmt * (long) parallel;
                    if (insertStarbreakerAeKey(grid, storage, airKey, wantAmt, false) > 0L) {
                        int effDur = Math.max(1, upgradeStats.effectiveDuration(
                                com.sakurarina.sakuramemorial.config.SakuraServerConfig.getAnnihilationAirHarvestIntervalTicks()));
                        double opEnergy = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
                        double rem = (this.maxProgress > 0 && this.progress > 0)
                                ? Math.max(0.0, opEnergy * (1.0 - (double) this.progress / (double) effDur))
                                : opEnergy;
                        totalNeeded += rem;
                        totalBatches += parallel;
                        final appeng.api.stacks.AEKey fKey = airKey;
                        commits.add(() -> {
                            insertStarbreakerAeKey(grid, storage, fKey, wantAmt, true);
                            this.progress = 0;
                        });
                    }
                }
                boolean hasSilk = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                        .hasSilkTouch(serverLevel, functionStack);
                appeng.api.stacks.AEKey floatingKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                        .getFloatingMatterKey();
                for (int s = 0; s < slotCount; s++) {
                    ItemStack inStack = inputItems.getStackInSlot(s);
                    if (inStack.isEmpty() || ModItems.isPlaceholder(inStack)
                            || com.sakurarina.sakuramemorial.item.EnvironmentCardItem.isEnvironmentCard(inStack)) {
                        continue;
                    }
                    final int fSlot = s;
                    boolean isShulkerShell = inStack.is(net.minecraft.world.item.Items.SHULKER_SHELL);
                    boolean isShulkerEgg = inStack.is(net.minecraft.world.item.Items.SHULKER_SPAWN_EGG);
                    if ((isShulkerShell || isShulkerEgg) && floatingKey != null && hasSilk) {
                        int baseDur = isShulkerEgg ? 100 : 20;
                        int effDur = Math.max(1, upgradeStats.effectiveDuration(baseDur));
                        double perOp = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
                        int batch = isShulkerEgg ? parallel : Math.min(parallel, inStack.getCount());
                        int actual = (int) Math.min(batch, insertStarbreakerAeKey(grid, storage, floatingKey, batch, false));
                        if (actual > 0) {
                            double remFirst = (starbreakerLastItem[s] == inStack.getItem()
                                    && starbreakerMaxProgress[s] > 0 && starbreakerProgress[s] > 0)
                                    ? Math.max(0.0, perOp * (1.0 - (double) starbreakerProgress[s] / (double) effDur))
                                    : perOp;
                            totalNeeded += remFirst + perOp * (double) Math.max(0, actual - 1);
                            totalBatches += actual;
                            commits.add(() -> {
                                if (isShulkerShell) {
                                    inputItems.extractItem(fSlot, actual, false);
                                }
                                insertStarbreakerAeKey(grid, storage, floatingKey, actual, true);
                                starbreakerProgress[fSlot] = 0;
                            });
                        }
                        continue;
                    }
                    var settlePreview = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                            .settleContainer(serverLevel, worldPosition, inStack, false, envOverrides);
                    if (settlePreview != null) {
                        int effDur = Math.max(1, upgradeStats.effectiveDuration(20));
                        double perOp = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
                        int done = 0;
                        if (settlePreview.moveContainerToOutput()) {
                            int maxByCount = Math.min(parallel, inStack.getCount());
                            long canInsKey = insertStarbreakerAeKey(grid, storage,
                                    settlePreview.outputKey(),
                                    settlePreview.outputAmount() * (long) maxByCount, false);
                            int maxByKey = (int) Math.min(maxByCount,
                                    canInsKey / Math.max(1L, settlePreview.outputAmount()));
                            if (maxByKey > 0) {
                                if (settlePreview.resultingContainer().isEmpty()) {
                                    done = maxByKey;
                                } else {
                                    ItemStack outProbe = settlePreview.resultingContainer();
                                    int baseOutCount = Math.max(1, outProbe.getCount());
                                    if (canFitOutputs(List.of(outProbe.copyWithCount(
                                            (int) Math.min(Integer.MAX_VALUE, (long) baseOutCount * maxByKey))), Optional.empty())) {
                                        done = maxByKey;
                                    } else {
                                        int lo = 1;
                                        int hi = maxByKey - 1;
                                        while (lo <= hi) {
                                            int mid = lo + ((hi - lo) >>> 1);
                                            long scaledAmt = Math.min(Integer.MAX_VALUE, (long) baseOutCount * mid);
                                            if (canFitOutputs(List.of(outProbe.copyWithCount((int) scaledAmt)), Optional.empty())) {
                                                done = mid;
                                                lo = mid + 1;
                                            } else {
                                                hi = mid - 1;
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            int drainCap = Math.min(parallel, 256);
                            ItemStack simCur = inStack.copy();
                            for (int b = 0; b < drainCap && !simCur.isEmpty(); b++) {
                                var pv = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                                        .settleContainer(serverLevel, worldPosition, simCur, false, envOverrides);
                                if (pv == null) break;
                                if (insertStarbreakerAeKey(grid, storage, pv.outputKey(), pv.outputAmount(), false) < pv.outputAmount()) break;
                                done++;
                                simCur = pv.resultingContainer().copy();
                            }
                        }
                        if (done > 0) {
                            double remFirst = (starbreakerLastItem[s] == inStack.getItem()
                                    && starbreakerMaxProgress[s] > 0 && starbreakerProgress[s] > 0)
                                    ? Math.max(0.0, perOp * (1.0 - (double) starbreakerProgress[s] / (double) effDur))
                                    : perOp;
                            totalNeeded += remFirst + perOp * (double) Math.max(0, done - 1);
                            totalBatches += done;
                            final int fDone = done;
                            final boolean fMoveOut = settlePreview.moveContainerToOutput();
                            final var fPreview = settlePreview;
                            commits.add(() -> {
                                if (fMoveOut) {
                                    inputItems.extractItem(fSlot, fDone, false);
                                    insertStarbreakerAeKey(grid, storage, fPreview.outputKey(),
                                            fPreview.outputAmount() * (long) fDone, true);
                                    if (!fPreview.resultingContainer().isEmpty()) {
                                        long remOut = (long) Math.max(1, fPreview.resultingContainer().getCount()) * fDone;
                                        while (remOut > 0L) {
                                            int chunk = (int) Math.min(Integer.MAX_VALUE, remOut);
                                            deliverOutputs(List.of(fPreview.resultingContainer().copyWithCount(chunk)), Optional.empty());
                                            remOut -= chunk;
                                        }
                                    }
                                } else {
                                    for (int b = 0; b < fDone; b++) {
                                        ItemStack cur = inputItems.getStackInSlot(fSlot);
                                        if (cur.isEmpty()) break;
                                        var exec = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                                                .settleContainer(serverLevel, worldPosition, cur, true, envOverrides);
                                        if (exec == null) break;
                                        insertStarbreakerAeKey(grid, storage, exec.outputKey(), exec.outputAmount(), true);
                                        inputItems.setStackInSlot(fSlot, exec.resultingContainer());
                                    }
                                }
                                starbreakerProgress[fSlot] = 0;
                            });
                        }
                        continue;
                    }
                    var blkOut = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                            .resolveBlockItemHarvest(serverLevel, worldPosition, inStack, envOverrides);
                    if (blkOut != null) {
                        int effDur = Math.max(1, upgradeStats.effectiveDuration(20));
                        double perOp = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
                        int batch = Math.min(parallel, inStack.getCount());
                        long canIns = insertStarbreakerAeKey(grid, storage, blkOut.key(), blkOut.amount() * (long) batch, false);
                        int actual = (int) Math.min(batch, canIns / Math.max(1L, blkOut.amount()));
                        if (actual > 0) {
                            double remFirst = (starbreakerLastItem[s] == inStack.getItem()
                                    && starbreakerMaxProgress[s] > 0 && starbreakerProgress[s] > 0)
                                    ? Math.max(0.0, perOp * (1.0 - (double) starbreakerProgress[s] / (double) effDur))
                                    : perOp;
                            totalNeeded += remFirst + perOp * (double) Math.max(0, actual - 1);
                            totalBatches += actual;
                            commits.add(() -> {
                                inputItems.extractItem(fSlot, actual, false);
                                insertStarbreakerAeKey(grid, storage, blkOut.key(), blkOut.amount() * (long) actual, true);
                                starbreakerProgress[fSlot] = 0;
                            });
                        }
                    }
                }
            }
            case LIGHTNING_COLLECTOR -> {
                int effDur = Math.max(1, upgradeStats.effectiveDuration(20));
                double perOp = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
                for (int s = 0; s < slotCount; s++) {
                    ItemStack inStack = inputItems.getStackInSlot(s);
                    if (inStack.isEmpty() || ModItems.isPlaceholder(inStack)
                            || com.sakurarina.sakuramemorial.item.EnvironmentCardItem.isEnvironmentCard(inStack)) {
                        continue;
                    }
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(inStack.getItem());
                    appeng.api.stacks.AEKey outKey = null;
                    if (inStack.is(net.minecraft.world.item.Items.LIGHTNING_ROD)
                            || com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.ID_CHARGED_SNOWBALL.equals(id)) {
                        outKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getHighVoltageLightningKey();
                    } else if (com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.ID_THUNDERSTORM_CONDENSATE.equals(id)) {
                        outKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getExtremeHighVoltageLightningKey();
                    }
                    if (outKey == null) continue;
                    int batch = Math.min(parallel, inStack.getCount());
                    int actual = (int) Math.min(batch, insertStarbreakerAeKey(grid, storage, outKey, batch, false));
                    if (actual > 0) {
                        double remFirst = (starbreakerLastItem[s] == inStack.getItem()
                                && starbreakerMaxProgress[s] > 0 && starbreakerProgress[s] > 0)
                                ? Math.max(0.0, perOp * (1.0 - (double) starbreakerProgress[s] / (double) effDur))
                                : perOp;
                        totalNeeded += remFirst + perOp * (double) Math.max(0, actual - 1);
                        totalBatches += actual;
                        final int fSlot = s;
                        final appeng.api.stacks.AEKey fOut = outKey;
                        commits.add(() -> {
                            inputItems.extractItem(fSlot, actual, false);
                            insertStarbreakerAeKey(grid, storage, fOut, actual, true);
                            starbreakerProgress[fSlot] = 0;
                        });
                    }
                }
            }
            case GRAVITON_COLLECTOR -> {
                long blackHoleCount = 0L;
                long whiteHoleCount = 0L;
                for (int s = 0; s < slotCount; s++) {
                    ItemStack st = inputItems.getStackInSlot(s);
                    if (st.isEmpty() || ModItems.isPlaceholder(st)) continue;
                    if (com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isBlackHole(st)) {
                        blackHoleCount += st.getCount();
                    } else if (com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isWhiteHole(st)) {
                        whiteHoleCount += st.getCount();
                    }
                }
                appeng.api.stacks.AEKey gKey = blackHoleCount > 0L
                        ? com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getGravitonKey() : null;
                appeng.api.stacks.AEKey aKey = whiteHoleCount > 0L
                        ? com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getAntiGravitonKey() : null;
                if (gKey != null || aKey != null) {
                    int activeTypes = (gKey != null ? 1 : 0) + (aKey != null ? 1 : 0);
                    int totalBudget = Math.max(parallel, activeTypes);
                    int gBudget = gKey != null && aKey != null
                            ? Math.max(1, (int) (((long) totalBudget * blackHoleCount) / (blackHoleCount + whiteHoleCount)))
                            : (gKey != null ? totalBudget : 0);
                    int aBudget = aKey != null ? Math.max(0, totalBudget - gBudget) : 0;
                    int effDur = Math.max(1, upgradeStats.effectiveDuration(20));
                    double perOp = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
                    record GravOp(int slot, int take, appeng.api.stacks.AEKey key) {}
                    List<GravOp> ops = new ArrayList<>();
                    int[] remaining = new int[slotCount];
                    for (int s = 0; s < slotCount; s++) {
                        ItemStack st = inputItems.getStackInSlot(s);
                        if (!st.isEmpty() && !ModItems.isPlaceholder(st)
                                && !com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isBlackHole(st)
                                && !com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isWhiteHole(st)
                                && !com.sakurarina.sakuramemorial.recipe.JunkCondenseFilter.isProtectedFromJunkConsumption(st)) {
                            remaining[s] = st.getCount();
                        }
                    }
                    for (int phase = 0; phase < 2; phase++) {
                        appeng.api.stacks.AEKey k = phase == 0 ? gKey : aKey;
                        int budget = phase == 0 ? gBudget : aBudget;
                        if (k == null || budget <= 0) continue;
                        for (int s = 0; s < slotCount && budget > 0; s++) {
                            if (remaining[s] <= 0) continue;
                            int take = Math.min(budget, remaining[s]);
                            int actual = (int) Math.min(take, insertStarbreakerAeKey(grid, storage, k, take, false));
                            if (actual <= 0) break;
                            remaining[s] -= actual;
                            budget -= actual;
                            ops.add(new GravOp(s, actual, k));
                            totalBatches += actual;
                        }
                    }
                    if (totalBatches > 0) {
                        double remFirst = (this.maxProgress > 0 && this.progress > 0)
                                ? Math.max(0.0, perOp * (1.0 - (double) this.progress / (double) effDur))
                                : perOp;
                        totalNeeded = remFirst + perOp * (double) Math.max(0, totalBatches - 1);
                        commits.add(() -> {
                            for (GravOp op : ops) {
                                inputItems.extractItem(op.slot(), op.take(), false);
                                insertStarbreakerAeKey(grid, storage, op.key(), op.take(), true);
                            }
                            this.progress = 0;
                        });
                    }
                }
            }
            case STAR_SIGNAL_MAINFRAME -> {
                var envOverrides = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.StarbreakerEnvOverrides
                        .fromInputHandler(inputItems);
                appeng.api.stacks.AEKey signalKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                        .getStarSignalKey();
                if (signalKey != null && com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                        .isStarSignalEnvironmentValid(serverLevel, worldPosition, envOverrides)) {
                    long want = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.STAR_SIGNAL_BASE_YIELD
                            * (long) parallel;
                    if (insertStarbreakerAeKey(grid, storage, signalKey, want, false) > 0L) {
                        int effDur = Math.max(1, upgradeStats.effectiveDuration(20));
                        double perOp = Math.max(minPerOp, 20.0 * upgradeStats.powerMultiplier() * effDur);
                        double rem = (this.maxProgress > 0 && this.progress > 0)
                                ? Math.max(0.0, perOp * (1.0 - (double) this.progress / (double) effDur))
                                : perOp;
                        totalNeeded = rem;
                        totalBatches = parallel;
                        commits.add(() -> {
                            insertStarbreakerAeKey(grid, storage, signalKey, want, true);
                            this.progress = 0;
                        });
                    }
                }
            }
            case DATA_EXTRACTOR -> {
                int validTargets = 0;
                long totalBlood = 0L;
                long totalXp = 0L;
                boolean[] consumeSlot = new boolean[slotCount];
                for (int s = 0; s < slotCount; s++) {
                    ItemStack st = inputItems.getStackInSlot(s);
                    if (st.isEmpty() || ModItems.isPlaceholder(st)) continue;
                    var yield = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                            .resolveDataExtractorInput(serverLevel, st);
                    if (yield == null) continue;
                    validTargets++;
                    totalBlood += yield.blood();
                    totalXp += yield.experience();
                    consumeSlot[s] = yield.consumeInput();
                }
                appeng.api.stacks.AEKey dataFlowKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getDataFlowKey();
                appeng.api.stacks.AEKey bloodKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getBloodKey();
                appeng.api.stacks.AEKey xpKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getExperienceKey();
                if (validTargets > 0 && dataFlowKey != null) {
                    double multiTargetMult = 1.0 + Math.max(0, validTargets - 1) * 0.25;
                    long totalDataFlow = Math.round(
                            (double) com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.DATA_EXTRACTOR_BASE_DATA_FLOW
                                    * multiTargetMult);
                    boolean canFitAny = (totalDataFlow > 0L && insertStarbreakerAeKey(grid, storage, dataFlowKey, totalDataFlow, false) > 0L)
                            || (totalBlood > 0L && bloodKey != null && insertStarbreakerAeKey(grid, storage, bloodKey, totalBlood, false) > 0L)
                            || (totalXp > 0L && xpKey != null && insertStarbreakerAeKey(grid, storage, xpKey, totalXp, false) > 0L);
                    if (canFitAny) {
                        int effDur = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.DATA_EXTRACTOR_CYCLE_TICKS;
                        double perCycle = Math.max(minPerOp, 160.0 * (double) effDur);
                        double rem = (this.maxProgress > 0 && this.progress > 0)
                                ? Math.max(0.0, perCycle * (1.0 - (double) this.progress / (double) effDur))
                                : perCycle;
                        totalNeeded = rem;
                        totalBatches = validTargets;
                        final long fBlood = totalBlood;
                        final long fXp = totalXp;
                        commits.add(() -> {
                            for (int s = 0; s < slotCount; s++) {
                                if (consumeSlot[s]) inputItems.extractItem(s, 1, false);
                            }
                            if (totalDataFlow > 0L) insertStarbreakerAeKey(grid, storage, dataFlowKey, totalDataFlow, true);
                            if (fBlood > 0L && bloodKey != null) insertStarbreakerAeKey(grid, storage, bloodKey, fBlood, true);
                            if (fXp > 0L && xpKey != null) insertStarbreakerAeKey(grid, storage, xpKey, fXp, true);
                            this.progress = 0;
                        });
                    }
                }
            }
            case DATA_SANCTUM -> {
                appeng.api.stacks.AEKey dataFlowKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getDataFlowKey();
                if (dataFlowKey != null) {
                    long flowPerItem = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.DATA_SANCTUM_DATA_FLOW_PER_ITEM;
                    int effDur = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.DATA_SANCTUM_CYCLE_TICKS;
                    double perCycle = Math.max(minPerOp, 2_500.0);
                    int budget = parallel;
                    List<int[]> ops = new ArrayList<>();
                    for (int s = 0; s < slotCount && budget > 0; s++) {
                        ItemStack st = inputItems.getStackInSlot(s);
                        if (st.isEmpty() || ModItems.isPlaceholder(st)
                                || com.sakurarina.sakuramemorial.recipe.JunkCondenseFilter.isProtectedFromJunkConsumption(st)) {
                            continue;
                        }
                        int take = Math.min(budget, st.getCount());
                        long canFit = insertStarbreakerAeKey(grid, storage, dataFlowKey, (long) take * flowPerItem, false);
                        int actual = (int) Math.min(take, canFit / flowPerItem);
                        if (actual <= 0) break;
                        ops.add(new int[]{s, actual});
                        budget -= actual;
                        totalBatches += actual;
                    }
                    if (totalBatches > 0) {
                        double remFirst = (this.maxProgress > 0 && this.progress > 0)
                                ? Math.max(0.0, perCycle * (1.0 - (double) this.progress / (double) effDur))
                                : perCycle;
                        totalNeeded = remFirst + perCycle * (double) Math.max(0, totalBatches - 1);
                        commits.add(() -> {
                            for (int[] op : ops) {
                                inputItems.extractItem(op[0], op[1], false);
                                insertStarbreakerAeKey(grid, storage, dataFlowKey, (long) op[1] * flowPerItem, true);
                            }
                            this.progress = 0;
                        });
                    }
                }
            }
            case NONE -> {}
        }

        if (commits.isEmpty() || totalBatches <= 0) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.fathomless_coin.idle"), true);
            return false;
        }
        if (!consumeEnergy(totalNeeded)) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.fathomless_coin.no_energy"), true);
            return false;
        }

        for (Runnable r : commits) {
            r.run();
        }
        pushOutputsToAeOnRecipeComplete();
        this.maxProgress = 0;
        if (!player.getAbilities().instabuild) {
            coinStack.shrink(1);
        }
        level.playSound(null, worldPosition,
                com.sakurarina.sakuramemorial.sound.ModSounds.MACHINE_INTERACT.get(),
                net.minecraft.sounds.SoundSource.BLOCKS, 0.9F, 1.0F);
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.fathomless_coin.success", totalBatches), true);
        setChanged();
        syncToClients();
        return true;
    }

    private String starbreakerStatusKey = "";

    public String getStarbreakerStatusKey() {
        return starbreakerStatusKey;
    }

    private void setStarbreakerStatusKey(String next) {
        String safe = next == null ? "" : next;
        if (!safe.equals(this.starbreakerStatusKey)) {
            this.starbreakerStatusKey = safe;
            setChanged();
            if (level != null && !level.isClientSide) {
                BlockState st = getBlockState();
                level.sendBlockUpdated(worldPosition, st, st, Block.UPDATE_CLIENTS);
            }
        }
    }

    private boolean tickStarbreaker(int ticks) {
        if (!(level instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return false;
        }
        ItemStack rawTool = functionSlot.getStackInSlot(0);
        if (ModuleRecipeGroups.hasRecipeGroup(rawTool, ModuleRecipeGroups.VANILLA_TOOL_RIGHT_CLICK)) {
            return tickStarbreakerRightClick(serverLevel, ticks);
        }
        if (ModuleRecipeGroups.hasRecipeGroup(rawTool, ModuleRecipeGroups.WAXING)) {
            return tickStarbreakerWaxing(ticks);
        }
        var specialMode = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.detectMode(rawTool);
        if (specialMode != com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.SpecialMode.NONE) {
            return tickStarbreakerSpecial(serverLevel, ticks, specialMode, rawTool);
        }
        setStarbreakerStatusKey("");
        ItemStack virtualTool = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper
                .createVirtualToolCopy(rawTool);

        int slotCount = Math.min(16, inputItems.getSlots());
        boolean anyWorked = false;
        boolean anyCompleted = false;
        int bestProg = 0;
        int bestMax = 0;
        double bestRatio = -1.0;

        for (int s = 0; s < slotCount; s++) {
            ItemStack inStack = inputItems.getStackInSlot(s);
            if (inStack.isEmpty() || ModItems.isPlaceholder(inStack)
                    || com.sakurarina.sakuramemorial.item.EnvironmentCardItem.isEnvironmentCard(inStack)) {
                starbreakerProgress[s] = 0;
                starbreakerMaxProgress[s] = 0;
                starbreakerLastItem[s] = null;
                continue;
            }
            BlockState targetState = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper
                    .resolveBreakableBlock(level, worldPosition, inStack);
            if (targetState == null) {
                starbreakerProgress[s] = 0;
                starbreakerMaxProgress[s] = 0;
                starbreakerLastItem[s] = null;
                continue;
            }
            if (starbreakerLastItem[s] != inStack.getItem()) {
                starbreakerProgress[s] = 0;
                starbreakerLastItem[s] = inStack.getItem();
            }

            var plan = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper
                    .computeBreakPlan(level, worldPosition, targetState, virtualTool);
            if (!plan.breakable()) {
                starbreakerProgress[s] = 0;
                starbreakerMaxProgress[s] = 0;
                continue;
            }

            int effDuration = Math.max(1, upgradeStats.effectiveDuration(plan.baseTicks()));
            starbreakerMaxProgress[s] = effDuration;

            double rawPerBlock = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper.BASE_ENERGY_PER_TICK_PER_SLOT
                    * upgradeStats.powerMultiplier() * (double) effDuration;
            double minPerBlock = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig
                    .getStarbreakerMinEnergyPerBlock();
            double perBlockEnergy = (!Double.isFinite(rawPerBlock) || rawPerBlock < 0.0)
                    ? (Double.MAX_VALUE / 4.0)
                    : Math.min(Double.MAX_VALUE / 4.0, Math.max(minPerBlock, rawPerBlock));

            if (starbreakerProgress[s] < effDuration) {
                int step = Math.min(Math.max(1, ticks), effDuration - starbreakerProgress[s]);
                double energyPerTick = perBlockEnergy / (double) effDuration;
                double neededPower = energyPerTick * (double) step;
                if (!Double.isFinite(neededPower) || neededPower < 0.0) {
                    neededPower = Double.MAX_VALUE / 4.0;
                }
                if (!consumeEnergy(neededPower)) {
                    break;
                }
                starbreakerProgress[s] += step;
                anyWorked = true;
            }

            if (starbreakerProgress[s] >= effDuration) {
                int maxBatch = Math.max(1, Math.min(upgradeStats.parallelCount(), inStack.getCount()));
                int brokenCount = 0;
                for (int b = 0; b < maxBatch; b++) {
                    List<ItemStack> drops = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper
                            .rollBlockDrops(serverLevel, worldPosition, targetState, virtualTool, plan.correctTool());
                    if (!drops.isEmpty() && !canFitOutputs(drops, Optional.empty())) {
                        break;
                    }
                    if (b > 0 && !consumeEnergy(perBlockEnergy)) {
                        break;
                    }
                    inputItems.extractItem(s, 1, false);
                    if (!drops.isEmpty()) {
                        deliverOutputs(drops, Optional.empty());
                    }
                    if (plan.correctTool() && upgradeStats.hasAeOutput() && mainNode.isOnline()) {
                        IGrid deGrid = mainNode.getGrid();
                        if (deGrid != null) {
                            long binaryCount = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                                    .rollDataEnergisticsBinaryDrops(serverLevel, targetState, virtualTool);
                            if (binaryCount > 0L) {
                                appeng.api.stacks.AEKey binaryKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                                        .getBinaryDataKey();
                                if (binaryKey != null) {
                                    insertStarbreakerAeKey(deGrid, deGrid.getStorageService().getInventory(),
                                            binaryKey, binaryCount, true);
                                }
                            }
                        }
                    }
                    brokenCount++;
                }
                if (brokenCount > 0) {
                    starbreakerProgress[s] = 0;
                    anyCompleted = true;
                    anyWorked = true;
                    if (redstoneMode == RedstoneControlMode.PULSE && pulsePending) {
                        pulsePending = false;
                    }
                } else {
                    starbreakerProgress[s] = effDuration;
                }
            }

            if (starbreakerMaxProgress[s] > 0) {
                double ratio = (double) starbreakerProgress[s] / (double) starbreakerMaxProgress[s];
                if (ratio > bestRatio) {
                    bestRatio = ratio;
                    bestProg = starbreakerProgress[s];
                    bestMax = starbreakerMaxProgress[s];
                }
            }
        }

        if (anyCompleted) {
            pushOutputsToAeOnRecipeComplete();
        }

        this.maxEnergy = Math.max(upgradeStats.energyCapacity(), this.maxEnergy);
        if (this.progress != bestProg || this.maxProgress != bestMax) {
            this.progress = bestProg;
            this.maxProgress = bestMax;
            setChanged();
        } else if (anyWorked || anyCompleted) {
            setChanged();
        }
        return anyWorked || anyCompleted;
    }

    private boolean tickStarbreakerRightClick(net.minecraft.server.level.ServerLevel serverLevel, int ticks) {
        setStarbreakerStatusKey("");
        int slotCount = Math.min(16, inputItems.getSlots());
        boolean anyWorked = false;
        boolean anyCompleted = false;
        int bestProg = 0;
        int bestMax = 0;
        double bestRatio = -1.0;

        int effDuration = Math.max(1, upgradeStats.effectiveDuration(
                com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerRightClickHelper.BASE_TICKS));
        double rawPerBlock = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper.BASE_ENERGY_PER_TICK_PER_SLOT
                * upgradeStats.powerMultiplier() * (double) effDuration;
        double minPerBlock = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getStarbreakerMinEnergyPerBlock();
        double perBlockEnergy = (!Double.isFinite(rawPerBlock) || rawPerBlock < 0.0)
                ? (Double.MAX_VALUE / 4.0)
                : Math.min(Double.MAX_VALUE / 4.0, Math.max(minPerBlock, rawPerBlock));

        for (int s = 0; s < slotCount; s++) {
            ItemStack inStack = inputItems.getStackInSlot(s);
            if (inStack.isEmpty() || ModItems.isPlaceholder(inStack)) {
                starbreakerProgress[s] = 0;
                starbreakerMaxProgress[s] = 0;
                starbreakerLastItem[s] = null;
                continue;
            }
            var outcomes = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerRightClickHelper.resolveOutcomes(level, inStack);
            if (outcomes.isEmpty()) {
                starbreakerProgress[s] = 0;
                starbreakerMaxProgress[s] = 0;
                starbreakerLastItem[s] = null;
                continue;
            }
            // Respect machine whitelist when a block has multiple right-click tool outputs (e.g. dirt -> farmland vs dirt_path)
            var chosen = outcomes.get(0);
            if (hasActiveWhitelist()) {
                var matched = outcomes.stream()
                        .filter(o -> {
                            for (int w = 0; w < whitelistItems.getSlots(); w++) {
                                ItemStack wt = whitelistItems.getStackInSlot(w);
                                if (!wt.isEmpty() && matchesAnyWhitelistOutput(o.outputs(), Optional.empty(), wt)) {
                                    return true;
                                }
                            }
                            return false;
                        })
                        .findFirst();
                if (matched.isEmpty()) {
                    starbreakerProgress[s] = 0;
                    starbreakerMaxProgress[s] = 0;
                    continue;
                }
                chosen = matched.get();
            }

            if (starbreakerLastItem[s] != inStack.getItem()) {
                starbreakerProgress[s] = 0;
                starbreakerLastItem[s] = inStack.getItem();
            }
            starbreakerMaxProgress[s] = effDuration;

            if (starbreakerProgress[s] < effDuration) {
                int step = Math.min(Math.max(1, ticks), effDuration - starbreakerProgress[s]);
                double neededPower = (perBlockEnergy / (double) effDuration) * (double) step;
                if (!consumeEnergy(neededPower)) {
                    break;
                }
                starbreakerProgress[s] += step;
                anyWorked = true;
            }

            if (starbreakerProgress[s] >= effDuration) {
                int maxBatch = Math.max(1, Math.min(upgradeStats.parallelCount(), inStack.getCount()));
                int doneCount = 0;
                for (int b = 0; b < maxBatch; b++) {
                    List<ItemStack> outs = chosen.copyOutputs();
                    if (!canFitOutputs(outs, Optional.empty())) {
                        break;
                    }
                    if (b > 0 && !consumeEnergy(perBlockEnergy)) {
                        break;
                    }
                    inputItems.extractItem(s, 1, false);
                    deliverOutputs(outs, Optional.empty());
                    doneCount++;
                }
                if (doneCount > 0) {
                    starbreakerProgress[s] = 0;
                    anyCompleted = true;
                    anyWorked = true;
                    if (redstoneMode == RedstoneControlMode.PULSE && pulsePending) {
                        pulsePending = false;
                    }
                } else {
                    starbreakerProgress[s] = effDuration;
                }
            }

            double ratio = (double) starbreakerProgress[s] / (double) effDuration;
            if (ratio > bestRatio) {
                bestRatio = ratio;
                bestProg = starbreakerProgress[s];
                bestMax = effDuration;
            }
        }

        this.progress = bestProg;
        this.maxProgress = bestMax;
        if (anyCompleted) {
            pushOutputsToAeOnRecipeComplete();
        }
        if (anyWorked) {
            setChanged();
        }
        return anyWorked;
    }

    private boolean tickStarbreakerWaxing(int ticks) {
        setStarbreakerStatusKey("");
        int slotCount = Math.min(16, inputItems.getSlots());
        boolean anyWorked = false;
        boolean anyCompleted = false;
        int bestProg = 0;
        int bestMax = 0;
        double bestRatio = -1.0;

        int effDuration = Math.max(1, upgradeStats.effectiveDuration(
                com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerRightClickHelper.BASE_TICKS));
        double rawPerBlock = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper.BASE_ENERGY_PER_TICK_PER_SLOT
                * upgradeStats.powerMultiplier() * (double) effDuration;
        double minPerBlock = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getStarbreakerMinEnergyPerBlock();
        double perBlockEnergy = (!Double.isFinite(rawPerBlock) || rawPerBlock < 0.0)
                ? (Double.MAX_VALUE / 4.0)
                : Math.min(Double.MAX_VALUE / 4.0, Math.max(minPerBlock, rawPerBlock));

        for (int s = 0; s < slotCount; s++) {
            ItemStack inStack = inputItems.getStackInSlot(s);
            if (inStack.isEmpty() || ModItems.isPlaceholder(inStack) || inStack.is(net.minecraft.world.item.Items.HONEYCOMB)) {
                starbreakerProgress[s] = 0;
                starbreakerMaxProgress[s] = 0;
                starbreakerLastItem[s] = null;
                continue;
            }
            ItemStack waxed = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerRightClickHelper.resolveWaxedOutput(inStack);
            if (waxed == null) {
                starbreakerProgress[s] = 0;
                starbreakerMaxProgress[s] = 0;
                starbreakerLastItem[s] = null;
                continue;
            }
            int honeycombTotal = 0;
            for (int h = 0; h < slotCount; h++) {
                ItemStack hs = inputItems.getStackInSlot(h);
                if (hs.is(net.minecraft.world.item.Items.HONEYCOMB)) {
                    honeycombTotal += hs.getCount();
                }
            }
            if (honeycombTotal <= 0) {
                starbreakerProgress[s] = 0;
                starbreakerMaxProgress[s] = 0;
                continue;
            }

            if (starbreakerLastItem[s] != inStack.getItem()) {
                starbreakerProgress[s] = 0;
                starbreakerLastItem[s] = inStack.getItem();
            }
            starbreakerMaxProgress[s] = effDuration;

            if (starbreakerProgress[s] < effDuration) {
                int step = Math.min(Math.max(1, ticks), effDuration - starbreakerProgress[s]);
                double neededPower = (perBlockEnergy / (double) effDuration) * (double) step;
                if (!consumeEnergy(neededPower)) {
                    break;
                }
                starbreakerProgress[s] += step;
                anyWorked = true;
            }

            if (starbreakerProgress[s] >= effDuration) {
                int maxBatch = Math.max(1, Math.min(upgradeStats.parallelCount(), Math.min(inStack.getCount(), honeycombTotal)));
                int doneCount = 0;
                for (int b = 0; b < maxBatch; b++) {
                    List<ItemStack> outs = List.of(waxed.copy());
                    if (!canFitOutputs(outs, Optional.empty())) {
                        break;
                    }
                    if (b > 0 && !consumeEnergy(perBlockEnergy)) {
                        break;
                    }
                    // Consume 1 honeycomb from input slots
                    boolean consumedHoney = false;
                    for (int h = 0; h < slotCount; h++) {
                        if (inputItems.getStackInSlot(h).is(net.minecraft.world.item.Items.HONEYCOMB)) {
                            if (!inputItems.extractItem(h, 1, false).isEmpty()) {
                                consumedHoney = true;
                                break;
                            }
                        }
                    }
                    if (!consumedHoney) {
                        break;
                    }
                    inputItems.extractItem(s, 1, false);
                    deliverOutputs(outs, Optional.empty());
                    doneCount++;
                }
                if (doneCount > 0) {
                    starbreakerProgress[s] = 0;
                    anyCompleted = true;
                    anyWorked = true;
                    if (redstoneMode == RedstoneControlMode.PULSE && pulsePending) {
                        pulsePending = false;
                    }
                } else {
                    starbreakerProgress[s] = effDuration;
                }
            }

            double ratio = (double) starbreakerProgress[s] / (double) effDuration;
            if (ratio > bestRatio) {
                bestRatio = ratio;
                bestProg = starbreakerProgress[s];
                bestMax = effDuration;
            }
        }

        this.progress = bestProg;
        this.maxProgress = bestMax;
        if (anyCompleted) {
            pushOutputsToAeOnRecipeComplete();
        }
        if (anyWorked) {
            setChanged();
        }
        return anyWorked;
    }

    private boolean tickStarbreakerSpecial(
            net.minecraft.server.level.ServerLevel serverLevel,
            int ticks,
            com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.SpecialMode mode,
            ItemStack functionStack
    ) {
        // Strictly requires AE Output Card + online ME network
        if (!upgradeStats.hasAeOutput()) {
            setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.need_ae_output_card");
            this.progress = 0;
            this.maxProgress = 0;
            return false;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null || !mainNode.isOnline()) {
            setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.need_me_network");
            this.progress = 0;
            this.maxProgress = 0;
            return false;
        }
        MEStorage storage = grid.getStorageService().getInventory();

        return switch (mode) {
            case ANNIHILATION_PLANE -> tickStarbreakerAnnihilationPlane(serverLevel, ticks, functionStack, grid, storage);
            case LIGHTNING_COLLECTOR -> tickStarbreakerLightningCollector(ticks, grid, storage);
            case GRAVITON_COLLECTOR -> tickStarbreakerGravitonCollector(ticks, grid, storage);
            case STAR_SIGNAL_MAINFRAME -> tickStarbreakerStarSignal(serverLevel, ticks, grid, storage);
            case DATA_EXTRACTOR -> tickStarbreakerDataExtractor(serverLevel, ticks, grid, storage);
            case DATA_SANCTUM -> tickStarbreakerDataSanctum(ticks, grid, storage);
            case NONE -> false;
        };
    }

    private long insertStarbreakerAeKey(IGrid grid, MEStorage storage, appeng.api.stacks.AEKey key, long amount, boolean execute) {
        if (key == null || amount <= 0L) {
            return 0L;
        }
        long total = 0L;
        if (execute && grid.getCraftingService() instanceof appeng.me.service.CraftingService cs) {
            total += cs.insertIntoCpus(key, amount, Actionable.MODULATE);
        }
        long rem = amount - total;
        if (rem > 0L) {
            long ins = storage.insert(key, rem, execute ? Actionable.MODULATE : Actionable.SIMULATE, actionSource);
            total += Math.max(0L, ins);
        }
        return total;
    }

    private boolean tickStarbreakerAnnihilationPlane(
            net.minecraft.server.level.ServerLevel serverLevel,
            int ticks,
            ItemStack planeStack,
            IGrid grid,
            MEStorage storage
    ) {
        boolean anyWorked = false;
        boolean anyCompleted = false;
        String missingHint = "";

        int parallel = Math.max(1, upgradeStats.parallelCount());
        double minPerOp = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig.getStarbreakerMinEnergyPerBlock();

        var envOverrides = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.StarbreakerEnvOverrides
                .fromInputHandler(inputItems);

        // 1. Passive top-layer dust (Y == maxBuildHeight - 1 or Height Card) OR Sakura air AE Key harvest
        appeng.api.stacks.AEKey airKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                .resolveTopLayerDust(serverLevel, worldPosition, envOverrides);
        long airBaseAmt = 1L;
        if (airKey == null) {
            var airOpt = com.sakurarina.sakuramemorial.ae2.AnnihilationPlaneHarvestHelper
                    .resolveStarbreakerAirHarvest(serverLevel, worldPosition, envOverrides.biomes(), envOverrides.heights());
            if (airOpt.isPresent()) {
                airKey = airOpt.get().key();
                airBaseAmt = airOpt.get().amountPerCycle();
            }
        }
        if (airKey != null && airBaseAmt > 0L) {
            int effDur = Math.max(1, upgradeStats.effectiveDuration(
                    com.sakurarina.sakuramemorial.config.SakuraServerConfig.getAnnihilationAirHarvestIntervalTicks()));
            this.maxProgress = effDur;
            double opEnergy = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
            if (this.progress < effDur) {
                int step = Math.min(Math.max(1, ticks), effDur - this.progress);
                if (consumeEnergy((opEnergy / effDur) * step)) {
                    this.progress += step;
                    anyWorked = true;
                }
            }
            if (this.progress >= effDur) {
                long wantAmt = airBaseAmt * (long) parallel;
                if (insertStarbreakerAeKey(grid, storage, airKey, wantAmt, false) > 0L) {
                    long inserted = insertStarbreakerAeKey(grid, storage, airKey, wantAmt, true);
                    if (inserted > 0L) {
                        this.progress = 0;
                        anyCompleted = true;
                        anyWorked = true;
                    }
                } else {
                    missingHint = "gui.sakuramemorial.starbreaker.status.me_storage_full";
                }
            }
        }

        // 2. Per-slot input harvesting (Floating Matter, Fluid/Chemical Containers, Cold/Flower/Light Blocks)
        boolean hasSilk = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                .hasSilkTouch(serverLevel, planeStack);
        appeng.api.stacks.AEKey floatingKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                .getFloatingMatterKey();
        int slotCount = Math.min(16, inputItems.getSlots());
        boolean sawAnyInput = false;

        for (int s = 0; s < slotCount; s++) {
            ItemStack inStack = inputItems.getStackInSlot(s);
            if (inStack.isEmpty() || ModItems.isPlaceholder(inStack)
                    || com.sakurarina.sakuramemorial.item.EnvironmentCardItem.isEnvironmentCard(inStack)) {
                starbreakerProgress[s] = 0;
                starbreakerMaxProgress[s] = 0;
                starbreakerLastItem[s] = null;
                continue;
            }
            sawAnyInput = true;
            if (starbreakerLastItem[s] != inStack.getItem()) {
                starbreakerProgress[s] = 0;
                starbreakerLastItem[s] = inStack.getItem();
            }

            // 2a. AE2LT Floating Matter (Shulker Shell consumed / Shulker Spawn Egg persistent; requires Silk Touch)
            boolean isShulkerShell = inStack.is(net.minecraft.world.item.Items.SHULKER_SHELL);
            boolean isShulkerEgg = inStack.is(net.minecraft.world.item.Items.SHULKER_SPAWN_EGG);
            if ((isShulkerShell || isShulkerEgg) && floatingKey != null) {
                if (!hasSilk) {
                    if (missingHint.isEmpty()) {
                        missingHint = "gui.sakuramemorial.starbreaker.status.need_silk_touch";
                    }
                    starbreakerProgress[s] = 0;
                    continue;
                }
                int baseDur = isShulkerEgg ? 100 : 20;
                int effDur = Math.max(1, upgradeStats.effectiveDuration(baseDur));
                starbreakerMaxProgress[s] = effDur;
                double perOp = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
                if (starbreakerProgress[s] < effDur) {
                    int step = Math.min(Math.max(1, ticks), effDur - starbreakerProgress[s]);
                    if (!consumeEnergy((perOp / effDur) * step)) {
                        break;
                    }
                    starbreakerProgress[s] += step;
                    anyWorked = true;
                }
                if (starbreakerProgress[s] >= effDur) {
                    int batch = isShulkerEgg ? parallel : Math.min(parallel, inStack.getCount());
                    long canIns = insertStarbreakerAeKey(grid, storage, floatingKey, batch, false);
                    int actual = (int) Math.min(batch, canIns);
                    if (actual > 0) {
                        if (actual > 1 && !consumeEnergy(perOp * (actual - 1))) {
                            actual = 1;
                        }
                        if (isShulkerShell) {
                            inputItems.extractItem(s, actual, false);
                        }
                        insertStarbreakerAeKey(grid, storage, floatingKey, actual, true);
                        starbreakerProgress[s] = 0;
                        anyCompleted = true;
                        anyWorked = true;
                    } else if (missingHint.isEmpty()) {
                        missingHint = "gui.sakuramemorial.starbreaker.status.me_storage_full";
                    }
                }
                continue;
            }

            // 2b. Fluid / Chemical Container settlement (Water Bottle / Powder Snow Bucket / Bucket / Tank)
            var settlePreview = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                    .settleContainer(serverLevel, worldPosition, inStack, false, envOverrides);
            if (settlePreview != null) {
                int effDur = Math.max(1, upgradeStats.effectiveDuration(20));
                starbreakerMaxProgress[s] = effDur;
                double perOp = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
                if (starbreakerProgress[s] < effDur) {
                    int step = Math.min(Math.max(1, ticks), effDur - starbreakerProgress[s]);
                    if (!consumeEnergy((perOp / effDur) * step)) {
                        break;
                    }
                    starbreakerProgress[s] += step;
                    anyWorked = true;
                }
                if (starbreakerProgress[s] >= effDur) {
                    int done = 0;
                    for (int b = 0; b < parallel; b++) {
                        ItemStack cur = inputItems.getStackInSlot(s);
                        if (cur.isEmpty()) {
                            break;
                        }
                        var preview = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                                .settleContainer(serverLevel, worldPosition, cur, false, envOverrides);
                        if (preview == null) {
                            break;
                        }
                        if (insertStarbreakerAeKey(grid, storage, preview.outputKey(), preview.outputAmount(), false) < preview.outputAmount()) {
                            if (missingHint.isEmpty()) {
                                missingHint = "gui.sakuramemorial.starbreaker.status.me_storage_full";
                            }
                            break;
                        }
                        if (preview.moveContainerToOutput() && !preview.resultingContainer().isEmpty()
                                && !canFitOutputs(List.of(preview.resultingContainer()), Optional.empty())) {
                            if (missingHint.isEmpty()) {
                                missingHint = "gui.sakuramemorial.starbreaker.status.output_full";
                            }
                            break;
                        }
                        if (b > 0 && !consumeEnergy(perOp)) {
                            break;
                        }
                        var exec = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                                .settleContainer(serverLevel, worldPosition, cur, true, envOverrides);
                        if (exec == null) {
                            break;
                        }
                        insertStarbreakerAeKey(grid, storage, exec.outputKey(), exec.outputAmount(), true);
                        if (exec.moveContainerToOutput()) {
                            inputItems.extractItem(s, 1, false);
                            if (!exec.resultingContainer().isEmpty()) {
                                deliverOutputs(List.of(exec.resultingContainer()), Optional.empty());
                            }
                        } else {
                            inputItems.setStackInSlot(s, exec.resultingContainer());
                        }
                        done++;
                    }
                    if (done > 0) {
                        starbreakerProgress[s] = 0;
                        anyCompleted = true;
                        anyWorked = true;
                    }
                }
                continue;
            }

            // 2c. Block item harvesting (Weeping Rime / Vitality Prima / Radiant Gleam)
            var blkOut = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                    .resolveBlockItemHarvest(serverLevel, worldPosition, inStack, envOverrides);
            if (blkOut != null) {
                int effDur = Math.max(1, upgradeStats.effectiveDuration(20));
                starbreakerMaxProgress[s] = effDur;
                double perOp = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
                if (starbreakerProgress[s] < effDur) {
                    int step = Math.min(Math.max(1, ticks), effDur - starbreakerProgress[s]);
                    if (!consumeEnergy((perOp / effDur) * step)) {
                        break;
                    }
                    starbreakerProgress[s] += step;
                    anyWorked = true;
                }
                if (starbreakerProgress[s] >= effDur) {
                    int batch = Math.min(parallel, inStack.getCount());
                    int done = 0;
                    for (int b = 0; b < batch; b++) {
                        if (insertStarbreakerAeKey(grid, storage, blkOut.key(), blkOut.amount(), false) < blkOut.amount()) {
                            if (missingHint.isEmpty()) {
                                missingHint = "gui.sakuramemorial.starbreaker.status.me_storage_full";
                            }
                            break;
                        }
                        if (b > 0 && !consumeEnergy(perOp)) {
                            break;
                        }
                        inputItems.extractItem(s, 1, false);
                        insertStarbreakerAeKey(grid, storage, blkOut.key(), blkOut.amount(), true);
                        done++;
                    }
                    if (done > 0) {
                        starbreakerProgress[s] = 0;
                        anyCompleted = true;
                        anyWorked = true;
                    }
                }
                continue;
            }

            if (missingHint.isEmpty()) {
                missingHint = "gui.sakuramemorial.starbreaker.status.plane_condition_unmet";
            }
            starbreakerProgress[s] = 0;
            starbreakerMaxProgress[s] = 0;
        }

        if (!anyWorked && !anyCompleted) {
            if (!missingHint.isEmpty()) {
                setStarbreakerStatusKey(missingHint);
            } else if (!sawAnyInput && airKey == null) {
                setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.plane_condition_unmet");
            }
        } else {
            setStarbreakerStatusKey("");
        }

        if (anyCompleted) {
            pushOutputsToAeOnRecipeComplete();
        }
        if (anyWorked || anyCompleted) {
            setChanged();
        }
        return anyWorked || anyCompleted;
    }

    private boolean tickStarbreakerLightningCollector(int ticks, IGrid grid, MEStorage storage) {
        int parallel = Math.max(1, upgradeStats.parallelCount());
        double minPerOp = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig.getStarbreakerMinEnergyPerBlock();
        int effDur = Math.max(1, upgradeStats.effectiveDuration(20));
        int slotCount = Math.min(16, inputItems.getSlots());
        boolean anyWorked = false;
        boolean anyCompleted = false;
        boolean foundInput = false;
        String missingHint = "";

        for (int s = 0; s < slotCount; s++) {
            ItemStack inStack = inputItems.getStackInSlot(s);
            if (inStack.isEmpty() || ModItems.isPlaceholder(inStack)
                    || com.sakurarina.sakuramemorial.item.EnvironmentCardItem.isEnvironmentCard(inStack)) {
                starbreakerProgress[s] = 0;
                starbreakerMaxProgress[s] = 0;
                starbreakerLastItem[s] = null;
                continue;
            }
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(inStack.getItem());
            appeng.api.stacks.AEKey outKey = null;
            if (inStack.is(net.minecraft.world.item.Items.LIGHTNING_ROD)
                    || com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.ID_CHARGED_SNOWBALL.equals(id)) {
                outKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getHighVoltageLightningKey();
            } else if (com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.ID_THUNDERSTORM_CONDENSATE.equals(id)) {
                outKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getExtremeHighVoltageLightningKey();
            }
            if (outKey == null) {
                continue;
            }
            foundInput = true;
            if (starbreakerLastItem[s] != inStack.getItem()) {
                starbreakerProgress[s] = 0;
                starbreakerLastItem[s] = inStack.getItem();
            }
            starbreakerMaxProgress[s] = effDur;
            double perOp = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);
            if (starbreakerProgress[s] < effDur) {
                int step = Math.min(Math.max(1, ticks), effDur - starbreakerProgress[s]);
                if (!consumeEnergy((perOp / effDur) * step)) {
                    break;
                }
                starbreakerProgress[s] += step;
                anyWorked = true;
            }
            if (starbreakerProgress[s] >= effDur) {
                int batch = Math.min(parallel, inStack.getCount());
                long canIns = insertStarbreakerAeKey(grid, storage, outKey, batch, false);
                int actual = (int) Math.min(batch, canIns);
                if (actual > 0) {
                    if (actual > 1 && !consumeEnergy(perOp * (actual - 1))) {
                        actual = 1;
                    }
                    inputItems.extractItem(s, actual, false);
                    insertStarbreakerAeKey(grid, storage, outKey, actual, true);
                    starbreakerProgress[s] = 0;
                    anyCompleted = true;
                    anyWorked = true;
                } else if (missingHint.isEmpty()) {
                    missingHint = "gui.sakuramemorial.starbreaker.status.me_storage_full";
                }
            }
        }

        if (!foundInput) {
            setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.need_lightning_input");
            this.progress = 0;
            this.maxProgress = 0;
        } else if (!anyWorked && !anyCompleted && !missingHint.isEmpty()) {
            setStarbreakerStatusKey(missingHint);
        } else {
            setStarbreakerStatusKey("");
            this.progress = anyCompleted ? 0 : Math.min(effDur, this.progress + 1);
            this.maxProgress = effDur;
        }
        if (anyWorked || anyCompleted) {
            setChanged();
        }
        return anyWorked || anyCompleted;
    }

    private boolean tickStarbreakerGravitonCollector(int ticks, IGrid grid, MEStorage storage) {
        int slotCount = Math.min(16, inputItems.getSlots());
        long blackHoleCount = 0L;
        long whiteHoleCount = 0L;
        int firstJunkSlot = -1;
        for (int s = 0; s < slotCount; s++) {
            ItemStack st = inputItems.getStackInSlot(s);
            if (st.isEmpty() || ModItems.isPlaceholder(st)) {
                continue;
            }
            if (com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isBlackHole(st)) {
                blackHoleCount += st.getCount();
            } else if (com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isWhiteHole(st)) {
                whiteHoleCount += st.getCount();
            } else if (firstJunkSlot < 0
                    && !com.sakurarina.sakuramemorial.recipe.JunkCondenseFilter.isProtectedFromJunkConsumption(st)) {
                firstJunkSlot = s;
            }
        }

        if (blackHoleCount <= 0L && whiteHoleCount <= 0L) {
            setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.need_hole_catalyst");
            this.progress = 0;
            this.maxProgress = 0;
            return false;
        }
        if (firstJunkSlot < 0) {
            setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.need_graviton_junk");
            this.progress = 0;
            this.maxProgress = 0;
            return false;
        }

        appeng.api.stacks.AEKey gravitonKey = blackHoleCount > 0L
                ? com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getGravitonKey()
                : null;
        appeng.api.stacks.AEKey antiGravitonKey = whiteHoleCount > 0L
                ? com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getAntiGravitonKey()
                : null;
        if (gravitonKey == null && antiGravitonKey == null) {
            return false;
        }

        int parallel = Math.max(1, upgradeStats.parallelCount());
        int activeTypes = (gravitonKey != null ? 1 : 0) + (antiGravitonKey != null ? 1 : 0);
        int totalBudget = Math.max(parallel, activeTypes);

        double minPerOp = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig.getStarbreakerMinEnergyPerBlock();
        int effDur = Math.max(1, upgradeStats.effectiveDuration(20));
        this.maxProgress = effDur;
        double perOp = Math.max(minPerOp, 10.0 * upgradeStats.powerMultiplier() * effDur);

        boolean worked = false;
        if (this.progress < effDur) {
            int step = Math.min(Math.max(1, ticks), effDur - this.progress);
            if (!consumeEnergy((perOp / effDur) * step)) {
                return false;
            }
            this.progress += step;
            worked = true;
        }
        if (this.progress >= effDur) {
            int gravitonBudget;
            int antiGravitonBudget;
            if (gravitonKey != null && antiGravitonKey != null) {
                long totalHoles = blackHoleCount + whiteHoleCount;
                gravitonBudget = (int) (((long) totalBudget * blackHoleCount) / totalHoles);
                antiGravitonBudget = (int) (((long) totalBudget * whiteHoleCount) / totalHoles);
                int rem = totalBudget - gravitonBudget - antiGravitonBudget;
                if (gravitonBudget == 0 && rem > 0) {
                    gravitonBudget++;
                    rem--;
                }
                if (antiGravitonBudget == 0 && rem > 0) {
                    antiGravitonBudget++;
                    rem--;
                }
                if (rem > 0) {
                    long gFrac = ((long) totalBudget * blackHoleCount) % totalHoles;
                    long aFrac = ((long) totalBudget * whiteHoleCount) % totalHoles;
                    boolean favorGraviton = gFrac > aFrac
                            || (gFrac == aFrac && (level == null || (level.getGameTime() & 1L) == 0L));
                    if (favorGraviton) {
                        gravitonBudget += rem;
                    } else {
                        antiGravitonBudget += rem;
                    }
                }
            } else if (gravitonKey != null) {
                gravitonBudget = totalBudget;
                antiGravitonBudget = 0;
            } else {
                gravitonBudget = 0;
                antiGravitonBudget = totalBudget;
            }

            int totalProduced = 0;
            boolean storageFull = false;
            for (int phase = 0; phase < 2; phase++) {
                appeng.api.stacks.AEKey outKey = (phase == 0) ? gravitonKey : antiGravitonKey;
                int phaseBudget = (phase == 0) ? gravitonBudget : antiGravitonBudget;
                if (outKey == null || phaseBudget <= 0) {
                    continue;
                }
                for (int s = 0; s < slotCount && phaseBudget > 0; s++) {
                    ItemStack st = inputItems.getStackInSlot(s);
                    if (st.isEmpty() || ModItems.isPlaceholder(st)
                            || com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isBlackHole(st)
                            || com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isWhiteHole(st)
                            || com.sakurarina.sakuramemorial.recipe.JunkCondenseFilter.isProtectedFromJunkConsumption(st)) {
                        continue;
                    }
                    int take = Math.min(phaseBudget, st.getCount());
                    long canIns = insertStarbreakerAeKey(grid, storage, outKey, take, false);
                    int actual = (int) Math.min(take, canIns);
                    if (actual <= 0) {
                        storageFull = true;
                        break;
                    }
                    int paidExtras = Math.max(0, (totalProduced + actual) - Math.max(1, totalProduced));
                    if (paidExtras > 0 && !consumeEnergy(perOp * paidExtras)) {
                        break;
                    }
                    inputItems.extractItem(s, actual, false);
                    insertStarbreakerAeKey(grid, storage, outKey, actual, true);
                    phaseBudget -= actual;
                    totalProduced += actual;
                }
            }
            if (totalProduced > 0) {
                this.progress = 0;
                worked = true;
                setStarbreakerStatusKey("");
            } else if (storageFull) {
                setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.me_storage_full");
            }
        } else {
            setStarbreakerStatusKey("");
        }
        if (worked) {
            setChanged();
        }
        return worked;
    }

    private boolean tickStarbreakerStarSignal(
            net.minecraft.server.level.ServerLevel serverLevel,
            int ticks,
            IGrid grid,
            MEStorage storage
    ) {
        var envOverrides = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.StarbreakerEnvOverrides
                .fromInputHandler(inputItems);
        if (!com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                .isStarSignalEnvironmentValid(serverLevel, worldPosition, envOverrides)) {
            setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.need_night_or_signal_realm");
            this.progress = 0;
            this.maxProgress = 0;
            return false;
        }
        appeng.api.stacks.AEKey signalKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                .getStarSignalKey();
        if (signalKey == null) {
            return false;
        }

        int parallel = Math.max(1, upgradeStats.parallelCount());
        double minPerOp = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig.getStarbreakerMinEnergyPerBlock();
        int effDur = Math.max(1, upgradeStats.effectiveDuration(20));
        this.maxProgress = effDur;
        double perOp = Math.max(minPerOp, 20.0 * upgradeStats.powerMultiplier() * effDur);

        boolean worked = false;
        if (this.progress < effDur) {
            int step = Math.min(Math.max(1, ticks), effDur - this.progress);
            if (!consumeEnergy((perOp / effDur) * step)) {
                return false;
            }
            this.progress += step;
            worked = true;
        }
        if (this.progress >= effDur) {
            long want = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.STAR_SIGNAL_BASE_YIELD
                    * (long) parallel;
            if (insertStarbreakerAeKey(grid, storage, signalKey, want, false) > 0L) {
                long inserted = insertStarbreakerAeKey(grid, storage, signalKey, want, true);
                if (inserted > 0L) {
                    this.progress = 0;
                    worked = true;
                    setStarbreakerStatusKey("");
                }
            } else {
                setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.me_storage_full");
            }
        } else {
            setStarbreakerStatusKey("");
        }
        if (worked) {
            setChanged();
        }
        return worked;
    }

    private boolean tickStarbreakerDataExtractor(
            net.minecraft.server.level.ServerLevel serverLevel,
            int ticks,
            IGrid grid,
            MEStorage storage
    ) {
        int slotCount = Math.min(16, inputItems.getSlots());
        int validTargets = 0;
        long totalBlood = 0L;
        long totalXp = 0L;
        boolean[] consumeSlot = new boolean[slotCount];
        for (int s = 0; s < slotCount; s++) {
            ItemStack st = inputItems.getStackInSlot(s);
            if (st.isEmpty() || ModItems.isPlaceholder(st)) {
                continue;
            }
            var yield = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper
                    .resolveDataExtractorInput(serverLevel, st);
            if (yield == null) {
                continue;
            }
            validTargets++;
            totalBlood += yield.blood();
            totalXp += yield.experience();
            consumeSlot[s] = yield.consumeInput();
        }

        if (validTargets <= 0) {
            setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.need_data_extractor_input");
            this.progress = 0;
            this.maxProgress = 0;
            return false;
        }

        appeng.api.stacks.AEKey dataFlowKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getDataFlowKey();
        appeng.api.stacks.AEKey bloodKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getBloodKey();
        appeng.api.stacks.AEKey xpKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getExperienceKey();
        if (dataFlowKey == null) {
            return false;
        }

        // Exact Data Energistics DataExtractor cycle: 5 seconds = 100 ticks, 160 AE/t = 16,000 AE/cycle
        int effDur = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.DATA_EXTRACTOR_CYCLE_TICKS;
        this.maxProgress = effDur;
        double minPerOp = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig.getStarbreakerMinEnergyPerBlock();
        double perCycle = Math.max(minPerOp, 160.0 * (double) effDur);

        boolean worked = false;
        if (this.progress < effDur) {
            int step = Math.min(Math.max(1, ticks), effDur - this.progress);
            if (!consumeEnergy((perCycle / (double) effDur) * (double) step)) {
                return false;
            }
            this.progress += step;
            worked = true;
        }

        if (this.progress >= effDur) {
            // Exact Data Energistics multi-target Data Flow formula: base * (1 + max(0, targets - 1) * 0.25)
            double multiTargetMult = 1.0 + Math.max(0, validTargets - 1) * 0.25;
            long totalDataFlow = Math.round(
                    (double) com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.DATA_EXTRACTOR_BASE_DATA_FLOW
                            * multiTargetMult
            );

            boolean canFitAny = false;
            if (totalDataFlow > 0L && insertStarbreakerAeKey(grid, storage, dataFlowKey, totalDataFlow, false) > 0L) {
                canFitAny = true;
            }
            if (!canFitAny && totalBlood > 0L && bloodKey != null
                    && insertStarbreakerAeKey(grid, storage, bloodKey, totalBlood, false) > 0L) {
                canFitAny = true;
            }
            if (!canFitAny && totalXp > 0L && xpKey != null
                    && insertStarbreakerAeKey(grid, storage, xpKey, totalXp, false) > 0L) {
                canFitAny = true;
            }

            if (!canFitAny) {
                setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.me_storage_full");
                return worked;
            }

            // Consume single-use spawn eggs (other than Witch)
            for (int s = 0; s < slotCount; s++) {
                if (consumeSlot[s]) {
                    inputItems.extractItem(s, 1, false);
                }
            }
            if (totalDataFlow > 0L) {
                insertStarbreakerAeKey(grid, storage, dataFlowKey, totalDataFlow, true);
            }
            if (totalBlood > 0L && bloodKey != null) {
                insertStarbreakerAeKey(grid, storage, bloodKey, totalBlood, true);
            }
            if (totalXp > 0L && xpKey != null) {
                insertStarbreakerAeKey(grid, storage, xpKey, totalXp, true);
            }
            this.progress = 0;
            worked = true;
            setStarbreakerStatusKey("");
        } else {
            setStarbreakerStatusKey("");
        }
        if (worked) {
            setChanged();
        }
        return worked;
    }

    private boolean tickStarbreakerDataSanctum(int ticks, IGrid grid, MEStorage storage) {
        int slotCount = Math.min(16, inputItems.getSlots());
        boolean hasJunk = false;
        for (int s = 0; s < slotCount; s++) {
            ItemStack st = inputItems.getStackInSlot(s);
            if (!st.isEmpty() && !ModItems.isPlaceholder(st)
                    && !com.sakurarina.sakuramemorial.recipe.JunkCondenseFilter.isProtectedFromJunkConsumption(st)) {
                hasJunk = true;
                break;
            }
        }
        if (!hasJunk) {
            setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.need_data_sanctum_junk");
            this.progress = 0;
            this.maxProgress = 0;
            return false;
        }

        appeng.api.stacks.AEKey dataFlowKey = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.getDataFlowKey();
        if (dataFlowKey == null) {
            return false;
        }

        // Exact Data Energistics DataSanctum Black Hole cycle: 200 ticks (10s), 2,500 AE/cycle, 1,000 Data Flow/item
        int effDur = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.DATA_SANCTUM_CYCLE_TICKS;
        this.maxProgress = effDur;
        double minPerOp = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig.getStarbreakerMinEnergyPerBlock();
        double perCycle = Math.max(minPerOp, 2_500.0);

        boolean worked = false;
        if (this.progress < effDur) {
            int step = Math.min(Math.max(1, ticks), effDur - this.progress);
            if (!consumeEnergy((perCycle / (double) effDur) * (double) step)) {
                return false;
            }
            this.progress += step;
            worked = true;
        }

        if (this.progress >= effDur) {
            int parallel = Math.max(1, upgradeStats.parallelCount());
            long flowPerItem = com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.DATA_SANCTUM_DATA_FLOW_PER_ITEM;
            int budget = parallel;
            int consumedTotal = 0;
            for (int s = 0; s < slotCount && budget > 0; s++) {
                ItemStack st = inputItems.getStackInSlot(s);
                if (st.isEmpty() || ModItems.isPlaceholder(st)
                        || com.sakurarina.sakuramemorial.recipe.JunkCondenseFilter.isProtectedFromJunkConsumption(st)) {
                    continue;
                }
                int take = Math.min(budget, st.getCount());
                long wantFlow = (long) take * flowPerItem;
                long canFitFlow = insertStarbreakerAeKey(grid, storage, dataFlowKey, wantFlow, false);
                int actual = (int) Math.min(take, canFitFlow / flowPerItem);
                if (actual <= 0) {
                    setStarbreakerStatusKey("gui.sakuramemorial.starbreaker.status.me_storage_full");
                    break;
                }
                if (consumedTotal + actual > 1 && !consumeEnergy(perCycle * (double) actual)) {
                    break;
                }
                inputItems.extractItem(s, actual, false);
                insertStarbreakerAeKey(grid, storage, dataFlowKey, (long) actual * flowPerItem, true);
                budget -= actual;
                consumedTotal += actual;
            }
            if (consumedTotal > 0) {
                this.progress = 0;
                worked = true;
                setStarbreakerStatusKey("");
            }
        } else {
            setStarbreakerStatusKey("");
        }
        if (worked) {
            setChanged();
        }
        return worked;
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
                double sim = energyService.extractAEPower((double) neededFromGrid, Actionable.SIMULATE,
                        PowerMultiplier.CONFIG);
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
        this.isWorking = working;
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState state = getBlockState();
        if (state.hasProperty(SakuraMachineBlock.WORKING) && state.getValue(SakuraMachineBlock.WORKING) != working) {
            level.setBlock(worldPosition, state.setValue(SakuraMachineBlock.WORKING, working), Block.UPDATE_ALL);
        }
    }

    private static boolean matchesAnyWhitelistOutput(List<ItemStack> items, Optional<FluidStack> fluid, ItemStack target) {
        if (target == null || target.isEmpty()) {
            return false;
        }
        if (items != null) {
            for (ItemStack out : items) {
                if (GlobalRecipeSortCache.matchesWhitelistTarget(out, target)) {
                    return true;
                }
            }
        }
        if (fluid != null && fluid.isPresent()
                && GlobalRecipeSortCache.matchesWhitelistFluidTarget(fluid.get(), target)) {
            return true;
        }
        return false;
    }

    private static boolean matchesAnyWhitelistOutput(
            List<ItemStack> items, List<FluidStack> fluids, List<GenericStack> genericKeys, ItemStack target) {
        if (target == null || target.isEmpty()) {
            return false;
        }
        if (items != null) {
            for (ItemStack out : items) {
                if (GlobalRecipeSortCache.matchesWhitelistTarget(out, target)) {
                    return true;
                }
            }
        }
        if (fluids != null) {
            for (FluidStack f : fluids) {
                if (GlobalRecipeSortCache.matchesWhitelistFluidTarget(f, target)) {
                    return true;
                }
            }
        }
        if (genericKeys != null) {
            for (GenericStack gs : genericKeys) {
                if (gs != null && GlobalRecipeSortCache.matchesWhitelistGenericKeyTarget(gs.what(), target)) {
                    return true;
                }
            }
        }
        return false;
    }

    private MachineDynamicMatch.OutputSink createOutputSink(@Nullable ItemStack whitelistTarget) {
        return new MachineDynamicMatch.OutputSink() {
            @Override
            public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
                if (whitelistTarget != null && !whitelistTarget.isEmpty()
                        && !matchesAnyWhitelistOutput(items, fluid, whitelistTarget)) {
                    return false;
                }
                return canFitOutputs(items, fluid);
            }

            @Override
            public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
                deliverOutputs(items, fluid);
                syncToClients();
            }
        };
    }

    private Optional<ResolvedTask> findActiveTask() {
        if (level == null) {
            return Optional.empty();
        }

        if (machineType == SakuraMachineType.SAKURA_HARMONIZER) {
            return findHarmonizerTask(upgradeStats.parallelCount());
        }

        // Sakura Emporium is strictly whitelist-driven and will not operate without an active whitelist
        if (machineType == SakuraMachineType.SAKURA_EMPORIUM && !hasActiveWhitelist()) {
            return Optional.empty();
        }

        ItemStack fnStack = functionSlot.getStackInSlot(0);
        if (machineType.hasFunctionSlot() && fnStack.isEmpty()) {
            return Optional.empty();
        }

        int maxParallel = upgradeStats.parallelCount();
        ResourceLocation fnGroup = ModuleRecipeGroups.getRecipeGroup(fnStack);

        // Reject unconfigured filled modules (safety guard against NPE)
        if (ModuleRecipeGroups.isUnconfiguredFilled(fnStack)) {
            return Optional.empty();
        }

        // Whitelist mode: strictly overrides default matching; iterates slots 0 -> 15
        // and NEVER falls back.
        if (hasActiveWhitelist()) {
            ensureWhitelistCacheUpToDate();
            SakuraMachineRecipeInput cachedInput = null;
            for (int slot = 0; slot < WHITELIST_SLOTS; slot++) {
                ItemStack target = whitelistItems.getStackInSlot(slot);
                if (target.isEmpty()) {
                    continue;
                }
                List<RecipeHolder<SakuraMachineRecipe>> slotCustom = cachedWhitelistRecipes[slot];
                if (slotCustom != null && !slotCustom.isEmpty()) {
                    if (machineType == SakuraMachineType.SAKURA_GERMINATOR && catalystItems.getSlots() > 1) {
                        Optional<ResolvedTask> germCustom = findGerminatorCustomTasks(maxParallel, slotCustom);
                        if (germCustom.isPresent()) {
                            return germCustom;
                        }
                    } else {
                        if (cachedInput == null) {
                            cachedInput = buildRecipeInput();
                        }
                        for (RecipeHolder<SakuraMachineRecipe> holder : slotCustom) {
                            SakuraMachineRecipe recipe = holder.value();
                            if (recipe.matches(cachedInput, level)) {
                                int batch = computeCustomRecipeBatch(recipe, cachedInput, maxParallel);
                                if (batch > 0) {
                                    final int finalBatch = batch;
                                    return Optional.of(new ResolvedTask(
                                            recipe.energy(),
                                            recipe.time(),
                                            finalBatch,
                                            () -> applyCustomRecipe(recipe, finalBatch)));
                                }
                            }
                        }
                    }
                }
                final ItemStack finalTarget = target;
                Optional<ResolvedTask> dyn = GlobalRecipeSortCache.withWhitelistTarget(finalTarget,
                        whitelistMatchComponents,
                        () -> findDynamicTask(fnStack, fnGroup, maxParallel, createOutputSink(finalTarget),
                                finalTarget));
                if (dyn.isPresent()) {
                    return dyn;
                }
            }
            return Optional.empty();
        }

        // Default pre-sorted mode (when whitelist is empty)
        Optional<ResolvedTask> customRecipe = findCustomRecipeTask(maxParallel);
        if (customRecipe.isPresent()) {
            return customRecipe;
        }

        return findDynamicTask(fnStack, fnGroup, maxParallel, createOutputSink(null), null);
    }

    private Optional<ResolvedTask> findDynamicTask(
            ItemStack fnStack,
            @Nullable ResourceLocation fnGroup,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink,
            @Nullable ItemStack whitelistTarget) {

        return switch (machineType) {
            case SAKURA_PHASOR -> {
                if (ModuleRecipeGroups.ADVANCED_AE_REACTION.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "advanced_ae", List.of("advanced_ae:reaction"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ECO_WORKING_STATION.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "neoecoae", List.of("neoecoae:integrated_working_station"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ECO_LARGE_WORKING_STATION.equals(fnGroup)) {
                    Optional<ResolvedTask> largeEco = wrapDynamic(SoftModRecipeBridge.matchEcoLargeWorkingStation(
                            level, inputItems, inputFluidTank, maxParallel, sink));
                    if (largeEco.isPresent()) {
                        yield largeEco;
                    }
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "neoecoae", List.of("neoecoae:integrated_working_station"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ENTROPY_REACTION_CHAMBER.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs", List.of("ae2:entropy", "ae2cs:entropy_variation_reaction_chamber"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.GENESIS_SYNTHESIZER.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "appgen", List.of("appgen:synthesizing"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.isMekanismPhasorGroup(fnGroup)) {
                    yield wrapDynamic(MekanismRecipeBridge.matchPhasorModule(
                            level, fnGroup, inputItems, inputFluidTank, inputFluidTank2, chemicalHandler, maxParallel,
                            sink));
                }
                if (ModuleRecipeGroups.AA_CANOLA_PRESS.equals(fnGroup)) {
                    yield wrapDynamic(
                            SoftModRecipeBridge.matchActuallyAdditionsPressing(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AA_FERMENTING.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchActuallyAdditionsFermenting(
                            level, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.IE_COKE_OVEN.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                            .matchCokeOven(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.IE_SQUEEZER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                            .matchSqueezerOrFermenter(level, "immersiveengineering:squeezer", inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.IE_FERMENTER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                            .matchSqueezerOrFermenter(level, "immersiveengineering:fermenter", inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.IE_BOTTLING_MACHINE.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                            .matchBottling(level, inputItems, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.IF_FLUID_EXTRACTOR.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.IndustrialForegoingRecipeCompat
                            .matchFluidExtractor(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.IFE_INFUSER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.IndustrialForegoingRecipeCompat
                            .matchExtraInfuser(level, inputItems, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ORITECH_COOLER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                            .matchSingleFluidRecipe(level, "oritech:cooler", 1000.0, inputItems, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ORITECH_CENTRIFUGE_FLUID.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                            .matchSingleFluidRecipe(level, "oritech:centrifuge_fluid", 1600.0, inputItems, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PNC_THERMO_PLANT.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.PneumaticCraftRecipeCompat
                            .matchThermoPlant(level, inputItems, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PNC_HEAT_FRAME_COOLING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.PneumaticCraftRecipeCompat
                            .matchHeatFrameCooling(level, inputItems, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ER_FLUIDIZER_SOLID.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtremeReactorsRecipeCompat
                            .matchFluidizerSolid(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ER_FLUIDIZER_SOLID_MIXING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtremeReactorsRecipeCompat
                            .matchFluidizerSolidMixing(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ER_REPROCESSOR.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtremeReactorsRecipeCompat
                            .matchReprocessor(level, inputItems, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.NC_MELTER.equals(fnGroup)
                        || ModuleRecipeGroups.NC_INGOT_FORMER.equals(fnGroup)
                        || ModuleRecipeGroups.NC_FLUID_INFUSER.equals(fnGroup)
                        || ModuleRecipeGroups.NC_CRYSTALLIZER.equals(fnGroup)
                        || ModuleRecipeGroups.NC_FLUID_ENRICHER.equals(fnGroup)
                        || ModuleRecipeGroups.NC_SUPERCOOLER.equals(fnGroup)
                        || ModuleRecipeGroups.NC_IRRADIATOR.equals(fnGroup)
                        || ModuleRecipeGroups.NC_SUBATOMIC_LIQUIFIER.equals(fnGroup)
                        || ModuleRecipeGroups.NC_GAS_SCRUBBER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.NuclearCraftRecipeCompat
                            .matchProcessor(level, fnGroup.toString(), inputItems, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.NC_FISSION_REACTOR.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.NuclearCraftRecipeCompat
                            .matchFissionReactor(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.NC_TURBINE.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.NuclearCraftRecipeCompat
                            .matchTurbine(level, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.EVILCRAFT_BLOOD_INFUSER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.EvilCraftRecipeCompat
                            .matchBloodInfuser(level, inputItems, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PB_BOTTLER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat
                            .matchBottler(level, inputItems, inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AD_ASTRA_CRYO_FREEZING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.AdAstraRecipeCompat
                            .matchCryoFreezing(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AD_ASTRA_REFINING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.AdAstraRecipeCompat
                            .matchFluidToFluid(level, "ad_astra:refining", inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AD_ASTRA_OXYGEN_LOADING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.AdAstraRecipeCompat
                            .matchFluidToFluid(level, "ad_astra:oxygen_loading", inputFluidTank, inputFluidTank2, maxParallel, sink));
                }
                if (ModuleRecipeGroups.VAPORIZATION.equals(fnGroup)
                        || ModuleRecipeGroups.CONDENSATION.equals(fnGroup)
                        || ModuleRecipeGroups.SUBLIMATION.equals(fnGroup)
                        || ModuleRecipeGroups.DEPOSITION.equals(fnGroup)) {
                    yield wrapDynamic(MekanismRecipeBridge.matchPhasorChemical(
                            level, fnGroup, inputItems, inputFluidTank, inputFluidTank2, chemicalHandler, maxParallel, sink));
                }
                if (ModuleRecipeGroups.MELTING.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAllTheOresPhasorMelting(inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.isMoldGroup(fnGroup) || ModuleRecipeGroups.SOLIDIFICATION.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAllTheOresPhasorCasting(fnStack, inputFluidTank,
                            maxParallel, sink));
                }
                yield Optional.empty();
            }

            case SAKURA_CALCINER -> {
                if (ModuleRecipeGroups.MEK_SMELTING.equals(fnGroup)) {
                    yield wrapDynamic(
                            MekanismRecipeBridge.matchSmeltingSimultaneous(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ENDERIO_SMELTING.equals(fnGroup)) {
                    yield wrapDynamic(
                            SoftModRecipeBridge.matchEnderIoSingleSmelting(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AVARITIA_STOVE.equals(fnGroup)
                        && net.neoforged.fml.ModList.get().isLoaded("avaritia_delight")) {
                    yield wrapDynamic(
                            com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat.matchAvaritiaStove(
                                    level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.IE_BLAST_FURNACE.equals(fnGroup)) {
                    yield wrapDynamic(
                            com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat.matchBlastFurnace(
                                    level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.FA_CLIBANO_COMBUSTION.equals(fnGroup)) {
                    yield wrapDynamic(
                            com.sakurarina.sakuramemorial.compat.external.ForbiddenArcanusRecipeCompat.matchClibanoCombustion(
                                    level, inputItems, maxParallel, sink));
                }
                // Calciner adapts vanilla Smelting / Blasting / Smoking / Campfire recipes (10
                // AE/tick, simultaneous across all 16 slots)
                yield findVanillaCookingTask(fnGroup, maxParallel, whitelistTarget);
            }

            case SAKURA_GERMINATOR -> {
                if (ModuleRecipeGroups.PLANTING.equals(fnGroup)) {
                    yield findGerminatorPlantingTask(maxParallel, sink);
                }
                if (ModuleRecipeGroups.IE_CLOCHE.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                            .matchCloche(level, catalystItems, inputFluidTank, maxParallel, sink));
                }
                yield findGerminatorBuddingTask(fnGroup, maxParallel, sink);
            }

            case SAKURA_COLLAPSOR -> {
                if (ModuleRecipeGroups.EC_COMPRESSOR.equals(fnGroup)
                        && net.neoforged.fml.ModList.get().isLoaded("extendedcrafting")) {
                    yield wrapDynamic(matchCollapsorSingularity(true, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AVARITIA_COMPRESSOR.equals(fnGroup)
                        && net.neoforged.fml.ModList.get().isLoaded("avaritia")) {
                    yield wrapDynamic(matchCollapsorSingularity(false, maxParallel, sink));
                }
                // Collapsor runs Matter Ball (any 256 items excluding Matter
                // Ball/Singularity/Singularity Cube, or any 256,000 mB fluid),
                // Singularity, and Data Energistics Singularity Block
                yield wrapDynamic(VanillaPackingRecipeHelper.matchCollapsor(fnStack, inputItems, inputFluidTank,
                        maxParallel, sink));
            }

            case SAKURA_SYNTHESIZER -> {
                if (ModuleRecipeGroups.CREATE_POLISHING.equals(fnGroup)
                        && net.neoforged.fml.ModList.get().isLoaded("create")) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat
                            .matchSingleItemProcessing(
                                    level, "create:sandpaper_polishing", inputItems, maxParallel, 600.0, 20, sink));
                }
                if (ModuleRecipeGroups.PLATE_MOLD.equals(fnGroup)
                        && net.neoforged.fml.ModList.get().isLoaded("create")) {
                    Optional<ResolvedTask> pressing = wrapDynamic(
                            com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat
                                    .matchSingleItemProcessing(
                                            level, "create:pressing", inputItems, maxParallel, 800.0, 20, sink));
                    if (pressing.isPresent()) {
                        yield pressing;
                    }
                }
                if (ModuleRecipeGroups.WIRE_MOLD.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.recipe.WireMoldRecipeHelper
                            .matchWireMold(inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.CIRCUIT_CUTTER.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "extendedae", List.of("extendedae:circuit_cutter"),
                            inputItems, null, maxParallel, sink));
                }
                if (ModuleRecipeGroups.CIRCUIT_CUTTER_PLUS.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "extendedae_plus",
                            List.of("extendedae_plus:super_circuit_cutter", "extendedae_plus:circuit_cutter_plus",
                                    "extendedae:circuit_cutter"),
                            inputItems, null, maxParallel, sink));
                }
                if (ModuleRecipeGroups.IE_METAL_PRESS.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                            .matchMetalPress(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PNC_ASSEMBLY_DRILL.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.PneumaticCraftRecipeCompat
                            .matchAssembly(level, "pneumaticcraft:assembly_drill", inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PNC_ASSEMBLY_LASER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.PneumaticCraftRecipeCompat
                            .matchAssembly(level, "pneumaticcraft:assembly_laser", inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AD_ASTRA_COMPRESSING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.AdAstraRecipeCompat
                            .matchCompressing(level, inputItems, maxParallel, sink));
                }
                Optional<ResolvedTask> packing = wrapDynamic(
                        VanillaPackingRecipeHelper.matchPackingOrUnpacking(level, fnStack, inputItems, maxParallel,
                                sink));
                if (packing.isPresent()) {
                    yield packing;
                }
                Optional<ResolvedTask> atoSynth = wrapDynamic(
                        SoftModRecipeBridge.matchAllTheOresSynthesizer(fnStack, inputItems, maxParallel, sink));
                if (atoSynth.isPresent()) {
                    yield atoSynth;
                }
                yield wrapDynamic(Ae2RecipeCompat.matchInscriberPress(level, fnStack, inputItems, maxParallel, sink));
            }

            case SAKURA_DISINTEGRATOR -> {
                if (ModuleRecipeGroups.CRYSTAL_INFUSER.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs", List.of("ae2cs:crystal_infuser_recipe", "ae2cs:crystal_infuser"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                yield matchDisintegratorSimultaneous(fnGroup, maxParallel, whitelistTarget, sink);
            }

            case SAKURA_POLYMERIZER -> {
                if (ModuleRecipeGroups.ECOP_PROCESSOR_ASSEMBLER.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "neoecoprototype", List.of("neoecoprototype:processor_assembler"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.CIRCUIT_ETCHER.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs", List.of("ae2cs:circuit_etcher_recipe", "ae2cs:circuit_etcher"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.CRYSTAL_AGGREGATOR.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs",
                            List.of("ae2cs:crystal_aggregator_recipe", "ae2cs:crystal_aggregator"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AE_PROCESSOR.equals(fnGroup)) {
                    yield wrapDynamic(Ae2RecipeCompat.matchInscriberProcessor(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.MEK_COMBINING.equals(fnGroup)) {
                    yield wrapDynamic(MekanismRecipeBridge.matchCombining(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.MEKMM_PRESSING.equals(fnGroup)) {
                    yield wrapDynamic(MekanismRecipeBridge.matchMekmmPressing(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.IE_ALLOY.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                            .matchAlloy(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ORITECH_ASSEMBLER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                            .matchItemRecipe(level, "oritech:assembler", 1600.0, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ORITECH_FOUNDRY.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                            .matchItemRecipe(level, "oritech:foundry", 1400.0, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ORITECH_ATOMIC_FORGE.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                            .matchItemRecipe(level, "oritech:atomic_forge", 4000.0, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ORITECH_PARTICLE_COLLISION.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                            .matchItemRecipe(level, "oritech:particle_collision", 8000.0, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.NC_ALLOY_SMELTER.equals(fnGroup)
                        || ModuleRecipeGroups.NC_ASSEMBLER.equals(fnGroup)
                        || ModuleRecipeGroups.NC_PRESSURIZER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.NuclearCraftRecipeCompat
                            .matchProcessor(level, fnGroup.toString(), inputItems, null, null, maxParallel, sink));
                }
                if (ModuleRecipeGroups.MALUM_RUNEWORKING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.MalumRecipeCompat
                            .matchRuneworking(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PB_BREEDING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat
                            .matchBeeBreeding(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PB_INCUBATION.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat
                            .matchIncubation(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PB_BEE_CONVERSION.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat
                            .matchBeeConversion(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PB_ITEM_CONVERSION.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat
                            .matchItemConversion(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PB_BLOCK_CONVERSION.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat
                            .matchBlockConversion(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AD_ASTRA_ALLOYING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.AdAstraRecipeCompat
                            .matchAlloying(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ALLOYING_2X.equals(fnGroup)) {
                    yield wrapDynamic(
                            SoftModRecipeBridge.matchEnderIoAlloySmelter(level, 2, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.CREATE_ITEM_APPLICATION.equals(fnGroup)) {
                    if (net.neoforged.fml.ModList.get().isLoaded("create")) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat
                                .matchDeployingOrItemApplication(
                                        level, inputItems, maxParallel, sink));
                    }
                    yield Optional.empty();
                }
                if (ModuleRecipeGroups.ALLOYING_3X.equals(fnGroup)) {
                    yield wrapDynamic(
                            SoftModRecipeBridge.matchEnderIoAlloySmelter(level, 3, inputItems, maxParallel, sink));
                }
                yield Optional.empty();
            }

            case SAKURA_REFLUENTOR -> {
                if (ModuleRecipeGroups.AE2CS_CRYSTAL_GROWTH_CHAMBER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.recipe.CrystalGrowthRegistry
                            .matchAe2csSeedGrowth(inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AE_CHARGER.equals(fnGroup)) {
                    yield wrapDynamic(Ae2RecipeCompat.matchCharger(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AA_LASER.equals(fnGroup)) {
                    yield wrapDynamic(
                            SoftModRecipeBridge.matchActuallyAdditionsLaser(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AA_EMPOWERER.equals(fnGroup)) {
                    yield wrapDynamic(
                            SoftModRecipeBridge.matchActuallyAdditionsEmpowerer(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.POWAH_ENERGIZING.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchPowahEnergizing(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ORITECH_LASER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                            .matchItemRecipe(level, "oritech:laser", 2000.0, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PNC_EXPLOSION_CRAFTING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.PneumaticCraftRecipeCompat
                            .matchExplosionCrafting(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.FLUX_DUST_CRUSHING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.FluxDustRecipeCompat
                            .matchFluxDustConversion(inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.OCCULTISM_SPIRIT_FIRE.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.OccultismRecipeCompat
                            .matchSingleInput(level, "occultism:spirit_fire", 800.0, 20, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.MALUM_SPIRIT_FOCUSING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.MalumRecipeCompat
                            .matchSpiritFocusing(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.MALUM_VOID_FAVOR.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.MalumRecipeCompat
                            .matchSingleInput(level, "malum:void_favor", "input", "result", 1600.0, 40, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.MALUM_UNCHAINED_TRANSMUTATION.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.MalumRecipeCompat
                            .matchSingleInput(level, "malum:unchained_transmutation", "ingredient", "output", 1200.0, 40, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.EVILCRAFT_ENVIRONMENTAL_ACCUMULATOR.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.EvilCraftRecipeCompat
                            .matchEnvironmentalAccumulator(level, inputItems, maxParallel, sink));
                }
                if (SakuraMachineType.isWorldTransformTrigger(fnStack)) {
                    yield wrapDynamic(Ae2RecipeCompat.matchTransform(level, fnStack, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AE2_GVT_GRAVITY.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2GvtGravity(inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AE2LT_LIGHTNING.equals(fnGroup)
                        || ModuleRecipeGroups.AE2LT_NATURAL_LIGHTNING.equals(fnGroup)
                        || ModuleRecipeGroups.AE2LT_FIRMAMENT_CONVERSION.equals(fnGroup)
                        || SakuraMachineType.isAe2LtOverloadTntItem(fnStack.getItem())) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2LtLightning(
                            level, fnStack, mainNode.getGrid(), actionSource, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.DATA_ENERGISTICS_CONVERSION.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchDataEnergisticsConversion(
                            level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.EXTENDEDAE_CRYSTAL_FIXER.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchExtendedAeCrystalFixer(
                            level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.CRYSTAL_ASSEMBLER.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "extendedae", List.of("extendedae:crystal_assembler"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.CRYSTAL_ASSEMBLER_PLUS.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "extendedae_plus",
                            List.of("extendedae_plus:super_crystal_assembler", "extendedae_plus:crystal_assembler_plus",
                                    "extendedae:crystal_assembler"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.CRYSTAL_INFUSER.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2cs", List.of("ae2cs:crystal_infuser_recipe", "ae2cs:crystal_infuser"),
                            inputItems, inputFluidTank, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ENDERIO_SLICING.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchEnderIoSlicing(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.ENDERIO_SOUL_BINDING.equals(fnGroup)) {
                    yield wrapDynamic(
                            SoftModRecipeBridge.matchEnderIoSoulBinding(
                                    level, inputItems, inputFluidTank, null, null, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AE2TS_TRANSFORM.equals(fnGroup)) {
                    yield wrapDynamic(SoftModRecipeBridge.matchAe2AddonModule(
                            level, "ae2ts", List.of("ae2ts:transform"),
                            inputItems, null, maxParallel, sink));
                }
                yield Optional.empty();
            }
            case SAKURA_GALVANIZER, SAKURA_GENERATOR, SAKURA_FORGER, SAKURA_HARMONIZER, SAKURA_STARBREAKER -> Optional.empty();
            case SAKURA_MIXER -> {
                MachineDynamicMatch.OutputSink mixerSink = new MachineDynamicMatch.OutputSink() {
                    @Override
                    public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
                        if (whitelistTarget != null && !whitelistTarget.isEmpty()
                                && !matchesAnyWhitelistOutput(items, fluid, whitelistTarget)) {
                            return false;
                        }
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
            case SAKURA_FABRICATOR -> {
                if (net.neoforged.fml.ModList.get().isLoaded("create")
                        && ModuleRecipeGroups.CREATE_MECHANICAL_CRAFTING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat
                            .matchMechanicalCrafting(
                                    level, inputItems, maxParallel, sink));
                }
                if (net.neoforged.fml.ModList.get().isLoaded("extendedcrafting")) {
                    if (ModuleRecipeGroups.EC_BASIC_TABLE.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchExtendedCraftingTable(level, 1, inputItems, maxParallel, sink));
                    }
                    if (ModuleRecipeGroups.EC_ADVANCED_TABLE.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchExtendedCraftingTable(level, 2, inputItems, maxParallel, sink));
                    }
                    if (ModuleRecipeGroups.EC_ELITE_TABLE.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchExtendedCraftingTable(level, 3, inputItems, maxParallel, sink));
                    }
                    if (ModuleRecipeGroups.EC_ULTIMATE_TABLE.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchExtendedCraftingTable(level, 4, inputItems, maxParallel, sink));
                    }
                    if (ModuleRecipeGroups.EC_COMBINATION.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchExtendedCombination(level, inputItems, maxParallel, sink));
                    }
                    if (ModuleRecipeGroups.EC_ENDER_CRAFTING.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchExtendedSimpleType(level, "extendedcrafting:ender_crafter", inputItems,
                                        maxParallel,
                                        com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat.DEFAULT_FALLBACK_ENERGY,
                                        com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat.DEFAULT_FALLBACK_TIME,
                                        sink));
                    }
                    if (ModuleRecipeGroups.EC_FLUX_CRAFTING.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchExtendedSimpleType(level, "extendedcrafting:flux_crafter", inputItems,
                                        maxParallel,
                                        com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat.DEFAULT_FALLBACK_ENERGY,
                                        com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat.DEFAULT_FALLBACK_TIME,
                                        sink));
                    }
                }
                if (net.neoforged.fml.ModList.get().isLoaded("avaritia")) {
                    if (ModuleRecipeGroups.AVARITIA_SCULK_TABLE.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchAvaritiaTable(level, 1, inputItems, maxParallel, sink));
                    }
                    if (ModuleRecipeGroups.AVARITIA_NETHER_TABLE.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchAvaritiaTable(level, 2, inputItems, maxParallel, sink));
                    }
                    if (ModuleRecipeGroups.AVARITIA_END_TABLE.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchAvaritiaTable(level, 3, inputItems, maxParallel, sink));
                    }
                    if (ModuleRecipeGroups.AVARITIA_EXTREME_TABLE.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchAvaritiaTable(level, 4, inputItems, maxParallel, sink));
                    }
                    if (ModuleRecipeGroups.AVARITIA_SMITHING.equals(fnGroup)) {
                        yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                                .matchAvaritiaExtremeSmithing(level, inputItems, maxParallel, sink));
                    }
                }
                if (net.neoforged.fml.ModList.get().isLoaded("farmersdelight")
                        && ModuleRecipeGroups.FD_COOKING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                            .matchCookingPot(level, "farmersdelight:cooking", inputItems, maxParallel, sink));
                }
                if (net.neoforged.fml.ModList.get().isLoaded("avaritia_delight")
                        && ModuleRecipeGroups.AVARITIA_COOKING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                            .matchAvaritiaCooking(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.MA_INFUSION.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.MysticalAgricultureRecipeCompat
                            .matchInfusion(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.MA_AWAKENING.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.MysticalAgricultureRecipeCompat
                            .matchAwakening(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.OCCULTISM_RITUAL.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.OccultismRecipeCompat
                            .matchRitual(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.MALUM_SPIRIT_INFUSION.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.MalumRecipeCompat
                            .matchSpiritInfusion(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.AD_ASTRA_NASA_WORKBENCH.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.AdAstraRecipeCompat
                            .matchNasaWorkbench(level, inputItems, maxParallel, sink));
                }
                if (ModuleRecipeGroups.PNC_PRESSURE_CHAMBER.equals(fnGroup)) {
                    yield wrapDynamic(com.sakurarina.sakuramemorial.compat.external.PneumaticCraftRecipeCompat
                            .matchPressureChamber(level, inputItems, maxParallel, sink));
                }
                yield wrapDynamic(SoftModRecipeBridge.matchDraconicFusion(
                        level, fnStack, inputItems, maxParallel, sink));
            }
            case SAKURA_BOTTLING_STATION -> {
                Optional<ResolvedTask> builtIn = wrapDynamic(
                        com.sakurarina.sakuramemorial.recipe.SakuraBottlingRecipeHelper.matchBottling(
                                inputItems, inputFluidTank, chemicalHandler, maxParallel, sink));
                if (builtIn.isPresent()) {
                    yield builtIn;
                }
                if (net.neoforged.fml.ModList.get().isLoaded("create")) {
                    yield wrapDynamic(
                            com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat.matchFilling(
                                    level, inputItems, inputFluidTank, maxParallel, sink));
                }
                yield Optional.empty();
            }
            case SAKURA_VACUUM_STATION ->
                wrapDynamic(com.sakurarina.sakuramemorial.recipe.SakuraVacuumRecipeHelper.matchVacuum(
                        level, inputItems, outputFluidTank, chemicalHandler, maxParallel, sink));
            case SAKURA_TIDEVEIL ->
                wrapDynamic(com.sakurarina.sakuramemorial.recipe.SakuraTideveilRegistry.matchFishing(
                        level, worldPosition, catalystItems, inputFluidTank, maxParallel, sink));
            case SAKURA_EMPORIUM ->
                wrapDynamic(com.sakurarina.sakuramemorial.recipe.SakuraEmporiumRegistry.matchTrade(
                        level, fnStack, inputItems, maxParallel, sink));
            case SAKURA_DREAMWEAVER -> {
                DreamweaverRecipeMatcher.DreamweaverSink dwSink = new DreamweaverRecipeMatcher.DreamweaverSink() {
                    private List<GenericStack> mergeFluidAndKeyOutputs(List<FluidStack> fluids,
                            List<GenericStack> genericKeys) {
                        if (fluids.isEmpty()) {
                            return genericKeys;
                        }
                        List<GenericStack> merged = new ArrayList<>(genericKeys.size() + fluids.size());
                        merged.addAll(genericKeys);
                        for (FluidStack f : fluids) {
                            if (f != null && !f.isEmpty()) {
                                merged.add(new GenericStack(appeng.api.stacks.AEFluidKey.of(f), f.getAmount()));
                            }
                        }
                        return merged;
                    }

                    @Override
                    public boolean canFit(List<ItemStack> items, List<FluidStack> fluids,
                            List<GenericStack> genericKeys) {
                        if (whitelistTarget != null && !whitelistTarget.isEmpty()
                                && !matchesAnyWhitelistOutput(items, fluids, genericKeys, whitelistTarget)) {
                            return false;
                        }
                        if (!items.isEmpty() && !canFitOutputs(items, Optional.empty())) {
                            return false;
                        }
                        List<GenericStack> combined = mergeFluidAndKeyOutputs(fluids, genericKeys);
                        return outputGenericKeys == null || outputGenericKeys.canFitAll(combined);
                    }

                    @Override
                    public void deliver(List<ItemStack> items, List<FluidStack> fluids,
                            List<GenericStack> genericKeys) {
                        if (!items.isEmpty()) {
                            deliverOutputs(items, Optional.empty());
                        }
                        List<GenericStack> combined = mergeFluidAndKeyOutputs(fluids, genericKeys);
                        if (outputGenericKeys != null && !combined.isEmpty()) {
                            for (GenericStack gs : combined) {
                                if (gs != null && gs.amount() > 0L) {
                                    outputGenericKeys.insert(gs.what(), gs.amount(), Actionable.MODULATE, actionSource);
                                }
                            }
                        }
                    }
                };
                yield wrapDynamic(DreamweaverRecipeMatcher.match(
                        level, fnStack, inputItems, null, null, inputGenericKeys,
                        maxParallel, hasDreamweaverMultiplicationCard(), hasDreamweaverLightningMatrix(), dwSink));
            }
        };
    }

    // ==================== Sakura Generator (Passive 100 AE/t + Parallel Fuel
    // Burning) ====================

    private boolean tickSakuraGenerator(int ticks) {
        int effTicks = Math.max(1, ticks);
        int speedMult = upgradeStats.speedMultiplier();

        // 0. Dispatch any buffered power according to AE Output Card priority
        IGrid grid = mainNode.getGrid();
        dispatchGeneratorPower(grid, effTicks);

        // Full-buffer auto-stop: when internal buffer is full and ME network cannot
        // accept more, stop completely (0 AE/t) without consuming fuel or coolant
        if (storedEnergy >= maxEnergy) {
            genCurrentTotalAePerTick = 0L;
            this.progress = genBurnTicks;
            this.maxProgress = genMaxBurnTicks;
            return false;
        }

        // 0b. Resolve active coolant efficiency multiplier (1.5x Water, 16x Glacial Aether)
        double coolantMult = 1.0;
        if (genCoolantTicks <= 0 && !inputFluidTank2.isEmpty()) {
            double candidateMult = com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper
                    .getCoolantMultiplier(inputFluidTank2.getFluid());
            if (candidateMult > 1.0) {
                int batchMb = Math.max(effTicks,
                        com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.COOLANT_BATCH_MB);
                FluidStack drained = inputFluidTank2.drain(batchMb, IFluidHandler.FluidAction.EXECUTE);
                if (!drained.isEmpty()) {
                    genCoolantTicks = drained.getAmount();
                    genCoolantMultiplierTenths = (int) Math.round(candidateMult * 10.0);
                }
            }
        }
        if (genCoolantTicks > 0) {
            int usedCoolantTicks = Math.min(genCoolantTicks, effTicks);
            double activeMult = Math.max(1.0, genCoolantMultiplierTenths / 10.0);
            genCoolantTicks -= usedCoolantTicks;
            if (usedCoolantTicks >= effTicks) {
                coolantMult = activeMult;
            } else {
                // Remaining ticks in this call try to refill from coolant tank if available
                int remaining = effTicks - usedCoolantTicks;
                double nextMult = 1.0;
                if (!inputFluidTank2.isEmpty()) {
                    double candidateMult = com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper
                            .getCoolantMultiplier(inputFluidTank2.getFluid());
                    if (candidateMult > 1.0) {
                        int batchMb = Math.max(remaining,
                                com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.COOLANT_BATCH_MB);
                        FluidStack drained = inputFluidTank2.drain(batchMb, IFluidHandler.FluidAction.EXECUTE);
                        if (!drained.isEmpty()) {
                            int extraUsed = Math.min(drained.getAmount(), remaining);
                            genCoolantTicks = drained.getAmount() - extraUsed;
                            genCoolantMultiplierTenths = (int) Math.round(candidateMult * 10.0);
                            nextMult = candidateMult;
                            coolantMult = (usedCoolantTicks * activeMult + extraUsed * nextMult
                                    + (remaining - extraUsed) * 1.0) / (double) effTicks;
                        } else {
                            coolantMult = (usedCoolantTicks * activeMult + remaining * 1.0) / (double) effTicks;
                        }
                    } else {
                        coolantMult = (usedCoolantTicks * activeMult + remaining * 1.0) / (double) effTicks;
                    }
                } else {
                    coolantMult = (usedCoolantTicks * activeMult + remaining * 1.0) / (double) effTicks;
                }
            }
            if (genCoolantTicks <= 0 && inputFluidTank2.isEmpty()) {
                genCoolantTicks = 0;
                genCoolantMultiplierTenths = 10;
            }
        } else {
            genCoolantMultiplierTenths = 10;
        }

        double passiveAePerTick = (double) com.sakurarina.sakuramemorial.config.SakuraServerConfig
                .getGeneratorPassiveAePerTick();
        double baseGenerated = passiveAePerTick * effTicks;

        // 1. If no active burn remaining, immediately consume up to maxParallel fuel
        // units (anti-exploit)
        if (genBurnTicks <= 0) {
            int maxParallel = Math.max(1, upgradeStats.parallelCount());
            int unitsConsumed = 0;
            double totalBurnTicks = 0.0;

            for (int slot = 0; slot < inputItems.getSlots() && unitsConsumed < maxParallel; slot++) {
                ItemStack stack = inputItems.getStackInSlot(slot);
                int burn = com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.getSolidBurnTicks(stack);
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
                double ticksPerMb = com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper
                        .getFluidBurnTicksPerMb(inputFluidTank.getFluid());
                int unitMb = com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.FLUID_UNIT_MB;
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

            if (unitsConsumed < maxParallel && chemicalHandler != null
                    && !chemicalHandler.isTankEmpty(IPhasorChemicalHandler.INPUT_TANK)) {
                double chemTicksPerMb = PhasorChemicalBridge.getGeneratorChemicalBurnTicksPerMb(
                        chemicalHandler, IPhasorChemicalHandler.INPUT_TANK);
                long chemAmt = chemicalHandler.getChemicalAmount(IPhasorChemicalHandler.INPUT_TANK);
                int unitMb = com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.CHEMICAL_UNIT_MB;
                if (chemTicksPerMb > 0.0 && chemAmt > 0L) {
                    long availUnits = chemAmt >= unitMb ? (chemAmt / unitMb) : 1L;
                    int takeUnits = (int) Math.min(maxParallel - unitsConsumed, availUnits);
                    long drainMb = chemAmt >= unitMb ? (long) takeUnits * unitMb : chemAmt;
                    long drained = PhasorChemicalBridge.drainChemical(
                            chemicalHandler, IPhasorChemicalHandler.INPUT_TANK, drainMb);
                    if (drained > 0L) {
                        int actualUnits = drained >= unitMb ? Math.max(1, (int) (drained / unitMb)) : 1;
                        unitsConsumed += actualUnits;
                        totalBurnTicks += drained * chemTicksPerMb;
                    }
                }
            }

            if (unitsConsumed > 0) {
                genActiveParallel = unitsConsumed;
                genMaxBurnTicks = Math.max(1, (int) Math.round(totalBurnTicks / (double) unitsConsumed));
                genBurnTicks = genMaxBurnTicks;
                genBonusAePerTick = Math.round(unitsConsumed
                        * com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.AE_PER_BURN_TICK);
                setChanged();
            }
        }

        // 2. Burn active ticks (Acceleration Card speeds up burn & output
        // proportionally; Coolant multiplies total generation efficiency)
        boolean burning = false;
        double displayMult = Math.max(1.0, genCoolantMultiplierTenths / 10.0);
        if (genBurnTicks > 0) {
            int step = Math.min(genBurnTicks, speedMult * effTicks);
            baseGenerated += step * (double) genBonusAePerTick;
            genBurnTicks -= step;
            double ratePerTick = (passiveAePerTick
                    + (double) genBonusAePerTick * speedMult) * displayMult;
            genCurrentTotalAePerTick = Math.round(ratePerTick);
            burning = true;
            if (genBurnTicks <= 0) {
                genBurnTicks = 0;
                genMaxBurnTicks = 0;
                genActiveParallel = 0;
                genBonusAePerTick = 0L;
            }
        } else {
            genCurrentTotalAePerTick = Math.round(passiveAePerTick * displayMult);
        }

        double generated = baseGenerated * coolantMult;

        // 3. Buffer into storedEnergy and dispatch according to AE Output Card priority
        long genLong = Math.round(generated);
        if (genLong > 0L) {
            storedEnergy = Math.min(maxEnergy, MachineUpgradeStats.saturatedAdd(storedEnergy, genLong));
        }
        dispatchGeneratorPower(grid, effTicks);

        this.progress = genBurnTicks;
        this.maxProgress = genMaxBurnTicks;
        setChanged();
        return burning || genLong > 0L;
    }

    private void dispatchGeneratorPower(@Nullable IGrid grid, int effTicks) {
        if (storedEnergy <= 0L) {
            return;
        }
        boolean aeFirst = upgradeStats.hasAeOutput() && aeExportFirst;
        if (aeFirst) {
            pushGeneratorEnergyToGrid(grid, effTicks);
            pushGeneratorEnergyToSides(effTicks);
            pushBatterySlotPower(effTicks);
        } else {
            pushBatterySlotPower(effTicks);
            pushGeneratorEnergyToSides(effTicks);
            pushGeneratorEnergyToGrid(grid, effTicks);
        }
    }

    private void pushGeneratorEnergyToSides(int effTicks) {
        if (level == null || level.isClientSide || storedEnergy <= 0L) {
            return;
        }
        long maxOutAe = MachineUpgradeStats.saturatedMultiply(
                Math.max(upgradeStats.maxEnergyIo(), Math.max(100L, genCurrentTotalAePerTick)),
                Math.max(1L, effTicks));
        for (Direction dir : Direction.values()) {
            if (storedEnergy <= 0L) {
                break;
            }
            if (!getSideMode(dir).canOutput()) {
                continue;
            }
            BlockPos neighborPos = worldPosition.relative(dir);
            Direction neighborSide = dir.getOpposite();

            // 1. Direct AE output to adjacent IAEPowerStorage or external ME grid host
            BlockEntity neighborBe = level.getBlockEntity(neighborPos);
            if (neighborBe instanceof appeng.api.networking.energy.IAEPowerStorage aeStorage) {
                String clsName = neighborBe.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
                AccessRestriction flow = aeStorage.getPowerFlow();
                if (!clsName.contains("creative") && flow != AccessRestriction.READ && flow != AccessRestriction.NO_ACCESS) {
                    double toInject = Math.min(storedEnergy, maxOutAe);
                    double leftover = aeStorage.injectAEPower(toInject, Actionable.MODULATE);
                    long injected = Math.round(toInject - leftover);
                    if (injected > 0L) {
                        storedEnergy = Math.max(0L, storedEnergy - injected);
                        setChanged();
                        continue;
                    }
                }
            } else if (neighborBe instanceof IInWorldGridNodeHost host) {
                IGridNode neighborNode = host.getGridNode(neighborSide);
                if (neighborNode != null && neighborNode.getGrid() != null
                        && neighborNode.getGrid() != mainNode.getGrid()
                        && !hasCreativeEnergyCell(neighborNode.getGrid())) {
                    double toInject = Math.min(storedEnergy, maxOutAe);
                    double leftover = neighborNode.getGrid().getEnergyService().injectPower(toInject, Actionable.MODULATE);
                    long injected = Math.round(toInject - leftover);
                    if (injected > 0L) {
                        storedEnergy = Math.max(0L, storedEnergy - injected);
                        setChanged();
                        continue;
                    }
                }
            }

            // 2. Forge Energy (FE) output to adjacent IEnergyStorage (1 AE = 2 FE)
            if (storedEnergy <= 0L) {
                break;
            }
            IEnergyStorage neighborFe = level.getCapability(Capabilities.EnergyStorage.BLOCK, neighborPos, neighborSide);
            if (neighborFe != null && neighborFe.canReceive()) {
                long maxOutFe = Math.min(Integer.MAX_VALUE,
                        MachineUpgradeStats.saturatedMultiply(Math.min(storedEnergy, maxOutAe), FE_PER_AE));
                int alignedReq = (int) (maxOutFe - (maxOutFe % FE_PER_AE));
                if (alignedReq >= FE_PER_AE) {
                    int simFe = neighborFe.receiveEnergy(alignedReq, true);
                    int alignedFe = simFe - (simFe % FE_PER_AE);
                    if (alignedFe >= FE_PER_AE) {
                        int acceptedFe = neighborFe.receiveEnergy(alignedFe, false);
                        long consumedAe = acceptedFe / FE_PER_AE;
                        if (consumedAe > 0L) {
                            storedEnergy = Math.max(0L, storedEnergy - consumedAe);
                            setChanged();
                        }
                    }
                }
            }
        }
    }

    private void pushGeneratorEnergyToGrid(@Nullable IGrid grid, int effTicks) {
        if (grid == null || storedEnergy <= 0L || hasCreativeEnergyCell(grid)) {
            return;
        }
        long maxOut = MachineUpgradeStats.saturatedMultiply(
                Math.max(upgradeStats.maxEnergyIo(), Math.max(100L, genCurrentTotalAePerTick)),
                Math.max(1L, effTicks));
        double toInject = Math.min(storedEnergy, maxOut);
        double leftover = grid.getEnergyService().injectPower(toInject, Actionable.MODULATE);
        long injected = Math.round(toInject - leftover);
        if (injected > 0L) {
            storedEnergy = Math.max(0L, storedEnergy - injected);
        }
    }

    /**
     * Checks whether the connected ME network already contains a Creative Energy Cell
     * (AE2 vanilla {@code CreativeEnergyCellBlockEntity} or any modded creative energy cell).
     * When present, the Sakura Generator stops injecting power into the network so its internal
     * buffer fills and auto-stops fuel consumption cleanly.
     */
    private static boolean hasCreativeEnergyCell(IGrid grid) {
        if (!grid.getMachines(appeng.blockentity.networking.CreativeEnergyCellBlockEntity.class).isEmpty()) {
            return true;
        }
        for (appeng.api.networking.IGridNode node : grid.getNodes()) {
            Object owner = node.getOwner();
            if (owner instanceof appeng.api.networking.energy.IAEPowerStorage) {
                String simpleName = owner.getClass().getSimpleName().toLowerCase(java.util.Locale.ROOT);
                if (simpleName.contains("creative")) {
                    return true;
                }
            }
        }
        return false;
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

    public int getGeneratorCoolantMultiplierTenths() {
        return genCoolantMultiplierTenths;
    }

    // ==================== Omni Galvanizer (24-Slot Parallel AE + FE Charger)
    // ====================

    private boolean tickOmniGalvanizer(int ticks) {
        boolean worked = false;
        boolean changed = false;
        int effTicks = Math.max(1, ticks);
        double maxPerSlotAe = upgradeStats.forceOneTick()
                ? 1_000_000_000.0
                : 500.0 * upgradeStats.speedMultiplier() * effTicks;

        IGrid grid = mainNode.getGrid();
        MEStorage aeStorage = (upgradeStats.hasAeOutput() && aeExportFirst && grid != null
                && grid.getEnergyService().isNetworkPowered())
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

            // AE Output Card: export ONLY fully charged items back to CPUs first, then ME network
            if (aeStorage != null && isChargeableAndFull(stack)) {
                AEItemKey key = AEItemKey.of(stack);
                if (key != null) {
                    long inserted = insertIntoCpusThenMe(grid, aeStorage, key, stack.getCount());
                    if (inserted > 0) {
                        inputItems.extractItem(i, (int) Math.min(stack.getCount(), inserted), false);
                        changed = true;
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
        List<RecipeHolder<SakuraMachineRecipe>> sortedRecipes = GlobalRecipeSortCache.getSortedSakuraRecipes(level,
                machineType);
        if (machineType == SakuraMachineType.SAKURA_GERMINATOR && catalystItems.getSlots() > 1) {
            return findGerminatorCustomTasks(maxParallel, sortedRecipes);
        }
        if (machineType == SakuraMachineType.SAKURA_DISINTEGRATOR && inputItems.getSlots() > 1) {
            Optional<ResolvedTask> simTask = findDisintegratorCustomTasks(maxParallel, sortedRecipes);
            if (simTask.isPresent()) {
                return simTask;
            }
        }
        SakuraMachineRecipeInput input = buildRecipeInput();
        for (RecipeHolder<SakuraMachineRecipe> holder : sortedRecipes) {
            SakuraMachineRecipe recipe = holder.value();
            if (recipe.matches(input, level)) {
                int batch = computeCustomRecipeBatch(recipe, input, maxParallel);
                if (batch > 0) {
                    final int finalBatch = batch;
                    return Optional.of(new ResolvedTask(
                            recipe.energy(),
                            recipe.time(),
                            finalBatch,
                            () -> applyCustomRecipe(recipe, finalBatch)));
                }
            }
        }
        return Optional.empty();
    }

    private Optional<ResolvedTask> findGerminatorCustomTasks(
            int maxParallel,
            List<RecipeHolder<SakuraMachineRecipe>> allRecipes) {
        if (level == null || catalystItems.getSlots() <= 0) {
            return Optional.empty();
        }
        record GerminatorCustomPlan(SakuraMachineRecipe recipe, int batch) {
        }
        List<GerminatorCustomPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedItems = new ArrayList<>();
        FluidStack accumulatedFluid = FluidStack.EMPTY;
        int remainingFluidMb = inputFluidTank.getFluidAmount();
        double totalBaseEnergy = 0.0;
        int maxTime = 0;

        ItemStack functionItem = functionSlot.getStackInSlot(0).copy();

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
                        FluidStack slotFluid = recipe.fluidOutput().get()
                                .copyWithAmount(recipe.fluidOutput().get().getAmount() * b);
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
                        plan.recipe().fluidInput().ifPresent(req -> inputFluidTank.drain(req.amount() * plan.batch(),
                                IFluidHandler.FluidAction.EXECUTE));
                        allItems.addAll(scaleItemOutputs(plan.recipe().copyItemOutputs(), plan.batch()));
                        if (plan.recipe().fluidOutput().isPresent()) {
                            FluidStack fOut = plan.recipe().fluidOutput().get();
                            FluidStack scaled = fOut.copyWithAmount(fOut.getAmount() * plan.batch());
                            if (totalFluidOut.isEmpty()) {
                                totalFluidOut = scaled;
                            } else if (FluidStack.isSameFluidSameComponents(totalFluidOut, scaled)) {
                                totalFluidOut = totalFluidOut
                                        .copyWithAmount(totalFluidOut.getAmount() + scaled.getAmount());
                            }
                        }
                    }
                    deliverOutputs(allItems, totalFluidOut.isEmpty() ? Optional.empty() : Optional.of(totalFluidOut));
                    syncToClients();
                }));
    }

    /**
     * Germinator dynamic plant cultivation logic: evaluates each of the 4 vertical catalyst
     * slots independently via {@link PlantCultivationRegistry} (auto-adapting vanilla & modded
     * trees/saplings, crops/seeds, and flowers, with Cherry Sapling retaining its Sakura Dye bonus).
     */
    private Optional<ResolvedTask> findGerminatorPlantingTask(
            int maxParallel,
            MachineDynamicMatch.OutputSink sink) {
        if (catalystItems.getSlots() <= 0) {
            return Optional.empty();
        }
        record PlantingSlotPlan(PlantCultivationRegistry.PlantPlan plan, int batch) {
        }
        List<PlantingSlotPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedOutputs = new ArrayList<>();
        double totalBaseEnergy = 0.0;
        int maxDuration = 80;
        int remainingWater = (!inputFluidTank.isEmpty() && inputFluidTank.getFluid().getFluid() == net.minecraft.world.level.material.Fluids.WATER)
                ? inputFluidTank.getFluidAmount()
                : 0;
        int totalWaterDrain = 0;

        for (int s = 0; s < catalystItems.getSlots(); s++) {
            ItemStack catalyst = catalystItems.getStackInSlot(s);
            if (catalyst.isEmpty()) {
                continue;
            }
            PlantCultivationRegistry.PlantPlan plan = PlantCultivationRegistry.resolve(catalyst);
            if (plan == null) {
                continue;
            }
            int maxBatch = Math.min(maxParallel, Math.max(1, catalyst.getCount()));
            if (plan.waterMb() > 0) {
                if (remainingWater < plan.waterMb()) {
                    continue;
                }
                maxBatch = Math.min(maxBatch, remainingWater / plan.waterMb());
            }
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> slotOuts = scaleItemOutputs(plan.copyOutputs(), b);
                List<ItemStack> cand = new ArrayList<>(accumulatedOutputs.size() + slotOuts.size());
                cand.addAll(accumulatedOutputs);
                cand.addAll(slotOuts);
                if (sink.canFit(cand, Optional.empty())) {
                    plans.add(new PlantingSlotPlan(plan, b));
                    accumulatedOutputs.addAll(slotOuts);
                    totalBaseEnergy += plan.energy() * b;
                    maxDuration = Math.max(maxDuration, plan.duration());
                    int drain = plan.waterMb() * b;
                    remainingWater -= drain;
                    totalWaterDrain += drain;
                    break;
                }
            }
        }
        if (plans.isEmpty()) {
            return Optional.empty();
        }
        final List<PlantingSlotPlan> finalPlans = List.copyOf(plans);
        final int finalWaterDrain = totalWaterDrain;
        return Optional.of(new ResolvedTask(
                totalBaseEnergy,
                maxDuration,
                1,
                () -> {
                    if (finalWaterDrain > 0) {
                        inputFluidTank.drain(finalWaterDrain, IFluidHandler.FluidAction.EXECUTE);
                    }
                    List<ItemStack> allDeliver = new ArrayList<>();
                    for (PlantingSlotPlan p : finalPlans) {
                        allDeliver.addAll(scaleItemOutputs(p.plan().copyOutputs(), p.batch()));
                    }
                    sink.deliver(allDeliver, Optional.empty());
                }));
    }

    /**
     * Germinator crystal growth logic: evaluates each of the 4 vertical catalyst
     * slots independently
     * via {@link CrystalGrowthRegistry}, enforcing:
     * - Normal Crystal Blocks: 1x crystal or 1x dust ONLY.
     * - Budding Blocks: 4x crystal/dust + unlocks Cluster and Small/Medium/Large
     * Bud modules.
     */
    private Optional<ResolvedTask> findGerminatorBuddingTask(
            @Nullable ResourceLocation fnGroup,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink) {
        if (catalystItems.getSlots() <= 0 || fnGroup == null) {
            return Optional.empty();
        }
        record BuddingSlotPlan(ItemStack singleOut, int batch) {
        }
        List<BuddingSlotPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedOutputs = new ArrayList<>();
        double totalBaseEnergy = 0.0;
        int waterPerCraft = CrystalGrowthRegistry.CRYSTAL_GROWTH_WATER_MB;
        int remainingWater = (!inputFluidTank.isEmpty() && inputFluidTank.getFluid().getFluid() == net.minecraft.world.level.material.Fluids.WATER)
                ? inputFluidTank.getFluidAmount()
                : 0;
        int totalWaterDrain = 0;

        for (int s = 0; s < catalystItems.getSlots(); s++) {
            ItemStack catalyst = catalystItems.getStackInSlot(s);
            if (catalyst.isEmpty()) {
                continue;
            }
            ItemStack singleOut = CrystalGrowthRegistry.resolveOutput(catalyst.getItem(), fnGroup);
            if (singleOut.isEmpty()) {
                continue;
            }
            if (waterPerCraft > 0 && remainingWater < waterPerCraft) {
                continue;
            }
            int maxBatch = maxParallel;
            if (waterPerCraft > 0) {
                maxBatch = Math.min(maxBatch, remainingWater / waterPerCraft);
            }
            for (int b = maxBatch; b >= 1; b--) {
                List<ItemStack> slotOuts = scaleItemOutputs(List.of(singleOut), b);
                List<ItemStack> cand = new ArrayList<>(accumulatedOutputs.size() + slotOuts.size());
                cand.addAll(accumulatedOutputs);
                cand.addAll(slotOuts);
                if (sink.canFit(cand, Optional.empty())) {
                    plans.add(new BuddingSlotPlan(singleOut.copy(), b));
                    accumulatedOutputs.addAll(slotOuts);
                    totalBaseEnergy += 1500.0 * b;
                    int drain = waterPerCraft * b;
                    remainingWater -= drain;
                    totalWaterDrain += drain;
                    break;
                }
            }
        }
        if (plans.isEmpty()) {
            return Optional.empty();
        }
        final List<BuddingSlotPlan> finalPlans = List.copyOf(plans);
        final int finalWaterDrain = totalWaterDrain;
        return Optional.of(new ResolvedTask(
                totalBaseEnergy,
                100,
                1,
                () -> {
                    if (finalWaterDrain > 0) {
                        inputFluidTank.drain(finalWaterDrain, IFluidHandler.FluidAction.EXECUTE);
                    }
                    List<ItemStack> allDeliver = new ArrayList<>();
                    for (BuddingSlotPlan plan : finalPlans) {
                        allDeliver.addAll(scaleItemOutputs(List.of(plan.singleOut().copy()), plan.batch()));
                    }
                    sink.deliver(allDeliver, Optional.empty());
                }));
    }

    private int computeCustomRecipeBatch(SakuraMachineRecipe recipe, SakuraMachineRecipeInput input, int maxParallel) {
        int maxByItems = recipe.computeMaxItemBatch(input.itemInputs(), maxParallel);
        if (maxByItems <= 0) {
            return 0;
        }
        int maxByFluid = maxByItems;
        List<net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient> allFluids = recipe.allFluidInputs();
        if (!allFluids.isEmpty()) {
            if (machineType.hasGenericKeySlots() && inputGenericKeys != null) {
                int[] fluidConsumed = recipe.matchMultiFluidInputs(input.multiFluidInputs());
                if (fluidConsumed == null) {
                    return 0;
                }
                for (int i = 0; i < fluidConsumed.length; i++) {
                    if (fluidConsumed[i] > 0) {
                        int avail = input.multiFluidInputs().get(i).getAmount();
                        maxByFluid = Math.min(maxByFluid, avail / fluidConsumed[i]);
                    }
                }
            } else if (allFluids.size() == 1) {
                int reqAmt = allFluids.getFirst().amount();
                if (reqAmt > 0) {
                    maxByFluid = Math.min(maxByFluid, inputFluidTank.getFluidAmount() / reqAmt);
                }
            } else {
                return 0;
            }
        }
        if (maxByFluid <= 0) {
            return 0;
        }
        int maxByKeys = maxByFluid;
        if (recipe.genericKeyInputs() != null && !recipe.genericKeyInputs().isEmpty()) {
            if (!machineType.hasGenericKeySlots() || inputGenericKeys == null) {
                return 0;
            }
            for (GenericStack reqKey : recipe.genericKeyInputs()) {
                if (reqKey == null || reqKey.what() == null || reqKey.amount() <= 0L) {
                    continue;
                }
                long avail = inputGenericKeys.getAmountOf(reqKey.what());
                if (avail < reqKey.amount()) {
                    return 0;
                }
                maxByKeys = (int) Math.min(maxByKeys, Math.min(Integer.MAX_VALUE, avail / reqKey.amount()));
            }
        }
        List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> reqChems = recipe.allChemicalInputs();
        if (!reqChems.isEmpty()) {
            boolean dualChem = machineType.hasDualChemicalTanks();
            for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec reqChem : reqChems) {
                long avail = 0L;
                if (machineType.hasChemicalSlots() && chemicalHandler != null) {
                    avail = PhasorChemicalBridge.getInputChemicalAmountById(chemicalHandler, reqChem.chemicalId(), dualChem);
                } else if (machineType.hasGenericKeySlots() && inputGenericKeys != null) {
                    AEKey chemKey = PhasorChemicalBridge.createAeKeyById(reqChem.chemicalId());
                    if (chemKey != null) {
                        avail = inputGenericKeys.getAmountOf(chemKey);
                    }
                }
                if (avail < reqChem.amount()) {
                    return 0;
                }
                maxByKeys = (int) Math.min(maxByKeys, Math.min(Integer.MAX_VALUE, avail / reqChem.amount()));
            }
        }
        if (maxByKeys <= 0) {
            return 0;
        }
        // Find largest batch <= maxByKeys that fits in outputs (or AE network if AE
        // Output Card installed), including returned bucket remainders (e.g. powder_snow_bucket -> bucket).
        List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> outChems = recipe.allChemicalOutputs();
        return MachineDynamicMatch.findMaxFittingBatch(maxByKeys, batchCandidate -> {
            List<ItemStack> scaledItems = new ArrayList<>(scaleItemOutputs(recipe.copyItemOutputs(), batchCandidate));
            int[] batchConsume = recipe.matchItemInputsForBatch(input.itemInputs(), batchCandidate);
            if (batchConsume == null) {
                return false;
            }
            for (int i = 0; i < batchConsume.length; i++) {
                if (batchConsume[i] > 0) {
                    ItemStack rem = getInputBucketRemainder(inputItems.getStackInSlot(i));
                    if (!rem.isEmpty()) {
                        scaledItems.add(rem.copyWithCount(rem.getCount() * batchConsume[i]));
                    }
                }
            }
            Optional<FluidStack> scaledFluid = recipe.fluidOutput()
                    .map(f -> f.copyWithAmount(f.getAmount() * batchCandidate));
            return canFitOutputs(scaledItems, scaledFluid)
                    && canFitCustomGenericAndChemicalOutputs(recipe.genericKeyOutputs(), outChems, batchCandidate);
        });
    }

    private boolean canFitCustomGenericAndChemicalOutputs(
            List<GenericStack> genericOuts,
            List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> chemOuts,
            int batch
    ) {
        boolean hasGeneric = genericOuts != null && !genericOuts.isEmpty();
        boolean hasChem = chemOuts != null && !chemOuts.isEmpty();
        if (!hasGeneric && !hasChem) {
            return true;
        }
        IGrid grid = upgradeStats.hasAeOutput() ? mainNode.getGrid() : null;
        MEStorage aeStorage = (grid != null && grid.getEnergyService().isNetworkPowered())
                ? grid.getStorageService().getInventory()
                : null;

        List<GenericStack> toStoreInGenericSlots = new ArrayList<>();
        if (hasGeneric) {
            for (GenericStack gs : genericOuts) {
                if (gs == null || gs.what() == null || gs.amount() <= 0L) {
                    continue;
                }
                long totalAmt = gs.amount() * (long) batch;
                long rem = totalAmt;
                if (aeStorage != null) {
                    long sim = aeStorage.insert(gs.what(), rem, Actionable.SIMULATE, actionSource);
                    rem -= Math.min(rem, sim);
                }
                if (rem > 0L) {
                    toStoreInGenericSlots.add(new GenericStack(gs.what(), rem));
                }
            }
        }
        if (hasChem) {
            if (machineType.hasGenericKeySlots()) {
                for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : chemOuts) {
                    AEKey chemKey = PhasorChemicalBridge.createAeKeyById(cs.chemicalId());
                    if (chemKey == null) {
                        return false;
                    }
                    long rem = cs.amount() * (long) batch;
                    if (aeStorage != null) {
                        long sim = aeStorage.insert(chemKey, rem, Actionable.SIMULATE, actionSource);
                        rem -= Math.min(rem, sim);
                    }
                    if (rem > 0L) {
                        toStoreInGenericSlots.add(new GenericStack(chemKey, rem));
                    }
                }
            } else if (machineType.hasChemicalSlots() && chemicalHandler != null) {
                boolean dualChem = machineType.hasDualChemicalTanks();
                if (!dualChem && chemOuts.size() > 1) {
                    return false;
                }
                for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : chemOuts) {
                    long rem = cs.amount() * (long) batch;
                    if (aeStorage != null) {
                        AEKey chemKey = PhasorChemicalBridge.createAeKeyById(cs.chemicalId());
                        if (chemKey != null) {
                            long sim = aeStorage.insert(chemKey, rem, Actionable.SIMULATE, actionSource);
                            rem -= Math.min(rem, sim);
                        }
                    }
                    if (rem > 0L && !PhasorChemicalBridge.canFitOutputChemicalById(chemicalHandler, cs.chemicalId(), rem, dualChem)) {
                        return false;
                    }
                }
            } else {
                return false;
            }
        }
        if (!toStoreInGenericSlots.isEmpty()) {
            return machineType.hasGenericKeySlots()
                    && outputGenericKeys != null
                    && outputGenericKeys.canFitAll(toStoreInGenericSlots);
        }
        return true;
    }

    private void deliverCustomGenericAndChemicalOutputs(
            List<GenericStack> genericOuts,
            List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> chemOuts,
            int batch
    ) {
        boolean hasGeneric = genericOuts != null && !genericOuts.isEmpty();
        boolean hasChem = chemOuts != null && !chemOuts.isEmpty();
        if (!hasGeneric && !hasChem) {
            return;
        }
        IGrid grid = upgradeStats.hasAeOutput() ? mainNode.getGrid() : null;
        MEStorage aeStorage = (grid != null && grid.getEnergyService().isNetworkPowered())
                ? grid.getStorageService().getInventory()
                : null;

        List<GenericStack> genericDeliveries = new ArrayList<>();
        if (hasGeneric) {
            for (GenericStack gs : genericOuts) {
                if (gs != null && gs.what() != null && gs.amount() > 0L) {
                    genericDeliveries.add(new GenericStack(gs.what(), gs.amount() * (long) batch));
                }
            }
        }
        if (hasChem && machineType.hasGenericKeySlots()) {
            for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : chemOuts) {
                AEKey chemKey = PhasorChemicalBridge.createAeKeyById(cs.chemicalId());
                if (chemKey != null) {
                    genericDeliveries.add(new GenericStack(chemKey, cs.amount() * (long) batch));
                }
            }
        }
        for (GenericStack gs : genericDeliveries) {
            long rem = gs.amount();
            if (aeExportFirst) {
                if (aeStorage != null) {
                    long inserted = insertIntoCpusThenMe(grid, aeStorage, gs.what(), rem);
                    rem -= Math.min(rem, inserted);
                }
                if (rem > 0L && outputGenericKeys != null) {
                    outputGenericKeys.insert(gs.what(), rem, Actionable.MODULATE, actionSource);
                }
            } else {
                if (outputGenericKeys != null) {
                    long inserted = outputGenericKeys.insert(gs.what(), rem, Actionable.MODULATE, actionSource);
                    rem -= Math.min(rem, inserted);
                }
                if (rem > 0L && aeStorage != null) {
                    insertIntoCpusThenMe(grid, aeStorage, gs.what(), rem);
                }
            }
        }
        if (hasChem && !machineType.hasGenericKeySlots() && machineType.hasChemicalSlots() && chemicalHandler != null) {
            boolean dualChem = machineType.hasDualChemicalTanks();
            for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : chemOuts) {
                long rem = cs.amount() * (long) batch;
                AEKey chemKey = aeStorage != null ? PhasorChemicalBridge.createAeKeyById(cs.chemicalId()) : null;
                if (aeExportFirst) {
                    if (chemKey != null) {
                        long inserted = insertIntoCpusThenMe(grid, aeStorage, chemKey, rem);
                        rem -= Math.min(rem, inserted);
                    }
                    if (rem > 0L) {
                        PhasorChemicalBridge.fillOutputChemicalById(chemicalHandler, cs.chemicalId(), rem, dualChem);
                    }
                } else {
                    long filled = PhasorChemicalBridge.fillOutputChemicalById(chemicalHandler, cs.chemicalId(), rem, dualChem);
                    rem -= Math.min(rem, filled);
                    if (rem > 0L && chemKey != null) {
                        insertIntoCpusThenMe(grid, aeStorage, chemKey, rem);
                    }
                }
            }
        }
    }

    private static ItemStack getInputBucketRemainder(ItemStack input) {
        if (input.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (input.is(net.minecraft.world.item.Items.POWDER_SNOW_BUCKET)) {
            return new ItemStack(net.minecraft.world.item.Items.BUCKET);
        }
        if (input.hasCraftingRemainingItem()) {
            return input.getCraftingRemainingItem();
        }
        return ItemStack.EMPTY;
    }

    private static final class SingleSlotProxyHandler extends ItemStackHandler {
        private final ItemStackHandler delegate;
        private final int targetSlot;

        SingleSlotProxyHandler(ItemStackHandler delegate, int targetSlot) {
            super(1);
            this.delegate = delegate;
            this.targetSlot = targetSlot;
        }

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? delegate.getStackInSlot(targetSlot) : ItemStack.EMPTY;
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            if (slot == 0) {
                delegate.setStackInSlot(targetSlot, stack);
            }
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? delegate.insertItem(targetSlot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 0 ? delegate.extractItem(targetSlot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return delegate.getSlotLimit(targetSlot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && delegate.isItemValid(targetSlot, stack);
        }
    }

    private Optional<MachineDynamicMatch> matchDisintegratorSingleSlot(
            @Nullable ResourceLocation fnGroup,
            ItemStackHandler slotItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink) {
        if (level == null || fnGroup == null) {
            return Optional.empty();
        }
        if (ModuleRecipeGroups.DECOMPOSITION.equals(fnGroup)) {
            return matchForgerDecomposition(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AE_CRUSHING.equals(fnGroup)) {
            return Ae2RecipeCompat.matchInscriberCrushing(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEK_CRUSHING.equals(fnGroup)) {
            return MekanismRecipeBridge.matchCrushing(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ENDERIO_CRUSHING.equals(fnGroup)) {
            return SoftModRecipeBridge.matchEnderIoSagMill(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.AA_CRUSHING.equals(fnGroup)) {
            return SoftModRecipeBridge.matchActuallyAdditionsCrusher(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.METEORITE_DISSOCIATOR.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(
                    level, "neoecoprototype", List.of("neoecoprototype:dissociation"),
                    slotItems, inputFluidTank, maxParallel, sink);
        }
        if (ModuleRecipeGroups.CRYSTAL_PULVERIZER.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(
                    level, "ae2cs",
                    List.of("ae2cs:crystal_pulverizer_recipe", "ae2cs:crystal_pulverizer"),
                    slotItems, inputFluidTank, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PULSE_CENTRIFUGE.equals(fnGroup)) {
            return SoftModRecipeBridge.matchAe2AddonModule(
                    level, "ae2cs", List.of("ae2cs:pulse_centrifuge_recipe", "ae2cs:pulse_centrifuge"),
                    slotItems, null, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEK_SAWING.equals(fnGroup)) {
            return MekanismRecipeBridge.matchSawing(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MEKMM_RECYCLING.equals(fnGroup)) {
            return MekanismRecipeBridge.matchMekmmRecycling(level, slotItems, maxParallel, sink);
        }
        if (net.neoforged.fml.ModList.get().isLoaded("create")) {
            if (ModuleRecipeGroups.CREATE_MILLING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat
                        .matchSingleItemProcessing(
                                level, "create:milling", slotItems, maxParallel, 600.0, 30, sink);
            }
            if (ModuleRecipeGroups.CREATE_CRUSHING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat
                        .matchSingleItemProcessing(
                                level, "create:crushing", slotItems, maxParallel, 1000.0, 40, sink);
            }
            if (ModuleRecipeGroups.CREATE_SPLASHING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat
                        .matchSingleItemProcessing(
                                level, "create:splashing", slotItems, maxParallel, 600.0, 20, sink);
            }
            if (ModuleRecipeGroups.CREATE_HAUNTING.equals(fnGroup)) {
                return com.sakurarina.sakuramemorial.compat.external.CreateRecipeCompat
                        .matchSingleItemProcessing(
                                level, "create:haunting", slotItems, maxParallel, 600.0, 20, sink);
            }
        }
        if (ModuleRecipeGroups.FD_CUTTING.equals(fnGroup)
                && net.neoforged.fml.ModList.get().isLoaded("farmersdelight")) {
            return com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                    .matchFarmersDelightCutting(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_CRUSHER.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                    .matchCrusher(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IE_SAWMILL.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ImmersiveEngineeringRecipeCompat
                    .matchSawmill(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.IF_CRUSHER.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.IndustrialForegoingRecipeCompat
                    .matchCrusher(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.MA_REPROCESSOR.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.MysticalAgricultureRecipeCompat
                    .matchReprocessor(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_PULVERIZER.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                    .matchItemRecipe(level, "oritech:pulverizer", 1000.0, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_GRINDER.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                    .matchItemRecipe(level, "oritech:grinder", 1200.0, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.ORITECH_CENTRIFUGE.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.OritechRecipeCompat
                    .matchItemRecipe(level, "oritech:centrifuge", 1200.0, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.NC_MANUFACTORY.equals(fnGroup)
                || ModuleRecipeGroups.NC_ISOTOPE_SEPARATOR.equals(fnGroup)
                || ModuleRecipeGroups.NC_DECAY_HASTENER.equals(fnGroup)
                || ModuleRecipeGroups.NC_ROCK_CRUSHER.equals(fnGroup)
                || ModuleRecipeGroups.NC_FUEL_REPROCESSOR.equals(fnGroup)
                || ModuleRecipeGroups.NC_EXTRACTOR.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.NuclearCraftRecipeCompat
                    .matchProcessor(level, fnGroup.toString(), slotItems, null, null, maxParallel, sink);
        }
        if (ModuleRecipeGroups.OCCULTISM_CRUSHING.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.OccultismRecipeCompat
                    .matchSingleInput(level, "occultism:crushing", 1000.0, 40, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.OCCULTISM_CRYSTALLIZE.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.OccultismRecipeCompat
                    .matchSingleInput(level, "occultism:crystallize", 1000.0, 40, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.OCCULTISM_MINER.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.OccultismRecipeCompat
                    .matchSingleInput(level, "occultism:miner", 2000.0, 60, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.APOTHEOSIS_SALVAGING.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ApotheosisRecipeCompat
                    .matchSalvaging(level, slotItems, maxParallel, sink);
        }
        if (ModuleRecipeGroups.PB_GENE_EXTRACTION.equals(fnGroup)) {
            return com.sakurarina.sakuramemorial.compat.external.ProductiveBeesRecipeCompat
                    .matchGeneExtraction(level, slotItems, maxParallel, sink);
        }
        return Optional.empty();
    }

    private Optional<ResolvedTask> matchDisintegratorSimultaneous(
            @Nullable ResourceLocation fnGroup,
            int maxParallel,
            @Nullable ItemStack whitelistTarget,
            MachineDynamicMatch.OutputSink realSink) {
        if (level == null || fnGroup == null) {
            return Optional.empty();
        }
        List<MachineDynamicMatch> matchedTasks = new ArrayList<>();
        List<ItemStack> accumulatedItems = new ArrayList<>();
        FluidStack[] accumulatedFluid = new FluidStack[]{FluidStack.EMPTY};
        double totalBaseEnergy = 0.0;
        int maxDuration = 0;

        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty() || ModItems.isPlaceholder(stack)) {
                continue;
            }
            SingleSlotProxyHandler slotProxy = new SingleSlotProxyHandler(inputItems, slot);
            List<ItemStack> lastAcceptedItems = new ArrayList<>();
            FluidStack[] lastAcceptedFluid = new FluidStack[]{FluidStack.EMPTY};

            MachineDynamicMatch.OutputSink trackingSink = new MachineDynamicMatch.OutputSink() {
                @Override
                public boolean canFit(List<ItemStack> items, Optional<FluidStack> fluid) {
                    if (whitelistTarget != null && !whitelistTarget.isEmpty()
                            && !matchesAnyWhitelistOutput(items, fluid, whitelistTarget)) {
                        return false;
                    }
                    FluidStack mergedFluid = accumulatedFluid[0];
                    if (fluid.isPresent() && !fluid.get().isEmpty()) {
                        FluidStack incoming = fluid.get();
                        if (mergedFluid.isEmpty()) {
                            mergedFluid = incoming.copy();
                        } else if (FluidStack.isSameFluidSameComponents(mergedFluid, incoming)) {
                            mergedFluid = mergedFluid.copyWithAmount(mergedFluid.getAmount() + incoming.getAmount());
                        } else {
                            return false;
                        }
                    }
                    List<ItemStack> candidateAll = new ArrayList<>(accumulatedItems.size() + items.size());
                    candidateAll.addAll(accumulatedItems);
                    candidateAll.addAll(items);
                    Optional<FluidStack> optFluid = mergedFluid.isEmpty() ? Optional.empty() : Optional.of(mergedFluid);
                    if (!canFitOutputs(candidateAll, optFluid)) {
                        return false;
                    }
                    lastAcceptedItems.clear();
                    for (ItemStack it : items) {
                        if (!it.isEmpty()) {
                            lastAcceptedItems.add(it.copy());
                        }
                    }
                    lastAcceptedFluid[0] = mergedFluid;
                    return true;
                }

                @Override
                public void deliver(List<ItemStack> items, Optional<FluidStack> fluid) {
                    realSink.deliver(items, fluid);
                }
            };

            Optional<MachineDynamicMatch> slotMatch = matchDisintegratorSingleSlot(
                    fnGroup, slotProxy, maxParallel, trackingSink);
            if (slotMatch.isPresent()) {
                MachineDynamicMatch m = slotMatch.get();
                matchedTasks.add(m);
                accumulatedItems.addAll(lastAcceptedItems);
                accumulatedFluid[0] = lastAcceptedFluid[0];
                totalBaseEnergy += m.baseEnergy() * Math.max(1, m.batchCount());
                if (m.baseDuration() > maxDuration) {
                    maxDuration = m.baseDuration();
                }
            }
        }
        if (matchedTasks.isEmpty()) {
            return Optional.empty();
        }
        final List<MachineDynamicMatch> finalMatches = List.copyOf(matchedTasks);
        return Optional.of(new ResolvedTask(
                totalBaseEnergy,
                Math.max(1, maxDuration),
                1,
                () -> {
                    for (MachineDynamicMatch m : finalMatches) {
                        m.completeAction().run();
                    }
                }));
    }

    private Optional<ResolvedTask> findDisintegratorCustomTasks(
            int maxParallel,
            List<RecipeHolder<SakuraMachineRecipe>> allRecipes) {
        if (level == null || allRecipes.isEmpty()) {
            return Optional.empty();
        }
        record CustomSlotPlan(int slot, int consumePerBatch, int batch, SakuraMachineRecipe recipe) {
        }
        ItemStack fnItem = functionSlot.getStackInSlot(0).copy();
        FluidStack fluidIn = inputFluidTank.getFluid().copy();
        List<CustomSlotPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedOutputs = new ArrayList<>();
        FluidStack accumulatedFluidOut = FluidStack.EMPTY;
        double totalBaseEnergy = 0.0;
        int maxDuration = 0;

        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty() || ModItems.isPlaceholder(stack)) {
                continue;
            }
            SakuraMachineRecipeInput slotInput = new SakuraMachineRecipeInput(
                    machineType, fnItem, ItemStack.EMPTY, List.of(stack.copy()), fluidIn);
            for (RecipeHolder<SakuraMachineRecipe> holder : allRecipes) {
                SakuraMachineRecipe recipe = holder.value();
                if (recipe.itemInputs().size() != 1 || recipe.fluidInput().isPresent()) {
                    continue;
                }
                if (!recipe.matches(slotInput, level)) {
                    continue;
                }
                int consumePerBatch = Math.max(1, recipe.itemInputs().getFirst().count());
                int maxBatch = Math.min(maxParallel, stack.getCount() / consumePerBatch);
                int fitBatch = 0;
                FluidStack bestFluidOut = accumulatedFluidOut;
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> slotOuts = scaleItemOutputs(recipe.copyItemOutputs(), b);
                    FluidStack mergedFluid = accumulatedFluidOut;
                    boolean fluidConflict = false;
                    if (recipe.fluidOutput().isPresent() && !recipe.fluidOutput().get().isEmpty()) {
                        FluidStack inc = recipe.fluidOutput().get().copyWithAmount(
                                recipe.fluidOutput().get().getAmount() * b);
                        if (mergedFluid.isEmpty()) {
                            mergedFluid = inc;
                        } else if (FluidStack.isSameFluidSameComponents(mergedFluid, inc)) {
                            mergedFluid = mergedFluid.copyWithAmount(mergedFluid.getAmount() + inc.getAmount());
                        } else {
                            fluidConflict = true;
                        }
                    }
                    if (fluidConflict) {
                        continue;
                    }
                    List<ItemStack> candidateAll = new ArrayList<>(accumulatedOutputs.size() + slotOuts.size());
                    candidateAll.addAll(accumulatedOutputs);
                    candidateAll.addAll(slotOuts);
                    Optional<FluidStack> optFluid = mergedFluid.isEmpty() ? Optional.empty() : Optional.of(mergedFluid);
                    if (canFitOutputs(candidateAll, optFluid)) {
                        fitBatch = b;
                        accumulatedOutputs.addAll(slotOuts);
                        bestFluidOut = mergedFluid;
                        break;
                    }
                }
                if (fitBatch > 0) {
                    accumulatedFluidOut = bestFluidOut;
                    plans.add(new CustomSlotPlan(slot, consumePerBatch, fitBatch, recipe));
                    totalBaseEnergy += recipe.energy() * fitBatch;
                    if (recipe.time() > maxDuration) {
                        maxDuration = recipe.time();
                    }
                }
                break;
            }
        }
        if (plans.isEmpty()) {
            return Optional.empty();
        }
        final List<CustomSlotPlan> finalPlans = List.copyOf(plans);
        return Optional.of(new ResolvedTask(
                totalBaseEnergy,
                Math.max(1, maxDuration),
                1,
                () -> {
                    List<ItemStack> allDeliver = new ArrayList<>();
                    FluidStack totalFluid = FluidStack.EMPTY;
                    for (CustomSlotPlan plan : finalPlans) {
                        inputItems.extractItem(plan.slot(), plan.consumePerBatch() * plan.batch(), false);
                        allDeliver.addAll(scaleItemOutputs(plan.recipe().copyItemOutputs(), plan.batch()));
                        if (plan.recipe().fluidOutput().isPresent() && !plan.recipe().fluidOutput().get().isEmpty()) {
                            FluidStack inc = plan.recipe().fluidOutput().get().copyWithAmount(
                                    plan.recipe().fluidOutput().get().getAmount() * plan.batch());
                            if (totalFluid.isEmpty()) {
                                totalFluid = inc;
                            } else if (FluidStack.isSameFluidSameComponents(totalFluid, inc)) {
                                totalFluid = totalFluid.copyWithAmount(totalFluid.getAmount() + inc.getAmount());
                            }
                        }
                    }
                    deliverOutputs(allDeliver, totalFluid.isEmpty() ? Optional.empty() : Optional.of(totalFluid));
                }));
    }

    private Optional<ResolvedTask> findVanillaCookingTask(
            @Nullable ResourceLocation fnGroup,
            int maxParallel,
            @Nullable ItemStack whitelistTarget) {
        if (level == null || fnGroup == null) {
            return Optional.empty();
        }
        RecipeType<? extends AbstractCookingRecipe> cookingType;
        if (ModuleRecipeGroups.BLAST_FURNACE.equals(fnGroup)) {
            cookingType = RecipeType.BLASTING;
        } else if (ModuleRecipeGroups.SMOKER.equals(fnGroup)) {
            cookingType = RecipeType.SMOKING;
        } else if (ModuleRecipeGroups.CAMPFIRE.equals(fnGroup)) {
            cookingType = RecipeType.CAMPFIRE_COOKING;
        } else if (ModuleRecipeGroups.FURNACE.equals(fnGroup)) {
            cookingType = RecipeType.SMELTING;
        } else {
            return Optional.empty();
        }

        record VanillaSlotPlan(int slot, int batch, ItemStack singleOut) {
        }
        List<VanillaSlotPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedOutputs = new ArrayList<>();
        double totalBaseEnergy = 0.0;
        int maxCookTime = 0;

        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty() || ModItems.isPlaceholder(stack)) {
                continue;
            }
            SingleRecipeInput singleInput = new SingleRecipeInput(stack);
            Optional<? extends RecipeHolder<? extends AbstractCookingRecipe>> match = level.getRecipeManager()
                    .getRecipeFor(cookingType, singleInput, level);
            if (match.isPresent()) {
                AbstractCookingRecipe recipe = match.get().value();
                ItemStack result = recipe.assemble(singleInput, level.registryAccess());
                if (result.isEmpty()) {
                    continue;
                }
                if (whitelistTarget != null && !whitelistTarget.isEmpty()
                        && !GlobalRecipeSortCache.matchesWhitelistTarget(result, whitelistTarget)) {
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
                }));
    }

    private Optional<ResolvedTask> findHarmonizerTask(int maxParallel) {
        if (level == null || !hasActiveWhitelist()) {
            return Optional.empty();
        }

        record HarmonizerSlotPlan(int slot, int batch, ItemStack singleOut) {
        }
        List<HarmonizerSlotPlan> plans = new ArrayList<>();
        List<ItemStack> accumulatedOutputs = new ArrayList<>();
        double totalBaseEnergy = 0.0;

        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            ItemStack targetOut = com.sakurarina.sakuramemorial.recipe.SakuraHarmonizerRegistry
                    .findTargetForInput(stack, whitelistItems);
            if (targetOut.isEmpty()) {
                continue;
            }
            int maxBatch = Math.min(maxParallel, stack.getCount());
            if (maxBatch <= 0) {
                continue;
            }
            int fitBatch = 0;
            List<ItemStack> maxSlotOuts = scaleItemOutputs(List.of(targetOut), maxBatch);
            List<ItemStack> maxCandidate = new ArrayList<>(accumulatedOutputs.size() + maxSlotOuts.size());
            maxCandidate.addAll(accumulatedOutputs);
            maxCandidate.addAll(maxSlotOuts);
            if (canFitOutputs(maxCandidate, Optional.empty())) {
                fitBatch = maxBatch;
                accumulatedOutputs.addAll(maxSlotOuts);
            } else {
                int lo = 1;
                int hi = maxBatch - 1;
                List<ItemStack> bestOuts = null;
                while (lo <= hi) {
                    int mid = (lo + hi) >>> 1;
                    List<ItemStack> slotOuts = scaleItemOutputs(List.of(targetOut), mid);
                    List<ItemStack> candidateAll = new ArrayList<>(accumulatedOutputs.size() + slotOuts.size());
                    candidateAll.addAll(accumulatedOutputs);
                    candidateAll.addAll(slotOuts);
                    if (canFitOutputs(candidateAll, Optional.empty())) {
                        fitBatch = mid;
                        bestOuts = slotOuts;
                        lo = mid + 1;
                    } else {
                        hi = mid - 1;
                    }
                }
                if (bestOuts != null) {
                    accumulatedOutputs.addAll(bestOuts);
                }
            }
            if (fitBatch > 0) {
                plans.add(new HarmonizerSlotPlan(slot, fitBatch, targetOut));
                totalBaseEnergy += com.sakurarina.sakuramemorial.recipe.SakuraHarmonizerRegistry.ENERGY_PER_ITEM
                        * fitBatch;
            }
        }
        if (plans.isEmpty()) {
            return Optional.empty();
        }
        final List<HarmonizerSlotPlan> finalPlans = List.copyOf(plans);
        return Optional.of(new ResolvedTask(
                totalBaseEnergy,
                com.sakurarina.sakuramemorial.recipe.SakuraHarmonizerRegistry.DEFAULT_DURATION,
                1,
                () -> {
                    List<ItemStack> allDeliver = new ArrayList<>();
                    for (HarmonizerSlotPlan plan : finalPlans) {
                        ItemStack extracted = inputItems.extractItem(plan.slot(), plan.batch(), false);
                        if (!extracted.isEmpty()) {
                            allDeliver.addAll(scaleItemOutputs(List.of(plan.singleOut().copy()), extracted.getCount()));
                        }
                    }
                    if (!allDeliver.isEmpty()) {
                        deliverOutputs(allDeliver, Optional.empty());
                    }
                }));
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
        List<FluidStack> multiFluids = List.of();
        List<GenericStack> genericInputs = List.of();
        if (machineType.hasGenericKeySlots() && inputGenericKeys != null) {
            multiFluids = new ArrayList<>();
            genericInputs = new ArrayList<>();
            for (int i = 0; i < inputGenericKeys.size(); i++) {
                AEKey key = inputGenericKeys.getKey(i);
                long amt = inputGenericKeys.getAmount(i);
                if (key != null && amt > 0L) {
                    genericInputs.add(new GenericStack(key, amt));
                    if (key instanceof AEFluidKey fk) {
                        multiFluids.add(fk.toStack((int) Math.min(Integer.MAX_VALUE, amt)));
                    }
                }
            }
        }
        List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> chemInputs = List.of();
        if (machineType.hasChemicalSlots() && chemicalHandler != null) {
            List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> collectedChems = new ArrayList<>(2);
            int maxTank = machineType.hasDualChemicalTanks() ? IPhasorChemicalHandler.INPUT_TANK_2 : IPhasorChemicalHandler.INPUT_TANK;
            for (int t = IPhasorChemicalHandler.INPUT_TANK; t <= maxTank; t++) {
                ResourceLocation cid = chemicalHandler.getChemicalId(t);
                long camt = chemicalHandler.getChemicalAmount(t);
                if (cid != null && camt > 0L) {
                    collectedChems.add(new com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec(cid, camt));
                }
            }
            if (!collectedChems.isEmpty()) {
                chemInputs = collectedChems;
            }
        }
        return new SakuraMachineRecipeInput(machineType, functionItem, catalyst, inputs, fluid, multiFluids, genericInputs, chemInputs);
    }

    private void applyCustomRecipe(SakuraMachineRecipe recipe, int batch) {
        SakuraMachineRecipeInput input = buildRecipeInput();
        int[] consumed = recipe.matchItemInputsForBatch(input.itemInputs(), batch);
        if (consumed == null) {
            return;
        }
        List<ItemStack> remainders = new ArrayList<>();
        for (int i = 0; i < consumed.length; i++) {
            if (consumed[i] > 0) {
                ItemStack extracted = inputItems.extractItem(i, consumed[i], false);
                ItemStack rem = getInputBucketRemainder(extracted);
                if (!rem.isEmpty()) {
                    remainders.add(rem.copyWithCount(rem.getCount() * extracted.getCount()));
                }
            }
        }
        List<net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient> allFluids = recipe.allFluidInputs();
        if (!allFluids.isEmpty()) {
            if (machineType.hasGenericKeySlots() && inputGenericKeys != null) {
                int[] fluidConsumed = recipe.matchMultiFluidInputs(input.multiFluidInputs());
                if (fluidConsumed != null) {
                    for (int i = 0; i < fluidConsumed.length; i++) {
                        if (fluidConsumed[i] > 0) {
                            FluidStack fs = input.multiFluidInputs().get(i);
                            AEFluidKey fk = AEFluidKey.of(fs);
                            int slot = inputGenericKeys.findSlot(fk);
                            if (slot >= 0) {
                                inputGenericKeys.extract(slot, fk, (long) fluidConsumed[i] * batch, Actionable.MODULATE);
                            }
                        }
                    }
                }
            } else {
                recipe.fluidInput()
                        .ifPresent(req -> inputFluidTank.drain(req.amount() * batch, IFluidHandler.FluidAction.EXECUTE));
            }
        }
        if (recipe.genericKeyInputs() != null && !recipe.genericKeyInputs().isEmpty()
                && machineType.hasGenericKeySlots() && inputGenericKeys != null) {
            for (GenericStack reqKey : recipe.genericKeyInputs()) {
                if (reqKey == null || reqKey.what() == null || reqKey.amount() <= 0L) {
                    continue;
                }
                int slot = inputGenericKeys.findSlot(reqKey.what());
                if (slot >= 0) {
                    inputGenericKeys.extract(slot, reqKey.what(), reqKey.amount() * (long) batch, Actionable.MODULATE);
                }
            }
        }
        List<com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec> reqChems = recipe.allChemicalInputs();
        if (!reqChems.isEmpty()) {
            boolean dualChem = machineType.hasDualChemicalTanks();
            for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec reqChem : reqChems) {
                long need = reqChem.amount() * (long) batch;
                if (machineType.hasChemicalSlots() && chemicalHandler != null) {
                    PhasorChemicalBridge.drainInputChemicalById(chemicalHandler, reqChem.chemicalId(), need, dualChem);
                } else if (machineType.hasGenericKeySlots() && inputGenericKeys != null) {
                    AEKey chemKey = PhasorChemicalBridge.createAeKeyById(reqChem.chemicalId());
                    if (chemKey != null) {
                        int slot = inputGenericKeys.findSlot(chemKey);
                        if (slot >= 0) {
                            inputGenericKeys.extract(slot, chemKey, need, Actionable.MODULATE);
                        }
                    }
                }
            }
        }
        List<ItemStack> scaledItems = new ArrayList<>(scaleItemOutputs(recipe.copyItemOutputs(), batch));
        scaledItems.addAll(remainders);
        Optional<FluidStack> scaledFluid = recipe.fluidOutput().map(f -> f.copyWithAmount(f.getAmount() * batch));
        deliverOutputs(scaledItems, scaledFluid);
        deliverCustomGenericAndChemicalOutputs(recipe.genericKeyOutputs(), recipe.allChemicalOutputs(), batch);
        syncToClients();
    }

    private List<ItemStack> scaleItemOutputs(List<ItemStack> baseOutputs, int batch) {
        boolean genesisOutputMult = this.upgradeStats.genesisOutputMultiplier();
        if (batch <= 1 && !genesisOutputMult) {
            return baseOutputs;
        }
        List<ItemStack> scaled = new ArrayList<>(baseOutputs.size());
        for (ItemStack stack : baseOutputs) {
            if (!stack.isEmpty()) {
                long amt = (long) stack.getCount() * Math.max(1, batch);
                if (genesisOutputMult && !com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper.isExemptFromGenesisMultiplier(stack)) {
                    amt *= com.sakurarina.sakuramemorial.config.SakuraServerConfig.getGenesisOutputMultiplier();
                }
                scaled.add(stack.copyWithCount((int) Math.min(Integer.MAX_VALUE, amt)));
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
                if (machineType.hasFluidOutput()) {
                    int filled = outputFluidTank.fill(fluid.copyWithAmount(remainingFluid),
                            IFluidHandler.FluidAction.SIMULATE);
                    if (filled < remainingFluid) {
                        return false;
                    }
                } else if (machineType.hasGenericKeySlots() && outputGenericKeys != null) {
                    AEFluidKey fKey = AEFluidKey.of(fluid);
                    if (fKey == null || !outputGenericKeys.canFitAll(
                            List.of(new GenericStack(fKey, remainingFluid)))) {
                        return false;
                    }
                } else {
                    return false;
                }
            }
        }

        if (itemsToAdd.isEmpty()) {
            recordPendingTarget(itemsToAdd, fluidToAdd);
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
            int maxStack = getEffectiveItemStackLimit(toInsert, slotLimit);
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
        recordPendingTarget(itemsToAdd, fluidToAdd);
        return true;
    }

    /**
     * Checks whether each of the 3 Sakura Mixer output stacks fits into its
     * corresponding output slot (0, 1, 2),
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
                    recordPendingTarget(slotOutputs, Optional.empty());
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
        recordPendingTarget(slotOutputs, Optional.empty());
        return true;
    }

    /**
     * Delivers each of the 3 Sakura Mixer output stacks directly to its
     * corresponding output slot (0, 1, 2),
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
                        long inserted = insertIntoCpusThenMe(grid, aeStorage, key, remaining);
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
                        insertIntoCpusThenMe(grid, aeStorage, key, leftover.getCount());
                    }
                }
            }
        }
    }

    /**
     * Inserts an output stack into {@link #outputItems} using two passes:
     * 1) For stackable items, merge into existing matching slots first.
     * 2) Place any remaining count (including unstackable items like enchanted books,
     *    potions, equipment, and explorer maps) into available empty slots.
     */
    private ItemStack insertIntoOutputSlots(ItemStack stack) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack remaining = stack;
        int slots = outputItems.getSlots();
        if (remaining.getMaxStackSize() > 1) {
            for (int i = 0; i < slots && !remaining.isEmpty(); i++) {
                ItemStack existing = outputItems.getStackInSlot(i);
                if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, remaining)) {
                    remaining = outputItems.insertItem(i, remaining, false);
                }
            }
        }
        for (int i = 0; i < slots && !remaining.isEmpty(); i++) {
            if (outputItems.getStackInSlot(i).isEmpty()) {
                remaining = outputItems.insertItem(i, remaining, false);
            }
        }
        return remaining;
    }

    private void deliverOutputs(List<ItemStack> itemsToAdd, Optional<FluidStack> fluidToAdd) {
        IGrid grid = upgradeStats.hasAeOutput() ? mainNode.getGrid() : null;
        MEStorage aeStorage = (grid != null && grid.getEnergyService().isNetworkPowered())
                ? grid.getStorageService().getInventory()
                : null;

        List<ItemStack> expandedItems = new ArrayList<>(itemsToAdd.size());
        for (ItemStack raw : itemsToAdd) {
            if (raw.isEmpty()) {
                continue;
            }
            if (raw.is(com.sakurarina.sakuramemorial.block.ModBlocks.TWIN_STAR_QUANTUM_BRIDGE.get().asItem())
                    && !raw.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)) {
                int left = raw.getCount();
                while (left > 0) {
                    int chunk = Math.min(2, left);
                    expandedItems.add(com.sakurarina.sakuramemorial.block.TwinStarQuantumBridgeBlock.createPairedStack(
                            com.sakurarina.sakuramemorial.block.TwinStarQuantumBridgeBlock.newPairId(), chunk));
                    left -= chunk;
                }
            } else {
                expandedItems.add(raw);
            }
        }

        for (ItemStack stack : expandedItems) {
            if (stack.isEmpty()) {
                continue;
            }
            int remainingCount = stack.getCount();
            if (aeExportFirst) {
                if (aeStorage != null) {
                    AEItemKey key = AEItemKey.of(stack);
                    if (key != null) {
                        long inserted = insertIntoCpusThenMe(grid, aeStorage, key, remainingCount);
                        remainingCount -= (int) Math.min(remainingCount, inserted);
                    }
                }
                if (remainingCount > 0) {
                    insertIntoOutputSlots(stack.copyWithCount(remainingCount));
                }
            } else {
                ItemStack remaining = insertIntoOutputSlots(stack.copyWithCount(remainingCount));
                if (!remaining.isEmpty() && aeStorage != null) {
                    AEItemKey key = AEItemKey.of(remaining);
                    if (key != null) {
                        insertIntoCpusThenMe(grid, aeStorage, key, remaining.getCount());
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
                        long inserted = insertIntoCpusThenMe(grid, aeStorage, key, remainingAmt);
                        remainingAmt -= (int) Math.min(remainingAmt, inserted);
                    }
                }
                if (remainingAmt > 0) {
                    if (machineType.hasFluidOutput()) {
                        outputFluidTank.fill(fluid.copyWithAmount(remainingAmt), IFluidHandler.FluidAction.EXECUTE);
                    } else if (machineType.hasGenericKeySlots() && outputGenericKeys != null) {
                        AEFluidKey fKey = AEFluidKey.of(fluid);
                        if (fKey != null) {
                            outputGenericKeys.insert(fKey, remainingAmt, Actionable.MODULATE, actionSource);
                        }
                    }
                }
            } else {
                if (machineType.hasFluidOutput()) {
                    int filled = outputFluidTank.fill(fluid.copyWithAmount(remainingAmt),
                            IFluidHandler.FluidAction.EXECUTE);
                    remainingAmt -= filled;
                } else if (machineType.hasGenericKeySlots() && outputGenericKeys != null) {
                    AEFluidKey fKey = AEFluidKey.of(fluid);
                    if (fKey != null) {
                        long inserted = outputGenericKeys.insert(fKey, remainingAmt, Actionable.MODULATE, actionSource);
                        remainingAmt -= (int) Math.min(remainingAmt, inserted);
                    }
                }
                if (remainingAmt > 0 && aeStorage != null) {
                    AEFluidKey key = AEFluidKey.of(fluid);
                    if (key != null) {
                        insertIntoCpusThenMe(grid, aeStorage, key, remainingAmt);
                    }
                }
            }
        }
    }

    /**
     * Routes completed outputs to AE2 Crafting CPUs (including Somnium Planisphere sub-CPUs) FIRST
     * so autocrafting jobs immediately mark steps/orders completed, then stores any surplus in ME storage.
     */
    private long insertIntoCpusThenMe(IGrid grid, MEStorage storage, appeng.api.stacks.AEKey key, long amount) {
        if (amount <= 0L) {
            return 0L;
        }
        long accepted = 0L;
        if (grid != null && grid.getCraftingService() instanceof appeng.me.service.CraftingService cs) {
            accepted += cs.insertIntoCpus(key, amount, Actionable.MODULATE);
        }
        long rem = amount - accepted;
        if (rem > 0L && storage != null) {
            long sim = storage.insert(key, rem, Actionable.SIMULATE, actionSource);
            if (sim > 0L) {
                accepted += storage.insert(key, sim, Actionable.MODULATE, actionSource);
            }
        }
        return accepted;
    }

    // ==================== Accessors & Drops ====================

    public SakuraMachineType getMachineType() {
        return machineType;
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
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM
                .getKey(stack.getItem());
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

    @Nullable
    public MEStorage getExternalMeStorage(@Nullable Direction side) {
        if (!machineType.hasGenericKeySlots() || externalMeStorage == null) {
            return null;
        }
        if (side == null) {
            return externalMeStorage;
        }
        return switch (getSideMode(side)) {
            case NONE -> null;
            case INPUT -> inputOnlyMeStorage;
            case OUTPUT -> outputOnlyMeStorage;
            case BOTH -> externalMeStorage;
        };
    }

    /**
     * Reverse-decomposes configured {@code filled} modules in the Sakura
     * Disintegrator (Decomposition module)
     * by looking up the corresponding {@link SakuraMachineType#SAKURA_FORGER}
     * recipe by {@code recipe_group}.
     * The 13 stonecutter mold modules ({@link ModuleRecipeGroups#ALL_MOLD_GROUPS})
     * are strictly forbidden.
     */
    public static Optional<MachineDynamicMatch> matchForgerDecomposition(
            net.minecraft.world.level.Level level,
            ItemStackHandler inputItems,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink) {
        List<RecipeHolder<SakuraMachineRecipe>> allMachineRecipes = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get());
        for (int slot = 0; slot < inputItems.getSlots(); slot++) {
            ItemStack stack = inputItems.getStackInSlot(slot);
            if (stack.isEmpty() || ModItems.isPlaceholder(stack) || !ModuleRecipeGroups.isFilled(stack)) {
                continue;
            }
            ResourceLocation group = ModuleRecipeGroups.getRecipeGroup(stack);
            if (group == null || ModuleRecipeGroups.isMoldGroup(group)) {
                continue;
            }
            for (RecipeHolder<SakuraMachineRecipe> holder : allMachineRecipes) {
                SakuraMachineRecipe recipe = holder.value();
                if (recipe.machine() != SakuraMachineType.SAKURA_FORGER || recipe.itemInputs().isEmpty()) {
                    continue;
                }
                boolean matchesOutput = false;
                for (ItemStack out : recipe.itemOutputs()) {
                    if (ModuleRecipeGroups.hasRecipeGroup(out, group)) {
                        matchesOutput = true;
                        break;
                    }
                }
                if (!matchesOutput) {
                    continue;
                }
                List<ItemStack> returned = new ArrayList<>();
                for (net.neoforged.neoforge.common.crafting.SizedIngredient si : recipe.itemInputs()) {
                    ItemStack[] candidates = si.getItems();
                    if (candidates.length > 0 && !candidates[0].isEmpty() && si.count() > 0) {
                        returned.add(candidates[0].copyWithCount(si.count()));
                    }
                }
                if (returned.isEmpty()) {
                    continue;
                }
                int maxBatch = Math.min(maxParallel, stack.getCount());
                for (int b = maxBatch; b >= 1; b--) {
                    List<ItemStack> scaled = MachineDynamicMatch.scaleOutputs(returned, b);
                    if (sink.canFit(scaled, Optional.empty())) {
                        final int targetSlot = slot;
                        final int finalBatch = b;
                        final List<ItemStack> baseReturned = returned.stream().map(ItemStack::copy).toList();
                        return Optional.of(new MachineDynamicMatch(
                                Math.max(1000.0, recipe.energy() * 0.5),
                                Math.max(20, recipe.time() / 2),
                                finalBatch,
                                () -> {
                                    inputItems.extractItem(targetSlot, finalBatch, false);
                                    sink.deliver(MachineDynamicMatch.scaleOutputs(baseReturned, finalBatch),
                                            Optional.empty());
                                }));
                    }
                }
            }
        }
        return Optional.empty();
    }

    private Optional<MachineDynamicMatch> matchCollapsorSingularity(
            boolean isExtendedCrafting, int maxParallel, MachineDynamicMatch.OutputSink sink) {
        if (level == null) {
            return Optional.empty();
        }
        List<com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat.SingularityRecipeInfo> recipes = com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat
                .collectSingularityRecipes(level, isExtendedCrafting);
        if (recipes.isEmpty()) {
            return Optional.empty();
        }

        // First try continuing the active cumulative singularity recipe (for >64 large
        // counts)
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

        // Otherwise match any singularity recipe whose input + unconsumed catalyst are
        // present
        for (var info : recipes) {
            Optional<MachineDynamicMatch> m = tryRunSingularityInfo(info, maxParallel, sink);
            if (m.isPresent()) {
                return m;
            }
        }
        return Optional.empty();
    }

    private Optional<MachineDynamicMatch> tryRunSingularityInfo(
            com.sakurarina.sakuramemorial.compat.external.ExtendedCraftingAndDelightRecipeCompat.SingularityRecipeInfo info,
            int maxParallel,
            MachineDynamicMatch.OutputSink sink) {
        // Verify unconsumed catalyst (e.g. Extended Crafting Quantum Compressor
        // catalyst)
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
            if (!st.isEmpty() && !ModItems.isPlaceholder(st) && info.input().test(st)) {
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
                                sink.deliver(MachineDynamicMatch.scaleOutputs(List.of(info.output()), finalBatch),
                                        Optional.empty());
                                setChanged();
                            }));
                }
            }
            return Optional.empty();
        }

        // Case B: Not enough for a full singularity yet -> absorb available items into
        // cumulative buffer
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
                        }));
            }
        }
        return Optional.empty();
    }

    private long extractMatchingAcrossSlots(net.minecraft.world.item.crafting.Ingredient ing, long amount) {
        long extracted = 0L;
        for (int i = 0; i < inputItems.getSlots() && extracted < amount; i++) {
            ItemStack st = inputItems.getStackInSlot(i);
            if (!st.isEmpty() && !ModItems.isPlaceholder(st) && ing.test(st)) {
                int take = (int) Math.min(st.getCount(), amount - extracted);
                ItemStack res = inputItems.extractItem(i, take, false);
                extracted += res.getCount();
            }
        }
        return extracted;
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
        if (machineType.hasGenericKeySlots() && inputGenericKeys != null && outputGenericKeys != null) {
            if (side == null) {
                return new DistinctGenericKeyInv.FluidHandlerView(inputGenericKeys, outputGenericKeys, true, true);
            }
            return switch (getSideMode(side)) {
                case NONE -> null;
                case INPUT -> new DistinctGenericKeyInv.FluidHandlerView(inputGenericKeys, outputGenericKeys, true, false);
                case OUTPUT -> new DistinctGenericKeyInv.FluidHandlerView(inputGenericKeys, outputGenericKeys, false, true);
                case BOTH -> new DistinctGenericKeyInv.FluidHandlerView(inputGenericKeys, outputGenericKeys, true, true);
            };
        }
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

    @Nullable
    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        if (machineType == SakuraMachineType.SAKURA_GENERATOR && side != null && !getSideMode(side).canOutput()) {
            return null;
        }
        return forgeEnergyAdapter;
    }

    public void dropContents() {
        if (level == null || level.isClientSide) {
            return;
        }
        // Trigger native Mekanism radiation leak if any radioactive chemical remains in
        // internal tanks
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
        if (machineType.hasSecondaryInputFluidTank()) {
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
        tag.putInt("RedstoneMode", redstoneMode.getId());
        tag.putBoolean("LastRedstonePowered", lastRedstonePowered);
        tag.putBoolean("PulsePending", pulsePending);
        if (machineType.supportsAutoBalance()) {
            tag.putBoolean("AutoBalance", autoBalance);
        }
        tag.put("WhitelistItems", whitelistItems.serializeNBT(registries));
        tag.putBoolean("WhitelistMatchComponents", whitelistMatchComponents);
        if (!lastActiveModule.isEmpty()) {
            try {
                tag.put("LastActiveModule", lastActiveModule.copyWithCount(1).save(registries));
            } catch (Throwable ignored) {
            }
        }
        if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
            tag.putInt("GenBurnTicks", genBurnTicks);
            tag.putInt("GenMaxBurnTicks", genMaxBurnTicks);
            tag.putInt("GenActiveParallel", genActiveParallel);
            tag.putLong("GenBonusAePerTick", genBonusAePerTick);
            tag.putLong("GenCurrentTotalAe", genCurrentTotalAePerTick);
            tag.putInt("GenCoolantTicks", genCoolantTicks);
            tag.putInt("GenCoolantMultTenths", genCoolantMultiplierTenths);
        }
        if (machineType == SakuraMachineType.SAKURA_COLLAPSOR && singularityRecipeId != null
                && singularityAccumulated > 0L) {
            tag.putString("SingularityRecipeId", singularityRecipeId.toString());
            tag.putLong("SingularityAccumulated", singularityAccumulated);
        }
        if (machineType == SakuraMachineType.SAKURA_STARBREAKER) {
            tag.putIntArray("StarbreakerProgress", starbreakerProgress);
            if (!starbreakerStatusKey.isEmpty()) {
                tag.putString("StarbreakerStatusKey", starbreakerStatusKey);
            }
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
        loadingNbt = true;
        try {
            mainNode.loadFromNBT(tag);
            if (tag.contains("UpgradeItems", Tag.TAG_COMPOUND)) {
                upgradeItems.deserializeNBT(registries, tag.getCompound("UpgradeItems"));
            }
            if (tag.contains("FunctionSlot", Tag.TAG_COMPOUND)) {
                functionSlot.deserializeNBT(registries, tag.getCompound("FunctionSlot"));
            }
            // Recalculate after BOTH upgrade + function slots are loaded (Draconic energy
            // overdrive depends on both)
            recalculateUpgrades(false);
            if (machineType == SakuraMachineType.SAKURA_DREAMWEAVER
                    && tag.contains("DreamweaverSpecialSlots", Tag.TAG_COMPOUND)) {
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
            if (machineType.hasSecondaryInputFluidTank() && tag.contains("InputFluid2", Tag.TAG_COMPOUND)) {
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
                this.genCoolantTicks = Math.max(0, tag.getInt("GenCoolantTicks"));
                this.genCoolantMultiplierTenths = Math.max(10, tag.getInt("GenCoolantMultTenths"));
            }
            if (machineType == SakuraMachineType.SAKURA_COLLAPSOR) {
                this.singularityRecipeId = tag.contains("SingularityRecipeId", Tag.TAG_STRING)
                        ? net.minecraft.resources.ResourceLocation.tryParse(tag.getString("SingularityRecipeId"))
                        : null;
                this.singularityAccumulated = Math.max(0L, tag.getLong("SingularityAccumulated"));
            }
            if (machineType == SakuraMachineType.SAKURA_STARBREAKER) {
                this.starbreakerStatusKey = tag.getString("StarbreakerStatusKey");
                int[] savedProg = tag.getIntArray("StarbreakerProgress");
                for (int i = 0; i < starbreakerProgress.length; i++) {
                    starbreakerProgress[i] = i < savedProg.length ? Math.max(0, savedProg[i]) : 0;
                    ItemStack cur = i < inputItems.getSlots() ? inputItems.getStackInSlot(i) : ItemStack.EMPTY;
                    starbreakerLastItem[i] = cur.isEmpty() ? null : cur.getItem();
                }
            }
            this.autoInput = tag.getBoolean("AutoInput");
            this.autoOutput = tag.getBoolean("AutoOutput");
            this.aeExportFirst = !tag.contains("AeExportFirst") || tag.getBoolean("AeExportFirst");
            this.redstoneMode = RedstoneControlMode.byId(tag.getInt("RedstoneMode"));
            this.lastRedstonePowered = tag.getBoolean("LastRedstonePowered");
            this.pulsePending = tag.getBoolean("PulsePending");
            this.autoBalance = machineType.supportsAutoBalance() && tag.getBoolean("AutoBalance");
            if (tag.contains("WhitelistItems", Tag.TAG_COMPOUND)) {
                whitelistItems.deserializeNBT(registries, tag.getCompound("WhitelistItems"));
            } else {
                for (int i = 0; i < WHITELIST_SLOTS; i++) {
                    whitelistItems.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
            this.whitelistMatchComponents = !tag.contains("WhitelistMatchComponents")
                    || tag.getBoolean("WhitelistMatchComponents");
            if (tag.contains("LastActiveModule", Tag.TAG_COMPOUND)) {
                this.lastActiveModule = ItemStack.parse(registries, tag.getCompound("LastActiveModule"))
                        .orElse(ItemStack.EMPTY);
            } else {
                ItemStack fn = functionSlot.getStackInSlot(0);
                this.lastActiveModule = (!fn.isEmpty() && !ModuleRecipeGroups.isUnconfiguredFilled(fn))
                        ? fn.copyWithCount(1)
                        : ItemStack.EMPTY;
            }
            this.whitelistCacheDirty = true;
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
        } finally {
            loadingNbt = false;
        }
    }

    // ==================== Item NBT Retention & Memory Card Config
    // ====================

    /**
     * Returns true if this machine has any non-default configuration, energy, items
     * (including placeholders),
     * fluids, chemicals, generic keys, or runtime progress that should be preserved
     * on the dropped ItemStack.
     */
    public boolean hasSignificantData() {
        if (storedEnergy > 0L || progress > 0 || genBurnTicks > 0 || singularityAccumulated > 0L) {
            return true;
        }
        if (autoInput || autoOutput || !aeExportFirst || redstoneMode != RedstoneControlMode.IGNORE
                || autoBalance || !whitelistMatchComponents) {
            return true;
        }
        for (SideIoMode mode : sideModes) {
            if (mode != SideIoMode.NONE) {
                return true;
            }
        }
        if (hasActiveWhitelist()) {
            return true;
        }
        if (hasAnyItem(functionSlot) || hasAnyItem(upgradeItems) || hasAnyItem(inputItems) || hasAnyItem(outputItems)) {
            return true;
        }
        if (machineType == SakuraMachineType.SAKURA_DREAMWEAVER && hasAnyItem(dreamweaverSpecialSlots)) {
            return true;
        }
        if (machineType.hasBatterySlot() && hasAnyItem(batterySlot)) {
            return true;
        }
        if (machineType.hasCatalystSlot() && hasAnyItem(catalystItems)) {
            return true;
        }
        if (machineType.hasFluidInput() && !inputFluidTank.isEmpty()) {
            return true;
        }
        if (machineType.hasSecondaryInputFluidTank() && !inputFluidTank2.isEmpty()) {
            return true;
        }
        if (machineType.hasDualFluidTanks() && !outputFluidTank2.isEmpty()) {
            return true;
        }
        if (machineType.hasFluidOutput() && !outputFluidTank.isEmpty()) {
            return true;
        }
        if (chemicalHandler != null) {
            for (int t = 0; t < IPhasorChemicalHandler.TANK_COUNT; t++) {
                if (!chemicalHandler.isTankEmpty(t)) {
                    return true;
                }
            }
        }
        if (hasAnyGenericKey(inputGenericKeys) || hasAnyGenericKey(outputGenericKeys)) {
            return true;
        }
        return false;
    }

    private static boolean hasAnyItem(IItemHandler handler) {
        for (int i = 0; i < handler.getSlots(); i++) {
            if (!handler.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasAnyGenericKey(@Nullable DistinctGenericKeyInv inv) {
        if (inv == null) {
            return false;
        }
        for (int i = 0; i < inv.size(); i++) {
            if (inv.getStack(i) != null) {
                return true;
            }
        }
        return false;
    }

    /**
     * Serializes machine state for dropping as an ItemStack, stripping
     * world-specific AE2 grid node
     * and transient redstone/working flags so the placed machine initializes
     * cleanly.
     */
    public CompoundTag saveItemDropTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        tag.remove("proxy");
        tag.remove("IsWorking");
        tag.remove("LastRedstonePowered");
        tag.remove("PulsePending");
        return tag;
    }

    /**
     * Exports machine settings (IO, whitelist, redstone mode, auto-balance) for the
     * Sakura Memory Card.
     */
    public CompoundTag exportMemoryCardConfig(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        byte[] sideBytes = new byte[6];
        for (int i = 0; i < 6; i++) {
            sideBytes[i] = (byte) sideModes[i].getId();
        }
        tag.putByteArray("SideIo", sideBytes);
        tag.putBoolean("AutoInput", autoInput);
        tag.putBoolean("AutoOutput", autoOutput);
        tag.putBoolean("AeExportFirst", aeExportFirst);
        tag.putInt("RedstoneMode", redstoneMode.getId());
        tag.putBoolean("AutoBalance", autoBalance);
        tag.put("WhitelistItems", whitelistItems.serializeNBT(registries));
        tag.putBoolean("WhitelistMatchComponents", whitelistMatchComponents);
        tag.put("UpgradeItems", upgradeItems.serializeNBT(registries));
        if (machineType.hasFunctionSlot()) {
            tag.put("FunctionSlot", functionSlot.serializeNBT(registries));
        }
        if (machineType == SakuraMachineType.SAKURA_TIDEVEIL && catalystItems.getSlots() > 0) {
            tag.put("TideveilRodSlot", catalystItems.serializeNBT(registries));
        }
        return tag;
    }

    /**
     * Applies selected settings from a Sakura Memory Card config tag onto this
     * machine.
     */
    public void applyMemoryCardConfig(
            CompoundTag tag,
            boolean syncIo,
            boolean syncWhitelist,
            boolean syncRedstone,
            boolean syncAutoBalance,
            boolean syncUpgrades,
            boolean syncModule,
            @Nullable com.sakurarina.sakuramemorial.item.SakuraMemoryCardItem.MemoryCardItemAccess itemAccess,
            HolderLookup.Provider registries) {
        boolean ioChanged = false;
        boolean anyChanged = false;

        if (syncIo) {
            if (tag.contains("SideIo", Tag.TAG_BYTE_ARRAY)) {
                byte[] sideBytes = tag.getByteArray("SideIo");
                for (int i = 0; i < 6; i++) {
                    SideIoMode mode = i < sideBytes.length ? SideIoMode.byId(sideBytes[i]) : SideIoMode.NONE;
                    if (this.sideModes[i] != mode) {
                        this.sideModes[i] = mode;
                        ioChanged = true;
                        anyChanged = true;
                    }
                }
            }
            boolean newAutoIn = tag.getBoolean("AutoInput");
            if (this.autoInput != newAutoIn) {
                this.autoInput = newAutoIn;
                anyChanged = true;
            }
            boolean newAutoOut = tag.getBoolean("AutoOutput");
            if (this.autoOutput != newAutoOut) {
                this.autoOutput = newAutoOut;
                anyChanged = true;
            }
        }

        if (syncIo || syncUpgrades) {
            boolean newAeFirst = !tag.contains("AeExportFirst") || tag.getBoolean("AeExportFirst");
            if (this.aeExportFirst != newAeFirst) {
                this.aeExportFirst = newAeFirst;
                anyChanged = true;
            }
        }

        if (syncWhitelist) {
            if (tag.contains("WhitelistItems", Tag.TAG_COMPOUND)) {
                whitelistItems.deserializeNBT(registries, tag.getCompound("WhitelistItems"));
            } else {
                for (int i = 0; i < WHITELIST_SLOTS; i++) {
                    whitelistItems.setStackInSlot(i, ItemStack.EMPTY);
                }
            }
            this.whitelistMatchComponents = !tag.contains("WhitelistMatchComponents")
                    || tag.getBoolean("WhitelistMatchComponents");
            this.whitelistCacheDirty = true;
            anyChanged = true;
        }

        if (syncRedstone) {
            RedstoneControlMode mode = RedstoneControlMode.byId(tag.getInt("RedstoneMode"));
            if (this.redstoneMode != mode) {
                this.redstoneMode = mode;
                this.pulsePending = false;
                anyChanged = true;
            }
        }

        if (syncAutoBalance && machineType.supportsAutoBalance()) {
            boolean newBalance = tag.getBoolean("AutoBalance");
            if (this.autoBalance != newBalance) {
                this.autoBalance = newBalance;
                if (newBalance) {
                    rebalanceInputsIfEnabled();
                }
                anyChanged = true;
            }
        }

        if (syncUpgrades && itemAccess != null && tag.contains("UpgradeItems", Tag.TAG_COMPOUND)) {
            if (applyMemoryCardUpgrades(tag.getCompound("UpgradeItems"), itemAccess, registries)) {
                anyChanged = true;
            }
        }

        if (syncModule && itemAccess != null) {
            if (applyMemoryCardModuleOrToolSlot(tag, itemAccess, registries)) {
                anyChanged = true;
            }
        }

        if (anyChanged) {
            setChanged();
            if (ioChanged && level != null && !level.isClientSide) {
                level.invalidateCapabilities(worldPosition);
            }
            wakeTicking();
            syncToClients();
        }
    }

    private boolean applyMemoryCardUpgrades(
            CompoundTag upgradesTag,
            com.sakurarina.sakuramemorial.item.SakuraMemoryCardItem.MemoryCardItemAccess itemAccess,
            HolderLookup.Provider registries) {
        int slotCount = upgradeItems.getSlots();
        LargeStackItemHandler parsed = new LargeStackItemHandler(slotCount);
        parsed.deserializeNBT(registries, upgradesTag);

        ItemStack[] desired = new ItemStack[slotCount];
        ItemStack[] working = new ItemStack[slotCount];
        boolean allIdentical = true;
        for (int s = 0; s < slotCount; s++) {
            ItemStack des = parsed.getStackInSlot(s);
            if (!des.isEmpty()) {
                des = des.copyWithCount(1);
                if (!machineType.isUpgradeAllowedForSlot(s, des)) {
                    des = ItemStack.EMPTY;
                }
            }
            desired[s] = des;
            working[s] = upgradeItems.getStackInSlot(s).copy();
            if (!itemAccess.matches(working[s], desired[s], false)) {
                allIdentical = false;
            }
        }
        if (allIdentical) {
            return false;
        }

        // First reuse any matching general upgrade cards already installed in different general slots (1..4)
        boolean reorderedInPlace = false;
        for (int i = 1; i < slotCount; i++) {
            if (desired[i].isEmpty() || itemAccess.matches(working[i], desired[i], false)) {
                continue;
            }
            for (int j = 1; j < slotCount; j++) {
                if (i == j || working[j].isEmpty() || itemAccess.matches(working[j], desired[j], false)) {
                    continue;
                }
                if (itemAccess.matches(working[j], desired[i], false)
                        && machineType.isUpgradeAllowedForSlot(i, working[j])) {
                    ItemStack tmp = working[i];
                    working[i] = working[j];
                    working[j] = tmp;
                    reorderedInPlace = true;
                    break;
                }
            }
        }

        boolean changed = reorderedInPlace;
        for (int s = 0; s < slotCount; s++) {
            ItemStack cur = working[s];
            ItemStack des = desired[s];
            if (itemAccess.matches(cur, des, false)) {
                if (reorderedInPlace && !itemAccess.matches(upgradeItems.getStackInSlot(s), cur, false)) {
                    upgradeItems.setStackInSlot(s, cur);
                }
                continue;
            }
            if (des.isEmpty()) {
                working[s] = ItemStack.EMPTY;
                upgradeItems.setStackInSlot(s, ItemStack.EMPTY);
                itemAccess.refund(cur);
                changed = true;
            } else {
                ItemStack acquired = itemAccess.acquire(des, false);
                if (!acquired.isEmpty()) {
                    working[s] = acquired;
                    upgradeItems.setStackInSlot(s, acquired);
                    if (!cur.isEmpty()) {
                        itemAccess.refund(cur);
                    }
                    changed = true;
                } else {
                    if (reorderedInPlace && !itemAccess.matches(upgradeItems.getStackInSlot(s), cur, false)) {
                        upgradeItems.setStackInSlot(s, cur);
                    }
                    itemAccess.recordMissing();
                }
            }
        }
        return changed;
    }

    private boolean applyMemoryCardModuleOrToolSlot(
            CompoundTag tag,
            com.sakurarina.sakuramemorial.item.SakuraMemoryCardItem.MemoryCardItemAccess itemAccess,
            HolderLookup.Provider registries) {
        if (machineType == SakuraMachineType.SAKURA_TIDEVEIL) {
            if (!tag.contains("TideveilRodSlot", Tag.TAG_COMPOUND) || catalystItems.getSlots() <= 0) {
                return false;
            }
            LargeStackItemHandler parsed = new LargeStackItemHandler(catalystItems.getSlots());
            parsed.deserializeNBT(registries, tag.getCompound("TideveilRodSlot"));
            ItemStack des = parsed.getStackInSlot(0);
            if (!des.isEmpty()) {
                des = des.copyWithCount(1);
                if (!catalystItems.isItemValid(0, des)) {
                    return false;
                }
            }
            return syncSingleManagedSlot(catalystItems, 0, des, true, itemAccess);
        }

        if (machineType.hasFunctionSlot() && tag.contains("FunctionSlot", Tag.TAG_COMPOUND)) {
            LargeStackItemHandler parsed = new LargeStackItemHandler(1);
            parsed.deserializeNBT(registries, tag.getCompound("FunctionSlot"));
            ItemStack des = parsed.getStackInSlot(0);
            if (!des.isEmpty()) {
                des = des.copyWithCount(1);
                if (!machineType.isFunctionItemAllowed(des)) {
                    return false;
                }
            }
            boolean isToolSlot = (machineType == SakuraMachineType.SAKURA_STARBREAKER);
            return syncSingleManagedSlot(functionSlot, 0, des, isToolSlot, itemAccess);
        }

        return false;
    }

    private static boolean syncSingleManagedSlot(
            ItemStackHandler handler,
            int slot,
            ItemStack desired,
            boolean allowDamageVariance,
            com.sakurarina.sakuramemorial.item.SakuraMemoryCardItem.MemoryCardItemAccess itemAccess) {
        ItemStack cur = handler.getStackInSlot(slot);
        if (itemAccess.matches(cur, desired, allowDamageVariance)) {
            return false;
        }
        if (desired.isEmpty()) {
            ItemStack old = cur.copy();
            handler.setStackInSlot(slot, ItemStack.EMPTY);
            itemAccess.refund(old);
            return true;
        }
        ItemStack acquired = itemAccess.acquire(desired, allowDamageVariance);
        if (!acquired.isEmpty()) {
            ItemStack old = cur.copy();
            handler.setStackInSlot(slot, acquired);
            if (!old.isEmpty()) {
                itemAccess.refund(old);
            }
            return true;
        }
        itemAccess.recordMissing();
        return false;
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
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt,
            HolderLookup.Provider lookupProvider) {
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
     * Custom ItemStackHandler that bypasses Minecraft 1.21.1's ItemStack.CODEC
     * [1..99] count cap
     * by storing the true count in "RealCount" and serializing a count-1 template
     * in "Item".
     * Remains backwards-compatible with legacy NBT entries that lack the "Item"
     * sub-tag.
     */
    private static class LargeStackItemHandler extends ItemStackHandler {
        private final int fixedSize;

        LargeStackItemHandler(int size) {
            super(size);
            this.fixedSize = size;
        }

        @Override
        protected int getStackLimit(int slot, ItemStack stack) {
            if (ModItems.isPlaceholder(stack)) {
                return 1;
            }
            return super.getStackLimit(slot, stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            validateSlotIndex(slot);
            ItemStack existing = this.stacks.get(slot);
            if (ModItems.isPlaceholder(existing)) {
                return stack;
            }
            if (ModItems.isPlaceholder(stack)) {
                if (!existing.isEmpty()) {
                    return stack;
                }
                if (!isItemValid(slot, stack)) {
                    return stack;
                }
                if (!simulate) {
                    this.stacks.set(slot, stack.copyWithCount(1));
                    onContentsChanged(slot);
                }
                return stack.getCount() <= 1 ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - 1);
            }
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0) {
                return ItemStack.EMPTY;
            }
            validateSlotIndex(slot);
            ItemStack existing = this.stacks.get(slot);
            if (existing.isEmpty()) {
                return ItemStack.EMPTY;
            }
            int toExtract = Math.min(amount, existing.getCount());
            if (existing.getCount() <= toExtract) {
                if (!simulate) {
                    this.stacks.set(slot, ItemStack.EMPTY);
                    onContentsChanged(slot);
                    return existing;
                } else {
                    return existing.copy();
                }
            } else {
                if (!simulate) {
                    this.stacks.set(slot, existing.copyWithCount(existing.getCount() - toExtract));
                    onContentsChanged(slot);
                }
                return existing.copyWithCount(toExtract);
            }
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            if (ModItems.isPlaceholder(stack) && stack.getCount() > 1) {
                super.setStackInSlot(slot, stack.copyWithCount(1));
                return;
            }
            super.setStackInSlot(slot, stack);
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

    private final class DreamweaverMeStorage implements MEStorage {
        private final boolean allowInput;
        private final boolean allowOutput;

        DreamweaverMeStorage(boolean allowInput, boolean allowOutput) {
            this.allowInput = allowInput;
            this.allowOutput = allowOutput;
        }

        @Override
        public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (!allowInput || what == null || amount <= 0L) {
                return 0L;
            }
            if (what instanceof AEItemKey itemKey) {
                boolean simulate = (mode == Actionable.SIMULATE);
                long remaining = amount;
                int inCount = inputItems.getSlots();
                // Pass 1: merge into existing matching slots
                for (int slot = 0; slot < inCount && remaining > 0L; slot++) {
                    ItemStack existing = inputItems.getStackInSlot(slot);
                    if (!existing.isEmpty() && itemKey.matches(existing)) {
                        int tryAmt = (int) Math.min(Integer.MAX_VALUE, remaining);
                        ItemStack rem = inputOnlyItemHandler.insertItem(slot, itemKey.toStack(tryAmt), simulate);
                        int inserted = tryAmt - rem.getCount();
                        if (inserted > 0) {
                            remaining -= inserted;
                        }
                    }
                }
                // Pass 2: place into empty slots
                for (int slot = 0; slot < inCount && remaining > 0L; slot++) {
                    if (inputItems.getStackInSlot(slot).isEmpty()) {
                        int tryAmt = (int) Math.min(Integer.MAX_VALUE, remaining);
                        ItemStack rem = inputOnlyItemHandler.insertItem(slot, itemKey.toStack(tryAmt), simulate);
                        int inserted = tryAmt - rem.getCount();
                        if (inserted > 0) {
                            remaining -= inserted;
                        }
                    }
                }
                return amount - remaining;
            }
            if (inputGenericKeys != null && DistinctGenericKeyInv.isAllowedGenericKey(what)) {
                return inputGenericKeys.insert(what, amount, mode, source);
            }
            return 0L;
        }

        @Override
        public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
            if (!allowOutput || what == null || amount <= 0L) {
                return 0L;
            }
            if (what instanceof AEItemKey itemKey) {
                boolean simulate = (mode == Actionable.SIMULATE);
                long remaining = amount;
                int inCount = inputItems.getSlots();
                int outCount = outputItems.getSlots();
                for (int slot = 0; slot < outCount && remaining > 0L; slot++) {
                    ItemStack existing = outputItems.getStackInSlot(slot);
                    if (!existing.isEmpty() && itemKey.matches(existing)) {
                        int tryAmt = (int) Math.min(Integer.MAX_VALUE, remaining);
                        ItemStack extracted = outputOnlyItemHandler.extractItem(inCount + slot, tryAmt, simulate);
                        if (!extracted.isEmpty()) {
                            remaining -= extracted.getCount();
                        }
                    }
                }
                return amount - remaining;
            }
            if (outputGenericKeys != null && DistinctGenericKeyInv.isAllowedGenericKey(what)) {
                int slot = outputGenericKeys.findSlot(what);
                if (slot < 0) {
                    return 0L;
                }
                return outputGenericKeys.extract(slot, what, amount, mode);
            }
            return 0L;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            if (allowInput) {
                for (int slot = 0; slot < inputItems.getSlots(); slot++) {
                    ItemStack st = inputItems.getStackInSlot(slot);
                    if (!st.isEmpty() && !ModItems.isPlaceholder(st)) {
                        AEItemKey key = AEItemKey.of(st);
                        if (key != null) {
                            out.add(key, st.getCount());
                        }
                    }
                }
                if (inputGenericKeys != null) {
                    for (int slot = 0; slot < inputGenericKeys.size(); slot++) {
                        AEKey key = inputGenericKeys.getKey(slot);
                        long amt = inputGenericKeys.getAmount(slot);
                        if (key != null && amt > 0L) {
                            out.add(key, amt);
                        }
                    }
                }
            }
            if (allowOutput) {
                for (int slot = 0; slot < outputItems.getSlots(); slot++) {
                    ItemStack st = outputItems.getStackInSlot(slot);
                    if (!st.isEmpty() && !ModItems.isPlaceholder(st)) {
                        AEItemKey key = AEItemKey.of(st);
                        if (key != null) {
                            out.add(key, st.getCount());
                        }
                    }
                }
                if (outputGenericKeys != null) {
                    for (int slot = 0; slot < outputGenericKeys.size(); slot++) {
                        AEKey key = outputGenericKeys.getKey(slot);
                        long amt = outputGenericKeys.getAmount(slot);
                        if (key != null && amt > 0L) {
                            out.add(key, amt);
                        }
                    }
                }
            }
        }

        @Override
        public Component getDescription() {
            return getBlockState().getBlock().getName();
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
            if (ModItems.isPlaceholder(stack)) {
                return stack;
            }
            if (allowInput && slot < inCount) {
                if (ModItems.isPlaceholder(inputItems.getStackInSlot(slot))) {
                    return stack;
                }
                if (machineType == SakuraMachineType.SAKURA_GALVANIZER && !isChargeableAndNotFull(stack)) {
                    return stack;
                }
                if (machineType == SakuraMachineType.SAKURA_MIXER) {
                    if (slot == SakuraMixerRecipeHelper.REAGENT_SLOT) {
                        if (!isMixerReagentValidForSlot(stack)) {
                            return stack;
                        }
                        return inputItems.insertItem(slot, stack, simulate);
                    }
                    if (autoBalance) {
                        return insertMixerBottleBalanced(stack, simulate);
                    }
                    return inputItems.insertItem(slot, stack, simulate);
                }
                ItemStack rem = inputItems.insertItem(slot, stack, simulate);
                if (!simulate && machineType.supportsInputGridAutoBalance() && autoBalance
                        && rem.getCount() < stack.getCount()) {
                    rebalanceCalcinerInputSlots();
                }
                return rem;
            }
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (machineType == SakuraMachineType.SAKURA_GALVANIZER) {
                if (allowOutput && slot < inCount) {
                    ItemStack st = inputItems.getStackInSlot(slot);
                    if (!ModItems.isPlaceholder(st) && isChargeableAndFull(st)) {
                        return inputItems.extractItem(slot, amount, simulate);
                    }
                }
                return ItemStack.EMPTY;
            }
            if (allowOutput && slot >= inCount) {
                ItemStack st = outputItems.getStackInSlot(slot - inCount);
                if (ModItems.isPlaceholder(st)) {
                    return ItemStack.EMPTY;
                }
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
            if (ModItems.isPlaceholder(stack)) {
                return false;
            }
            if (!allowInput || slot >= inCount) {
                return false;
            }
            if (ModItems.isPlaceholder(inputItems.getStackInSlot(slot))) {
                return false;
            }
            if (machineType == SakuraMachineType.SAKURA_GALVANIZER) {
                return isChargeableAndNotFull(stack);
            }
            if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                return com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedSolidFuel(stack);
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
            if (machineType.hasCoolantTank()) {
                return 2;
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
            if (machineType.hasCoolantTank()) {
                return switch (tank) {
                    case 0 -> inputFluidTank.getFluid();
                    case 1 -> inputFluidTank2.getFluid();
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
                if (tank == 0) {
                    return com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedFluidFuel(stack);
                }
                if (tank == 1) {
                    return com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedCoolant(stack);
                }
                return false;
            }
            if (machineType == SakuraMachineType.SAKURA_MIXER) {
                return tank == 0 && stack.getFluid() == net.minecraft.world.level.material.Fluids.WATER;
            }
            if (machineType.hasDualFluidTanks()) {
                if (tank == 0) {
                    return inputFluidTank2.isEmpty()
                            || !FluidStack.isSameFluidSameComponents(inputFluidTank2.getFluid(), stack);
                }
                if (tank == 1) {
                    return inputFluidTank.isEmpty()
                            || !FluidStack.isSameFluidSameComponents(inputFluidTank.getFluid(), stack);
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
            if (machineType == SakuraMachineType.SAKURA_GENERATOR) {
                if (com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedFluidFuel(resource)) {
                    return inputFluidTank.fill(resource, action);
                }
                if (com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper.isAllowedCoolant(resource)) {
                    return inputFluidTank2.fill(resource, action);
                }
                return 0;
            }
            if (machineType == SakuraMachineType.SAKURA_MIXER
                    && resource.getFluid() != net.minecraft.world.level.material.Fluids.WATER) {
                return 0;
            }
            if (machineType.hasDualFluidTanks()) {
                // Anti-duplicate: route strictly to matching tank if already present, never
                // duplicate across Tank 1 & 2
                if (!inputFluidTank.isEmpty()
                        && FluidStack.isSameFluidSameComponents(inputFluidTank.getFluid(), resource)) {
                    return inputFluidTank.fill(resource, action);
                }
                if (!inputFluidTank2.isEmpty()
                        && FluidStack.isSameFluidSameComponents(inputFluidTank2.getFluid(), resource)) {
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

    public static final int FE_PER_AE = 2;

    private class ForgeEnergyBridge implements IEnergyStorage {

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
                storedEnergy = Math.min(maxEnergy,
                        MachineUpgradeStats.saturatedAdd(storedEnergy, acceptedFe / FE_PER_AE));
                setChanged();
                wakeTicking();
            }
            return acceptedFe;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            if (machineType == SakuraMachineType.SAKURA_GENERATOR && toExtract > 0 && storedEnergy > 0L) {
                long maxRateFe = MachineUpgradeStats.saturatedMultiply(
                        Math.max(upgradeStats.maxEnergyIo(), Math.max(100L, genCurrentTotalAePerTick)), FE_PER_AE);
                long availFe = Math.min(Integer.MAX_VALUE,
                        MachineUpgradeStats.saturatedMultiply(storedEnergy, FE_PER_AE));
                int extractedFe = (int) Math.min(toExtract, Math.min(availFe, maxRateFe));
                extractedFe -= (extractedFe % FE_PER_AE);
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
