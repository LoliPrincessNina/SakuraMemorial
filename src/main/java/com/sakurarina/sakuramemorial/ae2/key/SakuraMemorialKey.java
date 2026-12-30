package com.sakurarina.sakuramemorial.ae2.key;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Custom AEKey representing the 8 conceptual aspects of AE2: Sakura Memorial.
 */
public final class SakuraMemorialKey extends AEKey {

    public static final ResourceLocation TYPE_ID =
            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "memorial_key");

    public static final MapCodec<SakuraMemorialKey> MAP_CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    SakuraAspect.CODEC.fieldOf("aspect").forGetter(SakuraMemorialKey::aspect)
            ).apply(instance, SakuraMemorialKey::of)
    );

    private static final Map<SakuraAspect, SakuraMemorialKey> BY_ASPECT = new EnumMap<>(SakuraAspect.class);
    private static final List<SakuraMemorialKey> ALL;

    static {
        for (SakuraAspect aspect : SakuraAspect.values()) {
            BY_ASPECT.put(aspect, new SakuraMemorialKey(aspect));
        }
        ALL = Arrays.stream(SakuraAspect.values())
                .map(BY_ASPECT::get)
                .toList();
    }

    public static final SakuraMemorialKey SAKURA_MEMORIAL = of(SakuraAspect.SAKURA_MEMORIAL);
    public static final SakuraMemorialKey VOLTAIC_SURGE = of(SakuraAspect.VOLTAIC_SURGE);
    public static final SakuraMemorialKey COSMIC_REVERIE = of(SakuraAspect.COSMIC_REVERIE);
    public static final SakuraMemorialKey MORTAL_DEVOTION = of(SakuraAspect.MORTAL_DEVOTION);
    public static final SakuraMemorialKey CHRONO_ECHO = of(SakuraAspect.CHRONO_ECHO);
    public static final SakuraMemorialKey ETHEREAL_HAZE = of(SakuraAspect.ETHEREAL_HAZE);
    public static final SakuraMemorialKey WEEPING_RIME = of(SakuraAspect.WEEPING_RIME);
    public static final SakuraMemorialKey ABYSSAL_DREAD = of(SakuraAspect.ABYSSAL_DREAD);
    public static final SakuraMemorialKey VITALITY_PRIMA = of(SakuraAspect.VITALITY_PRIMA);
    public static final SakuraMemorialKey BLIGHT_ICHOR = of(SakuraAspect.BLIGHT_ICHOR);
    public static final SakuraMemorialKey RADIANT_GLEAM = of(SakuraAspect.RADIANT_GLEAM);
    public static final SakuraMemorialKey GENESIS_QUINTESSENCE = of(SakuraAspect.GENESIS_QUINTESSENCE);

    private final SakuraAspect aspect;

    private SakuraMemorialKey(SakuraAspect aspect) {
        this.aspect = Objects.requireNonNull(aspect, "aspect");
    }

    public static SakuraMemorialKey of(SakuraAspect aspect) {
        return BY_ASPECT.get(Objects.requireNonNull(aspect, "aspect"));
    }

    public static SakuraMemorialKey fromOrdinal(int ordinal) {
        return of(SakuraAspect.byOrdinal(ordinal));
    }

    public static List<SakuraMemorialKey> all() {
        return ALL;
    }

    public SakuraAspect aspect() {
        return aspect;
    }

    @Override
    public AEKeyType getType() {
        return SakuraMemorialKeyType.INSTANCE;
    }

    @Override
    public AEKey dropSecondary() {
        return this;
    }

    @Override
    public CompoundTag toTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putString("aspect", aspect.getSerializedName());
        return tag;
    }

    @Override
    public Object getPrimaryKey() {
        return aspect;
    }

    @Override
    public ResourceLocation getId() {
        return aspect.id();
    }

    @Override
    public void writeToPacket(RegistryFriendlyByteBuf data) {
        data.writeVarInt(aspect.ordinal());
    }

    @Override
    protected Component computeDisplayName() {
        return Component.translatable(aspect.translationKey());
    }

    @Override
    public void addDrops(long amount, List<ItemStack> drops, Level level, BlockPos pos) {
        // Abstract AEKey — does not drop physical items into the world.
    }

    @Override
    public boolean hasComponents() {
        return false;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SakuraMemorialKey other)) {
            return false;
        }
        return this.aspect == other.aspect;
    }

    @Override
    public int hashCode() {
        return aspect.hashCode();
    }

    @Override
    public String toString() {
        return "SakuraMemorialKey[" + aspect.id() + "]";
    }
}
