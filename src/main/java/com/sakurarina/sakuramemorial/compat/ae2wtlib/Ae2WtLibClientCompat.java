package com.sakurarina.sakuramemorial.compat.ae2wtlib;

import appeng.client.gui.style.ScreenStyle;
import com.sakurarina.sakuramemorial.client.screen.MnemosyneLecternScreen;
import com.sakurarina.sakuramemorial.menu.MnemosyneLecternMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Client-only factory for {@link MnemosyneWutLecternScreen}, strictly invoked only on {@code Dist.CLIENT}
 * when {@code ae2wtlib} is loaded.
 */
public final class Ae2WtLibClientCompat {

    private Ae2WtLibClientCompat() {
    }

    public static MnemosyneLecternScreen createWutLecternScreen(
            MnemosyneLecternMenu menu,
            Inventory playerInventory,
            Component title,
            ScreenStyle style
    ) {
        return new MnemosyneWutLecternScreen(menu, playerInventory, title, style);
    }
}
