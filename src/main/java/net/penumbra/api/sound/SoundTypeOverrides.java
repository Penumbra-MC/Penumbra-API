package net.penumbra.api.sound;

import net.minecraft.world.level.block.SoundType;
import net.penumbra.api.impl.sound.SoundTypeOverride;
import net.penumbra.api.impl.sound.SoundTypeOverridesImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class SoundTypeOverrides {

    public static Builder registerOverride(SoundType original, SoundType replacement) {
        return new Builder(original, replacement);
    }

    public static class Builder {

        private final SoundType original;
        private final SoundType replacement;
        private final List<String> included = new ArrayList<>();
        private final List<String> excluded = new ArrayList<>();

        private BooleanSupplier enabled = () -> true;

        private Builder(SoundType original, SoundType replacement) {
            this.original = original;
            this.replacement = replacement;
        }

        public Builder contains(String... parts) {
            included.addAll(List.of(parts));
            return this;
        }

        public Builder excludes(String... parts) {
            excluded.addAll(List.of(parts));
            return this;
        }

        public Builder enabled(BooleanSupplier enabled) {
            this.enabled = enabled;
            return this;
        }

        public void register() {
            SoundTypeOverridesImpl.register(new SoundTypeOverride(
                    original,
                    replacement,
                    List.copyOf(included),
                    List.copyOf(excluded),
                    enabled
            ));
        }
    }
}