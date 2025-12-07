package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.Message;

import dev.n0fckgway.bot.telegram.keyboard.Keyboards;

public class NotificationExampleCommand implements BotCommand {

    private final Messenger messenger;

    public NotificationExampleCommand(Messenger messenger) {
        this.messenger = messenger;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.BTN_SUBSCRIBE_EXAMPLE);
    }

    @Override
    public void handle(Message message) {
        String text = """
                <b>Утро. Антифрод-дайджест | 11 ноября</b>
                1) ЦБ запретил «серые» СБП-переводы — мошенники теряют 1.2 млрд в месяц. cbr.ru/press/12345
                2) ИИ поймал 92% фрода в страховании — кейс от «АльфаСтрахование» — уже в проде. rbc.ru/tech/67890
                3) ...
                <i>#антифрод</i>
                """;
        messenger.send(message.getChatId(), text, Keyboards.subscribeMenu());
    }
}
