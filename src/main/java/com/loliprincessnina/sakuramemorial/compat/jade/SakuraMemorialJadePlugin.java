package com.loliprincessnina.sakuramemorial.compat.jade;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellBlock;
import com.loliprincessnina.sakuramemorial.block.SakuraMachineBlock;
import com.loliprincessnina.sakuramemorial.block.SakuraMemorialDriveBlock;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraEnergyCellBlockEntity;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraMemorialDriveBlockEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.JadeIds;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.theme.IThemeHelper;

/**
 * Isolated Jade plugin. Only discovered and loaded by Jade when Jade is installed.
 */
@WailaPlugin
public class SakuraMemorialJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(SakuraMachineJadeProvider.INSTANCE, SakuraMachineBlockEntity.class);
        registration.registerEnergyStorage(SakuraMachineJadeEnergyProvider.INSTANCE, SakuraMachineBlockEntity.class);
        registration.registerBlockDataProvider(SakuraDriveJadeProvider.INSTANCE, SakuraMemorialDriveBlockEntity.class);
        registration.registerBlockDataProvider(SakuraEnergyCellJadeProvider.INSTANCE, SakuraEnergyCellBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(SakuraMachineJadeProvider.INSTANCE, SakuraMachineBlock.class);
        registration.registerBlockComponent(SakuraMachineJadeEnergyProvider.NativeBarPreserver.INSTANCE, SakuraMachineBlock.class);
        registration.registerEnergyStorageClient(SakuraMachineJadeEnergyProvider.INSTANCE);
        registration.registerBlockComponent(SakuraDriveJadeProvider.INSTANCE, SakuraMemorialDriveBlock.class);
        registration.registerBlockComponent(SakuraEnergyCellJadeProvider.INSTANCE, SakuraEnergyCellBlock.class);

        registration.addItemModNameCallback(stack -> {
            if (!stack.isEmpty()) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (SakuraMemorial.MOD_ID.equals(id.getNamespace())) {
                    return Component.translatable("sakuramemorial.mod_name").getString();
                }
            }
            return null;
        });

        registration.addTooltipCollectedCallback((box, accessor) -> {
            if (accessor instanceof BlockAccessor blockAccessor) {
                ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(blockAccessor.getBlock());
                if (SakuraMemorial.MOD_ID.equals(blockId.getNamespace())) {
                    box.getTooltip().replace(
                            JadeIds.CORE_MOD_NAME,
                            IThemeHelper.get().modName(Component.translatable("sakuramemorial.mod_name"))
                    );
                }
            } else if (accessor instanceof EntityAccessor entityAccessor) {
                ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entityAccessor.getEntity().getType());
                if (SakuraMemorial.MOD_ID.equals(entityId.getNamespace())) {
                    box.getTooltip().replace(
                            JadeIds.CORE_MOD_NAME,
                            IThemeHelper.get().modName(Component.translatable("sakuramemorial.mod_name"))
                    );
                }
            }
        });
    }
}
