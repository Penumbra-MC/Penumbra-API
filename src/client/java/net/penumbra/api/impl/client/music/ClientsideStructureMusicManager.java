package net.penumbra.api.impl.client.music;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.Music;
import net.minecraft.world.attribute.BackgroundMusic;
import net.minecraft.world.level.Level;
import net.penumbra.api.PenumbraApi;
import net.penumbra.api.impl.music.ClientboundSkipSongPayload;
import net.penumbra.api.impl.music.StructureMusicAttachments;
import net.penumbra.api.music.StructureMusic;
import net.penumbra.api.music.StructureMusicRegistries;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

@Environment(EnvType.CLIENT)
public class ClientsideStructureMusicManager implements ClientModInitializer {

    public static final int FADE_OUT_TIME = 5 * 20;

    @Override
    public void onInitializeClient() {
        DebugScreenEntries.register(PenumbraApi.id("server_structure_music"), new ServerStructureMusicDebugEntry());
        ClientPlayNetworking.registerGlobalReceiver(ClientboundSkipSongPayload.TYPE, ClientsideStructureMusicManager::receiveSkipSongPayload);
    }

    public static Optional<Music> selectStructureMusic(LocalPlayer player, boolean creative, boolean underwater) {
        Identifier structure = player.getAttached(StructureMusicAttachments.CURRENT_STRUCTURE);

        if (structure != null) {
            Registry<StructureMusic> registry = player.level().registryAccess().lookupOrThrow(StructureMusicRegistries.STRUCTURE_MUSIC);

            for (StructureMusic entry : registry) {
                if (entry.permittedStructures().contains(structure)) {
                    Optional<Music> selected = entry.music().select(creative, underwater);

                    if (selected.isPresent()) return selected;
                }
            }
        }

        return Optional.empty();
    }

    public static boolean shouldFadeMusic(ClientLevel level, SoundInstance currentMusic, @Nullable Music situational) {
        Identifier currentSound = currentMusic.getIdentifier();
        boolean structureSituational = situational != null && isStructureMusic(level, situational.sound().value().location());

        if (structureSituational) {
            return !currentSound.equals(situational.sound().value().location());
        } else {
            return isStructureMusic(level, currentSound);
        }
    }

    public static boolean isStructureMusic(Level level, Identifier sound) {
        Registry<StructureMusic> registry = level.registryAccess().lookupOrThrow(StructureMusicRegistries.STRUCTURE_MUSIC);

        for (StructureMusic entry : registry) {
            BackgroundMusic music = entry.music();

            if (matchesSound(music.defaultMusic(), sound)) return true;
            if (matchesSound(music.creativeMusic(), sound)) return true;
            if (matchesSound(music.underwaterMusic(), sound)) return true;
        }

        return false;
    }

    private static boolean matchesSound(Optional<Music> music, Identifier sound) {
        return music.isPresent() && music.get().sound().value().location().equals(sound);
    }

    private static void receiveSkipSongPayload(ClientboundSkipSongPayload payload, ClientPlayNetworking.Context context) {
        Minecraft minecraft = context.client();
        minecraft.execute(minecraft.getMusicManager()::stopPlaying);
    }
}