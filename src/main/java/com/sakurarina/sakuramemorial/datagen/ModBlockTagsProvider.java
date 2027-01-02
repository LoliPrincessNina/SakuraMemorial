package com.sakurarina.sakuramemorial.datagen;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {

    public ModBlockTagsProvider(PackOutput output,
                                CompletableFuture<HolderLookup.Provider> lookupProvider,
                                ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, SakuraMemorial.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        List<Block> ironTierPickaxe = List.of(
                ModBlocks.SAKURA_CRYSTAL_BLOCK.get(),
                ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get(),
                ModBlocks.SAKURA_CRYSTAL_TILES.get(),
                ModBlocks.SAKURA_CRYSTAL_PILLAR.get(),
                ModBlocks.CHISELED_SAKURA_CRYSTAL_BLOCK.get(),
                ModBlocks.SAKURA_CRYSTAL_STAIRS.get(),
                ModBlocks.SAKURA_CRYSTAL_SLAB.get(),
                ModBlocks.SAKURA_CRYSTAL_FENCE.get(),
                ModBlocks.SAKURA_CRYSTAL_FENCE_GATE.get(),
                ModBlocks.SAKURA_CRYSTAL_WALL.get(),

                ModBlocks.SAKURA_PEARL_BLOCK.get(),
                ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get(),
                ModBlocks.SAKURA_PEARL_TILES.get(),
                ModBlocks.SAKURA_PEARL_PILLAR.get(),
                ModBlocks.CHISELED_SAKURA_PEARL_BLOCK.get(),
                ModBlocks.SAKURA_PEARL_STAIRS.get(),
                ModBlocks.SAKURA_PEARL_SLAB.get(),
                ModBlocks.SAKURA_PEARL_FENCE.get(),
                ModBlocks.SAKURA_PEARL_FENCE_GATE.get(),
                ModBlocks.SAKURA_PEARL_WALL.get(),

                ModBlocks.GLACIAL_PRISM_BLOCK.get(),
                ModBlocks.GLACIAL_PRISM_LAMP.get(),
                ModBlocks.GLACIAL_PRISM_PILLAR.get(),
                ModBlocks.CHISELED_GLACIAL_PRISM_BLOCK.get(),
                ModBlocks.GLACIAL_PRISM_STAIRS.get(),
                ModBlocks.GLACIAL_PRISM_SLAB.get(),
                ModBlocks.GLACIAL_PRISM_WALL.get(),

                ModBlocks.SAKURA_MONOLITH.get(),
                ModBlocks.FROST_MONOLITH.get(),

                ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL.get(),
                ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL.get(),
                ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get(),
                ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL.get()
        );

        List<Block> diamondTierPickaxe = List.of(
                ModBlocks.SAKURA_BLOCK.get(),
                ModBlocks.GALVANIZED_SAKURA_BLOCK.get(),
                ModBlocks.SAKURA_TILES.get(),
                ModBlocks.CRACKED_SAKURA_TILES.get(),
                ModBlocks.SAKURA_PILLAR.get(),
                ModBlocks.CHISELED_SAKURA_BLOCK.get(),
                ModBlocks.SAKURA_STAIRS.get(),
                ModBlocks.SAKURA_SLAB.get(),
                ModBlocks.SAKURA_WALL.get(),
                ModBlocks.SAKURA_TRAPDOOR.get(),
                ModBlocks.SAKURA_DOOR.get(),
                ModBlocks.SAKURA_MACHINE_CORE.get(),
                ModBlocks.FROST_SAKURA_CORE.get()
        );

        List<Block> netheriteTierPickaxe = List.of(
                ModBlocks.ASTRAL_BLOCK.get(),
                ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(),
                ModBlocks.ASTRAL_TILES.get(),
                ModBlocks.CRACKED_ASTRAL_TILES.get(),
                ModBlocks.ASTRAL_PILLAR.get(),
                ModBlocks.CHISELED_ASTRAL_BLOCK.get(),
                ModBlocks.ASTRAL_STAIRS.get(),
                ModBlocks.ASTRAL_SLAB.get(),
                ModBlocks.ASTRAL_WALL.get(),
                ModBlocks.ASTRAL_TRAPDOOR.get(),
                ModBlocks.ASTRAL_DOOR.get(),
                ModBlocks.SAKURA_MEMORIAL_BLOCK.get(),
                ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(),
                ModBlocks.ASTRAL_PEDESTAL.get(),
                ModBlocks.STARDUST_MONOLITH.get()
        );

        var pickaxeTag = tag(BlockTags.MINEABLE_WITH_PICKAXE);
        ironTierPickaxe.forEach(pickaxeTag::add);
        diamondTierPickaxe.forEach(pickaxeTag::add);
        netheriteTierPickaxe.forEach(pickaxeTag::add);
        pickaxeTag
                .add(ModBlocks.SMALL_SAKURA_CRYSTAL_BUD.get())
                .add(ModBlocks.MEDIUM_SAKURA_CRYSTAL_BUD.get())
                .add(ModBlocks.LARGE_SAKURA_CRYSTAL_BUD.get())
                .add(ModBlocks.SAKURA_CRYSTAL_CLUSTER.get());

        var ironTag = tag(BlockTags.NEEDS_IRON_TOOL);
        ironTierPickaxe.forEach(ironTag::add);

        var diamondTag = tag(BlockTags.NEEDS_DIAMOND_TOOL);
        diamondTierPickaxe.forEach(diamondTag::add);

        var netheriteTag = tag(Tags.Blocks.NEEDS_NETHERITE_TOOL);
        netheriteTierPickaxe.forEach(netheriteTag::add);

        // Vanilla & Common structural connection / behavior tags
        tag(BlockTags.STAIRS)
                .add(ModBlocks.SAKURA_CRYSTAL_STAIRS.get())
                .add(ModBlocks.SAKURA_PEARL_STAIRS.get())
                .add(ModBlocks.GLACIAL_PRISM_STAIRS.get())
                .add(ModBlocks.ASTRAL_STAIRS.get())
                .add(ModBlocks.SAKURA_STAIRS.get());

        tag(BlockTags.SLABS)
                .add(ModBlocks.SAKURA_CRYSTAL_SLAB.get())
                .add(ModBlocks.SAKURA_PEARL_SLAB.get())
                .add(ModBlocks.GLACIAL_PRISM_SLAB.get())
                .add(ModBlocks.ASTRAL_SLAB.get())
                .add(ModBlocks.SAKURA_SLAB.get());

        tag(BlockTags.WALLS)
                .add(ModBlocks.SAKURA_CRYSTAL_WALL.get())
                .add(ModBlocks.SAKURA_PEARL_WALL.get())
                .add(ModBlocks.GLACIAL_PRISM_WALL.get())
                .add(ModBlocks.ASTRAL_WALL.get())
                .add(ModBlocks.SAKURA_WALL.get());

        tag(BlockTags.FENCES)
                .add(ModBlocks.SAKURA_CRYSTAL_FENCE.get())
                .add(ModBlocks.SAKURA_PEARL_FENCE.get());
        tag(Tags.Blocks.FENCES)
                .add(ModBlocks.SAKURA_CRYSTAL_FENCE.get())
                .add(ModBlocks.SAKURA_PEARL_FENCE.get());

        tag(BlockTags.FENCE_GATES)
                .add(ModBlocks.SAKURA_CRYSTAL_FENCE_GATE.get())
                .add(ModBlocks.SAKURA_PEARL_FENCE_GATE.get());
        tag(Tags.Blocks.FENCE_GATES)
                .add(ModBlocks.SAKURA_CRYSTAL_FENCE_GATE.get())
                .add(ModBlocks.SAKURA_PEARL_FENCE_GATE.get());

        // Doors & Trapdoors: strictly NOT added to wooden_doors / wooden_trapdoors so zombies cannot break them
        tag(BlockTags.DOORS)
                .add(ModBlocks.ASTRAL_DOOR.get())
                .add(ModBlocks.SAKURA_DOOR.get())
                .add(ModBlocks.SAKURA_RIURI_DOOR.get())
                .add(ModBlocks.SAKURA_MEMORIAL_RIURI_DOOR.get());

        tag(BlockTags.TRAPDOORS)
                .add(ModBlocks.ASTRAL_TRAPDOOR.get())
                .add(ModBlocks.SAKURA_TRAPDOOR.get())
                .add(ModBlocks.SAKURA_RIURI_TRAPDOOR.get())
                .add(ModBlocks.SAKURA_MEMORIAL_RIURI_TRAPDOOR.get());

        tag(Tags.Blocks.GLASS_BLOCKS)
                .add(ModBlocks.SAKURA_RIURI.get())
                .add(ModBlocks.SAKURA_MEMORIAL_RIURI.get())
                .add(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get());

        tag(Tags.Blocks.GLASS_PANES)
                .add(ModBlocks.SAKURA_RIURI_PANE.get())
                .add(ModBlocks.SAKURA_MEMORIAL_RIURI_PANE.get());

        tag(BlockTags.IMPERMEABLE)
                .add(ModBlocks.SAKURA_RIURI.get())
                .add(ModBlocks.SAKURA_MEMORIAL_RIURI.get())
                .add(ModBlocks.PERMAFROST_PANTHEON_IRIDESCENT_GLASS.get());

        tag(Tags.Blocks.STORAGE_BLOCKS)
                .add(ModBlocks.ASTRAL_BLOCK.get())
                .add(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get())
                .add(ModBlocks.SAKURA_BLOCK.get())
                .add(ModBlocks.GALVANIZED_SAKURA_BLOCK.get())
                .add(ModBlocks.SAKURA_CRYSTAL_BLOCK.get())
                .add(ModBlocks.GALVANIZED_SAKURA_CRYSTAL_BLOCK.get())
                .add(ModBlocks.SAKURA_PEARL_BLOCK.get())
                .add(ModBlocks.GALVANIZED_SAKURA_PEARL_BLOCK.get())
                .add(ModBlocks.GLACIAL_PRISM_BLOCK.get())
                .add(ModBlocks.SAKURA_MEMORIAL_BLOCK.get());

        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(machineType.getBlock());
            switch (machineType) {
                // Machines crafted with SAKURA_MEMORIAL_MACHINE_CORE -> Netherite tier
                case SAKURA_GALVANIZER,
                        SAKURA_CALCINER,
                        SAKURA_GERMINATOR,
                        SAKURA_DISINTEGRATOR,
                        SAKURA_PHASOR,
                        SAKURA_SYNTHESIZER,
                        SAKURA_COLLAPSOR,
                        SAKURA_STARBREAKER,
                        SAKURA_DREAMWEAVER,
                        SAKURA_FABRICATOR -> tag(Tags.Blocks.NEEDS_NETHERITE_TOOL).add(machineType.getBlock());
                // Machines crafted with SAKURA_MACHINE_CORE -> Diamond tier
                case SAKURA_GENERATOR,
                        SAKURA_FORGER,
                        SAKURA_VACUUM_STATION,
                        SAKURA_BOTTLING_STATION,
                        SAKURA_MIXER,
                        SAKURA_TIDEVEIL,
                        SAKURA_HARMONIZER,
                        SAKURA_EMPORIUM,
                        SAKURA_POLYMERIZER,
                        SAKURA_REFLUENTOR -> tag(BlockTags.NEEDS_DIAMOND_TOOL).add(machineType.getBlock());
            }
        }

        for (com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier tier : com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier.values()) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(tier.getBlock());
            tag(BlockTags.NEEDS_IRON_TOOL).add(tier.getBlock());
        }

        // Sakura Memorial Drive / Pattern Provider / Interface -> Netherite tier
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
                ModBlocks.SAKURA_MEMORIAL_DRIVE.get(),
                ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(),
                ModBlocks.SAKURA_MEMORIAL_INTERFACE.get()
        );
        tag(Tags.Blocks.NEEDS_NETHERITE_TOOL).add(
                ModBlocks.SAKURA_MEMORIAL_DRIVE.get(),
                ModBlocks.SAKURA_MEMORIAL_PATTERN_PROVIDER.get(),
                ModBlocks.SAKURA_MEMORIAL_INTERFACE.get()
        );

        // Astral Convergence Spire multiblock series -> Netherite tier pickaxe
        var spirePick = tag(BlockTags.MINEABLE_WITH_PICKAXE);
        var spireNeth = tag(Tags.Blocks.NEEDS_NETHERITE_TOOL);
        spirePick.add(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get());
        spireNeth.add(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CASING.get());
        spirePick.add(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get());
        spireNeth.add(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get());
        for (var kind : com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind.values()) {
            Block b = kind.getBlockOrNull();
            if (b != null) {
                spirePick.add(b);
                spireNeth.add(b);
            } else {
                var optId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, kind.getId());
                spirePick.addOptional(optId);
                spireNeth.addOptional(optId);
            }
        }
        for (var tier : com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier.values()) {
            spirePick.add(tier.getBlock());
            spireNeth.add(tier.getBlock());
        }

        // Permafrost Pantheon multiblock series -> Netherite tier pickaxe (except glass)
        spirePick.add(ModBlocks.PERMAFROST_PANTHEON_CASING.get());
        spireNeth.add(ModBlocks.PERMAFROST_PANTHEON_CASING.get());
        spirePick.add(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get());
        spireNeth.add(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get());
        for (var kind : com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind.values()) {
            Block b = kind.getBlockOrNull();
            if (b != null) {
                spirePick.add(b);
                spireNeth.add(b);
            } else {
                var optId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, kind.getId());
                spirePick.addOptional(optId);
                spireNeth.addOptional(optId);
            }
        }

        // Somnium Planisphere multiblock series -> Netherite tier pickaxe
        spirePick.add(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get());
        spireNeth.add(ModBlocks.SOMNIUM_PLANISPHERE_CASING.get());
        spirePick.add(ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get());
        spireNeth.add(ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get());
        for (var kind : com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind.values()) {
            Block b = kind.getBlock();
            spirePick.add(b);
            spireNeth.add(b);
        }

        // Sakura Wonderland multiblock series (strictly after Somnium Planisphere)
        // Border Block & Border Barrier are exclusively breakable by Cosmilite Omni-Tool / Creative & immune to Wither/Dragon
        tag(BlockTags.WITHER_IMMUNE)
                .add(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get())
                .add(ModBlocks.SAKURA_WONDERLAND_BORDER_BARRIER.get());
        tag(BlockTags.DRAGON_IMMUNE)
                .add(ModBlocks.SAKURA_WONDERLAND_BORDER_BLOCK.get())
                .add(ModBlocks.SAKURA_WONDERLAND_BORDER_BARRIER.get());

        spirePick.add(ModBlocks.SAKURA_WONDERLAND_CORE.get());
        spireNeth.add(ModBlocks.SAKURA_WONDERLAND_CORE.get());
        for (var kind : com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind.values()) {
            Block b = kind.getBlock();
            spirePick.add(b);
            spireNeth.add(b);
        }

        // Mnemosyne Athenaeum multiblock series
        spirePick.add(ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get());
        spireNeth.add(ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get());
        spirePick.add(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get());
        spireNeth.add(ModBlocks.MNEMOSYNE_ATHENAEUM_CASING.get());
        spirePick.add(ModBlocks.MNEMOSYNE_ATHENAEUM_CHANDELIER.get());
        spireNeth.add(ModBlocks.MNEMOSYNE_ATHENAEUM_CHANDELIER.get());
        spirePick.add(ModBlocks.MNEMOSYNE_NODE.get());
        spireNeth.add(ModBlocks.MNEMOSYNE_NODE.get());
        for (var kind : com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind.values()) {
            Block b = kind.getBlockOrNull();
            if (b != null) {
                spirePick.add(b);
                spireNeth.add(b);
            } else {
                var optId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, kind.getId());
                spirePick.addOptional(optId);
                spireNeth.addOptional(optId);
            }
        }
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.MNEMOSYNE_ATHENAEUM_BOOKSHELF.get());
        tag(Tags.Blocks.GLASS_BLOCKS).add(ModBlocks.MNEMOSYNE_ATHENAEUM_STAINED_GLASS.get());
        tag(BlockTags.IMPERMEABLE).add(ModBlocks.MNEMOSYNE_ATHENAEUM_STAINED_GLASS.get());

        // ==================== Alice in Wonderland Dimension Blocks ====================
        tag(BlockTags.MINEABLE_WITH_SHOVEL)
                .add(ModBlocks.WONDERLAND_GRASS_BLOCK.get())
                .add(ModBlocks.WONDERLAND_SOIL.get());

        tag(BlockTags.DIRT)
                .add(ModBlocks.WONDERLAND_GRASS_BLOCK.get())
                .add(ModBlocks.WONDERLAND_SOIL.get());

        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(ModBlocks.TUMTUM_LEAVES.get())
                .add(ModBlocks.TEA_BLOSSOM_LEAVES.get())
                .add(ModBlocks.ROYAL_HEDGE.get());

        tag(BlockTags.LEAVES)
                .add(ModBlocks.TUMTUM_LEAVES.get())
                .add(ModBlocks.TEA_BLOSSOM_LEAVES.get());

        tag(BlockTags.SAPLINGS)
                .add(ModBlocks.TUMTUM_SAPLING.get())
                .add(ModBlocks.TEA_BLOSSOM_SAPLING.get());

        tag(BlockTags.SMALL_FLOWERS)
                .add(ModBlocks.WONDERLAND_WHITE_ROSE.get())
                .add(ModBlocks.WONDERLAND_PAINTED_ROSE.get())
                .add(ModBlocks.WONDERLAND_RED_ROSE.get());

        tag(BlockTags.FLOWERS)
                .add(ModBlocks.WONDERLAND_WHITE_ROSE.get())
                .add(ModBlocks.WONDERLAND_PAINTED_ROSE.get())
                .add(ModBlocks.WONDERLAND_RED_ROSE.get());

        tag(BlockTags.LOGS_THAT_BURN)
                .add(ModBlocks.TUMTUM_LOG.get())
                .add(ModBlocks.STRIPPED_TUMTUM_LOG.get())
                .add(ModBlocks.TUMTUM_WOOD.get())
                .add(ModBlocks.STRIPPED_TUMTUM_WOOD.get())
                .add(ModBlocks.TEA_BLOSSOM_LOG.get())
                .add(ModBlocks.STRIPPED_TEA_BLOSSOM_LOG.get())
                .add(ModBlocks.TEA_BLOSSOM_WOOD.get())
                .add(ModBlocks.STRIPPED_TEA_BLOSSOM_WOOD.get());

        tag(BlockTags.PLANKS)
                .add(ModBlocks.TUMTUM_PLANKS.get())
                .add(ModBlocks.TEA_BLOSSOM_PLANKS.get());

        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.TUMTUM_LOG.get())
                .add(ModBlocks.STRIPPED_TUMTUM_LOG.get())
                .add(ModBlocks.TUMTUM_WOOD.get())
                .add(ModBlocks.STRIPPED_TUMTUM_WOOD.get())
                .add(ModBlocks.TUMTUM_PLANKS.get())
                .add(ModBlocks.TUMTUM_STAIRS.get())
                .add(ModBlocks.TUMTUM_SLAB.get())
                .add(ModBlocks.TUMTUM_FENCE.get())
                .add(ModBlocks.TUMTUM_FENCE_GATE.get())
                .add(ModBlocks.TUMTUM_DOOR.get())
                .add(ModBlocks.TUMTUM_TRAPDOOR.get())
                .add(ModBlocks.TEA_BLOSSOM_LOG.get())
                .add(ModBlocks.STRIPPED_TEA_BLOSSOM_LOG.get())
                .add(ModBlocks.TEA_BLOSSOM_WOOD.get())
                .add(ModBlocks.STRIPPED_TEA_BLOSSOM_WOOD.get())
                .add(ModBlocks.TEA_BLOSSOM_PLANKS.get())
                .add(ModBlocks.TEA_BLOSSOM_STAIRS.get())
                .add(ModBlocks.TEA_BLOSSOM_SLAB.get())
                .add(ModBlocks.TEA_BLOSSOM_FENCE.get())
                .add(ModBlocks.TEA_BLOSSOM_FENCE_GATE.get())
                .add(ModBlocks.TEA_BLOSSOM_DOOR.get())
                .add(ModBlocks.TEA_BLOSSOM_TRAPDOOR.get())
                .add(ModBlocks.WONDERLAND_BLUE_MUSHROOM_BLOCK.get())
                .add(ModBlocks.WONDERLAND_PINK_MUSHROOM_BLOCK.get())
                .add(ModBlocks.WONDERLAND_MUSHROOM_STEM.get());

        pickaxeTag
                .add(ModBlocks.WONDERLAND_STONE.get())
                .add(ModBlocks.WONDERLAND_COBBLESTONE.get())
                .add(ModBlocks.WONDERLAND_STONE_BRICKS.get())
                .add(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get())
                .add(ModBlocks.WONDERLAND_STONE_BRICK_SLAB.get())
                .add(ModBlocks.WONDERLAND_STONE_BRICK_WALL.get())
                .add(ModBlocks.LOOKING_GLASS_ORE.get())
                .add(ModBlocks.SAKURA_ORE.get())
                .add(ModBlocks.GLACIAL_ORE.get())
                .add(ModBlocks.ASTRAL_ORE.get())
                .add(ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get())
                .add(ModBlocks.IVORY_CHESS_TILE.get())
                .add(ModBlocks.IVORY_CHESS_STAIRS.get())
                .add(ModBlocks.IVORY_CHESS_SLAB.get())
                .add(ModBlocks.IVORY_CHESS_WALL.get())
                .add(ModBlocks.IVORY_CHESS_PILLAR.get())
                .add(ModBlocks.ONYX_CHESS_TILE.get())
                .add(ModBlocks.ONYX_CHESS_STAIRS.get())
                .add(ModBlocks.ONYX_CHESS_SLAB.get())
                .add(ModBlocks.ONYX_CHESS_WALL.get())
                .add(ModBlocks.ONYX_CHESS_PILLAR.get())
                .add(ModBlocks.CARD_SUIT_HEART_BLOCK.get())
                .add(ModBlocks.CARD_SUIT_SPADE_BLOCK.get())
                .add(ModBlocks.CARD_SUIT_DIAMOND_BLOCK.get())
                .add(ModBlocks.CARD_SUIT_CLUB_BLOCK.get())
                .add(ModBlocks.HEART_PALACE_LAMP.get())
                .add(ModBlocks.LOOKING_GLASS_ANCHOR.get())
                .add(ModBlocks.QUEEN_OF_HEARTS_TROPHY.get())
                .add(ModBlocks.CHESS_PROMOTION_PEDESTAL.get());

        ironTag
                .add(ModBlocks.LOOKING_GLASS_ORE.get())
                .add(ModBlocks.SAKURA_ORE.get())
                .add(ModBlocks.GLACIAL_ORE.get())
                .add(ModBlocks.LOOKING_GLASS_CRYSTAL_BLOCK.get())
                .add(ModBlocks.LOOKING_GLASS_ANCHOR.get());

        diamondTag.add(ModBlocks.ASTRAL_ORE.get());

        // Top-level ORES tag only (no c:ores/<material> subtags so external mods never auto-generate 3x-5x chains!)
        tag(Tags.Blocks.ORES)
                .add(ModBlocks.LOOKING_GLASS_ORE.get())
                .add(ModBlocks.SAKURA_ORE.get())
                .add(ModBlocks.GLACIAL_ORE.get())
                .add(ModBlocks.ASTRAL_ORE.get());

        tag(BlockTags.STAIRS)
                .add(ModBlocks.WONDERLAND_STONE_BRICK_STAIRS.get())
                .add(ModBlocks.TUMTUM_STAIRS.get())
                .add(ModBlocks.TEA_BLOSSOM_STAIRS.get())
                .add(ModBlocks.IVORY_CHESS_STAIRS.get())
                .add(ModBlocks.ONYX_CHESS_STAIRS.get());
        tag(BlockTags.SLABS)
                .add(ModBlocks.WONDERLAND_STONE_BRICK_SLAB.get())
                .add(ModBlocks.TUMTUM_SLAB.get())
                .add(ModBlocks.TEA_BLOSSOM_SLAB.get())
                .add(ModBlocks.IVORY_CHESS_SLAB.get())
                .add(ModBlocks.ONYX_CHESS_SLAB.get());
        tag(BlockTags.WALLS)
                .add(ModBlocks.WONDERLAND_STONE_BRICK_WALL.get())
                .add(ModBlocks.IVORY_CHESS_WALL.get())
                .add(ModBlocks.ONYX_CHESS_WALL.get());
        tag(BlockTags.WOODEN_FENCES).add(ModBlocks.TUMTUM_FENCE.get()).add(ModBlocks.TEA_BLOSSOM_FENCE.get());
        tag(BlockTags.FENCES).add(ModBlocks.TUMTUM_FENCE.get()).add(ModBlocks.TEA_BLOSSOM_FENCE.get());
        tag(BlockTags.FENCE_GATES).add(ModBlocks.TUMTUM_FENCE_GATE.get()).add(ModBlocks.TEA_BLOSSOM_FENCE_GATE.get());
        tag(BlockTags.WOODEN_DOORS).add(ModBlocks.TUMTUM_DOOR.get()).add(ModBlocks.TEA_BLOSSOM_DOOR.get());
        tag(BlockTags.DOORS).add(ModBlocks.TUMTUM_DOOR.get()).add(ModBlocks.TEA_BLOSSOM_DOOR.get());
        tag(BlockTags.MOB_INTERACTABLE_DOORS).add(ModBlocks.TUMTUM_DOOR.get()).add(ModBlocks.TEA_BLOSSOM_DOOR.get());
        tag(BlockTags.WOODEN_TRAPDOORS).add(ModBlocks.TUMTUM_TRAPDOOR.get()).add(ModBlocks.TEA_BLOSSOM_TRAPDOOR.get());
        tag(BlockTags.TRAPDOORS).add(ModBlocks.TUMTUM_TRAPDOOR.get()).add(ModBlocks.TEA_BLOSSOM_TRAPDOOR.get());
        tag(Tags.Blocks.GLASS_BLOCKS).add(ModBlocks.LOOKING_GLASS_BLOCK.get());
        tag(BlockTags.IMPERMEABLE).add(ModBlocks.LOOKING_GLASS_BLOCK.get());
        tag(BlockTags.WITHER_IMMUNE)
                .add(ModBlocks.LOOKING_GLASS_ANCHOR.get())
                .add(ModBlocks.QUEEN_TRIAL_ALTAR.get())
                .add(ModBlocks.CHESS_PROMOTION_PEDESTAL.get())
                .add(ModBlocks.WONDERLAND_KEYHOLE_DOOR.get());
        tag(BlockTags.DRAGON_IMMUNE)
                .add(ModBlocks.LOOKING_GLASS_ANCHOR.get())
                .add(ModBlocks.QUEEN_TRIAL_ALTAR.get())
                .add(ModBlocks.CHESS_PROMOTION_PEDESTAL.get())
                .add(ModBlocks.WONDERLAND_KEYHOLE_DOOR.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.WONDERLAND_KEYHOLE_DOOR.get())
                .add(ModBlocks.LOOKING_GLASS_PATTERN_PROVIDER.get())
                .add(ModBlocks.CHESHIRE_PHASE_CONNECTOR.get())
                .add(ModBlocks.CHRONO_WATCH_ACCELERATOR.get())
                .add(ModBlocks.FOUR_SUIT_CELESTIAL_ANCHOR.get());

        // Empty tag for Cosmilite Omni-Tool (highest possible harvest tier)
        tag(com.sakurarina.sakuramemorial.util.ModTags.Blocks.INCORRECT_FOR_COSMILITE_OMNI_TOOL);
    }
}
