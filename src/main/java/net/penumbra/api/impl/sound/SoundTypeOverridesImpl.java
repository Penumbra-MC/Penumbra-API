package net.penumbra.api.impl.sound;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.penumbra.api.mixin.sound.BlockBehaviourAccessor;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class SoundTypeOverridesImpl {

    private static final List<SoundTypeOverride> OVERRIDES = new CopyOnWriteArrayList<>();
    private static final Map<Block, Optional<SoundTypeOverride>> BLOCK_CACHE = new ConcurrentHashMap<>();

    public static List<SoundTypeOverride> getOverrides() {
        return OVERRIDES;
    }

    public static Optional<SoundTypeOverride> getOverride(Block block) {
        return BLOCK_CACHE.computeIfAbsent(block, SoundTypeOverridesImpl::findOverride);
    }

    public static void register(SoundTypeOverride override) {
        OVERRIDES.add(override);
        BLOCK_CACHE.clear();
    }

    private static Optional<SoundTypeOverride> findOverride(Block block) {
        SoundType original = ((BlockBehaviourAccessor) block).getOriginalSoundType();
        String path = BuiltInRegistries.BLOCK.getKey(block).getPath();

        for (SoundTypeOverride override : OVERRIDES) {
            if (override.matches(original, path)) {
                return Optional.of(override);
            }
        }

        return Optional.empty();
    }
}