package net.penumbra.api.impl.music;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.ChunkPos;
import net.penumbra.api.PenumbraApi;

import java.util.function.Consumer;

public class StructureMusicAttachments {

    public static final AttachmentType<Identifier> CURRENT_STRUCTURE = register(
            "current_structure",
            builder -> builder.syncWith(Identifier.STREAM_CODEC, AttachmentSyncPredicate.targetOnly()).persistent(Identifier.CODEC)
    );

    public static final AttachmentType<ChunkPos> CURRENT_STRUCTURE_START = register(
            "current_structure_start",
            builder -> builder.persistent(ChunkPos.CODEC)
    );

    public static final AttachmentType<Identifier> PENDING_STRUCTURE = register(
            "pending_structure",
            builder -> builder.persistent(Identifier.CODEC)
    );

    public static final AttachmentType<Integer> PENDING_STRUCTURE_TICKS = register(
            "pending_structure_ticks",
            builder -> builder.persistent(Codec.INT)
    );

    private static <A> AttachmentType<A> register(String name, Consumer<AttachmentRegistry.Builder<A>> consumer) {
        return AttachmentRegistry.create(PenumbraApi.id(name), consumer);
    }
}