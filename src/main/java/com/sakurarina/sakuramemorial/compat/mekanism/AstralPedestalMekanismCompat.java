package com.sakurarina.sakuramemorial.compat.mekanism;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.ItemCapability;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

/**
 * Isolated soft-compatibility helper for resolving Mekanism chemical visuals
 * ({@code chemical.getIcon()} and {@code chemical.getTint()}) from chemical container items
 * placed on the Astral Pedestal, via {@code Capabilities.CHEMICAL.item()}.
 * <p>
 * Has zero compile-time dependency on Mekanism and must only be invoked after checking
 * {@code ModList.get().isLoaded("mekanism")}.
 */
public final class AstralPedestalMekanismCompat {

    public record ChemicalVisual(ResourceLocation icon, int tint) {
    }

    private static volatile boolean initialized = false;
    private static volatile boolean available = false;

    @Nullable
    private static ItemCapability<Object, @Nullable Void> itemChemicalCapability;
    @Nullable
    private static Method getChemicalTanksMethod;
    @Nullable
    private static Method getChemicalInTankMethod;
    @Nullable
    private static Method isEmptyMethod;
    @Nullable
    private static Method getChemicalMethod;
    @Nullable
    private static Method getIconMethod;
    @Nullable
    private static Method getTintMethod;
    @Nullable
    private static Method getColorRepMethod;

    private AstralPedestalMekanismCompat() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static synchronized void ensureInitialized() {
        if (initialized) {
            return;
        }
        initialized = true;
        try {
            Class<?> chemStackCls = Class.forName("mekanism.api.chemical.ChemicalStack");
            Class<?> iChemHandlerCls = Class.forName("mekanism.api.chemical.IChemicalHandler");
            Class<?> chemicalCls = Class.forName("mekanism.api.chemical.Chemical");

            ItemCapability<Object, @Nullable Void> cap = null;
            try {
                // First try Mekanism's Capabilities.CHEMICAL.item() directly
                Class<?> mekCapsCls = Class.forName("mekanism.common.capabilities.Capabilities");
                Object chemCapObj = mekCapsCls.getField("CHEMICAL").get(null);
                Object itemCapObj = chemCapObj.getClass().getMethod("item").invoke(chemCapObj);
                if (itemCapObj instanceof ItemCapability<?, ?> ic) {
                    cap = (ItemCapability<Object, @Nullable Void>) ic;
                }
            } catch (Throwable ignored) {
            }
            if (cap == null) {
                cap = (ItemCapability<Object, @Nullable Void>) ItemCapability.createVoid(
                        ResourceLocation.fromNamespaceAndPath("mekanism", "chemical_handler"),
                        (Class) iChemHandlerCls
                );
            }

            itemChemicalCapability = cap;
            getChemicalTanksMethod = iChemHandlerCls.getMethod("getChemicalTanks");
            getChemicalInTankMethod = iChemHandlerCls.getMethod("getChemicalInTank", int.class);
            isEmptyMethod = chemStackCls.getMethod("isEmpty");
            getChemicalMethod = chemStackCls.getMethod("getChemical");
            getIconMethod = chemicalCls.getMethod("getIcon");
            getTintMethod = chemicalCls.getMethod("getTint");
            try {
                getColorRepMethod = chemStackCls.getMethod("getChemicalColorRepresentation");
            } catch (Throwable ignored) {
            }
            available = true;
        } catch (Throwable ignored) {
            available = false;
        }
    }

    @Nullable
    public static ChemicalVisual resolveContainedChemical(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        ensureInitialized();
        if (!available || itemChemicalCapability == null) {
            return null;
        }
        try {
            Object handler = stack.getCapability(itemChemicalCapability);
            if (handler == null) {
                return null;
            }
            int tanks = ((Number) getChemicalTanksMethod.invoke(handler)).intValue();
            for (int i = 0; i < tanks; i++) {
                Object chemStack = getChemicalInTankMethod.invoke(handler, i);
                if (chemStack == null || Boolean.TRUE.equals(isEmptyMethod.invoke(chemStack))) {
                    continue;
                }
                Object chemical = getChemicalMethod.invoke(chemStack);
                if (chemical == null) {
                    continue;
                }
                Object iconObj = getIconMethod.invoke(chemical);
                if (!(iconObj instanceof ResourceLocation icon)) {
                    continue;
                }
                int tint = 0xFFFFFF;
                try {
                    Object tintObj = getTintMethod.invoke(chemical);
                    if (tintObj instanceof Number n) {
                        tint = n.intValue();
                    }
                } catch (Throwable ignored) {
                    if (getColorRepMethod != null) {
                        Object colObj = getColorRepMethod.invoke(chemStack);
                        if (colObj instanceof Number n) {
                            tint = n.intValue();
                        }
                    }
                }
                return new ChemicalVisual(icon, tint);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
