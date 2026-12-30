package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.SakuraMemorialPatternProviderBlock;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialPatternProviderBlockEntity;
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
 * Jade tooltip provider for the Sakura Memorial Pattern Provider.
 * Displays ME Network online/offline status, push direction, and installed pattern count.
 */
public enum SakuraPatternProviderJadeProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "pattern_provider_info");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getBlockEntity() instanceof SakuraMemorialPatternProviderBlockEntity pp) {
            data.putBoolean("GridOnline", pp.isNetworkOnline());
            int count = 0;
            for (int i = 0; i < SakuraMemorialPatternProviderBlockEntity.PATTERN_SLOTS; i++) {
                if (!pp.getPatternInventory().getStackInSlot(i).isEmpty()) {
                    count++;
                }
            }
            data.putInt("Patterns", count);
            data.putBoolean("Blocking", pp.isBlockingMode());
            var st = pp.getBlockState();
            if (st.hasProperty(SakuraMemorialPatternProviderBlock.PUSH_DIRECTION)) {
                data.putString("PushDir", st.getValue(SakuraMemorialPatternProviderBlock.PUSH_DIRECTION).getSerializedName());
            }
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
        if (data.contains("Patterns")) {
            tooltip.add(Component.literal(data.getInt("Patterns") + " / " + SakuraMemorialPatternProviderBlockEntity.PATTERN_SLOTS)
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if (data.contains("PushDir")) {
            String dirKey = data.getString("PushDir").toLowerCase(java.util.Locale.ROOT);
            tooltip.add(Component.translatable("gui.sakuramemorial.jade.push_dir",
                            Component.translatable("gui.sakuramemorial.dir." + dirKey))
                    .withStyle(ChatFormatting.AQUA));
        }
    }
}
