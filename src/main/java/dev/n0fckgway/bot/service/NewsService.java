package dev.n0fckgway.bot.service;

import java.util.List;

import dev.n0fckgway.bot.model.ArchiveRange;
import dev.n0fckgway.bot.model.NewsItem;

public interface NewsService {

    List<NewsItem> getWeeklyNews(int page, int pageSize);

    /**
     * @param limit max items to return; if limit <= 0 — без ограничения
     */
    List<NewsItem> getArchive(ArchiveRange range, int limit);

    /**
     * @param limit max items to return; if limit <= 0 — без ограничения
     */
    List<NewsItem> searchByKeyword(String keyword, int limit);

    void refreshCache(List<NewsItem> freshItems);
}
