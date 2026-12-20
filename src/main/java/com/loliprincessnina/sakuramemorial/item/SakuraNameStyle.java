package com.loliprincessnina.sakuramemorial.item;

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

    // Coins (6 material tiers)
    COIN_COPPER(Rarity.COMMON, 0xE08B55, false),
    COIN_IRON(Rarity.COMMON, 0xD8DEE8, false),
    COIN_GOLD(Rarity.UNCOMMON, 0xFFD54F, false),
    COIN_DIAMOND(Rarity.RARE, 0x5CEEFF, false),
    COIN_NETHERITE(Rarity.RARE, 0x9E7E90, false),
    COIN_MEMORIAL(Rarity.EPIC, 0xD87DFF, false),

    // Fluid buckets
    FLUID_MAGMA(Rarity.COMMON, 0xFF7033, false),
    FLUID_SLIME(Rarity.COMMON, 0x7CE052, false),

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
    CRYO_SABER(Rarity.EPIC, 0x5CEBFF, false),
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

    private static final int[] RAINBOW_PALETTE = {
            0xFF6B8A, // Rose Red
            0xFFB347, // Warm Orange
            0xFFE855, // Bright Yellow
            0x6BFF8E, // Mint Green
            0x5CEEFF, // Sky Cyan
            0x7FA6FF, // Periwinkle Blue
            0xD680FF  // Orchid Purple
    };

    private final Rarity rarity;
    private final int rgb;
    private final boolean rainbow;

    SakuraNameStyle(Rarity rarity, int rgb, boolean rainbow) {
        this.rarity = rarity;
        this.rgb = rgb;
        this.rainbow = rainbow;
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
            Component rainbowComp = tryBuildClientRainbow(base, 0.0, false);
            if (rainbowComp != null) {
                return rainbowComp;
            }
        }
        return base.copy().withStyle(style -> style.withColor(TextColor.fromRgb(rgb)));
    }

    /**
     * Applies a live time-animated flowing rainbow gradient for client tooltips.
     */
    public Component applyDynamic(Component base, boolean italic) {
        if (base == null) {
            return Component.empty();
        }
        if (rainbow && FMLEnvironment.dist == Dist.CLIENT) {
            double phase = (Util.getMillis() % 4200L) / 4200.0;
            Component rainbowComp = tryBuildClientRainbow(base, phase, italic);
            if (rainbowComp != null) {
                return rainbowComp;
            }
        }
        return base.copy().withStyle(style -> {
            var updated = style.withColor(TextColor.fromRgb(rgb));
            return italic ? updated.withItalic(true) : updated;
        });
    }

    private static Component tryBuildClientRainbow(Component base, double phase, boolean italic) {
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
                    int color = sampleRainbow(t);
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

    private static int sampleRainbow(double t) {
        int n = RAINBOW_PALETTE.length;
        double scaled = t * n;
        int idx0 = ((int) Math.floor(scaled)) % n;
        int idx1 = (idx0 + 1) % n;
        double frac = scaled - Math.floor(scaled);
        int c0 = RAINBOW_PALETTE[idx0];
        int c1 = RAINBOW_PALETTE[idx1];
        int r = (int) Math.round(((c0 >> 16) & 0xFF) * (1.0 - frac) + ((c1 >> 16) & 0xFF) * frac);
        int g = (int) Math.round(((c0 >> 8) & 0xFF) * (1.0 - frac) + ((c1 >> 8) & 0xFF) * frac);
        int b = (int) Math.round((c0 & 0xFF) * (1.0 - frac) + (c1 & 0xFF) * frac);
        return (r << 16) | (g << 8) | b;
    }

    public static SakuraNameStyle forMachine(com.loliprincessnina.sakuramemorial.machine.SakuraMachineType type) {
        return switch (type) {
            case SAKURA_DREAMWEAVER -> MACHINE_DREAMWEAVER;
            case SAKURA_FABRICATOR -> MACHINE_FABRICATOR;
            case SAKURA_POLYMERIZER, SAKURA_REFLUENTOR, SAKURA_CALCINER,
                    SAKURA_GERMINATOR, SAKURA_DISINTEGRATOR, SAKURA_PHASOR,
                    SAKURA_SYNTHESIZER, SAKURA_COLLAPSOR -> MACHINE_PROCESSING;
            default -> MACHINE_UTILITY;
        };
    }

    public static SakuraNameStyle forEnergyCell(com.loliprincessnina.sakuramemorial.block.SakuraEnergyCellTier tier) {
        return switch (tier) {
            case BASIC -> TIER_BASIC;
            case ADVANCED -> TIER_ADVANCED;
            case ELITE -> TIER_ELITE;
            case ULTIMATE -> TIER_ULTIMATE;
            case ABSOLUTE -> TIER_ABSOLUTE;
            case SUPREME -> TIER_SUPREME;
            case COSMIC -> TIER_COSMIC;
            case INFINITE -> TIER_INFINITE;
        };
    }

    public static SakuraNameStyle forStorageTier(com.loliprincessnina.sakuramemorial.item.cell.SakuraStorageTier tier) {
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

    public static final class StyledBlockItem extends BlockItem implements IDynamicNameItem {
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
