package com.sakurarina.sakuramemorial.client.screen;

import appeng.menu.me.crafting.CraftConfirmMenu;
import appeng.menu.me.crafting.CraftingCPUMenu;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.network.SomniumCraftingPayloads;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Non-invasive client screen hook that adds a compact Planisphere button onto AE2's
 * {@link CraftConfirmMenu} and {@link CraftingCPUMenu} screens (including ECO's
 * {@code ECOCraftConfirmScreen}) without any conflicting screen mixins.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class SomniumCraftingScreenHook {

    private SomniumCraftingScreenHook() {
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> screen)) {
            return;
        }
        var menu = screen.getMenu();
        if (menu instanceof CraftConfirmMenu) {
            // Auto-redirect straight to the Planisphere GUI when it is the sole CPU
            // or the only CPU satisfying the plan's byte requirement.
            PacketDistributor.sendToServer(
                    new SomniumCraftingPayloads.OpenOrderPayload(
                            SomniumCraftingPayloads.OpenOrderPayload.AUTO_IF_SOLE_OR_ONLY_FITTING));

            int bx = screen.getGuiLeft() + screen.getXSize() + 4;
            int by = screen.getGuiTop() + 4;
            Button btn = Button.builder(
                            Component.translatable("gui.sakuramemorial.planisphere.hook.order"),
                            b -> PacketDistributor.sendToServer(
                                    new SomniumCraftingPayloads.OpenOrderPayload(
                                            SomniumCraftingPayloads.OpenOrderPayload.FROM_TERMINAL_CONFIRM)))
                    .bounds(bx, by, 58, 18)
                    .tooltip(Tooltip.create(Component.translatable("gui.sakuramemorial.planisphere.hook.order_tip")))
                    .build();
            event.addListener(btn);
        } else if (menu instanceof CraftingCPUMenu) {
            PacketDistributor.sendToServer(
                    new SomniumCraftingPayloads.OpenOrderPayload(
                            SomniumCraftingPayloads.OpenOrderPayload.AUTO_STATUS_IF_SOLE));

            int bx = screen.getGuiLeft() + screen.getXSize() + 4;
            int by = screen.getGuiTop() + 4;
            Button btn = Button.builder(
                            Component.translatable("gui.sakuramemorial.planisphere.hook.status"),
                            b -> PacketDistributor.sendToServer(
                                    new SomniumCraftingPayloads.OpenOrderPayload(
                                            SomniumCraftingPayloads.OpenOrderPayload.FROM_TERMINAL_STATUS)))
                    .bounds(bx, by, 58, 18)
                    .tooltip(Tooltip.create(Component.translatable("gui.sakuramemorial.planisphere.hook.status_tip")))
                    .build();
            event.addListener(btn);
        }
    }
}
