package com.loliprincessnina.sakuramemorial.compat.jei;

import appeng.api.stacks.AmountFormat;
import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.loliprincessnina.sakuramemorial.client.screen.SakuraMachineScreen;
import com.loliprincessnina.sakuramemorial.compat.mekanism.MekanismJeiBridge;
import com.loliprincessnina.sakuramemorial.machine.SakuraMachineType;
import com.mojang.blaze3d.systems.RenderSystem;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * JEI recipe category for each {@link SakuraMachineType} (excluding Sakura Calciner).
 * Directly renders the cropped work area of the machine's authentic GUI texture
 * (Function Slot, Energy Bar, Progress Arrow, and Item/Fluid/Chemical slots — without
 * player inventory, upgrade sidebar, IO config, or ? button).
 * - Item input/output hover tooltips append exact full item counts.
 * - Energy bar hover displays "XX AE".
 * - Progress arrow hover displays "Duration: XX ticks".
 */
public class SakuraMachineJeiCategory implements IRecipeCategory<SakuraJeiRecipe> {

    private static final int CROP_TOP = 14;
    private static final int AE_BORDER = 0xFF624252;
    private static final int AE_HIGHLIGHT = 0xFFFFF2F7;
    private static final int AE_SHADOW = 0xFFCE98AE;

    private final SakuraMachineType machineType;
    private final RecipeType<SakuraJeiRecipe> recipeType;
    private final ResourceLocation guiTexture;
    private final IDrawable icon;
    private final int width;
    private final int height;

    public SakuraMachineJeiCategory(SakuraMachineType machineType, RecipeType<SakuraJeiRecipe> recipeType, IGuiHelper guiHelper) {
        this.machineType = machineType;
        this.recipeType = recipeType;
        this.guiTexture = machineType.getGuiTexture();
        this.width = machineType.getGuiWidth();
        this.height = machineType == SakuraMachineType.SAKURA_FUSION_CORE ? 174 : 84;
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(machineType.getBlock()));
    }

    public static RecipeType<SakuraJeiRecipe> createRecipeType(SakuraMachineType machineType) {
        return RecipeType.create(SakuraMemorial.MOD_ID, machineType.getId(), SakuraJeiRecipe.class);
    }

    @Override
    public RecipeType<SakuraJeiRecipe> getRecipeType() {
        return recipeType;
    }

    @Override
    public Component getTitle() {
        return machineType.getDisplayName();
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SakuraJeiRecipe recipe, IFocusGroup focuses) {
        // 1. Required Function Slot item (module / mold / press)
        if (!recipe.functionItem().isEmpty() && machineType.getFunctionSlotX() >= 0) {
            builder.addSlot(RecipeIngredientRole.CATALYST,
                            machineType.getFunctionSlotX() + 1,
                            machineType.getFunctionSlotY() - CROP_TOP + 1)
                    .addIngredients(recipe.functionItem());
        }

        // 2. Fluid input tank
        int tankInnerW = machineType.getTankOuterWidth() - 2;
        if (machineType.hasFluidInput() && recipe.fluidInput().isPresent()) {
            SizedFluidIngredient fluidIn = recipe.fluidInput().get();
            List<FluidStack> stacks = Arrays.asList(fluidIn.getFluids());
            int tankCapacity = Math.max(SakuraMachineType.FLUID_TANK_CAPACITY, fluidIn.amount());
            IRecipeSlotBuilder fluidSlot = builder.addSlot(RecipeIngredientRole.INPUT,
                            machineType.getFluidInX() + 1,
                            machineType.getFluidInY() - CROP_TOP + 1)
                    .setFluidRenderer(tankCapacity, false, tankInnerW, SakuraMachineType.TANK_INNER_HEIGHT)
                    .addIngredients(NeoForgeTypes.FLUID_STACK, stacks);
            if (recipe.extraRequiresHint() != null && !recipe.extraRequiresHint().isEmpty()) {
                String hintKey = recipe.extraRequiresHint();
                fluidSlot.addRichTooltipCallback((slotView, tooltip) ->
                        tooltip.add(Component.translatable(hintKey).withStyle(ChatFormatting.AQUA)));
            }
        }

        // 3. Native Mekanism Chemical input slot (Sakura Phasor)
        if (machineType.hasChemicalSlots() && recipe.chemicalInput() != null) {
            MekanismJeiBridge.addChemicalSlot(
                    builder,
                    RecipeIngredientRole.INPUT,
                    machineType.getChemicalInX() + 1,
                    machineType.getChemicalInY() - CROP_TOP + 27,
                    recipe.chemicalInput()
            );
        }

        // 3b. Dreamweaver generic AEKey input slot (e.g. Sakura Memorial default recipes)
        if (machineType.hasGenericKeySlots() && recipe.genericKeyInput() != null
                && recipe.genericKeyInput().what() instanceof SakuraMemorialKey sakuraKey) {
            GenericStack keyStack = recipe.genericKeyInput();
            builder.addSlot(RecipeIngredientRole.INPUT,
                            machineType.getGenericKeyInX() + 1,
                            machineType.getGenericKeyInY() - CROP_TOP + 1)
                    .addIngredient(SakuraMemorialKeyJeiIngredients.TYPE, sakuraKey)
                    .addRichTooltipCallback((slotView, tooltip) ->
                            tooltip.add(Component.translatable("gui.sakuramemorial.exact_count",
                                    sakuraKey.formatAmount(keyStack.amount(), AmountFormat.FULL))
                                    .withStyle(ChatFormatting.AQUA)));
        }

        // 4. Optional unconsumed machine catalyst (e.g. Sakura Germinator budding/sapling)
        if (machineType.hasCatalystSlot() && recipe.catalyst().isPresent()) {
            builder.addSlot(RecipeIngredientRole.CATALYST,
                            machineType.getCatalystX() + 1,
                            machineType.getCatalystY() - CROP_TOP + 1)
                    .addIngredients(recipe.catalyst().get());
        }

        // 5. Item inputs (aligned to real machine input grid)
        int maxInSlots = machineType.getItemInputCount();
        List<SizedIngredient> inputs = recipe.itemInputs();
        for (int i = 0; i < Math.min(inputs.size(), maxInSlots); i++) {
            SizedIngredient sized = inputs.get(i);
            if (sized.ingredient().isEmpty()) {
                continue;
            }
            int sx = machineType.getInputSlotX(i) + 1;
            int sy = machineType.getInputSlotY(i) - CROP_TOP + 1;
            List<ItemStack> stacks = Arrays.stream(sized.getItems())
                    .map(s -> s.copyWithCount(sized.count()))
                    .toList();
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT, sx, sy)
                    .addItemStacks(stacks);
            attachExactCountTooltip(slot);
            if (recipe.extraRequiresHint() != null && !recipe.extraRequiresHint().isEmpty()) {
                String hintKey = recipe.extraRequiresHint();
                slot.addRichTooltipCallback((slotView, tooltip) ->
                        tooltip.add(Component.translatable(hintKey).withStyle(ChatFormatting.AQUA)));
            }
        }

        // 6. Item outputs (aligned to real machine output grid)
        int outCols = Math.max(1, machineType.getItemOutputCols());
        int maxOutSlots = machineType.getItemOutputCount();
        List<ItemStack> outputs = recipe.itemOutputs();
        for (int i = 0; i < Math.min(outputs.size(), maxOutSlots); i++) {
            int col = i % outCols;
            int row = i / outCols;
            int sx = machineType.getOutputX() + col * 18 + 1;
            int sy = machineType.getOutputY() - CROP_TOP + row * 18 + 1;
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.OUTPUT, sx, sy)
                    .addItemStack(outputs.get(i));
            attachExactCountTooltip(slot);
        }

        // 7. Native Mekanism Chemical output slot (Sakura Phasor)
        if (machineType.hasChemicalSlots() && recipe.chemicalOutput() != null) {
            MekanismJeiBridge.addChemicalSlot(
                    builder,
                    RecipeIngredientRole.OUTPUT,
                    machineType.getChemicalOutX() + 1,
                    machineType.getChemicalOutY() - CROP_TOP + 27,
                    recipe.chemicalOutput()
            );
        }

        // 8. Fluid output tank
        if (machineType.hasFluidOutput() && recipe.fluidOutput().isPresent()) {
            FluidStack outFluid = recipe.fluidOutput().get();
            builder.addSlot(RecipeIngredientRole.OUTPUT,
                            machineType.getFluidOutX() + 1,
                            machineType.getFluidOutY() - CROP_TOP + 1)
                    .setFluidRenderer(SakuraMachineType.FLUID_TANK_CAPACITY, false, tankInnerW, SakuraMachineType.TANK_INNER_HEIGHT)
                    .addFluidStack(outFluid.getFluid(), outFluid.getAmount());
        }
    }

    private static void attachExactCountTooltip(IRecipeSlotBuilder slot) {
        slot.addRichTooltipCallback((slotView, tooltip) ->
                slotView.getDisplayedItemStack().ifPresent(stack -> {
                    if (!stack.isEmpty()) {
                        String exact = String.format(Locale.ROOT, "%,d", stack.getCount());
                        tooltip.add(Component.translatable("gui.sakuramemorial.exact_count", exact)
                                .withStyle(ChatFormatting.YELLOW));
                    }
                })
        );
    }

    @Override
    public void draw(SakuraJeiRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        // 1. Blit cropped work area of the authentic machine GUI texture (without upgrade panel, IO, ?, or inventory)
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        guiGraphics.blit(
                guiTexture,
                0, 0,
                0, CROP_TOP,
                width, height,
                machineType.getGuiTextureWidth(), machineType.getGuiTextureHeight()
        );

        // Clean AE2 top & bottom borders for the cropped panel
        guiGraphics.fill(0, 0, width, 1, AE_BORDER);
        guiGraphics.fill(1, 1, width - 2, 2, AE_HIGHLIGHT);
        guiGraphics.fill(1, height - 2, width - 1, height - 1, AE_SHADOW);
        guiGraphics.fill(0, height - 1, width, height, AE_BORDER);

        // 2. Filled Energy Bar indicator inside the machine's energy bar
        int ex = machineType.getEnergyBarX() + 1;
        int ey = machineType.getEnergyBarY() - CROP_TOP + 1;
        int eh = machineType.getEnergyBarHeight() - 2;
        if (recipe.energy() > 0.0 && eh > 0) {
            guiGraphics.fillGradient(ex, ey, ex + 6, ey + eh, 0xFFFF88C2, 0xFF7B5CD6);
        }

        // 3. Animated right-pointing progress arrow
        int px = machineType.getProgressX();
        int py = machineType.getProgressY() - CROP_TOP;
        float animRatio = ((System.currentTimeMillis() / 80L) % 21L) / 20.0F;
        SakuraMachineScreen.drawProgressArrow(guiGraphics, px + 1, py + 2, animRatio);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, SakuraJeiRecipe recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        // Energy Bar hover -> "XX AE"
        int ex = machineType.getEnergyBarX();
        int ey = machineType.getEnergyBarY() - CROP_TOP;
        int eh = machineType.getEnergyBarHeight();
        if (isInside(mouseX, mouseY, ex, ey, 8, eh)) {
            String energyStr = String.format(Locale.ROOT, "%,d AE", Math.round(recipe.energy()));
            tooltip.add(Component.literal(energyStr).withStyle(ChatFormatting.AQUA));
            return;
        }

        // Progress Arrow hover -> "Duration: XX ticks"
        int px = machineType.getProgressX();
        int py = machineType.getProgressY() - CROP_TOP;
        if (isInside(mouseX, mouseY, px, py, 18, 18)) {
            tooltip.add(Component.literal("Duration: " + recipe.time() + " ticks").withStyle(ChatFormatting.GRAY));
        }
    }

    private static boolean isInside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
