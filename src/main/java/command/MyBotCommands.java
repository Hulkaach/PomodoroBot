package command;

import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;

import java.util.ArrayList;
import java.util.List;

public class MyBotCommands {
    public List<BotCommand> listCommands() {
        return List.of(
                new BotCommand("/start", "Запустить таймер"),
                new BotCommand("/stop", "Досрочная остановка таймера"),
                new BotCommand("/stats", "Посмотреть статистику"),
                new BotCommand("/achievements", "Достижения"),
                new BotCommand("/export_stats", "Отправить статистику за месяц"),
                new BotCommand("/help", "Помощь")
        );
    }
}