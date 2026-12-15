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
 * Sent from SakuraMachineScreen when clicking directly on a fluid or chemical tank
 * while holding a bucket, bottle/potion, fluid container, or Mekanism chemical container on the cursor.
 * - Left-click (isExtract = false): insert into tank (rejected on output tanks).
 * - Right-click (isExtract = true): extract from tank.
 * - Normal click: 1,000 mB (or 1 bucket/bottle). Shift-click: transfer as much as possible.
 */
public record InteractMachineTankPayload(
        int containerId,
        int tankKind,
        boolean isExtract,
        boolean isShift
) implements CustomPacketPayload {

    public static final Type<InteractMachineTankPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "interact_machine_tank")
    );

    public static final StreamCodec<ByteBuf, InteractMachineTankPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            InteractMachineTankPayload::containerId,
            ByteBufCodecs.VAR_INT,
            InteractMachineTankPayload::tankKind,
            ByteBufCodecs.BOOL,
            InteractMachineTankPayload::isExtract,
            ByteBufCodecs.BOOL,
            InteractMachineTankPayload::isShift,
            InteractMachineTankPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(InteractMachineTankPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof SakuraMachineMenu menu
                    && menu.containerId == payload.containerId()
                    && menu.stillValid(player)) {
                menu.getBlockEntity().interactTankWithCarriedItem(
                        player,
                        menu,
                        payload.tankKind(),
                        payload.isExtract(),
                        payload.isShift()
                );
            }
        });
    }
}
