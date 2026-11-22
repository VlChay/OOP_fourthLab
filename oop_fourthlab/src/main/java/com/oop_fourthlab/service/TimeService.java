package com.oop_fourthlab.service;

import com.oop_fourthlab.schedule.SemesterInfo;
import com.oop_fourthlab.schedule.WeekParity;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.time.temporal.WeekFields;
import org.springframework.stereotype.Service;

@Service
public class TimeService {

    private static final ZoneId ZONE = ZoneId.of("Europe/Moscow");

    public LocalDateTime now() {
        return LocalDateTime.now(ZONE);
    }

    public LocalDate today() {
        return LocalDate.now(ZONE);
    }

    public LocalDate tomorrow(LocalDate date) {
        return date.plusDays(1);
    }

    public WeekParity parityFor(LocalDate date, SemesterInfo semester) {
        if (semester == null || semester.startDate() == null) {
            int week = date.get(WeekFields.ISO.weekOfWeekBasedYear());
            return Math.floorMod(week, 2) == 0 ? WeekParity.EVEN : WeekParity.ODD;
        }

        long days = ChronoUnit.DAYS.between(semester.startDate(), date);
        long weeks = Math.floorDiv(days, 7);
        return Math.floorMod(weeks, 2) == 0 ? WeekParity.ODD : WeekParity.EVEN;
    }
}
