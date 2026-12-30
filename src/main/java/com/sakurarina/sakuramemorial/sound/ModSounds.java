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
 * Registers Sakura Memorial custom sound events, boss music, and jukebox song keys.
 */
public final class ModSounds {

    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, SakuraMemorial.MOD_ID);

    // ==================== Music & Jukebox ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> GOLDEN_SIX_OCLOCK_WALTZ =
            reg("music_disc.golden_six_oclock_waltz");

    public static final DeferredHolder<SoundEvent, SoundEvent> WONDERLAND_BGM =
            reg("music.alice_in_wonderland");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_PHASE1_BGM =
            reg("music.queen_phase1");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_PHASE2_BGM =
            reg("music.queen_phase2");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_PHASE3_BGM =
            reg("music.queen_phase3");

    public static final ResourceKey<JukeboxSong> GOLDEN_SIX_OCLOCK_WALTZ_KEY =
            ResourceKey.create(Registries.JUKEBOX_SONG,
                    ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, "golden_six_oclock_waltz"));

    // ==================== Wonderland Dimension & Mechanics ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> WONDERLAND_ENTER =
            reg("sfx.wonderland.enter");

    public static final DeferredHolder<SoundEvent, SoundEvent> WONDERLAND_EXIT =
            reg("sfx.wonderland.exit");

    public static final DeferredHolder<SoundEvent, SoundEvent> WONDERLAND_SHRINK =
            reg("sfx.wonderland.shrink");

    public static final DeferredHolder<SoundEvent, SoundEvent> WONDERLAND_GROW =
            reg("sfx.wonderland.grow");

    public static final DeferredHolder<SoundEvent, SoundEvent> KEYHOLE_UNLOCK =
            reg("sfx.wonderland.keyhole_unlock");

    public static final DeferredHolder<SoundEvent, SoundEvent> CHESHIRE_PHASE =
            reg("sfx.wonderland.cheshire_phase");

    // ==================== Queen of Hearts Boss Skills ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_SUMMON =
            reg("sfx.queen.summon");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_CARD_SHUFFLE =
            reg("sfx.queen.card_shuffle");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_CARD_THROW =
            reg("sfx.queen.card_throw");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_CHESS_CAST =
            reg("sfx.queen.chess_cast");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_CHESS_ERUPT =
            reg("sfx.queen.chess_erupt");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_GUILLOTINE_WARN =
            reg("sfx.queen.guillotine_warn");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_GUILLOTINE_EXECUTE =
            reg("sfx.queen.guillotine_execute");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_REPOSITION =
            reg("sfx.queen.reposition");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_SHIELD_BREAK =
            reg("sfx.queen.shield_break");

    // ==================== Weapons ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> CRYO_SABER_SLASH =
            reg("sfx.weapon.cryo_saber_slash");

    public static final DeferredHolder<SoundEvent, SoundEvent> CRYO_SABER_BURST =
            reg("sfx.weapon.cryo_saber_burst");

    public static final DeferredHolder<SoundEvent, SoundEvent> CRYO_SABER_PARRY =
            reg("sfx.weapon.cryo_saber_parry");

    public static final DeferredHolder<SoundEvent, SoundEvent> AURORA_BOW_SHOOT =
            reg("sfx.weapon.aurora_bow_shoot");

    public static final DeferredHolder<SoundEvent, SoundEvent> VORPAL_SWORD_CRIT =
            reg("sfx.weapon.vorpal_sword_crit");

    // ==================== Tools & Staves ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> OMNITOOL_MODE_SWITCH =
            reg("sfx.tool.omnitool_mode_switch");

    public static final DeferredHolder<SoundEvent, SoundEvent> DREAMWAND_CAST =
            reg("sfx.tool.dreamwand_cast");

    // ==================== Armor & Memorial Totem ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> ARMOR_SHIELD_ABSORB =
            reg("sfx.armor.shield_absorb");

    public static final DeferredHolder<SoundEvent, SoundEvent> MEMORIAL_TOTEM_TRIGGER =
            reg("sfx.armor.memorial_totem_trigger");

    // ==================== Icy & Icy Totem ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> ICY_BOLT_CAST =
            reg("sfx.icy.bolt_cast");

    public static final DeferredHolder<SoundEvent, SoundEvent> ICY_BOLT_HIT =
            reg("sfx.icy.bolt_hit");

    public static final DeferredHolder<SoundEvent, SoundEvent> ICY_TOTEM_TRIGGER =
            reg("sfx.icy.totem_trigger");

    // ==================== Curios & Interactive Blocks ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> WHITE_QUEEN_CROWN =
            reg("sfx.curio.white_queen_crown");

    public static final DeferredHolder<SoundEvent, SoundEvent> POCKET_WATCH_TICK =
            reg("sfx.curio.pocket_watch_tick");

    public static final DeferredHolder<SoundEvent, SoundEvent> TEASET_CHIME =
            reg("sfx.curio.teaset_chime");

    public static final DeferredHolder<SoundEvent, SoundEvent> AUTHOR_FUMO_PAT =
            reg("sfx.curio.author_fumo_pat");

    public static final DeferredHolder<SoundEvent, SoundEvent> PLUSH_SQUEAK_CHIME =
            reg("sfx.curio.plush_squeak_chime");

    // ==================== Batch 2: Icy, Weapons & Wonderland NPCs ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> ICY_SUMMON =
            reg("sfx.icy.summon");

    public static final DeferredHolder<SoundEvent, SoundEvent> ICY_RECALL =
            reg("sfx.icy.recall");

    public static final DeferredHolder<SoundEvent, SoundEvent> ICY_HEAL =
            reg("sfx.icy.heal");

    public static final DeferredHolder<SoundEvent, SoundEvent> AURORA_BOW_CHARGE =
            reg("sfx.weapon.aurora_bow_charge");

    public static final DeferredHolder<SoundEvent, SoundEvent> AURORA_BOW_THUNDER =
            reg("sfx.weapon.aurora_bow_thunder");

    public static final DeferredHolder<SoundEvent, SoundEvent> CRYO_SABER_CHARGE =
            reg("sfx.weapon.cryo_saber_charge");

    public static final DeferredHolder<SoundEvent, SoundEvent> MAD_HATTER_TEA_GIFT =
            reg("sfx.wonderland.mad_hatter_tea_gift");

    public static final DeferredHolder<SoundEvent, SoundEvent> MOCK_TURTLE_SPLASH =
            reg("sfx.wonderland.mock_turtle_splash");

    public static final DeferredHolder<SoundEvent, SoundEvent> JABBERWOCK_BREATH =
            reg("sfx.wonderland.jabberwock_breath");

    // ==================== Entity Death SFX ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> ICY_DEATH =
            reg("sfx.icy.death");

    public static final DeferredHolder<SoundEvent, SoundEvent> QUEEN_DEATH =
            reg("sfx.queen.death");

    public static final DeferredHolder<SoundEvent, SoundEvent> JABBERWOCK_DEATH =
            reg("sfx.wonderland.jabberwock_death");

    public static final DeferredHolder<SoundEvent, SoundEvent> CARD_SOLDIER_DEATH =
            reg("sfx.wonderland.card_soldier_death");

    public static final DeferredHolder<SoundEvent, SoundEvent> CHESS_PIECE_DEATH =
            reg("sfx.wonderland.chess_piece_death");

    public static final DeferredHolder<SoundEvent, SoundEvent> BLUE_CATERPILLAR_DEATH =
            reg("sfx.wonderland.blue_caterpillar_death");

    public static final DeferredHolder<SoundEvent, SoundEvent> MAD_HATTER_DEATH =
            reg("sfx.wonderland.mad_hatter_death");

    public static final DeferredHolder<SoundEvent, SoundEvent> DORMOUSE_DEATH =
            reg("sfx.wonderland.dormouse_death");

    public static final DeferredHolder<SoundEvent, SoundEvent> MOCK_TURTLE_DEATH =
            reg("sfx.wonderland.mock_turtle_death");

    public static final DeferredHolder<SoundEvent, SoundEvent> CHESS_QUEEN_DEATH =
            reg("sfx.wonderland.chess_queen_death");

    // ==================== Batch 3: Builder, Cards, Machines & Staves ====================

    public static final DeferredHolder<SoundEvent, SoundEvent> DREAMWAND_BUILD_START =
            reg("sfx.tool.dreamwand_build_start");

    public static final DeferredHolder<SoundEvent, SoundEvent> DREAMWAND_BUILD_COMPLETE =
            reg("sfx.tool.dreamwand_build_complete");

    public static final DeferredHolder<SoundEvent, SoundEvent> DREAMWAND_BUILD_ERROR =
            reg("sfx.tool.dreamwand_build_error");

    public static final DeferredHolder<SoundEvent, SoundEvent> MEMORY_CARD_BIND =
            reg("sfx.tool.memory_card_bind");

    public static final DeferredHolder<SoundEvent, SoundEvent> MACHINE_INTERACT =
            reg("sfx.tool.machine_interact");

    public static final DeferredHolder<SoundEvent, SoundEvent> CHRONO_WEATHER_CAST =
            reg("sfx.tool.chrono_weather_cast");

    public static final DeferredHolder<SoundEvent, SoundEvent> LECTERN_PAGE_TURN =
            reg("sfx.tool.lectern_page_turn");

    private ModSounds() {
    }

    private static DeferredHolder<SoundEvent, SoundEvent> reg(String path) {
        return SOUND_EVENTS.register(path, () ->
                SoundEvent.createVariableRangeEvent(
                        ResourceLocation.fromNamespaceAndPath(SakuraMemorial.MOD_ID, path)));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
