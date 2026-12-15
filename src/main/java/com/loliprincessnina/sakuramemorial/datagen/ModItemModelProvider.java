package com.loliprincessnina.sakuramemorial.datagen;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.item.ModItems;
import net.minecraft.data.PackOutput;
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
            withExistingParent(path, parent)
                    .texture("layer0", modLoc("item/" + path));
        });
    }
}
