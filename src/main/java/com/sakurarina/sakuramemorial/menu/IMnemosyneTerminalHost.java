package com.sakurarina.sakuramemorial.menu;

import appeng.api.implementations.blockentities.IViewCellStorage;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.api.networking.security.IActionHost;
import appeng.api.storage.ITerminalHost;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.compat.apothic.ApothicEnchantingBridge;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Unified terminal host interface implemented by BOTH:
 * <ul>
 *   <li>{@link com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity} (physical Lectern)</li>
 *   <li>{@code Ae2WtLibCompat.MnemosyneWtMenuHost} (Wireless Mnemosyne Terminal &amp; WUT)</li>
 * </ul>
 */
public interface IMnemosyneTerminalHost extends ITerminalHost, IViewCellStorage, IActionHost {

    boolean isWirelessTerminal();

    @Nullable
    MnemosyneAthenaeumCoreBlockEntity resolveAthenaeumCore();

    @Nullable
    default IGrid resolveActiveGrid() {
        var node = getActionableNode();
        if (node != null && node.isActive()) {
            return node.getGrid();
        }
        return null;
    }

    int getLastActiveTab();

    void setLastActiveTab(int tab);

    ApothicEnchantingBridge.ApothicParams[] getApothicPresets();

    void saveApothicPreset(int idx, ApothicEnchantingBridge.ApothicParams params);

    /**
     * Optional singularity slot inventory (non-null for Wireless Mnemosyne Terminal / WUT).
     */
    @Nullable
    default InternalInventory getSingularityInventory() {
        return null;
    }

    /**
     * Persistent wireless terminal feature state (Restock / Stow / PickBlock / MagnetMode).
     */
    default ModDataComponents.MnemosyneTerminalState getTerminalState() {
        return ModDataComponents.MnemosyneTerminalState.DEFAULT;
    }

    default void setTerminalState(ModDataComponents.MnemosyneTerminalState state) {
    }

    /**
     * Returns the player inventory slot index currently holding this wireless terminal (for slot locking),
     * or {@code null} for physical lecterns / Curios slots.
     */
    @Nullable
    default Integer getLockedPlayerSlot() {
        return null;
    }

    /**
     * Returns whether this host is backed by AE2WTLib's Wireless Universal Terminal (WUT).
     */
    default boolean isWut() {
        return false;
    }

    /**
     * Returns the underlying wireless terminal stack if wireless, or {@link ItemStack#EMPTY}.
     */
    default ItemStack getWirelessTerminalStack() {
        return ItemStack.EMPTY;
    }

    /**
     * Persistent work-grid &amp; pattern-encoding state (crafting grid, pattern blank/encoded slots,
     * pattern ghost grids/mode, cell workbench slot, utility slots, trash slot, converter bindings).
     */
    default net.minecraft.nbt.CompoundTag getPersistedWorkState() {
        return new net.minecraft.nbt.CompoundTag();
    }

    default void setPersistedWorkState(net.minecraft.nbt.CompoundTag tag) {
    }
}
