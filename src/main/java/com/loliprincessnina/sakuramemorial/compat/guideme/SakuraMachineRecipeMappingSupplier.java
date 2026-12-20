package com.loliprincessnina.sakuramemorial.compat.guideme;

import com.loliprincessnina.sakuramemorial.recipe.ModRecipes;
import com.loliprincessnina.sakuramemorial.recipe.SakuraMachineRecipe;
import guideme.compiler.tags.RecipeTypeMappingSupplier;
import guideme.document.block.LytBlock;
import guideme.document.block.LytParagraph;
import guideme.document.block.LytSlotGrid;
import guideme.document.block.recipes.LytStandardRecipeBox;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Registers {@code sakuramemorial:machine_processing} recipes with GuideME's
 * {@code <RecipeFor>} / {@code <Recipe>} tags so custom Sakura Memorial machine recipes
 * (Polymerizer, Refluentor, Forger, etc.) render cleanly inside the guidebook.
 */
public final class SakuraMachineRecipeMappingSupplier implements RecipeTypeMappingSupplier {

    @Override
    public void collect(RecipeTypeMappings mappings) {
        mappings.add(ModRecipes.SAKURA_MACHINE_TYPE.get(), SakuraMachineRecipeMappingSupplier::buildRecipeBox);
    }

    private static LytBlock buildRecipeBox(RecipeHolder<SakuraMachineRecipe> holder) {
        SakuraMachineRecipe recipe = holder.value();

        LytStandardRecipeBox.Builder builder = LytStandardRecipeBox.builder()
                .icon(recipe.machine().getBlock())
                .title(recipe.machine().getDisplayName().getString());

        // Collect sized item inputs
        List<ItemStack> displayInputs = new ArrayList<>();
        for (SizedIngredient sized : recipe.itemInputs()) {
            ItemStack[] matches = sized.getItems();
            if (matches.length > 0 && !matches[0].isEmpty()) {
                displayInputs.add(matches[0].copy());
            }
        }

        // Include fluid input bucket icon in grid if available + readable fluid label below
        String fluidNote = null;
        if (recipe.fluidInput().isPresent()) {
            SizedFluidIngredient fluidIng = recipe.fluidInput().get();
            FluidStack[] fluidStacks = fluidIng.getFluids();
            if (fluidStacks.length > 0 && !fluidStacks[0].isEmpty()) {
                FluidStack fs = fluidStacks[0];
                Item bucket = fs.getFluid().getBucket();
                if (bucket != Items.AIR) {
                    displayInputs.add(bucket.getDefaultInstance());
                }
                String amountStr = NumberFormat.getIntegerInstance(Locale.ROOT).format(fluidIng.amount());
                fluidNote = amountStr + " mB " + fs.getHoverName().getString();
            }
        }

        if (!displayInputs.isEmpty()) {
            int cols = Math.min(3, displayInputs.size());
            int rows = (displayInputs.size() + cols - 1) / cols;
            LytSlotGrid inputGrid = new LytSlotGrid(cols, rows);
            for (int i = 0; i < displayInputs.size(); i++) {
                inputGrid.setItem(i % cols, i / cols, displayInputs.get(i));
            }
            builder.input(inputGrid);
        }

        if (fluidNote != null) {
            LytParagraph note = new LytParagraph();
            note.appendText(fluidNote);
            builder.addBottom(note);
        }

        if (!recipe.itemOutputs().isEmpty()) {
            ItemStack out = SakuraChargedItemImageCompiler.createChargedDisplayStack(recipe.itemOutputs().getFirst());
            builder.output(out);
        } else {
            builder.outputFromResultOf(holder);
        }

        return builder.build(holder);
    }
}
