package com.sakurarina.sakuramemorial.compat.merequester;

import appeng.api.networking.IGrid;
import appeng.api.networking.IGridNode;
import appeng.api.stacks.AEKey;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Class-loading-safe bidirectional bridge for optional {@code merequester} (ME Requester) integration:
 * <ul>
 *   <li><b>Inbound</b>: Discovers and remotely edits external {@code RequesterBlockEntity} blocks on the ME grid
 *       inside the Mnemosyne Omniterminal's Request Manager tab.</li>
 *   <li><b>Outbound</b>: Attaches a lightweight shadow {@code RequesterBlockEntity} grid node to each formed
 *       Mnemosyne Request Unit so external ME Requester Terminals can view and edit all 16 unit slots seamlessly.</li>
 * </ul>
 */
public final class MeRequesterBridge {

    public static final String MOD_ID = "merequester";

    public record ExternalRequestSlot(
            int index,
            boolean enabled,
            @Nullable AEKey key,
            long threshold,
            long batch,
            String statusName
    ) {
    }

    public record ExternalRequesterView(
            BlockPos pos,
            String name,
            List<ExternalRequestSlot> slots
    ) {
    }

    private MeRequesterBridge() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static List<ExternalRequesterView> listExternalRequesters(@Nullable IGrid grid) {
        if (!isLoaded() || grid == null) {
            return List.of();
        }
        return MeRequesterCompat.listExternalRequesters(grid);
    }

    public static boolean updateExternalRequest(
            ServerLevel level, BlockPos pos, int slot, boolean enabled, long threshold, long batch
    ) {
        if (!isLoaded()) {
            return false;
        }
        return MeRequesterCompat.updateExternalRequest(level, pos, slot, enabled, threshold, batch);
    }

    public static boolean setExternalRequestKey(
            ServerLevel level, BlockPos pos, int slot, @Nullable AEKey key
    ) {
        if (!isLoaded()) {
            return false;
        }
        return MeRequesterCompat.setExternalRequestKey(level, pos, slot, key);
    }

    @Nullable
    public static Object syncShadowRequester(
            @Nullable Object existingHandle,
            MnemosyneAthenaeumUnitBlockEntity unit,
            ServerLevel level,
            @Nullable IGridNode coreNode,
            boolean active
    ) {
        if (!isLoaded()) {
            return null;
        }
        return MeRequesterCompat.syncShadowRequester(existingHandle, unit, level, coreNode, active);
    }

    public static boolean isShadowActive(@Nullable Object handle) {
        if (!isLoaded() || handle == null) {
            return false;
        }
        return MeRequesterCompat.isShadowActive(handle);
    }

    public static void destroyShadowRequester(@Nullable Object handle) {
        if (!isLoaded() || handle == null) {
            return;
        }
        MeRequesterCompat.destroyShadowRequester(handle);
    }
}
