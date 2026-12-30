package com.sakurarina.sakuramemorial.network;

import appeng.api.networking.IGrid;
import appeng.api.stacks.AEKey;
import appeng.menu.me.crafting.CraftConfirmMenu;
import appeng.menu.me.crafting.CraftingCPUMenu;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity;
import com.sakurarina.sakuramemorial.menu.SomniumCraftConfirmMenu;
import com.sakurarina.sakuramemorial.menu.SomniumPlanisphereControllerMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Cohesive network payloads for the <b>Somnium Planisphere</b> exclusive Confirm-Order GUI
 * ({@code 330×260}) and lightweight client hooks on vanilla/ECO AE2 crafting screens.
 */
public final class SomniumCraftingPayloads {

    private SomniumCraftingPayloads() {
    }

    // ==================== Open Confirm-Order Console (C2S) ====================

    public record OpenOrderPayload(int sourceMode) implements CustomPacketPayload {
        public static final int FROM_TERMINAL_CONFIRM = 0;
        public static final int FROM_TERMINAL_STATUS = 1;
        public static final int AUTO_IF_SOLE_OR_ONLY_FITTING = 2;
        public static final int AUTO_STATUS_IF_SOLE = 3;

        public static final Type<OpenOrderPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "somnium_open_order"));

        public static final StreamCodec<RegistryFriendlyByteBuf, OpenOrderPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, p) -> buf.writeVarInt(p.sourceMode),
                        buf -> new OpenOrderPayload(buf.readVarInt())
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(OpenOrderPayload payload, IPayloadContext context) {
            context.enqueueWork(() -> {
                if (!(context.player() instanceof ServerPlayer sp)) return;
                IGrid grid = resolveGridFromMenu(sp.containerMenu);
                if (grid == null) return;
                SomniumPlanisphereControllerBlockEntity target = findBestPlanisphere(grid);
                if (target == null) {
                    if (payload.sourceMode != AUTO_IF_SOLE_OR_ONLY_FITTING
                            && payload.sourceMode != AUTO_STATUS_IF_SOLE) {
                        sp.displayClientMessage(
                                net.minecraft.network.chat.Component.translatable("message.sakuramemorial.planisphere.none_online"),
                                true
                        );
                    }
                    return;
                }

                if (payload.sourceMode == AUTO_STATUS_IF_SOLE) {
                    boolean hasOtherCpu = false;
                    for (appeng.api.networking.crafting.ICraftingCPU cpu : grid.getCraftingService().getCpus()) {
                        if (!(cpu instanceof com.sakurarina.sakuramemorial.ae2.crafting.ISomniumCraftingCpu)) {
                            hasOtherCpu = true;
                            break;
                        }
                    }
                    if (!hasOtherCpu) {
                        sp.openMenu(target, target.getBlockPos());
                    }
                    return;
                }

                if (payload.sourceMode == FROM_TERMINAL_STATUS) {
                    sp.openMenu(target, target.getBlockPos());
                    return;
                }

                if (payload.sourceMode == AUTO_IF_SOLE_OR_ONLY_FITTING) {
                    if (!(sp.containerMenu instanceof CraftConfirmMenu ccm)) {
                        return;
                    }
                    long requiredBytes = resolveRequiredBytes(ccm);
                    boolean hasOtherCpu = false;
                    boolean otherCpuCanFit = false;
                    for (appeng.api.networking.crafting.ICraftingCPU cpu : grid.getCraftingService().getCpus()) {
                        if (cpu instanceof com.sakurarina.sakuramemorial.ae2.crafting.ISomniumCraftingCpu) {
                            continue;
                        }
                        hasOtherCpu = true;
                        if (requiredBytes > 0L && cpu.getAvailableStorage() >= requiredBytes) {
                            otherCpuCanFit = true;
                            break;
                        }
                    }
                    boolean shouldRedirect = !hasOtherCpu || (requiredBytes > 0L && !otherCpuCanFit);
                    if (!shouldRedirect) {
                        return;
                    }
                }

                AEKey what = null;
                long amount = 1L;
                @Nullable Runnable returnToOrigin = null;
                if (sp.containerMenu instanceof CraftConfirmMenu ccm) {
                    appeng.api.storage.ISubMenuHost originHost = ccm.getHost();
                    if (originHost != null) {
                        final appeng.menu.ISubMenu originSubMenu = ccm;
                        returnToOrigin = () -> originHost.returnToMainMenu(sp, originSubMenu);
                    }
                    what = readField(ccm, "whatToCraft", AEKey.class);
                    Integer amt = readField(ccm, "amount", Integer.class);
                    if (amt != null && amt > 0) {
                        amount = amt;
                    }
                    if (what == null && ccm.getPlan() != null && !ccm.getPlan().getEntries().isEmpty()) {
                        // Fall back cleanly if AE2 plan was already produced
                        var plan = readField(ccm, "result", appeng.api.networking.crafting.ICraftingPlan.class);
                        if (plan != null && plan.finalOutput() != null) {
                            what = plan.finalOutput().what();
                            amount = Math.max(1L, plan.finalOutput().amount());
                        }
                    }
                }
                target.openOrderConsole(sp, what, amount, returnToOrigin);
            });
        }
    }

    // ==================== Confirm-Order Control (C2S) ====================

    public record ControlOrderPayload(
            int containerId,
            int action,
            int indexOrFlag,
            long amount,
            String searchQuery,
            String amountBig
    ) implements CustomPacketPayload {
        public ControlOrderPayload(int containerId, int action, int indexOrFlag, long amount, String searchQuery) {
            this(containerId, action, indexOrFlag, amount, searchQuery, "");
        }

        public java.math.BigInteger resolveAmountBig() {
            if (amountBig != null && !amountBig.isEmpty()) {
                try {
                    java.math.BigInteger bi = new java.math.BigInteger(amountBig);
                    if (bi.signum() > 0) {
                        return bi;
                    }
                } catch (NumberFormatException ignored) {
                }
            }
            return java.math.BigInteger.valueOf(Math.max(1L, amount));
        }

        public static final int ACTION_SELECT_CRAFTABLE = 0;
        public static final int ACTION_SET_AMOUNT = 1;
        public static final int ACTION_TOGGLE_CYCLES = 2;
        public static final int ACTION_REPLAN = 3;
        public static final int ACTION_START_JOB = 4;
        public static final int ACTION_SET_SEARCH = 5;
        public static final int ACTION_BACK_TO_STATUS = 6;

        public static final Type<ControlOrderPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "somnium_control_order"));

        public static final StreamCodec<RegistryFriendlyByteBuf, ControlOrderPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, p) -> {
                            buf.writeVarInt(p.containerId);
                            buf.writeVarInt(p.action);
                            buf.writeVarInt(p.indexOrFlag);
                            buf.writeVarLong(p.amount);
                            buf.writeUtf(p.searchQuery, 128);
                            buf.writeUtf(p.amountBig != null ? p.amountBig : "", 16384);
                        },
                        buf -> new ControlOrderPayload(
                                buf.readVarInt(),
                                buf.readVarInt(),
                                buf.readVarInt(),
                                buf.readVarLong(),
                                buf.readUtf(128),
                                buf.readUtf(16384)
                        )
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(ControlOrderPayload payload, IPayloadContext context) {
            context.enqueueWork(() -> {
                if (!(context.player() instanceof ServerPlayer sp)) return;
                if (sp.containerMenu instanceof SomniumCraftConfirmMenu menu
                        && menu.containerId == payload.containerId) {
                    menu.handleAction(sp, payload);
                }
            });
        }
    }

    // ==================== Confirm-Order Snapshot (S2C) ====================

    public record SyncOrderPayload(
            int containerId,
            boolean hasTarget,
            ItemStack targetIcon,
            String targetName,
            long requestedAmount,
            long deliveredAmount,
            boolean allowCycles,
            boolean cyclicPlan,
            boolean zeroDeltaCycle,
            boolean simulation,
            long planBytes,
            long availBytes,
            boolean infiniteStorage,
            boolean genesisStorage,
            int parallelTierRank,
            String statusMessage,
            List<ReportRow> reportRows,
            List<CycleRow> cycleRows,
            List<CraftableRow> craftables,
            String requestedAmountBig,
            String deliveredAmountBig,
            String planBytesBig
    ) implements CustomPacketPayload {

        public record ReportRow(
                @Nullable AEKey key,
                ItemStack icon,
                String name,
                long stored,
                long craft,
                long missing,
                String storedBig,
                String craftBig,
                String missingBig
        ) {
            public ReportRow(@Nullable AEKey key, ItemStack icon, String name, long stored, long craft, long missing) {
                this(key, icon, name, stored, craft, missing,
                        Long.toString(stored), Long.toString(craft), Long.toString(missing));
            }

            void write(RegistryFriendlyByteBuf buf) {
                buf.writeBoolean(key != null);
                if (key != null) {
                    AEKey.writeKey(buf, key);
                }
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, icon);
                buf.writeUtf(name, 160);
                buf.writeVarLong(stored);
                buf.writeVarLong(craft);
                buf.writeVarLong(missing);
                buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(storedBig, 16000), 16384);
                buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(craftBig, 16000), 16384);
                buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(missingBig, 16000), 16384);
            }

            static ReportRow read(RegistryFriendlyByteBuf buf) {
                AEKey key = buf.readBoolean() ? AEKey.readKey(buf) : null;
                return new ReportRow(
                        key,
                        ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                        buf.readUtf(160),
                        buf.readVarLong(),
                        buf.readVarLong(),
                        buf.readVarLong(),
                        buf.readUtf(16384),
                        buf.readUtf(16384),
                        buf.readUtf(16384)
                );
            }
        }

        public record CycleRow(
                @Nullable AEKey anchorKey,
                ItemStack anchorIcon,
                String anchorName,
                long seedRequired,
                long loopCount,
                long netDelta,
                int stepCount,
                boolean zeroDelta,
                String chainSummary
        ) {
            void write(RegistryFriendlyByteBuf buf) {
                buf.writeBoolean(anchorKey != null);
                if (anchorKey != null) {
                    AEKey.writeKey(buf, anchorKey);
                }
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, anchorIcon);
                buf.writeUtf(anchorName, 128);
                buf.writeVarLong(seedRequired);
                buf.writeVarLong(loopCount);
                buf.writeVarLong(netDelta);
                buf.writeVarInt(stepCount);
                buf.writeBoolean(zeroDelta);
                buf.writeUtf(chainSummary, 256);
            }

            static CycleRow read(RegistryFriendlyByteBuf buf) {
                AEKey key = buf.readBoolean() ? AEKey.readKey(buf) : null;
                return new CycleRow(
                        key,
                        ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                        buf.readUtf(128),
                        buf.readVarLong(),
                        buf.readVarLong(),
                        buf.readVarLong(),
                        buf.readVarInt(),
                        buf.readBoolean(),
                        buf.readUtf(256)
                );
            }
        }

        public record CraftableRow(int index, @Nullable AEKey key, ItemStack icon, String name) {
            void write(RegistryFriendlyByteBuf buf) {
                buf.writeVarInt(index);
                buf.writeBoolean(key != null);
                if (key != null) {
                    AEKey.writeKey(buf, key);
                }
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, icon);
                buf.writeUtf(name, 128);
            }

            static CraftableRow read(RegistryFriendlyByteBuf buf) {
                int idx = buf.readVarInt();
                AEKey key = buf.readBoolean() ? AEKey.readKey(buf) : null;
                return new CraftableRow(
                        idx,
                        key,
                        ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                        buf.readUtf(128)
                );
            }
        }

        public static final Type<SyncOrderPayload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "somnium_sync_order"));

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncOrderPayload> STREAM_CODEC =
                StreamCodec.of(SyncOrderPayload::write, SyncOrderPayload::read);

        private static void write(RegistryFriendlyByteBuf buf, SyncOrderPayload p) {
            buf.writeVarInt(p.containerId);
            buf.writeBoolean(p.hasTarget);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, p.targetIcon);
            buf.writeUtf(p.targetName, 160);
            buf.writeVarLong(p.requestedAmount);
            buf.writeVarLong(p.deliveredAmount);
            buf.writeBoolean(p.allowCycles);
            buf.writeBoolean(p.cyclicPlan);
            buf.writeBoolean(p.zeroDeltaCycle);
            buf.writeBoolean(p.simulation);
            buf.writeVarLong(p.planBytes);
            buf.writeVarLong(p.availBytes);
            buf.writeBoolean(p.infiniteStorage);
            buf.writeBoolean(p.genesisStorage);
            buf.writeVarInt(p.parallelTierRank);
            buf.writeUtf(p.statusMessage, 256);

            buf.writeVarInt(p.reportRows.size());
            for (ReportRow r : p.reportRows) r.write(buf);
            buf.writeVarInt(p.cycleRows.size());
            for (CycleRow c : p.cycleRows) c.write(buf);
            buf.writeVarInt(p.craftables.size());
            for (CraftableRow cf : p.craftables) cf.write(buf);
            buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(p.requestedAmountBig, 16000), 16384);
            buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(p.deliveredAmountBig, 16000), 16384);
            buf.writeUtf(com.sakurarina.sakuramemorial.util.SakuraNumberParser.compactBigSyncStr(p.planBytesBig, 16000), 16384);
        }

        private static SyncOrderPayload read(RegistryFriendlyByteBuf buf) {
            int cid = buf.readVarInt();
            boolean hasTarget = buf.readBoolean();
            ItemStack icon = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            String name = buf.readUtf(160);
            long req = buf.readVarLong();
            long del = buf.readVarLong();
            boolean allowC = buf.readBoolean();
            boolean cyc = buf.readBoolean();
            boolean zd = buf.readBoolean();
            boolean sim = buf.readBoolean();
            long pBytes = buf.readVarLong();
            long aBytes = buf.readVarLong();
            boolean inf = buf.readBoolean();
            boolean gen = buf.readBoolean();
            int tierRank = buf.readVarInt();
            String msg = buf.readUtf(256);

            int rn = Math.min(256, Math.max(0, buf.readVarInt()));
            List<ReportRow> reports = new ArrayList<>(rn);
            for (int i = 0; i < rn; i++) reports.add(ReportRow.read(buf));

            int cn = Math.min(64, Math.max(0, buf.readVarInt()));
            List<CycleRow> cycles = new ArrayList<>(cn);
            for (int i = 0; i < cn; i++) cycles.add(CycleRow.read(buf));

            int fn = Math.min(128, Math.max(0, buf.readVarInt()));
            List<CraftableRow> craftables = new ArrayList<>(fn);
            for (int i = 0; i < fn; i++) craftables.add(CraftableRow.read(buf));

            String reqBig = buf.readUtf(16384);
            String delBig = buf.readUtf(16384);
            String pBytesBig = buf.readUtf(16384);

            return new SyncOrderPayload(
                    cid, hasTarget, icon, name, req, del, allowC, cyc, zd, sim,
                    pBytes, aBytes, inf, gen, tierRank, msg, reports, cycles, craftables,
                    reqBig, delBig, pBytesBig
            );
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncOrderPayload payload, IPayloadContext context) {
            context.enqueueWork(() -> {
                var player = Minecraft.getInstance().player;
                if (player != null && player.containerMenu instanceof SomniumCraftConfirmMenu menu
                        && menu.containerId == payload.containerId) {
                    menu.applySnapshot(payload);
                }
            });
        }
    }

    // ==================== Helpers ====================

    @Nullable
    private static IGrid resolveGridFromMenu(Object menu) {
        if (menu instanceof SomniumPlanisphereControllerMenu spm) {
            return spm.getBlockEntity().getMainNode().getGrid();
        }
        if (menu instanceof CraftingCPUMenu cpuMenu) {
            try {
                var m = CraftingCPUMenu.class.getDeclaredMethod("getGrid");
                m.setAccessible(true);
                return (IGrid) m.invoke(cpuMenu);
            } catch (Exception ignored) {
            }
        }
        if (menu instanceof CraftConfirmMenu ccm) {
            try {
                var m = CraftConfirmMenu.class.getDeclaredMethod("getGrid");
                m.setAccessible(true);
                return (IGrid) m.invoke(ccm);
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    @Nullable
    private static SomniumPlanisphereControllerBlockEntity findBestPlanisphere(IGrid grid) {
        SomniumPlanisphereControllerBlockEntity best = null;
        for (SomniumPlanisphereControllerBlockEntity ctrl : grid.getMachines(SomniumPlanisphereControllerBlockEntity.class)) {
            if (ctrl != null && ctrl.isFormed() && ctrl.isGridOnline()) {
                if (best == null || ctrl.getEffectiveParallelBig().compareTo(best.getEffectiveParallelBig()) > 0) {
                    best = ctrl;
                }
            }
        }
        return best;
    }

    private static long resolveRequiredBytes(CraftConfirmMenu ccm) {
        var result = readField(ccm, "result", appeng.api.networking.crafting.ICraftingPlan.class);
        if (result != null) {
            return Math.max(0L, result.bytes());
        }
        var summary = ccm.getPlan();
        if (summary != null) {
            return Math.max(0L, summary.getUsedBytes());
        }
        return -1L;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static <T> T readField(Object obj, String name, Class<T> type) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            Object v = f.get(obj);
            return type.isInstance(v) ? (T) v : null;
        } catch (Exception ignored) {
            return null;
        }
    }
}
