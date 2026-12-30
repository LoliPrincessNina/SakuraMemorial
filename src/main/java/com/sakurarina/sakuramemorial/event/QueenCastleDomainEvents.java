package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Zero-loophole enforcement for the Queen of Hearts' Royal Castle prohibition,
 * 5-chunk external mod entity exclusion zone, lightning ban, chest-looted tracking,
 * pre-buff clamping, block protection, and arena combat lock.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class QueenCastleDomainEvents {

    private static final Set<String> ALLOWED_NAMESPACES = Set.of("minecraft", "ae2", "sakuramemorial");
    private static final Set<UUID> VERIFIED_INSIDE_CASTLE = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private QueenCastleDomainEvents() {
    }

    public static boolean isAllowedNamespace(String namespace) {
        return ALLOWED_NAMESPACES.contains(namespace);
    }

    public static boolean isPureItemStack(ItemStack stack) {
        return isPureItemStackRecursive(stack, false, 0);
    }

    private static boolean isPureItemStackRecursive(ItemStack stack, boolean allowOwnTerminal, int depth) {
        if (stack.isEmpty() || depth > 5) {
            return true;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        String ns = id.getNamespace();
        String path = id.getPath();

        // Special exemption: ServerConfig-whitelisted external items (defaults to Explorer's & Nature's Compass)
        if (com.sakurarina.sakuramemorial.config.SakuraServerConfig.isQueenCastleWhitelistedItem(stack)) {
            return true;
        }
        // Special exemption: our Wireless Mnemosyne Terminal & ae2wtlib WUT containing it
        if (allowOwnTerminal && depth == 0) {
            if (ModItems.WIRELESS_MNEMOSYNE_TERMINAL != null
                    && stack.is(ModItems.WIRELESS_MNEMOSYNE_TERMINAL.get())) {
                return true;
            }
            if (ns.equals("ae2wtlib") && path.equals("wireless_universal_terminal")) {
                return true;
            }
        }
        if (!isAllowedNamespace(ns)) {
            return false;
        }

        // Inspect nested containers (Shulker Boxes, Bags, AE2 cells/terminals, etc.)
        ItemContainerContents container = stack.get(DataComponents.CONTAINER);
        if (container != null) {
            for (int i = 0; i < container.getSlots(); i++) {
                if (!isPureItemStackRecursive(container.getStackInSlot(i), false, depth + 1)) {
                    return false;
                }
            }
        }
        BundleContents bundle = stack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) {
            for (ItemStack inner : bundle.items()) {
                if (!isPureItemStackRecursive(inner, false, depth + 1)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Checks a player's inventory, offhand, cursor, and Curios for kickable contraband.
     * Optionally strips non-AE2LT Binding-Cursed armor into the player's inventory/gate exit.
     */
    public static ItemStack findKickableContraband(ServerPlayer player, boolean stripBindingArmor) {
        // 1. Armor slots
        EquipmentSlot[] armorSlots = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        };
        for (EquipmentSlot slot : armorSlots) {
            ItemStack piece = player.getItemBySlot(slot);
            if (!piece.isEmpty() && !isPureItemStackRecursive(piece, false, 0)) {
                String ns = BuiltInRegistries.ITEM.getKey(piece.getItem()).getNamespace();
                boolean hasBinding = EnchantmentHelper.has(piece, EnchantmentEffectComponents.PREVENT_ARMOR_CHANGE);
                if (stripBindingArmor && hasBinding && !ns.equals("ae2lt")) {
                    // Unequip Binding-Cursed non-AE2LT armor into inventory so the player gets kicked cleanly
                    player.setItemSlot(slot, ItemStack.EMPTY);
                    if (!player.getInventory().add(piece)) {
                        player.drop(piece, false);
                    }
                }
                return piece;
            }
        }

        // 2. Main inventory (including hotbar & offhand)
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && !isPureItemStackRecursive(st, true, 0)) {
                return st;
            }
        }

        // 3. Cursor carried item
        ItemStack carried = player.containerMenu.getCarried();
        if (!carried.isEmpty() && !isPureItemStackRecursive(carried, true, 0)) {
            return carried;
        }

        // 4. Curios (allows unremovable Seven Curses while stripping positive & Apotheosis modifiers)
        return com.sakurarina.sakuramemorial.compat.curios.CuriosBridge
                .inspectAndSuppressCastleCurios(player, s -> isPureItemStackRecursive(s, true, 0));
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) {
            return;
        }
        Entity entity = event.getEntity();
        if (entity instanceof Player) {
            return;
        }
        WonderlandCastleSavedData.CastleRecord castle =
                WonderlandCastleSavedData.get(sl).findActiveCastleInBuffer(sl, entity.blockPosition());
        if (castle == null) {
            return;
        }
        if (entity instanceof LightningBolt) {
            event.setCanceled(true);
            return;
        }
        if (entity instanceof ItemEntity itemEntity) {
            if (castle.castleBox.isInside(entity.blockPosition()) && !isPureItemStack(itemEntity.getItem())) {
                ejectItemToGate(sl, itemEntity, castle);
            }
            return;
        }
        ResourceLocation typeId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        if (!isAllowedNamespace(typeId.getNamespace())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel sl) || sl.getGameTime() % 10 != 0) {
            return;
        }
        if (sl.players().isEmpty()) {
            return;
        }
        WonderlandCastleSavedData sd = WonderlandCastleSavedData.get(sl);
        int minY = sl.getMinBuildHeight();
        int maxY = sl.getMaxBuildHeight();

        for (WonderlandCastleSavedData.CastleRecord castle : sd.getAllCastles()) {
            if (!castle.isProhibitionActive()) {
                continue;
            }
            double centerX = (castle.castleBox.minX() + castle.castleBox.maxX()) * 0.5;
            double centerZ = (castle.castleBox.minZ() + castle.castleBox.maxZ()) * 0.5;
            boolean anyPlayerNear = false;
            for (ServerPlayer sp : sl.players()) {
                double dx = sp.getX() - centerX;
                double dz = sp.getZ() - centerZ;
                if (dx * dx + dz * dz <= 288.0D * 288.0D) {
                    anyPlayerNear = true;
                    break;
                }
            }
            if (!anyPlayerNear) {
                continue;
            }
            AABB bufferAabb = new AABB(
                    castle.castleBox.minX() - WonderlandCastleSavedData.EXTERNAL_BUFFER_BLOCKS,
                    minY,
                    castle.castleBox.minZ() - WonderlandCastleSavedData.EXTERNAL_BUFFER_BLOCKS,
                    castle.castleBox.maxX() + 1 + WonderlandCastleSavedData.EXTERNAL_BUFFER_BLOCKS,
                    maxY,
                    castle.castleBox.maxZ() + 1 + WonderlandCastleSavedData.EXTERNAL_BUFFER_BLOCKS
            );
            List<Entity> stray = sl.getEntities((Entity) null, bufferAabb, e -> !(e instanceof Player));
            for (Entity e : stray) {
                if (e instanceof LightningBolt) {
                    e.discard();
                    continue;
                }
                if (e instanceof ItemEntity itemEntity) {
                    if (castle.castleBox.isInside(e.blockPosition()) && !isPureItemStack(itemEntity.getItem())) {
                        ejectItemToGate(sl, itemEntity, castle);
                    }
                    continue;
                }
                String ns = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace();
                if (!isAllowedNamespace(ns)) {
                    if (e instanceof Projectile || !(e instanceof LivingEntity)) {
                        e.discard();
                    } else {
                        e.ejectPassengers();
                        BlockPos exit = castle.gateExitPos;
                        double dx = e.getX() - (castle.castleBox.minX() + castle.castleBox.maxX()) * 0.5;
                        double dz = e.getZ() - (castle.castleBox.minZ() + castle.castleBox.maxZ()) * 0.5;
                        double len = Math.max(1.0, Math.hypot(dx, dz));
                        double pushX = (castle.castleBox.minX() + castle.castleBox.maxX()) * 0.5
                                + (dx / len) * (WonderlandCastleSavedData.EXTERNAL_BUFFER_BLOCKS + 30);
                        double pushZ = (castle.castleBox.minZ() + castle.castleBox.maxZ()) * 0.5
                                + (dz / len) * (WonderlandCastleSavedData.EXTERNAL_BUFFER_BLOCKS + 30);
                        e.teleportTo(pushX, Math.max(exit.getY(), e.getY()), pushZ);
                    }
                }
            }

            // Combat lock upkeep: verify locked combatants haven't escaped or died
            if (castle.state == WonderlandCastleSavedData.CastleState.ACTIVE_COMBAT) {
                Iterator<UUID> it = castle.lockedCombatants.iterator();
                while (it.hasNext()) {
                    UUID cid = it.next();
                    ServerPlayer sp = sl.getServer().getPlayerList().getPlayer(cid);
                    if (sp == null || !sp.isAlive() || sp.level() != sl
                            || !castle.castleBox.inflatedBy(6).isInside(sp.blockPosition())) {
                        it.remove();
                    }
                }
                if (castle.lockedCombatants.isEmpty()) {
                    resetQueenAsUnsummoned(sl, sd, castle);
                }
            }
        }
    }

    private static void resetQueenAsUnsummoned(
            ServerLevel sl, WonderlandCastleSavedData sd, WonderlandCastleSavedData.CastleRecord castle
    ) {
        UUID oldQueenId = castle.activeQueenId;
        if (oldQueenId != null) {
            Entity q = sl.getEntity(oldQueenId);
            if (q instanceof QueenOfHeartsEntity queen && queen.isAlive()) {
                queen.discard();
            }
            castle.activeQueenId = null;
        }
        QueenOfHeartsEntity.cleanupQueenBattleEntities(sl, castle, oldQueenId, AABB.of(castle.castleBox).inflate(24.0D));
        castle.state = WonderlandCastleSavedData.CastleState.PROHIBITED_DORMANT;
        castle.lockedCombatants.clear();
        sd.setDirty();
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ServerLevel sl = player.serverLevel();
        WonderlandCastleSavedData sd = WonderlandCastleSavedData.get(sl);

        // Enforce arena containment for locked combatants even if they slipped 1-5 blocks past wall
        for (WonderlandCastleSavedData.CastleRecord castle : sd.getAllCastles()) {
            if (castle.state == WonderlandCastleSavedData.CastleState.ACTIVE_COMBAT
                    && castle.lockedCombatants.contains(player.getUUID())) {
                if (!castle.castleBox.isInside(player.blockPosition())) {
                    double cx = clamp(player.getX(), castle.castleBox.minX() + 1.5, castle.castleBox.maxX() - 0.5);
                    double cy = clamp(player.getY(), castle.castleBox.minY() + 2.0, castle.castleBox.maxY() - 1.0);
                    double cz = clamp(player.getZ(), castle.castleBox.minZ() + 1.5, castle.castleBox.maxZ() - 0.5);
                    player.teleportTo(cx, cy, cz);
                    player.setDeltaMovement(Vec3.ZERO);
                    player.hurtMarked = true;
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.castle_no_escape")
                                    .withStyle(ChatFormatting.RED),
                            true);
                }
            }
        }

        if (player.isCreative() || player.isSpectator()) {
            return;
        }

        WonderlandCastleSavedData.CastleRecord castle = sd.findActiveCastleContaining(player.blockPosition());
        if (castle == null) {
            VERIFIED_INSIDE_CASTLE.remove(player.getUUID());
            return;
        }

        // Audit immediately on entry, then every 10 ticks while inside to eliminate steady-state tick overhead
        boolean firstEntry = VERIFIED_INSIDE_CASTLE.add(player.getUUID());
        if (!firstEntry && player.tickCount % 10 != 0) {
            return;
        }

        // Prevent non-combatant players from intruding during an active locked battle
        if (castle.state == WonderlandCastleSavedData.CastleState.ACTIVE_COMBAT
                && !castle.lockedCombatants.contains(player.getUUID())) {
            kickPlayerToGate(sl, player, castle,
                    Component.translatable("message.sakuramemorial.wonderland.castle_locked"));
            return;
        }

        // Check contraband (armor stripping for non-AE2LT binding curse, direct kick for AE2LT phase lock / others)
        ItemStack contraband = findKickableContraband(player, true);
        if (!contraband.isEmpty()) {
            String ns = BuiltInRegistries.ITEM.getKey(contraband.getItem()).getNamespace();
            Component msg = ns.equals("ae2lt")
                    ? Component.translatable("message.sakuramemorial.wonderland.castle_kick_ae2lt", contraband.getHoverName())
                    : Component.translatable("message.sakuramemorial.wonderland.castle_kick", contraband.getHoverName());
            kickPlayerToGate(sl, player, castle, msg);
            return;
        }

        // Purge non-whitelist potion effects & clamp Resistance / Strength to level II max
        List<net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>> removeEffects = new ArrayList<>();
        List<MobEffectInstance> clampedEffects = new ArrayList<>();
        for (MobEffectInstance inst : player.getActiveEffects()) {
            var key = BuiltInRegistries.MOB_EFFECT.getKey(inst.getEffect().value());
            if (key != null && !key.getNamespace().equals("minecraft") && !key.getNamespace().equals("sakuramemorial")) {
                removeEffects.add(inst.getEffect());
            } else if ((inst.is(MobEffects.DAMAGE_RESISTANCE) || inst.is(MobEffects.DAMAGE_BOOST))
                    && inst.getAmplifier() > 1) {
                clampedEffects.add(new MobEffectInstance(inst.getEffect(), inst.getDuration(), 1,
                        inst.isAmbient(), inst.isVisible(), inst.showIcon()));
            }
        }
        for (var eff : removeEffects) {
            player.removeEffect(eff);
        }
        for (MobEffectInstance clamped : clampedEffects) {
            player.removeEffect(clamped.getEffect());
            player.addEffect(clamped);
        }

        // Strip foreign AttributeModifiers (e.g. pre-applied Apotheosis / external permanent buffs)
        for (var attrInst : player.getAttributes().getSyncableAttributes()) {
            List<ResourceLocation> stripIds = new ArrayList<>();
            for (var mod : attrInst.getModifiers()) {
                String ns = mod.id().getNamespace();
                if (!ns.equals("minecraft") && !ns.equals("ae2")
                        && !ns.equals("sakuramemorial") && !ns.equals("neoforge")) {
                    stripIds.add(mod.id());
                }
            }
            for (ResourceLocation id : stripIds) {
                attrInst.removeModifier(id);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityTeleport(EntityTeleportEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        VERIFIED_INSIDE_CASTLE.remove(player.getUUID());
        ServerLevel sl = player.serverLevel();
        for (WonderlandCastleSavedData.CastleRecord castle : WonderlandCastleSavedData.get(sl).getAllCastles()) {
            if (castle.state == WonderlandCastleSavedData.CastleState.ACTIVE_COMBAT
                    && castle.lockedCombatants.contains(player.getUUID())) {
                BlockPos target = BlockPos.containing(event.getTargetX(), event.getTargetY(), event.getTargetZ());
                if (!castle.castleBox.isInside(target)) {
                    event.setCanceled(true);
                    player.displayClientMessage(
                            Component.translatable("message.sakuramemorial.wonderland.castle_no_escape")
                                    .withStyle(ChatFormatting.RED),
                            true);
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        VERIFIED_INSIDE_CASTLE.remove(player.getUUID());
        ServerLevel sl = player.serverLevel();
        WonderlandCastleSavedData sd = WonderlandCastleSavedData.get(sl);
        for (WonderlandCastleSavedData.CastleRecord castle : sd.getAllCastles()) {
            if (castle.lockedCombatants.remove(player.getUUID()) && castle.lockedCombatants.isEmpty()
                    && castle.state == WonderlandCastleSavedData.CastleState.ACTIVE_COMBAT) {
                resetQueenAsUnsummoned(sl, sd, castle);
            }
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.isCreative()) {
            return;
        }
        if (WonderlandCastleSavedData.isInActiveProhibitionCastle(player.serverLevel(), event.getPos())) {
            event.setCanceled(true);
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.castle_no_modify")
                            .withStyle(ChatFormatting.RED),
                    true);
        }
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.isCreative()) {
            return;
        }
        if (event.getLevel() instanceof ServerLevel sl
                && WonderlandCastleSavedData.isInActiveProhibitionCastle(sl, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) {
            return;
        }
        var state = sl.getBlockState(event.getPos());
        if (state.is(Blocks.CHEST) || state.getBlock() instanceof ChestBlock) {
            WonderlandCastleSavedData sd = WonderlandCastleSavedData.get(sl);
            var castle = sd.findCastleContaining(event.getPos());
            if (castle != null && !castle.chestsLootedOnce
                    && !event.getPos().equals(castle.localToWorld(new BlockPos(68, 6, 120)))) {
                castle.chestsLootedOnce = true;
                sd.setDirty();
            }
        }
        if (event.getEntity() instanceof ServerPlayer player && !player.isCreative()
                && event.getItemStack().getItem() instanceof BucketItem
                && WonderlandCastleSavedData.isInActiveProhibitionCastle(sl, event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel sl)) {
            return;
        }
        WonderlandCastleSavedData sd = WonderlandCastleSavedData.get(sl);
        event.getAffectedBlocks().removeIf(pos -> sd.findActiveCastleContaining(pos) != null);
    }

    private static void kickPlayerToGate(
            ServerLevel sl, ServerPlayer player, WonderlandCastleSavedData.CastleRecord castle, Component reason
    ) {
        BlockPos exit = castle.gateExitPos;
        sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                player.getX(), player.getY() + 1.0, player.getZ(), 20, 0.5, 0.7, 0.5, 0.05);
        player.teleportTo(exit.getX() + 0.5, exit.getY() + 0.1, exit.getZ() + 0.5);
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        sl.playSound(null, exit, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.85F, 0.9F);
        player.displayClientMessage(reason.copy().withStyle(ChatFormatting.RED), true);
    }

    private static void ejectItemToGate(
            ServerLevel sl, ItemEntity itemEntity, WonderlandCastleSavedData.CastleRecord castle
    ) {
        BlockPos exit = castle.gateExitPos;
        itemEntity.teleportTo(exit.getX() + 0.5, exit.getY() + 0.5, exit.getZ() + 0.5);
        itemEntity.setDeltaMovement(0.0, 0.25, 0.0);
    }

    @SubscribeEvent
    public static void onLivingDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            clearPlayerFromAllQueenBossBars(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            clearPlayerFromAllQueenBossBars(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            clearPlayerFromAllQueenBossBars(sp);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer orig) {
            clearPlayerFromAllQueenBossBars(orig);
        }
        if (event.getEntity() instanceof ServerPlayer cloned) {
            clearPlayerFromAllQueenBossBars(cloned);
        }
    }

    private static void clearPlayerFromAllQueenBossBars(ServerPlayer sp) {
        if (sp.getServer() == null) {
            return;
        }
        for (ServerLevel lvl : sp.getServer().getAllLevels()) {
            for (WonderlandCastleSavedData.CastleRecord rec : WonderlandCastleSavedData.get(lvl).getAllCastles()) {
                if (rec.activeQueenId != null && lvl.getEntity(rec.activeQueenId) instanceof QueenOfHeartsEntity queen) {
                    queen.removeBossBarPlayer(sp);
                }
            }
        }
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
