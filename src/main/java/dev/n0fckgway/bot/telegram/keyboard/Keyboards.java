package dev.n0fckgway.bot.telegram.keyboard;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import dev.n0fckgway.bot.telegram.command.CommandKeys;

public final class Keyboards {

    private Keyboards() {
    }

    public static ReplyKeyboardMarkup mainMenu() {
        KeyboardRow first = row(CommandKeys.BTN_NEWS, CommandKeys.BTN_SUBSCRIBE);
        KeyboardRow second = row(CommandKeys.BTN_ARCHIVE, CommandKeys.BTN_CHANNEL);
        KeyboardRow third = row(CommandKeys.BTN_HELP, CommandKeys.BTN_EXIT);
        return ReplyKeyboardMarkup.builder()
                .keyboard(List.of(first, second, third))
                .resizeKeyboard(true)
                .build();
    }

    public static ReplyKeyboardMarkup archiveMenu() {
        KeyboardRow first = row(CommandKeys.BTN_ARCHIVE_MONTH, CommandKeys.BTN_ARCHIVE_QUARTER);
        KeyboardRow second = row(CommandKeys.BTN_ARCHIVE_ALL, CommandKeys.BTN_ARCHIVE_SEARCH);
        KeyboardRow third = row(CommandKeys.BTN_KEYWORDS, CommandKeys.BTN_BACK);
        return ReplyKeyboardMarkup.builder()
                .keyboard(List.of(first, second, third))
                .resizeKeyboard(true)
                .build();
    }

    public static ReplyKeyboardMarkup backButton() {
        KeyboardRow row = row(CommandKeys.BTN_BACK);
        return ReplyKeyboardMarkup.builder()
                .keyboard(List.of(row))
                .resizeKeyboard(true)
                .build();
    }

    public static ReplyKeyboardMarkup subscribeMenu() {
        KeyboardRow first = row(CommandKeys.BTN_SUBSCRIBE_EXAMPLE, CommandKeys.BTN_UNSUBSCRIBE);
        KeyboardRow second = row(CommandKeys.BTN_BACK);
        return ReplyKeyboardMarkup.builder()
                .keyboard(List.of(first, second))
                .resizeKeyboard(true)
                .build();
    }

    private static KeyboardRow row(String... buttons) {
        KeyboardRow row = new KeyboardRow();
        for (String button : buttons) {
            row.add(new KeyboardButton(button));
        }
        return row;
    }
}
