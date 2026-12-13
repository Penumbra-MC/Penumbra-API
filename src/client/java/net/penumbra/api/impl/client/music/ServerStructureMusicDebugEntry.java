package net.penumbra.api.impl.client.music;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.penumbra.api.PenumbraApi;
import net.penumbra.api.impl.music.StructureMusicAttachments;
import net.penumbra.api.impl.music.StructureMusicManager;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class ServerStructureMusicDebugEntry implements DebugScreenEntry {

    private static final Identifier GROUP = PenumbraApi.id("structure_music");

    @Override
    public void display(DebugScreenDisplayer displayer, @Nullable Level level, @Nullable LevelChunk clientChunk, @Nullable LevelChunk chunk) {
        if (level == null || level.getServer() == null) return;

        MinecraftServer server = level.getServer();
        List<String> list = new ArrayList<>();

        int ticksUntilUpdate = StructureMusicManager.STRUCTURE_UPDATE_INTERVAL - server.getTickCount() % StructureMusicManager.STRUCTURE_UPDATE_INTERVAL;

        list.add("Next structure update: " + ticksUntilUpdate + " ticks");
        list.add(ChatFormatting.UNDERLINE + "All Players");

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            String value = player.getPlainTextName() + ": " + StructureMusicManager.getCurrentStructure(player);
            Identifier pending = player.getAttached(StructureMusicAttachments.PENDING_STRUCTURE);

            if (pending != null) {
                value += " | " + pending + " in " + (StructureMusicManager.PENDING_STRUCTURE_TICKS.get(player) / 20) + "s";
            }

            list.add(value);
        }

        displayer.addToGroup(GROUP, list);
    }
}