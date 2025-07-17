package command;

import lombok.extern.log4j.Log4j;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import service.PomodoroTimerService;

import java.util.HashMap;
import java.util.Map;

@Log4j
public class CommandDispatcher {
    private final Map<String, Command> commandMap = new HashMap<>();

    public CommandDispatcher(TelegramClient telegramClient, PomodoroTimerService timerService) {
        commandMap.put("/start", new StartCommand(telegramClient, timerService));
        commandMap.put("/stop", new StopCommand(telegramClient, timerService));
        commandMap.put("/stats", new StatsCommand(telegramClient));
        commandMap.put("/achievements", new AchievementsCommand(telegramClient));
        commandMap.put("/export_stats", new ExportStatsCommand(telegramClient));
        commandMap.put("/help", new HelpCommand(telegramClient));
//        commandMap.put("/settings", new SettingsCommand(telegramClient));
    }

    public void dispatch(String commandText, Update update) {
        Command command = commandMap.get(commandText.split("\\s")[0].toLowerCase());
        log.info(String.format("Обработка команды %s", commandText));
        if (command != null) {
            command.execute(update);
        } else {
            log.error(String.format("Команда %s не найдена%n", commandText));
        }
    }
}