package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.SakuraMemorialPatternProviderMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Full 32-bit priority set/adjust payloads for the 54-slot Sakura Memorial Pattern Provider.
 */
public final class PatternProviderPriorityPayloads {

    private PatternProviderPriorityPayloads() {
    }

    public record SetPriorityPayload(int containerId, int priority) implements CustomPacketPayload {

        public static final Type<SetPriorityPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "set_pattern_provider_priority")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, SetPriorityPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, msg) -> {
                            buf.writeVarInt(msg.containerId);
                            buf.writeInt(msg.priority);
                        },
                        buf -> new SetPriorityPayload(buf.readVarInt(), buf.readInt())
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(SetPriorityPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer player)) {
                    return;
                }
                if (player.containerMenu instanceof SakuraMemorialPatternProviderMenu menu
                        && menu.containerId == msg.containerId
                        && menu.getBlockEntity() != null) {
                    menu.getBlockEntity().setPriority(msg.priority);
                } else if (player.containerMenu instanceof com.sakurarina.sakuramemorial.menu.LookingGlassPatternProviderMenu lgMenu
                        && lgMenu.containerId == msg.containerId
                        && lgMenu.getBlockEntity() != null) {
                    lgMenu.getBlockEntity().setPriority(msg.priority);
                }
            });
        }
    }

    public record AdjustPriorityPayload(int containerId, int delta) implements CustomPacketPayload {

        public static final Type<AdjustPriorityPayload> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "adjust_pattern_provider_priority")
        );

        public static final StreamCodec<RegistryFriendlyByteBuf, AdjustPriorityPayload> STREAM_CODEC =
                StreamCodec.of(
                        (buf, msg) -> {
                            buf.writeVarInt(msg.containerId);
                            buf.writeInt(msg.delta);
                        },
                        buf -> new AdjustPriorityPayload(buf.readVarInt(), buf.readInt())
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }

        public static void handle(AdjustPriorityPayload msg, IPayloadContext ctx) {
            ctx.enqueueWork(() -> {
                if (!(ctx.player() instanceof ServerPlayer player)) {
                    return;
                }
                if (player.containerMenu instanceof SakuraMemorialPatternProviderMenu menu
                        && menu.containerId == msg.containerId
                        && menu.getBlockEntity() != null) {
                    long next = (long) menu.getBlockEntity().getPriority() + (long) msg.delta;
                    int clamped = (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, next));
                    menu.getBlockEntity().setPriority(clamped);
                } else if (player.containerMenu instanceof com.sakurarina.sakuramemorial.menu.LookingGlassPatternProviderMenu lgMenu
                        && lgMenu.containerId == msg.containerId
                        && lgMenu.getBlockEntity() != null) {
                    lgMenu.getBlockEntity().adjustPriority(msg.delta);
                }
            });
        }
    }
}
