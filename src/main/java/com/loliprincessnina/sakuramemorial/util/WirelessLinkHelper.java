package com.loliprincessnina.sakuramemorial.util;

import appeng.api.ids.AEComponents;
import appeng.api.implementations.blockentities.IWirelessAccessPoint;
import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.networking.security.IActionHost;
import com.loliprincessnina.sakuramemorial.item.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Shared helper for resolving AE2 Wireless Access Point links and syncing live online/offline
 * status to {@link ModDataComponents#WIRELESS_NETWORK_ONLINE} for tooltip color feedback.
 * <p>
 * Strictly validates without ever force-loading chunks:
 * <ol>
 *     <li>Target dimension exists and chunk at {@code pos} is actively loaded &amp; ticking.</li>
 *     <li>BlockEntity at {@code pos} exists, is not removed, and implements {@link IWirelessAccessPoint}.</li>
 *     <li>Wireless Access Point is active, its {@link IGridNode} is online &amp; active, and its ME grid is powered.</li>
 * </ol>
 */
public final class WirelessLinkHelper {

    private WirelessLinkHelper() {
    }

    public static void onLink(ItemStack stack, GlobalPos pos) {
        stack.set(AEComponents.WIRELESS_LINK_TARGET, pos);
        stack.set(ModDataComponents.WIRELESS_NETWORK_ONLINE.get(), Boolean.TRUE);
    }

    public static void onUnlink(ItemStack stack) {
        stack.remove(AEComponents.WIRELESS_LINK_TARGET);
        stack.remove(ModDataComponents.WIRELESS_NETWORK_ONLINE.get());
    }

    public static boolean isNetworkOnline(ItemStack stack) {
        return Boolean.TRUE.equals(stack.get(ModDataComponents.WIRELESS_NETWORK_ONLINE.get()));
    }

    /**
     * Resolves the linked AE2 {@link IGrid} on the server and synchronizes
     * {@link ModDataComponents#WIRELESS_NETWORK_ONLINE} only when the status changes.
     */
    @Nullable
    public static IGrid syncAndResolveLinkedGrid(ServerLevel currentLevel, ItemStack stack) {
        GlobalPos linkedPos = stack.get(AEComponents.WIRELESS_LINK_TARGET);
        if (linkedPos == null) {
            if (stack.has(ModDataComponents.WIRELESS_NETWORK_ONLINE.get())) {
                stack.remove(ModDataComponents.WIRELESS_NETWORK_ONLINE.get());
            }
            return null;
        }

        IGrid grid = resolveActivePoweredGrid(currentLevel, linkedPos);
        boolean online = grid != null;
        Boolean previous = stack.get(ModDataComponents.WIRELESS_NETWORK_ONLINE.get());
        if (previous == null || previous != online) {
            stack.set(ModDataComponents.WIRELESS_NETWORK_ONLINE.get(), online);
        }
        return grid;
    }

    @Nullable
    public static IGrid resolveActivePoweredGrid(ServerLevel currentLevel, GlobalPos linkedPos) {
        ServerLevel targetLevel = currentLevel.getServer().getLevel(linkedPos.dimension());
        BlockPos pos = linkedPos.pos();
        // 1. Strict loaded-chunk check (never force-load chunks)
        if (targetLevel == null
                || !targetLevel.isInWorldBounds(pos)
                || !targetLevel.isLoaded(pos)
                || !targetLevel.shouldTickBlocksAt(pos)) {
            return null;
        }

        // 2. BlockEntity existence & Wireless Access Point type check
        BlockEntity be = targetLevel.getBlockEntity(pos);
        if (be == null || be.isRemoved() || !(be instanceof IWirelessAccessPoint accessPoint)) {
            return null;
        }

        // 3. ME network connectivity, node online/active, and power state check
        if (!accessPoint.isActive()) {
            return null;
        }
        if (accessPoint instanceof IActionHost actionHost) {
            IGridNode node = actionHost.getActionableNode();
            if (node == null || !node.isOnline() || !node.isActive()) {
                return null;
            }
        }
        IGrid grid = accessPoint.getGrid();
        if (grid == null || !grid.getEnergyService().isNetworkPowered()) {
            return null;
        }
        return grid;
    }
}
