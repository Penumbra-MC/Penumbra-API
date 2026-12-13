package net.penumbra.api.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.penumbra.api.impl.client.sound.SoundReplacement;
import net.penumbra.api.impl.client.sound.SoundReplacementsImpl;

import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;

@Environment(EnvType.CLIENT)
public class SoundReplacements {

    public static Builder register(SoundEvent sound, BooleanSupplier enabled) {
        return new Builder(sound.location(), enabled);
    }

    public static Builder register(Holder<SoundEvent> sound, BooleanSupplier enabled) {
        return register(sound.value(), enabled);
    }

    public static class Builder {

        private final Identifier sound;
        private final BooleanSupplier enabled;

        private Identifier fallback = SoundManager.INTENTIONALLY_EMPTY_SOUND_LOCATION;
        private BiFunction<Float, RandomSource, Float> volume = (value, _) -> value;
        private BiFunction<Float, RandomSource, Float> pitch = (value, _) -> value;

        private Builder(Identifier sound, BooleanSupplier enabled) {
            this.sound = sound;
            this.enabled = enabled;
        }

        public Builder fallback(SoundEvent sound) {
            fallback = sound.location();
            return this;
        }

        public Builder fallback(Holder<SoundEvent> sound) {
            return fallback(sound.value());
        }

        public Builder volume(BiFunction<Float, RandomSource, Float> volume) {
            this.volume = volume;
            return this;
        }

        public Builder pitch(BiFunction<Float, RandomSource, Float> pitch) {
            this.pitch = pitch;
            return this;
        }

        public void register() {
            SoundReplacementsImpl.register(sound, new SoundReplacement(enabled, fallback, volume, pitch));
        }
    }
}