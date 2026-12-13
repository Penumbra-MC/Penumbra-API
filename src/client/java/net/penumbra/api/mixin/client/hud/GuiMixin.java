package net.penumbra.api.mixin.client.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Gui;
import net.penumbra.api.impl.client.hud.TickingHudElementsImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(Gui.class)
public abstract class GuiMixin {

    @Inject(method = "onDisconnected", at = @At("TAIL"))
    private void PenumbraApi$resetHudElements(CallbackInfo info) {
        TickingHudElementsImpl.reset();
    }
}