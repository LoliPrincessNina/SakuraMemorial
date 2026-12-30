package com.sakurarina.sakuramemorial.item.cell;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.core.definitions.AEItems;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.compat.mekanism.MnemosyneChemicalHelper;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.fluid.ModFluids;
import com.sakurarina.sakuramemorial.item.ModItems;
import com.sakurarina.sakuramemorial.item.SakuraNameStyle;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Catalog of every Infinite Storage Cell in AE2: Sakura Memorial, strictly grouped and ordered
 * by theme &amp; progression tier.
 * <p>
 * Rules:
 * <ul>
 *   <li>Every built-in cell provides exactly 1 resource EXCEPT {@link #DYES} (16 vanilla dyes) and
 *       {@link #CONCRETE} (16 vanilla concretes), which are always 2 standalone multi-entry cells.</li>
 *   <li>{@link #CUSTOM} reads arbitrary mixed items/fluids/chemicals/AEKeys from
 *       {@link com.sakurarina.sakuramemorial.item.ModDataComponents#CUSTOM_INFINITE_SPEC} (KubeJS / datapack).</li>
 *   <li>{@link ThemeGroup#CHEMICALS} cells are soft-dependency registered only when both
 *       {@code mekanism} and {@code appmek} are loaded.</li>
 * </ul>
 */
public enum SakuraInfiniteCellType {

    // 1. Basic Fluids (4)
    WATER("infinite_cell_water", ThemeGroup.FLUIDS, 0x2E9BFF, false, SakuraNameStyle.STORAGE_16K,
            () -> singleFluid(Fluids.WATER)),
    LAVA("infinite_cell_lava", ThemeGroup.FLUIDS, 0xFF5A1F, false, SakuraNameStyle.FLUID_MAGMA,
            () -> singleFluid(Fluids.LAVA)),
    MILK("infinite_cell_milk", ThemeGroup.FLUIDS, 0xF2F7FF, false, SakuraNameStyle.STORAGE_1K,
            () -> singleFluid(NeoForgeMod.MILK.get())),
    POWDER_SNOW("infinite_cell_powder_snow", ThemeGroup.FLUIDS, 0xD6F4FF, false, SakuraNameStyle.FLUID_POWDER_SNOW,
            () -> singleFluid(ModFluids.POWDER_SNOW.source().get())),

    // 2. Basic Terrain (non-stone, 5)
    GRAVEL("infinite_cell_gravel", ThemeGroup.TERRAIN, 0x94908E, false, SakuraNameStyle.STORAGE_1K,
            () -> singleItem(Items.GRAVEL)),
    DIRT("infinite_cell_dirt", ThemeGroup.TERRAIN, 0x9E6D44, false, SakuraNameStyle.STORAGE_1K,
            () -> singleItem(Items.DIRT)),
    SAND("infinite_cell_sand", ThemeGroup.TERRAIN, 0xEAD99A, false, SakuraNameStyle.STORAGE_1K,
            () -> singleItem(Items.SAND)),
    CLAY_BALL("infinite_cell_clay_ball", ThemeGroup.TERRAIN, 0xA3AEC4, false, SakuraNameStyle.STORAGE_4K,
            () -> singleItem(Items.CLAY_BALL)),
    MUD("infinite_cell_mud", ThemeGroup.TERRAIN, 0x544A52, false, SakuraNameStyle.STORAGE_4K,
            () -> singleItem(Items.MUD)),

    // 3. Basic Stone (all stone types excluding gravel, 11)
    COBBLESTONE("infinite_cell_cobblestone", ThemeGroup.STONE, 0x8A8E96, false, SakuraNameStyle.STORAGE_1K,
            () -> singleItem(Items.COBBLESTONE)),
    COBBLED_DEEPSLATE("infinite_cell_cobbled_deepslate", ThemeGroup.STONE, 0x525766, false, SakuraNameStyle.STORAGE_4K,
            () -> singleItem(Items.COBBLED_DEEPSLATE)),
    ANDESITE("infinite_cell_andesite", ThemeGroup.STONE, 0x92969C, false, SakuraNameStyle.STORAGE_4K,
            () -> singleItem(Items.ANDESITE)),
    DIORITE("infinite_cell_diorite", ThemeGroup.STONE, 0xDCDFE6, false, SakuraNameStyle.STORAGE_4K,
            () -> singleItem(Items.DIORITE)),
    GRANITE("infinite_cell_granite", ThemeGroup.STONE, 0xBE7760, false, SakuraNameStyle.STORAGE_4K,
            () -> singleItem(Items.GRANITE)),
    TUFF("infinite_cell_tuff", ThemeGroup.STONE, 0x72786D, false, SakuraNameStyle.STORAGE_4K,
            () -> singleItem(Items.TUFF)),
    CALCITE("infinite_cell_calcite", ThemeGroup.STONE, 0xEAECE4, false, SakuraNameStyle.STORAGE_16K,
            () -> singleItem(Items.CALCITE)),
    NETHERRACK("infinite_cell_netherrack", ThemeGroup.STONE, 0x9E3E3E, false, SakuraNameStyle.STORAGE_16K,
            () -> singleItem(Items.NETHERRACK)),
    BLACKSTONE("infinite_cell_blackstone", ThemeGroup.STONE, 0x3D374A, false, SakuraNameStyle.STORAGE_16K,
            () -> singleItem(Items.BLACKSTONE)),
    OBSIDIAN("infinite_cell_obsidian", ThemeGroup.STONE, 0x4E2B80, false, SakuraNameStyle.STORAGE_64K,
            () -> singleItem(Items.OBSIDIAN)),
    END_STONE("infinite_cell_end_stone", ThemeGroup.STONE, 0xE6E4A6, false, SakuraNameStyle.STORAGE_64K,
            () -> singleItem(Items.END_STONE)),

    // 4. Basic Frost (3)
    ICE("infinite_cell_ice", ThemeGroup.FROST, 0x82CCFF, false, SakuraNameStyle.STORAGE_16K,
            () -> singleItem(Items.ICE)),
    SNOWBALL("infinite_cell_snowball", ThemeGroup.FROST, 0xEEF9FF, false, SakuraNameStyle.STORAGE_4K,
            () -> singleItem(Items.SNOWBALL)),
    GLACIAL_AETHER("infinite_cell_glacial_aether", ThemeGroup.FROST, 0x5CEEFF, false, SakuraNameStyle.GLACIAL,
            () -> singleFluid(ModFluids.GLACIAL_AETHER.source().get())),
    LIQUID_MEMORY("infinite_cell_liquid_memory", ThemeGroup.FROST, 0xDF88FF, false, SakuraNameStyle.SAKURA_MEMORIAL,
            () -> singleFluid(ModFluids.LIQUID_MEMORY.source().get())),

    // 5. Basic Dyes & Concretes (2 standalone 16-entry cells)
    DYES("infinite_cell_dyes", ThemeGroup.DYE, 0xFF66B8, false, SakuraNameStyle.SAKURA,
            SakuraInfiniteCellType::allVanillaDyes),
    CONCRETE("infinite_cell_concrete", ThemeGroup.DYE, 0x52D6FF, false, SakuraNameStyle.STORAGE_64K,
            SakuraInfiniteCellType::allVanillaConcretes),

    // 6. Sakura Series (4)
    CHERRY_LOG("infinite_cell_cherry_log", ThemeGroup.SAKURA, 0x7A4252, false, SakuraNameStyle.SAKURA,
            () -> singleItem(Items.CHERRY_LOG)),
    CHERRY_LEAVES("infinite_cell_cherry_leaves", ThemeGroup.SAKURA, 0xFFA6CE, false, SakuraNameStyle.SAKURA,
            () -> singleItem(Items.CHERRY_LEAVES)),
    CHERRY_SAPLING("infinite_cell_cherry_sapling", ThemeGroup.SAKURA, 0xFF7EB8, false, SakuraNameStyle.SAKURA,
            () -> singleItem(Items.CHERRY_SAPLING)),
    PINK_PETALS("infinite_cell_pink_petals", ThemeGroup.SAKURA, 0xFFC4E2, false, SakuraNameStyle.SAKURA_DYE,
            () -> singleItem(Items.PINK_PETALS)),

    // 7. Basic AE2 Materials (4)
    SKY_STONE_DUST("infinite_cell_sky_stone_dust", ThemeGroup.AE2, 0x4E5B6E, false, SakuraNameStyle.STORAGE_64K,
            () -> singleItem(AEItems.SKY_DUST.asItem())),
    MATTER_BALL("infinite_cell_matter_ball", ThemeGroup.AE2, 0xA8BCFF, false, SakuraNameStyle.STORAGE_256K,
            () -> singleItem(AEItems.MATTER_BALL.asItem())),
    SINGULARITY("infinite_cell_singularity", ThemeGroup.AE2, 0x8F52FF, false, SakuraNameStyle.STORAGE_1M,
            () -> singleItem(AEItems.SINGULARITY.asItem())),
    BLANK_PATTERN("infinite_cell_blank_pattern", ThemeGroup.AE2, 0x78C8FF, false, SakuraNameStyle.STORAGE_256K,
            () -> singleItem(AEItems.BLANK_PATTERN.asItem())),

    // 8a. Multiblock Byproduct Monument Keys (4, ordered to match SakuraAspect)
    SAKURA_MEMORIAL("infinite_cell_sakura_memorial", ThemeGroup.MONUMENT, 0xFF8CC8, false, SakuraNameStyle.FATHOMLESS,
            () -> List.of(SakuraMemorialKey.SAKURA_MEMORIAL)),
    VOLTAIC_SURGE("infinite_cell_voltaic_surge", ThemeGroup.MONUMENT, 0x55E6FF, false, SakuraNameStyle.FATHOMLESS,
            () -> List.of(SakuraMemorialKey.VOLTAIC_SURGE)),
    COSMIC_REVERIE("infinite_cell_cosmic_reverie", ThemeGroup.MONUMENT, 0xA982FF, false, SakuraNameStyle.FATHOMLESS,
            () -> List.of(SakuraMemorialKey.COSMIC_REVERIE)),
    MORTAL_DEVOTION("infinite_cell_mortal_devotion", ThemeGroup.MONUMENT, 0xFFD86B, false, SakuraNameStyle.FATHOMLESS,
            () -> List.of(SakuraMemorialKey.MORTAL_DEVOTION)),

    // 8b. Environmental Essences (8: Astral Dust + 7 base aspects in SakuraAspect registration order)
    ASTRAL_DUST("infinite_cell_astral_dust", ThemeGroup.ESSENCE, 0xFFE055, false, SakuraNameStyle.ASTRAL,
            () -> singleItem(ModItems.ASTRAL_DUST.get())),
    CHRONO_ECHO("infinite_cell_chrono_echo", ThemeGroup.ESSENCE, 0x55D4FF, false, SakuraNameStyle.STARDUST_SHARD,
            () -> List.of(SakuraMemorialKey.CHRONO_ECHO)),
    ETHEREAL_HAZE("infinite_cell_ethereal_haze", ThemeGroup.ESSENCE, 0xC6D8FF, false, SakuraNameStyle.MNEMOSYNE_UNIT,
            () -> List.of(SakuraMemorialKey.ETHEREAL_HAZE)),
    WEEPING_RIME("infinite_cell_weeping_rime", ThemeGroup.ESSENCE, 0x6EE0FF, false, SakuraNameStyle.GLACIAL,
            () -> List.of(SakuraMemorialKey.WEEPING_RIME)),
    ABYSSAL_DREAD("infinite_cell_abyssal_dread", ThemeGroup.ESSENCE, 0x7A42D9, false, SakuraNameStyle.SAKURA_MEMORIAL,
            () -> List.of(SakuraMemorialKey.ABYSSAL_DREAD)),
    VITALITY_PRIMA("infinite_cell_vitality_prima", ThemeGroup.ESSENCE, 0x62F08C, false, SakuraNameStyle.STORAGE_4K,
            () -> List.of(SakuraMemorialKey.VITALITY_PRIMA)),
    BLIGHT_ICHOR("infinite_cell_blight_ichor", ThemeGroup.ESSENCE, 0x9BE03B, false, SakuraNameStyle.FLUID_SLIME,
            () -> List.of(SakuraMemorialKey.BLIGHT_ICHOR)),
    RADIANT_GLEAM("infinite_cell_radiant_gleam", ThemeGroup.ESSENCE, 0xFFE866, false, SakuraNameStyle.ASTRAL,
            () -> List.of(SakuraMemorialKey.RADIANT_GLEAM)),

    // 9. Basic Chemicals (6: soft-dep Mekanism + AppMek; Brine is FLUID!)
    OXYGEN("infinite_cell_oxygen", ThemeGroup.CHEMICALS, 0x9AE0FF, true, SakuraNameStyle.STORAGE_256K,
            () -> singleChemical("mekanism:oxygen")),
    HYDROGEN("infinite_cell_hydrogen", ThemeGroup.CHEMICALS, 0xE6F6FF, true, SakuraNameStyle.STORAGE_256K,
            () -> singleChemical("mekanism:hydrogen")),
    CHLORINE("infinite_cell_chlorine", ThemeGroup.CHEMICALS, 0xC8F064, true, SakuraNameStyle.STORAGE_256K,
            () -> singleChemical("mekanism:chlorine")),
    STEAM("infinite_cell_steam", ThemeGroup.CHEMICALS, 0xD2DCE8, true, SakuraNameStyle.STORAGE_256K,
            () -> singleChemical("mekanism:steam")),
    BRINE("infinite_cell_brine", ThemeGroup.CHEMICALS, 0xE8C868, true, SakuraNameStyle.STORAGE_256K,
            () -> singleFluidById("mekanism:brine")),
    SODIUM("infinite_cell_sodium", ThemeGroup.CHEMICALS, 0xEDE5CF, true, SakuraNameStyle.STORAGE_1M,
            () -> singleChemical("mekanism:sodium")),

    // 10. KubeJS / DataComponent Custom Infinite Cell (supports arbitrary mixed entries!)
    CUSTOM("custom_infinite_cell", ThemeGroup.CUSTOM, CustomInfiniteSpec.DEFAULT_LED_COLOR, false, SakuraNameStyle.MNEMOSYNE_SPECIAL,
            List::of);

    public enum ThemeGroup {
        FLUIDS,
        TERRAIN,
        STONE,
        FROST,
        DYE,
        SAKURA,
        AE2,
        MONUMENT,
        ESSENCE,
        CHEMICALS,
        CUSTOM
    }

    private static final Map<ThemeGroup, List<SakuraInfiniteCellType>> BY_GROUP = new EnumMap<>(ThemeGroup.class);

    static {
        for (ThemeGroup g : ThemeGroup.values()) {
            BY_GROUP.put(g, new ArrayList<>());
        }
        for (SakuraInfiniteCellType t : values()) {
            BY_GROUP.get(t.group).add(t);
        }
        for (ThemeGroup g : ThemeGroup.values()) {
            BY_GROUP.put(g, List.copyOf(BY_GROUP.get(g)));
        }
    }

    private final String id;
    private final ThemeGroup group;
    private final int ledColor;
    private final boolean requiresChemicalMods;
    private final SakuraNameStyle nameStyle;
    private final Supplier<List<AEKey>> keySupplier;
    private volatile List<AEKey> cachedKeys;

    SakuraInfiniteCellType(
            String id,
            ThemeGroup group,
            int ledColor,
            boolean requiresChemicalMods,
            SakuraNameStyle nameStyle,
            Supplier<List<AEKey>> keySupplier
    ) {
        this.id = id;
        this.group = group;
        this.ledColor = ledColor;
        this.requiresChemicalMods = requiresChemicalMods;
        this.nameStyle = nameStyle;
        this.keySupplier = keySupplier;
    }

    public String getId() {
        return id;
    }

    public ThemeGroup getGroup() {
        return group;
    }

    public int getLedColor() {
        return ledColor;
    }

    public boolean requiresChemicalMods() {
        return requiresChemicalMods;
    }

    public boolean isAvailable() {
        return !requiresChemicalMods || MnemosyneChemicalHelper.isChemicalStorageAvailable();
    }

    public SakuraNameStyle getNameStyle() {
        return nameStyle;
    }

    public List<AEKey> resolveKeys() {
        if (this == CUSTOM) {
            return List.of();
        }
        List<AEKey> cached = cachedKeys;
        if (cached != null) {
            return cached;
        }
        List<AEKey> resolved = List.copyOf(keySupplier.get());
        if (!resolved.isEmpty()) {
            cachedKeys = resolved;
        }
        return resolved;
    }

    public static List<SakuraInfiniteCellType> forGroup(ThemeGroup group) {
        return BY_GROUP.getOrDefault(group, List.of());
    }

    public static List<AEKey> resolveGroupKeys(ThemeGroup group) {
        List<AEKey> out = new ArrayList<>();
        for (SakuraInfiniteCellType t : forGroup(group)) {
            if (t.isAvailable()) {
                out.addAll(t.resolveKeys());
            }
        }
        return List.copyOf(out);
    }

    // ==================== Key Resolvers ====================

    private static List<AEKey> singleItem(Item item) {
        if (item == null || item == Items.AIR) {
            return List.of();
        }
        AEItemKey k = AEItemKey.of(item);
        return k != null ? List.of(k) : List.of();
    }

    private static List<AEKey> singleFluid(Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) {
            return List.of();
        }
        AEFluidKey k = AEFluidKey.of(fluid);
        return k != null ? List.of(k) : List.of();
    }

    private static List<AEKey> singleFluidById(String idStr) {
        ResourceLocation id = ResourceLocation.tryParse(idStr);
        if (id == null || !BuiltInRegistries.FLUID.containsKey(id)) {
            return List.of();
        }
        return singleFluid(BuiltInRegistries.FLUID.get(id));
    }

    private static List<AEKey> singleChemical(String idStr) {
        ResourceLocation id = ResourceLocation.tryParse(idStr);
        if (id == null) {
            return List.of();
        }
        AEKey key = PhasorChemicalBridge.createAeKeyById(id);
        return key != null ? List.of(key) : List.of();
    }

    private static List<AEKey> allVanillaDyes() {
        Item[] dyes = {
                Items.WHITE_DYE, Items.ORANGE_DYE, Items.MAGENTA_DYE, Items.LIGHT_BLUE_DYE,
                Items.YELLOW_DYE, Items.LIME_DYE, Items.PINK_DYE, Items.GRAY_DYE,
                Items.LIGHT_GRAY_DYE, Items.CYAN_DYE, Items.PURPLE_DYE, Items.BLUE_DYE,
                Items.BROWN_DYE, Items.GREEN_DYE, Items.RED_DYE, Items.BLACK_DYE
        };
        List<AEKey> list = new ArrayList<>(dyes.length);
        for (Item dye : dyes) {
            list.add(AEItemKey.of(dye));
        }
        return list;
    }

    private static List<AEKey> allVanillaConcretes() {
        Item[] concretes = {
                Items.WHITE_CONCRETE, Items.ORANGE_CONCRETE, Items.MAGENTA_CONCRETE, Items.LIGHT_BLUE_CONCRETE,
                Items.YELLOW_CONCRETE, Items.LIME_CONCRETE, Items.PINK_CONCRETE, Items.GRAY_CONCRETE,
                Items.LIGHT_GRAY_CONCRETE, Items.CYAN_CONCRETE, Items.PURPLE_CONCRETE, Items.BLUE_CONCRETE,
                Items.BROWN_CONCRETE, Items.GREEN_CONCRETE, Items.RED_CONCRETE, Items.BLACK_CONCRETE
        };
        List<AEKey> list = new ArrayList<>(concretes.length);
        for (Item c : concretes) {
            list.add(AEItemKey.of(c));
        }
        return list;
    }
}
