package com.sakurarina.sakuramemorial.client;

import com.sakurarina.sakuramemorial.SakuraMemorial;
import com.sakurarina.sakuramemorial.config.SakuraClientConfig;
import com.sakurarina.sakuramemorial.entity.QueenOfHeartsEntity;
import com.sakurarina.sakuramemorial.sound.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/**
 * Client-side 3-phase dynamic boss music controller for the Queen of Hearts.
 * Smoothly crossfades (1.5s equal-time fade) between Phase 1, Phase 2, and Phase 3 tracks,
 * suppresses vanilla/dimension background music while active, and fades out cleanly on exit.
 */
@EventBusSubscriber(modid = SakuraMemorial.MOD_ID, value = Dist.CLIENT)
public final class QueenBossMusicHandler {

    private static final double MUSIC_RANGE = 128.0D;
    private static final float TARGET_VOLUME = 0.85F;
    private static final float FADE_STEP = TARGET_VOLUME / 30.0F; // 30 ticks = 1.5s smooth transition

    @Nullable
    private static QueenBossTrackInstance activeTrack;
    private static int activePhase = 0;
    private static int activeTrackAgeTicks = 0;
    private static final List<QueenBossTrackInstance> fadingOutTracks = new ArrayList<>();

    private QueenBossMusicHandler() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            stopAllImmediately();
            return;
        }
        if (mc.isPaused()) {
            return;
        }

        // Prune finished fade-out tracks (only after stop() is called, not during async stream startup)
        Iterator<QueenBossTrackInstance> it = fadingOutTracks.iterator();
        while (it.hasNext()) {
            QueenBossTrackInstance inst = it.next();
            if (inst.isStopped()) {
                it.remove();
            }
        }

        QueenOfHeartsEntity activeQueen = findNearestActiveQueen(mc);
        if (activeQueen != null) {
            // Suppress vanilla / Wonderland ambient BGM while the boss fight is active
            mc.getMusicManager().stopPlaying();

            int desiredPhase = Mth.clamp(activeQueen.getPhase(), 1, 3);
            if (activeTrack != null) {
                activeTrackAgeTicks++;
            }
            // Streaming OGG tracks load asynchronously; wait > 60 ticks before treating !isActive as dead
            boolean streamLost = activeTrack != null
                    && activeTrackAgeTicks > 60
                    && !mc.getSoundManager().isActive(activeTrack);
            boolean needSwitch = activeTrack == null
                    || activeTrack.isStopped()
                    || streamLost
                    || activePhase != desiredPhase;

            if (needSwitch) {
                if (activeTrack != null && !activeTrack.isStopped()) {
                    activeTrack.beginFadeOut();
                    fadingOutTracks.add(activeTrack);
                }
                SoundEvent soundEvent = soundForPhase(desiredPhase);
                QueenBossTrackInstance next = new QueenBossTrackInstance(soundEvent);
                mc.getSoundManager().play(next);
                activeTrack = next;
                activePhase = desiredPhase;
                activeTrackAgeTicks = 0;
            }
        } else if (activeTrack != null) {
            activeTrack.beginFadeOut();
            fadingOutTracks.add(activeTrack);
            activeTrack = null;
            activePhase = 0;
            activeTrackAgeTicks = 0;
        }
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        stopAllImmediately();
    }

    @Nullable
    private static QueenOfHeartsEntity findNearestActiveQueen(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            return null;
        }
        List<QueenOfHeartsEntity> queens = mc.level.getEntitiesOfClass(
                QueenOfHeartsEntity.class,
                mc.player.getBoundingBox().inflate(MUSIC_RANGE),
                q -> q.isAlive() && q.isCombatActive()
        );
        if (queens.isEmpty()) {
            return null;
        }
        return queens.stream()
                .min(Comparator.comparingDouble(q -> q.distanceToSqr(mc.player)))
                .orElse(null);
    }

    private static SoundEvent soundForPhase(int phase) {
        return switch (phase) {
            case 2 -> ModSounds.QUEEN_PHASE2_BGM.get();
            case 3 -> ModSounds.QUEEN_PHASE3_BGM.get();
            default -> ModSounds.QUEEN_PHASE1_BGM.get();
        };
    }

    private static void stopAllImmediately() {
        Minecraft mc = Minecraft.getInstance();
        if (activeTrack != null) {
            activeTrack.forceStop();
            mc.getSoundManager().stop(activeTrack);
            activeTrack = null;
        }
        for (QueenBossTrackInstance inst : fadingOutTracks) {
            inst.forceStop();
            mc.getSoundManager().stop(inst);
        }
        fadingOutTracks.clear();
        activePhase = 0;
        activeTrackAgeTicks = 0;
    }

    private static final class QueenBossTrackInstance extends AbstractTickableSoundInstance {

        private boolean fadingOut = false;

        QueenBossTrackInstance(SoundEvent event) {
            super(event, SoundSource.MUSIC, SoundInstance.createUnseededRandom());
            this.looping = true;
            this.delay = 0;
            this.attenuation = Attenuation.NONE;
            this.relative = true;
            // Start slightly above 0 so OpenAL does not cull the channel on tick 0
            this.volume = 0.05F;
            this.pitch = 1.0F;
        }

        void beginFadeOut() {
            this.fadingOut = true;
        }

        void forceStop() {
            this.fadingOut = true;
            this.volume = 0.0F;
            this.stop();
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }

        @Override
        public void tick() {
            float scaledTarget = TARGET_VOLUME * SakuraClientConfig.getBossMusicVolume();
            if (this.fadingOut) {
                this.volume = Math.max(0.0F, this.volume - FADE_STEP);
                if (this.volume <= 0.005F) {
                    this.stop();
                }
            } else if (scaledTarget <= 0.001F) {
                this.volume = 0.001F;
            } else if (this.volume < scaledTarget) {
                this.volume = Math.min(scaledTarget, this.volume + FADE_STEP);
            } else if (this.volume > scaledTarget) {
                this.volume = Math.max(scaledTarget, this.volume - FADE_STEP);
            }
        }
    }
}
