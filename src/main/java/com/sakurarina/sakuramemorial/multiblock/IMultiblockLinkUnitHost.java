package com.sakurarina.sakuramemorial.multiblock;

import appeng.util.inv.AppEngInternalInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Unified interface implemented by all 4 multiblock Link Unit BlockEntities so
 * {@link com.sakurarina.sakuramemorial.menu.MultiblockLinkMenu} and its screen
 * can operate uniformly across Astral Spire, Permafrost Pantheon, Sakura Wonderland,
 * and Somnium Planisphere.
 */
public interface IMultiblockLinkUnitHost {

    enum Theme {
        ASTRAL_SPIRE(0),
        PERMAFROST_PANTHEON(1),
        SAKURA_WONDERLAND(2),
        SOMNIUM_PLANISPHERE(3);

        private final int id;

        Theme(int id) {
            this.id = id;
        }

        public int id() {
            return id;
        }

        public static Theme byId(int id) {
            return switch (id) {
                case 1 -> PERMAFROST_PANTHEON;
                case 2 -> SAKURA_WONDERLAND;
                case 3 -> SOMNIUM_PLANISPHERE;
                default -> ASTRAL_SPIRE;
            };
        }
    }

    Theme getLinkTheme();

    AppEngInternalInventory getSingularityInventory();

    MultiblockQuantumLinkManager getQuantumLinkManager();

    Component getDisplayName();

    BlockPos getBlockPos();

    @Nullable
    Level getLevel();

    boolean isLinkUnitFormed();

    boolean isLinkUnitGridOnline();

    boolean isRemoved();
}
