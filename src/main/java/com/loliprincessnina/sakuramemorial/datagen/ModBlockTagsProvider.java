package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagsProvider extends BlockTagsProvider {

    public ModBlockTagsProvider(PackOutput output,
                                CompletableFuture<HolderLookup.Provider> lookupProvider,
                                ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, SakuraMemorial.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.ASTRAL_BLOCK.get())
                .add(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get())
                .add(ModBlocks.SAKURA_BLOCK.get())
                .add(ModBlocks.GALVANIZED_SAKURA_BLOCK.get())
                .add(ModBlocks.SAKURA_CRYSTAL_BLOCK.get())
                .add(ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL.get())
                .add(ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL.get())
                .add(ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get())
                .add(ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL.get())
                .add(ModBlocks.SMALL_SAKURA_CRYSTAL_BUD.get())
                .add(ModBlocks.MEDIUM_SAKURA_CRYSTAL_BUD.get())
                .add(ModBlocks.LARGE_SAKURA_CRYSTAL_BUD.get())
                .add(ModBlocks.SAKURA_CRYSTAL_CLUSTER.get())
                .add(ModBlocks.SAKURA_PEARL_BLOCK.get())
                .add(ModBlocks.GLACIAL_PRISM_BLOCK.get())
                .add(ModBlocks.SAKURA_MEMORIAL_BLOCK.get())
                .add(ModBlocks.SAKURA_MACHINE_CORE.get())
                .add(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get());

        tag(Tags.Blocks.NEEDS_NETHERITE_TOOL)
                .add(ModBlocks.ASTRAL_BLOCK.get())
                .add(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get())
                .add(ModBlocks.SAKURA_MEMORIAL_BLOCK.get())
                .add(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get());
        tag(BlockTags.NEEDS_DIAMOND_TOOL)
                .add(ModBlocks.SAKURA_BLOCK.get())
                .add(ModBlocks.GALVANIZED_SAKURA_BLOCK.get())
                .add(ModBlocks.SAKURA_MACHINE_CORE.get());
        tag(BlockTags.NEEDS_IRON_TOOL)
                .add(ModBlocks.SAKURA_CRYSTAL_BLOCK.get())
                .add(ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL.get())
                .add(ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL.get())
                .add(ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get())
                .add(ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL.get())
                .add(ModBlocks.SAKURA_PEARL_BLOCK.get())
                .add(ModBlocks.GLACIAL_PRISM_BLOCK.get());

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
                        SAKURA_STARBREAKER,
                        SAKURA_POLYMERIZER,
                        SAKURA_REFLUENTOR -> tag(BlockTags.NEEDS_DIAMOND_TOOL).add(machineType.getBlock());
            }
        }

        for (com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier tier : com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier.values()) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(tier.getBlock());
            tag(BlockTags.NEEDS_IRON_TOOL).add(tier.getBlock());
        }

        // Sakura Memorial Drive is crafted with SAKURA_MEMORIAL_MACHINE_CORE -> Netherite tier
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.SAKURA_MEMORIAL_DRIVE.get());
        tag(Tags.Blocks.NEEDS_NETHERITE_TOOL).add(ModBlocks.SAKURA_MEMORIAL_DRIVE.get());

        // Empty tag for Cosmilite Omni-Tool (highest possible harvest tier)
        tag(com.loliprincessnina.sakuramemorial.util.ModTags.Blocks.INCORRECT_FOR_COSMILITE_OMNI_TOOL);
    }
}