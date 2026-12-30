package com.sakurarina.sakuramemorial.client.render.entity;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.model.MockTurtleModel;
import com.sakurarina.sakuramemorial.entity.MockTurtleEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class MockTurtleRenderer extends MobRenderer<MockTurtleEntity, MockTurtleModel> {

    private static final ResourceLocation TEX =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "textures/entity/wonderland/mock_turtle.png");

    public MockTurtleRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new MockTurtleModel(ctx.bakeLayer(MockTurtleModel.LAYER_LOCATION)), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(MockTurtleEntity entity) {
        return TEX;
    }
}
