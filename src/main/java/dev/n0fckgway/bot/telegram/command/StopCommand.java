package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.Message;

public class StopCommand implements BotCommand {

    private final Messenger messenger;

    public StopCommand(Messenger messenger) {
        this.messenger = messenger;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.CMD_STOP, CommandKeys.BTN_EXIT);
    }

    @Override
    public void handle(Message message) {
        messenger.send(message.getChatId(), "До свидания! Если нужно, вернитесь с /start.", null);
    }
}
