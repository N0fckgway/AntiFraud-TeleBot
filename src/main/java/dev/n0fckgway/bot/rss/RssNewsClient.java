package dev.n0fckgway.bot.rss;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;

import dev.n0fckgway.bot.config.BotProperties;
import dev.n0fckgway.bot.model.NewsItem;

@Component
public class RssNewsClient {

    private static final Logger log = LoggerFactory.getLogger(RssNewsClient.class);

    private final BotProperties properties;
    private final HttpClient httpClient;

    public RssNewsClient(BotProperties properties) {
        this.properties = properties;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public List<NewsItem> fetchAll() {
        List<NewsItem> result = new ArrayList<>();
        Set<String> seenLinks = new HashSet<>();
        for (String source : properties.getSources()) {
            List<NewsItem> items = fetch(source);
            for (NewsItem item : items) {
                if (item.getLink() != null && seenLinks.add(item.getLink())) {
                    result.add(item);
                }
            }
        }
        return result;
    }

    private List<NewsItem> fetch(String url) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(25))
                    .header("User-Agent", "antifraud-news-bot/1.0")
                    .GET()
                    .build();
            HttpResponse<byte[]> response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                pauseForRateLimits(url);
                return parseFeed(response.body(), url);
            }
            log.warn("RSS fetch failed for {}: HTTP {}", url, response.statusCode());
        } catch (java.net.http.HttpTimeoutException e) {
            log.warn("RSS fetch timeout for {} after {}s", url, 25);
        } catch (Exception e) {
            log.warn("RSS fetch error for {}: {} ({})", url, e.getMessage(), e.getClass().getSimpleName());
        }
        return List.of();
    }

    private List<NewsItem> parseFeed(byte[] body, String sourceUrl) {
        List<NewsItem> items = new ArrayList<>();
        try (InputStream stream = new ByteArrayInputStream(body);
                XmlReader reader = new XmlReader(stream)) {
            SyndFeed feed = new SyndFeedInput().build(reader);
            String feedTitle = feed.getTitle();
            for (SyndEntry entry : feed.getEntries()) {
                NewsItem item = toNewsItem(entry, sourceUrl, feedTitle);
                if (matchesKeywords(item)) {
                    items.add(item);
                }
            }
        } catch (Exception e) {
            log.warn("Failed to parse RSS {}: {}", sourceUrl, e.getMessage());
        }
        return items;
    }

    private NewsItem toNewsItem(SyndEntry entry, String sourceUrl, String feedTitle) {
        String title = entry.getTitle();
        String summary = entry.getDescription() != null ? cleanSummary(entry.getDescription().getValue()) : "";
        String link = entry.getLink();
        String source = entry.getSource() != null && entry.getSource().getTitle() != null
                ? entry.getSource().getTitle()
                : (feedTitle != null && !feedTitle.isBlank() ? feedTitle : sourceUrl);
        LocalDateTime publishedAt = resolvePublishedAt(entry);
        return new NewsItem(title, summary, source, link, publishedAt);
    }

    private LocalDateTime resolvePublishedAt(SyndEntry entry) {
        ZonedDateTime date = null;
        if (entry.getPublishedDate() != null) {
            date = ZonedDateTime.ofInstant(entry.getPublishedDate().toInstant(), ZoneId.systemDefault());
        } else if (entry.getUpdatedDate() != null) {
            date = ZonedDateTime.ofInstant(entry.getUpdatedDate().toInstant(), ZoneId.systemDefault());
        }
        return date != null ? date.toLocalDateTime() : LocalDateTime.now();
    }

    private boolean matchesKeywords(NewsItem item) {
        List<String> keywords = properties.getKeywords();
        if (keywords == null || keywords.isEmpty()) {
            return true;
        }
        String title = safeLower(item.getTitle());
        String summary = safeLower(item.getSummary());
        return keywords.stream()
                .map(this::safeLower)
                .anyMatch(keyword -> title.contains(keyword) || summary.contains(keyword));
    }

    private String safeLower(String text) {
        return text == null ? "" : text.toLowerCase(Locale.ROOT);
    }

    private String cleanSummary(String html) {
        if (html == null) {
            return "";
        }
        String noTags = html.replaceAll("<[^>]+>", " ");
        return noTags.replaceAll("\\s+", " ").trim();
    }

    private void pauseForRateLimits(String url) {
        if (url.contains("rsshub.app")) {
            try {
                Thread.sleep(750);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

}
