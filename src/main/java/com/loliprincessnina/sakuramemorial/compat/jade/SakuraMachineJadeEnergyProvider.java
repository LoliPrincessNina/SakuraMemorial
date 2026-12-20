package com.loliprincessnina.sakuramemorial.compat.jade;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.loliprincessnina.sakuramemorial.machine.MachineUpgradeStats;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.IElement;
import snownee.jade.api.view.ClientViewGroup;
import snownee.jade.api.view.EnergyView;
import snownee.jade.api.view.IClientExtensionProvider;
import snownee.jade.api.view.IServerExtensionProvider;
import snownee.jade.api.view.ViewGroup;

import java.util.List;
import java.util.Objects;

/**
 * Feeds 64-bit FE values into Jade's native built-in {@code EnergyStorageProvider}
 * ({@code jade:energy_storage}) whenever a Sakura machine's FE capacity exceeds
 * {@link Integer#MAX_VALUE} (e.g. T6-T8 Energy Cards or Draconic Overdrive).
 * For standard capacities ({@code <= Integer.MAX_VALUE}), returns {@code null} so Jade's
 * default {@link IEnergyStorage} capability provider handles the block directly.
 */
public enum SakuraMachineJadeEnergyProvider
        implements IServerExtensionProvider<CompoundTag>, IClientExtensionProvider<CompoundTag, EnergyView> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "machine_fe_storage");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public @Nullable List<ViewGroup<CompoundTag>> getGroups(Accessor<?> accessor) {
        if (!(accessor instanceof BlockAccessor blockAccessor)
                || !(blockAccessor.getBlockEntity() instanceof SakuraMachineBlockEntity be)) {
            return null;
        }
        IEnergyStorage cap = blockAccessor.getLevel().getCapability(
                Capabilities.EnergyStorage.BLOCK,
                blockAccessor.getPosition(),
                blockAccessor.getBlockState(),
                be,
                null
        );
        if (cap == null) {
            return null;
        }
        long maxFe = MachineUpgradeStats.saturatedMultiply(be.getMaxEnergy(), SakuraMachineBlockEntity.FE_PER_AE);
        if (maxFe <= Integer.MAX_VALUE) {
            // Fall through to Jade's default IEnergyStorage capability wrapper
            return null;
        }
        long storedFe = Math.min(
                maxFe,
                MachineUpgradeStats.saturatedMultiply(be.getStoredEnergy(), SakuraMachineBlockEntity.FE_PER_AE)
        );
        ViewGroup<CompoundTag> group = new ViewGroup<>(List.of(EnergyView.of(storedFe, maxFe)));
        group.getExtraData().putString("Unit", "FE");
        return List.of(group);
    }

    @Override
    public List<ClientViewGroup<EnergyView>> getClientGroups(
            Accessor<?> accessor,
            List<ViewGroup<CompoundTag>> groups
    ) {
        return groups.stream()
                .map(group -> {
                    String unit = group.getExtraData().getString("Unit");
                    return new ClientViewGroup<>(group.views.stream()
                            .map(tag -> EnergyView.read(tag, unit))
                            .filter(Objects::nonNull)
                            .toList());
                })
                .toList();
    }

    /**
     * Shields Jade's native FE energy bar and fluid tank bar on Sakura machines that expose
     * Mekanism's {@code mekanism:chemical_handler} capability (Phasor, Bottling Station,
     * Vacuum Station).
     * <p>
     * When Mekanism's Jade plugin sees a chemical handler on any BlockEntity, it writes
     * {@code mek_data} and its priority-10000 {@code JadeBuiltinRemover} unconditionally removes
     * {@link JadeIds#UNIVERSAL_ENERGY_STORAGE} and {@link JadeIds#UNIVERSAL_FLUID_STORAGE}
     * even though Mekanism does not render energy or fluid bars for non-Mekanism tiles.
     * Re-tagging those native elements at priority 9998 (after Jade's priority-1000 universal
     * storage providers and before Mekanism's priority-10000 remover) preserves the native bars
     * in their exact original position while still letting Mekanism render chemical tanks.
     */
    public enum NativeBarPreserver implements IBlockComponentProvider {
        INSTANCE;

        public static final ResourceLocation UID =
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "preserve_native_bars");
        private static final ResourceLocation PRESERVED_ENERGY_TAG =
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "preserved_energy_storage");
        private static final ResourceLocation PRESERVED_FLUID_TAG =
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "preserved_fluid_storage");

        @Override
        public ResourceLocation getUid() {
            return UID;
        }

        @Override
        public int getDefaultPriority() {
            return 9998;
        }

        @Override
        public boolean isRequired() {
            return true;
        }

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (!accessor.getServerData().contains("mek_data", Tag.TAG_LIST)) {
                return;
            }
            for (IElement element : tooltip.get(JadeIds.UNIVERSAL_ENERGY_STORAGE)) {
                element.tag(PRESERVED_ENERGY_TAG);
            }
            for (IElement element : tooltip.get(JadeIds.UNIVERSAL_FLUID_STORAGE)) {
                element.tag(PRESERVED_FLUID_TAG);
            }
        }
    }
}
