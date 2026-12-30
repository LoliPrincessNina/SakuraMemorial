package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade tooltip provider warning players when aiming at structure-protected
 * ({@code from_structure = true}) Sakura Blocks or Astral Blocks.
 */
public enum StructureProtectedJadeProvider implements IBlockComponentProvider {
    INSTANCE;

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "structure_protected");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockState state = accessor.getBlockState();
        if (!StructureProtectedBlock.isFromStructure(state)) {
            return;
        }
        if (state.is(ModBlocks.SAKURA_BLOCK.get())
                || state.is(ModBlocks.GALVANIZED_SAKURA_BLOCK.get())
                || state.is(ModBlocks.SAKURA_MEMORIAL_BLOCK.get())) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.jade.from_structure.sakura_block")
                    .withStyle(ChatFormatting.GRAY));
        } else if (state.is(ModBlocks.ASTRAL_BLOCK.get())
                || state.is(ModBlocks.ENLIGHTENED_ASTRAL_BLOCK.get())) {
            tooltip.add(Component.translatable("tooltip.sakuramemorial.jade.from_structure.astral_block")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
