package net.penumbra.api.impl.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.function.Function;
import java.util.function.Predicate;

@Environment(EnvType.CLIENT)
public record TooltipImageProvider(Predicate<ItemStack> canDisplay, Function<ItemStack, ClientTooltipComponent> image) {
}