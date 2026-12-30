package com.sakurarina.sakuramemorial.compat.guideme;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import guideme.Guide;
import guideme.GuideItemSettings;
import guideme.Guides;
import guideme.GuidesCommon;
import guideme.PageAnchor;
import guideme.compiler.TagCompiler;
import guideme.compiler.tags.RecipeTypeMappingSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * Clean GuideME 21.1 integration registering a dedicated {@code sakuramemorial:guide}
 * rooted at {@code assets/sakuramemorial/sakura_guide/} with automatic localization support
 * ({@code _zh_cn}, {@code _zh_tw}) and safe page fallback.
 *
 * Uses a dedicated folder ({@code sakura_guide}) rather than {@code ae2guide} so that:
 * <ul>
 *   <li>AE2's guide does not attempt to compile our custom {@code <ModuleLink>} tag, and</li>
 *   <li>our guide's sidebar only shows Sakura Memorial pages without other AE2 addons mixed in.</li>
 * </ul>
 *
 * MUST ONLY be called via {@link GuideMeBridge} when {@code guideme} is loaded.
 */
public final class GuideMeCompat {

    public static final ResourceLocation GUIDE_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "guide");
    public static final ResourceLocation START_PAGE =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "sakuramemorial/index.md");

    private static volatile boolean registered = false;

    private GuideMeCompat() {
    }

    public static void registerGuide() {
        if (registered) {
            return;
        }
        registered = true;
        try {
            Guide.builder(GUIDE_ID)
                    .defaultNamespace(SakuraMemorial.MOD_ID)
                    .folder("sakura_guide")
                    .startPage(START_PAGE)
                    .extension(TagCompiler.EXTENSION_POINT, new SakuraModuleLinkCompiler())
                    .extension(TagCompiler.EXTENSION_POINT, new SakuraChargedItemImageCompiler())
                    .extension(RecipeTypeMappingSupplier.EXTENSION_POINT, new SakuraMachineRecipeMappingSupplier())
                    .itemSettings(new GuideItemSettings(
                            Optional.of(Component.translatable("item.sakuramemorial.guide")),
                            List.of(Component.translatable("tooltip.sakuramemorial.guide")
                                    .withStyle(ChatFormatting.GRAY)),
                            Optional.empty()
                    ))
                    .build();
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.error("[Sakura Memorial] Failed to register GuideME guide", t);
        }
    }

    public static void openMachinePage(Player player, String machineId) {
        ResourceLocation pageId = ResourceLocation.fromNamespaceAndPath(
                SakuraMemorial.MOD_ID,
                "sakuramemorial/machines/" + machineId + ".md"
        );
        openPageOrIndex(player, pageId);
    }

    public static void openPage(Player player, String pagePath) {
        ResourceLocation pageId = ResourceLocation.fromNamespaceAndPath(
                SakuraMemorial.MOD_ID,
                pagePath
        );
        openPageOrIndex(player, pageId);
    }

    public static void openIndex(Player player) {
        try {
            GuidesCommon.openGuide(player, GUIDE_ID, PageAnchor.page(START_PAGE));
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.warn("[Sakura Memorial] Failed to open GuideME index", t);
        }
    }

    public static void openPageOrIndex(Player player, ResourceLocation pageId) {
        try {
            Guide guide = Guides.getById(GUIDE_ID);
            if (guide != null && (guide.pageExists(pageId) || guide.getPage(pageId) != null)) {
                GuidesCommon.openGuide(player, GUIDE_ID, PageAnchor.page(pageId));
                return;
            }
            if (guide != null) {
                GuidesCommon.openGuide(player, GUIDE_ID, PageAnchor.page(START_PAGE));
            }
        } catch (Throwable t) {
            SakuraMemorial.LOGGER.warn("[Sakura Memorial] Failed to open GuideME page {}", pageId, t);
        }
    }

    public static ItemStack createGuideItem() {
        try {
            return Guides.createGuideItem(GUIDE_ID);
        } catch (Throwable t) {
            return ItemStack.EMPTY;
        }
    }
}
