package com.loliprincessnina.sakuramemorial.compat.mekanism;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEKey;
import com.loliprincessnina.sakuramemorial.machine.DistinctGenericKeyInv;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Isolated reflection bridge enabling Mekanism Chemical Tank interaction
 * on Sakura Dreamweaver's 2x4 generic AEKey slots (when Mekanism + Applied Mekanistics are loaded).
 * All other items remain strictly non-interactive (view-only).
 */
public final class DreamweaverChemicalBridge {

    private DreamweaverChemicalBridge() {
    }

    @org.jetbrains.annotations.Nullable
    public static AEKey toAeKey(@org.jetbrains.annotations.Nullable Object chemicalStack) {
        if (chemicalStack == null || !ModList.get().isLoaded("mekanism") || !ModList.get().isLoaded("appmek")) {
            return null;
        }
        try {
            Class<?> chemStackClass = Class.forName("mekanism.api.chemical.ChemicalStack");
            if (!chemStackClass.isInstance(chemicalStack)) {
                return null;
            }
            Method chemIsEmpty = chemStackClass.getMethod("isEmpty");
            if ((boolean) chemIsEmpty.invoke(chemicalStack)) {
                return null;
            }
            Class<?> mekKeyClass = Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey");
            Method mekKeyOf = mekKeyClass.getMethod("of", chemStackClass);
            Object keyObj = mekKeyOf.invoke(null, chemicalStack);
            return keyObj instanceof AEKey aeKey ? aeKey : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static void interactWithCarriedChemicalTank(
            DistinctGenericKeyInv targetInv,
            int slot,
            boolean isOutput,
            Player player,
            AbstractContainerMenu menu,
            boolean isExtract,
            boolean isShift
    ) {
        if (!ModList.get().isLoaded("mekanism") || !ModList.get().isLoaded("appmek")) {
            return;
        }
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty() || slot < 0 || slot >= targetInv.size()) {
            return;
        }
        try {
            Class<?> capsClass = Class.forName("mekanism.common.capabilities.Capabilities");
            Field chemField = capsClass.getField("CHEMICAL");
            Object chemCapHolder = chemField.get(null);
            Method itemMethod = chemCapHolder.getClass().getMethod("item");
            Object itemCap = itemMethod.invoke(chemCapHolder);

            Method getCapMethod = ItemStack.class.getMethod("getCapability", Class.forName("net.neoforged.neoforge.capabilities.ItemCapability"));
            Object chemHandler = getCapMethod.invoke(carried, itemCap);
            if (chemHandler == null) {
                return;
            }

            Class<?> actionClass = Class.forName("mekanism.api.Action");
            Object simulate = actionClass.getField("SIMULATE").get(null);
            Object execute = actionClass.getField("EXECUTE").get(null);

            Class<?> mekKeyClass = Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey");
            Class<?> chemStackClass = Class.forName("mekanism.api.chemical.ChemicalStack");
            Method mekKeyOf = mekKeyClass.getMethod("of", chemStackClass);
            Method mekKeyGetStack = mekKeyClass.getMethod("getStack");
            Method chemIsEmpty = chemStackClass.getMethod("isEmpty");
            Method chemGetAmount = chemStackClass.getMethod("getAmount");
            Method chemCopyWithAmount = chemStackClass.getMethod("copyWithAmount", long.class);

            long transferLimit = isShift ? Long.MAX_VALUE : 1000L;

            if (!isExtract) {
                // Left-click: insert chemical from carried tank into input slot
                if (isOutput) {
                    return;
                }
                Method extractChem = chemHandler.getClass().getMethod("extractChemical", long.class, actionClass);
                Object simExtracted = extractChem.invoke(chemHandler, transferLimit, simulate);
                if (simExtracted == null || (boolean) chemIsEmpty.invoke(simExtracted)) {
                    return;
                }
                long available = (long) chemGetAmount.invoke(simExtracted);
                Object keyObj = mekKeyOf.invoke(null, simExtracted);
                if (!(keyObj instanceof AEKey aeKey) || !targetInv.isAllowedIn(slot, aeKey)) {
                    return;
                }
                long canInsert = targetInv.insert(slot, aeKey, available, Actionable.SIMULATE);
                if (canInsert <= 0L) {
                    return;
                }
                Object realExtracted = extractChem.invoke(chemHandler, canInsert, execute);
                if (realExtracted != null && !(boolean) chemIsEmpty.invoke(realExtracted)) {
                    long realAmt = (long) chemGetAmount.invoke(realExtracted);
                    targetInv.insert(slot, aeKey, realAmt, Actionable.MODULATE);
                    menu.setCarried(carried);
                }
            } else {
                // Right-click: extract chemical from slot into carried tank
                AEKey currentKey = targetInv.getKey(slot);
                long currentAmt = targetInv.getAmount(slot);
                if (currentKey == null || currentAmt <= 0L || !mekKeyClass.isInstance(currentKey)) {
                    return;
                }
                long req = Math.min(currentAmt, transferLimit);
                Object baseChemStack = mekKeyGetStack.invoke(currentKey);
                Object toInsert = chemCopyWithAmount.invoke(baseChemStack, req);

                Method insertChem = chemHandler.getClass().getMethod("insertChemical", chemStackClass, actionClass);
                Object remainder = insertChem.invoke(chemHandler, toInsert, simulate);
                long remAmt = (remainder == null || (boolean) chemIsEmpty.invoke(remainder))
                        ? 0L
                        : (long) chemGetAmount.invoke(remainder);
                long accepted = req - remAmt;
                if (accepted <= 0L) {
                    return;
                }
                long extracted = targetInv.extract(slot, currentKey, accepted, Actionable.MODULATE);
                if (extracted > 0L) {
                    Object realStack = chemCopyWithAmount.invoke(baseChemStack, extracted);
                    insertChem.invoke(chemHandler, realStack, execute);
                    menu.setCarried(carried);
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
