package command;

import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.time.LocalDateTime;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

public class StartCommand implements Command {
    private final TelegramClient telegramClient;
    private final LocalDateTime localDateTime;
    private final Timer timer;
    private boolean isStart;
    private final long TIMER_WORK_MINUTES = 2;
    private final long TIMER_WORK_SECONDS = 60;
    private final long TIMER_REST_MINUTES = 1;
    private final long TIMER_REST_SECONDS = 5;

    public StartCommand(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
        this.localDateTime = LocalDateTime.now();
        this.isStart = false;
        this.timer = new Timer();
    }

    /**
     * Запуск таймера pomodoro
     *
     * @param update сообщение пользователя
     */
    @Override
    public void execute(Update update) {
        Long chatId = getChatId(update);
        long currentTimeMillis = System.currentTimeMillis();
        long endTimer = currentTimeMillis + TimeUnit.MINUTES.toSeconds(TIMER_WORK_SECONDS);

        if (!isStart) {
            String message = "Запуск таймера " + TIMER_WORK_SECONDS + " секунд";
            try {
                telegramClient.execute(textMessage(chatId, message));
                isStart = true;
//                wait(TIMER_WORK_SECONDS);
                TimeUnit.SECONDS.sleep(TIMER_WORK_SECONDS);
                isStart = false;
                execute(update);

            } catch (TelegramApiException e) {
                e.printStackTrace();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        } else {
            long restTime = endTimer - System.currentTimeMillis();
            SendMessage sendMessage = SendMessage.builder()
                    .chatId(chatId)
                    .text("Таймер уже запущен, осталось " + restTime / 1000 + " сек")
                    .build();
        }
    }

    public boolean isStart() {
        return isStart;
    }

    public void setStart(boolean start) {
        isStart = start;
    }

    private Long getChatId(Update update) {
        return update.getMessage().getChatId();
    }

    private SendMessage textMessage(long chatId, String text) {
        return SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();
    }

    private void countdown(int minutes) throws InterruptedException {
        long start = System.currentTimeMillis();
        long end = start + TimeUnit.MINUTES.toMillis(minutes);
        while (end > start) {
            wait(1000);
            start += 1000;
            System.out.println(start);
        }
    }
}