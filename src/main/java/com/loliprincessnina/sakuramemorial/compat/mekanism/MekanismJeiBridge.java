package com.loliprincessnina.sakuramemorial.compat.mekanism;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

/**
 * Safe bridge isolating Mekanism JEI chemical slot rendering behind ModList.get().isLoaded("mekanism").
 */
public final class MekanismJeiBridge {
    private MekanismJeiBridge() {
    }

    public static void addChemicalSlot(
            IRecipeLayoutBuilder builder,
            RecipeIngredientRole role,
            int x,
            int y,
            @Nullable Object chemicalStack
    ) {
        if (chemicalStack == null || !ModList.get().isLoaded("mekanism")) {
            return;
        }
        MekanismJeiCompat.addChemicalSlot(builder, role, x, y, chemicalStack);
    }
}
