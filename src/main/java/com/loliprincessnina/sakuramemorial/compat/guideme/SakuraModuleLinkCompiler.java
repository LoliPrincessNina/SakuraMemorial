package com.loliprincessnina.sakuramemorial.compat.guideme;

import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.module.ModuleRecipeGroups;
import guideme.PageAnchor;
import guideme.compiler.PageCompiler;
import guideme.compiler.tags.FlowTagCompiler;
import guideme.compiler.tags.MdxAttrs;
import guideme.document.flow.LytFlowLink;
import guideme.document.flow.LytFlowParent;
import guideme.document.interaction.ItemTooltip;
import guideme.libs.mdast.mdx.model.MdxJsxElementFields;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

/**
 * Custom GuideME flow tag {@code <ModuleLink group="namespace:path" />} that renders
 * an interactive link + live NBT item tooltip for {@code sakuramemorial:filled_module}
 * with the specified {@code sakuramemorial:recipe_group} data component.
 */
public final class SakuraModuleLinkCompiler extends FlowTagCompiler {

    private static final ResourceLocation MODULES_PAGE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sakuramemorial/upgrades/modules_and_molds.md");

    @Override
    public Set<String> getTagNames() {
        return Set.of("ModuleLink");
    }

    @Override
    protected void compile(PageCompiler compiler, LytFlowParent parent, MdxJsxElementFields el) {
        ResourceLocation group = MdxAttrs.getRequiredId(compiler, parent, el, "group");
        if (group == null) {
            return;
        }
        ItemStack stack = ModuleRecipeGroups.createFilled(group);
        LytFlowLink link = new LytFlowLink();
        link.setPageLink(PageAnchor.page(MODULES_PAGE));
        link.appendComponent(stack.getHoverName());
        link.setTooltip(new ItemTooltip(stack));
        parent.append(link);
    }
}
