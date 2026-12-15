package com.loliprincessnina.sakuramemorial.compat.jade;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraEnergyCellBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;

import java.util.Locale;

/**
 * Jade tooltip provider for the 4-tier Sakura Memorial Energy Cells.
 * Uses double-precision energy formatting to cleanly display up to 104.8576 G AE.
 */
public enum SakuraEnergyCellJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "energy_cell_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof SakuraEnergyCellBlockEntity cell) {
            data.putDouble("StoredAE", cell.getAECurrentPower());
            data.putDouble("MaxAE", cell.getAEMaxPower());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("MaxAE")) {
            return;
        }
        double stored = data.getDouble("StoredAE");
        double max = Math.max(1.0, data.getDouble("MaxAE"));
        float ratio = (float) Math.max(0.0, Math.min(1.0, stored / max));
        String pctStr = String.format(Locale.ROOT, "%.1f%%", ratio * 100.0);

        IElementHelper helper = IElementHelper.get();
        tooltip.add(helper.progress(
                ratio,
                Component.translatable(
                        "gui.sakuramemorial.energy_cell.stored",
                        SakuraEnergyCellTier.formatEnergyDouble(stored),
                        SakuraEnergyCellTier.formatEnergyDouble(max),
                        pctStr
                ),
                helper.progressStyle().color(0xFFFF7EB6, 0xFF7B5CD6),
                BoxStyle.getNestedBox(),
                true
        ));
    }
}
