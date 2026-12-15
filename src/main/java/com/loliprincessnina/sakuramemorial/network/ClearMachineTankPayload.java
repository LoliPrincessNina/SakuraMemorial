package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.menu.SakuraMachineMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent from SakuraMachineScreen when clicking the clear (X) button under a fluid or chemical tank.
 * tankKind: 0 = input fluid, 1 = output fluid, 2 = input chemical, 3 = output chemical.
 */
public record ClearMachineTankPayload(int containerId, int tankKind) implements CustomPacketPayload {

    public static final Type<ClearMachineTankPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "clear_machine_tank")
    );

    public static final StreamCodec<ByteBuf, ClearMachineTankPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ClearMachineTankPayload::containerId,
            ByteBufCodecs.VAR_INT,
            ClearMachineTankPayload::tankKind,
            ClearMachineTankPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ClearMachineTankPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof SakuraMachineMenu menu
                    && menu.containerId == payload.containerId()
                    && menu.stillValid(player)) {
                menu.getBlockEntity().clearTank(payload.tankKind());
            }
        });
    }
}
