package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.menu.SakuraMachineMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Client-to-server payload for setting or clearing a 16-slot ghost recipe whitelist entry.
 */
public record SetMachineWhitelistPayload(int containerId, int slotIndex, ItemStack stack) implements CustomPacketPayload {

    public static final Type<SetMachineWhitelistPayload> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "set_machine_whitelist")
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SetMachineWhitelistPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SetMachineWhitelistPayload::containerId,
            ByteBufCodecs.VAR_INT,
            SetMachineWhitelistPayload::slotIndex,
            ItemStack.OPTIONAL_STREAM_CODEC,
            SetMachineWhitelistPayload::stack,
            SetMachineWhitelistPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetMachineWhitelistPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            if (!(player.containerMenu instanceof SakuraMachineMenu menu)
                    || menu.containerId != payload.containerId()
                    || !menu.stillValid(player)) {
                return;
            }
            menu.getBlockEntity().setWhitelistSlot(payload.slotIndex(), payload.stack());
        });
    }
}
