package com.oop_fourthlab.service;

import com.oop_fourthlab.schedule.DaySchedule;
import com.oop_fourthlab.schedule.DayView;
import com.oop_fourthlab.schedule.Lesson;
import com.oop_fourthlab.schedule.NearLesson;
import com.oop_fourthlab.schedule.ScheduleProvider;
import com.oop_fourthlab.exception.ScheduleUnavailableException;
import com.oop_fourthlab.schedule.WeekParity;
import com.oop_fourthlab.schedule.WeekSchedule;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {

    private final ObjectProvider<ScheduleProvider> providerProvider;
    private final TimeService timeService;

    public ScheduleService(ObjectProvider<ScheduleProvider> providerProvider, TimeService timeService) {
        this.providerProvider = providerProvider;
        this.timeService = timeService;
    }

    public NearLesson nearLesson(String groupNumber, LocalDateTime now) {
        WeekSchedule week = loadWeek(groupNumber);

        for (int offset = 0; offset < 7; offset++) {
            LocalDate date = now.toLocalDate().plusDays(offset);
            WeekParity parity = timeService.parityFor(date, week.semester());

            for (Lesson lesson : lessonsFor(week, date.getDayOfWeek(), parity)) {
                if (offset == 0 && lesson.end().isBefore(now.toLocalTime())) {
                    continue;
                }
                return new NearLesson(date, date.getDayOfWeek(), lesson);
            }
        }

        return null;
    }

    public DayView day(String groupNumber, DayOfWeek day, WeekParity parity) {
        WeekSchedule week = loadWeek(groupNumber);
        return new DayView(day, parity, lessonsFor(week, day, parity));
    }

    public DayView tomorrow(String groupNumber, LocalDate today) {
        WeekSchedule week = loadWeek(groupNumber);
        LocalDate tomorrow = timeService.tomorrow(today);
        WeekParity parity = timeService.parityFor(tomorrow, week.semester());
        return new DayView(tomorrow.getDayOfWeek(), parity, lessonsFor(week, tomorrow.getDayOfWeek(), parity));
    }

    public List<DayView> week(String groupNumber, WeekParity parity) {
        WeekSchedule week = loadWeek(groupNumber);
        return Arrays.stream(DayOfWeek.values())
                .map(day -> new DayView(day, parity, lessonsFor(week, day, parity)))
                .toList();
    }

    private WeekSchedule loadWeek(String groupNumber) {
        ScheduleProvider provider = providerProvider.getIfAvailable();
        if (provider == null) {
            throw new ScheduleUnavailableException("Источник расписания не подключён");
        }
        return provider.loadWeek(groupNumber);
    }

    private List<Lesson> lessonsFor(WeekSchedule week, DayOfWeek day, WeekParity parity) {
        return week.days().stream()
                .filter(daySchedule -> daySchedule.day() == day)
                .map(DaySchedule::lessons)
                .flatMap(List::stream)
                .filter(lesson -> lesson.parity() == parity)
                .sorted(Comparator.comparing(Lesson::start))
                .toList();
    }
}
