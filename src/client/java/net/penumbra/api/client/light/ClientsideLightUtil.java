package net.penumbra.api.client.light;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.LevelAccessor;

@Environment(EnvType.CLIENT)
public class ClientsideLightUtil {

    public static int scaledLight(float factor) {
        return LightCoordsUtil.pack((int) (15.0F * factor), 15);
    }

    public static int lightCoordsAt(LevelAccessor level, BlockPos pos) {
        return effectiveLightCoords(LevelRenderer.getLightCoords(level, pos), level.environmentAttributes().getValue(EnvironmentAttributes.SKY_LIGHT_FACTOR, pos));
    }

    public static float lightBrightnessAt(LevelAccessor level, BlockPos pos) {
        return lightBrightness(LevelRenderer.getLightCoords(level, pos), level.environmentAttributes().getValue(EnvironmentAttributes.SKY_LIGHT_FACTOR, pos));
    }

    public static float lightBrightness(int lightCoords, float skyLightFactor) {
        int packed = effectiveLightCoords(lightCoords, skyLightFactor);
        int block = LightCoordsUtil.block(packed);
        int sky = LightCoordsUtil.sky(packed);

        return Math.max(block / 15.0F, sky / 15.0F);
    }

    public static int effectiveLightCoords(int lightCoords, float skyLightFactor) {
        int block = LightCoordsUtil.block(lightCoords);
        int sky = LightCoordsUtil.sky(lightCoords);
        int finalSky = (int) (sky * skyLightFactor);

        return LightCoordsUtil.pack(block, finalSky);
    }
}