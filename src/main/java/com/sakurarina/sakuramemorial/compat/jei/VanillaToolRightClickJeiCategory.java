package com.sakurarina.sakuramemorial.compat.jei;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.module.ModuleRecipeGroups;
import com.sakurarina.sakuramemorial.recipe.SakuraStarbreakerRightClickHelper;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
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

    private static final int WIDTH = 156;
    private static final int HEIGHT = 42;

    private static final int IN_X = 10;
    private static final int TOOL_X = 42;
    private static final int OUT_START_X = 94;
    private static final int SLOT_Y = 13;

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
    public @Nullable ResourceLocation getRegistryName(SakuraStarbreakerRightClickHelper.JeiEntry recipe) {
        ResourceLocation inId = BuiltInRegistries.ITEM.getKey(recipe.input().getItem());
        ResourceLocation toolId = BuiltInRegistries.ITEM.getKey(recipe.toolIcon().getItem());
        String outPart = recipe.outputs().isEmpty()
                ? "none"
                : BuiltInRegistries.ITEM.getKey(recipe.outputs().getFirst().getItem()).getPath();
        String path = ("tool_right_click/" + inId.getNamespace() + "_" + inId.getPath()
                + "_with_" + toolId.getPath() + "_to_" + outPart).replaceAll("[^a-z0-9/._-]", "_");
        return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path);
    }

    @Override
    public void setRecipe(
            IRecipeLayoutBuilder builder,
            SakuraStarbreakerRightClickHelper.JeiEntry recipe,
            IFocusGroup focuses
    ) {
        builder.addSlot(RecipeIngredientRole.INPUT, IN_X, SLOT_Y)
                .addItemStack(recipe.input());
        var toolSlot = builder.addSlot(recipe.consumeSecond() ? RecipeIngredientRole.INPUT : RecipeIngredientRole.CATALYST, TOOL_X, SLOT_Y)
                .addItemStack(recipe.toolIcon());
        if (!recipe.consumeSecond()) {
            toolSlot.addRichTooltipCallback((slotView, tooltip) ->
                    tooltip.add(Component.translatable("gui.sakuramemorial.not_consumed").withStyle(ChatFormatting.GREEN)));
        }
        int ox = OUT_START_X;
        int maxOutputs = Math.min(3, recipe.outputs().size());
        for (int i = 0; i < maxOutputs; i++) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, ox, SLOT_Y)
                    .addItemStack(recipe.outputs().get(i));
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
        // Sakura-themed dark card frame consistent with other custom JEI categories
        graphics.fill(0, 0, WIDTH, HEIGHT, 0xFF624252);
        graphics.fillGradient(1, 1, WIDTH - 1, HEIGHT - 1, 0xFF211B30, 0xFF171324);

        // Recessed 18x18 slot frames
        drawSlotBox(graphics, IN_X - 1, SLOT_Y - 1, 0xFF7B6399);
        drawSlotBox(graphics, TOOL_X - 1, SLOT_Y - 1, recipe.consumeSecond() ? 0xFF7B6399 : 0xFFCC80A8);
        int maxOutputs = Math.min(3, Math.max(1, recipe.outputs().size()));
        for (int i = 0; i < maxOutputs; i++) {
            drawSlotBox(graphics, OUT_START_X + i * 20 - 1, SLOT_Y - 1, 0xFF7B6399);
        }

        var font = Minecraft.getInstance().font;
        graphics.drawString(font, "+", 31, 17, 0xFFD8D0E8, false);

        // Crisp sakura-pink right arrow graphic (replacing ASCII "->")
        int ax = 66;
        int ay = 18;
        graphics.fill(ax, ay + 2, ax + 15, ay + 5, 0xFFFFB7D5);
        graphics.fill(ax + 15, ay, ax + 16, ay + 7, 0xFFFFB7D5);
        graphics.fill(ax + 16, ay + 1, ax + 17, ay + 6, 0xFFFFCCE2);
        graphics.fill(ax + 17, ay + 2, ax + 18, ay + 5, 0xFFFFE6F0);
        graphics.fill(ax + 18, ay + 3, ax + 19, ay + 4, 0xFFFFFFFF);
    }

    private static void drawSlotBox(GuiGraphics g, int x, int y, int border) {
        g.fill(x, y, x + 18, y + 18, border);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF141020);
    }

    @Override
    public void getTooltip(
            ITooltipBuilder tooltip,
            SakuraStarbreakerRightClickHelper.JeiEntry recipe,
            IRecipeSlotsView recipeSlotsView,
            double mouseX,
            double mouseY
    ) {
        if (mouseX >= 64 && mouseX <= 88 && mouseY >= 12 && mouseY <= 30) {
            tooltip.add(Component.translatable(recipe.consumeSecond()
                    ? "jei.sakuramemorial.vanilla_tool_right_click.tip_consume"
                    : "jei.sakuramemorial.vanilla_tool_right_click.tip_tool")
                    .withStyle(ChatFormatting.AQUA));
        }
    }
}
