package com.sakurarina.sakuramemorial.sound;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.JukeboxSong;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Registers Sakura Memorial custom sound events and jukebox song keys.
 */
public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, SakuraMemorial.MOD_ID);

    public static final DeferredHolder<SoundEvent, SoundEvent> GOLDEN_SIX_OCLOCK_WALTZ =
            SOUND_EVENTS.register("music_disc.golden_six_oclock_waltz", () ->
                    SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "music_disc.golden_six_oclock_waltz")));

    public static final DeferredHolder<SoundEvent, SoundEvent> WONDERLAND_BGM =
            SOUND_EVENTS.register("music.alice_in_wonderland", () ->
                    SoundEvent.createVariableRangeEvent(
                            ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "music.alice_in_wonderland")));

    public static final ResourceKey<JukeboxSong> GOLDEN_SIX_OCLOCK_WALTZ_KEY =
            ResourceKey.create(Registries.JUKEBOX_SONG,
                    ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "golden_six_oclock_waltz"));

    private ModSounds() {
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
