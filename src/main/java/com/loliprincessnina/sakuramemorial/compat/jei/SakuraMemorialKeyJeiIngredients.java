package com.loliprincessnina.sakuramemorial.compat.jei;

import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.loliprincessnina.sakuramemorial.client.ae2.SakuraMemorialKeyRenderHandler;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Objects;

/**
 * JEI ingredient registration, helper, renderer, and optional AE2-JEI-Integration
 * converter bridge for {@link SakuraMemorialKey}.
 * <p>
 * Wraps {@link SakuraMemorialKey} in {@link SakuraMemorialKeyStack} so JEI recipe slots
 * preserve exact amounts for AE2 Pattern Encoding (+) while keeping a single entry per
 * aspect in the JEI ingredient list.
 */
public final class SakuraMemorialKeyJeiIngredients {

    public record SakuraMemorialKeyStack(SakuraMemorialKey key, long amount) {
        public SakuraMemorialKeyStack {
            Objects.requireNonNull(key, "key");
            amount = Math.max(1L, amount);
        }

        public static SakuraMemorialKeyStack of(SakuraMemorialKey key, long amount) {
            return new SakuraMemorialKeyStack(key, amount);
        }
    }

    public static final IIngredientType<SakuraMemorialKeyStack> TYPE = new IIngredientType<>() {
        @Override
        public Class<? extends SakuraMemorialKeyStack> getIngredientClass() {
            return SakuraMemorialKeyStack.class;
        }

        @Override
        public String getUid() {
            return SakuraMemorialKey.TYPE_ID.toString();
        }
    };

    public static final Codec<SakuraMemorialKeyStack> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            SakuraMemorialKey.MAP_CODEC.forGetter(SakuraMemorialKeyStack::key),
            Codec.LONG.optionalFieldOf("amount", 1L).forGetter(SakuraMemorialKeyStack::amount)
    ).apply(instance, SakuraMemorialKeyStack::new));

    public static final List<SakuraMemorialKeyStack> INGREDIENTS = SakuraMemorialKey.all().stream()
            .map(k -> new SakuraMemorialKeyStack(k, 1L))
            .toList();
    public static final Helper HELPER = new Helper();
    public static final Renderer RENDERER = new Renderer();

    private static boolean ae2JeiConverterRegistered = false;

    private SakuraMemorialKeyJeiIngredients() {
    }

    /**
     * Soft-dependency bridge for {@code ae2jeiintegration} so players can drag-and-drop
     * {@link SakuraMemorialKey} from JEI into AE2 filter slots and encode exact amounts
     * into AE2 Processing Patterns.
     */
    public static synchronized void registerAe2JeiConverterIfLoaded() {
        if (ae2JeiConverterRegistered || !ModList.get().isLoaded("ae2jeiintegration")) {
            return;
        }
        try {
            Class<?> converterInterface = Class.forName("tamaized.ae2jeiintegration.api.integrations.jei.IngredientConverter");
            Class<?> convertersClass = Class.forName("tamaized.ae2jeiintegration.api.integrations.jei.IngredientConverters");
            Object proxy = Proxy.newProxyInstance(
                    converterInterface.getClassLoader(),
                    new Class<?>[]{converterInterface},
                    (p, method, args) -> switch (method.getName()) {
                        case "getIngredientType" -> TYPE;
                        case "getIngredientFromStack" -> {
                            if (args != null && args.length == 1 && args[0] instanceof GenericStack stack
                                    && stack.what() instanceof SakuraMemorialKey key) {
                                yield new SakuraMemorialKeyStack(key, Math.max(1L, stack.amount()));
                            }
                            yield null;
                        }
                        case "getStackFromIngredient" -> {
                            if (args != null && args.length == 1 && args[0] instanceof SakuraMemorialKeyStack ks) {
                                yield new GenericStack(ks.key(), Math.max(1L, ks.amount()));
                            }
                            yield null;
                        }
                        case "toString" -> "SakuraMemorialKeyIngredientConverter";
                        case "hashCode" -> System.identityHashCode(p);
                        case "equals" -> args != null && args.length == 1 && p == args[0];
                        default -> null;
                    }
            );
            Method registerMethod = convertersClass.getMethod("register", converterInterface);
            registerMethod.invoke(null, proxy);
            ae2JeiConverterRegistered = true;
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.debug("Skipping optional ae2jeiintegration converter registration: {}", t.toString());
        }
    }

    /**
     * Attempts to add any non-SakuraMemorialKey {@link GenericStack} (e.g. Ars Energistique SourceKey,
     * LightningKey, DataFlowKey) to a JEI recipe layout slot via {@code ae2jeiintegration}'s
     * registered {@code IngredientConverters}. Returns {@code true} if a native JEI slot was added.
     */
    @SuppressWarnings("unchecked")
    public static boolean tryAddExternalGenericKeySlot(
            IRecipeLayoutBuilder builder,
            RecipeIngredientRole role,
            int x,
            int y,
            GenericStack stack
    ) {
        if (stack == null || stack.amount() <= 0L || !ModList.get().isLoaded("ae2jeiintegration")) {
            return false;
        }
        try {
            Class<?> convertersClass = Class.forName("tamaized.ae2jeiintegration.api.integrations.jei.IngredientConverters");
            Method getConverters = convertersClass.getMethod("getConverters");
            Object listObj = getConverters.invoke(null);
            if (!(listObj instanceof Iterable<?> converters)) {
                return false;
            }
            for (Object converter : converters) {
                Method fromStack = converter.getClass().getMethod("getIngredientFromStack", GenericStack.class);
                Object ingredient = fromStack.invoke(converter, stack);
                if (ingredient == null) {
                    continue;
                }
                Method getType = converter.getClass().getMethod("getIngredientType");
                Object typeObj = getType.invoke(converter);
                if (typeObj instanceof IIngredientType<?> ingType) {
                    boolean isMb = stack.what() instanceof appeng.api.stacks.AEFluidKey
                            || stack.what().getClass().getName().contains("MekanismKey")
                            || stack.what().getClass().getName().contains("ChemicalKey");
                    if (ingredient.getClass().getName().equals("mekanism.api.chemical.ChemicalStack")) {
                        com.loliprincessnina.sakuramemorial.compat.mekanism.MekanismJeiBridge.addChemicalSlot(
                                builder, role, x, y, 16, 16, Math.max(1L, stack.amount()), ingredient);
                        return true;
                    }
                    IRecipeSlotBuilder slot = builder.addSlot(role, x, y);
                    if (ingredient instanceof net.neoforged.neoforge.fluids.FluidStack fs && !fs.isEmpty()) {
                        slot.setFluidRenderer(Math.max(1, fs.getAmount()), false, 16, 16);
                    }
                    slot.addIngredient((IIngredientType<Object>) ingType, ingredient);
                    slot.addRichTooltipCallback((slotView, tooltip) ->
                            tooltip.add(Component.translatable("gui.sakuramemorial.exact_count",
                                    String.format(java.util.Locale.ROOT, "%,d", stack.amount()) + (isMb ? " mB" : ""))
                                    .withStyle(ChatFormatting.AQUA)));
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    public static final class Helper implements IIngredientHelper<SakuraMemorialKeyStack> {

        @Override
        public IIngredientType<SakuraMemorialKeyStack> getIngredientType() {
            return TYPE;
        }

        @Override
        public String getDisplayName(SakuraMemorialKeyStack ingredient) {
            return ingredient.key().getDisplayName().getString();
        }

        @Override
        public Object getUid(SakuraMemorialKeyStack ingredient, UidContext context) {
            return ingredient.key().getId();
        }

        @Override
        public String getUniqueId(SakuraMemorialKeyStack ingredient, UidContext context) {
            return ingredient.key().getId().toString();
        }

        @Override
        public Object getGroupingUid(SakuraMemorialKeyStack ingredient) {
            return ingredient.key().getId();
        }

        @Override
        public ResourceLocation getResourceLocation(SakuraMemorialKeyStack ingredient) {
            return ingredient.key().getId();
        }

        @Override
        public SakuraMemorialKeyStack copyIngredient(SakuraMemorialKeyStack ingredient) {
            return new SakuraMemorialKeyStack(ingredient.key(), ingredient.amount());
        }

        @Override
        public String getErrorInfo(@Nullable SakuraMemorialKeyStack ingredient) {
            return ingredient == null ? "null" : ingredient.key() + " x" + ingredient.amount();
        }
    }

    public static final class Renderer implements IIngredientRenderer<SakuraMemorialKeyStack> {

        @Override
        public void render(GuiGraphics guiGraphics, SakuraMemorialKeyStack ingredient) {
            SakuraMemorialKeyRenderHandler.INSTANCE.drawInGui(Minecraft.getInstance(), guiGraphics, 0, 0, ingredient.key());
        }

        @Override
        public void getTooltip(ITooltipBuilder tooltip, SakuraMemorialKeyStack ingredient, TooltipFlag tooltipFlag) {
            tooltip.add(ingredient.key().getDisplayName());
            tooltip.add(Component.translatable(ingredient.key().aspect().tooltipKey())
                    .withStyle(ChatFormatting.GRAY));
        }

        @Override
        public List<Component> getTooltip(SakuraMemorialKeyStack ingredient, TooltipFlag tooltipFlag) {
            return List.of(
                    ingredient.key().getDisplayName(),
                    Component.translatable(ingredient.key().aspect().tooltipKey())
                            .withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
