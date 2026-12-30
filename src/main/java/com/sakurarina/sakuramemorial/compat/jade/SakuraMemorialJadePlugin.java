package com.sakurarina.sakuramemorial.compat.jade;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.SakuraEnergyCellBlock;
import com.sakurarina.sakuramemorial.block.SakuraMachineBlock;
import com.sakurarina.sakuramemorial.block.SakuraMemorialDriveBlock;
import com.sakurarina.sakuramemorial.block.StructureProtectedBlock;
import com.sakurarina.sakuramemorial.block.entity.SakuraEnergyCellBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.sakurarina.sakuramemorial.block.entity.SakuraMemorialDriveBlockEntity;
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
        registration.registerBlockDataProvider(SakuraPatternProviderJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.SakuraMemorialPatternProviderBlockEntity.class);
        registration.registerBlockDataProvider(SakuraInterfaceJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.SakuraMemorialInterfaceBlockEntity.class);
        registration.registerBlockDataProvider(SakuraEnergyCellJadeProvider.INSTANCE, SakuraEnergyCellBlockEntity.class);
        registration.registerBlockDataProvider(AstralSpireJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.AstralSpireControllerBlockEntity.class);
        registration.registerBlockDataProvider(AstralSpireJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.AstralSpireUnitBlockEntity.class);
        registration.registerBlockDataProvider(AstralSpireJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.AstralSpireEnergyCellBlockEntity.class);
        registration.registerBlockDataProvider(PermafrostPantheonJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonControllerBlockEntity.class);
        registration.registerBlockDataProvider(PermafrostPantheonJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.PermafrostPantheonUnitBlockEntity.class);
        registration.registerBlockDataProvider(SomniumPlanisphereJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereControllerBlockEntity.class);
        registration.registerBlockDataProvider(SomniumPlanisphereJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.SomniumPlanisphereUnitBlockEntity.class);
        registration.registerBlockDataProvider(SakuraWonderlandJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandCoreBlockEntity.class);
        registration.registerBlockDataProvider(SakuraWonderlandJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.SakuraWonderlandUnitBlockEntity.class);
        registration.registerBlockDataProvider(MnemosyneJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumCoreBlockEntity.class);
        registration.registerBlockDataProvider(MnemosyneJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.MnemosyneAthenaeumUnitBlockEntity.class);
        registration.registerBlockDataProvider(MnemosyneJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.entity.MnemosyneNodeBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(SakuraMachineJadeProvider.INSTANCE, SakuraMachineBlock.class);
        registration.registerBlockComponent(SakuraMachineJadeEnergyProvider.NativeBarPreserver.INSTANCE, SakuraMachineBlock.class);
        registration.registerEnergyStorageClient(SakuraMachineJadeEnergyProvider.INSTANCE);
        registration.registerBlockComponent(SakuraDriveJadeProvider.INSTANCE, SakuraMemorialDriveBlock.class);
        registration.registerBlockComponent(SakuraPatternProviderJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.SakuraMemorialPatternProviderBlock.class);
        registration.registerBlockComponent(SakuraInterfaceJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.SakuraMemorialInterfaceBlock.class);
        registration.registerBlockComponent(SakuraEnergyCellJadeProvider.INSTANCE, SakuraEnergyCellBlock.class);
        registration.registerBlockComponent(StructureProtectedJadeProvider.INSTANCE, StructureProtectedBlock.class);
        registration.registerBlockComponent(AstralSpireJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.AstralSpireControllerBlock.class);
        registration.registerBlockComponent(AstralSpireJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.AstralSpireUnitBlock.class);
        registration.registerBlockComponent(AstralSpireJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.AstralSpireEnergyCellBlock.class);
        registration.registerBlockComponent(PermafrostPantheonJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.PermafrostPantheonControllerBlock.class);
        registration.registerBlockComponent(PermafrostPantheonJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.PermafrostPantheonUnitBlock.class);
        registration.registerBlockComponent(SomniumPlanisphereJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.SomniumPlanisphereControllerBlock.class);
        registration.registerBlockComponent(SomniumPlanisphereJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.SomniumPlanisphereUnitBlock.class);
        registration.registerBlockComponent(SakuraWonderlandJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.SakuraWonderlandCoreBlock.class);
        registration.registerBlockComponent(SakuraWonderlandJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.SakuraWonderlandUnitBlock.class);
        registration.registerBlockComponent(MnemosyneJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.MnemosyneAthenaeumCoreBlock.class);
        registration.registerBlockComponent(MnemosyneJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.MnemosyneAthenaeumUnitBlock.class);
        registration.registerBlockComponent(MnemosyneJadeProvider.INSTANCE,
                com.sakurarina.sakuramemorial.block.MnemosyneNodeBlock.class);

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
