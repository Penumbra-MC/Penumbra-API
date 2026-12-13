package net.penumbra.api.impl.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;

import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;

@Environment(EnvType.CLIENT)
public record SoundReplacement(
        BooleanSupplier enabled,
        Identifier fallback,
        BiFunction<Float, RandomSource, Float> volume,
        BiFunction<Float, RandomSource, Float> pitch
) {

    public boolean isEnabled() {
        return enabled.getAsBoolean();
    }

    public float getFallbackVolume(float value, RandomSource random) {
        return volume.apply(value, random);
    }

    public float getFallbackPitch(float value, RandomSource random) {
        return pitch.apply(value, random);
    }
}