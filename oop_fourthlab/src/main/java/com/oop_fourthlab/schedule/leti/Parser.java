package com.oop_fourthlab.schedule.leti;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class Parser {

    private static final Map<String, DayOfWeek> DAYS = Map.of(
            "ПОНЕДЕЛЬНИК", DayOfWeek.MONDAY,
            "ВТОРНИК", DayOfWeek.TUESDAY,
            "СРЕДА", DayOfWeek.WEDNESDAY,
            "ЧЕТВЕРГ", DayOfWeek.THURSDAY,
            "ПЯТНИЦА", DayOfWeek.FRIDAY,
            "СУББОТА", DayOfWeek.SATURDAY,
            "ВОСКРЕСЕНЬЕ", DayOfWeek.SUNDAY
    );

    public WeekSchedule parse(String group, String json, SemesterInfo semester) {
        JsonObject root = toJson(json);
        JsonObject groupObject = root.getAsJsonObject(group);

        if (groupObject == null) {
            throw new GroupNotFoundException(group);
        }

        JsonObject daysObject = groupObject.getAsJsonObject("days");
        if (daysObject == null) {
            throw new ScheduleUnavailableException("В ответе нет расписания для группы " + group);
        }

        List<DaySchedule> days = new ArrayList<>();

        for (Map.Entry<String, JsonElement> entry : daysObject.entrySet()) {
            JsonObject dayObject = entry.getValue().getAsJsonObject();
            DayOfWeek day = DAYS.get(dayObject.get("name").getAsString());

            if (day == null) {
                continue;
            }

            List<Lesson> lessons = new ArrayList<>();
            JsonArray lessonsArray = dayObject.getAsJsonArray("lessons");

            if (lessonsArray != null) {
                for (JsonElement element : lessonsArray) {
                    addLessons(lessons, element.getAsJsonObject());
                }
            }

            days.add(new DaySchedule(day, lessons));
        }

        return new WeekSchedule(group, semester, days);
    }

    public SemesterInfo parseSemester(String json) {
        JsonObject root = toJson(json);
        JsonElement startElement = root.get("startDate");

        if (startElement == null || startElement.isJsonNull()) {
            throw new ScheduleUnavailableException("В ответе нет даты начала семестра");
        }

        JsonElement endElement = root.get("endDate");
        LocalDate endDate = endElement == null || endElement.isJsonNull()
                ? null
                : toDate(endElement.getAsString());

        return new SemesterInfo(toDate(startElement.getAsString()), endDate);
    }

    private void addLessons(List<Lesson> lessons, JsonObject lesson) {
        String name = lesson.get("name").getAsString();
        String type = lesson.get("subjectType").getAsString();
        String teacher = lesson.get("teacher").getAsString();
        String secondTeacher = lesson.get("second_teacher").getAsString();
        String room = lesson.get("room").getAsString();
        LocalTime start = LocalTime.parse(lesson.get("start_time").getAsString());
        LocalTime end = LocalTime.parse(lesson.get("end_time").getAsString());
        String week = lesson.get("week").getAsString();

        if (!secondTeacher.isEmpty()) {
            teacher = teacher.isEmpty() ? secondTeacher : teacher + ", " + secondTeacher;
        }

        if (week.equals("1")) {
            lessons.add(new Lesson(name, type, teacher, room, start, end, WeekParity.ODD));
        } else if (week.equals("2")) {
            lessons.add(new Lesson(name, type, teacher, room, start, end, WeekParity.EVEN));
        } else {
            lessons.add(new Lesson(name, type, teacher, room, start, end, WeekParity.ODD));
            lessons.add(new Lesson(name, type, teacher, room, start, end, WeekParity.EVEN));
        }
    }

    private JsonObject toJson(String json) {
        try {
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();

            if (root.has("message")) {
                throw new ScheduleUnavailableException("Ошибка API: " + root.get("message"));
            }

            return root;
        } catch (JsonParseException | IllegalStateException exception) {
            throw new ScheduleUnavailableException("Не удалось разобрать ответ API", exception);
        }
    }

    private LocalDate toDate(String value) {
        return LocalDate.parse(value.substring(0, 10));
    }
}
