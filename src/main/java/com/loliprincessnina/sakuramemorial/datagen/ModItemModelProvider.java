package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {

    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, SakuraMemorial.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        ModItems.ALL_ITEMS.forEach(item -> {
            String path = item.getId().getPath();
            String parent = item.get() == ModItems.MEMORIAL_STAFF.get() ? "item/handheld" : "item/generated";
            // Blank and unconfigured filled modules both use the blank module base texture
            String texturePath = (item.get() == ModItems.FILLED_MODULE.get() || item.get() == ModItems.BLANK_MODULE.get())
                    ? "blank" : path;
            if (!existingFileHelper.exists(modLoc("textures/item/" + texturePath + ".png"), PackType.CLIENT_RESOURCES)) {
                return;
            }
            withExistingParent(path, parent)
                    .texture("layer0", modLoc("item/" + texturePath));
        });
    }
}
