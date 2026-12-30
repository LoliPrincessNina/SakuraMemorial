package com.sakurarina.sakuramemorial.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * BlockEntity storing Author Fumo spin toggle, custom name, and client-side smooth spin/bounce state.
 */
public class AuthorFumoBlockEntity extends BlockEntity implements Nameable {

    public static final float SPIN_DEGREES_PER_TICK = 6.0F;
    private static final int BOUNCE_DURATION = 10;

    @Nullable
    private Component customName;
    private boolean spinning = false;
    private float yRot = 0.0F;
    private float prevYRot = 0.0F;
    private int bounceTicks = 0;

    public AuthorFumoBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AUTHOR_FUMO.get(), pos, state);
    }

    public boolean isSpinning() {
        return this.spinning;
    }

    public void toggleSpinning() {
        this.spinning = !this.spinning;
        setChanged();
        if (this.level != null && !this.level.isClientSide) {
            BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, 2);
        }
    }

    public void triggerBounce() {
        this.bounceTicks = BOUNCE_DURATION;
    }

    public float getRenderYRot(float partialTick) {
        return this.prevYRot + (this.yRot - this.prevYRot) * partialTick;
    }

    public float getBouncePhase(float partialTick) {
        if (this.bounceTicks <= 0) {
            return 0.0F;
        }
        float remaining = Math.max(0.0F, this.bounceTicks - partialTick);
        return remaining / (float) BOUNCE_DURATION;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, AuthorFumoBlockEntity be) {
        be.prevYRot = be.yRot;
        if (be.spinning) {
            be.yRot = (be.yRot + SPIN_DEGREES_PER_TICK) % 360.0F;
            if (be.yRot < be.prevYRot) {
                be.prevYRot -= 360.0F;
            }
        }
        if (be.bounceTicks > 0) {
            be.bounceTicks--;
        }
    }

    @Override
    public Component getName() {
        return this.customName != null ? this.customName : getBlockState().getBlock().getName();
    }

    @Nullable
    @Override
    public Component getCustomName() {
        return this.customName;
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        this.customName = input.get(DataComponents.CUSTOM_NAME);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if (this.customName != null) {
            builder.set(DataComponents.CUSTOM_NAME, this.customName);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Spinning", this.spinning);
        if (this.customName != null) {
            tag.putString("CustomName", Component.Serializer.toJson(this.customName, registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.spinning = tag.getBoolean("Spinning");
        if (tag.contains("CustomName", 8)) {
            try {
                this.customName = Component.Serializer.fromJson(tag.getString("CustomName"), registries);
            } catch (Exception ignored) {
                this.customName = null;
            }
        } else {
            this.customName = null;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean("Spinning", this.spinning);
        if (this.customName != null) {
            tag.putString("CustomName", Component.Serializer.toJson(this.customName, registries));
        }
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
