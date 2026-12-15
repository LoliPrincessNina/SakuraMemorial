package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.menu.SakuraMemorialDriveMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sets an exact integer priority value on the 40-slot Sakura Memorial Drive from the client priority input box.
 */
public record SetDrivePriorityPayload(int containerId, int priority) implements CustomPacketPayload {

    public static final Type<SetDrivePriorityPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "set_drive_priority")
    );

    public static final StreamCodec<ByteBuf, SetDrivePriorityPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SetDrivePriorityPayload::containerId,
            ByteBufCodecs.VAR_INT,
            SetDrivePriorityPayload::priority,
            SetDrivePriorityPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetDrivePriorityPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof SakuraMemorialDriveMenu menu
                    && menu.containerId == payload.containerId()) {
                menu.getBlockEntity().setPriority(payload.priority());
            }
        });
    }
}
