package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.Message;

import dev.n0fckgway.bot.telegram.keyboard.Keyboards;

public class StartCommand implements BotCommand {

    public static final String MESSAGE = """
            <b>Привет! Я бот по антифроду для банка.</b>
            Собираю новости с Банка России, СМИ и профильных TG-каналов о:
            • Законодательных нововведениях по мошенничеству
            • Рисковых событиях на рынке (страхование, банки и т.д.)
            • Кейсах и технологиях антифрода
            <i>Что вы хотите?</i>
            Кнопки: [Новости за неделю] [Подписаться на уведомления] [Архив] [Ссылка на канал] [Помощь] [Выход].
            """;

    private final Messenger messenger;

    public StartCommand(Messenger messenger) {
        this.messenger = messenger;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.CMD_START, CommandKeys.BTN_BACK);
    }

    @Override
    public void handle(Message message) {
        messenger.send(message.getChatId(), MESSAGE, Keyboards.mainMenu());
    }
}
