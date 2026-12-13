package net.penumbra.api.impl.command;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.minecraft.commands.Commands;
import net.minecraft.server.permissions.PermissionLevel;
import net.penumbra.api.PenumbraApi;
import net.penumbra.api.command.CommandUtil;
import net.penumbra.api.impl.music.SkipSongCommand;

public class PenumbraCommand implements ModInitializer {

    private static final CommandUtil UTIL = CommandUtil.of(PenumbraApi.MOD_ID);

    public static CommandUtil util() {
        return UTIL;
    }

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, _, _) -> dispatcher.register(
                Commands.literal("penumbra").requires(PermissionPredicates.require(PenumbraApi.id("command"), PermissionLevel.GAMEMASTERS))
                        .then(SkipSongCommand.builder())
        ));
    }
}