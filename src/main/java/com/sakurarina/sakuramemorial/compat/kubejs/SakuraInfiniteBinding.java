package com.sakurarina.sakuramemorial.compat.kubejs;

import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.item.cell.CustomInfiniteSpec;
import com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Convenience KubeJS 7.2 global binding exposed as {@code SakuraInfinite} for creating
 * multi-entry mixed Custom Infinite Storage Cells ({@code sakuramemorial:custom_infinite_cell})
 * and Mnemosyne Athenaeum Custom Infinite Units ({@code sakuramemorial:mnemosyne_athenaeum_infinite_custom}).
 * <p>
 * Example KubeJS recipe usage:
 * <pre>{@code
 * // Mixed items + fluids + Mekanism chemicals + Sakura aspects in ONE cell or ONE unit!
 * const myCell = SakuraInfinite.cell([
 *   'minecraft:diamond',
 *   'fluid:minecraft:water',
 *   'chemical:mekanism:oxygen',
 *   'sakura:weeping_rime'
 * ], 'Starlight Infinite Cell', '#66E8FF')
 *
 * const myUnit = SakuraInfinite.unit([
 *   'minecraft:nether_star',
 *   'fluid:mekanism:brine',
 *   'chemical:mekanism:fissile_fuel'
 * ], 'Endgame Pack Infinite Unit', '#FF8CE0')
 * }</pre>
 */
public final class SakuraInfiniteBinding {

    public static final SakuraInfiniteBinding INSTANCE = new SakuraInfiniteBinding();

    private static final Map<String, ItemStack> REGISTERED_CUSTOM_STACKS =
            Collections.synchronizedMap(new LinkedHashMap<>());

    private SakuraInfiniteBinding() {
    }

    public static List<ItemStack> getRegisteredCustomStacks() {
        synchronized (REGISTERED_CUSTOM_STACKS) {
            List<ItemStack> copy = new ArrayList<>(REGISTERED_CUSTOM_STACKS.size());
            for (ItemStack st : REGISTERED_CUSTOM_STACKS.values()) {
                copy.add(st.copy());
            }
            return copy;
        }
    }

    private static void rememberCustomStack(ItemStack stack, CustomInfiniteSpec spec) {
        if (stack.isEmpty() || spec.isEmpty()) {
            return;
        }
        String key = stack.getItem().toString() + "|" + spec.customTitle() + "|" + spec.ledColor() + "|" + String.join(",", spec.entries());
        REGISTERED_CUSTOM_STACKS.put(key, stack.copyWithCount(1));
    }

    public CustomInfiniteSpec spec(Object entries) {
        return spec(entries, "", -1);
    }

    public CustomInfiniteSpec spec(Object entries, @Nullable String title) {
        return spec(entries, title, -1);
    }

    public CustomInfiniteSpec spec(Object entries, @Nullable String title, @Nullable Object color) {
        List<String> list = normalizeEntries(entries);
        int rgb = CustomInfiniteSpec.parseColor(color);
        return new CustomInfiniteSpec(list, title == null ? "" : title, rgb);
    }

    public ItemStack cell(Object entries) {
        return cell(entries, "", -1);
    }

    public ItemStack cell(Object entries, @Nullable String title) {
        return cell(entries, title, -1);
    }

    public ItemStack cell(Object entries, @Nullable String title, @Nullable Object color) {
        var holder = ModItems.INFINITE_CELLS.get(SakuraInfiniteCellType.CUSTOM);
        if (holder == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(holder.get());
        CustomInfiniteSpec built = spec(entries, title, color);
        stack.set(ModDataComponents.CUSTOM_INFINITE_SPEC.get(), built);
        rememberCustomStack(stack, built);
        return stack;
    }

    public ItemStack unit(Object entries) {
        return unit(entries, "", -1);
    }

    public ItemStack unit(Object entries, @Nullable String title) {
        return unit(entries, title, -1);
    }

    public ItemStack unit(Object entries, @Nullable String title, @Nullable Object color) {
        if (!MnemosyneUnitKind.INFINITE_CUSTOM.isRegistered()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(MnemosyneUnitKind.INFINITE_CUSTOM.getBlock());
        CustomInfiniteSpec built = spec(entries, title, color);
        stack.set(ModDataComponents.CUSTOM_INFINITE_SPEC.get(), built);
        rememberCustomStack(stack, built);
        return stack;
    }

    private static List<String> normalizeEntries(@Nullable Object raw) {
        if (raw == null) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        if (raw instanceof Collection<?> col) {
            for (Object o : col) {
                if (o != null) {
                    String s = o.toString().trim();
                    if (!s.isEmpty()) out.add(s);
                }
            }
        } else if (raw instanceof Object[] arr) {
            for (Object o : arr) {
                if (o != null) {
                    String s = o.toString().trim();
                    if (!s.isEmpty()) out.add(s);
                }
            }
        } else {
            String s = raw.toString().trim();
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }
}
