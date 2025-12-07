package dev.n0fckgway.bot.telegram.command;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;

public interface Messenger {
    void send(long chatId, String text, ReplyKeyboard keyboard);

    default void edit(long chatId, int messageId, String text, InlineKeyboardMarkup keyboard) {
    }
}
