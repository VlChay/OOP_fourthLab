package com.oop_fourthlab.schedule;

import java.time.LocalTime;

public record Lesson(
        String subject,
        String type,
        String teacher,
        String room,
        LocalTime start,
        LocalTime end,
        WeekParity parity
) {
}
