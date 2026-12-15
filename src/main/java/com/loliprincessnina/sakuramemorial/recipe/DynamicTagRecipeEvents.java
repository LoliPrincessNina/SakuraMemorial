package com.loliprincessnina.sakuramemorial.recipe;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.compat.external.SoftModRecipeBridge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

/**
 * Listens for {@link TagsUpdatedEvent} (both server data reload and client tag sync)
 * so wildcard Tag-driven dynamic recipe caches are always cleared and re-scanned
 * after NeoForge has finished binding tags to registries.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class DynamicTagRecipeEvents {

    private DynamicTagRecipeEvents() {
    }

    @SubscribeEvent
    public static void onTagsUpdated(TagsUpdatedEvent event) {
        SoftModRecipeBridge.refreshDynamicTagCaches();
        VanillaPackingRecipeHelper.invalidateTagCache();
    }
}
