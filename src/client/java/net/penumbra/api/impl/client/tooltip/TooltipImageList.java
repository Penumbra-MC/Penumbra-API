package net.penumbra.api.impl.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.List;

@Environment(EnvType.CLIENT)
public record TooltipImageList(List<ClientTooltipComponent> images) implements TooltipComponent, ClientTooltipComponent {

    @Override
    public int getHeight(Font font) {
        return images.stream().mapToInt(image -> image.getHeight(font)).sum();
    }

    @Override
    public int getWidth(Font font) {
        return images.stream().mapToInt(image -> image.getWidth(font)).max().getAsInt();
    }

    @Override
    public boolean showTooltipWithItemInHand() {
        return images.stream().anyMatch(ClientTooltipComponent::showTooltipWithItemInHand);
    }

    @Override
    public void extractText(GuiGraphicsExtractor graphics, Font font, int x, int y) {
        int imageY = y;

        for (ClientTooltipComponent image : images) {
            image.extractText(graphics, font, x, imageY);
            imageY += image.getHeight(font);
        }
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        int imageY = y;

        for (ClientTooltipComponent image : images) {
            image.extractImage(font, x, imageY, width, height, graphics);
            imageY += image.getHeight(font);
        }
    }
}