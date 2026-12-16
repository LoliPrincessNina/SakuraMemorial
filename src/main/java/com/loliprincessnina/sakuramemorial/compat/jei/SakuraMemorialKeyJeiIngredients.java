package com.loliprincessnina.sakuramemorial.compat.jei;

import appeng.api.stacks.GenericStack;
import com.loliprincessnina.sakuramemorial.SakuraMemorial;
import com.loliprincessnina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.loliprincessnina.sakuramemorial.client.ae2.SakuraMemorialKeyRenderHandler;
import com.mojang.serialization.Codec;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.IIngredientHelper;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.ingredients.IIngredientType;
import mezz.jei.api.ingredients.subtypes.UidContext;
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

/**
 * JEI ingredient registration, helper, renderer, and optional AE2-JEI-Integration
 * converter bridge for {@link SakuraMemorialKey}.
 */
public final class SakuraMemorialKeyJeiIngredients {

    public static final IIngredientType<SakuraMemorialKey> TYPE = new IIngredientType<>() {
        @Override
        public Class<? extends SakuraMemorialKey> getIngredientClass() {
            return SakuraMemorialKey.class;
        }

        @Override
        public String getUid() {
            return SakuraMemorialKey.TYPE_ID.toString();
        }
    };

    public static final Codec<SakuraMemorialKey> CODEC = SakuraMemorialKey.MAP_CODEC.codec();
    public static final List<SakuraMemorialKey> INGREDIENTS = SakuraMemorialKey.all();
    public static final Helper HELPER = new Helper();
    public static final Renderer RENDERER = new Renderer();

    private static boolean ae2JeiConverterRegistered = false;

    private SakuraMemorialKeyJeiIngredients() {
    }

    /**
     * Soft-dependency bridge for {@code ae2jeiintegration} so players can drag-and-drop
     * {@link SakuraMemorialKey} from JEI into AE2 filter slots and terminals.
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
                                yield key;
                            }
                            yield null;
                        }
                        case "getStackFromIngredient" -> {
                            if (args != null && args.length == 1 && args[0] instanceof SakuraMemorialKey key) {
                                yield new GenericStack(key, 1L);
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

    public static final class Helper implements IIngredientHelper<SakuraMemorialKey> {

        @Override
        public IIngredientType<SakuraMemorialKey> getIngredientType() {
            return TYPE;
        }

        @Override
        public String getDisplayName(SakuraMemorialKey ingredient) {
            return ingredient.getDisplayName().getString();
        }

        @Override
        public Object getUid(SakuraMemorialKey ingredient, UidContext context) {
            return ingredient.getId();
        }

        @Override
        public String getUniqueId(SakuraMemorialKey ingredient, UidContext context) {
            return ingredient.getId().toString();
        }

        @Override
        public Object getGroupingUid(SakuraMemorialKey ingredient) {
            return ingredient.getId();
        }

        @Override
        public ResourceLocation getResourceLocation(SakuraMemorialKey ingredient) {
            return ingredient.getId();
        }

        @Override
        public SakuraMemorialKey copyIngredient(SakuraMemorialKey ingredient) {
            return ingredient;
        }

        @Override
        public String getErrorInfo(@Nullable SakuraMemorialKey ingredient) {
            return ingredient == null ? "null" : ingredient.toString();
        }
    }

    public static final class Renderer implements IIngredientRenderer<SakuraMemorialKey> {

        @Override
        public void render(GuiGraphics guiGraphics, SakuraMemorialKey ingredient) {
            SakuraMemorialKeyRenderHandler.INSTANCE.drawInGui(Minecraft.getInstance(), guiGraphics, 0, 0, ingredient);
        }

        @Override
        public void getTooltip(ITooltipBuilder tooltip, SakuraMemorialKey ingredient, TooltipFlag tooltipFlag) {
            tooltip.add(ingredient.getDisplayName());
            tooltip.add(Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".ae_key.no_usage")
                    .withStyle(ChatFormatting.GRAY));
        }

        @Override
        public List<Component> getTooltip(SakuraMemorialKey ingredient, TooltipFlag tooltipFlag) {
            return List.of(
                    ingredient.getDisplayName(),
                    Component.translatable("tooltip." + SakuraMemorial.MOD_ID + ".ae_key.no_usage")
                            .withStyle(ChatFormatting.GRAY)
            );
        }
    }
}
