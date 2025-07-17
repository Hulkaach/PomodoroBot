package command;

import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;

import java.util.ArrayList;
import java.util.List;

public class MyBotCommands {
    private List<BotCommand> botCommandList = new ArrayList<>();

    public MyBotCommands() {
        this.botCommandList = createCommandsToBot();
    }

    private ArrayList<BotCommand> createCommandsToBot() {
        ArrayList<BotCommand> botCommandList = new ArrayList<>();
        botCommandList.add(new BotCommand("/start", "Запустить таймер"));
        botCommandList.add(new BotCommand("/stop", "Досрочная остановка таймера"));
        botCommandList.add(new BotCommand("/stats", "Посмотреть статистику"));
        botCommandList.add(new BotCommand("/achievements", "Достижения"));
        botCommandList.add(new BotCommand("/export_stats", "Отправить статистику за месяц"));
        botCommandList.add(new BotCommand("/help", "Помощь"));
        return botCommandList;
    }

    public List<BotCommand> getBotCommandList() {
        return List.copyOf(botCommandList);
    }
}
