package com.sakurarina.sakuramemorial.compat.ae2wtlib;

import appeng.api.features.IGridLinkableHandler;
import appeng.api.networking.IGrid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Class-loading-safe bridge for optional {@code ae2wtlib} Wireless Universal Terminal (WUT)
 * integration for the <b>Wireless Mnemosyne Terminal</b>.
 */
public final class Ae2WtLibBridge {

    public static final String MOD_ID = "ae2wtlib";

    private Ae2WtLibBridge() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID);
    }

    public static Item createWirelessMnemosyneTerminalItem() {
        if (!isLoaded()) {
            throw new IllegalStateException("ae2wtlib is not loaded");
        }
        return Ae2WtLibCompat.createItem();
    }

    public static void registerTerminalHandler() {
        if (!isLoaded()) {
            return;
        }
        Ae2WtLibCompat.registerTerminalHandler();
    }

    public static void registerGridLinkable(Item item) {
        if (!isLoaded()) {
            return;
        }
        Ae2WtLibCompat.registerGridLinkable(item);
    }

    @Nullable
    public static IGridLinkableHandler getLinkableHandler() {
        if (!isLoaded()) {
            return null;
        }
        return Ae2WtLibCompat.getLinkableHandler();
    }

    public static void bindToCore(ItemStack stack, Level level, BlockPos pos) {
        if (!isLoaded()) {
            return;
        }
        Ae2WtLibCompat.bindToCore(stack, level, pos);
    }

    public static boolean hasMagnetCard(ItemStack stack) {
        return isLoaded() && Ae2WtLibCompat.hasMagnetCard(stack);
    }

    public static boolean hasQuantumBridgeCard(ItemStack stack) {
        return isLoaded() && Ae2WtLibCompat.hasQuantumBridgeCard(stack);
    }

    @Nullable
    public static IGrid resolveGridForStack(ServerLevel level, Player player, ItemStack stack) {
        if (!isLoaded()) {
            return null;
        }
        return Ae2WtLibCompat.resolveGridForStack(level, player, stack);
    }
}
