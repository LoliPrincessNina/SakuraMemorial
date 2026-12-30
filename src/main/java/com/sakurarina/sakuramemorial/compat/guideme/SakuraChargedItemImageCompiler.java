package com.sakurarina.sakuramemorial.compat.guideme;

import com.sakurarina.sakuramemorial.item.CosmiliteOmniToolItem;
import com.sakurarina.sakuramemorial.item.CryoSaberItem;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.BlockTagCompiler;
import guideme.compiler.tags.MdxAttrs;
import guideme.document.block.LytBlockContainer;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import guideme.scene.LytItemImage;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

/**
 * Custom GuideME block tag {@code <ChargedItemImage id="..." scale="..." />} that renders
 * an {@link LytItemImage} with full AE energy (and full Glacial Aether for {@link CryoSaberItem})
 * so powered items display their glowing active textures in the guidebook.
 */
public final class SakuraChargedItemImageCompiler extends BlockTagCompiler {

    @Override
    public Set<String> getTagNames() {
        return Set.of("ChargedItemImage");
    }

    @Override
    protected void compile(PageCompiler compiler, LytBlockContainer parent, MdxJsxElementFields el) {
        boolean optional = "true".equalsIgnoreCase(el.getAttributeString("optional", "false"));
        Item item;
        if (optional) {
            String rawId = el.getAttributeString("id", "");
            var loc = net.minecraft.resources.ResourceLocation.tryParse(rawId);
            if (loc == null || !net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(loc)) {
                return;
            }
            item = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(loc);
        } else {
            item = MdxAttrs.getRequiredItem(compiler, parent, el, "id");
        }
        if (item == null) {
            return;
        }
        float scale = MdxAttrs.getFloat(compiler, parent, el, "scale", 1.0F);
        LytItemImage image = new LytItemImage();
        image.setItem(createChargedDisplayStack(item.getDefaultInstance()));
        image.setScale(scale);
        parent.append(image);
    }

    /**
     * Returns a copy of {@code stack} populated with full AE energy (and full Glacial Aether
     * if applicable) for guidebook display.
     */
    public static ItemStack createChargedDisplayStack(ItemStack base) {
        if (base.isEmpty()) {
            return base;
        }
        ItemStack copy = base.copy();
        if (copy.getItem() instanceof CryoSaberItem) {
            copy.set(ModDataComponents.STORED_ENERGY.get(), CryoSaberItem.MAX_POWER);
            copy.set(ModDataComponents.STORED_FLUID.get(), CryoSaberItem.MAX_FLUID);
        } else if (copy.getItem() instanceof com.sakurarina.sakuramemorial.item.AuroraBowItem) {
            copy.set(ModDataComponents.STORED_ENERGY.get(),
                    com.sakurarina.sakuramemorial.item.AuroraBowItem.MAX_POWER);
        } else if (copy.getItem() instanceof CosmiliteOmniToolItem) {
            copy.set(ModDataComponents.STORED_ENERGY.get(), CosmiliteOmniToolItem.MAX_POWER);
        } else if (copy.getItem() instanceof com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem) {
            copy.set(ModDataComponents.STORED_ENERGY.get(),
                    com.sakurarina.sakuramemorial.item.MemorialRiuriArmorItem.MAX_POWER);
        } else if (com.sakurarina.sakuramemorial.item.ModItems.CRYO_SOUL != null
                && copy.is(com.sakurarina.sakuramemorial.item.ModItems.CRYO_SOUL.get())) {
            copy.set(ModDataComponents.STORED_ENERGY.get(),
                    com.sakurarina.sakuramemorial.compat.curios.CuriosBridge.CRYO_SOUL_MAX_POWER);
        }
        return copy;
    }
}
