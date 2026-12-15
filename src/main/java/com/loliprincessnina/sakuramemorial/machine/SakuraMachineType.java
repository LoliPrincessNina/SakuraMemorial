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
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredBlock;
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
            9, 3,
            0,
            9, 3,
            true, true,
            List.of(
                    SakuraMachineMode.SOLID_TO_FLUID,
                    SakuraMachineMode.FLUID_TO_SOLID,
                    SakuraMachineMode.VAPORIZATION,
                    SakuraMachineMode.CONDENSATION,
                    SakuraMachineMode.SUBLIMATION,
                    SakuraMachineMode.DEPOSITION
            ),
            254, 192,
            7, 18,
            12, 39, 37,
            27, 22,
            73, 22,
            -1, -1,
            128, 40,
            147, 22,
            226, 22
    ),
    SAKURA_CALCINER(
            "sakura_calciner",
            9, 3,
            0,
            9, 3,
            false, false,
            List.of(SakuraMachineMode.SMELTING, SakuraMachineMode.BLASTING, SakuraMachineMode.SMOKING, SakuraMachineMode.CAMPFIRE),
            184, 186,
            7, 18,
            12, 39, 37,
            -1, -1,
            32, 22,
            -1, -1,
            92, 40,
            116, 22,
            -1, -1
    ),
    SAKURA_GERMINATOR(
            "sakura_germinator",
            0, 1,
            1,
            9, 3,
            true, true,
            List.of(SakuraMachineMode.CRYSTAL_GROWTH, SakuraMachineMode.PLANT_GROWTH),
            198, 186,
            7, 18,
            12, 39, 37,
            30, 22,
            -1, -1,
            58, 40,
            84, 40,
            110, 22,
            170, 22
    ),
    SAKURA_COLLAPSOR(
            "sakura_collapsor",
            16, 4,
            0,
            4, 1,
            true, false,
            List.of(SakuraMachineMode.CONDENSE),
            198, 196,
            7, 18,
            12, 39, 53,
            33, 22,
            59, 20,
            -1, -1,
            141, 47,
            169, 20,
            -1, -1
    ),
    SAKURA_SYNTHESIZER(
            "sakura_synthesizer",
            9, 3,
            0,
            9, 3,
            false, false,
            List.of(SakuraMachineMode.INSCRIBE),
            184, 186,
            7, 18,
            12, 39, 37,
            -1, -1,
            32, 22,
            -1, -1,
            92, 40,
            116, 22,
            -1, -1
    ),
    SAKURA_DISINTEGRATOR(
            "sakura_disintegrator",
            9, 3,
            0,
            9, 3,
            true, true,
            List.of(SakuraMachineMode.CRUSHING, SakuraMachineMode.DECOMPOSE),
            218, 186,
            7, 18,
            12, 39, 37,
            29, 22,
            51, 22,
            -1, -1,
            110, 40,
            133, 22,
            191, 22
    ),
    SAKURA_POLYMERIZER(
            "sakura_polymerizer",
            4, 2,
            0,
            4, 2,
            true, true,
            List.of(SakuraMachineMode.POLYMERIZE),
            200, 186,
            7, 18,
            12, 39, 37,
            29, 22,
            53, 31,
            -1, -1,
            97, 40,
            123, 31,
            172, 22
    ),
    SAKURA_REFLUENTOR(
            "sakura_refluentor",
            9, 3,
            0,
            9, 3,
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
            200, 186,
            7, 18,
            12, 39, 37,
            29, 22,
            53, 22,
            -1, -1,
            113, 40,
            137, 22,
            -1, -1
    ),
    OMNI_GALVANIZER(
            "omni_galvanizer",
            24, 8,
            0,
            0, 1,
            false, false,
            List.of(SakuraMachineMode.AE_CHARGER),
            184, 186,
            -1000, -1000,
            12, 22, 54,
            -1, -1,
            30, 22,
            -1, -1,
            -1000, -1000,
            -1, -1,
            -1, -1
    ),
    SAKURA_GENERATOR(
            "sakura_generator",
            24, 8,
            0,
            0, 1,
            true, false,
            List.of(SakuraMachineMode.SMELTING),
            198, 186,
            -1000, -1000,
            10, 22, 54,
            23, 22,
            46, 22,
            -1, -1,
            -1000, -1000,
            -1, -1,
            -1, -1
    );

    public static final int MAX_ITEM_STACK = 64;
    public static final int FLUID_TANK_CAPACITY = 64_000;
    public static final int UPGRADE_SLOTS = MachineUpgradeStats.TOTAL_UPGRADE_SLOTS; // 1 + 4
    public static final int UPGRADE_PANEL_WIDTH = 26;
    public static final int UPGRADE_PANEL_HEIGHT = 104;
    public static final int UPGRADE_SLOT_X_OFFSET = 4;
    public static final int UPGRADE_FIRST_SLOT_Y = 8;
    public static final int UPGRADE_GENERAL_START_Y = 30; // 4px gap separating AE Output Card from 4 general slots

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
            } else if (type == SAKURA_GENERATOR) {
                Set<ResourceLocation> genUpgrades = new HashSet<>(allUpgrades);
                genUpgrades.remove(ModItems.AE_OUTPUT_CARD.getId());
                ALLOWED_UPGRADES.put(type, genUpgrades);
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
        return this == SAKURA_PHASOR;
    }

    public int getFluidIn2X() {
        return this == SAKURA_PHASOR ? 38 : -1;
    }

    public int getFluidOut2X() {
        return this == SAKURA_PHASOR ? 237 : -1;
    }

    public boolean hasChemicalSlots() {
        return this == SAKURA_PHASOR;
    }

    public int getChemicalInX() {
        return this == SAKURA_PHASOR ? 50 : -1;
    }

    public int getChemicalIn2X() {
        return this == SAKURA_PHASOR ? 61 : -1;
    }

    public int getChemicalInY() {
        return this == SAKURA_PHASOR ? 22 : -1;
    }

    public int getChemicalOutX() {
        return this == SAKURA_PHASOR ? 203 : -1;
    }

    public int getChemicalOut2X() {
        return this == SAKURA_PHASOR ? 214 : -1;
    }

    public int getChemicalOutY() {
        return this == SAKURA_PHASOR ? 22 : -1;
    }

    public int getTankOuterWidth() {
        return this == SAKURA_PHASOR ? 10 : 18;
    }

    public int getGuiTextureWidth() {
        return this == SAKURA_PHASOR ? 512 : 256;
    }

    public int getGuiTextureHeight() {
        return 256;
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
                    || (ModList.get().isLoaded("ae2cs") && item == ModItems.ENTROPY_REACTION_CHAMBER_MODULE.get())
                    || (ModList.get().isLoaded("appgen") && item == ModItems.GENESIS_SYNTHESIZER_MODULE.get())
                    || (ModList.get().isLoaded("mekanism") && isMekanismPhasorModule(item))
                    || (ModList.get().isLoaded("actuallyadditions") && (item == ModItems.CANOLA_PRESS_MODULE.get()
                            || item == ModItems.FERMENTING_BARREL_MODULE.get()));
            case SAKURA_CALCINER -> item == ModItems.FURNACE_MODULE.get()
                    || item == ModItems.BLAST_FURNACE_MODULE.get()
                    || item == ModItems.SMOKER_MODULE.get()
                    || item == ModItems.CAMPFIRE_MODULE.get();
            case SAKURA_GERMINATOR -> item == ModItems.CRYSTAL_MODULE.get()
                    || item == ModItems.CRYSTAL_DUST_MODULE.get()
                    || item == ModItems.CRYSTAL_CLUSTER_MODULE.get()
                    || item == ModItems.LARGE_CRYSTAL_BUD_MODULE.get()
                    || item == ModItems.MEDIUM_CRYSTAL_BUD_MODULE.get()
                    || item == ModItems.SMALL_CRYSTAL_BUD_MODULE.get()
                    || item == ModItems.PLANTING_MODULE.get();
            case SAKURA_COLLAPSOR -> item == ModItems.MATTER_BALL_MODULE.get()
                    || item == ModItems.SINGULARITY_MODULE.get()
                    || item == ModItems.SINGULARITY_BLOCK_MODULE.get();
            case SAKURA_SYNTHESIZER -> stack.is(ModTags.Items.MOLDS)
                    || stack.is(ModTags.Items.PRESSES)
                    || isAe2Press(item)
                    || (ModList.get().isLoaded("extendedae") && item == ModItems.CIRCUIT_CUTTER_MODULE.get())
                    || (ModList.get().isLoaded("extendedae_plus") && item == ModItems.CIRCUIT_CUTTER_PLUS_MODULE.get());
            case SAKURA_DISINTEGRATOR -> item == ModItems.AE_CRUSHING_MODULE.get()
                    || item == ModItems.MEKANISM_CRUSHING_MODULE.get()
                    || item == ModItems.ENDERIO_CRUSHING_MODULE.get()
                    || item == ModItems.ACTUALLY_ADDITIONS_CRUSHING_MODULE.get()
                    || item == ModItems.DECOMPOSITION_MODULE.get()
                    || (ModList.get().isLoaded("neoecoprototype") && item == ModItems.METEORITE_DISSOCIATOR_MODULE.get())
                    || (ModList.get().isLoaded("ae2cs") && (item == ModItems.CRYSTAL_PULVERIZER_MODULE.get()
                            || item == ModItems.PULSE_CENTRIFUGE_MODULE.get()))
                    || (ModList.get().isLoaded("mekanism") && item == ModItems.PRECISION_SAWMILL_MODULE.get())
                    || (ModList.get().isLoaded("mekmm") && item == ModItems.RECYCLER_MODULE.get());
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
                    || isFilledBucket(item)
                    || isTinyTnt(item)
                    || isAe2GvtBlackHole(item)
                    || isAe2LtTrigger(item)
                    || isDataEnergisticsConversion(item)
                    || isExtendedAeCrystalFixer(item)
                    || (ModList.get().isLoaded("extendedae") && item == ModItems.CRYSTAL_ASSEMBLER_MODULE.get())
                    || (ModList.get().isLoaded("extendedae_plus") && item == ModItems.CRYSTAL_ASSEMBLER_PLUS_MODULE.get())
                    || (ModList.get().isLoaded("neoecoae") && item == ModItems.ECO_WORKING_STATION_MODULE.get())
                    || (ModList.get().isLoaded("ae2cs") && item == ModItems.CRYSTAL_INFUSER_MODULE.get())
                    || (ModList.get().isLoaded("enderio") && (item == ModItems.SLICE_N_SPLICE_MODULE.get()
                            || item == ModItems.SOUL_BINDER_MODULE.get()))
                    || (ModList.get().isLoaded("ae2ts") && item == ModItems.TIME_TRANSFORM_MODULE.get());
            case OMNI_GALVANIZER, SAKURA_GENERATOR -> false;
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
                    || item == ModItems.ENTROPY_REACTION_CHAMBER_MODULE.get()
                    || item == ModItems.GENESIS_SYNTHESIZER_MODULE.get()
                    || isMekanismPhasorModule(item)
                    || item == ModItems.CANOLA_PRESS_MODULE.get()
                    || item == ModItems.FERMENTING_BARREL_MODULE.get();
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
                    || item == ModItems.ECO_WORKING_STATION_MODULE.get()
                    || item == ModItems.CRYSTAL_INFUSER_MODULE.get()
                    || item == ModItems.SLICE_N_SPLICE_MODULE.get()
                    || item == ModItems.SOUL_BINDER_MODULE.get()
                    || item == ModItems.TIME_TRANSFORM_MODULE.get();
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
                || item == ModItems.CHEMICAL_INFUSER_MODULE.get()
                || item == ModItems.ELECTROLYTIC_SEPARATOR_MODULE.get()
                || item == ModItems.PIGMENT_MIXER_MODULE.get()
                || item == ModItems.THERMAL_EVAPORATION_MODULE.get()
                || item == ModItems.SPS_MODULE.get();
    }

    private static boolean isAe2Press(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return "ae2".equals(id.getNamespace()) && id.getPath().endsWith("_press");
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

    public static boolean isAe2LtTrigger(Item item) {
        if (!ModList.get().isLoaded("ae2lt")) {
            return false;
        }
        return item == ModItems.LIGHTNING_MODULE.get()
                || item == ModItems.NATURAL_LIGHTNING_MODULE.get()
                || item == ModItems.FIRMAMENT_CONVERSION_MODULE.get();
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
        if (!isFunctionItemAllowed(functionStack)) {
            return null;
        }
        Item item = functionStack.getItem();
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
                        || item == ModItems.ENTROPY_REACTION_CHAMBER_MODULE.get()
                        || item == ModItems.GENESIS_SYNTHESIZER_MODULE.get()
                        || isMekanismPhasorModule(item)
                        || item == ModItems.CANOLA_PRESS_MODULE.get()
                        || item == ModItems.FERMENTING_BARREL_MODULE.get()) yield SakuraMachineMode.FLUID_TO_SOLID;
                yield null;
            }
            case SAKURA_CALCINER -> {
                if (item == ModItems.FURNACE_MODULE.get()) yield SakuraMachineMode.SMELTING;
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
                if (isFilledBucket(item) || isTinyTnt(item)) yield SakuraMachineMode.WORLD_TRANSFORM;
                if (isAe2GvtBlackHole(item)) yield SakuraMachineMode.GRAVITY_TRANSFORM;
                if (isAe2LtTrigger(item)) yield SakuraMachineMode.LIGHTNING_TRANSFORM;
                if (isDataEnergisticsConversion(item)) yield SakuraMachineMode.DATA_CONVERSION;
                if (isExtendedAeCrystalFixer(item)) yield SakuraMachineMode.CRYSTAL_FIXER;
                if (item == ModItems.CRYSTAL_ASSEMBLER_MODULE.get()
                        || item == ModItems.CRYSTAL_ASSEMBLER_PLUS_MODULE.get()
                        || item == ModItems.ECO_WORKING_STATION_MODULE.get()
                        || item == ModItems.CRYSTAL_INFUSER_MODULE.get()
                        || item == ModItems.SLICE_N_SPLICE_MODULE.get()
                        || item == ModItems.SOUL_BINDER_MODULE.get()
                        || item == ModItems.TIME_TRANSFORM_MODULE.get()) yield SakuraMachineMode.FLUID_INFUSION;
                yield null;
            }
            case OMNI_GALVANIZER -> SakuraMachineMode.AE_CHARGER;
            case SAKURA_GENERATOR -> SakuraMachineMode.SMELTING;
        };
    }
}
