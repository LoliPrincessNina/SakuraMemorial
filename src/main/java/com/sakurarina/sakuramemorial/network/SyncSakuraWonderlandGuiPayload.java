package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.SakuraWonderlandCoreMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Server -> Client telemetry &amp; active task snapshot for {@link SakuraWonderlandCoreMenu}.
 */
public record SyncSakuraWonderlandGuiPayload(
        int containerId,
        boolean formed,
        boolean online,
        int speedTierRank,
        int parallelTierRank,
        int threadTierRank,
        boolean hasUploadUnit,
        boolean catalysisEnabled,
        boolean catalysisActive,
        long weepingRimeStored,
        String networkEnergyStoredStr,
        String networkEnergyMaxStr,
        String minReservedAeStr,
        boolean showVfx,
        int patternUnitCount,
        int totalPatternCapacity,
        int storedPatternCount,
        int validPatternCount,
        int illegalPatternCount,
        int activeThreadCount,
        int craftAccumulator,
        long totalCraftsCompleted,
        long totalSakuraProduced,
        String failureMessage,
        String transferModWhitelist,
        int transferPatternsPerTick,
        boolean transferInProgress,
        int transferDone,
        int transferTotal,
        List<TaskEntry> activeTasks
) implements CustomPacketPayload {

    public record TaskEntry(
            ItemStack displayIcon,
            String displayName,
            String parallelCountStr,
            int progressTicks,
            int totalTicks,
            boolean catalyzed,
            boolean waitingOutput
    ) {
        public static void write(RegistryFriendlyByteBuf buf, TaskEntry entry) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, entry.displayIcon);
            buf.writeUtf(entry.displayName, 128);
            buf.writeUtf(entry.parallelCountStr != null ? entry.parallelCountStr : "1", 64);
            buf.writeVarInt(entry.progressTicks);
            buf.writeVarInt(entry.totalTicks);
            buf.writeBoolean(entry.catalyzed);
            buf.writeBoolean(entry.waitingOutput);
        }

        public static TaskEntry read(RegistryFriendlyByteBuf buf) {
            ItemStack icon = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            String name = buf.readUtf(128);
            String parallel = buf.readUtf(64);
            int progress = buf.readVarInt();
            int total = buf.readVarInt();
            boolean catalyzed = buf.readBoolean();
            boolean waitOut = buf.readBoolean();
            return new TaskEntry(icon, name, parallel, progress, total, catalyzed, waitOut);
        }
    }

    public static final Type<SyncSakuraWonderlandGuiPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_sakura_wonderland_gui"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncSakuraWonderlandGuiPayload> STREAM_CODEC =
            StreamCodec.of(SyncSakuraWonderlandGuiPayload::encode, SyncSakuraWonderlandGuiPayload::decode);

    private static void encode(RegistryFriendlyByteBuf buf, SyncSakuraWonderlandGuiPayload p) {
        buf.writeVarInt(p.containerId);
        buf.writeBoolean(p.formed);
        buf.writeBoolean(p.online);
        buf.writeVarInt(p.speedTierRank);
        buf.writeVarInt(p.parallelTierRank);
        buf.writeVarInt(p.threadTierRank);
        buf.writeBoolean(p.hasUploadUnit);
        buf.writeBoolean(p.catalysisEnabled);
        buf.writeBoolean(p.catalysisActive);
        buf.writeVarLong(p.weepingRimeStored);
        buf.writeUtf(p.networkEnergyStoredStr != null ? p.networkEnergyStoredStr : "0", 16384);
        buf.writeUtf(p.networkEnergyMaxStr != null ? p.networkEnergyMaxStr : "0", 16384);
        buf.writeUtf(p.minReservedAeStr != null ? p.minReservedAeStr : "0", 16384);
        buf.writeBoolean(p.showVfx);
        buf.writeVarInt(p.patternUnitCount);
        buf.writeVarInt(p.totalPatternCapacity);
        buf.writeVarInt(p.storedPatternCount);
        buf.writeVarInt(p.validPatternCount);
        buf.writeVarInt(p.illegalPatternCount);
        buf.writeVarInt(p.activeThreadCount);
        buf.writeVarInt(p.craftAccumulator);
        buf.writeVarLong(p.totalCraftsCompleted);
        buf.writeVarLong(p.totalSakuraProduced);
        buf.writeUtf(p.failureMessage, 512);
        buf.writeUtf(p.transferModWhitelist != null ? p.transferModWhitelist : "", 512);
        buf.writeVarInt(p.transferPatternsPerTick);
        buf.writeBoolean(p.transferInProgress);
        buf.writeVarInt(p.transferDone);
        buf.writeVarInt(p.transferTotal);
        buf.writeVarInt(p.activeTasks.size());
        for (TaskEntry entry : p.activeTasks) {
            TaskEntry.write(buf, entry);
        }
    }

    private static SyncSakuraWonderlandGuiPayload decode(RegistryFriendlyByteBuf buf) {
        int containerId = buf.readVarInt();
        boolean formed = buf.readBoolean();
        boolean online = buf.readBoolean();
        int speedRank = buf.readVarInt();
        int parallelRank = buf.readVarInt();
        int threadRank = buf.readVarInt();
        boolean hasUpload = buf.readBoolean();
        boolean catEnabled = buf.readBoolean();
        boolean catActive = buf.readBoolean();
        long rimeStored = buf.readVarLong();
        String netEnergyStored = buf.readUtf(16384);
        String netEnergyMax = buf.readUtf(16384);
        String minReservedAe = buf.readUtf(16384);
        boolean showVfx = buf.readBoolean();
        int patUnits = buf.readVarInt();
        int patCap = buf.readVarInt();
        int patStored = buf.readVarInt();
        int patValid = buf.readVarInt();
        int patIllegal = buf.readVarInt();
        int activeThreads = buf.readVarInt();
        int acc = buf.readVarInt();
        long totalCrafts = buf.readVarLong();
        long totalSakura = buf.readVarLong();
        String failMsg = buf.readUtf(512);
        String transferWhitelist = buf.readUtf(512);
        int transferRate = buf.readVarInt();
        boolean transferInProgress = buf.readBoolean();
        int transferDone = buf.readVarInt();
        int transferTotal = buf.readVarInt();
        int count = Math.min(64, Math.max(0, buf.readVarInt()));
        List<TaskEntry> tasks = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            tasks.add(TaskEntry.read(buf));
        }
        return new SyncSakuraWonderlandGuiPayload(
                containerId, formed, online, speedRank, parallelRank, threadRank,
                hasUpload, catEnabled, catActive, rimeStored,
                netEnergyStored, netEnergyMax, minReservedAe, showVfx,
                patUnits, patCap, patStored, patValid, patIllegal,
                activeThreads, acc, totalCrafts, totalSakura, failMsg, transferWhitelist, transferRate,
                transferInProgress, transferDone, transferTotal, tasks
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncSakuraWonderlandGuiPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = context.player();
            if (player != null && player.containerMenu instanceof SakuraWonderlandCoreMenu menu
                    && menu.containerId == payload.containerId) {
                menu.applyTelemetry(payload);
            }
        });
    }
}
