package com.sakurarina.sakuramemorial.multiblock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Reusable multiblock blueprint / pattern data structure supporting 4 horizontal rotations (N / S / E / W).
 * <p>
 * All local coordinates are defined relative to the controller at {@code (0, 0, 0)} in canonical orientation
 * ({@link Direction#NORTH}). Designed to be shared directly by:
 * <ul>
 *   <li>Runtime multiblock validation (with unloaded-chunk protection)</li>
 *   <li>Vanilla {@code .nbt} Structure Template datagen ({@code /place template ...})</li>
 *   <li>Future multiblock building wands (holographic preview &amp; automated placement)</li>
 * </ul>
 */
public final class MultiblockBlueprint {

    public interface BlockMatcher {
        boolean matches(BlockState state);

        /**
         * Canonical default BlockState used for holographic preview, auto-build wand, and NBT structure export.
         */
        BlockState canonicalState();

        /**
         * Human-readable description shown in Jade / GUI diagnostics when a position fails validation.
         */
        Component describeExpected();

        static BlockMatcher exact(Block block) {
            return exact(block.defaultBlockState());
        }

        static BlockMatcher exact(BlockState canonical) {
            Block target = canonical.getBlock();
            return new BlockMatcher() {
                @Override
                public boolean matches(BlockState state) {
                    return state.is(target);
                }

                @Override
                public BlockState canonicalState() {
                    return canonical;
                }

                @Override
                public Component describeExpected() {
                    return target.getName();
                }
            };
        }

        static BlockMatcher anyOf(Set<Block> allowed, Supplier<BlockState> canonical, Supplier<Component> description) {
            Set<Block> copy = Set.copyOf(allowed);
            return new BlockMatcher() {
                @Override
                public boolean matches(BlockState state) {
                    return copy.contains(state.getBlock());
                }

                @Override
                public BlockState canonicalState() {
                    return canonical.get();
                }

                @Override
                public Component describeExpected() {
                    return description.get();
                }
            };
        }

        static BlockMatcher predicate(Predicate<BlockState> check, Supplier<BlockState> canonical, Supplier<Component> description) {
            return new BlockMatcher() {
                @Override
                public boolean matches(BlockState state) {
                    return check.test(state);
                }

                @Override
                public BlockState canonicalState() {
                    return canonical.get();
                }

                @Override
                public Component describeExpected() {
                    return description.get();
                }
            };
        }
    }

    public record Entry(BlockPos localOffset, BlockMatcher matcher, String role) {
    }

    public enum Status {
        VALID,
        UNLOADED,
        INVALID
    }

    public record ScanResult(
            Status status,
            @Nullable BlockPos failedWorldPos,
            @Nullable Component expectedDescription
    ) {
        public static final ScanResult VALID_RESULT = new ScanResult(Status.VALID, null, null);
        public static final ScanResult UNLOADED_RESULT = new ScanResult(Status.UNLOADED, null, null);

        public static ScanResult invalid(BlockPos worldPos, Component expected) {
            return new ScanResult(Status.INVALID, worldPos, expected);
        }
    }

    private final String id;
    private final List<Entry> entries;
    private final Map<BlockPos, Entry> byOffset;
    private final BlockPos minLocal;
    private final BlockPos maxLocal;

    private MultiblockBlueprint(String id, List<Entry> entries) {
        this.id = id;
        this.entries = List.copyOf(entries);
        Map<BlockPos, Entry> map = new LinkedHashMap<>(entries.size());
        int minX = 0, minY = 0, minZ = 0;
        int maxX = 0, maxY = 0, maxZ = 0;
        for (Entry entry : entries) {
            BlockPos p = entry.localOffset();
            map.put(p, entry);
            if (p.getX() < minX) minX = p.getX();
            if (p.getY() < minY) minY = p.getY();
            if (p.getZ() < minZ) minZ = p.getZ();
            if (p.getX() > maxX) maxX = p.getX();
            if (p.getY() > maxY) maxY = p.getY();
            if (p.getZ() > maxZ) maxZ = p.getZ();
        }
        this.byOffset = Collections.unmodifiableMap(map);
        this.minLocal = new BlockPos(minX, minY, minZ);
        this.maxLocal = new BlockPos(maxX, maxY, maxZ);
    }

    public String getId() {
        return id;
    }

    public List<Entry> getEntries() {
        return entries;
    }

    @Nullable
    public Entry getEntry(BlockPos localOffset) {
        return byOffset.get(localOffset);
    }

    public BlockPos getMinLocal() {
        return minLocal;
    }

    public BlockPos getMaxLocal() {
        return maxLocal;
    }

    public Vec3i getTemplateSize() {
        return new Vec3i(
                maxLocal.getX() - minLocal.getX() + 1,
                maxLocal.getY() - minLocal.getY() + 1,
                maxLocal.getZ() - minLocal.getZ() + 1
        );
    }

    public BlockPos getControllerPosInTemplate() {
        return new BlockPos(-minLocal.getX(), -minLocal.getY(), -minLocal.getZ());
    }

    public static Rotation rotationForFacing(Direction facing) {
        return switch (facing) {
            case EAST -> Rotation.CLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.COUNTERCLOCKWISE_90;
            default -> Rotation.NONE;
        };
    }

    public static BlockPos transformOffset(BlockPos local, Direction facing) {
        int x = local.getX();
        int y = local.getY();
        int z = local.getZ();
        return switch (facing) {
            case EAST -> new BlockPos(-z, y, x);
            case SOUTH -> new BlockPos(-x, y, -z);
            case WEST -> new BlockPos(z, y, -x);
            default -> local;
        };
    }

    public static BlockPos toWorldPos(BlockPos controllerPos, BlockPos localOffset, Direction facing) {
        BlockPos rotated = transformOffset(localOffset, facing);
        return controllerPos.offset(rotated.getX(), rotated.getY(), rotated.getZ());
    }

    @SuppressWarnings("deprecation")
    public static BlockState transformState(BlockState canonical, Direction facing) {
        Rotation rot = rotationForFacing(facing);
        return rot == Rotation.NONE ? canonical : canonical.rotate(rot);
    }

    /**
     * Validates every position in this blueprint around {@code controllerPos} oriented toward {@code facing}.
     * <p>
     * Chunk-safe: if ANY required block position resides in an unloaded chunk ({@code !level.isLoaded(pos)}),
     * immediately returns {@link ScanResult#UNLOADED_RESULT} so callers defer re-validation instead of
     * prematurely dismantling a cross-chunk multiblock.
     */
    public ScanResult scanBlocks(Level level, BlockPos controllerPos, Direction facing) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        int cx = controllerPos.getX();
        int cy = controllerPos.getY();
        int cz = controllerPos.getZ();

        // Pass 1: Verify all spanned chunks are loaded before making any validity decision
        for (Entry entry : entries) {
            setTransformed(cursor, cx, cy, cz, entry.localOffset(), facing);
            if (!level.isLoaded(cursor)) {
                return ScanResult.UNLOADED_RESULT;
            }
        }

        // Pass 2: Validate every block against its matcher
        for (Entry entry : entries) {
            setTransformed(cursor, cx, cy, cz, entry.localOffset(), facing);
            BlockState actual = level.getBlockState(cursor);
            if (!entry.matcher().matches(actual)) {
                return ScanResult.invalid(cursor.immutable(), entry.matcher().describeExpected());
            }
        }
        return ScanResult.VALID_RESULT;
    }

    public static void setTransformed(
            BlockPos.MutableBlockPos out,
            int originX, int originY, int originZ,
            BlockPos local,
            Direction facing
    ) {
        int lx = local.getX();
        int ly = local.getY();
        int lz = local.getZ();
        switch (facing) {
            case EAST -> out.set(originX - lz, originY + ly, originZ + lx);
            case SOUTH -> out.set(originX - lx, originY + ly, originZ - lz);
            case WEST -> out.set(originX + lz, originY + ly, originZ - lx);
            default -> out.set(originX + lx, originY + ly, originZ + lz);
        }
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    public static final class Builder {
        private final String id;
        private final Map<BlockPos, Entry> entries = new LinkedHashMap<>();

        private Builder(String id) {
            this.id = id;
        }

        public Builder set(int dx, int dy, int dz, BlockMatcher matcher, String role) {
            BlockPos pos = new BlockPos(dx, dy, dz);
            entries.put(pos, new Entry(pos, matcher, role));
            return this;
        }

        public Builder setBlock(int dx, int dy, int dz, Block block, String role) {
            return set(dx, dy, dz, BlockMatcher.exact(block), role);
        }

        public Builder setState(int dx, int dy, int dz, BlockState state, String role) {
            return set(dx, dy, dz, BlockMatcher.exact(state), role);
        }

        public Builder clear(int dx, int dy, int dz) {
            entries.remove(new BlockPos(dx, dy, dz));
            return this;
        }

        public boolean has(int dx, int dy, int dz) {
            return entries.containsKey(new BlockPos(dx, dy, dz));
        }

        public MultiblockBlueprint build() {
            return new MultiblockBlueprint(id, new ArrayList<>(entries.values()));
        }
    }
}
