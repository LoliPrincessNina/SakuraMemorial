package com.sakurarina.sakuramemorial.network;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialInterfaceBlockEntity;
import com.sakurarina.sakuramemorial.menu.SakuraMemorialInterfaceMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Full long-precision payloads for synchronizing the 27 config + 27 storage slots
 * of the Sakura Memorial Interface without int truncation.
 */
public final class SakuraInterfacePayloads {

    private SakuraInterfacePayloads() {
    }

    public record SyncInterfaceSlotsPayload(
            int containerId,
            List<GenericStack> configSlots,
            List<GenericStack> storageSlots
    ) implements CustomPacketPayload {

        public static final Type<SyncInterfaceSlotsPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sync_interface_slots")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncInterfaceSlotsPayload> STREAM_CODEC =
                StreamCodec.of(SyncInterfaceSlotsPayload::encode, SyncInterfaceSlotsPayload::decode);

        private static void encode(RegistryFriendlyByteBuf buf, SyncInterfaceSlotsPayload msg) {
            buf.writeVarInt(msg.containerId);
            writeList(buf, msg.configSlots);
            writeList(buf, msg.storageSlots);
        }

        private static SyncInterfaceSlotsPayload decode(RegistryFriendlyByteBuf buf) {
            int cid = buf.readVarInt();
            List<GenericStack> cfg = readList(buf);
            List<GenericStack> st = readList(buf);
            return new SyncInterfaceSlotsPayload(cid, cfg, st);
        }

        private static void writeList(RegistryFriendlyByteBuf buf, List<GenericStack> list) {
            buf.writeVarInt(list.size());
            for (GenericStack gs : list) {
                if (gs == null || gs.what() == null || gs.amount() <= 0L) {
                    buf.writeBoolean(false);
                } else {
                    buf.writeBoolean(true);
                    AEKey.writeKey(buf, gs.what());
                    buf.writeVarLong(gs.amount());
                }
            }
        }

        private static List<GenericStack> readList(RegistryFriendlyByteBuf buf) {
            int size = Math.min(SakuraMemorialInterfaceBlockEntity.SLOT_COUNT, buf.readVarInt());
            List<GenericStack> list = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                if (!buf.readBoolean()) {
                    list.add(null);
                } else {
                    AEKey key = AEKey.readKey(buf);
                    long amt = buf.readVarLong();
                    list.add(key != null && amt > 0L ? new GenericStack(key, amt) : null);
                }
            }
            return list;
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SyncInterfaceSlotsPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() != null
                        && ctx.player().containerMenu instanceof SakuraMemorialInterfaceMenu menu
                        && menu.containerId == msg.containerId) {
                    menu.applyClientSync(msg.configSlots, msg.storageSlots);
                }
            });
        }
    }

    public record SetInterfaceConfigPayload(
            int containerId,
            int slot,
            @Nullable GenericStack stack
    ) implements CustomPacketPayload {

        public static final Type<SetInterfaceConfigPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "set_interface_config")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, SetInterfaceConfigPayload> STREAM_CODEC =
                StreamCodec.of(SetInterfaceConfigPayload::encode, SetInterfaceConfigPayload::decode);

        private static void encode(RegistryFriendlyByteBuf buf, SetInterfaceConfigPayload msg) {
            buf.writeVarInt(msg.containerId);
            buf.writeVarInt(msg.slot);
            if (msg.stack == null || msg.stack.what() == null || msg.stack.amount() <= 0L) {
                buf.writeBoolean(false);
            } else {
                buf.writeBoolean(true);
                AEKey.writeKey(buf, msg.stack.what());
                buf.writeVarLong(msg.stack.amount());
            }
        }

        private static SetInterfaceConfigPayload decode(RegistryFriendlyByteBuf buf) {
            int cid = buf.readVarInt();
            int slot = buf.readVarInt();
            GenericStack gs = null;
            if (buf.readBoolean()) {
                AEKey key = AEKey.readKey(buf);
                long amt = buf.readVarLong();
                if (key != null && amt > 0L) {
                    gs = new GenericStack(key, amt);
                }
            }
            return new SetInterfaceConfigPayload(cid, slot, gs);
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SetInterfaceConfigPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer player
                        && player.containerMenu instanceof SakuraMemorialInterfaceMenu menu
                        && menu.containerId == msg.containerId
                        && menu.getBlockEntity() != null) {
                    menu.getBlockEntity().setConfigSlot(msg.slot, msg.stack);
                }
            });
        }
    }

    public record InterfaceSlotClickPayload(
            int containerId,
            int slot,
            boolean isConfig,
            int button,
            boolean shift
    ) implements CustomPacketPayload {

        public static final Type<InterfaceSlotClickPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "interface_slot_click")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, InterfaceSlotClickPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, msg) -> {
                            buf.writeVarInt(msg.containerId);
                            buf.writeVarInt(msg.slot);
                            buf.writeBoolean(msg.isConfig);
                            buf.writeByte(msg.button);
                            buf.writeBoolean(msg.shift);
                        },
                        buf -> new InterfaceSlotClickPayload(
                                buf.readVarInt(),
                                buf.readVarInt(),
                                buf.readBoolean(),
                                buf.readByte(),
                                buf.readBoolean()
                        )
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(InterfaceSlotClickPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer player
                        && player.containerMenu instanceof SakuraMemorialInterfaceMenu menu
                        && menu.containerId == msg.containerId) {
                    menu.handleInterfaceSlotClick(player, msg.slot, msg.isConfig, msg.button, msg.shift);
                }
            });
        }
    }

    public record SetInterfacePriorityPayload(int containerId, int priority) implements CustomPacketPayload {
        public static final Type<SetInterfacePriorityPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "set_interface_priority")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, SetInterfacePriorityPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, msg) -> {
                            buf.writeVarInt(msg.containerId);
                            buf.writeInt(msg.priority);
                        },
                        buf -> new SetInterfacePriorityPayload(buf.readVarInt(), buf.readInt())
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SetInterfacePriorityPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer player
                        && player.containerMenu instanceof SakuraMemorialInterfaceMenu menu
                        && menu.containerId == msg.containerId
                        && menu.getBlockEntity() != null) {
                    menu.getBlockEntity().setPriority(msg.priority);
                }
            });
        }
    }

    public record AdjustInterfacePriorityPayload(int containerId, int delta) implements CustomPacketPayload {
        public static final Type<AdjustInterfacePriorityPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "adjust_interface_priority")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, AdjustInterfacePriorityPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, msg) -> {
                            buf.writeVarInt(msg.containerId);
                            buf.writeInt(msg.delta);
                        },
                        buf -> new AdjustInterfacePriorityPayload(buf.readVarInt(), buf.readInt())
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(AdjustInterfacePriorityPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (ctx.player() instanceof ServerPlayer player
                        && player.containerMenu instanceof SakuraMemorialInterfaceMenu menu
                        && menu.containerId == msg.containerId
                        && menu.getBlockEntity() != null) {
                    long next = (long) menu.getBlockEntity().getPriority() + (long) msg.delta;
                    int clamped = (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, next));
                    menu.getBlockEntity().setPriority(clamped);
                }
            });
        }
    }
}
