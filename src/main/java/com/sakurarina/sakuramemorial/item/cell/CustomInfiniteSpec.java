package com.sakurarina.sakuramemorial.item.cell;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import com.sakurarina.sakuramemorial.ae2.key.SakuraAspect;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * DataComponent payload for KubeJS / datapack-configurable Infinite Storage Cells
 * ({@code sakuramemorial:custom_infinite_cell}) and Mnemosyne Custom Infinite Units
 * ({@code sakuramemorial:mnemosyne_athenaeum_infinite_custom}).
 * <p>
 * Supports mixing arbitrary AEKeys simultaneously in a single cell or unit:
 * <ul>
 *   <li>Items: {@code "item:minecraft:diamond"} or bare {@code "minecraft:diamond"}</li>
 *   <li>Fluids: {@code "fluid:minecraft:water"}, {@code "fluid:mekanism:brine"}</li>
 *   <li>Mekanism Chemicals (soft-dep): {@code "chemical:mekanism:oxygen"} or {@code "gas:mekanism:oxygen"}</li>
 *   <li>Sakura Memorial Aspects: {@code "sakura:weeping_rime"} / {@code "aspect:weeping_rime"} / {@code "memorial:sakuramemorial:weeping_rime"}</li>
 *   <li>AppliedFlux FE (soft-dep): {@code "fe"} or {@code "flux:fe"}</li>
 * </ul>
 */
public record CustomInfiniteSpec(
        List<String> entries,
        String customTitle,
        int ledColor
) {
    public static final int DEFAULT_LED_COLOR = 0xC494FF;
    public static final CustomInfiniteSpec EMPTY = new CustomInfiniteSpec(List.of(), "", -1);

    public static final Codec<CustomInfiniteSpec> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.STRING.listOf().optionalFieldOf("entries", List.of()).forGetter(CustomInfiniteSpec::entries),
            Codec.STRING.optionalFieldOf("title", "").forGetter(CustomInfiniteSpec::customTitle),
            Codec.INT.optionalFieldOf("color", -1).forGetter(CustomInfiniteSpec::ledColor)
    ).apply(inst, CustomInfiniteSpec::new));

    public static final StreamCodec<FriendlyByteBuf, CustomInfiniteSpec> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), CustomInfiniteSpec::entries,
            ByteBufCodecs.STRING_UTF8, CustomInfiniteSpec::customTitle,
            ByteBufCodecs.VAR_INT, CustomInfiniteSpec::ledColor,
            CustomInfiniteSpec::new
    );

    public CustomInfiniteSpec {
        entries = entries == null ? List.of() : List.copyOf(entries);
        customTitle = customTitle == null ? "" : customTitle;
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public int effectiveLedColor() {
        return ledColor >= 0 ? (ledColor & 0xFFFFFF) : DEFAULT_LED_COLOR;
    }

    public List<AEKey> resolveKeys() {
        return resolveEntries(entries);
    }

    /**
     * Resolves a mixed list of typed entry spec strings into deduplicated {@link AEKey}s.
     * Unknown IDs or unloaded soft-dependency mods are safely skipped without throwing.
     */
    public static List<AEKey> resolveEntries(@Nullable List<String> specs) {
        if (specs == null || specs.isEmpty()) {
            return List.of();
        }
        Set<AEKey> out = new LinkedHashSet<>();
        for (String raw : specs) {
            AEKey key = resolveSingleEntry(raw);
            if (key != null) {
                out.add(key);
            }
        }
        return out.isEmpty() ? List.of() : new ArrayList<>(out);
    }

    @Nullable
    public static AEKey resolveSingleEntry(@Nullable String raw) {
        if (raw == null) {
            return null;
        }
        String s = raw.trim();
        if (s.isEmpty()) {
            return null;
        }
        String lower = s.toLowerCase(Locale.ROOT);

        // AppliedFlux FE shorthand
        if (lower.equals("fe") || lower.equals("flux:fe") || lower.equals("energy:fe") || lower.equals("appflux:fe")) {
            return resolveAppFluxFeKey();
        }

        // Typed prefixes
        if (lower.startsWith("fluid:")) {
            return resolveFluidKey(s.substring("fluid:".length()).trim());
        }
        if (lower.startsWith("chemical:")) {
            return resolveChemicalKey(s.substring("chemical:".length()).trim());
        }
        if (lower.startsWith("gas:")) {
            return resolveChemicalKey(s.substring("gas:".length()).trim());
        }
        if (lower.startsWith("mekanism_chemical:")) {
            return resolveChemicalKey(s.substring("mekanism_chemical:".length()).trim());
        }
        if (lower.startsWith("sakura:")) {
            return resolveAspectKey(s.substring("sakura:".length()).trim());
        }
        if (lower.startsWith("aspect:")) {
            return resolveAspectKey(s.substring("aspect:".length()).trim());
        }
        if (lower.startsWith("memorial:")) {
            return resolveAspectKey(s.substring("memorial:".length()).trim());
        }
        if (lower.startsWith("item:")) {
            return resolveItemKey(s.substring("item:".length()).trim());
        }

        // Bare ResourceLocation: try item first, then SakuraAspect, then fluid
        AEKey item = resolveItemKey(s);
        if (item != null) {
            return item;
        }
        AEKey aspect = resolveAspectKey(s);
        if (aspect != null) {
            return aspect;
        }
        return resolveFluidKey(s);
    }

    @Nullable
    public static AEKey resolveItemKey(String idStr) {
        ResourceLocation id = ResourceLocation.tryParse(idStr);
        if (id == null || !BuiltInRegistries.ITEM.containsKey(id)) {
            return null;
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item == Items.AIR) {
            return null;
        }
        return AEItemKey.of(item);
    }

    @Nullable
    public static AEKey resolveFluidKey(String idStr) {
        ResourceLocation id = ResourceLocation.tryParse(idStr);
        if (id == null || !BuiltInRegistries.FLUID.containsKey(id)) {
            return null;
        }
        Fluid fluid = BuiltInRegistries.FLUID.get(id);
        if (fluid == Fluids.EMPTY) {
            return null;
        }
        return AEFluidKey.of(fluid);
    }

    @Nullable
    public static AEKey resolveChemicalKey(String idStr) {
        ResourceLocation id = ResourceLocation.tryParse(idStr);
        if (id == null) {
            return null;
        }
        return PhasorChemicalBridge.createAeKeyById(id);
    }

    @Nullable
    public static AEKey resolveAspectKey(String raw) {
        String clean = raw.trim().toLowerCase(Locale.ROOT);
        int colon = clean.indexOf(':');
        if (colon >= 0) {
            clean = clean.substring(colon + 1);
        }
        for (SakuraAspect aspect : SakuraAspect.values()) {
            if (aspect.getSerializedName().equals(clean) || aspect.name().toLowerCase(Locale.ROOT).equals(clean)) {
                return SakuraMemorialKey.of(aspect);
            }
        }
        return null;
    }

    @Nullable
    private static AEKey resolveAppFluxFeKey() {
        if (!ModList.get().isLoaded("appflux")) {
            return null;
        }
        try {
            Class<?> fluxKeyCls = Class.forName("com.glodblock.github.appflux.common.me.key.FluxKey");
            Class<?> energyTypeCls = Class.forName("com.glodblock.github.appflux.common.me.key.type.EnergyType");
            Object feEnum = energyTypeCls.getField("FE").get(null);
            Method ofMethod = fluxKeyCls.getMethod("of", energyTypeCls);
            Object key = ofMethod.invoke(null, feEnum);
            return key instanceof AEKey aeKey ? aeKey : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Parses an RGB hex string like {@code "#FF66CC"} or {@code "0xFF66CC"} into a 24-bit int, or {@code -1}. */
    public static int parseColor(@Nullable Object raw) {
        if (raw == null) {
            return -1;
        }
        if (raw instanceof Number n) {
            return n.intValue() & 0xFFFFFF;
        }
        String s = raw.toString().trim();
        if (s.isEmpty()) {
            return -1;
        }
        if (s.startsWith("#")) {
            s = s.substring(1);
        } else if (s.startsWith("0x") || s.startsWith("0X")) {
            s = s.substring(2);
        }
        try {
            return Integer.parseInt(s, 16) & 0xFFFFFF;
        } catch (NumberFormatException ignored) {
            return -1;
        }
    }
}
