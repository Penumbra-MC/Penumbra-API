package net.penumbra.api.impl.client.attachment;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.penumbra.api.PenumbraApi;

@Environment(EnvType.CLIENT)
public class AttachmentDebugScreenEntries implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        DebugScreenEntries.register(PenumbraApi.id("player_attachments"), new PlayerAttachmentsDebugEntry());
    }
}