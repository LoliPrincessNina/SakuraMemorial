package com.sakurarina.sakuramemorial.item;

import com.sakurarina.sakuramemorial.ae2.AnnihilationPlaneHarvestHelper;
import com.sakurarina.sakuramemorial.item.ModDataComponents.EnvironmentCardData;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * Sampling environment card used inside the Sakura Starbreaker's 4×4 input grid
 * (unconsumed) to satisfy biome, dimension, or Y-height conditions remotely.
 */
public class EnvironmentCardItem extends Item implements IDynamicNameItem {

    public enum Kind {
        BIOME,
        DIMENSION,
        HEIGHT
    }

    public static final int UNSET_COLOR_RGB = 0x96A2B4;
    private static final ResourceLocation DIM_DETACHED_SIGNAL_REALM =
            ResourceLocation.parse("molecularmanipulator:detached_signal_realm");

    private final Kind kind;

    public EnvironmentCardItem(Kind kind, Properties properties) {
        super(SakuraNameStyle.CARD_MEMORIAL.applyTo(properties.stacksTo(1)));
        this.kind = kind;
    }

    public Kind getKind() {
        return kind;
    }

    public static boolean isEnvironmentCard(@Nullable ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.getItem() instanceof EnvironmentCardItem;
    }

    @Nullable
    public static EnvironmentCardData getSampledData(@Nullable ItemStack stack) {
        if (!isEnvironmentCard(stack)) {
            return null;
        }
        EnvironmentCardData data = stack.get(ModDataComponents.ENVIRONMENT_CARD_DATA.get());
        return (data != null && data.sampled()) ? data : null;
    }

    @Override
    public boolean hasDynamicName(ItemStack stack) {
        return SakuraNameStyle.CARD_MEMORIAL.isRainbow();
    }

    @Override
    public Component getStaticGradientName(ItemStack stack) {
        return SakuraNameStyle.CARD_MEMORIAL.apply(super.getName(stack));
    }

    @Override
    public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
        return SakuraNameStyle.CARD_MEMORIAL.applyDynamic(base, italic);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getStaticGradientName(stack);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (level instanceof ServerLevel serverLevel) {
            if (player.isShiftKeyDown()) {
                EnvironmentCardData existing = getSampledData(stack);
                if (existing != null) {
                    stack.remove(ModDataComponents.ENVIRONMENT_CARD_DATA.get());
                    serverLevel.playSound(null, player.blockPosition(),
                            com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.75F, 0.85F);
                    player.displayClientMessage(
                            Component.translatable("tooltip.sakuramemorial.env_card.msg.cleared")
                                    .withStyle(ChatFormatting.YELLOW),
                            true
                    );
                } else {
                    player.displayClientMessage(
                            Component.translatable("tooltip.sakuramemorial.env_card.msg.empty")
                                    .withStyle(ChatFormatting.GRAY),
                            true
                    );
                }
            } else {
                sampleAtPlayer(serverLevel, player, stack);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private void sampleAtPlayer(ServerLevel serverLevel, Player player, ItemStack stack) {
        switch (kind) {
            case BIOME -> {
                BlockPos pos = player.blockPosition();
                Holder<Biome> holder = serverLevel.getBiome(pos);
                ResourceLocation biomeId = holder.unwrapKey()
                        .map(ResourceKey::location)
                        .orElse(ResourceLocation.withDefaultNamespace("plains"));
                int rgb = computeBiomeColor(holder, biomeId);
                stack.set(ModDataComponents.ENVIRONMENT_CARD_DATA.get(),
                        new EnvironmentCardData(biomeId.toString(), 0, false, rgb, true));
                serverLevel.playSound(null, pos,
                        com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.85F, 1.0F);
                player.displayClientMessage(
                        Component.translatable("tooltip.sakuramemorial.env_card.msg.sampled_biome",
                                formatBiomeDisplay(biomeId, rgb)),
                        true
                );
            }
            case DIMENSION -> {
                ResourceLocation dimId = serverLevel.dimension().location();
                int rgb = computeDimensionColor(serverLevel, dimId);
                stack.set(ModDataComponents.ENVIRONMENT_CARD_DATA.get(),
                        new EnvironmentCardData(dimId.toString(), 0, false, rgb, true));
                serverLevel.playSound(null, player.blockPosition(),
                        com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.85F, 1.0F);
                player.displayClientMessage(
                        Component.translatable("tooltip.sakuramemorial.env_card.msg.sampled_dimension",
                                formatDimensionDisplay(dimId, rgb)),
                        true
                );
            }
            case HEIGHT -> {
                int maxTop = serverLevel.getMaxBuildHeight() - 1;
                int rawY = player.blockPosition().getY();
                boolean isTop = rawY >= maxTop;
                int sampledY = isTop ? maxTop : rawY;
                int rgb = computeHeightColor(sampledY, isTop);
                stack.set(ModDataComponents.ENVIRONMENT_CARD_DATA.get(),
                        new EnvironmentCardData("", sampledY, isTop, rgb, true));
                serverLevel.playSound(null, player.blockPosition(),
                        com.sakurarina.sakuramemorial.sound.ModSounds.MEMORY_CARD_BIND.get(), SoundSource.PLAYERS, 0.85F, 1.0F);
                player.displayClientMessage(
                        Component.translatable("tooltip.sakuramemorial.env_card.msg.sampled_height",
                                formatHeightDisplay(sampledY, isTop)),
                        true
                );
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        EnvironmentCardData data = getSampledData(stack);
        if (data == null) {
            tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.env_card.status_unsampled")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            switch (kind) {
                case BIOME -> {
                    ResourceLocation id = ResourceLocation.tryParse(data.targetId());
                    Component display = id != null
                            ? formatBiomeDisplay(id, data.colorRgb())
                            : Component.literal(data.targetId()).withStyle(ChatFormatting.GRAY);
                    tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.env_card.status_biome", display));
                }
                case DIMENSION -> {
                    ResourceLocation id = ResourceLocation.tryParse(data.targetId());
                    Component display = id != null
                            ? formatDimensionDisplay(id, data.colorRgb())
                            : Component.literal(data.targetId()).withStyle(ChatFormatting.GRAY);
                    tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.env_card.status_dimension", display));
                }
                case HEIGHT -> tooltipComponents.add(Component.translatable(
                        "tooltip.sakuramemorial.env_card.status_height",
                        formatHeightDisplay(data.yLevel(), data.topBuildLayer())
                ));
            }
        }
        tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.env_card.usage")
                .withStyle(ChatFormatting.AQUA));
        tooltipComponents.add(Component.translatable("tooltip.sakuramemorial.env_card.starbreaker_hint")
                .withStyle(ChatFormatting.GRAY));
    }

    // ==================== Item Color Tint ====================

    public static int getColor(ItemStack stack, int tintIndex) {
        if (tintIndex != 1 || !(stack.getItem() instanceof EnvironmentCardItem card)) {
            return 0xFFFFFF;
        }
        EnvironmentCardData data = getSampledData(stack);
        if (data == null) {
            return UNSET_COLOR_RGB;
        }
        if (card.kind == Kind.HEIGHT) {
            return computeHeightColor(data.yLevel(), data.topBuildLayer()) & 0xFFFFFF;
        }
        return data.colorRgb() & 0xFFFFFF;
    }

    public static int computeHeightColor(int y, boolean topBuildLayer) {
        float t = topBuildLayer ? 1.0F : Mth.clamp((y - (-64.0F)) / (319.0F - (-64.0F)), 0.0F, 1.0F);
        // 4 stops: deep obsidian black -> deep navy blue -> crisp sky blue -> pale ice-sky blue
        if (t <= 0.33F) {
            return lerpRgb(0x10131A, 0x22487A, t / 0.33F);
        }
        if (t <= 0.67F) {
            return lerpRgb(0x22487A, 0x52B2F2, (t - 0.33F) / 0.34F);
        }
        return lerpRgb(0x52B2F2, 0xC6F3FF, (t - 0.67F) / 0.33F);
    }

    public static int computeBiomeColor(Holder<Biome> holder, ResourceLocation id) {
        if ("minecraft".equals(id.getNamespace())) {
            switch (id.getPath()) {
                case "deep_dark":
                    return 0x148A9E;
                case "soul_sand_valley":
                    return 0x2CE0E8;
                case "cherry_grove":
                    return 0xFF8EC8;
                case "flower_forest":
                    return 0x5EE892;
                case "crimson_forest":
                    return 0xD9383A;
                case "warped_forest":
                    return 0x26B8A6;
                case "basalt_deltas":
                    return 0x7A7E8C;
                case "nether_wastes":
                    return 0xC84B31;
                case "swamp":
                case "mangrove_swamp":
                    return 0x6FB848;
                default:
                    break;
            }
        }
        var effects = holder.value().getSpecialEffects();
        if (effects.getFoliageColorOverride().isPresent()) {
            return ensureMinBrightness(effects.getFoliageColorOverride().get(), 56);
        }
        if (effects.getGrassColorOverride().isPresent()) {
            return ensureMinBrightness(effects.getGrassColorOverride().get(), 56);
        }
        if (holder.is(BiomeTags.IS_END)) {
            return 0xC496FF;
        }
        if (holder.is(BiomeTags.IS_NETHER)) {
            return ensureMinBrightness(effects.getFogColor(), 80);
        }
        if (holder.is(AnnihilationPlaneHarvestHelper.C_IS_COLD)) {
            return 0x78DCFF;
        }
        if (holder.is(BiomeTags.IS_MOUNTAIN) || holder.is(AnnihilationPlaneHarvestHelper.C_IS_MOUNTAIN)) {
            return 0x66C8B0;
        }
        // Pure server-safe climate interpolation (no client GrassColor dependency)
        float temp = Mth.clamp(holder.value().getBaseTemperature(), -0.5F, 2.0F);
        if (temp <= 0.3F) {
            return lerpRgb(0x78DCFF, 0x4CD064, (temp + 0.5F) / 0.8F);
        }
        return lerpRgb(0x4CD064, 0xDEC054, (temp - 0.3F) / 1.7F);
    }

    public static int computeDimensionColor(ServerLevel level, ResourceLocation id) {
        if ("minecraft".equals(id.getNamespace())) {
            switch (id.getPath()) {
                case "overworld":
                    return 0x42D484;
                case "the_nether":
                    return 0xFF5A36;
                case "the_end":
                    return 0xB86BFF;
                default:
                    break;
            }
        }
        if (DIM_DETACHED_SIGNAL_REALM.equals(id)) {
            return 0x62ECFF;
        }
        if (level.dimensionType().ultraWarm()) {
            return 0xFF7040;
        }
        float hue = positiveHashHue(id.toString());
        return Mth.hsvToRgb(hue, 0.65F, 0.95F) & 0xFFFFFF;
    }

    // ==================== Display Formatting (active lang -> en_us -> Title Case) ====================

    public static Component formatBiomeDisplay(ResourceLocation id, int rgb) {
        Language lang = Language.getInstance();
        String k1 = Util.makeDescriptionId("biome", id);
        String k2 = "biome." + id.getNamespace() + "." + id.getPath().replace('/', '.');
        String chosen = lang.has(k1) ? k1 : (lang.has(k2) ? k2 : k1);
        int readable = ensureTooltipReadable(rgb);
        MutableComponent name = Component.translatableWithFallback(chosen, titleCase(id.getPath()))
                .withStyle(s -> s.withColor(readable));
        return name.append(Component.literal(" (" + id + ")").withStyle(ChatFormatting.DARK_GRAY));
    }

    public static Component formatDimensionDisplay(ResourceLocation id, int rgb) {
        int readable = ensureTooltipReadable(rgb);
        String chosen;
        if ("minecraft".equals(id.getNamespace())) {
            chosen = switch (id.getPath()) {
                case "overworld" -> "tooltip.sakuramemorial.env_card.dim.overworld";
                case "the_nether" -> "tooltip.sakuramemorial.env_card.dim.the_nether";
                case "the_end" -> "tooltip.sakuramemorial.env_card.dim.the_end";
                default -> resolveModdedDimensionKey(id);
            };
        } else {
            chosen = resolveModdedDimensionKey(id);
        }
        MutableComponent name = Component.translatableWithFallback(chosen, titleCase(id.getPath()))
                .withStyle(s -> s.withColor(readable));
        return name.append(Component.literal(" (" + id + ")").withStyle(ChatFormatting.DARK_GRAY));
    }

    private static String resolveModdedDimensionKey(ResourceLocation id) {
        Language lang = Language.getInstance();
        String ns = id.getNamespace();
        String path = id.getPath();
        String[] candidates = {
                "dimension." + ns + "." + path,
                "dimension." + ns + "." + path.replace('/', '.'),
                "level." + ns + "." + path,
                ns + ".dimension." + path
        };
        for (String key : candidates) {
            if (lang.has(key)) {
                return key;
            }
        }
        return candidates[0];
    }

    public static Component formatHeightDisplay(int y, boolean isTop) {
        int readable = ensureTooltipReadable(computeHeightColor(y, isTop));
        MutableComponent out = Component.literal("Y = " + y)
                .withStyle(s -> s.withColor(readable));
        if (isTop) {
            out.append(Component.literal(" "))
                    .append(Component.translatable("tooltip.sakuramemorial.env_card.top_layer")
                            .withStyle(ChatFormatting.AQUA));
        }
        return out;
    }

    private static String titleCase(String rawPath) {
        String path = rawPath;
        int slash = path.lastIndexOf('/');
        if (slash >= 0 && slash + 1 < path.length()) {
            path = path.substring(slash + 1);
        }
        String[] parts = path.split("[_\\-]+");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            if (p.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(p.substring(0, 1).toUpperCase(Locale.ROOT));
            if (p.length() > 1) {
                sb.append(p.substring(1).toLowerCase(Locale.ROOT));
            }
        }
        return sb.length() > 0 ? sb.toString() : rawPath;
    }

    // ==================== Color Math Helpers ====================

    private static int lerpRgb(int c1, int c2, float t) {
        float tt = Mth.clamp(t, 0.0F, 1.0F);
        int r1 = (c1 >>> 16) & 0xFF, g1 = (c1 >>> 8) & 0xFF, b1 = c1 & 0xFF;
        int r2 = (c2 >>> 16) & 0xFF, g2 = (c2 >>> 8) & 0xFF, b2 = c2 & 0xFF;
        int r = Math.round(r1 + (r2 - r1) * tt);
        int g = Math.round(g1 + (g2 - g1) * tt);
        int b = Math.round(b1 + (b2 - b1) * tt);
        return (r << 16) | (g << 8) | b;
    }

    private static int ensureMinBrightness(int rgb, int minMaxChannel) {
        int r = (rgb >>> 16) & 0xFF;
        int g = (rgb >>> 8) & 0xFF;
        int b = rgb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        if (max >= minMaxChannel) {
            return rgb & 0xFFFFFF;
        }
        if (max == 0) {
            return (minMaxChannel << 16) | (minMaxChannel << 8) | minMaxChannel;
        }
        float scale = (float) minMaxChannel / (float) max;
        int nr = Math.min(255, Math.round(r * scale));
        int ng = Math.min(255, Math.round(g * scale));
        int nb = Math.min(255, Math.round(b * scale));
        return (nr << 16) | (ng << 8) | nb;
    }

    private static int ensureTooltipReadable(int rgb) {
        int r = (rgb >>> 16) & 0xFF;
        int g = (rgb >>> 8) & 0xFF;
        int b = rgb & 0xFF;
        double lum = 0.299 * r + 0.587 * g + 0.114 * b;
        if (lum < 75.0) {
            return lerpRgb(rgb & 0xFFFFFF, 0x7A90B0, 0.40F);
        }
        return rgb & 0xFFFFFF;
    }

    private static float positiveHashHue(String s) {
        int h = s.hashCode() & 0x7FFFFFFF;
        return (h % 360) / 360.0F;
    }
}
