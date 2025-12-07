package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.Message;

import dev.n0fckgway.bot.service.SubscriptionService;
import dev.n0fckgway.bot.telegram.keyboard.Keyboards;

public class UnsubscribeCommand implements BotCommand {

    private final SubscriptionService subscriptionService;
    private final Messenger messenger;

    public UnsubscribeCommand(SubscriptionService subscriptionService, Messenger messenger) {
        this.subscriptionService = subscriptionService;
        this.messenger = messenger;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.CMD_UNSUBSCRIBE, CommandKeys.BTN_UNSUBSCRIBE);
    }

    @Override
    public void handle(Message message) {
        boolean removed = subscriptionService.unsubscribe(message.getChatId());
        String text = removed ? "Вы отписались от уведомлений." : "У вас не было активной подписки.";
        messenger.send(message.getChatId(), text, Keyboards.backButton());
    }
}
