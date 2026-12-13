package net.penumbra.api.impl.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.penumbra.api.client.tooltip.TooltipLines;
import net.penumbra.api.client.tooltip.TooltipPosition;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public class TooltipLinesImpl {

    private static final Map<TooltipPosition, List<TooltipLines.Append>> LISTENERS = new ConcurrentHashMap<>();

    public static void register(TooltipPosition position, TooltipLines.Append listener) {
        LISTENERS.computeIfAbsent(position, key -> new CopyOnWriteArrayList<>()).add(listener);
    }

    public static Optional<List<Component>> getLines(Consumer<Component> builder) {
        return builder instanceof TooltipLinesBuilder tooltip ? Optional.of(tooltip.lines()) : Optional.empty();
    }

    public static void collectLines(Consumer<Component> builder, Consumer<TooltipLinesBuilder> addDetails) {
        if (builder instanceof TooltipLinesBuilder tooltip) {
            addDetails.accept(tooltip);
        } else {
            List<Component> lines = new ArrayList<>();
            addDetails.accept(new TooltipLinesBuilder(lines, lines::add));
            lines.forEach(builder);
        }
    }

    public static void appendLines(TooltipPosition position, ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> lines) {
        for (TooltipLines.Append listener : LISTENERS.getOrDefault(position, List.of())) {
            listener.append(stack, context, flag, lines);
        }
    }

    public static void appendDetailLines(TooltipPosition position, ItemStack stack, Item.TooltipContext context, TooltipFlag flag, Consumer<Component> builder) {
        collectLines(builder, tooltip -> appendLines(position, stack, context, flag, tooltip.lines()));
    }
}