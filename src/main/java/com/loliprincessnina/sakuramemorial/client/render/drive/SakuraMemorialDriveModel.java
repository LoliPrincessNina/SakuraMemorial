package com.loliprincessnina.sakuramemorial.client.render.drive;

import appeng.api.client.StorageCellModels;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Custom NeoForge unbaked geometry for {@code sakura_memorial_drive}.
 * Bakes the 4-sided 3D Sakura drive chassis plus every registered AE2 / modded / Sakura
 * storage cell model pre-rotated into all 4 horizontal bay orientations.
 */
public final class SakuraMemorialDriveModel implements IUnbakedGeometry<SakuraMemorialDriveModel> {

    public static final SakuraMemorialDriveModel INSTANCE =
            new SakuraMemorialDriveModel(SakuraDriveCellModels.MODEL_BASE);

    private final ResourceLocation baseModelLocation;

    public SakuraMemorialDriveModel(ResourceLocation baseModelLocation) {
        this.baseModelLocation = baseModelLocation;
    }

    @Override
    public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter, IGeometryBakingContext context) {
        Set<ResourceLocation> deps = new HashSet<>();
        deps.add(this.baseModelLocation);
        deps.add(SakuraDriveCellModels.MODEL_BASE);
        deps.add(StorageCellModels.getDefaultModel());
        deps.addAll(SakuraDriveCellModels.allModels());
        deps.addAll(StorageCellModels.models().values());

        for (ResourceLocation dep : deps) {
            UnbakedModel model = modelGetter.apply(dep);
            if (model != null) {
                model.resolveParents(modelGetter);
            }
        }
    }

    @Override
    public BakedModel bake(
            IGeometryBakingContext context,
            ModelBaker baker,
            Function<Material, TextureAtlasSprite> spriteGetter,
            ModelState modelState,
            ItemOverrides overrides
    ) {
        int baseRotY = extractBaseRotY(modelState);
        BakedModel baseModel = baker.bake(this.baseModelLocation, modelState, spriteGetter);

        @SuppressWarnings("unchecked")
        Map<Item, BakedModel>[] cellModelsByFace = new Map[4];
        BakedModel[] defaultCellByFace = new BakedModel[4];

        Map<Item, ResourceLocation> registeredModels = StorageCellModels.models();
        ResourceLocation defaultCellLoc = StorageCellModels.getDefaultModel();

        for (int face = 0; face < 4; face++) {
            int totalRotY = (baseRotY + face * 90) % 360;
            ModelState faceState = BlockModelRotation.by(0, totalRotY);

            BakedModel defaultBaked = baker.bake(defaultCellLoc, faceState, spriteGetter);
            defaultCellByFace[face] = defaultBaked;

            Map<Item, BakedModel> perFace = new IdentityHashMap<>(registeredModels.size());
            for (var entry : registeredModels.entrySet()) {
                BakedModel bakedCell = baker.bake(entry.getValue(), faceState, spriteGetter);
                if (bakedCell != null) {
                    perFace.put(entry.getKey(), bakedCell);
                }
            }
            cellModelsByFace[face] = perFace;
        }

        return new SakuraMemorialDriveBakedModel(baseRotY, baseModel, cellModelsByFace, defaultCellByFace);
    }

    private static int extractBaseRotY(ModelState modelState) {
        Direction frontDir = modelState.getRotation().rotateTransform(Direction.NORTH);
        return switch (frontDir) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
    }

    public enum Loader implements IGeometryLoader<SakuraMemorialDriveModel> {
        INSTANCE;

        @Override
        public SakuraMemorialDriveModel read(JsonObject jsonObject, JsonDeserializationContext deserializationContext)
                throws JsonParseException {
            if (jsonObject.has("base")) {
                ResourceLocation baseLoc = ResourceLocation.parse(jsonObject.get("base").getAsString());
                return new SakuraMemorialDriveModel(baseLoc);
            }
            return SakuraMemorialDriveModel.INSTANCE;
        }
    }
}
