package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class PomodoroSession implements Serializable {
    public LocalDateTime start;
    public LocalDateTime end;
    public boolean isWork;
}
