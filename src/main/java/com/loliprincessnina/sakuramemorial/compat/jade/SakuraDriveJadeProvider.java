package com.loliprincessnina.sakuramemorial.compat.jade;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraMemorialDriveBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade tooltip provider for Sakura Memorial Drive (40-slot ME Drive).
 * Displays used cell slots (X / 40) and ME Network online/offline status.
 */
public enum SakuraDriveJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "drive_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof SakuraMemorialDriveBlockEntity drive) {
            data.putInt("UsedSlots", drive.getInstalledCellCount());
            data.putInt("TotalSlots", SakuraMemorialDriveBlockEntity.CELL_COUNT);
            data.putBoolean("GridOnline", drive.isOnline());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("TotalSlots")) {
            return;
        }
        int used = data.getInt("UsedSlots");
        int total = data.getInt("TotalSlots");
        tooltip.add(Component.translatable("gui.sakuramemorial.jade.drive_slots", used, total)
                .withStyle(ChatFormatting.LIGHT_PURPLE));

        boolean online = data.getBoolean("GridOnline");
        tooltip.add(Component.translatable(online
                ? "gui.sakuramemorial.grid_online"
                : "gui.sakuramemorial.grid_offline")
                .withStyle(online ? ChatFormatting.GREEN : ChatFormatting.RED));
    }
}
