package net.penumbra.api.impl.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;
import net.penumbra.api.PenumbraApi;
import net.penumbra.api.impl.sound.SoundTypeOverride;
import net.penumbra.api.impl.sound.SoundTypeOverridesImpl;

import java.util.*;

@Environment(EnvType.CLIENT)
public class SoundReplacementsImpl {

    private static final Map<Identifier, SoundReplacement> REPLACEMENTS = new HashMap<>();
    private static final Map<Identifier, SoundReplacement> SOUND_TYPE_FALLBACKS = new HashMap<>();

    private static int syncedOverrideCount;

    public static void register(Identifier sound, SoundReplacement replacement) {
        REPLACEMENTS.put(sound, replacement);
    }

    public static Optional<SoundReplacement> findFallback(Identifier sound) {
        syncSoundTypeOverrides();

        SoundReplacement replacement = REPLACEMENTS.get(sound);

        if (replacement == null) {
            replacement = SOUND_TYPE_FALLBACKS.get(sound);
        }

        if (replacement == null || replacement.isEnabled()) {
            return Optional.empty();
        } else {
            return Optional.of(replacement);
        }
    }

    private static void syncSoundTypeOverrides() {
        List<SoundTypeOverride> overrides = SoundTypeOverridesImpl.getOverrides();

        while (syncedOverrideCount < overrides.size()) {
            registerSoundTypeFallbacks(overrides.get(syncedOverrideCount));
            syncedOverrideCount++;
        }
    }

    private static void registerSoundTypeFallbacks(SoundTypeOverride override) {
        SoundType original = override.original();
        SoundType replacement = override.replacement();

        float blockVolumeFactor = (original.getVolume() + 1.0F) / (replacement.getVolume() + 1.0F);
        float stepVolumeFactor = original.getVolume() / replacement.getVolume();
        float pitchFactor = original.getPitch() / replacement.getPitch();

        Set<Identifier> seen = new HashSet<>();

        registerSoundTypeFallback(override, seen, replacement.getBreakSound(), original.getBreakSound(), blockVolumeFactor, pitchFactor);
        registerSoundTypeFallback(override, seen, replacement.getStepSound(), original.getStepSound(), stepVolumeFactor, pitchFactor);
        registerSoundTypeFallback(override, seen, replacement.getPlaceSound(), original.getPlaceSound(), blockVolumeFactor, pitchFactor);
        registerSoundTypeFallback(override, seen, replacement.getHitSound(), original.getHitSound(), blockVolumeFactor, pitchFactor);
        registerSoundTypeFallback(override, seen, replacement.getFallSound(), original.getFallSound(), stepVolumeFactor, pitchFactor);
    }

    private static void registerSoundTypeFallback(
            SoundTypeOverride override,
            Set<Identifier> seen,
            SoundEvent replacementSound,
            SoundEvent originalSound,
            float volumeFactor,
            float pitchFactor
    ) {
        Identifier id = replacementSound.location();

        if (seen.add(id)) {
            SoundReplacement fallback = new SoundReplacement(
                    override.enabled(),
                    originalSound.location(),
                    (volume, _) -> volume * volumeFactor,
                    (pitch, _) -> pitch * pitchFactor
            );

            if (SOUND_TYPE_FALLBACKS.putIfAbsent(id, fallback) != null) {
                PenumbraApi.LOGGER.warn(
                        "{} already has a sound type fallback, so the fallback for {} will not work.",
                        id,
                        override.included()
                );
            }
        }
    }
}