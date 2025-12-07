package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.Message;

public interface BotCommand {

    List<String> keys();

    void handle(Message message);
}
