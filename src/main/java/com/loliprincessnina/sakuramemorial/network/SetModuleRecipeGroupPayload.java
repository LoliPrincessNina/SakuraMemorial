package com.loliprincessnina.sakuramemorial.network;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.item.ModDataComponents;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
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
 * C2S payload sent by the Creative Mode quick module editor ({@code Shift + Right-Click}).
 * Strictly enforces {@link ServerPlayer#isCreative()} on the server side before modifying
 * the held {@code blank} or {@code filled} module's {@code recipe_group} component.
 */
public record SetModuleRecipeGroupPayload(boolean mainHand, ResourceLocation recipeGroup) implements CustomPacketPayload {

    public static final Type<SetModuleRecipeGroupPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "set_module_recipe_group"));

    public static final StreamCodec<ByteBuf, SetModuleRecipeGroupPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SetModuleRecipeGroupPayload::mainHand,
            ResourceLocation.STREAM_CODEC, SetModuleRecipeGroupPayload::recipeGroup,
            SetModuleRecipeGroupPayload::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetModuleRecipeGroupPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            // Server-side secondary creative mode permission check
            if (!player.isCreative()) {
                return;
            }
            if (payload.recipeGroup() == null) {
                return;
            }
            InteractionHand hand = payload.mainHand() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
            ItemStack held = player.getItemInHand(hand);
            if (held.isEmpty()) {
                return;
            }

            if (ModuleRecipeGroups.isBlank(held)) {
                ItemStack filled = new ItemStack(ModItems.FILLED_MODULE.get(), held.getCount());
                filled.set(ModDataComponents.RECIPE_GROUP.get(), payload.recipeGroup());
                player.setItemInHand(hand, filled);
                player.inventoryMenu.broadcastChanges();
            } else if (ModuleRecipeGroups.isFilled(held)) {
                ItemStack updated = held.copy();
                updated.set(ModDataComponents.RECIPE_GROUP.get(), payload.recipeGroup());
                player.setItemInHand(hand, updated);
                player.inventoryMenu.broadcastChanges();
            }
        });
    }
}
