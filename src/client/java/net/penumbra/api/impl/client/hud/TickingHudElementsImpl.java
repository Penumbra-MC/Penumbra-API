package net.penumbra.api.impl.client.hud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.resources.Identifier;
import net.penumbra.api.PenumbraApi;
import net.penumbra.api.client.hud.TickingHudElement;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Environment(EnvType.CLIENT)
public class TickingHudElementsImpl implements ClientModInitializer {

    private static final Identifier HUD_ELEMENT_TICK_PHASE = PenumbraApi.id("hud_element_tick");

    private static final List<TickingHudElement> HUD_ELEMENTS = new CopyOnWriteArrayList<>();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.addPhaseOrdering(Event.DEFAULT_PHASE, HUD_ELEMENT_TICK_PHASE);
        ClientTickEvents.START_CLIENT_TICK.register(HUD_ELEMENT_TICK_PHASE, _ -> tick());
    }

    public static <T extends TickingHudElement> T addFirst(Identifier id, T element) {
        HudElementRegistry.addFirst(id, element);
        return add(element);
    }

    public static <T extends TickingHudElement> T addLast(Identifier id, T element) {
        HudElementRegistry.addLast(id, element);
        return add(element);
    }

    public static <T extends TickingHudElement> T attachElementBefore(Identifier beforeThis, Identifier id, T element) {
        HudElementRegistry.attachElementBefore(beforeThis, id, element);
        return add(element);
    }

    public static <T extends TickingHudElement> T attachElementAfter(Identifier afterThis, Identifier id, T element) {
        HudElementRegistry.attachElementAfter(afterThis, id, element);
        return add(element);
    }

    public static void reset() {
        HUD_ELEMENTS.forEach(TickingHudElement::reset);
    }

    private static <T extends TickingHudElement> T add(T element) {
        HUD_ELEMENTS.add(element);
        return element;
    }

    private static void tick() {
        for (TickingHudElement element : HUD_ELEMENTS) {
            if (element.shouldTick()) {
                element.tick();
            }
        }
    }
}