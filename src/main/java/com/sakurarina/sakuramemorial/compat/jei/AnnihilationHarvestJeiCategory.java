package com.sakurarina.sakuramemorial.compat.jei;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.block.ModBlocks;
import com.sakurarina.sakuramemorial.config.SakuraServerConfig;
import com.sakurarina.sakuramemorial.item.ModItems;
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
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Clean, minimal-text JEI category using AE2's ME Annihilation Plane as
 * catalyst to showcase
 * special material acquisition:
 * <ul>
 * <li>AE2 Sky Stone Dust (Overworld build-height air)</li>
 * <li>Sakura Memorial Astral Dust (Nether build-height air)</li>
 * <li>AE2 Lightning Tech Firmament Dust (End build-height air) &amp; Floating
 * Matter (Silk Touch Shulker Bullet)</li>
 * <li>All Sakura Memorial AE Keys (7 harvested aspects + Sakura Memorial &amp;
 * Genesis Quintessence)</li>
 * </ul>
 * On-canvas visuals remain ultra-compact; hovering reveals full detailed
 * conditions &amp; yields.
 */
public final class AnnihilationHarvestJeiCategory implements IRecipeCategory<AnnihilationHarvestJeiCategory.Entry> {

        public static final RecipeType<Entry> RECIPE_TYPE = RecipeType.create(SakuraMemorial.MOD_ID,
                        "annihilation_harvest", Entry.class);

        private static final int WIDTH = 176;
        private static final int HEIGHT = 38;

        private static final int ENV_SLOT_X = 8;
        private static final int ENV_SLOT_Y = 11;
        private static final int TOOL_SLOT_X = 30;
        private static final int TOOL_SLOT_Y = 11;
        private static final int OUT_SLOT_X = 150;
        private static final int OUT_SLOT_Y = 11;

        private static final ResourceLocation AE2LT_FIRMAMENT_DUST = ResourceLocation.parse("ae2lt:firmament_dust");
        private static final ResourceLocation AE2LT_FLOATING_MATTER = ResourceLocation.parse("ae2lt:floating_matter");

        public record Entry(
                        ResourceLocation id,
                        List<ItemStack> envItems,
                        List<FluidStack> envFluids,
                        ItemStack toolIcon,
                        @Nullable ItemStack outputItem,
                        @Nullable AEKey outputKey,
                        long outputAmount,
                        String shortTag,
                        int accentColor,
                        List<Component> detailedTooltip) {
        }

        private final IDrawable icon;

        public AnnihilationHarvestJeiCategory(IGuiHelper guiHelper) {
                this.icon = guiHelper.createDrawableIngredient(
                                VanillaTypes.ITEM_STACK,
                                new ItemStack(AEParts.ANNIHILATION_PLANE));
        }

        public static List<Entry> collectEntries() {
                List<Entry> list = new ArrayList<>();
                ItemStack plane = new ItemStack(AEParts.ANNIHILATION_PLANE);
                boolean nonAirPlaneEnabled = SakuraServerConfig.isAnnihilationEnableNonAirHarvest();
                ItemStack nonAirTool = nonAirPlaneEnabled ? plane : new ItemStack(ModBlocks.SAKURA_STARBREAKER.get());
                int airTicks = Math.max(1, SakuraServerConfig.getAnnihilationAirHarvestIntervalTicks());
                String airSecNum = (airTicks % 20 == 0)
                        ? Integer.toString(airTicks / 20)
                        : String.format(java.util.Locale.ROOT, "%.1f", airTicks / 20.0);
                String airSec = airSecNum + "s";

                // 1. AE2 Sky Stone Dust (Overworld top)
                list.add(new Entry(
                                id("sky_stone_dust"),
                                List.of(new ItemStack(Items.GRASS_BLOCK)),
                                List.of(),
                                plane,
                                new ItemStack(AEItems.SKY_DUST.asItem()),
                                null,
                                1L,
                                "gui.sakuramemorial.jei.annihilation.tag.y_max",
                                0xFF6E88A8,
                                List.of(
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.sky_dust.title")
                                                                .withStyle(ChatFormatting.AQUA),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.sky_dust.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.sky_dust.desc2")
                                                                .withStyle(ChatFormatting.YELLOW),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.env_card_hint")
                                                                .withStyle(ChatFormatting.GREEN))));

                // 2. Sakura Memorial Astral Dust (Nether top)
                list.add(new Entry(
                                id("astral_dust"),
                                List.of(new ItemStack(Items.NETHERRACK)),
                                List.of(),
                                plane,
                                new ItemStack(ModItems.ASTRAL_DUST.get()),
                                null,
                                1L,
                                "gui.sakuramemorial.jei.annihilation.tag.y_max",
                                0xFFFFCC55,
                                List.of(
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.astral_dust.title")
                                                                .withStyle(ChatFormatting.GOLD),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.astral_dust.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.astral_dust.desc2")
                                                                .withStyle(ChatFormatting.YELLOW),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.env_card_hint")
                                                                .withStyle(ChatFormatting.GREEN))));

                // 3. AE2LT Firmament Dust & Floating Matter (only when AE2LT is loaded)
                Item firmamentDust = BuiltInRegistries.ITEM.get(AE2LT_FIRMAMENT_DUST);
                if (firmamentDust != Items.AIR) {
                        list.add(new Entry(
                                        id("ae2lt_firmament_dust"),
                                        List.of(new ItemStack(Items.END_STONE)),
                                        List.of(),
                                        plane,
                                        new ItemStack(firmamentDust),
                                        null,
                                        1L,
                                        "gui.sakuramemorial.jei.annihilation.tag.y_max",
                                        0xFFB48CFF,
                                        List.of(
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.firmament_dust.title")
                                                                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.firmament_dust.desc1")
                                                                        .withStyle(ChatFormatting.GRAY),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.firmament_dust.desc2")
                                                                        .withStyle(ChatFormatting.YELLOW),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.env_card_hint")
                                                                        .withStyle(ChatFormatting.GREEN))));
                }
                Item floatingMatter = BuiltInRegistries.ITEM.get(AE2LT_FLOATING_MATTER);
                if (floatingMatter != Items.AIR) {
                        list.add(new Entry(
                                        id("ae2lt_floating_matter"),
                                        List.of(new ItemStack(Items.SHULKER_SHELL)),
                                        List.of(),
                                        new ItemStack(Items.ENCHANTED_BOOK),
                                        new ItemStack(floatingMatter),
                                        null,
                                        1L,
                                        "gui.sakuramemorial.jei.annihilation.tag.silk",
                                        0xFFD49EFF,
                                        List.of(
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.floating_matter.title")
                                                                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.floating_matter.desc1")
                                                                        .withStyle(ChatFormatting.GRAY),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.floating_matter.desc2")
                                                                        .withStyle(ChatFormatting.YELLOW))));
                }

                // 4. All Sakura Memorial AE Keys (7 harvested aspects + 2 synthesized/endgame
                // aspects)
                long hazeYield = SakuraServerConfig.getEtherealHazeAirYield();
                list.add(new Entry(
                                id("key_ethereal_haze"),
                                List.of(new ItemStack(Items.POWDER_SNOW_BUCKET), new ItemStack(Items.EMERALD_ORE)),
                                List.of(),
                                plane,
                                null,
                                SakuraMemorialKey.ETHEREAL_HAZE,
                                Math.max(1L, hazeYield),
                                "Y>128 · " + airSec,
                                0xFFA8C8FF,
                                List.of(
                                                SakuraMemorialKey.ETHEREAL_HAZE.getDisplayName().copy()
                                                                .withStyle(ChatFormatting.AQUA),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.ethereal_haze.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.ethereal_haze.desc2",
                                                                hazeYield, airSecNum)
                                                                .withStyle(ChatFormatting.YELLOW),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.env_card_hint")
                                                                .withStyle(ChatFormatting.GREEN))));

                long dreadDeep = SakuraServerConfig.getAbyssalDreadDeepDarkYield();
                long dreadSoul = SakuraServerConfig.getAbyssalDreadSoulSandValleyYield();
                list.add(new Entry(
                                id("key_abyssal_dread"),
                                List.of(new ItemStack(Items.SCULK), new ItemStack(Items.SOUL_SAND)),
                                List.of(),
                                plane,
                                null,
                                SakuraMemorialKey.ABYSSAL_DREAD,
                                Math.max(1L, dreadDeep),
                                airSec,
                                0xFF9464E8,
                                List.of(
                                                SakuraMemorialKey.ABYSSAL_DREAD.getDisplayName().copy()
                                                                .withStyle(ChatFormatting.DARK_PURPLE),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.abyssal_dread.desc1",
                                                                dreadDeep, airSecNum).withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.abyssal_dread.desc2",
                                                                dreadSoul, airSecNum)
                                                                .withStyle(ChatFormatting.YELLOW),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.env_card_hint")
                                                                .withStyle(ChatFormatting.GREEN))));

                long blightYield = SakuraServerConfig.getBlightIchorAirYield();
                list.add(new Entry(
                                id("key_blight_ichor"),
                                List.of(new ItemStack(Items.LILY_PAD), new ItemStack(Items.MANGROVE_PROPAGULE)),
                                List.of(),
                                plane,
                                null,
                                SakuraMemorialKey.BLIGHT_ICHOR,
                                Math.max(1L, blightYield),
                                "Y>63 · " + airSec,
                                0xFF8EDB48,
                                List.of(
                                                SakuraMemorialKey.BLIGHT_ICHOR.getDisplayName().copy()
                                                                .withStyle(ChatFormatting.GREEN),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.blight_ichor.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.blight_ichor.desc2",
                                                                blightYield, airSecNum)
                                                                .withStyle(ChatFormatting.YELLOW),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.env_card_hint")
                                                                .withStyle(ChatFormatting.GREEN))));

                List<ItemStack> weepingBlocks = new ArrayList<>();
                List<FluidStack> weepingFluids = new ArrayList<>();
                long maxWeepingYield = 1L;
                for (var spec : com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper
                                .getAllCoolantSpecs()) {
                        long y = com.sakurarina.sakuramemorial.ae2.AnnihilationPlaneHarvestHelper
                                        .computeWeepingRimeYieldFromMultiplier(spec.multiplier());
                        if (y <= 0L) {
                                continue;
                        }
                        if (spec.isSolid() && spec.item() instanceof net.minecraft.world.item.BlockItem) {
                                weepingBlocks.add(new ItemStack(spec.item()));
                                maxWeepingYield = Math.max(maxWeepingYield, y);
                        } else if (spec.isFluid() && spec.fluid() != null) {
                                weepingFluids.add(new FluidStack(spec.fluid(), 1000));
                                maxWeepingYield = Math.max(maxWeepingYield, y);
                        }
                }
                weepingBlocks.add(new ItemStack(Items.POWDER_SNOW_BUCKET));
                for (var entry : com.sakurarina.sakuramemorial.multiblock.AstralSpireFuelHelper
                                .getLiquidChemicalCoolantFluidMap().entrySet()) {
                        long y = com.sakurarina.sakuramemorial.ae2.AnnihilationPlaneHarvestHelper
                                        .computeWeepingRimeYieldFromMultiplier(entry.getValue().multiplier());
                        if (y > 0L) {
                                weepingFluids.add(new FluidStack(entry.getKey(), 1000));
                                maxWeepingYield = Math.max(maxWeepingYield, y);
                        }
                }
                long rimePerMult = SakuraServerConfig.getWeepingRimePerCoolantMultiplier();
                list.add(new Entry(
                                id("key_weeping_rime"),
                                weepingBlocks.isEmpty() ? List.of(new ItemStack(Items.SNOW_BLOCK))
                                                : List.copyOf(weepingBlocks),
                                weepingFluids.isEmpty() ? List.of(new FluidStack(Fluids.WATER, 1000))
                                                : List.copyOf(weepingFluids),
                                nonAirTool,
                                null,
                                SakuraMemorialKey.WEEPING_RIME,
                                maxWeepingYield,
                                "❄",
                                0xFF66DCFF,
                                withNonAirModeHint(nonAirPlaneEnabled, List.of(
                                                SakuraMemorialKey.WEEPING_RIME.getDisplayName().copy()
                                                                .withStyle(ChatFormatting.AQUA),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.weeping_rime.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.weeping_rime.desc_dynamic",
                                                                rimePerMult)
                                                                .withStyle(ChatFormatting.YELLOW),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.weeping_rime.desc_layers")
                                                                .withStyle(ChatFormatting.AQUA),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.env_card_hint")
                                                                .withStyle(ChatFormatting.GREEN)))));

                list.add(new Entry(
                                id("key_vitality_prima"),
                                List.of(
                                                new ItemStack(Items.POPPY),
                                                new ItemStack(Items.CHERRY_SAPLING),
                                                new ItemStack(Items.CHERRY_LEAVES)),
                                List.of(),
                                nonAirTool,
                                null,
                                SakuraMemorialKey.VITALITY_PRIMA,
                                Math.max(1L, SakuraServerConfig.getVitalityPrimaFlowerYield()),
                                "✿",
                                0xFF5CE68A,
                                withNonAirModeHint(nonAirPlaneEnabled, List.of(
                                                SakuraMemorialKey.VITALITY_PRIMA.getDisplayName().copy()
                                                                .withStyle(ChatFormatting.GREEN),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.vitality_prima.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.vitality_prima.desc2",
                                                                SakuraServerConfig.getVitalityPrimaFlowerYield(),
                                                                SakuraServerConfig.getVitalityPrimaSaplingYield(),
                                                                SakuraServerConfig.getVitalityPrimaLeavesYield())
                                                                .withStyle(ChatFormatting.YELLOW),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.env_card_hint")
                                                                .withStyle(ChatFormatting.GREEN)))));

                list.add(new Entry(
                                id("key_radiant_gleam"),
                                List.of(
                                                new ItemStack(Items.TORCH),
                                                new ItemStack(Items.GLOWSTONE),
                                                new ItemStack(Items.SEA_LANTERN),
                                                new ItemStack(Items.BEACON),
                                                new ItemStack(Items.DRAGON_EGG)),
                                List.of(),
                                nonAirTool,
                                null,
                                SakuraMemorialKey.RADIANT_GLEAM,
                                Math.max(1L, SakuraServerConfig.getRadiantGleamBasePerLight() * 15L),
                                "☀",
                                0xFFFFE266,
                                withNonAirModeHint(nonAirPlaneEnabled, List.of(
                                                SakuraMemorialKey.RADIANT_GLEAM.getDisplayName().copy()
                                                                .withStyle(ChatFormatting.YELLOW),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.radiant_gleam.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.radiant_gleam.desc2",
                                                                SakuraServerConfig.getRadiantGleamBasePerLight())
                                                                .withStyle(ChatFormatting.GOLD)))));

                long chronoYield = SakuraServerConfig.getChronoEchoPerXpSourceBlock();
                list.add(new Entry(
                                id("key_chrono_echo"),
                                List.of(new ItemStack(Items.EXPERIENCE_BOTTLE)),
                                List.of(),
                                nonAirTool,
                                null,
                                SakuraMemorialKey.CHRONO_ECHO,
                                Math.max(1L, chronoYield),
                                "gui.sakuramemorial.jei.annihilation.tag.xp",
                                0xFF5ED4FF,
                                withNonAirModeHint(nonAirPlaneEnabled, List.of(
                                                SakuraMemorialKey.CHRONO_ECHO.getDisplayName().copy()
                                                                .withStyle(ChatFormatting.AQUA),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.chrono_echo.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.chrono_echo.desc2",
                                                                chronoYield).withStyle(ChatFormatting.YELLOW)))));

                int bypInterval = Math.max(1, SakuraServerConfig.getWonderlandByproductCraftInterval());
                long bypAmount = SakuraServerConfig.getWonderlandByproductSakuraAmount();
                if (bypAmount > 0L) {
                        int tableCount = bypInterval <= 64 ? bypInterval : 1;
                        list.add(new Entry(
                                        id("key_sakura_memorial"),
                                        List.of(new ItemStack(Items.CRAFTING_TABLE, tableCount)),
                                        List.of(),
                                        new ItemStack(ModBlocks.SAKURA_WONDERLAND_CORE.get()),
                                        null,
                                        SakuraMemorialKey.SAKURA_MEMORIAL,
                                        bypAmount,
                                        "×" + bypInterval,
                                        0xFFFF98CC,
                                        List.of(
                                                        SakuraMemorialKey.SAKURA_MEMORIAL.getDisplayName().copy()
                                                                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.sakura_memorial.desc1",
                                                                        bypInterval, bypAmount)
                                                                        .withStyle(ChatFormatting.GRAY))));
                }

                long spireThresh = Math.max(1_000L, SakuraServerConfig.getSpireByproductAeThreshold());
                long spireByp = SakuraServerConfig.getSpireByproductVoltaicAmount();
                if (spireByp > 0L) {
                        String spireThreshStr = com.sakurarina.sakuramemorial.multiblock.AstralSpireEnergyFormat
                                        .formatLong(spireThresh);
                        list.add(new Entry(
                                        id("key_voltaic_surge"),
                                        List.of(new ItemStack(ModBlocks.ENERGY_CELL_ASTRAL.get())),
                                        List.of(),
                                        new ItemStack(ModBlocks.ASTRAL_CONVERGENCE_SPIRE_CONTROLLER.get()),
                                        null,
                                        SakuraMemorialKey.VOLTAIC_SURGE,
                                        spireByp,
                                        spireThreshStr,
                                        0xFF55E6FF,
                                        List.of(
                                                        SakuraMemorialKey.VOLTAIC_SURGE.getDisplayName().copy()
                                                                        .withStyle(ChatFormatting.AQUA),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.voltaic_surge.desc1",
                                                                        spireThreshStr, spireByp)
                                                                        .withStyle(ChatFormatting.GRAY))));
                }

                int somniumInterval = Math.max(1, SakuraServerConfig.getSomniumByproductDispatchInterval());
                long somniumByp = SakuraServerConfig.getSomniumByproductCosmicAmount();
                if (somniumByp > 0L) {
                        list.add(new Entry(
                                        id("key_cosmic_reverie"),
                                        List.of(new ItemStack(Items.CRAFTING_TABLE, Math.min(64, somniumInterval))),
                                        List.of(),
                                        new ItemStack(ModBlocks.SOMNIUM_PLANISPHERE_CONTROLLER.get()),
                                        null,
                                        SakuraMemorialKey.COSMIC_REVERIE,
                                        somniumByp,
                                        "×" + somniumInterval,
                                        0xFFA982FF,
                                        List.of(
                                                        SakuraMemorialKey.COSMIC_REVERIE.getDisplayName().copy()
                                                                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.cosmic_reverie.desc1",
                                                                        somniumInterval, somniumByp)
                                                                        .withStyle(ChatFormatting.GRAY))));
                }

                int pantheonInterval = Math.max(1, SakuraServerConfig.getPantheonByproductCraftInterval());
                long pantheonByp = SakuraServerConfig.getPantheonByproductDevotionAmount();
                if (pantheonByp > 0L) {
                        list.add(new Entry(
                                        id("key_mortal_devotion"),
                                        List.of(new ItemStack(ModBlocks.PERMAFROST_PANTHEON_PATTERN_UNIT.get())),
                                        List.of(),
                                        new ItemStack(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get()),
                                        null,
                                        SakuraMemorialKey.MORTAL_DEVOTION,
                                        pantheonByp,
                                        "×" + pantheonInterval,
                                        0xFFFFD86B,
                                        List.of(
                                                        SakuraMemorialKey.MORTAL_DEVOTION.getDisplayName().copy()
                                                                        .withStyle(ChatFormatting.GOLD),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.mortal_devotion.desc1",
                                                                        pantheonInterval, pantheonByp)
                                                                        .withStyle(ChatFormatting.GRAY))));
                }

                list.add(new Entry(
                                id("key_genesis_quintessence"),
                                List.of(new ItemStack(ModItems.MIRACLE_MATTER.get())),
                                List.of(),
                                new ItemStack(ModBlocks.PERMAFROST_PANTHEON_CONTROLLER.get()),
                                null,
                                SakuraMemorialKey.GENESIS_QUINTESSENCE,
                                1L,
                                "★",
                                0xFFFFDF80,
                                List.of(
                                                SakuraMemorialKey.GENESIS_QUINTESSENCE.getDisplayName().copy()
                                                                .withStyle(ChatFormatting.GOLD),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.genesis_quintessence.desc1")
                                                                .withStyle(ChatFormatting.GRAY))));

                // 5. Soft-dependency external AEKeys & ECOP self-supply matrices (including
                // KubeJS custom supply cells)
                collectExternalSpecialEntries(list);

                return list;
        }

        /**
         * Collects soft-dependency catalysts for the special acquisition JEI page
         * (excluding {@code kubejs:*} items).
         */
        public static List<ItemStack> collectExternalCatalysts() {
                List<ItemStack> catalysts = new ArrayList<>();
                String[] catalystIds = {
                                "neoecoprototype:simplify_singularity_cell",
                                "neoecoprototype:simplify_sky_stone_dust_cell",
                                "neoecoprototype:lightning_self_supply_matrix",
                                "ae2lt:lightning_collector",
                                "data_energistics:data_extractor",
                                "data_energistics:data_sanctum",
                                "data_energistics:radix_containment_sphere",
                                "data_energistics:me_vacuum",
                                "data_energistics:astronomical_observatory",
                                "ae2_gvt:graviton_collector",
                                "molecularmanipulator:star_sea_calculation_mainframe",
                                "pigmeecraft:research_note",
                                "ae2lt:research_note",
                                "appflux:flux_accessor",
                                "appflux:induction_card"
                };
                for (String idStr : catalystIds) {
                        ItemStack st = itemStackOrEmpty(idStr);
                        if (!st.isEmpty()) {
                                catalysts.add(st);
                        }
                }
                return catalysts;
        }

        private static void collectExternalSpecialEntries(List<Entry> list) {
                // 5a. ECOP Self-Supply Matrices (Singularity, Sky Stone Dust, Lightning
                // Self-Supply, KJS EcoSupplyCellItem, MusicKey)
                collectEcopSelfSupplyEntries(list);

                // 5b. AE2LT Lightning Keys & AE2LTPP MaidPowerKey
                collectAe2LtKeyEntries(list);

                // 5c. Data Energistics core built-in 6 AEKeys (excluding magic integrations)
                collectDataEnergisticsKeyEntries(list);

                // 5d. AE2 Gravity Tech AEKeys (Graviton, Antigraviton, FeKey)
                collectAe2GvtKeyEntries(list);

                // 5e. Omnisequence StarSignalKey
                collectOmnisequenceKeyEntries(list);

                // 5f. AE2 Time Tech TimeKey
                collectAe2TsKeyEntries(list);

                // 5g. AppliedFlux FluxKey (FE)
                collectAppFluxKeyEntries(list);

                // 5h. Research Note -> Hyperdimensional Pigmee (supports both pigmeecraft and
                // older ae2lt)
                collectResearchNotePigmeeEntry(list);
        }

        private static void collectEcopSelfSupplyEntries(List<Entry> list) {
                ItemStack ecopDrive = itemStackOrFallback("neoecoprototype:simplify_drive",
                                itemStackOrFallback("neoecoae:storage_system",
                                                new ItemStack(AEParts.ANNIHILATION_PLANE)));

                // ECO - L1 Singularity Matrix -> AE2 Singularity
                ItemStack singCell = itemStackOrEmpty("neoecoprototype:simplify_singularity_cell");
                if (!singCell.isEmpty()) {
                        list.add(new Entry(
                                        id("ecop_singularity_matrix"),
                                        List.of(singCell),
                                        List.of(),
                                        ecopDrive,
                                        new ItemStack(AEItems.SINGULARITY.asItem()),
                                        null,
                                        1L,
                                        "ECO",
                                        0xFF7CF5C0,
                                        List.of(
                                                        singCell.getHoverName().copy().withStyle(ChatFormatting.AQUA),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ecop_singularity.desc1")
                                                                        .withStyle(ChatFormatting.GRAY),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ecop_singularity.desc2")
                                                                        .withStyle(ChatFormatting.YELLOW))));
                }

                // ECO - L1 Sky Stone Dust Matrix -> AE2 Sky Stone Dust
                ItemStack skyCell = itemStackOrEmpty("neoecoprototype:simplify_sky_stone_dust_cell");
                if (!skyCell.isEmpty()) {
                        list.add(new Entry(
                                        id("ecop_sky_stone_dust_matrix"),
                                        List.of(skyCell),
                                        List.of(),
                                        ecopDrive,
                                        new ItemStack(AEItems.SKY_DUST.asItem()),
                                        null,
                                        1L,
                                        "ECO",
                                        0xFF7CF5C0,
                                        List.of(
                                                        skyCell.getHoverName().copy().withStyle(ChatFormatting.AQUA),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ecop_sky_dust.desc1")
                                                                        .withStyle(ChatFormatting.GRAY),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ecop_sky_dust.desc2")
                                                                        .withStyle(ChatFormatting.YELLOW))));
                }

                // ECOP Lightning Self-Supply Matrix -> High Voltage & Extreme High Voltage
                // Lightning Keys
                ItemStack ltCell = itemStackOrEmpty("neoecoprototype:lightning_self_supply_matrix");
                if (!ltCell.isEmpty()) {
                        AEKey hv = reflectStaticAeKey("com.moakiee.ae2lt.me.key.LightningKey", "HIGH_VOLTAGE");
                        AEKey ehv = reflectStaticAeKey("com.moakiee.ae2lt.me.key.LightningKey", "EXTREME_HIGH_VOLTAGE");
                        if (hv != null) {
                                list.add(new Entry(
                                                id("ecop_lightning_self_hv"),
                                                List.of(ltCell),
                                                List.of(),
                                                ecopDrive,
                                                null,
                                                hv,
                                                1L,
                                                "⚡",
                                                0xFF66CCFF,
                                                List.of(
                                                                ltCell.getHoverName().copy()
                                                                                .withStyle(ChatFormatting.AQUA),
                                                                Component.translatable(
                                                                                "gui.sakuramemorial.jei.annihilation.ecop_lightning.desc1")
                                                                                .withStyle(ChatFormatting.GRAY),
                                                                Component.translatable(
                                                                                "gui.sakuramemorial.jei.annihilation.ecop_lightning.desc2")
                                                                                .withStyle(ChatFormatting.YELLOW))));
                        }
                        if (ehv != null) {
                                list.add(new Entry(
                                                id("ecop_lightning_self_ehv"),
                                                List.of(ltCell),
                                                List.of(),
                                                ecopDrive,
                                                null,
                                                ehv,
                                                1L,
                                                "⚡⚡",
                                                0xFF9E7BFF,
                                                List.of(
                                                                ltCell.getHoverName().copy()
                                                                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                                                                Component.translatable(
                                                                                "gui.sakuramemorial.jei.annihilation.ecop_lightning.desc1")
                                                                                .withStyle(ChatFormatting.GRAY),
                                                                Component.translatable(
                                                                                "gui.sakuramemorial.jei.annihilation.ecop_lightning.desc2")
                                                                                .withStyle(ChatFormatting.YELLOW))));
                        }
                }

                // KubeJS-registered ECOP EcoSupplyCellItem across ALL namespaces (including
                // kubejs:*)
                try {
                        Class<?> ecoSupplyCls = Class.forName("cn.dancingsnow.neoecoprototype.items.EcoSupplyCellItem");
                        Method suppliedKeysMethod = ecoSupplyCls.getMethod("suppliedKeys");
                        int kjsIdx = 0;
                        for (ResourceLocation rl : BuiltInRegistries.ITEM.keySet()) {
                                Item item = BuiltInRegistries.ITEM.get(rl);
                                if (!ecoSupplyCls.isInstance(item))
                                        continue;
                                Object res = suppliedKeysMethod.invoke(item);
                                if (!(res instanceof List<?> keys) || keys.isEmpty())
                                        continue;
                                ItemStack src = new ItemStack(item);
                                for (Object kObj : keys) {
                                        if (!(kObj instanceof AEKey key))
                                                continue;
                                        list.add(new Entry(
                                                        id("ecop_kjs_supply_" + (kjsIdx++)),
                                                        List.of(src),
                                                        List.of(),
                                                        ecopDrive,
                                                        null,
                                                        key,
                                                        key.getAmountPerUnit(),
                                                        "KJS",
                                                        0xFF7CF5C0,
                                                        List.of(
                                                                        src.getHoverName().copy()
                                                                                        .withStyle(ChatFormatting.AQUA),
                                                                        Component.translatable(
                                                                                        "gui.sakuramemorial.jei.annihilation.ecop_kjs_supply.desc1")
                                                                                        .withStyle(ChatFormatting.GRAY),
                                                                        Component.translatable(
                                                                                        "gui.sakuramemorial.jei.annihilation.ecop_kjs_supply.desc2")
                                                                                        .withStyle(ChatFormatting.YELLOW))));
                                }
                        }
                } catch (Throwable ignored) {
                }

                // ECOP MusicKey (Data Energistics integration)
                AEKey musicKey = reflectStaticAeKey(
                                "cn.dancingsnow.neoecoprototype.integration.dataenergistics.MusicKey", "INSTANCE");
                if (musicKey != null) {
                        list.add(new Entry(
                                        id("ecop_music_key"),
                                        List.of(new ItemStack(Items.JUKEBOX)),
                                        List.of(),
                                        ecopDrive,
                                        null,
                                        musicKey,
                                        1L,
                                        "♪",
                                        0xFFFF9AD5,
                                        List.of(
                                                        musicKey.getDisplayName().copy()
                                                                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ecop_music.desc1")
                                                                        .withStyle(ChatFormatting.GRAY))));
                }
        }

        private static void collectAe2LtKeyEntries(List<Entry> list) {
                AEKey hv = reflectStaticAeKey("com.moakiee.ae2lt.me.key.LightningKey", "HIGH_VOLTAGE");
                AEKey ehv = reflectStaticAeKey("com.moakiee.ae2lt.me.key.LightningKey", "EXTREME_HIGH_VOLTAGE");
                ItemStack collector = itemStackOrFallback("ae2lt:lightning_collector",
                                new ItemStack(Items.LIGHTNING_ROD));
                if (hv != null) {
                        list.add(new Entry(
                                        id("ae2lt_lightning_hv"),
                                        List.of(new ItemStack(Items.LIGHTNING_ROD)),
                                        List.of(),
                                        collector,
                                        null,
                                        hv,
                                        1L,
                                        "⚡",
                                        0xFF66CCFF,
                                        List.of(
                                                        hv.getDisplayName().copy().withStyle(ChatFormatting.AQUA),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ae2lt_lightning.desc1")
                                                                        .withStyle(ChatFormatting.GRAY),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ae2lt_lightning.desc2")
                                                                        .withStyle(ChatFormatting.YELLOW))));
                }
                if (ehv != null) {
                        list.add(new Entry(
                                        id("ae2lt_lightning_ehv"),
                                        List.of(new ItemStack(Items.LIGHTNING_ROD)),
                                        List.of(),
                                        collector,
                                        null,
                                        ehv,
                                        1L,
                                        "⚡⚡",
                                        0xFF9E7BFF,
                                        List.of(
                                                        ehv.getDisplayName().copy()
                                                                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ae2lt_lightning.desc1")
                                                                        .withStyle(ChatFormatting.GRAY),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ae2lt_lightning.desc2")
                                                                        .withStyle(ChatFormatting.YELLOW))));
                }
                if (ModList.get().isLoaded("touhou_little_maid")) {
                        AEKey maidPower = reflectStaticAeKey("com.moakiee.ae2lt.packaged.resource.MaidPowerKey",
                                        "INSTANCE");
                        if (maidPower != null) {
                                list.add(new Entry(
                                                id("ae2ltpp_maid_power"),
                                                List.of(new ItemStack(Items.AMETHYST_SHARD)),
                                                List.of(),
                                                new ItemStack(Items.EXPERIENCE_BOTTLE),
                                                null,
                                                maidPower,
                                                1L,
                                                "P",
                                                0xFFFF88B8,
                                                List.of(
                                                                maidPower.getDisplayName().copy()
                                                                                .withStyle(ChatFormatting.LIGHT_PURPLE),
                                                                Component.translatable(
                                                                                "gui.sakuramemorial.jei.annihilation.ae2ltpp_maid.desc1")
                                                                                .withStyle(ChatFormatting.GRAY))));
                        }
                }
        }

        private static void collectDataEnergisticsKeyEntries(List<Entry> list) {
                if (!ModList.get().isLoaded("data_energistics"))
                        return;
                ItemStack deFallback = itemStackOrFallback("data_energistics:data_extractor",
                                itemStackOrFallback("data_energistics:data_cell_infinity",
                                                new ItemStack(Items.REDSTONE_BLOCK)));
                ItemStack deExtractor = itemStackOrFallback("data_energistics:data_extractor", deFallback);
                ItemStack deSanctum = itemStackOrFallback("data_energistics:data_sanctum", deFallback);
                ItemStack deRadix = itemStackOrFallback("data_energistics:radix_containment_sphere", deFallback);
                ItemStack deVacuum = itemStackOrFallback("data_energistics:me_vacuum", deFallback);
                ItemStack deFork = itemStackOrFallback("data_energistics:amethyst_tuning_fork", deFallback);
                ItemStack deObservatory = itemStackOrFallback("data_energistics:astronomical_observatory", deFallback);
                ItemStack deMirror = itemStackOrFallback("data_energistics:astronomical_mirror", deObservatory);

                record CoreDeKey(String className, String idSuffix, String tag, int color, String tipKey, ItemStack env,
                                ItemStack tool) {
                }
                List<CoreDeKey> coreKeys = List.of(
                                new CoreDeKey("com.fish_dan_.data_energistics.integration.ae.ae2.key.DataFlowKey",
                                                "de_data_flow", "gui.sakuramemorial.jei.annihilation.tag.data", 0xFF4DE2FF, "de_data_flow", deSanctum,
                                                deExtractor),
                                new CoreDeKey("com.fish_dan_.data_energistics.integration.ae.ae2.key.DataKey",
                                                "de_binary", "01", 0xFF66FFAA, "de_binary", deRadix, deVacuum),
                                new CoreDeKey("com.fish_dan_.data_energistics.integration.ae.ae2.key.EchoKey",
                                                "de_echo", "gui.sakuramemorial.jei.annihilation.tag.echo", 0xFF33B5C8, "de_echo",
                                                new ItemStack(Items.SCULK_SHRIEKER), deFork),
                                new CoreDeKey("com.fish_dan_.data_energistics.integration.ae.ae2.key.StellarFluxKey",
                                                "de_stellar_flux", "gui.sakuramemorial.jei.annihilation.tag.star", 0xFFFFD866, "de_stellar_flux", deMirror,
                                                deObservatory),
                                new CoreDeKey("com.fish_dan_.data_energistics.integration.ae.ae2.key.BloodKey",
                                                "de_blood", "gui.sakuramemorial.jei.annihilation.tag.bio", 0xFFFF5566, "de_blood",
                                                new ItemStack(Items.IRON_SWORD), deExtractor),
                                new CoreDeKey("com.fish_dan_.data_energistics.integration.ae.ae2.key.ExperienceKey",
                                                "de_experience", "gui.sakuramemorial.jei.annihilation.tag.xp", 0xFF88FF55, "de_experience",
                                                new ItemStack(Items.EXPERIENCE_BOTTLE), deExtractor));

                for (CoreDeKey spec : coreKeys) {
                        AEKey key = reflectStaticMethodAeKey(spec.className(), "of");
                        if (key == null)
                                continue;
                        list.add(new Entry(
                                        id(spec.idSuffix()),
                                        List.of(spec.env()),
                                        List.of(),
                                        spec.tool(),
                                        null,
                                        key,
                                        1L,
                                        spec.tag(),
                                        spec.color(),
                                        List.of(
                                                        key.getDisplayName().copy().withStyle(ChatFormatting.AQUA),
                                                        Component.translatable("gui.sakuramemorial.jei.annihilation."
                                                                        + spec.tipKey() + ".desc1")
                                                                        .withStyle(ChatFormatting.GRAY),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.de_common.desc2")
                                                                        .withStyle(ChatFormatting.YELLOW))));
                }
        }

        private static void collectAe2GvtKeyEntries(List<Entry> list) {
                if (!ModList.get().isLoaded("ae2_gvt"))
                        return;
                ItemStack gvtIcon = itemStackOrFallback("ae2_gvt:gravity_processing_factory",
                                itemStackOrFallback("ae2_gvt:antigravity_crystal",
                                                new ItemStack(AEParts.ANNIHILATION_PLANE)));
                ItemStack gvtCollector = itemStackOrFallback("ae2_gvt:graviton_collector", gvtIcon);
                ItemStack blackHole = itemStackOrFallback("ae2_gvt:black_hole", gvtIcon);
                ItemStack whiteHole = itemStackOrFallback("ae2_gvt:white_hole", gvtIcon);

                AEKey graviton = reflectStaticAeKey("com.lumina.ae2_gvt.graviton.GravitonKey", "GRAVITON");
                if (graviton != null) {
                        list.add(new Entry(
                                        id("ae2gvt_graviton"),
                                        List.of(blackHole),
                                        List.of(),
                                        gvtCollector,
                                        null,
                                        graviton,
                                        1L,
                                        "G+",
                                        0xFF9C7BFF,
                                        List.of(
                                                        graviton.getDisplayName().copy()
                                                                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ae2gvt_graviton.desc1")
                                                                        .withStyle(ChatFormatting.GRAY),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ae2gvt_graviton.desc2")
                                                                        .withStyle(ChatFormatting.YELLOW))));
                }
                AEKey antigraviton = reflectStaticAeKey("com.lumina.ae2_gvt.graviton.GravitonKey", "ANTIGRAVITON");
                if (antigraviton != null) {
                        list.add(new Entry(
                                        id("ae2gvt_antigraviton"),
                                        List.of(whiteHole),
                                        List.of(),
                                        gvtCollector,
                                        null,
                                        antigraviton,
                                        1L,
                                        "G-",
                                        0xFFD488FF,
                                        List.of(
                                                        antigraviton.getDisplayName().copy()
                                                                        .withStyle(ChatFormatting.LIGHT_PURPLE),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ae2gvt_antigraviton.desc1")
                                                                        .withStyle(ChatFormatting.GRAY),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ae2gvt_graviton.desc2")
                                                                        .withStyle(ChatFormatting.YELLOW))));
                }
                AEKey gvtFe = reflectStaticAeKey("com.lumina.ae2_gvt.storage.FeKey", "INSTANCE");
                if (gvtFe == null) {
                        gvtFe = reflectStaticMethodAeKey("com.lumina.ae2_gvt.storage.FeKey", "of");
                }
                if (gvtFe != null) {
                        list.add(new Entry(
                                        id("ae2gvt_fe"),
                                        List.of(gvtIcon),
                                        List.of(),
                                        new ItemStack(Items.REDSTONE_BLOCK),
                                        null,
                                        gvtFe,
                                        1000L,
                                        "FE",
                                        0xFFFF7766,
                                        List.of(
                                                        gvtFe.getDisplayName().copy().withStyle(ChatFormatting.RED),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.ae2gvt_fe.desc1")
                                                                        .withStyle(ChatFormatting.GRAY))));
                }
        }

        private static void collectOmnisequenceKeyEntries(List<Entry> list) {
                AEKey starSignal = reflectStaticAeKey("com.atir.molecularmanipulator.ae2.StarSignalKey", "INSTANCE");
                if (starSignal == null)
                        return;
                ItemStack mainframe = itemStackOrFallback("molecularmanipulator:star_sea_calculation_mainframe",
                                itemStackOrFallback("molecularmanipulator:star_signal_storage_cell",
                                                new ItemStack(Items.NETHER_STAR)));
                ItemStack disk = itemStackOrFallback("molecularmanipulator:star_signal_storage_cell",
                                itemStackOrFallback("molecularmanipulator:creative_star_signal_disk", mainframe));
                list.add(new Entry(
                                id("omni_star_signal"),
                                List.of(mainframe),
                                List.of(),
                                disk,
                                null,
                                starSignal,
                                1L,
                                "✦",
                                0xFFFFB86C,
                                List.of(
                                                starSignal.getDisplayName().copy().withStyle(ChatFormatting.GOLD),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.omni_star_signal.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.omni_star_signal.desc2")
                                                                .withStyle(ChatFormatting.YELLOW),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.env_card_hint")
                                                                .withStyle(ChatFormatting.GREEN))));
        }

        private static void collectAe2TsKeyEntries(List<Entry> list) {
                AEKey timeKey = reflectStaticAeKey("org.ae2ts.ae2ts.substance.TimeKey", "INSTANCE");
                if (timeKey == null)
                        return;
                ItemStack timeIcon = itemStackOrFallback("ae2ts:creative_time_cell", new ItemStack(Items.CLOCK));
                list.add(new Entry(
                                id("ae2ts_time"),
                                List.of(new ItemStack(Items.CLOCK)),
                                List.of(),
                                timeIcon,
                                null,
                                timeKey,
                                1000L,
                                "gui.sakuramemorial.jei.annihilation.tag.time",
                                0xFF77F2C2,
                                List.of(
                                                timeKey.getDisplayName().copy().withStyle(ChatFormatting.AQUA),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.ae2ts_time.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.ae2ts_time.desc2")
                                                                .withStyle(ChatFormatting.YELLOW))));
        }

        private static void collectAppFluxKeyEntries(List<Entry> list) {
                if (!ModList.get().isLoaded("appflux"))
                        return;
                try {
                        Class<?> energyTypeCls = Class
                                        .forName("com.glodblock.github.appflux.common.me.key.type.EnergyType");
                        Object feType = energyTypeCls.getField("FE").get(null);
                        Class<?> fluxKeyCls = Class.forName("com.glodblock.github.appflux.common.me.key.FluxKey");
                        Method ofMethod = fluxKeyCls.getMethod("of", energyTypeCls);
                        Object keyObj = ofMethod.invoke(null, feType);
                        if (!(keyObj instanceof AEKey fluxKey))
                                return;

                        ItemStack card = itemStackOrFallback("appflux:induction_card",
                                        itemStackOrFallback("appflux:fe_1k_cell", new ItemStack(Items.REDSTONE)));
                        list.add(new Entry(
                                        id("appflux_fe"),
                                        List.of(card),
                                        List.of(),
                                        itemStackOrFallback("appflux:flux_accessor", card),
                                        null,
                                        fluxKey,
                                        1000L,
                                        "FE",
                                        0xFFFF6655,
                                        List.of(
                                                        fluxKey.getDisplayName().copy().withStyle(ChatFormatting.RED),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.appflux_fe.desc1")
                                                                        .withStyle(ChatFormatting.GRAY),
                                                        Component.translatable(
                                                                        "gui.sakuramemorial.jei.annihilation.appflux_fe.desc2")
                                                                        .withStyle(ChatFormatting.YELLOW))));
                } catch (Throwable ignored) {
                }
        }

        private static void collectResearchNotePigmeeEntry(List<Entry> list) {
                // Resolve Research Note & Hyperdimensional Pigmee from pigmeecraft (newer) or
                // ae2lt (older)
                ItemStack note = itemStackOrEmpty("pigmeecraft:research_note");
                if (note.isEmpty()) {
                        note = itemStackOrEmpty("ae2lt:research_note");
                }
                ItemStack pigmee = itemStackOrEmpty("pigmeecraft:hyperdimensional_pigmee_fumo");
                if (pigmee.isEmpty()) {
                        pigmee = itemStackOrEmpty("ae2lt:hyperdimensional_pigmee_fumo");
                }
                if (note.isEmpty() || pigmee.isEmpty())
                        return;

                ItemStack tool = itemStackOrFallback("ae2lt:mysterious_cell", note);
                list.add(new Entry(
                                id("research_note_hyperdimensional_pigmee"),
                                List.of(note),
                                List.of(),
                                tool,
                                pigmee,
                                null,
                                1L,
                                "gui.sakuramemorial.jei.annihilation.tag.note",
                                0xFFFF98E0,
                                List.of(
                                                pigmee.getHoverName().copy().withStyle(ChatFormatting.LIGHT_PURPLE),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.pigmee_note.desc1")
                                                                .withStyle(ChatFormatting.GRAY),
                                                Component.translatable(
                                                                "gui.sakuramemorial.jei.annihilation.pigmee_note.desc2")
                                                                .withStyle(ChatFormatting.YELLOW))));
        }

        private static ItemStack itemStackOrEmpty(String itemId) {
                ResourceLocation rl = ResourceLocation.tryParse(itemId);
                if (rl == null || !BuiltInRegistries.ITEM.containsKey(rl))
                        return ItemStack.EMPTY;
                Item item = BuiltInRegistries.ITEM.get(rl);
                return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
        }

        private static ItemStack itemStackOrFallback(String itemId, ItemStack fallback) {
                ItemStack st = itemStackOrEmpty(itemId);
                return st.isEmpty() ? fallback : st;
        }

        private static @Nullable AEKey reflectStaticAeKey(String className, String fieldName) {
                try {
                        Object val = Class.forName(className).getField(fieldName).get(null);
                        return val instanceof AEKey k ? k : null;
                } catch (Throwable ignored) {
                        return null;
                }
        }

        private static @Nullable AEKey reflectStaticMethodAeKey(String className, String methodName) {
                try {
                        Object val = Class.forName(className).getMethod(methodName).invoke(null);
                        return val instanceof AEKey k ? k : null;
                } catch (Throwable ignored) {
                        return null;
                }
        }

        private static List<Component> withNonAirModeHint(boolean nonAirPlaneEnabled, List<Component> base) {
                if (nonAirPlaneEnabled) {
                        return base;
                }
                List<Component> out = new ArrayList<>(base.size() + 1);
                out.addAll(base);
                out.add(Component.translatable("gui.sakuramemorial.jei.annihilation.starbreaker_only_hint")
                                .withStyle(ChatFormatting.GOLD));
                return List.copyOf(out);
        }

        private static ResourceLocation id(String name) {
                return ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "annihilation_harvest/" + name);
        }

        @Override
        public RecipeType<Entry> getRecipeType() {
                return RECIPE_TYPE;
        }

        @Override
        public Component getTitle() {
                return Component.translatable("gui.sakuramemorial.jei.annihilation_harvest");
        }

        @Override
        public IDrawable getIcon() {
                return icon;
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
        public ResourceLocation getRegistryName(Entry recipe) {
                return recipe.id();
        }

        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, Entry recipe, IFocusGroup focuses) {
                // Left condition/source slot
                if (!recipe.envItems().isEmpty() || !recipe.envFluids().isEmpty()) {
                        var envSlot = builder.addSlot(RecipeIngredientRole.CATALYST, ENV_SLOT_X, ENV_SLOT_Y);
                        if (!recipe.envItems().isEmpty()) {
                                envSlot.addIngredients(VanillaTypes.ITEM_STACK, recipe.envItems());
                        }
                        if (!recipe.envFluids().isEmpty()) {
                                envSlot.addIngredients(NeoForgeTypes.FLUID_STACK, recipe.envFluids())
                                                .setFluidRenderer(1000, false, 16, 16);
                        }
                }

                // Catalyst / plane / tool icon slot
                if (!recipe.toolIcon().isEmpty()) {
                        builder.addSlot(RecipeIngredientRole.CATALYST, TOOL_SLOT_X, TOOL_SLOT_Y)
                                        .addItemStack(recipe.toolIcon());
                }

                // Output slot (supports pressing R on every item, fluid, SakuraMemorialKey, or
                // external AEKey!)
                if (recipe.outputItem() != null && !recipe.outputItem().isEmpty()) {
                        builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_SLOT_X, OUT_SLOT_Y)
                                        .addItemStack(recipe.outputItem());
                } else if (recipe.outputKey() != null) {
                        AEKey key = recipe.outputKey();
                        if (key instanceof SakuraMemorialKey smKey) {
                                builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_SLOT_X, OUT_SLOT_Y)
                                                .addIngredient(SakuraMemorialKeyJeiIngredients.TYPE,
                                                                SakuraMemorialKeyJeiIngredients.SakuraMemorialKeyStack
                                                                                .of(smKey, recipe.outputAmount()));
                        } else if (key instanceof AEItemKey itemKey) {
                                builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_SLOT_X, OUT_SLOT_Y)
                                                .addItemStack(itemKey.toStack((int) Math.max(1L,
                                                                Math.min(64L, recipe.outputAmount()))));
                        } else if (key instanceof AEFluidKey fluidKey) {
                                builder.addSlot(RecipeIngredientRole.OUTPUT, OUT_SLOT_X, OUT_SLOT_Y)
                                                .addIngredient(NeoForgeTypes.FLUID_STACK,
                                                                new FluidStack(fluidKey.getFluid(), (int) Math.max(1L,
                                                                                Math.min(Integer.MAX_VALUE, recipe
                                                                                                .outputAmount()))))
                                                .setFluidRenderer(1000, false, 16, 16);
                        } else {
                                SakuraMemorialKeyJeiIngredients.tryAddExternalGenericKeySlot(
                                                builder, RecipeIngredientRole.OUTPUT, OUT_SLOT_X, OUT_SLOT_Y,
                                                new GenericStack(key, Math.max(1L, recipe.outputAmount())));
                        }
                }
        }

        @Override
        public void draw(Entry recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics g, double mouseX, double mouseY) {
                // Sleek dark pastel frame
                g.fill(0, 0, WIDTH, HEIGHT, 0xFF3E3354);
                g.fillGradient(1, 1, WIDTH - 1, HEIGHT - 1, 0xFF211B30, 0xFF171324);

                // Slot recesses
                drawSlotBox(g, ENV_SLOT_X - 1, ENV_SLOT_Y - 1, 0xFF5D4E7A);
                drawSlotBox(g, TOOL_SLOT_X - 1, TOOL_SLOT_Y - 1, 0xFF5D4E7A);
                drawSlotBox(g, OUT_SLOT_X - 1, OUT_SLOT_Y - 1, recipe.accentColor());

                // Minimalist center arrow + tiny badge
                int arrowY = HEIGHT / 2;
                g.fill(56, arrowY, 136, arrowY + 1, recipe.accentColor());
                g.fill(133, arrowY - 2, 135, arrowY + 3, recipe.accentColor());
                g.fill(135, arrowY - 1, 137, arrowY + 2, recipe.accentColor());

                Font font = Minecraft.getInstance().font;
                if (!recipe.shortTag().isEmpty()) {
                        String tagText = recipe.shortTag().startsWith("gui.sakuramemorial.")
                                        ? Component.translatable(recipe.shortTag()).getString()
                                        : recipe.shortTag();
                        int tw = font.width(tagText);
                        int cx = 96 - tw / 2;
                        g.drawString(font, tagText, cx, arrowY - 10, recipe.accentColor(), true);
                }
        }

        private static void drawSlotBox(GuiGraphics g, int x, int y, int border) {
                g.fill(x, y, x + 18, y + 18, border);
                g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF120E1D);
        }

        @Override
        public void getTooltip(ITooltipBuilder tooltip, Entry recipe, IRecipeSlotsView recipeSlotsView, double mouseX,
                        double mouseY) {
                if (mouseX >= 50 && mouseX <= 144 && mouseY >= 2 && mouseY <= HEIGHT - 2) {
                        tooltip.addAll(recipe.detailedTooltip());
                }
        }
}
