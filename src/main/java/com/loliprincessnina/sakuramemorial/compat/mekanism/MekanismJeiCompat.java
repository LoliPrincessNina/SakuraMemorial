package com.loliprincessnina.sakuramemorial.compat.mekanism;

import mekanism.api.chemical.ChemicalStack;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.RecipeIngredientRole;

import java.lang.reflect.Field;

/**
 * Isolated Mekanism JEI helper that registers native Mekanism ChemicalStack slots
 * in JEI recipe layouts so hovering chemicals supports JEI 'R' (recipes) and 'U' (uses).
 */
public final class MekanismJeiCompat {

    private MekanismJeiCompat() {
    }

    @SuppressWarnings("unchecked")
    public static void addChemicalSlot(
            IRecipeLayoutBuilder builder,
            RecipeIngredientRole role,
            int x,
            int y,
            Object rawChemicalStack
    ) {
        if (!(rawChemicalStack instanceof ChemicalStack chemStack) || chemStack.isEmpty()) {
            return;
        }
        try {
            Class<?> mekJeiClass = Class.forName("mekanism.client.recipe_viewer.jei.MekanismJEI");
            Field typeField = mekJeiClass.getField("TYPE_CHEMICAL");
            IIngredientType<ChemicalStack> chemType = (IIngredientType<ChemicalStack>) typeField.get(null);
            if (chemType != null) {
                builder.addSlot(role, x, y)
                        .addIngredient(chemType, chemStack);
            }
        } catch (Throwable ignored) {
        }
    }
}
