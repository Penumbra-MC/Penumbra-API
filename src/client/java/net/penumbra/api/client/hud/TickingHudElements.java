package net.penumbra.api.client.hud;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.Identifier;
import net.penumbra.api.impl.client.hud.TickingHudElementsImpl;

@Environment(EnvType.CLIENT)
public class TickingHudElements {

    public static <T extends TickingHudElement> T addFirst(Identifier id, T element) {
        return TickingHudElementsImpl.addFirst(id, element);
    }

    public static <T extends TickingHudElement> T addLast(Identifier id, T element) {
        return TickingHudElementsImpl.addLast(id, element);
    }

    public static <T extends TickingHudElement> T attachElementBefore(Identifier beforeThis, Identifier id, T element) {
        return TickingHudElementsImpl.attachElementBefore(beforeThis, id, element);
    }

    public static <T extends TickingHudElement> T attachElementAfter(Identifier afterThis, Identifier id, T element) {
        return TickingHudElementsImpl.attachElementAfter(afterThis, id, element);
    }
}