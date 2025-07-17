package service;

import model.PeriodType;
import model.PomodoroSession;
import model.UserData;
import model.UserTimerState;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.*;

public class PomodoroTimerService {
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);
    private final Map<Long, ScheduledFuture<?>> userTimers = new ConcurrentHashMap<>();
    private final Map<Long, UserTimerState> userStates = new ConcurrentHashMap<>();
    private UserData userData;
    private PomodoroSession session;

    public void schedule(long chatId, Runnable task, long delay, TimeUnit unit) {
        cancel(chatId);
        ScheduledFuture<?> future = scheduler.schedule(task, delay, unit);
        userTimers.put(chatId, future);
    }

    public void cancel(long chatId) {
        ScheduledFuture<?> future = userTimers.remove(chatId);
        if (future != null) {
            future.cancel(true);
        }
    }

    public boolean isRunning(long chatId) {
        ScheduledFuture<?> future = userTimers.get(chatId);
        return future != null && !future.isDone();
    }

    public void startPeriod(Long chatId, long durationMills, PeriodType type) {
        UserTimerState state = new UserTimerState();
        state.startTimeMills = System.currentTimeMillis();
        state.durationMills = durationMills;
        state.periodType = type;
        userStates.put(chatId, state);
    }

    public UserTimerState getState(long chatId) {
        return userStates.get(chatId);
    }

    public void checkAchievements(UserData userData) {
        if (userData.workPeriodPerDay.getOrDefault(LocalDate.now(), 0) >= 10) {
            userData.achievement.add("\uD83C\uDFC6 Марафонец");
        }
        if (session.isWork && session.start.getHour() < 6) {
            userData.achievement.add("\uD83C\uDF19 Ночной совёнок");
        }
        if (userData.sessions.stream().anyMatch(s -> s.isWork)) {
            userData.achievement.add("\uD83D\uDE80 Стартапер");
        }
    }
}