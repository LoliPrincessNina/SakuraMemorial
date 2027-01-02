package com.sakurarina.sakuramemorial.compat.jei;

import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonTier;
import com.sakurarina.sakuramemorial.recipe.PermafrostPantheonRecipe;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Dedicated JEI category for exclusive <b>Permafrost Pantheon</b> recipes
 * ({@code sakuramemorial:permafrost_pantheon}).
 * <p>
 * Features a unified 8×4 (32-slot) input grid that merges fluid inputs, item inputs,
 * and AE-Key inputs so KubeJS recipes with 3+ fluids display cleanly alongside items.
 * Speed text is omitted from the card face (retained in the energy hover tooltip).
 */
public final class PermafrostPantheonJeiCategory implements IRecipeCategory<RecipeHolder<PermafrostPantheonRecipe>> {

    @SuppressWarnings("unchecked")
    public static final RecipeType<RecipeHolder<PermafrostPantheonRecipe>> RECIPE_TYPE =
            (RecipeType<RecipeHolder<PermafrostPantheonRecipe>>) (RecipeType<?>)
                    RecipeType.create(SakuraMemorial.MOD_ID, "permafrost_pantheon", RecipeHolder.class);

    private static final int GRID_COLS = 8;
    private static final int GRID_ROWS = 4;
    private static final int MAX_INPUT_SLOTS = GRID_COLS * GRID_ROWS; // 32
    private static final int GRID_X = 9;
    private static final int GRID_Y = 26;

    private static final int ARROW_X = 158;
    private static final int ARROW_Y = 57;
    private static final int OUT_X = 183;
    private static final int FLUID_OUT_X = 207;

    private static final int WIDTH = 230;
    private static final int HEIGHT = 104;

    private final IDrawable icon;

    public PermafrostPantheonJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableIngredient(
                VanillaTypes.ITEM_STACK,
                new ItemStack(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get())
        );
    }

    @Override
    public RecipeType<RecipeHolder<PermafrostPantheonRecipe>> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.sakuramemorial.permafrost_pantheon");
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
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public @Nullable ResourceLocation getRegistryName(RecipeHolder<PermafrostPantheonRecipe> recipe) {
        return recipe.id();
    }

    private static final IIngredientRenderer<ItemStack> COMPACT_ITEM_RENDERER = new IIngredientRenderer<>() {
        @Override
        public void render(GuiGraphics g, ItemStack stack) {
            if (stack.isEmpty()) {
                return;
            }
            g.renderFakeItem(stack, 0, 0);
            int count = stack.getCount();
            if (count > 1) {
                drawCompactOverlay(g, Minecraft.getInstance().font,
                        formatCompactCount(BigInteger.valueOf(count)), 0, 0);
            }
        }

        @Override
        public void getTooltip(
                ITooltipBuilder tooltip,
                ItemStack stack,
                net.minecraft.world.item.Item.TooltipContext tooltipContext,
                @Nullable net.minecraft.world.entity.player.Player player,
                TooltipFlag flag
        ) {
            tooltip.addAll(stack.getTooltipLines(tooltipContext, player, flag));
        }

        @Override
        public List<Component> getTooltip(
                ItemStack stack,
                net.minecraft.world.item.Item.TooltipContext tooltipContext,
                @Nullable net.minecraft.world.entity.player.Player player,
                TooltipFlag flag
        ) {
            return stack.getTooltipLines(tooltipContext, player, flag);
        }

        @Override
        @SuppressWarnings({"all", "removal"})
        public List<Component> getTooltip(ItemStack stack, TooltipFlag flag) {
            Minecraft mc = Minecraft.getInstance();
            return stack.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player, flag);
        }
    };

    private static final IIngredientRenderer<SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack> COMPACT_KEY_RENDERER =
            new IIngredientRenderer<>() {
                @Override
                public void render(GuiGraphics g, SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack ingredient) {
                    SakuraMemorialKeyJeiIngredients.RENDERER.render(g, ingredient);
                    if (ingredient.amount() > 1L) {
                        drawCompactOverlay(g, Minecraft.getInstance().font,
                                formatCompactCount(BigInteger.valueOf(ingredient.amount())), 0, 0);
                    }
                }

                @Override
                public void getTooltip(
                        ITooltipBuilder tooltip,
                        SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack ingredient,
                        net.minecraft.world.item.Item.TooltipContext tooltipContext,
                        @Nullable net.minecraft.world.entity.player.Player player,
                        TooltipFlag flag
                ) {
                    SakuraMemorialKeyJeiIngredients.RENDERER.getTooltip(tooltip, ingredient, tooltipContext, player, flag);
                }

                @Override
                public List<Component> getTooltip(
                        SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack ingredient,
                        net.minecraft.world.item.Item.TooltipContext tooltipContext,
                        @Nullable net.minecraft.world.entity.player.Player player,
                        TooltipFlag flag
                ) {
                    return SakuraMemorialKeyJeiIngredients.RENDERER.getTooltip(ingredient, tooltipContext, player, flag);
                }

                @Override
                @SuppressWarnings({"all", "removal"})
                public List<Component> getTooltip(
                        SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack ingredient,
                        TooltipFlag flag
                ) {
                    return SakuraMemorialKeyJeiIngredients.RENDERER.getTooltip(
                            ingredient, net.minecraft.world.item.Item.TooltipContext.EMPTY, null, flag);
                }
            };

    private static String formatCompactCount(BigInteger value) {
        if (value.compareTo(BigInteger.valueOf(10_000L)) < 0) {
            return value.toString();
        }
        return AstralSpireEnergyFormat.format(value);
    }

    private static void drawCompactOverlay(GuiGraphics g, Font font, String text, int x, int y) {
        float sc = text.length() >= 5 ? 0.52F : (text.length() >= 4 ? 0.60F : 0.68F);
        int textW = Math.round(font.width(text) * sc);
        int dx = x + 16 - textW;
        int dy = y + 16 - Math.round(8 * sc);
        g.pose().pushPose();
        g.pose().translate(dx, dy, 200.0F);
        g.pose().scale(sc, sc, 1.0F);
        g.drawString(font, text, 0, 0, 0xFFFFFFFF, true);
        g.pose().popPose();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<PermafrostPantheonRecipe> holder, IFocusGroup focuses) {
        PermafrostPantheonRecipe recipe = holder.value();

        // Unified 8x4 (32-slot) input grid: Fluids -> Items -> AE Keys
        int slotIdx = 0;

        for (SizedFluidIngredient fi : recipe.allFluidInputs()) {
            if (slotIdx >= MAX_INPUT_SLOTS) break;
            int col = slotIdx % GRID_COLS;
            int row = slotIdx / GRID_COLS;
            int sx = GRID_X + col * 18;
            int sy = GRID_Y + row * 18;
            List<FluidStack> stacks = Arrays.asList(fi.getFluids());
            int cap = Math.max(1, fi.amount());
            builder.addSlot(RecipeIngredientRole.INPUT, sx, sy)
                    .setFluidRenderer(cap, false, 16, 16)
                    .addIngredients(NeoForgeTypes.FLUID_STACK, stacks);
            slotIdx++;
        }

        for (SizedIngredient si : recipe.itemInputs()) {
            if (slotIdx >= MAX_INPUT_SLOTS) break;
            int col = slotIdx % GRID_COLS;
            int row = slotIdx / GRID_COLS;
            int sx = GRID_X + col * 18;
            int sy = GRID_Y + row * 18;
            List<ItemStack> stacks = Arrays.stream(si.getItems())
                    .map(s -> s.copyWithCount(si.count()))
                    .toList();
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT, sx, sy)
                    .addItemStacks(stacks);
            if (si.count() >= 1000) {
                slot.setCustomRenderer(VanillaTypes.ITEM_STACK, COMPACT_ITEM_RENDERER);
            }
            attachExactCount(slot);
            slotIdx++;
        }

        for (GenericStack gs : recipe.genericKeyInputs()) {
            if (slotIdx >= MAX_INPUT_SLOTS) break;
            if (gs == null || gs.what() == null || gs.amount() <= 0L) continue;
            int col = slotIdx % GRID_COLS;
            int row = slotIdx / GRID_COLS;
            int sx = GRID_X + col * 18;
            int sy = GRID_Y + row * 18;
            addGenericKeySlot(builder, RecipeIngredientRole.INPUT, sx, sy, gs);
            slotIdx++;
        }

        for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : recipe.allChemicalInputs()) {
            if (slotIdx >= MAX_INPUT_SLOTS) break;
            Object chemStack = com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge
                    .createChemicalStackById(cs.chemicalId(), cs.amount());
            if (chemStack == null) continue;
            int col = slotIdx % GRID_COLS;
            int row = slotIdx / GRID_COLS;
            int sx = GRID_X + col * 18;
            int sy = GRID_Y + row * 18;
            com.sakurarina.sakuramemorial.compat.mekanism.MekanismJeiBridge
                    .addChemicalSlot(builder, RecipeIngredientRole.INPUT, sx, sy, 16, 16, cs.amount(), chemStack);
            slotIdx++;
        }

        // Item, AE-Key & Chemical outputs (supports up to 4 vertically aligned outputs)
        int totalOutputs = countVisibleNonFluidOutputs(recipe);
        int outIdx = 0;
        for (ItemStack outItem : recipe.itemOutputs()) {
            if (outIdx >= 4) break;
            int outY = outputSlotY(outIdx, totalOutputs);
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_X, outY)
                    .addItemStack(outItem);
            if (outItem.getCount() >= 1000) {
                slot.setCustomRenderer(VanillaTypes.ITEM_STACK, COMPACT_ITEM_RENDERER);
            }
            attachExactCount(slot);
            outIdx++;
        }
        for (GenericStack outKey : recipe.genericKeyOutputs()) {
            if (outIdx >= 4) break;
            if (outKey == null || outKey.what() == null || outKey.amount() <= 0L) continue;
            int outY = outputSlotY(outIdx, totalOutputs);
            addGenericKeySlot(builder, RecipeIngredientRole.OUTPUT, OUT_X, outY, outKey);
            outIdx++;
        }
        for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : recipe.allChemicalOutputs()) {
            if (outIdx >= 4) break;
            Object chemStack = com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge
                    .createChemicalStackById(cs.chemicalId(), cs.amount());
            if (chemStack == null) continue;
            int outY = outputSlotY(outIdx, totalOutputs);
            com.sakurarina.sakuramemorial.compat.mekanism.MekanismJeiBridge
                    .addChemicalSlot(builder, RecipeIngredientRole.OUTPUT, OUT_X, outY, 16, 16, cs.amount(), chemStack);
            outIdx++;
        }

        // Optional Fluid Output tank on far right (aligned with 8x4 grid height)
        if (recipe.fluidOutput().isPresent() && !recipe.fluidOutput().get().isEmpty()) {
            FluidStack outFluid = recipe.fluidOutput().get();
            builder.addSlot(RecipeIngredientRole.OUTPUT, FLUID_OUT_X, GRID_Y)
                    .setFluidRenderer(Math.max(1, outFluid.getAmount()), false, 12, 70)
                    .addFluidStack(outFluid.getFluid(), outFluid.getAmount());
        }
    }

    private static void addGenericKeySlot(
            IRecipeLayoutBuilder builder, RecipeIngredientRole role, int x, int y, GenericStack gs
    ) {
        if (gs.what() instanceof SakuraMemorialKey sakuraKey) {
            IRecipeSlotBuilder slot = builder.addSlot(role, x, y)
                    .addIngredient(SakuraMemorialKeyJeiIngredients.TYPE,
                            SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack.of(sakuraKey, gs.amount()))
                    .setCustomRenderer(SakuraMemorialKeyJeiIngredients.TYPE, COMPACT_KEY_RENDERER);
            slot.addRichTooltipCallback((slotView, tooltip) -> {
                String exact = String.format(Locale.ROOT, "%,d", gs.amount());
                String compact = formatCompactCount(BigInteger.valueOf(gs.amount()));
                tooltip.add(Component.translatable("gui.sakuramemorial.exact_count",
                        gs.amount() >= 10_000L ? (compact + " (" + exact + ")") : exact)
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            });
        } else {
            SakuraMemorialKeyJeiIngredients.tryAddExternalGenericKeySlot(builder, role, x, y, gs);
        }
    }

    private static void attachExactCount(IRecipeSlotBuilder slot) {
        slot.addRichTooltipCallback((slotView, tooltip) ->
                slotView.getDisplayedItemStack().ifPresent(stack -> {
                    if (!stack.isEmpty()) {
                        String exact = String.format(Locale.ROOT, "%,d", stack.getCount());
                        if (stack.getCount() >= 10_000) {
                            String compact = formatCompactCount(BigInteger.valueOf(stack.getCount()));
                            tooltip.add(Component.translatable("gui.sakuramemorial.exact_count",
                                    compact + " (" + exact + ")")
                                    .withStyle(ChatFormatting.YELLOW));
                        } else {
                            tooltip.add(Component.translatable("gui.sakuramemorial.exact_count", exact)
                                    .withStyle(ChatFormatting.YELLOW));
                        }
                    }
                }));
    }

    @Override
    public void draw(RecipeHolder<PermafrostPantheonRecipe> holder, IRecipeSlotsView slotsView, GuiGraphics g, double mouseX, double mouseY) {
        PermafrostPantheonRecipe recipe = holder.value();

        // Glacier blue-white card background
        g.fill(0, 0, WIDTH, HEIGHT, 0xFF33557A);
        g.fill(1, 1, WIDTH - 1, HEIGHT - 1, 0xFF0E1D33);
        g.fill(1, 1, WIDTH - 1, 2, 0xFF3C78B0);

        // 8x4 unified input recesses (merged fluids + items + AE keys)
        for (int r = 0; r < GRID_ROWS; r++) {
            for (int c = 0; c < GRID_COLS; c++) {
                drawRecess(g, GRID_X - 1 + c * 18, GRID_Y - 1 + r * 18, 18, 18);
            }
        }

        // Output slot recesses (strictly synced with resolved visible output count)
        int totalOutputs = Math.max(1, countVisibleNonFluidOutputs(recipe));
        for (int i = 0; i < totalOutputs; i++) {
            drawRecess(g, OUT_X - 1, outputSlotY(i, totalOutputs) - 1, 18, 18);
        }
        if (recipe.fluidOutput().isPresent() && !recipe.fluidOutput().get().isEmpty()) {
            drawRecess(g, FLUID_OUT_X - 1, GRID_Y - 1, 14, 72);
        }

        // Animated polar ice arrow (centered vertically beside the 8x4 grid)
        int ax = ARROW_X;
        int ay = ARROW_Y;
        g.fill(ax, ay + 2, ax + 14, ay + 6, 0xFF1F3C62);
        float anim = ((System.currentTimeMillis() / 70L) % 21L) / 20.0F;
        int fill = Math.round(14 * anim);
        if (fill > 0) {
            g.fillGradient(ax, ay + 2, ax + fill, ay + 6, 0xFF8CF6FF, 0xFF3898F0);
        }
        g.fill(ax + 14, ay, ax + 15, ay + 8, 0xFF8CF6FF);
        g.fill(ax + 15, ay + 1, ax + 16, ay + 7, 0xFF8CF6FF);
        g.fill(ax + 16, ay + 2, ax + 17, ay + 6, 0xFFB8F8FF);
        g.fill(ax + 17, ay + 3, ax + 18, ay + 5, 0xFFFFFFFF);

        // Top header: crisp 1.0F Requirement / Minimum Tier badge (left) & Energy (right)
        Font font = Minecraft.getInstance().font;
        String energyStr = formatEnergyString(recipe);
        int energyW = font.width(energyStr);
        int bx = 6;
        int by = 5;
        int bh = 15;
        Component badgeTxt = resolveBadgeText(recipe);
        int bw = resolveBadgeWidth(font, badgeTxt, energyW);
        int bd;
        int bg;
        int textColor;
        if (recipe.requirement() != PermafrostPantheonRecipe.Requirement.NONE) {
            boolean isGenesis = recipe.requirement() == PermafrostPantheonRecipe.Requirement.GENESIS_STRICT;
            bd = isGenesis ? 0xFFFFD866 : 0xFFC28CFF;
            bg = isGenesis ? 0xFF473612 : 0xFF33204F;
            textColor = isGenesis ? 0xFFFFF0A0 : 0xFFE8CCFF;
        } else if (recipe.minTier() != PermafrostPantheonTier.NONE) {
            bd = 0xFF000000 | recipe.minTier().nameStyle().rgb();
            bg = 0xFF141E32;
            textColor = 0xFFFFFFFF;
        } else {
            bd = 0xFF4F7EA8;
            bg = 0xFF14243B;
            textColor = 0xFFFFFFFF;
        }
        g.fill(bx, by, bx + bw, by + bh, bd);
        g.fill(bx + 1, by + 1, bx + bw - 1, by + bh - 1, bg);
        drawCenteredBadge(g, font, badgeTxt, bx, by, bw, bh, textColor);

        // Top-right header: Energy at 1.0F (right-aligned, baseline-aligned with badge)
        g.drawString(font, energyStr, WIDTH - 7 - energyW, by + (bh - 8) / 2, 0xFF8CEEFF, false);
    }

    private static String formatEnergyString(PermafrostPantheonRecipe recipe) {
        return AstralSpireEnergyFormat.format(BigInteger.valueOf(Math.max(1L, Math.round(recipe.energy())))) + " AE";
    }

    private static Component resolveBadgeText(PermafrostPantheonRecipe recipe) {
        if (recipe.requirement() != PermafrostPantheonRecipe.Requirement.NONE) {
            boolean isGenesis = recipe.requirement() == PermafrostPantheonRecipe.Requirement.GENESIS_STRICT;
            Component reqTier = Component.translatable(isGenesis
                    ? "gui.sakuramemorial.pantheon.jei.req.genesis_short"
                    : "gui.sakuramemorial.pantheon.jei.req.fathomless_short");
            return Component.translatable("gui.sakuramemorial.pantheon.jei.min_tier_short", reqTier);
        }
        PermafrostPantheonTier tier = recipe.minTier();
        Component tierName = tier.nameStyle().apply(Component.translatable(tier.translationKey()));
        return Component.translatable("gui.sakuramemorial.pantheon.jei.min_tier_short", tierName);
    }

    private static int resolveBadgeWidth(Font font, Component badgeTxt, int energyW) {
        int maxBw = Math.max(84, WIDTH - 6 - 7 - energyW - 8);
        return Math.min(maxBw, Math.max(84, font.width(badgeTxt) + 10));
    }

    private static int countVisibleNonFluidOutputs(PermafrostPantheonRecipe recipe) {
        int count = recipe.itemOutputs().size();
        for (GenericStack outKey : recipe.genericKeyOutputs()) {
            if (outKey != null && outKey.what() != null && outKey.amount() > 0L) {
                count++;
            }
        }
        for (com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec cs : recipe.allChemicalOutputs()) {
            if (com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge
                    .createChemicalStackById(cs.chemicalId(), cs.amount()) != null) {
                count++;
            }
        }
        return Math.min(4, count);
    }

    private static int outputSlotY(int idx, int totalOutputs) {
        return switch (totalOutputs) {
            case 4 -> GRID_Y + idx * 18;
            case 3 -> 33 + idx * 20;
            case 2 -> 43 + idx * 20;
            default -> 53;
        };
    }

    private static void drawCenteredBadge(GuiGraphics g, Font font, Component text, int bx, int by, int bw, int bh, int color) {
        int rawW = Math.max(1, font.width(text));
        int maxW = Math.max(16, bw - 6);
        if (rawW <= maxW) {
            int tx = bx + (bw - rawW) / 2;
            int ty = by + (bh - 8) / 2;
            g.drawString(font, text, tx, ty, color, false);
            return;
        }
        float sc = Math.max(0.70F, (float) maxW / (float) rawW);
        int tw = Math.round(rawW * sc);
        int th = Math.round(8 * sc);
        int tx = bx + (bw - tw) / 2;
        int ty = by + (bh - th) / 2;
        g.pose().pushPose();
        g.pose().translate(tx, ty, 0.0F);
        g.pose().scale(sc, sc, 1.0F);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popPose();
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<PermafrostPantheonRecipe> holder, IRecipeSlotsView slotsView, double mouseX, double mouseY) {
        PermafrostPantheonRecipe recipe = holder.value();
        Font font = Minecraft.getInstance().font;
        int energyW = font.width(formatEnergyString(recipe));
        int bw = resolveBadgeWidth(font, resolveBadgeText(recipe), energyW);
        if (mouseX >= 6 && mouseX <= 6 + bw && mouseY >= 4 && mouseY <= 21) {
            if (recipe.requirement() != PermafrostPantheonRecipe.Requirement.NONE) {
                boolean isGenesis = recipe.requirement() == PermafrostPantheonRecipe.Requirement.GENESIS_STRICT;
                tooltip.add(Component.translatable(isGenesis
                        ? "gui.sakuramemorial.pantheon.jei.req.genesis_title"
                        : "gui.sakuramemorial.pantheon.jei.req.fathomless_title")
                        .withStyle(isGenesis ? ChatFormatting.GOLD : ChatFormatting.LIGHT_PURPLE));
                tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jei.req.rule_no_blank")
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jei.req.rule_full_sides")
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jei.req.rule_no_io")
                        .withStyle(ChatFormatting.GRAY));
                tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jei.req.no_multiplier")
                        .withStyle(ChatFormatting.AQUA));
                return;
            }
            if (recipe.minTier() != PermafrostPantheonTier.NONE) {
                PermafrostPantheonTier tier = recipe.minTier();
                Component tierName = tier.nameStyle().apply(Component.translatable(tier.translationKey()));
                tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jei.min_tier_title", tierName)
                        .withStyle(ChatFormatting.AQUA));
                tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jei.min_tier_desc", tierName)
                        .withStyle(ChatFormatting.GRAY));
                return;
            }
            tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jei.basic_title")
                    .withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jei.basic_desc")
                    .withStyle(ChatFormatting.GRAY));
            return;
        }
        int energyHitX = Math.max(6 + bw + 4, WIDTH - 10 - energyW);
        if (mouseX >= energyHitX && mouseX <= WIDTH - 4 && mouseY >= 4 && mouseY <= 21) {
            long energy = Math.max(1L, Math.round(recipe.energy()));
            tooltip.add(Component.literal(String.format(Locale.ROOT, "%,d AE", energy)).withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("gui.sakuramemorial.pantheon.jei.tier_time_tip").withStyle(ChatFormatting.GRAY));
        }
    }

    private static void drawRecess(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF3E6C9B);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF0A1424);
    }
}
