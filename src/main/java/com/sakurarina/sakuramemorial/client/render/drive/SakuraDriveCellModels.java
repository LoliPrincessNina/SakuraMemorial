package com.sakurarina.sakuramemorial.client.render.drive;

import appeng.api.client.StorageCellModels;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Common-safe registry of Sakura Memorial's 3D storage cell drive models
 * (registered into AE2's {@link StorageCellModels} during common setup so they render
 * natively inside both {@code sakura_memorial_drive} and vanilla AE2 ME Drives).
 */
public final class SakuraDriveCellModels {

    public static final ResourceLocation MODEL_BASE = ResourceLocation.fromNamespaceAndPath(
            SakuraMemorial.MOD_ID, "block/drive/sakura_drive_base");

    public static final ResourceLocation MODEL_BASE_OFF = ResourceLocation.fromNamespaceAndPath(
            SakuraMemorial.MOD_ID, "block/drive/sakura_drive_base_off");

    public static final ResourceLocation MODEL_CREATIVE_CELL = ResourceLocation.fromNamespaceAndPath(
            SakuraMemorial.MOD_ID, "block/drive/cells/sakura_creative_cell");

    private static final Map<SakuraStorageTier, ResourceLocation> TIER_MODELS = new EnumMap<>(SakuraStorageTier.class);
    private static final List<ResourceLocation> ALL_MODELS;

    static {
        List<ResourceLocation> all = new ArrayList<>();
        all.add(MODEL_BASE);
        all.add(MODEL_BASE_OFF);
        for (SakuraStorageTier tier : SakuraStorageTier.values()) {
            ResourceLocation loc = ResourceLocation.fromNamespaceAndPath(
                    SakuraMemorial.MOD_ID, "block/drive/cells/sakura_" + tier.suffix() + "_cell");
            TIER_MODELS.put(tier, loc);
            all.add(loc);
        }
        all.add(MODEL_CREATIVE_CELL);
        ALL_MODELS = Collections.unmodifiableList(all);
    }

    private SakuraDriveCellModels() {
    }

    public static List<ResourceLocation> allModels() {
        return ALL_MODELS;
    }

    public static void register() {
        for (SakuraStorageTier tier : SakuraStorageTier.values()) {
            var cellItem = ModItems.STORAGE_CELLS.get(tier);
            ResourceLocation modelLoc = TIER_MODELS.get(tier);
            if (cellItem != null && modelLoc != null && StorageCellModels.model(cellItem.get()) == null) {
                StorageCellModels.registerModel(cellItem.get(), modelLoc);
            }
        }
        for (var infCell : ModItems.INFINITE_CELLS.values()) {
            if (StorageCellModels.model(infCell.get()) == null) {
                StorageCellModels.registerModel(infCell.get(), MODEL_CREATIVE_CELL);
            }
        }
        var creative = ModItems.CREATIVE_SAKURA_MEMORIAL_CELL.get();
        if (StorageCellModels.model(creative) == null) {
            StorageCellModels.registerModel(creative, MODEL_CREATIVE_CELL);
        }
    }
}
