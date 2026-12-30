package com.sakurarina.sakuramemorial.compat.guideme;

import com.sakurarina.sakuramemorial.recipe.ModRecipes;
import com.sakurarina.sakuramemorial.recipe.SakuraMachineRecipe;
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
        mappings.add(ModRecipes.PERMAFROST_PANTHEON_TYPE.get(), SakuraMachineRecipeMappingSupplier::buildPantheonRecipeBox);
    }

    private static LytBlock buildPantheonRecipeBox(RecipeHolder<com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe> holder) {
        var recipe = holder.value();
        LytStandardRecipeBox.Builder builder = LytStandardRecipeBox.builder()
                .icon(com.sakurarina.sakuramemorial.block.ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get())
                .title(com.sakurarina.sakuramemorial.block.ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get().getName().getString());

        List<ItemStack> displayInputs = new ArrayList<>();
        for (SizedIngredient sized : recipe.itemInputs()) {
            ItemStack[] matches = sized.getItems();
            if (matches.length > 0 && !matches[0].isEmpty()) {
                displayInputs.add(matches[0].copyWithCount(Math.min(64, sized.count())));
            }
        }
        List<String> fluidNotes = new ArrayList<>();
        if (recipe.fluidInput().isPresent()) {
            SizedFluidIngredient fi = recipe.fluidInput().get();
            FluidStack[] stacks = fi.getFluids();
            if (stacks.length > 0 && !stacks[0].isEmpty()) {
                FluidStack fs = stacks[0];
                Item bucket = fs.getFluid().getBucket();
                if (bucket != Items.AIR) {
                    displayInputs.add(bucket.getDefaultInstance());
                }
                fluidNotes.add(NumberFormat.getIntegerInstance(Locale.ROOT).format(fi.amount()) + " mB " + fs.getHoverName().getString());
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
        if (!fluidNotes.isEmpty() || !recipe.genericKeyInputs().isEmpty()) {
            List<String> extraNotes = new ArrayList<>(fluidNotes);
            for (var gs : recipe.genericKeyInputs()) {
                if (gs != null && gs.what() != null && gs.amount() > 0L) {
                    extraNotes.add(NumberFormat.getIntegerInstance(Locale.ROOT).format(gs.amount())
                            + " " + gs.what().getDisplayName().getString());
                }
            }
            if (!extraNotes.isEmpty()) {
                LytParagraph note = new LytParagraph();
                note.appendText(String.join(" + ", extraNotes));
                builder.addBottom(note);
            }
        }
        if (!recipe.itemOutputs().isEmpty()) {
            builder.output(recipe.itemOutputs().getFirst().copy());
        } else {
            builder.outputFromResultOf(holder);
        }
        return builder.build(holder);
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
                displayInputs.add(matches[0].copyWithCount(Math.min(64, sized.count())));
            }
        }

        // Include all fluid input bucket icons in grid if available + readable fluid label(s) below
        List<String> fluidNotes = new ArrayList<>();
        for (SizedFluidIngredient fluidIng : recipe.allFluidInputs()) {
            FluidStack[] fluidStacks = fluidIng.getFluids();
            if (fluidStacks.length > 0 && !fluidStacks[0].isEmpty()) {
                FluidStack fs = fluidStacks[0];
                Item bucket = fs.getFluid().getBucket();
                if (bucket != Items.AIR) {
                    displayInputs.add(bucket.getDefaultInstance());
                }
                String amountStr = NumberFormat.getIntegerInstance(Locale.ROOT).format(fluidIng.amount());
                fluidNotes.add(amountStr + " mB " + fs.getHoverName().getString());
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

        if (!fluidNotes.isEmpty()) {
            LytParagraph note = new LytParagraph();
            note.appendText(String.join(" + ", fluidNotes));
            builder.addBottom(note);
        }

        if (!recipe.itemOutputs().isEmpty()) {
            ItemStack out = SakuraChargedItemImageCompiler.createChargedDisplayStack(recipe.itemOutputs().getFirst());
            builder.output(out);
        } else if (recipe.fluidOutput().isPresent() && !recipe.fluidOutput().get().isEmpty()) {
            FluidStack outFluid = recipe.fluidOutput().get();
            Item bucket = outFluid.getFluid().getBucket();
            if (bucket != Items.AIR) {
                builder.output(bucket.getDefaultInstance());
            } else {
                builder.outputFromResultOf(holder);
            }
            LytParagraph outNote = new LytParagraph();
            outNote.appendText("→ " + NumberFormat.getIntegerInstance(Locale.ROOT).format(outFluid.getAmount())
                    + " mB " + outFluid.getHoverName().getString());
            builder.addBottom(outNote);
        } else {
            builder.outputFromResultOf(holder);
        }

        return builder.build(holder);
    }
}
