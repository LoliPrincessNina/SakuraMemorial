package com.sakurarina.sakuramemorial.item;

import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Centralized rarity & display-name color palette for all Sakura Memorial items, blocks, and buckets.
 * Pairs a vanilla {@link Rarity} tier with an explicit RGB or prismatic rainbow text color.
 */
public enum SakuraNameStyle {
    // Basic & misc
    PLACEHOLDER(Rarity.COMMON, 0xDCE0E6, false),
    SAKURA_DYE(Rarity.COMMON, 0xFFB8D9, false),
    BLANK_MODULE(Rarity.COMMON, 0xDCE6F2, false),
    FILLED_MODULE(Rarity.UNCOMMON, 0x7CE8FF, false),

    // Sakura material progression
    SAKURA_BUD(Rarity.COMMON, 0xFFC2DF, false),
    SAKURA(Rarity.UNCOMMON, 0xFF96C8, false),
    GALVANIZED_SAKURA(Rarity.RARE, 0xFF66C4, false),
    GLACIAL(Rarity.RARE, 0x8CEBFF, false),
    STARDUST_SHARD(Rarity.RARE, 0xA8E6FF, false),
    FROST_SAKURA(Rarity.RARE, 0xB8DCFF, false),
    MEMORIAL_FOLIO(Rarity.EPIC, 0xF0C4FF, false),
    MIRACLE_MATTER(Rarity.EPIC, 0xFF8CE0, true),
    RELIC_ACOLYTE(Rarity.UNCOMMON, 0xF5E1C0, false),
    RELIC_SAKURA(Rarity.RARE, 0xFF96C8, false, GradientPreset.TIER_SAKURA),
    RELIC_GLACIAL(Rarity.RARE, 0x7CEBFF, true, GradientPreset.CRYO),
    RELIC_ASTRAL(Rarity.EPIC, 0xFFE055, true, GradientPreset.TIER_ASTRAL),
    RELIC_MEMORIAL(Rarity.EPIC, 0xD87DFF, true, GradientPreset.TIER_MEMORIAL),
    RELIC_MIRACLE(Rarity.EPIC, 0x88F4FF, true, GradientPreset.TIER_MIRACLE),
    FATHOMLESS(Rarity.EPIC, 0x9E88FF, true, GradientPreset.FATHOMLESS),
    GENESIS(Rarity.EPIC, 0xFFF2A6, true, GradientPreset.GENESIS),

    // Budding Sakura Crystal degradation tiers
    BUDDING_DAMAGED(Rarity.COMMON, 0xB898A8, false),
    BUDDING_CHIPPED(Rarity.UNCOMMON, 0xDE92B6, false),
    BUDDING_FLAWED(Rarity.RARE, 0xFF78B8, false),
    BUDDING_FLAWLESS(Rarity.EPIC, 0xFF47A3, false),

    // Astral series (Yellow theme)
    ASTRAL(Rarity.RARE, 0xFFE055, false),
    ENLIGHTENED_ASTRAL(Rarity.EPIC, 0xFFBF2E, false),

    // Sakura Memorial endgame alloy / circuits
    SAKURA_MEMORIAL(Rarity.EPIC, 0xD87DFF, false),

    // Coins (10 material tiers, strictly ordered low -> high)
    COIN_COPPER(Rarity.COMMON, 0xE08B55, false),
    COIN_IRON(Rarity.COMMON, 0xD8DEE8, false),
    COIN_GOLD(Rarity.UNCOMMON, 0xFFD54F, false),
    COIN_SAKURA(Rarity.UNCOMMON, 0xFF96C8, false),
    COIN_DIAMOND(Rarity.RARE, 0x5CEEFF, false),
    COIN_GLACIAL(Rarity.RARE, 0x8CEBFF, false),
    COIN_NETHERITE(Rarity.RARE, 0x9E7E90, false),
    COIN_MEMORIAL(Rarity.EPIC, 0xD87DFF, false),
    COIN_MIRACLE(Rarity.EPIC, 0x88F4FF, true, GradientPreset.TIER_MIRACLE),
    COIN_FATHOMLESS(Rarity.EPIC, 0x9E88FF, true, GradientPreset.FATHOMLESS),

    // Fluid buckets
    FLUID_MAGMA(Rarity.COMMON, 0xFF7033, false),
    FLUID_SLIME(Rarity.COMMON, 0x7CE052, false),
    FLUID_POWDER_SNOW(Rarity.UNCOMMON, 0xDFF4FF, false),
    FLUID_MEMORY(Rarity.EPIC, 0xE6B8FF, true, GradientPreset.MNEMOSYNE),
    STELLAR_PERMAFROST(Rarity.EPIC, 0x78E4FF, true, GradientPreset.STELLAR_PERMAFROST),

    // Astral Convergence Spire multiblock
    ASTRAL_SPIRE_CASING(Rarity.RARE, 0xB8CCFF, true, GradientPreset.ASTRAL_SPIRE),
    ASTRAL_SPIRE_UNIT(Rarity.EPIC, 0xD89CFF, true, GradientPreset.ASTRAL_SPIRE),
    ASTRAL_SPIRE_CONTROLLER(Rarity.EPIC, 0xFF8CE0, true, GradientPreset.ASTRAL_SPIRE),
    ASTRAL_SPIRE_CELL_1E(Rarity.EPIC, 0x62E2FF, false),
    ASTRAL_SPIRE_CELL_2E(Rarity.EPIC, 0x8B9DFF, false),
    ASTRAL_SPIRE_CELL_4E(Rarity.EPIC, 0xDA7EFF, false),
    ASTRAL_SPIRE_CELL_8E(Rarity.EPIC, 0xFF8CE0, true),

    // Permafrost Pantheon multiblock
    PERMAFROST_CASING(Rarity.RARE, 0xC8ECFF, true, GradientPreset.STELLAR_PERMAFROST),
    PERMAFROST_GLASS(Rarity.EPIC, 0x9AF2FF, true, GradientPreset.STELLAR_PERMAFROST),
    PERMAFROST_UNIT(Rarity.EPIC, 0x7CE4FF, true, GradientPreset.STELLAR_PERMAFROST),
    PERMAFROST_ENERGY_UNIT(Rarity.EPIC, 0x6AE8FF, true, GradientPreset.STELLAR_PERMAFROST),
    PERMAFROST_CONTROLLER(Rarity.EPIC, 0x88EEFF, true, GradientPreset.STELLAR_PERMAFROST),
    PERMAFROST_TIER_SAKURA(Rarity.RARE, 0xFF96C8, true, GradientPreset.TIER_SAKURA),
    PERMAFROST_TIER_GLACIAL(Rarity.RARE, 0x7CEBFF, true, GradientPreset.CRYO),
    PERMAFROST_TIER_ASTRAL(Rarity.EPIC, 0xFFE055, true, GradientPreset.TIER_ASTRAL),
    PERMAFROST_TIER_MEMORIAL(Rarity.EPIC, 0xD87DFF, true, GradientPreset.TIER_MEMORIAL),
    PERMAFROST_TIER_MIRACLE(Rarity.EPIC, 0x88F4FF, true, GradientPreset.TIER_MIRACLE),
    PERMAFROST_TIER_GENESIS(Rarity.EPIC, 0xFFFFFF, true, GradientPreset.RAINBOW),

    // Somnium Planisphere multiblock (Sakura Pink + Riuri White + Astral Violet-Gold)
    SOMNIUM_CASING(Rarity.RARE, 0xF4B8E4, true, GradientPreset.SOMNIUM),
    SOMNIUM_UNIT(Rarity.EPIC, 0xE8A8FF, true, GradientPreset.SOMNIUM),
    SOMNIUM_CONTROLLER(Rarity.EPIC, 0xFFB8E6, true, GradientPreset.SOMNIUM),
    SOMNIUM_THREAD_UNIT(Rarity.EPIC, 0xFFE09E, true, GradientPreset.SOMNIUM),

    // Sakura Wonderland multiblock (Lime + Pearl White + Sakura Pink fairy-tale theme)
    WONDERLAND_BORDER(Rarity.RARE, 0xA8F078, true, GradientPreset.WONDERLAND),
    WONDERLAND_BARRIER(Rarity.RARE, 0xFFD4EC, true, GradientPreset.WONDERLAND),
    WONDERLAND_UNIT(Rarity.EPIC, 0xB8F58C, true, GradientPreset.WONDERLAND),
    WONDERLAND_CORE(Rarity.EPIC, 0xFFB4E0, true, GradientPreset.WONDERLAND),

    // Mnemosyne Athenaeum multiblock (Pure White + Pale Blue + Sakura Pink + Pastel Lavender)
    MNEMOSYNE_CASING(Rarity.RARE, 0xE6F4FF, true, GradientPreset.MNEMOSYNE),
    MNEMOSYNE_UNIT(Rarity.EPIC, 0xD8ECFF, true, GradientPreset.MNEMOSYNE),
    MNEMOSYNE_CORE(Rarity.EPIC, 0xFFB8E8, true, GradientPreset.MNEMOSYNE),
    MNEMOSYNE_NODE(Rarity.EPIC, 0x9EF2FF, true, GradientPreset.MNEMOSYNE),
    MNEMOSYNE_SPECIAL(Rarity.EPIC, 0xD4B8FF, true, GradientPreset.MNEMOSYNE),
    MNEMOSYNE_CREATIVE(Rarity.EPIC, 0xFFFFFF, true, GradientPreset.RAINBOW),

    // 8-Tier Upgrade Cards & Energy Cells (strictly matching card frame & cell tier colors)
    TIER_BASIC(Rarity.COMMON, 0x4CE06D, false),       // Green frame (#38C759)
    TIER_ADVANCED(Rarity.UNCOMMON, 0xFF5765, false),  // Red frame (#E63946)
    TIER_ELITE(Rarity.RARE, 0x4CC9F0, false),         // Sky Aqua frame (#4CC9F0)
    TIER_ULTIMATE(Rarity.RARE, 0xB86BFF, false),      // Violet frame (#A855F7)
    TIER_ABSOLUTE(Rarity.EPIC, 0xF5CC18, false),      // Gold frame (#F5CC18)
    TIER_SUPREME(Rarity.EPIC, 0xD93848, false),       // Crimson frame (#D43644)
    TIER_COSMIC(Rarity.EPIC, 0xD4ACFF, false),        // Lavender frame (#CEA2FC)
    TIER_INFINITE(Rarity.EPIC, 0x66FFE8, true),       // Prismatic rainbow frame

    // Special function cards & tools
    CARD_SAKURA(Rarity.RARE, 0xFFA6D2, false),        // Sakura Pink card frame
    CARD_MEMORIAL(Rarity.EPIC, 0xD680FF, false),      // Memorial Purple card frame
    CARD_AE_OUTPUT(Rarity.RARE, 0xFF8EC7, false),     // Pink (explicitly specified)
    MEMORY_CARD(Rarity.RARE, 0xFF82BE, false),        // Rose Pink card frame
    MEMORIAL_STAFF(Rarity.EPIC, 0xE580FF, false),
    DREAMWAND(Rarity.EPIC, 0xFF9AE2, true, GradientPreset.SOMNIUM),
    CRYO_SABER(Rarity.EPIC, 0x5CEBFF, true, GradientPreset.CRYO),
    COSMILITE_OMNI_TOOL(Rarity.EPIC, 0xFFD452, false),

    // Storage Cell / Component Tiers (1k ~ 256M + Creative)
    STORAGE_1K(Rarity.COMMON, 0xD8DEE8, false),
    STORAGE_4K(Rarity.COMMON, 0x7FE89E, false),
    STORAGE_16K(Rarity.UNCOMMON, 0x6ED8FF, false),
    STORAGE_64K(Rarity.UNCOMMON, 0xFFA8D0, false),
    STORAGE_256K(Rarity.RARE, 0xFFE066, false),
    STORAGE_1M(Rarity.RARE, 0xFF7EC8, false),
    STORAGE_4M(Rarity.RARE, 0xE078FF, false),
    STORAGE_16M(Rarity.EPIC, 0xB96EFF, false),
    STORAGE_64M(Rarity.EPIC, 0xFF5C8A, false),
    STORAGE_256M(Rarity.EPIC, 0xFFBE3B, false),
    STORAGE_CREATIVE(Rarity.EPIC, 0xFF8CE0, true),

    // Machines & Drive
    MACHINE_UTILITY(Rarity.UNCOMMON, 0xFFB3D6, false),
    MACHINE_PROCESSING(Rarity.RARE, 0xFF7EC4, false),
    MACHINE_DRIVE(Rarity.RARE, 0x7CE4FF, false),
    MACHINE_DREAMWEAVER(Rarity.EPIC, 0xE27BFF, false),
    MACHINE_FABRICATOR(Rarity.EPIC, 0xFFD24D, false);

    private enum GradientPreset {
        RAINBOW(new int[]{
                0xFF6B8A, // Rose Red
                0xFFB347, // Warm Orange
                0xFFE855, // Bright Yellow
                0x6BFF8E, // Mint Green
                0x5CEEFF, // Sky Cyan
                0x7FA6FF, // Periwinkle Blue
                0xD680FF  // Orchid Purple
        }, 4200L),
        CRYO(new int[]{
                0xD4F8FF, // Glacial Ice Light Blue
                0x78F4FF, // Neon Aqua Cyan
                0x2CE0FF, // Electric Cyan
                0x28A8FF, // Vivid Sky Blue
                0x3D6DFF, // Deep Neon Blue
                0x28A8FF  // Vivid Sky Blue (smooth loop)
        }, 2800L),
        STELLAR_PERMAFROST(new int[]{
                0xECFBFF, // Extreme Frost Ice-White
                0x94ECFF, // Star-Ice Cyan
                0x48B6FF, // Celestial Frost Blue
                0x2A66E8, // Deep Star-Blue
                0x5852E0, // Cosmic Indigo Glint
                0x48B6FF  // Smooth loop
        }, 3200L),
        SOMNIUM(new int[]{
                0xFFF4FC, // Riuri Pearl White
                0xFFA4DA, // Sakura Blossom Pink
                0xD682FF, // Memorial Orchid Violet
                0xFFDC78, // Astral Celestial Gold
                0xFFA4DA  // Smooth loop
        }, 3400L),
        ASTRAL_SPIRE(new int[]{
                0xFFF099, // Astral Starlight Gold
                0xFF96E8, // Spire Rose Nebula
                0xB49EFF, // Convergence Violet
                0x7AE8FF, // Celestial Conduit Cyan
                0xD89CFF  // Smooth loop
        }, 3000L),
        TIER_SAKURA(new int[]{
                0xFFD6EA, // Soft Petal Blush
                0xFF96C8, // Sakura Blossom Pink
                0xFF66B2, // Vibrant Cherry Rose
                0xFFB8DC, // Light Petal Pink
                0xFFEAF4  // Smooth Pearl Loop
        }, 3000L),
        TIER_ASTRAL(new int[]{
                0xFFF8C4, // Pale Starlight Cream
                0xFFE055, // Solar Astral Gold
                0xFFB830, // Radiant Amber Gold
                0xFFD966, // Warm Gold
                0xFFF2A8  // Smooth loop
        }, 3000L),
        TIER_MEMORIAL(new int[]{
                0xF2CCFF, // Soft Lilac Mist
                0xD87DFF, // Memorial Orchid Violet
                0xB866FF, // Bright Amethyst
                0xFF8CD8, // Sakura Magenta Glint
                0xE4B4FF  // Smooth loop
        }, 3000L),
        TIER_MIRACLE(new int[]{
                0x9EFFE8, // Luminous Mint Aqua
                0x7CF4FF, // Miracle Sky Cyan
                0xB8A8FF, // Soft Dream Lavender
                0xFFA8E2, // Radiant Blossom Pink
                0xFFF0B8  // Smooth Golden Cream
        }, 2800L),
        FATHOMLESS(new int[]{
                0x9AB4FF, // Bright Abyssal Periwinkle (high contrast)
                0xC8A2FF, // Void Starlight Violet
                0xFFA0E0, // Nebula Sakura Rose
                0xFFE48C, // Celestial Sovereign Gold
                0x9CF4FF, // Abyssal Starlight Cyan
                0xC8A2FF  // Smooth loop
        }, 2800L),
        GENESIS(new int[]{
                0xFFFFFF, // Pure Creation White
                0xFFE98A, // Primordial Sovereign Gold
                0xFF9AD8, // Celestial Sakura Rose
                0x9EF6FF, // Infinite Starlight Cyan
                0xC49CFF, // Transcendent Astral Violet
                0xFFE98A  // Smooth loop
        }, 2200L),
        WONDERLAND(new int[]{
                0xB8FF70, // Bright Wonderland Lime
                0xFFF6FC, // Tea-Party Pearl White
                0xFF9AD4, // Cherry Blossom Pink
                0xD6FF8A, // Sunlit Meadow Lime
                0xFFB8E4  // Smooth loop
        }, 3200L),
        MNEMOSYNE(new int[]{
                0xFFFFFF, // Pure Ivory White
                0xA8E4FF, // Pale Sky Blue
                0xFFB6E0, // Sakura Blossom Pink
                0xD4B8FF, // Pastel Lavender
                0xE6F6FF  // Smooth loop
        }, 3000L);

        final int[] palette;
        final long cycleMs;

        GradientPreset(int[] palette, long cycleMs) {
            this.palette = palette;
            this.cycleMs = cycleMs;
        }
    }

    private final Rarity rarity;
    private final int rgb;
    private final boolean rainbow;
    private final GradientPreset gradientPreset;

    SakuraNameStyle(Rarity rarity, int rgb, boolean rainbow) {
        this(rarity, rgb, rainbow, GradientPreset.RAINBOW);
    }

    SakuraNameStyle(Rarity rarity, int rgb, boolean rainbow, GradientPreset gradientPreset) {
        this.rarity = rarity;
        this.rgb = rgb;
        this.rainbow = rainbow;
        this.gradientPreset = gradientPreset;
    }

    public Rarity rarity() {
        return rarity;
    }

    public int rgb() {
        return rgb;
    }

    public boolean isRainbow() {
        return rainbow;
    }

    public Item.Properties applyTo(Item.Properties properties) {
        return properties.rarity(rarity);
    }

    /**
     * Applies this name style statically (time-independent) so {@code Item#getName(ItemStack)}
     * produces an equal {@link Component} across ticks and allows vanilla hotbar titles to fade out.
     */
    public Component apply(Component base) {
        if (base == null) {
            return Component.empty();
        }
        if (rainbow && FMLEnvironment.dist == Dist.CLIENT) {
            Component rainbowComp = tryBuildClientGradient(base, gradientPreset.palette, 0.0, false);
            if (rainbowComp != null) {
                return rainbowComp;
            }
        }
        return base.copy().withStyle(style -> style.withColor(TextColor.fromRgb(rgb)));
    }

    /**
     * Applies a live time-animated flowing gradient for client tooltips.
     */
    public Component applyDynamic(Component base, boolean italic) {
        if (base == null) {
            return Component.empty();
        }
        if (rainbow && FMLEnvironment.dist == Dist.CLIENT
                && com.sakurarina.sakuramemorial.config.SakuraClientConfig.isEnableDynamicGradientNames()) {
            long cycle = gradientPreset.cycleMs;
            double phase = (Util.getMillis() % cycle) / (double) cycle;
            Component rainbowComp = tryBuildClientGradient(base, gradientPreset.palette, phase, italic);
            if (rainbowComp != null) {
                return rainbowComp;
            }
        }
        return base.copy().withStyle(style -> {
            var updated = style.withColor(TextColor.fromRgb(rgb));
            return italic ? updated.withItalic(true) : updated;
        });
    }

    private static Component tryBuildClientGradient(Component base, int[] palette, double phase, boolean italic) {
        try {
            String text = base.getString();
            if (text.isEmpty() || text.startsWith("item.") || text.startsWith("block.")) {
                return null;
            }
            MutableComponent out = Component.empty();
            int len = text.length();
            for (int i = 0; i < len; ) {
                int cp = text.codePointAt(i);
                int charCount = Character.charCount(cp);
                String ch = text.substring(i, i + charCount);
                if (Character.isWhitespace(cp)) {
                    out.append(italic ? Component.literal(ch).withStyle(s -> s.withItalic(true)) : Component.literal(ch));
                } else {
                    double t = ((double) i / Math.max(1, len) - phase) % 1.0;
                    if (t < 0.0) {
                        t += 1.0;
                    }
                    int color = samplePalette(palette, t);
                    out.append(Component.literal(ch).withStyle(s -> {
                        var styled = s.withColor(TextColor.fromRgb(color));
                        return italic ? styled.withItalic(true) : styled;
                    }));
                }
                i += charCount;
            }
            return out;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static int samplePalette(int[] palette, double t) {
        int n = palette.length;
        double scaled = t * n;
        int idx0 = ((int) Math.floor(scaled)) % n;
        int idx1 = (idx0 + 1) % n;
        double frac = scaled - Math.floor(scaled);
        int c0 = palette[idx0];
        int c1 = palette[idx1];
        int r = (int) Math.round(((c0 >> 16) & 0xFF) * (1.0 - frac) + ((c1 >> 16) & 0xFF) * frac);
        int g = (int) Math.round(((c0 >> 8) & 0xFF) * (1.0 - frac) + ((c1 >> 8) & 0xFF) * frac);
        int b = (int) Math.round((c0 & 0xFF) * (1.0 - frac) + (c1 & 0xFF) * frac);
        return (r << 16) | (g << 8) | b;
    }

    public static SakuraNameStyle forMachine(com.sakurarina.sakuramemorial.machine.SakuraMachineType type) {
        return switch (type) {
            case SAKURA_DREAMWEAVER -> MACHINE_DREAMWEAVER;
            case SAKURA_FABRICATOR -> MACHINE_FABRICATOR;
            case SAKURA_POLYMERIZER, SAKURA_REFLUENTOR, SAKURA_CALCINER,
                    SAKURA_GERMINATOR, SAKURA_DISINTEGRATOR, SAKURA_PHASOR,
                    SAKURA_SYNTHESIZER, SAKURA_COLLAPSOR -> MACHINE_PROCESSING;
            default -> MACHINE_UTILITY;
        };
    }

    public static SakuraNameStyle forEnergyCell(com.sakurarina.sakuramemorial.block.SakuraEnergyCellTier tier) {
        return switch (tier) {
            case SAKURA -> TIER_BASIC;
            case GLACIAL -> TIER_ADVANCED;
            case ASTRAL -> TIER_ELITE;
            case MEMORIAL -> TIER_ULTIMATE;
            case MIRACLE -> TIER_ABSOLUTE;
            case FATHOMLESS -> TIER_COSMIC;
            case GENESIS -> TIER_INFINITE;
        };
    }

    public static SakuraNameStyle forStorageTier(com.sakurarina.sakuramemorial.item.cell.SakuraStorageTier tier) {
        return switch (tier) {
            case TIER_1K -> STORAGE_1K;
            case TIER_4K -> STORAGE_4K;
            case TIER_16K -> STORAGE_16K;
            case TIER_64K -> STORAGE_64K;
            case TIER_256K -> STORAGE_256K;
            case TIER_1M -> STORAGE_1M;
            case TIER_4M -> STORAGE_4M;
            case TIER_16M -> STORAGE_16M;
            case TIER_64M -> STORAGE_64M;
            case TIER_256M -> STORAGE_256M;
        };
    }

    public Item createItem(Item.Properties properties) {
        return new StyledItem(applyTo(properties), this);
    }

    public BlockItem createBlockItem(Block block, Item.Properties properties) {
        return new StyledBlockItem(block, applyTo(properties), this);
    }

    public BucketItem createBucketItem(Fluid fluid, Item.Properties properties) {
        return new StyledBucketItem(fluid, applyTo(properties), this);
    }

    public static final class StyledItem extends Item implements IDynamicNameItem {
        private final SakuraNameStyle nameStyle;

        public StyledItem(Properties properties, SakuraNameStyle nameStyle) {
            super(properties);
            this.nameStyle = nameStyle;
        }

        @Override
        public boolean hasDynamicName(ItemStack stack) {
            return nameStyle.isRainbow();
        }

        @Override
        public Component getStaticGradientName(ItemStack stack) {
            return nameStyle.apply(super.getName(stack));
        }

        @Override
        public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
            return nameStyle.applyDynamic(base, italic);
        }

        @Override
        public Component getName(ItemStack stack) {
            return getStaticGradientName(stack);
        }
    }

    public static class StyledBlockItem extends BlockItem implements IDynamicNameItem {
        private final SakuraNameStyle nameStyle;

        public StyledBlockItem(Block block, Properties properties, SakuraNameStyle nameStyle) {
            super(block, properties);
            this.nameStyle = nameStyle;
        }

        @Override
        public boolean hasDynamicName(ItemStack stack) {
            return nameStyle.isRainbow();
        }

        @Override
        public Component getStaticGradientName(ItemStack stack) {
            return nameStyle.apply(super.getName(stack));
        }

        @Override
        public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
            return nameStyle.applyDynamic(base, italic);
        }

        @Override
        public Component getName(ItemStack stack) {
            return getStaticGradientName(stack);
        }
    }

    public static final class StyledBucketItem extends BucketItem implements IDynamicNameItem {
        private final SakuraNameStyle nameStyle;

        public StyledBucketItem(Fluid fluid, Properties properties, SakuraNameStyle nameStyle) {
            super(fluid, properties);
            this.nameStyle = nameStyle;
        }

        @Override
        public boolean hasDynamicName(ItemStack stack) {
            return nameStyle.isRainbow();
        }

        @Override
        public Component getStaticGradientName(ItemStack stack) {
            return nameStyle.apply(super.getName(stack));
        }

        @Override
        public Component getDynamicTooltipName(ItemStack stack, Component base, boolean italic) {
            return nameStyle.applyDynamic(base, italic);
        }

        @Override
        public Component getName(ItemStack stack) {
            return getStaticGradientName(stack);
        }
    }
}
