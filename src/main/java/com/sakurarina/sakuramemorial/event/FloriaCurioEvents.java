package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.TwinStarQuantumBridgeBlockEntity;
import com.sakurarina.sakuramemorial.compat.curios.CuriosBridge;
import com.sakurarina.sakuramemorial.item.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Applies active effects for the 3 independent Curios accessories across ALL dimensions:
 * <ul>
 *   <li><b>Life Ring</b>: +50% max health (respects vanilla 1024 cap or higher modded cap from e.g. Apotheosis).</li>
 *   <li><b>Water-Repelling Pearl</b>: permanent Conduit Power while equipped.</li>
 *   <li><b>Thermal Tracker</b>: client-only entity outline glow within 5-chunk sphere (handled by client mixin).</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class FloriaCurioEvents {

    private static final ResourceLocation LIFE_RING_MOD_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "life_ring_max_health");
    private static final ResourceLocation LEGACY_FLORIA_HP_MOD_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "floria_haven_100hp");

    private FloriaCurioEvents() {
    }

    private static void stripLegacyFloriaMaxHealth(ServerPlayer player) {
        AttributeInstance maxHp = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null && maxHp.hasModifier(LEGACY_FLORIA_HP_MOD_ID)) {
            maxHp.removeModifier(LEGACY_FLORIA_HP_MOD_ID);
            if (player.getHealth() > player.getMaxHealth()) {
                player.setHealth(player.getMaxHealth());
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            stripLegacyFloriaMaxHealth(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            stripLegacyFloriaMaxHealth(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 10 != 0) {
            return;
        }

        // 0. Strip any leftover permanent +80 max-HP modifier from archived Floria Haven dimension saves
        stripLegacyFloriaMaxHealth(player);

        // 1. Life Ring: +50% max health (clamped to current MAX_HEALTH attribute ceiling, default 1024)
        boolean hasLifeRing = CuriosBridge.hasEquippedCurio(player, ModItems.LIFE_RING.get());
        AttributeInstance maxHp = player.getAttribute(Attributes.MAX_HEALTH);
        if (maxHp != null) {
            if (hasLifeRing) {
                // Compute base without our modifier to calculate clean +50% bonus capped by attribute ceiling
                AttributeModifier existing = maxHp.getModifier(LIFE_RING_MOD_ID);
                if (existing != null) {
                    maxHp.removeModifier(LIFE_RING_MOD_ID);
                }
                double withoutRing = maxHp.getValue();
                double ceiling = (Attributes.MAX_HEALTH.value() instanceof RangedAttribute ra)
                        ? ra.getMaxValue()
                        : 1024.0D;
                double bonus = Math.max(0.0D, Math.min(withoutRing * 0.5D, ceiling - withoutRing));
                if (bonus > 0.01D) {
                    maxHp.addTransientModifier(new AttributeModifier(
                            LIFE_RING_MOD_ID, bonus, AttributeModifier.Operation.ADD_VALUE));
                }
            } else if (maxHp.hasModifier(LIFE_RING_MOD_ID)) {
                maxHp.removeModifier(LIFE_RING_MOD_ID);
                if (player.getHealth() > player.getMaxHealth()) {
                    player.setHealth(player.getMaxHealth());
                }
            }
        }

        // 2. Water-Repelling Pearl: permanent Conduit Power
        if (CuriosBridge.hasEquippedCurio(player, ModItems.WATER_REPELLING_PEARL.get())) {
            player.addEffect(new MobEffectInstance(MobEffects.CONDUIT_POWER, 260, 0, true, false, true));
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        TwinStarQuantumBridgeBlockEntity.clearAllActive();
    }
}
