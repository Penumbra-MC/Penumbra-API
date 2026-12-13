package net.penumbra.api.command;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

public record CommandUtil(String namespace) {

    public static CommandUtil of(String namespace) {
        return new CommandUtil(namespace);
    }

    public int failure(CommandSourceStack source, Component component) {
        source.sendFailure(component);
        return 0;
    }

    public int failure(CommandSourceStack source, String error) {
        return failure(source, translate("failure." + error));
    }

    public int failure(CommandSourceStack source, String prefix, String error, Object... arguments) {
        return failure(source, translate(prefix + ".failure." + error, arguments));
    }

    public int success(CommandSourceStack source, Component component) {
        source.sendSuccess(() -> component, true);
        return 1;
    }

    public int success(CommandSourceStack source, String prefix, Object... arguments) {
        return success(source, translate(prefix + ".success", arguments));
    }

    public int successWithCount(CommandSourceStack source, String prefix, int count) {
        return successWithCount(source, prefix, count, count);
    }

    public int successWithCount(CommandSourceStack source, String prefix, int count, Object... arguments) {
        String suffix = count == 1 ? "single" : "multiple";
        Component text = translate(prefix + ".success." + suffix, arguments);
        source.sendSuccess(() -> text, true);

        return count;
    }

    private Component translate(String key, Object... arguments) {
        return Component.translatable("commands." + namespace + "." + key, arguments);
    }
}