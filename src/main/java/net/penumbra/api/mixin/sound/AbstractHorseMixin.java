package net.penumbra.api.mixin.sound;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.penumbra.api.impl.sound.SoundTypeOverride;
import net.penumbra.api.impl.sound.SoundTypeOverridesImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractHorse.class)
public abstract class AbstractHorseMixin {

    @WrapOperation(method = "playStepSound", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
    private SoundType PenumbraApi$useOriginalSoundType(BlockState state, Operation<SoundType> original) {
        return SoundTypeOverridesImpl.getOverride(state.getBlock()).map(SoundTypeOverride::original).orElseGet(() -> original.call(state));
    }
}