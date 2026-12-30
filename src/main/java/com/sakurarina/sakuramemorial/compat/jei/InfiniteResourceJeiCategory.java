package com.sakurarina.sakuramemorial.compat.jei;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.ISaveProvider;
import appeng.core.definitions.AEItems;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.InfiniteSupplyHelper;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.compat.kubejs.SakuraInfiniteBinding;
import com.sakurarina.sakuramemorial.compat.mekanism.MnemosyneChemicalHelper;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.item.ModDataComponents;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.item.cell.CreativeSakuraMemorialCellItem;
import com.sakurarina.sakuramemorial.item.cell.CustomInfiniteSpec;
import com.sakurarina.sakuramemorial.item.cell.SakuraInfiniteCellType;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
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
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Minimal-text JEI category mapping every built-in Infinite Storage Cell, Mnemosyne Athenaeum
 * Themed Infinite Unit, Creative Everything Unit, and KubeJS Custom Infinite Cell/Unit to the
 * exact infinite resources they provide, enabling instant {@code R} (recipe) lookup on any
 * infinite resource and {@code U} (uses) lookup on any infinite cell or unit.
 */
public final class InfiniteResourceJeiCategory implements IRecipeCategory<InfiniteResourceJeiCategory.Entry> {

    public static final RecipeType<Entry> RECIPE_TYPE =
            RecipeType.create(SakuraMemorial.MOD_ID, "infinite_resources", Entry.class);

    private static final int COLS = 8;
    private static final int ROWS = 2;
    private static final int MAX_PER_PAGE = COLS * ROWS; // 16 outputs per entry

    private static final int WIDTH = 188;
    private static final int HEIGHT = 48;

    private static final int SRC_X = 7;
    private static final int SRC_Y = 16;
    private static final int GRID_X = 41;
    private static final int GRID_Y = 7;

    public enum SourceKind {
        CELL,
        CREATIVE_SAKURA_CELL,
        MNEMOSYNE_UNIT,
        EVERYTHING_UNIT,
        KJS_CUSTOM_CELL,
        KJS_CUSTOM_UNIT,
        EXTERNAL_CELL,
        ECOP_ALL_ITEMS_CELL
    }

    public record Entry(
            ResourceLocation id,
            ItemStack sourceStack,
            List<AEKey> outputs,
            SourceKind sourceKind,
            int totalResources,
            int accentColor
    ) {
    }

    private final IDrawable icon;

    public InfiniteResourceJeiCategory(IGuiHelper guiHelper) {
        ItemStack customCell = new ItemStack(ModItems.INFINITE_CELLS.get(SakuraInfiniteCellType.CUSTOM).get());
        this.icon = guiHelper.createDrawableIngredient(VanillaTypes.ITEM_STACK, customCell);
    }

    public static List<Entry> collectEntries(@Nullable Level level) {
        List<Entry> list = new ArrayList<>();

        // 1. All built-in Infinite Storage Cells (excluding empty KJS CUSTOM template)
        for (SakuraInfiniteCellType type : SakuraInfiniteCellType.values()) {
            if (type == SakuraInfiniteCellType.CUSTOM || !type.isAvailable()) {
                continue;
            }
            var holder = ModItems.INFINITE_CELLS.get(type);
            if (holder == null) {
                continue;
            }
            List<AEKey> keys = type.resolveKeys();
            if (keys.isEmpty()) {
                continue;
            }
            ItemStack cellStack = new ItemStack(holder.get());
            addChunked(list, "cell_" + type.getId(), cellStack, keys, SourceKind.CELL,
                    0xFF000000 | (type.getLedColor() & 0xFFFFFF));
        }

        // 2. All built-in Mnemosyne Athenaeum Themed Infinite Units (excluding empty KJS INFINITE_CUSTOM)
        for (MnemosyneUnitKind kind : MnemosyneUnitKind.values()) {
            if (kind.getCategory() != MnemosyneUnitKind.Category.STORAGE_INFINITE
                    || kind == MnemosyneUnitKind.INFINITE_CUSTOM
                    || !kind.isRegistered()) {
                continue;
            }
            SakuraInfiniteCellType.ThemeGroup group = kind.getInfiniteThemeGroup();
            if (group == null) {
                continue;
            }
            List<AEKey> keys = SakuraInfiniteCellType.resolveGroupKeys(group);
            if (keys.isEmpty()) {
                continue;
            }
            ItemStack unitStack = new ItemStack(kind.getBlock());
            addChunked(list, "unit_" + kind.getId(), unitStack, keys, SourceKind.MNEMOSYNE_UNIT, 0xFF7CD4FF);
        }

        // 3. Creative Sakura Memorial Storage Cell (dynamically supplies all mod AEKeys)
        List<AEKey> creativeModKeys = CreativeSakuraMemorialCellItem.collectAllModKeys();
        if (!creativeModKeys.isEmpty()) {
            addChunked(
                    list,
                    "creative_sakura_cell",
                    new ItemStack(ModItems.CREATIVE_SAKURA_MEMORIAL_CELL.get()),
                    creativeModKeys,
                    SourceKind.CREATIVE_SAKURA_CELL,
                    0xFFFF77C8
            );
        }

        // 4. Creative Everything Storage Unit (curated multi-media examples + detailed tooltip)
        if (MnemosyneUnitKind.STORAGE_EVERYTHING.isRegistered()) {
            List<AEKey> examples = new ArrayList<>();
            examples.add(AEItemKey.of(Items.DIAMOND));
            examples.add(AEItemKey.of(Items.NETHER_STAR));
            examples.add(AEItemKey.of(ModItems.SAKURA_MEMORIAL_ALLOY.get()));
            examples.add(AEItemKey.of(ModItems.MIRACLE_MATTER.get()));
            examples.add(AEItemKey.of(AEItems.SINGULARITY.asItem()));
            examples.add(AEFluidKey.of(Fluids.WATER));
            examples.add(AEFluidKey.of(Fluids.LAVA));
            examples.add(SakuraMemorialKey.SAKURA_MEMORIAL);
            if (MnemosyneChemicalHelper.isChemicalStorageAvailable()) {
                AEKey oxy = PhasorChemicalBridge.createAeKeyById(ResourceLocation.parse("mekanism:oxygen"));
                if (oxy != null) {
                    examples.add(oxy);
                }
            }
            list.add(new Entry(
                    ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "infinite_resource/unit_everything"),
                    new ItemStack(MnemosyneUnitKind.STORAGE_EVERYTHING.getBlock()),
                    List.copyOf(examples),
                    SourceKind.EVERYTHING_UNIT,
                    examples.size(),
                    0xFFFFD86E
            ));
        }

        // 5. Dynamic KubeJS Custom Infinite Cells & Units (from SakuraInfiniteBinding + loaded RecipeManager)
        collectKjsCustomEntries(level, list);

        // 6. Soft-dependency external mod infinite cells (AE2LT, Data Energistics, AE2GVT, Omnisequence,
        //    AE2TS, ExtendedAE, NeoECOAE, NeoECOPrototype)
        collectExternalModEntries(level, list);

        return list;
    }

    /**
     * Collects soft-dependency external infinite cell catalysts for JEI registration.
     */
    public static List<ItemStack> collectExternalCatalysts() {
        List<ItemStack> catalysts = new ArrayList<>();
        Set<ResourceLocation> added = new LinkedHashSet<>();

        String[] knownIds = {
                "ae2lt:mysterious_cell",
                "data_energistics:data_cell_infinity",
                "ae2_gvt:infinite_graviton_storage_cell",
                "molecularmanipulator:creative_star_signal_disk",
                "ae2ts:creative_time_cell",
                "extendedae:infinity_water_cell",
                "extendedae:infinity_cobblestone_cell",
                "extendedae:infinity_cell",
                "neoecoae:eco_infinite_item_cell",
                "neoecoae:eco_infinite_sand_cell",
                "neoecoprototype:simplify_concrete_storage_cell",
                "neoecoprototype:all_items_creative_cell"
        };
        for (String idStr : knownIds) {
            ResourceLocation rl = ResourceLocation.tryParse(idStr);
            if (rl == null || !BuiltInRegistries.ITEM.containsKey(rl)) continue;
            if (added.add(rl)) {
                catalysts.add(new ItemStack(BuiltInRegistries.ITEM.get(rl)));
            }
        }

        // Also auto-discover any additional non-KJS ExtendedAE / ECO / ECOP infinite resource cells as catalysts
        // (KJS-registered kubejs:* cells still appear as recipe entries, just not cluttering catalysts)
        Class<?> eaeInfCls = resolveClassOrNull("com.glodblock.github.extendedae.common.items.ItemInfinityCell");
        for (ResourceLocation rl : BuiltInRegistries.ITEM.keySet()) {
            if ("kubejs".equals(rl.getNamespace())) continue;
            if (added.contains(rl)) continue;
            Item item = BuiltInRegistries.ITEM.get(rl);
            if (eaeInfCls != null && eaeInfCls.isInstance(item)) {
                added.add(rl);
                catalysts.add(new ItemStack(item));
                continue;
            }
            String clsName = item.getClass().getName();
            if (!clsName.startsWith("cn.dancingsnow.neoeco")) continue;
            ItemStack st = new ItemStack(item);
            MEStorage cell = resolveExternalCellInventory(st);
            if (cell != null && InfiniteSupplyHelper.isInfiniteStorageClass(cell)) {
                added.add(rl);
                catalysts.add(st);
            }
        }

        return catalysts;
    }

    private static void collectExternalModEntries(@Nullable Level level, List<Entry> out) {
        // 6a. Direct single-stack infinite cells (Data Energistics, AE2GVT, Omnisequence, AE2TS Creative Time)
        addSimpleExternalCell(out, "data_energistics:data_cell_infinity", "ext_de_infinity", 0xFF56E0FF);
        addSimpleExternalCell(out, "ae2_gvt:infinite_graviton_storage_cell", "ext_gvt_graviton", 0xFFB87BFF);
        addSimpleExternalCell(out, "molecularmanipulator:creative_star_signal_disk", "ext_omni_star_signal", 0xFFFFB86C);
        addSimpleExternalCell(out, "ae2ts:creative_time_cell", "ext_ae2ts_time", 0xFF77F2C2);

        // 6b. AE2LT FixedInfiniteCellItem (all CellOutcome variants via reflection)
        collectAe2LtInfiniteCells(out);

        // 6c. ExtendedAE Infinity Cells (from loaded recipes + default Water/Cobblestone fallback)
        collectExtendedAeInfinityCells(level, out);

        // 6d. NeoECOAE & NeoECOPrototype infinite resource cells + ECOP All-Items Creative Cell
        collectEcoAndEcopInfiniteCells(out);
    }

    private static void addSimpleExternalCell(List<Entry> out, String itemId, String baseName, int accent) {
        ResourceLocation rl = ResourceLocation.tryParse(itemId);
        if (rl == null || !BuiltInRegistries.ITEM.containsKey(rl)) return;
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(rl));
        List<AEKey> keys = extractExternalCellKeys(stack);
        if (!keys.isEmpty()) {
            addChunked(out, baseName, stack, keys, SourceKind.EXTERNAL_CELL, accent);
        }
    }

    private static void collectAe2LtInfiniteCells(List<Entry> out) {
        ResourceLocation rl = ResourceLocation.tryParse("ae2lt:mysterious_cell");
        if (rl == null || !BuiltInRegistries.ITEM.containsKey(rl)) return;
        Item mysteriousItem = BuiltInRegistries.ITEM.get(rl);
        try {
            Class<?> itemCls = Class.forName("com.moakiee.ae2lt.item.FixedInfiniteCellItem");
            Class<?> outcomeCls = Class.forName("com.moakiee.ae2lt.item.FixedInfiniteCellItem$CellOutcome");
            Object[] outcomes = outcomeCls.getEnumConstants();
            if (outcomes == null) return;
            Method createStack = itemCls.getMethod("createDisplayedResultStack", outcomeCls);
            Method getKey = itemCls.getMethod("getEffectiveKey", ItemStack.class);
            int idx = 0;
            for (Object outcome : outcomes) {
                // Skip ADDON_REWARD (returns research_note, not an infinite cell!)
                if (outcome instanceof Enum<?> e && "ADDON_REWARD".equals(e.name())) continue;
                Object stObj = createStack.invoke(null, outcome);
                if (!(stObj instanceof ItemStack st) || st.isEmpty() || !st.is(mysteriousItem)) continue;
                Object keyObj = getKey.invoke(null, st);
                if (keyObj instanceof AEKey key) {
                    addChunked(out, "ext_ae2lt_" + (idx++), st.copyWithCount(1), List.of(key),
                            SourceKind.EXTERNAL_CELL, 0xFF66CCFF);
                }
            }
        } catch (Throwable ignored) {
        }
    }

    @Nullable
    private static Class<?> resolveClassOrNull(String className) {
        try {
            return Class.forName(className);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void collectExtendedAeInfinityCells(@Nullable Level level, List<Entry> out) {
        Set<ResourceLocation> seenItems = new LinkedHashSet<>();
        int idx = 0;

        // 1. ExtendedAE 1.21.1 ItemInfinityCell items (built-in infinity_water_cell,
        //    infinity_cobblestone_cell, plus any KubeJS-created ItemInfinityCell items)
        Class<?> eaeInfCls = resolveClassOrNull("com.glodblock.github.extendedae.common.items.ItemInfinityCell");
        if (eaeInfCls != null) {
            Method getRecord = null;
            try {
                getRecord = eaeInfCls.getMethod("getRecord");
            } catch (Throwable ignored) {
            }
            for (ResourceLocation rl : BuiltInRegistries.ITEM.keySet()) {
                Item item = BuiltInRegistries.ITEM.get(rl);
                if (!eaeInfCls.isInstance(item)) continue;
                ItemStack stack = new ItemStack(item);
                List<AEKey> keys = List.of();
                if (getRecord != null) {
                    try {
                        Object rec = getRecord.invoke(item);
                        if (rec instanceof AEKey key) {
                            keys = List.of(key);
                        }
                    } catch (Throwable ignored) {
                    }
                }
                if (keys.isEmpty()) {
                    keys = extractExternalCellKeys(stack);
                }
                if (!keys.isEmpty() && seenItems.add(rl)) {
                    addChunked(out, "ext_eae_" + (idx++), stack, keys,
                            SourceKind.EXTERNAL_CELL, 0xFF70D6FF);
                }
            }
        }

        // 2. Fallback for single-ID extendedae:infinity_cell variants (if present in recipes)
        ResourceLocation singleRl = ResourceLocation.tryParse("extendedae:infinity_cell");
        if (singleRl != null && BuiltInRegistries.ITEM.containsKey(singleRl) && level != null) {
            Item infItem = BuiltInRegistries.ITEM.get(singleRl);
            Set<AEKey> seenKeys = new LinkedHashSet<>();
            for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
                try {
                    ItemStack res = holder.value().getResultItem(level.registryAccess());
                    if (res.isEmpty() || !res.is(infItem)) continue;
                    List<AEKey> keys = extractExternalCellKeys(res);
                    if (keys.isEmpty()) continue;
                    if (seenKeys.add(keys.get(0))) {
                        addChunked(out, "ext_eae_" + (idx++), res.copyWithCount(1), keys,
                                SourceKind.EXTERNAL_CELL, 0xFF70D6FF);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static void collectEcoAndEcopInfiniteCells(List<Entry> out) {
        ResourceLocation allItemsRl = ResourceLocation.tryParse("neoecoprototype:all_items_creative_cell");
        if (allItemsRl != null && BuiltInRegistries.ITEM.containsKey(allItemsRl)) {
            ItemStack allStack = new ItemStack(BuiltInRegistries.ITEM.get(allItemsRl));
            List<AEKey> examples = new ArrayList<>();
            // Pick curated showcase examples from neoecoae and neoecoprototype namespaces
            for (ResourceLocation rl : BuiltInRegistries.ITEM.keySet()) {
                if (examples.size() >= 16) break;
                String ns = rl.getNamespace();
                if (!"neoecoae".equals(ns) && !"neoecoprototype".equals(ns)) continue;
                if (rl.equals(allItemsRl)) continue;
                Item item = BuiltInRegistries.ITEM.get(rl);
                if (item != Items.AIR) {
                    examples.add(AEItemKey.of(item));
                }
            }
            if (!examples.isEmpty()) {
                out.add(new Entry(
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "infinite_resource/ext_ecop_all_items"),
                        allStack,
                        List.copyOf(examples),
                        SourceKind.ECOP_ALL_ITEMS_CELL,
                        examples.size(),
                        0xFFFFD86E
                ));
            }
        }

        int idx = 0;
        for (ResourceLocation rl : BuiltInRegistries.ITEM.keySet()) {
            if (rl.equals(allItemsRl)) continue;
            Item item = BuiltInRegistries.ITEM.get(rl);
            String clsName = item.getClass().getName();
            // Scan all namespaces (including kubejs:*) for ECO/ECOP infinite resource & supply cells
            if (!clsName.startsWith("cn.dancingsnow.neoeco")) continue;
            ItemStack st = new ItemStack(item);
            MEStorage cell = resolveExternalCellInventory(st);
            if (cell == null || !InfiniteSupplyHelper.isInfiniteStorageClass(cell)) continue;
            List<AEKey> keys = extractKeysFromStorage(cell);
            if (!keys.isEmpty()) {
                addChunked(out, "ext_eco_" + (idx++), st, keys, SourceKind.EXTERNAL_CELL, 0xFF6EE7B7);
            }
        }
    }

    private static @Nullable MEStorage resolveExternalCellInventory(ItemStack stack) {
        if (stack.isEmpty()) return null;
        try {
            MEStorage cell = StorageCells.getCellInventory(stack, null);
            if (cell != null) return cell;
        } catch (Throwable ignored) {
        }
        try {
            Class<?> ecoCells = Class.forName("cn.dancingsnow.neoecoae.api.storage.ECOStorageCells");
            Method getInv = ecoCells.getMethod("getCellInventory", ItemStack.class, ISaveProvider.class);
            Object res = getInv.invoke(null, stack, null);
            if (res instanceof MEStorage storage) {
                return storage;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static List<AEKey> extractExternalCellKeys(ItemStack stack) {
        MEStorage cell = resolveExternalCellInventory(stack);
        return cell == null ? List.of() : extractKeysFromStorage(cell);
    }

    private static List<AEKey> extractKeysFromStorage(MEStorage storage) {
        KeyCounter kc = new KeyCounter();
        try {
            storage.getAvailableStacks(kc);
        } catch (Throwable ignored) {
            return List.of();
        }
        List<AEKey> keys = new ArrayList<>();
        for (Object2LongMap.Entry<AEKey> e : kc) {
            if (e.getLongValue() > 0L) {
                keys.add(e.getKey());
            }
        }
        return keys;
    }

    private static void collectKjsCustomEntries(@Nullable Level level, List<Entry> out) {
        Item customCellItem = ModItems.INFINITE_CELLS.get(SakuraInfiniteCellType.CUSTOM).get();
        Item customUnitItem = MnemosyneUnitKind.INFINITE_CUSTOM.isRegistered()
                ? MnemosyneUnitKind.INFINITE_CUSTOM.getBlock().asItem()
                : Items.AIR;

        List<ItemStack> candidates = new ArrayList<>(SakuraInfiniteBinding.getRegisteredCustomStacks());
        if (level != null) {
            for (RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
                try {
                    ItemStack res = holder.value().getResultItem(level.registryAccess());
                    if (!res.isEmpty() && (res.is(customCellItem) || (customUnitItem != Items.AIR && res.is(customUnitItem)))) {
                        candidates.add(res.copyWithCount(1));
                    }
                } catch (Throwable ignored) {
                }
            }
        }

        Set<String> seen = new LinkedHashSet<>();
        int idx = 0;
        for (ItemStack st : candidates) {
            if (st.isEmpty()) continue;
            CustomInfiniteSpec spec = st.get(ModDataComponents.CUSTOM_INFINITE_SPEC.get());
            if (spec == null || spec.isEmpty()) continue;

            boolean isUnit = (customUnitItem != Items.AIR && st.is(customUnitItem));
            String dedupKey = (isUnit ? "u:" : "c:") + spec.customTitle() + "|" + spec.ledColor() + "|" + String.join(",", spec.entries());
            if (!seen.add(dedupKey)) continue;

            List<AEKey> keys = spec.resolveKeys();
            if (keys.isEmpty()) continue;

            addChunked(
                    out,
                    (isUnit ? "kjs_unit_" : "kjs_cell_") + (idx++),
                    st.copyWithCount(1),
                    keys,
                    isUnit ? SourceKind.KJS_CUSTOM_UNIT : SourceKind.KJS_CUSTOM_CELL,
                    0xFF000000 | spec.effectiveLedColor()
            );
        }
    }

    private static void addChunked(
            List<Entry> out,
            String baseName,
            ItemStack source,
            List<AEKey> keys,
            SourceKind kind,
            int accent
    ) {
        int total = keys.size();
        int page = 0;
        for (int start = 0; start < total; start += MAX_PER_PAGE) {
            int end = Math.min(total, start + MAX_PER_PAGE);
            List<AEKey> slice = keys.subList(start, end);
            String suffix = page == 0 ? "" : ("_p" + (page + 1));
            out.add(new Entry(
                    ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "infinite_resource/" + baseName + suffix),
                    source,
                    slice,
                    kind,
                    total,
                    accent
            ));
            page++;
        }
    }

    @Override
    public RecipeType<Entry> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("gui.sakuramemorial.jei.infinite_resources");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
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
    public ResourceLocation getRegistryName(Entry recipe) {
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Entry recipe, IFocusGroup focuses) {
        // Source infinite cell / Mnemosyne infinite unit (INPUT so pressing U shows all outputs)
        builder.addSlot(RecipeIngredientRole.INPUT, SRC_X, SRC_Y)
                .addItemStack(recipe.sourceStack());

        List<AEKey> outputs = recipe.outputs();
        int count = outputs.size();
        int yOffset = count <= COLS ? 9 : 0;

        // Everything Unit & ECOP All-Items Creative Cell show showcase examples as RENDER_ONLY
        // so pressing R on normal items doesn't clutter with Creative-only omnipotent cells
        RecipeIngredientRole outRole = (recipe.sourceKind() == SourceKind.EVERYTHING_UNIT
                || recipe.sourceKind() == SourceKind.ECOP_ALL_ITEMS_CELL)
                ? RecipeIngredientRole.RENDER_ONLY
                : RecipeIngredientRole.OUTPUT;

        for (int i = 0; i < count; i++) {
            AEKey key = outputs.get(i);
            int col = i % COLS;
            int row = i / COLS;
            int sx = GRID_X + col * 18;
            int sy = GRID_Y + yOffset + row * 18;
            addAeKeySlot(builder, outRole, key, sx, sy);
        }
    }

    private static void addAeKeySlot(IRecipeLayoutBuilder builder, RecipeIngredientRole role, AEKey key, int x, int y) {
        if (key instanceof AEItemKey itemKey) {
            builder.addSlot(role, x, y)
                    .addItemStack(itemKey.toStack(1));
        } else if (key instanceof AEFluidKey fluidKey) {
            builder.addSlot(role, x, y)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, new FluidStack(fluidKey.getFluid(), 1000))
                    .setFluidRenderer(1000, false, 16, 16);
        } else if (key instanceof SakuraMemorialKey smKey) {
            builder.addSlot(role, x, y)
                    .addIngredient(SakuraMemorialKeyJeiIngredients.TYPE,
                            SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack.of(smKey, 1L));
        } else {
            SakuraMemorialKeyJeiIngredients.tryAddExternalGenericKeySlot(
                    builder, role, x, y, new GenericStack(key, 1000L));
        }
    }

    @Override
    public void draw(Entry recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics g, double mouseX, double mouseY) {
        g.fill(0, 0, WIDTH, HEIGHT, 0xFF3E3354);
        g.fillGradient(1, 1, WIDTH - 1, HEIGHT - 1, 0xFF211B30, 0xFF171324);

        // Source slot recess
        drawSlotBox(g, SRC_X - 1, SRC_Y - 1, recipe.accentColor());

        // Minimalist arrow + ∞ symbol (plus tiny ALL badge for Everything Unit)
        g.fill(27, 24, 36, 25, recipe.accentColor());
        g.fill(34, 22, 36, 27, recipe.accentColor());
        g.fill(36, 23, 38, 26, recipe.accentColor());
        Font font = Minecraft.getInstance().font;
        g.drawString(font, "∞", 29, 13, recipe.accentColor(), true);
        if (recipe.sourceKind() == SourceKind.EVERYTHING_UNIT) {
            g.pose().pushPose();
            g.pose().translate(26.5F, 28.0F, 0.0F);
            g.pose().scale(0.60F, 0.60F, 1.0F);
            g.drawString(font, Component.translatable("gui.sakuramemorial.jei.infinite.badge_all").getString(),
                    0, 0, 0xFFFFE588, true);
            g.pose().popPose();
        } else if (recipe.sourceKind() == SourceKind.ECOP_ALL_ITEMS_CELL) {
            g.pose().pushPose();
            g.pose().translate(26.5F, 28.0F, 0.0F);
            g.pose().scale(0.60F, 0.60F, 1.0F);
            g.drawString(font, "ECO", 0, 0, 0xFF7CF5C0, true);
            g.pose().popPose();
        }

        // Output slot recesses
        int count = recipe.outputs().size();
        int yOffset = count <= COLS ? 9 : 0;
        for (int i = 0; i < count; i++) {
            int col = i % COLS;
            int row = i / COLS;
            drawSlotBox(g, GRID_X + col * 18 - 1, GRID_Y + yOffset + row * 18 - 1, 0xFF5D4E7A);
        }
    }

    private static void drawSlotBox(GuiGraphics g, int x, int y, int border) {
        g.fill(x, y, x + 18, y + 18, border);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF120E1D);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, Entry recipe, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY) {
        if (mouseX >= 24 && mouseX <= 39 && mouseY >= 8 && mouseY <= HEIGHT - 8) {
            tooltip.add(recipe.sourceStack().getHoverName().copy().withStyle(ChatFormatting.AQUA));
            switch (recipe.sourceKind()) {
                case CREATIVE_SAKURA_CELL -> {
                    tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.creative_sakura_tip1",
                            recipe.totalResources()).withStyle(ChatFormatting.LIGHT_PURPLE));
                    tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.creative_sakura_tip2")
                            .withStyle(ChatFormatting.GRAY));
                }
                case EVERYTHING_UNIT -> {
                    tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.everything_tip1")
                            .withStyle(ChatFormatting.GOLD));
                    tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.everything_tip2")
                            .withStyle(ChatFormatting.GRAY));
                    tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.everything_examples")
                            .withStyle(ChatFormatting.YELLOW));
                }
                case ECOP_ALL_ITEMS_CELL -> {
                    tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.ecop_all_tip1")
                            .withStyle(ChatFormatting.GOLD));
                    tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.ecop_all_tip2")
                            .withStyle(ChatFormatting.GRAY));
                    tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.ecop_all_examples")
                            .withStyle(ChatFormatting.YELLOW));
                }
                case EXTERNAL_CELL -> tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.external_cell_tip",
                        recipe.totalResources()).withStyle(ChatFormatting.AQUA));
                case KJS_CUSTOM_CELL -> tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.kjs_cell_tip",
                        recipe.totalResources()).withStyle(ChatFormatting.LIGHT_PURPLE));
                case KJS_CUSTOM_UNIT -> tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.kjs_unit_tip",
                        recipe.totalResources()).withStyle(ChatFormatting.LIGHT_PURPLE));
                case MNEMOSYNE_UNIT -> tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.unit_tip",
                        recipe.totalResources()).withStyle(ChatFormatting.GRAY));
                default -> tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.cell_tip",
                        recipe.totalResources()).withStyle(ChatFormatting.GRAY));
            }
            tooltip.add(Component.translatable("gui.sakuramemorial.jei.infinite_resources.zero_ae")
                    .withStyle(ChatFormatting.GREEN));
        }
    }
}
