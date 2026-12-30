package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.networking.GridFlags;
import appeng.api.networking.GridHelper;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.IInWorldGridNodeHost;
import appeng.api.networking.IManagedGridNode;
import appeng.api.util.AECableType;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import com.sakurarina.sakuramemorial.block.BuddingSakuraCrystalBlock;
import com.sakurarina.sakuramemorial.block.ChronoWatchAcceleratorBlock;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.machine.MachineUpgradeStats;
import com.sakurarina.sakuramemorial.menu.ChronoWatchAcceleratorMenu;
import com.sakurarina.sakuramemorial.recipe.CrystalGrowthRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BambooSaplingBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CaveVinesBlock;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FungusBlock;
import net.minecraft.world.level.block.GrassBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.MossBlock;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.NyliumBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * Advanced AoE AE2 growth accelerator with anti-lag multi-stage pulsing.
 * <ul>
 *   <li>Capacity Cards (Sakura..Genesis) -> radius 2..8 (5x5x5..17x17x17; base 1 = 3x3x3).</li>
 *   <li>Acceleration Cards (Sakura..Genesis) -> pulse interval 20t..5t &amp; 1..32 stages per target.</li>
 *   <li>Energy Cards (Sakura..Genesis) -> AE discount up to 75%.</li>
 * </ul>
 */
public class ChronoWatchAcceleratorBlockEntity extends BlockEntity
        implements IInWorldGridNodeHost, InternalInventoryHost, MenuProvider {

    public static final int UPGRADE_SLOTS = 4;
    private static final double IDLE_POWER = 12.0;
    private static final double BASE_COST_PER_BLOCK = 24.0;
    private static final int MAX_TARGETS_PER_PULSE = 256;

    private static final int[] INTERVAL_BY_TIER = {15, 12, 10, 8, 6, 5, 5};
    private static final int[] STAGES_BY_TIER = {2, 3, 4, 6, 10, 16, 32};
    private static final double[] DISCOUNT_BY_TIER = {0.85, 0.72, 0.60, 0.50, 0.40, 0.32, 0.25};

    @Nullable
    private static volatile Set<ResourceLocation> cachedBuddingIds = null;

    private static final IGridNodeListener<ChronoWatchAcceleratorBlockEntity> NODE_LISTENER =
            new IGridNodeListener<>() {
                @Override
                public void onSaveChanges(ChronoWatchAcceleratorBlockEntity host, IGridNode node) {
                    host.setChanged();
                }

                @Override
                public void onStateChanged(ChronoWatchAcceleratorBlockEntity host, IGridNode node, State state) {
                    host.updateOnlineState();
                }

                @Override
                public void onGridChanged(ChronoWatchAcceleratorBlockEntity host, IGridNode node) {
                    host.updateOnlineState();
                }

                @Override
                public void onInWorldConnectionChanged(ChronoWatchAcceleratorBlockEntity host, IGridNode node) {
                    host.updateOnlineState();
                }
            };

    private final IManagedGridNode mainNode;
    private final AppEngInternalInventory upgradeInv = new AppEngInternalInventory(this, UPGRADE_SLOTS, 1);

    private int redstoneMode = 0; // 0=ALWAYS, 1=WITH_SIGNAL, 2=WITHOUT_SIGNAL
    private boolean showParticles = true;
    private int scanCursor = 0;

    private int radius = 1;
    private int intervalTicks = 20;
    private int stagesPerPulse = 1;
    private double energyDiscount = 1.0;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> isNetworkOnline() ? 1 : 0;
                case 1 -> radius;
                case 2 -> intervalTicks;
                case 3 -> stagesPerPulse;
                case 4 -> (int) Math.round((1.0 - energyDiscount) * 100.0);
                case 5 -> redstoneMode;
                case 6 -> showParticles ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 5 -> redstoneMode = Math.floorMod(value, 3);
                case 6 -> showParticles = value != 0;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return 7;
        }
    };

    public ChronoWatchAcceleratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHRONO_WATCH_ACCELERATOR.get(), pos, state);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(IDLE_POWER)
                .setExposedOnSides(EnumSet.allOf(Direction.class))
                .setVisualRepresentation(ModBlocks.CHRONO_WATCH_ACCELERATOR.get())
                .setInWorldNode(true);
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public AppEngInternalInventory getUpgradeInventory() {
        return upgradeInv;
    }

    public void cycleRedstoneMode() {
        redstoneMode = (redstoneMode + 1) % 3;
        setChanged();
    }

    public void toggleParticles() {
        showParticles = !showParticles;
        setChanged();
    }

    public boolean isNetworkOnline() {
        return mainNode.isActive() && mainNode.isPowered();
    }

    private boolean passesRedstone() {
        if (level == null || redstoneMode == 0) return true;
        boolean sig = level.hasNeighborSignal(worldPosition);
        return redstoneMode == 1 ? sig : !sig;
    }

    private void recomputeUpgrades() {
        int capTier = -1;
        int accTier = -1;
        int engTier = -1;
        for (int i = 0; i < UPGRADE_SLOTS; i++) {
            ItemStack st = upgradeInv.getStackInSlot(i);
            if (st.isEmpty()) continue;
            Item item = st.getItem();
            capTier = Math.max(capTier, capacityTierOf(item));
            accTier = Math.max(accTier, accelTierOf(item));
            engTier = Math.max(engTier, energyTierOf(item));
        }
        radius = capTier < 0 ? 1 : 2 + capTier;
        intervalTicks = accTier < 0 ? 20 : INTERVAL_BY_TIER[accTier];
        stagesPerPulse = accTier < 0 ? 1 : STAGES_BY_TIER[accTier];
        energyDiscount = engTier < 0 ? 1.0 : DISCOUNT_BY_TIER[engTier];
    }

    private static int capacityTierOf(Item item) {
        if (item == ModItems.SAKURA_CAPACITY_CARD.get()) return 0;
        if (item == ModItems.GLACIAL_CAPACITY_CARD.get()) return 1;
        if (item == ModItems.ASTRAL_CAPACITY_CARD.get()) return 2;
        if (item == ModItems.MEMORIAL_CAPACITY_CARD.get()) return 3;
        if (item == ModItems.MIRACLE_CAPACITY_CARD.get()) return 4;
        if (item == ModItems.FATHOMLESS_CAPACITY_CARD.get()) return 5;
        if (item == ModItems.GENESIS_CAPACITY_CARD.get()) return 6;
        return -1;
    }

    private static int accelTierOf(Item item) {
        if (item == ModItems.SAKURA_ACCELERATION_CARD.get()) return 0;
        if (item == ModItems.GLACIAL_ACCELERATION_CARD.get()) return 1;
        if (item == ModItems.ASTRAL_ACCELERATION_CARD.get()) return 2;
        if (item == ModItems.MEMORIAL_ACCELERATION_CARD.get()) return 3;
        if (item == ModItems.MIRACLE_ACCELERATION_CARD.get()) return 4;
        if (item == ModItems.FATHOMLESS_ACCELERATION_CARD.get()) return 5;
        if (item == ModItems.GENESIS_ACCELERATION_CARD.get()) return 6;
        return -1;
    }

    private static int energyTierOf(Item item) {
        if (item == ModItems.SAKURA_ENERGY_CARD.get()) return 0;
        if (item == ModItems.GLACIAL_ENERGY_CARD.get()) return 1;
        if (item == ModItems.ASTRAL_ENERGY_CARD.get()) return 2;
        if (item == ModItems.MEMORIAL_ENERGY_CARD.get()) return 3;
        if (item == ModItems.MIRACLE_ENERGY_CARD.get()) return 4;
        if (item == ModItems.FATHOMLESS_ENERGY_CARD.get()) return 5;
        if (item == ModItems.GENESIS_ENERGY_CARD.get()) return 6;
        return -1;
    }

    public static boolean isValidUpgradeCard(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        return MachineUpgradeStats.isCapacityCard(item)
                || MachineUpgradeStats.isAccelerationCard(item)
                || MachineUpgradeStats.isEnergyCard(item);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ChronoWatchAcceleratorBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) return;
        long t = sl.getGameTime();
        if (t % 20L == 0L) {
            be.updateOnlineState();
        }
        if (t % be.intervalTicks == 0L && be.isNetworkOnline() && be.passesRedstone()) {
            be.runGrowthPulse(sl);
        }
    }

    private void updateOnlineState() {
        if (level == null || level.isClientSide) return;
        boolean online = isNetworkOnline();
        BlockState st = getBlockState();
        if (st.hasProperty(ChronoWatchAcceleratorBlock.ONLINE)
                && st.getValue(ChronoWatchAcceleratorBlock.ONLINE) != online) {
            level.setBlock(worldPosition, st.setValue(ChronoWatchAcceleratorBlock.ONLINE, online), 3);
        }
    }

    private void runGrowthPulse(ServerLevel sl) {
        IGrid grid = mainNode.getGrid();
        if (grid == null) return;
        var energy = grid.getEnergyService();
        double costPerBlock = BASE_COST_PER_BLOCK * energyDiscount;

        int r = this.radius;
        int side = r * 2 + 1;
        int totalVolume = side * side * side;
        int start = Math.floorMod(scanCursor, totalVolume);
        int accelerated = 0;
        int scanned = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        while (scanned < totalVolume && accelerated < MAX_TARGETS_PER_PULSE) {
            int idx = (start + scanned) % totalVolume;
            scanned++;
            int dx = (idx % side) - r;
            int dy = ((idx / side) % side) - r;
            int dz = (idx / (side * side)) - r;
            if (dx == 0 && dy == 0 && dz == 0) continue;

            cursor.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
            if (!sl.isLoaded(cursor)) continue;
            BlockState state = sl.getBlockState(cursor);
            if (!isAcceleratableTarget(state)) continue;

            double extracted = energy.extractAEPower(costPerBlock, Actionable.SIMULATE, PowerMultiplier.CONFIG);
            if (extracted < costPerBlock - 0.5) {
                break;
            }
            energy.extractAEPower(costPerBlock, Actionable.MODULATE, PowerMultiplier.CONFIG);

            BlockState cur = state;
            for (int s = 0; s < stagesPerPulse; s++) {
                if (cur.getBlock() instanceof CropBlock crop && crop.isMaxAge(cur)) {
                    break;
                }
                cur.randomTick(sl, cursor, sl.random);
                BlockState after = sl.getBlockState(cursor);
                if (after.isAir()) break;
                cur = after;
                if (!cur.isRandomlyTicking() && !isBuddingBlock(cur)) {
                    break;
                }
            }
            accelerated++;
            if (showParticles && accelerated <= 12) {
                sl.sendParticles(ParticleTypes.END_ROD,
                        cursor.getX() + 0.5, cursor.getY() + 0.65, cursor.getZ() + 0.5,
                        1, 0.25, 0.25, 0.25, 0.01);
            }
        }
        scanCursor = (start + scanned) % totalVolume;
    }

    private static Set<ResourceLocation> getBuddingIds() {
        Set<ResourceLocation> local = cachedBuddingIds;
        if (local == null) {
            Set<ResourceLocation> set = new HashSet<>();
            for (var fam : CrystalGrowthRegistry.getAllFamilies()) {
                set.addAll(fam.buddingBlocks());
            }
            local = set;
            cachedBuddingIds = local;
        }
        return local;
    }

    private static boolean isBuddingBlock(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof BuddingSakuraCrystalBlock || state.is(Tags.Blocks.BUDDING_BLOCKS)) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(b);
        return getBuddingIds().contains(id) || id.getPath().contains("budding");
    }

    private static boolean isAcceleratableTarget(BlockState state) {
        if (state.isAir()) return false;
        if (isBuddingBlock(state)) return true;
        if (!state.isRandomlyTicking()) return false;
        Block b = state.getBlock();
        if (b instanceof CropBlock crop) return !crop.isMaxAge(state);
        if (b instanceof SaplingBlock || b instanceof StemBlock || b instanceof SweetBerryBushBlock
                || b instanceof CaveVinesBlock || b instanceof CocoaBlock || b instanceof NetherWartBlock
                || b instanceof SugarCaneBlock || b instanceof CactusBlock || b instanceof BambooStalkBlock
                || b instanceof BambooSaplingBlock || b instanceof GrowingPlantHeadBlock
                || b instanceof ChorusFlowerBlock || b instanceof FungusBlock || b instanceof MushroomBlock) {
            return true;
        }
        return b instanceof BonemealableBlock
                && !(b instanceof GrassBlock)
                && !(b instanceof MossBlock)
                && !(b instanceof NyliumBlock);
    }

    // ==================== Inventory, Lifecycle & Menu ====================

    @Override
    public void saveChangedInventory(AppEngInternalInventory inv) {
        recomputeUpgrades();
        setChanged();
    }

    @Override
    public void onChangeInventory(AppEngInternalInventory inv, int slot) {
        recomputeUpgrades();
        setChanged();
    }

    @Override
    public boolean isClientSide() {
        return level != null && level.isClientSide;
    }

    public void dropContents() {
        if (level == null || level.isClientSide) return;
        SimpleContainer c = new SimpleContainer(UPGRADE_SLOTS);
        for (int i = 0; i < UPGRADE_SLOTS; i++) {
            c.setItem(i, upgradeInv.getStackInSlot(i));
        }
        Containers.dropContents(level, worldPosition, c);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        recomputeUpgrades();
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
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
    public Component getDisplayName() {
        return ModBlocks.CHRONO_WATCH_ACCELERATOR.get().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new ChronoWatchAcceleratorMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        upgradeInv.writeToNBT(tag, "Upgrades", registries);
        tag.putInt("RedstoneMode", redstoneMode);
        tag.putBoolean("ShowParticles", showParticles);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        upgradeInv.readFromNBT(tag, "Upgrades", registries);
        redstoneMode = tag.getInt("RedstoneMode");
        showParticles = !tag.contains("ShowParticles") || tag.getBoolean("ShowParticles");
        recomputeUpgrades();
    }
}
