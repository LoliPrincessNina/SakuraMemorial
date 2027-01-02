package com.sakurarina.sakuramemorial.machine;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.recipe.FunctionItemMatcher;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.apache.maven.artifact.versioning.ArtifactVersion;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.function.Supplier;

/**
 * Defines the 8 Sakura Memorial AE2-integrated machines, their slot/tank counts,
 * function-slot whitelists, GUI layout geometry, and 1+4 upgrade panel geometry.
 */
public enum SakuraMachineType implements StringRepresentable {

    // ==================== 4.1 能源與基礎機器 ====================
    SAKURA_GENERATOR(
            "sakura_generator",
            32, 8,
            0,
            0, 1,
            true, false,
            List.of(SakuraMachineMode.SMELTING),
            226, 196,
            -1000, -1000,
            12, 19, 50,
            43, 18,
            74, 18,
            -1, -1,
            -1000, -1000,
            -1, -1,
            -1, -1
    ),
    SAKURA_GALVANIZER(
            "sakura_galvanizer",
            32, 8,
            0,
            0, 1,
            false, false,
            List.of(SakuraMachineMode.AE_CHARGER),
            204, 196,
            -1000, -1000,
            12, 39, 30,
            -1, -1,
            51, 18,
            -1, -1,
            -1000, -1000,
            -1, -1,
            -1, -1
    ),
    SAKURA_FORGER(
            "sakura_forger",
            16, 4,
            0,
            16, 4,
            false, false,
            List.of(SakuraMachineMode.FORGING),
            212, 196,
            -1000, -1000,
            12, 19, 50,
            -1, -1,
            30, 18,
            -1, -1,
            108, 45,
            132, 18,
            -1, -1
    ),
    SAKURA_VACUUM_STATION(
            "sakura_vacuum_station",
            4, 1,
            0,
            4, 1,
            false, true,
            List.of(SakuraMachineMode.VACUUM),
            184, 196,
            -1000, -1000,
            12, 19, 50,
            -1, -1,
            36, 18,
            -1, -1,
            65, 45,
            96, 18,
            124, 18
    ),
    SAKURA_BOTTLING_STATION(
            "sakura_bottling_station",
            4, 1,
            0,
            4, 1,
            true, false,
            List.of(SakuraMachineMode.BOTTLING),
            184, 196,
            -1000, -1000,
            12, 19, 50,
            39, 18,
            86, 18,
            -1, -1,
            116, 45,
            146, 18,
            -1, -1
    ),
    SAKURA_MIXER(
            "sakura_mixer",
            4, 1,
            0,
            3, 1,
            true, false,
            List.of(SakuraMachineMode.BREWING),
            184, 196,
            -1000, -1000,
            12, 19, 50,
            35, 18,
            82, 27,
            -1, -1,
            112, 45,
            142, 27,
            -1, -1
    ),
    SAKURA_TIDEVEIL(
            "sakura_tideveil",
            0, 1,
            1,
            32, 8,
            true, false,
            List.of(SakuraMachineMode.FISHING),
            218, 196,
            -1000, -1000,
            12, 39, 30,
            30, 18,
            -1, -1,
            7, 18,
            44, 45,
            66, 18,
            -1, -1
    ),
    SAKURA_HARMONIZER(
            "sakura_harmonizer",
            16, 4,
            0,
            16, 4,
            false, false,
            List.of(SakuraMachineMode.HARMONIZING),
            212, 196,
            -1000, -1000,
            12, 19, 50,
            -1, -1,
            30, 18,
            -1, -1,
            108, 45,
            132, 18,
            -1, -1
    ),
    SAKURA_EMPORIUM(
            "sakura_emporium",
            16, 4,
            0,
            16, 4,
            false, false,
            List.of(SakuraMachineMode.TRADING),
            212, 196,
            7, 18,
            12, 39, 30,
            -1, -1,
            30, 18,
            -1, -1,
            108, 45,
            132, 18,
            -1, -1
    ),
    SAKURA_STARBREAKER(
            "sakura_starbreaker",
            16, 4,
            0,
            16, 4,
            false, false,
            List.of(SakuraMachineMode.STARBREAKING),
            212, 196,
            7, 18,
            12, 39, 30,
            -1, -1,
            30, 18,
            -1, -1,
            108, 45,
            132, 18,
            -1, -1
    ),
    // ==================== 4.2 繁櫻匯鑄儀 ====================
    SAKURA_POLYMERIZER(
            "sakura_polymerizer",
            4, 1,
            0,
            4, 1,
            true, true,
            List.of(SakuraMachineMode.POLYMERIZE),
            184, 196,
            7, 18,
            12, 39, 30,
            36, 18,
            60, 18,
            -1, -1,
            92, 45,
            124, 18,
            156, 18
    ),
    // ==================== 4.3 繁櫻迴流儀 ====================
    SAKURA_REFLUENTOR(
            "sakura_refluentor",
            16, 4,
            0,
            16, 4,
            true, false,
            List.of(
                    SakuraMachineMode.DYEING,
                    SakuraMachineMode.AE_CHARGER,
                    SakuraMachineMode.ENLIGHTENING,
                    SakuraMachineMode.ATOMIC_RECONSTRUCTOR,
                    SakuraMachineMode.EMPOWERER,
                    SakuraMachineMode.POWAH_ENERGIZING,
                    SakuraMachineMode.FLUID_INFUSION,
                    SakuraMachineMode.WORLD_TRANSFORM,
                    SakuraMachineMode.GRAVITY_TRANSFORM,
                    SakuraMachineMode.LIGHTNING_TRANSFORM,
                    SakuraMachineMode.DATA_CONVERSION,
                    SakuraMachineMode.CRYSTAL_FIXER
            ),
            226, 196,
            7, 18,
            12, 39, 30,
            29, 18,
            44, 18,
            -1, -1,
            122, 45,
            146, 18,
            -1, -1
    ),
    // ==================== 4.4 繁櫻鍛冶儀 ====================
    SAKURA_CALCINER(
            "sakura_calciner",
            16, 4,
            0,
            16, 4,
            false, false,
            List.of(SakuraMachineMode.SMELTING, SakuraMachineMode.BLASTING, SakuraMachineMode.SMOKING, SakuraMachineMode.CAMPFIRE),
            212, 196,
            7, 18,
            12, 39, 30,
            -1, -1,
            30, 18,
            -1, -1,
            108, 45,
            132, 18,
            -1, -1
    ),
    // ==================== 4.5 繁櫻培育儀 ====================
    SAKURA_GERMINATOR(
            "sakura_germinator",
            0, 1,
            4,
            16, 4,
            true, true,
            List.of(SakuraMachineMode.CRYSTAL_GROWTH, SakuraMachineMode.PLANT_GROWTH),
            204, 196,
            7, 18,
            12, 39, 30,
            33, 18,
            -1, -1,
            52, 18,
            78, 45,
            104, 18,
            184, 18
    ),
    // ==================== 4.6 繁櫻解絡儀 ====================
    SAKURA_DISINTEGRATOR(
            "sakura_disintegrator",
            16, 4,
            0,
            16, 4,
            true, true,
            List.of(SakuraMachineMode.CRUSHING, SakuraMachineMode.DECOMPOSE),
            236, 196,
            7, 18,
            12, 39, 30,
            29, 18,
            43, 18,
            -1, -1,
            120, 45,
            143, 18,
            219, 18
    ),
    // ==================== 4.7 繁櫻嬗變儀 ====================
    SAKURA_PHASOR(
            "sakura_phasor",
            16, 4,
            0,
            16, 4,
            true, true,
            List.of(
                    SakuraMachineMode.SOLID_TO_FLUID,
                    SakuraMachineMode.FLUID_TO_SOLID,
                    SakuraMachineMode.VAPORIZATION,
                    SakuraMachineMode.CONDENSATION,
                    SakuraMachineMode.SUBLIMATION,
                    SakuraMachineMode.DEPOSITION
            ),
            254, 196,
            7, 18,
            12, 39, 30,
            27, 18,
            52, 18,
            -1, -1,
            128, 45,
            150, 18,
            237, 18
    ),
    // ==================== 4.8 繁櫻模造儀 ====================
    SAKURA_SYNTHESIZER(
            "sakura_synthesizer",
            16, 4,
            0,
            16, 4,
            false, false,
            List.of(SakuraMachineMode.INSCRIBE),
            212, 196,
            7, 18,
            12, 39, 30,
            -1, -1,
            30, 18,
            -1, -1,
            108, 45,
            132, 18,
            -1, -1
    ),
    // ==================== 4.9 繁櫻坍縮儀 ====================
    SAKURA_COLLAPSOR(
            "sakura_collapsor",
            16, 4,
            0,
            8, 2,
            true, false,
            List.of(SakuraMachineMode.CONDENSE),
            198, 196,
            7, 18,
            12, 39, 30,
            30, 18,
            46, 18,
            -1, -1,
            126, 45,
            152, 18,
            -1, -1
    ),
    // ==================== 4.10 繁櫻織夢儀 ====================
    SAKURA_DREAMWEAVER(
            "sakura_dreamweaver",
            16, 4,
            0,
            16, 4,
            false, false,
            List.of(SakuraMachineMode.DREAMWEAVING),
            358, 196,
            7, 18,
            12, 39, 30,
            -1, -1,
            105, 18,
            -1, -1,
            181, 45,
            203, 18,
            -1, -1
    ),
    // ==================== 4.11 繁櫻構築儀 (Sakura Fabricator) ====================
    SAKURA_FABRICATOR(
            "sakura_fabricator",
            81, 9,
            0,
            9, 1,
            false, false,
            List.of(SakuraMachineMode.FUSION_CRAFTING),
            240, 286,
            7, 18,
            12, 39, 120,
            -1, -1,
            29, 18,
            -1, -1,
            195, 90,
            216, 18,
            -1, -1
    );

    public static final int MAX_ITEM_STACK = 64;
    public static final int FLUID_TANK_CAPACITY = 64_000;
    public static final int TANK_OUTER_WIDTH = 10;
    public static final int TANK_OUTER_HEIGHT = 72;
    public static final int TANK_INNER_HEIGHT = 70;
    public static final int UPGRADE_SLOTS = MachineUpgradeStats.TOTAL_UPGRADE_SLOTS; // 1 + 4
    public static final int UPGRADE_PANEL_WIDTH = 26;
    public static final int UPGRADE_PANEL_HEIGHT = 104;
    public static final int UPGRADE_SLOT_X_OFFSET = 4;
    public static final int UPGRADE_FIRST_SLOT_Y = 5;
    public static final int UPGRADE_GENERAL_START_Y = 26; // 3px gap separating AE Output Card from 4 general slots

    public static final Codec<SakuraMachineType> CODEC = StringRepresentable.fromEnum(SakuraMachineType::values);
    public static final IntFunction<SakuraMachineType> BY_ID = ByIdMap.continuous(
            SakuraMachineType::ordinal,
            values(),
            ByIdMap.OutOfBoundsStrategy.CLAMP
    );
    public static final StreamCodec<ByteBuf, SakuraMachineType> STREAM_CODEC =
            ByteBufCodecs.idMapper(BY_ID, SakuraMachineType::ordinal);

    private static final Map<SakuraMachineType, Set<ResourceLocation>> ALLOWED_UPGRADES =
            new EnumMap<>(SakuraMachineType.class);

    static {
        Set<ResourceLocation> allUpgrades = MachineUpgradeStats.getAllUpgradeIds();
        for (SakuraMachineType type : values()) {
            if (type == SAKURA_GALVANIZER) {
                ALLOWED_UPGRADES.put(type, new HashSet<>(Set.of(
                        ModItems.SAKURA_ACCELERATION_CARD.getId(),
                        ModItems.GLACIAL_ACCELERATION_CARD.getId(),
                        ModItems.ASTRAL_ACCELERATION_CARD.getId(),
                        ModItems.MEMORIAL_ACCELERATION_CARD.getId(),
                        ModItems.MIRACLE_ACCELERATION_CARD.getId(),
                        ModItems.FATHOMLESS_ACCELERATION_CARD.getId(),
                        ModItems.GENESIS_ACCELERATION_CARD.getId(),
                        ModItems.SAKURA_ENERGY_CARD.getId(),
                        ModItems.GLACIAL_ENERGY_CARD.getId(),
                        ModItems.ASTRAL_ENERGY_CARD.getId(),
                        ModItems.MEMORIAL_ENERGY_CARD.getId(),
                        ModItems.MIRACLE_ENERGY_CARD.getId(),
                        ModItems.FATHOMLESS_ENERGY_CARD.getId(),
                        ModItems.GENESIS_ENERGY_CARD.getId(),
                        ModItems.AE_OUTPUT_CARD.getId()
                )));
            } else {
                ALLOWED_UPGRADES.put(type, new HashSet<>(allUpgrades));
            }
        }
    }

    private final String id;
    private final int itemInputCount;
    private final int itemInputCols;
    private final int catalystSlotCount;
    private final int itemOutputCount;
    private final int itemOutputCols;
    private final boolean hasFluidInput;
    private final boolean hasFluidOutput;
    private final List<SakuraMachineMode> supportedModes;
    private final int guiWidth;
    private final int guiHeight;
    private final int functionSlotX;
    private final int functionSlotY;
    private final int energyBarX;
    private final int energyBarY;
    private final int energyBarHeight;
    private final int fluidInX;
    private final int fluidInY;
    private final int inputX;
    private final int inputY;
    private final int catalystX;
    private final int catalystY;
    private final int progressX;
    private final int progressY;
    private final int outputX;
    private final int outputY;
    private final int fluidOutX;
    private final int fluidOutY;

    private Supplier<? extends Block> blockSupplier;

    SakuraMachineType(
            String id,
            int itemInputCount, int itemInputCols,
            int catalystSlotCount,
            int itemOutputCount, int itemOutputCols,
            boolean hasFluidInput, boolean hasFluidOutput,
            List<SakuraMachineMode> supportedModes,
            int guiWidth, int guiHeight,
            int functionSlotX, int functionSlotY,
            int energyBarX, int energyBarY, int energyBarHeight,
            int fluidInX, int fluidInY,
            int inputX, int inputY,
            int catalystX, int catalystY,
            int progressX, int progressY,
            int outputX, int outputY,
            int fluidOutX, int fluidOutY
    ) {
        this.id = id;
        this.itemInputCount = itemInputCount;
        this.itemInputCols = itemInputCols;
        this.catalystSlotCount = catalystSlotCount;
        this.itemOutputCount = itemOutputCount;
        this.itemOutputCols = itemOutputCols;
        this.hasFluidInput = hasFluidInput;
        this.hasFluidOutput = hasFluidOutput;
        this.supportedModes = List.copyOf(supportedModes);
        this.guiWidth = guiWidth;
        this.guiHeight = guiHeight;
        this.functionSlotX = functionSlotX;
        this.functionSlotY = functionSlotY;
        this.energyBarX = energyBarX;
        this.energyBarY = energyBarY;
        this.energyBarHeight = energyBarHeight;
        this.fluidInX = fluidInX;
        this.fluidInY = fluidInY;
        this.inputX = inputX;
        this.inputY = inputY;
        this.catalystX = catalystX;
        this.catalystY = catalystY;
        this.progressX = progressX;
        this.progressY = progressY;
        this.outputX = outputX;
        this.outputY = outputY;
        this.fluidOutX = fluidOutX;
        this.fluidOutY = fluidOutY;
    }

    public void bindBlock(DeferredBlock<? extends Block> block) {
        this.blockSupplier = block;
    }

    public Block getBlock() {
        return blockSupplier.get();
    }

    @Override
    public String getSerializedName() {
        return id;
    }

    public String getId() {
        return id;
    }

    public Component getDisplayName() {
        return Component.translatable("block." + SakuraMemorial.MOD_ID + "." + id);
    }

    public int getItemInputCount() {
        return itemInputCount;
    }

    public int getItemInputCols() {
        return itemInputCols;
    }

    public int getCatalystSlotCount() {
        return catalystSlotCount;
    }

    public boolean hasCatalystSlot() {
        return catalystSlotCount > 0;
    }

    public int getItemOutputCount() {
        return itemOutputCount;
    }

    public int getItemOutputCols() {
        return itemOutputCols;
    }

    public boolean hasFluidInput() {
        return hasFluidInput;
    }

    public boolean hasFluidOutput() {
        return hasFluidOutput;
    }

    public List<SakuraMachineMode> getSupportedModes() {
        return supportedModes;
    }

    /**
     * Manual mode switching button is removed; mode is strictly driven by the Function Slot item.
     */
    public boolean hasModeSwitching() {
        return false;
    }

    public SakuraMachineMode getDefaultMode() {
        return supportedModes.getFirst();
    }

    public int getGuiWidth() {
        return guiWidth;
    }

    public int getGuiHeight() {
        return guiHeight;
    }

    public int getPlayerInvX() {
        return (guiWidth - 162) / 2;
    }

    public int getPlayerInvY() {
        return guiHeight - 82;
    }

    public boolean hasFunctionSlot() {
        return functionSlotX >= 0;
    }

    public int getFunctionSlotX() {
        return functionSlotX;
    }

    public int getFunctionSlotY() {
        return functionSlotY;
    }

    public int getEnergyBarX() {
        return energyBarX;
    }

    public int getEnergyBarY() {
        return energyBarY;
    }

    public int getEnergyBarHeight() {
        return energyBarHeight;
    }

    public boolean hasBatterySlot() {
        return true;
    }

    public boolean supportsAutoBalance() {
        return this == SAKURA_CALCINER || this == SAKURA_MIXER
                || this == SAKURA_DISINTEGRATOR || this == SAKURA_GERMINATOR
                || this == SAKURA_HARMONIZER || this == SAKURA_STARBREAKER
                || this == SAKURA_SYNTHESIZER;
    }

    public boolean supportsInputGridAutoBalance() {
        return this == SAKURA_CALCINER || this == SAKURA_DISINTEGRATOR
                || this == SAKURA_HARMONIZER || this == SAKURA_STARBREAKER
                || this == SAKURA_SYNTHESIZER;
    }

    public int getBatterySlotX() {
        return hasBatterySlot() ? 7 : -1000;
    }

    public int getBatterySlotY() {
        return hasBatterySlot() ? (energyBarY + energyBarHeight + 3) : -1000;
    }

    public int getFluidInX() {
        return fluidInX;
    }

    public int getFluidInY() {
        return fluidInY;
    }

    public int getInputX() {
        return inputX;
    }

    public int getInputY() {
        return inputY;
    }

    public int getInputSlotX(int slotIndex) {
        if (this == SAKURA_MIXER) {
            return slotIndex == 0 ? 56 : inputX;
        }
        int cols = Math.max(1, itemInputCols);
        return inputX + (slotIndex % cols) * 18;
    }

    public int getInputSlotY(int slotIndex) {
        if (this == SAKURA_MIXER) {
            return slotIndex == 0 ? 45 : inputY + (slotIndex - 1) * 18;
        }
        int cols = Math.max(1, itemInputCols);
        return inputY + (slotIndex / cols) * 18;
    }

    public int getCatalystX() {
        return catalystX;
    }

    public int getCatalystY() {
        return catalystY;
    }

    public int getProgressX() {
        return progressX;
    }

    public int getProgressY() {
        return progressY;
    }

    public int getOutputX() {
        return outputX;
    }

    public int getOutputY() {
        return outputY;
    }

    public int getFluidOutX() {
        return fluidOutX;
    }

    public int getFluidOutY() {
        return fluidOutY;
    }

    public boolean hasDualFluidTanks() {
        return false;
    }

    public boolean hasCoolantTank() {
        return this == SAKURA_GENERATOR;
    }

    public boolean hasSecondaryInputFluidTank() {
        return hasDualFluidTanks() || hasCoolantTank();
    }

    public int getFluidIn2X() {
        return this == SAKURA_GENERATOR ? 29 : -1;
    }

    public int getFluidOut2X() {
        return -1;
    }

    public boolean hasGenericKeySlots() {
        return this == SAKURA_DREAMWEAVER;
    }

    public int getGenericKeyInX() {
        return this == SAKURA_DREAMWEAVER ? 29 : -1;
    }

    public int getGenericKeyInY() {
        return this == SAKURA_DREAMWEAVER ? 18 : -1;
    }

    public int getGenericKeyOutX() {
        return this == SAKURA_DREAMWEAVER ? 279 : -1;
    }

    public int getGenericKeyOutY() {
        return this == SAKURA_DREAMWEAVER ? 18 : -1;
    }

    public boolean hasChemicalSlots() {
        return this == SAKURA_PHASOR
                || this == SAKURA_BOTTLING_STATION
                || this == SAKURA_VACUUM_STATION
                || this == SAKURA_GENERATOR;
    }

    public boolean hasDualChemicalTanks() {
        return false;
    }

    public int getChemicalInX() {
        if (this == SAKURA_PHASOR) {
            return 39;
        }
        if (this == SAKURA_BOTTLING_STATION) {
            return 61;
        }
        if (this == SAKURA_GENERATOR) {
            return 57;
        }
        return -1;
    }

    public int getChemicalIn2X() {
        return -1;
    }

    public int getChemicalInY() {
        return (this == SAKURA_PHASOR || this == SAKURA_BOTTLING_STATION || this == SAKURA_GENERATOR) ? 18 : -1;
    }

    public int getChemicalOutX() {
        if (this == SAKURA_PHASOR) {
            return 225;
        }
        if (this == SAKURA_VACUUM_STATION) {
            return 146;
        }
        return -1;
    }

    public int getChemicalOut2X() {
        return -1;
    }

    public int getChemicalOutY() {
        return (this == SAKURA_PHASOR || this == SAKURA_VACUUM_STATION) ? 18 : -1;
    }

    public int getTankOuterWidth() {
        return TANK_OUTER_WIDTH;
    }

    public int getGuiTextureWidth() {
        return (guiWidth + UPGRADE_PANEL_WIDTH > 256) ? 512 : 256;
    }

    public int getGuiTextureHeight() {
        return guiHeight > 256 ? 512 : 256;
    }

    public int getUpgradeSlotX() {
        return guiWidth + UPGRADE_SLOT_X_OFFSET;
    }

    public int getUpgradeSlotY(int slotIndex) {
        if (slotIndex == 0) {
            return UPGRADE_FIRST_SLOT_Y;
        }
        return UPGRADE_GENERAL_START_Y + (slotIndex - 1) * 18;
    }

    public ResourceLocation getGuiTexture() {
        return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/gui/" + id + ".png");
    }

    public Set<ResourceLocation> getAllowedUpgradeIds() {
        return Collections.unmodifiableSet(ALLOWED_UPGRADES.get(this));
    }

    public boolean isUpgradeAllowed(ItemStack stack) {
        if (this == SAKURA_GALVANIZER) {
            return MachineUpgradeStats.isAeOutputCard(stack) || isSakuraGalvanizerGeneralUpgrade(stack);
        }
        if (this == SAKURA_GENERATOR) {
            return MachineUpgradeStats.isGeneralUpgradeCard(stack);
        }
        return MachineUpgradeStats.isAeOutputCard(stack) || MachineUpgradeStats.isGeneralUpgradeCard(stack);
    }

    public boolean isUpgradeAllowedForSlot(int slotIndex, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (slotIndex == MachineUpgradeStats.AE_OUTPUT_SLOT) {
            if (this == SAKURA_GENERATOR) {
                return false;
            }
            return MachineUpgradeStats.isAeOutputCard(stack);
        }
        if (this == SAKURA_GALVANIZER) {
            return isSakuraGalvanizerGeneralUpgrade(stack);
        }
        return MachineUpgradeStats.isGeneralUpgradeCard(stack);
    }

    private static boolean isSakuraGalvanizerGeneralUpgrade(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return MachineUpgradeStats.isAccelerationCard(item)
                || MachineUpgradeStats.isEnergyCard(item);
    }

    /**
     * Per-machine whitelist for the Function Slot (dual modules, presses, fluid/chemical containers, world triggers).
     * Unconfigured {@code filled} modules (without a {@code recipe_group} component) are ALWAYS rejected.
     */
    public boolean isFunctionItemAllowed(ItemStack stack) {
        if (stack.isEmpty() || this.functionSlotX < 0) {
            return false;
        }
        // Starbreaker's top-left slot is a dedicated tool / special collector / right-click module slot
        if (this == SAKURA_STARBREAKER) {
            return ModItems.isPlaceholder(stack)
                    || ModuleRecipeGroups.hasRecipeGroup(stack, ModuleRecipeGroups.VANILLA_TOOL_RIGHT_CLICK)
                    || ModuleRecipeGroups.hasRecipeGroup(stack, ModuleRecipeGroups.WAXING)
                    || com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerHelper.isValidTool(stack)
                    || com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerSpecialHelper.isAllowedSpecialFunctionItem(stack);
        }
        // 1. Filled module: strictly validate recipe_group ownership and reject unconfigured filled
        if (ModuleRecipeGroups.isFilled(stack)) {
            ResourceLocation group = ModuleRecipeGroups.getRecipeGroup(stack);
            return group != null && ModuleRecipeGroups.isGroupAllowedInMachine(this, group);
        }
        // 2. Blank module: accepted by any machine with a function slot
        if (ModuleRecipeGroups.isBlank(stack)) {
            return true;
        }
        // 3. Fluid or Chemical container (Capability-based)
        ResourceLocation containedFluidId = FunctionItemMatcher.extractContainedFluidId(stack);
        if (containedFluidId != null) {
            if (this == SAKURA_REFLUENTOR) {
                return true;
            }
            if (ModuleRecipeGroups.isGroupAllowedInMachine(this, containedFluidId)) {
                return true;
            }
        }
        ResourceLocation containedChemId = FunctionItemMatcher.extractContainedChemicalId(stack);
        if (containedChemId != null && ModuleRecipeGroups.isGroupAllowedInMachine(this, containedChemId)) {
            return true;
        }
        // 4. Machine-specific non-module items (presses, tiny TNT, overload TNT, villager workstations)
        Item item = stack.getItem();
        return switch (this) {
            case SAKURA_SYNTHESIZER -> com.sakurarina.sakuramemorial.recipe.SakuraMachineRecipe.isAnyPress(stack);
            case SAKURA_REFLUENTOR -> isTinyTnt(item) || isAe2LtOverloadTnt(item);
            case SAKURA_EMPORIUM -> com.sakurarina.sakuramemorial.recipe.SakuraEmporiumRegistry.isWorkstationItem(stack)
                    || com.sakurarina.sakuramemorial.recipe.SakuraEmporiumRegistry.isBrushItem(stack)
                    || com.sakurarina.sakuramemorial.recipe.SakuraEmporiumRegistry.isFrogspawnItem(stack)
                    || stack.is(ModItems.FATHOMLESS_SIGIL.get());
            default -> false;
        };
    }

    /**
     * Tooltip-oriented membership check (ignores ModList load gates for compat recipe groups so players
     * always see which machine a configured module belongs to in tooltips).
     */
    public boolean isFunctionItemForDisplay(ItemStack stack) {
        if (stack.isEmpty() || this.functionSlotX < 0 || ModItems.isPlaceholder(stack)
                || stack.is(ModItems.FATHOMLESS_SIGIL.get())) {
            return false;
        }
        if (ModuleRecipeGroups.isFilled(stack)) {
            ResourceLocation group = ModuleRecipeGroups.getRecipeGroup(stack);
            return group != null && ModuleRecipeGroups.isGroupForMachineDisplay(this, group);
        }
        if (ModuleRecipeGroups.isBlank(stack)) {
            return false; // Blank module is universal; avoid listing all 10+ machines
        }
        // Any filled fluid bucket/tank is accepted in Sakura Refluentor's function slot; skip spamming every bucket's tooltip
        if (this == SAKURA_REFLUENTOR && FunctionItemMatcher.extractContainedFluidId(stack) != null) {
            return false;
        }
        return isFunctionItemAllowed(stack);
    }

    /**
     * Extracts the contained fluid from any fluid container via NeoForge Capability
     * ({@link FluidUtil#getFluidContained(ItemStack)}), without hardcoding bucket item IDs.
     */
    public static Fluid extractBucketFluid(ItemStack stack) {
        return FunctionItemMatcher.extractContainedFluid(stack);
    }

    public static boolean isFilledBucket(ItemStack stack) {
        return FunctionItemMatcher.isFilledFluidContainer(stack);
    }

    public static boolean isTinyTnt(Item item) {
        return ResourceLocation.parse("ae2:tiny_tnt").equals(BuiltInRegistries.ITEM.getKey(item));
    }

    private static final ArtifactVersion AE2LT_OVERLOAD_MIN_VERSION = new DefaultArtifactVersion("2.1.5");
    private static final ResourceLocation AE2LT_OVERLOAD_TNT_ID = ResourceLocation.parse("ae2lt:overload_tnt");

    /**
     * Checks whether AE2 Lightning Tech (ae2lt) is loaded with version >= 2.1.5.
     */
    public static boolean isAe2LtAtLeast215() {
        return ModList.get().getModContainerById("ae2lt")
                .map(c -> c.getModInfo().getVersion().compareTo(AE2LT_OVERLOAD_MIN_VERSION) >= 0)
                .orElse(false);
    }

    /**
     * Overload TNT -> Research Note integration:
     * - ae2lt >= 2.1.5: requires pigmeecraft (Research Note moved to pigmeecraft:research_note)
     * - ae2lt < 2.1.5: supported directly via legacy ae2lt:research_note (no pigmeecraft required)
     */
    public static boolean isAe2LtOverloadTntIntegrationActive() {
        if (!ModList.get().isLoaded("ae2lt")) {
            return false;
        }
        if (isAe2LtAtLeast215()) {
            return ModList.get().isLoaded("pigmeecraft");
        }
        return BuiltInRegistries.ITEM.get(AE2LT_OVERLOAD_TNT_ID) != Items.AIR;
    }

    /**
     * Logs a clear startup diagnostic for AE2LT Overload TNT integration across both legacy (< 2.1.5) and >= 2.1.5.
     */
    public static void logAe2LtOverloadTntStatus() {
        if (!ModList.get().isLoaded("ae2lt")) {
            return;
        }
        if (isAe2LtAtLeast215()) {
            if (ModList.get().isLoaded("pigmeecraft")) {
                com.sakurarina.sakuramemorial.SakuraMemorial.LOGGER.info(
                        "[Sakura Memorial] Detected ae2lt >= 2.1.5 and pigmeecraft; enabled Overload TNT -> pigmeecraft:research_note integration in Sakura Refluentor."
                );
            } else {
                com.sakurarina.sakuramemorial.SakuraMemorial.LOGGER.warn(
                        "[Sakura Memorial] Detected ae2lt >= 2.1.5, but required dependency 'pigmeecraft' (Pigmee Craft) is not installed; skipping Overload TNT -> Research Note integration."
                );
            }
        } else {
            com.sakurarina.sakuramemorial.SakuraMemorial.LOGGER.info(
                    "[Sakura Memorial] Detected legacy ae2lt (< 2.1.5); enabled Overload TNT -> ae2lt:research_note integration in Sakura Refluentor."
            );
        }
    }

    public static boolean isAe2LtOverloadTnt(Item item) {
        return isAe2LtOverloadTntIntegrationActive()
                && AE2LT_OVERLOAD_TNT_ID.equals(BuiltInRegistries.ITEM.getKey(item));
    }

    /**
     * Resolves the active processing mode from the Function Slot item.
     * Returns null when the Function Slot is empty, contains an unconfigured {@code filled} module,
     * or does not contain a valid module/press/trigger for this machine.
     */
    @Nullable
    public static boolean isWorldTransformTrigger(ItemStack stack) {
        return !stack.isEmpty() && (isFilledBucket(stack) || isTinyTnt(stack.getItem()));
    }

    public static boolean isAe2LtOverloadTntItem(Item item) {
        return isAe2LtOverloadTnt(item);
    }

    public SakuraMachineMode resolveMode(ItemStack functionStack) {
        if (this == SAKURA_MIXER) {
            return SakuraMachineMode.BREWING;
        }
        if (this == SAKURA_BOTTLING_STATION) {
            return SakuraMachineMode.BOTTLING;
        }
        if (this == SAKURA_VACUUM_STATION) {
            return SakuraMachineMode.VACUUM;
        }
        if (this == SAKURA_GALVANIZER) {
            return SakuraMachineMode.AE_CHARGER;
        }
        if (this == SAKURA_GENERATOR) {
            return SakuraMachineMode.SMELTING;
        }
        if (this == SAKURA_FORGER) {
            return SakuraMachineMode.FORGING;
        }
        if (this == SAKURA_TIDEVEIL) {
            return SakuraMachineMode.FISHING;
        }
        if (this == SAKURA_HARMONIZER) {
            return SakuraMachineMode.HARMONIZING;
        }
        if (this == SAKURA_EMPORIUM) {
            if (!functionStack.isEmpty() && (ModuleRecipeGroups.isBlank(functionStack)
                    || com.sakurarina.sakuramemorial.recipe.SakuraEmporiumRegistry.isWorkstationItem(functionStack)
                    || com.sakurarina.sakuramemorial.recipe.SakuraEmporiumRegistry.isBrushItem(functionStack)
                    || com.sakurarina.sakuramemorial.recipe.SakuraEmporiumRegistry.isFrogspawnItem(functionStack))) {
                return SakuraMachineMode.TRADING;
            }
            return null;
        }
        if (this == SAKURA_STARBREAKER) {
            return SakuraMachineMode.STARBREAKING;
        }
        if (!isFunctionItemAllowed(functionStack)) {
            return null;
        }
        if (ModuleRecipeGroups.isFilled(functionStack)) {
            ResourceLocation group = ModuleRecipeGroups.getRecipeGroup(functionStack);
            return ModuleRecipeGroups.resolveModeForGroup(this, group);
        }
        if (ModuleRecipeGroups.isBlank(functionStack)) {
            if (this == SAKURA_REFLUENTOR) {
                return SakuraMachineMode.FLUID_INFUSION;
            }
            return getDefaultMode();
        }
        Item item = functionStack.getItem();
        if (this == SAKURA_REFLUENTOR) {
            if (isFilledBucket(functionStack) || isTinyTnt(item)) {
                return SakuraMachineMode.WORLD_TRANSFORM;
            }
            if (isAe2LtOverloadTnt(item)) {
                return SakuraMachineMode.LIGHTNING_TRANSFORM;
            }
        }
        return getDefaultMode();
    }
}
