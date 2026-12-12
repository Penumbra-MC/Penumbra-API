package net.penumbra.api.gamerule;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRule;

public record SyncedGameRule<T>(GameRule<T> rule, AttachmentType<T> attachment) {

    public static <T> SyncedGameRule<T> of(GameRule<T> rule, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        AttachmentType<T> attachment = AttachmentRegistry.create(BuiltInRegistries.GAME_RULE.getKey(rule), builder -> builder.syncWith(streamCodec, AttachmentSyncPredicate.all()));
        SyncedGameRule<T> synced = new SyncedGameRule<>(rule, attachment);

        ServerLifecycleEvents.SERVER_STARTED.register(synced::sync);
        GameRuleEvents.changeCallback(rule).register((_, server) -> synced.sync(server));

        return synced;
    }

    public T get(Level level) {
        if (level instanceof ServerLevel server) {
            return server.getGameRules().get(rule);
        } else {
            return level.globalAttachments().getAttachedOrElse(attachment, rule.defaultValue());
        }
    }

    private void sync(MinecraftServer server) {
        server.globalAttachments().setAttached(attachment, server.getGameRules().get(rule));
    }
}