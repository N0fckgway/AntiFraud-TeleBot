package dev.n0fckgway.bot.service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.stereotype.Component;

import dev.n0fckgway.bot.model.NewsItem;

@Component
public class NewsFormatter {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final int SUMMARY_LIMIT = 200;
    private static final int MAX_MESSAGE_LENGTH = 3800;

    public String format(List<NewsItem> items) {
        if (items == null || items.isEmpty()) {
            return "Новостей по теме пока нет.";
        }
        AtomicInteger index = new AtomicInteger(1);
        StringBuilder builder = new StringBuilder();
        items.forEach(item -> {
            String chunk = formatItem(item, index.get());
            if (builder.length() + chunk.length() > MAX_MESSAGE_LENGTH) {
                int remaining = items.size() - index.get() + 1;
                builder.append("... и еще ").append(remaining).append(" новостей.");
                return;
            }
            builder.append(chunk);
            index.incrementAndGet();
        });
        return builder.toString().trim();
    }

    private String formatItem(NewsItem item, int index) {
        StringBuilder builder = new StringBuilder();
        builder.append(index).append(". ")
                .append("<b>").append(esc(item.getTitle())).append("</b>").append("\n")
                .append("<i>").append(esc(trimSummary(item.getSummary()))).append("</i>").append("\n")
                .append("Источник: ").append(esc(item.getSource()));
        if (item.getPublishedAt() != null) {
            builder.append(" — ").append(DATE_FORMATTER.format(item.getPublishedAt()));
        }
        builder.append("\n").append(esc(item.getLink())).append("\n\n");
        return builder.toString();
    }

    private String trimSummary(String summary) {
        if (summary == null) {
            return "";
        }
        if (summary.length() <= SUMMARY_LIMIT) {
            return summary;
        }
        return summary.substring(0, SUMMARY_LIMIT - 3) + "...";
    }

    private String esc(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
