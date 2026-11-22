package com.oop_fourthlab.schedule;

import java.time.DayOfWeek;
import java.util.List;

public record DayView(DayOfWeek day, WeekParity parity, List<Lesson> lessons) {

    public DayView {
        lessons = lessons == null ? List.of() : List.copyOf(lessons);
    }
}
