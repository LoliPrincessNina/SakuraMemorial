package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.worlddata.WonderlandKeyholeVaultSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Protects all locked Alice in Wonderland 0.5x shrinking keyhole secret vaults against
 * mining, explosions, block placement, and Cosmilite Omni-Tool Free Phase clipping
 * until a legitimate player opens the secret chest inside.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class WonderlandKeyholeVaultEvents {

    private WonderlandKeyholeVaultEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        if (player.isCreative()) {
            return;
        }
        if (player.level() instanceof ServerLevel sl) {
            BlockPos pos = event.getPosition().orElse(BlockPos.ZERO);
            if (WonderlandKeyholeVaultSavedData.isInLockedVault(sl, pos)) {
                event.setNewSpeed(0.0F);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer().isCreative()) {
            return;
        }
        if (event.getLevel() instanceof ServerLevel sl
                && WonderlandKeyholeVaultSavedData.isInLockedVault(sl, event.getPos())) {
            event.setCanceled(true);
            event.getPlayer().displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.vault_locked")
                            .withStyle(ChatFormatting.GOLD),
                    true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof Player p && p.isCreative()) {
            return;
        }
        if (event.getLevel() instanceof ServerLevel sl
                && WonderlandKeyholeVaultSavedData.isInLockedVault(sl, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) {
            return;
        }
        WonderlandKeyholeVaultSavedData sd = WonderlandKeyholeVaultSavedData.get(sl);
        event.getAffectedBlocks().removeIf(pos -> sd.findLockedVaultContaining(pos) != null);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel sl) || !(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        WonderlandKeyholeVaultSavedData sd = WonderlandKeyholeVaultSavedData.get(sl);
        WonderlandKeyholeVaultSavedData.VaultRecord vault = sd.findLockedVaultByChest(event.getPos());
        if (vault == null) {
            return;
        }
        if (!sp.isCreative() && !sp.isSpectator()) {
            if (sp.noPhysics) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
                ejectFromLockedVault(sl, sp, vault);
                return;
            }
            // Anti-exploit: block instant-mine + right-click through locked vault walls.
            // Player must physically be inside the vault AND have unobstructed server-side line of sight to the chest.
            boolean insideVault = vault.vaultBox.isInside(sp.blockPosition());
            boolean clearLineOfSight = false;
            if (insideVault) {
                BlockHitResult clip = sl.clip(new ClipContext(
                        sp.getEyePosition(),
                        Vec3.atCenterOf(vault.chestPos),
                        ClipContext.Block.COLLIDER,
                        ClipContext.Fluid.NONE,
                        sp
                ));
                clearLineOfSight = clip.getType() == HitResult.Type.BLOCK
                        && clip.getBlockPos().equals(vault.chestPos);
            }
            if (!insideVault || !clearLineOfSight) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
                sl.playSound(null, event.getPos(), SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 0.75F, 1.4F);
                sp.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.vault_locked")
                                .withStyle(ChatFormatting.GOLD),
                        true);
                return;
            }
        }
        vault.unlocked = true;
        sd.setDirty();
        sl.playSound(null, event.getPos(),
                com.sakurarina.sakuramemorial.sound.ModSounds.KEYHOLE_UNLOCK.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        sp.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.vault_unlocked")
                        .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
                true);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)
                || sp.isCreative()
                || sp.isSpectator()
                || !sp.noPhysics) {
            return;
        }
        ServerLevel sl = sp.serverLevel();
        WonderlandKeyholeVaultSavedData sd = WonderlandKeyholeVaultSavedData.get(sl);
        AABB playerBox = sp.getBoundingBox();
        for (WonderlandKeyholeVaultSavedData.VaultRecord vault : sd.getAllVaults()) {
            if (vault.unlocked) {
                continue;
            }
            AABB guard = AABB.of(vault.vaultBox).inflate(0.35D);
            if (playerBox.intersects(guard)) {
                ejectFromLockedVault(sl, sp, vault);
                return;
            }
        }
    }

    private static void ejectFromLockedVault(
            ServerLevel sl, ServerPlayer sp, WonderlandKeyholeVaultSavedData.VaultRecord vault
    ) {
        CosmiliteOmniToolExtraEvents.disableAllOmniToolPhase(sp, sl.getGameTime() + 80L);
        BlockPos out = vault.exitPos;
        sp.teleportTo(sl, out.getX() + 0.5D, out.getY(), out.getZ() + 0.5D, sp.getYRot(), sp.getXRot());
        sp.setDeltaMovement(Vec3.ZERO);
        sp.hurtMarked = true;
        sl.playSound(null, out, SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 0.9F, 1.35F);
        sp.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.vault_anti_phase")
                        .withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD),
                true);
    }
}
