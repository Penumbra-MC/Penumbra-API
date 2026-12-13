package net.penumbra.api.mixin.client.music;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.SoundSource;
import net.penumbra.api.PenumbraApi;
import net.penumbra.api.impl.client.music.ClientsideStructureMusicManager;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(MusicManager.class)
public abstract class MusicManagerMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    @Nullable
    private SoundInstance currentMusic;

    @Shadow
    private float currentGain;

    @Shadow
    public abstract void stopPlaying();

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void PenumbraApi$fadeStructureMusic(CallbackInfo info) {
        ClientLevel level = minecraft.level;

        if (level == null || currentMusic == null || !PenumbraApi.ENABLE_STRUCTURE_MUSIC_FADING) return;

        Music situational = minecraft.getSituationalMusic();

        if (ClientsideStructureMusicManager.shouldFadeMusic(level, currentMusic, situational)) {
            float musicVolume = minecraft.getMusicVolume();
            currentGain = Math.max(0.0F, currentGain - musicVolume / ClientsideStructureMusicManager.FADE_OUT_TIME);

            if (currentGain <= 1.0E-4F || !minecraft.getSoundManager().isActive(currentMusic)) {
                stopPlaying();
                currentGain = musicVolume;
            }

            minecraft.getSoundManager().updateCategoryVolume(SoundSource.MUSIC, currentGain);
            info.cancel();
        }
    }
}