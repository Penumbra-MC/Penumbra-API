package net.penumbra.api.impl.sound;

import net.minecraft.world.level.block.SoundType;

import java.util.List;
import java.util.function.BooleanSupplier;

public record SoundTypeOverride(SoundType original, SoundType replacement, List<String> included, List<String> excluded, BooleanSupplier enabled) {

    public boolean matches(SoundType soundType, String blockPath) {
        if (soundType != original) return false;
        if (!included.stream().allMatch(blockPath::contains)) return false;
        if (excluded.stream().anyMatch(blockPath::contains)) return false;

        return true;
    }
}