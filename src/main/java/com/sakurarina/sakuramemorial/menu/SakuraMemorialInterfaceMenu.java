package com.sakurarina.sakuramemorial.menu;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialInterfaceBlockEntity;
import com.sakurarina.sakuramemorial.network.SakuraInterfacePayloads;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Arrays;
import java.util.List;

/**
 * 36 config + 36 storage slot (9×4) menu for the Sakura Memorial Interface.
 * Synchronizes full GenericStack entries (including long amounts, fluids, chemicals, and SakuraMemorialKey)
 * via {@link SakuraInterfacePayloads.SyncInterfaceSlotsPayload}.
 */
public class SakuraMemorialInterfaceMenu extends AbstractContainerMenu {

    public static final int SLOT_COUNT = SakuraMemorialInterfaceBlockEntity.SLOT_COUNT;
    public static final int COLS = 9;
    public static final int TOTAL_PAIR_ROWS = SLOT_COUNT / COLS; // 4 paired rows (9x4 = 36)
    public static final int DEFAULT_VISIBLE_ROWS = 2; // 2 paired rows per page => exact 2 pages
    public static final int PAIRS_PER_PAGE = COLS * DEFAULT_VISIBLE_ROWS; // 18
    public static final int PAGE_COUNT = (SLOT_COUNT + PAIRS_PER_PAGE - 1) / PAIRS_PER_PAGE; // 2
    public static final int GUI_WIDTH = 176;
    public static final int GUI_HEIGHT = 226;
    public static final int GRID_X = 8;
    public static final int ROW_START_Y = 30;
    public static final int ROW_PITCH = 48;
    public static final int COG_OFFSET_Y = 0;
    public static final int CONFIG_OFFSET_Y = 10;
    public static final int STORAGE_OFFSET_Y = 28;
    public static final int PLAYER_INV_X = 8;
    public static final int PLAYER_INV_Y = 144;
    public static final int HOTBAR_Y = 202;

    private final SakuraMemorialInterfaceBlockEntity blockEntity;
    private final Player player;
    private final ContainerLevelAccess access;
    private final ContainerData data;

    private final GenericStack[] clientConfigSlots = new GenericStack[SLOT_COUNT];
    private final GenericStack[] clientStorageSlots = new GenericStack[SLOT_COUNT];
    private int lastSyncedCounter = -1;

    public SakuraMemorialInterfaceMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData.readBlockPos()));
    }

    public SakuraMemorialInterfaceMenu(
            int containerId,
            Inventory playerInventory,
            SakuraMemorialInterfaceBlockEntity blockEntity
    ) {
        super(ModMenus.SAKURA_MEMORIAL_INTERFACE.get(), containerId);
        this.blockEntity = blockEntity;
        this.player = playerInventory.player;
        this.access = blockEntity != null && blockEntity.getLevel() != null
                ? ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos())
                : ContainerLevelAccess.NULL;
        this.data = blockEntity != null ? blockEntity.data : new SimpleContainerData(5);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, PLAYER_INV_X + col * 18, PLAYER_INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, PLAYER_INV_X + col * 18, HOTBAR_Y));
        }

        addDataSlots(this.data);
    }

    private static SakuraMemorialInterfaceBlockEntity resolveBlockEntity(Inventory inv, BlockPos pos) {
        BlockEntity be = inv.player.level().getBlockEntity(pos);
        return be instanceof SakuraMemorialInterfaceBlockEntity iface ? iface : null;
    }

    public SakuraMemorialInterfaceBlockEntity getBlockEntity() {
        return blockEntity;
    }

    public boolean isOnline() {
        return data.get(0) != 0;
    }

    public boolean isCpuPriorityReturn() {
        return data.get(1) != 0;
    }

    public boolean isAutoReturnExcess() {
        return data.get(2) != 0;
    }

    public int getPriority() {
        return ((data.get(4) & 0xFFFF) << 16) | (data.get(3) & 0xFFFF);
    }

    public GenericStack getConfigSlot(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return null;
        }
        return (blockEntity != null && !player.level().isClientSide)
                ? blockEntity.getConfigSlot(slot)
                : clientConfigSlots[slot];
    }

    public GenericStack getStorageSlot(int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return null;
        }
        return (blockEntity != null && !player.level().isClientSide)
                ? blockEntity.getStorageSlot(slot)
                : clientStorageSlots[slot];
    }

    public void applyClientSync(List<GenericStack> cfg, List<GenericStack> st) {
        for (int i = 0; i < SLOT_COUNT; i++) {
            clientConfigSlots[i] = i < cfg.size() ? cfg.get(i) : null;
            clientStorageSlots[i] = i < st.size() ? st.get(i) : null;
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (blockEntity != null && player instanceof ServerPlayer sp) {
            int counter = blockEntity.getSyncCounter();
            if (counter != lastSyncedCounter) {
                lastSyncedCounter = counter;
                PacketDistributor.sendToPlayer(sp, new SakuraInterfacePayloads.SyncInterfaceSlotsPayload(
                        containerId,
                        Arrays.asList(blockEntity.copyConfigSlots()),
                        Arrays.asList(blockEntity.copyStorageSlots())
                ));
            }
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (blockEntity == null || player.level().isClientSide) {
            return false;
        }
        return switch (id) {
            case 0 -> {
                blockEntity.toggleCpuPriorityReturn();
                yield true;
            }
            case 1 -> {
                blockEntity.toggleAutoReturnExcess();
                yield true;
            }
            default -> false;
        };
    }

    public void handleInterfaceSlotClick(ServerPlayer sp, int slot, boolean isConfig, int button, boolean shift) {
        if (blockEntity == null || slot < 0 || slot >= SLOT_COUNT) {
            return;
        }
        ItemStack carried = getCarried();
        if (isConfig) {
            if (carried.isEmpty()) {
                blockEntity.setConfigSlot(slot, null);
                return;
            }
            if (button == 1) {
                GenericStack unwrapped = GenericStack.unwrapItemStack(carried);
                if (unwrapped != null && unwrapped.what() != null && unwrapped.amount() > 0L) {
                    blockEntity.setConfigSlot(slot, unwrapped);
                    return;
                }
                FluidStack contained = FluidUtil.getFluidContained(carried).orElse(FluidStack.EMPTY);
                if (!contained.isEmpty()) {
                    AEFluidKey fluidKey = AEFluidKey.of(contained);
                    if (fluidKey != null) {
                        blockEntity.setConfigSlot(slot, new GenericStack(fluidKey, Math.max(1L, contained.getAmount())));
                        return;
                    }
                }
                AEItemKey itemKey = AEItemKey.of(carried);
                if (itemKey != null) {
                    blockEntity.setConfigSlot(slot, new GenericStack(itemKey, 1L));
                }
                return;
            }
            if (button == 0) {
                GenericStack unwrapped = GenericStack.unwrapItemStack(carried);
                if (unwrapped != null && unwrapped.what() != null && unwrapped.amount() > 0L) {
                    blockEntity.setConfigSlot(slot, unwrapped);
                    return;
                }
                AEItemKey itemKey = AEItemKey.of(carried);
                if (itemKey != null) {
                    blockEntity.setConfigSlot(slot, new GenericStack(itemKey, Math.max(1L, carried.getCount())));
                }
            }
            return;
        }

        // Storage slot (real inventory interaction)
        GenericStack cur = blockEntity.getStorageSlot(slot);
        if (shift) {
            if (cur != null && cur.what() instanceof AEItemKey itemKey && cur.amount() > 0L) {
                int maxPull = (int) Math.min(itemKey.getMaxStackSize(), cur.amount());
                ItemStack toGive = itemKey.toStack(maxPull);
                int before = toGive.getCount();
                sp.getInventory().add(toGive);
                int moved = before - toGive.getCount();
                if (moved > 0) {
                    long left = cur.amount() - moved;
                    blockEntity.setStorageSlot(slot, left <= 0L ? null : new GenericStack(itemKey, left));
                    sp.getInventory().setChanged();
                    broadcastChanges();
                }
            }
            return;
        }

        if (carried.isEmpty()) {
            if (cur != null && cur.what() instanceof AEItemKey itemKey && cur.amount() > 0L) {
                int maxStack = Math.max(1, itemKey.getMaxStackSize());
                long avail = Math.min(maxStack, cur.amount());
                long take = button == 1 ? Math.max(1L, (avail + 1L) / 2L) : avail;
                if (take > 0L) {
                    setCarried(itemKey.toStack((int) take));
                    long left = cur.amount() - take;
                    blockEntity.setStorageSlot(slot, left <= 0L ? null : new GenericStack(itemKey, left));
                    broadcastChanges();
                }
            }
            return;
        }

        // Carried item is non-empty
        AEItemKey carriedKey = AEItemKey.of(carried);
        if (carriedKey == null) {
            return;
        }
        GenericStack cfg = blockEntity.getConfigSlot(slot);
        if (cur == null) {
            if (cfg != null && !cfg.what().equals(carriedKey)) {
                return;
            }
            int put = button == 1 ? 1 : carried.getCount();
            if (put > 0) {
                blockEntity.setStorageSlot(slot, new GenericStack(carriedKey, put));
                carried.shrink(put);
                setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
                broadcastChanges();
            }
        } else if (cur.what().equals(carriedKey)) {
            int want = button == 1 ? 1 : carried.getCount();
            long space = SakuraMemorialInterfaceBlockEntity.MAX_SLOT_AMOUNT - cur.amount();
            long put = Math.min(want, Math.max(0L, space));
            if (put > 0L) {
                blockEntity.setStorageSlot(slot, new GenericStack(carriedKey, cur.amount() + put));
                carried.shrink((int) put);
                setCarried(carried.isEmpty() ? ItemStack.EMPTY : carried);
                broadcastChanges();
            }
        } else if (button == 0 && cur.what() instanceof AEItemKey curKey
                && cur.amount() > 0L && cur.amount() <= curKey.getMaxStackSize()
                && (cfg == null || cfg.what().equals(carriedKey))) {
            // Safe swap when existing storage stack fits in a single cursor stack
            ItemStack oldStack = curKey.toStack((int) cur.amount());
            blockEntity.setStorageSlot(slot, new GenericStack(carriedKey, carried.getCount()));
            setCarried(oldStack);
            broadcastChanges();
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (blockEntity == null || player.level().isClientSide || index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        AEKey key = AEItemKey.of(stack);
        if (key == null) {
            return ItemStack.EMPTY;
        }
        long inserted = blockEntity.insertExternal(key, stack.getCount(), Actionable.MODULATE);
        if (inserted > 0L) {
            int take = (int) Math.min(stack.getCount(), inserted);
            stack.shrink(take);
            slot.setChanged();
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, ModBlocks.SAKURA_MEMORIAL_INTERFACE.get());
    }
}
