package net.penumbra.api.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.penumbra.api.impl.client.tooltip.HiddenTooltipLines;
import net.penumbra.api.impl.client.tooltip.TooltipLinesImpl;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;

@Environment(EnvType.CLIENT)
public class TooltipLines {

    public static void register(TooltipPosition position, Append listener) {
        TooltipLinesImpl.register(position, listener);
    }

    public static void hide(DataComponentType<?> type, Predicate<ItemStack> condition) {
        TooltipLinesImpl.hide(new HiddenTooltipLines(type, condition));
    }

    public static Optional<List<Component>> getLines(Consumer<Component> builder) {
        return TooltipLinesImpl.getLines(builder);
    }

    @FunctionalInterface
    public interface Append {
        void append(ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> lines);
    }
}