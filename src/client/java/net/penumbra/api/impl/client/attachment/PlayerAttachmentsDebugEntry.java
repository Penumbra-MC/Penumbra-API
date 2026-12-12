package net.penumbra.api.impl.client.attachment;

import com.google.common.collect.Lists;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.impl.attachment.AttachmentTargetImpl;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class PlayerAttachmentsDebugEntry implements DebugScreenEntry {

    @Override
    public void display(DebugScreenDisplayer displayer, @Nullable Level level, @Nullable LevelChunk clientChunk, @Nullable LevelChunk chunk) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Map<Identifier, List<String>> groups = new HashMap<>();

        if (minecraft.level != null && player != null) {
            Map<AttachmentType<?>, ?> attachments = ((AttachmentTargetImpl) player).fabric_getAttachments();

            if (attachments != null) {
                attachments.forEach((type, value) -> groups.computeIfAbsent(type.identifier().withPath("player_attachments"), _ -> Lists.newArrayList()).add(type.identifier() + ": " + value));
            }
        }

        groups.forEach((group, list) -> {
            list.sort(String::compareTo);
            displayer.addToGroup(group, list);
        });
    }
}