package com.sakurarina.sakuramemorial.compat.kubejs;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.sakurarina.sakuramemorial.recipe.ChemicalStackSpec;
import com.mojang.serialization.Codec;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.kubejs.util.JsonUtils;
import dev.latvian.mods.kubejs.util.OpsContainer;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.type.TypeInfo;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * KubeJS 7.2 {@link RecipeComponent} for Mekanism-free {@link ChemicalStackSpec}.
 * <p>
 * Has zero compile-time or runtime class references to Mekanism, so scripts load safely
 * without {@link ClassNotFoundException} even when Mekanism is not installed.
 * <p>
 * Supported script inputs:
 * <ul>
 *   <li>{@link ChemicalStackSpec} instances (e.g. {@code SakuraKey.chemical('mekanism:hydrogen', 1000)})</li>
 *   <li>Native Mekanism {@code ChemicalStack} objects (extracted safely via reflection when Mekanism is loaded)</li>
 *   <li>String shorthands: {@code '1000x mekanism:hydrogen'}, {@code 'mekanism:oxygen'} (defaults to 1000 mB),
 *       or {@code '500x chemical:mekanism:chlorine'}</li>
 *   <li>JS / JSON objects: {@code { id: 'mekanism:hydrogen', amount: 1000 }} or
 *       {@code { chemical: 'mekanism:hydrogen', amount: 1000 }}</li>
 * </ul>
 */
public record ChemicalStackComponent(RecipeComponentType<?> type) implements RecipeComponent<ChemicalStackSpec> {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "chemical_stack");

    public static final RecipeComponentType<ChemicalStackSpec> TYPE =
            RecipeComponentType.unit(ID, ChemicalStackComponent::new);

    public static final TypeInfo TYPE_INFO = TypeInfo.of(ChemicalStackSpec.class);

    private static final Pattern COUNT_PREFIX = Pattern.compile("^(\\d+)\\s*[xX]\\s+(.+)$");

    @Override
    public Codec<ChemicalStackSpec> codec() {
        return ChemicalStackSpec.CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TYPE_INFO;
    }

    @Override
    public ChemicalStackSpec wrap(RecipeScriptContext cx, Object from) {
        return wrapObject(cx.cx(), from);
    }

    @Override
    public boolean isEmpty(ChemicalStackSpec value) {
        return value == null || value.isEmpty();
    }

    @Override
    public void buildUniqueId(UniqueIdBuilder builder, ChemicalStackSpec value) {
        if (value != null && !value.isEmpty()) {
            builder.append(value.chemicalId());
        }
    }

    @Override
    public String toString(OpsContainer ops, ChemicalStackSpec value) {
        return value == null ? "empty" : value.toString();
    }

    @Override
    public String toString() {
        return ID.toString();
    }

    // ==================== Parsing / Wrapping ====================

    public static ChemicalStackSpec wrapObject(@Nullable Context cx, @Nullable Object from) {
        if (from == null) {
            return ChemicalStackSpec.EMPTY;
        }
        if (from instanceof ChemicalStackSpec spec) {
            return spec;
        }
        // Support native Mekanism ChemicalStack objects via reflection (0 hard dep)
        ChemicalStackSpec extracted = PhasorChemicalBridge.extractChemicalSpec(from);
        if (extracted != null) {
            return extracted;
        }
        if (from instanceof CharSequence seq) {
            return parseString(seq.toString());
        }
        JsonElement json = from instanceof JsonElement je ? je : (cx != null ? JsonUtils.of(cx, from) : null);
        if (json != null && json.isJsonPrimitive() && json.getAsJsonPrimitive().isString()) {
            return parseString(json.getAsString());
        }
        if (json != null && json.isJsonObject()) {
            return parseJsonObject(json.getAsJsonObject());
        }
        throw new IllegalArgumentException("Unsupported chemical stack value: " + from + " (" + from.getClass().getName() + ")");
    }

    public static ChemicalStackSpec parseString(String raw) {
        if (raw == null || raw.isBlank()) {
            return ChemicalStackSpec.EMPTY;
        }
        String trimmed = raw.trim();
        long amount = 1000L;
        Matcher m = COUNT_PREFIX.matcher(trimmed);
        if (m.matches()) {
            amount = Long.parseLong(m.group(1));
            trimmed = m.group(2).trim();
            if (amount <= 0L) {
                throw new IllegalArgumentException("Chemical amount must be > 0: " + raw);
            }
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("chemical:")) {
            trimmed = trimmed.substring("chemical:".length()).trim();
        } else if (lower.startsWith("mek:")) {
            trimmed = trimmed.substring("mek:".length()).trim();
        }
        ResourceLocation id = ResourceLocation.tryParse(trimmed);
        if (id == null) {
            throw new IllegalArgumentException("Invalid chemical ResourceLocation '" + trimmed + "' in: " + raw);
        }
        return new ChemicalStackSpec(id, amount);
    }

    private static ChemicalStackSpec parseJsonObject(JsonObject obj) {
        String idStr = null;
        if (obj.has("id") && obj.get("id").isJsonPrimitive()) {
            idStr = obj.get("id").getAsString();
        } else if (obj.has("chemical") && obj.get("chemical").isJsonPrimitive()) {
            idStr = obj.get("chemical").getAsString();
        }
        if (idStr == null || idStr.isBlank()) {
            throw new IllegalArgumentException("Chemical object missing 'id' or 'chemical' field: " + obj);
        }
        long amount = 1000L;
        if (obj.has("amount") && obj.get("amount").isJsonPrimitive()) {
            amount = obj.get("amount").getAsLong();
        } else if (obj.has("#") && obj.get("#").isJsonPrimitive()) {
            amount = obj.get("#").getAsLong();
        }
        if (amount <= 0L) {
            throw new IllegalArgumentException("Chemical amount must be > 0: " + obj);
        }
        ResourceLocation id = ResourceLocation.tryParse(idStr.trim());
        if (id == null) {
            throw new IllegalArgumentException("Invalid chemical ResourceLocation '" + idStr + "' in: " + obj);
        }
        return new ChemicalStackSpec(id, amount);
    }
}
