package com.sakurarina.sakuramemorial.compat.ae2wtlib;

import appeng.client.gui.style.ScreenStyle;
import com.sakurarina.sakuramemorial.client.screen.MnemosyneLecternScreen;
import com.sakurarina.sakuramemorial.menu.MnemosyneLecternMenu;
import de.mari_023.ae2wtlib.api.terminal.IUniversalTerminalCapable;
import de.mari_023.ae2wtlib.api.terminal.WTMenuHost;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/**
 * AE2WTLib-aware subclass of {@link MnemosyneLecternScreen} implementing {@link IUniversalTerminalCapable}
 * so the Wireless Mnemosyne Terminal supports full WUT terminal cycling, terminal selection panel,
 * and terminal switch hotkeys when combined into a Wireless Universal Terminal.
 * <p>
 * Upgrade cards, Quantum Entangled Singularity, and View Cells are hosted cleanly inside the dedicated
 * Settings/Upgrades tab ({@link MnemosyneLecternMenu#TAB_SETTINGS}) instead of floating right-side wings.
 */
public class MnemosyneWutLecternScreen extends MnemosyneLecternScreen implements IUniversalTerminalCapable {

    public MnemosyneWutLecternScreen(
            MnemosyneLecternMenu menu,
            Inventory playerInventory,
            Component title,
            ScreenStyle style
    ) {
        super(menu, playerInventory, title, style);
        if (menu.isWut() && menu.getHost() instanceof WTMenuHost) {
            this.addToLeftToolbar(addTerminalSelectionPanel(this.widgets, this::getGuiLeft, this::getGuiTop));
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (getHost() != null && checkForTerminalKeys(keyCode, scanCode)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    @Nullable
    public WTMenuHost getHost() {
        return menu.getHost() instanceof WTMenuHost wt ? wt : null;
    }
}
