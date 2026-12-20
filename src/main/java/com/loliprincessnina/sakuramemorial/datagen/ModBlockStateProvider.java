package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.ModBlocks;
import com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellBlock;
import com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier;
import com.loliprincessnina.sakuramemorial.block.SakuraMachineBlock;
import com.loliprincessnina.sakuramemorial.block.SakuraMemorialDriveBlock;
import com.loliprincessnina.sakuramemorial.fluid.ModFluids;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {

    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, SakuraMemorial.MOD_ID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlockWithItem(
                ModBlocks.ASTRAL_BLOCK.get(),
                models().cubeAll(ModBlocks.ASTRAL_BLOCK.getId().getPath(), modLoc("block/astral_block"))
        );
        simpleBlockWithItem(
                ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get(),
                models().cubeAll(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.getId().getPath(), modLoc("block/enlightened_astral_block"))
        );
        simpleBlockWithItem(
                ModBlocks.SAKURA_BLOCK.get(),
                models().cubeAll(ModBlocks.SAKURA_BLOCK.getId().getPath(), modLoc("block/sakura_block"))
        );
        simpleBlockWithItem(
                ModBlocks.GALVANIZED_SAKURA_BLOCK.get(),
                models().cubeAll(ModBlocks.GALVANIZED_SAKURA_BLOCK.getId().getPath(), modLoc("block/galvanized_sakura_block"))
        );
        simpleBlockWithItem(
                ModBlocks.SAKURA_CRYSTAL_BLOCK.get(),
                models().cubeAll(ModBlocks.SAKURA_CRYSTAL_BLOCK.getId().getPath(), modLoc("block/sakura_crystal_block"))
        );
        simpleBlockWithItem(
                ModBlocks.DAMAGED_BUDDING_SAKURA_CRYSTAL.get(),
                models().cubeAll("damaged_budding_sakura_crystal", modLoc("block/damaged_budding_sakura_crystal"))
        );
        simpleBlockWithItem(
                ModBlocks.CHIPPED_BUDDING_SAKURA_CRYSTAL.get(),
                models().cubeAll("chipped_budding_sakura_crystal", modLoc("block/chipped_budding_sakura_crystal"))
        );
        simpleBlockWithItem(
                ModBlocks.FLAWED_BUDDING_SAKURA_CRYSTAL.get(),
                models().cubeAll("flawed_budding_sakura_crystal", modLoc("block/flawed_budding_sakura_crystal"))
        );
        simpleBlockWithItem(
                ModBlocks.FLAWLESS_BUDDING_SAKURA_CRYSTAL.get(),
                models().cubeAll("flawless_budding_sakura_crystal", modLoc("block/flawless_budding_sakura_crystal"))
        );
        registerCrystalCluster(ModBlocks.SMALL_SAKURA_CRYSTAL_BUD.get(), "small_sakura_crystal_bud");
        registerCrystalCluster(ModBlocks.MEDIUM_SAKURA_CRYSTAL_BUD.get(), "medium_sakura_crystal_bud");
        registerCrystalCluster(ModBlocks.LARGE_SAKURA_CRYSTAL_BUD.get(), "large_sakura_crystal_bud");
        registerCrystalCluster(ModBlocks.SAKURA_CRYSTAL_CLUSTER.get(), "sakura_crystal_cluster");
        simpleBlockWithItem(
                ModBlocks.SAKURA_PEARL_BLOCK.get(),
                models().cubeAll(ModBlocks.SAKURA_PEARL_BLOCK.getId().getPath(), modLoc("block/sakura_pearl_block"))
        );
        simpleBlockWithItem(
                ModBlocks.GLACIAL_PRISM_BLOCK.get(),
                models().cubeAll(ModBlocks.GLACIAL_PRISM_BLOCK.getId().getPath(), modLoc("block/glacial_prism_block"))
        );
        simpleBlockWithItem(
                ModBlocks.SAKURA_MEMORIAL_BLOCK.get(),
                models().cubeAll(ModBlocks.SAKURA_MEMORIAL_BLOCK.getId().getPath(), modLoc("block/sakura_memorial_block"))
        );
        simpleBlockWithItem(
                ModBlocks.SAKURA_RIURI.get(),
                models().cubeAll(ModBlocks.SAKURA_RIURI.getId().getPath(), modLoc("block/sakura_riuri"))
                        .renderType("translucent")
        );
        simpleBlockWithItem(
                ModBlocks.SAKURA_MEMORIAL_RIURI.get(),
                models().cubeAll(ModBlocks.SAKURA_MEMORIAL_RIURI.getId().getPath(), modLoc("block/sakura_memorial_riuri"))
                        .renderType("translucent")
        );
        simpleBlockWithItem(
                ModBlocks.SAKURA_MACHINE_CORE.get(),
                models().cubeAll(ModBlocks.SAKURA_MACHINE_CORE.getId().getPath(), modLoc("block/sakura_machine_core"))
        );
        simpleBlockWithItem(
                ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.get(),
                models().cubeAll(ModBlocks.SAKURA_MEMORIAL_MACHINE_CORE.getId().getPath(), modLoc("block/sakura_memorial_machine_core"))
        );

        for (SakuraMachineType machineType : SakuraMachineType.values()) {
            registerMachineBlock(machineType);
        }

        for (SakuraEnergyCellTier tier : SakuraEnergyCellTier.values()) {
            registerEnergyCellBlock(tier);
        }

        registerDriveBlock();

        for (ModFluids.FluidEntry fluid : ModFluids.ALL_FLUIDS) {
            simpleBlock(
                    fluid.block().get(),
                    models().getBuilder(fluid.name() + "_fluid_block")
                            .texture("particle", fluid.stillTexture())
            );
        }
    }

    private void registerDriveBlock() {
        String id = "sakura_memorial_drive";
        ModelFile onlineModel = models().getExistingFile(modLoc("block/" + id));
        ModelFile offlineModel = models().getExistingFile(modLoc("block/" + id + "_off"));
        ModelFile baseItemModel = models().getExistingFile(modLoc("block/drive/sakura_drive_base_off"));

        getVariantBuilder(ModBlocks.SAKURA_MEMORIAL_DRIVE.get()).forAllStates(state -> {
            Direction facing = state.getValue(SakuraMemorialDriveBlock.FACING);
            boolean online = state.getValue(SakuraMemorialDriveBlock.ONLINE);
            int rotY = ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder()
                    .modelFile(online ? onlineModel : offlineModel)
                    .rotationY(rotY)
                    .build();
        });

        simpleBlockItem(ModBlocks.SAKURA_MEMORIAL_DRIVE.get(), baseItemModel);
    }

    private void registerEnergyCellBlock(SakuraEnergyCellTier tier) {
        Block block = tier.getBlock();
        String id = tier.getId();
        ModelFile[] onlineModels = new ModelFile[SakuraEnergyCellBlock.MAX_FULLNESS + 1];
        ModelFile[] offlineModels = new ModelFile[SakuraEnergyCellBlock.MAX_FULLNESS + 1];
        for (int f = 0; f <= SakuraEnergyCellBlock.MAX_FULLNESS; f++) {
            onlineModels[f] = models().cubeAll(id + "_" + f, modLoc("block/" + id + "_" + f));
            offlineModels[f] = models().cubeAll(id + "_" + f + "_off", modLoc("block/" + id + "_" + f + "_off"));
        }
        getVariantBuilder(block).forAllStates(state -> {
            int f = state.getValue(SakuraEnergyCellBlock.FULLNESS);
            boolean online = state.getValue(SakuraEnergyCellBlock.ONLINE);
            return ConfiguredModel.builder()
                    .modelFile(online ? onlineModels[f] : offlineModels[f])
                    .build();
        });
        simpleBlockItem(block, offlineModels[0]);
    }

    private void registerMachineBlock(SakuraMachineType machineType) {
        String id = machineType.getId();
        if (models().existingFileHelper.exists(modLoc("blockstates/" + id + ".json"), net.minecraft.server.packs.PackType.CLIENT_RESOURCES)) {
            return;
        }
        if (!models().existingFileHelper.exists(modLoc("textures/block/" + id + "_front.png"), net.minecraft.server.packs.PackType.CLIENT_RESOURCES)) {
            return;
        }
        ResourceLocation parentBase = modLoc("block/sakura_machine_base");
        ResourceLocation topOff = modLoc("block/" + id + "_top");
        ResourceLocation topOn = models().existingFileHelper.exists(
                modLoc("textures/block/" + id + "_top_on.png"),
                net.minecraft.server.packs.PackType.CLIENT_RESOURCES)
                ? modLoc("block/" + id + "_top_on")
                : topOff;
        ResourceLocation frontOff = modLoc("block/" + id + "_front");
        ResourceLocation frontOn = modLoc("block/" + id + "_front_on");

        ModelFile offModel = models().withExistingParent(id, parentBase)
                .texture("front", frontOff)
                .texture("top", topOff);
        ModelFile onModel = models().withExistingParent(id + "_on", parentBase)
                .texture("front", frontOn)
                .texture("top", topOn);

        getVariantBuilder(machineType.getBlock()).forAllStates(state -> {
            Direction facing = state.getValue(SakuraMachineBlock.FACING);
            boolean working = state.getValue(SakuraMachineBlock.WORKING);
            int rotY = ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder()
                    .modelFile(working ? onModel : offModel)
                    .rotationY(rotY)
                    .build();
        });

        simpleBlockItem(machineType.getBlock(), offModel);
    }

    private void registerCrystalCluster(Block block, String name) {
        ModelFile crossModel = models().cross(name, modLoc("block/" + name)).renderType("cutout");
        getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction facing = state.getValue(AmethystClusterBlock.FACING);
            int rotX = switch (facing) {
                case UP -> 0;
                case DOWN -> 180;
                default -> 90;
            };
            int rotY = switch (facing) {
                case SOUTH -> 180;
                case WEST -> 270;
                case EAST -> 90;
                default -> 0;
            };
            return ConfiguredModel.builder()
                    .modelFile(crossModel)
                    .rotationX(rotX)
                    .rotationY(rotY)
                    .build();
        }, AmethystClusterBlock.WATERLOGGED);

        itemModels().withExistingParent(name, "item/generated")
                .texture("layer0", modLoc("block/" + name));
    }
}
