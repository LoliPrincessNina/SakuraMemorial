package com.sakurarina.sakuramemorial.worlddata;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.entity.CardSoldierEntity;
import com.sakurarina.sakuramemorial.entity.ModEntities;
import com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity;
import com.sakurarina.sakuramemorial.event.QueenCastleDomainEvents;
import com.sakurarina.sakuramemorial.worldgen.ModWorldgen;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Persistent server-side registry of all Queen of Hearts' Castles and their prohibition/combat states.
 */
public class WonderlandCastleSavedData extends SavedData {

    private static final String DATA_NAME = SakuraMemorial.MOD_ID + "_wonderland_castles";
    public static final int EXTERNAL_BUFFER_BLOCKS = 80; // 5 chunks around castle perimeter

    public enum CastleState {
        PROHIBITED_DORMANT,
        ACTIVE_COMBAT,
        CLEARED
    }

    public static final class CastleRecord {
        public final UUID castleId;
        public final BlockPos templateOrigin;
        public final Rotation rotation;
        public final BoundingBox castleBox;
        public final BoundingBox arenaBox;
        public final BlockPos gateExitPos;
        public CastleState state;
        @Nullable
        public UUID activeQueenId;
        public boolean chestsLootedOnce;
        public final Set<UUID> lockedCombatants = new HashSet<>();

        // Transient 2-step confirmation map: playerUUID -> expiryGameTime
        public final Map<UUID, Long> repairConfirmExpiry = new HashMap<>();

        public CastleRecord(
                UUID castleId,
                BlockPos templateOrigin,
                Rotation rotation,
                BoundingBox castleBox,
                BoundingBox arenaBox,
                BlockPos gateExitPos,
                CastleState state
        ) {
            this.castleId = castleId;
            this.templateOrigin = templateOrigin;
            this.rotation = rotation;
            this.castleBox = castleBox;
            this.arenaBox = arenaBox;
            this.gateExitPos = gateExitPos;
            this.state = state;
        }

        public boolean isProhibitionActive() {
            return this.state != CastleState.CLEARED;
        }

        public boolean isInExternalExclusionZone(BlockPos pos, int minY, int maxY) {
            return pos.getX() >= castleBox.minX() - EXTERNAL_BUFFER_BLOCKS
                    && pos.getX() <= castleBox.maxX() + EXTERNAL_BUFFER_BLOCKS
                    && pos.getZ() >= castleBox.minZ() - EXTERNAL_BUFFER_BLOCKS
                    && pos.getZ() <= castleBox.maxZ() + EXTERNAL_BUFFER_BLOCKS
                    && pos.getY() >= minY && pos.getY() <= maxY;
        }

        public BlockPos getArenaCenterPos() {
            return new BlockPos(
                    (arenaBox.minX() + arenaBox.maxX()) / 2,
                    arenaBox.minY() + 2,
                    (arenaBox.minZ() + arenaBox.maxZ()) / 2
            );
        }

        public BlockPos localToWorld(BlockPos localPos) {
            return StructureTemplate.transform(localPos, Mirror.NONE, this.rotation, BlockPos.ZERO)
                    .offset(this.templateOrigin);
        }

        CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putUUID("Id", castleId);
            tag.putLong("Origin", templateOrigin.asLong());
            tag.putString("Rot", rotation.name());
            tag.putIntArray("CastleBox", new int[]{
                    castleBox.minX(), castleBox.minY(), castleBox.minZ(),
                    castleBox.maxX(), castleBox.maxY(), castleBox.maxZ()
            });
            tag.putIntArray("ArenaBox", new int[]{
                    arenaBox.minX(), arenaBox.minY(), arenaBox.minZ(),
                    arenaBox.maxX(), arenaBox.maxY(), arenaBox.maxZ()
            });
            tag.putLong("GateExit", gateExitPos.asLong());
            tag.putString("State", state.name());
            if (activeQueenId != null) {
                tag.putUUID("QueenId", activeQueenId);
            }
            tag.putBoolean("ChestsLooted", chestsLootedOnce);
            ListTag combatants = new ListTag();
            for (UUID u : lockedCombatants) {
                combatants.add(StringTag.valueOf(u.toString()));
            }
            tag.put("Combatants", combatants);
            return tag;
        }

        static CastleRecord load(CompoundTag tag) {
            UUID id = tag.getUUID("Id");
            BlockPos origin = BlockPos.of(tag.getLong("Origin"));
            Rotation rot = Rotation.valueOf(tag.getString("Rot"));
            int[] cb = tag.getIntArray("CastleBox");
            int[] ab = tag.getIntArray("ArenaBox");
            BoundingBox cBox = new BoundingBox(cb[0], cb[1], cb[2], cb[3], cb[4], cb[5]);
            BoundingBox aBox = new BoundingBox(ab[0], ab[1], ab[2], ab[3], ab[4], ab[5]);
            BlockPos exit = BlockPos.of(tag.getLong("GateExit"));
            CastleState state;
            try {
                state = CastleState.valueOf(tag.getString("State"));
            } catch (IllegalArgumentException e) {
                state = CastleState.PROHIBITED_DORMANT;
            }
            CastleRecord rec = new CastleRecord(id, origin, rot, cBox, aBox, exit, state);
            if (tag.hasUUID("QueenId")) {
                rec.activeQueenId = tag.getUUID("QueenId");
            }
            rec.chestsLootedOnce = tag.getBoolean("ChestsLooted");
            ListTag comb = tag.getList("Combatants", Tag.TAG_STRING);
            for (int i = 0; i < comb.size(); i++) {
                try {
                    rec.lockedCombatants.add(UUID.fromString(comb.getString(i)));
                } catch (IllegalArgumentException ignored) {
                }
            }
            return rec;
        }
    }

    private final Map<UUID, CastleRecord> castles = new LinkedHashMap<>();
    private final Map<UUID, CompoundTag> dreamReturns = new HashMap<>();

    public WonderlandCastleSavedData() {
    }

    public void setDreamReturn(UUID playerId, CompoundTag returnTag) {
        this.dreamReturns.put(playerId, returnTag.copy());
        setDirty();
    }

    @Nullable
    public CompoundTag getDreamReturn(UUID playerId) {
        CompoundTag tag = this.dreamReturns.get(playerId);
        return tag != null ? tag.copy() : null;
    }

    public static WonderlandCastleSavedData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new Factory<>(WonderlandCastleSavedData::new, WonderlandCastleSavedData::load),
                DATA_NAME
        );
    }

    public static WonderlandCastleSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
        WonderlandCastleSavedData data = new WonderlandCastleSavedData();
        ListTag list = tag.getList("Castles", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CastleRecord rec = CastleRecord.load(list.getCompound(i));
            data.castles.put(rec.castleId, rec);
        }
        if (tag.contains("DreamReturns", Tag.TAG_COMPOUND)) {
            CompoundTag dr = tag.getCompound("DreamReturns");
            for (String key : dr.getAllKeys()) {
                try {
                    data.dreamReturns.put(UUID.fromString(key), dr.getCompound(key).copy());
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (CastleRecord rec : castles.values()) {
            list.add(rec.save());
        }
        tag.put("Castles", list);
        CompoundTag dr = new CompoundTag();
        for (Map.Entry<UUID, CompoundTag> e : dreamReturns.entrySet()) {
            dr.put(e.getKey().toString(), e.getValue().copy());
        }
        tag.put("DreamReturns", dr);
        return tag;
    }

    public CastleRecord getOrRegisterCastle(BlockPos origin, Rotation rotation, BoundingBox castleBox) {
        for (CastleRecord rec : castles.values()) {
            if (rec.templateOrigin.equals(origin)) {
                return rec;
            }
        }
        BlockPos a1 = StructureTemplate.transform(new BlockPos(30, 4, 80), Mirror.NONE, rotation, BlockPos.ZERO).offset(origin);
        BlockPos a2 = StructureTemplate.transform(new BlockPos(106, 48, 146), Mirror.NONE, rotation, BlockPos.ZERO).offset(origin);
        BoundingBox arenaBox = BoundingBox.fromCorners(a1, a2);
        BlockPos gateExit = StructureTemplate.transform(new BlockPos(68, 3, -5), Mirror.NONE, rotation, BlockPos.ZERO).offset(origin);

        CastleRecord created = new CastleRecord(
                UUID.randomUUID(), origin, rotation, castleBox, arenaBox, gateExit, CastleState.PROHIBITED_DORMANT);
        castles.put(created.castleId, created);
        setDirty();
        return created;
    }

    public List<CastleRecord> getAllCastles() {
        return new ArrayList<>(castles.values());
    }

    @Nullable
    public CastleRecord getCastleById(UUID id) {
        return castles.get(id);
    }

    @Nullable
    public CastleRecord findCastleContaining(BlockPos pos) {
        for (CastleRecord rec : castles.values()) {
            if (rec.castleBox.isInside(pos)) {
                return rec;
            }
        }
        return null;
    }

    @Nullable
    public CastleRecord findActiveCastleContaining(BlockPos pos) {
        for (CastleRecord rec : castles.values()) {
            if (rec.isProhibitionActive() && rec.castleBox.isInside(pos)) {
                return rec;
            }
        }
        return null;
    }

    @Nullable
    public CastleRecord findActiveCastleInBuffer(ServerLevel level, BlockPos pos) {
        int minY = level.getMinBuildHeight();
        int maxY = level.getMaxBuildHeight();
        for (CastleRecord rec : castles.values()) {
            if (rec.isProhibitionActive() && rec.isInExternalExclusionZone(pos, minY, maxY)) {
                return rec;
            }
        }
        return null;
    }

    public static boolean isInActiveProhibitionOrBuffer(ServerLevel level, BlockPos pos) {
        return get(level).findActiveCastleInBuffer(level, pos) != null;
    }

    public static boolean isInActiveProhibitionCastle(ServerLevel level, BlockPos pos) {
        return get(level).findActiveCastleContaining(pos) != null;
    }

    public static boolean isPlayerInActiveQueenCombat(ServerLevel level, UUID playerId, BlockPos pos) {
        for (CastleRecord rec : get(level).castles.values()) {
            if (rec.state == CastleState.ACTIVE_COMBAT
                    && (rec.lockedCombatants.contains(playerId) || rec.castleBox.isInside(pos))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Handles the 2-step confirmation, Castle structure repair (preserving empty chests),
     * guard replenishment, combat lock, and Queen of Hearts summoning at the Trial Altar.
     */
    public static void handleAltarInteraction(
            ServerLevel level, ServerPlayer player, BlockPos altarPos, ItemStack sealStack
    ) {
        if (player.isCreative() || player.isSpectator()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.altar_no_creative")
                            .withStyle(ChatFormatting.RED),
                    true);
            return;
        }
        WonderlandCastleSavedData sd = get(level);
        CastleRecord castle = sd.findCastleContaining(altarPos);
        if (castle == null) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.altar_no_castle")
                            .withStyle(ChatFormatting.RED),
                    true);
            return;
        }
        // Check if an active Queen already exists in this Castle
        if (castle.activeQueenId != null) {
            Entity existing = level.getEntity(castle.activeQueenId);
            if (existing instanceof QueenOfHeartsEntity q && q.isAlive()) {
                player.displayClientMessage(
                        Component.translatable("message.sakuramemorial.wonderland.altar_already_active")
                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                        true);
                return;
            }
            castle.activeQueenId = null;
        }

        // Check player contraband before permitting trial start
        ItemStack contraband = QueenCastleDomainEvents.findKickableContraband(player, false);
        if (!contraband.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.castle_kick",
                            contraband.getHoverName()).withStyle(ChatFormatting.RED),
                    true);
            return;
        }

        long now = level.getGameTime();
        Long expiry = castle.repairConfirmExpiry.get(player.getUUID());
        if (expiry == null || now > expiry) {
            castle.repairConfirmExpiry.put(player.getUUID(), now + 200L);
            player.sendSystemMessage(
                    Component.translatable("message.sakuramemorial.wonderland.altar_confirm_warn")
                            .withStyle(ChatFormatting.GOLD));
            player.displayClientMessage(
                    Component.translatable("message.sakuramemorial.wonderland.altar_confirm_short")
                            .withStyle(ChatFormatting.GOLD),
                    true);
            level.playSound(null, altarPos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.9F, 0.9F);
            return;
        }

        // Confirmed! Consume seal, repair castle structure, lock combatants & summon Queen
        castle.repairConfirmExpiry.remove(player.getUUID());
        sealStack.shrink(1);

        repairCastleStructure(level, castle);

        // Stay dormant on throne until the player right-clicks the Queen to start the trial
        castle.state = CastleState.PROHIBITED_DORMANT;
        castle.lockedCombatants.clear();

        // Replenish 8 Card Soldiers across the Grand Royal Citadel
        BlockPos[] guardLocals = {
                new BlockPos(64, 3, 18),
                new BlockPos(72, 3, 18),
                new BlockPos(64, 3, 46),
                new BlockPos(72, 3, 46),
                new BlockPos(63, 5, 78),
                new BlockPos(73, 5, 78),
                new BlockPos(56, 5, 112),
                new BlockPos(80, 5, 112)
        };
        // Replenish resident Card Soldiers across the Grand Royal Citadel up to 8 total (no duplicate stacking!)
        int existingGuards = level.getEntitiesOfClass(
                CardSoldierEntity.class,
                net.minecraft.world.phys.AABB.of(castle.castleBox),
                cs -> cs.isAlive() && !cs.isSummonedMinion()).size();
        int toSpawn = Math.max(0, guardLocals.length - existingGuards);
        for (int s = 0; s < toSpawn; s++) {
            BlockPos wp = castle.localToWorld(guardLocals[s]);
            CardSoldierEntity cs = ModEntities.CARD_SOLDIER.get().create(level);
            if (cs != null) {
                cs.setSuit(s % 4);
                cs.moveTo(wp.getX() + 0.5, wp.getY(), wp.getZ() + 0.5, 0.0F, 0.0F);
                cs.setPersistenceRequired();
                com.sakurarina.sakuramemorial.entity.ai.WonderlandHomeHelper.bindHome(cs, wp, 14);
                level.addFreshEntity(cs);
            }
        }

        // Spawn Queen of Hearts at full 2,500 HP on the Throne Dais
        BlockPos qPos = castle.localToWorld(new BlockPos(68, 8, 134));
        QueenOfHeartsEntity queen = ModEntities.QUEEN_OF_HEARTS.get().create(level);
        if (queen != null) {
            queen.bindToCastle(castle.castleId);
            queen.moveTo(qPos.getX() + 0.5, qPos.getY(), qPos.getZ() + 0.5, 180.0F, 0.0F);
            queen.setPersistenceRequired();
            level.addFreshEntity(queen);
            castle.activeQueenId = queen.getUUID();
        }
        sd.setDirty();

        level.playSound(null, qPos,
                com.sakurarina.sakuramemorial.sound.ModSounds.QUEEN_SUMMON.get(), SoundSource.HOSTILE, 1.05F, 1.0F);
        level.sendParticles(ParticleTypes.CHERRY_LEAVES,
                qPos.getX() + 0.5, qPos.getY() + 1.5, qPos.getZ() + 0.5, 48, 2.0, 2.0, 2.0, 0.08);
        player.sendSystemMessage(
                Component.translatable("message.sakuramemorial.wonderland.queen_summoned")
                        .withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
    }

    /**
     * Re-places the original Castle template blocks to repair damage/player modifications.
     * Already-looted chests stay empty so players cannot farm chest loot via re-summoning.
     */
    private static void repairCastleStructure(ServerLevel level, CastleRecord castle) {
        StructureTemplate template = level.getStructureManager()
                .getOrCreate(ModWorldgen.id("queen_croquet_palace"));
        BlockPos[] chestLocals = {
                new BlockPos(44, 5, 138),
                new BlockPos(92, 5, 138),
                new BlockPos(22, 5, 136),
                new BlockPos(114, 5, 136)
        };
        Set<BlockPos> chestWorlds = new HashSet<>();
        for (BlockPos lc : chestLocals) {
            chestWorlds.add(castle.localToWorld(lc));
        }

        // Preserve any unlooted Queen victory chest contents before castle repair wipes blocks
        BlockPos rewardChestPos = castle.localToWorld(new BlockPos(68, 6, 120));
        if (level.getBlockEntity(rewardChestPos) instanceof net.minecraft.world.Container rewardCont) {
            net.minecraft.world.Containers.dropContents(level, rewardChestPos, rewardCont);
            rewardCont.clearContent();
        }

        // Diff-only castle repair:
        // - Keep blocks whose current BlockState already matches the template (no redundant re-placement)
        // - Only clear non-air/fluid blocks in positions expected to be air
        // - Only place missing or altered blocks from the template
        // Use UPDATE_CLIENTS | UPDATE_KNOWN_SHAPE (18) so carpets/torches don't pop off as drops!
        int silentFlags = net.minecraft.world.level.block.Block.UPDATE_CLIENTS
                | net.minecraft.world.level.block.Block.UPDATE_KNOWN_SHAPE;

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(castle.rotation)
                .setMirror(Mirror.NONE)
                .setIgnoreEntities(true)
                .addProcessor(new com.sakurarina.sakuramemorial.worldgen.processor.AliceWonderlandStructureProcessor(
                        com.sakurarina.sakuramemorial.worldgen.ModLootTables.QUEEN_CROQUET_PALACE_CHEST));
        settings.addProcessor(new net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor() {
            @Override
            protected net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType<?> getType() {
                return net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType.NOP;
            }

            @Override
            public List<StructureTemplate.StructureBlockInfo> finalizeProcessing(
                    net.minecraft.world.level.ServerLevelAccessor serverLevel,
                    BlockPos offset,
                    BlockPos pos,
                    List<StructureTemplate.StructureBlockInfo> originalBlockInfos,
                    List<StructureTemplate.StructureBlockInfo> processedBlockInfos,
                    StructurePlaceSettings placeSettings
            ) {
                Set<BlockPos> expectedNonAir = new HashSet<>(processedBlockInfos.size());
                List<StructureTemplate.StructureBlockInfo> toPlace = new ArrayList<>();

                for (StructureTemplate.StructureBlockInfo info : processedBlockInfos) {
                    if (info.state().isAir()) {
                        continue;
                    }
                    BlockPos worldPos = info.pos().immutable();
                    expectedNonAir.add(worldPos);
                    if (!level.getBlockState(worldPos).equals(info.state())) {
                        if (castle.chestsLootedOnce && info.state().is(Blocks.CHEST) && info.nbt() != null) {
                            toPlace.add(new StructureTemplate.StructureBlockInfo(info.pos(), info.state(), null));
                        } else {
                            toPlace.add(info);
                        }
                    }
                }

                // Clear any player-placed blocks/fluids in positions that should be air
                for (BlockPos p : BlockPos.betweenClosed(
                        castle.castleBox.minX(), castle.castleBox.minY() + 3, castle.castleBox.minZ(),
                        castle.castleBox.maxX(), castle.castleBox.maxY(), castle.castleBox.maxZ())) {
                    if (!expectedNonAir.contains(p)) {
                        if (!level.getBlockState(p).isAir() || !level.getFluidState(p).isEmpty()) {
                            level.setBlock(p, Blocks.AIR.defaultBlockState(), silentFlags);
                        }
                    }
                }

                return toPlace;
            }
        });
        template.placeInWorld(level, castle.templateOrigin, castle.templateOrigin, settings, level.random, silentFlags);

        if (castle.chestsLootedOnce) {
            for (BlockPos cw : chestWorlds) {
                BlockEntity be = level.getBlockEntity(cw);
                if (be instanceof ChestBlockEntity chest) {
                    chest.setLootTable(null, 0L);
                    chest.clearContent();
                }
            }
        }
    }
}
