package command;

import lombok.extern.log4j.Log4j;
import model.PomodoroSession;
import model.UserData;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

@Log4j
public class ExportStatsCommand implements Command {
    private final TelegramClient telegramClient;

    public ExportStatsCommand(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    @Override
    public void execute(Update update) {
        SendMessage sendMessage = SendMessage.builder()
                .chatId(update.getMessage().getChatId())
                .text("Export в разработке...")
                .build();
        try {
            telegramClient.execute(sendMessage);
        } catch (TelegramApiException e) {
            log.error("Error " + e);
        }
    }

    public File exportToCsv(UserData userData) throws FileNotFoundException {
        File file = new File("userdata/" + userData.chatId + "_stats.csv");
        try (PrintWriter pw = new PrintWriter(file)) {
            pw.println("Дата,Тип,Начало,Конец,Длительность(мин)");
            for (PomodoroSession s : userData.sessions) {
                pw.printf("%s,%s,%s,%s,%.1f\n",
                        s.start.toLocalDate(),
                        s.isWork ? "Работа" : "Отдых",
                        s.start.toLocalTime(),
                        s.end.toLocalTime(),
                        (s.end.getMinute() - s.start.getMinute()) + (s.end.getHour() - s.start.getHour()) * 60);
            }
        }
        return file;
    }
}
