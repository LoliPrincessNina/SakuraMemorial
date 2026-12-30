package com.sakurarina.sakuramemorial.multiblock;

import appeng.api.behaviors.ContainerItemStrategies;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.compat.mekanism.MnemosyneChemicalHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared {@link AEKey} extraction, display-wrapping, and cross-mod enumeration helper
 * for all <b>Mnemosyne Athenaeum</b> storage units, config menus, and the Omniterminal.
 */
public final class MnemosyneKeyHelper {

    private MnemosyneKeyHelper() {
    }

    /**
     * Extracts the most appropriate {@link AEKey} from an {@link ItemStack} (including
     * AE2 {@link GenericStack} wrapped stacks, fluid containers, chemical containers, and items)
     * validated against an optional {@link MnemosyneUnitKind}.
     */
    @Nullable
    public static AEKey extractKeyFromStack(ItemStack stack, @Nullable MnemosyneUnitKind unitKind) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        MnemosyneStorageMedia requiredMedia = (unitKind != null && unitKind.getCategory() == MnemosyneUnitKind.Category.STORAGE_TIERED)
                ? unitKind.getMedia() : null;

        // 1. Wrapped GenericStack (JEI ghost drag, ME terminal wrapped fluid/chemical/custom key)
        GenericStack unwrapped = GenericStack.unwrapItemStack(stack);
        if (unwrapped != null && unwrapped.what() != null) {
            if (requiredMedia == null || requiredMedia.accepts(unwrapped.what())) {
                return unwrapped.what();
            }
            return null;
        }

        // 2. Media-specific container extraction (Water Bucket -> AEFluidKey, Chemical Tank -> MekanismKey, etc.)
        if (requiredMedia == MnemosyneStorageMedia.FLUID) {
            GenericStack fluid = ContainerItemStrategies.getContainedStack(stack, AEKeyType.fluids());
            return (fluid != null && fluid.what() != null) ? fluid.what() : null;
        }
        if (requiredMedia == MnemosyneStorageMedia.CHEMICAL) {
            for (AEKeyType type : AEKeyTypes.getAll()) {
                if (type == AEKeyType.items() || type == AEKeyType.fluids()) {
                    continue;
                }
                GenericStack contained = ContainerItemStrategies.getContainedStack(stack, type);
                if (contained != null && contained.what() != null && MnemosyneChemicalHelper.isChemicalKey(contained.what())) {
                    return contained.what();
                }
            }
            return null;
        }
        if (requiredMedia == MnemosyneStorageMedia.SPECIAL) {
            for (AEKeyType type : AEKeyTypes.getAll()) {
                if (type == AEKeyType.items() || type == AEKeyType.fluids()) {
                    continue;
                }
                GenericStack contained = ContainerItemStrategies.getContainedStack(stack, type);
                if (contained != null && contained.what() != null && requiredMedia.accepts(contained.what())) {
                    return contained.what();
                }
            }
            return null;
        }
        if (requiredMedia == MnemosyneStorageMedia.ITEM) {
            return AEItemKey.of(stack);
        }

        // 3. Unconstrained units (Bulk, Overflow, Request, Cell Workbench):
        // Check if it is an unstackable item constraint
        if (unitKind == MnemosyneUnitKind.STORAGE_UNSTACKABLE) {
            AEItemKey ik = AEItemKey.of(stack);
            return (ik != null && ik.getItem().getDefaultMaxStackSize() == 1) ? ik : null;
        }

        // Try item key directly (players can drop fluid buckets via JEI drag or right-click container toggle)
        return AEItemKey.of(stack);
    }

    /**
     * Extracts a contained non-item {@link AEKey} (fluid / chemical / custom) from a container item
     * (e.g. bucket, tank) when right-clicking a generic slot (Request / Overflow / Bulk / Pattern Processing).
     */
    @Nullable
    public static AEKey extractContainedGenericKey(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        GenericStack unwrapped = GenericStack.unwrapItemStack(stack);
        if (unwrapped != null && unwrapped.what() != null) {
            return unwrapped.what();
        }
        GenericStack fluid = ContainerItemStrategies.getContainedStack(stack, AEKeyType.fluids());
        if (fluid != null && fluid.what() != null) {
            return fluid.what();
        }
        for (AEKeyType type : AEKeyTypes.getAll()) {
            if (type == AEKeyType.items() || type == AEKeyType.fluids()) {
                continue;
            }
            GenericStack contained = ContainerItemStrategies.getContainedStack(stack, type);
            if (contained != null && contained.what() != null) {
                return contained.what();
            }
        }
        return null;
    }

    /**
     * Wraps any {@link AEKey} into an {@link ItemStack} suitable for rendering in standard slots.
     */
    public static ItemStack wrapKeyForDisplay(@Nullable AEKey key, long amount) {
        if (key == null) {
            return ItemStack.EMPTY;
        }
        if (key instanceof AEItemKey ik) {
            int cnt = (int) Math.max(1L, Math.min(amount, Integer.MAX_VALUE));
            if (amount <= 1L) {
                return ik.toStack(1);
            }
            // For counts > maxStackSize (e.g. processing patterns), wrap via GenericStack so AE2 renders exact count
            if (cnt > ik.getItem().getDefaultMaxStackSize()) {
                return GenericStack.wrapInItemStack(key, amount);
            }
            return ik.toStack(cnt);
        }
        return GenericStack.wrapInItemStack(key, Math.max(1L, amount));
    }

    public static ItemStack wrapKeyForDisplay(@Nullable AEKey key) {
        return wrapKeyForDisplay(key, 1L);
    }

    /**
     * Builds the complete catalog of all registered {@link AEKey}s for the Creative Everything Storage Unit,
     * including Items, Fluids, SakuraMemorial custom keys, Mekanism Chemicals, and AppliedFlux FE.
     */
    public static List<AEKey> collectAllEverythingKeys() {
        Set<AEKey> keys = new LinkedHashSet<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) {
                continue;
            }
            try {
                AEItemKey k = AEItemKey.of(new ItemStack(item));
                if (k != null) {
                    keys.add(k);
                }
            } catch (Throwable ignored) {
            }
        }
        for (Fluid fluid : BuiltInRegistries.FLUID) {
            if (fluid == Fluids.EMPTY || !fluid.isSource(fluid.defaultFluidState())) {
                continue;
            }
            try {
                AEFluidKey k = AEFluidKey.of(fluid);
                if (k != null) {
                    keys.add(k);
                }
            } catch (Throwable ignored) {
            }
        }
        keys.addAll(SakuraMemorialKey.all());

        // Mekanism + Applied Mekanistics chemicals (pure reflection, zero compile-time hard dep)
        if (MnemosyneChemicalHelper.isChemicalStorageAvailable()) {
            collectMekanismChemicalKeys(keys);
        }

        // AppliedFlux FE key (pure reflection)
        if (ModList.get().isLoaded("appflux")) {
            collectAppFluxKeys(keys);
        }

        return List.copyOf(keys);
    }

    private static void collectMekanismChemicalKeys(Set<AEKey> out) {
        try {
            Class<?> mekApiCls = Class.forName("mekanism.api.MekanismAPI");
            Field regField = mekApiCls.getField("CHEMICAL_REGISTRY");
            Object regObj = regField.get(null);
            if (!(regObj instanceof Registry<?> registry)) {
                return;
            }
            Class<?> chemCls = Class.forName("mekanism.api.chemical.Chemical");
            Class<?> chemStackCls = Class.forName("mekanism.api.chemical.ChemicalStack");
            Class<?> mekKeyCls = Class.forName("me.ramidzkh.mekae2.ae2.MekanismKey");
            Method ofMethod = null;
            for (Method m : mekKeyCls.getMethods()) {
                if (m.getName().equals("of") && m.getParameterCount() == 1
                        && m.getParameterTypes()[0].isAssignableFrom(chemStackCls)) {
                    ofMethod = m;
                    break;
                }
            }
            var stackCtor = chemStackCls.getConstructor(net.minecraft.core.Holder.class, long.class);
            if (ofMethod == null) {
                return;
            }
            for (var holder : registry.holders().toList()) {
                try {
                    Object chemVal = holder.value();
                    if (chemVal == null || !chemCls.isInstance(chemVal)) {
                        continue;
                    }
                    Method isEmpty = chemCls.getMethod("isEmptyType");
                    if (Boolean.TRUE.equals(isEmpty.invoke(chemVal))) {
                        continue;
                    }
                    Object chemStack = stackCtor.newInstance(holder, 1000L);
                    Object keyObj = ofMethod.invoke(null, chemStack);
                    if (keyObj instanceof AEKey aeKey) {
                        out.add(aeKey);
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
    }

    private static void collectAppFluxKeys(Set<AEKey> out) {
        try {
            Class<?> fluxKeyCls = Class.forName("com.glodblock.github.appflux.common.me.key.FluxKey");
            Class<?> energyTypeCls = Class.forName("com.glodblock.github.appflux.common.me.key.type.EnergyType");
            Object feEnum = energyTypeCls.getField("FE").get(null);
            Method ofMethod = fluxKeyCls.getMethod("of", energyTypeCls);
            Object key = ofMethod.invoke(null, feEnum);
            if (key instanceof AEKey aeKey) {
                out.add(aeKey);
            }
        } catch (Throwable ignored) {
        }
    }
}
