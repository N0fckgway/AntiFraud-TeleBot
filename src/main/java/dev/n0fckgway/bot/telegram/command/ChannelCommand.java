package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.springframework.util.StringUtils;
import org.telegram.telegrambots.meta.api.objects.Message;

import dev.n0fckgway.bot.config.BotProperties;
import dev.n0fckgway.bot.telegram.keyboard.Keyboards;

public class ChannelCommand implements BotCommand {

    private final BotProperties properties;
    private final Messenger messenger;

    public ChannelCommand(BotProperties properties, Messenger messenger) {
        this.properties = properties;
        this.messenger = messenger;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.BTN_CHANNEL);
    }

    @Override
    public void handle(Message message) {
        String channelUrl = StringUtils.hasText(properties.getChannelUrl())
                ? properties.getChannelUrl()
                : "https://t.me/antifraud_news_bot";
        messenger.send(message.getChatId(), "<b>Ссылка на канал:</b> " + channelUrl, Keyboards.backButton());
    }
}
