package com.sakurarina.sakuramemorial.config;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client-side configuration ({@code config/sakuramemorial-client.toml}).
 * <p>
 * All values hot-reload immediately via {@link #bake()} on {@code ModConfigEvent.Loading}
 * and {@code ModConfigEvent.Reloading}.
 */
public final class SakuraClientConfig {

    public static final ModConfigSpec SPEC;

    // [rendering]
    private static final ModConfigSpec.IntValue MULTIBLOCK_VFX_VIEW_DISTANCE;
    private static final ModConfigSpec.BooleanValue ENABLE_DYNAMIC_GRADIENT_NAMES;

    // [particles]
    private static final ModConfigSpec.DoubleValue PARTICLE_DENSITY_MULTIPLIER;

    // [hud_and_preview]
    private static final ModConfigSpec.IntValue OMNI_TOOL_HUD_OFFSET_X;
    private static final ModConfigSpec.IntValue OMNI_TOOL_HUD_OFFSET_Y;
    private static final ModConfigSpec.IntValue DREAMWAND_PREVIEW_RENDER_DISTANCE;
    private static final ModConfigSpec.DoubleValue DREAMWAND_GHOST_ALPHA;
    private static final ModConfigSpec.IntValue WONDERLAND_BARRIER_SCAN_RADIUS;
    private static final ModConfigSpec.IntValue WONDERLAND_BARRIER_MAX_RENDERED;
    private static final ModConfigSpec.IntValue WONDERLAND_BARRIER_MAX_PARTICLES_PER_TICK;

    // [audio]
    private static final ModConfigSpec.DoubleValue BOSS_MUSIC_VOLUME;
    private static final ModConfigSpec.DoubleValue WONDERLAND_SFX_VOLUME;
    private static final ModConfigSpec.DoubleValue WEAPON_SFX_VOLUME;
    private static final ModConfigSpec.DoubleValue TOOL_SFX_VOLUME;
    private static final ModConfigSpec.DoubleValue ARMOR_SFX_VOLUME;
    private static final ModConfigSpec.DoubleValue ICY_SFX_VOLUME;
    private static final ModConfigSpec.DoubleValue CURIO_SFX_VOLUME;

    // ==================== Baked Runtime Cache ====================

    private static volatile int multiblockVfxViewDistance = 256;
    private static volatile boolean enableDynamicGradientNames = true;

    private static volatile double particleDensityMultiplier = 1.0;

    private static volatile int omniToolHudOffsetX = 14;
    private static volatile int omniToolHudOffsetY = 0;
    private static volatile int dreamwandPreviewRenderDistance = 160;
    private static volatile double dreamwandGhostAlpha = 0.36;
    private static volatile int wonderlandBarrierScanRadius = 16;
    private static volatile int wonderlandBarrierMaxRendered = 420;
    private static volatile int wonderlandBarrierMaxParticlesPerTick = 64;

    private static volatile double bossMusicVolume = 1.0;
    private static volatile double wonderlandSfxVolume = 1.0;
    private static volatile double weaponSfxVolume = 1.0;
    private static volatile double toolSfxVolume = 1.0;
    private static volatile double armorSfxVolume = 1.0;
    private static volatile double icySfxVolume = 1.0;
    private static volatile double curioSfxVolume = 1.0;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        // [rendering]
        b.translation("sakuramemorial.configuration.rendering").push("rendering");
        MULTIBLOCK_VFX_VIEW_DISTANCE = b
                .comment("Maximum render distance (blocks) for endgame multiblock core VFX renderers.")
                .translation("sakuramemorial.configuration.rendering.multiblockVfxViewDistance")
                .defineInRange("multiblockVfxViewDistance", 256, 32, 512);
        ENABLE_DYNAMIC_GRADIENT_NAMES = b
                .comment("Enable animated dynamic rainbow/gradient item names (disable to render static colors).")
                .translation("sakuramemorial.configuration.rendering.enableDynamicGradientNames")
                .define("enableDynamicGradientNames", true);
        b.pop();

        // [particles]
        b.translation("sakuramemorial.configuration.particles").push("particles");
        PARTICLE_DENSITY_MULTIPLIER = b
                .comment("Global density multiplier for client-side mod particles (0.0 disables all mod particles).")
                .translation("sakuramemorial.configuration.particles.particleDensityMultiplier")
                .defineInRange("particleDensityMultiplier", 1.0, 0.0, 2.0);
        b.pop();

        // [hud_and_preview]
        b.translation("sakuramemorial.configuration.hud_and_preview").push("hud_and_preview");
        OMNI_TOOL_HUD_OFFSET_X = b
                .comment("Horizontal HUD offset from crosshair for the Cosmilite Omni-Tool info overlay.")
                .translation("sakuramemorial.configuration.hud_and_preview.omniToolHudOffsetX")
                .defineInRange("omniToolHudOffsetX", 14, -500, 500);
        OMNI_TOOL_HUD_OFFSET_Y = b
                .comment("Vertical HUD offset from crosshair for the Cosmilite Omni-Tool info overlay.")
                .translation("sakuramemorial.configuration.hud_and_preview.omniToolHudOffsetY")
                .defineInRange("omniToolHudOffsetY", 0, -500, 500);
        DREAMWAND_PREVIEW_RENDER_DISTANCE = b
                .comment("Maximum render distance (blocks) for Dreamwand 3D ghost blueprint previews.")
                .translation("sakuramemorial.configuration.hud_and_preview.dreamwandPreviewRenderDistance")
                .defineInRange("dreamwandPreviewRenderDistance", 160, 32, 320);
        DREAMWAND_GHOST_ALPHA = b
                .comment("Opacity (alpha) of Dreamwand 3D ghost preview blocks.")
                .translation("sakuramemorial.configuration.hud_and_preview.dreamwandGhostAlpha")
                .defineInRange("dreamwandGhostAlpha", 0.36, 0.05, 1.0);
        WONDERLAND_BARRIER_SCAN_RADIUS = b
                .comment("Scan radius (blocks) around the player for Sakura Wonderland border barrier rendering.")
                .translation("sakuramemorial.configuration.hud_and_preview.wonderlandBarrierScanRadius")
                .defineInRange("wonderlandBarrierScanRadius", 16, 4, 24);
        WONDERLAND_BARRIER_MAX_RENDERED = b
                .comment("Maximum number of Sakura Wonderland border barrier faces rendered per frame.")
                .translation("sakuramemorial.configuration.hud_and_preview.wonderlandBarrierMaxRendered")
                .defineInRange("wonderlandBarrierMaxRendered", 420, 32, 1_024);
        WONDERLAND_BARRIER_MAX_PARTICLES_PER_TICK = b
                .comment("Maximum Sakura Wonderland barrier particles spawned per tick (0 disables barrier particles).")
                .translation("sakuramemorial.configuration.hud_and_preview.wonderlandBarrierMaxParticlesPerTick")
                .defineInRange("wonderlandBarrierMaxParticlesPerTick", 64, 0, 128);
        b.pop();

        // [audio]
        b.translation("sakuramemorial.configuration.audio").push("audio");
        BOSS_MUSIC_VOLUME = b
                .comment("Global volume multiplier for Queen of Hearts boss battle music (0.0 mutes, 1.0 default).")
                .translation("sakuramemorial.configuration.audio.bossMusicVolume")
                .defineInRange("bossMusicVolume", 1.0, 0.0, 2.0);
        WONDERLAND_SFX_VOLUME = b
                .comment("Global volume multiplier for Wonderland dimension, mechanics, and Queen boss SFX.")
                .translation("sakuramemorial.configuration.audio.wonderlandSfxVolume")
                .defineInRange("wonderlandSfxVolume", 1.0, 0.0, 2.0);
        WEAPON_SFX_VOLUME = b
                .comment("Global volume multiplier for all mod weapon SFX (Cryo Saber, Aurora Bow, Vorpal Sword).")
                .translation("sakuramemorial.configuration.audio.weaponSfxVolume")
                .defineInRange("weaponSfxVolume", 1.0, 0.0, 2.0);
        TOOL_SFX_VOLUME = b
                .comment("Global volume multiplier for all mod tool and staff SFX (Cosmilite Omni-Tool, Dreamwand, Memorial Staff).")
                .translation("sakuramemorial.configuration.audio.toolSfxVolume")
                .defineInRange("toolSfxVolume", 1.0, 0.0, 2.0);
        ARMOR_SFX_VOLUME = b
                .comment("Global volume multiplier for all mod armor and Memorial Totem SFX.")
                .translation("sakuramemorial.configuration.audio.armorSfxVolume")
                .defineInRange("armorSfxVolume", 1.0, 0.0, 2.0);
        ICY_SFX_VOLUME = b
                .comment("Global volume multiplier for all Icy companion attack and Cryo-Soul Totem SFX.")
                .translation("sakuramemorial.configuration.audio.icySfxVolume")
                .defineInRange("icySfxVolume", 1.0, 0.0, 2.0);
        CURIO_SFX_VOLUME = b
                .comment("Global volume multiplier for all mod curio, charm, and decorative interactive block SFX.")
                .translation("sakuramemorial.configuration.audio.curioSfxVolume")
                .defineInRange("curioSfxVolume", 1.0, 0.0, 2.0);
        b.pop();

        SPEC = b.build();
    }

    private SakuraClientConfig() {
    }

    public static void bake() {
        try {
            multiblockVfxViewDistance = ConfigSanitizer.clampInt(
                    MULTIBLOCK_VFX_VIEW_DISTANCE.get(), 32, 512, 256, "rendering.multiblockVfxViewDistance");
            enableDynamicGradientNames = ConfigSanitizer.safeBoolean(ENABLE_DYNAMIC_GRADIENT_NAMES.get(), true);

            particleDensityMultiplier = ConfigSanitizer.clampDouble(
                    PARTICLE_DENSITY_MULTIPLIER.get(), 0.0, 2.0, 1.0, "particles.particleDensityMultiplier");

            omniToolHudOffsetX = ConfigSanitizer.clampInt(
                    OMNI_TOOL_HUD_OFFSET_X.get(), -500, 500, 14, "hud_and_preview.omniToolHudOffsetX");
            omniToolHudOffsetY = ConfigSanitizer.clampInt(
                    OMNI_TOOL_HUD_OFFSET_Y.get(), -500, 500, 0, "hud_and_preview.omniToolHudOffsetY");
            dreamwandPreviewRenderDistance = ConfigSanitizer.clampInt(
                    DREAMWAND_PREVIEW_RENDER_DISTANCE.get(), 32, 320, 160, "hud_and_preview.dreamwandPreviewRenderDistance");
            dreamwandGhostAlpha = ConfigSanitizer.clampDouble(
                    DREAMWAND_GHOST_ALPHA.get(), 0.05, 1.0, 0.36, "hud_and_preview.dreamwandGhostAlpha");
            wonderlandBarrierScanRadius = ConfigSanitizer.clampInt(
                    WONDERLAND_BARRIER_SCAN_RADIUS.get(), 4, 24, 16, "hud_and_preview.wonderlandBarrierScanRadius");
            wonderlandBarrierMaxRendered = ConfigSanitizer.clampInt(
                    WONDERLAND_BARRIER_MAX_RENDERED.get(), 32, 1_024, 420, "hud_and_preview.wonderlandBarrierMaxRendered");
            wonderlandBarrierMaxParticlesPerTick = ConfigSanitizer.clampInt(
                    WONDERLAND_BARRIER_MAX_PARTICLES_PER_TICK.get(), 0, 128, 64, "hud_and_preview.wonderlandBarrierMaxParticlesPerTick");

            bossMusicVolume = ConfigSanitizer.clampDouble(
                    BOSS_MUSIC_VOLUME.get(), 0.0, 2.0, 1.0, "audio.bossMusicVolume");
            wonderlandSfxVolume = ConfigSanitizer.clampDouble(
                    WONDERLAND_SFX_VOLUME.get(), 0.0, 2.0, 1.0, "audio.wonderlandSfxVolume");
            weaponSfxVolume = ConfigSanitizer.clampDouble(
                    WEAPON_SFX_VOLUME.get(), 0.0, 2.0, 1.0, "audio.weaponSfxVolume");
            toolSfxVolume = ConfigSanitizer.clampDouble(
                    TOOL_SFX_VOLUME.get(), 0.0, 2.0, 1.0, "audio.toolSfxVolume");
            armorSfxVolume = ConfigSanitizer.clampDouble(
                    ARMOR_SFX_VOLUME.get(), 0.0, 2.0, 1.0, "audio.armorSfxVolume");
            icySfxVolume = ConfigSanitizer.clampDouble(
                    ICY_SFX_VOLUME.get(), 0.0, 2.0, 1.0, "audio.icySfxVolume");
            curioSfxVolume = ConfigSanitizer.clampDouble(
                    CURIO_SFX_VOLUME.get(), 0.0, 2.0, 1.0, "audio.curioSfxVolume");
        } catch (Exception ex) {
            SakuraMemorial.LOGGER.error("[SakuraConfig] Failed to bake client config, keeping last valid values", ex);
        }
    }

    public static int getMultiblockVfxViewDistance() {
        return multiblockVfxViewDistance;
    }

    public static boolean isEnableDynamicGradientNames() {
        return enableDynamicGradientNames;
    }

    public static double getParticleDensityMultiplier() {
        return particleDensityMultiplier;
    }

    /**
     * Scales a base particle count using {@link #particleDensityMultiplier}, preserving fractional
     * probabilities stochastically so low multipliers (e.g. 0.25) smoothly thin out single-particle spawns.
     */
    public static int scaleParticleCount(int baseCount, RandomSource random) {
        if (baseCount <= 0) {
            return 0;
        }
        double mult = particleDensityMultiplier;
        if (mult <= 0.0) {
            return 0;
        }
        double scaled = baseCount * mult;
        int whole = (int) Math.floor(scaled);
        double frac = scaled - whole;
        if (frac > 0.0 && random.nextDouble() < frac) {
            whole++;
        }
        return whole;
    }

    public static int getOmniToolHudOffsetX() {
        return omniToolHudOffsetX;
    }

    public static int getOmniToolHudOffsetY() {
        return omniToolHudOffsetY;
    }

    public static int getDreamwandPreviewRenderDistance() {
        return dreamwandPreviewRenderDistance;
    }

    public static double getDreamwandPreviewRenderDistSq() {
        double d = dreamwandPreviewRenderDistance;
        return d * d;
    }

    public static float getDreamwandGhostAlpha() {
        return (float) dreamwandGhostAlpha;
    }

    public static int getWonderlandBarrierScanRadius() {
        return wonderlandBarrierScanRadius;
    }

    public static int getWonderlandBarrierMaxRendered() {
        return wonderlandBarrierMaxRendered;
    }

    public static int getWonderlandBarrierMaxParticlesPerTick() {
        return wonderlandBarrierMaxParticlesPerTick;
    }

    public static float getBossMusicVolume() {
        return (float) bossMusicVolume;
    }

    public static float getWonderlandSfxVolume() {
        return (float) wonderlandSfxVolume;
    }

    public static float getWeaponSfxVolume() {
        return (float) weaponSfxVolume;
    }

    public static float getToolSfxVolume() {
        return (float) toolSfxVolume;
    }

    public static float getArmorSfxVolume() {
        return (float) armorSfxVolume;
    }

    public static float getIcySfxVolume() {
        return (float) icySfxVolume;
    }

    public static float getCurioSfxVolume() {
        return (float) curioSfxVolume;
    }
}
