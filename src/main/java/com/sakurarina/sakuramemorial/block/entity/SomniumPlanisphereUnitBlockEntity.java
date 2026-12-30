package com.sakurarina.sakuramemorial.block.entity;

import appeng.api.inventories.InternalInventory;
import appeng.blockentity.qnb.QuantumBridgeBlockEntity;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.InternalInventoryHost;
import appeng.util.inv.filter.IAEItemFilter;
import com.sakurarina.sakuramemorial.block.SomniumPlanisphereUnitBlock;
import com.sakurarina.sakuramemorial.item.SakuraModuleItem;
import com.sakurarina.sakuramemorial.menu.MultiblockLinkMenu;
import com.sakurarina.sakuramemorial.menu.SomniumIgnoreComponentUnitMenu;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockAnchorUnitHost;
import com.sakurarina.sakuramemorial.multiblock.IMultiblockLinkUnitHost;
import com.sakurarina.sakuramemorial.multiblock.MultiblockChunkLoadingService;
import com.sakurarina.sakuramemorial.multiblock.MultiblockQuantumLinkManager;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Set;

/**
 * Unified BlockEntity for every functional unit of the <b>Somnium Planisphere</b>.
 * Tracks its linked master controller, reflects live online glow state, manages
 * {@link SomniumPlanisphereUnitKind#LINK} singularity networking and
 * {@link SomniumPlanisphereUnitKind#ANCHOR} chunk loading, and triggers immediate
 * controller revalidation whenever placed or removed.
 */
public class SomniumPlanisphereUnitBlockEntity extends BlockEntity
        implements MenuProvider, InternalInventoryHost, IMultiblockLinkUnitHost, IMultiblockAnchorUnitHost {

    public static final int IGNORE_WHITELIST_SLOTS = 54;

    private final SomniumPlanisphereUnitKind unitKind;
    @Nullable
    private BlockPos controllerPos;
    private final AppEngInternalInventory singularityInventory;
    private final MultiblockQuantumLinkManager quantumLinkManager;
    private final MultiblockChunkLoadingService.AnchorTracker anchorTracker;
    private final ResourceLocation[] ignoreWhitelist = new ResourceLocation[IGNORE_WHITELIST_SLOTS];

    public SomniumPlanisphereUnitBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            SomniumPlanisphereUnitKind unitKind
    ) {
        super(type, pos, state);
        this.unitKind = unitKind;
        this.singularityInventory = new AppEngInternalInventory(this, 1, 1, new IAEItemFilter() {
            @Override
            public boolean allowInsert(InternalInventory inv, int slot, ItemStack stack) {
                return unitKind == SomniumPlanisphereUnitKind.LINK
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

    public SomniumPlanisphereUnitKind getUnitKind() {
        return unitKind;
    }

    @Nullable
    public BlockPos getControllerPos() {
        return controllerPos;
    }

    public void setControllerPos(@Nullable BlockPos pos) {
        BlockPos next = pos == null ? null : pos.immutable();
        if (!java.util.Objects.equals(this.controllerPos, next)) {
            this.controllerPos = next;
            setChanged();
        }
    }

    public void setOnlineState(boolean online) {
        if (level == null || level.isClientSide) {
            return;
        }
        BlockState cur = getBlockState();
        if (cur.hasProperty(SomniumPlanisphereUnitBlock.ONLINE)
                && cur.getValue(SomniumPlanisphereUnitBlock.ONLINE) != online) {
            level.setBlock(worldPosition, cur.setValue(SomniumPlanisphereUnitBlock.ONLINE, online), Block.UPDATE_CLIENTS);
        }
    }

    @Nullable
    public SomniumPlanisphereControllerBlockEntity getLinkedController() {
        if (level == null || controllerPos == null || !level.isLoaded(controllerPos)) {
            return null;
        }
        return level.getBlockEntity(controllerPos) instanceof SomniumPlanisphereControllerBlockEntity ctrl ? ctrl : null;
    }

    public boolean tryOpenLinkedControllerGui(Player player) {
        SomniumPlanisphereControllerBlockEntity ctrl = getLinkedController();
        if (ctrl != null && ctrl.isFormed()) {
            ctrl.revalidateImmediately();
            player.openMenu(ctrl, ctrl.getBlockPos());
            return true;
        }
        return false;
    }

    public void notifyControllerOnRemoval() {
        SomniumPlanisphereControllerBlockEntity ctrl = getLinkedController();
        if (ctrl != null) {
            ctrl.requestValidation();
        }
    }

    /**
     * Scans nearby controller positions within the 31×19×31 planisphere radius when a unit is placed
     * so swapping a Blank Unit for a Storage / Parallel / Thread unit updates the structure immediately.
     */
    public void notifyNearbyControllers() {
        if (level == null || level.isClientSide) {
            return;
        }
        SomniumPlanisphereControllerBlockEntity existing = getLinkedController();
        if (existing != null) {
            existing.requestValidation();
            return;
        }
        // Controller sits at ty=4 alongside core/link/anchor slots, while storage units sit at ty=8..13
        int minY = Math.max(level.getMinBuildHeight(), worldPosition.getY() - 10);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, worldPosition.getY() + 1);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = minY; y <= maxY; y++) {
            for (int dx = -16; dx <= 16; dx++) {
                for (int dz = -16; dz <= 16; dz++) {
                    cursor.set(worldPosition.getX() + dx, y, worldPosition.getZ() + dz);
                    if (level.isLoaded(cursor)
                            && level.getBlockEntity(cursor) instanceof SomniumPlanisphereControllerBlockEntity ctrl) {
                        ctrl.requestValidation();
                    }
                }
            }
        }
    }

    public void disconnectQuantumLink() {
        quantumLinkManager.disconnect(level);
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (unitKind == SomniumPlanisphereUnitKind.LINK) {
            quantumLinkManager.disconnect(level);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (unitKind == SomniumPlanisphereUnitKind.LINK) {
            quantumLinkManager.disconnect(level);
        }
    }

    @Override
    public Theme getLinkTheme() {
        return Theme.SOMNIUM_PLANISPHERE;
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
        SomniumPlanisphereControllerBlockEntity ctrl = getLinkedController();
        return ctrl != null && ctrl.isFormed();
    }

    @Override
    public boolean isLinkUnitGridOnline() {
        SomniumPlanisphereControllerBlockEntity ctrl = getLinkedController();
        return ctrl != null && ctrl.isFormed() && ctrl.isGridOnline();
    }

    @Override
    public void restoreForcedChunk(ChunkPos chunkPos) {
        anchorTracker.restoreChunk(chunkPos);
    }

    @Override
    public void syncAnchorChunks(ServerLevel serverLevel, boolean formed, boolean gridOnline, Set<ChunkPos> coveredChunks) {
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
        if (unitKind == SomniumPlanisphereUnitKind.LINK) {
            SomniumPlanisphereControllerBlockEntity ctrl = getLinkedController();
            if (ctrl != null && ctrl.isFormed()) {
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
        if (unitKind == SomniumPlanisphereUnitKind.LINK) {
            return new MultiblockLinkMenu(containerId, playerInventory, this);
        }
        if (unitKind == SomniumPlanisphereUnitKind.IGNORE_COMPONENT) {
            return new SomniumIgnoreComponentUnitMenu(containerId, playerInventory, this);
        }
        return null;
    }

    /**
     * Excludes air and all Sakura Memorial modules ({@link SakuraModuleItem}), whose identity
     * depends on their {@code recipe_group} DataComponent.
     */
    public static boolean isAllowedIgnoreWhitelistItem(@Nullable Item item) {
        return item != null && item != Items.AIR && !(item instanceof SakuraModuleItem);
    }

    @Nullable
    public ResourceLocation getIgnoreWhitelistSlot(int slot) {
        if (slot < 0 || slot >= IGNORE_WHITELIST_SLOTS) {
            return null;
        }
        return ignoreWhitelist[slot];
    }

    public boolean setIgnoreWhitelistSlot(int slot, @Nullable ResourceLocation itemId) {
        if (unitKind != SomniumPlanisphereUnitKind.IGNORE_COMPONENT
                || slot < 0 || slot >= IGNORE_WHITELIST_SLOTS) {
            return false;
        }
        if (itemId == null) {
            if (ignoreWhitelist[slot] != null) {
                ignoreWhitelist[slot] = null;
                setChanged();
            }
            return true;
        }
        Item item = BuiltInRegistries.ITEM.get(itemId);
        if (!isAllowedIgnoreWhitelistItem(item)) {
            return false;
        }
        ResourceLocation canonical = BuiltInRegistries.ITEM.getKey(item);
        if (!canonical.equals(ignoreWhitelist[slot])) {
            ignoreWhitelist[slot] = canonical;
            setChanged();
        }
        return true;
    }

    public void clearIgnoreWhitelist() {
        if (unitKind != SomniumPlanisphereUnitKind.IGNORE_COMPONENT) {
            return;
        }
        Arrays.fill(ignoreWhitelist, null);
        setChanged();
    }

    public void collectIgnoreWhitelistItems(Set<Item> out) {
        if (unitKind != SomniumPlanisphereUnitKind.IGNORE_COMPONENT) {
            return;
        }
        for (ResourceLocation id : ignoreWhitelist) {
            if (id == null) continue;
            Item item = BuiltInRegistries.ITEM.get(id);
            if (isAllowedIgnoreWhitelistItem(item)) {
                out.add(item);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (controllerPos != null) {
            tag.putLong("ControllerPos", controllerPos.asLong());
        }
        if (unitKind == SomniumPlanisphereUnitKind.LINK) {
            singularityInventory.writeToNBT(tag, "Singularity", registries);
        }
        if (unitKind == SomniumPlanisphereUnitKind.IGNORE_COMPONENT) {
            ListTag wlTag = new ListTag();
            for (int i = 0; i < IGNORE_WHITELIST_SLOTS; i++) {
                if (ignoreWhitelist[i] != null) {
                    CompoundTag entry = new CompoundTag();
                    entry.putInt("Slot", i);
                    entry.putString("Id", ignoreWhitelist[i].toString());
                    wlTag.add(entry);
                }
            }
            tag.put("IgnoreWhitelist", wlTag);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("ControllerPos")) {
            controllerPos = BlockPos.of(tag.getLong("ControllerPos"));
        } else {
            controllerPos = null;
        }
        if (unitKind == SomniumPlanisphereUnitKind.LINK) {
            singularityInventory.readFromNBT(tag, "Singularity", registries);
        }
        if (unitKind == SomniumPlanisphereUnitKind.IGNORE_COMPONENT) {
            Arrays.fill(ignoreWhitelist, null);
            if (tag.contains("IgnoreWhitelist", Tag.TAG_LIST)) {
                ListTag wlTag = tag.getList("IgnoreWhitelist", Tag.TAG_COMPOUND);
                for (int i = 0; i < wlTag.size(); i++) {
                    CompoundTag entry = wlTag.getCompound(i);
                    int slot = entry.getInt("Slot");
                    ResourceLocation id = ResourceLocation.tryParse(entry.getString("Id"));
                    if (slot >= 0 && slot < IGNORE_WHITELIST_SLOTS && id != null) {
                        Item item = BuiltInRegistries.ITEM.get(id);
                        if (isAllowedIgnoreWhitelistItem(item)) {
                            ignoreWhitelist[slot] = BuiltInRegistries.ITEM.getKey(item);
                        }
                    }
                }
            }
        }
    }
}
