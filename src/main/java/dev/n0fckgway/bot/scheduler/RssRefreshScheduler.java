package dev.n0fckgway.bot.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import dev.n0fckgway.bot.config.BotProperties;
import dev.n0fckgway.bot.rss.RssNewsClient;
import dev.n0fckgway.bot.service.NewsService;
import jakarta.annotation.PostConstruct;

@Component
public class RssRefreshScheduler {

    private static final Logger log = LoggerFactory.getLogger(RssRefreshScheduler.class);

    private final RssNewsClient rssNewsClient;
    private final NewsService newsService;
    private final BotProperties properties;

    public RssRefreshScheduler(RssNewsClient rssNewsClient, NewsService newsService, BotProperties properties) {
        this.rssNewsClient = rssNewsClient;
        this.newsService = newsService;
        this.properties = properties;
    }

    @PostConstruct
    public void refreshOnStart() {
        refresh();
    }

    @Scheduled(cron = "${app.bot.feed.cron:0 0/30 * * * *}")
    public void scheduledRefresh() {
        refresh();
    }

    private void refresh() {
        log.info("Starting scheduled RSS refresh (cron: {})", properties.getFeed().getCron());
        var items = rssNewsClient.fetchAll();
        if (items.isEmpty()) {
            log.warn("RSS refresh skipped: no new items fetched, keeping cached news");
            return;
        }
        newsService.refreshCache(items);
        log.info("RSS refresh completed: {} items processed", items.size());
    }
}
