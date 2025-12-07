package dev.n0fckgway.bot.telegram.command;

import java.util.List;
import java.util.stream.Collectors;

import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import dev.n0fckgway.bot.config.BotProperties;

public class KeywordsCommand implements BotCommand {

    private final BotProperties properties;
    private final Messenger messenger;

    public KeywordsCommand(BotProperties properties, Messenger messenger) {
        this.properties = properties;
        this.messenger = messenger;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.CMD_KEYWORDS, CommandKeys.BTN_KEYWORDS);
    }

    @Override
    public void handle(Message message) {
        List<String> keywords = properties.getKeywords();
        String body = keywords == null || keywords.isEmpty()
                ? "Список ключевых слов пуст — сейчас проходят все новости."
                : keywords.stream()
                        .map(this::esc)
                        .collect(Collectors.joining(", "));
        String text = "<b>Ключевые слова фильтра:</b>\n" + body;
        messenger.send(message.getChatId(), text, menuButton());
    }

    private String esc(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private InlineKeyboardMarkup menuButton() {
        return InlineKeyboardMarkup.builder()
                .keyboard(List.of(List.of(
                        InlineKeyboardButton.builder()
                                .text("В меню")
                                .callbackData("MENU")
                                .build())))
                .build();
    }
}
