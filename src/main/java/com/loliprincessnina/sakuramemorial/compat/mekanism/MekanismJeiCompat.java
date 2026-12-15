package com.loliprincessnina.sakuramemorial.compat.mekanism;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.RecipeIngredientRole;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Reflection-isolated Mekanism JEI helper that registers native Mekanism ChemicalStack slots
 * in JEI recipe layouts without requiring Mekanism on the compile classpath.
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
        if (rawChemicalStack == null) {
            return;
        }
        try {
            Class<?> chemStackClass = Class.forName("mekanism.api.chemical.ChemicalStack");
            if (!chemStackClass.isInstance(rawChemicalStack)) {
                return;
            }
            Method isEmptyMethod = chemStackClass.getMethod("isEmpty");
            if (Boolean.TRUE.equals(isEmptyMethod.invoke(rawChemicalStack))) {
                return;
            }
            Class<?> mekJeiClass = Class.forName("mekanism.client.recipe_viewer.jei.MekanismJEI");
            Field typeField = mekJeiClass.getField("TYPE_CHEMICAL");
            IIngredientType<Object> chemType = (IIngredientType<Object>) typeField.get(null);
            if (chemType != null) {
                builder.addSlot(role, x, y)
                        .addIngredient(chemType, rawChemicalStack);
            }
        } catch (Throwable ignored) {
        }
    }
}
