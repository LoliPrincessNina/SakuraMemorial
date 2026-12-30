package com.sakurarina.sakuramemorial.compat.jei;

import appeng.api.client.AEKeyRendering;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.client.ae2.SakuraMemorialKeyRenderHandler;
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
import java.util.ArrayList;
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

    /**
     * Amount-preserving JEI wrapper for external {@link AEKey}s whose own JEI representation
     * either lacks an amount field (e.g. AE2LT {@code LightningKey}, whose converter hardcodes {@code 1L})
     * or has no {@code ae2jeiintegration} converter registered (e.g. AE2GVT {@code GravitonKey}).
     */
    public record ExternalGenericKeyStack(AEKey key, long amount) {
        public ExternalGenericKeyStack {
            Objects.requireNonNull(key, "key");
            amount = Math.max(1L, amount);
        }

        public static ExternalGenericKeyStack of(AEKey key, long amount) {
            return new ExternalGenericKeyStack(key, amount);
        }
    }

    public static final IIngredientType<ExternalGenericKeyStack> EXTERNAL_TYPE = new IIngredientType<>() {
        @Override
        public Class<? extends ExternalGenericKeyStack> getIngredientClass() {
            return ExternalGenericKeyStack.class;
        }

        @Override
        public String getUid() {
            return SakuraMemorial.MOD_ID + ":external_aekey_stack";
        }
    };

    public static final Codec<ExternalGenericKeyStack> EXTERNAL_CODEC = GenericStack.CODEC.xmap(
            gs -> new ExternalGenericKeyStack(gs.what(), Math.max(1L, gs.amount())),
            ks -> new GenericStack(ks.key(), ks.amount())
    );

    public static final ExternalHelper EXTERNAL_HELPER = new ExternalHelper();
    public static final ExternalRenderer EXTERNAL_RENDERER = new ExternalRenderer();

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

            Method getConvertersMethod = convertersClass.getMethod("getConverters");
            Object externalProxy = Proxy.newProxyInstance(
                    converterInterface.getClassLoader(),
                    new Class<?>[]{converterInterface},
                    (p, method, args) -> switch (method.getName()) {
                        case "getIngredientType" -> EXTERNAL_TYPE;
                        case "getIngredientFromStack" -> {
                            if (args != null && args.length == 1 && args[0] instanceof GenericStack stack) {
                                AEKey what = stack.what();
                                if (what instanceof SakuraMemorialKey
                                        || what instanceof AEItemKey
                                        || what instanceof AEFluidKey) {
                                    yield null;
                                }
                                // Defer to any native converter registered by another mod when hovering AE2 terminals
                                try {
                                    Object convList = getConvertersMethod.invoke(null);
                                    if (convList instanceof Iterable<?> converters) {
                                        for (Object other : converters) {
                                            if (other == p || other == proxy) {
                                                continue;
                                            }
                                            Method fromStack = other.getClass().getMethod("getIngredientFromStack", GenericStack.class);
                                            if (fromStack.invoke(other, stack) != null) {
                                                yield null;
                                            }
                                        }
                                    }
                                } catch (Throwable ignored) {
                                }
                                yield new ExternalGenericKeyStack(what, Math.max(1L, stack.amount()));
                            }
                            yield null;
                        }
                        case "getStackFromIngredient" -> {
                            if (args != null && args.length == 1 && args[0] instanceof ExternalGenericKeyStack ks) {
                                yield new GenericStack(ks.key(), Math.max(1L, ks.amount()));
                            }
                            yield null;
                        }
                        case "toString" -> "SakuraMemorialExternalAEKeyConverter";
                        case "hashCode" -> System.identityHashCode(p);
                        case "equals" -> args != null && args.length == 1 && p == args[0];
                        default -> null;
                    }
            );
            registerMethod.invoke(null, externalProxy);
            ae2JeiConverterRegistered = true;
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.debug("Skipping optional ae2jeiintegration converter registration: {}", t.toString());
        }
    }

    /**
     * Adds any non-SakuraMemorialKey {@link GenericStack} (e.g. AE2LT {@code LightningKey},
     * AE2GVT {@code GravitonKey}, {@code DataFlowKey}, Ars Energistique {@code SourceKey}) to a JEI
     * recipe layout slot while preserving exact {@code long} stack amounts during AE2 / Tianshu
     * Pattern Encoding (+).
     */
    @SuppressWarnings("unchecked")
    public static boolean tryAddExternalGenericKeySlot(
            IRecipeLayoutBuilder builder,
            RecipeIngredientRole role,
            int x,
            int y,
            GenericStack stack
    ) {
        if (stack == null || stack.amount() <= 0L) {
            return false;
        }
        boolean isMb = stack.what() instanceof AEFluidKey
                || stack.what().getClass().getName().contains("MekanismKey")
                || stack.what().getClass().getName().contains("ChemicalKey");
        if (ModList.get().isLoaded("ae2jeiintegration")) {
            try {
                Class<?> convertersClass = Class.forName("tamaized.ae2jeiintegration.api.integrations.jei.IngredientConverters");
                Method getConverters = convertersClass.getMethod("getConverters");
                Object listObj = getConverters.invoke(null);
                if (listObj instanceof Iterable<?> converters) {
                    for (Object converter : converters) {
                        Method getType = converter.getClass().getMethod("getIngredientType");
                        Object typeObj = getType.invoke(converter);
                        if (typeObj == TYPE || typeObj == EXTERNAL_TYPE) {
                            continue;
                        }
                        Method fromStack = converter.getClass().getMethod("getIngredientFromStack", GenericStack.class);
                        Object ingredient = fromStack.invoke(converter, stack);
                        if (ingredient == null) {
                            continue;
                        }
                        if (ingredient.getClass().getName().equals("mekanism.api.chemical.ChemicalStack")) {
                            com.sakurarina.sakuramemorial.compat.mekanism.MekanismJeiBridge.addChemicalSlot(
                                    builder, role, x, y, 16, 16, Math.max(1L, stack.amount()), ingredient);
                            return true;
                        }
                        if (typeObj instanceof IIngredientType<?> ingType) {
                            boolean preservesAmount = false;
                            try {
                                Method toStack = converter.getClass().getMethod("getStackFromIngredient", Object.class);
                                Object roundTrip = toStack.invoke(converter, ingredient);
                                preservesAmount = (roundTrip instanceof GenericStack rt)
                                        && rt.amount() == stack.amount()
                                        && Objects.equals(rt.what(), stack.what());
                            } catch (Throwable ignored) {
                            }
                            if (preservesAmount) {
                                IRecipeSlotBuilder slot = builder.addSlot(role, x, y);
                                if (ingredient instanceof net.neoforged.neoforge.fluids.FluidStack fs && !fs.isEmpty()) {
                                    slot.setFluidRenderer(Math.max(1, fs.getAmount()), false, 16, 16);
                                }
                                slot.addIngredient((IIngredientType<Object>) ingType, ingredient);
                                slot.addRichTooltipCallback((slotView, tooltip) ->
                                        tooltip.add(Component.translatable("gui.sakuramemorial.exact_count",
                                                String.format(java.util.Locale.ROOT, "%,d", stack.amount()) + (isMb ? " mB" : ""))
                                                .withStyle(ChatFormatting.AQUA)));
                                builder.addInvisibleIngredients(role)
                                        .addIngredient(EXTERNAL_TYPE, ExternalGenericKeyStack.of(stack.what(), stack.amount()));
                                return true;
                            }
                            // External converter drops the stack amount (e.g. LightningKey -> 1L):
                            // index the native ingredient invisibly so R/U focus still works, and fall
                            // through to use EXTERNAL_TYPE on the visible slot for exact pattern encoding.
                            builder.addInvisibleIngredients(role)
                                    .addIngredient((IIngredientType<Object>) ingType, ingredient);
                            break;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        builder.addSlot(role, x, y)
                .addIngredient(EXTERNAL_TYPE, ExternalGenericKeyStack.of(stack.what(), stack.amount()))
                .addRichTooltipCallback((slotView, tooltip) ->
                        tooltip.add(Component.translatable("gui.sakuramemorial.exact_count",
                                String.format(java.util.Locale.ROOT, "%,d", stack.amount()) + (isMb ? " mB" : ""))
                                .withStyle(ChatFormatting.AQUA)));
        return true;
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
        @SuppressWarnings({"all", "removal"})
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
        public void getTooltip(
                ITooltipBuilder tooltip,
                SakuraMemorialKeyStack ingredient,
                net.minecraft.world.item.Item.TooltipContext tooltipContext,
                @Nullable net.minecraft.world.entity.player.Player player,
                TooltipFlag tooltipFlag
        ) {
            tooltip.addAll(SakuraMemorialKeyRenderHandler.INSTANCE.getTooltip(ingredient.key()));
        }

        @Override
        public List<Component> getTooltip(
                SakuraMemorialKeyStack ingredient,
                net.minecraft.world.item.Item.TooltipContext tooltipContext,
                @Nullable net.minecraft.world.entity.player.Player player,
                TooltipFlag tooltipFlag
        ) {
            return SakuraMemorialKeyRenderHandler.INSTANCE.getTooltip(ingredient.key());
        }

        @Override
        @SuppressWarnings({"all", "removal"})
        public List<Component> getTooltip(SakuraMemorialKeyStack ingredient, TooltipFlag tooltipFlag) {
            return SakuraMemorialKeyRenderHandler.INSTANCE.getTooltip(ingredient.key());
        }
    }

    public static final class ExternalHelper implements IIngredientHelper<ExternalGenericKeyStack> {

        private static String keyUid(AEKey key) {
            return key.getType().getId() + ":" + key.getId();
        }

        @Override
        public IIngredientType<ExternalGenericKeyStack> getIngredientType() {
            return EXTERNAL_TYPE;
        }

        @Override
        public String getDisplayName(ExternalGenericKeyStack ingredient) {
            return ingredient.key().getDisplayName().getString();
        }

        @Override
        public Object getUid(ExternalGenericKeyStack ingredient, UidContext context) {
            return keyUid(ingredient.key());
        }

        @Override
        @SuppressWarnings({"all", "removal"})
        public String getUniqueId(ExternalGenericKeyStack ingredient, UidContext context) {
            return keyUid(ingredient.key());
        }

        @Override
        public Object getGroupingUid(ExternalGenericKeyStack ingredient) {
            return keyUid(ingredient.key());
        }

        @Override
        public ResourceLocation getResourceLocation(ExternalGenericKeyStack ingredient) {
            ResourceLocation id = ingredient.key().getId();
            return id != null ? id : ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "external_aekey");
        }

        @Override
        public ExternalGenericKeyStack copyIngredient(ExternalGenericKeyStack ingredient) {
            return new ExternalGenericKeyStack(ingredient.key(), ingredient.amount());
        }

        @Override
        public String getErrorInfo(@Nullable ExternalGenericKeyStack ingredient) {
            return ingredient == null ? "null" : ingredient.key() + " x" + ingredient.amount();
        }
    }

    public static final class ExternalRenderer implements IIngredientRenderer<ExternalGenericKeyStack> {

        @Override
        public void render(GuiGraphics guiGraphics, ExternalGenericKeyStack ingredient) {
            var pose = guiGraphics.pose().last().pose();
            var topLeft = new org.joml.Vector4f(0.0F, 0.0F, 0.0F, 1.0F).mul(pose);
            var bottomRight = new org.joml.Vector4f(16.0F, 16.0F, 0.0F, 1.0F).mul(pose);
            int minX = (int) Math.floor(Math.min(topLeft.x(), bottomRight.x()));
            int minY = (int) Math.floor(Math.min(topLeft.y(), bottomRight.y()));
            int maxX = (int) Math.ceil(Math.max(topLeft.x(), bottomRight.x()));
            int maxY = (int) Math.ceil(Math.max(topLeft.y(), bottomRight.y()));
            guiGraphics.enableScissor(minX, minY, maxX, maxY);
            try {
                AEKeyRendering.drawInGui(Minecraft.getInstance(), guiGraphics, 0, 0, ingredient.key());
            } finally {
                guiGraphics.disableScissor();
            }
        }

        @Override
        public void getTooltip(
                ITooltipBuilder tooltip,
                ExternalGenericKeyStack ingredient,
                net.minecraft.world.item.Item.TooltipContext tooltipContext,
                @Nullable net.minecraft.world.entity.player.Player player,
                TooltipFlag tooltipFlag
        ) {
            tooltip.addAll(buildTooltipLines(ingredient));
        }

        @Override
        public List<Component> getTooltip(
                ExternalGenericKeyStack ingredient,
                net.minecraft.world.item.Item.TooltipContext tooltipContext,
                @Nullable net.minecraft.world.entity.player.Player player,
                TooltipFlag tooltipFlag
        ) {
            return buildTooltipLines(ingredient);
        }

        @Override
        @SuppressWarnings({"all", "removal"})
        public List<Component> getTooltip(ExternalGenericKeyStack ingredient, TooltipFlag tooltipFlag) {
            return buildTooltipLines(ingredient);
        }

        private static List<Component> buildTooltipLines(ExternalGenericKeyStack ingredient) {
            try {
                List<Component> raw = AEKeyRendering.getTooltip(ingredient.key());
                if (raw != null && !raw.isEmpty()) {
                    List<Component> copy = new ArrayList<>(raw);
                    // AEKeyRendering.getTooltip appends the formatted mod name as a trailing italic blue line,
                    // which JEI also appends automatically for recipe slots; strip the duplicate trailing line.
                    if (copy.size() > 1 && copy.getLast().getStyle().isItalic()) {
                        copy.removeLast();
                    }
                    return copy;
                }
            } catch (Throwable ignored) {
            }
            return List.of(ingredient.key().getDisplayName());
        }
    }
}
