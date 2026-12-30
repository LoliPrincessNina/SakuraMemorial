package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.MemorialStaffData;
import com.sakurarina.sakuramemorial.item.MemorialStaffItem;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * C2S payload sent from {@link com.sakurarina.sakuramemorial.client.screen.MemorialStaffScreen}
 * to persist chain harvest toggle and chain limit on the held {@link MemorialStaffItem}.
 */
public record UpdateMemorialStaffConfigPayload(
        boolean mainHand,
        boolean chainEnabled,
        int chainLimit
) implements CustomPacketPayload {

    public static final Type<UpdateMemorialStaffConfigPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "update_memorial_staff_config"));

    public static final StreamCodec<ByteBuf, UpdateMemorialStaffConfigPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            UpdateMemorialStaffConfigPayload::mainHand,
            ByteBufCodecs.BOOL,
            UpdateMemorialStaffConfigPayload::chainEnabled,
            ByteBufCodecs.VAR_INT,
            UpdateMemorialStaffConfigPayload::chainLimit,
            UpdateMemorialStaffConfigPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateMemorialStaffConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            InteractionHand hand = payload.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack held = player.getItemInHand(hand);
            if (held.isEmpty() || !(held.getItem() instanceof MemorialStaffItem)) {
                return;
            }
            int clampedLimit = net.minecraft.util.Mth.clamp(
                    payload.chainLimit(),
                    MemorialStaffData.MIN_CHAIN_LIMIT,
                    com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit());
            MemorialStaffItem.setData(held, new MemorialStaffData(payload.chainEnabled(), clampedLimit));
            player.inventoryMenu.broadcastChanges();
        });
    }
}
