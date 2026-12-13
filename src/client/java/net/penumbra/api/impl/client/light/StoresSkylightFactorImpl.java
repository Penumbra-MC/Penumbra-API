package net.penumbra.api.impl.client.light;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.FabricRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.entity.Entity;
import net.penumbra.api.PenumbraApi;
import net.penumbra.api.client.light.StoresSkylightFactor;

@Environment(EnvType.CLIENT)
public class StoresSkylightFactorImpl {

    private static final RenderStateDataKey<Float> SKY_LIGHT_FACTOR = RenderStateDataKey.create(() -> PenumbraApi.id("sky_light_factor").toString());

    public static void extract(Entity entity, EntityRenderState state) {
        if (state instanceof StoresSkylightFactor skylightState) {
            float skyLightFactor = entity.level().environmentAttributes().getValue(EnvironmentAttributes.SKY_LIGHT_FACTOR, entity.position());
            skylightState.setSkyLightFactor(skyLightFactor);
        }
    }

    public static float getSkyLightFactor(FabricRenderState state) {
        return state.getDataOrDefault(SKY_LIGHT_FACTOR, 0.0F);
    }

    public static void setSkyLightFactor(FabricRenderState state, float value) {
        state.setData(SKY_LIGHT_FACTOR, value);
    }
}