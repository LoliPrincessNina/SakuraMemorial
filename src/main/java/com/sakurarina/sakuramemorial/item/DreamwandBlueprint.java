package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint;
import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * The 5 ordered blueprint modes supported by the Dreamwand (幻夢法杖):
 * <ol start="0">
 *   <li>{@link #NONE}</li>
 *   <li>{@link #ASTRAL_CONVERGENCE_SPIRE}</li>
 *   <li>{@link #PERMAFROST_PANTHEON}</li>
 *   <li>{@link #SOMNIUM_PLANISPHERE}</li>
 *   <li>{@link #SAKURA_WONDERLAND}</li>
 * </ol>
 */
public enum DreamwandBlueprint implements StringRepresentable {
    NONE("none"),
    ASTRAL_CONVERGENCE_SPIRE("astral_convergence_spire"),
    PERMAFROST_PANTHEON("permafrost_pantheon"),
    SOMNIUM_PLANISPHERE("somnium_planisphere"),
    SAKURA_WONDERLAND("sakura_wonderland"),
    MNEMOSYNE_ATHENAEUM("mnemosyne_athenaeum");

    public static final Codec<DreamwandBlueprint> CODEC = StringRepresentable.fromEnum(DreamwandBlueprint::values);
    private static final DreamwandBlueprint[] VALUES = values();

    private final String serializedName;
    private final String translationKey;

    DreamwandBlueprint(String serializedName) {
        this.serializedName = serializedName.toLowerCase(Locale.ROOT);
        this.translationKey = "tooltip.sakuramemorial.dreamwand.mode." + this.serializedName;
    }

    @Override
    public String getSerializedName() {
        return serializedName;
    }

    public String translationKey() {
        return translationKey;
    }

    public Component displayName() {
        return Component.translatable(translationKey);
    }

    public DreamwandBlueprint next() {
        return VALUES[(ordinal() + 1) % VALUES.length];
    }

    public static DreamwandBlueprint byOrdinal(int ordinal) {
        if (ordinal < 0 || ordinal >= VALUES.length) {
            return NONE;
        }
        return VALUES[ordinal];
    }

    @Nullable
    public MultiblockBlueprint getBlueprint() {
        return switch (this) {
            case NONE -> null;
            case ASTRAL_CONVERGENCE_SPIRE -> AstralSpireBlueprint.get();
            case PERMAFROST_PANTHEON -> PermafrostPantheonBlueprint.get();
            case SOMNIUM_PLANISPHERE -> SomniumPlanisphereBlueprint.get();
            case SAKURA_WONDERLAND -> SakuraWonderlandBlueprint.get();
            case MNEMOSYNE_ATHENAEUM -> com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.get();
        };
    }

    @Nullable
    public Block getControllerBlock() {
        return switch (this) {
            case NONE -> null;
            case ASTRAL_CONVERGENCE_SPIRE -> ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get();
            case PERMAFROST_PANTHEON -> ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get();
            case SOMNIUM_PLANISPHERE -> ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get();
            case SAKURA_WONDERLAND -> ModBlocks.SAKURA_WONDERLAND_CORE.get();
            case MNEMOSYNE_ATHENAEUM -> ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get();
        };
    }

    @Nullable
    public static DreamwandBlueprint fromControllerState(BlockState state) {
        Block block = state.getBlock();
        if (block == ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get()) {
            return ASTRAL_CONVERGENCE_SPIRE;
        }
        if (block == ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get()) {
            return PERMAFROST_PANTHEON;
        }
        if (block == ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get()) {
            return SOMNIUM_PLANISPHERE;
        }
        if (block == ModBlocks.SAKURA_WONDERLAND_CORE.get()) {
            return SAKURA_WONDERLAND;
        }
        if (block == ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get()) {
            return MNEMOSYNE_ATHENAEUM;
        }
        return null;
    }

    public boolean isControllerRole(String role) {
        return switch (this) {
            case ASTRAL_CONVERGENCE_SPIRE -> AstralSpireBlueprint.ROLE_CONTROLLER.equals(role);
            case PERMAFROST_PANTHEON -> PermafrostPantheonBlueprint.ROLE_CONTROLLER.equals(role);
            case SOMNIUM_PLANISPHERE -> SomniumPlanisphereBlueprint.ROLE_CONTROLLER.equals(role);
            case SAKURA_WONDERLAND -> SakuraWonderlandBlueprint.ROLE_CORE.equals(role);
            case MNEMOSYNE_ATHENAEUM -> com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.ROLE_CORE.equals(role);
            case NONE -> false;
        };
    }

    /**
     * Positions where any block (or air) is valid and should neither be auto-placed nor flagged red.
     */
    public boolean isFreeAccessRole(String role) {
        return false;
    }

    /**
     * Positions that MUST remain air (not auto-placed, but flagged red during preview if obstructed).
     */
    public boolean isRequiredAirRole(String role) {
        return switch (this) {
            case ASTRAL_CONVERGENCE_SPIRE -> AstralSpireBlueprint.ROLE_CORE_AIR.equals(role);
            case PERMAFROST_PANTHEON -> PermafrostPantheonBlueprint.ROLE_VFX_AIR.equals(role);
            case SOMNIUM_PLANISPHERE -> SomniumPlanisphereBlueprint.ROLE_VFX_AIR.equals(role);
            case SAKURA_WONDERLAND -> SakuraWonderlandBlueprint.ROLE_VFX_AIR.equals(role);
            case MNEMOSYNE_ATHENAEUM -> com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint.ROLE_VFX_AIR.equals(role);
            case NONE -> false;
        };
    }

    public static net.minecraft.core.Direction getControllerFacing(BlockState state) {
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        }
        return net.minecraft.core.Direction.NORTH;
    }
}
