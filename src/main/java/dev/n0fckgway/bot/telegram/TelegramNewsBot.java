package dev.n0fckgway.bot.telegram;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageText;

import dev.n0fckgway.bot.config.BotProperties;
import dev.n0fckgway.bot.model.NewsItem;
import dev.n0fckgway.bot.service.NewsFormatter;
import dev.n0fckgway.bot.service.NewsService;
import dev.n0fckgway.bot.service.SubscriptionService;
import dev.n0fckgway.bot.telegram.command.ArchiveMenuCommand;
import dev.n0fckgway.bot.telegram.command.ArchiveRangeCommand;
import dev.n0fckgway.bot.telegram.command.BotCommand;
import dev.n0fckgway.bot.telegram.command.ChannelCommand;
import dev.n0fckgway.bot.telegram.command.CommandRunner;
import dev.n0fckgway.bot.telegram.command.HelpCommand;
import dev.n0fckgway.bot.telegram.command.KeywordsCommand;
import dev.n0fckgway.bot.telegram.command.Messenger;
import dev.n0fckgway.bot.telegram.command.NotificationExampleCommand;
import dev.n0fckgway.bot.telegram.command.SearchPromptCommand;
import dev.n0fckgway.bot.telegram.command.StartCommand;
import dev.n0fckgway.bot.telegram.command.StopCommand;
import dev.n0fckgway.bot.telegram.command.SubscribeCommand;
import dev.n0fckgway.bot.telegram.command.UnsubscribeCommand;
import dev.n0fckgway.bot.telegram.command.WeeklyNewsCommand;
import dev.n0fckgway.bot.telegram.keyboard.Keyboards;
import dev.n0fckgway.bot.telegram.pagination.NewsPaginationService;

@Component
public class TelegramNewsBot extends TelegramLongPollingBot {

    private static final Logger log = LoggerFactory.getLogger(TelegramNewsBot.class);
    private static final String CB_NOTIFY_YES = "NOTIFY:YES";
    private static final String CB_NOTIFY_NO = "NOTIFY:NO";
    private static final String CB_NOTIFY_UNSUB = "NOTIFY:UNSUB";

    private final BotProperties properties;
    private final NewsService newsService;
    private final NewsFormatter newsFormatter;
    private final SubscriptionService subscriptionService;
    private final CommandRunner commandRunner;
    private final NewsPaginationService paginationService;

    public TelegramNewsBot(BotProperties properties,
            NewsService newsService,
            NewsFormatter newsFormatter,
            SubscriptionService subscriptionService) {
        this.properties = properties;
        this.newsService = newsService;
        this.newsFormatter = newsFormatter;
        this.subscriptionService = subscriptionService;
        Messenger messenger = new Messenger() {
            @Override
            public void send(long chatId, String text, ReplyKeyboard keyboard) {
                sendMessage(chatId, text, keyboard);
            }

            @Override
            public void edit(long chatId, int messageId, String text, InlineKeyboardMarkup keyboard) {
                editMessage(chatId, messageId, text, keyboard);
            }
        };
        this.paginationService = new NewsPaginationService(newsService, newsFormatter, properties, messenger);
        List<BotCommand> commands = List.of(
                new StartCommand(messenger),
                new WeeklyNewsCommand(paginationService),
                new SubscribeCommand(subscriptionService, messenger),
                new NotificationExampleCommand(messenger),
                new UnsubscribeCommand(subscriptionService, messenger),
                new ArchiveMenuCommand(messenger),
                new ArchiveRangeCommand(paginationService),
                new SearchPromptCommand(messenger),
                new ChannelCommand(properties, messenger),
                new KeywordsCommand(properties, messenger),
                new HelpCommand(messenger),
                new StopCommand(messenger));
        this.commandRunner = new CommandRunner(commands);
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasCallbackQuery()) {
            handleCallback(update);
            return;
        }
        if (update.hasMessage() && update.getMessage().hasText()) {
            handleMessage(update.getMessage());
        }
    }

    private void handleMessage(Message message) {
        String text = message.getText();
        if (!StringUtils.hasText(text)) {
            return;
        }
        String normalized = text.trim();
        if (commandRunner.run(normalized, message)) {
            return;
        }
        paginationService.sendSearch(message.getChatId(), normalized, 0);
    }

    private void handleCallback(Update update) {
        var callback = update.getCallbackQuery();
        if (callback == null || callback.getData() == null) {
            return;
        }
        long chatId = callback.getMessage().getChatId();
        int messageId = callback.getMessage().getMessageId();
        if (handleNotificationCallback(chatId, messageId, callback.getData())) {
            return;
        }
        paginationService.handleCallback(chatId, messageId, callback.getData());
    }

    private boolean handleNotificationCallback(long chatId, int messageId, String data) {
        switch (data) {
            case CB_NOTIFY_YES -> {
                paginationService.sendWeekly(chatId, 0);
                return true;
            }
            case CB_NOTIFY_NO -> {
                sendMessage(chatId, "Ок, если что — жмите /start или кнопки ниже.", Keyboards.mainMenu());
                return true;
            }
            case CB_NOTIFY_UNSUB -> {
                boolean removed = subscriptionService.unsubscribe(chatId);
                String text = removed ? "Вы отписались от уведомлений." : "У вас не было активной подписки.";
                editMessage(chatId, messageId, text, null);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    public void broadcastNotification(String text) {
        Set<Long> subscribers = subscriptionService.listSubscribers();
        if (subscribers.isEmpty()) {
            return;
        }
        InlineKeyboardMarkup markup = InlineKeyboardMarkup.builder()
                .keyboard(List.of(
                        List.of(
                                InlineKeyboardButton.builder().text("Да").callbackData(CB_NOTIFY_YES).build(),
                                InlineKeyboardButton.builder().text("Нет").callbackData(CB_NOTIFY_NO).build()),
                        List.of(InlineKeyboardButton.builder().text("Отписаться").callbackData(CB_NOTIFY_UNSUB).build())))
                .build();
        subscribers.forEach(chatId -> sendMessage(chatId, text, markup));
    }

    public void broadcastNotification(NewsItem news) {
        if (news == null) {
            return;
        }
        String text = "<b>Новая новость по антифроду:</b>\n" + esc(news.getTitle())
                + "\n" + esc(news.getLink()) + "\n#антифрод";
        broadcastNotification(text);
    }

    private void sendMessage(long chatId, String text, ReplyKeyboard keyboardMarkup) {
        List<String> chunks = splitMessage(text, 3800);
        for (int i = 0; i < chunks.size(); i++) {
            SendMessage sendMessage = SendMessage.builder()
                    .chatId(chatId)
                    .text(chunks.get(i))
                    .replyMarkup(i == 0 ? keyboardMarkup : null)
                    .parseMode("HTML")
                    .build();
            try {
                execute(sendMessage);
            } catch (TelegramApiException e) {
                if (isBlockedError(e)) {
                    log.debug("Skip sending to {}: bot blocked or chat not found", chatId);
                    return;
                }
                log.warn("Failed to send message to {}: {}", chatId, e.getMessage());
            }
        }
    }

    private void editMessage(long chatId, int messageId, String text, InlineKeyboardMarkup keyboardMarkup) {
        EditMessageText editMessage = EditMessageText.builder()
                .chatId(chatId)
                .messageId(messageId)
                .text(text)
                .replyMarkup(keyboardMarkup)
                .parseMode("HTML")
                .build();
        try {
            execute(editMessage);
        } catch (TelegramApiException e) {
            if (isBlockedError(e)) {
                log.debug("Skip editing for {}: bot blocked or chat not found", chatId);
                return;
            }
            log.warn("Failed to edit message {} for {}: {}", messageId, chatId, e.getMessage());
        }
    }

    private boolean isBlockedError(TelegramApiException e) {
        if (e == null || e.getMessage() == null) {
            return false;
        }
        String msg = e.getMessage().toLowerCase();
        return msg.contains("forbidden") || msg.contains("403") || msg.contains("bot was blocked");
    }

    private String esc(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    @Override
    public String getBotToken() {
        return StringUtils.hasText(properties.getToken()) ? properties.getToken() : "";
    }

    @Override
    public String getBotUsername() {
        return StringUtils.hasText(properties.getUsername()) ? properties.getUsername() : "antifraud_news_bot";
    }

    private List<String> splitMessage(String text, int maxLength) {
        if (text == null) {
            return List.of("");
        }
        if (text.length() <= maxLength) {
            return List.of(text);
        }
        List<String> parts = new ArrayList<>();
        int idx = 0;
        while (idx < text.length()) {
            int end = Math.min(text.length(), idx + maxLength);
            if (end < text.length()) {
                int lastNewLine = text.lastIndexOf('\n', end);
                if (lastNewLine > idx + 50) {
                    end = lastNewLine;
                }
            }
            if (end <= idx) {
                end = Math.min(text.length(), idx + maxLength);
            }
            parts.add(text.substring(idx, end).trim());
            idx = end;
        }
        return parts;
    }
}
