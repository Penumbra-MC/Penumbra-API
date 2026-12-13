package net.penumbra.api.impl.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public record TooltipLinesBuilder(List<Component> lines, Consumer<Component> builder) implements Consumer<Component> {

    @Override
    public void accept(Component line) {
        builder.accept(line);
    }
}