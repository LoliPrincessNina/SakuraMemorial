package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.menu.SakuraMemorialDriveMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Adjusts priority on the 40-slot Sakura Memorial Drive from the client screen.
 */
public record AdjustDrivePriorityPayload(int containerId, int delta) implements CustomPacketPayload {

    public static final Type<AdjustDrivePriorityPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "adjust_drive_priority")
    );

    public static final StreamCodec<ByteBuf, AdjustDrivePriorityPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            AdjustDrivePriorityPayload::containerId,
            ByteBufCodecs.VAR_INT,
            AdjustDrivePriorityPayload::delta,
            AdjustDrivePriorityPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AdjustDrivePriorityPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof SakuraMemorialDriveMenu menu
                    && menu.containerId == payload.containerId()) {
                var drive = menu.getBlockEntity();
                long next = (long) drive.getPriority() + (long) payload.delta();
                int clamped = (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, next));
                drive.setPriority(clamped);
            }
        });
    }
}
