package com.sakurarina.sakuramemorial.client;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.config.SakuraClientConfig;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Applies per-category client volume multipliers from {@link SakuraClientConfig}
 * to all Sakura Memorial custom SFX played on the client (including server-sent sounds).
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class ModSoundVolumeHandler {

    private ModSoundVolumeHandler() {
    }

    @SubscribeEvent
    public static void onPlaySound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (sound == null) {
            return;
        }
        ResourceLocation id = sound.getLocation();
        if (!SakuraMemorial.MOD_ID.equals(id.getNamespace())) {
            return;
        }
        String path = id.getPath();
        float scale = resolveCategoryScale(path);
        if (scale < 0.0F) {
            return; // Not a category-scaled SFX (e.g. boss music handled directly by QueenBossMusicHandler)
        }
        if (scale <= 0.001F) {
            event.setSound(null);
            return;
        }
        if (Math.abs(scale - 1.0F) > 0.001F) {
            event.setSound(new ScaledSoundInstance(sound, scale));
        }
    }

    private static float resolveCategoryScale(String path) {
        if (path.startsWith("sfx.wonderland.") || path.startsWith("sfx.queen.")) {
            return SakuraClientConfig.getWonderlandSfxVolume();
        }
        if (path.startsWith("sfx.weapon.")) {
            return SakuraClientConfig.getWeaponSfxVolume();
        }
        if (path.startsWith("sfx.tool.")) {
            return SakuraClientConfig.getToolSfxVolume();
        }
        if (path.startsWith("sfx.armor.")) {
            return SakuraClientConfig.getArmorSfxVolume();
        }
        if (path.startsWith("sfx.icy.")) {
            return SakuraClientConfig.getIcySfxVolume();
        }
        if (path.startsWith("sfx.curio.")) {
            return SakuraClientConfig.getCurioSfxVolume();
        }
        return -1.0F;
    }

    private static final class ScaledSoundInstance implements SoundInstance {

        private final SoundInstance delegate;
        private final float scale;

        ScaledSoundInstance(SoundInstance delegate, float scale) {
            this.delegate = delegate;
            this.scale = scale;
        }

        @Override
        public ResourceLocation getLocation() {
            return delegate.getLocation();
        }

        @Nullable
        @Override
        public WeighedSoundEvents resolve(SoundManager soundManager) {
            return delegate.resolve(soundManager);
        }

        @Override
        public Sound getSound() {
            return delegate.getSound();
        }

        @Override
        public SoundSource getSource() {
            return delegate.getSource();
        }

        @Override
        public boolean isLooping() {
            return delegate.isLooping();
        }

        @Override
        public boolean isRelative() {
            return delegate.isRelative();
        }

        @Override
        public int getDelay() {
            return delegate.getDelay();
        }

        @Override
        public float getVolume() {
            return delegate.getVolume() * scale;
        }

        @Override
        public float getPitch() {
            return delegate.getPitch();
        }

        @Override
        public double getX() {
            return delegate.getX();
        }

        @Override
        public double getY() {
            return delegate.getY();
        }

        @Override
        public double getZ() {
            return delegate.getZ();
        }

        @Override
        public Attenuation getAttenuation() {
            return delegate.getAttenuation();
        }

        @Override
        public boolean canStartSilent() {
            return delegate.canStartSilent();
        }

        @Override
        public boolean canPlaySound() {
            return delegate.canPlaySound();
        }
    }
}
