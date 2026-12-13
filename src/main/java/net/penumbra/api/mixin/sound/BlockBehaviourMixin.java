package net.penumbra.api.mixin.sound;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.penumbra.api.impl.sound.SoundTypeOverride;
import net.penumbra.api.impl.sound.SoundTypeOverridesImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.class)
public abstract class BlockBehaviourMixin {

    @Shadow
    protected abstract Block asBlock();

    @ModifyReturnValue(method = "getSoundType", at = @At("RETURN"))
    private SoundType PenumbraApi$overrideSoundType(SoundType original) {
        return SoundTypeOverridesImpl.getOverride(asBlock()).map(SoundTypeOverride::replacement).orElse(original);
    }
}