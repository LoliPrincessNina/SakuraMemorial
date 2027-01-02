package com.sakurarina.sakuramemorial.compat.jei;

import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.client.screen.SakuraMachineScreen;
import com.sakurarina.sakuramemorial.compat.mekanism.MekanismJeiBridge;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.mojang.blaze3d.systems.RenderSystem;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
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
 * JEI recipe category for each recipe-bearing {@link SakuraMachineType}.
 * Directly renders the cropped work area of the machine's authentic GUI texture
 * (Function Slot, Energy Bar, Progress Arrow, and Item/Fluid/Chemical slots — without
 * player inventory, upgrade sidebar, IO config, or ? button).
 * - Item input/output hover tooltips append exact full item counts.
 * - Energy bar hover displays "XX AE".
 * - Progress arrow hover displays localized duration in ticks.
 */
public class SakuraMachineJeiCategory implements IRecipeCategory<SakuraJeiRecipe> {

    private static final int CROP_TOP = 14;
    private static final int AE_BORDER = 0xFF624252;
    private static final int AE_HIGHLIGHT = 0xFFFFF2F7;
    private static final int AE_SHADOW = 0xFFCE98AE;

    private static final IIngredientRenderer<ItemStack> LARGE_STACK_ITEM_RENDERER = new IIngredientRenderer<>() {
        @Override
        public void render(GuiGraphics guiGraphics, @org.jetbrains.annotations.Nullable ItemStack ingredient) {
            if (ingredient == null || ingredient.isEmpty()) {
                return;
            }
            RenderSystem.enableDepthTest();
            var mc = net.minecraft.client.Minecraft.getInstance();
            var font = net.neoforged.neoforge.client.extensions.common.IClientItemExtensions.of(ingredient)
                    .getFont(ingredient, net.neoforged.neoforge.client.extensions.common.IClientItemExtensions.FontContext.ITEM_COUNT);
            if (font == null) {
                font = mc.font;
            }
            guiGraphics.renderFakeItem(ingredient, 0, 0);
            if (ingredient.getCount() > 99) {
                guiGraphics.renderItemDecorations(font, ingredient, 0, 0, "");
                String compact = com.sakurarina.sakuramemorial.machine.MachineUpgradeStats
                        .formatCompactNumber(ingredient.getCount());
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);
                float scale = 0.65F;
                guiGraphics.pose().scale(scale, scale, 1.0F);
                int drawX = Math.round(16.0F / scale) - font.width(compact);
                int drawY = Math.round(16.0F / scale) - font.lineHeight;
                guiGraphics.drawString(font, compact, drawX, drawY, 0xFFFFFF, true);
                guiGraphics.pose().popPose();
            } else {
                guiGraphics.renderItemDecorations(font, ingredient, 0, 0);
            }
            RenderSystem.disableBlend();
        }

        @Override
        public void getTooltip(
                mezz.jei.api.gui.builder.ITooltipBuilder tooltip,
                ItemStack ingredient,
                net.minecraft.world.item.Item.TooltipContext tooltipContext,
                @org.jetbrains.annotations.Nullable net.minecraft.world.entity.player.Player player,
                net.minecraft.world.item.TooltipFlag tooltipFlag
        ) {
            tooltip.addAll(ingredient.getTooltipLines(tooltipContext, player, tooltipFlag));
        }

        @Override
        public List<Component> getTooltip(
                ItemStack ingredient,
                net.minecraft.world.item.Item.TooltipContext tooltipContext,
                @org.jetbrains.annotations.Nullable net.minecraft.world.entity.player.Player player,
                net.minecraft.world.item.TooltipFlag tooltipFlag
        ) {
            return ingredient.getTooltipLines(tooltipContext, player, tooltipFlag);
        }

        @Override
        @SuppressWarnings({"all", "removal"})
        public List<Component> getTooltip(ItemStack ingredient, net.minecraft.world.item.TooltipFlag tooltipFlag) {
            var mc = net.minecraft.client.Minecraft.getInstance();
            return ingredient.getTooltipLines(
                    net.minecraft.world.item.Item.TooltipContext.of(mc.level),
                    mc.player,
                    tooltipFlag
            );
        }
    };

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
        this.height = machineType == SakuraMachineType.SAKURA_FABRICATOR ? 174 : 84;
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
    public @org.jetbrains.annotations.Nullable ResourceLocation getRegistryName(SakuraJeiRecipe recipe) {
        return recipe.recipeId();
    }

    @Override
    public List<ResourceLocation> getSourceRecipeIds(SakuraJeiRecipe recipe) {
        ResourceLocation id = recipe.recipeId();
        return id != null ? List.of(id) : List.of();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, SakuraJeiRecipe recipe, IFocusGroup focuses) {
        // 1. Required Function Slot item (module / mold / press)
        // Use CATALYST so pressing U on a filled module shows all recipes it enables,
        // R still shows its crafting recipe, and AE2 Pattern Encoding (+) ignores it.
        if (!recipe.functionItem().isEmpty() && machineType.getFunctionSlotX() >= 0) {
            IRecipeSlotBuilder fnSlot = builder.addSlot(RecipeIngredientRole.CATALYST,
                            machineType.getFunctionSlotX() + 1,
                            machineType.getFunctionSlotY() - CROP_TOP + 1)
                    .addIngredients(recipe.functionItem());
            attachExactCountTooltip(fnSlot, 1.0F, true);
        }

        // 2. Fluid input tank (always 100% full in JEI; real mB shown in tooltip)
        int tankInnerW = machineType.getTankOuterWidth() - 2;
        if (machineType.hasFluidInput() && recipe.fluidInput().isPresent()) {
            SizedFluidIngredient fluidIn = recipe.fluidInput().get();
            List<FluidStack> stacks = Arrays.asList(fluidIn.getFluids());
            int fullCapacity = computeFullJeiFluidCapacity(stacks, fluidIn.amount());
            IRecipeSlotBuilder fluidSlot = builder.addSlot(RecipeIngredientRole.INPUT,
                            machineType.getFluidInX() + 1,
                            machineType.getFluidInY() - CROP_TOP + 1)
                    .setFluidRenderer(fullCapacity, false, tankInnerW, SakuraMachineType.TANK_INNER_HEIGHT)
                    .addIngredients(NeoForgeTypes.FLUID_STACK, stacks);
            if (recipe.extraRequiresHint() != null && !recipe.extraRequiresHint().isEmpty()) {
                String hintKey = recipe.extraRequiresHint();
                fluidSlot.addRichTooltipCallback((slotView, tooltip) ->
                        tooltip.add(Component.translatable(hintKey).withStyle(ChatFormatting.AQUA)));
            }
        }

        // 3. Native Mekanism Chemical input slot (always 100% full & strictly clipped to inner tank)
        if (machineType.hasChemicalSlots() && machineType.getChemicalInX() >= 0 && recipe.chemicalInput() != null) {
            long chemAmt = Math.max(1L, MekanismJeiBridge.getChemicalAmount(recipe.chemicalInput()));
            MekanismJeiBridge.addChemicalSlot(
                    builder,
                    RecipeIngredientRole.INPUT,
                    machineType.getChemicalInX() + 1,
                    machineType.getChemicalInY() - CROP_TOP + 1,
                    tankInnerW,
                    SakuraMachineType.TANK_INNER_HEIGHT,
                    chemAmt,
                    recipe.chemicalInput()
            );
        }

        // 3b. Dreamweaver generic AEKey / fluid / chemical input grid (4x4 slots at getGenericKeyInX/Y)
        if (machineType.hasGenericKeySlots()) {
            int inSlotIdx = 0;
            int baseInX = machineType.getGenericKeyInX();
            int baseInY = machineType.getGenericKeyInY() - CROP_TOP;
            for (GenericStack keyStack : recipe.allGenericKeyInputs()) {
                if (inSlotIdx >= 16) {
                    break;
                }
                int gx = baseInX + (inSlotIdx % 4) * 18 + 1;
                int gy = baseInY + (inSlotIdx / 4) * 18 + 1;
                inSlotIdx++;
                if (keyStack.what() instanceof SakuraMemorialKey sakuraKey) {
                    builder.addSlot(RecipeIngredientRole.INPUT, gx, gy)
                            .addIngredient(SakuraMemorialKeyJeiIngredients.TYPE,
                                    SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack.of(sakuraKey, keyStack.amount()))
                            .addRichTooltipCallback((slotView, tooltip) ->
                                    tooltip.add(Component.translatable("gui.sakuramemorial.exact_count",
                                            String.format(Locale.ROOT, "%,d", keyStack.amount()))
                                            .withStyle(ChatFormatting.AQUA)));
                } else if (keyStack.what() instanceof appeng.api.stacks.AEFluidKey fluidKey) {
                    int amt = (int) Math.max(1L, Math.min(Integer.MAX_VALUE, keyStack.amount()));
                    builder.addSlot(RecipeIngredientRole.INPUT, gx, gy)
                            .setFluidRenderer(amt, false, 16, 16)
                            .addFluidStack(fluidKey.getFluid(), amt);
                } else {
                    SakuraMemorialKeyJeiIngredients.tryAddExternalGenericKeySlot(
                            builder, RecipeIngredientRole.INPUT, gx, gy, keyStack);
                }
            }
            if (!machineType.hasFluidInput() && recipe.fluidInput().isPresent() && inSlotIdx < 16) {
                SizedFluidIngredient fluidIn = recipe.fluidInput().get();
                List<FluidStack> stacks = Arrays.asList(fluidIn.getFluids());
                int gx = baseInX + (inSlotIdx % 4) * 18 + 1;
                int gy = baseInY + (inSlotIdx / 4) * 18 + 1;
                inSlotIdx++;
                int fullCap = computeFullJeiFluidCapacity(stacks, fluidIn.amount());
                IRecipeSlotBuilder fluidSlot = builder.addSlot(RecipeIngredientRole.INPUT, gx, gy)
                        .setFluidRenderer(fullCap, false, 16, 16)
                        .addIngredients(NeoForgeTypes.FLUID_STACK, stacks);
                if (recipe.extraRequiresHint() != null && !recipe.extraRequiresHint().isEmpty()) {
                    String hintKey = recipe.extraRequiresHint();
                    fluidSlot.addRichTooltipCallback((slotView, tooltip) ->
                            tooltip.add(Component.translatable(hintKey).withStyle(ChatFormatting.AQUA)));
                }
            }
            if (!machineType.hasChemicalSlots() && recipe.chemicalInput() != null && inSlotIdx < 16) {
                int gx = baseInX + (inSlotIdx % 4) * 18 + 1;
                int gy = baseInY + (inSlotIdx / 4) * 18 + 1;
                inSlotIdx++;
                long chemAmt = Math.max(1L, MekanismJeiBridge.getChemicalAmount(recipe.chemicalInput()));
                MekanismJeiBridge.addChemicalSlot(builder, RecipeIngredientRole.INPUT, gx, gy, 16, 16, chemAmt, recipe.chemicalInput());
            }
            if (!machineType.hasChemicalSlots() && recipe.chemicalInput2() != null && inSlotIdx < 16) {
                int gx = baseInX + (inSlotIdx % 4) * 18 + 1;
                int gy = baseInY + (inSlotIdx / 4) * 18 + 1;
                long chemAmt = Math.max(1L, MekanismJeiBridge.getChemicalAmount(recipe.chemicalInput2()));
                MekanismJeiBridge.addChemicalSlot(builder, RecipeIngredientRole.INPUT, gx, gy, 16, 16, chemAmt, recipe.chemicalInput2());
            }
        }

        // 4. Optional unconsumed machine catalyst (e.g. Sakura Germinator budding/sapling, Tideveil rod)
        if (machineType.hasCatalystSlot() && recipe.catalyst().isPresent()) {
            IRecipeSlotBuilder catSlot = builder.addSlot(RecipeIngredientRole.CATALYST,
                            machineType.getCatalystX() + 1,
                            machineType.getCatalystY() - CROP_TOP + 1)
                    .addIngredients(recipe.catalyst().get());
            attachExactCountTooltip(catSlot, 1.0F, true);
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
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT, sx, sy);
            if (sized.count() > 99) {
                slot.setCustomRenderer(VanillaTypes.ITEM_STACK, LARGE_STACK_ITEM_RENDERER);
            }
            slot.addItemStacks(stacks);
            attachExactCountTooltip(slot, 1.0F, recipe.isInputUnconsumed(i));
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
            ItemStack outStack = outputs.get(i);
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.OUTPUT, sx, sy);
            if (outStack.getCount() > 99) {
                slot.setCustomRenderer(VanillaTypes.ITEM_STACK, LARGE_STACK_ITEM_RENDERER);
            }
            slot.addItemStack(outStack);
            attachExactCountTooltip(slot, recipe.getOutputChance(i), false);
        }

        // 7. Native Mekanism Chemical output slot (always 100% full & strictly clipped to inner tank)
        if (machineType.hasChemicalSlots() && machineType.getChemicalOutX() >= 0 && recipe.chemicalOutput() != null) {
            long chemAmt = Math.max(1L, MekanismJeiBridge.getChemicalAmount(recipe.chemicalOutput()));
            MekanismJeiBridge.addChemicalSlot(
                    builder,
                    RecipeIngredientRole.OUTPUT,
                    machineType.getChemicalOutX() + 1,
                    machineType.getChemicalOutY() - CROP_TOP + 1,
                    tankInnerW,
                    SakuraMachineType.TANK_INNER_HEIGHT,
                    chemAmt,
                    recipe.chemicalOutput()
            );
        }

        // 8. Fluid output tank (always 100% full in JEI; real mB shown in tooltip)
        if (machineType.hasFluidOutput() && recipe.fluidOutput().isPresent()) {
            FluidStack outFluid = recipe.fluidOutput().get();
            int fullCapacity = Math.max(1, outFluid.getAmount());
            builder.addSlot(RecipeIngredientRole.OUTPUT,
                            machineType.getFluidOutX() + 1,
                            machineType.getFluidOutY() - CROP_TOP + 1)
                    .setFluidRenderer(fullCapacity, false, tankInnerW, SakuraMachineType.TANK_INNER_HEIGHT)
                    .addFluidStack(outFluid.getFluid(), outFluid.getAmount());
        }

        // 8b. Dreamweaver generic AEKey / fluid / chemical output grid (4x4 slots at getGenericKeyOutX/Y)
        if (machineType.hasGenericKeySlots()) {
            int outSlotIdx = 0;
            int baseOutX = machineType.getGenericKeyOutX();
            int baseOutY = machineType.getGenericKeyOutY() - CROP_TOP;
            if (recipe.genericKeyOutputs() != null) {
                for (GenericStack keyStack : recipe.genericKeyOutputs()) {
                    if (keyStack == null || keyStack.amount() <= 0L || outSlotIdx >= 16) {
                        continue;
                    }
                    int gx = baseOutX + (outSlotIdx % 4) * 18 + 1;
                    int gy = baseOutY + (outSlotIdx / 4) * 18 + 1;
                    outSlotIdx++;
                    if (keyStack.what() instanceof SakuraMemorialKey sakuraKey) {
                        builder.addSlot(RecipeIngredientRole.OUTPUT, gx, gy)
                                .addIngredient(SakuraMemorialKeyJeiIngredients.TYPE,
                                        SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack.of(sakuraKey, keyStack.amount()))
                                .addRichTooltipCallback((slotView, tooltip) ->
                                        tooltip.add(Component.translatable("gui.sakuramemorial.exact_count",
                                                String.format(Locale.ROOT, "%,d", keyStack.amount()))
                                                .withStyle(ChatFormatting.AQUA)));
                    } else if (keyStack.what() instanceof appeng.api.stacks.AEFluidKey fluidKey) {
                        int amt = (int) Math.max(1L, Math.min(Integer.MAX_VALUE, keyStack.amount()));
                        builder.addSlot(RecipeIngredientRole.OUTPUT, gx, gy)
                                .setFluidRenderer(amt, false, 16, 16)
                                .addFluidStack(fluidKey.getFluid(), amt);
                    } else {
                        SakuraMemorialKeyJeiIngredients.tryAddExternalGenericKeySlot(
                                builder, RecipeIngredientRole.OUTPUT, gx, gy, keyStack);
                    }
                }
            }
            if (!machineType.hasFluidOutput() && recipe.fluidOutput().isPresent() && outSlotIdx < 16) {
                FluidStack outFluid = recipe.fluidOutput().get();
                int gx = baseOutX + (outSlotIdx % 4) * 18 + 1;
                int gy = baseOutY + (outSlotIdx / 4) * 18 + 1;
                outSlotIdx++;
                int fullCap = Math.max(1, outFluid.getAmount());
                builder.addSlot(RecipeIngredientRole.OUTPUT, gx, gy)
                        .setFluidRenderer(fullCap, false, 16, 16)
                        .addFluidStack(outFluid.getFluid(), outFluid.getAmount());
            }
            if (!machineType.hasChemicalSlots() && recipe.chemicalOutput() != null && outSlotIdx < 16) {
                int gx = baseOutX + (outSlotIdx % 4) * 18 + 1;
                int gy = baseOutY + (outSlotIdx / 4) * 18 + 1;
                outSlotIdx++;
                long chemAmt = Math.max(1L, MekanismJeiBridge.getChemicalAmount(recipe.chemicalOutput()));
                MekanismJeiBridge.addChemicalSlot(builder, RecipeIngredientRole.OUTPUT, gx, gy, 16, 16, chemAmt, recipe.chemicalOutput());
            }
            if (!machineType.hasChemicalSlots() && recipe.chemicalOutput2() != null && outSlotIdx < 16) {
                int gx = baseOutX + (outSlotIdx % 4) * 18 + 1;
                int gy = baseOutY + (outSlotIdx / 4) * 18 + 1;
                long chemAmt = Math.max(1L, MekanismJeiBridge.getChemicalAmount(recipe.chemicalOutput2()));
                MekanismJeiBridge.addChemicalSlot(builder, RecipeIngredientRole.OUTPUT, gx, gy, 16, 16, chemAmt, recipe.chemicalOutput2());
            }
        }
    }

    /**
     * Computes a JEI fluid renderer capacity equal to the smallest positive fluid stack amount
     * so every non-empty fluid always renders at 100% full slot/tank height while JEI tooltips
     * continue displaying the exact real mB amount.
     */
    private static int computeFullJeiFluidCapacity(List<FluidStack> stacks, int fallbackAmount) {
        int minPositive = Integer.MAX_VALUE;
        for (FluidStack s : stacks) {
            if (s != null && !s.isEmpty() && s.getAmount() > 0) {
                minPositive = Math.min(minPositive, s.getAmount());
            }
        }
        if (minPositive != Integer.MAX_VALUE) {
            return Math.max(1, minPositive);
        }
        return Math.max(1, fallbackAmount);
    }

    private static void attachExactCountTooltip(IRecipeSlotBuilder slot, float chance, boolean notConsumed) {
        slot.addRichTooltipCallback((slotView, tooltip) ->
                slotView.getDisplayedItemStack().ifPresent(stack -> {
                    if (!stack.isEmpty()) {
                        String exact = String.format(Locale.ROOT, "%,d", stack.getCount());
                        tooltip.add(Component.translatable("gui.sakuramemorial.exact_count", exact)
                                .withStyle(ChatFormatting.YELLOW));
                        if (notConsumed) {
                            tooltip.add(Component.translatable("gui.sakuramemorial.not_consumed")
                                    .withStyle(ChatFormatting.GREEN));
                        }
                        if (chance > 0.0F && chance < 0.9999F) {
                            tooltip.add(Component.translatable("gui.sakuramemorial.output_chance", formatChancePercent(chance))
                                    .withStyle(ChatFormatting.GOLD));
                        }
                    }
                })
        );
    }

    private static String formatChancePercent(float chance) {
        float pct = Math.max(0.0F, Math.min(100.0F, chance * 100.0F));
        if (Math.abs(pct - Math.round(pct)) < 0.05F) {
            return Math.round(pct) + "%";
        }
        return String.format(Locale.ROOT, "%.1f%%", pct);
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

        // 4. Generic AEKey icon (fallback for non-SakuraMemorialKey AEKeys) + exact/mB numeric overlays on Dreamweaver slots
        if (machineType.hasGenericKeySlots()) {
            var mc = net.minecraft.client.Minecraft.getInstance();
            var font = mc.font;
            List<GenericStack> keyIns = recipe.allGenericKeyInputs();
            int baseInX = machineType.getGenericKeyInX();
            int baseInY = machineType.getGenericKeyInY() - CROP_TOP;
            int inSlotIdx = 0;
            for (int i = 0; i < Math.min(keyIns.size(), 16); i++) {
                GenericStack keyStack = keyIns.get(i);
                int sx = baseInX + (inSlotIdx % 4) * 18 + 1;
                int sy = baseInY + (inSlotIdx / 4) * 18 + 1;
                inSlotIdx++;
                drawCompactLabel(guiGraphics, font, sx, sy, formatGenericKeyAmount(keyStack));
            }
            if (!machineType.hasFluidInput() && recipe.fluidInput().isPresent() && inSlotIdx < 16) {
                int sx = baseInX + (inSlotIdx % 4) * 18 + 1;
                int sy = baseInY + (inSlotIdx / 4) * 18 + 1;
                inSlotIdx++;
                drawCompactLabel(guiGraphics, font, sx, sy, formatMbCompact(recipe.fluidInput().get().amount()));
            }
            if (!machineType.hasChemicalSlots() && recipe.chemicalInput() != null && inSlotIdx < 16) {
                int sx = baseInX + (inSlotIdx % 4) * 18 + 1;
                int sy = baseInY + (inSlotIdx / 4) * 18 + 1;
                inSlotIdx++;
                long amt = MekanismJeiBridge.getChemicalAmount(recipe.chemicalInput());
                if (amt > 0L) {
                    drawCompactLabel(guiGraphics, font, sx, sy, formatMbCompact(amt));
                }
            }
            if (!machineType.hasChemicalSlots() && recipe.chemicalInput2() != null && inSlotIdx < 16) {
                int sx = baseInX + (inSlotIdx % 4) * 18 + 1;
                int sy = baseInY + (inSlotIdx / 4) * 18 + 1;
                long amt = MekanismJeiBridge.getChemicalAmount(recipe.chemicalInput2());
                if (amt > 0L) {
                    drawCompactLabel(guiGraphics, font, sx, sy, formatMbCompact(amt));
                }
            }

            List<GenericStack> keyOuts = recipe.genericKeyOutputs();
            int baseOutX = machineType.getGenericKeyOutX();
            int baseOutY = machineType.getGenericKeyOutY() - CROP_TOP;
            int outSlotIdx = 0;
            if (keyOuts != null && !keyOuts.isEmpty()) {
                for (GenericStack keyStack : keyOuts) {
                    if (keyStack == null || keyStack.amount() <= 0L || outSlotIdx >= 16) {
                        continue;
                    }
                    int sx = baseOutX + (outSlotIdx % 4) * 18 + 1;
                    int sy = baseOutY + (outSlotIdx / 4) * 18 + 1;
                    outSlotIdx++;
                    drawCompactLabel(guiGraphics, font, sx, sy, formatGenericKeyAmount(keyStack));
                }
            }
            if (!machineType.hasFluidOutput() && recipe.fluidOutput().isPresent() && outSlotIdx < 16) {
                int sx = baseOutX + (outSlotIdx % 4) * 18 + 1;
                int sy = baseOutY + (outSlotIdx / 4) * 18 + 1;
                outSlotIdx++;
                drawCompactLabel(guiGraphics, font, sx, sy, formatMbCompact(recipe.fluidOutput().get().getAmount()));
            }
            if (!machineType.hasChemicalSlots() && recipe.chemicalOutput() != null && outSlotIdx < 16) {
                int sx = baseOutX + (outSlotIdx % 4) * 18 + 1;
                int sy = baseOutY + (outSlotIdx / 4) * 18 + 1;
                outSlotIdx++;
                long amt = MekanismJeiBridge.getChemicalAmount(recipe.chemicalOutput());
                if (amt > 0L) {
                    drawCompactLabel(guiGraphics, font, sx, sy, formatMbCompact(amt));
                }
            }
            if (!machineType.hasChemicalSlots() && recipe.chemicalOutput2() != null && outSlotIdx < 16) {
                int sx = baseOutX + (outSlotIdx % 4) * 18 + 1;
                int sy = baseOutY + (outSlotIdx / 4) * 18 + 1;
                long amt = MekanismJeiBridge.getChemicalAmount(recipe.chemicalOutput2());
                if (amt > 0L) {
                    drawCompactLabel(guiGraphics, font, sx, sy, formatMbCompact(amt));
                }
            }
        }
    }

    private static String formatGenericKeyAmount(GenericStack keyStack) {
        if (isMbKey(keyStack.what())) {
            return formatMbCompact(keyStack.amount());
        }
        long amt = keyStack.amount();
        return amt >= 10_000L
                ? com.sakurarina.sakuramemorial.machine.MachineUpgradeStats.formatCompactNumber(amt)
                : Long.toString(amt);
    }

    private static boolean isMbKey(appeng.api.stacks.AEKey key) {
        if (key instanceof appeng.api.stacks.AEFluidKey) {
            return true;
        }
        String clsName = key.getClass().getName();
        return clsName.contains("MekanismKey") || clsName.contains("ChemicalKey");
    }

    public static String formatMbCompact(long amount) {
        if (amount >= 1_000_000L) {
            double kb = amount / 1_000_000.0;
            return (kb == Math.floor(kb) ? String.format(Locale.ROOT, "%.0fKB", kb) : String.format(Locale.ROOT, "%.1fKB", kb));
        }
        if (amount >= 1_000L && amount % 100L == 0L) {
            double b = amount / 1_000.0;
            return (b == Math.floor(b) ? String.format(Locale.ROOT, "%.0fB", b) : String.format(Locale.ROOT, "%.1fB", b));
        }
        return amount + "mB";
    }

    private static void drawCompactLabel(GuiGraphics guiGraphics, net.minecraft.client.gui.Font font, int sx, int sy, String label) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);
        float scale = 0.5F;
        guiGraphics.pose().scale(scale, scale, 1.0F);
        int tx = Math.round((sx + 16) / scale) - font.width(label);
        int ty = Math.round((sy + 16) / scale) - font.lineHeight;
        guiGraphics.drawString(font, label, tx, ty, 0xFFFFFF, true);
        guiGraphics.pose().popPose();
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

        // Progress Arrow hover -> localized duration in seconds & ticks
        int px = machineType.getProgressX();
        int py = machineType.getProgressY() - CROP_TOP;
        if (isInside(mouseX, mouseY, px, py, 18, 18)) {
            int ticks = recipe.time();
            String secs = (ticks % 20 == 0)
                    ? Integer.toString(ticks / 20)
                    : String.format(Locale.ROOT, "%.2f", ticks / 20.0).replaceAll("0+$", "").replaceAll("\\.$", "");
            tooltip.add(Component.translatable("gui.sakuramemorial.jei.duration", secs, ticks).withStyle(ChatFormatting.GRAY));
        }
    }

    private static boolean isInside(double mouseX, double mouseY, int x, int y, int w, int h) {
        return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
    }
}
