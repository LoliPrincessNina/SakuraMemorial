package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.SakuraMemoryCardData;
import com.sakurarina.sakuramemorial.item.SakuraMemoryCardItem;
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
 * C2S payload sent from {@link com.sakurarina.sakuramemorial.client.screen.SakuraMemoryCardScreen}
 * to persist sync checkboxes, chain mode toggle, and chain limit on the held {@link SakuraMemoryCardItem}.
 */
public record UpdateMemoryCardConfigPayload(
        boolean mainHand,
        boolean syncIo,
        boolean syncWhitelist,
        boolean syncRedstone,
        boolean syncAutoBalance,
        boolean syncUpgrades,
        boolean syncModule,
        boolean fuzzyMode,
        boolean chainEnabled,
        int chainLimit
) implements CustomPacketPayload {

    public static final Type<UpdateMemoryCardConfigPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "update_memory_card_config"));

    public static final StreamCodec<ByteBuf, UpdateMemoryCardConfigPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public UpdateMemoryCardConfigPayload decode(ByteBuf buf) {
            return new UpdateMemoryCardConfigPayload(
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.BOOL.decode(buf),
                    ByteBufCodecs.VAR_INT.decode(buf)
            );
        }

        @Override
        public void encode(ByteBuf buf, UpdateMemoryCardConfigPayload value) {
            ByteBufCodecs.BOOL.encode(buf, value.mainHand);
            ByteBufCodecs.BOOL.encode(buf, value.syncIo);
            ByteBufCodecs.BOOL.encode(buf, value.syncWhitelist);
            ByteBufCodecs.BOOL.encode(buf, value.syncRedstone);
            ByteBufCodecs.BOOL.encode(buf, value.syncAutoBalance);
            ByteBufCodecs.BOOL.encode(buf, value.syncUpgrades);
            ByteBufCodecs.BOOL.encode(buf, value.syncModule);
            ByteBufCodecs.BOOL.encode(buf, value.fuzzyMode);
            ByteBufCodecs.BOOL.encode(buf, value.chainEnabled);
            ByteBufCodecs.VAR_INT.encode(buf, value.chainLimit);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateMemoryCardConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            InteractionHand hand = payload.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack held = player.getItemInHand(hand);
            if (held.isEmpty() || !(held.getItem() instanceof SakuraMemoryCardItem)) {
                return;
            }
            SakuraMemoryCardData current = SakuraMemoryCardItem.getData(held);
            int clampedLimit = net.minecraft.util.Mth.clamp(
                    payload.chainLimit(),
                    SakuraMemoryCardData.MIN_CHAIN_LIMIT,
                    com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit());
            SakuraMemoryCardData updated = current.withSettings(
                    payload.syncIo(),
                    payload.syncWhitelist(),
                    payload.syncRedstone(),
                    payload.syncAutoBalance(),
                    payload.syncUpgrades(),
                    payload.syncModule(),
                    payload.fuzzyMode(),
                    payload.chainEnabled(),
                    clampedLimit
            );
            SakuraMemoryCardItem.setData(held, updated);
            player.inventoryMenu.broadcastChanges();
        });
    }
}
