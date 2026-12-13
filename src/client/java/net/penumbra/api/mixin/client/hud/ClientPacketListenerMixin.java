package net.penumbra.api.mixin.client.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.penumbra.api.impl.client.hud.TickingHudElementsImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {

    @Inject(method = "handleRespawn", at = @At("TAIL"))
    private void PenumbraApi$resetHudElementsOnRespawn(ClientboundRespawnPacket packet, CallbackInfo info) {
        if (packet.dataToKeep() == 0) {
            TickingHudElementsImpl.reset();
        }
    }
}