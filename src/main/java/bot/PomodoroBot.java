package bot;

import command.CommandDispatcher;
import command.MyBotCommands;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import service.PomodoroTimerService;
import service.UserDataService;

public class PomodoroBot implements LongPollingSingleThreadUpdateConsumer {
    private final TelegramClient telegramClient;
    private final CommandDispatcher commandDispatcher;
    private final MyBotCommands myBotCommands;
    private final UserDataService userService;
    private final PomodoroTimerService timerService;

    public PomodoroBot(TelegramClient telegramClient, MyBotCommands myBotCommands, UserDataService userService) {
        this.telegramClient = telegramClient;
        this.timerService = new PomodoroTimerService();
        this.commandDispatcher = new CommandDispatcher(telegramClient, timerService);
        this.myBotCommands = myBotCommands;
        this.userService = userService;
        setMyBotCommands();
    }

    private void setMyBotCommands() {
        try {
            telegramClient.execute(new SetMyCommands(myBotCommands.listCommands(), new BotCommandScopeDefault(), null));
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            System.out.println("В сообщении нет текста");
            return;
        }
        String message = update.getMessage().getText().stripLeading();
        if (message.startsWith("/")) {
            commandDispatcher.dispatch(message, update);
            return;
        }

        Long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText();
        SendMessage sendMessage = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();
        try {
            telegramClient.execute(sendMessage);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
        System.out.println(update.getMessage().getText());

    }
}
