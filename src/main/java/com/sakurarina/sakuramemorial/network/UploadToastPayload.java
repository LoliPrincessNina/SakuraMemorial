package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

/**
 * Server -> Client payload that displays a rich interactive pixel-drawn upload Toast
 * in the top-right corner of the screen (rendered above terminal GUIs and HUD).
 */
public record UploadToastPayload(
        int targetType,
        int badgeType,
        Component title,
        List<ToastLine> lines,
        int durationMs
) implements CustomPacketPayload {

    public static final int TARGET_WONDERLAND = 0;
    public static final int TARGET_PANTHEON = 1;
    public static final int TARGET_QUANTUM = 2;

    public static final int BADGE_SUCCESS = 0;
    public static final int BADGE_WARNING = 1;
    public static final int BADGE_ERROR = 2;
    public static final int BADGE_AUTO_PULL = 3;

    public static final int ICON_NONE = 0;
    public static final int ICON_AUTO_PULL = 1;
    public static final int ICON_MISSING_MODULE = 2;
    public static final int ICON_MISSING_CATALYST = 3;
    public static final int ICON_CRAFT_ORDER = 4;
    public static final int ICON_ERROR = 5;

    public record ToastLine(int iconType, Component text) {
    }

    public static final Type<UploadToastPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "upload_toast")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, UploadToastPayload> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeVarInt(msg.targetType);
                buf.writeVarInt(msg.badgeType);
                ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, msg.title);
                buf.writeVarInt(msg.lines.size());
                for (ToastLine line : msg.lines) {
                    buf.writeVarInt(line.iconType);
                    ComponentSerialization.TRUSTED_STREAM_CODEC.encode(buf, line.text);
                }
                buf.writeVarInt(msg.durationMs);
            },
            buf -> {
                int targetType = buf.readVarInt();
                int badgeType = buf.readVarInt();
                Component title = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf);
                int count = Math.min(16, Math.max(0, buf.readVarInt()));
                List<ToastLine> lines = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    int iconType = buf.readVarInt();
                    Component text = ComponentSerialization.TRUSTED_STREAM_CODEC.decode(buf);
                    lines.add(new ToastLine(iconType, text));
                }
                int durationMs = buf.readVarInt();
                return new UploadToastPayload(targetType, badgeType, title, List.copyOf(lines), durationMs);
            }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UploadToastPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> com.sakurarina.sakuramemorial.client.screen.UploadToastOverlay.pushToast(msg));
    }
}
