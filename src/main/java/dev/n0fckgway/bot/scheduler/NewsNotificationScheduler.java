package dev.n0fckgway.bot.scheduler;

import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import dev.n0fckgway.bot.model.NewsItem;
import dev.n0fckgway.bot.service.NewsService;
import dev.n0fckgway.bot.service.SubscriptionService;
import dev.n0fckgway.bot.telegram.TelegramNewsBot;

@Component
public class NewsNotificationScheduler {

    private final NewsService newsService;
    private final SubscriptionService subscriptionService;
    private final TelegramNewsBot telegramNewsBot;

    public NewsNotificationScheduler(NewsService newsService,
            SubscriptionService subscriptionService,
            TelegramNewsBot telegramNewsBot) {
        this.newsService = newsService;
        this.subscriptionService = subscriptionService;
        this.telegramNewsBot = telegramNewsBot;
    }

    @Scheduled(cron = "${app.bot.scheduler.cron:0 0 9 * * *}")
    public void sendDigest() {
        if (subscriptionService.listSubscribers().isEmpty()) {
            return;
        }
        List<NewsItem> news = newsService.getWeeklyNews(0, 1);
        if (news.isEmpty()) {
            return;
        }
        NewsItem latest = news.getFirst();
        telegramNewsBot.broadcastNotification(latest);
    }
}
