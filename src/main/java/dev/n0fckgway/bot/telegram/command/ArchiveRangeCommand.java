package dev.n0fckgway.bot.telegram.command;

import java.util.List;
import java.util.Map;

import org.telegram.telegrambots.meta.api.objects.Message;

import dev.n0fckgway.bot.model.ArchiveRange;
import dev.n0fckgway.bot.telegram.pagination.NewsPaginationService;

public class ArchiveRangeCommand implements BotCommand {

    private final Map<String, ArchiveRange> mapping = Map.of(
            CommandKeys.BTN_ARCHIVE_MONTH, ArchiveRange.MONTH,
            CommandKeys.BTN_ARCHIVE_QUARTER, ArchiveRange.QUARTER,
            CommandKeys.BTN_ARCHIVE_ALL, ArchiveRange.ALL);

    private final NewsPaginationService paginationService;

    public ArchiveRangeCommand(NewsPaginationService paginationService) {
        this.paginationService = paginationService;
    }

    @Override
    public List<String> keys() {
        return List.copyOf(mapping.keySet());
    }

    @Override
    public void handle(Message message) {
        ArchiveRange range = mapping.get(message.getText());
        if (range == null) {
            return;
        }
        paginationService.sendArchive(message.getChatId(), range, 0);
    }
}
