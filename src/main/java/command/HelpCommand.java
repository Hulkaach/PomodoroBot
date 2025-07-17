package command;

import lombok.extern.log4j.Log4j;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Log4j
public class HelpCommand implements Command {
    private final TelegramClient telegramClient;
    private final String HELP_TEXT = """
            Данный бот предназначен для управления временем по методике Pomodoro
            Список доступных команд:
            /start - Запустить таймер 
            /stop - Досрочная остановка таймера 
            /stats - Посмотреть статистику 
            /achievements - Достижения
            /export_stats - Отправить статистику за месяц
             """;

    public HelpCommand(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(Update update) {
        SendMessage helpMessage = SendMessage.builder()
                .chatId(update.getMessage().getChatId())
                .text(HELP_TEXT)
                .build();
        try {
            telegramClient.execute(helpMessage);
        } catch (TelegramApiException e) {
            log.error("Error " + e);
        }
    }
}