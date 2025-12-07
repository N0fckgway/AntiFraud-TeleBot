package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.Message;

import dev.n0fckgway.bot.telegram.keyboard.Keyboards;

public class SearchPromptCommand implements BotCommand {

    private final Messenger messenger;

    public SearchPromptCommand(Messenger messenger) {
        this.messenger = messenger;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.BTN_ARCHIVE_SEARCH);
    }

    @Override
    public void handle(Message message) {
        String prompt = "Введите ключевое слово (например, 'страхование'). Поиск по кэшу новостей.";
        messenger.send(message.getChatId(), prompt, Keyboards.backButton());
    }
}
