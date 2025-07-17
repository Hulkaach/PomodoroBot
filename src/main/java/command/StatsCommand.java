package command;

import lombok.extern.log4j.Log4j;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.time.LocalDate;
import java.util.Map;

@Log4j
public class StatsCommand implements Command {
    private final TelegramClient telegramClient;

    public StatsCommand(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(Update update) {
        SendMessage sendMessage = SendMessage.builder()
                .chatId(update.getMessage().getChatId())
                .text("Статистика в разработке...\n")
                .build();
        try {
            telegramClient.execute(sendMessage);
        } catch (TelegramApiException e) {
            log.error("Error " + e);
        }
    }

    private String buildTextGraph(Map<LocalDate, Integer> workPeriod) {
        StringBuilder sb = new StringBuilder("График за 7 дней:\n");
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            int count = workPeriod.getOrDefault(day, 0);
            sb.append(day.toString()).append(" | ");
            sb.append("█".repeat(Math.max(0, count)));
            sb.append(" (").append(count).append(")\n");
        }
        return "```\n" + sb + "```";
    }
}