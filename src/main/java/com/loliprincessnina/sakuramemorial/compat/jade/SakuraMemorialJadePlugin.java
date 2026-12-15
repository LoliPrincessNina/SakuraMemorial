package com.loliprincessnina.sakuramemorial.compat.jade;

import com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellBlock;
import com.loliprincessnina.sakuramemorial.block.SakuraMachineBlock;
import com.loliprincessnina.sakuramemorial.block.SakuraMemorialDriveBlock;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraEnergyCellBlockEntity;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraMachineBlockEntity;
import com.loliprincessnina.sakuramemorial.block.entity.SakuraMemorialDriveBlockEntity;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Isolated Jade plugin. Only discovered and loaded by Jade when Jade is installed.
 */
@WailaPlugin
public class SakuraMemorialJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(SakuraMachineJadeProvider.INSTANCE, SakuraMachineBlockEntity.class);
        registration.registerBlockDataProvider(SakuraDriveJadeProvider.INSTANCE, SakuraMemorialDriveBlockEntity.class);
        registration.registerBlockDataProvider(SakuraEnergyCellJadeProvider.INSTANCE, SakuraEnergyCellBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(SakuraMachineJadeProvider.INSTANCE, SakuraMachineBlock.class);
        registration.registerBlockComponent(SakuraDriveJadeProvider.INSTANCE, SakuraMemorialDriveBlock.class);
        registration.registerBlockComponent(SakuraEnergyCellJadeProvider.INSTANCE, SakuraEnergyCellBlock.class);
    }
}
