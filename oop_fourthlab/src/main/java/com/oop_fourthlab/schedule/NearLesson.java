package com.oop_fourthlab.schedule;

import java.time.DayOfWeek;
import java.time.LocalDate;

public record NearLesson(LocalDate date, DayOfWeek day, Lesson lesson) {
}
