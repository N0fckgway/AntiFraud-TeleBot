package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.Message;

import dev.n0fckgway.bot.telegram.keyboard.Keyboards;

public class ArchiveMenuCommand implements BotCommand {

    private final Messenger messenger;

    public ArchiveMenuCommand(Messenger messenger) {
        this.messenger = messenger;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.CMD_ARCHIVE, CommandKeys.BTN_ARCHIVE);
    }

    @Override
    public void handle(Message message) {
        messenger.send(message.getChatId(), "Архив новостей. Выберите период:", Keyboards.archiveMenu());
    }
}
