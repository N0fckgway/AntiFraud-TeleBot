package dev.n0fckgway.bot.telegram.command;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.telegram.telegrambots.meta.api.objects.Message;

public class CommandRunner {

    private final Map<String, BotCommand> handlers = new HashMap<>();

    public CommandRunner(List<BotCommand> commands) {
        commands.forEach(this::register);
    }

    public boolean run(String command, Message message) {
        BotCommand handler = handlers.get(normalize(command));
        if (handler == null) {
            return false;
        }
        handler.handle(message);
        return true;
    }

    private void register(BotCommand command) {
        command.keys().forEach(key -> handlers.put(normalize(key), command));
    }

    private String normalize(String command) {
        return command == null ? "" : command.trim().toLowerCase(Locale.ROOT);
    }
}
