package com.sakurarina.sakuramemorial.mixin;

import appeng.client.render.cablebus.CableBusBakedModel;
import appeng.client.render.cablebus.CableBusRenderState;
import com.sakurarina.sakuramemorial.client.render.ISakuraCableRenderState;
import com.sakurarina.sakuramemorial.client.render.SakuraCableRenderContext;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = CableBusBakedModel.class, remap = false)
public abstract class CableBusBakedModelMixin {

    @Inject(method = "addCableQuads", at = @At("HEAD"))
    private void sakuramemorial$beginCableQuads(CableBusRenderState renderState, List<BakedQuad> quadsOut, CallbackInfo ci) {
        SakuraCableRenderContext.setActive(
                renderState instanceof ISakuraCableRenderState s && s.sakuramemorial$isSakuraCable()
        );
    }

    @Inject(method = "addCableQuads", at = @At("RETURN"))
    private void sakuramemorial$endCableQuads(CableBusRenderState renderState, List<BakedQuad> quadsOut, CallbackInfo ci) {
        SakuraCableRenderContext.setActive(false);
    }

    @Inject(method = "getParticleTextures", at = @At("HEAD"))
    private void sakuramemorial$beginParticles(CableBusRenderState renderState, CallbackInfoReturnable<List<TextureAtlasSprite>> cir) {
        SakuraCableRenderContext.setActive(
                renderState instanceof ISakuraCableRenderState s && s.sakuramemorial$isSakuraCable()
        );
    }

    @Inject(method = "getParticleTextures", at = @At("RETURN"))
    private void sakuramemorial$endParticles(CableBusRenderState renderState, CallbackInfoReturnable<List<TextureAtlasSprite>> cir) {
        SakuraCableRenderContext.setActive(false);
    }
}
