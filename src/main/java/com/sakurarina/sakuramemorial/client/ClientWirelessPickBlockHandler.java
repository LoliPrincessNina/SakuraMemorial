package com.sakurarina.sakuramemorial.client;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.network.MnemosynePayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Client-side ME PickBlock handler: when middle-clicking a world block that is not already in the
 * player's inventory while carrying a Wireless Mnemosyne Terminal with PickBlock enabled, requests
 * the matching block stack directly from the linked ME network.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class ClientWirelessPickBlockHandler {

    private ClientWirelessPickBlockHandler() {
    }

    @SubscribeEvent
    public static void onPickBlock(InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isPickBlock()) return;
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null || mc.screen != null || player.getAbilities().instabuild) return;
        if (!(mc.hitResult instanceof BlockHitResult bhr) || bhr.getType() != HitResult.Type.BLOCK) return;
        if (!hasPickBlockEnabledTerminal(player)) return;

        BlockState state = mc.level.getBlockState(bhr.getBlockPos());
        if (state.isAir()) return;
        ItemStack target = state.getCloneItemStack(bhr, mc.level, bhr.getBlockPos(), player);
        if (target.isEmpty()) return;

        // If the player already has this item in their inventory, let vanilla PickBlock swap to it
        if (player.getInventory().findSlotMatchingItem(target) >= 0) {
            return;
        }
        PacketDistributor.sendToServer(new MnemosynePayloads.WirelessPickBlock(target.copyWithCount(1)));
        event.setCanceled(true);
    }

    private static boolean hasPickBlockEnabledTerminal(Player player) {
        if (ModItems.WIRELESS_MNEMOSYNE_TERMINAL == null) return false;
        for (ItemStack s : player.getInventory().items) {
            if (isPickBlockActive(s)) return true;
        }
        for (ItemStack s : player.getInventory().offhand) {
            if (isPickBlockActive(s)) return true;
        }
        return false;
    }

    private static boolean isPickBlockActive(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (ModItems.WIRELESS_MNEMOSYNE_TERMINAL != null && stack.is(ModItems.WIRELESS_MNEMOSYNE_TERMINAL.get())) {
            var st = stack.getOrDefault(ModDataComponents.MNEMOSYNE_TERMINAL_STATE.get(),
                    ModDataComponents.MnemosyneTerminalState.DEFAULT);
            return st.pickBlock();
        }
        return false;
    }
}
