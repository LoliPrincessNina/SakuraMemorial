package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.SomniumPlanisphereControllerMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Server -&gt; Client telemetry payload synchronizing the enlarged <b>Somnium Planisphere Controller</b>
 * status GUI ({@code 427×226}): formation status, storage pool usage, parallel/thread capabilities,
 * live AE/t power draw, selection mode, all active split sub-CPUs, and the selected sub-CPU's
 * live item status table.
 */
public record SyncSomniumPlanisphereGuiPayload(
        int containerId,
        boolean formed,
        boolean online,
        String totalStorageBytesStr,
        String usedStorageBytesStr,
        boolean infiniteStorage,
        boolean genesisStorage,
        int highestStorageTierRank,
        int storageUnitCount,
        int parallelTierRank,
        boolean unlimitedThreads,
        int activeSubCpuCount,
        double powerUsageAePerTick,
        int selectionModeOrdinal,
        boolean showVfx,
        String failureMessage,
        List<SubCpuEntry> subCpus,
        UUID selectedSubId,
        List<StatusItemEntry> selectedStatusItems,
        String byproductDispatchAccumStr,
        int byproductDispatchInterval
) implements CustomPacketPayload {

    public record SubCpuEntry(
            UUID subId,
            ItemStack displayIcon,
            String displayName,
            long targetAmount,
            long remainingAmount,
            long allocatedBytes,
            float progress,
            boolean suspended,
            boolean cantStoreItems,
            boolean cyclic,
            String targetAmountBig,
            String allocatedBytesBig
    ) {
        public void write(RegistryFriendlyByteBuf buf) {
            buf.writeUUID(subId);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, displayIcon);
            buf.writeUtf(displayName, 256);
            buf.writeVarLong(targetAmount);
            buf.writeVarLong(remainingAmount);
            buf.writeVarLong(allocatedBytes);
            buf.writeFloat(progress);
            buf.writeBoolean(suspended);
            buf.writeBoolean(cantStoreItems);
            buf.writeBoolean(cyclic);
            buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(targetAmountBig, 16000), 16384);
            buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(allocatedBytesBig, 16000), 16384);
        }

        public static SubCpuEntry read(RegistryFriendlyByteBuf buf) {
            UUID id = buf.readUUID();
            ItemStack icon = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            String name = buf.readUtf(256);
            long target = buf.readVarLong();
            long rem = buf.readVarLong();
            long bytes = buf.readVarLong();
            float prog = buf.readFloat();
            boolean susp = buf.readBoolean();
            boolean cantStore = buf.readBoolean();
            boolean cyclic = buf.readBoolean();
            String targetBig = buf.readUtf(16384);
            String bytesBig = buf.readUtf(16384);
            return new SubCpuEntry(id, icon, name, target, rem, bytes, prog, susp, cantStore, cyclic, targetBig, bytesBig);
        }
    }

    public record StatusItemEntry(
            ItemStack displayIcon,
            String displayName,
            long stored,
            long active,
            long pending,
            String storedBig,
            String activeBig,
            String pendingBig
    ) {
        public void write(RegistryFriendlyByteBuf buf) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, displayIcon);
            buf.writeUtf(displayName, 256);
            buf.writeVarLong(stored);
            buf.writeVarLong(active);
            buf.writeVarLong(pending);
            buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(storedBig, 16000), 16384);
            buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(activeBig, 16000), 16384);
            buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(pendingBig, 16000), 16384);
        }

        public static StatusItemEntry read(RegistryFriendlyByteBuf buf) {
            ItemStack icon = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            String name = buf.readUtf(256);
            long stored = buf.readVarLong();
            long active = buf.readVarLong();
            long pending = buf.readVarLong();
            String storedBig = buf.readUtf(16384);
            String activeBig = buf.readUtf(16384);
            String pendingBig = buf.readUtf(16384);
            return new StatusItemEntry(icon, name, stored, active, pending, storedBig, activeBig, pendingBig);
        }
    }

    public static final CustomPacketPayload.Type<SyncSomniumPlanisphereGuiPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID, "sync_somnium_planisphere_gui"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSomniumPlanisphereGuiPayload> STREAM_CODEC =
            StreamCodec.of(SyncSomniumPlanisphereGuiPayload::write, SyncSomniumPlanisphereGuiPayload::read);

    private static void write(RegistryFriendlyByteBuf buf, SyncSomniumPlanisphereGuiPayload p) {
        buf.writeVarInt(p.containerId);
        buf.writeBoolean(p.formed);
        buf.writeBoolean(p.online);
        buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(p.totalStorageBytesStr, 16000), 16384);
        buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(p.usedStorageBytesStr, 16000), 16384);
        buf.writeBoolean(p.infiniteStorage);
        buf.writeBoolean(p.genesisStorage);
        buf.writeVarInt(p.highestStorageTierRank);
        buf.writeVarInt(p.storageUnitCount);
        buf.writeVarInt(p.parallelTierRank);
        buf.writeBoolean(p.unlimitedThreads);
        buf.writeVarInt(p.activeSubCpuCount);
        buf.writeDouble(p.powerUsageAePerTick);
        buf.writeVarInt(p.selectionModeOrdinal);
        buf.writeBoolean(p.showVfx);
        buf.writeUtf(p.failureMessage, 512);
        buf.writeVarInt(p.subCpus.size());
        for (SubCpuEntry entry : p.subCpus) {
            entry.write(buf);
        }
        buf.writeUUID(p.selectedSubId);
        buf.writeVarInt(p.selectedStatusItems.size());
        for (StatusItemEntry item : p.selectedStatusItems) {
            item.write(buf);
        }
        buf.writeUtf(p.byproductDispatchAccumStr, 64);
        buf.writeVarInt(p.byproductDispatchInterval);
    }

    private static SyncSomniumPlanisphereGuiPayload read(RegistryFriendlyByteBuf buf) {
        int containerId = buf.readVarInt();
        boolean formed = buf.readBoolean();
        boolean online = buf.readBoolean();
        String totalBytes = buf.readUtf(16384);
        String usedBytes = buf.readUtf(16384);
        boolean infinite = buf.readBoolean();
        boolean genesis = buf.readBoolean();
        int storageRank = buf.readVarInt();
        int storageCount = buf.readVarInt();
        int parallelRank = buf.readVarInt();
        boolean unlimited = buf.readBoolean();
        int activeCount = buf.readVarInt();
        double power = buf.readDouble();
        int modeOrd = buf.readVarInt();
        boolean showVfx = buf.readBoolean();
        String fail = buf.readUtf(512);
        int listSize = Math.min(64, Math.max(0, buf.readVarInt()));
        List<SubCpuEntry> list = new ArrayList<>(listSize);
        for (int i = 0; i < listSize; i++) {
            list.add(SubCpuEntry.read(buf));
        }
        UUID selId = buf.readUUID();
        int statusSize = Math.min(256, Math.max(0, buf.readVarInt()));
        List<StatusItemEntry> statusList = new ArrayList<>(statusSize);
        for (int i = 0; i < statusSize; i++) {
            statusList.add(StatusItemEntry.read(buf));
        }
        return new SyncSomniumPlanisphereGuiPayload(
                containerId, formed, online, totalBytes, usedBytes, infinite, genesis,
                storageRank, storageCount, parallelRank, unlimited, activeCount,
                power, modeOrd, showVfx, fail, list, selId, statusList,
                buf.readUtf(64),
                buf.readVarInt()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncSomniumPlanisphereGuiPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = Minecraft.getInstance().player;
            if (player != null && player.containerMenu instanceof SomniumPlanisphereControllerMenu menu
                    && menu.containerId == payload.containerId()) {
                menu.applyTelemetry(payload);
            }
        });
    }
}
