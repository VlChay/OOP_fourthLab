package com.oop_fourthlab.schedule.leti;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.oop_fourthlab.exception.GroupNotFoundException;
import com.oop_fourthlab.exception.ScheduleUnavailableException;
import com.oop_fourthlab.schedule.DaySchedule;
import com.oop_fourthlab.schedule.Lesson;
import com.oop_fourthlab.schedule.SemesterInfo;
import com.oop_fourthlab.schedule.WeekParity;
import com.oop_fourthlab.schedule.WeekSchedule;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ParserTest {

    private final Parser parser = new Parser();

    @Test
    void parsesDaysLessonsAndParity() {
        String json = """
                {
                  "5352": {
                    "group": "5352",
                    "days": {
                      "0": {
                        "name": "ПОНЕДЕЛЬНИК",
                        "lessons": [
                          {
                            "teacher": "Иванов Иван",
                            "second_teacher": "",
                            "subjectType": "Лек",
                            "week": "1",
                            "name": "Программирование",
                            "start_time": "08:00",
                            "end_time": "09:30",
                            "room": "2105"
                          },
                          {
                            "teacher": "",
                            "second_teacher": "Петров Пётр",
                            "subjectType": "Лаб",
                            "week": "2",
                            "name": "Базы данных",
                            "start_time": "09:50",
                            "end_time": "11:20",
                            "room": ""
                          }
                        ]
                      }
                    }
                  }
                }
                """;

        WeekSchedule week = parser.parse("5352", json, null);

        assertEquals("5352", week.groupNumber());
        assertEquals(1, week.days().size());

        DaySchedule monday = week.days().get(0);
        assertEquals(DayOfWeek.MONDAY, monday.day());
        assertEquals(2, monday.lessons().size());

        Lesson lecture = monday.lessons().get(0);
        assertEquals("Программирование", lecture.subject());
        assertEquals("Лек", lecture.type());
        assertEquals("Иванов Иван", lecture.teacher());
        assertEquals("2105", lecture.room());
        assertEquals(LocalTime.of(8, 0), lecture.start());
        assertEquals(LocalTime.of(9, 30), lecture.end());
        assertEquals(WeekParity.ODD, lecture.parity());

        Lesson lab = monday.lessons().get(1);
        assertEquals("Базы данных", lab.subject());
        assertEquals("Лаб", lab.type());
        assertEquals("Петров Пётр", lab.teacher());
        assertEquals("", lab.room());
        assertEquals(WeekParity.EVEN, lab.parity());
    }

    @Test
    void duplicatesLessonWithoutParityForBothWeeks() {
        String json = """
                {
                  "5352": {
                    "days": {
                      "0": {
                        "name": "ПОНЕДЕЛЬНИК",
                        "lessons": [
                          {
                            "name": "Физкультура",
                            "subjectType": "Пр",
                            "week": "0",
                            "start_time": "13:40",
                            "end_time": "15:10",
                            "teacher": "",
                            "second_teacher": "",
                            "room": ""
                          }
                        ]
                      }
                    }
                  }
                }
                """;

        WeekSchedule week = parser.parse("5352", json, null);

        assertEquals(
                List.of(WeekParity.ODD, WeekParity.EVEN),
                week.days().get(0).lessons().stream().map(Lesson::parity).toList()
        );
    }

    @Test
    void parsesSemesterDates() {
        SemesterInfo semester = parser.parseSemester("""
                {
                  "startDate": "2026-09-01T00:00:00.000Z",
                  "endDate": "2027-02-07T00:00:00.000Z",
                  "season": "autumn",
                  "year": 2026
                }
                """);

        assertEquals(LocalDate.of(2026, 9, 1), semester.startDate());
        assertEquals(LocalDate.of(2027, 2, 7), semester.endDate());
    }

    @Test
    void throwsGroupNotFoundForEmptyResponse() {
        assertThrows(
                GroupNotFoundException.class,
                () -> parser.parse("999999", "{}", null)
        );
    }

    @Test
    void throwsScheduleUnavailableForBrokenJson() {
        assertThrows(
                ScheduleUnavailableException.class,
                () -> parser.parse("5352", "{oops", null)
        );
    }

    @Test
    void throwsScheduleUnavailableForApiError() {
        assertThrows(
                ScheduleUnavailableException.class,
                () -> parser.parse(
                        "5352",
                        "{\"message\":[\"weekDay has to be an array\"]}",
                        null
                )
        );
    }
}
