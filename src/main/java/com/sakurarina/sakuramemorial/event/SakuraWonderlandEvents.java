package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.SakuraWonderlandBorderBlock;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.BlockGrowFeatureEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/**
 * Server-side lifecycle &amp; security hooks for <b>Sakura Wonderland</b>:
 * <ul>
 *   <li>Hard guard ensuring Border Block and Border Barrier can ONLY be broken by a powered
 *       Cosmilite Omni-Tool or Creative Mode (blocks fake players &amp; external block-breakers).</li>
 *   <li>Triggers full stored-pattern legality revalidation on player login, server startup,
 *       and datapack reload ({@code /reload}).</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class SakuraWonderlandEvents {

    private SakuraWonderlandEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onBorderBreakGuard(BlockEvent.BreakEvent event) {
        if (event.getState().getBlock() instanceof SakuraWonderlandBorderBlock) {
            if (!SakuraWonderlandBorderBlock.canPlayerBreakBorder(event.getPlayer(), event.getState())) {
                event.setCanceled(true);
            }
        }
    }

    /**
     * Prevents bonemeal, sneak-grow (SquatGrow), or aura-catalysis effects from sprouting azaleas / moss carpets
     * on Sakura Wonderland's moss floor or accelerating saplings inside a formed Wonderland.
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onWonderlandBonemeal(BonemealEvent event) {
        if (SakuraWonderlandCoreBlockEntity.isInsideAnyFormedWonderland(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    /**
     * Prevents saplings/azaleas placed inside a formed Sakura Wonderland from growing via randomTick or forced
     * feature generation (which would otherwise convert moss floor into rooted dirt).
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onWonderlandGrowFeature(BlockGrowFeatureEvent event) {
        if (SakuraWonderlandCoreBlockEntity.isInsideAnyFormedWonderland(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        SakuraWonderlandCoreBlockEntity.triggerGlobalPatternRevalidation();
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        SakuraWonderlandCoreBlockEntity.triggerGlobalPatternRevalidation();
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener((ResourceManagerReloadListener) resourceManager ->
                SakuraWonderlandCoreBlockEntity.bumpGlobalRevalidationEpoch());
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        // Fires after /reload finishes applying updated recipes on server
        if (event.getPlayer() == null) {
            SakuraWonderlandCoreBlockEntity.triggerGlobalPatternRevalidation();
        }
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        SakuraWonderlandCoreBlockEntity.clearLoadedRegistry();
    }
}
