package com.sakurarina.sakuramemorial.multiblock;

import com.sakurarina.sakuramemorial.block.AstralSpireEnergyCellBlock;
import com.sakurarina.sakuramemorial.block.AstralSpireUnitBlock;
import com.sakurarina.sakuramemorial.block.MnemosyneAthenaeumUnitBlock;
import com.sakurarina.sakuramemorial.block.PermafrostPantheonUnitBlock;
import com.sakurarina.sakuramemorial.block.SakuraWonderlandUnitBlock;
import com.sakurarina.sakuramemorial.block.SomniumPlanisphereUnitBlock;
import com.sakurarina.sakuramemorial.item.DreamwandBlueprint;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Shared client/server helper for classifying multiblock unit items, identifying functional vs.
 * placeholder blocks, and locating matching replaceable unit slots in nearby multiblocks.
 */
public final class MultiblockUnitSlotHelper {

    public static final int CHUNK_SCAN_RADIUS = 5;
    public static final double MAX_CONTROLLER_DIST_SQ = 96.0 * 96.0;

    public record HeldUnitInfo(DreamwandBlueprint blueprint, Block block, boolean isBlank) {
    }

    public record MatchedSlot(
            BlockPos controllerPos,
            BlockEntity controllerEntity,
            MultiblockBlueprint.Entry entry
    ) {
    }

    private static final Map<DreamwandBlueprint, List<MultiblockBlueprint.Entry>> SLOT_ENTRIES_CACHE =
            new EnumMap<>(DreamwandBlueprint.class);

    private MultiblockUnitSlotHelper() {
    }

    @Nullable
    public static HeldUnitInfo classifyStack(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem)) {
            return null;
        }
        Block block = blockItem.getBlock();
        if (block instanceof AstralSpireEnergyCellBlock) {
            return new HeldUnitInfo(DreamwandBlueprint.ASTRAL_CONVERGENCE_SPIRE, block, false);
        }
        if (block instanceof AstralSpireUnitBlock unit) {
            return new HeldUnitInfo(
                    DreamwandBlueprint.ASTRAL_CONVERGENCE_SPIRE,
                    block,
                    unit.getUnitKind() == AstralSpireUnitKind.BLANK
            );
        }
        if (block instanceof PermafrostPantheonUnitBlock unit) {
            return new HeldUnitInfo(
                    DreamwandBlueprint.PERMAFROST_PANTHEON,
                    block,
                    unit.getUnitKind() == PermafrostPantheonUnitKind.BLANK
            );
        }
        if (block instanceof SomniumPlanisphereUnitBlock unit) {
            return new HeldUnitInfo(
                    DreamwandBlueprint.SOMNIUM_PLANISPHERE,
                    block,
                    unit.getUnitKind() == SomniumPlanisphereUnitKind.BLANK
            );
        }
        if (block instanceof SakuraWonderlandUnitBlock unit) {
            return new HeldUnitInfo(
                    DreamwandBlueprint.SAKURA_WONDERLAND,
                    block,
                    unit.getUnitKind() == SakuraWonderlandUnitKind.BLANK
            );
        }
        if (block instanceof MnemosyneAthenaeumUnitBlock unit) {
            return new HeldUnitInfo(
                    DreamwandBlueprint.MNEMOSYNE_ATHENAEUM,
                    block,
                    unit.getKind() == MnemosyneUnitKind.BLANK
            );
        }
        return null;
    }

    public static boolean isFunctionalUnitBlock(Block block) {
        if (block instanceof AstralSpireEnergyCellBlock) {
            return true;
        }
        if (block instanceof AstralSpireUnitBlock unit) {
            return unit.getUnitKind() != AstralSpireUnitKind.BLANK;
        }
        if (block instanceof PermafrostPantheonUnitBlock unit) {
            return unit.getUnitKind() != PermafrostPantheonUnitKind.BLANK;
        }
        if (block instanceof SomniumPlanisphereUnitBlock unit) {
            return unit.getUnitKind() != SomniumPlanisphereUnitKind.BLANK;
        }
        if (block instanceof SakuraWonderlandUnitBlock unit) {
            return unit.getUnitKind() != SakuraWonderlandUnitKind.BLANK;
        }
        if (block instanceof MnemosyneAthenaeumUnitBlock unit) {
            return unit.getKind() != MnemosyneUnitKind.BLANK;
        }
        return false;
    }

    public static boolean isUnitSlotRole(DreamwandBlueprint bpType, String role) {
        return !"structure".equals(role)
                && !bpType.isControllerRole(role)
                && !bpType.isRequiredAirRole(role)
                && !bpType.isFreeAccessRole(role);
    }

    public static List<MultiblockBlueprint.Entry> getUnitSlotEntries(DreamwandBlueprint bpType) {
        return SLOT_ENTRIES_CACHE.computeIfAbsent(bpType, type -> {
            MultiblockBlueprint bp = type.getBlueprint();
            if (bp == null) {
                return List.of();
            }
            List<MultiblockBlueprint.Entry> result = new ArrayList<>();
            for (MultiblockBlueprint.Entry entry : bp.getEntries()) {
                if (isUnitSlotRole(type, entry.role())) {
                    result.add(entry);
                }
            }
            return List.copyOf(result);
        });
    }

    public static boolean isReplaceableForHighlight(
            BlockState actual,
            MultiblockBlueprint.Entry entry,
            HeldUnitInfo held
    ) {
        if (held.isBlank()) {
            return actual.isAir();
        }
        if (isFunctionalUnitBlock(actual.getBlock())) {
            return false;
        }
        return actual.isAir() || entry.matcher().matches(actual);
    }

    /**
     * Inverse of {@link MultiblockBlueprint#setTransformed}: converts a world position back into
     * controller-relative local blueprint coordinates for O(1) entry lookup.
     */
    public static BlockPos worldToLocalOffset(BlockPos controllerPos, BlockPos worldPos, Direction facing) {
        int dx = worldPos.getX() - controllerPos.getX();
        int dy = worldPos.getY() - controllerPos.getY();
        int dz = worldPos.getZ() - controllerPos.getZ();
        return switch (facing) {
            case EAST -> new BlockPos(dz, dy, -dx);
            case SOUTH -> new BlockPos(-dx, dy, -dz);
            case WEST -> new BlockPos(-dz, dy, dx);
            default -> new BlockPos(dx, dy, dz);
        };
    }

    /**
     * Checks whether {@code targetPos} (currently holding a non-air, non-functional placeholder block)
     * is a legal replaceable unit slot for {@code held} in any nearby multiblock of the matching type.
     */
    @Nullable
    public static MatchedSlot findReplaceableSlot(
            Level level,
            BlockPos targetPos,
            BlockState currentState,
            HeldUnitInfo held
    ) {
        if (held.isBlank() || currentState.isAir() || isFunctionalUnitBlock(currentState.getBlock())) {
            return null;
        }
        Block controllerBlock = held.blueprint().getControllerBlock();
        MultiblockBlueprint bp = held.blueprint().getBlueprint();
        if (controllerBlock == null || bp == null) {
            return null;
        }

        BlockState heldDefault = held.block().defaultBlockState();
        ChunkPos centerChunk = new ChunkPos(targetPos);
        for (int cx = centerChunk.x - CHUNK_SCAN_RADIUS; cx <= centerChunk.x + CHUNK_SCAN_RADIUS; cx++) {
            for (int cz = centerChunk.z - CHUNK_SCAN_RADIUS; cz <= centerChunk.z + CHUNK_SCAN_RADIUS; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockState ctrlState = be.getBlockState();
                    if (!ctrlState.is(controllerBlock)) {
                        continue;
                    }
                    BlockPos ctrlPos = be.getBlockPos();
                    if (ctrlPos.distSqr(targetPos) > MAX_CONTROLLER_DIST_SQ) {
                        continue;
                    }
                    Direction facing = DreamwandBlueprint.getControllerFacing(ctrlState);
                    BlockPos local = worldToLocalOffset(ctrlPos, targetPos, facing);
                    MultiblockBlueprint.Entry entry = bp.getEntry(local);
                    if (entry == null || !isUnitSlotRole(held.blueprint(), entry.role())) {
                        continue;
                    }
                    if (entry.matcher().matches(heldDefault) && entry.matcher().matches(currentState)) {
                        return new MatchedSlot(ctrlPos, be, entry);
                    }
                }
            }
        }
        return null;
    }
}
