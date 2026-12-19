package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.compat.external.SoftModRecipeBridge;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * Listens for {@link TagsUpdatedEvent}, {@link ServerStartedEvent}, and {@link OnDatapackSyncEvent}
 * so wildcard Tag-driven dynamic recipe caches and custom KubeJS {@code recipe_group} whitelists
 * are always kept in sync with loaded recipes and tags.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class DynamicTagRecipeEvents {

    private DynamicTagRecipeEvents() {
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        SoftModRecipeBridge.refreshDynamicTagCaches();
        VanillaPackingRecipeHelper.invalidateTagCache();
        WireMoldRecipeHelper.invalidateTagCache();
        PlantCultivationRegistry.invalidateCache();
        SakuraHarmonizerRegistry.invalidateCache();
        GlobalRecipeSortCache.onRecipesReloaded(null);
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        RecipeManager rm = event.getServer().getRecipeManager();
        syncDynamicRecipeGroups(rm);
        GlobalRecipeSortCache.onRecipesReloaded(rm);
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) {
            RecipeManager rm = event.getPlayerList().getServer().getRecipeManager();
            syncDynamicRecipeGroups(rm);
            GlobalRecipeSortCache.onRecipesReloaded(rm);
        }
    }

    public static void syncDynamicRecipeGroups(RecipeManager recipeManager) {
        if (recipeManager == null) {
            return;
        }
        ModuleRecipeGroups.clearDynamicGroups();
        for (RecipeHolder<SakuraMachineRecipe> holder : recipeManager.getAllRecipesFor(ModRecipes.SAKURA_MACHINE_TYPE.get())) {
            SakuraMachineRecipe recipe = holder.value();
            ResourceLocation id = recipe.resolveEffectiveMoldId();
            if (!ModItems.BLANK_MODULE.getId().equals(id)
                    && ModuleRecipeGroups.getInfo(id) == null
                    && net.minecraft.core.registries.BuiltInRegistries.ITEM.get(id) == net.minecraft.world.item.Items.AIR
                    && net.minecraft.core.registries.BuiltInRegistries.FLUID.get(id) == net.minecraft.world.level.material.Fluids.EMPTY) {
                ModuleRecipeGroups.registerDynamicGroup(recipe.machine(), id);
            }
        }
    }

    @EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
    public static final class ClientRecipeEvents {
        private ClientRecipeEvents() {
        }

        @SubscribeEvent
        public static void onClientRecipesUpdated(net.neoforged.neoforge.client.event.RecipesUpdatedEvent event) {
            GlobalRecipeSortCache.onRecipesReloaded(event.getRecipeManager());
        }
    }
}
