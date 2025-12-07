package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.Message;

import dev.n0fckgway.bot.telegram.keyboard.Keyboards;

public class HelpCommand implements BotCommand {

    private final Messenger messenger;

    public HelpCommand(Messenger messenger) {
        this.messenger = messenger;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.CMD_HELP, CommandKeys.BTN_HELP);
    }

    @Override
    public void handle(Message message) {
        String text = """
                <b>Команды</b>
                /start — меню
                /news — новости за неделю
                /archive — архив
                /subscribe — подписка
                /unsubscribe — отписка
                /keywords — список ключевых слов
                /stop — выход
                <i>Источники: CBR, RBC, TASS , TG-каналы (например, @tass_agency).</i>
                """;
        messenger.send(message.getChatId(), text, Keyboards.backButton());
    }
}
