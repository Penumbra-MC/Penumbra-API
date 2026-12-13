package net.penumbra.api.impl.music;

import com.google.common.reflect.Reflection;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.penumbra.api.attachment.AttachmentCounter;
import net.penumbra.api.music.StructureMusic;
import net.penumbra.api.music.StructureMusicRegistries;

import java.util.Optional;

/*
    Credit to FusionSwarly for developing the original functionality
    https://github.com/FusionSwarly/structure-music
 */
public class StructureMusicManager implements ModInitializer {

    public static final AttachmentCounter<Integer> PENDING_STRUCTURE_TICKS = AttachmentCounter.ofInt(StructureMusicAttachments.PENDING_STRUCTURE_TICKS).build();

    public static final int STRUCTURE_UPDATE_INTERVAL = 60;
    private static final int STRUCTURE_LEAVE_RADIUS = 64;

    private static final Identifier NONE = Identifier.withDefaultNamespace("none");

    @Override
    public void onInitialize() {
        Reflection.initialize(StructureMusicRegistries.class);
        PayloadTypeRegistry.clientboundPlay().register(ClientboundSkipSongPayload.TYPE, ClientboundSkipSongPayload.STREAM_CODEC);

        ServerTickEvents.START_SERVER_TICK.register(server -> server.getPlayerList().getPlayers().forEach(player -> tick(server, player)));
        ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register((player, _, _) -> resetStructures(player));

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, _) -> {
            if (entity instanceof ServerPlayer player) {
                resetStructures(player);
            }
        });
    }

    public static Identifier getCurrentStructure(Player player) {
        return player.getAttachedOrElse(StructureMusicAttachments.CURRENT_STRUCTURE, NONE);
    }

    private static void tick(MinecraftServer server, ServerPlayer player) {
        if (!player.isAlive()) return;

        tickPendingStructure(player);

        if (server.getTickCount() % STRUCTURE_UPDATE_INTERVAL == 0) {
            scanStructure(player);
        }
    }

    private static void tickPendingStructure(ServerPlayer player) {
        if (!PENDING_STRUCTURE_TICKS.has(player)) return;

        PENDING_STRUCTURE_TICKS.decrement(player);

        if (!PENDING_STRUCTURE_TICKS.has(player)) {
            StructureStart start = findStructureStart(player);
            Identifier structure = getStructureId(player.level(), start);
            Identifier pending = player.getAttached(StructureMusicAttachments.PENDING_STRUCTURE);

            if (structure.equals(pending)) {
                setCurrentStructure(player, structure, start);
            }

            player.removeAttached(StructureMusicAttachments.PENDING_STRUCTURE);
        }
    }

    private static void scanStructure(ServerPlayer player) {
        Identifier structure = getStructureId(player.level(), findStructureStart(player));

        if (player.hasAttached(StructureMusicAttachments.CURRENT_STRUCTURE) && !structure.equals(getCurrentStructure(player)) && !isNearCurrentStructure(player)) {
            removeCurrentStructure(player);
        }

        updatePendingStructure(player, structure);
    }

    private static void updatePendingStructure(ServerPlayer player, Identifier structure) {
        if (structure.equals(getCurrentStructure(player))) {
            clearPendingStructure(player);
            return;
        }

        Identifier pending = player.getAttached(StructureMusicAttachments.PENDING_STRUCTURE);

        if (pending == null || !pending.equals(structure)) {
            player.setAttached(StructureMusicAttachments.PENDING_STRUCTURE, structure);
            PENDING_STRUCTURE_TICKS.set(player, 60 * 20);
        }
    }

    private static void setCurrentStructure(ServerPlayer player, Identifier structure, StructureStart start) {
        if (structure.equals(NONE)) {
            removeCurrentStructure(player);
        } else {
            player.setAttached(StructureMusicAttachments.CURRENT_STRUCTURE, structure);
            player.setAttached(StructureMusicAttachments.CURRENT_STRUCTURE_START, start.getChunkPos());
        }
    }

    private static void removeCurrentStructure(ServerPlayer player) {
        player.removeAttached(StructureMusicAttachments.CURRENT_STRUCTURE);
        player.removeAttached(StructureMusicAttachments.CURRENT_STRUCTURE_START);
    }

    private static void clearPendingStructure(ServerPlayer player) {
        player.removeAttached(StructureMusicAttachments.PENDING_STRUCTURE);
        PENDING_STRUCTURE_TICKS.remove(player);
    }

    private static void resetStructures(ServerPlayer player) {
        removeCurrentStructure(player);
        clearPendingStructure(player);
    }

    private static boolean isNearCurrentStructure(ServerPlayer player) {
        ServerLevel level = player.level();
        ChunkPos startPos = player.getAttached(StructureMusicAttachments.CURRENT_STRUCTURE_START);
        Optional<Structure> structure = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getOptional(getCurrentStructure(player));

        if (startPos != null && structure.isPresent()) {
            ChunkAccess chunk = level.getChunk(startPos.x(), startPos.z(), ChunkStatus.STRUCTURE_STARTS, false);

            if (chunk != null) {
                StructureStart start = chunk.getStartForStructure(structure.get());

                if (start == null || !start.getBoundingBox().inflatedBy(STRUCTURE_LEAVE_RADIUS).isInside(player.blockPosition())) {
                    return false;
                }

                for (StructurePiece piece : start.getPieces()) {
                    if (piece.getBoundingBox().inflatedBy(STRUCTURE_LEAVE_RADIUS).isInside(player.blockPosition())) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private static StructureStart findStructureStart(ServerPlayer player) {
        ServerLevel level = player.level();
        Registry<StructureMusic> registry = level.registryAccess().lookupOrThrow(StructureMusicRegistries.STRUCTURE_MUSIC);

        if (registry.size() == 0) {
            return StructureStart.INVALID_START;
        } else {
            return level.structureManager().getStructureWithPieceAt(
                    player.blockPosition(),
                    holder -> holder.unwrapKey().map(key -> hasStructureMusic(registry, key.identifier())).orElse(false)
            );
        }
    }

    private static boolean hasStructureMusic(Registry<StructureMusic> registry, Identifier structure) {
        for (StructureMusic entry : registry) {
            if (entry.permittedStructures().contains(structure)) {
                return true;
            }
        }

        return false;
    }

    private static Identifier getStructureId(ServerLevel level, StructureStart start) {
        if (start.isValid()) {
            Identifier key = level.registryAccess().lookupOrThrow(Registries.STRUCTURE).getKey(start.getStructure());

            if (key != null) {
                return key;
            }
        }

        return NONE;
    }
}