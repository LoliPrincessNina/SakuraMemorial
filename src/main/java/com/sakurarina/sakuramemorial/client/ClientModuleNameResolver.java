package com.sakurarina.sakuramemorial.client;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.render.ClientModuleIconResolver;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/**
 * Client-side automatic translation key resolver for {@code recipe_group} values and mod display names.
 * Probing priority for recipe groups:
 * 1. Mod override key: {@code recipe_group.<our_modid>.<modid>.<path>}
 * 2. Target mod existing category / recipe / block / item / container keys
 * 3. Representative target mod block/item hover name (from {@link ClientModuleIconResolver})
 * 4. Fallback: {@code <Mod Display Name> - <path>}
 */
public final class ClientModuleNameResolver {

    private ClientModuleNameResolver() {
    }

    public static boolean isLocalPlayerCreative() {
        var mc = net.minecraft.client.Minecraft.getInstance();
        return mc != null && mc.player != null && mc.player.isCreative();
    }

    public static Component resolveGroupDisplayName(ResourceLocation group) {
        String ns = group.getNamespace();
        String path = group.getPath();

        String[] candidates = {
                "recipe_group." + SakuraMemorial.MOD_ID + "." + ns + "." + path,
                "jei.category." + ns + "." + path,
                "emi.category." + ns + "." + path,
                ns + ".recipe." + path,
                "recipe." + ns + "." + path,
                "jei." + ns + "." + path,
                ns + ".jei." + path,
                "gui." + ns + ".category." + path,
                "gui." + ns + "." + path,
                "block." + ns + "." + path,
                "item." + ns + "." + path,
                "container." + ns + "." + path
        };

        for (String key : candidates) {
            if (I18n.exists(key)) {
                return Component.translatable(key);
            }
        }

        // Fall back to the target mod's representative block/item localized display name
        // (e.g. avaritia:extreme_crafting_table, avaritia:neutron_compressor, etc.)
        ItemStack representative = ClientModuleIconResolver.resolveExplicitIconStack(group);
        if (!representative.isEmpty()) {
            return representative.getHoverName();
        }

        return Component.literal(resolveModDisplayName(ns).getString() + " - " + path);
    }

    public static String resolveGroupDisplayString(ResourceLocation group) {
        return resolveGroupDisplayName(group).getString();
    }

    /**
     * Resolves a mod's localized display name (checking client language packs first,
     * then falling back to the mod container's display name from {@code mods.toml}).
     */
    public static Component resolveModDisplayName(String modId) {
        if ("minecraft".equals(modId)) {
            return Component.literal("Minecraft");
        }
        String[] keys = {
                "modmenu.nameTranslation." + modId,
                "fml.menu.mods.info.displayname." + modId,
                "mod." + modId + ".name",
                "itemGroup." + modId
        };
        for (String key : keys) {
            if (I18n.exists(key)) {
                return Component.translatable(key);
            }
        }
        return ModList.get().getModContainerById(modId)
                .map(c -> Component.literal(c.getModInfo().getDisplayName()))
                .orElseGet(() -> Component.literal(modId));
    }
}
