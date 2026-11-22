package com.oop_fourthlab.schedule;

import java.time.DayOfWeek;
import java.util.List;

public record DaySchedule(DayOfWeek day, List<Lesson> lessons) {

    public DaySchedule {
        lessons = lessons == null ? List.of() : List.copyOf(lessons);
    }
}
