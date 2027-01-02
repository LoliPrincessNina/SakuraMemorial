package com.sakurarina.sakuramemorial.compat.jei;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.client.render.MultiblockPreviewSceneRenderer;
import com.sakurarina.sakuramemorial.compat.apothic.ApothicEnchantingBridge;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireBlueprint;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireCellTier;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireUnitKind;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneAthenaeumBlueprint;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneStorageMedia;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneStorageTier;
import com.sakurarina.sakuramemorial.multiblock.MnemosyneUnitKind;
import com.sakurarina.sakuramemorial.multiblock.MultiblockBlueprint;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonBlueprint;
import com.sakurarina.sakuramemorial.multiblock.PermafrostPantheonUnitKind;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SakuraWonderlandUnitKind;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereBlueprint;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereTier;
import com.sakurarina.sakuramemorial.multiblock.SomniumPlanisphereUnitKind;
import com.mojang.blaze3d.platform.InputConstants;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
import mezz.jei.api.gui.inputs.IJeiInputHandler;
import mezz.jei.api.gui.inputs.IJeiUserInput;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Interactive JEI category ({@code sakuramemorial:multiblocks}) displaying exact bill-of-materials
 * for all 4 Sakura Memorial multiblocks.
 * <ul>
 *   <li>Defaults to each multiblock's minimum formable configuration (optional units = 0, filled with Blank Units / Casing).</li>
 *   <li>Provides clickable tier &amp; unit-count chips that immediately refresh JEI slots so fake-craft ordering
 *       and AE2 pattern encoding always match the selected layout.</li>
 *   <li>Outputs a named {@code minecraft:written_book} summarizing the dimensions, configuration, and exact material list.</li>
 *   <li>Catalyst: {@link ModItems#DREAMWAND}.</li>
 * </ul>
 */
public final class MultiblocksJeiCategory implements IRecipeCategory<MultiblocksJeiCategory.Entry> {

    public static final RecipeType<Entry> RECIPE_TYPE =
            RecipeType.create(SakuraMemorial.MOD_ID, "multiblocks", Entry.class);

    private static final int WIDTH = 284;
    private static final int HEIGHT = 180;
    private static final int GRID_X = 29;
    private static final int GRID_Y = 87;
    private static final int GRID_COLS = 9;
    private static final int GRID_ROWS = 4;
    private static final int MAX_INPUT_SLOTS = GRID_COLS * GRID_ROWS; // 36
    private static final int OUT_X = 230;
    private static final int OUT_Y = 114;
    private static final int VP_X = 5;
    private static final int VP_Y = 21;
    private static final int VP_W = WIDTH - 10; // 274
    private static final int VP_H = 135;

    public enum Kind {
        ASTRAL_CONVERGENCE_SPIRE("astral_convergence_spire", "jei.sakuramemorial.multiblocks.name.spire",
                "47×80×47", 0xFF624252, 0xFF1B1528, 0xFFFF98D6, 0xFFFF96C8),
        PERMAFROST_PANTHEON("permafrost_pantheon", "jei.sakuramemorial.multiblocks.name.pantheon",
                "47×46×47", 0xFF33557A, 0xFF0E1D33, 0xFF78E4FF, 0xFF7CEBFF),
        SOMNIUM_PLANISPHERE("somnium_planisphere", "jei.sakuramemorial.multiblocks.name.planisphere",
                "47×44×47", 0xFF5D4682, 0xFF16132B, 0xFFFFE066, 0xFFD8A8FF),
        SAKURA_WONDERLAND("sakura_wonderland", "jei.sakuramemorial.multiblocks.name.wonderland",
                "47×48×47", 0xFF824A68, 0xFF231320, 0xFFFFB2DC, 0xFFFFB7DE),
        MNEMOSYNE_ATHENAEUM("mnemosyne_athenaeum", "jei.sakuramemorial.multiblocks.name.mnemosyne",
                "47×64×47", 0xFF46628F, 0xFF141E2E, 0xFF7CEBFF, 0xFF88DCFF);

        final String id;
        final String nameKey;
        final String dims;
        final int border;
        final int bg;
        final int accent;
        final int textRgb;

        Kind(String id, String nameKey, String dims, int border, int bg, int accent, int textRgb) {
            this.id = id;
            this.nameKey = nameKey;
            this.dims = dims;
            this.border = border;
            this.bg = bg;
            this.accent = accent;
            this.textRgb = textRgb & 0x00FFFFFF;
        }
    }

    public static final class Entry {
        private final Kind kind;

        // Shared tier indices (0 = NONE, 1..7 = Sakura..Genesis)
        // Spire: AE (1..7), FE (0..7)
        int spireAeTier = 1;
        int spireAeCount = 1;
        int spireFeTier = 0;
        int spireFeCount = 0;
        int spireCoolant = 1;
        int spireSolid = 0;
        int spireFluid = 0;
        int spireChem = 0;
        int spireDownload = 0;
        int spireUpload = 0;

        // Pantheon
        int pantheonSpeed = 0;
        int pantheonParallel = 0;
        int pantheonThread = 0;
        boolean pantheonItemIn = false;
        boolean pantheonItemOut = false;
        boolean pantheonFluidIn = false;
        boolean pantheonFluidOut = false;
        int pantheonPattern = 0;
        int pantheonModule = 0;
        int pantheonCatalyst = 0;

        // Planisphere
        int planisphereStorageTier = 0;
        int planisphereStorageCount = 0;
        int planisphereParallel = 0;
        boolean planisphereThread = false;

        // Wonderland
        int wonderlandSpeed = 0;
        int wonderlandParallel = 0;
        int wonderlandThread = 0;
        boolean wonderlandUpload = false;
        int wonderlandPattern = 0;

        // Mnemosyne Athenaeum
        // storageType: 0=None, 1=Item, 2=Fluid, 3=Chemical, 4=Special, 5=Unstackable, 6=Bulk, 7=Overflow, 8=Omniverse
        int mnemosyneStorageType = 0;
        int mnemosyneStorageTier = 1; // 1..7 for tiered types (1..4)
        int mnemosyneStorageCount = 0;
        int mnemosyneRequest = 0;
        int mnemosyneQuantum = 0;
        int mnemosyneChannel = 0;
        int mnemosyneCabin = 0;
        boolean mnemosyneAnchor = false;
        boolean mnemosyneApothic = false;

        // Interactive 3D multiblock preview state (preserved across JEI tab browsing)
        boolean preview3d = false;
        final MultiblockPreviewSceneRenderer.CameraState camera = new MultiblockPreviewSceneRenderer.CameraState();

        public Entry(Kind kind) {
            this.kind = kind;
            resetToMinimum();
        }

        public Kind kind() {
            return kind;
        }

        public void resetToMinimum() {
            switch (kind) {
                case ASTRAL_CONVERGENCE_SPIRE -> {
                    spireAeTier = 1;
                    spireAeCount = 1;
                    spireFeTier = 0;
                    spireFeCount = 0;
                    spireCoolant = 1;
                    spireSolid = 0;
                    spireFluid = 0;
                    spireChem = 0;
                    spireDownload = 0;
                    spireUpload = 0;
                }
                case PERMAFROST_PANTHEON -> {
                    pantheonSpeed = 0;
                    pantheonParallel = 0;
                    pantheonThread = 0;
                    pantheonItemIn = false;
                    pantheonItemOut = false;
                    pantheonFluidIn = false;
                    pantheonFluidOut = false;
                    pantheonPattern = 0;
                    pantheonModule = 0;
                    pantheonCatalyst = 0;
                }
                case SOMNIUM_PLANISPHERE -> {
                    planisphereStorageTier = 0;
                    planisphereStorageCount = 0;
                    planisphereParallel = 0;
                    planisphereThread = false;
                }
                case SAKURA_WONDERLAND -> {
                    wonderlandSpeed = 0;
                    wonderlandParallel = 0;
                    wonderlandThread = 0;
                    wonderlandUpload = false;
                    wonderlandPattern = 0;
                }
                case MNEMOSYNE_ATHENAEUM -> {
                    mnemosyneStorageType = 0;
                    mnemosyneStorageTier = 1;
                    mnemosyneStorageCount = 0;
                    mnemosyneRequest = 0;
                    mnemosyneQuantum = 0;
                    mnemosyneChannel = 0;
                    mnemosyneCabin = 0;
                    mnemosyneAnchor = false;
                    mnemosyneApothic = false;
                }
            }
        }
    }

    private record BlueprintCounts(
            Map<Item, Integer> fixedItems,
            Map<String, Integer> roleCounts
    ) {
        int role(String r) {
            return roleCounts.getOrDefault(r, 0);
        }
    }

    private record ChipButton(
            int x, int y, int w, int h,
            String label,
            int accent,
            boolean active,
            boolean interactive,
            boolean refreshLayout,
            List<Component> tooltip,
            @Nullable ClickAction action
    ) {
        boolean hit(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    @FunctionalInterface
    private interface ClickAction {
        boolean onClick(int mouseButton, boolean shift);
    }

    private static final List<Entry> ENTRIES = List.of(
            new Entry(Kind.ASTRAL_CONVERGENCE_SPIRE),
            new Entry(Kind.PERMAFROST_PANTHEON),
            new Entry(Kind.SOMNIUM_PLANISPHERE),
            new Entry(Kind.SAKURA_WONDERLAND),
            new Entry(Kind.MNEMOSYNE_ATHENAEUM)
    );

    private static final Map<Kind, BlueprintCounts> BASE_CACHE = new EnumMap<>(Kind.class);

    private final IDrawable icon;
    private final Supplier<@Nullable IJeiRuntime> runtimeSupplier;

    public MultiblocksJeiCategory(IGuiHelper guiHelper, Supplier<@Nullable IJeiRuntime> runtimeSupplier) {
        this.icon = guiHelper.createDrawableIngredient(
                VanillaTypes.ITEM_STACK,
                new ItemStack(ModItems.DREAMWAND.get())
        );
        this.runtimeSupplier = runtimeSupplier;
    }

    public static List<Entry> collectEntries() {
        return ENTRIES;
    }

    @Override
    public RecipeType<Entry> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.sakuramemorial.multiblocks");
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
    public @Nullable ResourceLocation getRegistryName(Entry recipe) {
        return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "multiblocks/" + recipe.kind().id);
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
                String txt = count < 10_000
                        ? Integer.toString(count)
                        : AstralSpireEnergyFormat.format(BigInteger.valueOf(count));
                Font font = Minecraft.getInstance().font;
                float sc = txt.length() >= 5 ? 0.50F : (txt.length() >= 4 ? 0.58F : 0.68F);
                int tw = Math.round(font.width(txt) * sc);
                int dx = 16 - tw;
                int dy = 16 - Math.round(8 * sc);
                g.pose().pushPose();
                g.pose().translate(dx, dy, 200.0F);
                g.pose().scale(sc, sc, 1.0F);
                g.drawString(font, txt, 0, 0, 0xFFFFFFFF, true);
                g.pose().popPose();
            }
        }

        @Override
        public void getTooltip(
                ITooltipBuilder tooltip,
                ItemStack stack,
                Item.TooltipContext tooltipContext,
                @Nullable Player player,
                TooltipFlag flag
        ) {
            tooltip.addAll(stack.getTooltipLines(tooltipContext, player, flag));
        }

        @Override
        public List<Component> getTooltip(
                ItemStack stack,
                Item.TooltipContext tooltipContext,
                @Nullable Player player,
                TooltipFlag flag
        ) {
            return stack.getTooltipLines(tooltipContext, player, flag);
        }

        @Override
        @SuppressWarnings({"all", "removal"})
        public List<Component> getTooltip(ItemStack stack, TooltipFlag flag) {
            Minecraft mc = Minecraft.getInstance();
            return stack.getTooltipLines(Item.TooltipContext.of(mc.level), mc.player, flag);
        }
    };

    // ==================== Blueprint Base Counts (Live, Zero Hardcoding) ====================

    private static BlueprintCounts getBaseCounts(Kind kind) {
        return BASE_CACHE.computeIfAbsent(kind, MultiblocksJeiCategory::scanBlueprint);
    }

    private static BlueprintCounts scanBlueprint(Kind kind) {
        MultiblockBlueprint bp = switch (kind) {
            case ASTRAL_CONVERGENCE_SPIRE -> AstralSpireBlueprint.get();
            case PERMAFROST_PANTHEON -> PermafrostPantheonBlueprint.get();
            case SOMNIUM_PLANISPHERE -> SomniumPlanisphereBlueprint.get();
            case SAKURA_WONDERLAND -> SakuraWonderlandBlueprint.get();
            case MNEMOSYNE_ATHENAEUM -> MnemosyneAthenaeumBlueprint.get();
        };

        Map<Item, Integer> fixed = new LinkedHashMap<>();
        Map<String, Integer> roles = new LinkedHashMap<>();
        for (MultiblockBlueprint.Entry e : bp.getEntries()) {
            String role = e.role();
            if (isAirRole(role)) {
                continue;
            }
            if (isDynamicUnitRole(kind, role)) {
                roles.merge(role, 1, Integer::sum);
                continue;
            }
            Block blk = e.matcher().canonicalState().getBlock();
            Item item = blk.asItem();
            if (item != Items.AIR) {
                fixed.merge(item, 1, Integer::sum);
            }
        }
        return new BlueprintCounts(fixed, roles);
    }

    private static boolean isAirRole(String role) {
        return AstralSpireBlueprint.ROLE_CORE_AIR.equals(role)
                || PermafrostPantheonBlueprint.ROLE_VFX_AIR.equals(role)
                || SomniumPlanisphereBlueprint.ROLE_VFX_AIR.equals(role)
                || SakuraWonderlandBlueprint.ROLE_VFX_AIR.equals(role);
    }

    private static boolean isDynamicUnitRole(Kind kind, String role) {
        return switch (kind) {
            case ASTRAL_CONVERGENCE_SPIRE -> AstralSpireBlueprint.ROLE_CORE_FUNC.equals(role)
                    || AstralSpireBlueprint.ROLE_BACK_CELL.equals(role)
                    || AstralSpireBlueprint.ROLE_BACK_COOLANT.equals(role)
                    || AstralSpireBlueprint.ROLE_SIDE_WALL.equals(role);
            case PERMAFROST_PANTHEON -> PermafrostPantheonBlueprint.ROLE_SHRINE_WALL.equals(role)
                    || PermafrostPantheonBlueprint.ROLE_PERF_SLOT.equals(role)
                    || PermafrostPantheonBlueprint.ROLE_ADDON_PERF_SLOT.equals(role)
                    || PermafrostPantheonBlueprint.ROLE_FLUID_INPUT_SLOT.equals(role)
                    || PermafrostPantheonBlueprint.ROLE_ITEM_INPUT_SLOT.equals(role)
                    || PermafrostPantheonBlueprint.ROLE_ITEM_OUTPUT_SLOT.equals(role)
                    || PermafrostPantheonBlueprint.ROLE_FLUID_OUTPUT_SLOT.equals(role);
            case SOMNIUM_PLANISPHERE -> SomniumPlanisphereBlueprint.ROLE_STORAGE_SLOT.equals(role)
                    || SomniumPlanisphereBlueprint.ROLE_CORE_UNIT_SLOT.equals(role);
            case SAKURA_WONDERLAND -> SakuraWonderlandBlueprint.ROLE_FUNC_SLOT.equals(role)
                    || SakuraWonderlandBlueprint.ROLE_PATTERN_SLOT.equals(role);
            case MNEMOSYNE_ATHENAEUM -> MnemosyneAthenaeumBlueprint.ROLE_CENTRAL_HALL_SLOT.equals(role)
                    || MnemosyneAthenaeumBlueprint.ROLE_APOTHIC_SLOT.equals(role)
                    || MnemosyneAthenaeumBlueprint.ROLE_STORAGE_SLOT.equals(role)
                    || MnemosyneAthenaeumBlueprint.ROLE_REQUEST_SLOT.equals(role)
                    || MnemosyneAthenaeumBlueprint.ROLE_QUANTUM_CRAFTER_SLOT.equals(role)
                    || MnemosyneAthenaeumBlueprint.ROLE_CHANNEL_SLOT.equals(role)
                    || MnemosyneAthenaeumBlueprint.ROLE_CABIN_SLOT.equals(role);
        };
    }

    // ==================== Exact Material & Written Book Computation ====================

    private static List<ItemStack> computeOrderedMaterials(Entry entry) {
        BlueprintCounts base = getBaseCounts(entry.kind());
        Map<Item, Integer> totals = new LinkedHashMap<>(base.fixedItems());
        Map<Item, Integer> units = new LinkedHashMap<>();

        switch (entry.kind()) {
            case ASTRAL_CONVERGENCE_SPIRE -> addSpireUnits(entry, base, units);
            case PERMAFROST_PANTHEON -> addPantheonUnits(entry, base, units);
            case SOMNIUM_PLANISPHERE -> addPlanisphereUnits(entry, base, units);
            case SAKURA_WONDERLAND -> addWonderlandUnits(entry, base, units);
            case MNEMOSYNE_ATHENAEUM -> addMnemosyneUnits(entry, base, units);
        }

        // Merge dynamic units (if a front I/O slot uses casing, it stacks into the casing entry)
        for (Map.Entry<Item, Integer> u : units.entrySet()) {
            if (u.getValue() > 0 && u.getKey() != Items.AIR) {
                totals.merge(u.getKey(), u.getValue(), Integer::sum);
            }
        }

        Item controllerItem = controllerItemFor(entry.kind());
        List<Map.Entry<Item, Integer>> sorted = new ArrayList<>(totals.entrySet());
        sorted.sort(Comparator
                .comparingInt((Map.Entry<Item, Integer> e) -> e.getKey() == controllerItem ? 0 : 1)
                .thenComparing(Comparator.<Map.Entry<Item, Integer>>comparingInt(Map.Entry::getValue).reversed()));

        List<ItemStack> result = new ArrayList<>(sorted.size());
        for (Map.Entry<Item, Integer> e : sorted) {
            if (e.getValue() > 0) {
                result.add(new ItemStack(e.getKey(), e.getValue()));
            }
        }
        return result;
    }

    private static Item controllerItemFor(Kind kind) {
        return switch (kind) {
            case ASTRAL_CONVERGENCE_SPIRE -> ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get().asItem();
            case PERMAFROST_PANTHEON -> ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get().asItem();
            case SOMNIUM_PLANISPHERE -> ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get().asItem();
            case SAKURA_WONDERLAND -> ModBlocks.SAKURA_WONDERLAND_CORE.get().asItem();
            case MNEMOSYNE_ATHENAEUM -> ModBlocks.MNEMOSYNE_ATHENAEUM_CORE.get().asItem();
        };
    }

    private static void addSpireUnits(Entry e, BlueprintCounts base, Map<Item, Integer> out) {
        int coreSlots = Math.max(8, base.role(AstralSpireBlueprint.ROLE_CORE_FUNC) + base.role(AstralSpireBlueprint.ROLE_BACK_COOLANT));
        int cellSlots = base.role(AstralSpireBlueprint.ROLE_BACK_CELL) + base.role(AstralSpireBlueprint.ROLE_SIDE_WALL);

        boolean anyGenesis = (e.spireAeTier == 7) || (e.spireFeTier == 7);
        int coolant = clamp(e.spireCoolant, anyGenesis ? 0 : 1, coreSlots);
        int dl = clamp(e.spireDownload, 0, Math.max(0, coreSlots - coolant));
        int ul = clamp(e.spireUpload, 0, Math.max(0, coreSlots - coolant - dl));
        int coreUsed = coolant + dl + ul;

        int solid = clamp(e.spireSolid, 0, cellSlots);
        int fluid = clamp(e.spireFluid, 0, Math.max(0, cellSlots - solid));
        int chemAvail = AstralSpireUnitKind.CHEMICAL_FUEL.isRegistered() ? Math.max(0, cellSlots - solid - fluid) : 0;
        int chem = clamp(e.spireChem, 0, chemAvail);
        int fuelUsed = solid + fluid + chem;

        int cellCap = Math.max(0, cellSlots - fuelUsed);
        int ae = (e.spireAeTier == 7) ? 1 : clamp(e.spireAeCount, 1, Math.max(1, cellCap));
        int fe = 0;
        if (e.spireFeTier > 0) {
            int feSpace = Math.max(0, cellCap - ae);
            fe = (e.spireFeTier == 7) ? Math.min(1, feSpace) : clamp(e.spireFeCount, 0, feSpace);
        }

        int blanks = Math.max(0, coreSlots - coreUsed) + Math.max(0, cellCap - ae - fe);

        AstralSpireCellTier aeTierEnum = findSpireCell(true, e.spireAeTier);
        if (aeTierEnum != null && ae > 0) {
            out.merge(aeTierEnum.getBlock().asItem(), ae, Integer::sum);
        }
        if (e.spireFeTier > 0 && fe > 0) {
            AstralSpireCellTier feTierEnum = findSpireCell(false, e.spireFeTier);
            if (feTierEnum != null) {
                out.merge(feTierEnum.getBlock().asItem(), fe, Integer::sum);
            }
        }
        if (coolant > 0) out.merge(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_COOLANT_UNIT.get().asItem(), coolant, Integer::sum);
        if (solid > 0) out.merge(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_SOLID_FUEL_UNIT.get().asItem(), solid, Integer::sum);
        if (fluid > 0) out.merge(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_FLUID_FUEL_UNIT.get().asItem(), fluid, Integer::sum);
        if (chem > 0 && AstralSpireUnitKind.CHEMICAL_FUEL.getBlockOrNull() != null) {
            out.merge(AstralSpireUnitKind.CHEMICAL_FUEL.getBlockOrNull().asItem(), chem, Integer::sum);
        }
        if (dl > 0) out.merge(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_DOWNLOAD_UNIT.get().asItem(), dl, Integer::sum);
        if (ul > 0) out.merge(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_UPLOAD_UNIT.get().asItem(), ul, Integer::sum);
        if (blanks > 0) out.merge(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_BLANK_UNIT.get().asItem(), blanks, Integer::sum);
    }

    private static void addPantheonUnits(Entry e, BlueprintCounts base, Map<Item, Integer> out) {
        int perfSlots = base.role(PermafrostPantheonBlueprint.ROLE_PERF_SLOT);
        int shrineSlots = base.role(PermafrostPantheonBlueprint.ROLE_SHRINE_WALL);
        int perfUsed = 0;
        if (e.pantheonSpeed > 0) {
            Item it = findPantheonUnit(PermafrostPantheonUnitKind.Category.SPEED, e.pantheonSpeed);
            if (it != null) { out.merge(it, 1, Integer::sum); perfUsed++; }
        }
        if (e.pantheonParallel > 0) {
            Item it = findPantheonUnit(PermafrostPantheonUnitKind.Category.PARALLEL, e.pantheonParallel);
            if (it != null) { out.merge(it, 1, Integer::sum); perfUsed++; }
        }
        if (e.pantheonThread > 0) {
            Item it = findPantheonUnit(PermafrostPantheonUnitKind.Category.THREAD, e.pantheonThread);
            if (it != null) { out.merge(it, 1, Integer::sum); perfUsed++; }
        }

        Item casing = ModBlocks.PERMAFROST_PANTHEON_CASING.get().asItem();
        int addonPerfSlots = base.role(PermafrostPantheonBlueprint.ROLE_ADDON_PERF_SLOT);
        if (addonPerfSlots > 0) {
            out.merge(casing, addonPerfSlots, Integer::sum);
        }
        out.merge(e.pantheonItemIn ? ModBlocks.PERMAFROST_PANTHEON_ITEM_INPUT_UNIT.get().asItem() : casing, 1, Integer::sum);
        out.merge(e.pantheonItemOut ? ModBlocks.PERMAFROST_PANTHEON_ITEM_OUTPUT_UNIT.get().asItem() : casing, 1, Integer::sum);
        out.merge(e.pantheonFluidIn ? ModBlocks.PERMAFROST_PANTHEON_FLUID_INPUT_UNIT.get().asItem() : casing, 1, Integer::sum);
        out.merge(e.pantheonFluidOut ? ModBlocks.PERMAFROST_PANTHEON_FLUID_OUTPUT_UNIT.get().asItem() : casing, 1, Integer::sum);

        int pat = clamp(e.pantheonPattern, 0, shrineSlots);
        int mod = clamp(e.pantheonModule, 0, Math.max(0, shrineSlots - pat));
        int cat = clamp(e.pantheonCatalyst, 0, Math.max(0, shrineSlots - pat - mod));
        if (pat > 0) out.merge(ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get().asItem(), pat, Integer::sum);
        if (mod > 0) out.merge(ModBlocks.PERMAFROST_PANTHEON_MODULE_UNIT.get().asItem(), mod, Integer::sum);
        if (cat > 0) out.merge(ModBlocks.PERMAFROST_PANTHEON_CATALYST_UNIT.get().asItem(), cat, Integer::sum);

        int blanks = Math.max(0, perfSlots - perfUsed) + Math.max(0, shrineSlots - pat - mod - cat);
        if (blanks > 0) out.merge(ModBlocks.PERMAFROST_PANTHEON_BLANK_UNIT.get().asItem(), blanks, Integer::sum);
    }

    private static void addPlanisphereUnits(Entry e, BlueprintCounts base, Map<Item, Integer> out) {
        int storageSlots = base.role(SomniumPlanisphereBlueprint.ROLE_STORAGE_SLOT);
        int coreSlots = base.role(SomniumPlanisphereBlueprint.ROLE_CORE_UNIT_SLOT);
        int storageUsed = 0;
        if (e.planisphereStorageTier > 0) {
            int maxSt = maxPlanisphereStorageCount(e.planisphereStorageTier, storageSlots);
            int cnt = clamp(e.planisphereStorageCount, 1, maxSt);
            Item it = findPlanisphereUnit(SomniumPlanisphereUnitKind.Category.STORAGE, e.planisphereStorageTier);
            if (it != null) { out.merge(it, cnt, Integer::sum); storageUsed += cnt; }
        }
        int coreUsed = 0;
        if (e.planisphereParallel > 0 && coreUsed < coreSlots) {
            Item it = findPlanisphereUnit(SomniumPlanisphereUnitKind.Category.PARALLEL, e.planisphereParallel);
            if (it != null) { out.merge(it, 1, Integer::sum); coreUsed++; }
        }
        if (e.planisphereThread && coreUsed < coreSlots) {
            out.merge(ModBlocks.SOMNIUM_PLANISPHERE_THREAD_UNIT.get().asItem(), 1, Integer::sum);
            coreUsed++;
        }
        int blanks = Math.max(0, storageSlots - storageUsed) + Math.max(0, coreSlots - coreUsed);
        if (blanks > 0) out.merge(ModBlocks.SOMNIUM_PLANISPHERE_BLANK_UNIT.get().asItem(), blanks, Integer::sum);
    }

    private static void addWonderlandUnits(Entry e, BlueprintCounts base, Map<Item, Integer> out) {
        int patternSlots = base.role(SakuraWonderlandBlueprint.ROLE_PATTERN_SLOT);
        int blanks = 0;

        if (e.wonderlandSpeed > 0) {
            Item it = findWonderlandUnit(SakuraWonderlandUnitKind.Category.SPEED, e.wonderlandSpeed);
            if (it != null) out.merge(it, 1, Integer::sum); else blanks++;
        } else {
            blanks++;
        }
        if (e.wonderlandParallel > 0) {
            Item it = findWonderlandUnit(SakuraWonderlandUnitKind.Category.PARALLEL, e.wonderlandParallel);
            if (it != null) out.merge(it, 1, Integer::sum); else blanks++;
        } else {
            blanks++;
        }
        if (e.wonderlandThread > 0) {
            Item it = findWonderlandUnit(SakuraWonderlandUnitKind.Category.THREAD, e.wonderlandThread);
            if (it != null) out.merge(it, 1, Integer::sum); else blanks++;
        } else {
            blanks++;
        }
        if (e.wonderlandUpload) {
            out.merge(ModBlocks.SAKURA_WONDERLAND_UPLOAD_UNIT.get().asItem(), 1, Integer::sum);
        } else {
            blanks++;
        }

        int pat = clamp(e.wonderlandPattern, 0, patternSlots);
        if (pat > 0) out.merge(ModBlocks.SAKURA_WONDERLAND_PATTERN_UNIT.get().asItem(), pat, Integer::sum);
        blanks += (patternSlots - pat);

        if (blanks > 0) out.merge(ModBlocks.SAKURA_WONDERLAND_BLANK_UNIT.get().asItem(), blanks, Integer::sum);
    }

    private static void addMnemosyneUnits(Entry e, BlueprintCounts base, Map<Item, Integer> out) {
        int centralSlots = Math.max(4, base.role(MnemosyneAthenaeumBlueprint.ROLE_CENTRAL_HALL_SLOT));
        int storageSlots = base.role(MnemosyneAthenaeumBlueprint.ROLE_STORAGE_SLOT);
        int reqSlots = base.role(MnemosyneAthenaeumBlueprint.ROLE_REQUEST_SLOT);
        int qcSlots = base.role(MnemosyneAthenaeumBlueprint.ROLE_QUANTUM_CRAFTER_SLOT);
        int chSlots = base.role(MnemosyneAthenaeumBlueprint.ROLE_CHANNEL_SLOT);
        int cabSlots = base.role(MnemosyneAthenaeumBlueprint.ROLE_CABIN_SLOT);

        Item blank = MnemosyneUnitKind.BLANK.getBlock().asItem();
        int blanks = 0;

        // 1F Central Hall: Lectern is fixed directly on top of the Core (counted in fixedItems);
        // the 4 surrounding cardinal slots hold Wireless + IO Port (required) + optional Anchor + optional Apothic (or Blank)
        out.merge(MnemosyneUnitKind.WIRELESS.getBlock().asItem(), 1, Integer::sum);
        out.merge(MnemosyneUnitKind.IO_PORT.getBlock().asItem(), 1, Integer::sum);
        int centralRem = Math.max(0, centralSlots - 2);
        if (e.mnemosyneAnchor && centralRem > 0) {
            out.merge(MnemosyneUnitKind.ANCHOR.getBlock().asItem(), 1, Integer::sum);
            centralRem--;
        }
        if (e.mnemosyneApothic && MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered() && centralRem > 0) {
            out.merge(MnemosyneUnitKind.APOTHIC_ENCHANTING.getBlock().asItem(), 1, Integer::sum);
            centralRem--;
        }
        blanks += centralRem;

        // 1F Storage Wall (128 slots)
        int stCnt = (e.mnemosyneStorageType > 0) ? clamp(e.mnemosyneStorageCount, 0, storageSlots) : 0;
        if (stCnt > 0) {
            Item stItem = resolveMnemosyneStorageItem(e.mnemosyneStorageType, e.mnemosyneStorageTier);
            if (stItem != null && stItem != Items.AIR) {
                out.merge(stItem, stCnt, Integer::sum);
            } else {
                stCnt = 0;
            }
        }
        blanks += Math.max(0, storageSlots - stCnt);

        // 1F Rear Alcove: Request (16) & Quantum Crafter (16)
        int req = MnemosyneUnitKind.REQUEST.isRegistered() ? clamp(e.mnemosyneRequest, 0, reqSlots) : 0;
        int qc = MnemosyneUnitKind.QUANTUM_CRAFTER.isRegistered() ? clamp(e.mnemosyneQuantum, 0, qcSlots) : 0;
        if (req > 0) out.merge(MnemosyneUnitKind.REQUEST.getBlock().asItem(), req, Integer::sum);
        if (qc > 0) out.merge(MnemosyneUnitKind.QUANTUM_CRAFTER.getBlock().asItem(), qc, Integer::sum);
        blanks += Math.max(0, reqSlots - req) + Math.max(0, qcSlots - qc);

        // 2F Channels (128) & 3F Cabins (48)
        int ch = clamp(e.mnemosyneChannel, 0, chSlots);
        int cab = clamp(e.mnemosyneCabin, 0, cabSlots);
        if (ch > 0) out.merge(MnemosyneUnitKind.CHANNEL.getBlock().asItem(), ch, Integer::sum);
        if (cab > 0) out.merge(MnemosyneUnitKind.CABIN.getBlock().asItem(), cab, Integer::sum);
        blanks += Math.max(0, chSlots - ch) + Math.max(0, cabSlots - cab);

        if (blanks > 0) {
            out.merge(blank, blanks, Integer::sum);
        }
    }

    @Nullable
    private static Item resolveMnemosyneStorageItem(int typeIdx, int tierIdx) {
        MnemosyneStorageTier tier = MnemosyneStorageTier.values()[clamp(tierIdx - 1, 0, MnemosyneStorageTier.values().length - 1)];
        MnemosyneUnitKind kind = switch (typeIdx) {
            case 1 -> MnemosyneUnitKind.getTiered(MnemosyneStorageMedia.ITEM, tier);
            case 2 -> MnemosyneUnitKind.getTiered(MnemosyneStorageMedia.FLUID, tier);
            case 3 -> MnemosyneUnitKind.getTiered(MnemosyneStorageMedia.CHEMICAL, tier);
            case 4 -> MnemosyneUnitKind.getTiered(MnemosyneStorageMedia.SPECIAL, tier);
            case 5 -> MnemosyneUnitKind.STORAGE_UNSTACKABLE;
            case 6 -> MnemosyneUnitKind.STORAGE_BULK;
            case 7 -> MnemosyneUnitKind.STORAGE_OVERFLOW;
            case 8 -> MnemosyneUnitKind.STORAGE_OMNIVERSE;
            default -> null;
        };
        if (kind == null || !kind.isRegistered()) {
            return null;
        }
        return kind.getBlock().asItem();
    }

    private static String mnemosyneStorageLabel(int typeIdx) {
        return switch (typeIdx) {
            case 0 -> tr("jei.sakuramemorial.multiblocks.tier.none");
            case 1 -> tr("jei.sakuramemorial.multiblocks.lbl.st_item");
            case 2 -> tr("jei.sakuramemorial.multiblocks.lbl.st_fluid");
            case 3 -> tr("jei.sakuramemorial.multiblocks.lbl.st_chem");
            case 4 -> tr("jei.sakuramemorial.multiblocks.lbl.st_special");
            case 5 -> tr("jei.sakuramemorial.multiblocks.lbl.st_unstack");
            case 6 -> tr("jei.sakuramemorial.multiblocks.lbl.st_bulk");
            case 7 -> tr("jei.sakuramemorial.multiblocks.lbl.st_overflow");
            case 8 -> tr("jei.sakuramemorial.multiblocks.lbl.st_omniverse");
            default -> "?";
        };
    }

    private static int maxPlanisphereStorageCount(int tierIdx, int unitSlots) {
        if (tierIdx <= 0) return 0;
        if (tierIdx >= 6) return 1; // Fathomless & Genesis are strictly mutually exclusive
        SomniumPlanisphereTier tier = SomniumPlanisphereTier.byRank(tierIdx);
        BigInteger cap = tier.nextTierCapBytesBig();
        BigInteger single = tier.storageBytesBig();
        if (single.signum() <= 0 || cap.signum() <= 0) return 1;
        return Math.max(1, Math.min(unitSlots, cap.divide(single).intValue()));
    }

    private static ItemStack buildNamedBook(Entry entry, List<ItemStack> materials) {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK, 1);
        Component displayName = Component.translatable(entry.kind().nameKey)
                .withStyle(style -> style.withItalic(false).withColor(entry.kind().textRgb));
        book.set(DataComponents.CUSTOM_NAME, displayName);

        String rawTitle = Component.translatable(entry.kind().nameKey).getString();
        String safeTitle = rawTitle.length() > 32 ? rawTitle.substring(0, 32) : rawTitle;

        List<Filterable<Component>> pages = new ArrayList<>();
        // Page 1: Title, dimensions & selected config summary
        MutableComponent p1 = Component.empty()
                .append(Component.literal(rawTitle).withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD))
                .append("\n")
                .append(Component.translatable("jei.sakuramemorial.multiblocks.book.size", entry.kind().dims)
                        .withStyle(ChatFormatting.DARK_GRAY))
                .append("\n\n")
                .append(buildConfigSummary(entry).withStyle(ChatFormatting.DARK_BLUE));
        pages.add(Filterable.passThrough(p1));

        // Material pages (~9 entries per page for clean vanilla book wrapping)
        final int perPage = 9;
        int totalPages = Math.max(1, (materials.size() + perPage - 1) / perPage);
        for (int p = 0; p < totalPages; p++) {
            MutableComponent page = Component.empty()
                    .append(Component.translatable("jei.sakuramemorial.multiblocks.book.materials_header", p + 1, totalPages)
                            .withStyle(ChatFormatting.DARK_PURPLE, ChatFormatting.BOLD))
                    .append("\n");
            int start = p * perPage;
            int end = Math.min(materials.size(), start + perPage);
            for (int i = start; i < end; i++) {
                ItemStack st = materials.get(i);
                String name = st.getHoverName().getString();
                if (name.length() > 16) {
                    name = name.substring(0, 15) + "…";
                }
                page.append(Component.literal("• " + name + " ×" + String.format(Locale.ROOT, "%,d", st.getCount()) + "\n")
                        .withStyle(ChatFormatting.BLACK));
            }
            pages.add(Filterable.passThrough(page));
        }

        book.set(DataComponents.WRITTEN_BOOK_CONTENT,
                new WrittenBookContent(Filterable.passThrough(safeTitle),
                        Component.translatable("jei.sakuramemorial.multiblock.book.author").getString(),
                        0, pages, true));
        return book;
    }

    private static MutableComponent buildConfigSummary(Entry e) {
        return switch (e.kind()) {
            case ASTRAL_CONVERGENCE_SPIRE -> Component.translatable(
                    "jei.sakuramemorial.multiblock.book.summary.spire",
                    tierName(e.spireAeTier), e.spireAeTier == 7 ? 1 : e.spireAeCount,
                    tierName(e.spireFeTier), e.spireFeTier == 0 ? 0 : (e.spireFeTier == 7 ? 1 : e.spireFeCount),
                    e.spireCoolant, e.spireSolid, e.spireFluid, e.spireChem, e.spireDownload, e.spireUpload);
            case PERMAFROST_PANTHEON -> Component.translatable(
                    "jei.sakuramemorial.multiblock.book.summary.pantheon",
                    tierName(e.pantheonSpeed), tierName(e.pantheonParallel), tierName(e.pantheonThread),
                    e.pantheonItemIn ? "✓" : "-", e.pantheonItemOut ? "✓" : "-",
                    e.pantheonFluidIn ? "✓" : "-", e.pantheonFluidOut ? "✓" : "-",
                    e.pantheonPattern, e.pantheonModule, e.pantheonCatalyst);
            case SOMNIUM_PLANISPHERE -> Component.translatable(
                    "jei.sakuramemorial.multiblock.book.summary.somnium",
                    tierName(e.planisphereStorageTier),
                    e.planisphereStorageTier == 0 ? 0 : (e.planisphereStorageTier >= 6 ? 1 : e.planisphereStorageCount),
                    tierName(e.planisphereParallel),
                    e.planisphereThread ? "✓" : "-");
            case SAKURA_WONDERLAND -> Component.translatable(
                    "jei.sakuramemorial.multiblock.book.summary.wonderland",
                    tierName(e.wonderlandSpeed), tierName(e.wonderlandParallel), tierName(e.wonderlandThread),
                    e.wonderlandUpload ? "✓" : "-", e.wonderlandPattern);
            case MNEMOSYNE_ATHENAEUM -> Component.translatable(
                    "jei.sakuramemorial.multiblock.book.summary.mnemosyne",
                    mnemosyneStorageLabel(e.mnemosyneStorageType),
                    (e.mnemosyneStorageType >= 1 && e.mnemosyneStorageType <= 4) ? ("(" + tierName(e.mnemosyneStorageTier) + ")") : "",
                    e.mnemosyneStorageType == 0 ? 0 : e.mnemosyneStorageCount,
                    e.mnemosyneRequest, e.mnemosyneQuantum,
                    e.mnemosyneChannel, e.mnemosyneCabin,
                    e.mnemosyneAnchor ? "✓" : "-", e.mnemosyneApothic ? "✓" : "-");
        };
    }

    // ==================== Interactive Chip Buttons ====================

    private static MultiblockPreviewSceneRenderer.StructureData getStructureData(Kind kind) {
        return MultiblockPreviewSceneRenderer.getOrLoadStructure(kind.id, () -> switch (kind) {
            case ASTRAL_CONVERGENCE_SPIRE -> AstralSpireBlueprint.buildDefaultTemplateBlocks();
            case PERMAFROST_PANTHEON -> PermafrostPantheonBlueprint.buildDefaultTemplateBlocks();
            case SOMNIUM_PLANISPHERE -> SomniumPlanisphereBlueprint.buildDefaultTemplateBlocks();
            case SAKURA_WONDERLAND -> SakuraWonderlandBlueprint.buildDefaultTemplateBlocks();
            case MNEMOSYNE_ATHENAEUM -> MnemosyneAthenaeumBlueprint.buildDefaultTemplateBlocks();
        });
    }

    private List<ChipButton> buildChips(Entry e) {
        List<ChipButton> list = new ArrayList<>();

        // Header Mode Toggle (3D Preview <-> Bill of Materials)
        list.add(new ChipButton(WIDTH - 81, 4, 34, 14,
                tr(e.preview3d ? "jei.sakuramemorial.multiblocks.btn.materials"
                        : "jei.sakuramemorial.multiblocks.btn.preview3d"),
                e.kind().accent, e.preview3d, true, true,
                List.of(Component.translatable(e.preview3d
                        ? "jei.sakuramemorial.multiblocks.tip.materials"
                        : "jei.sakuramemorial.multiblocks.tip.preview3d").withStyle(ChatFormatting.AQUA)),
                (btn, sh) -> {
                    e.preview3d = !e.preview3d;
                    return true;
                }));

        if (e.preview3d) {
            // Header Reset View button (in-place camera reset, zero layout flicker)
            MultiblockPreviewSceneRenderer.StructureData data = getStructureData(e.kind());
            list.add(new ChipButton(WIDTH - 44, 4, 38, 14,
                    tr("jei.sakuramemorial.multiblocks.btn.reset_view"),
                    0xFF9C89B8, false, true, false,
                    List.of(Component.translatable("jei.sakuramemorial.multiblocks.tip.reset_view").withStyle(ChatFormatting.GRAY)),
                    (btn, sh) -> {
                        e.camera.reset(data.maxY());
                        return true;
                    }));
            buildPreview3dChips(e, data, list);
            return list;
        }

        // Header Reset-to-Minimum button (BOM mode)
        list.add(new ChipButton(WIDTH - 44, 4, 38, 14,
                Component.translatable("jei.sakuramemorial.multiblocks.btn.reset").getString(),
                0xFF9C89B8, false, true, true,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.tip.reset").withStyle(ChatFormatting.GRAY)),
                (btn, sh) -> {
                    e.resetToMinimum();
                    return true;
                }));

        BlueprintCounts base = getBaseCounts(e.kind());
        switch (e.kind()) {
            case ASTRAL_CONVERGENCE_SPIRE -> buildSpireChips(e, base, list);
            case PERMAFROST_PANTHEON -> buildPantheonChips(e, base, list);
            case SOMNIUM_PLANISPHERE -> buildPlanisphereChips(e, base, list);
            case SAKURA_WONDERLAND -> buildWonderlandChips(e, base, list);
            case MNEMOSYNE_ATHENAEUM -> buildMnemosyneChips(e, base, list);
        }
        return list;
    }

    private void buildPreview3dChips(Entry e, MultiblockPreviewSceneRenderer.StructureData data, List<ChipButton> out) {
        int barY = 160;
        int barH = 15;
        int accent = e.kind().accent;
        MultiblockPreviewSceneRenderer.CameraState cam = e.camera;

        // 1. Auto-rotate toggle
        out.add(new ChipButton(5, barY, 48, barH,
                tr(cam.autoRotate() ? "jei.sakuramemorial.multiblocks.preview.auto_on"
                        : "jei.sakuramemorial.multiblocks.preview.auto_off"),
                cam.autoRotate() ? accent : 0xFF554A66, cam.autoRotate(), true, false,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.preview.tip_auto").withStyle(ChatFormatting.GRAY)),
                (btn, sh) -> {
                    cam.toggleAutoRotate();
                    return true;
                }));

        // 2. Slice mode cycle (All / Cut <=Y / Single =Y)
        String sliceLabel = switch (cam.sliceMode()) {
            case ALL -> tr("jei.sakuramemorial.multiblocks.preview.mode_all");
            case BELOW_OR_EQUAL -> tr("jei.sakuramemorial.multiblocks.preview.mode_cut");
            case SINGLE_LAYER -> tr("jei.sakuramemorial.multiblocks.preview.mode_single");
        };
        boolean sliced = cam.sliceMode() != MultiblockPreviewSceneRenderer.SliceMode.ALL;
        out.add(new ChipButton(55, barY, 54, barH,
                sliceLabel, sliced ? 0xFF7CEBFF : 0xFF6B5B8C, sliced, true, false,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.preview.tip_slice_mode").withStyle(ChatFormatting.GRAY)),
                (btn, sh) -> {
                    cam.cycleSliceMode(data.minY(), data.maxY());
                    return true;
                }));

        // 3. Layer -
        out.add(new ChipButton(111, barY, 16, barH,
                "-", 0xFF7CEBFF, false, true, false,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.preview.tip_layer_step").withStyle(ChatFormatting.GRAY)),
                (btn, sh) -> {
                    cam.stepSlice(sh ? -5 : -1, data.minY(), data.maxY());
                    return true;
                }));

        // 4. Layer indicator (click resets to All)
        int relY = cam.resolvedSliceY(data.minY(), data.maxY()) - data.minY() + 1;
        int totalLayers = data.layerCount();
        String layerText = sliced ? ("Y:" + relY + "/" + totalLayers) : ("Y:1.." + totalLayers);
        out.add(new ChipButton(129, barY, 54, barH,
                layerText, sliced ? 0xFF7CEBFF : 0xFF554A66, sliced, sliced, false,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.preview.tip_layer_reset").withStyle(ChatFormatting.GRAY)),
                sliced ? (btn, sh) -> {
                    while (cam.sliceMode() != MultiblockPreviewSceneRenderer.SliceMode.ALL) {
                        cam.cycleSliceMode(data.minY(), data.maxY());
                    }
                    return true;
                } : null));

        // 5. Layer +
        out.add(new ChipButton(185, barY, 16, barH,
                "+", 0xFF7CEBFF, false, true, false,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.preview.tip_layer_step").withStyle(ChatFormatting.GRAY)),
                (btn, sh) -> {
                    cam.stepSlice(sh ? 5 : 1, data.minY(), data.maxY());
                    return true;
                }));

        // 6. Zoom -
        out.add(new ChipButton(207, barY, 16, barH,
                "−", 0xFFFFB74D, false, true, false,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.preview.tip_zoom").withStyle(ChatFormatting.GRAY)),
                (btn, sh) -> {
                    cam.adjustZoom(-1.0);
                    return true;
                }));

        // 7. Zoom readout
        String zoomText = String.format(Locale.ROOT, "%d%%", Math.round(cam.zoom() * 100.0F));
        out.add(new ChipButton(225, barY, 36, barH,
                zoomText, 0xFF6B5B8C, false, false, false,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.preview.tip_zoom").withStyle(ChatFormatting.GRAY)),
                null));

        // 8. Zoom +
        out.add(new ChipButton(263, barY, 16, barH,
                "+", 0xFFFFB74D, false, true, false,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.preview.tip_zoom").withStyle(ChatFormatting.GRAY)),
                (btn, sh) -> {
                    cam.adjustZoom(1.0);
                    return true;
                }));
    }

    private void buildSpireChips(Entry e, BlueprintCounts base, List<ChipButton> out) {
        int coreSlots = Math.max(8, base.role(AstralSpireBlueprint.ROLE_CORE_FUNC) + base.role(AstralSpireBlueprint.ROLE_BACK_COOLANT));
        int cellSlots = base.role(AstralSpireBlueprint.ROLE_BACK_CELL) + base.role(AstralSpireBlueprint.ROLE_SIDE_WALL);
        boolean anyGenesis = (e.spireAeTier == 7) || (e.spireFeTier == 7);
        int fuelUsed = e.spireSolid + e.spireFluid + e.spireChem;
        int cellCap = Math.max(0, cellSlots - fuelUsed);
        int coreUsed = e.spireCoolant + e.spireDownload + e.spireUpload;

        // Row 1: AE Tier + Count | FE Tier + Count (full width 7..277)
        out.add(tierChip(7, 22, 92, 16, "AE", e.spireAeTier, 0xFF4CC9F0, (btn, sh) -> {
            e.spireAeTier = cycle(e.spireAeTier, 1, 7, btn == 0 ? 1 : -1);
            if (e.spireAeTier == 7) e.spireAeCount = 1;
            if (e.spireAeTier < 7 && e.spireFeTier < 7 && e.spireCoolant < 1) e.spireCoolant = 1;
            return true;
        }));
        out.add(countChip(101, 22, 38, 16, "×" + (e.spireAeTier == 7 ? 1 : e.spireAeCount),
                e.spireAeTier < 7, 0xFF4CC9F0, "jei.sakuramemorial.multiblocks.tip.spire_ae_cnt", (btn, sh) -> {
                    if (e.spireAeTier == 7) return false;
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    int feNeed = e.spireFeTier == 0 ? 0 : (e.spireFeTier == 7 ? 1 : e.spireFeCount);
                    e.spireAeCount = clamp(e.spireAeCount + delta, 1, Math.max(1, cellCap - feNeed));
                    return true;
                }));

        out.add(tierChip(143, 22, 92, 16, "FE", e.spireFeTier, 0xFFFFB74D, (btn, sh) -> {
            int prev = e.spireFeTier;
            e.spireFeTier = cycle(e.spireFeTier, 0, 7, btn == 0 ? 1 : -1);
            if (e.spireFeTier == 0) e.spireFeCount = 0;
            else if (e.spireFeTier == 7) e.spireFeCount = 1;
            else if (prev == 0 || prev == 7) e.spireFeCount = Math.min(1, Math.max(0, cellCap - e.spireAeCount));
            if (e.spireAeTier < 7 && e.spireFeTier < 7 && e.spireCoolant < 1) e.spireCoolant = 1;
            return true;
        }));
        out.add(countChip(237, 22, 40, 16, "×" + (e.spireFeTier == 0 ? 0 : (e.spireFeTier == 7 ? 1 : e.spireFeCount)),
                e.spireFeTier > 0 && e.spireFeTier < 7, 0xFFFFB74D, "jei.sakuramemorial.multiblocks.tip.spire_fe_cnt", (btn, sh) -> {
                    if (e.spireFeTier <= 0 || e.spireFeTier == 7) return false;
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    e.spireFeCount = clamp(e.spireFeCount + delta, 1, Math.max(1, cellCap - e.spireAeCount));
                    return true;
                }));

        // Row 2: Coolant, Solid, Fluid
        out.add(unitChip(7, 42, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.coolant") + ": " + e.spireCoolant,
                e.spireCoolant > 0, 0xFF78E4FF, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    int maxHere = coreSlots - (coreUsed - e.spireCoolant);
                    e.spireCoolant = clamp(e.spireCoolant + delta, anyGenesis ? 0 : 1, Math.max(anyGenesis ? 0 : 1, maxHere));
                    return true;
                }));
        out.add(unitChip(98, 42, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.solid") + ": " + e.spireSolid,
                e.spireSolid > 0, 0xFFFFB74D, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    int maxHere = cellSlots - (fuelUsed - e.spireSolid) - (e.spireAeCount + e.spireFeCount);
                    e.spireSolid = clamp(e.spireSolid + delta, 0, Math.max(0, maxHere));
                    return true;
                }));
        out.add(unitChip(189, 42, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.fluid") + ": " + e.spireFluid,
                e.spireFluid > 0, 0xFF62C8FF, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    int maxHere = cellSlots - (fuelUsed - e.spireFluid) - (e.spireAeCount + e.spireFeCount);
                    e.spireFluid = clamp(e.spireFluid + delta, 0, Math.max(0, maxHere));
                    return true;
                }));

        // Row 3: Chem, Download, Upload
        boolean chemOk = AstralSpireUnitKind.CHEMICAL_FUEL.isRegistered();
        out.add(unitChip(7, 62, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.chem") + ": " + e.spireChem,
                chemOk && e.spireChem > 0, chemOk ? 0xFFD88CFF : 0xFF554A66,
                chemOk ? "jei.sakuramemorial.multiblocks.tip.count" : "gui.sakuramemorial.spire.download.chem_missing",
                chemOk ? (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    int maxHere = cellSlots - (fuelUsed - e.spireChem) - (e.spireAeCount + e.spireFeCount);
                    e.spireChem = clamp(e.spireChem + delta, 0, Math.max(0, maxHere));
                    return true;
                } : null));
        out.add(unitChip(98, 62, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.download") + ": " + e.spireDownload,
                e.spireDownload > 0, 0xFF6AE8FF, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    int maxHere = coreSlots - (coreUsed - e.spireDownload);
                    e.spireDownload = clamp(e.spireDownload + delta, 0, Math.max(0, maxHere));
                    return true;
                }));
        out.add(unitChip(189, 62, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.upload") + ": " + e.spireUpload,
                e.spireUpload > 0, 0xFF72FF9C, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    int maxHere = coreSlots - (coreUsed - e.spireUpload);
                    e.spireUpload = clamp(e.spireUpload + delta, 0, Math.max(0, maxHere));
                    return true;
                }));
    }

    private void buildPantheonChips(Entry e, BlueprintCounts base, List<ChipButton> out) {
        int shrineSlots = base.role(PermafrostPantheonBlueprint.ROLE_SHRINE_WALL);

        // Row 1: Speed, Parallel, Thread
        out.add(tierChip(7, 22, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.speed"), e.pantheonSpeed, 0xFF78E4FF, (btn, sh) -> {
            e.pantheonSpeed = cycle(e.pantheonSpeed, 0, 7, btn == 0 ? 1 : -1); return true;
        }));
        out.add(tierChip(98, 22, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.parallel"), e.pantheonParallel, 0xFFA2C4FF, (btn, sh) -> {
            e.pantheonParallel = cycle(e.pantheonParallel, 0, 7, btn == 0 ? 1 : -1); return true;
        }));
        out.add(tierChip(189, 22, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.thread"), e.pantheonThread, 0xFFD8A8FF, (btn, sh) -> {
            e.pantheonThread = cycle(e.pantheonThread, 0, 7, btn == 0 ? 1 : -1); return true;
        }));

        // Row 2: 4 front I/O toggles
        out.add(toggleChip(7, 42, 65, 16, tr("jei.sakuramemorial.multiblocks.lbl.item_in"), e.pantheonItemIn, 0xFF62F0FF, (btn, sh) -> {
            e.pantheonItemIn = !e.pantheonItemIn; return true;
        }));
        out.add(toggleChip(75, 42, 65, 16, tr("jei.sakuramemorial.multiblocks.lbl.item_out"), e.pantheonItemOut, 0xFFFFB74D, (btn, sh) -> {
            e.pantheonItemOut = !e.pantheonItemOut; return true;
        }));
        out.add(toggleChip(143, 42, 65, 16, tr("jei.sakuramemorial.multiblocks.lbl.fluid_in"), e.pantheonFluidIn, 0xFF6BA8FF, (btn, sh) -> {
            e.pantheonFluidIn = !e.pantheonFluidIn; return true;
        }));
        out.add(toggleChip(211, 42, 66, 16, tr("jei.sakuramemorial.multiblocks.lbl.fluid_out"), e.pantheonFluidOut, 0xFFFF8F6B, (btn, sh) -> {
            e.pantheonFluidOut = !e.pantheonFluidOut; return true;
        }));

        // Row 3: Pattern, Module & Catalyst shrine counts (shared 288 slots)
        out.add(unitChip(7, 62, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.pattern") + ": " + e.pantheonPattern,
                e.pantheonPattern > 0, 0xFF7CEBFF, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    e.pantheonPattern = clamp(e.pantheonPattern + delta, 0, Math.max(0, shrineSlots - e.pantheonModule - e.pantheonCatalyst));
                    return true;
                }));
        out.add(unitChip(98, 62, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.module") + ": " + e.pantheonModule,
                e.pantheonModule > 0, 0xFFD88CFF, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    e.pantheonModule = clamp(e.pantheonModule + delta, 0, Math.max(0, shrineSlots - e.pantheonPattern - e.pantheonCatalyst));
                    return true;
                }));
        out.add(unitChip(189, 62, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.catalyst") + ": " + e.pantheonCatalyst,
                e.pantheonCatalyst > 0, 0xFF72FF9C, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    e.pantheonCatalyst = clamp(e.pantheonCatalyst + delta, 0, Math.max(0, shrineSlots - e.pantheonPattern - e.pantheonModule));
                    return true;
                }));
    }

    private void buildPlanisphereChips(Entry e, BlueprintCounts base, List<ChipButton> out) {
        int unitSlots = base.role(SomniumPlanisphereBlueprint.ROLE_STORAGE_SLOT);
        int maxSt = maxPlanisphereStorageCount(e.planisphereStorageTier, unitSlots);

        out.add(tierChip(7, 29, 104, 16, tr("jei.sakuramemorial.multiblocks.lbl.storage"), e.planisphereStorageTier, 0xFFFFE066, (btn, sh) -> {
            int prev = e.planisphereStorageTier;
            e.planisphereStorageTier = cycle(e.planisphereStorageTier, 0, 7, btn == 0 ? 1 : -1);
            if (e.planisphereStorageTier == 0) e.planisphereStorageCount = 0;
            else if (e.planisphereStorageTier >= 6) e.planisphereStorageCount = 1;
            else if (prev == 0 || prev >= 6) e.planisphereStorageCount = 1;
            else e.planisphereStorageCount = clamp(e.planisphereStorageCount, 1, maxPlanisphereStorageCount(e.planisphereStorageTier, unitSlots));
            return true;
        }));
        out.add(countChip(113, 29, 44, 16, "×" + (e.planisphereStorageTier == 0 ? 0 : e.planisphereStorageCount),
                e.planisphereStorageTier > 0 && e.planisphereStorageTier < 6, 0xFFFFE066,
                "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    if (e.planisphereStorageTier <= 0 || e.planisphereStorageTier >= 6) return false;
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    e.planisphereStorageCount = clamp(e.planisphereStorageCount + delta, 1, maxSt);
                    return true;
                }));
        out.add(tierChip(161, 29, 116, 16, tr("jei.sakuramemorial.multiblocks.lbl.parallel"), e.planisphereParallel, 0xFFD8A8FF, (btn, sh) -> {
            e.planisphereParallel = cycle(e.planisphereParallel, 0, 7, btn == 0 ? 1 : -1); return true;
        }));

        out.add(toggleChip(7, 53, 133, 16, tr("jei.sakuramemorial.multiblocks.lbl.thread"), e.planisphereThread, 0xFF72FF9C, (btn, sh) -> {
            e.planisphereThread = !e.planisphereThread; return true;
        }));
        int used = e.planisphereStorageCount;
        out.add(new ChipButton(144, 53, 133, 16,
                tr("jei.sakuramemorial.multiblocks.lbl.bays") + ": " + used + "/" + unitSlots,
                0xFF6B5B8C, false, false, true,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.tip.bays").withStyle(ChatFormatting.GRAY)),
                null));
    }

    private void buildWonderlandChips(Entry e, BlueprintCounts base, List<ChipButton> out) {
        int patternSlots = base.role(SakuraWonderlandBlueprint.ROLE_PATTERN_SLOT);

        out.add(tierChip(7, 29, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.speed"), e.wonderlandSpeed, 0xFFFF96C8, (btn, sh) -> {
            e.wonderlandSpeed = cycle(e.wonderlandSpeed, 0, 7, btn == 0 ? 1 : -1); return true;
        }));
        out.add(tierChip(98, 29, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.parallel"), e.wonderlandParallel, 0xFF7CEBFF, (btn, sh) -> {
            e.wonderlandParallel = cycle(e.wonderlandParallel, 0, 7, btn == 0 ? 1 : -1); return true;
        }));
        out.add(tierChip(189, 29, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.thread"), e.wonderlandThread, 0xFFD8A8FF, (btn, sh) -> {
            e.wonderlandThread = cycle(e.wonderlandThread, 0, 7, btn == 0 ? 1 : -1); return true;
        }));

        out.add(toggleChip(7, 53, 133, 16, tr("jei.sakuramemorial.multiblocks.lbl.upload"), e.wonderlandUpload, 0xFF72FF9C, (btn, sh) -> {
            e.wonderlandUpload = !e.wonderlandUpload; return true;
        }));
        out.add(unitChip(144, 53, 133, 16, tr("jei.sakuramemorial.multiblocks.lbl.pattern") + ": " + e.wonderlandPattern + "/" + patternSlots,
                e.wonderlandPattern > 0, 0xFFFFB2DC, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    e.wonderlandPattern = clamp(e.wonderlandPattern + delta, 0, patternSlots);
                    return true;
                }));
    }

    private void buildMnemosyneChips(Entry e, BlueprintCounts base, List<ChipButton> out) {
        int storageSlots = base.role(MnemosyneAthenaeumBlueprint.ROLE_STORAGE_SLOT);
        int reqSlots = base.role(MnemosyneAthenaeumBlueprint.ROLE_REQUEST_SLOT);
        int qcSlots = base.role(MnemosyneAthenaeumBlueprint.ROLE_QUANTUM_CRAFTER_SLOT);
        int chSlots = base.role(MnemosyneAthenaeumBlueprint.ROLE_CHANNEL_SLOT);
        int cabSlots = base.role(MnemosyneAthenaeumBlueprint.ROLE_CABIN_SLOT);
        boolean tiered = e.mnemosyneStorageType >= 1 && e.mnemosyneStorageType <= 4;

        // Row 1: Storage Type, Storage Tier, Storage Count (0..128)
        out.add(unitChip(7, 22, 102, 16,
                tr("jei.sakuramemorial.multiblocks.lbl.mnemosyne_storage") + ":" + mnemosyneStorageLabel(e.mnemosyneStorageType),
                e.mnemosyneStorageType > 0, 0xFF7CEBFF, "jei.sakuramemorial.multiblocks.tip.tier", (btn, sh) -> {
                    int delta = btn == 0 ? 1 : -1;
                    int next = cycle(e.mnemosyneStorageType, 0, 8, delta);
                    // Skip Chemical (3) automatically if Mekanism + Applied Mekanistics are absent
                    MnemosyneUnitKind chemSample = MnemosyneUnitKind.getTiered(MnemosyneStorageMedia.CHEMICAL, MnemosyneStorageTier.SAKURA);
                    if (next == 3 && (chemSample == null || !chemSample.isRegistered())) {
                        next = cycle(next, 0, 8, delta);
                    }
                    int prev = e.mnemosyneStorageType;
                    e.mnemosyneStorageType = next;
                    if (next == 0) e.mnemosyneStorageCount = 0;
                    else if (prev == 0) e.mnemosyneStorageCount = 1;
                    return true;
                }));
        out.add(tierChip(111, 22, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.tier"),
                tiered ? e.mnemosyneStorageTier : 0, 0xFFFFB2DC, (btn, sh) -> {
                    if (!tiered) return false;
                    e.mnemosyneStorageTier = cycle(e.mnemosyneStorageTier, 1, 7, btn == 0 ? 1 : -1);
                    return true;
                }));
        out.add(countChip(201, 22, 76, 16,
                "×" + (e.mnemosyneStorageType == 0 ? 0 : e.mnemosyneStorageCount) + "/" + storageSlots,
                e.mnemosyneStorageType > 0, 0xFF7CEBFF, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    if (e.mnemosyneStorageType == 0) return false;
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    e.mnemosyneStorageCount = clamp(e.mnemosyneStorageCount + delta, 1, storageSlots);
                    return true;
                }));

        // Row 2: Request (0..16), Quantum (0..16), Channel (0..128)
        out.add(unitChip(7, 42, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.request") + ": " + e.mnemosyneRequest + "/" + reqSlots,
                e.mnemosyneRequest > 0, 0xFFFFD872, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 5 : 1);
                    e.mnemosyneRequest = clamp(e.mnemosyneRequest + delta, 0, reqSlots);
                    return true;
                }));
        out.add(unitChip(98, 42, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.quantum") + ": " + e.mnemosyneQuantum + "/" + qcSlots,
                e.mnemosyneQuantum > 0, 0xFF72F2D4, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 5 : 1);
                    e.mnemosyneQuantum = clamp(e.mnemosyneQuantum + delta, 0, qcSlots);
                    return true;
                }));
        out.add(unitChip(189, 42, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.channel") + ": " + e.mnemosyneChannel + "/" + chSlots,
                e.mnemosyneChannel > 0, 0xFFFF96D0, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    e.mnemosyneChannel = clamp(e.mnemosyneChannel + delta, 0, chSlots);
                    return true;
                }));

        // Row 3: Cabin (0..48), Anchor Toggle, Apothic Toggle
        out.add(unitChip(7, 62, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.cabin") + ": " + e.mnemosyneCabin + "/" + cabSlots,
                e.mnemosyneCabin > 0, 0xFFC29BFF, "jei.sakuramemorial.multiblocks.tip.count", (btn, sh) -> {
                    int delta = (btn == 0 ? 1 : -1) * (sh ? 10 : 1);
                    e.mnemosyneCabin = clamp(e.mnemosyneCabin + delta, 0, cabSlots);
                    return true;
                }));
        out.add(toggleChip(98, 62, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.anchor"), e.mnemosyneAnchor, 0xFF62C8FF, (btn, sh) -> {
            e.mnemosyneAnchor = !e.mnemosyneAnchor;
            return true;
        }));
        boolean apothOk = ApothicEnchantingBridge.isLoaded() && MnemosyneUnitKind.APOTHIC_ENCHANTING.isRegistered();
        out.add(apothOk
                ? toggleChip(189, 62, 88, 16, tr("jei.sakuramemorial.multiblocks.lbl.apothic"), e.mnemosyneApothic, 0xFFD88CFF, (btn, sh) -> {
                    e.mnemosyneApothic = !e.mnemosyneApothic;
                    return true;
                })
                : new ChipButton(189, 62, 88, 16,
                        tr("jei.sakuramemorial.multiblocks.lbl.apothic") + ":" + tr("jei.sakuramemorial.multiblocks.off"),
                        0xFF4A4258, false, false, true,
                        List.of(Component.translatable("jei.sakuramemorial.multiblocks.tip.apothic_missing").withStyle(ChatFormatting.GRAY)),
                        null));
    }

    private static ChipButton tierChip(int x, int y, int w, int h, String prefix, int tierIdx, int accent, ClickAction action) {
        return new ChipButton(x, y, w, h,
                prefix + ": " + tierName(tierIdx),
                tierIdx > 0 ? tierAccent(tierIdx, accent) : 0xFF554A66,
                tierIdx > 0, true, true,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.tip.tier").withStyle(ChatFormatting.GRAY)),
                action);
    }

    private static ChipButton countChip(int x, int y, int w, int h, String label, boolean active, int accent, String tipKey, ClickAction action) {
        return new ChipButton(x, y, w, h, label, active ? accent : 0xFF4A4258, active, action != null && active, true,
                List.of(Component.translatable(tipKey).withStyle(ChatFormatting.GRAY)), action);
    }

    private static ChipButton toggleChip(int x, int y, int w, int h, String prefix, boolean on, int accent, ClickAction action) {
        String state = tr(on ? "jei.sakuramemorial.multiblocks.on" : "jei.sakuramemorial.multiblocks.off");
        return new ChipButton(x, y, w, h, prefix + ":" + state, on ? accent : 0xFF4A4258, on, true, true,
                List.of(Component.translatable("jei.sakuramemorial.multiblocks.tip.toggle").withStyle(ChatFormatting.GRAY)), action);
    }

    private static ChipButton unitChip(int x, int y, int w, int h, String label, boolean active, int accent, String tipKey, @Nullable ClickAction action) {
        return new ChipButton(x, y, w, h, label, active ? accent : 0xFF4A4258, active, action != null, true,
                List.of(Component.translatable(tipKey).withStyle(ChatFormatting.GRAY)), action);
    }

    // ==================== JEI Lifecycle ====================

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Entry entry, IFocusGroup focuses) {
        List<ItemStack> materials = computeOrderedMaterials(entry);
        ItemStack book = buildNamedBook(entry, materials);

        if (entry.preview3d) {
            var inAcc = builder.addInvisibleIngredients(RecipeIngredientRole.INPUT);
            for (int i = 0; i < Math.min(materials.size(), MAX_INPUT_SLOTS); i++) {
                inAcc.addItemStack(materials.get(i));
            }
            builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStack(book);
            return;
        }

        for (int i = 0; i < Math.min(materials.size(), MAX_INPUT_SLOTS); i++) {
            int col = i % GRID_COLS;
            int row = i / GRID_COLS;
            ItemStack st = materials.get(i);
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT,
                            GRID_X + col * 18, GRID_Y + row * 18)
                    .addItemStack(st);
            if (st.getCount() > 1) {
                slot.setCustomRenderer(VanillaTypes.ITEM_STACK, COMPACT_ITEM_RENDERER);
            }
            slot.addRichTooltipCallback((view, tooltip) ->
                    view.getDisplayedItemStack().ifPresent(s ->
                            tooltip.add(Component.translatable("gui.sakuramemorial.exact_count",
                                    String.format(Locale.ROOT, "%,d", s.getCount())).withStyle(ChatFormatting.YELLOW))));
        }

        builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_X, OUT_Y)
                .addItemStack(book);
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, Entry entry, IFocusGroup focuses) {
        builder.addInputHandler(new IJeiInputHandler() {
            @Override
            public ScreenRectangle getArea() {
                return entry.preview3d
                        ? new ScreenRectangle(0, 0, WIDTH, HEIGHT)
                        : new ScreenRectangle(0, 0, WIDTH, 82);
            }

            @Override
            public boolean handleInput(double mouseX, double mouseY, IJeiUserInput input) {
                if (input.getKey().getType() != InputConstants.Type.MOUSE) {
                    return false;
                }
                int btn = input.getKey().getValue();
                if (btn != 0 && btn != 1) {
                    return false;
                }
                boolean shift = Screen.hasShiftDown()
                        || (input.getModifiers() & GLFW.GLFW_MOD_SHIFT) != 0;
                for (ChipButton chip : buildChips(entry)) {
                    if (chip.interactive() && chip.action() != null && chip.hit(mouseX, mouseY)) {
                        if (input.isSimulate()) {
                            return true;
                        }
                        if (chip.action().onClick(btn, shift) && chip.refreshLayout()) {
                            refreshJei(entry);
                        }
                        return true;
                    }
                }
                return false;
            }
        });

        if (entry.preview3d) {
            builder.addGuiEventListener(new IJeiGuiEventListener() {
                private int dragButton = -1;

                private boolean inViewport(double mx, double my) {
                    return mx >= VP_X && mx < VP_X + VP_W && my >= VP_Y && my < VP_Y + VP_H;
                }

                @Override
                public ScreenRectangle getArea() {
                    return new ScreenRectangle(0, 0, WIDTH, HEIGHT);
                }

                @Override
                public boolean mouseClicked(double mouseX, double mouseY, int button) {
                    if (inViewport(mouseX, mouseY) && (button == 0 || button == 1 || button == 2)) {
                        dragButton = button;
                        return true;
                    }
                    return false;
                }

                @Override
                public boolean mouseReleased(double mouseX, double mouseY, int button) {
                    if (dragButton == button) {
                        dragButton = -1;
                        return true;
                    }
                    return false;
                }

                @Override
                public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
                    if (dragButton == -1) {
                        return false;
                    }
                    if (dragButton == 0 && !Screen.hasShiftDown()) {
                        entry.camera.orbit(dragX, dragY);
                    } else {
                        MultiblockPreviewSceneRenderer.StructureData data = getStructureData(entry.kind());
                        entry.camera.pan(dragX, dragY, data.boundingRadius());
                    }
                    return true;
                }

                @Override
                public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
                    if (!inViewport(mouseX, mouseY) || scrollY == 0.0) {
                        return false;
                    }
                    if (Screen.hasShiftDown()) {
                        MultiblockPreviewSceneRenderer.StructureData data = getStructureData(entry.kind());
                        entry.camera.stepSlice(scrollY > 0.0 ? 1 : -1, data.minY(), data.maxY());
                    } else {
                        entry.camera.adjustZoom(scrollY);
                    }
                    return true;
                }
            });
        }
    }

    private void refreshJei(Entry current) {
        IJeiRuntime rt = runtimeSupplier.get();
        if (rt == null) {
            return;
        }
        List<Entry> rotated = new ArrayList<>(ENTRIES.size());
        rotated.add(current);
        for (Entry other : ENTRIES) {
            if (other != current) {
                rotated.add(other);
            }
        }
        rt.getRecipesGui().showRecipes(this, rotated, List.of());
    }

    @Override
    public void draw(Entry entry, IRecipeSlotsView slotsView, GuiGraphics g, double mouseX, double mouseY) {
        Kind k = entry.kind();
        // Outer card
        g.fill(0, 0, WIDTH, HEIGHT, k.border);
        g.fill(1, 1, WIDTH - 1, HEIGHT - 1, k.bg);
        g.fill(1, 1, WIDTH - 1, 2, k.accent);

        Font font = Minecraft.getInstance().font;
        // Header title & dimensions at crisp 1.0F (never scale down CJK text)
        String dimsText = k.dims;
        int dimsW = font.width(dimsText);
        int dimsX = WIDTH - 86 - dimsW;
        g.drawString(font, dimsText, dimsX, 7, 0xFFBFB8CE, false);

        String titleText = Component.translatable(k.nameKey).getString();
        int maxTitleW = Math.max(48, dimsX - 11);
        drawFittedLeft(g, font, titleText, 7, 7, maxTitleW, k.accent);

        if (entry.preview3d) {
            drawPreview3dBody(entry, g, font, mouseX, mouseY);
            return;
        }

        // Controls panel box
        g.fill(4, 20, WIDTH - 4, 81, k.border);
        g.fill(5, 21, WIDTH - 5, 80, 0xFF120E1D);

        // Chips
        drawChips(buildChips(entry), g, font, mouseX, mouseY);

        // 9×4 input grid recesses
        for (int r = 0; r < GRID_ROWS; r++) {
            for (int c = 0; c < GRID_COLS; c++) {
                int sx = GRID_X + c * 18 - 1;
                int sy = GRID_Y + r * 18 - 1;
                g.fill(sx, sy, sx + 18, sy + 18, k.border);
                g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF0E0A17);
            }
        }

        // Animated arrow pointing to written_book output
        int ax = 201;
        int ay = 118;
        g.fill(ax, ay + 2, ax + 14, ay + 6, 0xFF2E2644);
        float anim = ((System.currentTimeMillis() / 70L) % 21L) / 20.0F;
        int fillW = Math.round(14 * anim);
        if (fillW > 0) {
            g.fillGradient(ax, ay + 2, ax + fillW, ay + 6, k.accent, 0xFFFFFFFF);
        }
        g.fill(ax + 14, ay, ax + 15, ay + 8, k.accent);
        g.fill(ax + 15, ay + 1, ax + 16, ay + 7, k.accent);
        g.fill(ax + 16, ay + 2, ax + 17, ay + 6, 0xFFFFFFFF);

        // Output slot recess + crisp 1.0F label
        g.fill(OUT_X - 2, OUT_Y - 2, OUT_X + 18, OUT_Y + 18, k.accent);
        g.fill(OUT_X - 1, OUT_Y - 1, OUT_X + 17, OUT_Y + 17, 0xFF100C1A);
        String bookLabel = tr("jei.sakuramemorial.multiblocks.book_label");
        g.drawString(font, bookLabel, OUT_X + 8 - font.width(bookLabel) / 2, OUT_Y + 22, k.accent, false);

        // Crisp 1.0F footer hint
        String footerText = tr("jei.sakuramemorial.multiblocks.footer");
        drawFittedLeft(g, font, footerText, 7, 165, WIDTH - 14, 0xFFAFA8C0);
    }

    private void drawPreview3dBody(Entry entry, GuiGraphics g, Font font, double mouseX, double mouseY) {
        Kind k = entry.kind();
        // Viewport border frame
        g.fill(VP_X - 1, VP_Y - 1, VP_X + VP_W + 1, VP_Y + VP_H + 1, k.border);

        MultiblockPreviewSceneRenderer.StructureData data = getStructureData(k);
        int vpBg = darkenColor(k.bg, 0.78F);
        int visibleBlocks = MultiblockPreviewSceneRenderer.renderViewport(
                g, data, entry.camera, VP_X, VP_Y, VP_W, VP_H, vpBg);

        // Top-left HUD badge (visible block count at crisp 1.0F)
        String blockBadge = Component.translatable("jei.sakuramemorial.multiblocks.preview.blocks",
                String.format(Locale.ROOT, "%,d", visibleBlocks)).getString();
        int badgeW = font.width(blockBadge) + 8;
        g.fill(VP_X + 3, VP_Y + 3, VP_X + 3 + badgeW, VP_Y + 16, 0x99100C1C);
        g.drawString(font, blockBadge, VP_X + 7, VP_Y + 6, 0xFFE6E0F5, false);

        // Bottom-left compact interaction hint at crisp 1.0F
        String hint = trimToWidth(font, tr("jei.sakuramemorial.multiblocks.preview.hint"), VP_W - 48);
        int hintW = font.width(hint) + 8;
        g.fill(VP_X + 3, VP_Y + VP_H - 15, VP_X + 3 + hintW, VP_Y + VP_H - 2, 0x88100C1C);
        g.drawString(font, hint, VP_X + 7, VP_Y + VP_H - 12, 0xFFC5BDDD, false);

        // Bottom-right mini 3D RGB orientation compass (1.0F labels)
        drawOrientationCompass(g, font, VP_X + VP_W - 19, VP_Y + VP_H - 19, entry.camera.yaw(), entry.camera.pitch());

        // Header + bottom toolbar chips
        drawChips(buildChips(entry), g, font, mouseX, mouseY);
    }

    private static void drawChips(List<ChipButton> chips, GuiGraphics g, Font font, double mouseX, double mouseY) {
        for (ChipButton chip : chips) {
            boolean hov = chip.interactive() && chip.hit(mouseX, mouseY);
            int border = hov ? 0xFFFFFFFF : chip.accent();
            int fill = chip.active() ? 0xFF28203D : 0xFF191426;
            if (hov) fill = 0xFF392E55;
            g.fill(chip.x(), chip.y(), chip.x() + chip.w(), chip.y() + chip.h(), border);
            g.fill(chip.x() + 1, chip.y() + 1, chip.x() + chip.w() - 1, chip.y() + chip.h() - 1, fill);
            if (chip.active()) {
                g.fill(chip.x() + 2, chip.y() + 2, chip.x() + 4, chip.y() + chip.h() - 2, chip.accent());
            }
            int color = chip.interactive() ? 0xFFFFFFFF : 0xFFB0A8C0;
            int maxW = Math.max(8, chip.w() - (chip.active() ? 7 : 4));
            String text = chip.label();
            int rawW = font.width(text);
            int offsetX = chip.active() ? 1 : 0;
            if (rawW <= maxW) {
                int tx = chip.x() + (chip.w() - rawW) / 2 + offsetX;
                int ty = chip.y() + (chip.h() - 8) / 2;
                g.drawString(font, text, tx, ty, color, false);
            } else if (containsCjk(text)) {
                // CJK glyphs stay at 1.0F so 16px Unifont strokes never blur
                String trimmed = trimToWidth(font, text, maxW);
                int tw = font.width(trimmed);
                int tx = chip.x() + Math.max(2, (chip.w() - tw) / 2 + offsetX);
                int ty = chip.y() + (chip.h() - 8) / 2;
                g.drawString(font, trimmed, tx, ty, color, false);
            } else {
                float sc = Math.max(0.76F, (float) maxW / (float) rawW);
                while (text.length() > 3 && font.width(text) * sc > maxW) {
                    text = text.substring(0, text.length() - 2) + "…";
                }
                int tw = Math.round(font.width(text) * sc);
                int tx = chip.x() + Math.max(2, (chip.w() - tw) / 2 + offsetX);
                int ty = chip.y() + Math.max(2, (chip.h() - Math.round(8 * sc)) / 2);
                drawScaled(g, font, text, tx, ty, sc, color);
            }
        }
    }

    private static void drawOrientationCompass(GuiGraphics g, Font font, int cx, int cy, float yaw, float pitch) {
        Matrix4f rot = new Matrix4f()
                .rotateX((float) Math.toRadians(pitch))
                .rotateY((float) Math.toRadians(yaw));

        Vector3f[] dirs = {
                rot.transformDirection(new Vector3f(1.0F, 0.0F, 0.0F)),   // +X (East)
                rot.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F)),   // +Y (Up)
                rot.transformDirection(new Vector3f(0.0F, 0.0F, -1.0F))   // -Z (North)
        };
        int[] colors = { 0xFFFF6B7A, 0xFF72FF9C, 0xFF66E0FF };
        String[] labels = {
                Component.translatable("jei.sakuramemorial.multiblock.axis.east").getString(),
                Component.translatable("jei.sakuramemorial.multiblock.axis.up").getString(),
                Component.translatable("jei.sakuramemorial.multiblock.axis.north").getString()
        };
        Integer[] order = { 0, 1, 2 };
        java.util.Arrays.sort(order, Comparator.comparingDouble(i -> dirs[i].z));

        g.fill(cx - 16, cy - 16, cx + 17, cy + 17, 0x88100C1C);
        float len = 8.0F;
        for (int idx : order) {
            Vector3f v = dirs[idx];
            int ex = cx + Math.round(v.x * len);
            int ey = cy - Math.round(v.y * len);
            drawPixelLine(g, cx, cy, ex, ey, colors[idx]);
            int lw = font.width(labels[idx]);
            int lx = clamp(cx + Math.round(v.x * (len + 4.5F)) - lw / 2, cx - 15, cx + 16 - lw);
            int ly = clamp(cy - Math.round(v.y * (len + 4.5F)) - 4, cy - 15, cy + 16 - 8);
            g.drawString(font, labels[idx], lx, ly, colors[idx], false);
        }
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFEAE4F8);
    }

    private static void drawPixelLine(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        if (steps == 0) {
            g.fill(x0, y0, x0 + 1, y0 + 1, color);
            return;
        }
        for (int i = 0; i <= steps; i++) {
            int px = x0 + Math.round((float) (x1 - x0) * i / steps);
            int py = y0 + Math.round((float) (y1 - y0) * i / steps);
            g.fill(px, py, px + 1, py + 1, color);
        }
    }

    private static int darkenColor(int argb, float factor) {
        int r = Math.round(((argb >> 16) & 0xFF) * factor);
        int g = Math.round(((argb >> 8) & 0xFF) * factor);
        int b = Math.round((argb & 0xFF) * factor);
        return (r << 16) | (g << 8) | b;
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, Entry entry, IRecipeSlotsView slotsView, double mouseX, double mouseY) {
        for (ChipButton chip : buildChips(entry)) {
            if (chip.hit(mouseX, mouseY)) {
                tooltip.addAll(chip.tooltip());
                return;
            }
        }
        if (!entry.preview3d && mouseX >= 200 && mouseX <= 220 && mouseY >= 112 && mouseY <= 132) {
            tooltip.add(Component.translatable("jei.sakuramemorial.multiblocks.tip.book_output").withStyle(ChatFormatting.AQUA));
        }
    }

    // ==================== Lookup Helpers ====================

    @Nullable
    private static AstralSpireCellTier findSpireCell(boolean ae, int rank) {
        for (AstralSpireCellTier t : AstralSpireCellTier.values()) {
            if (t.isAe() == ae && t.getTierRank() == rank) return t;
        }
        return null;
    }

    @Nullable
    private static Item findPantheonUnit(PermafrostPantheonUnitKind.Category cat, int rank) {
        for (PermafrostPantheonUnitKind k : PermafrostPantheonUnitKind.values()) {
            if (k.getCategory() == cat && k.getTier().rank() == rank && k.getBlockOrNull() != null) {
                return k.getBlockOrNull().asItem();
            }
        }
        return null;
    }

    @Nullable
    private static Item findPlanisphereUnit(SomniumPlanisphereUnitKind.Category cat, int rank) {
        for (SomniumPlanisphereUnitKind k : SomniumPlanisphereUnitKind.values()) {
            if (k.getCategory() == cat && k.getTier().rank() == rank && k.getBlockOrNull() != null) {
                return k.getBlockOrNull().asItem();
            }
        }
        return null;
    }

    @Nullable
    private static Item findWonderlandUnit(SakuraWonderlandUnitKind.Category cat, int rank) {
        for (SakuraWonderlandUnitKind k : SakuraWonderlandUnitKind.values()) {
            if (k.getCategory() == cat && k.getTier().rank() == rank && k.getBlockOrNull() != null) {
                return k.getBlockOrNull().asItem();
            }
        }
        return null;
    }

    private static String tierName(int idx) {
        return switch (idx) {
            case 0 -> tr("jei.sakuramemorial.multiblocks.tier.none");
            case 1 -> tr("jei.sakuramemorial.multiblocks.tier.sakura");
            case 2 -> tr("jei.sakuramemorial.multiblocks.tier.glacial");
            case 3 -> tr("jei.sakuramemorial.multiblocks.tier.astral");
            case 4 -> tr("jei.sakuramemorial.multiblocks.tier.memorial");
            case 5 -> tr("jei.sakuramemorial.multiblocks.tier.miracle");
            case 6 -> tr("jei.sakuramemorial.multiblocks.tier.fathomless");
            case 7 -> tr("jei.sakuramemorial.multiblocks.tier.genesis");
            default -> "?";
        };
    }

    private static int tierAccent(int idx, int fallback) {
        return switch (idx) {
            case 1 -> 0xFFFF96C8;
            case 2 -> 0xFF7CEBFF;
            case 3 -> 0xFFFFE055;
            case 4 -> 0xFFD87DFF;
            case 5 -> 0xFF88F4FF;
            case 6 -> 0xFF9E88FF;
            case 7 -> 0xFFFFF2A6;
            default -> fallback;
        };
    }

    private static String tr(String key) {
        return Component.translatable(key).getString();
    }

    private static int cycle(int val, int min, int max, int delta) {
        int span = max - min + 1;
        return min + Math.floorMod(val - min + delta, span);
    }

    private static int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(max, val));
    }

    private static boolean containsCjk(String text) {
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if ((c >= '\u2E80' && c <= '\u9FFF')
                    || (c >= '\uF900' && c <= '\uFAFF')
                    || (c >= '\uFF00' && c <= '\uFFEF')) {
                return true;
            }
        }
        return false;
    }

    private static String trimToWidth(Font font, String text, int maxW) {
        if (font.width(text) <= maxW) {
            return text;
        }
        String s = text;
        while (s.length() > 1 && font.width(s + "…") > maxW) {
            s = s.substring(0, s.length() - 1);
        }
        return s + "…";
    }

    private static void drawFittedLeft(GuiGraphics g, Font font, String text, int x, int y, int maxW, int color) {
        int rawW = font.width(text);
        if (rawW <= maxW) {
            g.drawString(font, text, x, y, color, false);
            return;
        }
        if (containsCjk(text)) {
            g.drawString(font, trimToWidth(font, text, maxW), x, y, color, false);
            return;
        }
        float sc = Math.max(0.76F, (float) maxW / (float) rawW);
        drawScaled(g, font, text, x, y + Math.round((1.0F - sc) * 3.0F), sc, color);
    }

    private static void drawScaled(GuiGraphics g, Font font, String text, int x, int y, float scale, int color) {
        if (scale >= 0.99F) {
            g.drawString(font, text, x, y, color, false);
            return;
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.drawString(font, text, 0, 0, color, false);
        g.pose().popPose();
    }
}
