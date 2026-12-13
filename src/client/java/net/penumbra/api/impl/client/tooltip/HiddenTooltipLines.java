package net.penumbra.api.impl.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

@Environment(EnvType.CLIENT)
public record HiddenTooltipLines(DataComponentType<?> type, Predicate<ItemStack> condition) {
}