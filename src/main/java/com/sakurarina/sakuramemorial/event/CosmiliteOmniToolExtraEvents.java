package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolData;
import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Additional runtime abilities for {@link CosmiliteOmniToolItem}:
 * <ul>
 * <li>Pseudo-unbreakable block mining (hardness &lt; 0 modded ores such as
 * Allthemodium / Ancient Stone)</li>
 * <li>Free Phase (noPhysics) mode while carrying an enabled powered
 * Omni-Tool</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class CosmiliteOmniToolExtraEvents {

    private static final Set<UUID> ACTIVE_PHASE_PLAYERS = ConcurrentHashMap.newKeySet();
    private static final java.util.Map<UUID, Long> PHASE_SUPPRESSED_UNTIL = new java.util.concurrent.ConcurrentHashMap<>();

    public static void suppressPhase(Player player, long untilGameTime) {
        PHASE_SUPPRESSED_UNTIL.put(player.getUUID(), untilGameTime);
        player.noPhysics = false;
    }

    public static void disableAllOmniToolPhase(net.minecraft.server.level.ServerPlayer player, long suppressUntilTick) {
        suppressPhase(player, suppressUntilTick);
        ACTIVE_PHASE_PLAYERS.remove(player.getUUID());
        boolean changed = false;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            changed |= disablePhaseOnStack(inv.getItem(i));
        }
        changed |= disablePhaseOnStack(player.containerMenu.getCarried());
        changed |= com.sakurarina.sakuramemorial.compat.curios.CuriosBridge.disableOmniToolPhaseInCurios(player);
        if (changed) {
            player.inventoryMenu.broadcastChanges();
            if (player.containerMenu != player.inventoryMenu) {
                player.containerMenu.broadcastChanges();
            }
        }
    }

    public static boolean disablePhaseOnStack(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof CosmiliteOmniToolItem)) {
            return false;
        }
        CosmiliteOmniToolData data = CosmiliteOmniToolItem.getData(stack);
        if (!data.phaseMode()) {
            return false;
        }
        CosmiliteOmniToolItem.setData(stack, new CosmiliteOmniToolData(
                data.pickaxe(), data.axe(), data.shovel(), data.hoe(),
                data.shears(), data.brush(), data.wrench(), data.flintAndSteel(),
                data.miningSpeed(), data.silkTouch(), data.fortuneLevel(), data.autoSmelt(),
                data.chainEnabled(), data.chainLimit(), data.chainShape(),
                data.builderMode(), data.angelCore(), data.cancelFlightInertia(), false,
                data.lockFlight(), data.lightningMode()
        ));
        return true;
    }

    public static boolean isPhaseSuppressed(Player player) {
        Long until = PHASE_SUPPRESSED_UNTIL.get(player.getUUID());
        if (until == null) {
            return false;
        }
        if (player.level().getGameTime() < until) {
            return true;
        }
        PHASE_SUPPRESSED_UNTIL.remove(player.getUUID());
        return false;
    }

    private CosmiliteOmniToolExtraEvents() {
    }

    /**
     * Grants smooth mining speed on pseudo-unbreakable modded blocks (hardness ==
     * -1, e.g. AllTheModium ores)
     * while strictly respecting vanilla truly-unbreakable blocks (Bedrock, Barrier,
     * Portals, Command Blocks).
     */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (!(held.getItem() instanceof CosmiliteOmniToolItem tool)) {
            return;
        }
        BlockState state = event.getState();
        BlockPos pos = event.getPosition().orElse(BlockPos.ZERO);
        if (com.sakurarina.sakuramemorial.util.UnbreakableBlockHelper.isUnbreakableForOmniTool(player.level(),
                pos, state)) {
            event.setNewSpeed(0.0F);
            event.setCanceled(true);
            return;
        }
        float hardness = state.getDestroySpeed(player.level(), pos);
        CosmiliteOmniToolData data = CosmiliteOmniToolItem.getData(held);
        boolean powered = data.hasAnyMiningToolEnabled() && (player.getAbilities().instabuild
                || tool.getAECurrentPower(held) >= data.getMiningEnergyCost());
        if (!powered) {
            return;
        }
        if (hardness < 0.0F) {
            event.setNewSpeed(Math.max(15.0F, data.miningSpeed()));
            return;
        }
        // Remove vanilla underwater and mid-air mining speed penalties while holding
        // powered Cosmilite Omni-Tool
        float speed = event.getNewSpeed();
        if (speed > 0.0F) {
            if (!player.onGround()) {
                speed *= 5.0F;
            }
            if (player.isEyeInFluidType(NeoForgeMod.WATER_TYPE.value())) {
                double submergedMult = player.getAttributeValue(Attributes.SUBMERGED_MINING_SPEED);
                if (submergedMult > 0.0 && submergedMult < 1.0) {
                    speed /= (float) submergedMult;
                }
            }
            event.setNewSpeed(speed);
        }
    }

    /**
     * Free Phase (noclip) mode: ONLY active while flying with a powered Cosmilite
     * Omni-Tool
     * ({@code phaseMode == true}). Also enforces Flight Lock whenever the player
     * has flight capability.
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.isSpectator()) {
            return;
        }
        if (hasActiveFlightLock(player)) {
            if (!player.getAbilities().flying) {
                player.getAbilities().flying = true;
                if (!player.level().isClientSide) {
                    player.onUpdateAbilities();
                }
            }
        }
        boolean shouldPhase = player.getAbilities().flying && hasEnabledPhaseTool(player);
        UUID id = player.getUUID();
        if (shouldPhase) {
            player.noPhysics = true;
            ACTIVE_PHASE_PLAYERS.add(id);
        } else if (ACTIVE_PHASE_PLAYERS.remove(id)) {
            player.noPhysics = false;
        }
    }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Player player
                && event.getSource().is(DamageTypes.IN_WALL)
                && (player.getAbilities().flying || player.noPhysics)
                && hasEnabledPhaseTool(player)) {
            event.setCanceled(true);
        }
    }

    public static boolean hasActiveFlightLock(Player player) {
        if (!player.mayFly()) {
            return false;
        }
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.getItem() instanceof CosmiliteOmniToolItem) {
                if (CosmiliteOmniToolItem.getData(st).lockFlight()) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean hasEnabledPhaseTool(Player player) {
        if (isPhaseSuppressed(player)) {
            return false;
        }
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.getItem() instanceof CosmiliteOmniToolItem tool) {
                CosmiliteOmniToolData data = CosmiliteOmniToolItem.getData(st);
                if (data.phaseMode() && (player.getAbilities().instabuild || tool.getAECurrentPower(st) >= 500.0)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean hasCancelFlightInertiaTool(Player player) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.getItem() instanceof CosmiliteOmniToolItem) {
                if (CosmiliteOmniToolItem.getData(st).cancelFlightInertia()) {
                    return true;
                }
            }
        }
        return false;
    }
}
