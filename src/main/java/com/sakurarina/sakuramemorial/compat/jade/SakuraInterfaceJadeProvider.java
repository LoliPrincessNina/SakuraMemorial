package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialInterfaceBlockEntity;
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
 * Jade tooltip provider for the Sakura Memorial Interface.
 * Displays ME Network online/offline status and CPU priority return mode.
 */
public enum SakuraInterfaceJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "interface_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof SakuraMemorialInterfaceBlockEntity iface) {
            data.putBoolean("GridOnline", iface.isNetworkOnline());
            data.putBoolean("CpuPriority", iface.isCpuPriorityReturn());
        }
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("GridOnline")) {
            return;
        }
        boolean online = data.getBoolean("GridOnline");
        tooltip.add(Component.translatable(online
                ? "gui.sakuramemorial.grid_online"
                : "gui.sakuramemorial.grid_offline")
                .withStyle(online ? ChatFormatting.GREEN : ChatFormatting.RED));
        if (data.contains("CpuPriority")) {
            tooltip.add(Component.translatable(data.getBoolean("CpuPriority")
                    ? "gui.sakuramemorial.interface.cpu_priority_on"
                    : "gui.sakuramemorial.interface.cpu_priority_off")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
    }
}
