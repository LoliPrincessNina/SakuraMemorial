package com.sakurarina.sakuramemorial.compat.kubejs;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.ae2.key.SakuraAspect;
import com.sakurarina.sakuramemorial.ae2.key.SakuraMemorialKey;
import com.sakurarina.sakuramemorial.compat.mekanism.PhasorChemicalBridge;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.latvian.mods.kubejs.recipe.RecipeScriptContext;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponent;
import dev.latvian.mods.kubejs.recipe.component.RecipeComponentType;
import dev.latvian.mods.kubejs.recipe.component.UniqueIdBuilder;
import dev.latvian.mods.kubejs.recipe.filter.RecipeMatchContext;
import dev.latvian.mods.kubejs.recipe.match.FluidMatch;
import dev.latvian.mods.kubejs.recipe.match.ItemMatch;
import dev.latvian.mods.kubejs.recipe.match.ReplacementMatchInfo;
import dev.latvian.mods.kubejs.util.JsonUtils;
import dev.latvian.mods.kubejs.util.OpsContainer;
import dev.latvian.mods.kubejs.util.RegistryAccessContainer;
import dev.latvian.mods.kubejs.util.RegistryOpsContainer;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.type.TypeInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * KubeJS 7.2 {@link RecipeComponent} for AE2 {@link GenericStack} ({@code generic_key_inputs} /
 * {@code generic_key_outputs}), serialized identically via {@link GenericStack#CODEC}.
 * <p>
 * Supported script inputs:
 * <ul>
 *   <li>Existing {@link GenericStack}, {@link ItemStack}, or {@link FluidStack} instances</li>
 *   <li>Native AE2 JSON objects with {@code "#t"} (supports any AE2 / addon {@link AEKey})</li>
 *   <li>Shorthand objects: {@code { aspect, amount }}, {@code { item, amount }}, {@code { fluid, amount }},
 *       {@code { chemical, amount }}, or {@code { id, amount }}</li>
 *   <li>String shorthands with optional {@code "<amount>x "} prefix:
 *       {@code '1000x sakuramemorial:sakura_memorial'}, {@code '500x memorial:chrono_echo'},
 *       {@code '1000x fluid:minecraft:water'}, {@code '4x item:minecraft:diamond'},
 *       {@code '1000x chemical:mekanism:hydrogen'}</li>
 * </ul>
 */
public record GenericKeyComponent(RecipeComponentType<?> type) implements RecipeComponent<GenericStack> {

    public static final ResourceLocation ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "generic_key");

    public static final RecipeComponentType<GenericStack> TYPE =
            RecipeComponentType.unit(ID, GenericKeyComponent::new);

    public static final TypeInfo TYPE_INFO = TypeInfo.of(GenericStack.class);

    private static final Pattern COUNT_PREFIX = Pattern.compile("^(\\d+)\\s*[xX]\\s+(.+)$");

    @Override
    public Codec<GenericStack> codec() {
        return GenericStack.CODEC;
    }

    @Override
    public TypeInfo typeInfo() {
        return TYPE_INFO;
    }

    @Override
    public GenericStack wrap(RecipeScriptContext cx, Object from) {
        return wrapObject(cx.cx(), cx.ops(), from);
    }

    @Override
    public boolean isEmpty(GenericStack value) {
        return value == null || value.what() == null || value.amount() <= 0L;
    }

    @Override
    public boolean matches(RecipeMatchContext cx, GenericStack value, ReplacementMatchInfo match) {
        if (isEmpty(value) || match == null || match.match() == null) {
            return false;
        }
        if (value.what() instanceof AEItemKey itemKey && match.match() instanceof ItemMatch itemMatch) {
            int count = (int) Math.min(Integer.MAX_VALUE, value.amount());
            return itemMatch.matches(cx, itemKey.toStack(count), match.exact());
        }
        if (value.what() instanceof AEFluidKey fluidKey && match.match() instanceof FluidMatch fluidMatch) {
            int amount = (int) Math.min(Integer.MAX_VALUE, value.amount());
            return fluidMatch.matches(cx, fluidKey.toStack(amount), match.exact());
        }
        return false;
    }

    @Override
    public void buildUniqueId(UniqueIdBuilder builder, GenericStack value) {
        if (!isEmpty(value)) {
            builder.append(value.what().getId());
        }
    }

    @Override
    public String toString(OpsContainer ops, GenericStack value) {
        if (isEmpty(value)) {
            return "empty";
        }
        return value.amount() + "x " + value.what().getId();
    }

    @Override
    public String toString() {
        return ID.toString();
    }

    // ==================== Parsing / Wrapping ====================

    public static GenericStack wrapFromContext(Context cx, Object from) {
        return wrapObject(cx, RegistryAccessContainer.of(cx), from);
    }

    public static GenericStack wrapObject(@Nullable Context cx, @Nullable RegistryOpsContainer ops, @Nullable Object from) {
        if (from == null) {
            throw new IllegalArgumentException("GenericStack cannot be null");
        }
        if (from instanceof GenericStack gs) {
            if (gs.amount() <= 0L) {
                throw new IllegalArgumentException("GenericStack amount must be > 0");
            }
            return gs;
        }
        if (from instanceof ItemStack itemStack) {
            if (itemStack.isEmpty()) {
                throw new IllegalArgumentException("Cannot convert empty ItemStack to GenericStack");
            }
            AEItemKey key = AEItemKey.of(itemStack);
            if (key == null) {
                throw new IllegalArgumentException("Failed to create AEItemKey for " + itemStack);
            }
            return new GenericStack(key, itemStack.getCount());
        }
        if (from instanceof FluidStack fluidStack) {
            if (fluidStack.isEmpty()) {
                throw new IllegalArgumentException("Cannot convert empty FluidStack to GenericStack");
            }
            return new GenericStack(AEFluidKey.of(fluidStack), fluidStack.getAmount());
        }
        // Native Mekanism ChemicalStack passed directly from scripts (via reflection, zero hard dep)
        var chemSpec = PhasorChemicalBridge.extractChemicalSpec(from);
        if (chemSpec != null && !chemSpec.isEmpty()) {
            return createChemicalGenericStack(chemSpec.chemicalId(), chemSpec.amount());
        }
        if (from instanceof CharSequence seq) {
            return parseString(seq.toString());
        }

        JsonElement json = from instanceof JsonElement je ? je : (cx != null ? JsonUtils.of(cx, from) : null);
        if (json != null && json.isJsonPrimitive() && json.getAsJsonPrimitive().isString()) {
            return parseString(json.getAsString());
        }
        if (json != null && json.isJsonObject()) {
            return parseJsonObject(ops, json.getAsJsonObject());
        }
        throw new IllegalArgumentException("Unsupported GenericStack value: " + from + " (" + from.getClass().getName() + ")");
    }

    public static GenericStack parseString(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("GenericStack string cannot be empty");
        }
        String trimmed = raw.trim();
        long explicitAmount = -1L;
        Matcher m = COUNT_PREFIX.matcher(trimmed);
        if (m.matches()) {
            explicitAmount = Long.parseLong(m.group(1));
            trimmed = m.group(2).trim();
            if (explicitAmount <= 0L) {
                throw new IllegalArgumentException("GenericStack amount must be > 0: " + raw);
            }
        }

        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("memorial:")) {
            return createAspectStack(trimmed.substring("memorial:".length()), explicitAmount > 0L ? explicitAmount : 1000L);
        }
        if (lower.startsWith("aspect:")) {
            return createAspectStack(trimmed.substring("aspect:".length()), explicitAmount > 0L ? explicitAmount : 1000L);
        }
        if (lower.startsWith("item:")) {
            return createItemStack(trimmed.substring("item:".length()), explicitAmount > 0L ? explicitAmount : 1L);
        }
        if (lower.startsWith("fluid:")) {
            return createFluidStack(trimmed.substring("fluid:".length()), explicitAmount > 0L ? explicitAmount : 1000L);
        }
        if (lower.startsWith("chemical:")) {
            ResourceLocation id = requireId(trimmed.substring("chemical:".length()), raw);
            return createChemicalGenericStack(id, explicitAmount > 0L ? explicitAmount : 1000L);
        }
        if (lower.startsWith("mek:")) {
            ResourceLocation id = requireId(trimmed.substring("mek:".length()), raw);
            return createChemicalGenericStack(id, explicitAmount > 0L ? explicitAmount : 1000L);
        }

        // Unprefixed aspect bare name (e.g. '1000x sakura_memorial')
        SakuraAspect bareAspect = tryFindAspect(trimmed);
        if (bareAspect != null) {
            return new GenericStack(SakuraMemorialKey.of(bareAspect), explicitAmount > 0L ? explicitAmount : 1000L);
        }

        ResourceLocation id = requireId(trimmed, raw);
        // 1. SakuraMemorialKey (sakuramemorial:<aspect>)
        if (SakuraMemorial.MOD_ID.equals(id.getNamespace())) {
            SakuraAspect aspect = tryFindAspect(id.getPath());
            if (aspect != null) {
                return new GenericStack(SakuraMemorialKey.of(aspect), explicitAmount > 0L ? explicitAmount : 1000L);
            }
        }
        // 2. Registered Item -> AEItemKey
        if (BuiltInRegistries.ITEM.containsKey(id)) {
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item != Items.AIR) {
                return new GenericStack(AEItemKey.of(item), explicitAmount > 0L ? explicitAmount : 1L);
            }
        }
        // 3. Registered Fluid -> AEFluidKey
        if (BuiltInRegistries.FLUID.containsKey(id)) {
            Fluid fluid = BuiltInRegistries.FLUID.get(id);
            if (fluid != Fluids.EMPTY) {
                return new GenericStack(AEFluidKey.of(fluid), explicitAmount > 0L ? explicitAmount : 1000L);
            }
        }
        // 4. Optional Mekanism Chemical -> MekanismKey (when mekanism + appmek loaded)
        AEKey chemKey = PhasorChemicalBridge.createAeKeyById(id);
        if (chemKey != null) {
            return new GenericStack(chemKey, explicitAmount > 0L ? explicitAmount : 1000L);
        }

        throw new IllegalArgumentException(
                "Unknown AE2 GenericStack target '" + raw + "'. "
                        + "Use an explicit prefix ('memorial:', 'item:', 'fluid:', 'chemical:') "
                        + "or native AE2 JSON {'#t': '...', '#': amount}."
        );
    }

    private static GenericStack parseJsonObject(@Nullable RegistryOpsContainer ops, JsonObject obj) {
        // 1. Native AE2 GenericStack.CODEC format (contains "#t", supports ALL AE2 & addon key types!)
        if (obj.has("#t")) {
            var jsonOps = ops != null ? ops.json() : com.mojang.serialization.JsonOps.INSTANCE;
            DataResult<GenericStack> parsed = GenericStack.CODEC.parse(jsonOps, obj);
            return parsed.getOrThrow(err -> new IllegalArgumentException("Invalid AE2 GenericStack JSON " + obj + ": " + err));
        }

        long amount = readLongField(obj, -1L, "amount", "#", "count");

        if (obj.has("aspect")) {
            return createAspectStack(obj.get("aspect").getAsString(), amount > 0L ? amount : 1000L);
        }
        if (obj.has("memorial")) {
            return createAspectStack(obj.get("memorial").getAsString(), amount > 0L ? amount : 1000L);
        }
        if (obj.has("item")) {
            return createItemStack(obj.get("item").getAsString(), amount > 0L ? amount : 1L);
        }
        if (obj.has("fluid")) {
            return createFluidStack(obj.get("fluid").getAsString(), amount > 0L ? amount : 1000L);
        }
        if (obj.has("chemical")) {
            ResourceLocation id = requireId(obj.get("chemical").getAsString(), obj.toString());
            return createChemicalGenericStack(id, amount > 0L ? amount : 1000L);
        }
        if (obj.has("id")) {
            String idStr = obj.get("id").getAsString();
            if (amount > 0L) {
                return parseString(amount + "x " + idStr);
            }
            return parseString(idStr);
        }
        throw new IllegalArgumentException("Unrecognized GenericStack object: " + obj);
    }

    private static long readLongField(JsonObject obj, long fallback, String... keys) {
        for (String key : keys) {
            if (obj.has(key) && obj.get(key).isJsonPrimitive()) {
                return obj.get(key).getAsLong();
            }
        }
        return fallback;
    }

    public static GenericStack createAspectStack(String aspectName, long amount) {
        if (amount <= 0L) {
            throw new IllegalArgumentException("Amount must be > 0");
        }
        String normalized = aspectName.trim();
        if (normalized.startsWith(SakuraMemorial.MOD_ID + ":")) {
            normalized = normalized.substring(SakuraMemorial.MOD_ID.length() + 1);
        }
        SakuraAspect aspect = tryFindAspect(normalized);
        if (aspect == null) {
            throw new IllegalArgumentException("Unknown SakuraAspect: '" + aspectName + "'");
        }
        return new GenericStack(SakuraMemorialKey.of(aspect), amount);
    }

    public static GenericStack createItemStack(String itemId, long amount) {
        if (amount <= 0L) {
            throw new IllegalArgumentException("Amount must be > 0");
        }
        ResourceLocation id = requireId(itemId, itemId);
        if (!BuiltInRegistries.ITEM.containsKey(id)) {
            throw new IllegalArgumentException("Unknown item for GenericStack: " + id);
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item == Items.AIR) {
            throw new IllegalArgumentException("Cannot use minecraft:air as GenericStack item");
        }
        return new GenericStack(AEItemKey.of(item), amount);
    }

    public static GenericStack createFluidStack(String fluidId, long amount) {
        if (amount <= 0L) {
            throw new IllegalArgumentException("Amount must be > 0");
        }
        ResourceLocation id = requireId(fluidId, fluidId);
        if (!BuiltInRegistries.FLUID.containsKey(id)) {
            throw new IllegalArgumentException("Unknown fluid for GenericStack: " + id);
        }
        Fluid fluid = BuiltInRegistries.FLUID.get(id);
        if (fluid == Fluids.EMPTY) {
            throw new IllegalArgumentException("Cannot use empty fluid as GenericStack fluid");
        }
        return new GenericStack(AEFluidKey.of(fluid), amount);
    }

    public static GenericStack createChemicalGenericStack(ResourceLocation chemicalId, long amount) {
        if (amount <= 0L) {
            throw new IllegalArgumentException("Chemical amount must be > 0");
        }
        if (!PhasorChemicalBridge.isMekanismLoaded() || !PhasorChemicalBridge.isAppMekLoaded()) {
            throw new IllegalArgumentException(
                    "Cannot create chemical AEKey '" + chemicalId + "' without both Mekanism and Applied Mekanistics (appmek) installed. "
                            + "Use .chemicalInput/.chemicalOutput or guard your script with Platform.isLoaded('mekanism') && Platform.isLoaded('appmek')."
            );
        }
        AEKey chemKey = PhasorChemicalBridge.createAeKeyById(chemicalId);
        if (chemKey == null) {
            throw new IllegalArgumentException("Unknown Mekanism chemical ID: " + chemicalId);
        }
        return new GenericStack(chemKey, amount);
    }

    @Nullable
    private static SakuraAspect tryFindAspect(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String lower = name.trim().toLowerCase(Locale.ROOT);
        for (SakuraAspect aspect : SakuraAspect.values()) {
            if (aspect.getSerializedName().equals(lower)) {
                return aspect;
            }
        }
        return null;
    }

    private static ResourceLocation requireId(String value, String rawContext) {
        ResourceLocation rl = ResourceLocation.tryParse(value.trim());
        if (rl == null) {
            throw new IllegalArgumentException("Invalid ResourceLocation '" + value + "' in: " + rawContext);
        }
        return rl;
    }
}
