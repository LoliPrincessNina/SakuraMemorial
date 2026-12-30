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
import appeng.api.networking.security.IActionSource;
import appeng.api.util.AECableType;
import com.sakurarina.sakuramemorial.block.FourSuitCelestialAnchorBlock;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.menu.FourSuitCelestialAnchorMenu;
import com.sakurarina.sakuramemorial.util.WonderlandCelestialAction;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * ME-connected Four-Suit Celestial Anchor.
 * <ul>
 *   <li>4 suit slots (♥, ♠, ♦, ♣) + automatic fallback extraction from connected ME Network.</li>
 *   <li>One-time differentiated suit + AE cost to switch Time/Weather or to engage a Lock.</li>
 *   <li>While locked, ONLY continuous AE/t upkeep is drained (no periodic item consumption).</li>
 * </ul>
 */
public class FourSuitCelestialAnchorBlockEntity extends BlockEntity implements IInWorldGridNodeHost, MenuProvider {

    private static final double IDLE_POWER = 4.0;

    private static final IGridNodeListener<FourSuitCelestialAnchorBlockEntity> NODE_LISTENER =
            new IGridNodeListener<>() {
                @Override
                public void onSaveChanges(FourSuitCelestialAnchorBlockEntity host, IGridNode node) {
                    host.setChanged();
                }

                @Override
                public void onStateChanged(FourSuitCelestialAnchorBlockEntity host, IGridNode node, State state) {
                    host.updateBlockState();
                }

                @Override
                public void onGridChanged(FourSuitCelestialAnchorBlockEntity host, IGridNode node) {
                    host.updateBlockState();
                }

                @Override
                public void onInWorldConnectionChanged(FourSuitCelestialAnchorBlockEntity host, IGridNode node) {
                    host.updateBlockState();
                }
            };

    private final IManagedGridNode mainNode;
    private final IActionSource actionSource;
    private final ItemStackHandler suitInv = new ItemStackHandler(4) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot >= 0 && slot < 4 && stack.is(WonderlandCelestialAction.getSuitItem(slot));
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private int selectedTimeIdx = 1; // Noon
    private int selectedWeatherIdx = 0; // Clear
    private boolean timeLocked = false;
    private boolean weatherLocked = false;

    public final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> isNetworkOnline() ? 1 : 0;
                case 1 -> selectedTimeIdx;
                case 2 -> selectedWeatherIdx;
                case 3 -> timeLocked ? 1 : 0;
                case 4 -> weatherLocked ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 1 -> selectedTimeIdx = value;
                case 2 -> selectedWeatherIdx = value;
                case 3 -> timeLocked = value != 0;
                case 4 -> weatherLocked = value != 0;
                default -> {}
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public FourSuitCelestialAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FOUR_SUIT_CELESTIAL_ANCHOR.get(), pos, state);
        this.mainNode = GridHelper.createManagedNode(this, NODE_LISTENER)
                .setFlags(GridFlags.REQUIRE_CHANNEL)
                .setIdlePowerUsage(IDLE_POWER)
                .setExposedOnSides(EnumSet.allOf(Direction.class))
                .setVisualRepresentation(ModBlocks.FOUR_SUIT_CELESTIAL_ANCHOR.get())
                .setInWorldNode(true);
        this.actionSource = IActionSource.ofMachine(() -> mainNode.getNode());
    }

    public IManagedGridNode getMainNode() {
        return mainNode;
    }

    public ItemStackHandler getSuitInventory() {
        return suitInv;
    }

    public boolean isNetworkOnline() {
        return mainNode.isActive() && mainNode.isPowered();
    }

    public void executeSwitch(Player player, WonderlandCelestialAction action) {
        if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) return;
        if (action.isTime && sl.dimensionType().hasFixedTime()) {
            sp.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.celestial_fixed_time").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null || !isNetworkOnline()) {
            sp.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.anchor_offline").withStyle(ChatFormatting.RED), true);
            return;
        }
        double simAe = grid.getEnergyService().extractAEPower(action.switchAe, Actionable.SIMULATE, PowerMultiplier.CONFIG);
        if (simAe < action.switchAe - 1.0) {
            sp.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.celestial_no_ae", (long) action.switchAe).withStyle(ChatFormatting.RED), true);
            return;
        }
        boolean paid = WonderlandCelestialAction.tryConsumeFromHandlerAndGrid(suitInv, grid, actionSource, action.switchSuitCounts());
        if (!paid) {
            sp.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.celestial_no_suits", action.formatCost(false)).withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        grid.getEnergyService().extractAEPower(action.switchAe, Actionable.MODULATE, PowerMultiplier.CONFIG);
        if (action.isTime) selectedTimeIdx = action.timeIndex();
        else selectedWeatherIdx = action.weatherIndex();
        action.applyToLevel(sl, true);
        sl.playSound(null, worldPosition,
                com.sakurarina.sakuramemorial.sound.ModSounds.CHRONO_WEATHER_CAST.get(), SoundSource.BLOCKS, 0.95F, 1.0F);
        sl.sendParticles(ParticleTypes.END_ROD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5, 20, 0.5, 0.5, 0.5, 0.06);
        sp.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.celestial_applied", Component.translatable(action.translationKey)).withStyle(ChatFormatting.AQUA), true);
        setChanged();
    }

    public void toggleLock(Player player, boolean forTime) {
        if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) return;
        boolean currentlyLocked = forTime ? timeLocked : weatherLocked;
        if (currentlyLocked) {
            if (forTime) timeLocked = false;
            else weatherLocked = false;
            updateBlockState();
            setChanged();
            sp.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.anchor_unlocked").withStyle(ChatFormatting.GRAY), true);
            return;
        }
        if (forTime && sl.dimensionType().hasFixedTime()) {
            sp.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.celestial_fixed_time").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        IGrid grid = mainNode.getGrid();
        if (grid == null || !isNetworkOnline()) {
            sp.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.anchor_offline").withStyle(ChatFormatting.RED), true);
            return;
        }
        WonderlandCelestialAction act = forTime
                ? WonderlandCelestialAction.byTimeIndex(selectedTimeIdx)
                : WonderlandCelestialAction.byWeatherIndex(selectedWeatherIdx);
        boolean paid = WonderlandCelestialAction.tryConsumeFromHandlerAndGrid(suitInv, grid, actionSource, act.lockSuitCounts());
        if (!paid) {
            sp.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.celestial_no_suits", act.formatCost(true)).withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        if (forTime) timeLocked = true;
        else weatherLocked = true;
        act.applyToLevel(sl, true);
        updateBlockState();
        setChanged();
        sl.playSound(null, worldPosition,
                com.sakurarina.sakuramemorial.sound.ModSounds.MACHINE_INTERACT.get(), SoundSource.BLOCKS, 0.95F, 1.0F);
        sp.displayClientMessage(Component.translatable("message.sakuramemorial.wonderland.anchor_locked",
                Component.translatable(act.translationKey)).withStyle(ChatFormatting.GOLD), true);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FourSuitCelestialAnchorBlockEntity be) {
        if (!(level instanceof ServerLevel sl)) return;
        long t = sl.getGameTime();
        if (t % 20L == 0L) {
            be.updateBlockState();
        }
        if (!be.isNetworkOnline() || (!be.timeLocked && !be.weatherLocked)) {
            return;
        }
        IGrid grid = be.mainNode.getGrid();
        if (grid == null) return;
        WonderlandCelestialAction tAct = WonderlandCelestialAction.byTimeIndex(be.selectedTimeIdx);
        WonderlandCelestialAction wAct = WonderlandCelestialAction.byWeatherIndex(be.selectedWeatherIdx);
        double upkeep = (be.timeLocked ? tAct.lockUpkeepAePerTick : 0.0)
                + (be.weatherLocked ? wAct.lockUpkeepAePerTick : 0.0);
        double sim = grid.getEnergyService().extractAEPower(upkeep, Actionable.SIMULATE, PowerMultiplier.CONFIG);
        if (sim < upkeep - 0.5) {
            return;
        }
        grid.getEnergyService().extractAEPower(upkeep, Actionable.MODULATE, PowerMultiplier.CONFIG);
        if (be.timeLocked && t % 4L == 0L) {
            tAct.applyToLevel(sl, t % 20L == 0L);
        }
        if (be.weatherLocked && t % 20L == 0L) {
            wAct.applyToLevel(sl, false);
        }
    }

    private void updateBlockState() {
        if (level == null || level.isClientSide) return;
        boolean online = isNetworkOnline();
        boolean locked = timeLocked || weatherLocked;
        BlockState st = getBlockState();
        if (st.hasProperty(FourSuitCelestialAnchorBlock.ONLINE)
                && (st.getValue(FourSuitCelestialAnchorBlock.ONLINE) != online
                || st.getValue(FourSuitCelestialAnchorBlock.LOCKED) != locked)) {
            level.setBlock(worldPosition, st
                    .setValue(FourSuitCelestialAnchorBlock.ONLINE, online)
                    .setValue(FourSuitCelestialAnchorBlock.LOCKED, locked), 3);
        }
    }

    public void dropContents() {
        if (level == null || level.isClientSide) return;
        SimpleContainer c = new SimpleContainer(4);
        for (int i = 0; i < 4; i++) c.setItem(i, suitInv.getStackInSlot(i));
        Containers.dropContents(level, worldPosition, c);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            mainNode.create(level, worldPosition);
            updateBlockState();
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
        return ModBlocks.FOUR_SUIT_CELESTIAL_ANCHOR.get().getName();
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new FourSuitCelestialAnchorMenu(containerId, playerInventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        mainNode.saveToNBT(tag);
        tag.put("Suits", suitInv.serializeNBT(registries));
        tag.putInt("TimeIdx", selectedTimeIdx);
        tag.putInt("WeatherIdx", selectedWeatherIdx);
        tag.putBoolean("TimeLocked", timeLocked);
        tag.putBoolean("WeatherLocked", weatherLocked);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        mainNode.loadFromNBT(tag);
        if (tag.contains("Suits")) suitInv.deserializeNBT(registries, tag.getCompound("Suits"));
        selectedTimeIdx = tag.getInt("TimeIdx");
        selectedWeatherIdx = tag.getInt("WeatherIdx");
        timeLocked = tag.getBoolean("TimeLocked");
        weatherLocked = tag.getBoolean("WeatherLocked");
    }
}
