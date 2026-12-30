package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.GenesisTierHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import snownee.jade.api.ITooltip;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;

import java.math.BigInteger;

/**
 * Shared Jade tooltip formatting helpers so all five giant multiblocks
 * (Astral Convergence Spire, Permafrost Pantheon, Sakura Wonderland,
 * Somnium Planisphere, Mnemosyne Athenaeum) render a consistent header,
 * progress-bar style, and ME network footer.
 */
public final class MultiblockJadeHelper {

    public static final int AE_BAR_COLOR_1 = 0xFF228EC4;
    public static final int AE_BAR_COLOR_2 = 0xFF1F54B8;
    public static final int SPIRE_AE_BAR_1 = 0xFF1F7CB8;
    public static final int SPIRE_AE_BAR_2 = 0xFF8C46A8;
    public static final int SPIRE_FE_BAR_1 = 0xFFC46818;
    public static final int SPIRE_FE_BAR_2 = 0xFFB82828;

    private MultiblockJadeHelper() {
    }

    public static void addFormationHeader(ITooltip tooltip, boolean formed, @Nullable String failReason) {
        tooltip.add(Component.translatable(formed
                ? "gui.sakuramemorial.multiblock.jade.formed"
                : "gui.sakuramemorial.multiblock.jade.unformed")
                .withStyle(formed ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (!formed && failReason != null && !failReason.isBlank()) {
            tooltip.add(Component.literal(failReason).withStyle(ChatFormatting.YELLOW));
        }
    }

    public static void addUnformedOnly(ITooltip tooltip) {
        tooltip.add(Component.translatable("gui.sakuramemorial.multiblock.jade.unformed")
                .withStyle(ChatFormatting.RED));
    }

    public static void addNetworkEnergyBar(
            ITooltip tooltip,
            IElementHelper helper,
            BigInteger stored,
            BigInteger max,
            @Nullable BigInteger reserved
    ) {
        boolean infinite = (stored != null && stored.compareTo(GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED) >= 0)
                || (max != null && max.compareTo(GenesisTierHelper.GENESIS_BIG_INT_UNBOUNDED) >= 0);
        if (infinite) {
            tooltip.add(helper.progress(
                    1.0F,
                    Component.translatable("gui.sakuramemorial.multiblock.jade.me_energy_infinite"),
                    helper.progressStyle().color(AE_BAR_COLOR_1, AE_BAR_COLOR_2).textColor(0xFFFFFFFF),
                    BoxStyle.getNestedBox(),
                    true
            ));
        } else if (max != null && max.signum() > 0) {
            BigInteger safeStored = stored != null ? stored : BigInteger.ZERO;
            tooltip.add(helper.progress(
                    (float) AstralSpireEnergyFormat.ratio(safeStored, max),
                    Component.translatable("gui.sakuramemorial.multiblock.jade.me_energy",
                            AstralSpireEnergyFormat.format(safeStored),
                            AstralSpireEnergyFormat.format(max),
                            AstralSpireEnergyFormat.formatPercent(safeStored, max)),
                    helper.progressStyle().color(AE_BAR_COLOR_1, AE_BAR_COLOR_2).textColor(0xFFFFFFFF),
                    BoxStyle.getNestedBox(),
                    true
            ));
        }
        if (reserved != null && reserved.signum() > 0) {
            tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.energy.reserve_label",
                    AstralSpireEnergyFormat.format(reserved)).withStyle(ChatFormatting.YELLOW));
        }
    }

    public static void addNetworkFooter(ITooltip tooltip, boolean online) {
        tooltip.add(Component.translatable(online
                ? "gui.sakuramemorial.grid_online"
                : "gui.sakuramemorial.grid_offline")
                .withStyle(online ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
