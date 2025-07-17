package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.*;

public class UserData implements Serializable {
    public Long chatId;
    public List<PomodoroSession> sessions = new ArrayList<>();
    public Map<LocalDate, Integer> workPeriodPerDay = new HashMap<>();
    public Set<String> achievement = new HashSet<>();
}
