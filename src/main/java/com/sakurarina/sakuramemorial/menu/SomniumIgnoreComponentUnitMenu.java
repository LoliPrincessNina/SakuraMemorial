package com.sakurarina.sakuramemorial.menu;

import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereUnitBlockEntity;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind;
import com.sakurarina.sakuramemorial.network.SyncSomniumIgnoreFilterPayload;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 54-slot (6x9) ghost item whitelist menu for the Somnium Planisphere Component-Ignore Unit.
 */
public class SomniumIgnoreComponentUnitMenu extends AbstractContainerMenu {

    public static final int GUI_WIDTH = 176;
    public static final int GUI_HEIGHT = 232;
    public static final int FILTER_X = 7;
    public static final int FILTER_Y = 24;
    public static final int PLAYER_INV_X = 7;
    public static final int PLAYER_INV_Y = 150;

    private final SomniumPlanisphereUnitBlockEntity blockEntity;
    private final Player viewer;
    private final ResourceLocation[] clientSlots = new ResourceLocation[SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS];
    private int syncTicker = 0;

    public SomniumIgnoreComponentUnitMenu(int containerId, Inventory playerInventory, FriendlyByteBuf extraData) {
        this(containerId, playerInventory, resolveBlockEntity(playerInventory, extraData));
    }

    public SomniumIgnoreComponentUnitMenu(int containerId, Inventory playerInventory, SomniumPlanisphereUnitBlockEntity blockEntity) {
        super(ModMenus.SOMNIUM_IGNORE_COMPONENT_UNIT.get(), containerId);
        this.blockEntity = blockEntity;
        this.viewer = playerInventory.player;

        // Player Inventory (27 + 9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        PLAYER_INV_X + col * 18 + 1, PLAYER_INV_Y + row * 18 + 1));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col,
                    PLAYER_INV_X + col * 18 + 1, PLAYER_INV_Y + 58 + 1));
        }

        if (viewer instanceof ServerPlayer sp) {
            forceSyncToPlayer(sp);
        }
    }

    private static SomniumPlanisphereUnitBlockEntity resolveBlockEntity(Inventory playerInventory, FriendlyByteBuf extraData) {
        var pos = extraData.readBlockPos();
        if (playerInventory.player.level().getBlockEntity(pos) instanceof SomniumPlanisphereUnitBlockEntity unit) {
            return unit;
        }
        throw new IllegalStateException("Expected SomniumPlanisphereUnitBlockEntity at " + pos);
    }

    public SomniumPlanisphereUnitBlockEntity getBlockEntity() {
        return blockEntity;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (viewer instanceof ServerPlayer sp) {
            if (syncTicker <= 0) {
                forceSyncToPlayer(sp);
                syncTicker = 10;
            } else {
                syncTicker--;
            }
        }
    }

    public void forceSyncToPlayer(ServerPlayer sp) {
        List<@Nullable ResourceLocation> list = new ArrayList<>(SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS);
        for (int i = 0; i < SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS; i++) {
            list.add(blockEntity.getIgnoreWhitelistSlot(i));
        }
        PacketDistributor.sendToPlayer(sp, new SyncSomniumIgnoreFilterPayload(this.containerId, list));
    }

    public void applyClientSync(List<@Nullable ResourceLocation> synced) {
        Arrays.fill(clientSlots, null);
        int n = Math.min(clientSlots.length, synced.size());
        for (int i = 0; i < n; i++) {
            clientSlots[i] = synced.get(i);
        }
    }

    @Nullable
    public ResourceLocation getSyncedSlotId(int slot) {
        if (slot < 0 || slot >= clientSlots.length) {
            return null;
        }
        return clientSlots[slot];
    }

    public ItemStack getSyncedSlotStack(int slot) {
        ResourceLocation id = getSyncedSlotId(slot);
        if (id == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item, 1);
    }

    public int getActiveFilterCount() {
        int count = 0;
        for (ResourceLocation rl : clientSlots) {
            if (rl != null) count++;
        }
        return count;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        // Shift-click an item from player inventory to add its Item ID to the first empty whitelist slot
        if (index >= 0 && index < this.slots.size()) {
            Slot slot = this.slots.get(index);
            if (slot != null && slot.hasItem()) {
                ItemStack stack = slot.getItem();
                if (!player.level().isClientSide
                        && SomniumPlanisphereUnitBlockEntity.isAllowedIgnoreWhitelistItem(stack.getItem())) {
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    int firstEmpty = -1;
                    for (int i = 0; i < SomniumPlanisphereUnitBlockEntity.IGNORE_WHITELIST_SLOTS; i++) {
                        ResourceLocation cur = blockEntity.getIgnoreWhitelistSlot(i);
                        if (id.equals(cur)) {
                            return ItemStack.EMPTY;
                        }
                        if (cur == null && firstEmpty < 0) {
                            firstEmpty = i;
                        }
                    }
                    if (firstEmpty >= 0) {
                        blockEntity.setIgnoreWhitelistSlot(firstEmpty, id);
                        if (player instanceof ServerPlayer sp) {
                            forceSyncToPlayer(sp);
                        }
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        if (blockEntity.isRemoved() || blockEntity.getUnitKind() != SomniumPlanisphereUnitKind.IGNORE_COMPONENT) {
            return false;
        }
        var pos = blockEntity.getBlockPos();
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
}
