package com.sakurarina.sakuramemorial.compat.jei;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerRightClickHelper;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * JEI category for Sakura Starbreaker's Vanilla Tool Right-Click module
 * ({@code sakuramemorial:vanilla_tool_right_click}).
 */
public final class VanillaToolRightClickJeiCategory
        implements IRecipeCategory<SakuraStarbreakerRightClickHelper.JeiEntry> {

    public static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "vanilla_tool_right_click");
    public static final RecipeType<SakuraStarbreakerRightClickHelper.JeiEntry> RECIPE_TYPE =
            new RecipeType<>(UID, SakuraStarbreakerRightClickHelper.JeiEntry.class);

    private static final int WIDTH = 148;
    private static final int HEIGHT = 42;

    private final IDrawable icon;
    private final ItemStack moduleStack;

    public VanillaToolRightClickJeiCategory(IGuiHelper guiHelper) {
        this.moduleStack = ModuleRecipeGroups.createFilled(ModuleRecipeGroups.VANILLA_TOOL_RIGHT_CLICK);
        this.icon = guiHelper.createDrawableItemStack(this.moduleStack);
    }

    @Override
    public RecipeType<SakuraStarbreakerRightClickHelper.JeiEntry> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.sakuramemorial.vanilla_tool_right_click");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            SakuraStarbreakerRightClickHelper.JeiEntry recipe,
            IFocusGroup focuses
    ) {
        builder.addSlot(RecipeIngredientRole.INPUT, 10, 12)
                .addItemStack(recipe.input());
        builder.addSlot(recipe.consumeSecond() ? RecipeIngredientRole.INPUT : RecipeIngredientRole.CATALYST, 42, 12)
                .addItemStack(recipe.toolIcon());
        int ox = 94;
        for (ItemStack out : recipe.outputs()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, ox, 12)
                    .addItemStack(out);
            ox += 20;
        }
    }

    @Override
    public void draw(
            SakuraStarbreakerRightClickHelper.JeiEntry recipe,
            IRecipeSlotsView recipeSlotsView,
            GuiGraphics graphics,
            double mouseX,
            double mouseY
    ) {
        // Subtle slot backdrops
        graphics.fill(9, 11, 27, 29, 0x33FFFFFF);
        graphics.fill(41, 11, 59, 29, 0x22FFCCDD);
        graphics.fill(93, 11, 111, 29, 0x33FFFFFF);
        if (recipe.outputs().size() > 1) {
            graphics.fill(113, 11, 131, 29, 0x33FFFFFF);
        }
        var font = Minecraft.getInstance().font;
        graphics.drawString(font, "+", 31, 16, 0xFFBBBBBB, false);
        graphics.drawString(font, "->", 68, 16, 0xFFFFB7D5, false);
    }
}
