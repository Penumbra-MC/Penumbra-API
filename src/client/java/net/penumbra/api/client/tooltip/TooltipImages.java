package net.penumbra.api.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.penumbra.api.impl.client.tooltip.TooltipImageProvider;
import net.penumbra.api.impl.client.tooltip.TooltipImagesImpl;

import java.util.function.Function;
import java.util.function.Predicate;

@Environment(EnvType.CLIENT)
public class TooltipImages {

    public static void register(Predicate<ItemStack> canDisplay, Function<ItemStack, ClientTooltipComponent> image) {
        TooltipImagesImpl.register(new TooltipImageProvider(canDisplay, image));
    }
}