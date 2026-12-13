package net.penumbra.api.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;

@Environment(EnvType.CLIENT)
public class TooltipColors {

    public static final ChatFormatting HEADER = ChatFormatting.GRAY;
    public static final ChatFormatting INFO = ChatFormatting.DARK_GRAY;
    public static final ChatFormatting VALUE = ChatFormatting.BLUE;
}