package dev.n0fckgway.bot.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import dev.n0fckgway.bot.config.BotProperties;
import dev.n0fckgway.bot.model.ArchiveRange;
import dev.n0fckgway.bot.model.NewsItem;
import dev.n0fckgway.bot.rss.RssNewsClient;
import jakarta.annotation.PostConstruct;

@Service
public class InMemoryNewsService implements NewsService {

    private static final Logger log = LoggerFactory.getLogger(InMemoryNewsService.class);
    private static final Comparator<NewsItem> BY_DATE_DESC = Comparator
            .comparing(NewsItem::getPublishedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed();

    private final BotProperties properties;
    private final ObjectMapper objectMapper;
    private final RssNewsClient rssNewsClient;
    private final Path cacheFile;
    private final int maxCacheSize;
    private final List<NewsItem> cache = new ArrayList<>();

    public InMemoryNewsService(BotProperties properties, ObjectMapper objectMapper, RssNewsClient rssNewsClient) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.rssNewsClient = rssNewsClient;
        this.cacheFile = Path.of(properties.getStorage().getNewsCacheFile());
        this.maxCacheSize = Math.max(1, properties.getStorage().getMaxCacheSize());
    }

    @PostConstruct
    void init() {
        loadFromDisk();
        if (cache.isEmpty()) {
            refreshCache(rssNewsClient.fetchAll());
        }
        if (cache.isEmpty()) {
            seedFallback();
        }
    }

    @Override
    public List<NewsItem> getWeeklyNews(int page, int pageSize) {
        return filterByDate(LocalDateTime.now().minusWeeks(1), page, pageSize);
    }

    @Override
    public List<NewsItem> getArchive(ArchiveRange range, int limit) {
        LocalDateTime from = switch (range) {
            case WEEK -> LocalDateTime.now().minusWeeks(1);
            case MONTH -> LocalDateTime.now().minusMonths(1);
            case QUARTER -> LocalDateTime.now().minusMonths(3);
            case ALL -> LocalDateTime.MIN;
        };
        return filterByDate(from, limit);
    }

    @Override
    public List<NewsItem> searchByKeyword(String keyword, int limit) {
        String lower = keyword.toLowerCase(Locale.ROOT);
        Stream<NewsItem> stream = cache.stream()
                .filter(item -> contains(item.getTitle(), lower) || contains(item.getSummary(), lower))
                .sorted(BY_DATE_DESC);
        if (limit > 0) {
            stream = stream.limit(limit);
        }
        return stream.collect(Collectors.toList());
    }

    @Override
    public synchronized void refreshCache(List<NewsItem> freshItems) {
        if (freshItems == null || freshItems.isEmpty()) {
            return;
        }
        List<NewsItem> filtered = freshItems.stream()
                .filter(this::matchesKeywords)
                .collect(Collectors.toList());

        Map<String, NewsItem> merged = new LinkedHashMap<>();
        Stream.concat(filtered.stream(), cache.stream())
                .sorted(BY_DATE_DESC)
                .forEach(item -> {
                    String key = item.getLink() != null ? item.getLink() : item.getTitle();
                    if (!merged.containsKey(key)) {
                        merged.put(key, item);
                    }
                });

        cache.clear();
        cache.addAll(merged.values().stream()
                .limit(maxCacheSize)
                .toList());
        persist();
    }

    private List<NewsItem> filterByDate(LocalDateTime from, int page, int pageSize) {
        int skip = Math.max(page, 0) * Math.max(pageSize, 1);
        return cache.stream()
                .filter(item -> isAfterOrEqual(item.getPublishedAt(), from))
                .filter(this::matchesKeywords)
                .sorted(BY_DATE_DESC)
                .skip(skip)
                .limit(pageSize)
                .collect(Collectors.toList());
    }

    private List<NewsItem> filterByDate(LocalDateTime from, int limit) {
        long lim = limit > 0 ? limit : Long.MAX_VALUE;
        return cache.stream()
                .filter(item -> isAfterOrEqual(item.getPublishedAt(), from))
                .filter(this::matchesKeywords)
                .sorted(BY_DATE_DESC)
                .limit(lim)
                .collect(Collectors.toList());
    }

    private boolean isAfterOrEqual(LocalDateTime date, LocalDateTime from) {
        if (date == null) {
            return true;
        }
        return !date.isBefore(from);
    }

    private boolean contains(String source, String needle) {
        return source != null && source.toLowerCase(Locale.ROOT).contains(needle);
    }

    private boolean matchesKeywords(NewsItem item) {
        if (properties.getKeywords() == null || properties.getKeywords().isEmpty()) {
            return true;
        }
        String title = item.getTitle() == null ? "" : item.getTitle().toLowerCase(Locale.ROOT);
        String summary = item.getSummary() == null ? "" : item.getSummary().toLowerCase(Locale.ROOT);
        return properties.getKeywords().stream()
                .map(keyword -> keyword.toLowerCase(Locale.ROOT))
                .anyMatch(keyword -> title.contains(keyword) || summary.contains(keyword));
    }

    private void loadFromDisk() {
        if (!Files.exists(cacheFile)) {
            return;
        }
        try {
            byte[] json = Files.readAllBytes(cacheFile);
            List<NewsItem> items = objectMapper.readValue(json, new TypeReference<List<NewsItem>>() {
            });
            cache.addAll(items);
        } catch (IOException e) {
            log.warn("Failed to load news cache from {}: {}", cacheFile, e.getMessage());
        }
    }

    private void persist() {
        try {
            if (cacheFile.getParent() != null) {
                Files.createDirectories(cacheFile.getParent());
            }
            byte[] json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(cache);
            Files.write(cacheFile, json);
        } catch (IOException e) {
            log.warn("Failed to persist news cache to {}: {}", cacheFile, e.getMessage());
        }
    }

    private void seedFallback() {
        cache.add(new NewsItem(
                "ЦБ усиливает контроль за переводами по СБП",
                "Новые правила против серых платежей и мошеннических схем.",
                "CBR",
                "https://www.cbr.ru/press/example",
                LocalDateTime.now().minusDays(1)));
        cache.add(new NewsItem(
                "ИИ выявил 92% страхового фрода",
                "Кейс машинного обучения в крупной страховой компании.",
                "RBC",
                "https://www.rbc.ru/tech/example",
                LocalDateTime.now().minusDays(2)));
    }
}
