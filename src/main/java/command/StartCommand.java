package command;

import lombok.extern.log4j.Log4j;
import model.PeriodType;
import model.UserTimerState;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;
import service.PomodoroTimerService;

import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Log4j
public class StartCommand implements Command {
    private final long TIMER_WORK_SECONDS = 60;
    private final long TIMER_REST_SECONDS = 30;
    private final String START_MESSAGE = "Запуск таймера " + TIMER_WORK_SECONDS + " секунд";
    private final String REST_MESSAGE = "Пора отдыхать!";
    private final String WORK_MESSAGE = "Пора работать!";

    private final TelegramClient telegramClient;
    private final PomodoroTimerService timerService;

    public StartCommand(TelegramClient telegramClient, PomodoroTimerService pomodoroTimerService) {
        this.telegramClient = telegramClient;
        this.timerService = pomodoroTimerService;
    }

    /**
     * Запуск таймера pomodoro
     *
     * @param update сообщение пользователя
     */
    @Override
    public void execute(Update update) {
        Long chatId = update.getMessage().getChatId();

        if (timerService.isRunning(chatId)) {
            UserTimerState state = timerService.getState(chatId);
            if (state != null) {
                long now = System.currentTimeMillis();
                long elapsed = now - state.startTimeMills;
                long remaining = state.durationMills - elapsed;
                if (remaining < 0) {
                    remaining = 0;
                }
                long minutes = TimeUnit.MILLISECONDS.toMinutes(remaining);
                long seconds = TimeUnit.MICROSECONDS.toSeconds(remaining) % 60;
                String period = state.periodType == PeriodType.WORK ? "работы" : "отдыха";
                sendMessage(chatId, String.format(
                        "Таймер уже запущен (период %s).\nДо конца осталось: %02d:%02d мин.\n" +
                                "Для остановки используйте команду /stop", period, minutes, seconds));
            } else {
                sendMessage(chatId, "Таймер уже запущен. Для остановки используйте команду /stop");
            }
            return;
        }

        sendMessage(chatId, START_MESSAGE);
        startWorkPeriod(chatId);
    }

    private void startWorkPeriod(Long chatId) {
        timerService.startPeriod(chatId, TimeUnit.SECONDS.toMillis(TIMER_WORK_SECONDS), PeriodType.WORK);
        timerService.schedule(chatId, () -> {
            sendMessage(chatId, REST_MESSAGE);
            startRestPeriod(chatId);
        }, TIMER_WORK_SECONDS, TimeUnit.SECONDS);
    }

    private void startRestPeriod(Long chatId) {
        timerService.startPeriod(chatId, TimeUnit.SECONDS.toMillis(TIMER_REST_SECONDS), PeriodType.REST);
        timerService.schedule(chatId, () -> {
            sendMessage(chatId, WORK_MESSAGE);
            startWorkPeriod(chatId);
        }, TIMER_REST_SECONDS, TimeUnit.SECONDS);
    }

    private void sendMessage(Long chatId, String message) {
        try {
            telegramClient.execute(textMessage(chatId, message));
            log.info("Отправка сообщения " + message);
        } catch (TelegramApiException e) {
            log.error("Ошибка отправки " + e);
        }
    }

    private SendMessage textMessage(long chatId, String text) {
        return SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();
    }
}