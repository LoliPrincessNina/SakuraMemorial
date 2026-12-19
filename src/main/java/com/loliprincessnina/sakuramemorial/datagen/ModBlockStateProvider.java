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
        ModelFile offModel = models().orientableWithBottom(
                id,
                modLoc("block/" + id + "_side"),
                modLoc("block/" + id + "_front"),
                modLoc("block/" + id + "_bottom"),
                modLoc("block/" + id + "_top")
        );
        ModelFile onModel = models().orientableWithBottom(
                id + "_on",
                modLoc("block/" + id + "_side"),
                modLoc("block/" + id + "_front_on"),
                modLoc("block/" + id + "_bottom"),
                modLoc("block/" + id + "_top")
        );

        getVariantBuilder(ModBlocks.SAKURA_MEMORIAL_DRIVE.get()).forAllStates(state -> {
            Direction facing = state.getValue(SakuraMemorialDriveBlock.FACING);
            boolean online = state.getValue(SakuraMemorialDriveBlock.ONLINE);
            int rotY = ((int) facing.toYRot() + 180) % 360;
            return ConfiguredModel.builder()
                    .modelFile(online ? onModel : offModel)
                    .rotationY(rotY)
                    .build();
        });

        simpleBlockItem(ModBlocks.SAKURA_MEMORIAL_DRIVE.get(), offModel);
    }

    private void registerEnergyCellBlock(SakuraEnergyCellTier tier) {
        Block block = tier.getBlock();
        String id = tier.getId();
        ModelFile[] models = new ModelFile[SakuraEnergyCellBlock.MAX_FULLNESS + 1];
        for (int f = 0; f <= SakuraEnergyCellBlock.MAX_FULLNESS; f++) {
            models[f] = models().cubeAll(id + "_" + f, modLoc("block/" + id + "_" + f));
        }
        getVariantBuilder(block).forAllStates(state -> {
            int f = state.getValue(SakuraEnergyCellBlock.FULLNESS);
            return ConfiguredModel.builder().modelFile(models[f]).build();
        });
        simpleBlockItem(block, models[0]);
    }

    private void registerMachineBlock(SakuraMachineType machineType) {
        String id = machineType.getId();
        if (!models().existingFileHelper.exists(modLoc("textures/block/" + id + "_side.png"), net.minecraft.server.packs.PackType.CLIENT_RESOURCES)) {
            return;
        }
        ResourceLocation side = modLoc("block/" + id + "_side");
        ResourceLocation top = modLoc("block/" + id + "_top");
        ResourceLocation bottom = modLoc("block/" + id + "_bottom");
        ResourceLocation frontOff = modLoc("block/" + id + "_front");
        ResourceLocation frontOn = modLoc("block/" + id + "_front_on");

        ModelFile offModel = models().orientableWithBottom(id, side, frontOff, bottom, top);
        ModelFile onModel = models().orientableWithBottom(id + "_on", side, frontOn, bottom, top);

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
