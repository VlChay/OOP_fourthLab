package com.oop_fourthlab.schedule.leti;

import com.oop_fourthlab.exception.ScheduleUnavailableException;
import com.oop_fourthlab.schedule.ScheduleProvider;
import com.oop_fourthlab.schedule.SemesterInfo;
import com.oop_fourthlab.schedule.WeekSchedule;
import org.springframework.stereotype.Component;

@Component
public class LetiScheduleProvider implements ScheduleProvider {

    private final Requester requester;
    private final Parser parser;

    private SemesterInfo semester;

    public LetiScheduleProvider(Requester requester, Parser parser) {
        this.requester = requester;
        this.parser = parser;
    }

    @Override
    public WeekSchedule loadWeek(String group) {
        String json = requester.getSchedule(group);

        if (semester == null) {
            semester = getSemester();
        }

        return parser.parse(group, json, semester);
    }

    private SemesterInfo getSemester() {
        try {
            return parser.parseSemester(requester.getSemester());
        } catch (ScheduleUnavailableException exception) {
            System.out.println("Не удалось получить даты семестра: " + exception.getMessage());
            return null;
        }
    }
}
