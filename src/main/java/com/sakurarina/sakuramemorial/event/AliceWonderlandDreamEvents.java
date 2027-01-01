package com.sakurarina.sakuramemorial.event;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity;
import com.sakurarina.sakuramemorial.entity.WhiteRabbitEntity;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandTier;
import com.sakurarina.sakuramemorial.sound.ModSounds;
import com.sakurarina.sakuramemorial.worlddata.WonderlandCastleSavedData;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles entering and waking from the <b>Alice in Wonderland</b> ({@code sakuramemorial:alice_in_wonderland}) dimension:
 * <ul>
 *   <li>Right-clicking a Pink Bed near the core of a formed <b>Sakura Wonderland</b> with a {@link WhiteRabbitEntity}
 *       nearby requires physical Speed, Parallel, and Thread tiers &ge; <b>Memorial</b> (no catalysis).</li>
 *   <li>Allows dream sleep at any time of day; after 50 ticks (~2.5s) transitions the player into Wonderland
 *       (bypassing multiplayer night-skip waits) and creates a small checkered Looking-Glass arrival pad.</li>
 *   <li>Right-clicking a Looking-Glass Return Mirror or a Pink Bed inside Wonderland wakes the player back up.</li>
 * </ul>
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID)
public final class AliceWonderlandDreamEvents {

    private static final String RETURN_TAG = "sakuramemorial.wonderland_return";
    private static final int DREAM_SLEEP_TICKS = 50;
    private static final int CORE_HORIZONTAL_RADIUS_SQ = 100; // 10-block radius covers Victorian gazebo
    private static final int CORE_VERTICAL_TOLERANCE = 3;
    private static final double RABBIT_SEARCH_RADIUS = 14.0D;

    private static final Set<UUID> ALLOW_DAY_DREAM_SLEEP = ConcurrentHashMap.newKeySet();
    private static final Map<UUID, Integer> DREAM_SLEEP_PROGRESS = new ConcurrentHashMap<>();
    private static final Map<UUID, BlockPos> DREAM_ORIGIN_POS = new ConcurrentHashMap<>();
    private static final Map<UUID, UUID> DREAM_GUIDE_RABBIT = new ConcurrentHashMap<>();

    private AliceWonderlandDreamEvents() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClickBed(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.isShiftKeyDown()) {
            return;
        }
        Level level = event.getLevel();
        BlockPos clickedPos = event.getPos();
        BlockState state = level.getBlockState(clickedPos);
        if (!(state.getBlock() instanceof BedBlock)) {
            return;
        }
        boolean isPinkBed = state.is(Blocks.PINK_BED);
        if (level.isClientSide) {
            // Instant client-side cancellation inside Wonderland (Pink Bed wake-up)
            // and inside any formed Sakura Wonderland in non-bedWorks dimensions (prevent explosion flicker)
            if (level.dimension().equals(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL)) {
                if (isPinkBed) {
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.SUCCESS);
                }
            } else if (!BedBlock.canSetSpawn(level)) {
                BlockPos bedHeadPos = resolveBedHead(clickedPos, state);
                if (SakuraWonderlandCoreBlockEntity.findFormedWonderlandContaining(level, bedHeadPos) != null) {
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.SUCCESS);
                }
            }
            return;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }

        // Inside Wonderland: Pink Bed wakes the player back to their saved real-world position
        if (level.dimension().equals(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL)) {
            if (isPinkBed) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                returnFromWonderland(serverPlayer);
            }
            return;
        }

        BlockPos bedHeadPos = resolveBedHead(clickedPos, state);
        SakuraWonderlandCoreBlockEntity core =
                SakuraWonderlandCoreBlockEntity.findFormedWonderlandContaining(level, bedHeadPos);
        if (core == null) {
            return;
        }

        boolean unsafeDim = !BedBlock.canSetSpawn(level);
        if (!isPinkBed) {
            if (unsafeDim) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                serverPlayer.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.dream_need_pink_bed")
                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                        true);
            }
            return;
        }

        BlockPos cp = core.getBlockPos();
        int dx = bedHeadPos.getX() - cp.getX();
        int dz = bedHeadPos.getZ() - cp.getZ();
        if ((dx * dx + dz * dz) > CORE_HORIZONTAL_RADIUS_SQ
                || Math.abs(bedHeadPos.getY() - cp.getY()) > CORE_VERTICAL_TOLERANCE) {
            if (unsafeDim) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                serverPlayer.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.dream_too_far_from_core")
                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                        true);
            }
            return;
        }
        List<WhiteRabbitEntity> rabbits = level.getEntitiesOfClass(
                WhiteRabbitEntity.class,
                new AABB(bedHeadPos).inflate(RABBIT_SEARCH_RADIUS, 6.0D, RABBIT_SEARCH_RADIUS),
                WhiteRabbitEntity::isAlive
        );
        if (rabbits.isEmpty()) {
            if (unsafeDim) {
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.SUCCESS);
                serverPlayer.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.dream_need_white_rabbit")
                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                        true);
            }
            return;
        }

        // All ritual geometry conditions met — enforce physical Memorial tier across Speed, Parallel, Thread
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!core.meetsMinPhysicalTier(SakuraWonderlandTier.MEMORIAL)) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.dream_need_memorial_tier")
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true);
            return;
        }

        UUID uuid = serverPlayer.getUUID();
        WhiteRabbitEntity nearestRabbit = rabbits.stream()
                .min(java.util.Comparator.comparingDouble(r -> r.distanceToSqr(
                        bedHeadPos.getX() + 0.5, bedHeadPos.getY(), bedHeadPos.getZ() + 0.5)))
                .orElse(rabbits.get(0));
        DREAM_GUIDE_RABBIT.put(uuid, nearestRabbit.getUUID());
        ALLOW_DAY_DREAM_SLEEP.add(uuid);
        DREAM_ORIGIN_POS.put(uuid, bedHeadPos.above());
        DREAM_SLEEP_PROGRESS.put(uuid, 0);

        var sleepResult = serverPlayer.startSleepInBed(bedHeadPos);
        if (sleepResult.left().isPresent()) {
            ALLOW_DAY_DREAM_SLEEP.remove(uuid);
            DREAM_SLEEP_PROGRESS.remove(uuid);
            DREAM_ORIGIN_POS.remove(uuid);
            DREAM_GUIDE_RABBIT.remove(uuid);
            var msg = sleepResult.left().get().getMessage();
            if (msg != null) {
                serverPlayer.displayClientMessage(msg, true);
            }
        } else {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.dream_starting")
                            .withStyle(ChatFormatting.LIGHT_PURPLE),
                    true);
            if (level instanceof ServerLevel sl) {
                sl.playSound(null, bedHeadPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.25F);
            }
        }
    }

    @SubscribeEvent
    public static void onCanPlayerSleep(CanPlayerSleepEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp
                && ALLOW_DAY_DREAM_SLEEP.contains(sp.getUUID())) {
            Player.BedSleepingProblem problem = event.getVanillaProblem();
            if (problem == Player.BedSleepingProblem.NOT_POSSIBLE_NOW
                    || problem == Player.BedSleepingProblem.NOT_SAFE
                    || problem == Player.BedSleepingProblem.TOO_FAR_AWAY
                    || problem == Player.BedSleepingProblem.NOT_POSSIBLE_HERE) {
                event.setProblem(null);
            }
        }
    }

    @SubscribeEvent
    public static void onCanContinueSleeping(CanContinueSleepingEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp
                && ALLOW_DAY_DREAM_SLEEP.contains(sp.getUUID())) {
            event.setContinueSleeping(true);
        }
    }

    @SubscribeEvent
    public static void onPlayerSetSpawn(PlayerSetSpawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer sp) {
            if (ALLOW_DAY_DREAM_SLEEP.contains(sp.getUUID())
                    || event.getSpawnLevel().equals(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL)) {
                // Never overwrite real-world spawn with a dream bed or trap player's respawn inside Wonderland!
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (event.getOriginal().getPersistentData().contains(RETURN_TAG)) {
            event.getEntity().getPersistentData().put(RETURN_TAG,
                    event.getOriginal().getPersistentData().getCompound(RETURN_TAG).copy());
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer sp)) {
            return;
        }
        UUID uuid = sp.getUUID();
        Integer prog = DREAM_SLEEP_PROGRESS.get(uuid);
        if (prog == null) {
            return;
        }
        if (!sp.isSleeping()) {
            ALLOW_DAY_DREAM_SLEEP.remove(uuid);
            DREAM_SLEEP_PROGRESS.remove(uuid);
            DREAM_ORIGIN_POS.remove(uuid);
            DREAM_GUIDE_RABBIT.remove(uuid);
            return;
        }
        int next = prog + 1;
        DREAM_SLEEP_PROGRESS.put(uuid, next);

        ServerLevel sl = sp.serverLevel();
        if (next % 4 == 0) {
            sl.sendParticles(ParticleTypes.CHERRY_LEAVES,
                    sp.getX(), sp.getY() + 0.6, sp.getZ(),
                    5, 0.9, 0.4, 0.9, 0.04);
            sl.sendParticles(ParticleTypes.END_ROD,
                    sp.getX(), sp.getY() + 0.8, sp.getZ(),
                    3, 0.6, 0.5, 0.6, 0.02);
        }

        if (next >= DREAM_SLEEP_TICKS) {
            BlockPos returnPos = DREAM_ORIGIN_POS.getOrDefault(uuid, sp.blockPosition());
            UUID rabbitId = DREAM_GUIDE_RABBIT.remove(uuid);
            ResourceKey<Level> returnDim = sp.level().dimension();
            ALLOW_DAY_DREAM_SLEEP.remove(uuid);
            DREAM_SLEEP_PROGRESS.remove(uuid);
            DREAM_ORIGIN_POS.remove(uuid);

            sp.stopSleepInBed(true, true);
            enterWonderland(sp, returnDim, returnPos, rabbitId);
        }
    }

    private static void enterWonderland(
            ServerPlayer player,
            ResourceKey<Level> returnDim,
            BlockPos returnPos,
            @org.jetbrains.annotations.Nullable UUID rabbitId
    ) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ServerLevel target = server.getLevel(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL);
        if (target == null) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.dimension_missing")
                            .withStyle(ChatFormatting.RED),
                    false);
            return;
        }

        BlockPos anchorPos = findOrBuildArrivalMirror(target, 0, 0);
        Vec3 spawnVec = new Vec3(anchorPos.getX() + 0.5, anchorPos.getY() + 0.1, anchorPos.getZ() + 1.5);

        // Persist exact return location & Wonderland arrival mirror anchor
        CompoundTag ret = new CompoundTag();
        ret.putString("Dim", returnDim.location().toString());
        ret.putInt("X", returnPos.getX());
        ret.putInt("Y", returnPos.getY());
        ret.putInt("Z", returnPos.getZ());
        ret.putInt("AnchorX", anchorPos.getX());
        ret.putInt("AnchorY", anchorPos.getY());
        ret.putInt("AnchorZ", anchorPos.getZ());

        // Bring the guiding White Rabbit along beside the Looking-Glass Return Mirror!
        ServerLevel originLevel = player.serverLevel();
        WhiteRabbitEntity guideRabbit = null;
        if (rabbitId != null && originLevel.getEntity(rabbitId) instanceof WhiteRabbitEntity found && found.isAlive()) {
            guideRabbit = found;
        } else {
            List<WhiteRabbitEntity> nearby = originLevel.getEntitiesOfClass(
                    WhiteRabbitEntity.class,
                    new AABB(returnPos).inflate(16.0D, 8.0D, 16.0D),
                    WhiteRabbitEntity::isAlive);
            if (!nearby.isEmpty()) {
                guideRabbit = nearby.get(0);
            }
        }
        if (guideRabbit != null) {
            Vec3 rabbitDest = new Vec3(anchorPos.getX() + 1.35, anchorPos.getY() + 0.1, anchorPos.getZ() + 0.5);
            net.minecraft.world.entity.Entity moved = guideRabbit.changeDimension(new DimensionTransition(
                    target, rabbitDest, Vec3.ZERO, -90.0F, 0.0F, DimensionTransition.DO_NOTHING));
            if (moved instanceof WhiteRabbitEntity movedRabbit) {
                movedRabbit.setDreamGuideAnchor(anchorPos);
                movedRabbit.setPoliteStanding(true);
                ret.putUUID("GuideRabbit", movedRabbit.getUUID());
            } else {
                ret.putUUID("GuideRabbit", guideRabbit.getUUID());
            }
        }
        player.getPersistentData().put(RETURN_TAG, ret);
        // Also persist in Overworld SavedData so death/respawn/End transitions NEVER lose the exact dream entry point!
        if (!returnDim.equals(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL)) {
            WonderlandCastleSavedData.get(server.overworld()).setDreamReturn(player.getUUID(), ret);
        }

        player.changeDimension(new DimensionTransition(
                target,
                spawnVec,
                Vec3.ZERO,
                180.0F,
                0.0F,
                DimensionTransition.PLACE_PORTAL_TICKET
        ));
        target.playSound(null, spawnVec.x, spawnVec.y, spawnVec.z,
                ModSounds.WONDERLAND_ENTER.get(), SoundSource.PLAYERS, 0.95F, 1.0F);
        target.sendParticles(ParticleTypes.CHERRY_LEAVES,
                spawnVec.x, spawnVec.y + 1.0, spawnVec.z, 36, 1.2, 1.0, 1.2, 0.08);
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.dream_entered")
                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                true);
    }

    public static boolean returnFromWonderland(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }
        ResourceKey<Level> targetDim = Level.OVERWORLD;
        BlockPos targetPos = null;
        BlockPos anchorPos = null;
        UUID guideRabbitId = null;

        // 1. Read saved dream-entry point from player PersistentData OR Overworld SavedData fallback
        CompoundTag ret = null;
        if (player.getPersistentData().contains(RETURN_TAG)) {
            ret = player.getPersistentData().getCompound(RETURN_TAG);
        } else {
            ret = WonderlandCastleSavedData.get(server.overworld()).getDreamReturn(player.getUUID());
            if (ret != null) {
                player.getPersistentData().put(RETURN_TAG, ret.copy());
            }
        }

        if (ret != null) {
            ResourceLocation dimId = ResourceLocation.tryParse(ret.getString("Dim"));
            if (dimId != null) {
                ResourceKey<Level> parsed = ResourceKey.create(Registries.DIMENSION, dimId);
                if (!parsed.equals(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL)) {
                    targetDim = parsed;
                    targetPos = new BlockPos(ret.getInt("X"), ret.getInt("Y"), ret.getInt("Z"));
                }
            }
            if (ret.contains("AnchorX")) {
                anchorPos = new BlockPos(ret.getInt("AnchorX"), ret.getInt("AnchorY"), ret.getInt("AnchorZ"));
            }
            if (ret.hasUUID("GuideRabbit")) {
                guideRabbitId = ret.getUUID("GuideRabbit");
            }
        }

        // 2. Hard anti-trap guard: NEVER bounce the player back into Alice in Wonderland!
        if (targetDim == null || targetDim.equals(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL)) {
            targetDim = Level.OVERWORLD;
            targetPos = null;
        }
        ServerLevel target = server.getLevel(targetDim);
        if (target == null) {
            target = server.overworld();
            targetPos = null;
        }
        if (targetPos == null) {
            if (!player.getRespawnDimension().equals(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL)
                    && player.getRespawnPosition() != null) {
                ServerLevel respawnLvl = server.getLevel(player.getRespawnDimension());
                if (respawnLvl != null) {
                    target = respawnLvl;
                    targetPos = player.getRespawnPosition();
                }
            }
            if (targetPos == null) {
                targetPos = target.getSharedSpawnPos();
            }
        }
        target.getChunk(targetPos.getX() >> 4, targetPos.getZ() >> 4);
        Vec3 dest = new Vec3(targetPos.getX() + 0.5, targetPos.getY() + 0.2, targetPos.getZ() + 0.5);

        // Return the guiding White Rabbit home if the destination doesn't already have one nearby
        if (anchorPos != null && player.serverLevel().dimension().equals(ModWorldgen.ALICE_IN_WONDERLAND_LEVEL)) {
            ServerLevel wonderLevel = player.serverLevel();
            wonderLevel.getChunk(anchorPos.getX() >> 4, anchorPos.getZ() >> 4);
            WhiteRabbitEntity guide = null;
            if (guideRabbitId != null && wonderLevel.getEntity(guideRabbitId) instanceof WhiteRabbitEntity found && found.isAlive()) {
                guide = found;
            } else {
                List<WhiteRabbitEntity> nearAnchor = wonderLevel.getEntitiesOfClass(
                        WhiteRabbitEntity.class,
                        new AABB(anchorPos).inflate(16.0D, 8.0D, 16.0D),
                        r -> r.isAlive() && r.getDreamGuideAnchor() != null);
                if (!nearAnchor.isEmpty()) {
                    guide = nearAnchor.get(0);
                }
            }
            target.getChunk(targetPos.getX() >> 4, targetPos.getZ() >> 4);
            boolean alreadyHasRabbit = !target.getEntitiesOfClass(
                    WhiteRabbitEntity.class,
                    new AABB(targetPos).inflate(14.0D, 6.0D, 14.0D),
                    WhiteRabbitEntity::isAlive).isEmpty();
            if (guide != null && !alreadyHasRabbit) {
                net.minecraft.world.entity.Entity returned = guide.changeDimension(new DimensionTransition(
                        target, dest.add(1.0, 0.0, 0.0), Vec3.ZERO, 0.0F, 0.0F, DimensionTransition.DO_NOTHING));
                if (returned instanceof WhiteRabbitEntity returnedRabbit) {
                    returnedRabbit.setDreamGuideAnchor(null);
                }
            }
        }

        player.changeDimension(new DimensionTransition(
                target,
                dest,
                Vec3.ZERO,
                player.getYRot(),
                player.getXRot(),
                DimensionTransition.PLACE_PORTAL_TICKET
        ));
        target.playSound(null, dest.x, dest.y, dest.z,
                ModSounds.WONDERLAND_EXIT.get(), SoundSource.PLAYERS, 0.95F, 1.0F);
        player.displayClientMessage(
                Component.translatable("message.sakuramemorial.wonderland.dream_woke")
                        .withStyle(ChatFormatting.AQUA),
                true);
        return true;
    }

    /**
     * Locates an existing Looking-Glass Return Mirror near {@code (cx, cz)}, or finds a dry solid
     * surface spot in spiral order and places a neat 3×3 ivory/onyx checkered pad with the mirror.
     */
    private static BlockPos findOrBuildArrivalMirror(ServerLevel level, int cx, int cz) {
        for (int dx = -16; dx <= 16; dx++) {
            for (int dz = -16; dz <= 16; dz++) {
                int x = cx + dx;
                int z = cz + dz;
                int topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                for (int y = Math.max(level.getMinBuildHeight() + 1, topY - 4); y <= topY + 2; y++) {
                    BlockPos p = new BlockPos(x, y, z);
                    if (level.getBlockState(p).is(ModBlocks.LOOKING_GLASS_ANCHOR.get())) {
                        return p;
                    }
                }
            }
        }

        BlockPos landPos = findDrySurfacePos(level, cx, cz);
        int y = landPos.getY();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                BlockPos floor = new BlockPos(landPos.getX() + dx, y - 1, landPos.getZ() + dz);
                BlockState tile = (((dx + dz) & 1) == 0)
                        ? ModBlocks.IVORY_CHESS_TILE.get().defaultBlockState()
                        : ModBlocks.ONYX_CHESS_TILE.get().defaultBlockState();
                level.setBlock(floor, tile, 3);
                level.setBlock(floor.above(), Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(floor.above(2), Blocks.AIR.defaultBlockState(), 3);
            }
        }
        level.setBlock(landPos, ModBlocks.LOOKING_GLASS_ANCHOR.get().defaultBlockState()
                .setValue(com.sakurarina.sakuramemorial.block.StructureProtectedBlock.FROM_STRUCTURE, true), 3);
        return landPos;
    }

    private static BlockPos findDrySurfacePos(ServerLevel level, int startX, int startZ) {
        int seaLevel = level.getChunkSource().getGenerator().getSeaLevel();
        for (int radius = 0; radius <= 64; radius += 4) {
            for (int dx = -radius; dx <= radius; dx += 4) {
                for (int dz = -radius; dz <= radius; dz += 4) {
                    if (radius > 0 && Math.abs(dx) != radius && Math.abs(dz) != radius) {
                        continue;
                    }
                    int x = startX + dx;
                    int z = startZ + dz;
                    // Force chunk load at arrival column so heightmap is accurate
                    level.getChunk(x >> 4, z >> 4);
                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    BlockPos below = new BlockPos(x, y - 1, z);
                    if (y > seaLevel
                            && level.getBlockState(below).isSolidRender(level, below)
                            && level.getFluidState(below).isEmpty()) {
                        return new BlockPos(x, y, z);
                    }
                }
            }
        }
        level.getChunk(startX >> 4, startZ >> 4);
        int y = Math.max(seaLevel + 2,
                level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, startX, startZ));
        return new BlockPos(startX, y, startZ);
    }

    private static BlockPos resolveBedHead(BlockPos pos, BlockState state) {
        if (state.hasProperty(BedBlock.PART) && state.getValue(BedBlock.PART) == BedPart.FOOT) {
            return pos.relative(state.getValue(BedBlock.FACING));
        }
        return pos;
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        ALLOW_DAY_DREAM_SLEEP.clear();
        DREAM_SLEEP_PROGRESS.clear();
        DREAM_ORIGIN_POS.clear();
        DREAM_GUIDE_RABBIT.clear();
    }
}
