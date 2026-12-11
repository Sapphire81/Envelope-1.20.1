package io.github.mortuusars.envelope.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.mortuusars.envelope.world.item.component.SealLock;
import net.minecraft.commands.CommandSourceStack;

public class SealLockArgument implements ArgumentType<SealLock> {
    public static SealLockArgument sealLock() {
        return new SealLockArgument();
    }

    public static SealLock getSealLock(CommandContext<CommandSourceStack> context, String name) {
        return context.getArgument(name, SealLock.class);
    }

    @Override
    public SealLock parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();

        while (reader.canRead() && !Character.isWhitespace(reader.peek())) {
            reader.skip();
        }

        String text = reader.getString().substring(start, reader.getCursor());
        var parsed = SealLock.parse(text);
        if (parsed.result().isPresent()) return parsed.result().orElseThrow();
        reader.setCursor(start);
        throw new com.mojang.brigadier.exceptions.DynamicCommandExceptionType(error ->
                net.minecraft.network.chat.Component.literal(error.toString()))
                .createWithContext(reader, parsed.error().map(error -> error.message()).orElse("Invalid seal lock"));
    }
}
