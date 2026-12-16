package com.loliprincessnina.sakuramemorial.machine;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import com.loliprincessnina.sakuramemorial.util.ModTags;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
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
    OMNI_GALVANIZER(
            "omni_galvanizer",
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
    SAKURA_GENERATOR(
            "sakura_generator",
            32, 8,
            0,
            0, 1,
            true, false,
            List.of(SakuraMachineMode.SMELTING),
            198, 196,
            -1000, -1000,
            12, 19, 50,
            30, 18,
            46, 18,
            -1, -1,
            -1000, -1000,
            -1, -1,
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
    SAKURA_FUSION_CORE(
            "sakura_fusion_core",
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
    ),
    SAKURA_DREAMWEAVER(
            "sakura_dreamweaver",
            16, 4,
            0,
            16, 4,
            true, true,
            List.of(SakuraMachineMode.DREAMWEAVING),
            326, 196,
            7, 18,
            12, 39, 30,
            27, 18,
            88, 18,
            -1, -1,
            164, 45,
            186, 18,
            298, 18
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
            if (type == OMNI_GALVANIZER) {
                ALLOWED_UPGRADES.put(type, new HashSet<>(Set.of(
                        ModItems.ACCELERATION_CARD.getId(),
                        ModItems.ADVANCED_ACCELERATION_CARD.getId(),
                        ModItems.ELITE_ACCELERATION_CARD.getId(),
                        ModItems.ULTIMATE_ACCELERATION_CARD.getId(),
                        ModItems.ENERGY_CARD.getId(),
                        ModItems.ADVANCED_ENERGY_CARD.getId(),
                        ModItems.ELITE_ENERGY_CARD.getId(),
                        ModItems.ULTIMATE_ENERGY_CARD.getId(),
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
        return this == SAKURA_DREAMWEAVER;
    }

    public int getFluidIn2X() {
        return this == SAKURA_DREAMWEAVER ? 38 : -1;
    }

    public int getFluidOut2X() {
        return this == SAKURA_DREAMWEAVER ? 309 : -1;
    }

    public boolean hasGenericKeySlots() {
        return this == SAKURA_DREAMWEAVER;
    }

    public int getGenericKeyInX() {
        return this == SAKURA_DREAMWEAVER ? 50 : -1;
    }

    public int getGenericKeyInY() {
        return this == SAKURA_DREAMWEAVER ? 18 : -1;
    }

    public int getGenericKeyOutX() {
        return this == SAKURA_DREAMWEAVER ? 260 : -1;
    }

    public int getGenericKeyOutY() {
        return this == SAKURA_DREAMWEAVER ? 18 : -1;
    }

    public boolean hasChemicalSlots() {
        return this == SAKURA_PHASOR || this == SAKURA_BOTTLING_STATION || this == SAKURA_VACUUM_STATION;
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
        return -1;
    }

    public int getChemicalIn2X() {
        return -1;
    }

    public int getChemicalInY() {
        return (this == SAKURA_PHASOR || this == SAKURA_BOTTLING_STATION) ? 18 : -1;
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
        if (this == OMNI_GALVANIZER) {
            return MachineUpgradeStats.isAeOutputCard(stack) || isOmniGalvanizerGeneralUpgrade(stack);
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
        if (this == OMNI_GALVANIZER) {
            return isOmniGalvanizerGeneralUpgrade(stack);
        }
        return MachineUpgradeStats.isGeneralUpgradeCard(stack);
    }

    private static boolean isOmniGalvanizerGeneralUpgrade(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        return item == ModItems.ACCELERATION_CARD.get()
                || item == ModItems.ADVANCED_ACCELERATION_CARD.get()
                || item == ModItems.ELITE_ACCELERATION_CARD.get()
                || item == ModItems.ULTIMATE_ACCELERATION_CARD.get()
                || item == ModItems.ENERGY_CARD.get()
                || item == ModItems.ADVANCED_ENERGY_CARD.get()
                || item == ModItems.ELITE_ENERGY_CARD.get()
                || item == ModItems.ULTIMATE_ENERGY_CARD.get();
    }

    /**
     * Per-machine whitelist for the Function Slot (modules, molds, presses).
     */
    public boolean isFunctionItemAllowed(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        if (!ModItems.isCompatModuleAvailable(item)) {
            return false;
        }
        if (this.functionSlotX >= 0 && item == ModItems.BLANK_MODULE.get()) {
            return true;
        }
        return switch (this) {
            case SAKURA_PHASOR -> item == ModItems.MELTING_MODULE.get()
                    || item == ModItems.SOLIDIFICATION_MODULE.get()
                    || item == ModItems.VAPORIZATION_MODULE.get()
                    || item == ModItems.CONDENSATION_MODULE.get()
                    || item == ModItems.SUBLIMATION_MODULE.get()
                    || item == ModItems.DEPOSITION_MODULE.get()
                    || item == ModItems.NUGGET_MOLD.get()
                    || item == ModItems.INGOT_MOLD.get()
                    || item == ModItems.GEM_MOLD.get()
                    || item == ModItems.BLOCK_MOLD.get()
                    || item == ModItems.BALL_MOLD.get()
                    || item == ModItems.COIN_MOLD.get()
                    || (ModList.get().isLoaded("advanced_ae") && item == ModItems.REACTION_CHAMBER_MODULE.get())
                    || (ModList.get().isLoaded("neoecoae") && (item == ModItems.ECO_WORKING_STATION_MODULE.get()
                            || item == ModItems.ECO_LARGE_WORKING_STATION_MODULE.get()))
                    || (ModList.get().isLoaded("ae2cs") && item == ModItems.ENTROPY_REACTION_CHAMBER_MODULE.get())
                    || (ModList.get().isLoaded("appgen") && item == ModItems.GENESIS_SYNTHESIZER_MODULE.get())
                    || (ModList.get().isLoaded("mekanism") && isMekanismPhasorModule(item))
                    || (ModList.get().isLoaded("actuallyadditions") && (item == ModItems.CANOLA_PRESS_MODULE.get()
                            || item == ModItems.FERMENTING_BARREL_MODULE.get()));
            case SAKURA_CALCINER -> item == ModItems.FURNACE_MODULE.get()
                    || item == ModItems.BLAST_FURNACE_MODULE.get()
                    || item == ModItems.SMOKER_MODULE.get()
                    || item == ModItems.CAMPFIRE_MODULE.get()
                    || (ModList.get().isLoaded("mekanism") && item == ModItems.MEKANISM_SMELTING_MODULE.get())
                    || (ModList.get().isLoaded("enderio") && item == ModItems.ENDERIO_SMELTING_MODULE.get())
                    || (ModList.get().isLoaded("avaritia_delight") && item == ModItems.AVARITIA_STOVE_MODULE.get());
            case SAKURA_GERMINATOR -> item == ModItems.CRYSTAL_MODULE.get()
                    || item == ModItems.CRYSTAL_DUST_MODULE.get()
                    || item == ModItems.CRYSTAL_CLUSTER_MODULE.get()
                    || item == ModItems.LARGE_CRYSTAL_BUD_MODULE.get()
                    || item == ModItems.MEDIUM_CRYSTAL_BUD_MODULE.get()
                    || item == ModItems.SMALL_CRYSTAL_BUD_MODULE.get()
                    || item == ModItems.PLANTING_MODULE.get();
            case SAKURA_COLLAPSOR -> item == ModItems.MATTER_BALL_MODULE.get()
                    || item == ModItems.SINGULARITY_MODULE.get()
                    || item == ModItems.SINGULARITY_BLOCK_MODULE.get()
                    || (ModList.get().isLoaded("extendedcrafting") && item == ModItems.EC_COMPRESSOR_MODULE.get())
                    || (ModList.get().isLoaded("avaritia") && item == ModItems.AVARITIA_COMPRESSOR_MODULE.get());
            case SAKURA_SYNTHESIZER -> stack.is(ModTags.Items.MOLDS)
                    || stack.is(ModTags.Items.PRESSES)
                    || isAe2Press(item)
                    || (ModList.get().isLoaded("extendedae") && item == ModItems.CIRCUIT_CUTTER_MODULE.get())
                    || (ModList.get().isLoaded("extendedae_plus") && item == ModItems.CIRCUIT_CUTTER_PLUS_MODULE.get())
                    || (ModList.get().isLoaded("create") && item == ModItems.CREATE_POLISHING_MODULE.get());
            case SAKURA_DISINTEGRATOR -> item == ModItems.AE_CRUSHING_MODULE.get()
                    || item == ModItems.MEKANISM_CRUSHING_MODULE.get()
                    || item == ModItems.ENDERIO_CRUSHING_MODULE.get()
                    || item == ModItems.ACTUALLY_ADDITIONS_CRUSHING_MODULE.get()
                    || item == ModItems.DECOMPOSITION_MODULE.get()
                    || (ModList.get().isLoaded("neoecoprototype") && item == ModItems.METEORITE_DISSOCIATOR_MODULE.get())
                    || (ModList.get().isLoaded("ae2cs") && (item == ModItems.CRYSTAL_PULVERIZER_MODULE.get()
                            || item == ModItems.PULSE_CENTRIFUGE_MODULE.get()))
                    || (ModList.get().isLoaded("mekanism") && item == ModItems.PRECISION_SAWMILL_MODULE.get())
                    || (ModList.get().isLoaded("mekmm") && item == ModItems.RECYCLER_MODULE.get())
                    || (ModList.get().isLoaded("create") && (item == ModItems.CREATE_MILLING_MODULE.get()
                            || item == ModItems.CREATE_CRUSHING_MODULE.get()
                            || item == ModItems.CREATE_SPLASHING_MODULE.get()
                            || item == ModItems.CREATE_HAUNTING_MODULE.get()))
                    || (ModList.get().isLoaded("farmersdelight") && item == ModItems.FD_CUTTING_MODULE.get());
            case SAKURA_POLYMERIZER -> item == ModItems.PROCESSOR_MODULE.get()
                    || item == ModItems.ALLOYING_MODULE_2X.get()
                    || item == ModItems.ALLOYING_MODULE_3X.get()
                    || (ModList.get().isLoaded("neoecoprototype") && item == ModItems.ECOP_PROCESSOR_ASSEMBLER_MODULE.get())
                    || (ModList.get().isLoaded("ae2cs") && (item == ModItems.CIRCUIT_ETCHER_MODULE.get()
                            || item == ModItems.CRYSTAL_AGGREGATOR_MODULE.get()));
            case SAKURA_REFLUENTOR -> item == ModItems.DYEING_MODULE.get()
                    || item == ModItems.CHARGER_MODULE.get()
                    || item == ModItems.ENLIGHTENING_MODULE.get()
                    || item == ModItems.ATOMIC_RECONSTRUCTOR_MODULE.get()
                    || item == ModItems.EMPOWERER_MODULE.get()
                    || item == ModItems.ENERGIZING_ORB_MODULE.get()
                    || item == ModItems.BLANK_MODULE.get()
                    || isFilledBucket(stack)
                    || isTinyTnt(item)
                    || isAe2GvtBlackHole(item)
                    || isAe2LtTrigger(item)
                    || isDataEnergisticsConversion(item)
                    || isExtendedAeCrystalFixer(item)
                    || (ModList.get().isLoaded("extendedae") && item == ModItems.CRYSTAL_ASSEMBLER_MODULE.get())
                    || (ModList.get().isLoaded("extendedae_plus") && item == ModItems.CRYSTAL_ASSEMBLER_PLUS_MODULE.get())
                    || (ModList.get().isLoaded("ae2cs") && item == ModItems.CRYSTAL_INFUSER_MODULE.get())
                    || (ModList.get().isLoaded("enderio") && (item == ModItems.SLICE_N_SPLICE_MODULE.get()
                            || item == ModItems.SOUL_BINDER_MODULE.get()))
                    || (ModList.get().isLoaded("ae2ts") && item == ModItems.TIME_TRANSFORM_MODULE.get());
            case OMNI_GALVANIZER, SAKURA_GENERATOR, SAKURA_MIXER, SAKURA_BOTTLING_STATION, SAKURA_VACUUM_STATION -> false;
            case SAKURA_FUSION_CORE -> (ModList.get().isLoaded("draconicevolution")
                    && (item == ModItems.BASIC_FUSION_MODULE.get()
                    || item == ModItems.WYVERN_FUSION_MODULE.get()
                    || item == ModItems.DRACONIC_FUSION_MODULE.get()
                    || item == ModItems.CHAOTIC_FUSION_MODULE.get()))
                    || (ModList.get().isLoaded("create") && item == ModItems.CREATE_MECHANICAL_CRAFTING_MODULE.get())
                    || (ModList.get().isLoaded("extendedcrafting") && (
                            item == ModItems.EC_BASIC_TABLE_MODULE.get()
                            || item == ModItems.EC_ADVANCED_TABLE_MODULE.get()
                            || item == ModItems.EC_ELITE_TABLE_MODULE.get()
                            || item == ModItems.EC_ULTIMATE_TABLE_MODULE.get()
                            || item == ModItems.EC_COMBINATION_MODULE.get()
                            || item == ModItems.EC_ENDER_CRAFTING_MODULE.get()
                            || item == ModItems.EC_FLUX_CRAFTING_MODULE.get()))
                    || (ModList.get().isLoaded("avaritia") && (
                            item == ModItems.AVARITIA_SCULK_TABLE_MODULE.get()
                            || item == ModItems.AVARITIA_NETHER_TABLE_MODULE.get()
                            || item == ModItems.AVARITIA_END_TABLE_MODULE.get()
                            || item == ModItems.AVARITIA_EXTREME_TABLE_MODULE.get()
                            || item == ModItems.AVARITIA_SMITHING_MODULE.get()))
                    || (ModList.get().isLoaded("farmersdelight") && item == ModItems.FD_COOKING_MODULE.get())
                    || (ModList.get().isLoaded("avaritia_delight") && item == ModItems.AVARITIA_COOKING_MODULE.get());
            case SAKURA_DREAMWEAVER -> item == ModItems.BLANK_MODULE.get()
                    || (ModList.get().isLoaded("create") && (
                            item == ModItems.CREATE_COMPACTING_MODULE.get()
                            || item == ModItems.CREATE_COMPACTING_HEATED_MODULE.get()
                            || item == ModItems.CREATE_COMPACTING_SUPERHEATED_MODULE.get()
                            || item == ModItems.CREATE_MIXING_MODULE.get()
                            || item == ModItems.CREATE_MIXING_HEATED_MODULE.get()
                            || item == ModItems.CREATE_MIXING_SUPERHEATED_MODULE.get()
                            || item == ModItems.CREATE_SEQUENCED_ASSEMBLY_MODULE.get()))
                    || (ModList.get().isLoaded("mekanism") && (
                            item == ModItems.CHEMICAL_INFUSER_MODULE.get()
                            || item == ModItems.ELECTROLYTIC_SEPARATOR_MODULE.get()
                            || item == ModItems.PIGMENT_MIXER_MODULE.get()))
                    || (ModList.get().isLoaded("ae2lt") && (
                            item == ModItems.LIGHTNING_ASSEMBLY_MODULE.get()
                            || item == ModItems.LIGHTNING_SIMULATION_MODULE.get()
                            || item == ModItems.OVERLOAD_PROCESSING_MODULE.get()))
                    || (ModList.get().isLoaded("data_energistics") && (
                            item == ModItems.DATA_REASSEMBLER_MODULE.get()
                            || item == ModItems.DATA_INTEGRATED_CHARGER_MODULE.get()))
                    || (ModList.get().isLoaded("ae2_gvt") && item == ModItems.GRAVITY_FACTORY_MODULE.get());
        };
    }

    /**
     * Tooltip-oriented membership check (ignores ModList load gates for compat modules so players
     * always see which machine a module belongs to in JEI / Creative / inventory tooltips).
     */
    public boolean isFunctionItemForDisplay(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (isFunctionItemAllowed(stack)) {
            return true;
        }
        Item item = stack.getItem();
        return switch (this) {
            case SAKURA_PHASOR -> item == ModItems.REACTION_CHAMBER_MODULE.get()
                    || item == ModItems.ECO_WORKING_STATION_MODULE.get()
                    || item == ModItems.ECO_LARGE_WORKING_STATION_MODULE.get()
                    || item == ModItems.ENTROPY_REACTION_CHAMBER_MODULE.get()
                    || item == ModItems.GENESIS_SYNTHESIZER_MODULE.get()
                    || isMekanismPhasorModule(item)
                    || item == ModItems.CANOLA_PRESS_MODULE.get()
                    || item == ModItems.FERMENTING_BARREL_MODULE.get();
            case SAKURA_CALCINER -> item == ModItems.MEKANISM_SMELTING_MODULE.get()
                    || item == ModItems.ENDERIO_SMELTING_MODULE.get();
            case SAKURA_SYNTHESIZER -> item == ModItems.CIRCUIT_CUTTER_MODULE.get()
                    || item == ModItems.CIRCUIT_CUTTER_PLUS_MODULE.get();
            case SAKURA_DISINTEGRATOR -> item == ModItems.METEORITE_DISSOCIATOR_MODULE.get()
                    || item == ModItems.CRYSTAL_PULVERIZER_MODULE.get()
                    || item == ModItems.PULSE_CENTRIFUGE_MODULE.get()
                    || item == ModItems.PRECISION_SAWMILL_MODULE.get()
                    || item == ModItems.RECYCLER_MODULE.get();
            case SAKURA_POLYMERIZER -> item == ModItems.ECOP_PROCESSOR_ASSEMBLER_MODULE.get()
                    || item == ModItems.CIRCUIT_ETCHER_MODULE.get()
                    || item == ModItems.CRYSTAL_AGGREGATOR_MODULE.get();
            case SAKURA_REFLUENTOR -> item == ModItems.GRAVITY_MODULE.get()
                    || item == ModItems.LIGHTNING_MODULE.get()
                    || item == ModItems.NATURAL_LIGHTNING_MODULE.get()
                    || item == ModItems.FIRMAMENT_CONVERSION_MODULE.get()
                    || item == ModItems.DATA_ENERGISTICS_CONVERSION_MODULE.get()
                    || item == ModItems.CRYSTAL_FIXER_MODULE.get()
                    || item == ModItems.CRYSTAL_ASSEMBLER_MODULE.get()
                    || item == ModItems.CRYSTAL_ASSEMBLER_PLUS_MODULE.get()
                    || item == ModItems.CRYSTAL_INFUSER_MODULE.get()
                    || item == ModItems.SLICE_N_SPLICE_MODULE.get()
                    || item == ModItems.SOUL_BINDER_MODULE.get()
                    || item == ModItems.TIME_TRANSFORM_MODULE.get();
            case SAKURA_FUSION_CORE -> item == ModItems.BASIC_FUSION_MODULE.get()
                    || item == ModItems.WYVERN_FUSION_MODULE.get()
                    || item == ModItems.DRACONIC_FUSION_MODULE.get()
                    || item == ModItems.CHAOTIC_FUSION_MODULE.get();
            case SAKURA_DREAMWEAVER -> item == ModItems.BLANK_MODULE.get()
                    || item == ModItems.CHEMICAL_INFUSER_MODULE.get()
                    || item == ModItems.ELECTROLYTIC_SEPARATOR_MODULE.get()
                    || item == ModItems.PIGMENT_MIXER_MODULE.get()
                    || item == ModItems.LIGHTNING_ASSEMBLY_MODULE.get()
                    || item == ModItems.LIGHTNING_SIMULATION_MODULE.get()
                    || item == ModItems.OVERLOAD_PROCESSING_MODULE.get()
                    || item == ModItems.DATA_REASSEMBLER_MODULE.get()
                    || item == ModItems.DATA_INTEGRATED_CHARGER_MODULE.get()
                    || item == ModItems.GRAVITY_FACTORY_MODULE.get();
            default -> false;
        };
    }

    public static boolean isMekanismPhasorModule(Item item) {
        return item == ModItems.METALLURGIC_INFUSER_MODULE.get()
                || item == ModItems.OSMIUM_COMPRESSOR_MODULE.get()
                || item == ModItems.PURIFICATION_CHAMBER_MODULE.get()
                || item == ModItems.CHEMICAL_INJECTION_CHAMBER_MODULE.get()
                || item == ModItems.CHEMICAL_DISSOLUTION_CHAMBER_MODULE.get()
                || item == ModItems.CHEMICAL_WASHER_MODULE.get()
                || item == ModItems.PRESSURIZED_REACTION_CHAMBER_MODULE.get()
                || item == ModItems.ISOTOPIC_CENTRIFUGE_MODULE.get()
                || item == ModItems.NUTRITIONAL_LIQUIFIER_MODULE.get()
                || item == ModItems.PIGMENT_EXTRACTOR_MODULE.get()
                || item == ModItems.PAINTING_MACHINE_MODULE.get()
                || item == ModItems.SOLAR_NEUTRON_ACTIVATOR_MODULE.get()
                || item == ModItems.ANTIPROTONIC_NUCLEOSYNTHESIZER_MODULE.get()
                || item == ModItems.THERMAL_EVAPORATION_MODULE.get()
                || item == ModItems.SPS_MODULE.get()
                || item == ModItems.HEAVY_WATER_MODULE.get();
    }

    private static boolean isAe2Press(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return "ae2".equals(id.getNamespace()) && id.getPath().endsWith("_press");
    }

    public static Fluid extractBucketFluid(ItemStack stack) {
        if (stack.isEmpty()) {
            return Fluids.EMPTY;
        }
        Item item = stack.getItem();
        if (item instanceof BucketItem bucket && bucket.content != Fluids.EMPTY) {
            return bucket.content;
        }
        // Fallback for modded fluid buckets/containers that implement NeoForge IFluidHandlerItem without extending BucketItem
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        if (id.getPath().contains("bucket")) {
            FluidStack contained = FluidUtil.getFluidContained(stack).orElse(FluidStack.EMPTY);
            if (!contained.isEmpty() && contained.getFluid() != Fluids.EMPTY) {
                return contained.getFluid();
            }
        }
        return Fluids.EMPTY;
    }

    public static boolean isFilledBucket(ItemStack stack) {
        return extractBucketFluid(stack) != Fluids.EMPTY;
    }

    public static boolean isFilledBucket(Item item) {
        return item instanceof BucketItem bucket && bucket.content != Fluids.EMPTY;
    }

    public static boolean isTinyTnt(Item item) {
        return ResourceLocation.parse("ae2:tiny_tnt").equals(BuiltInRegistries.ITEM.getKey(item));
    }

    public static boolean isAe2GvtBlackHole(Item item) {
        if (!ModList.get().isLoaded("ae2_gvt")) {
            return false;
        }
        return item == ModItems.GRAVITY_MODULE.get();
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
                com.loliprincessnina.sakuramemorial.SakuraMemorial.LOGGER.info(
                        "[Sakura Memorial] Detected ae2lt >= 2.1.5 and pigmeecraft; enabled Overload TNT -> pigmeecraft:research_note integration in Sakura Refluentor."
                );
            } else {
                com.loliprincessnina.sakuramemorial.SakuraMemorial.LOGGER.warn(
                        "[Sakura Memorial] Detected ae2lt >= 2.1.5, but required dependency 'pigmeecraft' (Pigmee Craft) is not installed; skipping Overload TNT -> Research Note integration."
                );
            }
        } else {
            com.loliprincessnina.sakuramemorial.SakuraMemorial.LOGGER.info(
                    "[Sakura Memorial] Detected legacy ae2lt (< 2.1.5); enabled Overload TNT -> ae2lt:research_note integration in Sakura Refluentor."
            );
        }
    }

    public static boolean isAe2LtOverloadTnt(Item item) {
        return isAe2LtOverloadTntIntegrationActive()
                && AE2LT_OVERLOAD_TNT_ID.equals(BuiltInRegistries.ITEM.getKey(item));
    }

    public static boolean isAe2LtTrigger(Item item) {
        if (!ModList.get().isLoaded("ae2lt")) {
            return false;
        }
        return item == ModItems.LIGHTNING_MODULE.get()
                || item == ModItems.NATURAL_LIGHTNING_MODULE.get()
                || item == ModItems.FIRMAMENT_CONVERSION_MODULE.get()
                || isAe2LtOverloadTnt(item);
    }

    public static boolean isDataEnergisticsConversion(Item item) {
        if (!ModList.get().isLoaded("data_energistics")) {
            return false;
        }
        return item == ModItems.DATA_ENERGISTICS_CONVERSION_MODULE.get();
    }

    public static boolean isExtendedAeCrystalFixer(Item item) {
        if (!ModList.get().isLoaded("extendedae")) {
            return false;
        }
        return item == ModItems.CRYSTAL_FIXER_MODULE.get();
    }

    /**
     * Resolves the active processing mode from the Function Slot item.
     * Returns null when the Function Slot is empty or does not contain a valid module/mold.
     */
    @Nullable
    public SakuraMachineMode resolveMode(ItemStack functionStack) {
        if (this == SAKURA_MIXER) {
            return SakuraMachineMode.BREWING;
        }
        if (this == SAKURA_BOTTLING_STATION) {
            return SakuraMachineMode.BOTTLING;
        }
        if (!isFunctionItemAllowed(functionStack)) {
            return null;
        }
        Item item = functionStack.getItem();
        if (this.functionSlotX >= 0 && item == ModItems.BLANK_MODULE.get()) {
            return getDefaultMode();
        }
        return switch (this) {
            case SAKURA_PHASOR -> {
                if (item == ModItems.MELTING_MODULE.get()) yield SakuraMachineMode.SOLID_TO_FLUID;
                if (item == ModItems.SOLIDIFICATION_MODULE.get()
                        || item == ModItems.NUGGET_MOLD.get()
                        || item == ModItems.INGOT_MOLD.get()
                        || item == ModItems.GEM_MOLD.get()
                        || item == ModItems.BLOCK_MOLD.get()
                        || item == ModItems.BALL_MOLD.get()
                        || item == ModItems.COIN_MOLD.get()) yield SakuraMachineMode.FLUID_TO_SOLID;
                if (item == ModItems.VAPORIZATION_MODULE.get()) yield SakuraMachineMode.VAPORIZATION;
                if (item == ModItems.CONDENSATION_MODULE.get()) yield SakuraMachineMode.CONDENSATION;
                if (item == ModItems.SUBLIMATION_MODULE.get()) yield SakuraMachineMode.SUBLIMATION;
                if (item == ModItems.DEPOSITION_MODULE.get()) yield SakuraMachineMode.DEPOSITION;
                if (item == ModItems.REACTION_CHAMBER_MODULE.get()
                        || item == ModItems.ECO_WORKING_STATION_MODULE.get()
                    || item == ModItems.ECO_LARGE_WORKING_STATION_MODULE.get()
                        || item == ModItems.ENTROPY_REACTION_CHAMBER_MODULE.get()
                        || item == ModItems.GENESIS_SYNTHESIZER_MODULE.get()
                        || isMekanismPhasorModule(item)
                        || item == ModItems.CANOLA_PRESS_MODULE.get()
                        || item == ModItems.FERMENTING_BARREL_MODULE.get()) yield SakuraMachineMode.FLUID_TO_SOLID;
                yield null;
            }
            case SAKURA_CALCINER -> {
                if (item == ModItems.FURNACE_MODULE.get()
                        || item == ModItems.MEKANISM_SMELTING_MODULE.get()
                        || item == ModItems.ENDERIO_SMELTING_MODULE.get()) yield SakuraMachineMode.SMELTING;
                if (item == ModItems.BLAST_FURNACE_MODULE.get()) yield SakuraMachineMode.BLASTING;
                if (item == ModItems.SMOKER_MODULE.get()) yield SakuraMachineMode.SMOKING;
                if (item == ModItems.CAMPFIRE_MODULE.get()) yield SakuraMachineMode.CAMPFIRE;
                yield null;
            }
            case SAKURA_GERMINATOR -> item == ModItems.PLANTING_MODULE.get()
                    ? SakuraMachineMode.PLANT_GROWTH
                    : SakuraMachineMode.CRYSTAL_GROWTH;
            case SAKURA_COLLAPSOR -> SakuraMachineMode.CONDENSE;
            case SAKURA_SYNTHESIZER -> SakuraMachineMode.INSCRIBE;
            case SAKURA_DISINTEGRATOR -> item == ModItems.DECOMPOSITION_MODULE.get()
                    ? SakuraMachineMode.DECOMPOSE
                    : SakuraMachineMode.CRUSHING;
            case SAKURA_POLYMERIZER -> SakuraMachineMode.POLYMERIZE;
            case SAKURA_REFLUENTOR -> {
                if (item == ModItems.DYEING_MODULE.get()) yield SakuraMachineMode.DYEING;
                if (item == ModItems.CHARGER_MODULE.get()) yield SakuraMachineMode.AE_CHARGER;
                if (item == ModItems.ENLIGHTENING_MODULE.get()) yield SakuraMachineMode.ENLIGHTENING;
                if (item == ModItems.ATOMIC_RECONSTRUCTOR_MODULE.get()) yield SakuraMachineMode.ATOMIC_RECONSTRUCTOR;
                if (item == ModItems.EMPOWERER_MODULE.get()) yield SakuraMachineMode.EMPOWERER;
                if (item == ModItems.ENERGIZING_ORB_MODULE.get()) yield SakuraMachineMode.POWAH_ENERGIZING;
                if (item == ModItems.BLANK_MODULE.get()) yield SakuraMachineMode.FLUID_INFUSION;
                if (isFilledBucket(functionStack) || isTinyTnt(item)) yield SakuraMachineMode.WORLD_TRANSFORM;
                if (isAe2GvtBlackHole(item)) yield SakuraMachineMode.GRAVITY_TRANSFORM;
                if (isAe2LtTrigger(item)) yield SakuraMachineMode.LIGHTNING_TRANSFORM;
                if (isDataEnergisticsConversion(item)) yield SakuraMachineMode.DATA_CONVERSION;
                if (isExtendedAeCrystalFixer(item)) yield SakuraMachineMode.CRYSTAL_FIXER;
                if (item == ModItems.CRYSTAL_ASSEMBLER_MODULE.get()
                        || item == ModItems.CRYSTAL_ASSEMBLER_PLUS_MODULE.get()
                        || item == ModItems.CRYSTAL_INFUSER_MODULE.get()
                        || item == ModItems.SLICE_N_SPLICE_MODULE.get()
                        || item == ModItems.SOUL_BINDER_MODULE.get()
                        || item == ModItems.TIME_TRANSFORM_MODULE.get()) yield SakuraMachineMode.FLUID_INFUSION;
                yield null;
            }
            case OMNI_GALVANIZER -> SakuraMachineMode.AE_CHARGER;
            case SAKURA_GENERATOR -> SakuraMachineMode.SMELTING;
            case SAKURA_MIXER -> SakuraMachineMode.BREWING;
            case SAKURA_FUSION_CORE -> SakuraMachineMode.FUSION_CRAFTING;
            case SAKURA_BOTTLING_STATION -> SakuraMachineMode.BOTTLING;
            case SAKURA_VACUUM_STATION -> SakuraMachineMode.VACUUM;
            case SAKURA_DREAMWEAVER -> SakuraMachineMode.DREAMWEAVING;
        };
    }
}
