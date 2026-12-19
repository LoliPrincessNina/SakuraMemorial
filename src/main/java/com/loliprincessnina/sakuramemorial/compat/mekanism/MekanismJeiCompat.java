package com.loliprincessnina.sakuramemorial.compat.mekanism;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.TooltipFlag;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Reflection-isolated Mekanism JEI helper that registers native Mekanism ChemicalStack slots
 * in JEI recipe layouts without requiring Mekanism on the compile classpath.
 * <p>
 * Always renders non-empty chemicals at 100% full slot height (regardless of mB amount) and
 * strictly scissor-clips rendering to the exact {@code [0, 0, width, height]} slot interior
 * so chemical sprites can never overflow narrow tanks or square slots.
 */
public final class MekanismJeiCompat {

    private MekanismJeiCompat() {
    }

    public static long getChemicalAmount(Object rawChemicalStack) {
        if (rawChemicalStack == null) {
            return 0L;
        }
        try {
            Class<?> chemStackClass = Class.forName("mekanism.api.chemical.ChemicalStack");
            if (!chemStackClass.isInstance(rawChemicalStack)) {
                return 0L;
            }
            Method getAmount = chemStackClass.getMethod("getAmount");
            Object res = getAmount.invoke(rawChemicalStack);
            return res instanceof Number n ? n.longValue() : 0L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    @SuppressWarnings("unchecked")
    public static void addChemicalSlot(
            IRecipeLayoutBuilder builder,
            RecipeIngredientRole role,
            int x,
            int y,
            int width,
            int height,
            long capacity,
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
            long amount = getChemicalAmount(rawChemicalStack);
            if (amount <= 0L) {
                return;
            }
            // Always match capacity to the exact stack amount so JEI renders 100% full tank/slot
            // while preserving the real mB amount in Mekanism's SHOW_AMOUNT tooltip.
            long fullCapacity = Math.max(1L, amount);
            int safeW = Math.max(1, width);
            int safeH = Math.max(1, height);

            Class<?> mekJeiClass = Class.forName("mekanism.client.recipe_viewer.jei.MekanismJEI");
            Field typeField = mekJeiClass.getField("TYPE_CHEMICAL");
            IIngredientType<Object> chemType = (IIngredientType<Object>) typeField.get(null);
            if (chemType != null) {
                IRecipeSlotBuilder slot = builder.addSlot(role, x, y)
                        .addIngredient(chemType, rawChemicalStack);
                try {
                    Class<?> rendererCls = Class.forName("mekanism.client.recipe_viewer.jei.ChemicalStackRenderer");
                    Constructor<?> ctor = rendererCls.getConstructor(long.class, int.class, int.class);
                    Object rendererObj = ctor.newInstance(fullCapacity, safeW, safeH);
                    if (rendererObj instanceof IIngredientRenderer<?> rawDelegate) {
                        IIngredientRenderer<Object> delegate = (IIngredientRenderer<Object>) rawDelegate;
                        slot.setCustomRenderer(chemType, new ClippedFullChemicalRenderer(delegate, safeW, safeH));
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Scissor-clipped wrapper around Mekanism's {@code ChemicalStackRenderer} ensuring every pixel
     * stays strictly inside {@code [0, 0, width, height]} in GUI coordinates.
     */
    private static final class ClippedFullChemicalRenderer implements IIngredientRenderer<Object> {
        private final IIngredientRenderer<Object> delegate;
        private final int width;
        private final int height;

        private ClippedFullChemicalRenderer(IIngredientRenderer<Object> delegate, int width, int height) {
            this.delegate = delegate;
            this.width = width;
            this.height = height;
        }

        @Override
        public void render(GuiGraphics guiGraphics, Object ingredient) {
            Matrix4f pose = guiGraphics.pose().last().pose();
            Vector4f topLeft = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F).mul(pose);
            Vector4f bottomRight = new Vector4f(width, height, 0.0F, 1.0F).mul(pose);
            int minX = (int) Math.floor(Math.min(topLeft.x(), bottomRight.x()));
            int minY = (int) Math.floor(Math.min(topLeft.y(), bottomRight.y()));
            int maxX = (int) Math.ceil(Math.max(topLeft.x(), bottomRight.x()));
            int maxY = (int) Math.ceil(Math.max(topLeft.y(), bottomRight.y()));

            guiGraphics.enableScissor(minX, minY, maxX, maxY);
            try {
                delegate.render(guiGraphics, ingredient);
            } finally {
                guiGraphics.disableScissor();
            }
        }

        @Override
        @SuppressWarnings("removal")
        public void getTooltip(ITooltipBuilder tooltip, Object ingredient, TooltipFlag tooltipFlag) {
            delegate.getTooltip(tooltip, ingredient, tooltipFlag);
        }

        @Override
        @SuppressWarnings("removal")
        public List<Component> getTooltip(Object ingredient, TooltipFlag tooltipFlag) {
            return delegate.getTooltip(ingredient, tooltipFlag);
        }

        @Override
        public int getWidth() {
            return width;
        }

        @Override
        public int getHeight() {
            return height;
        }
    }
}
