package net.penumbra.api.mixin.client.sound;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.penumbra.api.impl.client.sound.SoundReplacement;
import net.penumbra.api.impl.client.sound.SoundReplacementsImpl;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Environment(EnvType.CLIENT)
@Mixin(AbstractSoundInstance.class)
public abstract class AbstractSoundInstanceMixin {

    @Shadow
    @Final
    @Mutable
    protected Identifier identifier;

    @Shadow
    @Final
    protected RandomSource random;

    @Unique
    private Optional<SoundReplacement> fallbackSound;

    @Inject(method = "<init>(Lnet/minecraft/resources/Identifier;Lnet/minecraft/sounds/SoundSource;Lnet/minecraft/util/RandomSource;)V", at = @At("TAIL"))
    private void PenumbraApi$useFallbackSound(CallbackInfo info) {
        fallbackSound = SoundReplacementsImpl.findFallback(identifier);
        identifier = fallbackSound.map(SoundReplacement::fallback).orElse(identifier);
    }

    @ModifyExpressionValue(method = "getVolume", at = @At(value = "FIELD", target = "Lnet/minecraft/client/resources/sounds/AbstractSoundInstance;volume:F"))
    private float PenumbraApi$useFallbackVolume(float original) {
        return fallbackSound.map(sound -> sound.getFallbackVolume(original, random)).orElse(original);
    }

    @ModifyExpressionValue(method = "getPitch", at = @At(value = "FIELD", target = "Lnet/minecraft/client/resources/sounds/AbstractSoundInstance;pitch:F"))
    private float PenumbraApi$useFallbackPitch(float original) {
        return fallbackSound.map(sound -> sound.getFallbackPitch(original, random)).orElse(original);
    }
}