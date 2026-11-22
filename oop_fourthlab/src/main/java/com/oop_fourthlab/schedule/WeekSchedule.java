package com.oop_fourthlab.schedule;

import java.util.List;

public record WeekSchedule(String groupNumber, SemesterInfo semester, List<DaySchedule> days) {

    public WeekSchedule {
        days = days == null ? List.of() : List.copyOf(days);
    }
}
