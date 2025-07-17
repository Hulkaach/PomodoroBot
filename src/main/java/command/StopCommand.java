package command;

import lombok.extern.log4j.Log4j;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import service.PomodoroTimerService;

@Log4j
public class StopCommand implements Command {
    private final TelegramClient telegramClient;
    private final PomodoroTimerService timerService;

    public StopCommand(TelegramClient telegramClient, PomodoroTimerService timerService) {
        this.telegramClient = telegramClient;
        this.timerService = timerService;
    }

    @Override
    public void execute(Update update) {
        Long chatId = update.getMessage().getChatId();
        timerService.cancel(chatId);

        SendMessage sendMessage = SendMessage.builder()
                .chatId(update.getMessage().getChatId())
                .text("Таймер остановлен")
                .build();
        try {
            telegramClient.execute(sendMessage);
        } catch (TelegramApiException e) {
            log.error("Error " + e);
        }
    }
}