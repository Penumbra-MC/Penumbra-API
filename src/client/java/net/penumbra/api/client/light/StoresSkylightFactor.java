package net.penumbra.api.client.light;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.penumbra.api.impl.client.light.StoresSkylightFactorImpl;

@Environment(EnvType.CLIENT)
public interface StoresSkylightFactor extends FabricRenderState {

    default float skyLightFactor() {
        return StoresSkylightFactorImpl.getSkyLightFactor(this);
    }

    default void setSkyLightFactor(float value) {
        StoresSkylightFactorImpl.setSkyLightFactor(this, value);
    }
}