package com.loliprincessnina.sakuramemorial.client.render.drive;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

/**
 * NeoForge {@link ModelData} payload carrying the 40 installed storage cell {@link Item}s
 * for dynamic 4-sided rendering of {@code sakura_memorial_drive}.
 */
public final class SakuraDriveModelData {

    public static final ModelProperty<Item[]> CELLS = new ModelProperty<>();

    private SakuraDriveModelData() {
    }

    public static ModelData create(Item[] cells) {
        return ModelData.builder()
                .with(CELLS, cells)
                .build();
    }
}
