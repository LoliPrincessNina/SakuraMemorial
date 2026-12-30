package com.sakurarina.sakuramemorial.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * Isolated client-only registrar for NeoForge's built-in {@link ConfigurationScreen}
 * so dedicated servers never attempt to load client GUI classes.
 */
public final class ClientConfigScreenRegistrar {

    private ClientConfigScreenRegistrar() {
    }

    public static void register(ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
