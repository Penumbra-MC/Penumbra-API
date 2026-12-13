package net.penumbra.api.impl.music;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;
import net.penumbra.api.impl.command.PenumbraCommand;

public final class SkipSongCommand {

    public static final String NAME = "skip_song";

    public static LiteralArgumentBuilder<CommandSourceStack> builder() {
        return Commands.literal(NAME).executes(context -> execute(context.getSource()));
    }

    private static int execute(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerPlayNetworking.send(player, new ClientboundSkipSongPayload());

        return PenumbraCommand.util().success(source, NAME);
    }
}