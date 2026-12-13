package net.penumbra.api.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public enum TooltipPosition {
    AFTER_NAME,
    AFTER_HOVER_TEXT,
    BEFORE_ADVANCED_DETAILS
}