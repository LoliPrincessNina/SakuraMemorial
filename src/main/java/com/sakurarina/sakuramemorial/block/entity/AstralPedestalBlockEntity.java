package com.sakurarina.sakuramemorial.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * BlockEntity backing {@link com.sakurarina.sakuramemorial.block.AstralPedestalBlock}.
 * Stores up to 1 {@link ItemStack} and a persistent rotation toggle, plus client-side smooth
 * phase tracking so pausing rotation freezes the item cleanly in place without snapping.
 */
public class AstralPedestalBlockEntity extends BlockEntity {

    private ItemStack displayedItem = ItemStack.EMPTY;
    private boolean rotating = true;

    // Client-side smooth animation state (freeze-in-place when rotation is paused)
    private float clientAngleDeg = 0.0F;
    private float clientBobPhase = 0.0F;
    private double lastRenderTimeTicks = Double.NaN;

    private final IItemHandler itemHandler = new IItemHandler() {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? displayedItem : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != 0 || stack.isEmpty() || !displayedItem.isEmpty()) {
                return stack;
            }
            if (!simulate) {
                setDisplayedItem(stack.copyWithCount(1));
            }
            return stack.getCount() > 1 ? stack.copyWithCount(stack.getCount() - 1) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 0 || amount <= 0 || displayedItem.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack out = displayedItem.copy();
            if (!simulate) {
                removeDisplayedItem();
            }
            return out;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && !stack.isEmpty();
        }
    };

    public AstralPedestalBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.ASTRAL_PEDESTAL.get(), pos, blockState);
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    public boolean isEmpty() {
        return displayedItem.isEmpty();
    }

    public ItemStack getDisplayedItem() {
        return displayedItem;
    }

    public void setDisplayedItem(ItemStack stack) {
        this.displayedItem = stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        syncAndNotify();
    }

    public ItemStack removeDisplayedItem() {
        ItemStack old = this.displayedItem;
        this.displayedItem = ItemStack.EMPTY;
        syncAndNotify();
        return old;
    }

    public boolean isRotating() {
        return rotating;
    }

    public boolean toggleRotating() {
        this.rotating = !this.rotating;
        syncAndNotify();
        return this.rotating;
    }

    public float updateAndGetClientAngle(double currentTimeTicks) {
        advanceClientClock(currentTimeTicks);
        return clientAngleDeg;
    }

    public float getClientBobOffset() {
        return (float) Math.sin(clientBobPhase) * 0.035F;
    }

    private void advanceClientClock(double currentTimeTicks) {
        if (Double.isNaN(lastRenderTimeTicks) || currentTimeTicks < lastRenderTimeTicks) {
            lastRenderTimeTicks = currentTimeTicks;
            return;
        }
        double dt = Math.min(20.0, currentTimeTicks - lastRenderTimeTicks);
        lastRenderTimeTicks = currentTimeTicks;
        if (rotating) {
            clientAngleDeg = (float) ((clientAngleDeg + dt * 2.2) % 360.0);
            clientBobPhase = (float) ((clientBobPhase + dt * 0.085) % (Math.PI * 2.0));
        }
    }

    private void syncAndNotify() {
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Rotating", rotating);
        if (!displayedItem.isEmpty()) {
            tag.put("Item", displayedItem.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.rotating = !tag.contains("Rotating") || tag.getBoolean("Rotating");
        if (tag.contains("Item")) {
            this.displayedItem = ItemStack.parseOptional(registries, tag.getCompound("Item"));
        } else {
            this.displayedItem = ItemStack.EMPTY;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
        loadAdditional(pkt.getTag(), lookupProvider);
    }
}
