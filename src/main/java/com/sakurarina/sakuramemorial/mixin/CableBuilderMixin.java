package com.sakurarina.sakuramemorial.mixin;

import appeng.api.util.AEColor;
import appeng.client.render.cablebus.CableCoreType;
import appeng.client.render.cablebus.CubeBuilder;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.client.render.SakuraCableRenderContext;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Function;

@Mixin(targets = "appeng.client.render.cablebus.CableBuilder", remap = false)
public abstract class CableBuilderMixin {

    @Unique
    private TextureAtlasSprite sakuramemorial$cableSprite;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void sakuramemorial$initSakuraSprite(Function<Material, TextureAtlasSprite> bakedTextureGetter, CallbackInfo ci) {
        this.sakuramemorial$cableSprite = bakedTextureGetter.apply(new Material(
                InventoryMenu.BLOCK_ATLAS,
                ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "part/cable/smart/sakura_memorial")
        ));
    }

    @Inject(method = "getCoreTexture", at = @At("HEAD"), cancellable = true)
    private void sakuramemorial$overrideCoreTexture(
            CableCoreType coreType, AEColor color, CallbackInfoReturnable<TextureAtlasSprite> cir
    ) {
        if (SakuraCableRenderContext.isActive() && this.sakuramemorial$cableSprite != null) {
            cir.setReturnValue(this.sakuramemorial$cableSprite);
        }
    }

    @Redirect(
            method = {
                    "addCableCore(Lappeng/client/render/cablebus/CableCoreType;Lappeng/api/util/AEColor;Ljava/util/List;)V",
                    "addCoveredConnection",
                    "addStraightCoveredConnection",
                    "addConstrainedCoveredConnection",
                    "addSmartConnection",
                    "addStraightSmartConnection",
                    "addConstrainedSmartConnection"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/client/render/cablebus/CubeBuilder;setTexture(Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"
            )
    )
    private void sakuramemorial$redirectBaseTexture(CubeBuilder cubeBuilder, TextureAtlasSprite texture) {
        if (SakuraCableRenderContext.isActive()
                && this.sakuramemorial$cableSprite != null
                && !texture.contents().name().getPath().contains("channels")) {
            cubeBuilder.setColor(0xFFFFFFFF);
            cubeBuilder.setTexture(this.sakuramemorial$cableSprite);
            return;
        }
        cubeBuilder.setTexture(texture);
    }

    @Redirect(
            method = {
                    "addSmartConnection",
                    "addStraightSmartConnection",
                    "addConstrainedSmartConnection"
            },
            at = @At(
                    value = "INVOKE",
                    target = "Lappeng/client/render/cablebus/CubeBuilder;setColorRGB(I)V"
            )
    )
    private void sakuramemorial$redirectChannelColors(CubeBuilder cubeBuilder, int color) {
        if (SakuraCableRenderContext.isActive()) {
            if (color == AEColor.TRANSPARENT.blackVariant) {
                cubeBuilder.setColorRGB(0xFF7EC8);
                return;
            }
            if (color == AEColor.TRANSPARENT.whiteVariant) {
                cubeBuilder.setColorRGB(0x7CEBFF);
                return;
            }
        }
        cubeBuilder.setColorRGB(color);
    }
}
