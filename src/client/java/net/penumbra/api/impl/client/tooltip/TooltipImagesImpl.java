package net.penumbra.api.impl.client.tooltip;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.ClientTooltipComponentCallback;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Environment(EnvType.CLIENT)
public class TooltipImagesImpl implements ClientModInitializer {

    private static final List<TooltipImageProvider> PROVIDERS = new CopyOnWriteArrayList<>();

    @Override
    public void onInitializeClient() {
        ClientTooltipComponentCallback.EVENT.register(data -> data instanceof TooltipImageList list ? list : null);
    }

    public static void register(TooltipImageProvider provider) {
        PROVIDERS.add(provider);
    }

    public static Optional<TooltipComponent> addTooltipImages(ItemStack stack, Optional<TooltipComponent> original) {
        List<ClientTooltipComponent> images = new ArrayList<>();

        for (TooltipImageProvider provider : PROVIDERS) {
            if (provider.canDisplay().test(stack)) {
                images.add(provider.image().apply(stack));
            }
        }

        if (images.isEmpty()) {
            return original;
        } else {
            original.map(ClientTooltipComponent::create).ifPresent(images::addFirst);
            return Optional.of(new TooltipImageList(images));
        }
    }
}