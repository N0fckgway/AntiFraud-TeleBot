package dev.n0fckgway.bot.telegram.pagination;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import dev.n0fckgway.bot.config.BotProperties;
import dev.n0fckgway.bot.model.ArchiveRange;
import dev.n0fckgway.bot.model.NewsItem;
import dev.n0fckgway.bot.service.NewsFormatter;
import dev.n0fckgway.bot.service.NewsService;
import dev.n0fckgway.bot.telegram.command.Messenger;
import dev.n0fckgway.bot.telegram.command.StartCommand;

public class NewsPaginationService {

    private static final String CB_NEWS_PREFIX = "NEWS";
    private static final String CB_ARCHIVE_PREFIX = "ARCHIVE";
    private static final String CB_SEARCH_PREFIX = "SEARCH";
    private static final String CB_MENU = "MENU";

    private final NewsService newsService;
    private final NewsFormatter newsFormatter;
    private final BotProperties properties;
    private final Messenger messenger;
    private final java.util.concurrent.ConcurrentHashMap<Long, String> searchQueries = new java.util.concurrent.ConcurrentHashMap<>();

    public NewsPaginationService(NewsService newsService,
            NewsFormatter newsFormatter,
            BotProperties properties,
            Messenger messenger) {
        this.newsService = newsService;
        this.newsFormatter = newsFormatter;
        this.properties = properties;
        this.messenger = messenger;
    }

    public void sendWeekly(long chatId, int page) {
        sendWeekly(chatId, null, page);
    }

    public void sendWeekly(long chatId, Integer messageId, int page) {
        int pageSize = properties.getPagination().getWeeklySize();
        List<NewsItem> items = newsService.getWeeklyNews(page, pageSize);
        List<NewsItem> nextPageItems = newsService.getWeeklyNews(page + 1, pageSize);
        String filter = "Фильтр по ключевым словам: мошенничество, риски, антифрод и смежные темы.";
        String body = newsFormatter.format(items);
        String response = """
                <b>Антифрод-дайджест: последняя неделя</b>
                Ищу новости... Готово!

                """ + body + "\n<i>" + filter + "</i>\n#антифрод";
        var keyboard = inlineKeyboard(CB_NEWS_PREFIX, null, page, !items.isEmpty(), !nextPageItems.isEmpty());
        if (messageId == null) {
            messenger.send(chatId, response, keyboard);
        } else {
            messenger.edit(chatId, messageId, response, keyboard);
        }
    }

    public void sendArchive(long chatId, ArchiveRange range, int page) {
        sendArchive(chatId, null, range, page);
    }

    public void sendArchive(long chatId, Integer messageId, ArchiveRange range, int page) {
        int pageSize = properties.getPagination().getArchiveSize();
        List<NewsItem> items = newsService.getArchive(range, 0);

        List<NewsItem> pageItems = slice(items, page, pageSize);
        boolean hasNext = items.size() > (page + 1) * pageSize;
        String body = newsFormatter.format(pageItems);
        String response = "<b>Архив новостей</b> — " + rangeLabel(range) + "\n\n" + body + "\n#антифрод";
        var keyboard = inlineKeyboard(CB_ARCHIVE_PREFIX, range, page, !pageItems.isEmpty(), hasNext);
        if (messageId == null) {
            messenger.send(chatId, response, keyboard);
        } else {
            messenger.edit(chatId, messageId, response, keyboard);
        }
    }

    public void sendSearch(long chatId, String keyword, int page) {
        sendSearch(chatId, keyword, null, page);
    }

    public void sendSearch(long chatId, String keyword, Integer messageId, int page) {
        if (keyword != null) {
            searchQueries.put(chatId, keyword);
        } else {
            keyword = searchQueries.get(chatId);
        }
        if (keyword == null || keyword.isBlank()) {
            messenger.send(chatId, "Введите ключевое слово (например, 'страхование'). Поиск по кэшу новостей.",
                    dev.n0fckgway.bot.telegram.keyboard.Keyboards.backButton());
            return;
        }
        int pageSize = properties.getPagination().getArchiveSize();
        List<NewsItem> items = newsService.searchByKeyword(keyword, 0);
        List<NewsItem> pageItems = slice(items, page, pageSize);
        boolean hasNext = items.size() > (page + 1) * pageSize;
        String body = newsFormatter.format(pageItems);
        String response = "<b>Результаты по запросу:</b> " + esc(keyword) + "\n\n" + body + "\n#антифрод";
        var keyboard = inlineKeyboard(CB_SEARCH_PREFIX, null, page, !pageItems.isEmpty(), hasNext);
        if (messageId == null) {
            messenger.send(chatId, response, keyboard);
        } else {
            messenger.edit(chatId, messageId, response, keyboard);
        }
    }

    public void handleCallback(long chatId, int messageId, String data) {
        if (CB_MENU.equals(data)) {
            messenger.send(chatId, StartCommand.MESSAGE,
                    dev.n0fckgway.bot.telegram.keyboard.Keyboards.mainMenu());
            return;
        }
        if (data.startsWith(CB_NEWS_PREFIX)) {
            int page = parsePage(data);
            sendWeekly(chatId, messageId, page);
            return;
        }
        if (data.startsWith(CB_ARCHIVE_PREFIX)) {
            ArchiveRange range = parseRange(data);
            int page = parsePage(data);
            if (range != null) {
                sendArchive(chatId, messageId, range, page);
            }
        }
        if (data.startsWith(CB_SEARCH_PREFIX)) {
            int page = parsePage(data);
            sendSearch(chatId, null, messageId, page);
        }
    }

    private InlineKeyboardMarkup inlineKeyboard(String prefix, ArchiveRange range, int page,
            boolean hasPrevCondition, boolean hasNextCondition) {
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        List<InlineKeyboardButton> navRow = new ArrayList<>();
        if (page > 0 && hasPrevCondition) {
            navRow.add(button("Назад", data(prefix, range, page - 1)));
        }
        if (hasNextCondition) {
            navRow.add(button("Далее", data(prefix, range, page + 1)));
        }
        if (!navRow.isEmpty()) {
            rows.add(navRow);
        }
        rows.add(List.of(button("В меню", CB_MENU)));
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    private InlineKeyboardButton button(String text, String data) {
        return InlineKeyboardButton.builder().text(text).callbackData(data).build();
    }

    private List<NewsItem> slice(List<NewsItem> items, int page, int pageSize) {
        int from = Math.max(page, 0) * pageSize;
        if (from >= items.size()) {
            return List.of();
        }
        int to = Math.min(from + pageSize, items.size());
        return items.subList(from, to);
    }

    private String rangeLabel(ArchiveRange range) {
        return switch (range) {
            case WEEK -> "за неделю";
            case MONTH -> "за месяц";
            case QUARTER -> "за квартал";
            case ALL -> "все время";
        };
    }

    private int parsePage(String data) {
        String[] parts = data.split(":");
        try {
            return Integer.parseInt(parts[parts.length - 1]);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private ArchiveRange parseRange(String data) {
        String[] parts = data.split(":");
        if (parts.length < 3) {
            return null;
        }
        try {
            return ArchiveRange.valueOf(parts[1]);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String data(String prefix, ArchiveRange range, int page) {
        StringBuilder builder = new StringBuilder(prefix);
        if (range != null) {
            builder.append(":").append(range.name());
        }
        builder.append(":").append(page);
        return builder.toString();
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
