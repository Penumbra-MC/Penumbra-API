package net.penumbra.api.client.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.Minecraft;

@Environment(EnvType.CLIENT)
public abstract class TickingHudElement implements HudElement {

    protected final Minecraft minecraft = Minecraft.getInstance();

    public abstract void tick();

    public boolean shouldTick() {
        return !minecraft.isPaused() && minecraft.level != null && minecraft.player != null;
    }

    public void reset() {
    }
}