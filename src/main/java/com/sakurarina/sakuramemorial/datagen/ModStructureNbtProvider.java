package com.sakurarina.sakuramemorial.datagen;

import appeng.api.orientation.IOrientationStrategy;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.SakuraMachineBlock;
import com.sakurarina.sakuramemorial.block.SakuraMonolithBlock;
import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Programmatically generates all 13 refined {@code .nbt} structure templates
 * into
 * {@code data/sakuramemorial/structure/<id>.nbt} during {@code runData}:
 * <ol>
 * <li>{@code sakura_memorial_hall.nbt} (43 x 31 x 43) — Grand double-eave
 * Sakura Palace</li>
 * <li>{@code polar_observatory.nbt} (37 x 28 x 37) — Giant sci-fi geodesic
 * igloo dome base</li>
 * <li>{@code lost_astral_ship.nbt} (41 x 17 x 19) — Sleek battle-damaged
 * star-cruiser wreck</li>
 * <li>{@code tree_of_miracles_lower.nbt} (45 x 38 x 45) +
 * {@code tree_of_miracles_upper.nbt} (45 x 37 x 45)
 * + 8 modular canopy extension wings ({@code canopy_{n,s,e,w,ne,nw,se,sw}}) =
 * ~85 x 75 x 85 Umbrella World Tree</li>
 * </ol>
 */
@SuppressWarnings("deprecation")
public final class ModStructureNbtProvider implements DataProvider {

    private final PackOutput output;

    public ModStructureNbtProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        try {
            Class.forName("appeng.me.service.PathingService");
            Class.forName("appeng.me.pathfinding.PathingCalculation");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Failed to verify AE2 pathing mixins during datagen", e);
        }

        Path structureRoot = output.getOutputFolder(PackOutput.Target.DATA_PACK)
                .resolve(SakuraMemorial.MOD_ID)
                .resolve("structure");

        List<CompletableFuture<?>> tasks = List.of(
                saveTemplate(cache, structureRoot.resolve("sakura_memorial_hall.nbt"), buildSakuraMemorialHall()),
                saveTemplate(cache, structureRoot.resolve("polar_observatory.nbt"), buildPolarObservatory()),
                saveTemplate(cache, structureRoot.resolve("lost_astral_ship.nbt"), buildLostAstralShip()),
                saveTemplate(cache, structureRoot.resolve("tree_of_miracles_lower.nbt"), buildTreeOfMiraclesLower()),
                saveTemplate(cache, structureRoot.resolve("tree_of_miracles_upper.nbt"), buildTreeOfMiraclesUpper()),
                saveTemplate(cache, structureRoot.resolve("tree_of_miracles_canopy_n.nbt"), buildTreeCanopyWing("n")),
                saveTemplate(cache, structureRoot.resolve("tree_of_miracles_canopy_s.nbt"), buildTreeCanopyWing("s")),
                saveTemplate(cache, structureRoot.resolve("tree_of_miracles_canopy_w.nbt"), buildTreeCanopyWing("w")),
                saveTemplate(cache, structureRoot.resolve("tree_of_miracles_canopy_e.nbt"), buildTreeCanopyWing("e")),
                saveTemplate(cache, structureRoot.resolve("tree_of_miracles_canopy_nw.nbt"), buildTreeCanopyWing("nw")),
                saveTemplate(cache, structureRoot.resolve("tree_of_miracles_canopy_ne.nbt"), buildTreeCanopyWing("ne")),
                saveTemplate(cache, structureRoot.resolve("tree_of_miracles_canopy_sw.nbt"), buildTreeCanopyWing("sw")),
                saveTemplate(cache, structureRoot.resolve("tree_of_miracles_canopy_se.nbt"), buildTreeCanopyWing("se")),
                saveTemplate(cache, structureRoot.resolve("astral_convergence_spire_lower.nbt"),
                        buildAstralConvergenceSpireSlice(0,
                                com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.LOWER_NBT_HEIGHT)),
                saveTemplate(cache, structureRoot.resolve("astral_convergence_spire_upper.nbt"),
                        buildAstralConvergenceSpireSlice(
                                com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.LOWER_NBT_HEIGHT,
                                com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.HEIGHT)),
                saveAstralLayoutJson(cache, structureRoot.resolve("astral_convergence_spire_layout.json")),
                saveTemplate(cache, structureRoot.resolve("permafrost_pantheon.nbt"), buildPermafrostPantheon()),
                savePermafrostLayoutJson(cache, structureRoot.resolve("permafrost_pantheon_layout.json")),
                saveTemplate(cache, structureRoot.resolve("somnium_planisphere.nbt"), buildSomniumPlanisphere()),
                saveSomniumLayoutJson(cache, structureRoot.resolve("somnium_planisphere_layout.json")),
                saveTemplate(cache, structureRoot.resolve("sakura_wonderland.nbt"), buildSakuraWonderland()),
                saveWonderlandLayoutJson(cache, structureRoot.resolve("sakura_wonderland_layout.json")),
                saveTemplate(cache, structureRoot.resolve("mnemosyne_athenaeum_lower.nbt"),
                        buildMnemosyneAthenaeumSlice(0,
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.LOWER_NBT_HEIGHT)),
                saveTemplate(cache, structureRoot.resolve("mnemosyne_athenaeum_upper.nbt"),
                        buildMnemosyneAthenaeumSlice(
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.LOWER_NBT_HEIGHT,
                                com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.HEIGHT)),
                saveMnemosyneLayoutJson(cache, structureRoot.resolve("mnemosyne_athenaeum_layout.json")),
                saveTemplate(cache, structureRoot.resolve("white_rabbit_house.nbt"), buildWhiteRabbitHouse()),
                saveTemplate(cache, structureRoot.resolve("mad_tea_party_pavilion.nbt"), buildMadTeaPartyPavilion()),
                saveTemplate(cache, structureRoot.resolve("caterpillar_mushroom_sanctuary.nbt"),
                        buildCaterpillarMushroomSanctuary()),
                saveTemplate(cache, structureRoot.resolve("queen_croquet_palace.nbt"), buildQueenCroquetPalace()),
                saveTemplate(cache, structureRoot.resolve("jabberwock_tumtum_lair.nbt"), buildJabberwockTumtumLair()),
                saveTemplate(cache, structureRoot.resolve("looking_glass_chess_board.nbt"),
                        buildLookingGlassChessBoard()),
                saveTemplate(cache, structureRoot.resolve("humpty_high_wall.nbt"), buildHumptyHighWall()),
                saveTemplate(cache, structureRoot.resolve("pool_of_tears.nbt"), buildPoolOfTears()),
                saveTemplate(cache, structureRoot.resolve("lobster_quadrille_cove.nbt"), buildLobsterQuadrilleCove()));
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Sakura Memorial Structure NBT Templates";
    }

    private static CompletableFuture<?> saveTemplate(CachedOutput cache, Path path, NbtBuilder builder) {
        return CompletableFuture.runAsync(() -> {
            try {
                builder.refreshConnections();
                builder.refreshStairShapes();
                CompoundTag root = builder.build();
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                NbtIo.writeCompressed(root, baos);
                byte[] bytes = baos.toByteArray();
                HashCode hash = Hashing.sha1().hashBytes(bytes);
                cache.writeIfNeeded(path, bytes, hash);
            } catch (IOException e) {
                throw new RuntimeException("Failed to write structure template " + path, e);
            }
        });
    }

    private static BlockState protectedState(Block block) {
        return StructureProtectedBlock.markFromStructure(block.defaultBlockState());
    }

    // ==================== 5. Astral Convergence Spire (47 x 80 x 47, stacked lower
    // 48 + upper 32) ====================

    private static NbtBuilder buildAstralConvergenceSpireSlice(int yStart, int yEndExclusive) {
        int s = com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.SIZE;
        int h = yEndExclusive - yStart;
        NbtBuilder b = new NbtBuilder(s, h, s);
        for (Map.Entry<BlockPos, BlockState> entry : com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint
                .buildDefaultTemplateBlocks().entrySet()) {
            BlockPos p = entry.getKey();
            if (p.getY() >= yStart && p.getY() < yEndExclusive) {
                b.set(p.getX(), p.getY() - yStart, p.getZ(), entry.getValue());
            }
        }
        return b;
    }

    private static CompletableFuture<?> saveAstralLayoutJson(CachedOutput cache, Path path) {
        return CompletableFuture.runAsync(() -> {
            var bp = com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.get();
            int ctrlTy = com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.CONTROLLER_TY;
            int ctrlCz = com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.CONTROLLER_CZ;
            int size = com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.SIZE;
            int height = com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.HEIGHT;
            StringBuilder sb = new StringBuilder(1 << 19);
            sb.append("{\n");
            sb.append("  \"size\": [").append(size).append(", ").append(height).append(", ").append(size)
                    .append("],\n");
            sb.append("  \"controller_ty\": ").append(ctrlTy).append(",\n");
            sb.append("  \"controller_cz\": ").append(ctrlCz).append(",\n");
            sb.append("  \"blocks\": [\n");
            boolean first = true;
            for (var entry : bp.getEntries()) {
                BlockState st = entry.matcher().canonicalState();
                String role = entry.role();
                if (st.isAir()
                        || com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint.ROLE_CORE_AIR.equals(role)) {
                    continue;
                }
                BlockPos off = entry.localOffset();
                int cx = off.getX();
                int ty = off.getY() + ctrlTy;
                int cz = off.getZ() + ctrlCz;
                ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(st.getBlock());
                if (!first) {
                    sb.append(",\n");
                }
                first = false;
                sb.append("    {\"cx\": ").append(cx)
                        .append(", \"ty\": ").append(ty)
                        .append(", \"cz\": ").append(cz)
                        .append(", \"block\": \"").append(blockId).append("\"")
                        .append(", \"role\": \"").append(role).append("\"")
                        .append(", \"zone\": \"").append(role).append("\"}");
            }
            sb.append("\n  ]\n}\n");
            byte[] bytes = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            HashCode hash = Hashing.sha1().hashBytes(bytes);
            try {
                cache.writeIfNeeded(path, bytes, hash);
            } catch (IOException e) {
                throw new RuntimeException("Failed to write Astral Spire layout JSON " + path, e);
            }
        });
    }

    // ==================== 6. Permafrost Pantheon (47 x 46 x 47)
    // ====================

    private static NbtBuilder buildPermafrostPantheon() {
        var size = com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint.get().getTemplateSize();
        NbtBuilder b = new NbtBuilder(size.getX(), size.getY(), size.getZ());
        for (Map.Entry<BlockPos, BlockState> entry : com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint
                .buildDefaultTemplateBlocks().entrySet()) {
            BlockPos p = entry.getKey();
            b.set(p.getX(), p.getY(), p.getZ(), entry.getValue());
        }
        return b;
    }

    private static CompletableFuture<?> savePermafrostLayoutJson(CachedOutput cache, Path path) {
        return CompletableFuture.runAsync(() -> {
            var bp = com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint.get();
            int ctrlTy = com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint.CONTROLLER_TY;
            int ctrlCz = com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint.CONTROLLER_CZ;
            int size = com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint.SIZE;
            int height = com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint.HEIGHT;
            StringBuilder sb = new StringBuilder(1 << 19);
            sb.append("{\n");
            sb.append("  \"size\": [").append(size).append(", ").append(height).append(", ").append(size)
                    .append("],\n");
            sb.append("  \"controller_ty\": ").append(ctrlTy).append(",\n");
            sb.append("  \"controller_cz\": ").append(ctrlCz).append(",\n");
            sb.append("  \"blocks\": [\n");
            boolean first = true;
            for (var entry : bp.getEntries()) {
                BlockState st = entry.matcher().canonicalState();
                String role = entry.role();
                if (st.isAir() || com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint.ROLE_VFX_AIR
                        .equals(role)) {
                    continue;
                }
                BlockPos off = entry.localOffset();
                int cx = off.getX();
                int ty = off.getY() + ctrlTy;
                int cz = off.getZ() + ctrlCz;
                ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(st.getBlock());
                if (!first) {
                    sb.append(",\n");
                }
                first = false;
                sb.append("    {\"cx\": ").append(cx)
                        .append(", \"ty\": ").append(ty)
                        .append(", \"cz\": ").append(cz)
                        .append(", \"block\": \"").append(blockId).append("\"")
                        .append(", \"role\": \"").append(role).append("\"")
                        .append(", \"zone\": \"").append(role).append("\"}");
            }
            sb.append("\n  ]\n}\n");
            byte[] bytes = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            HashCode hash = Hashing.sha1().hashBytes(bytes);
            try {
                cache.writeIfNeeded(path, bytes, hash);
            } catch (IOException e) {
                throw new RuntimeException("Failed to write Permafrost Pantheon layout JSON " + path, e);
            }
        });
    }

    // ==================== 7. Somnium Planisphere (47 x 44 x 47)
    // ====================

    private static NbtBuilder buildSomniumPlanisphere() {
        var size = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.get().getTemplateSize();
        NbtBuilder b = new NbtBuilder(size.getX(), size.getY(), size.getZ());
        for (Map.Entry<BlockPos, BlockState> entry : com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint
                .buildDefaultTemplateBlocks().entrySet()) {
            BlockPos p = entry.getKey();
            b.set(p.getX(), p.getY(), p.getZ(), entry.getValue());
        }
        return b;
    }

    private static CompletableFuture<?> saveSomniumLayoutJson(CachedOutput cache, Path path) {
        return CompletableFuture.runAsync(() -> {
            var bp = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.get();
            int ctrlTy = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.CONTROLLER_TY;
            int ctrlCz = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.CONTROLLER_CZ;
            int size = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.SIZE;
            int height = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.HEIGHT;
            StringBuilder sb = new StringBuilder(1 << 19);
            sb.append("{\n");
            sb.append("  \"size\": [").append(size).append(", ").append(height).append(", ").append(size)
                    .append("],\n");
            sb.append("  \"controller_ty\": ").append(ctrlTy).append(",\n");
            sb.append("  \"controller_cz\": ").append(ctrlCz).append(",\n");
            sb.append("  \"blocks\": [\n");
            boolean first = true;
            for (var entry : bp.getEntries()) {
                BlockState st = entry.matcher().canonicalState();
                String role = entry.role();
                if (st.isAir() || com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.ROLE_VFX_AIR
                        .equals(role)) {
                    continue;
                }
                BlockPos off = entry.localOffset();
                int cx = off.getX();
                int ty = off.getY() + ctrlTy;
                int cz = off.getZ() + ctrlCz;
                String zone = com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint.ROLE_STORAGE_SLOT
                        .equals(role)
                                ? (com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint
                                        .isInnerPedestalSlot(cx, ty, cz)
                                                ? "inner_pedestal"
                                                : "outer_niche")
                                : role;
                ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(st.getBlock());
                if (!first) {
                    sb.append(",\n");
                }
                first = false;
                sb.append("    {\"cx\": ").append(cx)
                        .append(", \"ty\": ").append(ty)
                        .append(", \"cz\": ").append(cz)
                        .append(", \"block\": \"").append(blockId).append("\"")
                        .append(", \"role\": \"").append(role).append("\"")
                        .append(", \"zone\": \"").append(zone).append("\"}");
            }
            sb.append("\n  ]\n}\n");
            byte[] bytes = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            HashCode hash = Hashing.sha1().hashBytes(bytes);
            try {
                cache.writeIfNeeded(path, bytes, hash);
            } catch (IOException e) {
                throw new RuntimeException("Failed to write Somnium Planisphere layout JSON " + path, e);
            }
        });
    }

    // ==================== 8. Sakura Wonderland (47 x 48 x 47) ====================

    private static NbtBuilder buildSakuraWonderland() {
        int s = com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint.SIZE;
        int h = com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint.HEIGHT;
        NbtBuilder b = new NbtBuilder(s, h, s);
        for (Map.Entry<BlockPos, BlockState> entry : com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint
                .buildDefaultTemplateBlocks().entrySet()) {
            BlockPos p = entry.getKey();
            b.set(p.getX(), p.getY(), p.getZ(), entry.getValue());
        }
        return b;
    }

    private static CompletableFuture<?> saveWonderlandLayoutJson(CachedOutput cache, Path path) {
        return CompletableFuture.runAsync(() -> {
            var bp = com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint.get();
            int coreTy = com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint.CORE_TY;
            int size = com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint.SIZE;
            int height = com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint.HEIGHT;
            StringBuilder sb = new StringBuilder(1 << 19);
            sb.append("{\n");
            sb.append("  \"size\": [").append(size).append(", ").append(height).append(", ").append(size)
                    .append("],\n");
            sb.append("  \"core_ty\": ").append(coreTy).append(",\n");
            sb.append("  \"blocks\": [\n");
            boolean first = true;
            for (var entry : bp.getEntries()) {
                BlockState st = entry.matcher().canonicalState();
                if (st.isAir() || com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint.ROLE_VFX_AIR
                        .equals(entry.role())) {
                    continue;
                }
                BlockPos off = entry.localOffset();
                int cx = off.getX();
                int ty = off.getY() + coreTy;
                int cz = off.getZ();
                ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(st.getBlock());
                if (!first) {
                    sb.append(",\n");
                }
                first = false;
                sb.append("    {\"cx\": ").append(cx)
                        .append(", \"ty\": ").append(ty)
                        .append(", \"cz\": ").append(cz)
                        .append(", \"block\": \"").append(blockId).append("\"")
                        .append(", \"role\": \"").append(entry.role()).append("\"}");
            }
            sb.append("\n  ]\n}\n");
            byte[] bytes = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            HashCode hash = Hashing.sha1().hashBytes(bytes);
            try {
                cache.writeIfNeeded(path, bytes, hash);
            } catch (IOException e) {
                throw new RuntimeException("Failed to write Wonderland layout JSON " + path, e);
            }
        });
    }

    // ==================== 9. Mnemosyne Athenaeum (47 x 64 x 47, stacked lower 48 +
    // upper 16) ====================

    private static NbtBuilder buildMnemosyneAthenaeumSlice(int yStart, int yEndExclusive) {
        int s = com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.SIZE;
        int h = yEndExclusive - yStart;
        NbtBuilder b = new NbtBuilder(s, h, s);
        for (Map.Entry<BlockPos, BlockState> entry : com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint
                .buildDefaultTemplateBlocks().entrySet()) {
            BlockPos p = entry.getKey();
            if (p.getY() >= yStart && p.getY() < yEndExclusive) {
                b.set(p.getX(), p.getY() - yStart, p.getZ(), entry.getValue());
            }
        }
        return b;
    }

    private static CompletableFuture<?> saveMnemosyneLayoutJson(CachedOutput cache, Path path) {
        return CompletableFuture.runAsync(() -> {
            var bp = com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.get();
            int coreTy = com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.CORE_TY;
            int size = com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.SIZE;
            int height = com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.HEIGHT;
            StringBuilder sb = new StringBuilder(1 << 19);
            sb.append("{\n");
            sb.append("  \"size\": [").append(size).append(", ").append(height).append(", ").append(size)
                    .append("],\n");
            sb.append("  \"core_ty\": ").append(coreTy).append(",\n");
            sb.append("  \"blocks\": [\n");
            boolean first = true;
            for (var entry : bp.getEntries()) {
                BlockState st = entry.matcher().canonicalState();
                if (st.isAir() || com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.ROLE_VFX_AIR
                        .equals(entry.role())) {
                    continue;
                }
                BlockPos off = entry.localOffset();
                int cx = off.getX();
                int ty = off.getY() + coreTy;
                int cz = off.getZ();
                ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(st.getBlock());
                if (!first) {
                    sb.append(",\n");
                }
                first = false;
                sb.append("    {\"cx\": ").append(cx)
                        .append(", \"ty\": ").append(ty)
                        .append(", \"cz\": ").append(cz)
                        .append(", \"block\": \"").append(blockId).append("\"")
                        .append(", \"role\": \"").append(entry.role()).append("\"}");
            }
            sb.append("\n  ]\n}\n");
            byte[] bytes = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
            HashCode hash = Hashing.sha1().hashBytes(bytes);
            try {
                cache.writeIfNeeded(path, bytes, hash);
            } catch (IOException e) {
                throw new RuntimeException("Failed to write Mnemosyne layout JSON " + path, e);
            }
        });
    }

    // ==================== 1. Sakura Memorial Hall (43 x 31 x 43)
    // ====================

    private static NbtBuilder buildSakuraMemorialHall() {
        NbtBuilder b = new NbtBuilder(43, 31, 43);
        final int cx = 21;
        final int cz = 21;

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState sakuraBlock = protectedState(ModBlocks.SAKURA_BLOCK.get());
        BlockState galvanizedSakura = protectedState(ModBlocks.GALVANIZED_SAKURA_BLOCK.get());
        BlockState memorialBlock = protectedState(ModBlocks.SAKURA_MEMORIAL_BLOCK.get());
        BlockState sakuraTiles = ModBlocks.SAKURA_TILES.get().defaultBlockState();
        BlockState pearlBlock = ModBlocks.SAKURA_PEARL_BLOCK.get().defaultBlockState();
        BlockState chiseledPearl = ModBlocks.CHISELED_SAKURA_PEARL_BLOCK.get().defaultBlockState();
        BlockState pearlPillar = ModBlocks.SAKURA_PEARL_PILLAR.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState crystalBlock = ModBlocks.SAKURA_CRYSTAL_BLOCK.get().defaultBlockState();
        BlockState crystalFence = ModBlocks.SAKURA_CRYSTAL_FENCE.get().defaultBlockState();
        BlockState crystalSlabBot = ModBlocks.SAKURA_CRYSTAL_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE,
                SlabType.BOTTOM);
        BlockState crystalSlabTop = ModBlocks.SAKURA_CRYSTAL_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE,
                SlabType.TOP);
        BlockState crystalClusterUp = ModBlocks.SAKURA_CRYSTAL_CLUSTER.get().defaultBlockState()
                .setValue(AmethystClusterBlock.FACING, Direction.UP);
        BlockState sakuraSlabBot = ModBlocks.SAKURA_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE,
                SlabType.BOTTOM);
        BlockState chiseledGlacial = ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK.get().defaultBlockState();
        BlockState riuri = ModBlocks.SAKURA_RIURI.get().defaultBlockState();
        BlockState riuriPaneEW = ModBlocks.SAKURA_RIURI_PANE.get().defaultBlockState()
                .setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true);
        BlockState riuriPaneNS = ModBlocks.SAKURA_RIURI_PANE.get().defaultBlockState()
                .setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState petals = Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, 3);
        BlockState cherryWood = Blocks.CHERRY_WOOD.defaultBlockState();
        BlockState cherryLeaves = Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockState lanternStand = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
        BlockState lanternHang = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);

        // 1. Subterranean foundation (Y=0..2)
        for (int y = 0; y <= 2; y++) {
            for (int x = 1; x <= 41; x++) {
                for (int z = 1; z <= 41; z++) {
                    boolean edge = (x == 1 || x == 41 || z == 1 || z == 41);
                    b.set(x, y, z, edge ? sakuraTiles : sakuraBlock);
                }
            }
            for (int x = 15; x <= 27; x++) {
                b.set(x, y, 42, sakuraTiles);
            }
        }

        b.fill(1, 3, 1, 41, 17, 41, air);
        b.fill(15, 3, 42, 27, 11, 42, air);

        // 2. Multi-tier Plinth: Courtyard Y=3, Step Y=4, Grand Veranda & Hall Floor Y=5
        for (int x = 1; x <= 41; x++) {
            for (int z = 1; z <= 41; z++) {
                int d = Math.max(Math.abs(x - cx), Math.abs(z - cz));
                if (d == 20) {
                    b.set(x, 3, z, sakuraTiles);
                } else if (d == 19) {
                    b.set(x, 3, z, pearlBlock);
                } else {
                    b.set(x, 3, z, ((x + z) % 2 == 0) ? sakuraTiles : sakuraBlock);
                }
            }
        }
        for (int x = 5; x <= 37; x++) {
            for (int z = 5; z <= 37; z++) {
                boolean rim = (x == 5 || x == 37 || z == 5 || z == 37);
                b.set(x, 4, z, rim ? sakuraTiles : sakuraBlock);
            }
        }
        for (int i = 10; i <= 32; i++) {
            b.set(i, 4, 4, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(4, 4, i, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(38, 4, i, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.WEST, Half.BOTTOM));
            if (i < 15 || i > 27) {
                b.set(i, 4, 38, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            }
        }

        for (int x = 6; x <= 36; x++) {
            for (int z = 6; z <= 36; z++) {
                int d = Math.max(Math.abs(x - cx), Math.abs(z - cz));
                BlockState tile;
                if (d == 15) {
                    tile = sakuraTiles;
                } else if (d >= 12) {
                    tile = ((x + z) % 2 == 0) ? pearlBlock : sakuraTiles;
                } else if (d == 11) {
                    tile = sakuraTiles;
                } else if (Math.abs(x - cx) <= 2 && z >= 14) {
                    tile = (Math.abs(x - cx) == 2) ? sakuraTiles : ((z % 2 == 0) ? chiseledPearl : pearlBlock);
                } else {
                    tile = (d % 2 == 0) ? sakuraBlock : pearlBlock;
                }
                b.set(x, 5, z, tile);
            }
        }
        // Bright recessed Chiseled Glacial floor light inlays throughout the interior &
        // veranda (Item V.3!)
        int[][] floorLights = {
                { 13, 15 }, { 13, 21 }, { 13, 27 },
                { 29, 15 }, { 29, 27 },
                { 18, 17 }, { 24, 17 }, { 18, 25 }, { 24, 25 },
                { 18, 30 }, { 24, 30 }, { 21, 29 },
                { 8, 14 }, { 8, 28 }, { 34, 14 }, { 34, 28 }, { 14, 8 }, { 28, 8 }
        };
        for (int[] fl : floorLights) {
            b.set(fl[0], 5, fl[1], chiseledGlacial);
        }

        // 3. Four Symmetric Corner Courtyard Gardens
        int[][] gardenCenters = { { 5, 5 }, { 37, 5 }, { 5, 37 }, { 37, 37 } };
        for (int[] gc : gardenCenters) {
            int gx = gc[0], gz = gc[1];
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int x = gx + dx, z = gz + dz;
                    boolean border = (Math.abs(dx) == 2 || Math.abs(dz) == 2);
                    b.set(x, 4, z, border ? sakuraTiles : moss);
                    if (!border && !(dx == 0 && dz == 0)) {
                        b.set(x, 5, z, petals);
                    }
                }
            }
            int outerX = (gx < cx) ? 2 : 40;
            int outerZ = (gz < cz) ? 2 : 40;
            b.set(outerX, 4, outerZ, pearlPillar);
            b.set(outerX, 5, outerZ, chiseledGlacial);
            b.set(outerX, 6, outerZ, crystalSlabBot);
            b.set(gx, 5, gz, cherryWood);
            b.set(gx, 6, gz, cherryWood);
            b.set(gx, 7, gz, cherryWood);
            for (int lx = -1; lx <= 1; lx++) {
                for (int lz = -1; lz <= 1; lz++) {
                    b.set(gx + lx, 7, gz + lz, cherryLeaves);
                    if (Math.abs(lx) + Math.abs(lz) <= 1) {
                        b.set(gx + lx, 8, gz + lz, cherryLeaves);
                    }
                }
            }
            b.set(gx, 9, gz, cherryLeaves);
        }

        // 4. Wide Ceremonial South Staircase + Balustrades + Chiseled Glacial Pillar
        // Lamps
        for (int x = 17; x <= 25; x++) {
            b.set(x, 3, 41, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            b.set(x, 3, 40, pearlBlock);
            b.set(x, 4, 39, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            b.set(x, 4, 38, pearlBlock);
            b.set(x, 5, 37, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
        }
        for (int bx : new int[] { 16, 26 }) {
            b.set(bx, 3, 41, sakuraTiles);
            b.set(bx, 4, 41, pearlPillar);
            b.set(bx, 5, 41, chiseledGlacial);
            b.set(bx, 6, 41, crystalSlabBot);

            b.set(bx, 4, 40, sakuraTiles);
            b.set(bx, 5, 40, crystalSlabBot);

            b.set(bx, 4, 39, sakuraTiles);
            b.set(bx, 5, 39, pearlPillar);
            b.set(bx, 6, 39, chiseledGlacial);
            b.set(bx, 7, 39, crystalSlabBot);

            b.set(bx, 5, 38, sakuraTiles);
            b.set(bx, 6, 38, crystalSlabBot);

            b.set(bx, 5, 37, sakuraTiles);
            b.set(bx, 6, 37, pearlPillar);
            b.set(bx, 7, 37, chiseledGlacial);
            b.set(bx, 8, 37, crystalSlabBot);
            b.set(bx, 9, 37, crystalClusterUp);
        }

        // 5. Spacious Perimeter Sakura Crystal Veranda (X/Z=6..36, Y=6..12)
        for (int i = 7; i <= 35; i++) {
            b.set(i, 6, 6, crystalFence);
            b.set(6, 6, i, crystalFence);
            b.set(36, 6, i, crystalFence);
            if (i < 17 || i > 25) {
                b.set(i, 6, 36, crystalFence);
            }
        }
        int[] verandaStops = { 6, 11, 16, 21, 26, 31, 36 };
        for (int pos : verandaStops) {
            for (int y = 6; y <= 12; y++) {
                b.set(pos, y, 6, (y == 6 || y == 12) ? chiseledPearl : pearlPillar);
                b.set(6, y, pos, (y == 6 || y == 12) ? chiseledPearl : pearlPillar);
                b.set(36, y, pos, (y == 6 || y == 12) ? chiseledPearl : pearlPillar);
                if (pos != 21) {
                    b.set(pos, y, 36, (y == 6 || y == 12) ? chiseledPearl : pearlPillar);
                }
            }
        }
        for (int i = 6; i <= 36; i++) {
            b.set(i, 12, 6, sakuraTiles);
            b.set(i, 12, 36, sakuraTiles);
            b.set(6, 12, i, sakuraTiles);
            b.set(36, 12, i, sakuraTiles);
        }
        for (int[] lamp : new int[][] { { 8, 8 }, { 34, 8 }, { 8, 34 }, { 34, 34 }, { 21, 8 }, { 8, 21 }, { 34, 21 },
                { 14, 34 }, { 28, 34 } }) {
            b.set(lamp[0], 12, lamp[1], chiseledGlacial);
            b.set(lamp[0], 11, lamp[1], lanternHang);
        }

        // 6. Grand Hall Main Walls (X=10..32, Z=10..32, Y=6..13)
        int[] wallPillars = { 10, 14, 18, 24, 28, 32 };
        for (int p : wallPillars) {
            for (int y = 6; y <= 13; y++) {
                b.set(p, y, 10, pearlPillar);
                b.set(p, y, 32, pearlPillar);
                b.set(10, y, p, pearlPillar);
                b.set(32, y, p, pearlPillar);
            }
        }
        for (int i = 11; i <= 31; i++) {
            boolean isPillar = (i == 14 || i == 18 || i == 24 || i == 28);
            if (!isPillar) {
                b.set(i, 6, 10, sakuraBlock);
                b.set(i, 7, 10, sakuraBlock);
                for (int y = 8; y <= 11; y++) {
                    b.set(i, y, 10, (i >= 19 && i <= 23) ? sakuraBlock : riuriPaneEW);
                }
                b.set(i, 12, 10, sakuraTiles);
                b.set(i, 13, 10, sakuraTiles);

                for (int wx : new int[] { 10, 32 }) {
                    b.set(wx, 6, i, sakuraBlock);
                    b.set(wx, 7, i, sakuraBlock);
                    for (int y = 8; y <= 11; y++) {
                        b.set(wx, y, i, riuriPaneNS);
                    }
                    b.set(wx, 12, i, sakuraTiles);
                    b.set(wx, 13, i, sakuraTiles);
                }

                if (i >= 19 && i <= 23) {
                    b.set(i, 12, 32, chiseledPearl);
                    b.set(i, 13, 32, sakuraTiles);
                } else {
                    b.set(i, 6, 32, sakuraBlock);
                    b.set(i, 7, 32, sakuraBlock);
                    for (int y = 8; y <= 11; y++) {
                        b.set(i, y, 32, riuriPaneEW);
                    }
                    b.set(i, 12, 32, sakuraTiles);
                    b.set(i, 13, 32, sakuraTiles);
                }
            }
        }
        b.set(19, 11, 32, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.WEST, Half.TOP));
        b.set(23, 11, 32, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.EAST, Half.TOP));
        b.set(21, 12, 32, chiseledGlacial);

        // 7. Lower Flying-Eave Roof (Y=12..14) — Item V.1: Lower outer tips 1 Y-level
        // (Y=12) + full Crystal Stairs hip corners (NO half-block dip!)
        b.set(4, 12, 4, crystalSlabTop);
        b.set(38, 12, 4, crystalSlabTop);
        b.set(4, 12, 38, crystalSlabTop);
        b.set(38, 12, 38, crystalSlabTop);

        for (int step = 0; step < 3; step++) {
            int y = 12 + step;
            int min = 5 + step * 2;
            int max = 37 - step * 2;
            for (int ring = 0; ring < 2; ring++) {
                int rMin = min + ring;
                int rMax = max - ring;
                for (int i = rMin + 1; i <= rMax - 1; i++) {
                    BlockState nSt = (ring == 0) ? stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.BOTTOM)
                            : sakuraTiles;
                    BlockState sSt = (ring == 0) ? stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.BOTTOM)
                            : sakuraTiles;
                    BlockState wSt = (ring == 0) ? stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.EAST, Half.BOTTOM)
                            : sakuraTiles;
                    BlockState eSt = (ring == 0) ? stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.WEST, Half.BOTTOM)
                            : sakuraTiles;
                    b.set(i, y, rMin, nSt);
                    b.set(i, y, rMax, sSt);
                    b.set(rMin, y, i, wSt);
                    b.set(rMax, y, i, eSt);
                }
                // Full-height mitered Crystal Stairs on outer hip corners + solid Sakura Tiles
                // on inner backing ring!
                if (ring == 0) {
                    b.set(rMin, y, rMin, stairs(ModBlocks.SAKURA_CRYSTAL_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
                    b.set(rMax, y, rMin, stairs(ModBlocks.SAKURA_CRYSTAL_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
                    b.set(rMin, y, rMax, stairs(ModBlocks.SAKURA_CRYSTAL_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
                    b.set(rMax, y, rMax, stairs(ModBlocks.SAKURA_CRYSTAL_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
                } else {
                    b.set(rMin, y, rMin, crystalBlock);
                    b.set(rMax, y, rMin, crystalBlock);
                    b.set(rMin, y, rMax, crystalBlock);
                    b.set(rMax, y, rMax, crystalBlock);
                }
            }
        }
        // Seal transition deck between lower roof (X/Z=10..32) and clerestory walls
        // (X/Z=12..30) at Y=14
        for (int x = 10; x <= 32; x++) {
            for (int z = 10; z <= 32; z++) {
                if (x <= 11 || x >= 31 || z <= 11 || z >= 31) {
                    b.set(x, 14, z, sakuraTiles);
                }
            }
        }
        // Item 6: Solid backing at X/Z=11, Y=13..14 + smooth inverted Sakura Stairs
        // directly at Y=14 beneath the Y=15 2nd-story overhang (X/Z=12..30)!
        for (int i = 11; i <= 31; i++) {
            b.set(i, 13, 11, sakuraTiles);
            b.set(i, 13, 31, sakuraTiles);
            b.set(11, 13, i, sakuraTiles);
            b.set(31, 13, i, sakuraTiles);
        }
        for (int i = 12; i <= 30; i++) {
            b.set(i, 14, 12, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.TOP));
            b.set(i, 14, 30, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.TOP));
            b.set(12, 14, i, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.WEST, Half.TOP));
            b.set(30, 14, i, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.EAST, Half.TOP));
        }

        // 8. Upper Clerestory Story (X/Z=12..30, Y=15..18)
        b.fill(13, 15, 13, 29, 27, 29, air);
        for (int i = 12; i <= 30; i++) {
            boolean col = (i == 12 || i == 16 || i == 21 || i == 26 || i == 30);
            for (int y = 15; y <= 18; y++) {
                BlockState st = col ? pearlPillar
                        : ((y == 16 || y == 17) ? riuri : (y == 18 ? sakuraTiles : sakuraBlock));
                b.set(i, y, 12, st);
                b.set(i, y, 30, st);
                b.set(12, y, i, st);
                b.set(30, y, i, st);
            }
            // Seal upper-story cornice ring at Y=19 directly above the clerestory wall
            b.set(i, 19, 12, (i == 16 || i == 21 || i == 26) ? chiseledGlacial : sakuraTiles);
            b.set(i, 19, 30, (i == 16 || i == 21 || i == 26) ? chiseledGlacial : sakuraTiles);
            b.set(12, 19, i, (i == 16 || i == 21 || i == 26) ? chiseledGlacial : sakuraTiles);
            b.set(30, 19, i, (i == 16 || i == 21 || i == 26) ? chiseledGlacial : sakuraTiles);
        }

        // 9. Upper Grand Flying-Eave Pyramidal Roof (Y=18..30)
        b.set(9, 18, 9, crystalSlabTop);
        b.set(33, 18, 9, crystalSlabTop);
        b.set(9, 18, 33, crystalSlabTop);
        b.set(33, 18, 33, crystalSlabTop);

        for (int step = 0; step < 10; step++) {
            int y = 18 + step;
            int min = 10 + step;
            int max = 32 - step;
            // Only clear vault interior inside the clerestory walls (step >= 2 -> X/Z >=
            // 13) so Y=18..19 clerestory connection stays 100% intact!
            if (step >= 2 && min + 1 <= max - 1) {
                b.fill(min + 1, y, min + 1, max - 1, y, max - 1, air);
            }
            for (int i = min + 1; i <= max - 1; i++) {
                b.set(i, y, min, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
                b.set(i, y, max, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
                b.set(min, y, i, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.EAST, Half.BOTTOM));
                b.set(max, y, i, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.WEST, Half.BOTTOM));
            }
            b.set(min, y, min, stairs(ModBlocks.SAKURA_CRYSTAL_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(max, y, min, stairs(ModBlocks.SAKURA_CRYSTAL_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(min, y, max, stairs(ModBlocks.SAKURA_CRYSTAL_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            b.set(max, y, max, stairs(ModBlocks.SAKURA_CRYSTAL_STAIRS.get(), Direction.NORTH, Half.BOTTOM));

            if (step >= 2 && min + 1 <= max - 1) {
                for (int i = min + 1; i <= max - 1; i++) {
                    b.set(i, y - 1, min, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.TOP));
                    b.set(i, y - 1, max, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.TOP));
                    b.set(min, y - 1, i, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.WEST, Half.TOP));
                    b.set(max, y - 1, i, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.EAST, Half.TOP));
                }
                b.set(min, y - 1, min, sakuraTiles);
                b.set(max, y - 1, min, sakuraTiles);
                b.set(min, y - 1, max, sakuraTiles);
                b.set(max, y - 1, max, sakuraTiles);
            }
        }
        // Seal solid cornice backing at X/Z=11, Y=18 directly linking the upper eave
        // (X/Z=10) to the 2nd-story clerestory top beam (X/Z=12)!
        for (int i = 11; i <= 31; i++) {
            b.set(i, 18, 11, sakuraTiles);
            b.set(i, 18, 31, sakuraTiles);
            b.set(11, 18, i, sakuraTiles);
            b.set(31, 18, i, sakuraTiles);
        }
        // Item V.2: Bright ceiling-zone recessed glow lights inside upper vaulted dome
        // (Y=22, Y=25, Y=27)
        for (int[] cl : new int[][] { { 15, 22, 21 }, { 27, 22, 21 }, { 21, 22, 15 }, { 21, 22, 27 },
                { 18, 25, 21 }, { 24, 25, 21 }, { 21, 25, 18 }, { 21, 25, 24 } }) {
            b.set(cl[0], cl[1], cl[2], chiseledGlacial);
        }
        // Roof apex cap (Y=28) with glowing Chiseled Glacial ceiling heart at (21, 27,
        // 21) + Sakura Memorial Block Jewel Finial (Y=29)
        for (int x = 20; x <= 22; x++) {
            for (int z = 20; z <= 22; z++) {
                boolean corner = (x != 21 && z != 21);
                b.set(x, 28, z, (x == 21 && z == 21) ? sakuraTiles : (corner ? crystalSlabBot : sakuraSlabBot));
            }
        }
        b.set(21, 27, 21, chiseledGlacial);
        b.set(21, 26, 21, lanternHang);
        b.set(21, 29, 21, memorialBlock);
        b.set(21, 30, 21, crystalClusterUp);

        // 10. Interior Tall Sakura Pearl Pillar Colonnade & Well-Lit Overhead Beams
        // (Y=6..18)
        int[][] innerCols = { { 16, 15 }, { 26, 15 }, { 16, 21 }, { 26, 21 }, { 16, 27 }, { 26, 27 } };
        for (int[] p : innerCols) {
            for (int y = 6; y <= 18; y++) {
                b.set(p[0], y, p[1], (y == 6 || y == 18) ? chiseledPearl : (y == 12 ? chiseledGlacial : pearlPillar));
            }
        }
        for (int z = 13; z <= 29; z++) {
            b.set(16, 18, z, sakuraTiles);
            b.set(26, 18, z, sakuraTiles);
        }
        for (int x = 13; x <= 29; x++) {
            b.set(x, 18, 15, sakuraTiles);
            b.set(x, 18, 27, sakuraTiles);
        }
        // 4 window-side lamps ({13,18},{29,18},{13,24},{29,24}) removed so crystal
        // fences never connect to clerestory Riuri windows
        for (int[] chand : new int[][] { { 21, 15 }, { 21, 27 }, { 16, 18 }, { 26, 18 }, { 16, 24 }, { 26, 24 } }) {
            b.set(chand[0], 17, chand[1], crystalFence);
            b.set(chand[0], 16, chand[1], chiseledGlacial);
            b.set(chand[0], 15, chand[1], lanternHang);
        }
        // Central grand chandelier hanging high above the altar
        b.set(21, 25, 21, crystalFence);
        b.set(21, 24, 21, crystalFence);
        b.set(21, 23, 21, chiseledGlacial);
        b.set(21, 22, 21, lanternHang);

        // 11. Central Raised Ceremonial Altar (X=19..23, Z=19..23, Y=6) + Astral
        // Pedestal (Memorial Staff)
        for (int x = 19; x <= 23; x++) {
            for (int z = 19; z <= 23; z++) {
                boolean rim = (x == 19 || x == 23 || z == 19 || z == 23);
                if (rim) {
                    Direction d = (z == 19) ? Direction.SOUTH
                            : (z == 23 ? Direction.NORTH : (x == 19 ? Direction.EAST : Direction.WEST));
                    boolean isCorner = (x == 19 || x == 23) && (z == 19 || z == 23);
                    b.set(x, 6, z, isCorner ? chiseledGlacial : stairs(ModBlocks.SAKURA_STAIRS.get(), d, Half.BOTTOM));
                } else {
                    b.set(x, 6, z, (x == 21 && z == 21) ? galvanizedSakura : chiseledPearl);
                }
            }
        }
        b.set(21, 7, 21, ModBlocks.ASTRAL_PEDESTAL.get().defaultBlockState());
        for (int[] br : new int[][] { { 19, 19 }, { 23, 19 }, { 19, 23 }, { 23, 23 } }) {
            b.set(br[0], 7, br[1], crystalClusterUp);
        }

        // 12. Rear North High Sanctuary (X=17..25, Z=11..15, Y=6..7) + Active Sakura
        // Monolith (radius 16)
        for (int x = 17; x <= 25; x++) {
            for (int z = 11; z <= 15; z++) {
                b.set(x, 6, z, sakuraBlock);
                if (z <= 14) {
                    b.set(x, 7, z, (x == 21 && z == 13) ? pearlBlock
                            : ((x == 17 || x == 25 || z == 14) ? sakuraTiles : chiseledPearl));
                }
            }
        }
        for (int x = 19; x <= 23; x++) {
            b.set(x, 6, 16, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            b.set(x, 7, 15, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
        }
        // Ornate reredos screen behind Monolith (Z=11, Y=8..10) + Item V.6: Sculpted
        // Stairs & Slabs crown cap at Y=11!
        for (int x = 18; x <= 24; x++) {
            b.set(x, 8, 11, (x == 21) ? galvanizedSakura : sakuraTiles);
            b.set(x, 9, 11, (x == 21) ? chiseledGlacial : ((x == 18 || x == 24) ? pearlPillar : sakuraBlock));
            b.set(x, 10, 11, (x == 21) ? galvanizedSakura : sakuraTiles);
        }
        b.set(18, 11, 11, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.EAST, Half.BOTTOM));
        b.set(19, 11, 11, sakuraSlabBot);
        b.set(20, 11, 11, sakuraSlabBot);
        b.set(21, 11, 11, crystalSlabBot);
        b.set(22, 11, 11, sakuraSlabBot);
        b.set(23, 11, 11, sakuraSlabBot);
        b.set(24, 11, 11, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.WEST, Half.BOTTOM));

        // Deeply buried Redstone Block at (21, 6, 13) directly under solid pearlBlock
        // (21, 7, 13)
        b.set(21, 6, 13, Blocks.REDSTONE_BLOCK.defaultBlockState());
        placeMonolith(b, 21, 8, 13, ModBlocks.SAKURA_MONOLITH.get(), 1);

        // 13. West Wing — Memorial Archive Library Hall (Item V.3 & V.5!)
        // Bookshelves lowered to 2 blocks tall (Y=6..7) + clean slab cap (Y=8);
        // dividers lowered cleanly to match!
        for (int z = 15; z <= 27; z++) {
            if (z == 21) {
                continue;
            }
            if (z == 18 || z == 24) {
                b.set(11, 6, z, pearlPillar);
                b.set(11, 7, z, chiseledGlacial);
                b.set(11, 8, z, lanternStand);
            } else {
                b.set(11, 6, z, Blocks.BOOKSHELF.defaultBlockState());
                b.set(11, 7, z, Blocks.BOOKSHELF.defaultBlockState());
                b.set(11, 8, z, sakuraSlabBot);
            }
        }
        // Item V.3: Library Loot Chest placed directly ON TOP of Chiseled Glacial Prism
        // Block (stronghold library style!)
        b.set(11, 6, 21, chiseledPearl);
        b.set(11, 7, 21, chiseledGlacial);
        b.set(11, 8, 21, sakuraSlabBot);
        b.set(12, 6, 21, chiseledGlacial);
        b.set(12, 7, 21, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));

        // Item V.5: Move both small reading tables to the NW and SW corners of the West
        // Library Wing, NO slab chairs!
        // NW corner table (X=11..12, Z=11..12)
        b.set(11, 6, 11, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.TOP));
        b.set(12, 6, 11, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.TOP));
        b.set(11, 7, 11, Blocks.POTTED_CHERRY_SAPLING.defaultBlockState());
        b.set(12, 7, 11, lanternStand);
        // SW corner table (X=11..12, Z=31)
        b.set(11, 6, 31, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.TOP));
        b.set(12, 6, 31, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.TOP));
        b.set(11, 7, 31, Blocks.POTTED_CHERRY_SAPLING.defaultBlockState());
        b.set(12, 7, 31, lanternStand);

        // 14. East Wing — Pink Crystal Budding Exhibition Gallery (Item V.4: ZERO
        // floating budding crystals!)
        for (int z = 14; z <= 28; z++) {
            b.set(28, 6, z, crystalSlabBot);
            b.set(29, 6, z, (z % 2 == 0) ? pearlBlock : chiseledPearl);
            b.set(30, 6, z, sakuraTiles);
            b.set(31, 6, z, sakuraBlock);
        }
        for (int ez : new int[] { 14, 28 }) {
            b.set(31, 7, ez, pearlPillar);
            b.set(31, 8, ez, chiseledGlacial);
            b.set(31, 9, ez, crystalClusterUp);
            b.set(29, 7, ez, Blocks.POTTED_CHERRY_SAPLING.defaultBlockState());
        }
        // All 4 budding crystals rest solidly on full base blocks!
        b.set(29, 7, 21, ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL.get().defaultBlockState());
        b.set(29, 7, 17, ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get().defaultBlockState());
        b.set(29, 7, 25, ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get().defaultBlockState());
        // Solid Sakura Crystal Block plinth at (30, 7, 21) firmly supporting the
        // elevated budding crystal at (30, 8, 21)!
        b.set(30, 7, 21, crystalBlock);
        b.set(30, 8, 21, ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get().defaultBlockState());

        b.set(31, 7, 19, crystalBlock);
        b.set(31, 8, 19, crystalClusterUp);
        b.set(31, 7, 23, crystalBlock);
        b.set(31, 8, 23, crystalClusterUp);

        return b;
    }

    // ==================== 2. Polar Observatory (37 x 28 x 37) ====================

    private static NbtBuilder buildPolarObservatory() {
        NbtBuilder b = new NbtBuilder(37, 28, 37);
        final int cx = 18;
        final int cz = 18;

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState smoothQuartz = Blocks.SMOOTH_QUARTZ.defaultBlockState();
        BlockState quartzBricks = Blocks.QUARTZ_BRICKS.defaultBlockState();
        BlockState quartzSlabBot = Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE,
                SlabType.BOTTOM);
        BlockState glacialPillarY = ModBlocks.GLACIAL_PRISM_PILLAR.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState glacialPillarX = ModBlocks.GLACIAL_PRISM_PILLAR.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState glacialPillarZ = ModBlocks.GLACIAL_PRISM_PILLAR.get().defaultBlockState()
                .setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
        BlockState glacialWall = ModBlocks.GLACIAL_PRISM_WALL.get().defaultBlockState();
        BlockState chiseledGlacial = ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK.get().defaultBlockState();
        BlockState glacialBlock = ModBlocks.GLACIAL_PRISM_BLOCK.get().defaultBlockState();
        BlockState glacialLampLit = ModBlocks.GLACIAL_PRISM_LAMP.get().defaultBlockState()
                .setValue(RedstoneLampBlock.LIT, true);
        BlockState riuri = ModBlocks.SAKURA_RIURI.get().defaultBlockState();
        BlockState riuriPaneNS = ModBlocks.SAKURA_RIURI_PANE.get().defaultBlockState()
                .setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
        BlockState redstoneBlock = Blocks.REDSTONE_BLOCK.defaultBlockState();
        BlockState packedIce = Blocks.PACKED_ICE.defaultBlockState();
        BlockState blueIce = Blocks.BLUE_ICE.defaultBlockState();
        BlockState ironBars = Blocks.IRON_BARS.defaultBlockState();
        BlockState lightningRodUp = Blocks.LIGHTNING_ROD.defaultBlockState().setValue(LightningRodBlock.FACING,
                Direction.UP);

        // 1. Subterranean foundation (Y=0..2) + Circular Deck Floor (Y=3) including
        // sealed Z=36 entrance stairs!
        for (int x = 1; x <= 35; x++) {
            for (int z = 1; z <= 36; z++) {
                double dist = Math.hypot(x - cx, z - cz);
                boolean inTunnelFootprint = (x >= 13 && x <= 23 && z >= 28 && z <= 36);
                if (dist <= 15.2 || inTunnelFootprint) {
                    for (int y = 0; y <= 2; y++) {
                        b.set(x, y, z, (dist > 13.8 || inTunnelFootprint) ? quartzBricks : smoothQuartz);
                    }
                    BlockState floor;
                    if (inTunnelFootprint && z == 36) {
                        floor = (x >= 16 && x <= 20)
                                ? stairs(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.NORTH, Half.BOTTOM)
                                : quartzBricks;
                    } else if (dist > 13.6) {
                        floor = quartzBricks;
                    } else if (Math.abs(dist - 8.5) <= 0.65) {
                        floor = glacialBlock;
                    } else {
                        floor = ((x + z) % 2 == 0) ? smoothQuartz : quartzBricks;
                    }
                    b.set(x, 3, z, floor);
                }
            }
        }

        // 2. Giant Hemispherical Sci-Fi Igloo Shell + Geodesic Sakura Riuri Dome
        // (Y=4..20)
        // Item IV.4: Glacial Prism Pillar meridian arches use AXIS=X along E-W ribs and
        // AXIS=Z along N-S ribs on upper dome (Y >= 13)!
        for (int y = 4; y <= 20; y++) {
            double dy = y - 5.5;
            for (int x = 2; x <= 34; x++) {
                for (int z = 2; z <= 34; z++) {
                    double dx = x - cx;
                    double dz = z - cz;
                    double r3d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    double r2d = Math.hypot(dx, dz);

                    boolean inInterior = (y <= 6) ? (r2d < 12.9) : (r3d < 13.0);
                    boolean inShell = (y <= 6) ? (r2d >= 12.9 && r2d <= 14.3) : (r3d >= 13.0 && r3d <= 14.35);

                    if (inInterior) {
                        b.set(x, y, z, air);
                    } else if (inShell) {
                        boolean nsRib = (Math.abs(dx) <= 0.6); // North-South meridian running along Z
                        boolean ewRib = (Math.abs(dz) <= 0.6); // East-West meridian running along X
                        boolean cardinalRib = nsRib || ewRib;
                        boolean diagRib = (Math.abs(Math.abs(dx) - Math.abs(dz)) <= 0.9);
                        boolean ringBeam = (y == 4 || y == 10 || y == 16 || y == 20);

                        // Choose axis-aligned Glacial Prism Pillar following dome curvature
                        BlockState ribPillar;
                        if (y >= 13) {
                            ribPillar = nsRib ? glacialPillarZ : glacialPillarX;
                        } else {
                            ribPillar = glacialPillarY;
                        }

                        BlockState shellBlock;
                        if (y == 20) {
                            shellBlock = quartzBricks;
                        } else if (y >= 11) {
                            if (cardinalRib) {
                                shellBlock = ribPillar;
                            } else if (diagRib || ringBeam) {
                                shellBlock = quartzBricks;
                            } else {
                                shellBlock = riuri;
                            }
                        } else {
                            boolean windowBand = (y >= 6 && y <= 8) && !cardinalRib && !diagRib && r2d > 10.0;
                            if (cardinalRib) {
                                shellBlock = glacialPillarY;
                            } else if (windowBand) {
                                shellBlock = riuri;
                            } else if (y == 4 || y == 10 || diagRib) {
                                shellBlock = quartzBricks;
                            } else {
                                shellBlock = smoothQuartz;
                            }
                        }
                        b.set(x, y, z, shellBlock);
                    }
                }
            }
        }
        for (int x = 16; x <= 20; x++) {
            for (int z = 16; z <= 20; z++) {
                if (Math.hypot(x - cx, z - cz) <= 2.3) {
                    if (x == cx && z == cz) {
                        b.set(x, 20, z, quartzBricks);
                    } else if (x == cx) {
                        b.set(x, 20, z, glacialPillarZ);
                    } else if (z == cz) {
                        b.set(x, 20, z, glacialPillarX);
                    } else {
                        b.set(x, 20, z, riuri);
                    }
                }
            }
        }

        // 3. Extended Front Airlock Decontamination Chamber (Item IV.5: keep airlock
        // chamber, remove excess Riuri glass!)
        b.fill(16, 4, 28, 20, 6, 35, air);
        b.fill(16, 4, 36, 20, 6, 36, air);
        for (int z = 30; z <= 35; z++) {
            boolean rib = (z == 30 || z == 33 || z == 35);
            for (int wx : new int[] { 15, 21 }) {
                b.set(wx, 4, z, rib ? glacialPillarY : quartzBricks);
                b.set(wx, 5, z, rib ? glacialPillarY : smoothQuartz);
                b.set(wx, 6, z, rib ? glacialPillarY : smoothQuartz);
                b.set(wx, 7, z, quartzBricks);
                int bx = (wx == 15) ? 14 : 22;
                b.set(bx, 4, z, quartzBricks);
                // Full solid quartz bricks on airlock tunnel sides (eliminates stair-notch gaps
                // against dome glass!)
                b.set(bx, 5, z, quartzBricks);
            }
            // Clean solid quartz vaulted ceiling with full-block cap & quartz-brick edges
            // (zero half-slab edge leaks!)
            for (int x = 16; x <= 20; x++) {
                boolean edge = (x == 16 || x == 20);
                b.set(x, 7, z, (x == cx && z == 32) ? chiseledGlacial : ((rib || edge) ? quartzBricks : smoothQuartz));
                if (x >= 17 && x <= 19) {
                    b.set(x, 8, z, smoothQuartz);
                }
            }
            b.set(cx, 3, z, chiseledGlacial);
        }
        // Dual Pressurized Airlock Bulkhead Partitions (outer Z=35, inner Z=30) with
        // clean solid quartz framing around Sakura Riuri Doors (NO extra glass!)
        for (int dz : new int[] { 30, 35 }) {
            for (int x : new int[] { 16, 17, 19, 20 }) {
                b.set(x, 4, dz, quartzBricks);
                b.set(x, 5, dz, smoothQuartz);
                b.set(x, 6, dz, quartzBricks);
            }
            b.set(18, 6, dz, quartzBricks);
            placeDoor(b, 18, 4, dz, ModBlocks.SAKURA_RIURI_DOOR.get(), Direction.NORTH);
        }

        // 4. Roof-Only Communications Antenna Array (Item IV.1: ZERO ground antennas!
        // Roof bases extend down seamlessly into Y=10 quartz!)
        // Central Spire at (18, 20..27, 18)
        b.set(cx, 20, cz, quartzBricks);
        for (int y = 21; y <= 25; y++) {
            b.set(cx, y, cz, ironBars);
        }
        for (int y : new int[] { 23, 25 }) {
            b.set(cx - 1, y, cz, ironBars);
            b.set(cx + 1, y, cz, ironBars);
            b.set(cx, y, cz - 1, ironBars);
            b.set(cx, y, cz + 1, ironBars);
        }
        b.set(cx, 26, cz, lightningRodUp);
        b.set(cx, 27, cz, lightningRodUp);

        // Flush Ground Polar Perimeter Beacons (NO ground antennas! Only flush lit
        // lamps with 100% hermetically buried redstone!)
        int[][] groundBeacons = {
                { 13, 35 }, { 23, 35 },
                { 3, 18 }, { 33, 18 },
                { 18, 3 },
                { 8, 8 }, { 28, 8 }
        };
        for (int[] gb : groundBeacons) {
            int bx = gb[0], bz = gb[1];
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (int y = 0; y <= 2; y++) {
                        b.set(bx + dx, y, bz + dz, quartzBricks);
                    }
                    b.set(bx + dx, 3, bz + dz, (dx == 0 && dz == 0) ? glacialLampLit : smoothQuartz);
                }
            }
            b.set(bx, 2, bz, redstoneBlock); // 100% sealed: UP=glacialLampLit, all 5 other sides=quartzBricks!
        }

        // 4 Tall Roof Telemetry Antenna Masts — bases extend cleanly downward to Y=10
        // meeting mid-level quartz with ZERO sandwiched glass!
        int[][] roofAntennas = {
                { 8, 12, 11 }, { 28, 12, 11 },
                { 8, 12, 25 }, { 28, 12, 25 }
        };
        for (int[] ra : roofAntennas) {
            int ax = ra[0], baseY = ra[1], az = ra[2];
            // Seamless solid quartz structural pier extending downward from baseY down to
            // Y=10 (joins mid-level quartz ring seamlessly!)
            for (int y = 10; y < baseY; y++) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        double r2d = Math.hypot((ax + dx) - cx, (az + dz) - cz);
                        // Fill shell & exterior pier solidly without protruding awkwardly into interior
                        // air
                        if (r2d >= 11.2) {
                            b.set(ax + dx, y, az + dz, (dx == 0 && dz == 0) ? smoothQuartz : quartzBricks);
                        }
                    }
                }
            }
            // Solid 3x3x3 quartz turret base with 100% hermetically sealed Redstone Block
            // powering top Polar Beacon Lamp
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    for (int dy = 0; dy <= 2; dy++) {
                        b.set(ax + dx, baseY + dy, az + dz,
                                (dy == 1 && dx == 0 && dz == 0) ? redstoneBlock : quartzBricks);
                    }
                }
            }
            b.set(ax, baseY + 2, az, glacialLampLit);
            for (int y = baseY + 3; y <= baseY + 9; y++) {
                b.set(ax, y, az, ironBars);
            }
            b.set(ax - 1, baseY + 6, az, ironBars);
            b.set(ax + 1, baseY + 6, az, ironBars);
            b.set(ax, baseY + 10, az, lightningRodUp);
        }

        // 5. Interior Zone 1: Central Frost Monolith Cooling Core
        for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
                double d = Math.hypot(dx, dz);
                if (d <= 4.3 && d >= 2.3) {
                    b.set(cx + dx, 3, cz + dz,
                            (Math.abs(dx) == Math.abs(dz) || dx == 0 || dz == 0) ? chiseledGlacial : blueIce);
                } else if (d < 2.3) {
                    b.set(cx + dx, 3, cz + dz, quartzBricks);
                    b.set(cx + dx, 4, cz + dz, (dx == 0 && dz == 0) ? smoothQuartz : packedIce);
                }
            }
        }
        b.set(cx, 3, cz, redstoneBlock); // 100% sealed inside solid quartz core!
        placeMonolith(b, cx, 5, cz, ModBlocks.FROST_MONOLITH.get(), 1);
        for (int[] mp : new int[][] { { 15, 15 }, { 21, 15 }, { 15, 21 }, { 21, 21 } }) {
            b.set(mp[0], 4, mp[1], glacialPillarY);
            b.set(mp[0], 5, mp[1], chiseledGlacial);
            b.set(mp[0], 6, mp[1], quartzSlabBot);
        }

        // 6. Interior Zone 2: West Cryo-Fluid Research Lab (Item 5: divider panes start
        // at Z=17 so ZERO panes ever overlap the Z=12..16 mezzanine stairs!)
        for (int z = 17; z <= 22; z++) {
            b.set(13, 4, z, (z >= 17 && z <= 19) ? air : riuriPaneNS);
            b.set(13, 5, z, (z >= 17 && z <= 19) ? air : riuriPaneNS);
        }
        b.set(10, 3, 18, chiseledGlacial);
        b.set(10, 4, 18, ModBlocks.ASTRAL_PEDESTAL.get().defaultBlockState());
        Block skyStoneTank = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("ae2:sky_stone_tank"));
        if (skyStoneTank != Blocks.AIR) {
            b.set(8, 4, 16, skyStoneTank.defaultBlockState());
            b.set(8, 5, 16, ironBars);
            b.set(8, 6, 16, glacialPillarY);
        }
        b.set(8, 4, 18, Blocks.CAULDRON.defaultBlockState());
        b.set(8, 4, 19, stairs(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.WEST, Half.TOP));
        b.set(8, 5, 19, computerScreen(Direction.EAST));
        b.set(8, 4, 20, stairs(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.WEST, Half.TOP));
        b.set(8, 5, 20, computerScreen(Direction.EAST));
        b.set(8, 4, 21, smoothQuartz);
        b.set(8, 5, 21, blueIce);
        b.set(8, 6, 21, riuri);
        b.set(9, 4, 14, packedIce);
        b.set(9, 5, 14, packedIce);

        // 7. Interior Zone 3: East Polar Monitoring Deck & Supply Bay (Item 5: divider
        // panes start at Z=17 so ZERO panes overlap mezzanine stairs!)
        for (int z = 17; z <= 22; z++) {
            b.set(23, 4, z, (z >= 17 && z <= 19) ? air : riuriPaneNS);
            b.set(23, 5, z, (z >= 17 && z <= 19) ? air : riuriPaneNS);
        }
        for (int z = 15; z <= 20; z++) {
            b.set(28, 4, z, stairs(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.EAST, Half.TOP));
            if (z == 16 || z == 19) {
                b.set(28, 5, z, computerScreen(Direction.WEST));
            } else if (z == 17) {
                b.set(28, 5, z, Blocks.LEVER.defaultBlockState()
                        .setValue(LeverBlock.FACE, AttachFace.FLOOR).setValue(LeverBlock.FACING, Direction.WEST)
                        .setValue(LeverBlock.POWERED, true));
            } else if (z == 18) {
                b.set(28, 5, z, Blocks.STONE_BUTTON.defaultBlockState()
                        .setValue(ButtonBlock.FACE, AttachFace.FLOOR).setValue(ButtonBlock.FACING, Direction.WEST));
            }
            if (z >= 16 && z <= 19) {
                b.set(29, 5, z, chiseledGlacial);
            }
        }
        b.set(27, 4, 22, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        b.set(26, 4, 23, packedIce);
        b.set(27, 4, 23, quartzBricks);
        b.set(27, 5, 23, packedIce);
        b.set(28, 4, 22, blueIce);

        // 8. North Panoramic Observation Mezzanine Balcony (2-wide staircases + full
        // Glacial Prism Wall enclosure & stair handrails!)
        for (int x = 12; x <= 24; x++) {
            for (int z = 6; z <= 11; z++) {
                double d = Math.hypot(x - cx, z - cz);
                if (d < 12.6) {
                    b.set(x, 8, z, (z == 11) ? quartzBricks : smoothQuartz);
                }
            }
        }
        for (int x : new int[] { 13, 14, 22, 23 }) {
            b.set(x, 8, 11, quartzBricks);
        }
        // Complete enclosed Glacial Prism Wall railing along center front (X=15..21,
        // Z=11) AND full side edges (Z=7..11, X=12 & 24) closing all corner gaps!
        for (int x = 15; x <= 21; x++) {
            b.set(x, 9, 11, glacialWall);
        }
        for (int z = 7; z <= 11; z++) {
            if (b.get(12, 8, z) != null && !b.get(12, 8, z).isAir()) {
                b.set(12, 9, z, glacialWall);
            }
            if (b.get(24, 8, z) != null && !b.get(24, 8, z).isAir()) {
                b.set(24, 9, z, glacialWall);
            }
        }
        // Support glacial pillars under mezzanine front corners
        for (int px : new int[] { 15, 21 }) {
            for (int y = 4; y <= 7; y++) {
                b.set(px, y, 11, glacialPillarY);
            }
        }
        // Widened 2-block-wide symmetric staircases (X=13..14 West, X=22..23 East) with
        // full stepped Glacial Prism Wall handrails on both sides!
        for (int step = 0; step < 5; step++) {
            int sy = 4 + step;
            int sz = 16 - step;
            BlockState st = stairs(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.NORTH, Half.BOTTOM);
            BlockState stUnder = stairs(Blocks.SMOOTH_QUARTZ_STAIRS, Direction.SOUTH, Half.TOP);
            for (int sx : new int[] { 13, 14, 22, 23 }) {
                b.set(sx, sy, sz, st);
                b.set(sx, sy + 1, sz, air);
                b.set(sx, sy + 2, sz, air);
                if (step > 0) {
                    b.set(sx, sy - 1, sz, stUnder);
                }
            }
            // Stepped quartz stringer + Glacial Prism Wall handrails flanking outer (X=12,
            // 24) & inner (X=15, 21) sides of both stairs!
            for (int rx : new int[] { 12, 15, 21, 24 }) {
                b.set(rx, sy, sz, quartzBricks);
                if (step > 0) {
                    b.set(rx, sy - 1, sz, stUnder);
                }
                b.set(rx, sy + 1, sz, glacialWall);
            }
        }

        return b;
    }

    // ==================== 3. Lost Astral Ship (41 x 17 x 19) ====================

    private static NbtBuilder buildLostAstralShip() {
        NbtBuilder b = new NbtBuilder(41, 17, 19);
        final int cz = 9;

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState astralBlock = protectedState(ModBlocks.ASTRAL_BLOCK.get());
        BlockState enlightened = protectedState(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get());
        BlockState astralTiles = ModBlocks.ASTRAL_TILES.get().defaultBlockState();
        BlockState crackedTiles = ModBlocks.CRACKED_ASTRAL_TILES.get().defaultBlockState();
        BlockState chiseled = ModBlocks.CHISELED_ASTRAL_BLOCK.get().defaultBlockState();
        BlockState astralPillarX = ModBlocks.ASTRAL_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS,
                Direction.Axis.X);
        BlockState astralPillarY = ModBlocks.ASTRAL_PILLAR.get().defaultBlockState().setValue(RotatedPillarBlock.AXIS,
                Direction.Axis.Y);
        BlockState astralSlabBot = ModBlocks.ASTRAL_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE,
                SlabType.BOTTOM);
        BlockState memorialRiuri = ModBlocks.SAKURA_MEMORIAL_RIURI.get().defaultBlockState();
        BlockState lampOn = ModBlocks.GLACIAL_PRISM_LAMP.get().defaultBlockState().setValue(RedstoneLampBlock.LIT,
                true);
        BlockState lampOff = ModBlocks.GLACIAL_PRISM_LAMP.get().defaultBlockState().setValue(RedstoneLampBlock.LIT,
                false);
        BlockState redstoneBlock = Blocks.REDSTONE_BLOCK.defaultBlockState();

        int[] halfW = new int[41];
        for (int x = 0; x <= 40; x++) {
            if (x == 0)
                halfW[x] = 0;
            else if (x == 1)
                halfW[x] = 1;
            else if (x <= 3)
                halfW[x] = 2;
            else if (x <= 5)
                halfW[x] = 3;
            else if (x <= 7)
                halfW[x] = 4;
            else if (x <= 10)
                halfW[x] = 5;
            else if (x <= 13)
                halfW[x] = 6;
            else if (x <= 33)
                halfW[x] = 7;
            else if (x == 34)
                halfW[x] = 6;
            else
                halfW[x] = 0;
        }

        int[] roofY = new int[41];
        for (int x = 0; x <= 40; x++) {
            if (x <= 1)
                roofY[x] = 5;
            else if (x <= 3)
                roofY[x] = 6;
            else if (x <= 5)
                roofY[x] = 7;
            else if (x <= 7)
                roofY[x] = 8;
            else if (x <= 10)
                roofY[x] = 9;
            else if (x <= 34)
                roofY[x] = 10;
            else
                roofY[x] = 9;
        }

        // 1. Sleek Keel & Lower Hull Belly (Y=0..2) + Main Continuous Walkable Deck
        // (Y=3)
        for (int x = 0; x <= 34; x++) {
            int hw = halfW[x];
            if (x >= 8 && x <= 32) {
                int keelW = Math.max(1, hw - 3);
                for (int z = cz - keelW; z <= cz + keelW; z++) {
                    b.set(x, 0, z, astralTiles);
                }
            }
            if (x >= 4 && x <= 33) {
                int bellyW = Math.max(1, hw - 2);
                for (int z = cz - bellyW; z <= cz + bellyW; z++) {
                    boolean rim = (z == cz - bellyW || z == cz + bellyW);
                    b.set(x, 1, z, rim ? astralTiles : astralBlock);
                }
            }
            if (x >= 2) {
                int subW = Math.max(1, hw - 1);
                for (int z = cz - subW; z <= cz + subW; z++) {
                    boolean rim = (z == cz - subW || z == cz + subW);
                    b.set(x, 2, z, rim ? astralTiles : astralBlock);
                }
            }
            for (int z = cz - hw; z <= cz + hw; z++) {
                boolean rim = (z == cz - hw || z == cz + hw || x == 1 || x == 34);
                BlockState deckTile = rim ? astralBlock
                        : ((Math.abs(z - cz) <= 1) ? astralTiles : ((x % 2 == 0) ? astralTiles : astralBlock));
                b.set(x, 3, z, deckTile);
            }
        }
        // Smooth, completely sealed tapered prow nose at X=0..2 (ZERO missing gap
        // blocks between nose & X=3 windshield!)
        b.set(0, 3, cz, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.TOP));
        b.set(0, 4, cz, astralSlabBot);
        b.set(1, 4, cz, memorialRiuri);
        b.set(1, 4, cz - 1, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM));
        b.set(1, 4, cz + 1, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM));
        b.set(1, 5, cz, astralSlabBot);
        for (int z = cz - 2; z <= cz + 2; z++) {
            boolean outer = (Math.abs(z - cz) == 2);
            b.set(2, 4, z, outer ? astralTiles : memorialRiuri);
        }
        for (int z = cz - 1; z <= cz + 1; z++) {
            b.set(2, 5, z, memorialRiuri);
        }
        b.set(2, 6, cz, astralSlabBot);

        // 2. Hollow Cruiser Interior & Armored Hull + Full Panoramic Bridge Windshield
        // (Y=4..10)
        for (int x = 3; x <= 34; x++) {
            int hw = halfW[x];
            int ry = roofY[x];
            for (int y = 4; y <= ry; y++) {
                int layerW = hw;
                if (y == ry) {
                    layerW = Math.max(1, hw - 2);
                } else if (y == ry - 1 && x >= 11) {
                    layerW = Math.max(2, hw - 1);
                }
                for (int z = cz - layerW; z <= cz + layerW; z++) {
                    boolean isWall = (z == cz - layerW || z == cz + layerW || x == 3 || x == 34);
                    boolean isRoof = (y == ry);
                    boolean isBowSlope = (x <= 10 && y >= roofY[Math.max(0, x - 1)]);

                    if (!isWall && !isRoof && !isBowSlope) {
                        b.set(x, y, z, air);
                        continue;
                    }

                    if (isRoof) {
                        boolean roofEdge = (z == cz - layerW || z == cz + layerW);
                        if (x <= 6 && y <= 8) {
                            // Item III.2: Completely panoramic forward bow canopy glass — ZERO
                            // view-blocking Astral Tiles!
                            b.set(x, y, z, memorialRiuri);
                        } else if (x <= 10 && y <= 9) {
                            b.set(x, y, z, roofEdge ? astralTiles : memorialRiuri);
                        } else if (roofEdge) {
                            b.set(x, y, z, stairs(ModBlocks.ASTRAL_STAIRS.get(),
                                    z < cz ? Direction.SOUTH : Direction.NORTH, Half.BOTTOM));
                        } else {
                            b.set(x, y, z, ((x + z) % 2 == 0) ? astralTiles : astralBlock);
                        }
                        if (roofEdge && hw - layerW >= 1) {
                            int outerZ = (z < cz) ? z - 1 : z + 1;
                            if (outerZ >= 0 && outerZ <= 18) {
                                b.set(x, y - 1, outerZ, (x <= 10) ? memorialRiuri : astralTiles);
                            }
                        }
                    } else if (isBowSlope && x <= 10) {
                        // Item III.2: Replace blocking forward Astral Tiles with Memorial Riuri glass
                        // for clear forward sightline!
                        b.set(x, y, z, memorialRiuri);
                    } else if (x == 3) {
                        // Item III.2: Forward bridge nose wall X=3 uses panoramic Memorial Riuri glass!
                        b.set(x, y, z, memorialRiuri);
                    } else if (x == 34) {
                        b.set(x, y, z, (Math.abs(z - cz) == 4 && y >= 5 && y <= 7) ? chiseled : astralBlock);
                    } else {
                        boolean isGlassBay = (x >= 4 && x <= 11 && y >= 5 && y <= ry - 1);
                        if (isGlassBay) {
                            b.set(x, y, z, memorialRiuri);
                        } else if (y == 6 && x >= 14 && x <= 32) {
                            b.set(x, y, z, (x % 3 == 0) ? enlightened : ((x % 3 == 1) ? chiseled : astralTiles));
                        } else if (x % 4 == 0) {
                            b.set(x, y, z, astralPillarY);
                        } else {
                            b.set(x, y, z, ((x + y) % 2 == 0) ? astralTiles : astralBlock);
                        }
                    }
                }
            }
        }

        // 3. Dorsal Energy Spine (Y=11) + Swept Tail Fin (X=26..34, Y=12..16)
        for (int x = 11; x <= 33; x++) {
            for (int z = cz - 2; z <= cz + 2; z++) {
                if (z == cz) {
                    b.set(x, 11, z, (x % 2 == 0) ? enlightened : chiseled);
                } else if (Math.abs(z - cz) == 1) {
                    b.set(x, 11, z, astralTiles);
                } else {
                    b.set(x, 11, z, astralSlabBot);
                }
            }
        }
        for (int x = 26; x <= 34; x++) {
            int finTop = Math.min(16, 12 + (x - 26) / 2);
            for (int y = 12; y <= finTop; y++) {
                boolean leadingEdge = (y == finTop && x < 33);
                b.set(x, y, cz, leadingEdge
                        ? stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM)
                        : ((y == 14 && x >= 31) ? enlightened : ((x % 2 == 0) ? astralTiles : astralBlock)));
            }
        }

        // 4. Swept Aerodynamic Wing Strakes
        for (int x = 16; x <= 33; x++) {
            int reach = (x < 20) ? 1 : 2;
            for (int side : new int[] { -1, 1 }) {
                int z1 = cz + side * 8;
                b.set(x, 4, z1,
                        (x == 16) ? stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM) : astralTiles);
                b.set(x, 5, z1, (x >= 21 && x <= 31 && x % 2 == 0) ? enlightened : astralSlabBot);
                if (reach == 2) {
                    int z2 = cz + side * 9;
                    b.set(x, 4, z2, (x == 20) ? stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM)
                            : astralSlabBot);
                }
            }
        }

        // 5. Twin Giant Circular Stern Thrusters (X=35..40) — Item 4: Exact 4-quadrant
        // symmetric outer+inner circular arc stairs!
        for (int tcZ : new int[] { 5, 13 }) {
            for (int x = 35; x <= 40; x++) {
                for (int dy = -3; dy <= 3; dy++) {
                    for (int dz = -3; dz <= 3; dz++) {
                        double r = Math.hypot(dy, dz);
                        int y = 6 + dy;
                        int z = tcZ + dz;
                        int ady = Math.abs(dy);
                        int adz = Math.abs(dz);
                        if (x <= 36 && r <= 2.2) {
                            b.set(x, y, z, (r <= 1.5) ? enlightened : chiseled);
                        } else if (r >= 2.1 && r <= 3.35) {
                            if (ady == 2 && adz == 2) {
                                // 4 outer diagonal corners: bevel outer arc smoothly toward thruster center
                                Direction inDir = (dz < 0) ? Direction.SOUTH : Direction.NORTH;
                                Half half = (dy > 0) ? Half.BOTTOM : Half.TOP;
                                b.set(x, y, z, stairs(ModBlocks.ASTRAL_STAIRS.get(), inDir, half));
                            } else if (x >= 37 && ((ady == 2 && adz == 1) || (ady == 1 && adz == 2))) {
                                // 8 inner diagonal bore chamfers: bevel inner circular exhaust bore smoothly
                                // outward!
                                Direction outDir = (dz < 0) ? Direction.NORTH : Direction.SOUTH;
                                Half half = (dy > 0) ? Half.TOP : Half.BOTTOM;
                                b.set(x, y, z, stairs(ModBlocks.ASTRAL_STAIRS.get(), outDir, half));
                            } else if (x == 40 && ady == 3 && adz <= 1) {
                                // Top & bottom exhaust rim lip tapering symmetrically inward
                                b.set(x, y, z, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.WEST,
                                        dy > 0 ? Half.BOTTOM : Half.TOP));
                            } else {
                                b.set(x, y, z, ((x % 2 == 0) ? astralTiles : astralBlock));
                            }
                        } else if (x >= 37 && r < 2.1) {
                            b.set(x, y, z, air);
                        }
                    }
                }
            }
        }
        for (int x = 35; x <= 38; x++) {
            b.set(x, 5, cz, astralPillarX);
            b.set(x, 6, cz, chiseled);
            b.set(x, 7, cz, astralPillarX);
        }

        // 6. Internal Bulkheads & Unobstructed Boarding Airlock (ZERO blocking slabs
        // near doors!)
        for (int z = 4; z <= 14; z++) {
            for (int y = 4; y <= 9; y++) {
                if (z == cz && (y == 4 || y == 5))
                    continue;
                boolean viewport = ((z == cz - 2 || z == cz + 2) && (y == 5 || y == 6));
                b.set(13, y, z, viewport ? memorialRiuri : ((y == 4 || y == 9) ? astralBlock : astralTiles));
            }
        }
        placeDoor(b, 13, 4, cz, ModBlocks.ASTRAL_DOOR.get(), Direction.WEST);
        b.fill(11, 4, cz - 1, 12, 6, cz + 1, air);
        b.fill(14, 4, cz - 1, 15, 6, cz + 1, air);

        for (int z = 3; z <= 15; z++) {
            for (int y = 4; y <= 9; y++) {
                if (z == cz && (y == 4 || y == 5))
                    continue;
                boolean viewport = ((z == cz - 2 || z == cz + 2) && (y == 5 || y == 6));
                b.set(25, y, z, viewport ? memorialRiuri : ((y == 4 || y == 9) ? astralBlock : astralTiles));
            }
        }
        placeDoor(b, 25, 4, cz, ModBlocks.ASTRAL_DOOR.get(), Direction.WEST);
        b.fill(23, 4, cz - 1, 24, 6, cz + 1, air);
        b.fill(26, 4, cz - 1, 27, 6, cz + 1, air);

        // Port boarding airlock door at (19, 4..5, 2) facing SOUTH
        b.fill(18, 4, 0, 20, 6, 1, air);
        b.fill(18, 4, 3, 20, 6, 6, air);
        b.set(18, 3, 1, astralTiles);
        b.set(19, 3, 1, astralTiles);
        b.set(20, 3, 1, astralTiles);
        b.set(18, 3, 0, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
        b.set(19, 3, 0, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
        b.set(20, 3, 0, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
        b.set(18, 4, 2, astralPillarY);
        b.set(18, 5, 2, astralPillarY);
        b.set(20, 4, 2, astralPillarY);
        b.set(20, 5, 2, astralPillarY);
        b.set(19, 6, 2, chiseled);
        placeDoor(b, 19, 4, 2, ModBlocks.ASTRAL_DOOR.get(), Direction.SOUTH);

        // 7. Section 1 — Command Bridge (Items III.1 & III.2!)
        // Central Astral Pedestal (processor puts rotating AE2 ME Annihilation Plane)
        b.set(9, 4, cz, ModBlocks.ASTRAL_PEDESTAL.get().defaultBlockState());

        // Forward Helm Console (X=5..6, Z=8..10):
        // Item III.2: Outer-side central computer screen (X=5, Y=5, Z=9, open=true
        // facing EAST toward captain!)
        b.set(5, 4, cz, astralBlock);
        b.set(5, 5, cz, computerScreen(Direction.EAST));
        b.set(6, 4, cz - 1, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.WEST, Half.TOP));
        b.set(6, 5, cz - 1, Blocks.LEVER.defaultBlockState()
                .setValue(LeverBlock.FACE, AttachFace.FLOOR).setValue(LeverBlock.FACING, Direction.EAST)
                .setValue(LeverBlock.POWERED, true));
        b.set(6, 4, cz, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.WEST, Half.TOP));
        b.set(6, 5, cz, Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE.defaultBlockState());
        b.set(6, 4, cz + 1, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.WEST, Half.TOP));
        b.set(6, 5, cz + 1, Blocks.STONE_BUTTON.defaultBlockState()
                .setValue(ButtonBlock.FACE, AttachFace.FLOOR).setValue(ButtonBlock.FACING, Direction.EAST));

        // Item III.1: Two inner bow Glacial Prism Lamps placed FORWARD flush right
        // against the X=3 curved windshield glass (ZERO air gap!),
        // powered by 100% deeply buried Redstone Blocks directly beneath them in opaque
        // solid deck/sub-deck (Y=2..3 -> lamp Y=4)!
        for (int lz : new int[] { 7, 11 }) {
            // Solid opaque Astral casing at (3..5, 2..3, lz-1..lz+1) beneath and around
            // buried redstone at (4, 3, lz)
            b.set(4, 2, lz, astralBlock);
            b.set(3, 3, lz, astralBlock);
            b.set(5, 3, lz, astralBlock);
            b.set(4, 3, lz - 1, astralBlock);
            b.set(4, 3, lz + 1, astralBlock);
            b.set(4, 3, lz, redstoneBlock); // UP=lampOn(4,4,lz), DOWN/N/S/E/W=solid astralBlock (ZERO glass or air
                                            // contact!)
            b.set(4, 4, lz, lampOn); // Flush directly against X=3 front Memorial Riuri glass & Z=6/12 side hull
                                     // (ZERO air gap!)
        }

        // Item III.2: Port & Starboard Side Tactical Consoles with upright computer
        // screens (open=true, facing inward toward bridge!)
        for (int x : new int[] { 9, 10 }) {
            b.set(x, 4, 5, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.NORTH, Half.TOP));
            b.set(x, 4, 13, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.SOUTH, Half.TOP));
        }
        b.set(9, 5, 5, computerScreen(Direction.SOUTH));
        b.set(10, 5, 5, Blocks.LEVER.defaultBlockState()
                .setValue(LeverBlock.FACE, AttachFace.FLOOR).setValue(LeverBlock.FACING, Direction.SOUTH)
                .setValue(LeverBlock.POWERED, true));
        b.set(9, 5, 13, computerScreen(Direction.NORTH));
        b.set(10, 5, 13, Blocks.STONE_BUTTON.defaultBlockState()
                .setValue(ButtonBlock.FACE, AttachFace.FLOOR).setValue(ButtonBlock.FACING, Direction.NORTH));
        // Rear bridge dark broken lamp mounted flush against ceiling Y=10 (ZERO
        // floating lamps!)
        b.set(11, 9, cz, lampOff);

        // 8. Section 2 — Clean Symmetrical Mid-Ship Passenger Cabin (side pillars
        // removed, 3-wide flush seats!)
        // Forward-facing 3-wide passenger seats (FACING=EAST -> face WEST toward bow)
        // placed FLUSH against Z=2 & Z=16 hull walls!
        for (int sx : new int[] { 15, 17, 21, 23 }) {
            // Port 3-wide row flush against Z=2 hull wall (Z=3..5) with aisle armrest at
            // Z=6
            b.set(sx, 4, 3, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(sx, 4, 4, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(sx, 4, 5, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(sx, 4, 6, computerScreen(Direction.SOUTH));
            // Starboard 3-wide row flush against Z=16 hull wall (Z=13..15) with aisle
            // armrest at Z=12
            b.set(sx, 4, 13, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(sx, 4, 14, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(sx, 4, 15, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(sx, 4, 12, computerScreen(Direction.NORTH));
        }
        // Item 2: Starboard mid-cabin telemetry computer console placed FLUSH against
        // Z=16 hull wall at (19, 4..5, 15)!
        b.set(19, 4, 15, stairs(ModBlocks.ASTRAL_STAIRS.get(), Direction.SOUTH, Half.TOP));
        b.set(19, 5, 15, computerScreen(Direction.NORTH));

        // Item 3: Active Stardust Monolith in dead center of passenger cabin (19, 4..6,
        // 9), powered by deeply buried Redstone Block at (19, 2, 9)!
        b.set(19, 1, 9, astralBlock);
        b.set(18, 2, 9, astralBlock);
        b.set(20, 2, 9, astralBlock);
        b.set(19, 2, 8, astralBlock);
        b.set(19, 2, 10, astralBlock);
        b.set(19, 2, 9, redstoneBlock); // 100% hermetically sealed inside solid sub-deck hull!
        b.set(19, 3, 9, astralBlock); // Solid redstone conductor directly beneath Stardust Monolith
        placeMonolith(b, 19, 4, 9, ModBlocks.STARDUST_MONOLITH.get(), 1);

        // Corridor ceiling lamps powered by 100% sealed redstone blocks inside dorsal
        // spine (Y=10, enclosed by Y=11 spine & Y=10 armor)
        b.set(16, 9, cz, lampOn);
        b.set(16, 10, cz, redstoneBlock);
        b.set(19, 9, cz, lampOff);
        b.set(22, 9, cz, lampOn);
        b.set(22, 10, cz, redstoneBlock);

        // 9. Section 3 — Large Cargo Hold (Item III.4: rich stacked cargo piles along
        // walls/corners + single real chest naturally hidden inside cargo!)
        // Wall-mounted AE2 Charger at (28, 4, 3) facing SOUTH into open aisle
        Block ae2Charger = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("ae2:charger"));
        if (ae2Charger != Blocks.AIR) {
            BlockState chargerState = ae2Charger.defaultBlockState();
            chargerState = IOrientationStrategy.get(chargerState).setOrientation(chargerState, Direction.SOUTH,
                    Direction.UP);
            b.set(28, 4, 3, chargerState);
        }
        b.set(27, 4, 3, astralPillarY);
        b.set(27, 5, 3, chiseled);
        b.set(29, 4, 3, astralPillarY);
        b.set(29, 5, 3, chiseled);

        // Port-Aft Cargo Stack (X=30..33, Z=3..6): multi-tier empty barrels, empty
        // trapped chests, & decorative Astral crates
        b.set(30, 4, 3, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH));
        b.set(31, 4, 3, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        b.set(31, 5, 3, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH));
        b.set(32, 4, 3, chiseled);
        b.set(32, 5, 3, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        b.set(33, 4, 3, astralTiles);
        b.set(33, 5, 3, chiseled);
        b.set(33, 6, 3, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.WEST));
        b.set(31, 4, 4, Blocks.TRAPPED_CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));
        b.set(32, 4, 4, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.SOUTH));
        b.set(33, 4, 4, Blocks.TRAPPED_CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        b.set(33, 4, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.WEST));
        b.set(33, 5, 5, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        b.set(33, 4, 6, chiseled);

        // Starboard Cargo Stack (X=27..33, Z=12..15) — THE SINGLE REAL minecraft:chest
        // is naturally hidden among cargo at (32, 4, 14)!
        b.set(27, 4, 15, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.NORTH));
        b.set(27, 5, 15, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        b.set(28, 4, 15, Blocks.TRAPPED_CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        b.set(29, 4, 15, chiseled);
        b.set(29, 5, 15, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.NORTH));
        b.set(30, 4, 15, Blocks.TRAPPED_CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        b.set(31, 4, 15, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        b.set(31, 5, 15, chiseled);
        b.set(32, 4, 15, astralTiles);
        b.set(32, 5, 15, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.NORTH));
        b.set(33, 4, 15, chiseled);
        b.set(33, 5, 15, astralTiles);
        b.set(33, 6, 15, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.WEST));
        b.set(30, 4, 14, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.NORTH));
        b.set(31, 4, 14, Blocks.TRAPPED_CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        // THE SINGLE REAL LOOT CHEST naturally tucked inside the starboard cargo stack
        // (facing NORTH, open air above & in front!)
        b.set(32, 4, 14, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        b.set(33, 4, 14, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.WEST));
        b.set(33, 5, 14, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        b.set(33, 4, 13, Blocks.TRAPPED_CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        b.set(33, 4, 12, chiseled);

        // Aft wall cargo crate accent
        b.set(33, 4, 8, astralTiles);
        b.set(33, 4, 10, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.WEST));

        // Central Cargo Hold Islands (2 staggered pallet stacks in middle of cargo bay
        // with smooth walkable aisles all around!)
        // Island 1 (forward-port center: X=28..29, Z=7..8)
        b.set(28, 4, 7, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        b.set(28, 5, 7, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.WEST));
        b.set(29, 4, 7, Blocks.TRAPPED_CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH));
        b.set(28, 4, 8, chiseled);
        // Island 2 (mid-starboard center: X=30..31, Z=10..11)
        b.set(30, 4, 10, chiseled);
        b.set(30, 5, 10, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP));
        b.set(31, 4, 10, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.WEST));
        b.set(30, 4, 11, Blocks.TRAPPED_CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH));

        // Cargo ceiling lamps
        b.set(28, 9, cz, lampOn);
        b.set(28, 10, cz, redstoneBlock);
        b.set(31, 9, cz, lampOff);

        // 10. Sculpted Crash Battle-Damage Baseline (enhanced further by
        // LostAstralShipProcessor's 42% cracks + 3 crash craters!)
        for (int x = 19; x <= 23; x++) {
            b.set(x, 8, 16, air);
            b.set(x, 9, 15, air);
            if (x >= 20 && x <= 22) {
                b.set(x, 7, 16, air);
                b.set(x, 10, 14, air);
            }
        }
        b.set(18, 7, 16, crackedTiles);
        b.set(24, 7, 16, crackedTiles);
        b.set(20, 6, 16, crackedTiles);
        b.set(21, 6, 16, crackedTiles);
        b.set(25, 4, 0, air);
        b.set(26, 4, 0, air);
        b.set(26, 4, 1, air);

        return b;
    }

    // ==================== 4. Tree of Miracles (~85 x 75 x 85 Umbrella World Tree)
    // ====================

    private static final int TREE_SIZE_XZ = 45;
    private static final int TREE_CENTER = 22;
    private static final int TREE_LOWER_H = 38; // totalY = 0..37
    private static final int TREE_UPPER_H = 37; // totalY = 38..74 (stacked at +38 Y)

    private static double treeOuterTrunkRadius(int totalY, double angle) {
        double ripple = 0.55 * Math.sin(angle * 5.0 + totalY * 0.08) + 0.35 * Math.cos(angle * 3.0);
        if (totalY <= 15) {
            double t = (15.0 - totalY) / 12.0;
            return 8.5 + 3.0 * t * t + ripple;
        }
        if (totalY >= 43) {
            double t = (totalY - 43.0) / 8.0;
            return 8.5 + 2.4 * t * t + ripple;
        }
        double mid = Math.sin((totalY - 15.0) * Math.PI / 28.0);
        return 8.55 - 0.35 * mid + ripple;
    }

    private static void placeTreeTrunkSlice(NbtBuilder b, int localY, int totalY) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState cherryWood = Blocks.CHERRY_WOOD.defaultBlockState();

        for (int x = 11; x <= 33; x++) {
            for (int z = 11; z <= 33; z++) {
                int dx = x - TREE_CENTER;
                int dz = z - TREE_CENTER;
                int ax = Math.abs(dx);
                int az = Math.abs(dz);
                boolean insideHollow = (ax <= 5 && az <= 5) && !(ax == 5 && az == 5);
                if (insideHollow) {
                    if (totalY >= 4) {
                        b.set(x, localY, z, air);
                    }
                    continue;
                }
                double dist = Math.hypot(dx, dz);
                double angle = Math.atan2(dz, dx);
                if (dist <= treeOuterTrunkRadius(totalY, angle)) {
                    b.set(x, localY, z, cherryWood);
                }
            }
        }
    }

    /**
     * Places the rectified 2-block-wide walkable Sakura Stairs spiral staircase
     * (Item II.2):
     * <ul>
     * <li>Inverted Sakura Stairs directly underneath every ascending stair step
     * (smooth underside, ZERO jagged teeth!)</li>
     * <li>Continuous inner Sakura Crystal Fence handrail preventing falls along
     * every flight and corner landing</li>
     * <li>Explicit 4-block vertical AIR headroom clearance above every single stair
     * &amp; landing (ZERO blocking cherry wood!)</li>
     * </ul>
     */
    private static void placeTreeSpiralStaircase(NbtBuilder b, int yOffset, int segmentHeight) {
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState sakuraTiles = ModBlocks.SAKURA_TILES.get().defaultBlockState();
        BlockState crystalFence = ModBlocks.SAKURA_CRYSTAL_FENCE.get().defaultBlockState();
        BlockState chiseledGlacial = ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK.get().defaultBlockState();
        BlockState cluster = ModBlocks.SAKURA_CRYSTAL_CLUSTER.get().defaultBlockState();
        BlockState cherryWood = Blocks.CHERRY_WOOD.defaultBlockState();

        int segMin = yOffset;
        int segMax = yOffset + segmentHeight - 1;

        // Pass A: Clear generous 4-block headroom directly above every spiral step &
        // landing so NO cherry wood ever blocks climbing!
        for (int totalY = 4; totalY <= 49; totalY++) {
            int rel = totalY - 4;
            int side = (rel / 7) % 4;
            int k = rel % 7;
            int[][] stepCoords = spiralStepFootprint(side, k);
            for (int[] sc : stepCoords) {
                for (int dy = 1; dy <= 4; dy++) {
                    int clearTotalY = totalY + dy;
                    if (clearTotalY >= 50) {
                        continue; // Workshop interior above Y=49 handled separately
                    }
                    int ly = clearTotalY - yOffset;
                    if (ly >= 0 && ly < segmentHeight) {
                        b.set(sc[0], ly, sc[1], air);
                    }
                }
            }
        }

        // Pass B: Place stairs + inverted underside stairs + continuous inner crystal
        // fence handrails!
        for (int totalY = 4; totalY <= 49; totalY++) {
            int rel = totalY - 4;
            int side = (rel / 7) % 4; // 0=West(NORTH), 1=North(EAST), 2=East(SOUTH), 3=South(WEST)
            int k = rel % 7;

            int ly = totalY - yOffset;
            int lyBelow = (totalY - 1) - yOffset;
            int lyAbove = (totalY + 1) - yOffset;

            if (side == 0) {
                int z = 25 - k;
                BlockState st = stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.BOTTOM);
                BlockState stUnder = stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.TOP);
                if (ly >= 0 && ly < segmentHeight) {
                    b.set(17, ly, z, st);
                    b.set(18, ly, z, st);
                    // Inner handrail stringer at X=19
                    b.set(19, ly, z, sakuraTiles);
                }
                if (lyBelow >= 0 && lyBelow < segmentHeight && totalY > 4) {
                    // Inverted stairs directly underneath for smooth non-jagged underside!
                    b.set(17, lyBelow, z, stUnder);
                    b.set(18, lyBelow, z, stUnder);
                    if (k > 0) {
                        b.set(19, lyBelow, z, stUnder);
                    }
                }
                if (lyAbove >= 0 && lyAbove < segmentHeight && totalY < 49) {
                    b.set(19, lyAbove, z, crystalFence);
                }
                // NW corner landing at k == 6
                if (k == 6) {
                    if (ly >= 0 && ly < segmentHeight) {
                        b.set(17, ly, 18, sakuraTiles);
                        b.set(18, ly, 18, sakuraTiles);
                        b.set(18, ly, 17, sakuraTiles);
                        b.set(19, ly, 19, sakuraTiles);
                    }
                    if (lyAbove >= 0 && lyAbove < segmentHeight) {
                        b.set(19, lyAbove, 19, crystalFence);
                    }
                }
            } else if (side == 1) {
                int x = 19 + k;
                BlockState st = stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.EAST, Half.BOTTOM);
                BlockState stUnder = stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.WEST, Half.TOP);
                if (ly >= 0 && ly < segmentHeight) {
                    b.set(x, ly, 17, st);
                    b.set(x, ly, 18, st);
                    b.set(x, ly, 19, sakuraTiles);
                }
                if (lyBelow >= 0 && lyBelow < segmentHeight) {
                    b.set(x, lyBelow, 17, stUnder);
                    b.set(x, lyBelow, 18, stUnder);
                    if (k > 0) {
                        b.set(x, lyBelow, 19, stUnder);
                    }
                }
                if (lyAbove >= 0 && lyAbove < segmentHeight && totalY < 49) {
                    b.set(x, lyAbove, 19, crystalFence);
                }
                // NE corner landing at k == 6
                if (k == 6) {
                    if (ly >= 0 && ly < segmentHeight) {
                        b.set(26, ly, 17, sakuraTiles);
                        b.set(26, ly, 18, sakuraTiles);
                        b.set(27, ly, 18, sakuraTiles);
                        b.set(25, ly, 19, sakuraTiles);
                    }
                    if (lyAbove >= 0 && lyAbove < segmentHeight) {
                        b.set(25, lyAbove, 19, crystalFence);
                    }
                }
            } else if (side == 2) {
                int z = 19 + k;
                BlockState st = stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.BOTTOM);
                BlockState stUnder = stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.TOP);
                if (ly >= 0 && ly < segmentHeight) {
                    b.set(26, ly, z, st);
                    b.set(27, ly, z, st);
                    if (totalY < 49) {
                        b.set(25, ly, z, sakuraTiles);
                    }
                }
                if (lyBelow >= 0 && lyBelow < segmentHeight) {
                    b.set(26, lyBelow, z, stUnder);
                    b.set(27, lyBelow, z, stUnder);
                    if (k > 0 && totalY < 49) {
                        b.set(25, lyBelow, z, stUnder);
                    }
                }
                if (lyAbove >= 0 && lyAbove < segmentHeight && totalY < 48) {
                    b.set(25, lyAbove, z, crystalFence);
                }
                // SE corner landing at k == 6
                if (k == 6 && totalY < 49) {
                    if (ly >= 0 && ly < segmentHeight) {
                        b.set(26, ly, 26, sakuraTiles);
                        b.set(27, ly, 26, sakuraTiles);
                        b.set(26, ly, 27, sakuraTiles);
                        b.set(25, ly, 25, sakuraTiles);
                    }
                    if (lyAbove >= 0 && lyAbove < segmentHeight) {
                        b.set(25, lyAbove, 25, crystalFence);
                    }
                }
            } else {
                int x = 25 - k;
                BlockState st = stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.WEST, Half.BOTTOM);
                BlockState stUnder = stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.EAST, Half.TOP);
                if (ly >= 0 && ly < segmentHeight) {
                    b.set(x, ly, 26, st);
                    b.set(x, ly, 27, st);
                    b.set(x, ly, 25, sakuraTiles);
                }
                if (lyBelow >= 0 && lyBelow < segmentHeight) {
                    b.set(x, lyBelow, 26, stUnder);
                    b.set(x, lyBelow, 27, stUnder);
                    if (k > 0) {
                        b.set(x, lyBelow, 25, stUnder);
                    }
                }
                if (lyAbove >= 0 && lyAbove < segmentHeight && totalY < 49) {
                    b.set(x, lyAbove, 25, crystalFence);
                }
                // SW corner landing at k == 6
                if (k == 6) {
                    if (ly >= 0 && ly < segmentHeight) {
                        b.set(17, ly, 26, sakuraTiles);
                        b.set(18, ly, 26, sakuraTiles);
                        b.set(18, ly, 27, sakuraTiles);
                        b.set(19, ly, 25, sakuraTiles);
                    }
                    if (lyAbove >= 0 && lyAbove < segmentHeight) {
                        b.set(19, lyAbove, 25, crystalFence);
                    }
                }
            }
        }

        // Glowing Wall Alcoves every 4 blocks of height (brightening the entire trunk
        // climb!)
        for (int totalY = 7; totalY <= 45; totalY += 4) {
            if (totalY < segMin || totalY > segMax) {
                continue;
            }
            int ly = totalY - yOffset;
            int idx = (totalY - 7) / 4;
            boolean useGlacial = (idx % 2 == 0);
            int wall = idx % 4;
            switch (wall) {
                case 0 -> {
                    b.set(15, ly, TREE_CENTER, cherryWood);
                    b.set(16, ly, TREE_CENTER, useGlacial ? chiseledGlacial
                            : cluster.setValue(AmethystClusterBlock.FACING, Direction.EAST));
                }
                case 1 -> {
                    b.set(TREE_CENTER, ly, 15, cherryWood);
                    b.set(TREE_CENTER, ly, 16, useGlacial ? chiseledGlacial
                            : cluster.setValue(AmethystClusterBlock.FACING, Direction.SOUTH));
                }
                case 2 -> {
                    b.set(29, ly, TREE_CENTER, cherryWood);
                    b.set(28, ly, TREE_CENTER, useGlacial ? chiseledGlacial
                            : cluster.setValue(AmethystClusterBlock.FACING, Direction.WEST));
                }
                default -> {
                    if (totalY >= 12) {
                        b.set(TREE_CENTER, ly, 29, cherryWood);
                        b.set(TREE_CENTER, ly, 28, useGlacial ? chiseledGlacial
                                : cluster.setValue(AmethystClusterBlock.FACING, Direction.NORTH));
                    }
                }
            }
        }
    }

    private static int[][] spiralStepFootprint(int side, int k) {
        return switch (side) {
            case 0 -> k == 6 ? new int[][] { { 17, 19 }, { 18, 19 }, { 17, 18 }, { 18, 18 }, { 18, 17 } }
                    : new int[][] { { 17, 25 - k }, { 18, 25 - k } };
            case 1 -> k == 6 ? new int[][] { { 25, 17 }, { 25, 18 }, { 26, 17 }, { 26, 18 }, { 27, 18 } }
                    : new int[][] { { 19 + k, 17 }, { 19 + k, 18 } };
            case 2 -> k == 6 ? new int[][] { { 26, 25 }, { 27, 25 }, { 26, 26 }, { 27, 26 }, { 26, 27 } }
                    : new int[][] { { 26, 19 + k }, { 27, 19 + k } };
            default -> k == 6 ? new int[][] { { 19, 26 }, { 19, 27 }, { 17, 26 }, { 18, 26 }, { 18, 27 } }
                    : new int[][] { { 25 - k, 26 }, { 25 - k, 27 } };
        };
    }

    // ---- 4A. Tree of Miracles LOWER Segment (45 x 38 x 45, totalY = 0..37) ----

    private static NbtBuilder buildTreeOfMiraclesLower() {
        NbtBuilder b = new NbtBuilder(TREE_SIZE_XZ, TREE_LOWER_H, TREE_SIZE_XZ);

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState endStone = Blocks.END_STONE.defaultBlockState();
        BlockState moss = Blocks.MOSS_BLOCK.defaultBlockState();
        BlockState mossCarpet = Blocks.MOSS_CARPET.defaultBlockState();
        BlockState shroomlight = Blocks.SHROOMLIGHT.defaultBlockState();
        BlockState pinkPetals = Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, 3);
        BlockState cherryWood = Blocks.CHERRY_WOOD.defaultBlockState();
        BlockState cherryLeaves = Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockState sakuraTiles = ModBlocks.SAKURA_TILES.get().defaultBlockState();
        BlockState chiseledGlacial = ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK.get().defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState caveVineTip = Blocks.CAVE_VINES.defaultBlockState().setValue(CaveVines.BERRIES, true);
        BlockState lanternStand = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);

        // 1. Subterranean Pad (Y=0..2) + Organic Moss Meadow (Y=3) + Pink Petals &
        // Scattered Ground Lights (Item II.3!)
        for (int x = 0; x < TREE_SIZE_XZ; x++) {
            for (int z = 0; z < TREE_SIZE_XZ; z++) {
                double dx = x - TREE_CENTER;
                double dz = z - TREE_CENTER;
                double dist = Math.hypot(dx, dz);
                double angle = Math.atan2(dz, dx);
                double meadowR = 18.2 + 1.8 * Math.sin(angle * 3.0) + 1.1 * Math.cos(angle * 5.0);

                if (dist <= meadowR - 0.8) {
                    for (int y = 0; y <= 2; y++) {
                        b.set(x, y, z, dist <= 8.5 ? cherryWood : endStone);
                    }
                }
                if (dist <= meadowR) {
                    // Scatter recessed glowing Shroomlight / Chiseled Glacial ground lights beneath
                    // Moss Carpet across the meadow!
                    boolean groundLight = dist >= 10.5 && dist <= meadowR - 1.5
                            && ((x % 5 == 2 && z % 5 == 2) || (x % 7 == 0 && z % 7 == 3));
                    if (groundLight) {
                        b.set(x, 3, z, ((x + z) % 2 == 0) ? shroomlight : chiseledGlacial);
                        b.set(x, 4, z, mossCarpet);
                    } else {
                        b.set(x, 3, z, moss);
                        if (dist >= 10.5 && dist <= meadowR - 0.6 && ((x * 13 + z * 7) % 3 != 0)) {
                            b.set(x, 4, z, pinkPetals);
                        }
                    }
                }
            }
        }
        // Decorative Sakura Tiles stepping trail approaching South entrance + warm
        // ground lanterns
        for (int z = 31; z <= 39; z++) {
            for (int x = TREE_CENTER - 1; x <= TREE_CENTER + 1; x++) {
                if ((x == TREE_CENTER) || (z % 2 == 0)) {
                    b.set(x, 3, z, (z == 34 || z == 38) && x == TREE_CENTER ? chiseledGlacial : sakuraTiles);
                    b.set(x, 4, z, air);
                }
            }
        }

        // 2. Massive Hollow Cherry Wood Trunk (Y=3..37)
        for (int y = 3; y < TREE_LOWER_H; y++) {
            placeTreeTrunkSlice(b, y, y);
        }

        // 3. Nine Giant Sprawling Arched Buttress Roots + Warm Root Lanterns (Item
        // II.3!)
        double[] rootAnglesDeg = { 0, 42, 72, 108, 138, 180, 225, 270, 315 };
        for (int rIdx = 0; rIdx < rootAnglesDeg.length; rIdx++) {
            double rad = Math.toRadians(rootAnglesDeg[rIdx]);
            double cos = Math.cos(rad);
            double sin = Math.sin(rad);
            double rootLen = 17.5 + (rIdx % 2) * 1.8;

            for (double s = 0.0; s <= 1.0; s += 0.03) {
                double dist = 7.2 + s * (rootLen - 7.2);
                double sway = Math.sin(s * Math.PI * 1.5 + rIdx) * 1.1;
                double cx = TREE_CENTER + cos * dist - sin * sway;
                double cz = TREE_CENTER + sin * dist + cos * sway;
                double cy = 3.0 + Math.pow(1.0 - s, 1.75) * 11.5 + Math.sin(s * Math.PI) * 1.6;
                double thickness = 2.0 - s * 1.05;

                int x0 = (int) Math.floor(cx - thickness);
                int x1 = (int) Math.ceil(cx + thickness);
                int y0 = Math.max(1, (int) Math.floor(cy - thickness * 0.8));
                int y1 = Math.min(TREE_LOWER_H - 1, (int) Math.ceil(cy + thickness * 0.8));
                int z0 = (int) Math.floor(cz - thickness);
                int z1 = (int) Math.ceil(cz + thickness);

                for (int x = x0; x <= x1; x++) {
                    for (int y = y0; y <= y1; y++) {
                        for (int z = z0; z <= z1; z++) {
                            if (x < 0 || x >= TREE_SIZE_XZ || z < 0 || z >= TREE_SIZE_XZ)
                                continue;
                            if (Math.abs(x - TREE_CENTER) <= 5 && Math.abs(z - TREE_CENTER) <= 5)
                                continue;
                            double d3 = Math.sqrt(
                                    (x - cx) * (x - cx) + ((y - cy) * 1.15) * ((y - cy) * 1.15) + (z - cz) * (z - cz));
                            if (d3 <= thickness) {
                                b.set(x, y, z, cherryWood);
                            }
                        }
                    }
                }
            }
            // Place a warm standing lantern perched gently near the tip of every buttress
            // root to brightly illuminate the ground!
            int lx = (int) Math.round(TREE_CENTER + cos * (rootLen - 2.0));
            int lz = (int) Math.round(TREE_CENTER + sin * (rootLen - 2.0));
            if (lx >= 1 && lx < TREE_SIZE_XZ - 1 && lz >= 1 && lz < TREE_SIZE_XZ - 1) {
                int topY = findHighestSolidY(b, lx, lz, 3, 9);
                if (topY >= 3 && topY + 1 < TREE_LOWER_H) {
                    b.set(lx, topY + 1, lz, lanternStand);
                }
            }
        }

        // 4. Grand South Arched Trunk Entrance
        for (int z = 27; z <= 35; z++) {
            for (int x = 20; x <= 24; x++) {
                int ax = Math.abs(x - TREE_CENTER);
                int archTop = (ax == 0) ? 10 : (ax == 1 ? 9 : 7);
                for (int y = 4; y <= archTop; y++) {
                    b.set(x, y, z, air);
                }
            }
        }
        b.set(19, 6, 31, chiseledGlacial);
        b.set(25, 6, 31, chiseledGlacial);
        b.set(19, 4, 34, sakuraTiles);
        b.set(19, 5, 34, lanternStand);
        b.set(25, 4, 34, sakuraTiles);
        b.set(25, 5, 34, lanternStand);
        b.set(21, 9, 31, caveVineTip);
        b.set(23, 9, 31, caveVineTip);

        // 5. Heart Spring Pool + Center Moss Plinth + Active Sakura Monolith (radius
        // 32)
        for (int x = TREE_CENTER - 3; x <= TREE_CENTER + 3; x++) {
            for (int z = TREE_CENTER - 3; z <= TREE_CENTER + 3; z++) {
                double d = Math.hypot(x - TREE_CENTER, z - TREE_CENTER);
                if (d <= 3.4) {
                    b.set(x, 2, z, (Math.abs(x - TREE_CENTER) == 2 && Math.abs(z - TREE_CENTER) == 2) ? chiseledGlacial
                            : moss);
                    b.set(x, 3, z, water);
                }
            }
        }
        b.set(TREE_CENTER, 2, TREE_CENTER, Blocks.REDSTONE_BLOCK.defaultBlockState());
        b.set(TREE_CENTER, 3, TREE_CENTER, moss);
        placeMonolith(b, TREE_CENTER, 4, TREE_CENTER, ModBlocks.SAKURA_MONOLITH.get(), 2);

        // 6. Rectified Spiral Staircase with Inverted Undersides & Inner Handrails
        // (Lower portion Y=4..37)
        placeTreeSpiralStaircase(b, 0, TREE_LOWER_H);

        // 7. Decorative Mid-Trunk Blossom Boughs with hidden Shroomlight glow & hanging
        // glow-berries!
        int[][] midBoughs = {
                { 11, 29, 17, 4 },
                { 33, 32, 27, 4 },
                { 25, 27, 11, 3 },
                { 17, 34, 33, 4 }
        };
        for (int[] mb : midBoughs) {
            int bx = mb[0], by = mb[1], bz = mb[2], br = mb[3];
            for (int s = 0; s <= 6; s++) {
                double t = s / 6.0;
                int wx = (int) Math.round(TREE_CENTER + (bx - TREE_CENTER) * t);
                int wz = (int) Math.round(TREE_CENTER + (bz - TREE_CENTER) * t);
                int wy = by - 2 + (int) Math.round(t * 2.0);
                if (Math.hypot(wx - TREE_CENTER, wz - TREE_CENTER) >= 7.5 && wy >= 10 && wy < TREE_LOWER_H) {
                    b.set(wx, wy, wz, cherryWood);
                }
            }
            for (int dx = -br; dx <= br; dx++) {
                for (int dy = -2; dy <= 2; dy++) {
                    for (int dz = -br; dz <= br; dz++) {
                        double ell = (dx * dx) / (double) (br * br) + (dy * dy) / 5.0 + (dz * dz) / (double) (br * br);
                        int lx = bx + dx, ly = by + dy, lz = bz + dz;
                        if (ell <= 1.05 && lx >= 0 && lx < TREE_SIZE_XZ && lz >= 0 && lz < TREE_SIZE_XZ
                                && ly >= 10 && ly < TREE_LOWER_H && b.get(lx, ly, lz) == null) {
                            b.set(lx, ly, lz, cherryLeaves);
                        }
                    }
                }
            }
            b.set(bx, by, bz, shroomlight); // Warm hidden glow inside every mid-trunk blossom cluster!
            if (by - 3 >= 8) {
                b.set(bx, by - 3, bz, caveVineTip);
            }
        }

        return b;
    }

    // ---- 4B. Tree of Miracles UPPER Core Segment (45 x 37 x 45, totalY = 38..74)
    // ----

    private static NbtBuilder buildTreeOfMiraclesUpper() {
        NbtBuilder b = new NbtBuilder(TREE_SIZE_XZ, TREE_UPPER_H, TREE_SIZE_XZ);

        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState cherryWood = Blocks.CHERRY_WOOD.defaultBlockState();
        BlockState cherryPlanks = Blocks.CHERRY_PLANKS.defaultBlockState();
        BlockState cherryLeaves = Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockState shroomlight = Blocks.SHROOMLIGHT.defaultBlockState();
        BlockState sakuraBlock = protectedState(ModBlocks.SAKURA_BLOCK.get());
        BlockState galvanizedSakura = protectedState(ModBlocks.GALVANIZED_SAKURA_BLOCK.get());
        BlockState sakuraTiles = ModBlocks.SAKURA_TILES.get().defaultBlockState();
        BlockState sakuraSlabBot = ModBlocks.SAKURA_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE,
                SlabType.BOTTOM);
        BlockState crystalFence = ModBlocks.SAKURA_CRYSTAL_FENCE.get().defaultBlockState();
        BlockState crystalClusterUp = ModBlocks.SAKURA_CRYSTAL_CLUSTER.get().defaultBlockState()
                .setValue(AmethystClusterBlock.FACING, Direction.UP);
        BlockState chiseledGlacial = ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK.get().defaultBlockState();
        BlockState sporeBlossom = Blocks.SPORE_BLOSSOM.defaultBlockState();
        BlockState caveVinePlant = Blocks.CAVE_VINES_PLANT.defaultBlockState().setValue(CaveVines.BERRIES, true);
        BlockState caveVineTip = Blocks.CAVE_VINES.defaultBlockState().setValue(CaveVines.BERRIES, true);
        BlockState lanternStand = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false);
        BlockState lanternHang = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);

        // 1. Seamless Hollow Trunk Continuation (localY=0..11, totalY=38..49)
        for (int ly = 0; ly <= 11; ly++) {
            placeTreeTrunkSlice(b, ly, TREE_LOWER_H + ly);
        }

        // 2. Massive Branching Crown Limbs reaching smoothly out to join the 8 Umbrella
        // Canopy Wings!
        // Item II.2c: STRICTLY keep limbs outside the hollow spiral staircase shaft (ax
        // <= 5 && az <= 5) below localY=12!
        for (int bIdx = 0; bIdx < 8; bIdx++) {
            double rad = Math.toRadians(bIdx * 45.0);
            double cos = Math.cos(rad);
            double sin = Math.sin(rad);
            double startY = 10.5 + (bIdx % 2) * 1.5;
            double endY = 21.0 + (bIdx % 3) * 1.8;
            double reach = 20.5;

            for (double s = 0.0; s <= 1.0; s += 0.03) {
                double dist = 8.2 + s * (reach - 8.2); // Starts outside inner hollow shaft!
                double sway = Math.sin(s * Math.PI * 1.3 + bIdx) * 1.1;
                double cx = TREE_CENTER + cos * dist - sin * sway;
                double cz = TREE_CENTER + sin * dist + cos * sway;
                double cy = startY + (endY - startY) * Math.pow(s, 0.85) + Math.sin(s * Math.PI) * 1.2;
                double thick = 1.85 - s * 0.65;

                int x0 = Math.max(0, (int) Math.floor(cx - thick));
                int x1 = Math.min(TREE_SIZE_XZ - 1, (int) Math.ceil(cx + thick));
                int y0 = Math.max(8, (int) Math.floor(cy - thick));
                int y1 = Math.min(TREE_UPPER_H - 3, (int) Math.ceil(cy + thick));
                int z0 = Math.max(0, (int) Math.floor(cz - thick));
                int z1 = Math.min(TREE_SIZE_XZ - 1, (int) Math.ceil(cz + thick));

                for (int x = x0; x <= x1; x++) {
                    for (int y = y0; y <= y1; y++) {
                        for (int z = z0; z <= z1; z++) {
                            if (y <= 12 && Math.abs(x - TREE_CENTER) <= 6 && Math.abs(z - TREE_CENTER) <= 6) {
                                continue; // NEVER intrude into hollow staircase shaft!
                            }
                            double d3 = Math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy) + (z - cz) * (z - cz));
                            if (d3 <= thick) {
                                b.set(x, y, z, cherryWood);
                            }
                        }
                    }
                }
            }
        }

        // 3. Central Billowing Canopy Core (localY=8..36 -> total height 75!) + Hidden
        // Canopy Glow Lights (Item II.3!)
        double[][] leafClouds = {
                { 22, 26, 22, 16.5, 10.2, 16.5 },
                { 36, 19, 22, 9.2, 7.2, 10.0 },
                { 8, 19, 22, 9.2, 7.2, 10.0 },
                { 22, 19, 36, 10.0, 7.2, 9.2 },
                { 22, 19, 8, 10.0, 7.2, 9.2 },
                { 33, 21, 33, 9.8, 7.5, 9.8 },
                { 11, 21, 33, 9.8, 7.5, 9.8 },
                { 33, 21, 11, 9.8, 7.5, 9.8 },
                { 11, 21, 11, 9.8, 7.5, 9.8 },
                { 29, 29, 22, 9.0, 6.5, 9.0 },
                { 15, 29, 22, 9.0, 6.5, 9.0 },
                { 22, 29, 29, 9.0, 6.5, 9.0 },
                { 22, 29, 15, 9.0, 6.5, 9.0 }
        };

        for (int y = 8; y < TREE_UPPER_H; y++) {
            for (int x = 0; x < TREE_SIZE_XZ; x++) {
                for (int z = 0; z < TREE_SIZE_XZ; z++) {
                    if (y <= 11 && Math.abs(x - TREE_CENTER) <= 7 && Math.abs(z - TREE_CENTER) <= 7) {
                        continue;
                    }
                    boolean insideLeaf = false;
                    for (double[] c : leafClouds) {
                        double dx = (x - c[0]) / c[3];
                        double dy = (y - c[1]) / c[4];
                        double dz = (z - c[2]) / c[5];
                        double angle = Math.atan2(dz, dx);
                        double fluff = 0.08 * Math.sin(angle * 5.0 + y * 0.45) + 0.05 * Math.cos((x - z) * 0.35);
                        if (dx * dx + dy * dy + dz * dz <= 1.0 + fluff) {
                            insideLeaf = true;
                            break;
                        }
                    }
                    if (insideLeaf && b.get(x, y, z) == null) {
                        // Embed hidden warm Shroomlight / Chiseled Glacial glow pockets throughout the
                        // outer canopy!
                        boolean glowNode = ((x * 7 + y * 13 + z * 11) % 109 == 0) && y >= 13 && y <= 34;
                        b.set(x, y, z, glowNode ? (((x + z) % 2 == 0) ? shroomlight : chiseledGlacial) : cherryLeaves);
                    }
                }
            }
        }

        // 4. Hanging Spore Blossoms, Glowing Cave Vines & Hanging Lanterns beneath the
        // central canopy (Item II.3!)
        int[][] sporeCoords = {
                { 8, 16 }, { 10, 29 }, { 15, 8 }, { 28, 8 }, { 34, 15 }, { 36, 28 },
                { 14, 35 }, { 29, 36 }, { 6, 22 }, { 22, 6 }, { 22, 38 }, { 12, 13 },
                { 32, 13 }, { 12, 31 }, { 32, 31 }, { 18, 10 }, { 26, 34 }
        };
        for (int[] sc : sporeCoords) {
            int leafY = findLowestLeafY(b, sc[0], sc[1], 9, 20);
            if (leafY >= 10) {
                b.set(sc[0], leafY - 1, sc[1], sporeBlossom);
            }
        }
        int[][] vineCoords = {
                { 5, 20, 4 }, { 7, 26, 5 }, { 10, 10, 4 }, { 13, 36, 5 }, { 17, 6, 4 },
                { 20, 39, 5 }, { 25, 5, 4 }, { 29, 38, 6 }, { 33, 10, 4 }, { 36, 16, 5 },
                { 38, 25, 4 }, { 34, 33, 5 }, { 9, 33, 4 }, { 15, 11, 3 }, { 28, 11, 4 },
                { 11, 21, 5 }, { 31, 29, 4 }, { 22, 8, 5 }, { 23, 35, 4 }, { 6, 15, 3 },
                { 38, 19, 3 }, { 16, 38, 4 }, { 27, 7, 3 }, { 35, 30, 4 }
        };
        for (int[] vc : vineCoords) {
            int leafY = findLowestLeafY(b, vc[0], vc[1], 9, 22);
            if (leafY >= 10) {
                for (int i = 1; i <= vc[2] && leafY - i >= 2; i++) {
                    b.set(vc[0], leafY - i, vc[1], (i == vc[2]) ? caveVineTip : caveVinePlant);
                }
            }
        }
        // Warm hanging lanterns tucked beneath outer canopy edges for vibrant End-night
        // visibility
        int[][] canopyLanterns = {
                { 8, 22 }, { 36, 14 }, { 22, 8 }, { 22, 36 },
                { 12, 12 }, { 32, 12 }, { 12, 32 }, { 32, 32 }
        };
        for (int[] cl : canopyLanterns) {
            int leafY = findLowestLeafY(b, cl[0], cl[1], 9, 22);
            if (leafY >= 10) {
                b.set(cl[0], leafY, cl[1], cherryWood);
                b.set(cl[0], leafY - 1, cl[1], lanternHang);
            }
        }

        // 5. Spiral Staircase Upper Continuation (localY=0..11, inverted undersides +
        // inner railings + clear headroom!)
        placeTreeSpiralStaircase(b, TREE_LOWER_H, TREE_UPPER_H);

        // 6. Spacious Canopy Secret Workshop (X=15..29, Z=15..29, floor localY=11, air
        // localY=12..18, roof localY=19)
        // Item II.5: ALL interior useless Riuri panes facing leaves/cherry wood are
        // replaced directly with solid CHERRY_PLANKS!
        b.fill(15, 12, 15, 29, 18, 29, air);
        for (int x = 14; x <= 30; x++) {
            for (int z = 14; z <= 30; z++) {
                boolean outer = (x == 14 || x == 30 || z == 14 || z == 30);
                if (!outer) {
                    boolean border = (x == 15 || x == 29 || z == 15 || z == 29);
                    b.set(x, 11, z, border ? sakuraBlock : cherryPlanks);
                    boolean rib = (x == 15 || x == 29 || z == 15 || z == 29 || x == TREE_CENTER || z == TREE_CENTER);
                    b.set(x, 19, z, rib ? cherryWood : cherryPlanks);
                } else {
                    b.set(x, 11, z, cherryWood);
                    boolean corner = (x == 14 || x == 30) && (z == 14 || z == 30);
                    for (int y = 12; y <= 18; y++) {
                        if (corner || y == 12 || y == 18 || x == TREE_CENTER || z == TREE_CENTER) {
                            b.set(x, y, z, cherryWood);
                        } else {
                            // Solid cozy Cherry Planks everywhere (ZERO waste Riuri glass facing
                            // leaves/wood!)
                            b.set(x, y, z, cherryPlanks);
                        }
                    }
                }
            }
        }

        // Machine pad highlight (shifted 2 blocks WEST so Polymerizer has 2 full blocks
        // of air separating it from stairwell fence!)
        for (int x = 18; x <= 22; x++) {
            for (int z = 16; z <= 18; z++) {
                b.set(x, 11, z, sakuraTiles);
            }
        }

        // Item II.2d: Generous tall-ceiling stairwell exit (4+ blocks clear air
        // headroom — ZERO head-bonking on cherry planks!)
        // Cut open workshop floor over ALL ascending East steps (X=26..27, Z=17..21)
        // AND NE corner approach (X=24..25, Z=17..18)!
        for (int z = 17; z <= 21; z++) {
            b.set(26, 11, z, air);
            b.set(27, 11, z, air);
        }
        b.set(25, 11, 17, air);
        b.set(25, 11, 18, air);
        b.set(26, 11, 22, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
        b.set(27, 11, 22, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
        // Inverted stair underside directly below the final landing step!
        b.set(26, 10, 22, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.TOP));
        b.set(27, 10, 22, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.TOP));
        b.set(26, 11, 23, sakuraTiles);
        b.set(27, 11, 23, sakuraTiles);

        // Safety Sakura Crystal Fence railing cleanly guarding the entire stairwell
        // cutout (West X=24..25, North Z=16, East X=28)!
        for (int z = 17; z <= 22; z++) {
            b.set(25, 12, z, crystalFence);
            b.set(28, 12, z, crystalFence);
        }
        // Keep floor under X=25, Z=19..22 solid so fence sits cleanly on floor; step
        // fence west around Z=17..18 opening!
        b.set(25, 12, 17, air);
        b.set(25, 12, 18, air);
        b.set(24, 12, 17, crystalFence);
        b.set(24, 12, 18, crystalFence);
        b.set(24, 12, 19, crystalFence);
        b.set(24, 12, 16, crystalFence);
        b.set(25, 12, 16, crystalFence);
        b.set(26, 12, 16, crystalFence);
        b.set(27, 12, 16, crystalFence);
        b.set(28, 12, 16, crystalFence);

        // Bright workshop ceiling lighting + hanging lanterns
        for (int[] lg : new int[][] { { 18, 18 }, { 26, 18 }, { 18, 26 }, { 26, 26 }, { 22, 22 } }) {
            b.set(lg[0], 19, lg[1], chiseledGlacial);
            b.set(lg[0], 18, lg[1], lanternHang);
        }

        // Core Machine Array shifted 2 blocks LEFT (X=19..21, Z=17) — ZERO fence
        // connection to Polymerizer!
        b.set(20, 12, 17, ModBlocks.SAKURA_GENERATOR.get().defaultBlockState().setValue(SakuraMachineBlock.FACING,
                Direction.SOUTH));
        b.set(20, 13, 17, ModBlocks.ASTRAL_PEDESTAL.get().defaultBlockState());
        b.set(19, 12, 17, ModBlocks.SAKURA_REFLUENTOR.get().defaultBlockState().setValue(SakuraMachineBlock.FACING,
                Direction.SOUTH));
        b.set(21, 12, 17, ModBlocks.SAKURA_POLYMERIZER.get().defaultBlockState().setValue(SakuraMachineBlock.FACING,
                Direction.SOUTH));

        Block cableBus = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("ae2:cable_bus"));
        if (cableBus != Blocks.AIR) {
            b.set(19, 12, 16, cableBus.defaultBlockState());
            b.set(20, 12, 16, cableBus.defaultBlockState());
            b.set(21, 12, 16, cableBus.defaultBlockState());
        }
        for (int x = 18; x <= 22; x++) {
            b.set(x, 12, 15, (x == 18 || x == 22) ? galvanizedSakura : sakuraTiles);
            b.set(x, 13, 15, (x == 20) ? chiseledGlacial : sakuraTiles);
            b.set(x, 14, 15, (x == 18 || x == 22) ? galvanizedSakura : sakuraSlabBot);
        }

        // Archive & Supply Corner (West, X=15..16, Z=19..27) — STRICTLY ZERO BEDS!
        for (int z = 19; z <= 26; z++) {
            if (z == 22)
                continue;
            b.set(15, 12, z, Blocks.BOOKSHELF.defaultBlockState());
            b.set(15, 13, z, Blocks.BOOKSHELF.defaultBlockState());
            if (z == 20 || z == 25) {
                b.set(15, 14, z, lanternStand);
            }
        }
        b.set(15, 12, 22, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        b.set(15, 12, 27, Blocks.CRAFTING_TABLE.defaultBlockState());
        b.set(16, 12, 27, Blocks.BOOKSHELF.defaultBlockState());
        b.set(16, 13, 27, Blocks.POTTED_CHERRY_SAPLING.defaultBlockState());
        for (int x = 19; x <= 23; x++) {
            b.set(x, 12, 28, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.TOP));
        }
        b.set(21, 13, 28, lanternStand);
        b.set(19, 13, 28, Blocks.POTTED_CHERRY_SAPLING.defaultBlockState());

        // 7. Protruding East Openwork Viewing Balcony (Item II.4: 100% closed
        // orthogonal fence perimeter — ZERO corner gaps!)
        b.fill(30, 12, 19, 43, 16, 25, air);
        b.fill(31, 12, 18, 43, 16, 26, air);
        for (int y = 12; y <= 16; y++) {
            b.set(30, y, 18, cherryWood);
            b.set(30, y, 26, cherryWood);
        }
        for (int z = 19; z <= 25; z++) {
            b.set(30, 16, z, cherryWood);
        }
        b.set(30, 15, 19, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.NORTH, Half.TOP));
        b.set(30, 15, 25, stairs(ModBlocks.SAKURA_STAIRS.get(), Direction.SOUTH, Half.TOP));

        // Balcony deck (X=31..40, Z=18..26) + curved overlook prow (X=41, Z=20..24)
        for (int x = 31; x <= 40; x++) {
            for (int z = 18; z <= 26; z++) {
                boolean rim = (x == 40 || z == 18 || z == 26);
                boolean lanternPos = (x == 35 || x == 40) && (z == 18 || z == 26);
                b.set(x, 11, z, lanternPos ? chiseledGlacial : (rim ? sakuraTiles : cherryPlanks));
                if ((x == 33 || x == 37) && (z == 19 || z == 25)) {
                    b.set(x, 10, z, cherryWood);
                    b.set(x - 1, 9, z, cherryWood);
                }
            }
        }
        for (int z = 20; z <= 24; z++) {
            b.set(41, 11, z, (z == TREE_CENTER) ? chiseledGlacial : sakuraTiles);
        }

        // Completely sealed orthogonal Sakura Crystal Fence balustrade around ENTIRE
        // balcony (including the 2 corner fill posts at (40,12,20) & (40,12,24)!)
        for (int x = 31; x <= 40; x++) {
            b.set(x, 12, 18, crystalFence);
            b.set(x, 12, 26, crystalFence);
        }
        b.set(40, 12, 19, crystalFence);
        b.set(40, 12, 20, crystalFence); // Item II.4: closes NE diagonal corner gap orthogonally!
        b.set(40, 12, 24, crystalFence); // Item II.4: closes SE diagonal corner gap orthogonally!
        b.set(40, 12, 25, crystalFence);
        for (int z = 20; z <= 24; z++) {
            b.set(41, 12, z, crystalFence);
        }
        b.set(40, 13, 18, crystalClusterUp);
        b.set(40, 13, 26, crystalClusterUp);
        for (int[] bv : new int[][] { { 34, 18 }, { 38, 18 }, { 34, 26 }, { 38, 26 }, { 41, 22 } }) {
            b.set(bv[0], 10, bv[1], caveVinePlant);
            b.set(bv[0], 9, bv[1], caveVinePlant);
            b.set(bv[0], 8, bv[1], caveVineTip);
        }

        return b;
    }

    /**
     * Builds one of the 8 modular umbrella canopy expansion wings
     * ({@code N/S/E/W/NE/NW/SE/SW})
     * attached around the upper crown of the 75-block Tree of Miracles, expanding
     * total canopy span to ~85x85!
     * Strictly uses sparse placement (ZERO AIR written) so neighboring wings
     * overlap seamlessly.
     */
    private static NbtBuilder buildTreeCanopyWing(String dir) {
        BlockState cherryWood = Blocks.CHERRY_WOOD.defaultBlockState();
        BlockState cherryLeaves = Blocks.CHERRY_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockState shroomlight = Blocks.SHROOMLIGHT.defaultBlockState();
        BlockState chiseledGlacial = ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK.get().defaultBlockState();
        BlockState sporeBlossom = Blocks.SPORE_BLOSSOM.defaultBlockState();
        BlockState caveVinePlant = Blocks.CAVE_VINES_PLANT.defaultBlockState().setValue(CaveVines.BERRIES, true);
        BlockState caveVineTip = Blocks.CAVE_VINES.defaultBlockState().setValue(CaveVines.BERRIES, true);
        BlockState lanternHang = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);

        // Unified-space origin (ox, oy, oz), template dimensions (sx, sy, sz), and
        // outward direction unit vector (dx, dz)
        int ox, oy, oz, sx, sy, sz;
        double ux, uz;
        boolean balconyAware = false;
        int seed;

        switch (dir) {
            case "n" -> {
                ox = 8;
                oy = 46;
                oz = -20;
                sx = 29;
                sy = 28;
                sz = 26;
                ux = 0;
                uz = -1;
                seed = 11;
            }
            case "s" -> {
                ox = 8;
                oy = 46;
                oz = 39;
                sx = 29;
                sy = 28;
                sz = 26;
                ux = 0;
                uz = 1;
                seed = 22;
            }
            case "w" -> {
                ox = -20;
                oy = 46;
                oz = 8;
                sx = 26;
                sy = 28;
                sz = 29;
                ux = -1;
                uz = 0;
                seed = 33;
            }
            case "e" -> {
                ox = 39;
                oy = 49;
                oz = 8;
                sx = 26;
                sy = 26;
                sz = 29;
                ux = 1;
                uz = 0;
                balconyAware = true;
                seed = 44;
            }
            case "nw" -> {
                ox = -15;
                oy = 46;
                oz = -15;
                sx = 27;
                sy = 27;
                sz = 27;
                ux = -0.7071;
                uz = -0.7071;
                seed = 55;
            }
            case "ne" -> {
                ox = 33;
                oy = 46;
                oz = -15;
                sx = 27;
                sy = 27;
                sz = 27;
                ux = 0.7071;
                uz = -0.7071;
                seed = 66;
            }
            case "sw" -> {
                ox = -15;
                oy = 46;
                oz = 33;
                sx = 27;
                sy = 27;
                sz = 27;
                ux = -0.7071;
                uz = 0.7071;
                seed = 77;
            }
            default -> {
                ox = 33;
                oy = 46;
                oz = 33;
                sx = 27;
                sy = 27;
                sz = 27;
                ux = 0.7071;
                uz = 0.7071;
                seed = 88;
            } // se
        }

        NbtBuilder b = new NbtBuilder(sx, sy, sz);

        // Perpendicular horizontal vector for forked sub-branches
        double px = -uz;
        double pz = ux;

        // 1. Sweeping primary bough + 2 forked lateral sub-boughs arching outward from
        // the core crown (r=16 -> r=35)
        double[][] branches = {
                // {startR, endR, startY, endY, lateralEnd, baseThick}
                { 16.0, 35.5, balconyAware ? 58.0 : 54.5, balconyAware ? 64.0 : 61.5, 0.0, 1.85 },
                { 20.0, 33.0, balconyAware ? 59.5 : 56.0, balconyAware ? 63.5 : 61.0, 7.5, 1.35 },
                { 20.0, 33.0, balconyAware ? 59.5 : 56.0, balconyAware ? 63.5 : 61.0, -7.5, 1.35 }
        };

        for (int bi = 0; bi < branches.length; bi++) {
            double[] br = branches[bi];
            for (double s = 0.0; s <= 1.0; s += 0.03) {
                double r = br[0] + s * (br[1] - br[0]);
                double lat = br[4] * Math.pow(s, 1.1) + Math.sin(s * Math.PI * 1.5 + seed + bi) * 1.1;
                double wx = TREE_CENTER + ux * r + px * lat;
                double wz = TREE_CENTER + uz * r + pz * lat;
                double wy = br[2] + (br[3] - br[2]) * Math.pow(s, 0.85) + Math.sin(s * Math.PI) * 1.8;
                double thick = br[5] * (1.0 - 0.55 * s);

                int x0 = (int) Math.floor(wx - thick);
                int x1 = (int) Math.ceil(wx + thick);
                int y0 = (int) Math.floor(wy - thick);
                int y1 = (int) Math.ceil(wy + thick);
                int z0 = (int) Math.floor(wz - thick);
                int z1 = (int) Math.ceil(wz + thick);

                for (int x = x0; x <= x1; x++) {
                    for (int y = y0; y <= y1; y++) {
                        for (int z = z0; z <= z1; z++) {
                            int lx = x - ox, ly = y - oy, lz = z - oz;
                            if (lx < 0 || lx >= sx || ly < 0 || ly >= sy || lz < 0 || lz >= sz)
                                continue;
                            if (balconyAware && z >= 17 && z <= 27 && y <= 56)
                                continue;
                            double d3 = Math.sqrt((x - wx) * (x - wx) + (y - wy) * (y - wy) + (z - wz) * (z - wz));
                            if (d3 <= thick) {
                                b.set(lx, ly, lz, cherryWood);
                            }
                        }
                    }
                }
            }
        }

        // 2. Four billowing umbrella foliage clouds blanketing the primary & forked
        // boughs (spanning radius 17..42!)
        double baseCloudY = balconyAware ? 64.5 : 61.5;
        double[][] clouds = {
                // {rDist, latOff, yCenter, rx, ry, rz}
                { 24.0, 0.0, baseCloudY + 2.5, 11.0, 7.2, 11.0 },
                { 33.5, 0.0, baseCloudY - 0.5, 9.5, 6.2, 9.5 },
                { 29.5, 7.8, baseCloudY - 1.2, 8.8, 5.8, 8.8 },
                { 29.5, -7.8, baseCloudY - 1.2, 8.8, 5.8, 8.8 }
        };

        for (int ly = 0; ly < sy; ly++) {
            int wy = oy + ly;
            for (int lx = 0; lx < sx; lx++) {
                int wx = ox + lx;
                for (int lz = 0; lz < sz; lz++) {
                    int wz = oz + lz;
                    // Keep the East viewing balcony sightline (X>=39, Z=17..27, Y<=56) 100% open to
                    // the End sky!
                    if (balconyAware && wz >= 17 && wz <= 27 && wy <= 56) {
                        continue;
                    }
                    if (b.get(lx, ly, lz) != null) {
                        continue;
                    }
                    boolean inside = false;
                    for (double[] c : clouds) {
                        double ccx = TREE_CENTER + ux * c[0] + px * c[1];
                        double ccz = TREE_CENTER + uz * c[0] + pz * c[1];
                        double ccy = c[2];
                        double dx = (wx - ccx) / c[3];
                        double dy = (wy - ccy) / c[4];
                        double dz = (wz - ccz) / c[5];
                        double ang = Math.atan2(dz, dx);
                        double fluff = 0.08 * Math.sin(ang * 5.0 + wy * 0.4 + seed) + 0.05 * Math.cos((wx - wz) * 0.3);
                        if (dx * dx + dy * dy + dz * dz <= 1.0 + fluff) {
                            inside = true;
                            break;
                        }
                    }
                    if (inside) {
                        // Hidden glowing Shroomlight / Chiseled Glacial nodes throughout the umbrella
                        // canopy (Item II.3!)
                        boolean glow = ((wx * 11 + wy * 17 + wz * 13 + seed) % 83 == 0);
                        b.set(lx, ly, lz, glow ? (((wx + wz) % 2 == 0) ? shroomlight : chiseledGlacial) : cherryLeaves);
                    }
                }
            }
        }

        // 3. Hanging Glow-Berry Vines, Spore Blossoms & Warm Lanterns under each
        // umbrella wing!
        for (int lx = 3; lx < sx - 3; lx += 4) {
            for (int lz = 3; lz < sz - 3; lz += 4) {
                int wz = oz + lz;
                if (balconyAware && wz >= 17 && wz <= 27)
                    continue;
                int lowestLeaf = findLowestLeafY(b, lx, lz, 4, sy - 4);
                if (lowestLeaf < 6)
                    continue;
                int hash = Math.abs((ox + lx) * 31 + (oz + lz) * 17 + seed);
                if (hash % 7 == 0) {
                    b.set(lx, lowestLeaf - 1, lz, sporeBlossom);
                } else if (hash % 7 == 2) {
                    int vlen = 2 + (hash % 4);
                    for (int i = 1; i <= vlen && lowestLeaf - i >= 1; i++) {
                        b.set(lx, lowestLeaf - i, lz, (i == vlen) ? caveVineTip : caveVinePlant);
                    }
                } else if (hash % 11 == 4) {
                    b.set(lx, lowestLeaf, lz, cherryWood);
                    b.set(lx, lowestLeaf - 1, lz, lanternHang);
                }
            }
        }

        return b;
    }

    private static int findLowestLeafY(NbtBuilder b, int x, int z, int yMin, int yMax) {
        for (int y = yMin; y <= yMax; y++) {
            BlockState st = b.get(x, y, z);
            if (st != null && st.is(Blocks.CHERRY_LEAVES)) {
                return y;
            }
        }
        return -1;
    }

    private static int findHighestSolidY(NbtBuilder b, int x, int z, int yMin, int yMax) {
        for (int y = yMax; y >= yMin; y--) {
            BlockState st = b.get(x, y, z);
            if (st != null && (st.is(Blocks.CHERRY_WOOD) || st.is(Blocks.MOSS_BLOCK))) {
                return y;
            }
        }
        return -1;
    }

    // ==================== 10. Alice in Wonderland Landmarks ====================

    private static NbtBuilder buildWhiteRabbitHouse() {
        NbtBuilder b = new NbtBuilder(35, 16, 32);
        BlockState soil = ModBlocks.WONDERLAND_SOIL.get().defaultBlockState();
        BlockState grass = ModBlocks.WONDERLAND_GRASS_BLOCK.get().defaultBlockState();
        BlockState stoneBricks = ModBlocks.WONDERLAND_STONE_BRICKS.get().defaultBlockState();
        BlockState brickWall = ModBlocks.WONDERLAND_STONE_BRICK_WALL.get().defaultBlockState();
        BlockState ivory = ModBlocks.IVORY_CHESS_TILE.get().defaultBlockState();
        BlockState onyx = ModBlocks.ONYX_CHESS_TILE.get().defaultBlockState();
        BlockState ivoryPillar = ModBlocks.IVORY_CHESS_PILLAR.get().defaultBlockState();
        BlockState tumLog = ModBlocks.TUMTUM_LOG.get().defaultBlockState();
        BlockState tumPlanks = ModBlocks.TUMTUM_PLANKS.get().defaultBlockState();
        BlockState tumSlabBottom = ModBlocks.TUMTUM_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE,
                SlabType.BOTTOM);
        BlockState tumFence = ModBlocks.TUMTUM_FENCE.get().defaultBlockState();
        BlockState tumGate = ModBlocks.TUMTUM_FENCE_GATE.get().defaultBlockState().setValue(FenceGateBlock.FACING,
                Direction.SOUTH);
        BlockState glass = ModBlocks.LOOKING_GLASS_BLOCK.get().defaultBlockState();
        BlockState lamp = ModBlocks.HEART_PALACE_LAMP.get().defaultBlockState();
        BlockState heart = ModBlocks.CARD_SUIT_HEART_BLOCK.get().defaultBlockState();
        BlockState whiteRose = ModBlocks.WONDERLAND_WHITE_ROSE.get().defaultBlockState();
        BlockState redRose = ModBlocks.WONDERLAND_RED_ROSE.get().defaultBlockState();
        BlockState paintedRose = ModBlocks.WONDERLAND_PAINTED_ROSE.get().defaultBlockState();
        BlockState roofRed = Blocks.RED_NETHER_BRICKS.defaultBlockState();
        BlockState roofStairW = stairs(Blocks.RED_NETHER_BRICK_STAIRS, Direction.EAST, Half.BOTTOM);
        BlockState roofStairE = stairs(Blocks.RED_NETHER_BRICK_STAIRS, Direction.WEST, Half.BOTTOM);
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);

        // Foundation & spacious garden lawn (Y=0..1)
        b.fill(0, 0, 0, 34, 0, 31, soil);
        b.fill(0, 1, 0, 34, 1, 31, grass);
        b.fill(0, 2, 0, 34, 15, 31, Blocks.AIR.defaultBlockState());

        // Spacious picket fence border (X=1..33, Z=1..30) with front gate at (12, 2,
        // 30)
        for (int x = 1; x <= 33; x++) {
            b.set(x, 2, 1, tumFence);
            if (x != 10 && x != 12 && x != 14) {
                b.set(x, 2, 30, tumFence);
            }
        }
        for (int z = 1; z <= 30; z++) {
            b.set(1, 2, z, tumFence);
            b.set(33, 2, z, tumFence);
        }
        b.set(12, 2, 30, tumGate);
        b.set(10, 2, 30, ivoryPillar);
        b.set(10, 3, 30, lamp);
        b.set(14, 2, 30, ivoryPillar);
        b.set(14, 3, 30, lamp);

        // Lush front & side rose garden beds
        for (int x = 4; x <= 9; x++) {
            b.set(x, 2, 21, (x % 2 == 0) ? whiteRose : redRose);
            b.set(x, 2, 22, (x % 2 == 0) ? paintedRose : whiteRose);
            b.set(x, 2, 26, (x % 2 == 0) ? redRose : whiteRose);
            b.set(x, 2, 27, (x % 2 == 0) ? whiteRose : paintedRose);
        }
        for (int x = 15; x <= 21; x++) {
            b.set(x, 2, 21, (x % 2 == 0) ? redRose : paintedRose);
            b.set(x, 2, 22, (x % 2 == 0) ? whiteRose : redRose);
            b.set(x, 2, 26, (x % 2 == 0) ? paintedRose : whiteRose);
            b.set(x, 2, 27, (x % 2 == 0) ? redRose : whiteRose);
        }
        for (int x = 25; x <= 30; x++) {
            b.set(x, 2, 20, (x % 2 == 0) ? whiteRose : redRose);
            b.set(x, 2, 23, (x % 2 == 0) ? paintedRose : whiteRose);
            b.set(x, 2, 26, (x % 2 == 0) ? redRose : paintedRose);
        }
        for (int z = 8; z <= 16; z += 2) {
            b.set(3, 2, z, (z % 4 == 0) ? whiteRose : redRose);
            b.set(29, 2, z, (z % 4 == 0) ? paintedRose : whiteRose);
        }

        // Cottage footprint: X=6..18, Z=6..17 (13x12 spacious two-story storybook
        // cottage)
        b.fill(6, 1, 6, 18, 1, 17, stoneBricks);
        b.fill(7, 1, 7, 17, 1, 16, tumPlanks);
        // Clear interior & build walls (Y=2..5 ground floor, Y=6 ceiling/2nd floor,
        // Y=7..9 upper story)
        for (int y = 2; y <= 9; y++) {
            b.fill(6, y, 6, 18, y, 17, Blocks.AIR.defaultBlockState());
        }
        for (int y = 2; y <= 5; y++) {
            for (int x = 6; x <= 18; x++) {
                b.set(x, y, 6, (y == 2) ? stoneBricks : ivory);
                b.set(x, y, 17, (y == 2) ? stoneBricks : ivory);
            }
            for (int z = 6; z <= 17; z++) {
                b.set(6, y, z, (y == 2) ? stoneBricks : ivory);
                b.set(18, y, z, (y == 2) ? stoneBricks : ivory);
            }
            // Corner timber beams
            b.set(6, y, 6, tumLog);
            b.set(18, y, 6, tumLog);
            b.set(6, y, 17, tumLog);
            b.set(18, y, 17, tumLog);
        }
        // 2nd floor deck & half-timbered upper walls
        b.fill(6, 6, 6, 18, 6, 17, tumPlanks);
        for (int y = 7; y <= 9; y++) {
            for (int x = 6; x <= 18; x++) {
                b.set(x, y, 6, ivory);
                b.set(x, y, 17, ivory);
            }
            for (int z = 6; z <= 17; z++) {
                b.set(6, y, z, ivory);
                b.set(18, y, z, ivory);
            }
            b.set(6, y, 6, tumLog);
            b.set(18, y, 6, tumLog);
            b.set(6, y, 17, tumLog);
            b.set(18, y, 17, tumLog);
        }
        // Unbroken checkered garden walkway from south gate (Z=30) straight under
        // cottage front door (Z=17)
        for (int z = 17; z <= 30; z++) {
            for (int x = 11; x <= 13; x++) {
                b.set(x, 1, z, (((x + z) & 1) == 0) ? ivory : onyx);
            }
        }
        // Front door & heart crest + bay windows (front lamp fence posts grounded
        // cleanly from Y=2..3!)
        placeDoor(b, 12, 2, 17, ModBlocks.TUMTUM_DOOR.get(), Direction.NORTH);
        b.set(12, 4, 17, heart);
        b.set(11, 2, 18, tumFence);
        b.set(11, 3, 18, tumFence);
        b.set(11, 4, 18, lamp);
        b.set(13, 2, 18, tumFence);
        b.set(13, 3, 18, tumFence);
        b.set(13, 4, 18, lamp);
        b.fill(8, 3, 17, 10, 4, 17, glass);
        b.fill(14, 3, 17, 16, 4, 17, glass);
        b.fill(6, 3, 14, 6, 4, 15, glass);
        b.fill(11, 3, 6, 13, 4, 6, glass);
        b.fill(11, 7, 17, 13, 8, 17, glass);
        b.fill(11, 7, 6, 13, 8, 6, glass);
        b.fill(6, 7, 10, 6, 8, 13, glass);
        b.fill(18, 7, 10, 18, 8, 13, glass);

        // Pitched storybook gable roof (X slopes inward to ridge at X=12) with inverted
        // backing stairs
        for (int step = 0; step <= 7; step++) {
            int ry = 9 + step;
            int xl = 5 + step;
            int xr = 19 - step;
            if (ry >= 16) {
                break;
            }
            for (int z = 5; z <= 18; z++) {
                if (xl == xr) {
                    b.set(xl, ry, z, roofRed);
                } else {
                    b.set(xl, ry, z, roofStairW);
                    b.set(xr, ry, z, roofStairE);
                    if (step >= 1 && xl + 1 <= xr - 1 && z >= 6 && z <= 17) {
                        b.set(xl + 1, ry, z, stairs(Blocks.RED_NETHER_BRICK_STAIRS, Direction.WEST, Half.TOP));
                        b.set(xr - 1, ry, z, stairs(Blocks.RED_NETHER_BRICK_STAIRS, Direction.EAST, Half.TOP));
                    }
                    if (z == 6 || z == 17) {
                        for (int gx = xl + 1; gx < xr; gx++) {
                            b.set(gx, ry, z, ivory);
                        }
                    }
                }
            }
        }
        b.fill(12, 15, 5, 12, 15, 18, roofRed);
        // Chimney on east roof edge
        for (int y = 2; y <= 14; y++) {
            b.set(17, y, 7, stoneBricks);
        }
        b.set(17, 15, 7, brickWall);

        // Cozy interior: spacious 2-wide staircase flush against west wall (X=7..8,
        // Z=9..13, rising Y=2..6)
        for (int i = 0; i < 5; i++) {
            b.set(7, 2 + i, 9 + i, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(8, 2 + i, 9 + i, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            if (i > 0) {
                b.set(7, 1 + i, 9 + i, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.NORTH, Half.TOP));
                b.set(8, 1 + i, 9 + i, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.NORTH, Half.TOP));
            }
        }
        b.fill(7, 6, 9, 8, 6, 12, Blocks.AIR.defaultBlockState());
        b.fill(9, 7, 9, 9, 7, 12, tumFence);
        b.set(12, 5, 11, lamp);
        b.set(12, 9, 11, lamp);
        b.fill(12, 10, 11, 12, 14, 11, tumFence);
        b.set(14, 2, 9, tumFence);
        b.set(14, 3, 9, Blocks.CAKE.defaultBlockState());
        b.set(15, 2, 9, tumSlabBottom);
        b.set(12, 7, 8, chest);
        b.set(14, 7, 8, Blocks.BOOKSHELF.defaultBlockState());
        b.set(10, 7, 8, Blocks.BOOKSHELF.defaultBlockState());

        // Secret 0.5x Shrinking Keyhole Conservatory Annex (X=19..25, Z=9..14, Y=1..6)
        // Starts strictly at X=19 so the cottage East interior wall (X=18) stays
        // completely spotless!
        for (int x = 19; x <= 25; x++) {
            for (int z = 9; z <= 14; z++) {
                b.set(x, 1, z, (((x + z) & 1) == 0) ? ivory : onyx);
            }
        }
        for (int y = 2; y <= 5; y++) {
            b.fill(19, y, 9, 25, y, 9, (y == 2) ? stoneBricks : ivory);
            b.fill(19, y, 14, 25, y, 14, (y == 2) ? stoneBricks : ivory);
        }
        b.fill(25, 2, 9, 25, 5, 14, stoneBricks);
        b.fill(19, 2, 10, 24, 4, 13, Blocks.AIR.defaultBlockState());
        b.fill(19, 5, 10, 24, 5, 13, tumPlanks);
        b.fill(19, 6, 8, 25, 6, 15, roofRed);
        b.fill(26, 2, 9, 26, 3, 14, ModBlocks.ROYAL_HEDGE.get().defaultBlockState());
        b.set(21, 4, 11, lamp);
        b.set(22, 2, 10, Blocks.POTTED_RED_TULIP.defaultBlockState());
        b.set(23, 2, 12, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST));
        b.set(23, 3, 12, Blocks.AIR.defaultBlockState());
        b.set(18, 2, 13, ModBlocks.WONDERLAND_KEYHOLE_DOOR.get().defaultBlockState()
                .setValue(com.sakurarina.sakuramemorial.block.WonderlandKeyholeDoorBlock.FACING, Direction.WEST)
                .setValue(StructureProtectedBlock.FROM_STRUCTURE, true));
        b.set(17, 2, 13, Blocks.AIR.defaultBlockState());
        b.set(17, 3, 13, Blocks.AIR.defaultBlockState());

        // Clear resident spawn point at (12, 2, 23) without altering the checkerboard
        // walkway underneath!
        b.set(12, 2, 23, Blocks.AIR.defaultBlockState());
        b.set(12, 3, 23, Blocks.AIR.defaultBlockState());
        b.pruneSkyAir(10);
        return b;
    }

    private static NbtBuilder buildMadTeaPartyPavilion() {
        NbtBuilder b = new NbtBuilder(27, 14, 19);
        BlockState soil = ModBlocks.WONDERLAND_SOIL.get().defaultBlockState();
        BlockState grass = ModBlocks.WONDERLAND_GRASS_BLOCK.get().defaultBlockState();
        BlockState ivory = ModBlocks.IVORY_CHESS_TILE.get().defaultBlockState();
        BlockState onyx = ModBlocks.ONYX_CHESS_TILE.get().defaultBlockState();
        BlockState pillar = ModBlocks.IVORY_CHESS_PILLAR.get().defaultBlockState();
        BlockState hedge = ModBlocks.ROYAL_HEDGE.get().defaultBlockState();
        BlockState teaLeaves = ModBlocks.TEA_BLOSSOM_LEAVES.get().defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, true);
        BlockState tumPlanks = ModBlocks.TUMTUM_PLANKS.get().defaultBlockState();
        BlockState tumSlabTop = ModBlocks.TUMTUM_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        BlockState glass = ModBlocks.LOOKING_GLASS_BLOCK.get().defaultBlockState();
        BlockState lamp = ModBlocks.HEART_PALACE_LAMP.get().defaultBlockState();
        BlockState spore = ModBlocks.WONDERLAND_SPORE_LANTERN.get().defaultBlockState();
        BlockState whiteRose = ModBlocks.WONDERLAND_WHITE_ROSE.get().defaultBlockState();
        BlockState paintedRose = ModBlocks.WONDERLAND_PAINTED_ROSE.get().defaultBlockState();
        BlockState redRose = ModBlocks.WONDERLAND_RED_ROSE.get().defaultBlockState();
        BlockState heart = ModBlocks.CARD_SUIT_HEART_BLOCK.get().defaultBlockState();
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);

        // Ground foundation (Y=0..1) + elevated checkered terrace (Y=2) + perimeter
        // stairs
        b.fill(0, 0, 0, 26, 0, 18, soil);
        b.fill(0, 1, 0, 26, 1, 18, grass);
        b.fill(0, 2, 0, 26, 13, 18, Blocks.AIR.defaultBlockState());
        for (int x = 2; x <= 24; x++) {
            for (int z = 2; z <= 16; z++) {
                b.set(x, 2, z, (((x + z) & 1) == 0) ? ivory : onyx);
            }
        }
        for (int x = 11; x <= 15; x++) {
            b.set(x, 2, 1, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(x, 2, 17, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
        }
        for (int z = 7; z <= 11; z++) {
            b.set(1, 2, z, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(25, 2, z, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.WEST, Half.BOTTOM));
        }
        // Decorative grass-backed rose planter beds flanked by hedges (so roses never
        // pop off!)
        for (int x = 2; x <= 24; x++) {
            if (x < 11 || x > 15) {
                boolean isHedge = (x == 2 || x == 10 || x == 16 || x == 24);
                if (isHedge) {
                    b.set(x, 3, 2, hedge);
                    b.set(x, 3, 16, hedge);
                } else {
                    b.set(x, 2, 2, grass);
                    b.set(x, 2, 16, grass);
                    b.set(x, 3, 2, (x % 3 == 0) ? redRose : (x % 3 == 1 ? paintedRose : whiteRose));
                    b.set(x, 3, 16, (x % 3 == 0) ? whiteRose : (x % 3 == 1 ? redRose : paintedRose));
                }
            }
        }
        // Colonnade pillars supporting airy persistent tea-blossom & looking-glass
        // pergola canopy
        int[] colXs = { 3, 8, 13, 18, 23 };
        int[] colZs = { 3, 15 };
        for (int cx : colXs) {
            for (int cz : colZs) {
                for (int y = 3; y <= 8; y++) {
                    b.set(cx, y, cz, pillar);
                }
                b.set(cx, 9, cz, lamp);
            }
        }
        // Overhead blossom & glass trellis canopy (Y=9..11)
        for (int x = 3; x <= 23; x++) {
            for (int z = 3; z <= 15; z++) {
                boolean isBeam = (x == 3 || x == 8 || x == 13 || x == 18 || x == 23 || z == 3 || z == 15 || z == 9);
                if (isBeam) {
                    b.set(x, 9, z, tumPlanks);
                } else if (((x + z) & 3) == 0) {
                    b.set(x, 9, z, glass);
                } else {
                    b.set(x, 9, z, teaLeaves);
                }
                if ((x > 4 && x < 22) && (z > 4 && z < 14) && ((x * 7 + z * 5) % 9 == 0)) {
                    b.set(x, 10, z, teaLeaves);
                }
            }
        }
        // Hanging lamps & spore lanterns along canopy
        for (int x = 6; x <= 20; x += 7) {
            b.set(x, 8, 6, spore);
            b.set(x, 8, 12, lamp);
        }
        // Crown heart finial above center of tea pavilion
        b.set(13, 10, 9, heart);
        b.set(13, 11, 9, lamp);

        // Long Eternal 6-O'Clock Banquet Table (X=7..20, Z=8..10) with solid
        // corner/center legs resting on Y=2 floor
        for (int x = 7; x <= 20; x++) {
            for (int z = 8; z <= 10; z++) {
                boolean isLeg = (x == 7 || x == 13 || x == 14 || x == 20) && (z == 8 || z == 10);
                b.set(x, 3, z, isLeg ? tumPlanks : tumSlabTop);
            }
        }
        // Center table runner & tea-party cakes / candles / flower pots
        for (int x = 8; x <= 19; x++) {
            if (x == 9 || x == 14 || x == 18) {
                b.set(x, 4, 9, Blocks.CAKE.defaultBlockState());
            } else if (x == 11 || x == 16) {
                b.set(x, 4, 9, Blocks.POTTED_RED_TULIP.defaultBlockState());
            } else if (x == 10 || x == 13 || x == 17) {
                b.set(x, 4, 9, Blocks.PINK_CANDLE.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.CandleBlock.LIT, true));
            } else if (x == 12 || x == 15) {
                b.set(x, 4, 9, Blocks.LANTERN.defaultBlockState());
            }
        }
        // Oversized Mad Hatter Head Armchair at X=5, Z=9 (facing East)
        b.set(5, 3, 9, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.WEST, Half.BOTTOM));
        b.set(4, 3, 9, heart);
        b.set(4, 4, 9, heart);
        // Side mismatched chairs
        for (int x : new int[] { 9, 11, 15, 17, 19 }) {
            b.set(x, 3, 6, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            b.set(x, 3, 12, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
        }
        // Tea Party Loot Chest on ornate side pedestal
        b.set(22, 3, 9, chest);

        // Clear resident spawn spots: Mad Hatter (6,3,9), March Hare (13,3,7), Dormouse
        // (16,3,11)
        b.set(6, 3, 9, Blocks.AIR.defaultBlockState());
        b.set(6, 4, 9, Blocks.AIR.defaultBlockState());
        b.set(13, 3, 7, Blocks.AIR.defaultBlockState());
        b.set(13, 4, 7, Blocks.AIR.defaultBlockState());
        b.set(16, 3, 11, Blocks.AIR.defaultBlockState());
        b.set(16, 4, 11, Blocks.AIR.defaultBlockState());
        b.pruneSkyAir(10);
        return b;
    }

    private static NbtBuilder buildCaterpillarMushroomSanctuary() {
        NbtBuilder b = new NbtBuilder(23, 22, 23);
        BlockState soil = ModBlocks.WONDERLAND_SOIL.get().defaultBlockState();
        BlockState grass = ModBlocks.WONDERLAND_GRASS_BLOCK.get().defaultBlockState();
        BlockState crystal = ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get().defaultBlockState();
        BlockState stem = ModBlocks.WONDERLAND_MUSHROOM_STEM.get().defaultBlockState();
        BlockState blueCap = ModBlocks.WONDERLAND_BLUE_MUSHROOM_BLOCK.get().defaultBlockState();
        BlockState pinkCap = ModBlocks.WONDERLAND_PINK_MUSHROOM_BLOCK.get().defaultBlockState();
        BlockState spore = ModBlocks.WONDERLAND_SPORE_LANTERN.get().defaultBlockState();
        BlockState blueMush = ModBlocks.WONDERLAND_BLUE_MUSHROOM.get().defaultBlockState();
        BlockState pinkMush = ModBlocks.WONDERLAND_PINK_MUSHROOM.get().defaultBlockState();
        BlockState tumLog = ModBlocks.TUMTUM_LOG.get().defaultBlockState();
        BlockState tumLeaves = ModBlocks.TUMTUM_LEAVES.get().defaultBlockState()
                .setValue(LeavesBlock.PERSISTENT, true);
        BlockState slabBot = ModBlocks.TUMTUM_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState slabTop = ModBlocks.TUMTUM_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);

        // Glowing mossy glade base (Y=0..1)
        b.fill(0, 0, 0, 22, 0, 22, soil);
        b.fill(0, 2, 0, 22, 21, 22, Blocks.AIR.defaultBlockState());
        for (int x = 0; x <= 22; x++) {
            for (int z = 0; z <= 22; z++) {
                int d2 = (x - 11) * (x - 11) + (z - 11) * (z - 11);
                b.set(x, 1, z, (d2 <= 16 && ((x + z) & 1) == 0) ? crystal : grass);
                if (d2 >= 36 && d2 <= 95 && ((x * 13 + z * 7) % 11 == 0)) {
                    b.set(x, 2, z, ((x + z) % 2 == 0) ? blueMush : pinkMush);
                }
            }
        }
        // Monumental ribbed mushroom stem (center 11,11, hollow root alcove housing
        // chest)
        for (int y = 2; y <= 11; y++) {
            int r = (y <= 3) ? 3 : 2;
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz <= r * r + 1) {
                        b.set(11 + dx, y, 11 + dz, stem);
                    }
                }
            }
        }
        // Carve hollow shrine alcove on south face for loot chest
        b.fill(10, 2, 11, 12, 4, 14, Blocks.AIR.defaultBlockState());
        b.set(11, 2, 11, chest);
        b.set(11, 4, 12, spore);

        // Broad flat Blue Mushroom Cap deck at Y=12 (radius 6) with glowing spore gills
        // underneath
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 <= 36) {
                    b.set(11 + dx, 12, 11 + dz, blueCap);
                    if (d2 >= 25) {
                        b.set(11 + dx, 11, 11 + dz, ((dx + dz) & 1) == 0 ? blueCap : spore);
                    } else if (d2 >= 9 && (dx % 3 == 0 && dz % 3 == 0)) {
                        b.set(11 + dx, 11, 11 + dz, spore);
                    }
                }
            }
        }

        // Continuous walkable spiral half-slab staircase (radius 4.6, +0.5 Y per step!)
        // climbing to Y=13 cap surface
        int steps = 22;
        for (int i = 0; i < steps; i++) {
            double ang = 1.9 + i * 0.25;
            int sx = 11 + (int) Math.round(Math.cos(ang) * 4.6);
            int sz = 11 + (int) Math.round(Math.sin(ang) * 4.6);
            int sy = 2 + (i / 2);
            boolean topHalf = (i & 1) == 1;
            BlockState slab = topHalf ? slabTop : slabBot;
            b.set(sx, sy, sz, slab);
            // Make step 2-wide horizontally for effortless walking + clear headroom above
            int sx2 = 11 + (int) Math.round(Math.cos(ang) * 3.8);
            int sz2 = 11 + (int) Math.round(Math.sin(ang) * 3.8);
            if (!(sx2 == 11 && sz2 == 11)) {
                b.set(sx2, sy, sz2, slab);
            }
            for (int hy = sy + 1; hy <= sy + 3 && hy < 22; hy++) {
                if (b.get(sx, hy, sz) != null && b.get(sx, hy, sz).is(blueCap.getBlock())) {
                    b.set(sx, hy, sz, Blocks.AIR.defaultBlockState());
                }
                if (b.get(sx2, hy, sz2) != null && b.get(sx2, hy, sz2).is(blueCap.getBlock())) {
                    b.set(sx2, hy, sz2, Blocks.AIR.defaultBlockState());
                }
            }
        }
        // Golden hookah centerpiece near edge of cap (9,13,10)
        b.set(9, 13, 10, Blocks.GOLD_BLOCK.defaultBlockState());
        b.set(9, 14, 10, Blocks.BREWING_STAND.defaultBlockState());

        // Flanked secondary pink mushroom on west side
        for (int y = 2; y <= 7; y++) {
            b.set(5, y, 8, stem);
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz <= 5) {
                    b.set(5 + dx, 8, 8 + dz, pinkCap);
                }
            }
        }
        b.set(5, 7, 8, spore);

        // Overarching Tumtum Tree on east side providing Cheshire Cat perch at (16, 14,
        // 10)
        for (int y = 2; y <= 14; y++) {
            b.set(18, y, 10, tumLog);
        }
        b.set(17, 13, 10, tumLog);
        b.set(16, 13, 10, tumLog);
        for (int dx = -3; dx <= 3; dx++) {
            for (int dz = -3; dz <= 3; dz++) {
                for (int dy = 0; dy <= 3; dy++) {
                    if (dx * dx + dz * dz + dy * dy * 2 <= 10) {
                        int lx = 18 + dx;
                        int ly = 15 + dy;
                        int lz = 10 + dz;
                        if (lx >= 0 && lx < 23 && ly < 22 && lz >= 0 && lz < 23) {
                            b.set(lx, ly, lz, tumLeaves);
                        }
                    }
                }
            }
        }

        // Clear resident spots: Blue Caterpillar (11,13,11), Cheshire Cat (16,14,10)
        b.fill(10, 13, 10, 12, 15, 12, Blocks.AIR.defaultBlockState());
        b.set(16, 14, 10, Blocks.AIR.defaultBlockState());
        b.set(16, 15, 10, Blocks.AIR.defaultBlockState());
        b.pruneSkyAir(10);
        return b;
    }

    /**
     * Grand Royal Citadel of Hearts (137 x 96 x 161, groundLevelDelta = 3, center X
     * = 68):
     * <ul>
     * <li>Habitable Double-Deck Cloistered Curtain Walls (7 thick, 1F arcade + 2F
     * battlements + 4 staircases)</li>
     * <li>Twin-Towered North Triumphal Gatehouse (X=50..86, Z=4..16, Y=3..42)</li>
     * <li>Four 15x15 4-Story Corner Suit Citadels (NW Heart, NE Spade, SW Diamond,
     * SE Club, Y=3..52)</li>
     * <li>Walkable Queen's Rose Labyrinth + Fountain Gazebo (West) &amp; Croquet
     * Court + Tea Pavilion (East)</li>
     * <li>Monumental Portico, West Banquet Hall, East Hall of Mirrors, Vaulted
     * Throne Cathedral (77x45x67),
     * flush 2F colonnaded galleries, twin grand staircases, 3-tier Heart Sovereign
     * Throne Dais,
     * unbreakable Trial Altar at (68, 5, 120), 4 Treasury Chests, and 96-block
     * Sovereign Crown Spire</li>
     * </ul>
     */
    private static NbtBuilder buildQueenCroquetPalace() {
        final int W = 137;
        final int H = 96;
        final int D = 165;
        final int CX = 68;
        final BlockState AIR = Blocks.AIR.defaultBlockState();
        NbtBuilder b = new NbtBuilder(W, H, D);

        BlockState soil = ModBlocks.WONDERLAND_SOIL.get().defaultBlockState();
        BlockState grass = ModBlocks.WONDERLAND_GRASS_BLOCK.get().defaultBlockState();
        BlockState stoneBricks = ModBlocks.WONDERLAND_STONE_BRICKS.get().defaultBlockState();
        BlockState brickWall = ModBlocks.WONDERLAND_STONE_BRICK_WALL.get().defaultBlockState();
        BlockState ivory = ModBlocks.IVORY_CHESS_TILE.get().defaultBlockState();
        BlockState onyx = ModBlocks.ONYX_CHESS_TILE.get().defaultBlockState();
        BlockState ivoryPillar = ModBlocks.IVORY_CHESS_PILLAR.get().defaultBlockState();
        BlockState onyxPillar = ModBlocks.ONYX_CHESS_PILLAR.get().defaultBlockState();
        BlockState hedge = ModBlocks.ROYAL_HEDGE.get().defaultBlockState();
        BlockState heart = ModBlocks.CARD_SUIT_HEART_BLOCK.get().defaultBlockState();
        BlockState spade = ModBlocks.CARD_SUIT_SPADE_BLOCK.get().defaultBlockState();
        BlockState diamond = ModBlocks.CARD_SUIT_DIAMOND_BLOCK.get().defaultBlockState();
        BlockState club = ModBlocks.CARD_SUIT_CLUB_BLOCK.get().defaultBlockState();
        BlockState lamp = ModBlocks.HEART_PALACE_LAMP.get().defaultBlockState();
        BlockState sporeLamp = ModBlocks.WONDERLAND_SPORE_LANTERN.get().defaultBlockState();
        BlockState glass = ModBlocks.LOOKING_GLASS_BLOCK.get().defaultBlockState();
        BlockState redRose = ModBlocks.WONDERLAND_RED_ROSE.get().defaultBlockState();
        BlockState paintedRose = ModBlocks.WONDERLAND_PAINTED_ROSE.get().defaultBlockState();
        BlockState whiteRose = ModBlocks.WONDERLAND_WHITE_ROSE.get().defaultBlockState();
        BlockState planks = ModBlocks.TUMTUM_PLANKS.get().defaultBlockState();
        BlockState slabTop = ModBlocks.TUMTUM_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
        BlockState redCarpet = Blocks.RED_CARPET.defaultBlockState();
        BlockState crimson = Blocks.RED_NETHER_BRICKS.defaultBlockState();
        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState cake = Blocks.CAKE.defaultBlockState();
        BlockState chestN = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);
        BlockState[] allRoses = { redRose, paintedRose, whiteRose };
        BlockState[] suitBlocks = { heart, spade, diamond, club };

        // Helper lambdas via local methods/loops
        // ==================== 1. Foundation Plinth & Ground Paving (Y = 0..2)
        // ====================
        for (int x = 0; x < W; x++) {
            for (int z = 0; z < D; z++) {
                boolean outerBorder = (x < 6 || x > 130 || z < 6 || z > 158);
                boolean inWestGarden = (x >= 18 && x <= 58 && z >= 20 && z <= 70);
                boolean inEastGarden = (x >= 78 && x <= 118 && z >= 20 && z <= 70);
                b.set(x, 0, z, outerBorder ? stoneBricks : soil);
                if (inWestGarden || inEastGarden) {
                    b.set(x, 1, z, soil);
                    b.set(x, 2, z, grass);
                } else {
                    b.set(x, 1, z, stoneBricks);
                    b.set(x, 2, z, ((((Math.floorDiv(x - 67, 3) + Math.floorDiv(z, 3)) & 1) == 0) ? ivory : onyx));
                }
            }
        }

        // Clear outer 4-block apron (Y = 3..14) so BEARD_THIN leaves no terrain mounds
        // against curtain walls
        b.fill(0, 3, 0, 3, 14, D - 1, AIR);
        b.fill(W - 4, 3, 0, W - 1, 14, D - 1, AIR);
        b.fill(0, 3, 0, W - 1, 14, 3, AIR);
        b.fill(0, 3, D - 4, W - 1, 14, D - 1, AIR);
        // Clear Forecourt open-air band (Y = 3..14) so no natural hill pokes into the
        // gardens
        b.fill(11, 3, 13, 125, 14, 74, AIR);
        // Clear North Ceremonial Approach (Z = 0..5, X = 54..82)
        b.fill(54, 3, 0, 82, 14, 5, AIR);

        // North Approach Herald Obelisks & Balustrades
        for (int z = 0; z <= 5; z++) {
            b.set(56, 3, z, brickWall);
            b.set(80, 3, z, brickWall);
        }
        for (int ox : new int[] { 56, 80 }) {
            b.fill(ox - 1, 3, 2, ox + 1, 4, 2, stoneBricks);
            b.fill(ox, 3, 2, ox, 12, 2, onyxPillar);
            b.set(ox, 13, 2, gold);
            b.set(ox, 14, 2, heart);
            b.set(ox, 15, 2, gold);
            b.set(ox, 16, 2, lamp);
        }

        // Unbroken 5-wide Royal Red Carpet from North Approach through Forecourt (Z =
        // 1..73, Y = 3)
        for (int z = 1; z <= 73; z++) {
            for (int x = CX - 2; x <= CX + 2; x++) {
                b.set(x, 3, z, redCarpet);
            }
        }
        // Avenue Lamp Standards flanking the central avenue
        for (int z : new int[] { 20, 30, 40, 50, 60, 70 }) {
            for (int lx : new int[] { 62, 74 }) {
                b.set(lx, 3, z, onyxPillar);
                b.set(lx, 4, z, onyxPillar);
                b.set(lx, 5, z, brickWall);
                b.set(lx, 6, z, gold);
                b.set(lx, 7, z, lamp);
            }
        }

        // ==================== 2. Habitable Double-Deck Cloistered Curtain Walls (7
        // thick, Y = 3..12) ====================
        // North wall segments: Z=6..12, X=17..49 and X=87..119 (outer Z=6..7, corridor
        // Z=8..10, colonnade Z=11..12)
        for (int[] seg : new int[][] { { 17, 49 }, { 87, 119 } }) {
            for (int x = seg[0]; x <= seg[1]; x++) {
                boolean pier = ((x - seg[0]) % 6 == 0);
                boolean win = !pier && ((x - seg[0]) % 6 == 3);
                // Outer 2-thick wall (Z=6..7)
                for (int y = 3; y <= 9; y++) {
                    boolean embrasure = win && y >= 5 && y <= 7;
                    b.set(x, y, 6, embrasure ? glass : ((y == 3 || y == 8) ? crimson : stoneBricks));
                    b.set(x, y, 7, embrasure ? glass : ((y == 3 || y == 8) ? crimson : stoneBricks));
                }
                // Walkable 1F cloister corridor (Z=8..10, Y=3..8 AIR, Y=9 ceiling)
                b.fill(x, 3, 8, x, 8, 10, AIR);
                b.set(x, 9, 8, stoneBricks);
                b.set(x, 9, 9, ((x - seg[0]) % 8 == 3) ? lamp : ivory);
                b.set(x, 9, 10, stoneBricks);
                // Inner courtyard colonnade (Z=11..12)
                for (int y = 3; y <= 9; y++) {
                    boolean openArch = !pier && y <= 7;
                    b.set(x, y, 11, openArch ? AIR : (pier ? ivoryPillar : crimson));
                    b.set(x, y, 12, openArch ? AIR : (pier ? ivoryPillar : stoneBricks));
                }
                // 2F Rampart deck (Y=10) + outer/inner crenellations (Y=11..12)
                b.fill(x, 10, 6, x, 10, 12, ((x & 1) == 0) ? ivory : onyx);
                b.set(x, 11, 6, stoneBricks);
                b.set(x, 11, 12, stoneBricks);
                if ((x & 1) == 0) {
                    b.set(x, 12, 6, crimson);
                    b.set(x, 12, 12, ivory);
                }
            }
        }
        // South wall: Z=152..158, X=17..119 (outer Z=157..158, corridor Z=154..156,
        // colonnade Z=152..153)
        // Leaves spacious 5-block courtyard alley Z=147..151 behind south palace wall
        // Z=146
        for (int x = 17; x <= 119; x++) {
            boolean pier = ((x - 17) % 6 == 0);
            boolean win = !pier && ((x - 17) % 6 == 3);
            for (int y = 3; y <= 9; y++) {
                boolean embrasure = win && y >= 5 && y <= 7;
                b.set(x, y, 158, embrasure ? glass : ((y == 3 || y == 8) ? crimson : stoneBricks));
                b.set(x, y, 157, embrasure ? glass : ((y == 3 || y == 8) ? crimson : stoneBricks));
            }
            b.fill(x, 3, 154, x, 8, 156, AIR);
            b.set(x, 9, 154, stoneBricks);
            b.set(x, 9, 155, ((x - 17) % 8 == 3) ? lamp : ivory);
            b.set(x, 9, 156, stoneBricks);
            for (int y = 3; y <= 9; y++) {
                boolean openArch = !pier && y <= 7;
                b.set(x, y, 153, openArch ? AIR : (pier ? ivoryPillar : crimson));
                b.set(x, y, 152, openArch ? AIR : (pier ? ivoryPillar : stoneBricks));
            }
            b.fill(x, 10, 152, x, 10, 158, ((x & 1) == 0) ? ivory : onyx);
            b.set(x, 11, 158, stoneBricks);
            b.set(x, 11, 152, stoneBricks);
            if ((x & 1) == 0) {
                b.set(x, 12, 158, crimson);
                b.set(x, 12, 152, ivory);
            }
        }
        // West wall (X=4..10, Z=19..147) & East wall (X=126..132, Z=19..147)
        for (int z = 19; z <= 147; z++) {
            boolean pier = ((z - 19) % 6 == 0);
            boolean win = !pier && ((z - 19) % 6 == 3);
            for (int y = 3; y <= 9; y++) {
                boolean embrasure = win && y >= 5 && y <= 7;
                // West outer (X=4..5)
                b.set(4, y, z, embrasure ? glass : ((y == 3 || y == 8) ? crimson : stoneBricks));
                b.set(5, y, z, embrasure ? glass : ((y == 3 || y == 8) ? crimson : stoneBricks));
                // East outer (X=131..132)
                b.set(132, y, z, embrasure ? glass : ((y == 3 || y == 8) ? crimson : stoneBricks));
                b.set(131, y, z, embrasure ? glass : ((y == 3 || y == 8) ? crimson : stoneBricks));
            }
            // West corridor (X=6..8) & East corridor (X=128..130)
            b.fill(6, 3, z, 8, 8, z, AIR);
            b.set(6, 9, z, stoneBricks);
            b.set(7, 9, z, ((z - 19) % 8 == 3) ? lamp : ivory);
            b.set(8, 9, z, stoneBricks);
            b.fill(128, 3, z, 130, 8, z, AIR);
            b.set(128, 9, z, stoneBricks);
            b.set(129, 9, z, ((z - 19) % 8 == 3) ? lamp : ivory);
            b.set(130, 9, z, stoneBricks);
            // Inner colonnades (X=9..10 & X=126..127)
            for (int y = 3; y <= 9; y++) {
                boolean openArch = !pier && y <= 7;
                b.set(9, y, z, openArch ? AIR : (pier ? ivoryPillar : crimson));
                b.set(10, y, z, openArch ? AIR : (pier ? ivoryPillar : stoneBricks));
                b.set(127, y, z, openArch ? AIR : (pier ? ivoryPillar : crimson));
                b.set(126, y, z, openArch ? AIR : (pier ? ivoryPillar : stoneBricks));
            }
            // 2F Ramparts (Y=10) + crenellations (Y=11..12)
            b.fill(4, 10, z, 10, 10, z, ((z & 1) == 0) ? ivory : onyx);
            b.set(4, 11, z, stoneBricks);
            b.set(10, 11, z, stoneBricks);
            b.fill(126, 10, z, 132, 10, z, ((z & 1) == 0) ? ivory : onyx);
            b.set(132, 11, z, stoneBricks);
            b.set(126, 11, z, stoneBricks);
            if ((z & 1) == 0) {
                b.set(4, 12, z, crimson);
                b.set(10, 12, z, ivory);
                b.set(132, 12, z, crimson);
                b.set(126, 12, z, ivory);
            }
        }
        // 4 Real Courtyard Rampart Staircases (3-wide rising Y=3..10 onto West/East 2F
        // ramparts)
        for (int s = 0; s < 8; s++) {
            int y = 3 + s;
            int zN = 22 + s;
            int zS = 68 - s;
            for (int dx = 0; dx < 3; dx++) {
                // NW & SW ramps (X=11..13)
                b.set(11 + dx, y, zN, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
                b.set(11 + dx, y, zS, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
                // NE & SE ramps (X=123..125)
                b.set(123 + dx, y, zN, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
                b.set(123 + dx, y, zS, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
                if (s > 0) {
                    b.fill(11 + dx, 3, zN, 11 + dx, y - 1, zN, stoneBricks);
                    b.fill(11 + dx, 3, zS, 11 + dx, y - 1, zS, stoneBricks);
                    b.fill(123 + dx, 3, zN, 123 + dx, y - 1, zN, stoneBricks);
                    b.fill(123 + dx, 3, zS, 123 + dx, y - 1, zS, stoneBricks);
                }
            }
        }
        // Connect Rampart stair landings through inner crenellation at Y=11..12 with
        // full structural support piers
        for (int zLanding : new int[] { 30, 31, 32, 58, 59, 60 }) {
            b.fill(10, 10, zLanding, 13, 10, zLanding, ivory);
            b.fill(10, 11, zLanding, 10, 13, zLanding, AIR);
            b.fill(123, 10, zLanding, 126, 10, zLanding, ivory);
            b.fill(126, 11, zLanding, 126, 13, zLanding, AIR);
        }
        // Solid masonry support under all 4 courtyard rampart stair landings (Y=3..9,
        // zero hollow slits!)
        for (int[] lz : new int[][] { { 30, 32 }, { 58, 60 } }) {
            for (int[] lx : new int[][] { { 11, 13 }, { 123, 125 } }) {
                for (int y = 3; y <= 9; y++) {
                    BlockState wallMat = (y == 3 || y == 9) ? crimson : stoneBricks;
                    b.fill(lx[0], y, lz[0], lx[1], y, lz[1], wallMat);
                }
                int outerZ = (lz[0] == 30) ? 32 : 58;
                b.fill(lx[0], 3, outerZ, lx[0], 9, outerZ, ivoryPillar);
                b.fill(lx[1], 3, outerZ, lx[1], 9, outerZ, ivoryPillar);
            }
        }
        // Safety parapets along exposed courtyard edges of all 4 landings
        for (int dx = 0; dx < 3; dx++) {
            b.set(11 + dx, 11, 32, brickWall);
            b.set(11 + dx, 11, 58, brickWall);
            b.set(123 + dx, 11, 32, brickWall);
            b.set(123 + dx, 11, 58, brickWall);
        }
        for (int zSide : new int[] { 30, 31, 59, 60 }) {
            b.set(13, 11, zSide, brickWall);
            b.set(123, 11, zSide, brickWall);
        }

        // ==================== 3. Twin-Towered North Triumphal Gatehouse (X=50..86,
        // Z=4..16, Y=3..42) ====================
        // Outer shell for West Bastion (50..62) & East Bastion (74..86)
        for (int[] bx : new int[][] { { 50, 62 }, { 74, 86 } }) {
            int x0 = bx[0], x1 = bx[1];
            int midX = (x0 + x1) / 2;
            for (int x = x0; x <= x1; x++) {
                for (int z = 4; z <= 16; z++) {
                    boolean wall = (x <= x0 + 1 || x >= x1 - 1 || z <= 5 || z >= 15);
                    if (wall) {
                        for (int y = 3; y <= 18; y++) {
                            boolean win = (y >= 12 && y <= 15) && (x == midX) && (z <= 5 || z >= 15);
                            b.set(x, y, z, win ? glass : ((y == 3 || y == 10 || y == 18) ? crimson : stoneBricks));
                        }
                    } else {
                        b.fill(x, 3, z, x, 9, z, AIR);
                        b.set(x, 10, z, (((x + z) & 1) == 0) ? ivory : onyx);
                        b.fill(x, 11, z, x, 18, z, AIR);
                    }
                    // Roof slab at Y=19
                    b.set(x, 19, z, ivory);
                }
            }
            // Open courtyard doorway (Z=15..16, Y=3..6)
            b.fill(midX - 1, 3, 15, midX + 1, 6, 16, AIR);
            // Open cloister archways (outer edge to North Curtain Wall at Z=8..10)
            int wallX = (x0 == 50) ? 50 : 86;
            int wallXIn = (x0 == 50) ? 51 : 85;
            b.fill(Math.min(wallX, wallXIn), 3, 8, Math.max(wallX, wallXIn), 7, 10, AIR);
            b.fill(Math.min(wallX, wallXIn), 11, 8, Math.max(wallX, wallXIn), 14, 10, AIR);
            // Guard room furnishing on 1F (shifted North to leave full runway for
            // L-staircase)
            b.fill(midX - 1, 3, 7, midX + 1, 3, 8, slabTop);
            b.set(midX, 4, 7, lamp);
            // Non-blocking 2-wide L-shaped corner staircase from 1F (Y=3) to 2F (Y=10):
            // 4-block 1F entry runway (Z=6..9) + 3 steps South + 2x2 landing (Y=6) + 4
            // steps outward + 3-block 2F landing
            boolean isWest = (x0 == 50);
            int[] run1Xs = isWest ? new int[] { 59, 60 } : new int[] { 76, 77 };
            for (int s = 0; s < 3; s++) {
                int sy = 3 + s;
                int sz = 10 + s;
                for (int wx : run1Xs) {
                    if (s > 0) {
                        b.fill(wx, 3, sz, wx, sy - 1, sz, stoneBricks);
                    }
                    b.set(wx, sy, sz, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
                    b.fill(wx, sy + 1, sz, wx, s >= 1 ? 13 : 9, sz, AIR);
                }
            }
            // 2x2 Corner Landing at Y=6 (tucked cleanly away from the 1F Courtyard Doorway)
            for (int wx : run1Xs) {
                for (int lz = 13; lz <= 14; lz++) {
                    b.fill(wx, 3, lz, wx, 5, lz, stoneBricks);
                    b.set(wx, 6, lz, ivory);
                    b.fill(wx, 7, lz, wx, 14, lz, AIR);
                }
            }
            // Run 2: 4 steps rising Y=7..10 outward along South wall (Z=13..14)
            Direction run2Dir = isWest ? Direction.WEST : Direction.EAST;
            Direction run2Back = run2Dir.getOpposite();
            for (int s = 0; s < 4; s++) {
                int sy = 7 + s;
                int sx = isWest ? (58 - s) : (78 + s);
                for (int sz = 13; sz <= 14; sz++) {
                    b.set(sx, sy - 1, sz, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), run2Back, Half.TOP));
                    b.set(sx, sy, sz, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), run2Dir, Half.BOTTOM));
                    if (s < 3) {
                        b.fill(sx, sy + 1, sz, sx, 11, sz, AIR);
                    }
                }
            }
            // 2F stairwell safety railings (keeps X=55/81 top exit and Z=7..9 Herald Hall
            // stairs clear)
            for (int wx : run1Xs) {
                b.set(wx, 11, 10, brickWall);
            }
            int innerEdgeX = isWest ? 58 : 78;
            b.set(innerEdgeX, 11, 11, brickWall);
            for (int rx : (isWest ? new int[] { 56, 57, 58 } : new int[] { 78, 79, 80 })) {
                b.set(rx, 11, 12, brickWall);
            }
        }
        // Central Gatehouse Archway (X=63..73, Z=4..16, Y=3..15 CLEAR!) + Over-Gate
        // Herald Hall (Y=16..20)
        b.fill(63, 3, 4, 73, 15, 16, AIR);
        // Re-lay unbroken 5-wide Royal Red Carpet through the Gatehouse archway
        // (Z=4..16)
        for (int z = 4; z <= 16; z++) {
            for (int x = CX - 2; x <= CX + 2; x++) {
                b.set(x, 3, z, redCarpet);
            }
        }
        for (int z = 4; z <= 16; z++) {
            b.set(63, 14, z, ivory);
            b.set(63, 15, z, ivory);
            b.set(64, 15, z, crimson);
            b.set(73, 14, z, ivory);
            b.set(73, 15, z, ivory);
            b.set(72, 15, z, crimson);
        }
        b.fill(63, 16, 4, 73, 16, 16, ivory);
        b.fill(63, 17, 6, 73, 19, 14, AIR);
        for (int x = 63; x <= 73; x++) {
            boolean win = (x >= 66 && x <= 70);
            b.set(x, 17, 4, win ? glass : stoneBricks);
            b.set(x, 18, 4, win ? glass : crimson);
            b.set(x, 19, 4, win ? glass : stoneBricks);
            b.set(x, 17, 5, win ? glass : stoneBricks);
            b.set(x, 18, 5, win ? glass : crimson);
            b.set(x, 19, 5, win ? glass : stoneBricks);
            b.set(x, 17, 15, win ? glass : stoneBricks);
            b.set(x, 18, 15, win ? glass : crimson);
            b.set(x, 19, 15, win ? glass : stoneBricks);
            b.set(x, 17, 16, win ? glass : stoneBricks);
            b.set(x, 18, 16, win ? glass : crimson);
            b.set(x, 19, 16, win ? glass : stoneBricks);
            b.set(x, 20, 4, ivory);
            b.set(x, 20, 16, ivory);
        }
        b.fill(63, 20, 5, 73, 20, 15, ivory);
        b.set(68, 21, 4, heart);
        b.set(68, 22, 4, gold);
        b.set(68, 23, 4, lamp);
        b.set(68, 19, 10, lamp);
        // Twin Watertight Heart Spires atop Gatehouse Bastions (Y=19..42)
        for (int sCenterX : new int[] { 56, 80 }) {
            for (int y = 19; y <= 38; y++) {
                int rOuter = Math.max(1, 5 - (y - 19) / 4);
                int rInner = Math.max(0, rOuter - 2);
                for (int dx = -rOuter; dx <= rOuter; dx++) {
                    for (int dz = -rOuter; dz <= rOuter; dz++) {
                        int m = Math.max(Math.abs(dx), Math.abs(dz));
                        if (m >= rInner) {
                            b.set(sCenterX + dx, y, 10 + dz, ((y % 4 == 0) ? gold : ((y % 2 == 0) ? crimson : ivory)));
                        } else {
                            b.set(sCenterX + dx, y, 10 + dz, AIR);
                        }
                    }
                }
            }
            b.set(sCenterX, 39, 10, heart);
            b.set(sCenterX, 40, 10, heart);
            b.set(sCenterX, 41, 10, gold);
            b.set(sCenterX, 42, 10, lamp);
        }
        // Symmetrical 3-wide interior staircases from 2F Gatehouse Bastions (Y=10) into
        // Over-Gate Herald Hall (Y=16)
        for (int s = 0; s < 6; s++) {
            int sy = 11 + s;
            int wx = 57 + s;
            int ex = 79 - s;
            if (s > 0) {
                b.fill(wx, 11, 7, wx, 10 + s, 9, stoneBricks);
                b.fill(ex, 11, 7, ex, 10 + s, 9, stoneBricks);
            }
            for (int sz = 7; sz <= 9; sz++) {
                b.set(wx, sy, sz, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.EAST, Half.BOTTOM));
                b.set(ex, sy, sz, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.WEST, Half.BOTTOM));
            }
            b.fill(wx, sy + 1, 7, wx, Math.min(18, sy + 3), 9, AIR);
            b.fill(ex, sy + 1, 7, ex, Math.min(18, sy + 3), 9, AIR);
        }

        // ==================== 4. Four 15x15 4-Story Corner Suit Citadels (Y=3..52)
        // ====================
        int[][] citadelCenters = { { 9, 11 }, { 127, 11 }, { 9, 155 }, { 127, 155 } };
        for (int c = 0; c < 4; c++) {
            int tcx = citadelCenters[c][0];
            int tcz = citadelCenters[c][1];
            BlockState suit = suitBlocks[c];

            for (int y = 3; y <= 33; y++) {
                boolean isFloor = (y == 10 || y == 18 || y == 26);
                for (int dx = -7; dx <= 7; dx++) {
                    for (int dz = -7; dz <= 7; dz++) {
                        int m = Math.max(Math.abs(dx), Math.abs(dz));
                        boolean wall = m >= 6;
                        int wx = tcx + dx;
                        int wz = tcz + dz;
                        if (wall) {
                            boolean isInnerXWall = (tcx < CX) ? (dx >= 6) : (dx <= -6);
                            boolean isInnerZWall = (tcz < 80) ? (dz >= 6) : (dz <= -6);
                            boolean win3 = (y >= 20 && y <= 24)
                                    && ((isInnerXWall && Math.abs(dz) <= 1) || (isInnerZWall && Math.abs(dx) <= 1));
                            boolean belfryArch = (y >= 28 && y <= 31) && (Math.abs(dx) <= 2 || Math.abs(dz) <= 2);
                            boolean frieze = (y == 32 || y == 33) && (Math.abs(dx) <= 1 || Math.abs(dz) <= 1);
                            if (belfryArch) {
                                b.set(wx, y, wz, AIR);
                            } else if (win3) {
                                b.set(wx, y, wz, glass);
                            } else if (frieze) {
                                b.set(wx, y, wz, suit);
                            } else if (y == 10 || y == 18 || y == 26 || y == 33) {
                                b.set(wx, y, wz, crimson);
                            } else {
                                b.set(wx, y, wz, (Math.abs(dx) == 7 && Math.abs(dz) == 7) ? onyxPillar : stoneBricks);
                            }
                        } else if (isFloor) {
                            b.set(wx, y, wz, (((dx + dz) & 1) == 0) ? ivory : onyx);
                        } else {
                            b.set(wx, y, wz, AIR);
                        }
                    }
                }
            }
            // Belfry railings on 4F (Y=27) inside arches
            for (int d = -2; d <= 2; d++) {
                b.set(tcx + d, 27, tcz - 6, brickWall);
                b.set(tcx + d, 27, tcz + 6, brickWall);
                b.set(tcx - 6, 27, tcz + d, brickWall);
                b.set(tcx + 6, 27, tcz + d, brickWall);
            }
            // 1F Suit inlay on floor Y=2
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    if (Math.abs(dx) + Math.abs(dz) <= 3) {
                        b.set(tcx + dx, 2, tcz + dz, suit);
                    }
                }
            }
            // Chandeliers on 1F, 2F, 3F, 4F
            b.set(tcx, 9, tcz, lamp);
            b.set(tcx, 17, tcz, lamp);
            b.set(tcx, 25, tcz, lamp);
            b.set(tcx, 33, tcz, lamp);

            // Cut exact corridor-aligned 1F & 2F doorways connecting seamlessly to Cloister
            // Corridors & Ramparts
            int dxTowardX = (tcx < CX) ? 1 : -1;
            int dzTowardZ = (tcz < 80) ? 1 : -1;
            int ox = -dxTowardX;
            int oz = -dzTowardZ;
            int hDz0 = (tcz == 11) ? -3 : -1;
            int hDz1 = (tcz == 11) ? -1 : 1;
            int vDx0 = (tcx == 9) ? -3 : 1;
            int vDx1 = (tcx == 9) ? -1 : 3;
            // Toward horizontal wall (North/South cloisters Z=8..10 or Z=154..156)
            int hxA = tcx + dxTowardX * 6;
            int hxB = tcx + dxTowardX * 7;
            b.fill(Math.min(hxA, hxB), 3, tcz + hDz0, Math.max(hxA, hxB), 7, tcz + hDz1, AIR);
            b.fill(Math.min(hxA, hxB), 11, tcz + hDz0, Math.max(hxA, hxB), 14, tcz + hDz1, AIR);
            // Clear adjacent rampart parapet so 2F exit is unobstructed
            b.fill(tcx + dxTowardX * 8, 11, tcz + hDz0, tcx + dxTowardX * 8, 13, tcz + hDz1, AIR);
            // Toward vertical wall (West/East cloisters X=6..8 or X=128..130)
            int vzA = tcz + dzTowardZ * 6;
            int vzB = tcz + dzTowardZ * 7;
            b.fill(tcx + vDx0, 3, Math.min(vzA, vzB), tcx + vDx1, 7, Math.max(vzA, vzB), AIR);
            b.fill(tcx + vDx0, 11, Math.min(vzA, vzB), tcx + vDx1, 14, Math.max(vzA, vzB), AIR);
            b.fill(tcx + vDx0, 11, tcz + dzTowardZ * 8, tcx + vDx1, 13, tcz + dzTowardZ * 8, AIR);

            // Stacked 3-Level Non-Blocking 2-Wide L-Shaped Corner Stairwell
            // (1F->2F->3F->4F):
            // Occupies strictly the (ox, oz) outer corner — NEVER crosses any doorway OR
            // any window!
            Direction run1Dir = ox > 0 ? Direction.EAST : Direction.WEST;
            Direction run1BackDir = ox > 0 ? Direction.WEST : Direction.EAST;
            Direction run2Dir = oz < 0 ? Direction.SOUTH : Direction.NORTH;
            Direction run2BackDir = oz < 0 ? Direction.NORTH : Direction.SOUTH;
            for (int floorBaseY : new int[] { 3, 11, 19 }) {
                int topFloorY = floorBaseY + 7;
                // Run 1: 4 steps rising floorBaseY .. floorBaseY+3 along oz wall
                for (int s = 0; s < 4; s++) {
                    int sx = tcx + ox * s;
                    int sy = floorBaseY + s;
                    for (int w = 4; w <= 5; w++) {
                        int sz = tcz + oz * w;
                        if (s > 0) {
                            if (floorBaseY == 3) {
                                b.fill(sx, 3, sz, sx, sy - 1, sz, stoneBricks);
                            } else {
                                b.set(sx, sy - 1, sz,
                                        stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), run1BackDir, Half.TOP));
                            }
                        }
                        b.set(sx, sy, sz, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), run1Dir, Half.BOTTOM));
                        b.fill(sx, sy + 1, sz, sx, Math.min(topFloorY + 3, sy + 4), sz, AIR);
                        if (s >= 1) {
                            b.set(sx, topFloorY, sz, AIR);
                        }
                    }
                }
                // 2x2 Corner Landing at floorBaseY + 3 (Y = 6, 14, 22)
                for (int lx = 4; lx <= 5; lx++) {
                    for (int lz = 4; lz <= 5; lz++) {
                        int px = tcx + ox * lx;
                        int pz = tcz + oz * lz;
                        if (floorBaseY == 3) {
                            b.fill(px, 3, pz, px, floorBaseY + 2, pz, stoneBricks);
                        }
                        b.set(px, floorBaseY + 3, pz, ivory);
                        b.fill(px, floorBaseY + 4, pz, px, topFloorY + 3, pz, AIR);
                    }
                }
                // Run 2: 4 steps rising floorBaseY+4 .. topFloorY heading back toward center
                for (int s = 0; s < 4; s++) {
                    int sz = tcz + oz * (3 - s);
                    int sy = floorBaseY + 4 + s;
                    for (int w = 4; w <= 5; w++) {
                        int sx = tcx + ox * w;
                        b.set(sx, sy, sz, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), run2Dir, Half.BOTTOM));
                        b.set(sx, sy - 1, sz, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), run2BackDir, Half.TOP));
                        if (s <= 2) {
                            b.set(sx, topFloorY, sz, AIR);
                        }
                        b.fill(sx, sy + 1, sz, sx, Math.min(topFloorY + 3, sy + 3), sz, AIR);
                    }
                }
                // Safety railings framing the stairwell cutout on upper floor (keep
                // arrival/departure open!)
                int railY = topFloorY + 1;
                b.set(tcx + ox * 3, railY, tcz + oz * 3, brickWall);
                for (int rw = 1; rw <= 2; rw++) {
                    b.set(tcx + ox * 3, railY, tcz + oz * rw, brickWall);
                }
                for (int rw = 1; rw <= 2; rw++) {
                    b.set(tcx + ox * rw, railY, tcz + oz * 3, brickWall);
                }
            }
            // Watertight Hollow Pyramid Spire (Y=34..52, rOuter tapers 7 -> 0, rInner =
            // max(0, rOuter - 2))
            for (int y = 34; y <= 49; y++) {
                int rOuter = Math.max(1, 7 - (y - 34) / 2);
                int rInner = Math.max(0, rOuter - 2);
                for (int dx = -rOuter; dx <= rOuter; dx++) {
                    for (int dz = -rOuter; dz <= rOuter; dz++) {
                        int m = Math.max(Math.abs(dx), Math.abs(dz));
                        if (m >= rInner) {
                            b.set(tcx + dx, y, tcz + dz, ((y % 4 == 0) ? gold : ((y % 2 == 0) ? crimson : ivory)));
                        } else {
                            b.set(tcx + dx, y, tcz + dz, AIR);
                        }
                    }
                }
            }
            // Hang 4F chandelier solidly from the hollow pyramid spire interior apex (no
            // floating lamp!)
            b.fill(tcx, 35, tcz, tcx, 44, tcz, onyxPillar);
            b.set(tcx, 34, tcz, gold);
            b.set(tcx, 50, tcz, suit);
            b.set(tcx, 51, tcz, gold);
            b.set(tcx, 52, tcz, lamp);
        }

        // ==================== 5. Forecourt West: Walkable Queen's Rose Labyrinth
        // (X=20..56, Z=27..63) ====================
        int lcx = 38, lcz = 45;
        for (int r : new int[] { 18, 14, 10, 6 }) {
            for (int x = lcx - r; x <= lcx + r; x++) {
                b.fill(x, 3, lcz - r, x, 5, lcz - r, hedge);
                b.fill(x, 3, lcz + r, x, 5, lcz + r, hedge);
            }
            for (int z = lcz - r; z <= lcz + r; z++) {
                b.fill(lcx - r, 3, z, lcx - r, 5, z, hedge);
                b.fill(lcx + r, 3, z, lcx + r, 5, z, hedge);
            }
        }
        // Carve alternating 3-wide solvable entrance gaps
        b.fill(lcx + 18, 3, lcz - 1, lcx + 18, 5, lcz + 1, AIR); // Outer East entry
        b.fill(lcx - 1, 3, lcz - 14, lcx + 1, 5, lcz - 14, AIR); // Ring 14 North gap
        b.fill(lcx - 10, 3, lcz - 1, lcx - 10, 5, lcz + 1, AIR); // Ring 10 West gap
        b.fill(lcx - 1, 3, lcz + 6, lcx + 1, 5, lcz + 6, AIR); // Ring 6 South gap
        b.fill(lcx + 6, 3, lcz - 1, lcx + 6, 5, lcz + 1, AIR); // Bonus East shortcut
        // Plant roses strictly on grass inside labyrinth walkways
        for (int x = 22; x <= 54; x += 2) {
            for (int z = 29; z <= 61; z += 4) {
                if (b.get(x, 3, z) == AIR && b.get(x, 2, z) != null
                        && b.get(x, 2, z).is(ModBlocks.WONDERLAND_GRASS_BLOCK.get())) {
                    b.set(x, 3, z, allRoses[(x + z) % 3]);
                }
            }
        }
        // Center Octagonal Painted-Rose Fountain Gazebo at (38, 45)
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 <= 28) {
                    b.set(lcx + dx, 2, lcz + dz, (((dx + dz) & 1) == 0) ? ivory : onyx);
                    b.fill(lcx + dx, 3, lcz + dz, lcx + dx, 10, lcz + dz, AIR);
                    if (d2 <= 6 && d2 >= 1) {
                        b.set(lcx + dx, 2, lcz + dz, water);
                    }
                }
            }
        }
        b.fill(lcx, 3, lcz, lcx, 5, lcz, ivoryPillar);
        b.set(lcx, 6, lcz, water);
        for (int[] pOff : new int[][] { { -4, -2 }, { -4, 2 }, { 4, -2 }, { 4, 2 }, { -2, -4 }, { 2, -4 }, { -2, 4 },
                { 2, 4 } }) {
            b.fill(lcx + pOff[0], 3, lcz + pOff[1], lcx + pOff[0], 9, lcz + pOff[1], ivoryPillar);
        }
        for (int y = 10; y <= 14; y++) {
            int rr = 5 - (y - 10);
            for (int dx = -rr; dx <= rr; dx++) {
                for (int dz = -rr; dz <= rr; dz++) {
                    if (dx * dx + dz * dz <= rr * rr + 1) {
                        b.set(lcx + dx, y, lcz + dz, (y % 2 == 0) ? crimson : ivory);
                    }
                }
            }
        }
        b.set(lcx, 15, lcz, lamp);

        // ==================== 6. Forecourt East: Royal Croquet Court & Tea Pavilion
        // (X=80..116, Z=24..64) ====================
        for (int x = 80; x <= 116; x++) {
            b.fill(x, 3, 24, x, 4, 24, hedge);
            b.fill(x, 3, 64, x, 4, 64, hedge);
        }
        for (int z = 24; z <= 64; z++) {
            b.fill(80, 3, z, 80, 4, z, hedge);
            b.fill(116, 3, z, 116, 4, z, hedge);
        }
        b.fill(80, 3, 41, 80, 4, 47, AIR); // West wide opening
        b.fill(95, 3, 64, 101, 4, 64, AIR); // South wide opening
        // Grass-backed rose borders
        for (int x = 82; x <= 114; x += 2) {
            if (b.get(x, 2, 26).is(ModBlocks.WONDERLAND_GRASS_BLOCK.get()))
                b.set(x, 3, 26, allRoses[x % 3]);
            if (b.get(x, 2, 62).is(ModBlocks.WONDERLAND_GRASS_BLOCK.get()))
                b.set(x, 3, 62, allRoses[(x + 1) % 3]);
        }
        // 6 Golden-Crimson Croquet Wicket Arches
        for (int[] wk : new int[][] { { 86, 30 }, { 110, 30 }, { 86, 44 }, { 110, 44 }, { 86, 58 }, { 110, 58 } }) {
            b.fill(wk[0] - 2, 3, wk[1], wk[0] - 2, 5, wk[1], gold);
            b.fill(wk[0] + 2, 3, wk[1], wk[0] + 2, 5, wk[1], gold);
            b.fill(wk[0] - 2, 6, wk[1], wk[0] + 2, 6, wk[1], crimson);
        }
        // Croquet Viewing Tea Pavilion (X=92..104, Z=38..50, Y=3..15, center 98,44)
        for (int x = 92; x <= 104; x++) {
            for (int z = 38; z <= 50; z++) {
                b.set(x, 3, z, (((x + z) & 1) == 0) ? ivory : onyx);
                b.fill(x, 4, z, x, 9, z, AIR);
            }
        }
        for (int i = -1; i <= 1; i++) {
            b.set(98 + i, 3, 37, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(98 + i, 3, 51, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            b.set(91, 3, 44 + i, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(105, 3, 44 + i, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.WEST, Half.BOTTOM));
        }
        for (int[] cp : new int[][] { { 93, 39 }, { 103, 39 }, { 93, 49 }, { 103, 49 } }) {
            b.fill(cp[0], 4, cp[1], cp[0], 9, cp[1], ivoryPillar);
        }
        b.fill(96, 4, 43, 100, 4, 45, planks);
        b.set(98, 5, 44, cake);
        b.set(96, 5, 44, sporeLamp);
        b.set(100, 5, 44, sporeLamp);
        for (int x = 96; x <= 100; x += 2) {
            b.set(x, 4, 41, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(x, 4, 47, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
        }
        for (int y = 10; y <= 14; y++) {
            int off = y - 10;
            for (int x = 92 + off; x <= 104 - off; x++) {
                for (int z = 38 + off; z <= 50 - off; z++) {
                    b.set(x, y, z, (y % 2 == 0) ? crimson : ivory);
                }
            }
        }
        b.set(98, 15, 44, lamp);

        // ==================== 7. Grand Palace Plinth & Sweeping Staircase (X=14..122,
        // Z=76..146, Y=3..4) ====================
        b.fill(14, 3, 76, 122, 3, 146, stoneBricks);
        for (int x = 14; x <= 122; x++) {
            for (int z = 76; z <= 146; z++) {
                b.set(x, 4, z, ((((Math.floorDiv(x - 67, 3) + Math.floorDiv(z, 3)) & 1) == 0) ? ivory : onyx));
            }
        }
        // Inlaid 9x9 Four-Suit Floor Mosaics inside Cathedral Quadrants
        int[][] mosaics = { { 48, 96 }, { 88, 96 }, { 48, 124 }, { 88, 124 } };
        for (int m = 0; m < 4; m++) {
            for (int dx = -4; dx <= 4; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    if (Math.abs(dx) == 4 || Math.abs(dz) == 4) {
                        b.set(mosaics[m][0] + dx, 4, mosaics[m][1] + dz, gold);
                    } else if (Math.abs(dx) + Math.abs(dz) <= 3) {
                        b.set(mosaics[m][0] + dx, 4, mosaics[m][1] + dz, suitBlocks[m]);
                    }
                }
            }
        }
        // Wide 25-block Grand Palace Staircase (X=56..80, Z=74..75)
        for (int x = 56; x <= 80; x++) {
            b.set(x, 3, 74, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(x, 3, 75, stoneBricks);
            b.set(x, 4, 75, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.fill(x, 4, 74, x, 6, 74, AIR);
            b.fill(x, 5, 75, x, 7, 75, AIR);
        }

        // ==================== 8. Monumental Portico (X=44..92, Z=76..79, Y=5..36)
        // ====================
        b.fill(44, 5, 76, 92, 24, 79, AIR);
        for (int colX : new int[] { 46, 54, 60, 75, 81, 89 }) {
            b.fill(colX, 5, 76, colX + 1, 24, 77, ivoryPillar);
            b.fill(colX, 5, 76, colX + 1, 5, 77, gold);
            b.fill(colX, 24, 76, colX + 1, 24, 77, gold);
        }
        // Entablature & Sculpted Hollow Triangular Pediment (interior gallery behind
        // front facade Z=76)
        b.fill(44, 25, 76, 92, 26, 79, ivory);
        b.fill(44, 27, 76, 92, 27, 79, crimson);
        for (int py = 28; py <= 35; py++) {
            int half = Math.max(2, 24 - (py - 28) * 3);
            b.fill(CX - half, py, 76, CX + half, py, 79, (py == 35) ? gold : ivory);
            if (py >= 29 && py <= 33 && half >= 6) {
                b.fill(CX - half + 2, py, 76, CX + half - 2, py, 76, crimson);
            }
            // Hollow rear gallery inside pediment so it never forms a solid 6x6x6 block
            // mass with Z=80..81
            if (py <= 33 && half >= 5) {
                b.fill(CX - half + 3, py, 77, CX + half - 3, py, 79, AIR);
            }
        }
        b.fill(46, 26, 77, 90, 27, 79, AIR);
        for (int lx = 50; lx <= 86; lx += 12) {
            b.set(lx, 26, 78, lamp);
        }
        b.fill(CX - 2, 30, 76, CX + 2, 32, 76, heart);
        b.set(CX, 36, 77, lamp);

        // ==================== 9. Central Vaulted Throne & Trial Cathedral (X=30..106,
        // Z=80..146) ====================
        // Clear interior arena volume (X=32..104, Z=82..144, Y=5..38)
        b.fill(32, 5, 82, 104, 38, 144, AIR);
        // Thick 2-block North & South Cathedral Walls (Z=80..81 & Z=145..146, Y=5..38)
        for (int x = 30; x <= 106; x++) {
            boolean portal = (x >= 62 && x <= 74);
            boolean frameN = (x == 30 || x == 31 || x == 40 || x == 50 || x == 60 || x == 61
                    || x == 75 || x == 76 || x == 86 || x == 96 || x == 105 || x == 106);
            boolean winN = !frameN && ((x >= 33 && x <= 57 && (x - 30) % 10 >= 3 && (x - 30) % 10 <= 7)
                    || (x >= 79 && x <= 103 && (106 - x) % 10 >= 3 && (106 - x) % 10 <= 7));
            boolean winRose = (x >= 60 && x <= 76);
            int portalDx = Math.abs(x - CX);
            for (int y = 5; y <= 38; y++) {
                // North facade with symmetrical sculpted archway flush to Portico ceiling
                // (Y=24)
                BlockState nSt;
                if (portal) {
                    if (y <= 19) {
                        nSt = AIR;
                    } else if (y == 20) {
                        nSt = (portalDx == 6) ? crimson : AIR;
                    } else if (y == 21) {
                        nSt = (portalDx >= 5) ? crimson : ((portalDx == 4) ? gold : AIR);
                    } else if (y == 22) {
                        nSt = (portalDx >= 4) ? crimson : ((portalDx >= 2) ? gold : AIR);
                    } else if (y == 23) {
                        nSt = (portalDx == 0) ? heart : ((portalDx <= 2) ? gold : ivory);
                    } else if (y == 24) {
                        nSt = crimson;
                    } else {
                        nSt = (y % 8 == 0) ? crimson : ivory;
                    }
                } else {
                    boolean outerUncoveredBay = (x <= 39 || x >= 97);
                    boolean nWinGlass = winN && ((y >= 8 && y <= 22) || (outerUncoveredBay && y >= 26 && y <= 34));
                    nSt = frameN ? ivoryPillar : (nWinGlass ? glass : ((y % 8 == 0) ? crimson : ivory));
                }
                b.set(x, y, 80, nSt);
                b.set(x, y, 81, nSt);
                // South throne facade with story-aligned side lancets & grand stained
                // rose-window behind throne
                boolean sBayGlass = winN && ((y >= 9 && y <= 14) || (y >= 19 && y <= 30));
                boolean roseGlass = !frameN && winRose && (y >= 19 && y <= 34);
                BlockState sSt = frameN ? onyxPillar
                        : ((roseGlass || sBayGlass) ? glass : ((y % 8 == 0) ? crimson : ivory));
                b.set(x, y, 145, sSt);
                b.set(x, y, 146, sSt);
            }
        }
        // Symmetrical interior Royal Heart Crest relief facing the Cathedral nave
        // (Z=81, Y=27..33)
        for (int x = 65; x <= 71; x++) {
            for (int y = 27; y <= 33; y++) {
                boolean border = (x == 65 || x == 71 || y == 27 || y == 33);
                if (border) {
                    b.set(x, y, 81, (y == 30 && (x == 65 || x == 71)) ? lamp : gold);
                } else {
                    boolean emblem = (x == CX && y >= 29 && y <= 31) || (y == 30 && Math.abs(x - CX) <= 1);
                    b.set(x, y, 81, emblem ? heart : crimson);
                }
            }
        }
        // Thick 2-block West & East Cathedral Walls (X=30..31 & X=105..106, Z=80..146,
        // Y=5..38)
        // Uniform upper clerestory windows cleanly above aisle roofs (no notched
        // L-windows or vertical slits!)
        for (int z = 80; z <= 146; z++) {
            boolean rib = ((z - 80) % 10 == 0 || z == 146);
            boolean win = !rib && z >= 83 && z <= 137 && ((z - 80) % 10 >= 3 && (z - 80) % 10 <= 7);
            for (int y = 5; y <= 38; y++) {
                boolean isGlass = win && (y >= 31 && y <= 36);
                BlockState st = rib ? ivoryPillar : (isGlass ? glass : ((y % 8 == 0) ? crimson : ivory));
                b.set(30, y, z, st);
                b.set(31, y, z, st);
                b.set(105, y, z, st);
                b.set(106, y, z, st);
            }
        }

        // Flush 2nd-Floor Colonnaded Royal Galleries (starts at Z=99 so Z=82..86 forms
        // a spacious 5-block north landing!)
        for (int z = 99; z <= 144; z++) {
            b.fill(32, 16, z, 38, 16, z, (((z & 1) == 0) ? ivory : onyx));
            b.fill(98, 16, z, 104, 16, z, (((z & 1) == 0) ? ivory : onyx));
            b.set(38, 17, z, brickWall);
            b.set(98, 17, z, brickWall);
            boolean isGalleryCol = (z == 99 || z == 104 || z == 110 || z == 120 || z == 130 || z == 140 || z == 144);
            if (isGalleryCol) {
                b.fill(38, 5, z, 38, 15, z, ivoryPillar);
                b.fill(98, 5, z, 98, 15, z, ivoryPillar);
                b.set(38, 18, z, gold);
                b.set(38, 19, z, lamp);
                b.set(98, 18, z, gold);
                b.set(98, 19, z, lamp);
            } else if (z == 100 || z == 105 || z == 109 || z == 111 || z == 119 || z == 121 || z == 129 || z == 131
                    || z == 139 || z == 141) {
                b.set(38, 15, z, ivory);
                b.set(98, 15, z, ivory);
            }
        }
        // North gallery edge railings flanking the open 5-wide stair landings (X=32..36
        // & X=100..104 remain open!)
        b.set(37, 17, 99, brickWall);
        b.set(99, 17, 99, brickWall);

        // Twin 5-wide Grand Interior Staircases shifted south to Z=87..98 (leaves wide
        // 5-block walkway Z=82..86!)
        for (int s = 0; s < 12; s++) {
            int y = 5 + s;
            int z = 87 + s;
            for (int dx = 0; dx < 5; dx++) {
                b.set(32 + dx, y, z, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
                b.set(100 + dx, y, z, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
                if (s > 0) {
                    b.set(32 + dx, y - 1, z, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.NORTH, Half.TOP));
                    b.set(100 + dx, y - 1, z, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.NORTH, Half.TOP));
                }
            }
            // Stepped inner stringer balustrades beside grand staircases
            b.fill(37, 5, z, 37, y, z, ivory);
            b.set(37, y + 1, z, brickWall);
            b.fill(99, 5, z, 99, y, z, ivory);
            b.set(99, y + 1, z, brickWall);
        }
        // Golden lamp newel posts at foot of both grand staircases
        b.set(37, 6, 87, gold);
        b.set(37, 7, 87, lamp);
        b.set(99, 6, 87, gold);
        b.set(99, 7, 87, lamp);

        // Royal Red Carpet runner inside Cathedral stopping cleanly at Z=119 before
        // Trial Altar (68, 5, 120)
        for (int z = 76; z <= 119; z++) {
            for (int x = CX - 2; x <= CX + 2; x++) {
                b.set(x, 5, z, redCarpet);
            }
        }

        // Grand Hanging Cathedral Chandeliers
        for (int[] ch : new int[][] { { 50, 96 }, { 86, 96 }, { 50, 118 }, { 86, 118 }, { 68, 96 } }) {
            b.fill(ch[0], 31, ch[1], ch[0], 38, ch[1], onyxPillar);
            b.fill(ch[0] - 1, 30, ch[1] - 1, ch[0] + 1, 30, ch[1] + 1, gold);
            b.set(ch[0], 29, ch[1], lamp);
        }

        // ==================== 10. West Banquet Hall (X=14..29) & East Hall of Mirrors
        // (X=107..122) ====================
        for (int side = 0; side < 2; side++) {
            boolean isWest = (side == 0);
            int wx0 = isWest ? 14 : 107;
            int wx1 = isWest ? 29 : 122;
            int outerX = isWest ? 14 : 121;
            int innerStart = isWest ? 16 : 107;
            int innerEnd = isWest ? 29 : 120;

            b.fill(innerStart, 5, 86, innerEnd, 24, 140, AIR);
            // Outer 2-thick wing walls (Z=84..85, Z=141..142, outer X)
            for (int z = 84; z <= 142; z++) {
                boolean win = ((z - 84) % 8 >= 2 && (z - 84) % 8 <= 5);
                for (int y = 5; y <= 24; y++) {
                    boolean wingGlass = win && ((y >= 8 && y <= 13) || (y >= 18 && y <= 22));
                    BlockState st = wingGlass ? glass : ((y % 6 == 0) ? crimson : ivory);
                    b.set(outerX, y, z, st);
                    b.set(outerX + 1, y, z, st);
                }
            }
            for (int x = wx0; x <= wx1; x++) {
                boolean win = (Math.abs(x - (wx0 + wx1) / 2) <= 2);
                for (int y = 5; y <= 24; y++) {
                    boolean wingGlass = win && ((y >= 8 && y <= 13) || (y >= 18 && y <= 22));
                    BlockState st = wingGlass ? glass : ((y % 6 == 0) ? crimson : ivory);
                    b.set(x, y, 84, st);
                    b.set(x, y, 85, st);
                    b.set(x, y, 141, st);
                    b.set(x, y, 142, st);
                }
            }
            // Open 1F (5x7) & 2F (5x5) archways centered at Z=105 and Z=125 — cleanly
            // BETWEEN Cathedral ribs (100/110, 120/130)!
            int archX0 = isWest ? 30 : 105;
            for (int az : new int[] { 105, 125 }) {
                // Solid framed jambs & lintels so portals never cut raw glass or ribs
                b.fill(archX0, 5, az - 3, archX0 + 1, 22, az - 3, ivoryPillar);
                b.fill(archX0, 5, az + 3, archX0 + 1, 22, az + 3, ivoryPillar);
                b.fill(archX0, 5, az - 2, archX0 + 1, 11, az + 2, AIR);
                b.fill(archX0, 12, az - 2, archX0 + 1, 15, az + 2, crimson);
                b.fill(archX0, 12, az, archX0 + 1, 12, az, gold);
                b.fill(archX0, 16, az - 2, archX0 + 1, 16, az + 2, ivory);
                b.fill(archX0, 17, az - 2, archX0 + 1, 21, az + 2, AIR);
                b.fill(archX0, 22, az - 3, archX0 + 1, 22, az + 3, crimson);
            }
            // 2F Minstrel Mezzanine perimeter balcony (Y=16, railing Y=17) with strictly
            // symmetrical 3 & 3 walkways
            int atriumX0 = isWest ? 20 : 111;
            int atriumX1 = isWest ? 25 : 116;
            int atriumZ0 = 91;
            int atriumZ1 = 135;
            for (int x = innerStart; x <= innerEnd; x++) {
                for (int z = 86; z <= 140; z++) {
                    boolean atrium = (x >= atriumX0 && x <= atriumX1 && z >= atriumZ0 && z <= atriumZ1);
                    if (!atrium) {
                        b.set(x, 16, z, (((x + z) & 1) == 0) ? ivory : onyx);
                        boolean edge = (x == atriumX0 - 1 || x == atriumX1 + 1 || z == atriumZ0 - 1
                                || z == atriumZ1 + 1);
                        if (edge && x >= atriumX0 - 1 && x <= atriumX1 + 1 && z >= atriumZ0 - 1 && z <= atriumZ1 + 1) {
                            b.set(x, 17, z, brickWall);
                        }
                    }
                }
            }
            // Watertight Flush Lean-To Half-Hipped Basilica Aisle Roof (Y=25..30, abuts
            // Cathedral flush at X=29 / X=107!)
            for (int ry = 25; ry <= 30; ry++) {
                int step = ry - 25;
                int xA = isWest ? Math.min(27, 14 + step * 2) : 107;
                int xB = isWest ? 29 : Math.max(109, 122 - step * 2);
                int zA = 84 + step;
                int zB = 142 - step;
                for (int x = xA; x <= xB; x++) {
                    for (int z = zA; z <= zB; z++) {
                        boolean isSlopeRim = isWest
                                ? (x <= xA + 1 || z <= zA + 1 || z >= zB - 1 || ry == 30)
                                : (x >= xB - 1 || z <= zA + 1 || z >= zB - 1 || ry == 30);
                        if (isSlopeRim) {
                            b.set(x, ry, z, (ry % 2 == 0) ? crimson : ivory);
                        } else {
                            b.set(x, ry, z, AIR);
                        }
                    }
                }
            }
            // Grounded chandeliers hung from the aisle roof structure (no floating lamps!)
            int midWingX = (wx0 + wx1) / 2;
            for (int cz : new int[] { 98, 114, 130 }) {
                b.set(midWingX, 23, cz, lamp);
                b.set(midWingX, 24, cz, gold);
                for (int sy = 25; sy <= 30; sy++) {
                    BlockState above = b.get(midWingX, sy, cz);
                    if (above != null && !above.isAir()) {
                        break;
                    }
                    b.set(midWingX, sy, cz, onyxPillar);
                }
            }
        }
        // West Wing Furnishing: 32-block Royal Banquet Table + Cakes + Chairs +
        // Treasury Chest (22, 5, 136)
        b.fill(21, 5, 92, 23, 5, 123, planks);
        for (int z = 92; z <= 123; z += 4) {
            b.set(22, 6, z, cake);
            b.set(22, 6, Math.min(123, z + 2), sporeLamp);
            b.set(20, 5, z, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(24, 5, z, stairs(ModBlocks.TUMTUM_STAIRS.get(), Direction.WEST, Half.BOTTOM));
        }
        b.fill(21, 5, 137, 23, 5, 137, gold);
        b.set(22, 5, 136, chestN);
        b.set(22, 6, 136, AIR);

        // East Wing Furnishing: Gilded Looking-Glass Mirrors + 4-Suit Honor Podiums +
        // Treasury Chest (114, 5, 136)
        for (int mz : new int[] { 94, 108, 122 }) {
            b.fill(119, 6, mz - 3, 119, 14, mz + 3, gold);
            b.fill(119, 7, mz - 2, 119, 13, mz + 2, glass);
            b.set(114, 5, mz, onyxPillar);
            b.set(114, 6, mz, suitBlocks[(mz / 14) % 4]);
            b.set(114, 7, mz, lamp);
        }
        b.fill(113, 5, 137, 115, 5, 137, gold);
        b.set(114, 5, 136, chestN);
        b.set(114, 6, 136, AIR);

        // ==================== 11. Focal Altar, Monumental Throne Dais & Cathedral
        // Vaults ====================
        // Unbreakable Trial Altar at (68, 5, 120)
        b.set(CX, 5, 120, ModBlocks.QUEEN_TRIAL_ALTAR.get().defaultBlockState());

        // 3-Tier Heart Sovereign Throne Dais (flush to South wall Z=144, Y=5..7)
        b.fill(52, 5, 128, 84, 5, 144, onyx);
        b.fill(55, 6, 130, 81, 6, 144, crimson);
        b.fill(58, 7, 132, 78, 7, 144, gold);
        for (int x = 58; x <= 78; x++) {
            b.set(x, 5, 127, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(x, 6, 129, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(x, 7, 131, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
        }
        // Golden Sovereign Baldachin Canopy (all 4 pillars grounded continuously from
        // Y=5..25!)
        for (int[] bp : new int[][] { { 62, 138 }, { 74, 138 }, { 62, 143 }, { 74, 143 } }) {
            b.fill(bp[0], 5, bp[1], bp[0], 25, bp[1], gold);
            b.set(bp[0], 8, bp[1], onyxPillar);
        }
        b.fill(62, 25, 138, 74, 26, 143, crimson);
        b.fill(64, 27, 139, 72, 27, 142, gold);
        // Grand Multi-Block Heart Sovereign Throne resting solidly on Y=7 dais (keeps
        // Queen spawn (68,8,134) clear!)
        b.fill(65, 8, 137, 71, 8, 141, crimson);
        b.fill(67, 8, 137, 69, 8, 140, gold);
        for (int x = 66; x <= 70; x++) {
            b.set(x, 8, 136, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
        }
        for (int z = 137; z <= 140; z++) {
            b.set(64, 8, z, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.EAST, Half.BOTTOM));
            b.set(72, 8, z, stairs(ModBlocks.IVORY_CHESS_STAIRS.get(), Direction.WEST, Half.BOTTOM));
        }
        // 3-wide cushioned royal seat & sculpted onyx/gold armrests
        b.fill(67, 9, 139, 69, 9, 139, heart);
        for (int x = 67; x <= 69; x++) {
            b.set(x, 9, 138, stairs(ModBlocks.ONYX_CHESS_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
        }
        for (int ax : new int[] { 66, 70 }) {
            b.set(ax, 9, 138, gold);
            b.set(ax, 10, 138,
                    ModBlocks.ONYX_CHESS_SLAB.get().defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
            b.fill(ax, 9, 139, ax, 10, 139, onyxPillar);
            b.set(ax, 11, 139, gold);
            b.set(ax, 12, 139, lamp);
        }
        // Sculpted 3D Ruby-Heart & Golden Crown Backrest (Y=9..18, Z=140..141)
        b.fill(65, 9, 141, 71, 16, 141, onyx);
        for (int px : new int[] { 65, 71 }) {
            b.fill(px, 9, 140, px, 15, 140, onyxPillar);
            b.set(px, 16, 140, gold);
            b.set(px, 17, 140, lamp);
        }
        b.fill(66, 9, 140, 70, 14, 140, heart);
        b.fill(66, 9, 140, 66, 10, 140, onyx);
        b.fill(70, 9, 140, 70, 10, 140, onyx);
        b.set(66, 15, 140, heart);
        b.set(67, 15, 140, heart);
        b.set(68, 15, 140, gold);
        b.set(69, 15, 140, heart);
        b.set(70, 15, 140, heart);
        // 3-pointed Sovereign Crown Crest + hanging baldachin royal lamp
        b.fill(66, 16, 141, 66, 17, 141, gold);
        b.fill(68, 16, 140, 68, 17, 141, gold);
        b.fill(70, 16, 141, 70, 17, 141, gold);
        b.set(CX, 18, 140, lamp);
        b.set(CX, 24, 140, lamp);

        // Twin Cathedral Treasury Chests at (44, 5, 138) & (92, 5, 138)
        for (int cxPos : new int[] { 44, 92 }) {
            b.fill(cxPos - 2, 5, 139, cxPos + 2, 10, 139, gold);
            b.set(cxPos - 2, 5, 138, onyxPillar);
            b.set(cxPos + 2, 5, 138, onyxPillar);
            b.set(cxPos, 5, 138, chestN);
            b.set(cxPos, 6, 138, AIR);
            b.set(cxPos - 2, 6, 138, lamp);
            b.set(cxPos + 2, 6, 138, lamp);
        }

        // Royal Sovereign 0.5x Keyhole Vault beneath West Cathedral Gallery (X=32..38,
        // Y=5..15, Z=131..139)
        // Leaves gallery columns at Z=130 and Z=140 completely intact and panels
        // cleanly up to Y=16 soffit!
        b.fill(32, 5, 131, 38, 15, 131, crimson);
        b.fill(32, 5, 139, 38, 15, 139, crimson);
        b.fill(38, 5, 131, 38, 15, 139, gold);
        for (int vz = 132; vz <= 138; vz++) {
            b.fill(38, 10, vz, 38, 14, vz, (vz % 2 == 0) ? ivory : crimson);
        }
        b.set(38, 7, 135, heart);
        b.fill(32, 9, 131, 38, 9, 139, ivory);
        b.fill(32, 5, 132, 37, 8, 138, AIR);
        b.fill(32, 10, 132, 37, 15, 138, AIR);
        b.set(35, 8, 135, lamp);
        b.set(33, 5, 135, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.EAST));
        b.set(33, 6, 135, AIR);
        b.set(38, 5, 135, ModBlocks.WONDERLAND_KEYHOLE_DOOR.get().defaultBlockState()
                .setValue(com.sakurarina.sakuramemorial.block.WonderlandKeyholeDoorBlock.FACING, Direction.EAST)
                .setValue(StructureProtectedBlock.FROM_STRUCTURE, true));
        b.set(39, 5, 135, AIR);
        b.set(39, 6, 135, AIR);

        // ==================== 12. Watertight Ribbed Cathedral Vault (Y=39..50) &
        // 96-Block Crown Spire ====================
        int domeCx = CX;
        int domeCz = 120;
        for (int y = 39; y <= 50; y++) {
            int step = (y - 39) * 2;
            int xMin = 30 + Math.min(step, 26);
            int xMax = 106 - Math.min(step, 26);
            int zMin = 80 + Math.min(step, 24);
            int zMax = 146 - Math.min(step, 24);
            for (int x = xMin; x <= xMax; x++) {
                for (int z = zMin; z <= zMax; z++) {
                    int distDrumSq = (x - domeCx) * (x - domeCx) + (z - domeCz) * (z - domeCz);
                    if (y >= 46 && distDrumSq <= 121) {
                        b.set(x, y, z, AIR); // Open circular oculus feeding up into Lantern Drum
                        continue;
                    }
                    boolean shell = (y == 50) || (x <= xMin + 2 || x >= xMax - 2 || z <= zMin + 2 || z >= zMax - 2);
                    if (shell) {
                        b.set(x, y, z, (y % 3 == 0) ? crimson : ((x == domeCx || z == domeCz) ? gold : ivory));
                    } else {
                        b.set(x, y, z, AIR);
                    }
                }
            }
        }
        // Circular/Octagonal Lantern Drum (rOuter=14, rInner=11, Y=46..63)
        for (int y = 46; y <= 63; y++) {
            for (int dx = -14; dx <= 14; dx++) {
                for (int dz = -14; dz <= 14; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d <= 14.3 && d >= 10.7) {
                        boolean win = (y >= 51 && y <= 60) && (Math.abs(dx) <= 2 || Math.abs(dz) <= 2);
                        b.set(domeCx + dx, y, domeCz + dz, win ? glass
                                : ((y == 46 || y == 50 || y == 63) ? gold : ((y % 4 == 0) ? crimson : ivory)));
                    } else if (d < 10.7) {
                        b.set(domeCx + dx, y, domeCz + dz, AIR);
                    }
                }
            }
        }
        // Watertight Hollow Hemisphere Imperial Dome (Y=64..76, r=14, 2.2-thick shell)
        for (int y = 64; y <= 76; y++) {
            double dy = (y - 63) * 1.05;
            for (int dx = -14; dx <= 14; dx++) {
                for (int dz = -14; dz <= 14; dz++) {
                    double r3 = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (r3 <= 14.2 && r3 >= 11.7) {
                        boolean rib = (Math.abs(dx) <= 1 || Math.abs(dz) <= 1);
                        b.set(domeCx + dx, y, domeCz + dz, rib ? gold : (((y & 1) == 0) ? crimson : ivory));
                    } else if (r3 < 11.7) {
                        b.set(domeCx + dx, y, domeCz + dz, AIR);
                    }
                }
            }
        }
        // Golden Sovereign Crown Gallery (Y=77..82) & Giant 3D Ruby-Heart Spire
        // (Y=83..95)
        for (int y = 77; y <= 82; y++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    double d = Math.hypot(dx, dz);
                    if (d <= 5.2 && d >= 2.8) {
                        boolean point = (y >= 81) && (Math.abs(dx) <= 1 || Math.abs(dz) <= 1);
                        b.set(domeCx + dx, y, domeCz + dz, (y <= 80 || point) ? gold : AIR);
                    } else if (d < 2.8) {
                        b.set(domeCx + dx, y, domeCz + dz, (y == 77) ? gold : AIR);
                    }
                }
            }
        }
        b.fill(domeCx - 1, 78, domeCz - 1, domeCx + 1, 86, domeCz + 1, crimson);
        b.fill(domeCx, 83, domeCz, domeCx, 93, domeCz, gold);
        b.fill(domeCx - 2, 87, domeCz - 1, domeCx + 2, 90, domeCz + 1, heart);
        b.fill(domeCx - 1, 86, domeCz - 1, domeCx + 1, 86, domeCz + 1, heart);
        b.fill(domeCx - 1, 91, domeCz - 1, domeCx + 1, 91, domeCz + 1, heart);
        b.set(domeCx, 94, domeCz, gold);
        b.set(domeCx, 95, domeCz, lamp);

        // Clear all 9 resident & boss spawn footprints
        int[][] spawns = {
                { 64, 3, 18 }, { 72, 3, 18 }, { 64, 3, 46 }, { 72, 3, 46 },
                { 63, 5, 78 }, { 73, 5, 78 }, { 56, 5, 112 }, { 80, 5, 112 },
                { 68, 8, 134 }
        };
        for (int[] sp : spawns) {
            b.set(sp[0], sp[1], sp[2], AIR);
            b.set(sp[0], sp[1] + 1, sp[2], AIR);
            b.set(sp[0], sp[1] + 2, sp[2], AIR);
        }

        validateQueenCastleIntegrity(b);
        b.pruneSkyAir(15);
        return b;
    }

    /**
     * Automated anti-hollow, anti-leak, rose-soil, gallery, stair, chest, altar,
     * and spawn audit
     * executed during {@code runData}. Fails the build immediately with exact
     * coordinates on defect.
     */
    private static boolean isSideClearBeyondGlass(NbtBuilder b, BlockPos start, int dx, int dz) {
        BlockPos cur = start.offset(dx, 0, dz);
        for (int step = 0; step < 5; step++) {
            BlockState st = b.get(cur);
            if (st == null || st.isAir()) {
                return true;
            }
            if (!st.is(ModBlocks.LOOKING_GLASS_BLOCK.get())) {
                return false;
            }
            cur = cur.offset(dx, 0, dz);
        }
        return false;
    }

    private static void validateQueenCastleIntegrity(NbtBuilder b) {
        if (b.sizeX != 137 || b.sizeY != 96 || b.sizeZ != 165) {
            throw new IllegalStateException("Castle dimensions mismatch: " + b.sizeX + "x" + b.sizeY + "x" + b.sizeZ);
        }

        // 1. Every Wonderland Rose must sit on grass or soil
        for (Map.Entry<BlockPos, NbtBuilder.Entry> e : b.blocks.entrySet()) {
            Block blk = e.getValue().state().getBlock();
            if (blk == ModBlocks.WONDERLAND_WHITE_ROSE.get()
                    || blk == ModBlocks.WONDERLAND_PAINTED_ROSE.get()
                    || blk == ModBlocks.WONDERLAND_RED_ROSE.get()) {
                BlockPos p = e.getKey();
                BlockState below = b.get(p.below());
                if (below == null || (!below.is(ModBlocks.WONDERLAND_GRASS_BLOCK.get())
                        && !below.is(ModBlocks.WONDERLAND_SOIL.get()))) {
                    throw new IllegalStateException("Floating or non-soil rose at " + p + " (below=" + below + ")");
                }
            }
        }

        // 2. Zero roof leaks over enclosed interiors
        int[][] roofs = {
                { 32, 104, 82, 144 }, // Cathedral
                { 16, 28, 86, 140 }, // West Wing
                { 108, 120, 86, 140 }, // East Wing
                { 4, 14, 6, 16 }, // NW Citadel
                { 122, 132, 6, 16 }, // NE Citadel
                { 4, 14, 150, 160 }, // SW Citadel
                { 122, 132, 150, 160 }, // SE Citadel
                { 52, 60, 6, 14 }, // Gatehouse W
                { 76, 84, 6, 14 } // Gatehouse E
        };
        for (int[] box : roofs) {
            for (int x = box[0]; x <= box[1]; x++) {
                for (int z = box[2]; z <= box[3]; z++) {
                    boolean covered = false;
                    for (int y = b.sizeY - 1; y >= 19; y--) {
                        BlockState st = b.get(x, y, z);
                        if (st != null && !st.isAir()) {
                            covered = true;
                            break;
                        }
                    }
                    if (!covered) {
                        throw new IllegalStateException("Roof leak detected at (" + x + ", *, " + z + ")");
                    }
                }
            }
        }

        // 3. Zero lazy 6x6x6 solid non-air cubes at Y >= 5
        for (int y = 5; y <= b.sizeY - 6; y++) {
            for (int x = 0; x <= b.sizeX - 6; x++) {
                for (int z = 0; z <= b.sizeZ - 6; z++) {
                    boolean allSolid = true;
                    outer: for (int dx = 0; dx < 6; dx++) {
                        for (int dy = 0; dy < 6; dy++) {
                            for (int dz = 0; dz < 6; dz++) {
                                BlockState st = b.get(x + dx, y + dy, z + dz);
                                if (st == null || st.isAir() || !st.getFluidState().isEmpty()) {
                                    allSolid = false;
                                    break outer;
                                }
                            }
                        }
                    }
                    if (allSolid) {
                        throw new IllegalStateException(
                                "Lazy 6x6x6 solid block mass detected at (" + x + "," + y + "," + z + ")");
                    }
                }
            }
        }

        // 4. Corner Citadels must be hollow and contain real stairs between Y=3..26
        for (int[] cc : new int[][] { { 9, 11 }, { 127, 11 }, { 9, 155 }, { 127, 155 } }) {
            for (int cy : new int[] { 4, 12, 20, 28 }) {
                BlockState st = b.get(cc[0], cy, cc[1]);
                if (st != null && !st.isAir()) {
                    throw new IllegalStateException(
                            "Sealed tower center at (" + cc[0] + "," + cy + "," + cc[1] + "): " + st);
                }
            }
            int stairsFound = 0;
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    for (int y = 3; y <= 26; y++) {
                        BlockState st = b.get(cc[0] + dx, y, cc[1] + dz);
                        if (st != null && st.getBlock() instanceof StairBlock) {
                            stairsFound++;
                        }
                    }
                }
            }
            if (stairsFound < 40) {
                throw new IllegalStateException(
                        "Corner citadel at (" + cc[0] + "," + cc[1] + ") missing interior stairs: " + stairsFound);
            }
        }

        // 5. Flush Cathedral galleries & WallBlock railings
        for (int z = 99; z <= 134; z++) {
            for (int x = 31; x <= 38; x++) {
                BlockState floor = b.get(x, 16, z);
                if (floor == null || floor.isAir()) {
                    throw new IllegalStateException("West gallery gap/float at (" + x + ",16," + z + ")");
                }
            }
            if (!(b.get(38, 17, z) != null && b.get(38, 17, z).getBlock() instanceof WallBlock)) {
                throw new IllegalStateException("West gallery railing missing at (38,17," + z + ")");
            }
            for (int x = 98; x <= 105; x++) {
                BlockState floor = b.get(x, 16, z);
                if (floor == null || floor.isAir()) {
                    throw new IllegalStateException("East gallery gap/float at (" + x + ",16," + z + ")");
                }
            }
            if (!(b.get(98, 17, z) != null && b.get(98, 17, z).getBlock() instanceof WallBlock)) {
                throw new IllegalStateException("East gallery railing missing at (98,17," + z + ")");
            }
        }

        // 6. Altar, chests, carpet aisle & spawn clearances
        BlockState altar = b.get(68, 5, 120);
        if (altar == null || !altar.is(ModBlocks.QUEEN_TRIAL_ALTAR.get())) {
            throw new IllegalStateException("Missing QUEEN_TRIAL_ALTAR at (68,5,120)");
        }
        for (int[] cp : new int[][] { { 44, 5, 138 }, { 92, 5, 138 }, { 22, 5, 136 }, { 114, 5, 136 },
                { 33, 5, 135 } }) {
            BlockState ch = b.get(cp[0], cp[1], cp[2]);
            BlockState above = b.get(cp[0], cp[1] + 1, cp[2]);
            if (ch == null || !ch.is(Blocks.CHEST) || (above != null && !above.isAir())) {
                throw new IllegalStateException(
                        "Invalid chest or blocked lid at (" + cp[0] + "," + cp[1] + "," + cp[2] + ")");
            }
        }
        BlockState keyhole = b.get(38, 5, 135);
        if (keyhole == null || !keyhole.is(ModBlocks.WONDERLAND_KEYHOLE_DOOR.get())) {
            throw new IllegalStateException("Missing WONDERLAND_KEYHOLE_DOOR at (38,5,135)");
        }
        for (int z = 6; z <= 118; z++) {
            int checkY = z <= 73 ? 3 : (z == 74 ? 4 : (z == 75 ? 5 : 5));
            BlockState aisle = b.get(68, checkY, z);
            if (aisle != null && !aisle.isAir() && !aisle.is(Blocks.RED_CARPET)) {
                throw new IllegalStateException("Blocked center aisle at (68," + checkY + "," + z + "): " + aisle);
            }
            BlockState head = b.get(68, checkY + 1, z);
            if (head != null && !head.isAir()) {
                throw new IllegalStateException(
                        "Blocked center headroom at (68," + (checkY + 1) + "," + z + "): " + head);
            }
        }
        int[][] spawns = {
                { 64, 3, 18 }, { 72, 3, 18 }, { 64, 3, 46 }, { 72, 3, 46 },
                { 63, 5, 78 }, { 73, 5, 78 }, { 56, 5, 112 }, { 80, 5, 112 },
                { 68, 8, 134 }
        };
        for (int[] sp : spawns) {
            BlockState ground = b.get(sp[0], sp[1] - 1, sp[2]);
            if (ground == null || ground.isAir()) {
                throw new IllegalStateException("No floor under spawn (" + sp[0] + "," + sp[1] + "," + sp[2] + ")");
            }
            for (int dy = 0; dy <= 2; dy++) {
                BlockState st = b.get(sp[0], sp[1] + dy, sp[2]);
                if (st != null && !st.isAir() && !st.is(Blocks.RED_CARPET)) {
                    throw new IllegalStateException(
                            "Blocked spawn (" + sp[0] + "," + (sp[1] + dy) + "," + sp[2] + "): " + st);
                }
            }
        }

        // 7. Top stairs must remain intact StairBlocks & Gatehouse/Cathedral landings
        // must be spacious
        int[][] topStairs = {
                { 55, 10, 13 }, { 55, 10, 14 }, { 81, 10, 13 }, { 81, 10, 14 },
                { 62, 16, 7 }, { 74, 16, 7 },
                { 32, 16, 98 }, { 36, 16, 98 }, { 100, 16, 98 }, { 104, 16, 98 }
        };
        for (int[] ts : topStairs) {
            BlockState st = b.get(ts[0], ts[1], ts[2]);
            if (st == null || !(st.getBlock() instanceof StairBlock)) {
                throw new IllegalStateException(
                        "Missing top stair at (" + ts[0] + "," + ts[1] + "," + ts[2] + "): " + st);
            }
        }
        // Verify Gatehouse Bastion 1F bottom runways (4 blocks) and 2F top landings (3
        // blocks)
        for (int[] rx : new int[][] { { 59, 60 }, { 76, 77 } }) {
            for (int x : rx) {
                for (int z = 6; z <= 9; z++) {
                    for (int y = 3; y <= 6; y++) {
                        BlockState bs = b.get(x, y, z);
                        if (bs != null && !bs.isAir()) {
                            throw new IllegalStateException(
                                    "Blocked Gatehouse 1F stair runway at (" + x + "," + y + "," + z + "): " + bs);
                        }
                    }
                }
            }
        }
        for (int[] lx : new int[][] { { 52, 54 }, { 82, 84 } }) {
            for (int x = lx[0]; x <= lx[1]; x++) {
                for (int z = 13; z <= 14; z++) {
                    BlockState floor = b.get(x, 10, z);
                    if (floor == null || floor.isAir()) {
                        throw new IllegalStateException(
                                "Missing Gatehouse 2F stair landing floor at (" + x + ",10," + z + ")");
                    }
                    for (int y = 11; y <= 13; y++) {
                        BlockState head = b.get(x, y, z);
                        if (head != null && !head.isAir()) {
                            throw new IllegalStateException(
                                    "Blocked Gatehouse 2F stair landing at (" + x + "," + y + "," + z + "): " + head);
                        }
                    }
                }
            }
        }
        // Verify every LOOKING_GLASS_BLOCK window has unobstructed AIR on both faces
        // (skip East mirror wall X=119)
        for (Map.Entry<BlockPos, NbtBuilder.Entry> e : b.blocks.entrySet()) {
            if (!e.getValue().state().is(ModBlocks.LOOKING_GLASS_BLOCK.get())) {
                continue;
            }
            BlockPos p = e.getKey();
            if (p.getX() == 119) {
                continue; // Decorative gold-backed wall mirrors in East Hall of Mirrors
            }
            boolean openX = isSideClearBeyondGlass(b, p, -1, 0) && isSideClearBeyondGlass(b, p, 1, 0);
            boolean openZ = isSideClearBeyondGlass(b, p, 0, -1) && isSideClearBeyondGlass(b, p, 0, 1);
            if (!openX && !openZ) {
                throw new IllegalStateException("Blocked LOOKING_GLASS_BLOCK window at " + p);
            }
        }
        // Verify strict mirror symmetry across the Palace North facade & Portico
        // (Z=76..81, Y=5..38)
        for (int z = 76; z <= 81; z++) {
            for (int y = 5; y <= 38; y++) {
                for (int x = 30; x <= 68; x++) {
                    BlockState left = b.get(x, y, z);
                    BlockState right = b.get(136 - x, y, z);
                    Block lb = left != null ? left.getBlock() : Blocks.AIR;
                    Block rb = right != null ? right.getBlock() : Blocks.AIR;
                    if (lb != rb) {
                        throw new IllegalStateException("Asymmetric Palace North facade at (" + x + "," + y + "," + z
                                + ") left=" + lb + " right=" + rb);
                    }
                }
            }
        }
        // Verify wide 5-block walkway at bottom of Cathedral grand stairs (Z=82..86)
        for (int z = 82; z <= 86; z++) {
            for (int y = 5; y <= 8; y++) {
                for (int x : new int[] { 32, 33, 34, 35, 36, 37, 99, 100, 101, 102, 103, 104 }) {
                    BlockState ws = b.get(x, y, z);
                    if (ws != null && !ws.isAir()) {
                        throw new IllegalStateException(
                                "Blocked Cathedral north stair landing at (" + x + "," + y + "," + z + "): " + ws);
                    }
                }
            }
        }
        // Verify Gatehouse front arch upper corbel pockets are sealed solid (no 1-block
        // air gap)
        for (int z = 4; z <= 16; z++) {
            for (int gx : new int[] { 63, 73 }) {
                BlockState gs = b.get(gx, 15, z);
                if (gs == null || gs.isAir()) {
                    throw new IllegalStateException("Open air pocket in Gatehouse arch at (" + gx + ",15," + z + ")");
                }
            }
        }
        for (int[] cc : new int[][] { { 9, 11 }, { 127, 11 }, { 9, 155 }, { 127, 155 } }) {
            int dxTowardX = (cc[0] < 68) ? 1 : -1;
            int dzTowardZ = (cc[1] < 80) ? 1 : -1;
            int ox = -dxTowardX;
            // int oz = -dzTowardZ;
            int[][] cTops = {
                    { cc[0] + ox * 4, 10, cc[1] },
                    { cc[0] + ox * 4, 18, cc[1] },
                    { cc[0] + ox * 4, 26, cc[1] }
            };
            for (int[] ts : cTops) {
                BlockState st = b.get(ts[0], ts[1], ts[2]);
                if (st == null || !(st.getBlock() instanceof StairBlock)) {
                    throw new IllegalStateException(
                            "Missing citadel top stair at (" + ts[0] + "," + ts[1] + "," + ts[2] + "): " + st);
                }
            }
            // Verify no citadel stair sits directly adjacent to any LOOKING_GLASS_BLOCK
            // window
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 5; dz++) {
                    for (int y = 3; y <= 26; y++) {
                        BlockState st = b.get(cc[0] + dx, y, cc[1] + dz);
                        if (st != null && st.getBlock() instanceof StairBlock) {
                            BlockPos sp = new BlockPos(cc[0] + dx, y, cc[1] + dz);
                            for (Direction dir : Direction.Plane.HORIZONTAL) {
                                BlockState nb = b.get(sp.relative(dir));
                                if (nb != null && nb.is(ModBlocks.LOOKING_GLASS_BLOCK.get())) {
                                    throw new IllegalStateException("Citadel stair crosses glass window at " + sp);
                                }
                            }
                        }
                    }
                }
            }
            // Verify all 1F & 2F corridor doorways are open AIR
            int hDz0 = (cc[1] == 11) ? -3 : -1;
            int hDz1 = (cc[1] == 11) ? -1 : 1;
            int vDx0 = (cc[0] == 9) ? -3 : 1;
            int vDx1 = (cc[0] == 9) ? -1 : 3;
            for (int dz = hDz0; dz <= hDz1; dz++) {
                for (int y : new int[] { 4, 12 }) {
                    BlockState d = b.get(cc[0] + dxTowardX * 7, y, cc[1] + dz);
                    if (d != null && !d.isAir()) {
                        throw new IllegalStateException("Blocked citadel horizontal doorway at ("
                                + (cc[0] + dxTowardX * 7) + "," + y + "," + (cc[1] + dz) + "): " + d);
                    }
                }
            }
            for (int dx = vDx0; dx <= vDx1; dx++) {
                for (int y : new int[] { 4, 12 }) {
                    BlockState d = b.get(cc[0] + dx, y, cc[1] + dzTowardZ * 7);
                    if (d != null && !d.isAir()) {
                        throw new IllegalStateException("Blocked citadel vertical doorway at (" + (cc[0] + dx) + "," + y
                                + "," + (cc[1] + dzTowardZ * 7) + "): " + d);
                    }
                }
            }
        }
        // Verify zero floating pillars anywhere inside the castle
        for (Map.Entry<BlockPos, NbtBuilder.Entry> e : b.blocks.entrySet()) {
            Block blk = e.getValue().state().getBlock();
            if (blk == ModBlocks.IVORY_CHESS_PILLAR.get() || blk == ModBlocks.ONYX_CHESS_PILLAR.get()) {
                BlockPos pp = e.getKey();
                if (pp.getY() > 0) {
                    BlockState below = b.get(pp.below());
                    if (below == null || below.isAir()) {
                        throw new IllegalStateException("Floating pillar detected at " + pp + ": " + blk);
                    }
                }
            }
        }
        for (int[] df : new int[][] { { 52, 10, 9 }, { 84, 10, 9 }, { 7, 10, 148 }, { 129, 10, 148 } }) {
            BlockState floor = b.get(df[0], df[1], df[2]);
            if (floor == null || floor.isAir()) {
                throw new IllegalStateException(
                        "Open pit inside 2F rampart doorway at (" + df[0] + "," + df[1] + "," + df[2] + ")");
            }
        }

        // 8. Anti-floating lamps, grounded baldachin & throne, unbroken cathedral ribs,
        // supported rampart stair landings
        for (Map.Entry<BlockPos, NbtBuilder.Entry> e : b.blocks.entrySet()) {
            Block blk = e.getValue().state().getBlock();
            if (blk == ModBlocks.HEART_PALACE_LAMP.get() || blk == ModBlocks.WONDERLAND_SPORE_LANTERN.get()) {
                BlockPos lp = e.getKey();
                BlockState up = b.get(lp.above());
                BlockState dn = b.get(lp.below());
                boolean supported = (up != null && !up.isAir()) || (dn != null && !dn.isAir());
                if (!supported) {
                    throw new IllegalStateException("Floating lamp detected at " + lp + ": " + blk);
                }
            }
        }
        for (int[] bp : new int[][] { { 62, 138 }, { 74, 138 }, { 62, 143 }, { 74, 143 } }) {
            for (int y = 5; y <= 25; y++) {
                BlockState ps = b.get(bp[0], y, bp[1]);
                if (ps == null || ps.isAir()) {
                    throw new IllegalStateException(
                            "Unsupported baldachin pillar at (" + bp[0] + "," + y + "," + bp[1] + ")");
                }
            }
        }
        for (int zSeat = 138; zSeat <= 139; zSeat++) {
            BlockState sub = b.get(68, 8, zSeat);
            if (sub == null || sub.isAir()) {
                throw new IllegalStateException("Floating throne seat at (68,9," + zSeat + ")");
            }
        }
        for (int rz : new int[] { 80, 90, 100, 110, 120, 130, 140 }) {
            for (int y = 5; y <= 38; y++) {
                if (b.get(30, y, rz) == null || !b.get(30, y, rz).is(ModBlocks.IVORY_CHESS_PILLAR.get())) {
                    throw new IllegalStateException("Broken West Cathedral rib at (30," + y + "," + rz + ")");
                }
                if (b.get(106, y, rz) == null || !b.get(106, y, rz).is(ModBlocks.IVORY_CHESS_PILLAR.get())) {
                    throw new IllegalStateException("Broken East Cathedral rib at (106," + y + "," + rz + ")");
                }
            }
        }
        for (int[] lz : new int[][] { { 30, 32 }, { 58, 60 } }) {
            for (int[] lx : new int[][] { { 11, 13 }, { 123, 125 } }) {
                for (int x = lx[0]; x <= lx[1]; x++) {
                    for (int z = lz[0]; z <= lz[1]; z++) {
                        for (int y = 3; y <= 10; y++) {
                            BlockState ls = b.get(x, y, z);
                            if (ls == null || ls.isAir()) {
                                throw new IllegalStateException(
                                        "Hollow rampart stair landing at (" + x + "," + y + "," + z + ")");
                            }
                        }
                    }
                }
            }
        }
    }

    // ==================== Phase 4 Alice in Wonderland Landmarks
    // ====================

    /**
     * Jabberwock's Tumtum Lair (31 x 28 x 35, groundLevelDelta = 3):
     * Twisted giant ancient Tumtum Tree (persistent leaves, unclipped canopy, limbs
     * &amp; roots),
     * ruined chess-pillar circle, spore lanterns, 1 chest, and Jabberwock spawn at
     * (15, 3, 20).
     */
    private static NbtBuilder buildJabberwockTumtumLair() {
        NbtBuilder b = new NbtBuilder(31, 28, 35);
        BlockState AIR = Blocks.AIR.defaultBlockState();
        BlockState soil = ModBlocks.WONDERLAND_SOIL.get().defaultBlockState();
        BlockState grass = ModBlocks.WONDERLAND_GRASS_BLOCK.get().defaultBlockState();
        BlockState log = ModBlocks.TUMTUM_LOG.get().defaultBlockState();
        BlockState leaves = ModBlocks.TUMTUM_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockState onyxPillar = ModBlocks.ONYX_CHESS_PILLAR.get().defaultBlockState();
        BlockState ivoryPillar = ModBlocks.IVORY_CHESS_PILLAR.get().defaultBlockState();
        BlockState sporeLamp = ModBlocks.WONDERLAND_SPORE_LANTERN.get().defaultBlockState();
        BlockState blueShroom = ModBlocks.WONDERLAND_BLUE_MUSHROOM.get().defaultBlockState();
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);

        b.fill(0, 0, 0, 30, 1, 34, soil);
        for (int x = 0; x < 31; x++) {
            for (int z = 0; z < 35; z++) {
                int d2 = (x - 15) * (x - 15) + (z - 20) * (z - 20);
                b.set(x, 2, z, d2 <= 36 ? soil : grass);
            }
        }
        b.fill(0, 3, 0, 30, 27, 34, AIR);
        // Ruined chess-pillar ring around clearing (15, 20)
        int[][] pillars = { { 6, 20 }, { 24, 20 }, { 15, 11 }, { 15, 29 }, { 9, 14 }, { 21, 14 }, { 9, 26 },
                { 21, 26 } };
        for (int i = 0; i < pillars.length; i++) {
            int px = pillars[i][0], pz = pillars[i][1];
            int h = 4 + (i % 3) * 2;
            b.fill(px, 3, pz, px, 2 + h, pz, (i % 2 == 0) ? onyxPillar : ivoryPillar);
            if (i % 2 == 0)
                b.set(px, 3 + h, pz, sporeLamp);
        }
        // Ancient twisted Tumtum Tree centered at (15, *, 9) with roots, 3x3 trunk, and
        // 4 limbs
        b.fill(13, 3, 7, 17, 5, 11, log);
        b.fill(12, 3, 9, 12, 4, 9, log);
        b.fill(18, 3, 9, 18, 4, 9, log);
        b.fill(15, 3, 6, 15, 4, 6, log);
        b.fill(15, 3, 12, 15, 4, 12, log);
        b.fill(14, 3, 8, 16, 18, 10, log);
        for (int s = 1; s <= 5; s++) {
            int ly = 14 + s;
            b.set(15 - s, ly, 9 - s / 2, log);
            b.set(15 + s, ly, 9 - s / 2, log);
            b.set(15 - s, ly, 9 + s, log);
            b.set(15 + s, ly, 9 + s, log);
        }
        // Full unclipped persistent leaf canopy centered at (15, 20, 9) (Z=1..17,
        // Y=17..26)
        for (int dy = -3; dy <= 6; dy++) {
            for (int dx = -8; dx <= 8; dx++) {
                for (int dz = -8; dz <= 8; dz++) {
                    double d = (dx * dx) / 64.0 + (dz * dz) / 64.0 + (dy * dy) / 30.0;
                    if (d <= 1.0) {
                        b.set(15 + dx, 20 + dy, 9 + dz, leaves);
                    }
                }
            }
        }
        b.set(12, 3, 13, blueShroom);
        b.set(18, 3, 13, blueShroom);
        b.set(15, 3, 12, chest);
        b.set(15, 4, 12, AIR);
        validateSmallLandmark(b, "jabberwock_tumtum_lair", new int[][] { { 15, 3, 20 } },
                new int[][] { { 15, 3, 12 } });
        b.pruneSkyAir(10);
        return b;
    }

    /**
     * Looking-Glass Promotion Chessboard (29 x 14 x 35, groundLevelDelta = 3):
     * 8x8 giant chessboard arena (24x24), 4 sculpted 3x3 crenellated Rook towers,
     * full perimeter wall,
     * 1 chest, {@code chess_promotion_pedestal} at (14, 3, 29), and 3 Black chess
     * guards.
     */
    private static NbtBuilder buildLookingGlassChessBoard() {
        NbtBuilder b = new NbtBuilder(29, 14, 35);
        BlockState AIR = Blocks.AIR.defaultBlockState();
        BlockState stoneBricks = ModBlocks.WONDERLAND_STONE_BRICKS.get().defaultBlockState();
        BlockState ivory = ModBlocks.IVORY_CHESS_TILE.get().defaultBlockState();
        BlockState onyx = ModBlocks.ONYX_CHESS_TILE.get().defaultBlockState();
        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState lamp = ModBlocks.HEART_PALACE_LAMP.get().defaultBlockState();
        BlockState wall = ModBlocks.IVORY_CHESS_WALL.get().defaultBlockState();
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);

        b.fill(0, 0, 0, 28, 1, 34, stoneBricks);
        b.fill(0, 2, 0, 28, 2, 34, onyx);
        // 8x8 squares (each 3x3) at X=2..25, Z=3..26
        for (int sqX = 0; sqX < 8; sqX++) {
            for (int sqZ = 0; sqZ < 8; sqZ++) {
                BlockState tile = (((sqX + sqZ) & 1) == 0) ? ivory : onyx;
                b.fill(2 + sqX * 3, 2, 3 + sqZ * 3, 4 + sqX * 3, 2, 5 + sqZ * 3, tile);
            }
        }
        // 8th-Rank Promotion Terrace (Z=27..32)
        b.fill(2, 2, 27, 26, 2, 32, ivory);
        b.fill(11, 2, 28, 17, 2, 31, gold);
        b.fill(0, 3, 0, 28, 13, 34, AIR);
        // 4 Corner 3x3 Crenellated Chess Rook Turrets
        for (int[] c : new int[][] { { 0, 1 }, { 26, 1 }, { 0, 31 }, { 26, 31 } }) {
            b.fill(c[0], 3, c[1], c[0] + 2, 9, c[1] + 2, ivory);
            b.fill(c[0] + 1, 4, c[1] + 1, c[0] + 1, 8, c[1] + 1, onyx);
            b.fill(c[0], 10, c[1], c[0] + 2, 10, c[1] + 2, ivory);
            b.set(c[0], 11, c[1], onyx);
            b.set(c[0] + 2, 11, c[1], onyx);
            b.set(c[0], 11, c[1] + 2, onyx);
            b.set(c[0] + 2, 11, c[1] + 2, onyx);
            b.set(c[0] + 1, 11, c[1] + 1, lamp);
        }
        // Low perimeter border walls on all 4 sides (with north entrance gap X=12..16)
        for (int x = 3; x <= 25; x++) {
            if (x < 12 || x > 16)
                b.set(x, 3, 2, wall);
            b.set(x, 3, 32, wall);
        }
        for (int z = 4; z <= 30; z++) {
            b.set(1, 3, z, wall);
            b.set(27, 3, z, wall);
        }
        // Promotion Pedestal & Chest
        b.set(14, 3, 29, ModBlocks.CHESS_PROMOTION_PEDESTAL.get().defaultBlockState());
        b.set(14, 4, 29, AIR);
        b.set(14, 3, 31, chest);
        b.set(14, 4, 31, AIR);
        validateSmallLandmark(b, "looking_glass_chess_board",
                new int[][] { { 8, 3, 22 }, { 14, 3, 22 }, { 20, 3, 22 }, { 7, 3, 29 }, { 21, 3, 29 } },
                new int[][] { { 14, 3, 31 } });
        b.pruneSkyAir(10);
        return b;
    }

    /**
     * Humpty Dumpty's High Wall (29 x 18 x 19, groundLevelDelta = 3):
     * Authentic Through the Looking-Glass / John Tenniel high narrow 1-block-coped
     * estate boundary wall
     * with masonry buttresses, rounded garden archway, recessed wall niche chest,
     * unobtrusive rear climb
     * steps, climbing foliage, woodland backdrop trees, and Humpty perched
     * precariously at (14, 12, 9).
     */
    private static NbtBuilder buildHumptyHighWall() {
        NbtBuilder b = new NbtBuilder(29, 18, 19);
        BlockState AIR = Blocks.AIR.defaultBlockState();
        BlockState soil = ModBlocks.WONDERLAND_SOIL.get().defaultBlockState();
        BlockState grass = ModBlocks.WONDERLAND_GRASS_BLOCK.get().defaultBlockState();
        BlockState cobble = ModBlocks.WONDERLAND_COBBLESTONE.get().defaultBlockState();
        BlockState bricks = ModBlocks.WONDERLAND_STONE_BRICKS.get().defaultBlockState();
        BlockState brickSlabBot = ModBlocks.WONDERLAND_STONE_BRICK_SLAB.get().defaultBlockState()
                .setValue(SlabBlock.TYPE, SlabType.BOTTOM);
        BlockState crimson = Blocks.RED_NETHER_BRICKS.defaultBlockState();
        BlockState ivory = ModBlocks.IVORY_CHESS_TILE.get().defaultBlockState();
        BlockState sporeLamp = ModBlocks.WONDERLAND_SPORE_LANTERN.get().defaultBlockState();
        BlockState tumLog = ModBlocks.TUMTUM_LOG.get().defaultBlockState();
        BlockState teaLeaves = ModBlocks.TEA_BLOSSOM_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT,
                true);
        BlockState tumLeaves = ModBlocks.TUMTUM_LEAVES.get().defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
        BlockState redRose = ModBlocks.WONDERLAND_RED_ROSE.get().defaultBlockState();
        BlockState whiteRose = ModBlocks.WONDERLAND_WHITE_ROSE.get().defaultBlockState();
        BlockState paintedRose = ModBlocks.WONDERLAND_PAINTED_ROSE.get().defaultBlockState();
        BlockState chestN = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.NORTH);

        b.fill(0, 0, 0, 28, 1, 18, soil);
        b.fill(0, 2, 0, 28, 2, 18, grass);
        b.fill(0, 3, 0, 28, 17, 18, AIR);

        // High narrow 1-block-thick antique estate boundary wall (X=2..26, Z=9,
        // Y=3..11)
        b.fill(2, 3, 9, 26, 10, 9, bricks);
        b.fill(2, 7, 9, 26, 7, 9, crimson);
        // Ground plinth molding flanking both sides of the narrow wall
        for (int x = 2; x <= 26; x++) {
            b.set(x, 3, 8, stairs(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            b.set(x, 3, 10, stairs(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
        }
        // Narrow 1-block stone coping at Y=11, Z=9 (flat full ivory ridge at center
        // X=12..16 for Humpty!)
        for (int x = 2; x <= 26; x++) {
            if (x >= 12 && x <= 16) {
                b.set(x, 11, 9, ivory);
            } else {
                b.set(x, 11, 9, ((x & 1) == 0) ? ivory : bricks);
            }
        }
        // Subtle weathered stone end piers capping X=2 and X=26
        b.set(2, 12, 9, brickSlabBot);
        b.set(26, 12, 9, brickSlabBot);

        // Projecting stone masonry buttresses (Z=8..10, Y=3..8 with sloped stair caps
        // at Y=9)
        for (int bx : new int[] { 2, 8, 11, 17, 20, 26 }) {
            b.fill(bx, 3, 8, bx, 8, 8, bricks);
            b.set(bx, 9, 8, stairs(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), Direction.SOUTH, Half.BOTTOM));
            if (bx != 20 && bx != 26) {
                b.fill(bx, 3, 10, bx, 8, 10, bricks);
                b.set(bx, 9, 10, stairs(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), Direction.NORTH, Half.BOTTOM));
            }
        }

        // West Rounded Garden Archway (X=4..6, Y=3..6, Z=8..10 CLEAR) + cobblestone
        // garden path
        for (int z = 3; z <= 15; z++) {
            for (int x = 4; x <= 6; x++) {
                b.set(x, 2, z, ((x + z) % 3 == 0) ? ivory : cobble);
            }
        }
        b.fill(4, 3, 8, 6, 6, 10, AIR);
        b.set(4, 6, 9, stairs(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), Direction.WEST, Half.TOP));
        b.set(6, 6, 9, stairs(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), Direction.EAST, Half.TOP));
        b.fill(4, 7, 9, 6, 7, 9, crimson);

        // East Recessed Wall Niche Housing Loot Chest (X=21..23, Z=8..10, Y=3..7, chest
        // inside wall at (22,3,9))
        b.fill(21, 3, 9, 23, 7, 10, bricks);
        b.set(21, 3, 8, bricks);
        b.set(23, 3, 8, bricks);
        b.fill(21, 4, 8, 21, 6, 8, bricks);
        b.fill(23, 4, 8, 23, 6, 8, bricks);
        b.set(22, 6, 8, stairs(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), Direction.SOUTH, Half.TOP));
        b.set(22, 3, 8, AIR);
        b.set(22, 4, 8, AIR);
        b.set(22, 5, 8, AIR);
        b.set(22, 3, 9, chestN);
        b.set(22, 4, 9, AIR);
        b.set(22, 5, 9, AIR);
        b.set(22, 6, 9, sporeLamp);

        // Unobtrusive rear stepped climb ledge along South (back) woodland face (Z=10,
        // X=25 -> 18, rising Y=3..10)
        for (int s = 0; s < 8; s++) {
            int sx = 25 - s;
            int sy = 3 + s;
            b.set(sx, sy, 10, stairs(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get(), Direction.WEST, Half.BOTTOM));
            if (s > 0) {
                b.fill(sx, 3, 10, sx, sy - 1, 10, bricks);
            }
        }
        b.fill(17, 3, 10, 17, 10, 10, bricks);

        // Small Tenniel woodland backdrop trees behind the wall (Z=14)
        for (int[] tree : new int[][] { { 5, 14, 7 }, { 24, 14, 8 } }) {
            int tx = tree[0], tz = tree[1], th = tree[2];
            b.fill(tx, 3, tz, tx, 2 + th, tz, tumLog);
            BlockState leaves = (tx == 5) ? teaLeaves : tumLeaves;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dy = -1; dy <= 2; dy++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        if (dx * dx + dz * dz + dy * dy <= 6) {
                            int lx = tx + dx, ly = 2 + th + dy, lz = tz + dz;
                            if (lx >= 0 && lx < 29 && ly < 18 && lz >= 0 && lz < 19 && b.get(lx, ly, lz) == AIR) {
                                b.set(lx, ly, lz, leaves);
                            }
                        }
                    }
                }
            }
        }

        // Organic climbing foliage on front wall face & grass-backed Wonderland roses
        // on front lawn
        for (int y = 3; y <= 6; y++)
            b.set(3, y, 8, teaLeaves);
        b.set(2, 4, 7, teaLeaves);
        for (int y = 3; y <= 5; y++)
            b.set(18, y, 8, tumLeaves);
        b.set(19, 3, 8, tumLeaves);
        for (int y = 3; y <= 7; y++)
            b.set(25, y, 8, teaLeaves);
        for (int x = 3; x <= 25; x += 2) {
            if (x < 4 || x > 6) {
                BlockState rose = (x % 6 == 1) ? redRose : ((x % 6 == 3) ? paintedRose : whiteRose);
                if (b.get(x, 3, 5) == AIR) {
                    b.set(x, 3, 5, rose);
                }
                if (x >= 10 && x <= 18 && b.get(x, 3, 6) == AIR) {
                    b.set(x, 3, 6, (x % 4 == 0) ? whiteRose : redRose);
                }
            }
        }

        // Clear narrow archway thoroughly & validate Humpty perched at (14, 12, 9) +
        // recessed chest at (22, 3, 9)
        for (int ax = 4; ax <= 6; ax++) {
            for (int ay = 3; ay <= 5; ay++) {
                for (int az = 8; az <= 10; az++) {
                    BlockState ast = b.get(ax, ay, az);
                    if (ast != null && !ast.isAir()) {
                        throw new IllegalStateException(
                                "humpty_high_wall: blocked archway at (" + ax + "," + ay + "," + az + "): " + ast);
                    }
                }
            }
        }
        validateSmallLandmark(b, "humpty_high_wall", new int[][] { { 14, 12, 9 } }, new int[][] { { 22, 3, 9 } });
        b.pruneSkyAir(10);
        return b;
    }

    /**
     * Pool of Tears (29 x 12 x 29, groundLevelDelta = 5):
     * Stepped sunken crystal-lined water pool with central tear fountain,
     * surrounded by
     * a checkered Caucus-Race track, banner posts, 1 shore chest, and 2 resident
     * Dodos.
     */
    private static NbtBuilder buildPoolOfTears() {
        NbtBuilder b = new NbtBuilder(29, 12, 29);
        BlockState AIR = Blocks.AIR.defaultBlockState();
        BlockState soil = ModBlocks.WONDERLAND_SOIL.get().defaultBlockState();
        BlockState grass = ModBlocks.WONDERLAND_GRASS_BLOCK.get().defaultBlockState();
        BlockState ivory = ModBlocks.IVORY_CHESS_TILE.get().defaultBlockState();
        BlockState onyx = ModBlocks.ONYX_CHESS_TILE.get().defaultBlockState();
        BlockState crystal = ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get().defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState fence = ModBlocks.TUMTUM_FENCE.get().defaultBlockState();
        BlockState sporeLamp = ModBlocks.WONDERLAND_SPORE_LANTERN.get().defaultBlockState();
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);

        b.fill(0, 0, 0, 28, 3, 28, soil);
        b.fill(0, 4, 0, 28, 4, 28, grass);
        b.fill(0, 5, 0, 28, 11, 28, AIR);

        for (int x = 0; x < 29; x++) {
            for (int z = 0; z < 29; z++) {
                double d = Math.hypot(x - 14, z - 14);
                if (d <= 3.5) {
                    b.set(x, 1, z, crystal);
                    b.fill(x, 2, z, x, 4, z, water);
                } else if (d <= 5.3) {
                    b.set(x, 2, z, crystal);
                    b.fill(x, 3, z, x, 4, z, water);
                } else if (d <= 6.8) {
                    b.set(x, 3, z, crystal);
                    b.set(x, 4, z, water);
                } else if (d <= 10.6) {
                    b.set(x, 4, z, (((x + z) & 1) == 0) ? ivory : onyx);
                }
            }
        }
        // Central glowing crystal tear spire
        b.fill(14, 2, 14, 14, 5, 14, crystal);
        b.set(14, 6, 14, sporeLamp);
        // Banner/Lantern posts around Caucus-Race ring
        for (int[] lp : new int[][] { { 14, 3 }, { 14, 25 }, { 3, 14 }, { 25, 14 } }) {
            b.fill(lp[0], 5, lp[1], lp[0], 7, lp[1], fence);
            b.set(lp[0], 8, lp[1], sporeLamp);
        }
        b.set(14, 5, 2, chest);
        b.set(14, 6, 2, AIR);
        validateSmallLandmark(b, "pool_of_tears", new int[][] { { 5, 5, 14 }, { 23, 5, 14 } },
                new int[][] { { 14, 5, 2 } });
        b.pruneSkyAir(10);
        return b;
    }

    /**
     * Lobster Quadrille Cove (31 x 15 x 31, groundLevelDelta = 4):
     * Stepped crystal lagoon, checkered coastal dance floor, sculpted acoustic
     * shell arch,
     * 1 cove chest, and resident Mock Turtle &amp; Gryphon.
     */
    private static NbtBuilder buildLobsterQuadrilleCove() {
        NbtBuilder b = new NbtBuilder(31, 15, 31);
        BlockState AIR = Blocks.AIR.defaultBlockState();
        BlockState soil = ModBlocks.WONDERLAND_SOIL.get().defaultBlockState();
        BlockState grass = ModBlocks.WONDERLAND_GRASS_BLOCK.get().defaultBlockState();
        BlockState ivory = ModBlocks.IVORY_CHESS_TILE.get().defaultBlockState();
        BlockState onyx = ModBlocks.ONYX_CHESS_TILE.get().defaultBlockState();
        BlockState gold = Blocks.GOLD_BLOCK.defaultBlockState();
        BlockState crystal = ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get().defaultBlockState();
        BlockState lamp = ModBlocks.HEART_PALACE_LAMP.get().defaultBlockState();
        BlockState water = Blocks.WATER.defaultBlockState();
        BlockState fence = ModBlocks.TUMTUM_FENCE.get().defaultBlockState();
        BlockState sporeLamp = ModBlocks.WONDERLAND_SPORE_LANTERN.get().defaultBlockState();
        BlockState seaLantern = Blocks.SEA_LANTERN.defaultBlockState();
        BlockState chest = Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH);

        b.fill(0, 0, 0, 30, 2, 30, soil);
        b.fill(0, 3, 0, 30, 3, 30, grass);
        b.fill(0, 4, 0, 30, 14, 30, AIR);

        // South half: stepped crystal tidal lagoon centered at (15, 20)
        for (int x = 0; x < 31; x++) {
            for (int z = 13; z < 31; z++) {
                double d = Math.hypot(x - 15, z - 20);
                if (d <= 3.5) {
                    b.set(x, 1, z, (((x + z) & 2) == 0) ? seaLantern : crystal);
                    b.fill(x, 2, z, x, 3, z, water);
                } else if (d <= 5.5) {
                    b.set(x, 2, z, crystal);
                    b.set(x, 3, z, water);
                } else if (d <= 7.2) {
                    b.set(x, 3, z, (((x + z) & 1) == 0) ? ivory : onyx);
                }
            }
        }
        // North half: checkered Lobster Quadrille Dance Shore (X=6..24, Z=6..13, Y=3)
        for (int x = 6; x <= 24; x++) {
            for (int z = 6; z <= 13; z++) {
                boolean rim = (x == 6 || x == 24 || z == 6 || (z == 13 && (x <= 11 || x >= 19)));
                b.set(x, 3, z, rim ? gold : ((((x + z) & 1) == 0) ? ivory : onyx));
            }
        }
        // Pave under shell stage arch flush at Y=3
        b.fill(10, 3, 4, 20, 3, 5, ivory);
        // Sculpted Acoustic Crystal Shell Stage Arch (X=10..20, Z=4..5, Y=4..10) —
        // continuous 1-block steps!
        int[] archTops = { 7, 8, 9, 10, 10, 10, 10, 10, 9, 8, 7 };
        for (int x = 10; x <= 20; x++) {
            int archTop = archTops[x - 10];
            for (int y = 4; y <= archTop; y++) {
                b.set(x, y, 4, (y == archTop) ? crystal : ivory);
                if (x == 10 || x == 20 || y == archTop) {
                    b.set(x, y, 5, (y == archTop) ? lamp : ivory);
                }
            }
        }
        // Cove lantern posts flanking dance shore
        for (int[] lp : new int[][] { { 6, 13 }, { 24, 13 }, { 8, 6 }, { 22, 6 } }) {
            b.fill(lp[0], 4, lp[1], lp[0], 6, lp[1], fence);
            b.set(lp[0], 7, lp[1], sporeLamp);
        }
        b.set(15, 4, 6, chest);
        b.set(15, 5, 6, AIR);
        validateSmallLandmark(b, "lobster_quadrille_cove",
                new int[][] { { 12, 4, 10 }, { 18, 4, 10 } }, new int[][] { { 15, 4, 6 } });
        b.pruneSkyAir(10);
        return b;
    }

    private static void validateSmallLandmark(NbtBuilder b, String name, int[][] spawns, int[][] chests) {
        for (Map.Entry<BlockPos, NbtBuilder.Entry> e : b.blocks.entrySet()) {
            BlockState st = e.getValue().state();
            Block blk = st.getBlock();
            if (blk == ModBlocks.WONDERLAND_WHITE_ROSE.get()
                    || blk == ModBlocks.WONDERLAND_PAINTED_ROSE.get()
                    || blk == ModBlocks.WONDERLAND_RED_ROSE.get()
                    || blk == ModBlocks.WONDERLAND_BLUE_MUSHROOM.get()
                    || blk == ModBlocks.WONDERLAND_PINK_MUSHROOM.get()) {
                BlockState below = b.get(e.getKey().below());
                if (below == null || (!below.is(ModBlocks.WONDERLAND_GRASS_BLOCK.get())
                        && !below.is(ModBlocks.WONDERLAND_SOIL.get()))) {
                    throw new IllegalStateException(name + ": non-soil plant/mushroom at " + e.getKey());
                }
            }
            if (blk instanceof LeavesBlock && !st.getValue(LeavesBlock.PERSISTENT)) {
                throw new IllegalStateException(name + ": non-persistent leaves at " + e.getKey());
            }
        }
        for (int[] cp : chests) {
            BlockState ch = b.get(cp[0], cp[1], cp[2]);
            BlockState above = b.get(cp[0], cp[1] + 1, cp[2]);
            if (ch == null || !ch.is(Blocks.CHEST) || (above != null && !above.isAir())) {
                throw new IllegalStateException(name + ": invalid chest at " + cp[0] + "," + cp[1] + "," + cp[2]);
            }
        }
        for (int[] sp : spawns) {
            BlockState floor = b.get(sp[0], sp[1] - 1, sp[2]);
            if (floor == null || floor.isAir()) {
                throw new IllegalStateException(name + ": no floor under spawn " + sp[0] + "," + sp[1] + "," + sp[2]);
            }
            for (int dy = 0; dy <= 2; dy++) {
                BlockState s = b.get(sp[0], sp[1] + dy, sp[2]);
                if (s != null && !s.isAir()) {
                    throw new IllegalStateException(
                            name + ": blocked spawn at " + sp[0] + "," + (sp[1] + dy) + "," + sp[2]);
                }
            }
        }
    }

    // ==================== Shared Helpers ====================

    private static BlockState stairs(Block block, Direction facing, Half half) {
        return block.defaultBlockState()
                .setValue(StairBlock.FACING, facing)
                .setValue(StairBlock.HALF, half);
    }

    /**
     * Returns an upright ({@code open = true}) sci-fi computer screen
     * {@code astral_trapdoor}
     * whose display faces the specified horizontal direction.
     */
    private static BlockState computerScreen(Direction facing) {
        return ModBlocks.ASTRAL_TRAPDOOR.get().defaultBlockState()
                .setValue(TrapDoorBlock.FACING, facing)
                .setValue(TrapDoorBlock.HALF, Half.BOTTOM)
                .setValue(TrapDoorBlock.OPEN, true)
                .setValue(TrapDoorBlock.POWERED, false);
    }

    private static void placeMonolith(NbtBuilder b, int x, int baseY, int z, SakuraMonolithBlock block,
            int radiusStage) {
        b.set(x, baseY, z, block.defaultBlockState()
                .setValue(SakuraMonolithBlock.PART, SakuraMonolithBlock.MonolithPart.LOWER)
                .setValue(SakuraMonolithBlock.POWERED, true)
                .setValue(SakuraMonolithBlock.RADIUS_STAGE, radiusStage));
        b.set(x, baseY + 1, z, block.defaultBlockState()
                .setValue(SakuraMonolithBlock.PART, SakuraMonolithBlock.MonolithPart.MIDDLE)
                .setValue(SakuraMonolithBlock.POWERED, true)
                .setValue(SakuraMonolithBlock.RADIUS_STAGE, radiusStage));
        b.set(x, baseY + 2, z, block.defaultBlockState()
                .setValue(SakuraMonolithBlock.PART, SakuraMonolithBlock.MonolithPart.UPPER)
                .setValue(SakuraMonolithBlock.POWERED, true)
                .setValue(SakuraMonolithBlock.RADIUS_STAGE, radiusStage));
    }

    private static void placeDoor(NbtBuilder b, int x, int baseY, int z, Block doorBlock, Direction facing) {
        BlockState base = doorBlock.defaultBlockState()
                .setValue(DoorBlock.FACING, facing)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT)
                .setValue(DoorBlock.OPEN, false)
                .setValue(DoorBlock.POWERED, false);
        b.set(x, baseY, z, base.setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        b.set(x, baseY + 1, z, base.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    /**
     * Minimal, lossless Minecraft StructureTemplate NBT builder with automatic
     * vanilla-accurate
     * Fence / Wall / Pane connection baking and Stair corner-shape baking.
     */
    private static final class NbtBuilder {
        private final int sizeX;
        private final int sizeY;
        private final int sizeZ;
        private final Map<BlockPos, Entry> blocks = new LinkedHashMap<>();

        private record Entry(BlockState state, @Nullable CompoundTag nbt) {
        }

        NbtBuilder(int sizeX, int sizeY, int sizeZ) {
            this.sizeX = sizeX;
            this.sizeY = sizeY;
            this.sizeZ = sizeZ;
        }

        @Nullable
        BlockState get(int x, int y, int z) {
            Entry e = blocks.get(new BlockPos(x, y, z));
            return e != null ? e.state() : null;
        }

        @Nullable
        BlockState get(BlockPos pos) {
            Entry e = blocks.get(pos);
            return e != null ? e.state() : null;
        }

        void set(int x, int y, int z, BlockState state) {
            set(x, y, z, state, null);
        }

        void set(int x, int y, int z, BlockState state, @Nullable CompoundTag nbt) {
            if (x < 0 || x >= sizeX || y < 0 || y >= sizeY || z < 0 || z >= sizeZ) {
                throw new IllegalArgumentException("Out-of-bounds block at (" + x + "," + y + "," + z
                        + ") for size (" + sizeX + "," + sizeY + "," + sizeZ + ")");
            }
            blocks.put(new BlockPos(x, y, z), new Entry(state, nbt));
        }

        void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
            for (int x = x0; x <= x1; x++) {
                for (int y = y0; y <= y1; y++) {
                    for (int z = z0; z <= z1; z++) {
                        set(x, y, z, state);
                    }
                }
            }
        }

        /**
         * Strips redundant open-sky air entries above
         * {@code max(minKeepY, highestSolidY[x][z])}
         * while preserving all ground/courtyard clearing and enclosed interior/spire
         * air.
         */
        void pruneSkyAir(int minKeepY) {
            int[][] maxSolidY = new int[sizeX][sizeZ];
            for (int x = 0; x < sizeX; x++) {
                java.util.Arrays.fill(maxSolidY[x], -1);
            }
            for (Map.Entry<BlockPos, Entry> e : blocks.entrySet()) {
                if (!e.getValue().state().isAir()) {
                    BlockPos p = e.getKey();
                    if (p.getY() > maxSolidY[p.getX()][p.getZ()]) {
                        maxSolidY[p.getX()][p.getZ()] = p.getY();
                    }
                }
            }
            blocks.entrySet().removeIf(e -> {
                if (!e.getValue().state().isAir()) {
                    return false;
                }
                BlockPos p = e.getKey();
                int keep = Math.max(minKeepY, maxSolidY[p.getX()][p.getZ()]);
                return p.getY() > keep;
            });
        }

        /**
         * Computes and bakes exact vanilla horizontal connection states for all
         * {@link WallBlock},
         * {@link FenceBlock}, and {@link IronBarsBlock} instances inside this template.
         */
        void refreshConnections() {
            Map<BlockPos, Entry> updates = new LinkedHashMap<>();
            for (Map.Entry<BlockPos, Entry> e : blocks.entrySet()) {
                BlockPos pos = e.getKey();
                BlockState st = e.getValue().state();
                Block blk = st.getBlock();

                if (blk instanceof WallBlock) {
                    boolean n = connectsWall(get(pos.north()));
                    boolean s = connectsWall(get(pos.south()));
                    boolean ew = connectsWall(get(pos.east()));
                    boolean w = connectsWall(get(pos.west()));
                    BlockState above = get(pos.above());
                    boolean hasAbove = above != null && !above.isAir();
                    boolean straightNS = n && s && !ew && !w;
                    boolean straightEW = ew && w && !n && !s;
                    boolean up = hasAbove || (!straightNS && !straightEW);
                    WallSide tallOrLow = (above != null && above.getBlock() instanceof WallBlock) ? WallSide.TALL
                            : WallSide.LOW;
                    BlockState updated = st
                            .setValue(WallBlock.NORTH_WALL, n ? tallOrLow : WallSide.NONE)
                            .setValue(WallBlock.SOUTH_WALL, s ? tallOrLow : WallSide.NONE)
                            .setValue(WallBlock.EAST_WALL, ew ? tallOrLow : WallSide.NONE)
                            .setValue(WallBlock.WEST_WALL, w ? tallOrLow : WallSide.NONE)
                            .setValue(WallBlock.UP, up);
                    updates.put(pos, new Entry(updated, e.getValue().nbt()));
                } else if (blk instanceof FenceBlock) {
                    BlockState updated = st
                            .setValue(FenceBlock.NORTH, connectsFence(get(pos.north())))
                            .setValue(FenceBlock.SOUTH, connectsFence(get(pos.south())))
                            .setValue(FenceBlock.EAST, connectsFence(get(pos.east())))
                            .setValue(FenceBlock.WEST, connectsFence(get(pos.west())));
                    updates.put(pos, new Entry(updated, e.getValue().nbt()));
                } else if (blk instanceof IronBarsBlock) {
                    BlockState updated = st
                            .setValue(IronBarsBlock.NORTH, connectsPane(get(pos.north())))
                            .setValue(IronBarsBlock.SOUTH, connectsPane(get(pos.south())))
                            .setValue(IronBarsBlock.EAST, connectsPane(get(pos.east())))
                            .setValue(IronBarsBlock.WEST, connectsPane(get(pos.west())));
                    updates.put(pos, new Entry(updated, e.getValue().nbt()));
                }
            }
            blocks.putAll(updates);
        }

        /**
         * Computes and bakes exact vanilla {@link StairsShape} values (STRAIGHT / OUTER
         * / INNER)
         * for every {@link StairBlock} inside this template.
         */
        void refreshStairShapes() {
            Map<BlockPos, Entry> updates = new LinkedHashMap<>();
            for (Map.Entry<BlockPos, Entry> e : blocks.entrySet()) {
                BlockPos pos = e.getKey();
                BlockState st = e.getValue().state();
                if (!(st.getBlock() instanceof StairBlock)) {
                    continue;
                }
                Direction facing = st.getValue(StairBlock.FACING);
                Half half = st.getValue(StairBlock.HALF);
                StairsShape shape = computeStairShape(pos, facing, half);
                if (shape != st.getValue(StairBlock.SHAPE)) {
                    updates.put(pos, new Entry(st.setValue(StairBlock.SHAPE, shape), e.getValue().nbt()));
                }
            }
            blocks.putAll(updates);
        }

        private StairsShape computeStairShape(BlockPos pos, Direction facing, Half half) {
            BlockState front = get(pos.relative(facing));
            if (isStairWithHalf(front, half)) {
                Direction f2 = front.getValue(StairBlock.FACING);
                if (f2.getAxis() != facing.getAxis()
                        && isDifferentOrientation(pos.relative(f2.getOpposite()), facing, half)) {
                    return f2 == facing.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
                }
            }
            BlockState back = get(pos.relative(facing.getOpposite()));
            if (isStairWithHalf(back, half)) {
                Direction f3 = back.getValue(StairBlock.FACING);
                if (f3.getAxis() != facing.getAxis() && isDifferentOrientation(pos.relative(f3), facing, half)) {
                    return f3 == facing.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
                }
            }
            return StairsShape.STRAIGHT;
        }

        private boolean isStairWithHalf(@Nullable BlockState st, Half half) {
            return st != null && st.getBlock() instanceof StairBlock && st.getValue(StairBlock.HALF) == half;
        }

        private boolean isDifferentOrientation(BlockPos pos, Direction facing, Half half) {
            BlockState st = get(pos);
            return !(st != null && st.getBlock() instanceof StairBlock
                    && st.getValue(StairBlock.FACING) == facing
                    && st.getValue(StairBlock.HALF) == half);
        }

        private static boolean isFullSolidConnector(@Nullable BlockState st) {
            if (st == null || st.isAir() || !st.getFluidState().isEmpty()) {
                return false;
            }
            Block blk = st.getBlock();
            if (blk instanceof StairBlock || blk instanceof SlabBlock || blk instanceof DoorBlock
                    || blk instanceof TrapDoorBlock || blk instanceof FenceBlock || blk instanceof WallBlock
                    || blk instanceof IronBarsBlock || blk instanceof AmethystClusterBlock
                    || blk instanceof LeavesBlock || blk instanceof LanternBlock
                    || blk instanceof ButtonBlock || blk instanceof LeverBlock
                    || blk instanceof LightningRodBlock || blk instanceof ChestBlock
                    || blk instanceof PinkPetalsBlock || blk == Blocks.SPORE_BLOSSOM
                    || blk == Blocks.CAVE_VINES || blk == Blocks.CAVE_VINES_PLANT
                    || blk == Blocks.MOSS_CARPET || blk == Blocks.POTTED_CHERRY_SAPLING
                    || blk == Blocks.CAKE || blk == Blocks.BREWING_STAND
                    || blk == Blocks.BOOKSHELF
                    || blk instanceof net.minecraft.world.level.block.CandleBlock
                    || blk instanceof net.minecraft.world.level.block.FlowerPotBlock
                    || blk instanceof net.minecraft.world.level.block.CampfireBlock
                    || blk instanceof net.minecraft.world.level.block.EndRodBlock
                    || blk instanceof net.minecraft.world.level.block.BushBlock
                    || blk instanceof net.minecraft.world.level.block.CarpetBlock
                    || blk instanceof com.sakurarina.sakuramemorial.block.LookingGlassAnchorBlock) {
                return false;
            }
            return true;
        }

        private static boolean connectsWall(@Nullable BlockState st) {
            if (st == null)
                return false;
            Block blk = st.getBlock();
            return blk instanceof WallBlock || blk instanceof FenceGateBlock || blk instanceof IronBarsBlock
                    || isFullSolidConnector(st);
        }

        private static boolean connectsFence(@Nullable BlockState st) {
            if (st == null)
                return false;
            Block blk = st.getBlock();
            return blk instanceof FenceBlock || blk instanceof FenceGateBlock || isFullSolidConnector(st);
        }

        private static boolean connectsPane(@Nullable BlockState st) {
            if (st == null)
                return false;
            Block blk = st.getBlock();
            return blk instanceof IronBarsBlock || blk instanceof WallBlock || isFullSolidConnector(st);
        }

        CompoundTag build() {
            Map<BlockState, Integer> paletteIndex = new LinkedHashMap<>();
            List<BlockState> paletteList = new ArrayList<>();
            ListTag blocksTag = new ListTag();

            for (Map.Entry<BlockPos, Entry> e : blocks.entrySet()) {
                BlockPos pos = e.getKey();
                Entry entry = e.getValue();
                int idx = paletteIndex.computeIfAbsent(entry.state(), s -> {
                    int next = paletteList.size();
                    paletteList.add(s);
                    return next;
                });

                CompoundTag blockTag = new CompoundTag();
                ListTag posTag = new ListTag();
                posTag.add(IntTag.valueOf(pos.getX()));
                posTag.add(IntTag.valueOf(pos.getY()));
                posTag.add(IntTag.valueOf(pos.getZ()));
                blockTag.put("pos", posTag);
                blockTag.putInt("state", idx);
                if (entry.nbt() != null) {
                    blockTag.put("nbt", entry.nbt().copy());
                }
                blocksTag.add(blockTag);
            }

            ListTag paletteTag = new ListTag();
            for (BlockState state : paletteList) {
                paletteTag.add(NbtUtils.writeBlockState(state));
            }

            ListTag sizeTag = new ListTag();
            sizeTag.add(IntTag.valueOf(sizeX));
            sizeTag.add(IntTag.valueOf(sizeY));
            sizeTag.add(IntTag.valueOf(sizeZ));

            CompoundTag root = new CompoundTag();
            root.putInt("DataVersion", SharedConstants.getCurrentVersion().getDataVersion().getVersion());
            root.put("size", sizeTag);
            root.put("palette", paletteTag);
            root.put("blocks", blocksTag);
            root.put("entities", new ListTag());
            return root;
        }
    }
}
