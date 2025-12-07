package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.Message;

import dev.n0fckgway.bot.service.SubscriptionService;
import dev.n0fckgway.bot.telegram.keyboard.Keyboards;

public class SubscribeCommand implements BotCommand {

    private final SubscriptionService subscriptionService;
    private final Messenger messenger;

    public SubscribeCommand(SubscriptionService subscriptionService, Messenger messenger) {
        this.subscriptionService = subscriptionService;
        this.messenger = messenger;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.CMD_SUBSCRIBE, CommandKeys.BTN_SUBSCRIBE);
    }

    @Override
    public void handle(Message message) {
        boolean added = subscriptionService.subscribe(message.getChatId());
        String prefix = added ? "Вы подписаны!" : "Вы уже подписаны.";
        String text = prefix
                + " Теперь я буду отправлять уведомления о новых релевантных новостях (раз в день, если есть обновления)."
                + "\nПример уведомления: 'Новая новость: [Заголовок]. Посмотреть?'";
        messenger.send(message.getChatId(), text, Keyboards.subscribeMenu());
    }
}
