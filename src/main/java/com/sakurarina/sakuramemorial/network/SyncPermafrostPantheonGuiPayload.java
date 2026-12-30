package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.PermafrostPantheonControllerMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Server -> Client telemetry packet synchronizing the Permafrost Pantheon Controller GUI:
 * formation status, active Speed/Parallel/Thread tiers, ME network total/max energy,
 * minimum reserved AE energy, VFX toggle, and live running synthesis tasks (BigInteger parallel).
 */
public record SyncPermafrostPantheonGuiPayload(
        int containerId,
        boolean formed,
        boolean online,
        int speedTierRank,
        int parallelTierRank,
        int threadTierRank,
        int activeThreadCount,
        String maxThreadsStr,
        int patternUnitCount,
        int totalPatternSlots,
        int moduleUnitCount,
        String networkEnergyStoredStr,
        String networkEnergyMaxStr,
        String minReservedAeStr,
        boolean showVfx,
        boolean fullFathomless,
        boolean fullGenesis,
        String failureMessage,
        List<TaskEntry> activeTasks,
        String byproductCraftAccumStr,
        int byproductCraftInterval,
        boolean hasMultiplicationUnit,
        boolean hasLightningMatrixUnit
) implements CustomPacketPayload {

    public record TaskEntry(
            ItemStack displayIcon,
            String displayName,
            String parallelCountStr,
            int progressTicks,
            int totalTicks,
            boolean fromPattern,
            boolean waitingOutput,
            boolean waitingPower
    ) {
        public void write(RegistryFriendlyByteBuf buf) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, displayIcon);
            buf.writeUtf(displayName, 256);
            buf.writeUtf(parallelCountStr, 64);
            buf.writeVarInt(progressTicks);
            buf.writeVarInt(totalTicks);
            buf.writeBoolean(fromPattern);
            buf.writeBoolean(waitingOutput);
            buf.writeBoolean(waitingPower);
        }

        public static TaskEntry read(RegistryFriendlyByteBuf buf) {
            ItemStack icon = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            String name = buf.readUtf(256);
            String parallel = buf.readUtf(64);
            int prog = buf.readVarInt();
            int total = buf.readVarInt();
            boolean fromPattern = buf.readBoolean();
            boolean waitOut = buf.readBoolean();
            boolean waitPow = buf.readBoolean();
            return new TaskEntry(icon, name, parallel, prog, total, fromPattern, waitOut, waitPow);
        }
    }

    public static final CustomPacketPayload.Type<SyncPermafrostPantheonGuiPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID, "sync_permafrost_pantheon_gui"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncPermafrostPantheonGuiPayload> STREAM_CODEC =
            StreamCodec.of(SyncPermafrostPantheonGuiPayload::write, SyncPermafrostPantheonGuiPayload::read);

    private static void write(RegistryFriendlyByteBuf buf, SyncPermafrostPantheonGuiPayload p) {
        buf.writeVarInt(p.containerId);
        buf.writeBoolean(p.formed);
        buf.writeBoolean(p.online);
        buf.writeVarInt(p.speedTierRank);
        buf.writeVarInt(p.parallelTierRank);
        buf.writeVarInt(p.threadTierRank);
        buf.writeVarInt(p.activeThreadCount);
        buf.writeUtf(p.maxThreadsStr, 64);
        buf.writeVarInt(p.patternUnitCount);
        buf.writeVarInt(p.totalPatternSlots);
        buf.writeVarInt(p.moduleUnitCount);
        buf.writeUtf(p.networkEnergyStoredStr, 16384);
        buf.writeUtf(p.networkEnergyMaxStr, 16384);
        buf.writeUtf(p.minReservedAeStr, 16384);
        buf.writeBoolean(p.showVfx);
        buf.writeBoolean(p.fullFathomless);
        buf.writeBoolean(p.fullGenesis);
        buf.writeUtf(p.failureMessage, 512);
        buf.writeVarInt(p.activeTasks.size());
        for (TaskEntry task : p.activeTasks) {
            task.write(buf);
        }
        buf.writeUtf(p.byproductCraftAccumStr, 64);
        buf.writeVarInt(p.byproductCraftInterval);
        buf.writeBoolean(p.hasMultiplicationUnit);
        buf.writeBoolean(p.hasLightningMatrixUnit);
    }

    private static SyncPermafrostPantheonGuiPayload read(RegistryFriendlyByteBuf buf) {
        int containerId = buf.readVarInt();
        boolean formed = buf.readBoolean();
        boolean online = buf.readBoolean();
        int speedRank = buf.readVarInt();
        int parallelRank = buf.readVarInt();
        int threadRank = buf.readVarInt();
        int activeThreads = buf.readVarInt();
        String maxThreadsStr = buf.readUtf(64);
        int patternUnits = buf.readVarInt();
        int patternSlots = buf.readVarInt();
        int moduleUnits = buf.readVarInt();
        String energyStored = buf.readUtf(16384);
        String energyMax = buf.readUtf(16384);
        String minReserved = buf.readUtf(16384);
        boolean showVfx = buf.readBoolean();
        boolean fullFathomless = buf.readBoolean();
        boolean fullGenesis = buf.readBoolean();
        String fail = buf.readUtf(512);
        int count = Math.min(64, Math.max(0, buf.readVarInt()));
        List<TaskEntry> tasks = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            tasks.add(TaskEntry.read(buf));
        }
        return new SyncPermafrostPantheonGuiPayload(
                containerId, formed, online, speedRank, parallelRank, threadRank,
                activeThreads, maxThreadsStr, patternUnits, patternSlots, moduleUnits,
                energyStored, energyMax, minReserved, showVfx, fullFathomless, fullGenesis, fail, tasks,
                buf.readUtf(64),
                buf.readVarInt(),
                buf.readBoolean(),
                buf.readBoolean()
        );
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncPermafrostPantheonGuiPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = Minecraft.getInstance().player;
            if (player != null && player.containerMenu instanceof PermafrostPantheonControllerMenu menu
                    && menu.containerId == payload.containerId()) {
                menu.applyTelemetry(payload);
            }
        });
    }
}
