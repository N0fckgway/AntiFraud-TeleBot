package dev.n0fckgway.bot.model;

import java.time.LocalDateTime;

public class NewsItem {

    private String title;
    private String summary;
    private String source;
    private String link;
    private LocalDateTime publishedAt;

    public NewsItem() {
    }

    public NewsItem(String title, String summary, String source, String link, LocalDateTime publishedAt) {
        this.title = title;
        this.summary = summary;
        this.source = source;
        this.link = link;
        this.publishedAt = publishedAt;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }
}
