package dev.n0fckgway.bot.telegram.command;

import java.util.List;

import org.telegram.telegrambots.meta.api.objects.Message;

import dev.n0fckgway.bot.telegram.pagination.NewsPaginationService;

public class WeeklyNewsCommand implements BotCommand {

    private final NewsPaginationService paginationService;

    public WeeklyNewsCommand(NewsPaginationService paginationService) {
        this.paginationService = paginationService;
    }

    @Override
    public List<String> keys() {
        return List.of(CommandKeys.CMD_NEWS, CommandKeys.BTN_NEWS);
    }

    @Override
    public void handle(Message message) {
        paginationService.sendWeekly(message.getChatId(), 0);
    }
}
