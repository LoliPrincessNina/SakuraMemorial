package com.sakurarina.sakuramemorial.compat.jei;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.compat.mekanism.MekanismJeiBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.sakurarina.sakuramemorial.machine.GeneratorFuelHelper;
import com.sakurarina.sakuramemorial.machine.SakuraMachineType;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat;
import com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper;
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
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * JEI reference category for the single-block <b>Sakura Generator</b> (繁櫻聚能儀):
 * displays all valid coolants (Glacial Aether, Liquid Powder Snow, Water) and all valid
 * solid, fluid, and Mekanism chemical fuels. When {@code astral_spire.inheritBasicGeneratorFuels}
 * is enabled, the Astral Convergence Spire Controller is also registered as a catalyst.
 */
public final class SakuraGeneratorJeiCategory implements IRecipeCategory<SakuraGeneratorJeiCategory.Entry> {

    public static final RecipeType<Entry> RECIPE_TYPE =
            RecipeType.create(SakuraMemorial.MOD_ID, "sakura_generator_info", Entry.class);

    private static final int WIDTH = 196;
    private static final int HEIGHT = 44;

    private static final DecimalFormat RATE_FMT =
            new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(Locale.ROOT));

    public enum Kind {
        COOLANT,
        SOLID_FUEL,
        FLUID_FUEL,
        CHEMICAL_FUEL
    }

    public record Entry(
            ResourceLocation id,
            Kind kind,
            int burnTicks,
            long baseAePerTick,
            @Nullable ItemStack fuelItem,
            @Nullable FluidStack fluidStack,
            @Nullable Object chemicalStack,
            String roleKey,
            Component costText,
            String valueText
    ) {
    }

    private final IDrawable icon;

    public SakuraGeneratorJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableIngredient(
                VanillaTypes.ITEM_STACK,
                new ItemStack(SakuraMachineType.SAKURA_GENERATOR.getBlock())
        );
    }

    private static ResourceLocation safeEntryId(String prefix, ResourceLocation target) {
        String clean = (target.getNamespace() + "_" + target.getPath()).replace('/', '_');
        return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "generator_info/" + prefix + "_" + clean);
    }

    public static List<Entry> collectEntries() {
        List<Entry> list = new ArrayList<>();
        long aePerTick = Math.round(GeneratorFuelHelper.AE_PER_BURN_TICK);

        // 1. Coolants (highest multiplier first)
        addCoolant(list, ModFluids.GLACIAL_AETHER.source().get(), GeneratorFuelHelper.GLACIAL_AETHER_COOLANT_MULTIPLIER);
        addCoolant(list, ModFluids.POWDER_SNOW.source().get(), GeneratorFuelHelper.POWDER_SNOW_COOLANT_MULTIPLIER);
        addCoolant(list, Fluids.WATER, GeneratorFuelHelper.WATER_COOLANT_MULTIPLIER);

        // 2. Mekanism Chemical Fuels (when Mekanism is loaded)
        if (PhasorChemicalBridge.isMekanismLoaded()) {
            for (ResourceLocation chemId : List.of(
                    ResourceLocation.fromNamespaceAndPath("mekanism", "ethene"),
                    ResourceLocation.fromNamespaceAndPath("mekanism", "hydrogen"))) {
                double ticksPerMb = GeneratorFuelHelper.getKnownChemicalFuelBurnTicksPerMb(chemId);
                Object chemStack = PhasorChemicalBridge.createChemicalStackById(chemId, GeneratorFuelHelper.CHEMICAL_UNIT_MB);
                if (ticksPerMb > 0.0 && chemStack != null) {
                    int burnTicks = Math.max(1, (int) Math.round(ticksPerMb * GeneratorFuelHelper.CHEMICAL_UNIT_MB));
                    double mbPerTick = (double) GeneratorFuelHelper.CHEMICAL_UNIT_MB / burnTicks;
                    list.add(new Entry(
                            safeEntryId("chem", chemId),
                            Kind.CHEMICAL_FUEL,
                            burnTicks,
                            aePerTick,
                            null,
                            null,
                            chemStack,
                            "gui.sakuramemorial.spire.jei.role.chemical_fuel",
                            Component.literal(RATE_FMT.format(mbPerTick) + " mB/t"),
                            "+" + AstralSpireEnergyFormat.formatLong(aePerTick) + " AE/t"
                    ));
                }
            }
        }

        // 3. Fluid Fuels (source-normalized, sorted by burn ticks/mB descending)
        record FluidCandidate(Fluid fluid, ResourceLocation id, double ticksPerMb) {
        }
        Set<Fluid> seenFluids = new LinkedHashSet<>();
        List<FluidCandidate> fluidCandidates = new ArrayList<>();
        for (Fluid raw : BuiltInRegistries.FLUID) {
            if (raw == Fluids.EMPTY) {
                continue;
            }
            Fluid src = AstralSpireFuelHelper.normalizeToSource(raw);
            if (!seenFluids.add(src)) {
                continue;
            }
            double tpm = GeneratorFuelHelper.getFluidBurnTicksPerMb(src);
            if (tpm > 0.0) {
                fluidCandidates.add(new FluidCandidate(src, BuiltInRegistries.FLUID.getKey(src), tpm));
            }
        }
        fluidCandidates.sort(Comparator.comparingDouble(FluidCandidate::ticksPerMb).reversed());
        for (FluidCandidate fc : fluidCandidates) {
            int burnTicks = Math.max(1, (int) Math.round(fc.ticksPerMb() * GeneratorFuelHelper.FLUID_UNIT_MB));
            double mbPerTick = (double) GeneratorFuelHelper.FLUID_UNIT_MB / burnTicks;
            list.add(new Entry(
                    safeEntryId("fluid", fc.id()),
                    Kind.FLUID_FUEL,
                    burnTicks,
                    aePerTick,
                    null,
                    new FluidStack(fc.fluid(), GeneratorFuelHelper.FLUID_UNIT_MB),
                    null,
                    "gui.sakuramemorial.spire.jei.role.fluid_fuel",
                    Component.literal(RATE_FMT.format(mbPerTick) + " mB/t"),
                    "+" + AstralSpireEnergyFormat.formatLong(aePerTick) + " AE/t"
            ));
        }

        // 4. Solid Fuels (sorted by burn ticks descending)
        record SolidCandidate(Item item, ResourceLocation id, int burnTicks) {
        }
        List<SolidCandidate> solidCandidates = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) {
                continue;
            }
            ItemStack st = new ItemStack(item);
            int burn = GeneratorFuelHelper.getSolidBurnTicks(st);
            if (burn > 0) {
                solidCandidates.add(new SolidCandidate(item, BuiltInRegistries.ITEM.getKey(item), burn));
            }
        }
        solidCandidates.sort(Comparator.comparingInt(SolidCandidate::burnTicks).reversed());
        for (SolidCandidate sc : solidCandidates) {
            list.add(new Entry(
                    safeEntryId("solid", sc.id()),
                    Kind.SOLID_FUEL,
                    sc.burnTicks(),
                    aePerTick,
                    new ItemStack(sc.item()),
                    null,
                    null,
                    "gui.sakuramemorial.spire.jei.role.solid_fuel",
                    Component.translatable("gui.sakuramemorial.spire.jei.cost_solid", sc.burnTicks()),
                    "+" + AstralSpireEnergyFormat.formatLong(aePerTick) + " AE/t"
            ));
        }

        return list;
    }

    private static void addCoolant(List<Entry> list, Fluid fluid, double mult) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return;
        }
        Fluid src = AstralSpireFuelHelper.normalizeToSource(fluid);
        ResourceLocation fid = BuiltInRegistries.FLUID.getKey(src);
        list.add(new Entry(
                safeEntryId("coolant", fid),
                Kind.COOLANT,
                1,
                0L,
                null,
                new FluidStack(src, GeneratorFuelHelper.COOLANT_BATCH_MB),
                null,
                "gui.sakuramemorial.generator.jei.role.coolant",
                Component.translatable("gui.sakuramemorial.generator.jei.cost_coolant",
                        GeneratorFuelHelper.COOLANT_BATCH_MB),
                AstralSpireFuelHelper.formatMultiplier(mult)
        ));
    }

    @Override
    public RecipeType<Entry> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.sakuramemorial.sakura_generator");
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
        return recipe.id();
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, Entry recipe, IFocusGroup focuses) {
        if (recipe.kind() == Kind.SOLID_FUEL && recipe.fuelItem() != null) {
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 14)
                    .addIngredient(VanillaTypes.ITEM_STACK, recipe.fuelItem());
        } else if ((recipe.kind() == Kind.COOLANT || recipe.kind() == Kind.FLUID_FUEL) && recipe.fluidStack() != null) {
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 14)
                    .setFluidRenderer(Math.max(1, recipe.fluidStack().getAmount()), false, 16, 16)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.fluidStack());
        } else if (recipe.kind() == Kind.CHEMICAL_FUEL && recipe.chemicalStack() != null) {
            MekanismJeiBridge.addChemicalSlot(
                    builder, RecipeIngredientRole.INPUT, 10, 14, 16, 16, -1L, recipe.chemicalStack());
        }
    }

    @Override
    public void draw(Entry recipe, IRecipeSlotsView slotsView, GuiGraphics g, double mouseX, double mouseY) {
        g.fill(0, 0, WIDTH, HEIGHT, 0xFF624252);
        g.fill(1, 1, WIDTH - 1, HEIGHT - 1, 0xFF201A30);
        g.fill(9, 13, 27, 31, 0xFF7B6399);
        g.fill(10, 14, 26, 30, 0xFF141020);

        Font font = Minecraft.getInstance().font;
        int roleColor = switch (recipe.kind()) {
            case COOLANT -> 0xFF78E4FF;
            case SOLID_FUEL -> 0xFFFF98D6;
            case FLUID_FUEL -> 0xFFFFB86C;
            case CHEMICAL_FUEL -> 0xFF98F5A8;
        };

        g.drawString(font, Component.translatable(recipe.roleKey()), 34, 6, roleColor, false);
        g.drawString(font, Component.translatable("gui.sakuramemorial.spire.jei.cost", recipe.costText()), 34, 18, 0xFFD8D0E8, false);
        String row3Key = recipe.kind() == Kind.COOLANT
                ? "gui.sakuramemorial.spire.jei.multiplier"
                : "gui.sakuramemorial.spire.jei.output";
        int row3Color = recipe.kind() == Kind.COOLANT ? 0xFF8CEEFF : 0xFFFFE066;
        g.drawString(font, Component.translatable(row3Key, recipe.valueText()), 34, 30, row3Color, false);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, Entry recipe, IRecipeSlotsView slotsView, double mouseX, double mouseY) {
        if (mouseX < 30 || mouseX > WIDTH - 2 || mouseY < 2 || mouseY > HEIGHT - 2) {
            return;
        }
        if (recipe.kind() == Kind.COOLANT) {
            tooltip.add(Component.translatable("gui.sakuramemorial.generator.jei.coolant_note")
                    .withStyle(ChatFormatting.AQUA));
        } else {
            BigInteger totalAe = BigInteger.valueOf(Math.max(0L, recipe.baseAePerTick()))
                    .multiply(BigInteger.valueOf(Math.max(1, recipe.burnTicks())));
            String secs = RATE_FMT.format(recipe.burnTicks() / 20.0);
            tooltip.add(Component.translatable("gui.sakuramemorial.spire.jei.total_energy",
                    AstralSpireEnergyFormat.format(totalAe), recipe.burnTicks(), secs)
                    .withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.translatable("gui.sakuramemorial.generator.jei.fuel_note")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
