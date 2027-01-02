package com.sakurarina.sakuramemorial.block;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/**
 * Custom {@link BlockSetType} definitions for Sakura Memorial decorative doors and trapdoors.
 * All sets enable {@code canOpenByHand = true} so players can toggle them directly by right-clicking,
 * while keeping them out of {@code minecraft:wooden_doors} so zombies cannot break them down.
 */
public final class ModBlockSetTypes {

    public static final BlockSetType SAKURA = BlockSetType.register(new BlockSetType(
            SakuraMemorial.MOD_ID + ":sakura",
            true,
            true,
            true,
            BlockSetType.PressurePlateSensitivity.EVERYTHING,
            SoundType.METAL,
            SoundEvents.IRON_DOOR_CLOSE,
            SoundEvents.IRON_DOOR_OPEN,
            SoundEvents.IRON_TRAPDOOR_CLOSE,
            SoundEvents.IRON_TRAPDOOR_OPEN,
            SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF,
            SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
            SoundEvents.STONE_BUTTON_CLICK_OFF,
            SoundEvents.STONE_BUTTON_CLICK_ON
    ));

    public static final BlockSetType ASTRAL = BlockSetType.register(new BlockSetType(
            SakuraMemorial.MOD_ID + ":astral",
            true,
            true,
            true,
            BlockSetType.PressurePlateSensitivity.EVERYTHING,
            SoundType.NETHERITE_BLOCK,
            SoundEvents.IRON_DOOR_CLOSE,
            SoundEvents.IRON_DOOR_OPEN,
            SoundEvents.IRON_TRAPDOOR_CLOSE,
            SoundEvents.IRON_TRAPDOOR_OPEN,
            SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF,
            SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
            SoundEvents.STONE_BUTTON_CLICK_OFF,
            SoundEvents.STONE_BUTTON_CLICK_ON
    ));

    public static final BlockSetType RIURI = BlockSetType.register(new BlockSetType(
            SakuraMemorial.MOD_ID + ":riuri",
            true,
            true,
            true,
            BlockSetType.PressurePlateSensitivity.EVERYTHING,
            SoundType.GLASS,
            SoundEvents.COPPER_DOOR_CLOSE,
            SoundEvents.COPPER_DOOR_OPEN,
            SoundEvents.COPPER_TRAPDOOR_CLOSE,
            SoundEvents.COPPER_TRAPDOOR_OPEN,
            SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF,
            SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
            SoundEvents.STONE_BUTTON_CLICK_OFF,
            SoundEvents.STONE_BUTTON_CLICK_ON
    ));

    public static final BlockSetType TUMTUM = BlockSetType.register(new BlockSetType(
            SakuraMemorial.MOD_ID + ":tumtum",
            true,
            true,
            true,
            BlockSetType.PressurePlateSensitivity.EVERYTHING,
            SoundType.WOOD,
            SoundEvents.CHERRY_WOOD_DOOR_CLOSE,
            SoundEvents.CHERRY_WOOD_DOOR_OPEN,
            SoundEvents.CHERRY_WOOD_TRAPDOOR_CLOSE,
            SoundEvents.CHERRY_WOOD_TRAPDOOR_OPEN,
            SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_OFF,
            SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_ON,
            SoundEvents.CHERRY_WOOD_BUTTON_CLICK_OFF,
            SoundEvents.CHERRY_WOOD_BUTTON_CLICK_ON
    ));

    public static final net.minecraft.world.level.block.state.properties.WoodType TUMTUM_WOOD =
            net.minecraft.world.level.block.state.properties.WoodType.register(
                    new net.minecraft.world.level.block.state.properties.WoodType(
                            SakuraMemorial.MOD_ID + ":tumtum",
                            TUMTUM
                    )
            );

    public static final BlockSetType TEA_BLOSSOM = BlockSetType.register(new BlockSetType(
            SakuraMemorial.MOD_ID + ":tea_blossom",
            true,
            true,
            true,
            BlockSetType.PressurePlateSensitivity.EVERYTHING,
            SoundType.WOOD,
            SoundEvents.CHERRY_WOOD_DOOR_CLOSE,
            SoundEvents.CHERRY_WOOD_DOOR_OPEN,
            SoundEvents.CHERRY_WOOD_TRAPDOOR_CLOSE,
            SoundEvents.CHERRY_WOOD_TRAPDOOR_OPEN,
            SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_OFF,
            SoundEvents.CHERRY_WOOD_PRESSURE_PLATE_CLICK_ON,
            SoundEvents.CHERRY_WOOD_BUTTON_CLICK_OFF,
            SoundEvents.CHERRY_WOOD_BUTTON_CLICK_ON
    ));

    public static final net.minecraft.world.level.block.state.properties.WoodType TEA_BLOSSOM_WOOD =
            net.minecraft.world.level.block.state.properties.WoodType.register(
                    new net.minecraft.world.level.block.state.properties.WoodType(
                            SakuraMemorial.MOD_ID + ":tea_blossom",
                            TEA_BLOSSOM
                    )
            );

    private ModBlockSetTypes() {
    }
}
