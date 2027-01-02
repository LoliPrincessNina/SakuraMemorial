package com.sakurarina.sakuramemorial.compat.jei;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.compat.mekanism.MekanismJeiBridge;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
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
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Compact JEI reference category for the Astral Convergence Spire:
 * Left icon (Item / Fluid / Mekanism Chemical) + 3 clean rows on the right:
 * 1. Role (T1–T3 Coolant / Solid / Fluid / Chemical Fuel)
 * 2. Consumption rate / tick
 * 3. Generation rate / tick (for fuels) or Coolant Multiplier (for coolants)
 * Plus rich hover tooltips showing tier notes, total AE per unit, and burn duration.
 */
public final class AstralSpireJeiCategory implements IRecipeCategory<AstralSpireJeiCategory.Entry> {

    public static final RecipeType<Entry> RECIPE_TYPE =
            RecipeType.create(SakuraMemorial.MOD_ID, "astral_convergence_spire_info", Entry.class);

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
            int tier,
            int burnTicks,
            long baseAePerTick,
            @Nullable ItemStack fuelItem,
            @Nullable FluidStack fluidStack,
            @Nullable Object chemicalStack,
            @Nullable FluidStack byproductFluidStack,
            @Nullable Object byproductChemicalStack,
            String roleKey,
            Component costText,
            String valueText,
            @Nullable Component byproductRateText
    ) {
        public boolean hasByproduct() {
            return byproductFluidStack != null || byproductChemicalStack != null;
        }
    }

    private final IDrawable icon;

    public AstralSpireJeiCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableIngredient(
                VanillaTypes.ITEM_STACK,
                new ItemStack(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get())
        );
    }

    private static String formatMbPerTick(double mb, int ticks) {
        double perTick = mb / Math.max(1, ticks);
        return RATE_FMT.format(perTick) + " mB/t";
    }

    private static ResourceLocation safeEntryId(String prefix, ResourceLocation target) {
        String clean = (target.getNamespace() + "_" + target.getPath()).replace('/', '_');
        return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "spire_info/" + prefix + "_" + clean);
    }

    public static List<Entry> collectEntries() {
        List<Entry> list = new ArrayList<>();

        // 1. Dynamic Config-Driven Coolants (Fluid, Solid & Mekanism Chemical; T3 -> T2 -> T1, multiplier desc)
        for (AstralSpireFuelHelper.CoolantSpec coolant : AstralSpireFuelHelper.getAllCoolantSpecs()) {
            String roleKey = switch (coolant.tier()) {
                case 3 -> "gui.sakuramemorial.spire.jei.role.coolant_t3";
                case 2 -> "gui.sakuramemorial.spire.jei.role.coolant_t2";
                default -> "gui.sakuramemorial.spire.jei.role.coolant_t1";
            };
            ItemStack inSolid = null;
            FluidStack inFluid = null;
            Object inChem = null;
            Component costComponent;
            String prefix;
            if (coolant.isSolid()) {
                if (coolant.item() == null) {
                    continue;
                }
                inSolid = new ItemStack(coolant.item(), Math.max(1, coolant.mbPerInterval()));
                costComponent = Component.translatable("gui.sakuramemorial.spire.jei.cost_solid_coolant",
                        coolant.mbPerInterval(), RATE_FMT.format(coolant.intervalTicks() / 20.0));
                prefix = "solid_coolant";
            } else if (coolant.isChemical()) {
                if (!PhasorChemicalBridge.isMekanismLoaded()) {
                    continue;
                }
                inChem = PhasorChemicalBridge.createChemicalStackById(coolant.id(), Math.max(1, coolant.mbPerInterval()));
                if (inChem == null) {
                    continue;
                }
                costComponent = Component.literal(formatMbPerTick(coolant.mbPerInterval(), coolant.intervalTicks()));
                prefix = "chem_coolant";
            } else if (coolant.fluid() != null) {
                inFluid = new FluidStack(coolant.fluid(), Math.max(1, coolant.mbPerInterval()));
                costComponent = Component.literal(formatMbPerTick(coolant.mbPerInterval(), coolant.intervalTicks()));
                prefix = "coolant";
            } else {
                continue;
            }

            FluidStack bpFluid = null;
            Object bpChem = null;
            Component bpRate = null;
            if (coolant.hasByproduct() && coolant.byproduct() != null) {
                var bp = coolant.byproduct();
                if (bp.isChemical()) {
                    if (PhasorChemicalBridge.isMekanismLoaded()) {
                        bpChem = PhasorChemicalBridge.createChemicalStackById(bp.id(), Math.max(1, bp.amountMb()));
                    }
                } else {
                    var f = BuiltInRegistries.FLUID.get(bp.id());
                    if (f != net.minecraft.world.level.material.Fluids.EMPTY) {
                        bpFluid = new FluidStack(f, Math.max(1, bp.amountMb()));
                    }
                }
                if (bpFluid != null || bpChem != null) {
                    bpRate = Component.literal(formatMbPerTick(bp.amountMb(), coolant.intervalTicks()));
                }
            }

            list.add(new Entry(
                    safeEntryId(prefix, coolant.id()),
                    Kind.COOLANT,
                    coolant.tier(),
                    coolant.intervalTicks(),
                    0L,
                    inSolid,
                    inFluid,
                    inChem,
                    bpFluid,
                    bpChem,
                    roleKey,
                    costComponent,
                    coolant.multiplierLabel(),
                    bpRate
            ));
        }

        // 2. Exclusive Solid Fuels
        for (AstralSpireFuelHelper.ExclusiveFuelEntry fe : AstralSpireFuelHelper.getExclusiveFuelEntries()) {
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(fe.item());
            list.add(new Entry(
                    safeEntryId("solid", itemId),
                    Kind.SOLID_FUEL,
                    0,
                    fe.burnTicks(),
                    fe.baseAePerTick(),
                    new ItemStack(fe.item()),
                    null,
                    null,
                    null,
                    null,
                    "gui.sakuramemorial.spire.jei.role.solid_fuel",
                    Component.translatable("gui.sakuramemorial.spire.jei.cost_solid", fe.burnTicks()),
                    "+" + AstralSpireEnergyFormat.formatLong(fe.baseAePerTick()) + " AE/t",
                    null
            ));
        }

        // 3. Exclusive Fluid Fuels
        for (AstralSpireFuelHelper.ExclusiveFluidFuelEntry fl : AstralSpireFuelHelper.getExclusiveFluidFuelEntries()) {
            ResourceLocation fluidId = BuiltInRegistries.FLUID.getKey(fl.fluid());
            list.add(new Entry(
                    safeEntryId("fluid", fluidId),
                    Kind.FLUID_FUEL,
                    0,
                    fl.burnTicksPerUnit(),
                    fl.baseAePerTick(),
                    null,
                    new FluidStack(fl.fluid(), Math.max(1, fl.unitMb())),
                    null,
                    null,
                    null,
                    "gui.sakuramemorial.spire.jei.role.fluid_fuel",
                    Component.literal(formatMbPerTick(fl.unitMb(), fl.burnTicksPerUnit())),
                    "+" + AstralSpireEnergyFormat.formatLong(fl.baseAePerTick()) + " AE/t",
                    null
            ));
        }

        // 4. Exclusive Chemical Fuels (when Mekanism is loaded)
        if (PhasorChemicalBridge.isMekanismLoaded()) {
            for (AstralSpireFuelHelper.ExclusiveChemicalFuelEntry ch : AstralSpireFuelHelper.getExclusiveChemicalFuelEntries()) {
                Object chemStack = PhasorChemicalBridge.createChemicalStackById(ch.chemicalId(), ch.unitMb());
                if (chemStack != null) {
                    list.add(new Entry(
                            safeEntryId("chem", ch.chemicalId()),
                            Kind.CHEMICAL_FUEL,
                            0,
                            ch.burnTicksPerUnit(),
                            ch.baseAePerTick(),
                            null,
                            null,
                            chemStack,
                            null,
                            null,
                            "gui.sakuramemorial.spire.jei.role.chemical_fuel",
                            Component.literal(formatMbPerTick(ch.unitMb(), ch.burnTicksPerUnit())),
                            "+" + AstralSpireEnergyFormat.formatLong(ch.baseAePerTick()) + " AE/t",
                            null
                    ));
                }
            }
        }

        return list;
    }

    @Override
    public RecipeType<Entry> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.sakuramemorial.astral_convergence_spire");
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
        if ((recipe.kind() == Kind.SOLID_FUEL || recipe.kind() == Kind.COOLANT) && recipe.fuelItem() != null) {
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 14)
                    .addIngredient(VanillaTypes.ITEM_STACK, recipe.fuelItem());
        } else if ((recipe.kind() == Kind.COOLANT || recipe.kind() == Kind.FLUID_FUEL) && recipe.fluidStack() != null) {
            builder.addSlot(RecipeIngredientRole.INPUT, 10, 14)
                    .setFluidRenderer(Math.max(1, recipe.fluidStack().getAmount()), false, 16, 16)
                    .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.fluidStack());
        } else if ((recipe.kind() == Kind.CHEMICAL_FUEL || recipe.kind() == Kind.COOLANT) && recipe.chemicalStack() != null) {
            MekanismJeiBridge.addChemicalSlot(
                    builder, RecipeIngredientRole.INPUT, 10, 14, 16, 16, -1L, recipe.chemicalStack());
        }

        // Optional coolant byproduct output slot on the right side
        if (recipe.kind() == Kind.COOLANT) {
            int outX = WIDTH - 26;
            int outY = 14;
            if (recipe.byproductFluidStack() != null) {
                builder.addSlot(RecipeIngredientRole.OUTPUT, outX, outY)
                        .setFluidRenderer(Math.max(1, recipe.byproductFluidStack().getAmount()), false, 16, 16)
                        .addIngredient(NeoForgeTypes.FLUID_STACK, recipe.byproductFluidStack());
            } else if (recipe.byproductChemicalStack() != null) {
                MekanismJeiBridge.addChemicalSlot(
                        builder, RecipeIngredientRole.OUTPUT, outX, outY, 16, 16, -1L, recipe.byproductChemicalStack());
            }
        }
    }

    @Override
    public void draw(Entry recipe, IRecipeSlotsView slotsView, GuiGraphics g, double mouseX, double mouseY) {
        // Sakura-themed dark card frame
        g.fill(0, 0, WIDTH, HEIGHT, 0xFF624252);
        g.fill(1, 1, WIDTH - 1, HEIGHT - 1, 0xFF201A30);
        // Left icon slot recess (16×16 at x=10, y=14)
        g.fill(9, 13, 27, 31, 0xFF7B6399);
        g.fill(10, 14, 26, 30, 0xFF141020);

        Font font = Minecraft.getInstance().font;
        if (recipe.hasByproduct()) {
            int outX = WIDTH - 26;
            g.fill(outX - 1, 13, outX + 17, 31, 0xFF5A998E);
            g.fill(outX, 14, outX + 16, 30, 0xFF141020);
            g.drawString(font, "→", outX - 11, 18, 0xFF8CEEFF, false);
        }
        int roleColor = switch (recipe.kind()) {
            case COOLANT -> 0xFF78E4FF;
            case SOLID_FUEL -> 0xFFFF98D6;
            case FLUID_FUEL -> 0xFFFFB86C;
            case CHEMICAL_FUEL -> 0xFF98F5A8;
        };

        // Row 1: Role (Coolant tier / Solid / Fluid / Chemical Fuel)
        g.drawString(font, Component.translatable(recipe.roleKey()), 34, 6, roleColor, false);
        // Row 2: Consumption efficiency / tick
        g.drawString(font, Component.translatable("gui.sakuramemorial.spire.jei.cost", recipe.costText()), 34, 18, 0xFFD8D0E8, false);
        // Row 3: Multiplier for Coolants vs Generation rate for Fuels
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
            String noteKey = switch (recipe.tier()) {
                case 3 -> "gui.sakuramemorial.spire.jei.coolant_t3_note";
                case 2 -> "gui.sakuramemorial.spire.jei.coolant_t2_note";
                default -> "gui.sakuramemorial.spire.jei.coolant_t1_note";
            };
            tooltip.add(Component.translatable(noteKey).withStyle(ChatFormatting.AQUA));
            if (recipe.hasByproduct() && recipe.byproductRateText() != null) {
                tooltip.add(Component.translatable("gui.sakuramemorial.spire.jei.byproduct_rate", recipe.byproductRateText())
                        .withStyle(ChatFormatting.GREEN));
            }
        } else {
            BigInteger totalAe = BigInteger.valueOf(Math.max(0L, recipe.baseAePerTick()))
                    .multiply(BigInteger.valueOf(Math.max(1, recipe.burnTicks())));
            String secs = RATE_FMT.format(recipe.burnTicks() / 20.0);
            tooltip.add(Component.translatable("gui.sakuramemorial.spire.jei.total_energy",
                    AstralSpireEnergyFormat.format(totalAe), recipe.burnTicks(), secs)
                    .withStyle(ChatFormatting.YELLOW));
            tooltip.add(Component.translatable("gui.sakuramemorial.spire.jei.fuel_coolant_note")
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
