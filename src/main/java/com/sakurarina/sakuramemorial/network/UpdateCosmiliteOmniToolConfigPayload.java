package com.sakurarina.sakuramemorial.network;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolData;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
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
 * C2S payload sent from {@link com.sakurarina.sakuramemorial.client.screen.CosmiliteOmniToolScreen}
 * to persist sub-tool toggles and mining speed on the held {@link CosmiliteOmniToolItem}.
 */
public record UpdateCosmiliteOmniToolConfigPayload(
        boolean mainHand,
        CosmiliteOmniToolData data
) implements CustomPacketPayload {

    public static final Type<UpdateCosmiliteOmniToolConfigPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "update_cosmilite_omni_tool_config"));

    public static final StreamCodec<ByteBuf, UpdateCosmiliteOmniToolConfigPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            UpdateCosmiliteOmniToolConfigPayload::mainHand,
            CosmiliteOmniToolData.STREAM_CODEC,
            UpdateCosmiliteOmniToolConfigPayload::data,
            UpdateCosmiliteOmniToolConfigPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(UpdateCosmiliteOmniToolConfigPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            InteractionHand hand = payload.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack held = player.getItemInHand(hand);
            if (held.isEmpty() || !(held.getItem() instanceof CosmiliteOmniToolItem)) {
                return;
            }
            CosmiliteOmniToolData incoming = payload.data();
            int clampedLimit = net.minecraft.util.Mth.clamp(
                    incoming.chainLimit(),
                    CosmiliteOmniToolData.MIN_CHAIN_LIMIT,
                    com.sakurarina.sakuramemorial.config.SakuraServerConfig.getToolMaxChainLimit());
            CosmiliteOmniToolData sanitized = new CosmiliteOmniToolData(
                    incoming.pickaxe(), incoming.axe(), incoming.shovel(), incoming.hoe(),
                    incoming.shears(), incoming.brush(), incoming.wrench(), incoming.flintAndSteel(),
                    incoming.miningSpeed(), incoming.silkTouch(), incoming.fortuneLevel(),
                    incoming.autoSmelt(), incoming.chainEnabled(), clampedLimit, incoming.chainShape(),
                    incoming.builderMode(), incoming.angelCore(), incoming.cancelFlightInertia(),
                    incoming.phaseMode(), incoming.lockFlight());
            CosmiliteOmniToolItem.setData(held, sanitized);
            player.inventoryMenu.broadcastChanges();
        });
    }
}
