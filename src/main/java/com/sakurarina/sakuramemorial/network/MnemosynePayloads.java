package com.sakurarina.sakuramemorial.network;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.IStorageProvider;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.MnemosyneNodeBlockEntity;
import com.sakurarina.sakuramemorial.event.MnemosyneWirelessEvents;
import com.sakurarina.sakuramemorial.menu.MnemosyneCoreMenu;
import com.sakurarina.sakuramemorial.menu.MnemosyneIoPortMenu;
import com.sakurarina.sakuramemorial.menu.MnemosyneLecternMenu;
import com.sakurarina.sakuramemorial.menu.MnemosyneUnitConfigMenu;
import com.sakurarina.sakuramemorial.worlddata.MnemosyneStorageSavedData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

/**
 * All client/server network payloads for the <b>Mnemosyne Athenaeum</b> and its wide Omniterminal.
 */
public final class MnemosynePayloads {

    private MnemosynePayloads() {
    }

    public static void register(PayloadRegistrar r) {
        r.playToClient(SyncCoreGui.TYPE, SyncCoreGui.STREAM_CODEC, SyncCoreGui::handle);
        r.playToClient(SyncIoGui.TYPE, SyncIoGui.STREAM_CODEC, SyncIoGui::handle);
        r.playToClient(SyncUnitConfig.TYPE, SyncUnitConfig.STREAM_CODEC, SyncUnitConfig::handle);
        r.playToClient(SyncLecternState.TYPE, SyncLecternState.STREAM_CODEC, SyncLecternState::handle);
        r.playToClient(SyncPatternAccess.TYPE, SyncPatternAccess.STREAM_CODEC, SyncPatternAccess::handle);
        r.playToClient(SyncManagers.TYPE, SyncManagers.STREAM_CODEC, SyncManagers::handle);
        r.playToClient(SyncLecternBigAmounts.TYPE, SyncLecternBigAmounts.STREAM_CODEC, SyncLecternBigAmounts::handle);
        r.playToClient(HighlightBlockClient.TYPE, HighlightBlockClient.STREAM_CODEC, HighlightBlockClient::handle);

        r.playToServer(ConfigureCore.TYPE, ConfigureCore.STREAM_CODEC, ConfigureCore::handle);
        r.playToServer(ConfigureNode.TYPE, ConfigureNode.STREAM_CODEC, ConfigureNode::handle);
        r.playToServer(ConfigureIoPort.TYPE, ConfigureIoPort.STREAM_CODEC, ConfigureIoPort::handle);
        r.playToServer(ConfigureUnit.TYPE, ConfigureUnit.STREAM_CODEC, ConfigureUnit::handle);
        r.playToServer(SetUnitGhostSlot.TYPE, SetUnitGhostSlot.STREAM_CODEC, SetUnitGhostSlot::handle);
        r.playToServer(LecternAction.TYPE, LecternAction.STREAM_CODEC, LecternAction::handle);
        r.playToServer(LecternGhostSlot.TYPE, LecternGhostSlot.STREAM_CODEC, LecternGhostSlot::handle);
        r.playToServer(LecternJeiTransfer.TYPE, LecternJeiTransfer.STREAM_CODEC, LecternJeiTransfer::handle);
        r.playToServer(WirelessPickBlock.TYPE, WirelessPickBlock.STREAM_CODEC, WirelessPickBlock::handle);
    }

    // ==================== S2C: Core / IO / Unit Config ====================

    public record SyncCoreGui(int containerId, String storedAe, String maxAe, String reservedAe, double powerAe, String failReason)
            implements CustomPacketPayload {
        public static final Type<SyncCoreGui> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_sync_core"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncCoreGui> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SyncCoreGui::containerId,
                ByteBufCodecs.STRING_UTF8, SyncCoreGui::storedAe,
                ByteBufCodecs.STRING_UTF8, SyncCoreGui::maxAe,
                ByteBufCodecs.STRING_UTF8, SyncCoreGui::reservedAe,
                ByteBufCodecs.DOUBLE, SyncCoreGui::powerAe,
                ByteBufCodecs.STRING_UTF8, SyncCoreGui::failReason,
                SyncCoreGui::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncCoreGui p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player().containerMenu instanceof MnemosyneCoreMenu m && m.containerId == p.containerId) {
                    m.applyServerSync(p.storedAe, p.maxAe, p.reservedAe, p.powerAe, p.failReason);
                }
            });
        }
    }

    public record SyncIoGui(int containerId, String rateStr, String effStr, String reserveStr)
            implements CustomPacketPayload {
        public static final Type<SyncIoGui> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_sync_io"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncIoGui> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, SyncIoGui::containerId,
                ByteBufCodecs.STRING_UTF8, SyncIoGui::rateStr,
                ByteBufCodecs.STRING_UTF8, SyncIoGui::effStr,
                ByteBufCodecs.STRING_UTF8, SyncIoGui::reserveStr,
                SyncIoGui::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncIoGui p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player().containerMenu instanceof MnemosyneIoPortMenu m && m.containerId == p.containerId) {
                    m.applyServerSync(p.rateStr, p.effStr, p.reserveStr);
                }
            });
        }
    }

    public record SyncUnitConfig(int containerId, List<MnemosyneUnitConfigMenu.SlotDetail> details)
            implements CustomPacketPayload {
        public static final Type<SyncUnitConfig> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_sync_unit_cfg"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncUnitConfig> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.containerId);
                    buf.writeVarInt(p.details.size());
                    for (var d : p.details) {
                        buf.writeVarInt(d.index());
                        buf.writeBoolean(d.enabled());
                        buf.writeVarLong(d.valueA());
                        buf.writeVarLong(d.valueB());
                        buf.writeVarInt(d.statusId());
                        buf.writeVarInt(d.inputReserves().size());
                        for (var r : d.inputReserves()) {
                            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, r.displayStack());
                            buf.writeVarLong(r.reserve());
                        }
                    }
                },
                buf -> {
                    int cid = buf.readVarInt();
                    int n = buf.readVarInt();
                    List<MnemosyneUnitConfigMenu.SlotDetail> list = new ArrayList<>(n);
                    for (int i = 0; i < n; i++) {
                        int idx = buf.readVarInt();
                        boolean en = buf.readBoolean();
                        long vA = buf.readVarLong();
                        long vB = buf.readVarLong();
                        int st = buf.readVarInt();
                        int rn = buf.readVarInt();
                        List<MnemosyneUnitConfigMenu.InputReserve> reserves = new ArrayList<>(rn);
                        for (int j = 0; j < rn; j++) {
                            reserves.add(new MnemosyneUnitConfigMenu.InputReserve(
                                    ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                                    buf.readVarLong()
                            ));
                        }
                        list.add(new MnemosyneUnitConfigMenu.SlotDetail(idx, en, vA, vB, st, reserves));
                    }
                    return new SyncUnitConfig(cid, list);
                }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncUnitConfig p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player().containerMenu instanceof MnemosyneUnitConfigMenu m && m.containerId == p.containerId) {
                    m.applySlotDetailsSync(p.details);
                }
            });
        }
    }

    // ==================== S2C: Omniterminal Auxiliary Sync ====================

    /**
     * Syncs non-MEStorage state for the Omniterminal: active tab, wireless state, Apothic params,
     * enchanting 3-tier previews, pattern encoding ghost grids, cell workbench 63 config filters,
     * anvil XP cost, stonecutter previews, loom patterns, and wonderland/pantheon upload availability.
     */
    public record SyncLecternState(
            int containerId,
            int activeTab,
            boolean hasAthenaeumCore,
            boolean hasApothic,
            long lapisCount,
            long meBlankPatternCount,
            int patternMode,
            boolean substitute,
            boolean substituteFluids,
            boolean canUploadWonderland,
            boolean canUploadPantheon,
            boolean canUploadQuantum,
            int anvilCost,
            boolean selfSelectEnchant,
            int[] enchantCosts,
            String[] enchantClues,
            String apothicCsv,
            int stonecutterCount,
            List<ItemStack> stonecutterPreviews,
            int loomPatternCount,
            List<String> loomPatternNames,
            List<ItemStack> patternInputStacks,
            List<ItemStack> patternOutputStacks,
            List<ItemStack> cellConfigStacks,
            int cellFuzzyOrdinal,
            boolean cellKeepCopyMode,
            boolean wirelessRestock,
            boolean wirelessStow,
            boolean wirelessPickBlock,
            int wirelessMagnetMode,
            boolean hasMagnetCard
    ) implements CustomPacketPayload {
        public static final Type<SyncLecternState> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_sync_lectern_v2"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncLecternState> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.containerId);
                    buf.writeVarInt(p.activeTab);
                    buf.writeBoolean(p.hasAthenaeumCore);
                    buf.writeBoolean(p.hasApothic);
                    buf.writeVarLong(p.lapisCount);
                    buf.writeVarLong(p.meBlankPatternCount);
                    buf.writeVarInt(p.patternMode);
                    buf.writeBoolean(p.substitute);
                    buf.writeBoolean(p.substituteFluids);
                    buf.writeBoolean(p.canUploadWonderland);
                    buf.writeBoolean(p.canUploadPantheon);
                    buf.writeBoolean(p.canUploadQuantum);
                    buf.writeVarInt(p.anvilCost);
                    buf.writeBoolean(p.selfSelectEnchant);
                    for (int i = 0; i < 3; i++) {
                        buf.writeVarInt(i < p.enchantCosts.length ? p.enchantCosts[i] : 0);
                        buf.writeUtf(i < p.enchantClues.length && p.enchantClues[i] != null ? p.enchantClues[i] : "");
                    }
                    buf.writeUtf(p.apothicCsv == null ? "" : p.apothicCsv);
                    buf.writeVarInt(p.stonecutterCount);
                    writeStackList(buf, p.stonecutterPreviews);
                    buf.writeVarInt(p.loomPatternCount);
                    buf.writeVarInt(p.loomPatternNames.size());
                    for (String s : p.loomPatternNames) buf.writeUtf(s);
                    writeStackList(buf, p.patternInputStacks);
                    writeStackList(buf, p.patternOutputStacks);
                    writeStackList(buf, p.cellConfigStacks);
                    buf.writeVarInt(p.cellFuzzyOrdinal);
                    buf.writeBoolean(p.cellKeepCopyMode);
                    buf.writeBoolean(p.wirelessRestock);
                    buf.writeBoolean(p.wirelessStow);
                    buf.writeBoolean(p.wirelessPickBlock);
                    buf.writeVarInt(p.wirelessMagnetMode);
                    buf.writeBoolean(p.hasMagnetCard);
                },
                buf -> {
                    int cid = buf.readVarInt();
                    int tab = buf.readVarInt();
                    boolean hasCore = buf.readBoolean();
                    boolean hasApoth = buf.readBoolean();
                    long lapis = buf.readVarLong();
                    long meBlankPatterns = buf.readVarLong();
                    int patMode = buf.readVarInt();
                    boolean sub = buf.readBoolean();
                    boolean subF = buf.readBoolean();
                    boolean upW = buf.readBoolean();
                    boolean upP = buf.readBoolean();
                    boolean upQ = buf.readBoolean();
                    int anvil = buf.readVarInt();
                    boolean selfEnch = buf.readBoolean();
                    int[] costs = new int[3];
                    String[] clues = new String[3];
                    for (int i = 0; i < 3; i++) {
                        costs[i] = buf.readVarInt();
                        clues[i] = buf.readUtf();
                    }
                    String apothCsv = buf.readUtf();
                    int scCount = buf.readVarInt();
                    List<ItemStack> scPre = readStackList(buf);
                    int loomCnt = buf.readVarInt();
                    int ln = buf.readVarInt();
                    List<String> loomNames = new ArrayList<>(ln);
                    for (int i = 0; i < ln; i++) loomNames.add(buf.readUtf());
                    List<ItemStack> patIn = readStackList(buf);
                    List<ItemStack> patOut = readStackList(buf);
                    List<ItemStack> cellCfg = readStackList(buf);
                    int fuzzy = buf.readVarInt();
                    boolean keepCopy = buf.readBoolean();
                    boolean restock = buf.readBoolean();
                    boolean stow = buf.readBoolean();
                    boolean pick = buf.readBoolean();
                    int mag = buf.readVarInt();
                    boolean hasMag = buf.readBoolean();
                    return new SyncLecternState(cid, tab, hasCore, hasApoth, lapis, meBlankPatterns, patMode, sub, subF,
                            upW, upP, upQ, anvil, selfEnch, costs, clues, apothCsv,
                            scCount, scPre, loomCnt, loomNames, patIn, patOut, cellCfg, fuzzy, keepCopy,
                            restock, stow, pick, mag, hasMag);
                }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncLecternState p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player().containerMenu instanceof MnemosyneLecternMenu m && m.containerId == p.containerId) {
                    m.applyLecternStateSync(p);
                }
            });
        }
    }

    public record PatternProviderView(
            long id,
            String name,
            BlockPos pos,
            String dimension,
            ItemStack icon,
            int totalSlots,
            List<ItemStack> slots
    ) {
    }

    public record SyncPatternAccess(int containerId, int showMode, List<PatternProviderView> providers)
            implements CustomPacketPayload {
        public static final Type<SyncPatternAccess> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_sync_pat_access"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncPatternAccess> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.containerId);
                    buf.writeVarInt(p.showMode);
                    buf.writeVarInt(p.providers.size());
                    for (var pv : p.providers) {
                        buf.writeVarLong(pv.id());
                        buf.writeUtf(pv.name());
                        buf.writeBlockPos(pv.pos());
                        buf.writeUtf(pv.dimension());
                        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, pv.icon());
                        buf.writeVarInt(pv.totalSlots());
                        writeStackList(buf, pv.slots());
                    }
                },
                buf -> {
                    int cid = buf.readVarInt();
                    int mode = buf.readVarInt();
                    int n = buf.readVarInt();
                    List<PatternProviderView> list = new ArrayList<>(n);
                    for (int i = 0; i < n; i++) {
                        list.add(new PatternProviderView(
                                buf.readVarLong(), buf.readUtf(), buf.readBlockPos(), buf.readUtf(),
                                ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readVarInt(), readStackList(buf)
                        ));
                    }
                    return new SyncPatternAccess(cid, mode, list);
                }
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncPatternAccess p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player().containerMenu instanceof MnemosyneLecternMenu m && m.containerId == p.containerId) {
                    m.applyPatternAccessSync(p);
                }
            });
        }
    }

    public record ManagerSlotView(
            int index,
            ItemStack displayStack,
            boolean enabled,
            long valueA,
            long valueB,
            int statusOrFlags,
            List<MnemosyneUnitConfigMenu.InputReserve> inputReserves
    ) {
        public ManagerSlotView(int index, ItemStack displayStack, boolean enabled, long valueA, long valueB, int statusOrFlags) {
            this(index, displayStack, enabled, valueA, valueB, statusOrFlags, List.of());
        }
    }

    public record ManagerUnitView(
            BlockPos pos,
            String dimension,
            String name,
            boolean external,
            List<ManagerSlotView> slots
    ) {
    }

    public record SyncManagers(
            int containerId,
            List<ManagerUnitView> requestUnits,
            List<ManagerUnitView> quantumUnits
    ) implements CustomPacketPayload {
        public static final Type<SyncManagers> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_sync_managers"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncManagers> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.containerId);
                    writeManagerList(buf, p.requestUnits);
                    writeManagerList(buf, p.quantumUnits);
                },
                buf -> new SyncManagers(buf.readVarInt(), readManagerList(buf), readManagerList(buf))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncManagers p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player().containerMenu instanceof MnemosyneLecternMenu m && m.containerId == p.containerId) {
                    m.applyManagersSync(p);
                }
            });
        }
    }

    public record HighlightBlockClient(BlockPos pos, String dimension) implements CustomPacketPayload {
        public static final Type<HighlightBlockClient> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_highlight_block"));
        public static final StreamCodec<RegistryFriendlyByteBuf, HighlightBlockClient> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, HighlightBlockClient::pos,
                ByteBufCodecs.STRING_UTF8, HighlightBlockClient::dimension,
                HighlightBlockClient::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(HighlightBlockClient p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                ResourceLocation dim = ResourceLocation.tryParse(p.dimension);
                com.sakurarina.sakuramemorial.client.render.ClientBlockHighlight.highlight(p.pos, dim, 15_000L);
            });
        }
    }

    // ==================== C2S: Core / Node / IO / Unit Config ====================

    public record ConfigureCore(BlockPos pos, int action, String value) implements CustomPacketPayload {
        public static final int ACTION_SET_RESERVE = 0;
        public static final int ACTION_TOGGLE_VFX = 1;
        public static final Type<ConfigureCore> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_cfg_core"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ConfigureCore> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, ConfigureCore::pos,
                ByteBufCodecs.VAR_INT, ConfigureCore::action,
                ByteBufCodecs.STRING_UTF8, ConfigureCore::value,
                ConfigureCore::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(ConfigureCore p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer sp)) return;
                if (sp.level().isLoaded(p.pos)
                        && sp.level().getBlockEntity(p.pos) instanceof MnemosyneAthenaeumCoreBlockEntity core) {
                    if (p.action == ACTION_SET_RESERVE) {
                        try {
                            core.setMinReservedAeEnergy(new BigInteger(p.value.trim()));
                        } catch (NumberFormatException ignored) {
                        }
                    } else if (p.action == ACTION_TOGGLE_VFX) {
                        core.setShowVfx(!core.isShowVfx());
                    }
                }
            });
        }
    }

    public record ConfigureNode(BlockPos pos, int freqId, String label) implements CustomPacketPayload {
        public static final Type<ConfigureNode> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_cfg_node"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ConfigureNode> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, ConfigureNode::pos,
                ByteBufCodecs.VAR_INT, ConfigureNode::freqId,
                ByteBufCodecs.STRING_UTF8, ConfigureNode::label,
                ConfigureNode::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(ConfigureNode p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer sp)) return;
                if (sp.level().isLoaded(p.pos)
                        && sp.level().getBlockEntity(p.pos) instanceof MnemosyneNodeBlockEntity node) {
                    node.setFrequencyId(p.freqId);
                    node.setCustomLabel(p.label);
                }
            });
        }
    }

    public record ConfigureIoPort(BlockPos pos, int action, String value) implements CustomPacketPayload {
        public static final int ACTION_SET_RATE = 0;
        public static final int ACTION_TOGGLE_DIR = 1;
        public static final int ACTION_SET_RESERVE = 2;
        public static final Type<ConfigureIoPort> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_cfg_io"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ConfigureIoPort> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, ConfigureIoPort::pos,
                ByteBufCodecs.VAR_INT, ConfigureIoPort::action,
                ByteBufCodecs.STRING_UTF8, ConfigureIoPort::value,
                ConfigureIoPort::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(ConfigureIoPort p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer sp)) return;
                if (sp.level().isLoaded(p.pos)
                        && sp.level().getBlockEntity(p.pos) instanceof MnemosyneAthenaeumUnitBlockEntity io) {
                    if (p.action == ACTION_SET_RATE) {
                        var parsedOpt = com.sakurarina.sakuramemorial.util.SakuraNumberParser.parseBigDecimal(p.value, false);
                        if (parsedOpt.isPresent()) {
                            BigInteger val = parsedOpt.get().setScale(0, java.math.RoundingMode.DOWN).toBigInteger().max(BigInteger.ONE);
                            io.setIoRatePerTickBig(val);
                        }
                    } else if (p.action == ACTION_TOGGLE_DIR) {
                        io.setIoDiskToMe(!io.isIoDiskToMe());
                    } else if (p.action == ACTION_SET_RESERVE && io.getOwnerCore() != null) {
                        try {
                            io.getOwnerCore().setMinReservedAeEnergy(new BigInteger(p.value.trim()));
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            });
        }
    }

    public record ConfigureUnit(BlockPos pos, int action, int intVal, String strVal) implements CustomPacketPayload {
        public static final int ACTION_SET_PRIORITY = 0;
        public static final int ACTION_TOGGLE_BLACKLIST = 1;
        public static final int ACTION_TOGGLE_BULK_VIEW = 2;
        public static final int ACTION_SET_OVERFLOW_RATIO = 3;
        public static final int ACTION_SET_CHANNEL_FREQ = 4;
        public static final int ACTION_SET_CHANNEL_NAME = 5;
        public static final int ACTION_PARTITION_CONTENTS = 6;
        public static final int ACTION_CLEAR_FILTERS = 7;
        public static final int ACTION_SET_OVERFLOW_THRESHOLD = 8;
        public static final int ACTION_CONFIG_REQUEST_SLOT = 9;
        public static final int ACTION_CONFIG_QUANTUM_SLOT = 10;
        public static final int ACTION_CONFIG_QUANTUM_INPUT_RESERVE = 11;

        public static final Type<ConfigureUnit> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_cfg_unit"));
        public static final StreamCodec<RegistryFriendlyByteBuf, ConfigureUnit> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, ConfigureUnit::pos,
                ByteBufCodecs.VAR_INT, ConfigureUnit::action,
                ByteBufCodecs.VAR_INT, ConfigureUnit::intVal,
                ByteBufCodecs.STRING_UTF8, ConfigureUnit::strVal,
                ConfigureUnit::new
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(ConfigureUnit p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer sp) || !(sp.level() instanceof ServerLevel sl)) return;
                if (!sl.isLoaded(p.pos)
                        || !(sl.getBlockEntity(p.pos) instanceof MnemosyneAthenaeumUnitBlockEntity unit)) {
                    return;
                }
                switch (p.action) {
                    case ACTION_SET_CHANNEL_FREQ -> unit.setChannelFreqId(p.intVal);
                    case ACTION_SET_CHANNEL_NAME -> unit.setChannelName(p.strVal);
                    case ACTION_SET_PRIORITY -> {
                        var saved = MnemosyneStorageSavedData.get(sl.getServer());
                        saved.getOrCreate(unit.getOrCreateStorageId()).priority = p.intVal;
                        saved.markDirty();
                        if (unit.getOwnerCore() != null) {
                            unit.getOwnerCore().markStructureDirty();
                            IStorageProvider.requestUpdate(unit.getOwnerCore().getMainNode());
                        }
                    }
                    case ACTION_TOGGLE_BLACKLIST -> {
                        var saved = MnemosyneStorageSavedData.get(sl.getServer());
                        var rec = saved.getOrCreate(unit.getOrCreateStorageId());
                        rec.blacklistMode = !rec.blacklistMode;
                        saved.markDirty();
                    }
                    case ACTION_TOGGLE_BULK_VIEW -> {
                        var saved = MnemosyneStorageSavedData.get(sl.getServer());
                        var rec = saved.getOrCreate(unit.getOrCreateStorageId());
                        rec.bulkCompressedView = !rec.bulkCompressedView;
                        saved.markDirty();
                        if (unit.getOwnerCore() != null) {
                            IStorageProvider.requestUpdate(unit.getOwnerCore().getMainNode());
                        }
                    }
                    case ACTION_SET_OVERFLOW_RATIO -> {
                        var saved = MnemosyneStorageSavedData.get(sl.getServer());
                        var rec = saved.getOrCreate(unit.getOrCreateStorageId());
                        rec.overflowConvertRatio = Math.max(1L, p.intVal);
                        saved.markDirty();
                    }
                    case ACTION_PARTITION_CONTENTS -> {
                        if (sp.containerMenu instanceof MnemosyneUnitConfigMenu m && p.pos.equals(m.getPos())) {
                            m.partitionFromContents();
                        }
                    }
                    case ACTION_CLEAR_FILTERS -> {
                        if (sp.containerMenu instanceof MnemosyneUnitConfigMenu m && p.pos.equals(m.getPos())) {
                            m.clearFilters();
                        }
                    }
                    case ACTION_SET_OVERFLOW_THRESHOLD -> {
                        if (sp.containerMenu instanceof MnemosyneUnitConfigMenu m && p.pos.equals(m.getPos())) {
                            try {
                                m.setOverflowSlotThreshold(p.intVal, Long.parseLong(p.strVal.trim()));
                            } catch (NumberFormatException ignored) {
                            }
                        }
                    }
                    case ACTION_CONFIG_REQUEST_SLOT -> {
                        if (sp.containerMenu instanceof MnemosyneUnitConfigMenu m && p.pos.equals(m.getPos())) {
                            String[] parts = p.strVal.split(",");
                            if (parts.length == 3) {
                                try {
                                    m.configureRequestSlot(p.intVal, "1".equals(parts[0]),
                                            Long.parseLong(parts[1]), Long.parseLong(parts[2]));
                                } catch (NumberFormatException ignored) {
                                }
                            }
                        }
                    }
                    case ACTION_CONFIG_QUANTUM_SLOT -> {
                        if (sp.containerMenu instanceof MnemosyneUnitConfigMenu m && p.pos.equals(m.getPos())) {
                            String[] parts = p.strVal.split(",");
                            if (parts.length == 2) {
                                try {
                                    m.configureQuantumSlot(p.intVal, "1".equals(parts[0]), Long.parseLong(parts[1]));
                                } catch (NumberFormatException ignored) {
                                }
                            }
                        }
                    }
                    case ACTION_CONFIG_QUANTUM_INPUT_RESERVE -> {
                        if (sp.containerMenu instanceof MnemosyneUnitConfigMenu m && p.pos.equals(m.getPos())) {
                            String[] parts = p.strVal.split(",");
                            if (parts.length == 2) {
                                try {
                                    m.configureQuantumInputReserve(p.intVal, Integer.parseInt(parts[0]), Long.parseLong(parts[1]));
                                } catch (NumberFormatException ignored) {
                                }
                            }
                        }
                    }
                    default -> {}
                }
            });
        }
    }

    public record SetUnitGhostSlot(int containerId, int slotIndex, GenericStack stack) implements CustomPacketPayload {
        public static final Type<SetUnitGhostSlot> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_unit_ghost"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SetUnitGhostSlot> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.containerId);
                    buf.writeVarInt(p.slotIndex);
                    GenericStack.writeBuffer(p.stack, buf);
                },
                buf -> new SetUnitGhostSlot(buf.readVarInt(), buf.readVarInt(), GenericStack.readBuffer(buf))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SetUnitGhostSlot p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer sp
                        && sp.containerMenu instanceof MnemosyneUnitConfigMenu m
                        && m.containerId == p.containerId) {
                    m.applyGhostGenericStack(p.slotIndex, p.stack, sp);
                }
            });
        }
    }

    // ==================== C2S: Omniterminal Actions ====================

    public record LecternAction(int action, int intArg, String strArg, ItemStack stackArg)
            implements CustomPacketPayload {
        public static final int ACT_SWITCH_TAB = 0;
        public static final int ACT_ENCODE_PATTERN = 1;
        public static final int ACT_CLEAR_CRAFT_TO_ME = 2;
        public static final int ACT_CLEAR_CRAFT_TO_INV = 3;
        public static final int ACT_SET_ANVIL_NAME = 4;
        public static final int ACT_STONECUT_IDX = 5;
        public static final int ACT_ENCHANT_VANILLA = 6;
        public static final int ACT_ENCHANT_SELF = 7;
        public static final int ACT_TOGGLE_ENCH_MODE = 8;
        public static final int ACT_SET_APOTHIC = 9;
        public static final int ACT_SAVE_PRESET = 10;
        public static final int ACT_LOAD_PRESET = 11;
        public static final int ACT_SET_PATTERN_MODE = 12;
        public static final int ACT_TOGGLE_SUBSTITUTE = 13;
        public static final int ACT_TOGGLE_FLUID_SUBSTITUTE = 14;
        public static final int ACT_CLEAR_PATTERN_GRID = 15;
        public static final int ACT_CYCLE_PRIMARY_OUTPUT = 16;
        public static final int ACT_UPLOAD_PATTERN = 17; // intArg: 0=Wonderland, 1=Pantheon, 2=QuantumCrafter
        public static final int ACT_PAT_ACCESS_CLICK = 18; // intArg=slotIdx, strArg=providerId + "," + shift
        public static final int ACT_PAT_ACCESS_SHOW_MODE = 19;
        public static final int ACT_HIGHLIGHT_POS = 20; // strArg = "x,y,z,dim"
        public static final int ACT_CELL_WB_PARTITION = 21;
        public static final int ACT_CELL_WB_CLEAR = 22;
        public static final int ACT_CELL_WB_FUZZY = 23;
        public static final int ACT_CELL_WB_COPY_MODE = 24;
        public static final int ACT_LOOM_SELECT = 25;
        public static final int ACT_MGR_REQUEST_CLICK_TARGET = 26; // intArg=slot, strArg="x,y,z,ext"
        public static final int ACT_MGR_REQUEST_CONFIG = 27; // intArg=slot, strArg="x,y,z,ext,en,th,batch"
        public static final int ACT_MGR_QUANTUM_CLICK_SLOT = 28; // intArg=slot, strArg="x,y,z,ext"
        public static final int ACT_MGR_QUANTUM_CONFIG = 29; // intArg=slot, strArg="x,y,z,ext,en,keep,toggled"
        public static final int ACT_WIRELESS_TOGGLE = 30; // intArg: 0=restock, 1=stow, 2=pickBlock, 3=cycleMagnet
        public static final int ACT_CLEAR_TRASH = 31;
        public static final int ACT_MGR_QUANTUM_INPUT_RESERVE = 33; // intArg=slot, strArg="x,y,z,ext,inputIdx,reserve"
        public static final int ACT_SCALE_PROCESSING_PATTERN = 32; // intArg: +N multiply, -N divide; strArg: "force" for quotient shrink
        public static final int ACT_CONVERT_ADDON_PATTERN = 34; // intArg: 0=AdvAE, 1=AE2CS, 2=AE2LT, 3=UselessMod

        public static final Type<LecternAction> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_lectern_act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, LecternAction> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.action);
                    buf.writeVarInt(p.intArg);
                    buf.writeUtf(p.strArg == null ? "" : p.strArg);
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, p.stackArg == null ? ItemStack.EMPTY : p.stackArg);
                },
                buf -> new LecternAction(
                        buf.readVarInt(),
                        buf.readVarInt(),
                        buf.readUtf(),
                        ItemStack.OPTIONAL_STREAM_CODEC.decode(buf)
                )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(LecternAction p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer sp)) return;
                if (!(sp.containerMenu instanceof MnemosyneLecternMenu m)) return;
                m.handleClientAction(sp, p);
            });
        }
    }

    /**
     * C2S ghost-slot edit for Pattern Encoding inputs/outputs, Cell Workbench 63 config slots, or Request Manager target.
     * targetKind: 0 = Pattern Input, 1 = Pattern Output, 2 = Cell Workbench Config, 3 = Adjust Pattern Input Amount, 4 = Adjust Pattern Output Amount.
     */
    public record LecternGhostSlot(int targetKind, int slotIndex, @org.jetbrains.annotations.Nullable GenericStack stack, long amountArg)
            implements CustomPacketPayload {
        public static final Type<LecternGhostSlot> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_lectern_ghost"));
        public static final StreamCodec<RegistryFriendlyByteBuf, LecternGhostSlot> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeVarInt(p.targetKind);
                    buf.writeVarInt(p.slotIndex);
                    buf.writeBoolean(p.stack != null);
                    if (p.stack != null) {
                        GenericStack.writeBuffer(p.stack, buf);
                    }
                    buf.writeVarLong(p.amountArg);
                },
                buf -> new LecternGhostSlot(
                        buf.readVarInt(),
                        buf.readVarInt(),
                        buf.readBoolean() ? GenericStack.readBuffer(buf) : null,
                        buf.readVarLong()
                )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(LecternGhostSlot p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer sp && sp.containerMenu instanceof MnemosyneLecternMenu m) {
                    m.handleGhostSlotEdit(p.targetKind, p.slotIndex, p.stack, p.amountArg);
                }
            });
        }
    }

    /**
     * C2S JEI recipe transfer packet supporting both Crafting (pulling real items from inv + ME)
     * and Pattern Encoding (populating ghost inputs/outputs and mode).
     */
    public record LecternJeiTransfer(
            boolean isPatternMode,
            int patternEncodingMode,
            List<GenericStack> inputs,
            List<GenericStack> outputs,
            boolean maxTransfer
    ) implements CustomPacketPayload {
        public static final Type<LecternJeiTransfer> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_jei_transfer"));
        public static final StreamCodec<RegistryFriendlyByteBuf, LecternJeiTransfer> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeBoolean(p.isPatternMode);
                    buf.writeVarInt(p.patternEncodingMode);
                    writeGenericList(buf, p.inputs);
                    writeGenericList(buf, p.outputs);
                    buf.writeBoolean(p.maxTransfer);
                },
                buf -> new LecternJeiTransfer(
                        buf.readBoolean(),
                        buf.readVarInt(),
                        readGenericList(buf),
                        readGenericList(buf),
                        buf.readBoolean()
                )
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(LecternJeiTransfer p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer sp && sp.containerMenu instanceof MnemosyneLecternMenu m) {
                    m.handleJeiRecipeTransfer(sp, p);
                }
            });
        }
    }

    public record WirelessPickBlock(ItemStack wanted) implements CustomPacketPayload {
        public static final Type<WirelessPickBlock> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_pick_block"));
        public static final StreamCodec<RegistryFriendlyByteBuf, WirelessPickBlock> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, p.wanted),
                buf -> new WirelessPickBlock(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf))
        );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(WirelessPickBlock p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer sp) {
                    MnemosyneWirelessEvents.handlePickBlock(sp, p.wanted);
                }
            });
        }
    }

    // ==================== Codec Helpers ====================

    private static void writeStackList(RegistryFriendlyByteBuf buf, List<ItemStack> list) {
        buf.writeVarInt(list.size());
        for (ItemStack s : list) {
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, s == null ? ItemStack.EMPTY : s);
        }
    }

    private static List<ItemStack> readStackList(RegistryFriendlyByteBuf buf) {
        int n = buf.readVarInt();
        List<ItemStack> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            out.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
        }
        return out;
    }

    private static void writeGenericList(RegistryFriendlyByteBuf buf, List<GenericStack> list) {
        buf.writeVarInt(list.size());
        for (GenericStack gs : list) {
            buf.writeBoolean(gs != null);
            if (gs != null) {
                GenericStack.writeBuffer(gs, buf);
            }
        }
    }

    private static List<GenericStack> readGenericList(RegistryFriendlyByteBuf buf) {
        int n = buf.readVarInt();
        List<GenericStack> out = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            out.add(buf.readBoolean() ? GenericStack.readBuffer(buf) : null);
        }
        return out;
    }

    private static void writeManagerList(RegistryFriendlyByteBuf buf, List<ManagerUnitView> list) {
        buf.writeVarInt(list.size());
        for (var u : list) {
            buf.writeBlockPos(u.pos());
            buf.writeUtf(u.dimension() == null ? "" : u.dimension());
            buf.writeUtf(u.name());
            buf.writeBoolean(u.external());
            buf.writeVarInt(u.slots().size());
            for (var s : u.slots()) {
                buf.writeVarInt(s.index());
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, s.displayStack());
                buf.writeBoolean(s.enabled());
                buf.writeVarLong(s.valueA());
                buf.writeVarLong(s.valueB());
                buf.writeVarInt(s.statusOrFlags());
                buf.writeVarInt(s.inputReserves().size());
                for (var r : s.inputReserves()) {
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, r.displayStack());
                    buf.writeVarLong(r.reserve());
                }
            }
        }
    }

    private static List<ManagerUnitView> readManagerList(RegistryFriendlyByteBuf buf) {
        int n = buf.readVarInt();
        List<ManagerUnitView> list = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            BlockPos pos = buf.readBlockPos();
            String dim = buf.readUtf();
            String name = buf.readUtf();
            boolean ext = buf.readBoolean();
            int sn = buf.readVarInt();
            List<ManagerSlotView> slots = new ArrayList<>(sn);
            for (int j = 0; j < sn; j++) {
                int sIdx = buf.readVarInt();
                ItemStack disp = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
                boolean en = buf.readBoolean();
                long vA = buf.readVarLong();
                long vB = buf.readVarLong();
                int st = buf.readVarInt();
                int rn = buf.readVarInt();
                List<MnemosyneUnitConfigMenu.InputReserve> reserves = new ArrayList<>(rn);
                for (int k = 0; k < rn; k++) {
                    reserves.add(new MnemosyneUnitConfigMenu.InputReserve(
                            ItemStack.OPTIONAL_STREAM_CODEC.decode(buf),
                            buf.readVarLong()
                    ));
                }
                slots.add(new ManagerSlotView(sIdx, disp, en, vA, vB, st, reserves));
            }
            list.add(new ManagerUnitView(pos, dim, name, ext, slots));
        }
        return list;
    }

    // ==================== S2C: Side-Channel BigInteger Terminal Amounts ====================

    public record BigAmountEntry(AEKey key, BigInteger amount) {}

    public record SyncLecternBigAmounts(int containerId, boolean fullSync, List<BigAmountEntry> updates)
            implements CustomPacketPayload {
        public static final Type<SyncLecternBigAmounts> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "mnemosyne_sync_big_amounts"));
        public static final StreamCodec<RegistryFriendlyByteBuf, SyncLecternBigAmounts> STREAM_CODEC =
                StreamCodec.of(SyncLecternBigAmounts::write, SyncLecternBigAmounts::read);

        private static void write(RegistryFriendlyByteBuf buf, SyncLecternBigAmounts p) {
            buf.writeVarInt(p.containerId);
            buf.writeBoolean(p.fullSync);
            buf.writeVarInt(p.updates.size());
            for (BigAmountEntry entry : p.updates) {
                AEKey.writeKey(buf, entry.key());
                byte[] bytes = entry.amount().signum() <= 0 ? new byte[0] : entry.amount().toByteArray();
                buf.writeByteArray(bytes);
            }
        }

        private static SyncLecternBigAmounts read(RegistryFriendlyByteBuf buf) {
            int containerId = buf.readVarInt();
            boolean fullSync = buf.readBoolean();
            int count = buf.readVarInt();
            List<BigAmountEntry> updates = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                AEKey key = AEKey.readKey(buf);
                byte[] bytes = buf.readByteArray();
                BigInteger amount = bytes.length == 0 ? BigInteger.ZERO : new BigInteger(bytes);
                if (key != null) {
                    updates.add(new BigAmountEntry(key, amount));
                }
            }
            return new SyncLecternBigAmounts(containerId, fullSync, updates);
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncLecternBigAmounts p, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player().containerMenu instanceof MnemosyneLecternMenu m && m.containerId == p.containerId) {
                    m.applyBigAmountsSync(p.fullSync, p.updates);
                }
            });
        }
    }
}
