package net.penumbra.api.impl.client.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.penumbra.api.client.tooltip.TooltipColors;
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

    private static final Component SHIFT_HINT = Component.translatable("tooltip.penumbra-api.press_shift").withStyle(TooltipColors.HEADER);

    private static final Map<TooltipPosition, List<TooltipLines.Append>> LISTENERS = new ConcurrentHashMap<>();
    private static final Map<DataComponentType<?>, List<TooltipLines.Append>> BEFORE_COMPONENT_LISTENERS = new ConcurrentHashMap<>();
    private static final Map<DataComponentType<?>, List<TooltipLines.Append>> AFTER_COMPONENT_LISTENERS = new ConcurrentHashMap<>();
    private static final List<HiddenTooltipLines> HIDDEN_LINES = new CopyOnWriteArrayList<>();

    public static void register(TooltipPosition position, TooltipLines.Append listener) {
        LISTENERS.computeIfAbsent(position, key -> new CopyOnWriteArrayList<>()).add(listener);
    }

    public static void registerBefore(DataComponentType<?> type, TooltipLines.Append listener) {
        BEFORE_COMPONENT_LISTENERS.computeIfAbsent(type, key -> new CopyOnWriteArrayList<>()).add(listener);
    }

    public static void registerAfter(DataComponentType<?> type, TooltipLines.Append listener) {
        AFTER_COMPONENT_LISTENERS.computeIfAbsent(type, key -> new CopyOnWriteArrayList<>()).add(listener);
    }

    public static void hide(HiddenTooltipLines hidden) {
        HIDDEN_LINES.add(hidden);
    }

    public static TooltipDisplay hideLines(ItemStack stack, TooltipDisplay original) {
        TooltipDisplay display = original;

        for (HiddenTooltipLines hidden : HIDDEN_LINES) {
            if (hidden.condition().test(stack)) {
                display = display.withHidden(hidden.type(), true);
            }
        }

        return display;
    }

    public static void addHeader(List<Component> lines, Component header, Component... sameSection) {
        List<Component> section = new ArrayList<>(List.of(sameSection));
        section.add(header);

        if (section.stream().map(TooltipLinesImpl::styleHeader).anyMatch(lines::contains)) return;

        if (!lines.contains(CommonComponents.EMPTY)) {
            lines.add(CommonComponents.EMPTY);
        }

        lines.add(styleHeader(header));
    }

    private static Component styleHeader(Component header) {
        return Component.empty().append(header).withStyle(TooltipColors.HEADER);
    }

    public static void addOnShift(List<Component> lines, boolean shiftOnly, Consumer<List<Component>> info) {
        if (!shiftOnly || isShiftDown()) {
            info.accept(lines);
        } else {
            lines.add(SHIFT_HINT.copy());
        }
    }

    public static boolean isShiftDown() {
        return RenderSystem.isOnRenderThread() && Minecraft.getInstance().hasShiftDown();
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
        runListeners(LISTENERS.getOrDefault(position, List.of()), stack, context, flag, lines);
    }

    public static void appendDetailLines(TooltipPosition position, ItemStack stack, Item.TooltipContext context, TooltipFlag flag, Consumer<Component> builder) {
        collectLines(builder, tooltip -> appendLines(position, stack, context, flag, tooltip.lines()));
    }

    public static void appendAroundComponent(DataComponentType<?> type, ItemStack stack, Item.TooltipContext context, TooltipFlag flag, Consumer<Component> builder, Consumer<TooltipLinesBuilder> addComponentLines) {
        collectLines(builder, tooltip -> {
            List<Component> lines = tooltip.lines();
            int start = lines.size();

            addComponentLines.accept(tooltip);

            if (lines.size() > start) {
                runListeners(BEFORE_COMPONENT_LISTENERS.getOrDefault(type, List.of()), stack, context, flag, lines.subList(0, start));
                runListeners(AFTER_COMPONENT_LISTENERS.getOrDefault(type, List.of()), stack, context, flag, lines);
            }
        });
    }

    private static void runListeners(List<TooltipLines.Append> listeners, ItemStack stack, Item.TooltipContext context, TooltipFlag flag, List<Component> lines) {
        for (TooltipLines.Append listener : listeners) {
            listener.append(stack, context, flag, lines);
        }
    }
}